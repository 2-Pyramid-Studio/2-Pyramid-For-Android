package com.two.pyramid.converter.updater

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import com.two.pyramid.converter.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import java.security.MessageDigest
import java.util.Locale

// ── GitHub Releases 更新器（只在 net flavor 的源集编译）─────────────────
//
// 行为边界（与 _sync/updater-report.md 一致）：
//   - 只在用户点「检查更新」时联网：不后台检查、不自动下载、不自动安装；
//   - 检查：GET GitHub Releases latest API，tag 去 Stable-/Safe- 前缀后与
//     BuildConfig.VERSION_NAME 做数字段比较；资产固定为
//     `2-Pyramid-Android-<ver>-net.apk` + 同名 `.sha256`，缺资产直接报错；
//   - 下载：HttpURLConnection（HTTPS、跟随 GitHub 302、15s 超时、User-Agent）→
//     cacheDir/updates/，进度回调；完整性 = Release `.sha256` + 本地重算 SHA-256，
//     不匹配立即删除并报错，没有「跳过校验」入口；
//   - 安装：FileProvider content URI + 系统安装器（ACTION_VIEW），未授权时引导
//     用户到「安装未知应用」设置，由用户确认安装；
//   - JSON 解析用 Android 自带 org.json；不新增运行时依赖。
object Updater {

    // 更新源固定为 Android 仓库当前地址（桌面仓库迁移不影响这里）。
    private const val OWNER = "2-Pyramid-Studio"
    private const val REPO = "2-Pyramid-For-Android"
    private const val API_LATEST = "https://api.github.com/repos/$OWNER/$REPO/releases/latest"
    private const val CONNECT_TIMEOUT_MS = 15_000
    private const val READ_TIMEOUT_MS = 15_000
    private const val USER_AGENT = "2-Pyramid-Android/" + BuildConfig.VERSION_NAME

    /** 下载目录（相对 cacheDir；与 res/xml/updater_paths.xml 的 cache-path 对应）。 */
    const val UPDATE_DIR = "updates"

    /** 当前安装版本（来自 BuildConfig，两 flavor 一致）。 */
    val currentVersion: String get() = BuildConfig.VERSION_NAME

    data class UpdateInfo(
        val version: String,
        val tag: String,
        val apkName: String,
        val apkUrl: String,
        val apkSizeBytes: Long,
        val sha256Url: String?,
        val publishedAt: String?,
    )

    sealed interface CheckResult {
        data class UpToDate(val currentVersion: String, val latestVersion: String?) : CheckResult
        data class UpdateAvailable(val info: UpdateInfo) : CheckResult
        data class Failed(val message: String) : CheckResult
    }

    class UpdaterException(message: String, cause: Throwable? = null) : Exception(message, cause)

    // ── 检查更新（suspend，IO 线程）────────────────────────────────────
    suspend fun checkForUpdate(): CheckResult = withContext(Dispatchers.IO) {
        try {
            val body = fetchText(API_LATEST, accept = "application/vnd.github+json")
            val json = JSONObject(body)
            val tag = json.optString("tag_name").trim()
            if (tag.isEmpty()) {
                return@withContext CheckResult.Failed("GitHub Release 缺少 tag_name")
            }
            val version = normalizeVersion(tag)
            if (version.isEmpty()) {
                return@withContext CheckResult.Failed("无法从 tag 解析版本号：$tag")
            }
            if (compareVersions(version, currentVersion) <= 0) {
                return@withContext CheckResult.UpToDate(
                    currentVersion = currentVersion,
                    latestVersion = version,
                )
            }

            val assets = json.optJSONArray("assets") ?: JSONArray()
            val expectedApk = "2-Pyramid-Android-$version-net.apk"
            var apkAsset: JSONObject? = null
            val assetNames = ArrayList<String>(assets.length())
            for (i in 0 until assets.length()) {
                val asset = assets.optJSONObject(i) ?: continue
                val name = asset.optString("name")
                assetNames.add(name)
                if (name == expectedApk) apkAsset = asset
            }
            val apk = apkAsset
                ?: return@withContext CheckResult.Failed(
                    "该 Release 没有网络版 APK（期望 $expectedApk）。" +
                        "现有资产：${assetNames.joinToString()}"
                )
            val apkUrl = apk.optString("browser_download_url")
            if (apkUrl.isEmpty()) {
                return@withContext CheckResult.Failed("APK 资产缺少下载地址")
            }

            val shaUrl = findSha256Url(assets, expectedApk)
            CheckResult.UpdateAvailable(
                UpdateInfo(
                    version = version,
                    tag = tag,
                    apkName = expectedApk,
                    apkUrl = apkUrl,
                    apkSizeBytes = apk.optLong("size", 0L),
                    sha256Url = shaUrl,
                    publishedAt = json.optString("published_at").ifBlank { null },
                )
            )
        } catch (e: UpdaterException) {
            CheckResult.Failed(e.message ?: "检查更新失败")
        } catch (e: Exception) {
            CheckResult.Failed(readableError(e))
        }
    }

    // ── 下载 + SHA-256 校验（suspend，IO 线程）─────────────────────────
    suspend fun downloadAndVerify(
        context: Context,
        info: UpdateInfo,
        onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
    ): File = withContext(Dispatchers.IO) {
        val shaUrl = info.sha256Url?.takeIf { it.isNotBlank() }
            ?: throw UpdaterException("该 Release 没有提供 .sha256 校验文件，已取消下载")
        val expectedSha = fetchText(shaUrl, accept = null).trim()
            .substringBefore(' ')
            .substringBefore('\t')
            .lowercase(Locale.US)
        if (!SHA256_HEX.matches(expectedSha)) {
            throw UpdaterException("Release 的 .sha256 内容无效，已取消下载")
        }

        val dir = File(context.cacheDir, UPDATE_DIR)
        runCatching { dir.mkdirs() }
        dir.listFiles()?.forEach { stale -> runCatching { stale.delete() } }
        val target = File(dir, info.apkName)
        val digest = MessageDigest.getInstance("SHA-256")
        var downloaded = 0L
        var connection: HttpURLConnection? = null
        try {
            val active = openConnection(info.apkUrl)
            connection = active
            val total = if (info.apkSizeBytes > 0) info.apkSizeBytes else active.contentLengthLong
            active.inputStream.use { input ->
                target.outputStream().use { output ->
                    val buffer = ByteArray(64 * 1024)
                    while (true) {
                        // 关闭对话框会 cancel 协程：每次读块前检查，确保「取消下载」真的停止。
                        currentCoroutineContext().ensureActive()
                        val read = input.read(buffer)
                        if (read < 0) break
                        output.write(buffer, 0, read)
                        digest.update(buffer, 0, read)
                        downloaded += read
                        onProgress(downloaded, total)
                    }
                }
            }
            currentCoroutineContext().ensureActive()
        } catch (e: CancellationException) {
            target.delete()
            throw e
        } catch (e: Exception) {
            target.delete()
            throw if (e is UpdaterException) e else UpdaterException(readableError(e), e)
        } finally {
            connection?.disconnect()
        }

        val actualSha = digest.digest().joinToString("") { byte ->
            (byte.toInt() and 0xFF).toString(16).padStart(2, '0')
        }
        if (actualSha != expectedSha) {
            target.delete()
            throw UpdaterException(
                "SHA-256 校验失败，已删除下载的文件" +
                    "（期望 ${expectedSha.take(12)}…，实际 ${actualSha.take(12)}…）"
            )
        }
        target
    }

    // ── 安装（系统安装器 + 未知来源权限引导）──────────────────────────
    fun canInstallPackages(context: Context): Boolean =
        context.packageManager.canRequestPackageInstalls()

    fun openInstallPermissionSettings(context: Context) {
        val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
            data = Uri.parse("package:${context.packageName}")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun installApk(context: Context, file: File) {
        if (!file.isFile) throw UpdaterException("安装包不存在，请重新下载")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.updater",
            file,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    /** 清理 cacheDir/updates 下的下载残留（新一次下载前 / 校验失败后）。 */
    fun cleanupCache(context: Context) {
        runCatching {
            File(context.cacheDir, UPDATE_DIR).listFiles()?.forEach { it.delete() }
        }
    }

    // ── 版本比较 / 工具 ────────────────────────────────────────────────
    private val VERSION_PREFIXES = listOf("UnStable-", "Stable-", "Safe-", "Beta-", "V", "v")
    private val VERSION_NUMBER = Regex("""\d+(?:\.\d+)*""")
    private val SHA256_HEX = Regex("^[0-9a-f]{64}$")

    /** tag/版本 → 纯数字版本（去掉渠道前缀与 v 前缀，取第一段数字序列）。 */
    fun normalizeVersion(raw: String): String {
        var value = raw.trim()
        var changed = true
        while (changed) {
            changed = false
            for (prefix in VERSION_PREFIXES) {
                if (value.startsWith(prefix)) {
                    value = value.substring(prefix.length)
                    changed = true
                    break
                }
            }
        }
        return VERSION_NUMBER.find(value)?.value ?: ""
    }

    /** 数字段比较：>0 表示 a 比 b 新。 */
    fun compareVersions(a: String, b: String): Int {
        val left = a.split('.').map { it.toIntOrNull() ?: 0 }
        val right = b.split('.').map { it.toIntOrNull() ?: 0 }
        val size = maxOf(left.size, right.size)
        for (i in 0 until size) {
            val x = left.getOrElse(i) { 0 }
            val y = right.getOrElse(i) { 0 }
            if (x != y) return if (x > y) 1 else -1
        }
        return 0
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "未知大小"
        val mb = bytes / (1024.0 * 1024.0)
        return if (mb >= 1.0) {
            String.format(Locale.US, "%.1f MB", mb)
        } else {
            String.format(Locale.US, "%.0f KB", bytes / 1024.0)
        }
    }

    private fun findSha256Url(assets: JSONArray, apkName: String): String? {
        val expected = "$apkName.sha256"
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            if (asset.optString("name") == expected) {
                return asset.optString("browser_download_url").ifBlank { null }
            }
        }
        // 资产命名若只带 .apk.sha256（旧脚本），退一步找 net 相关的 sha256 资产。
        for (i in 0 until assets.length()) {
            val asset = assets.optJSONObject(i) ?: continue
            val name = asset.optString("name")
            if (name.endsWith(".sha256") && name.contains("-net")) {
                return asset.optString("browser_download_url").ifBlank { null }
            }
        }
        return null
    }

    private fun fetchText(url: String, accept: String?): String {
        val connection = openConnection(url, accept)
        return try {
            connection.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }

    private fun openConnection(url: String, accept: String? = null): HttpURLConnection {
        val connection = try {
            URL(url).openConnection() as HttpURLConnection
        } catch (e: Exception) {
            throw UpdaterException("无效的下载地址：$url", e)
        }
        connection.connectTimeout = CONNECT_TIMEOUT_MS
        connection.readTimeout = READ_TIMEOUT_MS
        connection.instanceFollowRedirects = true
        connection.setRequestProperty("User-Agent", USER_AGENT)
        if (!accept.isNullOrBlank()) connection.setRequestProperty("Accept", accept)
        val code = try {
            connection.responseCode
        } catch (e: Exception) {
            connection.disconnect()
            throw UpdaterException(readableError(e), e)
        }
        if (code !in 200..299) {
            val errorBody = runCatching {
                connection.errorStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.getOrNull()
            connection.disconnect()
            val detail = errorBody?.take(160)?.replace('\n', ' ')?.trim()
            throw UpdaterException(
                "HTTP $code" + if (!detail.isNullOrEmpty()) "：$detail" else ""
            )
        }
        return connection
    }

    private fun readableError(error: Throwable): String = when (error) {
        is UnknownHostException -> "无法连接 GitHub（网络不可用或 DNS 解析失败）"
        is SocketTimeoutException -> "连接 GitHub 超时（15 秒），请检查网络后重试"
        is IOException -> "网络错误：${error.message ?: "IO 异常"}"
        else -> error.message ?: "未知错误"
    }
}
