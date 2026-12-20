#!/usr/bin/env python3
"""2-Pyramid for Android 法律资产同步 / 一致性校验（无第三方依赖，Python 3.8+）。

法律文本的唯一源在仓库 `legal/`：

  * `legal/*.md`      中文原文（顶层 6 份：EULA / PRIVACY / DISCLAIMER / THIRD-PARTY-NOTICES / SECURITY / CONTRIBUTING）
  * `legal/en/*.md`   English 版本（同名 6 份）

App 内可读的法律全文由本脚本生成并**提交进仓库**：

  * `2fa-android/app/src/main/assets/legal/zh/<file>.md`
  * `2fa-android/app/src/main/assets/legal/en/<file>.md`

规则：

  * **只处理 `.md`**；目标目录中的非 `.md` 文件不参与比较（也不删除）。
  * 比较时把 CRLF 归一化为 LF（源文件在 Windows 工作区可能是 CRLF；资产一律写 LF）。
  * 幂等：内容已一致时不写盘。
  * 改 `legal/` 后运行 `python tools/sync-legal-assets.py` 重新生成资产并提交；**不要手改资产**。

用法：

  python tools/sync-legal-assets.py
      生成 / 刷新 `assets/legal/{zh,en}/`（写入 LF）。
  python tools/sync-legal-assets.py --check
      只校验不写盘：缺失 / 多余 / 内容不同 → 退出码 1，并列出文件。
  python tools/sync-legal-assets.py --root <仓库根>
      指定仓库根（默认取本脚本所在目录的上一级）。

退出码：0 = 同步成功 / 校验通过；1 = 有缺失 / 多余 / 不同 / 读写失败 / 参数错误。
CI 与本地 PR 检查：`python tools/sync-legal-assets.py --check`。
"""

from __future__ import annotations

import argparse
import os
import sys
from pathlib import Path
from typing import Dict, List, Optional, Tuple

# ── 仓库内相对路径（唯一事实来源的落点）───────────────────────────────────
LEGAL_REL = Path("legal")
LEGAL_EN_REL = Path("legal") / "en"
ASSETS_REL = Path("2fa-android") / "app" / "src" / "main" / "assets" / "legal"
ASSETS_ZH_REL = ASSETS_REL / "zh"
ASSETS_EN_REL = ASSETS_REL / "en"

# 顶层 6 份法律文档（仅用于摘要展示；实际以目录中的 *.md 为准）
EXPECTED_FILES = (
    "CONTRIBUTING.md",
    "DISCLAIMER.md",
    "EULA.md",
    "PRIVACY.md",
    "SECURITY.md",
    "THIRD-PARTY-NOTICES.md",
)


# ── 控制台 / 文件 IO ─────────────────────────────────────────────────────

def _tune_console() -> None:
    """让输出在「被捕获」与「真终端」两种场景下都不乱码（对齐 set_version.py）。"""
    force_utf8 = os.environ.get("PYTHONIOENCODING") is None
    for stream in (sys.stdout, sys.stderr):
        try:
            is_tty = stream.isatty()
        except Exception:
            is_tty = False
        try:
            if force_utf8 and not is_tty:
                stream.reconfigure(encoding="utf-8", errors="replace")  # type: ignore[attr-defined]
            else:
                stream.reconfigure(errors="replace")  # type: ignore[attr-defined]
        except Exception:
            pass


def read_text(path: Path) -> str:
    """UTF-8 读；保留原始换行（随后由 normalize 归一化为 LF）。"""
    with path.open("r", encoding="utf-8", newline="") as f:
        return f.read()


def write_text_lf(path: Path, text: str) -> None:
    """UTF-8 写，换行一律 LF（newline='' 避免平台转换）。"""
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8", newline="") as f:
        f.write(text)


def normalize_lf(text: str) -> str:
    """CRLF / 单独 CR → LF，用于比较与写盘。"""
    return text.replace("\r\n", "\n").replace("\r", "\n")


def md_files(directory: Path) -> List[str]:
    """目录下的 `.md` 文件名（不递归、大小写不敏感扩展名），排序。"""
    if not directory.is_dir():
        return []
    names = [
        p.name
        for p in directory.iterdir()
        if p.is_file() and p.name.lower().endswith(".md")
    ]
    return sorted(names)


# ── 同步 / 校验 ──────────────────────────────────────────────────────────

def plan(root: Path) -> Tuple[List[Tuple[str, str, Path, Path]], List[str]]:
    """返回 (文件计划, 错误列表)。

    每个计划项 = (语言, 文件名, 源路径, 目标路径)。语言为 "zh" / "en"。
    """
    errors: List[str] = []
    items: List[Tuple[str, str, Path, Path]] = []

    zh_src = root / LEGAL_REL
    en_src = root / LEGAL_EN_REL
    for lang, src_dir, dst_dir in (
        ("zh", zh_src, root / ASSETS_ZH_REL),
        ("en", en_src, root / ASSETS_EN_REL),
    ):
        if not src_dir.is_dir():
            errors.append(f"来源目录不存在：{src_dir.relative_to(root).as_posix()}")
            continue
        names = md_files(src_dir)
        if not names:
            errors.append(f"来源目录没有 .md 文件：{src_dir.relative_to(root).as_posix()}")
            continue
        for name in names:
            items.append((lang, name, src_dir / name, dst_dir / name))
    return items, errors


def run(root: Path, check_only: bool) -> int:
    items, errors = plan(root)
    print("== 2-Pyramid for Android 法律资产同步 ==")
    print(f"仓库根：{root}")
    print(f"模式：{'--check（只校验，不写盘）' if check_only else '同步生成（写入 LF）'}")
    print()

    if errors:
        for e in errors:
            print(f"  [FAIL] {e}")
        print()
        print("检查失败：来源目录异常。")
        return 1

    expected = set(EXPECTED_FILES)
    by_lang: Dict[str, List[str]] = {"zh": [], "en": []}
    for lang, name, _src, _dst in items:
        by_lang[lang].append(name)
    for lang in ("zh", "en"):
        missing_expected = sorted(expected - set(by_lang[lang]))
        unexpected = sorted(set(by_lang[lang]) - expected)
        if missing_expected:
            print(f"  [WARN] {lang}：缺少约定的法律文件 {', '.join(missing_expected)}（仍会按目录内容同步）")
        if unexpected:
            print(f"  [WARN] {lang}：出现约定之外的文件 {', '.join(unexpected)}（仍会同步）")
    if by_lang["zh"] != by_lang["en"]:
        print("  [WARN] zh 与 en 的文件集合不一致，请确认是否需要补齐翻译")

    unchanged = 0
    written = 0
    missing_assets: List[str] = []
    different_assets: List[str] = []
    extra_assets: List[str] = []
    failures: List[str] = []

    for lang, name, src, dst in items:
        rel_src = src.relative_to(root).as_posix()
        rel_dst = dst.relative_to(root).as_posix()
        try:
            src_text = normalize_lf(read_text(src))
        except (OSError, UnicodeDecodeError) as exc:
            failures.append(f"{rel_src} 读取失败：{exc}")
            print(f"  [FAIL] {rel_src} 读取失败：{exc}")
            continue
        if not dst.is_file():
            missing_assets.append(rel_dst)
            if check_only:
                print(f"  [MISS] {rel_dst}（应由 {rel_src} 生成）")
            else:
                try:
                    write_text_lf(dst, src_text)
                    written += 1
                    print(f"  [NEW ] {rel_dst}")
                except OSError as exc:
                    failures.append(f"{rel_dst} 写入失败：{exc}")
                    print(f"  [FAIL] {rel_dst} 写入失败：{exc}")
            continue
        try:
            dst_text = normalize_lf(read_text(dst))
        except (OSError, UnicodeDecodeError) as exc:
            failures.append(f"{rel_dst} 读取失败：{exc}")
            print(f"  [FAIL] {rel_dst} 读取失败：{exc}")
            continue
        if src_text == dst_text:
            unchanged += 1
            continue
        different_assets.append(rel_dst)
        if check_only:
            print(f"  [DIFF] {rel_dst}（与 {rel_src} 不同）")
        else:
            try:
                write_text_lf(dst, src_text)
                written += 1
                print(f"  [UPD ] {rel_dst}")
            except OSError as exc:
                failures.append(f"{rel_dst} 写入失败：{exc}")
                print(f"  [FAIL] {rel_dst} 写入失败：{exc}")

    # 目标目录中多余（源里没有）的 .md 资产
    for lang, dst_dir in (("zh", root / ASSETS_ZH_REL), ("en", root / ASSETS_EN_REL)):
        src_names = set(by_lang[lang])
        for name in md_files(dst_dir):
            if name not in src_names:
                extra_assets.append((dst_dir / name).relative_to(root).as_posix())

    print()
    if check_only:
        if extra_assets:
            for rel in extra_assets:
                print(f"  [EXTRA] {rel}（源目录没有对应文件）")
        total = len(items)
        print(
            f"检查结果：{unchanged} 份一致，{len(missing_assets)} 份缺失，"
            f"{len(different_assets)} 份不同，{len(extra_assets)} 份多余。"
        )
        if missing_assets or different_assets or extra_assets or failures:
            print("检查失败：法律资产与 legal/ 不一致 —— 请运行 `python tools/sync-legal-assets.py` 后提交。")
            return 1
        print(f"检查通过：{total} 份资产与 legal/ 一致（zh/en 各 {len(by_lang['zh'])} / {len(by_lang['en'])} 份）。")
        return 0

    print(f"同步结果：写入 {written} 份，未变化 {unchanged} 份。")
    if extra_assets:
        for rel in extra_assets:
            print(f"  [NOTE] {rel} 在源目录没有对应文件（未删除；请确认是否遗留）")
    if failures:
        print(f"同步失败：{len(failures)} 项错误。")
        return 1
    print(f"完成：assets/legal/zh 共 {len(by_lang['zh'])} 份，assets/legal/en 共 {len(by_lang['en'])} 份。")
    return 0


def build_parser() -> argparse.ArgumentParser:
    parser = argparse.ArgumentParser(
        prog="sync-legal-assets.py",
        description="同步 legal/*.md 与 legal/en/*.md 到 App 的 assets/legal/{zh,en}/，或校验零漂移。",
    )
    parser.add_argument(
        "--check",
        action="store_true",
        help="只校验不写盘（缺失/多余/不同 → exit 1）",
    )
    parser.add_argument(
        "--root",
        type=str,
        default=None,
        help="仓库根目录（默认：脚本所在目录的上一级）",
    )
    return parser


def main(argv: Optional[List[str]] = None) -> int:
    _tune_console()
    args = build_parser().parse_args(argv)
    root = Path(args.root).resolve() if args.root else Path(__file__).resolve().parent.parent
    if not root.is_dir():
        print(f"[FAIL] 仓库根目录不存在：{root}")
        return 1
    return run(root, args.check)


if __name__ == "__main__":
    sys.exit(main())
