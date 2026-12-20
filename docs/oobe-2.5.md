# Android 2.5.0：OOBE + 配套法律 + 仅固定输出目录 — 设计与实现记录

> 版本：**2.5.0 / BUILD 25000**（tag `Stable-2.5.0`），2026-12-20。引擎仍与桌面 **2.206.0** 同源、
> 行为不变（仅版本串 2.4.0→2.5.0）；目标 **28**、开关 **8**、`2pyr-gen.json` 记录 **7** 项、
> `cargo test --lib` **285 passed / 6 ignored**、`android_smoke` **6 passed** 均不变。
> 执行前方案见本地 `_sync/oobe-2.5-report.md`（不入库）。

## 1. 需求与口径

用户要求：「给 android 新增 oobe，配套法律文件，并且仅允许使用固定文件目录输出」。

| 需求 | 采用口径 |
|---|---|
| **OOBE** | 首次安装、升级到 2.5.0、以及法律文本实质修订后显示 5 步全屏引导：欢迎 → 使用须知与法律确认 → 固定输出目录 → 偏好设置 → 完成。 |
| **配套法律** | 6 份法律中英更新并随 APK 打包（App 内可读，中/英切换）；OOBE 必须显式勾选才能继续；接受记录仅本机；引导可回放。 |
| **仅固定输出目录** | 删除「跟随源文件」输出模式；产物只写入用户在 OOBE / 设置中选定的**一个固定 SAF 目录**；不写回、不修改、不删除源包；未设置 / 授权失效时阻止转换并提示重选。 |

**不变**：包名 `com.two.pyramid.converter`、仓库 `2-Pyramid-Studio/2-Pyramid-For-Android`、公开 debug
keystore 签名、net 更新器逻辑与资产命名（`-pure.apk` / `-net.apk` + 各自 `.apk.sha256`）；2.3.x / 2.4.x
可直接覆盖升级；**2.4.0 的 net 更新器可发现 2.5.0**。**无新增运行时依赖 / 权限 / 联网行为**。

## 2. OOBE（5 步）

| 步骤 | 标题 | 内容 | 进入下一步条件 |
|---|---|---|---|
| 1 | 欢迎 | 品牌、`versionName` / `BUILD`、构建类型（pure / net）、能力要点（28 目标 / 8 开关 / 本机转换） | 无 |
| 2 | 使用须知 | 关键摘要 + 打开《最终用户须知》《隐私说明》《免责声明》全文；勾选「我已阅读并同意…」；注明 MIT 授权不受影响 | 必须勾选 |
| 3 | 固定输出目录 | 说明只写入此目录、不写回源包目录；系统目录选择器（SAF，`OpenDocumentTree`）；显示目录名；持久化授权 | 必须选中且可用（`isOutputDirReady` 校验） |
| 4 | 偏好设置 | 主题三档、命名预设、内容生成（默认开）；其余走默认、可在设置调整 | 无 |
| 5 | 完成 | 汇总（法律已同意、输出目录、主题 / 命名 / 内容生成）；「开始使用」 | 写入完成标记 |

- 顶部品牌 + `01 / 05` 计数；底部「上一步 / 下一步」（步骤 2 为「同意并继续」，步骤 5 为「开始使用」）。
- 系统返回：法律阅读器 → 关闭阅读器；step > 0 → 上一步；step == 0 → 首次启动退出应用 / 回放回到设置。
- **进入条件**：`!onboardingDone`（`onboarding_completed && legal_accepted_version == LEGAL_REVISION`）。
  回放由 `MainActivity` 本地状态触发，不重置设置与接受记录；若已接受当前法律版本，第 2 步预先勾选。

### 2.1 法律确认与记录

- 第 2 步勾选是「已阅读并同意」的确认，**不构成 MIT 之外的许可条件**（EULA §0 口径）；拒绝则无法继续
  使用 App（可退出 / 卸载），但 MIT 权利不受影响。
- 接受记录仅本机 `SharedPreferences`：`onboarding_completed`、`legal_accepted_version`（当前
  **`2026-12-20`**，与 `SettingsRepository.LEGAL_REVISION` / legal 生效日期一致）、`legal_accepted_at`
  （首次接受 epoch ms）。不联网、不上传、不验签；卸载 / 清数据后重新引导。
- 法律实质修订时：更新 `LEGAL_REVISION` 与生效日期 → OOBE 要求重新确认；纯错别字不强制。

### 2.2 法律阅读器与 Markdown 渲染

- 入口：**OOBE 第 2 步**（可打开 EULA / PRIVACY / DISCLAIMER 三份全文，可指定初始文档）、
  **设置 → 引导与法律（GUIDE & LEGAL）→ 法律信息**（阅读器共 6 份文档：EULA、PRIVACY、DISCLAIMER、
  THIRD-PARTY-NOTICES、SECURITY、CONTRIBUTING；中文 / English 切换（默认中文），英文加载失败回退中文并提示。
- 自研 `MarkdownText`（零依赖）：`#`/`##`/`###` 标题、段落、`**粗体**`、行内代码、链接、无序/有序列表
  （含缩进嵌套）、引用、表格（表头 + `|---|`）、``` 代码块、`---` 分隔线；未知结构降级纯文本不抛异常。
- 链接：`./X.md` 已知文档 → 应用内切换；`../LICENSE` 等 → GitHub 仓库网页；`http(s)` → 系统浏览器；
  `mailto:` → 邮件；`#anchor` 忽略；相对链接归一并防越界。
- 样式：`Paper` 令牌 / `AppText` / `TwoFAShapes`（暖纸墨、链接 accent 可点、代码表面色 + 等宽、表格发丝线、
  无蓝色 / 无投影）。

## 3. 法律文本与资产同步

- 源：`legal/*.md`（中文）与 `legal/en/*.md`（English）—— EULA / PRIVACY / DISCLAIMER /
  THIRD-PARTY-NOTICES / SECURITY / CONTRIBUTING。
- 工具：`tools/sync-legal-assets.py`（无第三方依赖，Python 3.8+）：
  - `legal/*.md` → `2fa-android/app/src/main/assets/legal/zh/`；`legal/en/*.md` → `.../legal/en/`；
  - 写 **LF**、幂等；`--check` 以 CRLF 归一化比较，缺失 / 多余 / 不同 → exit 1 并列出；
  - 仅 `.md`；目标目录的非 `.md` 文件不参与比较、不被删除。
- 12 份资产（zh/en 各 6）已生成并提交；**不要手改资产**；CI / PR 检查跑 `--check`。

### 3.1 法律条文改动摘要（中英同步）

- **EULA**：新增 §1「首次启动引导（OOBE）与法律确认」、§2「固定输出目录」；§0 注明勾选 / 固定目录不构成
  MIT 之外条件；原 §1–§8 顺延为 §3–§10（2pyr-gen「见第 4 节」、THIRD-PARTY 商标引用「第 6 节」同步）。
- **PRIVACY**：文件访问改为「只读输入包 + 只写固定输出目录、不写回源包、无跟随模式」；本机存储表加 OOBE /
  法律记录、固定目录（SAF 树 URI + 持久授权）、输出行；加法律全文随包、SAF 授权 / 撤销、权利与变更。
- **DISCLAIMER**：§2 固定输出目录 / 空间与失败风险；§4 OOBE 法律确认（不接受无法继续、不影响 MIT 权利）。
- **SECURITY**：支持版本 **2.5.x / 2.4.x / 2.3.x 及更早**；最小权限段（输入 SAF + 固定输出目录）；OOBE 与
  法律确认仅本机 / 自研渲染；边界加 OOBE / SAF / 固定目录未真机。
- **CONTRIBUTING**：OOBE / 法律资产 / 固定输出目录规则、`--check`、版本线 2.5.0 / BUILD 25000、285/6。
- **THIRD-PARTY**：OOBE / 法律阅读器自研（无 WebView / 无第三方 Markdown 库）、零新增依赖；法律文本属
  自身文本（MIT）。

## 4. 固定输出目录（唯一输出模式）

- 删除 `OutputMode { FOLLOW, FIXED }`、`outputMode/_outputMode/setOutputMode/currentOutputMode/KEY_OUTPUT_MODE`
  与设置页「输出模式」分段；输出目录 = `outputPath`（SAF 树 URI，`content://…`，持久授权）。
- OOBE 第 3 步必须先选；**设置 → 转换（CONVERT）→ 固定输出目录**始终显示「固定输出目录」+「选择 / 更换」；
  `ConvertScreen` 选包 / 重试前校验 `SafUtils.isOutputDirReady`，不可用弹窗「尚未设置固定输出目录」+
  「去设置」。
- `ZipQueueService`：删除 FOLLOW / 旧路径 / 回退分支；要求 `outputPath` 非空、`content://`、
  `isSafTreeAccessible`；先写 `cacheDir/converted` staging，成功后 `copyToSafTree`；复制失败抛明确错误
  （队列项 Failed，不暴露 staging 路径），**不静默回退**。
- 旧路径兼容：旧 `FIXED` + 可访问 SAF 树 → 保留并在 OOBE 预填；旧 `FOLLOW`、空值、旧文件系统路径、失效
  授权 → OOBE 必须重选。不自动创建目录、不申请宽泛存储权限。
- 固定目录内同名文件由系统 `DocumentsContract.createDocument` 追加 `(1)` / `(2)`；引擎内命名冲突规则仍生效。

## 5. 迁移与特殊情况

1. **老用户升级**：无 `onboarding_completed` + 无法律接受记录 → OOBE 必现一次；保留主题 / 命名 / 内容生成 /
   转换选项 / 历史 / 开发者模式；输出目录按 §4 判定预填或要求重选。完成后不再重复。
2. **OOBE 回放**：仅重新展示；已接受当前版本则默认勾选；仍要求输出目录可用；不修改 `legal_accepted_at`。
3. **授权被撤销**：系统设置撤销后，设置 / 转换页提示重选；转换前拦截 + 服务端二次校验。
4. **目录被删除 / 改名**：`DocumentFile.fromTreeUri` 或复制失败 → 明确失败原因，提示重选。
5. **OOBE 中断**：各步设置即时写入（主题 / 命名 / 内容生成 / 输出目录），完成标记在「开始使用」时写入；
   中断后重新进入 OOBE，已选设置保留。
6. **法律版本**：EULA / PRIVACY / DISCLAIMER 实质变更时更新 `LEGAL_REVISION`（当前 `2026-12-20`）与生效
   日期；纯错别字不强制重新确认。
7. **真机不可用**：无模拟器 / 设备；SAF 选择器、OOBE 交互、系统返回无法实际点击；以编译 + 静态 + 资产 / APK
   检查为准。

## 6. 验证记录

- 静态：`python tools/sync-legal-assets.py --check` → **12 份一致**（zh/en 各 6；0 缺失 / 0 不同 / 0 多余），
  exit 0；`GITHUB_REF_NAME=Stable-2.5.0 python tools/set_version.py --check` → **6/6**，exit 0；
  `node tools/generate-android-brand.mjs --check` 一致；YAML 解析通过；`docs/compose` 全仓 0；30 个 md
  本地链接 0 断链；`grep -ri tauri convert-core/src` 空；旧桌面/Android URL 0。
- Rust：`cargo test --lib` **285 passed / 6 ignored**、`android_smoke` **6 passed**、`cargo build --release --examples`
  OK（引擎行为未变，仅 crate 2.5.0/25000）；host 差分 `run_host_engine_2.206.0.ps1 -Force`（2.5.0 runner，
  `E:\DevCaches\rust-target\release\examples\convert_cli.exe`）对 2.206.0 oracle **21/21 PASS，unexplained=0**；
  抽检 `2pyr-gen.json` 为 `generator_version=2.5.0` / `generator_build=25000`、options 7 项、
  `generate_content` 开关正确，104 目标 `pack.mcmeta` `[104,0]`。
- Kotlin / APK：`assemblePureDebug :app:assembleNetDebug :app:assemblePureRelease :app:assembleNetRelease`
  → **BUILD SUCCESSFUL 35.7s**（仅 `ClickableText` deprecated 警告）；两 release APK
  `com.two.pyramid.converter` / versionCode **25000** / versionName **2.5.0** / minSdk 31 / targetSdk 37 /
  arm64-v8a；pure 无 `INTERNET`/`REQUEST_INSTALL_PACKAGES`/FileProvider/updater，net 有（authority
  `com.two.pyramid.converter.updater`）；证书 `d1f93969…06ec`；zipalign + apksigner v2 通过；`.so` 与磁盘
  逐字节一致（6,897,656 B，sha256 `db59c34b…704dac`，内嵌 `2.5.0/25000`）；`assets/legal/{zh,en}` **12 份 /
  125,196 B**（与 `legal/` 归一化一致）、`assets/UImage` **80 项 / 570,387 B** 不变；**无新增权限 / 依赖 /
  WebView**（`libs.versions.toml` 未改、THIRD-PARTY 依赖表不变、dex 无 WebView）。
- 固定输出目录 / OOBE 静态核对：Kotlin 中 `OutputMode`/`FOLLOW`/`currentOutputMode`/`setOutputMode`/
  `KEY_OUTPUT_MODE` 代码 0 引用；`getExternalFilesDir` 0；`ZipQueueService` 先 `isOutputDirReady`（否则抛错）、
  `copyToSafTree` 失败抛错（无 staging 回退）；`ConvertScreen` 三处 `ensureOutputDir` 守卫 + 「去设置」弹窗；
  `SettingsScreen` 仅「固定输出目录」+ 选择/更换，GUIDE & LEGAL 含「法律信息」「重新查看使用引导」；
  `MainActivity` `!onboardingDone || replayOobe`；`OobeScreen` `STEP_COUNT=5`、法律必须勾选、目录必须
  `isOutputDirReady`（ON_RESUME 重算）、EULA/PRIVACY/DISCLAIMER 可读、完成才 `completeOnboarding`、
  回放预勾选且不覆盖接受时间；`LegalScreen` 6 文档 + 中/英 + 链接路由 + `BackHandler`；`MarkdownText`
  零依赖、12 份法律资产 JVM 解析 harness ALL PASS（含 table/code/list/quote/链接路由用例）。
- 本地 release 资产（`_sync/dist/2-Pyramid-Android-2.5.0-{pure,net}.apk`，与 CI 字节略有差异属预期）：
  pure **11,933,279 B** sha256 `239b4b55150f67a745665e3f99b1420679aae3221f7e51e3e025ecde2065d8dd`；
  net **11,966,586 B** sha256 `5474c0278fae82462ee17f8aa45b51f023c27c89ee5ac34b04f159d01344dc1d`；
  相对 2.4.0：pure +175,548 B / net +159,164 B（法律资产 + OOBE/阅读器代码，`.so` 大小不变）。
- CI / 发布：commit → push main → tag `Stable-2.5.0` → CI → 4 资产（`-pure` / `-net` + 各自 `.apk.sha256`）+
  Release 正文 = `docs/news-2.5.0.md` + 两个 CI 哈希（结果见下）。
- 独立验证报告：`_sync/reports/oobe-2.5-verify.md`（326 行；结论 PASS，无 FAIL）。

### 6.1 发布结果（2026-12-20）

- **提交**：`8f98f2d`（convert-core 2.5.0/25000）→ `8ced790`（OOBE/法律阅读器/固定输出目录，Kotlin）→
  `5b73e6c`（法律 12 份 + 资产同步工具 + `assets/legal` 12 份）→ `3175b15`（docs/release：BUILD 25000、
  README/CHANGELOG/news/oobe 文档、CI legal 检查）；tag **`Stable-2.5.0`** → `3175b15`。
- **Release**：<https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/releases/tag/Stable-2.5.0>
  （标题 `2-Pyramid for Android Stable 2.5.0-BUILD25000`，Latest，非草稿/非预发布；4 资产）。
- **CI**：build run `50598691306` success（4m33s；两 debug APK + legal 资产检查）；release run
  `50598696720` success（6m59s；校验版本/法律资产 → 双 flavor release → 4 资产 → Release 正文 = news + 两哈希）。
- **CI 产物**（已下载复核：与同名 `.sha256` 一致、Release 正文含两哈希、包名/版本/权限/签名正确）：
  - `2-Pyramid-Android-2.5.0-pure.apk`：**11,933,275 B**，SHA-256 `797e0324b2a21793f9c7dd2bd0eeba50bee38d7fb8b91cb3e86c7da6f3d120ed`；
  - `2-Pyramid-Android-2.5.0-net.apk`：**11,966,582 B**，SHA-256 `ba5c244809e29b6b4e887f43b470ccc66300c7f9f3eb1aed014608870e588f09`；
  - 两 APK：`com.two.pyramid.converter` / versionCode 25000 / versionName 2.5.0 / minSdk 31 / targetSdk 37 /
    arm64-v8a；pure 无 `INTERNET`/`REQUEST_INSTALL_PACKAGES`，net 有；证书 SHA-256 `d1f93969…06ec`；
  - CI APK 内含 `assets/legal/{zh,en}` 12 项、`assets/UImage` 80 项；`.so` 含 `2.5.0` 与 `25000` 标记、
    不含 `2.4.0`/`24000`（CI 工具链构建的 `.so` 为 6,898,264 B，与本地 6,897,656 B 略有差异，字符串布局不同
    属预期；CI 与本地 APK 体积各差 4 B 亦属预期）。
- **本地 release 资产**（`_sync/dist/2-Pyramid-Android-2.5.0-{pure,net}.apk`）：pure 11,933,279 B
  `239b4b55…65d8dd`；net 11,966,586 B `5474c027…44dc1d`。
- **更新器**：2.4.0 net 更新器按 `2-Pyramid-Android-<ver>-net.apk` + Stable 渠道可发现 2.5.0；updater 代码未改。

## 7. 边界 / 风险

1. 无真机 / 模拟器：OOBE 视觉、SAF 目录选择、系统返回、权限撤销流程无法实际点击；以编译 + 静态 +
   APK / 资产检查为准。
2. SAF 目录授权依赖系统；不同厂商文件管理器对 `OpenDocumentTree` 的呈现可能不同；仅接受 `content://` 树 URI。
3. 旧 `FIXED` 文件系统路径不再支持（历史遗留）；这类用户需在 OOBE 重选目录。
4. 固定目录内同名文件由系统接口追加 `(1)` / `(2)`；引擎内命名冲突规则仍生效。
5. 不提供「跟随源文件」与「输出到源包目录」；这是本版**有意行为变更**，已写入 news / CHANGELOG / README。
6. 法律文本更新与接受记录仅本机，不联网、不验签；卸载 / 清数据后重新引导。
7. `LEGAL_REVISION` 与 `legal/*.md` 生效日期需人工保持同步；CI 仅校验资产同步与版本一致性。
8. 大包转换期间用户撤销目录权限 → 转换后复制失败，队列项记 Failed 并保留原因；staging 产物由缓存清理，
   不暴露为结果。
