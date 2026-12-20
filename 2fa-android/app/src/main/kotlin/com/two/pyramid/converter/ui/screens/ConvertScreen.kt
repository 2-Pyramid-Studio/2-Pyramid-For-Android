package com.two.pyramid.converter.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.two.pyramid.converter.queue.ItemProgress
import com.two.pyramid.converter.queue.ProgressRepository
import com.two.pyramid.converter.queue.QueueItem
import com.two.pyramid.converter.queue.QueueRepository
import com.two.pyramid.converter.service.ZipQueueService
import com.two.pyramid.converter.settings.AppSettings
import com.two.pyramid.converter.settings.ConvertOptions
import com.two.pyramid.converter.settings.NamingPreset
import com.two.pyramid.converter.settings.SettingsRepository
import com.two.pyramid.converter.ui.Texts
import com.two.pyramid.converter.ui.components.BrandConfirmDialog
import com.two.pyramid.converter.ui.components.BrandDialog
import com.two.pyramid.converter.ui.components.BrandPanel
import com.two.pyramid.converter.ui.components.BrandSheet
import com.two.pyramid.converter.ui.components.DangerTag
import com.two.pyramid.converter.ui.components.DialogButtonTone
import com.two.pyramid.converter.ui.components.DialogTextButton
import com.two.pyramid.converter.ui.components.HairlineDivider
import com.two.pyramid.converter.ui.components.IconGlyphButton
import com.two.pyramid.converter.ui.components.InfoLine
import com.two.pyramid.converter.ui.components.PageTopBar
import com.two.pyramid.converter.ui.components.PrimaryActionButton
import com.two.pyramid.converter.ui.components.SearchField
import com.two.pyramid.converter.ui.components.SecondaryActionButton
import com.two.pyramid.converter.ui.components.StatusBadge
import com.two.pyramid.converter.ui.components.StatusTone
import com.two.pyramid.converter.ui.components.VersionChip
import com.two.pyramid.converter.ui.components.WarnBanner
import com.two.pyramid.converter.ui.motion.PageStagger
import com.two.pyramid.converter.ui.motion.pressScale
import com.two.pyramid.converter.ui.theme.AppText
import com.two.pyramid.converter.ui.theme.Paper
import com.two.pyramid.converter.ui.theme.TwoFAShapes
import com.two.pyramid.converter.ui.viewmodel.HomeViewModel
import com.two.pyramid.converter.util.SafUtils
import java.util.Locale

// ══ Convert（mapping §4 Convert）══════════════════════════════════════
//
// 保留 v2.1 全部业务逻辑：SAF 选包（takePersistableUriPermission）、入队快照、前台服务启动、
// 通知权限、8 个转换开关（含图层修复、内容生成）、危险项二次确认、26.3/Bedrock 非阻塞警示、
// 真进度（ProgressRepository）、结果面板 skipped/notes。
//
// 视觉重做点：版本选择弹窗 / 详情 sheet 全部改用统一 BrandDialog / BrandSheet 壳；
// 状态徽章用 ok/accent/ink3（不再用蓝色）；危险项 danger + 「会删文件」；26.3/Bedrock 用 warn 色。

// 危险开关（需要 danger 标记 + 二次确认的项）
private enum class DangerKind { DELETE_SHADERS, DELETE_CIT }

@Composable
fun ConvertScreen(onBack: () -> Unit, onOpenSettings: () -> Unit) {
    val ctx = LocalContext.current
    val viewModel: HomeViewModel = viewModel()
    val items by viewModel.queue.collectAsState()
    val progressMap by ProgressRepository.items.collectAsState()
    val lastTargetVersion by SettingsRepository.lastTargetVersion.collectAsState()

    var pendingUri by remember { mutableStateOf<Uri?>(null) }
    var targetVersion by remember { mutableStateOf(lastTargetVersion) }
    var detailItem by remember { mutableStateOf<QueueItem?>(null) }
    var showOutputDirRequired by remember { mutableStateOf(false) }

    // 2.5.0 起唯一输出模式是固定 SAF 目录：开始转换前先校验目录仍可用
    // （OOBE 已保证存在；这里防用户事后撤销授权或在未完成引导时进入）。
    val ensureOutputDir: () -> Boolean = {
        val ready = SafUtils.isOutputDirReady(ctx, SettingsRepository.currentOutputPath())
        if (!ready) showOutputDirRequired = true
        ready
    }

    // ── 前台服务启动（Android 12+ 后台启动限制；Android 13+ 通知权限）──
    val startQueueService: () -> Unit = {
        ContextCompat.startForegroundService(ctx, Intent(ctx, ZipQueueService::class.java))
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ ->
        // 无论是否授权都继续（未授权只是看不到前台通知，转换本身不受影响）
        startQueueService()
    }
    val startQueueWithPermission: () -> Unit = {
        val needPermission =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    ctx,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) != PackageManager.PERMISSION_GRANTED
        if (needPermission) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            startQueueService()
        }
    }

    val pickZipLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                ctx.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            pendingUri = uri
        }
    }

    val onPickZip: () -> Unit = {
        if (ensureOutputDir()) pickZipLauncher.launch(arrayOf("application/zip", "*/*"))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // 顶栏固定、主体错峰（桌面 motion-design.md §二：动内容、不动外壳）
        PageStagger(index = 0) {
            PageTopBar(
                title = "转换",
                onBack = onBack,
                trailing = {
                    if (items.isNotEmpty()) {
                        val hasPending = items.any { it.status is QueueItem.Status.Queued }
                        Box(
                            modifier = Modifier
                                .clip(TwoFAShapes.row)
                                .border(1.dp, Paper.colors.hairline, TwoFAShapes.row)
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                        ) {
                            Text(
                                if (hasPending) "${items.size} 项待转换" else "${items.size} 项",
                                style = AppText.tagline,
                                color = Paper.colors.ink3,
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                    IconGlyphButton(
                        icon = Icons.Filled.Add,
                        contentDescription = "添加 Zip",
                        onClick = onPickZip,
                        tint = Paper.colors.ink2,
                        size = 32.dp,
                        iconSize = 20.dp,
                    )
                },
            )
        }

        PageStagger(index = 1, modifier = Modifier.weight(1f)) {
            Box(modifier = Modifier.fillMaxSize()) {
                if (items.isEmpty()) {
                    ConvertEmpty(onAdd = onPickZip)
                } else {
                    ConvertList(
                        items = items,
                        progress = progressMap,
                        onItemClick = { detailItem = it },
                    )
                }
            }
        }
    }

    // 捕获待转换的 URI：dismiss(after) 会先 onDismiss()（把 pendingUri 置空）再执行 after（onConfirm），
    // 所以 onConfirm 不能依赖 pendingUri 状态，否则会拿到 null 而不入队。
    val pending = pendingUri
    if (pending != null) {
        ConvertVersionDialog(
            fileName = pending.lastPathSegment ?: "pack.zip",
            currentVersion = targetVersion,
            versions = AppSettings.versions,
            onDismiss = { pendingUri = null },
            onConfirm = {
                if (ensureOutputDir()) {
                    viewModel.addFromSaf(pending, targetVersion)
                    SettingsRepository.setLastTargetVersion(targetVersion)
                    startQueueWithPermission()
                }
                pendingUri = null
            },
            onVersionChange = { targetVersion = it },
        )
    }

    if (detailItem != null) {
        val current = items.firstOrNull { it.id == detailItem!!.id }
        BrandSheet(onDismiss = { detailItem = null }) { dismiss ->
            if (current != null) {
                ConvertDetailSheet(
                    item = current,
                    progress = progressMap[current.id],
                    // 移除 / 重试：先让 sheet 退场动画走完（dismiss 会先 onDismiss 关父状态 → 再执行动作）
                    onRemove = {
                        dismiss { QueueRepository.remove(current.id) }
                    },
                    onRetry = {
                        dismiss {
                            if (ensureOutputDir()) {
                                QueueRepository.updateStatus(current.id, QueueItem.Status.Queued)
                                startQueueWithPermission()
                            }
                        }
                    },
                )
            }
        }
    }

    if (showOutputDirRequired) {
        BrandConfirmDialog(
            title = "尚未设置固定输出目录",
            body = "2.5.0 起所有转换结果只写入一个固定输出目录。请先在 设置 → 固定输出目录 选择目录后再转换。",
            confirmLabel = "去设置",
            onConfirm = {
                showOutputDirRequired = false
                onOpenSettings()
            },
            onDismiss = { showOutputDirRequired = false },
        )
    }
}

@Composable
private fun ConvertEmpty(onAdd: () -> Unit) {
    val c = Paper.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BrandPanel(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(c.surface3),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.FolderZip,
                        contentDescription = null,
                        tint = c.ink3,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Spacer(Modifier.height(18.dp))
                Text("还没有待转换的 zip", style = AppText.itemTitle, color = c.ink)
                Spacer(Modifier.height(6.dp))
                Text(
                    "从文件管理器里选一个 Minecraft 资源包",
                    style = AppText.body,
                    color = c.ink3,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(22.dp))
                PrimaryActionButton(text = "选择 Zip 文件", onClick = onAdd)
            }
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "选完文件后可以挑目标版本和转换选项",
            style = AppText.tagline,
            color = c.ink4,
        )
    }
}

@Composable
private fun ConvertList(
    items: List<QueueItem>,
    progress: Map<String, ItemProgress>,
    onItemClick: (QueueItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
    ) {
        // 首屏行错峰入场（PageStagger 的 epoch 守卫：滚动后才组合的行直接显示）；
        // 旧的本地 AnimatedVisibility 已移除，避免双重动画。
        itemsIndexed(items, key = { _, item -> item.id }) { index, item ->
            PageStagger(index = 1 + index.coerceAtMost(5)) {
                ConvertRowCard(
                    item = item,
                    progress = progress[item.id],
                    onClick = { onItemClick(item) },
                )
            }
        }
    }
}

@Composable
private fun ConvertRowCard(item: QueueItem, progress: ItemProgress?, onClick: () -> Unit) {
    val c = Paper.colors
    val statusTone = when (item.status) {
        is QueueItem.Status.Done -> StatusTone.OK
        is QueueItem.Status.Failed -> StatusTone.DANGER
        is QueueItem.Status.Running -> StatusTone.ACCENT
        is QueueItem.Status.Queued -> StatusTone.INK
    }
    val statusLabel = when (item.status) {
        is QueueItem.Status.Done -> "完成"
        is QueueItem.Status.Failed -> "失败"
        is QueueItem.Status.Running -> "转换中"
        is QueueItem.Status.Queued -> "排队中"
    }

    val interactionSource = remember { MutableInteractionSource() }
    BrandPanel(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource = interactionSource, pressedScale = 0.985f)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        item.fileName,
                        style = AppText.itemTitle,
                        color = c.ink,
                        maxLines = 1,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(Modifier.width(8.dp))
                    StatusBadge(label = statusLabel, tone = statusTone)
                }
                Spacer(Modifier.height(5.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    VersionChip("→ ${AppSettings.versionShort(item.targetVersion)}")
                    Spacer(Modifier.width(8.dp))
                    Text(
                        when (val s = item.status) {
                            is QueueItem.Status.Failed -> s.reason
                            is QueueItem.Status.Done -> s.outputPath.substringAfterLast('/')
                            else -> "pack_format ${item.targetVersion}"
                        },
                        style = AppText.tagline,
                        color = c.ink3,
                        maxLines = 1,
                    )
                }
                if (item.status is QueueItem.Status.Running) {
                    Spacer(Modifier.height(8.dp))
                    val percent = progress?.percent ?: 0f
                    LinearProgressIndicator(
                        progress = { percent },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(TwoFAShapes.row),
                        color = c.accent,
                        trackColor = c.surface3,
                    )
                    Spacer(Modifier.height(5.dp))
                    Text(
                        Texts.progressLine(progress?.phase, percent),
                        style = AppText.tagline.copy(fontFeatureSettings = "tnum"),
                        color = c.ink3,
                    )
                }
            }
            if (item.status is QueueItem.Status.Done || item.status is QueueItem.Status.Failed) {
                Spacer(Modifier.width(4.dp))
                IconGlyphButton(
                    icon = Icons.Default.Delete,
                    contentDescription = "移除",
                    onClick = { QueueRepository.remove(item.id) },
                    tint = c.ink4,
                    size = 32.dp,
                    iconSize = 16.dp,
                )
            }
        }
    }
}

@Composable
private fun ConvertVersionDialog(
    fileName: String,
    currentVersion: Int,
    versions: List<AppSettings.VersionEntry>,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onVersionChange: (Int) -> Unit,
) {
    val c = Paper.colors
    var query by remember { mutableStateOf("") }
    val options by SettingsRepository.convertOptions.collectAsState()
    val namingPreset by SettingsRepository.namingPreset.collectAsState()
    var pendingDanger by remember { mutableStateOf<DangerKind?>(null) }

    val filtered = remember(query, versions) {
        if (query.isBlank()) {
            versions
        } else {
            versions.filter {
                it.packFormat.toString().contains(query) ||
                    it.label.contains(query, ignoreCase = true) ||
                    it.range.contains(query, ignoreCase = true) ||
                    it.era.label.contains(query, ignoreCase = true)
            }
        }
    }

    val grouped: List<Pair<AppSettings.VersionEra, List<AppSettings.VersionEntry>>> =
        remember(filtered) {
            AppSettings.VersionEra.entries
                .map { era -> era to filtered.filter { it.era == era } }
                .filter { it.second.isNotEmpty() }
        }

    BrandDialog(
        onDismiss = onDismiss,
        title = "选择目标版本",
        subtitle = fileName,
        maxWidth = 480.dp,
        footer = { dismiss ->
            // 取消：dismiss(null)（退场动画后 onDismiss）；开始转换：dismiss { onConfirm() }（退场后执行）
            DialogTextButton(text = Texts.cancel, onClick = { dismiss(null) }, tone = DialogButtonTone.QUIET)
            DialogTextButton(
                text = Texts.startConvert,
                onClick = { dismiss { onConfirm() } },
                tone = DialogButtonTone.PRIMARY,
            )
        },
    ) {
        SearchField(
            value = query,
            onValueChange = { query = it },
            placeholder = "搜索版本（1.20 / 19 / 试炼…）",
        )

        if (grouped.isEmpty()) {
            Text(
                "没找到匹配「$query」",
                style = AppText.body,
                color = c.ink3,
                modifier = Modifier.padding(vertical = 12.dp),
            )
        } else {
            grouped.forEach { (era, eraItems) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(era.label, style = AppText.itemTitle.copy(fontWeight = FontWeight.Medium), color = c.ink2)
                    Spacer(Modifier.width(6.dp))
                    Text("· ${era.desc}", style = AppText.tagline, color = c.ink4)
                    Spacer(Modifier.weight(1f))
                    Text("${eraItems.size}", style = AppText.numeric, color = c.ink4)
                }
                eraItems.forEach { v ->
                    VersionPickRow(
                        entry = v,
                        selected = v.packFormat == currentVersion,
                        onClick = { onVersionChange(v.packFormat) },
                    )
                }
            }
        }

        // 选择即警示（非阻塞）：26.3 已知问题 / Bedrock 实验性，用 warn 色不用红色
        if (AppSettings.hasKnownIssue(currentVersion)) {
            WarnBanner(title = Texts.java263WarnTitle, body = Texts.java263WarnBody)
        }
        if (AppSettings.isBedrock(currentVersion)) {
            WarnBanner(title = Texts.bedrockWarnTitle, body = Texts.bedrockWarnBody)
        }

        HairlineDivider(modifier = Modifier.padding(top = 8.dp))

        // 转换选项区
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(Texts.optionsTitle, style = AppText.itemTitle, color = c.ink)
            Spacer(Modifier.weight(1f))
            DialogTextButton(
                text = Texts.optionsReset,
                onClick = { SettingsRepository.resetConversionOptions() },
                tone = DialogButtonTone.QUIET,
            )
        }
        Text(Texts.optionsHint, style = AppText.tagline, color = c.ink3)

        ConversionOptionsSection(
            options = options,
            namingPreset = namingPreset,
            onDangerRequest = { kind -> pendingDanger = kind },
        )
    }

    // 危险开关的二次确认
    pendingDanger?.let { kind ->
        val title: String
        val body: String
        when (kind) {
            DangerKind.DELETE_SHADERS -> {
                title = Texts.deleteShadersConfirmTitle
                body = Texts.deleteShadersConfirmBody
            }
            DangerKind.DELETE_CIT -> {
                title = Texts.deleteCitConfirmTitle
                body = Texts.deleteCitConfirmBody
            }
        }
        BrandConfirmDialog(
            title = title,
            body = body,
            confirmLabel = Texts.confirmEnable,
            onConfirm = {
                when (kind) {
                    DangerKind.DELETE_SHADERS -> SettingsRepository.setDeleteShaders(true)
                    DangerKind.DELETE_CIT -> SettingsRepository.setDeleteCit(true)
                }
                pendingDanger = null
            },
            onDismiss = { pendingDanger = null },
        )
    }
}

@Composable
private fun VersionPickRow(
    entry: AppSettings.VersionEntry,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val c = Paper.colors
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .pressScale(interactionSource = interactionSource, pressedScale = 0.985f)
            .clip(TwoFAShapes.row)
            .background(if (selected) c.hover else Color.Transparent)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    entry.label,
                    style = AppText.itemTitle.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    ),
                    color = if (selected) c.accent else c.ink,
                )
                entry.status?.let { status ->
                    Spacer(Modifier.width(6.dp))
                    VersionStatusBadge(status)
                }
            }
            Text(entry.range, style = AppText.tagline, color = c.ink3)
        }
        Text(
            "pack_format ${entry.packFormat}",
            style = AppText.tagline.copy(fontFeatureSettings = "tnum"),
            color = c.ink4,
        )
        if (selected) {
            Spacer(Modifier.width(6.dp))
            Icon(Icons.Filled.Check, contentDescription = null, tint = c.accent, modifier = Modifier.size(16.dp))
        }
    }
}

// 版本状态徽章：latest → accent；stable → ok；recommended → warn；beta → ink3（不用蓝）。
@Composable
private fun VersionStatusBadge(status: AppSettings.VersionStatus) {
    val tone = when (status) {
        AppSettings.VersionStatus.LATEST -> StatusTone.ACCENT
        AppSettings.VersionStatus.STABLE -> StatusTone.OK
        AppSettings.VersionStatus.RECOMMENDED -> StatusTone.WARN
        AppSettings.VersionStatus.BETA -> StatusTone.INK
    }
    StatusBadge(label = status.label, tone = tone)
}

@Composable
private fun ConversionOptionsSection(
    options: ConvertOptions,
    namingPreset: NamingPreset,
    onDangerRequest: (DangerKind) -> Unit,
) {
    val c = Paper.colors

    // adapt_shaders：默认 true，实验功能
    ConversionSwitchRow(
        label = Texts.adaptShadersLabel,
        hint = Texts.adaptShadersHint,
        checked = options.adaptShaders,
        onCheckedChange = { SettingsRepository.setAdaptShaders(it) },
    )
    // fix_alpha_layers：默认 false；开启才改写 PNG 像素，关闭时产物逐字节不变
    ConversionSwitchRow(
        label = Texts.fixAlphaLayersLabel,
        hint = Texts.fixAlphaLayersHint,
        checked = options.fixAlphaLayers,
        onCheckedChange = { SettingsRepository.setFixAlphaLayers(it) },
    )
    // delete_shaders：破坏性，默认 false，danger 标记 + 二次确认
    ConversionSwitchRow(
        label = Texts.deleteShadersLabel,
        hint = Texts.deleteShadersHint,
        checked = options.deleteShaders,
        destructive = true,
        onCheckedChange = { enabled ->
            if (enabled) onDangerRequest(DangerKind.DELETE_SHADERS) else SettingsRepository.setDeleteShaders(false)
        },
    )
    // generate_content：默认 true（可选内容生成）；关闭只跳过近似贴图生成，
    // 物品定义与 CIT 迁移各有独立开关，不受影响
    ConversionSwitchRow(
        label = Texts.generateContentLabel,
        hint = Texts.generateContentHint,
        checked = options.generateContent,
        onCheckedChange = { SettingsRepository.setGenerateContent(it) },
    )
    // convert_item_definitions：默认 true
    ConversionSwitchRow(
        label = Texts.convertItemDefinitionsLabel,
        hint = Texts.convertItemDefinitionsHint,
        checked = options.convertItemDefinitions,
        onCheckedChange = { SettingsRepository.setConvertItemDefinitions(it) },
    )
    // convert_cit：默认 false（止血）；delete_cit 开启时禁用（删除优先）
    ConversionSwitchRow(
        label = Texts.convertCitLabel,
        hint = if (options.deleteCit) Texts.deleteCitOverridesConvertCit else Texts.convertCitHint,
        checked = options.convertCit,
        enabled = !options.deleteCit,
        onCheckedChange = { SettingsRepository.setConvertCit(it) },
    )
    // delete_cit：破坏性，默认 false，优先级高于 convert_cit
    ConversionSwitchRow(
        label = Texts.deleteCitLabel,
        hint = Texts.deleteCitHint,
        checked = options.deleteCit,
        destructive = true,
        onCheckedChange = { enabled ->
            if (enabled) onDangerRequest(DangerKind.DELETE_CIT) else SettingsRepository.setDeleteCit(false)
        },
    )
    // write_gen_metadata：默认 true（仅 Java 目标写 2pyr-gen.json）
    ConversionSwitchRow(
        label = Texts.genMetadataLabel,
        hint = Texts.genMetadataHint,
        checked = options.writeGenMetadata,
        onCheckedChange = { SettingsRepository.setWriteGenMetadata(it) },
    )

    Spacer(Modifier.height(6.dp))
    Text(Texts.namingTitle, style = AppText.itemTitle, color = c.ink)
    Text(Texts.namingHint, style = AppText.tagline, color = c.ink3)
    Spacer(Modifier.height(6.dp))
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        NamingPreset.entries.forEach { preset ->
            val active = preset == namingPreset
            val interactionSource = remember(preset) { MutableInteractionSource() }
            Box(
                modifier = Modifier
                    .pressScale(interactionSource = interactionSource, pressedScale = 0.97f)
                    .clip(TwoFAShapes.row)
                    .background(if (active) c.accent.copy(alpha = 0.12f) else c.surface3)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = LocalIndication.current,
                    ) { SettingsRepository.setNamingPreset(preset) }
                    .padding(horizontal = 10.dp, vertical = 5.dp),
            ) {
                Text(
                    preset.label,
                    style = AppText.tagline.copy(
                        fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    color = if (active) c.accent else c.ink3,
                )
            }
        }
    }
    Spacer(Modifier.height(4.dp))
    Text(namingPreset.desc, style = AppText.tagline, color = c.ink4)
}

@Composable
private fun ConversionSwitchRow(
    label: String,
    hint: String,
    checked: Boolean,
    destructive: Boolean = false,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    val c = Paper.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    label,
                    style = AppText.body.copy(fontWeight = FontWeight.Medium),
                    color = if (destructive) c.danger else c.ink,
                )
                if (destructive) {
                    Spacer(Modifier.width(6.dp))
                    DangerTag(Texts.dangerTag)
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(
                hint,
                style = AppText.tagline,
                color = if (enabled) c.ink3 else c.ink4,
            )
        }
        Spacer(Modifier.width(10.dp))
        Switch(
            checked = checked,
            enabled = enabled,
            onCheckedChange = onCheckedChange,
            colors = if (destructive) {
                SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = c.danger,
                    uncheckedThumbColor = c.ink4,
                    uncheckedTrackColor = c.surface5,
                    uncheckedBorderColor = c.hairlineStrong,
                )
            } else {
                SwitchDefaults.colors(
                    checkedThumbColor = c.onAccent,
                    checkedTrackColor = c.accent,
                    uncheckedThumbColor = c.ink4,
                    uncheckedTrackColor = c.surface5,
                    uncheckedBorderColor = c.hairlineStrong,
                )
            },
        )
    }
}

@Composable
private fun ConvertDetailSheet(
    item: QueueItem,
    progress: ItemProgress?,
    onRemove: () -> Unit,
    onRetry: () -> Unit,
) {
    val c = Paper.colors
    val clipboardManager = LocalClipboardManager.current
    var notesExpanded by remember(item.id) { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(item.fileName, style = AppText.sectionTitle, color = c.ink)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            VersionChip("→ ${AppSettings.versionLabel(item.targetVersion)}")
            Spacer(Modifier.width(8.dp))
            StatusBadge(
                label = when (item.status) {
                    is QueueItem.Status.Done -> "完成"
                    is QueueItem.Status.Failed -> "失败"
                    is QueueItem.Status.Running -> "转换中"
                    is QueueItem.Status.Queued -> "排队中"
                },
                tone = when (item.status) {
                    is QueueItem.Status.Done -> StatusTone.OK
                    is QueueItem.Status.Failed -> StatusTone.DANGER
                    is QueueItem.Status.Running -> StatusTone.ACCENT
                    is QueueItem.Status.Queued -> StatusTone.INK
                },
            )
        }
        Spacer(Modifier.height(16.dp))

        when (val s = item.status) {
            is QueueItem.Status.Done -> {
                if (s.sourceVersion > 0) {
                    InfoLine(
                        label = "版本",
                        value = "${AppSettings.versionShort(s.sourceVersion)} → " +
                            AppSettings.versionShort(item.targetVersion),
                    )
                    Spacer(Modifier.height(10.dp))
                }
                InfoLine(label = "输出路径", value = s.outputPath)
                if (s.elapsedMs > 0) {
                    Spacer(Modifier.height(10.dp))
                    InfoLine(label = "耗时", value = formatElapsed(s.elapsedMs))
                }
                if (s.skipped > 0) {
                    Spacer(Modifier.height(10.dp))
                    InfoLine(label = "跳过的任务数", value = "${s.skipped}")
                }
                if (s.notes.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    NotesSection(
                        notes = s.notes,
                        expanded = notesExpanded,
                        onToggle = { notesExpanded = !notesExpanded },
                    )
                }
                Spacer(Modifier.height(18.dp))
                HairlineDivider()
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                ) {
                    SecondaryActionButton(text = "移除", onClick = onRemove, height = 32.dp)
                    PrimaryActionButton(
                        text = "复制路径",
                        onClick = {
                            runCatching {
                                clipboardManager.setText(AnnotatedString(s.outputPath))
                            }
                        },
                        height = 32.dp,
                    )
                }
            }
            is QueueItem.Status.Failed -> {
                InfoLine(label = "失败原因", value = s.reason)
                Spacer(Modifier.height(18.dp))
                HairlineDivider()
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                ) {
                    SecondaryActionButton(text = "移除", onClick = onRemove, height = 32.dp)
                    PrimaryActionButton(text = "重新转换", onClick = onRetry, height = 32.dp)
                }
            }
            is QueueItem.Status.Running -> {
                val percent = progress?.percent ?: 0f
                LinearProgressIndicator(
                    progress = { percent },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(TwoFAShapes.row),
                    color = c.accent,
                    trackColor = c.surface3,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    Texts.progressLine(progress?.phase, percent),
                    style = AppText.body.copy(fontFeatureSettings = "tnum"),
                    color = c.ink3,
                )
            }
            is QueueItem.Status.Queued -> {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                ) {
                    PrimaryActionButton(text = "开始转换", onClick = onRetry, height = 32.dp)
                }
            }
        }
    }
}

// 引擎备注（notes）：既有跳过原因也有普通进展（如「写出 12 个物品定义」），
// 所以标题用「引擎备注」而不是「跳过原因」。
@Composable
private fun NotesSection(notes: List<String>, expanded: Boolean, onToggle: () -> Unit) {
    val c = Paper.colors
    Column {
        Text("引擎备注（含跳过原因与普通进展）", style = AppText.tagline, color = c.ink3)
        Spacer(Modifier.height(4.dp))
        val visible = if (expanded) notes else notes.take(3)
        visible.forEach { note ->
            Text("· $note", style = AppText.tagline, color = c.ink2)
        }
        if (notes.size > 3) {
            Spacer(Modifier.height(4.dp))
            Text(
                text = if (expanded) "收起" else "展开全部（${notes.size} 条）",
                style = AppText.tagline.copy(fontWeight = FontWeight.Medium),
                color = c.accent,
                modifier = Modifier
                    .clip(TwoFAShapes.row)
                    .clickable(onClick = onToggle)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            )
        }
    }
}

private fun formatElapsed(ms: Long): String =
    String.format(Locale.US, "%.1fs", ms / 1000.0)
