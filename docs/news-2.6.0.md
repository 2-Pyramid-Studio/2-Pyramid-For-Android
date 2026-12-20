# 2.6.0

> 本次主题：**按桌面动效设计全页面动画**。以桌面 `docs/motion-design.md` 为基准，为 Android 全部页面与外壳
> 补齐动效：主题 / 强调色 / OOBE 的**墨水揭示**、全页面**交叉淡入淡出 + 进出 blur + 内容错峰**、**弹窗 / 面板
> 进退出**、**微交互**（按压 / 分段 / 图标 / 主 CTA），并新增设置 **「界面动画」（开启 / 跟随系统 / 关闭，
> 默认跟随系统）**。本版为**纯动效 / UI 版本**：引擎 / 转换行为 / 权限 / 依赖 / 联网 / 包名 / 仓库 / 签名 /
> 更新器均不变；`LEGAL_REVISION` 保持 `2026-12-20`，**2.5.x 直接覆盖升级不会重新弹 OOBE**（除非在设置里回放）。
> 本版是普通 `Stable-` 更新（非强制）。

**构建号：** `BUILD 26000` ｜ **tag：** `Stable-2.6.0` ｜ **最低系统：** Android 12（API 31）

---

## 一、主题 / 强调色 / OOBE：墨水揭示

- 切换浅色 / 深色 / 跟随系统、更换强调色、OOBE ↔ 主界面时，以**4 个墨点**（上 / 下边缘交替，x 6 / 38 / 72 /
  94%，终点半径 165–205% ±18%，**1080–1300ms**，`cubic-bezier(.45,.05,.25,1)`）揭示新内容；
  抓帧失败或减少动效时即时切换，不崩溃。
- **OOBE 5 步**：整屏墨点步骤切换；5 段进度线当前段 **380ms ease-out** 填充（已过段保持 accent）；
  步骤内容 **460ms fade + 10px** 错峰；顶部品牌 / 进度线 / 底部按钮栏保持稳定；法律必勾、目录必选、回放
  预勾选、`completeOnboarding` 时机与返回键逻辑不变。

## 二、全页面：交叉淡入淡出 + 进出 blur + 方向错峰

- **页面切换**：旧页淡出 260ms + blur 0→10px（160ms）；新页淡入 240ms + blur 4px→0；同帧交叠。
- **内容错峰**：桌面值 **460ms / 延迟 40ms + 42ms×i / 位移 22px**（方向随前进 / 返回）；首页、转换页、
  历史页、设置页统一；Lazy 列表只对首屏入场生效（滚动后才出现的项直接显示）。
- **导航覆盖层**：法律阅读器右滑入 280ms / 淡出 200ms；阅读器内文档 / 语言切换 200ms fade + 6dp；chip
  选中色 150ms；加载 / 错误 / 重试行为不变。
- 背景与底栏等常驻外壳不做位移 / 缩放；底栏沿用 Material 3 内建指示器。

## 三、弹窗 / 面板进退出与微交互

- **弹窗 / 底部面板**：遮罩淡入 200ms；主面板 scale 0.92→1 + Y 14→0、340ms spring，退场 160ms ease-in→scale 0.98
  + alpha 0；**快捷档**进 260ms（scale 0.96→1 + Y 10→0）/ 退 120ms；底部面板 Y 24→0 + fade；确认动作延后到
  退场完成（取消不提前卸载）。
- **微交互**：主 / 次按钮按压缩放 0.98、图标按钮 0.92（按下 90ms / 松开 150ms）；分段控件 / 标签颜色 150ms；
  主 CTA、导航块、弹窗按钮按压反馈；**按压 / 加载 / 进度等状态反馈在减少动效下仍保留**。
- **设置 → 外观 →「界面动画」**：**开启 / 跟随系统 / 关闭**（默认**跟随系统**，key `motion_mode`），与既有
  「动画速率」（慢 / 标准 / 快）**并存**；系统「移除动画」/ animator scale 仍生效；回到前台时重新读取。

## 四、不变的部分

- 引擎仍与桌面 **2.206.0** 同源、行为不变：**28 目标 / 8 开关 / `2pyr-gen.json` 记录 7 项**；
  `cargo test --lib` 285 passed / 6 ignored（发布前复核）。
- **无转换行为 / 法律实质 / 权限 / 依赖 / 联网变化**：`legal/` 仅 PRIVACY 本机设置列表补「界面动画」，
  `LEGAL_REVISION` 保持 `2026-12-20`；EULA / PRIVACY / DISCLAIMER 生效日期不变；无新权限、无新依赖
  （不引入第三方动画库）、THIRD-PARTY 依赖表不变。
- 包名 `com.two.pyramid.converter`、仓库 `2-Pyramid-Studio/2-Pyramid-For-Android`、公开 debug keystore 签名与
  net 更新器不变；**2.3.x–2.5.x 可直接覆盖升级到 2.6.0**（设置 / 历史 / 固定输出目录保留；**不重新弹 OOBE**，
  仅本机法律接受版本仍为 `2026-12-20`）；2.2.0 及更早仍是不同应用。
- 更新器资产命名不变（`-pure.apk` / `-net.apk` + 各自 `.apk.sha256`）：**2.5.0 的 net 更新器可发现并升级到
  2.6.0**（仅手动、仅 Stable/Safe）。

## 五、安装 / 校验

发布资产（共 4 个）：`2-Pyramid-Android-2.6.0-pure.apk`、`2-Pyramid-Android-2.6.0-net.apk`，以及各自同名
`.apk.sha256`。下载对应构建后校验：

```bash
sha256sum -c 2-Pyramid-Android-2.6.0-pure.apk.sha256   # 或 -net 版
```

```powershell
Get-FileHash .\2-Pyramid-Android-2.6.0-net.apk -Algorithm SHA256
```

两个 APK 的 SHA-256 由 CI 构建后分别计算，随 Release 附带同名 `.apk.sha256` 并写在 Release 正文
（news 不写死哈希）。<!-- SHA256: CI-computed; see release body and .apk.sha256 assets -->

> **签名说明**：官方打包使用仓库内公开的 **debug keystore**（`tools/ci/debug.keystore`，Android 标准 debug
> 值），便于覆盖安装与自建包互操作；它不是发行级密钥，**任何人都能重签**。请只从本仓库 Releases 下载并用
> `.sha256` 校验；需要更强保证请从源码自行构建。

## 六、已知限制

- **未在真机验证**：动效实际观感、blur 性能、墨点时序、fade 与点击时序需真机确认；不同设备 / 厂商系统对
  animator scale 与「移除动画」的表现可能不同。建议在「界面动画」三档（开启 / 跟随系统 / 关闭）与系统
  「移除动画」下各走一遍首页 → 转换 → 历史 → 设置 → OOBE → 法律阅读器。
- **平台差异**：Android 12 系统 SplashScreen 无 logo FLIP；首页无模块切换 / SplitText；触屏无 hover；
  墨点为旧帧快照 + 逆遮罩（硬边圆），无桌面 CSS 的径向渐变过渡带与 320ms 颜色回退。
- **弹窗退场**：需调用方配合（不提前卸载、`dismiss(after)` 延后确认动作）；未改造的自定义弹窗不在此列。
- **减少动效**：装饰性动效（错峰 / blur / 墨点 / 进退出位移）移除或瞬时；加载 / 进度 / 按压反馈保留；
  弹窗等空间变化保留短 opacity 交叉。OOBE 回放不重置设置 / 历史 / 接受记录。
- 引擎既有边界不变：只输出 zip、只写固定输出目录、无 folder / CLI、无分析页；Bedrock 实验性；CIT 默认关闭；
  仅 arm64-v8a。

---

## English summary

**2.6.0** is a **motion / UI-only** release: every Android page now follows the desktop motion design. Theme,
accent-color and OOBE ↔ main-screen changes use a **4-dot ink reveal** (alternating top/bottom edges,
1080–1300 ms, `cubic-bezier(.45,.05,.25,1)`; instant fallback when snapshot capture fails or motion is
reduced). Page navigation cross-fades (enter 240 ms / leave 260 ms) with an enter/leave blur (4 px→0 / 0→10 px,
160 ms) and directional content stagger (460 ms, 40 + 42 ms × i, 22 px; Lazy lists only for the first screen
entry). Dialogs and sheets animate in/out (main 340 ms spring with scale .92→1 + Y 14→0, leave 160 ms;
quick 260/120; scrim 200/160), with a delayed `dismiss(after)` for confirm actions. Micro-interactions add press
scales (0.98 buttons / 0.92 icon buttons), 150 ms segmented-control color and CTA/nav press feedback. OOBE gets
whole-screen step ink reveals, a 380 ms progress-line fill and 460 ms/10 px content stagger; the legal reader
gets a 280 ms slide-in/200 ms fade-out shell and 200 ms + 6 dp document/language transitions.

Settings → Appearance gains **"Interface animations"** (**on / follow system / off**, default **follow system**,
key `motion_mode`), alongside the existing animation speed (slow / standard / fast). The three modes combine with
the system's "remove animations"/animator scale: decorative motion is skipped, state feedback (loading, progress,
press) is kept, and spatial changes jump with a short opacity cross-fade. **No engine, conversion-behaviour,
substantive-legal, permission, dependency or network changes**: engine still desktop 2.206.0, 28 targets /
8 toggles / 7 `2pyr-gen` switches, 285 tests; `legal/` only adds "Interface animations" to the PRIVACY settings
list and **`LEGAL_REVISION` stays `2026-12-20`**, so 2.5.x installs in place **without re-showing OOBE** (unless
replayed from Settings); no new runtime dependencies (no third-party animation library). 2.3.x–2.5.x install over
each other; a 2.5.0 net build discovers 2.6.0 via the unchanged asset naming. Known limits: not
device-validated (motion feel, blur performance, ink timing), no system-Splash FLIP / SplitText / hover, hard-edge
ink reveal vs. desktop radial gradient, and dialog exit needs caller cooperation. Verify the three animation
modes plus the system "remove animations" setting on a device.

**Install** — sideload from GitHub Releases (Android 12+, arm64-v8a); verify the published `.apk.sha256`; APKs use
the project's public debug keystore, not a distribution key.

---

完整变更记录见 [CHANGELOG.md](../CHANGELOG.md) · 动效设计与实现记录见 [docs/motion-2.6.md](./motion-2.6.md) · 法律文本见 [legal/EULA.md](../legal/EULA.md) 与 [legal/PRIVACY.md](../legal/PRIVACY.md)
