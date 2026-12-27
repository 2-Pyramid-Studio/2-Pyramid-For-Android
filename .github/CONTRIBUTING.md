# 贡献指南 / Contributing

> 本文件是 **GitHub 发现入口**。完整正文在 [legal/CONTRIBUTING.md](../legal/CONTRIBUTING.md)
> （English: [legal/en/CONTRIBUTING.md](../legal/en/CONTRIBUTING.md)）—— 请以那里为准，
> 本文件只列出 Android 仓库的快速检查清单与代码落点。

## 提交 PR 前请先跑 / Before opening a PR

```bash
# ── Rust（host 编译，Windows/Linux/macOS 均可）──────────────────────
cd convert-core
cargo test --lib                 # 279 passed / 6 ignored（真实包 E2E 需 AROM_REAL_PACK）
cargo test --test android_smoke  # 5 passed：facade 端到端（15→55（含 shaders 原样保留 / 2pyr-gen 5 项）/ gen-metadata / 15→97 / 15→1000 / InputNotFound）
cargo build --release --examples # host 差分 runner（可选）

# ── 法律资产（2.5.0 起；改 legal/ 后重跑生成器，再提交 assets/legal/）──
cd ..
python tools/sync-legal-assets.py --check

# ── Kotlin / APK（product flavor：pure / net）───────────────────────
cd 2fa-android
# 复用已生成的 .so + UniFFI binding，改 Kotlin 不必每次重编 Rust
SKIP_RUST_BUILD=true ./gradlew :app:compilePureDebugKotlin :app:compileNetDebugKotlin
SKIP_RUST_BUILD=true ./gradlew :app:assemblePureDebug :app:assembleNetDebug
# release 变体：:app:assemblePureRelease :app:assembleNetRelease
# 加 flavor 后没有 assembleDebug / assembleRelease，必须带 flavor 名（pure / net）。
```

**OOBE / 法律 / 固定输出目录规则（2.5.0 起）**：法律源在 `legal/`（中文）与 `legal/en/`（English），App 内
资产 `2fa-android/app/src/main/assets/legal/{zh,en}/` 由 `python tools/sync-legal-assets.py` 生成——改
`legal/` 后重跑并提交，**不要手改资产**，PR 前跑 `--check`；法律实质修订还需同步 `LEGAL_REVISION`。唯一
输出模式是用户选定的**固定 SAF 输出目录**（没有「跟随源文件」，不写回源包目录）；OOBE 与法律接受记录仅
本机保存；法律阅读器为自研（无 WebView / 第三方 Markdown 库），零新增运行时依赖。

**动效规则（2.6.0 起）**：动效令牌集中在 `ui/theme/Motion.kt`（页面 240/260、blur 10/4/160、错峰
460/42/40/22、弹窗 340/160、快捷 260/120、墨点 1080–1300ms 等）；复用 `ui/motion/{InkReveal,PageMotion,Press}.kt`
与 `BrandDialog` / `SegmentedControl` 等基础件，不要在页面硬编码时长；必须尊重「界面动画」三档
（开启 / 跟随系统 / 关闭）与系统 animator scale：装饰移除、状态反馈（加载 / 进度 / 按压）保留；不引入
第三方动画库；详见 [`docs/motion-2.6.md`](../docs/motion-2.6.md)。

**编辑排版规则（2.7.0 起）**：新字阶 4 档（`display` 32/600、`numeral` 34/600、`subheading` 16/600、
`reading` 14/27）仅用于 hero / 大编号 / 小节 / 法律长文，既有 8 档正文体系不动；`Paper.colors` 新
`accentWash` / `accentWashStrong` / `accentLine` / `deco` 只做选中底、层次与装饰；复用
`ui/components/Editorial.kt`（`Kicker` / `RulerLine` / `StairMark` / `CrosshairMark` / `IconTile` /
`LabelTile` / `MetaChip` / `MetricTile` / `InkStage`）、全局 `StageBackdrop`（页面不再自绘背景）与
`BrandHeader(compact, trailing)`；卡片 12dp 圆角、页面 20dp 边距；强调色只做锚点/选中，不铺满整页；无投影、
无蓝色、字重 ≤600；不硬编码颜色/尺寸、不引第三方 UI 库；详见 [`docs/ui-2.7.md`](../docs/ui-2.7.md)。

**着色器 / 转换开关规则（2.8.0 起，桌面 2.207.0）**：转换期**不做**着色器适配与删除——Java 转换原样保留包内
`shaders/` / `post_effect/`（Bedrock 转换仍剥离 Java-only 目录）；版本边保留但不再携带着色器任务；任务元数据
94→93；转换开关 **6 个**、`2pyr-gen.json` 记录其中 **5 个**；旧 `adapt_shaders` / `delete_shaders` 设置键不再
读取（残留值忽略）。**不要重新引入** `adapt_java_shaders` / `delete_shaders_folder` 任务或两个开关字段 / UI /
旧键读取。详见 [`docs/desktop-sync-2.207.md`](../docs/desktop-sync-2.207.md)。

**装饰标签规则（2.9.0 起）**：首页 / OOBE / 法律阅读器 / 设置不再使用 `WORKBENCH / 01`、`ARCHIVE`、`PREFERENCES`、
`ONBOARDING`、`FLOW`、`LEGAL /`、`NEXT /`、`READY` 等英文装饰眉题，装饰小标与分组标题统一用中文（状态条
「输出 / 队列 / 引擎」、设置「外观 / 转换 / 数据 / 引导与法律 / 开发者 / 关于」）；保留 `01`–`05` 编号、舞台块、
三指标、状态条数值、卡片、标尺与 `PURE` / `NET`、`core` 版本、`BUILD` 等技术标识；不改布局尺寸、动效与交互。

**更新器规则**：更新组件代码只能放在 `2fa-android/app/src/net/` 源集；`app/src/pure/` 只保留同签名的
`@Composable fun UpdaterEntry()` 空实现。**pure 构建必须在编译期完全排除 updater 与网络权限**
（`src/net/AndroidManifest.xml` 才声明 `INTERNET` / `REQUEST_INSTALL_PACKAGES`），两个 flavor 都必须能编译。
更新器只直接调用 GitHub Releases 公共 API，不引入第三方更新 SDK。

改到 **Rust（convert-core）** 时，除上面命令外还要重新生成 `.so` + UniFFI binding
（两者都已 gitignore，不提交）：

```bash
cmd /c tools\build-rust-android.bat arm64-v8a   # Windows
bash tools/build-rust-android.sh arm64-v8a      # Linux / macOS / CI
```

> **注释里禁止出现 `/*` 序列**（Rust doc 与 Kotlin KDoc 都算）：UniFFI 会把 Rust 文档注释原样写进
> Kotlin KDoc，而 Kotlin 支持嵌套块注释，一个 `/*` 会让生成的 `convert_core.kt` 语法崩坏。
> 写目录通配请用 `items/<name>.json` 这种形式。改完 binding 必须跑一次
> `:app:compilePureDebugKotlin :app:compileNetDebugKotlin`。

### 可选：与桌面 2.207.0 的产物差分

改动转换行为时，用 host 差分 runner 与桌面版 CLI 比对产物（条目集合 + 逐条目 SHA-256 + 压缩方法 +
`pack.mcmeta` 语义；忽略时间戳/顺序）：

```bash
cd convert-core
cargo run --release --example convert_cli -- \
  --convert ../_sync/fixtures/format15.zip --to 55 --out /tmp/out55
# 对照桌面 CLI：2-pyramid.exe --convert <zip> --to 55 --out <dir>
```

`_sync/` 下的 fixtures / reference 是本地验证资产（不入版本控制），生成方式见
[`docs/README.md`](../docs/README.md) 与对应同步记录（当前为 `docs/desktop-sync-2.207.md`）。
> 现有 oracle 仍是 2.206.0；2.207.0 移除着色器适配会改变带 shader 包的产物，2.206.0 oracle 不再适用，
> 本次**未重跑** 2.207.0 oracle（见 `docs/desktop-sync-2.207.md` §3/§4）。

## 版本号 / BUILD / 发版

- 版本号：`2fa-android/app/build.gradle.kts` 的 `versionName`；构建号：仓库根 `BUILD`（**构建只读不写**）。
  当前版本线 **2.9.0 / BUILD 29000**（引擎仍与桌面 2.207.0 同源：28 目标 / 6 开关 / `2pyr-gen` 5 项；2.9.0 为
  全应用装饰标签清理，不改布局 / 动效 / 交互与功能；2.8.0 移除转换期着色器适配/删除，开关 8→6、`2pyr-gen`
  7→5；2.6.0 动效、2.7.0 排版均为 UI 版本）。
- 自检：`python tools/set_version.py --check`（本地 Windows 用 `python`，CI 用 `python3`）。
  打 tag 前跑 `python tools/set_version.py --check --version Stable-<ver>`；另跑
  `python tools/sync-legal-assets.py --check` 与 `node tools/generate-android-brand.mjs --check`。
- 发布是显式动作：改 `BUILD` / 写 `CHANGELOG.md` 与 `docs/news-<ver>.md` →
  打渠道 tag（`Stable-*` / `Safe-*` / `Beta-*` / `UnStable-*`）→ `.github/workflows/release.yml` 构建
  `assemblePureRelease` + `assembleNetRelease`，为两个 APK 各自产出 `.sha256` 并发布（每版 4 个资产）。
- **不要**手动改 `version.properties` 或为构建号 `+1` —— 该机制已删除。

## 代码放哪里

| 内容 | 位置 |
|---|---|
| 转换任务实现（按角色分组） | `convert-core/src/natives/{eraser,architect,surgeon,reverse}/` |
| 任务元数据（名字 / 类型 / 阶段） | `convert-core/src/task_registry.rs` |
| 对象模型与引擎（调度 / 版本边） | `convert-core/src/arom/`（调度在 `arom/engine/`） |
| 包 I/O、生产编排、结构分析、产物差分 | `convert-core/src/pack/` |
| Bedrock ↔ Java 互转 | `convert-core/src/bedrock_convert/` |
| UniFFI facade / 进度 / Android 适配层 | `convert-core/src/{lib.rs,progress.rs,runtime.rs,logger.rs,image_utils.rs,commands/}` |
| 队列 / 前台服务 / UniFFI 桥 | `2fa-android/app/src/main/kotlin/com/two/pyramid/converter/{native,service,queue}/` |
| Compose 页面 / 组件 / 设计令牌 | `.../ui/{screens,components,theme}/` |
| 更新组件（仅 net flavor） | `2fa-android/app/src/net/kotlin/.../updater/`（`src/pure/` 只放同签名空实现） |
| 设置 / 历史持久化 | `.../settings/`、`.../history/` |
| OOBE / 法律阅读器 | `.../ui/screens/{OobeScreen,LegalScreen}.kt`、`.../ui/legal/`、`.../ui/components/MarkdownText.kt`（自研，零依赖） |
| 法律文本（中英） | `legal/*.md`、`legal/en/*.md` → 资产 `2fa-android/app/src/main/assets/legal/{zh,en}/`（`python tools/sync-legal-assets.py` 生成） |
| 品牌矢量源 + 生成器 | `brand/` + `tools/generate-android-brand.mjs`（说明：[`docs/brand.md`](../docs/brand.md)） |
| 文档 / 发版说明 / 同步记录 | `docs/`（索引 [`docs/README.md`](../docs/README.md)；发版说明 `docs/news-<版本>.md`） |
| Rust → `.so` + Kotlin binding 构建 | `tools/build-rust-android.{bat,ps1,sh}` |
| 版本 / 发布 | 根 `BUILD`、`tools/set_version.py`、`.github/workflows/` |

2.3.0 起 `applicationId` / `namespace` / Kotlin package 为 `com.two.pyramid.converter`
（旧 `com.twopyramid.twofa` 是另一个应用，不能覆盖升级；2.3.x–2.8.x 同包名，可直接覆盖升级到 2.9.0，
2.8.x 升级不重新弹 OOBE）；
net 更新器的仓库常量指向 `2-Pyramid-Studio/2-Pyramid-For-Android`。

**不要**提交生成物：`convert-core/target/`、`jniLibs/`、`2fa-android/app/src/main/kotlin/com/two/pyramid/converter/uniffi/uniffi/`、
`2fa-android/app/build/`、`*.apk`。**例外**：法律资产 `2fa-android/app/src/main/assets/legal/` 是生成物但**按约定
提交**（由 `sync-legal-assets.py --check` 守卫零漂移，不要手改）。转换器行为以桌面 2.207.0 为准；改引擎时优先
对齐桌面同路径文件做目录级 diff，不要凭感觉重写。

## 提交信息

英文祈使句 + conventional commits，例如：

```
fix(ui): keep dialog scrim warm on dark theme
feat(convert): expose CIT toggle in conversion options
docs: sync legal documents with Android distribution facts
```

一个 PR 聚焦一件事；无关格式化请单独提交。

其余规范（依赖、测试要求、贡献内容的许可）见 [legal/CONTRIBUTING.md](../legal/CONTRIBUTING.md)。
