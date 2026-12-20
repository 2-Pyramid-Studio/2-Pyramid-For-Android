package com.two.pyramid.converter.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.two.pyramid.converter.ui.motion.pressScale
import com.two.pyramid.converter.ui.theme.AppText
import com.two.pyramid.converter.ui.theme.Motion
import com.two.pyramid.converter.ui.theme.MotionTokens
import com.two.pyramid.converter.ui.theme.Paper
import com.two.pyramid.converter.ui.theme.TwoFAShapes
import com.two.pyramid.converter.ui.theme.motion
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

// ══ 统一弹窗 / 底部面板壳（mapping §3.5，唯一一份）═══════════════════
//
// 全应用只允许这一套弹窗外观：
//   遮罩  暖色 rgba(28,24,18,0.34)（深色略深），不用冷灰 / 纯黑
//   面板  surface 底 + 1dp 暖发丝线 + 12dp 圆角 + 20dp 内边距 + 弹窗投影
//   标题  左标题 15sp/600，右关闭钮 26dp/圆角 6/ink3
//   正文  13sp / 行高 1.65 / ink2；区块 gap 8dp
//   按钮  右对齐、顶部暖发丝线；32dp 高 / 8dp 圆角 / 13sp/500；主按钮 accent 底
//
// v2.6.0（对齐桌面 docs/motion-design.md §五 + App.vue `.dialog-pop`）：
//   遮罩    进 200ms ease-out / 退 160ms ease-in（只做透明度，不随面板缩放）
//   面板    主档 进 scale .92→1 + translateY 14dp→0 / 340ms spring；
//           退 160ms ease-in → scale .98 + alpha 0（不位移，避免露出底边）
//           快捷档（Quick / BrandConfirmDialog）进 260ms：scale .96→1 + Y 10→0；
//           退 120ms ease-in → scale .98 + alpha 0
//   底部面板 进 Y 24dp→0 + fade（340 spring）/ 退 160ms → alpha 0 + Y 24dp
//   减少动效 位移动画跳过（`dialogEnterMs()==0` 直接到终态），保留短 opacity 交叉
//
// 退场需要调用方配合：Dialog 在退场动画完成前必须保留在组合中。`dismiss(after)` 的语义：
//   播退场动画 → onDismiss() → after?.invoke()
//   - 取消 / 关闭 / 遮罩 / 返回键：dismiss(null)（或直接走 onDismiss 的等价路径）
//   - 确认：dismiss { 原动作 }（原动作在父状态关闭后执行；不要再依赖会被 onDismiss 清掉的状态）
//   footer 回调签名：RowScope.(dismiss: (after: (() -> Unit)?) -> Unit) -> Unit
//
// 之前各 Screen 各写一套 AlertDialog / ModalBottomSheet，这里收敛成一个组件。

enum class DialogButtonTone { QUIET, DANGER, PRIMARY }

@Composable
fun DialogTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tone: DialogButtonTone = DialogButtonTone.QUIET,
    enabled: Boolean = true,
) {
    val c = Paper.colors
    val interactionSource = remember { MutableInteractionSource() }

    val contentColor = when (tone) {
        DialogButtonTone.QUIET -> if (enabled) c.ink2 else c.ink4
        DialogButtonTone.DANGER -> if (enabled) c.danger else c.ink4
        DialogButtonTone.PRIMARY -> if (enabled) c.onAccent else c.onAccent.copy(alpha = 0.6f)
    }
    val background = when (tone) {
        DialogButtonTone.PRIMARY -> if (enabled) c.accent else c.accent.copy(alpha = 0.45f)
        else -> Color.Transparent
    }
    // 2.6.0 微交互：颜色切换 150ms ease-in-out（禁用态变化不硬闪）
    val animatedContent by animateColorAsState(
        targetValue = contentColor,
        animationSpec = tween(durationMillis = Motion.micro, easing = Motion.easeInOut),
        label = "dialog-btn-content",
    )
    val animatedBackground by animateColorAsState(
        targetValue = background,
        animationSpec = tween(durationMillis = Motion.micro, easing = Motion.easeInOut),
        label = "dialog-btn-bg",
    )

    Box(
        modifier = modifier
            .height(32.dp)
            // 按压缩放 0.97（按下 90ms / 松开 150ms；反馈不受减少动效移除）
            .pressScale(interactionSource = interactionSource, pressedScale = 0.97f)
            .clip(TwoFAShapes.control)
            .background(animatedBackground)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = AppText.button.copy(
                fontWeight = if (tone == DialogButtonTone.PRIMARY) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Medium
                },
            ),
            color = animatedContent,
            maxLines = 1,
        )
    }
}

/**
 * 弹窗动效状态：遮罩/面板各自的 Animatable（独立驱动，避免「整层缩放」）。
 * 由 `remember` 持有；退场期间（[dismissing]）重复 dismiss 请求会被忽略。
 */
private class OverlayMotion(startScale: Float, startY: Float) {
    val scrim = Animatable(0f)
    val alpha = Animatable(0f)
    val scale = Animatable(startScale)
    val translateY = Animatable(startY)
    var dismissing by mutableStateOf(false)
}

/**
 * 遮罩 + 面板进场。`enterMs` 为 0（减少动效）时：位移/缩放直接到终态，只保留短 opacity 交叉。
 * 遮罩固定 200ms ease-out（桌面 dialog 遮罩进 200 / 退 160）。
 */
private suspend fun playOverlayEnter(m: MotionTokens, o: OverlayMotion, enterMs: Int) {
    if (enterMs <= 0) {
        o.scale.snapTo(1f)
        o.translateY.snapTo(0f)
        coroutineScope {
            launch { o.scrim.animateTo(1f, tween(durationMillis = m.fadeMs(), easing = Motion.easeOut)) }
            launch { o.alpha.animateTo(1f, tween(durationMillis = m.fadeMs(), easing = Motion.easeOut)) }
        }
    } else {
        coroutineScope {
            launch { o.scrim.animateTo(1f, tween(durationMillis = Motion.quick, easing = Motion.easeOut)) }
            launch { o.alpha.animateTo(1f, tween(durationMillis = enterMs, easing = Motion.easeOut)) }
            launch { o.scale.animateTo(1f, tween(durationMillis = enterMs, easing = Motion.spring)) }
            launch { o.translateY.animateTo(0f, tween(durationMillis = enterMs, easing = Motion.spring)) }
        }
    }
}

/**
 * 遮罩 + 面板退场。主档 160ms ease-in → scale .98 + alpha 0；快捷档 120ms；遮罩 160ms ease-in。
 * 减少动效：位移/缩放跳过，只做短 opacity 交叉。
 */
private suspend fun playOverlayExit(
    m: MotionTokens,
    o: OverlayMotion,
    leaveMs: Int,
    endScale: Float,
    endY: Float,
) {
    if (m.reduced || leaveMs <= 0) {
        coroutineScope {
            launch { o.scrim.animateTo(0f, tween(durationMillis = m.fadeMs(), easing = Motion.easeIn)) }
            launch { o.alpha.animateTo(0f, tween(durationMillis = m.fadeMs(), easing = Motion.easeIn)) }
        }
    } else {
        coroutineScope {
            launch { o.scrim.animateTo(0f, tween(durationMillis = Motion.dialogLeave, easing = Motion.easeIn)) }
            launch { o.alpha.animateTo(0f, tween(durationMillis = leaveMs, easing = Motion.easeIn)) }
            launch { o.scale.animateTo(endScale, tween(durationMillis = leaveMs, easing = Motion.easeIn)) }
            launch { o.translateY.animateTo(endY, tween(durationMillis = leaveMs, easing = Motion.easeIn)) }
        }
    }
}

@Composable
fun BrandDialog(
    onDismiss: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    maxWidth: Dp = 420.dp,
    quick: Boolean = false,
    footer: (@Composable RowScope.(dismiss: (after: (() -> Unit)?) -> Unit) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = Paper.colors
    val m = motion
    val scope = rememberCoroutineScope()

    // 主档 340/160（进 spring / 退 ease-in）；快捷档 260/120
    val enterMs = if (quick) m.dialogQuickEnterMs() else m.dialogEnterMs()
    val leaveMs = if (quick) m.dialogQuickLeaveMs() else m.dialogLeaveMs()
    val overlay = remember(quick) {
        OverlayMotion(
            startScale = if (quick) 0.96f else 0.92f,
            startY = if (quick) 10f else 14f,
        )
    }

    LaunchedEffect(Unit) {
        playOverlayEnter(m, overlay, enterMs)
    }

    /** 退场：动画 → onDismiss() → after?.invoke()；退场期间 Dialog 保持在组合中。 */
    val requestDismiss: ((() -> Unit)?) -> Unit = { after ->
        if (!overlay.dismissing) {
            overlay.dismissing = true
            scope.launch {
                playOverlayExit(
                    m = m,
                    o = overlay,
                    leaveMs = leaveMs,
                    endScale = 0.98f,
                    endY = 0f,
                )
                onDismiss()
                after?.invoke()
            }
        }
    }

    Dialog(
        onDismissRequest = { requestDismiss(null) },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(modifier = modifier.fillMaxSize()) {
            // 遮罩：暖色 scrim，只做透明度；点空白关闭（退场期间忽略重复点击）
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = overlay.scrim.value }
                    .background(c.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { requestDismiss(null) },
                    ),
            )
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                val panelMaxHeight = maxHeight * 0.86f
                Column(
                    modifier = Modifier
                        .widthIn(max = maxWidth)
                        .fillMaxWidth()
                        .heightIn(max = panelMaxHeight)
                        .graphicsLayer {
                            alpha = overlay.alpha.value
                            scaleX = overlay.scale.value
                            scaleY = overlay.scale.value
                            translationY = overlay.translateY.value.dp.toPx()
                        }
                        .shadow(
                            elevation = 20.dp,
                            shape = TwoFAShapes.dialog,
                            ambientColor = c.dialogShadow,
                            spotColor = c.dialogShadow,
                        )
                        .clip(TwoFAShapes.dialog)
                        .background(c.surface)
                        .border(1.dp, c.hairlineStrong, TwoFAShapes.dialog)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .padding(20.dp),
                ) {
                    // 标题行
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(title, style = AppText.dialogTitle, color = c.ink)
                            if (!subtitle.isNullOrBlank()) {
                                Spacer(Modifier.height(3.dp))
                                Text(subtitle, style = AppText.secondary, color = c.ink3)
                            }
                        }
                        IconGlyphButton(
                            icon = Icons.Filled.Close,
                            contentDescription = "关闭",
                            onClick = { requestDismiss(null) },
                            tint = c.ink4,
                            size = 26.dp,
                            iconSize = 15.dp,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    // 正文（超长时滚动）
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        content()
                    }
                    // 按钮行：footer 收到 dismiss(after)，取消用 dismiss(null)、确认用 dismiss { 原动作 }
                    if (footer != null) {
                        Spacer(Modifier.height(18.dp))
                        HairlineDivider()
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            footer(requestDismiss)
                        }
                    }
                }
            }
        }
    }
}

// 底部面板壳（详情 / 选项类内容）：同一套遮罩与发丝线，上圆角 12dp，不带多层阴影。
// 进：Y 24dp→0 + fade（340 spring）；退：160ms ease-in → alpha 0 + Y 24dp。
@Composable
fun BrandSheet(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(dismiss: (after: (() -> Unit)?) -> Unit) -> Unit,
) {
    val c = Paper.colors
    val m = motion
    val scope = rememberCoroutineScope()

    val enterMs = m.dialogEnterMs()
    val leaveMs = m.dialogLeaveMs()
    val overlay = remember { OverlayMotion(startScale = 1f, startY = 24f) }

    LaunchedEffect(Unit) {
        playOverlayEnter(m, overlay, enterMs)
    }

    val requestDismiss: ((() -> Unit)?) -> Unit = { after ->
        if (!overlay.dismissing) {
            overlay.dismissing = true
            scope.launch {
                playOverlayExit(
                    m = m,
                    o = overlay,
                    leaveMs = leaveMs,
                    endScale = 1f,
                    endY = 24f,
                )
                onDismiss()
                after?.invoke()
            }
        }
    }

    Dialog(
        onDismissRequest = { requestDismiss(null) },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        val shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp, bottomStart = 0.dp, bottomEnd = 0.dp)
        Box(modifier = modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = overlay.scrim.value }
                    .background(c.scrim)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { requestDismiss(null) },
                    ),
            )
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                val panelMaxHeight = maxHeight * 0.86f
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 480.dp)
                        .heightIn(max = panelMaxHeight)
                        .graphicsLayer {
                            alpha = overlay.alpha.value
                            scaleX = overlay.scale.value
                            scaleY = overlay.scale.value
                            translationY = overlay.translateY.value.dp.toPx()
                        }
                        .shadow(
                            elevation = 20.dp,
                            shape = shape,
                            ambientColor = c.dialogShadow,
                            spotColor = c.dialogShadow,
                        )
                        .clip(shape)
                        .background(c.surface)
                        .border(1.dp, c.hairlineStrong, shape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        )
                        .padding(20.dp),
                ) {
                    // 拖拽把手（纯视觉线索，不承载手势）
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(36.dp)
                            .height(4.dp)
                            .clip(TwoFAShapes.dot)
                            .background(c.hairlineStrong),
                    )
                    Spacer(Modifier.height(16.dp))
                    Column(
                        modifier = Modifier.weight(1f, fill = false).fillMaxWidth(),
                    ) {
                        content(requestDismiss)
                    }
                }
            }
        }
    }
}

// 二次确认弹窗（危险 / 清空 / 删除类操作）：快捷档 260/120；外部签名不变。
// 确认动作经由 dismiss { onConfirm() } 延后到退场动画后执行；调用方 onConfirm 照旧设置父状态。
@Composable
fun BrandConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmTone: DialogButtonTone = DialogButtonTone.DANGER,
    cancelLabel: String = "取消",
) {
    val c = Paper.colors
    BrandDialog(
        onDismiss = onDismiss,
        title = title,
        quick = true,
        footer = { dismiss ->
            DialogTextButton(
                text = cancelLabel,
                onClick = { dismiss(null) },
                tone = DialogButtonTone.QUIET,
            )
            DialogTextButton(
                text = confirmLabel,
                onClick = { dismiss { onConfirm() } },
                tone = confirmTone,
            )
        },
    ) {
        Text(body, style = AppText.body, color = c.ink2)
    }
}
