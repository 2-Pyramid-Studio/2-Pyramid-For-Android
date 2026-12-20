# Android 2.7.0：首页 / OOBE / 法律阅读器 排版与视觉质感升级 — 设计与实现记录

> 版本：**2.7.0 / BUILD 27000**（tag `Stable-2.7.0`），2026-12-20。
> 本版为**纯 UI 排版 / 视觉升级**：引擎仍与桌面 **2.206.0** 同源、行为不变（`cargo test --lib` 285 passed /
> 6 ignored、`android_smoke` 6 passed）；目标 **28**、开关 **8**、`2pyr-gen.json` 记录 **7** 项不变；
> 无新权限 / 依赖 / 联网 / 数据 / 设置项；包名 / 仓库 / 签名 / 更新器不变；`LEGAL_REVISION` 保持
> **`2026-12-20`**（2.6.x 覆盖升级**不重新弹 OOBE**）；**法律正文不变**（仅 `legal/SECURITY`、
> `legal/CONTRIBUTING` 版本行/支持版本/排版约定更新；PRIVACY / EULA / DISCLAIMER / THIRD-PARTY 不动）。
> 执行前审计与方案见本地 `_sync/visual-2.7-report.md`（不入库）；桌面为唯一视觉来源（只读）。

## 1. 用户反馈与现状审计

用户反馈「界面排版有点原始」，选定范围：**法律阅读器、首页、OOBE 首次引导**；重点：**视觉质感 / 配色**、
**留白与屏幕利用率**。

| 页面 | 原状（2.6.0） | 问题 |
|---|---|---|
| 首页 | 品牌头 + 148dp 纯色 CTA + 两个 104dp 行块 + 底部状态行；中间 `Spacer(weight(1f))` | 纯色大块无层次/无纹理；入口像占位符；中段大片空白、信息密度低；缺大标题与数字节奏；未用阶梯/标尺/十字装饰语言 |
| OOBE | 品牌+计数、5 段细轨、20dp 后直接标题+说明+列表面板 | 缺首屏视觉锚点（无大编号/大标题）；4 条能力平铺、下半屏空；各步同一种卡片、节奏单一；像设置列表而不是引导 |
| 法律阅读器 | PageTopBar + 语言分段 + 6 个横滚 chips + 细线 + 13sp 正文直接铺纸面 | 导航挤在顶部、阅读区从 1/3 屏开始；chips 横滚难发现；正文无「纸张」层次、长文密度高、标题层级平；无目录/元信息 |
| 全局 | 顶部径向柔光 + 垂直渐变；卡片统一 surface + 1dp 发丝线 | 缺桌面 `StageBackdrop` 的阶梯台地 / 细斜线 / 暗角；偏「默认 Material + 发丝线」 |

## 2. 方向：Editorial Paper / Stage

沿用暖纸墨与 Precision Geometry：**不换色系、不加投影、不加蓝色、不引第三方库**；把桌面「结构先于装饰」落到手机：

1. **大字号编辑感**：新增 `AppText.display` / `numeral` / `subheading` / `reading` 四档，只用于大标题 /
   编号 / 小节 / 法律长文；既有 8 档正文体系不动。
2. **舞台纹理**：全局背景升级为 `StageBackdrop`——暖纸渐变 + 顶部柔光 + **阶梯台地** + **细斜线** + 暗角；
   全应用共享（首页 / OOBE / 法律覆盖层 / 其它页一致），强度克制（`deco` alpha ≤ 0.12）。
3. **墨色舞台块**：`InkStage`（accent 底 + 顶部高光 + 阶梯水印 + 按压缩放）用于首页主 CTA 与 OOBE 完成步；
   其余保持纸面，形成「一页一个重色锚点」。
4. **编辑组件**：`Kicker`（短横线 + 大写小标）、`RulerLine`（标尺分隔）、`StairMark` / `CrosshairMark`、
   `IconTile` / `LabelTile`、`MetaChip`、`MetricTile`、`InkStage`。
5. **尺寸节奏**：页面左右 20dp；卡片圆角由 8dp 提升为 `TwoFAShapes.dialog`（12dp），内边距 16→18–20dp；
   标题/说明/操作之间用 8/12/16/24dp 阶梯。
6. **配色层次**：新增 `accentWash` / `accentWashStrong` / `accentLine` / `deco`；用于选中底、区块底、装饰线
   与暗纹；主操作仍用 accent/ink 底，强调色不铺满整页。
7. **屏幕利用率**：首页弹性纵向布局（舞台块占剩余高度）；OOBE 每步「大编号 hero + 2×2 指标/卡片组 + 规则卡」；
   法律阅读器增加**文档库目录**（2 列 6 卡）+ 阅读纸张卡 + 文档 meta，不再把正文挤在 chips 下。

**不照搬桌面**：桌面多栏 / 侧栏 / 大面积留白在手机改为单列 + 弹性区块 + 目录/阅读双模式；装饰只用几何
线条与阶梯，不引入位图/纹理资源。

## 3. 令牌与基础件（以落盘代码为准）

### 3.1 新字阶（`ui/theme/Type.kt`）

| 令牌 | 规格 | 用途 |
|---|---|---|
| `AppText.display` | 32sp / 38sp 行高 / 600 / 字距 0 | 页面 hero 大标题（首页「开始转换」、OOBE 步骤标题、法律目录/正文 H1） |
| `AppText.numeral` | 34sp / 36sp / 600 / **tnum** | 大编号 `01`–`05`、指标数字（`28` / `8` / `0`） |
| `AppText.subheading` | 16sp / 22sp / 600 | 文档 H2 / 卡片分组标题 |
| `AppText.reading` | 14sp / 27sp 行高（1.9）/ 400 | 法律长文正文（比 13sp 更耐读） |

- 既有 8 档（pageTitle 24 / title 18 / sectionTitle 15 / itemTitle 14 / body 13×1.65 / secondary 12 /
  label 11.5 / overline 10.5）**保持不变**；按钮、元信息、表单仍用既有档。
- 字重上限 600（Normal / Medium / SemiBold）；唯一例外是品牌名（标识，700）；中文标题字距 0、数字 tnum。

### 3.2 新颜色（`ui/theme/Color.kt`）

| 令牌 | 浅色 | 深色 | 用途 |
|---|---|---|---|
| `accentWash` | accent 7% | accent 16% | 选中底、表格表头、青弱强调块 |
| `accentWashStrong` | accent 13% | accent 26% | 更强的选中/悬停底、强调徽标底 |
| `accentLine` | accent 28% | accent 45% | 选中态描边、强调发丝线 |
| `deco` | 暖灰 9% | 暖灰 11% | 阶梯台地、斜线、暗纹、标尺刻度等装饰 |

- 强调色只做锚点 / 选中 / 墨色舞台块；**禁止蓝色**、**默认无投影**、语义色仍只有 danger / warn / ok；
  发丝线仍用暖灰 alpha。

### 3.3 Editorial 基础件（`ui/components/Editorial.kt`，9 件）

| 组件 | 作用 / 参数要点 |
|---|---|
| `Kicker(text, modifier, color?, leadingRule, ruleColor?)` | 短横线 + 大写小标（`WORKBENCH / 01`、`ONBOARDING`、`LEGAL / 文档库`） |
| `RulerLine(modifier, ticks, color?, accentEvery)` | 标尺刻度分隔（页脚、hero 下方、文档尾、`---`） |
| `StairMark(modifier)` | 阶梯装饰（InkStage 水印、卡片角） |
| `CrosshairMark(modifier)` | 十字准星（首页品牌头右侧） |
| `IconTile(icon, modifier, tint?, background?, size)` | 图标方块（快捷入口、规则行） |
| `LabelTile(text, modifier, size, accent)` | 编号 / 文字方块（`01`–`06`、`DIR`、`01/02/03`） |
| `MetaChip(text, modifier, accent, onAccent, dotColor?)` | 元信息胶囊（版本 / BUILD / 构建类型 / 生效日期 / 语言） |
| `MetricTile(value, label, modifier, desc?, accent)` | 指标块（28 目标 / 8 开关 / 本地处理 / pure·net） |
| `InkStage(modifier, shape, onClick?, content: @Composable BoxScope.() -> Unit)` | 墨色舞台块（accent 底 + 顶部高光 + 阶梯水印 + 按压缩放；整卡可点） |

### 3.4 StageBackdrop（`ui/components/StageBackdrop.kt`）

- 暖纸渐变 + 顶部柔光 + 右下 **7 级阶梯台地** + **细斜线** + 暗角（`ink` alpha 浅 0.045 / 深 0.22）；
  `deco` 装饰 alpha ≤ 0.12。
- 由 `MainActivity` 包裹全应用（首页 / OOBE / 设置等共用）；`AppNavHost` 的法律覆盖层同样包 `StageBackdrop`；
  **页面不再自绘整页背景**（`LegalScreen`/`OobeScreen`/`HomeScreen` 均不额外铺底）。

### 3.5 BrandHeader 与尺寸

- `BrandHeader(..., compact: Boolean = false, trailing: @Composable RowScope.() -> Unit = null)`（旧调用不变）：
  首页 = 非紧凑（44dp mark、30sp 品牌名、标语与 meta）+ `trailing = CrosshairMark(30dp)`；
  OOBE = `compact = true`（34dp mark + 24sp 品牌名、隐藏 tagline/meta）+ `trailing = Kicker("ONBOARDING") + 01 / 05`。
- 卡片圆角 `TwoFAShapes.dialog`（12dp）；页面左右 20dp；内边距 16–20dp；间距阶梯 8 / 12 / 16 / 24dp。

## 4. 逐页落点

### 4.1 首页（`ui/screens/HomeScreen.kt`，已落盘）

- **顶栏**：`BrandHeader`（非紧凑）+ `trailing = CrosshairMark(30dp)`；meta 行 `for Android · v2.7.0 · BUILD 27000 · pure|net`。
- **布局弹性**：`BoxWithConstraints`——窗口可用高度 **≥ 600dp** 时整页不滚动、`InkStage` 占剩余高度（`weight(1f)`）；
  **< 600dp** 时整页 `verticalScroll`，舞台块固定 **300dp**；舞台块自身 `< 270dp` 时隐藏指标行。
- **墨色舞台块（`InkStage`）**：`Kicker("WORKBENCH / 01")` + `MetaChip(PURE|NET)`；大标题「开始转换」
  （`display`，`onAccent`）；一行说明「选择 .zip 资源包 → 选定目标版本 → 写入固定输出目录；不写回、不改动
  源包。」；**三指标** `28 目标版本 / 8 转换开关 / 0 上传 / 遥测`（`HeroStat`：numeral 22sp + 小号大写标签 +
  `HeroDivider`）；底部 **46dp 胶囊 CTA**「选择 .zip 资源包」+ 30dp 圆形箭头（`ArrowForward`）；右下 `StairMark`
  水印；整卡可点、按压 0.985。
- **状态条（`StatusStrip`，纸面 78dp，3 列 + 发丝线分隔）**：
  | 列 | 主值 | 副值 / 点色 | 数据源 |
  |---|---|---|---|
  | `OUTPUT`（权重 1.25） | 固定输出目录显示名（单行省略） | 「固定输出目录」/「尚未选择」；ok / warn | `SettingsRepository.outputPath` → `SafUtils.displayOutputDir` |
  | `QUEUE`（权重 0.9） | 「空闲」或「N 个进行中」 | 「N 项队列」；accent / ink4 | `QueueRepository.items` |
  | `ENGINE`（权重 1.05） | 「就绪」或「转换中」 | `core <版本>`；ok / accent | `RustNative.convertCoreVersion()` + 运行中计数 |
- **快捷入口（2 卡，高 126dp，12dp 圆角 + `hairlineStrong`，按压 0.985）**：`ARCHIVE / 历史记录`（`IconTile` 34dp
  `accentWash` + 条数 desc，`HistoryRepository`）与 `PREFERENCES / 设置`（外观 · 目录 · 法律）；右上编号
  `02` / `03`、右下箭头。
- **页脚**：`RulerLine(ticks = 30, accentEvery = 5)` + 左「本地处理 · 无账号 · 无遥测」/ 右「v2.7.0 · BUILD 27000」
  （`numeric`）；convert-core 版本在状态条 `ENGINE` 格显示。
- 导航与回调（开始转换 → Convert、历史、设置）保持不变；各区块按 `PageStagger(0..5)` 顺序入场（品牌头 0 → 舞台块 1 → 状态条 2 → 入口卡 3/4 → 标尺页脚 5）。

### 4.2 OOBE（`ui/screens/OobeScreen.kt`，ui-tokens 重排）

- **顶栏**：`BrandHeader(compact = true, trailing = { Kicker("ONBOARDING"); 01 / 05 })`；5 段进度轨保留 380ms
  填充 / 颜色 / 高度（2→3dp）与减少动效退化；不新增装饰动效。
- **每步 Hero**（`StepHero`）：大编号 `01`–`05`（`AppText.numeral`，accent）+ `Kicker` + 32sp 标题（`display`）+
  说明 + `RulerLine`；取代原 18sp 标题。实际文案：`01 WELCOME / 欢迎`「欢迎使用 2-Pyramid for Android」、
  `02 TERMS / 使用须知`「使用须知」、`03 OUTPUT / 输出目录`「固定输出目录」、`04 PREFERENCES / 偏好`「偏好设置」、
  `05 READY / 完成`「准备就绪」。步骤内块用 `PageStagger`（`riseDp = 10f`、`spring = false`、`force = true`，
  由 `StageBlock(index)` 封装）保留 460ms / 10dp 错峰；外壳（顶栏 / 进度轨 / 底栏）不参与错峰。
- **01 欢迎**：Hero + 版本 `MetaChip` 行（`v2.7.0` / `BUILD 27000` / `PURE|NET`，BuildConfig 实际值）+
  **2×2 能力卡**（`BrandPanel(shape = dialog)` + `MetricTile` / 自定义：**28 目标版本**（Java 1.6 →
  26.4-26.4.1 + Bedrock 实验性）、**8 转换开关**（图层修复 / 着色器 / 物品定义 / CIT / 内容生成）、
  **本地处理**（不离开设备 / 无账号 / 无遥测）、**pure / net 差异**（net 仅手动更新访问 GitHub；pure 无
  INTERNET））+ 一句流程提示。
- **02 使用须知**：Hero + 3 份文档卡（`LabelTile("01/02/03")` + 标题 + 原 desc + 箭头；`LegalDoc` 标题）；
  **确认卡**（`BrandPanel(dialog)`：未勾选发丝线，勾选后 `accentWash` + `accentLine`；`OobeCheckbox` + 原确认句；
  整卡可点 toggle）+ 原免责说明 + 回放预勾选提示；`onRead` 打开法律阅读器不变。
- **03 固定输出目录**：Hero + 当前目录卡（`LabelTile("DIR", 42dp)` + 路径 + `StatusBadge("已就绪")` +
  主按钮 46dp / fill）+ 3 条规则行（`IconTile(Check)`：**只写入此处** / **不回写、不改删源包** / **可随时更换**）+
  原说明；保留 `pickError` 与 SAF 选择逻辑（`OpenDocumentTree` + 持久授权 + `ON_RESUME` 复检）。
- **04 偏好**：Hero + 主题分段（原样）+ 命名预设 **2 列卡片**（3 项：label + desc，选中 `accentWash` /
  `accentLine`；保留 `SettingsRepository.setNamingPreset`）+ 内容生成开关行（原样）+ 原说明。
- **05 完成**：Hero + 摘要卡（`InfoRow` ×5：法律确认（已同意 + `LEGAL_REVISION` 日期）/ 固定输出目录 / 主题 /
  输出命名 / 内容生成）+ **`InkStage` 横幅**（`Kicker("READY")` +「开始转换你的第一个资源包」+ 箭头；
  `onClick = onStart` → `goNext()`，与底栏「开始使用」同一时机；回放时副标题改为「引导回顾完成…」）+ 原说明。
- **底栏**：发丝线 + 上一步（`SecondaryActionButton` 40dp，weight 1）/ 下一步（`PrimaryActionButton` **46dp**，
  weight 1）；标签/可用性按 `renderedStep`、业务逻辑按 target `step`；`InkRevealHost(key = step, enabled = !motion.reduced)`
  整屏墨点、`BackHandler`、法律阅读器提前 return、`completeOnboarding` 时机全部不变；滚动容器 `verticalScroll` + 底栏固定。

### 4.3 法律阅读器（`ui/screens/LegalScreen.kt` / `MarkdownText.kt` / `LegalDocs.kt`，已落盘并核对）

- **双模式**：`initialDoc == null`（设置入口）先显示**文档库目录**（`showIndex = true`），选卡后进入阅读；
  `initialDoc != null`（OOBE 入口）直接进入阅读；`doc` 默认 `EULA`、语言默认中文。
  - 返回层级：目录模式 `BackHandler` → `onBack()`；阅读模式（目录进入）→ 回目录（`showIndex = true`）；
    阅读模式（OOBE 进入）→ `onBack()`；顶栏返回按钮同逻辑，目录进入时顶栏另显示「目录」动作；目录 / 阅读
    各自滚动位置复位。
- **目录模式**（不加载法律资产）：顶栏（`IconGlyphButton(ArrowBack)` + `Kicker("LEGAL / 文档库")` +
  「法律信息」`pageTitle` + 语言 `SegmentedControl`）；Hero（`Kicker("LEGAL LIBRARY")` + `display`
  「法律与规则」+「6 份文档 · 随应用打包 · 只读本地」+ `MetaChip` 行：`法律修订 2026-12-20`
  （`SettingsRepository.LEGAL_REVISION`）/ `中英双语` / `离线可读`）；6 张文档卡 **2 列**（`chunked(2)`，
  `heightIn(min = 176.dp)`、12dp 圆角 + `hairlineStrong`、14dp 内边距、`pressScale 0.985`：`LabelTile("01".."06")`
  34dp + 16dp 箭头；主标题 = **当前语言** `subheading`，副标题 = **另一语言** `tagline`（中文↔英文互换），
  `desc(language)` 两行、省略号防溢出）；页脚：`RulerLine(ticks = 26, accentEvery = 5)` + 说明 +
  「在 GitHub 查看仓库」（38dp，`LegalDocs.repoUrl`）+ `legal / main` +「法律修订 … · 接受记录只保存在本机」；
  语言切换即时刷新卡片文案。`LegalDoc.desc` 为展示用摘要（不改资产正文）。
- **阅读模式**：顶栏（返回 + `Kicker("LEGAL / 0X")` + 文档标题（`sectionTitle`）+ 语言分段；目录进入时另有
  「目录」动作）；滚动**纸张卡**（`BrandPanel(shape = dialog, color = surface, borderColor = hairlineStrong)`，
  外层水平 16dp、卡内 18dp）：meta 带（`LabelTile("01".."06")` 36dp accent + `Kicker("LEGAL / 0X")` +
  另一语言标题 `itemTitle` + `desc`；`MetaChip` 行：`法律修订 2026-12-20` / `中英双语` / `只读本地`；
  不重复大标题，H1 由 Markdown 渲染）→ `RulerLine(ticks = 28)` → `MarkdownText`（含 H1）→
  `RulerLine(ticks = 24)` → 文档尾：有下一份时显示 `Kicker("NEXT / 下一份")` + 下一份标题（`subheading`），
  末尾显示「已读完全部 6 份文档。」；按钮行右对齐：「返回文档库」（38dp，仅目录进入时）+「下一份」
  （38dp 主按钮，`LegalDocs.next(doc)`，末尾为 null 不循环）。
- **正文切换**：`AnimatedContent`（200ms fade + 6dp 上移；退出 150ms；减少动效瞬时）；切换文档 / 语言先进入
  Loading 再 Content（避免旧正文闪一帧）；英文资产失败回退中文 + `FallbackZhBanner`（warn 色）；错误卡 + 重试。
- **Markdown 样式升级**（解析器 / Inline 节点 / 链接 tag 全不动，仅样式与间距；`MarkdownText.kt` 已落盘）：
  - 容器 `spacedBy(10.dp)`；H1 `24sp/30sp/600` + `HairlineDivider`；H2 `subheading`（16/22）上 14dp / 下 2dp；
    H3 `itemTitle`（14/600）；正文 `reading`（14/27）`ink2`。
  - 列表 `reading`、marker accent、行距 6dp、每级缩进 18dp、marker 宽 24dp；粗体 `ink`；链接 accent + 下划线；
    行内 code `surface3` + 等宽 0.92em。
  - 引用：`surface2` 底 + 左侧 2dp accent 竖线 + padding（左 16 / 右 14 / 上下 10dp）；引用内正文 `reading` `ink2`。
  - 表格：`hairlineStrong` 外框 + 横向滚动；**表头 `surface3` 底 + `ink`/600**（`tagline` 11.5sp，行高 17）；
    单元格 padding 8×7dp、正文 `tagline`/17 `ink2`；行间发丝线；列宽按内容测量（88–232dp）。
  - 代码块：`surface3` + `hairline` + 横向滚动 + 等宽 12sp/18 + padding 14×12；`---` → `RulerLine(ticks = 24)`
    （上下 6dp）。
- **保留**：`resolveLegalLink` / `normalizeRepoPath` / 资产读取 / EN→ZH 回退 / 加载 spinner / 错误重试 /
  `initialDoc` 预选 / 文档与语言切换 200ms fade + 6dp / 外部链接与 mailto / 滚动复位 / 全部法务文案展示。

### 4.4 全局

- `MainActivity`：`StageBackdrop` 包裹全应用（含墨点揭示层内）；首页 / OOBE / 设置等共享同一舞台背景。
- `AppNavHost`：法律阅读器覆盖层改包 `StageBackdrop`（右滑 280ms / 淡出 200ms 与返回层级不变），覆盖层不再
  只是纯色纸底；其余页面过渡与 2.6.0 动效不变。

## 5. 未改项与业务不变量

- **引擎 / 转换行为**：仍桌面 2.206.0 同源、行为不变；`cargo test --lib` 285 passed / 6 ignored、
  `android_smoke` 6 passed；`convert-core` 仅版本串 2.7.0/27000（`.so` 重建）。
- **无新权限 / 依赖 / 联网 / 数据 / 设置项**：`motion_mode`（界面动画三档）与动画速率沿用；不引第三方 UI
  库、不使用 WebView、不新增图标库（只用既有 material icons）。
- **法律**：正文不变；仅 `legal/SECURITY`（支持版本 2.7.x / 2.6.x / 2.5.x / 2.4.x 及更早）与
  `legal/CONTRIBUTING`（版本线 2.7.0/27000 + 编辑排版约定）更新，中英 + 资产同步；PRIVACY / EULA /
  DISCLAIMER / THIRD-PARTY 未改；`LEGAL_REVISION` 保持 `2026-12-20` → **2.6.x 覆盖升级不重新弹 OOBE**。
- **OOBE**：5 步、法律必勾、固定输出目录必选（`ON_RESUME` 复检）、回放预勾选、`completeOnboarding` 时机、
  `onFinished`、`BackHandler`、SAF 选择、法律阅读器覆盖、文案关键信息全部保持；文案可精简排版但不删法务/目录/隐私内容。
- **法律阅读器**：资产读取、链接路由、EN→ZH 回退、错误重试、`initialDoc`、滚动复位、Markdown 解析器与
  Inline 节点**未改**（仅样式）；`LegalDocs` 仅新增展示摘要与 `next()`。
- **动效**：2.6.0 的墨点揭示、页面交叉淡入淡出 + 进出 blur + 错峰、弹窗进退出、按压、OOBE 墨点/进度轨/
  错峰、`MotionMode` 三档与系统减少动效全部沿用；本次不新增装饰动效。
- **包名 / 仓库 / 签名 / 更新器 / 资产命名**不变；2.3.x–2.6.x 可直接覆盖升级（2.6.x 不重弹 OOBE；2.4.x 及
  更早仍按 2.5.0 规则显示一次）；2.6.0 的 net 更新器可发现 2.7.0。

## 6. 边界 / 未验证

1. **无真机**：新排版观感、字号缩放（系统大字号）、小屏（640dp 宽 / 矮屏）弹性布局、长路径截断、深色对比、
   表格横向滚动、长文滚动性能均未实机验证；需真机走查首页 / OOBE / 法律目录 / 阅读 / 深色 / 大字号。
2. **首页弹性**：窗口可用高度 ≥ 600dp 时整页不滚动、`InkStage` 占剩余高度；< 600dp 时整页滚动、舞台块固定
   300dp；舞台块自身 < 270dp 时隐藏指标行。极小屏或大字号下是否需要滚动/是否拥挤未实机确认。
3. **OOBE 滚动**：内容较长（2×2 卡 / 文档卡 / 规则行 / 命名卡），滚动容器 + 固定底栏；小屏/大字号下是否
   挤压底部按钮未实测。
4. **法律阅读器**：目录 2 列卡片在窄屏 / 大字号下可能换行；长文档（EULA / PRIVACY）滚动与「下一份」切换
   未实测；目录模式与阅读模式的返回层级已在代码与文案中约定，需真机验证系统返回与顶栏返回一致。
5. **桌面参照**：只借鉴桌面视觉语言（Editorial / Stage / 墨色锚点 / 阶梯与标尺），**不照搬**桌面多栏、
   侧栏、悬停与大面积留白；手机采用单列 + 目录/阅读双模式。
6. **装饰克制**：`StageBackdrop` 阶梯/斜线/暗角 `deco` alpha ≤ 0.12；若真机观感过重可调低，不改变布局。
   表格表头采用 `surface3` 底（而非 accent 浅底），保证长表格在深色下也有清晰表头且不过度使用强调色。
7. **Markdown 解析器未改**：仅样式与间距升级，降低回归风险；解析/链接纯函数回归由 harness 覆盖（见 §7）。
8. **无新增依赖/图标**：只用既有 `material-icons`（ArrowBack / KeyboardArrowRight / Check 等）与 Editorial
   基础件；若后续需新图标，先开 Issue 并同步依赖/文档。

## 7. 验证记录

- 静态（独立验证）：无写死颜色（仅 `Paper.colors` / `AppText` / `TwoFAShapes`）；尺寸/时长走令牌；新图标均存在；
  `resolveLegalLink` / `normalizeRepoPath` / `parseMarkdown` / `parseInline` 未改（diff 核对）；`LEGAL_REVISION`
  保持 `2026-12-20`；`docs/compose` 0；34 个 md 链接 0 断链；旧 URL / 旧包名 0；旧路径文案
  「设置 → 关于 → 法律信息」已删、新路径「设置 → 引导与法律（GUIDE & LEGAL）→ 法律信息」在位；无新权限 /
  依赖 / WebView / 第三方 UI 库；字重 ≤600（品牌名 700 例外）；新文件 `Color(0x…)` 0、蓝色/冷灰 0。
- 视觉/排版审计（独立验证）：新字阶 4 档（display 32/38/600、numeral 34/36/600 tnum、subheading 16/22/600、
  reading 14/27/400）与旧 8 档未变；新颜色 4 个（accentWash 7/16%、accentWashStrong 13/26%、accentLine
  28/45%、deco 暖灰 9/11%）浅深两套、旧 token 未动；`Editorial.kt` 9 件 + `StageBackdrop`（7 级台地 / 18 斜线 /
  暗角 0.045·0.22）；首页 600/300/270 响应式、状态条三列数据源、NavCard 126dp、`PageStagger(0..5)`；OOBE
  紧凑顶栏 + 每步 Hero + 2×2 能力卡（28/8/0/PURE|NET）/ 文档卡 + 确认卡 / DIR 卡 + 规则行 / 命名 2 列 /
  摘要 + InkStage READY，业务不变量（5 步、法律必勾、目录必选 + ON_RESUME、回放预勾选、`completeOnboarding`
  时机、`BackHandler`、SAF、`InkRevealHost(key=step)`、`StageBlock`、进度轨 380ms）全部保持；法律
  `showIndex = initialDoc == null`、`BackHandler` 三态、目录 6 卡 2 列（`weight(1f)`/`heightIn(min=176)`）、
  纸张卡 16/18dp + meta 带 + `RulerLine` + `MarkdownText` + 尾部 `next`（末份 null 不循环）/ 返回文档库
  （仅 `initialDoc == null`）、loading / 重试 / EN→ZH 回退 / 同步 loading / 滚动复位 / 外部链接保留；
  `loadLegalAsset` / `LegalLinkTarget` / `resolveLegalLink` / `normalizeRepoPath` / Markdown 解析器 /
  `buildAnnotated` / `displayWidth` / `LINK_TAG` 与 2.6.0 **逐字节一致**。
- 解析 + 链接 harness（源码逐字抽取 + `kotlin-compiler-embeddable` 2.0.21，不入库）：**123 checks / 0 failures
  → PASS**；12 份法律资产全部可解析（403 块：标题 132 / 段落 143 / 表格 14 / 列表 68 / 代码块 8 / 引用 8 /
  分隔线 30），`parseInline` 8 类、`displayWidth`/`softJoin`、`resolveLegalLink` 18 例、`normalizeRepoPath`
  7 例防越界、`LegalDocs` 13 项。边界：Compose 渲染 / `buildAnnotated` 未在 JVM 运行（已逐字节核对未改）；
  `openExternal`/`openMail` 需 Context 未运行。
- 构建：`compilePureDebugKotlin :app:compileNetDebugKotlin`、`assemblePureDebug :app:assembleNetDebug`、
  `assemblePureRelease :app:assembleNetRelease` → **BUILD SUCCESSFUL**（四变体全量重建 71.2s；`versionCode =
  27000`）；警告仅既有 `ClickableText` deprecated 2 条。
- Rust / 引擎：`cargo test --lib` **285 passed / 6 ignored**、`android_smoke` **6 passed**（引擎未改）；host runner
  重建为 2.7.0/27000 后抽检 `f15-to-104-default`、`f15-to-104-no-content-gen`、`f1-to-55-default` 对 2.206.0
  oracle **3/3 PASS**（unexplained=0）；`2pyr-gen` = 2.7.0/27000、options 7 项、104 `pack.mcmeta [104,0]`。
- APK（本地 release）：pure **12,050,615 B** sha256 `4f49200d9a153e44e6906af6d7996e5c9ced0184d4d564432856327612445a45`；
  net **12,083,922 B** sha256 `19fa03d66a47860c9e918b0b5c4103f741f7bb1981ddc35df79e1bd0c499d6d4`；包名
  `com.two.pyramid.converter` / 27000 / 2.7.0 / min31 target37 arm64；pure 无网络、net 有；签名 `d1f93969…`；
  `.so` 6,897,656 B（sha256 `5b8fb0c2…197e0821`，内嵌 `2.7.0/27000`、无 `2.6.0/26000`）与磁盘一致；
  `assets/legal` 12 份 / 131,230 B（含 SECURITY/CONTRIBUTING 更新）、`assets/UImage` 80 项 / 570,387 B；无新增
  权限/依赖/WebView；较 2.6.0 本机实测（pure 11,983,643 / net 12,016,950）：**各 +66,972 B**（`.so` 与 UImage
  大小不变、legal +3,070 B、条目数不变；dex pure +65,152 / net +65,456 B）。
- 发布：`Stable-2.7.0` 4 资产（`2-Pyramid-Android-2.7.0-{pure,net}.apk` + 各自 `.apk.sha256`）+ 双哈希 +
  Release 正文 = `docs/news-2.7.0.md`（CI 实际哈希与发布结果见 §7.1）。
- 独立验证报告：`_sync/reports/visual-2.7-verify.md`（477 行；结论 PASS，无 FAIL）。

### 7.1 发布结果（2026-12-20）

- **提交**：`26b6ae0`（convert-core 2.7.0/27000）→ `a7f2170`（Editorial 排版 Kotlin）→ `0c9186a`（法律/资产）→
  `f3c7e7b`（docs/release）；tag **`Stable-2.7.0`** → `f3c7e7b`。
- **Release**：<https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/releases/tag/Stable-2.7.0>
  （标题 `2-Pyramid for Android Stable 2.7.0-BUILD27000`，Latest，非草稿/非预发布；4 资产）。
- **CI**：build run `50643310369` success（4m37s；两 debug APK + legal 资产检查）；release run
  `50643315977` success（8m19s；校验版本/法律资产 → 双 flavor release → 4 资产 → Release 正文 = news + 两哈希）。
- **CI 产物**（已下载复核：与同名 `.sha256` 一致、Release 正文含两哈希、包名/版本/权限/签名正确）：
  - `2-Pyramid-Android-2.7.0-pure.apk`：**12,050,615 B**，SHA-256 `9190a1b3de764fb27ebac9ab50fc51dcd4048f632fe5982647de2705c7b632de`；
  - `2-Pyramid-Android-2.7.0-net.apk`：**12,083,922 B**，SHA-256 `afdb3196c2ea05f37514986aca1982ba21e90a44ae64423ba73054a42dfe69b8`；
  - 两 APK：`com.two.pyramid.converter` / versionCode 27000 / versionName 2.7.0 / minSdk 31 / targetSdk 37 /
    arm64-v8a；pure 无 `INTERNET`/`REQUEST_INSTALL_PACKAGES`，net 有；证书 SHA-256 `d1f93969…06ec`；
    `assets/legal/{zh,en}` 12 项、`assets/UImage` 80 项；`.so` 含 `2.7.0` 与 `27000`、不含 `2.6.0`/`26000`
    （CI 工具链构建的 `.so` 为 6,898,256 B，本地为 6,897,656 B，字符串布局不同属预期）。
- **本地 release 资产**（`_sync/dist/2-Pyramid-Android-2.7.0-{pure,net}.apk`）：pure 12,050,615 B
  `4f49200d…5a45`；net 12,083,922 B `19fa03d6…d6d4`（与 CI 同尺寸、不同哈希，属工具链/路径差异）。
- **更新器**：2.6.0 net 更新器按 `2-Pyramid-Android-<ver>-net.apk` + Stable 渠道可发现 2.7.0；updater 代码未改；
  `LEGAL_REVISION` 保持 `2026-12-20`，2.6.x 升级不重新弹 OOBE。

## 8. 落点与分工

| 范围 | 文件 |
|---|---|
| 字阶 / 颜色 | `ui/theme/Type.kt`（+4 档）、`ui/theme/Color.kt`（+4 令牌） |
| 基础件 | `ui/components/{Editorial,StageBackdrop}.kt`（新增）、`BrandHeader.kt`（+compact/trailing） |
| 全局背景 / 导航 | `ui/MainActivity.kt`（`StageBackdrop`）、`ui/AppNavHost.kt`（法律覆盖层 `StageBackdrop`） |
| 首页 | `ui/screens/HomeScreen.kt` |
| OOBE | `ui/screens/OobeScreen.kt` |
| 法律阅读器 | `ui/screens/LegalScreen.kt`、`ui/components/MarkdownText.kt`、`ui/legal/LegalDocs.kt` |
| 文档 / 版本 | `docs/ui-2.7.md`、`docs/news-2.7.0.md`、`CHANGELOG.md`、`README.md`、`docs/README.md`、`AGENTS.md`、`BUILD`、`legal/{SECURITY,CONTRIBUTING}` + 资产、`.github/{CONTRIBUTING,SECURITY}.md` |

分工：Lead（审计/方案、`Type`/`Color`/`BrandHeader`/`Editorial`/`StageBackdrop`、`MainActivity`、`HomeScreen`、
`AppNavHost`、版本/引擎/构建/发布、本文件终审）；ui-tokens（`OobeScreen` 重排）；android-ui（`LegalScreen` /
`MarkdownText` / `LegalDocs`）；android-side（本文件、news、CHANGELOG/README/docs 索引/AGENTS、法律版本行 + 资产、
`set_version`）；verify-release（构建/APK/静态/harness/回归/发布资产与报告）。
