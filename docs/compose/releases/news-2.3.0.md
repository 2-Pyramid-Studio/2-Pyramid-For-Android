# 2.3.0

> 本次主题：**可选更新 + 双构建**。从本版起每次发布提供两个 APK：**pure（纯净版）**完全离线、编译期
> 不含更新/网络代码；**net（网络版）**额外带**可选、仅手动**的更新组件（GitHub Releases 检查 →
> HTTPS 下载 → SHA-256 校验 → 系统安装器由你确认）。两个构建功能一致、同包名同签名，可互相覆盖安装。
> 引擎与转换行为无改动。**本版有破坏性变更**：包名为 `com.two.pyramid.converter`，详见第零节。

**构建号：** `BUILD 23000` ｜ **tag：** `Stable-2.3.0` ｜ **最低系统：** Android 12（API 31）

---

## 零、破坏性变更：包名与仓库变更

- **包名**：`applicationId` / `namespace` / Kotlin package 从 `com.twopyramid.twofa` 改为
  **`com.two.pyramid.converter`** —— Android 视为**两个不同应用**：**旧版 2.2.0 不能覆盖升级到 2.3.0**，
  两者可共存；要干净切换请先卸载旧版（旧版设置 / 历史**不会迁移**）。2.3.0 的 pure ↔ net 同包名同签名，
  可直接互相覆盖安装。
- **仓库**：Android 仓库迁移到 `2-Pyramid-Studio/2-Pyramid-For-Android`；**2.3.0 起** net 更新器检查
  新仓库 Releases（2.2.0 及更早没有更新器，不参与应用内更新）。

## 一、两种构建：pure / net

| | **pure（纯净版）** | **net（网络版）** |
|---|---|---|
| `INTERNET` 权限 | **无**（系统层面禁止联网） | 有（仅更新检查/下载） |
| 更新组件 | **无**（编译期不包含 updater 代码） | 设置 → 关于 →「检查更新」（仅手动） |
| `REQUEST_INSTALL_PACKAGES` | 无 | 有（更新时由系统安装器确认） |
| 转换能力 / 界面 | 完全相同 | 完全相同 |
| 体积 | 略小 | 略大（仅多更新组件，差异很小） |

- 两个 APK：`2-Pyramid-Android-2.3.0-pure.apk` / `2-Pyramid-Android-2.3.0-net.apk`，各带同名 `.apk.sha256`；
- 不想让应用有任何联网能力 → **pure**；接受「设置里手动检查更新」→ **net**；
- **本地验证**：`assemblePureDebug` / `assembleNetDebug` 均 BUILD SUCCESSFUL；`aapt2` 确认 pure **无**
  `INTERNET` / `REQUEST_INSTALL_PACKAGES`、net **有**；pure 产物无 updater 实现类 / `FileProvider`；
  两 APK 同包名 / versionCode / apksigner 证书（release 变体由发布 CI 构建）。

## 二、更新行为（仅 net、仅手动）

- **不自动检查、不后台检查、不静默下载、不自动安装**：只有你点「设置 → 关于 → 检查更新」才联网，
  关闭对话框即停止；
- 检查**新仓库** `2-Pyramid-Studio/2-Pyramid-For-Android` 的 GitHub Releases `latest`；`latest` 只指向
  非 prerelease 的正式版，因此 `Beta-*` / `UnStable-*` 不会被推送（仅 Stable / Safe）；
- 经 **HTTPS** 下载 `-net.apk` 到应用缓存，读取 Release 的 `.sha256` 并**本地重算 SHA-256 比对**；
  不匹配立即删除并报错，**没有「跳过校验」入口**；校验通过后交给 **Android 系统安装器**由你确认
  （未授予「安装未知应用」时引导到系统设置授权后重试）。

## 三、安装 / 校验

下载对应构建的 APK 与同名 `.apk.sha256` 后校验完整性：

```bash
sha256sum -c 2-Pyramid-Android-2.3.0-pure.apk.sha256   # 或 -net 版
```

```powershell
Get-FileHash .\2-Pyramid-Android-2.3.0-net.apk -Algorithm SHA256
```

两个 APK 的 SHA-256 由 CI 构建后分别计算，随 Release 附带同名 `.apk.sha256` 并写在 Release 正文
（news 不写死哈希）。<!-- SHA256: CI-computed; see release body and .apk.sha256 assets -->

> **签名说明**：官方打包使用仓库内公开的 **debug keystore**（`tools/ci/debug.keystore`，alias/password
> 为 Android 标准 debug 值），便于覆盖安装与自建包互操作；它不是发行级密钥，**任何人都能重签**。
> 请只从本仓库 Releases 下载并用 `.sha256` 校验；需要更强保证请从源码自行构建。

## 四、已知限制

- **更新流程未真机验证**：API 检查、下载、校验、系统安装器确认与「未知来源」授权引导仍需实测；
  弱网/断网交互亦然；
- **net 会联网**：仅手动检查时访问 GitHub（`api.github.com`、`github.com` /
  `objects.githubusercontent.com`）；pure 无 `INTERNET` 权限、完全离线；
- **仅 Stable / Safe 渠道**；**不做增量/断点续传**（每次下载完整 APK）；
- 仅 Android 12+ / arm64-v8a；仍为公开 debug keystore 签名（签名不证明来源，完整性 = HTTPS +
  Release `.sha256` + 系统安装器确认）；
- 转换能力与 2.2.0 相同（本版无引擎/转换行为变化）：只输出 zip、无 CLI、Bedrock 实验性、
  OptiFine CIT 默认关闭、真机行为待验证。

---

## English summary

**2.3.0** ships **two builds** plus an **optional manual updater**, and contains a **breaking package rename**:

- **Breaking**: the app id / package is now **`com.two.pyramid.converter`** (was `com.twopyramid.twofa`), so
  2.3.0 is a **separate app** from 2.2.0 — it **cannot be installed as an upgrade over 2.2.0** (both can
  coexist); a clean switch means uninstalling the old version, and old settings/history are not inherited.
  The Android repository moved to `2-Pyramid-Studio/2-Pyramid-For-Android`; from 2.3.0 the net updater checks
  that repository (2.2.0 and earlier had no updater).
- **pure** is fully offline — **no `INTERNET` permission**, updater compiled out. **net** adds a manual
  "check for updates" entry (Settings → About; `INTERNET` + `REQUEST_INSTALL_PACKAGES`).
- Updates are **manual only**: no background checks, no silent downloads, no automatic installs. The app
  queries GitHub Releases `latest` (Stable/Safe only), downloads `-net.apk` over HTTPS, verifies it against
  the Release `.sha256` (recomputed locally, no skip path) and hands it to the system installer.
- New 2.3.0 pure ↔ net builds install over each other (same package/signature). Assets:
  `2-Pyramid-Android-2.3.0-pure.apk` / `-net.apk`, each with a same-named `.apk.sha256`.

**Install** — sideload the build you prefer from GitHub Releases (Android 12+, arm64-v8a), verify the published
`.apk.sha256`; APKs use the project's public debug keystore, not a distribution key. **Known limits** — update
flow not validated on a device yet; Stable/Safe only; no resumable downloads; no telemetry; conversion
behaviour unchanged from 2.2.0.

---

完整变更记录见 [CHANGELOG.md](../../../CHANGELOG.md) · 隐私与安全见 [legal/PRIVACY.md](../../../legal/PRIVACY.md) 与 [legal/SECURITY.md](../../../legal/SECURITY.md)
