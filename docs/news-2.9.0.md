# 2.9.0

> 本次主题：**全应用装饰标签清理**。首页移除 `WORKBENCH / 01`、`ARCHIVE`、`PREFERENCES` 英文眉题与英文品牌标语，
> 状态条 `OUTPUT / QUEUE / ENGINE` 改为「输出 / 队列 / 引擎」；OOBE 移除 `ONBOARDING` / `FLOW` 等装饰与英文步骤
> 小标并改为中文；法律阅读器去掉 `LEGAL LIBRARY` / `LEGAL /` / `NEXT /` 等英文前缀；设置分组标题与 `DIR` 等
> 局部英文标签中文化。**布局、动效、交互与全部功能保留**，不改 Kotlin 逻辑 / UI 结构 / Rust 引擎。
> 引擎仍与桌面 **2.207.0** 同源（28 目标 / 6 转换开关 / `2pyr-gen.json` 5 项）；无权限 / 依赖 / 联网 / 包名 / 仓库 /
> 签名 / 更新器变化；`LEGAL_REVISION` 保持 `2026-12-20`，**2.8.x 直接覆盖升级不重新弹 OOBE**。
> 本版是普通 `Stable-` 更新（非强制）；发布 APK 由 `Stable-2.9.0` tag 触发的 Release workflow 构建，并附带同名 `.sha256` 资产。

**构建号：** `BUILD 29000` ｜ **tag：** `Stable-2.9.0` ｜ **最低系统：** Android 12（API 31）

---

## 一、首页

- **墨色舞台块**：眉题 `WORKBENCH / 01` 改为纯数字 `01` 索引（编号保留）；`PURE | NET` 徽标、32sp「开始转换」、
  说明、三指标（**28 目标版本 / 6 转换开关 / 0 上传·遥测**）、胶囊 CTA、阶梯水印、整卡可点与按压缩放均不变。
- **品牌头**：英文标语 `Modern Universal Multi-Version Resource Pack Converter` 改为中文
  「现代化通用多版本资源包转换器」；meta 去掉 `for Android ·` 前缀（仍显示 `v2.9.0 · BUILD 29000 · pure/net`）；
  右侧十字准星不变。
- **快捷入口**：历史记录 / 设置两张卡移除 `ARCHIVE` / `PREFERENCES` 英文眉题，保留 `02` / `03` 编号、图标、
  中文标题、描述、记录条数与箭头；卡片高度（126dp）、12dp 圆角与布局不变。
- **状态条**：`OUTPUT` / `QUEUE` / `ENGINE` 三列标签改为「输出 / 队列 / 引擎」；固定输出目录、队列状态、引擎状态 /
  `core 2.9.0` 的数值、圆点颜色与三列权重不变。
- **页脚 / 动效**：标尺线 +「本地处理 · 无账号 · 无遥测」/ 版本 · BUILD 不变；页面错峰、进出 blur、按压缩放等
  动效不变。

## 二、OOBE（首次引导）

- **顶栏**：移除 `ONBOARDING` 眉题，右侧只保留 `01 / 05` 步骤计数；紧凑品牌头与 5 段进度轨不变。
- **步骤小标中文化**：`WELCOME / 欢迎` →「初次使用」、`TERMS / 使用须知` →「开始之前」、
  `OUTPUT / 输出目录` →「输出位置」、`PREFERENCES / 偏好` →「偏好」、`READY / 完成` →「完成」；大编号
  `01`–`05`、32sp 标题、说明与标尺线不变。
- **欢迎步**：流程提示去掉 `FLOW` 眉题，提示正文（「开始前有 4 步设置…」）不变；2×2 能力卡与版本 / BUILD /
  PURE·NET 徽标不变。
- **使用须知 / 输出目录 / 偏好**：文档卡、确认卡、法律必勾；目录卡 `DIR` →「目录」、`CURRENT / 当前目录`
  →「当前目录」，SAF 选择、持久授权与错误提示不变；偏好步主题分段、命名 2 列卡与内容生成开关均不变。
- **完成步**：`SUMMARY / 摘要` →「摘要」；墨色横幅 `READY` →「开始使用」，点击即开始使用；完成说明中
  `GUIDE & LEGAL` 英文括注改为「设置 → 引导与法律 → 法律信息」。
- **保持不变**：5 步结构、编号、进度轨、2×2 卡 / 文档卡 / 规则行 / 命名卡、底部 46dp 主按钮、回放预勾选、
  `completeOnboarding` 时机、返回键与墨点 / 错峰动效。

## 三、法律阅读器

- **文档库**：顶栏 `LEGAL / 文档库` →「文档库」；Hero 眉题 `LEGAL LIBRARY` →「法律文档」；6 张 2 列文档卡、
  编号、中英标题、摘要、元信息与仓库链接不变。
- **阅读页**：顶栏与纸张阅读卡 `LEGAL / 0X` →「文档 0X」；错误卡 `LEGAL / ERROR` →「读取失败」；文末
  `NEXT / 下一份` →「下一份」；编号 LabelTile、meta 带、H1/H2/H3、14sp/27sp 正文、列表 / 引用 / 表格 / 代码块
  与「下一份 / 返回文档库」逻辑不变。
- **行为不变**：目录 ↔ 阅读双模式、返回层级（OOBE 入口直接关闭）、语言切换与 EN→ZH 回退、链接路由、
  加载 / 错误重试、滚动复位、`initialDoc` 预选与 Markdown 解析器均未改。

## 四、设置

- **分组标题中文化**：`APPEARANCE` / `CONVERT` / `DATA` / `GUIDE & LEGAL` / `DEVELOPER` / `ABOUT` →
  「外观 / 转换 / 数据 / 引导与法律 / 开发者 / 关于」。
- **不变**：全部设置行、开关、摘要与交互；转换选项仍为 **6 个开关**、`2pyr-gen.json` 记录 **5 项**；主题 /
  强调色 / 界面动画 / 动画速率、固定输出目录、清空历史、引导回放、法律信息、开发者模式与关于信息不变。

## 五、不变、兼容与法律

- **引擎 / 功能不变**：仍与桌面 **2.207.0** 同源；28 个目标（27 Java + Bedrock）、Java 着色器原样保留、
  6 个转换开关、`2pyr-gen.json` 记录 5 项；未改 Kotlin 逻辑 / UI 结构 / 布局尺寸 / 动效 / 交互，未改 Rust 引擎。
- **无新增权限 / 依赖 / 联网 / 数据采集**；包名 `com.two.pyramid.converter`、仓库
  `2-Pyramid-Studio/2-Pyramid-For-Android`、公开 debug keystore 签名、net 更新器行为与资产命名不变。
- **版本串同步**：`convert-core` crate `Cargo.toml` / `Cargo.lock` → 2.9.0、`build.rs` 默认 `BUILD_NUMBER`
  → 29000；只影响 `2pyr-gen.json` 报告的生成器版本（2.9.0 / 29000），转换行为不变。
- **法律**：
  - `legal/CONTRIBUTING.md` / `legal/en/CONTRIBUTING.md`：版本线 → **2.9.0 / BUILD 29000**，引擎仍桌面
    **2.207.0**；补 2.9.0 装饰标签 / 文案约定（中文小标、技术标识保留、不改布局 / 动效 / 交互）。
  - `legal/SECURITY.md` / `legal/en/SECURITY.md`：支持版本 → **2.9.x / 2.8.x / 2.7.x / 2.6.x / 2.5.x 及更早**。
  - `EULA` / `PRIVACY`（中英）：保持 2.8.0 口径与全部正文（转换选项 6 个开关、`2pyr-gen.json` 记录 5 个开关）；
    `DISCLAIMER` / `THIRD-PARTY-NOTICES` 未改。
  - **生效日期与 `LEGAL_REVISION` 保持 `2026-12-20`**：本版仅装饰标签清理与版本行更新，无新增采集、权限、
    联网或用户义务，**2.8.x 直接覆盖升级不重新弹 OOBE**。12 份资产由 `tools/sync-legal-assets.py` 重新生成。
- **升级路径**：2.3.x–2.8.x 的 pure / net 均可直接覆盖升级到 2.9.0（同包名、同签名；设置 / 历史 / 固定输出目录
  保留）；2.8.x 升级不重新弹 OOBE；2.4.x 及更早仍按 2.5.0 规则显示一次；2.2.0 及更早的 `com.twopyramid.twofa`
  仍是不同应用（不能覆盖升级）。
- **更新器**：**2.8.0 的 net 更新器可发现并升级到 2.9.0**（仅手动、仅 Stable / Safe；更新器代码本版未改）。

## 六、安装 / 校验

> **发布状态**：`Stable-2.9.0` tag 触发 `.github/workflows/release.yml` 构建两版 APK 与各自的 `.sha256`，
> 随 GitHub Release 发布；以下为 Release 资产名与校验步骤。

发布后 Release 资产（共 4 个）：`2-Pyramid-Android-2.9.0-pure.apk`、`2-Pyramid-Android-2.9.0-net.apk`，以及各自
同名 `.apk.sha256`。下载对应构建后校验：

```bash
sha256sum -c 2-Pyramid-Android-2.9.0-pure.apk.sha256   # 或 -net 版
```

```powershell
Get-FileHash .\2-Pyramid-Android-2.9.0-net.apk -Algorithm SHA256
```

两个 APK 的 SHA-256 由 CI 构建后分别计算，随 Release 附带同名 `.apk.sha256` 并写在 Release 正文
（news 不写死哈希）。<!-- SHA256: CI-computed; see release body and .apk.sha256 assets -->

> **签名说明**：官方打包使用仓库内公开的 **debug keystore**（`tools/ci/debug.keystore`，Android 标准 debug
> 值），便于覆盖安装与自建包互操作；它不是发行级密钥，**任何人都能重签**。请只从本仓库 Releases 下载并用
> `.sha256` 校验；需要更强保证请从源码自行构建。

## 七、验证

- **静态 / 一致性（本次发布准备实际执行）**：`python tools/set_version.py --check --version Stable-2.9.0` → 6 项
  通过（tag、versionName、BUILD、versionCode、README 徽章、news 文件）；`python tools/sync-legal-assets.py --check`
  → **12/12 一致**（zh / en 各 6）；`git diff --check` 通过；`BUILD` = 29000、`versionName` = 2.9.0、
  `convert-core` = 2.9.0、`build.rs` 默认 `BUILD_NUMBER` = 29000。
- **编译 / 测试边界**：2.9.0 的清理改动在 PR #2 中已完成，`SKIP_RUST_BUILD=true ./gradlew.bat
  :app:compilePureDebugKotlin :app:compileNetDebugKotlin` 通过；Rust 引擎未改，单测沿用 2.8.0 记录（`cargo test
  --lib` 279 passed / 6 ignored、`android_smoke` 5 passed），未在本版重跑；本机未构建 release APK、未跑真机 /
  更新器实测，release APK 由 `Stable-2.9.0` workflow 构建。

## 八、已知限制

- **装饰标签清理未在真机复测（2.9.0）**：本版只改文案与装饰标签，不改布局尺寸、动效、交互与功能；中文标签在
  小屏 / 系统大字号 / 深色下的换行与对比仍建议真机走查首页 → OOBE → 法律目录 / 阅读 → 设置。
- **既有真机项不变**：2.5.0 OOBE / SAF / 固定输出目录、2.6.0 动效与「界面动画」、2.7.0 排版与大字号 / 小屏 /
  长路径 / 深色 / 表格与长文滚动、2.8.0 引擎同步后的着色器行为均未真机全量验证。
- **Android 边界不变**：只输出 zip、只写固定输出目录；无 CLI / C ABI / 分析页 / 文件夹输出；Bedrock 实验性；
  OptiFine CIT 默认关闭；仅 arm64-v8a；net 更新器未真机验证；官方 APK 使用公开 debug keystore 签名
  （不能证明来源，完整性以 Release `.sha256` 为准）。

---

## English summary

**2.9.0** is a **decorative-label cleanup** release across the whole app, with no Kotlin logic, layout-size, motion,
interaction or engine changes. **Home**: the ink stage kicker `WORKBENCH / 01` becomes the numeric `01` index
(the number stays), `ARCHIVE` / `PREFERENCES` kickers are removed from the history / settings cards (numbers `02` /
`03`, icons, titles and descriptions stay), the English brand tagline becomes 「现代化通用多版本资源包转换器」 and
the `for Android ·` meta prefix is dropped, and the status strip labels `OUTPUT` / `QUEUE` / `ENGINE` become
「输出 / 队列 / 引擎」. **OOBE**: `ONBOARDING` is removed from the header (keeping `01 / 05`), step kickers become
「初次使用 / 开始之前 / 输出位置 / 偏好 / 完成」, the `FLOW` kicker is removed, `DIR` →「目录」,
`CURRENT / 当前目录` →「当前目录」, `SUMMARY` / `READY` are localized (banner 「开始使用」), and the
`GUIDE & LEGAL` parenthetical is dropped; the 5 steps, progress rail, cards, SAF picking, motion and legal / fixed-
directory constraints are unchanged. **Legal reader**: `LEGAL / 文档库` →「文档库」, `LEGAL LIBRARY` →「法律文档」,
`LEGAL / 0X` →「文档 0X」, `LEGAL / ERROR` →「读取失败」, `NEXT / 下一份` →「下一份」; library / reader modes,
language switching, Markdown rendering and navigation are unchanged. **Settings**: group titles become
「外观 / 转换 / 数据 / 引导与法律 / 开发者 / 关于」, with all rows, toggles and summaries unchanged.

The **engine stays at desktop 2.207.0** (28 targets, 6 conversion switches, 5 `2pyr-gen.json` records, Java shaders
preserved as-is); **no permission, dependency, network, data, package, repository, signing or updater changes**.
Only version strings move to **2.9.0 / BUILD 29000** (also `convert-core` `Cargo.toml` / `Cargo.lock` and the
`build.rs` default `BUILD_NUMBER`, which only changes the generator version reported in `2pyr-gen.json`).
**Legal**: `CONTRIBUTING` (zh/en) moves to 2.9.0 / BUILD 29000 / desktop 2.207.0 and adds the decorative-label /
copy convention; `SECURITY` (zh/en) lists supported lines **2.9.x / 2.8.x / 2.7.x / 2.6.x / 2.5.x and earlier**;
the EULA / PRIVACY keep the 2.8.0 wording and counts (six conversion switches, five recorded switches), and
DISCLAIMER / THIRD-PARTY-NOTICES are untouched. **Effective dates and `LEGAL_REVISION` stay `2026-12-20`** — no new
collection, permission, network or obligation — so **2.8.x installs in place without re-showing OOBE**;
2.3.x–2.8.x can install over each other directly, and a **2.8.0 net build can discover 2.9.0**.

**Release status**: the `Stable-2.9.0` tag triggers CI to build the two APKs plus their `.sha256` files and publish
the GitHub Release. Checks: `set_version.py --check --version Stable-2.9.0` (6/6), `sync-legal-assets.py --check`
(12/12), `git diff --check` — all green. The 2.9.0 cleanup changes passed the pure/net debug Kotlin compile in PR #2;
the Rust engine is unchanged, engine test counts are inherited from the 2.8.0 record (279 passed / 6 ignored; 5 smoke
passed), not re-run for 2.9.0. Release APKs are built by CI; no local release APK, device or updater testing was
performed.

**Install** — once released, sideload from GitHub Releases (Android 12+, arm64-v8a); verify the published
`.apk.sha256`; APKs use the project's public debug keystore, not a distribution key.

---

完整变更记录见 [CHANGELOG.md](../CHANGELOG.md) · 2.7.0 排版与视觉记录见 [docs/ui-2.7.md](./ui-2.7.md) · 法律文本见 [legal/EULA.md](../legal/EULA.md) 与 [legal/PRIVACY.md](../legal/PRIVACY.md)
