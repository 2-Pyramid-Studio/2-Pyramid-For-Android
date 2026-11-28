# 桌面 2.203.0 → 2.204.0 同步记录（Android 2.1.0 → 2.2.0）

> 本文件记录本次「桌面 2.204.0 → Android」增量同步的基准、内容、验证证据、边界与发布结果。
> 执行前差异分析与方案见 `_sync/desktop-sync-2.204-report.md`（本地资产，不入库）；
> 引擎移植细节见 `convert-core/PORT-NOTES.md` §11；发版说明见 `docs/compose/releases/news-2.2.0.md`。

## 1. 基准

| 项 | 值 |
|---|---|
| 桌面基准 | `2-Pyramid-Studio/2-Pyramid` `master` HEAD `85e2368`（`release: 2.204.0 (BUILD 22040)`，2026-11-22） |
| 桌面上次同步点 | `3dd0e45`（2.203.0，BUILD 22030） |
| 差距 | 9 个 commit；引擎 12 文件 +3,462 −49（另有 CLI/UI/文档/仓库迁移） |
| Android 同步前 | `main` HEAD `63c127f`（v2.1.0 / BUILD 21000，已发布 `Stable-2.1.0`） |
| Android 同步后 | v2.2.0 / BUILD 22000 / `convert-core` 2.2.0；tag `Stable-2.2.0` |
| 同步方式 | 引擎按「上次同步版本 → 新版本」**三路合并**（保留 Android 适配点）；数据/新模块直接拷贝；UI/CLI 只取 Android 适用部分 |

## 2. 同步内容

### 2.1 引擎（convert-core 2.1.0 → 2.2.0）

- **纹理自检三任务**（`natives/hygiene.rs`，新增）：
  - `fix_mislabeled_textures`（Eraser，始终执行）：内容是 JPEG（magic `FF D8 FF`）却命名 `.png` 的贴图 → 解码重编码为真 PNG；
  - `fix_item_transparency`（Surgeon；源 format ≤1 且目标 ≥2）：清理大面积、触边、alpha 1–2 的假透明背景；
  - `fix_alpha_layers_in_textures`（Surgeon；用户开关 `fix_alpha_layers`）：恢复历史 9 条像素规则，
    **从空开关变成真实实现**——Android 转换页已暴露该开关（默认关，关闭时产物逐字节不变）。
- **旧原版模型 / blockstate 指纹停用**（`natives/eraser/legacy_defaults.rs` + `legacy-defaults.json`，新增）：
  `drop_unmodified_legacy_models`——源 `pack_format` 2/3（1.9–1.12）→ 目标 ≥4（1.13+）时，用「规范化 JSON 的
  SHA-256」识别包里未修改的旧原版 `models/**`、`blockstates/**` 并在产物中停用，让目标版本加载自己的资源；
  作者改过的文件、以及目标原生缺失的路径保留并记 note。参考数据表 1,033,310 B（只含包根相对路径 +
  规范化 JSON SHA-256 + 来源 jar 元信息，不含任何官方资源），`include_str!` 编入 `.so`。
- **ZIP 输出 DEFLATE 级别 9**（`arom/serialize.rs`）：Java 目标产物容器字节变小（条目内容不变）。
- **任务元数据 90 → 94 项**（`task_registry.rs`）；`native_run.rs` 新增 `inject_hygiene_tasks` /
  `inject_legacy_models_task` 条件注入（按 tier 插入 Eraser/Surgeon 段前）。
- **三路合并保留的 Android 适配点**：`native_run.rs` pipeline 进度、`arom/serialize.rs` 输出段进度、
  `pack/version_converter.rs` 的 `ConversionOutcome`（skipped/notes/source_version）、三段进度埋点、
  Bedrock 源报 1000；`process_zip_timed` 签名合并为 `(…, write_gen_metadata, folder_output) -> ConversionOutcome`，
  Android facade **固定传 `folder_output = false`**。

### 2.2 Android 端

- 版本：`versionName 2.2.0` / `versionCode 22000`（仓库根 `BUILD`）；`convert_core_version()` 返回 2.2.0；
  `build.rs` 默认 `BUILD_NUMBER` 更新为 22000（CI 仍由 `BUILD` 注入覆盖）。
- UI：转换页恢复「图层修复」开关（`ConvertScreen` + `Texts`），7 个转换开关；其余 UI 与 2.204.0 桌面视觉无差异。
- 文档/legal：README（2.2.0/新能力/边界）、CHANGELOG 2.2.0 段、`news-2.2.0.md`、legal 中英补参考数据披露；
  桌面仓库链接迁移到 `2-Pyramid-Studio/2-Pyramid`（Android 自身仓库 URL 保持不变）。
- 边界：**Android 只输出 zip**（SAF 单文件交付；桌面 folder 输出引擎已合并但不暴露）；
  CLI `--versions`、桌面 UI 输出形态设置不移植。

## 3. 验证证据

- `cargo test --lib`：**261 passed / 0 failed / 6 ignored**（2.1.0 时 220；+41：hygiene/legacy/registry/输出测试）。
- `cargo test --test android_smoke`：**6 passed**；`cargo build --release --examples` OK；`grep -ri tauri convert-core/src` 空。
- **host 差分**：用桌面 **2.204.0 CLI**（`src-tauri/target/release/2-pyramid.exe`）重新生成
  `_sync/reference/2.204.0/{no-uimage,with-uimage}` 两套 oracle；Android host runner
  （`_sync/reference/run_host_engine_2.204.ps1`，15 case）对 no-uimage oracle **15/15 PASS，unexplained=0**。
  f1 用例因新的纹理自愈相对 2.203 oracle 有差异，但在同一 2.204.0 oracle 下为零差异，证明移植行为一致。
- Kotlin：`compileDebugKotlin` **BUILD SUCCESSFUL**（`versionCode = 22000（from BUILD）`）；
  `assembleDebug` OK；`assembleRelease`（R8 + shrink + 仓库 keystore）产出
  **11,692,179 B（11.15 MiB）** release APK，badging `versionCode=22000` / `versionName=2.2.0` /
  minSdk 31 / targetSdk 37 / arm64-v8a；zipalign 与 v2 签名验证通过。
- 签名：apksigner 证书 SHA-256 **`d1f93969…306ec`** = 仓库 `tools/ci/debug.keystore` = 已发布 2.1.0
  Release（下载复核过），因此**可直接覆盖安装 2.1.0、保留设置与历史**。
- 本地 release APK SHA-256：`812cb5687b59a2e85e233f7c2f990f2c50df82c337dacf8effe52027a4da45e3`
  （CI 会重新构建并把自己的哈希追加到 Release 正文；仓库不写死本地哈希）。
- 静态：`generate-android-brand.mjs --check` exit 0（Windows CRLF 归一化）；`set_version.py --check`
  （`GITHUB_REF_NAME=Stable-2.2.0`）6 项通过；冷色/旧桌面 URL grep 0；UImage 80 项不变（570,387 B）。
- `.so`：`libconvert_core.so` 重编为 **6,834,624 B**（2.1.0：5,736,688，+1,097,936 B，主要来自指纹数据表；
  sha256 `c36086ab…`，内嵌 `2-Pyramid2.2.0/22000`）；binding 重新生成（接口未变）。
- 体积：release APK 10,594,451 → **11,692,179 B（+1,097,728 B / +10.36%）**，与预估一致。
- 独立验证报告（含构建/静态/回归/签名复核/发布清单/未验证项）：`_sync/reports/sync-2.204-verify.md`。
- **CI 实跑**（tag `Stable-2.2.0`）：release workflow **success（5m10s）**，build workflow **success（5m30s）**；
  CI 产物 `2-Pyramid-Android-2.2.0.apk` 11,692,179 B，CI SHA-256
  `a7e15a9aa23f022acadde28067bdbb893aa646e99096de3b76afac6c0f1c4136`（已核对 Release 附带 `.sha256` 与
  实际下载一致）；badging 与签名和本地产物一致（证书 `d1f93969…`）。本地与 CI 构建的字节哈希不同属预期
  （构建路径/时间戳），签名与条目内容一致。

## 4. 发布

- 发布动作：commit → push `main` → tag **`Stable-2.2.0`** → release workflow 构建并创建 GitHub Release
  （标题 `2-Pyramid for Android Stable 2.2.0-BUILD22000`，资产 `2-Pyramid-Android-2.2.0.apk` +
  `.apk.sha256`，正文 = `docs/compose/releases/news-2.2.0.md` + CI 实际 SHA-256）。
- 签名：仓库内公开 debug keystore `tools/ci/debug.keystore`（与 2.1.0 Release 同一把，跨版本可覆盖安装）。
- 本地/发布资产：`_sync/dist/2-Pyramid-Android-2.2.0.apk` + `.apk.sha256`
  （本地 sha256 `812cb568…45e3`，sha256sum 格式；CI 发布时由 workflow 重新构建并追加真实哈希）。
- **已发布**：<https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/releases/tag/Stable-2.2.0>
  （Latest；标题 `2-Pyramid for Android Stable 2.2.0-BUILD22000`；资产 APK + `.apk.sha256`；
  正文 = `news-2.2.0.md` + CI 实际 SHA-256 `a7e15a9a…4136`）。

## 5. CI 排障记录（2.2.0 tag 首次构建失败，已修）

- **现象**：tag 后 Rust 构建末尾 `uniffi-bindgen generate` 报
  `extracting metadata for 'UNIFFI_META_CONVERT_CORE_ERROR_CONVERTERROR'` →
  `Invalid string data` / `invalid utf-8 sequence of 1 bytes`。
- **根因**：workflow 用无版本 `cargo install uniffi --features=cli --locked`；2026-11-28 之前 crates.io 发布了
  **uniffi 0.33.0**，CI 装到 0.33 CLI，而仓库 `Cargo.lock` 固定 **uniffi 0.32.0** crate——CLI 与库的
  metadata 格式不匹配，`--library` 提取失败（2.1.0 时 0.32.0 仍是最新 CLI，所以当时正常）。
- **修复**：两个 workflow 改为 `cargo install uniffi --version 0.32.0 --features=cli --locked --force`
  （强制覆盖缓存版本；升级 uniffi crate 时需同步修改）。期间一度尝试固定 Rust 1.100.0，已回退——
  rustc 不是根因。
- **结果**：build workflow、release workflow 均 success；Release 创建成功。commit 见
  `fix(ci): pin uniffi-bindgen CLI to the crate's 0.32.0 version`。

## 5. 已知差异 / 后续

1. **默认产物相对 2.1.0 会变化**：纹理字节修复、旧模型停用、ZIP DEFLATE 9 均为 2.204.0 预期行为，不是回归；
2. **旧模型停用依赖包自称的 `pack_format`**（2/3）；填错则不注入（与桌面一致，文档已说明）；
3. Android 无 folder 输出/CLI `--versions`（产品边界，见上）；
4. 新行为仍无真机游戏内验证（仅 host 差分 + 单测）；沿用既有「未实机验证」声明；
5. Android 仓库自身当时仍在 `realLivedInCorner`；**2.3.0（2026-11-29）已迁移到
   `2-Pyramid-Studio/2-Pyramid-For-Android`**（GitHub transfer 保留 Releases；旧 URL 由 GitHub 重定向），
   同时包名迁移到 `com.two.pyramid.converter`（详见 `docs/compose/releases/news-2.3.0.md`）。
