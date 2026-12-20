# 桌面 2.204.0 → 2.206.0 同步记录（Android 2.3.0 → 2.4.0）

> 本文件记录本次「桌面 2.206.0 → Android」增量同步的基准、内容、验证证据与边界。
> 执行前差异分析与方案见 `_sync/desktop-sync-2.206-report.md`（本地资产，不入库）；
> 引擎移植细节见 `convert-core/PORT-NOTES.md` §12；发版说明见 `docs/news-2.4.0.md`。

## 1. 基准

| 项 | 值 |
|---|---|
| 桌面基准 | `2-Pyramid-Studio/2-Pyramid` `master` HEAD `666b0e2`（`release: 2.206.0 (BUILD 22060)`，2026-12-20） |
| 桌面上次同步点 | `85e2368`（2.204.0，BUILD 22040） |
| 差距 | 13 个 commit；引擎功能改动 24 文件（含 2 个三路合并、1 个参考数据表）；其余为文档/注释/版本 |
| Android 同步前 | `main` HEAD `eea79e3`（v2.3.0 / BUILD 23000，已发布 `Stable-2.3.0`） |
| Android 同步后 | v2.4.0 / BUILD 24000 / `convert-core` 2.4.0；tag `Stable-2.4.0` |
| 同步方式 | 功能文件按「上次同步版本 → 新版本」三路合并（保留 Android 适配点）；纯注释清理提交不逐文件同步 |

## 2. 同步内容

### 2.1 引擎（convert-core 2.3.0 → 2.4.0）

- **Java 26.4–26.4.1 目标（`pack_format` 104）**：合并目标 `26.4-26.4.1`（26.3/97 → 稳定）；
  `pack.mcmeta` 写 `min_format: [104,0]` / `max_format: [104,0]`；转换图新增 `97 ↔ 104`（`adapt_java_shaders`）；
  Bedrock 中间态 97 → **104**（新增 `104 ↔ 1000`）；26.4 着色器表更新（`blit_depth`→`blit_depth_bounds`、
  `screenquad`→`screentriangle`、白名单补 `blit_clouds`/`sky_occluder`/`integrate_depth`/`oit_depth_bounds_cull`）；
  旧原版模型参考数据重新生成（28 jar / 24 目标档；`legacy-defaults.json` 1,066,034 B）。
- **可选内容生成 `generate_content`**（默认 **true**）：`MixedRunOptions` 新增开关；关闭时计划阶段过滤
  Architect 的 `generate_*` 内容生成器（物品定义 / CIT 各有独立开关）；`2pyr-gen.json` 的 `options` 增加
  第 7 项 `generate_content`（GenOptions / 元数据 / 测试同步）。
- **生成器保护作者已有文件**（`arch_gen*`、`potion_lingering_gen`、`shulker_box_gen` 等）：
  目标已存在时跳过（图片 + `.mcmeta` 同步保护；跳过计入 `Outcome::skipped`），缺失目标继续生成。
- **内容迁移静态补入**：`generate_item_definitions` / `generate_cit_item_definitions` 由源版本、目标版本与
  用户开关在计划阶段补入（不再只依赖版本边）；任务运行时自查路径索引。
- **CIT 增强**：`damage=` 绝对值/区间 → `condition(component, predicate=minecraft:damage)`；弩多状态贴图
  按 1.21.4 / 1.21.7+ 结构重建（55/63 仍跳过）。`convert_cit` 默认仍关。
- **风弹贴图不再生成**：`generate_tricky_trials_breeze` 移除两个 `wind_charge.png`；反向任务不再删除。
- **包分析器**读 `min_format` / `max_format`（Android 无分析页，仅引擎/测试层）。
- **三路合并保留的 Android 适配点**：`native_run.rs` pipeline 进度埋点（1 处冲突：保留 Android 进度块，
  采用桌面注释清理后的文本）；`pack/version_converter.rs` 的 `ConversionOutcome`（skipped/notes/source_version）、
  三段进度埋点、Bedrock 源报 1000（2 处冲突：`input_was_bedrock` 保留 + 中间态改 104；b2j 边任务 1000→104）；
  `process_zip_timed` 签名合并为 `(…, delete_cit, generate_content, write_gen_metadata, folder_output) -> ConversionOutcome`。
- **跳过**：`aa1d08f`/`0b1b40f` 纯注释清理（未逐一同步到 Android 其余文件）；`cli.rs`/`commands/*`/桌面 UI
  （Android 有自己的 facade/UI）；`task_registry.rs` 无功能变化。
- 版本：`convert-core` 2.3.0 → **2.4.0**；`build.rs` 默认 `BUILD_NUMBER` 23000 → **24000**。

### 2.2 Android 端

- **版本表**：`AppSettings.versions` 新增 `26.4-26.4.1 / 104`（latest），`26.3 / 97` → stable；共 **28** 个目标
  （27 Java + Bedrock）；`hasKnownIssue` 仍只针对 26.3（MC-311807）；默认目标仍 34。
- **第 8 个转换开关**：「内容生成（可选）」（默认开）——`ConvertOptions.generateContent`、
  `SettingsRepository`（`generate_content` 持久化 / reset）、`RustNative.toUni()`、`ConvertScreen` 开关行、
  `Texts` 文案；`2pyr-gen.json` 记录 7 个开关（新增 `generate_content`）。
- UI 其余部分无变化（桌面 2.205/2.206 未改视觉）；updater 行为不变（包名 / 仓库 / 签名与 2.3.0 相同，
  **2.3.x 可直接覆盖升级**）。
- 文档：`docs/compose/releases/news-*.md` → **`docs/news-*.md`**；`brand/README.md` → **`docs/brand.md`**；
  新增 **`docs/README.md`** 索引；`set_version.py` / `release.yml` / README/CHANGELOG/legal/CONTRIBUTING 引用同步；
  桌面设计文档引用更新为扁平化后的 `docs/design-style.md`、`docs/motion-design.md`、`docs/dialog-spec.md`。
- legal 中英：EULA/PRIVACY 2pyr-gen 由「六个开关」→「七个开关」并列出内容生成；CONTRIBUTING 开关数
  七→八；引擎版本 2.204.0→2.206.0；生效日期 2026-12-20。
- 未同步：桌面 `docs/design-style.md` / `motion-design.md` / `comment-style.md` / `check-comments.py` 正文
  （Android UI 已按既有规范、本轮无视觉改动）；`tokei.toml`；Store/安装器/CLI 文档。

## 3. 验证证据

- `cargo test --lib`：**285 passed / 0 failed / 6 ignored**（2.3.0 时 261；+24：26.4/内容生成/生成器保护/
  内容迁移/CIT/分析器/元数据等）；`cargo test --test android_smoke`：**6 passed**（含 2pyr-gen 7 项与
  `generate_content` 断言）；`cargo build --release --examples` OK；`grep -ri tauri convert-core/src` 空。
- **host 差分**：桌面 2.206.0 CLI（`cargo build --release` 于 2026-12-20，`E:\DevCaches\rust-target\release\2-pyramid.exe`）
  重新生成 `_sync/reference/2.206.0/{no-uimage,with-uimage}`（各 21 case，新增 `f15/f1/tapl → 104`、
  `f15-to-104-no-content-gen`、`tapl-to-104-cit` 等）；Android host runner：
  - no-uimage oracle：**21/21 PASS，unexplained=0**；
  - with-uimage oracle：**21/21 PASS，unexplained=0**（`--uimage` 指向桌面 `src-tauri/UImage`）。
- Kotlin：`compilePureDebugKotlin :app:compileNetDebugKotlin`、`assemblePureDebug :app:assembleNetDebug`
  **BUILD SUCCESSFUL**（0 warning/error；`versionCode=24000` / `versionName=2.4.0`）。
- `.so`：`libconvert_core.so` 重编为 **6,897,656 B**（2.3.0：6,834,624 B；+63 KB），内嵌 `2.4.0/24000`；
  binding 重新生成并含 `generateContent`。
- 静态：`generate-android-brand.mjs --check` exit 0；`set_version.py --check`（`GITHUB_REF_NAME=Stable-2.4.0`）
  6 项通过；`docs/compose` 残留 0；旧桌面/Android 仓库 URL 0；冷色 grep 0；UImage 80 项不变。
- 独立验证报告：`_sync/reports/sync-2.4.0-verify.md`（APK 尺寸/sha/权限/签名/CI 配置/未验证项）。

## 4. 发布

- 本地 release APK（pure/net）尺寸与 SHA-256 见 `_sync/reports/sync-2.4.0-verify.md`；
  CI 构建后由 release workflow 把真实哈希写入 Release 正文并附 `.apk.sha256`。
- 发布动作：commit → push `main` → tag **`Stable-2.4.0`** → release workflow 构建并创建 GitHub Release
  （标题 `2-Pyramid for Android Stable 2.4.0-BUILD24000`，资产 `2-Pyramid-Android-2.4.0-{pure,net}.apk`
  + 各自 `.apk.sha256`，共 4 个）。
- 签名：仓库内公开 debug keystore `tools/ci/debug.keystore`（与 2.3.0 相同）；2.3.x 可直接覆盖升级。

### 4.1 发布结果（2026-12-20）

- **提交**：`701452a`（engine）→ `647ea30`（crate bump）→ `d751568`（Kotlin）→ `149d982`（docs/release）；
  tag **`Stable-2.4.0`** → `149d982`。
- **Release**：<https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/releases/tag/Stable-2.4.0>
  （标题 `2-Pyramid for Android Stable 2.4.0-BUILD24000`，Latest，非草稿/非预发布；4 资产）。
- **CI**：build run `50594429235` success（6m51s，artifact `app-debug-pure-149d982…` / `app-debug-net-149d982…`）；
  release run `50594433748` success（7m0s；校验版本 → 双 flavor release → 4 资产 → Release 正文 = news + 两哈希）。
- **CI 产物**（已下载复核：与同名 `.sha256` 一致、Release 正文含两哈希、权限/签名/版本正确）：
  - `2-Pyramid-Android-2.4.0-pure.apk`：**11,757,727 B**，SHA-256 `526265d12bc56eb5f23e8144586a2f83eb0738a23692851ff9686be8026023ef`；
  - `2-Pyramid-Android-2.4.0-net.apk`：**11,807,418 B**，SHA-256 `444bdc02e214ffc93d72034e0b5ca58c02d1152243e2a7bf26f26162629bfa7c`；
  - 两 APK：`com.two.pyramid.converter` / versionCode 24000 / versionName 2.4.0 / minSdk 31 / targetSdk 37 /
    arm64-v8a；pure 无 `INTERNET`/`REQUEST_INSTALL_PACKAGES`，net 有；证书 SHA-256 `d1f93969…06ec`。
- **本地 release 资产**（`_sync/dist/2-Pyramid-Android-2.4.0-{pure,net}.apk`，与 CI 字节略有差异属预期）：
  pure 11,757,731 B `75157507…964c8`；net 11,807,422 B `14bebfd6…f41f`。
- **更新器**：2.3.0 net 更新器按 `2-Pyramid-Android-<ver>-net.apk` + Stable 渠道可发现 2.4.0；
  updater 代码本版未改动。

## 5. 已知差异 / 后续

1. **默认产物相对 2.3.0 会变化**（26.4 目标、生成器保护作者贴图、内容生成开关、CIT 增强、风弹不再生成）——
   均为桌面 2.206.0 的预期行为；
2. 26.4 霜冻系新增内容暂无额外近似贴图生成任务，缺的由目标版本原版资源补齐（与桌面一致）；
3. Android 仍 zip-only、无 CLI、无分析页、无 folder 输出；
4. 反向任务按路径删除生成物仍不区分来源（桌面已知边界，保留）；
5. 真机/模拟器未验证（含更新器流程；本轮未改 updater）；`with-uimage` 差分与 2.204.0 一样为 host 证据；
6. 桌面 `docs/design-style.md` / `motion-design.md` 正文未搬入 Android（仅引用其链接；Android UI 本轮无变化）。
