package com.two.pyramid.converter.updater

import androidx.compose.runtime.Composable

// ── pure 构建的空实现（编译期完全排除 updater 与网络代码）─────────────
//
// 与 src/net 的 UpdaterEntry() 同包同签名，因此 SettingsScreen 主代码无条件调用
// `UpdaterEntry()` 即可；pure 变体只编译本文件，APK 的 dex/manifest 中不会出现
// Updater、HttpURLConnection、FileProvider 或 INTERNET / REQUEST_INSTALL_PACKAGES。
@Composable
fun UpdaterEntry() {
    // pure：不显示「检查更新」行（没有任何联网/更新入口）
}
