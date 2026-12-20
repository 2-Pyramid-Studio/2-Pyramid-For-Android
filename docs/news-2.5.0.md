# 2.5.0

> 本次主题：**首次启动引导（OOBE）+ 配套法律 + 仅固定输出目录**。首次安装、升级到 2.5.0 或法律文本实质
> 修订后，应用会显示 5 步引导：欢迎 → 使用须知与法律确认 → 选择固定输出目录 → 偏好设置 → 完成。
> 6 份法律文件（中 / 英）随 APK 打包、App 内可读，你须显式勾选确认已阅读。转换产物**只**写入你在
> 引导 / 设置中选定的**一个固定目录** —— 不再提供「跟随源文件」，不会写回源包目录。
> 本版**不改**引擎行为（仍与桌面 2.206.0 同源）、包名、仓库、签名或更新器；2.3.x / 2.4.x 可直接覆盖升级。
> 本版是普通 `Stable-` 更新（非强制）。

**构建号：** `BUILD 25000` ｜ **tag：** `Stable-2.5.0` ｜ **最低系统：** Android 12（API 31）

---

## 一、首次启动引导（OOBE，5 步）

| 步骤 | 内容 |
|---|---|
| ① 欢迎 | 品牌、版本号 / BUILD、构建类型（pure / net）、能力要点（28 目标 / 8 开关 / 本机转换） |
| ② 使用须知 | 关键摘要 + 打开《最终用户须知》《隐私说明》《免责声明》全文；必须勾选「我已阅读并同意」 |
| ③ 固定输出目录 | 选择唯一输出目录（系统 SAF 目录选择器，持久授权）；未选中 / 不可用不能继续 |
| ④ 偏好设置 | 主题三档、输出命名预设、内容生成（默认开） |
| ⑤ 完成 | 汇总确认，点「开始使用」进入主界面 |

- 法律确认的勾选**只是确认你已阅读**，不构成 MIT 之外的许可条件（EULA §0 口径不变）；不同意可退出 /
  卸载应用，你依 MIT 已有的权利不受影响。
- 接受记录（是否完成、法律版本、接受时间）**只保存在本机**，不上传、不联网；卸载 / 清数据后重新引导。
- 升级的老用户也会看到一次（设置 / 历史保留）；可在「设置 → 引导与法律（GUIDE & LEGAL）→ 重新查看
  使用引导」回放（不重置设置、历史与接受记录）；回放时若已接受当前法律版本会预先勾选。

## 二、配套法律：6 份全文随包、中英可切换

- 应用内可读 6 份法律文件（`assets/legal/{zh,en}/`：EULA、PRIVACY、DISCLAIMER、THIRD-PARTY-NOTICES、
  SECURITY、CONTRIBUTING）；**OOBE 第 2 步可打开 EULA / PRIVACY / DISCLAIMER 三份全文**；「设置 → 引导与
  法律（GUIDE & LEGAL）→ 法律信息」可读全部 6 份；中文 / English 切换。
- 阅读器是**自研**轻量 Markdown 渲染（零新增依赖，无 WebView / 第三方 Markdown 库）；`./DISCLAIMER.md`
  等相对链接在应用内切换，仓库文件跳 GitHub。
- 法律文本同步更新（中英）：OOBE 与法律确认、固定输出目录、接受记录仅本机、修订后重新确认；6 份由仓库
  `legal/` 经 `python tools/sync-legal-assets.py` 生成并随包分发。
- 本版**无新增采集、无新增权限、无新增联网行为**；THIRD-PARTY 依赖表不变。

## 三、仅固定输出目录（**行为变更**）

- **删除「跟随源文件」输出模式**：转换产物**只**写入你在引导 / 「设置 → 转换（CONVERT）→ 固定输出目录」
  中选定的**一个固定目录**（SAF 树 URI + 持久授权）。应用**不写回**源包所在目录，也不修改 / 删除源包。
- 未设置固定目录、授权被撤销、或目录被删除 / 改名时：设置页 / 转换页提示重新选择，**阻止开始转换**，
  不会静默写入其它位置；写入失败会明确失败并保留原因（不暴露 staging 路径）。
- **升级迁移**：保留主题 / 命名 / 内容生成 / 转换选项 / 历史 / 开发者模式；旧的可用 **FIXED SAF** 目录
  会在引导中预填；旧的「跟随源文件」（或空值 / 旧文件系统路径 / 失效授权）需在引导中重新选择。
- 固定目录内同名文件由系统文件接口追加 `(1)` / `(2)`，不覆盖已有文件。

## 四、不变的部分

- 引擎仍与桌面 **2.206.0** 同源、行为不变：**28 目标 / 8 开关 / `2pyr-gen.json` 记录 7 项**；
  `cargo test --lib` 285 passed / 6 ignored（发布前复核）。
- 包名 `com.two.pyramid.converter`、仓库 `2-Pyramid-Studio/2-Pyramid-For-Android`、公开 debug keystore
  签名与 net 更新器均不变；2.3.x / 2.4.x 可直接覆盖升级（2.2.0 及更早仍是不同应用）。
- 更新器资产命名不变（`-pure.apk` / `-net.apk` + 各自 `.apk.sha256`）：**2.4.0 的 net 更新器可发现并
  升级到 2.5.0**（仅手动、仅 Stable/Safe）。

## 五、安装 / 校验

发布资产（共 4 个）：`2-Pyramid-Android-2.5.0-pure.apk`、`2-Pyramid-Android-2.5.0-net.apk`，以及各自同名
`.apk.sha256`。下载对应构建后校验：

```bash
sha256sum -c 2-Pyramid-Android-2.5.0-pure.apk.sha256   # 或 -net 版
```

```powershell
Get-FileHash .\2-Pyramid-Android-2.5.0-net.apk -Algorithm SHA256
```

两个 APK 的 SHA-256 由 CI 构建后分别计算，随 Release 附带同名 `.apk.sha256` 并写在 Release 正文
（news 不写死哈希）。<!-- SHA256: CI-computed; see release body and .apk.sha256 assets -->

> **签名说明**：官方打包使用仓库内公开的 **debug keystore**（`tools/ci/debug.keystore`，alias/password
> 为 Android 标准 debug 值），便于覆盖安装与自建包互操作；它不是发行级密钥，**任何人都能重签**。
> 请只从本仓库 Releases 下载并用 `.sha256` 校验；需要更强保证请从源码自行构建。

## 六、已知限制

- **未在真机验证**：OOBE 交互、系统返回、SAF 目录选择 / 持久授权 / 撤销、固定输出目录写入与失败路径
  仍需真机实测；不同厂商文件管理器对目录选择器的呈现可能不同。
- **旧文件系统路径不再支持**：历史遗留的旧路径 / 跟随源文件用户需在 OOBE 重选固定目录；法律确认仅本机
  （不联网、不验签；卸载 / 清数据后重新引导；实质修订后重新确认）。
- OOBE 回放不重置设置 / 历史 / 接受记录；输出目录变更只影响之后的转换；引擎边界不变（只输出 zip、无
  folder / CLI、无分析页；Bedrock 实验性；CIT 默认关闭；仅 arm64-v8a）。

---

## English summary

**2.5.0** adds a **5-step first-run onboarding (OOBE)**, **bundled legal documents**, and makes the **fixed
output directory** the only output mode. On first install, upgrade, or substantive legal revisions the app
walks through Welcome → Usage notice & legal confirmation → Fixed output directory → Preferences → Done. Six
legal texts ship in the APK (Chinese / English, rendered in-app with a self-developed Markdown renderer — no
WebView, no third-party library); you must tick that you have read the EULA, privacy policy and disclaimer — a
confirmation stored only on-device and adding no conditions beyond MIT. Output goes **only** to the single SAF
directory you pick (persisted grant); follow-source is removed, the app never writes into, modifies or deletes
the source pack, and a missing/revoked directory blocks conversion instead of falling back elsewhere. Existing
users see OOBE once (settings/history kept; a usable fixed SAF directory is pre-filled, follow-source/old raw
paths must be re-picked). No engine behaviour change (desktop 2.206.0; 28 targets / 8 toggles / 7 `2pyr-gen`
switches; 285 tests), no package / repository / signing / updater changes, so 2.3.x / 2.4.x install in place and
a 2.4.0 net build can discover 2.5.0. No new runtime dependencies, permissions or network behaviour. Known
limits: not device-validated (OOBE, SAF picking/revocation, fixed-directory writes), legal acceptance is
on-device only, old raw paths unsupported.

**Install** — sideload from GitHub Releases (Android 12+, arm64-v8a); verify the published `.apk.sha256`; APKs use
the project's public debug keystore, not a distribution key.

---

完整变更记录见 [CHANGELOG.md](../CHANGELOG.md) · 法律文本见 [legal/EULA.md](../legal/EULA.md) 与 [legal/PRIVACY.md](../legal/PRIVACY.md)
