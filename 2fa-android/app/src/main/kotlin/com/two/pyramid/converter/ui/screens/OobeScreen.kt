package com.two.pyramid.converter.ui.screens

import android.app.Activity
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.two.pyramid.converter.BuildConfig
import com.two.pyramid.converter.settings.NamingPreset
import com.two.pyramid.converter.settings.SettingsRepository
import com.two.pyramid.converter.settings.ThemeMode
import com.two.pyramid.converter.ui.components.BrandHeader
import com.two.pyramid.converter.ui.components.BrandPanel
import com.two.pyramid.converter.ui.components.HairlineDivider
import com.two.pyramid.converter.ui.components.IconTile
import com.two.pyramid.converter.ui.components.InfoRow
import com.two.pyramid.converter.ui.components.InkStage
import com.two.pyramid.converter.ui.components.Kicker
import com.two.pyramid.converter.ui.components.LabelTile
import com.two.pyramid.converter.ui.components.MetaChip
import com.two.pyramid.converter.ui.components.MetricTile
import com.two.pyramid.converter.ui.components.PrimaryActionButton
import com.two.pyramid.converter.ui.components.RulerLine
import com.two.pyramid.converter.ui.components.SecondaryActionButton
import com.two.pyramid.converter.ui.components.SegmentedControl
import com.two.pyramid.converter.ui.components.SettingRow
import com.two.pyramid.converter.ui.components.StatusBadge
import com.two.pyramid.converter.ui.components.StatusTone
import com.two.pyramid.converter.ui.legal.LegalDoc
import com.two.pyramid.converter.ui.motion.InkRevealHost
import com.two.pyramid.converter.ui.motion.PageStagger
import com.two.pyramid.converter.ui.theme.AppText
import com.two.pyramid.converter.ui.theme.Motion
import com.two.pyramid.converter.ui.theme.Paper
import com.two.pyramid.converter.ui.theme.TwoFAShapes
import com.two.pyramid.converter.ui.theme.motion
import com.two.pyramid.converter.util.SafUtils

// ◈ 首次启动引导 OOBE（2.5.0 引入；2.7.0 编辑排版重排）
//
// 步骤：01 欢迎 → 02 使用须知（法律确认，必勾选）→ 03 固定输出目录（SafUtils.isOutputDirReady，
// 必须就绪）→ 04 偏好（主题 / 命名 / 内容生成）→ 05 完成（摘要 + READY 舞台 + 开始使用）。
//
// 排版（2.7.0，见 docs/ui-2.7.md §4.2）：
//   * 顶部：BrandHeader(compact) 紧凑锁排 + 右侧 Kicker("ONBOARDING") / 01 / 05；5 段进度轨；
//   * 每步：StepHero（大编号 01–05 + Kicker + 32sp display 标题 + 说明 + RulerLine）；
//   * 01 欢迎：版本 MetaChip 行 + 2×2 能力卡（MetricTile）+ 流程提示；
//   * 02 使用须知：3 张文档卡（LabelTile 01/02/03）+ 选中态确认卡（accentWash / accentLine）；
//   * 03 固定输出目录：DIR 目录卡 + 主按钮 46dp + 3 条 Check 规则行；
//   * 04 偏好：主题分段 + 2 列命名预设卡 + 内容生成开关行；
//   * 05 完成：摘要卡（InfoRow ×5）+ InkStage READY 横幅（点击 = 开始使用）。
//
// 约束：不使用 PageTopBar；底部固定「上一步 / 下一步（步骤 2 同意并继续、步骤 5 开始使用）」。
// 系统返回：法律阅读器先关 → step>0 上一步 → step0：回放调 onFinished()，首次启动 finish() 退出。
// 法律阅读器用现有 LegalScreen(initialDoc=…) 覆盖本页；返回后保留步骤与勾选状态。
// 所有设置即时写入 SettingsRepository；「开始使用」才写 completeOnboarding()。
// 样式：Paper.colors / AppText / TwoFAShapes + 2.7.0 Editorial 基础件；暖纸墨、无投影、无蓝色、
// 字重 ≤600（品牌名除外）；背景由 MainActivity 的 StageBackdrop 提供，本页不再铺背景/加投影。
//
// 动效（2.6.0，保留）：整屏墨点步骤切换（InkRevealHost，按 renderedStep 渲染；逻辑仍用 target step）、
// 5 段进度线当前段 380ms ease-out 填充（墨→accent，高度 2→3dp）、步骤内块 460ms fade + 10dp 错峰
// （PageStagger，force=true）；外壳品牌/进度线/底栏稳定；减少动效由 motion.reduced 统一降级为瞬时。

private const val STEP_COUNT = 5

@Composable
fun OobeScreen(isReplay: Boolean, onFinished: () -> Unit) {
    val c = Paper.colors
    val ctx = LocalContext.current
    val activity = ctx as? Activity

    var step by rememberSaveable { mutableStateOf(0) }
    // 回放且已接受当前法律版本时预勾选；首次启动一律不预勾选（必须显式确认）。
    var legalAccepted by rememberSaveable {
        mutableStateOf(isReplay && SettingsRepository.hasAcceptedCurrentLegal())
    }
    var legalReaderDoc by remember { mutableStateOf<LegalDoc?>(null) }
    var pickError by remember { mutableStateOf<String?>(null) }

    val outputPath by SettingsRepository.outputPath.collectAsState()
    val themeMode by SettingsRepository.themeMode.collectAsState()
    val namingPreset by SettingsRepository.namingPreset.collectAsState()
    val options by SettingsRepository.convertOptions.collectAsState()

    // 回到前台（从系统设置/目录选择器返回）时重新校验目录授权。
    // 直接取 Activity 的 Lifecycle（ComponentActivity 实现 LifecycleOwner），
    // 避免依赖已弃用的 Compose LocalLifecycleOwner；非 LifecycleOwner 上下文时静默跳过。
    val lifecycle: Lifecycle? = (ctx as? LifecycleOwner)?.lifecycle
    var resumeTick by remember { mutableStateOf(0) }
    DisposableEffect(lifecycle) {
        if (lifecycle == null) {
            onDispose { }
        } else {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) resumeTick = resumeTick + 1
            }
            lifecycle.addObserver(observer)
            onDispose { lifecycle.removeObserver(observer) }
        }
    }
    val outputReady = remember(outputPath, resumeTick) {
        SafUtils.isOutputDirReady(ctx, outputPath)
    }

    val dirPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
            val granted = runCatching { SafUtils.takeTreePermission(ctx, uri) }.getOrDefault(false)
            if (granted) {
                SettingsRepository.setOutputPath(uri.toString())
                pickError = null
            } else {
                // 未取得持久授权时不覆盖已有目录；下一步仍被 outputReady 拦截
                pickError = "未能取得该目录的持久读写授权，请重新选择。"
            }
        }
    }

    // 法律阅读器：整屏覆盖 OOBE（返回键由 LegalScreen 处理 → 关闭后回到第 2 步）
    val readerDoc = legalReaderDoc
    if (readerDoc != null) {
        LegalScreen(onBack = { legalReaderDoc = null }, initialDoc = readerDoc)
        return
    }

    val m = motion
    val scroll = rememberScrollState()
    LaunchedEffect(step) { scroll.scrollTo(0) }

    // 业务逻辑一律使用 target step；渲染一律使用 InkRevealHost 传入的 renderedStep
    // （抓旧帧的那一帧 renderedStep 仍是旧值，避免新旧步骤内容错位）。
    fun canProceedFor(s: Int): Boolean = when (s) {
        1 -> legalAccepted
        2 -> outputReady
        else -> true
    }
    fun nextLabelFor(s: Int): String = when (s) {
        1 -> "同意并继续"
        4 -> "开始使用"
        else -> "下一步"
    }
    fun goNext() {
        if (!canProceedFor(step)) return
        if (step < STEP_COUNT - 1) {
            step = step + 1
        } else {
            SettingsRepository.completeOnboarding()
            onFinished()
        }
    }

    BackHandler {
        when {
            step > 0 -> step = step - 1
            isReplay -> onFinished()
            else -> activity?.finish()
        }
    }

    // 2.6.0：整屏（顶部品牌/计数 + 进度线 + 滚动内容 + 底部按钮栏）作为一个整体做墨点揭示，
    // 与主题切换共用 InkRevealHost；减少动效或抓帧失败时即时切换。
    InkRevealHost(
        key = step,
        enabled = !m.reduced,
        modifier = Modifier.fillMaxSize(),
    ) { renderedStep ->
        val renderedCanProceed = canProceedFor(renderedStep)
        val renderedNextLabel = nextLabelFor(renderedStep)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding(),
        ) {
            // 顶部：紧凑品牌锁排 + 右侧 ONBOARDING 眉题 / 步骤计数（外壳稳定，不参与错峰）
            BrandHeader(
                compact = true,
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 2.dp),
                trailing = {
                    Column(horizontalAlignment = Alignment.End) {
                        Kicker(
                            text = "ONBOARDING",
                            color = c.ink3,
                            ruleColor = c.accentLine,
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${(renderedStep + 1).toString().padStart(2, '0')} / ${STEP_COUNT.toString().padStart(2, '0')}",
                            style = AppText.numeric.copy(fontWeight = FontWeight.Medium),
                            color = c.ink2,
                        )
                    }
                },
            )
            // 5 段步骤轨：当前段 380ms ease-out 填充 + 高度 2→3dp；已过段保持 accent；无流动/呼吸装饰
            OobeProgressRail(currentStep = renderedStep)

            // 步骤内容（可滚动）；块级错峰由各 Step 内部的 StageBlock 处理（460ms fade + 10dp）
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scroll)
                    .padding(horizontal = 20.dp),
            ) {
                Spacer(Modifier.height(18.dp))
                when (renderedStep) {
                    0 -> WelcomeStep()
                    1 -> LegalStep(
                        legalAccepted = legalAccepted,
                        isReplay = isReplay,
                        onToggle = { legalAccepted = it },
                        onRead = { legalReaderDoc = it },
                    )
                    2 -> OutputDirStep(
                        ctx = ctx,
                        path = outputPath,
                        ready = outputReady,
                        pickError = pickError,
                        onPick = {
                            pickError = null
                            dirPicker.launch(null)
                        },
                    )
                    3 -> PrefsStep(
                        themeMode = themeMode,
                        namingPreset = namingPreset,
                        generateContent = options.generateContent,
                    )
                    else -> DoneStep(
                        ctx = ctx,
                        isReplay = isReplay,
                        legalAccepted = legalAccepted,
                        outputPath = outputPath,
                        themeMode = themeMode,
                        namingPreset = namingPreset,
                        generateContent = options.generateContent,
                        onStart = { goNext() },
                    )
                }
                Spacer(Modifier.height(24.dp))
            }

            // 底部动作栏（外壳稳定；标签/可用性/上一步是否出现按 renderedStep 显示，
            // 点击逻辑仍作用于 target step）。主按钮 46dp，次按钮 40dp。
            HairlineDivider()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (renderedStep > 0) {
                    SecondaryActionButton(
                        text = "上一步",
                        onClick = { if (step > 0) step = step - 1 },
                        modifier = Modifier.weight(1f),
                        height = 40.dp,
                    )
                }
                PrimaryActionButton(
                    text = renderedNextLabel,
                    onClick = { goNext() },
                    enabled = renderedCanProceed,
                    modifier = Modifier.weight(1f),
                    height = 46.dp,
                )
            }
        }
    }
}

// ── 步骤 1：欢迎 ────────────────────────────────────────────────────────

@Composable
private fun WelcomeStep() {
    val c = Paper.colors
    val isNet = BuildConfig.UPDATER_ENABLED
    val version = BuildConfig.VERSION_NAME
    val build = BuildConfig.BUILD_NUMBER

    StageBlock(index = 0) {
        StepHero(
            numeral = "01",
            kicker = "WELCOME / 欢迎",
            title = "欢迎使用 2-Pyramid for Android",
            subtitle = "资源包只在本机处理：无账号、无遥测；开始前完成 4 步设置即可开始第一次转换。",
        )
    }
    // 版本 MetaChip 行：v2.7.0 / BUILD 27000 / PURE|NET（取 BuildConfig 实际值）
    StageBlock(index = 1) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MetaChip(text = "v$version", accent = true)
            MetaChip(text = "BUILD $build")
            MetaChip(
                text = if (isNet) "NET" else "PURE",
                dotColor = if (isNet) c.accent else c.ok,
            )
        }
    }
    Spacer(Modifier.height(12.dp))
    // 2×2 能力卡：保留原 4 条能力信息（28 目标 / 8 开关 / 本地处理 / pure-net 差异）。
    StageBlock(index = 2) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AbilityCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    value = "28",
                    label = "目标版本",
                    desc = "Java 1.6 → 26.4-26.4.1，外加 Bedrock（实验性）",
                    accent = true,
                )
                AbilityCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    value = "8",
                    label = "转换开关",
                    desc = "图层修复、着色器适配、物品定义、OptiFine CIT、内容生成等按需开启",
                    accent = true,
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AbilityCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    value = "0",
                    label = "上传 / 遥测",
                    desc = "资源包只在本机处理，不会离开设备；无账号、无遥测",
                )
                AbilityCard(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    value = if (isNet) "NET" else "PURE",
                    label = "版本通道",
                    desc = if (isNet) {
                        "仅在手动检查更新时访问 GitHub Releases；不自动检查、不自动安装"
                    } else {
                        "无 INTERNET 权限，完全离线；升级方式为手动下载新 APK 覆盖安装"
                    },
                )
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    // 一句流程提示（保留原欢迎说明）
    StageBlock(index = 3) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Kicker(
                text = "FLOW",
                modifier = Modifier.padding(top = 2.dp),
                color = c.ink4,
                leadingRule = false,
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "开始前有 4 步设置：使用须知 → 固定输出目录 → 偏好 → 完成。你可以随时返回上一步。",
                style = AppText.tagline,
                color = c.ink3,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AbilityCard(
    value: String,
    label: String,
    desc: String,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    BrandPanel(
        modifier = modifier,
        shape = TwoFAShapes.dialog,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
        ) {
            MetricTile(
                value = value,
                label = label,
                desc = desc,
                accent = accent,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

// ── 步骤 2：使用须知 + 法律勾选 ─────────────────────────────────────────

@Composable
private fun LegalStep(
    legalAccepted: Boolean,
    isReplay: Boolean,
    onToggle: (Boolean) -> Unit,
    onRead: (LegalDoc) -> Unit,
) {
    val c = Paper.colors
    StageBlock(index = 0) {
        StepHero(
            numeral = "02",
            kicker = "TERMS / 使用须知",
            title = "使用须知",
            subtitle = "使用前请阅读并确认以下三份文件：它们说明你依 MIT 享有的权利、本应用如何处理数据，以及免责边界。",
        )
    }
    // 3 份文档卡（LabelTile 01/02/03 + 标题 + 原说明 + 箭头）；点击打开 LegalScreen 覆盖。
    StageBlock(index = 1) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DocCard(
                index = "01",
                title = "最终用户须知",
                desc = "MIT 授权关系、使用责任、分发与商标",
                onClick = { onRead(LegalDoc.EULA) },
            )
            DocCard(
                index = "02",
                title = "隐私说明",
                desc = "本机处理、无遥测；存储位置与（net）联网行为",
                onClick = { onRead(LegalDoc.PRIVACY) },
            )
            DocCard(
                index = "03",
                title = "免责声明",
                desc = "按现状提供；备份与验证建议",
                onClick = { onRead(LegalDoc.DISCLAIMER) },
            )
        }
    }
    Spacer(Modifier.height(12.dp))
    // 确认卡：未勾选 hairline；勾选后 accentWash 底 + accentLine 描边；点击整卡 toggle。
    StageBlock(index = 2) {
        BrandPanel(
            modifier = Modifier.fillMaxWidth(),
            shape = TwoFAShapes.dialog,
            color = if (legalAccepted) c.accentWash else c.surface,
            borderColor = if (legalAccepted) c.accentLine else c.hairlineStrong,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle(!legalAccepted) }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.Top,
            ) {
                OobeCheckbox(checked = legalAccepted, onCheckedChange = onToggle)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "我已阅读并同意《最终用户须知》《隐私说明》与《免责声明》",
                        style = AppText.body.copy(fontWeight = FontWeight.Medium),
                        color = c.ink,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = if (legalAccepted) "已确认 · 再次点击卡片可取消" else "点击卡片或左侧方框确认",
                        style = AppText.tagline,
                        color = if (legalAccepted) c.accent else c.ink3,
                    )
                }
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    // 原免责说明 + 回放预勾选提示
    StageBlock(index = 3) {
        Column {
            Text(
                text = "同意仅为确认你已阅读；源代码与 APK 仍按 MIT 许可证提供，本确认不构成 MIT 之外的许可条件。" +
                    "拒绝则无法继续使用本应用（可退出或卸载），但你的 MIT 权利不受影响。",
                style = AppText.tagline,
                color = c.ink3,
            )
            if (isReplay && legalAccepted) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "你已同意当前版本的法律文本（${SettingsRepository.LEGAL_REVISION}），已为你预先勾选；可随时再次查看全文。",
                    style = AppText.tagline,
                    color = c.ink3,
                )
            }
        }
    }
}

@Composable
private fun DocCard(
    index: String,
    title: String,
    desc: String,
    onClick: () -> Unit,
) {
    val c = Paper.colors
    BrandPanel(
        modifier = Modifier.fillMaxWidth(),
        shape = TwoFAShapes.dialog,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LabelTile(text = index, size = 38.dp)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = AppText.subheading,
                    color = c.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = desc,
                    style = AppText.tagline,
                    color = c.ink3,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "查看全文",
                tint = c.ink4,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun OobeCheckbox(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    val c = Paper.colors
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(TwoFAShapes.row)
            .background(if (checked) c.accent else c.surface)
            .border(1.dp, if (checked) c.accent else c.hairlineStrong, TwoFAShapes.row)
            .toggleable(value = checked, role = Role.Checkbox, onValueChange = onCheckedChange),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(
                Icons.Filled.Check,
                contentDescription = null,
                tint = c.onAccent,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

// ── 步骤 3：固定输出目录 ────────────────────────────────────────────────

@Composable
private fun OutputDirStep(
    ctx: Context,
    path: String,
    ready: Boolean,
    pickError: String?,
    onPick: () -> Unit,
) {
    val c = Paper.colors
    val dirLabel = SafUtils.displayOutputDir(ctx, path)
    StageBlock(index = 0) {
        StepHero(
            numeral = "03",
            kicker = "OUTPUT / 输出目录",
            title = "固定输出目录",
            subtitle = "所有转换产物只会写入你选择的这一个目录：不会写回源包所在目录，也不会修改或删除源包。" +
                "之后可在「设置」中随时更换。",
        )
    }
    // 当前目录卡：LabelTile("DIR") + 路径 + 状态 + 主按钮 46dp；保留 pickError 与 SAF 逻辑。
    StageBlock(index = 1) {
        BrandPanel(
            modifier = Modifier.fillMaxWidth(),
            shape = TwoFAShapes.dialog,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.Top) {
                    LabelTile(text = "DIR", size = 42.dp, accent = ready)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Kicker(
                            text = "CURRENT / 当前目录",
                            color = c.ink4,
                            leadingRule = false,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = dirLabel,
                            style = AppText.itemTitle,
                            color = if (ready) c.ink else c.ink3,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(6.dp))
                        when {
                            ready -> Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusBadge(label = "已就绪", tone = StatusTone.OK)
                                Spacer(Modifier.width(8.dp))
                                Text("已获得持久读写授权", style = AppText.tagline, color = c.ink3)
                            }
                            path.isBlank() -> Text(
                                text = "尚未选择目录",
                                style = AppText.tagline,
                                color = c.warn,
                            )
                            else -> Text(
                                text = "目录授权不可用（可能已被撤销，或为旧版本路径），请重新选择。",
                                style = AppText.tagline,
                                color = c.warn,
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                PrimaryActionButton(
                    text = if (path.isBlank()) "选择输出目录" else "更换输出目录",
                    onClick = onPick,
                    modifier = Modifier.fillMaxWidth(),
                    height = 46.dp,
                )
                if (!pickError.isNullOrBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Text(pickError, style = AppText.tagline, color = c.danger)
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    // 3 条规则行（IconTile(Check)）：只写入此处 / 不回写、不改删源包 / 可随时更换。
    StageBlock(index = 2) {
        BrandPanel(
            modifier = Modifier.fillMaxWidth(),
            shape = TwoFAShapes.dialog,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                RuleRow(
                    title = "只写入此处",
                    desc = "所有转换产物只写入你选择的这一个固定目录。",
                )
                HairlineDivider(Modifier.padding(start = 44.dp))
                RuleRow(
                    title = "不回写、不改删源包",
                    desc = "不写回源包所在目录，也不修改、移动或删除源包。",
                )
                HairlineDivider(Modifier.padding(start = 44.dp))
                RuleRow(
                    title = "可随时更换",
                    desc = "可在「设置」中更换目录；授权被撤销时转换前会要求重新选择。",
                )
            }
        }
    }
    Spacer(Modifier.height(10.dp))
    StageBlock(index = 3) {
        Text(
            text = "选择后系统会请求该目录的读写权限并持久保存。若之后在系统设置中撤销授权，转换前会要求重新选择目录。",
            style = AppText.tagline,
            color = c.ink3,
        )
    }
}

@Composable
private fun RuleRow(title: String, desc: String) {
    val c = Paper.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        IconTile(
            icon = Icons.Filled.Check,
            tint = c.accent,
            background = c.accentWash,
            size = 32.dp,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = AppText.body.copy(fontWeight = FontWeight.Medium),
                color = c.ink,
            )
            Spacer(Modifier.height(2.dp))
            Text(desc, style = AppText.tagline, color = c.ink3)
        }
    }
}

// ── 步骤 4：偏好 ────────────────────────────────────────────────────────

@Composable
private fun PrefsStep(
    themeMode: ThemeMode,
    namingPreset: NamingPreset,
    generateContent: Boolean,
) {
    val c = Paper.colors
    StageBlock(index = 0) {
        StepHero(
            numeral = "04",
            kicker = "PREFERENCES / 偏好",
            title = "偏好设置",
            subtitle = "这些设置会立即生效，之后可在「设置」中修改。",
        )
    }
    // 主题分段（原 SettingRow + SegmentedControl，包进 12dp 卡片）
    StageBlock(index = 1) {
        BrandPanel(
            modifier = Modifier.fillMaxWidth(),
            shape = TwoFAShapes.dialog,
        ) {
            SettingRow(label = "主题", desc = "浅色 / 深色 / 跟随系统") {
                SegmentedControl(
                    options = ThemeMode.entries,
                    current = themeMode,
                    labelOf = {
                        when (it) {
                            ThemeMode.LIGHT -> "浅色"
                            ThemeMode.DARK -> "深色"
                            ThemeMode.SYSTEM -> "系统"
                        }
                    },
                    onSelect = { SettingsRepository.setThemeMode(it) },
                )
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    // 输出命名：2 列卡片（label + desc，选中 accentWash / accentLine）；保留 setNamingPreset。
    StageBlock(index = 2) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("输出命名", style = AppText.itemTitle, color = c.ink)
                Spacer(Modifier.weight(1f))
                Text(
                    text = "当前：${namingPreset.label} · ${namingPreset.desc}",
                    style = AppText.tagline,
                    color = c.ink3,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
            Spacer(Modifier.height(8.dp))
            NamingPreset.entries.chunked(2).forEachIndexed { rowIndex, rowPresets ->
                if (rowIndex > 0) Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    rowPresets.forEach { preset ->
                        NamingCard(
                            preset = preset,
                            active = preset == namingPreset,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                        )
                    }
                    if (rowPresets.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    // 内容生成开关行（原 SettingRow + Switch）
    StageBlock(index = 3) {
        BrandPanel(
            modifier = Modifier.fillMaxWidth(),
            shape = TwoFAShapes.dialog,
        ) {
            SettingRow(
                label = "内容生成（可选）",
                desc = "默认开启；关闭只跳过近似贴图生成，结果仍可用",
            ) {
                Switch(
                    checked = generateContent,
                    onCheckedChange = { SettingsRepository.setGenerateContent(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = c.onAccent,
                        checkedTrackColor = c.accent,
                        uncheckedThumbColor = c.ink4,
                        uncheckedTrackColor = c.surface5,
                        uncheckedBorderColor = c.hairlineStrong,
                    ),
                )
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    StageBlock(index = 4) {
        Text(
            text = "其余转换选项（图层修复、着色器适配、物品定义、OptiFine CIT 等）可在「转换」页或「设置」中调整。",
            style = AppText.tagline,
            color = c.ink3,
        )
    }
}

@Composable
private fun NamingCard(
    preset: NamingPreset,
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val c = Paper.colors
    Column(
        modifier = modifier
            .clip(TwoFAShapes.dialog)
            .background(if (active) c.accentWash else c.surface)
            .border(1.dp, if (active) c.accentLine else c.hairlineStrong, TwoFAShapes.dialog)
            .clickable { SettingsRepository.setNamingPreset(preset) }
            .padding(horizontal = 14.dp, vertical = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = preset.label,
                style = AppText.itemTitle,
                color = if (active) c.accent else c.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (active) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "已选择",
                    tint = c.accent,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = preset.desc,
            style = AppText.tagline,
            color = c.ink3,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ── 步骤 5：完成汇总 ────────────────────────────────────────────────────

@Composable
private fun DoneStep(
    ctx: Context,
    isReplay: Boolean,
    legalAccepted: Boolean,
    outputPath: String,
    themeMode: ThemeMode,
    namingPreset: NamingPreset,
    generateContent: Boolean,
    onStart: () -> Unit,
) {
    val c = Paper.colors
    val themeLabel = when (themeMode) {
        ThemeMode.LIGHT -> "浅色"
        ThemeMode.DARK -> "深色"
        ThemeMode.SYSTEM -> "跟随系统"
    }
    StageBlock(index = 0) {
        StepHero(
            numeral = "05",
            kicker = "READY / 完成",
            title = "准备就绪",
            subtitle = if (isReplay) {
                "引导回顾完成。点击「开始使用」返回设置。"
            } else {
                "一切就绪。点击「开始使用」进入主页。"
            },
        )
    }
    // 摘要卡（InfoRow ×5 原数据）
    StageBlock(index = 1) {
        BrandPanel(
            modifier = Modifier.fillMaxWidth(),
            shape = TwoFAShapes.dialog,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Kicker(
                    text = "SUMMARY / 摘要",
                    color = c.ink4,
                    leadingRule = false,
                )
                Spacer(Modifier.height(8.dp))
                InfoRow(
                    label = "法律确认",
                    value = if (legalAccepted) "已同意（${SettingsRepository.LEGAL_REVISION}）" else "未同意",
                )
                InfoRow(label = "固定输出目录", value = SafUtils.displayOutputDir(ctx, outputPath))
                InfoRow(label = "主题", value = themeLabel)
                InfoRow(label = "输出命名", value = namingPreset.label)
                InfoRow(label = "内容生成", value = if (generateContent) "开启" else "关闭")
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    // InkStage READY 横幅：点击 = 开始使用（goNext；与底栏「开始使用」同一时机）。
    StageBlock(index = 2) {
        InkStage(
            modifier = Modifier.fillMaxWidth(),
            onClick = onStart,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Kicker(
                        text = "READY",
                        color = c.onAccent,
                        ruleColor = c.onAccent.copy(alpha = 0.55f),
                    )
                    Spacer(Modifier.weight(1f))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = c.onAccent,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "开始转换你的第一个资源包",
                    style = AppText.sectionTitle,
                    color = c.onAccent,
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "点击进入主页；之后可在「设置」中随时调整偏好与输出目录。",
                    style = AppText.tagline,
                    color = c.onAccent.copy(alpha = 0.80f),
                )
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    StageBlock(index = 3) {
        Text(
            text = "可在「设置 → 引导与法律（GUIDE & LEGAL）→ 法律信息」再次查看法律全文，并在「设置」中更换输出目录与偏好。",
            style = AppText.tagline,
            color = c.ink3,
        )
    }
}

// ── 小部件 ──────────────────────────────────────────────────────────────

// 步骤内块级错峰（2.6.0）：OOBE 舞台用桌面 460ms fade + 10dp（PageStagger 的 spring=false 档）。
// 外壳（顶部品牌/计数、进度线、底栏）不参与错峰；减少动效由 PageStagger 内部直接显示。
// 内部包一层 Column，保证多子节点按垂直方向排布（与原先直接写在步骤 Column 里一致）。
@Composable
private fun StageBlock(index: Int, content: @Composable () -> Unit) {
    // OOBE 不在 AppNavHost 的 LocalPageMotion 内（默认 epoch 在进入后很快过期），
    // 步骤内容在进入数秒后才组合，必须 force=true 才能播放入场错峰。
    PageStagger(index = index, riseDp = 10f, spring = false, force = true) {
        Column(modifier = Modifier.fillMaxWidth()) {
            content()
        }
    }
}

// 每步统一 Hero（2.7.0）：大编号 01–05（numeral，accent）+ Kicker 眉题 + 32sp display 标题
// + 13sp 说明 + RulerLine；取代 2.5/2.6 的 18sp StepHeading。外壳不参与错峰，Hero 由 StageBlock 包裹。
@Composable
private fun StepHero(
    numeral: String,
    kicker: String,
    title: String,
    subtitle: String,
) {
    val c = Paper.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = numeral,
            style = AppText.numeral,
            color = c.accent,
        )
        Spacer(Modifier.width(12.dp))
        Kicker(
            text = kicker,
            modifier = Modifier.weight(1f),
            color = c.ink3,
            ruleColor = c.accentLine,
        )
    }
    Spacer(Modifier.height(8.dp))
    Text(
        text = title,
        style = AppText.display,
        color = c.ink,
    )
    Spacer(Modifier.height(8.dp))
    Text(
        text = subtitle,
        style = AppText.body,
        color = c.ink2,
    )
    Spacer(Modifier.height(14.dp))
    RulerLine(ticks = 28, accentEvery = 4)
    Spacer(Modifier.height(16.dp))
}

// 5 段步骤轨（2.6.0）：
//  - 当前段：填充 0→1 的 380ms ease-out 动画，填充色从墨（ink3）→ accent，高度 2→3dp；
//  - 已过段：保持满填充 accent；未到段：发丝线色空轨（填充不可见）；
//  - 无流动/呼吸装饰；减少动效/动画速率通过 MotionTokens（m.ms → 0 或倍率）统一处理。
@Composable
private fun OobeProgressRail(currentStep: Int) {
    val c = Paper.colors
    val m = motion
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        for (i in 0 until STEP_COUNT) {
            val reached = i <= currentStep
            val isCurrent = i == currentStep
            val fill by animateFloatAsState(
                targetValue = if (reached) 1f else 0f,
                animationSpec = tween(durationMillis = m.ms(380), easing = Motion.easeOut),
                label = "oobe-step-fill-$i",
            )
            val fillColor by animateColorAsState(
                targetValue = if (reached) c.accent else c.ink3,
                animationSpec = tween(durationMillis = m.ms(380), easing = Motion.easeOut),
                label = "oobe-step-fill-color-$i",
            )
            val barHeight by animateDpAsState(
                targetValue = if (isCurrent) 3.dp else 2.dp,
                animationSpec = tween(durationMillis = m.ms(380), easing = Motion.easeOut),
                label = "oobe-step-height-$i",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(barHeight)
                    .clip(TwoFAShapes.row)
                    .background(c.hairline),
            ) {
                val fraction = fill.coerceIn(0f, 1f)
                if (fraction > 0.001f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fraction)
                            .background(fillColor),
                    )
                }
            }
        }
    }
}
