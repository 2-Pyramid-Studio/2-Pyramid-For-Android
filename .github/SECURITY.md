# 安全策略 / Security Policy

> 本文件是 **GitHub 发现入口**。完整正文在 [legal/SECURITY.md](../legal/SECURITY.md)
> （English: [legal/en/SECURITY.md](../legal/en/SECURITY.md)）—— 请以那里为准，本文件不重复内容。

## 报告漏洞 / Reporting a vulnerability

**请勿用公开 Issue 报告安全问题。** 使用 GitHub 的私密报告通道：

**Do not open a public issue for a security problem.** Use GitHub's private reporting:

<https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/security/advisories/new>

若该入口不可用，可开一个带 `[SECURITY]` 前缀的 Issue，**只描述影响面**，维护者会引导转入私下渠道。
其它联系与支持走 [Issues](https://github.com/2-Pyramid-Studio/2-Pyramid-For-Android/issues)。

报告请附：受影响版本与 BUILD（设置 → 关于）、Android 版本与设备型号、复现步骤、预期与实际行为、
样本包的最小公开样例（可私传）。

---

## 快速摘要 / At a glance

2-Pyramid for Android 是**本地优先**工具：资源包转换全程在设备上完成，无账号、无遥测、无应用内自动更新。
从 2.3.0 起提供两种构建：**pure** 不声明 `INTERNET`、完全离线；**net** 可选、仅手动更新（HTTPS +
Release `.sha256` 本地重算 + 系统安装器确认）。从 2.5.0 起：首次启动有 5 步引导（含法律确认，接受记录
**仅存本机**）；输出**只**写入用户在引导/设置中选定的**固定输出目录**（SAF 持久授权，不写回源包目录）；
6 份法律全文随 APK 打包、App 内离线可读。

发布产物完整性靠同名 `.sha256`：每版 Release 资产为两个 APK（`-pure` / `-net`）+ 各自
`2-Pyramid-Android-<版本>-{pure,net}.apk.sha256`，下载后请校验。官方 APK 沿用项目一贯的 **debug
keystore** 签名（便于覆盖安装与自建包互操作），**不是发行级签名密钥** —— 只从本仓库 Releases 下载并
核对哈希；需要更强保证请从源码自行构建（见 [README](../README.md)）。

支持版本线（当前 **2.9.x**；2.8.x、2.7.x、2.6.x、2.5.x 安全修复；2.4.x 及更早建议升级）与完整边界说明见
[legal/SECURITY.md](../legal/SECURITY.md)（English: [legal/en/SECURITY.md](../legal/en/SECURITY.md)）。
2.6.0 为纯动效/UI 版本：仅新增本机「界面动画」设置，无新增权限、联网或数据采集；2.7.0 为纯 UI 排版/视觉
版本：无新增权限、联网或数据采集，法律正文未变；2.8.0 为引擎同步版本（桌面 2.207.0）：移除转换期着色器
适配 / 删除（Java 转换原样保留 `shaders/` / `post_effect/`，不再改写或删除），转换开关 8→6、`2pyr-gen`
记录 7→5；2.9.0 为全应用装饰标签清理版本：仅移除 / 中文化首页、OOBE、法律阅读器与设置中的英文装饰标签，
不改布局、动效、交互与功能；法律文本仅更新 `CONTRIBUTING` 版本线与 `SECURITY` 支持版本（EULA / PRIVACY
维持 2.8.0 的 5/6 口径与正文），**无新增权限、联网或数据采集**；生效日期与 `LEGAL_REVISION` 保持
`2026-12-20`（2.8.x 升级不重弹 OOBE）。
