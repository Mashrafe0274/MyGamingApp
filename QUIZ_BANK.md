# Quiz Question Bank — how new current GK reaches phones instantly

- `quiz-bank.json` (repo root) holds all **free** Quiz questions.
- Installed apps fetch it from
  `https://raw.githubusercontent.com/Mashrafe0274/MyGamingApp/main/quiz-bank.json`
  on app open, on resume, when entering Quiz, and every 5 minutes while open.
  It is cached on the device and merged (deduplicated) with the bundled
  questions, so the app also works fully offline with the last good bank.
  No personal data is sent; a failed/offline check is silent.
- **Gold questions are NOT in this public file** — they stay bundled in the
  APK behind the Gold gate, so the remote file cannot bypass Gold.

## Add a new current-GK question (minutes, no APK update)

1. Write the question(s) as JSON (correct answer first), Bangla + English,
   4 unique options each — see format in `scripts/quiz_bank.py`.
2. `python3 scripts/quiz_bank.py add new_questions.json`
   (dedupe + option validation run automatically; duplicates are skipped)
3. `python3 scripts/quiz_bank.py validate`
4. Commit + push `quiz-bank.json` to `main`. Phones show it at the next
   check (app open / within 5 minutes while open) with updated counts.

## Target

Minimum **2,000 questions per category**. Check progress any time:
`python3 scripts/quiz_bank.py counts` (shows exact count + remaining).
Bundled questions in `QuizData.java` / `GoldQuizData.java` are the offline
base; keep `quiz-bank.json` as the full free bank when adding batches.
