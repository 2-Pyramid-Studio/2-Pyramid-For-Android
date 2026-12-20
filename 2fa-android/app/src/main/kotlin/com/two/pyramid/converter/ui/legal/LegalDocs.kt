package com.two.pyramid.converter.ui.legal

// ◈ 法律文档目录（2.5.0 新增；2.7.0 增展示摘要）
//
// App 内法律阅读器 / OOBE 使用须知共用的 6 份文档定义。文件与仓库 legal/ 一一对应：
//   中文：assets/legal/zh/<file>     （由 tools/sync-legal-assets.py 从仓库 legal/<file> 生成）
//   英文：assets/legal/en/<file>     （来源 legal/en/<file>）
// 标题为 App 内展示用的短标题（不是文档 H1 全文），按当前语言切换。
//
// 2.7.0：新增 descZh / descEn —— 仅用于法律阅读器「文档库」目录卡与阅读页 meta 带的摘要，
// **不改法律正文**（正文仍以 legal/ 资产为准）。英文摘要为中文摘要的对应翻译。

const val LEGAL_ASSET_DIR = "legal"

const val LEGAL_REPO_BASE = "https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/blob/main/"

enum class LegalDoc(
    val file: String,
    val titleZh: String,
    val titleEn: String,
    val descZh: String,
    val descEn: String,
) {
    EULA(
        "EULA.md",
        "最终用户须知",
        "End User Agreement",
        "MIT 授权关系、使用责任与分发",
        "MIT licensing, use responsibilities and redistribution",
    ),
    PRIVACY(
        "PRIVACY.md",
        "隐私说明",
        "Privacy Policy",
        "本机存储、权限与（net）联网行为",
        "On-device storage, permissions and (net) network behavior",
    ),
    DISCLAIMER(
        "DISCLAIMER.md",
        "免责声明",
        "Disclaimer",
        "按现状提供，备份与验证建议",
        "Provided as-is; backup and verification advice",
    ),
    THIRD_PARTY(
        "THIRD-PARTY-NOTICES.md",
        "第三方组件声明",
        "Third-Party Notices",
        "随包第三方组件与许可",
        "Bundled third-party components and licenses",
    ),
    SECURITY(
        "SECURITY.md",
        "安全策略",
        "Security Policy",
        "漏洞报告与支持版本",
        "Vulnerability reporting and supported versions",
    ),
    CONTRIBUTING(
        "CONTRIBUTING.md",
        "贡献指南",
        "Contributing",
        "开发约定、构建与提交流程",
        "Development conventions, build and contribution flow",
    ),
    ;

    fun title(language: LegalLanguage): String = when (language) {
        LegalLanguage.ZH -> titleZh
        LegalLanguage.EN -> titleEn
    }

    /** 文档库卡片 / 阅读页 meta 的摘要（展示用，不是法律正文）。 */
    fun desc(language: LegalLanguage): String = when (language) {
        LegalLanguage.ZH -> descZh
        LegalLanguage.EN -> descEn
    }

    // 资产相对路径：legal/<lang>/<file>（用 AssetManager.open 读取）。
    fun assetPath(language: LegalLanguage): String = "$LEGAL_ASSET_DIR/${language.code}/$file"
}

enum class LegalLanguage(val code: String, val label: String) {
    ZH("zh", "中文"),
    EN("en", "English"),
}

object LegalDocs {
    // 全部 6 份文档，顺序固定（阅读器目录 / 「下一份」都按此顺序）。
    val items: List<LegalDoc> = LegalDoc.entries

    // 仓库根地址（相对链接 ../LICENSE、../README.md 等指向 GitHub 网页）。
    const val repoBase: String = LEGAL_REPO_BASE

    // 仓库主页（去掉 blob/main/ 尾部）：目录底部「在 GitHub 查看仓库」链接用。
    val repoUrl: String
        get() = repoBase.substringBefore("/blob/")

    fun byFile(fileName: String): LegalDoc? {
        val name = fileName.trim().substringAfterLast('/').substringAfterLast('\\')
        return items.firstOrNull { it.file.equals(name, ignoreCase = true) }
    }

    /** 目录序号（"01".."06"）：LabelTile / Kicker 展示用。 */
    fun indexLabel(doc: LegalDoc): String {
        val idx = items.indexOf(doc)
        return if (idx < 0) "00" else (idx + 1).toString().padStart(2, '0')
    }

    /** 下一份文档；最后一份返回 null（不循环，目录末尾显示结束标记）。 */
    fun next(doc: LegalDoc): LegalDoc? {
        val idx = items.indexOf(doc)
        return if (idx < 0) null else items.getOrNull(idx + 1)
    }
}
