package com.two.pyramid.converter.ui.motion

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import com.two.pyramid.converter.ui.theme.Motion

// ══ 按压缩放（2.6.0，对齐桌面「按钮位移不超过 1–2px」「按压反馈保留」）════════
//
// 按下 90ms ease-out 缩到 pressedScale，松开 150ms 回弹；不受减少动效影响
// （桌面 §4：减少动效不等于删除状态，按钮按下反馈仍保留）。组件需把同一个
// interactionSource 传给 clickable，才能收到按下事件（同时保留 ripple）。

@Composable
fun Modifier.pressScale(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = Motion.pressScale,
    pressedMs: Int = 90,
    releaseMs: Int = 150,
): Modifier {
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) pressedScale else 1f,
        animationSpec = tween(
            durationMillis = if (pressed) pressedMs else releaseMs,
            easing = Motion.easeOut,
        ),
        label = "pressScale",
    )
    return this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}
