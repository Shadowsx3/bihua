#!/usr/bin/env python3
"""Export the shipped content as review CSVs for Chinese/Japanese teachers.

    python3 scripts/teacher-review-export.py

Writes to store/teacher-review/ (gitignored). Each row is one shipped
character or word; the reading/meaning shown is exactly what the app shows.
"""
import csv
import glob
import json
import os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
CONTENT = os.path.join(ROOT, "iosApp", "Bihua", "Content")
OUT = os.path.join(ROOT, "store", "teacher-review")
MODES = ["simplified", "traditional", "japanese", "korean"]


def load_guides():
    guides = {}
    for path in glob.glob(os.path.join(CONTENT, "guide_*.json")):
        guides.update(json.load(open(path, encoding="utf-8")))
    return guides


def main():
    os.makedirs(OUT, exist_ok=True)
    guides = load_guides()
    summary = []
    for mode in MODES:
        data = json.load(open(os.path.join(CONTENT, f"content_{mode}.json"), encoding="utf-8"))
        chars = data["characters"]
        words = data["words"]
        by_id = {c["id"]: c for c in chars}

        with open(os.path.join(OUT, f"characters_{mode}.csv"), "w", newline="", encoding="utf-8-sig") as f:
            w = csv.writer(f)
            w.writerow(["character", "reading", "meaning", "level", "level_label", "strokes", "guide_strokes", "frequency", "glyph_group_id"])
            for c in sorted(chars, key=lambda c: (c.get("level") or 0, c.get("frequency") or 10**9, c["character"])):
                guide = guides.get(c.get("glyphGroupId"), {})
                w.writerow([
                    c["character"], c.get("reading", ""), c.get("meaning", ""),
                    c.get("level", ""), c.get("levelLabel", ""), c.get("strokeCount", ""),
                    len(guide.get("strokes", [])), c.get("frequency", ""),
                    c.get("glyphGroupId", ""),
                ])

        with open(os.path.join(OUT, f"words_{mode}.csv"), "w", newline="", encoding="utf-8-sig") as f:
            w = csv.writer(f)
            w.writerow(["word", "reading", "meaning", "characters", "levels", "error"])
            for word in sorted(words, key=lambda w: (w.get("reading", ""), w.get("word", ""))):
                levels = []
                errors = []
                for cid in word.get("characters", []):
                    c = by_id.get(cid)
                    if c is None:
                        errors.append(f"unknown character id {cid}")
                        continue
                    levels.append(str(c.get("levelLabel") or c.get("level") or ""))
                    if c["character"] not in word.get("word", ""):
                        errors.append(f"{c['character']} not in word")
                w.writerow([
                    word.get("word", ""), word.get("reading", ""), word.get("meaning", ""),
                    " · ".join(word.get("characters", [])), " / ".join(levels),
                    "; ".join(errors),
                ])

        missing = [c["character"] for c in chars if c.get("glyphGroupId") not in guides]
        summary.append((mode, len(chars), len(words), len(missing)))

    with open(os.path.join(OUT, "README.txt"), "w", encoding="utf-8") as f:
        f.write(
            "Bihua teacher review export\n"
            "===========================\n\n"
            "Characters and words exactly as shipped in the app.\n"
            "Use the CSV files in this folder; open them in Numbers/Excel/Sheets.\n\n"
        )
        for mode, nc, nw, missing in summary:
            f.write(f"{mode}: {nc} characters, {nw} words, {missing} characters without a stroke guide\n")
        f.write(
            "\nWhat to review:\n"
            "- reading and meaning accuracy\n"
            "- example word choice and reading\n"
            "- level label (HSK/Jōyō/geup)\n"
            "- stroke count and stroke guide presence\n"
            "- missing, archaic, or misleading entries\n"
        )
    print(f"Wrote {OUT}")
    for row in summary:
        print("  %-12s %4d characters %5d words %3d missing guides" % row)


if __name__ == "__main__":
    main()
