<!-- markdownlint-disable MD033 MD036 -->

<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="./brand/logo-256-white.png">
    <img src="./brand/logo-256.png" width="160" alt="2-Pyramid logo">
  </picture>
</p>

<h1 align="center">2-Pyramid for Android</h1>

<p align="center">
  <strong>Minecraft 资源包多版本转换器 · Modern Universal Multi-Version Resource Pack Converter, on Android</strong>
</p>

<p align="center">
  <img alt="Version" src="https://img.shields.io/badge/version-2.9.0-14171A?style=flat-square">
  <img alt="Platform" src="https://img.shields.io/badge/platform-Android%2012%2B-3DDC84?style=flat-square">
  <img alt="License" src="https://img.shields.io/badge/license-MIT-22c55e?style=flat-square">
  <img alt="Kotlin" src="https://img.shields.io/badge/Kotlin-2.0-7F52FF?style=flat-square">
  <img alt="Compose" src="https://img.shields.io/badge/Compose-BOM%202024.10-4285F4?style=flat-square">
  <img alt="Rust" src="https://img.shields.io/badge/Rust-stable-orange?style=flat-square">
  <img alt="UniFFI" src="https://img.shields.io/badge/UniFFI-0.32-5F5A51?style=flat-square">
</p>

---

## 中文

**2-Pyramid for Android** 是桌面版 [2-Pyramid](https://github.com/2-Pyramid-Studio/2-Pyramid) 的
Android 原生移植。**v2.1.0** 起与桌面 M3 / A-ROM 转换内核同源（约 3 万行 Rust），**v2.8.0** 已同步到
桌面 **2.207.0**，**v2.9.0** 清理全应用装饰标签（引擎与转换行为不变）；剥离 Tauri shell 后通过 UniFFI 桥到
Kotlin / Jetpack Compose；界面按
**Precision Geometry** 设计语言重做（暖纸墨令牌、无投影发丝线、统一弹窗壳、可选强调色）。
**v2.3.0** 起每次发布提供 **pure（纯净版）** 与 **net（网络版）** 两个 APK：前者完全离线，
后者带**可选、仅手动**的更新组件（见「两种构建」）。**自 v2.3.0 起包名为 `com.two.pyramid.converter`**
（旧版 `com.twopyramid.twofa` 是不同应用、不能覆盖升级）；Android 仓库已迁移到 `2-Pyramid-Studio`。
**v2.5.0** 新增 **5 步首次启动引导（OOBE）**、**App 内 6 份法律全文**（中 / 英）与**仅固定输出目录**
（移除「跟随源文件」；旧用户升级后 OOBE 一次，设置 / 历史保留）。**v2.6.0** 按桌面动效设计补齐
**全页面动效**（墨水揭示、页面交叉淡入淡出 + 进出 blur + 内容错峰、弹窗进退出、微交互），并新增设置
**「界面动画」**（开启 / 跟随系统 / 关闭，默认跟随系统）。**v2.7.0** 升级**首页 / OOBE / 法律阅读器**的
排版与视觉质感：全局 `StageBackdrop` 舞台背景、4 档编辑字阶与新层次色、Editorial 基础件、首页墨色舞台块与
实时状态条、OOBE 大编号 Hero 与卡片化步骤、法律阅读器「文档库目录 + 纸张阅读卡」与 14sp 长文排版；
引擎与转换行为不变。**v2.8.0** 同步桌面 **2.207.0** 引擎：**移除转换期着色器适配与删除**（Java 转换原样
保留包内 `shaders/` / `post_effect/`，不再改写或删除）、转换开关 **8→6**、`2pyr-gen.json` 记录 **7→5**；
2.5–2.7 的 OOBE / 法律 / 固定输出目录、动效、排版全部保留。**v2.9.0** 为纯文案 / 标签清理版本：移除或中文化
首页 / OOBE / 法律阅读器 / 设置中的英文装饰标签（`WORKBENCH / 01`、`ARCHIVE`、`PREFERENCES`、`ONBOARDING`、
`LEGAL /`、`GUIDE & LEGAL` 等），品牌标语、状态条、步骤小标与分组标题改为中文；**不改布局、动效、交互与
功能**，引擎仍与桌面 **2.207.0** 同源（28 目标 / 6 转换开关 / `2pyr-gen.json` 5 项），EULA / PRIVACY / DISCLAIMER 正文不变。文档已扁平化到 [`docs/`](./docs/README.md)
（发版说明 `docs/news-<版本>.md`、品牌说明 `docs/brand.md`、OOBE / 法律 / 固定目录记录 `docs/oobe-2.5.md`、
动效记录 `docs/motion-2.6.md`、排版记录 `docs/ui-2.7.md`、同步记录 `docs/desktop-sync-*.md`）。

> **版本 / 构建号**：`versionName = 2.9.0`，`versionCode` 来自仓库根 [`BUILD`](./BUILD)（当前 **29000**）。
> 构建只读不写 —— 发布前用 `python tools/set_version.py --set X.Y.Z --build N` 显式推进，
> 一致性由 `python tools/set_version.py --check` 校验；法律资产一致性由
> `python tools/sync-legal-assets.py --check` 校验。**没有** `version.properties` 自动 +1。

### ✨ 特性

- **28 个目标** —— 27 个 Java 版本区间（1.6 → 最新 26.4-26.4.1 / `pack_format` 104）+ Bedrock（实验性）。
  `pack.mcmeta` 目标 ≥69 只写 `min_format`/`max_format`，并保留 `overlays` / `filter` 顶层字段。
- **Java 26.4–26.4.1（`pack_format` 104）** —— 26.4 / 26.4.1 合并为一个目标（26.3 从「最新」改「稳定」）；
  `pack.mcmeta` 写 `min_format: [104,0]` / `max_format: [104,0]`，转换图新增 `97 ↔ 104`（2.8.0 起不再携带
  着色器任务），Bedrock 中间态升到 104；旧原版模型参考数据覆盖 24 个目标档位。
- **M3 / A-ROM 内核** —— 与桌面 2.207.0 同源的单一对象模型（`Pack` / `Tx` / `Layer`）与原生任务集；
  Java 目标产物直接序列化成 zip（最高 DEFLATE 压缩级别），解压并行、图片与条目表缓存。
  算法零重写，后续同步 = 目录级 diff。
- **老包升级质量** —— 1.9–1.12（`pack_format` 2/3）旧包升级到 1.13+ 时，未修改的原版 `models/` /
  `blockstates/` 按「规范化 JSON 的 SHA-256」识别并在产物中停用，让目标版本加载自己的资源
  （修紫黑方块 / 几何错乱）；作者改过的文件与目标没有替代的路径保留并记录。
- **转换期纹理自检** —— JPEG 伪装成 `.png` 的贴图自动重编码为真 PNG；1.6–1.8 旧包的 alpha 1–2
  假透明背景自动清理（阈值保守，不误删手绘半透明边缘）。
- **转换选项（6 个开关）** —— 图层修复（默认关，开启才改写 PNG 像素）、内容生成（可选，默认开；关闭只跳过
  近似贴图生成）、1.21.4+ 物品定义升级、OptiFine CIT 转换 / 彻底删除 CIT（破坏性，二次确认）、写入转换参数
  文件（`2pyr-gen.json`）；外加输出命名模板预设（`[Ver][Name]` / `[Ver][Time]` / `[Name]` / 自定义），默认值
  严格对齐桌面 2.207.0。**Java 着色器不做版本适配**：转换器原样保留包内 `shaders/` / `post_effect/`，
  不再改写或删除（原「着色器适配」「彻底删除 shaders」开关已移除）。
- **1.21.4+ 物品定义与 OptiFine CIT** —— 旧包 `overrides` + `CustomModelData` 迁成
  `assets/<ns>/items/<name>.json`；CIT 规则转成物品定义分支（CMD、附魔名 + 等级、双手上下文、弓 / 弩的
  多状态贴图、`damage=` 绝对值 / 区间条件），翻不了的条件如实跳过并记录；物品定义与 CIT 迁移由
  源 / 目标版本 + 开关**静态补入**（不再只依赖 `42→46` / `46→55` 版本边）。**CIT 转换默认关闭**
  （用户实机报告过黑紫问题，待实机验证）。
- **生成器保护作者贴图** —— 近似内容生成器（Architect 的 `generate_*`）逐目标文件检查：作者已有目标贴图
  及其 `.mcmeta` 一律跳过并计入 `skipped`，缺失目标继续生成；`generate_boat` 还保护已有船变体与
  `spruce_boat.png`。
- **风弹贴图不再生成** —— `item/wind_charge.png` 与 `entity/projectiles/wind_charge.png` 不再自动生成，
  反向任务也不再删除；`wind_charged` 状态图标照旧生成。
- **真进度与结果** —— 引擎级进度回调（解压 0–12% / 任务 12–90% / 打包 90–100%）；
  结果页展示源→目标、输出路径、耗时、`skipped` 数量与可展开的 `notes`（notes 不等同于「跳过」）。
- **UImage 素材已内置** —— 桌面项目同款 80 张参照素材（0.56 MB）随 APK 打包，首次启动解压到
  `filesDir/UImage`；依赖原版素材的生成任务（tipped arrow / smithing overlay / snow bucket / overlay icons 等）可用。
- **原生 Android** —— Kotlin 2.0 + Jetpack Compose Material 3；前台服务队列（`dataSync`，Android 14+
  强制类型）；浅色 / 深色 / 跟随系统三档主题 + 自选强调色（深色下 OKLab 42% 白混合提亮，保色相）。
- **全页面动效（2.6.0）** —— 按桌面动效设计：主题 / 强调色 / OOBE ↔ 主界面**墨水揭示**（4 墨点、上 / 下
  交替、1080–1300ms）；页面**交叉淡入淡出**（进 240 / 出 260ms）+ 进出 blur（4px→0 / 0→10px）+ **方向错峰**
  （460ms / 延迟 40 + 42×i / 22px）；弹窗 / 面板进退出（主 340/160，快捷 260/120，scale + translate）；
  按压 0.98 / 0.92、分段 150ms；OOBE 步骤墨点 + 进度线 + 内容错峰；法律阅读器右滑 280ms、文档切换
  200ms + 6dp。详见 [`docs/motion-2.6.md`](./docs/motion-2.6.md)。
- **界面动画三档（2.6.0）** —— 设置 → 外观 →「**界面动画**」（**开启 / 跟随系统 / 关闭**，默认**跟随系统**，
  key `motion_mode`），与既有「动画速率」（慢 / 标准 / 快）并存；与系统「移除动画」/ animator scale 合成：
  装饰性动效移除或瞬时，加载 / 进度 / 按压等状态反馈保留；回到前台重读系统偏好。
- **视觉排版升级（2.7.0，Editorial Paper / Stage）** —— 全局 `StageBackdrop`（暖纸 + 7 级阶梯台地 +
  细斜线 + 暗角）；新字阶 `display` 32/600、`numeral` 34/600 tnum、`subheading` 16/600、`reading` 14/27
  （既有 8 档正文体系不动）；新层次色 `accentWash` / `accentWashStrong` / `accentLine` / `deco`；Editorial
  9 件（`Kicker` / `RulerLine` / `StairMark` / `CrosshairMark` / `IconTile` / `LabelTile` / `MetaChip` /
  `MetricTile` / `InkStage`）；卡片 12dp 圆角、页边距 20dp；强调色只做锚点 / 选中 / 墨色舞台块，仍无投影、
  无蓝色、字重 ≤600。详见 [`docs/ui-2.7.md`](./docs/ui-2.7.md)。
- **首页 / OOBE / 法律阅读器重排（2.7.0）** —— 首页：墨色舞台块（`01` 索引、「开始转换」32sp、
  28 目标 / 6 开关 / 0 上传·遥测、胶囊 CTA）+ 实时状态条（固定输出目录 / 队列 / 引擎）+ 历史 / 设置入口卡
  + 标尺页脚；OOBE：紧凑顶栏 + 大编号 Hero（`01`–`05`）+ 2×2 能力卡 + 文档卡 / 确认卡 + 输出目录卡 +
  规则行 + 命名 2 列卡 + 完成步墨色横幅；法律阅读器：新增 **2 列文档库目录**（编号 / 中英标题 / 摘要 /
  元信息）+ **纸张阅读卡** + 文档 meta 带 + **14sp/27sp** 长文 + 表格 / 引用 / 代码块升级 + 目录 ↔ 阅读
  返回层级 + 「下一份」。
  （**2.9.0 装饰标签清理**：首页移除 `WORKBENCH / 01`、`ARCHIVE`、`PREFERENCES` 英文眉题与英文品牌标语，
  品牌标语改为「现代化通用多版本资源包转换器」，状态条标签改为「输出 / 队列 / 引擎」；OOBE 去掉 `ONBOARDING`、
  `FLOW`、`READY` 等装饰，步骤小标 / 目录 / 摘要改为中文；法律阅读器去掉 `LEGAL LIBRARY`、`LEGAL /`、
  `NEXT /` 英文前缀；设置分组标题改为「外观 / 转换 / 数据 / 引导与法律 / 开发者 / 关于」。保留编号、舞台块、
  三指标、状态条数值、卡片、布局尺寸、动效 / 交互与全部功能。）
- **完全本地** —— 资源包全程在设备本地处理；**pure 构建未声明 `INTERNET` 权限**、完全离线；
  net 构建只在你手动检查更新时访问 GitHub（见「两种构建」），转换过程不联网、无账号、无遥测。
- **首次启动引导（OOBE，2.5.0）** —— 5 步：欢迎 → 使用须知与法律确认 → 固定输出目录 → 偏好设置 →
  完成；法律确认必须显式勾选（只是确认已阅读，**不构成 MIT 之外的条件**），接受记录仅存本机；老用户
  升级与法律实质修订后也会出现；可在「设置 → 引导与法律 → 重新查看使用引导」回放
  （不重置设置 / 历史 / 接受记录）。
- **App 内法律全文（2.5.0）** —— 6 份法律文件（中 / 英）随 APK 打包、离线可读；**OOBE 第 2 步可打开
  《最终用户须知》《隐私说明》《免责声明》三份全文**，「设置 → 引导与法律 → 法律信息」
  可读全部 6 份；自研轻量 Markdown 渲染（零新增依赖，无 WebView / 无第三方 Markdown 库）。改 `legal/`
  后运行 `python tools/sync-legal-assets.py` 重新生成 `assets/legal/{zh,en}/`，不要手改资产。
- **仅固定输出目录（2.5.0，行为变更）** —— 唯一输出模式：所有产物**只**写入你在 OOBE /「设置 → 转换
  → 固定输出目录」中选定的**一个固定 SAF 目录**（持久授权）；**不再提供「跟随源文件」**，
  不写回源包目录、不修改 / 删除源包；未设置或授权失效时阻止转换并提示重选；同名文件由系统接口追加
  `(1)` / `(2)`，不覆盖已有文件。
- **可选更新（仅 net）** —— 设置 → 关于 →「检查更新」：手动检查 GitHub Releases（只含 Stable / Safe
  正式版）、HTTPS 下载、本地重算 SHA-256 校验、系统安装器由你确认；不自动安装、不后台检查、无遥测。
- **轻量 APK** —— R8 + 资源裁剪后约 **11 MB**（`arm64-v8a` only；`.so` 内编入转换引擎与约 1 MB
  旧版模型参考数据，相对 2.1.0 体积小幅增加；pure / net 体积差异很小；2.5.0 随包新增 6 份法律全文
  约 0.13 MB，2.6.0 动效、2.7.0 排版均为 UI 变更、无实质体积变化；2.8.0 移除着色器适配代码（体积影响
  很小）；2.9.0 仅文案 / 标签清理，无实质体积变化（最终以 Release 资产为准）。
- **JNA 桥接** —— UniFFI 0.32 生成的 Kotlin binding 通过 JNA 调 `.so` 中的 Rust 函数。

### 🧭 两种构建：pure / net

从 **v2.3.0** 起，同一版本发布两个 APK。两者转换能力、界面与设置完全一致，
`applicationId` / `versionCode` / 签名也相同，**可以互相覆盖安装**：

| | **pure（纯净版）** | **net（网络版）** |
|---|---|---|
| `INTERNET` 权限 | **无**（系统层面禁止联网） | 有（仅更新检查 / 下载使用） |
| 更新组件 | **无**（编译期不包含 updater 代码） | 设置 → 关于 →「检查更新」（仅手动） |
| `REQUEST_INSTALL_PACKAGES` | 无 | 有（更新时由系统安装器确认） |
| 体积 | 略小 | 略大（仅多更新组件，差异很小） |

- **下载哪个**：不想让应用有任何联网能力 → `2-Pyramid-Android-<版本>-pure.apk`；接受「设置里手动
  检查更新」→ `2-Pyramid-Android-<版本>-net.apk`。每个 APK 都附带同名 `.apk.sha256`。
- **切换 / 覆盖安装**：2.3.0 起 pure / net 之间、以及 2.3.x–2.8.x → 2.9.0 都可直接互相覆盖安装
  （同包名、同签名），设置 / 历史 / 固定输出目录保留（**2.9.0 无破坏性变更**；仅装饰标签清理，不改布局、
  动效、交互与功能；Java 着色器自 2.8.0 起原样保留，带 `shaders/` 的包默认产物仍与 2.7.0 不同，属既有
  引擎同步的预期行为）。**2.8.x 升级到 2.9.0 不重新弹 OOBE**（`LEGAL_REVISION` 仍为 `2026-12-20`；本版
  不改 EULA / PRIVACY / DISCLAIMER 正文，仅更新贡献指南版本线与安全策略支持版本，无新增采集 / 权限 / 义务；需要时可在
  「设置 → 引导与法律 → 重新查看使用引导」回放）；**2.4.x 及更早**仍未完成过 OOBE，
  升级到 2.5.0+（含 2.9.0）会按 2.5.0 规则显示一次（旧的可用固定 SAF 目录会预填，旧的「跟随源文件」/
  旧文件系统路径需重选）。
  **2.2.0 及更早的旧版包名为 `com.twopyramid.twofa`，与 2.3.0 起的 `com.two.pyramid.converter` 是
  两个不同应用：旧版不能覆盖升级到 2.3.0+**（可以共存）；要干净切换请先卸载旧版再安装新版，
  旧版的设置 / 转换历史**不会迁移**。
- **net 的更新行为**：只在设置 → 关于点「检查更新」时联网（不自动、不后台、不静默下载）；查询
  GitHub Releases 的 `latest`（只指向非 prerelease 的正式版，即 Stable / Safe 渠道），确认后经
  **HTTPS** 下载并**本地重算 SHA-256 校验**（不匹配立即删除），再交给 Android 系统安装器由你确认
  安装；**不自动安装**，也没有「跳过校验」入口。更新器逻辑与资产命名本版不变，**2.8.0 的 net 更新器
  即可发现并升级到 2.9.0**。
- **pure 的更新行为**：与 2.3.0 相同 —— 无联网能力，升级 = 从 Releases 手动下载新 APK 覆盖安装
  （2.4.x–2.8.x → 2.9.0 同包名可直接覆盖）。

### ⚠️ 已知限制（请先读）

2-Pyramid 是**结构转换器**，不是原版素材库。以下几点是设计取舍，不是待修 bug：

- **未在真机验证**：构建与差分验证在 PC 完成；UImage 首次启动解压、TMPDIR、JNA 跨线程进度回调、
  SAF 输入/输出、256x/512x 大包内存与耗时仍需要真机确认。
- **OOBE / SAF / 固定输出目录未真机验证（2.5.0）**：5 步引导交互、系统返回、SAF 目录选择与持久授权 /
  撤销、固定输出目录写入与失败路径仍需真机实测；不同厂商文件管理器对目录选择器的呈现可能不同。
- **动效未在真机验证（2.6.0）**：动效实际观感、blur 性能、墨点时序、fade 与点击时序需真机确认；不同设备 /
  厂商系统对 animator scale 与「移除动画」的表现可能不同；建议在「界面动画」三档与系统「移除动画」下各
  走一遍首页 → 转换 → 历史 → 设置 → OOBE → 法律阅读器。平台差异：系统 Splash 无 logo FLIP、首页无
  SplitText / 模块切换、触屏无 hover；墨点为旧帧快照 + 逆遮罩（硬边圆，无桌面径向渐变过渡带）；弹窗退场
  需调用方配合（未改造的自定义弹窗除外）。
- **排版 / 视觉未在真机验证（2.7.0）**：新排版观感、系统大字号、小屏（640dp 宽 / 矮屏）弹性布局、长路径
  截断、深色对比、表格横向滚动与长文滚动性能需真机走查首页 → OOBE → 法律目录 → 阅读 → 深色 / 大字号。
  首页：窗口高度 ≥600dp 时舞台块占剩余高度，<600dp 时整页滚动、舞台块固定 300dp；舞台块 <270dp 隐藏指标行。
  OOBE：内容较长（2×2 卡 / 文档卡 / 规则行 / 命名卡），滚动 + 固定底栏。法律目录 2 列卡在窄屏 / 大字号下
  可能换行；目录 / 阅读返回层级（目录 → 阅读 → 返回文档库 / OOBE 入口直接关闭）需真机确认。桌面多栏 /
  侧栏不照搬（手机用单列 + 目录/阅读双模式）。
- **装饰标签清理未在真机复测（2.9.0）**：仅移除 / 中文化首页、OOBE、法律阅读器与设置的英文装饰标签，不改
  布局尺寸、动效、交互与功能；中文标签在小屏 / 系统大字号 / 深色下的换行与对比仍建议真机走查首页 → OOBE →
  法律目录 / 阅读 → 设置。
- **更新流程未真机验证（仅 net）**：更新检查 API、HTTPS 下载、SHA-256 校验、系统安装器确认与
  「安装未知应用」授权引导仍需真机实测；弱网 / 断网交互同理。
- **更新只在 Stable / Safe 渠道推送**：GitHub `latest` 不含 prerelease，`Beta-*` / `UnStable-*`
  需要手动下载；不支持增量 / 断点续传（每次下载完整 APK）。
- **2.3.0 起包名变更**：`com.two.pyramid.converter` 与旧版 `com.twopyramid.twofa` 是**两个不同应用**，
  旧版无法覆盖升级（可共存）；2.3.0 的 net 更新器只检查新仓库
  `2-Pyramid-Studio/2-Pyramid-For-Android`。**2.3.x–2.8.x → 2.9.0 同包名可直接覆盖升级**（2.8.x 升级不
  重新弹 OOBE；2.4.x 及更早仍会按 2.5.0 规则显示一次）。
- **2.5.0 起仅固定输出目录（行为变更）**：不再有「跟随源文件」；旧 `FOLLOW`、空值、旧文件系统路径与
  失效授权在升级后需在 OOBE 重选目录（旧的可用 `FIXED` SAF 目录会预填）；旧用户升级后会看到一次 OOBE，
  设置 / 历史保留，之后不再重复。
- **法律确认仅本机（2.5.0）**：OOBE 勾选记录与法律版本只存本机 `SharedPreferences`，不联网、不验签；
  卸载 / 清数据后重新引导；法律实质修订后重新确认。
- **Java 着色器不做版本适配（2.8.0，桌面 2.207.0）**：转换器不再改写或删除包内 `shaders/` /
  `post_effect/`（原样保留；Bedrock 转换仍剥离 Java-only 目录）；目标版本兼容性由着色器自身决定。原
  「着色器适配」「彻底删除 shaders」开关已移除，旧设置键（`adapt_shaders` / `delete_shaders`）被忽略；
  **默认产物相对 2.7.0 会变化**（带着色器的包不再被适配或删除，属预期，不是回归）。
- **默认产物相对 2.3.0 会变化**：26.4 目标、生成器保护作者贴图、内容生成开关与 CIT 增强默认行为
  （属预期，不是回归）；风弹贴图不再生成是有意变更。
- **目标版本新增内容为「近似生成」**：升级时若目标版本引入了原包不存在的新方块 / 新物品，程序会从最接近
  的现有贴图按手工标定的色相/饱和度/明度参数派生近似贴图。**这些不是原版资源，与原版视觉存在差异**。
  `26.4` 新增的霜冻系内容暂无近似贴图任务（缺的由目标版本原版资源补齐）；可在转换选项关闭「内容生成（可选）」。
- **默认产物相对 2.1.0 会变化**：纹理自检与旧原版模型停用默认开启（这是桌面 2.204.0 的预期行为，不是
  回归）；ZIP 容器压缩字节也不同（条目内容逐条一致）。「图层修复」默认关闭，开启才改写 PNG 像素。
- **旧原版模型停用有边界**：只覆盖来源 `pack_format` 2/3 → 目标 ≥4（1.9–1.12 → 1.13+），且依据源包
  **自称**的 `pack_format` 触发（填错时该任务 no-op）；参考数据覆盖当前 24 个 Java 目标档位
  （28 个官方客户端 jar），将来新增目标格式需重新生成（生成器在桌面主仓库，Android 只消费生成物）。
- **Android 只输出 zip**：产物经 SAF 交付为单个 zip，**且只写入你选定的固定输出目录**（不写回源包
  目录）；桌面 2.207.0 的文件夹输出、独立 CLI、C ABI 与独立 core crate 是桌面专属能力，未移植（SAF
  目录物化语义与桌面「不覆盖已有目录」契约不一致，避免误删风险）。包分析器对 `min_format` /
  `max_format` 的支持只在**引擎层**，Android 没有分析页。
- **Bedrock 双向转换为实验性**：j2b / b2j 未完成且已知存在问题，仅用于测试；选中该目标会弹出警示。
- **OptiFine CIT 转换默认关闭**：用户报告 1.20.1 → 1.21.9–1.21.10 转换后弓 / 钻石剑紫黑；离线 codec
  复核已修正确定的格式错误，但未实机渲染验证、原因尚未复现，故默认不生成。开启前请在游戏内验证；
  关闭时 CIT 源文件原样保留，OptiFine 客户端仍会读取。
- **Java 目标产物根会多出 `2pyr-gen.json`**：转换参数记录（可追溯 / 排障），记录**五个**转换开关
  （图层修复、物品定义升级、OptiFine CIT 转换、彻底删除 CIT、内容生成；`write_gen_metadata` 本身不记录），
  Minecraft 不读取，可在转换选项关闭；Bedrock 目标不写。里面不含任何个人信息。
- **发行版默认只写 Warn / Error 日志**：Release 构建下 Info 级日志（含进度明细）不写文件；需要完整日志
  时，在设置 → 开发者模式打开后再复现。
- **底层差异**：Android 版 `zip` 未开 `time` feature → 产物容器时间戳为 1980（内容一致；差分按条目内容
  哈希比对，不比整 zip 字节）；ZIP 压缩级别 9 使容器压缩字节与旧版不同。桌面专属能力（桌面更新器 /
  安装器 / Overlay / Foray / 文件浏览器 / 日志脱敏 / 独立 core crate / CLI / C ABI / 文件夹输出）未移植；
  Android 的 net 构建另有独立的**可选**更新组件（见「两种构建」）。

### 🚀 快速开始

#### 用户（直接安装）

1. 前往本仓库 [Releases](https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/releases)，按需选择
   构建：`2-Pyramid-Android-<版本>-pure.apk`（完全离线）或 `2-Pyramid-Android-<版本>-net.apk`
   （可手动检查更新）；下载该 APK 与同名 `.apk.sha256`；
2. 校验完整性（可选但推荐；文件名替换为你下载的那一个）：

   ```bash
   sha256sum -c 2-Pyramid-Android-2.9.0-net.apk.sha256
   ```

   ```powershell
   Get-FileHash .\2-Pyramid-Android-2.9.0-net.apk -Algorithm SHA256
   ```

3. 允许「安装未知应用」后侧载安装（Android 12+ / arm64-v8a；2.3.x–2.8.x 的 pure / net 覆盖安装保留
   设置、历史与固定输出目录，**2.9.0 可直接覆盖 2.3.x–2.8.x**；**从 2.2.0 旧包名升级需先卸载旧版**，见下）；
4. 首次安装、或从 **2.4.x 及更早**升级到 2.5.0+ 时会进入 5 步引导（OOBE）：确认已阅读法律文件、选择
   **固定输出目录**、设置偏好；**2.8.x 升级到 2.9.0 不重新弹 OOBE**（需要时可在设置里回放）。完成后在
   首页选 zip 包、目标版本与转换选项，点「开始转换」（产物只写入固定输出目录）。

> **更新方式**：`pure` 无联网能力，升级 = 手动下载新 APK 覆盖安装；`net` 可在设置 → 关于 →
> 「检查更新」里手动检查并下载（HTTPS + Release `.sha256` 本地校验 + 系统安装器确认，不自动安装、
> 不后台检查；只检查新仓库 `2-Pyramid-Studio/2-Pyramid-For-Android`）。**2.8.0 的 net 更新器即可发现
> 并升级到 2.9.0**。
> **包名变更**：2.3.0 起为 `com.two.pyramid.converter`，与 2.2.0 的 `com.twopyramid.twofa` 是两个
> 不同应用 —— 旧版不能覆盖升级、两者可共存，干净切换需先卸载旧版（设置 / 历史不迁移）；2.3.x 的
> pure ↔ net 及 2.3.x–2.8.x → 2.9.0 可直接覆盖安装（2.8.x 不重弹 OOBE；2.4.x 及更早按 2.5.0 规则一次）。
> 官方 APK 使用仓库内公开的
> debug keystore（`tools/ci/debug.keystore`，Android 标准 debug 口令）签名（便于覆盖安装与自建包互操作），
> 该签名**不能证明来源**；完整性以官方 Release 页 + `.sha256` 为准，
> 需要更强保证请从源码自行构建（见下）。详见 [`legal/SECURITY.md`](./legal/SECURITY.md)。

#### 开发者（本地构建）

```bash
git clone git@github.com:2-Pyramid-Studio/2-Pyramid-For-Android.git
cd 2-Pyramid-For-Android

# 0. 工具链：Rust stable + cargo-ndk + uniffi-bindgen + JDK 17 + Android SDK（NDK 27.3.13750724）
cargo install cargo-ndk
cargo install uniffi --features=cli --locked

# 1. local.properties（模板：2fa-android/local.properties.example）
cp 2fa-android/local.properties.example 2fa-android/local.properties
# 把 sdk.dir 改成你机器上的 Android SDK 路径

# 2. 编 Rust + 生成 UniFFI binding（.so/binding 均 gitignore，改 Rust 才需要）
tools/build-rust-android.bat arm64-v8a      # Windows
bash tools/build-rust-android.sh arm64-v8a  # Linux / macOS / CI

# 3. 构建 APK（两个 flavor × 两个 build type；Gradle 会自动重跑第 2 步）
cd 2fa-android
SKIP_RUST_BUILD=true ./gradlew :app:assemblePureDebug :app:assembleNetDebug
SKIP_RUST_BUILD=true ./gradlew :app:assemblePureRelease :app:assembleNetRelease
# 产物：app/build/outputs/apk/{pure,net}/{debug,release}/
# pure = 无 INTERNET / 无 updater 代码；net = 可选更新组件（updater 只在 app/src/net 源集）

# 4. 法律资产（2.5.0 起；改 legal/ 后先重跑生成，再提交 assets/legal/；CI/PR 前校验）
cd ..
python tools/sync-legal-assets.py --check
```

> SDK/NDK 由 Gradle 配置期从 `ANDROID_HOME` / `local.properties` 解析并注入 cargo-ndk 子进程；
> NDK 版本取 `gradle.properties` 的 `android.ndkVersion`（**27.3.13750724**）。
> 本机 `ANDROID_HOME` / `ANDROID_NDK_HOME` 为空也能构建。

### 🔄 更新与发布

**更新是一个显式动作**：`pure` 构建没有联网能力，只能从 Releases 手动下载新 APK 覆盖安装；
`net` 构建可在设置 → 关于 →「检查更新」里**手动**检查 / 下载（不自动安装、不后台检查，见「两种构建」）。

| 步骤 | 命令 / 位置 |
|---|---|
| 1. 写变更记录 | `CHANGELOG.md` 的 `[Unreleased]` → `[<版本>]` 段 |
| 2. 写发版说明 | `docs/news-<版本>.md`（Release 正文直接用它） |
| 3. 版本 / BUILD | `python tools/set_version.py --set <版本> --build <N>`，再 `--check --version Stable-<版本>` |
| 3b. 法律资产 | 改 `legal/` 后 `python tools/sync-legal-assets.py` 重新生成；`--check` 校验零漂移（CI 也跑） |
| 4. 打渠道 tag | `Stable-*` / `Safe-*` / `Beta-*` / `UnStable-*`（前缀决定 Release 是 latest 还是 prerelease） |
| 5. CI | `.github/workflows/release.yml`：校验版本 → 法律资产 `--check` → `build-rust-android.sh` → `assemblePureRelease` + `assembleNetRelease` → 各自 `sha256sum` → `gh release create` |

发布资产为**两个 APK + 各自同名 `.apk.sha256`（共 4 个）**：
`2-Pyramid-Android-<版本>-pure.apk` 与 `2-Pyramid-Android-<版本>-net.apk`；Release 正文同时列出两个
APK 的实际 SHA-256。Release 标题形如 `2-Pyramid for Android Stable 2.9.0-BUILD29000`。
日常 PR / main 验证走 `build.yml`（构建 pure / net 双 debug 变体 + 无 tag 的版本自检）。
发版说明自 **2.4.0** 起位于 `docs/news-<版本>.md`（对齐桌面主仓库的文档扁平化）；2.1.0–2.3.0 的说明
已迁到 `docs/`，旧 `compose/releases/` 子目录已删除。完整文档索引见 [`docs/README.md`](./docs/README.md)。

### 🏗️ 架构

```
┌──────────────────────────────────────────────────────────────┐
│                  Android (Kotlin / Compose)                   │
│  ui/          Home / Convert(队列+选项+进度+结果) / History / Settings
│  service/     ZipQueueService (Foreground Service, dataSync)
│  queue/       QueueRepository + ProgressRepository             │
│  settings/    SettingsRepository (SharedPreferences + StateFlow)
│  native/      RustNative (UniFFI 桥 + 进度回调)                │
└──────────────────────────┬───────────────────────────────────┘
                           │ UniFFI 0.32 + JNA
                           ▼
┌──────────────────────────────────────────────────────────────┐
│                   convert-core/ (Rust crate)                  │
│  lib.rs           UniFFI facade：ConvertOptions/ConvertRequest │
│                   /ConvertReport/ConvertProgress/convert_zip  │
│  arom/            A-ROM 对象模型 + engine（BFS 调度/版本边）    │
│  natives/         原生转换任务（eraser/architect/surgeon/reverse）
│  pack/            生产编排（version_converter）、IO、analysis、diff
│  bedrock_convert/ Bedrock ↔ Java 结构互转（j2b/b2j）           │
│  native_run.rs    驱动；task_registry.rs 任务元数据              │
│  progress.rs      全局进度 sink；runtime/logger/image_utils    │
│                   /commands 为 Android 适配层                  │
└──────────────────────────────────────────────────────────────┘
```

- **Rust 核心**（`convert-core/`）—— 完全独立于 UI 框架：`grep -ri tauri convert-core/src` 为空；
  路径通过 `runtime::set_runtime(RuntimePaths { log_dir, app_data_dir, uimage_dir, temp_dir })` 注入
  （`temp_dir` 同时设置 `TMPDIR`，因为 Android 没有可写的 `/tmp`）。
- **UniFFI 桥** —— `lib.rs` 用 `#[uniffi::export]` / `#[uniffi::Record]` / callback interface 暴露 facade；
  Kotlin binding 由 `uniffi-bindgen` 生成（gitignore，不手改）；`panic = "unwind"` 让 Rust panic 转成
  Kotlin 异常而不是整 App 闪退。
- **Android UI** —— Compose Material 3 + Precision Geometry 设计令牌（暖纸墨色、8 档正文字阶 + 4 档编辑
  字阶、字重 ≤600、默认无投影、统一弹窗壳）；转换选项 / 进度 / 结果均在 Compose 侧。
- **视觉排版（2.7.0，Editorial Paper / Stage）** —— `ui/components/StageBackdrop.kt`（暖纸 + 7 级阶梯台地 +
  细斜线 + 暗角，全局共享；页面不自绘背景）；`ui/components/Editorial.kt`（`Kicker` / `RulerLine` /
  `StairMark` / `CrosshairMark` / `IconTile` / `LabelTile` / `MetaChip` / `MetricTile` / `InkStage`）；
  `BrandHeader(compact, trailing)`；新字阶 `display` / `numeral` / `subheading` / `reading` 与层次色
  `accentWash` / `accentWashStrong` / `accentLine` / `deco`；卡片 12dp 圆角、页边距 20dp。详见
  [`docs/ui-2.7.md`](./docs/ui-2.7.md)。
- **全页面动效** —— `ui/motion/{InkReveal,PageMotion,Press}.kt`：`InkRevealHost`（旧帧快照 + 4 墨点逆遮罩）、
  `PageTransitionFrame` / `PageStagger`（进出 blur + 方向错峰，epoch 守卫）、`Modifier.pressScale`；
  `AppNavHost` 管理导航方向 / 页面 epoch / 法律覆盖层；`BrandDialog` / `BrandSheet` 负责弹窗进退出；
  `Motion.kt` 令牌 + `MotionMode` 统一控制三档速率与减少动效（无第三方动画库）。详见
  [`docs/motion-2.6.md`](./docs/motion-2.6.md)。
- **OOBE / 法律 / 固定输出** —— `ui/screens/{OobeScreen,LegalScreen}.kt` + `ui/components/MarkdownText.kt`
  （自研零依赖 Markdown 渲染，无 WebView）；`assets/legal/{zh,en}/` 由 `tools/sync-legal-assets.py`
  从 `legal/` 生成；OOBE / 法律接受状态与固定输出目录存本机 `SharedPreferences`；`ZipQueueService`
  只写固定 SAF 目录（无 FOLLOW / staging 回退）。
- **品牌资产** —— `brand/` 是唯一矢量源，`tools/generate-android-brand.mjs` 幂等生成应用内 drawable、
  adaptive icon 前景 + monochrome、Android 12 启动图标（不手改生成物）。

### 🧰 技术栈

| 层 | 技术 |
|---|---|
| Android UI | Kotlin 2.0.21 + Jetpack Compose（BOM 2024.10）+ Material 3 + Navigation Compose |
| 桥 | UniFFI 0.32 + JNA 5.14 + Kotlin Coroutines 1.9 |
| 后台 | Foreground Service（`dataSync`，Android 14+ 强制） |
| 动效 | Compose 动画 + `ui/motion/*`（自研墨点 / 错峰 / 按压）+ `Motion.kt` 令牌；三档速率与「界面动画」三档；无第三方动画库 |
| 排版 / 视觉 | `ui/components/Editorial.kt`（Kicker / RulerLine / StairMark / CrosshairMark / IconTile / LabelTile / MetaChip / MetricTile / InkStage）+ `StageBackdrop`；编辑字阶 4 档 + 层次色 4 个；无第三方 UI 库 |
| 持久化 | SharedPreferences（设置/历史/OOBE 与法律接受记录、界面动画、动画速率）+ SAF（`DocumentFile`，固定输出目录持久授权） |
| 转换核心 | Rust stable + `image` + `zip` + `rayon` + `regex` + `serde` + `sha2` + `flate2` + `uniffi` |
| 编译 | `cargo ndk` + `uniffi-bindgen` + AGP 8.11 + Gradle 8.13 + Android NDK 27.3 |
| API 范围 | `minSdk = 31`（Android 12）/ `targetSdk = 37` / `compileSdk = 37` |

### 📁 项目结构

```
2-Pyramid-For-Android/
├── BUILD                          构建号（版本 29000；versionCode 直接读取）
├── CHANGELOG.md                   变更记录（Keep a Changelog 风格）
├── brand/                         Precision Geometry 矢量源 + logo-256[-white].png（README 用；说明见 docs/brand.md）
├── legal/                         法律文本源（中英各 6 份）→ App 内资产 assets/legal/{zh,en}/（tools/sync-legal-assets.py 生成，提交）
│   └── en/
├── docs/                          文档索引 README.md、发版说明 news-<版本>.md（Release 正文）、品牌说明 brand.md、OOBE 记录 oobe-2.5.md、动效记录 motion-2.6.md、排版记录 ui-2.7.md、同步记录 desktop-sync-*.md
├── tools/
│   ├── set_version.py             版本号/BUILD/徽章/news/tag 一致性校验与同步
│   ├── sync-legal-assets.py       legal/ → assets/legal/{zh,en}/ 同步与 --check 校验
│   ├── generate-android-brand.mjs 品牌素材生成器（纯 Node、幂等）
│   ├── ci/debug.keystore          发行用公开 debug keystore（CI 与本地共用，跨版本签名稳定）
│   └── build-rust-android.{bat,ps1,sh}  编 .so + 生成 Kotlin binding（Gradle 自动调用）
├── 2fa-android/                   Android Studio 项目（product flavor：pure / net）
│   ├── app/src/main/              共享代码与资源
│   │   ├── kotlin/com/two/pyramid/converter/
│   │   │   ├── ui/          Compose 屏幕（含 OOBE / 法律阅读器）+ 主题/动效令牌 + 组件（含 MarkdownText / Editorial / StageBackdrop）+ motion/（InkReveal/PageMotion/Press）
│   │   │   ├── service/     Foreground Service 队列（只写固定 SAF 输出目录）
│   │   │   ├── queue/       QueueRepository + ProgressRepository
│   │   │   ├── native/      RustNative（UniFFI 桥）
│   │   │   ├── settings/    SettingsRepository（含 OOBE / 法律接受状态、固定输出目录、界面动画/动画速率）/ ConvertOptions
│   │   │   ├── history/     历史记录
│   │   │   ├── util/        SAF / UImage 解压
│   │   │   └── uniffi/      ← uniffi-bindgen 生成（gitignore）
│   │   └── assets/          UImage/（80 张参照素材）+ legal/{zh,en}/（各 6 份法律全文，生成物但提交）
│   ├── app/src/net/               网络版专属：更新组件 + 网络权限（编译期不进 pure）
│   ├── app/src/pure/              纯净版专属：updater 空实现
│   └── gradle/libs.versions.toml  依赖版本唯一来源
├── convert-core/                  Rust 转换内核（M3 / A-ROM）
│   ├── src/{arom,natives,pack,bedrock_convert,color}/ + lib.rs/native_run.rs/…
│   ├── tests/android_smoke.rs     facade 端到端 smoke test
│   ├── examples/convert_cli.rs    host 差分 runner（不参与 Android 构建）
│   └── PORT-NOTES.md              移植/适配/差异记录
├── docs/                          文档（索引见 docs/README.md）：同步记录、发版说明、品牌、OOBE 记录、动效记录、排版记录
└── LICENSE（MIT） · README.md
```

### 🤝 贡献

欢迎 PR —— 完整规范见 [`legal/CONTRIBUTING.md`](./legal/CONTRIBUTING.md)
（English: [`legal/en/CONTRIBUTING.md`](./legal/en/CONTRIBUTING.md)）；GitHub 入口见
[`.github/CONTRIBUTING.md`](./.github/CONTRIBUTING.md)。推送前请先跑：

```bash
cd convert-core
cargo test --lib                 # 279 passed / 6 ignored（真实包 E2E 需 AROM_REAL_PACK）
cargo test --test android_smoke  # 5 passed
cargo build --release --examples # 可选：host 差分 runner

cd ..
python tools/sync-legal-assets.py --check   # 法律资产与 legal/ 必须一致（2.5.0 起）

cd 2fa-android
SKIP_RUST_BUILD=true ./gradlew :app:compilePureDebugKotlin :app:compileNetDebugKotlin
SKIP_RUST_BUILD=true ./gradlew :app:assemblePureDebug :app:assembleNetDebug
```

改动 `legal/` 时：运行 `python tools/sync-legal-assets.py` 重新生成 `assets/legal/{zh,en}/` 并提交，
**不要手改资产**；法律实质修订还要同步 `LEGAL_REVISION`（当前 `2026-12-20`）。
改到动效 / 页面过渡时：用 `ui/theme/Motion.kt` 令牌与 `ui/motion/*` 基础件（`InkRevealHost` /
`PageStagger` / `pressScale`），不要在页面硬编码时长；遵守「界面动画」三档与减少动效约定
（`docs/motion-2.6.md`），不引入第三方动画库。
改到新页面排版 / 视觉时：用 4 档编辑字阶与 `ui/components/Editorial.kt` 基础件、`StageBackdrop` 与
`BrandHeader(compact, trailing)`；卡片 12dp、页边距 20dp、强调色只做锚点；不硬编码颜色/尺寸、不引第三方
UI 库；逐页落点见 [`docs/ui-2.7.md`](./docs/ui-2.7.md)。
改到首页 / OOBE / 法律阅读器 / 设置的文案或标签时：装饰小标与分组标题用中文，不重新引入 `WORKBENCH / 01`、
`ARCHIVE`、`PREFERENCES`、`ONBOARDING`、`FLOW`、`LEGAL /`、`NEXT /`、`READY` 等英文装饰；保留编号、舞台块、
三指标、状态条、卡片、标尺与 `PURE` / `NET`、`core` 版本、`BUILD` 等技术标识，不改布局、动效与交互
（见 [`docs/news-2.9.0.md`](./docs/news-2.9.0.md)）。
改动 updater 时只能放在 `app/src/net/` 源集（`app/src/pure/` 只保留同签名空实现），并确保两个 flavor
都能编译；加 flavor 后 `assembleDebug` / `assembleRelease` 不再存在，请用 flavor 任务。
提交信息用英文祈使句 + conventional commits（如 `feat(ui): adopt Precision Geometry tokens`）。
`BUILD` 与版本号是显式动作，不要为构建号 `+1`。

### ⚖️ 法律

App 内可读全部 6 份全文（中 / 英，离线）：**OOBE 第 2 步**可打开《最终用户须知》《隐私说明》《免责声明》
三份；**设置 → 引导与法律 → 法律信息**先进入 2 列**文档库目录**（编号 / 标题 / 摘要），
选卡进入**纸张阅读卡**（中 / 英切换、返回文档库、下一份）。全文随 APK 打包在 `assets/legal/{zh,en}/`，
由 `tools/sync-legal-assets.py` 从本目录 `legal/` 生成。

| 文件 | 用途 |
|---|---|
| [LICENSE](./LICENSE) | MIT —— 源代码与官方构建产物 |
| [legal/EULA.md](./legal/EULA.md) | 最终用户须知；**不**限制 MIT 权利；含 OOBE 法律确认与固定输出目录（§1 / §2） |
| [legal/DISCLAIMER.md](./legal/DISCLAIMER.md) | 免责声明；非 Mojang / Microsoft 官方工具；固定输出目录风险 |
| [legal/PRIVACY.md](./legal/PRIVACY.md) | 本地优先隐私；pure 无网络权限，net 仅更新检查（无遥测）；OOBE / 法律 / 界面动画记录仅本机 |
| [legal/THIRD-PARTY-NOTICES.md](./legal/THIRD-PARTY-NOTICES.md) | 开源依赖声明（Rust / Kotlin / Compose / JNA …）；OOBE / 法律阅读器 / 动效 / 编辑排版基础件自研、零新增依赖 |
| [legal/SECURITY.md](./legal/SECURITY.md) | 漏洞报告、支持版本（2.9.x / 2.8.x / 2.7.x / 2.6.x / 2.5.x 及更早）、更新完整性与安全边界 |
| [legal/CONTRIBUTING.md](./legal/CONTRIBUTING.md) | 贡献指南（含 OOBE / 法律资产 / 固定输出目录 / 动效 / 编辑排版 / 装饰标签规则） |

英文版在 [`legal/en/`](./legal/en/)。完整变更记录见 [CHANGELOG.md](./CHANGELOG.md)。

---

## English

**2-Pyramid for Android** is the Android-native port of the desktop
[2-Pyramid](https://github.com/2-Pyramid-Studio/2-Pyramid) resource-pack converter.
Since **v2.1.0** it shares the desktop M3 / A-ROM conversion core (~30 kLOC Rust); **v2.8.0** syncs it to desktop
**2.207.0**, and **v2.9.0** trims decorative labels app-wide (engine and conversion behaviour unchanged), with the
Tauri shell stripped and the engine bridged into Kotlin / Jetpack Compose via UniFFI. The UI
follows the **Precision Geometry** design language — warm-paper ink tokens, no default shadows (1dp hairlines), a
single dialog shell, and a user-selectable accent color. Since **v2.3.0** every release ships **two APKs**:
**pure** (fully offline) and **net** (adds an optional, manual-only updater — see "Two builds"). The app id /
package has been **`com.two.pyramid.converter`** since v2.3.0 (the old `com.twopyramid.twofa` is a different
app that cannot be upgraded in place), and the Android repository now lives under `2-Pyramid-Studio`. Docs are
flattened under [`docs/`](./docs/README.md) (release notes `docs/news-<version>.md`, brand docs `docs/brand.md`,
OOBE / legal / fixed-directory record `docs/oobe-2.5.md`, motion record `docs/motion-2.6.md`, typography record
`docs/ui-2.7.md`, sync records `docs/desktop-sync-*.md`). **v2.5.0** adds a **5-step first-run onboarding (OOBE)**, **six legal documents readable
in-app** (Chinese / English) and a **fixed output directory as the only output mode** (follow-source removed;
existing users see OOBE once on upgrade, keeping settings / history). **v2.6.0** brings **full-page motion**
following the desktop motion design (ink reveals, page cross-fade + enter/leave blur + content stagger, dialog
enter/exit, micro-interactions) and a new **"Interface animations"** setting (on / follow system / off, default
follow system). **v2.7.0** upgrades the **typography and visual quality of Home, OOBE and the legal reader**:
the shared `StageBackdrop` stage background, four editorial type tiers and new layering colors, Editorial
primitives, a Home ink stage block with a live status strip, OOBE numeral heroes and card-based steps, and a
legal-library index + paper reading card with 14sp long-form typography. **v2.8.0** syncs the engine with
desktop **2.207.0**: **conversion-time shader adaptation and deletion are removed** (Java conversion preserves
`shaders/` / `post_effect/` as-is), the conversion option count drops **8 → 6**, and `2pyr-gen.json` records
**7 → 5** switches; the 2.5–2.7 OOBE / legal / fixed-output-directory, motion and typography work is retained.
**v2.9.0** is a **copy / decorative-label-only** release: English decorative kickers are removed or localized in
Home / OOBE / legal reader / Settings (`WORKBENCH / 01`, `ARCHIVE`, `PREFERENCES`, `ONBOARDING`, `LEGAL /`,
`GUIDE & LEGAL`, …), and the brand tagline, status strip, step kickers and group headings become Chinese; layout,
motion, interactions and all features are unchanged, the engine remains desktop **2.207.0** (28 targets / 6
conversion switches / 5 `2pyr-gen.json` records), and the EULA / PRIVACY / DISCLAIMER body text is unchanged.

> **Version / build number**: `versionName = 2.9.0`; `versionCode` comes from the repository-root
> [`BUILD`](./BUILD) file (currently **29000**). Builds are read-only — a release explicitly advances it with
> `python tools/set_version.py --set X.Y.Z --build N`, and `python tools/set_version.py --check` verifies
> consistency; legal-asset consistency is checked by `python tools/sync-legal-assets.py --check`.
> There is **no** `version.properties` auto-increment.

### ✨ Features

- **28 targets** — 27 Java version ranges (1.6 → latest 26.4-26.4.1 / `pack_format` 104) + Bedrock (experimental).
  `pack.mcmeta` for targets ≥69 writes only `min_format`/`max_format` while preserving `overlays` / `filter`.
- **Java 26.4–26.4.1 (`pack_format` 104)** — 26.4 / 26.4.1 are merged into one target (26.3 becomes "stable");
  `pack.mcmeta` writes `min_format: [104,0]` / `max_format: [104,0]`, the conversion graph gains `97 ↔ 104`
  (without shader tasks since 2.8.0), the Bedrock intermediate format moves to 104; legacy-model reference
  data now covers 24 target tiers.
- **M3 / A-ROM core** — the same single object model (`Pack` / `Tx` / `Layer`) and native task set as desktop
  2.207.0; Java-target output is streamed straight to zip (max DEFLATE level), with parallel extraction and
  image/entry-table caching. No algorithm rewrites; future syncs are directory-level diffs.
- **Legacy pack upgrade quality** — for 1.9–1.12 packs (`pack_format` 2/3) upgraded to 1.13+, unmodified
  vanilla `models/` / `blockstates/` are recognised by canonical-JSON SHA-256 and retired from the output so the
  target version loads its own assets (fixes purple/black blocks and geometry glitches); author-modified files
  and paths without a target replacement are kept and reported.
- **Conversion-time texture self-healing** — JPEG files disguised as `.png` are re-encoded as real PNGs, and
  fake alpha 1–2 backgrounds in 1.6–1.8 packs are cleaned up (conservative thresholds; hand-drawn translucent
  edges are not touched).
- **Conversion options (6 toggles)** — layer fix (off by default; rewrites PNG pixels only when enabled),
  content generation (optional, on by default; when off only approximate texture generation is skipped),
  1.21.4+ item definition upgrade, OptiFine CIT conversion / delete CIT (destructive, double-confirmed),
  `2pyr-gen.json` metadata, plus output naming template presets (`[Ver][Name]` / `[Ver][Time]` / `[Name]` /
  custom). Defaults strictly aligned with desktop 2.207.0. **Java shaders are not version-adapted**: the
  converter preserves `shaders/` / `post_effect/` as-is and no longer rewrites or deletes them (the old
  "shader adaptation" and "delete shaders" toggles are gone).
- **1.21.4+ item definitions and OptiFine CIT** — legacy `overrides` + `CustomModelData` migrate to
  `assets/<ns>/items/<name>.json`; CIT rules become item-definition branches (CMD, enchantment name + level,
  hand contexts, bow / crossbow state textures, `damage=` absolute values / ranges); conditions that cannot be
  expressed exactly are skipped and reported; item-definition and CIT migration are now injected statically
  from source/target version + toggles (no longer only on the `42→46` / `46→55` edges).
  **CIT conversion is off by default** (a user measured purple/black models; pending in-game verification).
- **Generators protect author textures** — approximate-content generators (Architect `generate_*`) check each
  target file: existing author textures and their `.mcmeta` are skipped and counted as `skipped`, missing
  targets are still generated; `generate_boat` additionally protects existing boat variants and
  `spruce_boat.png`.
- **Wind-charge textures no longer generated** — `item/wind_charge.png` and
  `entity/projectiles/wind_charge.png` are no longer produced, and the reverse task no longer deletes them;
  the `wind_charged` status icon is still generated.
- **Real progress & results** — engine-level progress callbacks (extract 0–12% / tasks 12–90% / output
  90–100%); the result view shows source→target, output path, elapsed time, `skipped` count and expandable
  `notes` (notes are not the same as "skipped").
- **UImage assets bundled** — the same 80 reference PNGs (0.56 MB) as the desktop project ship inside the APK
  and are extracted to `filesDir/UImage` on first launch; generation tasks that need vanilla reference
  textures (tipped arrow / smithing overlay / snow bucket / overlay icons …) work again.
- **Native Android** — Kotlin 2.0 + Jetpack Compose Material 3; foreground-service queue (`dataSync`, required
  on Android 14+); light / dark / system themes and a custom accent color (dark mode lightens it in OKLab with
  42% white while preserving hue).
- **Full-page motion (2.6.0)** — follows the desktop motion design: **ink reveal** for theme / accent / OOBE ↔
  main screen (4 dots, alternating top/bottom edges, 1080–1300 ms); **page cross-fade** (enter 240 / leave
  260 ms) + enter/leave blur (4 px→0 / 0→10 px) + **directional stagger** (460 ms, delay 40 + 42×i, 22 px);
  dialog / sheet enter/exit (main 340/160, quick 260/120, scale + translate); press scales 0.98 / 0.92 and
  150 ms segmented color; OOBE step ink + progress line + content stagger; legal reader 280 ms slide-in and
  200 ms + 6 dp document transitions. Details: [`docs/motion-2.6.md`](./docs/motion-2.6.md).
- **Interface animations: three modes (2.6.0)** — Settings → Appearance → **"Interface animations"** (**on /
  follow system / off**, default **follow system**, key `motion_mode`), alongside the existing animation speed
  (slow / standard / fast); combined with the system "remove animations" / animator scale: decorative motion is
  removed or instant while loading / progress / press feedback is kept; the system preference is re-read on
  resume.
- **Editorial typography upgrade (2.7.0, Editorial Paper / Stage)** — shared `StageBackdrop` (warm paper +
  7-step terraces + fine diagonals + vignette); new type tiers `display` 32/600, `numeral` 34/600 tnum,
  `subheading` 16/600, `reading` 14/27 (existing 8-step body scale unchanged); new layering colors `accentWash` /
  `accentWashStrong` / `accentLine` / `deco`; nine editorial primitives (`Kicker` / `RulerLine` / `StairMark` /
  `CrosshairMark` / `IconTile` / `LabelTile` / `MetaChip` / `MetricTile` / `InkStage`); 12dp cards and 20dp page
  margins; accent only as anchors / selections / the ink stage block — still no shadows, no blue, weight ≤600.
  Details: [`docs/ui-2.7.md`](./docs/ui-2.7.md).
- **Home / OOBE / legal reader redesign (2.7.0)** — Home: ink stage block (`WORKBENCH / 01`, 32sp "Start
  conversion", 28 targets / 6 toggles / 0 uploads·telemetry, pill CTA) + live status strip (fixed output
  directory / queue / engine) + Archive / Preferences cards + ruler footer; OOBE: compact header + numeral heroes
  (`01`–`05`) + 2×2 capability grid + document cards / confirmation card + output-directory card + rule rows +
  two-column naming cards + ink-stage Done banner; legal reader: new **two-column document library** (numbers,
  bilingual titles, summaries, meta) + **paper reading card** + document meta strip + **14sp/27sp** long-form
  body + upgraded tables / quotes / code blocks + library ↔ reading back hierarchy + "Next document".
  (**2.9.0 decorative-label cleanup**: Home drops the `WORKBENCH / 01`, `ARCHIVE` and `PREFERENCES` kickers and the
  English brand tagline (now 「现代化通用多版本资源包转换器」), and the status strip reads 输出 / 队列 / 引擎; OOBE
  drops `ONBOARDING`, `FLOW`, `READY` and localizes step kickers / directory / summary labels; the legal reader
  drops `LEGAL LIBRARY`, `LEGAL /` and `NEXT /` prefixes; Settings group headings become
  外观 / 转换 / 数据 / 引导与法律 / 开发者 / 关于. Numbers, stage block, metrics, status values, cards, layout
  sizes, motion / interactions and all features are retained.)
- **Fully local** — packs are processed entirely on the device; the **pure build declares no `INTERNET`
  permission** and is fully offline. The net build only contacts GitHub when *you* tap "check for updates"
  (see "Two builds"); conversion itself never goes online. No account, no telemetry.
- **First-run onboarding (OOBE, 2.5.0)** — 5 steps: Welcome → Usage notice & legal confirmation → Fixed output
  directory → Preferences → Done. The legal confirmation requires an explicit tick (it only confirms you have
  read the documents and **adds no conditions beyond MIT**); the acceptance record stays on-device. Existing
  users see it once after upgrading, and substantive legal revisions re-trigger it; replay it from
  "Settings → 引导与法律 (Guide & Legal) → Replay onboarding" (does not reset settings / history / record).
- **Legal documents in-app (2.5.0)** — six documents (Chinese / English) ship inside the APK and are readable
  offline; **OOBE step 2 opens the full text of the EULA, privacy policy and disclaimer**, while
  "Settings → 引导与法律 (Guide & Legal) → Legal information" opens all six; a self-developed lightweight
  Markdown renderer (no new dependencies, no WebView, no third-party Markdown library). After editing `legal/`,
  run `python tools/sync-legal-assets.py` to regenerate `assets/legal/{zh,en}/`; never edit the assets by hand.
- **Fixed output directory only (2.5.0, behaviour change)** — the only output mode: all output goes **only** to
  the single fixed SAF directory you pick in the OOBE or in "Settings → 转换 (Convert) → Fixed output
  directory" (persisted grant). **Follow-source output is removed**; the app never writes into the source-pack
  directory and never modifies or deletes your source pack. A missing/revoked directory blocks conversion and
  asks you to re-select; name collisions get `(1)` / `(2)` suffixes from the system file API instead of being
  overwritten.
- **Optional updater (net only)** — Settings → About → "Check for updates": manual GitHub Releases check
  (Stable / Safe only), HTTPS download, locally recomputed SHA-256 verification, and the Android system
  installer for user confirmation. No background checks, no silent or automatic installs, no telemetry.
- **Tiny APK** — ~**11 MB** after R8 + resource shrinking (`arm64-v8a` only; the `.so` bundles the engine
  plus ~1 MB of legacy-model reference data, a small increase over 2.1.0; pure/net differ only marginally;
  2.5.0 adds ~0.13 MB of legal texts; 2.6.0 (motion) and 2.7.0 (typography) are UI-only with no material size
  change; 2.9.0 is copy / label-only with no material size change — final size per release asset).
- **JNA bridge** — the UniFFI 0.32 generated Kotlin binding calls into the Rust `.so` via JNA.

### 🧭 Two builds: pure / net

Since **v2.3.0** each release ships two APKs. They are identical in conversion features, UI and settings,
share the same `applicationId` / `versionCode` / signing key, and **can be installed over each other**:

| | **pure** | **net** |
|---|---|---|
| `INTERNET` permission | **None** (no network at OS level) | Yes (used only for update checks / downloads) |
| Update component | **None** (updater compiled out) | Settings → About → "Check for updates" (manual only) |
| `REQUEST_INSTALL_PACKAGES` | None | Yes (system installer confirms the update) |
| Size | Slightly smaller | Slightly larger (updater component only; difference is small) |

- **Which one?** Want zero network capability → `2-Pyramid-Android-<version>-pure.apk`; fine with a manual
  "check for updates" button → `2-Pyramid-Android-<version>-net.apk`. Each APK comes with a same-named
  `.apk.sha256`.
- **Switching / overwrite installs**: since 2.3.0 the pure / net builds install over each other directly, and
  2.3.x–2.8.x → 2.9.0 installs in place (same package name and signature), keeping settings / history / fixed
  output directory (**2.9.0 has no breaking change**; copy / label cleanup only — no layout, motion, interaction
  or feature change; Java shaders have been preserved as-is since 2.8.0, so the default output for packs with
  `shaders/` still differs from 2.7.0 as expected from the engine sync). **2.8.x → 2.9.0 does not re-show OOBE**
  (`LEGAL_REVISION` is still `2026-12-20`; this release does not change EULA / PRIVACY / DISCLAIMER text — only the contributing
  version line and the security supported-versions table — with no new collection / permission / obligation;
  replay it from "Settings → 引导与法律 (Guide & Legal) → Replay onboarding" if desired). **2.4.x and earlier**
  have not completed OOBE yet, so upgrading to 2.5.0+ (including 2.9.0) still shows it once under the 2.5.0 rules
  (a still-usable fixed SAF directory is pre-filled, while follow-source / old raw paths must be re-picked). **2.2.0 and earlier used the old package
  `com.twopyramid.twofa`, which is a different app from 2.3.0+'s `com.two.pyramid.converter`: the old version
  cannot be upgraded in place** (the two can coexist); for a clean switch, uninstall the old version first —
  its settings / conversion history are **not** migrated.
- **net update behaviour**: the app goes online only when you tap "check for updates" (no automatic, background
  or silent downloads). It queries GitHub Releases `latest` (non-prerelease only, i.e. Stable / Safe channels),
  downloads the APK over **HTTPS**, **recomputes SHA-256 locally** against the Release `.sha256` (mismatch is
  deleted immediately) and hands it to the Android system installer for confirmation. **No automatic installs**
  and **no "skip verification" path**. The updater logic and asset naming are unchanged in this release, so a
  **2.8.0 net build can discover and upgrade to 2.9.0**.
- **pure update behaviour**: same as 2.3.0 — no network capability; upgrade by manually downloading a new APK
  from Releases and installing over the old one (2.4.x–2.8.x → 2.9.0 installs in place).

### ⚠️ Known Limitations (read first)

2-Pyramid is a **structure converter**, not a vanilla asset library. The following are design trade-offs, not
bugs to be fixed:

- **Not validated on a physical device**: builds and differential verification were done on a PC; the
  first-launch UImage extraction, TMPDIR, cross-thread JNA progress callbacks, SAF I/O and large-pack
  memory usage still need device testing.
- **OOBE / SAF / fixed output directory not validated on a device (2.5.0)**: the 5-step onboarding interaction,
  system back handling, SAF directory picking with persisted grant / revocation, and fixed-directory writes and
  failure paths still need on-device testing; the directory picker may look different across vendor file
  managers.
- **Motion not validated on a device (2.6.0)**: the actual motion feel, blur performance, ink timing, and
  fade-vs-tap timing need on-device testing; devices / vendor ROMs may surface animator scale and "remove
  animations" differently — walk the home → convert → history → settings → OOBE → legal reader flow under the
  three "Interface animations" modes and the system "remove animations" setting. Platform differences: no
  system-Splash logo FLIP, no SplitText / module switching on Home, no hover on touch; the ink reveal is an old
  frame snapshot + inverse mask (hard-edged circles, no desktop radial-gradient band); dialog exit needs caller
  cooperation (unmodified custom dialogs excluded).
- **Typography / visuals not validated on a device (2.7.0)**: the new layout feel, system large-font scales,
  small screens (640dp width / short), long path truncation, dark-mode contrast, table horizontal scrolling and
  long-document scrolling need device walkthroughs across Home → OOBE → legal library → reader → dark / large
  font. Home: the stage block takes the remaining height at window height ≥ 600dp; below 600dp the page scrolls
  and the stage is fixed at 300dp; a stage under 270dp hides the metrics row. OOBE content is long (2×2 cards /
  document cards / rule rows / naming cards) with a scroll container and fixed bottom bar. Legal library cards
  may wrap on narrow screens / large fonts; library ↔ reader back hierarchy (library → reading → back to
  library, or close directly from OOBE) needs device confirmation. The desktop multi-column / sidebar layout is
  deliberately not copied.
- **Decorative-label cleanup not re-validated on a device (2.9.0)**: only English decorative labels were removed
  or localized in Home, OOBE, the legal reader and Settings; layout sizes, motion, interactions and features are
  unchanged; Chinese labels' wrapping and contrast on small screens / large font scales / dark mode still warrant
  a device walkthrough across Home → OOBE → legal library / reader → Settings.
- **Update flow not validated on a device (net only)**: the update-check API, HTTPS download, SHA-256
  verification, system-installer confirmation and "install unknown apps" permission guide still need
  on-device testing; weak/no-network interactions likewise.
- **In-app updates cover Stable / Safe only**: GitHub `latest` excludes prereleases, so `Beta-*` /
  `UnStable-*` must be downloaded manually; there are no incremental or resumable downloads (the full APK
  is downloaded each time).
- **Package rename in 2.3.0**: `com.two.pyramid.converter` and the old `com.twopyramid.twofa` are **two
  different applications**, so the old version cannot be upgraded in place (they can coexist); the net
  updater checks only the new repository `2-Pyramid-Studio/2-Pyramid-For-Android`. **2.3.x–2.8.x → 2.9.0
  installs in place** (same package; 2.8.x does not re-show OOBE, while 2.4.x and earlier still see it once
  under the 2.5.0 rules).
- **Fixed output directory only since 2.5.0 (behaviour change)**: there is no "follow source file" any more;
  old `FOLLOW`, empty values, old raw filesystem paths and stale grants require re-picking a directory in the
  OOBE after upgrading (a still-usable old `FIXED` SAF directory is pre-filled). Existing users see OOBE once
  after upgrading; settings / history are kept and it does not repeat.
- **Legal acceptance is on-device only (2.5.0)**: the OOBE tick and accepted legal version live in on-device
  `SharedPreferences` — no network, no signature check; clearing data / reinstalling re-triggers onboarding,
  and substantive legal revisions require a renewed confirmation.
- **Java shaders are not version-adapted (2.8.0, desktop 2.207.0)**: the converter no longer rewrites or
  deletes `shaders/` / `post_effect/` (preserved as-is; Bedrock conversion still strips Java-only
  directories); target-version compatibility is up to the shader itself. The old "shader adaptation" and
  "delete shaders" toggles are gone and stale settings keys (`adapt_shaders` / `delete_shaders`) are ignored;
  **the default output changes versus 2.7.0** for packs with shaders (expected, not a regression).
- **Default output changes versus 2.3.0**: 26.4 target, author-file protection in generators, the content
  generation toggle and the CIT enhancements are expected behaviour, not a regression; wind-charge textures
  are intentionally no longer generated.
- **New content in newer target versions is approximated**: blocks/items introduced by the target version but
  absent from your pack are derived from the closest existing texture using hand-calibrated HSV parameters.
  **These are not vanilla assets and will differ visually.** 26.4's frost-themed content has no approximate
  texture task yet (missing assets come from the target version's own resources); disable "content generation
  (optional)" in the conversion options to skip approximate generation.
- **Default output changes versus 2.1.0**: texture self-healing and legacy-model retirement are on by default
  (expected desktop 2.204.0 behaviour, not a regression), and ZIP container compressed bytes differ (per-entry
  contents are identical). "Layer fix" is off by default; PNG pixels are rewritten only when enabled.
- **Legacy-model retirement has boundaries**: it only covers source `pack_format` 2/3 → target ≥4 (1.9–1.12 →
  1.13+), is triggered by the `pack_format` the source pack **declares** (a wrong value makes the task a no-op),
  and the reference data covers the current 24 Java target tiers (28 official client jars) — new target formats
  require regenerating it (the generator lives in the desktop repository; Android only consumes the generated
  artifact).
- **ZIP-only output on Android**: the result is delivered as a single zip through SAF, **and only to the fixed
  output directory you picked** (never into the source-pack directory); desktop 2.207.0's folder output,
  standalone CLI, C ABI and standalone core crate are desktop-only and are not ported (SAF directory
  materialisation semantics do not match the desktop "never overwrite an existing directory" contract, which
  would risk data loss). The pack analyser's `min_format` / `max_format` support exists only in the
  **engine**; Android has no analysis page.
- **Bedrock conversion is experimental**: j2b / b2j are incomplete and known to be broken — testing only;
  selecting that target shows a warning.
- **OptiFine CIT conversion is off by default**: users reported purple/black bow and diamond-sword models after
  1.20.1 → 1.21.9–1.21.10; the offline codec review fixed a definite format error but in-game rendering is
  unverified and the cause is not reproduced, so the path is not generated by default. Verify in-game before
  enabling; when off, the CIT sources stay as they are and OptiFine clients still read them.
- **Java-target output roots gain a `2pyr-gen.json`**: a conversion-parameter record for traceability/support
  listing the **five** conversion switches (layer fix, item-definition upgrade, OptiFine CIT conversion,
  delete CIT, content generation; `write_gen_metadata` itself is not recorded); Minecraft does not read it, it
  can be disabled in the conversion options, and it contains no personal data (Bedrock targets do not get it).
- **Release builds log Warn / Error only**: Info-level logs (including progress details) are not written in
  release builds; enable **Settings → Developer mode** first if you need full logs.
- **Under the hood**: Android's `zip` has no `time` feature, so output container timestamps are 1980 (contents
  are identical; diffs compare per-entry content hashes, not whole-zip bytes), and DEFLATE level 9 changes
  compressed bytes versus older releases. Desktop-only capabilities (desktop updater / installer / overlay
  projects / Foray / in-app file browser / log redaction / standalone core crate / CLI / C ABI / folder output)
  are not ported; the net build has its own independent **optional** updater (see "Two builds").

### 🚀 Quick Start

#### Users

1. Open this repository's [Releases](https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/releases) and
   pick a build: `2-Pyramid-Android-<version>-pure.apk` (fully offline) or
   `2-Pyramid-Android-<version>-net.apk` (manual update checks); download that APK and its `.apk.sha256`;
2. Verify integrity (recommended; use the file you downloaded):

   ```bash
   sha256sum -c 2-Pyramid-Android-2.9.0-net.apk.sha256
   ```

3. Allow "install unknown apps" and sideload it (Android 12+, arm64-v8a). The 2.3.x–2.8.x pure / net builds
   install over each other while keeping settings, history and the fixed output directory (**2.9.0 installs in
   place over 2.3.x–2.8.x**); **upgrading from a 2.2.0 install requires uninstalling the old version first**
   (see below).
4. First installs, or upgrades from **2.4.x and earlier** to 2.5.0+, enter the 5-step onboarding (OOBE): confirm
   the legal documents, pick the **fixed output directory**, and set preferences; **2.8.x → 2.9.0 does not
   re-show OOBE** (replay it from Settings if desired). Then pick a pack, target version and options on the home
   screen and hit "Start conversion" (output goes only to the fixed output directory).

> **Updates**: `pure` has no network capability — upgrade by manually downloading a new APK and installing it
> over the old one. `net` can check for and download updates manually in Settings → About → "Check for
> updates" (HTTPS + locally verified Release `.sha256` + system-installer confirmation; no automatic installs,
> no background checks; checks the new repository `2-Pyramid-Studio/2-Pyramid-For-Android` only). A **2.8.0
> net build can discover and upgrade to 2.9.0**.
> **Package rename**: since 2.3.0 the app id is `com.two.pyramid.converter`, a different application from the
> 2.2.0 `com.twopyramid.twofa` — the old version cannot be upgraded in place (both can coexist); a clean
> switch means uninstalling the old version (settings/history are not migrated), while 2.3.x's pure ↔ net
> builds and 2.3.x–2.8.x → 2.9.0 install over each other directly (2.9.0 has no breaking change; **2.8.x does
> not re-show OOBE**, while 2.4.x and earlier still see it once under the 2.5.0 rules). Official APKs
> are signed with the repository's public debug keystore (`tools/ci/debug.keystore`, standard Android debug
> credentials; keeps overwrite-installs and self-built packages interoperable); that signature **does not
> prove provenance** — integrity comes from the official Release page plus the `.sha256`. Build from source if
> you need stronger guarantees (see below). Details: [`legal/en/SECURITY.md`](./legal/en/SECURITY.md).

#### Developers

```bash
git clone git@github.com:2-Pyramid-Studio/2-Pyramid-For-Android.git
cd 2-Pyramid-For-Android

# 0. Toolchain: Rust stable + cargo-ndk + uniffi-bindgen + JDK 17 + Android SDK (NDK 27.3.13750724)
cargo install cargo-ndk
cargo install uniffi --features=cli --locked

# 1. local.properties (template: 2fa-android/local.properties.example)
cp 2fa-android/local.properties.example 2fa-android/local.properties
# edit sdk.dir

# 2. Build Rust + generate the UniFFI binding (gitignored; only needed after Rust changes)
tools/build-rust-android.bat arm64-v8a      # Windows
bash tools/build-rust-android.sh arm64-v8a  # Linux / macOS / CI

# 3. Build the APKs (two flavors × two build types; Gradle's buildRustAndroid re-runs step 2)
cd 2fa-android
SKIP_RUST_BUILD=true ./gradlew :app:assemblePureDebug :app:assembleNetDebug
SKIP_RUST_BUILD=true ./gradlew :app:assemblePureRelease :app:assembleNetRelease
# outputs: app/build/outputs/apk/{pure,net}/{debug,release}/
# pure = no INTERNET / no updater code; net = optional updater (updater lives only in app/src/net)

# 4. Legal assets (since 2.5.0; regenerate after editing legal/, commit assets/legal/; check in CI/PR)
cd ..
python tools/sync-legal-assets.py --check
```

> Gradle resolves the SDK/NDK from `ANDROID_HOME` / `local.properties` at configuration time and injects them
> into the cargo-ndk child process; the NDK version comes from `gradle.properties`
> (`android.ndkVersion`, **27.3.13750724**). It builds even when `ANDROID_HOME` / `ANDROID_NDK_HOME` are empty.

### 🔄 Updates & Releases

**Updating is an explicit action**: the `pure` build has no network capability — upgrade by manually
downloading a new APK from Releases. The `net` build can check for and download updates **manually** in
Settings → About → "Check for updates" (no automatic installs, no background checks; see "Two builds").

| Step | Command / location |
|---|---|
| 1. Changelog | `CHANGELOG.md`: `[Unreleased]` → `[<version>]` |
| 2. Release notes | `docs/news-<version>.md` (used as the Release body) |
| 3. Version / BUILD | `python tools/set_version.py --set <version> --build <N>`, then `--check --version Stable-<version>` |
| 3b. Legal assets | After editing `legal/`, run `python tools/sync-legal-assets.py`; `--check` verifies zero drift (also run in CI) |
| 4. Channel tag | `Stable-*` / `Safe-*` / `Beta-*` / `UnStable-*` (prefix decides latest vs. prerelease) |
| 5. CI | `.github/workflows/release.yml`: verify version → legal assets `--check` → `build-rust-android.sh` → `assemblePureRelease` + `assembleNetRelease` → `sha256sum` for each → `gh release create` |

Release assets are **two APKs, each with its own same-named `.apk.sha256`** (4 assets total):
`2-Pyramid-Android-<version>-pure.apk` and `2-Pyramid-Android-<version>-net.apk`; the Release body lists the
actual SHA-256 of both APKs. Titles look like `2-Pyramid for Android Stable 2.9.0-BUILD29000`. PR / main
validation runs in `build.yml` (builds both pure/net debug variants, plus a tag-less version self-check).
Since **2.4.0** release notes live at `docs/news-<version>.md` (matching the desktop repository's flattened
docs); the 2.1.0–2.3.0 notes moved to `docs/`, and the old `compose/releases/` sub-directory is gone. Full
documentation index: [`docs/README.md`](./docs/README.md).

### 🏗️ Architecture

```
Android (Kotlin / Compose)
  ui/        Home / Convert (queue + options + progress + results) / History / Settings / Oobe / Legal
  ui/motion/ InkRevealHost / PageTransitionFrame / PageStagger / pressScale
  service/   ZipQueueService (foreground service, dataSync; writes only to the fixed SAF directory)
  queue/     QueueRepository + ProgressRepository
  settings/  SettingsRepository (SharedPreferences + StateFlow; OOBE / legal acceptance, fixed output dir,
             interface animations / animation speed)
  native/    RustNative (UniFFI bridge + progress callbacks)
        │ UniFFI 0.32 + JNA
        ▼
convert-core/ (Rust crate, same source as desktop 2.207.0)
  lib.rs    UniFFI facade: ConvertOptions / ConvertRequest / ConvertReport / ConvertProgress / convert_zip
  arom/     A-ROM object model + engine (BFS scheduler / version edges)
  natives/  native conversion tasks (eraser/architect/surgeon/reverse)
  pack/     production orchestration (version_converter), IO, analysis, diff
  bedrock_convert/  Bedrock ↔ Java structural conversion (j2b/b2j)
  native_run.rs     driver; task_registry.rs (task metadata)
  progress.rs       global progress sink; runtime/logger/image_utils/commands are Android adapters
```

- **Rust core** (`convert-core/`) — UI-framework free (`grep -ri tauri convert-core/src` is empty). Paths are
  injected via `runtime::set_runtime(RuntimePaths { log_dir, app_data_dir, uimage_dir, temp_dir })`;
  `temp_dir` also sets `TMPDIR` because Android has no writable `/tmp`.
- **UniFFI bridge** — `#[uniffi::export]` / `#[uniffi::Record]` / callback interface facade in `lib.rs`; the
  Kotlin binding is generated (gitignored, never hand-edited); `panic = "unwind"` turns Rust panics into Kotlin
  exceptions instead of app crashes.
- **Android UI** — Compose Material 3 with Precision Geometry tokens (warm paper ink colors, 8-step body scale
  + 4 editorial tiers, max weight 600, no default shadows, one dialog shell).
- **Editorial typography (2.7.0, Editorial Paper / Stage)** — `ui/components/StageBackdrop.kt` (warm paper +
  7-step terraces + fine diagonals + vignette, shared app-wide; pages no longer paint their own background);
  `ui/components/Editorial.kt` (`Kicker` / `RulerLine` / `StairMark` / `CrosshairMark` / `IconTile` / `LabelTile` /
  `MetaChip` / `MetricTile` / `InkStage`); `BrandHeader(compact, trailing)`; new type tiers `display` / `numeral` /
  `subheading` / `reading` and layering colors `accentWash` / `accentWashStrong` / `accentLine` / `deco`; 12dp
  cards, 20dp page margins. Details: [`docs/ui-2.7.md`](./docs/ui-2.7.md).
- **Full-page motion** — `ui/motion/{InkReveal,PageMotion,Press}.kt`: `InkRevealHost` (old-frame snapshot +
  4-dot inverse mask), `PageTransitionFrame` / `PageStagger` (enter/leave blur + directional stagger, epoch
  guard), `Modifier.pressScale`; `AppNavHost` owns navigation direction / page epoch / the legal overlay;
  `BrandDialog` / `BrandSheet` handle dialog enter/exit; `Motion.kt` tokens + `MotionMode` drive the three speed
  tiers and reduced motion (no third-party animation library). Details:
  [`docs/motion-2.6.md`](./docs/motion-2.6.md).
- **OOBE / legal / fixed output** — `ui/screens/{OobeScreen,LegalScreen}.kt` + `ui/components/MarkdownText.kt`
  (self-developed zero-dependency Markdown renderer, no WebView); `assets/legal/{zh,en}/` is generated from
  `legal/` by `tools/sync-legal-assets.py`; OOBE / legal acceptance state and the fixed output directory live
  in on-device `SharedPreferences`; `ZipQueueService` writes only to the fixed SAF directory (no FOLLOW /
  staging fallback).
- **Brand assets** — `brand/` is the single vector source; `tools/generate-android-brand.mjs` idempotently
  generates drawables, adaptive-icon foreground + monochrome and the Android 12 splash icon (never hand-edit
  generated files).

### 🧰 Tech Stack

| Layer | Tech |
|---|---|
| Android UI | Kotlin 2.0.21 + Jetpack Compose (BOM 2024.10) + Material 3 + Navigation Compose |
| Bridge | UniFFI 0.32 + JNA 5.14 + Kotlin Coroutines 1.9 |
| Background | Foreground Service (`dataSync`, mandatory on Android 14+) |
| Motion | Compose animation + `ui/motion/*` (self-developed ink / stagger / press) + `Motion.kt` tokens; three speed tiers and three "Interface animations" modes; no third-party animation library |
| Typography / visuals | `ui/components/Editorial.kt` (Kicker / RulerLine / StairMark / CrosshairMark / IconTile / LabelTile / MetaChip / MetricTile / InkStage) + `StageBackdrop`; 4 editorial type tiers + 4 layering colors; no third-party UI library |
| Persistence | SharedPreferences (settings/history/OOBE & legal acceptance, interface animations, animation speed) + SAF (`DocumentFile`, persisted fixed-output grant) |
| Core | Rust stable + `image` + `zip` + `rayon` + `regex` + `serde` + `sha2` + `flate2` + `uniffi` |
| Build | `cargo ndk` + `uniffi-bindgen` + AGP 8.11 + Gradle 8.13 + Android NDK 27.3 |
| API | `minSdk = 31` (Android 12) / `targetSdk = 37` / `compileSdk = 37` |

### 📁 Project Layout

```
2-Pyramid-For-Android/
├── BUILD                          build number (currently 29000; read by versionCode)
├── CHANGELOG.md                   changelog (Keep a Changelog style)
├── brand/                         Precision Geometry vector sources + logo-256[-white].png (docs: docs/brand.md)
├── legal/                         legal source texts (6 Chinese + 6 English) → in-app assets/legal/{zh,en}/ (generated by tools/sync-legal-assets.py, committed)
│   └── en/
├── docs/                          docs index README.md, release notes news-<version>.md (Release body), brand.md, OOBE record oobe-2.5.md, motion record motion-2.6.md, typography record ui-2.7.md, sync records
├── tools/
│   ├── set_version.py             version/BUILD/badge/news/tag consistency check & sync
│   ├── sync-legal-assets.py       legal/ → assets/legal/{zh,en}/ sync and --check verification
│   ├── generate-android-brand.mjs brand asset generator (pure Node, idempotent)
│   ├── ci/debug.keystore          public release debug keystore (CI + local; stable signatures)
│   └── build-rust-android.{bat,ps1,sh}  .so + Kotlin binding build
├── 2fa-android/                   Android Studio project (product flavors: pure / net)
│   ├── app/src/main/              shared code and resources
│   │   ├── kotlin/com/two/pyramid/converter/  ui (incl. OOBE / legal reader, ui/motion, Editorial / StageBackdrop) / service / queue / native / settings / history / util
│   │   └── assets/                UImage/ (80 reference PNGs) + legal/{zh,en}/ (6 legal texts each; generated but committed)
│   ├── app/src/net/               net-only: updater + network permissions (never compiled into pure)
│   ├── app/src/pure/              pure-only: no-op updater entry point
│   └── gradle/libs.versions.toml  single source of dependency versions
├── convert-core/                  Rust conversion core (M3 / A-ROM)
│   ├── src/{arom,natives,pack,bedrock_convert,color}/ + lib.rs/native_run.rs/…
│   ├── tests/android_smoke.rs     end-to-end facade smoke test
│   ├── examples/convert_cli.rs    host-side differential runner (not part of the Android build)
│   └── PORT-NOTES.md              port/adaptation notes
├── docs/                          docs (index: docs/README.md): sync records, release notes, brand, OOBE record, motion record, typography record
└── LICENSE (MIT) · README.md
```

### 🤝 Contributing

PRs are welcome — see [`legal/en/CONTRIBUTING.md`](./legal/en/CONTRIBUTING.md) (Chinese:
[`legal/CONTRIBUTING.md`](./legal/CONTRIBUTING.md)); the GitHub entry point is
[`.github/CONTRIBUTING.md`](./.github/CONTRIBUTING.md). Run this before pushing:

```bash
cd convert-core
cargo test --lib                 # 279 passed / 6 ignored (real-pack E2E needs AROM_REAL_PACK)
cargo test --test android_smoke  # 5 passed

cd ..
python tools/sync-legal-assets.py --check   # legal assets must match legal/ (since 2.5.0)

cd 2fa-android
SKIP_RUST_BUILD=true ./gradlew :app:compilePureDebugKotlin :app:compileNetDebugKotlin
SKIP_RUST_BUILD=true ./gradlew :app:assemblePureDebug :app:assembleNetDebug
```

When editing `legal/`: run `python tools/sync-legal-assets.py` to regenerate `assets/legal/{zh,en}/` and commit
them — **never edit those assets by hand**; substantive legal revisions also need `LEGAL_REVISION` (currently
`2026-12-20`) updated.
When touching motion / page transitions: use the `ui/theme/Motion.kt` tokens and `ui/motion/*` primitives
(`InkRevealHost` / `PageStagger` / `pressScale`) — never hard-code durations in screens; respect the three
"Interface animations" modes and the reduced-motion rules (`docs/motion-2.6.md`); do not add a third-party
animation library.
When touching page layout / visuals: use the four editorial type tiers and the `ui/components/Editorial.kt`
primitives, `StageBackdrop` and `BrandHeader(compact, trailing)`; 12dp cards, 20dp page margins, accent only as
anchors; never hard-code colors / sizes, and do not add a third-party UI library — see
[`docs/ui-2.7.md`](./docs/ui-2.7.md) for per-page layout.
When touching copy or labels on Home, OOBE, the legal reader or Settings: keep decorative kickers and group
headings Chinese — do not reintroduce English decoration such as `WORKBENCH / 01`, `ARCHIVE`, `PREFERENCES`,
`ONBOARDING`, `FLOW`, `LEGAL /`, `NEXT /` or `READY`; keep numbering, the stage block, three metrics, status
values, cards, the ruler and technical identifiers (`PURE` / `NET`, `core` version, `BUILD`); layout, motion and
interactions stay unchanged (see [`docs/news-2.9.0.md`](./docs/news-2.9.0.md)).
Updater changes must live only in the `app/src/net/` source set (`app/src/pure/` keeps a same-signature no-op
implementation), and both flavors must keep compiling; with flavors in place `assembleDebug` / `assembleRelease`
no longer exist — use the flavor tasks. Use English imperative conventional-commit messages
(e.g. `feat(ui): adopt Precision Geometry tokens`). `BUILD` and version bumps are explicit actions — never
auto-increment the build number.

### ⚖️ Legal

All six documents are readable in-app (Chinese / English, offline): **OOBE step 2** opens the EULA, privacy
policy and disclaimer; **Settings → 引导与法律 (Guide & Legal) → Legal information** first shows the
two-column **document library** (numbers / titles / summaries), and selecting a card opens the **paper reading
card** (Chinese/English switch, back to library, next document). The texts ship in the APK under
`assets/legal/{zh,en}/`, generated from `legal/` by `tools/sync-legal-assets.py`.

| File | Purpose |
|---|---|
| [LICENSE](./LICENSE) | MIT — source code and official build artifacts |
| [legal/en/EULA.md](./legal/en/EULA.md) | End-user notice; does **not** restrict MIT rights; OOBE confirmation and fixed output directory (§1 / §2) |
| [legal/en/DISCLAIMER.md](./legal/en/DISCLAIMER.md) | Disclaimer; not an official Mojang/Microsoft tool; fixed-directory risks |
| [legal/en/PRIVACY.md](./legal/en/PRIVACY.md) | Local-first privacy; pure has no network permission, net only checks for updates (no telemetry); OOBE / legal / interface-animation records on-device only |
| [legal/en/THIRD-PARTY-NOTICES.md](./legal/en/THIRD-PARTY-NOTICES.md) | Open-source notices (Rust / Kotlin / Compose / JNA …); self-developed OOBE / legal reader / motion / editorial primitives, no new dependencies |
| [legal/en/SECURITY.md](./legal/en/SECURITY.md) | Vulnerability reporting, supported versions (2.9.x / 2.8.x / 2.7.x / 2.6.x / 2.5.x and earlier), update integrity and security boundaries |
| [legal/en/CONTRIBUTING.md](./legal/en/CONTRIBUTING.md) | Contributing guide (includes OOBE / legal-asset / fixed-directory / motion / editorial / decorative-label rules) |

Chinese originals are in [`legal/`](./legal/). Full change history: [CHANGELOG.md](./CHANGELOG.md).

---

## License / 许可

[MIT](./LICENSE) © 2025–2026 2-Pyramid Studio
