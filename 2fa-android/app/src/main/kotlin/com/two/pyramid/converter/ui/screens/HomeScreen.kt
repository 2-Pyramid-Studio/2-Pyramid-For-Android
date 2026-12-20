package com.two.pyramid.converter.ui.screens

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.two.pyramid.converter.BuildConfig
import com.two.pyramid.converter.history.HistoryRepository
import com.two.pyramid.converter.native.RustNative
import com.two.pyramid.converter.queue.QueueItem
import com.two.pyramid.converter.queue.QueueRepository
import com.two.pyramid.converter.settings.SettingsRepository
import com.two.pyramid.converter.ui.components.BrandHeader
import com.two.pyramid.converter.ui.components.BrandPanel
import com.two.pyramid.converter.ui.components.CrosshairMark
import com.two.pyramid.converter.ui.components.IconTile
import com.two.pyramid.converter.ui.components.InkStage
import com.two.pyramid.converter.ui.components.Kicker
import com.two.pyramid.converter.ui.components.MetaChip
import com.two.pyramid.converter.ui.components.RulerLine
import com.two.pyramid.converter.ui.motion.PageStagger
import com.two.pyramid.converter.ui.motion.pressScale
import com.two.pyramid.converter.ui.theme.AppText
import com.two.pyramid.converter.ui.theme.Paper
import com.two.pyramid.converter.ui.theme.TwoFAShapes
import com.two.pyramid.converter.util.SafUtils

// ══ Home（2.7.0 编辑排版重做）══════════════════════════════════════════
//
// 结构（自上而下，左右 20dp）：
//   1 品牌头（BrandHeader + 十字准星 + 版本/构建/渠道 meta）
//   2 墨色舞台块（InkStage）：WORKBENCH / 01 + 大标题「开始转换」+ 一行说明
//     + 三指标 + 胶囊 CTA + 阶梯水印；整卡可点
//   3 状态条（纸面 3 列）：当前输出目录 / 队列 / 引擎（就绪·转换中 + convert-core）
//   4 快捷入口：历史记录（ARCHIVE / 02，显示条数）与设置（PREFERENCES / 03）
//   5 标尺 + 页脚：本地处理 · 无账号 · 无遥测 ｜ BUILD / 版本
//
// 响应式：
//   * 可用高度 ≥ 600dp：弹性布局——墨色舞台块占满固定区块之后的剩余高度（大屏更「舞台」）；
//   * 可用高度 < 600dp（小屏 / 分屏 / 大字号）：整页可滚动，舞台块固定 300dp，
//     避免为了让舞台块撑满而把标题或 CTA 挤掉。固定区块尺寸在两种模式下一致。
//
// 视觉语言见 docs/ui-2.7.md：暖纸墨、无投影、无蓝色、字重 ≤600（品牌名除外）、
// 12dp 卡片圆角、发丝线与 20dp 留白；强调色只用于墨色舞台块与图标/选中点缀。
// 动效沿用 2.6.0：PageStagger(index=0..5) 错峰、按压缩放（0.985）；减少动效由 primitives 处理。

private const val HOME_FLEX_MIN_HEIGHT_DP = 600
private val HOME_SCROLL_HERO_HEIGHT = 300.dp

@Composable
fun HomeScreen(
    onStartConvert: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val appVersion = remember { BuildConfig.VERSION_NAME }
    val buildNumber = remember { BuildConfig.BUILD_NUMBER }
    val isNet = BuildConfig.UPDATER_ENABLED
    val ctx = LocalContext.current
    val outputPath by SettingsRepository.outputPath.collectAsState()
    val queue by QueueRepository.items.collectAsState()
    val history by HistoryRepository.records.collectAsState()
    val coreVersion = remember { runCatching { RustNative.convertCoreVersion() }.getOrNull() }
    val running = queue.count { it.status is QueueItem.Status.Running }
    val outputLabel = remember(outputPath, ctx) { SafUtils.displayOutputDir(ctx, outputPath) }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val flex = maxHeight >= HOME_FLEX_MIN_HEIGHT_DP.dp
        if (flex) {
            HomeSections(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                flexHero = true,
                heroHeight = 0.dp,
                appVersion = appVersion,
                buildNumber = buildNumber,
                isNet = isNet,
                outputLabel = outputLabel,
                outputChosen = outputPath.isNotBlank(),
                historyCount = history.size,
                running = running,
                queueSize = queue.size,
                coreVersion = coreVersion,
                onStartConvert = onStartConvert,
                onOpenHistory = onOpenHistory,
                onOpenSettings = onOpenSettings,
            )
        } else {
            HomeSections(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                flexHero = false,
                heroHeight = HOME_SCROLL_HERO_HEIGHT,
                appVersion = appVersion,
                buildNumber = buildNumber,
                isNet = isNet,
                outputLabel = outputLabel,
                outputChosen = outputPath.isNotBlank(),
                historyCount = history.size,
                running = running,
                queueSize = queue.size,
                coreVersion = coreVersion,
                onStartConvert = onStartConvert,
                onOpenHistory = onOpenHistory,
                onOpenSettings = onOpenSettings,
                bottomPadding = 16.dp,
            )
        }
    }
}

@Composable
private fun HomeSections(
    modifier: Modifier,
    flexHero: Boolean,
    heroHeight: Dp,
    appVersion: String,
    buildNumber: Int,
    isNet: Boolean,
    outputLabel: String,
    outputChosen: Boolean,
    historyCount: Int,
    running: Int,
    queueSize: Int,
    coreVersion: String?,
    onStartConvert: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    bottomPadding: Dp = 10.dp,
) {
    Column(modifier = modifier) {
        Spacer(Modifier.height(14.dp))

        PageStagger(index = 0) {
            BrandHeader(
                tagline = "Modern Universal Multi-Version Resource Pack Converter",
                meta = "for Android · v$appVersion · BUILD $buildNumber · " +
                    (if (isNet) "net" else "pure"),
                trailing = { CrosshairMark(modifier = Modifier.size(30.dp)) },
            )
        }

        Spacer(Modifier.height(14.dp))

        // 弹性主舞台（大屏占满剩余高度）；小屏固定 300dp 并可整页滚动。
        val heroModifier = if (flexHero) {
            Modifier
                .weight(1f)
                .fillMaxWidth()
        } else {
            Modifier
                .fillMaxWidth()
                .height(heroHeight)
        }
        PageStagger(index = 1, modifier = heroModifier) {
            HeroStage(isNet = isNet, onStartConvert = onStartConvert)
        }

        Spacer(Modifier.height(12.dp))

        PageStagger(index = 2) {
            StatusStrip(
                outputLabel = outputLabel,
                outputChosen = outputChosen,
                running = running,
                queueSize = queueSize,
                coreVersion = coreVersion,
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PageStagger(index = 3, modifier = Modifier.weight(1f)) {
                NavCard(
                    index = "02",
                    icon = Icons.Filled.History,
                    kicker = "ARCHIVE",
                    title = "历史记录",
                    desc = if (historyCount == 0) "还没有转换记录" else "$historyCount 条转换记录",
                    onClick = onOpenHistory,
                )
            }
            PageStagger(index = 4, modifier = Modifier.weight(1f)) {
                NavCard(
                    index = "03",
                    icon = Icons.Filled.Settings,
                    kicker = "PREFERENCES",
                    title = "设置",
                    desc = "外观 · 目录 · 法律",
                    onClick = onOpenSettings,
                )
            }
        }

        Spacer(Modifier.height(12.dp))

        PageStagger(index = 5) {
            Column(modifier = Modifier.fillMaxWidth()) {
                RulerLine(ticks = 30, accentEvery = 5)
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "本地处理 · 无账号 · 无遥测",
                        style = AppText.tagline,
                        color = Paper.colors.ink3,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = "v$appVersion · BUILD $buildNumber",
                        style = AppText.numeric,
                        color = Paper.colors.ink4,
                    )
                }
            }
        }
        Spacer(Modifier.height(bottomPadding))
    }
}

// ── 墨色舞台块：首页唯一重色锚点 ─────────────────────────────────────────

@Composable
private fun HeroStage(
    isNet: Boolean,
    onStartConvert: () -> Unit,
) {
    val c = Paper.colors
    InkStage(
        modifier = Modifier.fillMaxSize(),
        onClick = onStartConvert,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            // 舞台块 < 270dp 时隐藏指标行，保证标题 + 说明 + CTA 不挤（小屏/滚动布局）。
            val compact = maxHeight < 270.dp
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Kicker(
                            text = "WORKBENCH / 01",
                            color = c.onAccent.copy(alpha = 0.74f),
                            ruleColor = c.onAccent.copy(alpha = 0.50f),
                        )
                        Spacer(Modifier.weight(1f))
                        MetaChip(
                            text = if (isNet) "NET" else "PURE",
                            onAccent = true,
                            dotColor = c.onAccent.copy(alpha = 0.86f),
                        )
                    }
                    Spacer(Modifier.height(if (compact) 8.dp else 12.dp))
                    Text(
                        text = "开始转换",
                        style = AppText.display,
                        color = c.onAccent,
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "选择 .zip 资源包 → 选定目标版本 → 写入固定输出目录；不写回、不改动源包。",
                        style = AppText.body,
                        color = c.onAccent.copy(alpha = 0.82f),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (!compact) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HeroStat(value = "28", label = "目标版本")
                        HeroDivider()
                        HeroStat(value = "8", label = "转换开关")
                        HeroDivider()
                        HeroStat(value = "0", label = "上传 / 遥测")
                    }
                }

                // 胶囊 CTA：整卡可点；这里只做视觉按钮，不单独接收点击（避免嵌套 clickable）。
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .clip(TwoFAShapes.control)
                        .background(c.onAccent.copy(alpha = 0.14f))
                        .border(1.dp, c.onAccent.copy(alpha = 0.22f), TwoFAShapes.control)
                        .padding(start = 16.dp, end = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "选择 .zip 资源包",
                        style = AppText.buttonStrong,
                        color = c.onAccent,
                    )
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(c.onAccent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = c.accent,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroStat(value: String, label: String) {
    val c = Paper.colors
    Column {
        Text(
            text = value,
            style = AppText.numeral.copy(fontSize = 22.sp, lineHeight = 24.sp),
            color = c.onAccent,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label.uppercase(),
            style = AppText.label.copy(fontSize = 9.5.sp, letterSpacing = 0.12.em),
            color = c.onAccent.copy(alpha = 0.70f),
            maxLines = 1,
        )
    }
}

@Composable
private fun HeroDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 14.dp)
            .width(1.dp)
            .height(28.dp)
            .background(Paper.colors.onAccent.copy(alpha = 0.18f)),
    )
}

// ── 状态条：输出目录 / 队列 / 引擎 ───────────────────────────────────────

@Composable
private fun StatusStrip(
    outputLabel: String,
    outputChosen: Boolean,
    running: Int,
    queueSize: Int,
    coreVersion: String?,
) {
    val c = Paper.colors
    BrandPanel(
        modifier = Modifier
            .fillMaxWidth()
            .height(78.dp),
        shape = TwoFAShapes.dialog,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusCell(
                modifier = Modifier.weight(1.25f),
                kicker = "OUTPUT",
                value = outputLabel,
                sub = if (outputChosen) "固定输出目录" else "尚未选择",
                dotColor = if (outputChosen) c.ok else c.warn,
            )
            StatusDivider()
            StatusCell(
                modifier = Modifier.weight(0.9f),
                kicker = "QUEUE",
                value = if (running > 0) "$running 个进行中" else "空闲",
                sub = "${queueSize} 项队列",
                dotColor = if (running > 0) c.accent else c.ink4,
            )
            StatusDivider()
            StatusCell(
                modifier = Modifier.weight(1.05f),
                kicker = "ENGINE",
                value = if (running > 0) "转换中" else "就绪",
                sub = "core ${coreVersion ?: "—"}",
                dotColor = if (running > 0) c.accent else c.ok,
            )
        }
    }
}

@Composable
private fun StatusCell(
    kicker: String,
    value: String,
    sub: String,
    dotColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    val c = Paper.colors
    Column(
        modifier = modifier.padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Kicker(kicker, leadingRule = false, color = c.ink4)
        Spacer(Modifier.height(3.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = value,
                style = AppText.body.copy(fontWeight = FontWeight.Medium, lineHeight = 17.sp),
                color = c.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = sub,
            style = AppText.tagline,
            color = c.ink3,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StatusDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(36.dp)
            .background(Paper.colors.hairline),
    )
}

// ── 快捷入口卡 ──────────────────────────────────────────────────────────

@Composable
private fun NavCard(
    index: String,
    icon: ImageVector,
    kicker: String,
    title: String,
    desc: String,
    onClick: () -> Unit,
) {
    val c = Paper.colors
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(126.dp)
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
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconTile(
                icon = icon,
                tint = c.accent,
                background = c.accentWash,
                size = 34.dp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text = index,
                style = AppText.numeric.copy(fontWeight = FontWeight.Medium),
                color = c.ink4,
            )
        }
        Column {
            Kicker(kicker, leadingRule = false, color = c.ink4)
            Spacer(Modifier.height(3.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = title, style = AppText.subheading, color = c.ink, maxLines = 1)
                Spacer(Modifier.weight(1f))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = c.ink4,
                    modifier = Modifier.size(15.dp),
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = desc,
                style = AppText.tagline,
                color = c.ink3,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
