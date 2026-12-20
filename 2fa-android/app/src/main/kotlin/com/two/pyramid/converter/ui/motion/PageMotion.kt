package com.two.pyramid.converter.ui.motion

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.two.pyramid.converter.ui.theme.Motion
import com.two.pyramid.converter.ui.theme.motion
import kotlinx.coroutines.delay

// ══ 页面级动效（2.6.0，对齐桌面 App.vue / motion-design.md）════════════════
//
// 桌面：
//   * 页面切换：旧页 opacity 260 ease-in + blur→10px（160ms）；新页 opacity 240 ease-out
//     + blur 4px→0；两页同帧交叠。
//   * 内容错峰：直接子块 460ms spring，延迟 40ms + 42ms×i，位移 22px；方向随前进/返回。
//
// Android：
//   * NavHost 负责 240/260 的 opacity 交叉；[PageTransitionFrame] 负责进/出 blur；
//   * [PageStagger] 负责内容错峰；方向来自 [LocalPageMotion]；
//   * 错峰只对「页面进入窗口」内组合的块生效（epoch 守卫），LazyColumn 滚动后新组合的
//     行直接显示，避免长列表逐条延迟点亮；OOBE 等自管入场处可传 force=true。
//   * 减少动效：blur 不装、错峰直接渲染（不是压到 0ms 再播）。

/** 页面进入窗口（慢档最坏：起点 30 + 步进 62×9 + 460 ≈ 1048ms；留余量给 OOBE/列表）。 */
private const val PAGE_ENTRY_WINDOW_MS = 1400L

/**
 * 页面级上下文：当前路由、导航方向（+1 前进 / -1 返回，决定错峰上移方向）、
 * 本次进入的时间戳（供 Lazy 列表判断是否属于首屏入场）。
 */
data class PageMotionState(
    val route: String = "",
    val direction: Int = 1,
    val epochMs: Long = SystemClock.uptimeMillis(),
)

val LocalPageMotion = compositionLocalOf { PageMotionState() }

/**
 * 页面根包装：进场 blur 4px→0（pageEnterMs ease-out），离场 blur 0→10px（pageBlurMs ease-in）。
 *
 * NavHost 在 exitTransition 期间仍保留旧页面组合，因此通过 `currentRoute != route`
 * 即可驱动旧页离场 blur；页面切换本身由 NavHost 的 fade 240/260 完成。减少动效时不加 blur。
 */
@Composable
fun PageTransitionFrame(
    route: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val m = motion
    val pageState = LocalPageMotion.current
    val active = pageState.route == route
    val blurRadius = remember { Animatable(0f) }
    var entered by remember { mutableStateOf(false) }

    LaunchedEffect(active, m.reduced, m.speedScale) {
        // 减少动效：不装 blur（若正在动画中，直接归零）。
        if (m.pageEnterBlurPx() <= 0f || m.pageBlurPx() <= 0f) {
            blurRadius.snapTo(0f)
            if (active) entered = true
            return@LaunchedEffect
        }
        if (active) {
            if (!entered) {
                entered = true
                blurRadius.snapTo(m.pageEnterBlurPx())
            }
            blurRadius.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = m.pageEnterMs().coerceAtLeast(1),
                    easing = Motion.easeOut,
                ),
            )
        } else if (entered) {
            blurRadius.animateTo(
                targetValue = m.pageBlurPx(),
                animationSpec = tween(
                    durationMillis = m.pageBlurMs().coerceAtLeast(1),
                    easing = Motion.easeIn,
                ),
            )
        }
    }

    val radius = blurRadius.value
    val boxModifier = if (radius > 0.05f) {
        modifier.fillMaxSize().blur(radius.dp)
    } else {
        modifier.fillMaxSize()
    }
    Box(modifier = boxModifier) { content() }
}

/**
 * 内容错峰入场（桌面 stagger-rise）：延迟 = 起点 + index×步进，时长/位移按速率档，
 * 默认 spring 曲线；`riseDp` 可覆盖位移（OOBE 舞台用 10dp + ease-out），`spring=false`
 * 时用 ease-out；减少动效直接显示。
 *
 * `force=true` 时忽略 epoch 守卫（OOBE 步骤内容在进入数秒后才组合仍需入场）。
 */
@Composable
fun PageStagger(
    index: Int,
    modifier: Modifier = Modifier,
    riseDp: Float? = null,
    spring: Boolean = true,
    force: Boolean = false,
    content: @Composable () -> Unit,
) {
    val m = motion
    val pageState = LocalPageMotion.current
    if (m.reduced) {
        Box(modifier = modifier) { content() }
        return
    }
    val spec = m.staggerSpec(index, riseOverrideDp = riseDp)
    if (spec.durationMs <= 0) {
        Box(modifier = modifier) { content() }
        return
    }
    val eligible = remember(force) {
        val now = SystemClock.uptimeMillis()
        force || now - pageState.epochMs <= PAGE_ENTRY_WINDOW_MS
    }
    // 不属于首屏入场的项直接以可见态开始（不播 0ms/延迟动画）。
    val visibleState = remember { MutableTransitionState(!eligible) }
    LaunchedEffect(Unit) {
        if (eligible && !visibleState.targetState) {
            if (spec.delayMs > 0) delay(spec.delayMs.toLong())
            visibleState.targetState = true
        }
    }
    val density = LocalDensity.current
    val risePx = with(density) { (spec.riseDp * pageState.direction).dp.roundToPx() }
    val easing = if (spring) Motion.spring else Motion.easeOut
    val enterSpec = tween<Float>(durationMillis = spec.durationMs, easing = easing)
    AnimatedVisibility(
        visibleState = visibleState,
        modifier = modifier,
        enter = fadeIn(animationSpec = enterSpec) +
            slideInVertically(
                initialOffsetY = { risePx },
                animationSpec = tween(durationMillis = spec.durationMs, easing = easing),
            ),
    ) {
        content()
    }
}
