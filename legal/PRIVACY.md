# 隐私说明 / Privacy Policy

**生效日期：** 2026-12-20
**适用产品：** 2-Pyramid for Android（Android 应用，含官方构建的 APK）

2-Pyramid for Android 的设计原则是：**完全本地处理、无账号、无遥测**。从 v2.3.0 起提供两种构建：
**pure（纯净版）无网络权限、完全不联网**；**net（网络版）仅在用户手动检查更新时联网**。从 v2.5.0 起，
首次启动（以及法律文本实质修订后）会显示 5 步引导：你须确认已阅读法律文件，并选择一个**固定输出目录**；
引导与法律确认记录**只保存在本机**，不上传、不联网。下文分别说明。

---

## 一句话结论

转换资源包时，你的文件**不会离开设备**。**pure 构建不声明 `INTERNET` 权限**，Android 系统层面就不允许
它联网；**net 构建**只在**你手动点击「检查更新」**时访问 GitHub（检查新版本 → HTTPS 下载 APK →
本地 SHA-256 校验），不上传任何用户数据、没有遥测、没有崩溃自动上报，也不在后台检查更新。
首次启动引导与法律确认记录只保存在本机，不联网、不上传；转换产物只写入你选定的**固定输出目录**。
转换产物默认带有一份**不含个人信息**的转换参数记录（`2pyr-gen.json`，见第 2.1 节），可在转换选项里关闭。

---

## 1. 我们不收集的内容

- 不上传你导入的资源包、贴图、着色器或转换选项；
- 不采集崩溃堆栈自动上报、不埋点、不统计 DAU / 功能使用率；
- 不要求注册账号，不存储密码、邮箱、手机号；
- 不读取与功能无关的通讯录、短信、通话记录、位置、相机、麦克风或其它应用数据；
- 不使用广告 SDK、不集成任何第三方统计/追踪 SDK。

## 2. 权限与它们的唯一用途

应用只声明以下权限（见 `AndroidManifest.xml`；`INTERNET` 与 `REQUEST_INSTALL_PACKAGES` **仅 net 构建**
声明）：

| 权限 | 构建 | 用途 | 行为说明 |
|---|---|---|---|
| `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_DATA_SYNC` | pure / net | 转换在后台队列中继续执行（前台服务，类型为 `dataSync`） | 转换期间通知栏显示进度；离开界面不会中断转换 |
| `POST_NOTIFICATIONS`（Android 13+） | pure / net | 显示上述前台服务通知与队列进度 | 拒绝授权时转换仍可进行，只是看不到通知 |
| `INTERNET` | **仅 net** | 仅用于「设置 → 关于 → 检查更新」的版本查询与 APK 下载 | 只在用户手动触发时联网；pure 构建没有该权限，系统层面禁止联网 |
| `REQUEST_INSTALL_PACKAGES` | **仅 net** | 把已校验的更新 APK 交给 Android 系统安装器 | 是否允许安装由系统「安装未知应用」设置决定，用户在系统安装器中确认 |

两种构建都**不申请** `READ/WRITE_EXTERNAL_STORAGE`、`MANAGE_EXTERNAL_STORAGE` 等宽泛存储权限。

文件访问一律通过系统 **Storage Access Framework（SAF）**：你主动选择一个输入包文件与**一个固定输出
目录**，系统文件选择器把这两处授权给应用（目录的持久化授权只覆盖你选中的位置）。应用**只**读取你选择
的那一个输入包、**只**写入你选择的那个固定输出目录；没有选择器授权时无法访问其它文件。

- **固定输出目录（2.5.0 起）**：应用不再提供「跟随源文件」输出模式，**不会**写回源包所在目录，也
  **不会**修改或删除源包。产物只进入你在引导或「设置 → 转换（CONVERT）→ 固定输出目录」中选定的目录；未设置、授权被撤销、
  或目录被删除/改名时，应用会阻止转换并提示重新选择，**不会**静默写入其它位置。
- **SAF 授权与撤销**：目录访问授权由系统文件选择器授予并持久化；你可以在系统设置中撤销授权，或在应用
  设置里重新选择目录。撤销/失效后应用无法写入该目录，会明确提示重新选择。

## 2.2 本机存储（全部在应用私有目录内）

| 内容 | 实际位置 | 说明 |
|---|---|---|
| 设置（转换开关、固定输出目录（SAF 树 URI 与持久授权）、命名预设、主题、强调色、界面动画模式（开启 / 跟随系统 / 关闭）与动画速率（慢 / 标准 / 快）、上次目标版本、开发者模式） | 应用私有 `SharedPreferences` | 仅本机；卸载即删除 |
| 首次引导与法律确认记录（`onboarding_completed` / `legal_accepted_version` / `legal_accepted_at`） | 应用私有 `SharedPreferences` | 仅本机；用于决定是否显示引导与法律修订后重新确认；不上传、不联网；卸载即删除 |
| 转换历史 | 应用私有 `SharedPreferences` | 仅本机；可在历史页清空 |
| 运行日志 | 应用私有 `filesDir/logs/2_pyramid_<日期>.log` | 日期滚动；release 默认只写 Warn/Error，打开开发者模式后写 Info；可在设置里查看最近日志 |
| UImage 参照素材 | 应用私有 `filesDir/UImage` | 随 APK 分发的素材，首次启动解压得到（见第 4 节） |
| 临时文件 | 应用私有 `cacheDir`（含 SAF 输入包的副本 `cacheDir/zips`） | 转换用临时目录；系统清理缓存或卸载时删除 |
| 更新下载的 APK（仅 net） | 应用私有 `cacheDir/updates/` | 仅在你确认下载更新时写入；校验通过后交由系统安装器；取消/安装完成后可清理，卸载即删除 |
| 转换输出 | **你选定的固定输出目录**（SAF 目录） | 唯一输出位置；由你决定位置；应用不额外复制，不写回源包目录 |

- Android 的系统备份：应用声明 `android:allowBackup="false"`，**不参与**云备份/设备迁移，
  数据不会被同步到 Google 账号或其他设备。
- 卸载应用会删除上述**全部应用私有数据**（设置 / 历史 / 日志 / 素材 / 缓存）；你通过 SAF 输出到
  自有目录的转换产物**不受影响**，需要你自行管理。
- **包名变更（2.3.0）**：新应用的私有数据目录与旧包名 `com.twopyramid.twofa` 完全独立；旧版的设置 /
  历史 / 日志不会被 2.3.0 读取或迁移（两者可共存，卸载其中一个不影响另一个）。
- **法律全文随 APK 打包**：6 份法律文件（中 / 英）内置在 APK 的 `assets/legal/`，离线读取，不联网、
  不采集；任何更新只随新版本 APK 分发。
- **固定输出目录与授权**：目录的 SAF 树 URI 与持久授权保存在本机设置里；撤销授权只影响写入该目录，
  不影响应用私有数据；应用不会把目录内容上传或复制到其它位置。
- **界面动画（2.6.0 起）**：设置中的「界面动画」（开启 / 跟随系统 / 关闭）与「动画速率」（慢 / 标准 /
  快）仅保存在本机 `SharedPreferences`，不联网、不上传；**不新增权限、不新增采集**。默认「跟随系统」，
  开启 / 关闭只影响本机装饰性动效（加载、进度、按压等状态反馈仍保留）。

日志可能包含**资源包文件名与输出路径**，便于排障。日志只保存在应用私有目录，不会自动发送给任何人；
如果你把日志内容复制粘贴到公开 Issue，其中的路径/文件名同样会公开——请自行检查后再分享。

## 2.1 转换产物中的元数据文件（2pyr-gen）

**Java 版**资源包转换成功后，产物**包根目录**会写入 `2pyr-gen.json`（**默认开启**，可在转换选项里关闭；
关闭后不生成该文件）。它只属于**本地产物**：不会上传，也不会发送给任何人；只有你把转换后的包分享出去时，
它才随包一起被分发。

记录内容**仅限转换参数**：

- 生成器名称、版本号与构建号（BUILD）
- 生成时间（UTC，RFC 3339 秒级）
- 源与目标的 `pack_format`、目标版本标签（能可靠取得时）
- 本次转换的七个开关（图层修复、着色器适配、彻底删除 shaders、内容生成、物品定义升级、OptiFine CIT 转换、彻底删除 CIT）

**不包含**文件路径、用户名、设备名、硬件 ID、UUID、IP 地址或网络信息。文件另含一行**中性说明**
（告知接收方该文件由 2-Pyramid 生成、Minecraft 不读取、可在转换页关闭），不属于个人信息。用途是让
转换产物可追溯、便于排障；Minecraft 客户端**不读取**该文件，它不参与资源包加载。

如果分享产物时不想带上这些转换参数，请在转换选项里关闭「写入转换参数」，或转换后手动删除该文件
（删除不影响资源包使用）。

## 3. 网络访问

### 3.1 pure 构建：完全没有网络访问

- **不声明 `INTERNET` 权限**，应用无法建立任何网络连接；
- **不含任何更新组件**：升级 = 你从 GitHub Releases 手动下载 APK 并覆盖安装；
- 没有远程配置、没有在线素材下载、没有第三方 API 调用。

### 3.2 net 构建：仅「手动检查更新」时联网

net 构建声明 `INTERNET` 权限，但应用只在**你主动点击「设置 → 关于 → 检查更新」**时发起网络请求；
不自动检查、不后台检查、不静默下载、不自动安装。具体行为：

- **版本检查**：`GET https://api.github.com/repos/2-Pyramid-Studio/2-Pyramid-For-Android/releases/latest`
  （GitHub Releases 公共 API，仅读取公开的 Release 元数据，如版本号与资产列表）；
- **APK 下载**：从 GitHub 的 Release 资产地址（`github.com` / `objects.githubusercontent.com`）通过
  **HTTPS** 下载更新包到应用私有缓存目录；下载后读取 Release 提供的 `.sha256` 并在**本地重新计算
  比对**，校验不通过立即删除；
- **不发送任何用户数据**：不上传资源包、转换结果、设置、历史、日志、设备标识或账号信息；
- **无遥测**：没有分析 / 统计 / 崩溃自动上报 SDK，也没有远程配置；
- **GitHub 可见的请求元数据**：作为 HTTPS 请求的正常组成，GitHub 会看到你的 IP 地址与 User-Agent 等
  常规连接信息，适用 GitHub 自身的隐私政策；这不包含你的资源包或应用内数据；
- 网络失败、超时或无网时只显示可读错误并可重试，不会在后台重试或循环轮询。

除此之外没有其它网络访问：转换过程全程本机完成，产物不会上传。

## 4. 随包分发的素材（UImage）

APK 内置 80 张 `UImage` 参照素材（约 0.56 MB），用于「用原版风格素材生成/叠加贴图」类转换任务
（tipped arrow、smithing overlay、snow bucket 等）。这些素材来自**维护者桌面项目 2-Pyramid** 的对应
目录，随 APK 分发、首次启动解压到本机私有目录：

- 它们是**参考素材**，不是你的数据，也不会被上传；
- 相关内容（Minecraft 材质）的权利归其权利人所有，本项目不主张著作权，仅作转换参照；
- 若权利人认为分发方式不妥，可通过 Issues 联系维护者，我们会评估移除。

素材清单与来源见仓库 [`brand/`](../brand/) 与 [`legal/THIRD-PARTY-NOTICES.md`](./THIRD-PARTY-NOTICES.md)。

## 5. 第三方处理者

- **pure 构建**：无（没有任何联网能力）。
- **net 构建**：仅在你手动检查/下载更新时向 **GitHub** 发起 HTTPS 请求（Release 元数据与 APK 下载），
  GitHub 按其自身隐私政策处理这些请求的常规元数据；应用**不向 GitHub 发送**你的资源包、转换数据或
  应用内个人信息。除 GitHub 外没有其它第三方处理者。
- 无论哪种构建，GitHub 作为托管与分发平台，其自身处理 Issues / PR / Release 下载的元数据，适用
  GitHub 自己的隐私政策——那部分是**平台行为**，与应用无关。

## 6. 未成年人

本应用不面向 13 岁以下儿童设计，也不会在知情情况下收集儿童个人信息（事实上不收集任何个人信息）。

## 7. 你的权利

- 可随时在应用内清除转换历史 / 重置设置；也可在系统设置中清除缓存；
- 可卸载应用以删除全部应用私有数据；
- 可在设置中更换**固定输出目录**，或在系统设置中撤销目录授权；
- 你通过 SAF 输出的转换产物在你自己的目录里，由你完全掌控；
- 对隐私有疑问，请在仓库 Issues 提问。

## 8. 变更

政策更新会修改文首日期并在仓库说明。重大变更将通过 Release Notes 与 `CHANGELOG.md` 提示。

---

**English summary:** 2-Pyramid for Android processes resource packs entirely on your device. Two builds are
available: **pure** declares **no `INTERNET` permission** and never goes online; **net** only contacts GitHub
when *you* manually tap "check for updates" (Releases API + HTTPS APK download, verified against the Release
`.sha256`; no background checks, no telemetry, no upload of your packs, settings, history or logs — GitHub
sees the usual request metadata such as IP and User-Agent). Since 2.5.0 a 5-step first-run onboarding asks you
to confirm the legal documents and to pick one **fixed output directory**; the onboarding and legal-acceptance
records (`onboarding_completed`, `legal_accepted_version`, `legal_accepted_at`) are stored **only on the
device** — no network, no upload. Files are accessed only through the system Storage Access Framework: you pick
one input pack and one fixed output directory; output is written **only** there, never into the source pack
directory, and the app never modifies or deletes your source pack. Legal texts (6 documents, Chinese/English)
ship inside the APK under `assets/legal/` and are read offline. Settings, history, logs and downloaded update
packages live in app-private storage; `allowBackup="false"` keeps them out of cloud backup, and uninstalling
removes them. Java-target outputs gain a `2pyr-gen.json` parameter record (no personal data, ignored by
Minecraft, can be disabled). The app ships 80 `UImage` reference assets from the maintainer's desktop project —
they are neither collected nor uploaded, and no ownership is claimed over the underlying Minecraft-derived
content.

**联系方式：** GitHub Issues — https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/issues
