package com.two.pyramid.converter.updater

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.two.pyramid.converter.BuildConfig
import com.two.pyramid.converter.ui.components.BrandDialog
import com.two.pyramid.converter.ui.components.DialogButtonTone
import com.two.pyramid.converter.ui.components.DialogTextButton
import com.two.pyramid.converter.ui.components.HairlineDivider
import com.two.pyramid.converter.ui.components.InfoLine
import com.two.pyramid.converter.ui.components.SettingRow
import com.two.pyramid.converter.ui.theme.AppText
import com.two.pyramid.converter.ui.theme.Paper
import com.two.pyramid.converter.ui.theme.TwoFAShapes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import java.io.File

// ── net 构建的设置页「检查更新」入口（只在 src/net 编译）────────────────
//
// src/pure 提供同包同签名的空实现 UpdaterEntry()，因此 SettingsScreen 主代码
// 无需任何 flavor 分支；pure APK 的 dex/manifest 里不会出现本文件与网络权限。
//
// 状态机：Checking → UpToDate / Available → Downloading → Verified → 系统安装器
//                  └→ Failed（可重试）
// 仅手动检查：对话框打开时才开始联网；关闭对话框取消在途请求并停止下载。

private sealed interface UpdateUiState {
    data object Checking : UpdateUiState
    data class UpToDate(val currentVersion: String, val latestVersion: String?) : UpdateUiState
    data class Available(val info: Updater.UpdateInfo) : UpdateUiState
    data class Downloading(val info: Updater.UpdateInfo) : UpdateUiState
    data class Verified(
        val info: Updater.UpdateInfo,
        val file: File,
        val permissionHint: Boolean = false,
    ) : UpdateUiState

    data class Failed(val message: String) : UpdateUiState
}

@Composable
fun UpdaterEntry() {
    val c = Paper.colors
    var dialogOpen by remember { mutableStateOf(false) }

    Column {
        HairlineDivider(Modifier.padding(start = 16.dp))
        SettingRow(
            label = "检查更新",
            desc = "当前 v${BuildConfig.VERSION_NAME} · 仅手动检查，不后台联网",
            modifier = Modifier.clickable { dialogOpen = true },
        ) {
            Text(
                text = "检查",
                style = AppText.button,
                color = c.accent,
                modifier = Modifier
                    .clip(TwoFAShapes.row)
                    .clickable { dialogOpen = true }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }

    if (dialogOpen) {
        UpdateDialog(onDismiss = { dialogOpen = false })
    }
}

@Composable
private fun UpdateDialog(onDismiss: () -> Unit) {
    val c = Paper.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var state by remember { mutableStateOf<UpdateUiState>(UpdateUiState.Checking) }
    val progress = remember { MutableStateFlow(0f) }
    val progressValue by progress.collectAsState()
    var job by remember { mutableStateOf<Job?>(null) }

    fun closeAndCancel() {
        job?.cancel()
        job = null
        onDismiss()
    }

    fun startCheck() {
        job?.cancel()
        state = UpdateUiState.Checking
        job = scope.launch {
            state = when (val result = Updater.checkForUpdate()) {
                is Updater.CheckResult.UpdateAvailable -> UpdateUiState.Available(result.info)
                is Updater.CheckResult.UpToDate ->
                    UpdateUiState.UpToDate(result.currentVersion, result.latestVersion)
                is Updater.CheckResult.Failed -> UpdateUiState.Failed(result.message)
            }
        }
    }

    fun startDownload(info: Updater.UpdateInfo) {
        job?.cancel()
        progress.value = 0f
        state = UpdateUiState.Downloading(info)
        job = scope.launch {
            try {
                val file = Updater.downloadAndVerify(context, info) { downloaded, total ->
                    progress.value = if (total > 0L) {
                        (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                }
                state = UpdateUiState.Verified(info, file)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                state = UpdateUiState.Failed(e.message ?: "下载失败")
            }
        }
    }

    fun tryInstall(info: Updater.UpdateInfo, file: File, permissionHint: Boolean) {
        if (!Updater.canInstallPackages(context)) {
            state = UpdateUiState.Verified(info, file, permissionHint = true)
            runCatching { Updater.openInstallPermissionSettings(context) }
                .onFailure {
                    state = UpdateUiState.Failed("无法打开「安装未知应用」设置：${it.message}")
                }
            return
        }
        runCatching { Updater.installApk(context, file) }
            .onFailure { state = UpdateUiState.Failed("无法启动系统安装器：${it.message}") }
    }

    LaunchedEffect(Unit) { startCheck() }
    DisposableEffect(Unit) {
        onDispose { job?.cancel() }
    }

    BrandDialog(
        onDismiss = { closeAndCancel() },
        title = "应用更新",
        subtitle = "仅从 GitHub Releases 获取 · 手动检查",
        maxWidth = 480.dp,
        footer = {
            when (val s = state) {
                is UpdateUiState.Checking -> {
                    DialogTextButton(text = "取消", onClick = { closeAndCancel() }, tone = DialogButtonTone.QUIET)
                }
                is UpdateUiState.UpToDate -> {
                    DialogTextButton(text = "关闭", onClick = { closeAndCancel() }, tone = DialogButtonTone.QUIET)
                }
                is UpdateUiState.Available -> {
                    DialogTextButton(text = "取消", onClick = { closeAndCancel() }, tone = DialogButtonTone.QUIET)
                    DialogTextButton(
                        text = "下载并校验",
                        onClick = { startDownload(s.info) },
                        tone = DialogButtonTone.PRIMARY,
                    )
                }
                is UpdateUiState.Downloading -> {
                    DialogTextButton(text = "取消下载", onClick = { closeAndCancel() }, tone = DialogButtonTone.QUIET)
                }
                is UpdateUiState.Verified -> {
                    DialogTextButton(text = "稍后", onClick = { closeAndCancel() }, tone = DialogButtonTone.QUIET)
                    DialogTextButton(
                        text = if (s.permissionHint) "继续安装" else "安装",
                        onClick = { tryInstall(s.info, s.file, s.permissionHint) },
                        tone = DialogButtonTone.PRIMARY,
                    )
                }
                is UpdateUiState.Failed -> {
                    DialogTextButton(text = "关闭", onClick = { closeAndCancel() }, tone = DialogButtonTone.QUIET)
                    DialogTextButton(text = "重试", onClick = { startCheck() }, tone = DialogButtonTone.PRIMARY)
                }
            }
        },
    ) {
        when (val s = state) {
            is UpdateUiState.Checking -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .clip(TwoFAShapes.row),
                        color = c.accent,
                        trackColor = c.surface3,
                    )
                }
                Text("正在检查更新…", style = AppText.body, color = c.ink2)
                Text(
                    "仅在点击「检查更新」时访问 api.github.com，不后台联网。",
                    style = AppText.tagline,
                    color = c.ink3,
                )
            }

            is UpdateUiState.UpToDate -> {
                Text("已是最新版本", style = AppText.itemTitle, color = c.ink)
                InfoLine(label = "当前版本", value = "v${s.currentVersion}")
                if (!s.latestVersion.isNullOrBlank() && s.latestVersion != s.currentVersion) {
                    InfoLine(label = "Release 版本", value = "v${s.latestVersion}")
                }
                Text("没有可用的网络版新版本。", style = AppText.tagline, color = c.ink3)
            }

            is UpdateUiState.Available -> {
                Text("发现新版本 v${s.info.version}", style = AppText.itemTitle, color = c.ink)
                InfoLine(label = "当前版本", value = "v${Updater.currentVersion}")
                InfoLine(label = "安装包大小", value = Updater.formatBytes(s.info.apkSizeBytes))
                if (!s.info.publishedAt.isNullOrBlank()) {
                    InfoLine(label = "发布时间", value = s.info.publishedAt)
                }
                Text(
                    "下载后会用 Release 提供的 SHA-256 校验完整性；校验通过后由系统安装器确认安装，" +
                        "本应用不会自动安装。",
                    style = AppText.tagline,
                    color = c.ink3,
                )
            }

            is UpdateUiState.Downloading -> {
                LinearProgressIndicator(
                    progress = { progressValue },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(TwoFAShapes.row),
                    color = c.accent,
                    trackColor = c.surface3,
                )
                Text(
                    "下载中 ${(progressValue * 100f).toInt()}% · ${Updater.formatBytes(s.info.apkSizeBytes)}",
                    style = AppText.body.copy(fontFeatureSettings = "tnum"),
                    color = c.ink2,
                )
                Text(
                    "取消会停止下载并清理临时文件；校验失败的文件会被立即删除。",
                    style = AppText.tagline,
                    color = c.ink3,
                )
            }

            is UpdateUiState.Verified -> {
                Text("下载完成，SHA-256 校验通过", style = AppText.itemTitle, color = c.ink)
                InfoLine(label = "安装包", value = s.info.apkName)
                if (s.permissionHint) {
                    Text(
                        "已打开系统设置：请允许本应用「安装未知应用」，返回后点「继续安装」。",
                        style = AppText.body,
                        color = c.danger,
                    )
                } else {
                    Text(
                        "点击「安装」后由系统安装器确认；本应用不会自动安装。",
                        style = AppText.tagline,
                        color = c.ink3,
                    )
                }
            }

            is UpdateUiState.Failed -> {
                Text("更新失败", style = AppText.itemTitle, color = c.danger)
                Text(s.message, style = AppText.body, color = c.ink2)
                Text(
                    "请检查网络后重试；若 Release 未提供 .sha256，将拒绝下载（不提供跳过校验的入口）。",
                    style = AppText.tagline,
                    color = c.ink3,
                )
            }
        }
    }
}
