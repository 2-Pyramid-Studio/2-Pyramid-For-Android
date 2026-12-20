# 2-Pyramid for Android 最终用户须知（End User Agreement）

**生效日期：** 2026-12-20
**适用对象：** 获取并使用 2-Pyramid for Android APK 的个人或组织。

---

## 0. 与开源许可证的关系（请先读这一条）

本项目的**源代码与官方构建产物（APK）**均以 **MIT 许可证**提供，见仓库 [`LICENSE`](../LICENSE)。

- 你依据 MIT 已享有使用、复制、修改、合并、发布、再分发、再许可及销售副本的权利。**本协议不撤销、
  不缩减这些权利**，也不向你施加 MIT 之外的额外限制。这包括适用法律允许范围内的逆向工程与研究；
  本项目不含闭源「专有部分」，故不另设此类限制。
- MIT 与本协议表述不一致时，**以 MIT 为准**。
- 本协议的作用仅限于：
  1. 提醒你遵守 **Minecraft EULA** 等第三方规则；
  2. 请你阅读并确认本须知、[`DISCLAIMER.md`](./DISCLAIMER.md) 与 [`PRIVACY.md`](./PRIVACY.md)（首次启动的
     5 步引导会请你显式确认，见第 1 节）；
  3. 说明 **商标**、**分发渠道** 与「非官方」身份的正确表述方式。

建议你在使用前阅读上述文件。**本协议不构成 MIT 之外的许可条件**——你依 MIT 行使权利不以接受本协议
为前提。（若你是从源码自行构建，本协议同样不适用。）首次启动引导中的勾选确认（第 1 节）与固定输出
目录（第 2 节）同样不构成 MIT 之外的许可条件。

---

## 1. 首次启动引导（OOBE）与法律确认

首次安装、升级到 2.5.0 及之后版本、或法律文本有实质修订后，应用会在进入主界面前显示 5 步引导：
欢迎 → 使用须知与法律确认 → 选择固定输出目录 → 偏好设置 → 完成。

- 第 2 步展示本须知、[`PRIVACY.md`](./PRIVACY.md) 与 [`DISCLAIMER.md`](./DISCLAIMER.md) 的要点，并可打开
  这三份的全文；应用内法律阅读器可读全部 6 份法律文件（中文 / English 可切换）；
- 你须**显式勾选**「我已阅读并同意」才能继续。该勾选只是确认你已阅读并同意上述文件，**不构成 MIT
  之外的许可条件**（见第 0 节）；不同意时你可以退出或卸载应用，但你依 MIT 已取得的权利不受影响；
- 接受记录（是否完成引导、接受的法律版本、接受时间）**只保存在本机应用私有存储**，不上传、不联网；
- 本须知 / 隐私说明 / 免责声明有实质修订时，应用会要求你重新确认；纯文字校订不强制重新确认；
- 可在「设置 → 引导与法律（GUIDE & LEGAL）→ 重新查看使用引导」回放引导；回放不会重置设置、历史，也
  不会更改首次接受的记录。

## 2. 固定输出目录

从 2.5.0 起，应用**只**把转换产物写入你在引导或「设置 → 转换（CONVERT）→ 固定输出目录」中选定的
**一个固定目录**（通过 Android 系统文件选择器 SAF 选择的目录，并持久化授权）：

- 应用**不会**写回源包所在目录，也**不会**修改或删除你的源包；
- 不再提供「跟随源文件」输出模式。未设置固定目录、或目录授权失效 / 目录被删除或改名时，应用会**阻止**
  开始转换并提示重新选择，不会静默写入其它位置；
- 你可以在设置中更换固定目录；更换只影响之后的转换，已有产物不变；
- 固定目录内的同名文件由系统文件接口追加 `(1)` / `(2)` 等后缀，不覆盖已有文件；
- 写入失败（空间不足、授权被撤销、目录不可用等）会明确失败并保留原因，不会给出误导性的「成功」结果。

---

## 3. 你使用软件时的自身责任

1. **Minecraft 条款。** 转换、使用或分发资源包时，你须自行确保符合 Mojang Studios / Microsoft 的
   EULA 与使用条款，以及资源包原作者的授权。本软件不帮你判断合法性。
2. **合法用途。** 不得将本软件用于侵犯他人权利或任何违法活动。
3. **备份与验证。** 转换属启发式处理，可能失败或损坏文件。请先备份原件并在测试环境验证；
   Bedrock 转换为实验性，OptiFine CIT 转换默认关闭（见 [`DISCLAIMER.md`](./DISCLAIMER.md)）。

## 4. 转换产物中的元数据文件（2pyr-gen）

转换成功的 **Java 版**资源包产物会在**包根目录**写入一个 `2pyr-gen.json`，记录本次转换的参数。该行为：

- **默认开启**，可在转换页的转换选项里关闭（设置随配置保存）。关闭后产物中不会生成该文件。
- **记录内容**：生成器名称与版本号、构建号（BUILD）、生成时间（UTC，RFC 3339 秒级）、源与目标的
  `pack_format`、目标版本标签（能可靠取得时），以及本次转换的七个开关（图层修复、着色器适配、彻底删除 shaders、内容生成、物品定义升级、OptiFine CIT 转换、彻底删除 CIT）。此外还有一行**中性说明**，
  告知拿到包的人该文件由 2-Pyramid 生成、Minecraft 不读取、可在转换页关闭。
- **不包含任何个人信息**：不含文件路径、用户名、设备名、硬件 ID、UUID、IP 地址或网络信息；
  它只描述转换参数。
- **用途**：让转换产物可追溯（判断一份包由哪一版工具、以什么参数生成），并在排障时提供上下文。
- **Minecraft 客户端不读取该文件**，它不参与资源包加载：文件位于包根目录，客户端忽略未知根文件。
- 该文件**随产物包一起分发**，接收方同样能看到上述转换参数（其中不含你的个人信息）。敏感场景请在
  转换选项里关闭该开关，或转换后手动删除该文件。

## 5. 分发渠道、签名与更新

- 本应用以 **GitHub Releases 侧载 APK** 的形式分发，每版提供两个构建：**pure（纯净版，完全离线、
  无网络权限）** 与 **net（网络版，含可选更新组件）**。两者功能一致、签名相同，可互相覆盖安装。
- **net 构建**提供可选、**仅手动**的更新检查（设置 → 关于）：更新包经 HTTPS 下载、与 Release
  `.sha256` 本地重算比对、再由系统安装器确认安装；**不自动安装、不后台检查**。
  **pure 构建**完全离线，升级 = 手动下载新 APK 覆盖安装。
- **包名**：2.3.0 起 `applicationId` 为 `com.two.pyramid.converter`；与 2.2.0 及更早的
  `com.twopyramid.twofa` 是**两个不同应用**，不能互相覆盖升级（可共存）。
- 官方 APK 沿用项目一贯的 **debug keystore** 签名（便于覆盖安装与自建包互操作）。该密钥是 Android
  开发工具公开的标准调试密钥，**任何人都能生成同样签名的包**，因此签名**不能证明**来源或完整性；
  请只从本仓库 Releases 下载，并用官方发布的同名 `.sha256` 校验。
- 自行构建的 APK 与本协议关系不变，但仍以 MIT 为准。
- 从非官方渠道获取的 APK，其来源、完整性与安全性由你自行负责。

## 6. 商标与「非官方」表述

- 你可以按 MIT 再分发本软件；再分发时请保留 `LICENSE` 与版权声明（MIT 唯一硬性条件）。
- 「2-Pyramid」名称与标识用于指称本项目。请勿暗示你分发的版本得到 2-Pyramid Studio 官方背书，
  除非确属官方发布。
- MIT 许可证**不授予**「2-Pyramid」名称、标识的任何商标许可；再分发时仅可作合理指称。
- 本软件与 **Mojang Studios / Microsoft 无隶属、无赞助、未获认可**。请勿使用其商标暗示官方合作；
  指称 Minecraft 时仅作说明性使用。
- 应用内随包分发的 `UImage` 参照素材相关内容归 Mojang Studios / Microsoft，本项目不主张其著作权，
  仅作转换参照（详见 [`THIRD-PARTY-NOTICES.md`](./THIRD-PARTY-NOTICES.md)）。

## 7. 免责（摘要）

本软件按「现状」提供，不附带担保；作者不承担因使用产生的损失。完整文本见
[`DISCLAIMER.md`](./DISCLAIMER.md)。该摘要不替代 MIT 中的 AS IS 条款，亦不额外加重你的义务。

## 8. 隐私

**完全本地处理、无账号、无遥测**：资源包不会离开你的设备。应用只读取你通过系统文件选择器（SAF）选定的
输入包，只写入你在引导或设置中选定的**固定输出目录**（见第 2 节）；不会写回源包所在目录。
**pure 构建无网络权限、从不联网**；**net 构建**只在你手动检查更新时
访问 GitHub，且不上传任何用户数据（详见 [`PRIVACY.md`](./PRIVACY.md)）。转换产物默认包含一份转换参数
记录（`2pyr-gen.json`，不含个人信息，见第 4 节，可在转换选项关闭）。

## 9. 第三方组件

依赖库按各自许可证提供，见 [`THIRD-PARTY-NOTICES.md`](./THIRD-PARTY-NOTICES.md)。

## 10. 变更与联系

本协议更新会在仓库说明。**实质修订**（例如本须知、隐私说明或免责声明）后，首次启动引导会要求你重新
确认（见第 1 节）。更新**不影响**你依 MIT 已取得的权利，也不新增任何 MIT 之外的义务。
疑问请开 [Issues](https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/issues)。

---

**English (summary):** The Software is MIT-licensed; this agreement does **not** add restrictions beyond MIT.
It reminds you to comply with the Minecraft EULA, read the disclaimer and privacy notice, and use trademarks
without implying official Mojang/Microsoft affiliation. On first launch (and after substantive legal revisions) a
5-step onboarding asks you to explicitly confirm this notice, the privacy policy and the disclaimer; the
confirmation is **stored only on the device**, adds no conditions beyond MIT, and declining means the app cannot
be used further (your MIT rights are unaffected). Since 2.5.0 all conversion output goes **only** to the fixed
SAF directory you choose; the app never writes to, modifies or deletes the source pack directory. Each release is a
sideloaded APK in two builds:
**pure** (fully offline, no network permission) and **net** (optional, manual-only updater — HTTPS download
verified against the Release `.sha256`, then confirmed in the system installer; no automatic installs or
background checks). Official builds are signed with the project's debug keystore, which does not prove
authenticity — verify the published `.sha256`. Successful Java-target conversions write a small parameter
record (`2pyr-gen.json`) into the output pack by default — it contains no personal information, is ignored by
the Minecraft client, and can be disabled in the conversion options. If anything here conflicts with MIT,
**MIT controls**.
