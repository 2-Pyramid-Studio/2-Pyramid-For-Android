# 桌面 2.206.0 → 2.207.0 同步记录（Android 2.7.0 → 2.8.0）

> 本文件记录本次「桌面 2.207.0 → Android」增量同步的基准、内容、验证证据与边界。
> 上次同步见 [`docs/desktop-sync-2.206.md`](./desktop-sync-2.206.md)；发版说明见
> [`docs/news-2.8.0.md`](./news-2.8.0.md)；引擎差异细节以桌面 commit `471ce62` 为准（桌面仓库只读）。
> 执行前差异分析：本地 `_sync/` 没有单独的 2.207 报告（`_sync/desktop-sync-2.206-report.md` 及更早仍在），
> 本次直接对照桌面 `666b0e2..3f470d8` 的 diff 与桌面 `docs/news-2.207.0.md`。

## 1. 基准

| 项 | 值 |
|---|---|
| 桌面基准 | `2-Pyramid-Studio/2-Pyramid` `master` HEAD `3f470d8`（`release: 2.207.0 (BUILD 22070)`，2026-12-26） |
| 桌面上次同步点 | `666b0e2`（2.206.0，BUILD 22060） |
| 差距 | 5 个 commit：`cc451bb`（core 抽为独立 crate + CLI + C ABI + Python 绑定 + Fast-Pack 基准）、`4e0ff67` / `d66d046`（桌面 CI / 文档）、`471ce62`（**移除转换期着色器适配**，本次唯一转换行为变化）、`3f470d8`（发布 2.207.0，BUILD 22061→22070） |
| Android 同步前 | 分支 `sync/desktop-2.207.0` 起点 `6dc6c11`（v2.7.0 / BUILD 27000，已发布 `Stable-2.7.0`） |
| Android 同步后 | v2.8.0 / BUILD 28000 / `convert-core` 2.8.0（工作区改动，待 lead 提交 / 打 tag `Stable-2.8.0`） |
| 同步方式 | 转换行为按 `666b0e2 → 471ce62` 的目录级 diff 同步到 `convert-core/src`（保留 Android 适配点），并同步更新 `convert-core/tests/android_smoke.rs` 与 `convert-core/examples/convert_cli.rs`；桌面 2.207.0 的「core 抽库 / CLI / C ABI / CI」为桌面专属，不移植 |

> **范围说明**：桌面 2.207.0 包含两块内容——① 转换内核抽成独立 `two-pyramid-core` crate、新增 CLI / C ABI /
> Python 绑定 / Fast-Pack 基准（`cc451bb`）与桌面 CI（`4e0ff67` / `d66d046`）；② **移除转换期着色器适配与删除**
> （`471ce62`）。Android 侧 `convert-core` 本来就是独立 crate、已有 UniFFI facade 与自己的 `build.yml` /
> `release.yml`，因此本次只同步 ②（转换行为与开关）及 2.207.0 的版本口径；① 不移植、不影响转换行为。

## 2. 同步内容

### 2.1 引擎（convert-core 2.7.0 → 2.8.0）

- **移除转换期着色器适配与删除**（桌面 `471ce62`）：
  - 删除任务 `adapt_java_shaders`（`src/natives/surgeon/shader_adapt.rs`）与 `delete_shaders_folder`
    （`src/natives/eraser/drop_shaders.rs`）；`task_registry.rs` 元数据表 **94 → 93**，`adapt_java_shaders`
    从 `AUXILIARY` 移除；`natives/mod.rs` 去掉两个模块。
  - 删除 Bedrock 的 Java shader 结构转存（`src/bedrock_convert/shaders.rs`）；`j2b.rs` 不再复制 `.vsh` /
    `.fsh` 或生成 `materials/*.material` stub，`strip_java_only` 仍会剥离 `shaders` / `post_effect` 等
    Java-only 目录。
  - `arom/engine/conversion_maps.rs`：**版本边全部保留**（含 `6→7` 仍生成雪球贴图、`7→6` 空任务边、
    `22→32`、`32↔34`、`34↔42`、`42↔46`、`46↔55`、`69↔75`、`75↔84`、`84↔88`、`88↔97`、`97↔104` 与反向边），
    只移除边上的 `adapt_java_shaders`；Bedrock 边 `84/88/97/104 ↔ 1000` 不变。
  - `native_run.rs`：删除 `adapt_shaders` / `delete_shaders` 选项、`SHADER_ROOTS`、延迟删除 shaders、
    `deleted_shaders` 报表字段与相关测试；`plan_task_enabled` 不再处理 `adapt_java_shaders`。Java 转换
    不再改写或删除 `shaders/` / `post_effect/`（原样保留）。
  - **facade 契约**：`ConvertOptions` 移除 `adapt_shaders` / `delete_shaders`（**10 → 8 字段**）；`lib.rs`
    只调用 `process_zip_timed`（参数由 16 个减为 14 个；保留 Android 适配的 `ConversionOutcome`、三段进度
    埋点、Bedrock 源报 1000、`folder_output = false`）；`invoke_conversion::register_tasks` 参数 7 → 6
    （调用方为 `native_run` 的测试）。
  - **`2pyr-gen.json`**：`GenOptions` 移除两项（**7 → 5**：`fix_alpha_layers` / `convert_item_definitions` /
    `convert_cit` / `delete_cit` / `generate_content`）；`write_gen_metadata` 仍不是记录项；键集由测试钉住。
  - 旧配置键（`adapt_shaders` / `delete_shaders`）不再读取、被忽略；目标版本表与转换图连通性不变（仍 28
    目标，最新 26.4-26.4.1 / 104）。
  - **测试同步**：删除 6 个着色器专项用例（`shader_adapt.rs` 1、`bedrock_convert/shaders.rs` 2、`native_run.rs`
    3）；`scheduler.rs` 的两个着色器用例改名保留为 `forward_6_to_7_keeps_snow_task` /
    `reverse_7_to_6_edge_remains_registered`；`tests/android_smoke.rs` 删除 `facade_delete_shaders_removes_both_roots`，
    并在 15→55 用例新增「两棵 shaders 树逐字节原样保留 + `2pyr-gen.options` 恰 5 项」断言；`examples/convert_cli.rs`
    移除 `--delete-shaders`、report JSON 的 `adaptShaders` / `deleteShaders` 与帮助文本。
- **保留的 Android 适配点**：`native_run.rs` 的 pipeline 进度埋点；`pack/version_converter.rs` 的
  `ConversionOutcome`（`skipped` / `notes` / `source_version`）与三段进度；Bedrock 源报 1000；UniFFI
  `ConvertOptions` 字段顺序（`target_version`, `fix_alpha_layers`, `convert_item_definitions`, `convert_cit`,
  `delete_cit`, `generate_content`, `write_gen_metadata`, `output_naming`）；`process_zip_timed` 的
  `folder_output` 固定传 `false`；`build.rs` 默认 `BUILD_NUMBER` 与 crate 版本串。
- **未同步（桌面专属）**：`two-pyramid-core` crate 拆分、`Engine` facade、`2-pyramid-cli`、`two-pyramid-ffi`
  C ABI + 头文件、`bindings/python`、Fast-Pack 基准脚本/文档、桌面 CI workflow / PR 模板 / CODEOWNERS、
  `docs/library-api.md` / `ci.md` / `fastpack-benchmark.md`、桌面 `set_version.py` 调整、商店文案与安装器；
  另有 core `embed-assets`（内嵌 UImage）与「生成器版本由宿主注入」——Android 仍用运行时 `UImage` 目录与
  编译期注入的 2.8.0 / 28000（`2pyr-gen.json` 值一致），无需该改造。
- 版本：`convert-core` 2.7.0 → **2.8.0**；`build.rs` 默认 `BUILD_NUMBER` 27000 → **28000**；`Cargo.lock`
  的 `convert-core` 版本同步。

### 2.2 Android 端（Kotlin / UI）

- **改动文件（9 个）**：`native/RustNative.kt`、`settings/ConvertOptions.kt`、`settings/SettingsRepository.kt`、
  `ui/Texts.kt`、`ui/screens/{ConvertScreen,HomeScreen,OobeScreen,SettingsScreen}.kt`、`ui/viewmodel/HomeViewModel.kt`；
  无其它 Kotlin / res 改动（`LegalDocs`、`OobeScreen` 版本 MetaChip 取值等未动）。
- **移除两个着色器开关**：`ConvertOptions` 删除 `adaptShaders` / `deleteShaders`（含 `hasDestructive` 仅剩
  `deleteCit`）；`SettingsRepository` 删除两个 key、两个 setter、`init` / `reset` 中的读写（旧
  `adapt_shaders` / `delete_shaders` 键不再读取，残留值被忽略）；`RustNative.toUni()` 去掉两个字段；
  `ConvertScreen` 移除两行开关、「彻底删除 shaders」二次确认与 `DangerKind` 分支（危险确认只剩删除 CIT）；
  `Texts` 删除对应文案；`SettingsScreen` 的选项摘要去掉着色器项。
- **计数**：`HomeScreen` 墨色舞台块指标 `8 → 6`；`OobeScreen` 欢迎步 2×2 能力卡 `8 → 6` 并更新文案、
  偏好步提示去掉「着色器适配」；`HomeViewModel` 注释同步。
- **不变**：2.5.0 OOBE / 6 份法律阅读器 / 固定输出目录、2.6.0 全页面动效与「界面动画」三档、2.7.0
  Editorial 排版 / 视觉；无新权限 / 依赖 / 联网（设置项仅移除两个着色器开关）；`LEGAL_REVISION` 保持
  `2026-12-20`。
- **升级路径**：2.3.x–2.7.x 同包名直接覆盖升级；2.7.x 不重弹 OOBE；2.7.0 net 更新器可发现 2.8.0；包名 /
  仓库 / 签名 / 更新器不变。

### 2.3 版本、法律与文档

- **版本 / BUILD**：`tools/set_version.py --set 2.8.0 --build 28000` → `2fa-android/app/build.gradle.kts`
  `versionName = 2.8.0`、README 徽章 `version-2.8.0`、`BUILD` = 28000；`convert-core/Cargo.toml` 2.8.0、
  `build.rs` 默认 `BUILD_NUMBER = 28000`、`Cargo.lock` 同步。
- **法律（`legal/` 中英各 6 份 → `assets/legal/{zh,en}/` 重新生成）**：
  - `EULA.md` / `PRIVACY.md`（中英）：`2pyr-gen.json` 记录项 七个 → **五个**（图层修复、物品定义升级、
    OptiFine CIT 转换、彻底删除 CIT、内容生成）；`write_gen_metadata` 仍不记录。
  - `DISCLAIMER.md`（中英）：不再把「着色器」列为被改写对象；明确「Java 着色器不做版本适配，可能在目标版本
    失效或导致客户端崩溃」。
  - `SECURITY.md`（中英）：支持版本 → **2.8.x / 2.7.x / 2.6.x / 2.5.x / 2.4.x 及更早**；着色器改为
    文本 / JSON 处理（Java 不再改写或删除，Bedrock 仍剥离 Java-only 目录）；输入解析边界改引桌面 2.207.0。
  - `CONTRIBUTING.md`（中英）：引擎 2.206.0 → 2.207.0；版本线 → **2.8.0 / BUILD 28000**；开关数 八 → 六；
    差分基线 → 2.207.0；补「不做转换期着色器适配 / 删除」约定。
  - **生效日期全部保持 `2026-12-20`、`LEGAL_REVISION` 保持 `2026-12-20`**：本次只收窄 `2pyr-gen` 记录项，
    无新增采集 / 权限 / 联网 / 义务；桌面 2.207.0 同样只改开关数、未改其法律生效日期（`2026-10-24` 等）。
    → 2.7.x 升级不重新弹 OOBE。若维护者要求把此次变更视为实质修订，可后续统一改生效日期 + 同步
    `SettingsRepository.LEGAL_REVISION`（Kotlin）并重跑 `sync-legal-assets.py`。
  - `legal/` → `assets/legal/{zh,en}/` 由 `tools/sync-legal-assets.py` 重新生成（12 份一致）。
- **文档**：新增 `docs/news-2.8.0.md`、`docs/desktop-sync-2.207.md`；更新 README（中英）、AGENTS、
  `docs/README.md`、`.github/CONTRIBUTING.md`、`.github/SECURITY.md`；`convert-core/PORT-NOTES.md` 新增 **§16**
  （桌面 2.206.0 → 2.207.0 增量）；历史记录（`news-2.6.0/2.7.0`、`ui-2.7.md`、`motion-2.6.md`、`oobe-2.5.md`、
  `desktop-sync-2.203/2.204/2.206.md`）保留当时数值，不追改。

## 3. 验证证据

> 环境：Windows；`CARGO_TARGET_DIR=E:\DevCaches\rust-target`；未提交、未打 tag（由 lead 收尾）。以下命令在
> 最终工作区状态执行；Kotlin / APK 部分为 android-engine 与 android-ui 的实测记录。

- **host Rust**：
  - `cargo test --lib` → **279 passed；0 failed；6 ignored**（2.7.0 为 285 passed；少 6 个着色器适配 / 删除相关
    用例；`native_run` / `conversion_maps` / `task_registry` / `gen_metadata` / `bedrock_convert` 等测试同步更新）。
  - `cargo test --test android_smoke` → **5 passed；0 failed**（2.7.0 为 6；`facade_delete_shaders_removes_both_roots`
    删除，第一用例新增断言：两棵 shaders 树**逐字节原样保留**、`2pyr-gen.options` 恰为 5 项且不含两个旧键）。
  - `cargo check --all-targets` → 通过（既有 warnings；`tests/android_smoke.rs` 新增 1 个 `unused variable` warning，
    不影响结果）；`cargo build --release --examples` → 通过（`convert_cli --help` 已无 `--delete-shaders`）。
  - `grep -ri tauri convert-core/src` → 空；`convert-core/src` 中 `adapt_shaders` / `delete_shaders` 仅剩
    `task_registry.rs` 的 2.207.0 历史注释；`tests/android_smoke.rs` 仅剩「不应存在」断言。
- **版本 / 法律 / 品牌一致性**：
  - `python tools/set_version.py --check --version Stable-2.8.0` → **6 项通过**（tag / versionName 2.8.0 /
    BUILD 28000 / versionCode 动态读取 / README 徽章 / `docs/news-2.8.0.md`）。
  - `python tools/sync-legal-assets.py` → 写入 10 份、未变化 2 份（THIRD-PARTY-NOTICES 中英未改）；`--check` →
    **12 份一致，0 缺失 / 0 不同 / 0 多余**。
  - `node tools/generate-android-brand.mjs --check` → 11/11 文件、path 数、adaptive icon、splash 全部一致。
- **`.so` / binding / Kotlin / APK**（android-engine + android-ui 实测）：
  - `tools/build-rust-android.bat arm64-v8a` → exit 0（31.46s）；`libconvert_core.so` 重建为 **6,831,152 B**
    （2026-12-26 17:03）；UniFFI 0.32.0 binding 重新生成（`ConvertOptions` 8 字段，`adaptShaders` /
    `deleteShaders` 0 命中）。
  - `SKIP_RUST_BUILD=true ./gradlew :app:compilePureDebugKotlin :app:compileNetDebugKotlin` → **BUILD SUCCESSFUL
    in 15s**（唯一警告：既有 `MarkdownText.kt:426` `ClickableText` deprecated，与本次无关）。此前的失败仅为
    旧 binding 仍要求传两个已删除字段，重新生成后消失；生成文件未手改。
  - `SKIP_RUST_BUILD=true ./gradlew :app:assemblePureDebug :app:assembleNetDebug` → **BUILD SUCCESSFUL in 8s**；
    `app-pure-debug.apk` **63,914,582 B**、`app-net-debug.apk` **63,997,097 B**（2026-12-26 17:03）。
  - **未做**：release APK（`assemblePureRelease` / `assembleNetRelease`）与发布签名包、真机安装、更新器实测
    ——由 lead / 发布阶段执行。
- **静态检查**：`legal/`（tracked，排除历史发版说明）中已无 `adapt_shaders` / `delete_shaders` / 七开关 /
  2.206.0 当前口径；tracked Kotlin（排除 gitignored 生成 binding）对 `adaptShaders` / `deleteShaders` /
  `adapt_shaders` / `delete_shaders` / `着色器` / `shader` 均 0 命中；`.github/CONTRIBUTING.md`、
  `.github/SECURITY.md`、`convert-core/PORT-NOTES.md` §16 已同步到当前口径；README / AGENTS / `docs/README.md` /
  `docs/news-2.8.0.md` 的当前状态数字为 28 目标 / 6 开关 / 2pyr-gen 5 项 / 2.8.0 / BUILD 28000 / 桌面 2.207.0。
  host 单测与 smoke 的验证数字见上；`set_version.py --check`、`sync-legal-assets.py --check`、
  `generate-android-brand.mjs --check` 全部通过。
- **未做**：真机验证；**2.207.0 host 差分 oracle**（原因与后续见 §4.2）；APK 手工安装 / 更新器实测。

## 4. 已知差异 / 后续

1. **默认产物相对 2.7.0 会变化**（带 `shaders/` / `post_effect/` 的包不再被适配或删除）——桌面 2.207.0 的
   预期行为，不是回归；不带着色器的包除 `2pyr-gen.json` 少两个键外不变。
2. **未重跑 2.207.0 host 差分 oracle**：`_sync/reference/` 仍只有 2.204.0 / 2.206.0 oracle；由于移除着色器
   适配会改变带 shader 包的产物，2.206.0 oracle 不再适用。本次以 host 单测 + smoke（含「shaders 原样保留」
   / `2pyr-gen` 5 项断言）+ Kotlin 编译 / debug APK 为证据；**发布前或后续改转换行为时建议重建 2.207.0
   oracle 与 runner**。
3. **桌面专属能力未移植**：Android 仍 zip-only、无 CLI / C ABI / Python 绑定 / 独立 core 公开 API / 分析页 /
   文件夹输出 / 性能档位；Android 的 UniFFI facade 与 `.so` 继续作为唯一桥接。
4. **`convert-core/PORT-NOTES.md`**：已新增 **§16**（2.207.0 增量：删除任务/边保留/facade 10→8/`2pyr-gen`
   7→5/测试 279+5/Kotlin 编译与 `.so` 证据/边界）；后续同步仍按目录级 diff 维护。
5. **`.github/CONTRIBUTING.md` / `.github/SECURITY.md`**：已同步到 2.8.0 / 2.207.0 / 6 开关 / smoke 5 passed /
   支持版本线 2.8.x；`.github/workflows` 无硬编码旧版本或开关（已 grep）。`legal/` 与 README 为权威正文。
6. **真机未验证**：本次未改视觉 / 动效 / OOBE / 固定输出目录 / 更新器；2.5.0–2.7.0 既有的真机验证项
   （OOBE 交互、SAF、动效、排版、更新器）仍待真机走查；2.8.0 的开关精简与 `2pyr-gen` 5 项可在真机转换后
   从产物 JSON 核对。
7. **法律生效日期**：已与维护者确认保持 `2026-12-20`（与桌面 2.207.0 做法一致：仅收窄 `2pyr-gen` 记录项、
   无新增采集 / 义务，2.7.x 升级不重弹 OOBE）；若未来把该类变更改判为实质修订，需统一改 6 份法律生效日期 +
   `SettingsRepository.LEGAL_REVISION`（Kotlin）并重跑 `sync-legal-assets.py`。
8. **发布动作由 lead 执行**：本分支未 commit / push；发布时 commit → push → tag `Stable-2.8.0` → release
   workflow 构建两个 APK + 各自 `.apk.sha256`（标题 `2-Pyramid for Android Stable 2.8.0-BUILD28000`）。
