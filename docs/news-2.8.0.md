# 2.8.0

> 本次主题：**同步桌面 2.207.0 引擎 —— 移除转换期着色器适配与删除**。转换页 / 设置里的「着色器适配」与
> 「彻底删除 shaders」两个开关及对应任务全部删除；Java 转换现在**原样保留**包内 `shaders/` / `post_effect/`，
> 不再改写或删除，目标版本兼容性由着色器自身决定。转换开关由 **8** 个减为 **6** 个，`2pyr-gen.json` 记录的
> 开关由 **7** 项减为 **5** 项；EULA / 隐私说明 / 免责声明 / 安全策略 / 贡献指南同步更新。
> 目标版本仍为 **28** 个（27 Java + Bedrock），2.5.0 OOBE / 法律阅读器 / 固定输出目录、2.6.0 全页面动效与
> 「界面动画」三档、2.7.0 Editorial 排版与视觉全部保留。**无包名 / 仓库 / 签名 / 更新器 / 权限 / 依赖 / 联网
> 变化**；`LEGAL_REVISION` 保持 `2026-12-20`，**2.7.x 直接覆盖升级不重新弹 OOBE**。
> 本版是普通 `Stable-` 更新（非强制）；Android 未移植桌面 2.207.0 的独立 core crate / CLI / C ABI（见下文）。

**构建号：** `BUILD 28000` ｜ **tag：** `Stable-2.8.0` ｜ **最低系统：** Android 12（API 31）

---

## 一、引擎同步桌面 2.207.0：移除转换期着色器适配与删除

- **删掉两个任务与实现**：`adapt_java_shaders`（`natives/surgeon/shader_adapt.rs`）与
  `delete_shaders_folder`（`natives/eraser/drop_shaders.rs`）连同任务注册、派发与测试一并移除；任务元数据
  表 **94 → 93**，`adapt_java_shaders` 从辅助表移除。Bedrock 的 Java shader 结构转存
  （`bedrock_convert/shaders.rs`）也删除，j2b 不再复制 `.vsh` / `.fsh` 或生成 material stub。
- **版本边保留、任务清空**：桌面 2.207.0 的选择是「保留版本图连通性、不再携带着色器任务」——`6→7`（仍保留
  `generate_snow_bucket`）、`7→6`（空任务边）、`22→32`、`32↔34`、`34↔42`、`42↔46`（仍含马 UI / 盔甲 / 浅色
  木板 / 物品定义）、`46↔55`（仍含 CIT）、`69↔75`、`75↔84`、`84↔88`、`88↔97`（仍含白杨木板）、
  `97↔104` 等全部保留；Bedrock 边 `84/88/97/104 ↔ 1000` 不变。
- **Java 着色器原样保留**：转换器不再改写 `shaders/` / `post_effect/`，也不再提供整棵删除；目标版本兼容性
  由着色器自身决定。Bedrock 转换仍会剥离 Java-only 目录（含 Java shader）。
- **开关与元数据**：UniFFI `ConvertOptions` 移除 `adapt_shaders` / `delete_shaders`（10 → **8** 字段）；
  `2pyr-gen.json` 的 `GenOptions` 移除同名两项（7 → **5** 项：`fix_alpha_layers`、`convert_item_definitions`、
  `convert_cit`、`delete_cit`、`generate_content`）。旧配置 / 旧 `SharedPreferences` 里的这两个键不再读取，
  残留值不会报错、也不会生效。
- **默认产物相对 2.7.0 会变化**：带 `shaders/` / `post_effect/` 的包不再被适配或删除（**属预期**，不是回归）；
  不带着色器的包产物不变（除 `2pyr-gen.json` 少两个键）。
- **Android 未同步的桌面 2.207.0 内容**：`two-pyramid-core` 抽为独立 crate、独立 CLI、C ABI / Python 绑定、
  Fast-Pack 基准与桌面 CI / PR / CODEOWNERS、商店文案为**桌面专属**——Android 已有自己的 `convert-core`
  crate、UniFFI facade 与 `build.yml` / `release.yml`，本版只同步转换行为与开关变化。

## 二、UI / 设置：转换开关 8 → 6

- **转换页**：移除「着色器适配」「彻底删除 shaders」两行与「彻底删除 shaders」二次确认（含对应文案与 `DangerKind`
  分支）；危险开关只剩「彻底删除 CIT」；其余开关、默认值、入队快照、命名模板、排序与布局不变。
- **设置页**：选项摘要去掉着色器项；`ConvertOptions` 仍为 6 个开关：图层修复（默认关）、内容生成（默认开）、
  1.21.4+ 物品定义升级（默认开）、OptiFine CIT 转换（默认关）、彻底删除 CIT（默认关）、写入转换参数文件
  （默认开）。
- **计数**：首页墨色舞台块与 OOBE 欢迎步 2×2 能力卡的「转换开关」指标 **8 → 6**（仍为
  28 目标版本 / 6 转换开关 / 0 上传·遥测）；OOBE 偏好步的选项提示同步去掉「着色器适配」。
- **不变的 UI**：2.5.0 五步 OOBE、6 份法律全文阅读器、固定输出目录、2.6.0 全页面动效与「界面动画」三档、
  2.7.0 Editorial Paper / Stage 排版（`StageBackdrop`、编辑字阶、`Editorial.kt`、首页 / OOBE / 法律阅读器
  布局）全部保留；无新权限 / 依赖 / 联网；设置项仅移除两个着色器开关、不新增。

## 三、法律与 `2pyr-gen.json`

- **`2pyr-gen.json` 记录五个开关**：图层修复、物品定义升级、OptiFine CIT 转换、彻底删除 CIT、内容生成；
  `write_gen_metadata` 本身不是记录项。`EULA` 与 `PRIVACY`（中 / 英）同步为「五个开关」并更新列表。
- **`DISCLAIMER`（中 / 英）**：不再把「着色器」列为被改写对象；明确「Java 着色器不做版本适配，可能在目标版本
  失效或导致客户端崩溃」。
- **`SECURITY`（中 / 英）**：支持版本改为 **2.8.x / 2.7.x / 2.6.x / 2.5.x / 2.4.x 及更早**；着色器改为
  文本 / JSON 处理（Java 不再改写或删除，Bedrock 仍剥离 Java-only 目录）；输入解析边界改引桌面 2.207.0。
- **`CONTRIBUTING`（中 / 英）**：版本线 → **2.8.0 / BUILD 28000**，引擎 → 桌面 **2.207.0**，开关数八 → 六，
  差分基线 → 2.207.0，并补「不做转换期着色器适配 / 删除」的约定。
- **生效日期与 `LEGAL_REVISION` 保持 `2026-12-20`**：本版只是把「转换参数记录」的开关列表收窄（少记两项），
  **没有新增采集、权限、联网或用户义务**；桌面 2.207.0 同样只改开关数、未改其法律生效日期。因此
  **2.7.x 直接覆盖升级不会重新弹 OOBE**（需要时可在设置里回放）。12 份资产由
  `tools/sync-legal-assets.py` 从 `legal/` 重新生成，`--check` 守零漂移。

## 四、版本与升级

- **版本 / 构建号**：`2.8.0` / BUILD `28000`；`convert-core` crate 2.8.0、`build.rs` 默认 `BUILD_NUMBER`
  28000（`2pyr-gen.json` 报告 2.8.0 / 28000）；引擎与桌面 **2.207.0** 同源。
- **不变**：28 个目标（27 Java + Bedrock；最新 26.4-26.4.1 / `pack_format` 104）、26.4 霜冻内容策略、
  旧原版模型参考数据（24 档 / 28 jar）、包名 `com.two.pyramid.converter`、仓库
  `2-Pyramid-Studio/2-Pyramid-For-Android`、公开 debug keystore 签名、net 更新器行为与资产命名。
- **升级路径**：2.3.x–2.7.x 的 pure / net 均可**直接覆盖升级**到 2.8.0（同包名、同签名；设置 / 历史 /
  固定输出目录保留）；**2.7.x 升级不重新弹 OOBE**；2.4.x 及更早仍按 2.5.0 规则显示一次；2.2.0 及更早的
  `com.twopyramid.twofa` 仍是不同应用（不能覆盖升级）。
- **更新器**：**2.7.0 的 net 更新器可发现并升级到 2.8.0**（仅手动、仅 Stable / Safe；更新器代码本版未改）。

## 五、验证

- **host 单测**：`cargo test --lib` → **279 passed / 0 failed / 6 ignored**（2.7.0：285 passed；少掉的 6 个为
  着色器适配 / 删除相关用例）；`cargo test --test android_smoke` → **5 passed**（2.7.0：6；原
  `delete_shaders` 用例改为断言两棵 shaders 树**逐字节原样保留**、`2pyr-gen.options` 恰为 **5 项**且不含
  `adapt_shaders` / `delete_shaders`）；`cargo check --all-targets` 通过；`cargo build --release --examples`
  通过；`grep -ri tauri convert-core/src` 为空。
- **静态 / 一致性**：`python tools/set_version.py --check --version Stable-2.8.0` → 6 项通过；
  `python tools/sync-legal-assets.py --check` → **12/12 一致**（zh / en 各 6）；`node tools/generate-android-brand.mjs --check`
  → 全部一致；`BUILD` = 28000、`versionName` = 2.8.0、`convert-core` = 2.8.0、`build.rs` 默认 `BUILD_NUMBER` = 28000。
- **Kotlin / APK**：重新生成 `.so` + UniFFI binding（`tools/build-rust-android.bat arm64-v8a`，exit 0；binding 中
  `ConvertOptions` 为 8 字段、无 `adaptShaders` / `deleteShaders`）后：
  `SKIP_RUST_BUILD=true ./gradlew :app:compilePureDebugKotlin :app:compileNetDebugKotlin` → **BUILD SUCCESSFUL**
  （15s；唯一警告为既有的 `MarkdownText.kt` `ClickableText` deprecated）；`SKIP_RUST_BUILD=true ./gradlew
  :app:assemblePureDebug :app:assembleNetDebug` → **BUILD SUCCESSFUL**（8s，产出 pure / net debug APK）。
  **未构建 release APK、未真机安装与更新器实测**。
- **未验证**：真机；**2.207.0 host 差分 oracle 未重跑**（`_sync/reference/` 仍为 2.204.0 / 2.206.0，2.206.0
  oracle 不再适用于着色器行为；详见 `docs/desktop-sync-2.207.md` §3）。

## 六、已知限制

- **着色器不再做版本适配**：跨版本后自定义 core shader / 光影是否可用由着色器自身决定；不再有「着色器适配」
  或「彻底删除 shaders」开关——需要移除时请在转换后手动处理产物（本版起 Java 产物原样保留这些文件）。
- **未在真机验证**：构建 / 单测 / 静态检查在 PC 完成；真机首次 UImage 解压、TMPDIR、JNA 跨线程进度回调、
  SAF 输入 / 输出、大包（256x / 512x）内存与耗时尚需确认。
- **2.5.0 / 2.6.0 / 2.7.0 的既有真机项不变**：OOBE 交互与返回、SAF 目录选择 / 持久授权 / 撤销、固定输出目录
  写入与失败路径、动效观感 / blur / 墨点时序、新排版观感 / 大字号 / 小屏 640dp / 长路径 / 深色对比 / 表格
  横向滚动 / 长文滚动均未真机验证。
- **2.7.0 排版项目未在真机验证**（同上；本版未改视觉）。
- **Android 边界不变**：只输出 zip、只写固定输出目录；无 CLI / C ABI / 分析页 / 文件夹输出 / 性能档位；
  Bedrock 双向转换实验性；OptiFine CIT 默认关闭；仅 arm64-v8a。
- **更新流程未真机验证（仅 net）**；更新只覆盖 Stable / Safe，不支持增量 / 断点续传；官方 APK 使用公开
  debug keystore 签名（不能证明来源，完整性以 Release `.sha256` 为准）。
- **未做 2.207.0 host 差分 oracle**（见 `docs/desktop-sync-2.207.md` §3；改动转换行为，发布前建议补跑）。

## 七、安装 / 校验

发布资产（共 4 个）：`2-Pyramid-Android-2.8.0-pure.apk`、`2-Pyramid-Android-2.8.0-net.apk`，以及各自同名
`.apk.sha256`。下载对应构建后校验：

```bash
sha256sum -c 2-Pyramid-Android-2.8.0-pure.apk.sha256   # 或 -net 版
```

```powershell
Get-FileHash .\2-Pyramid-Android-2.8.0-net.apk -Algorithm SHA256
```

两个 APK 的 SHA-256 由 CI 构建后分别计算，随 Release 附带同名 `.apk.sha256` 并写在 Release 正文
（news 不写死哈希）。<!-- SHA256: CI-computed; see release body and .apk.sha256 assets -->

> **签名说明**：官方打包使用仓库内公开的 **debug keystore**（`tools/ci/debug.keystore`，Android 标准 debug
> 值），便于覆盖安装与自建包互操作；它不是发行级密钥，**任何人都能重签**。请只从本仓库 Releases 下载并用
> `.sha256` 校验；需要更强保证请从源码自行构建。

---

## English summary

**2.8.0** syncs the Android conversion core with **desktop 2.207.0** and removes **conversion-time shader
adaptation and deletion**. The `adapt_java_shaders` and `delete_shaders_folder` tasks (plus `shader_adapt.rs`,
`drop_shaders.rs` and Bedrock's Java-shader structural transfer) are gone; version edges remain in the graph
without shader tasks. Java conversion now **preserves `shaders/` / `post_effect/` as-is** — no rewriting and no
whole-tree deletion; target compatibility is up to the shader. The `adapt_shaders` / `delete_shaders` switches
are removed from the conversion page and Settings (danger confirmation now covers only delete-CIT), the
conversion option count drops **8 → 6** (Home and OOBE metrics show 28 targets / 6 toggles / 0 uploads), and
`2pyr-gen.json` now records **five** switches instead of seven. Stale config / `SharedPreferences` keys for the
removed switches are ignored. The JSON `options` list is now `fix_alpha_layers`, `convert_item_definitions`,
`convert_cit`, `delete_cit`, `generate_content`.

**Legal (Chinese / English, 12 in-app assets regenerated)**: the EULA and privacy policy describe five recorded
switches; the disclaimer states Java shaders are not version-adapted; the security policy lists supported lines
2.8.x / 2.7.x / 2.6.x / 2.5.x / 2.4.x and earlier and describes shaders as text/JSON handled only (Java no
longer rewritten or deleted; Bedrock still strips Java-only directories); the contributing guide moves to
2.8.0 / BUILD 28000 / desktop 2.207.0. **Effective dates and `LEGAL_REVISION` stay `2026-12-20`** — this is a
narrowing of recorded parameters, with no new collection, permission, network or user obligation (desktop
2.207.0 likewise changed the switch count without moving its effective dates), so **2.7.x installs in place
without re-showing OOBE**.

The target list (28: 27 Java + Bedrock; latest 26.4-26.4.1 / format 104), 2.5 OOBE / legal reader / fixed
output directory, 2.6 full-page motion and "Interface animations", and 2.7 Editorial typography/visuals are
unchanged. Package, repository, signing key, permissions, dependencies, network and the updater are unchanged;
2.3.x–2.7.x install over each other directly and **a 2.7.0 net build can discover 2.8.0**. Desktop-only 2.207.0
work — the standalone `two-pyramid-core` crate, CLI, C ABI / Python bindings, Fast-Pack benchmark and desktop CI
changes — is **not** ported (Android already has its own crate, UniFFI facade and CI). The default output
changes versus 2.7.0 for packs with shaders (expected, not a regression). Not device-validated; no 2.207.0 host
differential oracle was run (see `docs/desktop-sync-2.207.md`).

**Install** — sideload from GitHub Releases (Android 12+, arm64-v8a); verify the published `.apk.sha256`; APKs
use the project's public debug keystore, not a distribution key.

---

完整变更记录见 [CHANGELOG.md](../CHANGELOG.md) · 引擎同步记录见 [docs/desktop-sync-2.207.md](./desktop-sync-2.207.md) · 法律文本见 [legal/EULA.md](../legal/EULA.md) 与 [legal/PRIVACY.md](../legal/PRIVACY.md)
