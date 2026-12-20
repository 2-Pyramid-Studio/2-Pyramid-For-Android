package com.two.pyramid.converter.ui

import android.os.SystemClock
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.two.pyramid.converter.ui.components.HairlineDivider
import com.two.pyramid.converter.ui.components.StageBackdrop
import com.two.pyramid.converter.ui.motion.LocalPageMotion
import com.two.pyramid.converter.ui.motion.PageMotionState
import com.two.pyramid.converter.ui.motion.PageTransitionFrame
import com.two.pyramid.converter.ui.screens.ConvertScreen
import com.two.pyramid.converter.ui.screens.HistoryScreen
import com.two.pyramid.converter.ui.screens.HomeScreen
import com.two.pyramid.converter.ui.screens.LegalScreen
import com.two.pyramid.converter.ui.screens.SettingsScreen
import com.two.pyramid.converter.ui.theme.AppText
import com.two.pyramid.converter.ui.theme.Motion
import com.two.pyramid.converter.ui.theme.Paper
import com.two.pyramid.converter.ui.theme.TwoFAShapes
import com.two.pyramid.converter.ui.theme.motion
import kotlin.math.abs

// ══ 顶层导航 + 底部 NavigationBar（mapping §4 Navigation）══════════════
//
// 路由：
//   "/"          Home
//   "/convert"   转换队列（Home 进入）
//   "/history"   历史
//   "/settings"  设置
//
// 转场（2.6.0，对齐桌面 App.vue）：页面交叉淡入淡出 240/260ms（无位移/缩放），
// 旧页离场 blur→10px、新页进场 4px→0 由 PageTransitionFrame 完成；内容错峰由
// PageStagger 按导航方向播放（前进 +22px、返回 -22px）。
// 底栏：surface 底 + 顶部 1dp 暖发丝线，选中色 = accent（默认墨色），不用蓝色。
// 左右滑切 tab 手势保留；提示 chip 改用暖纸墨面板样式。
// 法律信息阅读器为全屏覆盖层（右滑 280ms / 淡出 200ms），覆盖期间保留 nav 状态。

@Composable
fun AppNavHost(onReplayOobe: () -> Unit) {
    val nav = rememberNavController()
    val backStackEntry by nav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val m = motion

    var showLegal by remember { mutableStateOf(false) }
    var navDir by remember { mutableIntStateOf(1) }
    // 页面进入时间戳：路由/方向变化时同步刷新（供 PageStagger 的 epoch 守卫使用）。
    val pageMotion = remember(currentRoute, navDir) {
        PageMotionState(
            route = currentRoute ?: "",
            direction = navDir,
            epochMs = SystemClock.uptimeMillis(),
        )
    }

    fun navigateTab(target: String) {
        if (target == currentRoute) return
        val from = tabs.indexOfFirst { it.route == currentRoute }
        val to = tabs.indexOfFirst { it.route == target }
        navDir = if (to >= from) 1 else -1
        nav.navigate(target) {
            popUpTo(nav.graph.findStartDestination().id) { inclusive = false }
            launchSingleTop = true
        }
    }

    fun goBack() {
        navDir = -1
        nav.popBackStack()
    }

    CompositionLocalProvider(LocalPageMotion provides pageMotion) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                bottomBar = {
                    WarmNavBar(
                        currentRoute = currentRoute,
                        onSelect = { tab -> navigateTab(tab.route) },
                    )
                },
                containerColor = androidx.compose.ui.graphics.Color.Transparent,
            ) { innerPadding ->
                val currentIndex = tabs.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)

                SwipeTabDetector(
                    modifier = Modifier.padding(innerPadding),
                    currentIndex = currentIndex,
                    totalPages = tabs.size,
                    enabled = !showLegal,
                    onPrev = {
                        val prev = tabs.getOrNull(currentIndex - 1) ?: return@SwipeTabDetector
                        navigateTab(prev.route)
                    },
                    onNext = {
                        val next = tabs.getOrNull(currentIndex + 1) ?: return@SwipeTabDetector
                        navigateTab(next.route)
                    },
                ) {
                    NavHost(
                        navController = nav,
                        startDestination = Routes.HOME,
                        modifier = Modifier.fillMaxSize(),
                        enterTransition = {
                            if (m.reduced) {
                                EnterTransitionNone
                            } else {
                                fadeIn(
                                    animationSpec = tween(
                                        m.pageEnterMs().coerceAtLeast(1),
                                        easing = Motion.easeOut,
                                    ),
                                )
                            }
                        },
                        exitTransition = {
                            if (m.reduced) {
                                ExitTransitionNone
                            } else {
                                fadeOut(
                                    animationSpec = tween(
                                        m.pageLeaveMs().coerceAtLeast(1),
                                        easing = Motion.easeIn,
                                    ),
                                )
                            }
                        },
                        popEnterTransition = {
                            if (m.reduced) {
                                EnterTransitionNone
                            } else {
                                fadeIn(
                                    animationSpec = tween(
                                        m.pageEnterMs().coerceAtLeast(1),
                                        easing = Motion.easeOut,
                                    ),
                                )
                            }
                        },
                        popExitTransition = {
                            if (m.reduced) {
                                ExitTransitionNone
                            } else {
                                fadeOut(
                                    animationSpec = tween(
                                        m.pageLeaveMs().coerceAtLeast(1),
                                        easing = Motion.easeIn,
                                    ),
                                )
                            }
                        },
                    ) {
                        composable(Routes.HOME) {
                            PageTransitionFrame(Routes.HOME) {
                                HomeScreen(
                                    onStartConvert = { navigateTab(Routes.CONVERT) },
                                    onOpenHistory = { navigateTab(Routes.HISTORY) },
                                    onOpenSettings = { navigateTab(Routes.SETTINGS) },
                                )
                            }
                        }
                        composable(Routes.CONVERT) {
                            PageTransitionFrame(Routes.CONVERT) {
                                ConvertScreen(
                                    onBack = { goBack() },
                                    onOpenSettings = { navigateTab(Routes.SETTINGS) },
                                )
                            }
                        }
                        composable(Routes.HISTORY) {
                            PageTransitionFrame(Routes.HISTORY) {
                                HistoryScreen()
                            }
                        }
                        composable(Routes.SETTINGS) {
                            PageTransitionFrame(Routes.SETTINGS) {
                                SettingsScreen(
                                    onBack = { goBack() },
                                    onOpenLegal = { showLegal = true },
                                    onReplayOobe = onReplayOobe,
                                )
                            }
                        }
                    }
                }
            }

            // 法律阅读器：全屏覆盖层（桌面 LegalSidebar 的滑入语言在手机上的等价形态）。
            AnimatedVisibility(
                visible = showLegal,
                enter = if (m.reduced) {
                    EnterTransitionNone
                } else {
                    slideInHorizontally(
                        animationSpec = tween(280, easing = Motion.easeOut),
                        initialOffsetX = { it },
                    ) + fadeIn(tween(280, easing = Motion.easeOut))
                },
                exit = if (m.reduced) {
                    ExitTransitionNone
                } else {
                    slideOutHorizontally(
                        animationSpec = tween(200, easing = Motion.easeIn),
                        targetOffsetX = { it },
                    ) + fadeOut(tween(200, easing = Motion.easeIn))
                },
                modifier = Modifier.fillMaxSize(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {},
                        ),
                ) {
                    // 2.7.0：覆盖层也走 StageBackdrop（阶梯/斜线/暗角），与首页 / OOBE 的
                    // 纸面质感一致；同时用不透明背景遮住下层设置页（覆盖层滑入期间不露底）。
                    StageBackdrop {
                        LegalScreen(onBack = { showLegal = false })
                    }
                }
            }
        }
    }
}

// 减少动效时的导航转场：瞬时切换。
private val EnterTransitionNone: androidx.compose.animation.EnterTransition
    get() = androidx.compose.animation.EnterTransition.None

private val ExitTransitionNone: androidx.compose.animation.ExitTransition
    get() = androidx.compose.animation.ExitTransition.None

object Routes {
    const val HOME = "/"
    const val CONVERT = "/convert"
    const val HISTORY = "/history"
    const val SETTINGS = "/settings"
}

// 横向 swipe 切 tab（保留原行为）：累积超过阈值 → 切上/下一个 tab，边界不响应。
// drag 中在屏幕边缘显示方向 chip（阻尼反馈）；chip 走暖纸墨面板样式。
@Composable
private fun SwipeTabDetector(
    currentIndex: Int,
    totalPages: Int,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    swipeThreshold: androidx.compose.ui.unit.Dp = 48.dp,
    content: @Composable () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val m = motion
    var rawProgress by remember { mutableFloatStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(
            durationMillis = m.ms(Motion.slow),
            easing = Motion.easeOut,
        ),
        label = "swipeProgress",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(
                if (enabled) {
                    Modifier.pointerInput(currentIndex, totalPages) {
                        var totalDragX = 0f
                        val thresholdPx = swipeThreshold.toPx()
                        detectHorizontalDragGestures(
                            onDragStart = { totalDragX = 0f; rawProgress = 0f },
                            onDragEnd = { totalDragX = 0f; rawProgress = 0f },
                            onDragCancel = { totalDragX = 0f; rawProgress = 0f },
                        ) { _, dragAmount ->
                            totalDragX += dragAmount
                            rawProgress = (totalDragX / thresholdPx).coerceIn(-1f, 1f)
                            when {
                                totalDragX <= -thresholdPx && currentIndex < totalPages - 1 -> {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onNext()
                                    totalDragX = 0f
                                    rawProgress = 0f
                                }
                                totalDragX >= thresholdPx && currentIndex > 0 -> {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onPrev()
                                    totalDragX = 0f
                                    rawProgress = 0f
                                }
                            }
                        }
                    }
                } else {
                    Modifier
                },
            ),
    ) {
        content()

        if (abs(animatedProgress) > 0.02f) {
            SwipeHintOverlay(
                progress = animatedProgress,
                canPrev = currentIndex > 0,
                canNext = currentIndex < totalPages - 1,
            )
        }
    }
}

@Composable
private fun SwipeHintOverlay(
    progress: Float,
    canPrev: Boolean,
    canNext: Boolean,
) {
    val hintAlpha = abs(progress).coerceIn(0f, 1f) * 0.85f
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        when {
            progress < 0f && canNext -> {
                HintChip(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    label = "下一个",
                    alpha = hintAlpha,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 24.dp),
                )
            }
            progress > 0f && canPrev -> {
                HintChip(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    label = "上一个",
                    alpha = hintAlpha,
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 24.dp),
                )
            }
            progress < 0f && !canNext -> {
                HintChip(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    label = "已是末页",
                    alpha = 0.3f,
                    modifier = Modifier.align(Alignment.CenterEnd).padding(end = 24.dp),
                )
            }
            progress > 0f && !canPrev -> {
                HintChip(
                    icon = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    label = "已是首页",
                    alpha = 0.3f,
                    modifier = Modifier.align(Alignment.CenterStart).padding(start = 24.dp),
                )
            }
        }
    }
}

// 方向提示 chip：surface + 1dp 发丝线 + 圆形，无投影。
@Composable
private fun HintChip(
    icon: ImageVector,
    label: String,
    alpha: Float,
    modifier: Modifier = Modifier,
) {
    val c = Paper.colors
    Box(
        modifier = modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(c.surface.copy(alpha = alpha))
            .border(1.dp, c.hairlineStrong.copy(alpha = alpha), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = c.ink2.copy(alpha = alpha),
            modifier = Modifier.size(28.dp),
        )
    }
}

private data class NavTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

private val tabs = listOf(
    NavTab(Routes.HOME, "首页", Icons.Filled.Home),
    NavTab(Routes.CONVERT, "转换", Icons.Filled.SwapHoriz),
    NavTab(Routes.HISTORY, "历史", Icons.Filled.History),
    NavTab(Routes.SETTINGS, "设置", Icons.Filled.Settings),
)

@Composable
private fun WarmNavBar(
    currentRoute: String?,
    onSelect: (NavTab) -> Unit,
) {
    val c = Paper.colors
    Column {
        HairlineDivider()
        NavigationBar(
            containerColor = c.surface,
            tonalElevation = 0.dp,
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelect(tab) },
                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                    label = {
                        Text(
                            tab.label,
                            style = AppText.tagline.copy(
                                fontWeight = if (selected) {
                                    androidx.compose.ui.text.font.FontWeight.Medium
                                } else {
                                    androidx.compose.ui.text.font.FontWeight.Normal
                                },
                            ),
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = c.accent,
                        selectedTextColor = c.accent,
                        indicatorColor = c.accent.copy(alpha = 0.10f),
                        unselectedIconColor = c.ink3,
                        unselectedTextColor = c.ink3,
                    ),
                )
            }
        }
    }
}
