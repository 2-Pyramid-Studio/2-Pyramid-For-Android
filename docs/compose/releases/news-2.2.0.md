# 2.2.0

> 本次主题：**老包升级质量**。1.9–1.12 的旧包升级到 1.13+ 时，未修改的旧原版模型 / 方块状态会让位
> 给目标版本自己的资源；转换期新增纹理自检（JPEG 伪装 PNG、旧包假透明背景），「图层修复」开关从空
> 开关变回真实实现；ZIP 改用最高压缩级别。转换内核同步到桌面 **2.204.0**，文档里指向桌面仓库的链接
> 换到新组织 `2-Pyramid-Studio`。本版是普通 `Stable-` 更新；纹理自检与旧模型停用默认开启，
> **默认产物相对 2.1.0 会变化，属预期**。

**构建号：** `BUILD 22000` ｜ **tag：** `Stable-2.2.0` ｜ **最低系统：** Android 12（API 31）

---

## 一、旧原版模型自动让位（老包升级质量）

1.9–1.12（`pack_format` 2/3）的旧包常把整套原版 `models/`、`blockstates/` 打进包里；升级到 1.13+ 后
旧 JSON 会覆盖目标版本已重定义的模型与方块状态（紫黑方块、几何错乱、手持异常）。

本版新增 `drop_unmodified_legacy_models`：对每个 `models/` / `blockstates/` 的 JSON 计算**规范化
JSON 的 SHA-256**，与官方客户端 jar 生成的旧版指纹比对。命中且目标官方有同一路径 → 停用（目标版本
加载自己的资源）；目标没有该路径 → 保留并记录；作者改过、解析失败、非 JSON 一律不碰。只覆盖来源
`pack_format` 2/3 → 目标 ≥4，且依赖源包**自称**格式（填错时 no-op）；数据覆盖 23 个 Java 目标档位，
新增目标格式需重新生成（生成器在桌面主仓库）。

## 二、转换期纹理自检

- **JPEG 伪装成 PNG**：内容是 JPEG（magic `FF D8 FF`）却命名为 `.png` 的贴图，解码后重编码为真
  PNG；正常 PNG 逐字节不动。
- **旧包假透明背景**：1.6–1.8 旧工具用 alpha=1–2 的矩形当“透明背景”，转到 1.9+ 后会让物品侧面被
  挤出。现在清理大面积、触边、含 alpha 1/2 的连通区域，阈值保守、不误删手绘边缘。

转换页的「图层修复」开关也从“空开关”变成真实实现：恢复历史 9 条像素规则，默认关，开启时才改写
PNG 像素；关闭时产物逐字节不变（开启后 `2pyr-gen.json` 的 `options.fix_alpha_layers` 记 `true`）。
假透明清理依据包**自称**的 `pack_format` 触发，格式号填错的包建议先改对版本号再转换。

## 三、ZIP 最高压缩级别

Java 目标产物写 zip 时改用最高 DEFLATE 级别（9）：同内容实测压缩体积降约 3.8%，条目内容逐条一致；
压缩字节因此与旧版不同。

Android 保持 **zip-only** 输出：SAF 交付单个 zip 是既定产品路径；桌面 2.204.0 的**文件夹输出**不移植
（目录物化/清空语义与桌面「不覆盖已有目录」契约不一致），CLI `--versions` 也不适用（无命令行）。

## 四、仓库迁移与参考数据

桌面主仓库迁移为 **<https://github.com/2-Pyramid-Studio/2-Pyramid>**，本版已更新 README / legal 的桌面
仓库链接；**Android 仓库自身仍在** `realLivedInCorner/2-Pyramid-For-Android`（组织迁移需管理员权限，
本次未执行）。

旧模型识别用的参考数据只提交**包根相对路径**与**规范化 JSON 的 SHA-256**，不含任何官方资源，生成器在
桌面主仓库（详见 `legal/THIRD-PARTY-NOTICES.md`）。

## 五、安装 / 升级

本版通过 **GitHub Releases 侧载**分发，**没有应用内自动更新**。下载 `2-Pyramid-Android-2.2.0.apk`
与同名 `.apk.sha256` 后校验完整性：

```bash
sha256sum -c 2-Pyramid-Android-2.2.0.apk.sha256
```

APK 的 SHA-256 由 CI 构建后计算，见 Release 正文与同名 `.apk.sha256`（news 不写死哈希）。<!-- SHA256: CI-computed; see release body and .apk.sha256 asset -->

允许「安装未知应用」后安装（Android 12+ / arm64-v8a）；覆盖安装 2.1.0 保留设置与历史（同一把签名
密钥）。**2.0.0 及更早**用各自机器的 `~/.android/debug.keystore` 签名，可能需要先卸载一次；之后签名
稳定、可直接覆盖安装。

> **签名说明**：官方打包使用仓库内公开的 **debug keystore**（`tools/ci/debug.keystore`，alias/password
> 为 Android 标准 debug 值），便于覆盖安装与自建包互操作；它不是发行级密钥，**任何人都能重签**。
> 请只从本仓库 Releases 下载并用 `.sha256` 校验。

## 六、已知边界

- **未在真机验证**：构建与差分在 PC 完成；UImage 首次解压、TMPDIR、进度回调、SAF I/O、大包内存与
  耗时仍需真机确认；
- **Android 只有 zip 输出**：文件夹输出与 CLI `--versions` 为桌面专属；纹理自检会改变默认产物；旧模型
  停用依赖源包自称的 `pack_format`、只覆盖 2/3 → ≥4；
- **Bedrock 双向转换是实验性**（仅测试）；**OptiFine CIT 转换默认关闭**（用户报告过黑紫、未实机复现，
  开启前请先在游戏内验证）；**仅 arm64-v8a**；发行版默认只写 Warn/Error 日志（设置 → 开发者模式）。

---

## English summary

**2.2.0** syncs the Android app to desktop **2.204.0** and focuses on **legacy pack upgrade quality**: for
source `pack_format` 2/3 → target ≥4, unmodified vanilla models/blockstates (identified by canonical-JSON
SHA-256) step aside so the target version loads its own assets; conversion-time texture self-healing fixes
JPEG files disguised as `.png` and fake alpha 1–2 backgrounds; the previously dead "layer fix" toggle is now
real (off by default, byte-identical output when off); ZIP output uses DEFLATE level 9; links to the desktop
repository move to `2-Pyramid-Studio/2-Pyramid` (the Android repository itself has not moved). Android stays
**ZIP-only** with **no CLI**, and reference data ships only pack-relative paths plus canonical-JSON SHA-256.

**Install** — sideload `2-Pyramid-Android-2.2.0.apk` from GitHub Releases (Android 12+, arm64-v8a) and verify
against the published `.apk.sha256`; there is no in-app auto-update. APKs are signed with the project's public
debug keystore, not a distribution key.

---

完整变更记录见 [CHANGELOG.md](../../../CHANGELOG.md)
