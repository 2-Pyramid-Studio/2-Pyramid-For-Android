# 2.4.0

> 本次主题：**Java 26.4–26.4.1 + 可选内容生成 + 生成器保护作者贴图 + CIT 增强**。内核同步到桌面
> **2.206.0**：新增合并目标 **`26.4-26.4.1`**（`pack_format` 104，共 **28 个目标**）；转换页新增第 **8**
> 个开关「**内容生成（可选）**」；近似生成器不再覆盖作者已有目标贴图；物品定义 / CIT 迁移不再只依赖
> 版本边；CIT 支持伤害条件与弩多状态；风弹贴图不再生成。文档扁平化到 `docs/`。本版是普通 `Stable-`
> 更新（非强制），**无破坏性变更**：包名、仓库、签名与更新器行为与 2.3.0 相同，**2.3.x 可直接覆盖升级**。

**构建号：** `BUILD 24000` ｜ **tag：** `Stable-2.4.0` ｜ **最低系统：** Android 12（API 31）

---

## 一、Java 26.4–26.4.1（`pack_format` 104）与 28 个目标

- 官方 26.4 / 26.4.1 自报资源格式均为 104.0，合并为目标 **`26.4-26.4.1`**；26.3 从「最新」改为「稳定」。
  Android 共 **28 个目标**：27 个 Java 区间（1.6 → 26.4-26.4.1 / 104）+ Bedrock（实验性）。
- `pack.mcmeta` 写 `min_format: [104,0]` / `max_format: [104,0]`；新增 `97 ↔ 104`；Bedrock 中间态 97 → **104**；
  26.4 着色器表更新（`blit_depth`→`blit_depth_bounds`、`screenquad`→`screentriangle` 等）。
- 参考数据：28 个官方 jar / 24 个目标档位，`target_missing[104]` = 799 models / 96 blockstates。
- 26.4 **不触发**已知问题警示（MC-311807 仍只针对 26.3）。

## 二、内容生成（可选）：第 8 个开关

转换页新增「**内容生成（可选）**」（`generate_content`，**默认开启**）：

- 开启：按包里已有贴图**近似生成**目标版本新增内容（Architect `generate_*` 任务）；
  关闭：只跳过近似贴图生成，结构转换照常，缺的新内容由目标版本原版资源补齐；
- 物品定义升级与 OptiFine CIT 各有独立开关、不受本项影响；「图层修复」仍默认关；
- 开关随设置持久化；`2pyr-gen.json` 的 `options` 增加第 7 项 `generate_content`（共**七个**开关）。

## 三、生成器不再覆盖作者已有贴图 / 迁移不再只依赖版本边

- **逐目标文件检查**：目标已存在 → 跳过并计入 `skipped`（图片与 `.mcmeta` 一起保护），缺失目标继续
  生成；覆盖熔炉、船、锻造台、鱼桶、弩、箭、雪桶、铜/下界合金、木板、药水、潜影盒等，
  船生成器额外保护已有船变体与 `spruce_boat.png`；
- **静态补入计划**：`generate_item_definitions` 与 `generate_cit_item_definitions` 由源/目标版本 + 用户
  开关决定，不再只看 `42→46` / `46→55` 版本边；源包已越过边但仍有旧 `overrides` / CIT 时也会处理，
  没有输入则快速跳过；关闭开关或「彻底删除 CIT」保持原行为。

## 四、CIT 增强（默认仍关）与风弹贴图

- **伤害条件**：`damage=0` / `damage=0-10` 转成 1.21.5+ 的
  `condition(component, predicate=minecraft:damage)`；百分比、`damageMask`、断档列表仍跳过并记录；
- **弩多状态贴图**：按原版弩链重建（1.21.4 与 1.21.7+ 结构不同）；55 / 63 两档继续跳过；
- 以上仅在开启「OptiFine CIT 转换」时生效；**CIT 默认仍关闭**（用户报告过黑紫、未实机复现）；
- **风弹贴图不再生成**：`item/wind_charge.png` 与 `entity/projectiles/wind_charge.png` 不再自动生成，
  反向任务也不再删除；`wind_charged` 状态图标仍生成。

## 五、安装 / 校验 / 升级

```bash
sha256sum -c 2-Pyramid-Android-2.4.0-pure.apk.sha256   # 或 -net 版
```

```powershell
Get-FileHash .\2-Pyramid-Android-2.4.0-net.apk -Algorithm SHA256
```

两个 APK 的 SHA-256 由 CI 构建后分别计算，随 Release 附带同名 `.apk.sha256` 并写在 Release 正文
（news 不写死哈希）。<!-- SHA256: CI-computed; see release body and .apk.sha256 assets -->

**升级**：2.4.0 与 **2.3.x 同包名、同签名**，可直接覆盖安装（设置与历史保留）；pure ↔ net 也可互相覆盖。
**2.2.0 及更早**包名不同（`com.twopyramid.twofa`），不能覆盖升级、可共存。net 更新器逻辑本版**不变**：
发布 `-net.apk` + `.sha256` 后，2.3.0 的 net 更新器即可发现 2.4.0（资产命名一致）；只推送 Stable / Safe 渠道。

> **签名说明**：官方打包使用仓库内公开的 **debug keystore**（`tools/ci/debug.keystore`，alias/password
> 为 Android 标准 debug 值），便于覆盖安装与自建包互操作；它不是发行级密钥，**任何人都能重签**。
> 请只从本仓库 Releases 下载并用 `.sha256` 校验；需要更强保证请从源码自行构建。

## 六、验证与已知限制

- **引擎验证**：Android `cargo test --lib` **285 passed / 6 ignored**（2.3.0 为 261）、`android_smoke`
  **6 passed**（发布前再复核）；host 差分与 APK 数字由发布流程核对；
- 文档扁平化（`docs/news-<版本>.md`、`docs/brand.md`、`docs/README.md`）；包分析器 `min_format` /
  `max_format` 支持仅引擎层（Android 无分析页）；
- **未在真机验证**（UImage 首解压 / TMPDIR / 进度回调 / SAF I/O / 大包内存；更新流程沿用既有未验证
  声明）；26.4 霜冻系新增内容暂无近似贴图任务（缺的由目标版本原版资源补齐）；默认产物相对 2.3.0
  变化（26.4 目标、作者文件保护、内容生成、CIT 增强）属预期，风弹贴图不再生成是有意变更；
- Android 仍只输出 zip、无 folder/CLI；Bedrock 实验性；CIT 与 `fix_alpha_layers` 默认关；仅 arm64-v8a；
  发行版日志默认只写 Warn/Error。

---

## English summary

**2.4.0** syncs the engine to desktop **2.206.0** and adds **Java 26.4–26.4.1** (`pack_format` 104; **28
targets** = 27 Java ranges + experimental Bedrock) plus an eighth toggle **"Content generation (optional)"**
(`generate_content`, on by default, the seventh switch in `2pyr-gen.json`). Architect generators now skip
existing author target textures (with `.mcmeta`, counted as skipped); item-definition / OptiFine CIT migration
no longer depends on version edges; CIT gains `damage=` conditions and crossbow multi-state textures (still off
by default); wind-charge textures are no longer generated. **No breaking change**: package, repository, signing
key and updater behaviour are the same as 2.3.0, so 2.4.0 installs over 2.3.x directly (settings/history kept);
2.2.0 and earlier remain a separate app. Assets unchanged: `2-Pyramid-Android-2.4.0-pure.apk` / `-net.apk` with
same-named `.apk.sha256`; the unchanged net updater finds 2.4.0 via the same naming (Stable/Safe only).

**Install** — sideload the build you prefer from GitHub Releases (Android 12+, arm64-v8a), verify the published
`.apk.sha256`; APKs use the project's public debug keystore, not a distribution key.

---

完整变更记录见 [CHANGELOG.md](../CHANGELOG.md) · 隐私与安全见 [legal/PRIVACY.md](../legal/PRIVACY.md) 与 [legal/SECURITY.md](../legal/SECURITY.md)
