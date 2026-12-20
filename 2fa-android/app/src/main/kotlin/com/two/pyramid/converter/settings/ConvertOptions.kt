package com.two.pyramid.converter.settings

/**
 * 转换选项快照（本地 DTO）。
 *
 * 字段与 Rust convert-core 的 UniFFI `ConvertOptions` 一一对应（2.206.0 / 报告 §2）；
 * binding 重新生成后由 [com.two.pyramid.converter.native.RustNative] 映射成生成类型，
 * **不手改生成代码**。
 *
 * 共 **8 个转换开关**（默认值严格对齐桌面 2.206.0）：
 *  - [fixAlphaLayers] = false：2.2.0 起是真实实现（修复 PNG 透明像素的 RGB 异常），
 *    默认关、UI 暴露；开启才改写 PNG 像素，关闭时产物逐字节不变；
 *  - [adaptShaders] = true（计划级过滤）；
 *  - [deleteShaders] = false（破坏性，会删文件）；
 *  - [convertItemDefinitions] = true；
 *  - [convertCit] = false（2026-10 止血默认关；关闭不删源文件）；
 *  - [deleteCit] = false（破坏性，优先于 convertCit）；
 *  - [generateContent] = true（2.4.0 新增，可选内容生成：按已有贴图近似生成目标版本新增内容；
 *    关闭只跳过近似贴图生成，物品定义与 CIT 各有独立开关；2pyr-gen.json 的 options 第 7 项）；
 *  - [writeGenMetadata] = true（仅 Java 目标写 2pyr-gen.json；记录 7 项开关，含 generateContent）。
 *
 * [outputNaming] = null 表示交给引擎默认模板 `[Ver][Name]`（与契约 `Option<String>` 一致）。
 */
data class ConvertOptions(
    /** 目标 pack_format（Bedrock = 1000）。入队时冻结进 QueueItem。 */
    val targetVersion: Int = AppSettings.defaultTargetVersion,
    val fixAlphaLayers: Boolean = false,
    val adaptShaders: Boolean = true,
    val deleteShaders: Boolean = false,
    val convertItemDefinitions: Boolean = true,
    val convertCit: Boolean = false,
    val deleteCit: Boolean = false,
    // 字段顺序对齐 Rust ConvertOptions：delete_cit → generate_content → write_gen_metadata
    val generateContent: Boolean = true,
    val writeGenMetadata: Boolean = true,
    val outputNaming: String? = null,
) {
    /** 危险/破坏性开关是否全部关闭（用于设置页摘要与二次确认逻辑）。 */
    val hasDestructive: Boolean get() = deleteShaders || deleteCit
}

/**
 * 输出命名模板预设（桌面 UI 是自由模板 + 占位符按钮，Android 先做 3 个等价预设）。
 *
 * 引擎侧占位符语义（桌面 `pack/version_converter.rs:473-485`）：
 *  - `[Ver]` → `[Java 1.20-1.20.1]` 之类的版本前缀
 *  - `[Name]` → 源包名
 *  - `[Time]` → `YYYYMMDD-HHMMSS`
 * 默认 `[Ver][Name]`；冲突不覆盖、追加 `(n)`。
 */
enum class NamingPreset(val template: String, val label: String, val desc: String) {
    VERSION_NAME("[Ver][Name]", "版本 + 名称", "例：[Java 1.21.5]MyPack.zip"),
    VERSION_TIME("[Ver][Time]", "版本 + 时间", "例：[Java 1.21.5]20261024-153000.zip"),
    NAME_ONLY("[Name]", "仅名称", "例：MyPack.zip"),
    ;

    /**
     * 传给引擎的 output_naming：默认预设传 null，让引擎用自己的默认模板，
     * 其余传模板字符串（契约 §4.1：None => "[Ver][Name]"）。
     */
    val engineTemplate: String? get() = if (this == VERSION_NAME) null else template

    companion object {
        /** 从持久化值 / 引擎模板还原预设（兼容旧预设名 default/timestamp/overwrite）。 */
        fun fromTemplate(template: String?): NamingPreset = when (template) {
            null, "", "[Ver][Name]", "default" -> VERSION_NAME
            "[Ver][Time]", "timestamp" -> VERSION_TIME
            "[Name]", "overwrite" -> NAME_ONLY
            else -> VERSION_NAME
        }
    }
}

/** 主题模式（契约 §5.3 / 报告 E3：App 比桌面多一个三档选择器）。 */
enum class ThemeMode(val label: String, val value: String) {
    LIGHT("浅色", "light"),
    DARK("深色", "dark"),
    SYSTEM("跟随系统", "system"),
    ;

    companion object {
        fun fromValue(value: String?): ThemeMode =
            entries.firstOrNull { it.value == value } ?: SYSTEM
    }
}

// 2.5.0 起不再提供输出模式选择：所有转换产物只写入同一个固定 SAF 输出目录
// （SettingsRepository.outputPath）。旧的 FOLLOW（跟随源文件）与裸文件系统路径已移除。

/**
 * 界面动画开关（桌面 2.6.0 起的「界面动画」三档，默认跟随系统）。
 *
 * - ON：始终播放装饰性动效；
 * - SYSTEM：跟随系统「移除动画」/ animator scale；
 * - OFF：关闭装饰性动效（错峰、blur、墨点、位移），但保留加载/进度/按压等状态反馈。
 */
enum class MotionMode(val label: String, val value: String) {
    ON("开启", "on"),
    SYSTEM("跟随系统", "system"),
    OFF("关闭", "off"),
    ;

    companion object {
        fun fromValue(value: String?): MotionMode =
            entries.firstOrNull { it.value == value } ?: SYSTEM
    }
}
