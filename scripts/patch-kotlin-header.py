#!/usr/bin/env python3
"""Make the generated Kotlin header quiet in Swift.

Kotlin/Native exports Compose's PathIterator with the Swift name
`Ui_graphicsPathSegment.Type_`. Swift cannot map the nested `Type_` member back
to the generated Objective-C class, so every build prints a Clang import
warning. The type is not used from Swift; give the generated class a valid,
unique Swift name in the header after linking.
"""
from __future__ import annotations

import sys
from pathlib import Path


def main() -> int:
    if len(sys.argv) != 2:
        print("usage: patch-kotlin-header.py HEADER", file=sys.stderr)
        return 2
    header = Path(sys.argv[1])
    if not header.is_file():
        print(f"header not found: {header}", file=sys.stderr)
        return 1
    text = header.read_text(encoding="utf-8")
    fixed = text.replace(
        'swift_name("Ui_graphicsPathSegment.Type_")',
        'swift_name("Ui_graphicsPathSegmentType")',
    )
    if fixed != text:
        header.write_text(fixed, encoding="utf-8")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
