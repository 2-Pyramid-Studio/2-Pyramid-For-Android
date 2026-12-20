package com.two.pyramid.converter.ui.motion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.unit.IntSize
import com.two.pyramid.converter.ui.theme.Motion
import java.util.Random
import kotlin.math.max
import kotlin.math.roundToInt

// ══ 墨水揭示（2.6.0，对齐桌面 useTheme.ts / shared.css）══════════════════
//
// 桌面用 View Transitions 把旧画面拍成快照，再以 4 个墨点（上/下边缘交替）
// 揭开下面的新主题；Android 没有 View Transitions，这里用等效做法：
//   1. 旧内容先渲染在 rememberGraphicsLayer 里，切换时 toImageBitmap() 抓旧帧；
//   2. 新内容照常即时渲染在下层；
//   3. 旧帧覆盖在上层，但只在「全屏 − 4 个膨胀圆」的区域绘制（逆遮罩）——
//      圆外仍是旧画面，圆内露出新画面，等效墨点从边缘洇开。
//
// 几何与桌面一致：4 点 x=6/38/72/94%，上切贴顶（y≈0）、下切贴底（y≈100%），
// 终点半径 190/165/205/175% × (0.82–1.18 抖动)，时长 1080–1300ms，
// 曲线 cubic-bezier(0.45, 0.05, 0.25, 1)。方向每次上下交替。
//
// 边界：Compose 的 clipPath 是硬边，没有 CSS 径向渐变 5–9% 的软过渡带；抓帧失败
// 或减少动效时直接切换（桌面回退 320ms 颜色过渡，Android 不做颜色插值）。
// 旧帧只在 draw 阶段覆盖，不拦截触摸；动画结束立即释放位图。

/** 一次墨点揭示的几何与时长（纯数据，可被单测/harness 直接验证）。 */
data class InkRevealGeometry(
    /** 4 个墨点起点（px）。 */
    val centers: List<Offset>,
    /** 4 个墨点终点半径（px）。 */
    val endRadii: List<Float>,
    /** 本次揭示时长（1080–1300ms）。 */
    val durationMs: Int,
    /** +1 = 上切（贴顶向下胀开）；-1 = 下切（贴底向上胀开）。 */
    val direction: Int,
)

// 桌面 useTheme.ts：x 顺序刻意打乱（6/38/72/94 而不是均匀分布），最外两点向屏幕外溢。
private val INK_X = floatArrayOf(0.06f, 0.38f, 0.72f, 0.94f)
private val INK_Y_TOP = floatArrayOf(0.02f, -0.03f, 0.05f, 0.00f)
private val INK_Y_BOTTOM = floatArrayOf(0.98f, 1.03f, 0.95f, 1.00f)
private val INK_BASE_RADIUS = floatArrayOf(1.90f, 1.65f, 2.05f, 1.75f)

/**
 * 依据尺寸与 seed 生成墨点几何：
 * - 方向上下交替（偶数 seed = +1 上切贴顶向下；奇数 seed = -1 下切贴底向上）；
 * - 终点半径 = 桌面基准比例 × (0.82 + rand × 0.36) × 长边（±18% 抖动）；
 * - 时长 = 1080 + rand × 220（闭区间 1080–1300）。
 */
fun inkRevealGeometry(width: Float, height: Float, seed: Int): InkRevealGeometry {
    val w = width.coerceAtLeast(1f)
    val h = height.coerceAtLeast(1f)
    val rng = Random(seed.toLong() * 7919L + 17L)
    val direction = if (Math.floorMod(seed, 2) == 0) 1 else -1
    val ys = if (direction > 0) INK_Y_TOP else INK_Y_BOTTOM
    val maxDim = max(w, h)
    val centers = INK_X.indices.map { i -> Offset(INK_X[i] * w, ys[i] * h) }
    val radii = INK_X.indices.map { i ->
        INK_BASE_RADIUS[i] * (0.82f + rng.nextFloat() * 0.36f) * maxDim
    }
    val duration = Motion.inkMin + rng.nextInt(Motion.inkMax - Motion.inkMin + 1)
    return InkRevealGeometry(centers, radii, duration, direction)
}

/**
 * 旧帧仍然可见的区域（全屏矩形 − 4 个膨胀圆）。
 *
 * progress 0 → 整块全屏（旧帧完整）；progress 1 → 4 个圆覆盖全屏（旧帧全部让位）。
 */
fun inkRevealPath(progress: Float, width: Float, height: Float, seed: Int): Path {
    val w = width.coerceAtLeast(1f)
    val h = height.coerceAtLeast(1f)
    val p = progress.coerceIn(0f, 1f)
    val geo = inkRevealGeometry(w, h, seed)
    var path = Path().apply { addRect(Rect(0f, 0f, w, h)) }
    geo.centers.forEachIndexed { i, center ->
        val r = geo.endRadii[i] * p
        if (r > 0.01f) {
            val circle = Path().apply {
                addOval(Rect(center.x - r, center.y - r, center.x + r, center.y + r))
            }
            val next = Path()
            next.op(path, circle, PathOperation.Difference)
            path = next
        }
    }
    return path
}

/**
 * 通用墨点揭示宿主：`key` 变化时抓旧帧并揭示按新 key 渲染的内容。
 *
 * - `content` 必须按传入的 renderedKey 渲染（抓帧期间仍是旧 key，随后切到新 key）；
 * - `enabled=false`（减少动效）或抓帧失败时即时切换，不抛异常、不残留覆盖层；
 * - 旧帧覆盖只在绘制阶段，不参与命中测试；动画完成释放位图。
 */
@Composable
fun <K : Any> InkRevealHost(
    key: K,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable (K) -> Unit,
) {
    val layer = rememberGraphicsLayer()
    var renderedKey by remember { mutableStateOf(key) }
    var oldFrame by remember { mutableStateOf<ImageBitmap?>(null) }
    var seed by remember { mutableIntStateOf(1) }
    val progress = remember { Animatable(1f) }

    LaunchedEffect(key, enabled) {
        // 关闭动效 / 抓帧期间被关掉：立即切到目标并清掉覆盖层（避免卡在半透明旧帧）。
        if (!enabled) {
            oldFrame = null
            renderedKey = key
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        if (key == renderedKey) return@LaunchedEffect
        // 等一帧：确保旧内容已经录制进 layer；切换期间 renderedKey 仍是旧值，画面不变。
        withFrameNanos { }
        val frame = runCatching { layer.toImageBitmap() }.getOrNull()
        if (frame == null) {
            oldFrame = null
            renderedKey = key
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        oldFrame = frame
        seed += 1
        renderedKey = key
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = Motion.inkDurationMs(seed), easing = Motion.inkEase),
        )
        oldFrame = null
    }

    Box(
        modifier = modifier.drawWithContent {
            drawContent()
            val frame = oldFrame
            if (frame != null && progress.value < 0.999f) {
                val w = size.width
                val h = size.height
                if (w > 0f && h > 0f) {
                    val path = inkRevealPath(progress.value, w, h, seed)
                    clipPath(path) {
                        drawImage(
                            image = frame,
                            dstSize = IntSize(
                                w.roundToInt().coerceAtLeast(1),
                                h.roundToInt().coerceAtLeast(1),
                            ),
                        )
                    }
                }
            }
        },
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithContent {
                    layer.record { this@drawWithContent.drawContent() }
                    drawLayer(layer)
                },
        ) {
            content(renderedKey)
        }
    }
}
