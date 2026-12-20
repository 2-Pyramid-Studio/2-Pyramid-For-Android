package com.two.pyramid.converter.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.two.pyramid.converter.ui.components.HairlineDivider
import com.two.pyramid.converter.ui.components.MarkdownText
import com.two.pyramid.converter.ui.components.PageTopBar
import com.two.pyramid.converter.ui.components.SecondaryActionButton
import com.two.pyramid.converter.ui.components.SegmentedControl
import com.two.pyramid.converter.ui.legal.LegalDoc
import com.two.pyramid.converter.ui.legal.LegalDocs
import com.two.pyramid.converter.ui.legal.LegalLanguage
import com.two.pyramid.converter.ui.motion.PageStagger
import com.two.pyramid.converter.ui.theme.AppText
import com.two.pyramid.converter.ui.theme.Motion
import com.two.pyramid.converter.ui.theme.Paper
import com.two.pyramid.converter.ui.theme.TwoFAShapes
import com.two.pyramid.converter.ui.theme.motion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// ◈ 法律阅读器（2.5.0）
//
// 全屏页面：顶栏「法律信息」+ 返回；6 份文档页签（横向滚动）+ 中文/English 切换；
// 内容来自 APK 资产 assets/legal/<lang>/<file>（只读本地，不联网、不加载 WebView）。
// 链接路由：./X.md 已知文档 → 页内切换；../LICENSE 等仓库文件 → GitHub 网页；
// http(s) → 系统浏览器；mailto → 邮件应用；#anchor 忽略。
// 英文资产缺失/读取失败时回退中文并提示；中文也失败时显示可读错误 + 重试（不崩溃）。
// 样式只用 Paper.colors / AppText / TwoFAShapes，圆角 6-8dp，发丝线，无投影。
//
// 2.6.0 动效：初始入场 标题/chips/正文 轻错峰（460ms fade + 10dp，PageStagger）；
// 文档/语言切换正文 200ms fade + 6dp 上移（AnimatedContent；减少动效即时切换）；
// chips 选中态背景/描边/文字 150ms 颜色过渡；loading spinner 与错误重试保留；
// 外层滑入/滑出与全屏覆盖由 AppNavHost 负责，本页保持全屏内容。

@Composable
fun LegalScreen(
    onBack: () -> Unit,
    initialDoc: LegalDoc? = null,
) {
    val ctx = LocalContext.current
    val c = Paper.colors
    var doc by remember(initialDoc) { mutableStateOf(initialDoc ?: LegalDoc.EULA) }
    var language by remember { mutableStateOf(LegalLanguage.ZH) }

    var content by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var fallbackZh by remember { mutableStateOf(false) }
    var reload by remember { mutableStateOf(0) }

    val scroll = rememberScrollState()

    // 系统返回 = 关闭阅读器（回到 OOBE 第 2 步或设置页）
    BackHandler(onBack = onBack)

    LaunchedEffect(doc, language, reload) {
        loading = true
        error = null
        fallbackZh = false
        content = null
        val primary = loadLegalAsset(ctx, language, doc)
        val result = if (primary.isSuccess) {
            primary
        } else if (language == LegalLanguage.EN) {
            loadLegalAsset(ctx, LegalLanguage.ZH, doc)
        } else {
            primary
        }
        if (result.isSuccess) {
            content = result.getOrNull().orEmpty()
            fallbackZh = language == LegalLanguage.EN && primary.isFailure
        } else {
            error = "无法读取 ${doc.assetPath(language)}。请确认法律文本资产已随应用打包。"
        }
        loading = false
    }

    // 切换文档后回到顶部
    LaunchedEffect(doc) {
        scroll.scrollTo(0)
    }

    fun handleLink(raw: String) {
        val url = raw.trim()
        if (url.isEmpty() || url.startsWith("#")) return
        when {
            url.startsWith("http://", ignoreCase = true) ||
                url.startsWith("https://", ignoreCase = true) -> openExternal(ctx, url)
            url.startsWith("mailto:", ignoreCase = true) -> openMail(ctx, url)
            url.startsWith("tel:", ignoreCase = true) -> openExternal(ctx, url)
            else -> when (val target = resolveLegalLink(url, doc)) {
                is LegalLinkTarget.InternalDoc -> {
                    // 同步进入加载态，避免新文档 key 下先闪一帧旧正文
                    loading = true
                    doc = target.doc
                }
                is LegalLinkTarget.External -> openExternal(ctx, target.url)
                LegalLinkTarget.Ignore -> Unit
            }
        }
    }

    val m = motion
    val bodyOffsetPx = with(LocalDensity.current) { 6.dp.roundToPx() }
    // 正文容器状态：loading / 错误 / 正文各自为一个 key，切换文档或语言先 Loading 再 Content，
    // 避免旧正文在新 key 下闪现一帧。
    val bodyState: LegalBodyState = when {
        loading -> LegalBodyState.Loading
        error != null -> LegalBodyState.Error(error.orEmpty())
        else -> LegalBodyState.Content(content.orEmpty(), fallbackZh)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
    ) {
        // 2.6.0：初始入场轻错峰（标题 0 / 语言+文档 chips 1 / 正文 2，460ms fade + 10dp；减少动效即时）。
        // LegalScreen 由 AppNavHost 以覆盖层呈现，进入窗口可能已过 → force=true 保证每次打开都入场。
        PageStagger(index = 0, riseDp = 10f, spring = false, force = true) {
            PageTopBar(title = "法律信息", onBack = onBack)
        }

        PageStagger(index = 1, riseDp = 10f, spring = false, force = true) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SegmentedControl(
                        options = LegalLanguage.entries,
                        current = language,
                        labelOf = { it.label },
                        onSelect = {
                            // 同步进入加载态，避免新语言 key 下先闪一帧旧正文
                            loading = true
                            language = it
                        },
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "${LegalDocs.items.indexOf(doc) + 1} / ${LegalDocs.items.size}",
                        style = AppText.numeric,
                        color = c.ink4,
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    LegalDocs.items.forEach { item ->
                        val active = item == doc
                        // chips 选中态颜色 150ms（背景/描边/文字同步渐变；减少动效 m.ms→0 瞬时）
                        val chipBackground by animateColorAsState(
                            targetValue = if (active) c.surface else Color.Transparent,
                            animationSpec = tween(durationMillis = m.ms(150), easing = Motion.easeOut),
                            label = "legal-chip-bg-${item.name}",
                        )
                        val chipBorder by animateColorAsState(
                            targetValue = if (active) c.hairlineStrong else Color.Transparent,
                            animationSpec = tween(durationMillis = m.ms(150), easing = Motion.easeOut),
                            label = "legal-chip-border-${item.name}",
                        )
                        val chipText by animateColorAsState(
                            targetValue = if (active) c.ink else c.ink3,
                            animationSpec = tween(durationMillis = m.ms(150), easing = Motion.easeOut),
                            label = "legal-chip-text-${item.name}",
                        )
                        Box(
                            modifier = Modifier
                                .clip(TwoFAShapes.row)
                                .background(chipBackground)
                                .border(1.dp, chipBorder, TwoFAShapes.row)
                                .clickable {
                                    // 同步进入加载态：防止新文档 key 下先闪一帧旧正文
                                    loading = true
                                    doc = item
                                }
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = item.title(language),
                                style = AppText.tagline.copy(
                                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                                ),
                                color = chipText,
                                maxLines = 1,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                HairlineDivider()
                Spacer(Modifier.height(2.dp))
            }
        }

        // 正文：文档/语言切换 200ms fade + 6dp 上移；loading spinner / 错误重试 / 正文同容器过渡。
        PageStagger(
            index = 2,
            modifier = Modifier.weight(1f),
            riseDp = 10f,
            spring = false,
            force = true,
        ) {
            AnimatedContent(
                targetState = bodyState,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    if (m.reduced) {
                        EnterTransition.None togetherWith ExitTransition.None
                    } else {
                        (fadeIn(animationSpec = tween(durationMillis = m.ms(200), easing = Motion.easeOut)) +
                            slideInVertically(
                                animationSpec = tween(durationMillis = m.ms(200), easing = Motion.easeOut),
                                initialOffsetY = { bodyOffsetPx },
                            )).togetherWith(
                            fadeOut(animationSpec = tween(durationMillis = m.ms(150), easing = Motion.easeIn)),
                        )
                    }
                },
                label = "legal-body",
            ) { state ->
                when (state) {
                    is LegalBodyState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                // 加载 spinner 属状态反馈：减少动效时也保留
                                CircularProgressIndicator(
                                    color = c.accent,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(24.dp),
                                )
                                Spacer(Modifier.height(10.dp))
                                Text("正在加载…", style = AppText.tagline, color = c.ink3)
                            }
                        }
                    }
                    is LegalBodyState.Error -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 20.dp, vertical = 24.dp),
                        ) {
                            Text("无法打开这份文档", style = AppText.itemTitle, color = c.ink)
                            Spacer(Modifier.height(6.dp))
                            Text(state.message, style = AppText.body, color = c.ink3)
                            Spacer(Modifier.height(14.dp))
                            SecondaryActionButton(
                                text = "重试",
                                onClick = { reload += 1 },
                                height = 32.dp,
                            )
                        }
                    }
                    is LegalBodyState.Content -> {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(scroll)
                                .padding(horizontal = 20.dp)
                                .padding(top = 10.dp, bottom = 32.dp),
                        ) {
                            if (state.fallbackZh) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(TwoFAShapes.control)
                                        .background(c.warnTint)
                                        .border(1.dp, c.warnLine, TwoFAShapes.control)
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "English 版本读取失败，已回退显示中文。",
                                        style = AppText.tagline,
                                        color = c.warn,
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                            }
                            MarkdownText(
                                markdown = state.markdown,
                                onLinkClick = { url -> handleLink(url) },
                            )
                        }
                    }
                }
            }
        }
    }
}

// 正文容器状态（AnimatedContent 的 targetState）：loading / 错误 / 正文各自成一个 key，
// 文档或语言切换先 Loading 再 Content，避免旧正文在新 key 下闪现。
private sealed interface LegalBodyState {
    data object Loading : LegalBodyState
    data class Error(val message: String) : LegalBodyState
    data class Content(val markdown: String, val fallbackZh: Boolean) : LegalBodyState
}

// ── 资产读取 ────────────────────────────────────────────────────────────

private fun loadLegalAsset(ctx: Context, language: LegalLanguage, doc: LegalDoc): Result<String> =
    runCatching {
        ctx.assets.open(doc.assetPath(language)).bufferedReader(Charsets.UTF_8).use { it.readText() }
    }

// ── 链接解析（纯函数；可静态校验）────────────────────────────────────────

internal sealed interface LegalLinkTarget {
    data class InternalDoc(val doc: LegalDoc) : LegalLinkTarget
    data class External(val url: String) : LegalLinkTarget
    data object Ignore : LegalLinkTarget
}

// 解析文档内相对链接。文档位于仓库 legal/ 目录（assets/legal/<lang>/ 只是它的打包形态）：
//   ./X.md（或 X.md）且 X 是 6 份法律文档之一 → 页内切换
//   ../LICENSE、../README.md 等 → 仓库根相对路径 → GitHub blob 网页
//   ../../ 越界 → 夹在仓库根（不产生越界 URL）
//   #anchor（含 ./X.md#anchor 的锚点部分）→ 忽略锚点
internal fun resolveLegalLink(raw: String, current: LegalDoc): LegalLinkTarget {
    var target = raw.trim()
    if (target.isEmpty() || target.startsWith("#")) return LegalLinkTarget.Ignore
    if (target.startsWith("http://", ignoreCase = true) ||
        target.startsWith("https://", ignoreCase = true) ||
        target.startsWith("mailto:", ignoreCase = true) ||
        target.startsWith("tel:", ignoreCase = true)
    ) {
        return LegalLinkTarget.External(target)
    }
    // 去掉锚点 / 查询串
    val hash = target.indexOf('#')
    if (hash >= 0) target = target.substring(0, hash)
    val query = target.indexOf('?')
    if (query >= 0) target = target.substring(0, query)
    if (target.isEmpty()) return LegalLinkTarget.Ignore
    // 防御：不解析其它协议（javascript: 等）——直接忽略
    if (Regex("^[a-zA-Z][a-zA-Z0-9+.-]*:").containsMatchIn(target)) return LegalLinkTarget.Ignore

    val normalized = if (target.startsWith("/")) {
        normalizeRepoPath(emptyList(), target.trimStart('/'))
    } else {
        // 法律文档自身位于仓库 legal/ 目录；当前文档的文件名不参与解析（同目录）
        normalizeRepoPath(listOf("legal"), target)
    }
    if (normalized.isEmpty()) return LegalLinkTarget.Ignore

    // 同目录的已知文档 → 页内切换（忽略大小写）
    if (normalized.startsWith("legal/") && normalized.indexOf('/', 6) < 0) {
        val name = normalized.removePrefix("legal/")
        LegalDocs.byFile(name)?.let { return LegalLinkTarget.InternalDoc(it) }
    }
    // 指向当前文档自身（./EULA.md 等）也按页内切换处理
    val normalizedName = normalized.substringAfterLast('/')
    if (normalized.startsWith("legal/") && normalizedName.equals(current.file, ignoreCase = true)) {
        LegalDocs.byFile(normalizedName)?.let { return LegalLinkTarget.InternalDoc(it) }
    }
    return LegalLinkTarget.External(LegalDocs.repoBase + normalized)
}

// 以 base 为起点做路径归一：忽略 "."，逐级弹出 ".."（到根即止，防越界）。
internal fun normalizeRepoPath(base: List<String>, relative: String): String {
    val stack = ArrayList<String>(base)
    for (part in relative.replace('\\', '/').split('/')) {
        when (part) {
            "", "." -> Unit
            ".." -> if (stack.isNotEmpty()) stack.removeAt(stack.lastIndex)
            else -> stack.add(part)
        }
    }
    return stack.joinToString("/")
}

// ── 外部跳转（失败静默；不崩溃）─────────────────────────────────────────

private fun openExternal(ctx: Context, url: String) {
    runCatching {
        ctx.startActivity(
            Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

private fun openMail(ctx: Context, url: String) {
    runCatching {
        ctx.startActivity(
            Intent(Intent.ACTION_SENDTO, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }.onFailure {
        openExternal(ctx, url)
    }
}
