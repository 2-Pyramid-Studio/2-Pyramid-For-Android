package com.two.pyramid.converter.ui.theme

import android.animation.ValueAnimator
import android.content.Context
import android.provider.Settings
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.two.pyramid.converter.settings.MotionMode
import kotlin.math.roundToInt

// ══ 动效 token（2.6.0 起对齐桌面 docs/motion-design.md）══════════════════
//
// 两层令牌：
//  1. 桌面「页面级」令牌——绝对时长表（正常/慢/快三档），只驱动页面进出、内容错峰、
//     页面 blur 与墨点揭示；由 Motion.pageSpec() 统一给出，页面间不会各走各的节奏。
//  2. 通用/状态反馈令牌——micro 150 / dialog 340/160（快捷 260/120）等固定值；
//     旧的 ms() 仍按动画速率倍数缩放，供既有组件平滑过渡。
//
// 减少动效语义（桌面 §4）：
//   装饰类（错峰 / 页面 blur / 墨点 / 进退出位移）—— 组件侧直接不装动画；
//   状态反馈（spinner / 进度 / 按钮按压 / 加载）—— 保留；
//   空间/位置变化（弹窗 / 抽屉）—— 瞬时到位，但保留短 opacity 交叉避免硬闪。
//
// 三档开关（MotionMode，设置 → 外观 → 界面动画）：
//   ON 始终播放；SYSTEM 跟随系统「移除动画」/ animator scale；OFF 关闭装饰动效。
// 优先级：SYSTEM 时看系统；ON/OFF 覆盖系统。

object Motion {
    // ── 通用 / 状态反馈（桌面 micro = 150ms）──
    const val micro = 150
    const val quick = 200
    const val base = 240
    const val baseAlt = 280
    const val slow = 320
    const val slowAlt = 360
    const val spin = 1000

    // ── 桌面页面级令牌（正常档）──
    const val pageEnter = 240
    const val pageLeave = 260
    const val pageBlurMs = 160
    const val pageBlurPx = 10f
    const val pageEnterBlurPx = 4f
    const val staggerDur = 460
    const val staggerStep = 42
    const val staggerBase = 40
    const val staggerRiseDp = 22f

    // ── 弹窗 / 面板 / 状态提示（桌面 §5）──
    const val dialogEnter = 340
    const val dialogLeave = 160
    const val dialogQuickEnter = 260
    const val dialogQuickLeave = 120
    const val toastEnter = 280
    const val toastLeave = 180

    // ── 墨水揭示（桌面 useTheme.ts / shared.css）──
    const val inkMin = 1080
    const val inkMax = 1300

    // ── 微交互：按下缩放（桌面按钮位移 ≤1–2px）──
    const val pressScale = 0.98f

    // 缓动：进场 / 退场 / 双向 / 位移与选中框弹簧 / 墨点
    val easeOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)
    val easeIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
    val easeInOut = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
    val spring = CubicBezierEasing(0.34f, 1.56f, 0.64f, 1f)
    val inkEase = CubicBezierEasing(0.45f, 0.05f, 0.25f, 1f)

    // 动画速率三档 → 倍数（沿用 2.1.0 起的持久化值域 1.4 / 1.0 / 0.7）
    const val SPEED_SLOW = 1.4f
    const val SPEED_NORMAL = 1.0f
    const val SPEED_FAST = 0.7f

    fun isValidSpeed(scale: Float): Boolean =
        scale in 0.5f..2.0f

    enum class Speed { SLOW, NORMAL, FAST }

    /** 1.4 / 1.0 / 0.7 → 慢 / 正常 / 快；中间值按阈值归档。 */
    fun speedOf(scale: Float): Speed = when {
        scale < 0.85f -> Speed.FAST
        scale > 1.2f -> Speed.SLOW
        else -> Speed.NORMAL
    }

    /**
     * 页面级令牌的完整规格（桌面三档表）。
     *
     * 慢：错峰 620 / 步进 62 / 起点 30 / 位移 30px / 页面 360·340 / blur 200ms；
     * 正常：460 / 42 / 40 / 22px / 260·240 / 160ms；
     * 快：320 / 26 / 0 / 14px / 200·180 / 100ms。
     */
    data class PageSpec(
        val pageEnterMs: Int,
        val pageLeaveMs: Int,
        val pageBlurMs: Int,
        val staggerDurMs: Int,
        val staggerStepMs: Int,
        val staggerBaseMs: Int,
        val staggerRiseDp: Float,
    )

    fun pageSpec(scale: Float): PageSpec = when (speedOf(scale)) {
        Speed.SLOW -> PageSpec(340, 360, 200, 620, 62, 30, 30f)
        Speed.FAST -> PageSpec(180, 200, 100, 320, 26, 0, 14f)
        Speed.NORMAL -> PageSpec(pageEnter, pageLeave, pageBlurMs, staggerDur, staggerStep, staggerBase, staggerRiseDp)
    }

    /** 单块内容错峰规格：延迟 = 起点 + index × 步进（可被 OOBE 舞台覆盖位移/起点）。 */
    data class StaggerSpec(val delayMs: Int, val durationMs: Int, val riseDp: Float)

    fun staggerSpec(
        index: Int,
        scale: Float,
        baseOverrideMs: Int? = null,
        riseOverrideDp: Float? = null,
    ): StaggerSpec {
        val p = pageSpec(scale)
        return StaggerSpec(
            delayMs = (baseOverrideMs ?: p.staggerBaseMs) + index.coerceAtLeast(0) * p.staggerStepMs,
            durationMs = p.staggerDurMs,
            riseDp = riseOverrideDp ?: p.staggerRiseDp,
        )
    }

    /** 墨点揭示时长：1080–1300ms 的确定性伪随机（随 seed 变化，便于复现/测试）。 */
    fun inkDurationMs(seed: Int): Int =
        inkMin + Math.floorMod(seed * 137 + 53, inkMax - inkMin + 1)
}

data class MotionTokens(
    val speedScale: Float = Motion.SPEED_NORMAL,
    val reduced: Boolean = false,
) {
    private val pageSpec: Motion.PageSpec get() = Motion.pageSpec(speedScale)

    // 装饰/普通动画时长：减少动效时直接 0（调用方应跳过动画而不是硬播 0ms 动画）。
    fun ms(token: Int): Int =
        if (reduced) 0 else (token * speedScale).roundToInt().coerceAtLeast(1)

    // 状态反馈（spinner / 进度）不受减少动效影响；速率仍生效。
    fun feedbackMs(token: Int = Motion.spin): Int =
        (token * speedScale).roundToInt().coerceAtLeast(1)

    // 空间/位置变化：减少动效时瞬时到位。
    fun spatialMs(token: Int = Motion.base): Int = ms(token)

    // 透明度交叉：减少动效时保留一段短淡化，避免硬闪。
    fun fadeMs(token: Int = Motion.quick): Int =
        if (reduced) Motion.micro / 2 else (token * speedScale).roundToInt().coerceAtLeast(1)

    fun <T> tweenOut(token: Int = Motion.base, delayMs: Int = 0): TweenSpec<T> =
        tween(durationMillis = ms(token), delayMillis = ms(delayMs), easing = Motion.easeOut)

    fun <T> tweenIn(token: Int = Motion.micro): TweenSpec<T> =
        tween(durationMillis = ms(token), easing = Motion.easeIn)

    fun <T> tweenInOut(token: Int = Motion.base): TweenSpec<T> =
        tween(durationMillis = ms(token), easing = Motion.easeInOut)

    fun <T> fadeTween(token: Int = Motion.quick, easing: Easing = Motion.easeOut): TweenSpec<T> =
        tween(durationMillis = fadeMs(token), easing = easing)

    fun <T> spatialTween(token: Int = Motion.base): TweenSpec<T> =
        tween(durationMillis = spatialMs(token), easing = Motion.easeOut)

    // ── 桌面页面级令牌（正常/慢/快三档；减少动效时 0）─────────────────
    fun pageEnterMs(): Int = if (reduced) 0 else pageSpec.pageEnterMs
    fun pageLeaveMs(): Int = if (reduced) 0 else pageSpec.pageLeaveMs
    fun pageBlurMs(): Int = if (reduced) 0 else pageSpec.pageBlurMs
    fun pageBlurPx(): Float = if (reduced) 0f else Motion.pageBlurPx
    fun pageEnterBlurPx(): Float = if (reduced) 0f else Motion.pageEnterBlurPx

    fun staggerDurMs(): Int = if (reduced) 0 else pageSpec.staggerDurMs
    fun staggerStepMs(): Int = if (reduced) 0 else pageSpec.staggerStepMs
    fun staggerBaseMs(): Int = if (reduced) 0 else pageSpec.staggerBaseMs
    fun staggerRiseDp(): Float = if (reduced) 0f else pageSpec.staggerRiseDp

    fun staggerSpec(
        index: Int,
        baseOverrideMs: Int? = null,
        riseOverrideDp: Float? = null,
    ): Motion.StaggerSpec =
        if (reduced) Motion.StaggerSpec(0, 0, 0f)
        else Motion.staggerSpec(index, speedScale, baseOverrideMs, riseOverrideDp)

    // ── 弹窗 / 面板：主档 340/160，快捷 260/120；减少动效只保留短淡化 ──
    fun dialogEnterMs(): Int = if (reduced) 0 else Motion.dialogEnter
    fun dialogLeaveMs(): Int = if (reduced) Motion.micro / 2 else Motion.dialogLeave
    fun dialogQuickEnterMs(): Int = if (reduced) 0 else Motion.dialogQuickEnter
    fun dialogQuickLeaveMs(): Int = if (reduced) Motion.micro / 2 else Motion.dialogQuickLeave

    // ── 墨点揭示时长：减少动效 0（直接切换）──
    fun inkDurationMs(seed: Int): Int = if (reduced) 0 else Motion.inkDurationMs(seed)
}

val LocalMotion = staticCompositionLocalOf { MotionTokens() }

// 组合内取当前动效 token：`val m = motion` 后 `m.fadeMs()` / `m.tweenOut(Motion.base)`。
val motion: MotionTokens
    @Composable @ReadOnlyComposable
    get() = LocalMotion.current

/** 系统「移除动画」/ animator scale == 0（设置 → 无障碍 → 移除动画）。 */
fun isSystemReducedMotion(context: Context): Boolean = runCatching {
    if (!ValueAnimator.areAnimatorsEnabled()) return@runCatching true
    val scale = Settings.Global.getFloat(
        context.contentResolver,
        Settings.Global.ANIMATOR_DURATION_SCALE,
        1f,
    )
    scale == 0f
}.getOrDefault(false)

/** 用户三档 + 系统偏好 → 是否减少动效（ON/OFF 覆盖系统；SYSTEM 跟随系统）。 */
fun effectiveReduced(mode: MotionMode, systemReduced: Boolean): Boolean = when (mode) {
    MotionMode.ON -> false
    MotionMode.OFF -> true
    MotionMode.SYSTEM -> systemReduced
}

/**
 * 观察系统减少动效偏好：回到前台（ON_RESUME）时重新读取，用户在系统设置里改完
 * 返回 App 立即生效。Activity 作为 LifecycleOwner；取不到时只读一次。
 */
@Composable
fun rememberReducedMotion(): Boolean {
    val context = LocalContext.current
    val owner = context as? LifecycleOwner
    var tick by remember { mutableIntStateOf(0) }
    if (owner != null) {
        DisposableEffect(owner) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) tick += 1
            }
            owner.lifecycle.addObserver(observer)
            onDispose { owner.lifecycle.removeObserver(observer) }
        }
    }
    return remember(tick) { isSystemReducedMotion(context) }
}

/** 当前设置三档 + 系统偏好的合成结果（MainActivity / OobeScreen 等取整屏动效开关）。 */
@Composable
fun rememberEffectiveReduced(mode: MotionMode): Boolean {
    val system = rememberReducedMotion()
    return effectiveReduced(mode, system)
}
