# My Gaming App

৪টি Offline গেম এক অ্যাপে — Snake, Sliding Puzzle, বাংলা Quiz আর Number/Math, সঙ্গে Points, Level, Badges, Streak ও Gold Member (Premium)।

- **Version:** 1.2 (versionCode 3)
- **Package:** `com.mashrafe.mygamingapp`
- **Design:** Professional modern UI (gradient, ripple, floating bottom nav, in-app keypad), Emerald + Gold, Dark / Mid / Light Theme (+ Gold Royal/Ocean), বাংলা / English
- **Tech:** Pure Java, no Gradle, minSdk 26, targetSdk 34, সব গেম Offline

## Games

- **🐍 Snake:** Canvas Board, Swipe + On-screen বোতাম, ৪টি Speed (Extreme = Gold ⭐),
  Score/High Score, Pause/Resume, Game Over / নতুন সেরা Score-এ Confetti
- **🧩 Puzzle:** Sliding Tile 3×3 ও 4×4, Move Count, Timer, সবসময় সমাধানযোগ্য Shuffle,
  Hint (Free দিনে ৩টি, Gold-এ Unlimited ⭐), সেরা সময়/Move
- **🧠 Quiz:** ১৪৭টি ফ্রি প্রশ্ন (সাম্প্রতিক বাংলাদেশ ৪০ + সাম্প্রতিক বিশ্ব ৪০সহ,
  ২০২৫–২০২৬-এর সাম্প্রতিক তথ্য), Category, প্রতি প্রশ্নে Timer,
  50/50 Lifeline, Result Screen, High Score; Gold-এ আরও ২৪টি প্রশ্নের
  (মোট ১৭১টি)
  Extra Category + Hard Mode (দ্বিগুণ Points, Unlimited Lifeline) ⭐
- **🔢 Number:** ১–১০০ সংখ্যা অনুমান (বড়/ছোট Hint) + দ্রুত গণিত (+ − ×,
  সহজ/মাঝারি/কঠিন⭐ Level, Timer)

## Points, Level, Badges, Stats

মোট Points, Player Level ও Title, Progress Bar, প্রতিদিনের Streak,
১৬টি Achievement/Badge (Gold Exclusiveসহ), Stats-এ সেরা Score-এর Graph,
গেম অনুযায়ী হিসাব ও সাম্প্রতিক খেলা। রঙিন Gradient Game Card,
Confetti Celebration, Animated Score Counter, সোনালি Badge।

## 👑 Gold Member (Premium) — Code সম্পূর্ণ ফ্রি

**Gold Code-এর জন্য কোনো টাকা লাগবে না — এক টাকাও না। Admin-এর এতে কোনো লাভ নেই।**
Membership মেয়াদ: **১ মাস / ৩ মাস / ৬ মাস / ১ বছর / Lifetime** — সব
মেয়াদেই একই সব Gold Feature। ধাপ ১: Profile-এর Username (যেমন user123)
ও পছন্দের মেয়াদ বেছে Email-এ (whyitworks.science@gmail.com) Code চান।
ধাপ ২: পাওয়া Code App-এ বসিয়ে চালু করুন। **প্রতিটি Code একবারই
ব্যবহার করা যাবে** — চালু হলেই ব্যবহৃত হয়ে যায়, একই Code আবার চালু
হয় না। App-এ বাকি দিন দেখা যায়, মেয়াদ শেষ হলে নতুন ফ্রি Code নিয়ে
Renew করা যায় (Data থাকে)।

Gold সুবিধা: Extra Quiz Category/প্রশ্ন, Hard Level (Quiz/Math/Snake),
Royal Purple ও Ocean Theme + Neon/Royal/Hot Pink Accent,
Unlimited Hint/Lifeline, Exclusive Gold Badge। কোনো Ads নেই — সবার জন্যই Ad-free।

> Private Gold code registry (`GOLD_CODES.private.md`) ও `debug.keystore`
> **Local Only, gitignored — কখনো Commit করা হয় না।**

## অন্যান্য Feature

- প্রথমবার ৪ পেজের Welcome Intro, তারপর Password/PIN Lock বা "No lock";
  Lock Screen, Auto-Lock সময়, Settings থেকে বদলানো/তোলা (বর্তমান Password লাগবে),
  PBKDF2 Salted Hash, ৫ বার ভুলে Lockout
- Profile শুরুতে ফাঁকা (কোনো Personal Example নেই, শুধু generic user123);
  ছোট Edit বোতাম → এক পেজে নাম/Bio/Gallery ছবি (Photo Picker), এক Save
- Settings: ভাষা বাংলা/English, Theme, Accent, Text Size, Sound/Vibration,
  Notification, Backup Export/Import JSON + Auto Backup Folder
  (শুধু Refresh Backup ও Change Folder বোতাম), App Update, সব Feature,
  Privacy Policy, Developer Info, Bug Report (whyitworks.science@gmail.com)
- GitHub Releases Update: `Mashrafe0274/MyGamingApp`, Asset `MyGamingApp.apk`,
  প্রায় ১৫ মিনিট পরপর Check (API + Redirect Fallback), প্রতি Version-এ একবার
  Notification, নিচ থেকে "What Is New In This Version" Popup
  (বাংলা Changelog MSC1 Encoded — GitHub-এ পাঠযোগ্য নয়), Update/Later,
  App-এর ভেতরে Progressসহ Download ও Cancel, Package/Version/Signature/Size
  যাচাই করে Install, Manual Check + Auto Toggle, Offline-এ নীরব,
  একই Version আবার নতুন বলে দেখায় না
- `allowBackup=false`; Internet শুধু Update-এর জন্য

## Build

JDK 17 + Android SDK platform 34 + build-tools 34.0.0 লাগবে।
Locally `../step-counter-app/tools` থেকে Toolchain ব্যবহার হয়।

```bash
./build.sh
```

`debug.keystore` **Local Only** (gitignored) — একই Key দিয়ে Sign না করলে
Update Install হবে না, তাই Keystore যত্নে রাখুন। `build.sh`-এ Signer
Certificate SHA-256 Pin করা আছে; Key বদলালে Build Fail করবে।
