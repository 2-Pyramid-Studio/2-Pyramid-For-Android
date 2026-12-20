package com.two.pyramid.converter.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.two.pyramid.converter.settings.SettingsRepository
import com.two.pyramid.converter.ui.components.BrandPanel
import com.two.pyramid.converter.ui.components.IconGlyphButton
import com.two.pyramid.converter.ui.components.Kicker
import com.two.pyramid.converter.ui.components.LabelTile
import com.two.pyramid.converter.ui.components.MarkdownText
import com.two.pyramid.converter.ui.components.MetaChip
import com.two.pyramid.converter.ui.components.PrimaryActionButton
import com.two.pyramid.converter.ui.components.RulerLine
import com.two.pyramid.converter.ui.components.SecondaryActionButton
import com.two.pyramid.converter.ui.components.SegmentedControl
import com.two.pyramid.converter.ui.legal.LegalDoc
import com.two.pyramid.converter.ui.legal.LegalDocs
import com.two.pyramid.converter.ui.legal.LegalLanguage
import com.two.pyramid.converter.ui.motion.PageStagger
import com.two.pyramid.converter.ui.motion.pressScale
import com.two.pyramid.converter.ui.theme.AppText
import com.two.pyramid.converter.ui.theme.Motion
import com.two.pyramid.converter.ui.theme.Paper
import com.two.pyramid.converter.ui.theme.TwoFAShapes
import com.two.pyramid.converter.ui.theme.motion

// ◈ 法律阅读器（2.5.0 新增；2.7.0 编辑排版重排：文档库目录 + 纸张阅读卡）
//
// 双模式：
//   * 目录（initialDoc == null，设置入口）：法律信息顶栏 + 语言分段 + Hero（大标题 + 修订/双语/离线
//     元信息）+ 6 张 2 列文档卡（编号 + 中英标题 + 摘要 + 箭头）+ 底部说明与 GitHub 仓库链接；
//   * 阅读（点卡进入；OOBE 入口 initialDoc != null 直接进入）：顶栏（返回 + LEGAL / 0X + 文档标题 +
//     语言分段/回目录）+ 滚动纸张卡（meta 带 + 标尺 + Markdown 正文 + 文档尾返回目录/下一份）。
// 返回层级：目录 → onBack；目录进入的阅读 → 回目录；OOBE 入口的阅读 → onBack（BackHandler 同步）。
//
// 内容来自 APK 资产 assets/legal/<lang>/<file>（只读本地，不联网、不加载 WebView）。
// 链接路由：./X.md 已知文档 → 页内切换；../LICENSE 等仓库文件 → GitHub 网页；
// http(s) → 系统浏览器；mailto → 邮件应用；#anchor 忽略。
// 英文资产缺失/读取失败时回退中文并提示；中文也失败时显示可读错误 + 重试（不崩溃）。
//
// 视觉只用 Paper.colors / AppText / TwoFAShapes + Editorial 基础件（Kicker / RulerLine / LabelTile /
// MetaChip）；暖纸墨、发丝线、无投影、无蓝色；AppNavHost 覆盖层已带 StageBackdrop，本页不铺整页背景。
// 动效沿用 2.6.0：内容轻错峰（PageStagger，force=true 保证每次打开入场）；文档/语言切换正文
// 200ms fade + 6dp（AnimatedContent；减少动效即时切换）；加载 spinner 与按压缩放保留；

@Composable
fun LegalScreen(
    onBack: () -> Unit,
    initialDoc: LegalDoc? = null,
) {
    val ctx = LocalContext.current
    val c = Paper.colors
    val m = motion

    // 目录模式：OOBE 入口（initialDoc != null）直接进阅读；设置入口（initialDoc == null）先显示文档库。
    var showIndex by remember(initialDoc) { mutableStateOf(initialDoc == null) }
    var doc by remember(initialDoc) { mutableStateOf(initialDoc ?: LegalDoc.EULA) }
    var language by remember { mutableStateOf(LegalLanguage.ZH) }

    var content by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var fallbackZh by remember { mutableStateOf(false) }
    var reload by remember { mutableStateOf(0) }

    val scroll = rememberScrollState()       // 阅读滚动位置
    val indexScroll = rememberScrollState()  // 目录滚动位置

    // 系统返回层级：目录 → 关闭；目录进入的阅读 → 回目录；OOBE 入口的阅读 → 直接关闭阅读器。
    BackHandler {
        when {
            showIndex -> onBack()
            initialDoc == null -> showIndex = true
            else -> onBack()
        }
    }

    // 资产加载：key 含 document + language + reload；目录模式不加载（目录不需要资产）。
    LaunchedEffect(doc, language, reload, showIndex) {
        if (showIndex) {
            loading = true
            error = null
            fallbackZh = false
            content = null
            return@LaunchedEffect
        }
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

    // 切换文档 / 从目录进入阅读后回到顶部；回到目录时目录滚回顶部。
    LaunchedEffect(doc, showIndex) {
        if (!showIndex) scroll.scrollTo(0)
    }
    LaunchedEffect(showIndex) {
        if (showIndex) indexScroll.scrollTo(0)
    }

    fun openDoc(target: LegalDoc) {
        // 同一份文档不重复触发加载（否则 loading=true 后 key 不变会卡在加载态）
        if (target == doc) return
        loading = true
        doc = target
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
                    openDoc(target.doc)
                }
                is LegalLinkTarget.External -> openExternal(ctx, target.url)
                LegalLinkTarget.Ignore -> Unit
            }
        }
    }

    val bodyOffsetPx = with(LocalDensity.current) { 6.dp.roundToPx() }
    // 正文容器状态：loading / 错误 / 正文各自为一个 key，切换文档或语言先 Loading 再 Content，
    // 避免旧正文在新 key 下闪现一帧。
    val bodyState: LegalBodyState = when {
        loading -> LegalBodyState.Loading
        error != null -> LegalBodyState.Error(error.orEmpty())
        else -> LegalBodyState.Content(content.orEmpty(), fallbackZh)
    }
    val indexLabel = LegalDocs.indexLabel(doc)
    val nextDoc = LegalDocs.next(doc)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding(),
    ) {
        if (showIndex) {
            // ── 文档库：目录模式（不需要资产加载）──
            LegalTopBar(
                kicker = "LEGAL / 文档库",
                title = "法律信息",
                titleStyle = AppText.pageTitle,
                language = language,
                onLanguageChange = { language = it },
                onBack = onBack,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(indexScroll)
                    .padding(horizontal = 20.dp)
                    .padding(top = 6.dp, bottom = 28.dp),
            ) {
                PageStagger(index = 0, riseDp = 10f, spring = false, force = true) {
                    LibraryHero()
                }
                Spacer(Modifier.height(18.dp))
                PageStagger(index = 1, riseDp = 10f, spring = false, force = true) {
                    LibraryGrid(
                        language = language,
                        onOpen = { item ->
                            openDoc(item)
                            showIndex = false
                        },
                    )
                }
                Spacer(Modifier.height(18.dp))
                PageStagger(index = 2, riseDp = 10f, spring = false, force = true) {
                    LibraryFooter(onOpenRepo = { openExternal(ctx, LegalDocs.repoUrl) })
                }
            }
        } else {
            // ── 阅读：顶栏 + 滚动纸张卡（loading / 错误 / 正文共用 200ms fade + 6dp 过渡）──
            LegalTopBar(
                kicker = "LEGAL / $indexLabel",
                title = doc.title(language),
                titleStyle = AppText.sectionTitle,
                language = language,
                onLanguageChange = { lang ->
                    // 语言切换同步进入加载态，避免新语言 key 下先闪一帧旧正文
                    if (lang != language) {
                        loading = true
                        language = lang
                    }
                },
                onBack = { if (initialDoc == null) showIndex = true else onBack() },
                actionLabel = if (initialDoc == null) "目录" else null,
                onAction = { showIndex = true },
            )

            PageStagger(
                index = 1,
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
                        is LegalBodyState.Loading -> LegalLoading()
                        is LegalBodyState.Error -> LegalError(
                            message = state.message,
                            onRetry = { reload += 1 },
                        )
                        is LegalBodyState.Content -> LegalReader(
                            doc = doc,
                            language = language,
                            indexLabel = indexLabel,
                            markdown = state.markdown,
                            fallbackZh = state.fallbackZh,
                            nextDoc = nextDoc,
                            canReturnToLibrary = initialDoc == null,
                            scroll = scroll,
                            onLinkClick = { url -> handleLink(url) },
                            onOpenLibrary = { showIndex = true },
                            onNext = { target -> openDoc(target) },
                        )
                    }
                }
            }
        }
    }
}

// ── 顶栏（目录 / 阅读共用）：返回 + 眉题 + 标题 + 语言分段（+ 可选「目录」）────────

@Composable
private fun LegalTopBar(
    kicker: String,
    title: String,
    titleStyle: TextStyle,
    language: LegalLanguage,
    onLanguageChange: (LegalLanguage) -> Unit,
    onBack: () -> Unit,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val c = Paper.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconGlyphButton(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "返回",
            onClick = onBack,
            tint = c.ink2,
            size = 32.dp,
        )
        Spacer(Modifier.width(4.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Kicker(kicker)
                if (actionLabel != null && onAction != null) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = actionLabel,
                        style = AppText.tagline.copy(fontWeight = FontWeight.Medium),
                        color = c.accent,
                        maxLines = 1,
                        modifier = Modifier
                            .clip(TwoFAShapes.row)
                            .clickable(onClick = onAction)
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                style = titleStyle,
                color = c.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.width(8.dp))
        SegmentedControl(
            options = LegalLanguage.entries,
            current = language,
            labelOf = { it.label },
            onSelect = onLanguageChange,
        )
    }
}

// ── 目录模式：Hero / 2 列文档卡 / 页脚 ─────────────────────────────────────

@Composable
private fun LibraryHero() {
    val c = Paper.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        Kicker("LEGAL LIBRARY")
        Spacer(Modifier.height(8.dp))
        Text(
            text = "法律与规则",
            style = AppText.display,
            color = c.ink,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "6 份文档 · 随应用打包 · 只读本地",
            style = AppText.body,
            color = c.ink2,
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MetaChip(
                text = "法律修订 ${SettingsRepository.LEGAL_REVISION}",
                accent = true,
                dotColor = c.accent,
            )
            MetaChip(text = "中英双语")
            MetaChip(text = "离线可读")
        }
    }
}

@Composable
private fun LibraryGrid(
    language: LegalLanguage,
    onOpen: (LegalDoc) -> Unit,
) {
    val docs = LegalDocs.items
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        docs.chunked(2).forEach { rowDocs ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                rowDocs.forEach { item ->
                    DocCard(
                        modifier = Modifier.weight(1f),
                        item = item,
                        language = language,
                        onClick = { onOpen(item) },
                    )
                }
                if (rowDocs.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

// 文档卡：编号方块 + 主标题（当前语言）+ 副标题（另一语言）+ 摘要 + 箭头；整卡可点、按压缩放 0.985。
@Composable
private fun DocCard(
    item: LegalDoc,
    language: LegalLanguage,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Paper.colors
    val interactionSource = remember { MutableInteractionSource() }
    // 中文标题 + 英文副标题（EN 模式主副互换），语言切换即时刷新卡片文案
    val primaryTitle = item.title(language)
    val secondaryTitle = when (language) {
        LegalLanguage.ZH -> item.titleEn
        LegalLanguage.EN -> item.titleZh
    }
    Column(
        modifier = modifier
            .heightIn(min = 176.dp)
            .pressScale(interactionSource = interactionSource, pressedScale = 0.985f)
            .clip(TwoFAShapes.dialog)
            .background(c.surface)
            .border(1.dp, c.hairlineStrong, TwoFAShapes.dialog)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LabelTile(text = LegalDocs.indexLabel(item), size = 34.dp)
            Spacer(Modifier.weight(1f))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = c.ink4,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = primaryTitle,
            style = AppText.subheading,
            color = c.ink,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = secondaryTitle,
            style = AppText.tagline,
            color = c.ink3,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = item.desc(language),
            style = AppText.tagline,
            color = c.ink3,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LibraryFooter(onOpenRepo: () -> Unit) {
    val c = Paper.colors
    Column(modifier = Modifier.fillMaxWidth()) {
        RulerLine(ticks = 26, accentEvery = 5)
        Spacer(Modifier.height(12.dp))
        Text(
            text = "所有文档随应用打包、离线可读；正文以仓库 legal/ 目录为准，本页只提供查阅入口。",
            style = AppText.secondary,
            color = c.ink3,
        )
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SecondaryActionButton(
                text = "在 GitHub 查看仓库",
                onClick = onOpenRepo,
                height = 38.dp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = "legal / main",
                style = AppText.tagline.copy(fontFeatureSettings = "tnum"),
                color = c.ink4,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "法律修订 ${SettingsRepository.LEGAL_REVISION} · 接受记录只保存在本机",
            style = AppText.tagline,
            color = c.ink4,
        )
    }
}

// ── 阅读模式：loading / 错误 / 正文 ────────────────────────────────────────

@Composable
private fun LegalLoading() {
    val c = Paper.colors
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

@Composable
private fun LegalError(message: String, onRetry: () -> Unit) {
    val c = Paper.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 28.dp),
    ) {
        BrandPanel(
            modifier = Modifier.fillMaxWidth(),
            shape = TwoFAShapes.dialog,
            color = c.surface,
            borderColor = c.hairlineStrong,
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
                Kicker("LEGAL / ERROR")
                Spacer(Modifier.height(6.dp))
                Text("无法打开这份文档", style = AppText.subheading, color = c.ink)
                Spacer(Modifier.height(6.dp))
                Text(message, style = AppText.reading, color = c.ink3)
                Spacer(Modifier.height(14.dp))
                SecondaryActionButton(
                    text = "重试",
                    onClick = onRetry,
                    height = 38.dp,
                )
            }
        }
    }
}

@Composable
private fun LegalReader(
    doc: LegalDoc,
    language: LegalLanguage,
    indexLabel: String,
    markdown: String,
    fallbackZh: Boolean,
    nextDoc: LegalDoc?,
    canReturnToLibrary: Boolean,
    scroll: ScrollState,
    onLinkClick: (String) -> Unit,
    onOpenLibrary: () -> Unit,
    onNext: (LegalDoc) -> Unit,
) {
    val c = Paper.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 32.dp),
    ) {
        if (fallbackZh) {
            FallbackZhBanner()
            Spacer(Modifier.height(10.dp))
        }
        PaperReaderCard(
            doc = doc,
            language = language,
            indexLabel = indexLabel,
            markdown = markdown,
            nextDoc = nextDoc,
            canReturnToLibrary = canReturnToLibrary,
            onLinkClick = onLinkClick,
            onOpenLibrary = onOpenLibrary,
            onNext = onNext,
        )
    }
}

// 英文资产读取失败时回退中文的提示条（语义色 warn，非错误红）。
@Composable
private fun FallbackZhBanner() {
    val c = Paper.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(TwoFAShapes.control)
            .background(c.warnTint)
            .border(1.dp, c.warnLine, TwoFAShapes.control)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "English 版本读取失败，已回退显示中文。",
            style = AppText.tagline,
            color = c.warn,
        )
    }
}

// 纸张阅读卡：文档 meta 带 → 标尺 → Markdown 正文（H1 由 Markdown 渲染，不重复大标题）→ 文档尾。
@Composable
private fun PaperReaderCard(
    doc: LegalDoc,
    language: LegalLanguage,
    indexLabel: String,
    markdown: String,
    nextDoc: LegalDoc?,
    canReturnToLibrary: Boolean,
    onLinkClick: (String) -> Unit,
    onOpenLibrary: () -> Unit,
    onNext: (LegalDoc) -> Unit,
) {
    val c = Paper.colors
    // 副标题 = 另一语言标题（ZH → English subtitle；EN → 中文副标题）
    val secondaryTitle = when (language) {
        LegalLanguage.ZH -> doc.titleEn
        LegalLanguage.EN -> doc.titleZh
    }
    BrandPanel(
        modifier = Modifier.fillMaxWidth(),
        shape = TwoFAShapes.dialog,
        color = c.surface,
        borderColor = c.hairlineStrong,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
        ) {
            // ── 文档 meta 带 ──
            Row(verticalAlignment = Alignment.Top) {
                LabelTile(text = indexLabel, size = 36.dp, accent = true)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Kicker("LEGAL / $indexLabel")
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = secondaryTitle,
                        style = AppText.itemTitle,
                        color = c.ink,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = doc.desc(language),
                        style = AppText.tagline,
                        color = c.ink3,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MetaChip(
                    text = "法律修订 ${SettingsRepository.LEGAL_REVISION}",
                    accent = true,
                    dotColor = c.accent,
                )
                MetaChip(text = "中英双语")
                MetaChip(text = "只读本地")
            }
            Spacer(Modifier.height(14.dp))
            RulerLine(ticks = 28)
            Spacer(Modifier.height(14.dp))
            MarkdownText(
                markdown = markdown,
                onLinkClick = onLinkClick,
            )
            Spacer(Modifier.height(16.dp))
            RulerLine(ticks = 24)
            Spacer(Modifier.height(12.dp))
            // ── 文档尾：下一份 / 返回文档库 / 结束标记 ──
            if (nextDoc != null) {
                Kicker("NEXT / 下一份", leadingRule = false, color = c.ink4)
                Spacer(Modifier.height(3.dp))
                Text(
                    text = nextDoc.title(language),
                    style = AppText.subheading,
                    color = c.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(12.dp))
            } else {
                Text(
                    text = "已读完全部 6 份文档。",
                    style = AppText.tagline,
                    color = c.ink4,
                )
                Spacer(Modifier.height(12.dp))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (canReturnToLibrary) {
                    SecondaryActionButton(
                        text = "返回文档库",
                        onClick = onOpenLibrary,
                        height = 38.dp,
                    )
                }
                if (nextDoc != null) {
                    PrimaryActionButton(
                        text = "下一份",
                        onClick = { onNext(nextDoc) },
                        height = 38.dp,
                    )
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
