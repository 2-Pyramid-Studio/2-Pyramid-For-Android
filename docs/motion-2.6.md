# Android 2.6.0：按桌面动效设计全页面动画 — 设计与实现记录

> 版本：**2.6.0 / BUILD 26000**（tag `Stable-2.6.0`），2026-12-20。
> 本版为**纯动效 / UI 版本**：引擎仍与桌面 **2.206.0** 同源、行为不变（`cargo test --lib` 285 passed / 6 ignored、
> `android_smoke` 6 passed）；目标 **28**、开关 **8**、`2pyr-gen.json` 记录 **7** 项不变；无新权限 / 依赖 / 联网；
> 包名 / 仓库 / 签名 / 更新器不变；`LEGAL_REVISION` 保持 **`2026-12-20`**（仅本机设置列表补「界面动画」，
> 不构成实质修订 → 2.5.x 升级**不会**重新弹 OOBE）。
> 执行前方案见本地 `_sync/motion-2.6-report.md`（不入库）；桌面基准为桌面 `docs/motion-design.md`（2.206.0，只读）。

## 1. 需求与口径

「按照 desktop 的动效来设计动画，全部页面」：以桌面 `docs/motion-design.md` 与实际实现（页面交叉淡入/淡出 +
blur、内容错峰、主题/OOBE 墨水揭示、弹窗/面板进退出、微交互、减少动效三档）为基准，为 Android 全部页面与
外壳补齐动效；无真机条件下以 **编译 + 静态约束 + 纯函数 harness + APK 检查** 为证据。

**新增设置**：设置 → 外观 → **「界面动画」**（**开启 / 跟随系统 / 关闭**，默认**跟随系统**；key `motion_mode`，
值 `on` / `system` / `off`）；与既有「动画速率」（慢 / 标准 / 快）并存。`MotionMode` 为 `ON / SYSTEM / OFF`。

## 2. 桌面基准（`docs/motion-design.md` + 实现）

| 机制 | 桌面规格 |
|---|---|
| 页面切换 | 旧页 opacity 260ms ease-in + blur→10px（160ms）；新页 opacity 240ms ease-out + blur 4px→0；同帧交叠 |
| 内容错峰 | 460ms spring，延迟 40ms + 42ms×i，位移 22px（方向随前进/返回 ±） |
| 速率三档 | 慢：620/62/30ms、30px、页面 360/340、blur 200；正常 460/42/40、22px、260/240、160；快 320/26/0、14px、200/180、100（桌面页面数字为「离场/进场」；Android `PageSpec` 为「进场/离场」，数值相同） |
| 减少动效 | 三档：开启 / 跟随系统 / 关闭；装饰移除、状态反馈保留、空间瞬时 + 短 opacity 交叉 |
| 主题切换 | 4 墨点（上/下边缘交替，x 6/38/72/94%，终点半径 165–205% ±18%，1080–1300ms，`cubic-bezier(.45,.05,.25,1)`）揭示新主题；不支持则 320ms 颜色过渡 |
| OOBE 步骤 | 复用 `revealInk()`；舞台内容 460ms fade + 10px 上移；步骤轨 spring 560ms / 宽度 380ms |
| 弹窗/面板 | 主弹窗：遮罩淡入 200ms，面板 scale .92→1 + Y 14→0、340ms spring；退场 160ms ease-in→.98；快捷 260/120 |
| 微交互 | 悬停/按下 150–200ms；按钮位移 ≤1–2px；分段/标签 150–240ms；按压反馈保留 |
| 法律阅读器 | 侧栏滑入；文档切换内容过渡 |
| 外壳 | 背景与常驻外壳稳定，只动内容；底栏内建指示器 |

## 3. 桌面 → Android 映射

| 桌面机制 | Android 做法 | 差异 / 说明 |
|---|---|---|
| 页面切换（`::view-transition`） | `AppNavHost`：`NavHost` 交叉淡入/淡出（进场 240 / 离场 260）；每个 destination 包 `PageTransitionFrame`（进场随 240ms 从 4px→0；离场 0→10px 走 160ms blur 档） | 无 View Transitions；不用位移（避免露底边）；错峰由 `PageStagger` 承担 |
| 内容错峰 | 全页面统一 `PageStagger(index)`（`staggerSpec`：460/42/40/22；方向由 `LocalPageMotion` 提供；Lazy 列表按页面进入 epoch 守卫，仅首屏入场） | 首页原 55ms/240–360ms/1/12 屏改为桌面值；`LazyColumn` 滚动后才组合的项直接显示 |
| 速率三档 | `Motion.pageSpec(scale)` 精确桌面表：页面 / 错峰 / 页面 blur 用该表；其余反馈沿用既有 `ms()` 倍率（1.4 / 1.0 / 0.7） | 慢 / 标准 / 快三档与桌面数值逐项一致 |
| 减少动效 | `MotionMode{ON,SYSTEM,OFF}` + `SettingsRepository.motionMode`（`motion_mode`，默认 `SYSTEM`）；`effectiveReduced(mode, system)`；`rememberEffectiveReduced` 在 `ON_RESUME` 重读系统偏好 | 系统来源 = `ValueAnimator.areAnimatorsEnabled()` 与 `ANIMATOR_DURATION_SCALE == 0`；ON/OFF 覆盖系统 |
| 主题/强调色/OOBE | `InkRevealHost(key, enabled)`：`rememberGraphicsLayer` 抓旧帧 → 新内容即时渲染 → 旧帧按「全屏 − 4 圆」裁剪逐帧缩小；`MainActivity` 以 `AppStageKey(dark, colorHex, showOobe)`（私有）包裹 `TwoFATheme` | **无 View Transitions**：旧帧快照 + 逆遮罩近似（硬边圆，无 CSS 径向渐变 5–9% 过渡带）；抓帧失败 / 减少动效即时切换（无 320ms 颜色插值回退） |
| OOBE 步骤 | `InkRevealHost(key = step, enabled = !motion.reduced)` 包裹整屏（按 rendered step 渲染）；5 段进度线当前段 380ms ease-out（已过段 accent）；步骤内容 `PageStagger(riseDp=10f, spring=false)`（桌面 stage 460ms fade + 10px） | 顶部品牌 / 进度线不错峰；`legalReaderDoc` / BackHandler / `completeOnboarding` 逻辑不变 |
| 弹窗/面板 | `BrandDialog` / `BrandSheet`：主档进 340ms spring（scale 0.92→1 + Y 14→0）/ 退 160ms ease-in（scale 0.98 + alpha 0，不位移）；快捷档进 260ms（scale 0.96→1 + Y 10→0）/ 退 120ms；遮罩 200/160；底部面板进 Y 24→0 + fade（340 spring）/ 退 alpha 0 + Y 24；footer 传 `dismiss(after)`；`BrandConfirmDialog` 延后 `onConfirm` 到退场后 | 退场依赖调用方用 `dismiss(after)`（不提前卸载）；未改的自定义弹窗不在此列 |
| 微交互 | `Modifier.pressScale`（主 0.98 / 图标 0.92；按下 90ms / 松开 150ms）；`SegmentedControl` 颜色 150ms；`PrimaryCta` / `NavBlock` / `IconGlyphButton` / `DialogTextButton` 按压 | 反馈不受减少动效移除（仅缩短/保留） |
| 启动 logo FLIP | 不做 | Android 12 系统 SplashScreen 接管，无法从系统层取落点；首页以错峰入场 |
| 首页 SplitText / 模块切换 / hover | 不适用；首页 5 块错峰 + 按压缩放 | Android 首页无模块切换、无逐字标题、触屏无 hover |
| 背景 / 底栏 | 背景静态；底栏沿用 Material 3 内建指示器动画 | 外壳不做位移/缩放 |

## 4. 令牌（`ui/theme/Motion.kt`，以合并代码为准）

**页面级（`Motion.pageSpec(scale)`；`PageSpec(enter, leave, blurMs, staggerDur, step, base, riseDp)`）**

| 档位 | 入场 / 离场 | 页面 blur | 错峰时长 / 步进 / 起点 / 位移 |
|---|---|---|---|
| 慢 | 340 / 360 ms | 200 ms | 620 / 62 / 30 ms / 30 px |
| 标准（默认） | 240 / 260 ms | 160 ms | 460 / 42 / 40 ms / 22 px |
| 快 | 180 / 200 ms | 100 ms | 320 / 26 / 0 ms / 14 px |

- 页面 blur 像素：进场 4 px → 0；离场 0 → 10 px。
- `staggerSpec(index, scale, baseOverrideMs?, riseOverrideDp?)`：延迟 = 起点 + index × 步进；
  OOBE 舞台可用 `riseDp = 10f` 对应桌面 460ms fade + 10px。
- 通用/状态反馈：`micro 150`、`base 240`、`baseAlt 280`、`slow 320`、`slowAlt 360`、`spin 1000`；
  弹窗 `340 / 160`、快捷 `260 / 120`、toast `280 / 180`；`pressScale 0.98`（图标 0.92）。
- 墨水揭示：`inkMin 1080` / `inkMax 1300` ms（按 seed 确定性抖动）；`inkEase = cubic-bezier(.45,.05,.25,1)`；
  4 个墨点 x = 6 / 38 / 72 / 94%，上/下边缘交替，终点半径 165–205% ×（0.82 + rand·0.36）。
- 缓动：`easeOut / easeIn / easeInOut / spring / inkEase`。
- 动画速率：`SPEED_SLOW 1.4` / `SPEED_NORMAL 1.0` / `SPEED_FAST 0.7`（持久化值域 0.5–2.0，按阈值归档）；
  `pageSpec` 只映射到三档桌面表，其余反馈用倍率。

## 5. 基础件与文件落点

| 文件 / 符号 | 作用 |
|---|---|
| `ui/theme/Motion.kt` | 令牌常量、`pageSpec`、`staggerSpec`、`effectiveReduced`、`rememberReducedMotion`、`rememberEffectiveReduced`、`isSystemReducedMotion` |
| `settings/ConvertOptions.kt` → `MotionMode` | `ON("开启","on") / SYSTEM("跟随系统","system") / OFF("关闭","off")`，默认 `SYSTEM`；`fromValue()` 未知值回退 `SYSTEM` |
| `settings/SettingsRepository.kt` | `KEY_MOTION_MODE = "motion_mode"`、`motionMode: StateFlow<MotionMode>`、`setMotionMode()`、`currentMotionMode()` |
| `ui/theme/Theme.kt` | `TwoFATheme(..., motionMode)`；`reducedMotion = effectiveReduced(motionMode, 系统移除动画偏好)`，经 `MotionTokens.reduced` 下发 |
| `ui/motion/InkReveal.kt` | `inkRevealGeometry` / `inkRevealPath` 纯函数（4 墨点、上/下交替、半径抖动、时长 1080–1300）；`InkRevealHost(key, enabled, content(renderedKey))` |
| `ui/motion/PageMotion.kt` | `PageMotionState(route, direction, epochMs)` + `LocalPageMotion`；`PageTransitionFrame`（进出场 blur）；`PageStagger`（epoch 守卫） |
| `ui/motion/Press.kt` | `Modifier.pressScale(interactionSource, pressedScale, ...)`（按下 90ms / 松开 150ms） |
| `ui/MainActivity.kt` | `InkRevealHost(key = AppStageKey(dark, colorHex, showOobe))` 包裹 `TwoFATheme`；OOBE ↔ 主界面、主题 / 强调色切换共用墨语言；`motionMode` 注入主题 |
| `ui/AppNavHost.kt` | 导航方向、页面进入 epoch、`LocalPageMotion`；`NavHost` fade 240/260（减少动效 `None`）；每个 destination 包 `PageTransitionFrame`；法律阅读器覆盖层 `AnimatedVisibility`（右滑 280ms / 淡出 200ms），保留 nav 状态 |
| `ui/components/BrandDialog.kt` | 弹窗 / 面板进退出、快捷档、footer `dismiss(after)`、按压；`BrandConfirmDialog` 外部签名不变 |
| `ui/components/{ActionButtons,Controls}.kt` | 主/次按钮按压缩放、图标钮 0.92、分段 150ms 颜色、确认按钮按压 |
| `ui/screens/{HomeScreen,ConvertScreen,HistoryScreen,SettingsScreen}.kt` | 页面错峰 / 列表首屏错峰 / 按压 / 新弹窗 API / 设置「界面动画」三档（Lead 负责主题/页面/设置/导航） |
| `ui/screens/{OobeScreen,LegalScreen}.kt` | OOBE 墨点步骤 + 进度线 + 内容错峰；法律阅读器文档/语言切换 200ms fade + 6dp、chip 颜色 150ms |

> 分工：Lead（`Motion.kt` / `MotionMode` / `SettingsRepository` / `Theme` / `MainActivity` / `AppNavHost` /
> `SettingsScreen` / `ui/motion/*`）、android-ui（`BrandDialog` / `ActionButtons` / `Controls` / Home / History /
> Convert）、ui-tokens（OOBE / Legal）、android-side（法律 PRIVACY + 资产 + 本文档 + news / README / CHANGELOG /
> AGENTS / 版本）。

## 6. 逐页落点

| 页面 / 组件 | 动效 |
|---|---|
| 主题 / 强调色 / OOBE ↔ 主界面 | 墨水揭示 1080–1300ms（4 墨点、上/下交替）；减少动效 / 抓帧失败即时切换 |
| 导航 / 页面切换 | 交叉淡入淡出（240/260）+ 进出 blur（4px→0 随 240ms / 0→10px 160ms）+ 方向；法律覆盖层右滑 280ms / 淡出 200ms |
| 首页 | 5 块错峰（460/42/40/22）+ 主 CTA / 入口按压缩放 |
| 转换页 | 顶栏 / 主体错峰；列表行首屏错峰；按压；版本弹窗 / 详情 sheet 新进退出 |
| 历史页 | 顶栏 / 搜索 / 列表错峰；行入场 8–12dp 上移（epoch 守卫）；按压 / 清除弹窗 |
| 设置页 | 顶栏 + 6 组错峰；新增「界面动画」三档（开启 / 跟随系统 / 关闭，默认跟随系统）；弹窗适配新 footer；按压 |
| OOBE | 整屏墨点步骤切换；5 段进度线填充动画（380ms ease-out）；内容 460ms fade + 10px 错峰；法律阅读器覆盖 |
| 法律阅读器 | 文档 / 语言切换 200ms fade + 6dp；加载 spinner 保留；错误 / 重试不变；chip 选中色 150ms；外层滑入由 AppNavHost 负责 |
| 弹窗 / 底部面板 | 主 340 spring（scale 0.92→1 + Y 14→0）/ 退 160 ease-in（scale 0.98 + alpha 0）；快捷 进 260（scale 0.96→1 + Y 10→0）/ 退 120；遮罩 200/160；底部面板 Y 24→0 + fade |
| 按钮 / 控件 | 主 / 次按钮按压 0.98；图标钮 0.92；分段 150ms 颜色；确认按钮按压 |

## 7. 减少动效三档（`MotionMode`）

- **优先级**：`MotionMode`（用户）→ 系统 `animator scale` / 「移除动画」→ `MotionTokens.reduced`。
  - `ON`（开启）：始终播放装饰性动效（覆盖系统）；
  - `SYSTEM`（跟随系统，**默认**）：系统关闭动画时降低；
  - `OFF`（关闭）：装饰性动效关闭（覆盖系统）。
- **装饰类**（错峰、页面 blur、墨点、进退出位移 / scale）：减少动效下跳过或瞬时。
- **状态反馈**（spinner、进度、按压、加载）：**保留**（`pressScale` 仅缩短时长/保留反馈）。
- **空间/位置变化**（弹窗、抽屉、OOBE 步骤）：瞬时到位，但保留短 opacity 交叉避免硬闪。
- 回到前台（`ON_RESUME`）重新读取系统偏好；设置切换即时生效。
- 系统来源：`ValueAnimator.areAnimatorsEnabled()` 或 `Settings.Global.ANIMATOR_DURATION_SCALE == 0`。

## 8. 性能与边界

1. **无真机**：动效观感、blur 性能、墨点时序、fade 与点击时序、OOBE/SAF 交互均无法实机点击验证；以编译 +
   静态 token 核对 + 纯函数 harness（几何 / 时长 / 错峰表 / `effectiveReduced`）+ APK/资产检查为准。
2. **抓帧回退**：`rememberGraphicsLayer` 依赖首帧已绘制；主题 / OOBE 切换时旧内容已存在，配合 `withFrameNanos`
   一帧；抓帧失败或减少动效时即时切换，不崩溃。旧帧为屏幕尺寸位图，动画结束即释放。
3. **墨点近似**：桌面为 `::view-transition-new(root)` + CSS 径向渐变过渡带（5–9%）；Android 为旧帧快照 +
   逆遮罩（**硬边圆**），无颜色插值回退（桌面为 320ms 颜色过渡）。
4. **LazyColumn 错峰**：仅页面进入窗口（epoch）内组合的项播放；滚动后才组合的项直接显示，避免长列表延迟闪烁。
5. **对话框退场**：需调用方不提前卸载，并用 `dismiss(after)` 把确认/关闭动作延后到退场完成；自定义弹窗
   未改用法不在此列。
6. **外壳稳定**：只动内容；背景、底栏、头图不做位移 / 缩放；页面离场不加 scale（避免露底边）。
7. **平台差异**：不做系统 Splash FLIP（无落点可取）、不做 SplitText / hover（Android 无模块切换 / 触屏无 hover）；
   底栏用 Material 3 内建指示器。
8. **性能预算**：blur 仅页面进出（160–240ms）；墨点旧帧覆盖仅 1.1–1.3s；OOBE 整屏快照复用；**无新增依赖**
   （不引入第三方动画库）。
9. **法律 / 数据**：仅新增本机「界面动画」设置（`motion_mode`），无新增采集 / 权限 / 联网；`LEGAL_REVISION`
   保持 `2026-12-20`。

## 9. 验证记录

- 静态（独立验证）：`PageStagger` / `InkRevealHost` / `pressScale` / `BrandDialog` 新 API 逐页核对；`MotionMode`
  设置与 PRIVACY 一致；`pageSpec` 三档、`staggerSpec`、弹窗 340/160/260/120、ink 1080–1300 + `inkEase`、
  press .98/.92、`effectiveReduced` 优先级、`AppStageKey` + `InkRevealHost`、NavHost fade 240/260（无 slide）、
  `PageTransitionFrame` 4→0/0→10、OOBE `InkRevealHost(key=step)` + 380ms 进度轨 + 业务不变量、Legal 覆盖层
  280/200 + 200ms/6dp + chips 150ms、`BrandDialog` `dismiss(after)` 顺序与调用方不提前卸载 —— **全部符合**；
  页面无硬编码长时长、无蓝色/新写死色、无 `/*` 注释序列、无第三方动画库/新依赖；`docs/compose` 0、32 个 md
  链接 0 断链。
- 纯函数 harness（源码逐字抽取 + `kotlin-compiler-embeddable` 2.0.21，不入库）：**20,409 checks / 0 failures
  → PASS**；覆盖 `pageSpec` 三档 + `speedOf` 边界、`staggerSpec` 公式/覆盖、`inkDurationMs`（-5000..5000 →
  1080..1300）、墨点几何（4 点 / x / y / 半径 0.82–1.18 / 时长 / 相邻 seed 上下交替）、`inkRevealPath` 覆盖语义
  （p=0 全屏、p=1 让位、单调；竖/横屏 × seed 1–4）、`MotionMode` 默认 SYSTEM、`effectiveReduced` 六组合。
  边界：Compose `Path`/`rememberGraphicsLayer` 抓帧未在 JVM 编译（以几何覆盖数学 + 静态核对为准）。
- 编译：`compilePureDebugKotlin :app:compileNetDebugKotlin`、`assemblePureDebug :app:assembleNetDebug`、
  `assemblePureRelease :app:assembleNetRelease` → **BUILD SUCCESSFUL**（全量重建 46.1s；`versionCode = 26000`）；
  仅既有 `ClickableText` deprecated 警告。
- Rust / 引擎：`cargo test --lib` **285 passed / 6 ignored**、`android_smoke` **6 passed**（引擎未改）；host runner
  重建为 2.6.0/26000 后抽检 `f15-to-104-default`、`f15-to-104-no-content-gen`、`f1-to-55-default` 对 2.206.0
  oracle **3/3 PASS**（unexplained=0）；`2pyr-gen` = 2.6.0/26000、options 7 项、104 `pack.mcmeta [104,0]`。
- APK（本地 release）：pure **11,983,643 B** sha256 `eb9f0d5c6c2303fb1c8605bfe5d1bca047b48bc516dc95b0eff57d230a55782d`；
  net **12,016,950 B** sha256 `231610c7d0b9f1b344e0e02c5945b55f40399a07d5c41b4febaabfd1ce7da2e4`；包名
  `com.two.pyramid.converter` / 26000 / 2.6.0 / min31 target37 arm64；pure 无网络、net 有；签名 `d1f93969…`；
  `.so` 6,897,656 B（sha256 `f5374b9d…3194d09b`，内嵌 `2.6.0/26000`）与磁盘一致；`assets/legal` 12 份 / 128,160 B
  （与 `legal/` 归一化一致）、`assets/UImage` 80 项 / 570,387 B；无新增权限/依赖/WebView；较 2.5.0：pure/net 各
  **+50,364 B**（`.so` 大小不变、legal +2,964 B、条目数不变）。
- 发布：`Stable-2.6.0` 4 资产（`2-Pyramid-Android-2.6.0-{pure,net}.apk` + 各自 `.apk.sha256`）+ 双哈希 +
  Release 正文 = `docs/news-2.6.0.md`（结果见下）。
- 独立验证报告：`_sync/reports/motion-2.6-verify.md`（421 行；结论 PASS，无 FAIL）。

### 9.1 发布结果（2026-12-20）

- **提交**：`ac865ea`（convert-core 2.6.0/26000）→ `01675d9`（全页动效 Kotlin）→ `6d08f59`（法律/资产）→
  `a9aa962`（docs/release）；tag **`Stable-2.6.0`** → `a9aa962`。
- **Release**：<https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/releases/tag/Stable-2.6.0>
  （标题 `2-Pyramid for Android Stable 2.6.0-BUILD26000`，Latest，非草稿/非预发布；4 资产）。
- **CI**：build run `50602197759` success（4m37s；两 debug APK + legal 资产检查）；release run
  `50602204452` success（7m34s；校验版本/法律资产 → 双 flavor release → 4 资产 → Release 正文 = news + 两哈希）。
- **CI 产物**（已下载复核：与同名 `.sha256` 一致、Release 正文含两哈希、包名/版本/权限/签名正确）：
  - `2-Pyramid-Android-2.6.0-pure.apk`：**11,983,639 B**，SHA-256 `a7b81fb7b313c64789272de608414c1d7c068a1e9907e01eaab9f9488d6c575b`；
  - `2-Pyramid-Android-2.6.0-net.apk`：**12,016,946 B**，SHA-256 `e0e09abcf55ee9c44195d235ca1dc74086d28a2872a5719a0e8c3c634a8f2cab`；
  - 两 APK：`com.two.pyramid.converter` / versionCode 26000 / versionName 2.6.0 / minSdk 31 / targetSdk 37 /
    arm64-v8a；pure 无 `INTERNET`/`REQUEST_INSTALL_PACKAGES`，net 有；证书 SHA-256 `d1f93969…06ec`；
    `assets/legal/{zh,en}` 12 项、`assets/UImage` 80 项；`.so` 含 `2.6.0` 与 `26000`、无 `25000`
    （`2.5.0` 仅出现在依赖 `walkdir-2.5.0` 的源路径中，不是生成器版本；CI 工具链构建的 `.so` 为 6,898,256 B，
    与本地 6,897,656 B 略有差异，字符串布局不同属预期；CI 与本地 APK 体积各差 4 B 亦属预期）。
- **本地 release 资产**（`_sync/dist/2-Pyramid-Android-2.6.0-{pure,net}.apk`）：pure 11,983,643 B
  `eb9f0d5c…5782d`；net 12,016,950 B `231610c7…da2e4`。
- **更新器**：2.5.0 net 更新器按 `2-Pyramid-Android-<ver>-net.apk` + Stable 渠道可发现 2.6.0；updater 代码未改；
  `LEGAL_REVISION` 保持 `2026-12-20`，2.5.x 升级不重新弹 OOBE。
