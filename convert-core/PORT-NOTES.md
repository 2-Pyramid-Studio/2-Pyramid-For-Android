# convert-core M3 引擎移植报告（T1 / L2+L3）

| 项 | 值 |
|---|---|
| 日期 | 2026-10-31 |
| 桌面基准 | `2pyr-desktop/code` HEAD `3dd0e45`（2.203.0 + Unreleased），全程只读 |
| 目标 | `2pyr-For-Android/convert-core`（分支 `sync/desktop-2.203`，未提交） |
| 状态 | ✅ host `cargo check` / `cargo test --lib` / `cargo build --release` / facade smoke 全绿；`grep -ri tauri src` 为空 |
| 说明 | 本文是引擎移植的**事实记录**，供 L7 文档与后续与桌面 diff 使用；`_sync/reports/` 的 L3 报告由 Lead/verify-build 汇总 |

---

## 1. 移植文件清单

### 1.1 整体搬运（桌面 `src-tauri/src` → `convert-core/src`，算法零重写）

| 来源 | 文件数 | 行数 | 说明 |
|---|---:|---:|---|
| `arom/` | 15 | 6,535 | A-ROM 对象模型 / BFS 调度 / conversion_maps / 序列化 / pathview / limits |
| `natives/` | 53 | 11,140 | 46 个原生转换任务 + `architect/item-definitions.json`（488,306 B，`include_str!` 必须同目录） |
| `pack/` | 5 | 4,067 | `io` / `analysis`（生产调用）/ `diff`（测试 20+ 处）/ `version_converter`（生产入口） |
| `bedrock_convert/` | 11 | 3,800 | j2b / b2j / metadata / shaders / textures / skybox / ui / potions |
| `color/` | 3 | 180 | HSV 工具（原 `color_utils` 的替代） |
| 根：`chest_region.rs` | 1 | 107 | 箱子贴图区域变换 |
| 根：`gen_metadata.rs` | 1 | 411 | `2pyr-gen.json` |
| 根：`scale_factor.rs` | 1 | 54 | 分辨率倍率采样 |
| 根：`native_run.rs` | 1 | 3,368 | 驱动（`run_native` / `MixedRunOptions` / `MixedRunReport` / `native_for`） |
| 根：`task_registry.rs` | 1 | 231 | 90 项任务元数据 |
| 根：`invoke_conversion.rs` | 1 | 55 | 桌面空壳（保留 `register_tasks` 以兼容测试调用点） |

### 1.2 Android 适配层（新写 / 改写，非桌面拷贝）

| 文件 | 行数 | 内容 |
|---|---:|---|
| `lib.rs` | 281 | UniFFI facade 重写：`ConvertOptions` / `ConvertRequest` / `ConvertReport` / `ConvertProgress` / `convert_zip` + 保留 `init_runtime` / `get_recent_logs` / `set_dev_mode` / `is_dev_mode` / `convert_core_version` / `ConvertError` |
| `progress.rs` | 242 | **新写**：全局 `ProgressSink`、三段权重、单调钳制、节流、RAII 清理 |
| `commands/mod.rs` + `commands/config.rs` | 72 | 内存态 `AppConfig{output_naming}` + `read_config_file()`（桌面唯一引擎读取点 `version_converter.rs:524`） |
| `image_utils.rs` | 113 | 保留 `paste_region` / `swap_and_mirror` + 新写 `get_uimage_path()`（Android 语义） |
| `runtime.rs` | 87 | `RuntimePaths` 增加 `temp_dir`（app cache）+ `temp_dir()` 访问器 |
| `build.rs` | 28 | 注入 `cargo:rustc-env=BUILD_NUMBER`（默认 `21000`，`BUILD_NUMBER` 环境变量可覆盖） |
| `logger.rs` | 169 | **未改**（4 个日志宏早已存在，引擎 150 处调用零改动） |

### 1.3 删除的旧结构（可从 git HEAD `519f904` 恢复）

`src/converters/`（98 文件）、`src/hurray/`（8）、`src/overlay/`（1）、旧 `src/color_utils.rs`、旧 `src/invoke_conversion.rs` / 旧 `src/lib.rs`（覆盖）。

### 1.4 依赖改动（`Cargo.toml`）

| 变更 | 值 | 理由 |
|---|---|---|
| 新增 | `sha2 = "0.10"` | `arom/pathview.rs` / `native_run.rs` 逐条目 SHA-256 |
| 新增 | `flate2 = "1.0"` | `arom/source.rs` 的 `DirSource::crc32`（`pack::diff` 用） |
| 修改 | `panic = "abort"` → `"unwind"` | UniFFI 0.32 `catch_unwind` 的异常边界；引擎有 14 处 `unwrap/expect`（CONTRACT §9-6） |
| 保持 | `image`(png,jpeg) / `zip`(deflate) / uniffi 0.32 / crate-type 三件套 | 与桌面差异只影响 zip 时间戳（差分按内容口径，见报告 S16/S7） |
| 保持 | version `2.0.0` | **L7（task-8）统一升到 2.1.0**；届时 `gen_metadata.generator_version` / Bedrock manifest 自动跟随 |

---

## 2. 适配点（与桌面的逐项差异）

1. **日志宏（零改动）**：`logger.rs:177-195` 已有与桌面同名同签名的 `log_debug/info/warn/error`（CONTRACT §9-1）。
2. **`commands::read_config_file()`**：桌面读 JSON 配置文件的 20+ 字段；Android 只保留 `output_naming` 的内存态。facade 每次 `convert_zip` 前 `set_output_naming(options.output_naming)`。
3. **`image_utils::get_uimage_path()`**：桌面走资源解析 + 用户目录 + **找不到时创建默认目录/README**；Android 只认 `runtime::uimage_dir()`：
   - 未注入 / 目录不存在 / 目录为空 → `Err`（引擎 7 个调用点已有 "UImage not available, skip" 分支）；
   - **不创建目录、不写文件**（避免污染 Android filesDir）。
4. **进度（新写，桌面没有）**：`crate::progress` 全局 sink；
   - 权重：`extract 0.00–0.12` / `pipeline 0.12–0.90`（phase = 任务名；并行批用阶段名）/ `output 0.90–1.00`；
   - 埋点：`pack/io.rs`（解压每 50 条、重打包每 10 条）、`native_run.rs`（早/并行/串行段 + 序列化前 `output_started`）、`arom/serialize.rs::write_zip`（每 64 条）、`version_converter.rs`（相位边界兜底）；
   - 线程安全（Mutex，回调在锁内执行保证顺序）、**单调不回退**（并行/串行交替被钳制）、同 phase 最小步长 0.002 节流；未注册 sink 时零成本（静态分支）。
   - RAII `SinkGuard`：Ok / Err / panic unwind 三条路径都清理。
   - `io::repack_resource_pack` 也用于 Bedrock 源预检（b2j 之前），用 `output_started` 门控避免把 0.12→0.90 提前跳死。
5. **`runtime::temp_dir` + `TMPDIR`**：`init_runtime` 增加第 4 参数 `temp_dir`（Kotlin 传 `cacheDir`），并在注入时 `std::env::set_var("TMPDIR", …)` 兜住引擎内 4 处直接 `std::env::temp_dir()`（CONTRACT §9-7）。
6. **rayon 线程预算（Android 增强）**：`init_runtime` 建全局池 `min(4, available_parallelism)`；桌面由命令层建池，Android 没有该层（报告 S21）。注意：`build_global` 只能成功一次，已建池则忽略。
7. **`BUILD_NUMBER`**：`build.rs` 注入 `21000`（`BUILD_NUMBER` 环境变量可覆盖）；桌面由构建脚本写入。
8. **`process_zip_timed` 返回值扩展（Android 适配点，与桌面差异）**：
   - 桌面：`Result<(String, ConversionTiming), String>`，`MixedRunReport.skipped/notes` 被丢弃（只写日志）；
   - Android：`Result<ConversionOutcome, String>`，`ConversionOutcome{output_path, timing, source_version, skipped, notes}`；
   - `source_version`：Bedrock 源报告 **1000**（管线内部 b2j 后是中间态 97）；
   - 文件头已标注「Android 适配点，与桌面差异」，未来 diff 只需看该段。
9. **UI 框架名清理**：`arom/error.rs`、`pack/mod.rs`、`pack/version_converter.rs` 的 3 处注释已中性化；`grep -ri tauri src` 为空（验收项）。
10. **`fix_alpha_layers`**：保留字段并透传，桌面已是死开关（任务在 `AUXILIARY`、不在任何计划边）→ 行为 no-op（CONTRACT §9-4）。
11. **`adapt_shaders`**：计划级过滤（`native_run::plan_task_enabled` 过滤 `adapt_java_shaders`），非任务内早退（CONTRACT §9-5）。
12. **`NativeSwitches::all()`**：`process_zip_timed` 内显式设置（`mopts.native = NativeSwitches::all()`），不依赖 `MixedRunOptions::default()`（后者是 `none()`，会报 "no native implementation registered"，§9-5）。
13. **清理策略**：不设置 `CleanupMode::Detached`（默认 `Background`）；`Detached` 分支的 `rm -rf` / `cmd rmdir` 代码保留但 Android 永不进入（报告 S11）。

---

## 3. facade 契约（已由真实 binding 生成验证）

Rust 端（`lib.rs`）→ 用本地 `uniffi-bindgen generate --library target/release/convert_core.dll --language kotlin` 实测生成成功（62,795 B `convert_core.kt`，package `uniffi.convert_core`），关键签名：

```kotlin
data class ConvertOptions(
    var targetVersion: UInt,          // u32 → UInt
    var fixAlphaLayers: Boolean,
    var adaptShaders: Boolean,
    var deleteShaders: Boolean,
    var convertItemDefinitions: Boolean,
    var convertCit: Boolean,
    var deleteCit: Boolean,
    var writeGenMetadata: Boolean,
    var outputNaming: String?,        // Option<String>
)
data class ConvertRequest(var inputZip: String, var outputDir: String, var options: ConvertOptions)
data class ConvertReport(
    var outputPath: String, var sourceVersion: UInt, var targetVersion: UInt, var logPath: String,
    var skipped: UInt,                // u32 → UInt
    var notes: List<String>,
    var elapsedMs: ULong,             // u64 → ULong（!!）
)
interface ConvertProgress { fun onProgress(progress: Double, phase: String) }   // callback interface
fun convertZip(req: ConvertRequest, progress: ConvertProgress): ConvertReport
fun initRuntime(logDir: String, appDataDir: String, uimageDir: String, tempDir: String)  // 4 参
fun getRecentLogs(limit: UInt): List<String>
fun setDevMode(enabled: Boolean) / isDevMode(): Boolean / convertCoreVersion(): String
```

`ConvertError`：`InputNotFound{path}` / `BedrockNotSupported`（保留兼容，不主动抛）/ `Conversion{msg}` → Kotlin `ConvertException` 子类。

**给 android-ui 的注意点**：
- `targetVersion` 是 `UInt`（旧契约也是），`skipped` 是 `UInt`，**`elapsedMs` 是 `ULong`**（`report.elapsedMs.toLong()`）；
- `initRuntime` 现在是 **4 参数**（第 4 个传 `cacheDir.absolutePath`），`TwoFAApp.kt` 需同步改；
- 回调从 **Rust worker 线程**（rayon / 主调线程）触发，Kotlin 实现需线程安全；只做 UI 状态更新、不要回调里再调 Rust；
- progress 的 `phase`：`extract` / 任务名（如 `delete_font_folder`；并行批时为阶段名如 `architect`）/ `output`；fraction 已单调，UI 可直接用；
- `notes` 是「跳过原因 + 普通进展」混合，**不要统一标注为“跳过”**（报告 S17）。

---

## 4. 测试与忽略清单

- `cargo test --lib`：**220 passed / 0 failed / 6 ignored**（桌面 227 个 `#[test]` 中与本 crate 有关的部分全量可跑；另有新增适配层单测 4 个）。
- **6 个 ignore 全部来自桌面原样保留**（CONTEXT §9-2：5 个真实包 + 1 个计时），无新增 ignore：

| 用例 | 忽略原因 |
|---|---|
| `arom::serialize::tests::real_pack_roundtrip_matches_old_pipeline` | 需要 `AROM_REAL_PACK` 真实包（桌面开发机路径），Android 仓库无该 fixture |
| `arom::source::tests::handle_pool_vs_reopen_timing` | IO 计时稳定性用例（桌面机器相关，CI 上不稳定） |
| `native_run::tests::native_output_dir_matches_zip_on_a_real_pack` | 同上，需要真实包 |
| `native_run::tests::real_pack_absolute_output_is_pinned` | 同上 |
| `native_run::tests::real_pack_content_baseline_is_frozen` | 同上（冻结内容基线只能报告不能重生成） |
| `native_run::tests::trace_stepwise_on_a_real_pack` | 同上 |

- **facade smoke test**（`tests/android_smoke.rs`，6 个用例全绿）：程序化合成 format 15 小包（含 60 个带 `custom_model_data` 的 `models/item/*.json`、两棵 shaders 树、两棵 CIT 源目录）：
  1. 15→55：`pack.mcmeta.pack_format==55`、`items/*.json` ≥46（实生成 60 个中参考表命中的部分）、`2pyr-gen.json` 字段正确（source 15 / target 55 / options 六个开关 / `generator_build==env!("BUILD_NUMBER")`）、shaders 默认保留、进度回调 extract+任务名+output 且单调到 1.0；
  2. `write_gen_metadata=false` → 无 `2pyr-gen.json`，物品定义仍生成；
  3. `delete_shaders=true` → `shaders/` 与 `assets/minecraft/shaders/` 整棵消失；
  4. 15→97：`min_format [97,0]` / `max_format [97,1]`，无 `pack_format`/`supported_formats`；
  5. 15→1000：产物 `.mcpack` + 根 `manifest.json`；
  6. 输入不存在 → `ConvertError::InputNotFound`。

---

## 5. 验证证据（host Windows，Rust 1.92.0）

```
cd 2pyr-For-Android/convert-core
cargo check                     # exit 0, Finished dev profile   (58 warnings, 0 errors)
cargo test --lib                # exit 0  test result: ok. 220 passed; 0 failed; 6 ignored
cargo test --test android_smoke # exit 0  test result: ok. 6 passed; 0 failed
cargo build --release           # exit 0  Finished release profile；convert_core.dll 5,500,928 B
grep -ri tauri src              # 无输出（PASS）
```

- 58 个 warning：全部是 `dead_code` / `unused_import` 类（桌面命令层/CLI 才用到的 API 在 Android 没有被调用）——**有意不修**，保持与桌面源码最小 diff，便于未来按结构同步。
- 本机 `uniffi-bindgen` 对 host dll 的生成验证通过（见 §3），bindings 的正式生成仍由 verify-build 在 aarch64 `.so` 上执行（task-5）。

---

## 6. 已知差异 / 缺口（写进 L7 文档）

| # | 项 | 状态/影响 |
|---|---|---|
| 1 | **UImage 资源不打包**（Android `assets/UImage` 为空） | 7 组依赖 UImage 的生成任务走既有 skip 分支 → 产物与桌面参考有预期差异（报告 D6/S25）；`get_uimage_path` 语义 = 非空目录才 Ok |
| 2 | `process_zip_timed` 返回结构扩展（`ConversionOutcome`） | 与桌面源码的**有意差异**；文件头已标注，未来 diff 时跳过该函数头部即可 |
| 3 | `fix_alpha_layers` no-op | 桌面同样（字段保留、2pyr-gen 开关字段仍在） |
| 4 | `perf.rs` 未移植 | 引擎 0 引用；rayon 线程预算改在 `init_runtime` 固定 4 线程（与桌面"性能档位"不同） |
| 5 | `TempDir::into_path` deprecated 警告等桌面遗留 warning | 保持原样不修 |
| 6 | `convert-core` 版本仍 2.0.0 | L7（task-8）升 2.1.0；届时 `2pyr-gen.json.generator_version` 才变 2.1.0 |
| 7 | release profile 由 `abort` 改 `unwind` | `.so` 体积略增（预计 <2%），换取 UniFFI 异常边界 |
| 8 | `image` features 仍 png+jpeg（桌面默认全格式） | 引擎只用 PNG/JPEG 编解码；其它格式贴图按既有 `let Ok(..) else` 跳过（报告 S16） |
| 9 | zip 时间戳 | Android `zip` 无 `time` feature → 产物容器时间戳与桌面不同，内容口径一致（差分按 S7） |
| 10 | 桌面 `process_extracted_dir_only` / `convert_resource_pack` / `process_zip` | 保留（编译 + 单测覆盖），Android facade 不走它们 |

---

## 7. host 差分 runner（task-9，`examples/convert_cli.rs`）

用途：在**本机（host）**跑「Android 这份引擎」的转换产物，与桌面 2.203.0 CLI 的参考产物做
逐条目差分（L6 核心证据）。它不是另一个实现——内部完全走与 Android 相同的
`convert_zip` → `process_zip_timed` → `run_native` 路径；输出命名/冲突策略由引擎内
`build_output_path` 决定，与桌面一致。

```powershell
cd D:\develop\2pyr\2pyr-For-Android\convert-core
cargo build --release --examples        # 产出 target\release\examples\convert_cli.exe

# 例：fixture 15 → 55，写机器可读报告
cargo run --release --example convert_cli -- `
  --convert D:\develop\2pyr\_sync\fixtures\fixture-f15.zip --to 55 `
  --out $env:TEMP\2pyr-diff\f15-55 --report $env:TEMP\2pyr-diff\f15-55.json

# 差分（桌面参考产物由 verify-build 的 run_reference.ps1 生成在 _sync\reference\no-uimage\）
python D:\develop\2pyr\_sync\compare.py `
  D:\develop\2pyr\_sync\reference\no-uimage\f15-to-55-default\artifact.zip `
  "$env:TEMP\2pyr-diff\f15-55\[Java 1.21.5]fixture-f15.zip"
```

参数（与桌面 CLI 对齐）：`--convert <zip>`（唯一入口）、`--to <55|97|1000|标签>`（缺省 97）、
`--out <dir>`（缺省=输入包目录）、`--cit`、`--delete-shaders`、`--no-item-definitions`、
`--delete-cit`、`--no-gen-metadata`、`--naming <模板>`（默认 `[Ver][Name]`，与桌面
`build_output_path` 一致）、`--report <json>`、`--uimage <dir>`、`--progress`。
`--fast` 仅为桌面脚本兼容而接受，**只告警不生效**（Android 生产口径固定 `run_gui_surgeon=true`）；
与桌面 CLI 差分时两边都不要传 `--fast`。

**默认 UImage 为空目录**（模拟 Android 无 UImage assets），正好对齐 verify-build 的
`_sync/reference/no-uimage` 参考集；需要排除 UImage 差异时显式传 `--uimage <桌面 UImage 目录>`。

### 7.1 本机实测（2026-10-31）：15/15 差分 PASS

对 `_sync/reference/no-uimage/` 全部 15 个参考 case 用本 runner 重跑 + `compare.py` 比对：
**15/15 PASS，unexplained=0**（唯一 known diff 是 `2pyr-gen.json` 的 volatile 字段：
generated_at / generator_version / generator_build）。
覆盖：fixture-f15 → 55/97（default / --cit / --delete-shaders / --no-item-definitions /
--no-gen-metadata / cit+delete-shaders）、fixture-f1 → 55/97/1000、TapL 16x → 55/97/1000/97+delete-shaders。
`pack.mcmeta` 全部 `semantic_equal=True`（多数同时 byte_equal）。TapL→97 约 1.8s（release, host）。

---

## 8. 下一步（不在本任务范围）

1. **verify-build / task-5**：`cargo ndk --target aarch64-linux-android --platform 31 … build --release` → `uniffi-bindgen generate --library libconvert_core.so --language kotlin --out-dir …/uniffi`；本 crate 的 `.cargo/config.toml` 已把 aarch64 rustflags 指向 staged rust-std，勿动。
2. **android-ui / task-6**：按 §3 的 binding 类型改 `RustNative.kt`（4 参 `initRuntime`、`UInt`/`ULong`、回调接口）与 `TwoFAApp.kt`（传 `cacheDir`）。
3. **L6 差分**：以桌面 CLI（`--convert`）为 oracle，按 `_sync` 报告 S7 口径比对；UImage 差异按任务白名单归因。
4. **L7**：`convert-core/Cargo.toml` version → 2.1.0；README/AGENTS 更新（46 原生任务 / 26+1 版本 / 2.1.0）。

---

## 9. 集成收口记录（2026-10-31，L6/L7 阶段回填）

§8 的「下一步」已全部完成，以下是实施期新增的坑与最终状态（含对前文的更正）：

### 9.1 更正：`.cargo/config.toml` 的 aarch64 sysroot 覆盖已被移除

§8.1 说「已把 aarch64 rustflags 指向 staged rust-std，勿动」是**当时**的状态；该 staging 目录
（`%USERPROFILE%\Downloads\rust-std-staging2`）已不存在，保留覆盖会导致 `error[E0463]: can't find crate for core`。
现改为**不覆盖 sysroot**（rust-std 已 stage 在 rustup toolchain 的 `lib\rustlib\aarch64-linux-android\` 内，
`cargo check --target aarch64-linux-android` 可过）；备份在 `_sync/tmp/stale-config-backup/`。

### 9.2 新坑（阻断级，已修）：facade 文档注释里的 `/*` 会毁掉生成的 Kotlin binding

- `lib.rs` 的 `convert_item_definitions` 字段 doc 里写了 `` `assets/<ns>/items/*.json` ``；
  uniffi-bindgen 把 doc 原样写进 Kotlin KDoc，而 **Kotlin 支持嵌套块注释**：KDoc 文本中的 `/*` 开启嵌套注释，
  外层未闭合 → `convert_core.kt` 从该行起语法崩坏（表现为 `Unresolved reference
  'uniffiCallbackInterfaceConvertProgress'`、`Unclosed comment` 等一串「看起来无关」的错误）。
- 修复：注释改为 `items/<name>.json` 后重新生成 `.so` + binding，Kotlin 编译通过。
- **规则**：facade 的 Rust doc 注释中禁止出现 `/*` 序列；**每次 `uniffi-bindgen` 之后必须跑一次
  `:app:compileDebugKotlin`**（host bindgen 成功 ≠ Kotlin 可编译）。

### 9.3 最终构建/验证状态

- 版本：`convert-core` 2.1.0（`.so` 内嵌 2.1.0）、App `versionName=2.1.0` / `versionCode` 自动 +1；
- `.so`：5,736,688 B（arm64-v8a，6 个 uniffi 导出符号）；binding 62,800 B；
- `:app:assembleDebug`（含 Rust 构建）**BUILD SUCCESSFUL 16.4s**；`:app:assembleRelease` **64.1s**；
  release APK **10,106,073 B（10.1 MB）**，`minSdk 31` / `targetSdk 37` / arm64-v8a；
- host 差分：`_sync/reference/run_host_engine.ps1` 对 15 个 no-UImage oracle case **15/15 PASS，unexplained=0**；
- 详细证据：`_sync/reports/l6-verification.md`；仓库内同步记录：`docs/desktop-sync-2.203.md`。

---

## 10. UImage 素材补齐（2026-10-31，同步后追加）

初始同步按「UImage 不打包」边界执行；后按用户要求补齐：

- **素材**：桌面 `src-tauri/UImage/`（80 张 PNG / 16 个分类 / 570,387 B）原样复制到
  `2fa-android/app/src/main/assets/UImage/`（随 APK 打包，+0.6 MB）。
- **首次启动解压**：新增 `util/UImageAssets.kt`，在 `TwoFAApp.onCreate` → `RustNative.initialize` 之前把
  assets 同步解压到 `filesDir/UImage`；用 `.asset_version` 标记避免每次启动重解压（素材更新时 +1 版本号）。
  Rust 侧 `get_uimage_path()` 因此返回可用目录，7 组依赖原版素材的生成任务恢复。
- **验证**：host 差分 runner 显式传 `--uimage <桌面 UImage/>`，对 `_sync/reference/with-uimage` 的 15 个 case
  重跑对比：**15/15 PASS，unexplained=0**（加入前用 no-uimage oracle 也是 15/15；两套 oracle 分别对应
  「无素材」与「有素材」两种设备状态）。APK 内 `assets/UImage/` 80 项、570,387 B 已检查。
- **未验证**：真机首次启动解压耗时/失败回退；依赖素材的生成任务在 ARM 设备上的像素结果（host 已验证算法一致）。
- **顺带踩坑**：`UImageAssets.kt` 注释里写 `` `assets/UImage/**` `` 又触发 Kotlin 嵌套注释（`Unclosed comment`）；
  规则已扩展到所有 Kotlin/Rust 注释：**不要出现 `/*` 序列**。

---

## 11. 增量同步：桌面 2.203.0 → 2.204.0（2026-11-28，Android 2.2.0）

桌面基准 `85e2368`（`release: 2.204.0 (BUILD 22040)`），9 个 commit；引擎代码 12 文件（+3,462 −49）。

### 11.1 同步内容

- **新模块**（直接拷贝，Android 无适配）：
  - `natives/hygiene.rs`（1,017 行 → Android 950 行）：三个「只改 PNG 字节」的任务——
    `fix_mislabeled_textures`（JPEG 伪装 PNG → 真 PNG，Eraser，**始终执行**）、
    `fix_alpha_layers_in_textures`（历史 9 条像素规则，Surgeon，用户开关 `fix_alpha_layers`）、
    `fix_item_transparency`（源 format ≤1 → 目标 ≥2，清 alpha 1–2 假透明背景，Surgeon）。
  - `natives/eraser/legacy_defaults.rs`（+ `legacy-defaults.json` 1,033,310 B、`legacy-defaults.fixtures.json` 2,722 B）：
    `drop_unmodified_legacy_models`——源 format 2/3 → 目标 ≥4 时按「规范化 JSON SHA-256」停用未修改的
    旧原版 `models/**`、`blockstates/**`；作者改过/目标原生缺失的路径保留并记 note。
  - `natives/mod.rs`、`task_registry.rs`：新任务登记（REGISTRY 90 → **94** 项）；`native_run.rs` 的
    `inject_hygiene_tasks` / `inject_legacy_models_task` 条件注入（按 tier 插在 Eraser/Surgeon 段前）。
- **三路合并**（base=2.203.0 / ours=Android / theirs=2.204.0）；Android 适配点逐条保留：
  - `native_run.rs`：pipeline 进度埋点（Android `crate::progress`）；
  - `arom/serialize.rs`：`write_zip` 输出段 1/64 抽样进度；
  - `pack/version_converter.rs`：`ConversionOutcome`（skipped/notes/source_version）、三段进度埋点、
    Bedrock 源报 1000；唯一冲突是 `process_zip_timed` 签名，合并为
    `(…, write_gen_metadata, folder_output: bool) -> Result<ConversionOutcome, String>`；桌面新增的
    folder-output 测试 helper 改为 `.map(|o| (o.output_path, o.timing))` 以适配 Android 返回类型。
- **ZIP 输出 DEFLATE 级别 9**（`arom/serialize.rs`）：Java 目标产物容器字节变化、条目内容不变。
- **文件夹输出**：引擎侧（`Output::Dir` / `build_folder_output_path` / `prepare_folder_output`）
  已随版本合并，但 **Android facade 固定传 `folder_output = false`**——Android 走 SAF 交付单 zip，
  SAF 无法安全表达桌面「先清空目标目录」语义（详见 `_sync/desktop-sync-2.204-report.md` §4）。
  CLI `--versions` / 桌面 UI 输出形态设置不移植。
- **版本**：`convert-core` 2.1.0 → **2.2.0**；`build.rs` 默认 `BUILD_NUMBER` 21000 → **22000**
  （Android BUILD 口径；CI 仍由 `BUILD` 注入覆盖）。

### 11.2 验证

- `cargo test --lib`：**261 passed / 0 failed / 6 ignored**（2.1.0 时 220 → +41 条：hygiene/legacy/registry）；
- `cargo test --test android_smoke`：**6 passed**；
- `grep -ri tauri convert-core/src`：空；
- 新 oracle（桌面 2.204.0 CLI `src-tauri/target/release/2-pyramid.exe`）：`_sync/reference/2.204.0/{no-uimage,with-uimage}`
  15 case 重新生成；Android host runner `_sync/reference/run_host_engine_2.204.ps1` 对 no-uimage oracle
  **15/15 PASS，unexplained=0**（含 f1→55/97、f15→55/97、TapL 55/97/1000 等）；f1 用例因新的纹理自愈
  相对 2.203 oracle 有差异，但在**同一 2.204.0 oracle** 下为零差异，证明移植行为一致。
- `.so`：**6,834,624 B**（2.1.0 为 5,736,688，+1,097,936 B，主要来自 1.03 MB 指纹数据表；sha256
  `c36086ab…`，内嵌 `2-Pyramid2.2.0/22000`）；release APK **11,692,179 B**（2.1.0 10,594,451，+10.36%），
  sha256 `812cb568…`、签名证书 `d1f93969…`（= 2.1.0 Release = 仓库 keystore）；APK 尺寸/最终发布 sha 见
  `docs/desktop-sync-2.204.md` 与 Release。

### 11.3 边界/后续

- 桌面 `tools/gen-mc-reference.py` 不移植（Android 只消费生成物；数据表来源与许可在 legal 中英披露）；
- 旧原版模型停用依赖包**自称**的 `pack_format`（2/3），填错则不注入（与桌面一致）；
- 新行为默认开启，产物相对 2.1.0 变化属预期（纹理字节修复、zip 压缩级别、旧模型停用）；
- 真机游戏内效果（纹理修复/旧模型让位）仍无实机验证，沿用 host 差分 + 单测证据。

---

## 12. 增量同步：桌面 2.204.0 → 2.206.0（2026-12-20，Android 2.4.0）

桌面基准 `666b0e2`（`release: 2.206.0 (BUILD 22060)`）；2.204.0（`85e2368`）→ 2.206.0 共 13 个 commit。
功能改动（合并后的最终状态）：Java 26.4–26.4.1/104、`generate_content`、生成器保护作者贴图、内容迁移静态补入、
CIT damage/弩、风弹不再生成、分析器 min/max、参考数据 104；纯注释清理提交（`aa1d08f`/`0b1b40f`）未逐文件同步。

### 12.1 同步方式

- **直接拷贝**（Android 相对 2.204.0 无适配，共 22 文件）：
  `arom/engine/{conversion_maps,scheduler}.rs`、`bedrock_convert/{b2j,j2b,metadata}.rs`、`gen_metadata.rs`、
  `natives/architect/{arch_gen,arch_gen2,arch_gen3,arch_gen_breeze,arch_gen_metal,arch_gen_planks,item_definitions,potion_lingering_gen,shulker_box_gen}.rs`、
  `natives/eraser/{legacy_defaults.rs,legacy-defaults.json}`（1,066,034 B）、`natives/reverse/reverse_defer_extra.rs`、
  `natives/mod.rs`（新增 `put_if_absent`/`put_image_if_absent`/`copy_sidecar_if_absent` 与 overwrite-guard 测试）、
  `natives/surgeon/{cit_item_definitions,shader_adapt}.rs`、`pack/analysis.rs`。
- **三路合并**（base=桌面 2.204.0 / ours=Android / theirs=桌面 2.206.0）：
  - `native_run.rs`：1 处冲突（Android 进度块 vs 桌面注释清理）→ 保留 Android `progress_total/progress_done`
    进度块，采用清理后的注释；合并后含 `generate_content` 开关、`is_content_generation_task`、
    `inject_target_content_tasks`、104 相关测试。
  - `pack/version_converter.rs`：2 处冲突 → 保留 `input_was_bedrock`（注释里的中间态改 104），
    b2j 边任务 `1000→104`、`source_version=104`；签名合并为
    `(…, delete_cit, generate_content, write_gen_metadata, folder_output) -> ConversionOutcome`；
    Android 进度埋点与 `ConversionOutcome` 全部保留；桌面新增测试与 Android `ConversionOutcome` 适配兼容。
- **facade**（`lib.rs`）：`ConvertOptions` 新增 `generate_content: bool`（字段顺序：… delete_cit, generate_content,
  write_gen_metadata, output_naming；UniFFI 生成 `generateContent`），`process_zip_timed` 传 `opts.generate_content`；
  版本文档注释更新（2.2.0 起 `fix_alpha_layers` 已非死开关）。
- **host runner**（`examples/convert_cli.rs`）：新增 `--no-content-gen` 开关；`--to` 支持 104/26.4；
  同步 `ConvertOptions` 新字段。
- **smoke**（`tests/android_smoke.rs`）：`default_options` 加 `generate_content: true`；2pyr-gen 断言
  `options.generate_content == true` 且 `options` 恰 7 项。
- **版本**：`convert-core` 2.4.0；`build.rs` 默认 `BUILD_NUMBER` 24000。

### 12.2 验证

- `cargo test --lib`：**285 passed / 0 failed / 6 ignored**（2.3.0 时 261 → +24）；
  `cargo test --test android_smoke`：**6 passed**；`cargo build --release --examples` OK；`grep -ri tauri` 空。
- 新 oracle：桌面 2.206.0 CLI（2026-12-20 `cargo build --release`，产物在 `E:\DevCaches\rust-target\release\2-pyramid.exe`）
  → `_sync/reference/2.206.0/{no-uimage,with-uimage}` 各 **21 case**（新增 `f15/f1/tapl → 104`、`f15-to-104-no-content-gen`、
  `tapl-to-104-cit` 等）。host 差分脚本 `run_host_engine_2.206.ps1`：
  - no-uimage：**21/21 PASS，unexplained=0**；
  - with-uimage（`--uimage <桌面 src-tauri/UImage>`）：**21/21 PASS，unexplained=0**。
- 2pyr-gen 样例（f15→104）：`options` 7 项含 `generate_content: true`；`pack.mcmeta` 写 `min_format/max_format [104,0]`。
- `.so`：**6,897,656 B**（2.3.0：6,834,624，+63,032 B；内嵌 `2.4.0/24000`）；binding 重生成含 `generateContent`。

### 12.3 边界/后续

- 未逐文件同步纯注释清理（Android 文件注释与桌面 2.206 不完全一致，但行为一致；下次同步仍按 3-way merge）；
- 26.4 霜冻系新增内容没有近似贴图生成任务（缺的由目标版本原版资源补齐，与桌面一致）；
- Android 无分析页 / CLI `--versions` / `--folder` / `--no-content-gen`（引擎能力保留，UI 不暴露）；
- 反向任务按路径删除生成物仍不区分来源（桌面 2.206.0 已知边界）；
- 真机/模拟器未验证。

---

## 13. Android 2.5.0：OOBE + 法律 + 固定输出目录（2026-12-20）

本版是 **Android 端功能版**，转换引擎**零行为变更**（仍与桌面 2.206.0 同源）：

- `convert-core` 版本 2.4.0 → **2.5.0**；`build.rs` 默认 `BUILD_NUMBER` 24000 → **25000**（CI/发布仍由仓库 `BUILD` 注入）；
  `.so` 重新构建并嵌入 `2.5.0/25000`；UniFFI `ConvertOptions` 等契约未变（binding 仅随构建重生成，仍含 `generateContent`）。
- OOBE（5 步：欢迎 / 使用须知+法律确认 / 固定输出目录 / 偏好 / 完成）、App 内法律阅读器（6 份中英）、
  「仅允许固定 SAF 输出目录」、升级迁移均在 Kotlin 侧；设计与边界见 `docs/oobe-2.5.md`。
- 测试：`cargo test --lib` **285 passed / 6 ignored**、`android_smoke` **6 passed**（与 2.4.0 相同，引擎未改）；
  `cargo build --release --examples` OK；host 差分 21/21（`run_host_engine_2.206.0.ps1`，2pyr-gen 版本串按易变字段处理）；
  `.so` 6,897,656 B（字节数与 2.4.0 相同，仅版本串变化）。
- 边界：Android 仍 zip-only、无 CLI/分析页；输出仅固定 SAF 目录（`content://`），旧的跟随源文件 / 裸路径不再支持；
  无真机/模拟器验证（OOBE、SAF 选择/撤销、法律阅读器仅编译 + 静态/资产检查）。

---

## 14. Android 2.6.0：全页面动效（2026-12-20）

本版是 **Android 端纯动效 / UI 版本**，转换引擎与契约**零变更**（仍与桌面 2.206.0 同源）：

- `convert-core` 版本 2.5.0 → **2.6.0**；`build.rs` 默认 `BUILD_NUMBER` 25000 → **26000**（CI/发布仍由仓库 `BUILD` 注入）；
  `.so` 重新构建并嵌入 `2.6.0/26000`（6,897,656 B，字节数与 2.5.0 相同，仅版本串变化）；UniFFI 契约未变。
- 动效全部在 Kotlin 侧：`ui/theme/Motion.kt`（桌面三档页面/错峰/弹窗/墨点令牌）、`ui/motion/{InkReveal,PageMotion,Press}.kt`、
  `MainActivity`（主题/阶段墨点揭示）、`AppNavHost`（页面 fade 240/260 + 进出 blur + 方向错峰 + 法律覆盖层）、
  `BrandDialog`/`BrandSheet` 进退出、各页面 `PageStagger`、OOBE 整屏墨点 + 进度轨、法律阅读器过渡；
  新增设置「界面动画」（开启/跟随系统/关闭，`motion_mode`）。设计与差异见 `docs/motion-2.6.md`。
- 测试：`cargo test --lib` **285 passed / 6 ignored**、`android_smoke` **6 passed**（引擎未改）；
  `cargo build --release --examples` OK；host 差分按易变字段处理（版本串 2.6.0/26000）。
- 边界：无真机/模拟器（动效观感、blur 性能、墨点时序、SAF/OOBE 交互未实机验证）；桌面 Splash FLIP / SplitText / hover
  不适用；墨点为硬边逆遮罩近似（无 CSS 径向过渡带）；无第三方动画库、无新增权限/依赖/联网。

---

## 15. Android 2.7.0：首页 / OOBE / 法律阅读器 排版与视觉升级（2026-12-20）

本版是 **Android 端纯 UI 排版 / 视觉版本**，转换引擎与契约**零变更**（仍与桌面 2.206.0 同源）：

- `convert-core` 版本 2.6.0 → **2.7.0**；`build.rs` 默认 `BUILD_NUMBER` 26000 → **27000**（CI/发布仍由仓库 `BUILD` 注入）；
  `.so` 重新构建并嵌入 `2.7.0/27000`（6,897,656 B，字节数与 2.6.0 相同，仅版本串变化）；UniFFI 契约未变。
- 视觉改动全部在 Kotlin 侧：`ui/theme/{Type,Color}.kt` 新增编辑字阶（display/numeral/subheading/reading）与
  层次色（accentWash/accentWashStrong/accentLine/deco）；新增 `ui/components/{Editorial,StageBackdrop}.kt`；
  `BrandHeader` 增 compact/trailing；重排 `HomeScreen`（墨色舞台块 + 状态条 + 快捷卡 + 标尺页脚）、
  `OobeScreen`（紧凑顶栏 + 大编号 Hero + 2×2 能力卡/文档卡/目录卡/命名卡 + Done 墨色横幅）、
  `LegalScreen`（文档库目录 + 纸张阅读卡 + meta 带）与 `MarkdownText` 长文排版；`MainActivity` 背景换
  `StageBackdrop`；`AppNavHost` 法律覆盖层复用 `StageBackdrop`。`LegalDocs` 增展示摘要（不改法律正文）。
  设计与差异见 `docs/ui-2.7.md`。
- 测试：`cargo test --lib` **285 passed / 6 ignored**、`android_smoke` **6 passed**（引擎未改）；
  `cargo build --release --examples` OK；host 差分按易变字段处理（版本串 2.7.0/27000）。
- 边界：无真机/模拟器（新排版观感、小屏弹性/滚动回退、大字号、长路径、深色对比、长文滚动未实机验证）；
  无新增依赖/权限/联网/数据/设置项；`LEGAL_REVISION` 保持 `2026-12-20`（2.6.x 升级不重弹 OOBE）；
  `legal/SECURITY`、`legal/CONTRIBUTING` 仅版本行/支持版本/排版约定更新并同步资产，其他法律正文未改。

---

## 16. 增量同步：桌面 2.206.0 → 2.207.0（2026-12-26，Android 2.8.0）

桌面基准 `3f470d8`（`release: 2.207.0 (BUILD 22070)`）；上次同步点 `666b0e2`（2.206.0）。`666b0e2..3f470d8`
共 5 个 commit：`cc451bb`（core 抽为独立 crate + CLI + C ABI + Python 绑定 + Fast-Pack 基准）、`4e0ff67` /
`d66d046`（桌面 CI / 文档）、`471ce62`（**移除转换期着色器适配与删除**，本次唯一转换行为变化）、`3f470d8`
（发布 2.207.0，BUILD 22061→22070）。Android 只同步 `471ce62` 的转换行为与 2.207.0 版本口径；桌面专属的
core 拆分 / CLI / C ABI / 绑定 / 桌面 CI 不移植（Android 已有单 crate + UniFFI facade + 自己的 workflows）。

### 16.1 同步内容（仅转换行为，按 `471ce62` diff）

- **删除任务与实现**：`natives/surgeon/shader_adapt.rs`（`adapt_java_shaders`，1,013 行）与
  `natives/eraser/drop_shaders.rs`（`delete_shaders_folder`）；`natives/mod.rs` 去掉两个模块；
  `task_registry.rs` REGISTRY **94 → 93**、`adapt_java_shaders` 从 `AUXILIARY` 移除。
- **Bedrock 的 Java shader 结构转存移除**：删除 `bedrock_convert/shaders.rs`；`j2b.rs` 不再复制 `.vsh` /
  `.fsh` 或生成 `materials/*.material` stub；`strip_java_only` 仍剥离 `shaders` / `post_effect` 等 Java-only 目录。
- **版本边保留、不再携带着色器任务**（`arom/engine/conversion_maps.rs`）：`6→7` 仍保留
  `generate_snow_bucket`（`7→6` 为空任务边）、`22→32`、`32↔34`、`34↔42`、`42↔46`、`46↔55`、`69↔75`、
  `75↔84`、`84↔88`、`88↔97`、`97↔104` 与反向边全部保留（只去掉 `adapt_java_shaders`）；Bedrock 边
  `84/88/97/104 ↔ 1000` 不变。`scheduler.rs` 两个着色器用例改名保留（`forward_6_to_7_keeps_snow_task` /
  `reverse_7_to_6_edge_remains_registered`）。
- **`native_run.rs`**：删除 `adapt_shaders` / `delete_shaders` 选项、`SHADER_ROOTS`、延迟删除 shaders、
  `deleted_shaders` 报表字段与相关测试；`plan_task_enabled` 不再处理 `adapt_java_shaders`。Java 转换原样保留
  `shaders/` / `post_effect/`（不改写、不删除）。**保留 Android 适配点**：pipeline 进度埋点、
  `ConversionOutcome`、Bedrock 源报 1000、`run_gui_surgeon` 生产固定 true 等（与 2.6.0 相同）。
- **facade 契约**：`lib.rs` 的 `ConvertOptions` 移除 `adapt_shaders` / `delete_shaders`（**10 → 8 字段**；
  顺序 `target_version`, `fix_alpha_layers`, `convert_item_definitions`, `convert_cit`, `delete_cit`,
  `generate_content`, `write_gen_metadata`, `output_naming`；UniFFI 生成 `targetVersion`, `fixAlphaLayers`,
  `convertItemDefinitions`, `convertCit`, `deleteCit`, `generateContent`, `writeGenMetadata`, `outputNaming`）。
  `process_zip_timed` 参数 **16 → 14**（只由 `lib.rs` 调用；保留 `ConversionOutcome`、三段进度、Bedrock 源报
  1000、`folder_output = false`）；`invoke_conversion::register_tasks` 参数 **7 → 6**（`native_run` 测试调用）。
- **`2pyr-gen.json`**：`gen_metadata.rs` 的 `GenOptions` 移除两项（**7 → 5**：`fix_alpha_layers`、
  `convert_item_definitions`、`convert_cit`、`delete_cit`、`generate_content`；`write_gen_metadata` 仍不记录）；
  `options` 键集由测试钉住。
- **测试 / runner**：删除 6 个着色器专项用例（`shader_adapt.rs` 1、`bedrock_convert/shaders.rs` 2、
  `native_run.rs` 3）；`tests/android_smoke.rs` 删除 `facade_delete_shaders_removes_both_roots`（6 → 5），
  15→55 用例新增「两棵 shaders 树逐字节原样保留 + `2pyr-gen.options` 恰 5 项」断言；`examples/convert_cli.rs`
  移除 `--delete-shaders`、report JSON 的 `adaptShaders` / `deleteShaders` 与帮助文本。
- **版本**：`convert-core` 2.7.0 → **2.8.0**；`build.rs` 默认 `BUILD_NUMBER` 27000 → **28000**（CI/发布仍由
  仓库 `BUILD` 注入）；`Cargo.lock` 同步；`.so` 重建并嵌入 `2.8.0/28000`。Kotlin 侧 9 个文件移除两开关、
  首页/OOBE 指标 8→6、设置摘要去着色器项（旧 `adapt_shaders` / `delete_shaders` 键不再读取）；无视觉/动效改动。

### 16.2 验证

- `cargo test --lib`：**279 passed / 0 failed / 6 ignored**（2.7.0：285；少 6 个着色器专项用例）；
  `cargo test --test android_smoke`：**5 passed / 0 failed**（2.7.0：6；原 delete-shaders 用例改为 shaders
  原样保留断言）；`cargo check --all-targets` 通过（既有 warnings + smoke 1 个 unused var warning）；
  `cargo build --release --examples` 通过（`convert_cli --help` 无 `--delete-shaders`）；`grep -ri tauri` 空。
- `.so`：**6,831,152 B**（2.7.0：6,897,656 B，−66,504 B；与移除约 1.2k 行着色器代码一致）；UniFFI 0.32.0
  binding 重生成（`ConvertOptions` 8 字段，`adaptShaders` / `deleteShaders` 0 命中）。
- Kotlin / APK：`:app:compilePureDebugKotlin :app:compileNetDebugKotlin` **BUILD SUCCESSFUL**（15s；既有
  `MarkdownText.kt` `ClickableText` deprecated 警告）；`:app:assemblePureDebug :app:assembleNetDebug`
  **BUILD SUCCESSFUL**（8s；`app-pure-debug.apk` 63,914,582 B / `app-net-debug.apk` 63,997,097 B）。
  **未构建 release APK**。
- 文档 / 法律 / 版本：`set_version.py --check --version Stable-2.8.0` 6/6；`sync-legal-assets.py --check`
  12/12（EULA/PRIVACY 五开关；SECURITY/DISCLAIMER 着色器表述；CONTRIBUTING 版本线 2.8.0/28000）；
  `generate-android-brand.mjs --check` 一致；README / AGENTS / docs/README / news-2.8.0 / desktop-sync-2.207。
- **未做**：2.207.0 host 差分 oracle（`_sync/reference/` 仍只有 2.204.0 / 2.206.0；2.206 oracle 因着色器
  行为变化不再适用）；release APK；真机 / 更新器实测。

### 16.3 边界/后续

- 默认产物相对 2.7.0 变化（带 `shaders/` / `post_effect/` 的包不再被适配或删除）属桌面 2.207.0 预期行为；
- Java 着色器不再做版本适配，目标版本兼容性由着色器自身决定；需要移除时只能转换后手动处理；
- 桌面 2.207.0 的独立 core crate / CLI / C ABI / Python 绑定 / Fast-Pack 基准 / 桌面 CI 未移植；
- 2.207.0 oracle 待补跑（见 `docs/desktop-sync-2.207.md` §4.2）；真机项（2.5–2.7 既有清单）仍待验证；
- 法律生效日期与 `LEGAL_REVISION` 保持 `2026-12-20`（仅收窄 `2pyr-gen` 记录项，无新增采集/义务；与桌面
  2.207.0 做法一致），2.7.x 升级不重弹 OOBE。
