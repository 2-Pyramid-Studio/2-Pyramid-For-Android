# 2-Pyramid for Android 文档索引

仓库内的项目文档统一放在 `docs/` 下（扁平目录，对齐桌面主仓库 2.206.0 的约定）。根目录的
[`README.md`](../README.md)、[`CHANGELOG.md`](../CHANGELOG.md)、[`legal/`](../legal/)、
[`.github/`](../.github/) 与 [`brand/`](../brand/) 保持原位；发版说明统一命名为 `news-<版本>.md`。

## 同步记录（桌面 → Android）

- [desktop-sync-2.203-plan.md](./desktop-sync-2.203-plan.md) — 桌面 2.203.0 分层同步方案
- [desktop-sync-2.203-report.md](./desktop-sync-2.203-report.md) — 桌面 2.203.0 差异分析与方案（执行前）
- [desktop-sync-2.203.md](./desktop-sync-2.203.md) — Android 2.1.0（桌面 2.203.0）同步记录：基准、清单、验证证据、已知差异
- [desktop-sync-2.204.md](./desktop-sync-2.204.md) — Android 2.2.0（桌面 2.204.0）同步记录
- [desktop-sync-2.206.md](./desktop-sync-2.206.md) — Android 2.4.0（桌面 2.206.0）同步记录

> 执行前的差异分析报告在本地 `_sync/`（不入库），例如 `_sync/desktop-sync-2.206-report.md`。

## 发版说明（GitHub Release 正文）

发布工作流读取 `docs/news-<版本>.md` 作为 Release 正文：

- [news-2.4.0.md](./news-2.4.0.md) — Android 2.4.0（桌面 2.206.0：Java 26.4–26.4.1、内容生成、作者贴图保护、CIT 增强）
- [news-2.3.0.md](./news-2.3.0.md) — Android 2.3.0（pure / net 双构建 + 可选更新、包名与仓库迁移）
- [news-2.2.0.md](./news-2.2.0.md) — Android 2.2.0（桌面 2.204.0：老包升级质量、纹理自愈）
- [news-2.1.0.md](./news-2.1.0.md) — Android 2.1.0（桌面 2.203.0 内核 + Precision Geometry）

> 2.4.0 起发版说明从旧的 `compose/releases/` 子目录移到 `docs/`（对齐桌面主仓库）；2.1.0–2.3.0 的说明已迁移到本目录，旧目录已删除。

## 品牌

- [brand.md](./brand.md) — Precision Geometry 资产说明：唯一矢量源（`brand/`）、尺寸分档、Android 生成物与生成器

## 构建 / 验证 / 贡献

- [README.md](../README.md) — 项目总览、pure / net 两种构建、本地构建、发布流程、已知限制
- [legal/CONTRIBUTING.md](../legal/CONTRIBUTING.md)（English: [legal/en/CONTRIBUTING.md](../legal/en/CONTRIBUTING.md)）— 贡献指南（含构建与验证命令）
- [.github/CONTRIBUTING.md](../.github/CONTRIBUTING.md) — GitHub 入口速查清单
- [CHANGELOG.md](../CHANGELOG.md) — 逐版变更记录
- `tools/set_version.py --check` — 版本 / BUILD / 徽章 / 发版说明 / tag 一致性校验

## 桌面设计文档（参照）

Android 界面按 Precision Geometry 实现（v2.1.0 起）；权威规范在桌面主仓库（只读参考）：

- [design-style.md](https://github.com/2-Pyramid-Studio/2-Pyramid/blob/master/docs/design-style.md) — 视觉风格：品牌、颜色、排版、外壳与组件语言
- [motion-design.md](https://github.com/2-Pyramid-Studio/2-Pyramid/blob/master/docs/motion-design.md) — 动效设计：令牌与减少动效
- [dialog-spec.md](https://github.com/2-Pyramid-Studio/2-Pyramid/blob/master/docs/dialog-spec.md) — 对话框 / 侧栏组件规格
- 桌面 [docs/README.md](https://github.com/2-Pyramid-Studio/2-Pyramid/blob/master/docs/README.md) — 桌面文档索引

> 桌面 2.206.0 起设计文档从旧的 `compose/spec` 子目录扁平化到桌面 `docs/`；Android 本轮没有移植
> `design-style.md` 等正文（UI 已按既有规范实现，无视觉改动）。
