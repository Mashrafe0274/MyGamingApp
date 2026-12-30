#!/usr/bin/env python3
"""Add/validate Quiz questions for My Gaming App.

Installed apps fetch ../quiz-bank.json from GitHub (raw, main branch),
cache it on device and merge it with the bundled questions. So a new
current-GK question only needs: append here -> validate -> commit -> push.
No APK update needed. Free questions only in quiz-bank.json (the file is
public; Gold questions stay bundled in the app behind the Gold gate).

Usage:
  python3 scripts/quiz_bank.py counts
  python3 scripts/quiz_bank.py validate
  python3 scripts/quiz_bank.py add new_questions.json   # list of question objects

Question object (correct answer FIRST in bn/en):
  {"catBn":"সাম্প্রতিক বাংলাদেশ","catEn":"Recent Bangladesh",
   "qBn":"...?","qEn":"...?",
   "bn":["সঠিক","ভুল১","ভুল২","ভুল৩"],
   "en":["Correct","Wrong1","Wrong2","Wrong3"],"gold":false}
Target: 2000 questions per category (counts shows remaining).
"""
import json, pathlib, sys, collections, datetime

ROOT = pathlib.Path(__file__).resolve().parent.parent
BANK = ROOT / "quiz-bank.json"
TARGET = 2000

def load():
    return json.loads(BANK.read_text(encoding="utf-8"))

def check(q, seen_en, seen_bn):
    for k in ("catBn", "catEn", "qBn", "qEn", "bn", "en"):
        if not q.get(k):
            return f"missing {k}"
    if q.get("gold"):
        return "gold:true not allowed in public quiz-bank.json"
    if len(q["bn"]) != 4 or len(set(q["bn"])) != 4:
        return "bn must be 4 unique options"
    if len(q["en"]) != 4 or len(set(q["en"])) != 4:
        return "en must be 4 unique options"
    if q["qEn"].strip().lower() in seen_en or q["qBn"].strip() in seen_bn:
        return "duplicate question"
    return None

def counts(bank):
    c = collections.Counter(q["catEn"] for q in bank["questions"])
    for cat in sorted(c):
        print(f"{cat}: {c[cat]} (remaining to {TARGET}: {TARGET - c[cat]})")
    print(f"TOTAL free: {sum(c.values())}")

def main():
    cmd = sys.argv[1] if len(sys.argv) > 1 else "counts"
    bank = load()
    if cmd == "counts":
        counts(bank); return
    if cmd == "validate":
        seen_en, seen_bn, bad = set(), set(), 0
        for q in bank["questions"]:
            err = check(q, seen_en, seen_bn)
            if err:
                print("BAD:", err, q.get("qEn")); bad += 1
            seen_en.add(q["qEn"].strip().lower()); seen_bn.add(q["qBn"].strip())
        print("invalid:", bad, "total:", len(bank["questions"]))
        counts(bank); sys.exit(1 if bad else 0)
    if cmd == "add":
        new = json.loads(pathlib.Path(sys.argv[2]).read_text(encoding="utf-8"))
        if isinstance(new, dict):
            new = [new]
        seen_en = {q["qEn"].strip().lower() for q in bank["questions"]}
        seen_bn = {q["qBn"].strip() for q in bank["questions"]}
        added = 0
        for q in new:
            q.setdefault("gold", False)
            err = check(q, seen_en, seen_bn)
            if err:
                print("SKIP:", err, q.get("qEn")); continue
            bank["questions"].append(q)
            seen_en.add(q["qEn"].strip().lower()); seen_bn.add(q["qBn"].strip())
            added += 1
        bank["updated"] = datetime.date.today().isoformat()
        BANK.write_text(json.dumps(bank, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
        print(f"added {added} question(s). Now commit + push quiz-bank.json; "
              "installed apps pick it up on next check (open / 5 min).")
        counts(bank); return
    print(__doc__); sys.exit(2)

if __name__ == "__main__":
    main()
