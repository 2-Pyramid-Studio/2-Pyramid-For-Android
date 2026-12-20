package com.two.pyramid.converter.ui.components

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.two.pyramid.converter.ui.motion.pressScale
import com.two.pyramid.converter.ui.theme.AppText
import com.two.pyramid.converter.ui.theme.Motion
import com.two.pyramid.converter.ui.theme.Paper
import com.two.pyramid.converter.ui.theme.TwoFAShapes

// 页面级操作按钮（mapping §4 组件：8dp 圆角、32/40dp 高、ink/accent）。
// 投影默认无 —— 只有弹窗浮层保留投影，按钮的「主」靠墨/强调色底而不是靠抬升。
// 弹窗页脚用 BrandDialogButton（32dp），这里只放页面/面板内的 40dp 按钮。
//
// v2.6.0 微交互（桌面 §6：按下 150–200ms、位移 ≤1–2px、按压反馈保留）：
//   pressScale 0.98 —— 按下 90ms ease-out / 松开 150ms 回弹；保留 Material ripple 与禁用态；
//   减少动效时仍保留按压反馈（状态反馈不属于装饰动效，见 motion-design.md §四）。

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 40.dp,
) {
    val c = Paper.colors
    val interactionSource = remember { MutableInteractionSource() }
    CompositionLocalProvider(LocalContentColor provides c.onAccent) {
        Box(
            modifier = modifier
                .height(height)
                .pressScale(interactionSource = interactionSource, pressedScale = Motion.pressScale)
                .clip(TwoFAShapes.control)
                .background(if (enabled) c.accent else c.accent.copy(alpha = 0.45f))
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    enabled = enabled,
                    onClick = onClick,
                )
                .padding(horizontal = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (leadingIcon != null) {
                    Icon(leadingIcon, contentDescription = null, tint = c.onAccent, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(7.dp))
                }
                Text(text, style = AppText.buttonStrong, color = c.onAccent, maxLines = 1)
            }
        }
    }
}

@Composable
fun SecondaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    enabled: Boolean = true,
    height: Dp = 40.dp,
) {
    val c = Paper.colors
    val contentColor = if (enabled) c.ink2 else c.ink4
    val interactionSource = remember { MutableInteractionSource() }
    CompositionLocalProvider(LocalContentColor provides contentColor) {
        Box(
            modifier = modifier
                .height(height)
                .pressScale(interactionSource = interactionSource, pressedScale = Motion.pressScale)
                .clip(TwoFAShapes.control)
                .background(Color.Transparent)
                .border(1.dp, c.hairlineStrong, TwoFAShapes.control)
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    enabled = enabled,
                    onClick = onClick,
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (leadingIcon != null) {
                    Icon(leadingIcon, contentDescription = null, tint = contentColor, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(text, style = AppText.button, color = contentColor, maxLines = 1)
            }
        }
    }
}
