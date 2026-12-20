package com.two.pyramid.converter.ui.legal

// ◈ 法律文档目录（2.5.0 新增）
//
// App 内法律阅读器 / OOBE 使用须知共用的 6 份文档定义。文件与仓库 legal/ 一一对应：
//   中文：assets/legal/zh/<file>     （由 tools/sync-legal-assets.py 从仓库 legal/<file> 生成）
//   英文：assets/legal/en/<file>     （来源 legal/en/<file>）
// 标题为 App 内展示用的短标题（不是文档 H1 全文），按当前语言切换。

const val LEGAL_ASSET_DIR = "legal"

const val LEGAL_REPO_BASE = "https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/blob/main/"

enum class LegalDoc(val file: String, val titleZh: String, val titleEn: String) {
    EULA("EULA.md", "最终用户须知", "End User Agreement"),
    PRIVACY("PRIVACY.md", "隐私说明", "Privacy Policy"),
    DISCLAIMER("DISCLAIMER.md", "免责声明", "Disclaimer"),
    THIRD_PARTY("THIRD-PARTY-NOTICES.md", "第三方组件声明", "Third-Party Notices"),
    SECURITY("SECURITY.md", "安全策略", "Security Policy"),
    CONTRIBUTING("CONTRIBUTING.md", "贡献指南", "Contributing"),
    ;

    fun title(language: LegalLanguage): String = when (language) {
        LegalLanguage.ZH -> titleZh
        LegalLanguage.EN -> titleEn
    }

    // 资产相对路径：legal/<lang>/<file>（用 AssetManager.open 读取）。
    fun assetPath(language: LegalLanguage): String = "$LEGAL_ASSET_DIR/${language.code}/$file"
}

enum class LegalLanguage(val code: String, val label: String) {
    ZH("zh", "中文"),
    EN("en", "English"),
}

object LegalDocs {
    // 全部 6 份文档，顺序固定（阅读器页签 / 目录都按此顺序）。
    val items: List<LegalDoc> = LegalDoc.entries

    // 仓库根地址（相对链接 ../LICENSE、../README.md 等指向 GitHub 网页）。
    const val repoBase: String = LEGAL_REPO_BASE

    fun byFile(fileName: String): LegalDoc? {
        val name = fileName.trim().substringAfterLast('/').substringAfterLast('\\')
        return items.firstOrNull { it.file.equals(name, ignoreCase = true) }
    }
}
