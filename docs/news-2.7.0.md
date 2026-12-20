# 2.7.0

> 本次主题：**首页 / OOBE / 法律阅读器 排版与视觉质感升级**。针对「界面排版有点原始」的反馈，在暖纸墨与
> Precision Geometry 基础上引入 **Editorial Paper / Stage** 语言：全局舞台背景（阶梯台地 + 细斜线 + 暗角）、
> 4 档编辑字阶与 4 个层次色、9 件编辑排版基础件（`Kicker` / `RulerLine` / `StairMark` / `CrosshairMark` /
> `IconTile` / `LabelTile` / `MetaChip` / `MetricTile` / `InkStage`）；**首页**重排为墨色舞台块 + 实时状态条 +
> 快捷入口；**OOBE** 改为紧凑顶栏 + 大编号 Hero + 2×2 能力卡 / 文档卡 / 目录卡 / 命名 2 列卡 + 完成步墨色横幅；
> **法律阅读器**新增「文档库」目录 + 纸张阅读卡 + 14sp 长文排版与表格/引用/代码块升级。
> 本版为**纯 UI 排版 / 视觉版本**：引擎 / 转换行为 / 权限 / 依赖 / 联网 / 数据 / 设置项 / 包名 / 仓库 / 签名 /
> 更新器均不变，**法律正文不变**；`LEGAL_REVISION` 保持 `2026-12-20`，**2.6.x 直接覆盖升级不会重新弹 OOBE**。
> 本版是普通 `Stable-` 更新（非强制）。

**构建号：** `BUILD 27000` ｜ **tag：** `Stable-2.7.0` ｜ **最低系统：** Android 12（API 31）

---

## 一、全局：舞台背景、编辑字阶与配色层次

- **`StageBackdrop`**：暖纸渐变 + 顶部柔光 + 右下 **7 级阶梯台地** + **细斜线** + 暗角；全应用共享（首页 /
  OOBE / 法律覆盖层 / 其它页一致），装饰强度克制（`deco` alpha ≤ 0.12）。
- **新编辑字阶（既有 8 档正文体系不变）**：`display`（32/600，hero 大标题）、`numeral`（34/600 tnum，大编号 /
  指标数字）、`subheading`（16/600，小节 / 文档 H2）、`reading`（14/27，法律长文）。
- **新层次色**：`accentWash` / `accentWashStrong` / `accentLine` / `deco`（浅 / 深两套）；强调色只做锚点、
  选中底与墨色舞台块，不铺满整页；仍**禁止蓝色**、**默认无投影**、字重 ≤600。
- 卡片圆角统一 12dp、页面左右 20dp、间距 8/12/16/24dp 阶梯；复用 `Editorial.kt` 基础件，不硬编码。

## 二、首页

- 品牌头 + 右侧十字装饰；**墨色舞台块（`InkStage`，弹性占剩余高度）**：`WORKBENCH / 01` + `PURE|NET` 徽标、
  「开始转换」32sp 大标题、一行流程说明、三指标（**28 目标版本 / 8 转换开关 / 0 上传·遥测**）、底部胶囊
  「选择 .zip 资源包」+ 圆形箭头、阶梯水印；整卡可点、按压缩放。
- **实时状态条**（3 列）：固定输出目录（`OUTPUT`，显示目录名 / 尚未选择）、队列（`QUEUE`，空闲或 N 个进行中 +
  N 项队列）、引擎（`ENGINE`，就绪 / 转换中 + convert-core 版本）——数据来自本机设置、队列仓库与引擎版本。
- **快捷入口**：`ARCHIVE / 历史记录`（带转换记录条数）与 `PREFERENCES / 设置`（外观 · 目录 · 法律）；
  2 卡 12dp 圆角 + 图标方块 + 编号 + 箭头。
- **页脚**：标尺线 + 左「本地处理 · 无账号 · 无遥测」/ 右「v2.7.0 · BUILD 27000」（convert-core 版本在状态条 `ENGINE` 格）。
- 小屏 / 矮屏：舞台块高度 < 270dp 时自动隐藏指标行，标题、说明与 CTA 不挤。

## 三、OOBE（首次引导）

- **紧凑顶栏**：34dp 品牌标 + 24sp 品牌名 + `ONBOARDING` / `01 / 05`；5 段进度轨保留原 380ms 填充与减少动效。
- **每步 Hero**：大编号 `01`–`05` + 小标（`WELCOME / 欢迎` 等）+ 32sp 标题 + 说明 + 标尺线；步骤内块 460ms /
  10dp 错峰（外壳稳定）。
- **01 欢迎**：版本 / BUILD / 构建类型徽标 + **2×2 能力卡**（28 目标版本、8 转换开关、本地处理、pure / net 差异）
  + 流程提示。
- **02 使用须知**：3 份文档卡（编号 + 标题 + 说明 + 箭头）+ **确认卡**（未勾选发丝线、勾选后 accent 浅底 +
  描边，整卡可点；保留原确认句与免责说明）；点开阅读器不变。
- **03 固定输出目录**：当前目录卡（`DIR` + 路径 + 状态徽标 + 主按钮）+ 3 条规则行（只写入此处 / 不回写、不改删
  源包 / 可随时在设置更换）；SAF 选择、持久授权、`ON_RESUME` 复检与错误提示不变。
- **04 偏好**：主题分段 + 命名预设 **2 列卡片**（label + desc，选中 accent 浅底 / 描边）+ 内容生成开关行。
- **05 完成**：摘要卡（5 行）+ **墨色横幅**（`READY` + 「开始转换你的第一个资源包」+ 箭头，点击即开始使用）。
- 底部「上一步 / 下一步」主按钮 **46dp**；法律必勾、固定目录必选、回放预勾选、`completeOnboarding` 时机、
  返回键与整屏墨点揭示逻辑全部不变。

## 四、法律阅读器

- **新增文档库目录**：`initialDoc == null` 时先显示 6 份文档（2 列卡片：编号 `01`–`06` + 当前语言主标题 +
  另一语言副标题 + 摘要 + 箭头），带「法律修订 2026-12-20 / 中英双语 / 离线可读」元信息与仓库链接；语言切换
  即时刷新；选卡进入阅读。
- **纸张阅读卡**：阅读模式正文放进 `surface` 纸张卡（12dp 圆角 + 发丝线 + 16–20dp 外边距），顶部文档 meta 带
  （编号 + 另一语言副标题 + 摘要 + 元信息），标尺线分隔后进入正文；不再把正文挤在横滚 chips 下方。
- **正文排版升级**：H1 24sp + 发丝线；H2 16/600；H3 14/600；正文 **14sp / 27sp**（`reading`）；列表强调色项目
  符号、引用左侧 accent 竖线 + 浅底、表格表头浅色底 + 发丝线、代码块等宽 12sp、`---` 标尺线。
- **导航**：目录 → 阅读 →「返回文档库」（或顶栏「目录」）；OOBE 入口直接进阅读、返回即关闭；文档尾「下一份」
  （末尾显示结束标记）；系统返回与顶栏返回层级一致。**链接路由、EN→ZH 回退、加载 / 错误重试、滚动复位、
  `initialDoc` 预选均不变**；解析器未改。
- 文档摘要（`LegalDocs.desc`）为展示用文案，**不改法律正文**。

## 五、不变的部分

- 引擎仍与桌面 **2.206.0** 同源、行为不变：**28 目标 / 8 开关 / `2pyr-gen.json` 记录 7 项**；
  `cargo test --lib` 285 passed / 6 ignored（发布前复核）。
- **无转换行为 / 权限 / 依赖 / 联网 / 数据 / 设置项变化**：动效三档「界面动画」与动画速率沿用；不引第三方
  UI / 图标库、不使用 WebView。
- **法律正文不变**：仅 `legal/SECURITY`（支持版本 **2.7.x / 2.6.x / 2.5.x / 2.4.x 及更早**）与
  `legal/CONTRIBUTING`（版本线 2.7.0/27000 + 编辑排版约定）更新；PRIVACY / EULA / DISCLAIMER / THIRD-PARTY 未改；
  `LEGAL_REVISION` 保持 `2026-12-20` → **2.6.x 升级不重新弹 OOBE**。
- 包名 `com.two.pyramid.converter`、仓库 `2-Pyramid-Studio/2-Pyramid-For-Android`、公开 debug keystore 签名与
  net 更新器不变；**2.3.x–2.6.x 可直接覆盖升级到 2.7.0**（设置 / 历史 / 固定输出目录保留；2.4.x 及更早仍按
  2.5.0 规则显示一次 OOBE；2.6.x 不重弹）；2.2.0 及更早仍是不同应用。
- 更新器资产命名不变（`-pure.apk` / `-net.apk` + 各自 `.apk.sha256`）：**2.6.0 的 net 更新器可发现并升级到
  2.7.0**（仅手动、仅 Stable/Safe）。

## 六、安装 / 校验

发布资产（共 4 个）：`2-Pyramid-Android-2.7.0-pure.apk`、`2-Pyramid-Android-2.7.0-net.apk`，以及各自同名
`.apk.sha256`。下载对应构建后校验：

```bash
sha256sum -c 2-Pyramid-Android-2.7.0-pure.apk.sha256   # 或 -net 版
```

```powershell
Get-FileHash .\2-Pyramid-Android-2.7.0-net.apk -Algorithm SHA256
```

两个 APK 的 SHA-256 由 CI 构建后分别计算，随 Release 附带同名 `.apk.sha256` 并写在 Release 正文
（news 不写死哈希）。<!-- SHA256: CI-computed; see release body and .apk.sha256 assets -->

> **签名说明**：官方打包使用仓库内公开的 **debug keystore**（`tools/ci/debug.keystore`，Android 标准 debug
> 值），便于覆盖安装与自建包互操作；它不是发行级密钥，**任何人都能重签**。请只从本仓库 Releases 下载并用
> `.sha256` 校验；需要更强保证请从源码自行构建。

## 七、已知限制

- **未在真机验证**：新排版观感、系统大字号、小屏（640dp 宽 / 矮屏）弹性布局、长路径截断、深色对比、
  表格横向滚动与长文滚动性能均需真机走查首页 → OOBE → 法律目录 → 阅读 → 深色 / 大字号。
- **首页弹性**：墨色舞台块占剩余高度，矮屏（< 270dp）会隐藏指标行；极小屏或系统大字号下可能需要滚动。
- **OOBE**：内容较长（2×2 卡 / 文档卡 / 规则行 / 命名卡），滚动容器 + 固定底栏；小屏 / 大字号下是否挤压
  底部按钮未实测。
- **法律阅读器**：目录 2 列卡片在窄屏 / 大字号下可能换行；目录与阅读的返回层级、长文档滚动与「下一份」
  需真机确认；平台返回键与顶栏返回已按同一层级实现。
- **桌面参照 / 不照搬**：只借鉴桌面 Editorial / Stage 视觉语言（编辑字阶、阶梯与标尺、墨色锚点），不照搬
  桌面多栏、侧栏与悬停；手机采用单列 + 目录 / 阅读双模式。
- 引擎既有边界不变：只输出 zip、只写固定输出目录、无 folder / CLI、无分析页；Bedrock 实验性；CIT 默认关闭；
  仅 arm64-v8a。

---

## English summary

**2.7.0** is a **UI typography / visual-only** release addressing the "layout feels raw" feedback across **Home,
OOBE and the legal reader**, keeping the warm-paper ink and Precision Geometry language while adopting an
**Editorial Paper / Stage** vocabulary: a shared **StageBackdrop** (warm paper gradient, 7-step terraces, fine
diagonals, vignette), four new editorial type tiers (`display` 32/600, `numeral` 34/600 tnum, `subheading`
16/600, `reading` 14/27 — the existing 8-step body scale is unchanged), four new color tokens (`accentWash`,
`accentWashStrong`, `accentLine`, `deco`; accent only as anchors/selections) and nine editorial primitives
(`Kicker`, `RulerLine`, `StairMark`, `CrosshairMark`, `IconTile`, `LabelTile`, `MetaChip`, `MetricTile`,
`InkStage`), with 12dp cards and 20dp page margins.

**Home** is rebuilt around a flexible ink stage block (WORKBENCH / 01, 32sp "Start conversion", 28 targets /
8 toggles / 0 uploads metrics, pill CTA, stair watermark; metrics hidden below 270dp height), a live three-column
status strip (fixed output directory, queue, engine + convert-core version), two quick-entry cards (Archive with
history count, Preferences) and a ruler-line footer. **OOBE** gets a compact brand header, a large numeral hero
for each step, a 2×2 capability grid, document cards + an accent confirmation card, an output-directory card with
rule rows, a two-column naming preset picker and an ink-stage banner on the Done step, with 46dp primary buttons.
The **legal reader** gains a two-column document library index (six cards with numbers, titles, subtitles and
summaries, plus revision/bilingual/offline chips), a paper reading card with a document meta strip, and upgraded
Markdown typography (H1 24sp + hairline, H2 16/600, 14sp/27sp body, accent list markers, accent-bar quotes,
surface3 table headers + hairlines, monospace code); back navigation now follows library → reading → library (or closes
directly when opened from OOBE), with a "Next document" affordance. Link routing, EN→ZH fallback, loading/retry,
scroll reset, `initialDoc` and the Markdown parser are unchanged; only display summaries were added to `LegalDocs`.

**No engine, conversion-behaviour, permission, dependency, network, data, setting, package, signing or updater
changes, and no legal-body changes**: the engine is still desktop 2.206.0, 28 targets / 8 toggles / 7
`2pyr-gen` switches, 285 tests; only `legal/SECURITY` (supported versions 2.7.x / 2.6.x / 2.5.x / 2.4.x and
earlier) and `legal/CONTRIBUTING` (version line 2.7.0/27000 + editorial rules) changed, and **`LEGAL_REVISION`
stays `2026-12-20`**, so 2.6.x installs in place **without re-showing OOBE**. 2.3.x–2.6.x install over each
other; a 2.6.0 net build discovers 2.7.0 via the unchanged asset naming. Known limits: not device-validated (new
layout feel, small screens, large font scales, long paths, dark contrast, table horizontal scrolling, long-document
scrolling), home stage flexibility and OOBE scroll need device checks, and the desktop multi-column/sidebar layout
is deliberately not copied. Verify on a device across Home, OOBE, legal library/reader and dark mode.

**Install** — sideload from GitHub Releases (Android 12+, arm64-v8a); verify the published `.apk.sha256`; APKs use
the project's public debug keystore, not a distribution key.

---

完整变更记录见 [CHANGELOG.md](../CHANGELOG.md) · 排版与视觉设计记录见 [docs/ui-2.7.md](./ui-2.7.md) · 法律文本见 [legal/EULA.md](../legal/EULA.md) 与 [legal/PRIVACY.md](../legal/PRIVACY.md)
