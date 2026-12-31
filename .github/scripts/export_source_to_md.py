#!/usr/bin/env python3
"""Bundle the Android project's text source files into one Markdown document."""

from datetime import datetime, timezone
from pathlib import Path
import os

PROJECT = Path("source/yuedu_reader")
OUTPUT = Path("yuedu-source-code.md")

EXCLUDED_DIRS = {
    ".git", ".gradle", ".idea", ".kotlin", "build", "captures",
    ".externalNativeBuild", "outputs", "intermediates", "generated",
    "tmp", "node_modules",
}
EXCLUDED_NAMES = {"local.properties", "keystore.properties"}
EXCLUDED_SUFFIXES = {
    ".apk", ".aab", ".jar", ".class", ".dex", ".so", ".aar",
    ".png", ".jpg", ".jpeg", ".webp", ".gif", ".ico", ".pdf",
    ".zip", ".epub", ".ttf", ".otf", ".woff", ".woff2",
    ".jks", ".keystore", ".pem", ".p12", ".pfx",
}
EXCLUDED_PARTS = {"google-services.json"}


def included(path: Path) -> bool:
    rel = path.relative_to(PROJECT)
    if any(part in EXCLUDED_DIRS for part in rel.parts):
        return False
    if path.name in EXCLUDED_NAMES or path.name in EXCLUDED_PARTS:
        return False
    if path.suffix.lower() in EXCLUDED_SUFFIXES:
        return False
    if path.name.endswith((".jks", ".keystore")):
        return False
    return True


def read_text(path: Path):
    try:
        data = path.read_bytes()
        if b"\x00" in data:
            return None
        return data.decode("utf-8-sig")
    except (OSError, UnicodeDecodeError):
        return None


def fence_for(text: str) -> str:
    longest = 0
    run = 0
    for char in text:
        if char == "`":
            run += 1
            longest = max(longest, run)
        else:
            run = 0
    return "`" * max(3, longest + 1)


def main():
    if not PROJECT.is_dir():
        raise SystemExit(f"Project directory not found: {PROJECT}")

    files = []
    for path in sorted(PROJECT.rglob("*")):
        if not path.is_file() or not included(path):
            continue
        content = read_text(path)
        if content is not None:
            files.append((path.relative_to(PROJECT).as_posix(), content))

    if not files:
        raise SystemExit("No text source files found; refusing to write an empty bundle.")

    commit = os.environ.get("GITHUB_SHA", "local")
    generated = datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M:%S UTC")

    lines = [
        "# Yuedu Reader — 完整工程源代码",
        "",
        f"- 工程目录：`{PROJECT.as_posix()}`",
        f"- Git commit：`{commit}`",
        f"- 生成时间：{generated}",
        f"- 文件数量：{len(files)}",
        "",
        "> 本文由 GitHub Actions 根据 source/yuedu_reader 当前提交的源码生成。",
        "> 已排除构建产物、缓存、二进制资源及本地密钥配置。",
        "",
        "## 文件目录",
        "",
    ]
    for rel, _ in files:
        anchor = rel.lower().replace("/", "").replace(".", "").replace("_", "").replace("-", "")
        lines.append(f"- [`{rel}`](#{anchor})")

    lines.extend(["", "---", ""])
    for index, (rel, content) in enumerate(files, 1):
        anchor = rel.lower().replace("/", "").replace(".", "").replace("_", "").replace("-", "")
        language = Path(rel).suffix.lower().lstrip(".")
        language_aliases = {"kts": "kotlin", "kt": "kotlin", "gradle": "groovy", "pro": "text"}
        language = language_aliases.get(language, language)
        fence = fence_for(content)
        lines.extend([
            f'<a id="{anchor}"></a>',
            f"## {index}. `{rel}`",
            "",
            f"{fence}{language}",
            content.rstrip("\n"),
            fence,
            "",
        ])

    OUTPUT.write_text("\n".join(lines), encoding="utf-8")
    print(f"Generated {OUTPUT} with {len(files)} files ({OUTPUT.stat().st_size} bytes).")


if __name__ == "__main__":
    main()
