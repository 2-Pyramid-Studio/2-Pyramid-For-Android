package com.two.pyramid.converter.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.two.pyramid.converter.ui.theme.Paper

// ══ 舞台背景（2.7.0，对齐桌面 StageBackdrop）═══════════════════════════
//
// 桌面：暖白柔光渐变 + 12 级逐级缩小的阶梯台地 + 细斜线纹理 + 暗角 + 纸纹。
// Android：暖纸垂直渐变 + 顶部径向柔光 + 右下 7 级阶梯台地（1dp 发丝线 + 极淡面层）
// + 右侧细斜线 + 底部暗角。全部用 Canvas + Paper 令牌绘制，无图片、无第三方库；
// 强度克制（deco 浅色 9% / 深色 11%），保证首页 / OOBE / 法律阅读器文字可读。
// 背景固定在 MainActivity 最外层：切页面时背景不动，只有内容在换（与桌面一致）。

@Composable
fun StageBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val c = Paper.colors
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(c.backdropTop, c.backdropBottom),
                ),
            ),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            // 顶部柔光（对齐旧 PaperBackdrop 的 280dp 径向柔光）
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(c.backdropGlow, Color.Transparent),
                    center = Offset(size.width * 0.5f, 0f),
                    radius = size.height * 0.42f,
                ),
            )

            // 右下阶梯台地：自下而上 7 级，越靠右越高；极淡面层 + 1dp 发丝线。
            val steps = 7
            val topY = size.height * 0.60f
            val stepH = (size.height - topY) / steps
            val sw = 1.dp.toPx()
            for (i in 0 until steps) {
                val y = topY + i * stepH
                val x = size.width * (0.05f + i * 0.075f)
                drawRect(
                    color = c.panel1.copy(alpha = c.panel1.alpha * 0.45f),
                    topLeft = Offset(x, y),
                    size = Size(size.width - x, size.height - y),
                )
                drawLine(c.deco, Offset(x, y), Offset(size.width, y), sw)
                if (i < steps - 1) {
                    drawLine(c.deco, Offset(x, y), Offset(x, y + stepH), sw)
                }
            }

            // 右侧细斜线（约 30°），只在右半区，避免干扰左侧正文。
            val hatch = c.deco.copy(alpha = c.deco.alpha * 0.65f)
            var k = 0
            while (k < 18) {
                val x = size.width * 0.56f + k * size.width * 0.032f
                drawLine(
                    color = hatch,
                    start = Offset(x, size.height * 0.20f),
                    end = Offset(x + size.width * 0.13f, size.height * 0.54f),
                    strokeWidth = sw,
                )
                k++
            }

            // 底部暗角：让内容区与系统导航区自然收住。
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        c.ink.copy(alpha = if (c.isDark) 0.22f else 0.045f),
                    ),
                    startY = size.height * 0.72f,
                    endY = size.height,
                ),
            )
        }
        content()
    }
}
