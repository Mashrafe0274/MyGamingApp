package com.mashrafe.mygamingapp;
import android.app.*;import android.database.Cursor;import android.content.*;import android.content.res.ColorStateList;import android.graphics.*;import android.graphics.drawable.*;
import android.media.*;import android.net.Uri;import android.os.*;import android.provider.*;
import android.text.*;import android.util.Base64;import android.view.*;import android.widget.*;
import org.json.*;
import java.io.*;import java.security.*;import java.text.SimpleDateFormat;import java.util.*;
import javax.crypto.*;import javax.crypto.spec.*;
public class MainActivity extends Activity{
 // palette (recomputed from theme+accent on every screen)
 int BG,CARD,CARD2,TEXT,MUTED,ACCENT,ONACCENT,LINE;
 static final int[] ACCENTS={0xFFD4AF37,0xFF10B981,0xFF38BDF8,0xFFFB7185,0xFFA78BFA,0xFFFB923C,0xFF00E5C7,0xFFFFD700,0xFFFF4D9D};
 static final int GOLD_ACCENT_FROM=6;
 static final String[] ACCENT_BN={"সোনালি Gold","সবুজ Emerald","আকাশি Sky","গোলাপি Rose","বেগুনি Violet","কমলা Orange","নিয়ন Teal ⭐","রয়্যাল Gold ⭐","হট Pink ⭐"};
 static final String[] ACCENT_EN={"Gold","Emerald","Sky","Rose","Violet","Orange","Neon Teal ⭐","Royal Gold ⭐","Hot Pink ⭐"};
 String tab="home",screen="home";Runnable backTo=null;
 Handler handler=new Handler(Looper.getMainLooper());
 boolean unlocked=false,updatePopupShown=false;
 ToneGenerator tone=null;
 // snake
 static final int GRID=20;LinkedList<Point> snake=new LinkedList<>();Point food=new Point(14,10);
 int sDir=1,sNextDir=1,sScore=0,sSpeed=1;boolean sRunning=false,sPaused=false,sOver=false,sRecorded=false;
 TextView snakeScoreTv;Button snakePauseBtn;View snakeBoard;
 static final int[] SNAKE_MS={230,165,115,75};
 Runnable snakeTick=new Runnable(){public void run(){if(!sRunning||sPaused||sOver)return;stepSnake();if(sRunning&&!sPaused&&!sOver)handler.postDelayed(this,SNAKE_MS[sSpeed]);}};
 // puzzle
 int pSize=3,pMoves=0,pSecs=0;int[] pTiles=new int[9];boolean pWon=false,pRecorded=false,pStarted=false;TextView puzzleInfoTv;GridLayout puzzleGrid;
 Runnable puzzleTick=new Runnable(){public void run(){if(pWon||!"puzzle".equals(screen))return;pSecs++;updatePuzzleInfo();handler.postDelayed(this,1000);}};
 // quiz
 List<QuizData.Q> qRound=new ArrayList<>();int qIdx=0,qScore=0,qCorrect=0,qTime=20;boolean qLife=false,qAnswered=false,qRecorded=false;
 TextView quizTimerTv;ProgressBar quizBar;Runnable quizTick=new Runnable(){public void run(){if(!"quiz".equals(screen)||qAnswered)return;qTime--;updateQuizTimer();if(qTime<=0){answerQuiz(-1,null);return;}handler.postDelayed(this,1000);}};
 // fruit catch
 static class FruitItem{float x,y,speed;String emoji;int points,kind;
  FruitItem(float x,float speed,String emoji,int points,int kind){this.x=x;this.y=-0.06f;this.speed=speed;this.emoji=emoji;this.points=points;this.kind=kind;}}
 List<FruitItem> fruitItems=new ArrayList<>();Random fruitRandom=new Random();
 int fSpeedLevel=0,fScore=0,fLives=3,fCombo=0,fBestCombo=0,fCaught=0,fMissed=0,fTimeMs=45000,fSpawnMs=0;
 float basketX=0.5f;boolean fRunning=false,fPaused=false,fOver=false,fRecorded=false;
 TextView fruitInfoTv;Button fruitPauseBtn;View fruitBoard;
 Runnable fruitTick=new Runnable(){public void run(){if(!fRunning||fPaused||fOver||!"fruit".equals(screen))return;
  stepFruit(50);if(fRunning&&!fPaused&&!fOver)handler.postDelayed(this,50);}};
 // ---------- basic helpers ----------
 SharedPreferences sp(){return Prefs.sp(this);}
 boolean bn(){return Prefs.bn(this);}
 String t(String b,String e){return bn()?b:e;}
 String num(Object v){return Prefs.num(this,String.valueOf(v));}
 int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
 float ts(float base){return base*sp().getFloat("text_scale",1f);}
 int accentTier(int idx){return idx==6?Gold.TIER_ACCENT_NEON:idx==7?Gold.TIER_ACCENT_ROYAL:idx==8?Gold.TIER_ACCENT_HOT:0;}
 void palette(){String th=Prefs.theme(this);int accIdx=Math.max(0,Math.min(ACCENTS.length-1,Prefs.accent(this)));if(!Gold.hasTier(this,accentTier(accIdx)))accIdx=0;ACCENT=ACCENTS[accIdx];
  ONACCENT=(ACCENT==0xFFD4AF37||ACCENT==0xFF38BDF8||ACCENT==0xFFFB923C)?0xFF1A1405:0xFFFFFFFF;
  if("royal".equals(th)&&Gold.hasTier(this,Gold.TIER_THEME_ROYAL)){BG=0xFF1B0B2E;CARD=0xFF2E1450;CARD2=0xFF3E1D6B;TEXT=0xFFFFF6E0;MUTED=0xFFD8C7F0;LINE=0xFF5B348F;}
  else if("ocean".equals(th)&&Gold.hasTier(this,Gold.TIER_THEME_OCEAN)){BG=0xFF02182B;CARD=0xFF07304D;CARD2=0xFF0B4568;TEXT=0xFFEAF7FF;MUTED=0xFFAFD3E8;LINE=0xFF145A85;}
  else if("light".equals(th)){BG=0xFFF2F6EE;CARD=0xFFFFFFFF;CARD2=0xFFE7EFE0;TEXT=0xFF123524;MUTED=0xFF5C6B5A;LINE=0xFFD5DFCC;}
  else if("mid".equals(th)){BG=0xFF0B3D2A;CARD=0xFF12573B;CARD2=0xFF17684A;TEXT=0xFFFFFFFF;MUTED=0xFFCFE3D2;LINE=0xFF1E7A55;}
  else{BG=0xFF02140C;CARD=0xFF07301E;CARD2=0xFF0B4229;TEXT=0xFFFFF8E7;MUTED=0xFFC9BFA3;LINE=0xFF14532F;}
 }
 GradientDrawable bg(int color,float radius,int stroke,int strokeColor){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));if(stroke>0)g.setStroke(dp(stroke),strokeColor);return g;}
 int shade(int color,float f){int r=(int)(Color.red(color)*f),g=(int)(Color.green(color)*f),b=(int)(Color.blue(color)*f);return Color.rgb(Math.min(255,r),Math.min(255,g),Math.min(255,b));}
 int blend(int a,int b,float t){return Color.rgb((int)(Color.red(a)+(Color.red(b)-Color.red(a))*t),(int)(Color.green(a)+(Color.green(b)-Color.green(a))*t),(int)(Color.blue(a)+(Color.blue(b)-Color.blue(a))*t));}
 GradientDrawable modernGrad(int c1,int c2,float radius,int stroke,int strokeColor){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{c1,c2});g.setCornerRadius(dp(radius));if(stroke>0)g.setStroke(dp(stroke),strokeColor);return g;}
 Drawable ripple(Drawable content,int rippleColor){return new RippleDrawable(ColorStateList.valueOf(rippleColor),content,null);}
 TextView chip(String text,int color){TextView v=tv(text,12,color,true);v.setGravity(Gravity.CENTER);v.setPadding(dp(10),dp(6),dp(10),dp(6));v.setBackground(bg(blend(CARD2,color,0.18f),999,1,blend(LINE,color,0.45f)));return v;}
 TextView tv(String s,float size,int color,boolean bold){TextView v=new TextView(this);v.setText(s);v.setTextSize(ts(size));v.setTextColor(color);if(bold)v.setTypeface(Typeface.DEFAULT_BOLD);v.setLineSpacing(dp(2),1f);return v;}
 TextView tv(String s,float size,int color){return tv(s,size,color,false);}
 Button btn(String s,boolean primary){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(ts(15));b.setTypeface(Typeface.DEFAULT_BOLD);
  b.setTextColor(primary?ONACCENT:TEXT);b.setStateListAnimator(null);b.setElevation(dp(primary?5:2));
  Drawable base=primary?modernGrad(blend(ACCENT,0xFFFFFFFF,0.16f),shade(ACCENT,0.82f),999,1,blend(ACCENT,0xFFFFFFFF,0.35f))
   :modernGrad(blend(CARD2,0xFFFFFFFF,0.05f),CARD,999,1,LINE);
  b.setBackground(ripple(base,primary?0x55FFFFFF:blend(ACCENT,0x00000000,0.55f)));
  b.setPadding(dp(16),dp(10),dp(16),dp(10));b.setMinHeight(dp(50));return b;}
 LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 LinearLayout card(){LinearLayout l=col();l.setBackground(modernGrad(blend(CARD,0xFFFFFFFF,0.045f),CARD,24,1,LINE));l.setElevation(dp(4));l.setPadding(dp(18),dp(16),dp(18),dp(16));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(14));l.setLayoutParams(p);return l;}
 void addGap(LinearLayout l,int h){View v=new View(this);v.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(h)));l.addView(v);}
 LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
 LinearLayout.LayoutParams weight(){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1f);return p;}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 void beep(boolean good){if(!sp().getBoolean("sound",true))return;try{if(tone==null)tone=new ToneGenerator(AudioManager.STREAM_MUSIC,70);
  tone.startTone(good?ToneGenerator.TONE_PROP_ACK:ToneGenerator.TONE_PROP_NACK,140);}catch(Exception ignored){}}
 void vibrate(long ms){if(!sp().getBoolean("vibration",true))return;try{Vibrator v=(Vibrator)getSystemService(VIBRATOR_SERVICE);
  if(v!=null)v.vibrate(VibrationEffect.createOneShot(ms,VibrationEffect.DEFAULT_AMPLITUDE));}catch(Exception ignored){}}
 void feedback(boolean good){beep(good);vibrate(good?35:90);}
 EditText input(String hint,boolean password,boolean numeric){EditText e=new EditText(this);e.setHint(hint);e.setHintTextColor(MUTED);e.setTextColor(TEXT);
  e.setTextSize(ts(17));e.setBackground(modernGrad(CARD2,CARD,18,1,LINE));e.setPadding(dp(16),dp(14),dp(16),dp(14));e.setSingleLine(!hint.contains("\n"));
  if(password)e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
  else if(numeric)e.setInputType(InputType.TYPE_CLASS_NUMBER);
  else e.setInputType(InputType.TYPE_CLASS_TEXT);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(10));e.setLayoutParams(p);return e;}
 Switch switchRow(LinearLayout parent,String title,String sub,boolean val,java.util.function.Consumer<Boolean> cb){
  LinearLayout r=row();LinearLayout texts=col();texts.setLayoutParams(weight());
  texts.addView(tv(title,16,TEXT,true));if(sub!=null&&!sub.isEmpty())texts.addView(tv(sub,13,MUTED));
  Switch sw=new Switch(this);sw.setChecked(val);sw.setOnCheckedChangeListener((b,checked)->cb.accept(checked));
  r.addView(texts);r.addView(sw);parent.addView(r);addGap(parent,8);return sw;}
 LinearLayout menuRow(LinearLayout parent,String icon,String title,String sub,Runnable act){
  LinearLayout r=row();r.setBackground(ripple(modernGrad(blend(CARD,0xFFFFFFFF,0.04f),CARD,20,1,LINE),blend(ACCENT,0x00000000,0.5f)));r.setElevation(dp(3));r.setPadding(dp(14),dp(13),dp(14),dp(13));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(10));r.setLayoutParams(p);
  TextView ic=tv(icon,20,ONACCENT,true);ic.setGravity(Gravity.CENTER);ic.setBackground(modernGrad(blend(ACCENT,0xFFFFFFFF,0.18f),shade(ACCENT,0.78f),15,0,0));
  ic.setLayoutParams(new LinearLayout.LayoutParams(dp(48),dp(48)));r.addView(ic);
  LinearLayout texts=col();texts.setLayoutParams(weight());texts.setPadding(dp(12),0,dp(6),0);
  texts.addView(tv(title,16,TEXT,true));TextView subTv=tv(sub==null?"":sub,13,MUTED);texts.addView(subTv);r.setTag(subTv);
  r.addView(texts);r.addView(tv("›",24,MUTED,true));
  // The whole row must receive the tap. Children are labels only; without this,
  // some devices/large text settings can leave the row looking unresponsive.
  for(int i=0;i<r.getChildCount();i++){View child=r.getChildAt(i);child.setClickable(false);child.setFocusable(false);}
  texts.setClickable(false);texts.setFocusable(false);
  r.setClickable(true);r.setFocusable(true);r.setContentDescription(title);
  r.setOnClickListener(v->{feedback(true);act.run();});parent.addView(r);return r;}
 TextView section(LinearLayout parent,String s){LinearLayout r=row();View bar=new View(this);bar.setBackground(bg(ACCENT,999,0,0));bar.setLayoutParams(new LinearLayout.LayoutParams(dp(4),dp(22)));r.addView(bar);
  TextView v=tv(s,18,TEXT,true);v.setPadding(dp(9),dp(8),0,dp(10));r.addView(v);parent.addView(r);return v;}
 void alert(String title,String msg){new AlertDialog.Builder(this,dlgTheme()).setTitle(title).setMessage(msg)
  .setPositiveButton(t("ঠিক আছে","OK"),null).show();}
 int dlgTheme(){return "light".equals(Prefs.theme(this))?R.style.DialogProLight:R.style.DialogPro;}
 void confirm(String title,String msg,Runnable yes){new AlertDialog.Builder(this,dlgTheme()).setTitle(title).setMessage(msg)
  .setPositiveButton(t("হ্যাঁ","Yes"),(d,w)->yes.run()).setNegativeButton(t("না","No"),null).show();}
 GradientDrawable grad(int c1,int c2,float radius){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{c1,c2});g.setCornerRadius(dp(radius));return g;}
 int accentIdx(){return Math.max(0,Math.min(ACCENTS.length-1,Prefs.accent(this)));}
 boolean isGold(){return Gold.isGold(this);}
 boolean hasTier(int min){return Gold.hasTier(this,min);}
 int goldTier(){return Gold.tier(this);}
 boolean quizHardActive(){return qHard&&hasTier(Gold.TIER_QUIZ_HARD);}
 String tierDurationLabel(int tier){switch(tier){case 1:return t("১ মাস","1 month");
  case 2:return t("৩ মাস","3 months");case 3:return t("৬ মাস","6 months");
  case 4:return t("১ বছর","1 year");default:return t("Lifetime (আজীবন)","Lifetime");}}
 String goldStatusLine(){if(!isGold())return "";
  if(goldTier()>=5)return t("⭐ Lifetime (আজীবন) চালু আছে","⭐ Lifetime active");
  return t("⭐ ","⭐ ")+tierDurationLabel(goldTier())+t(" • বাকি "," • ")+num(Math.max(0,Gold.remainingDays(this)))+t(" দিন"," days left");}
 // ---------- Premium/Gold vs Normal/Free: two columns side by side ----------
 // Used wherever features/benefits are described: All Features page, Gold
 // page, Gold benefits dialog, Welcome Intro and the Home Gold card.
 // Each row is {icon, goldTitle, goldDesc, freeTitle, freeDesc}, already
 // localised. Text always wraps (never single-line/ellipsised) and colours
 // come from the current palette, so Dark/Mid/Light (+Gold themes) all stay
 // readable. Icons are inline with the title, never oversized.
 String[][] featureCompareRows(boolean compact){
  if(compact)return new String[][]{
   {"🧠",t("Extra Quiz প্রশ্ন","Extra quiz questions"),t("Extra Category + আরও ","Extra categories + ")+num(GoldQuizData.ALL.size())+t("টি প্রশ্ন"," more questions"),
    t("সাধারণ Quiz","Normal quiz"),num(QuizData.ALL.size())+t("টি বাংলা সাধারণ জ্ঞান প্রশ্ন"," Bangla GK questions")},
   {"🔥",t("Hard Level","Hard levels"),t("৩ মাস থেকে Snake Extreme ও Fruit Catch Turbo; ৬ মাস থেকে Quiz Hard (দ্বিগুণ Points)","From 3 months: Snake Extreme & Fruit Catch Turbo; from 6 months: Quiz Hard (double points)"),
    t("সাধারণ Level","Normal levels"),t("Quiz Normal, Fruit Catch সাধারণ/দ্রুত, Snake ধীর/সাধারণ/দ্রুত","Quiz Normal, Fruit Catch Normal/Fast, Snake Slow/Normal/Fast")},
   {"🆘",t("Unlimited Hint ও Lifeline","Unlimited hints & lifelines"),t("১ মাস থেকে Puzzle-এ যত খুশি Hint; ৩ মাস থেকে প্রতি প্রশ্নে 50/50","From 1 month: unlimited Puzzle hints; from 3 months: 50/50 on every question"),
    t("সীমিত Hint ও Lifeline","Limited hints & lifeline"),t("প্রতি রাউন্ডে ১ বার 50/50, Puzzle-এ দিনে ৩টি Hint","One 50/50 per round, 3 Puzzle hints a day")},
   {"🎨",t("Gold Theme ও Accent","Gold themes & accents"),t("৬ মাসে Neon Accent, ১ বছরে Royal Purple Theme + Royal Gold Accent, Lifetime-এ Ocean Theme + Hot Pink Accent","6 months: Neon accent; 1 year: Royal Purple theme + Royal Gold accent; Lifetime: Ocean theme + Hot Pink accent"),
    t("সাধারণ Theme ও Accent","Normal themes & accents"),t("Dark, Mid, Light + ৬টি Accent Color","Dark, Mid, Light + 6 accent colours")},
   {"👑",t("Exclusive Gold Badge","Exclusive Gold badges"),t("Gold Member Badge (১ মাস থেকে) + Lifetime Badge (শুধু Lifetime-এ)","Gold Member badge (from 1 month) + Lifetime badge (Lifetime only)"),
    t("সাধারণ Badge ও Points","Normal badges & points"),t("Points, Level, Streak, Stats ও সাধারণ Badge","Points, levels, streak, stats & normal badges")},
   {"🚫",t("Ad-free + সব Normal সুবিধা","Ad-free + all Normal features"),t("Normal-এর সবকিছুসহ, কোনো Ads নেই","Everything in Normal included, no ads"),
    t("Ad-free, সব Offline","Ad-free, all offline"),t("৪টি গেমই Offline, কোনো Ads নেই","All 4 games offline, no ads")}};
  return new String[][]{
   {"🧠",t("Extra Quiz Category ও প্রশ্ন","Extra quiz categories & questions"),
    t("১ মাস থেকেই: প্রযুক্তি, কঠিন বিজ্ঞান, বিশ্ব ভূগোল, সাহিত্য — আরও ","From 1 month: technology, hard science, geography, literature — ")+num(GoldQuizData.ALL.size())+t("টি প্রশ্ন"," extra questions"),
    t("সাধারণ Quiz","Normal quiz"),
    t("মোট ","")+num(QuizData.ALL.size())+t("টি বাংলা সাধারণ জ্ঞান প্রশ্ন, রাউন্ডে ৫–৩০টি প্রশ্ন বাছাই, Category, Timer, Result"," Bangla GK questions, choose 5–30 questions per round, categories, timer, results")},
   {"🔥",t("Hard Level","Hard levels"),
    t("৩ মাস থেকে Snake Extreme Speed ও Fruit Catch Turbo; ৬ মাস থেকে Quiz Hard Mode (প্রশ্নে ১০ সেকেন্ড, দ্বিগুণ Points)","From 3 months: Snake Extreme speed & Fruit Catch Turbo; from 6 months: Quiz Hard Mode (10 sec/question, double points)"),
    t("সাধারণ Level","Normal levels"),
    t("Quiz Normal (প্রশ্নে ২০ সেকেন্ড), Fruit Catch সাধারণ/দ্রুত, Snake ধীর/সাধারণ/দ্রুত Speed","Quiz Normal (20 sec/question), Fruit Catch Normal/Fast, Snake Slow/Normal/Fast speeds")},
   {"🆘",t("Unlimited Hint ও Lifeline","Unlimited hints & lifelines"),
    t("১ মাস থেকে Puzzle-এ যত খুশি Hint; ৩ মাস থেকে Quiz-এ প্রতিটি প্রশ্নে 50/50 Lifeline","From 1 month: unlimited Puzzle hints; from 3 months: 50/50 lifeline on every quiz question"),
    t("সীমিত Hint ও Lifeline","Limited hints & lifeline"),
    t("Quiz-এ প্রতি রাউন্ডে ১ বার 50/50 Lifeline, Puzzle-এ দিনে ৩টি Hint","One 50/50 lifeline per quiz round, 3 Puzzle hints a day")},
   {"🐍",t("Snake ও Puzzle — সব সুবিধা","Snake & Puzzle — everything"),
    t("Normal-এর সবকিছু + Unlimited Puzzle Hint (১ মাস থেকে) ও Snake Extreme Speed (৩ মাস থেকে)","Everything in Normal + unlimited Puzzle hints (from 1 month) & Snake Extreme speed (from 3 months)"),
    t("Snake ও Puzzle","Snake & Puzzle"),
    t("Snake: Swipe + বোতাম, Pause/Resume, High Score, Game Over। Puzzle: 3×3 ও 4×4, Move Count, Timer, সেরা সময়","Snake: swipe + buttons, pause/resume, high score, game over. Puzzle: 3×3 & 4×4, move count, timer, best time")},
   {"🍎",t("Fruit Catch — সব Speed","Fruit Catch — all speeds"),
    t("Normal-এর সবকিছু + Turbo Speed (৩ মাস থেকে), বেশি ফল ও বেশি Points-এর সুযোগ","Everything in Normal + Turbo speed (from 3 months), more fruit and more points to earn"),
    t("Fruit Catch (ফল ধরুন)","Fruit Catch"),
    t("ঝুড়ি সরিয়ে পড়ন্ত ফল ধরুন, ⭐ ধরলে বোনাস, 💣 এড়িয়ে চলুন — ৪৫ সেকেন্ড, ৩টি জীবন, Combo বোনাস","Move the basket to catch falling fruit, grab ⭐ for bonus, dodge 💣 — 45 seconds, 3 lives, combo bonus")},
   {"⭐",t("Points, Level, Streak ও Stats","Points, levels, streak & stats"),
    t("Normal-এর সবকিছু + Quiz Hard-এ দ্বিগুণ Points (৬ মাস থেকে)","Everything in Normal + double points in Quiz Hard (from 6 months)"),
    t("Points, Level, Streak ও Stats","Points, levels, streak & stats"),
    t("মোট Points-এর পাশাপাশি প্রতিটি গেমের আলাদা Points, Player Level ও Title, Progress Bar, প্রতিদিনের Streak, সেরা Score-এর Graph, গেম অনুযায়ী হিসাব, সাম্প্রতিক খেলা","Total points plus separate points for every game, player level & titles, progress bar, daily streak, best-score graph, per-game stats, recent games")},
   {"🏆",t("Exclusive Gold Badge","Exclusive Gold badges"),
    t("Gold Member ও Gold Quiz Badge (১ মাস থেকে) + Lifetime Badge (শুধু Lifetime-এ)","Gold Member & Gold Quiz badges (from 1 month) + Lifetime badge (Lifetime only)"),
    t("সাধারণ Badges","Normal badges"),
    t("Achievements/Badges খেলে খেলে আনলক করুন","Unlock achievements/badges by playing")},
   {"🎨",t("Gold Theme ও Accent","Gold themes & accents"),
    t("৬ মাসে Neon Teal Accent; ১ বছরে Royal Purple Theme + Royal Gold Accent; Lifetime-এ Ocean Theme + Hot Pink Accent; Text Size সব মেয়াদে","6 months: Neon Teal accent; 1 year: Royal Purple theme + Royal Gold accent; Lifetime: Ocean theme + Hot Pink accent; text size in every duration"),
    t("সাধারণ Theme ও Accent","Normal themes & accents"),
    t("Dark/Mid/Light Theme + ৬টি Accent Color, Text Size — পুরো App বদলায়","Dark/Mid/Light themes + 6 accent colours, text size — whole app changes")},
   {"👑",t("Gold Membership","Gold membership"),
    t("Premium — Code সম্পূর্ণ ফ্রি, কোনো টাকা নয়, Admin-এর লাভ নেই। মেয়াদ: ১/৩/৬ মাস, ১ বছর বা Lifetime — মেয়াদ যত বেশি, Feature তত বেশি (আগের সবসহ); Username দিয়ে Email-এ Code, বাকি দিন দেখা যায়","Premium — code completely free, no money, no admin profit. Durations: 1/3/6 months, 1 year or Lifetime — longer duration unlocks more features (cumulative); code by email with username, days left shown"),
    t("Code ছাড়াই চলবে","Works without any code"),
    t("Normal/Free Feature ব্যবহারে কোনো Code বা টাকা লাগবে না","No code or money needed for Normal/Free features")},
   {"👤",t("Profile, ভাষা ও Sound","Profile, language & sound"),
    t("Normal-এর সবকিছুই Gold-এও আছে","Everything in Normal is in Gold too"),
    t("Profile, ভাষা ও Sound","Profile, language & sound"),
    t("Member Card (চাপ দিলে গেম অনুযায়ী Points), নাম, Bio, Gallery ছবি — খালি থাকলে লুকানো থাকে; এক পেজে Edit, এক Save; বাংলা/English; Sound ও Vibration-এর আলাদা Toggle","Member Card (tap for points by game), name, bio, gallery photo — empty fields stay hidden; one-page edit, one save; Bangla/English; separate sound & vibration toggles")},
   {"🔒",t("Lock, Backup ও Update","Lock, backup & updates"),
    t("Normal-এর সবকিছুই Gold-এও আছে","Everything in Normal is in Gold too"),
    t("Lock, Backup ও Update","Lock, backup & updates"),
    t("Password/PIN App Lock, Auto-Lock, ভুল চেষ্টায় Lockout, PBKDF2 Hash; Backup Export/Import JSON + Auto Backup Folder; Notification; GitHub থেকে App-এর ভেতরে Update Download ও যাচাই করে Install, \"What Is New\" Popup","Password/PIN app lock, auto-lock, wrong-attempt lockout, PBKDF2 hash; backup export/import JSON + auto-backup folder; notifications; in-app GitHub update download, verified install, \"What Is New\" popup")},
   {"🎉",t("Graphics, Offline ও Ad-free","Graphics, offline & ad-free"),
    t("Normal-এর সবকিছুই Gold-এও আছে, কোনো Ads নেই","Everything in Normal is in Gold too, no ads"),
    t("Graphics, Offline ও Ad-free","Graphics, offline & ad-free"),
    t("রঙিন Gradient Game Card, Confetti Celebration, Animated Score, সোনালি Badge; সব গেম Offline, Internet শুধু Update-এর জন্য; কোনো Ads নেই","Colourful gradient cards, confetti, animated scores, shiny gold badges; all games offline, internet only for updates; no ads")}};
 }
 LinearLayout compareCell(String icon,String title,String desc,boolean gold,boolean compact){
  LinearLayout cell=col();cell.setPadding(dp(compact?9:11),dp(compact?8:10),dp(compact?9:11),dp(compact?8:10));
  cell.setBackground(gold?modernGrad(blend(CARD,0xFFD4AF37,0.20f),blend(CARD,0xFFD4AF37,0.10f),14,1,blend(LINE,0xFFD4AF37,0.55f))
                          :modernGrad(blend(CARD2,0xFFFFFFFF,0.04f),CARD2,14,1,LINE));
  TextView head=tv(icon+" "+title,compact?13:14,TEXT,true);head.setSingleLine(false);cell.addView(head);
  TextView body=tv(desc,compact?12:12.5f,MUTED);body.setSingleLine(false);cell.addView(body);
  cell.setLayoutParams(new LinearLayout.LayoutParams(0,-1,1f));return cell;}
 LinearLayout featureComparison(boolean compact){
  LinearLayout box=col();box.setPadding(dp(compact?10:12),dp(compact?10:12),dp(compact?10:12),dp(compact?10:12));
  box.setBackground(modernGrad(blend(CARD,0xFFFFFFFF,0.045f),CARD,20,1,LINE));box.setElevation(dp(3));
  LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);bp.setMargins(0,0,0,dp(14));box.setLayoutParams(bp);
  // column headers: Premium/Gold | Normal/Free
  LinearLayout head=row();head.setGravity(Gravity.TOP);head.setBaselineAligned(false);
  LinearLayout goldHead=col();goldHead.setGravity(Gravity.CENTER_HORIZONTAL);
  goldHead.setPadding(dp(8),dp(9),dp(8),dp(9));goldHead.setBackground(grad(0xFF8A6508,0xFFFFD700,14));
  TextView gh=tv(t("👑 Premium / Gold","👑 Premium / Gold"),compact?14:15,0xFF1A1405,true);
  gh.setGravity(Gravity.CENTER);gh.setSingleLine(false);goldHead.addView(gh);
  TextView gs=tv(t("সব সুবিধা","All benefits"),11,0xFF3A2E05,true);
  gs.setGravity(Gravity.CENTER);gs.setSingleLine(false);goldHead.addView(gs);
  goldHead.setLayoutParams(new LinearLayout.LayoutParams(0,-1,1f));head.addView(goldHead);
  View hg=new View(this);hg.setLayoutParams(new LinearLayout.LayoutParams(dp(8),1));head.addView(hg);
  LinearLayout freeHead=col();freeHead.setGravity(Gravity.CENTER_HORIZONTAL);
  freeHead.setPadding(dp(8),dp(9),dp(8),dp(9));freeHead.setBackground(bg(CARD2,14,1,LINE));
  TextView fh=tv(t("🆓 Normal / Free","🆓 Normal / Free"),compact?14:15,TEXT,true);
  fh.setGravity(Gravity.CENTER);fh.setSingleLine(false);freeHead.addView(fh);
  TextView fs=tv(t("সবার জন্য","For everyone"),11,MUTED,true);
  fs.setGravity(Gravity.CENTER);fs.setSingleLine(false);freeHead.addView(fs);
  freeHead.setLayoutParams(new LinearLayout.LayoutParams(0,-1,1f));head.addView(freeHead);
  box.addView(head);
  String[][] rows=featureCompareRows(compact);
  for(int i=0;i<rows.length;i++){String[] r=rows[i];
   View line=new View(this);line.setBackgroundColor(LINE);
   LinearLayout.LayoutParams lp2=new LinearLayout.LayoutParams(-1,Math.max(1,dp(1)));
   lp2.setMargins(0,dp(compact?8:10),0,dp(compact?8:10));line.setLayoutParams(lp2);box.addView(line);
   LinearLayout rowL=row();rowL.setGravity(Gravity.TOP);rowL.setBaselineAligned(false);
   rowL.addView(compareCell(r[0],r[1],r[2],true,compact));
   View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(8),1));rowL.addView(g);
   rowL.addView(compareCell(r[0],r[3],r[4],false,compact));
   box.addView(rowL);}
  return box;}
 void goldGate(String featureBn,String featureEn){goldGate(featureBn,featureEn,1);}
 void goldGate(String featureBn,String featureEn,int minTier){
  LinearLayout content=col();content.setPadding(dp(20),dp(14),dp(20),dp(4));
  String needBn=isGold()?" — আপনার বর্তমান "+tierDurationLabel(goldTier())+" মেয়াদে এটি নেই। এটি "+tierDurationLabel(minTier)+" বা তার বেশি মেয়াদের Gold-এর জন্য।"
   :" — এটি "+tierDurationLabel(minTier)+" বা তার বেশি মেয়াদের Gold Member-দের জন্য।";
  String needEn=isGold()?" — not in your current "+tierDurationLabel(goldTier())+" membership. It needs "+tierDurationLabel(minTier)+" or longer Gold."
   :" — for Gold Members with "+tierDurationLabel(minTier)+" or longer membership.";
  TextView lead=tv(t(featureBn+needBn,featureEn+needEn),15,TEXT,true);
  lead.setSingleLine(false);content.addView(lead);addGap(content,10);
  content.addView(featureComparison(true));
  TextView freeNote=tv(t("Gold Code সম্পূর্ণ ফ্রি — কোনো টাকা লাগবে না, Admin-এর কোনো লাভ নেই। Username দিয়ে Email-এ Code চাইলেই পাবেন।",
   "The Gold code is completely free — no money, admin makes no profit. Request by email with your username."),14,ACCENT,true);
  freeNote.setSingleLine(false);content.addView(freeNote);
  ScrollView sv=new ScrollView(this);sv.addView(content);
  new AlertDialog.Builder(this,dlgTheme())
  .setTitle(t("⭐ Gold Member Feature","⭐ Gold Member Feature"))
  .setView(sv)
  .setPositiveButton(t("⭐ Gold Member পেজ","⭐ Gold Member Page"),(d,w)->showGold())
  .setNegativeButton(t("পরে","Later"),null).show();}
 void celebrate(String title,String msg,Runnable again){
  LinearLayout box=col();box.setPadding(dp(8),0,dp(8),0);
  box.addView(new Views.Confetti(this));
  TextView m=tv(msg,16,TEXT);m.setGravity(Gravity.CENTER);box.addView(m);
  new AlertDialog.Builder(this,dlgTheme()).setTitle(title).setView(box)
   .setPositiveButton(t("আবার খেলুন","Play Again"),(d,w)->again.run())
   .setNegativeButton(t("হোম","Home"),(d,w)->showHome()).setCancelable(false).show();}
 void animateCount(TextView tvv,int target,String prefix){
  android.animation.ValueAnimator va=android.animation.ValueAnimator.ofInt(0,target);
  va.setDuration(800);va.addUpdateListener(a->tvv.setText(prefix+num((int)a.getAnimatedValue())));va.start();}
 void pressAnim(View v){v.setOnTouchListener((view,e)->{if(e.getAction()==MotionEvent.ACTION_DOWN)view.animate().scaleX(0.97f).scaleY(0.97f).setDuration(90).start();
  else if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL)view.animate().scaleX(1f).scaleY(1f).setDuration(120).start();return false;});}
 // ---------- scores / level / streak ----------
 int totalPoints(){return sp().getInt("total_points",0);}
 static final String[] POINT_GAMES={"snake","puzzle","quiz","fruit"};
 /** One-time split of the old combined total into per-game points.
     Points always equalled the recorded score, so recent history
     (kept for the last 50 games) gives the exact split for normal
     use; anything older than that stays as clearly-labelled legacy
     points instead of being guessed into a game. */
 void ensurePerGamePoints(){
  if(sp().getBoolean("points_split_v1",false)){
   if(!sp().getBoolean("fruit_points_migration_v1",false)){
    int old=sp().getInt("points_number",0)+sp().getInt("points_math",0);
    sp().edit().putInt("points_legacy",sp().getInt("points_legacy",0)+old)
     .putInt("points_number",0).putInt("points_math",0)
     .putBoolean("fruit_points_migration_v1",true).apply();}
   return;}
  SharedPreferences.Editor e=sp().edit();
  Map<String,Integer> sums=new HashMap<>();int histSum=0;
  String hist=sp().getString("history","");
  if(!hist.isEmpty())for(String part:hist.split(";")){String[] f=part.split(":");
   if(f.length<2)continue;int sc;try{sc=Integer.parseInt(f[1]);}catch(Exception ex){continue;}
   if(sc<0)continue;boolean known=false;for(String g:POINT_GAMES)if(g.equals(f[0]))known=true;
   if(!known)continue;sums.put(f[0],sums.getOrDefault(f[0],0)+sc);histSum+=sc;}
  for(String g:POINT_GAMES)if(!sp().contains("points_"+g))e.putInt("points_"+g,sums.getOrDefault(g,0));
  int allocated=0;for(String g:POINT_GAMES)allocated+=sp().contains("points_"+g)?sp().getInt("points_"+g,0):sums.getOrDefault(g,0);
  if(!sp().contains("points_legacy"))e.putInt("points_legacy",Math.max(0,totalPoints()-allocated));
  e.putBoolean("points_split_v1",true).putBoolean("fruit_points_migration_v1",true);e.apply();}
 int gamePoints(String game){ensurePerGamePoints();return sp().getInt("points_"+game,0);}
 int legacyPoints(){ensurePerGamePoints();return sp().getInt("points_legacy",0);}
 int level(){return 1+totalPoints()/500;}
 int levelProgressPct(){return (totalPoints()%500)*100/500;}
 String levelTitle(){int l=level();if(l>=10)return t("কিংবদন্তি","Legend");if(l>=7)return t("মাস্টার","Master");if(l>=5)return t("চ্যাম্পিয়ন","Champion");if(l>=3)return t("প্রো খেলোয়াড়","Pro Player");if(l>=2)return t("উদীয়মান তারকা","Rising Star");return t("নতুন খেলোয়াড়","New Player");}
 void touchStreak(){String today=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());
  String last=sp().getString("streak_last","");if(today.equals(last))return;
  Calendar c=Calendar.getInstance();c.add(Calendar.DAY_OF_YEAR,-1);
  String yest=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(c.getTime());
  int streak=yest.equals(last)?sp().getInt("streak",0)+1:1;
  sp().edit().putString("streak_last",today).putInt("streak",streak)
   .putInt("best_streak",Math.max(streak,sp().getInt("best_streak",0))).apply();}
 /** Record a finished game: points added to total, best score kept, history appended. */
 void recordGame(String game,int score,int points){
  ensurePerGamePoints();
  SharedPreferences.Editor e=sp().edit();
  e.putInt("total_points",totalPoints()+Math.max(0,points));
  e.putInt("points_"+game,sp().getInt("points_"+game,0)+Math.max(0,points));
  e.putInt("played_"+game,sp().getInt("played_"+game,0)+1);
  if(score>sp().getInt("best_"+game,0))e.putInt("best_"+game,score);
  String hist=sp().getString("history","");String entry=game+":"+score+":"+System.currentTimeMillis();
  hist=hist.isEmpty()?entry:entry+";"+hist;
  String[] parts=hist.split(";");if(parts.length>50)hist=String.join(";",Arrays.copyOf(parts,50));
  e.putString("history",hist);e.apply();touchStreak();maybeAutoBackup();}
 int playedTotal(){int s=0;for(String g:new String[]{"snake","puzzle","quiz","fruit","number","math"})s+=sp().getInt("played_"+g,0);return s;}
 // ---------- lifecycle ----------
 protected void onCreate(Bundle b){super.onCreate(b);palette();Prefs.ensureChannels(this);Prefs.scheduleAll(this);
  getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  if(!sp().getBoolean("intro_done",false)){showIntro(0,false);return;}
  if(hasLock()){showLock();return;}
  unlocked=true;showHome();maybeUpdatePopup();backgroundUpdateCheck();}
 protected void onPause(){super.onPause();sp().edit().putLong("last_active",System.currentTimeMillis()).apply();
  if(sRunning&&!sOver){sPaused=true;handler.removeCallbacks(snakeTick);if(snakePauseBtn!=null)snakePauseBtn.setText(t("▶ চালিয়ে যান","▶ Resume"));}
  if(fRunning&&!fOver){fPaused=true;if(fruitPauseBtn!=null)fruitPauseBtn.setText(t("▶ চালিয়ে যান","▶ Resume"));}
  handler.removeCallbacks(quizTick);handler.removeCallbacks(puzzleTick);handler.removeCallbacks(fruitTick);}
 protected void onResume(){super.onResume();palette();
  if(unlocked&&hasLock()&&!"lock".equals(screen)){
   int mins=sp().getInt("auto_lock_min",0);
   if(mins>=0&&System.currentTimeMillis()-sp().getLong("last_active",0)>=mins*60000L){unlocked=false;showLock();return;}}
  // resume timers for the visible game
  if("puzzle".equals(screen)&&!pWon){handler.removeCallbacks(puzzleTick);handler.postDelayed(puzzleTick,1000);}
  if("quiz".equals(screen)&&!qAnswered&&qIdx<qRound.size()){handler.removeCallbacks(quizTick);handler.postDelayed(quizTick,1000);}
  if("fruit".equals(screen)&&fRunning&&!fPaused&&!fOver){handler.removeCallbacks(fruitTick);handler.postDelayed(fruitTick,50);}}
 public void onBackPressed(){if(backTo!=null&&!"home".equals(screen)){Runnable r=backTo;backTo=null;r.run();}
  else if(!"home".equals(screen)&&!"intro".equals(screen)&&!"lock".equals(screen))showHome();
  else super.onBackPressed();}
 void stopTimers(){handler.removeCallbacks(snakeTick);handler.removeCallbacks(puzzleTick);handler.removeCallbacks(quizTick);handler.removeCallbacks(fruitTick);sRunning=false;fRunning=false;}
 // ---------- scaffold ----------
 Bitmap cachedProfile=null;long cachedProfileMtime=-1;
 Bitmap profileBitmap(){try{File f=new File(getFilesDir(),"profile.jpg");
  if(!f.exists()){cachedProfile=null;return null;}
  if(cachedProfile==null||f.lastModified()!=cachedProfileMtime){
   BitmapFactory.Options o=new BitmapFactory.Options();o.inSampleSize=2;
   cachedProfile=BitmapFactory.decodeFile(f.getAbsolutePath(),o);cachedProfileMtime=f.lastModified();}
  return cachedProfile;}catch(Exception ignored){return null;}}
 ImageView avatarView(int sizeDp){ImageView iv=new ImageView(this);iv.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp),dp(sizeDp)));
  Bitmap bm=profileBitmap();
  if(bm!=null){iv.setImageBitmap(bm);iv.setScaleType(ImageView.ScaleType.CENTER_CROP);}
  else{iv.setImageResource(android.R.drawable.sym_def_app_icon);iv.setScaleType(ImageView.ScaleType.CENTER_INSIDE);iv.setPadding(dp(6),dp(6),dp(6),dp(6));}
  GradientDrawable oval=new GradientDrawable();oval.setShape(GradientDrawable.OVAL);oval.setColor(CARD2);oval.setStroke(dp(2),ACCENT);
  iv.setBackground(oval);iv.setClipToOutline(true);return iv;}
 void scaffold(LinearLayout content,String activeTab){
  palette();getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  LinearLayout root=col();root.setBackground(modernGrad(blend(BG,ACCENT,0.10f),BG,0,0,0));
  // top bar
  LinearLayout top=row();top.setPadding(dp(16),dp(12),dp(16),dp(8));
  Views.Logo logo=new Views.Logo(this,ACCENT);logo.setLayoutParams(new LinearLayout.LayoutParams(dp(46),dp(46)));
  logo.setOnClickListener(v->showHome());top.addView(logo);
  LinearLayout titles=col();titles.setLayoutParams(weight());titles.setPadding(dp(10),0,0,0);
  titles.addView(tv("My Gaming App",20,TEXT,true));
  titles.addView(tv(t("খেলুন, জিতুন, লেভেল বাড়ান","Play, win, level up"),12,MUTED));
  top.addView(titles);
  TextView pts=tv("⭐ "+num(totalPoints()),14,ACCENT,true);pts.setBackground(modernGrad(CARD2,CARD,999,1,LINE));pts.setElevation(dp(3));pts.setPadding(dp(12),dp(7),dp(12),dp(7));
  pts.setOnClickListener(v->showStats());top.addView(pts);
  View gap=new View(this);gap.setLayoutParams(new LinearLayout.LayoutParams(dp(8),1));top.addView(gap);
  ImageView av=avatarView(42);av.setOnClickListener(v->showProfile());top.addView(av);
  root.addView(top);
  ScrollView sv=new ScrollView(this);sv.setFillViewport(true);
  content.setPadding(dp(16),dp(8),dp(16),dp(20));sv.addView(content);
  sv.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1f));root.addView(sv);
  // bottom nav
  LinearLayout navWrap=col();navWrap.setPadding(dp(12),dp(4),dp(12),dp(12));
  LinearLayout nav=row();nav.setBackground(modernGrad(blend(CARD,0xFFFFFFFF,0.05f),CARD,26,1,LINE));nav.setElevation(dp(10));nav.setPadding(dp(6),dp(7),dp(6),dp(7));
  String[][] items={{"home","🏠",t("হোম","Home")},{"games","🎮",t("গেমস","Games")},{"stats","📊",t("পরিসংখ্যান","Stats")},{"profile","👤",t("প্রোফাইল","Profile")},{"settings","⚙️",t("সেটিংস","Settings")}};
  for(String[] it:items){LinearLayout cell=col();cell.setGravity(Gravity.CENTER);cell.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
   boolean active=it[0].equals(activeTab);
   TextView ic=tv(it[1],20,active?ACCENT:MUTED,true);ic.setGravity(Gravity.CENTER);cell.addView(ic);
   TextView lb=tv(it[2],11,active?ACCENT:MUTED,active);lb.setGravity(Gravity.CENTER);cell.addView(lb);
   if(active)cell.setBackground(modernGrad(blend(ACCENT,0xFFFFFFFF,0.14f),shade(ACCENT,0.82f),18,0,0));
   if(active){ic.setTextColor(ONACCENT);lb.setTextColor(ONACCENT);}
   cell.setPadding(0,dp(5),0,dp(5));
   cell.setOnClickListener(v->{if(it[0].equals(activeTab))return;stopTimers();
    switch(it[0]){case "home":showHome();break;case "games":showGames();break;case "stats":showStats();break;case "profile":showProfile();break;default:showSettings();}});
   nav.addView(cell);}
  navWrap.addView(nav);root.addView(navWrap);setContentView(root);root.setAlpha(0f);root.setTranslationY(dp(14));
  root.animate().alpha(1f).translationY(0).setDuration(240).start();}
 LinearLayout pageTitle(LinearLayout parent,String title,Runnable back){
  LinearLayout r=row();if(back!=null){Button bk=btn("←",false);bk.setMinWidth(dp(48));bk.setMinHeight(dp(48));bk.setLayoutParams(new LinearLayout.LayoutParams(dp(48),dp(48)));bk.setPadding(0,0,0,dp(2));bk.setTextSize(ts(22));bk.setOnClickListener(v->{stopTimers();back.run();});r.addView(bk);
   View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(10),1));r.addView(g);}
  TextView tvv=tv(title,24,TEXT,true);tvv.setLayoutParams(weight());r.addView(tvv);parent.addView(r);addGap(parent,14);return r;}
 // ---------- home / games ----------
 String gameName(String g){switch(g){case "snake":return "Snake";case "puzzle":return t("Puzzle (ধাঁধা)","Puzzle");case "quiz":return "Quiz";case "fruit":return t("Fruit Catch (ফল ধরুন)","Fruit Catch");case "number":case "math":return t("আগের গেম","Previous game");default:return g;}}
 LinearLayout gameCard(LinearLayout parent,String icon,String title,String desc,String best,Runnable play){
  LinearLayout c=card();LinearLayout r=row();
  int[] gc=icon.contains("🐍")?new int[]{0xFF047857,0xFF34D399}:icon.contains("🧩")?new int[]{0xFF6D28D9,0xFFC084FC}:icon.contains("🧠")?new int[]{0xFF0369A1,0xFF38BDF8}:new int[]{0xFFB45309,0xFFFBBF24};
  c.setBackground(ripple(modernGrad(blend(CARD,gc[0],0.28f),CARD,26,1,blend(LINE,gc[1],0.45f)),blend(gc[1],0x00000000,0.55f)));
  TextView ic=tv(icon,32,0xFFFFFFFF,true);ic.setGravity(Gravity.CENTER);
  ic.setBackground(modernGrad(gc[1],gc[0],20,1,blend(gc[1],0xFFFFFFFF,0.35f)));ic.setElevation(dp(5));
  ic.setLayoutParams(new LinearLayout.LayoutParams(dp(68),dp(68)));r.addView(ic);
  LinearLayout texts=col();texts.setLayoutParams(weight());texts.setPadding(dp(15),0,dp(8),0);
  texts.addView(tv(title,20,TEXT,true));texts.addView(tv(desc,13,MUTED));
  TextView bestTv=chip(best,gc[1]);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,-2);bp.setMargins(0,dp(7),0,0);bestTv.setLayoutParams(bp);texts.addView(bestTv);r.addView(texts);
  Button p=btn("▶",true);p.setTextSize(ts(20));p.setPadding(0,0,0,dp(2));p.setMinWidth(dp(54));p.setMinHeight(dp(54));
  p.setLayoutParams(new LinearLayout.LayoutParams(dp(54),dp(54)));p.setContentDescription(title+" "+t("খেলুন","Play"));
  p.setOnClickListener(v->{feedback(true);play.run();});r.addView(p);c.addView(r);
  c.setClickable(true);c.setFocusable(true);c.setContentDescription(title);
  c.setOnClickListener(v->{feedback(true);play.run();});pressAnim(c);parent.addView(c);return c;}
 void addGameCards(LinearLayout l){
  gameCard(l,"🐍","Snake",t("খাবার খেয়ে লম্বা হোন, দেয়ালে ধাক্কা খাবেন না! Swipe বা বোতাম দিয়ে চালান।","Eat, grow, don't crash! Swipe or use buttons."),
   "⭐ "+t("Snake Points: ","Snake points: ")+num(gamePoints("snake"))+"  •  "+t("সেরা Score: ","Best score: ")+num(sp().getInt("best_snake",0)),()->showSnake());
  gameCard(l,"🧩",t("Puzzle (স্লাইডিং ধাঁধা)","Sliding Puzzle"),t("টাইল সাজিয়ে ১, ২, ৩… ক্রম মেলান। 3×3 ও 4×4 দুটোই আছে।","Slide tiles into 1, 2, 3… order. 3×3 and 4×4."),
   "⭐ "+t("Puzzle Points: ","Puzzle points: ")+num(gamePoints("puzzle"))+(sp().getInt("best_puzzle_time3",0)>0?"  •  "+t("সেরা সময় (3×3): ","Best time (3×3): ")+num(sp().getInt("best_puzzle_time3",0))+t(" সেকেন্ড"," sec"):t("  •  এখনো খেলা হয়নি","  •  Not played yet")),()->showPuzzle());
  gameCard(l,"🧠","Quiz",t("বাংলা সাধারণ জ্ঞান — ","Bangla general knowledge — ")+num(QuizData.ALL.size())+t("টি প্রশ্ন, প্রতি প্রশ্নে Timer ও 50/50 Lifeline।"," questions, timer + 50/50 lifeline."),
   "⭐ "+t("Quiz Points: ","Quiz points: ")+num(gamePoints("quiz"))+"  •  "+t("সেরা Score: ","Best score: ")+num(sp().getInt("best_quiz",0)),()->showQuizStart());
  gameCard(l,"🍎",t("Fruit Catch (ফল ধরুন)","Fruit Catch"),t("ঝুড়ি সরিয়ে পড়ন্ত ফল ধরুন, ⭐ বোনাস নিন, 💣 এড়ান! ৪৫ সেকেন্ডের মজার খেলা।","Move the basket, catch falling fruit, grab ⭐, dodge 💣! 45 seconds of fun."),
   "⭐ "+t("Fruit Catch Points: ","Fruit Catch points: ")+num(gamePoints("fruit"))+"  •  "+t("সেরা Score: ","Best score: ")+num(sp().getInt("best_fruit",0)),()->showFruit());
 }
 void showHome(){stopTimers();screen="home";tab="home";backTo=null;palette();LinearLayout l=col();
  String name=sp().getString("profile_name","");
  l.addView(tv(name.isEmpty()?t("স্বাগতম! 👋","Welcome! 👋"):t("স্বাগতম, ","Welcome, ")+name+" 👋",22,TEXT,true));
  l.addView(tv(t("আজ কোন গেমটা খেলবেন? সব গেম Offline — Internet লাগবে না।","Which game today? All games work offline."),14,MUTED));addGap(l,12);
  // hero level card
  LinearLayout hero=card();hero.setBackground(bg(CARD2,20,2,ACCENT));
  LinearLayout hr=row();LinearLayout ht=col();ht.setLayoutParams(weight());
  ht.addView(tv(t("⭐ মোট Points","⭐ Total Points"),13,MUTED,true));
  TextView totalTv=tv(num(totalPoints()),32,ACCENT,true);ht.addView(totalTv);animateCount(totalTv,totalPoints(),"");
  ht.addView(tv(levelTitle(),14,TEXT,true));hr.addView(ht);
  LinearLayout ht2=col();ht2.setGravity(Gravity.END);
  TextView lv=tv(t("Level ","Level ")+num(level()),20,TEXT,true);lv.setGravity(Gravity.END);ht2.addView(lv);
  TextView st=tv("🔥 "+num(sp().getInt("streak",0))+t(" দিনের Streak","-day streak"),14,MUTED);st.setGravity(Gravity.END);ht2.addView(st);
  TextView pl=tv("🎮 "+num(playedTotal())+t("টি গেম খেলা হয়েছে"," games played"),13,MUTED);pl.setGravity(Gravity.END);ht2.addView(pl);
  hr.addView(ht2);hero.addView(hr);addGap(hero,10);
  ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(100);pb.setProgress(levelProgressPct());
  pb.getProgressDrawable().setColorFilter(ACCENT,PorterDuff.Mode.SRC_IN);hero.addView(pb);
  hero.addView(tv(t("পরের Level-এর জন্য আর ","")+num(500-(totalPoints()%500))+t(" Points লাগবে"," points to next level"),12,MUTED));
  addGap(hero,12);
  hero.addView(tv(t("🎮 গেম অনুযায়ী আলাদা Points","🎮 Points by game"),15,TEXT,true));addGap(hero,6);
  String[][] pointRows={{"🐍 Snake","snake"},{"🧩 Puzzle","puzzle"},{"🧠 Quiz","quiz"},
   {"🍎 "+t("Fruit Catch (ফল ধরুন)","Fruit Catch"),"fruit"}};
  for(String[] pr:pointRows){LinearLayout prow=row();prow.setPadding(dp(10),dp(7),dp(10),dp(7));
   prow.setBackground(bg(CARD,12,1,LINE));
   TextView pn=tv(pr[0],14,TEXT,true);pn.setLayoutParams(weight());prow.addView(pn);
   prow.addView(tv("⭐ "+num(gamePoints(pr[1]))+t(" Points"," points"),14,ACCENT,true));
   LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,-2);pp.setMargins(0,0,0,dp(6));
   prow.setLayoutParams(pp);hero.addView(prow);}
  if(legacyPoints()>0)hero.addView(tv(t("🕰 আগের জমানো Points (কোন গেমের তা পুরোনো হিসাব থেকে জানা যায়নি): ","🕰 Earlier points (game not recorded in old data): ")+num(legacyPoints()),12,MUTED));
  l.addView(hero);
  section(l,t("🎮 গেমস","🎮 Games"));addGameCards(l);
  LinearLayout goldCard=card();goldCard.setBackground(grad(0xFF8A6508,0xFFD4AF37,18));
  goldCard.addView(tv(isGold()?t("👑 আপনি Gold Member ⭐","👑 You are a Gold Member ⭐"):t("👑 Gold Member (Premium) — Code সম্পূর্ণ ফ্রি!","👑 Gold Member (Premium) — code is completely free!"),17,0xFF1A1405,true));
  goldCard.addView(tv(isGold()?(goldTier()>=5?t("⭐ Lifetime (আজীবন) চালু আছে — সব Feature খোলা","⭐ Lifetime active — all features unlocked")
    :tierDurationLabel(goldTier())+t(" • বাকি "," • ")+num(Math.max(0,Gold.remainingDays(this)))+t(" দিন • মেয়াদ শেষ: "," days left • Expires: ")+Gold.expiryIso(this))
   :t("কোনো টাকা লাগবে না, Admin-এর কোনো লাভ নেই। Extra Quiz, Hard Level, Royal Theme, Unlimited Lifeline আনলক করুন।","No money, admin makes no profit. Unlock extra quiz, hard levels, royal themes, unlimited lifelines."),13,0xFF3A2E05));
  addGap(goldCard,10);
  LinearLayout gcRow=row();gcRow.setGravity(Gravity.TOP);gcRow.setBaselineAligned(false);
  LinearLayout gcGold=col();gcGold.setPadding(dp(10),dp(8),dp(10),dp(8));
  gcGold.setBackground(bg(0x40FFFFFF,12,1,0x66000000));
  TextView gcGh=tv(t("👑 Premium / Gold","👑 Premium / Gold"),13,0xFF1A1405,true);gcGh.setSingleLine(false);gcGold.addView(gcGh);
  TextView gcGb=tv(t("Extra Quiz • Hard Level • Royal/Ocean Theme • Unlimited Hint ও Lifeline — মেয়াদ যত বেশি, Feature তত বেশি","Extra quiz • Hard levels • Royal/Ocean themes • Unlimited hints & lifelines — longer duration, more features"),12,0xFF3A2E05);
  gcGb.setSingleLine(false);gcGold.addView(gcGb);
  gcGold.setLayoutParams(new LinearLayout.LayoutParams(0,-1,1f));gcRow.addView(gcGold);
  View gcGap=new View(this);gcGap.setLayoutParams(new LinearLayout.LayoutParams(dp(8),1));gcRow.addView(gcGap);
  LinearLayout gcFree=col();gcFree.setPadding(dp(10),dp(8),dp(10),dp(8));
  gcFree.setBackground(bg(0x26000000,12,1,0x66000000));
  TextView gcFh=tv(t("🆓 Normal / Free","🆓 Normal / Free"),13,0xFF1A1405,true);gcFh.setSingleLine(false);gcFree.addView(gcFh);
  TextView gcFb=tv(t("৪টি গেম • Points ও Level • Badges • Streak • সব Offline, Ad-free","4 games • Points & levels • Badges • Streak • All offline, ad-free"),12,0xFF3A2E05);
  gcFb.setSingleLine(false);gcFree.addView(gcFb);
  gcFree.setLayoutParams(new LinearLayout.LayoutParams(0,-1,1f));gcRow.addView(gcFree);
  goldCard.addView(gcRow);
  goldCard.setOnClickListener(v->showGold());pressAnim(goldCard);l.addView(goldCard);
  // daily tip
  String[] tipsBn={"প্রতিদিন অন্তত একটি গেম খেললে Streak বাড়বে 🔥","Quiz-এ 50/50 Lifeline কঠিন প্রশ্নের জন্য রেখে দিন 🧠","Snake-এ ধীরে শুরু করে Speed বাড়ান 🐍","Puzzle-এ আগে প্রথম সারি মেলান 🧩","Fruit Catch-এ ⭐ ধরলে বোনাস, 💣 ধরলে জীবন যাবে 🍎"};
  String[] tipsEn={"Play at least one game daily to grow your streak 🔥","Save the 50/50 lifeline for hard quiz questions 🧠","Start Snake slow, then raise the speed 🐍","In Puzzle, solve the first row first 🧩","In Fruit Catch, ⭐ gives bonus and 💣 costs a life 🍎"};
  int day=(int)(System.currentTimeMillis()/86400000L);
  LinearLayout tip=card();tip.addView(tv(t("💡 আজকের টিপস","💡 Tip of the day"),15,ACCENT,true));
  tip.addView(tv(bn()?tipsBn[Math.abs(day)%tipsBn.length]:tipsEn[Math.abs(day)%tipsEn.length],14,TEXT));l.addView(tip);
  menuRow(l,"🏆",t("Achievements / Badges","Achievements / Badges"),t("আনলক হয়েছে ","Unlocked ")+num(unlockedBadges())+"/"+num(badges().size()),()->showBadges());
  menuRow(l,"📊",t("পরিসংখ্যান (Stats)","Statistics"),t("সেরা Score, Graph ও সাম্প্রতিক খেলা","Best scores, graph & recent games"),()->showStats());
  scaffold(l,"home");}
 void showGames(){stopTimers();screen="games";tab="games";backTo=null;palette();LinearLayout l=col();
  pageTitle(l,t("🎮 সব গেম","🎮 All Games"),null);
  l.addView(tv(t("৪টি গেমই সম্পূর্ণ Offline। প্রতিটি খেলায় Points পাবেন, Level বাড়বে, Badge আনলক হবে।","All 4 games are fully offline. Earn points, level up, unlock badges."),14,MUTED));addGap(l,12);
  addGameCards(l);
  section(l,t("কীভাবে খেলবেন","How to play"));
  String[][] how={{t("🐍 Snake","🐍 Snake"),t("Swipe করুন বা নিচের বোতাম চাপুন। খাবার খেলে Score ও লম্বা বাড়বে। নিজের শরীরে বা দেয়ালে লাগলেই Game Over।","Swipe or tap buttons. Eating grows you and your score. Hitting wall/body ends the game.")},
   {t("🧩 Puzzle","🧩 Puzzle"),t("ফাঁকা জায়গার পাশের টাইলে চাপ দিন, টাইল সরে যাবে। সব সংখ্যা ক্রমে সাজালেই জয়।","Tap a tile next to the blank to slide it. Arrange all numbers in order to win.")},
   {t("🧠 Quiz","🧠 Quiz"),t("রাউন্ডে ৫, ১০, ১৫, ২০ বা ৩০টি প্রশ্ন বাছতে পারবেন, প্রতি প্রশ্নে ২০ সেকেন্ড। দ্রুত সঠিক উত্তরে বোনাস Points। Normal-এ একবার 50/50 Lifeline, Gold-এ Unlimited ⭐।","Choose 5, 10, 15, 20 or 30 questions per round, 20 seconds each. Fast correct answers earn bonus. Normal: one 50/50 lifeline; Gold: unlimited ⭐.")},
   {t("🍎 Fruit Catch","🍎 Fruit Catch"),t("Board-এ আঙুল সরিয়ে ঝুড়ি নাড়ান, পড়ন্ত ফল ধরুন। ফল মিস হলে বা 💣 ধরলে জীবন কমবে, ⭐ ধরলে বোনাস। পরপর ধরলে Combo বোনাস!","Drag on the board to move the basket and catch falling fruit. Missing fruit or catching 💣 costs a life, ⭐ gives bonus. Catch in a row for combo bonus!")}};
  for(String[] h:how){LinearLayout c=card();c.addView(tv(h[0],16,TEXT,true));c.addView(tv(h[1],14,MUTED));l.addView(c);}
  scaffold(l,"games");}
 // ---------- badges ----------
 static class Badge{String icon,titleBn,titleEn,descBn,descEn;boolean unlocked;String progress;
  Badge(String i,String tb,String te,String db,String de,boolean u,String p){icon=i;titleBn=tb;titleEn=te;descBn=db;descEn=de;unlocked=u;progress=p;}}
 List<Badge> badges(){List<Badge> out=new ArrayList<>();
  int pts=totalPoints(),played=playedTotal();
  out.add(new Badge("🎮","প্রথম খেলা","First Game","যেকোনো একটি গেম শেষ করুন","Finish any game",played>=1,num(Math.min(played,1))+"/1"));
  out.add(new Badge("⭐","১০০ Points","100 Points","মোট ১০০ Points জমান","Earn 100 total points",pts>=100,num(Math.min(pts,100))+"/100"));
  out.add(new Badge("🌟","৫০০ Points","500 Points","মোট ৫০০ Points জমান","Earn 500 total points",pts>=500,num(Math.min(pts,500))+"/500"));
  out.add(new Badge("💎","২০০০ Points","2000 Points","মোট ২০০০ Points জমান","Earn 2000 total points",pts>=2000,num(Math.min(pts,2000))+"/2000"));
  out.add(new Badge("🐍","Snake স্টার","Snake Star","Snake-এ Score ১০০+","Score 100+ in Snake",sp().getInt("best_snake",0)>=100,num(Math.min(sp().getInt("best_snake",0),100))+"/100"));
  out.add(new Badge("🧠","Quiz মাস্টার","Quiz Master","Quiz-এ Score ১০০+","Score 100+ in Quiz",sp().getInt("best_quiz",0)>=100,num(Math.min(sp().getInt("best_quiz",0),100))+"/100"));
  out.add(new Badge("🧩","Puzzle জয়ী","Puzzle Winner","Puzzle একবার জিতুন","Win Puzzle once",sp().getInt("puzzle_wins",0)>=1,num(Math.min(sp().getInt("puzzle_wins",0),1))+"/1"));
  out.add(new Badge("🍎","ফল শিকারি","Fruit Catcher","Fruit Catch-এ এক খেলায় ২৫টি ফল ধরুন","Catch 25 fruit in one Fruit Catch game",sp().getInt("best_fruit_caught",0)>=25,num(Math.min(sp().getInt("best_fruit_caught",0),25))+"/25"));
  out.add(new Badge("🔥","Combo রাজা","Combo King","Fruit Catch-এ পরপর ১০টি ধরুন","Catch 10 in a row in Fruit Catch",sp().getInt("best_fruit_combo",0)>=10,num(Math.min(sp().getInt("best_fruit_combo",0),10))+"/10"));
  out.add(new Badge("🔥","৩ দিনের Streak","3-Day Streak","টানা ৩ দিন খেলুন","Play 3 days in a row",sp().getInt("best_streak",0)>=3,num(Math.min(sp().getInt("best_streak",0),3))+"/3"));
  out.add(new Badge("📅","৭ দিনের Streak","7-Day Streak","টানা ৭ দিন খেলুন","Play 7 days in a row",sp().getInt("best_streak",0)>=7,num(Math.min(sp().getInt("best_streak",0),7))+"/7"));
  out.add(new Badge("🏆","Level ৫","Level 5","Level ৫-এ পৌঁছান","Reach Level 5",level()>=5,num(Math.min(level(),5))+"/5"));
  out.add(new Badge("👑","Level ১০","Level 10","Level ১০-এ পৌঁছান","Reach Level 10",level()>=10,num(Math.min(level(),10))+"/10"));
  out.add(new Badge("🎯","৫০টি গেম","50 Games","মোট ৫০টি গেম খেলুন","Play 50 games total",played>=50,num(Math.min(played,50))+"/50"));
  out.add(new Badge("👑","Gold Member ⭐","Gold Member ⭐","Gold Member হলেই এই Badge (Code সম্পূর্ণ ফ্রি)","Exclusive Gold Member badge (code is free)",isGold(),isGold()?"✓":"0/1"));
  out.add(new Badge("💠","Gold Quiz ⭐","Gold Quiz ⭐","Gold Quiz Category-তে খেলুন","Play a Gold quiz category",sp().getBoolean("badge_goldquiz",false),sp().getBoolean("badge_goldquiz",false)?"✓":"0/1"));
  out.add(new Badge("♾️","Lifetime Member ⭐","Lifetime Member ⭐","শুধু Lifetime Gold Member-দের জন্য (Code সম্পূর্ণ ফ্রি)","Only for Lifetime Gold Members (code is free)",hasTier(Gold.TIER_LIFETIME_BADGE),hasTier(Gold.TIER_LIFETIME_BADGE)?"✓":"0/1"));
  return out;}
 int unlockedBadges(){int n=0;for(Badge b:badges())if(b.unlocked)n++;return n;}
 void showBadges(){stopTimers();screen="badges";backTo=()->showHome();palette();LinearLayout l=col();
  pageTitle(l,t("🏆 Achievements","🏆 Achievements"),()->showHome());
  l.addView(tv(t("আনলক হয়েছে ","Unlocked ")+num(unlockedBadges())+"/"+num(badges().size())+t("টি Badge। খেলতে থাকুন, বাকিগুলোও আনলক হবে!"," badges. Keep playing to unlock the rest!"),14,MUTED));addGap(l,12);
  for(Badge b:badges()){LinearLayout c=card();if(!b.unlocked)c.setAlpha(0.65f);LinearLayout r=row();
   TextView ic=tv(b.unlocked?b.icon:"🔒",26,ACCENT,true);ic.setGravity(Gravity.CENTER);
   ic.setBackground(b.unlocked?grad(0xFFB8860B,0xFFFFD700,14):bg(CARD2,14,1,LINE));if(b.unlocked)ic.setTextColor(0xFF1A1405);
   ic.setLayoutParams(new LinearLayout.LayoutParams(dp(56),dp(56)));r.addView(ic);
   LinearLayout texts=col();texts.setLayoutParams(weight());texts.setPadding(dp(12),0,0,0);
   texts.addView(tv(bn()?b.titleBn:b.titleEn,16,TEXT,true));
   texts.addView(tv(bn()?b.descBn:b.descEn,13,MUTED));
   texts.addView(tv((b.unlocked?t("✅ আনলক হয়েছে","✅ Unlocked"):t("অগ্রগতি: ","Progress: ")+b.progress),13,b.unlocked?ACCENT:MUTED,true));
   r.addView(texts);c.addView(r);l.addView(c);}
  scaffold(l,"stats");}
 // ---------- stats ----------
 void showStats(){stopTimers();screen="stats";tab="stats";backTo=null;palette();LinearLayout l=col();
  pageTitle(l,t("📊 পরিসংখ্যান","📊 Statistics"),null);
  LinearLayout hero=card();hero.setBackground(bg(CARD2,20,2,ACCENT));
  hero.addView(tv(t("⭐ মোট Points: ","⭐ Total Points: ")+num(totalPoints())+"   •   Level "+num(level())+" ("+levelTitle()+")",17,TEXT,true));
  hero.addView(tv("🔥 "+t("Streak: ","Streak: ")+num(sp().getInt("streak",0))+t(" দিন (সেরা "," days (best ")+num(sp().getInt("best_streak",0))+")   •   🎮 "+num(playedTotal())+t("টি গেম"," games"),14,MUTED));
  addGap(hero,8);ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(100);pb.setProgress(levelProgressPct());
  pb.getProgressDrawable().setColorFilter(ACCENT,PorterDuff.Mode.SRC_IN);hero.addView(pb);l.addView(hero);
  section(l,t("সেরা Score (Graph)","Best Scores (Graph)"));
  LinearLayout chartCard=card();
  if(playedTotal()==0){chartCard.addView(tv(t("এখনো কোনো গেম খেলা হয়নি। হোম থেকে একটি গেম খেলুন, তারপর এখানে Graph দেখা যাবে।","No games played yet. Play a game from Home and your graph will appear here."),14,MUTED));
   Button p=btn(t("🎮 গেম খেলুন","🎮 Play a Game"),true);p.setOnClickListener(v->showGames());addGap(chartCard,8);chartCard.addView(p);}
  else{List<String> labels=Arrays.asList("Snake","Puzzle","Quiz","Fruit");
   List<Integer> vals=Arrays.asList(sp().getInt("best_snake",0),sp().getInt("best_puzzle",0),sp().getInt("best_quiz",0),sp().getInt("best_fruit",0));
   chartCard.addView(new Views.Bars(this,labels,vals,ACCENT,TEXT,MUTED,bn()));}
  l.addView(chartCard);
  section(l,t("গেম অনুযায়ী","By Game"));
  String[][] rows={{"🐍 Snake","snake"},{"🧩 Puzzle","puzzle"},{"🧠 Quiz","quiz"},{"🍎 "+t("Fruit Catch (ফল ধরুন)","Fruit Catch"),"fruit"}};
  for(String[] r:rows){LinearLayout c=card();LinearLayout rr=row();LinearLayout texts=col();texts.setLayoutParams(weight());
   texts.addView(tv(r[0],16,TEXT,true));
   String extra="";
   if(r[1].equals("puzzle")&&sp().getInt("best_puzzle_time3",0)>0)extra=t(" • সেরা সময় 3×3: "," • Best 3×3: ")+num(sp().getInt("best_puzzle_time3",0))+t(" সেকেন্ড","s");
   texts.addView(tv(t("খেলা হয়েছে ","Played ")+num(sp().getInt("played_"+r[1],0))+t(" বার"," times")+extra,13,MUTED));rr.addView(texts);
   LinearLayout vals=col();vals.setGravity(Gravity.END);
   TextView pv=tv("⭐ "+num(gamePoints(r[1]))+t(" Points"," points"),16,ACCENT,true);pv.setGravity(Gravity.END);vals.addView(pv);
   TextView bv=tv(t("সেরা Score ","Best score ")+num(sp().getInt("best_"+r[1],0)),13,MUTED,true);bv.setGravity(Gravity.END);vals.addView(bv);
   rr.addView(vals);c.addView(rr);l.addView(c);}
  section(l,t("সাম্প্রতিক খেলা","Recent Games"));
  String hist=sp().getString("history","");
  if(hist.isEmpty()){LinearLayout c=card();c.addView(tv(t("এখনো কোনো খেলার রেকর্ড নেই। প্রথম গেমটা শেষ করলেই এখানে দেখা যাবে।","No game records yet. Finish your first game and it will show here."),14,MUTED));l.addView(c);}
  else{String[] parts=hist.split(";");int shown=0;
   for(String part:parts){if(shown>=10)break;String[] f=part.split(":");if(f.length<3)continue;shown++;
    LinearLayout c=card();LinearLayout rr=row();LinearLayout texts=col();texts.setLayoutParams(weight());
    texts.addView(tv(gameName(f[0]),15,TEXT,true));
    long when=0;try{when=Long.parseLong(f[2]);}catch(Exception ignored){}texts.addView(tv(Prefs.timeLabel(this,when),12,MUTED));rr.addView(texts);
    rr.addView(tv(num(f[1]),16,ACCENT,true));c.addView(rr);l.addView(c);}}
  menuRow(l,"🏆",t("Achievements / Badges","Achievements / Badges"),num(unlockedBadges())+"/"+num(badges().size())+t(" আনলক"," unlocked"),()->showBadges());
  scaffold(l,"stats");}
 // ---------- profile ----------
 boolean memberCardFlipped=false;
 String memberId(){String id=sp().getString("member_id","");
  if(id.isEmpty()){Random r=new Random();id=String.format(Locale.US,"%04d %04d",1000+r.nextInt(9000),1000+r.nextInt(9000));
   sp().edit().putString("member_id",id).apply();}
  return id;}
 LinearLayout memberCard(){
  // Empty profile fields stay hidden on the card too.
  String name=sp().getString("profile_name","").trim(),bio=sp().getString("profile_bio","").trim();
  String uname=Gold.username(this);boolean gold=isGold();
  LinearLayout c=card();c.setPadding(dp(20),dp(18),dp(20),dp(18));c.setElevation(dp(12));
  c.setBackground(modernGrad(gold?0xFF3A2A05:0xFF07301E,gold?0xFF8A6508:0xFF0B4229,28,2,0xFFD4AF37));
  int cardText=0xFFFFF8E7,cardMuted=0xFFE8DCC0;
  LinearLayout top=row();
  Views.Logo logo=new Views.Logo(this,0xFFD4AF37);logo.setLayoutParams(new LinearLayout.LayoutParams(dp(44),dp(44)));top.addView(logo);
  LinearLayout titles=col();titles.setLayoutParams(weight());titles.setPadding(dp(10),0,dp(8),0);
  titles.addView(tv("My Gaming App",17,cardText,true));
  titles.addView(tv(gold?t("👑 GOLD MEMBER","👑 GOLD MEMBER"):t("🎮 MEMBER","🎮 MEMBER"),12,0xFFFFD700,true));
  top.addView(titles);
  TextView seal=tv(gold?"👑":"🎮",26,0xFFFFD700,true);seal.setGravity(Gravity.CENTER);
  seal.setBackground(modernGrad(0xFFFFD700,0xFFB8860B,999,1,0xFFFFF3C4));
  seal.setLayoutParams(new LinearLayout.LayoutParams(dp(52),dp(52)));top.addView(seal);
  c.addView(top);addGap(c,14);
  if(!memberCardFlipped){
   LinearLayout mid=row();mid.setGravity(Gravity.CENTER_VERTICAL);
   ImageView av=avatarView(82);av.setLayoutParams(new LinearLayout.LayoutParams(dp(82),dp(82)));mid.addView(av);
   LinearLayout who=col();who.setLayoutParams(weight());who.setPadding(dp(14),0,0,0);
   TextView nm=tv(name.isEmpty()?t("My Gaming Member","My Gaming Member"):name,23,cardText,true);
   nm.setSingleLine(false);who.addView(nm);
   if(!uname.isEmpty())who.addView(tv("@"+uname,15,0xFFFFD700,true));
   if(!bio.isEmpty()){TextView bi=tv(bio,13,cardMuted);bi.setSingleLine(false);who.addView(bi);}
   who.addView(tv(levelTitle()+"  •  Level "+num(level()),13,cardMuted,true));
   mid.addView(who);c.addView(mid);addGap(c,14);
   LinearLayout stats=row();
   String[][] cells={{"⭐",num(totalPoints()),t("মোট Points","Total Points")},
    {"🏆",num(level()),t("Level","Level")},{"🔥",num(sp().getInt("streak",0)),t("Streak","Streak")}};
   for(int i=0;i<cells.length;i++){LinearLayout cell=col();cell.setGravity(Gravity.CENTER_HORIZONTAL);
    cell.setPadding(dp(6),dp(9),dp(6),dp(9));cell.setBackground(bg(0x33000000,16,1,0x66D4AF37));
    TextView v=tv(cells[i][0]+" "+cells[i][1],17,cardText,true);v.setGravity(Gravity.CENTER);cell.addView(v);
    TextView lb=tv(cells[i][2],11,cardMuted,true);lb.setGravity(Gravity.CENTER);cell.addView(lb);
    cell.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));stats.addView(cell);
    if(i<cells.length-1){View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(7),1));stats.addView(g);}}
   c.addView(stats);addGap(c,12);
   LinearLayout foot=row();
   TextView idTv=tv(t("Member ID  ","Member ID  ")+num(memberId()),13,cardMuted,true);
   idTv.setLayoutParams(weight());foot.addView(idTv);
   TextView status=tv(gold?goldStatusLine():t("Normal / Free","Normal / Free"),13,0xFFFFD700,true);
   status.setGravity(Gravity.END);foot.addView(status);c.addView(foot);
  }else{
   c.addView(tv(t("🎮 গেম অনুযায়ী আলাদা Points","🎮 Points by game"),17,cardText,true));addGap(c,8);
   String[][] rows={{"🐍 Snake","snake"},{"🧩 Puzzle","puzzle"},{"🧠 Quiz","quiz"},
    {"🍎 "+t("Fruit Catch","Fruit Catch"),"fruit"}};
   for(String[] r:rows){LinearLayout prow=row();prow.setPadding(dp(12),dp(8),dp(12),dp(8));
    prow.setBackground(bg(0x33000000,14,1,0x66D4AF37));
    TextView pn=tv(r[0],14,cardText,true);pn.setLayoutParams(weight());prow.addView(pn);
    prow.addView(tv("⭐ "+num(gamePoints(r[1])),14,0xFFFFD700,true));
    LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,-2);pp.setMargins(0,0,0,dp(7));
    prow.setLayoutParams(pp);c.addView(prow);}
   if(legacyPoints()>0)c.addView(tv(t("🕰 আগের Points: ","🕰 Earlier points: ")+num(legacyPoints()),12,cardMuted));
   addGap(c,4);
   c.addView(tv(t("⭐ মোট Points: ","⭐ Total Points: ")+num(totalPoints())
    +"  •  Member ID "+num(memberId()),14,cardText,true));
  }
  addGap(c,10);
  TextView flip=tv(memberCardFlipped?t("↩ কার্ডের সামনে দেখতে চাপ দিন","↩ Tap to see card front")
   :t("↪ গেম অনুযায়ী Points দেখতে কার্ডে চাপ দিন","↪ Tap card for points by game"),12,cardMuted,true);
  flip.setGravity(Gravity.CENTER);c.addView(flip);
  c.setClickable(true);c.setFocusable(true);
  c.setContentDescription(t("Member Card — চাপ দিলে উল্টে যাবে","Member Card — tap to flip"));
  c.setOnClickListener(v->{memberCardFlipped=!memberCardFlipped;feedback(true);showProfile();});
  pressAnim(c);return c;}
 void showProfile(){stopTimers();screen="profile";tab="profile";backTo=null;palette();LinearLayout l=col();
  pageTitle(l,t("👤 প্রোফাইল","👤 Profile"),null);
  l.addView(memberCard());
  Button edit=btn(t("✏️ Edit Profile","✏️ Edit Profile"),true);
  edit.setOnClickListener(v->showEditProfile());l.addView(edit);addGap(l,12);
  menuRow(l,"🏆",t("আমার Badges","My Badges"),num(unlockedBadges())+"/"+num(badges().size())+t(" আনলক"," unlocked"),()->showBadges());
  menuRow(l,"📊",t("আমার পরিসংখ্যান","My Statistics"),t("সেরা Score ও Graph","Best scores & graph"),()->showStats());
  menuRow(l,"🎉",t("Welcome Intro আবার দেখুন","Watch Welcome Intro Again"),t("প্রথমবারের ৫টি পেজ","The 5 first-time pages"),()->showIntro(0,true));
  menuRow(l,"⚙️",t("সেটিংস","Settings"),t("ভাষা, Theme, Lock, Backup, Update","Language, theme, lock, backup, update"),()->showSettings());
  scaffold(l,"profile");}
 EditText editName,editBio,editUsername;ImageView editPhoto;boolean pendingPhoto=false;
 void showEditProfile(){stopTimers();screen="editprofile";backTo=()->showProfile();palette();LinearLayout l=col();
  pageTitle(l,t("✏️ প্রোফাইল Edit","✏️ Edit Profile"),()->showProfile());
  LinearLayout c=card();c.setGravity(Gravity.CENTER_HORIZONTAL);
  editPhoto=avatarView(110);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(110),dp(110));p.gravity=Gravity.CENTER_HORIZONTAL;editPhoto.setLayoutParams(p);c.addView(editPhoto);addGap(c,10);
  Button pick=btn(t("🖼️ Gallery থেকে ছবি বাছুন","🖼️ Choose Photo from Gallery"),false);
  pick.setOnClickListener(v->pickPhoto());c.addView(pick);
  c.addView(tv(t("ছবি বাছলে Photos/Gallery খুলবে (File Manager নয়)।","Opens Photos/Gallery (not a file manager)."),12,MUTED));
  if(profileBitmap()!=null){Button rm=btn(t("ছবি মুছে ফেলুন","Remove Photo"),false);rm.setOnClickListener(v->confirm(t("ছবি মুছবেন?","Remove photo?"),"",()->{
   new File(getFilesDir(),"profile.jpg").delete();new File(getFilesDir(),"profile_pending.jpg").delete();pendingPhoto=false;cachedProfile=null;showEditProfile();}));addGap(c,6);c.addView(rm);}
  l.addView(c);
  l.addView(tv(t("নাম","Name"),14,TEXT,true));editName=input(t("যেমন: user123","Example: user123"),false,false);
  editName.setText(sp().getString("profile_name",""));l.addView(editName);
  l.addView(tv(t("Username (Gold Member-এর জন্য — একবারই বসান)","Username (for Gold Member — set once)"),14,TEXT,true));
  editUsername=input(t("যেমন: user123 (a-z, 0-9, . _)","Example: user123 (a-z, 0-9, . _)"),false,false);
  editUsername.setText(Gold.username(this));
  boolean goldBound=!sp().getString("gold_username","").isEmpty();
  if(goldBound){editUsername.setEnabled(false);
   l.addView(tv(t("Gold Code এই Username-এর সঙ্গেই বাঁধা, তাই বদলানো যাবে না।","Your Gold code is bound to this username, so it cannot be changed."),12,MUTED));}
  l.addView(editUsername);
  l.addView(tv("Bio",14,TEXT,true));editBio=input(t("নিজের সম্পর্কে এক লাইন (যেমন: user123)","One line about you (example: user123)"),false,false);
  editBio.setText(sp().getString("profile_bio",""));editBio.setSingleLine(false);editBio.setMinLines(2);l.addView(editBio);
  Button save=btn(t("💾 Save","💾 Save"),true);
  save.setOnClickListener(v->{String un=Gold.normalizeUsername(editUsername.getText().toString());
   if(!un.isEmpty()&&!Gold.validUsername(un)){toast(t("সঠিক Username দিন (3–20 অক্ষর: a-z, 0-9, . _)","Enter a valid username (3–20 chars: a-z, 0-9, . _)"));feedback(false);return;}
   sp().edit().putString("username",un).putString("profile_name",editName.getText().toString().trim())
   .putString("profile_bio",editBio.getText().toString().trim()).apply();
   if(pendingPhoto){File pend=new File(getFilesDir(),"profile_pending.jpg"),dest=new File(getFilesDir(),"profile.jpg");
    try{copyFile(pend,dest);pend.delete();}catch(Exception ignored){}pendingPhoto=false;cachedProfile=null;}
   feedback(true);toast(t("প্রোফাইল Save হয়েছে ✅","Profile saved ✅"));maybeAutoBackup();showProfile();});
  l.addView(save);scaffold(l,"profile");}
 void pickPhoto(){try{Intent i=new Intent(Intent.ACTION_PICK,MediaStore.Images.Media.EXTERNAL_CONTENT_URI);i.setType("image/*");
  startActivityForResult(i,101);}catch(Exception e){try{Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("image/*");
  startActivityForResult(Intent.createChooser(i,t("ছবি বাছুন","Choose photo")),101);}catch(Exception e2){toast(t("Gallery খোলা যায়নি","Could not open gallery"));}}}
 void copyFile(File a,File b)throws Exception{try(InputStream in=new FileInputStream(a);OutputStream out=new FileOutputStream(b)){
  byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);}}
 // ---------- intro ----------
 void showIntro(int page,boolean replay){stopTimers();screen="intro";palette();
  String[][] pages={{"🎮",t("My Gaming App-এ স্বাগতম!","Welcome to My Gaming App!"),t("৪টি মজার গেম এক অ্যাপে — Snake, Puzzle, Quiz আর Fruit Catch। সব Offline, Internet লাগবে না।","4 fun games in one app — Snake, Puzzle, Quiz and Fruit Catch. All offline.")},
   {"⭐",t("Points, Level ও Badges","Points, Levels & Badges"),t("প্রতিটি খেলায় Points পাবেন। Points বাড়লে Level বাড়বে, নতুন Badge আনলক হবে, Streak ধরে রাখুন প্রতিদিন খেলে।","Earn points in every game. Level up, unlock badges, keep your daily streak alive.")},
   {"🧠",t("বাংলা Quiz ও Fruit Catch","Bangla Quiz & Fruit Catch"),t(num(QuizData.ALL.size())+"টি সাধারণ জ্ঞান প্রশ্ন, 50/50 Lifeline, Timer — আর পড়ন্ত ফল ধরে মজা করুন।",QuizData.ALL.size()+" GK questions, 50/50 lifeline, timer — plus catch falling fruit for fun.")},
   {"🔒",t("আপনার Data, আপনার কাছেই","Your Data Stays Yours"),t("Score ও Profile ফোনেই থাকে। চাইলে Password/PIN Lock বসান, Backup নিন, Theme ও ভাষা বদলান Settings থেকে।","Scores and profile stay on your phone. Optional lock, backup, themes and language in Settings.")},
   {"👑",t("Premium/Gold বনাম Normal/Free","Premium/Gold vs Normal/Free"),t("এক পাশে Premium/Gold, অন্য পাশে Normal/Free Feature। Gold Code সম্পূর্ণ ফ্রি — কোনো টাকা লাগবে না, Admin-এর কোনো লাভ নেই।","Premium/Gold features on one side, Normal/Free on the other. The Gold code is completely free — no money, admin makes no profit.")}};
  LinearLayout root=col();root.setBackgroundColor(BG);root.setPadding(dp(24),dp(36),dp(24),dp(24));root.setGravity(Gravity.CENTER_HORIZONTAL);
  boolean comparePage=page==pages.length-1;
  Views.Logo logo=new Views.Logo(this,ACCENT);int logoDp=comparePage?56:92;
  logo.setLayoutParams(new LinearLayout.LayoutParams(dp(logoDp),dp(logoDp)));root.addView(logo);addGap(root,comparePage?10:18);
  TextView emoji=tv(pages[page][0],comparePage?30:56,ACCENT,true);emoji.setGravity(Gravity.CENTER);root.addView(emoji);addGap(root,10);
  TextView title=tv(pages[page][1],26,TEXT,true);title.setGravity(Gravity.CENTER);root.addView(title);addGap(root,10);
  TextView desc=tv(pages[page][2],comparePage?14:16,MUTED);desc.setGravity(Gravity.CENTER);desc.setSingleLine(false);root.addView(desc);
  if(comparePage){addGap(root,12);
   ScrollView csv=new ScrollView(this);csv.setFillViewport(true);
   csv.addView(featureComparison(true));
   csv.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1f));root.addView(csv);addGap(root,8);}
  else{View spacer=new View(this);spacer.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1f));root.addView(spacer);}
  LinearLayout dots=row();dots.setGravity(Gravity.CENTER);
  for(int i=0;i<pages.length;i++){TextView d=tv(i==page?"●":"○",16,i==page?ACCENT:MUTED,true);d.setPadding(dp(4),0,dp(4),0);dots.addView(d);}
  root.addView(dots);addGap(root,16);
  LinearLayout btns=row();
  if(page<pages.length-1){Button skip=btn(t("Skip","Skip"),false);skip.setLayoutParams(weight());
   skip.setOnClickListener(v->finishIntro(replay));btns.addView(skip);
   View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(12),1));btns.addView(g);
   Button next=btn(t("পরের →","Next →"),true);next.setLayoutParams(weight());
   next.setOnClickListener(v->showIntro(page+1,replay));btns.addView(next);}
  else{Button start=btn(t("🚀 শুরু করুন","🚀 Get Started"),true);start.setLayoutParams(weight());
   start.setOnClickListener(v->finishIntro(replay));btns.addView(start);}
  root.addView(btns);setContentView(root);}
 void finishIntro(boolean replay){if(replay){showProfile();return;}
  sp().edit().putBoolean("intro_done",true).apply();
  if(!sp().getBoolean("lock_setup_done",false))showLockSetup();else{unlocked=true;showHome();maybeUpdatePopup();backgroundUpdateCheck();}}
 void showLockSetup(){stopTimers();screen="locksetup";palette();LinearLayout l=col();
  LinearLayout root=col();root.setBackgroundColor(BG);
  ScrollView sv=new ScrollView(this);l.setPadding(dp(20),dp(28),dp(20),dp(20));
  TextView e=tv("🔒",48,ACCENT,true);e.setGravity(Gravity.CENTER);l.addView(e);
  TextView title=tv(t("App Lock বসাবেন?","Set an App Lock?"),24,TEXT,true);title.setGravity(Gravity.CENTER);l.addView(title);addGap(l,8);
  TextView desc=tv(t("Password বা PIN বসালে App খুলতে তা লাগবে। না চাইলে \"No lock\" বেছে নিন — পরে Settings থেকেও বসাতে পারবেন।","With a password/PIN, opening the app will ask for it. Or choose No lock — you can set it later in Settings."),14,MUTED);
  desc.setGravity(Gravity.CENTER);l.addView(desc);addGap(l,16);
  EditText p1=input(t("নতুন Password / PIN (কমপক্ষে ৪ অক্ষর)","New password / PIN (min 4 characters)"),true,false);l.addView(p1);
  EditText p2=input(t("আবার লিখুন","Type it again"),true,false);l.addView(p2);
  Button set=btn(t("🔒 Lock বসান","🔒 Set Lock"),true);
  set.setOnClickListener(v->{String a=p1.getText().toString(),b=p2.getText().toString();
   if(a.length()<4){toast(t("কমপক্ষে ৪ অক্ষর দিন","Use at least 4 characters"));return;}
   if(!a.equals(b)){toast(t("দুটি Password মিলেনি","Passwords do not match"));feedback(false);return;}
   setLock(a);sp().edit().putBoolean("lock_setup_done",true).apply();unlocked=true;feedback(true);
   toast(t("Lock বসানো হয়েছে 🔒","Lock set 🔒"));showHome();maybeUpdatePopup();backgroundUpdateCheck();});
  l.addView(set);addGap(l,10);
  Button no=btn(t("No lock — Lock ছাড়াই চলুক","No lock"),false);
  no.setOnClickListener(v->{sp().edit().putBoolean("lock_setup_done",true).apply();unlocked=true;showHome();maybeUpdatePopup();backgroundUpdateCheck();});
  l.addView(no);sv.addView(l);root.addView(sv);setContentView(root);}
 // ---------- lock ----------
 boolean hasLock(){return !sp().getString("lock_hash","").isEmpty();}
 void setLock(String pass){try{byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);
  sp().edit().putString("lock_salt",Base64.encodeToString(salt,Base64.NO_WRAP))
   .putString("lock_hash",hashPass(pass,salt)).putInt("lock_fails",0).remove("lockout_until").apply();}catch(Exception ignored){}}
 String hashPass(String pass,byte[] salt)throws Exception{
  PBEKeySpec spec=new PBEKeySpec(pass.toCharArray(),salt,120000,256);
  byte[] hash=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
  return Base64.encodeToString(hash,Base64.NO_WRAP);}
 boolean verifyLock(String pass){try{byte[] salt=Base64.decode(sp().getString("lock_salt",""),Base64.NO_WRAP);
  String h=hashPass(pass,salt);return MessageDigest.isEqual(h.getBytes("UTF-8"),sp().getString("lock_hash","").getBytes("UTF-8"));}catch(Exception e){return false;}}
 void showLock(){stopTimers();screen="lock";unlocked=false;palette();
  LinearLayout root=col();root.setBackgroundColor(BG);root.setPadding(dp(24),dp(40),dp(24),dp(24));root.setGravity(Gravity.CENTER_HORIZONTAL);
  Views.Logo logo=new Views.Logo(this,ACCENT);logo.setLayoutParams(new LinearLayout.LayoutParams(dp(88),dp(88)));root.addView(logo);addGap(root,16);
  TextView title=tv(t("🔒 My Gaming App Locked","🔒 My Gaming App Locked"),24,TEXT,true);title.setGravity(Gravity.CENTER);root.addView(title);addGap(root,8);
  long lockout=sp().getLong("lockout_until",0);long remain=(lockout-System.currentTimeMillis())/1000;
  TextView desc=tv(remain>0?t("বারবার ভুল হয়েছে। ","Too many wrong attempts. ")+num(remain)+t(" সেকেন্ড অপেক্ষা করুন।"," seconds left.")
   :t("Password / PIN দিয়ে Unlock করুন।","Enter your password / PIN to unlock."),14,MUTED);
  desc.setGravity(Gravity.CENTER);root.addView(desc);addGap(root,16);
  EditText p=input(t("Password / PIN","Password / PIN"),true,false);root.addView(p);
  Button unlock=btn(t("🔓 Unlock","🔓 Unlock"),true);
  unlock.setOnClickListener(v->{long lo=sp().getLong("lockout_until",0);
   if(System.currentTimeMillis()<lo){toast(t("অপেক্ষা করুন: ","Please wait: ")+num((lo-System.currentTimeMillis())/1000)+t(" সেকেন্ড"," sec"));return;}
   if(verifyLock(p.getText().toString())){sp().edit().putInt("lock_fails",0).putInt("lockout_level",0).remove("lockout_until").apply();
    unlocked=true;feedback(true);showHome();maybeUpdatePopup();backgroundUpdateCheck();}
   else{int fails=sp().getInt("lock_fails",0)+1;feedback(false);
    if(fails>=5){int level=sp().getInt("lockout_level",0)+1;long wait=Math.min(300,30L*level);
     sp().edit().putInt("lock_fails",0).putInt("lockout_level",level)
      .putLong("lockout_until",System.currentTimeMillis()+wait*1000).apply();
     toast(t("৫ বার ভুল! ","5 wrong attempts! ")+num(wait)+t(" সেকেন্ড অপেক্ষা করুন।"," sec wait."));showLock();}
    else{sp().edit().putInt("lock_fails",fails).apply();
     toast(t("ভুল Password। বাকি চেষ্টা: ","Wrong password. Tries left: ")+num(5-fails));}}});
  root.addView(unlock);
  TextView hint=tv(t("Password ভুলে গেলে App-এর Data মুছে (Clear Data) নতুন করে শুরু করতে হবে — তাই Backup রেখে দিন।","If you forget it, clearing app data is the only way back — keep a backup."),12,MUTED);
  hint.setGravity(Gravity.CENTER);addGap(root,14);root.addView(hint);
  setContentView(root);}
 // ---------- Snake ----------
 class SnakeBoard extends View{float downX,downY;
  SnakeBoard(Context c){super(c);}
  protected void onMeasure(int w,int h){int size=Math.min(MeasureSpec.getSize(w),dp(420));setMeasuredDimension(size,size);}
  public boolean onTouchEvent(MotionEvent e){if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getX();downY=e.getY();return true;}
   if(e.getAction()==MotionEvent.ACTION_UP){float dx=e.getX()-downX,dy=e.getY()-downY;
    if(Math.max(Math.abs(dx),Math.abs(dy))>dp(24)){if(Math.abs(dx)>Math.abs(dy))setDir(dx>0?1:3);else setDir(dy>0?2:0);}return true;}
   return true;}
  protected void onDraw(Canvas cv){super.onDraw(cv);float cell=(float)getWidth()/GRID;Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   p.setShader(new LinearGradient(0,0,getWidth(),getHeight(),blend(CARD,0xFF059669,0.20f),BG,Shader.TileMode.CLAMP));
   cv.drawRoundRect(0,0,getWidth(),getHeight(),dp(20),dp(20),p);p.setShader(null);
   for(int y=0;y<GRID;y++)for(int x=0;x<GRID;x++)if((x+y)%2==0){p.setColor(0x10FFFFFF);cv.drawRect(x*cell,y*cell,(x+1)*cell,(y+1)*cell,p);}
   // food
   p.setColor(0x55FB7185);cv.drawCircle((food.x+0.5f)*cell,(food.y+0.5f)*cell,cell*0.48f,p);
   p.setColor(0xFFFB7185);cv.drawCircle((food.x+0.5f)*cell,(food.y+0.5f)*cell,cell*0.36f,p);
   p.setColor(0xFF10B981);cv.drawCircle((food.x+0.62f)*cell,(food.y+0.28f)*cell,cell*0.14f,p);
   // snake
   int idx=0;for(Point s:snake){float inset=idx==0?1.5f:2.5f;
    p.setColor(idx==0?ACCENT:blend(0xFF10B981,0xFF022C22,Math.min(0.65f,idx*0.035f)));
    cv.drawRoundRect(s.x*cell+inset,s.y*cell+inset,(s.x+1)*cell-inset,(s.y+1)*cell-inset,cell*0.32f,cell*0.32f,p);
    if(idx==0){p.setColor(0xFF04231A);float ex=(s.x+0.5f)*cell,ey=(s.y+0.5f)*cell,o=cell*0.16f;
     cv.drawCircle(ex-o,ey-o,cell*0.07f,p);cv.drawCircle(ex+o,ey-o,cell*0.07f,p);}
    idx++;}
   if(sPaused&&!sOver){p.setColor(0xAA02140C);cv.drawRect(0,0,getWidth(),getHeight(),p);
    p.setColor(0xFFFFFFFF);p.setTextSize(dp(26));p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextAlign(Paint.Align.CENTER);
    cv.drawText(t("⏸ Paused","⏸ Paused"),getWidth()/2f,getHeight()/2f,p);}
  }}
 void setDir(int d){if(Math.abs(d-sDir)!=2)sNextDir=d;}
 void resetSnake(){snake.clear();snake.add(new Point(10,10));snake.add(new Point(9,10));snake.add(new Point(8,10));
  sDir=1;sNextDir=1;sScore=0;sOver=false;sPaused=false;sRecorded=false;placeFood();}
 void placeFood(){Random r=new Random();do{food=new Point(r.nextInt(GRID),r.nextInt(GRID));}while(snake.contains(food));}
 void stepSnake(){sDir=sNextDir;Point head=snake.getFirst();int nx=head.x,ny=head.y;
  if(sDir==0)ny--;else if(sDir==1)nx++;else if(sDir==2)ny++;else nx--;
  Point nh=new Point(nx,ny);
  boolean eat=nh.equals(food);
  // collision: walls, or body (tail cell frees up unless eating)
  List<Point> body=new ArrayList<>(snake);if(!eat&&!body.isEmpty())body.remove(body.size()-1);
  if(nx<0||ny<0||nx>=GRID||ny>=GRID||body.contains(nh)){gameOverSnake();return;}
  snake.addFirst(nh);
  if(eat){sScore+=10;feedback(true);placeFood();}else snake.removeLast();
  if(snakeScoreTv!=null)snakeScoreTv.setText(snakeScoreText());
  if(snakeBoard!=null)snakeBoard.invalidate();}
 String snakeScoreText(){return t("Score: ","Score: ")+num(sScore)+"   •   "+t("সেরা: ","Best: ")+num(Math.max(sScore,sp().getInt("best_snake",0)))+"   •   "+t("লম্বা: ","Length: ")+num(snake.size());}
 void gameOverSnake(){sOver=true;sRunning=false;feedback(false);if(snakeBoard!=null)snakeBoard.invalidate();
  if(!sRecorded){sRecorded=true;recordGame("snake",sScore,sScore);}
  String msg=t("আপনার Score: ","Your score: ")+num(sScore)+"\n"+t("সেরা Score: ","Best score: ")+num(sp().getInt("best_snake",0))
    +"\n"+t("মোট Points: ","Total points: ")+num(totalPoints())+" (Level "+num(level())+")";
  if(sScore>0&&sScore>=sp().getInt("best_snake",0))celebrate(t("🏆 নতুন সেরা Score!","🏆 New Best Score!"),msg,()->showSnake());
  else new AlertDialog.Builder(this,dlgTheme()).setTitle(t("🐍 Game Over!","🐍 Game Over!")).setMessage(msg)
   .setPositiveButton(t("আবার খেলুন","Play Again"),(d,w)->showSnake())
   .setNegativeButton(t("হোম","Home"),(d,w)->showHome()).setCancelable(false).show();}
 void showSnake(){stopTimers();screen="snake";backTo=()->showGames();palette();resetSnake();LinearLayout l=col();
  pageTitle(l,"🐍 Snake",()->showGames());
  LinearLayout scoreCard=card();scoreCard.setPadding(dp(14),dp(10),dp(14),dp(10));
  snakeScoreTv=tv(snakeScoreText(),16,ACCENT,true);snakeScoreTv.setGravity(Gravity.CENTER);scoreCard.addView(snakeScoreTv);l.addView(scoreCard);
  // speed chips
  LinearLayout speeds=row();String[] names={t("ধীর","Slow"),t("সাধারণ","Normal"),t("দ্রুত","Fast"),t("Extreme","Extreme")};
  for(int i=0;i<4;i++){final int idx=i;Button b=btn(names[i],sSpeed==i);b.setLayoutParams(weight());b.setTextSize(ts(13));
   b.setOnClickListener(v->{if(idx==3&&!hasTier(Gold.TIER_SNAKE_EXTREME)){goldGate("Snake Extreme Speed","Snake Extreme speed",Gold.TIER_SNAKE_EXTREME);return;}sSpeed=idx;showSnakeKeep(sRunning&&!sPaused);});speeds.addView(b);
   if(i<3){View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(6),1));speeds.addView(g);}}
  l.addView(speeds);addGap(l,10);
  LinearLayout boardFrame=card();boardFrame.setPadding(dp(8),dp(8),dp(8),dp(8));boardFrame.setBackground(modernGrad(blend(CARD,0xFF059669,0.22f),CARD,28,1,blend(LINE,0xFF34D399,0.5f)));
  snakeBoard=new SnakeBoard(this);LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);bp.gravity=Gravity.CENTER_HORIZONTAL;snakeBoard.setLayoutParams(bp);boardFrame.addView(snakeBoard);l.addView(boardFrame);
  LinearLayout controls=row();
  Button start=btn(t("▶ শুরু করুন","▶ Start"),true);start.setLayoutParams(weight());
  snakePauseBtn=btn(t("⏸ Pause","⏸ Pause"),false);snakePauseBtn.setLayoutParams(weight());
  Button restart=btn(t("↻ Restart","↻ Restart"),false);restart.setLayoutParams(weight());
  start.setOnClickListener(v->{if(sOver){showSnake();return;}if(!sRunning){sRunning=true;sPaused=false;snakePauseBtn.setText(t("⏸ Pause","⏸ Pause"));
    handler.removeCallbacks(snakeTick);handler.post(snakeTick);start.setText(t("খেলা চলছে…","Playing…"));}});
  snakePauseBtn.setOnClickListener(v->{if(!sRunning||sOver)return;sPaused=!sPaused;
   snakePauseBtn.setText(sPaused?t("▶ চালিয়ে যান","▶ Resume"):t("⏸ Pause","⏸ Pause"));
   if(snakeBoard!=null)snakeBoard.invalidate();
   handler.removeCallbacks(snakeTick);if(!sPaused)handler.post(snakeTick);});
  restart.setOnClickListener(v->showSnake());
  controls.addView(start);View g1=new View(this);g1.setLayoutParams(new LinearLayout.LayoutParams(dp(8),1));controls.addView(g1);
  controls.addView(snakePauseBtn);View g2=new View(this);g2.setLayoutParams(new LinearLayout.LayoutParams(dp(8),1));controls.addView(g2);
  controls.addView(restart);l.addView(controls);addGap(l,12);
  // D-pad
  LinearLayout dpad=col();dpad.setGravity(Gravity.CENTER_HORIZONTAL);
  dpad.addView(dpadRow(null,"▲",0,null));
  dpad.addView(dpadRow("◀",null,0,"▶"));
  dpad.addView(dpadRow(null,"▼",2,null));
  l.addView(dpad);addGap(l,8);
  TextView hint=tv(t("Board-এ Swipe করেও চালাতে পারবেন। খাবার (🍎) খেলে Score +১০।","You can also swipe on the board. Each food = +10 score."),13,MUTED);
  hint.setGravity(Gravity.CENTER);l.addView(hint);
  scaffold(l,"games");}
 void showSnakeKeep(boolean wasRunning){LinkedList<Point> keepSnake=new LinkedList<>(snake);
  Point keepFood=new Point(food.x,food.y);int keepScore=sScore,keepDir=sDir,keepNext=sNextDir,keepSpeed=sSpeed;
  boolean keepOver=sOver,keepPaused=sPaused,keepRec=sRecorded;
  showSnake();snake=keepSnake;food=keepFood;sScore=keepScore;sDir=keepDir;sNextDir=keepNext;sSpeed=keepSpeed;
  sOver=keepOver;sPaused=keepPaused;sRecorded=keepRec;
  if(snakeScoreTv!=null)snakeScoreTv.setText(snakeScoreText());
  if(snakeBoard!=null)snakeBoard.invalidate();
  if(wasRunning&&!sOver){sRunning=true;sPaused=false;handler.removeCallbacks(snakeTick);handler.post(snakeTick);}}
 LinearLayout dpadRow(String left,String mid,int midDir,String right){
  LinearLayout r=row();r.setGravity(Gravity.CENTER);
  r.addView(dpadBtn(left,3));r.addView(dpadBtn(mid,midDir));r.addView(dpadBtn(right,1));return r;}
 View dpadBtn(String label,int dir){if(label==null){View v=new View(this);v.setLayoutParams(new LinearLayout.LayoutParams(dp(68),dp(60)));return v;}
  Button b=btn(label,false);b.setTextSize(ts(21));b.setPadding(0,0,0,dp(2));b.setMinWidth(dp(62));b.setMinHeight(dp(54));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(62),dp(54));p.setMargins(dp(3),dp(3),dp(3),dp(3));b.setLayoutParams(p);
  b.setOnClickListener(v->{setDir(dir);vibrate(15);});return b;}
 // ---------- Puzzle ----------
 void showPuzzle(){stopTimers();screen="puzzle";backTo=()->showGames();palette();LinearLayout l=col();
  pageTitle(l,t("🧩 Sliding Puzzle","🧩 Sliding Puzzle"),()->showGames());
  LinearLayout sizes=row();
  Button b3=btn("3 × 3",pSize==3);b3.setLayoutParams(weight());b3.setOnClickListener(v->{pSize=3;startPuzzle();showPuzzle();});
  Button b4=btn("4 × 4",pSize==4);b4.setLayoutParams(weight());b4.setOnClickListener(v->{pSize=4;startPuzzle();showPuzzle();});
  sizes.addView(b3);View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(8),1));sizes.addView(g);sizes.addView(b4);l.addView(sizes);addGap(l,10);
  LinearLayout infoCard=card();infoCard.setPadding(dp(14),dp(10),dp(14),dp(10));
  puzzleInfoTv=tv("",16,ACCENT,true);puzzleInfoTv.setGravity(Gravity.CENTER);infoCard.addView(puzzleInfoTv);l.addView(infoCard);
  puzzleGrid=new GridLayout(this);puzzleGrid.setColumnCount(pSize);puzzleGrid.setRowCount(pSize);
  l.addView(puzzleGrid);addGap(l,12);
  LinearLayout controls=row();
  Button shuffle=btn(t("🔀 নতুন করে সাজান (Shuffle)","🔀 Shuffle"),true);shuffle.setLayoutParams(weight());
  shuffle.setOnClickListener(v->{startPuzzle();showPuzzle();});
  Button hint=btn(t("💡 Hint","💡 Hint"),false);hint.setLayoutParams(weight());
  hint.setOnClickListener(v->{if(!hasTier(Gold.TIER_PUZZLE_HINT)){String today=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());
    if(!today.equals(sp().getString("hint_day","")))sp().edit().putString("hint_day",today).putInt("hint_used",0).apply();
    int used=sp().getInt("hint_used",0);
    if(used>=3){goldGate("Puzzle-এ Unlimited Hint (Free-তে দিনে ৩টি)","Unlimited Puzzle hints (free: 3/day)",Gold.TIER_PUZZLE_HINT);return;}
    sp().edit().putInt("hint_used",used+1).apply();}
   alert(t("💡 Hint","💡 Hint"),t("আগে প্রথম সারির সংখ্যাগুলো মেলান, তারপর পরের সারি। শেষ দুই সারি একসাথে ভাবুন। ফাঁকা জায়গার পাশের টাইলেই চাপ দেওয়া যায়।","Solve the first row first, then the next. Think of the last two rows together. Only tiles next to the blank can move."));});
  controls.addView(shuffle);View gg=new View(this);gg.setLayoutParams(new LinearLayout.LayoutParams(dp(8),1));controls.addView(gg);controls.addView(hint);
  l.addView(controls);addGap(l,8);
  TextView best=tv(puzzleBestText(),13,MUTED);best.setGravity(Gravity.CENTER);l.addView(best);
  scaffold(l,"games");
  if(!pStarted||pTiles.length!=pSize*pSize||pWon)startPuzzle();
  renderPuzzle();updatePuzzleInfo();
  handler.removeCallbacks(puzzleTick);if(!pWon)handler.postDelayed(puzzleTick,1000);}
 String puzzleBestText(){int bt=sp().getInt("best_puzzle_time"+pSize,0),bm=sp().getInt("best_puzzle_moves"+pSize,0);
  return bt>0?t("সেরা (","Best (")+num(pSize)+"×"+num(pSize)+"): "+num(bt)+t(" সেকেন্ড, "," sec, ")+num(bm)+t(" Move"," moves")
   :t("এই Size-এ এখনো জেতা হয়নি — শুভকামনা!","Not won at this size yet — good luck!");}
 void startPuzzle(){pStarted=true;int n=pSize*pSize;pTiles=new int[n];for(int i=0;i<n;i++)pTiles[i]=(i+1)%n;
  pMoves=0;pSecs=0;pWon=false;pRecorded=false;
  Random r=new Random();int blank=n-1,prev=-1;
  int shuffles=pSize==3?90:180;
  for(int s=0;s<shuffles;s++){List<Integer> opts=new ArrayList<>();
   int bx=blank%pSize,by=blank/pSize;
   if(bx>0&&blank-1!=prev)opts.add(blank-1);if(bx<pSize-1&&blank+1!=prev)opts.add(blank+1);
   if(by>0&&blank-pSize!=prev)opts.add(blank-pSize);if(by<pSize-1&&blank+pSize!=prev)opts.add(blank+pSize);
   int pick=opts.get(r.nextInt(opts.size()));pTiles[blank]=pTiles[pick];pTiles[pick]=0;prev=blank;blank=pick;}
  if(isPuzzleSolved())startPuzzle();}
 boolean isPuzzleSolved(){for(int i=0;i<pTiles.length-1;i++)if(pTiles[i]!=i+1)return false;return pTiles[pTiles.length-1]==0;}
 void updatePuzzleInfo(){if(puzzleInfoTv!=null)puzzleInfoTv.setText(t("Move: ","Moves: ")+num(pMoves)+"   •   "+t("সময়: ","Time: ")+num(pSecs/60)+":"+String.format(Locale.US,"%02d",pSecs%60));}
 void renderPuzzle(){if(puzzleGrid==null)return;puzzleGrid.removeAllViews();puzzleGrid.setColumnCount(pSize);puzzleGrid.setRowCount(pSize);
  int availDp=(int)(getResources().getDisplayMetrics().widthPixels/getResources().getDisplayMetrics().density)-32-6*pSize;
  int tileDp=Math.max(48,Math.min(pSize==3?96:74,availDp/pSize));
  for(int i=0;i<pTiles.length;i++){final int idx=i;int val=pTiles[i];
   Button b=new Button(this);b.setAllCaps(false);b.setTextSize(ts(pSize==3?28:22));b.setTypeface(Typeface.DEFAULT_BOLD);
   GridLayout.LayoutParams p=new GridLayout.LayoutParams();p.width=dp(tileDp);p.height=dp(tileDp);p.setMargins(dp(3),dp(3),dp(3),dp(3));b.setLayoutParams(p);
   b.setStateListAnimator(null);b.setElevation(dp(val==0?0:5));
   if(val==0){b.setText("");b.setBackground(modernGrad(BG,blend(BG,CARD,0.55f),18,1,LINE));b.setEnabled(false);}
   else{boolean correct=val==idx+1;b.setText(num(val));b.setTextColor(correct?ONACCENT:TEXT);
    Drawable tile=correct?modernGrad(blend(ACCENT,0xFFFFFFFF,0.18f),shade(ACCENT,0.82f),18,1,blend(ACCENT,0xFFFFFFFF,0.35f))
     :modernGrad(blend(CARD2,0xFF7C3AED,0.28f),CARD,18,1,blend(LINE,0xFFC084FC,0.45f));
    b.setBackground(ripple(tile,blend(ACCENT,0x00000000,0.5f)));
    b.setOnClickListener(v->tapPuzzle(idx));}
   puzzleGrid.addView(b);}
  // center grid
  LinearLayout.LayoutParams gp=new LinearLayout.LayoutParams(-2,-2);gp.gravity=Gravity.CENTER_HORIZONTAL;puzzleGrid.setLayoutParams(gp);}
 void tapPuzzle(int idx){if(pWon)return;int blank=-1;for(int i=0;i<pTiles.length;i++)if(pTiles[i]==0)blank=i;
  int bx=blank%pSize,by=blank/pSize,x=idx%pSize,y=idx/pSize;
  if(Math.abs(bx-x)+Math.abs(by-y)!=1){vibrate(40);return;}
  pTiles[blank]=pTiles[idx];pTiles[idx]=0;pMoves++;vibrate(15);renderPuzzle();updatePuzzleInfo();
  if(isPuzzleSolved()){pWon=true;handler.removeCallbacks(puzzleTick);feedback(true);
   int base=pSize==3?100:200;int points=Math.max(30,base-Math.min(60,pSecs/2)-Math.min(40,pMoves/3));
   if(!pRecorded){pRecorded=true;recordGame("puzzle",points,points);
    SharedPreferences.Editor e=sp().edit();e.putInt("puzzle_wins",sp().getInt("puzzle_wins",0)+1);
    int bt=sp().getInt("best_puzzle_time"+pSize,0);if(bt==0||pSecs<bt)e.putInt("best_puzzle_time"+pSize,pSecs);
    int bm=sp().getInt("best_puzzle_moves"+pSize,0);if(bm==0||pMoves<bm)e.putInt("best_puzzle_moves"+pSize,pMoves);
    e.apply();}
   celebrate(t("🎉 Puzzle জিতেছেন!","🎉 Puzzle Solved!"),
    t("সময়: ","Time: ")+num(pSecs)+t(" সেকেন্ড"," sec")+"\nMove: "+num(pMoves)+"\n"+t("পেয়েছেন ","Earned ")+num(points)+t(" Points"," points")+"\n"+t("মোট Points: ","Total: ")+num(totalPoints()),
    ()->{startPuzzle();showPuzzle();});}}
 // ---------- Quiz ----------
 String qCategory="all";boolean qHard=false;
 Map<String,LinearLayout> qCatRows=new LinkedHashMap<>(),qModeRows=new LinkedHashMap<>(),qCountRows=new LinkedHashMap<>();
 Map<String,String> qCatBaseSub=new LinkedHashMap<>(),qModeBaseSub=new LinkedHashMap<>(),qCountBaseSub=new LinkedHashMap<>();
 List<Button> qStartBtns=new ArrayList<>();
 TextView qSelectionInfo;
 static final int[] QUIZ_COUNTS={5,10,15,20,30};
 int quizQuestionCount(){int n=sp().getInt("quiz_question_count",10);
  for(int c:QUIZ_COUNTS)if(c==n)return n;return 10;}
 int quizRoundSize(){return Math.min(quizQuestionCount(),Math.max(1,quizCountFor(qCategory)));}
 int quizCountFor(String key){
  if(key.startsWith("gold:")){String want=key.substring(5);int n=0;for(QuizData.Q q:GoldQuizData.ALL)if(want.equals("all")||want.equals(q.catEn))n++;return n;}
  if(key.equals("all"))return QuizData.ALL.size();
  int n=0;for(QuizData.Q q:QuizData.ALL)if(key.equals(q.catEn))n++;return n;}
 void refreshQuizSelection(){
  for(Map.Entry<String,LinearLayout> e:qCatRows.entrySet()){
   boolean sel=e.getKey().equals(qCategory);LinearLayout r=e.getValue();TextView sub=(TextView)r.getTag();
   if(sub!=null)sub.setText((sel?t("✅ বাছাই করা আছে • ","✅ Selected • "):"")+qCatBaseSub.getOrDefault(e.getKey(),""));
   r.setBackground(ripple(modernGrad(sel?blend(CARD2,ACCENT,0.30f):blend(CARD,0xFFFFFFFF,0.04f),sel?blend(CARD,ACCENT,0.16f):CARD,20,sel?2:1,sel?ACCENT:LINE),blend(ACCENT,0x00000000,0.5f)));}
  for(Map.Entry<String,LinearLayout> e:qModeRows.entrySet()){
   boolean sel=("hard".equals(e.getKey())==qHard);LinearLayout r=e.getValue();TextView sub=(TextView)r.getTag();
   if(sub!=null)sub.setText((sel?t("✅ চালু আছে • ","✅ On • "):"")+qModeBaseSub.getOrDefault(e.getKey(),""));
   r.setBackground(ripple(modernGrad(sel?blend(CARD2,ACCENT,0.30f):blend(CARD,0xFFFFFFFF,0.04f),sel?blend(CARD,ACCENT,0.16f):CARD,20,sel?2:1,sel?ACCENT:LINE),blend(ACCENT,0x00000000,0.5f)));}
  for(Map.Entry<String,LinearLayout> e:qCountRows.entrySet()){
   boolean sel=Integer.parseInt(e.getKey())==quizQuestionCount();LinearLayout r=e.getValue();TextView sub=(TextView)r.getTag();
   if(sub!=null)sub.setText((sel?t("✅ বাছাই করা আছে • ","✅ Selected • "):"")+qCountBaseSub.getOrDefault(e.getKey(),""));
   r.setBackground(ripple(modernGrad(sel?blend(CARD2,ACCENT,0.30f):blend(CARD,0xFFFFFFFF,0.04f),sel?blend(CARD,ACCENT,0.16f):CARD,20,sel?2:1,sel?ACCENT:LINE),blend(ACCENT,0x00000000,0.5f)));}
  int available=quizCountFor(qCategory),round=quizRoundSize();
  if(qSelectionInfo!=null)qSelectionInfo.setText(t("বাছাই করা Category-তে ","")+num(available)
   +t("টি প্রশ্ন আছে • এই রাউন্ডে আসবে "," questions in this category • This round: ")+num(round)+t("টি প্রশ্ন"," questions")
   +(round<quizQuestionCount()?t(" (Category-তে এর বেশি প্রশ্ন নেই)"," (category has no more)"): "")
   +(quizHardActive()?t(" • 🔥 Hard Mode"," • 🔥 Hard Mode"):""));
  for(Button b:qStartBtns)b.setText(t("▶ ","▶ ")+num(round)+t("টি প্রশ্নের Quiz শুরু করুন","-question Quiz — Start"));}
 void showQuizStart(){stopTimers();screen="quizstart";backTo=()->showGames();palette();LinearLayout l=col();
  qCatRows.clear();qModeRows.clear();qCountRows.clear();qCatBaseSub.clear();qModeBaseSub.clear();qCountBaseSub.clear();qStartBtns.clear();
  pageTitle(l,"🧠 Quiz",()->showGames());
  LinearLayout c=card();c.setBackground(modernGrad(0xFF075985,0xFF0B4229,28,1,0xFF38BDF8));c.setElevation(dp(8));
  c.addView(chip(t("🇧🇩 বাংলাদেশ + 🌍 বিশ্ব • সাম্প্রতিক তথ্যসহ","🇧🇩 Bangladesh + 🌍 World • Recent facts"),0xFF7DD3FC));
  addGap(c,10);
  c.addView(tv(t("বাংলা সাধারণ জ্ঞান","Bangla General Knowledge"),23,0xFFFFFFFF,true));
  c.addView(tv(t("মোট ","")+num(QuizData.ALL.size())+t("টি প্রশ্ন"," questions")+(hasTier(Gold.TIER_QUIZ_EXTRA)?" + "+num(GoldQuizData.ALL.size())+t("টি Gold প্রশ্ন ⭐"," Gold questions ⭐"):"")
   +t("\nরাউন্ডে কয়টি প্রশ্ন খেলবেন নিচে বাছুন • প্রতি প্রশ্নে ২০ সেকেন্ড • দ্রুত সঠিক উত্তরে বোনাস\nসেরা Score: ","\nChoose how many questions per round below • 20 sec each • fast answers = bonus\nBest score: ")+num(sp().getInt("best_quiz",0))
   +t("  •  Quiz Points: ","  •  Quiz points: ")+num(gamePoints("quiz")),14,0xFFE0F2FE));
  l.addView(c);
  // Start is visible immediately; category/mode taps update in place below.
  Button startTop=btn(t("▶ এখনই Quiz শুরু করুন","▶ Start Quiz Now"),true);startTop.setTextSize(ts(17));
  startTop.setOnClickListener(v->{feedback(true);startQuiz();});l.addView(startTop);qStartBtns.add(startTop);addGap(l,8);
  qSelectionInfo=tv("",13,ACCENT,true);qSelectionInfo.setGravity(Gravity.CENTER);l.addView(qSelectionInfo);
  section(l,t("❓ কয়টি প্রশ্ন খেলবেন?","❓ How many questions?"));
  for(int qc:QUIZ_COUNTS){final int count=qc;
   String base=t("প্রতি প্রশ্নে ২০ সেকেন্ড","20 seconds per question")
    +(count==5?t(" • ছোট্ট রাউন্ড"," • Quick round"):count==10?t(" • সাধারণ রাউন্ড"," • Standard round")
     :count==30?t(" • লম্বা রাউন্ড, বেশি Points-এর সুযোগ"," • Long round, more points to earn"):"");
   qCountBaseSub.put(String.valueOf(count),base);
   LinearLayout r=menuRow(l,"❓",num(count)+t("টি প্রশ্ন"," questions"),base,
    ()->{sp().edit().putInt("quiz_question_count",count).apply();refreshQuizSelection();});
   qCountRows.put(String.valueOf(count),r);}
  section(l,t("Category বাছুন","Choose Category"));
  LinkedHashMap<String,String> cats=new LinkedHashMap<>();
  cats.put("all",t("🌐 সব Category","🌐 All Categories"));
  // Recent categories first, then the rest in data order.
  for(String wanted:new String[]{"Recent Bangladesh","Recent World"})
   for(QuizData.Q q:QuizData.ALL)if(wanted.equals(q.catEn))cats.put(q.catEn,(bn()?q.catBn:q.catEn));
  for(QuizData.Q q:QuizData.ALL)cats.put(q.catEn,(bn()?q.catBn:q.catEn));
  for(Map.Entry<String,String> e:cats.entrySet()){final String key=e.getKey();
   String icon=key.equals("Recent Bangladesh")?"🇧🇩":key.equals("Recent World")?"🌍":key.equals("all")?"🌐":"📚";
   String base=num(quizCountFor(key))+t("টি প্রশ্ন"," questions");qCatBaseSub.put(key,base);
   LinearLayout r=menuRow(l,icon,e.getValue(),base,()->{qCategory=key;refreshQuizSelection();});
   qCatRows.put(key,r);}
  section(l,t("⭐ Gold Category (Premium)","⭐ Gold Categories (Premium)"));
  LinkedHashMap<String,String> gcats=new LinkedHashMap<>();
  for(QuizData.Q q:GoldQuizData.ALL)gcats.put("gold:"+q.catEn,(bn()?q.catBn:q.catEn));
  gcats.put("gold:all",t("👑 সব Gold প্রশ্ন","👑 All Gold Questions"));
  for(Map.Entry<String,String> e:gcats.entrySet()){final String key=e.getKey();
   String base=num(quizCountFor(key))+t("টি প্রশ্ন"," questions")
    +(hasTier(Gold.TIER_QUIZ_EXTRA)?t(" • Gold Member-দের জন্য খোলা (১ মাস থেকে)"," • Open for Gold Members (from 1 month)"):t(" • 🔒 ১ মাস থেকে Gold — Code সম্পূর্ণ ফ্রি"," • 🔒 Gold from 1 month — code is completely free"));
   qCatBaseSub.put(key,base);
   LinearLayout r=menuRow(l,"👑",e.getValue(),base,
    ()->{if(!hasTier(Gold.TIER_QUIZ_EXTRA)){goldGate(t("Gold Quiz Category: ","Gold quiz category: ")+e.getValue(),e.getValue(),Gold.TIER_QUIZ_EXTRA);return;}qCategory=key;refreshQuizSelection();});
   qCatRows.put(key,r);}
  section(l,t("Mode","Mode"));
  qModeBaseSub.put("normal",t("প্রতি প্রশ্নে ২০ সেকেন্ড, ১টি 50/50 Lifeline","20 sec/question, one 50/50 lifeline"));
  qModeRows.put("normal",menuRow(l,"😊",t("সাধারণ Mode","Normal Mode"),qModeBaseSub.get("normal"),()->{qHard=false;refreshQuizSelection();}));
  qModeBaseSub.put("hard",hasTier(Gold.TIER_QUIZ_HARD)?t("প্রতি প্রশ্নে ১০ সেকেন্ড, দ্বিগুণ Points, Unlimited Lifeline","10 sec/question, double points, unlimited lifelines")
   :t("🔒 ৬ মাস থেকে Gold — Code সম্পূর্ণ ফ্রি","🔒 Gold from 6 months — code is completely free"));
  qModeRows.put("hard",menuRow(l,"🔥",t("Hard Mode ⭐","Hard Mode ⭐"),qModeBaseSub.get("hard"),
   ()->{if(!hasTier(Gold.TIER_QUIZ_HARD)){goldGate("Quiz Hard Mode","Quiz Hard Mode",Gold.TIER_QUIZ_HARD);return;}qHard=true;refreshQuizSelection();}));
  addGap(l,8);
  Button start=btn(t("▶ Quiz শুরু করুন","▶ Start Quiz"),true);start.setTextSize(ts(17));
  start.setOnClickListener(v->{feedback(true);startQuiz();});l.addView(start);qStartBtns.add(start);
  scaffold(l,"games");refreshQuizSelection();}
 void startQuiz(){List<QuizData.Q> pool=new ArrayList<>();
  if(qCategory.startsWith("gold:")){if(!hasTier(Gold.TIER_QUIZ_EXTRA)){goldGate("Gold Quiz","Gold Quiz",Gold.TIER_QUIZ_EXTRA);return;}
   String want=qCategory.substring(5);
   for(QuizData.Q q:GoldQuizData.ALL)if(want.equals("all")||want.equals(q.catEn))pool.add(q);
   sp().edit().putBoolean("badge_goldquiz",true).apply();}
  else for(QuizData.Q q:QuizData.ALL)if(qCategory.equals("all")||qCategory.equals(q.catEn))pool.add(q);
  if(pool.isEmpty())pool.addAll(QuizData.ALL);
  Collections.shuffle(pool);qRound=new ArrayList<>(pool.subList(0,Math.min(quizQuestionCount(),pool.size())));
  qIdx=0;qScore=0;qCorrect=0;qLife=false;qRecorded=false;showQuizQuestion();}
 List<Integer> qOrder=new ArrayList<>();List<Button> qBtns=new ArrayList<>();Button qLifeBtn;TextView quizHeadTv;
 void showQuizQuestion(){stopTimers();screen="quiz";backTo=()->showQuizStart();palette();qAnswered=false;
  qTime=quizHardActive()?10:20;
  QuizData.Q q=qRound.get(qIdx);
  qOrder=new ArrayList<>(Arrays.asList(0,1,2,3));Collections.shuffle(qOrder);
  LinearLayout l=col();pageTitle(l,"🧠 Quiz",()->{confirm(t("Quiz ছাড়বেন?","Quit quiz?"),t("এই রাউন্ডের Score Save হবে না।","This round's score won't be saved."),()->showQuizStart());});
  quizHeadTv=tv(t("প্রশ্ন ","Question ")+num(qIdx+1)+"/"+num(qRound.size())+"  •  "+(bn()?q.catBn:q.catEn)
   +"  •  Score: "+num(qScore)+(quizHardActive()?"  •  🔥 Hard":""),15,ACCENT,true);l.addView(quizHeadTv);addGap(l,8);
  LinearLayout timerRow=row();quizTimerTv=tv("",15,TEXT,true);timerRow.addView(quizTimerTv);
  quizBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);quizBar.setMax(quizHardActive()?10:20);quizBar.setProgress(qTime);
  quizBar.getProgressDrawable().setColorFilter(ACCENT,PorterDuff.Mode.SRC_IN);
  LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-2,1f);bp.setMargins(dp(12),0,0,0);quizBar.setLayoutParams(bp);timerRow.addView(quizBar);
  l.addView(timerRow);addGap(l,12);
  LinearLayout qc=card();qc.setBackground(modernGrad(blend(CARD,0xFF0284C7,0.30f),CARD,26,1,blend(LINE,0xFF38BDF8,0.55f)));qc.setElevation(dp(7));
  qc.addView(chip(bn()?q.catBn:q.catEn,0xFF38BDF8));addGap(qc,10);
  qc.addView(tv(bn()?q.qBn:q.qEn,21,TEXT,true));l.addView(qc);
  qBtns.clear();String[] opts=bn()?q.bn:q.en;
  String[] letters={"ক","খ","গ","ঘ"};String[] lettersEn={"A","B","C","D"};
  for(int i=0;i<4;i++){final int optIdx=qOrder.get(i);
   Button b=btn((bn()?letters[i]:lettersEn[i])+"   "+opts[optIdx],false);
   b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);b.setPadding(dp(18),dp(14),dp(18),dp(14));b.setMinHeight(dp(62));b.setTextSize(ts(16));
   LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(11));b.setLayoutParams(p);
   b.setOnClickListener(v->answerQuiz(optIdx,b));qBtns.add(b);l.addView(b);}
  qLifeBtn=btn(hasTier(Gold.TIER_LIFELINE)?t("⭐ 50/50 Lifeline (Unlimited)","⭐ 50/50 Lifeline (Unlimited)")
   :(qLife?t("50/50 Lifeline ব্যবহার হয়ে গেছে","50/50 Lifeline used"):t("🆘 50/50 Lifeline (১ বার)","🆘 50/50 Lifeline (once)")),false);
  qLifeBtn.setEnabled(hasTier(Gold.TIER_LIFELINE)||!qLife);
  qLifeBtn.setOnClickListener(v->{if(qAnswered)return;if(!hasTier(Gold.TIER_LIFELINE)&&qLife)return;qLife=true;
   List<Button> wrong=new ArrayList<>();
   for(int i=0;i<4;i++)if(qOrder.get(i)!=0)wrong.add(qBtns.get(i));
   Collections.shuffle(wrong);wrong.get(0).setVisibility(View.INVISIBLE);wrong.get(1).setVisibility(View.INVISIBLE);
   if(!hasTier(Gold.TIER_LIFELINE)){qLifeBtn.setEnabled(false);qLifeBtn.setText(t("50/50 Lifeline ব্যবহার হয়ে গেছে","50/50 Lifeline used"));}
   feedback(true);});
  l.addView(qLifeBtn);
  scaffold(l,"games");updateQuizTimer();
  handler.removeCallbacks(quizTick);handler.postDelayed(quizTick,1000);}
 void updateQuizTimer(){if(quizTimerTv!=null)quizTimerTv.setText("⏱ "+num(qTime));
  if(quizBar!=null)quizBar.setProgress(Math.max(0,qTime));}
 void answerQuiz(int optIdx,Button clicked){if(qAnswered)return;qAnswered=true;handler.removeCallbacks(quizTick);
  QuizData.Q q=qRound.get(qIdx);boolean correct=optIdx==0;
  for(int i=0;i<4;i++){Button b=qBtns.get(i);b.setEnabled(false);
   if(qOrder.get(i)==0){b.setBackground(modernGrad(0xFF34D399,0xFF059669,20,1,0xFFA7F3D0));b.setTextColor(0xFFFFFFFF);}
   else if(b==clicked){b.setBackground(modernGrad(0xFFF87171,0xFFDC2626,20,1,0xFFFECACA));b.setTextColor(0xFFFFFFFF);}}
  if(correct){int pts=10+Math.max(0,qTime/2);if(quizHardActive())pts*=2;qScore+=pts;qCorrect++;feedback(true);
   toast(t("✅ সঠিক! +","✅ Correct! +")+num(pts));}
  else{feedback(false);toast(optIdx==-1?t("⏱ সময় শেষ! সঠিক উত্তর সবুজে দেখানো হয়েছে।","⏱ Time up! Correct answer shown in green.")
   :t("❌ ভুল। সঠিক উত্তর সবুজে দেখানো হয়েছে।","❌ Wrong. Correct answer shown in green."));}
  handler.postDelayed(()->{if(!"quiz".equals(screen))return;qIdx++;
   if(qIdx>=qRound.size())finishQuiz();else showQuizQuestion();},1300);}
 void finishQuiz(){screen="quizresult";stopTimers();
  if(!qRecorded){qRecorded=true;recordGame("quiz",qScore,qScore);}
  String msg=t("সঠিক উত্তর: ","Correct: ")+num(qCorrect)+"/"+num(qRound.size())
   +"\nScore: "+num(qScore)+"\n"+t("সেরা Score: ","Best score: ")+num(sp().getInt("best_quiz",0))
   +"\n"+t("মোট Points: ","Total points: ")+num(totalPoints())+" (Level "+num(level())+")"
   +(qCorrect*5>=qRound.size()*4?t("\n🌟 অসাধারণ!"," \n🌟 Excellent!"):qCorrect*2>=qRound.size()?t("\n👍 ভালো করেছেন!","\n👍 Well done!"):t("\n💪 আবার চেষ্টা করুন, পারবেন!","\n💪 Try again, you can do it!"));
  if(qCorrect*5>=qRound.size()*4||qScore>=sp().getInt("best_quiz",0))celebrate(t("🧠 Quiz শেষ!","🧠 Quiz Finished!"),msg,()->startQuiz());
  else new AlertDialog.Builder(this,dlgTheme()).setTitle(t("🧠 Quiz শেষ!","🧠 Quiz Finished!")).setMessage(msg)
   .setPositiveButton(t("আবার খেলুন","Play Again"),(d,w)->startQuiz())
   .setNeutralButton("Category",(d,w)->showQuizStart())
   .setNegativeButton(t("হোম","Home"),(d,w)->showHome()).setCancelable(false).show();}
 // ---------- Fruit Catch ----------
 String fruitInfoText(){return t("Score: ","Score: ")+num(fScore)
  +"  •  "+t("সময়: ","Time: ")+num(Math.max(0,(fTimeMs+999)/1000))+t(" সেকেন্ড"," sec")
  +"  •  "+"❤️".repeat(Math.max(0,fLives))
  +"  •  Combo ×"+num(fCombo);}
 void showFruit(){stopTimers();screen="fruit";backTo=()->showGames();palette();LinearLayout l=col();
  pageTitle(l,t("🍎 Fruit Catch (ফল ধরুন)","🍎 Fruit Catch"),()->showGames());
  LinearLayout c=card();c.setBackground(modernGrad(0xFF7C2D12,0xFFB45309,28,1,0xFFFBBF24));c.setElevation(dp(8));
  c.addView(chip(t("🍎 ফল ধরুন • ⭐ বোনাস • 💣 এড়ান","🍎 Catch fruit • ⭐ bonus • Dodge 💣"),0xFFFDE68A));addGap(c,10);
  c.addView(tv(t("পড়ন্ত ফল ঝুড়িতে ধরুন!","Catch the falling fruit!"),23,0xFFFFFFFF,true));
  c.addView(tv(t("Board-এ আঙুল সরালেই ঝুড়ি নড়বে। ৪৫ সেকেন্ড, ৩টি জীবন। ফল মিস বা 💣 ধরলে জীবন কমবে, পরপর ধরলে Combo বোনাস!\nসেরা Score: ","Drag on the board to move the basket. 45 seconds, 3 lives. Missing fruit or catching 💣 costs a life; catching in a row earns combo bonus!\nBest score: ")
   +num(sp().getInt("best_fruit",0))+t("  •  Fruit Catch Points: ","  •  Fruit Catch points: ")+num(gamePoints("fruit")),14,0xFFFFEDD5));
  l.addView(c);
  section(l,t("Speed বাছুন","Choose Speed"));
  LinearLayout speeds=row();String[] speedNames={t("😊 সাধারণ","😊 Normal"),t("⚡ দ্রুত","⚡ Fast"),t("🚀 Turbo ⭐","🚀 Turbo ⭐")};
  for(int i=0;i<3;i++){final int idx=i;Button b=btn(speedNames[i],fSpeedLevel==i);b.setLayoutParams(weight());
   b.setOnClickListener(v->{if(idx==2&&!hasTier(Gold.TIER_FRUIT_TURBO)){goldGate("Fruit Catch Turbo Speed","Fruit Catch Turbo speed",Gold.TIER_FRUIT_TURBO);return;}
    fSpeedLevel=idx;showFruit();});
   speeds.addView(b);if(i<2){View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(6),1));speeds.addView(g);}}
  l.addView(speeds);addGap(l,10);
  fruitInfoTv=tv(fRunning||fOver?fruitInfoText():t("Score: ০  •  সময়: ৪৫ সেকেন্ড  •  ❤️❤️❤️  •  Combo ×০","Score: 0  •  Time: 45 sec  •  ❤️❤️❤️  •  Combo ×0"),15,ACCENT,true);
  fruitInfoTv.setGravity(Gravity.CENTER);l.addView(fruitInfoTv);addGap(l,8);
  fruitBoard=new View(this){
   protected void onMeasure(int w,int h){setMeasuredDimension(MeasureSpec.getSize(w),dp(430));}
   protected void onDraw(Canvas cv){super.onDraw(cv);float W=getWidth(),H=getHeight();
    Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
    p.setShader(new LinearGradient(0,0,0,H,0xFF0EA5E9,0xFF14532D,Shader.TileMode.CLAMP));
    cv.drawRoundRect(0,0,W,H,dp(26),dp(26),p);p.setShader(null);
    p.setColor(0xFFFFD700);cv.drawCircle(W*0.86f,H*0.10f,dp(24),p);
    p.setColor(0xAAFFFFFF);
    for(float[] cloud:new float[][]{{0.16f,0.10f},{0.55f,0.06f},{0.34f,0.17f}}){
     cv.drawCircle(W*cloud[0],H*cloud[1],dp(17),p);cv.drawCircle(W*cloud[0]+dp(20),H*cloud[1]+dp(3),dp(13),p);
     cv.drawCircle(W*cloud[0]-dp(20),H*cloud[1]+dp(4),dp(12),p);}
    p.setColor(0xFF166534);cv.drawOval(-W*0.25f,H*0.82f,W*0.65f,H*1.18f,p);
    p.setColor(0xFF15803D);cv.drawOval(W*0.38f,H*0.86f,W*1.25f,H*1.20f,p);
    p.setTextAlign(Paint.Align.CENTER);
    for(FruitItem it:fruitItems){p.setTextSize(dp(it.kind==1?38:42));
     cv.drawText(it.emoji,it.x*W,it.y*H,p);}
    float bx=basketX*W,by=H*0.94f;
    p.setColor(0x66000000);cv.drawOval(bx-dp(42),by-dp(8),bx+dp(42),by+dp(10),p);
    p.setTextSize(dp(64));cv.drawText("🧺",bx,by,p);
    if(!fRunning&&!fOver){p.setColor(0xAA02140C);cv.drawRoundRect(0,H*0.36f,W,H*0.62f,dp(24),dp(24),p);
     p.setColor(0xFFFFFFFF);p.setTextSize(dp(24));p.setTypeface(Typeface.DEFAULT_BOLD);
     cv.drawText(bn()?"▶ শুরু চাপুন":"▶ Press Start",W/2f,H*0.48f,p);
     p.setTextSize(dp(15));p.setTypeface(Typeface.DEFAULT);
     cv.drawText(bn()?"আঙুল সরিয়ে ঝুড়ি নাড়ান":"Drag to move the basket",W/2f,H*0.56f,p);}
    if(fPaused&&fRunning){p.setColor(0xAA02140C);cv.drawRoundRect(0,H*0.36f,W,H*0.62f,dp(24),dp(24),p);
     p.setColor(0xFFFFFFFF);p.setTextSize(dp(26));p.setTypeface(Typeface.DEFAULT_BOLD);
     cv.drawText(bn()?"⏸ থামানো আছে":"⏸ Paused",W/2f,H*0.52f,p);}}
   public boolean onTouchEvent(MotionEvent e){
    if(e.getAction()==MotionEvent.ACTION_DOWN||e.getAction()==MotionEvent.ACTION_MOVE){
     if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);
     basketX=Math.max(0.08f,Math.min(0.92f,e.getX()/Math.max(1,getWidth())));invalidate();return true;}
    if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){
     if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);return true;}
    return super.onTouchEvent(e);}};
  fruitBoard.setElevation(dp(8));l.addView(fruitBoard);addGap(l,10);
  LinearLayout controls=row();
  Button left=btn("◀",false);left.setTextSize(ts(22));left.setLayoutParams(weight());
  left.setOnClickListener(v->{basketX=Math.max(0.08f,basketX-0.14f);if(fruitBoard!=null)fruitBoard.invalidate();});
  fruitPauseBtn=btn(fPaused?t("▶ চালিয়ে যান","▶ Resume"):t("⏸ থামান","⏸ Pause"),false);fruitPauseBtn.setLayoutParams(weight());
  fruitPauseBtn.setOnClickListener(v->{if(!fRunning||fOver)return;fPaused=!fPaused;
   fruitPauseBtn.setText(fPaused?t("▶ চালিয়ে যান","▶ Resume"):t("⏸ থামান","⏸ Pause"));
   handler.removeCallbacks(fruitTick);if(!fPaused)handler.postDelayed(fruitTick,50);
   if(fruitBoard!=null)fruitBoard.invalidate();});
  Button right=btn("▶",false);right.setTextSize(ts(22));right.setLayoutParams(weight());
  right.setOnClickListener(v->{basketX=Math.min(0.92f,basketX+0.14f);if(fruitBoard!=null)fruitBoard.invalidate();});
  controls.addView(left);View cg1=new View(this);cg1.setLayoutParams(new LinearLayout.LayoutParams(dp(6),1));controls.addView(cg1);
  controls.addView(fruitPauseBtn);View cg2=new View(this);cg2.setLayoutParams(new LinearLayout.LayoutParams(dp(6),1));controls.addView(cg2);
  controls.addView(right);l.addView(controls);addGap(l,8);
  Button start=btn(fOver||fScore>0?t("↻ আবার খেলুন","↻ Play Again"):t("▶ খেলা শুরু করুন","▶ Start Game"),true);
  start.setTextSize(ts(17));start.setOnClickListener(v->{feedback(true);startFruit();});l.addView(start);
  scaffold(l,"games");}
 void startFruit(){fruitItems.clear();fScore=0;fLives=3;fCombo=0;fBestCombo=0;fCaught=0;fMissed=0;
  fTimeMs=45000;fSpawnMs=0;basketX=0.5f;fOver=false;fRecorded=false;fPaused=false;fRunning=true;
  showFruit();fRunning=true;fPaused=false;
  if(fruitInfoTv!=null)fruitInfoTv.setText(fruitInfoText());
  if(fruitBoard!=null)fruitBoard.invalidate();
  handler.removeCallbacks(fruitTick);handler.postDelayed(fruitTick,50);}
 void spawnFruit(){int roll=fruitRandom.nextInt(100);String emoji;int points,kind=0;
  if(roll<8){emoji="💣";points=0;kind=2;}
  else if(roll<15){emoji="⭐";points=25;kind=1;}
  else{String[] fruits={"🍎","🍌","🍊","🍇","🍓","🥭","🍉","🍍"};
   int[] values={10,10,10,15,15,15,20,20};int i=fruitRandom.nextInt(fruits.length);
   emoji=fruits[i];points=values[i];}
  float base=fSpeedLevel==0?0.16f:fSpeedLevel==1?0.22f:0.30f;
  float speed=base+fruitRandom.nextFloat()*0.07f;
  fruitItems.add(new FruitItem(0.08f+fruitRandom.nextFloat()*0.84f,speed,emoji,points,kind));}
 void stepFruit(int dtMs){fTimeMs-=dtMs;fSpawnMs-=dtMs;
  int spawnEvery=fSpeedLevel==0?680:fSpeedLevel==1?540:420;
  if(fSpawnMs<=0){spawnFruit();fSpawnMs=spawnEvery;}
  Iterator<FruitItem> it=fruitItems.iterator();
  while(it.hasNext()){FruitItem item=it.next();item.y+=item.speed*dtMs/1000f;
   boolean atBasket=item.y>=0.88f&&item.y<=0.99f&&Math.abs(item.x-basketX)<=0.12f;
   if(atBasket){it.remove();
    if(item.kind==2){fLives--;fCombo=0;fScore=Math.max(0,fScore-20);feedback(false);
     toast(t("💣 বোমা! জীবন কমলো","💣 Bomb! You lost a life"));}
    else{fCaught++;fCombo++;fBestCombo=Math.max(fBestCombo,fCombo);
     int bonus=fCombo%5==0?10:0;fScore+=item.points+bonus;feedback(true);
     if(item.kind==1)toast(t("⭐ বোনাস +","⭐ Bonus +")+num(item.points));
     else if(bonus>0)toast(t("🔥 Combo বোনাস +","🔥 Combo bonus +")+num(bonus));}}
   else if(item.y>1.02f){it.remove();
    if(item.kind==0){fMissed++;fLives--;fCombo=0;feedback(false);
     toast(t("😢 ফল মিস! জীবন কমলো","😢 Missed fruit! You lost a life"));}}}
  if(fruitInfoTv!=null)fruitInfoTv.setText(fruitInfoText());
  if(fruitBoard!=null)fruitBoard.invalidate();
  if(fLives<=0||fTimeMs<=0)finishFruit();}
 void finishFruit(){if(fOver)return;fOver=true;fRunning=false;handler.removeCallbacks(fruitTick);
  SharedPreferences.Editor e=sp().edit();
  if(fCaught>sp().getInt("best_fruit_caught",0))e.putInt("best_fruit_caught",fCaught);
  if(fBestCombo>sp().getInt("best_fruit_combo",0))e.putInt("best_fruit_combo",fBestCombo);
  e.apply();
  if(!fRecorded){fRecorded=true;recordGame("fruit",fScore,fScore);}
  String msg=t("ধরেছেন: ","Caught: ")+num(fCaught)+t("টি ফল"," fruit")
   +"\n"+t("সেরা Combo: ×","Best combo: ×")+num(fBestCombo)
   +"\nScore: "+num(fScore)+"\n"+t("সেরা Score: ","Best score: ")+num(sp().getInt("best_fruit",0))
   +"\n"+t("Fruit Catch Points: ","Fruit Catch points: ")+num(gamePoints("fruit"))
   +"\n"+t("মোট Points: ","Total points: ")+num(totalPoints())+" (Level "+num(level())+")";
  if(fruitBoard!=null)fruitBoard.invalidate();
  if(fScore>=150||fScore>=sp().getInt("best_fruit",0)&&fScore>0)
   celebrate(t("🍎 Fruit Catch শেষ!","🍎 Fruit Catch Finished!"),msg,()->startFruit());
  else new AlertDialog.Builder(this,dlgTheme()).setTitle(t("🍎 Fruit Catch শেষ!","🍎 Fruit Catch Finished!")).setMessage(msg)
   .setPositiveButton(t("আবার খেলুন","Play Again"),(d,w)->startFruit())
   .setNegativeButton(t("হোম","Home"),(d,w)->showHome()).setCancelable(false).show();}
 // ---------- Gold Member ----------
 Map<String,LinearLayout> goldDurationRows=new LinkedHashMap<>();
 String goldDurationKey(){String k=sp().getString("gold_duration","lifetime");
  return Arrays.asList("1m","3m","6m","1y","lifetime").contains(k)?k:"lifetime";}
 String goldDurationLabel(String key){
  switch(key){case "1m":return t("১ মাস","1 month");case "3m":return t("৩ মাস","3 months");
   case "6m":return t("৬ মাস","6 months");case "1y":return t("১ বছর","1 year");
   default:return t("Lifetime (আজীবন)","Lifetime");}}
 int durationTier(String key){switch(key){case "1m":return 1;case "3m":return 2;
  case "6m":return 3;case "1y":return 4;default:return 5;}}
 String durationSummary(String key){switch(key){
  case "1m":return t("Extra Quiz প্রশ্ন • Unlimited Puzzle Hint • Gold Badge","Extra quiz questions • Unlimited Puzzle hints • Gold badge");
  case "3m":return t("১ মাসের সব + Unlimited Lifeline • Snake Extreme • Fruit Catch Turbo","All of 1 month + Unlimited lifelines • Snake Extreme • Fruit Catch Turbo");
  case "6m":return t("৩ মাসের সব + Quiz Hard (দ্বিগুণ Points) • Neon Teal Accent","All of 3 months + Quiz Hard (double points) • Neon Teal accent");
  case "1y":return t("৬ মাসের সব + Royal Purple Theme • Royal Gold Accent","All of 6 months + Royal Purple theme • Royal Gold accent");
  default:return t("সব Feature আজীবন + Ocean Theme • Hot Pink Accent • Lifetime Badge","All features for life + Ocean theme • Hot Pink accent • Lifetime badge");}}
 String durationFeatures(String key){switch(key){
  case "1m":return t("✓ Normal/Free-এর সব Feature\n✓ Extra Quiz Category ও আরও ","✓ All Normal/Free features\n✓ Extra quiz categories & ")+num(GoldQuizData.ALL.size())+t("টি প্রশ্ন\n✓ Puzzle-এ Unlimited Hint\n✓ Gold Member ও Gold Quiz Badge\n✓ Ad-free, সব Offline"," more questions\n✓ Unlimited Puzzle hints\n✓ Gold Member & Gold Quiz badges\n✓ Ad-free, all offline");
  case "3m":return t("✓ ১ মাসের সব Feature\n✓ Quiz-এ প্রতিটি প্রশ্নে Unlimited 50/50 Lifeline\n✓ Snake Extreme Speed\n✓ Fruit Catch Turbo Speed","✓ All 1-month features\n✓ Unlimited 50/50 lifeline on every quiz question\n✓ Snake Extreme speed\n✓ Fruit Catch Turbo speed");
  case "6m":return t("✓ ৩ মাসের সব Feature\n✓ Quiz Hard Mode — প্রশ্নে ১০ সেকেন্ড, দ্বিগুণ Points\n✓ Neon Teal Accent Color","✓ All 3-month features\n✓ Quiz Hard Mode — 10 sec/question, double points\n✓ Neon Teal accent colour");
  case "1y":return t("✓ ৬ মাসের সব Feature\n✓ Royal Purple Theme\n✓ Royal Gold Accent Color","✓ All 6-month features\n✓ Royal Purple theme\n✓ Royal Gold accent colour");
  default:return t("✓ ১ বছরের সব Feature — আজীবন\n✓ Ocean Theme\n✓ Hot Pink Accent Color\n✓ Exclusive Lifetime Badge\n✓ মেয়াদ শেষ হওয়ার চিন্তা নেই","✓ All 1-year features — for life\n✓ Ocean theme\n✓ Hot Pink accent colour\n✓ Exclusive Lifetime badge\n✓ No expiry to worry about");}}
 void refreshGoldDuration(){
  for(Map.Entry<String,LinearLayout> e:goldDurationRows.entrySet()){
   boolean sel=e.getKey().equals(goldDurationKey());LinearLayout r=e.getValue();TextView sub=(TextView)r.getTag();
   if(sub!=null)sub.setText((sel?t("✅ বাছাই করা আছে • ","✅ Selected • "):"")
    +durationSummary(e.getKey())+t(" • Code সম্পূর্ণ ফ্রি • একবারই ব্যবহার"," • Code completely free • One-time use"));
   r.setBackground(ripple(modernGrad(sel?blend(CARD2,ACCENT,0.30f):blend(CARD,0xFFFFFFFF,0.04f),sel?blend(CARD,ACCENT,0.16f):CARD,20,sel?2:1,sel?ACCENT:LINE),blend(ACCENT,0x00000000,0.5f)));}}
 void showGold(){stopTimers();screen="gold";backTo=()->showSettings();palette();LinearLayout l=col();
  goldDurationRows.clear();
  pageTitle(l,t("👑 Gold Member (Premium)","👑 Gold Member (Premium)"),()->showSettings());
  LinearLayout hero=card();hero.setBackground(grad(0xFF8A6508,0xFFFFD700,20));
  hero.addView(tv(isGold()?t("👑 আপনি Gold Member ⭐","👑 You are a Gold Member ⭐")
   :Gold.isExpired(this)?t("⌛ Gold মেয়াদ শেষ হয়ে গেছে","⌛ Gold has expired"):t("👑 Gold Member হোন","👑 Become a Gold Member"),22,0xFF1A1405,true));
  if(isGold())hero.addView(tv(t("Username: @","Username: @")+Gold.username(this)
   +"\n"+t("মেয়াদ: ","Membership: ")+tierDurationLabel(goldTier())
   +(goldTier()>=5?t(" — সব Feature খোলা"," — all features unlocked")
     :"\n"+t("মেয়াদ শেষ: ","Expires: ")+Gold.expiryIso(this)+"  •  "+t("বাকি ","")+num(Math.max(0,Gold.remainingDays(this)))+t(" দিন"," days left")),15,0xFF3A2E05,true));
  else if(Gold.isExpired(this))hero.addView(tv(t("Username: @","Username: @")+Gold.username(this)+"\n"+t("মেয়াদ শেষ হয়েছিল: ","Expired on: ")+Gold.expiryIso(this)
   +t("\nনতুন Code নিয়ে আবার চালু করুন — আপনার Score/Data সব থাকবে।","\nGet a fresh code to renew — your scores/data stay safe."),14,0xFF3A2E05));
  l.addView(hero);
  LinearLayout free=card();free.setBackground(bg(CARD2,18,2,ACCENT));
  free.addView(tv(t("💚 Code সম্পূর্ণ ফ্রি — স্পষ্ট করে বলছি","💚 The code is completely free — clearly stated"),17,ACCENT,true));
  free.addView(tv(t("Gold Code-এর জন্য কোনো টাকা লাগবে না। এক টাকাও না। Admin-এর এতে কোনো লাভ নেই। শুধু Username দিয়ে Email-এ চাইলেই Code পাঠিয়ে দেওয়া হবে। কেউ টাকা চাইলে দেবেন না।",
   "The Gold code costs no money at all. Not a single taka. The admin makes no profit from it. Just request by email with your username. Never pay anyone for it."),14,TEXT));
  free.addView(tv(t("🔂 প্রতিটি Code একবারই ব্যবহার করা যাবে — চালু হলেই Code-টি ব্যবহৃত হয়ে যাবে, একই Code আবার চালু করা যাবে না।",
   "🔂 Each code is one-time use — once activated it is consumed and can never activate again."),13,ACCENT,true));
  l.addView(free);
  section(l,t("⭐ Premium/Gold বনাম Normal/Free","⭐ Premium/Gold vs Normal/Free"));
  l.addView(tv(t("এক পাশে Premium/Gold Feature, অন্য পাশে Normal/Free Feature — পাশাপাশি মিলিয়ে দেখুন। Gold Code সম্পূর্ণ ফ্রি।",
   "Premium/Gold features on one side, Normal/Free on the other — compare side by side. The Gold code is completely free."),13,MUTED));
  addGap(l,10);l.addView(featureComparison(false));
  section(l,t("⏳ মেয়াদ অনুযায়ী Feature","⏳ Features by Duration"));
  l.addView(tv(t("মেয়াদ যত বেশি, Feature তত বেশি — প্রতিটি মেয়াদে আগের মেয়াদের সব Featureসহ নতুন Feature খোলে। Code-এই মেয়াদ লেখা থাকে, মেয়াদ শেষ হলে Gold নিজে থেকেই বন্ধ হয়ে যাবে। সব মেয়াদের Code-ই সম্পূর্ণ ফ্রি।",
   "Longer duration unlocks more features — each duration includes everything from the shorter ones plus new features. The code itself encodes the duration, and Gold ends automatically at expiry. Every duration's code is completely free."),13,MUTED));
  addGap(l,10);
  for(String key:new String[]{"1m","3m","6m","1y","lifetime"}){
   boolean current=isGold()&&goldTier()==durationTier(key);
   LinearLayout dc=card();if(current)dc.setBackground(bg(CARD2,20,2,ACCENT));
   TextView dh=tv((key.equals("lifetime")?"♾️ ":"📅 ")+goldDurationLabel(key)
    +(current?t("  ✅ আপনার বর্তমান মেয়াদ","  ✅ Your current membership"):""),16,current?ACCENT:TEXT,true);
   dh.setSingleLine(false);dc.addView(dh);addGap(dc,4);
   TextView db=tv(durationFeatures(key),13.5f,MUTED);db.setSingleLine(false);dc.addView(db);
   l.addView(dc);}
  section(l,t("⏳ Membership-এর মেয়াদ বাছুন","⏳ Choose Membership Duration"));
  l.addView(tv(t("পছন্দের মেয়াদ বেছে Email পাঠান — Code সম্পূর্ণ ফ্রি এবং একবারই ব্যবহার করা যাবে।",
   "Choose a duration and send the email — the code is completely free and one-time use."),13,MUTED));addGap(l,8);
  for(String key:new String[]{"1m","3m","6m","1y","lifetime"}){
   String icon=key.equals("lifetime")?"♾️":"📅";
   goldDurationRows.put(key,menuRow(l,icon,goldDurationLabel(key),durationSummary(key),
    ()->{sp().edit().putString("gold_duration",key).apply();refreshGoldDuration();}));}
  if(!isGold()){
   String uname=Gold.username(this);
   boolean requested=sp().getBoolean("gold_requested",false);
   if(!requested){
    // Step 1 only: email request. Username comes from Profile (set once).
    section(l,t("ধাপ ১: Email-এ ফ্রি Code চান","Step 1: Request free code by email"));
    LinearLayout s1=card();
    if(Gold.validUsername(uname)){
     s1.addView(tv(t("আপনার Username: @","Your username: @")+uname,16,TEXT,true));
     s1.addView(tv(t("নিচের বোতাম চাপলেই Email খুলবে — ঠিকানা, Subject ও পুরো লেখা বসানো থাকবে, আপনি শুধু Send চাপবেন। তারপর এখানে Code বসানোর ধাপ আসবে।",
      "Tap below and the email opens fully filled — you only tap Send. Then the code-entry step will appear here."),13,MUTED));
     Button req=btn(t("✉️ Email-এ ফ্রি Code চান","✉️ Request Free Code by Email"),true);
     req.setOnClickListener(v->{
      String subject="My Gaming App Gold Code Request - @"+uname;
      String pname=sp().getString("profile_name","").trim();
      String body="আসসালামু আলাইকুম,\n\nআমি My Gaming App-এর Gold Member (Premium) Code চাই। জানি Code সম্পূর্ণ ফ্রি — কোনো টাকা লাগবে না।\n\n"
       +"নাম: "+pname+"\nUsername: @"+uname+"\nকতদিনের জন্য চাই: "+goldDurationLabel(goldDurationKey())+" (Tier "+durationTier(goldDurationKey())+")"+" (Tier "+durationTier(goldDurationKey())+")"+"\nApp Version: "+UpdateChecker.currentVersion(this)
       +"\n\nদয়া করে আমার Username-এর জন্য Gold Code পাঠিয়ে দিন।\n\nধন্যবাদ।";
      if(sendEmail(subject,body)){sp().edit().putBoolean("gold_requested",true).apply();showGold();}});
     s1.addView(req);
    }else{
     s1.addView(tv(t("আগে Profile-এ একবার Username বসান (যেমন: user123)। তারপর এখান থেকে Email-এ Code চাইতে পারবেন — Username বারবার লিখতে হবে না।",
      "First set a username once in Profile (example: user123). Then request the code by email here — no need to type it again."),14,TEXT));
     Button go=btn(t("👤 Profile-এ Username বসান","👤 Set Username in Profile"),true);
     go.setOnClickListener(v->showEditProfile());s1.addView(go);
    }
    l.addView(s1);
   }else{
    // Step 2 only: appears after the email request was sent.
    section(l,t("ধাপ ২: Email-এ পাওয়া Code বসান","Step 2: Enter the code from your email"));
    LinearLayout s2=card();
    s2.addView(tv(t("আপনার Username: @","Your username: @")+uname,16,TEXT,true));
    s2.addView(tv(t("Code Email-এ পাঠানো হবে। পেলে নিচে বসিয়ে চালু করুন। মনে রাখুন: প্রতিটি Code একবারই ব্যবহার করা যাবে।",
     "Your code will arrive by email. Enter it below to activate. Remember: each code is one-time use."),13,MUTED));
    EditText codeInput=input(t("Gold Code (XXXX-XXXX-XXXX-XXXX)","Gold code (XXXX-XXXX-XXXX-XXXX)"),false,false);s2.addView(codeInput);
    Button act=btn(t("👑 Gold চালু করুন","👑 Activate Gold"),true);
    act.setOnClickListener(v->{long lock=Gold.activationLockMillis(this);
     if(lock>0){toast(t("বারবার ভুল Code। অপেক্ষা করুন: ","Too many wrong codes. Wait: ")+num(lock/1000)+t(" সেকেন্ড"," sec"));return;}
     if(Gold.activateUsername(this,uname,codeInput.getText().toString())){feedback(true);
      sp().edit().remove("gold_requested").apply();
      celebrate(t("👑 Gold Member হয়েছেন!","👑 Welcome, Gold Member!"),
       t("Username: @","Username: @")+Gold.username(this)+"\n"+t("মেয়াদ: ","Membership: ")+tierDurationLabel(goldTier())
       +(goldTier()>=5?t("\nসব Feature খোলা ♾️","\nAll features unlocked ♾️")
        :"\n"+t("মেয়াদ শেষ: ","Expires: ")+Gold.expiryIso(this)+"\n"+t("বাকি ","")+num(Math.max(0,Gold.remainingDays(this)))+t(" দিন"," days left")),()->showGold());}
     else{feedback(false);
      if(Gold.isConsumed(this,uname,codeInput.getText().toString()))
       alert(t("🔂 Code আগেই ব্যবহার হয়েছে","🔂 Code already used"),
        t("এই Code একবার ব্যবহার হয়ে গেছে, তাই আবার চালু করা যাবে না। নতুন ফ্রি Code চেয়ে Email পাঠান।",
          "This one-time code has already been used and cannot activate again. Request a fresh free code by email."));
      else alert(t("❌ Code মিলেনি","❌ Code did not match"),
       t("Code ঠিকমতো লিখেছেন কিনা দেখুন। Code শুধু আপনার Username (@" +uname+")-এর জন্যই কাজ করবে, মেয়াদ শেষ হয়ে গেলে নতুন Code লাগবে।",
         "Check the code. It works only for your username (@"+uname+"); expired codes need a fresh one."));}});
    s2.addView(act);
    Button again=btn(t("আবার Email পাঠান","Send email again"),false);
    again.setOnClickListener(v->{sp().edit().remove("gold_requested").apply();showGold();});
    addGap(s2,8);s2.addView(again);l.addView(s2);
   }
  }else{
   LinearLayout c=card();
   Button renew=btn(t("✉️ মেয়াদ বাড়াতে নতুন Code চান (ফ্রি)","✉️ Request renewal code (free)"),false);
   renew.setOnClickListener(v->sendEmail("My Gaming App Gold Renewal - @"+Gold.username(this),
    "আসসালামু আলাইকুম,\n\nআমার Gold মেয়াদ বাড়ানোর জন্য নতুন Code চাই (সম্পূর্ণ ফ্রি)।\n\nনাম: "+sp().getString("profile_name","").trim()
    +"\nUsername: @"+Gold.username(this)+"\nবর্তমান মেয়াদ শেষ: "+Gold.expiryIso(this)
    +"\nকতদিনের জন্য চাই: "+goldDurationLabel(goldDurationKey())+" (Tier "+durationTier(goldDurationKey())+")"+" (Tier "+durationTier(goldDurationKey())+")"+"\nApp Version: "+UpdateChecker.currentVersion(this)
    +"\n\nদয়া করে নতুন Gold Code পাঠিয়ে দিন।\n\nধন্যবাদ।"));
   c.addView(renew);addGap(c,12);
   c.addView(tv(t("নতুন Code পেলে এখানে বসিয়ে মেয়াদ বাড়ান (প্রতিটি Code একবারই ব্যবহার করা যাবে):",
    "Got a new code? Enter it here to extend (each code is one-time use):"),13,MUTED));
   EditText renewInput=input(t("নতুন Gold Code (XXXX-XXXX-XXXX-XXXX)","New Gold code (XXXX-XXXX-XXXX-XXXX)"),false,false);c.addView(renewInput);
   Button renewAct=btn(t("👑 নতুন Code চালু করুন","👑 Activate New Code"),true);
   renewAct.setOnClickListener(v->{
    if(Gold.isConsumed(this,Gold.username(this),renewInput.getText().toString())){
     feedback(false);alert(t("🔂 Code আগেই ব্যবহার হয়েছে","🔂 Code already used"),
      t("এই Code একবার ব্যবহার হয়ে গেছে, আবার চালু করা যাবে না।","This one-time code has already been used."));return;}
    if(Gold.activateUsername(this,Gold.username(this),renewInput.getText().toString())){
     feedback(true);toast(t("👑 Gold চালু হয়েছে: ","👑 Gold active: ")+tierDurationLabel(goldTier())
      +(goldTier()>=5?"":" • "+Gold.expiryIso(this)));showGold();}
    else{feedback(false);alert(t("❌ Code মিলেনি","❌ Code did not match"),
     t("Code ঠিকমতো লিখেছেন কিনা দেখুন।","Check the code and try again."));}});
   c.addView(renewAct);addGap(c,8);
   Button off=btn(t("Gold বন্ধ করুন","Turn Off Gold"),false);
   off.setOnClickListener(v->confirm(t("Gold বন্ধ করবেন?","Turn off Gold?"),
    t("Gold Feature বন্ধ হয়ে যাবে, কিন্তু Score/Data থাকবে। সতর্কতা: ব্যবহৃত Code একবারই কাজ করে — বন্ধ করলে একই Code দিয়ে আবার চালু করা যাবে না, নতুন Code লাগবে।",
      "Gold features will turn off, scores/data stay. Warning: your code was one-time use — turning off means it cannot re-activate; you will need a fresh code."),
    ()->{Gold.deactivate(this);toast(t("Gold বন্ধ হয়েছে","Gold turned off"));showGold();}));
   c.addView(off);l.addView(c);}
  scaffold(l,"settings");refreshGoldDuration();}
 // Open mail compose with recipient+subject+body pre-filled, so the
 // user only taps Send. Subject/body go BOTH in the mailto URI
 // (percent-encoded, Bangla included) and as extras — bare mailto +
 // extras alone left Gmail's compose empty on some phones (v1.0 bug).
 boolean sendEmail(String subject,String body){
  String to="whyitworks.science@gmail.com";
  try{Uri uri=Uri.parse("mailto:"+to+"?subject="+Uri.encode(subject)+"&body="+Uri.encode(body));
   Intent i=new Intent(Intent.ACTION_SENDTO,uri);
   i.putExtra(Intent.EXTRA_EMAIL,new String[]{to});
   i.putExtra(Intent.EXTRA_SUBJECT,subject);i.putExtra(Intent.EXTRA_TEXT,body);
   startActivity(i);return true;}
  catch(Exception e){alert(t("Email App পাওয়া যায়নি","No email app found"),
   t("নিজে Email পাঠান এই ঠিকানায়:\nwhyitworks.science@gmail.com\n\nSubject: ","Send it yourself to:\nwhyitworks.science@gmail.com\n\nSubject: ")+subject+"\n\n"+body);return false;}}
 // ---------- settings ----------
 void showSettings(){stopTimers();screen="settings";tab="settings";backTo=null;palette();LinearLayout l=col();
  pageTitle(l,t("⚙️ সেটিংস","⚙️ Settings"),null);
  menuRow(l,"👑",t("Gold Member (Premium)","Gold Member (Premium)"),
   isGold()?goldStatusLine()
    :t("Code সম্পূর্ণ ফ্রি — কোনো টাকা নয়, Admin-এর লাভ নেই","Code completely free — no money, no admin profit"),()->showGold());
  menuRow(l,"🌐",t("ভাষা (Language)","Language"),bn()?"বাংলা":"English",()->showLanguage());
  menuRow(l,"🎨",t("Appearance (Theme, Accent, Text Size)","Appearance (Theme, Accent, Text Size)"),
   themeLabel()+" • "+(bn()?ACCENT_BN[accentIdx()]:ACCENT_EN[accentIdx()]),()->showAppearance());
  menuRow(l,"🔊",t("Sound ও Vibration","Sound & Vibration"),
   (sp().getBoolean("sound",true)?t("Sound চালু","Sound on"):t("Sound বন্ধ","Sound off"))+" • "+(sp().getBoolean("vibration",true)?t("Vibration চালু","Vibration on"):t("Vibration বন্ধ","Vibration off")),()->showSound());
  menuRow(l,"🔔",t("Notification","Notifications"),sp().getBoolean("notifications",true)?t("চালু","On"):t("বন্ধ","Off"),()->showNotifications());
  menuRow(l,"🔒",t("নিরাপত্তা (App Lock)","Security (App Lock)"),hasLock()?t("Lock চালু আছে","Lock is on"):t("Lock নেই","No lock"),()->showSecurity());
  menuRow(l,"💾",t("Backup ও Restore","Backup & Restore"),t("Export / Import JSON, Auto Backup Folder","Export / Import JSON, auto-backup folder"),()->showBackup());
  menuRow(l,"⬆️",t("App Update","App Update"),"v"+UpdateChecker.currentVersion(this)
   +(UpdateChecker.pendingVersion(this).isEmpty()?"":t(" • নতুন v"," • New v")+UpdateChecker.pendingVersion(this)+t(" এসেছে!"," available!")),()->showUpdate());
  menuRow(l,"✨",t("সব Feature","All Features"),t("এই App-এ যা যা আছে","Everything in this app"),()->showFeatures());
  menuRow(l,"🛡️",t("Privacy Policy","Privacy Policy"),"",()->showPrivacy());
  menuRow(l,"👨‍💻",t("Developer Info","Developer Info"),"Md. Mashrafe Fardoush",()->showDeveloper());
  menuRow(l,"🐞",t("Bug Report","Bug Report"),"whyitworks.science@gmail.com",()->showBugReport());
  TextView ver=tv("My Gaming App v"+UpdateChecker.currentVersion(this)+" • "+t("সব গেম Offline","All games offline"),12,MUTED);
  ver.setGravity(Gravity.CENTER);l.addView(ver);
  scaffold(l,"settings");}
 String themeLabel(){switch(Prefs.theme(this)){case "mid":return "Mid";case "light":return "Light";case "royal":return "Royal Purple ⭐";case "ocean":return "Ocean ⭐";default:return "Dark";}}
 void showLanguage(){stopTimers();screen="language";backTo=()->showSettings();palette();LinearLayout l=col();
  pageTitle(l,t("🌐 ভাষা","🌐 Language"),()->showSettings());
  menuRow(l,"🇧🇩","বাংলা",bn()?t("✅ বাছাই করা আছে","✅ Selected"):"",()->{sp().edit().putBoolean("bn",true).apply();showLanguage();});
  menuRow(l,"🇬🇧","English",!bn()?t("✅ বাছাই করা আছে","✅ Selected"):"",()->{sp().edit().putBoolean("bn",false).apply();showLanguage();});
  l.addView(tv(t("ভাষা বদলালে পুরো App-এর লেখা বদলে যাবে।","Changing language updates the whole app."),13,MUTED));
  scaffold(l,"settings");}
 void showAppearance(){stopTimers();screen="appearance";backTo=()->showSettings();palette();LinearLayout l=col();
  pageTitle(l,t("🎨 Appearance","🎨 Appearance"),()->showSettings());
  section(l,"Theme");
  String[][] themes={{"dark","🌑 Dark",t("গাঢ় সবুজ + সোনালি (Default)","Dark emerald + gold (default)")},
   {"mid","🌿 Mid",t("মাঝারি সবুজ","Medium emerald")},
   {"light","☀️ Light",t("হালকা সাদা-সবুজ","Light white-green")},
   {"royal","👑 Royal Purple ⭐",t("Gold Member Theme","Gold Member theme")},
   {"ocean","🌊 Ocean ⭐",t("Gold Member Theme","Gold Member theme")}};
  for(String[] th:themes){final String key=th[0];
   final int themeTier=key.equals("royal")?Gold.TIER_THEME_ROYAL:key.equals("ocean")?Gold.TIER_THEME_OCEAN:0;
   menuRow(l,"🎨",th[1],(key.equals(Prefs.theme(this))?t("✅ বাছাই করা আছে • ","✅ Selected • "):"")+th[2]
    +(themeTier>0?(hasTier(themeTier)?t(" • "," • ")+tierDurationLabel(themeTier)+t(" থেকে খোলা"," unlocked")
      :t(" • 🔒 "," • 🔒 ")+tierDurationLabel(themeTier)+t(" থেকে Gold (Code ফ্রি)"," Gold (free code)")):""),
    ()->{if(!hasTier(themeTier)){goldGate(th[1]+" Theme",th[1]+" theme",themeTier);return;}
     sp().edit().putString("theme",key).apply();showAppearance();});}
  section(l,t("Accent Color","Accent Color"));
  LinearLayout grid=col();
  for(int i=0;i<ACCENTS.length;i++){final int idx=i;boolean goldAccent=idx>=GOLD_ACCENT_FROM;
   LinearLayout r=row();r.setBackground(bg(CARD,16,1,LINE));r.setPadding(dp(14),dp(10),dp(14),dp(10));
   LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(10));r.setLayoutParams(p);
   View swatch=new View(this);swatch.setBackground(grad(ACCENTS[idx],ACCENTS[idx],12));
   swatch.setLayoutParams(new LinearLayout.LayoutParams(dp(44),dp(44)));r.addView(swatch);
   LinearLayout texts=col();texts.setLayoutParams(weight());texts.setPadding(dp(12),0,0,0);
   texts.addView(tv(bn()?ACCENT_BN[i]:ACCENT_EN[i],16,TEXT,true));
   texts.addView(tv(idx==Prefs.accent(this)&&hasTier(accentTier(idx))?t("✅ বাছাই করা আছে","✅ Selected")
    :goldAccent?(hasTier(accentTier(idx))?tierDurationLabel(accentTier(idx))+t(" থেকে খোলা"," unlocked")
      :t("🔒 ","🔒 ")+tierDurationLabel(accentTier(idx))+t(" থেকে Gold (Code ফ্রি)"," Gold (free code)")):"",13,MUTED));
   r.addView(texts);
   r.setOnClickListener(v->{if(!hasTier(accentTier(idx))){goldGate(t("Gold Accent Color","Gold accent color"),"Gold accent color",accentTier(idx));return;}
    sp().edit().putInt("accent",idx).apply();showAppearance();});
   grid.addView(r);}
  l.addView(grid);
  section(l,t("Text Size (লেখার আকার)","Text Size"));
  float[] scales={0.9f,1f,1.15f,1.3f};String[] names={t("ছোট","Small"),t("সাধারণ","Normal"),t("বড়","Large"),t("অনেক বড়","Extra Large")};
  for(int i=0;i<scales.length;i++){final float sc=scales[i];
   menuRow(l,"🔤",names[i],Math.abs(sp().getFloat("text_scale",1f)-sc)<0.01?t("✅ বাছাই করা আছে","✅ Selected"):"",
    ()->{sp().edit().putFloat("text_scale",sc).apply();showAppearance();});}
  l.addView(tv(t("Theme/Accent/Text Size বদলালে পুরো App-এ সঙ্গে সঙ্গে দেখা যাবে।","Theme/accent/text size apply to the whole app instantly."),13,MUTED));
  scaffold(l,"settings");}
 void showSound(){stopTimers();screen="sound";backTo=()->showSettings();palette();LinearLayout l=col();
  pageTitle(l,t("🔊 Sound ও Vibration","🔊 Sound & Vibration"),()->showSettings());
  LinearLayout c=card();
  switchRow(c,"🔊 Sound",t("গেমে সঠিক/ভুল উত্তরে শব্দ","Beeps for right/wrong in games"),sp().getBoolean("sound",true),
   v->{sp().edit().putBoolean("sound",v).apply();if(v)beep(true);});
  switchRow(c,"📳 Vibration",t("গেমে হালকা কাঁপন","Light vibration in games"),sp().getBoolean("vibration",true),
   v->{sp().edit().putBoolean("vibration",v).apply();if(v)vibrate(60);});
  l.addView(c);
  Button test=btn(t("▶ Test করুন","▶ Test"),true);test.setOnClickListener(v->feedback(true));l.addView(test);
  scaffold(l,"settings");}
 void showNotifications(){stopTimers();screen="notifications";backTo=()->showSettings();palette();LinearLayout l=col();
  pageTitle(l,t("🔔 Notification","🔔 Notifications"),()->showSettings());
  LinearLayout c=card();
  switchRow(c,t("Notification চালু রাখুন","Enable notifications"),
   t("নতুন App Update এলে জানানো হবে (প্রতি Version-এ একবার)","New update alerts (once per version)"),
   sp().getBoolean("notifications",true),
   v->{sp().edit().putBoolean("notifications",v).apply();
    if(v&&Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)
     requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},201);});
  l.addView(c);
  l.addView(tv(t("বন্ধ রাখলে কোনো Notification আসবে না। Update নিজে Settings থেকে Check করতে পারবেন।","Off = no notifications. You can still check updates manually in Settings."),13,MUTED));
  scaffold(l,"settings");}
 void showSecurity(){stopTimers();screen="security";backTo=()->showSettings();palette();LinearLayout l=col();
  pageTitle(l,t("🔒 নিরাপত্তা (App Lock)","🔒 Security (App Lock)"),()->showSettings());
  LinearLayout c=card();
  c.addView(tv(hasLock()?t("🔒 Lock চালু আছে","🔒 Lock is ON"):t("🔓 Lock নেই","🔓 No lock"),18,TEXT,true));
  c.addView(tv(t("Password শুধু Salted Hash (PBKDF2) হিসেবে থাকে — আসল Password কোথাও Save হয় না। ৫ বার ভুল দিলে কিছুক্ষণ অপেক্ষা করতে হবে।",
   "Password stored only as salted PBKDF2 hash. 5 wrong tries = waiting lockout."),13,MUTED));
  l.addView(c);
  if(!hasLock()){
   EditText p1=input(t("নতুন Password / PIN (কমপক্ষে ৪ অক্ষর)","New password / PIN (min 4)"),true,false);l.addView(p1);
   EditText p2=input(t("আবার লিখুন","Type again"),true,false);l.addView(p2);
   Button set=btn(t("🔒 Lock বসান","🔒 Set Lock"),true);
   set.setOnClickListener(v->{String a=p1.getText().toString();
    if(a.length()<4){toast(t("কমপক্ষে ৪ অক্ষর দিন","Min 4 characters"));return;}
    if(!a.equals(p2.getText().toString())){toast(t("দুটি Password মিলেনি","Passwords don't match"));return;}
    setLock(a);sp().edit().putBoolean("lock_setup_done",true).apply();feedback(true);toast(t("Lock বসানো হয়েছে 🔒","Lock set 🔒"));showSecurity();});
   l.addView(set);
  }else{
   section(l,t("Password বদলান","Change Password"));
   EditText cur=input(t("বর্তমান Password","Current password"),true,false);l.addView(cur);
   EditText n1=input(t("নতুন Password / PIN","New password / PIN"),true,false);l.addView(n1);
   EditText n2=input(t("নতুনটি আবার লিখুন","New password again"),true,false);l.addView(n2);
   Button change=btn(t("Password বদলান","Change Password"),true);
   change.setOnClickListener(v->{if(!verifyLock(cur.getText().toString())){toast(t("বর্তমান Password ভুল","Current password is wrong"));feedback(false);return;}
    String a=n1.getText().toString();
    if(a.length()<4){toast(t("কমপক্ষে ৪ অক্ষর দিন","Min 4 characters"));return;}
    if(!a.equals(n2.getText().toString())){toast(t("নতুন দুটি Password মিলেনি","New passwords don't match"));return;}
    setLock(a);feedback(true);toast(t("Password বদলানো হয়েছে ✅","Password changed ✅"));showSecurity();});
   l.addView(change);addGap(l,14);
   section(l,t("Auto-Lock সময়","Auto-Lock Time"));
   int curMin=sp().getInt("auto_lock_min",0);
   int[] mins={0,1,5,15,30,-1};
   String[] labels={t("সঙ্গে সঙ্গে (App থেকে বের হলেই)","Immediately"),t("১ মিনিট পর","After 1 minute"),t("৫ মিনিট পর","After 5 minutes"),
    t("১৫ মিনিট পর","After 15 minutes"),t("৩০ মিনিট পর","After 30 minutes"),t("শুধু App নতুন করে খুললে","Only on fresh app open")};
   for(int i=0;i<mins.length;i++){final int mv=mins[i];
    menuRow(l,"⏱",labels[i],curMin==mv?t("✅ বাছাই করা আছে","✅ Selected"):"",
     ()->{sp().edit().putInt("auto_lock_min",mv).apply();showSecurity();});}
   section(l,t("Lock তুলে ফেলুন","Remove Lock"));
   EditText cur2=input(t("বর্তমান Password (Lock তুলতে লাগবে)","Current password (required to remove)"),true,false);l.addView(cur2);
   Button remove=btn(t("🔓 Lock তুলে ফেলুন","🔓 Remove Lock"),false);
   remove.setOnClickListener(v->{if(!verifyLock(cur2.getText().toString())){toast(t("বর্তমান Password ভুল","Current password is wrong"));feedback(false);return;}
    confirm(t("Lock তুলবেন?","Remove lock?"),t("এরপর App খুলতে Password লাগবে না।","App will open without password."),
     ()->{sp().edit().remove("lock_hash").remove("lock_salt").apply();toast(t("Lock তোলা হয়েছে","Lock removed"));showSecurity();});});
   l.addView(remove);}
  scaffold(l,"settings");}
 // ---------- backup ----------
 JSONObject backupJson()throws Exception{JSONObject root=new JSONObject();
  root.put("app","MyGamingApp");root.put("package",getPackageName());root.put("version",1);
  root.put("exported_at",System.currentTimeMillis());
  JSONObject prefs=new JSONObject();
  for(Map.Entry<String,?> e:sp().getAll().entrySet()){String k=e.getKey();
   if(k.startsWith("lock_")||k.startsWith("lockout_")||k.equals("backup_folder_uri")||k.equals("last_active")||k.equals("pending_version")||k.equals("pending_changelog")||k.equals("pending_apk_url")
    ||k.equals("pending_digest")||k.equals("pending_size")||k.equals("notified_version")||k.startsWith("gold_"))continue;
   Object v=e.getValue();if(v instanceof String||v instanceof Integer||v instanceof Long||v instanceof Float||v instanceof Boolean)prefs.put(k,v);}
  root.put("prefs",prefs);
  File photo=new File(getFilesDir(),"profile.jpg");
  if(photo.exists()){byte[] bytes=new byte[(int)photo.length()];
   try(InputStream in=new FileInputStream(photo)){int off=0,n;while(off<bytes.length&&(n=in.read(bytes,off,bytes.length-off))!=-1)off+=n;}
   root.put("profile_photo_base64",Base64.encodeToString(bytes,Base64.NO_WRAP));}
  return root;}
 void restoreBackup(JSONObject root)throws Exception{
  if(!"MyGamingApp".equals(root.optString("app")))throw new Exception("not mygaming backup");
  JSONObject prefs=root.getJSONObject("prefs");
  // Preserve device-local security/update state across restore.
  Map<String,Object> keep=new HashMap<>();
  for(Map.Entry<String,?> e:sp().getAll().entrySet()){String k=e.getKey();
   if(k.startsWith("lock_")||k.startsWith("lockout_")||k.startsWith("gold_")
    ||k.startsWith("pending_")||k.equals("notified_version")
    ||k.equals("backup_folder_uri")||k.equals("last_auto_backup"))keep.put(k,e.getValue());}
  SharedPreferences.Editor ed=sp().edit();ed.clear();
  for(Map.Entry<String,Object> e:keep.entrySet()){Object v=e.getValue();
   if(v instanceof String)ed.putString(e.getKey(),(String)v);
   else if(v instanceof Boolean)ed.putBoolean(e.getKey(),(Boolean)v);
   else if(v instanceof Integer)ed.putInt(e.getKey(),(Integer)v);
   else if(v instanceof Long)ed.putLong(e.getKey(),(Long)v);
   else if(v instanceof Float)ed.putFloat(e.getKey(),(Float)v);}
  Iterator<String> keys=prefs.keys();
  while(keys.hasNext()){String k=keys.next();Object v=prefs.get(k);
   if(keep.containsKey(k)||k.startsWith("lock_")||k.startsWith("lockout_")
    ||k.startsWith("gold_")||k.equals("backup_folder_uri"))continue;
   // sanitize known keys so a damaged/tampered backup cannot crash the app
   if(k.equals("accent")){if(v instanceof Number)ed.putInt(k,Math.max(0,Math.min(ACCENTS.length-1,((Number)v).intValue())));continue;}
   if(k.equals("text_scale")){if(v instanceof Number)ed.putFloat(k,Math.max(0.8f,Math.min(1.5f,((Number)v).floatValue())));continue;}
   if(k.equals("theme")){if(v instanceof String&&Arrays.asList("dark","mid","light","royal","ocean").contains(v))ed.putString(k,(String)v);continue;}
   if(k.equals("username")){String u=Gold.normalizeUsername(String.valueOf(v));if(Gold.validUsername(u))ed.putString(k,u);continue;}
   if(k.equals("auto_lock_min")){if(v instanceof Number&&Arrays.asList(-1,0,1,5,15,30).contains(((Number)v).intValue()))ed.putInt(k,((Number)v).intValue());continue;}
   if(v instanceof String)ed.putString(k,(String)v);
   else if(v instanceof Boolean)ed.putBoolean(k,(Boolean)v);
   else if(v instanceof Number){double d=((Number)v).doubleValue();
    if(d<0)d=0;if(d>1000000000)d=1000000000;
    if(v instanceof Double||v instanceof Float)ed.putLong(k,(long)d);else ed.putInt(k,(int)d);}}
  ed.apply();
  String b64=root.optString("profile_photo_base64","");
  if(!b64.isEmpty()&&b64.length()<3000000){byte[] bytes=Base64.decode(b64,Base64.NO_WRAP);
   Bitmap bm=BitmapFactory.decodeByteArray(bytes,0,bytes.length);
   if(bm!=null){float scale=Math.min(1f,512f/Math.max(bm.getWidth(),bm.getHeight()));
    Bitmap small=Bitmap.createScaledBitmap(bm,Math.max(1,(int)(bm.getWidth()*scale)),Math.max(1,(int)(bm.getHeight()*scale)),true);
    try(OutputStream out=new FileOutputStream(new File(getFilesDir(),"profile.jpg"))){
     small.compress(Bitmap.CompressFormat.JPEG,88,out);}
    cachedProfile=null;}}}
 void showBackup(){stopTimers();screen="backup";backTo=()->showSettings();palette();LinearLayout l=col();
  pageTitle(l,t("💾 Backup ও Restore","💾 Backup & Restore"),()->showSettings());
  l.addView(tv(t("Score, Level, Badge, Profile ও Settings Backup হয়। Password/Gold Code Backup-এ যায় না (নিরাপত্তার জন্য)।",
   "Scores, level, badges, profile & settings are backed up. Password/Gold code are never included."),13,MUTED));addGap(l,10);
  section(l,t("Manual Backup","Manual Backup"));
  menuRow(l,"📤",t("Backup Export করুন (JSON)","Export Backup (JSON)"),t("ফাইলটি নিজের পছন্দের জায়গায় Save করুন","Save the file anywhere you like"),()->{
   try{Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");
    i.putExtra(Intent.EXTRA_TITLE,"MyGamingApp-backup.json");startActivityForResult(i,102);}
   catch(Exception e){toast(t("Export খোলা যায়নি","Could not open export"));}});
  menuRow(l,"📥",t("Backup Import / Restore করুন","Import / Restore Backup"),t("আগের Backup JSON ফাইল বাছুন","Choose a previous backup JSON"),()->{
   try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");
    startActivityForResult(i,103);}catch(Exception e){toast(t("Import খোলা যায়নি","Could not open import"));}});
  section(l,"Auto Backup");
  LinearLayout c=card();
  String folder=sp().getString("backup_folder_uri","");
  c.addView(tv(folder.isEmpty()?t("এখনো কোনো Folder বাছা হয়নি। একবার Folder বাছুন, তারপর Refresh Backup চাপলেই সেখানে সর্বশেষ Backup যাবে। খেলা শেষ হলেও নিজে থেকে Backup হবে।",
    "No folder chosen yet. Choose once, then Refresh Backup saves the latest backup there. It also auto-backs-up after games.")
   :t("Folder বাছা আছে ✅","Folder chosen ✅")+"\n"+t("শেষ Backup: ","Last backup: ")+Prefs.timeLabel(this,sp().getLong("last_auto_backup",0)),14,TEXT));
  addGap(c,10);
  Button refresh=btn(t("🔄 Refresh Backup","🔄 Refresh Backup"),true);
  refresh.setOnClickListener(v->{if(sp().getString("backup_folder_uri","").isEmpty()){pickBackupFolder();return;}
   refresh.setEnabled(false);refresh.setText(t("Backup হচ্ছে…","Backing up…"));
   new Thread(()->{boolean ok=writeAutoBackup();runOnUiThread(()->{
    if(ok){feedback(true);toast(t("Backup হয়ে গেছে ✅","Backup saved ✅"));showBackup();}
    else{refresh.setEnabled(true);toast(t("Backup করা যায়নি — Folder আবার বাছুন","Backup failed — choose folder again"));}});}).start();});
  c.addView(refresh);addGap(c,8);
  Button change=btn(t("📁 Change Folder","📁 Change Folder"),false);
  change.setOnClickListener(v->pickBackupFolder());c.addView(change);
  l.addView(c);
  scaffold(l,"settings");}
 void pickBackupFolder(){try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
  i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
  startActivityForResult(i,104);}catch(Exception e){toast(t("Folder বাছা যায়নি","Could not choose folder"));}}
 synchronized boolean writeAutoBackup(){String uriStr=sp().getString("backup_folder_uri","");if(uriStr.isEmpty())return false;
  try{Uri tree=Uri.parse(uriStr);String docId=DocumentsContract.getTreeDocumentId(tree);
   Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(tree,docId);
   String fileId=null;
   try(Cursor cur=getContentResolver().query(children,new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID,DocumentsContract.Document.COLUMN_DISPLAY_NAME},null,null,null)){
    if(cur!=null)while(cur.moveToNext())if("MyGamingApp-backup.json".equals(cur.getString(1)))fileId=cur.getString(0);}
   Uri fileUri;
   if(fileId!=null)fileUri=DocumentsContract.buildDocumentUriUsingTree(tree,fileId);
   else fileUri=DocumentsContract.createDocument(getContentResolver(),
     DocumentsContract.buildDocumentUriUsingTree(tree,docId),"application/json","MyGamingApp-backup.json");
   if(fileUri==null)return false;
   try(OutputStream out=getContentResolver().openOutputStream(fileUri,"wt")){
    if(out==null)return false;out.write(backupJson().toString(2).getBytes("UTF-8"));}
   sp().edit().putLong("last_auto_backup",System.currentTimeMillis()).apply();return true;
  }catch(Exception e){return false;}}
 void maybeAutoBackup(){if(!sp().getString("backup_folder_uri","").isEmpty())
  new Thread(()->writeAutoBackup()).start();}
 // ---------- update ----------
 void backgroundUpdateCheck(){if(!Prefs.autoUpdate(this))return;
  long last=sp().getLong("last_update_check",0);
  if(System.currentTimeMillis()-last>15*60000L)UpdateChecker.check(this,false,(status,msg)->runOnUiThread(()->maybeUpdatePopup()));}
 void maybeUpdatePopup(){if(!unlocked||updatePopupShown)return;
  String pending=UpdateChecker.pendingVersion(this);if(pending.isEmpty())return;
  updatePopupShown=true;showUpdatePopup(pending);}
 void showUpdatePopup(String version){
  LinearLayout box=col();box.setPadding(dp(20),dp(18),dp(20),dp(18));box.setBackground(bg(CARD,22,2,ACCENT));
  box.addView(tv("⬆️ My Gaming App v"+version,20,TEXT,true));
  box.addView(tv("What Is New In This Version",16,ACCENT,true));addGap(box,8);
  List<String> items=UpdateChecker.changelogItems(this);
  if(items.isEmpty())box.addView(tv(t("১. নতুন Update এসেছে — আরও ভালো অভিজ্ঞতার জন্য Update করুন।","1. A new update is here — update for a better experience."),14,TEXT));
  else for(int i=0;i<items.size();i++)box.addView(tv(num(i+1)+". "+items.get(i),14,TEXT));
  addGap(box,14);
  LinearLayout r=row();Button later=btn(t("পরে (Later)","Later"),false);later.setLayoutParams(weight());
  Button update=btn(t("⬆️ Update করুন","⬆️ Update"),true);update.setLayoutParams(weight());
  r.addView(later);View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(10),1));r.addView(g);r.addView(update);
  box.addView(r);
  Dialog d=new Dialog(this,dlgTheme());d.setContentView(box);
  if(d.getWindow()!=null){d.getWindow().setGravity(Gravity.BOTTOM);
   d.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
   d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));}
  later.setOnClickListener(v->d.dismiss());
  update.setOnClickListener(v->{d.dismiss();downloadUpdate();});
  d.show();}
 void downloadUpdate(){
  ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(100);
  LinearLayout box=col();box.setPadding(dp(20),dp(16),dp(20),dp(16));
  TextView status=tv(t("Download হচ্ছে… ০%","Downloading… 0%"),15,TEXT);box.addView(status);addGap(box,10);box.addView(pb);
  AlertDialog d=new AlertDialog.Builder(this,dlgTheme()).setTitle(t("⬆️ Update Download","⬆️ Downloading Update"))
   .setView(box).setCancelable(false)
   .setNegativeButton(t("বাতিল (Cancel)","Cancel"),(dlg,w)->UpdateChecker.cancelDownload()).create();
  d.show();
  UpdateChecker.download(this,new UpdateChecker.DownloadCb(){
   public void onProgress(int pct){runOnUiThread(()->{pb.setProgress(pct);status.setText(t("Download হচ্ছে… ","Downloading… ")+num(pct)+"%");});}
   public void onDone(File apk,String error){runOnUiThread(()->{try{d.dismiss();}catch(Exception ignored){}
    if(error!=null){alert(t("Update হয়নি","Update failed"),error);return;}
    if(apk!=null&&!UpdateChecker.install(MainActivity.this,apk))
     alert(t("Install Permission লাগবে","Install permission needed"),
      t("Settings থেকে এই App-কে Install করার অনুমতি দিন, তারপর আবার Update চাপুন।","Allow this app to install updates in Settings, then tap Update again."));});}});}
 void showUpdate(){stopTimers();screen="update";backTo=()->showSettings();palette();LinearLayout l=col();
  pageTitle(l,t("⬆️ App Update","⬆️ App Update"),()->showSettings());
  LinearLayout c=card();
  c.addView(tv(t("বর্তমান Version: v","Current version: v")+UpdateChecker.currentVersion(this),17,TEXT,true));
  String pending=UpdateChecker.pendingVersion(this);
  c.addView(tv(pending.isEmpty()?t("নতুন Version-এর খবর নেই।","No new version known.")
   :t("🎉 নতুন Version v","🎉 New version v")+pending+t(" এসেছে!"," is available!"),14,pending.isEmpty()?MUTED:ACCENT,true));
  c.addView(tv(t("শেষ Check: ","Last checked: ")+Prefs.timeLabel(this,sp().getLong("last_update_check",0)),13,MUTED));
  addGap(c,10);
  switchRow(c,t("Auto Update Check","Auto update check"),t("প্রায় ১৫ মিনিট পরপর নিজে থেকে Check (Offline-এ নীরব)","Checks about every 15 minutes (silent offline)"),
   Prefs.autoUpdate(this),v->{sp().edit().putBoolean("auto_update",v).apply();Prefs.scheduleUpdate(this);});
  l.addView(c);
  if(!pending.isEmpty()){Button up=btn(t("⬆️ এখনই Update করুন (v","⬆️ Update Now (v")+pending+")",true);
   up.setOnClickListener(v->showUpdatePopup(pending));l.addView(up);addGap(l,10);}
  Button check=btn(t("🔍 এখনই Check করুন","🔍 Check Now"),pending.isEmpty());
  check.setOnClickListener(v->{check.setEnabled(false);check.setText(t("Check হচ্ছে…","Checking…"));
   UpdateChecker.check(this,true,(status,msg)->runOnUiThread(()->{
    if("update".equals(status)){updatePopupShown=false;showUpdate();maybeUpdatePopup();}
    else{alert(status.equals("latest")?t("✅ সর্বশেষ Version","✅ Latest Version"):t("⚠️ Check করা যায়নি","⚠️ Could Not Check"),msg);showUpdate();}}));});
  l.addView(check);addGap(l,10);
  l.addView(tv(t("Update App-এর ভেতরেই Download হয় (GitHub-এ যেতে হয় না)। Install-এর আগে Package, Version, Signature ও Size যাচাই করা হয়।",
   "Updates download inside the app. Package, version, signature and size are verified before install."),13,MUTED));
  scaffold(l,"settings");}
 // ---------- info pages ----------
 void showFeatures(){stopTimers();screen="features";backTo=()->showSettings();palette();LinearLayout l=col();
  pageTitle(l,t("✨ সব Feature","✨ All Features"),()->showSettings());
  l.addView(tv(t("এক পাশে Premium/Gold Feature, অন্য পাশে Normal/Free Feature — পাশাপাশি মিলিয়ে দেখুন। Gold Code সম্পূর্ণ ফ্রি — কোনো টাকা লাগবে না, Admin-এর কোনো লাভ নেই।",
   "Premium/Gold features on one side, Normal/Free on the other — compare side by side. The Gold code is completely free — no money, admin makes no profit."),14,MUTED));
  addGap(l,12);l.addView(featureComparison(false));
  menuRow(l,"👑",t("Gold Member পেজ দেখুন","See the Gold Member Page"),
   isGold()?goldStatusLine()
    :t("Code সম্পূর্ণ ফ্রি — মেয়াদ ১/৩/৬ মাস, ১ বছর বা Lifetime, মেয়াদ বাড়লে Feature বাড়ে","Code completely free — 1/3/6 months, 1 year or Lifetime; longer unlocks more"),()->showGold());
  scaffold(l,"settings");}
 void showPrivacy(){stopTimers();screen="privacy";backTo=()->showSettings();palette();LinearLayout l=col();
  pageTitle(l,t("🛡️ Privacy Policy","🛡️ Privacy Policy"),()->showSettings());
  LinearLayout c=card();
  c.addView(tv(t("My Gaming App — Privacy Policy\n\n• সব গেম সম্পূর্ণ Offline। Score, Level, Badge, Profile ও Settings শুধু আপনার ফোনেই থাকে।\n• Internet ব্যবহার হয় শুধু App Update Check/Download-এর জন্য (GitHub Releases)।\n• কোনো Ads নেই, কোনো Tracking নেই, আপনার Data কোথাও পাঠানো হয় না।\n• Password/PIN শুধু Salted Hash (PBKDF2) হিসেবে থাকে; আসল Password Save হয় না।\n• Gold Code Backup-এ যায় না। Gold-এর জন্য Username শুধু আপনার পাঠানো Email-এই থাকে।\n• Backup ফাইল আপনি যেখানে Save করবেন, সেখানেই থাকবে — তার দায়িত্ব আপনার।\n• App মুছে ফেললে (Uninstall/Clear Data) ফোনের Data মুছে যাবে, তাই Backup রেখে দিন।\n\nযোগাযোগ: whyitworks.science@gmail.com",
   "My Gaming App — Privacy Policy\n\n• All games are fully offline. Scores, level, badges, profile and settings stay only on your phone.\n• Internet is used only for app update check/download (GitHub Releases).\n• No ads, no tracking, your data is never sent anywhere.\n• Password/PIN stored only as salted PBKDF2 hash.\n• Gold code is never in backups. Your Gold username lives only in the email you send.\n• Backup files stay wherever you save them.\n• Uninstall/clear data deletes on-device data — keep a backup.\n\nContact: whyitworks.science@gmail.com"),14,TEXT));
  l.addView(c);scaffold(l,"settings");}
 int versionCode(){try{return getPackageManager().getPackageInfo(getPackageName(),0).versionCode;}catch(Exception e){return 0;}}
 void showDeveloper(){stopTimers();screen="developer";backTo=()->showSettings();palette();LinearLayout l=col();
  pageTitle(l,t("👨‍💻 Developer Info","👨‍💻 Developer Info"),()->showSettings());
  LinearLayout c=card();c.setGravity(Gravity.CENTER_HORIZONTAL);
  ImageView photo=new ImageView(this);
  try{photo.setImageResource(R.drawable.dev_photo);}catch(Exception e){photo.setImageResource(android.R.drawable.sym_def_app_icon);}
  photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
  LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(dp(130),dp(130));pp.gravity=Gravity.CENTER_HORIZONTAL;photo.setLayoutParams(pp);
  GradientDrawable oval=new GradientDrawable();oval.setShape(GradientDrawable.OVAL);oval.setColor(CARD2);oval.setStroke(dp(3),ACCENT);
  photo.setBackground(oval);photo.setClipToOutline(true);c.addView(photo);addGap(c,12);
  TextView d1=tv("DESIGNED & DEVELOPED BY",12,MUTED,true);d1.setGravity(Gravity.CENTER);c.addView(d1);
  TextView d2=tv("Md. Mashrafe Fardoush",22,TEXT,true);d2.setGravity(Gravity.CENTER);c.addView(d2);addGap(c,10);
  TextView ver=tv("My Gaming App v"+UpdateChecker.currentVersion(this),15,ACCENT,true);ver.setGravity(Gravity.CENTER);
  ver.setBackground(bg(CARD2,20,1,LINE));ver.setPadding(dp(14),dp(6),dp(14),dp(6));c.addView(ver);addGap(c,14);
  String[][] rows={{t("Build","Build"),String.valueOf(versionCode())},{t("Platform","Platform"),"Android"},
   {t("Package","Package"),getPackageName()}};
  for(String[] r:rows){LinearLayout rr=row();TextView a=tv(r[0],14,MUTED,true);a.setLayoutParams(weight());rr.addView(a);
   rr.addView(tv(r[1],14,TEXT));c.addView(rr);addGap(c,6);}
  addGap(c,6);TextView copy=tv("© 2026 Md. Mashrafe Fardoush",13,MUTED);copy.setGravity(Gravity.CENTER);c.addView(copy);
  l.addView(c);
  menuRow(l,"🐞",t("Bug Report পাঠান","Send Bug Report"),"whyitworks.science@gmail.com",()->showBugReport());
  menuRow(l,"👑",t("Gold Member (Code সম্পূর্ণ ফ্রি)","Gold Member (code completely free)"),"",()->showGold());
  scaffold(l,"settings");}
 void showBugReport(){stopTimers();screen="bug";backTo=()->showSettings();palette();LinearLayout l=col();
  pageTitle(l,t("🐞 Bug Report","🐞 Bug Report"),()->showSettings());
  LinearLayout c=card();
  c.addView(tv(t("কোনো সমস্যা পেলে Email-এ জানান। নিচের বোতাম চাপলে তৈরি Templateসহ Email খুলবে — শুধু সমস্যাটা লিখে পাঠিয়ে দিন।",
   "Found a problem? Tap below — an email with a ready template opens. Just describe the issue and send."),14,TEXT));
  addGap(c,8);c.addView(tv("whyitworks.science@gmail.com",15,ACCENT,true));l.addView(c);
  EditText desc=input(t("সমস্যাটা এখানে লিখুন (ঐচ্ছিক)","Describe the problem (optional)"),false,false);
  desc.setSingleLine(false);desc.setMinLines(3);l.addView(desc);
  Button send=btn(t("✉️ Bug Report Email পাঠান","✉️ Send Bug Report Email"),true);
  send.setOnClickListener(v->{String body="আসসালামু আলাইকুম,\n\nMy Gaming App-এ একটি সমস্যা পেয়েছি।\n\nসমস্যা: "+desc.getText().toString().trim()
   +"\n\n---\nApp: My Gaming App v"+UpdateChecker.currentVersion(this)
   +"\nDevice: "+Build.MANUFACTURER+" "+Build.MODEL+"\nAndroid: "+Build.VERSION.RELEASE+" (API "+Build.VERSION.SDK_INT+")"
   +"\nGold Member: "+(isGold()?"Yes":"No")+"\n";
   sendEmail("My Gaming App Bug Report v"+UpdateChecker.currentVersion(this),body);});
  l.addView(send);scaffold(l,"settings");}
 // ---------- activity results ----------
 public void onRequestPermissionsResult(int req,String[] perms,int[] grants){super.onRequestPermissionsResult(req,perms,grants);
  if(req==201&&(grants.length==0||grants[0]!=android.content.pm.PackageManager.PERMISSION_GRANTED)){
   sp().edit().putBoolean("notifications",false).apply();
   toast(t("Notification অনুমতি দেওয়া হয়নি — বন্ধ রাখা হলো","Notification permission denied — kept off"));}}
 protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);
  if(res!=RESULT_OK||data==null)return;
  try{
   if(req==101&&data.getData()!=null){ // profile photo from gallery
    Uri uri=data.getData();
    BitmapFactory.Options bounds=new BitmapFactory.Options();bounds.inJustDecodeBounds=true;
    try(InputStream in=getContentResolver().openInputStream(uri)){BitmapFactory.decodeStream(in,null,bounds);}
    int sample=1;while(Math.max(bounds.outWidth,bounds.outHeight)/sample>1024)sample*=2;
    BitmapFactory.Options opts=new BitmapFactory.Options();opts.inSampleSize=sample;
    Bitmap bm;try(InputStream in=getContentResolver().openInputStream(uri)){bm=BitmapFactory.decodeStream(in,null,opts);}
    if(bm!=null){
     try(InputStream in=getContentResolver().openInputStream(uri)){
      int orient=new ExifInterface(in).getAttributeInt(ExifInterface.TAG_ORIENTATION,ExifInterface.ORIENTATION_NORMAL);
      Matrix m=new Matrix();
      if(orient==ExifInterface.ORIENTATION_ROTATE_90)m.postRotate(90);
      else if(orient==ExifInterface.ORIENTATION_ROTATE_180)m.postRotate(180);
      else if(orient==ExifInterface.ORIENTATION_ROTATE_270)m.postRotate(270);
      else if(orient==ExifInterface.ORIENTATION_FLIP_HORIZONTAL)m.postScale(-1,1);
      if(!m.isIdentity())bm=Bitmap.createBitmap(bm,0,0,bm.getWidth(),bm.getHeight(),m,true);
     }catch(Exception ignored){}
     float scale=Math.min(1f,512f/Math.max(bm.getWidth(),bm.getHeight()));
     Bitmap small=Bitmap.createScaledBitmap(bm,Math.max(1,(int)(bm.getWidth()*scale)),Math.max(1,(int)(bm.getHeight()*scale)),true);
     try(OutputStream out=new FileOutputStream(new File(getFilesDir(),"profile_pending.jpg"))){
      small.compress(Bitmap.CompressFormat.JPEG,88,out);}
     pendingPhoto=true;
     if(editPhoto!=null){editPhoto.setImageBitmap(small);editPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);editPhoto.setPadding(0,0,0,0);}
     toast(t("ছবি বাছা হয়েছে — Save চাপলেই বসবে ✅","Photo chosen — tap Save to apply ✅"));}
   }else if(req==102&&data.getData()!=null){ // export
    try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){
     out.write(backupJson().toString(2).getBytes("UTF-8"));}
    toast(t("Backup Export হয়েছে ✅","Backup exported ✅"));
   }else if(req==103&&data.getData()!=null){ // import
    StringBuilder sb=new StringBuilder();
    try(BufferedReader br=new BufferedReader(new InputStreamReader(getContentResolver().openInputStream(data.getData()),"UTF-8"))){
     char[] buf=new char[8192];int n;while((n=br.read(buf))!=-1)sb.append(buf,0,n);}
    JSONObject root=new JSONObject(sb.toString());
    confirm(t("Restore করবেন?","Restore backup?"),
     t("বর্তমান Score/Profile/Settings Backup-এর Data দিয়ে বদলে যাবে।","Current scores/profile/settings will be replaced by the backup."),
     ()->{try{restoreBackup(root);feedback(true);toast(t("Restore হয়ে গেছে ✅","Restored ✅"));palette();showSettings();}
      catch(Exception e){alert(t("Restore হয়নি","Restore failed"),t("ফাইলটি My Gaming App-এর সঠিক Backup নয়।","This file is not a valid My Gaming App backup."));}});
   }else if(req==104&&data.getData()!=null){ // auto backup folder
    Uri tree=data.getData();
    try{getContentResolver().takePersistableUriPermission(tree,
     Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION);}catch(Exception ignored){}
    sp().edit().putString("backup_folder_uri",tree.toString()).apply();
    new Thread(()->{boolean ok=writeAutoBackup();runOnUiThread(()->{
     toast(ok?t("Folder বাছা হয়েছে, প্রথম Backup-ও হয়ে গেছে ✅","Folder chosen, first backup saved ✅")
             :t("Folder বাছা হয়েছে ✅","Folder chosen ✅"));showBackup();});}).start();}
  }catch(Exception e){toast(t("কাজটি করা যায়নি, আবার চেষ্টা করুন","That didn't work, please try again"));}}
}
