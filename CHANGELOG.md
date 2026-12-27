## [Unreleased]

> 2.9.0 之后的改动记录在这里。发布前把相关条目移入对应版本段，并把 `[Unreleased]` 留在顶部。

## [2.9.0] - 2026-12-27（BUILD 29000）

> 本次主题：**全应用装饰标签清理**。首页移除 `WORKBENCH / 01`、`ARCHIVE / PREFERENCES` 英文眉题与英文品牌标语，
> 状态条 `OUTPUT / QUEUE / ENGINE` 改为「输出 / 队列 / 引擎」；OOBE 移除 `ONBOARDING` / `FLOW` 等装饰与英文步骤
> 小标并改为中文；法律阅读器去掉 `LEGAL LIBRARY` / `LEGAL /` / `NEXT /` 等英文前缀；设置分组标题与 `DIR` 等
> 局部英文标签中文化。**布局尺寸、动效、交互与全部功能不变；不改 Kotlin 逻辑 / UI 结构 / Rust 引擎**；引擎仍与
> 桌面 **2.207.0** 同源（28 目标 / 6 转换开关 / `2pyr-gen.json` 5 项）；无权限 / 依赖 / 联网 / 包名 / 仓库 / 签名 /
> 更新器变化；`LEGAL_REVISION` 保持 `2026-12-20`，**2.8.x 直接覆盖升级不重新弹 OOBE**。发版说明见
> `docs/news-2.9.0.md`。

### Changed

- **首页装饰标签清理**：移除墨色舞台块眉题 `WORKBENCH / 01`，改为纯数字 `01` 索引（`01` 编号保留）；移除历史 /
  设置快捷卡的 `ARCHIVE` / `PREFERENCES` 眉题（`02` / `03` 编号、图标、标题与描述不变）；品牌标语由英文改为
  「现代化通用多版本资源包转换器」，品牌 meta 去掉 `for Android ·` 前缀；状态条三列标签 `OUTPUT` / `QUEUE` /
  `ENGINE` 改为「输出 / 队列 / 引擎」。舞台块、三指标（28 目标 / 6 开关 / 0 上传·遥测）、胶囊 CTA、阶梯水印、
  状态条数值、快捷卡、标尺页脚、布局尺寸、按压与页面动效全部保留。
- **OOBE 装饰标签清理**：顶栏去掉 `ONBOARDING` 眉题，仅保留 `01 / 05` 步骤计数；步骤小标改为中文
  （「初次使用」「开始之前」「输出位置」「偏好」「完成」）；流程提示去掉 `FLOW` 眉题；目录卡 `DIR` 改为
  「目录」、`CURRENT / 当前目录` 改为「当前目录」；完成步去掉 `SUMMARY` / `READY` 英文装饰（横幅改为
  「开始使用」）；完成说明移除 `GUIDE & LEGAL` 英文括注。5 步结构、大编号 `01`–`05`、进度轨、2×2 能力卡、
  文档卡 / 确认卡、SAF 选择、命名 2 列卡、墨点与错峰动效、返回与法律必勾 / 固定目录必选逻辑全部保留。
- **法律阅读器装饰标签清理**：目录顶栏 `LEGAL / 文档库` →「文档库」，文档库 Hero `LEGAL LIBRARY` →「法律文档」；
  阅读顶栏与纸张阅读卡 `LEGAL / 0X` →「文档 0X」；错误卡 `LEGAL / ERROR` →「读取失败」；文末 `NEXT / 下一份`
  →「下一份」。目录 ↔ 阅读双模式、返回层级、语言切换、Markdown 排版、链接路由与加载 / 重试逻辑不变。
- **设置分组标题中文化**：`APPEARANCE` / `CONVERT` / `DATA` / `GUIDE & LEGAL` / `DEVELOPER` / `ABOUT` 改为
  「外观 / 转换 / 数据 / 引导与法律 / 开发者 / 关于」；设置行、开关、计数（6 开关）、摘要与交互不变。
- **保留与不变**：2.5.0 五步 OOBE / 法律阅读器 / 固定输出目录、2.6.0 全页面动效与「界面动画」三档、2.7.0 Editorial
  排版与视觉、2.8.0 引擎同步（Java 着色器原样保留、6 开关、`2pyr-gen.json` 5 项）全部保留；`PURE` / `NET`、
  `core` 版本、`BUILD` 等技术标识按既有约定保留；不改布局尺寸、动效时长、交互路径与任何功能。
- **法律（中英 12 份资产同步）**：`legal/CONTRIBUTING.md` 与 `legal/en/CONTRIBUTING.md` 版本线 → **2.9.0 / BUILD
  29000**、引擎仍桌面 **2.207.0**，并补 2.9.0 装饰标签 / 文案约定（中文小标、技术标识保留、不改布局 / 动效 /
  交互）；`legal/SECURITY.md` 与 `legal/en/SECURITY.md` 支持版本改为 **2.9.x / 2.8.x / 2.7.x / 2.6.x / 2.5.x
  及更早**；`EULA` / `PRIVACY` 保持 2.8.0 口径（转换选项 6 个开关、`2pyr-gen.json` 记录 5 个开关）与全部正文，
  `DISCLAIMER` / `THIRD-PARTY-NOTICES` 未改；**生效日期与 `LEGAL_REVISION` 保持 `2026-12-20`**（仅装饰标签清理与
  版本行更新，无新增采集、权限、联网或用户义务），2.8.x 升级**不重新弹 OOBE**；`assets/legal/{zh,en}/` 由
  `tools/sync-legal-assets.py` 重新生成。
- **版本 / 构建号**：`2.8.0` / BUILD `28000` → **`2.9.0` / BUILD `29000`**；`convert-core` crate `Cargo.toml` /
  `Cargo.lock` → 2.9.0、`build.rs` 默认 `BUILD_NUMBER` → 29000（仅版本串同步；引擎行为仍桌面 2.207.0，无 Rust
  逻辑改动；`2pyr-gen.json` 报告的生成器版本随之变为 2.9.0 / 29000）；包名 / 仓库 / 签名 / 更新器不变；2.3.x–2.8.x
  可直接覆盖升级；**2.8.0 的 net 更新器可发现 2.9.0**。
- **文档**：新增 `docs/news-2.9.0.md`；README（中英）、`docs/README.md`、`.github/CONTRIBUTING.md`、
  `.github/SECURITY.md` 更新当前版本 / 引擎 / 清理说明与法律版本引用；2.8.0 及更早发版说明与同步记录保留为
  历史记录。
- **验证**：`python tools/set_version.py --check --version Stable-2.9.0` → 6 项通过；`python
  tools/sync-legal-assets.py --check` → 12/12 一致（zh / en 各 6）；`git diff --check` 通过。2.9.0 清理改动在 PR #2
  中通过 `SKIP_RUST_BUILD=true ./gradlew.bat :app:compilePureDebugKotlin :app:compileNetDebugKotlin`；Rust 引擎未改，
  单测沿用 2.8.0 记录（`cargo test --lib` 279 passed / 6 ignored、`android_smoke` 5 passed，本版未重跑）。本机未
  构建 release APK、未真机验证；Release 资产由 `Stable-2.9.0` tag 触发的 CI 构建并附带 `.sha256`。

### Fixed

- 无（本版为纯装饰标签清理版本，未修复额外缺陷）。

## [2.8.0] - 2026-12-26（BUILD 28000）

> 本次主题：**同步桌面 2.207.0 引擎 —— 移除转换期着色器适配与删除**。转换页 / 设置里的「着色器适配」
> 「彻底删除 shaders」两个开关与相关任务全部删除，Java 转换**原样保留**包内 `shaders/` / `post_effect/`
> （不再改写或删除）；转换开关 8→6，`2pyr-gen.json` 记录 7→5；EULA / 隐私声明 / 安全策略与免责声明同步。
> 目标仍 **28**（27 Java + Bedrock），2.5 OOBE / 2.6 动效 / 2.7 排版均保留；包名 / 仓库 / 签名 / 更新器 /
> 权限 / 依赖 / 联网不变；`LEGAL_REVISION` 保持 `2026-12-20`，**2.7.x 直接覆盖升级不重新弹 OOBE**。
> 记录见 `docs/desktop-sync-2.207.md`；发版说明见 `docs/news-2.8.0.md`。

### Removed

- **转换期着色器适配与删除（引擎同步桌面 2.207.0）**：删除 `adapt_java_shaders` 任务与 `shader_adapt.rs`、
  `delete_shaders_folder` 任务与 `drop_shaders.rs`；移除 Bedrock 的 Java shader 结构转存
  （`bedrock_convert/shaders.rs`，j2b 不再复制 `.vsh` / `.fsh` 或生成 material stub）；任务元数据表
  94→93、`adapt_java_shaders` 从辅助表移除；版本图边保留但不再携带着色器任务。
- **两个转换开关**：UniFFI `ConvertOptions` 移除 `adapt_shaders` / `delete_shaders`（10→8 字段）；转换页与
  设置移除对应开关行、「彻底删除 shaders」二次确认与文案；危险项只剩「彻底删除 CIT」；旧的
  `SharedPreferences` 键（`adapt_shaders` / `delete_shaders`）不再读取，残留值被忽略。
- **`2pyr-gen.json` 两个记录项**：`GenOptions` 由 7 项减为 5 项（`fix_alpha_layers` / `convert_item_definitions` /
  `convert_cit` / `delete_cit` / `generate_content`）。

### Changed

- **Java 着色器原样保留**：转换器不再改写或删除 `shaders/` / `post_effect/`，目标版本兼容性由着色器自身
  决定；Bedrock 转换仍剥离 Java-only 目录。**默认产物相对 2.7.0 会变化**（带着色器的包不再被适配或删除，
  **属预期**）。
- **UI / 计数**：首页墨色舞台块与 OOBE 欢迎步的「转换开关」指标 8→6；OOBE 偏好步文案与设置页选项摘要去掉
  着色器项；2.5.0 OOBE / 法律阅读器、2.6.0 全页面动效与「界面动画」三档、2.7.0 Editorial 排版 / 视觉全部保留。
- **法律（中英 12 份资产同步）**：`legal/EULA.md`、`legal/PRIVACY.md` 及英文版把 `2pyr-gen.json` 的转换开关
  改为**五个**并更新列表；`legal/DISCLAIMER.md` 移除「着色器」作为改写对象、说明 Java 着色器不做版本适配；
  `legal/SECURITY.md` 支持版本改为 **2.8.x / 2.7.x / 2.6.x / 2.5.x / 2.4.x 及更早**、着色器表述改为文本
  处理且 Java 不再改写/删除、输入解析边界改引桌面 2.207.0；`legal/CONTRIBUTING.md` 版本线 → 2.8.0/28000、
  引擎 2.207.0、开关数 8→6、补「不做转换期着色器适配」约定与差分基线 2.207.0。
  **生效日期与 `LEGAL_REVISION` 保持 `2026-12-20`**（本次仅收窄记录项、无新增采集或义务；桌面 2.207.0
  同样只改开关数未改生效日期），2.7.x 升级**不重新弹 OOBE**；`assets/legal/{zh,en}/` 由
  `tools/sync-legal-assets.py` 重新生成。
- **未同步的桌面 2.207.0 内容**：`two-pyramid-core` 独立 crate、独立 CLI、C ABI / Python 绑定、Fast-Pack
  基准与桌面 CI / PR 模板为桌面专属（Android 已自带单 crate + UniFFI 桥与 `build.yml` / `release.yml`）；
  转换行为不受影响。
- **版本 / 构建号**：`2.7.0` / BUILD `27000` → `2.8.0` / BUILD `28000`；`convert-core` 2.8.0、`build.rs`
  默认 `BUILD_NUMBER` 28000（引擎同步桌面 2.207.0）；包名 / 仓库 / 签名 / 更新器不变；2.3.x–2.7.x 可直接
  覆盖升级；2.7.0 net 更新器可发现 2.8.0。
- **文档**：新增 `docs/news-2.8.0.md`、`docs/desktop-sync-2.207.md`；README 中英、AGENTS、`docs/README.md`
  更新版本 / 引擎 / 6 开关 / 2pyr-gen 5 项 / 着色器说明；2.7.0 及更早发版说明与同步记录保留为历史记录。
- **验证**：`cargo test --lib` **279 passed / 0 failed / 6 ignored**、`android_smoke` **5 passed**（2.7.0 为
  285 / 6；2.8.0 起含 shaders 原样保留与 `2pyr-gen` 5 项断言）；`cargo check --all-targets`、
  `cargo build --release --examples` 通过；`set_version.py --check` 6/6、`sync-legal-assets.py --check`
  12/12、`generate-android-brand.mjs --check` 一致；`.so` + binding 重建后 `:app:compilePureDebugKotlin` /
  `:app:compileNetDebugKotlin` 与 `:app:assemblePureDebug` / `:app:assembleNetDebug` 均 BUILD SUCCESSFUL
  （**release APK 未构建、无真机**；**2.207.0 host 差分 oracle 未重跑**）。详见 `docs/desktop-sync-2.207.md` §3。

### Fixed

- 无（本版为引擎同步 / 开关精简版本，未修复额外缺陷）。

## [2.7.0] - 2026-12-20（BUILD 27000）

> 本次主题：**首页 / OOBE / 法律阅读器 排版与视觉质感升级**（纯 UI 排版 / 视觉版本）。引入 Editorial Paper /
> Stage：全局 `StageBackdrop`（阶梯台地 + 细斜线 + 暗角）、4 档编辑字阶（`display` / `numeral` /
> `subheading` / `reading`）与 4 个层次色（`accentWash` / `accentWashStrong` / `accentLine` / `deco`）、
> Editorial 9 件基础件；首页重排（墨色舞台块 + 状态条 + 快捷卡 + 标尺页脚）、OOBE 重排（紧凑顶栏 + 大编号
> Hero + 2×2 能力卡 / 文档卡 / 目录卡 / 命名 2 列 / 完成步墨色横幅）、法律阅读器新增文档库目录 + 纸张阅读卡 +
> 14sp 长文排版。引擎 / 转换行为 / 权限 / 依赖 / 联网 / 设置项 / 包名 / 仓库 / 签名 / 更新器不变（仍桌面
> 2.206.0、28 目标 / 8 开关 / 2pyr-gen 7 项 / 285 引擎单测）；**法律正文不变**、`LEGAL_REVISION` 保持
> `2026-12-20`，**2.6.x 直接覆盖升级不重新弹 OOBE**。记录见 `docs/ui-2.7.md`。

### Added

- **Editorial 基础件与舞台背景**：`ui/components/Editorial.kt`（`Kicker` / `RulerLine` / `StairMark` /
  `CrosshairMark` / `IconTile` / `LabelTile` / `MetaChip` / `MetricTile` / `InkStage`）；`StageBackdrop.kt`
  （暖纸 + 7 级阶梯台地 + 细斜线 + 暗角；`deco` alpha ≤0.12）由 `MainActivity` 包裹全应用、`AppNavHost`
  法律覆盖层同样使用；`BrandHeader` 新增 `compact` / `trailing`（旧调用不变）。
- **新字阶与配色层次**：`AppText` + `display`（32/38 600）、`numeral`（34/36 600 tnum）、`subheading`
  （16/22 600）、`reading`（14/27 400）；`Paper.colors` + `accentWash` / `accentWashStrong` / `accentLine` /
  `deco`（浅 / 深两套）；既有 8 档正文体系不动。
- **首页重排**（`HomeScreen.kt`）：`BrandHeader` + `CrosshairMark`；弹性 `InkStage`（`WORKBENCH / 01`、
  `PURE|NET`、「开始转换」`display`、说明、三指标 28 / 8 / 0、胶囊 CTA + 箭头、阶梯水印、按压 0.985；高度
  <270dp 隐藏指标行）；实时状态条（`OUTPUT` 固定输出目录 / `QUEUE` 队列 / `ENGINE` 引擎 + core 版本）；
  快捷入口 `ARCHIVE`（历史条数）/ `PREFERENCES`；`RulerLine` 页脚。
- **OOBE 重排**（`OobeScreen.kt`）：`BrandHeader(compact, trailing = ONBOARDING + 01 / 05)`；每步大编号 Hero
  （`numeral` + `Kicker` + `display` 标题 + 说明 + `RulerLine`）；01 2×2 能力卡（28 目标 / 8 开关 / 本地处理 /
  pure·net）与版本 `MetaChip`；02 文档卡 + 强调色确认卡；03 目录卡 + 3 条规则行；04 命名预设 2 列卡；05
  摘要卡 + `InkStage` 完成横幅；主按钮 46dp；保留 5 步约束、回放、墨点、进度轨、错峰与返回逻辑。
- **法律阅读器**（`LegalScreen.kt` / `MarkdownText.kt` / `LegalDocs.kt`）：文档库目录（2 列 6 卡 + meta chips
  + 仓库链接）与阅读双模式；返回层级（目录 → 阅读 → 返回目录 / OOBE 入口直接关闭）；纸张阅读卡
  （`BrandPanel` + meta 带 + `RulerLine`）；Markdown 样式升级（H1 24/30 + 发丝线、H2 16/600、H3 14/600、
  正文 14/27、accent 列表 marker、引用 accent 竖线、表格表头浅色底（`surface3`）+ 发丝线、代码块等宽 12sp、
  `---` 标尺线）；`LegalDocs` + `descZh` / `descEn` / `desc(language)`、`next(doc)`（末尾 null）；解析器 /
  链接逻辑不变。

### Changed

- **全局视觉**：卡片圆角 8→12dp、页边距 20dp、间距 8/12/16/24dp 阶梯；强调色只做锚点 / 选中 / 舞台块；
  保持无投影、无蓝色、字重 ≤600。
- **法律版本行（正文不变）**：`legal/SECURITY` 支持版本 → **2.7.x / 2.6.x / 2.5.x / 2.4.x 及更早**；
  `legal/CONTRIBUTING` 版本线 → **2.7.0 / BUILD 27000** +「编辑排版与视觉（2.7.0 起）」约定；
  `.github/CONTRIBUTING.md`、`.github/SECURITY.md` 同步；`legal/` → `assets/legal/{zh,en}/` 由
  `tools/sync-legal-assets.py` 同步（12 份一致）；PRIVACY / EULA / DISCLAIMER / THIRD-PARTY 未改；
  `LEGAL_REVISION` 保持 `2026-12-20`。
- **版本 / 构建号**：`2.6.0` / BUILD `26000` → `2.7.0` / BUILD `27000`；`convert-core` 仅版本串 2.7.0/27000
  （引擎行为不变）；包名 / 仓库 / 签名 / 更新器不变，2.3.x–2.6.x 可覆盖升级；2.6.0 net 更新器可发现 2.7.0。
- **文档**：新增 `docs/ui-2.7.md`（审计 / 方向 / 令牌与基础件 / 逐页 / 不变量 / 边界 / 验证）、
  `docs/news-2.7.0.md`；README（中英）补视觉排版特性、升级、已知限制、项目树、编辑排版约定与法律表；
  `docs/README.md` 加条目。
- **验证**：`cargo test --lib` 285 passed / 6 ignored、`android_smoke` 6 passed（引擎未变；发布前复核）；
  `sync-legal-assets.py --check` 12/12；编译 / APK / 解析 harness / 差分由 verify-release 回填；无真机。

### Fixed

- 无（本版为 UI 排版 / 视觉版本，未改动既有行为）。

## [2.6.0] - 2026-12-20（BUILD 26000）

> 本次主题：**按桌面动效设计全页面动画**（纯动效 / UI 版本）。以桌面 `docs/motion-design.md` 为基准补齐：
> 主题 / 强调色 / OOBE 墨水揭示；全页面交叉淡入淡出 + 进出 blur + 内容错峰；弹窗 / 面板进退出；微交互；
> 新增设置「界面动画」（开启 / 跟随系统 / 关闭，默认跟随系统）。引擎 / 转换行为 / 权限 / 依赖 / 联网 /
> 包名 / 仓库 / 签名 / 更新器**均不变**（仍桌面 2.206.0、28 目标 / 8 开关 / 2pyr-gen 7 项 / 285 引擎单测）；
> `LEGAL_REVISION` 保持 `2026-12-20`，**2.5.x 直接覆盖升级不重新弹 OOBE**。记录见 `docs/motion-2.6.md`。

### Added

- **主题 / 强调色 / OOBE 墨水揭示**：`ui/motion/InkReveal.kt`（4 墨点：上 / 下边缘交替，x 6/38/72/94%，
  终点半径 165–205% ±18%，1080–1300ms，`cubic-bezier(.45,.05,.25,1)`；旧帧快照 + 逆遮罩）；`MainActivity`
  以 `AppStageKey(dark, colorHex, showOobe)` 包裹 `TwoFATheme`；抓帧失败 / 减少动效即时切换。
- **全页面动效**：`ui/motion/PageMotion.kt`（`PageTransitionFrame` 进出 blur 4px→0 / 0→10px、`PageStagger`
  错峰 460/42/40/22、`LocalPageMotion` 方向与 epoch）；`AppNavHost` 交叉淡入淡出 240/260、减少动效 `None`；
  首页 / 转换 / 历史 / 设置逐页错峰与首屏列表入场；法律阅读器覆盖层右滑 280ms / 淡出 200ms。
- **弹窗 / 面板进退出**：`BrandDialog` / `BrandSheet` 主 340ms spring（scale .92→1 + Y 14→0）/ 退 160ms
  ease-in→0.98、快捷 260/120、遮罩 200/160；footer `dismiss(after)`，确认动作延后到退场完成。
- **微交互**：`Modifier.pressScale`（主 0.98 / 图标 0.92；按下 90ms / 松开 150ms）；`SegmentedControl` 颜色
  150ms；主 CTA / 导航块 / 图标钮 / 弹窗按钮按压；`pressScale` / 加载 / 进度在减少动效下保留。
- **设置「界面动画」**：设置 → 外观新增 **界面动画**（**开启 / 跟随系统 / 关闭**，默认**跟随系统**；
  `MotionMode{ON,SYSTEM,OFF}`、`SettingsRepository.motionMode` / `setMotionMode`、key `motion_mode`），与既有
  「动画速率」（慢 / 标准 / 快）并存；`Theme` 注入 `reducedMotion`；`ON_RESUME` 重读系统偏好。
- **OOBE / 法律阅读器动效**：OOBE 整屏墨点步骤切换、5 段进度线 380ms ease-out 填充、步骤内容 460ms/10px
  错峰；法律阅读器文档 / 语言切换 200ms fade + 6dp、chip 150ms；业务逻辑（法律必勾、目录必选、回放、
  `completeOnboarding`、返回键）不变。

### Changed

- **动效令牌**：`ui/theme/Motion.kt` 补桌面页面级表——正常 240/260、blur 10/4/160、错峰 460/42/40/22；
  慢 340/360、620/62/30/30px、200；快 180/200、320/26/0/14px、100；弹窗 340/160（快捷 260/120）、
  toast 280/180、墨点 1080–1300、`pressScale` 0.98、`inkEase`；`pageSpec` / `staggerSpec` /
  `effectiveReduced` / `rememberReducedMotion` / `rememberEffectiveReduced`。
- **减少动效三档**：`MotionMode`（用户）→ 系统 animator scale /「移除动画」→ `MotionTokens.reduced`；
  装饰移除、状态反馈保留、空间变化瞬时 + 短 opacity 交叉（详见 `docs/motion-2.6.md` §7）。
- **法律文本小改（非实质）**：PRIVACY 中英 §2.2「设置」行补「界面动画模式（开启 / 跟随系统 / 关闭）与动画
  速率（慢 / 标准 / 快）」，并说明仅存本机、无新增采集 / 权限 / 联网；SECURITY 中英支持版本改为
  **当前 2.6.x / 上一版本 2.5.x / 2.4.x 及更早建议升级**；CONTRIBUTING 中英补动效 / 减少动效约定与版本线
  2.6.0/26000；`legal/` → `assets/legal/{zh,en}/` 由 `tools/sync-legal-assets.py` 同步（12 份一致）。
  **`LEGAL_REVISION` 保持 `2026-12-20`**、EULA / PRIVACY / DISCLAIMER 生效日期不变，升级不重新弹 OOBE。
- **版本 / 构建号**：`2.5.0` / BUILD `25000` → `2.6.0` / BUILD `26000`；`convert-core` 仅版本串 2.6.0/26000
  （引擎行为不变）；包名 / 仓库 / 签名 / 更新器不变，2.3.x–2.5.x 可覆盖升级；2.5.0 net 更新器可发现 2.6.0。
- **文档**：新增 `docs/motion-2.6.md`（桌面→Android 映射、令牌表、逐页落点、三档减少动效、边界、验证）、
  `docs/news-2.6.0.md`；README（中英）补界面动画三档与动效说明 / 文档树 / 已知限制；`docs/README.md` 加条目。
- **验证**：`cargo test --lib` 285 passed / 6 ignored、`android_smoke` 6 passed（引擎未变；发布前复核）；
  `sync-legal-assets.py --check` 12/12；Kotlin 编译 / APK / 动效 harness 由 verify-release 回填；无真机。

### Fixed

- 无（本版为动效 / UI 版本，未改动既有行为）。

## [2.5.0] - 2026-12-20（BUILD 25000）

> 本次主题：**OOBE + 配套法律 + 仅固定输出目录**。新增 5 步首次启动引导（欢迎 / 使用须知与法律确认 /
> 固定输出目录 / 偏好 / 完成）；6 份法律文件（中 / 英）随 APK 打包、App 内可读，必须显式勾选确认已阅读。
> **行为变更**：删除「跟随源文件」输出模式，转换产物只写入用户选定的**一个固定 SAF 输出目录**
> （持久授权），不写回源包目录；旧用户升级后会看到一次 OOBE（设置 / 历史保留）。
> 引擎仍与桌面 2.206.0 同源、行为不变（28 目标 / 8 开关 / 2pyr-gen 7 项 / 285 引擎单测）；包名 / 仓库 /
> 签名 / 更新器不变，2.3.x / 2.4.x 可直接覆盖升级。本版是普通 `Stable-` 更新（不是强制更新）。

### Added

- **首次启动引导（OOBE，5 步）**：`OobeScreen`（欢迎 → 使用须知与法律确认 → 固定输出目录 → 偏好 →
  完成）；顶部品牌 + `01 / 05` 计数、底部上一步 / 下一步；法律确认与固定目录不可跳过；系统返回按
  阅读器 → 上一步 → 退出（回放则回设置）处理。首次安装、升级到 2.5.0、法律实质修订后显示；老用户
  升级也显示一次（设置 / 历史保留）；「设置 → 引导与法律（GUIDE & LEGAL）→ 重新查看使用引导」可回放
  （不重置设置 / 历史 / 接受记录）。
- **法律确认（仅本机）**：OOBE 第 2 步勾选「我已阅读并同意」；接受记录 `onboarding_completed` /
  `legal_accepted_version`（`2026-12-20`）/ `legal_accepted_at` 仅存本机 `SharedPreferences`，不上传、
  不联网；不同意可退出 / 卸载、无法继续使用；勾选不构成 MIT 之外的许可条件。
- **App 内法律阅读器**：`LegalScreen` + 自研 `MarkdownText`（零依赖轻量 Markdown → Compose：标题 /
  粗体 / 行内代码 / 链接 / 列表 / 引用 / 表格 / 代码块 / 分隔线）；6 份法律全文
  （`assets/legal/{zh,en}/`：EULA / PRIVACY / DISCLAIMER / THIRD-PARTY-NOTICES / SECURITY /
  CONTRIBUTING），中文 / English 切换；入口：OOBE 第 2 步（EULA / PRIVACY / DISCLAIMER 三份全文）、
  设置 → 引导与法律（GUIDE & LEGAL）→ 法律信息（阅读器共 6 份）；相对链接在应用内切换，
  仓库文件跳 GitHub，http(s) 走浏览器。
- **法律资产同步工具**：`tools/sync-legal-assets.py`（`legal/*.md` → `assets/legal/zh/`、
  `legal/en/*.md` → `assets/legal/en/`；写 LF、幂等；`--check` 校验漂移 / 缺失 / 多余，exit 1）；
  12 份资产已生成（随本次改动入库）；CI / 本地 PR 检查纳入 `--check`。

### Changed

- **仅固定输出目录（行为变更）**：删除 `OutputMode` 与「跟随源文件」输出模式；所有产物只写入用户在
  OOBE / 设置中选定的**固定 SAF 目录**（树 URI + 持久授权）；应用不写回源包目录、不修改 / 删除源包；
  未设置 / 授权撤销 / 目录失效时阻止转换并提示重选，服务端二次校验、不静默回退；固定目录内同名文件由
  系统接口追加 `(1)` / `(2)`。旧 `FIXED` + 可用 SAF 目录在 OOBE 预填；旧 `FOLLOW` / 空值 / 旧文件系统
  路径 / 失效授权需重选。设置页输出区改为「固定输出目录 + 选择 / 更换」。
- **法律文本更新（中英 6 份）**：EULA 新增 §1 OOBE 与法律确认、§2 固定输出目录（原 §1–§8 顺延为
  §3–§10，内部引用同步）；PRIVACY 更新文件访问、本机存储表（OOBE / 法律记录、固定目录、SAF 授权 /
  撤销）、法律全文随包、权利与变更；DISCLAIMER 补固定目录 / 失败风险 / OOBE 确认；SECURITY 支持版本
  改为 **2.5.x / 2.4.x / 2.3.x 及更早**、最小权限描述、OOBE 仅本机与未真机边界；CONTRIBUTING 增 OOBE /
  法律资产 / 固定目录规则与 `--check`、版本 2.5.0/25000；THIRD-PARTY 注明 OOBE / 法律阅读器自研，
  无 WebView / 无第三方 Markdown 库、零新增依赖。
- **版本 / 构建号推进**：`2.4.0` / BUILD `24000` → `2.5.0` / BUILD `25000`（`tools/set_version.py --set`
  同步 `BUILD`、`versionName`、README 徽章）；引擎 `convert-core` 仅版本串升到 2.5.0/25000（行为不变）。
- **文档**：README（中英）首次启动 / 法律信息 / 固定输出目录 / 升级迁移 / 构建检查（news 路径与
  `docs/oobe-2.5.md` 索引）；`docs/README.md` 加 2.5.0 条目；legal 资产与仓库 `legal/` 由 `--check` 保持同步。
- **验证**：`cargo test --lib` 285 passed / 6 ignored、`android_smoke` 6 passed（引擎行为未变；发布前
  复核）；`sync-legal-assets.py --check` 通过；OOBE / SAF / 固定输出目录未真机全量验证。

### Fixed

- **移除「跟随源文件」输出路径**：修复旧 `ZipQueueService` 在 SAF 复制失败时静默回退 staging 路径、以及
  用户可能无意把产物写进源包目录的隐患；写入失败现在明确失败并保留原因（不暴露 staging 路径）。
- **App 内法律入口此前缺失**：6 份全文随包 + OOBE / 设置入口；法律实质修订后可重新确认。

## [2.4.0] - 2026-12-20（BUILD 24000）

> 本次主题：**Java 26.4–26.4.1 + 可选内容生成 + 生成器保护作者贴图 + CIT 增强**。转换内核同步到桌面
> **2.206.0**（2.204.0 → 2.206.0）：新增合并目标 **`26.4-26.4.1`**（`pack_format` 104，Android 共
> **28** 个目标）；转换页新增第 **8** 个开关「内容生成（可选）」（`generate_content`，默认开；
> `2pyr-gen.json` 记录**七个**转换开关）；近似内容生成器不再覆盖作者已有目标贴图；物品定义 / CIT 迁移
> 改为静态补入（不再只依赖版本边）；CIT 支持 `damage=` 条件与弩多状态贴图（默认仍关）；风弹贴图不再
> 生成。项目文档同时扁平化到 `docs/`（发版说明改 `docs/news-<版本>.md`）。
>
> **本版无破坏性变更**：包名（`com.two.pyramid.converter`）、仓库
> （`2-Pyramid-Studio/2-Pyramid-For-Android`）、签名与更新器行为（仅 net、仅手动）均与 2.3.0 相同；
> **2.3.x 可直接覆盖升级到 2.4.0**。本版是普通 `Stable-` 更新（不是强制更新）。

### Added

- **Java 26.4–26.4.1 目标（`pack_format` 104）**：26.4 / 26.4.1 合并为一个目标（`26.3` 从「最新」改为
  「稳定」）；`pack.mcmeta` 写 `min_format: [104,0]` / `max_format: [104,0]`；转换图新增 `97 ↔ 104`；
  Bedrock 中间态 97 → **104**；26.4 着色器表更新（`blit_depth`→`blit_depth_bounds`、`screenquad`→
  `screentriangle` 等；旧目标表不变）；Android 目标共 **28 个**（27 Java + Bedrock）。
  - 参考数据 `legacy-defaults.json` 重新生成：28 个官方客户端 jar / 24 个目标档位，`target_missing[104]`
    为 799 models / 96 blockstates；`hasKnownIssue` 仍只针对 26.3（26.4 不警示）。
- **可选内容生成（第 8 个开关，`generate_content`）**：转换页「内容生成（可选）」（默认**开**，位于
  「彻底删除 shaders」与「物品定义升级」之间）。关闭后计划阶段过滤 Architect 的 `generate_*` 内容生成器；
  物品定义 / CIT 迁移各有独立开关、不受影响；设置持久化；`2pyr-gen.json` 的 `options` 新增第 7 项
  `generate_content`（共七个开关：图层修复、着色器适配、彻底删除 shaders、物品定义升级、OptiFine CIT
  转换、彻底删除 CIT、内容生成）。
- **CIT 伤害条件**：`damage=0` / `damage=0-10` 等绝对值 / 绝对区间转为 1.21.5+ 的
  `condition(component, predicate=minecraft:damage)`；百分比、`damageMask`、断档列表仍跳过并记录。
- **CIT 弩多状态贴图**：按原版弩链重建 `crossbow_standby` / `pulling_0..2` / `arrow` / `firework`，
  区分 1.21.4 与 1.21.7+ 结构；55 / 63 两档继续跳过；**CIT 转换默认仍关闭**。
- **包分析器支持 `min_format` / `max_format`**（引擎层；Android 无分析页，不暴露 UI）。

### Changed

- **转换内核从桌面 2.204.0 → 2.206.0**：同步 `arom/` / `natives/` / `pack/` / `bedrock_convert/` /
  `gen_metadata.rs` 等；Android 适配层（进度埋点、`ConversionOutcome`、Bedrock 源报 1000）保留。
  **默认产物相对 2.3.0 会变化**：26.4 目标、生成器保护、内容生成开关、CIT 增强（桌面 2.206.0 预期行为）；
  26.4 霜冻系新增内容暂无近似贴图任务（缺的由目标版本原版资源补齐）。
- **风弹贴图不再生成**：`generate_tricky_trials_breeze` 不再生成 `item/wind_charge.png` 与
  `entity/projectiles/wind_charge.png`；反向任务不再删除这两路径；`wind_charged` 图标照旧。
- **文档扁平化（对齐桌面 2.206.0）**：发版说明从旧的 `compose/releases/` 子目录移到 `docs/`，
  命名为 `docs/news-<版本>.md`（2.1.0–2.3.0 已迁移）；`brand/README.md` → `docs/brand.md`（内部链接改为
  `../brand/...`）；新增 `docs/README.md` 索引；`tools/set_version.py` 的发版说明目录改为 `docs/`；
  README / CHANGELOG / legal / `.github/CONTRIBUTING.md` / 桌面设计文档引用同步（桌面设计文档改引
  `docs/design-style.md`、`docs/motion-design.md`、`docs/dialog-spec.md`）。
- **版本 / 构建号推进**：`2.3.0` / BUILD `23000` → `2.4.0` / BUILD `24000`
  （`tools/set_version.py --set` 同步 `BUILD`、`versionName`、README 徽章）。
- **README / legal 事实更新**：README（中英）目标 28 / 开关 8 / `2pyr-gen` 七项 / 引擎 2.206.0 / 新能力与
  限制 / 文档树；legal EULA、PRIVACY 的 `2pyr-gen` 开关由六→七个（含内容生成），CONTRIBUTING 七→八个、
  引擎 2.206.0、发版说明路径；SECURITY 引擎版本。
- **验证**：`cargo test --lib` **285 passed / 0 failed / 6 ignored**（2.3.0 为 261；发布前由 Lead 复核）；
  `cargo test --test android_smoke` **6 passed**；host 差分（2.206.0 oracle）与 APK 构建/体积/哈希由
  Lead / verify-release 记录在 `docs/desktop-sync-2.206.md`。

### Fixed

- **生成器不再覆盖作者已有贴图**：Architect 近似生成器改为逐目标检查；已有目标图片与 `.mcmeta` 一起
  跳过并计入 `skipped`，缺失目标继续生成（覆盖熔炉、船、锻造台、鱼桶、弩、药箭、雪桶、铜/下界合金、
  木板、滞留药水、潜影盒界面；`generate_boat` 额外保护已有船变体与 `spruce_boat.png`）。
- **目标内容迁移不再只依赖版本边**：`generate_item_definitions` / `generate_cit_item_definitions` 由
  源/目标版本 + 用户开关静态补入计划；源包已越过 `42→46` / `46→55` 但仍有旧 overrides / CIT 时也会
  处理（无输入则快速跳过）；关闭开关或「彻底删除 CIT」保持原行为。
- **包分析器**：遇到 1.21.9+ 的 `min_format` / `max_format` 不再显示格式未知（引擎层修复）。

## [2.3.0] - 2026-11-29（BUILD 23000）

> 本次主题：**可选更新 + 双构建**。每次发布由同一份代码产出两个 APK：**pure（纯净版）**保持完全离线
> （无 `INTERNET` 权限、编译期不含 updater 代码）；**net（网络版）**额外提供一个**可选、仅手动**的
> 更新组件（GitHub Releases 检查 → HTTPS 下载 → SHA-256 校验 → 系统安装器由用户确认）。
> 两个构建功能一致、`applicationId` / `versionCode` / 签名相同，可互相覆盖安装。
> 本版**没有转换引擎或转换行为改动**（转换能力与 2.2.0 相同），是普通 `Stable-` 更新。
>
> **注意（破坏性变更）**：本版包名改为 `com.two.pyramid.converter`，与旧版 `com.twopyramid.twofa`
> 是两个不同应用，**2.2.0 不能覆盖升级到 2.3.0**；同时 Android 仓库已迁移到
> `2-Pyramid-Studio/2-Pyramid-For-Android`。详见下方 Breaking。

### Breaking

- **包名（`applicationId` / `namespace` / Kotlin package）改为 `com.two.pyramid.converter`**（旧
  `com.twopyramid.twofa`）。Android 将不同包名视为**两个不同应用**：**旧版 2.2.0 不能覆盖升级到
  2.3.0**；两者可以共存，要干净切换请先卸载旧版再安装 2.3.0（旧版的设置与转换历史**不会继承**，
  需重新设置）。2.3.0 自身的 pure / net 之间仍可互相覆盖安装（同包名、同签名）。
- **更新源切换到新仓库**：**2.3.0 起** net 构建的更新器检查
  `2-Pyramid-Studio/2-Pyramid-For-Android` 的 GitHub Releases；2.2.0 及更早没有更新器，不参与
  应用内更新。
- **Android 仓库迁移**：README / legal / `.github` 与发版说明中指向 **Android 自身仓库**的 URL 已
  全部更新为 `2-Pyramid-Studio/2-Pyramid-For-Android`；桌面仓库链接保持
  `2-Pyramid-Studio/2-Pyramid`。

### Added

- **pure / net 双构建（product flavor，dimension `distribution`）**：
  - **pure**：与 2.2.0 行为一致，Manifest **不声明 `INTERNET`**，updater 仅保留同签名空实现
    （`src/pure`），编译产物不含任何更新/网络代码；
  - **net**：额外声明 `INTERNET` 与 `REQUEST_INSTALL_PACKAGES`，带更新组件与
    `FileProvider`（authority `${applicationId}.updater`，仅 `cacheDir/updates`）；
  - 两者共用 `applicationId`、`versionCode`（仓库根 `BUILD`）、`versionName` 与 debug keystore 签名，
    因此可互相覆盖安装；pure ↔ net 切换同样覆盖安装，设置与转换历史保留；
  - 设置 → 关于显示版本类型（**纯净版 (pure)** / **网络版 (net)**）；
  - 本地验证：`assemblePureDebug` / `assembleNetDebug` 均 BUILD SUCCESSFUL；`aapt2` 确认 pure **无**
    `INTERNET` / `REQUEST_INSTALL_PACKAGES`、net **有**；两 APK 同 `applicationId` / `versionCode` /
    apksigner 证书 → 可互相覆盖安装；pure 产物无 updater 实现类 / `FileProvider` / updater 资源。
- **可选更新组件（仅 net）**：设置 → 关于 →「检查更新」（复用既有 `SettingRow` / `BrandDialog` /
  `Paper` 令牌，无写死颜色）。行为：
  - 仅**手动触发**：不自动检查、不后台检查、不静默下载、不自动安装；关闭对话框即停止；
  - 检查 GitHub Releases `latest`（`api.github.com`，仓库
    `2-Pyramid-Studio/2-Pyramid-For-Android`；2.3.0 起更新器只面向新仓库，2.2.0 及更早没有更新器），
    剥离 tag 渠道前缀后做数字版本比较；`latest` 不含 prerelease，故只推送 **Stable / Safe** 渠道；
  - 选择资产 `2-Pyramid-Android-<版本>-net.apk` + 同名 `.sha256`（缺失则明确报错，不静默降级）；
  - 经 **HTTPS** 下载（跟随 302、15s 超时、带 User-Agent）到 `cacheDir/updates/` 并回调进度；
  - 读取 Release `.sha256` 后在**本地重新计算 SHA-256 并比对**，不匹配立即删除并报错，
    **没有「跳过校验」入口**；
  - 校验通过后通过 `FileProvider` 交给 **Android 系统安装器**，由用户确认安装；未授予
    「安装未知应用」时用 `canRequestPackageInstalls()` 检测并引导到 `ACTION_MANAGE_UNKNOWN_APP_SOURCES`；
  - 全部 suspend + `Dispatchers.IO`，JSON 解析用 Android 自带 `org.json`，**不新增运行时依赖**。
- **发版说明**：[`docs/news-2.3.0.md`](docs/news-2.3.0.md)（Release 正文）。

### Changed

- **Release 资产改为双 APK**：`2-Pyramid-Android-<版本>-pure.apk` 与
  `2-Pyramid-Android-<版本>-net.apk`，各自附带同名 `.apk.sha256`（每版共 4 个资产）；
  Release 正文同时列出两个 APK 的 CI 实际 SHA-256（updater 的 `.sha256` 校验以此为准）。
  日常 PR / main 验证同时构建 `pure` 与 `net` 两个 debug 变体。
- **文档 / 法务同步双构建事实**：README（中英）新增 pure / net 差异表、下载选择、互相覆盖安装与
  net 更新说明；`legal/PRIVACY.md` 披露 net 的网络行为（仅 `api.github.com` 检查 +
  `github.com` / `objects.githubusercontent.com` 下载；无遥测、不上传用户数据；pure 无 `INTERNET`）；
  `legal/SECURITY.md` 补更新完整性（HTTPS + Release `.sha256` 本地重算 + 系统安装器用户确认；
  无跳过校验入口）；`EULA` / `DISCLAIMER` / `THIRD-PARTY-NOTICES` 补可选网络构建说明。
- **版本 / 构建号推进**：`2.2.0` / BUILD `22000` → `2.3.0` / BUILD `23000`
  （`tools/set_version.py --set` 同步 `BUILD`、`versionName`、README 徽章）。
- **CI 构建命令改为 flavor 任务**：`assemblePureDebug` / `assembleNetDebug` /
  `assemblePureRelease` / `assembleNetRelease`（带 flavor 后 `assembleDebug` / `assembleRelease`
  不再存在）；updater 代码只允许放在 `app/src/net` 源集。

## [2.2.0] - 2026-11-28（BUILD 22000）

> 本次主题：**老包升级质量 + 纹理自愈**。转换内核同步到桌面 **2.204.0**：1.9–1.12 的旧包升级到
> 1.13+ 时，包里未修改的旧原版模型 / 方块状态会让位给目标版本自己的资源；转换期新增纹理自检
> （JPEG 伪装 PNG、旧包假透明背景自动修复，「图层修复」开关从死开关变回真实实现）；ZIP 改用最高
> 压缩级别。同时把文档里指向桌面仓库的链接迁到新组织 `2-Pyramid-Studio`。
>
> 版本号说明：沿用 Android 独立版本线，桌面 2.204.0 的功能更新对应 Android **2.2.0 / BUILD 22000**
> （普通 `Stable-` 更新，不是强制更新）。**相对 2.1.0 的产物变化属预期**：纹理自检与旧模型停用默认
> 开启、ZIP 容器压缩字节不同；「图层修复」默认关闭，不开启时产物逐字节不变。

### Added

- **桌面 2.204.0 内核同步（旧包升级质量）**：新增原生任务 `drop_unmodified_legacy_models`：来源
  `pack_format` 2/3（1.9–1.12）→ 目标 ≥4（1.13+）时，用「规范化 JSON 的 SHA-256」识别包里
  **未修改的旧原版** `models/`、`blockstates/` 并在产物中停用，让目标版本加载自己的原生资源；
  作者改过的文件、解析失败的文件、以及目标原生没有替代的路径保留并记日志。修复典型症状：
  紫黑方块、方块几何错乱、手持物品大小/角度异常。
  - 参考数据 `legacy-defaults.json` 随引擎源码提交：只有**包根相对路径**与**规范化 JSON 的 SHA-256**
    （以及来源 jar 的版本 / SHA-256 / 字节数等来源元信息），**不含任何官方资源**；覆盖 legacy 2/3 的
    模型 / 方块状态指纹与 23 个 Java 目标档位的 `target_missing`。生成脚本 `tools/gen-mc-reference.py`
    在桌面主仓库，Android 只消费生成物（见 legal）。
  - 边界：只覆盖来源 `pack_format` 2/3 → 目标 ≥4，并且依赖源包**自称**的 `pack_format`（填错时任务
    no-op，与桌面一致）；将来新增 Java 目标格式需重新生成参考数据。
- **转换期纹理自检（默认自动，无需开关）**：管线新增两个原生任务，只改 PNG 字节、不动其它条目：
  - `fix_mislabeled_textures`（始终执行）：内容是 JPEG（magic `FF D8 FF`）却命名为 `.png` 的贴图，
    解码后重编码为真 PNG；正常 PNG 逐字节不变。
  - `fix_item_transparency`（源 `pack_format` ≤1 且目标 ≥2 时注入）：清理「大面积、触边、alpha=1–2」
    的假透明背景（alpha 置 0），避免 1.9+ 物品侧面沿假矩形生成；阈值保守，不误删手绘半透明边缘。
  - 注意：假透明清理依据包**自称**的 `pack_format` 触发；格式号填错、内容其实是新版的包，建议转换前
    先把版本号改对。
- **转换页「图层修复」开关（共 7 个开关）**：`ConvertScreen` 的转换选项区在「着色器适配」之后新增
  `ConversionSwitchRow`（`Texts.fixAlphaLayersLabel` / `fixAlphaLayersHint`），接
  `SettingsRepository.setFixAlphaLayers`；默认关，开启才改写 PNG 像素，关闭时产物逐字节不变。
  开关状态会写入 `2pyr-gen.json` 的 `options.fix_alpha_layers`（此前恒为 `false`）。
- **ZIP 输出最高压缩级别**：Java 目标产物对 Deflated 条目使用 `compression_level(9)`；条目内容不变，
  容器压缩字节因此与 2.1.0 不同、体积略降（桌面同内容语料实测 41,311 → 39,730 B / −3.83%）。
- **参考数据合规披露**：`legal/THIRD-PARTY-NOTICES.md` 与英文版补「参考数据（从官方客户端重新生成）」
  段：Android 只提交路径 + 规范化 JSON 的 SHA-256、不含官方资源、生成器在桌面主仓库、客户端 jar 缓存
  不随 APK 分发；Mojang 资源权利不变。
- **发版说明**：[`docs/news-2.2.0.md`](docs/news-2.2.0.md)（Release 正文）。

### Changed

- **转换内核从桌面 2.203.0 → 2.204.0**：按目录级 diff 同步 `arom/` / `natives/` / `pack/` /
  `bedrock_convert/` / `native_run.rs` / `task_registry.rs`；Android 专属适配层（runtime / logger /
  image_utils / commands / progress）保持薄层，`grep -ri tauri convert-core/src` 仍为空。
  **默认产物相对 2.1.0 会变**：纹理自检与旧模型停用默认开启（桌面 2.204.0 的预期行为，不是回归）。
- **桌面仓库地址迁移**：README / legal 中指向**桌面仓库**的链接从 `realLivedInCorner/2-Pyramid` 改为
  `2-Pyramid-Studio/2-Pyramid`。**Android 仓库自身当时仍在旧组织地址**（组织迁移需管理员权限，本次未执行，自身链接保持不变）；2.3.0 起 Android 仓库也已迁移到 `2-Pyramid-Studio`。
- **Android 保持 zip-only 输出**：桌面 2.204.0 的文件夹输出（`--folder`）在 Android 不暴露 —— 通过
  SAF 交付单个 zip 是既定产品路径，目录物化/清空语义与桌面「不覆盖已有目录」的契约不一致，强行做会
  引入误删风险；CLI `--versions` 在 Android 无 CLI 亦不适用。该边界已写入 README 与发版说明。
- **版本 / 构建号推进**：`2.1.0` / BUILD `21000` → `2.2.0` / BUILD `22000`
  （`tools/set_version.py --set` 同步 `BUILD`、`versionName`、README 徽章）。
- **README / legal 事实更新**：README（中英）补自动纹理自愈、旧原版模型停用、ZIP 最高压缩、图层修复
  开关与对应限制；legal 中「与桌面 2.203.0 同源」等现行事实更新为 2.204.0，贡献指南里的开关数量改为
  七个。

### Fixed

- **「图层修复」开关从空开关变为真实实现**：此前只有 bool 透传、没有任何任务实现或派发；本版引擎
  恢复历史 9 条像素规则（zero-alpha RGB、半透明亮度/饱和度、不透明边缘邻域修正等），仅在用户开启
  开关时注入计划。默认关 → 默认产物逐字节不变；开关打开时按历史规则改写 PNG 像素。

## [2.1.0] - 2026-11-14（BUILD 21000）

> 本次主题：**内核换代 + 界面重做**。转换内核从桌面 2.1.x 时代的 pre-M3 实现整体替换为桌面
> **2.203.0 的 M3 / A-ROM 引擎**（约 3 万行 Rust，算法零重写），转换能力第一次与桌面版对齐；
> 界面按 **Precision Geometry** 设计语言重做（暖纸墨令牌、无投影、统一弹窗壳、可选强调色）。
> 本版同时把仓库层规范（BUILD / legal / 发布流程 / README）对齐桌面主仓库。
>
> 版本号说明：minor 从 2.0 提到 2.1，因为在 Android 侧这是一次**内核世代更替**，沿用 2.0.x
> 会让它看起来像一次普通的功能增量。转换器行为以桌面 2.203.0 为准，产物差异（例如 GUI 按钮
> sprite 描边修复）属预期。

### Added

- **桌面 2.203.0 M3 / A-ROM 引擎整体同步**：对象模型（`Pack` / `Tx` / `Layer` / 视图 / 序列化 / 限额）、
  BFS 调度与版本边、46 个原生任务、生产编排、Bedrock 互转、`2pyr-gen.json` 生成、结构分析与产物差分
  全部与桌面同源；Android 只保留一层薄适配（运行时路径、日志宏、进度、UniFFI facade）。
  - **Java 26.3（`pack_format` 97）成为新目标**：Java 目标 26 个版本区间 + Bedrock（实验性）= 27 项；
    `pack.mcmeta` 目标 ≥69 只写 `min_format`/`max_format`（26.3 为 `[97,0]`–`[97,1]`），保留
    `overlays` / `filter` 顶层字段；Bedrock 中间态同步升到 97。
  - **1.21.4+ 物品模型定义生成**（`generate_item_definitions`，版本边 `(42,46)`）：把旧包
    `models/item/*.json` 的 `overrides` + `CustomModelData` 迁成 `assets/<ns>/items/<name>.json`。
    不做这一步，旧包转新版本后自定义外观会**静默消失**（无报错、无警告）。参考数据来自官方客户端
    jar 提取，不是手抄。
  - **OptiFine CIT 迁移**（`generate_cit_item_definitions`，版本边 `(46,55)`）：`optifine/cit/**`
    与 `mcpatcher/cit/**` 的规则转成物品定义里的分支，支持 CMD、附魔名 + 等级（目标 ≥ 1.21.5）、
    `hand=` 显示上下文与弓的多状态贴图；翻不了的条件如实跳过并记录（把精确条件放宽成近似条件比
    不转换更糟）。**默认关闭**，见 Changed。
  - **`2pyr-gen.json` 转换参数记录**（默认开、仅 Java 目标）：产物包根目录写入生成器名/版本/BUILD、
    源与目标 `pack_format`、本次六个开关与 UTC 时间；**不含**路径、用户名、机器名、IP 等个人信息，
    Minecraft 客户端不读取，删除不影响包的使用。转换选项可关闭，`legal/EULA.md` 与
    `legal/PRIVACY.md`（中英）已披露。
  - **`skipped` / `notes` 上报**：桌面只写日志，Android 升级为 facade 返回值字段，结果页可见。
  - **M3 性能与 IO**：Java 目标产物直接序列化成 zip（不再先物化到临时目录再重新打包）、解压并行化、
    图片解码与条目表缓存、后台清理三档；debug 口径纯转换从 6.01s 降到 3.55s（桌面实测口径）。
- **转换选项（Compose 侧）**：六个暴露开关 `adapt_shaders` / `delete_shaders` /
  `convert_item_definitions` / `convert_cit` / `delete_cit` / `write_gen_metadata`，外加输出命名
  模板预设（`[Ver][Name]` / `[Ver][Time]` / `[Name]` / 自定义）与「恢复默认」；默认值严格对齐桌面。
  破坏性开关（删 shaders / 删 CIT）带「会删文件」标记与二次确认；`fix_alpha_layers` 是桌面死开关，
  UI 不暴露、字段保留以维持 `ConvertOptions` 契约。
- **真进度链路**：全局 `ProgressRepository`（Service 只写、UI 收集），引擎级回调
  extract 0–12% / 转换任务 12–90% / 打包 90–100%，单调且带阶段文案；通知栏显示队列进度。
- **结果与历史增强**：结果面板展示源→目标、输出路径、耗时、`skipped` 数量与可展开的 `notes`
  （`notes` 既有跳过原因也有普通进展，**不统一标「跳过」**）；历史记录兼容旧 JSON（`opt*` 读取），
  新增 `skipped` / `notes` 字段。
- **主题三档与「外观」设置**：light / dark / system 持久化（关闭 dynamic color，避免品牌色漂移）；
  新增强调色选择（默认墨色，HSV 选择器；深色下在 OKLab 空间与白色混合 42% 提亮以保色相）。
- **UImage 原版素材随 APK 打包**：桌面项目同款 80 张 PNG（16 个分类 / 570,387 B）以
  `assets/UImage/` 内置于 APK，首次启动解压到应用私有目录（`filesDir/UImage`，带素材版本标记，
  升级素材只重解压一次）；依赖原版素材的生成任务（tipped arrow、smithing overlay、snow bucket、
  overlay icons、brewing stand、villager、horse 等 7 组）恢复可用，APK 体积 +0.6 MB。
- **`brand/` 品牌资产与生成器**：Precision Geometry 的 mark / favicon / micro / horizontal 矢量源
  入库，`tools/generate-android-brand.mjs` 幂等生成应用内 drawable、adaptive icon 前景 +
  monochrome、Android 12 启动图标（尺寸分档：16–24 micro / ≤48 favicon / ≥64 mark；启动图标用
  favicon 加粗稿而不是 512 mark 直接缩，否则 48px 下线会消失）；`brand/logo-256[-white].png` 供
  README 的 `<picture>` 按 GitHub 深浅主题自动切换。
- **仓库规范文件**：`BUILD`（构建号）、`CHANGELOG.md`、`legal/`（中英各 6 份：CONTRIBUTING /
  DISCLAIMER / EULA / PRIVACY / SECURITY / THIRD-PARTY-NOTICES）、`.github/CONTRIBUTING.md`、
  `.github/SECURITY.md`、`docs/news-<版本>.md`、`tools/set_version.py`。
- **渠道化发布流程**：release workflow 改为 tag 前缀触发（`Stable-*` / `Safe-*` / `Beta-*` /
  `UnStable-*`），校验版本一致性、产出 APK + 同名 `.sha256`，Release 标题
  `2-Pyramid for Android {Stable|Beta} <版本>-BUILD<构建号>`，Beta/UnStable 标 prerelease、
  Stable/Safe 标 latest；`build.yml` 增加无 tag 的版本一致性自检。
- **仓库内发行签名 keystore**：新增 `tools/ci/debug.keystore`（Android 标准 debug keystore：
  alias `androiddebugkey`、口令 `android`、`CN=Android Debug`）。CI 与本地 release 构建共用同一把
  密钥 → 跨版本签名稳定、用户可直接覆盖安装；它仍是**公开的调试级密钥**（任何人都能重签），
  完整性以 Release 附带的 `.sha256` 为准。取代旧的「CI 每次现场生成新 debug keystore」
  （`tools/setup-ci-keystore.sh` 已删除，该做法会导致每次发布签名不同、无法覆盖升级）。
  Release 正文 = 仓库内 news 文件 + **本次 CI 构建产物的实际 SHA-256**（news 不再写死哈希）。
- **CI 工具链安装修正**：`android-actions/setup-android@v3` 没有 `ndk-version`/`sdk-version` 输入
  （写了会被忽略），改为在 `packages` 中显式安装 `platforms;android-37.0`、`build-tools;37.0.0`、
  `ndk;27.3.13750724`；`tools/build-rust-android.sh` 在 crate 目录内调用 `uniffi-bindgen`
  （0.32 `--library` 模式仍会跑 `cargo metadata`，仓库根 cwd 会失败）。

### Changed

- **转换内核整体替换**：删除 pre-M3 的 `converters/`、`hurray/`、`overlay/`、旧 `invoke_conversion.rs`、
  旧 `color_utils.rs`，`convert-core/src/` 现在只有一套执行路径（`arom/` + `natives/` + `pack/` +
  `bedrock_convert/` + `native_run.rs`）。适配层（`runtime` / `logger` / `image_utils` / `commands` /
  `progress`）与引擎目录分离，后续与桌面同步改为**目录级 diff**，不再逐 commit cherry-pick。
- **界面按 Precision Geometry 重做**：颜色改为暖纸墨令牌（浅色 `#F4F2EE` 纸面 + `#14171A` 墨，
  深色 `#1A1815` 近黑）；**默认无投影**，卡片/列表行改为「面色 + 1dp 暖色发丝线」，层级靠字号与留白；
  字阶 8 档（24 / 18 / 15 / 14 / 13 / 12 / 11.5 / 10.5sp）、字重上限 600、正文行高 1.65、中文标题零字距；
  动效收敛为 160 / 200 / 240 / 320ms 四档并支持「减少动效」语义；弹窗统一为一个壳
  （暖色遮罩 + surface 面板 + 1dp 发丝线 + 12dp 圆角 + 20dp 内边距），转换页 / 设置页 / 历史不再
  各写一套；品牌标识改用 `brand_mark` 系列 drawable。
  - 全应用移除蓝色主题色（`#007BFF` / `BlueAccent`）与 Slate 冷灰；语义色统一为
    danger / warn / ok。
  - 26.3 的 MC-311807（材质包目录按钮无响应）与 Bedrock 实验性提示改为 warn 色非阻塞警示。
- **OptiFine CIT 转换默认关闭**（`convert_cit`：true → false；设置缺省与 UI 默认四处同步）：
  有用户报告 1.20.1 布吉岛包转 1.21.9–1.21.10 后弓与钻石剑为紫黑格。2.203.0 已修掉一个**确定**的
  codec 错误（`enchantments` 裸字符串 → 数组），离线复核显示修复后的形状在补齐附魔注册表后解析通过，
  但本环境没有实机渲染验证、该报告原因尚未复现，故按产品决策先默认关 —— 关闭只跳过转换，
  `optifine/cit/**` 源文件原样保留（OptiFine 客户端仍会读取）。
- **版本号/构建号机制对齐桌面**：`versionCode` 改为读取仓库根 `BUILD`（**构建只读不写**），
  删除 `version.properties` 自动 +1 —— 此前同一版本在 CI 与本地构建会得到不同编号，
  无法回答「这个 APK 对应哪次构建」。要推进编号用 `tools/set_version.py --build N`，与版本号一样是
  显式动作；版本号一致性由 `tools/set_version.py --check` 统一校验（build.gradle / README 徽章 /
  `docs/news-<版本>.md` / tag）。
- **发版流程改为显式 tag 动作**：版本号、BUILD、CHANGELOG、发版说明四者就绪后打渠道 tag；release
  workflow 不再回写任何版本文件，也不再依赖 auto release notes（正文固定使用 news 文件 +
  本次 CI 构建产物的 SHA-256）。
- **README 重写**：顶部 `<picture>` 按 GitHub 深浅主题切品牌 PNG；徽章对齐当前版本与工具链；
  补 CHANGELOG / legal / BUILD 说明；功能、架构、限制按本版事实更新。
- `legal/` 从桌面版结构重写为 **Android 事实**：APK / GitHub Releases 侧载分发、无应用内自动更新、
  无网络权限（无联网 / 无遥测）、权限（前台服务 + 通知、SAF 选择文件与输出目录）、完全本地处理、
  UImage 素材来源、`2pyr-gen.json` 披露、日志与缓存位置、debug keystore 签名说明与自行构建说明、
  第三方组件（Rust crates / Kotlin / Compose / JNA / Coroutines）与 MIT 许可。
  **不再包含**桌面专属的 Windows 安装器 / 更新器 / MSIX / Foray 条款。

### Fixed

- **Gradle 调 Rust 脚本的路径错误**：`buildRustAndroid` 原用 `$rootDir\tools\build-rust-android.bat`，
  而 Gradle `rootDir` 是 `2fa-android/`、脚本实际在仓库根 `tools/` —— 默认 `assembleDebug` 在
  `preBuild` 直接失败。改为 `rootProject.file("../tools/build-rust-android.bat")`。
- **NDK 版本不一致**：`gradle.properties` 统一到本机/CI 实际安装的 **27.3.13750724**（原
  27.2.12479018 在机器上不存在）；Gradle 配置期解析 SDK/NDK 并显式注入 `ANDROID_HOME` /
  `ANDROID_SDK_ROOT` / `ANDROID_NDK_HOME` 给 cargo-ndk 子进程（本机这些环境变量为空也能构建）。
- **`tools/build-rust-android.bat` 健壮性**：`OUT_DIR` 少一层 `app`、`uniffi-bindgen` 需在 crate 目录内
  运行（0.32 的 `--library` 模式仍会跑 `cargo metadata`）、target 已存在时不再重复 `rustup target add`
  并禁用已失效的 staging wrapper、清理 cargo-ndk 产出的嵌套 ABI 目录。
- **`.cargo/config.toml` 失效 `--sysroot` 覆盖**：本地 gitignored 配置里指向已删除的 staging 目录，
  会导致 `E0463`；已移除（不加配置即用 rustup 自带的 target）。
- **SAF 固定输出目录失效**：设置里保存的是 `DocumentFile` tree URI 的派生值，重启后与原始
  `content://` URI 不一致导致写入失败；改为保存原始 tree URI 并在使用时持久化权限。
- **UniFFI binding 的 Kotlin 嵌套注释坑**：facade 的 Rust 文档注释里出现 `/*` 序列（如
  `assets/<ns>/items/*.json`）被原样写进 Kotlin KDoc，Kotlin 支持嵌套块注释 → 生成的
  `convert_core.kt` 语法崩坏。已改为 `items/<name>.json` 并在 CONTRIBUTING 里写成硬性规则；
  Kotlin 源码/注释同样禁止该序列（`UImageAssets.kt` 也踩过一次）。
- **`26.x` 旧目标写 `pack.mcmeta` 丢顶层字段**、**`ConversionMaps` 静默覆盖**、**分辨率三路采样**、
  **九宫格边框等厚**、**按钮 sprite 描边被抹平**等桌面 2.203.0 修复随内核同步一并生效。

### Removed

- `convert-core/src/converters/`（pre-M3 旧转换器树）、`hurray/`（旧引擎）、`overlay/`、
  旧 `invoke_conversion.rs` 与旧 `color_utils.rs`。
- `2fa-android/version.properties` 与构建期自动 +1 机制；release workflow 里的
  「把 version.properties 写回 main」步骤与 `softprops/action-gh-release`（改用 `gh release create`）。
- 旧的 PI 前品牌素材与旧 logo 引用（`res/drawable/ic_pyramid_*`、根 `2pyr-logo.svg`），
  统一由 `brand/` 生成物替代。
- 应用内蓝色主题色与 Slate 冷灰、旧玻璃卡投影样式、各页面各自实现的弹窗壳。

---

## 发布说明

- 2.7.0 发版说明（Release 正文）：[`docs/news-2.7.0.md`](docs/news-2.7.0.md)
- 2.7.0 排版与视觉设计记录：[`docs/ui-2.7.md`](docs/ui-2.7.md)
- 2.6.0 发版说明：[`docs/news-2.6.0.md`](docs/news-2.6.0.md)
- 2.6.0 动效设计与实现记录：[`docs/motion-2.6.md`](docs/motion-2.6.md)
- 2.5.0 发版说明：[`docs/news-2.5.0.md`](docs/news-2.5.0.md)
- OOBE / 法律 / 固定输出目录设计记录：[`docs/oobe-2.5.md`](docs/oobe-2.5.md)
- 2.4.0 发版说明：[`docs/news-2.4.0.md`](docs/news-2.4.0.md)
- 与桌面 2.206.0 的同步记录：`docs/desktop-sync-2.206.md`（2.4.0 同步的基准、清单、验证证据与已知差异）
- 2.3.0 发版说明：[`docs/news-2.3.0.md`](docs/news-2.3.0.md)
- 2.2.0 发版说明：[`docs/news-2.2.0.md`](docs/news-2.2.0.md)
- 与桌面 2.204.0 的同步记录：`docs/desktop-sync-2.204.md`（2.2.0 同步的基准、清单、验证证据与已知差异）
- 2.1.0 发版说明：[`docs/news-2.1.0.md`](docs/news-2.1.0.md)
- 与桌面 2.203.0 的同步记录（基准、清单、验证证据、已知差异）：
  [`docs/desktop-sync-2.203.md`](docs/desktop-sync-2.203.md)、
  [`docs/desktop-sync-2.203-report.md`](docs/desktop-sync-2.203-report.md)
- 法律文本：[`legal/`](legal/)（English: [`legal/en/`](legal/en/)）· 安全：[`legal/SECURITY.md`](legal/SECURITY.md)
  · 贡献：[`legal/CONTRIBUTING.md`](legal/CONTRIBUTING.md)
