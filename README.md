# My Gaming App

৪টি Offline গেম এক অ্যাপে — Car Racing, Snake, Tic Tac Toe আর Memory Match, সঙ্গে Points, Level, Badges, Streak, Custom Sound/Background Song ও Gold Member (Premium)।

- **Version:** 9.5 (versionCode 78)
- **Package:** `com.mashrafe.mygamingapp`
- **Design:** Professional modern UI (gradient, ripple, floating bottom nav, in-app keypad), Emerald + Gold, Dark / Mid / Light Theme (+ Gold Royal/Ocean), বাংলা / English
- **Tech:** Pure Java, no Gradle, minSdk 26, targetSdk 34, সব গেম Offline

## v9.5 highlights

- 🧠 Memory Match is now a full game like the others: correct Memory card artwork (no longer the Car Racing image), Classic/Time Attack/Moves/Daily Puzzle modes, 4 board sizes (3×4–5×6), 4 difficulties with card peek, 3D card-flip animation, match glow/pop, Combo Fire, Golden/Treasure pair events, Hint (Normal 3/day, Premium unlimited), Life (Normal 1, Premium unlimited), Daily Mission, 8 new badges, statistics, grade (S/A/B/C) coin prizes and celebration summary.
- 🎨 Garage gets a Memory tab with 10 card themes (low prices, Yes/No confirmation, Premium/Gold 50% off); setup shows Mode/Board/Theme, secondary options (difficulty/events/theme) live in Pause; landscape/portrait both fit one screen. Home/Stats/Collection/Feature/Gold pages include Memory Match everywhere.
- 🧠 Memory ideas 1–10: Level progression, 👹 Boss mode (Premium, 3× prize), Daily Challenge, Theme Pack (10 themes), ⚡ Power Card (peek all + freeze timer; Normal 1, Premium unlimited), 👥 Friend 2-player mode, 🏆 Tournament (5 wins = 300 coins), 🎵 Sound Packs (Classic/Arcade/Soft), 🃏 icon Collection, 🍂 Seasonal Board. Normal vs Premium division enforced everywhere (Life/Hint/Power/themes/boards/Boss/price/coins/seasonal/sound/collection) and listed on Feature/Gold pages.
- 🏎️ Car Racing: road stays visible behind translucent Brake/Gas controls; all front objects (coins, pickups, traffic, bag) have clear glow/white outline without being oversized; electric vehicles (Electric Car/Scooter/Neon) use 🔋 BATTERY label, blue charging pack pickup and charging sound instead of fuel; 🚓 real police siren while Wanted and robber/target alert sound + premium small event banner (gold accent, glow) that never covers HUD/controls, portrait and landscape.

## v9.3 highlights

- ⬅️ Back now truly goes to the exact previous page — Home and bottom-nav tabs included (e.g. Home → Games → Stats → Back = Games → Back = Home; only then does Back exit). Fixed the real cause of Back exiting the app on newer Android: predictive Back is enabled in the manifest and routed into the app's own back handling. In a game Back still pauses (game preserved); Pause Exit to Setup/Home unchanged.

## v9.2 highlights

- ⬅️ Back navigation fixed everywhere: Back (system button and on-screen ←) goes to the previous screen, or Home when there is no previous screen — the app exits only from Home. In a game, Back pauses and opens the Pause menu instead of leaving; Pause now has **Exit to Setup** and **Exit to Home**, and Back from Setup returns to wherever Setup was opened from. Back inside Pause sub-dialogs (options sheet, Help, Gold gate, Daily Puzzle, player names) returns to Pause.

## v8.1 highlights

- 🚓 Police chase rebalanced so escape is genuinely achievable: police top speed stays below the player's top speed (margin narrows slightly with Wanted level/mode), holding GAS opens the gap and fills the Escape meter in about 6 seconds, the HUD shows police distance in metres, and the player is caught only when driving slowly with police right behind for a sustained 3 seconds. Fine reduced.

## v8.0 highlights

- Horn button is now separate above and centred over GAS with a clear gap in portrait, landscape and swapped controls; racing HUD panels/text were re-audited for overlap.

## v7.9 highlights
- 🧭 Setup screens now show only the main choice (Race type / Snake mode / Opponent), mission, vehicle/skin/theme preview, Landscape/Garage/Music/Sound and Back/Play — one compact page. Mode/Control/Weather/Map and all equivalent secondary options live in the Pause menu only, grouped as Game options + Display & sound.
- ✅ Sensible defaults (Car Easy/Arrow/Normal drive/Day/Coast, Snake Normal/Green Field/no obstacles/wrap off, Tic Tac Toe Computer/Normal/Alternate/3×3/15s timer/Day) are remembered after any change in setup or Pause; New Game no longer resets them.

## v7.8 highlights
- 📱 Landscape panels/text boxes much smaller in all games (compact HUD, minimap, TIME, speedometer, coin/NITRO, banners, Snake/Tic Tac Toe info) while buttons stay comfortable; no back button in landscape, no overlap, road/board clear in landscape and portrait.
- 🚗 Car polish: name plate once, realistic traffic motorcycle, no white box outline, small Wanted banner with thin bar, police capped size with siren glow, smaller coins/pickups, horn clear of GAS, steering/pedals not cut, direction-only indicators, brake light, nitro flame, coin/overtake popups, fuel-low warning, Life + vehicle name in minimap panel, varied traffic plates/glass, grounded shadows/wheels, parallax scenery, season-matched roadside, bigger animals.

## v7.7 highlights
- 🐛 Big bug-fix + simplification round: only the game screen can be landscape (whole app returns to portrait on exit; setup toggle no longer rotates the setup), landscape HUD/banner/dialog no-overlap stacking, compact wrapped event banners, police visible with fair escape/catch, hitboxes match drawn vehicles (motorcycle narrow, truck/bank big), tilt uses the landscape axis, Snake combo/event deadlines fixed (long timestamps, pause-shifted), placeFood bounded.
- 🏍️ Every vehicle preview + in-game drawing matches its name: bikes are elongated with rider/helmet/handlebar/mirrors/seat/tyres/exhaust and per-type details (sports/cruiser/scooter/delivery/police/dirt), each vehicle has its own default colour in the Garage grid, identity vehicles keep real colours (Police/Taxi/Ambulance/Fire/Golden/Neon/Rainbow/BD/Eid/Ramadan), pickup bed, dump/container/bus/tanker distinct.
- 🔧 Upgrade benefits exact: Engine +10% acceleration and +4 km/h top speed per level, Brake +12% braking per level, Grip +6% lane-change stability per level — current → next values, low price, Premium 50% off shown in Garage and confirm dialog.
- 🧭 Simpler organization: setup grouped 1) Basic 2) More options 3) Landscape/Garage/Music/Sound for all 3 games (Car setup now also has Mode/Control/Weather/Map chips), Settings grouped sections, no features removed.
- 💾 Continue/save keeps Snake coins/combo/map, Tic Tac Toe treasure/champion/streak/tournament and Racing wanted/mission state; backup keeps playlist metadata; Drive text is truthful (manual for all, auto-backup Premium).

## v7.6 highlights
- 🚗 Garage: Car | Bike | Truck | Special tabs, 32 distinct vehicles (13 cars, 6 bikes, 7 trucks, 6 special), 16 colours, 8 designs, 10 stickers, 6 horns — low coin prices, Yes/No buy confirmation, Premium/Gold 50% off. Large showroom preview, favourite vehicle, Engine/Brake/Grip upgrades, skin collection progress, seasonal Eid/Ramadan auto skin.
- 👑 Premium vs Normal: Normal gets 4 basic cars, 4 colours, 2 Snake skins, 1 Tic Tac Toe theme, 1 Life, limited hints, Day/Coast only, normal rewards, manual backup. Premium/Gold unlocks everything, unlimited Life/Hint, all maps/weather/Race Mode, double reward chance and Drive auto-backup. Gold code is completely free. Locked items show 🔒👑; owned items are never lost and expiry falls back safely.
- 🐍 Snake: coin income (food/special/combo/board pickup/mission), 12 skins with glow/fire/ice effects, 5 maps, obstacle levels, wrap wall (Premium), labelled powerups, brief eagle/rival events (4-5 seconds only), treasure and boss food, summary with coins/combo.
- ❌⭕ Tic Tac Toe: 10 themes, treasure cell, champion match, mystery reward, streak fire bonus, theme win celebration.
- ⤴️ Jump Ramp clearly marked; car visibly rises/scales with separating shadow, tilt, landing bounce/dust, no crash mid-air.
- 📱 Landscape HUD reworked with no overlap; roadside animals/birds match scenery/season (snow: penguin/reindeer/fox; village/city/coast animals, flying birds).

## v7.5 highlights
- 📱 Landscape play option for all 3 games (landscape-only layout, portrait unchanged), compact setup with defaults, all options in Pause, professional Rewards/Missions, Pause and Continue screens.
- 🚓 Wanted/Escape police chase (escape possible), occasional 💰 robbery target and 🚨 robber-catch (1,000 coins), event on/off settings, badges and statistics.
- 🏦 Bank Truck top-centre banner, lifetime Total Points never decreases (Swap Balance separate).
- ☁️ Google Drive Backup: choose a Drive folder once via Android folder picker (no Google login in app), auto-backup + Backup Now + Restore from Drive after reinstall.

## Games

- **🐍 Snake:** Canvas Board, Swipe + On-screen বোতাম, ৪টি Speed (Extreme = Gold ⭐),
  Score/High Score, Pause/Resume, Game Over / নতুন সেরা Score-এ Confetti
- **❌⭕ Tic Tac Toe:** Computer-এর বিপক্ষে Easy/Normal/Hard/Extreme
  বা এক ফোনে ২ জন; প্রথম চাল Default পালা করে (এই Round Computer,
  পরের Round আপনি), Options-এ আপনি/Computer/Random-ও বেছে নেওয়া যায়
- **🏎️ Car Racing:** Realistic গাড়ি/Truck/Motorcycle, Traffic এড়ানো,
  🪙 Coin (শুধু নিজের গাড়ি ছুঁলেই +১ Point, Overtake-এ +১ Point — Balanced),
  ⛽ Fuel System (v5.8): Full Tank-এ ৫০ সেকেন্ড, বাম পাশের মাঝখানে
  (Camera/Restart বোতামের নিচে) উপর-নিচ Vertical Fuel Bar
  (সবুজ→হলুদ→লাল, ২৫%-এ
  Warning), প্রতি ২০–২৫ সেকেন্ডে রাস্তায় লাল Fuel Bottle/Can
  (উপরে ছোট করে পরের Bottle-এর দূরত্ব মিটারে) তুললে Full (১০০%) Fuel ও গাড়িতে Fuel ভরার আসল শব্দ,
  Fuel শেষ হলে Game Over (Life-এ অর্ধেক Tank নিয়ে আবার চলবে),
  Easy/Normal/Hard/Extreme⭐ Mode,
  Setup screen থেকে Play, swept collision (ধাক্কা লাগলেই Crash)।
  v3.1 Physics: Steering Inertia ও Braking feel, Traffic staggered
  wave-এ আসে (traffic braking-সহ)। v3.3: ৫ Lane-এর Road, আরো ছোট
  গাড়ি, Traffic সবসময় পাশাপাশি দুই Lane ফাঁকা রাখে — যাওয়ার জায়গা
  সবসময় থাকবে; ~60fps (16ms tick) smooth চলাচল
- Hint শুধু Tic Tac Toe-তে (Snake/Car Racing-এ Hint নেই);
  Points/Score সব গেমের HUD-এ বড় ও স্পষ্ট
  (খেলার মাঝে Speed বদলালেও খেলা থাকে)

## Points, Level, Badges, Stats

মোট Points, Player Level ও Title, Progress Bar, প্রতিদিনের Streak,
২০টি Achievement/Badge (Gold Exclusiveসহ), Stats-এ সেরা Score-এর Graph,
গেম অনুযায়ী হিসাব ও সাম্প্রতিক খেলা। রঙিন Gradient Game Card,
Confetti Celebration, Animated Score Counter, সোনালি Badge।
**v1.5 থেকে Points আরও বেশি ও সহজে পাওয়া যায়:** প্রতিটি গেমে Completion/
Score বোনাস, প্রতিদিনের প্রথম গেমে Streak বোনাস, নতুন Badge-এ ২৫ Points,
মাঝপথে খেলা ছাড়লেও পাওয়া Points জমা হয়। একই গেম দিনে অনেকবার খেললে
Points ধীরে ধীরে কমে (Farming রোধে), কিন্তু বন্ধ হয় না।
**v1.6 থেকে Points Badge-এর ধাপ:** ১০,০০০ → ৫০,০০০ → ১,০০,০০০ →
২,০০,০০০ → ৫,০০,০০০ → ১০,০০,০০০ (1M) Points — Points সহজে পাওয়া যায়
বলে আগের ১০০/৫০০/২,০০০ ধাপ তুলে দেওয়া হয়েছে। সব Icon এখন
সাদা-ক্রিম Tile-এর উপর গাঢ় Borderসহ, সব Theme-এ স্পষ্ট।
**v1.9 থেকে Icon Tile আরও High-Contrast:** গাঢ় Frame + সোনালি Edge-এর
ভেতরে বিশুদ্ধ সাদা Plate-এর উপর Icon — Dark/Mid/Light/Royal/Ocean ও সব
Accent-এই স্পষ্ট, Background-এর রঙের সঙ্গে মেশে না।

## 👑 Gold Member (Premium) — Code সম্পূর্ণ ফ্রি

**Gold Code-এর জন্য কোনো টাকা লাগবে না — এক টাকাও না। Admin-এর এতে কোনো লাভ নেই।**
Membership মেয়াদ: **১ মাস / ৩ মাস / ৬ মাস / ১ বছর / Lifetime** — মেয়াদ
যত বেশি, Feature তত বেশি (প্রতিটি মেয়াদে আগের সবসহ, cumulative)।
Code-এর ভেতরেই মেয়াদ/Tier লেখা থাকে (v2 code), মেয়াদ শেষ হলে Gold
নিজে থেকেই বন্ধ হয়ে যায়, প্রতিটি Code একবারই ব্যবহার করা যাবে।
আগের (v1) Code-ও চলবে — মেয়াদ বাকি দেখে Tier বোঝা হবে (Lifetime
Code = সব Feature); v1.3-এর আগে চালু করা Membership মেয়াদ শেষ না
হওয়া পর্যন্ত সব Featureই পাবে।

| মেয়াদ | যা যা খুলবে (আগের মেয়াদের সবসহ) |
|---|---|
| ১ মাস | Tic Tac Toe-তে Unlimited Hint, Garage-এ কেনাকাটায় ৫০% ছাড়, Coin Shop-এ ভালো Swap Rate, সব গেমে Unlimited Life (Game Over হলে ওইখান থেকে বারবার আবার শুরু; Normal/Free-তে প্রতি খেলায় ১টি Life), Gold Badge |
| ৩ মাস | + Unlimited 50/50 Lifeline, Snake Extreme Speed, Car Racing Extreme |
| ৬ মাস | + Quiz Hard Mode (দ্বিগুণ Points), Neon Teal Accent |
| ১ বছর | + Royal Purple Theme, Royal Gold Accent |
| Lifetime | + Ocean Theme, Hot Pink Accent, Lifetime Badge — সব আজীবন | ধাপ ১: Profile-এর Username (যেমন user123)
ও পছন্দের মেয়াদ বেছে Email-এ (whyitworks.science@gmail.com) Code চান।
ধাপ ২: পাওয়া Code App-এ বসিয়ে চালু করুন। **প্রতিটি Code একবারই
ব্যবহার করা যাবে** — চালু হলেই ব্যবহৃত হয়ে যায়, একই Code আবার চালু
হয় না। App-এ বাকি দিন দেখা যায়, মেয়াদ শেষ হলে নতুন ফ্রি Code নিয়ে
Renew করা যায় (Data থাকে)।

Gold সুবিধা মেয়াদ অনুযায়ী উপরের Table অনুযায়ী খোলে — App-এর Gold
পেজেও প্রতিটি মেয়াদের Feature-এর তালিকা আলাদা করে দেওয়া আছে।
কোনো Ads নেই — সবার জন্যই Ad-free।

**Feature পেজ (v5.9-এ নতুন করে সাজানো):** সব Feature পেজ, Gold Member
পেজ ও Welcome Intro-র শেষ পেজে Feature-গুলো Category অনুযায়ী সাজানো
(গেমসমূহ, Life ও Hint, Car Racing-এর Fuel/Bangladesh Bank Truck, Snake/Tic Tac Toe, Points/Badge, Theme/Profile, App-এর সুবিধা, Membership)।
প্রতিটি সারিতে Feature-এর নাম, **🆓 Normal/Free**-তে কেমন আর
**👑 Premium/Gold**-এ কেমন — ছোট করে পাশাপাশি; ✅ মানে আছে, 👑 মানে
শুধু Premium-এ বাড়তি (সোনালি করে চিহ্নিত)। উপরে "সহজ কথায়"
সারসংক্ষেপও আছে। বাংলা/English দুটোতেই, Dark/Mid/Light-এ মানানসই রঙে।

> Private Gold code registry (`GOLD_CODES.private.md`) ও `debug.keystore`
> **Local Only, gitignored — কখনো Commit করা হয় না।**

## অন্যান্য Feature

- **Game Sound (v3.3):** প্রতিটি গেমে ঘটনা অনুযায়ী আসল শব্দ —
  Car Racing-এ Engine-এর চলমান শব্দ (Speed অনুযায়ী Pitch বদলায়),
  গাড়ি Cross/Overtake করলে Whoosh, Coin, Crash, জোরে Steering-এ
  Tyre-এর শব্দ; Snake-এ হিস্‌স, ব্যাঙ/ইঁদুর/ফড়িংয়ের ডাক, খাওয়া ও
  ঘোরার শব্দ, Game Over; Tic Tac Toe-তে X/O, জয়/হার/ড্র —
  Sound শুধু গেমের ভেতরে, Effect/Song Volume Settings-এ আলাদা।
  সব গেম আরো Smooth: Racing ~60fps, Snake ধাপের মাঝে Glide করে
- **Welcome Splash (v3.2):** প্রতিবার App খুললেই প্রথমে Logo, App-এর নাম
  (My Gaming App) ও Welcome (স্বাগতম) লেখাসহ সুন্দর Splash Screen —
  নিচের Progress Line ৪-৫ সেকেন্ডে (৪.৫ সেকেন্ড) ধীরে ধীরে ভরে,
  তারপর মসৃণ Transition-এ App-এ ঢোকে; Splash-এ চাপ দিলেই সঙ্গে
  সঙ্গে এড়িয়ে যাওয়া যায় (Tap to Skip)। এরপর আগের Flow-ই —
  প্রথমবার Welcome Intro, Lock থাকলে Password/PIN, না হলে Home
- প্রথমবার ৫ পেজের Welcome Intro (শেষ পেজে Premium/Gold বনাম Normal/Free দুই কলাম), তারপর Password/PIN Lock বা "No lock";
  Lock Screen, Auto-Lock সময়, Settings থেকে বদলানো/তোলা (বর্তমান Password লাগবে),
  PBKDF2 Salted Hash, ৫ বার ভুলে Lockout
- Profile শুরুতে ফাঁকা (কোনো Personal Example নেই, শুধু generic user123);
  ছোট Edit বোতাম → এক পেজে নাম/Bio/Gallery ছবি (Photo Picker), এক Save
- Settings: ভাষা বাংলা/English, Theme, Accent, Text Size,
  Sound (৫টি Built-in Style + Gallery/File থেকে নিজের Custom Sound,
  প্রতিটিতে ▶ শুনুন Preview) ও Background Song (৬টি আলাদা Built-in Track — Calm Piano, Arcade Chiptune, Focus Drone/Bell, Drive Rock, Night Lo-fi, Energy EDM; সব স্পষ্ট শোনা যায়
  Previewসহ, অথবা একসঙ্গে অনেক গান যোগ করে নিজের Playlist —
  Shuffle/Repeat, সাজানো/মোছা, গেমে একটার পর একটা) — দুটোই শুধু
  গেমের ভেতরে বাজে; App-এর অন্য কোথাও কোনো Option-এ Click করলে কোনো
  শব্দ হয় না (Android-এর নিজের Click Sound-ও বন্ধ), Effect/Song-এর
  আলাদা Volume, Vibration,
  Notification (অনুমতির অবস্থা + Test Notification),
  Backup Export/Import JSON (নষ্ট ফাইলে বর্তমান Data অপরিবর্তিত) +
  Auto Backup Folder (Temp ফাইলে লিখে যাচাই করে Atomic Swap),
  (শুধু Refresh Backup ও Change Folder বোতাম), App Update, সব Feature,
  Privacy Policy, Developer Info (নিচে **আমার অন্য App** — My Strength Builder, My Step Counter, My Expense, My Social Tracker ও My GK Master-এর Logo, নাম, English line ও **Open Now** বোতাম; চাপলেই GitHub থেকে সর্বশেষ Version Download হবে), Bug Report (whyitworks.science@gmail.com)
- GitHub Releases Update: `Mashrafe0274/MyGamingApp`, Asset `MyGamingApp.apk`,
  প্রায় ১৫ মিনিট পরপর Check (API + Redirect Fallback), প্রতি Version-এ একবার
  Notification, নিচ থেকে "What Is New In This Version" Popup
  (বাংলা Changelog MSC1 Encoded — GitHub-এ পাঠযোগ্য নয়), Update/Later,
  App-এর ভেতরে Progressসহ Download ও Cancel, Package/Version/Signature/Size
  যাচাই করে Install, Manual Check + Auto Toggle, Offline-এ নীরব,
  একই Version আবার নতুন বলে দেখায় না
- `allowBackup=false`; Internet শুধু Update-এর জন্য, আর Developer Info-তে অন্য App-এর Open Now চাপলে সেই App-এর GitHub Download Link খুলতে

## v3.4 Changelog (বাংলা)

১. 🏎️ Car Racing-এ ⚡ Speed চেপে ধরলে গাড়ি Mode অনুযায়ী সর্বোচ্চ
   Speed পর্যন্ত উঠবে — Easy ১৮০, Normal ২০০, Hard ২২০, Extreme
   ২৪০ km/h (Cruising Speed Easy ৬৫, Normal ৯৫, Hard ১৩০,
   Extreme ১৬০ km/h), HUD-এ আসল Speed দেখাবে
২. 🔊 Engine-এর শব্দ Speed বাড়ার সঙ্গে আরো জোরালো হবে — বেশি
   Rev, Exhaust ও Wind-এর শব্দসহ
৩. 🚗 গাড়ি Cross/Overtake-এর শব্দ আরো Realistic — কাছে আসা,
   Doppler Pitch Drop ও পেছনে মিলিয়ে যাওয়াসহ
৪. 🕹️ Controls: বাম হাতে ◀ ▶ Steering, ডান হাতে 🛑 Brake ও
   ⚡ Speed — Multi-touch-এ দুই হাতে একসঙ্গে চেপে ধরা যাবে

## v3.3 Changelog (বাংলা)

১. 🔊 সব গেমে ঘটনা অনুযায়ী আসল Sound — Car Racing-এ Engine-এর
   শব্দ, গাড়ি Cross করলে Whoosh, Coin ও Crash; Snake-এ খাওয়া/ঘোরা;
   Puzzle-এ Tile সরা; Tic Tac Toe-তে X/O, জয়/হার/ড্র
২. 🏎️ Car Racing-এ গাড়ি আরো ছোট, Road-এ এখন ৫টি Lane —
   Traffic সবসময় পাশাপাশি দুই Lane ফাঁকা রাখবে, যাওয়ার জায়গা
   সবসময় থাকবে
৩. ✨ সব গেম আরো Smooth — Racing ~60fps, Snake Glide করে চলবে
৪. 🛑⚡ Car Racing-এ Brake ও Speed বোতাম — চেপে ধরলে গাড়ি
   ধীরে/জোরে চলবে (আসল Physics), Steering দুই পাশে স্পষ্ট

## v3.2 Changelog (বাংলা)

১. Welcome Splash — প্রতিবার App খুললেই Logo, App-এর নাম ও Welcome
   লেখাসহ সুন্দর Splash Screen আসবে
২. নিচের Progress Line ৪-৫ সেকেন্ডে ভরবে, তারপর মসৃণ
   Transition-এ App-এ ঢুকবে
৩. অপেক্ষা করতে না চাইলে Splash-এ চাপ দিলেই এড়িয়ে যাওয়া যাবে
   (Tap to Skip); এরপর Lock থাকলে আগের মতোই Password/PIN লাগবে

## v2.1 Changelog (বাংলা)

১. Sound এখন শুধু গেমের ভেতরেই — Home, Games, Stats, Profile, Settings,
   Menu/Card/Dialog-সহ App-এর অন্য কোথাও Click করলে কোনো শব্দ হবে না
২. Background Song-ও শুধু গেমের Screen-এ বাজবে; গেম থেকে বের হলেই থামবে
৩. Sound Settings-এ Style বাছাই বা Custom Sound বসানোর সময়ও Preview
   শব্দ বাজবে না — শব্দ শোনা যাবে শুধু গেম খেলার সময়

## v1.8 Changelog (বাংলা)

১. সব Feature পেজের খালি Table ঠিক — Premium/Gold বনাম Normal/Free
   দুই কলামের সব লেখা এখন দেখা যাবে
২. একই ধরনের লেখা-চাপা পড়া সমস্যা Home Points, Gold Card, Member
   Card ও Accent বাছাই থেকেও সরানো হয়েছে
৩. Achievements-এ প্রতিটি গেমের আলাদা Section (Snake/Puzzle/Quiz/
   Car Racing/সাধারণ/Gold), Section অনুযায়ী আনলক সংখ্যাসহ
৪. সব Screen-এ ফাঁকা জায়গা Audit — Welcome/Developer-এর বড় ছবি
   Compact করা হয়েছে

## v1.7 Changelog (বাংলা)

১. সব Game Screen এক Screen-এই — Scroll ছাড়াই সব Control দেখা যাবে
২. Snake/Puzzle/Car Racing Board Screen অনুযায়ী নিজে ছোট-বড় হয়
৩. Quiz Category ছোট Chip Grid-এ, বড় বড় Option বাদ
৪. Games List-ও Compact, এক Screen-এ ৪টি গেম
৫. শুধু "tut" Beep নয় — খাওয়া/ধরা/সঠিক/ভুল/বোমা/জয়, প্রতিটি
   ঘটনার আলাদা সম্পর্কিত Sound (App-এর ভেতরেই তৈরি)

## v1.6 Changelog (বাংলা)

১. সব Icon একদম স্পষ্ট — Menu/Game/Badge/Bottom Nav-এর Icon সাদা-ক্রিম
   Tile-এর উপর গাঢ় Borderসহ, App Logo ও Launcher Icon-ও বড় ও উজ্জ্বল
২. Points Badge-এর ধাপ বেড়েছে: ১০,০০০ → ৫০,০০০ → ১,০০,০০০ →
   ২,০০,০০০ → ৫,০০,০০০ → ১০,০০,০০০ Points; মোট Badge ২০টি

## v1.5 Changelog (বাংলা)

১. সব পেজ Compact — Option/Section ছোট, Home ছোট, Quiz-এর প্রশ্ন-সংখ্যা
   Chip সারিতে, Accent Color ৩×৩ Grid-এ, গেমের বোতাম চোখের সামনে
২. Page Transition-এর Ghosting/Overlap ঠিক, Emoji Icon-এর Contrast স্পষ্ট,
   Text Size আর System Font-এর সঙ্গে Double-Scale হয় না
৩. Gallery/File থেকে Custom Sound ও Background Song, ৫টি Built-in Sound,
   ৩টি Built-in Background Loop, Effect/Song আলাদা Volume
৪. Points আরও বেশি ও সহজে: Daily Bonus, Badge Bonus, Partial Points
৫. Member Card Flip Animation (একই জায়গায় উল্টায়), Quiz Timer
   Background-এও চলে ও Pause হয়, Gold 50/50 প্রতি প্রশ্নে একবারই
৬. Process মরে গেলেও চলমান গেম ফিরে আসে; Lock Back দিয়ে এড়ানো যায় না,
   Recents-এ Lock Screen লুকানো, Lockout-এ ঘড়ি বদলালেও অপেক্ষা থাকে
৭. Update: Notification অনুমতি, Background Check, Popup ও Alarm ঠিক;
   Android 8-এ Signature যাচাই ঠিক
৮. Gold ছোট মেয়াদের Code দিয়ে Downgrade আটকানো (Code খরচ হয় না),
   Email-এর Tier Duplicate ঠিক, ধাপ ২ শুধু Email পাঠানো নিশ্চিত হলেই
৯. Backup Validation + Atomic Auto Backup; Snake U-turn/Scroll ঠিক,
   Puzzle-এ আসল Hint ও Pause, Car Racing Mode বদলালে খেলা থাকে,
   Toast Flood বন্ধ, Stats Graph-এর Label স্পষ্ট

## v3.8 Changelog (বাংলা)

১. 🐍 Snake Crash ঠিক — প্রথমবার Snake খুললেই App বন্ধ হয়ে যেত
   (খালি prevSnake থেকে getLast() ডাকা হতো), এখন ঠিক
২. 🐍 আসল সাপের মতো Look — মসৃণ সরু হতে থাকা শরীর, গায়ে
   Scale-এর দাগ ও পিঠে সোনালি রেখা, দিক অনুযায়ী মাথা, সোনালি
   চোখে খাড়া Pupil, আর বারবার বের হওয়া দুই-ভাগ জিহ্বা
৩. 🍎 খাবার এখন আসল আপেলের মতো — বোঁটা, পাতা, ছায়া ও চকচকে ভাব

## v3.7 Changelog (বাংলা)

১. 👑 Gold Card ঠিক — Texture অনেক হালকা (গাঢ় Base-এর উপরে মাত্র
   সামান্য Overlay), লেখা স্পষ্ট পড়া যায়, ভেতরের Premium/Free অংশে
   গাঢ় Panel, Card Compact — বড় ফাঁকা জায়গা নেই
২. 📯 Horn এখন শুধু Icon — গেমের Board-এর উপর Overlay, Speed
   বোতামের ঠিক উপরে; ◀ ▶ Steering ও Brake/Speed বোতাম বড়
৩. 🏎️ আরও Realistic — গাড়ির Shadow/Headlight/Exhaust, Road
   Reflector, Speed অনুযায়ী Motion Blur ও Lighting Vignette;
   Snake-এ Scale Pattern, Puzzle Tile বড় ও উজ্জ্বল, Tic Tac Toe
   চিহ্নে Glow
৪. 🎮 Member Card Compact — গাঢ় Gold রঙে লেখা স্পষ্ট, Flip-এর লুকানো
   পাশ আর জায়গা নেয় না (আগে বিশাল ফাঁকা জায়গা থাকত)

## v3.6 Changelog (বাংলা)

১. 🖥️ Full-screen গেম — যেকোনো গেমে (ও তার Setup-এ) ঢুকলেই উপরের
   App Bar ও নিচের Navigation লুকিয়ে যায়, System Bar-ও Immersive;
   শুধু গেমের Interface (Back বোতাম, HUD/Score, Options, Controls)
   পুরো Screen জুড়ে বড় Board-এ খেলা যায়
২. ↩️ গেমের Back বোতামে ফিরলেই উপরের Bar, নিচের Navigation ও
   System Bar আগের মতো ফিরে আসে

## v3.5 Changelog (বাংলা)

১. 🎨 Premium Graphics — Original Hero Banner, প্রতি গেমের Artwork Card,
   Snake/Tic Tac Toe/Puzzle Board Background, Scrolling Asphalt ও Grass
   Texture, Gold Texture (সব `assets/premium/`, Procedural Original)
২. 🔊 Bundled Stereo Sound — Win/Coin/Crash/Overtake/Engine/Horn/Eat/
   Slide/X/O/Game Over + ২৪ সেকেন্ডের Calm/Arcade/Focus Music Loop
   (`assets/sounds/`, Synthesized Original; কোনো Padding/Fake Size নয়)
৩. 📯 Car Racing Horn — Speed বোতামের উপরে Horn বোতাম, Horn-এর শব্দ,
   সামনের গাড়ি Indicator জ্বালিয়ে ফাঁকা Lane-এর দিকে সরে যায়
৪. ✨ Card/Banner Entrance Animation আরও মসৃণ

## Build

JDK 17 + Android SDK platform 34 + build-tools 34.0.0 লাগবে।
Locally `../step-counter-app/tools` থেকে Toolchain ব্যবহার হয়।

```bash
./build.sh
```

`debug.keystore` **Local Only** (gitignored) — একই Key দিয়ে Sign না করলে
Update Install হবে না, তাই Keystore যত্নে রাখুন। `build.sh`-এ Signer
Certificate SHA-256 Pin করা আছে; Key বদলালে Build Fail করবে।

## v6.2 — Exciting Features

- **সব গেমে:** 🎯 Daily Mission, 🎡 Daily Spin Wheel, 📆 7-Day Login Reward,
  📅 Weekly Challenge, 🏆 Leaderboard, 📸 Score Share Image, 🎉 Level Up,
  🎖️ VIP/Champion Medal, Seasonal Graphics (শীত/গ্রীষ্ম/বর্ষা/রমজান/ঈদ/শুক্রবার Auto),
  🛒 Coin Shop — Skin/Design/Theme-এর দাম কম, **Premium/Gold-এ সবকিছুতে ৫০% ছাড়**
- **🏎️ Car Racing:** Lucky/Mystery Box, Turbo, Coin Magnet, Shield, Freeze,
  Diamond, Double, Slow, Target, Jump Ramp, Combo, Near Miss, Police Chase,
  Race Mode, Weather (বৃষ্টি পিচ্ছিল/রাত), City/Village/Bridge/Hill Map,
  Garage (রং/Design/Sticker/নামের Plate), Story Mode, Horn Rainbow, নিজের Music
- **🐍 Snake:** Golden Fruit, Speed Zone, Portal, Poison, Magnet, Freeze,
  Double, Shield, Mystery, Skin, Night/Rain, Tournament (নিজের Music Snake-এ নয়)
- **❌⭕ Tic Tac Toe:** Tournament, 5×5 Board, ১৫ সেকেন্ডের Move Timer,
  Streak Fire, Champion Badge, Freeze/Shield/Double/Mystery Power, X/O Theme,
  Night/Rain। Online Multiplayer Offline App-এ সম্ভব নয় (Server লাগবে)

## v6.3 — Puzzle বাদ, Premium Home, Shop Preview ও Full Bug Fix

- 🧩 Puzzle গেম পুরো App থেকে বাদ — এখন ৩টি গেম: Car Racing, Snake,
  Tic Tac Toe (৮২টি Badge, ১০টি Category)। পুরোনো Points/Level কমবে না
- 🛒 Coin Shop/Garage/সব Setup Screen এখন পুরো Scroll হয়, Option ছোট
  Compact — এক পেজে ধরানোর মতো; নিচের Button আর কেটে যায় না
- 🚗 Coin Shop/Garage-এ গাড়ির আসল Preview + দাম সবসময় দেখা যায়;
  ৬টি আলাদা Car Type (Sedan/Hatchback/SUV/Sports/Muscle/Pickup) —
  Type বদলালে খেলার গাড়িও বদলায়। Snake Skin/X/O Theme-এর পাশেও
  Coin Shop বোতাম, দামসহ
- 🛒 কেনার আগে Yes/No Confirmation — দাম, ছাড়, Coin ও কেনার পরের
  Coin দেখে তবেই কিনবেন; Premium/Gold-এ ৫০% ছাড়
- 🏠 Home নতুন Premium Design — Level/Points/Button আর কাটে না;
  নিচের Navigation Button সব Screen-এ একই Size
- 🐛 Full Audit Fix: Life-এ Mission/Weekly দ্বিগুণ নয়, Race Finish-এর
  পর Life নয়, Save/Continue-এ Police/Rival/Pickup থাকে, Snake Life
  Reset নয়, Tic Tac Toe Freeze একবারই ও Timer Dialog-এ থামে,
  Backup Restore-এ Garage/Shop/Mission Data থাকে, Back Navigation,
  Rotation-এ লেখা থাকে, Birthday তারিখ বসানো যায়

## v6.4 — Coin Shop শুধু Swap, কেনাকাটা Garage-এ

- 🔄 **Coin Shop-এ এখন শুধু Swap:** ⭐ Points → 🪙 Coin আর
  🪙 Coin → ⭐ Points, দুই দিকেই। পরিমাণ লিখলেই Preview,
  Quick বোতাম (১০০/৫০০/১০০০/সব বা ১০/৫০/১০০/সব), Swap-এর
  আগে Yes/No Confirmation-এ আগের/পরের Points ও Coin দেখা যায়;
  Level কমলে সতর্কবার্তাও আসে
- 💱 **Rate:** Normal/Free — ১০ Points = ১ Coin, ১ Coin = ৫ Points।
  👑 Premium/Gold — ৮ Points = ১ Coin, ১ Coin = ৬ Points
  (দুই দিকেই ভালো Rate; ঘুরিয়ে Swap করে লাভ করা যায় না)
- 🛠️ **কেনাকাটা সব Garage-এ:** গাড়ির Type/রং/Design/Sticker,
  নামের Plate, Snake Skin ও Tic Tac Toe Theme — Preview, দাম,
  Yes/No Confirmation আর Premium/Gold ৫০% ছাড় আগের মতোই।
  Coin কম হলে Coin Shop-এ Swap-এর কথাও বলা হয়

## v6.5 — Setup-এ Garage, Skin সবার উপরে
- সব গেমের (Car Racing, Snake, Tic Tac Toe) setup screen-এ Coin Shop বোতাম নেই — Skin/Design-এর পাশে 🛠️ Garage বোতাম।
- Garage খুললে যে গেম থেকে এসেছেন সেই গেমের Skin/Theme/গাড়ি সবার উপরে Preview + দামসহ দেখায়; বাকি গেমের Skin-ও নিচে থাকে।
- 🔄 Coin Shop (Points ⇄ Coin Swap) Home থেকে আগের মতোই আছে।

## v6.6 — নামওয়ালা প্রতিযোগী ও দূরত্ব

- 🏁 Race Mode-এর ৪ প্রতিযোগীর আলাদা নাম: **আরিফ, রাফি, তানভীর, নাবিল**
  — প্রত্যেকের নিজের রং ও নিজের Speed।
- ডান পাশে Standings Panel: কে কত মিটার **সামনে (↑)** / **পেছনে (↓)**
  আছে, নিজের Positionসহ সাজানো। **১০০ মিটার পর্যন্ত exact দূরত্ব**,
  তার বেশি দূরে হলে **১০০+ মিটার** ও দিক দেখায় — নাম কখনো হারায় না।
- গাড়ির উপরেও নাম + দূরত্বের Label, Minimap-এ সোনালি Ringসহ
  নামের প্রথম অক্ষর; পেছনে ফেলে গেলেও প্রতিযোগী Race-এ থাকে,
  Brake করলে আবার এগিয়ে আসতে পারে।
- Save/Continue ও Rotation-এ নাম, Position ও দূরত্ব ঠিক থাকে।

## v6.7 — Sound Preview ও Custom Music Playlist

- ▶ **Preview:** Sound পেজে প্রতিটি Game Sound Style (Classic/Chime/
  Arcade/Soft/Alert/Custom Sound), Built-in Background Song আর
  Playlist-এর প্রতিটি গানের পাশে **▶ শুনুন** বোতাম — এই পেজে থাকা
  অবস্থায়ই পরীক্ষামূলকভাবে শোনা যাবে, আবার চাপলে ⏹ থামবে। অন্য
  Option-এ Click করলে আগের মতোই কোনো শব্দ হবে না; Preview পেজ
  ছাড়লে/App বন্ধ করলে নিজে থেমে যাবে
- 🎵 **Custom Music Playlist:** একসঙ্গে অনেক গান বেছে যোগ করা যায়
  (সর্বোচ্চ ৫০টি, প্রতিটি সর্বোচ্চ ২৫ MB; একই গান দুবার যোগ হয় না)।
  Playlist-এ গানের নাম/সময়, ▶ Preview, ↑↓ দিয়ে সাজানো, 🗑 মোছা,
  পুরো Playlist মোছা, 🔀 Shuffle ও 🔁 Repeat (সব গান/এক গান/বন্ধ)
- গেমে Playlist একটার পর একটা বাজে; গানের নামে চাপ দিলে সেই গান
  থেকে শুরু হয়। আগের একটা নিজের গান থাকলে সেটা নিজে Playlist-এ
  চলে আসবে — কিছু হারাবে না


**v6.8:** Sound Preview ঠিক (MediaPlayer দিয়ে বাজে), Profile-এর মোট Points/Level Swap-এ কখনো কমে না (Swap Balance আলাদা), ৬টি আলাদা Background Music Track, ছোট Rival Panel/Label, ছোট গাড়ি ও Compact Fuel Distance।

**v6.9:** Car Racing-এ ছোট সাদা লাইন (বৃষ্টির streak) সরানো হয়েছে — এখন বৃষ্টি/তুষার শুধু হালকা ছোট বিন্দুতে দেখা যায়, রাস্তায় কোনো সাদা লাইন নেই।

**v7.0:** 📯 Horn ঠিক — SoundPool autoPause-এর পর autoResume না থাকায় Horn চুপ থাকত; এখন সব Sound Style-এ আসল bundled Horn বাজবে, Race শুরুর আগে/Pause অবস্থায় চাপলেও শব্দ হবে। ⛽ Fuel Bottle তুললে Tank পুরো Full (১০০%) ভরবে। 🏁 Race Mode-এর Finish Line সাজানো — Checkered Line, সোনালি Arch, FINISH Banner ও রঙিন Bunting, কাছে এলে বড় হয়ে আসবে। 🏆 Race Prize Position অনুযায়ী — 🥇১ম ৫০০, 🥈২য় ৩৫০, 🥉৩য় ২৫০, ৪র্থ ১৫০, ৫ম ৮০ Coin + Bonus Score; শেষে Medal, Final Standings ও Prize তালিকাসহ Summary।
 Normal Drive-এও Performance (দূরত্ব + Overtake×২৫) অনুযায়ী Grade Prize — 👑S ৪০০, 🥇A ৩০০, 🥈B ২২০, 🥉C ১৫০, 🎖️D ৯০, 🏅E ৫০ Coin, শেষে Summary।
 Garage-এ Coin দিয়ে ৬ ধরনের Horn কেনা যাবে — 📯 Classic (Free), 🚛 Truck ৮০, 🏎️ Sports ১২০, 🎵 Musical ১৮০, 🚂 Train ২৫০, 👑 Royal ৩৫০ Coin (Premium/Gold-এ ৫০% ছাড়), কেনার আগে Preview শোনা যাবে।

**v7.1:** 🏆 Achievement-এ আরও অনেক Badge — এখন মোট **৮২টি Badge, ১০টি
Category** (আগে ৫৩টি, ৮টি)। নতুন দুটি Category: 🎯 Mission ও Reward
(Daily Mission ১০/৫০/১৫০, Weekly Challenge ৪/১২ বার, Login Reward ৩০ বার,
Spin Wheel ৩০ বার) আর 🛠️ Garage ও Collection (৩ ধরনের গাড়ি, ৫টি রং,
৩ ধরনের Horn, ৩টি Snake Skin, ৩টি X/O Theme, একসঙ্গে ৫,০০০ Coin)।
সঙ্গে Tic Tac Toe-তে ২৫০ জয়/টানা ৫ জয়/Champion ৩ বার, Snake-এ Score
২,০০০/দৈর্ঘ্য ৬০/মোট ১,৫০০ খাবার, Car Racing-এ মোট ৫০,০০০ মিটার/মোট
১,০০০ Coin/এক রেসে ১০,০০০ মিটার/১০০ Overtake, Points ২৫,০০,০০০,
Streak ৭৩০ দিন, Level ৭৫, মোট ৩,০০০ গেম, সব গেমে ১০০ বার করে ও ৩৬৫
দিন খেলার Badge। নতুন Badge আনলক হলেই আগের মতো Points বোনাস পাওয়া যাবে।


**v7.2:** 🛠️ Garage-এর উপরে আলাদা **🏎️ Car / 🐍 Snake / ❌⭕ Tic Tac Toe** ট্যাব — প্রতিটি ট্যাবের ভেতরে শুধু সেই গেমের Skin/Design/Theme/গাড়ির জিনিস থাকবে। কোনো গেমের Setup থেকে Garage খুললে সেই গেমের ট্যাবই প্রথমে খুলবে।

**v7.3:** 📯 সব Horn-এর শব্দ নতুন করে আসল Horn-এর মতো করা হয়েছে — আগের sine-ভিত্তিক শব্দ Organ/Beeper-এর মতো শোনাত। এখন প্রতিটি Horn আসল গাড়ির Dual-Tone (Classic ৪১০+৫০০ Hz), Diaphragm-এর Buzzy Reed Waveform, ১.৮–৩.৫ kHz Tone-Disc Overtone, Pitch Spin-Up, Beating/Roughness ও Air Noiseসহ তৈরি (`scripts/generate_horns.py`)। Truck/Train-এ গভীর Air Horn, Sports-এ Sharp Pair, Musical/Royal-এও একই আসল Horn Timbre।

**v7.4:** 📱 Developer Info পেজে **আমার অন্য App** Promotion — Serial অনুযায়ী My Strength Builder, My Step Counter, My Expense, My Social Tracker ও My GK Master (My Gaming App নিজে বাদ)। প্রতিটিতে Screenshot-style Dark-green Card-এ Rounded Logo, নাম, English line ও **Open Now** বোতাম; Card বা বোতামে চাপলেই GitHub `releases/latest/download` Link খুলে সর্বশেষ Version Download হবে, Link খুলতে না পারলে Toast আসবে। সব Theme-এ (Dark/Mid/Light/Royal/Ocean) Card-এর লেখা স্পষ্ট পড়া যাবে।

## v9.1 Cleanup + HUD fix
Removed unnecessary Season Pass, Daily Event, Mission Story, Clan, Friend Challenge, Update News, Profile Frame/Title, Voice Guide, Battery/Data Saver, Colourblind/Big Button and non-working Pro Settings toggles. Lucky Box stays. Core games, Garage, Career, Collection, Achievement and Premium/Gold stay. Landscape game screens now fit one screen so steering/Brake/Gas are not cut off; speedometer, pause, Nitro, minimap spacing and distant motorcycles are clearer.
