package com.two.pyramid.converter.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.two.pyramid.converter.ui.motion.pressScale
import com.two.pyramid.converter.ui.theme.AppText
import com.two.pyramid.converter.ui.theme.Paper
import com.two.pyramid.converter.ui.theme.TwoFAShapes

// ══ 编辑排版基础件（2.7.0，首页 / OOBE / 法律阅读器共用）══════════════════
//
// 目标（见 docs/ui-2.7.md）：在不换色系、不加投影、不用蓝色的前提下，给 Android
// 页面补上桌面 Precision Geometry 的「编辑感」：
//   * 大字 + 大编号 + 标尺/阶梯/十字装饰建立层级与质感（结构先于装饰）；
//   * 纸面 + 发丝线 + 墨色舞台块形成一页一个重色锚点；
//   * 卡片圆角从 8dp 提到 12dp（TwoFAShapes.dialog），内边距 18–20dp；
//   * 装饰全部由 Canvas 绘制（无图片资产、无第三方库），颜色只用 Paper 令牌。

// 短横线 + 大写小标：编辑排版里的「眉题」。
@Composable
fun Kicker(
    text: String,
    modifier: Modifier = Modifier,
    color: Color? = null,
    leadingRule: Boolean = true,
    ruleColor: Color? = null,
) {
    val c = Paper.colors
    val tint = color ?: c.ink3
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        if (leadingRule) {
            Box(
                modifier = Modifier
                    .width(14.dp)
                    .height(1.dp)
                    .background(ruleColor ?: tint.copy(alpha = 0.55f)),
            )
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text.uppercase(),
            style = AppText.label,
            color = tint,
            maxLines = 1,
        )
    }
}

// 标尺分隔线：一条基线 + 等距刻度，每 accentEvery 格用 accent 抬一下。
// 用于 hero 与正文之间、首页页脚上方，替代单调的 1dp 发丝线。
@Composable
fun RulerLine(
    modifier: Modifier = Modifier,
    ticks: Int = 28,
    color: Color? = null,
    accentEvery: Int = 4,
) {
    val c = Paper.colors
    val line = color ?: c.hairlineStrong
    Canvas(modifier.fillMaxWidth().height(10.dp)) {
        val n = ticks.coerceAtLeast(2)
        val sw = 1.dp.toPx()
        val baseY = size.height - sw
        val step = size.width / (n - 1)
        drawLine(
            color = line.copy(alpha = line.alpha * 0.6f),
            start = Offset(0f, baseY),
            end = Offset(size.width, baseY),
            strokeWidth = sw,
        )
        for (i in 0 until n) {
            val x = i * step
            val major = i % accentEvery.coerceAtLeast(1) == 0
            val h = if (major) 7.dp.toPx() else 4.dp.toPx()
            drawLine(
                color = if (major) c.accent.copy(alpha = 0.55f) else line,
                start = Offset(x, baseY - h),
                end = Offset(x, baseY),
                strokeWidth = sw,
            )
        }
    }
}

// 阶梯水印：桌面 StageBackdrop / Home deco-steps 的等价物；No semantics，纯装饰。
@Composable
fun StairMark(
    modifier: Modifier = Modifier,
    color: Color? = null,
    accent: Color? = null,
    steps: Int = 6,
) {
    val c = Paper.colors
    val line = color ?: c.deco
    val hot = accent ?: c.accent
    Canvas(modifier) {
        val n = steps.coerceAtLeast(2)
        val sw = 1.dp.toPx()
        val stepW = size.width / n
        val stepH = size.height / n
        for (i in 0 until n) {
            val x0 = i * stepW
            val y = size.height - (i + 1) * stepH
            drawLine(line, Offset(x0, size.height), Offset(x0, y), sw)
            drawLine(line, Offset(x0, y), Offset(x0 + stepW, y), sw)
        }
        drawCircle(hot, radius = 1.6.dp.toPx(), center = Offset(size.width - stepW * 0.5f, 0f))
    }
}

// 十字准星：首页品牌块右侧的精密几何装饰。
@Composable
fun CrosshairMark(
    modifier: Modifier = Modifier,
    color: Color? = null,
    accent: Color? = null,
) {
    val c = Paper.colors
    val line = color ?: c.hairlineStrong
    val hot = accent ?: c.accent
    Canvas(modifier) {
        val sw = 1.dp.toPx()
        val ctr = center
        val r = size.minDimension * 0.34f
        drawCircle(color = line, radius = r, center = ctr, style = Stroke(sw))
        drawLine(line, Offset(ctr.x - size.width * 0.48f, ctr.y), Offset(ctr.x + size.width * 0.48f, ctr.y), sw)
        drawLine(line, Offset(ctr.x, ctr.y - size.height * 0.48f), Offset(ctr.x, ctr.y + size.height * 0.48f), sw)
        drawCircle(color = hot, radius = 1.4.dp.toPx(), center = ctr)
    }
}

// 图标方块：surface3 + 发丝线 + 6dp 圆角；用于入口卡 / 规则行。
@Composable
fun IconTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    background: Color? = null,
    size: Dp = 38.dp,
) {
    val c = Paper.colors
    Box(
        modifier = modifier
            .size(size)
            .clip(TwoFAShapes.row)
            .background(background ?: c.surface3)
            .border(1.dp, c.hairlineStrong, TwoFAShapes.row),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint ?: c.ink2,
            modifier = Modifier.size(size * 0.46f),
        )
    }
}

// 编号/缩写方块：01–06、DIR、MIT 等；比图标更「编辑排版」。
@Composable
fun LabelTile(
    text: String,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
    accent: Boolean = false,
) {
    val c = Paper.colors
    Box(
        modifier = modifier
            .size(size)
            .clip(TwoFAShapes.row)
            .background(if (accent) c.accentWash else c.surface3)
            .border(1.dp, if (accent) c.accentLine else c.hairlineStrong, TwoFAShapes.row),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = AppText.numeric.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.6.sp,
            ),
            color = if (accent) c.accent else c.ink2,
            maxLines = 1,
        )
    }
}

// 元信息胶囊：v2.7.0 / BUILD 27000 / PURE / 生效 2026-12-20。
// onAccent = true 时用于墨色舞台块（InkStage）内：半透明 onAccent 底 + onAccent 字。
@Composable
fun MetaChip(
    text: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
    onAccent: Boolean = false,
    dotColor: Color? = null,
) {
    val c = Paper.colors
    val bg = when {
        onAccent -> c.onAccent.copy(alpha = 0.14f)
        accent -> c.accentWash
        else -> c.surface2
    }
    val border = when {
        onAccent -> c.onAccent.copy(alpha = 0.22f)
        accent -> c.accentLine
        else -> c.hairline
    }
    val fg = when {
        onAccent -> c.onAccent
        accent -> c.accent
        else -> c.ink2
    }
    Row(
        modifier = modifier
            .clip(TwoFAShapes.row)
            .background(bg)
            .border(1.dp, border, TwoFAShapes.row)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(dotColor),
            )
            Spacer(Modifier.width(5.dp))
        }
        Text(
            text = text,
            style = AppText.label.copy(fontSize = 10.sp, letterSpacing = 0.08.em),
            color = fg,
            maxLines = 1,
        )
    }
}

// 指标块：大数字 + 眉题 + 说明。放在 2×2 卡片或首页状态条里。
@Composable
fun MetricTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    desc: String? = null,
    accent: Boolean = false,
) {
    val c = Paper.colors
    Column(modifier = modifier) {
        Text(
            text = value,
            style = AppText.numeral.copy(fontSize = 28.sp, lineHeight = 30.sp),
            color = if (accent) c.accent else c.ink,
            maxLines = 1,
        )
        Spacer(Modifier.height(4.dp))
        Kicker(label, leadingRule = false, color = c.ink2)
        if (!desc.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(desc, style = AppText.tagline, color = c.ink3)
        }
    }
}

// 墨色舞台块：accent 底 + 顶部高光 + 斜线暗纹 + 阶梯水印；整卡可按压。
// 首页主 CTA / OOBE 完成步的视觉锚点；不支持 onClick 时纯展示。
@Composable
fun InkStage(
    modifier: Modifier = Modifier,
    shape: Shape = TwoFAShapes.dialog,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = Paper.colors
    val interactionSource = remember { MutableInteractionSource() }
    var boxModifier = modifier
        .clip(shape)
        .background(c.accent)
    if (onClick != null) {
        boxModifier = boxModifier
            .pressScale(interactionSource = interactionSource, pressedScale = 0.985f)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
    }
    Box(modifier = boxModifier.border(1.dp, c.onAccent.copy(alpha = 0.10f), shape)) {
        Canvas(Modifier.matchParentSize()) {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(c.onAccent.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset(size.width * 0.86f, size.height * 0.06f),
                    radius = size.maxDimension * 1.1f,
                ),
            )
            val hatch = c.onAccent.copy(alpha = 0.06f)
            var i = 0
            while (i < 8) {
                val x = size.width * 0.02f + i * size.width * 0.06f
                drawLine(
                    color = hatch,
                    start = Offset(x, size.height),
                    end = Offset(x + size.height * 0.55f, size.height * 0.30f),
                    strokeWidth = 1.dp.toPx(),
                )
                i++
            }
        }
        StairMark(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 12.dp)
                .size(104.dp, 58.dp),
            color = c.onAccent.copy(alpha = 0.16f),
            accent = c.onAccent.copy(alpha = 0.55f),
            steps = 6,
        )
        content()
    }
}
