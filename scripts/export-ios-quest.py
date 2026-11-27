#!/usr/bin/env python3
"""Export the authored spellbook and puzzle parts for the iOS spell quest."""
from __future__ import annotations

import json
import re
import shutil
import sqlite3
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DB = ROOT / "composeApp/src/androidMain/assets/puzzle_parts.db"
CSV = ROOT / "composeApp/src/androidMain/assets/spellbook.csv"
OUT = ROOT / "iosApp/Bihua/Content"


def main() -> int:
    if not DB.is_file() or not CSV.is_file():
        print("missing puzzle_parts.db or spellbook.csv", file=sys.stderr)
        return 1
    con = sqlite3.connect(DB)
    con.row_factory = sqlite3.Row

    def rows(query: str):
        return list(con.execute(query))

    data = {
        "familyNames": {r["id"]: r["name"] for r in rows("select * from family")},
        "familyTags": {},
        "obstacles": [],
        "outcomes": {},
        "settings": [r["place"] for r in rows("select place from setting")],
        "times": [
            {"suffix": r["suffix"], "line": r["line"]}
            for r in rows("select suffix, line from time_of_day")
        ],
        "weathers": [
            {"suffix": r["suffix"], "line": r["line"]}
            for r in rows("select suffix, line from weather")
        ],
        "settingTags": {},
        "obstaclePlaces": {},
        "obstacleSuccess": {
            r["obstacle_id"]: r["text"] for r in rows("select * from obstacle_success")
        },
    }
    for r in rows("select * from family_tag"):
        data["familyTags"].setdefault(r["family"], []).append(r["tag"])
    for r in rows("select * from setting_tag"):
        data["settingTags"].setdefault(r["place"], []).append(r["tag"])
    for r in rows("select * from obstacle_place"):
        data["obstaclePlaces"].setdefault(r["obstacle_id"], []).append(r["tag"])
    for r in rows("select * from tag_outcome"):
        data["outcomes"].setdefault(r["tag"], []).append(r["text"])
    for r in rows("select * from obstacle"):
        data["obstacles"].append(
            {
                "id": r["id"],
                "prompt": r["prompt"],
                "lines": [x.strip() for x in re.split(r"[\n|]", r["lines"]) if x.strip()],
                "need": r["need"],
                "accepts": [
                    x["tag"]
                    for x in rows(
                        f"select tag from obstacle_accepts where obstacle_id='{r['id']}'"
                    )
                ],
            }
        )

    OUT.mkdir(parents=True, exist_ok=True)
    target = OUT / "puzzle_parts.json"
    target.write_text(json.dumps(data, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
    shutil.copyfile(CSV, OUT / "spellbook.csv")
    print(f"{target.relative_to(ROOT)}  {target.stat().st_size // 1024} KB")
    print(f"{(OUT / 'spellbook.csv').relative_to(ROOT)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
