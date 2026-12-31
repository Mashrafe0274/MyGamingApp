package com.mashrafe.mygamingapp;
import android.app.*;import android.database.Cursor;import android.content.*;import android.content.res.ColorStateList;import android.graphics.*;import android.graphics.drawable.*;
import android.hardware.*;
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
 // v9.3 back navigation: LITERAL history stack of screen keys.
 // Every forward screen change pushes the exact previous screen
 // (Home and bottom-nav tabs included; only splash/lock/locksetup/
 // intro are excluded, and a live game screen is pushed as its
 // Setup so Back can never re-enter a running game). Home does
 // NOT clear the stack and revisiting a tab/setup does NOT
 // truncate it: Back always pops the exact previous page, and
 // the app exits only on Back from Home with an empty stack.
 // In a game Back opens Pause (never leaves/exits directly), and
 // Pause offers Exit to Setup and Exit to Home.
 java.util.List<String> navHistory=new ArrayList<>();
 String navCurrent=null;boolean navGoingBack=false;
 boolean introReplay=false;int introPage=0;
 Handler handler=new Handler(Looper.getMainLooper());
 boolean unlocked=false,updatePopupShown=false,activityResumed=false,externalLaunch=false,pendingGoldEmail=false,dialogShowing=false;
 boolean splashShowing=false,splashFinishing=false;android.animation.ValueAnimator splashAnimator=null;android.animation.ObjectAnimator splashPulse=null;
 long externalLaunchAt=0,lastNavClickMs=0;int qGen=0;boolean bgPausedQuiz=false,dialogPausedQuiz=false,dialogPausedSnake=false,dialogPausedRacing=false,dialogPausedTtt=false;long dialogPauseStartMs=0,tttPauseLeftMs=0;
 java.util.List<Dialog> activeDialogs=new ArrayList<>();
 ScrollView currentScroll=null;String currentScrollKey="";Map<String,Integer> scrollPositions=new HashMap<>();
 Toast activeToast=null;long lastToastMs=0;
 MediaPlayer effectPlayer=null,bgPlayer=null,previewPlayer=null;String bgLoadedKey="",previewKey="";
 int previewGen=0,bgFailCount=0;Runnable previewStopTask=null;
 List<Integer> previewStreamIds=new ArrayList<>();Map<String,List<Button>> previewButtons=new HashMap<>();boolean playlistImporting=false;
 Set<AudioTrack> activeTracks=Collections.synchronizedSet(new HashSet<>());
 // v3.5 premium bundled assets: original artwork/textures + stereo sounds
 Map<String,Bitmap> assetBitmaps=new HashMap<>();
 SoundPool premiumPool=null;Map<String,Integer> premiumSoundIds=new HashMap<>();
 Set<Integer> premiumLoaded=new HashSet<>();
 // v4.7: NO custom engine AudioTrack/thread anymore. The continuous
 // engine loop is now a SoundPool stream (bundled engine_rev.wav,
 // looped, rate/volume follow speed). The old hand-rolled streaming
 // thread was the prime suspect for Car Racing exiting after 1-2s
 // on the user's phone even after the v4.6 ownership fix, so the
 // whole mechanism is removed rather than patched again.
 int engineStreamId=0;long engineLastAdjustMs=0,engineLastTryMs=0;
 Map<Integer,android.content.res.AssetFileDescriptor> premiumPendingFds=new HashMap<>();
 // Reused render objects: racing redraws at vsync, so per-frame
 // Paint/Path allocation churn is kept out of the hot path.
 final Paint racePaint=new Paint(Paint.ANTI_ALIAS_FLAG);
 final Paint hudPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
 final Paint vehPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
 final Path racePath=new Path(),racePath2=new Path(),hudPath=new Path();
 int seasonalCache=-1;long seasonalCacheAtMs=0;float[] snakeDrawX=new float[64],snakeDrawY=new float[64];
 static final int[] SCENERY_GREENS={0xFF3F6B4F,0xFF4A7A58,0xFF557F5E,0xFF2F5D46,0xFF6B8F71};
 static final int[] SCENERY_GREENS_WINTER={0xFF9DB8A6,0xFFB7C9BC,0xFF8AA695,0xFFC7D6CC,0xFFA9BFAE};
 static final int[][] SNAKE_MAP_COLS={{0xFF06301F,0xFF04231A,0xFF02140C},{0xFFB97F35,0xFF8A5A1D,0xFF5C3A10},{0xFF164E63,0xFF083344,0xFF02141C},{0xFF1E1B4B,0xFF111827,0xFF020617},{0xFF334155,0xFF1E293B,0xFF0F172A}};
 static final int[] SNAKE_RAINBOW={0xFFEF4444,0xFFF59E0B,0xFFFACC15,0xFF22C55E,0xFF3B82F6,0xFF8B5CF6};
 static final int[] SNAKE_FIRE={0xFFFDE68A,0xFFF59E0B,0xFFF97316,0xFFDC2626,0xFF7F1D1D};
 static final int[] SNAKE_ICE={0xFFFFFFFF,0xFFBAE6FD,0xFF7DD3FC,0xFF0284C7};
 static final int[] SNAKE_GALAXY={0xFF2E1065,0xFF4C1D95,0xFF7C3AED,0xFF1E1B4B};
 int raceFrameErrors=0,raceDrawErrors=0;int bestRacingCached=0;
 // v10.4 perf: cached shaders/vehicle lookups (were rebuilt every frame)
 Shader skyShader,sunShader,seaShader,hillShader,groundShader,roadShader,vigShader;
 float shaderW=-1,shaderH=-1;int shaderKey=-1;
 int cachedVehType=-1,cachedVehColor=0,cachedVehDesign=0,cachedVehSticker=0;
 String cachedPlate="";long vehCacheAtMs=0;
 static final int[] SKY_NIGHT={0xFF0B1026,0xFF1E2A4A,0xFF334155};
 static final int[] SKY_RAIN={0xFF64748B,0xFF94A3B8,0xFFCBD5E1};
 static final int[] SKY_WINTER={0xFFBFDBFE,0xFFE0F2FE,0xFFFFFFFF};
 static final int[] SKY_SUMMER={0xFF38BDF8,0xFF7DD3FC,0xFFFEF3C7};
 static final int[] SKY_DAY={0xFF7EC8F7,0xFFBFE6FB,0xFFFDE9C8};
 static final int[] GND_CITY={0xFF6B7280,0xFF4B5563,0xFF1F2937};
 static final int[] GND_SEA={0xFF38BDF8,0xFF0284C7,0xFF075985};
 static final int[] GND_HILL={0xFF78716C,0xFF57534E,0xFF292524};
 static final int[] GND_SNOW={0xFFE2E8F0,0xFFCBD5E1,0xFF94A3B8};
 static final int[] GND_NIGHT={0xFF14532D,0xFF052E16,0xFF02120B};
 static final int[] GND_DAY={0xFF3E7C4F,0xFF14532D,0xFF052E16};
 static final int[] ROAD_COLS={0xFF4B5563,0xFF2B3442,0xFF111827};
 static final String[] LANTERNS={"🏮","🌙","⭐","🏮","🌙","⭐","🏮"};
 long lastTurnSoundMs=0,lastSteerSoundMs=0,lastSnakeHissSoundMs=0,lastPreySoundMs=0;
 boolean suppressCelebrateSound=false;LinkedList<Point> prevSnake=new LinkedList<>();long sLastStepMs=0;
 // snake
 static final int GRID=20;LinkedList<Point> snake=new LinkedList<>();Point food=new Point(14,10);
 // food a real snake eats: 0=frog 1=mouse 2=egg 3=grasshopper;
 // every 3-4 normal
 // foods the next one is a SPECIAL golden egg that grows the snake by
 // TWO segments (normal food = one segment).
 int sFoodKind=0,sFoodEaten=0,sSinceSpecial=0,sNextSpecialIn=3,sGrowPending=0;
 boolean sFoodSpecial=false;
 // Ambient life: the snake hisses now and then, and living prey
 // (frog / mouse / grasshopper) calls occasionally; eggs stay silent.
 // v5.0: these are bundled WAVs played through SoundPool — the old
 // on-device synth AudioTracks were not reliably audible on phone.
 long sNextHissAtMs=0,sNextPreyCallAtMs=0;Random sSoundRandom=new Random();
 long sNextTickAtMs=0,sLastEatAtMs=0,sCrashAtMs=0;int sLastGrowSeg=0;String sOverReason="";Point sCrashCell=null;
 long sLifeGraceUntilMs=0;int sLivesUsed=0;boolean sEndCounted=false;int sResultGen=0,sTourCountedGen=-1,sMissionFood=0; // Life: Normal 1/run, Premium unlimited
 Point sGolden=new Point(-1,-1);long sGoldenUntilMs=0,sGoldenNextMs=0;
 Point sPortalA=new Point(-1,-1),sPortalB=new Point(-1,-1);long sPortalUntilMs=0,sPortalNextMs=0;
 Point sPoison=new Point(-1,-1);long sPoisonUntilMs=0,sPoisonNextMs=0;
 Point sMagnet=new Point(-1,-1);long sMagnetUntilMs=0,sMagnetNextMs=0,sMagnetActiveUntilMs=0;
 int sZoneX=-1,sZoneY=-1;long sZoneUntilMs=0,sZoneNextMs=0;
 Point sItem=new Point(-1,-1);int sItemKind=-1;long sItemUntilMs=0,sItemNextMs=0;
 int sItemCycle=0;long sFreezeUntilMs=0,sDoubleUntilMs=0;boolean sShield=false;
 int sTourWins=0,sTourLosses=0;
 final Paint snakePaint=new Paint(Paint.ANTI_ALIAS_FLAG);final Path snakePath=new Path();
 int sDir=1,sNextDir=1,sScore=0,sSpeed=1;Deque<Integer> sDirQueue=new ArrayDeque<>();Button snakeStartBtn;boolean sRunning=false,sPaused=false,sOver=false,sRecorded=false;int sPartialBase=0,qPartialBase=0,rPartialBase=0;
 TextView snakeScoreTv;Button snakePauseBtn;View snakeBoard,snakePad;
 // Premium FX particles (eat bursts / catch sparkles / floating points).
 static class Fx{float x,y;String text;int color;long start;int kind;
  Fx(float x,float y,String text,int color,int kind){this.x=x;this.y=y;
   this.text=text;this.color=color;this.kind=kind;this.start=System.currentTimeMillis();}}
 List<Fx> snakeFx=new ArrayList<>(),racingFx=new ArrayList<>();
 
 static final int[] SNAKE_MS={300,200,130,80};
 int snakeIntervalMs(){int base=SNAKE_MS[Math.max(0,Math.min(3,sSpeed))];
  long now=System.currentTimeMillis();
  if(now<sFreezeUntilMs)base*=2;
  if(!snake.isEmpty()&&sZoneX>=0&&now<sZoneUntilMs){
   Point h=snake.getFirst();
   if(h.x>=sZoneX&&h.x<sZoneX+4&&h.y>=sZoneY&&h.y<sZoneY+4)base=Math.max(45,base/2);}
  return base;}
 int[] snakeSkinColors(){return snakeSkinColorsFor(snakeSkinIdx());} // v3.1 difficulty: Easy truly slow, Extreme fastest
 Runnable snakeTick=new Runnable(){public void run(){if(!sRunning||sPaused||sOver)return;stepSnake();
  if(sRunning&&!sPaused&&!sOver){long now=System.currentTimeMillis();
   if(sNextTickAtMs<=now)sNextTickAtMs=now+snakeIntervalMs();
   handler.postDelayed(this,Math.max(1,sNextTickAtMs-now));}}};
 // tic tac toe (replaced Quiz in v2.4; Quiz bank preserved in repo)
 int[] ttt=new int[36];int tttPendingPower=-1,tttBlockUsed=0,tttChangeUsed=0,tttExtraUsed=0;boolean tttExtraTurn=false;int tttSize=3,tttTourYou=0,tttTourComp=0,tttTourDraw=0,tttStreak=0;
 int tttFriendP1=0,tttFriendP2=0,tttFriendDraw=0;boolean tttFriendLoaded=false;long tttDeadlineMs=0;int tttTurn=1,tttMode=0,tttDiff=1,tttWinner=0,tttWinLine=-1,tttHint=-1;
 boolean tttOver=false,tttRecorded=false,tttBusy=false,tttAwaitStart=true;long tttHintUntil=0;
 java.util.List<Integer> tttMoveHistory=new ArrayList<>();int tttPartialBase=0,tttDeathPoints=0,tttLivesUsed=0; // Life
 // Who holds X (X always moves first): 1 = You/Player 1, 2 = Computer/Player 2.
 int tttXSide=1,tttMoveGen=0;Random tttRandom=new Random();
 long[] tttAnim=new long[36];int[] tttWinCells=new int[0];boolean tttFreeze=false,tttDouble=false,tttShield=false,tttFreezeUsed=false,tttEndCounted=false;TextView tttInfoTv;View tttBoard;Button tttHintBtn;
 // quiz
 List<QuizData.Q> qRound=new ArrayList<>();int qIdx=0,qScore=0,qCorrect=0,qTime=20;boolean qLife=false,qAnswered=false,qRecorded=false,qLifeUsedThis=false,qPaused=false;long qDeadlineMs=0,qPauseLeftMs=0;
 TextView quizTimerTv;ProgressBar quizBar;Runnable quizTick=new Runnable(){public void run(){
  if(!"quiz".equals(screen)||qAnswered||qPaused)return;
  qTime=(int)Math.ceil((qDeadlineMs-System.currentTimeMillis())/1000.0);updateQuizTimer();
  if(qTime<=0){answerQuiz(-1,null);return;}handler.postDelayed(this,250);}};
 // car racing (replaced Fruit Catch in v2.8)
 static class TrafficCar{float x,y,rel,curRel,targetX=-1;long hornUntil=0;int hornDir=0;int color,type,variant;boolean coin,counted;boolean guard=false,roadblock=false,spike=false,hideSpot=false,golden=false,vault=false,bagRobber=false,horned=false,triggered=false;
  // type: 0 car, 1 truck (big, slow), 2 motorcycle (narrow, fast),
  // 3 = BANK truck: rear door opens, drops a 500-coin bag
  int coinValue=1;boolean bag=false,droppedBag=false,announced=false,fuel=false,lucky=false,police=false,robTarget=false,robber=false,rival=false,ramp=false,turbo=false,magnet=false,shield=false,freeze=false,diamond=false,doublePts=false,slow=false,mystery=false,target=false;
  int rivalIdx=-1;long rivalLaneCoolMs=0; // v6.6 named race rivals
  long doorStartMs=0,bankDueMs=0,bagDropMs=0,bornMs=0; // bank: scheduled bag-drop time (driving elapsed ms)
  float bagSpeed=0f; // falling bag: forward speed ratio inherited from the truck
  TrafficCar(float x,float y,float rel,int color,boolean coin){
   this.x=x;this.y=y;this.rel=rel;this.curRel=rel;this.color=color;this.coin=coin;}}
 // Real drawn sizes (board fractions). Player car is drawn carW x carH
 // px; traffic scales below match onDraw exactly, so hitboxes follow
 // the picture on every screen size instead of fixed guesses (v2.9
 // hitboxes were far smaller than the cars -> visual overlap first).
 float rBoardW=0,rBoardH=0;
 float raceCarWpx(){float W=rBoardW>0?rBoardW:dp(360);
  return Math.min(W*0.088f,dp(40));} // v6.8 smaller cars, road stays visible
 float raceCarHpx(){return raceCarWpx()*2.05f;}
 // v5.2: the Bangladesh Bank truck is deliberately much larger
 // than every ordinary vehicle (about 22% wider and 23% taller
 // than a cargo truck in logical size, before its taller rear
 // silhouette), so it is recognisable from far away. Its hitbox
 // follows the same scale through vehHalfW/vehHalfH below.
 float vehScaleW(TrafficCar v){return v.coin?0:v.type==3?1.30f:v.type==1?1.14f:v.type==2?0.48f:v.variant==2?1.02f:0.96f;}
 float vehScaleH(TrafficCar v){return v.coin?0:v.type==3?1.72f:v.type==1?1.40f:v.type==2?0.92f:v.variant==1?0.90f:v.variant==2?1.04f:0.96f;}
 float vehHalfW(TrafficCar v){
  // logical half-width matching the drawn rear-view body (v4.9)
  return v.coin?(v.bag?0.048f:v.hideSpot?0.075f:v.fuel?0.040f:0.030f):0.075f*vehScaleW(v)/0.96f;}
 float vehHalfH(TrafficCar v){float H=rBoardH>0?rBoardH:dp(520);
  return v.coin?(v.fuel?dp(16)/H:dp(11)/H):raceCarHpx()*vehScaleH(v)/2f/H;}
 float playerHalfW(){return 0.057f*vehicleWidthFrac();}
 float playerHalfH(){float H=rBoardH>0?rBoardH:dp(520);
  return raceCarHpx()/2f/H;}
 float vehGap(TrafficCar a,TrafficCar b){return vehHalfH(a)+vehHalfH(b)+0.05f;}
 List<TrafficCar> traffic=new ArrayList<>();Random racingRandom=new Random();
 static final float[] RACE_LANES={0.168f,0.334f,0.50f,0.666f,0.832f}; // v3.9 five lanes, road 0.085..0.915 (roadside shoulders visible)
 static final float RACE_ROAD_L=0.085f,RACE_ROAD_R=0.915f;
 // v3.4 speed model: rSpeedFrac 1.0 = that mode's top speed.
 // Cruising 65/95/130/160 km/h; holding ⚡ Speed accelerates to
 // the mode maximum — Easy 180, Normal 200, Hard 220, Extreme
 // 240 km/h — releasing settles back to cruising, 🛑 Brake
 // drops toward 25 km/h.
 static final int[] RACE_MAX_KMH={180,200,220,240};
 static final int[] RACE_KMH={65,95,130,160}; // cruising km/h per mode
 static final float RACE_MAX_REL=0.98f; // v3.9 board speed at 180 km/h (240 -> 1.31 heights/s, speed feel matches km/h)
 static final int BANK_TRUCK_INTERVAL_MS=60000; // fixed: bag drops at 1 minute of driving, then every 1 minute
 static final int BANK_TRUCK_APPROACH_MS=20000; // distance HUD + approach starts 20 s before the drop (at 40 s, 1:40, ...)
 static final float BANK_TRUCK_DROP_Y=0.50f; // v5.5: truck position when the bag drops -- CLOSE and big on screen (was 0.12, a tiny speck near the horizon, so the drop scene was invisible)
 // Approach profile (v5.5): the truck rushes in from beyond the
 // horizon, then settles ahead of the player and slows to match
 // speed, so for the last seconds the whole scene is big and
 // clearly visible: truck ahead -> rear doors open -> bag falls
 // onto the road -> truck pulls away fast. dy(remain) is the
 // distance still to close; closing speed eases off near the drop.
 static final float BANK_TRUCK_APPROACH_K=0.0259f; // dy=2.32 at 20 s
 float bankTruckDesiredY(float remainSec){
  float r=Math.max(0f,remainSec);
  return BANK_TRUCK_DROP_Y-BANK_TRUCK_APPROACH_K*(float)Math.pow(r,1.5);}
 float bankTruckClosing(float remainSec){
  float r=Math.max(0f,remainSec);
  return BANK_TRUCK_APPROACH_K*1.5f*(float)Math.sqrt(r);}
 // Board speed is RACE_MAX_REL board-heights/s at 180 km/h
 // (50 m/s), so one board-height represents about 51 metres.
 // This keeps the bank-truck distance HUD in the same metres as
 // the player's travelled-distance counter.
 static final float RACE_METRES_PER_BOARD_UNIT=(180f/3.6f)/RACE_MAX_REL;
 // v5.8 fuel: a full tank lasts exactly 50 s of driving. A red
 // fuel can appears on the road every 20-25 s and refills the
 // tank completely (full 100%, v7.0).
 static final float FUEL_MAX=100f,FUEL_DRAIN_PER_SEC=2f; // 100/2 = 50 s
 static final float FUEL_LOW=25f; // bottle = full refill (v7.0)
 float rFuel=FUEL_MAX;int rFuelMs=20000;boolean rFuelWarned=false;
 int nextFuelCanDelayMs(){return 20000+racingRandom.nextInt(5001);} // 20-25 s
 TrafficCar currentFuelCan(){
  TrafficCar best=null;
  for(TrafficCar it:traffic)if(it.fuel&&it.y<0.84f
   &&(best==null||it.y>best.y))best=it;
  return best;}
 // Small top HUD: metres to the NEXT fuel bottle. While a bottle
 // is on the road ahead this is its real bumper-to-bumper gap;
 // before it spawns it is the distance the player will cover
 // until it appears plus its spawn gap, so the number counts
 // down smoothly and hands over to the real bottle seamlessly.
 int fuelDistanceAheadM(){
  TrafficCar can=currentFuelCan();
  if(can!=null){
   float gap=(0.84f-playerHalfH())-(can.y+vehHalfH(can));
   return Math.max(0,Math.round(gap*RACE_METRES_PER_BOARD_UNIT));}
  float spawnGapM=(0.84f-playerHalfH()-(-0.36f+dp(16)/(rBoardH>0?rBoardH:dp(520))))
   *RACE_METRES_PER_BOARD_UNIT;
  float untilSpawnM=Math.max(0,rFuelMs)/1000f*raceKmh()/3.6f;
  return Math.max(0,Math.round(spawnGapM+untilSpawnM));}
 int rMode=0,rRunMode=0,rScore=0,rCoins=0,rOvertaken=0,rSpawnMs=0,rCoinMs=0,rBankTruckMs=BANK_TRUCK_INTERVAL_MS,rSteerDir=0,rThrottle=0;
 long rNextBankTruckAtMs=BANK_TRUCK_INTERVAL_MS; // driving-elapsed time of next scheduled bag drop // -1 brake, +1 accelerate (hold buttons)
 int bankTruckDelayFromElapsed(long elapsedMs){
  long rem=Math.max(0,elapsedMs)%BANK_TRUCK_INTERVAL_MS;
  return rem==0?BANK_TRUCK_INTERVAL_MS:(int)(BANK_TRUCK_INTERVAL_MS-rem);}
 int clampBankTruckDelay(int delayMs){
  return Math.max(-BANK_TRUCK_INTERVAL_MS,
   Math.min(BANK_TRUCK_INTERVAL_MS,delayMs));}
 TrafficCar currentBankTruck(){
  for(TrafficCar truck:traffic)if(truck.type==3)return truck;
  return null;}
 // Distance to the CURRENT bank truck only, from the player's front
 // bumper to the truck's rear bumper. The truck is spawned on its
 // approach exactly 20 s before its scheduled drop (40 s into the
 // run for the first one), far beyond the horizon, so this returns
 // a real, decreasing distance from that moment -- never a
 // countdown to a truck that does not exist yet. After the bag
 // drops, the growing distance stays visible until the truck is
 // no longer ahead.
 int bankTruckDistanceAheadM(){
  TrafficCar truck=currentBankTruck();
  if(truck==null)return -1;
  float gapUnits=(0.84f-playerHalfH())
   -(truck.y+vehHalfH(truck));
  if(gapUnits<=0f)return -1; // alongside/behind: not ahead
  if(!truck.droppedBag&&truck.bankDueMs>0
   &&rElapsedMs<truck.bankDueMs-BANK_TRUCK_APPROACH_MS)
   return -1; // approach has not started yet
  return Math.max(0,Math.round(
   gapUnits*RACE_METRES_PER_BOARD_UNIT));}
 // Normalise the bank-truck schedule after Continue / instance
 // restore, including saves written by v5.3 and earlier (where the
 // saved value was a countdown to a spawn attempt that traffic
 // could block indefinitely). legacyDelayMs<0 means "no legacy
 // field"; savedNextDueMs<=0 means "no v5.4 schedule field".
 void normalizeBankTruckSchedule(int legacyDelayMs,
   long savedNextDueMs){
  TrafficCar truck=currentBankTruck();
  if(truck!=null){
   if(truck.bankDueMs<=0){
    if(truck.droppedBag)truck.bankDueMs=rElapsedMs;
    else{
     double dy=Math.max(0.0,BANK_TRUCK_DROP_Y-truck.y);
     long remainMs=Math.round(Math.max(1.0,
      Math.min(BANK_TRUCK_APPROACH_MS/1000.0,
       Math.pow(dy/BANK_TRUCK_APPROACH_K,2.0/3.0)))*1000.0);
     truck.bankDueMs=rElapsedMs+remainMs;}}
   rNextBankTruckAtMs=truck.droppedBag
    ?truck.bankDueMs+BANK_TRUCK_INTERVAL_MS
    :truck.bankDueMs;}
  else if(savedNextDueMs>0)rNextBankTruckAtMs=savedNextDueMs;
  else if(legacyDelayMs>=0){
   // v5.3 countdown to the (blockable) spawn attempt: treat it as
   // time until the drop, but always leave at least a short
   // visible approach so a rescued schedule never pops in.
   rNextBankTruckAtMs=rElapsedMs
    +Math.max(5000,legacyDelayMs);}
  else rNextBankTruckAtMs=rElapsedMs
   +bankTruckDelayFromElapsed(rElapsedMs);
  while(rNextBankTruckAtMs+BANK_TRUCK_APPROACH_MS<=rElapsedMs)
   rNextBankTruckAtMs+=BANK_TRUCK_INTERVAL_MS;
  rBankTruckMs=clampBankTruckDelay(
   (int)Math.max(-BANK_TRUCK_INTERVAL_MS,Math.min(
    BANK_TRUCK_INTERVAL_MS,rNextBankTruckAtMs-rElapsedMs)));}
 boolean rLeftHeld=false,rRightHeld=false,rBrakeHeld=false,rSpeedHeld=false; // multi-touch state
 void syncRaceControls(){rSteerDir=rLeftHeld&&!rRightHeld?-1:rRightHeld&&!rLeftHeld?1:0;
  rThrottle=rBrakeHeld?-1:rSpeedHeld?1:0;} // brake wins if both pedals held
 void clearRaceControls(){rLeftHeld=rRightHeld=rBrakeHeld=rSpeedHeld=false;syncRaceControls();}
 float rDistance=0,carX=0.5f,carTargetX=0.5f,roadOffset=0,rRamp=0;
 float carVelX=0,rSpeedFrac=0; // physics: lateral velocity + longitudinal speed fraction (inertia/braking)
 boolean rRunning=false,rPaused=false,rOver=false,rRecorded=false;
 long rLifeGraceUntilMs=0;int rLivesUsed=0;float rOvertakePan=0f; // Life + passing-car stereo side
 int rControlMode=0; // 0 arrows, 1 steering wheel, 2 tilt sensor
 float wheelAngle=0,tiltSteer=0,tiltBase=0,tiltFiltered=0;boolean wheelTouching=false,rCamHigh=false,tiltCalibrated=false;
 final List<TrafficCar> raceSorted=new ArrayList<>();
 long rElapsedMs=0;View racingWheelView=null;
 int rWeather=0,rMap=0;boolean rRaceMode=false,rRaceFinished=false;
 int rFinishPos=0,rPrizeCoins=0,rPrizeBonus=0;
 int rCombo=0,rBonusScore=0,rLuckyMs=35000,rRampMs=45000;boolean rEndCounted=false;int rCoinsBanked=0,rMissionOvertaken=0,rMissionCoins=0,rMissionDist=0;
 long rComboUntilMs=0,rPoliceSpeedMs=0,rPoliceCoolUntilMs=0,rPoliceSlowMs=0,rPoliceCloseMs=0;
 int rWanted=0;float rEscapePct=0,rRobProgress=0,rCatchProgress=0;
 long rRobCoolUntilMs=0,rRobberCoolUntilMs=0,rEventBannerUntilMs=0,rSirenMs=0;
 String rEventBanner="";int rNearCombo=0;long rNearComboUntilMs=0;
 // Police chase extras / bank extras (balanced, all real logic)
 long rRoadblockMs=2200,rSpikeMs=3100,rHideMs=12000,rRadioMs=0,rChaseStartMs=0,rWantedUpMs=0,rTrainSeg=-1;
 float rHeliX=0.5f;boolean rHeliActive=false;int rBagStreak=0;
 void policeRadio(String bn,String en){showEventBanner("📻 "+t(bn,en));
  if(sp().getBoolean("event_sound",true)){playGameSound("robberAlert");
   playGameSound("policeSiren");}vibrate(70);}
 TrafficCar findBag(){for(TrafficCar c:traffic)if(c.bag)return c;return null;}
 TrafficCar findGuard(){for(TrafficCar c:traffic)if(c.guard)return c;return null;}
 boolean eventOn(String k){return sp().getBoolean("event_"+k,true);}
 boolean isLandscape(){return getResources().getDisplayMetrics().widthPixels
  >getResources().getDisplayMetrics().heightPixels;}
 void applyGameOrientation(String game){
  boolean land=sp().getBoolean("landscape_"+game,false);
  setRequestedOrientation(land
   ?android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
   :android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);}
 void applyScreenOrientation(){
  if("snake".equals(screen)||"racing".equals(screen)
   ||"tictactoe".equals(screen)||"memory".equals(screen))
   applyGameOrientation(screen);
  else setRequestedOrientation(
   android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);}
 String rEventBannerNext="";
 void showEventBanner(String msg){
  // Queue one deep so heli->roadblock->spike messages are each read.
  if(rElapsedMs<rEventBannerUntilMs-1400&&!rEventBanner.isEmpty()
   &&!rEventBanner.equals(msg)){rEventBannerNext=msg;return;}
  rEventBanner=msg;rEventBannerUntilMs=rElapsedMs+3600;}
 void pumpEventBanner(){
  if(!rEventBannerNext.isEmpty()&&rElapsedMs>=rEventBannerUntilMs-400){
   rEventBanner=rEventBannerNext;rEventBannerNext="";
   rEventBannerUntilMs=rElapsedMs+3000;}}
 float rJumpUntilMs=0;boolean rAirborne=false;long rLandAtMs=0;boolean rWasAirborne=false;
 // v7.6 snake coins/combo/events + ttt events
 int sCoinsRun=0,sCombo=0,sBestComboRun=0,sCoinCell=-1;
 long sLastEatMs=0,sCoinCellUntilMs=0,sPredatorUntilMs=0,sPredatorCoolUntilMs=0;
 int sTreasureCell=-1,sRivalTarget=0,sBossCell=-1,sBossHp=0;
 long sTreasureUntilMs=0,sRivalUntilMs=0,sBossUntilMs=0,sEventCoolUntilMs=0;
 int sMap=0;boolean sWrap=false;int sObstacleLevel=0;
 java.util.Set<Integer> sObstacles=new java.util.HashSet<>();
 int tttTreasureCell=-1;boolean tttChampion=false,tttMysteryPending=false;
 int tttStreakBeforeEnd=0,tttTourYouBeforeEnd=0,tttTourCompBeforeEnd=0,tttTourDrawBeforeEnd=0;
 int tttFriendP1BeforeEnd=0,tttFriendP2BeforeEnd=0,tttFriendDrawBeforeEnd=0;int rPickupMs=18000;long rTurboUntilMs=0,rMagnetUntilMs=0,rShieldUntilMs=0,rFreezeUntilMs=0,rDoubleUntilMs=0,rSlowUntilMs=0;int rPickupCycle=0;long rHornRainbowUntilMs=0;
 static final int RACE_FINISH_M=1500;
 SensorEventListener tiltListener=null;
 TextView racingInfoTv;Button racingStartBtn;View racingBoard;
 // v4.2 frame pacing: racing steps on Choreographer vsync with the
 // real elapsed dt, not a fixed 16ms Handler timer. The old timer
 // drifted against the display refresh (16ms + work, coalesced
 // invalidates), so lane dashes advanced unevenly — two steps in one
 // displayed frame, then one — and looked doubled/flickering at
 // speed. racingTick stays the entry point every existing
 // start/resume/pause call site already uses; it only (re)arms the
 // single vsync chain (racingFramePosted guards against duplicates
 // when a pause/resume happens while a frame callback is pending).
 boolean racingFramePosted=false;long lastRaceFrameNs=0;float raceDtRemainder=0;
 void postRaceFrame(){if(!racingFramePosted){racingFramePosted=true;
  Choreographer.getInstance().postFrameCallback(racingFrame);}}
 Choreographer.FrameCallback racingFrame=new Choreographer.FrameCallback(){
  public void doFrame(long frameTimeNanos){racingFramePosted=false;
   if(!rRunning||rPaused||rOver||!"racing".equals(screen)){
    lastRaceFrameNs=0;raceDtRemainder=0;return;}
   try{startEngineSound();}catch(Throwable ignored){}
   int dtMs;
   if(lastRaceFrameNs==0){dtMs=16;raceDtRemainder=0;}
   else{float exact=(frameTimeNanos-lastRaceFrameNs)/1000000f
     +raceDtRemainder;
    dtMs=(int)exact;raceDtRemainder=exact-dtMs;
    // clamp: a dropped frame/hitch must not teleport the road
    if(dtMs<1){dtMs=1;raceDtRemainder=0;}
    if(dtMs>34){dtMs=34;raceDtRemainder=0;}}
   lastRaceFrameNs=frameTimeNanos;
   // Defensive: a fault in one frame must never take the whole app
   // down. Skip the bad frame; only pause if it keeps happening.
   try{stepRacing(dtMs);raceFrameErrors=0;}
   catch(Throwable err){raceFrameErrors++;
    if(raceFrameErrors>=3){rPaused=true;clearRaceControls();
     try{stopEngineSound();refreshRacingToggle();}catch(Throwable ignored2){}}}
   if(rRunning&&!rPaused&&!rOver&&"racing".equals(screen))postRaceFrame();
   else{lastRaceFrameNs=0;raceDtRemainder=0;}}};
 Runnable racingTick=new Runnable(){public void run(){
  if(!rRunning||rPaused||rOver||!"racing".equals(screen))return;
  lastRaceFrameNs=0;raceDtRemainder=0;postRaceFrame();}};
 // ===== v6.2 exciting features: missions, garage wallet, rewards =====
 String todayKey(){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());}
 int daySeed(){Calendar c=Calendar.getInstance();return c.get(Calendar.YEAR)*372+c.get(Calendar.DAY_OF_YEAR);}
 int garageCoins(){if(!sp().contains("garage_coins"))
   sp().edit().putInt("garage_coins",sp().getInt("stat_racing_coins",0)).apply();
  return Math.max(0,sp().getInt("garage_coins",0));}
 int shopPrice(int cost){return isGold()?Math.max(1,cost/2):cost;}
 String shopDiscountLine(){return isGold()
  ?t("👑 Premium/Gold Discount: Garage-এ সব কেনাকাটায় ৫০% ছাড় চালু!",
     "👑 Premium/Gold discount: 50% off everything you buy in the Garage!")
  :t("👑 Premium/Gold Member-দের Garage-এ কেনাকাটায় ৫০% ছাড়!",
     "👑 Premium/Gold Members get 50% off Garage purchases!");}
 boolean spendGarageCoins(int cost){
  int price=shopPrice(cost);
  if(garageCoins()<price)return false;
  addGarageCoins(-price);return true;}
 void addGarageCoins(int n){int v=Math.max(0,garageCoins()+n);
  sp().edit().putInt("garage_coins",v)
   .putInt("stat_garage_coins_max",Math.max(sp().getInt("stat_garage_coins_max",0),v)).apply();}
 void addBonusPoints(String game,int pts){if(pts<=0)return;ensurePerGamePoints();
  SharedPreferences.Editor e=sp().edit();
  e.putInt("total_points",totalPoints()+pts)
   .putInt("points_"+game,sp().getInt("points_"+game,0)+pts);
  addProfilePoints(e,pts);e.apply();}
 // Daily mission rotates by date; progress counts only today.
 int missionKind(String g){return Math.floorMod(daySeed()+(g.equals("snake")?1:g.equals("tictactoe")?2:g.equals("memory")?3:0),3);}
 int missionTarget(String g){int k=missionKind(g);
  if(g.equals("racing"))return k==0?10:k==1?15:1000;
  if(g.equals("snake"))return k==0?8:k==1?100:15;
  if(g.equals("memory"))return k==0?1:k==1?15:4;
  return k==0?2:k==1?3:1;}
 String missionName(String g){int k=missionKind(g);
  if(g.equals("racing"))return k==0?t("আজ ১০টি গাড়ি Overtake করুন","Overtake 10 cars today")
   :k==1?t("আজ ১৫টি Coin নিন","Collect 15 coins today")
   :t("আজ মোট ১,০০০ মিটার চালান","Drive 1,000 metres today");
  if(g.equals("snake"))return k==0?t("আজ ৮টি খাবার খান","Eat 8 foods today")
   :k==1?t("আজ Snake Score ১০০ করুন","Reach Snake score 100 today")
   :t("আজ সাপ ১৫ ভাগ লম্বা করুন","Grow the snake to 15 today");
  if(g.equals("memory"))return k==0?t("আজ Memory Match ১ বার শেষ করুন","Finish Memory Match once today")
   :k==1?t("আজ Memory Match-এ ১৫ জোড়া মেলান","Match 15 Memory pairs today")
   :t("আজ Memory Match-এ Combo x৪ করুন","Reach a x4 Memory combo today");
  return k==0?t("আজ Tic Tac Toe-তে ২ বার জিতুন","Win Tic Tac Toe twice today")
   :k==1?t("আজ Tic Tac Toe ৩ Round খেলুন","Play 3 Tic Tac Toe rounds today")
   :t("আজ Computer-কে ১ বার হারান","Beat the computer once today");}
 int missionRewardCoins(String g){int base=g.equals("racing")?100:g.equals("snake")?80:g.equals("memory")?60:50;
  return isGold()&&new Random().nextBoolean()?base*2:base;}
 void missionResetIfNewDay(){String today=todayKey();
  if(!today.equals(sp().getString("mission_day",""))){
   SharedPreferences.Editor e=sp().edit();e.putString("mission_day",today);
   for(String k:new String[]{"dm_racing_overtake","dm_racing_coins","dm_racing_dist",
    "dm_snake_food","dm_snake_score","dm_snake_len","dm_ttt_wins","dm_ttt_games",
    "dm_ttt_beat","dm_memory_wins","dm_memory_pairs","dm_memory_combo"})e.putInt(k,0);
   for(String g:new String[]{"racing","snake","tictactoe","memory"})
    e.putBoolean("mission_claimed_"+g,false);
   e.apply();}}
 int missionProgress(String g){missionResetIfNewDay();int k=missionKind(g);
  if(g.equals("racing"))return sp().getInt(k==0?"dm_racing_overtake":k==1?"dm_racing_coins":"dm_racing_dist",0);
  if(g.equals("snake"))return sp().getInt(k==0?"dm_snake_food":k==1?"dm_snake_score":"dm_snake_len",0);
  if(g.equals("memory"))return sp().getInt(k==0?"dm_memory_wins":k==1?"dm_memory_pairs":"dm_memory_combo",0);
  return sp().getInt(k==0?"dm_ttt_wins":k==1?"dm_ttt_games":"dm_ttt_beat",0);}
 boolean missionClaimed(String g){missionResetIfNewDay();
  return sp().getBoolean("mission_claimed_"+g,false);}
 String missionLine(String g){return "🎯 "+t("Daily Mission: ","Daily Mission: ")
  +missionName(g)+"  •  "+num(Math.min(missionProgress(g),missionTarget(g)))
  +"/"+num(missionTarget(g))
  +(missionClaimed(g)?t("  ✅ শেষ! Reward পেয়েছেন","  ✅ Done! Reward claimed")
   :"  •  🎁 "+num(missionRewardCoins(g))+t(" Coin +৫০ Points"," coins +50 points"));}
 void missionAdd(String key,int delta){missionResetIfNewDay();
  sp().edit().putInt(key,sp().getInt(key,0)+delta).apply();}
 void missionSetMax(String key,int v){missionResetIfNewDay();
  if(v>sp().getInt(key,0))sp().edit().putInt(key,v).apply();}
 void missionCheck(String g){missionResetIfNewDay();
  if(missionClaimed(g)||missionProgress(g)<missionTarget(g))return;
  sp().edit().putBoolean("mission_claimed_"+g,true)
   .putInt("stat_missions_done",sp().getInt("stat_missions_done",0)+1).apply();
  int coins=missionRewardCoins(g);addGarageCoins(coins);addBonusPoints(g,50);
  if(g.equals("snake"))sCoinsRun+=coins;
  playGameSound("star");
  toast(t("🎯 Daily Mission শেষ! +","🎯 Daily Mission complete! +")+num(coins)
   +t(" Coin +৫০ Points"," coins +50 points"));}
 // Weekly challenge: resets each ISO week.
 String weekKey(){Calendar c=Calendar.getInstance();
  return c.get(Calendar.YEAR)+"-W"+c.get(Calendar.WEEK_OF_YEAR);}
 void weeklyResetIfNew(){String wk=weekKey();
  if(!wk.equals(sp().getString("weekly_key","")))
   sp().edit().putString("weekly_key",wk).putInt("weekly_games",0)
    .putBoolean("weekly_claimed",false).apply();}
 String weeklyLine(){weeklyResetIfNew();
  return "📅 "+t("Weekly Challenge: এই সপ্তাহে ২০টি গেম শেষ করুন","Weekly Challenge: finish 20 games this week")
   +"  •  "+num(Math.min(20,sp().getInt("weekly_games",0)))+"/"+num(20)
   +(sp().getBoolean("weekly_claimed",false)?t("  ✅ শেষ!","  ✅ Done!")
    :"  •  🎁 "+num(300)+" Coin");}
 void weeklyGameFinished(String g){weeklyResetIfNew();
  if(!g.equals("snake")&&!g.equals("tictactoe")&&!g.equals("memory"))g="racing";
  int n=sp().getInt("weekly_games",0)+1;
  sp().edit().putInt("weekly_games",n).apply();
  if(n>=20&&!sp().getBoolean("weekly_claimed",false)){
   sp().edit().putBoolean("weekly_claimed",true)
    .putInt("stat_weekly_done",sp().getInt("stat_weekly_done",0)+1).apply();
   int wc=isGold()&&new Random().nextBoolean()?600:300;addGarageCoins(wc);addBonusPoints(g,200);playGameSound("star");
   toast(t("📅 Weekly Challenge শেষ! +","📅 Weekly Challenge complete! +")+num(wc)+t(" Coin +২০০ Points"," coins +200 points"));}}
 // 7-day login reward (once per day, cycles 1..7)
 int loginRewardCoins(int day){int base=new int[]{20,30,50,70,100,150,300}[Math.max(0,Math.min(6,day-1))];
  return isGold()?base*2:base;}
 String loginLine(){String today=todayKey();
  int day=sp().getInt("login_day",0);
  boolean claimed=today.equals(sp().getString("login_claim_day",""));
  int next=claimed?day:(day%7)+1;
  return "📆 "+t("7-Day Login: Day ","7-Day Login: Day ")+num(next)+"/"+num(7)
   +(claimed?t("  ✅ আজকের Reward নেওয়া হয়েছে","  ✅ Today's reward claimed")
    :"  •  🎁 "+num(loginRewardCoins(next))+" Coin");}
 void claimLoginReward(){String today=todayKey();
  if(today.equals(sp().getString("login_claim_day",""))){
   toast(t("আজকের Login Reward আগেই নেওয়া হয়েছে ✅","Today's login reward already claimed ✅"));return;}
  int day=(sp().getInt("login_day",0)%7)+1;
  int coins=loginRewardCoins(day);
  sp().edit().putInt("login_day",day).putString("login_claim_day",today)
   .putInt("stat_login_claims",sp().getInt("stat_login_claims",0)+1).apply();
  addGarageCoins(coins);playGameSound("star");
  toast(t("📆 Day ","📆 Day ")+num(day)+t(" Login Reward: +"," login reward: +")
   +num(coins)+" Coin 🎁");}
 // Daily spin wheel (once a day)
 boolean spinAvailable(){return !todayKey().equals(sp().getString("spin_day",""));}
 void showSpinWheel(){stopTimers();screen="spin";backTo=()->showHome();palette();
  LinearLayout l=col();compactTitle(l,t("🎡 Daily Spin Wheel","🎡 Daily Spin Wheel"),()->showHome());
  LinearLayout c=card();c.setGravity(Gravity.CENTER_HORIZONTAL);
  TextView wheel=tv("🎡",84,TEXT,true);wheel.setGravity(Gravity.CENTER);c.addView(wheel);
  c.addView(tv(t("প্রতিদিন একবার Spin করে Coin জিতুন!","Spin once a day to win coins!"),15,TEXT,true));
  addGap(c,6);
  TextView info=tv(t("সম্ভাব্য Reward: ১০ • ২৫ • ৫০ • ১০০ • ২০০ • ৫০০ Coin (Premium-এ Double-এর সুযোগ)",
   "Possible rewards: 10 • 25 • 50 • 100 • 200 • 500 coins (Premium double chance)")
   +"\n🪙 "+t("Garage Coin: ","Garage coins: ")+num(garageCoins()),14,MUTED);
  info.setGravity(Gravity.CENTER);c.addView(info);l.addView(c);addGap(l,10);
  Button spin=btn(spinAvailable()?t("🎡 Spin করুন","🎡 Spin now")
   :t("✅ আজকের Spin শেষ — কাল আবার","✅ Spun today — come back tomorrow"),spinAvailable());
  spin.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(58)));compactBtn(spin,58,17);
  spin.setOnClickListener(v->{if(!spinAvailable()){toast(t("আজকের Spin আগেই হয়েছে ✅","Already spun today ✅"));return;}
   spin.setEnabled(false);
   if(animOn())wheel.animate().rotationBy(1440f).setDuration(1600)
    .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
   handler.postDelayed(()->{
    if(!"spin".equals(screen))return;
    int[] prizes={10,25,50,50,100,100,200,500};
    int win=prizes[new Random().nextInt(prizes.length)];
    if(isGold()&&new Random().nextBoolean())win*=2; // Premium double-reward chance
    sp().edit().putString("spin_day",todayKey())
     .putInt("stat_spins",sp().getInt("stat_spins",0)+1).apply();
    addGarageCoins(win);playGameSound("star");
    alert(t("🎡 Spin Wheel","🎡 Spin Wheel"),
     t("🎉 আপনি জিতেছেন +","🎉 You won +")+num(win)+" Coin!\n🪙 "
     +t("Garage Coin: ","Garage coins: ")+num(garageCoins()));
    showSpinWheel();},animOn()?1700:100);});
  l.addView(spin);scaffold(l,"home");}
 // Garage: spend coins on car colour + design + name plate
 static final int[] GARAGE_COLORS={0xFF047857,0xFF2563EB,0xFFB91C1C,0xFF7C3AED,
  0xFFEA580C,0xFFDB2777,0xFF111827,0xFFFFD700,0xFF0F766E,0xFF38BDF8,
  0xFF84CC16,0xFF7F1D1D,0xFF1E3A8A,0xFFC0C6CE,0xFFF8FAFC,0xFFF2C6A0};
 static final int[] GARAGE_COLOR_COST={0,30,30,40,40,50,60,120,40,40,40,50,50,60,60,90};
 String[] snakeMapNames(){return new String[]{t("সবুজ মাঠ","Green Field"),
  t("মরুভূমি","Desert"),t("পুকুরপাড়","Pond Side"),
  t("রাতের জঙ্গল","Night Jungle"),t("বরফ মাঠ","Snow Field")};}
 int snakeMapIdx(){int i=Math.max(0,Math.min(4,sp().getInt("snake_map",0)));
  return i>0&&!isGold()?0:i;}
 int snakeObstacleIdx(){int i=Math.max(0,Math.min(3,sp().getInt("snake_obstacles",0)));
  return i>1&&!isGold()?1:i;}
 boolean snakeWrapOn(){return sp().getBoolean("snake_wrap",false)&&isGold();}
 void addSnakeCoins(int n,String why){
  if(n<=0)return;if(isGold()&&new java.util.Random().nextInt(4)==0)n*=2;
  sCoinsRun+=n;addGarageCoins(n);
  sp().edit().putInt("snake_coins_total",sp().getInt("snake_coins_total",0)+n).apply();
  if(animOn())snakeFx.add(new Fx(0.5f,0.16f,"+"+num(n)+" 🪙 "+why,0xFFFFD700,0));}
 void placeSnakeObstacles(){
  sObstacles.clear();sMap=snakeMapIdx();sWrap=snakeWrapOn();
  sObstacleLevel=snakeObstacleIdx();
  int count=sObstacleLevel==0?0:sObstacleLevel==1?6:sObstacleLevel==2?12:18;
  java.util.Random rnd=new java.util.Random(sMap*97L+sObstacleLevel*131L+7);
  int guard=0;
  while(sObstacles.size()<count&&guard++<300){
   int x=1+rnd.nextInt(GRID-2),y=1+rnd.nextInt(GRID-2);
   if(Math.abs(x-GRID/2)<4&&Math.abs(y-GRID/2)<3)continue;
   sObstacles.add(y*GRID+x);}}
 boolean snakeCellBlocked(int x,int y){
  return sObstacles.contains(y*GRID+x);}
 String[] garageColorNames(){return new String[]{
  t("🟢 Emerald (Free)","🟢 Emerald (Free)"),t("🔵 নীল","🔵 Blue"),
  t("🔴 লাল","🔴 Red"),t("🟣 বেগুনি","🟣 Purple"),
  t("🟠 কমলা","🟠 Orange"),t("🩷 গোলাপি","🩷 Pink"),
  t("⚫ কালো","⚫ Black"),t("👑 সোনালি Gold","👑 Gold"),
  t("🦚 Teal","🦚 Teal"),t("☁️ Sky Blue","☁️ Sky Blue"),
  t("🍋 Lime","🍋 Lime"),t("🍷 Maroon","🍷 Maroon"),
  t("🌌 Navy","🌌 Navy"),t("🪙 Silver","🪙 Silver"),
  t("🤍 সাদা","🤍 White"),t("🌹 Rose Gold","🌹 Rose Gold")};}
 String[] garageDesignNames(){return new String[]{
  t("সাধারণ (Free)","Plain (Free)"),t("🏁 Racing Stripe","🏁 Racing Stripe"),
  t("🔥 আগুনের Flames","🔥 Flames"),t("⭐ Star Design","⭐ Star Design"),
  t("👑 Crown Design","👑 Crown Design"),t("🌌 Galaxy","🌌 Galaxy"),
  t("🇧🇩 Bangladesh Flag","🇧🇩 Bangladesh Flag"),t("💡 Neon Lines","💡 Neon Lines")};} 
 static final int[] GARAGE_DESIGN_COST={0,40,70,80,120,100,100,110};
 int garageColorIdx(){int i=Math.max(0,Math.min(GARAGE_COLORS.length-1,
  sp().getInt("garage_color",0)));return i>=4&&!isGold()?0:i;}
 int garageDesignIdx(){int i=Math.max(0,Math.min(GARAGE_DESIGN_COST.length-1,
  sp().getInt("garage_design",0)));return i>=2&&!isGold()?0:i;}
 int garageStickerIdx(){int i=Math.max(0,Math.min(STICKER_COST.length-1,
  sp().getInt("garage_sticker",0)));return i>=2&&!isGold()?0:i;}
 boolean premiumOnlyItem(int idx,int normalCount){return idx>=normalCount&&!isGold();}
 void premiumLockGate(String label){
  goldGate(label+" — Premium/Gold-এর জন্য। Normal-এ দেখা যাবে, ব্যবহার করা যাবে না",
   label+" — Premium/Gold only. Normal can view it but not use it",1);}
 boolean garageOwned(String key,int idx){if(idx==0)return true;
  String owned=sp().getString(key,"");
  for(String part:owned.split(","))if(part.equals(String.valueOf(idx)))return true;
  return false;}
 void garageBuy(String key,int idx,int cost,Runnable after){
  if(garageCoins()<shopPrice(cost)){toast(t("Coin কম আছে — গেম খেলে Coin জমান 🪙",
   "Not enough coins — play to earn more 🪙"));return;}
  addGarageCoins(-shopPrice(cost));
  String owned=sp().getString(key,"");
  sp().edit().putString(key,owned.isEmpty()?String.valueOf(idx):owned+","+idx).apply();
  playGameSound("star");after.run();}
 String carPlateName(){String n=sp().getString("car_plate_name","MASH").trim();
  return n.isEmpty()?"MASH":n.toUpperCase(Locale.US);}
 String garageReturnScreen="setup_racing",shopReturnScreen="home",garageFocus="racing";
 String goldReturnScreen="settings",badgesReturnScreen="home",soundReturnScreen="settings";
 void returnToScreen(String key){openScreen(key);}
 /** Open any screen by its key (back-history target). Unknown or
     non-navigable keys fall back to Home, never to exiting. */
 void openScreen(String key){
  if(key==null){showHome();return;}
  if(key.startsWith("setup_")){showGameSetup(key.substring(6));return;}
  if(key.startsWith("major_")){showMajorPage(key.substring(6));return;}
  switch(key){
   case "home":showHome();break;
   case "games":showGames();break;
   case "stats":showStats();break;
   case "profile":showProfile();break;
   case "settings":showSettings();break;
   case "spin":showSpinWheel();break;
   case "leaderboard":showLeaderboard();break;
   case "major":showMajorHub();break;
   case "garage":showGarage("garage");break;
   case "coinshop":showCoinShop("coinshop");break;
   case "badges":showBadges("badges");break;
   case "gold":showGold("gold");break;
   case "sound":showSound("sound");break;
   case "editprofile":showEditProfile();break;
   case "events":showGameEvents();break;
   case "language":showLanguage();break;
   case "appearance":showAppearance();break;
   case "notifications":showNotifications();break;
   case "security":showSecurity();break;
   case "backup":showBackup();break;
   case "update":showUpdate();break;
   case "features":showFeatures();break;
   case "privacy":showPrivacy();break;
   case "developer":showDeveloper();break;
   case "bug":showBugReport();break;
   case "quizstart":showQuizStart();break;
   // A game is never a back target: its Setup is (Pause/Exit rule).
   case "snake":case "tictactoe":case "racing":case "memory":
    showGameSetup(key);break;
   case "memorycollection":showMemoryCollection();break;
   case "quiz":case "quizresult":showQuizStart();break;
   default:showHome();}}
 /** History key for a screen, or null if it must never be a Back
     target. Home/tabs ARE pushable (literal previous page); only
     splash/lock/locksetup/intro are excluded. A live game maps to
     its Setup (Quiz to its start page) so Back never re-enters a
     running game. */
 String navKeyFor(String key){
  if(key==null||"splash".equals(key)||"lock".equals(key)
   ||"locksetup".equals(key)||"intro".equals(key))return null;
  if("snake".equals(key)||"tictactoe".equals(key)
   ||"racing".equals(key)||"memory".equals(key))return "setup_"+key;
  if("quiz".equals(key)||"quizresult".equals(key))return "quizstart";
  return key;}
 boolean navPushable(String key){return navKeyFor(key)!=null;}
 /** Record every rendered screen (called from scaffold, the one
     place every screen passes through). Same-screen refreshes and
     rotation re-renders are ignored. Forward navigation pushes
     the exact previous screen — including Home and tabs, with no
     clearing on Home and no pop-to truncation when a tab/setup is
     revisited. The only de-duplication is the game->Setup mapping:
     Setup -> game -> Setup/Home must not stack the same Setup
     twice (that would make one Back press look like a no-op). */
 void recordNavigation(){
  if(screen==null||screen.equals(navCurrent)){navGoingBack=false;return;}
  if(!navGoingBack){
   String prev=navKeyFor(navCurrent);
   if(prev!=null&&!prev.equals(screen)
    &&(navHistory.isEmpty()
     ||!prev.equals(navHistory.get(navHistory.size()-1)))){
    navHistory.add(prev);
    while(navHistory.size()>500)navHistory.remove(0);}}
  navGoingBack=false;navCurrent=screen;}
 /** Back: pop the exact previous screen (never pushes the current
     one). Empty stack on a non-Home screen goes straight Home;
     empty stack on Home is a no-op here (system Back exits, in
     onBackPressed). Never exits by itself. */
 void goBack(){
  collectPartialPoints();
  String target=null;
  while(!navHistory.isEmpty()){
   String t=navKeyFor(navHistory.remove(navHistory.size()-1));
   if(t==null||t.equals(screen))continue;
   target=t;break;}
  if(target==null){
   if("home".equals(screen))return;
   target="home";}
  navGoingBack=true;stopTimers();
  setRequestedOrientation(
   android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
  openScreen(target);}
 // Distinct purchasable car types: silhouette changes in preview AND in game.
 static final int[] GARAGE_TYPE_COST={0,80,140,260,320,200,50,280,300,180,300,450,380,420,
  340,300,160,150,330,270,420,480,520,460,560,500,700,620,650,580,600,600};
 // category: 0 Car, 1 Bike, 2 Truck, 3 Special
 static final int[] GARAGE_TYPE_CAT={0,0,0,0,0,2,0,0,0,0,0,0,0,0,
  1,1,1,1,1,1,2,2,2,2,2,2,3,3,3,3,3,3};
 String garageVehicleCat="car";
 String[] garageTypeNames(){return new String[]{
  t("🚗 Sedan","🚗 Sedan"),t("🚙 Hatchback","🚙 Hatchback"),
  t("🛻 SUV","🛻 SUV"),t("🏎️ Sports Car","🏎️ Sports Car"),
  t("🔥 Muscle Car","🔥 Muscle Car"),t("🛻 Pickup Truck","🛻 Pickup Truck"),
  t("🚕 City Car","🚕 City Car"),t("🌤️ Convertible","🌤️ Convertible"),
  t("🚓 Police Car","🚓 Police Car"),t("🚖 Taxi","🚖 Taxi"),
  t("🚑 Ambulance","🚑 Ambulance"),t("👑 Luxury Car","👑 Luxury Car"),
  t("⚡ Electric Car","⚡ Electric Car"),t("🕰️ Vintage Car","🕰️ Vintage Car"),
  t("🏍️ Sports Bike","🏍️ Sports Bike"),t("🛵 Cruiser Bike","🛵 Cruiser Bike"),
  t("🛴 Scooter","🛴 Scooter"),t("📦 Delivery Bike","📦 Delivery Bike"),
  t("🚨 Police Bike","🚨 Police Bike"),t("⛰️ Dirt Bike","⛰️ Dirt Bike"),
  t("🚚 Cargo Truck","🚚 Cargo Truck"),t("⛽ Tanker Truck","⛽ Tanker Truck"),
  t("🚒 Fire Truck","🚒 Fire Truck"),t("🚌 Bus","🚌 Bus"),
  t("📦 Container Truck","📦 Container Truck"),t("🏗️ Dump Truck","🏗️ Dump Truck"),
  t("👑 Golden Car","👑 Golden Car"),t("💡 Neon Car","💡 Neon Car"),
  t("🌈 Rainbow Car","🌈 Rainbow Car"),t("🇧🇩 Bangladesh Flag Car","🇧🇩 Bangladesh Flag Car"),
  t("🌙 Eid Special Car","🌙 Eid Special Car"),t("🕌 Ramadan Special Car","🕌 Ramadan Special Car")};}
 String[] garageTypeDescs(){return new String[]{
  t("সাধারণ সুন্দর গাড়ি","Classic family car"),t("ছোট, পেছনে Spoiler","Compact with spoiler"),
  t("উঁচু, Roof Rail","Tall with roof rails"),t("নিচু, বড় Wing, দ্রুত","Low, big wing, fast"),
  t("চওড়া, শক্তিশালী","Wide and powerful"),t("পেছনে খোলা Bed","Open cargo bed"),
  t("ছোট শহুরে গাড়ি, সহজ Steering","Small city car, easy steering"),
  t("খোলা ছাদ","Open-top roof"),t("Siren Light Bar","Siren light bar"),
  t("হলুদ Taxi Sign","Taxi sign on top"),t("লাল Cross ও Siren","Red cross and siren"),
  t("লম্বা, রাজকীয়","Long and royal"),t("নীল Electric Glow","Blue electric glow"),
  t("পুরনো দিনের গোল Light","Retro round lights"),
  t("সরু, খুব Agile","Narrow and very agile"),t("চওড়া Handle, আরামদায়ক","Wide handle, relaxed"),
  t("ছোট Scooter, সহজ","Small easy scooter"),t("পেছনে Delivery Box","Delivery box behind"),
  t("Police Siren Bike","Police siren bike"),t("উঁচু Mudguard","High mudguard"),
  t("বড় Cargo Box","Big cargo box"),t("গোল Tank","Round tank body"),
  t("লাল, Ladder ও Siren","Red, ladder and siren"),t("লম্বা জানালার সারি","Long row of windows"),
  t("লম্বা Container","Long container"),t("খোলা Dump Bed","Open dump bed"),
  t("ঝকঝকে সোনালি","Shining gold"),t("Neon Glow Line","Neon glow lines"),
  t("রংধনু রঙ","Rainbow colours"),t("সবুজ-লাল পতাকার রঙ","Green-red flag colours"),
  t("ঈদের সাজ","Eid decoration"),t("রমজানের সাজ","Ramadan decoration")};}
 boolean vehiclePremiumOnly(int idx){return !(idx==0||idx==1||idx==2||idx==6);}
 int garageTypeRawIdx(){return Math.max(0,Math.min(GARAGE_TYPE_COST.length-1,
  sp().getInt("garage_type",0)));}
 int garageTypeIdx(){int i=garageTypeRawIdx();
  if(isGold()&&sp().getBoolean("seasonal_skin_auto",true)){
   int season=seasonalKind();if(season==5)return 30;if(season==4)return 31;}
  return vehiclePremiumOnly(i)&&!isGold()?0:i;}
 boolean isElectricVehicle(){int i=garageTypeIdx();
  return i==12||i==16||i==27;} // Electric Car, Scooter, Neon Car
 String fuelIcon(){return isElectricVehicle()?"🔋":"⛽";}
 String fuelName(){return isElectricVehicle()?t("Battery","Battery"):t("Fuel","Fuel");}
 String fuelPickupName(){return isElectricVehicle()
  ?t("Charging Pack","Charging pack"):t("Fuel Bottle","Fuel bottle");}
 float vehicleWidthFrac(){int i=garageTypeIdx();
  return GARAGE_TYPE_CAT[i]==1?0.62f:GARAGE_TYPE_CAT[i]==2?1.22f:
   i==3||i==14?0.94f:1f;}
 float vehicleGripMul(){int i=garageTypeIdx();
  return GARAGE_TYPE_CAT[i]==1?1.22f:GARAGE_TYPE_CAT[i]==2?0.82f:
   i==3||i==12?1.10f:1f;}
 float vehicleAccelMul(){int i=garageTypeIdx();
  return i==3||i==12||i==14?1.18f:GARAGE_TYPE_CAT[i]==2?0.84f:
   GARAGE_TYPE_CAT[i]==1?1.10f:1f;}
 int upgradeLevel(String k){return Math.max(0,Math.min(5,sp().getInt("upgrade_"+k,0)));}
 static final int[] UPGRADE_COST={50,80,110,150,200};
 String favouriteVehicleName(){int i=Math.max(0,Math.min(GARAGE_TYPE_COST.length-1,
  sp().getInt("favourite_vehicle",0)));return garageTypeNames()[i];}
 String[] stickerNames(){return new String[]{"⭐ Star","🔥 Fire","🌙 Moon",
  "🏆 Trophy","🦁 Lion","🌈 Rainbow","⚡ Bolt","🐯 Tiger","🦅 Eagle","💎 Diamond"};}
 static final int[] STICKER_COST={0,30,40,60,80,100,50,90,90,120};
 // Purchasable horn types (v7.0): each its own bundled sound.
 static final String[] HORN_FILES={"horn.wav","horn_truck.wav",
  "horn_sports.wav","horn_musical.wav","horn_train.wav","horn_royal.wav"};
 static final int[] HORN_COST={0,50,70,100,140,200};
 String[] hornNames(){return new String[]{
  t("📯 Classic Horn (Free)","📯 Classic Horn (Free)"),
  t("🚛 Truck Horn — গভীর","🚛 Truck Horn — deep"),
  t("🏎️ Sports Horn — তীক্ষ্ণ","🏎️ Sports Horn — sharp"),
  t("🎵 Musical Horn — সুর","🎵 Musical Horn — melody"),
  t("🚂 Train Horn — জোরালো","🚂 Train Horn — powerful"),
  t("👑 Royal Horn — Fanfare","👑 Royal Horn — fanfare")};}
 int garageHornIdx(){int i=Math.max(0,Math.min(HORN_FILES.length-1,
  sp().getInt("garage_horn",0)));return i>=2&&!isGold()?0:i;}
 String hornFile(){int h=garageHornIdx();if(h!=0)return HORN_FILES[h];
  int v=garageTypeIdx();if(GARAGE_TYPE_CAT[v]==2)return HORN_FILES[1];
  if(v==3||v==14||v==26)return HORN_FILES[2];return HORN_FILES[0];}
 void previewHorn(int idx){
  // Hear a horn in the Garage before buying/selecting it.
  try{int id=premiumSoundId(HORN_FILES[idx]);
   if(id==0)return;
   premiumPool.autoResume();
   float v=Math.max(0.85f,effectVolume()/100f);
   if(premiumLoaded.contains(id))premiumPool.play(id,v,v,10,0,1f);
   else handler.postDelayed(()->{try{
     if(premiumLoaded.contains(id))premiumPool.play(id,v,v,10,0,1f);
    }catch(Throwable ignored){}},450);
  }catch(Throwable ignored){}}
 String[] snakeSkinNames(){return new String[]{"🟢 "+t("সবুজ","Green"),
  "🟠 "+t("কমলা","Orange"),"🔵 "+t("নীল","Blue"),"🩷 "+t("গোলাপি","Pink"),
  "🟣 "+t("বেগুনি","Purple"),"👑 "+t("সোনালি Glow","Golden Glow"),
  "🐍 "+t("কালো Cobra","Black Cobra"),"🦓 "+t("ডোরাকাটা","Striped"),
  "🌈 Rainbow","🔥 "+t("আগুন Fire Trail","Fire Trail"),
  "❄️ "+t("বরফ Ice Trail","Ice Trail"),"🌌 Galaxy"};}
 static final int[] SNAKE_SKIN_COST={0,40,60,80,100,160,140,120,180,170,170,200};
 int snakeSkinIdx(){int i=Math.max(0,Math.min(SNAKE_SKIN_COST.length-1,
  sp().getInt("snake_skin",0)));return i>=2&&!isGold()?0:i;}
 int[] snakeSkinColorsFor(int idx){switch(idx){
  case 1:return new int[]{0xFFFDE68A,0xFFF59E0B};
  case 2:return new int[]{0xFFBAE6FD,0xFF0284C7};
  case 3:return new int[]{0xFFFBCFE8,0xFFDB2777};
  case 4:return new int[]{0xFFE9D5FF,0xFF7C3AED};
  case 5:return new int[]{0xFFFFF3C4,0xFFD4AF37};
  case 6:return new int[]{0xFF4B5563,0xFF05070D};
  case 7:return new int[]{0xFF111827,0xFFF8FAFC};
  case 8:return new int[]{0xFFEF4444,0xFF8B5CF6};
  case 9:return new int[]{0xFFFDE68A,0xFFDC2626};
  case 10:return new int[]{0xFFFFFFFF,0xFF0284C7};
  case 11:return new int[]{0xFFC4B5FD,0xFF2E1065};
  default:return new int[]{0xFFBEF264,0xFF65A30D};}}
 String[] tttThemeNames(){return new String[]{"🟡🔵 Classic","🟢🩷 Mint Pink",
  "🟣🟡 Royal","🔴🟢 Fire Green","⚪👑 Gold VIP","🪵 Wood",
  "💡 Neon","🌌 Space","🌸 Flower","🇧🇩 Bangladesh Flag"};}
 static final int[] TTT_THEME_COST={0,40,60,80,140,70,100,110,90,100};
 int tttThemeIdx(){int i=Math.max(0,Math.min(TTT_THEME_COST.length-1,
  sp().getInt("ttt_theme",0)));return i>=1&&!isGold()?0:i;}
 // columns: x,o,board1..3,cell1..3,border,assetAlpha
 static final int[][] TTT_THEME={
  {0xFFFFD700,0xFF38BDF8,0xFF0B2A4A,0xFF071A30,0xFF030D1A,0xFF123A5E,0xFF0B2A4A,0xFF06182E,0x6638BDF8,30},
  {0xFF4ADE80,0xFFF472B6,0xFF052E22,0xFF064E3B,0xFF021A12,0xFF0B5C40,0xFF07402D,0xFF04281B,0x664ADE80,30},
  {0xFFA78BFA,0xFFFACC15,0xFF2E1065,0xFF4C1D95,0xFF170A33,0xFF5B21B6,0xFF3B1478,0xFF22094A,0x66A78BFA,30},
  {0xFFFF6B6B,0xFF34D399,0xFF450A0A,0xFF7F1D1D,0xFF1C0505,0xFF5C1717,0xFF38100F,0xFF200707,0x66F87171,30},
  {0xFFFFFFFF,0xFFFFD700,0xFF201503,0xFF3A2A05,0xFF0D0901,0xFF4A3708,0xFF2E2104,0xFF171003,0x99FFD700,30},
  {0xFF92400E,0xFFFDE68A,0xFF92400E,0xFF451A03,0xFF1C0A00,0xFFB45309,0xFF92400E,0xFF451A03,0x66451A03,36},
  {0xFF22D3EE,0xFFF472B6,0xFF020617,0xFF0F172A,0xFF000000,0xFF0B1226,0xFF111827,0xFF020617,0x6622D3EE,36},
  {0xFFC4B5FD,0xFF38BDF8,0xFF1E1B4B,0xFF0F172A,0xFF020617,0xFF312E81,0xFF1E1B4B,0xFF020617,0x66C4B5FD,36},
  {0xFFF472B6,0xFF4ADE80,0xFF831843,0xFF14532D,0xFF052E16,0xFF831843,0xFF9D174D,0xFF14532D,0x66F472B6,36},
  {0xFF006A4E,0xFFF42A41,0xFF006A4E,0xFF064E3B,0xFF022C22,0xFF009444,0xFF006A4E,0xFF004D38,0x66F42A41,36}};
 static final String[] TTT_SYM_X={"","","","","","🪵","✖","⭐","🌸","🇧🇩"};
 static final String[] TTT_SYM_O={"","","","","","🍂","⭕","🪐","🌼","🔴"};
 int[] tttThemeColorsFor(int idx){int[] r=TTT_THEME[Math.max(0,
  Math.min(TTT_THEME.length-1,idx))];return new int[]{r[0],r[1]};}
 String[] memoryThemeNames(){return new String[]{
  "🟢 "+t("Emerald Classic","Emerald Classic"),"🌊 "+t("Ocean","Ocean"),
  "🌅 "+t("Sunset","Sunset"),"🟣 "+t("Royal Purple","Royal Purple"),
  "🇧🇩 Bangladesh Flag","🪵 Wood","💡 Neon","🌌 Space",
  "🌸 Flower","👑 "+t("Golden VIP","Golden VIP")};}
 static final int[] MEMORY_THEME_COST={0,40,60,80,100,70,110,120,90,160};
 int memoryThemeIdx(){int i=Math.max(0,Math.min(MEMORY_THEME_COST.length-1,
  sp().getInt("memory_theme",0)));return i>=2&&!isGold()?0:i;}
 int[] memoryThemeColorsFor(int idx){switch(idx){
  case 1:return new int[]{0xFF0369A1,0xFF38BDF8};
  case 2:return new int[]{0xFF9A3412,0xFFF59E0B};
  case 3:return new int[]{0xFF581C87,0xFFC084FC};
  case 4:return new int[]{0xFF006A4E,0xFFF42A41};
  case 5:return new int[]{0xFF92400E,0xFFFDE68A};
  case 6:return new int[]{0xFF111827,0xFF22D3EE};
  case 7:return new int[]{0xFF1E1B4B,0xFFA78BFA};
  case 8:return new int[]{0xFF831843,0xFFF472B6};
  case 9:return new int[]{0xFF451A03,0xFFFFD700};
  default:return new int[]{0xFF064E3B,0xFF34D399};}}
 String priceStatus(int cost,boolean owned,boolean sel){
  String price=cost<=0?t("🆓 ফ্রি","🆓 Free")
   :"🪙 "+num(shopPrice(cost))+(isGold()&&cost>0
     ?t(" (৫০% ছাড়, আসল "," (50% off, was ")+num(cost)+")":"");
  return price+(sel?t("  •  ✅ বাছাই করা","  •  ✅ Selected")
   :owned?t("  •  কেনা আছে","  •  Owned"):"");}
 static class ShopItem{String label,sub;View preview;int cost;
  boolean owned,sel,locked;Runnable action;
  ShopItem(String l,String sub,View pv,int c,boolean o,boolean sel,Runnable a){
   label=l;this.sub=sub;preview=pv;cost=c;owned=o;this.sel=sel;action=a;}
  ShopItem locked(boolean v){locked=v;return this;}}
 void addShopGrid(LinearLayout parent,java.util.List<ShopItem> items){
  int cols=isLandscape()?3:2;
  for(int i=0;i<items.size();i+=cols){
   LinearLayout r=row();r.setGravity(Gravity.TOP);
   for(int j=i;j<Math.min(i+cols,items.size());j++){ShopItem it=items.get(j);
    LinearLayout cell=col();cell.setPadding(dp(7),dp(7),dp(7),dp(7));
    cell.setBackground(ripple(bg(it.sel?blend(CARD2,ACCENT,0.22f):CARD,16,
     it.sel?2:1,it.sel?ACCENT:LINE),blend(ACCENT,0x00000000,0.5f)));
    cell.setElevation(dp(2));
    it.preview.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(72)));
    cell.addView(it.preview);addGap(cell,5);
    TextView name=tv((it.sel?"✅ ":it.locked?"🔒👑 ":"")+it.label,13,TEXT,true);
    name.setSingleLine(false);name.setEllipsize(null);cell.addView(name);
    if(it.sub!=null&&!it.sub.isEmpty()){
     TextView sub=tv(it.sub,11,MUTED);sub.setSingleLine(false);
     sub.setEllipsize(null);cell.addView(sub);}
    TextView price=tv((it.locked?t("🔒👑 Premium/Gold only • ","🔒👑 Premium/Gold only • "):"")
     +priceStatus(it.cost,it.owned,it.sel),12,ACCENT,true);
    price.setSingleLine(false);price.setEllipsize(null);cell.addView(price);
    cell.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
    cell.setClickable(true);cell.setFocusable(true);
    cell.setContentDescription(it.label+", "+priceStatus(it.cost,it.owned,it.sel));
    cell.setOnClickListener(v->{feedback(true);it.action.run();});
    pressAnim(cell);r.addView(cell);
    if(j<i+1&&j+1<items.size())addHGap(r,7);}
   LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);
   rp.setMargins(0,0,0,dp(7));r.setLayoutParams(rp);parent.addView(r);}}
 boolean shopOwned(String key,int idx){return idx==0
  ||sp().getBoolean(key+idx,false)||garageOwned(key,idx);}
 void shopBuyOrSelect(String label,String key,int idx,int cost,
   String selectKey,Runnable refresh){shopBuyOrSelect(label,key,idx,cost,selectKey,refresh,false);}
 void shopBuyOrSelect(String label,String key,int idx,int cost,
   String selectKey,Runnable refresh,boolean premiumOnly){
  if(premiumOnly&&!isGold()){premiumLockGate(label);return;}
  if(shopOwned(key,idx)){
   if(selectKey!=null)sp().edit().putInt(selectKey,idx).apply();
   refresh.run();return;}
  int price=shopPrice(cost);
  if(garageCoins()<price){
   alert(t("🪙 Coin কম","🪙 Not enough coins"),
    label+"\n"+t("দাম: 🪙 ","Price: 🪙 ")+num(price)
    +(isGold()&&cost>0?t(" (Premium/Gold ৫০% ছাড়, আসল 🪙 ",
       " (Premium/Gold 50% off, was 🪙 ")+num(cost)+")":"")
    +"\n"+t("আপনার Coin: 🪙 ","Your coins: 🪙 ")+num(garageCoins())
    +"\n\n"+t("আরও Coin লাগবে — গেম, Daily Mission, Spin Wheel, Login Reward, Weekly Challenge থেকে Coin পাবেন, অথবা 🔄 Coin Shop-এ Points Swap করে Coin নিন।",
     "You need more coins — earn them from games, Daily Missions, Spin Wheel, login rewards and Weekly Challenge, or swap Points for coins in the 🔄 Coin Shop."));
   return;}
  confirm(t("🛒 কিনবেন?","🛒 Buy this?"),
   label+"\n"+t("দাম: 🪙 ","Price: 🪙 ")+num(price)
   +(isGold()&&cost>0?t(" (Premium/Gold ৫০% ছাড়, আসল 🪙 ",
      " (Premium/Gold 50% off, was 🪙 ")+num(cost)+")":"")
   +"\n"+t("আপনার Coin: 🪙 ","Your coins: 🪙 ")+num(garageCoins())
   +t("  →  কেনার পর: 🪙 ","  →  After buying: 🪙 ")+num(garageCoins()-price),
   ()->{
    if(!spendGarageCoins(cost))return;
    sp().edit().putBoolean(key+idx,true).apply();
    if(key.startsWith("garage_"))garageBuyMark(key,idx);
    if(selectKey!=null)sp().edit().putInt(selectKey,idx).apply();
    playGameSound("coin");toast(t("🛒 কেনা হয়েছে!","🛒 Purchased!"));
    refresh.run();});}
 static final int[] VEHICLE_DEFAULT_COLOR={0xFF2563EB,0xFFEA580C,0xFF0F766E,0xFFDC2626,
  0xFF111827,0xFF84CC16,0xFFFACC15,0xFFDB2777,0xFFF8FAFC,0xFFFACC15,
  0xFFFFFFFF,0xFF7C3AED,0xFF38BDF8,0xFF92400E,0xFFDC2626,0xFF1E3A8A,
  0xFF38BDF8,0xFFF59E0B,0xFFF8FAFC,0xFF65A30D,0xFF2563EB,0xFFC0C6CE,
  0xFFDC2626,0xFF0F766E,0xFF7C3AED,0xFFEA580C,0xFFFFD700,0xFF164E63,
  0xFFDB2777,0xFF006A4E,0xFF0F766E,0xFF4C1D95};
 Views.CarPreview carPreviewDefault(int type,int designIdx,int stickerIdx){
  return new Views.CarPreview(this,
   VEHICLE_DEFAULT_COLOR[Math.max(0,Math.min(31,type))],type,designIdx,stickerIdx);}
 Views.CarPreview carPreview(int type,int colorIdx,int designIdx,int stickerIdx){
  return new Views.CarPreview(this,
   GARAGE_COLORS[Math.max(0,Math.min(GARAGE_COLORS.length-1,colorIdx))],
   type,designIdx,stickerIdx);}
 void showGarage(){showGarage(null);}
 void showGarageFor(String game){garageFocus=game;showGarage("setup_"+game);}
 void showGarage(String from){
  if(!"garage".equals(screen)&&(from==null||"coinshop".equals(from)))
   garageFocus="racing";
  if(from!=null)garageReturnScreen=from;
  else if(!"garage".equals(screen))garageReturnScreen=screen;
  stopTimers();screen="garage";backTo=()->returnToScreen(garageReturnScreen);palette();
  LinearLayout l=col();
  compactTitle(l,t("🛠️ Garage — Skin/Design কিনুন","🛠️ Garage — skins & designs"),
   ()->returnToScreen(garageReturnScreen));
  // v7.2: three separate game tabs at the top; each tab contains
  // only that game's items.
  LinearLayout tabs=row();tabs.setGravity(Gravity.CENTER_VERTICAL);
  String[][] tabDefs={{"racing","🏎️ Car"},{"snake","🐍 Snake"},
   {"tictactoe","❌⭕ Tic Tac Toe"},{"memory","🧠 Memory"}};
  for(int i=0;i<tabDefs.length;i++){final String tab=tabDefs[i][0];
   boolean selected=tab.equals(garageFocus);
   Button b=btn((selected?"✅ ":"")+tabDefs[i][1],selected);
   b.setLayoutParams(new LinearLayout.LayoutParams(0,dp(48),1f));
   b.setPadding(dp(4),dp(4),dp(4),dp(4));setTextDp(b,13f);
   b.setContentDescription(tabDefs[i][1]+" Garage");
   b.setOnClickListener(v->{if(!tab.equals(garageFocus)){
    garageFocus=tab;showGarage(garageReturnScreen);}});
   tabs.addView(b);if(i<tabDefs.length-1)addHGap(tabs,7);}
  LinearLayout.LayoutParams tabsLp=new LinearLayout.LayoutParams(-1,-2);
  tabsLp.setMargins(0,0,0,dp(10));tabs.setLayoutParams(tabsLp);l.addView(tabs);
  LinearLayout c=card();c.setPadding(dp(10),dp(8),dp(10),dp(8));
  LinearLayout head=row();
  View hero;
  if("snake".equals(garageFocus)){
   int[] cols=snakeSkinColorsFor(snakeSkinIdx());
   hero=new Views.SkinPreview(this,cols[0],cols[1],snakeSkinIdx());
   hero.setContentDescription(t("আপনার বর্তমান Snake Skin","Your current Snake skin"));
  }else if("memory".equals(garageFocus)){
   int[] cols=memoryThemeColorsFor(memoryThemeIdx());
   hero=new Views.MemoryPreview(this,cols[0],cols[1],memoryThemeIdx());
   hero.setContentDescription(t("আপনার বর্তমান Memory Card Theme","Your current Memory card theme"));
  }else if("tictactoe".equals(garageFocus)){
   hero=new TttThemePreview(tttThemeIdx());
   hero.setContentDescription(t("আপনার বর্তমান Tic Tac Toe Theme","Your current Tic Tac Toe theme"));
  }else{
   hero=carPreview(garageTypeIdx(),garageColorIdx(),
    garageDesignIdx(),garageStickerIdx());
   hero.setContentDescription(t("আপনার বর্তমান গাড়ি","Your current car"));
  }
  hero.setLayoutParams(new LinearLayout.LayoutParams(dp(168),dp(112))); // large showroom preview
  head.addView(hero);addHGap(head,9);
  LinearLayout ht=col();ht.setLayoutParams(weight());
  TextView coinTv=tv("🪙 "+t("Garage Coin: ","Garage coins: ")+num(garageCoins()),
   16,ACCENT,true);coinTv.setSingleLine(false);ht.addView(coinTv);
  String current="snake".equals(garageFocus)
   ?snakeSkinNames()[snakeSkinIdx()]
   :"memory".equals(garageFocus)?memoryThemeNames()[memoryThemeIdx()]
   :"tictactoe".equals(garageFocus)
   ?tttThemeNames()[tttThemeIdx()]
   :garageTypeNames()[garageTypeIdx()]+" • "
    +garageColorNames()[garageColorIdx()]+" • "
    +garageDesignNames()[garageDesignIdx()];
  TextView cur=tv(current,12.5f,TEXT,true);
  cur.setSingleLine(false);cur.setEllipsize(null);ht.addView(cur);
  TextView disc=tv(shopDiscountLine(),12,ACCENT,true);
  disc.setSingleLine(false);disc.setEllipsize(null);ht.addView(disc);
  head.addView(ht);c.addView(head);
  {int owned=0,total=GARAGE_TYPE_COST.length+GARAGE_COLOR_COST.length
    +SNAKE_SKIN_COST.length+TTT_THEME_COST.length+MEMORY_THEME_COST.length;
   for(int i=0;i<GARAGE_TYPE_COST.length;i++)if(shopOwned("garage_types_owned",i))owned++;
   for(int i=0;i<GARAGE_COLOR_COST.length;i++)if(shopOwned("garage_colors_owned",i))owned++;
   for(int i=0;i<SNAKE_SKIN_COST.length;i++)if(shopOwned("snake_skin_",i))owned++;
   for(int i=0;i<TTT_THEME_COST.length;i++)if(shopOwned("ttt_theme_",i))owned++;
   for(int i=0;i<MEMORY_THEME_COST.length;i++)if(shopOwned("memory_theme_",i))owned++;
   TextView coll=tv(t("🎨 Skin Collection: ","🎨 Skin collection: ")+num(owned)+"/"+num(total)
    +"  •  "+t("⭐ Favourite: ","⭐ Favourite: ")+favouriteVehicleName(),12,ACCENT,true);
   coll.setSingleLine(false);c.addView(coll);
   LinearLayout favRow=row();
   Button favSet=btn(t("⭐ Favourite করুন","⭐ Set favourite"),false);
   favSet.setLayoutParams(weight());compactBtn(favSet,42,12.5f);
   favSet.setOnClickListener(v->{sp().edit().putInt("favourite_vehicle",garageTypeIdx()).apply();
    toast(t("⭐ Favourite: ","⭐ Favourite: ")+favouriteVehicleName());
    showGarage(garageReturnScreen);});
   favRow.addView(favSet);addHGap(favRow,7);
   Button favGo=btn(t("⭐ Favourite চালান","⭐ Drive favourite"),true);
   favGo.setLayoutParams(weight());compactBtn(favGo,42,12.5f);
   favGo.setOnClickListener(v->{int fi=Math.max(0,Math.min(GARAGE_TYPE_COST.length-1,
     sp().getInt("favourite_vehicle",0)));
    if(vehiclePremiumOnly(fi)&&!isGold()){premiumLockGate(garageTypeNames()[fi]);return;}
    if(!shopOwned("garage_types_owned",fi)){toast(t("আগে Garage থেকে কিনুন 🪙","Buy it in the Garage first 🪙"));return;}
    sp().edit().putInt("garage_type",fi).apply();showGarage(garageReturnScreen);});
   favRow.addView(favGo);c.addView(favRow);}
  l.addView(c);
  Runnable refresh=()->showGarage(garageReturnScreen);
  Runnable carSections=()->{
  setupLabel(l,t("🚗 Vehicle Category — যেটা চাপবেন শুধু সেটাই আসবে",
   "🚗 Vehicle category — tap to see only that kind"));
  {LinearLayout catRow=row();
   String[][] cats={{"car","🚗 Car"},{"bike","🏍️ Bike"},{"truck","🚚 Truck"},{"special","Special"}};
   for(int i=0;i<cats.length;i++){final String cat=cats[i][0];
    boolean sel=cat.equals(garageVehicleCat);
    Button b=btn((sel?"✅ ":"")+cats[i][1],sel);
    b.setLayoutParams(new LinearLayout.LayoutParams(0,dp(46),1f));
    b.setPadding(dp(2),dp(2),dp(2),dp(2));setTextDp(b,12.5f);
    b.setOnClickListener(v->{garageVehicleCat=cat;showGarage(garageReturnScreen);});
    catRow.addView(b);if(i<cats.length-1)addHGap(catRow,6);}
   l.addView(catRow);addGap(l,6);}
  {java.util.List<ShopItem> items=new ArrayList<>();
   String[] names=garageTypeNames(),descs=garageTypeDescs();
   int want="bike".equals(garageVehicleCat)?1:"truck".equals(garageVehicleCat)?2:
    "special".equals(garageVehicleCat)?3:0;
   for(int i=0;i<names.length;i++){if(GARAGE_TYPE_CAT[i]!=want)continue;
    final int idx=i;boolean locked=vehiclePremiumOnly(i)&&!isGold();
    items.add(new ShopItem(names[i],descs[i]
     +(locked?t(" • 🔒👑 Premium"," • 🔒👑 Premium"):""),
     carPreviewDefault(idx,garageDesignIdx(),garageStickerIdx()),
     GARAGE_TYPE_COST[i],shopOwned("garage_types_owned",i),garageTypeIdx()==i,
     ()->shopBuyOrSelect(names[idx],"garage_types_owned",idx,GARAGE_TYPE_COST[idx],
      "garage_type",refresh,vehiclePremiumOnly(idx))).locked(locked));}
   addShopGrid(l,items);}
  setupLabel(l,t("🔧 Upgrade — Engine / Brake / Grip (দাম কম, Premium-এ ৫০% ছাড়)",
   "🔧 Upgrades — Engine / Brake / Grip (low price, Premium 50% off)"));
  {String[][] ups={{"engine",t("🚀 Engine","🚀 Engine"),""},
    {"brake",t("🛑 Brake","🛑 Brake"),""},
    {"grip",t("🧲 Grip","🧲 Grip"),""}};
   java.util.List<ShopItem> items=new ArrayList<>();
   for(String[] u:ups){final String key=u[0];int lv=upgradeLevel(key);
    TextView pv=tv("Lv "+num(lv)+"/"+num(5)+"\n"+"●".repeat(lv)+"○".repeat(5-lv),20,ACCENT,true);
    pv.setGravity(Gravity.CENTER);pv.setBackground(bg(CARD2,16,1,LINE));
    int cost=lv>=5?0:UPGRADE_COST[lv];
    String benefit=key.equals("engine")
     ?t("ত্বরণ +","Acceleration +")+num(lv*10)+"%"
      +(lv<5?" → +"+num((lv+1)*10)+"%":"")
      +t(" • সর্বোচ্চ গতি +"," • Top speed +")+num(lv*4)+" km/h"
      +(lv<5?" → +"+num((lv+1)*4)+" km/h":"")
      +t(" (প্রতি Level-এ ত্বরণ +১০%, গতি +৪ km/h)",
        " (+10% acceleration, +4 km/h per level)")
     :key.equals("brake")
     ?t("Brake শক্তি +","Braking strength +")+num(lv*12)+"%"
      +(lv<5?" → +"+num((lv+1)*12)+"%":"")
      +t(" (প্রতি Level-এ +১২%, দ্রুত থামবে)",
        " (+12% per level, stops faster)")
     :t("Lane বদলের স্থিরতা +","Lane-change stability +")+num(lv*6)+"%"
      +(lv<5?" → +"+num((lv+1)*6)+"%":"")
      +t(" (প্রতি Level-এ +৬%, কম পিছলাবে)",
        " (+6% per level, less sliding)");
    items.add(new ShopItem(u[1]+" Lv "+num(lv),benefit,pv,cost,lv>=5,false,()->{
     int curLv=upgradeLevel(key);
     if(curLv>=5){toast(t("সর্বোচ্চ Level হয়ে গেছে ✅","Already max level ✅"));return;}
     int c2=UPGRADE_COST[curLv];
     if(garageCoins()<shopPrice(c2)){toast(t("Coin কম আছে 🪙","Not enough coins 🪙"));return;}
     confirm(t("🔧 Upgrade করবেন?","🔧 Upgrade?"),
      u[1]+" Lv "+num(curLv)+" → Lv "+num(curLv+1)+"\n"+benefit
       +"\n"+t("দাম: 🪙 ","Price: 🪙 ")
       +num(shopPrice(c2))+(isGold()?t(" (Premium ৫০% ছাড়)"," (Premium 50% off)"):"")
       +"\n"+t("আপনার Coin: 🪙 ","Your coins: 🪙 ")+num(garageCoins()),
      ()->{if(!spendGarageCoins(c2))return;
       sp().edit().putInt("upgrade_"+key,curLv+1).apply();
       playGameSound("star");refresh.run();});}));}
   addShopGrid(l,items);}
  setupLabel(l,t("🎨 Vehicle-এর রং — চাপলেই উপরে Showroom-এ Preview",
   "🎨 Vehicle colour — tap for instant showroom preview"));
  {java.util.List<ShopItem> items=new ArrayList<>();
   String[] names=garageColorNames();
   for(int i=0;i<names.length;i++){final int idx=i;boolean locked=i>=4&&!isGold();
    items.add(new ShopItem(names[i],locked?t("🔒👑 Premium রং","🔒👑 Premium colour"):"",
     carPreview(garageTypeIdx(),idx,garageDesignIdx(),garageStickerIdx()),
     GARAGE_COLOR_COST[i],shopOwned("garage_colors_owned",i),garageColorIdx()==i,
     ()->shopBuyOrSelect(names[idx],"garage_colors_owned",idx,GARAGE_COLOR_COST[idx],
      "garage_color",refresh,idx>=4)).locked(locked));}
   addShopGrid(l,items);}
  setupLabel(l,t("✨ Design — Preview + দাম","✨ Designs — preview + price"));
  {java.util.List<ShopItem> items=new ArrayList<>();
   String[] names=garageDesignNames();
   for(int i=0;i<names.length;i++){final int idx=i;boolean locked=i>=2&&!isGold();
    items.add(new ShopItem(names[i],"",
     carPreview(garageTypeIdx(),garageColorIdx(),idx,garageStickerIdx()),
     GARAGE_DESIGN_COST[i],shopOwned("garage_designs_owned",i),garageDesignIdx()==i,
     ()->shopBuyOrSelect(names[idx],"garage_designs_owned",idx,GARAGE_DESIGN_COST[idx],
      "garage_design",refresh,idx>=2)).locked(locked));}
   addShopGrid(l,items);}
  setupLabel(l,t("✨ Sticker — Preview + দাম","✨ Stickers — preview + price"));
  {java.util.List<ShopItem> items=new ArrayList<>();
   String[] names=stickerNames();
   for(int i=0;i<names.length;i++){final int idx=i;boolean locked=i>=2&&!isGold();
    items.add(new ShopItem(names[i],"",
     carPreview(garageTypeIdx(),garageColorIdx(),garageDesignIdx(),idx),
     STICKER_COST[i],shopOwned("garage_sticker_",i),garageStickerIdx()==i,
     ()->shopBuyOrSelect(names[idx],"garage_sticker_",idx,STICKER_COST[idx],
      "garage_sticker",refresh,idx>=2)).locked(locked));}
   addShopGrid(l,items);}
  setupLabel(l,t("📯 Horn-এর ধরন — Coin দিয়ে কিনুন, চাপলেই শুনতে পাবেন",
   "📯 Horn types — buy with coins, tap to hear"));
  {java.util.List<ShopItem> items=new ArrayList<>();
   String[] names=hornNames();
   String[] icons={"📯","🚛","🏎️","🎵","🚂","👑"};
   for(int i=0;i<names.length;i++){final int idx=i;boolean locked=i>=2&&!isGold();
    TextView pv=tv(icons[i],40,TEXT,true);pv.setGravity(Gravity.CENTER);
    pv.setBackground(bg(CARD2,16,1,LINE));
    items.add(new ShopItem(names[i],
     t("▶ চাপলে Preview শোনা যাবে","▶ Tap to preview the sound"),pv,
     HORN_COST[i],shopOwned("garage_horns_owned",i),garageHornIdx()==i,
     ()->{previewHorn(idx);
      if(locked){premiumLockGate(names[idx]);return;}
      if(shopOwned("garage_horns_owned",idx)){
       sp().edit().putInt("garage_horn",idx).apply();refresh.run();return;}
      premiumDialog(names[idx],
       t("দাম: 🪙 ","Price: 🪙 ")+num(shopPrice(HORN_COST[idx]))
        +(isGold()?t(" (Premium/Gold ৫০% ছাড়, আসল 🪙 ",
           " (Premium/Gold 50% off, was 🪙 ")+num(HORN_COST[idx])+")":"")
        +"\n"+t("আপনার Coin: 🪙 ","Your coins: 🪙 ")+num(garageCoins()),
       new String[]{t("▶ আবার শুনুন","▶ Hear again"),
        t("🛒 কিনুন","🛒 Buy"),t("না","No")},
       new int[]{1,0,1},
       new Runnable[]{()->previewHorn(idx),
        ()->{shopBuyOrSelect(names[idx],"garage_horns_owned",idx,
          HORN_COST[idx],"garage_horn",refresh,idx>=2);
         handler.postDelayed(()->previewHorn(idx),350);},
        null},true);}).locked(locked));}
   addShopGrid(l,items);}
  switchRow(l,t("🌙 Seasonal Skin Auto","🌙 Seasonal skin auto"),
   t("ঈদ/রমজানে Premium Special Skin নিজে থেকে আসবে","Eid/Ramadan Premium special skin appears automatically"),
   sp().getBoolean("seasonal_skin_auto",true),
   v->{sp().edit().putBoolean("seasonal_skin_auto",v).apply();refresh.run();});
  };
  Runnable snakeSection=()->{
  setupLabel(l,t("🐍 Snake Skin — Preview + দাম","🐍 Snake skins — preview + price"));
  {java.util.List<ShopItem> items=new ArrayList<>();
   String[] names=snakeSkinNames();
   for(int i=0;i<names.length;i++){final int idx=i;int[] cols=snakeSkinColorsFor(i);
    items.add(new ShopItem(names[i],"",new Views.SkinPreview(this,cols[0],cols[1],i),
     SNAKE_SKIN_COST[i],shopOwned("snake_skin_",i),snakeSkinIdx()==i,
     ()->shopBuyOrSelect(names[idx],"snake_skin_",idx,SNAKE_SKIN_COST[idx],
      "snake_skin",refresh,idx>=2)).locked(idx>=2&&!isGold()));}
   addShopGrid(l,items);}
  };
  Runnable tttSection=()->{
  setupLabel(l,t("❌⭕ Tic Tac Toe Theme — Preview + দাম","❌⭕ Tic Tac Toe themes — preview + price"));
  {java.util.List<ShopItem> items=new ArrayList<>();
   String[] names=tttThemeNames();
   for(int i=0;i<names.length;i++){final int idx=i;
    items.add(new ShopItem(names[i],"",new TttThemePreview(i),
     TTT_THEME_COST[i],shopOwned("ttt_theme_",i),tttThemeIdx()==i,
     ()->shopBuyOrSelect(names[idx],"ttt_theme_",idx,TTT_THEME_COST[idx],
      "ttt_theme",refresh,idx>=1)).locked(idx>=1&&!isGold()));}
   addShopGrid(l,items);}
  };
  Runnable memorySection=()->{
  setupLabel(l,t("🧠 Memory Card Theme — Preview + দাম","🧠 Memory card themes — preview + price"));
  {java.util.List<ShopItem> items=new ArrayList<>();
   String[] names=memoryThemeNames();
   for(int i=0;i<names.length;i++){final int idx=i;int[] cols=memoryThemeColorsFor(i);
    items.add(new ShopItem(names[i],"",new Views.MemoryPreview(this,cols[0],cols[1],i),
     MEMORY_THEME_COST[i],shopOwned("memory_theme_",i),memoryThemeIdx()==i,
     ()->shopBuyOrSelect(names[idx],"memory_theme_",idx,MEMORY_THEME_COST[idx],
      "memory_theme",refresh,idx>=2)).locked(idx>=2&&!isGold()));}
   addShopGrid(l,items);}
  };
  // Only the selected tab's items are shown.
  if("memory".equals(garageFocus)){memorySection.run();scaffold(l,"games");return;}
  if("snake".equals(garageFocus)){snakeSection.run();scaffold(l,"games");return;}
  if("tictactoe".equals(garageFocus)){tttSection.run();scaffold(l,"games");return;}
  carSections.run();
  setupLabel(l,t("🔤 গাড়িতে আপনার নাম (Number Plate)","🔤 Your name on the car (plate)"));
  EditText nameIn=input(t("নাম লিখুন (সর্বোচ্চ ৮ অক্ষর)","Your name (max 8 letters)"),false,false);
  nameIn.setText(carPlateName());nameIn.setFilters(new InputFilter[]{
   new InputFilter.LengthFilter(8)});l.addView(nameIn);addGap(l,7);
  Button save=btn(t("✅ নাম বসান","✅ Put name on car"),true);
  save.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));compactBtn(save,46,14.5f);
  save.setOnClickListener(v->{if(!isGold()){
    premiumLockGate(t("🔤 Number Plate-এ নিজের নাম","🔤 Your name on the plate"));return;}
   String n=nameIn.getText().toString().trim();
   sp().edit().putString("car_plate_name",n.isEmpty()?"MASH":n).apply();
   toast(t("🔤 গাড়িতে নাম বসেছে: ","🔤 Name on car: ")+carPlateName());refresh.run();});
  l.addView(save);scaffold(l,"games");}
 // Share score as an image (drawn bitmap -> share sheet)
 void shareScoreImage(String game,String headline,String detail){
  try{int W=1080,H=1080;Bitmap bm=Bitmap.createBitmap(W,H,Bitmap.Config.ARGB_8888);
   Canvas cv=new Canvas(bm);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   p.setShader(new LinearGradient(0,0,W,H,new int[]{0xFF064E3B,0xFF02140C,0xFF3B2F05},
    null,Shader.TileMode.CLAMP));cv.drawRect(0,0,W,H,p);p.setShader(null);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(10);p.setColor(0xFFFFD700);
   cv.drawRoundRect(36,36,W-36,H-36,48,48,p);p.setStyle(Paint.Style.FILL);
   p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
   p.setColor(0xFFFFD700);p.setTextSize(54);
   cv.drawText("🏎️ My Gaming App",W/2f,150,p);
   p.setColor(0xFFFFFFFF);p.setTextSize(76);
   cv.drawText(headline,W/2f,330,p);
   p.setTextSize(48);p.setColor(0xFFFDE68A);
   String[] lines=detail.split("\n");float y=470;
   for(String ln:lines){cv.drawText(ln,W/2f,y,p);y+=78;}
   p.setTextSize(42);p.setColor(0xFFD1FAE5);
   cv.drawText(t("আপনি পারবেন তো? 😎","Can you beat it? 😎"),W/2f,H-150,p);
   File f=new File(getCacheDir(),"score_share.png");
   try(OutputStream out=new FileOutputStream(f)){bm.compress(Bitmap.CompressFormat.PNG,100,out);}
   Uri uri=ShareProvider.uriFor(this,f);
   Intent send=new Intent(Intent.ACTION_SEND);send.setType("image/png");
   send.putExtra(Intent.EXTRA_STREAM,uri);
   send.putExtra(Intent.EXTRA_TEXT,headline+" — My Gaming App");
   send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
   startActivity(Intent.createChooser(send,t("Score Share করুন","Share score")));
  }catch(Exception e){toast(t("Share করা যায়নি","Could not share"));}}
 // ---------- v6.2 seasonal / events / leaderboard / story ----------
 /** 0 normal,1 winter,2 summer,3 monsoon,4 Ramadan,5 Eid,6 Friday */
 int seasonalKind(){
  long nowMs=System.currentTimeMillis();
  if(seasonalCache>=0&&nowMs-seasonalCacheAtMs<60000)return seasonalCache;
  int result=computeSeasonalKind();seasonalCache=result;seasonalCacheAtMs=nowMs;return result;}
 int computeSeasonalKind(){
  try{android.icu.util.IslamicCalendar ic=new android.icu.util.IslamicCalendar();
   int hm=ic.get(android.icu.util.Calendar.MONTH); //0-based: Ramadan=8, Shawwal=9, Dhu al-Hijjah=11
   int hd=ic.get(android.icu.util.Calendar.DAY_OF_MONTH);
   if(hm==8)return 4;
   if(hm==9&&hd<=3)return 5;
   if(hm==11&&hd>=10&&hd<=13)return 5;
  }catch(Exception ignored){}
  java.util.Calendar c=java.util.Calendar.getInstance();
  if(c.get(java.util.Calendar.DAY_OF_WEEK)==java.util.Calendar.FRIDAY)return 6;
  int m=c.get(java.util.Calendar.MONTH);
  if(m==11||m<=1)return 1;
  if(m>=2&&m<=5)return 2;
  if(m>=6&&m<=8)return 3;
  return 0;}
 String seasonalLine(){
  switch(seasonalKind()){
   case 1:return t("❄️ শীতের Season — রাস্তায় তুষার আর কুয়াশা!","❄️ Winter season — snow and fog on the road!");
   case 2:return t("☀️ গ্রীষ্মের Season — ঝলমলে রোদ!","☀️ Summer season — bright sunshine!");
   case 3:return t("🌧️ বর্ষার Season — মেঘলা আকাশ!","🌧️ Monsoon season — cloudy skies!");
   case 4:return t("🌙 রমজান মুবারক — চাঁদ, তারা আর ফানুসের সাজ!","🌙 Ramadan Mubarak — crescent, stars and lanterns!");
   case 5:return t("🌙 ঈদ মুবারক! 🎉 রাস্তায় ঈদের সাজ!","🌙 Eid Mubarak! 🎉 Festive road decorations!");
   case 6:return t("🕌 জুমা মুবারক — শুক্রবারের বিশেষ সাজ!","🕌 Jumu'ah Mubarak — Friday special decorations!");
   default:return t("🍂 শরতের Season — পরিষ্কার আকাশ!","🍂 Autumn season — clear skies!");}}
 String birthdayLine(){
  String dob=sp().getString("profile_dob","");
  if(dob.length()<5)return "";
  String md=new SimpleDateFormat("MM-dd",Locale.US).format(new Date());
  return dob.endsWith(md)?t("🎂 শুভ জন্মদিন! আজ আপনার বিশেষ দিন! 🎉",
   "🎂 Happy Birthday! Today is your special day! 🎉"):"";}
 void checkLevelUp(){
  int lv=level(),last=sp().getInt("last_level_seen",0);
  if(last==0){sp().edit().putInt("last_level_seen",lv).apply();return;}
  if(lv>last){sp().edit().putInt("last_level_seen",lv).apply();
   vibrate(120);playGameSound("win");
   alert(t("🎉 Level Up!","🎉 Level Up!"),
    t("অভিনন্দন! আপনি এখন Level ","Congratulations! You are now Level ")
    +num(lv)+" ("+levelTitle()+") 🎊");}
  else if(lv<last)sp().edit().putInt("last_level_seen",lv).apply();}
 int storyChapter(){return 1+sp().getInt("stat_racing_distance",0)/10000;}
 String storyLine(){
  int ch=storyChapter(),prog=sp().getInt("stat_racing_distance",0)%10000;
  String[] names={t("গ্রামের রাস্তা","Village roads"),t("শহরের ভিড়","City rush"),
   t("সেতু পেরিয়ে","Across the bridge"),t("পাহাড়ি পথ","Mountain pass"),
   t("সমুদ্রের ধার","By the sea"),t("চ্যাম্পিয়নের দৌড়","Champion's run")};
  return t("📖 Story Mode — Chapter ","📖 Story Mode — Chapter ")+num(ch)
   +": "+names[Math.min(names.length-1,ch-1)]
   +"  •  "+num(prog)+"/"+num(10000)+t(" মিটার"," m");}
 String vipMedalLine(){
  if(isGold())return t("🎖️ VIP Medal — Gold Member","🎖️ VIP Medal — Gold Member");
  if(sp().getInt("ttt_champion_badges",0)>0)
   return t("🎖️ VIP Medal — Tournament Champion","🎖️ VIP Medal — Tournament Champion");
  return "";}
 void showLeaderboard(){
  stopTimers();screen="leaderboard";backTo=()->showHome();palette();
  LinearLayout l=col();
  pageTitle(l,t("🏆 Leaderboard","🏆 Leaderboard"),()->showHome());
  LinearLayout c=card();
  c.addView(tv(t("⭐ মোট Points: ","⭐ Total points: ")+num(profilePoints())
   +"  •  Level "+num(level())+" ("+levelTitle()+")",16,TEXT,true));
  String vip=vipMedalLine();
  if(!vip.isEmpty()){addGap(c,4);c.addView(tv(vip,14,ACCENT,true));}
  addGap(c,8);
  String[][] rows={
   {"🏎️ Car Racing",num(sp().getInt("best_racing",0)),
    num(sp().getInt("best_racing_distance",0))+t(" মিটার"," m")},
   {"🐍 Snake",num(sp().getInt("best_snake",0)),
    t("সেরা লম্বা ","best length ")+num(sp().getInt("best_snake_length",0))},
   {"❌⭕ Tic Tac Toe",num(sp().getInt("ttt_wins",0))+t(" জয়"," wins"),
    "🔥 "+num(sp().getInt("ttt_best_streak",0))+t(" সেরা Streak"," best streak")},
   {"🧠 Memory Match",num(sp().getInt("memory_wins",0))+t(" জয়"," wins"),
    t("সেরা Moves ","best moves ")+num(sp().getInt("memory_best_moves",0))}};
  for(String[] r:rows){LinearLayout rr=row();
   TextView a=tv(r[0],14.5f,TEXT,true);a.setLayoutParams(weight());rr.addView(a);
   rr.addView(tv(r[1]+"  •  "+r[2],13.5f,ACCENT,true));c.addView(rr);addGap(c,7);}
  c.addView(tv(weeklyLine(),13.5f,MUTED,true));
  addGap(c,4);c.addView(tv(storyLine(),13.5f,MUTED,true));
  l.addView(c);scaffold(l,"home");}

 // ---------- v6.2 car pickups / police / race ----------
 boolean isPickup(TrafficCar c){return c.lucky||c.turbo||c.magnet||c.shield
  ||c.freeze||c.diamond||c.doublePts||c.slow||c.mystery||c.target||c.ramp;}
 String pickupIcon(TrafficCar c){
  if(c.lucky)return "🍀";if(c.turbo)return "🚀";if(c.magnet)return "🧲";
  if(c.shield)return "🛡️";if(c.freeze)return "❄️";if(c.diamond)return "💎";
  if(c.doublePts)return "✖️2";if(c.slow)return "🐌";if(c.mystery)return "❓";
  if(c.target)return "🎯";if(c.ramp)return "⤴️";return "⭐";}
 boolean spawnPickup(){
  for(TrafficCar it:traffic)if(isPickup(it))return false;
  TrafficCar bank=currentBankTruck();
  java.util.List<Integer> clear=new ArrayList<>();
  for(int ln=0;ln<5;ln++){boolean ok=true;
   if(bank!=null&&!bank.droppedBag&&raceLaneOf(bank.x)==ln)ok=false;
   if(ok)for(TrafficCar it:traffic)
    if(!it.coin&&Math.abs(it.x-RACE_LANES[ln])<0.10f&&it.y>-0.55f&&it.y<0.78f){ok=false;break;}
   if(ok)clear.add(ln);}
  if(clear.isEmpty())return false;
  int lane=clear.get(racingRandom.nextInt(clear.size()));
  TrafficCar pk=new TrafficCar(RACE_LANES[lane],-0.36f,1f,0xFFFFD700,true);
  int kind=rPickupCycle++%11;
  switch(kind){case 0:pk.lucky=true;break;case 1:pk.turbo=true;break;
   case 2:pk.magnet=true;break;case 3:pk.shield=true;break;
   case 4:pk.freeze=true;break;case 5:pk.diamond=true;break;
   case 6:pk.doublePts=true;break;case 7:pk.slow=true;break;
   case 8:pk.mystery=true;break;case 9:pk.target=true;break;
   default:pk.ramp=true;break;}
  traffic.add(pk);return true;}
 void collectPickup(TrafficCar pk){
  long now=rElapsedMs;String fx;int col=0xFFFFD700;
  if(pk.lucky){int roll=racingRandom.nextInt(3);
   if(roll==0){rCoins+=50;fx="🍀 +"+num(50)+" 🪙";}
   else if(roll==1){rFuel=Math.min(FUEL_MAX,rFuel+40);fx="🍀 "+fuelIcon()+" +"+num(40)+"% "+fuelName();}
   else{rBonusScore+=50;fx="🍀 +"+num(50)+" Score";}}
  else if(pk.turbo){rTurboUntilMs=now+6000;fx="🚀 TURBO!";col=0xFF38BDF8;}
  else if(pk.magnet){rMagnetUntilMs=now+10000;fx="🧲 COIN MAGNET!";col=0xFFF472B6;}
  else if(pk.shield){rShieldUntilMs=now+20000;fx="🛡️ SHIELD!";col=0xFF60A5FA;}
  else if(pk.freeze){rFreezeUntilMs=now+6000;fx="❄️ FREEZE!";col=0xFFBAE6FD;}
  else if(pk.diamond){rCoins+=100;rBonusScore+=30;fx="💎 +"+num(100)+" 🪙";}
  else if(pk.doublePts){rDoubleUntilMs=now+15000;fx="✖️2 DOUBLE!";}
  else if(pk.slow){rSlowUntilMs=now+8000;fx="🐌 SLOW-MO!";col=0xFFA7F3D0;}
  else if(pk.target){rBonusScore+=40;fx="🎯 +"+num(40)+" Score";}
  else if(pk.ramp){rJumpUntilMs=now+1500;rAirborne=true;rWasAirborne=true;
   fx="⤴️ JUMP!";col=0xFF38BDF8;vibrate(60);playGameSound("sparkle");
   toast(t("⤴️ Jump Ramp! গাড়ি আকাশে উঠেছে — Landing পর্যন্ত Crash হবে না",
    "⤴️ Jump Ramp! You're airborne — no crash until landing"));}
  else{int roll=racingRandom.nextInt(4); // mystery
   if(roll==0){rCoins+=75;fx="❓ +"+num(75)+" 🪙";}
   else if(roll==1){rShieldUntilMs=now+15000;fx="❓ 🛡️ SHIELD!";}
   else if(roll==2){rTurboUntilMs=now+5000;fx="❓ 🚀 TURBO!";}
   else{rBonusScore+=60;fx="❓ +"+num(60)+" Score";}}
  feedbackEvent("star",true);
  if(animOn())racingFx.add(new Fx(pk.x,0.76f,fx,col,0));
  toast(fx);}
 TrafficCar currentPolice(){
  for(TrafficCar c:traffic)if(c.police)return c;return null;}
 // v6.6 named rivals: each competitor has his own name, shown on
 // his car, on the minimap and in the standings panel, with how
 // many metres he is ahead of / behind the player. Exact metres
 // are shown up to RIVAL_GAP_SHOW_M; farther than that the panel
 // shows "100+ m" with the direction, so the name never vanishes.
 static final int RIVAL_GAP_SHOW_M=100;
 static final String[] RIVAL_NAMES_BN={"আরিফ","রাফি","তানভীর","নাবিল"};
 static final String[] RIVAL_NAMES_EN={"Arif","Rafi","Tanvir","Nabil"};
 static final float[] RIVAL_SPEED_FACTOR={0.92f,0.98f,1.04f,1.10f};
 final List<TrafficCar> rivalSorted=new ArrayList<>();
 final List<RectF> rivalLabelRects=new ArrayList<>();
 String rivalName(TrafficCar c){
  int i=Math.max(0,Math.min(3,c.rivalIdx));
  return t(RIVAL_NAMES_BN[i],RIVAL_NAMES_EN[i]);}
 // Signed gap in metres: positive = rival ahead of the player,
 // negative = behind. Centre-to-centre along the road, using the
 // same metres-per-board-unit scale as the bank/fuel distance HUD.
 float rivalGapM(TrafficCar c){
  return (0.84f-c.y)*RACE_METRES_PER_BOARD_UNIT;}
 String rivalGapShort(TrafficCar c){float gap=rivalGapM(c);float abs=Math.abs(gap);
  if(abs<1f)return "↔0m";
  return (gap>0?"↑":"↓")+(abs>RIVAL_GAP_SHOW_M?num(RIVAL_GAP_SHOW_M)+"+":num(Math.round(abs)))+"m";}
 String rivalGapText(TrafficCar c){
  float gap=rivalGapM(c);float abs=Math.abs(gap);
  if(abs<1f)return t("পাশে","alongside");
  String dist=abs>RIVAL_GAP_SHOW_M
   ?num(RIVAL_GAP_SHOW_M)+"+ m":num(Math.round(abs))+" m";
  return gap>0?"↑ "+dist+" "+t("সামনে","ahead")
   :"↓ "+dist+" "+t("পেছনে","behind");}
 // Each rival drives at his own speed (a factor of the mode's
 // cruising speed), independent of the player's speed, so he can
 // pull ahead when the player brakes and fall behind under GAS.
 float rivalSpeedKmh(TrafficCar c){
  int i=Math.max(0,Math.min(3,c.rivalIdx));
  return RACE_KMH[raceMode()]*RIVAL_SPEED_FACTOR[i];}
 float rivalWantRatio(TrafficCar c){
  return Math.max(0.25f,Math.min(8f,
   rivalSpeedKmh(c)/Math.max(25f,(float)raceKmh())));}
 boolean rivalOffscreen(TrafficCar c){
  return c.rival&&(c.y<-0.45f||c.y>1.30f);}
 void assignMissingRivalIdx(){
  boolean[] used=new boolean[4];
  for(TrafficCar c:traffic)
   if(c.rival&&c.rivalIdx>=0&&c.rivalIdx<4)used[c.rivalIdx]=true;
  for(TrafficCar c:traffic)if(c.rival&&(c.rivalIdx<0||c.rivalIdx>3)){
   int i=0;while(i<4&&used[i])i++;
   c.rivalIdx=Math.min(3,i);if(i<4)used[i]=true;}}
 int racePosition(){int pos=1;
  for(TrafficCar c:traffic)if(c.rival&&rivalGapM(c)>0)pos++;return pos;}
 // Race prize by finishing position (v7.0): every place pays a
 // different coin prize + bonus score, 1st the most.
 int racePrizeCoins(int pos){
  return pos==1?500:pos==2?350:pos==3?250:pos==4?150:80;}
 int racePrizeBonus(int pos){return Math.max(0,(6-pos)*40);}
 String positionMedal(int pos){
  return pos==1?"🥇":pos==2?"🥈":pos==3?"🥉":pos==4?"🎖️":"🏅";}
 String positionName(int pos){
  return t(pos==1?"১ম":pos==2?"২য়":pos==3?"৩য়":pos==4?"৪র্থ":"৫ম",
   pos==1?"1st":pos==2?"2nd":pos==3?"3rd":pos==4?"4th":"5th");}
 // Normal Drive prize by performance (v7.0): distance plus
 // overtakes make the performance score; grade pays the prize.
 int drivePerfScore(){return (int)rDistance+rOvertaken*25;}
 int drivePrizeCoins(int perf){
  return perf>=3500?400:perf>=2500?300:perf>=1800?220
   :perf>=1200?150:perf>=700?90:perf>=350?50:0;}
 String driveGrade(int perf){
  return perf>=3500?"👑 S":perf>=2500?"🥇 A":perf>=1800?"🥈 B"
   :perf>=1200?"🥉 C":perf>=700?"🎖️ D":perf>=350?"🏅 E":"🌱";}
 String normalPrizeSummary(){
  int perf=drivePerfScore();
  StringBuilder b=new StringBuilder();
  b.append(t("🏎️ Normal Drive Summary\n","🏎️ Normal drive summary\n"));
  b.append(t("⭐ Performance: ","⭐ Performance: ")).append(num(perf))
   .append(" (").append(t("দূরত্ব ","distance ")).append(num((int)rDistance))
   .append("m + ").append(t("Overtake ","overtakes "))
   .append(num(rOvertaken)).append("×25)\n");
  b.append(t("🎓 Grade: ","🎓 Grade: ")).append(driveGrade(perf)).append("\n");
  if(rPrizeCoins>0)b.append(t("🎁 আপনার Prize: +","🎁 Your prize: +"))
   .append(num(rPrizeCoins)).append(t(" Coin"," coins")).append("\n");
  else b.append(t("🎁 Prize পেতে আরো ","🎁 Drive "))
   .append(num(Math.max(0,350-perf)))
   .append(t(" Performance লাগবে\n"," more performance for a prize\n"));
  int[] th={3500,2500,1800,1200,700,350};
  String[] gr={"👑S","🥇A","🥈B","🥉C","🎖️D","🏅E"};
  b.append(t("💰 Prize তালিকা: ","💰 Prize list: "));
  for(int i=0;i<th.length;i++){
   if(i>0)b.append(" • ");
   if(perf>=th[i]&&(i==0||perf<th[i-1]))b.append("👉");
   b.append(gr[i]).append(" ").append(num(drivePrizeCoins(th[i])))
    .append("🪙");}
  b.append("\n");
  return b.toString();}
 String racePrizeSummary(){
  StringBuilder b=new StringBuilder();
  b.append(positionMedal(rFinishPos)).append(" ")
   .append(t("Race Finish! Position ","Race finished! Position "))
   .append(positionName(rFinishPos)).append(" (")
   .append(num(rFinishPos)).append("/").append(num(5)).append(")\n");
  b.append(t("🎁 আপনার Prize: +","🎁 Your prize: +"))
   .append(num(rPrizeCoins)).append(t(" Coin + "," coins + "))
   .append(num(rPrizeBonus)).append(t(" Bonus Score"," bonus score"))
   .append("\n");
  // final standings, rivals by gap, player slotted in
  List<TrafficCar> rivals=new ArrayList<>();
  for(TrafficCar c:traffic)if(c.rival)rivals.add(c);
  Collections.sort(rivals,(a,c)->Float.compare(rivalGapM(c),rivalGapM(a)));
  b.append(t("🏆 Final Standings:\n","🏆 Final standings:\n"));
  int rank=1;boolean youDone=false;
  for(TrafficCar rv:rivals){
   if(!youDone&&rivalGapM(rv)<=0){
    b.append(positionMedal(rank)).append(" ").append(num(rank))
     .append(". ").append(t("আপনি ⭐","You ⭐")).append(" — ")
     .append(t("Finish","finished")).append("\n");
    rank++;youDone=true;}
   b.append(positionMedal(rank)).append(" ").append(num(rank))
    .append(". ").append(rivalName(rv)).append(" — ")
    .append(rivalGapText(rv)).append("\n");rank++;}
  if(!youDone)b.append(positionMedal(rank)).append(" ").append(num(rank))
   .append(". ").append(t("আপনি ⭐","You ⭐")).append(" — ")
   .append(t("Finish","finished")).append("\n");
  b.append(t("💰 Prize তালিকা: ","💰 Prize list: "));
  for(int i=1;i<=5;i++){
   if(i>1)b.append(" • ");
   if(i==rFinishPos)b.append("👉");
   b.append(positionMedal(i)).append(positionName(i)).append(" ")
    .append(num(racePrizeCoins(i))).append("🪙");}
  b.append("\n");
  return b.toString();}
 String levelUpLine(){
  int lv=level(),last=sp().getInt("last_level_seen",0);
  if(last>0&&lv>last){sp().edit().putInt("last_level_seen",lv).apply();
   vibrate(140);
   return "\n"+t("🎉 Level Up! এখন Level ","🎉 Level Up! Now Level ")
    +num(lv)+" ("+levelTitle()+") 🎊";}
  if(last==0)sp().edit().putInt("last_level_seen",lv).apply();
  return "";}

 void garageBuyMark(String key,int idx){
  if(garageOwned(key,idx))return;
  String owned=sp().getString(key,"");
  sp().edit().putString(key,owned.isEmpty()?String.valueOf(idx)
   :owned+","+idx).apply();}
 // ===== v6.4 Coin Shop = Swap only (Points <-> Coins) =====
 // Buying moved entirely to Garage. Rates are lossy both ways so
 // swapping back and forth can never farm value. Premium/Gold gets
 // a better rate both ways (stated on the screen).
 int swapPointsPerCoin(){return isGold()?8:10;}
 int swapPointsPerCoinBack(){return isGold()?6:5;}
 /** Deduct only the separate spendable Swap balance. Per-game and
     Profile lifetime points are never touched by a swap. */
 void deductPoints(SharedPreferences.Editor e,int pts){
  e.putInt("total_points",Math.max(0,totalPoints()-pts));}
 void showCoinShop(){showCoinShop(null);}
 void showCoinShop(String from){showCoinShop(from,true);}
 void showCoinShop(String from,boolean pointsToCoins){
  if(from!=null)shopReturnScreen=from;
  else if(!"coinshop".equals(screen))shopReturnScreen=screen;
  stopTimers();screen="coinshop";backTo=()->returnToScreen(shopReturnScreen);palette();
  LinearLayout l=col();
  pageTitle(l,t("🔄 Coin Shop — Swap","🔄 Coin Shop — Swap"),
   ()->returnToScreen(shopReturnScreen));
  int pts=totalPoints(),coins=garageCoins();
  LinearLayout head=card();head.setPadding(dp(12),dp(10),dp(12),dp(10));
  LinearLayout hr=row();hr.setGravity(Gravity.CENTER_VERTICAL);
  LinearLayout pc=col();pc.setLayoutParams(weight());
  TextView pBig=tv("⭐ "+num(pts),20,TEXT,true);pBig.setGravity(Gravity.CENTER);
  pc.addView(pBig);
  TextView pLab=tv(t("Swap Points (আলাদা Balance)","Swap points (separate balance)")+"  •  "+t("Profile মোট: ⭐ ","Profile total: ⭐ ")+num(profilePoints()),
   12,MUTED,true);pLab.setGravity(Gravity.CENTER);pLab.setSingleLine(false);
  pc.addView(pLab);hr.addView(pc);
  TextView arrow=tv("⇄",26,ACCENT,true);arrow.setGravity(Gravity.CENTER);
  hr.addView(arrow);addHGap(hr,4);
  LinearLayout cc=col();cc.setLayoutParams(weight());
  TextView cBig=tv("🪙 "+num(coins),20,TEXT,true);cBig.setGravity(Gravity.CENTER);
  cc.addView(cBig);
  TextView cLab=tv(t("আপনার Coin","Your coins"),12,MUTED,true);
  cLab.setGravity(Gravity.CENTER);cLab.setSingleLine(false);
  cc.addView(cLab);hr.addView(cc);
  head.addView(hr);addGap(head,7);
  TextView rate=tv(t("💱 Rate: ","💱 Rate: ")+num(swapPointsPerCoin())
   +t(" Points = ১ Coin  •  ১ Coin = "," points = 1 coin  •  1 coin = ")
   +num(swapPointsPerCoinBack())+" Points"
   +(isGold()?t("\n👑 Premium/Gold Rate চালু — দুই দিকেই বেশি পাচ্ছেন!",
      "\n👑 Premium/Gold rate active — you get more both ways!")
     :t("\n👑 Premium/Gold Member-রা দুই দিকেই ভালো Rate পান (৮ Points = ১ Coin, ১ Coin = ৬ Points)।",
      "\n👑 Premium/Gold members get a better rate both ways (8 points = 1 coin, 1 coin = 6 points)."))
   +t("\n🛠️ Skin/Design/Theme কেনা এখন Garage থেকে — এখানে শুধু Swap।",
    "\n🛠️ Buy skins/designs/themes in the Garage — this page is swap only."),
   12.5f,ACCENT,true);
  rate.setSingleLine(false);rate.setEllipsize(null);rate.setGravity(Gravity.CENTER);
  head.addView(rate);l.addView(head);addGap(l,9);
  LinearLayout dirRow=row();
  Button d1=btn((pointsToCoins?"✅ ":"")+t("⭐ Points → 🪙 Coin","⭐ Points → 🪙 Coins"),
   pointsToCoins);
  d1.setLayoutParams(weight());compactBtn(d1,48,13.5f);
  d1.setOnClickListener(v->{if(!pointsToCoins)showCoinShop(shopReturnScreen,true);});
  dirRow.addView(d1);addHGap(dirRow,7);
  Button d2=btn((!pointsToCoins?"✅ ":"")+t("🪙 Coin → ⭐ Points","🪙 Coins → ⭐ Points"),
   !pointsToCoins);
  d2.setLayoutParams(weight());compactBtn(d2,48,13.5f);
  d2.setOnClickListener(v->{if(pointsToCoins)showCoinShop(shopReturnScreen,false);});
  dirRow.addView(d2);l.addView(dirRow);addGap(l,9);
  LinearLayout c=card();c.setPadding(dp(12),dp(10),dp(12),dp(10));
  setupLabel(c,pointsToCoins
   ?t("কত Points Swap করবেন?","How many points to swap?")
   :t("কত Coin Swap করবেন?","How many coins to swap?"));
  EditText amt=input(pointsToCoins?t("Points-এর পরিমাণ লিখুন","Enter points amount")
   :t("Coin-এর পরিমাণ লিখুন","Enter coins amount"),false,true);
  amt.setFilters(new InputFilter[]{new InputFilter.LengthFilter(9)});
  c.addView(amt);
  LinearLayout quick=row();
  int[] quickVals=pointsToCoins?new int[]{100,500,1000,-1}:new int[]{10,50,100,-1};
  for(int qv:quickVals){
   Button q=btn(qv<0?t("সব","All"):num(qv),false);
   q.setLayoutParams(weight());compactBtn(q,42,13);
   q.setOnClickListener(v->amt.setText(String.valueOf(
    qv<0?(pointsToCoins?pts:coins):qv)));
   quick.addView(q);addHGap(quick,6);}
  c.addView(quick);addGap(c,8);
  TextView preview=tv("",14,TEXT,true);
  preview.setSingleLine(false);preview.setEllipsize(null);
  preview.setGravity(Gravity.CENTER);c.addView(preview);
  Runnable updPreview=()->{
   long a=0;try{a=Long.parseLong(amt.getText().toString().trim());}
   catch(Exception ignored){}
   if(a<=0){preview.setText(pointsToCoins
     ?t("পরিমাণ লিখলেই কত Coin পাবেন দেখা যাবে।","Enter an amount to see the coins you get.")
     :t("পরিমাণ লিখলেই কত Points পাবেন দেখা যাবে।","Enter an amount to see the points you get."));
    return;}
   if(pointsToCoins){
    long give=a/swapPointsPerCoin(),use=give*swapPointsPerCoin();
    preview.setText("⭐ "+num(use)+" Points  →  🪙 "+num(give)+" Coin"
     +(a>use?t("\n(বাকি ","\n(")+num(a-use)
       +t(" Points ফেরত থাকবে — পুরো ভাগ যায় এমন পরিমাণই কাটবে)",
        " points stay — only whole coins are swapped)"):"")
     +(use>pts?t("\n⚠️ Points কম আছে!"," \n⚠️ Not enough points!"):""));
   }else{
    long give=a*swapPointsPerCoinBack();
    preview.setText("🪙 "+num(a)+" Coin  →  ⭐ "+num(give)+" Points"
     +(a>coins?t("\n⚠️ Coin কম আছে!","\n⚠️ Not enough coins!"):""));}};
  amt.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}
   public void onTextChanged(CharSequence s,int a,int b,int c){updPreview.run();}
   public void afterTextChanged(Editable e){}});
  updPreview.run();
  addGap(c,8);
  Button swap=btn(t("🔄 Swap করুন","🔄 Swap now"),true);
  swap.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(54)));
  compactBtn(swap,54,16);
  swap.setOnClickListener(v->{
   long a=0;try{a=Long.parseLong(amt.getText().toString().trim());}
   catch(Exception ignored){}
   if(pointsToCoins){
    long give=a/swapPointsPerCoin(),useL=give*swapPointsPerCoin();
    if(give<=0){alert(t("🔄 Swap","🔄 Swap"),
      t("কমপক্ষে ","Enter at least ")+num(swapPointsPerCoin())
      +t(" Points লিখুন (১ Coin-এর জন্য)।"," points (for 1 coin)."));return;}
    if(useL>totalPoints()){alert(t("⭐ Points কম","⭐ Not enough points"),
      t("আপনার Points: ⭐ ","Your points: ⭐ ")+num(totalPoints())
      +t("\nলাগবে: ⭐ ","\nNeeded: ⭐ ")+num(useL));return;}
    final int use=(int)useL,get=(int)give;
    int newPts=totalPoints()-use;
    confirm(t("🔄 Swap করবেন?","🔄 Swap?"),
     "⭐ "+num(use)+" Points  →  🪙 "+num(get)+" Coin"
     +"\n"+t("Points: ⭐ ","Points: ⭐ ")+num(totalPoints())
     +"  →  ⭐ "+num(newPts)
     +"\nCoin: 🪙 "+num(garageCoins())+"  →  🪙 "+num(garageCoins()+get)
     +t("\n✅ Profile-এর মোট Points ও Level কমবে না — Swap Balance আলাদা।",
       "\n✅ Your Profile total points and level will not decrease — the swap balance is separate."),
     ()->{
      if(use>totalPoints())return; // balance changed meanwhile
      SharedPreferences.Editor e=sp().edit();
      deductPoints(e,use);
      e.putInt("garage_coins",garageCoins()+get);
      e.apply();
      sp().edit().putInt("last_level_seen",level()).apply();
      playGameSound("coin");
      toast(t("🔄 Swap হয়েছে! +","🔄 Swapped! +")+num(get)+" Coin 🪙");
      showCoinShop(shopReturnScreen,true);});
   }else{
    if(a<=0){alert(t("🔄 Swap","🔄 Swap"),
      t("কমপক্ষে ১ Coin লিখুন।","Enter at least 1 coin."));return;}
    if(a>garageCoins()){alert(t("🪙 Coin কম","🪙 Not enough coins"),
      t("আপনার Coin: 🪙 ","Your coins: 🪙 ")+num(garageCoins())
      +t("\nলাগবে: 🪙 ","\nNeeded: 🪙 ")+num(a));return;}
    final int use=(int)a,get=(int)(a*swapPointsPerCoinBack());
    confirm(t("🔄 Swap করবেন?","🔄 Swap?"),
     "🪙 "+num(use)+" Coin  →  ⭐ "+num(get)+" Points"
     +"\nCoin: 🪙 "+num(garageCoins())+"  →  🪙 "+num(garageCoins()-use)
     +"\n"+t("Points: ⭐ ","Points: ⭐ ")+num(totalPoints())
     +"  →  ⭐ "+num(totalPoints()+get),
     ()->{
      if(use>garageCoins())return; // balance changed meanwhile
      sp().edit().putInt("garage_coins",garageCoins()-use)
       .putInt("total_points",totalPoints()+get).apply();
      playGameSound("coin");
      toast(t("🔄 Swap হয়েছে! +","🔄 Swapped! +")+num(get)+" Points ⭐");
      checkLevelUp();
      showCoinShop(shopReturnScreen,false);});}});
  c.addView(swap);l.addView(c);addGap(l,9);
  Button garage=btn(t("🛠️ Garage — Skin/Design/Theme কিনুন",
   "🛠️ Garage — buy skins/designs/themes"),false);
  garage.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(50)));
  compactBtn(garage,50,14);
  garage.setOnClickListener(v->showGarage("coinshop"));
  l.addView(garage);
  scaffold(l,"home");}

 String checkMission(String g,int a,int b,int c){
  boolean was=missionClaimed(g);
  if(g.equals("racing")){missionAdd("dm_racing_overtake",a);
   missionAdd("dm_racing_coins",b);missionAdd("dm_racing_dist",c);}
  else if(g.equals("snake")){missionAdd("dm_snake_food",a);
   missionSetMax("dm_snake_score",b);missionSetMax("dm_snake_len",c);}
  else{missionAdd("dm_ttt_wins",a);missionAdd("dm_ttt_games",1);
   missionAdd("dm_ttt_beat",c);}
  missionCheck(g);
  return !was&&missionClaimed(g)?missionLine(g):"";}
 String noteWeeklyGame(String game){weeklyResetIfNew();
  boolean was=sp().getBoolean("weekly_claimed",false);
  weeklyGameFinished(game);
  return !was&&sp().getBoolean("weekly_claimed",false)?weeklyLine():"";}
 int garageColor(){return GARAGE_COLORS[garageColorIdx()];}
 // ---------- basic helpers ----------
 SharedPreferences sp(){return Prefs.sp(this);}
 boolean bn(){return Prefs.bn(this);}
 String t(String b,String e){return bn()?b:e;}
 String num(Object v){return Prefs.num(this,String.valueOf(v));}
 float cachedDensity=0;
 int dp(float v){if(cachedDensity==0)
   cachedDensity=getResources().getDisplayMetrics().density;
  return (int)(v*cachedDensity+0.5f);}
 float ts(float base){float app=Math.max(0.9f,Math.min(1.3f,sp().getFloat("text_scale",1f)));return base*app;} // one scale only: app Text Size (no system double-scaling)
 int accentTier(int idx){return idx==6?Gold.TIER_ACCENT_NEON:idx==7?Gold.TIER_ACCENT_ROYAL:idx==8?Gold.TIER_ACCENT_HOT:0;}
 void palette(){applyScreenOrientation();String th=Prefs.theme(this);int accIdx=Math.max(0,Math.min(ACCENTS.length-1,Prefs.accent(this)));if(!Gold.hasTier(this,accentTier(accIdx)))accIdx=0;ACCENT=ACCENTS[accIdx];
  if("light".equals(th))ACCENT=shade(ACCENT,0.62f);else ACCENT=blend(ACCENT,0xFFFFFFFF,0.10f);
  double lum=(0.299*Color.red(ACCENT)+0.587*Color.green(ACCENT)+0.114*Color.blue(ACCENT))/255.0;
  ONACCENT=lum>0.55?0xFF1A1405:0xFFFFFFFF;
  if("royal".equals(th)&&Gold.hasTier(this,Gold.TIER_THEME_ROYAL)){BG=0xFF1B0B2E;CARD=0xFF2E1450;CARD2=0xFF3E1D6B;TEXT=0xFFFFF6E0;MUTED=0xFFD8C7F0;LINE=0xFF5B348F;}
  else if("ocean".equals(th)&&Gold.hasTier(this,Gold.TIER_THEME_OCEAN)){BG=0xFF02182B;CARD=0xFF07304D;CARD2=0xFF0B4568;TEXT=0xFFEAF7FF;MUTED=0xFFAFD3E8;LINE=0xFF145A85;}
  else if("light".equals(th)){BG=0xFFF2F6EE;CARD=0xFFFFFFFF;CARD2=0xFFE7EFE0;TEXT=0xFF123524;MUTED=0xFF5C6B5A;LINE=0xFFD5DFCC;}
  else if("mid".equals(th)){BG=0xFF0B3D2A;CARD=0xFF12573B;CARD2=0xFF17684A;TEXT=0xFFFFFFFF;MUTED=0xFFCFE3D2;LINE=0xFF1E7A55;}
  else{BG=0xFF02140C;CARD=0xFF07301E;CARD2=0xFF0B4229;TEXT=0xFFFFF8E7;MUTED=0xFFC9BFA3;LINE=0xFF14532F;}
 }
 GradientDrawable bg(int color,float radius,int stroke,int strokeColor){GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));if(stroke>0)g.setStroke(dp(stroke),strokeColor);return g;}
 // ---- Game HUD contrast (user report: top of game not readable) ----
 // Top-of-game text (title, score, time, lives, controls) must never sit
 // on a decorative gradient/sky/board background. Every game HUD area
 // uses one solid, opaque, high-contrast panel in every mode:
 // Light = white panel + near-black green text; Dark/Mid/Royal/Ocean =
 // near-black panel + cream text + bright gold accents. Fixed colours,
 // independent of accent choice, so no accent can wash the HUD out.
 boolean lightMode(){return "light".equals(Prefs.theme(this));}
 int hudBg(){return lightMode()?0xFFFFFFFF:0xFF04120B;}
 int hudText(){return lightMode()?0xFF0C2417:0xFFFFF8E7;}
 int hudMuted(){return lightMode()?0xFF3E5747:0xFFE3D9BE;}
 int hudAccent(){return lightMode()?0xFF8A5A00:0xFFFFD54A;}
 int hudBorder(){return lightMode()?0xFF14532F:0xFFFFD700;}
 GradientDrawable hudDrawable(float radius){
  return bg(hudBg(),radius,2,hudBorder());}
 LinearLayout hudPanel(int padH,int padV){
  LinearLayout p=col();p.setBackground(hudDrawable(16));p.setElevation(dp(4));
  p.setPadding(dp(padH),dp(padV),dp(padH),dp(padV));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
  lp.setMargins(0,0,0,dp(6));p.setLayoutParams(lp);return p;}
 TextView hudLabel(String s,float size,int color,boolean bold){
  TextView v=tv(s,size,color,bold);v.setShadowLayer(0,0,0,0);return v;}
 // Premium animation master switch (Appearance > Animation, default on).
 boolean animCached=true;long animCacheAtMs=0;
 boolean animOn(){long n=System.currentTimeMillis();
  if(n-animCacheAtMs>1000){animCacheAtMs=n;
   animCached=sp().getBoolean("animation",true);}return animCached;}
 /** Noticeable entrance: fade + rise, staggered per child. */
 void entranceStagger(LinearLayout parent,int stepMs){
  if(!animOn())return;
  for(int i=0;i<parent.getChildCount();i++){View ch=parent.getChildAt(i);
   ch.setAlpha(0f);ch.setTranslationY(dp(16));
   ch.animate().alpha(1f).translationY(0f).setStartDelay(Math.min(i,8)*stepMs)
    .setDuration(340).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();}}
 /** Pop pulse used for score/correct-answer feedback. */
 void popPulse(View v,float scale){
  if(v==null||!animOn())return;
  v.animate().cancel();v.setScaleX(1f);v.setScaleY(1f);
  v.animate().scaleX(scale).scaleY(scale).setDuration(130)
   .withEndAction(()->v.animate().scaleX(1f).scaleY(1f).setDuration(190)
    .setInterpolator(new android.view.animation.OvershootInterpolator(2.2f)).start()).start();}
 // ---- Hint limits: Hint exists ONLY in Tic Tac Toe ----
 // (user removed Snake/Car Racing hint in v3.0). Free ৩টি/দিন each.
 // Quiz 50/50 Lifeline: Free ৫টি/দিন.
 // Premium/Gold (সব মেয়াদে): Tic Tac Toe Hint Unlimited ∞,
 // কোনো Limit নেই — user rule 2026-12-30.
 // Per-click (user rule): একবার Hint চাপলে একটা clue; move-এর পর
 // clue মুছে যাবে, পরের clue নিজে নিজে আসবে না — আবার Hint
 // চাপতে হবে। Premium = unlimited চাপ, Free = প্রতি চাপে ১টি কাটে.
 // Counts persist in prefs per day, so leaving/restarting cannot farm them.
 // A hint is consumed only when a real visual clue is actually shown.
 int freeHintLimit(String g){return "quiz".equals(g)?5:3;}
 int hintTier(String g){return 1;} // any Gold duration = unlimited hint
 boolean hintUnlimited(String g){return isGold();}
 int hintUsedToday(String g){
  String today=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());
  if(!today.equals(sp().getString("hint_day_"+g,""))){
   sp().edit().putString("hint_day_"+g,today).putInt("hint_used_"+g,0).apply();
   return 0;}
  return Math.max(0,sp().getInt("hint_used_"+g,0));}
 int hintRemaining(String g){
  return Math.max(0,freeHintLimit(g)-hintUsedToday(g));}
 boolean tryConsumeHint(String g,String featureBn,String featureEn){
  if(hintUnlimited(g)){sp().edit().putInt("stat_gold_hints",sp().getInt("stat_gold_hints",0)+1).apply();return true;}
  if(hintRemaining(g)<=0){goldGate(featureBn,featureEn,hintTier(g));return false;}
  sp().edit().putInt("hint_used_"+g,hintUsedToday(g)+1).apply();
  return true;}
 String hintLabel(String g,String base){
  return hintUnlimited(g)?base+" ∞ Unlimited"
   :base+" ("+num(hintRemaining(g))+"/"+num(freeHintLimit(g))+")";}
 // Short in-game label so the button never crowds/overlaps the HUD.
 String hintShortLabel(String g){
  return hintUnlimited(g)?"💡 ∞"
   :"💡 "+num(hintRemaining(g))+"/"+num(freeHintLimit(g));}
 void refreshHintButtons(){
  if(tttHintBtn!=null)tttHintBtn.setText(hintShortLabel("tictactoe"));}
 void shakeView(View v){
  if(v==null||!animOn())return;
  android.animation.ObjectAnimator.ofFloat(v,"translationX",0,-dp(9),dp(9),-dp(6),dp(6),0)
   .setDuration(320).start();}
 int shade(int color,float f){int r=(int)(Color.red(color)*f),g=(int)(Color.green(color)*f),b=(int)(Color.blue(color)*f);return Color.rgb(Math.min(255,r),Math.min(255,g),Math.min(255,b));}
 int blend(int a,int b,float t){return Color.rgb((int)(Color.red(a)+(Color.red(b)-Color.red(a))*t),(int)(Color.green(a)+(Color.green(b)-Color.green(a))*t),(int)(Color.blue(a)+(Color.blue(b)-Color.blue(a))*t));}
 GradientDrawable modernGrad(int c1,int c2,float radius,int stroke,int strokeColor){GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{c1,c2});g.setCornerRadius(dp(radius));if(stroke>0)g.setStroke(dp(stroke),strokeColor);return g;}
 GradientDrawable grad3(int c1,int c2,int c3,float radius,int stroke,int strokeColor){
  GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{c1,c2,c3});
  g.setCornerRadius(dp(radius));if(stroke>0)g.setStroke(dp(stroke),strokeColor);return g;}
 Drawable ripple(Drawable content,int rippleColor){return new RippleDrawable(ColorStateList.valueOf(rippleColor),content,null);}
 TextView chip(String text,int color){TextView v=tv(text,11.5f,hudText(),true);v.setGravity(Gravity.CENTER);v.setSingleLine(false);
  v.setPadding(dp(9),dp(5),dp(9),dp(5));v.setBackground(bg(hudBg(),999,2,lightMode()?shade(color,0.55f):blend(color,0xFFFFFFFF,0.25f)));return v;}
 /** High-contrast icon tile for EVERY mode (Dark/Mid/Light/Royal/Ocean and
     every accent): a thick near-black outer frame with a gold edge separates
     the tile from both dark and light cards, and the emoji itself sits on a
     pure-white inner plate — the same bright plate that reads well in Light
     mode — so pale icons (star, crown, gear) never blend into a gold/green
     background and dark icons never blend into a dark card. A soft dark
     shadow under the glyph adds definition without changing its colours. */
 TextView iconTile(String icon,int sizeDp,float textSize,int borderColor){
  TextView ic=tv(icon,textSize,0xFF1A1405,true);ic.setGravity(Gravity.CENTER);
  ic.setIncludeFontPadding(false);
  ic.setShadowLayer(dp(1),0,dp(1),0x66000000);
  GradientDrawable outer=modernGrad(0xFF1B2430,0xFF05090F,15,2,0xFFFFD700);
  GradientDrawable inner=modernGrad(0xFFFFFFFF,0xFFFFFFFF,12,2,borderColor);
  LayerDrawable layers=new LayerDrawable(new Drawable[]{outer,inner});
  int inset=Math.max(dp(3),dp(sizeDp)/11);
  layers.setLayerInset(1,inset,inset,inset,inset);
  ic.setBackground(layers);
  ic.setElevation(dp(4));
  ic.setLayoutParams(new LinearLayout.LayoutParams(dp(sizeDp),dp(sizeDp)));return ic;}
 TextView tv(String s,float size,int color,boolean bold){TextView v=new TextView(this);v.setText(s);
  // DIP, not SP: app Text Size is the one scale (system fontScale must not double-scale).
  v.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,ts(size));v.setTextColor(color);
  if(bold)v.setTypeface(Typeface.DEFAULT_BOLD);v.setLineSpacing(dp(1),1.05f);
  v.setSingleLine(false);v.setEllipsize(null);v.setIncludeFontPadding(true);return v;}
 void setTextDp(TextView v,float size){v.setTextSize(android.util.TypedValue.COMPLEX_UNIT_DIP,ts(size));}
 TextView tv(String s,float size,int color){return tv(s,size,color,false);}
 Button btn(String s,boolean primary){Button b=new Button(this);b.setText(s);b.setAllCaps(false);setTextDp(b,14.5f);b.setTypeface(Typeface.DEFAULT_BOLD);
  b.setSingleLine(false);b.setEllipsize(null);b.setGravity(Gravity.CENTER);b.setSoundEffectsEnabled(false);
  b.setTextColor(primary?ONACCENT:TEXT);b.setStateListAnimator(null);b.setElevation(dp(primary?5:2));
  Drawable base=primary?modernGrad(blend(ACCENT,0xFFFFFFFF,0.16f),shade(ACCENT,0.82f),16,2,blend(ACCENT,0xFFFFFFFF,0.45f))
   :bg(hudBg(),16,2,lightMode()?0xFF5F8268:blend(LINE,0xFFFFFFFF,0.35f));
  b.setBackground(ripple(base,primary?0x55FFFFFF:blend(ACCENT,0x00000000,0.55f)));
  b.setPadding(dp(12),dp(8),dp(12),dp(8));b.setMinHeight(dp(48));b.setMinWidth(0);
  b.setOnTouchListener((v,e)->{if(!animOn())return false;
   if(e.getAction()==MotionEvent.ACTION_DOWN)v.animate().scaleX(0.93f).scaleY(0.93f).setDuration(80).start();
   else if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL)
    v.animate().scaleX(1f).scaleY(1f).setDuration(180)
     .setInterpolator(new android.view.animation.OvershootInterpolator(2.4f)).start();
   return false;});return b;}
 LinearLayout col(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 LinearLayout card(){LinearLayout l=col();l.setBackground(modernGrad(blend(CARD,0xFFFFFFFF,0.045f),CARD,18,1,LINE));l.setElevation(dp(6));l.setPadding(dp(14),dp(12),dp(14),dp(12));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(10));l.setLayoutParams(p);return l;}
 void addGap(LinearLayout l,int h){View v=new View(this);v.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(h)));l.addView(v);}
 void addHGap(LinearLayout l,int w){View v=new View(this);v.setLayoutParams(new LinearLayout.LayoutParams(dp(w),1));l.addView(v);}
 LinearLayout.LayoutParams lp(int w,int h){return new LinearLayout.LayoutParams(w,h);}
 LinearLayout.LayoutParams weight(){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1f);return p;}
 void toast(String s){long now=System.currentTimeMillis();if(now-lastToastMs<900&&activeToast!=null)return;lastToastMs=now;
  try{if(activeToast!=null)activeToast.cancel();}catch(Exception ignored){}
  activeToast=Toast.makeText(this,s,Toast.LENGTH_SHORT);
  activeToast.setGravity(Gravity.TOP|Gravity.CENTER_HORIZONTAL,0,dp(88));
  activeToast.show();}
 int effectVolume(){return Math.max(0,Math.min(100,sp().getInt("effect_volume",70)));}
 int musicVolume(){return Math.max(0,Math.min(100,sp().getInt("music_volume",45)));}
 File customSoundFile(){return new File(getFilesDir(),"custom_sound.audio");}
 File bgSongFile(){return new File(getFilesDir(),"bg_song.audio");}

 // ---------- v6.7 custom-music playlist + sound-page previews ----------
 File playlistDir(){File d=new File(getFilesDir(),"custom_music");if(!d.exists())d.mkdirs();return d;}
 JSONArray playlistTracks(){
  JSONArray out=new JSONArray();
  try{JSONArray a=new JSONArray(sp().getString("custom_playlist","[]"));
   for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o==null)continue;
    String file=o.optString("file","");if(file.isEmpty()||file.contains("/")||file.contains("\\"))continue;
    if(new File(playlistDir(),file).exists())out.put(o);}}catch(Exception ignored){}
  if(out.length()==0&&!sp().getBoolean("custom_playlist_migrated",false)&&bgSongFile().exists()){
   try{String id="legacy_"+bgSongFile().lastModified();File dest=new File(playlistDir(),id+".audio");
    copyFile(bgSongFile(),dest);
    JSONObject o=new JSONObject();o.put("id",id);o.put("name",t("আমার গান","My Song"));
    o.put("file",dest.getName());o.put("size",dest.length());
    o.put("duration",audioDurationMs(dest));out.put(o);savePlaylist(out);
    sp().edit().putBoolean("custom_playlist_migrated",true).putInt("custom_playlist_index",0).apply();
   }catch(Exception ignored){}}
  return out;}
 void savePlaylist(JSONArray a){sp().edit().putString("custom_playlist",a.toString()).apply();}
 File playlistFile(JSONObject o){return new File(playlistDir(),o.optString("file",""));}
 int playlistIndex(JSONArray a){if(a.length()==0)return 0;
  return Math.max(0,Math.min(a.length()-1,sp().getInt("custom_playlist_index",0)));}
 long audioDurationMs(File f){try{MediaPlayer mp=new MediaPlayer();mp.setDataSource(f.getAbsolutePath());
   mp.prepare();long d=mp.getDuration();mp.release();return Math.max(0,d);}catch(Exception e){return 0;}}
 String formatDuration(long ms){if(ms<=0)return "--:--";long sec=ms/1000;
  return String.format(Locale.US,"%d:%02d",sec/60,sec%60);}
 String audioDisplayName(Uri uri){String name=null;
  try(Cursor c=getContentResolver().query(uri,new String[]{OpenableColumns.DISPLAY_NAME},null,null,null)){
   if(c!=null&&c.moveToFirst())name=c.getString(0);}catch(Exception ignored){}
  if(name==null||name.trim().isEmpty())name=t("আমার গান","My Song");
  name=name.trim();if(name.length()>90)name=name.substring(0,90);return name;}
 void registerPreviewButton(String key,Button b){
  previewButtons.computeIfAbsent(key,k->new ArrayList<>()).add(b);refreshPreviewButtons();}
 void refreshPreviewButtons(){for(Map.Entry<String,List<Button>> e:previewButtons.entrySet()){
   boolean playing=e.getKey().equals(previewKey);
   for(Button b:e.getValue()){b.setText(playing?t("⏹ থামান","⏹ Stop"):t("▶ শুনুন","▶ Preview"));
    b.setContentDescription(b.getText());}}}
 void stopPreview(){previewGen++;if(previewStopTask!=null)handler.removeCallbacks(previewStopTask);
  previewStopTask=null;
  try{if(previewPlayer!=null){previewPlayer.stop();previewPlayer.release();}}catch(Exception ignored){}
  previewPlayer=null;
  try{if(premiumPool!=null)for(int id:previewStreamIds)premiumPool.stop(id);}catch(Exception ignored){}
  previewStreamIds.clear();
  synchronized(activeTracks){for(AudioTrack tr:new ArrayList<>(activeTracks)){
   try{tr.setVolume(0f);}catch(Throwable ignored){}}}
  previewKey="";refreshPreviewButtons();}
 int beginPreview(String key){if(key.equals(previewKey)){stopPreview();return -1;}
  stopPreview();previewKey=key;refreshPreviewButtons();return previewGen;}
 void finishPreview(int gen){if(gen!=previewGen)return;stopPreview();}
 void applyPreviewVolume(){try{if(previewPlayer!=null){
   int v=(previewKey.startsWith("style:")?effectVolume():musicVolume());
   float f=v/100f;previewPlayer.setVolume(f,f);}}catch(Exception ignored){}}
 void previewFile(String key,File f,int volume,int capMs){
  if(volume<=0){toast(t("Volume ০% — আগে Volume বাড়ান","Volume is 0% — raise it first"));return;}
  if(f==null||!f.exists()){toast(t("Audio ফাইলটি পাওয়া যায়নি","Audio file not found"));return;}
  int gen=beginPreview(key);if(gen<0)return;
  try{previewPlayer=new MediaPlayer();
   previewPlayer.setAudioAttributes(new AudioAttributes.Builder()
    .setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
   previewPlayer.setDataSource(f.getAbsolutePath());
   float v=Math.max(0.35f,volume/100f);previewPlayer.setVolume(v,v);
   previewPlayer.setOnPreparedListener(mp->{if(gen!=previewGen||!"sound".equals(screen)){finishPreview(gen);return;}
    try{mp.start();}catch(Exception e){finishPreview(gen);}});
   previewPlayer.setOnCompletionListener(mp->finishPreview(gen));
   previewPlayer.setOnErrorListener((mp,what,extra)->{finishPreview(gen);
    toast(t("Preview বাজানো যায়নি","Could not play preview"));return true;});
   previewPlayer.prepareAsync();
   previewStopTask=()->finishPreview(gen);handler.postDelayed(previewStopTask,capMs);
  }catch(Exception e){finishPreview(gen);toast(t("Preview বাজানো যায়নি","Could not play preview"));}}
 void previewSynthStyle(String style){
  int volume=effectVolume();
  if(volume<=0){toast(t("Effect Volume ০% — আগে Volume বাড়ান","Effect volume is 0% — raise it first"));return;}
  String key="style:"+style;
  if(key.equals(previewKey)){stopPreview();return;}
  stopPreview();previewKey=key;refreshPreviewButtons();int gen=previewGen;
  // v6.8: render the preview to a WAV and play it with MediaPlayer.
  // The old direct AudioTrack preview could stay silent on some
  // phones even though the button changed to Stop.
  new Thread(()->{try{
   String[] events="alert".equals(style)?new String[]{"start","wrong"}
    :"classic".equals(style)?new String[]{"coin","win","start"}
    :new String[]{"start","coin","win"};
   int rate=22050,gap=rate*12/100;java.io.ByteArrayOutputStream pcm=new java.io.ByteArrayOutputStream();
   for(String ev:events){short[] part=synthEvent(ev,"classic".equals(style)?"classic":style,100);
    for(short v:part){pcm.write(v&0xff);pcm.write((v>>8)&0xff);}
    for(int i=0;i<gap;i++){pcm.write(0);pcm.write(0);}}
   File f=new File(getCacheDir(),"sound_preview.wav");
   try(OutputStream out=new FileOutputStream(f)){
    writeWavHeader(out,rate,pcm.size());out.write(pcm.toByteArray());}
   handler.post(()->{if(gen!=previewGen||!"sound".equals(screen))return;
    previewKey="";previewFile(key,f,Math.max(35,volume),6000);});
  }catch(Throwable e){handler.post(()->{if(gen==previewGen){finishPreview(gen);
   toast(t("Preview বাজানো যায়নি","Could not play preview"));}});}}).start();}
 void previewSoundStyle(String style){
  if("custom".equals(style)){previewFile("style:custom",customSoundFile(),effectVolume(),15000);return;}
  previewSynthStyle(style);}
 void previewBackground(String mode){
  if(musicVolume()<=0){toast(t("Song Volume ০% — আগে Volume বাড়ান","Song volume is 0% — raise it first"));return;}
  String key="bg:"+mode;
  if(key.equals(previewKey)){stopPreview();return;}
  stopPreview();previewKey=key;refreshPreviewButtons();int gen=previewGen;
  new Thread(()->{boolean ok=ensureBuiltInSong(mode);File f=builtInSongFile(mode);
   handler.post(()->{if(gen!=previewGen)return;
    if(!ok||!f.exists()){finishPreview(gen);toast(t("Preview বাজানো যায়নি","Could not play preview"));return;}
    previewKey="";previewFile(key,f,musicVolume(),20000);});}).start();}
 LinearLayout soundOptionRow(LinearLayout parent,String icon,String title,String sub,
  String pKey,Runnable preview,Runnable select){
  LinearLayout r=row();r.setBackground(ripple(modernGrad(blend(CARD,0xFFFFFFFF,0.04f),CARD,16,1,LINE),
   blend(ACCENT,0x00000000,0.5f)));r.setElevation(dp(2));r.setPadding(dp(9),dp(6),dp(9),dp(6));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(6));r.setLayoutParams(p);
  r.addView(iconTile(icon,38,19,0xFF8A6508));
  LinearLayout texts=col();texts.setLayoutParams(weight());texts.setPadding(dp(8),0,dp(6),0);
  texts.addView(tv(title,14,TEXT,true));
  if(sub!=null&&!sub.isEmpty())texts.addView(tv(sub,11.5f,MUTED));
  r.addView(texts);
  if(pKey!=null&&preview!=null){Button b=btn(t("▶ শুনুন","▶ Preview"),false);
   b.setLayoutParams(new LinearLayout.LayoutParams(dp(86),dp(44)));compactBtn(b,44,12.5f);
   b.setOnClickListener(v->preview.run());registerPreviewButton(pKey,b);r.addView(b);}
  else r.addView(tv("›",20,MUTED,true));
  r.setClickable(true);r.setFocusable(true);r.setContentDescription(title);
  r.setOnClickListener(v->select.run());parent.addView(r);refreshPreviewButtons();return r;}
 void importPlaylistUris(List<Uri> uris){
  if(uris.isEmpty())return;
  if(playlistImporting){toast(t("আগের গান যোগ হচ্ছে — একটু অপেক্ষা করুন","Songs are still being added — please wait"));return;}
  playlistImporting=true;
  toast(t("🎵 Playlist-এ গান যোগ হচ্ছে…","🎵 Adding songs to playlist…"));
  new Thread(()->{int added=0,skipped=0;JSONArray tracks=playlistTracks();
   Set<String> seen=new HashSet<>();
   for(int i=0;i<tracks.length();i++){JSONObject o=tracks.optJSONObject(i);if(o!=null)
    seen.add(o.optString("name")+"|"+o.optLong("size")+"|"+o.optLong("duration"));}
   for(Uri uri:uris){
    if(tracks.length()>=50){skipped++;continue;}
    String name=audioDisplayName(uri);File tmp=new File(playlistDir(),"import_"+System.nanoTime()+".tmp");
    long total=0;boolean tooBig=false;
    try(InputStream in=getContentResolver().openInputStream(uri);
        OutputStream out=new FileOutputStream(tmp)){
     if(in==null)throw new Exception("no stream");
     byte[] buf=new byte[16384];int n;
     while((n=in.read(buf))!=-1){total+=n;if(total>25L*1024*1024){tooBig=true;break;}out.write(buf,0,n);}
    }catch(Exception e){tmp.delete();skipped++;continue;}
    long dur=tooBig?0:audioDurationMs(tmp);
    String sig=name+"|"+total+"|"+dur;
    if(tooBig||total==0||dur<=0||seen.contains(sig)){tmp.delete();skipped++;continue;}
    String id="track_"+System.currentTimeMillis()+"_"+added+"_"+(int)(Math.random()*100000);
    File dest=new File(playlistDir(),id+".audio");
    if(!tmp.renameTo(dest)){try{copyFile(tmp,dest);tmp.delete();}catch(Exception e){tmp.delete();skipped++;continue;}}
    try{JSONObject o=new JSONObject();o.put("id",id);o.put("name",name);o.put("file",dest.getName());
     o.put("size",total);o.put("duration",dur);tracks.put(o);seen.add(sig);added++;}
    catch(Exception e){dest.delete();skipped++;}}
   if(added>0){savePlaylist(tracks);
    sp().edit().putBoolean("custom_playlist_migrated",true).putString("bg_music","custom").apply();}
   final int fa=added,fs=skipped;
   handler.post(()->{playlistImporting=false;toast(fa>0?t("🎵 Playlist-এ ","🎵 Added ")+num(fa)
     +t("টি গান যোগ হয়েছে"," song(s) to playlist")
     +(fs>0?t(" • বাদ "," • skipped ")+num(fs):"")
     :t("কোনো গান যোগ হয়নি — ফাইল বড়/নষ্ট বা আগেই আছে","No songs added — too large, unreadable, or already in playlist"));
    if("sound".equals(screen))showSound();});
  }).start();}
 // Related game sounds, synthesised on-device (no bundled audio): each event
 // has its own recognisable shape instead of one generic "tut" beep —
 // eating/coin pops upward, correct answers chime up, wrong answers
 // slide down, a bomb/crash is a low noise burst, winning is a fanfare.
 boolean isGameScreen(){return "snake".equals(screen)
   ||"tictactoe".equals(screen)||"racing".equals(screen)
   ||"memory".equals(screen);}
 // Sound is for gameplay only. Ordinary taps anywhere else in the app
 // (menus, cards, profile, settings, dialogs) must stay silent; the two
 // exceptions are the Quiz start/result moments, which are part of a game.
 boolean soundAllowedHere(String event){return isGameScreen();}
 Bitmap assetBitmap(String name){
  if(assetBitmaps.containsKey(name))return assetBitmaps.get(name);
  Bitmap bm=null;
  try(InputStream in=getAssets().open("premium/"+name)){
   BitmapFactory.Options o=new BitmapFactory.Options();o.inPreferredConfig=Bitmap.Config.RGB_565;
   bm=BitmapFactory.decodeStream(in,null,o);}catch(Exception ignored){}
  assetBitmaps.put(name,bm);return bm;}
 void drawAssetCover(Canvas cv,String name,float x,float y,float w,float h,int alpha){
  Bitmap bm=assetBitmap(name);if(bm==null)return;
  float scale=Math.max(w/bm.getWidth(),h/bm.getHeight());
  float dw=bm.getWidth()*scale,dh=bm.getHeight()*scale;
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  p.setAlpha(alpha);
  cv.save();cv.clipRect(x,y,x+w,y+h);
  cv.drawBitmap(bm,null,new RectF(x+(w-dw)/2,y+(h-dh)/2,x+(w+dw)/2,y+(h+dh)/2),p);
  cv.restore();}
 void drawAssetScroll(Canvas cv,String name,float x,float y,float w,float h,float offset,int alpha){
  Bitmap bm=assetBitmap(name);if(bm==null)return;
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);p.setAlpha(alpha);
  float tileH=h*1.15f;float off=((offset*h)%tileH+tileH)%tileH;
  cv.save();cv.clipRect(x,y,x+w,y+h);
  for(float ty=y-tileH+off;ty<y+h;ty+=tileH)
   cv.drawBitmap(bm,null,new RectF(x,ty,x+w,ty+tileH),p);
  cv.restore();}
 ImageView premiumArt(String name,int wDp,int hDp){
  ImageView iv=new ImageView(this);
  Bitmap bm=assetBitmap(name);
  if(bm!=null)iv.setImageBitmap(bm);
  iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
  iv.setLayoutParams(new LinearLayout.LayoutParams(dp(wDp),dp(hDp)));
  iv.setBackground(bg(CARD2,18,2,ACCENT));iv.setClipToOutline(true);
  return iv;}
 boolean ensurePremiumPool(){
  try{
   if(premiumPool==null){
    premiumPool=new SoundPool.Builder().setMaxStreams(8)
     .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
      .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();
    premiumPool.setOnLoadCompleteListener((pool,id,status)->{
     if(status==0)premiumLoaded.add(id);
     // The descriptor must stay open until the async load finishes;
     // closing it right after load() (old code) can fail/corrupt it.
     android.content.res.AssetFileDescriptor afd=premiumPendingFds.remove(id);
     if(afd!=null)try{afd.close();}catch(Exception ignored){}});}
   return true;
  }catch(Throwable e){premiumPool=null;return false;}}
 int premiumSoundId(String file){
  if(!ensurePremiumPool())return 0;
  Integer id=premiumSoundIds.get(file);
  if(id!=null)return id;
  try{
   android.content.res.AssetFileDescriptor afd=getAssets().openFd("sounds/"+file);
   int nid=premiumPool.load(afd,1);
   if(nid==0){try{afd.close();}catch(Exception ignored){}return 0;}
   premiumPendingFds.put(nid,afd);
   premiumSoundIds.put(file,nid);return nid;
  }catch(Throwable e){return 0;}}
 boolean playBundledSound(String event){
  String file;
  switch(event){
   case "win":case "tttWin":file="win.wav";break;
   case "coin":file="coin.wav";break;
   case "fuelFill":file=isElectricVehicle()?"ev_charge.wav":"fuel_fill.wav";break;
   case "policeSiren":file="police_siren.wav";break;
   case "robberAlert":file="robber_alert.wav";break;
   case "train":file="train.wav";break;
   case "crash":case "bomb":file="crash.wav";break;
   case "overtake":file="overtake.wav";break;
   case "engineRev":file="engine_rev.wav";break;
   case "horn":file=hornFile();break;
   case "eat":file="eat.wav";break;
   case "snakeHiss":file="snake_hiss.wav";break;
   case "frogCroak":file="frog_croak.wav";break;
   case "mouseSqueak":file="mouse_squeak.wav";break;
   case "insectChirp":file="insect_chirp.wav";break;
   case "tttX":file="ttt_x.wav";break;
   case "tttO":file="ttt_o.wav";break;
   case "gameover":case "lose":file="gameover.wav";break;
   default:return false;}
  try{
   int id=premiumSoundId(file);
   if(id==0||!premiumLoaded.contains(id))return false;
   float v=effectVolume()/100f;
   if(event.equals("policeSiren"))v*=0.55f; // balanced under engine
   if(event.equals("robberAlert"))v*=0.7f;
   float left=v,right=v;
   if(event.equals("overtake")){
    // Passing car: clearly quieter than before (about -9 dB), with
    // the sound placed toward the side the car actually passes on.
    v*=0.36f;left=v;right=v;
    if(rOvertakePan<0)right*=0.55f;else if(rOvertakePan>0)left*=0.55f;}
   // Animal calls must be clearly heard over background music while
   // still respecting a low user volume setting proportionally.
   if(event.equals("snakeHiss")||event.equals("frogCroak")
    ||event.equals("mouseSqueak")||event.equals("insectChirp"))
    v=Math.min(1f,v*1.3f);left=v;right=v;
   // stopGameSounds() autoPause()s the pool when leaving a game /
   // onPause, and nothing ever resumed it: on many phones every
   // later SoundPool play() then stays silent (horn bug). Resume
   // before every bundled play so the stream actually sounds.
   try{premiumPool.autoResume();}catch(Throwable ignored){}
   if(event.equals("horn")){left=Math.min(1f,Math.max(left,0.9f));right=left;}
   return premiumPool.play(id,left,right,10,0,1f)!=0;
  }catch(Throwable e){return false;}}
 void preloadSnakeSounds(){
  // Start loading before play begins so the first hiss/prey call is
  // not lost while SoundPool decodes the WAV files.
  premiumSoundId("snake_hiss.wav");premiumSoundId("frog_croak.wav");
  premiumSoundId("mouse_squeak.wav");premiumSoundId("insect_chirp.wav");
  premiumSoundId("eat.wav");}
 boolean isSnakeAmbientSound(String event){
  return event.equals("snakeHiss")||event.equals("frogCroak")
   ||event.equals("mouseSqueak")||event.equals("insectChirp");}
 boolean playGameSound(String event){
  if(!soundAllowedHere(event)||!sp().getBoolean("sound",true)||effectVolume()==0)return false;
  long nowMs=System.currentTimeMillis();
  if(event.equals("turn")){if(nowMs-lastTurnSoundMs<110)return false;lastTurnSoundMs=nowMs;}
  if(event.equals("steer")){if(nowMs-lastSteerSoundMs<500)return false;lastSteerSoundMs=nowMs;}
  if(event.equals("snakeHiss")&&nowMs-lastSnakeHissSoundMs<2500)return false;
  if((event.equals("frogCroak")||event.equals("mouseSqueak")
   ||event.equals("insectChirp"))&&nowMs-lastPreySoundMs<2500)return false;
  if(event.equals("horn")){
   // Real bundled dual-tone horn in EVERY sound style (like the
   // fuel/animal sounds): the synth-only path in Chime/Arcade/
   // Soft/Alert could stay silent. Synth below is the fallback
   // only while the WAV is still loading.
   premiumSoundId(hornFile());
   if(playBundledSound(event))return true;}
  if(event.equals("policeSiren")||event.equals("robberAlert")){
   premiumSoundId(event.equals("policeSiren")?"police_siren.wav":"robber_alert.wav");
   if(playBundledSound(event))return true;}
  if(event.equals("fuelFill")){
   // Real bundled fuel-pouring sound in EVERY sound style (like the
   // animal calls); synth glug below only if the WAV is not loaded yet.
   premiumSoundId("fuel_fill.wav");
   if(playBundledSound(event))return true;}
  if(isSnakeAmbientSound(event)){
   // Real bundled animal sound in EVERY sound style. If SoundPool is
   // still loading, report failure so the scheduler retries shortly
   // instead of silently swallowing the call (the v4.9 bug).
   preloadSnakeSounds();
   if(!playBundledSound(event))return false;
   if(event.equals("snakeHiss"))lastSnakeHissSoundMs=nowMs;
   else lastPreySoundMs=nowMs;
   return true;}
  String style=sp().getString("sound_style","classic");
  // Custom audio only replaces the generic start/win moments; every
  // game event keeps its own related sound (overtake whoosh, coin,
  // crash, eat, slide, X/O...) so gameplay always sounds like itself.
  if("custom".equals(style)&&customSoundFile().exists()
   &&(event.equals("start")||event.equals("win")||event.equals("unlock")
    ||event.equals("correct"))){playEffectFile(customSoundFile());return true;}
  if("classic".equals(style)&&playBundledSound(event))return true;
  synchronized(activeTracks){if(activeTracks.size()>=4)return false;}
  final int volume=effectVolume();final String atScreen=screen;
  new Thread(()->{
   try{
    short[] pcm=synthEvent(event,style,volume);
    int rate=22050;
    int minBuf=AudioTrack.getMinBufferSize(rate,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT);
    AudioTrack track=new AudioTrack.Builder()
     .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
      .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
     .setAudioFormat(new AudioFormat.Builder().setSampleRate(rate)
      .setChannelMask(AudioFormat.CHANNEL_OUT_MONO).setEncoding(AudioFormat.ENCODING_PCM_16BIT).build())
     .setBufferSizeInBytes(Math.max(minBuf,pcm.length*2))
     .setTransferMode(AudioTrack.MODE_STATIC).build();
    if(track.getState()!=AudioTrack.STATE_INITIALIZED){track.release();return;}
    if(!activityResumed||!unlocked||!atScreen.equals(screen)||!isGameScreen()){track.release();return;}
    if(track.write(pcm,0,pcm.length)<0){track.release();return;}
    try{track.setVolume(1f);}catch(Throwable ignored){}
    activeTracks.add(track);track.play();
    int totalMs=pcm.length*1000/rate;
    // Release only, well after playback ends; never stop() a track
    // from another thread while it may still be rendering.
    handler.postDelayed(()->{activeTracks.remove(track);
     try{track.release();}catch(Throwable ignored){}},totalMs+140);
   }catch(Throwable ignored){}
  }).start();
  return true;
 }
 // On-device synthesis of recognisable, event-related sounds (no
 // bundled audio): filtered-noise whoosh for overtaking, engine rev,
 // metallic coin, crash thud, snake gulp/turn swish, wooden tile
 // slide, X scratch / O pop, win/lose/draw shapes.
 short[] synthEvent(String event,String style,int volume){
  int rate=22050;
  int durMs;double[][] notes=null;
  switch(event){
   case "overtake":durMs=(int)(560-220*Math.min(1f,Math.max(0f,rSpeedFrac)));break; // faster pass = shorter sweep
   case "engineRev":durMs=750;break;
   case "horn":durMs=900;break;
   case "steer":durMs=260;break;
   case "coin":durMs=340;break;
   case "fuelFill":durMs=1100;break;
   case "crash":case "bomb":durMs=620;break;
   case "eat":durMs=240;break;
   case "turn":durMs=110;break;
   case "snakeHiss":durMs=820;break;
   case "frogCroak":durMs=760;break;
   case "mouseSqueak":durMs=620;break;
   case "gameover":case "lose":durMs=780;break;
   case "bump":durMs=170;break;
   case "tttX":durMs=220;break;
   case "tttO":durMs=220;break;
   case "draw":durMs=520;break;
   case "tttWin":case "win":durMs=720;break;
   case "start":notes=new double[][]{{523,80},{659,80},{784,150}};durMs=310;break;
   case "star":notes=new double[][]{{1047,70},{1319,70},{1568,160}};durMs=300;break;
   case "hint":notes=new double[][]{{988,80},{1319,130}};durMs=210;break;
   case "lifeline":notes=new double[][]{{659,80},{880,80},{1175,150}};durMs=310;break;
   case "correct":notes=new double[][]{{784,90},{1047,180}};durMs=270;break;
   case "wrong":notes=new double[][]{{392,130},{311,220}};durMs=350;break;
   case "timeout":notes=new double[][]{{880,110},{880,110},{659,250}};durMs=470;break;
   case "miss":notes=new double[][]{{523,100},{349,200}};durMs=300;break;
   case "unlock":notes=new double[][]{{659,90},{988,190}};durMs=280;break;
   case "error":notes=new double[][]{{330,120},{247,200}};durMs=320;break;
   default:notes=new double[][]{{659,90},{880,160}};durMs=250;break;
  }
  double pitch="chime".equals(style)?1.25:"arcade".equals(style)?0.85
   :"soft".equals(style)?0.92:"alert".equals(style)?1.08:1.0;
  double gain=("soft".equals(style)?0.62:"alert".equals(style)?1.0:0.88)*(volume/100.0);
  // Ambient animal sounds must be clearly audible over music on a
  // phone speaker, not buried 6-12dB below the eat sound.
  if(event.equals("overtake"))gain*=0.36; // quieter pass-by in every style
  if(event.equals("snakeHiss"))gain*=1.85;
  else if(event.equals("frogCroak"))gain*=1.75;
  else if(event.equals("mouseSqueak"))gain*=2.15;
  short[] pcm=new short[rate*durMs/1000];
  Random noise=new Random(11);
  double phase=0,phase2=0,lp=0,lp2=0;
  int noteIdx=0,notePos=0;
  for(int i=0;i<pcm.length;i++){
   double t=(double)i/rate,u=(double)i/pcm.length,v=0;
   double white=noise.nextDouble()*2-1;
   switch(event){
    case "overtake":{ // realistic pass-by: approaching car grows,
     // sweeps past with a doppler pitch drop, then recedes behind.
     double spd=Math.min(1,Math.max(0.15,rSpeedFrac*RACE_MAX_KMH[rMode]/240.0));
     // asymmetric envelope: builds up, peaks just before closest
     // point (u=0.42), then decays longer as it falls behind
     double env=u<0.42?Math.pow(u/0.42,1.6):Math.exp(-(u-0.42)*3.4);
     // band-passed air rush: filter opens as it nears, closes after
     double alpha=0.02+(0.16+0.40*spd)*env;
     lp+=alpha*(white-lp);lp2+=0.05*(lp-lp2);
     double rush=(lp-lp2)*(1.35+1.35*spd); // smooth air rush, fuller at speed
     // other car's engine+tyre tone: doppler from high to low
     double f=((1500+700*spd)-(900+500*spd)*u)*pitch;
     phase+=2*Math.PI*f/rate;
     double tone=Math.sin(phase)*(0.025+0.05*spd)
      +Math.sin(phase*0.5)*(0.055+0.075*spd); // low engine body
     // deep rumble of the passing body + high tyre hiss
     phase2+=2*Math.PI*(72+55*spd)*(1-0.35*u)/rate;
     double rumble=Math.sin(phase2)*0.16;
     double hiss=(white-lp)*0.065*spd;
     v=(rush+tone+rumble+hiss)*env;break;}
    case "engineRev":{ // starter rev: pitch climbs, blips, settles
     double f=(58+150*Math.sin(Math.PI*Math.min(1,u*1.15))*(0.75+0.25*Math.sin(u*22)))*pitch;
     phase+=2*Math.PI*f/rate;
     lp+=0.16*(white-lp);
     double env=Math.min(1,u*9)*(1-u*0.45);
     v=(Math.sin(phase)*0.62+Math.sin(phase*2)*0.34+Math.sin(phase*3)*0.18
       +lp*0.35)*env;break;}
    case "horn":{ // dual-tone horn: two reeds + harmonics + breath
     double env=Math.min(1,u*18)*Math.min(1,(1-u)*7);
     lp+=0.28*(white-lp);
     v=(Math.sin(2*Math.PI*392*pitch*t)*0.40
      +Math.sin(2*Math.PI*494*pitch*t)*0.36
      +Math.sin(2*Math.PI*784*pitch*t)*0.17
      +Math.sin(2*Math.PI*988*pitch*t)*0.11
      +Math.sin(2*Math.PI*1470*pitch*t)*0.045+lp*0.055)*env;break;}
    case "steer":{ // tyre squeak on hard steering
     double f=(1250+350*Math.sin(u*40))*pitch;
     phase+=2*Math.PI*f/rate;
     lp+=0.35*(white-lp);
     v=(Math.sin(phase)*0.20+lp*0.22)*Math.sin(Math.PI*u);break;}
    case "coin":{ // metallic two-ding
     double e1=Math.exp(-t*26),e2=t>0.07?Math.exp(-(t-0.07)*20):0;
     v=Math.sin(2*Math.PI*1568*pitch*t)*0.42*e1
      +Math.sin(2*Math.PI*2093*pitch*t)*0.30*e1
      +(t>0.07?Math.sin(2*Math.PI*2349*pitch*(t-0.07))*0.42*e2
       +Math.sin(2*Math.PI*3136*pitch*(t-0.07))*0.24*e2:0);break;}
    case "fuelFill":{ // synth fallback: liquid stream + rising bubbles
     lp+=0.20*(white-lp);lp2+=0.04*(lp-lp2);
     double pulse=0.62+0.38*Math.pow(Math.sin(2*Math.PI*(7.5*t-1.2*t*t)),3);
     double env=Math.min(1,t/0.07)*Math.min(1,Math.max(0,(1.0-t)/0.18));
     double bf=(340+520*u+180*Math.sin(2*Math.PI*6*t))*pitch;
     phase+=2*Math.PI*bf/rate;
     phase2+=2*Math.PI*(135-45*u)/rate;
     v=((lp-lp2)*1.5*pulse+Math.sin(phase)*0.20
       +Math.sin(phase2)*0.30*Math.pow(Math.max(0,Math.sin(2*Math.PI*7*t)),3))*env
       +(t>1.0?Math.sin(2*Math.PI*420*(t-1.0))*0.4*Math.exp(-(t-1.0)*55):0);
     break;}
    case "crash":case "bomb":{ // impact noise + deep thud
     lp+=0.10*(white-lp);
     v=lp*1.9*Math.exp(-t*7)+Math.sin(2*Math.PI*54*t)*0.85*Math.exp(-t*6)
      +white*0.35*Math.exp(-t*30);break;}
    case "eat":{ // gulp: pitch pops up then swallows down
     double f=(520+520*Math.sin(Math.PI*Math.min(1,u*1.2))-260*u)*pitch;
     phase+=2*Math.PI*f/rate;
     v=Math.sin(phase)*0.8*Math.sin(Math.PI*Math.min(1,u*1.05))
      +Math.sin(phase*2)*0.18*Math.exp(-t*18);break;}
    case "turn":{ // soft body swish
     lp+=0.22*(white-lp);lp2+=0.05*(lp-lp2);
     v=(lp-lp2)*1.5*Math.sin(Math.PI*u);break;}
    case "snakeHiss":{ // real hiss: breathy high-passed noise with a
     // slow swell, slight flutter, then a fading tail (no tone/beep)
     lp+=0.055*(white-lp);lp2+=0.012*(lp-lp2);
     double air=(white-lp)*0.82+(lp-lp2)*0.55;
     double swell=Math.pow(Math.sin(Math.PI*Math.min(1,u)),0.72);
     double flutter=0.86+0.14*Math.sin(2*Math.PI*13*t+Math.sin(2*Math.PI*2.2*t));
     v=air*1.18*swell*flutter;break;}
    case "frogCroak":{ // two low throat pulses with a resonant body
     double croak=0;
     for(int k=0;k<2;k++){
      double lt=t-k*0.34;
      if(lt>=0&&lt<0.30){
       double pulse=Math.pow(Math.sin(Math.PI*lt/0.30),1.35);
       double f=(118-24*(lt/0.30)+7*Math.sin(2*Math.PI*31*lt))*pitch;
       croak+=pulse*(Math.sin(2*Math.PI*f*lt)*0.48
        +Math.sin(2*Math.PI*f*2.02*lt)*0.34
        +Math.sin(2*Math.PI*360*lt)*0.34
        +Math.sin(2*Math.PI*540*lt)*0.20
        +Math.sin(2*Math.PI*f*3.08*lt)*0.16)
        *(0.72+0.28*Math.sin(2*Math.PI*46*lt));}}
     lp+=0.08*(white-lp);
     v=croak+lp*0.10*Math.sin(Math.PI*u);break;}
    case "mouseSqueak":{ // three short, soft high chirps
     double squeak=0;
     for(int k=0;k<3;k++){
      double lt=t-k*0.19;
      if(lt>=0&&lt<0.13){
       double uu=lt/0.13;
       double f=(2450+950*Math.sin(Math.PI*uu)-420*uu)*pitch;
       squeak+=Math.sin(2*Math.PI*f*lt)
        *Math.pow(Math.sin(Math.PI*uu),1.25)*0.72
        +Math.sin(2*Math.PI*f*1.5*lt)
        *Math.pow(Math.sin(Math.PI*uu),2)*0.16;}}
     v=squeak;break;}
    case "gameover":case "lose":{ // descending sad tones
     double[] seq={392,330,262,196};int k=Math.min(3,(int)(u*4));
     double lt=u*4-k;
     phase+=2*Math.PI*seq[k]*pitch/rate;
     v=(Math.sin(phase)*0.62+Math.sin(phase*2)*0.20)
       *Math.min(1,lt*7)*Math.exp(-lt*1.1)*(1-u*0.35);break;}
    case "tttWin":case "win":{ // fanfare arpeggio + sparkle
     double[] seq={523,659,784,1047,1319};
     for(int k=0;k<seq.length;k++){
      double st=k*0.105;if(t>=st)
       v+=Math.sin(2*Math.PI*seq[k]*pitch*(t-st))*0.34*Math.exp(-(t-st)*5.5)
        +Math.sin(2*Math.PI*seq[k]*2*pitch*(t-st))*0.10*Math.exp(-(t-st)*8);}
     break;}
    default:{ // note sequences (start/hint/correct/...)
     if(notes!=null){
      while(noteIdx<notes.length-1&&notePos>=rate*(int)notes[noteIdx][1]/1000){
       notePos=0;noteIdx++;}
      double f=notes[noteIdx][0]*pitch;
      int count=rate*(int)notes[noteIdx][1]/1000;
      double lt=count>0?(double)notePos/count:1;
      phase+=2*Math.PI*f/rate;notePos++;
      double env=Math.sin(Math.PI*Math.min(1,lt))*Math.exp(-1.4*lt);
      if("arcade".equals(style))v=(Math.signum(Math.sin(phase))*0.5+Math.sin(phase)*0.35)*env;
      else if("chime".equals(style))v=(Math.sin(phase)*0.72+Math.sin(phase*3)*0.22)*env;
      else v=(Math.sin(phase)*0.82+Math.sin(phase*2)*0.16)*env;
     }break;}
   }
   double fade=Math.min(1,Math.min(i,pcm.length-1-i)/110.0);
   double out=Math.tanh(v*gain)*fade;pcm[i]=(short)Math.max(-32767,Math.min(32767,out*30000));
  }
  return pcm;
 }
 // Continuous engine loop while racing (v4.7): a SoundPool stream
 // looping the bundled engine sound; playback rate + volume follow
 // speed/throttle so it roars harder as speed climbs. No custom
 // thread, no hand-managed AudioTrack. Called every frame; it only
 // starts the stream once and adjusts it a few times a second.
 void startEngineSound(){
  // v10.4: called every frame — throttle BEFORE any prefs reads
  long nowMs0=System.currentTimeMillis();
  if(engineStreamId!=0&&nowMs0-engineLastAdjustMs<90)return;
  if(!"racing".equals(screen)||!rRunning||rPaused||rOver
   ||!activityResumed||!unlocked||!sp().getBoolean("sound",true)
   ||effectVolume()==0){if(engineStreamId!=0)stopEngineSound();return;}
  long now=System.currentTimeMillis();
  try{
   double kmh=raceKmh();
   double spd=Math.min(1,Math.max(0,kmh/240.0));
   float vol=(float)((0.30+0.55*spd+(rThrottle>0?0.08:0))*(effectVolume()/100.0));
   // pitch follows actual road speed; throttle adds a small lift
   int vt2=cachedVehType>=0?cachedVehType:garageTypeIdx();
   float vehPitch=GARAGE_TYPE_CAT[vt2]==1?1.25f:GARAGE_TYPE_CAT[vt2]==2?0.72f:vt2==3?1.12f:1f;
   float rate=(float)((0.66+0.78*spd+(rThrottle>0?0.09:rThrottle<0?-0.07:0))*vehPitch);
   if(engineStreamId!=0){
    if(now-engineLastAdjustMs>=90){engineLastAdjustMs=now;
     premiumPool.setVolume(engineStreamId,vol,vol);
     premiumPool.setRate(engineStreamId,Math.max(0.55f,Math.min(1.65f,rate)));}
    return;}
   if(now-engineLastTryMs<450)return;engineLastTryMs=now;
   int id=premiumSoundId("engine_loop.wav");
   if(id==0||!premiumLoaded.contains(id))return; // retry next frames
   engineStreamId=premiumPool.play(id,vol,vol,2,-1,
    Math.max(0.55f,Math.min(1.65f,rate)));
   engineLastAdjustMs=now;
  }catch(Throwable e){engineStreamId=0;}}
 void stopEngineSound(){
  int stream=engineStreamId;engineStreamId=0;
  try{if(stream!=0&&premiumPool!=null)premiumPool.stop(stream);}
  catch(Throwable ignored){}}
 void playEffectFile(File f){if(!isGameScreen())return;try{if(effectPlayer!=null){effectPlayer.release();effectPlayer=null;}
   effectPlayer=new MediaPlayer();effectPlayer.setAudioAttributes(new AudioAttributes.Builder()
    .setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
   effectPlayer.setDataSource(f.getAbsolutePath());float v=effectVolume()/100f;effectPlayer.setVolume(v,v);
   effectPlayer.setOnCompletionListener(mp->{try{mp.release();}catch(Exception ignored){}if(effectPlayer==mp)effectPlayer=null;});
   effectPlayer.prepare();effectPlayer.start();}catch(Exception e){toast(t("Custom Sound বাজানো যায়নি","Could not play custom sound"));}}
 // Built-in background loops are synthesised on-device (no bundled audio files).
 File builtInSongFile(String style){return new File(getFilesDir(),"builtin_v68_"+style+".wav");}
 boolean ensureBuiltInSong(String style){File f=builtInSongFile(style);
  // v4.6: copy the bundled loop ONCE. The old code re-copied the
  // 4.2MB asset on the UI thread on every scaffold() (every game
  // entry) and, because lastModified changed, rebuilt the
  // MediaPlayer every time too.
  if(f.exists()&&f.length()>500000)return true;
  // v3.5: richer bundled 24s stereo loops replace on-device synth
  try(InputStream in=getAssets().open("sounds/music_"+style+".wav");
      OutputStream out=new FileOutputStream(f)){
   byte[] buf=new byte[16384];int n;while((n=in.read(buf))>0)out.write(buf,0,n);
   return f.length()>1000;
  }catch(Exception ignored){}
  if(f.exists()&&f.length()>1000)return true;
  try{int rate=22050,secs=8,n=rate*secs;byte[] pcm=new byte[n*2];
   double[][] notes="arcade".equals(style)?new double[][]{{523,659,784,1047},{587,740,880,1175}}
    :"focus".equals(style)?new double[][]{{220,262,330,392},{196,247,294,370}}
    :new double[][]{{262,330,392,523},{294,370,440,587}};
   for(int i=0;i<n;i++){double time=(double)i/rate;int bar=(int)(time/2)%2;int step=(int)(time*2)%4;
    double freq=notes[bar][step];double env=Math.min(1,(time%0.5)*8)*Math.exp(-(time%0.5)*2.2);
    double v=Math.sin(2*Math.PI*freq*time)*0.55+Math.sin(2*Math.PI*freq*2*time)*0.16
     +Math.sin(2*Math.PI*(freq/2)*time)*0.22;short sample=(short)(v*env*9000);
    pcm[i*2]=(byte)(sample&0xff);pcm[i*2+1]=(byte)((sample>>8)&0xff);}
   try(OutputStream out=new FileOutputStream(f)){writeWavHeader(out,rate,pcm.length);out.write(pcm);}return true;
  }catch(Exception e){return false;}}
 void writeWavHeader(OutputStream out,int rate,int dataLen)throws Exception{
  out.write("RIFF".getBytes("UTF-8"));writeIntLE(out,36+dataLen);out.write("WAVEfmt ".getBytes("UTF-8"));
  writeIntLE(out,16);writeShortLE(out,1);writeShortLE(out,1);writeIntLE(out,rate);writeIntLE(out,rate*2);
  writeShortLE(out,2);writeShortLE(out,16);out.write("data".getBytes("UTF-8"));writeIntLE(out,dataLen);}
 void writeIntLE(OutputStream o,int v)throws Exception{o.write(v&0xff);o.write((v>>8)&0xff);o.write((v>>16)&0xff);o.write((v>>24)&0xff);}
 void writeShortLE(OutputStream o,int v)throws Exception{o.write(v&0xff);o.write((v>>8)&0xff);}
 void stopBackgroundSong(){try{if(bgPlayer!=null){bgPlayer.stop();bgPlayer.release();}}catch(Exception ignored){}bgPlayer=null;bgLoadedKey="";}
 void applyMusicVolume(){try{if(bgPlayer!=null){float v=musicVolume()/100f;bgPlayer.setVolume(v,v);}}catch(Exception ignored){}}
 void advancePlaylist(boolean fromCompletion){
  JSONArray tracks=playlistTracks();if(tracks.length()==0)return;
  int cur=playlistIndex(tracks),next=cur;
  String repeat=sp().getString("custom_playlist_repeat","all");
  if(sp().getBoolean("custom_playlist_shuffle",false)&&tracks.length()>1){
   do{next=(int)(Math.random()*tracks.length());}while(next==cur);}
  else if(cur+1<tracks.length())next=cur+1;
  else if("all".equals(repeat))next=0;
  else {sp().edit().putInt("custom_playlist_index",0).apply();stopBackgroundSong();return;}
  sp().edit().putInt("custom_playlist_index",next).apply();
  stopBackgroundSong();if(isGameScreen())startBackgroundSong();}
 void startBackgroundSong(){String mode=sp().getString("bg_music","off");
  if(!unlocked||!isGameScreen()){pauseBackgroundSong();return;}
  if("off".equals(mode)||musicVolume()==0){stopBackgroundSong();return;}
  File f;String key;boolean loop;
  if("custom".equals(mode)){
   JSONArray tracks=playlistTracks();if(tracks.length()==0)return;
   JSONObject track=tracks.optJSONObject(playlistIndex(tracks));if(track==null)return;
   f=playlistFile(track);if(!f.exists()){advancePlaylist(false);return;}
   key="custom:"+track.optString("id",track.optString("file"))+":"+f.length()+":"+f.lastModified();
   String repeat=sp().getString("custom_playlist_repeat","all");
   loop="one".equals(repeat)||(tracks.length()==1&&"all".equals(repeat));}
  else{
   if(!ensureBuiltInSong(mode))return;
   f=builtInSongFile(mode);key=mode+":"+f.length()+":"+f.lastModified();loop=true;}
  try{if(bgPlayer!=null&&key.equals(bgLoadedKey)){applyMusicVolume();
     try{bgPlayer.setLooping(loop);}catch(Exception ignored){}
     if(!bgPlayer.isPlaying())bgPlayer.start();return;}
   stopBackgroundSong();bgPlayer=new MediaPlayer();
   bgPlayer.setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME)
    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build());
   bgPlayer.setDataSource(f.getAbsolutePath());bgPlayer.setLooping(loop);
   float v=musicVolume()/100f;bgPlayer.setVolume(v,v);
   final MediaPlayer player=bgPlayer;final String loadedKey=key;
   bgPlayer.setOnCompletionListener(mp->{if(bgPlayer!=player||!loadedKey.equals(bgLoadedKey))return;
    if("custom".equals(sp().getString("bg_music","")))advancePlaylist(true);});
   bgPlayer.setOnErrorListener((mp,what,extra)->{
    if(bgPlayer==player&&"custom".equals(sp().getString("bg_music",""))){
     JSONArray tracks=playlistTracks();bgFailCount++;
     if(bgFailCount<Math.max(1,tracks.length())){advancePlaylist(false);return true;}}
    stopBackgroundSong();return true;});
   bgPlayer.prepare();bgPlayer.start();bgLoadedKey=key;bgFailCount=0;
  }catch(Exception e){
   if("custom".equals(mode)){JSONArray tracks=playlistTracks();bgFailCount++;
    stopBackgroundSong();
    if(bgFailCount<Math.max(1,tracks.length())){advancePlaylist(false);return;}}
   stopBackgroundSong();toast(t("Background Song বাজানো যায়নি","Could not play background song"));}}
 void pauseBackgroundSong(){try{if(bgPlayer!=null&&bgPlayer.isPlaying())bgPlayer.pause();}catch(Exception ignored){}}
 // Leaving a game (or the app) cuts any effect still playing, so no game
 // sound spills onto Home/Settings/etc.
 void stopGameSounds(){stopEngineSound();try{if(premiumPool!=null)premiumPool.autoPause();}catch(Exception ignored){}try{if(effectPlayer!=null){effectPlayer.stop();effectPlayer.release();}}catch(Exception ignored){}
  effectPlayer=null;
  // Silence only — each synth track is stopped/released by its own
  // scheduled cleanup; releasing here could race its write().
  synchronized(activeTracks){for(AudioTrack tr:new ArrayList<>(activeTracks)){
   try{tr.setVolume(0f);}catch(Throwable ignored){}}}}
 void vibrate(long ms){if(!sp().getBoolean("vibration",true))return;if(isGameScreen()&&!sp().getBoolean("event_vibration",true))return;try{Vibrator v=(Vibrator)getSystemService(VIBRATOR_SERVICE);
  if(v!=null)v.vibrate(VibrationEffect.createOneShot(ms,VibrationEffect.DEFAULT_AMPLITUDE));}catch(Exception ignored){}}
 // Non-game feedback is vibration only — never a click/success/error sound.
 void feedback(boolean good){vibrate(good?35:90);}
 void feedbackEvent(String event,boolean good){playGameSound(event);vibrate(good?35:90);}
 EditText input(String hint,boolean password,boolean numeric){EditText e=new EditText(this);e.setHint(hint);e.setHintTextColor(MUTED);e.setTextColor(TEXT);
  setTextDp(e,16);e.setBackground(modernGrad(CARD2,CARD,18,1,LINE));e.setPadding(dp(13),dp(11),dp(13),dp(11));e.setSingleLine(!hint.contains("\n"));
  if(password)e.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
  else if(numeric)e.setInputType(InputType.TYPE_CLASS_NUMBER);
  else e.setInputType(InputType.TYPE_CLASS_TEXT);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(8));e.setLayoutParams(p);return e;}
 Switch switchRow(LinearLayout parent,String title,String sub,boolean val,java.util.function.Consumer<Boolean> cb){
  LinearLayout r=row();LinearLayout texts=col();texts.setLayoutParams(weight());
  TextView titleTv=tv(title,14,TEXT,true);titleTv.setSingleLine(false);texts.addView(titleTv);
  if(sub!=null&&!sub.isEmpty()){TextView subTv=tv(sub,11.5f,MUTED);subTv.setSingleLine(false);texts.addView(subTv);}
  Switch sw=new Switch(this);sw.setSoundEffectsEnabled(false);sw.setChecked(val);sw.setOnCheckedChangeListener((b,checked)->cb.accept(checked));
  r.setPadding(0,dp(2),0,dp(2));r.addView(texts);r.addView(sw);
  r.setClickable(true);r.setOnClickListener(v->sw.setChecked(!sw.isChecked()));
  parent.addView(r);addGap(parent,3);return sw;}
 LinearLayout menuRow(LinearLayout parent,String icon,String title,String sub,Runnable act){
  LinearLayout r=row();r.setBackground(ripple(modernGrad(blend(CARD,0xFFFFFFFF,0.04f),CARD,16,1,LINE),blend(ACCENT,0x00000000,0.5f)));r.setElevation(dp(2));r.setPadding(dp(9),dp(6),dp(9),dp(6));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(6));r.setLayoutParams(p);
  r.addView(iconTile(icon,38,19,0xFF8A6508));
  LinearLayout texts=col();texts.setLayoutParams(weight());texts.setPadding(dp(8),0,dp(4),0);
  TextView titleTv=tv(title,14,TEXT,true);titleTv.setSingleLine(false);titleTv.setEllipsize(null);texts.addView(titleTv);
  TextView subTv=tv(sub==null?"":sub,11.5f,MUTED);subTv.setSingleLine(false);subTv.setEllipsize(null);
  if(sub!=null&&!sub.isEmpty())texts.addView(subTv);r.setTag(subTv);
  r.addView(texts);TextView chev=tv("›",20,MUTED,true);chev.setContentDescription(null);r.addView(chev);
  // The whole row must receive the tap. Children are labels only; without this,
  // some devices/large text settings can leave the row looking unresponsive.
  for(int i=0;i<r.getChildCount();i++){View child=r.getChildAt(i);child.setClickable(false);child.setFocusable(false);}
  texts.setClickable(false);texts.setFocusable(false);
  r.setClickable(true);r.setFocusable(true);r.setContentDescription(title);
  r.setOnClickListener(v->{feedback(true);act.run();});parent.addView(r);return r;}
 TextView section(LinearLayout parent,String s){LinearLayout r=row();View bar=new View(this);bar.setBackground(bg(ACCENT,999,0,0));bar.setLayoutParams(new LinearLayout.LayoutParams(dp(4),dp(17)));r.addView(bar);
  TextView v=tv(s,15,TEXT,true);v.setSingleLine(false);v.setEllipsize(null);v.setPadding(dp(7),dp(4),0,dp(4));r.addView(v);parent.addView(r);return v;}
 void silenceClickSounds(View v){if(v==null)return;v.setSoundEffectsEnabled(false);
  if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;
   for(int i=0;i<g.getChildCount();i++)silenceClickSounds(g.getChildAt(i));}}
 void pauseGamesForDialog(){
  if(dialogPauseStartMs==0)dialogPauseStartMs=System.currentTimeMillis();
  if("tictactoe".equals(screen)&&!tttOver&&!tttAwaitStart&&tttDeadlineMs>0){
   dialogPausedTtt=true;tttPauseLeftMs=Math.max(0,tttDeadlineMs-System.currentTimeMillis());
   handler.removeCallbacks(tttTimerTick);}
  if("quiz".equals(screen)&&!qAnswered&&!qPaused&&qIdx<qRound.size()){qPaused=true;dialogPausedQuiz=true;qPauseLeftMs=Math.max(0,qDeadlineMs-System.currentTimeMillis());handler.removeCallbacks(quizTick);}
  if(sRunning&&!sPaused&&!sOver){sPaused=true;dialogPausedSnake=true;handler.removeCallbacks(snakeTick);refreshSnakeToggle();if(snakeBoard!=null)snakeBoard.invalidate();}
  if(rRunning&&!rPaused&&!rOver){rPaused=true;clearRaceControls();dialogPausedRacing=true;handler.removeCallbacks(racingTick);stopEngineSound();refreshRacingToggle();if(racingBoard!=null)racingBoard.invalidate();}
  pauseBackgroundSong();}
 void resumeGamesAfterDialog(){
  if(!activeDialogs.isEmpty())return; // stacked dialogs: stay paused
  long pausedFor=dialogPauseStartMs>0?System.currentTimeMillis()-dialogPauseStartMs:0;
  dialogPauseStartMs=0;
  if(pausedFor>0){ // shift wall-clock deadlines so nothing expires in pause
   if(sItemUntilMs>0)sItemUntilMs+=pausedFor;
   if(sItemNextMs>0)sItemNextMs+=pausedFor;
   if(sZoneUntilMs>0)sZoneUntilMs+=pausedFor;
   if(sZoneNextMs>0)sZoneNextMs+=pausedFor;
   if(sFreezeUntilMs>0)sFreezeUntilMs+=pausedFor;
   if(sDoubleUntilMs>0)sDoubleUntilMs+=pausedFor;
   if(sMagnetActiveUntilMs>0)sMagnetActiveUntilMs+=pausedFor;
   if(sLifeGraceUntilMs>0)sLifeGraceUntilMs+=pausedFor;
   if(sLastEatMs>0)sLastEatMs+=pausedFor;
   if(sCoinCellUntilMs>0)sCoinCellUntilMs+=pausedFor;
   if(sPredatorUntilMs>0)sPredatorUntilMs+=pausedFor;
   if(sPredatorCoolUntilMs>0)sPredatorCoolUntilMs+=pausedFor;
   if(sTreasureUntilMs>0)sTreasureUntilMs+=pausedFor;
   if(sRivalUntilMs>0)sRivalUntilMs+=pausedFor;
   if(sBossUntilMs>0)sBossUntilMs+=pausedFor;
   if(sEventCoolUntilMs>0)sEventCoolUntilMs+=pausedFor;}
  if(dialogPausedTtt){dialogPausedTtt=false;
   if("tictactoe".equals(screen)&&unlocked&&!tttOver&&!tttAwaitStart){
    tttDeadlineMs=System.currentTimeMillis()+tttPauseLeftMs;
    handler.removeCallbacks(tttTimerTick);handler.postDelayed(tttTimerTick,500);}}
  if(dialogPausedQuiz){dialogPausedQuiz=false;if("quiz".equals(screen)&&unlocked){qPaused=false;qDeadlineMs=System.currentTimeMillis()+qPauseLeftMs;handler.removeCallbacks(quizTick);handler.postDelayed(quizTick,250);}}
  if(dialogPausedSnake){dialogPausedSnake=false;if("snake".equals(screen)&&unlocked&&sRunning&&!sOver){sPaused=false;scheduleSnakeAmbientSounds(false);refreshSnakeToggle();handler.removeCallbacks(snakeTick);handler.postDelayed(snakeTick,snakeIntervalMs());if(snakeBoard!=null)snakeBoard.invalidate();}}
  if(dialogPausedRacing){dialogPausedRacing=false;if("racing".equals(screen)&&unlocked&&rRunning&&!rOver){rPaused=false;refreshRacingToggle();handler.removeCallbacks(racingTick);handler.postDelayed(racingTick,16);startEngineSound();if(racingBoard!=null)racingBoard.invalidate();}}
  if(unlocked&&isGameScreen()&&activeDialogs.isEmpty())startBackgroundSong();}
 void registerDialog(Dialog d){activeDialogs.add(d);dialogShowing=true;pauseGamesForDialog();
  d.setOnDismissListener(dlg->{activeDialogs.remove(d);dialogShowing=!activeDialogs.isEmpty();resumeGamesAfterDialog();
   // An update found while another popup was up must still appear
   // right after it closes (updatePopupShown stops self-retrigger).
   handler.postDelayed(()->maybeUpdatePopup(),350);});}
 void dismissAllDialogs(){for(Dialog d:new ArrayList<>(activeDialogs)){try{d.dismiss();}catch(Exception ignored){}}activeDialogs.clear();dialogShowing=false;
  dialogPausedQuiz=dialogPausedSnake=dialogPausedRacing=dialogPausedTtt=false;
  dialogPauseStartMs=0;}

 // ---------- Premium dialog design (every popup in the app) ----------
 // One professional shell for Continue/New Game, Options, Mode sheet,
 // Gold, confirm, game-over, update download, etc.: emerald gradient card
 // (cream in Light), gold border, rounded corners, gold divider, big
 // full-width buttons. No plain flat/system-looking dialogs anywhere.
 GradientDrawable premiumCardBg(){
  if(lightMode())return grad3(0xFFFFFFFF,0xFFFFFBEB,0xFFF1F7E8,26,2,0xFFB8860B);
  return grad3(0xFF0B4229,0xFF07301E,0xFF041A10,26,2,0xFFFFD700);}
 TextView dialogMessage(String msg){
  TextView m=tv(msg,14.5f,TEXT);m.setGravity(Gravity.CENTER);m.setLineSpacing(dp(2),1.12f);return m;}
 Button dialogButton(String label,int kind){ // 0 primary gold, 1 outlined, 2 small cancel
  Button b=btn(label,kind==0);
  b.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(kind==2?40:50)));
  ((LinearLayout.LayoutParams)b.getLayoutParams()).setMargins(0,dp(8),0,0);
  compactBtn(b,kind==2?40:50,kind==2?13.5f:15.5f);
  b.setSingleLine(false);b.setEllipsize(null);
  if(kind==2){b.setBackground(ripple(bg(0x00000000,14,0,0),blend(ACCENT,0x00000000,0.5f)));
   b.setTextColor(MUTED);b.setElevation(0);}
  return b;}
 /** Shows a premium popup and returns it. labels/kinds/actions may be
     null (content carries its own buttons). Button tap dismisses first,
     then runs its action (same order the old AlertDialogs used). */
 boolean suppressNextDialogX=false;Runnable nextDialogCancelAction=null;
 float nextDialogContentFraction=0.38f;
 Dialog premiumDialog(String title,String subtitle,View content,
   String[] labels,int[] kinds,Runnable[] actions,boolean cancelable){
  // Back / tap-outside on a sub-dialog returns to where it was
  // opened from (e.g. Pause), not straight back into the game.
  final Runnable cancelAction=nextDialogCancelAction;
  nextDialogCancelAction=null;
  if(isFinishing()||isDestroyed())return null; // never BadToken-crash
  palette();
  boolean landDlg=getResources().getDisplayMetrics().widthPixels
   >getResources().getDisplayMetrics().heightPixels;
  LinearLayout card=col();card.setBackground(premiumCardBg());card.setElevation(dp(18));
  card.setPadding(dp(landDlg?14:20),dp(landDlg?8:14),dp(landDlg?14:20),dp(landDlg?8:14));
  if(title!=null&&!title.isEmpty()){
   TextView tt=tv(title,landDlg?16:19,TEXT,true);tt.setGravity(Gravity.CENTER);
   tt.setSingleLine(false);card.addView(tt);}
  if(subtitle!=null&&!subtitle.isEmpty()){
   TextView st=tv(subtitle,13.5f,lightMode()?0xFF8A5A00:0xFFFFD54A,true);
   st.setGravity(Gravity.CENTER);st.setSingleLine(false);
   st.setPadding(0,dp(3),0,0);card.addView(st);}
  View divider=new View(this);
  divider.setBackground(modernGrad(0x00FFD700,0xFFFFD700,999,0,0));
  LinearLayout.LayoutParams dlp=new LinearLayout.LayoutParams(-1,dp(2));
  dlp.setMargins(dp(28),dp(landDlg?6:12),dp(28),dp(landDlg?6:12));divider.setLayoutParams(dlp);
  card.addView(divider);
  if(content!=null){
   float frac=Math.max(0.20f,Math.min(0.82f,nextDialogContentFraction));
   nextDialogContentFraction=0.38f;
   if(landDlg){int nb=labels==null?0:labels.length;
    frac=Math.min(frac,nb>=3?0.36f:nb==2?0.48f:0.62f);}
   final float fracF=frac;
   ScrollView sc=new ScrollView(this){
    protected void onMeasure(int w,int h){
     int cap=(int)(getResources().getDisplayMetrics().heightPixels*fracF);
     super.onMeasure(w,MeasureSpec.makeMeasureSpec(cap,MeasureSpec.AT_MOST));}};
   // Visible scrollbar only when content can actually overflow, so a
   // cut-off list never looks complete (pause-menu bug report).
   sc.setVerticalScrollBarEnabled(true); // always hint scrollable content
   sc.setScrollbarFadingEnabled(true);
   sc.addView(content);card.addView(sc);}
  Dialog d=new Dialog(this,dlgTheme());d.setContentView(card);
  d.setCancelable(cancelable);d.setCanceledOnTouchOutside(cancelable);
  if(cancelAction!=null)d.setOnCancelListener(dlg->cancelAction.run());
  boolean hideX=suppressNextDialogX;suppressNextDialogX=false;
  if(cancelable&&!hideX){ // explicit ✕ so the popup can always be closed
   Button x=btn("✕",false);x.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(40)));
   ((LinearLayout.LayoutParams)x.getLayoutParams()).setMargins(0,dp(8),0,0);
   compactBtn(x,40,14);x.setContentDescription(t("বন্ধ করুন","Close"));
   x.setOnClickListener(v->d.dismiss());card.addView(x);}
  if(labels!=null){
   if(labels.length>2){ // 2-column grid: all buttons visible, no cut-off
    for(int i=0;i<labels.length;i+=2){LinearLayout brow=row();
     for(int j=i;j<Math.min(i+2,labels.length);j++){final int idx=j;
      Button b=dialogButton(labels[idx],kinds!=null&&idx<kinds.length?kinds[idx]:1);
      b.setLayoutParams(new LinearLayout.LayoutParams(0,dp(landDlg?44:50),1f));
      ((LinearLayout.LayoutParams)b.getLayoutParams()).setMargins(
       j>i?dp(6):0,dp(6),0,0);
      compactBtn(b,landDlg?44:50,13.5f);
      b.setOnClickListener(v->{d.dismiss();
       if(actions!=null&&idx<actions.length&&actions[idx]!=null)actions[idx].run();});
      brow.addView(b);}
     card.addView(brow);}}
   else for(int i=0;i<labels.length;i++){final int idx=i;
    Button b=dialogButton(labels[i],kinds!=null&&idx<kinds.length?kinds[idx]:1);
    if(landDlg){b.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(44)));
     ((LinearLayout.LayoutParams)b.getLayoutParams()).setMargins(0,dp(6),0,0);
     compactBtn(b,44,14.5f);}
    b.setOnClickListener(v->{d.dismiss();
     if(actions!=null&&idx<actions.length&&actions[idx]!=null)actions[idx].run();});
    card.addView(b);}}
  registerDialog(d);d.show();
  if(d.getWindow()!=null){
   d.getWindow().addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
   d.getWindow().setDimAmount(0.78f);
   d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
   int w=Math.min(dp(landDlg?560:420),
    (int)(getResources().getDisplayMetrics().widthPixels*0.94f));
   d.getWindow().setLayout(w,ViewGroup.LayoutParams.WRAP_CONTENT);
   silenceClickSounds(d.getWindow().getDecorView());}
  if(animOn()){card.setScaleX(0.96f);card.setScaleY(0.96f);
   card.animate().scaleX(1f).scaleY(1f).setDuration(200)
    .setInterpolator(new android.view.animation.OvershootInterpolator(1.6f)).start();}
  return d;}
 Dialog premiumDialog(String title,String msg,String[] labels,int[] kinds,
   Runnable[] actions,boolean cancelable){
  return premiumDialog(title,null,msg==null?null:dialogMessage(msg),
   labels,kinds,actions,cancelable);}

 void alert(String title,String msg){
  premiumDialog(title,msg,new String[]{t("ঠিক আছে","OK")},new int[]{0},null,true);}
 int dlgTheme(){return "light".equals(Prefs.theme(this))?R.style.DialogProLight:R.style.DialogPro;}
 void confirm(String title,String msg,Runnable yes){
  premiumDialog(title,msg,
   new String[]{t("✅ হ্যাঁ","✅ Yes"),t("না","No")},new int[]{0,1},
   new Runnable[]{yes,null},true);}
 /** One compact selector button instead of a row of mode buttons:
     tapping it opens a professional option sheet; current choice is
     checked and highlighted. Dialog pauses the game (registerDialog)
     and stays silent. Navigation (user rule): selecting a choice OR
     tapping Back returns to the FULL Options popup with every option
     again (Mode/Level/Players/First move, Restart, Sound, How to
     play, Close/Cancel) so another option can be changed right away;
     the game does not resume in between. The callback returns false
     only when it opens its own dialog instead (Gold gate / confirm),
     which then handles returning to Options itself. */
 void optionSheet(String game,String title,String[] options,int selected,
   java.util.function.IntPredicate cb){
  LinearLayout box=col();
  final Dialog[] holder=new Dialog[1];
  for(int i=0;i<options.length;i++){final int idx=i;
   Button b=btn((idx==selected?"✅ ":"")+options[i],idx==selected);
   b.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(48)));
   ((LinearLayout.LayoutParams)b.getLayoutParams()).setMargins(0,0,0,dp(7));
   compactBtn(b,48,14.5f);
   b.setContentDescription(options[i]+(idx==selected?t(" (বর্তমান)"," (current)"):""));
   b.setOnClickListener(v->{if(holder[0]!=null)holder[0].dismiss();
    if(cb.test(idx))showGameOptions(game);});
   box.addView(b);}
  suppressNextDialogX=true; // Back row below is the only close (no duplicate ✕)
  nextDialogCancelAction=()->showGameOptions(game);
  nextDialogContentFraction=0.68f;
  holder[0]=premiumDialog(title,null,box,
   new String[]{t("⬅ Back — সব Options-এ ফিরুন","⬅ Back — all Options")},
   new int[]{2},new Runnable[]{()->showGameOptions(game)},true);}
 Button selectorBtn(String label){Button b=btn(label+"    ▼",false);return b;}
 // ---- User game-screen design (all games) ----
 // Entering a game: big "গেম শুরু করুন" button in the middle of the board.
 // Right side below the HUD (position 2): one ⚙️ Options button;
 // tapping it pauses the game and opens
 // a professional panel (Mode, Restart below it, Sound, How to play).
 // No rows of buttons shrinking the board. Resume/close returns to game.
 Button bigStartBtn;TextView bigStatusTv;LinearLayout bigStartBox;
 /** Status line shown directly ABOVE the centre Start/Continue button
     (user rule): whose turn it is (Tic Tac Toe: Computer-এর চাল /
     আপনার চাল with X/O), or the paused/ready state with score/level
     in the other games. Language-aware, solid high-contrast pill in
     every mode, never overlapping the HUD or Hint button. */
 String tttTurnStatusText(){
  if(tttOver){
   String result=tttWinner==0?t("🤝 ড্র!","🤝 Draw!")
    :tttMode==1?((tttWinner==1?tttXSide:3-tttXSide)==1
      ?t("খেলোয়াড় ১ জিতেছে 🎉","Player 1 wins 🎉")
      :t("খেলোয়াড় ২ জিতেছে 🎉","Player 2 wins 🎉"))
     +(tttWinner==1?" (X)":" (O)")
    :tttWinner==tttHuman?t("🎉 আপনি জিতেছেন!","🎉 You win!")
     :t("🤖 Computer জিতেছে","🤖 Computer wins");
   String next;
   if(tttFirst==2)next=t("পরের Round-এ 🎲 Random প্রথম চাল","Next round: 🎲 random first move");
   else{int starter=tttFirst==0?1:tttFirst==1?2:((tttRound+1)%2==1?2:1);
    next=tttMode==1?(starter==1
      ?t("পরের Round-এ খেলোয়াড় ১ প্রথম চাল (X)","Next round: Player 1 first (X)")
      :t("পরের Round-এ খেলোয়াড় ২ প্রথম চাল (X)","Next round: Player 2 first (X)"))
     :starter==1?t("পরের Round-এ আপনার প্রথম চাল (X)","Next round: you move first (X)")
      :t("পরের Round-এ Computer-এর প্রথম চাল (X)","Next round: Computer moves first (X)");}
   return result+"\n"+next;}
  if(tttMoves()==0){
   return tttMode==1?(tttXSide==1
     ?t("খেলোয়াড় ১ প্রথম চাল দেবে (X)","Player 1 moves first (X)")
     :t("খেলোয়াড় ২ প্রথম চাল দেবে (X)","Player 2 moves first (X)"))
    :tttXSide==1?t("আপনার প্রথম চাল (X)","Your first move (X)")
     :t("Computer-এর প্রথম চাল (X)","Computer's first move (X)");}
  if(tttMode==1){int side=tttTurn==1?tttXSide:3-tttXSide;
   return (side==1?t("খেলোয়াড় ১-এর চাল","Player 1's turn")
     :t("খেলোয়াড় ২-এর চাল","Player 2's turn"))
    +(tttTurn==1?" (X)":" (O)");}
  return tttTurn==tttHuman
   ?t("আপনার চাল (","Your turn (")+(tttHuman==1?"X":"O")+")"
   :t("Computer-এর চাল (","Computer's turn (")+(tttHuman==1?"O":"X")+")";}
 String bigStartStatusText(){
  switch(screen){
   case "snake":
    if(sOver)return t("🏁 খেলা শেষ • স্কোর: ","🏁 Game over • Score: ")+num(sScore)
     +" • "+t("সেরা: ","Best: ")+num(Math.max(sScore,sp().getInt("best_snake",0)));
    if(sRunning&&sPaused)return t("⏸ থামানো আছে • স্কোর: ","⏸ Paused • Score: ")+num(sScore)
     +" • "+t("লম্বা: ","Length: ")+num(snake.size());
    return t("🐍 প্রস্তুত? সাপকে খাবারের দিকে নিন","🐍 Ready? Steer the snake to the food");
   case "tictactoe":return tttTurnStatusText();
   case "racing":
    if(rOver)return (rFuel<=0?fuelIcon()+" "+fuelName()+t(" শেষ! খেলা শেষ • স্কোর: "," empty! Game over • Score: ")
     :t("💥 Crash! খেলা শেষ • স্কোর: ","💥 Crash! Game over • Score: "))+num(rScore)
     +" • "+t("সেরা: ","Best: ")+num(Math.max(rScore,sp().getInt("best_racing",0)));
    if(rRunning&&rPaused)return t("⏸ থামানো আছে • স্কোর: ","⏸ Paused • Score: ")+num(rScore)
     +" • "+t("দূরত্ব: ","Distance: ")+num((int)rDistance)+t(" মিটার"," m")
     +" • 🪙 "+num(rCoins)+" • "+fuelIcon()+" "+num(Math.round(rFuel))+"%";
    return t("🏎️ প্রস্তুত? Traffic এড়িয়ে Coin ও ","🏎️ Ready? Dodge traffic, grab coins & ")+fuelIcon()+" "+fuelName()+t(" নিন","");
   default:return "";}}
 FrameLayout wrapBigStart(View board,String label,Runnable act){
  FrameLayout f=new FrameLayout(this);
  board.setLayoutParams(new FrameLayout.LayoutParams(-1,-1));
  f.addView(board);
  bigStartBox=col();bigStartBox.setGravity(Gravity.CENTER_HORIZONTAL);
  // CRITICAL (v2.6 bug): the board frame has elevation 12dp. When the
  // status+Start button moved inside this box (elevation 0), Android
  // sorted the board ABOVE the overlay for drawing AND touch, so the
  // Start/Continue button could never be tapped in Tic Tac Toe /
  // Puzzle (board taps were swallowed by the paused state). The box
  // itself must sit above the board; its non-button area stays
  // non-clickable so taps there still fall through to the board.
  bigStartBox.setElevation(dp(20));bigStartBox.setClickable(false);
  bigStatusTv=tv(bigStartStatusText(),16,hudText(),true);
  bigStatusTv.setGravity(Gravity.CENTER);bigStatusTv.setSingleLine(false);
  bigStatusTv.setPadding(dp(16),dp(9),dp(16),dp(9));
  bigStatusTv.setBackground(hudDrawable(18));bigStatusTv.setElevation(dp(15));
  LinearLayout.LayoutParams sp2=new LinearLayout.LayoutParams(-1,-2);
  sp2.setMargins(0,0,0,dp(10));bigStatusTv.setLayoutParams(sp2);
  bigStartBox.addView(bigStatusTv);
  bigStartBtn=btn(label,true);
  LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(248),dp(64));
  bp.gravity=Gravity.CENTER_HORIZONTAL;
  bigStartBtn.setLayoutParams(bp);compactBtn(bigStartBtn,64,19);
  bigStartBtn.setElevation(dp(16));
  bigStartBtn.setContentDescription(label);
  bigStartBtn.setOnClickListener(v->act.run());
  bigStartBox.addView(bigStartBtn);
  FrameLayout.LayoutParams boxLp=new FrameLayout.LayoutParams(dp(304),-2,Gravity.CENTER);
  bigStartBox.setLayoutParams(boxLp);
  f.addView(bigStartBox);bigStartBox.bringToFront();return f;}
 void setBigStart(String label,boolean visible){
  if(bigStartBtn==null)return;bigStartBtn.setText(label);
  String status=bigStartStatusText();
  if(bigStatusTv!=null){bigStatusTv.setText(status);
   bigStatusTv.setVisibility(visible&&!status.isEmpty()?View.VISIBLE:View.GONE);}
  bigStartBtn.setContentDescription(status.isEmpty()?label:status+". "+label);
  bigStartBtn.setVisibility(visible?View.VISIBLE:View.GONE);
  if(bigStartBox!=null)bigStartBox.setVisibility(visible?View.VISIBLE:View.GONE);}
 void refreshRacingToggle(){
  setBigStart(rOver?t("↻ আবার খেলুন","↻ Play Again")
   :rPaused?t("▶ চালিয়ে যান","▶ Resume"):t("▶ গেম শুরু করুন","▶ Start Game"),
   !rRunning||rPaused||rOver);}
 void refreshTttToggle(){
  setBigStart(tttOver?t("▶ পরের Round","▶ Next Round")
   :tttAwaitStart&&tttMoves()>0?t("▶ চালিয়ে যান","▶ Resume")
    :t("▶ গেম শুরু করুন","▶ Start Game"),
   tttAwaitStart||tttOver);}
 /** Separate Hint button directly below the Options button (which
     sits at the board's top-right, below the HUD): compact overlay,
     board stays maximum, no HUD overlap. Tap = visual clue at once,
     never inside the pause panel. Free shows remaining count,
     Premium/Gold shows ∞ unlimited. */
 Button addHintOverlay(FrameLayout f,String game,Runnable act){
  Button b=btn(hintShortLabel(game),false);
  FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(dp(66),dp(36),Gravity.TOP|Gravity.END);
  lp.setMargins(0,dp(60),dp(6),0);b.setLayoutParams(lp);compactBtn(b,36,13); // below pause icon
  b.setElevation(dp(21)); // above board (12) and Start overlay box (20)
  b.setContentDescription(hintUnlimited(game)
   ?t("Hint — Premium Unlimited ∞, board-এ clue দেখাবে","Hint — Premium unlimited, clue shows in board")
   :t("Hint — আজ বাকি ","Hint — left today ")+num(hintRemaining(game))+"/"+num(freeHintLimit(game)));
  b.setOnClickListener(v->act.run());f.addView(b);return b;}
 Button optionsBtn(String game){
  // Game-style pause icon only (no text label): tap pauses the game
  // and opens Resume + Options, like a game pause menu.
  Button b=btn("❚❚",false);
  compactBtn(b,48,20);b.setPadding(0,0,0,dp(2));
  b.setTextColor(0xFFFFF3C4);
  b.setBackground(ripple(modernGrad(0xE61B2430,0xE605090F,999,2,0xFFFFD700),
   0x66FFD700));
  b.setContentDescription(t("Pause — খেলা থামিয়ে Resume ও Options দেখুন",
   "Pause — pause the game and show Resume and Options"));
  b.setOnClickListener(v->showGameOptions(game));return b;}
 /** ⏸ Pause/Options icon lives on the game interface itself — right side,
     directly below the HUD (marked position 2), NOT in the top/title
     bar. Compact overlay on the board's top-right corner so the
     board keeps its full size; Hint (Tic Tac Toe) sits
     directly below it. */
 Button addOptionsOverlay(FrameLayout f,String game){
  Button b=optionsBtn(game);
  FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(dp(48),dp(48),
   Gravity.TOP|Gravity.END);
  lp.setMargins(0,dp(6),dp(6),0);b.setLayoutParams(lp);
  b.setElevation(dp(22)); // above board (12) and Start overlay box (20)
  f.addView(b);return b;}
 // ---------- Professional pause menu (game-developer style) ----------
 // Icon tile + small label + bold value + chevron pill rows, a big
 // gradient Resume row, and (Car Racing) an inline 3-way Control
 // selector. Row height shrinks on short screens and the dialog
 // content cap is sized to the rows, so EVERY option is visible at
 // once — nothing is cut off below the fold.
 int pauseRowH=52;
 LinearLayout pauseRow(LinearLayout box,Dialog d,String icon,String label,
   String value,String right,boolean primary,Runnable act){
  LinearLayout r=row();
  r.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(pauseRowH)));
  ((LinearLayout.LayoutParams)r.getLayoutParams()).setMargins(0,0,0,dp(6));
  r.setPadding(dp(8),dp(5),dp(10),dp(5));
  Drawable base=primary
   ?grad3(0xFF10B981,0xFF047857,0xFF064E3B,17,2,0xFFFFD700)
   :modernGrad(lightMode()?0xFFFFFFFF:0xFF0B2E20,
     lightMode()?0xFFF1F7E8:0xFF051A10,17,1,
     lightMode()?0xFFB9CBA8:0xFF1E6B4A);
  r.setBackground(ripple(base,primary?0x66FFFFFF:0x55FFD700));
  r.setElevation(dp(primary?7:3));
  r.addView(iconTile(icon,Math.min(40,pauseRowH-10),19,
   primary?0xFF047857:0xFF8A6508));
  LinearLayout texts=col();texts.setLayoutParams(weight());
  texts.setPadding(dp(11),0,dp(6),0);
  TextView lab=tv(label,10.5f,primary?0xFFD1FAE5:MUTED,true);
  lab.setSingleLine(true);texts.addView(lab);
  TextView val=tv(value,primary?17f:15.5f,primary?0xFFFFFFFF:TEXT,true);
  val.setSingleLine(true);val.setEllipsize(android.text.TextUtils.TruncateAt.END);
  texts.addView(val);r.addView(texts);
  if(right!=null&&!right.isEmpty()){
   TextView pill=tv(right,12.5f,primary?0xFF064E3B:0xFFFFD54A,true);
   pill.setGravity(Gravity.CENTER);pill.setSingleLine(true);
   pill.setPadding(dp(10),dp(4),dp(10),dp(4));
   pill.setBackground(bg(primary?0xFFFFD700:(lightMode()?0xFF123524:0xFF04120B),
    999,1,primary?0xFFFFD700:0xFF8A6508));
   r.addView(pill);}
  for(int i=0;i<r.getChildCount();i++){View ch=r.getChildAt(i);
   ch.setClickable(false);ch.setFocusable(false);}
  texts.setClickable(false);texts.setFocusable(false);
  r.setClickable(true);r.setFocusable(true);
  r.setContentDescription(label+" "+value);
  r.setOnClickListener(v->{feedback(true);if(d!=null)d.dismiss();act.run();});
  box.addView(r);return r;}
 /** Car Racing Control selector inside the pause menu: Arrow / Wheel /
     Tilt as three segmented buttons. Selecting one applies it at once
     (the board behind the popup rebuilds with the new control, the
     paused run is preserved) and the highlight updates in place —
     the popup stays open so Resume is one tap away. */
 void addRaceControlRow(LinearLayout box){
  LinearLayout panel=col();
  int panelH=pauseRowH+dp(46);
  panel.setLayoutParams(new LinearLayout.LayoutParams(-1,panelH));
  ((LinearLayout.LayoutParams)panel.getLayoutParams()).setMargins(0,0,0,dp(6));
  panel.setPadding(dp(10),dp(7),dp(10),dp(9));
  panel.setBackground(modernGrad(lightMode()?0xFFFFFFFF:0xFF0B2E20,
   lightMode()?0xFFF1F7E8:0xFF051A10,17,1,
   lightMode()?0xFFB9CBA8:0xFF1E6B4A));
  panel.setElevation(dp(3));
  LinearLayout head=row();
  head.addView(iconTile("🕹️",30,16,0xFF8A6508));
  LinearLayout texts=col();texts.setLayoutParams(weight());
  texts.setPadding(dp(10),0,0,0);
  texts.addView(tv("CONTROL",10.5f,MUTED,true));
  final TextView cur=tv(raceControlNames()[rControlMode],15f,TEXT,true);
  cur.setSingleLine(true);texts.addView(cur);head.addView(texts);
  panel.addView(head);
  LinearLayout seg=row();seg.setPadding(0,dp(7),0,0);
  String[] icons={"◀ ▶","◎","📱"};
  String[] names={t("Arrow","Arrow"),t("Wheel","Wheel"),t("Tilt","Tilt")};
  final Button[] btns=new Button[3];
  final Runnable[] paint=new Runnable[1];
  paint[0]=()->{for(int i=0;i<3;i++){boolean sel=i==rControlMode;
    btns[i].setText((sel?"✅ ":"")+icons[i]+" "+names[i]);
    btns[i].setTextColor(sel?0xFF064E3B:(lightMode()?0xFF123524:0xFFFFF8E7));
    btns[i].setBackground(ripple(sel
      ?grad3(0xFFFFE27A,0xFFFFD700,0xFFF59E0B,13,2,0xFFFFF3C4)
      :bg(lightMode()?0xFFE7EFE0:0xFF04120B,13,1,
        lightMode()?0xFFB9CBA8:0xFF1E6B4A),0x55FFD700));
    btns[i].setContentDescription(raceControlNames()[i]
     +(sel?t(" (বর্তমান)"," (current)"):""));}
   cur.setText(raceControlNames()[rControlMode]);};
  for(int i=0;i<3;i++){final int idx=i;
   Button b=btn("",false);
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(42),1f);
   lp.setMargins(i==0?0:dp(5),0,0,0);b.setLayoutParams(lp);
   compactBtn(b,42,13.5f);b.setPadding(dp(2),0,dp(2),0);
   b.setOnClickListener(v->{if(idx==rControlMode)return;
    feedback(true);
    boolean wasRunning=rRunning,wasPaused=rPaused;
    setRaceControl(idx);
    showRacing(); // rebuild board controls behind the popup
    rRunning=wasRunning;rPaused=wasPaused; // preserve the paused run
    refreshRacingToggle();
    paint[0].run();});
   btns[i]=b;seg.addView(b);}
  paint[0].run();
  panel.addView(seg);box.addView(panel);}
 void pauseSection(LinearLayout box,String text){
  TextView v=tv(text,11.5f,ACCENT,true);v.setSingleLine(false);
  v.setPadding(dp(4),dp(5),dp(4),dp(2));box.addView(v);}
 void showGameOptions(String game){
  LinearLayout box=col();
  // Options is a POPUP (not a page): opening it pauses the game;
  // Close/Cancel below the options closes it and resumes unchanged.
  final Dialog[] holder=new Dialog[1];
  // Size rows to the screen so every option fits without scrolling:
  // units = row count (Control panel counts ~1.9 rows).
  float units="racing".equals(game)?13.9f:"tictactoe".equals(game)?16.5f:"memory".equals(game)?16f:14f; // +1: Exit to Setup AND Exit to Home
  float screenDp=getResources().getDisplayMetrics().heightPixels
   /getResources().getDisplayMetrics().density;
  pauseRowH=(int)Math.max(isLandscape()?34:44,Math.min(54,(screenDp*0.90f-112f)/units-6f));
  // Resume first (pause menu), then Mode, Restart, then the rest.
  // Tapping Resume just dismisses: registerDialog paused the game on
  // open and its dismiss listener resumes it unchanged.
  pauseRow(box,holderDialog(holder),"▶","RESUME",
   t("খেলায় ফিরুন","Back to game"),"▶",true,()->{});
  pauseSection(box,t("🎮 খেলার অপশন","🎮 Game options"));
  if("snake".equals(game)){
   String[] names={t("🐢 ধীর (Easy)","🐢 Slow (Easy)"),t("⚡ সাধারণ (Normal)","⚡ Normal"),t("🔥 দ্রুত (Hard)","🔥 Fast (Hard)"),t("💀 Extreme","💀 Extreme")};
   pauseRow(box,holderDialog(holder),"🎮","MODE",names[sSpeed],"▼",false,
    ()->optionSheet(game,t("🎮 Mode বাছুন","🎮 Choose Mode"),names,sSpeed,idx->{
     if(idx==3&&!hasTier(Gold.TIER_SNAKE_EXTREME)){goldGate("Snake Extreme Speed","Snake Extreme speed",Gold.TIER_SNAKE_EXTREME);return false;}
     sSpeed=idx;sp().edit().putInt("snake_speed",idx).apply();
     showSnakeKeep(sRunning&&!sPaused);return true;}));
   pauseRow(box,holderDialog(holder),"↻","RESTART",
    t("আবার শুরু","Start again"),"›",false,()->{
    if((sRunning||sScore>0)&&!sOver){
     nextDialogCancelAction=()->showGameOptions(game);
     confirm(t("আবার শুরু করবেন?","Restart?"),
     t("চলমান খেলা শেষ হবে, পাওয়া Points জমা থাকবে।","Current game ends; earned points stay collected."),
     ()->{collectPartialPoints();clearSavedGame("snake");showSnake();});}
    else{collectPartialPoints();clearSavedGame("snake");showSnake();}});
  }else if("memory".equals(game)){
   pauseRow(box,holderDialog(holder),"🎮","MODE",memoryModeNames()[memMode],"▼",false,
    ()->optionSheet(game,t("🎮 Mode বাছুন","🎮 Choose Mode"),memoryModeNames(),memMode,idx->{
     if(idx==4&&!isGold()){premiumLockGate(t("👹 Boss Mode","👹 Boss mode"));return false;}
     sp().edit().putInt("memory_mode",idx).apply();startMemoryGame();return true;}));
   pauseRow(box,holderDialog(holder),"⬛","BOARD",memoryBoardNames()[memBoard],"▼",false,
    ()->optionSheet(game,t("⬛ Board Size","⬛ Board size"),memoryBoardNames(),memBoard,idx->{
     if(idx>=2&&!isGold()){premiumLockGate(t("⬛ বড় Board","⬛ Big boards"));return false;}
     sp().edit().putInt("memory_board",idx).apply();startMemoryGame();return true;}));
   pauseRow(box,holderDialog(holder),"🎚️",t("কঠিনতা","DIFFICULTY"),
    memoryDiffNames()[memDiff],"▼",false,
    ()->optionSheet(game,t("🎚️ Difficulty","🎚️ Difficulty"),memoryDiffNames(),memDiff,idx->{
     memDiff=idx;sp().edit().putInt("memory_diff",idx).apply();return true;}));
   boolean ev=eventOn("memory");
   pauseRow(box,holderDialog(holder),"✨","EVENTS",
    ev?t("Golden/Treasure চালু","Golden/Treasure on"):t("বন্ধ","Off"),"▼",false,
    ()->optionSheet(game,t("✨ Event","✨ Events"),
     new String[]{t("বন্ধ","Off"),t("চালু","On")},ev?1:0,idx->{
      sp().edit().putBoolean("event_memory",idx==1).apply();return true;}));
   pauseRow(box,holderDialog(holder),"🎨","THEME",
    memoryThemeNames()[memoryThemeIdx()],"›",false,
    ()->{saveCurrentGame();showGarageFor("memory");});
   String[] sndPacks={t("🎵 Classic","🎵 Classic"),t("🕹️ Arcade ⭐","🕹️ Arcade ⭐"),t("🌙 Soft ⭐","🌙 Soft ⭐")};
   int sndPack=Math.max(0,Math.min(2,sp().getInt("memory_sound_pack",0)));
   pauseRow(box,holderDialog(holder),"🎵","SOUND PACK",sndPacks[sndPack],"▼",false,
    ()->optionSheet(game,t("🎵 Sound Pack","🎵 Sound pack"),sndPacks,sndPack,idx->{
     if(idx>0&&!isGold()){premiumLockGate(t("🎵 Sound Pack","🎵 Sound packs"));return false;}
     sp().edit().putInt("memory_sound_pack",idx).apply();return true;}));
   boolean seas=sp().getBoolean("memory_seasonal",true);
   int seasPick=sp().getInt("memory_seasonal_pick",-1);
   String[] seasOpts=new String[memorySeasonNames().length+2];
   seasOpts[0]=t("বন্ধ","Off");
   seasOpts[1]=t("চালু — চলতি ঋতু (Normal)","On — current season (Normal)");
   for(int i=0;i<memorySeasonNames().length;i++)
    seasOpts[i+2]=memorySeasonNames()[i]+" ⭐";
   int seasSel=!seas?0:(seasPick>=0&&isGold()?seasPick+2:1);
   pauseRow(box,holderDialog(holder),"🍂","SEASONAL BOARD",
    !seas?t("বন্ধ","Off"):seasPick>=0&&isGold()?memorySeasonNames()[seasPick]
     :t("চালু (চলতি ঋতু)","On (current season)"),"▼",false,
    ()->optionSheet(game,t("🍂 Seasonal Board","🍂 Seasonal board"),
     seasOpts,seasSel,idx->{
      if(idx>=2&&!isGold()){
       premiumLockGate(t("🍂 সব Seasonal Board","🍂 All seasonal boards"));
       return false;}
      sp().edit().putBoolean("memory_seasonal",idx>0)
       .putInt("memory_seasonal_pick",idx>=2?idx-2:-1).apply();
      showMemoryGame(false);return true;}));
   pauseRow(box,holderDialog(holder),"↻","RESTART",
    t("নতুন খেলা","New game"),"›",false,()->startMemoryGame());
   pauseRow(box,holderDialog(holder),"⚡","POWER",
    t("সব Card ১ সেকেন্ড + Timer Freeze","Peek all cards 1s + freeze timer")
     +(isGold()?"  ∞":"  "+num(Math.max(0,1-memPowerUsed))),"›",false,
    ()->memoryPower(null));
  }else if("racing".equals(game)){
   String[] names={t("😊 সহজ (Easy)","😊 Easy"),t("⚡ সাধারণ (Normal)","⚡ Normal"),
    t("🔥 কঠিন (Hard)","🔥 Hard"),t("💀 Extreme ⭐","💀 Extreme ⭐")};
   pauseRow(box,holderDialog(holder),"🎮","MODE",names[rMode],"▼",false,
    ()->optionSheet(game,t("🎮 Mode বাছুন","🎮 Choose Mode"),names,rMode,idx->{
     if(idx==3&&!hasTier(Gold.TIER_RACING_EXTREME)){
      goldGate("Car Racing Extreme Mode","Car Racing Extreme mode",Gold.TIER_RACING_EXTREME);return false;}
     rMode=idx;sp().edit().putInt("racing_mode",idx).apply();feedback(true);return true;}));
   addRaceControlRow(box);
   pauseRow(box,holderDialog(holder),"↻","RESTART",
    t("আবার শুরু","Start again"),"›",false,
    ()->{collectPartialPoints();clearSavedGame("racing");feedbackEvent("engineRev",true);startRacing();});
  }else{ // Tic Tac Toe
   String[] diffNames={t("😊 সহজ (Easy)","😊 Easy"),t("⚡ সাধারণ (Normal)","⚡ Normal"),t("🔥 কঠিন (Hard)","🔥 Hard"),t("💀 Extreme","💀 Extreme")};
   if(tttMode==0)pauseRow(box,holderDialog(holder),"🎮","MODE",diffNames[tttDiff],"▼",false,
    ()->optionSheet(game,t("🎮 Mode বাছুন","🎮 Choose Mode"),diffNames,tttDiff,idx->{
     if(tttDiff==idx)return true;tttDiff=idx;
     sp().edit().putInt("ttt_diff",idx).apply();clearSavedGame("tictactoe");
     startTttRound(true);showTicTacToeKeep();return true;}));
   String[] modeNames={t("🤖 Computer-এর বিপক্ষে","🤖 Vs Computer"),t("👥 ২ জন খেলোয়াড় (Friend)","👥 2 Players (Friend)")};
   pauseRow(box,holderDialog(holder),"👥",t("খেলোয়াড়","PLAYERS"),modeNames[tttMode],"▼",false,
    ()->optionSheet(game,t("🎮 কার বিপক্ষে?","🎮 Opponent"),modeNames,tttMode,idx->{
     if(tttMode==idx)return true;tttMode=idx;
     sp().edit().putInt("ttt_mode",idx).apply();clearSavedGame("tictactoe");
     startTttRound(true);showTicTacToeKeep();return true;}));
   String[] firstNames=tttMode==1
    ?new String[]{t("খেলোয়াড় ১","Player 1"),t("খেলোয়াড় ২","Player 2"),t("🎲 Random","🎲 Random"),t("🔄 পালা করে","🔄 Alternate")}
    :new String[]{t("আপনি","You"),"Computer",t("🎲 Random","🎲 Random"),t("🔄 পালা করে","🔄 Alternate")};
   pauseRow(box,holderDialog(holder),"🏁",t("প্রথম চাল","FIRST MOVE"),firstNames[tttFirst],"▼",false,
    ()->optionSheet(game,t("প্রথম চাল কে দেবে?","Who moves first?"),firstNames,tttFirst,idx->{
     if(tttFirst==idx)return true;tttFirst=idx;
     sp().edit().putInt("ttt_first",idx).apply();clearSavedGame("tictactoe");
     startTttRound(true);showTicTacToeKeep();return true;}));
   pauseRow(box,holderDialog(holder),"↻","RESTART",
    t("নতুন Round","New round"),"›",false,
    ()->{clearSavedGame("tictactoe");startTttRound(false);showTicTacToeKeep();});
  }
  if("racing".equals(game)){
   String[] wNames={t("☀️ দিন","☀️ Day"),t("🌧️ বৃষ্টি","🌧️ Rain"),
    t("🌙 রাত","🌙 Night"),t("⛈️ বৃষ্টি+রাত","⛈️ Rain+night")};
   pauseRow(box,holderDialog(holder),"🌦️","WEATHER",wNames[rWeather],"▼",false,
    ()->optionSheet(game,t("🌦️ আবহাওয়া","🌦️ Weather"),wNames,rWeather,idx->{
     if(idx>0&&!isGold()){premiumLockGate(wNames[idx]);return false;}
     rWeather=idx;sp().edit().putInt("racing_weather",idx).apply();return true;}));
   String[] mNames={t("🌊 সমুদ্র","🌊 Coast"),t("🏙️ শহর","🏙️ City"),
    t("🏡 গ্রাম","🏡 Village"),t("🌉 সেতু","🌉 Bridge"),t("⛰️ পাহাড়","⛰️ Hill")};
   pauseRow(box,holderDialog(holder),"🗺️","MAP",mNames[rMap],"▼",false,
    ()->optionSheet(game,t("🗺️ Map","🗺️ Map"),mNames,rMap,idx->{
     if(idx>0&&!isGold()){premiumLockGate(mNames[idx]);return false;}
     rMap=idx;sp().edit().putInt("racing_map",idx).apply();return true;}));
   pauseRow(box,holderDialog(holder),"🏁","RACE TYPE",
    rRaceMode?t("🏁 Race Mode","🏁 Race Mode"):t("🚗 সাধারণ Drive","🚗 Normal drive"),"▼",false,
    ()->optionSheet(game,t("🏁 খেলার ধরন","🏁 Race type"),
     new String[]{t("🚗 সাধারণ Drive","🚗 Normal drive"),t("🏁 Race Mode","🏁 Race Mode")},
     rRaceMode?1:0,idx->{if(idx==1&&!isGold()){
       premiumLockGate(t("🏁 Race Mode","🏁 Race Mode"));return false;}
      rRaceMode=idx==1;
      sp().edit().putBoolean("racing_race_mode",rRaceMode).apply();return true;}));
  }
  if("snake".equals(game)){
   String[] wNames={t("☀️ দিন","☀️ Day"),t("🌙 রাত","🌙 Night"),
    t("🌧️ বৃষ্টি","🌧️ Rain"),t("⛈️ রাত+বৃষ্টি","⛈️ Night+rain")};
   int curW=Math.max(0,Math.min(3,sp().getInt("snake_weather",0)));
   pauseRow(box,holderDialog(holder),"🌙","WEATHER",wNames[curW],"▼",false,
    ()->optionSheet(game,t("🌙 আবহাওয়া","🌙 Weather"),wNames,curW,idx->{
     sp().edit().putInt("snake_weather",idx).apply();
     showSnakeKeep(sRunning&&!sPaused);return true;}));
   boolean stour=sp().getBoolean("snake_tournament",false);
   pauseRow(box,holderDialog(holder),"🏆","TOURNAMENT",
    stour?t("🏆 Tournament চালু","🏆 Tournament on"):t("সাধারণ","Normal"),"▼",false,
    ()->optionSheet(game,t("🏆 Tournament","🏆 Tournament"),
     new String[]{t("সাধারণ","Normal"),t("🏆 Tournament","🏆 Tournament")},
     stour?1:0,idx->{sp().edit().putBoolean("snake_tournament",idx==1).apply();
      if(idx==1){sTourWins=sTourLosses=0;}return true;}));
  }
  if("snake".equals(game)){
   pauseRow(box,holderDialog(holder),"🗺️","MAP",snakeMapNames()[snakeMapIdx()],"▼",false,
    ()->optionSheet(game,t("🗺️ Map / Background","🗺️ Map / background"),snakeMapNames(),snakeMapIdx(),idx->{
     if(idx>0&&!isGold()){premiumLockGate(snakeMapNames()[idx]);return false;}
     sp().edit().putInt("snake_map",idx).apply();placeSnakeObstacles();
     sObstacles.removeIf(c->snake.contains(new Point(c%GRID,c/GRID))
      ||(food!=null&&c==food.y*GRID+food.x));
     if(snakeBoard!=null)snakeBoard.invalidate();return true;}));
   String[] obNames={t("নেই","None"),t("কম 🪨","Few 🪨"),t("মাঝারি 🪨🪨","Medium 🪨🪨"),t("বেশি 🪨🪨🪨","Many 🪨🪨🪨")};
   pauseRow(box,holderDialog(holder),"🪨","OBSTACLES",obNames[snakeObstacleIdx()],"▼",false,
    ()->optionSheet(game,t("🪨 Obstacle Level","🪨 Obstacle level"),obNames,snakeObstacleIdx(),idx->{
     if(idx>1&&!isGold()){premiumLockGate(t("🪨 Obstacle Level","🪨 Obstacle level"));return false;}
     sp().edit().putInt("snake_obstacles",idx).apply();placeSnakeObstacles();
     sObstacles.removeIf(c->snake.contains(new Point(c%GRID,c/GRID))
      ||(food!=null&&c==food.y*GRID+food.x));
     if(snakeBoard!=null)snakeBoard.invalidate();return true;}));
   pauseRow(box,holderDialog(holder),"🌀","WRAP WALL",
    snakeWrapOn()?t("চালু 👑","On 👑"):t("বন্ধ","Off"),"▼",false,
    ()->optionSheet(game,t("🌀 Wrap Wall","🌀 Wrap wall"),
     new String[]{t("বন্ধ","Off"),t("চালু 👑","On 👑")},snakeWrapOn()?1:0,idx->{
      if(idx==1&&!isGold()){premiumLockGate(t("🌀 Wrap Wall","🌀 Wrap wall"));return false;}
      sp().edit().putBoolean("snake_wrap",idx==1).apply();sWrap=snakeWrapOn();return true;}));
  }
  if("tictactoe".equals(game)){
   pauseRow(box,holderDialog(holder),"⬛","BOARD",
    tttSize+"×"+tttSize,"▼",false,
    ()->optionSheet(game,t("⬛ Board","⬛ Board"),
     new String[]{"3×3 — 3","4×4 — 4","5×5 — 4","6×6 — 5"},tttSize-3,idx->{
      tttSize=idx+3;sp().edit().putInt("ttt_size",tttSize).apply();
      clearSavedGame("tictactoe");startTttRound(true);showTicTacToeKeep();return true;}));
   boolean tour=sp().getBoolean("ttt_tournament",false);
   pauseRow(box,holderDialog(holder),"🏆","TOURNAMENT",
    tour?t("🏆 Tournament চালু","🏆 Tournament on"):t("সাধারণ Round","Normal rounds"),"▼",false,
    ()->optionSheet(game,t("🏆 Tournament","🏆 Tournament"),
     new String[]{t("সাধারণ Round","Normal rounds"),t("🏆 Tournament","🏆 Tournament")},
     tour?1:0,idx->{sp().edit().putBoolean("ttt_tournament",idx==1).apply();
      if(idx==1){tttTourYou=tttTourComp=tttTourDraw=0;}return true;}));
  }
  if("tictactoe".equals(game)){
   String[] timerNames={t("বন্ধ","Off"),"10s","15s","30s"};
   int timerIdx=Math.max(0,Math.min(3,sp().getInt("ttt_timer",2)));
   pauseRow(box,holderDialog(holder),"⏱️","TIMER",timerNames[timerIdx],"▼",false,
    ()->optionSheet(game,t("⏱️ Timer Mode (প্রতি চাল)","⏱️ Timer mode (per move)"),timerNames,timerIdx,idx->{
     sp().edit().putInt("ttt_timer",idx).apply();armTttTimer();
     if(tttInfoTv!=null)tttInfoTv.setText(tttInfoText());return true;}));
   String[] twNames={t("☀️ দিন","☀️ Day"),t("🌙 রাত","🌙 Night"),t("🌧️ বৃষ্টি","🌧️ Rain")};
   int twIdx=Math.max(0,Math.min(2,sp().getInt("ttt_weather",0)));
   pauseRow(box,holderDialog(holder),"🌙","WEATHER",twNames[twIdx],"▼",false,
    ()->optionSheet(game,t("🌙 আবহাওয়া","🌙 Weather"),twNames,twIdx,idx->{
     sp().edit().putInt("ttt_weather",idx).apply();
     if(tttBoard!=null)tttBoard.invalidate();return true;}));
   pauseRow(box,holderDialog(holder),"🧩","DAILY PUZZLE",
    t("আজকের Puzzle (+৫০ Coin)","Today's puzzle (+50 coins)"),"›",false,
    ()->showTttDailyPuzzle(true));
   if(tttMode==1){
    String pn1=sp().getString("ttt_p1_name","").trim();
    String pn2=sp().getString("ttt_p2_name","").trim();
    pauseRow(box,holderDialog(holder),"👥",t("খেলোয়াড়ের নাম","PLAYER NAMES"),
     (pn1.isEmpty()?t("খেলোয়াড় ১","Player 1"):pn1)+" • "
      +(pn2.isEmpty()?t("খেলোয়াড় ২","Player 2"):pn2),"›",false,()->{
      LinearLayout nb=col();
      EditText n1=input(t("খেলোয়াড় ১-এর নাম","Player 1 name"),false,false);
      n1.setText(sp().getString("ttt_p1_name",""));nb.addView(n1);addGap(nb,5);
      EditText n2=input(t("খেলোয়াড় ২-এর নাম","Player 2 name"),false,false);
      n2.setText(sp().getString("ttt_p2_name",""));nb.addView(n2);
      nextDialogContentFraction=0.42f;
      nextDialogCancelAction=()->showGameOptions(game);
      premiumDialog(t("👥 খেলোয়াড়ের নাম","👥 Player names"),
       t("Scoreboard-এ এই নাম দেখাবে","Shown on the scoreboard"),nb,
       new String[]{t("✅ Save করুন","✅ Save"),t("🔄 Scoreboard Reset","🔄 Reset scoreboard"),t("⬅ Back","⬅ Back")},
       new int[]{0,1,2},new Runnable[]{()->{sp().edit()
        .putString("ttt_p1_name",n1.getText().toString().trim())
        .putString("ttt_p2_name",n2.getText().toString().trim()).apply();
        if(tttInfoTv!=null)tttInfoTv.setText(tttInfoText());
        showGameOptions(game);},
        ()->{tttFriendP1=tttFriendP2=tttFriendDraw=0;tttFriendLoaded=true;
         saveTttFriendScore();
         if(tttInfoTv!=null)tttInfoTv.setText(tttInfoText());
         showGameOptions(game);},
        ()->showGameOptions(game)},true);});}
  }
  pauseSection(box,t("📱 Screen ও Sound","📱 Screen & sound"));
  {boolean land=sp().getBoolean("landscape_"+game,false);
   pauseRow(box,holderDialog(holder),"📱","LANDSCAPE",
    land?t("চালু আছে ✅","On ✅"):t("বন্ধ আছে","Off"),land?"ON":"OFF",false,
    ()->{sp().edit().putBoolean("landscape_"+game,!land).apply();
     applyGameOrientation(game);showGameOptions(game);});}
  boolean soundOn=sp().getBoolean("sound",true);
  pauseRow(box,holderDialog(holder),"🔊","SOUND",
   soundOn?t("চালু আছে","Sound on"):t("বন্ধ আছে","Sound off"),
   soundOn?"ON":"OFF",false,
   // Toggle, then back to the full Options list with the new state.
   ()->{sp().edit().putBoolean("sound",!soundOn).apply();feedback(true);if(soundOn)stopEngineSound();
    showGameOptions(game);});
  pauseRow(box,holderDialog(holder),"ℹ️",t("সাহায্য","HELP"),
   t("কীভাবে খেলবেন","How to play"),"›",false,()->showGameHelp(game));
  // Close/Cancel below all popup options: resume game unchanged.
  // Exit goes to this game's Setup or straight Home — never
  // straight out of the app, and Back from Setup returns to
  // wherever Setup was opened from (previous screen / Home).
  pauseRow(box,holderDialog(holder),"⚙️","SETUP",
   t("খেলা ছেড়ে Setup-এ ফিরুন","Leave game — back to Setup"),"›",false,
   ()->{collectPartialPoints();saveCurrentGame();stopTimers();
    setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
    showGameSetup(game);});
  pauseRow(box,holderDialog(holder),"🏠","HOME",
   t("খেলা ছেড়ে Home-এ ফিরুন","Leave game — back to Home"),"›",false,
   ()->{collectPartialPoints();saveCurrentGame();stopTimers();
    setRequestedOrientation(android.content.pm.ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
    showHome();});
  pauseRow(box,holderDialog(holder),"✕","CLOSE",
   t("বন্ধ করে খেলায় ফিরুন","Close — back to game"),"›",false,()->{});
  suppressNextDialogX=true; // Close row is the only close (no duplicate ✕)
  nextDialogContentFraction=Math.min(isLandscape()?0.72f:0.82f,
   (units*(pauseRowH+6f)+8f)/Math.max(1f,screenDp));
  holder[0]=premiumDialog("⏸ "+gameName(game),
   t("থামানো আছে — Resume বা Option বাছুন","Paused — resume or pick an option"),
   box,null,null,null,true);}
 /** Dismiss-proxy so option rows built before the popup exists can close it. */
 Dialog holderDialog(Dialog[] holder){
  return new Dialog(this){public void dismiss(){if(holder[0]!=null)holder[0].dismiss();}};}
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
 // ---------- Premium/Gold vs Normal/Free, clearly organised ----------
 // Used wherever features/benefits are described: All Features page, Gold
 // page and the Welcome Intro. Grouped by category; each row is
 // {feature, normal, premium} with short cells, so the differences are
 // obvious at a glance. Text always wraps (never single-line/ellipsised)
 // and colours come from the current palette, so Dark/Mid/Light (+Gold
 // themes) all stay readable.
 // Organised comparison: sections -> rows {feature, normal, premium}.
 // "✅" alone in a cell means "included, same as the other side" — the
 // feature name already says what it is, so cells stay short and the
 // real differences (Life, Hint, Extreme, themes, badges) stand out.
 String[][][] featureSections(){
  String yes="✅";
  return new String[][][]{
   {{t("🎮  গেমসমূহ","🎮  The Games")},
    {t("৪টি গেম — Car Racing, Snake, Tic Tac Toe, Memory Match","4 games — Car Racing, Snake, Tic Tac Toe, Memory Match"),yes,yes},
    {t("Mode","Modes"),
     t("সহজ • সাধারণ • কঠিন\n(Tic Tac Toe-তে Extreme-ও)","Easy • Normal • Hard\n(Extreme in Tic Tac Toe too)"),
     t("👑 সব Mode +\nSnake Extreme ও Car Racing Extreme (৩ মাস থেকে)","👑 Every mode +\nSnake Extreme & Car Racing Extreme (from 3 months)")},
    {t("Continue Game / New Game","Continue Game / New Game"),
     t("মাঝপথে ছাড়লে আগের জায়গা থেকেই আবার","Leave midway, resume exactly there"),yes},
    {t("Full-screen গেম","Full-screen games"),
     t("গেমে ঢুকলেই শুধু গেমের Interface, বড় Screen","Only the game interface, bigger screen"),yes},
    {t("📱 Landscape Mode","📱 Landscape mode"),
     t("শুধু Game Screen Landscape, বাকি App Portrait; Setup-এ শুধু মূল Option, বাকি সব Pause-এ, Default মনে থাকে","Only the game screen is landscape, the rest stays portrait; setup shows only the main choice, everything else is in Pause, defaults remembered"),yes},
    {t("🚗 ৩২টি Vehicle — Car/Bike/Truck/Special","🚗 32 vehicles — Car/Bike/Truck/Special"),
     t("শুধু ৪টি Basic Car + ৪টি রং, Bike/Truck/Special Locked দেখা যাবে","Only 4 basic cars + 4 colours; Bike/Truck/Special visible locked"),
     t("👑 সব ৩২ Vehicle, ১৬ রং, Design/Sticker/Horn/Nameplate, Engine/Brake/Grip Upgrade","👑 All 32 vehicles, 16 colours, designs/stickers/horns/nameplate, Engine/Brake/Grip upgrades")},
    {t("🐍 Snake Skin ও ❌⭕ Theme","🐍 Snake skins & ❌⭕ themes"),
     t("Snake ২ Skin, Tic Tac Toe ১ Theme","2 Snake skins, 1 Tic Tac Toe theme"),
     t("👑 Snake ১২ Skin (Glow/Fire/Ice Trail), Tic Tac Toe ১০ Theme + Win Celebration","👑 12 Snake skins (glow/fire/ice trails), 10 Tic Tac Toe themes + win celebration")},
    {t("🪙 Snake Coin ও Event","🪙 Snake coins & events"),
     t("খাবার/Combo/Coin Pickup-এ Coin, 🦅 ঈগল/Rival মাত্র ৪–৫ সেকেন্ড, Treasure/Boss","Coins from food/combo/pickups; 🦅 eagle/rival only 4-5s, treasure/boss"),
     t("👑 Coin-এ বাড়তি Double Chance + সব Map/Obstacle/Wrap Wall","👑 Extra double-coin chance + all maps/obstacles/wrap wall")},
    {t("🧠 Memory Match","🧠 Memory Match"),
     t("Life ১, সীমিত Hint/Power (১ বার), ২ Theme, ছোট Board (3×4/4×4), Boss Locked, পুরো দামে Garage, সাধারণ Coin, ১ Seasonal Board (চলতি ঋতু), Basic Sound, সীমিত Collection ৯/১৮; Level/Daily Challenge/Friend/Tournament","1 Life, limited Hint/Power (1), 2 themes, small boards (3×4/4×4), Boss locked, full Garage price, normal coins, 1 seasonal board (current season), basic sound, limited collection 9/18; Level/Daily Challenge/Friend/Tournament"),
     t("👑 Unlimited Life/Hint/Power, সব ১০ Theme Pack, সব Board, 👹 Boss Mode, Garage-এ ৫০% ছাড়, Double Coin সুযোগ, সব Seasonal Board (যেকোনো সময় বেছে), সব Sound Pack, পুরো Collection ১৮/১৮, Trophy/Badge","👑 Unlimited Life/Hint/Power, all 10 theme packs, all boards, 👹 Boss mode, 50% Garage discount, double-coin chance, all seasonal boards (pick any, any time), all sound packs, full collection 18/18, trophy/badges")},
    {t("💎 Tic Tac Toe Event","💎 Tic Tac Toe events"),
     t("Treasure Cell, Champion Match, Mystery Reward, Streak Fire","Treasure cell, champion match, mystery reward, streak fire"),yes},
    {t("🎁 Reward ও Backup","🎁 Rewards & backup"),
     t("সাধারণ Reward, Manual Backup/Restore","Normal rewards, manual backup/restore"),
     t("👑 Reward-এ Double Chance, Google Drive Auto Backup","👑 Double reward chance, Google Drive auto-backup")},
    {t("🚓 Police / ডাকাতি / ডাকাত ধরা","🚓 Police / robbery / robber catch"),
     t("Wanted হলে আসল 🚓 Police Siren বাজে, 💰 Target/🚨 ডাকাত এলে Alert শব্দ + Banner (১,০০০ Coin)","Real 🚓 police siren while Wanted; alert sound + banner when 💰 target/🚨 robber appears (1,000 coins)"),yes},
    {t("⭐ Lifetime Total Points","⭐ Lifetime Total Points"),
     t("Profile Total কখনো কমে না, Swap Balance আলাদা","Profile total never decreases; Swap Balance is separate"),yes},
    {t("Graphics, Animation ও শব্দ","Graphics, animation & sound"),
     t("Premium Graphics, মসৃণ Animation, গেম অনুযায়ী আসল শব্দ — শব্দ শুধু গেমের ভেতরে","Premium graphics, smooth animation, real in-game sounds — sound only inside games"),yes}},
   {{t("❤️  Life ও Hint — সবচেয়ে বড় পার্থক্য","❤️  Life & Hints — the biggest difference")},
    {t("❤️ Life (Game Over থেকে আবার শুরু)","❤️ Life (continue from game over)"),
     t("প্রতি খেলায় ১টি Life","1 Life in every game"),
     t("👑 Unlimited Life ♾️\nবারবার ওইখান থেকেই আবার শুরু, একই Score/Coin/Level","👑 Unlimited Life ♾️\nContinue from there again and again, same score/coins/level")},
    {t("🆘 Hint — Tic Tac Toe ও Memory Match","🆘 Hints — Tic Tac Toe & Memory Match"),
     t("দিনে ৩টি","3 per day"),
     t("👑 Unlimited Hint ♾️\nকোনো Limit নেই","👑 Unlimited hints ♾️\nNo limit at all")},
    {t("Hint দেখানোর ধরন","How hints work"),
     t("Board-এর ভেতরে visual clue, নিজে move করতে হয় — auto-play নয়","Visual clue inside the board, you move yourself — never auto-play"),yes}},
   {{t("🏎️  Car Racing-এর বিশেষ Feature","🏎️  Car Racing specials")},
    {t("⛽ Fuel System","⛽ Fuel system"),
     t("Full Tank/Battery-তে ৫০ সেকেন্ড, বামে Bar (সবুজ→হলুদ→লাল), ২৫%-এ Warning; Electric গাড়িতে 🔋 BATTERY + Charging Pack","Full tank/battery lasts 50 seconds, bar on the left (green→yellow→red), warning at 25%; electric vehicles use 🔋 BATTERY + charging pack"),yes},
    {t("⛽ Fuel Bottle","⛽ Fuel bottles"),
     t("প্রতি ২০–২৫ সেকেন্ডে রাস্তায় লাল Bottle, তুললে Full (১০০%) Fuel; উপরে দূরত্ব (মিটার)","Red bottle on the road every 20-25 seconds, full (100%) fuel; distance in metres at the top"),yes},
    {t("🏦 Bangladesh Bank Truck","🏦 Bangladesh Bank Truck"),
     t("প্রতি ১ মিনিটে বড় আলাদা Truck, দরজা খুলে ৫০০ Coin-এর ব্যাগ ফেলে পালায়; লাল Arrow, Minimap Icon ও দূরত্ব দেখা যায়","Every 1 minute the big unmistakable truck drops a 500-coin bag and speeds away; red arrow, minimap icon and distance shown"),yes},
    {t("Control ও Horn","Controls & horn"),
     t("Arrow / Steering Wheel / Tilt, 📯 Horn দিলে সামনের গাড়ি সরে, ৫ Lane","Arrow / Steering Wheel / Tilt, 📯 horn moves the car ahead, 5 lanes"),yes},
    {t("Coin ও Overtake Points","Coin & overtake points"),
     t("Coin +১, Overtake +১ Points — Balanced","Coin +1, overtake +1 point — balanced"),yes},
    {t("🎯 Daily Mission, Combo ও Near Miss","🎯 Daily Mission, Combo & Near Miss"),
     t("প্রতিদিন নতুন লক্ষ্য; পরপর Overtake-এ Combo বোনাস; গা ঘেঁষে পেরোলেই Near Miss বোনাস","New goal daily; chained overtakes earn Combo bonus; close passes earn Near Miss bonus"),yes},
    {t("🍀 Lucky Box ও রাস্তার Pickup","🍀 Lucky Box & road pickups"),
     t("Lucky/Mystery Box, 🚀 Turbo, 🧲 Coin Magnet, 🛡️ Shield, ❄️ Freeze, 💎 Diamond, ✖️2 Double, 🐌 Slow, 🎯 Target, Jump Ramp","Lucky/Mystery Box, 🚀 Turbo, 🧲 Coin Magnet, 🛡️ Shield, ❄️ Freeze, 💎 Diamond, ✖️2 Double, 🐌 Slow, 🎯 Target, Jump Ramp"),yes},
    {t("🚓 Police Chase ও 🏁 Race Mode","🚓 Police Chase & 🏁 Race Mode"),
     t("বেশি Speed-এ Police তাড়া করে — ধরা পড়লে জরিমানা; Race Mode-এ নামওয়ালা প্রতিযোগী আরিফ, রাফি, তানভীর ও নাবিলকে হারিয়ে ১,৫০০ মিটারে Finish — ডান পাশের Panel-এ ও গাড়ির উপরে প্রত্যেকে কত মিটার সামনে/পেছনে আছে দেখা যায় (১০০ মিটার পর্যন্ত exact, তার বেশি হলে ১০০+ মিটার); Prize — 🥇১ম ৫০০, 🥈২য় ৩৫০, 🥉৩য় ২৫০, ৪র্থ ১৫০, ৫ম ৮০ Coin + Bonus Score, শেষে Final Standings Summary)","Speeding brings a police chase — caught means a fine; Race Mode: beat the named rivals Arif, Rafi, Tanvir and Nabil to the 1,500 m finish — the right-side panel and the label over each car show how many metres ahead/behind each rival is (exact up to 100 m, then 100+ m)"),yes},
    {t("🌦️ Weather, Map ও Seasonal Graphics","🌦️ Weather, maps & seasonal graphics"),
     t("শুধু Day + Coast Map (বাকি Premium); ঋতু অনুযায়ী Auto সাজ ও রাস্তার পাশে প্রাণী/পাখি","Day + Coast map only (rest Premium); seasonal decorations and roadside animals/birds"),
     t("👑 সব Weather (বৃষ্টি/রাত), সব Map (City/Village/Bridge/Hill) ও 🏁 Race Mode","👑 All weather (rain/night), all maps (City/Village/Bridge/Hill) & 🏁 Race Mode")},
    {t("🔄 Coin Shop — Points ⇄ Coin Swap","🔄 Coin Shop — Points ⇄ Coins swap"),
     t("১০ Points = ১ Coin, ১ Coin = ৫ Points — দুই দিকেই Swap, আগে Yes/No Confirmation","10 points = 1 coin, 1 coin = 5 points — swap both ways, Yes/No confirmation first"),
     t("👑 Premium/Gold-এ ভালো Rate: ৮ Points = ১ Coin, ১ Coin = ৬ Points","👑 Better Premium/Gold rate: 8 points = 1 coin, 1 coin = 6 points")},
    {t("🛠️ Garage","🛠️ Garage"),
     t("Coin দিয়ে গাড়ির Type (Sedan/Hatchback/SUV/Sports/Muscle/Pickup), রং, Design, Sticker, নামের Plate, Snake Skin ও Tic Tac Toe Theme — Preview ও দামসহ, কেনার আগে Yes/No","Spend coins on car type (Sedan/Hatchback/SUV/Sports/Muscle/Pickup), colour, design, stickers, name plate, Snake skins and Tic Tac Toe themes — preview + price, Yes/No before buying"),
     t("👑 Premium/Gold-এ Garage-এর সব কেনাকাটায় ৫০% ছাড়","👑 50% off all Garage purchases for Premium/Gold")}},
   {{t("🐍  Snake ও Tic Tac Toe","🐍  Snake & Tic Tac Toe")},
    {t("Snake-এর খাবার ও শব্দ","Snake food & sounds"),
     t("ব্যাঙ, ইঁদুর, ফড়িং, ডিম — যার যার নিজের ডাক, সাপের হিস্‌স; ৩–৪টি পর Special সোনালি ডিমে দ্বিগুণ বড়","Frog, mouse, grasshopper, egg — each with its own call, plus the snake's hiss; a special golden egg every 3-4 foods grows it double"),yes},
    {t("Tic Tac Toe","Tic Tac Toe"),
     t("Computer-এর বিপক্ষে বা এক ফোনে ২ জন, প্রথম চাল বেছে নেওয়া যায়","Vs computer or 2 players on one phone, choose who moves first"),yes},
    {t("🐍 Snake-এর নতুন জিনিস","🐍 New in Snake"),
     t("🌟 Golden Fruit, ⚡ Speed Zone, 🌀 Portal, ☠️ Poison, 🧲 Magnet আর 🎯 Daily Mission","🌟 Golden Fruit, ⚡ Speed Zone, 🌀 Portal, ☠️ Poison, 🧲 Magnet and 🎯 Daily Mission"),yes},
    {t("❌⭕ Tic Tac Toe-এর নতুন জিনিস","❌⭕ New in Tic Tac Toe"),
     t("🏆 Tournament (Best of 5), 5×5 Board, ⏱️ প্রতি চালের Timer, 🔥 Streak Fire, 🎖️ Champion Badge, 🎯 Daily Mission","🏆 Tournament (best of 5), 5×5 board, ⏱️ move timer, 🔥 Streak Fire, 🎖️ Champion Badge, 🎯 Daily Mission"),yes}},
   {{t("⭐  Points, Level ও Badge","⭐  Points, Levels & Badges")},
    {t("Points, Level, Streak, Stats","Points, levels, streak, stats"),
     t("প্রতি Level-এ ১,০০০ Points, প্রতিদিনের Streak, Graph ও গেম অনুযায়ী Points","1,000 points per level, daily streak, graph and points by game"),yes},
    {t("🎁 Reward — Spin, Login, Weekly","🎁 Rewards — Spin, Login, Weekly"),
     t("প্রতিদিন 🎡 Spin Wheel, ৭ দিনের Login Reward, Weekly Challenge, 🏆 Leaderboard, Level Up উদ্‌যাপন ও 🎖️ VIP Medal","Daily 🎡 Spin Wheel, 7-day login reward, Weekly Challenge, 🏆 Leaderboard, Level Up celebration and 🎖️ VIP Medal"),yes},
    {t("📸 Score Share ও 🎵 নিজের Music","📸 Score share & 🎵 your music"),
     t("Score-এর ছবি বানিয়ে Share; Sound পেজে ▶ শুনুন Preview; ৬টি আলাদা Built-in Background Track (Calm/Arcade/Focus/Drive/Night/Energy); একসঙ্গে অনেক গান যোগ করে নিজের Playlist (Shuffle/Repeatসহ) Background Music হিসেবে শুধু গেমে","Share your score as an image; ▶ Preview on the Sound page; 6 distinct built-in background tracks (Calm/Arcade/Focus/Drive/Night/Energy); add many songs at once into your own playlist (with shuffle/repeat) as in-game background music"),yes},
    {t("🏆 Badge / Achievement","🏆 Badges / achievements"),
     t("৯৮টি Badge, ১১টি Category — লক্ষ্য কঠিন, খেলে আনলক","98 badges in 11 categories — hard goals, unlock by playing"),
     t("👑 সব Badge +\nGold Member Badge ও Lifetime Badge","👑 All badges +\nGold Member badge & Lifetime badge")}},
   {{t("🎨  Theme, Profile ও ভাষা","🎨  Themes, Profile & Language")},
    {t("Theme ও Accent Color","Themes & accent colours"),
     t("Dark • Mid • Light + ৬টি Accent","Dark • Mid • Light + 6 accents"),
     t("👑 বাড়তি: Neon Teal (৬ মাস), Royal Purple + Royal Gold (১ বছর), Ocean + Hot Pink (Lifetime)","👑 Extra: Neon Teal (6 months), Royal Purple + Royal Gold (1 year), Ocean + Hot Pink (Lifetime)")},
    {t("Member Card ও Profile","Member Card & profile"),
     t("নাম, Bio, Gallery ছবি; Card চাপ দিলে Flip হয়ে Points দেখায়","Name, bio, gallery photo; tap the card to flip for points"),
     t("👑 Card-এ Gold Badge ও মেয়াদের বাকি দিন","👑 Gold badge and days left on the card")},
    {t("ভাষা","Language"),t("বাংলা ও English","Bangla & English"),yes}},
   {{t("🔒  App-এর সুবিধা","🔒  App Benefits")},
    {t("Developer Info-তে আমার অন্য App","My other apps in Developer Info"),
     t("My Strength Builder, My Step Counter, My Expense, My Social Tracker ও My GK Master — Logo, নাম ও Open Now বোতামসহ; চাপলেই GitHub থেকে সর্বশেষ Version Download হবে","My Strength Builder, My Step Counter, My Expense, My Social Tracker and My GK Master — with logo, name and Open Now button; tap to download the latest version from GitHub"),yes},
    {t("Welcome Splash ও Intro","Welcome splash & intro"),
     t("App খুললেই Logo, নাম ও Welcome — ৪–৫ সেকেন্ড, চাপ দিলে এড়ানো যায়","Logo, name and Welcome on open — 4-5 seconds, tap to skip"),yes},
    {t("Lock, Backup, Update","Lock, backup, updates"),
     t("Password/PIN Lock, Backup + Auto Backup, App-এর ভেতরেই Update Download ও Install","Password/PIN lock, backup + auto-backup, in-app update download & install"),yes},
    {t("Offline ও Ads","Offline & ads"),
     t("সব গেম Offline, কোনো Ads নেই","All games offline, no ads"),yes}},
   {{t("👑  Membership","👑  Membership")},
    {t("Code / টাকা লাগবে?","Code or money needed?"),
     t("কিছুই লাগবে না — সরাসরি খেলুন","Nothing — just play"),
     t("👑 Code সম্পূর্ণ ফ্রি\nকোনো টাকা নয়, Admin-এর লাভ নেই; Username দিয়ে Email-এ Code","👑 Code completely free\nNo money, no admin profit; code by email with your username")},
    {t("মেয়াদ","Duration"),t("—","—"),
     t("১ / ৩ / ৬ মাস, ১ বছর বা Lifetime — মেয়াদ যত বেশি, Feature তত বেশি (আগের সবসহ)","1 / 3 / 6 months, 1 year or Lifetime — longer unlocks more (cumulative)")}}};
 }
 TextView compareText(String s,float size,int color,boolean bold,int gravity){
  TextView v=tv(s,size,color,bold);v.setGravity(gravity);v.setSingleLine(false);return v;}
 LinearLayout featureComparison(boolean compact){
  float headSize=compact?13:14, secSize=compact?13:14.5f, featSize=compact?11.5f:12.5f, cellSize=compact?11:12;
  LinearLayout box=col();
  // Legend header: who is who, and how to read the table.
  LinearLayout legend=row();legend.setGravity(Gravity.TOP);legend.setBaselineAligned(false);
  LinearLayout freeHead=col();freeHead.setGravity(Gravity.CENTER_HORIZONTAL);
  freeHead.setPadding(dp(7),dp(8),dp(7),dp(8));freeHead.setBackground(bg(CARD2,14,1,LINE));
  freeHead.addView(compareText(t("🆓 Normal / Free","🆓 Normal / Free"),headSize,TEXT,true,Gravity.CENTER));
  freeHead.addView(compareText(t("সবার জন্য — Code ছাড়াই","For everyone — no code"),10.5f,MUTED,true,Gravity.CENTER));
  freeHead.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));legend.addView(freeHead);
  addHGap(legend,8);
  LinearLayout goldHead=col();goldHead.setGravity(Gravity.CENTER_HORIZONTAL);
  goldHead.setPadding(dp(7),dp(8),dp(7),dp(8));
  goldHead.setBackground(modernGrad(0xFF2A1E05,0xFF120B02,14,2,0xFFFFD700));
  goldHead.addView(compareText(t("👑 Premium / Gold","👑 Premium / Gold"),headSize,0xFFFFF8E7,true,Gravity.CENTER));
  goldHead.addView(compareText(t("Normal-এর সব + বাড়তি সুবিধা","All of Normal + extra benefits"),10.5f,0xFFFFD700,true,Gravity.CENTER));
  goldHead.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));legend.addView(goldHead);
  box.addView(legend);addGap(box,8);
  TextView how=compareText(t("✅ মানে Feature-টি আছে  •  👑 মানে শুধু Premium-এ বাড়তি সুবিধা","✅ means the feature is included  •  👑 means an extra Premium-only benefit"),
   compact?11:11.5f,MUTED,true,Gravity.CENTER);
  how.setBackground(bg(CARD2,12,1,LINE));how.setPadding(dp(8),dp(6),dp(8),dp(6));box.addView(how);
  String[][][] sections=featureSections();
  for(String[][] section:sections){
   addGap(box,compact?10:12);
   LinearLayout cardBox=col();
   cardBox.setBackground(modernGrad(blend(CARD,0xFFFFFFFF,0.045f),CARD,18,1,LINE));
   cardBox.setElevation(dp(3));cardBox.setClipToOutline(true);
   // section title band
   TextView sec=compareText(section[0][0],secSize,TEXT,true,Gravity.START);
   sec.setBackground(modernGrad(blend(CARD,ACCENT,0.22f),blend(CARD,ACCENT,0.10f),0,0,0));
   sec.setPadding(dp(12),dp(9),dp(12),dp(9));cardBox.addView(sec);
   // column labels
   LinearLayout labels=row();labels.setGravity(Gravity.TOP);labels.setBaselineAligned(false);
   labels.setPadding(dp(10),dp(7),dp(10),dp(2));
   TextView lf=compareText(t("Feature","Feature"),10.5f,MUTED,true,Gravity.START);
   lf.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1.15f));labels.addView(lf);addHGap(labels,6);
   TextView ln=compareText(t("🆓 Normal","🆓 Normal"),10.5f,MUTED,true,Gravity.CENTER);
   ln.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));labels.addView(ln);addHGap(labels,6);
   TextView lp=compareText(t("👑 Premium","👑 Premium"),10.5f,blend(MUTED,0xFFD4AF37,0.65f),true,Gravity.CENTER);
   lp.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));labels.addView(lp);
   cardBox.addView(labels);
   for(int i=1;i<section.length;i++){
    String[] r=section[i];
    View line=new View(this);line.setBackgroundColor(LINE);
    LinearLayout.LayoutParams lp2=new LinearLayout.LayoutParams(-1,Math.max(1,dp(1)));
    lp2.setMargins(dp(10),dp(5),dp(10),0);line.setLayoutParams(lp2);cardBox.addView(line);
    boolean premiumExtra=r[2].contains("👑");
    LinearLayout rowL=row();rowL.setGravity(Gravity.TOP);rowL.setBaselineAligned(false);
    rowL.setPadding(dp(10),dp(7),dp(10),dp(7));
    if(i%2==0)rowL.setBackgroundColor(blend(CARD,CARD2,0.45f));
    TextView feat=compareText(r[0],featSize,TEXT,true,Gravity.START);
    feat.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1.15f));rowL.addView(feat);addHGap(rowL,6);
    boolean sameNormal=r[1].equals("✅");
    TextView norm=compareText(r[1],sameNormal?cellSize+3:cellSize,sameNormal?ACCENT:MUTED,sameNormal,Gravity.CENTER);
    norm.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));rowL.addView(norm);addHGap(rowL,6);
    boolean samePremium=r[2].equals("✅");
    TextView prem=compareText(r[2],samePremium?cellSize+3:cellSize,
     samePremium?ACCENT:(premiumExtra?TEXT:MUTED),samePremium||premiumExtra,Gravity.CENTER);
    prem.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
    if(premiumExtra){prem.setBackground(modernGrad(blend(CARD,0xFFD4AF37,0.20f),blend(CARD,0xFFD4AF37,0.10f),10,1,blend(LINE,0xFFD4AF37,0.55f)));
     prem.setPadding(dp(5),dp(5),dp(5),dp(5));}
    rowL.addView(prem);
    cardBox.addView(rowL);}
   box.addView(cardBox);}
  return box;}
 void goldGate(String featureBn,String featureEn){goldGate(featureBn,featureEn,1);}
 void goldGate(String featureBn,String featureEn,int minTier){
  LinearLayout content=col();content.setPadding(dp(18),dp(12),dp(18),dp(4));
  String needBn=isGold()?" — আপনার বর্তমান "+tierDurationLabel(goldTier())+" মেয়াদে এটি নেই। এটি "+tierDurationLabel(minTier)+" বা তার বেশি মেয়াদের Gold-এর জন্য।"
   :" — এটি "+tierDurationLabel(minTier)+" বা তার বেশি মেয়াদের Gold Member-দের জন্য।";
  String needEn=isGold()?" — not in your current "+tierDurationLabel(goldTier())+" membership. It needs "+tierDurationLabel(minTier)+" or longer Gold."
   :" — for Gold Members with "+tierDurationLabel(minTier)+" or longer membership.";
  TextView lead=tv(t(featureBn+needBn,featureEn+needEn),14.5f,TEXT,true);
  lead.setSingleLine(false);content.addView(lead);addGap(content,8);
  TextView freeNote=tv(t("Gold Code সম্পূর্ণ ফ্রি — কোনো টাকা লাগবে না, Admin-এর কোনো লাভ নেই। Username দিয়ে Email-এ Code চাইলেই পাবেন। মেয়াদ যত বেশি, Feature তত বেশি।",
   "The Gold code is completely free — no money, admin makes no profit. Request by email with your username. Longer duration unlocks more features."),13.5f,ACCENT,true);
  freeNote.setSingleLine(false);content.addView(freeNote);
  content.setPadding(0,0,0,0);
  if(isGameScreen()){String g=screen;
   nextDialogCancelAction=()->showGameOptions(g);}
  premiumDialog(t("⭐ Gold Member Feature","⭐ Gold Member Feature"),null,content,
   new String[]{t("⭐ Gold Member পেজ","⭐ Gold Member Page"),t("পরে","Later")},
   new int[]{0,2},new Runnable[]{()->{collectPartialPoints();showGold();},
    isGameScreen()?()->showGameOptions(screen):null},true);}
 // ---------- Life (every game) ----------
 // Game over -> use Life to continue from exactly there (same
 // score/coins/level), never a restart. Normal/Free gets exactly
 // 1 Life per game/run (per Tic Tac Toe round);
 // Premium/Gold gets unlimited Life in every Gold duration
 // (TIER_LIFE=1). Points/stats recorded at game over are rolled back
 // when Life is used (partial base kept) so the same run can never be
 // paid or counted twice.
 boolean lifeUnlimited(){return hasTier(Gold.TIER_LIFE);}
 boolean canUseLife(int livesUsed){return lifeUnlimited()||livesUsed<1;}
 String lifeLabel(int livesUsed){
  if(lifeUnlimited())return t("👑 Unlimited Life — ওইখান থেকে আবার শুরু",
   "👑 Unlimited Life — continue from there");
  if(livesUsed<1)return t("❤️ Life (১টি বাকি) — ওইখান থেকে আবার শুরু",
   "❤️ Life (1 left) — continue from there");
  return t("🔒 👑 Unlimited Life — Normal Life শেষ (Gold)",
   "🔒 👑 Unlimited Life — Normal Life used (Gold)");}
 String lifeToast(String bn,String en){return lifeUnlimited()
   ?t("👑 Unlimited Life! "+bn,"👑 Unlimited Life! "+en)
   :t("❤️ Life! "+bn,"❤️ Life! "+en);}
 void lifeGate(){goldGate("Unlimited Life — সব গেমে Game Over হলে ওইখান থেকেই বারবার আবার শুরু (Normal/Free-তে প্রতি খেলায় ১টি Life)",
   "Unlimited Life — continue from game over again and again in every game (Normal/Free gets 1 Life per game)",Gold.TIER_LIFE);}
 void recordLifeUse(){
  int total=Math.max(sp().getInt("stat_lives",0),sp().getInt("stat_revives",0))+1;
  sp().edit().putInt("stat_lives",total).remove("stat_revives").apply();}
 void unrecordForLife(String game,int score){
  SharedPreferences.Editor e=sp().edit();
  e.putInt("played_"+game,Math.max(0,sp().getInt("played_"+game,0)-1));
  String today=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());
  if(today.equals(sp().getString("earn_day_"+game,"")))
   e.putInt("earn_count_"+game,Math.max(0,sp().getInt("earn_count_"+game,0)-1));
  String hist=sp().getString("history","");
  if(hist.startsWith(game+":"+score+":")){
   int cut=hist.indexOf(';');e.putString("history",cut<0?"":hist.substring(cut+1));}
  e.apply();recordLifeUse();}
 void celebrate(String title,String msg,Runnable again){
  celebrate(title,msg,again,t("আবার খেলুন","Play Again"));}
 void celebrate(String title,String msg,Runnable again,String againLabel){if(suppressCelebrateSound)suppressCelebrateSound=false;else playGameSound("win");
  LinearLayout box=col();
  box.addView(new Views.Confetti(this));
  TextView m=tv(msg,15,TEXT);m.setGravity(Gravity.CENTER);
  m.setLineSpacing(dp(2),1.12f);box.addView(m);
  premiumDialog(title,null,box,
   new String[]{againLabel,t("🏠 হোম","🏠 Home")},new int[]{0,1},
   new Runnable[]{again,()->showHome()},false);}
 void animateCount(TextView tvv,int target,String prefix){
  if(!animOn()){tvv.setText(prefix+num(target));return;}
  android.animation.ValueAnimator va=android.animation.ValueAnimator.ofInt(0,target);
  va.setDuration(800);va.addUpdateListener(a->tvv.setText(prefix+num((int)a.getAnimatedValue())));va.start();}
 void pressAnim(View v){v.setOnTouchListener((view,e)->{if(!animOn())return false;
   if(e.getAction()==MotionEvent.ACTION_DOWN)view.animate().scaleX(0.975f).scaleY(0.975f).setDuration(90).start();
   else if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL)
    view.animate().scaleX(1f).scaleY(1f).setDuration(200)
     .setInterpolator(new android.view.animation.OvershootInterpolator(2f)).start();
   return false;});}
 // ---------- scores / level / streak ----------
 boolean harderScaleChecked=false;
 /** v4.8 one-time recalculation: existing earned points are
     halved to the new harder scale (level now needs 1,000
     points instead of 500, so level recalculates from the
     reduced total). Runs once only; new earnings are untouched. */
 void applyHarderPointsScale(){
  if(harderScaleChecked)return;harderScaleChecked=true;
  if(sp().getBoolean("points_harder_scale_v48",false))return;
  SharedPreferences.Editor e=sp().edit();
  for(String k:new ArrayList<>(sp().getAll().keySet()))
   if(k.equals("total_points")||k.startsWith("points_")){
    Object v=sp().getAll().get(k);
    if(v instanceof Integer)e.putInt(k,Math.max(0,(Integer)v/2));}
  e.putBoolean("points_harder_scale_v48",true);e.apply();}
 int totalPoints(){applyHarderPointsScale();
  return Math.max(0,sp().getInt("total_points",0));}
 /** Profile lifetime total: earned points only. Swap uses the
     separate spendable total_points balance, so swapping can never
     reduce the Profile total or Level. */
 int profilePoints(){ensurePerGamePoints();
  if(!sp().contains("profile_total_points")){
   int buckets=sp().getInt("points_bonus",0)+sp().getInt("points_legacy",0);
   for(String g:POINT_GAMES)buckets+=Math.max(0,sp().getInt("points_"+g,0));
   int init=Math.max(totalPoints(),buckets);
   sp().edit().putInt("profile_total_points",init).apply();return init;}
  return Math.max(0,sp().getInt("profile_total_points",0));}
 void addProfilePoints(SharedPreferences.Editor e,int pts){
  if(pts>0)e.putInt("profile_total_points",profilePoints()+pts);}
 static final String[] POINT_GAMES={"snake","puzzle","quiz","racing","tictactoe","memory"}; // puzzle/quiz kept only so old earned points stay allocated in data
 /** One-time split of the old combined total into per-game points.
     Points always equalled the recorded score, so recent history
     (kept for the last 50 games) gives the exact split for normal
     use; anything older than that stays as clearly-labelled legacy
     points instead of being guessed into a game. */
 /** Fruit Catch -> Car Racing (v2.8): earned points and games played
     carry over so totals never break; every old Fruit Catch value
     stays untouched in prefs (and therefore in backups). */
 void migrateFruitToRacing(){
  if(sp().getBoolean("racing_migration_v1",false)){
   if(!sp().getBoolean("racing_played_repair_v1",false)){
    int fruit=sp().getInt("played_fruit",0);
    if(fruit>sp().getInt("played_racing",0))
     sp().edit().putInt("played_racing",fruit).apply();
    sp().edit().putBoolean("racing_played_repair_v1",true).apply();}
   return;}
  SharedPreferences.Editor e=sp().edit();
  if(!sp().contains("points_racing"))
   e.putInt("points_racing",sp().getInt("points_fruit",0));
  if(!sp().contains("played_racing"))
   e.putInt("played_racing",sp().getInt("played_fruit",0));
  String today=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());
  if(today.equals(sp().getString("hint_day_fruit",""))
     &&!sp().contains("hint_day_racing")){
   e.putString("hint_day_racing",today);
   e.putInt("hint_used_racing",sp().getInt("hint_used_fruit",0));}
  e.putBoolean("racing_migration_v1",true).apply();}
 void ensurePerGamePoints(){
  if(sp().getBoolean("points_split_v1",false)){migrateFruitToRacing();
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
  e.putBoolean("points_split_v1",true).putBoolean("fruit_points_migration_v1",true);e.apply();
  migrateFruitToRacing();}
 int gamePoints(String game){ensurePerGamePoints();return sp().getInt("points_"+game,0);}
 int legacyPoints(){ensurePerGamePoints();return sp().getInt("points_legacy",0);}
 static final int POINTS_PER_LEVEL=1000; // harder but balanced level targets (v4.8, was 500)
 int level(){return 1+profilePoints()/POINTS_PER_LEVEL;}
 int levelProgressPct(){return (profilePoints()%POINTS_PER_LEVEL)*100/POINTS_PER_LEVEL;}
 int pointsToNextLevel(){return POINTS_PER_LEVEL-(profilePoints()%POINTS_PER_LEVEL);}
 String levelTitle(){int l=level();if(l>=35)return t("কিংবদন্তি","Legend");if(l>=20)return t("মাস্টার","Master");if(l>=10)return t("চ্যাম্পিয়ন","Champion");if(l>=5)return t("প্রো খেলোয়াড়","Pro Player");if(l>=3)return t("উদীয়মান তারকা","Rising Star");return t("নতুন খেলোয়াড়","New Player");}
 int effectiveStreak(){String last=sp().getString("streak_last","");
  String today=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());
  Calendar c=Calendar.getInstance();c.add(Calendar.DAY_OF_YEAR,-1);
  String yest=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(c.getTime());
  return (today.equals(last)||yest.equals(last))?sp().getInt("streak",0):0;}
 boolean touchStreak(){String today=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());
  String last=sp().getString("streak_last","");if(today.equals(last))return false;
  if(!last.isEmpty()&&today.compareTo(last)<0)return false; // clock moved back: keep streak
  Calendar c=Calendar.getInstance();c.add(Calendar.DAY_OF_YEAR,-1);
  String yest=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(c.getTime());
  int streak=yest.equals(last)?sp().getInt("streak",0)+1:1;
  sp().edit().putString("streak_last",today).putInt("streak",streak)
   .putInt("best_streak",Math.max(streak,sp().getInt("best_streak",0))).putInt("stat_days_played",sp().getInt("stat_days_played",0)+1).apply();return true;}
 /** Record a finished game. Returns points actually earned.
     Anti-farming: after many finished games of the same game in one
     day, points taper (full -> half -> quarter) instead of stopping. */
 int recordGame(String game,int score,int points){return recordGame(game,score,points,true);}
 int recordGame(String game,int score,int points,boolean finished){
  ensurePerGamePoints();
  String today=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());
  String dayKey="earn_day_"+game,countKey="earn_count_"+game;
  int todayCount=today.equals(sp().getString(dayKey,""))?sp().getInt(countKey,0):0;
  int base=Math.max(0,points);
  int earned=base;
  if(todayCount>=24)earned=Math.max(base>0?1:0,base/4);
  else if(todayCount>=12)earned=Math.max(base>0?1:0,base/2);
  boolean firstToday=finished&&score>0&&touchStreak();
  int bonus=0;
  if(firstToday)bonus=25+Math.min(35,Math.max(0,sp().getInt("streak",1)-1)*5);
  earned+=bonus;
  SharedPreferences.Editor e=sp().edit();
  e.putInt("total_points",totalPoints()+earned);
  addProfilePoints(e,earned);
  e.putInt("points_"+game,sp().getInt("points_"+game,0)+earned);
  e.putString(dayKey,today);if(finished)e.putInt(countKey,todayCount+1);
  if(!finished&&score>sp().getInt("best_"+game,0))e.putInt("best_"+game,score);
  if(finished){e.putInt("played_"+game,sp().getInt("played_"+game,0)+1);
   if(score>sp().getInt("best_"+game,0))e.putInt("best_"+game,score);
   String hist=sp().getString("history","");String entry=game+":"+score+":"+System.currentTimeMillis();
   hist=hist.isEmpty()?entry:entry+";"+hist;
   String[] parts=hist.split(";");if(parts.length>50)hist=String.join(";",Arrays.copyOf(parts,50));
   e.putString("history",hist);}
  e.apply();
  if(bonus>0)toast(t("🔥 প্রতিদিনের প্রথম গেম বোনাস +","🔥 First game of the day bonus +")+num(bonus)+t(" Points"," points"));
  awardBadgeRewards();maybeAutoBackup();return earned;}
 /** Newly unlocked badges pay a one-time 25-point reward each.
     Badges already unlocked before v1.5 are marked, not paid. */
 void awardBadgeRewards(){
  List<Badge> all=badges();Set<String> rewarded=new HashSet<>();
  String stored=sp().getString("rewarded_badges","");
  if(!stored.isEmpty())rewarded.addAll(Arrays.asList(stored.split("\\|")));
  if(!sp().getBoolean("badge_rewards_v15",false)){
   for(Badge b:all)if(b.unlocked)rewarded.add(b.titleEn);
   sp().edit().putString("rewarded_badges",String.join("|",rewarded))
    .putBoolean("badge_rewards_v15",true).apply();return;}
  int newly=0;String names="";
  for(Badge b:all)if(b.unlocked&&!rewarded.contains(b.titleEn)){
   rewarded.add(b.titleEn);newly++;names+=(names.isEmpty()?"":", ")+(bn()?b.titleBn:b.titleEn);}
  if(newly>0){int pay=newly*25;
   SharedPreferences.Editor be=sp().edit();
   be.putInt("total_points",totalPoints()+pay).putInt("points_bonus",sp().getInt("points_bonus",0)+pay)
    .putString("rewarded_badges",String.join("|",rewarded));
   addProfilePoints(be,pay);be.apply();
   toast(t("🏆 নতুন Badge: ","🏆 New badge: ")+names+"  +"+num(pay)+t(" Points"," points"));}}
 int playedTotal(){int s=0;for(String g:new String[]{"snake","puzzle","tictactoe","racing","memory"})s+=sp().getInt("played_"+g,0);return s;}
 // ---------- lifecycle ----------
 long lastQuizBankForceMs=0;
 Runnable quizBankTick=new Runnable(){public void run(){
  QuizBank.checkAsync(MainActivity.this,false,changed->{
   if(changed)handler.post(()->refreshAfterBankUpdate());});
  handler.postDelayed(this,5*60*1000L);}};
 void refreshAfterBankUpdate(){
  if(!unlocked)return;
  if("quizstart".equals(screen))showQuizStart();
  else if("games".equals(screen))showGames();
  else if("home".equals(screen))showHome();}
 void checkQuizBank(boolean force){/* Quiz removed from Gaming App (v2.4):
   question bank/categories preserved in repo for the future Quiz app;
   no quiz fetching in this app anymore. */}
 protected void onCreate(Bundle b){super.onCreate(b);palette();Prefs.ensureChannels(this);Prefs.scheduleAll(this);
  // Predictive Back (Android 13+): with enableOnBackInvokedCallback
  // the system no longer calls onBackPressed() by itself — without
  // this callback Back/gesture finished the app from every screen.
  // Route it into the same onBackPressed() logic (previous page /
  // in-game Pause / exit only from empty-stack Home). Dialogs keep
  // their own window dispatcher, so Back in Pause still resumes.
  if(Build.VERSION.SDK_INT>=33){
   getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
    android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,
    ()->onBackPressed());}
  getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  pendingGoldEmail=sp().getBoolean("pending_gold_email",false);
  // Every app open: Welcome splash first (logo + app name + Welcome
  // text + progress line filling over 4-5 seconds, tap to skip),
  // then the existing flow unchanged — first-time Intro, password/
  // PIN lock if set, restored game, or Home.
  showWelcomeSplash(()->startAfterSplash(b));}
 void startAfterSplash(Bundle b){
  if(!sp().getBoolean("intro_done",false)){showIntro(0,false);return;}
  boolean restored=false;
  if(b!=null)restored=restoreInstanceState(b);
  if(hasLock()&&!unlocked){showLock();return;}
  unlocked=true;
  if(!restored)showHome();
  maybeUpdatePopup();backgroundUpdateCheck();maybeAskNotificationPermission();}
 // ---------- Welcome splash (every app open, v3.2) ----------
 void showWelcomeSplash(Runnable next){
  stopTimers();screen="splash";backTo=null;getWindow().getDecorView().setSystemUiVisibility(0);splashShowing=true;splashFinishing=false;palette();
  getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  if(hasLock())getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  FrameLayout root=new FrameLayout(this);
  root.setBackground(grad3(blend(BG,ACCENT,0.22f),BG,blend(BG,0xFF000000,0.35f),0,0,0));
  root.setClickable(true);root.setFocusable(true);
  root.setContentDescription(t("My Gaming App-এ স্বাগতম। এড়িয়ে যেতে চাপ দিন।","Welcome to My Gaming App. Tap to skip."));
  LinearLayout box=col();box.setGravity(Gravity.CENTER_HORIZONTAL);
  box.setPadding(dp(28),dp(24),dp(28),dp(24));
  FrameLayout.LayoutParams bp=new FrameLayout.LayoutParams(-1,-2);
  bp.gravity=Gravity.CENTER;box.setLayoutParams(bp);
  // Logo inside a glowing gold ring
  FrameLayout ring=new FrameLayout(this);
  GradientDrawable ringBg=new GradientDrawable();ringBg.setShape(GradientDrawable.OVAL);
  ringBg.setColor(blend(CARD,ACCENT,0.18f));ringBg.setStroke(dp(3),ACCENT);
  ring.setBackground(ringBg);ring.setElevation(dp(10));
  int hDp=(int)(getResources().getDisplayMetrics().heightPixels/getResources().getDisplayMetrics().density);
  int ringDp=hDp>=560?156:104;
  LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(dp(ringDp),dp(ringDp));
  rp.gravity=Gravity.CENTER_HORIZONTAL;ring.setLayoutParams(rp);
  Views.Logo logo=new Views.Logo(this,ACCENT);
  FrameLayout.LayoutParams lp2=new FrameLayout.LayoutParams(dp(ringDp*128/156),dp(ringDp*128/156));
  lp2.gravity=Gravity.CENTER;logo.setLayoutParams(lp2);
  logo.setContentDescription("My Gaming App");
  ring.addView(logo);box.addView(ring);addGap(box,22);
  TextView appName=tv("My Gaming App",31,TEXT,true);
  appName.setGravity(Gravity.CENTER);appName.setSingleLine(true);
  appName.setEllipsize(TextUtils.TruncateAt.END);box.addView(appName);addGap(box,8);
  TextView welcome=tv(t("স্বাগতম! 👋","Welcome! 👋"),21,ACCENT,true);
  welcome.setGravity(Gravity.CENTER);box.addView(welcome);addGap(box,6);
  TextView tag=tv(t("খেলুন, জিতুন, লেভেল বাড়ান 🎮","Play, win, level up 🎮"),14,MUTED);
  tag.setGravity(Gravity.CENTER);box.addView(tag);addGap(box,30);
  // Progress line: track + gradient fill, fills over 4.5 seconds
  FrameLayout track=new FrameLayout(this);
  track.setBackground(bg(blend(CARD2,0xFF000000,0.25f),999,1,LINE));
  LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(dp(230),dp(7));
  tp.gravity=Gravity.CENTER_HORIZONTAL;track.setLayoutParams(tp);
  View fill=new View(this);
  fill.setBackground(modernGrad(0xFFFFD700,0xFF10B981,999,0,0));
  fill.setLayoutParams(new FrameLayout.LayoutParams(-1,-1));
  fill.setPivotX(0f);fill.setScaleX(0f);
  track.addView(fill);box.addView(track);addGap(box,16);
  TextView skip=tv(t("এড়িয়ে যেতে চাপ দিন ›","Tap to skip ›"),12.5f,MUTED,true);
  skip.setGravity(Gravity.CENTER);box.addView(skip);
  root.addView(box);
  TextView ver=tv("v"+UpdateChecker.currentVersion(this),12,MUTED,true);
  ver.setGravity(Gravity.CENTER);
  FrameLayout.LayoutParams vp=new FrameLayout.LayoutParams(-1,-2);
  vp.gravity=Gravity.BOTTOM;vp.setMargins(0,0,0,dp(26));ver.setLayoutParams(vp);
  root.addView(ver);
  silenceClickSounds(root);setContentView(root);
  // Entrance: logo pops in, texts rise one after another
  ring.setAlpha(0f);ring.setScaleX(0.72f);ring.setScaleY(0.72f);
  ring.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(650)
   .setInterpolator(new android.view.animation.OvershootInterpolator(1.7f)).start();
  View[] rise={appName,welcome,tag,track,skip};
  for(int i=0;i<rise.length;i++){rise[i].setAlpha(0f);rise[i].setTranslationY(dp(18));
   rise[i].animate().alpha(1f).translationY(0f).setStartDelay(160L+i*130L)
    .setDuration(480).setInterpolator(new android.view.animation.DecelerateInterpolator()).start();}
  // Gentle breathing glow on the ring while the line fills
  android.animation.ObjectAnimator pulse=splashPulse=android.animation.ObjectAnimator.ofFloat(ring,"scaleX",1f,1.045f,1f);
  pulse.setDuration(1500);pulse.setStartDelay(700);
  pulse.setRepeatCount(android.animation.ValueAnimator.INFINITE);
  pulse.addUpdateListener(a->ring.setScaleY((Float)a.getAnimatedValue()));
  pulse.start();
  splashAnimator=android.animation.ValueAnimator.ofFloat(0f,1f);
  splashAnimator.setDuration(4500);
  splashAnimator.setInterpolator(new android.view.animation.DecelerateInterpolator(0.75f));
  splashAnimator.addUpdateListener(a->fill.setScaleX((Float)a.getAnimatedValue()));
  splashAnimator.addListener(new android.animation.AnimatorListenerAdapter(){
   public void onAnimationEnd(android.animation.Animator an){
    if(!splashFinishing)finishWelcomeSplash(root,box,pulse,next,false);}});
  splashAnimator.start();
  root.setOnClickListener(v->{if(splashFinishing)return;
   if(splashAnimator!=null){splashAnimator.removeAllListeners();splashAnimator.cancel();}
   fill.setScaleX(1f);
   finishWelcomeSplash(root,box,pulse,next,true);});}
 void finishWelcomeSplash(View root,View box,android.animation.ObjectAnimator pulse,Runnable next,boolean skipped){
  if(splashFinishing)return;splashFinishing=true;
  try{pulse.cancel();}catch(Exception ignored){}splashPulse=null;
  if(splashAnimator!=null){splashAnimator.removeAllListeners();splashAnimator=null;}
  // Beautiful transition: splash gently grows and fades away, then
  // the next screen (Intro / Lock / restored game / Home) fades and
  // rises into place.
  box.animate().alpha(0f).scaleX(1.07f).scaleY(1.07f).translationY(-dp(14))
   .setDuration(skipped?220:480)
   .setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator())
   .withEndAction(()->{
    if(isFinishing()||isDestroyed())return;
    splashShowing=false;
    next.run();
    try{ViewGroup content=(ViewGroup)findViewById(android.R.id.content);
     if(content!=null&&content.getChildCount()>0){View nv=content.getChildAt(0);
      nv.setAlpha(0f);nv.setTranslationY(dp(20));
      nv.animate().alpha(1f).translationY(0f).setDuration(460)
       .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();}}
    catch(Exception ignored){}
    if(activityResumed)handleResume();}).start();}
 protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);
  out.putBoolean("unlocked",unlocked);out.putString("screen",screen);out.putString("tab",tab);
  out.putBoolean("member_flipped",memberCardFlipped);
  out.putInt("s_partial",sPartialBase);out.putInt("q_partial",qPartialBase);
  out.putInt("r_partial",rPartialBase);
  out.putBoolean("q_life_used",qLifeUsedThis);
  // Snake
  StringBuilder sb=new StringBuilder();for(Point pt:snake)sb.append(pt.x).append(",").append(pt.y).append(";");
  out.putString("snake_body",sb.toString());out.putInt("snake_food_x",food.x);out.putInt("snake_food_y",food.y);
  out.putInt("snake_dir",sDir);out.putInt("snake_next",sNextDir);out.putInt("snake_score",sScore);
  out.putInt("snake_speed",sSpeed);out.putBoolean("snake_running",sRunning&&!sOver);
  out.putInt("snake_food_kind",sFoodKind);out.putBoolean("snake_food_special",sFoodSpecial);
  out.putInt("snake_food_eaten",sFoodEaten);out.putInt("snake_since_special",sSinceSpecial);
  out.putInt("snake_next_special",sNextSpecialIn);out.putInt("snake_grow_pending",sGrowPending);
  out.putBoolean("snake_over",sOver);out.putBoolean("snake_recorded",sRecorded);out.putInt("snake_lives_used",sLivesUsed);
  // Quiz (question text identifies it in the source pool)
  StringBuilder qb=new StringBuilder();for(QuizData.Q q:qRound)qb.append(q.qEn).append("\u0001");
  out.putString("quiz_questions",qb.toString());out.putString("quiz_category",qCategory);
  out.putBoolean("quiz_hard",qHard);out.putInt("quiz_idx",qIdx);out.putInt("quiz_score",qScore);
  out.putInt("quiz_correct",qCorrect);out.putInt("quiz_time",qTime);
  out.putBoolean("quiz_life",qLife);out.putBoolean("quiz_recorded",qRecorded);
  out.putBoolean("quiz_answered",qAnswered);
  // Tic Tac Toe
  StringBuilder tb=new StringBuilder();for(int v:ttt)tb.append(v);
  out.putString("ttt_board",tb.toString());out.putInt("ttt_turn",tttTurn);
  out.putInt("ttt_mode",tttMode);out.putInt("ttt_diff",tttDiff);
  out.putInt("ttt_human",tttHuman);out.putInt("ttt_first",tttFirst);
  out.putInt("ttt_round",tttRound);out.putInt("ttt_xside",tttXSide);
  out.putInt("ttt_size",tttSize);
  out.putBoolean("ttt_await",tttAwaitStart);
  out.putBoolean("ttt_over",tttOver);out.putInt("ttt_lives_used",tttLivesUsed);
  // Car Racing
  out.putInt("racing_mode",rMode);out.putInt("racing_score",rScore);
  out.putInt("racing_coins",rCoins);out.putInt("racing_overtaken",rOvertaken);
  out.putFloat("racing_distance",rDistance);out.putFloat("racing_carx",carX);
  out.putLong("racing_elapsed_ms",rElapsedMs);
  out.putInt("racing_bank_truck_ms",rBankTruckMs);
  out.putLong("racing_next_bank_truck_at_ms",rNextBankTruckAtMs);
  out.putFloat("racing_offset",roadOffset);out.putFloat("racing_ramp",rRamp);
  out.putBoolean("racing_running",rRunning&&!rOver);
  out.putBoolean("racing_over",rOver);out.putBoolean("racing_recorded",rRecorded);out.putInt("racing_lives_used",rLivesUsed);
  out.putFloat("racing_fuel",rFuel);out.putInt("racing_fuel_ms",rFuelMs);
  out.putBoolean("racing_fuel_warned",rFuelWarned);
  StringBuilder fb=new StringBuilder();
  for(TrafficCar it:traffic)fb.append(it.x).append(",").append(it.y).append(",")
   .append(it.rel).append(",").append(it.color).append(",")
   .append(it.coin?1:0).append(",").append(it.counted?1:0).append(",").append(it.type)
     .append(",").append(it.bag?1:0).append(",").append(it.coinValue)
     .append(",").append(it.droppedBag?1:0).append(",").append(it.announced?1:0)
     .append(",").append(it.bankDueMs).append(",").append(it.fuel?1:0)
     .append(",").append((it.police?1:0)|(it.rival?2:0)|(it.lucky?4:0)
      |(it.turbo?8:0)|(it.magnet?16:0)|(it.shield?32:0)|(it.freeze?64:0)
      |(it.diamond?128:0)|(it.doublePts?256:0)|(it.slow?512:0)
      |(it.mystery?1024:0)|(it.target?2048:0)|(it.ramp?4096:0))
     .append(",").append(it.variant).append(",").append(it.rivalIdx).append(";");
  out.putString("racing_traffic",fb.toString());
  out.putBoolean("racing_race_mode",rRaceMode);
  out.putBoolean("racing_race_finished",rRaceFinished);
  out.putInt("racing_weather",rWeather);out.putInt("racing_map",rMap);}
 boolean restoreInstanceState(Bundle b){
  memberCardFlipped=b.getBoolean("member_flipped",false);
  sPartialBase=b.getInt("s_partial",0);qPartialBase=b.getInt("q_partial",0);
  rPartialBase=b.getInt("r_partial",0);
  qLifeUsedThis=b.getBoolean("q_life_used",false);
  // Only stay unlocked across process death inside the auto-lock window.
  if(b.getBoolean("unlocked",false)&&hasLock()){
   int mins=sp().getInt("auto_lock_min",0);
   unlocked=mins>0&&System.currentTimeMillis()-sp().getLong("last_active",0)<mins*60000L;
  }else unlocked=b.getBoolean("unlocked",false)||!hasLock();
  if(hasLock()&&!unlocked)return false;
  String scr=b.getString("screen","home");
  try{
   if("snake".equals(scr)){snake.clear();
    for(String part:b.getString("snake_body","").split(";")){if(part.isEmpty())continue;
     String[] xy=part.split(",");snake.add(new Point(Integer.parseInt(xy[0]),Integer.parseInt(xy[1])));}
    if(snake.isEmpty())return false;
    food=new Point(b.getInt("snake_food_x",14),b.getInt("snake_food_y",10));
    sDir=b.getInt("snake_dir",1);sNextDir=b.getInt("snake_next",sDir);sScore=b.getInt("snake_score",0);
    sSpeed=Math.max(0,Math.min(3,b.getInt("snake_speed",1)));sOver=b.getBoolean("snake_over",false);
    sRecorded=b.getBoolean("snake_recorded",false);sPaused=true;sRunning=false;
    sFoodKind=Math.max(0,Math.min(3,b.getInt("snake_food_kind",0)));
    sFoodSpecial=b.getBoolean("snake_food_special",false);
    sFoodEaten=b.getInt("snake_food_eaten",0);sSinceSpecial=b.getInt("snake_since_special",0);
    sNextSpecialIn=Math.max(3,Math.min(4,b.getInt("snake_next_special",3)));
    sGrowPending=Math.max(0,b.getInt("snake_grow_pending",0));
    sLivesUsed=Math.max(0,b.getInt("snake_lives_used",0));sLifeGraceUntilMs=0;
    showSnakeKeep(false);sPaused=b.getBoolean("snake_running",false)&&!sOver;
    if(sPaused){sRunning=true;refreshSnakeToggle();
     if(snakeBoard!=null)snakeBoard.invalidate();}
    return true;}
   if("tictactoe".equals(scr)){String bd=b.getString("ttt_board","000000000");
    tttSize=Math.max(3,Math.min(6,b.getInt("ttt_size",3)));
    java.util.Arrays.fill(ttt,0);
    for(int i=0;i<Math.min(tttCells(),bd.length());i++)
     ttt[i]=Character.getNumericValue(bd.charAt(i));
    tttTurn=b.getInt("ttt_turn",1);tttMode=b.getInt("ttt_mode",0);tttDiff=b.getInt("ttt_diff",1);
    tttHuman=b.getInt("ttt_human",1);tttFirst=b.getInt("ttt_first",3);
    tttRound=Math.max(1,b.getInt("ttt_round",1));tttXSide=b.getInt("ttt_xside",tttHuman);
    tttOver=b.getBoolean("ttt_over",false);tttRecorded=tttOver;
    tttLivesUsed=Math.max(0,b.getInt("ttt_lives_used",0));
    tttWinner=tttWinnerOf(ttt);tttWinLine=tttWinLineOf(ttt);
    tttBusy=false;tttMoveGen++;
    tttAwaitStart=(b.getBoolean("ttt_await",false)||tttMoves()>0)&&!tttOver;
    showTicTacToeKeep();return true;}
   if("racing".equals(scr)){rMode=Math.max(0,Math.min(3,b.getInt("racing_mode",0)));
    if(rMode==3&&!hasTier(Gold.TIER_RACING_EXTREME))rMode=1;
    rScore=b.getInt("racing_score",0);rCoins=b.getInt("racing_coins",0);
    rOvertaken=b.getInt("racing_overtaken",0);rDistance=b.getFloat("racing_distance",0);
    carX=b.getFloat("racing_carx",0.5f);roadOffset=b.getFloat("racing_offset",0);
    rElapsedMs=Math.max(0,b.getLong("racing_elapsed_ms",0));
    int legacyBankDelay=b.containsKey("racing_bank_truck_ms")
     ?clampBankTruckDelay(b.getInt("racing_bank_truck_ms",0)):-1;
    long savedNextBankDue=b.getLong(
     "racing_next_bank_truck_at_ms",0);
    rRamp=b.getFloat("racing_ramp",0);rOver=b.getBoolean("racing_over",false);
    rRecorded=b.getBoolean("racing_recorded",false);
    rLivesUsed=Math.max(0,b.getInt("racing_lives_used",0));rLifeGraceUntilMs=0;
    rFuel=Math.max(0f,Math.min(FUEL_MAX,b.getFloat("racing_fuel",FUEL_MAX)));
    rFuelMs=Math.max(0,b.getInt("racing_fuel_ms",nextFuelCanDelayMs()));
    rFuelWarned=b.getBoolean("racing_fuel_warned",false);traffic.clear();
    for(String part:b.getString("racing_traffic","").split(";")){if(part.isEmpty())continue;
     String[] f=part.split(",");if(f.length<6)continue;
     TrafficCar it=new TrafficCar(Float.parseFloat(f[0]),Float.parseFloat(f[1]),
      Float.parseFloat(f[2]),Integer.parseInt(f[3]),"1".equals(f[4]));
     it.counted="1".equals(f[5]);
     if(f.length>6)it.type=Math.max(0,Math.min(3,Integer.parseInt(f[6])));
     if(f.length>10){it.bag="1".equals(f[7]);
      it.coinValue=Math.max(1,Integer.parseInt(f[8]));
      it.droppedBag="1".equals(f[9]);it.announced="1".equals(f[10]);
      if(it.droppedBag)it.doorStartMs=1;
      if(f.length>11)it.bankDueMs=Math.max(0,Long.parseLong(f[11]));
      if(f.length>12)it.fuel="1".equals(f[12]);
      if(f.length>13){int fl=Integer.parseInt(f[13]);
       it.police=(fl&1)!=0;it.rival=(fl&2)!=0;it.lucky=(fl&4)!=0;
       it.turbo=(fl&8)!=0;it.magnet=(fl&16)!=0;it.shield=(fl&32)!=0;
       it.freeze=(fl&64)!=0;it.diamond=(fl&128)!=0;it.doublePts=(fl&256)!=0;
       it.slow=(fl&512)!=0;it.mystery=(fl&1024)!=0;it.target=(fl&2048)!=0;
       it.ramp=(fl&4096)!=0;}
      if(f.length>14)it.variant=Math.max(0,Integer.parseInt(f[14]));
      if(f.length>15)it.rivalIdx=Integer.parseInt(f[15]);}
     traffic.add(it);}
    assignMissingRivalIdx();
    rRaceMode=b.getBoolean("racing_race_mode",
     sp().getBoolean("racing_race_mode",false));
    rRaceFinished=b.getBoolean("racing_race_finished",false);
    rWeather=Math.max(0,Math.min(3,b.getInt("racing_weather",
     sp().getInt("racing_weather",0))));
    rMap=Math.max(0,Math.min(4,b.getInt("racing_map",
     sp().getInt("racing_map",0))));
    normalizeBankTruckSchedule(legacyBankDelay,savedNextBankDue);
    rRunning=b.getBoolean("racing_running",false)&&!rOver;rPaused=rRunning;
    int keepRMode=rMode;showRacing();rMode=keepRMode;rRunMode=keepRMode;
    rRunning=b.getBoolean("racing_running",false)&&!rOver;rPaused=rRunning;
    refreshRacingToggle();
    if(racingInfoTv!=null)racingInfoTv.setText(racingInfoText());
    if(racingBoard!=null)racingBoard.invalidate();return true;}
  }catch(Exception ignored){return false;}
  return false;}
 void maybeAskNotificationPermission(){
  if(Build.VERSION.SDK_INT<33||!sp().getBoolean("notifications",true))return;
  if(checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
   ==android.content.pm.PackageManager.PERMISSION_GRANTED)return;
  if(sp().getBoolean("notif_perm_asked",false))return;
  sp().edit().putBoolean("notif_perm_asked",true).apply();
  requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},201);}
 protected void onPause(){super.onPause();activityResumed=false;
  if(splashShowing&&splashAnimator!=null&&splashAnimator.isRunning())splashAnimator.pause();
  if(splashShowing&&splashPulse!=null&&splashPulse.isRunning())splashPulse.pause();
  updatePopupShown=false;handler.removeCallbacks(updateTick);
  if(hasLock())getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  if(externalLaunch&&externalLaunchAt==0)externalLaunchAt=System.currentTimeMillis();
  if(!externalLaunch)sp().edit().putLong("last_active",System.currentTimeMillis()).apply();
  if("quiz".equals(screen)&&!qAnswered&&!qPaused&&qIdx<qRound.size()){qPaused=true;bgPausedQuiz=true;qPauseLeftMs=Math.max(0,qDeadlineMs-System.currentTimeMillis());}
  saveScrollPosition();saveCurrentGame();
  if(sRunning&&!sOver){sPaused=true;handler.removeCallbacks(snakeTick);refreshSnakeToggle();if(snakeBoard!=null)snakeBoard.invalidate();}
  if(rRunning&&!rOver){rPaused=true;clearRaceControls();refreshRacingToggle();if(racingBoard!=null)racingBoard.invalidate();}
  handler.removeCallbacks(quizTick);handler.removeCallbacks(racingTick);
  stopTiltSensor();tttMoveGen++;tttBusy=false;
  handler.removeCallbacks(quizBankTick);
  pauseBackgroundSong();stopPreview();stopGameSounds();}
 protected void onResume(){super.onResume();activityResumed=true;
  // Welcome splash is showing: just resume its progress line. All
  // normal resume work (auto-lock, dialogs, update check) runs via
  // handleResume() once the splash hands over to the existing flow.
  if(splashShowing){if(splashAnimator!=null&&splashAnimator.isPaused())splashAnimator.resume();
   if(splashPulse!=null&&splashPulse.isPaused())splashPulse.resume();return;}
  handleResume();}
 void handleResume(){palette();
  boolean returningExternal=externalLaunch;externalLaunch=false;
  long externalElapsed=externalLaunchAt>0?System.currentTimeMillis()-externalLaunchAt:0;externalLaunchAt=0;
  if(sp().getBoolean("pending_gold_email",false))pendingGoldEmail=true;
  boolean willLock=unlocked&&hasLock()&&!"lock".equals(screen)
   &&(sp().getInt("auto_lock_min",0)==0
    ||(sp().getInt("auto_lock_min",0)>0
     &&(returningExternal?externalElapsed:System.currentTimeMillis()-sp().getLong("last_active",0))
        >=sp().getInt("auto_lock_min",0)*60000L));
  if(pendingGoldEmail&&unlocked&&!willLock&&!"lock".equals(screen)&&!"intro".equals(screen)
     &&!"locksetup".equals(screen)&&!"splash".equals(screen)){
   pendingGoldEmail=false;sp().edit().remove("pending_gold_email").apply();
   premiumDialog(t("✉️ Email পাঠিয়েছেন?","✉️ Did you send the email?"),
    t("Email পাঠিয়ে থাকলে হ্যাঁ চাপুন — তারপর Code বসানোর ধাপ (ধাপ ২) আসবে। না পাঠালে ধাপ ১-এই থাকবেন।",
     "If you sent it, tap Yes — then step 2 (enter code) appears. If not, you stay on step 1."),
    new String[]{t("✅ হ্যাঁ, পাঠিয়েছি","✅ Yes, sent"),t("না, পাঠাইনি","No, not yet")},
    new int[]{0,1},
    new Runnable[]{()->{sp().edit().putBoolean("gold_requested",true).apply();showGold();},null},true);}
  if(unlocked&&hasLock()&&!"lock".equals(screen)){
   int mins=sp().getInt("auto_lock_min",0);
   long threshold=mins<0?Long.MAX_VALUE:mins==0?0L:mins*60000L;
   long away=returningExternal?externalElapsed:System.currentTimeMillis()-sp().getLong("last_active",0);
   if(away>=threshold){unlocked=false;stopTimers();pauseBackgroundSong();dismissAllDialogs();showLock();return;}}
  if(returningExternal)sp().edit().putLong("last_active",System.currentTimeMillis()).apply();
  if(unlocked)maybeAskNotificationPermission();
  if(unlocked)startBackgroundSong();
  if("racing".equals(screen)&&rRunning&&!rPaused&&!rOver){handler.removeCallbacks(racingTick);handler.postDelayed(racingTick,16);}
  // Returning to a paused game: Continue button + status line above it.
  if("racing".equals(screen))refreshRacingToggle();
  if("snake".equals(screen))refreshSnakeToggle();
  if("tictactoe".equals(screen))refreshTttToggle();
  // If it is the Computer's turn when returning, it moves on its own.
  if("tictactoe".equals(screen)&&!tttAwaitStart&&tttMode==0&&!tttOver&&tttTurn!=tttHuman)
   scheduleComputerMove();
  maybeUpdatePopup();backgroundUpdateCheck(true);
  handler.removeCallbacks(updateTick);handler.postDelayed(updateTick,15*60000L);}
 void collectEditTexts(View v,List<EditText> out){
  if(v instanceof EditText)out.add((EditText)v);
  if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;
   for(int i=0;i<g.getChildCount();i++)collectEditTexts(g.getChildAt(i),out);}}
 public void onConfigurationChanged(android.content.res.Configuration cfg){super.onConfigurationChanged(cfg);palette();
  if(splashShowing||!unlocked||"lock".equals(screen)||"intro".equals(screen)||"locksetup".equals(screen))return;
  // Preserve unsaved typed input (profile, Gold code, password, bug
  // report, plate name...) across rotation/font/density changes.
  List<EditText> before=new ArrayList<>();
  collectEditTexts(getWindow().getDecorView(),before);
  List<String> typed=new ArrayList<>();
  for(EditText e:before)typed.add(e.getText().toString());
  String screenBefore=screen;
  switch(screen){
   case "snake":showSnakeKeep(sRunning&&!sPaused);break;
   case "tictactoe":showTicTacToeKeep();break;
   case "racing":{boolean r=rRunning,p=rPaused;showRacing();rRunning=r;rPaused=p;
    refreshRacingToggle();
    if(racingInfoTv!=null)racingInfoTv.setText(racingInfoText());
    if(racingBoard!=null)racingBoard.invalidate();
    handler.removeCallbacks(racingTick);if(r&&!p&&!rOver)handler.postDelayed(racingTick,16);break;}
   case "setup_snake":case "setup_tictactoe":case "setup_racing":
   case "setup_memory":showGameSetup(setupGame);break;
   case "memory":showMemoryGame(false);break;
   case "memorycollection":showMemoryCollection();break;
   case "spin":showSpinWheel();break;
   case "garage":showGarage(garageReturnScreen);break;
   case "coinshop":showCoinShop(shopReturnScreen);break;
   case "leaderboard":showLeaderboard();break;
   case "games":showGames();break;case "stats":showStats();break;
   case "profile":showProfile();break;case "settings":showSettings();break;
   case "badges":showBadges();break;case "gold":showGold();break;
   case "appearance":showAppearance();break;case "sound":showSound();break;
   case "backup":showBackup();break;case "update":showUpdate();break;
   case "language":showLanguage();break;case "notifications":showNotifications();break;
   case "security":showSecurity();break;case "features":showFeatures();break;
   case "privacy":showPrivacy();break;case "developer":showDeveloper();break;
   case "bug":showBugReport();break;case "editprofile":showEditProfile();break;
   case "major":showMajorHub();break;case "events":showGameEvents();break;
   case "quizstart":showQuizStart();break;
   default:if(screen.startsWith("major_"))
     showMajorPage(screen.substring(6));else showHome();}
  if(screenBefore.equals(screen)&&!typed.isEmpty()){
   List<EditText> after=new ArrayList<>();
   collectEditTexts(getWindow().getDecorView(),after);
   for(int i=0;i<Math.min(typed.size(),after.size());i++)
    if(!typed.get(i).isEmpty())after.get(i).setText(typed.get(i));}}
 protected void onDestroy(){stopBackgroundSong();
  try{if(splashAnimator!=null)splashAnimator.cancel();}catch(Exception ignored){}
  try{if(splashPulse!=null)splashPulse.cancel();}catch(Exception ignored){}
  try{if(effectPlayer!=null)effectPlayer.release();}catch(Exception ignored){}stopPreview();
  super.onDestroy();}
 public void onBackPressed(){
  // Lock / first-run intro / splash can never be bypassed with
  // Back; it only backgrounds the app (never finishes it here).
  if(splashShowing||"lock".equals(screen)||"locksetup".equals(screen)){
   moveTaskToBack(true);return;}
  if("intro".equals(screen)){
   if(introPage>0)showIntro(introPage-1,introReplay);
   else if(introReplay)showProfile();
   else moveTaskToBack(true);
   return;}
  // In a game Back pauses and opens the Pause menu (Resume /
  // Exit to Setup / Exit to Home) — it never leaves the game
  // or exits the app directly. Back inside Pause resumes.
  if(isGameScreen()){showGameOptions(screen);return;}
  // The app exits ONLY from Home with an empty history stack.
  // Home reached from another page (tab/logo/Pause) still has that
  // page in the stack, so Back returns to it; everywhere else Back
  // pops the exact previous screen, or Home when there is none.
  // finish() (not super.onBackPressed()) so the predictive-back
  // callback above can never re-enter this method.
  if("home".equals(screen)){
   while(!navHistory.isEmpty()){
    String t=navKeyFor(navHistory.get(navHistory.size()-1));
    if(t!=null&&!t.equals(screen))break;
    navHistory.remove(navHistory.size()-1);}
   if(navHistory.isEmpty()){finish();return;}}
  goBack();}
 /** Award already-earned progress once when leaving a game early. */
 void collectPartialPoints(){
  // Collect progress so far without ending the game: finishing later
  // only pays the remaining difference (no double points).
  try{
   if("snake".equals(screen)&&!sOver&&sScore>0){
    int base=sScore/5+5; // small points: 2/food + 5
    if(base>sPartialBase){int earned=recordGame("snake",sScore,base-sPartialBase,false);
     sPartialBase=base;
     toast(t("🐍 Snake Points জমা হয়েছে +","🐍 Snake points collected +")+num(earned));}}
   else if("racing".equals(screen)&&!rOver&&rScore>0){
    int base=rScore/10; // small points (score/10)
    if(base>rPartialBase){int earned=recordGame("racing",rScore,base-rPartialBase,false);
     rPartialBase=base;
     toast(t("🏎️ Car Racing Points জমা হয়েছে +","🏎️ Car Racing points collected +")+num(earned));}}
  }catch(Exception ignored){}saveCurrentGame();}

 // ---------- Continue Game / New Game (user rule) ----------
 // In-progress state is persisted in prefs when leaving a game or when
 // the app pauses, so it survives process death / app restart. Entering
 // a game with a saved state offers Continue (exact restore, partial
 // points base kept so nothing double-counts) or New Game (saved state
 // cleared; partial points already collected stay collected).
 void clearSavedGame(String g){sp().edit().remove("save_"+g).apply();}
 boolean hasSavedGame(String g){return !sp().getString("save_"+g,"").isEmpty();}
 void saveCurrentGame(){
  try{SharedPreferences.Editor e=sp().edit();
   if("snake".equals(screen)&&!sOver&&(sScore>0||snake.size()>3)){
    StringBuilder sb=new StringBuilder();
    for(Point pt:snake)sb.append(pt.x).append(",").append(pt.y).append(";");
    e.putString("save_snake",sb+"|"+food.x+","+food.y+"|"+sDir+"|"+sNextDir+"|"
     +sScore+"|"+sSpeed+"|"+sPartialBase+"|"+sFoodKind+"|"+(sFoodSpecial?1:0)
     +"|"+sFoodEaten+"|"+sSinceSpecial+"|"+sNextSpecialIn+"|"+sGrowPending
     +"|"+sLivesUsed+"|"+sCoinsRun+"|"+sCombo+"|"+sBestComboRun
     +"|"+snakeMapIdx()+"|"+snakeObstacleIdx()+"|"+(snakeWrapOn()?1:0));}
   else if("tictactoe".equals(screen)&&!tttOver&&tttMoves()>0){
    StringBuilder sb=new StringBuilder();for(int v:ttt)sb.append(v);
    e.putString("save_tictactoe",sb+"|"+tttTurn+"|"+tttMode+"|"+tttDiff
     +"|"+tttHuman+"|"+tttFirst+"|"+tttRound+"|"+tttXSide+"|"+tttLivesUsed+"|"+tttSize
     +"|"+tttTreasureCell+"|"+(tttChampion?1:0)+"|"+(tttMysteryPending?1:0)
     +"|"+tttStreak+"|"+tttTourYou+"|"+tttTourComp+"|"+tttTourDraw);}
   else if("racing".equals(screen)&&!rOver&&(rScore>0||rDistance>30)){
    StringBuilder sb=new StringBuilder();
    for(TrafficCar it:traffic)sb.append(it.x).append(",").append(it.y).append(",")
     .append(it.rel).append(",").append(it.color).append(",")
     .append(it.coin?1:0).append(",").append(it.counted?1:0).append(",").append(it.type)
     .append(",").append(it.bag?1:0).append(",").append(it.coinValue)
     .append(",").append(it.droppedBag?1:0).append(",").append(it.announced?1:0)
     .append(",").append(it.bankDueMs).append(",").append(it.fuel?1:0)
     .append(",").append((it.police?1:0)|(it.rival?2:0)|(it.lucky?4:0)
      |(it.turbo?8:0)|(it.magnet?16:0)|(it.shield?32:0)|(it.freeze?64:0)
      |(it.diamond?128:0)|(it.doublePts?256:0)|(it.slow?512:0)
      |(it.mystery?1024:0)|(it.target?2048:0)|(it.ramp?4096:0))
     .append(",").append(it.variant).append(",").append(it.rivalIdx).append(";");
    e.putString("save_racing",rMode+"|"+rScore+"|"+rCoins+"|"+rOvertaken+"|"
     +rDistance+"|"+carX+"|"+rPartialBase+"|"+sb+"|"+rElapsedMs+"|"
     +roadOffset+"|"+rSpeedFrac+"|"+rBankTruckMs
     +"|"+rNextBankTruckAtMs+"|"+rLivesUsed
     +"|"+rFuel+"|"+rFuelMs+"|"+(rFuelWarned?1:0)+"|"+rBonusScore
     +"|"+rWeather+"|"+rMap+"|"+(rRaceMode?1:0)+"|"+(rRaceFinished?1:0)
     +"|"+rCombo+"|"+rComboUntilMs+"|"+rTurboUntilMs+"|"+rMagnetUntilMs
     +"|"+rShieldUntilMs+"|"+rFreezeUntilMs+"|"+rDoubleUntilMs
     +"|"+rSlowUntilMs+"|"+rPoliceSpeedMs+"|"+rPoliceCoolUntilMs
     +"|"+rWanted+"|"+rEscapePct+"|"+rRobProgress+"|"+rCatchProgress
     +"|"+rMissionOvertaken+"|"+rMissionCoins+"|"+rMissionDist);}
   else if("memory".equals(screen)&&!memOver&&memMoves>0){
    StringBuilder deck=new StringBuilder(),done=new StringBuilder();
    for(int i=0;i<memDeck.size();i++){if(i>0)deck.append(",");deck.append(memDeck.get(i));
     done.append(memDone[i]?"1":"0");}
    e.putString("save_memory",deck+"|"+done+"|"+memMode+"|"+memBoard+"|"+memDiff
     +"|"+memMoves+"|"+memPairs+"|"+memCombo+"|"+memBestCombo+"|"+memElapsedSec
     +"|"+memTimeLeft+"|"+memLivesUsed+"|"+memScore+"|"+memGolden+"|"+memTreasure);}
   else if("snake".equals(screen))e.remove("save_snake");
   else if("tictactoe".equals(screen))e.remove("save_tictactoe");
   else if("racing".equals(screen))e.remove("save_racing");
   else if("memory".equals(screen))e.remove("save_memory");
   e.apply();}catch(Exception ignored){}}
 String savedSummary(String g){
  try{String[] f=sp().getString("save_"+g,"").split("\\|",-1);
   switch(g){
    case "snake":return t("Score ","Score ")+num(Integer.parseInt(f[4]))
      +t(" • সাপের দৈর্ঘ্য "," • Snake length ")+num(f[0].split(";").length);
    case "memory":return t("জোড়া মিলেছে ","Pairs matched ")+num(Integer.parseInt(f[6]))
      +t(" • চাল "," • Moves ")+num(Integer.parseInt(f[5]));
    case "tictactoe":return t("চাল হয়েছে ","Moves played ")+num(f[0].replace("0","").length())
      +" • "+("1".equals(f[2])?t("২ জন খেলোয়াড়","2 players"):t("Computer-এর বিপক্ষে","Vs computer"));
    default:return t("Score ","Score ")+num(Integer.parseInt(f[1]))
      +t(" • দূরত্ব "," • Distance ")+num((int)Float.parseFloat(f[4]))+t(" মিটার"," m")
      +" • 🪙 "+num(Integer.parseInt(f[2]))
      +(f.length>14?" • ⛽ "+num(Math.round(Float.parseFloat(f[14])))+"%":"");}}
  catch(Exception ex){return "";}}
 void enterGame(String g){dismissAllDialogs();
  if(!hasSavedGame(g)){openGameFresh(g);return;}
  String icon="tictactoe".equals(g)?"❌⭕":"snake".equals(g)?"🐍"
   :"memory".equals(g)?"🧠":"🏎️";
  String name="tictactoe".equals(g)?"Tic Tac Toe":"snake".equals(g)?"Snake"
   :"memory".equals(g)?"Memory Match":"Car Racing";
  LinearLayout box=col();box.setGravity(Gravity.CENTER_HORIZONTAL);
  LinearLayout iconRow=row();iconRow.setGravity(Gravity.CENTER);
  Views.GameArt preview=new Views.GameArt(this,g,ACCENT);
  preview.setLayoutParams(new LinearLayout.LayoutParams(dp(150),dp(104)));
  preview.setContentDescription(name);iconRow.addView(preview);
  box.addView(iconRow);
  addGap(box,10);
  // Saved-state stats as neat gold-bordered chips/rows.
  for(String part:savedSummary(g).split(" • ")){
   if(part.trim().isEmpty())continue;
   TextView chipTv=tv("✦  "+part.trim(),14.5f,TEXT,true);
   chipTv.setGravity(Gravity.CENTER);chipTv.setSingleLine(false);
   chipTv.setPadding(dp(12),dp(8),dp(12),dp(8));
   chipTv.setBackground(bg(lightMode()?0xFFFFFFFF:CARD2,999,1,0xFFFFD700));
   LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);
   cp.setMargins(dp(6),0,dp(6),dp(7));chipTv.setLayoutParams(cp);
   box.addView(chipTv);}
  TextView q=tv(t("আগের জায়গা থেকে চালিয়ে যাবেন, নাকি নতুন খেলা শুরু করবেন?",
   "Continue where you left off, or start a new game?"),14.5f,MUTED);
  q.setGravity(Gravity.CENTER);q.setPadding(0,dp(4),0,0);box.addView(q);
  premiumDialog(name,
   t("⏸ আগের খেলাটা মাঝপথে আছে","⏸ Your previous game is in progress"),box,
   new String[]{t("▶ Continue Game — আগের জায়গা থেকে","▶ Continue Game"),
    t("🆕 New Game — নতুন খেলা","🆕 New Game"),
    t("✕ বাতিল (Cancel)","✕ Cancel")},
   new int[]{0,1,2},
   new Runnable[]{()->continueSavedGame(g),
    ()->{clearSavedGame(g);openGameFresh(g);},null},true);}
 boolean setupFresh=false;
 void openGameFresh(String g){
  if("racing".equals(g))rPartialBase=0;
  setupFresh=true;showGameSetup(g);}
 void continueSavedGame(String g){
  try{String[] f=sp().getString("save_"+g,"").split("\\|",-1);
   if("memory".equals(g)){restoreMemory(f);return;}
   if("snake".equals(g)){snake.clear();
    for(String part:f[0].split(";")){if(part.isEmpty())continue;
     String[] xy=part.split(",");snake.add(new Point(Integer.parseInt(xy[0]),Integer.parseInt(xy[1])));}
    String[] fd=f[1].split(",");food=new Point(Integer.parseInt(fd[0]),Integer.parseInt(fd[1]));
    sDir=Integer.parseInt(f[2]);sNextDir=Integer.parseInt(f[3]);
    sScore=Integer.parseInt(f[4]);sSpeed=Math.max(0,Math.min(3,Integer.parseInt(f[5])));
    if(snake.isEmpty())throw new IllegalStateException("empty snake");
    sDir=Math.max(0,Math.min(3,sDir));sNextDir=Math.max(0,Math.min(3,sNextDir));
    sPartialBase=Integer.parseInt(f[6]);sOver=false;sRecorded=false;
    sFoodKind=f.length>7?Math.max(0,Math.min(3,Integer.parseInt(f[7]))):0;
    sFoodSpecial=f.length>8&&"1".equals(f[8]);
    sFoodEaten=f.length>9?Integer.parseInt(f[9]):sScore/10;
    sSinceSpecial=f.length>10?Integer.parseInt(f[10]):0;
    sNextSpecialIn=f.length>11?Math.max(3,Math.min(4,Integer.parseInt(f[11]))):3;
    sGrowPending=f.length>12?Math.max(0,Integer.parseInt(f[12])):0;
    sLivesUsed=f.length>13?Math.max(0,Integer.parseInt(f[13])):0;sLifeGraceUntilMs=0;
    int keepCoins=f.length>14?Integer.parseInt(f[14]):0;
    int keepCombo=f.length>15?Integer.parseInt(f[15]):0;
    int keepBestCombo=f.length>16?Integer.parseInt(f[16]):0;
    if(f.length>17)sp().edit().putInt("snake_map",Integer.parseInt(f[17]))
     .putInt("snake_obstacles",f.length>18?Integer.parseInt(f[18]):0)
     .putBoolean("snake_wrap",f.length>19&&"1".equals(f[19])).apply();
    showSnakeKeep(false);sCoinsRun=keepCoins;sCombo=keepCombo;
    sBestComboRun=keepBestCombo;sPaused=true;sRunning=true;refreshSnakeToggle();
    if(snakeBoard!=null)snakeBoard.invalidate();return;}
   if("tictactoe".equals(g)){
    tttSize=f.length>9?Math.max(3,Math.min(6,Integer.parseInt(f[9]))):3;
    java.util.Arrays.fill(ttt,0);
    for(int i=0;i<Math.min(tttCells(),f[0].length());i++)
     ttt[i]=Character.getNumericValue(f[0].charAt(i));
    tttTurn=Integer.parseInt(f[1]);tttMode=Integer.parseInt(f[2]);tttDiff=Integer.parseInt(f[3]);
    if(f.length>6){tttHuman=Integer.parseInt(f[4]);tttFirst=Integer.parseInt(f[5]);tttRound=Integer.parseInt(f[6]);}
    tttXSide=f.length>7?Integer.parseInt(f[7]):tttHuman;
    tttLivesUsed=f.length>8?Math.max(0,Integer.parseInt(f[8])):0;
    tttOver=false;tttRecorded=false;tttWinner=0;tttWinLine=-1;tttHint=-1;
    tttMoveHistory.clear();tttPartialBase=0;tttDeathPoints=0;
    tttAwaitStart=tttMoves()>0;tttBusy=false;tttMoveGen++;
    tttTreasureCell=f.length>10?Integer.parseInt(f[10]):-1;
    tttChampion=f.length>11&&"1".equals(f[11]);
    tttMysteryPending=f.length>12&&"1".equals(f[12]);
    tttStreak=f.length>13?Integer.parseInt(f[13]):0;
    tttTourYou=f.length>14?Integer.parseInt(f[14]):0;
    tttTourComp=f.length>15?Integer.parseInt(f[15]):0;
    tttTourDraw=f.length>16?Integer.parseInt(f[16]):0;
    showTicTacToeKeep();return;}
   rMode=Math.max(0,Math.min(3,Integer.parseInt(f[0])));
   rScore=Integer.parseInt(f[1]);
   rCoins=Integer.parseInt(f[2]);rOvertaken=Integer.parseInt(f[3]);
   rDistance=Float.parseFloat(f[4]);carX=Float.parseFloat(f[5]);carTargetX=carX;
   rPartialBase=Integer.parseInt(f[6]);
   if(rMode==3&&!hasTier(Gold.TIER_RACING_EXTREME))rMode=1;
   rOver=false;rRecorded=false;traffic.clear();
   for(String part:f[7].split(";")){if(part.isEmpty())continue;
    String[] it=part.split(",");if(it.length<6)continue;
    TrafficCar tc=new TrafficCar(Float.parseFloat(it[0]),Float.parseFloat(it[1]),
     Float.parseFloat(it[2]),Integer.parseInt(it[3]),"1".equals(it[4]));
    tc.counted="1".equals(it[5]);
    if(it.length>6)tc.type=Math.max(0,Math.min(3,Integer.parseInt(it[6])));
    if(it.length>10){tc.bag="1".equals(it[7]);
     tc.coinValue=Math.max(1,Integer.parseInt(it[8]));
     tc.droppedBag="1".equals(it[9]);tc.announced="1".equals(it[10]);
     if(tc.droppedBag)tc.doorStartMs=1;
     if(it.length>11)tc.bankDueMs=Math.max(0,Long.parseLong(it[11]));
     if(it.length>12)tc.fuel="1".equals(it[12]);
     if(it.length>13){int fl=Integer.parseInt(it[13]);
      tc.police=(fl&1)!=0;tc.rival=(fl&2)!=0;tc.lucky=(fl&4)!=0;
      tc.turbo=(fl&8)!=0;tc.magnet=(fl&16)!=0;tc.shield=(fl&32)!=0;
      tc.freeze=(fl&64)!=0;tc.diamond=(fl&128)!=0;tc.doublePts=(fl&256)!=0;
      tc.slow=(fl&512)!=0;tc.mystery=(fl&1024)!=0;tc.target=(fl&2048)!=0;
      tc.ramp=(fl&4096)!=0;}}
    tc.variant=it.length>14?Math.max(0,Integer.parseInt(it[14]))
     :tc.type==0?Math.abs(tc.color)%4:0;
    if(it.length>15)tc.rivalIdx=Integer.parseInt(it[15]);
    traffic.add(tc);}
   assignMissingRivalIdx();
   // v4.6: restore clock/road/speed too (old saves: cruising speed,
   // fresh road) so Continue never starts frozen at 0 km/h.
   rElapsedMs=f.length>8?Math.max(0,Long.parseLong(f[8])):0;
   roadOffset=f.length>9?Float.parseFloat(f[9]):0;
   rSpeedFrac=f.length>10?Math.max(0f,Math.min(1f,Float.parseFloat(f[10])))
    :RACE_KMH[rMode]/(float)RACE_MAX_KMH[rMode]*0.85f;
   // Keep the fixed 1-minute bank-truck schedule across Continue.
   // Old saves have no timer field, so derive the next minute mark
   // from the saved driving time instead of spawning immediately.
   normalizeBankTruckSchedule(
    f.length>11?clampBankTruckDelay(Integer.parseInt(f[11])):-1,
    f.length>12?Math.max(0,Long.parseLong(f[12])):0);
   rLivesUsed=f.length>13?Math.max(0,Integer.parseInt(f[13])):0;rLifeGraceUntilMs=0;
   rFuel=f.length>14?Math.max(0f,Math.min(FUEL_MAX,Float.parseFloat(f[14]))):FUEL_MAX;
   rFuelMs=f.length>15?Math.max(0,Integer.parseInt(f[15])):nextFuelCanDelayMs();
   rFuelWarned=f.length>16&&"1".equals(f[16]);
   rBonusScore=f.length>17?Math.max(0,Integer.parseInt(f[17])):0;
   rWeather=f.length>18?Math.max(0,Math.min(3,Integer.parseInt(f[18])))
    :Math.max(0,Math.min(3,sp().getInt("racing_weather",0)));
   rMap=f.length>19?Math.max(0,Math.min(4,Integer.parseInt(f[19])))
    :Math.max(0,Math.min(4,sp().getInt("racing_map",0)));
   rRaceMode=f.length>20?"1".equals(f[20])
    :sp().getBoolean("racing_race_mode",false);
   rRaceFinished=f.length>21&&"1".equals(f[21]);
   rCombo=f.length>22?Math.max(0,Integer.parseInt(f[22])):0;
   rComboUntilMs=f.length>23?Math.max(0,Long.parseLong(f[23])):0;
   rTurboUntilMs=f.length>24?Math.max(0,Long.parseLong(f[24])):0;
   rMagnetUntilMs=f.length>25?Math.max(0,Long.parseLong(f[25])):0;
   rShieldUntilMs=f.length>26?Math.max(0,Long.parseLong(f[26])):0;
   rFreezeUntilMs=f.length>27?Math.max(0,Long.parseLong(f[27])):0;
   rDoubleUntilMs=f.length>28?Math.max(0,Long.parseLong(f[28])):0;
   rSlowUntilMs=f.length>29?Math.max(0,Long.parseLong(f[29])):0;
   rPoliceSpeedMs=f.length>30?Math.max(0,Long.parseLong(f[30])):0;
   rPoliceCoolUntilMs=f.length>31?Math.max(0,Long.parseLong(f[31])):0;
   rWanted=f.length>32?Math.max(0,Math.min(3,Integer.parseInt(f[32]))):0;
   rEscapePct=f.length>33?Math.max(0f,Math.min(1f,Float.parseFloat(f[33]))):0;
   rRobProgress=f.length>34?Float.parseFloat(f[34]):0;
   rCatchProgress=f.length>35?Float.parseFloat(f[35]):0;
   rMissionOvertaken=f.length>36?Integer.parseInt(f[36]):0;
   rMissionCoins=f.length>37?Integer.parseInt(f[37]):0;
   rMissionDist=f.length>38?Integer.parseInt(f[38]):0;
   rSpawnMs=600;rCoinMs=1400;clearRaceControls();carVelX=0;
   int keepMode=rMode;rRunning=true;rPaused=true;showRacing();
   rMode=keepMode;rRunMode=keepMode;rRunning=true;rPaused=true;
   refreshRacingToggle();
   if(racingInfoTv!=null)racingInfoTv.setText(racingInfoText());
   if(racingBoard!=null)racingBoard.invalidate();
  }catch(Exception ex){clearSavedGame(g);openGameFresh(g);}}
 void stopTimers(){stopPreview();stopTiltSensor();stopEngineSound();handler.removeCallbacks(snakeTick);handler.removeCallbacks(quizTick);handler.removeCallbacks(racingTick);handler.removeCallbacks(memTick);memRunning=false;sRunning=false;rRunning=false;clearRaceControls();}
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
  else{iv.setImageBitmap(defaultAvatarBitmap());iv.setScaleType(ImageView.ScaleType.CENTER_CROP);}
  iv.setContentDescription(t("প্রোফাইল ছবি","Profile photo"));
  GradientDrawable oval=new GradientDrawable();oval.setShape(GradientDrawable.OVAL);oval.setColor(CARD2);oval.setStroke(dp(2),ACCENT);
  iv.setBackground(oval);iv.setClipToOutline(true);return iv;}
 Bitmap defaultAvatarBitmap(){int size=256;Bitmap bm=Bitmap.createBitmap(size,size,Bitmap.Config.ARGB_8888);
  Canvas cv=new Canvas(bm);Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
  paint.setShader(new LinearGradient(0,0,size,size,0xFF0B4229,0xFF07301E,Shader.TileMode.CLAMP));
  cv.drawRect(0,0,size,size,paint);paint.setShader(null);
  paint.setColor(0xFFD4AF37);cv.drawCircle(size/2f,size*0.38f,size*0.20f,paint);
  paint.setColor(0xFF10B981);cv.drawOval(size*0.16f,size*0.62f,size*0.84f,size*1.12f,paint);
  String name=sp().getString("profile_name","").trim();
  if(!name.isEmpty()){paint.setColor(0xFF1A1405);paint.setTextAlign(Paint.Align.CENTER);
   paint.setTypeface(Typeface.DEFAULT_BOLD);paint.setTextSize(size*0.24f);
   cv.drawText(name.substring(0,1).toUpperCase(Locale.US),size/2f,size*0.47f,paint);}
  return bm;}
 void saveScrollPosition(){if(currentScroll!=null&&!currentScrollKey.isEmpty())
  scrollPositions.put(currentScrollKey,currentScroll.getScrollY());}
 boolean scrollRestorable(String key){return !(key.equals("quiz")||key.equals("snake")
  ||key.equals("racing")||key.equals("tictactoe")||key.equals("quizresult"));}
 void scaffold(LinearLayout content,String activeTab){scaffold(content,activeTab,false);}
 void scaffold(LinearLayout content,String activeTab,boolean fitScreen){
  recordNavigation();
  saveScrollPosition();
  palette();getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  getWindow().setBackgroundDrawable(new ColorDrawable(BG)); // never white flash between screens
  getWindow().getDecorView().setBackgroundColor(BG);
  if(unlocked&&!"security".equals(screen)&&!"gold".equals(screen))
   getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
  else getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  float dens=getResources().getDisplayMetrics().density;
  int hDp=(int)(getResources().getDisplayMetrics().heightPixels/dens);
  int wDp=(int)(getResources().getDisplayMetrics().widthPixels/dens);
  boolean fitEffective=fitScreen&&sp().getFloat("text_scale",1f)<=1.15f&&(hDp>=560&&wDp<hDp||wDp>hDp&&isGameScreen());
  // v3.6 full-screen games: entering any game (or its setup) shows ONLY
  // the game interface — app top bar + bottom nav hidden, system bars
  // immersive — so the board gets the whole screen. The in-game back
  // button (compactTitle) returns to Games, where scaffold restores
  // the top bar, bottom nav and system bars.
  boolean fullGame=isGameScreen()||screen.startsWith("setup_");
  getWindow().getDecorView().setSystemUiVisibility(fullGame?
   View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_FULLSCREEN
   |View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_STABLE
   |View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION:0);
  LinearLayout root=col();root.setBackground(modernGrad(blend(BG,ACCENT,0.08f),BG,0,0,0));
  boolean gameTop=isGameScreen()||"games".equals(screen);
  LinearLayout top=row();top.setPadding(dp(14),dp(8),dp(14),dp(5));
  if(gameTop){top.setBackground(bg(hudBg(),0,0,0));top.setElevation(dp(6));}
  Views.Logo logo=new Views.Logo(this,ACCENT);logo.setLayoutParams(new LinearLayout.LayoutParams(dp(38),dp(38)));
  logo.setContentDescription("My Gaming App — "+t("হোম","Home"));
  logo.setOnClickListener(v->{collectPartialPoints();showHome();});top.addView(logo);
  LinearLayout titles=col();titles.setLayoutParams(weight());titles.setPadding(dp(9),0,dp(6),0);
  TextView appName=tv("My Gaming App",17,gameTop?hudText():TEXT,true);appName.setSingleLine(true);appName.setEllipsize(TextUtils.TruncateAt.END);
  titles.addView(appName);
  {TextView tag=tv(t("খেলুন, জিতুন, লেভেল বাড়ান","Play, win, level up"),11.5f,gameTop?hudMuted():MUTED);
  tag.setSingleLine(true);tag.setEllipsize(TextUtils.TruncateAt.END);titles.addView(tag);}
  top.addView(titles);
  TextView pts=tv("⭐ "+num(profilePoints()),16.5f,gameTop?hudAccent():ACCENT,true);pts.setSingleLine(true);
  pts.setBackground(ripple(gameTop?bg(hudBg(),999,2,hudBorder())
   :modernGrad(CARD2,CARD,999,1,blend(LINE,ACCENT,0.5f)),blend(ACCENT,0x00000000,0.5f)));
  pts.setElevation(dp(2));pts.setPadding(dp(9),dp(5),dp(9),dp(5));pts.setSingleLine(true);
  pts.setContentDescription(t("মোট Points ","Total points ")+num(profilePoints()));
  pts.setOnClickListener(v->{collectPartialPoints();showStats();});top.addView(pts);
  View gap=new View(this);gap.setLayoutParams(new LinearLayout.LayoutParams(dp(7),1));top.addView(gap);
  ImageView av=avatarView(36);av.setOnClickListener(v->{collectPartialPoints();showProfile();});top.addView(av);
  if(!fullGame)root.addView(top);
  ScrollView sv=null;
  if(fitEffective){
   // Game screens fit one screen normally; tiny/landscape/large-text
   // displays fall back to scrolling instead of clipping controls.
   content.setPadding(dp(fullGame?5:8),dp(fullGame?4:2),dp(fullGame?5:8),dp(fullGame?5:3));
   content.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1f));root.addView(content);
   currentScroll=null;currentScrollKey=screen;
  }else{
   sv=new ScrollView(this);sv.setFillViewport(true);sv.setVerticalScrollBarEnabled(false);
   content.setPadding(dp(fitScreen?10:14),dp(6),dp(fitScreen?10:14),dp(16));
   if(fitScreen)content.setMinimumHeight(dp(Math.max(420,hDp-(fullGame?16:130))));
   sv.addView(content);
   sv.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1f));root.addView(sv);
   currentScroll=sv;currentScrollKey=screen;
  }
  LinearLayout navWrap=col();navWrap.setPadding(dp(10),dp(2),dp(10),dp(8));
  LinearLayout nav=row();nav.setBackground(modernGrad(blend(CARD,0xFFFFFFFF,0.05f),CARD,20,1,LINE));
  nav.setElevation(dp(8));nav.setPadding(dp(4),dp(4),dp(4),dp(4));
  String[][] items={{"home","🏠",t("হোম","Home")},{"games","🎮",t("গেমস","Games")},{"stats","📊",t("পরিসংখ্যান","Stats")},{"profile","👤",t("প্রোফাইল","Profile")},{"settings","⚙️",t("সেটিংস","Settings")}};
  for(String[] it:items){LinearLayout cell=col();cell.setGravity(Gravity.CENTER);
   cell.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
   boolean active=it[0].equals(activeTab);
   TextView ic=iconTile(it[1],30,17,active?0xFF1A1405:0xFF8A6508);
   LinearLayout.LayoutParams icp=new LinearLayout.LayoutParams(dp(30),dp(30));
   icp.gravity=Gravity.CENTER_HORIZONTAL;icp.setMargins(0,0,0,dp(2));ic.setLayoutParams(icp);
   cell.addView(ic);
   TextView lb=tv(it[2],10,active?ONACCENT:MUTED,active);lb.setGravity(Gravity.CENTER);
   lb.setSingleLine(true);lb.setEllipsize(TextUtils.TruncateAt.END);cell.addView(lb);
   Drawable cellBg=active?modernGrad(blend(ACCENT,0xFFFFFFFF,0.14f),shade(ACCENT,0.82f),14,0,0)
    :bg(0x00000000,14,0,0);
   cell.setBackground(ripple(cellBg,blend(ACCENT,0x00000000,0.55f)));
   cell.setPadding(dp(2),dp(3),dp(2),dp(3));cell.setClickable(true);cell.setFocusable(true);
   cell.setContentDescription(it[2]+(active?t(" (বর্তমান পেজ)"," (current page)"):""));
   cell.setMinimumHeight(dp(48));
   cell.setOnClickListener(v->{long now=System.currentTimeMillis();if(now-lastNavClickMs<450)return;lastNavClickMs=now;
    boolean sameTab=it[0].equals(activeTab)&&it[0].equals(screen)&&!isGameScreen();
    if(sameTab){if(currentScroll!=null)currentScroll.smoothScrollTo(0,0);return;}
    Runnable go=()->{collectPartialPoints();stopTimers();vibrate(12);
     switch(it[0]){case "home":showHome();break;case "games":showGames();break;case "stats":showStats();break;case "profile":showProfile();break;default:showSettings();}};
    boolean inProgress=(sRunning&&!sOver)||(rRunning&&!rOver)||("tictactoe".equals(screen)&&!tttOver&&tttMoves()>0);
    if(inProgress&&isGameScreen())confirm(t("খেলা ছাড়বেন?","Leave game?"),
     t("চলমান খেলা থামবে। এ পর্যন্ত পাওয়া Points জমা হয়ে যাবে।","The current game will stop. Points earned so far will be collected."),go);
    else go.run();});
   nav.addView(cell);}
  navWrap.addView(nav);if(!fullGame)root.addView(navWrap);
  silenceClickSounds(root);
  // Premium entrance: staggered fade+rise per section (Animation setting).
  if(animOn()&&!fullGame)entranceStagger(content,45); // game interface must not jump/flash on entry
  if(isGameScreen())startBackgroundSong();else{pauseBackgroundSong();stopGameSounds();}
  // No enter animation: alpha/translation caused ghosting over the old screen.
  setContentView(root);
  if(sv!=null&&scrollRestorable(screen)){Integer y=scrollPositions.get(screen);
   if(y!=null&&y>0){ScrollView fsv=sv;fsv.post(()->fsv.scrollTo(0,y));}}}
void scrollToView(View target){if(target==null||currentScroll==null)return;
  currentScroll.post(()->{int y=0;View v=target;
   while(v!=null&&v.getParent() instanceof View&&v.getParent()!=currentScroll){
    y+=v.getTop();v=(View)v.getParent();}
   currentScroll.smoothScrollTo(0,Math.max(0,y-dp(8)));});}
 LinearLayout pageTitle(LinearLayout parent,String title,Runnable back){
  LinearLayout r=row();if(back!=null){Button bk=btn("←",false);bk.setMinWidth(dp(42));bk.setMinHeight(dp(42));
   bk.setLayoutParams(new LinearLayout.LayoutParams(dp(42),dp(42)));bk.setPadding(0,0,0,dp(2));
   setTextDp(bk,19);bk.setContentDescription(t("ফিরে যান","Go back"));
   bk.setOnClickListener(v->goBack());r.addView(bk);
   View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(7),1));r.addView(g);}
  TextView tvv=tv(title,17.5f,TEXT,true);tvv.setSingleLine(false);tvv.setEllipsize(null);
  tvv.setLayoutParams(weight());r.addView(tvv);
  parent.addView(r);addGap(parent,7);return r;}
 LinearLayout compactTitle(LinearLayout parent,String title,Runnable back){
  LinearLayout panel=hudPanel(6,3);panel.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));
  ((LinearLayout.LayoutParams)panel.getLayoutParams()).setMargins(0,0,0,dp(4));
  LinearLayout r=row();
  final Runnable backF=(back!=null&&isLandscape()
   &&(isGameScreen()||screen.startsWith("setup_")))?null:back;
  if(backF!=null){Button bk=btn("←",true);bk.setMinWidth(dp(38));bk.setMinHeight(dp(38));
   bk.setLayoutParams(new LinearLayout.LayoutParams(dp(38),dp(38)));bk.setPadding(0,0,0,dp(2));
   setTextDp(bk,17);bk.setContentDescription(t("ফিরে যান","Go back"));
   // In a game the ← arrow pauses (same as system Back); on
   // Setup/other screens it goes to the previous screen / Home.
   bk.setOnClickListener(v->{if(isGameScreen())showGameOptions(screen);
    else goBack();});r.addView(bk);
   View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(6),1));r.addView(g);}
  TextView tvv=tv(title,title.length()>18?14.5f:17,hudText(),true);tvv.setSingleLine(false);tvv.setEllipsize(null);tvv.setMaxLines(2);
  tvv.setLayoutParams(weight());r.addView(tvv);panel.addView(r);parent.addView(panel);return r;}
 Button compactBtn(Button b,int heightDp,float textSize){b.setMinHeight(dp(heightDp));
  b.setMinimumHeight(dp(heightDp));
  if(b.getLayoutParams() instanceof LinearLayout.LayoutParams)
   ((LinearLayout.LayoutParams)b.getLayoutParams()).height=-2;
  b.setPadding(dp(5),dp(3),dp(5),dp(3));setTextDp(b,textSize);
  b.setSingleLine(false);b.setMaxLines(2);b.setEllipsize(null);
  b.setLineSpacing(0f,0.92f);return b;}
 TextView compactLabel(LinearLayout parent,String text){TextView v=tv(text,13.5f,hudText(),true);
  v.setPadding(0,dp(5),0,dp(3));parent.addView(v);return v;}

 /** ℹ️ How-to-play button inside each game (details live here, not on
     the game cards). Dialog auto-pauses the running game. */
 Button gameInfoBtn(String game){Button b=btn("ℹ️",false);
  b.setLayoutParams(new LinearLayout.LayoutParams(dp(38),dp(38)));
  b.setPadding(0,0,0,dp(2));setTextDp(b,16);
  b.setContentDescription(t("কীভাবে খেলবেন","How to play"));
  b.setOnClickListener(v->showGameHelp(game));return b;}
 void showGameHelp(String game){String title,msg;
  String hintFree=t("💡 Hint: Free-তে দিনে ","💡 Hint: Free ")
   +num(freeHintLimit(game))+t("টি, Premium/Gold-এ Unlimited ∞ (কোনো Limit নেই)। একবার Hint চাপলে একটা clue দেখাবে; move-এর পর clue মুছে যাবে, পরের clue-র জন্য আবার Hint চাপতে হবে। আপনি নিজে খেলবেন।",
    "/day, Premium/Gold unlimited ∞ (no limit). One tap shows one clue; after your move it clears — tap Hint again for the next clue. You make the move.");
  switch(game){
   case "snake":title=t("🐍 Snake — কীভাবে খেলবেন","🐍 Snake — How to play");
    msg=t("🎯 সাপ আসলে যা খায় তাই খাওয়ান — 🐸 ব্যাঙ, 🐭 ইঁদুর, 🦗 ফড়িং আর 🥚 ডিম। খেয়ে সাপ লম্বা করুন, দেয়াল বা নিজের গায়ে ধাক্কা খাবেন না।\n\n🕹️ বাম হাতের দিকে ◀ ▶ বোতাম, ডান হাতের দিকে ▲ ▼ বোতাম — দুই বুড়ো আঙুলে সহজে চালান। Board-এ Swipe করেও চালানো যায়। মাঝখানের বোতামে চাপ দিলে শুরু/থামবে।\n\n⭐ সাধারণ খাবারে Score +১০ আর সাপ ১ ভাগ বড় হবে। প্রতি ৩–৪টা খাবারের পর আসবে ⭐ Special সোনালি ডিম — খেলে Score +২০ আর সাপ একবারে ২ ভাগ বড় হবে! Speed যত বেশি, ঝুঁকি তত বেশি।\n\n🔊 খেলার মাঝে মাঝে সাপের হিস্‌স শব্দ শোনা যাবে; ব্যাঙ, ইঁদুর বা ফড়িং থাকলে মাঝে মাঝে তাদের নিজের ডাকও শোনা যাবে।\n\n❤️ Life: Game Over হলে ওইখান থেকেই একই Score ও লম্বা নিয়ে আবার শুরু করা যাবে। Normal/Free-তে প্রতি খেলায় ১টি Life, Premium/Gold-এ Unlimited Life।",
      "🎯 Feed the snake what snakes really eat — 🐸 frogs, 🐭 mice, 🦗 grasshoppers and 🥚 eggs. Grow longer; don't hit the walls or yourself.\n\n🕹️ ◀ ▶ buttons on the left, ▲ ▼ buttons on the right — steer easily with both thumbs. Board swipe works too. Centre button starts/pauses.\n\n⭐ Normal food = +10 score and +1 segment. Every 3–4 foods a ⭐ special golden egg appears — eat it for +20 score and +2 segments at once! Higher speed, higher risk.\n\n🔊 The snake hisses occasionally while playing, and a frog, mouse or grasshopper prey may call now and then.\n\n❤️ Life: at game over, continue from exactly there with the same score and length. Normal/Free gets 1 Life per game; Premium/Gold Life is unlimited.");break;
   case "racing":title=t("🏎️ Car Racing — কীভাবে খেলবেন","🏎️ Car Racing — How to play");
    msg=t("🎯 Road-এ গাড়ি চালিয়ে Traffic এড়ান, 🪙 Coin নিন। অন্য গাড়িতে ধাক্কা খেলে বা ⛽ Fuel শেষ হলেই খেলা শেষ।\n\n🕹️ Control বাছা যায় — ◀ ▶ Arrow Button, Steering Wheel ঘোরানো, বা ফোন Tilt করা (Setup/Options থেকে); ডান হাতে BRAKE ও GAS — দুই হাতে একসঙ্গে চেপে ধরা যাবে (Multi-touch)। Board-এ আঙুল সরিয়ে (Swipe/Drag) গাড়ি চালানোও যায়।\n\n🚗 Road-এ ৫টি Lane, গাড়িগুলো আরো ছোট। Traffic সবসময় পাশাপাশি দুই Lane ফাঁকা রেখে আসবে — পুরো Road কখনো আটকাবে না। 📯 Horn বোতাম (Speed-এর উপরে) চাপলে সামনের গাড়ি যেদিকে ফাঁকা, শুধু সেই দিকের সামনে-পেছনের Indicator জ্বালিয়ে সেদিকে সরে যাবে। গাড়ি Cross করার সময় Whoosh, Engine, Coin ও Crash-এর আসল শব্দ শোনা যাবে। গাড়িতে আসল Physics: Steering-এ Inertia, জোরে ঘোরালে Speed কমে (Braking feel)।\n\n🏦 গাড়ি চালানো শুরুর ৪০ সেকেন্ড থেকে Screen-এর উপরে 🏦 Bangladesh Bank Truck কত মিটার সামনে আছে দেখা যাবে (Minimap-এও বড় সোনালি 🏦 Bank Icon; Truck-এর উপরে ছোট লাল Arrow ওঠানামা করে Truck-টাকে দেখাবে), ঠিক ১ মিনিটে অন্য সব গাড়ির চেয়ে বড়, সোনালি-সবুজ ও একদম আলাদা Truck-টা আপনার সামনে ধীরে চলতে চলতে পেছনের দরজা খুলবে, চোখের সামনে ৫০০ Coin-এর ব্যাগটা রাস্তায় পড়বে, তারপর Truck-টা জোরে টান দিয়ে পালিয়ে যাবে — পুরো দৃশ্যটাই দেখতে পাবেন, ব্যাগটা তুলে নিলেই ৫০০ Coin! তারপর নির্দিষ্ট প্রতি ১ মিনিট পরপর একইভাবে আসবে (১:৪০ থেকে দূরত্ব, ২:০০-তে ব্যাগ)।\n\n⛽ Fuel: Full Tank-এ ঠিক ৫০ সেকেন্ড গাড়ি চলবে। বাম পাশের মাঝখানে (Camera ও Restart বোতামের নিচে) উপর-নিচ (Vertical) Fuel Bar থাকবে, Bottle তুললেই গাড়িতে Fuel ভরার আসল শব্দ শোনা যাবে — Full থাকলে সবুজ, কমতে কমতে হলুদ, শেষের দিকে লাল হয়ে জ্বলবে-নিভবে; Fuel ২৫%-এ নামলেই Warning শব্দ ও লেখা আসবে। প্রতি ২০–২৫ সেকেন্ড পরপর রাস্তায় লাল Fuel Bottle/Can থাকবে — উপরে ছোট করে দেখা যাবে পরের Bottle কত মিটার সামনে আছে; Bottle তুললেই Tank পুরো Full (১০০%) ভরে যাবে। Fuel একদম শেষ হলে Game Over — তখন Life ব্যবহার করলে অর্ধেক Fuel নিয়ে একই Race আবার চলবে।\n\n⭐ দূরত্বে Score বাড়বে, 🪙 Coin নিলে +১ আর গাড়ি Overtake করলে +১ Score (Balanced)। Mode যত কঠিন (Easy/Normal/Hard/Extreme), Cruising Speed ও Points তত বেশি। ⚡ Speed চেপে ধরলে গাড়ি Mode অনুযায়ী সর্বোচ্চ ১৮০/২০০/২২০/২৪০ km/h পর্যন্ত উঠবে, Engine-এর শব্দও Speed-এর সঙ্গে জোরালো হবে।\n\n❤️ Life: Crash বা Fuel শেষ হলে ওইখান থেকেই একই Score, Coin ও দূরত্ব নিয়ে Race আবার চলবে। Normal/Free-তে প্রতি Race-এ ১টি Life, Premium/Gold-এ Unlimited Life।",
      "🎯 Drive on the road, dodge traffic, grab 🪙 coins. Crashing into another car or running out of ⛽ fuel ends the game.\n\n🕹️ Choose your control — ◀ ▶ arrow buttons, a steering wheel, or tilting the phone (in Setup/Options); BRAKE and GAS under your right thumb — hold them together (multi-touch). Drag/swipe on the board to steer too.\n\n🚗 Five lanes with even smaller cars. Traffic always leaves two adjacent lanes free — the road is never walled off. Tap 📯 Horn (above Speed) and the car ahead blinks only that side’s front and rear indicators and moves toward the free lane. Hear the overtaking whoosh, engine, coin and crash sounds. Real physics: steering inertia, hard turns scrub speed (braking feel).\n\n🏦 From 40 seconds into the drive, the top of the screen shows 🏦 and how many metres ahead the Bangladesh Bank Truck is (with a big gold 🏦 bank icon on the minimap and a small red arrow bouncing above the truck); at exactly 1 minute the truck — bigger than every other vehicle, emerald-and-gold and unmistakable — slows ahead of you, opens its rear door, and you watch the 500-coin bag fall onto the road before the truck pulls away fast; collect the bag for 500 coins! It then repeats at a fixed interval of every 1 minute (distance from 1:40, bag at 2:00).\n\n⛽ Fuel: a full tank drives for exactly 50 seconds. A vertical fuel bar mid-left (below the camera and restart buttons) drains top-to-bottom, and collecting a bottle plays a realistic fuel-pouring sound — green when full, then yellow, then flashing red near empty; at 25% a warning sound and message appear. A red fuel bottle/can waits on the road every 20-25 seconds — the top of the screen shows small how many metres ahead the next bottle is; collecting it refills the tank fully (100%). An empty tank is game over — use a Life to continue the same race with half a tank.\n\n⭐ Distance raises your score; each 🪙 coin is +1 and each overtake is +1 (balanced). Harder modes (Easy/Normal/Hard/Extreme) mean higher cruising speed and more points. Hold ⚡ Speed to reach the mode maximum (180/200/220/240 km/h) — the engine roars louder as speed climbs.\n\n❤️ Life: after a crash or running out of fuel, the same race continues from there with your score, coins and distance. Normal/Free gets 1 Life per race; Premium/Gold Life is unlimited.");break;
   case "memory":title=t("🧠 Memory Match — কীভাবে খেলবেন","🧠 Memory Match — How to play");
    msg=t("🎯 Card উল্টে একই ছবির জোড়া মেলান। পরপর মেলালে Combo বাড়বে, Combo x৩ থেকে 🔥 Combo Fire বোনাস!\n\n🕹️ Mode: Classic, ⏱️ Time Attack (সময় শেষের আগে), 🎯 Moves Challenge (কম চালে), 📅 Daily Puzzle (প্রতিদিন নতুন, +৫০ Coin)। Board 3×4 থেকে 5×6 পর্যন্ত। শুরুতে কিছুক্ষণ সব Card দেখা যাবে (Difficulty অনুযায়ী)।\n\n✨ Event: ⭐ Golden Pair মেলালে +২৫ Coin, 💎 Treasure Pair-এ +১৫ Coin। শেষে Grade (S/A/B/C) অনুযায়ী Coin Prize ও Summary।\n\n❤️ Life: Time/Moves শেষ হলে ওইখান থেকেই বাড়তি সময়/চাল নিয়ে আবার চলবে। Normal/Free-তে প্রতি খেলায় ১টি Life, Premium/Gold-এ Unlimited Life।\n\n",
      "🎯 Flip cards and match identical pairs. Chain matches to build Combo — x3 starts 🔥 Combo Fire bonus!\n\n🕹️ Modes: Classic, ⏱️ Time Attack, 🎯 Moves Challenge, 📅 Daily Puzzle (new daily, +50 coins). Boards from 3x4 to 5x6. All cards peek at the start (by difficulty).\n\n✨ Events: ⭐ Golden Pair +25 coins, 💎 Treasure Pair +15 coins. Finish for a grade (S/A/B/C) coin prize and summary.\n\n❤️ Life: when time/moves run out, continue from there with extra time/moves. Normal/Free gets 1 Life per game; Premium/Gold Life is unlimited.\n\n")+hintFree;break;
   default:title=t("❌⭕ Tic Tac Toe — কীভাবে খেলবেন","❌⭕ Tic Tac Toe — How to play");
    msg=t("🎯 সোজা, আড়াআড়ি বা কোণাকুণি — নিজের ৩টি চিহ্ন এক লাইনে মেলান।\n\n🕹️ Computer-এর বিপক্ষে সহজ/সাধারণ/কঠিন/Extreme (Extreme হারানো যায় না), অথবা এক ফোনে ২ জন। প্রথম চাল Default পালা করে — এই Round-এ Computer, পরের Round-এ আপনি; Options থেকে আপনি/Computer/Random-ও বেছে নেওয়া যায়। যে প্রথমে খেলবে সে X, উপরে লেখা থাকবে কার প্রথম চাল। খালি ঘরে চাপ দিলেই চাল হবে।\n\n⭐ জিতলে ৫০ Points, ড্র হলে ১০ Points, হারলে ৫ Points।\n\n❤️ Life: হার/ড্র হলে শেষ চাল ফিরিয়ে ওই Round-ই আবার খেলা যাবে। Normal/Free-তে প্রতি Round-এ ১টি Life, Premium/Gold-এ Unlimited Life।\n\n",
      "🎯 Line up 3 of your marks — across, down or diagonally.\n\n🕹️ Vs computer Easy/Normal/Hard/Extreme (Extreme is unbeatable), or 2 players on one phone. First move alternates by default — Computer opens this round, you open the next; You/Computer/Random can be chosen in Options. The starter is X and the top line says who opens. Tap an empty cell to move.\n\n⭐ Win = 50 points, draw = 10 points, lose = 5 points.\n\n❤️ Life: after a loss or draw, take back the last moves and keep playing the same round. Normal/Free gets 1 Life per round; Premium/Gold Life is unlimited.\n\n")+hintFree;}
  String extra="";
  if(game.equals("racing"))extra=t("\n\n🎯 নতুন: Daily Mission, 🍀 Lucky/Mystery Box, 🚀 Turbo, 🧲 Coin Magnet, 🛡️ Shield, ❄️ Freeze, 💎 Diamond, ✖️2 Double, 🐌 Slow, 🎯 Target, ⤴️ Jump Ramp, 🔥 Combo, 😱 Near Miss, 🚓 Police Chase, 🏁 Race Mode, 🌦️ বৃষ্টি (পিচ্ছিল)/রাত, City/Village/Bridge/Hill Map, শীত-গ্রীষ্ম-বর্ষা-রমজান-ঈদ-শুক্রবারে Auto Seasonal সাজ, 🛠️ Garage (রং/Design/Sticker/নাম), 📖 Story Mode। 🏁 Race Mode-এ প্রতিযোগীদের আলাদা নাম (আরিফ, রাফি, তানভীর, নাবিল) — ডান পাশের Panel-এ ও গাড়ির উপরে কে কত মিটার সামনে/পেছনে আছে দেখা যায়, ১০০ মিটার পর্যন্ত exact দূরত্ব, তার বেশি হলে ১০০+ মিটার। 🛠️ Garage-এ দাম কম, Premium/Gold-এ ৫০% ছাড়; 🔄 Coin Shop-এ Points ⇄ Coin Swap (১০ Points = ১ Coin, ১ Coin = ৫ Points; Premium/Gold-এ ৮/৬)।",
   "\n\n🎯 New: Daily Mission, 🍀 Lucky/Mystery Box, 🚀 Turbo, 🧲 Coin Magnet, 🛡️ Shield, ❄️ Freeze, 💎 Diamond, ✖️2 Double, 🐌 Slow, 🎯 Target, ⤴️ Jump Ramp, 🔥 Combo, 😱 Near Miss, 🚓 Police Chase, 🏁 Race Mode, 🌦️ rain (slippery)/night, City/Village/Bridge/Hill maps, auto seasonal decorations (winter/summer/monsoon/Ramadan/Eid/Friday), 🛠️ Garage (colour/design/sticker/name), 📖 Story Mode. 🏁 In Race Mode the rivals have their own names (Arif, Rafi, Tanvir, Nabil) — the right-side panel and the label over each car show how many metres ahead/behind each one is, exact up to 100 m and 100+ m beyond that. 🛠️ Garage prices are low; Premium/Gold gets 50% off. 🔄 Coin Shop swaps Points ⇄ Coins (10 points = 1 coin, 1 coin = 5 points; Premium/Gold 8/6).");
  else if(game.equals("snake"))extra=t("\n\n🎯 নতুন: 🌟 Golden Fruit, ⚡ Speed Zone, 🌀 Portal, ☠️ Poison (খাবেন না), 🧲 Magnet, ❄️ Freeze, ✖️2 Double, 🛡️ Shield, ❓ Mystery, 🎨 Skin, 🌙 রাত/🌧️ বৃষ্টি, 🏆 Tournament, 🎯 Daily Mission। 🛠️ Garage-এ Skin-এর দাম কম, Premium/Gold-এ ৫০% ছাড়; 🔄 Coin Shop-এ Points ⇄ Coin Swap।",
   "\n\n🎯 New: 🌟 Golden Fruit, ⚡ Speed Zone, 🌀 Portal, ☠️ Poison (don't eat), 🧲 Magnet, ❄️ Freeze, ✖️2 Double, 🛡️ Shield, ❓ Mystery, 🎨 skins, 🌙 night/🌧️ rain, 🏆 Tournament, 🎯 Daily Mission. 🛠️ Skin prices are low in the Garage; Premium/Gold gets 50% off. 🔄 Coin Shop swaps Points ⇄ Coins.");
  else if(game.equals("memory"))extra=t("\n\n🎯 নতুন: ৪ Mode, ৪ Board Size, ১০ Card Theme, Combo Fire, Golden/Treasure Pair, Daily Puzzle, Daily Mission, Badge ও Statistics। 🛠️ Garage-এ Theme-এর দাম কম, Premium/Gold-এ ৫০% ছাড়; 🔄 Coin Shop-এ Points ⇄ Coin Swap।",
   "\n\n🎯 New: 4 modes, 4 board sizes, 10 card themes, Combo Fire, Golden/Treasure pairs, Daily Puzzle, Daily Mission, badges and statistics. 🛠️ Theme prices are low in the Garage; Premium/Gold gets 50% off. 🔄 Coin Shop swaps Points ⇄ Coins.");
  else if(game.equals("tictactoe"))extra=t("\n\n🎯 নতুন: 🏆 Tournament (Best of 5), 5×5 Board (৪টি মেলান), ⏱️ প্রতি চাল ১৫ সেকেন্ড, 🔥 Streak Fire, 🎖️ Champion Badge, ❄️ Freeze / 🛡️ Shield / ✖️2 Double / ❓ Mystery Power, 🎨 X/O Theme, 🌙 রাত/🌧️ বৃষ্টি, 🎯 Daily Mission। Online Multiplayer এই Offline App-এ সম্ভব নয় (Server লাগবে)। 🛠️ Garage-এ Theme-এর দাম কম, Premium/Gold-এ ৫০% ছাড়; 🔄 Coin Shop-এ Points ⇄ Coin Swap।",
   "\n\n🎯 New: 🏆 Tournament (best of 5), 5×5 board (line up 4), ⏱️ 15 seconds per move, 🔥 Streak Fire, 🎖️ Champion Badge, ❄️ Freeze / 🛡️ Shield / ✖️2 Double / ❓ Mystery powers, 🎨 X/O themes, 🌙 night/🌧️ rain, 🎯 Daily Mission. Online multiplayer is not possible in this offline app (needs a server). 🛠️ Theme prices are low in the Garage; Premium/Gold gets 50% off. 🔄 Coin Shop swaps Points ⇄ Coins.");
  if(isGameScreen()){String g=screen;
   nextDialogCancelAction=()->showGameOptions(g);
   premiumDialog(title,msg+extra,
    new String[]{t("⬅ Pause-এ ফিরুন","⬅ Back to Pause")},
    new int[]{0},new Runnable[]{()->showGameOptions(g)},true);}
  else alert(title,msg+extra);}

 // ---------- Game setup screen (user design, all games) ----------
 // Starting a game shows setup FIRST: Mode Easy/Normal/Hard/Extreme,
 // Computer/Friend + first move where applicable
 // (Tic Tac Toe), Sound on/off, and below a big Play button — tapping
 // Play starts the game at once (board maximum after Play). Continue
 // for an unfinished game still restores exactly with Resume instead.
 void setupChips(LinearLayout parent,String[] options,int selected,
   java.util.function.IntPredicate cb){
  int cols=options.length<=2?Math.max(1,options.length)
   :options.length==3?3:options.length==4?4:3;
  setupChips(parent,options,selected,cb,cols);}
 void setupChips(LinearLayout parent,String[] options,int selected,
   java.util.function.IntPredicate cb,int cols){
  cols=Math.max(1,Math.min(4,cols));
  for(int i=0;i<options.length;i+=cols){
   LinearLayout r=row();r.setGravity(Gravity.TOP);
   for(int j=i;j<Math.min(i+cols,options.length);j++){final int idx=j;
    Button b=btn((idx==selected?"✅ ":"")+options[idx],idx==selected);
    b.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
    compactBtn(b,42,cols>=4?11.5f:12.5f);
    b.setContentDescription(options[idx]
     +(idx==selected?t(" (বর্তমান)"," (current)"):t(" বাছুন"," select")));
    b.setOnClickListener(v->{feedback(true);cb.test(idx);});
    r.addView(b);
    if(j<Math.min(i+cols,options.length)-1){
     View g=new View(this);
     g.setLayoutParams(new LinearLayout.LayoutParams(dp(6),1));r.addView(g);}}
   LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);
   rp.setMargins(0,0,0,dp(5));r.setLayoutParams(rp);parent.addView(r);}}
 void setupSection(LinearLayout parent,String text){
  TextView v=tv(text,13.5f,ACCENT,true);v.setSingleLine(false);v.setEllipsize(null);
  v.setBackground(bg(CARD2,10,1,LINE));v.setPadding(dp(9),dp(5),dp(9),dp(5));
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
  lp.setMargins(0,dp(8),0,dp(3));v.setLayoutParams(lp);parent.addView(v);}
 void setupLabel(LinearLayout parent,String text){
  TextView v=tv(text,13,TEXT,true);v.setSingleLine(false);v.setEllipsize(null);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
  lp.setMargins(0,dp(4),0,dp(3));v.setLayoutParams(lp);parent.addView(v);}
 String setupHighScore(String game){
  switch(game){
   case "snake":return t("সেরা Score: ","Best score: ")
     +num(sp().getInt("best_snake",0));
   case "racing":return t("🏆 সেরা Score: ","🏆 Best score: ")
     +num(sp().getInt("best_racing",0))
     +t("  •  সেরা দূরত্ব: ","  •  Best distance: ")
     +num(sp().getInt("best_racing_distance",0))+t(" মিটার"," m");
   case "memory":return t("🏆 সেরা চাল: ","🏆 Best moves: ")
     +num(sp().getInt("memory_best_moves",0))
     +t("  •  জয়: ","  •  Wins: ")+num(sp().getInt("memory_wins",0))
     +t("  •  সেরা Combo: x","  •  Best combo: x")
     +num(sp().getInt("memory_best_combo",0));
   default:return t("🏆 জয়: ","🏆 Wins: ")+num(sp().getInt("ttt_wins",0))
     +t("  •  হার: ","  •  Losses: ")+num(sp().getInt("ttt_losses",0))
     +t("  •  ড্র: ","  •  Draws: ")+num(sp().getInt("ttt_draws",0));}}
 void setupLabelWithShop(LinearLayout parent,String text,String game){
  LinearLayout r=row();r.setGravity(Gravity.CENTER_VERTICAL);
  TextView v=tv(text,13,TEXT,true);v.setSingleLine(false);v.setEllipsize(null);
  v.setLayoutParams(weight());r.addView(v);addHGap(r,7);
  Button shop=btn(t("🛠️ Garage","🛠️ Garage"),false);
  shop.setLayoutParams(new LinearLayout.LayoutParams(-2,-2));
  compactBtn(shop,38,12);
  shop.setContentDescription(t("Garage-এ কিনুন","Buy in the Garage"));
  shop.setOnClickListener(x->showGarageFor(game));
  r.addView(shop);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);
  lp.setMargins(0,dp(4),0,dp(3));r.setLayoutParams(lp);parent.addView(r);}
 String[] pricedLabels(String[] names,int[] costs,String ownedKey){
  String[] out=new String[names.length];
  for(int i=0;i<names.length;i++)
   out[i]=names[i]+"\n"+priceStatus(costs[i],shopOwned(ownedKey,i),false);
  return out;}
 String setupGame="snake";
 void showGameSetup(String game){
  setupGame=game;
  // Sensible defaults on first use; after that every choice is
  // remembered (setup or Pause) and never reset by New Game.
  setupFresh=false;
  stopTimers();screen="setup_"+game;backTo=()->showGames();palette();
  if("racing".equals(game)){rMode=Math.max(0,Math.min(3,sp().getInt("racing_mode",rMode)));
   rWeather=Math.max(0,Math.min(3,sp().getInt("racing_weather",0)));
   rMap=Math.max(0,Math.min(4,sp().getInt("racing_map",0)));
   rRaceMode=sp().getBoolean("racing_race_mode",false)&&isGold();
   if(!isGold()){rWeather=0;rMap=0;}}
  if("tictactoe".equals(game)){
   tttMode=sp().getInt("ttt_mode",0);tttDiff=sp().getInt("ttt_diff",1);
   if(!sp().getBoolean("ttt_alt_default_v25",false))
    sp().edit().putBoolean("ttt_alt_default_v25",true).putInt("ttt_first",3).apply();
   tttFirst=sp().getInt("ttt_first",3);tttSize=Math.max(3,Math.min(6,sp().getInt("ttt_size",3)));}
  if("memory".equals(game)){memMode=Math.max(0,Math.min(5,sp().getInt("memory_mode",0)));
   memBoard=Math.max(0,Math.min(3,sp().getInt("memory_board",1)));
   memDiff=Math.max(0,Math.min(3,sp().getInt("memory_diff",1)));}
  if("snake".equals(game)){
   sSpeed=Math.max(0,Math.min(3,sp().getInt("snake_speed",sSpeed)));
   if(sSpeed==3&&!hasTier(Gold.TIER_SNAKE_EXTREME))sSpeed=1;}
  LinearLayout l=col();
  String icon="tictactoe".equals(game)?"❌⭕":"snake".equals(game)?"🐍"
   :"memory".equals(game)?"🧠":"🏎️";
  compactTitle(l,icon+" "+gameName(game),()->showGames())
   .addView(gameInfoBtn(game));
  LinearLayout hud=hudPanel(8,4);
  ((LinearLayout.LayoutParams)hud.getLayoutParams()).setMargins(0,0,0,dp(6));
  TextView hs=tv(setupHighScore(game),14.5f,hudAccent(),true);
  hs.setGravity(Gravity.CENTER);hs.setSingleLine(false);hs.setEllipsize(null);
  hud.addView(hs);l.addView(hud);
  LinearLayout box=card();box.setPadding(dp(10),dp(8),dp(10),dp(8));
  TextView mission=tv(missionLine(game)+"\n"+weeklyLine(),11.5f,ACCENT,true);
  mission.setSingleLine(false);mission.setEllipsize(null);box.addView(mission);
  setupSection(box,t("✅ Default ঠিক করা আছে — বাকি Option Pause (❚❚)-এ বদলাতে পারবেন","✅ Defaults are ready — change the rest anytime in Pause (❚❚)"));
  if("snake".equals(game)){
   setupLabel(box,t("Mode (Speed)","Mode (Speed)"));
   String[] names={t("সহজ","Easy"),t("সাধারণ","Normal"),
    t("কঠিন","Hard"),t("Extreme (Premium)","Extreme (Premium)")};
   setupChips(box,names,sSpeed,idx->{
    if(idx==3&&!hasTier(Gold.TIER_SNAKE_EXTREME)){
     goldGate("Snake Extreme Speed","Snake Extreme speed",
      Gold.TIER_SNAKE_EXTREME);return false;}
    sSpeed=idx;sp().edit().putInt("snake_speed",idx).apply();showGameSetup(game);return true;});
   setupLabel(box,t("Map / Background — প্রতিটি Map-এ আলাদা পরিবেশ",
    "Map / background — every map is its own place"));
   {SnakeMapPreview mpv=new SnakeMapPreview(this);
    mpv.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(92)));
    mpv.setContentDescription(snakeMapNames()[snakeMapIdx()]);
    box.addView(mpv);addGap(box,4);}
   setupChips(box,snakeMapNames(),snakeMapIdx(),idx->{
    if(idx>0&&!isGold()){premiumLockGate(snakeMapNames()[idx]);return false;}
    sp().edit().putInt("snake_map",idx).apply();sMap=idx;
    showGameSetup(game);return true;},3);
   setupLabelWithShop(box,t("আপনার Skin","Your skin"),"snake");
   {LinearLayout skinRow=row();skinRow.setGravity(Gravity.CENTER_VERTICAL);
    int[] sc=snakeSkinColorsFor(snakeSkinIdx());
    Views.SkinPreview spv=new Views.SkinPreview(this,sc[0],sc[1],snakeSkinIdx());
    spv.setLayoutParams(new LinearLayout.LayoutParams(dp(96),dp(54)));
    spv.setContentDescription(snakeSkinNames()[snakeSkinIdx()]);
    skinRow.addView(spv);addHGap(skinRow,8);
    TextView skinName=tv(snakeSkinNames()[snakeSkinIdx()],13,TEXT,true);
    skinName.setSingleLine(false);skinName.setLayoutParams(weight());
    skinRow.addView(skinName);box.addView(skinRow);addGap(box,4);}
  }else if("racing".equals(game)){
   rControlMode=Math.max(0,Math.min(2,sp().getInt("racing_control",0)));
   setupLabel(box,t("🏁 খেলার ধরন","🏁 Race type"));
   setupChips(box,new String[]{t("🚗 সাধারণ Drive","🚗 Normal drive"),
    t("🏁 Race Mode","🏁 Race Mode")},
    rRaceMode?1:0,idx->{if(idx==1&&!isGold()){
      premiumLockGate(t("🏁 Race Mode","🏁 Race Mode"));return false;}
     rRaceMode=idx==1;
     sp().edit().putBoolean("racing_race_mode",rRaceMode).apply();
     showGameSetup(game);return true;});
   setupLabelWithShop(box,t("🚗 আপনার গাড়ি","🚗 Your car"),"racing");
   {LinearLayout carRow=row();carRow.setGravity(Gravity.CENTER_VERTICAL);
    Views.CarPreview cp=carPreview(garageTypeIdx(),garageColorIdx(),
     garageDesignIdx(),garageStickerIdx());
    cp.setLayoutParams(new LinearLayout.LayoutParams(dp(96),dp(60)));
    cp.setContentDescription(garageTypeNames()[garageTypeIdx()]);
    carRow.addView(cp);addHGap(carRow,8);
    TextView carName=tv(garageTypeNames()[garageTypeIdx()]+" • "
     +garageColorNames()[garageColorIdx()]+"\n"
     +garageDesignNames()[garageDesignIdx()],12.5f,TEXT,true);
    carName.setSingleLine(false);carName.setEllipsize(null);
    carName.setLayoutParams(weight());carRow.addView(carName);
    box.addView(carRow);addGap(box,5);}
   TextView disc=tv("🪙 "+num(garageCoins())+" Coin  •  "+shopDiscountLine(),
    11.5f,ACCENT,true);
   disc.setSingleLine(false);disc.setEllipsize(null);box.addView(disc);
  }else if("memory".equals(game)){
   setupLabel(box,t("🎮 Mode","🎮 Mode"));
   setupChips(box,memoryModeNames(),memMode,idx->{
    if(idx==4&&!isGold()){premiumLockGate(t("👹 Boss Mode","👹 Boss mode"));return false;}
    memMode=idx;sp().edit().putInt("memory_mode",idx).apply();
    showGameSetup(game);return true;},2);
   if(memMode==4){LinearLayout bossRow=row();bossRow.setGravity(Gravity.CENTER_VERTICAL);
    MemoryBossView bv=new MemoryBossView();
    bv.setLayoutParams(new LinearLayout.LayoutParams(dp(54),dp(54)));
    bv.setContentDescription(t("Boss দানব","Boss monster"));
    bossRow.addView(bv);addHGap(bossRow,8);
    TextView bt=tv(t("👹 Boss Mode: 5×6 Board, Timer-এর মধ্যে সব জোড়া মিলিয়ে Boss-কে হারান — Prize ৩ গুণ!",
     "👹 Boss mode: match every pair on the 5×6 board before time runs out — 3x prize!"),
     12,TEXT,true);
    bt.setSingleLine(false);bt.setEllipsize(null);bt.setLayoutParams(weight());
    bossRow.addView(bt);box.addView(bossRow);addGap(box,4);}
   setupLabel(box,t("⬛ Board Size","⬛ Board size"));
   setupChips(box,memoryBoardNames(),memBoard,idx->{
    if(idx>=2&&!isGold()){premiumLockGate(t("⬛ বড় Board","⬛ Big boards"));return false;}
    memBoard=idx;sp().edit().putInt("memory_board",idx).apply();
    showGameSetup(game);return true;});
   // Stats as a fixed 3-chip grid — wraps cleanly, never mid-item.
   {LinearLayout memStats=row();
    TextView lv=memoryStat(0xFFFFD700);
    lv.setText(t("🏅 Level","🏅 Level")+"\n"+num(sp().getInt("memory_level",1)));
    TextView tn=memoryStat(0xFF38BDF8);
    tn.setText(t("🏆 Tournament","🏆 Tournament")+"\n"
     +num(sp().getInt("memory_tourney",0))+"/5");
    TextView cl=memoryStat(0xFFA78BFA);
    cl.setText(t("🃏 Collection","🃏 Collection")+"\n"
     +num(memoryCollectionCount(memoryCollectionVisible()))+"/"
     +num(memoryCollectionVisible())+(isGold()?"":" ⭐"));
    cl.setOnClickListener(v->showMemoryCollection());
    memStats.addView(lv);addHGap(memStats,5);
    memStats.addView(tn);addHGap(memStats,5);
    memStats.addView(cl);box.addView(memStats);addGap(box,4);}
   TextView memInfo=tv(isGold()
    ?t("⭐ Premium: সব Mode/Board/Theme, 👹 Boss, সব Seasonal Board, পুরো Collection ১৮/১৮, Unlimited Life/Hint/Power, ৫০% Garage ছাড়, Double Coin সুযোগ",
      "⭐ Premium: all modes/boards/themes, 👹 Boss, all seasonal boards, full collection 18/18, unlimited Life/Hint/Power, 50% Garage off, double-coin chance")
    :t("Normal: Life ১, সীমিত Hint/Power, ২ Theme, ছোট Board, Boss Lock, ১ Seasonal Board (চলতি ঋতু), Collection ৯/১৮ — Premium-এ সব খুলবে",
      "Normal: 1 Life, limited Hint/Power, 2 themes, small boards, Boss locked, 1 seasonal board (current season), collection 9/18 — Premium unlocks all"),
    11.5f,ACCENT,true);
   memInfo.setSingleLine(false);memInfo.setEllipsize(null);box.addView(memInfo);
   setupLabelWithShop(box,t("🎨 আপনার Card Theme","🎨 Your card theme"),"memory");
   {LinearLayout themeRow=row();themeRow.setGravity(Gravity.CENTER_VERTICAL);
    int[] tc=memoryThemeColorsFor(memoryThemeIdx());
    Views.MemoryPreview mpv=new Views.MemoryPreview(this,tc[0],tc[1],memoryThemeIdx());
    mpv.setLayoutParams(new LinearLayout.LayoutParams(dp(96),dp(54)));
    mpv.setContentDescription(memoryThemeNames()[memoryThemeIdx()]);
    themeRow.addView(mpv);addHGap(themeRow,8);
    TextView themeName=tv(memoryThemeNames()[memoryThemeIdx()]
     +"\n⭐ Golden Pair +"+num(25)+" 🪙  •  💎 Treasure Pair +"+num(15)+" 🪙",
     12.5f,TEXT,true);
    themeName.setSingleLine(false);themeName.setLayoutParams(weight());
    themeRow.addView(themeName);box.addView(themeRow);addGap(box,4);}
  }else{ // Tic Tac Toe
   setupLabel(box,t("👥 কার বিপক্ষে?","👥 Opponent"));
   setupChips(box,new String[]{t("🤖 Computer","🤖 Computer"),
    t("👥 Friend (২ জন)","👥 Friend (2)")},tttMode,idx->{
    tttMode=idx;sp().edit().putInt("ttt_mode",idx).apply();
    showGameSetup(game);return true;});
   setupLabelWithShop(box,t("🎨 আপনার X/O Theme","🎨 Your X/O theme"),"tictactoe");
   {LinearLayout themeRow=row();themeRow.setGravity(Gravity.CENTER_VERTICAL);
    TttThemePreview tpv=new TttThemePreview(tttThemeIdx());
    tpv.setLayoutParams(new LinearLayout.LayoutParams(dp(72),dp(72)));
    tpv.setContentDescription(tttThemeNames()[tttThemeIdx()]);
    themeRow.addView(tpv);addHGap(themeRow,8);
    TextView themeName=tv(tttThemeNames()[tttThemeIdx()],13,TEXT,true);
    themeName.setSingleLine(false);themeName.setLayoutParams(weight());
    themeRow.addView(themeName);box.addView(themeRow);addGap(box,4);}
  }
  setupSection(box,t("📱 Landscape / Garage / Music / Sound","📱 Landscape / Garage / Music / Sound"));
  {LinearLayout actRow=row();
   Button land=btn(sp().getBoolean("landscape_"+game,false)
    ?t("📱 Landscape: চালু ✅","📱 Landscape: ON ✅")
    :t("📱 Landscape-এ খেলুন","📱 Play in Landscape"),false);
   land.setLayoutParams(weight());compactBtn(land,44,13);
   land.setOnClickListener(v->{boolean nv=!sp().getBoolean("landscape_"+game,false);
    sp().edit().putBoolean("landscape_"+game,nv).apply();feedback(true);
    showGameSetup(game);});
   actRow.addView(land);addHGap(actRow,6);
   Button gar=btn(t("🛠️ Garage","🛠️ Garage"),false);
   gar.setLayoutParams(weight());compactBtn(gar,44,13);
   gar.setOnClickListener(v->showGarageFor(game));actRow.addView(gar);addHGap(actRow,6);
   Button mus=btn(t("🎵 Music","🎵 Music"),false);
   mus.setLayoutParams(weight());compactBtn(mus,44,13);
   mus.setOnClickListener(v->showSound());actRow.addView(mus);
   box.addView(actRow);addGap(box,4);}
  switchRow(box,t("🔊 Sound","🔊 Sound"),
   t("শুধু গেমের ভেতরে শব্দ হবে","Sound only inside the game"),
   sp().getBoolean("sound",true),
   v->sp().edit().putBoolean("sound",v).apply());
  l.addView(box);addGap(l,7);
  LinearLayout playRow=row();
  Button back=btn(t("⬅ Back","⬅ Back"),false);
  back.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
  compactBtn(back,50,14);
  back.setOnClickListener(v->goBack());playRow.addView(back);addHGap(playRow,7);
  Button play=btn(t("▶ Play — খেলা শুরু করুন","▶ Play"),true);
  play.setLayoutParams(new LinearLayout.LayoutParams(0,-2,2f));
  compactBtn(play,50,16.5f);
  play.setContentDescription(t("Play — খেলা শুরু করুন","Play — start the game"));
  play.setOnClickListener(v->playFromSetup(game));playRow.addView(play);
  l.addView(playRow);
  // Compact options fit one page on most phones; ScrollView fallback
  // keeps every option reachable on small screens / large text.
  scaffold(l,"games");}
 void playFromSetup(String game){dismissAllDialogs();
  applyGameOrientation(game);
  if(!sp().getBoolean("tutorial_"+game,false)){
   sp().edit().putBoolean("tutorial_"+game,true).apply();
   toast(t("💡 প্রথমবার: Pause (❚❚) থেকে সব Option বদলাতে পারবেন",
    "💡 First time: change every option from Pause (❚❚)"));}
  switch(game){
   case "memory":startMemoryGame();playGameSound("start");break;
   case "snake":showSnake();toggleSnakeStartPause();break;
   case "racing":startRacing();playGameSound("engineRev");break;
   default:clearSavedGame("tictactoe");startTttRound(true);
    showTicTacToeKeep();playGameSound("start");beginTttRound();}}
 // ---------- home / games ----------
 String gameName(String g){switch(g){case "snake":return "Snake";case "puzzle":return t("Puzzle (ধাঁধা)","Puzzle");case "tictactoe":return "Tic Tac Toe";case "racing":return "Car Racing";case "memory":return "Memory Match";
   case "fruit":return t("আগের গেম","Previous game");default:return g;}}
 LinearLayout gameCard(LinearLayout parent,String icon,String title,String desc,String best,Runnable play){
  return gameCard(parent,icon,title,desc,best,play,false);}
 /** Premium game card: code-drawn artwork, rich gradient, glowing
  *  border, wrapping text (never truncated), compact play button. */
 LinearLayout gameCard(LinearLayout parent,String icon,String title,String desc,String best,Runnable play,boolean pinned){
  String game=icon.contains("🐍")?"snake":icon.contains("❌")?"tictactoe":icon.contains("🧠")?"memory":"racing";
  int[] gc="snake".equals(game)?new int[]{0xFF047857,0xFF34D399}
   :"tictactoe".equals(game)?new int[]{0xFF0369A1,0xFF38BDF8}
   :"memory".equals(game)?new int[]{0xFF7C3AED,0xFFC084FC}
   :new int[]{0xFFB45309,0xFFFBBF24};
  boolean light=lightMode();
  LinearLayout c=card();
  Drawable cardBg=light
   ?grad3(0xFFFFFFFF,blend(0xFFFFFFFF,gc[1],0.24f),blend(0xFFFFFFFF,gc[0],0.34f),22,2,gc[0])
   :grad3(shade(gc[0],0.50f),blend(CARD,gc[0],0.52f),shade(gc[0],0.78f),22,2,gc[1]);
  c.setBackground(ripple(cardBg,blend(gc[1],0x00000000,0.55f)));
  c.setElevation(dp(7));c.setPadding(dp(8),dp(7),dp(8),dp(7));
  LinearLayout.LayoutParams cmp=new LinearLayout.LayoutParams(-1,-2);
  cmp.setMargins(0,0,0,dp(7));c.setLayoutParams(cmp);
  LinearLayout r=row();r.setGravity(Gravity.CENTER_VERTICAL);
  Views.GameArt art=new Views.GameArt(this,game,ACCENT);
  art.setLayoutParams(new LinearLayout.LayoutParams(dp(104),dp(76)));
  art.setContentDescription(title);r.addView(art);
  if(animOn()){art.setAlpha(0f);art.setTranslationY(dp(8));
   art.animate().alpha(1f).translationY(0f).setDuration(420).start();}
  LinearLayout texts=col();texts.setLayoutParams(weight());
  texts.setPadding(dp(9),0,dp(5),0);
  int titleCol=light?0xFF0C2417:0xFFFFF8E7;
  int descCol=light?0xFF33513F:0xFFEDE3C8;
  TextView gt=tv(title,16.5f,titleCol,true);
  gt.setSingleLine(false);gt.setEllipsize(null);texts.addView(gt);
  if(desc!=null&&!desc.isEmpty()){
   TextView dt=tv(desc,12,descCol);dt.setSingleLine(false);
   dt.setEllipsize(null);texts.addView(dt);}
  TextView bestTv=chip(best,gc[1]);
  LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,-2);
  bp.setMargins(0,dp(4),0,0);bestTv.setSingleLine(false);
  bestTv.setEllipsize(null);setTextDp(bestTv,12.5f);
  bestTv.setPadding(dp(7),dp(3),dp(7),dp(3));bestTv.setLayoutParams(bp);
  texts.addView(bestTv);r.addView(texts);
  Button playBtn=btn("▶",true);setTextDp(playBtn,17);
  playBtn.setPadding(0,0,0,dp(2));playBtn.setMinWidth(dp(44));
  playBtn.setMinHeight(dp(44));
  playBtn.setBackground(ripple(grad3(blend(gc[1],0xFFFFFFFF,0.35f),gc[1],gc[0],999,2,0xFFFFFFFF),0x55FFFFFF));
  playBtn.setTextColor(0xFF10281C);playBtn.setElevation(dp(6));
  playBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(44),dp(44)));
  playBtn.setContentDescription(title+" "+t("খেলুন","Play"));
  playBtn.setOnClickListener(v->{feedback(true);play.run();});
  r.addView(playBtn);c.addView(r);
  c.setClickable(true);c.setFocusable(true);c.setContentDescription(title);
  c.setOnClickListener(v->{feedback(true);play.run();});
  pressAnim(c);parent.addView(c);return c;}
 void addGameCards(LinearLayout l){
  gameCard(l,"🏎️","Car Racing",
   t("Traffic এড়ান, Coin/Fuel নিন, Bank Truck ধরুন!","Dodge traffic, grab coins & fuel, catch the Bank Truck!"),
   "⭐ "+num(gamePoints("racing"))+t(" Points  •  সেরা "," points  •  Best ")
    +num(sp().getInt("best_racing",0)),()->enterGame("racing"));
  gameCard(l,"🐍","Snake",
   t("ব্যাঙ, ইঁদুর, ফড়িং, ডিম খেয়ে লম্বা হোন!","Eat frogs, mice, grasshoppers & eggs to grow!"),
   "⭐ "+num(gamePoints("snake"))+t(" Points  •  সেরা "," points  •  Best ")
    +num(sp().getInt("best_snake",0)),()->enterGame("snake"));
  gameCard(l,"❌⭕","Tic Tac Toe",
   t("Computer বা Friend-এর সঙ্গে খেলুন!","Play vs computer or a friend!"),
   "⭐ "+num(gamePoints("tictactoe"))+t(" Points  •  জয় "," points  •  Wins ")
    +num(sp().getInt("ttt_wins",0)),()->enterGame("tictactoe"));
  gameCard(l,"🧠","Memory Match",
   t("জোড়া মেলান, Combo Fire, Golden Pair ধরুন!","Match pairs, Combo Fire, catch the Golden Pair!"),
   "⭐ "+num(gamePoints("memory"))+t(" Points  •  সেরা চাল "," points  •  Best moves ")
    +num(sp().getInt("memory_best_moves",0)),()->enterGame("memory"));
 }
 LinearLayout homeStatCell(String label,String value,String sub){
  LinearLayout cell=col();cell.setGravity(Gravity.CENTER_HORIZONTAL);
  cell.setPadding(dp(6),dp(7),dp(6),dp(7));
  cell.setBackground(bg(CARD,14,1,LINE));
  TextView lb=tv(label,11,MUTED,true);lb.setGravity(Gravity.CENTER);
  lb.setSingleLine(false);lb.setEllipsize(null);cell.addView(lb);
  TextView vl=tv(value,19,ACCENT,true);vl.setGravity(Gravity.CENTER);
  vl.setSingleLine(false);vl.setEllipsize(null);cell.addView(vl);
  TextView sb=tv(sub,11,TEXT,true);sb.setGravity(Gravity.CENTER);
  sb.setSingleLine(false);sb.setEllipsize(null);cell.addView(sb);
  cell.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
  return cell;}
 LinearLayout homeActionTile(String icon,String label,Runnable act){
  LinearLayout cell=col();cell.setGravity(Gravity.CENTER_HORIZONTAL);
  cell.setPadding(dp(4),dp(7),dp(4),dp(7));
  cell.setBackground(ripple(modernGrad(blend(CARD2,ACCENT,0.16f),CARD,16,1,
   blend(LINE,ACCENT,0.45f)),blend(ACCENT,0x00000000,0.5f)));
  cell.setElevation(dp(3));
  TextView ic=tv(icon,21,TEXT,true);ic.setGravity(Gravity.CENTER);
  cell.addView(ic);
  TextView lb=tv(label,11.5f,TEXT,true);lb.setGravity(Gravity.CENTER);
  lb.setSingleLine(false);lb.setEllipsize(null);cell.addView(lb);
  cell.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
  cell.setClickable(true);cell.setFocusable(true);
  cell.setContentDescription(label);
  cell.setOnClickListener(v->{feedback(true);act.run();});
  pressAnim(cell);return cell;}
 void showHome(){stopTimers();screen="home";tab="home";backTo=null;palette();
  LinearLayout l=col();
  String name=sp().getString("profile_name","");
  // Premium header
  LinearLayout header=card();header.setPadding(dp(11),dp(9),dp(11),dp(9));
  header.setBackground(grad3(lightMode()?0xFFFFFFFF:0xFF0B4229,
   lightMode()?0xFFE7EFE0:0xFF064E3B,lightMode()?0xFFFFF3C4:0xFF241A04,
   22,2,0xFFD4AF37));
  header.setElevation(dp(8));
  LinearLayout hr0=row();hr0.setGravity(Gravity.CENTER_VERTICAL);
  Views.Logo logo=new Views.Logo(this,ACCENT);
  logo.setLayoutParams(new LinearLayout.LayoutParams(dp(52),dp(52)));
  logo.setContentDescription("My Gaming App");hr0.addView(logo);addHGap(hr0,9);
  LinearLayout ht0=col();ht0.setLayoutParams(weight());
  TextView welcome=tv(name.isEmpty()?t("স্বাগতম! 👋","Welcome! 👋")
   :t("স্বাগতম, ","Welcome, ")+name+" 👋",17,TEXT,true);
  welcome.setSingleLine(false);welcome.setEllipsize(null);ht0.addView(welcome);
  TextView sub=tv(t("আজ কোন গেমটা খেলবেন? সব Offline, Internet লাগবে না।",
   "Which game today? All offline — no internet needed."),12,MUTED,true);
  sub.setSingleLine(false);sub.setEllipsize(null);ht0.addView(sub);
  hr0.addView(ht0);
  TextView memberChip=chip(isGold()?t("👑 Gold","👑 Gold"):t("🆓 Free","🆓 Free"),
   0xFFFFD700);
  memberChip.setSingleLine(false);memberChip.setEllipsize(null);
  setTextDp(memberChip,12);
  memberChip.setOnClickListener(v->showGold());
  hr0.addView(memberChip);header.addView(hr0);l.addView(header);
  // Hero stats: Points / Level / Streak — equal cells, nothing cut
  LinearLayout hero=card();hero.setPadding(dp(10),dp(9),dp(10),dp(9));
  hero.setBackground(grad3(lightMode()?0xFFFFFFFF:blend(CARD2,ACCENT,0.14f),
   CARD,lightMode()?0xFFE7EFE0:shade(CARD,0.72f),22,2,ACCENT));
  hero.setElevation(dp(7));
  LinearLayout stats=row();stats.setGravity(Gravity.TOP);
  stats.addView(homeStatCell(t("⭐ মোট Points","⭐ Total Points"),
   num(profilePoints()),levelTitle()));addHGap(stats,7);
  stats.addView(homeStatCell("🏅 Level",num(level()),
   t("পরের Level: ","Next: ")+num(level()+1)));addHGap(stats,7);
  stats.addView(homeStatCell(t("🔥 Streak","🔥 Streak"),
   num(effectiveStreak()),t("দিন  •  🎮 ","days  •  🎮 ")
    +num(playedTotal())+t(" গেম"," games")));
  hero.addView(stats);addGap(hero,8);
  LinearLayout progRow=row();
  TextView lvFrom=tv("Level "+num(level()),11.5f,ACCENT,true);
  lvFrom.setSingleLine(false);progRow.addView(lvFrom);
  TextView remain=tv(t("আর ","")+num(pointsToNextLevel())
   +t(" Points লাগবে"," points to go"),11.5f,MUTED,true);
  remain.setGravity(Gravity.CENTER);remain.setSingleLine(false);
  remain.setEllipsize(null);remain.setLayoutParams(weight());
  progRow.addView(remain);
  TextView lvTo=tv("Level "+num(level()+1),11.5f,ACCENT,true);
  lvTo.setSingleLine(false);progRow.addView(lvTo);
  hero.addView(progRow);
  ProgressBar pb=new ProgressBar(this,null,
   android.R.attr.progressBarStyleHorizontal);
  pb.setMax(100);pb.setProgress(levelProgressPct());
  pb.getProgressDrawable().setColorFilter(ACCENT,PorterDuff.Mode.SRC_IN);
  pb.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(12)));
  hero.addView(pb);addGap(hero,8);
  TextView byGame=tv(t("🎮 গেম অনুযায়ী Points","🎮 Points by game"),
   13.5f,TEXT,true);byGame.setSingleLine(false);hero.addView(byGame);
  addGap(hero,5);
  LinearLayout prow=row();prow.setGravity(Gravity.TOP);
  String[][] pointRows={{"🏎️ Racing","racing"},{"🐍 Snake","snake"},
   {"❌⭕ Tic Tac Toe","tictactoe"},{"🧠 Memory","memory"}};
  for(int i=0;i<pointRows.length;i++){
   LinearLayout cell=col();cell.setGravity(Gravity.CENTER_HORIZONTAL);
   cell.setPadding(dp(5),dp(6),dp(5),dp(6));
   cell.setBackground(bg(CARD,12,1,LINE));
   TextView nm=tv(pointRows[i][0],11.5f,TEXT,true);
   nm.setGravity(Gravity.CENTER);nm.setSingleLine(false);
   nm.setEllipsize(null);cell.addView(nm);
   TextView vl=tv("⭐ "+num(gamePoints(pointRows[i][1])),13,ACCENT,true);
   vl.setGravity(Gravity.CENTER);vl.setSingleLine(false);
   vl.setEllipsize(null);cell.addView(vl);
   cell.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
   prow.addView(cell);if(i<3)addHGap(prow,7);}
  hero.addView(prow);
  int legacy=gamePoints("quiz")+gamePoints("puzzle")
   +sp().getInt("points_bonus",0)+legacyPoints();
  if(legacy>0){addGap(hero,5);
   TextView lg=tv(t("🕰 আগের গেম ও Badge বোনাস Points: ",
    "🕰 Earlier games & badge bonus points: ")+num(legacy),11.5f,MUTED,true);
   lg.setSingleLine(false);lg.setEllipsize(null);hero.addView(lg);}
  l.addView(hero);
  // Rewards
  {String loginMsg="";
   if(!todayKey().equals(sp().getString("login_claim_day",""))){
    claimLoginReward();loginMsg=loginLine();}
   LinearLayout rc=card();rc.setPadding(dp(10),dp(8),dp(10),dp(8));
   rc.setBackground(grad3(lightMode()?0xFFFFFFFF:blend(CARD2,ACCENT,0.12f),
    CARD,lightMode()?0xFFFFF3C4:0xFF241A04,22,2,ACCENT));
   rc.setElevation(dp(6));
   TextView rt=tv(t("🎁 আজকের Reward ও Mission","🎁 Today's Rewards & Missions"),
    15,TEXT,true);rt.setSingleLine(false);rt.setEllipsize(null);rc.addView(rt);
   TextView season=tv(seasonalLine(),12,ACCENT,true);
   season.setSingleLine(false);season.setEllipsize(null);rc.addView(season);
   String bday=birthdayLine();
   if(!bday.isEmpty()){TextView bd=tv(bday,12.5f,ACCENT,true);
    bd.setSingleLine(false);rc.addView(bd);}
   if(!loginMsg.isEmpty()){TextView lm=tv(loginMsg,12.5f,TEXT,true);
    lm.setSingleLine(false);lm.setEllipsize(null);rc.addView(lm);}
   TextView login=tv(t("📆 ৭ দিনের Login — Day ","📆 7-day login — Day ")
    +num(Math.max(1,sp().getInt("login_day",1)))+"/"+num(7)
    +t("  •  🪙 Coin: ","  •  🪙 Coins: ")+num(garageCoins()),12,MUTED,true);
   login.setSingleLine(false);login.setEllipsize(null);rc.addView(login);
   TextView disc=tv(shopDiscountLine(),12,ACCENT,true);
   disc.setSingleLine(false);disc.setEllipsize(null);rc.addView(disc);
   // v7.5 professional mission rows: icon, name, progress bar, reward/done
   for(String g:new String[]{"racing","snake","tictactoe"}){
    LinearLayout mr=col();mr.setPadding(dp(9),dp(7),dp(9),dp(7));
    mr.setBackground(bg(lightMode()?0xFFFFFFFF:CARD2,14,1,LINE));
    LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(-1,-2);
    mp.setMargins(0,dp(5),0,0);mr.setLayoutParams(mp);
    String gi=g.equals("racing")?"🏎️":g.equals("snake")?"🐍":"❌⭕";
    TextView mt=tv(gi+"  "+missionName(g),12.5f,TEXT,true);
    mt.setSingleLine(false);mt.setEllipsize(null);mr.addView(mt);
    LinearLayout pr=row();pr.setGravity(Gravity.CENTER_VERTICAL);
    ProgressBar mpb=new ProgressBar(this,null,
     android.R.attr.progressBarStyleHorizontal);
    mpb.setMax(Math.max(1,missionTarget(g)));
    mpb.setProgress(Math.min(missionProgress(g),missionTarget(g)));
    mpb.getProgressDrawable().setColorFilter(
     missionClaimed(g)?0xFF22C55E:ACCENT,PorterDuff.Mode.SRC_IN);
    mpb.setLayoutParams(new LinearLayout.LayoutParams(0,dp(10),1f));
    pr.addView(mpb);addHGap(pr,7);
    TextView pv=tv(num(Math.min(missionProgress(g),missionTarget(g)))+"/"
     +num(missionTarget(g))+(missionClaimed(g)?"  ✅"
      :"  🎁 "+num(missionRewardCoins(g))+" Coin"),11.5f,
     missionClaimed(g)?0xFF22C55E:ACCENT,true);
    pv.setSingleLine(true);pr.addView(pv);mr.addView(pr);rc.addView(mr);}
   {LinearLayout wr=col();wr.setPadding(dp(9),dp(7),dp(9),dp(7));
    wr.setBackground(bg(lightMode()?0xFFFFFFFF:CARD2,14,1,LINE));
    LinearLayout.LayoutParams wp=new LinearLayout.LayoutParams(-1,-2);
    wp.setMargins(0,dp(5),0,0);wr.setLayoutParams(wp);
    TextView wt=tv(t("📅 Weekly Challenge — এই সপ্তাহে ২০টি গেম",
     "📅 Weekly Challenge — 20 games this week"),12.5f,TEXT,true);
    wt.setSingleLine(false);wr.addView(wt);
    LinearLayout pr=row();pr.setGravity(Gravity.CENTER_VERTICAL);
    ProgressBar wpb=new ProgressBar(this,null,
     android.R.attr.progressBarStyleHorizontal);
    wpb.setMax(20);wpb.setProgress(Math.min(20,sp().getInt("weekly_games",0)));
    wpb.getProgressDrawable().setColorFilter(ACCENT,PorterDuff.Mode.SRC_IN);
    wpb.setLayoutParams(new LinearLayout.LayoutParams(0,dp(10),1f));
    pr.addView(wpb);addHGap(pr,7);
    TextView wv=tv(num(Math.min(20,sp().getInt("weekly_games",0)))+"/"+num(20)
     +(sp().getBoolean("weekly_claimed",false)?"  ✅":"  🎁 300 Coin"),
     11.5f,ACCENT,true);wv.setSingleLine(true);pr.addView(wv);
    wr.addView(pr);rc.addView(wr);}
   // 7-day login reward calendar
   {LinearLayout cal=row();cal.setGravity(Gravity.TOP);
    LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);
    cp.setMargins(0,dp(6),0,0);cal.setLayoutParams(cp);
    int curDay=Math.max(1,sp().getInt("login_day",1));
    for(int d=1;d<=7;d++){
     LinearLayout cell=col();cell.setGravity(Gravity.CENTER_HORIZONTAL);
     cell.setPadding(dp(2),dp(5),dp(2),dp(5));
     boolean done=d<curDay||(d==curDay
      &&todayKey().equals(sp().getString("login_claim_day","")));
     cell.setBackground(bg(done?0xFF14532D:(d==curDay?blend(CARD2,ACCENT,0.35f):CARD2),
      10,1,d==curDay?ACCENT:LINE));
     cell.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
     TextView dv=tv((done?"✅":"📆")+" "+num(d),11,TEXT,true);
     dv.setGravity(Gravity.CENTER);cell.addView(dv);
     TextView cv2=tv(num(loginRewardCoins(d))+"🪙",10.5f,ACCENT,true);
     cv2.setGravity(Gravity.CENTER);cell.addView(cv2);
     cal.addView(cell);if(d<7)addHGap(cal,4);}
    rc.addView(cal);}
   addGap(rc,7);
   LinearLayout actions=row();actions.setGravity(Gravity.TOP);
   actions.addView(homeActionTile("🎡",t("Spin Wheel","Spin Wheel"),
    ()->showSpinWheel()));addHGap(actions,7);
   actions.addView(homeActionTile("🛠️",t("Garage","Garage"),
    ()->showGarage()));addHGap(actions,7);
   actions.addView(homeActionTile("🔄",t("Coin Shop","Coin Shop"),
    ()->showCoinShop()));addHGap(actions,7);
   actions.addView(homeActionTile("🏆",t("Leaderboard","Leaderboard"),
    ()->showLeaderboard()));
   rc.addView(actions);l.addView(rc);}
  Button bigPlay=btn(t("▶️  এখনই খেলুন","▶️  PLAY NOW"),true);
  bigPlay.setMinHeight(dp(64));setTextDp(bigPlay,19);
  LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,-2);
  bp.setMargins(0,dp(6),0,dp(6));bigPlay.setLayoutParams(bp);
  bigPlay.setOnClickListener(v->{feedback(true);showGames();});l.addView(bigPlay);
  menuRow(l,"🌟",t("Major Update Hub","Major Update Hub"),
   t("Career, Collection, Lucky Box","Career, collection, lucky box"),
   ()->showMajorHub());
  section(l,t("🎮 গেমস","🎮 Games"));addGameCards(l);
  // Gold card
  LinearLayout goldCard=card();goldCard.setPadding(dp(11),dp(9),dp(11),dp(9));
  Bitmap goldBg=assetBitmap("texture_gold.webp");
  if(goldBg!=null){BitmapDrawable tex=new BitmapDrawable(getResources(),goldBg);
   tex.setAlpha(36);
   goldCard.setBackground(new LayerDrawable(new Drawable[]{
    modernGrad(0xFF241A04,0xFF120B02,20,2,0xFFD4AF37),tex}));
   goldCard.setClipToOutline(true);
   goldCard.setOutlineProvider(new ViewOutlineProvider(){
    public void getOutline(View v,Outline o){
     o.setRoundRect(0,0,v.getWidth(),v.getHeight(),dp(20));}});}
  else goldCard.setBackground(modernGrad(0xFF241A04,0xFF120B02,20,2,0xFFD4AF37));
  goldCard.setElevation(dp(7));
  TextView goldTitle=tv(isGold()?t("👑 আপনি Gold Member ⭐","👑 You are a Gold Member ⭐")
   :t("👑 Gold Member (Premium) — Code সম্পূর্ণ ফ্রি!",
     "👑 Gold Member (Premium) — code is completely free!"),
   15,0xFFFFF8E7,true);
  goldTitle.setSingleLine(false);goldTitle.setEllipsize(null);
  goldCard.addView(goldTitle);
  TextView goldSub=tv(isGold()?(goldTier()>=5
    ?t("⭐ Lifetime (আজীবন) চালু আছে — সব Feature খোলা",
      "⭐ Lifetime active — all features unlocked")
    :tierDurationLabel(goldTier())+t(" • বাকি "," • ")
     +num(Math.max(0,Gold.remainingDays(this)))
     +t(" দিন • মেয়াদ শেষ: "," days left • Expires: ")+Gold.expiryIso(this))
   :t("কোনো টাকা লাগবে না, Admin-এর কোনো লাভ নেই। Unlimited Life, Tic Tac Toe Unlimited Hint আর Garage-এ কেনাকাটায় ৫০% ছাড় ও Coin Shop-এ ভালো Swap Rate পান।",
     "No money, admin makes no profit. Get Unlimited Life, unlimited Tic Tac Toe hints 50% off Garage purchases and a better Coin Shop swap rate."),
   12,0xFFE8DCC0);
  goldSub.setSingleLine(false);goldSub.setEllipsize(null);goldCard.addView(goldSub);
  addGap(goldCard,7);
  LinearLayout gcRow=row();gcRow.setGravity(Gravity.TOP);gcRow.setBaselineAligned(false);
  LinearLayout gcGold=col();gcGold.setPadding(dp(8),dp(6),dp(8),dp(6));
  gcGold.setBackground(bg(0x66000000,12,1,0x88D4AF37));
  TextView gcGh=tv(t("👑 Premium / Gold","👑 Premium / Gold"),12.5f,0xFFFFF8E7,true);
  gcGh.setSingleLine(false);gcGold.addView(gcGh);
  TextView gcGb=tv(t("♾️ Unlimited Life (সব গেম) • 💡 Tic Tac Toe Unlimited Hint • 🛠️ Garage ৫০% ছাড় • 🔄 ভালো Swap Rate • Extreme Mode • Royal/Ocean Theme",
   "♾️ Unlimited Life (all games) • 💡 Unlimited Tic Tac Toe hints • 🛠️ 50% Garage discount • 🔄 better swap rate • Extreme modes • Royal/Ocean themes"),
   11.5f,0xFFE8DCC0);
  gcGb.setSingleLine(false);gcGb.setEllipsize(null);gcGold.addView(gcGb);
  gcGold.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
  gcRow.addView(gcGold);addHGap(gcRow,7);
  LinearLayout gcFree=col();gcFree.setPadding(dp(8),dp(6),dp(8),dp(6));
  gcFree.setBackground(bg(0x66000000,12,1,0x55FFFFFF));
  TextView gcFh=tv(t("🆓 Normal / Free","🆓 Normal / Free"),12.5f,0xFFFFF8E7,true);
  gcFh.setSingleLine(false);gcFree.addView(gcFh);
  TextView gcFb=tv(t("৩টি গেম • প্রতি খেলায় ১টি Life • Tic Tac Toe Hint দিনে ৩টি • Points, Level, Badge • Ad-free",
   "4 games • 1 Life per game • 3 Tic Tac Toe hints/day • Points, levels, badges • Ad-free"),
   11.5f,0xFFE8DCC0);
  gcFb.setSingleLine(false);gcFb.setEllipsize(null);gcFree.addView(gcFb);
  gcFree.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
  gcRow.addView(gcFree);goldCard.addView(gcRow);
  goldCard.setClickable(true);goldCard.setFocusable(true);
  goldCard.setOnClickListener(v->showGold());pressAnim(goldCard);l.addView(goldCard);
  String[] tipsBn={"প্রতিদিন অন্তত একটি গেম খেললে Streak বাড়বে 🔥",
   "Tic Tac Toe-তে মাঝখানের ঘর নিলে জেতা সহজ ❌⭕",
   "Snake-এ ধীরে শুরু করে Speed বাড়ান 🐍",
   "Car Racing-এ 🪙 Coin ও ⛽ Fuel Bottle নিন, Traffic এড়ান 🏎️",
   "Garage-এ গাড়ির Type বদলালে খেলার গাড়িও বদলে যাবে 🚗"};
  String[] tipsEn={"Play at least one game daily to grow your streak 🔥",
   "Take the centre cell in Tic Tac Toe to win more ❌⭕",
   "Start Snake slow, then raise the speed 🐍",
   "In Car Racing, grab 🪙 coins & ⛽ fuel bottles, dodge traffic 🏎️",
   "Change your car type in the Garage and it changes in the game too 🚗"};
  int day=(int)(System.currentTimeMillis()/86400000L);
  LinearLayout tip=card();tip.setPadding(dp(10),dp(7),dp(10),dp(7));
  TextView tipTitle=tv(t("💡 আজকের টিপস","💡 Tip of the day"),13.5f,ACCENT,true);
  tipTitle.setSingleLine(false);tip.addView(tipTitle);
  TextView tipBody=tv(bn()?tipsBn[Math.abs(day)%tipsBn.length]
   :tipsEn[Math.abs(day)%tipsEn.length],12.5f,TEXT);
  tipBody.setSingleLine(false);tipBody.setEllipsize(null);tip.addView(tipBody);
  l.addView(tip);
  menuRow(l,"🏆",t("Achievements / Badges","Achievements / Badges"),
   t("আনলক হয়েছে ","Unlocked ")+num(unlockedBadges())+"/"+num(badges().size()),
   ()->showBadges());
  menuRow(l,"📊",t("পরিসংখ্যান (Stats)","Statistics"),
   t("সেরা Score, Graph ও সাম্প্রতিক খেলা","Best scores, graph & recent games"),
   ()->showStats());
  scaffold(l,"home");
  // Returning Home from a game (where the popup is suppressed) must
  // recheck at once; updatePopupShown stops repeat nagging this session.
  handler.removeCallbacks(homeUpdateRecheck);
  handler.postDelayed(homeUpdateRecheck,350);}

 // ---------- v9.0 Major Professional Hub (original design) ----------
 void majorBtn(LinearLayout l,String label,Runnable act){Button b=btn(label,false);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(4),0,dp(4));
  b.setLayoutParams(lp);b.setOnClickListener(v->{feedback(true);act.run();});l.addView(b);}
 void shareMajor(String text){try{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");
  i.putExtra(Intent.EXTRA_TEXT,text);startActivity(Intent.createChooser(i,"Share"));}
  catch(Exception e){toast(text);}}
 boolean claimOnce(String key,int coins,int pts){
  if(sp().getBoolean(key,false)){toast(t("আগেই নেওয়া হয়েছে ✅","Already claimed ✅"));return false;}
  sp().edit().putBoolean(key,true).apply();if(coins>0)addGarageCoins(coins);
  if(pts>0)addBonusPoints("racing",pts);playGameSound("star");
  toast(t("Reward পেয়েছেন: ","Reward: ")+num(coins)+" Coin, "+num(pts)+" Points 🎉");return true;}
 void showMajorHub(){stopTimers();screen="major";backTo=()->showHome();palette();
  LinearLayout l=col();pageTitle(l,t("🌟 Major Update Hub","🌟 Major Update Hub"),()->showHome());
  LinearLayout hero=card();hero.addView(tv(t("🏆 Career, Collection, Lucky Box — সব এক জায়গায়",
   "🏆 Career, collection & Lucky Box — all in one place"),16,TEXT,true));
  hero.addView(tv(t("সহজভাবে সাজানো। যেটা দরকার সেটাতেই চাপ দিন।",
   "Simply organised. Tap only what you need."),12.5f,MUTED));l.addView(hero);
  String[][] rows={
   {"🗺️","Career Level Map","30 stage, boss stage, reward","career"},
   {"🧠","Memory Match","জোড়া মেলান, Combo Fire, Golden Pair","memory"},
   {"📚","Collection Book","Vehicle/skin/theme সংগ্রহ","collection"},
   {"🏅","Achievement Wall","Badge দেয়াল ও share card","wall"},
   {"🎁","Lucky Box ও Reward Calendar","প্রতিদিনের reward","lucky"},
   {"🚗","Showroom, Test Drive ও Repair","Vehicle দেখুন, damage মেরামত","showroom"},
   {"🎓","Tutorial","সব গেম শেখা","tutorial"}};
  for(String[] r:rows)menuRow(l,r[0],r[1],r[2],()->showMajorPage(r[3]));
  scaffold(l,"home");}
 void showMajorPage(String page){stopTimers();screen="major_"+page;
  backTo=()->showMajorHub();palette();LinearLayout l=col();
  pageTitle(l,"🌟 "+page,()->showMajorHub());
  if(page.equals("memory")){enterGame("memory");return;}
  if(page.equals("career")){
   l.addView(tv(t("🗺️ Career Level Map — Level বাড়লেই stage খুলবে। প্রতি ৫ stage-এ Boss!",
    "🗺️ Career map — stages unlock with your level. Boss every 5!"),14,TEXT,true));
   for(int i=1;i<=30;i++){final int st=i;boolean open=level()>=1+(i-1)/3;
    boolean boss=i%5==0;
    majorBtn(l,(boss?"👹 Boss ":"⭐ ")+"Stage "+num(i)+(open?"":" 🔒 Level "+num(1+(i-1)/3)),
     ()->{if(!open){toast(t("আগে Level বাড়ান","Level up first"));return;}
      if(claimOnce("career_stage_"+st,boss?200:50,boss?300:80))showMajorPage("career");});}}
  else if(page.equals("collection")){
   int[] counts=new int[5];int[] totals={GARAGE_TYPE_COST.length,GARAGE_COLOR_COST.length,
    SNAKE_SKIN_COST.length,TTT_THEME_COST.length,MEMORY_THEME_COST.length};
   String[] keys={"garage_types_owned","garage_colors_owned","snake_skin_","ttt_theme_","memory_theme_"};
   String[] names={"🚗 Vehicle","🎨 Colour","🐍 Snake Skin","❌⭕ Theme","🧠 Memory Theme"};
   for(int k=0;k<5;k++){for(int i=0;i<totals[k];i++)if(shopOwned(keys[k],i))counts[k]++;
    LinearLayout c=card();c.addView(tv(names[k]+": "+num(counts[k])+"/"+num(totals[k]),15,TEXT,true));
    ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
    pb.setMax(totals[k]);pb.setProgress(counts[k]);
    pb.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(12)));c.addView(pb);l.addView(c);}
   majorBtn(l,t("🃏 Memory Collection — মেলানো ছবির সংগ্রহ",
    "🃏 Memory Collection — matched pictures"),()->showMemoryCollection());
   majorBtn(l,t("🛠️ Garage-এ যান","🛠️ Go to Garage"),()->showGarage());}
  else if(page.equals("wall")){
   StringBuilder sb=new StringBuilder();int n0=0;
   for(Badge b:badges())if(b.unlocked){sb.append(b.icon).append(" ");n0++;}final int n=n0;
   LinearLayout c=card();c.addView(tv(t("🏅 Achievement Wall: ","🏅 Achievement Wall: ")
    +num(n)+"/"+num(badges().size()),16,TEXT,true));
   c.addView(tv(sb.length()==0?"—":sb.toString(),20,TEXT));l.addView(c);
   majorBtn(l,t("📤 Share Card পাঠান","📤 Share card"),()->shareMajor(
    "My Gaming App 🏆 Level "+level()+" • "+totalPoints()+" Points • "+n+" Badges!"));}
  else if(page.equals("lucky")){
   majorBtn(l,t("🎁 আজকের Lucky Box খুলুন","🎁 Open today's Lucky Box"),()->{
    if(sp().getString("lucky_day","").equals(todayKey())){
     toast(t("আজকের Box আগেই খোলা হয়েছে","Already opened today"));return;}
    int win=50+new Random().nextInt(151);
    sp().edit().putString("lucky_day",todayKey()).apply();addGarageCoins(win);
    playGameSound("star");toast("🎁 +"+num(win)+" Coin!");showMajorPage("lucky");});
   l.addView(tv(t("📆 Reward Calendar — Login Day: ","📆 Reward calendar — login day: ")
    +num(Math.max(1,sp().getInt("login_day",1)))+"/7",14,TEXT,true));
   StringBuilder cal=new StringBuilder();
   for(int i=1;i<=30;i++)cal.append(i<=sp().getInt("login_day",1)?"✅":"⬜").append(i).append("  ");
   l.addView(tv(cal.toString(),13,TEXT));}
  else if(page.equals("showroom")){
   int idx=Math.max(0,Math.min(GARAGE_TYPE_COST.length-1,sp().getInt("showroom_idx",0)));
   LinearLayout c=card();c.addView(tv(t("🚗 Showroom Vehicle #","🚗 Showroom vehicle #")+num(idx+1)
    +"/"+num(GARAGE_TYPE_COST.length),16,TEXT,true));
   c.addView(tv(shopOwned("garage_types_owned",idx)?t("✅ আপনার আছে","✅ Owned")
    :t("🪙 দাম: ","🪙 Price: ")+num(shopPrice(GARAGE_TYPE_COST[idx]))+" Coin",13,MUTED));
   int dmg=sp().getInt("vehicle_damage",0);
   c.addView(tv(t("🔧 Vehicle Damage: ","🔧 Vehicle damage: ")+num(dmg)+"%",13,
    dmg>50?0xFFF87171:TEXT,true));l.addView(c);
   LinearLayout r=row();
   Button prev=btn("◀",false);prev.setLayoutParams(weight());
   prev.setOnClickListener(v->{sp().edit().putInt("showroom_idx",
    (idx+GARAGE_TYPE_COST.length-1)%GARAGE_TYPE_COST.length).apply();showMajorPage("showroom");});
   Button next=btn("▶",false);next.setLayoutParams(weight());
   next.setOnClickListener(v->{sp().edit().putInt("showroom_idx",
    (idx+1)%GARAGE_TYPE_COST.length).apply();showMajorPage("showroom");});
   r.addView(prev);addHGap(r,8);r.addView(next);l.addView(r);
   majorBtn(l,t("🏎️ Test Drive (Car Racing)","🏎️ Test drive"),()->enterGame("racing"));
   majorBtn(l,t("👕 Skin/Theme Try-on (Garage)","👕 Skin/theme try-on"),()->showGarage());
   majorBtn(l,t("🔧 Repair করুন","🔧 Repair"),()->{
    int cost=dmg*2;if(dmg==0){toast(t("Damage নেই ✅","No damage ✅"));return;}
    if(garageCoins()<cost){toast(t("Coin কম আছে","Not enough coins"));return;}
    addGarageCoins(-cost);sp().edit().putInt("vehicle_damage",0).apply();
    toast(t("Repair হয়ে গেছে ✅","Repaired ✅"));showMajorPage("showroom");});}
  else if(page.equals("tutorial")){
   majorBtn(l,"🏎️ Car Racing",()->showGameHelp("racing"));
   majorBtn(l,"🐍 Snake",()->showGameHelp("snake"));
   majorBtn(l,"❌⭕ Tic Tac Toe",()->showGameHelp("tictactoe"));
   majorBtn(l,"🧠 Memory Match",()->showGameHelp("memory"));}
  scaffold(l,"home");}
 // ---------- Memory Match (full parity game) ----------
 int memMode=0,memBoard=1,memDiff=1,memMoves=0,memPairs=0,memCombo=0,
  memBestCombo=0,memElapsedSec=0,memTimeLeft=0,memLivesUsed=0,memScore=0,
  memFirst=-1,memGolden=0,memTreasure=1,memTurn=0,memP1=0,memP2=0,memPowerUsed=0,memFreezeSec=0;
 boolean memRunning=false,memOver=false,memBusy=false,memPeek=false;
 java.util.List<Integer> memDeck=new ArrayList<>();
 boolean[] memOpen=new boolean[0],memDone=new boolean[0];
 Button[] memCells=new Button[0];
 static final int MEM_COLLECTION_FREE=9;
 MemoryBossView memBossView;TextView memBossTv;ProgressBar memBossHp;
 long memBossHurtUntil=0,memBossGrinUntil=0;
 TextView memStatusTv,memHudTv,memPointsTv,memCoinsTv,memLifeTv,
  memStatMovesTv,memStatPairsTv,memStatComboTv,memStatTimeTv;
 static final String[] MEM_ICONS={"🍎","🚗","🐍","⭐","🎮","🏆","🌙","🔥",
  "💎","🚀","🎵","🌸","🦁","🍇","⚽","🎲","🧩","👑"};
 String[] memoryModeNames(){return new String[]{
  t("🧠 Classic","🧠 Classic"),t("⏱️ Time Attack","⏱️ Time Attack"),
  t("🎯 Moves","🎯 Moves"),t("📅 Daily Challenge","📅 Daily Challenge"),
  t("👹 Boss ⭐","👹 Boss ⭐"),t("👥 Friend (২ জন)","👥 Friend (2)")};}
 String[] memoryBoardNames(){return new String[]{"3×4","4×4","4×5","5×6"};}
 String[] memoryDiffNames(){return new String[]{t("😊 সহজ","😊 Easy"),
  t("⚡ সাধারণ","⚡ Normal"),t("🔥 কঠিন","🔥 Hard"),t("💀 Extreme","💀 Extreme")};}
 int memCols(){int[] c={3,4,4,5};int cols=c[memBoard];
  return isLandscape()?memRowsRaw():cols;}
 int memRowsRaw(){int[] r={4,4,5,6};return r[memBoard];}
 int memRows(){return isLandscape()?new int[]{3,4,4,5}[memBoard]:memRowsRaw();}
 int memPairTotal(){return memCols()*memRows()/2;}
 int memTimeLimit(){int base=memPairTotal()*9;
  return Math.max(30,base-(memDiff*memPairTotal()));}
 int memMoveLimit(){return memPairTotal()+(memPairTotal()*(3-memDiff))/2+4;}
 Runnable memTick=new Runnable(){public void run(){
  if(!memRunning||memOver||!"memory".equals(screen))return;
  if(activeDialogs.isEmpty()&&!memPeek){memElapsedSec++;
   if((memMode==1||memMode==4)&&memFreezeSec>0)memFreezeSec--;
   else if(memMode==1||memMode==4){memTimeLeft--;if(memTimeLeft<=10&&memTimeLeft>0)playGameSound("tick");
    if(memTimeLeft<=0){memTimeLeft=0;updateMemoryHud();memoryGameOver(false);return;}}}
  updateMemoryHud();handler.postDelayed(this,1000);}};
 void startMemoryGame(){
  memMode=Math.max(0,Math.min(5,sp().getInt("memory_mode",0)));
  if(memMode==4&&!isGold())memMode=0;
  memBoard=memMode==3?1:memMode==4?3:Math.max(0,Math.min(3,sp().getInt("memory_board",1)));
  if(memBoard>=2&&!isGold()&&memMode!=4)memBoard=1;
  memDiff=memMode==4?2:Math.max(0,Math.min(3,sp().getInt("memory_diff",1)));
  memTurn=0;memP1=0;memP2=0;memPowerUsed=0;memFreezeSec=0;
  int pairs=memPairTotal();
  List<Integer> icons=new ArrayList<>();
  for(int i=0;i<MEM_ICONS.length;i++)icons.add(i);
  Random rnd=memMode==3?new Random(daySeed()*7919L):new Random();
  Collections.shuffle(icons,rnd);
  memDeck.clear();
  for(int i=0;i<pairs;i++){memDeck.add(icons.get(i));memDeck.add(icons.get(i));}
  Collections.shuffle(memDeck,rnd);
  memGolden=memDeck.get(0);memTreasure=memDeck.size()>2?memDeck.get(2):memDeck.get(0);
  memOpen=new boolean[memDeck.size()];memDone=new boolean[memDeck.size()];
  memMoves=memPairs=memCombo=memBestCombo=memElapsedSec=memLivesUsed=memScore=0;
  memFirst=-1;memOver=false;memBusy=false;
  memTimeLeft=(memMode==1||memMode==4)?memTimeLimit():0;
  clearSavedGame("memory");showMemoryGame(true);}
 void restoreMemory(String[] f){
  memDeck.clear();
  for(String v:f[0].split(","))memDeck.add(Integer.parseInt(v));
  memDone=new boolean[memDeck.size()];memOpen=new boolean[memDeck.size()];
  for(int i=0;i<Math.min(memDone.length,f[1].length());i++){
   memDone[i]=f[1].charAt(i)=='1';memOpen[i]=memDone[i];}
  memMode=Integer.parseInt(f[2]);memBoard=Integer.parseInt(f[3]);
  memDiff=Integer.parseInt(f[4]);memMoves=Integer.parseInt(f[5]);
  memPairs=Integer.parseInt(f[6]);memCombo=Integer.parseInt(f[7]);
  memBestCombo=Integer.parseInt(f[8]);memElapsedSec=Integer.parseInt(f[9]);
  memTimeLeft=Integer.parseInt(f[10]);memLivesUsed=Integer.parseInt(f[11]);
  memScore=Integer.parseInt(f[12]);memGolden=Integer.parseInt(f[13]);
  memTreasure=Integer.parseInt(f[14]);memFirst=-1;memOver=false;memBusy=false;
  showMemoryGame(false);}
 String memTime(int sec){return num(sec/60)+":"+String.format(Locale.US,"%02d",sec%60);}
 // ---- Memory Match presentation helpers (HUD/cards/buttons) ----
 void memoryOneLine(TextView v,float min,float max){
  v.setSingleLine(true);v.setMaxLines(1);v.setEllipsize(null);
  v.setAutoSizeTextTypeUniformWithConfiguration((int)min,(int)max,1,
   android.util.TypedValue.COMPLEX_UNIT_DIP);}
 TextView memoryPill(int fill,int border,int textCol){
  TextView v=tv("",12.5f,textCol,true);v.setGravity(Gravity.CENTER);
  v.setLayoutParams(weight());v.setPadding(dp(6),dp(5),dp(6),dp(5));
  v.setBackground(bg(fill,999,2,border));v.setElevation(dp(3));
  memoryOneLine(v,10,13);return v;}
 TextView memoryStat(int border){
  TextView v=tv("",12,hudText(),true);v.setGravity(Gravity.CENTER);
  v.setLayoutParams(weight());v.setPadding(dp(3),dp(4),dp(3),dp(4));
  v.setBackground(bg(hudBg(),12,2,border));v.setElevation(dp(2));
  v.setSingleLine(false);v.setMaxLines(2);v.setEllipsize(null);
  v.setLineSpacing(0f,1.02f);return v;}
 Button memoryActionBtn(String label,int c1,int c2,int textCol){
  Button b=btn(label,false);b.setTextColor(textCol);
  b.setBackground(ripple(grad3(c2,c1,shade(c1,0.58f),16,2,0xFFFFD700),
   0x55FFFFFF));
  b.setElevation(dp(5));return b;}
 String memoryIconName(int i){switch(i){
  case 0:return t("আপেল","Apple");case 1:return t("গাড়ি","Car");
  case 2:return t("সাপ","Snake");case 3:return t("তারা","Star");
  case 4:return t("গেম","Game");case 5:return t("ট্রফি","Trophy");
  case 6:return t("চাঁদ","Moon");case 7:return t("আগুন","Fire");
  case 8:return t("হীরা","Gem");case 9:return t("রকেট","Rocket");
  case 10:return t("গান","Music");case 11:return t("ফুল","Flower");
  case 12:return t("সিংহ","Lion");case 13:return t("আঙুর","Grapes");
  case 14:return t("ফুটবল","Football");case 15:return t("ছক্কা","Dice");
  case 16:return t("ধাঁধা","Puzzle");default:return t("মুকুট","Crown");}}
 int[] memoryFaceColors(int i){switch(i){
  case 0:return new int[]{0xFFB91C1C,0xFFF87171};
  case 1:return new int[]{0xFF1D4ED8,0xFF60A5FA};
  case 2:return new int[]{0xFF15803D,0xFF4ADE80};
  case 3:return new int[]{0xFFB45309,0xFFFBBF24};
  case 4:return new int[]{0xFF6D28D9,0xFFA78BFA};
  case 5:return new int[]{0xFF92400E,0xFFF59E0B};
  case 6:return new int[]{0xFF3730A3,0xFF818CF8};
  case 7:return new int[]{0xFFC2410C,0xFFFB923C};
  case 8:return new int[]{0xFF0E7490,0xFF22D3EE};
  case 9:return new int[]{0xFF0369A1,0xFF38BDF8};
  case 10:return new int[]{0xFFBE185D,0xFFF472B6};
  case 11:return new int[]{0xFF9D174D,0xFFFB7185};
  case 12:return new int[]{0xFF9A3412,0xFFFDBA74};
  case 13:return new int[]{0xFF7E22CE,0xFFC084FC};
  case 14:return new int[]{0xFF047857,0xFF34D399};
  case 15:return new int[]{0xFF334155,0xFF94A3B8};
  case 16:return new int[]{0xFF0F766E,0xFF2DD4BF};
  default:return new int[]{0xFF854D0E,0xFFFDE047};}}
 String[] memorySeasonNames(){return new String[]{
  t("🍂 শরৎ","🍂 Autumn"),t("❄️ শীত","❄️ Winter"),t("☀️ গ্রীষ্ম","☀️ Summer"),
  t("🌧️ বর্ষা","🌧️ Monsoon"),t("🌙 রমজান","🌙 Ramadan"),t("🌙 ঈদ","🌙 Eid"),
  t("🕌 শুক্রবার","🕌 Friday")};}
 int memorySeasonalKind(){
  if(!sp().getBoolean("memory_seasonal",true))return -1;
  int pick=sp().getInt("memory_seasonal_pick",-1);
  if(pick>=0&&isGold())return Math.min(6,pick);
  return seasonalKind();}
 boolean memoryCollected(int i){
  return sp().getString("memory_collection","").indexOf((char)('a'+i))>=0;}
 int memoryCollectionVisible(){return isGold()?MEM_ICONS.length:MEM_COLLECTION_FREE;}
 int memoryCollectionCount(int limit){int n=0;
  for(int i=0;i<limit;i++)if(memoryCollected(i))n++;return n;}
 void memCirc(Canvas cv,Paint p,int col,float x,float y,float r){
  p.setStyle(Paint.Style.FILL);p.setShader(null);p.setColor(col);
  cv.drawCircle(x,y,r,p);}
 void memOval(Canvas cv,Paint p,int col,float l,float t,float r,float b){
  p.setStyle(Paint.Style.FILL);p.setShader(null);p.setColor(col);
  cv.drawOval(l,t,r,b,p);}
 void memLine(Canvas cv,Paint p,int col,float w,float x1,float y1,float x2,float y2){
  p.setStyle(Paint.Style.STROKE);p.setShader(null);p.setColor(col);
  p.setStrokeWidth(w);p.setStrokeCap(Paint.Cap.ROUND);cv.drawLine(x1,y1,x2,y2,p);
  p.setStyle(Paint.Style.FILL);}
 Path memPoly(float...xy){Path pth=new Path();pth.moveTo(xy[0],xy[1]);
  for(int i=2;i+1<xy.length;i+=2)pth.lineTo(xy[i],xy[i+1]);pth.close();return pth;}
 Path memStarPath(float cx,float cy,float r,float rot){Path pth=new Path();
  for(int i=0;i<10;i++){double a=rot-Math.PI/2+i*Math.PI/5;
   float rr=i%2==0?r:r*0.46f,x=cx+(float)Math.cos(a)*rr,y=cy+(float)Math.sin(a)*rr;
   if(i==0)pth.moveTo(x,y);else pth.lineTo(x,y);}pth.close();return pth;}
 float memFit(Paint p,String text,float size,float maxW){p.setTextSize(size);
  while(size>6f&&p.measureText(text)>maxW){size*=0.92f;p.setTextSize(size);}return size;}
 /** Realistic drawn face for every Memory icon — vector, never emoji. */
 void drawMemoryFaceArt(Canvas cv,int icon,float cx,float cy,float r){
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  memOval(cv,p,0x33000000,cx-r*0.78f,cy+r*0.72f,cx+r*0.78f,cy+r*0.96f);
  switch(icon){
   case 0:{Path a=new Path();a.moveTo(cx,cy-r*0.55f);
    a.cubicTo(cx-r*0.35f,cy-r*0.85f,cx-r*0.95f,cy-r*0.45f,cx-r*0.82f,cy+r*0.25f);
    a.cubicTo(cx-r*0.72f,cy+r*0.80f,cx-r*0.25f,cy+r*0.88f,cx,cy+r*0.72f);
    a.cubicTo(cx+r*0.25f,cy+r*0.88f,cx+r*0.72f,cy+r*0.80f,cx+r*0.82f,cy+r*0.25f);
    a.cubicTo(cx+r*0.95f,cy-r*0.45f,cx+r*0.35f,cy-r*0.85f,cx,cy-r*0.55f);a.close();
    p.setShader(new RadialGradient(cx-r*0.35f,cy-r*0.35f,r*1.5f,
     new int[]{0xFFFCA5A5,0xFFDC2626,0xFF7F1D1D},null,Shader.TileMode.CLAMP));
    cv.drawPath(a,p);p.setShader(null);
    memLine(cv,p,0xFF5C3A1E,r*0.11f,cx,cy-r*0.55f,cx+r*0.10f,cy-r*0.92f);
    cv.save();cv.rotate(-28,cx+r*0.38f,cy-r*0.78f);
    memOval(cv,p,0xFF22C55E,cx+r*0.05f,cy-r*0.98f,cx+r*0.72f,cy-r*0.58f);cv.restore();
    memOval(cv,p,0x88FFFFFF,cx-r*0.58f,cy-r*0.42f,cx-r*0.22f,cy+r*0.05f);break;}
   case 1:{p.setShader(new LinearGradient(cx,cy-r*0.7f,cx,cy+r*0.6f,
     new int[]{0xFF93C5FD,0xFF2563EB,0xFF1E3A8A},null,Shader.TileMode.CLAMP));
    cv.drawPath(memPoly(cx-r*0.55f,cy-r*0.12f,cx-r*0.30f,cy-r*0.58f,
     cx+r*0.28f,cy-r*0.58f,cx+r*0.58f,cy-r*0.12f),p);p.setShader(null);
    p.setColor(0xFFBAE6FD);
    cv.drawPath(memPoly(cx-r*0.42f,cy-r*0.18f,cx-r*0.24f,cy-r*0.50f,cx-r*0.03f,cy-r*0.50f,cx-r*0.03f,cy-r*0.18f),p);
    cv.drawPath(memPoly(cx+r*0.05f,cy-r*0.18f,cx+r*0.05f,cy-r*0.50f,cx+r*0.24f,cy-r*0.50f,cx+r*0.44f,cy-r*0.18f),p);
    p.setShader(new LinearGradient(cx,cy-r*0.2f,cx,cy+r*0.55f,
     new int[]{0xFF60A5FA,0xFF1D4ED8,0xFF172554},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(cx-r*0.92f,cy-r*0.16f,cx+r*0.92f,cy+r*0.42f,r*0.22f,r*0.22f,p);
    p.setShader(null);
    memOval(cv,p,0xFFFDE68A,cx+r*0.66f,cy+r*0.02f,cx+r*0.90f,cy+r*0.20f);
    memOval(cv,p,0xFFFCA5A5,cx-r*0.90f,cy+r*0.02f,cx-r*0.70f,cy+r*0.20f);
    for(float wx:new float[]{cx-r*0.55f,cx+r*0.55f}){
     memCirc(cv,p,0xFF111827,wx,cy+r*0.48f,r*0.24f);
     memCirc(cv,p,0xFFD1D5DB,wx,cy+r*0.48f,r*0.12f);
     memCirc(cv,p,0xFF374151,wx,cy+r*0.48f,r*0.05f);}break;}
   case 2:{p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setStrokeWidth(r*0.34f);p.setColor(0xFF15803D);
    cv.drawArc(cx-r*0.80f,cy+r*0.02f,cx+r*0.80f,cy+r*0.92f,0,180,false,p);
    p.setColor(0xFF22C55E);
    cv.drawArc(cx-r*0.58f,cy-r*0.38f,cx+r*0.58f,cy+r*0.62f,180,180,false,p);
    p.setStyle(Paint.Style.FILL);
    memOval(cv,p,0xFF16A34A,cx+r*0.28f,cy-r*0.88f,cx+r*0.95f,cy-r*0.34f);
    memCirc(cv,p,0xFFFFFFFF,cx+r*0.68f,cy-r*0.66f,r*0.11f);
    memCirc(cv,p,0xFF111827,cx+r*0.70f,cy-r*0.66f,r*0.055f);
    memLine(cv,p,0xFFDC2626,r*0.06f,cx+r*0.92f,cy-r*0.52f,cx+r*1.08f,cy-r*0.52f);
    memLine(cv,p,0xFFDC2626,r*0.05f,cx+r*1.08f,cy-r*0.52f,cx+r*1.16f,cy-r*0.64f);
    memLine(cv,p,0xFFDC2626,r*0.05f,cx+r*1.08f,cy-r*0.52f,cx+r*1.16f,cy-r*0.40f);break;}
   case 3:{Path s=memStarPath(cx,cy,r*0.92f,0);
    p.setShader(new LinearGradient(cx,cy-r,cx,cy+r,
     new int[]{0xFFFEF3C7,0xFFF59E0B,0xFFB45309},null,Shader.TileMode.CLAMP));
    cv.drawPath(s,p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(r*0.07f);p.setColor(0xFF92400E);
    cv.drawPath(s,p);p.setStyle(Paint.Style.FILL);
    memCirc(cv,p,0xAAFFFFFF,cx-r*0.18f,cy-r*0.30f,r*0.10f);break;}
   case 4:{p.setShader(new LinearGradient(cx,cy-r*0.6f,cx,cy+r*0.7f,
     new int[]{0xFFA78BFA,0xFF6D28D9,0xFF3B0764},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(cx-r*0.95f,cy-r*0.45f,cx+r*0.95f,cy+r*0.35f,r*0.34f,r*0.34f,p);
    cv.drawOval(cx-r*1.0f,cy-r*0.05f,cx-r*0.45f,cy+r*0.72f,p);
    cv.drawOval(cx+r*0.45f,cy-r*0.05f,cx+r*1.0f,cy+r*0.72f,p);p.setShader(null);
    memOval(cv,p,0xFF1F2937,cx-r*0.72f,cy-r*0.16f,cx-r*0.34f,cy-r*0.02f);
    memOval(cv,p,0xFF1F2937,cx-r*0.60f,cy-r*0.28f,cx-r*0.46f,cy+r*0.10f);
    int[] bc={0xFFEF4444,0xFFF59E0B,0xFF22C55E,0xFF38BDF8};
    float[][] bp={{0.55f,-0.30f},{0.78f,-0.08f},{0.55f,0.14f},{0.32f,-0.08f}};
    for(int i=0;i<4;i++)memCirc(cv,p,bc[i],cx+bp[i][0]*r,cy+bp[i][1]*r,r*0.11f);
    memCirc(cv,p,0xFF111827,cx-r*0.18f,cy+r*0.22f,r*0.15f);
    memCirc(cv,p,0xFF111827,cx+r*0.18f,cy+r*0.22f,r*0.15f);break;}
   case 5:{p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(r*0.13f);p.setColor(0xFFB45309);
    cv.drawArc(cx-r*0.95f,cy-r*0.62f,cx-r*0.30f,cy+r*0.05f,90,180,false,p);
    cv.drawArc(cx+r*0.30f,cy-r*0.62f,cx+r*0.95f,cy+r*0.05f,-90,180,false,p);
    p.setStyle(Paint.Style.FILL);
    Path cup=new Path();cup.moveTo(cx-r*0.58f,cy-r*0.78f);cup.lineTo(cx+r*0.58f,cy-r*0.78f);
    cup.cubicTo(cx+r*0.55f,cy-r*0.05f,cx+r*0.30f,cy+r*0.22f,cx,cy+r*0.24f);
    cup.cubicTo(cx-r*0.30f,cy+r*0.22f,cx-r*0.55f,cy-r*0.05f,cx-r*0.58f,cy-r*0.78f);
    cup.close();
    p.setShader(new LinearGradient(cx-r*0.6f,cy,cx+r*0.6f,cy,
     new int[]{0xFF92400E,0xFFFFD700,0xFFFEF3C7,0xFFB45309},null,Shader.TileMode.CLAMP));
    cv.drawPath(cup,p);p.setShader(null);
    p.setColor(0xFFFFD700);cv.drawRoundRect(cx-r*0.64f,cy-r*0.90f,cx+r*0.64f,
     cy-r*0.70f,r*0.08f,r*0.08f,p);
    p.setColor(0xFF92400E);cv.drawPath(memStarPath(cx,cy-r*0.38f,r*0.26f,0),p);
    memOval(cv,p,0xFFB45309,cx-r*0.13f,cy+r*0.22f,cx+r*0.13f,cy+r*0.55f);
    p.setColor(0xFF78350F);cv.drawRoundRect(cx-r*0.48f,cy+r*0.52f,cx+r*0.48f,
     cy+r*0.78f,r*0.07f,r*0.07f,p);break;}
   case 6:{Path m=new Path();m.setFillType(Path.FillType.EVEN_ODD);
    m.addCircle(cx-r*0.08f,cy,r*0.82f,Path.Direction.CW);
    m.addCircle(cx+r*0.34f,cy-r*0.22f,r*0.68f,Path.Direction.CW);
    p.setShader(new LinearGradient(cx,cy-r,cx,cy+r,
     new int[]{0xFFFEF3C7,0xFFF59E0B},null,Shader.TileMode.CLAMP));
    cv.drawPath(m,p);p.setShader(null);
    p.setColor(0xFFF59E0B);cv.drawPath(memStarPath(cx+r*0.62f,cy-r*0.58f,r*0.22f,0.3f),p);
    cv.drawPath(memStarPath(cx+r*0.78f,cy+r*0.18f,r*0.15f,0),p);break;}
   case 7:{int[] fc={0xFFDC2626,0xFFF97316,0xFFFDE047};float[] fs={1f,0.72f,0.44f};
    for(int i=0;i<3;i++){float s=fs[i];Path f=new Path();
     f.moveTo(cx,cy-r*0.95f*s);
     f.cubicTo(cx+r*0.55f*s,cy-r*0.30f*s,cx+r*0.80f*s,cy+r*0.15f*s,cx+r*0.55f*s,cy+r*0.60f*s);
     f.cubicTo(cx+r*0.30f*s,cy+r*0.92f*s,cx-r*0.30f*s,cy+r*0.92f*s,cx-r*0.55f*s,cy+r*0.60f*s);
     f.cubicTo(cx-r*0.85f*s,cy+r*0.10f*s,cx-r*0.35f*s,cy-r*0.25f*s,cx-r*0.18f*s,cy-r*0.55f*s);
     f.cubicTo(cx-r*0.05f*s,cy-r*0.30f*s,cx+r*0.10f*s,cy-r*0.55f*s,cx,cy-r*0.95f*s);
     f.close();p.setColor(fc[i]);cv.drawPath(f,p);}break;}
   case 8:{Path g=memPoly(cx-r*0.55f,cy-r*0.72f,cx+r*0.55f,cy-r*0.72f,cx+r*0.88f,cy-r*0.18f,
     cx,cy+r*0.88f,cx-r*0.88f,cy-r*0.18f);
    p.setShader(new LinearGradient(cx,cy-r*0.8f,cx,cy+r*0.9f,
     new int[]{0xFFA5F3FC,0xFF06B6D4,0xFF155E75},null,Shader.TileMode.CLAMP));
    cv.drawPath(g,p);p.setShader(null);
    memLine(cv,p,0xAAFFFFFF,r*0.045f,cx-r*0.88f,cy-r*0.18f,cx+r*0.88f,cy-r*0.18f);
    memLine(cv,p,0x88FFFFFF,r*0.045f,cx-r*0.55f,cy-r*0.72f,cx-r*0.30f,cy-r*0.18f);
    memLine(cv,p,0x88FFFFFF,r*0.045f,cx+r*0.55f,cy-r*0.72f,cx+r*0.30f,cy-r*0.18f);
    memLine(cv,p,0x88FFFFFF,r*0.045f,cx-r*0.30f,cy-r*0.18f,cx,cy+r*0.88f);
    memLine(cv,p,0x88FFFFFF,r*0.045f,cx+r*0.30f,cy-r*0.18f,cx,cy+r*0.88f);
    memCirc(cv,p,0xCCFFFFFF,cx-r*0.38f,cy-r*0.45f,r*0.07f);break;}
   case 9:{Path fl=new Path();fl.moveTo(cx-r*0.22f,cy+r*0.52f);
    fl.cubicTo(cx-r*0.10f,cy+r*0.85f,cx,cy+r*1.02f,cx,cy+r*1.02f);
    fl.cubicTo(cx,cy+r*1.02f,cx+r*0.10f,cy+r*0.85f,cx+r*0.22f,cy+r*0.52f);fl.close();
    p.setColor(0xFFF97316);cv.drawPath(fl,p);
    p.setColor(0xFFDC2626);
    cv.drawPath(memPoly(cx-r*0.34f,cy+r*0.05f,cx-r*0.78f,cy+r*0.62f,cx-r*0.30f,cy+r*0.55f),p);
    cv.drawPath(memPoly(cx+r*0.34f,cy+r*0.05f,cx+r*0.78f,cy+r*0.62f,cx+r*0.30f,cy+r*0.55f),p);
    Path bd=new Path();bd.moveTo(cx,cy-r*0.95f);
    bd.cubicTo(cx+r*0.42f,cy-r*0.55f,cx+r*0.40f,cy+r*0.10f,cx+r*0.34f,cy+r*0.55f);
    bd.lineTo(cx-r*0.34f,cy+r*0.55f);
    bd.cubicTo(cx-r*0.40f,cy+r*0.10f,cx-r*0.42f,cy-r*0.55f,cx,cy-r*0.95f);bd.close();
    p.setShader(new LinearGradient(cx-r*0.4f,cy,cx+r*0.4f,cy,
     new int[]{0xFF94A3B8,0xFFF8FAFC,0xFFCBD5E1},null,Shader.TileMode.CLAMP));
    cv.drawPath(bd,p);p.setShader(null);
    memCirc(cv,p,0xFF0369A1,cx,cy-r*0.28f,r*0.20f);
    memCirc(cv,p,0xFF7DD3FC,cx-r*0.06f,cy-r*0.35f,r*0.08f);
    p.setColor(0xFFDC2626);cv.drawRoundRect(cx-r*0.34f,cy+r*0.38f,cx+r*0.34f,
     cy+r*0.55f,r*0.06f,r*0.06f,p);break;}
   case 10:{memLine(cv,p,0xFFBE185D,r*0.10f,cx-r*0.42f,cy+r*0.55f,cx-r*0.42f,cy-r*0.72f);
    memLine(cv,p,0xFFBE185D,r*0.10f,cx+r*0.48f,cy+r*0.38f,cx+r*0.48f,cy-r*0.88f);
    p.setColor(0xFFEC4899);
    cv.drawPath(memPoly(cx-r*0.47f,cy-r*0.78f,cx+r*0.53f,cy-r*0.94f,
     cx+r*0.53f,cy-r*0.62f,cx-r*0.47f,cy-r*0.46f),p);
    cv.save();cv.rotate(-18,cx-r*0.58f,cy+r*0.62f);
    memOval(cv,p,0xFF9D174D,cx-r*0.86f,cy+r*0.42f,cx-r*0.30f,cy+r*0.82f);cv.restore();
    cv.save();cv.rotate(-18,cx+r*0.32f,cy+r*0.45f);
    memOval(cv,p,0xFF9D174D,cx+r*0.04f,cy+r*0.25f,cx+r*0.60f,cy+r*0.65f);cv.restore();
    break;}
   case 11:{memLine(cv,p,0xFF15803D,r*0.10f,cx,cy+r*0.15f,cx-r*0.08f,cy+r*0.92f);
    cv.save();cv.rotate(-32,cx+r*0.30f,cy+r*0.62f);
    memOval(cv,p,0xFF22C55E,cx-r*0.02f,cy+r*0.50f,cx+r*0.62f,cy+r*0.74f);cv.restore();
    for(int i=0;i<6;i++){cv.save();cv.rotate(i*60,cx,cy-r*0.28f);
     memOval(cv,p,i%2==0?0xFFF472B6:0xFFFB7185,cx-r*0.24f,cy-r*1.02f,
      cx+r*0.24f,cy-r*0.30f);cv.restore();}
    memCirc(cv,p,0xFFF59E0B,cx,cy-r*0.28f,r*0.27f);
    memCirc(cv,p,0xFFB45309,cx-r*0.09f,cy-r*0.36f,r*0.045f);
    memCirc(cv,p,0xFFB45309,cx+r*0.10f,cy-r*0.22f,r*0.045f);break;}
   case 12:{for(int i=0;i<12;i++){double a=i*Math.PI/6;
     memCirc(cv,p,i%2==0?0xFFB45309:0xFF92400E,
      cx+(float)Math.cos(a)*r*0.72f,cy+(float)Math.sin(a)*r*0.72f,r*0.30f);}
    memCirc(cv,p,0xFFFBBF24,cx-r*0.52f,cy-r*0.52f,r*0.20f);
    memCirc(cv,p,0xFFFBBF24,cx+r*0.52f,cy-r*0.52f,r*0.20f);
    p.setShader(new RadialGradient(cx,cy-r*0.2f,r*0.95f,
     new int[]{0xFFFDE68A,0xFFF59E0B},null,Shader.TileMode.CLAMP));
    cv.drawCircle(cx,cy,r*0.66f,p);p.setShader(null);
    memCirc(cv,p,0xFF451A03,cx-r*0.26f,cy-r*0.16f,r*0.075f);
    memCirc(cv,p,0xFF451A03,cx+r*0.26f,cy-r*0.16f,r*0.075f);
    memOval(cv,p,0xFFFEF3C7,cx-r*0.34f,cy+r*0.08f,cx+r*0.34f,cy+r*0.52f);
    p.setColor(0xFF9A3412);
    cv.drawPath(memPoly(cx-r*0.13f,cy+r*0.12f,cx+r*0.13f,cy+r*0.12f,cx,cy+r*0.30f),p);
    memLine(cv,p,0xFF451A03,r*0.05f,cx,cy+r*0.30f,cx,cy+r*0.42f);break;}
   case 13:{memLine(cv,p,0xFF5C3A1E,r*0.09f,cx,cy-r*0.55f,cx+r*0.12f,cy-r*0.92f);
    cv.save();cv.rotate(24,cx+r*0.38f,cy-r*0.72f);
    memOval(cv,p,0xFF22C55E,cx+r*0.02f,cy-r*0.92f,cx+r*0.74f,cy-r*0.52f);cv.restore();
    float[][] gp={{-0.42f,-0.38f},{0f,-0.46f},{0.42f,-0.38f},{-0.55f,0.02f},
     {-0.18f,-0.04f},{0.20f,-0.04f},{0.55f,0.02f},{-0.36f,0.38f},{0f,0.36f},
     {0.36f,0.38f},{-0.18f,0.70f},{0.18f,0.70f},{0f,0.92f}};
    for(int i=0;i<gp.length;i++){float gx=cx+gp[i][0]*r,gy=cy+gp[i][1]*r;
     p.setShader(new RadialGradient(gx-r*0.08f,gy-r*0.08f,r*0.34f,
      new int[]{0xFFD8B4FE,0xFF7E22CE,0xFF4C1D95},null,Shader.TileMode.CLAMP));
     cv.drawCircle(gx,gy,r*0.235f,p);p.setShader(null);
     memCirc(cv,p,0xAAFFFFFF,gx-r*0.08f,gy-r*0.09f,r*0.05f);}break;}
   case 14:{memCirc(cv,p,0xFFFFFFFF,cx,cy,r*0.88f);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(r*0.05f);p.setColor(0xFF9CA3AF);
    cv.drawCircle(cx,cy,r*0.88f,p);p.setStyle(Paint.Style.FILL);
    float[] pent=new float[10];
    for(int i=0;i<5;i++){double a=-Math.PI/2+i*2*Math.PI/5;
     pent[i*2]=cx+(float)Math.cos(a)*r*0.34f;
     pent[i*2+1]=cy+(float)Math.sin(a)*r*0.34f;
     memLine(cv,p,0xFF374151,r*0.045f,pent[i*2],pent[i*2+1],
      cx+(float)Math.cos(a)*r*0.86f,cy+(float)Math.sin(a)*r*0.86f);}
    p.setColor(0xFF111827);cv.drawPath(memPoly(pent),p);break;}
   case 15:{p.setColor(0xFF94A3B8);
    cv.drawPath(memPoly(cx-r*0.62f,cy-r*0.45f,cx-r*0.30f,cy-r*0.78f,
     cx+r*0.72f,cy-r*0.78f,cx+r*0.40f,cy-r*0.45f),p);
    p.setColor(0xFF64748B);
    cv.drawPath(memPoly(cx+r*0.40f,cy-r*0.45f,cx+r*0.72f,cy-r*0.78f,
     cx+r*0.72f,cy+r*0.28f,cx+r*0.40f,cy+r*0.60f),p);
    p.setShader(new LinearGradient(cx,cy-r*0.5f,cx,cy+r*0.65f,
     new int[]{0xFFFFFFFF,0xFFE2E8F0},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(cx-r*0.62f,cy-r*0.45f,cx+r*0.40f,cy+r*0.60f,r*0.14f,r*0.14f,p);
    p.setShader(null);
    float[][] pip={{-0.38f,-0.20f},{0.16f,-0.20f},{-0.11f,0.08f},
     {-0.38f,0.36f},{0.16f,0.36f}};
    for(float[] q:pip)memCirc(cv,p,0xFFDC2626,cx+q[0]*r,cy+q[1]*r,r*0.10f);break;}
   case 16:{p.setShader(new LinearGradient(cx,cy-r*0.7f,cx,cy+r*0.8f,
     new int[]{0xFF5EEAD4,0xFF0F766E},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(cx-r*0.72f,cy-r*0.55f,cx+r*0.55f,cy+r*0.72f,r*0.16f,r*0.16f,p);
    cv.drawCircle(cx-r*0.08f,cy-r*0.68f,r*0.26f,p);
    cv.drawCircle(cx+r*0.68f,cy+r*0.08f,r*0.26f,p);p.setShader(null);
    memCirc(cv,p,0xFFFFF6DE,cx-r*0.08f,cy+r*0.72f,r*0.24f);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(r*0.055f);p.setColor(0xFF134E4A);
    cv.drawRoundRect(cx-r*0.72f,cy-r*0.55f,cx+r*0.55f,cy+r*0.72f,r*0.16f,r*0.16f,p);
    p.setStyle(Paint.Style.FILL);
    memCirc(cv,p,0x66FFFFFF,cx-r*0.38f,cy-r*0.28f,r*0.09f);break;}
   default:{Path cr=memPoly(cx-r*0.85f,cy+r*0.45f,cx-r*0.85f,cy-r*0.45f,cx-r*0.42f,cy-r*0.02f,
     cx,cy-r*0.78f,cx+r*0.42f,cy-r*0.02f,cx+r*0.85f,cy-r*0.45f,cx+r*0.85f,cy+r*0.45f);
    p.setShader(new LinearGradient(cx,cy-r*0.8f,cx,cy+r*0.6f,
     new int[]{0xFFFEF3C7,0xFFFFD700,0xFFB8860B},null,Shader.TileMode.CLAMP));
    cv.drawPath(cr,p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(r*0.06f);p.setColor(0xFF8A6508);
    cv.drawPath(cr,p);p.setStyle(Paint.Style.FILL);
    memCirc(cv,p,0xFFFFD700,cx-r*0.85f,cy-r*0.55f,r*0.13f);
    memCirc(cv,p,0xFFFFD700,cx,cy-r*0.88f,r*0.15f);
    memCirc(cv,p,0xFFFFD700,cx+r*0.85f,cy-r*0.55f,r*0.13f);
    p.setColor(0xFFB45309);cv.drawRoundRect(cx-r*0.85f,cy+r*0.38f,cx+r*0.85f,
     cy+r*0.68f,r*0.09f,r*0.09f,p);
    memCirc(cv,p,0xFFEF4444,cx-r*0.45f,cy+r*0.53f,r*0.11f);
    memCirc(cv,p,0xFF22D3EE,cx,cy+r*0.53f,r*0.13f);
    memCirc(cv,p,0xFFEF4444,cx+r*0.45f,cy+r*0.53f,r*0.11f);break;}
  }}
 class MemCardView extends Button{
  int icon=0,c1=0xFF064E3B,c2=0xFF34D399,f1=0xFF7C3AED,f2=0xFFC084FC;
  String label="",banner="";boolean up=false,done=false;
  MemCardView(){super(MainActivity.this);setText("");setAllCaps(false);
   setBackground(null);setPadding(0,0,0,0);setMinHeight(0);setMinWidth(0);
   setSoundEffectsEnabled(false);}
  void setCard(int icon,String label,String banner,boolean up,boolean done,
   int c1,int c2,int f1,int f2){this.icon=icon;this.label=label;this.banner=banner;
   this.up=up;this.done=done;this.c1=c1;this.c2=c2;this.f1=f1;this.f2=f2;invalidate();}
  protected void onDraw(Canvas cv){
   float w=getWidth(),h=getHeight();if(w<8||h<8)return;
   float s=Math.min(w,h),r=s*0.16f;
   Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
   p.setColor(0x6E000000);cv.drawRoundRect(dp(2),dp(3),w-dp(1),h-dp(1),r,r,p);
   RectF card=new RectF(dp(1),dp(1),w-dp(2),h-dp(3));
   if(up){
    p.setShader(new LinearGradient(0,0,w,h,
     new int[]{f2,f1,shade(f1,0.55f)},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(card,r,r,p);p.setShader(null);
    float in=Math.max(dp(4),s*0.07f);
    RectF plate=new RectF(card.left+in,card.top+in,card.right-in,card.bottom-in);
    p.setShader(new LinearGradient(0,plate.top,0,plate.bottom,
     new int[]{0xFFFFFFFF,0xFFFFF3D6},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(plate,r*0.75f,r*0.75f,p);p.setShader(null);
    drawMemoryFaceArt(cv,icon,plate.centerX(),plate.centerY()-s*0.07f,s*0.30f);
    float lh=Math.max(dp(13),s*0.20f);
    RectF lab=new RectF(plate.left+dp(3),plate.bottom-lh-dp(3),
     plate.right-dp(3),plate.bottom-dp(3));
    p.setColor(done?0xFF14532D:0xFF1F2937);cv.drawRoundRect(lab,lh/2,lh/2,p);
    p.setColor(0xFFFFF8E7);memFit(p,label,lh*0.62f,lab.width()*0.92f);
    cv.drawText(label,lab.centerX(),lab.centerY()+lh*0.22f,p);
    if(banner!=null&&!banner.isEmpty()){
     float bh=Math.max(dp(14),s*0.22f);
     RectF ban=new RectF(plate.left+dp(2),plate.top+dp(2),
      plate.right-dp(2),plate.top+bh+dp(2));
     p.setShader(new LinearGradient(ban.left,0,ban.right,0,
      new int[]{0xFFB45309,0xFFFFD700,0xFFB45309},null,Shader.TileMode.CLAMP));
     cv.drawRoundRect(ban,bh/2,bh/2,p);p.setShader(null);
     p.setColor(0xFF2A1503);memFit(p,banner,bh*0.60f,ban.width()*0.94f);
     cv.drawText(banner,ban.centerX(),ban.centerY()+bh*0.22f,p);}
    if(done){float bx=card.right-s*0.14f,by=card.top+s*0.14f,br=s*0.115f;
     memCirc(cv,p,0xFF16A34A,bx,by,br);
     memLine(cv,p,0xFFFFFFFF,Math.max(dp(1.5f),s*0.03f),
      bx-br*0.45f,by,bx-br*0.1f,by+br*0.4f);
     memLine(cv,p,0xFFFFFFFF,Math.max(dp(1.5f),s*0.03f),
      bx-br*0.1f,by+br*0.4f,bx+br*0.5f,by-br*0.42f);}
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(dp(2),s*0.035f));
    p.setColor(done?0xFF16A34A:0xFFFFD700);cv.drawRoundRect(card,r,r,p);
    p.setStyle(Paint.Style.FILL);
   }else{
    p.setShader(new LinearGradient(0,0,w,h,
     new int[]{c2,c1,shade(c1,0.42f)},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(card,r,r,p);p.setShader(null);
    cv.save();Path clip=new Path();clip.addRoundRect(card,r,r,Path.Direction.CW);
    cv.clipPath(clip);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,s*0.014f));
    p.setColor(0x46FFFFFF);
    float step=Math.max(dp(11),s*0.20f);
    for(float x=-h;x<w+h;x+=step){cv.drawLine(x,0,x+h,h,p);cv.drawLine(x+h,0,x,h,p);}
    p.setStyle(Paint.Style.FILL);cv.restore();
    float in=Math.max(dp(4),s*0.07f);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(dp(1.5f),s*0.025f));
    p.setColor(0xDCFFD700);
    cv.drawRoundRect(card.left+in,card.top+in,card.right-in,card.bottom-in,
     r*0.7f,r*0.7f,p);p.setStyle(Paint.Style.FILL);
    float cx=w/2f,cy=h*0.44f,mr=s*0.27f;
    memCirc(cv,p,0x5AFFD700,cx,cy,mr*1.22f);
    p.setShader(new RadialGradient(cx-mr*0.3f,cy-mr*0.35f,mr*1.25f,
     new int[]{0xFF374151,0xFF0B1020},null,Shader.TileMode.CLAMP));
    cv.drawCircle(cx,cy,mr,p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(dp(2),s*0.035f));
    p.setColor(0xFFFFD700);cv.drawCircle(cx,cy,mr,p);p.setStyle(Paint.Style.FILL);
    p.setColor(0xFFFFF8E7);memFit(p,"?",mr*1.25f,mr*1.5f);
    cv.drawText("?",cx,cy+mr*0.46f,p);
    p.setLetterSpacing(0.18f);
    memFit(p,"MEMORY",s*0.15f,w*0.86f);
    cv.drawText("MEMORY",cx,Math.min(h-dp(6),cy+mr+s*0.24f),p);
    p.setLetterSpacing(0f);p.setColor(0xFFFFD700);
    cv.drawPath(memStarPath(card.left+s*0.16f,card.top+s*0.17f,s*0.075f,0),p);
    cv.drawPath(memStarPath(card.right-s*0.16f,card.top+s*0.17f,s*0.075f,0),p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(dp(2),s*0.035f));
    cv.drawRoundRect(card,r,r,p);p.setStyle(Paint.Style.FILL);}
   if(isPressed()){p.setColor(0x2EFFFFFF);cv.drawRoundRect(card,r,r,p);}}}
 class MemoryBossView extends View{
  MemoryBossView(){super(MainActivity.this);}
  protected void onDraw(Canvas cv){
   float w=getWidth(),h=getHeight();if(w<8||h<8)return;
   long now=System.currentTimeMillis();
   boolean hurt=now<memBossHurtUntil,grin=now<memBossGrinUntil;
   float cx=w/2f,r=Math.min(w,h)*0.36f;
   float cy=h*0.54f+(animOn()?(float)Math.sin(now/420.0)*r*0.05f:0);
   Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   memOval(cv,p,0x55000000,cx-r*0.95f,cy+r*0.82f,cx+r*0.95f,cy+r*1.08f);
   p.setColor(0xFFFEF3C7);
   cv.drawPath(memPoly(cx-r*0.62f,cy-r*0.55f,cx-r*1.05f,cy-r*1.05f,
    cx-r*0.30f,cy-r*0.78f),p);
   cv.drawPath(memPoly(cx+r*0.62f,cy-r*0.55f,cx+r*1.05f,cy-r*1.05f,
    cx+r*0.30f,cy-r*0.78f),p);
   memOval(cv,p,0xFF7C3AED,cx-r*1.02f,cy-r*0.10f,cx-r*0.68f,cy+r*0.42f);
   memOval(cv,p,0xFF7C3AED,cx+r*0.68f,cy-r*0.10f,cx+r*1.02f,cy+r*0.42f);
   p.setShader(new RadialGradient(cx-r*0.3f,cy-r*0.4f,r*1.6f,
    new int[]{0xFFC084FC,0xFF7C3AED,0xFF3B0764},null,Shader.TileMode.CLAMP));
   cv.drawOval(cx-r*0.82f,cy-r*0.85f,cx+r*0.82f,cy+r*0.95f,p);p.setShader(null);
   memOval(cv,p,0x66F472B6,cx-r*0.72f,cy+r*0.18f,cx-r*0.38f,cy+r*0.48f);
   memOval(cv,p,0x66F472B6,cx+r*0.38f,cy+r*0.18f,cx+r*0.72f,cy+r*0.48f);
   Path cr=memPoly(cx-r*0.42f,cy-r*0.72f,cx-r*0.42f,cy-r*1.05f,cx-r*0.20f,cy-r*0.82f,
    cx,cy-r*1.18f,cx+r*0.20f,cy-r*0.82f,cx+r*0.42f,cy-r*1.05f,cx+r*0.42f,cy-r*0.72f);
   p.setShader(new LinearGradient(cx,cy-r*1.2f,cx,cy-r*0.7f,
    new int[]{0xFFFEF3C7,0xFFFFD700,0xFFB8860B},null,Shader.TileMode.CLAMP));
   cv.drawPath(cr,p);p.setShader(null);
   memCirc(cv,p,0xFFEF4444,cx,cy-r*0.84f,r*0.09f);
   for(float ex:new float[]{cx-r*0.34f,cx+r*0.34f}){
    if(hurt){memLine(cv,p,0xFF1E1B4B,r*0.09f,ex-r*0.14f,cy-r*0.38f,ex+r*0.14f,cy-r*0.10f);
     memLine(cv,p,0xFF1E1B4B,r*0.09f,ex+r*0.14f,cy-r*0.38f,ex-r*0.14f,cy-r*0.10f);}
    else{memOval(cv,p,0xFFFFFFFF,ex-r*0.17f,cy-r*0.42f,ex+r*0.17f,cy-r*0.04f);
     memCirc(cv,p,0xFFDC2626,ex,cy-r*0.23f,r*0.085f);
     memCirc(cv,p,0xFF111827,ex,cy-r*0.23f,r*0.04f);}}
   memLine(cv,p,0xFF2E1065,r*0.11f,cx-r*0.52f,cy-r*0.52f,cx-r*0.16f,cy-r*0.36f);
   memLine(cv,p,0xFF2E1065,r*0.11f,cx+r*0.52f,cy-r*0.52f,cx+r*0.16f,cy-r*0.36f);
   memCirc(cv,p,0xFF4C1D95,cx-r*0.10f,cy+r*0.10f,r*0.05f);
   memCirc(cv,p,0xFF4C1D95,cx+r*0.10f,cy+r*0.10f,r*0.05f);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(r*0.09f);
   p.setStrokeCap(Paint.Cap.ROUND);p.setColor(0xFF2E1065);
   cv.drawArc(cx-r*0.42f,cy+r*0.05f,cx+r*0.42f,cy+r*(grin?0.85f:0.62f),
    15,150,false,p);p.setStyle(Paint.Style.FILL);
   p.setColor(0xFFFFFFFF);
   cv.drawPath(memPoly(cx-r*0.34f,cy+r*0.34f,cx-r*0.18f,cy+r*0.34f,cx-r*0.26f,cy+r*0.62f),p);
   cv.drawPath(memPoly(cx+r*0.18f,cy+r*0.34f,cx+r*0.34f,cy+r*0.34f,cx+r*0.26f,cy+r*0.62f),p);
   for(float sx:new float[]{-1f,1f})
    for(int i=0;i<3;i++)
     memLine(cv,p,0xFFFEF3C7,r*0.07f,cx+sx*r*0.88f,cy+r*(0.55f+i*0.16f),
      cx+sx*r*1.12f,cy+r*(0.48f+i*0.16f));
   if(animOn()&&isAttachedToWindow())postInvalidateDelayed(90);}}
 void updateMemoryHud(){
  if(memPointsTv!=null)memPointsTv.setText(
   "⭐ "+num(gamePoints("memory"))+" "+t("Points","Points"));
  if(memCoinsTv!=null)memCoinsTv.setText("🪙 "+num(garageCoins())+" Coin");
  if(memLifeTv!=null)memLifeTv.setText("❤️ "+t("Life ","Life ")
   +(lifeUnlimited()?"∞":num(Math.max(0,1-memLivesUsed))));
  if(memHudTv!=null)memHudTv.setText("⭐ "+num(gamePoints("memory")));
  if(memStatMovesTv!=null)memStatMovesTv.setText(t("🎯 চাল","🎯 Moves")
   +"\n"+num(memMoves)+(memMode==2?"/"+num(memMoveLimit()):""));
  if(memStatPairsTv!=null)memStatPairsTv.setText(t("🃏 জোড়া","🃏 Pairs")
   +"\n"+num(memPairs)+"/"+num(memPairTotal()));
  if(memStatComboTv!=null)memStatComboTv.setText(
   (memCombo>=3?"🔥 ":"⚡ ")+"Combo\nx"+num(memCombo));
  if(memStatTimeTv!=null)memStatTimeTv.setText("⏱️ "+t("সময়","Time")+"\n"
   +((memMode==1||memMode==4)?memTime(memTimeLeft):memTime(memElapsedSec))
   +(memFreezeSec>0?"  ❄️"+num(memFreezeSec)+"s":""));
  if(memStatusTv!=null){
   if(memMode==5){memStatusTv.setVisibility(View.VISIBLE);
    memStatusTv.setText("👥 "+t("খেলোয়াড় ","Player ")+num(memTurn+1)
     +t("-এর পালা"," to play")+"  •  P1 "+num(memP1)+" — P2 "+num(memP2));}
   else memStatusTv.setVisibility(View.GONE);}
  if(memMode==4&&memBossTv!=null){int left=memPairTotal()-memPairs;
   memBossTv.setText(t("👹 Boss-এর HP: ","👹 Boss HP: ")+num(left)+"/"
    +num(memPairTotal())
    +t(" — জোড়া মেলালেই Boss আঘাত পাবে!"," — match a pair to hit the Boss!"));
   if(memBossHp!=null)memBossHp.setProgress(left);
   if(memBossView!=null)memBossView.invalidate();}}
 void paintMemoryCell(int idx){
  Button b=memCells[idx];if(b==null)return;
  int[] tc=memoryThemeColorsFor(memoryThemeIdx());
  int sk=memorySeasonalKind();
  if(sk==0)tc=new int[]{0xFF7C2D12,0xFFFDBA74};
  else if(sk==1)tc=new int[]{0xFF0C4A6E,0xFFBAE6FD};
  else if(sk==2)tc=new int[]{0xFF92400E,0xFFFDE68A};
  else if(sk==3)tc=new int[]{0xFF164E63,0xFF67E8F9};
  else if(sk==4)tc=new int[]{0xFF052E16,0xFFFFD700};
  else if(sk==5)tc=new int[]{0xFF134E4A,0xFFFFD700};
  else if(sk==6)tc=new int[]{0xFF064E3B,0xFFA7F3D0};
  boolean up=memOpen[idx]||memDone[idx]||memPeek;
  int icon=memDeck.get(idx);
  boolean golden=up&&icon==memGolden&&eventOn("memory");
  boolean treasure=up&&!golden&&icon==memTreasure&&eventOn("memory");
  String banner=golden?"Golden Pair":treasure?"Treasure Pair":"";
  int[] fc=memoryFaceColors(icon);
  if(b instanceof MemCardView)
   ((MemCardView)b).setCard(icon,memoryIconName(icon),
    banner,up,memDone[idx],tc[0],tc[1],fc[0],fc[1]);
  b.setContentDescription(up
   ?memoryIconName(icon)+(banner.isEmpty()?"":" — "+banner)
    +(memDone[idx]?t(" (মিলেছে)"," (matched)"):"")
   :t("বন্ধ Card","Face-down card"));}
 void flipMemoryCard(int idx,boolean reveal){
  Button b=memCells[idx];if(b==null||!animOn()){paintMemoryCell(idx);return;}
  b.setCameraDistance(dp(900));
  b.animate().rotationY(90f).setDuration(110)
   .setInterpolator(new android.view.animation.AccelerateInterpolator())
   .withEndAction(()->{paintMemoryCell(idx);b.setRotationY(-90f);
    b.animate().rotationY(0f).setDuration(130)
     .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();})
   .start();}
 void showMemoryGame(boolean peek){
  stopTimers();screen="memory";tab="games";backTo=()->showGames();palette();
  applyGameOrientation("memory");
  boolean land=isLandscape();
  LinearLayout l=col();
  // ---- Hero: Back | art | title (one line, auto-size) | Pause | Hint,
  // then a separate organised Points/Coin/Life pill row ----
  int[] tc=memoryThemeColorsFor(memoryThemeIdx());
  LinearLayout hero=card();hero.setPadding(dp(8),dp(6),dp(8),dp(6));
  ((LinearLayout.LayoutParams)hero.getLayoutParams()).setMargins(0,0,0,dp(6));
  hero.setBackground(grad3(blend(tc[0],0xFF000000,0.25f),tc[0],
   blend(tc[0],0xFF000000,0.55f),20,2,0xFFFFD700));
  LinearLayout hr=row();hr.setGravity(Gravity.CENTER_VERTICAL);
  Button back=memoryActionBtn(t("⬅ Back","⬅ Back"),
   0xFF334155,0xFF64748B,0xFFFFFFFF);
  back.setLayoutParams(new LinearLayout.LayoutParams(dp(56),dp(44)));
  compactBtn(back,44,12);memoryOneLine(back,10,12);
  back.setContentDescription(t("Back — Setup-এ ফিরুন (খেলা Save থাকবে)",
   "Back to Memory Match setup (game is saved)"));
  back.setOnClickListener(v->{saveCurrentGame();
   handler.removeCallbacks(memTick);memRunning=false;
   showGameSetup("memory");});
  hr.addView(back);addHGap(hr,8);
  LinearLayout ht=col();ht.setLayoutParams(weight());
  TextView title=tv("🧠 Memory Match",18,0xFFFFF8E7,true);
  memoryOneLine(title,12,19);ht.addView(title);
  TextView sub=tv(memoryModeNames()[memMode]+"  •  "
   +memoryBoardNames()[memBoard]+"  •  "+memoryDiffNames()[memDiff],
   11.5f,0xFFFFD700,true);
  memoryOneLine(sub,8,12);ht.addView(sub);hr.addView(ht);addHGap(hr,6);
  Button pause=memoryActionBtn("❚❚",0xFFB45309,0xFFF59E0B,0xFF2A1503);
  pause.setLayoutParams(new LinearLayout.LayoutParams(dp(46),dp(44)));
  compactBtn(pause,44,15);
  pause.setContentDescription(t("Pause / Option","Pause / options"));
  pause.setOnClickListener(v->showGameOptions("memory"));hr.addView(pause);
  hero.addView(hr);
  LinearLayout hudRow=row();hudRow.setPadding(0,dp(6),0,0);
  memPointsTv=memoryPill(0xFF451A03,0xFFFFD700,0xFFFFD54A);
  memCoinsTv=memoryPill(0xFF422006,0xFFF59E0B,0xFFFDE68A);
  memLifeTv=memoryPill(0xFF4C0519,0xFFFB7185,0xFFFFC7D1);
  hudRow.addView(memPointsTv);addHGap(hudRow,6);
  hudRow.addView(memCoinsTv);addHGap(hudRow,6);
  hudRow.addView(memLifeTv);hero.addView(hudRow);
  l.addView(hero);
  memBossView=null;memBossTv=null;memBossHp=null;
  if(memMode==4){LinearLayout boss=row();
   boss.setPadding(dp(8),dp(4),dp(8),dp(4));
   boss.setBackground(grad3(0xFF4C0519,0xFF7F1D1D,0xFF1E1B4B,16,2,0xFFFFD700));
   boss.setElevation(dp(5));
   LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(-1,-2);
   blp.setMargins(0,0,0,dp(6));boss.setLayoutParams(blp);
   memBossView=new MemoryBossView();
   memBossView.setLayoutParams(new LinearLayout.LayoutParams(
    dp(land?52:64),dp(land?52:64)));
   memBossView.setContentDescription(t("Boss দানব","Boss monster"));
   boss.addView(memBossView);addHGap(boss,8);
   LinearLayout bt=col();bt.setLayoutParams(weight());
   memBossTv=tv("",12.5f,0xFFFFF8E7,true);
   memBossTv.setSingleLine(false);memBossTv.setEllipsize(null);bt.addView(memBossTv);
   memBossHp=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
   memBossHp.setMax(memPairTotal());
   memBossHp.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(10)));
   bt.addView(memBossHp);boss.addView(bt);l.addView(boss);}
  // ---- Stats: fixed 4-chip grid (Moves/Pairs/Combo/Time), never a
  // long line wrapping mid-item; Friend turn gets its own clean line ----
  LinearLayout stats=col();stats.setPadding(dp(6),dp(5),dp(6),dp(5));
  stats.setBackground(bg(CARD2,16,1,LINE));stats.setElevation(dp(4));
  LinearLayout.LayoutParams statsLp=new LinearLayout.LayoutParams(-1,-2);
  statsLp.setMargins(0,0,0,dp(6));stats.setLayoutParams(statsLp);
  LinearLayout statRow=row();
  memStatMovesTv=memoryStat(0xFF38BDF8);
  memStatPairsTv=memoryStat(0xFFA78BFA);
  memStatComboTv=memoryStat(0xFFFB923C);
  memStatTimeTv=memoryStat(0xFF34D399);
  statRow.addView(memStatMovesTv);addHGap(statRow,5);
  statRow.addView(memStatPairsTv);addHGap(statRow,5);
  statRow.addView(memStatComboTv);addHGap(statRow,5);
  statRow.addView(memStatTimeTv);stats.addView(statRow);
  memStatusTv=tv("",12,hudAccent(),true);
  memStatusTv.setGravity(Gravity.CENTER);memStatusTv.setSingleLine(false);
  memStatusTv.setEllipsize(null);memStatusTv.setPadding(0,dp(4),0,0);
  memStatusTv.setVisibility(View.GONE);stats.addView(memStatusTv);
  l.addView(stats);
  // ---- Daily Mission premium card + Golden/Treasure legend ----
  LinearLayout missionCard=row();missionCard.setGravity(Gravity.CENTER_VERTICAL);
  missionCard.setPadding(dp(9),dp(6),dp(9),dp(6));
  missionCard.setBackground(grad3(0xFF581C87,0xFF3B0764,0xFF1E1B4B,
   16,2,0xFFFFD700));
  missionCard.setElevation(dp(5));
  LinearLayout.LayoutParams missionLp=new LinearLayout.LayoutParams(-1,-2);
  missionLp.setMargins(0,0,0,dp(6));missionCard.setLayoutParams(missionLp);
  TextView missionIcon=tv("🎯",land?15:18,0xFF2A1503,true);
  missionIcon.setGravity(Gravity.CENTER);
  missionIcon.setBackground(bg(0xFFFFD700,999,2,0xFFB45309));
  missionIcon.setLayoutParams(new LinearLayout.LayoutParams(
   dp(land?34:40),dp(land?34:40)));
  missionCard.addView(missionIcon);addHGap(missionCard,8);
  LinearLayout missionText=col();missionText.setLayoutParams(weight());
  TextView mission=tv(missionLine("memory"),land?10.5f:11.5f,0xFFFFF8E7,true);
  mission.setSingleLine(false);mission.setEllipsize(null);
  missionText.addView(mission);
  TextView legend=tv(eventOn("memory")
   ?"⭐ Golden Pair +"+num(25)+" 🪙  •  💎 Treasure Pair +"+num(15)+" 🪙"
   :t("⭐ Golden/Treasure Pair এখন বন্ধ — Pause থেকে চালু করুন",
     "⭐ Golden/Treasure Pair is off — turn it on in Pause"),
   land?9.5f:10.5f,0xFFFFD54A,true);
  legend.setSingleLine(false);legend.setEllipsize(null);
  missionText.addView(legend);missionCard.addView(missionText);
  l.addView(missionCard);
  // Hint: one wide, easy-tap button right above the board (never a
  // small corner button nobody taps). New game/Garage/Power live in
  // Pause, so the play screen carries no unnecessary buttons.
  Button hint=memoryActionBtn("💡 "+t("Hint — এক জোড়া দেখুন","Hint — peek one pair")
   +"   "+hintShortLabel("memory").substring(2),
   0xFF0F766E,0xFF2DD4BF,0xFFFFFFFF);
  LinearLayout.LayoutParams hintLp=new LinearLayout.LayoutParams(-1,dp(land?42:50));
  hintLp.setMargins(0,0,0,dp(6));hint.setLayoutParams(hintLp);
  compactBtn(hint,land?42:50,15);memoryOneLine(hint,11,15);
  hint.setContentDescription(t("Hint — এক জোড়া দেখুন","Hint — peek one pair"));
  hint.setOnClickListener(v->memoryHint(hint));l.addView(hint);
  // ---- Board fills all remaining height (weighted rows/cells);
  // min cell height keeps the scroll fallback usable on small screens
  // or large text, in both portrait and landscape ----
  int cols=memCols(),rows=memRows();
  memCells=new Button[memDeck.size()];
  float screenDp=getResources().getDisplayMetrics().heightPixels
   /getResources().getDisplayMetrics().density;
  int cellH=(int)Math.max(42,Math.min(land?88:118,
   (screenDp-(land?210:300)-(memMode==4?(land?58:76):0))/rows-6));
  LinearLayout board=col();
  board.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1f));
  for(int r=0;r<rows;r++){LinearLayout rowL=row();
   rowL.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1f));
   rowL.setMinimumHeight(dp(cellH));
   for(int c=0;c<cols;c++){final int idx=r*cols+c;
    MemCardView b=new MemCardView();
    b.setLayoutParams(new LinearLayout.LayoutParams(0,-1,1f));
    b.setMinimumHeight(dp(cellH));memCells[idx]=b;
    b.setOnClickListener(v->memoryTap(idx));
    rowL.addView(b);if(c<cols-1)addHGap(rowL,6);}
   board.addView(rowL);if(r<rows-1)addGap(board,6);}
  l.addView(board);addGap(l,7);
  scaffold(l,"games",true);
  for(int i=0;i<memCells.length;i++)paintMemoryCell(i);
  updateMemoryHud();
  memRunning=true;
  int peekSec=peek?new int[]{3,2,1,0}[memDiff]:0;
  if(peekSec>0){memPeek=true;memBusy=true;
   for(int i=0;i<memCells.length;i++)paintMemoryCell(i);
   toast(t("👀 মনে রাখুন! ","👀 Memorise! ")+num(peekSec)+t(" সেকেন্ড"," seconds"));
   handler.postDelayed(()->{if(!"memory".equals(screen))return;
    memPeek=false;memBusy=false;
    for(int i=0;i<memCells.length;i++)flipMemoryCard(i,false);},
    peekSec*1000L);}
  handler.removeCallbacks(memTick);handler.postDelayed(memTick,1000);
  startBackgroundSong();}
 void memoryPower(Button powerBtn){
  if(memOver||memBusy||memPeek)return;
  if(!isGold()&&memPowerUsed>=1){
   premiumLockGate(t("⚡ Power Card (Normal-এ ১ বার)","⚡ Power card (1 for Normal)"));return;}
  memPowerUsed++;memFreezeSec=10;playGameSound("star");vibrate(60);
  if(powerBtn!=null)powerBtn.setText("⚡ "+t("Power","Power")+(isGold()?" ∞":" "+num(Math.max(0,1-memPowerUsed))));
  memPeek=true;memBusy=true;
  for(int i=0;i<memCells.length;i++)paintMemoryCell(i);
  toast(t("⚡ Power! সব Card দেখুন + Timer Freeze ১০ সেকেন্ড",
   "⚡ Power! Peek all cards + timer frozen 10s"));
  handler.postDelayed(()->{if(!"memory".equals(screen))return;
   memPeek=false;memBusy=false;
   for(int i=0;i<memCells.length;i++)flipMemoryCard(i,false);},1000);}
 void memoryHint(Button hintBtn){
  if(memOver||memBusy||memPeek)return;
  int a=-1,b=-1;
  for(int i=0;i<memDeck.size()&&a<0;i++)if(!memDone[i]&&!memOpen[i])
   for(int j=i+1;j<memDeck.size();j++)
    if(!memDone[j]&&!memOpen[j]&&memDeck.get(j).equals(memDeck.get(i))){
     a=i;b=j;break;}
  if(a<0){toast(t("কোনো জোড়া বাকি নেই","No pair left"));return;}
  if(!tryConsumeHint("memory","Hint — Memory Match-এ এক জোড়া দেখা",
   "Hint — peek a Memory Match pair"))return;
  hintBtn.setText(hintShortLabel("memory"));playGameSound("hint");
  final int fa=a,fb=b;memBusy=true;
  memOpen[fa]=memOpen[fb]=true;flipMemoryCard(fa,true);flipMemoryCard(fb,true);
  handler.postDelayed(()->{if(!"memory".equals(screen))return;
   if(!memDone[fa])memOpen[fa]=false;if(!memDone[fb])memOpen[fb]=false;
   flipMemoryCard(fa,false);flipMemoryCard(fb,false);memBusy=false;},1100);}
 void memoryTap(int idx){
  if(memOver||memBusy||memPeek||memDone[idx]||memOpen[idx])return;
  memOpen[idx]=true;flipMemoryCard(idx,true);
  int sndPack=sp().getInt("memory_sound_pack",0);
  playGameSound(sndPack==1&&isGold()?"coin":sndPack==2&&isGold()?"hint":"turn");
  if(memFirst==-1){memFirst=idx;return;}
  memMoves++;final int first=memFirst;memFirst=-1;memBusy=true;
  if(memDeck.get(first).equals(memDeck.get(idx))){
   memDone[first]=memDone[idx]=true;memPairs++;memCombo++;
   if(memMode==5){if(memTurn==0)memP1++;else memP2++;}
   {String coll=sp().getString("memory_collection","");
    char key=(char)('a'+memDeck.get(idx));
    if(coll.indexOf(key)<0)sp().edit().putString("memory_collection",coll+key).apply();}
   memBossHurtUntil=System.currentTimeMillis()+900;
   if(memBossView!=null)memBossView.invalidate();
   memBestCombo=Math.max(memBestCombo,memCombo);
   int pts=10+memCombo*5+(memCombo>=3?10:0);memScore+=pts;
   addBonusPoints("memory",pts);
   playGameSound(memCombo>=3?"star":"correct");
   for(int cell:new int[]{first,idx}){
    paintMemoryCell(cell);
    if(animOn())memCells[cell].animate().scaleX(1.12f).scaleY(1.12f)
     .setDuration(140).withEndAction(()->memCells[cell].animate()
      .scaleX(1f).scaleY(1f).setDuration(180)
      .setInterpolator(new android.view.animation.OvershootInterpolator(2f))
      .start()).start();}
   if(eventOn("memory")&&memDeck.get(idx)==memGolden){
    addGarageCoins(25);toast(t("⭐ Golden Pair! +২৫ Coin","⭐ Golden Pair! +25 coins"));}
   else if(eventOn("memory")&&memDeck.get(idx)==memTreasure){
    addGarageCoins(15);toast(t("💎 Treasure Pair! +১৫ Coin","💎 Treasure Pair! +15 coins"));}
   else if(memCombo>=3)toast("🔥 Combo Fire x"+num(memCombo)+"  +"+num(pts)+" Points");
   missionAdd("dm_memory_pairs",1);
   missionSetMax("dm_memory_combo",memCombo);missionCheck("memory");
   sp().edit().putInt("memory_pairs_total",
    sp().getInt("memory_pairs_total",0)+1).apply();
   memBusy=false;updateMemoryHud();saveCurrentGame();
   if(memPairs>=memPairTotal())memoryWin();
   else if(memMode==2&&memMoves>=memMoveLimit())memoryGameOver(false);
  }else{
   memCombo=0;playGameSound("wrong");
   memBossGrinUntil=System.currentTimeMillis()+900;
   if(memBossView!=null)memBossView.invalidate();
   if(memMode==5)memTurn=1-memTurn;
   updateMemoryHud();
   int backMs=new int[]{900,700,550,400}[memDiff];
   handler.postDelayed(()->{if(!"memory".equals(screen))return;
    memOpen[first]=memOpen[idx]=false;
    flipMemoryCard(first,false);flipMemoryCard(idx,false);
    memBusy=false;saveCurrentGame();
    if(memMode==2&&memMoves>=memMoveLimit()&&memPairs<memPairTotal())
     memoryGameOver(false);},backMs);}}
 void memoryWin(){
  memOver=true;memRunning=false;handler.removeCallbacks(memTick);
  clearSavedGame("memory");
  int pairs=memPairTotal();
  boolean perfect=memMoves==pairs;
  String grade=memMoves<=pairs+2?"S":memMoves<=pairs*3/2?"A"
   :memMoves<=pairs*2?"B":"C";
  int prize=grade.equals("S")?120:grade.equals("A")?90
   :grade.equals("B")?60:40;
  prize=prize*pairs/8;
  if(memMode==4)prize*=3; // Boss prize
  if(isGold()&&new Random().nextBoolean())prize*=2;
  int dailyBonus=0;
  if(memMode==3&&!todayKey().equals(sp().getString("memory_daily_day",""))){
   dailyBonus=50;sp().edit().putString("memory_daily_day",todayKey())
    .putInt("stat_memory_daily",sp().getInt("stat_memory_daily",0)+1).apply();}
  addGarageCoins(prize+dailyBonus);
  SharedPreferences.Editor e=sp().edit();
  e.putInt("memory_wins",sp().getInt("memory_wins",0)+1);
  e.putInt("memory_level",sp().getInt("memory_level",1)+1);
  int tourney=sp().getInt("memory_tourney",0)+1;
  if(tourney>=5){tourney=0;addGarageCoins(300);
   toast(t("🏆 Tournament জয়! +৩০০ Coin","🏆 Tournament won! +300 coins"));}
  e.putInt("memory_tourney",tourney);
  if(perfect)e.putInt("stat_memory_perfect",sp().getInt("stat_memory_perfect",0)+1);
  e.putInt("memory_best_combo",Math.max(sp().getInt("memory_best_combo",0),memBestCombo));
  int best=sp().getInt("memory_best_moves",0);
  if(best==0||memMoves<best)e.putInt("memory_best_moves",memMoves);
  int bestTime=sp().getInt("memory_best_time",0);
  if(bestTime==0||memElapsedSec<bestTime)e.putInt("memory_best_time",memElapsedSec);
  e.apply();
  missionAdd("dm_memory_wins",1);missionCheck("memory");
  int earned=recordGame("memory",memScore,0);
  weeklyGameFinished("memory");awardBadgeRewards();
  playGameSound("win");
  celebrate(memMode==4?t("👹 Boss পরাজিত! 🎉","👹 Boss defeated! 🎉")
   :t("🎉 Memory Match শেষ!","🎉 Memory Match complete!"),
   t("🏅 Grade: ","🏅 Grade: ")+grade
   +(perfect?t("  •  💎 Perfect!","  •  💎 Perfect!"):"")
   +"\n"+t("চাল: ","Moves: ")+num(memMoves)
   +"  •  ⏱️ "+memTime(memElapsedSec)
   +"  •  🔥 Combo x"+num(memBestCombo)
   +"\n⭐ Points: "+num(memScore+earned)
   +"\n🪙 "+t("Prize: +","Prize: +")+num(prize+dailyBonus)+" Coin"
   +(dailyBonus>0?t(" (Daily Challenge বোনাসসহ)"," (incl. Daily Challenge bonus)"):"")
   +(memMode==5?"\n👥 "+(memP1==memP2?t("ড্র!","Draw!")
     :t("খেলোয়াড় ","Player ")+num(memP1>memP2?1:2)+t(" জিতেছে!"," wins!"))
     +"  •  P1 "+num(memP1)+" — P2 "+num(memP2):"")
   +"\n🏅 Level "+num(sp().getInt("memory_level",1))
   +"  •  🏆 Tournament "+num(sp().getInt("memory_tourney",0))+"/5"
   +"\n"+missionLine("memory"),
   ()->startMemoryGame());}
 void memoryGameOver(boolean fromLife){
  if(memOver)return;memOver=true;memRunning=false;
  handler.removeCallbacks(memTick);playGameSound("gameover");
  boolean canLife=canUseLife(memLivesUsed);
  premiumDialog(t("⏰ সময়/চাল শেষ!","⏰ Out of time/moves!"),null,
   tv(t("জোড়া মিলেছে ","Pairs matched ")+num(memPairs)+"/"+num(memPairTotal())
    +"\n"+t("চাল: ","Moves: ")+num(memMoves)+"  •  ⏱️ "+memTime(memElapsedSec)
    +"\n⭐ Points: "+num(memScore),15,TEXT),
   new String[]{lifeLabel(memLivesUsed),
    t("↻ নতুন খেলা","↻ New game"),t("🏠 হোম","🏠 Home")},
   new int[]{0,1,2},
   new Runnable[]{()->{
     if(!canLife){lifeGate();return;}
     memLivesUsed++;recordLifeUse();memOver=false;memRunning=true;
     if(memMode==1||memMode==4)memTimeLeft+=30;
     if(memMode==2)memMoves=Math.max(0,memMoves-10);
     toast(lifeToast(t("ওইখান থেকেই আবার চলছে!","continuing from there!"),
      t("continuing from there!","continuing from there!")));
     updateMemoryHud();saveCurrentGame();
     handler.removeCallbacks(memTick);handler.postDelayed(memTick,1000);},
    ()->{recordGame("memory",memScore,0);weeklyGameFinished("memory");
     clearSavedGame("memory");startMemoryGame();},
    ()->{recordGame("memory",memScore,0);weeklyGameFinished("memory");
     clearSavedGame("memory");showHome();}},false);}
 class MemFaceView extends View{
  final int icon,state;
  MemFaceView(int icon,int state){super(MainActivity.this);
   this.icon=icon;this.state=state;}
  protected void onDraw(Canvas cv){
   float w=getWidth(),h=getHeight();if(w<8||h<8)return;
   Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   p.setShader(new LinearGradient(0,0,w,h,state==0
    ?new int[]{0xFF374151,0xFF111827}:new int[]{0xFFFFFFFF,0xFFFFF3D6},
    null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(dp(1),dp(1),w-dp(1),h-dp(1),dp(12),dp(12),p);p.setShader(null);
   if(state==0){
    float cx=w/2f,cy=h/2f,s2=Math.min(w,h);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(s2*0.09f);p.setColor(0xFFFFD700);
    cv.drawArc(cx-s2*0.20f,cy-s2*0.42f,cx+s2*0.20f,cy+s2*0.02f,180,180,false,p);
    p.setStyle(Paint.Style.FILL);
    cv.drawRoundRect(cx-s2*0.28f,cy-s2*0.08f,cx+s2*0.28f,cy+s2*0.38f,s2*0.08f,s2*0.08f,p);
    memCirc(cv,p,0xFF451A03,cx,cy+s2*0.10f,s2*0.075f);
    memLine(cv,p,0xFF451A03,s2*0.07f,cx,cy+s2*0.14f,cx,cy+s2*0.28f);
   }else{
    drawMemoryFaceArt(cv,icon,w/2f,h/2f,Math.min(w,h)*0.36f);
    if(state==1){p.setColor(0xB8E5E7EB);
     cv.drawRoundRect(dp(1),dp(1),w-dp(1),h-dp(1),dp(12),dp(12),p);
     p.setColor(0xFF6B7280);p.setTextAlign(Paint.Align.CENTER);
     p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(Math.min(w,h)*0.42f);
     cv.drawText("?",w/2f,h/2f+Math.min(w,h)*0.15f,p);}}
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.5f));
   p.setColor(state==2?0xFF16A34A:0xFFFFD700);
   cv.drawRoundRect(dp(1),dp(1),w-dp(1),h-dp(1),dp(12),dp(12),p);
   p.setStyle(Paint.Style.FILL);}}
 void showMemoryCollection(){stopTimers();screen="memorycollection";tab="games";
  backTo=()->showGameSetup("memory");palette();
  LinearLayout l=col();
  pageTitle(l,t("🃏 Memory Collection","🃏 Memory Collection"),
   ()->showGameSetup("memory"));
  int limit=memoryCollectionVisible(),got=memoryCollectionCount(limit);
  LinearLayout head=card();
  head.addView(tv(t("সংগ্রহ: ","Collected: ")+num(got)+"/"+num(limit)
   +(isGold()?t("  •  পুরো Collection খোলা 👑","  •  Full collection unlocked 👑")
    :t("  •  Normal-এ সীমিত Collection (৯/১৮)","  •  Limited collection for Normal (9/18)")),
   15,TEXT,true));
  ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
  pb.setMax(limit);pb.setProgress(got);
  pb.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(12)));head.addView(pb);
  TextView how=tv(t("খেলায় জোড়া মেলালেই সেই ছবি Collection-এ যোগ হয়।",
   "Match a pair in game and that picture joins your collection."),12,MUTED);
  how.setSingleLine(false);how.setEllipsize(null);head.addView(how);
  l.addView(head);addGap(l,6);
  for(int r0=0;r0<MEM_ICONS.length;r0+=3){LinearLayout rowL=row();
   for(int c0=0;c0<3&&r0+c0<MEM_ICONS.length;c0++){final int idx=r0+c0;
    boolean locked=idx>=limit,collected=memoryCollected(idx);
    LinearLayout cell=card();cell.setPadding(dp(6),dp(6),dp(6),dp(6));
    cell.setLayoutParams(weight());
    MemFaceView fv=new MemFaceView(idx,locked?0:collected?2:1);
    fv.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(64)));
    fv.setContentDescription(locked?t("Premium Collection","Premium collection")
     :memoryIconName(idx));
    cell.addView(fv);
    TextView nm=tv(locked?"⭐ Premium":memoryIconName(idx),12,TEXT,true);
    nm.setGravity(Gravity.CENTER);nm.setSingleLine(false);nm.setEllipsize(null);
    cell.addView(nm);
    TextView st=tv(locked?t("👑 Premium-এ খুলবে","👑 Unlocks with Premium")
     :collected?t("✅ সংগ্রহ হয়েছে","✅ Collected"):t("এখনো পাননি","Not yet"),
     11,collected&&!locked?0xFF16A34A:MUTED,true);
    st.setGravity(Gravity.CENTER);st.setSingleLine(false);st.setEllipsize(null);
    cell.addView(st);
    cell.setOnClickListener(v->{if(locked)
      premiumLockGate(t("🃏 পুরো Collection (১৮/১৮)","🃏 Full collection (18/18)"));
     else toast(memoryIconName(idx)+(collected
      ?t(" — ✅ সংগ্রহ হয়েছে"," — ✅ collected")
      :t(" — খেলায় জোড়া মেলালে পাবেন"," — match its pair in game to collect it")));});
    rowL.addView(cell);if(c0<2)addHGap(rowL,6);}
   l.addView(rowL);addGap(l,6);}
  if(!isGold()){Button up=btn(t("👑 Premium-এ পুরো Collection (১৮/১৮) খুলুন",
    "👑 Unlock the full collection (18/18) with Premium"),true);
   up.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));compactBtn(up,48,13.5f);
   up.setOnClickListener(v->premiumLockGate(
    t("🃏 পুরো Collection (১৮/১৮)","🃏 Full collection (18/18)")));
   l.addView(up);}
  scaffold(l,"games");}
 void showMemoryInto(LinearLayout l){enterGame("memory");}

 void showGames(){stopTimers();screen="games";tab="games";backTo=null;palette();
  LinearLayout l=col();
  compactTitle(l,t("🎮 সব গেম","🎮 All Games"),null);
  TextView sub=tv(t("৪টি গেমই Offline • Points, Level ও Badge",
   "All 4 games offline • Points, levels & badges"),12,hudMuted(),true);
  sub.setGravity(Gravity.CENTER);sub.setSingleLine(false);
  sub.setEllipsize(null);l.addView(sub);addGap(l,7);
  addGameCards(l);
  scaffold(l,"games");}
 // ---------- badges ----------
 static class Badge{String icon,titleBn,titleEn,descBn,descEn,group;boolean unlocked;String progress;
  Badge(String i,String tb,String te,String db,String de,boolean u,String p,String g){icon=i;titleBn=tb;titleEn=te;descBn=db;descEn=de;unlocked=u;progress=p;group=g;}}
 List<Badge> badges(){List<Badge> out=new ArrayList<>();
  // v4.8: badge goals made much harder at the user's request —
  // every gameplay target raised several-fold; level/points
  // targets raised but kept balanced. Gold tiers unchanged.
  int pts=totalPoints(),played=playedTotal();
  java.util.function.BiFunction<Integer,Integer,String> prog=
   (v,g)->num(Math.min(v,g))+"/"+num(g);
  // Tic Tac Toe
  out.add(new Badge("❌⭕","৫টি জয়","5 Wins","Tic Tac Toe-তে ৫টি জয়","Win 5 Tic Tac Toe games",sp().getInt("ttt_wins",0)>=5,prog.apply(sp().getInt("ttt_wins",0),5),"tictactoe"));
  out.add(new Badge("🏆","২৫টি জয়","25 Wins","Tic Tac Toe-তে ২৫টি জয়","Win 25 Tic Tac Toe games",sp().getInt("ttt_wins",0)>=25,prog.apply(sp().getInt("ttt_wins",0),25),"tictactoe"));
  out.add(new Badge("👑","১০০টি জয়","100 Wins","Tic Tac Toe-তে ১০০টি জয়","Win 100 Tic Tac Toe games",sp().getInt("ttt_wins",0)>=100,prog.apply(sp().getInt("ttt_wins",0),100),"tictactoe"));
  out.add(new Badge("🔥","কঠিনে ৫ জয়","5 Hard Wins","কঠিন Level-এ Computer-কে ৫ বার হারান","Beat the computer on Hard 5 times",sp().getInt("ttt_hard_wins",0)>=5,prog.apply(sp().getInt("ttt_hard_wins",0),5),"tictactoe"));
  out.add(new Badge("💎","কঠিনে ২৫ জয়","25 Hard Wins","কঠিন Level-এ ২৫টি জয়","Win 25 games on Hard",sp().getInt("ttt_hard_wins",0)>=25,prog.apply(sp().getInt("ttt_hard_wins",0),25),"tictactoe"));
  out.add(new Badge("🤝","২৫টি ড্র","25 Draws","Tic Tac Toe-তে ২৫টি ড্র করুন","Draw 25 Tic Tac Toe games",sp().getInt("ttt_draws",0)>=25,prog.apply(sp().getInt("ttt_draws",0),25),"tictactoe"));
  out.add(new Badge("👥","২ জনে ১০ খেলা","10 2-Player Games","২ জন খেলোয়াড় Mode-এ ১০ বার খেলুন","Play 10 2-player games",sp().getInt("ttt_2p_games",0)>=10,prog.apply(sp().getInt("ttt_2p_games",0),10),"tictactoe"));
  // Snake
  out.add(new Badge("🐍","Snake স্টার","Snake Star","Snake-এ Score ২৫০+","Score 250+ in Snake",sp().getInt("best_snake",0)>=250,prog.apply(sp().getInt("best_snake",0),250),"snake"));
  out.add(new Badge("🐲","Snake ড্রাগন","Snake Dragon","Snake-এ Score ৫০০+","Score 500+ in Snake",sp().getInt("best_snake",0)>=500,prog.apply(sp().getInt("best_snake",0),500),"snake"));
  out.add(new Badge("🏆","Snake কিং","Snake King","Snake-এ Score ১,০০০+","Score 1,000+ in Snake",sp().getInt("best_snake",0)>=1000,prog.apply(sp().getInt("best_snake",0),1000),"snake"));
  out.add(new Badge("📏","লম্বা সাপ ২৫","Long Snake 25","Snake-এর দৈর্ঘ্য ২৫ করুন","Grow the snake to length 25",sp().getInt("best_snake_length",0)>=25,prog.apply(sp().getInt("best_snake_length",0),25),"snake"));
  out.add(new Badge("🐍","লম্বা সাপ ৪০","Long Snake 40","Snake-এর দৈর্ঘ্য ৪০ করুন","Grow the snake to length 40",sp().getInt("best_snake_length",0)>=40,prog.apply(sp().getInt("best_snake_length",0),40),"snake"));
  out.add(new Badge("🐸","৫০০টি খাবার","500 Snake Foods","Snake-এ মোট ৫০০টি খাবার খান","Eat 500 foods in Snake in total",sp().getInt("stat_snake_food",0)>=500,prog.apply(sp().getInt("stat_snake_food",0),500),"snake"));
  out.add(new Badge("🎮","৫০ বার Snake","50 Snake Games","মোট ৫০ বার Snake খেলুন","Play 50 Snake games",sp().getInt("played_snake",0)>=50,prog.apply(sp().getInt("played_snake",0),50),"snake"));
  // Car Racing
  out.add(new Badge("🏎️","১০টি রেস","10 Races","Car Racing ১০ বার শেষ করুন","Finish 10 Car Racing games",sp().getInt("played_racing",0)>=10,prog.apply(sp().getInt("played_racing",0),10),"racing"));
  out.add(new Badge("🛣️","১,৫০০ মিটার","1,500 Metres","এক রেসে ১,৫০০ মিটার যান","Drive 1,500 metres in one race",sp().getInt("best_racing_distance",0)>=1500,prog.apply(sp().getInt("best_racing_distance",0),1500),"racing"));
  out.add(new Badge("🚀","৫,০০০ মিটার","5,000 Metres","এক রেসে ৫,০০০ মিটার যান","Drive 5,000 metres in one race",sp().getInt("best_racing_distance",0)>=5000,prog.apply(sp().getInt("best_racing_distance",0),5000),"racing"));
  out.add(new Badge("🪙","Coin সংগ্রাহক","Coin Collector","এক রেসে ৪০টি Coin নিন","Grab 40 coins in one race",sp().getInt("best_racing_coins",0)>=40,prog.apply(sp().getInt("best_racing_coins",0),40),"racing"));
  out.add(new Badge("💨","৫০টি Overtake","50 Overtakes","এক রেসে ৫০টি গাড়ি পেছনে ফেলুন","Overtake 50 cars in one race",sp().getInt("best_racing_overtaken",0)>=50,prog.apply(sp().getInt("best_racing_overtaken",0),50),"racing"));
  out.add(new Badge("⭐","Racing Score ১,৫০০","Racing Score 1,500","Car Racing-এ Score ১,৫০০+","Score 1,500+ in Car Racing",sp().getInt("best_racing",0)>=1500,prog.apply(sp().getInt("best_racing",0),1500),"racing"));
  out.add(new Badge("🎮","৫০ বার Car Racing","50 Racing Games","মোট ৫০ বার Car Racing খেলুন","Play 50 Car Racing games",sp().getInt("played_racing",0)>=50,prog.apply(sp().getInt("played_racing",0),50),"racing"));
  // Points milestones (harder but balanced, v4.8)
  int[] pointGoals={15000,60000,120000,250000,600000,1250000,2500000};
  String[] pointIcons={"⭐","🌟","💎","🏅","👑","💠","🔱"};
  String[] pointBn={"১৫,০০০","৬০,০০০","১,২০,০০০","২,৫০,০০০","৬,০০,০০০","১২,৫০,০০০","২৫,০০,০০০"};
  String[] pointEn={"15,000","60,000","120,000","250,000","600,000","1,250,000","2,500,000"};
  for(int i=0;i<pointGoals.length;i++){int goal=pointGoals[i];
   out.add(new Badge(pointIcons[i],pointBn[i]+" Points",pointEn[i]+" Points",
    "মোট "+pointBn[i]+" Points জমান","Earn "+pointEn[i]+" total points",
    pts>=goal,num(Math.min(pts,goal))+"/"+(bn()?pointBn[i]:pointEn[i]),"points"));}
  // Streak
  int[] streakGoals={7,14,30,60,120,365,730};
  String[] streakBn={"৭","১৪","৩০","৬০","১২০","৩৬৫","৭৩০"};
  for(int i=0;i<streakGoals.length;i++){int g=streakGoals[i];
   out.add(new Badge(i<2?"🔥":"📅",streakBn[i]+" দিনের Streak",g+"-Day Streak",
    "টানা "+streakBn[i]+" দিন খেলুন","Play "+g+" days in a row",
    sp().getInt("best_streak",0)>=g,prog.apply(sp().getInt("best_streak",0),g),"streak"));}
  // Level (1,000 points per level since v4.8)
  int[] levelGoals={3,5,10,20,35,50,75};
  String[] levelBn={"৩","৫","১০","২০","৩৫","৫০","৭৫"};
  String[] levelIcons={"🌱","🚀","🏆","👑","💎","🌟","🔱"};
  for(int i=0;i<levelGoals.length;i++){int g=levelGoals[i];
   out.add(new Badge(levelIcons[i],"Level "+levelBn[i],"Level "+g,
    "Level "+levelBn[i]+"-এ পৌঁছান","Reach Level "+g,
    level()>=g,prog.apply(level(),g),"level"));}
  // Games played / consistency
  out.add(new Badge("🎮","১০টি গেম","10 Games Finished","যেকোনো ১০টি গেম শেষ করুন","Finish any 10 games",played>=10,prog.apply(played,10),"games"));
  int[] gameGoals={50,150,300,750,1500,3000};
  String[] gameBn={"৫০","১৫০","৩০০","৭৫০","১,৫০০","৩,০০০"};
  for(int i=0;i<gameGoals.length;i++){int g=gameGoals[i];
   out.add(new Badge("🎯",gameBn[i]+"টি গেম",g+" Games",
    "মোট "+gameBn[i]+"টি গেম খেলুন","Play "+g+" games total",
    played>=g,prog.apply(played,g),"games"));}
  int allThree=Math.min(Math.min(Math.min(sp().getInt("played_tictactoe",0),sp().getInt("played_memory",0)),
   sp().getInt("played_snake",0)),sp().getInt("played_racing",0));
  out.add(new Badge("🌈","সব গেম খেলোয়াড়","All-Games Player","৪টি গেমই অন্তত ১০ বার করে খেলুন","Play all 4 games at least 10 times each",allThree>=10,prog.apply(allThree,10),"games"));
  out.add(new Badge("📆","১০০ দিন খেলা","100 Days Played","মোট ১০০ দিন খেলুন","Play on 100 different days",sp().getInt("stat_days_played",0)>=100,prog.apply(sp().getInt("stat_days_played",0),100),"games"));
  // v7.1: many more badges (82 total, 10 categories)
  out.add(new Badge("🌌","২৫০টি জয়","250 Wins","Tic Tac Toe-তে ২৫০টি জয়","Win 250 Tic Tac Toe games",sp().getInt("ttt_wins",0)>=250,prog.apply(sp().getInt("ttt_wins",0),250),"tictactoe"));
  out.add(new Badge("🔥","টানা ৫ জয়","5-Win Streak","Tic Tac Toe-তে টানা ৫টি জয়","Win 5 Tic Tac Toe games in a row",sp().getInt("ttt_best_streak",0)>=5,prog.apply(sp().getInt("ttt_best_streak",0),5),"tictactoe"));
  out.add(new Badge("🎖️","Champion ৩ বার","Champion x3","Tic Tac Toe Tournament ৩ বার জিতুন","Win the Tic Tac Toe tournament 3 times",sp().getInt("ttt_champion_badges",0)>=3,prog.apply(sp().getInt("ttt_champion_badges",0),3),"tictactoe"));
  out.add(new Badge("🐉","Snake Score ২,০০০","Snake Score 2,000","Snake-এ Score ২,০০০+","Score 2,000+ in Snake",sp().getInt("best_snake",0)>=2000,prog.apply(sp().getInt("best_snake",0),2000),"snake"));
  out.add(new Badge("📏","লম্বা সাপ ৬০","Long Snake 60","Snake-এর দৈর্ঘ্য ৬০ করুন","Grow the snake to length 60",sp().getInt("best_snake_length",0)>=60,prog.apply(sp().getInt("best_snake_length",0),60),"snake"));
  out.add(new Badge("🍽️","১,৫০০টি খাবার","1,500 Snake Foods","Snake-এ মোট ১,৫০০টি খাবার খান","Eat 1,500 foods in Snake in total",sp().getInt("stat_snake_food",0)>=1500,prog.apply(sp().getInt("stat_snake_food",0),1500),"snake"));
  out.add(new Badge("🌍","মোট ৫০,০০০ মিটার","50,000 Metres Total","Car Racing-এ মোট ৫০,০০০ মিটার চালান","Drive 50,000 metres in total",sp().getInt("stat_racing_distance",0)>=50000,prog.apply(sp().getInt("stat_racing_distance",0),50000),"racing"));
  out.add(new Badge("🪙","মোট ১,০০০ Coin","1,000 Coins Total","Car Racing-এ মোট ১,০০০টি Coin নিন","Collect 1,000 racing coins in total",sp().getInt("stat_racing_coins",0)>=1000,prog.apply(sp().getInt("stat_racing_coins",0),1000),"racing"));
  out.add(new Badge("🏁","১০,০০০ মিটার","10,000 Metres","এক রেসে ১০,০০০ মিটার যান","Drive 10,000 metres in one race",sp().getInt("best_racing_distance",0)>=10000,prog.apply(sp().getInt("best_racing_distance",0),10000),"racing"));
  out.add(new Badge("💨","১০০টি Overtake","100 Overtakes","এক রেসে ১০০টি গাড়ি পেছনে ফেলুন","Overtake 100 cars in one race",sp().getInt("best_racing_overtaken",0)>=100,prog.apply(sp().getInt("best_racing_overtaken",0),100),"racing"));
  out.add(new Badge("🌈","সব গেমে ১০০ বার","100 Each Game","৪টি গেমই অন্তত ১০০ বার করে খেলুন","Play all 4 games at least 100 times each",allThree>=100,prog.apply(allThree,100),"games"));
  out.add(new Badge("📆","৩৬৫ দিন খেলা","365 Days Played","মোট ৩৬৫ দিন খেলুন","Play on 365 different days",sp().getInt("stat_days_played",0)>=365,prog.apply(sp().getInt("stat_days_played",0),365),"games"));
  // Mission & rewards
  int[] missionGoals={10,50,150};String[] missionBn={"১০","৫০","১৫০"};
  for(int i=0;i<missionGoals.length;i++){int g=missionGoals[i];
   out.add(new Badge("🎯",missionBn[i]+"টি Daily Mission",g+" Daily Missions",
    "মোট "+missionBn[i]+"টি Daily Mission শেষ করুন","Complete "+g+" Daily Missions in total",
    sp().getInt("stat_missions_done",0)>=g,prog.apply(sp().getInt("stat_missions_done",0),g),"missions"));}
  out.add(new Badge("📅","Weekly Challenge ৪ বার","Weekly Challenge x4","Weekly Challenge ৪ বার শেষ করুন","Complete the Weekly Challenge 4 times",sp().getInt("stat_weekly_done",0)>=4,prog.apply(sp().getInt("stat_weekly_done",0),4),"missions"));
  out.add(new Badge("🏆","Weekly Challenge ১২ বার","Weekly Challenge x12","Weekly Challenge ১২ বার শেষ করুন","Complete the Weekly Challenge 12 times",sp().getInt("stat_weekly_done",0)>=12,prog.apply(sp().getInt("stat_weekly_done",0),12),"missions"));
  out.add(new Badge("📆","Login Reward ৩০ বার","30 Login Rewards","Login Reward ৩০ বার নিন","Claim the login reward 30 times",sp().getInt("stat_login_claims",0)>=30,prog.apply(sp().getInt("stat_login_claims",0),30),"missions"));
  out.add(new Badge("🎡","Spin Wheel ৩০ বার","30 Spin Wheels","Spin Wheel ৩০ বার ঘোরান","Spin the wheel 30 times",sp().getInt("stat_spins",0)>=30,prog.apply(sp().getInt("stat_spins",0),30),"missions"));
  // Garage & collection
  java.util.function.BiFunction<String,Integer,Integer> ownedCount=(key,n)->{
   int c=0;for(int i=0;i<n;i++)if(shopOwned(key,i))c++;return c;};
  int carTypes=ownedCount.apply("garage_types_owned",GARAGE_TYPE_COST.length);
  int carColors=ownedCount.apply("garage_colors_owned",GARAGE_COLOR_COST.length);
  int horns=ownedCount.apply("garage_horns_owned",HORN_COST.length);
  int skins=ownedCount.apply("snake_skin_",SNAKE_SKIN_COST.length);
  int themes=ownedCount.apply("ttt_theme_",TTT_THEME_COST.length);
  int memThemes=ownedCount.apply("memory_theme_",MEMORY_THEME_COST.length);
  int coinsMax=Math.max(sp().getInt("stat_garage_coins_max",0),garageCoins());
  out.add(new Badge("🚗","৩ ধরনের গাড়ি","3 Car Types","Garage-এ ৩ ধরনের গাড়ি কিনুন","Own 3 car types in the Garage",carTypes>=3,prog.apply(carTypes,3),"garage"));
  out.add(new Badge("🎨","৫টি গাড়ির রং","5 Car Colours","Garage-এ ৫টি গাড়ির রং কিনুন","Own 5 car colours in the Garage",carColors>=5,prog.apply(carColors,5),"garage"));
  out.add(new Badge("📯","৩ ধরনের Horn","3 Horn Types","Garage-এ ৩ ধরনের Horn কিনুন","Own 3 horn types in the Garage",horns>=3,prog.apply(horns,3),"garage"));
  out.add(new Badge("🐍","৩টি Snake Skin","3 Snake Skins","Garage-এ ৩টি Snake Skin কিনুন","Own 3 Snake skins in the Garage",skins>=3,prog.apply(skins,3),"garage"));
  out.add(new Badge("❌⭕","৩টি X/O Theme","3 X/O Themes","Garage-এ ৩টি Tic Tac Toe Theme কিনুন","Own 3 Tic Tac Toe themes in the Garage",themes>=3,prog.apply(themes,3),"garage"));
  out.add(new Badge("🧠","৩টি Memory Theme","3 Memory Themes","Garage-এ ৩টি Memory Card Theme কিনুন","Own 3 Memory card themes in the Garage",memThemes>=3,prog.apply(memThemes,3),"garage"));
  out.add(new Badge("🪙","৫,০০০ Coin জমানো","5,000 Coins Saved","একসঙ্গে ৫,০০০ Garage Coin জমান","Hold 5,000 Garage coins at once",coinsMax>=5000,prog.apply(coinsMax,5000),"garage"));
  // v7.5 police/robber badges
  out.add(new Badge("🚓","Police থেকে পালানো","Police Escape","Police-এর কাছ থেকে ১ বার পালান","Escape the police once",sp().getInt("stat_police_escaped",0)>=1,prog.apply(sp().getInt("stat_police_escaped",0),1),"racing"));
  out.add(new Badge("🚨","ডাকাত ধরা","Robber Caught","১ জন ডাকাত ধরুন","Catch 1 robber",sp().getInt("stat_robbers_caught",0)>=1,prog.apply(sp().getInt("stat_robbers_caught",0),1),"racing"));
  out.add(new Badge("🚨","৫ ডাকাত ধরা","5 Robbers Caught","৫ জন ডাকাত ধরুন","Catch 5 robbers",sp().getInt("stat_robbers_caught",0)>=5,prog.apply(sp().getInt("stat_robbers_caught",0),5),"racing"));
  out.add(new Badge("👮","১০ ডাকাত ধরা","10 Robbers Caught","১০ জন ডাকাত ধরুন","Catch 10 robbers",sp().getInt("stat_robbers_caught",0)>=10,prog.apply(sp().getInt("stat_robbers_caught",0),10),"racing"));
  // Gold Member (once earned, badge stays earned even after expiry)
  if(goldTier()>sp().getInt("gold_ever_tier",0))
   sp().edit().putInt("gold_ever_tier",goldTier()).apply();
  int everTier=sp().getInt("gold_ever_tier",0);
  // Memory Match
  out.add(new Badge("🧠","প্রথম Memory জয়","First Memory Win","Memory Match ১ বার শেষ করুন","Finish Memory Match once",sp().getInt("memory_wins",0)>=1,prog.apply(sp().getInt("memory_wins",0),1),"memory"));
  out.add(new Badge("🧠","১০ Memory জয়","10 Memory Wins","Memory Match ১০ বার শেষ করুন","Finish Memory Match 10 times",sp().getInt("memory_wins",0)>=10,prog.apply(sp().getInt("memory_wins",0),10),"memory"));
  out.add(new Badge("🏆","৫০ Memory জয়","50 Memory Wins","Memory Match ৫০ বার শেষ করুন","Finish Memory Match 50 times",sp().getInt("memory_wins",0)>=50,prog.apply(sp().getInt("memory_wins",0),50),"memory"));
  out.add(new Badge("💎","Perfect Memory","Perfect Memory","একটাও ভুল ছাড়া শেষ করুন","Finish with no mistakes",sp().getInt("stat_memory_perfect",0)>=1,prog.apply(sp().getInt("stat_memory_perfect",0),1),"memory"));
  out.add(new Badge("🔥","Memory Combo x৫","Memory Combo x5","Memory Match-এ Combo x৫ করুন","Reach a x5 Memory combo",sp().getInt("memory_best_combo",0)>=5,prog.apply(sp().getInt("memory_best_combo",0),5),"memory"));
  out.add(new Badge("🃏","৫০০ জোড়া","500 Pairs","মোট ৫০০ জোড়া মেলান","Match 500 pairs in total",sp().getInt("memory_pairs_total",0)>=500,prog.apply(sp().getInt("memory_pairs_total",0),500),"memory"));
  out.add(new Badge("📅","Daily Puzzle ৭ বার","7 Daily Puzzles","Daily Puzzle ৭ বার শেষ করুন","Finish the Daily Puzzle 7 times",sp().getInt("stat_memory_daily",0)>=7,prog.apply(sp().getInt("stat_memory_daily",0),7),"memory"));
  out.add(new Badge("👑","Gold Member ⭐","Gold Member ⭐","Gold Member হলেই এই Badge (Code সম্পূর্ণ ফ্রি)","Exclusive Gold Member badge (code is free)",everTier>=1,everTier>=1?"✓":"0/1","gold"));
  out.add(new Badge("🥉","Gold ৩ মাস ⭐","Gold 3 Months ⭐","৩ মাস বা তার বেশি মেয়াদের Gold Member হোন (Code সম্পূর্ণ ফ্রি)","Be a Gold Member for 3 months or longer (code is free)",everTier>=2,everTier>=2?"✓":"0/1","gold"));
  out.add(new Badge("🥈","Gold ৬ মাস ⭐","Gold 6 Months ⭐","৬ মাস বা তার বেশি মেয়াদের Gold Member হোন (Code সম্পূর্ণ ফ্রি)","Be a Gold Member for 6 months or longer (code is free)",everTier>=3,everTier>=3?"✓":"0/1","gold"));
  out.add(new Badge("🥇","Gold ১ বছর ⭐","Gold 1 Year ⭐","১ বছর বা তার বেশি মেয়াদের Gold Member হোন (Code সম্পূর্ণ ফ্রি)","Be a Gold Member for 1 year or longer (code is free)",everTier>=4,everTier>=4?"✓":"0/1","gold"));
  out.add(new Badge("♾️","Lifetime Member ⭐","Lifetime Member ⭐","শুধু Lifetime Gold Member-দের জন্য (Code সম্পূর্ণ ফ্রি)","Only for Lifetime Gold Members (code is free)",everTier>=5,everTier>=5?"✓":"0/1","gold"));
  // v7.6 collection / snake coins / events
  int collection=carTypes+carColors+skins+themes;
  int collectionTotal=GARAGE_TYPE_COST.length+GARAGE_COLOR_COST.length
   +SNAKE_SKIN_COST.length+TTT_THEME_COST.length+MEMORY_THEME_COST.length;
  out.add(new Badge("🎨","Skin Collection অর্ধেক","Half Skin Collection","Skin Collection-এর অর্ধেক সংগ্রহ করুন","Collect half of the skin collection",collection*2>=collectionTotal,prog.apply(collection,collectionTotal/2),"garage"));
  out.add(new Badge("👑","পূর্ণ Skin Collection","Full Skin Collection","সব Vehicle/রং/Skin/Theme সংগ্রহ করুন","Collect every vehicle/colour/skin/theme",collection>=collectionTotal,prog.apply(collection,collectionTotal),"garage"));
  out.add(new Badge("🪙","Snake Coin ৫০০","500 Snake Coins","Snake থেকে মোট ৫০০ Coin আয় করুন","Earn 500 coins from Snake in total",sp().getInt("snake_coins_total",0)>=500,prog.apply(sp().getInt("snake_coins_total",0),500),"snake"));
  out.add(new Badge("🔥","Snake Combo ১০","Snake Combo 10","Snake-এ Combo ১০ করুন","Reach a 10 combo in Snake",sp().getInt("stat_snake_best_combo",0)>=10,prog.apply(sp().getInt("stat_snake_best_combo",0),10),"snake"));
  out.add(new Badge("🦅","ঈগল থেকে পালানো","Eagle Escape","Snake-এ ঈগলের কাছ থেকে পালান","Escape the eagle in Snake",sp().getInt("stat_snake_escape",0)>=1,prog.apply(sp().getInt("stat_snake_escape",0),1),"snake"));
  out.add(new Badge("👑","Boss Food জয়","Boss Food Beaten","Snake-এ Boss Food শেষ করুন","Beat the Snake boss food",sp().getInt("stat_snake_boss",0)>=1,prog.apply(sp().getInt("stat_snake_boss",0),1),"snake"));
  out.add(new Badge("💎","Treasure Cell","Treasure Cell","Tic Tac Toe-তে Treasure Cell নিন","Take a Tic Tac Toe treasure cell",sp().getInt("stat_ttt_treasure",0)>=1,prog.apply(sp().getInt("stat_ttt_treasure",0),1),"tictactoe"));
  out.add(new Badge("👑","Champion জয়","Champion Win","Tic Tac Toe Champion Match জিতুন","Win a Tic Tac Toe champion match",sp().getInt("stat_ttt_champion",0)>=1,prog.apply(sp().getInt("stat_ttt_champion",0),1),"tictactoe"));
  out.add(new Badge("💡","Unlimited Hint ২৫ বার ⭐","25 Unlimited Hints ⭐","Gold Member হিসেবে ২৫ বার Unlimited Hint ব্যবহার করুন","Use Unlimited Hint 25 times as a Gold Member",sp().getInt("stat_gold_hints",0)>=25,prog.apply(sp().getInt("stat_gold_hints",0),25),"gold"));
  return out;}
 int unlockedBadges(){int n=0;for(Badge b:badges())if(b.unlocked)n++;return n;}
 void showBadges(){showBadges(null);}
 void showBadges(String from){
  if(from!=null)badgesReturnScreen=from;
  else if(!"badges".equals(screen))badgesReturnScreen=screen;
  stopTimers();screen="badges";backTo=()->returnToScreen(badgesReturnScreen);
  palette();LinearLayout l=col();
  pageTitle(l,t("🏆 Achievements","🏆 Achievements"),
   ()->returnToScreen(badgesReturnScreen));
  l.addView(tv(t("আনলক হয়েছে ","Unlocked ")+num(unlockedBadges())+"/"+num(badges().size())
   +t("টি Badge। প্রতিটি Section এক সারিতে — ডানে-বামে Scroll করে সব Badge দেখুন।",
      " badges. Each section is one row — scroll sideways to see every badge."),14,MUTED));
  addGap(l,6);
  String[][] groups={{"tictactoe",t("❌⭕ Tic Tac Toe","❌⭕ Tic Tac Toe")},{"snake",t("🐍 Snake","🐍 Snake")},
   {"racing","🏎️ Car Racing"},{"memory","🧠 Memory Match"},
   {"points",t("⭐ Points","⭐ Points")},{"streak",t("🔥 Streak","🔥 Streak")},
   {"level",t("🏆 Level","🏆 Level")},{"games",t("🎮 গেম খেলা","🎮 Games Played")},
   {"missions",t("🎯 Mission ও Reward","🎯 Missions & Rewards")},
   {"garage",t("🛠️ Garage ও Collection","🛠️ Garage & Collection")},
   {"gold",t("👑 Gold Member","👑 Gold Member")}};
  List<Badge> allBadges=badges();
  for(String[] g:groups){int total=0,got=0;
   for(Badge b:allBadges)if(g[0].equals(b.group)){total++;if(b.unlocked)got++;}
   if(total==0)continue;
   section(l,g[1]+"  •  "+num(got)+"/"+num(total));
   // ONE horizontal row per section (user rule): badge cards scroll
   // sideways, next card peeks in as a scroll hint. No vertical stacking.
   HorizontalScrollView hsv=new HorizontalScrollView(this);
   hsv.setHorizontalScrollBarEnabled(false);
   hsv.setFadingEdgeLength(dp(28));hsv.setHorizontalFadingEdgeEnabled(true);
   hsv.setOverScrollMode(View.OVER_SCROLL_IF_CONTENT_SCROLLS);
   LinearLayout brow=row();brow.setGravity(Gravity.TOP);brow.setBaselineAligned(false);
   brow.setPadding(dp(2),dp(2),dp(2),dp(10));
   for(Badge b:allBadges){if(!g[0].equals(b.group))continue;
    LinearLayout c=col();c.setGravity(Gravity.CENTER_HORIZONTAL);
    c.setBackground(b.unlocked
     ?grad3(lightMode()?0xFFFFFFFF:0xFF2A1E05,lightMode()?0xFFFFF3C4:0xFF4A3205,
        lightMode()?0xFFFDE68A:0xFF120B02,18,2,0xFFFFD700)
     :modernGrad(blend(CARD,0xFFFFFFFF,0.045f),CARD,18,1,LINE));
    c.setElevation(dp(b.unlocked?8:3));
    c.setPadding(dp(9),dp(11),dp(9),dp(11));
    c.setMinimumHeight(dp(168));
    LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(dp(152),-2);
    cp.setMargins(0,0,dp(9),0);c.setLayoutParams(cp);
    c.addView(iconTile(b.unlocked?b.icon:"🔒",44,23,b.unlocked?0xFFB8860B:0xFF6B7280));
    addGap(c,7);
    TextView bt=tv(bn()?b.titleBn:b.titleEn,13,TEXT,true);
    bt.setGravity(Gravity.CENTER);bt.setMaxLines(2);bt.setEllipsize(TextUtils.TruncateAt.END);
    c.addView(bt);
    TextView bd=tv(bn()?b.descBn:b.descEn,11.5f,MUTED);
    bd.setGravity(Gravity.CENTER);bd.setMaxLines(3);bd.setEllipsize(TextUtils.TruncateAt.END);
    c.addView(bd);
    TextView bp=tv((b.unlocked?t("✅ আনলক হয়েছে","✅ Unlocked")
      :t("অগ্রগতি: ","Progress: ")+b.progress),12.5f,
      b.unlocked?(lightMode()?0xFF8A5A00:0xFFFFD54A):TEXT,true);
    bp.setGravity(Gravity.CENTER);bp.setSingleLine(false);c.addView(bp);
    c.setContentDescription((bn()?b.titleBn:b.titleEn)+", "
     +(b.unlocked?t("আনলক হয়েছে","unlocked"):t("অগ্রগতি ","progress ")+b.progress));
    brow.addView(c);}
   hsv.addView(brow);
   LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);
   hp.setMargins(0,0,0,dp(4));hsv.setLayoutParams(hp);
   l.addView(hsv);}
  scaffold(l,"stats");}
 // ---------- stats ----------
 void showStats(){stopTimers();screen="stats";tab="stats";backTo=null;palette();LinearLayout l=col();
  pageTitle(l,t("📊 পরিসংখ্যান","📊 Statistics"),null);
  LinearLayout hero=card();hero.setBackground(bg(CARD2,20,2,ACCENT));
  hero.addView(tv(t("⭐ মোট Points: ","⭐ Total Points: ")+num(profilePoints())+"   •   Level "+num(level())+" ("+levelTitle()+")",15.5f,TEXT,true));
  hero.addView(tv("🔥 "+t("Streak: ","Streak: ")+num(effectiveStreak())+t(" দিন (সেরা "," days (best ")+num(sp().getInt("best_streak",0))+")   •   🎮 "+num(playedTotal())+t("টি গেম"," games"),14,MUTED));
  addGap(hero,8);ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(100);pb.setProgress(levelProgressPct());
  pb.getProgressDrawable().setColorFilter(ACCENT,PorterDuff.Mode.SRC_IN);hero.addView(pb);l.addView(hero);
  section(l,t("সেরা Score (Graph)","Best Scores (Graph)"));
  LinearLayout chartCard=card();
  if(playedTotal()==0){chartCard.addView(tv(t("এখনো কোনো গেম খেলা হয়নি। হোম থেকে একটি গেম খেলুন, তারপর এখানে Graph দেখা যাবে।","No games played yet. Play a game from Home and your graph will appear here."),14,MUTED));
   Button p=btn(t("🎮 গেম খেলুন","🎮 Play a Game"),true);p.setOnClickListener(v->showGames());addGap(chartCard,8);chartCard.addView(p);}
  else{List<String> labels=Arrays.asList("🏎️ Racing","🐍 Snake","❌⭕ Tic Tac Toe","🧠 Memory");
   List<Integer> vals=Arrays.asList(sp().getInt("best_racing",0),sp().getInt("best_snake",0),sp().getInt("best_tictactoe",0),sp().getInt("best_memory",0));
   chartCard.addView(new Views.Bars(this,labels,vals,ACCENT,TEXT,MUTED,bn()));
   chartCard.addView(tv(t("বাঁয়ের সংখ্যা হলো Score-এর মাপ; প্রতিটি Bar-এর উপরে সেই গেমের সেরা Score।","Left numbers are the score scale; each bar is topped with that game's best score."),11.5f,MUTED));}
  l.addView(chartCard);
  section(l,t("গেম অনুযায়ী","By Game"));
  String[][] rows={{"🏎️ Car Racing","racing"},{"🐍 Snake","snake"},{"❌⭕ Tic Tac Toe","tictactoe"},{"🧠 Memory Match","memory"}};
  for(String[] r:rows){LinearLayout c=card();LinearLayout rr=row();LinearLayout texts=col();texts.setLayoutParams(weight());
   texts.addView(tv(r[0],15,TEXT,true));
   String extra=r[1].equals("memory")?t(" • জয় "," • Wins ")+num(sp().getInt("memory_wins",0))
    +t(" • জোড়া "," • Pairs ")+num(sp().getInt("memory_pairs_total",0))
    +t(" • সেরা চাল "," • Best moves ")+num(sp().getInt("memory_best_moves",0))
    +t(" • সেরা Combo x"," • Best combo x")+num(sp().getInt("memory_best_combo",0)):"";
   texts.addView(tv(t("খেলা হয়েছে ","Played ")+num(sp().getInt("played_"+r[1],0))+t(" বার"," times")+extra,13,MUTED));rr.addView(texts);
   LinearLayout vals=col();vals.setGravity(Gravity.END);
   TextView pv=tv("⭐ "+num(gamePoints(r[1]))+t(" Points"," points"),15,ACCENT,true);pv.setGravity(Gravity.END);vals.addView(pv);
   TextView bv=tv(t("সেরা Score ","Best score ")+num(sp().getInt("best_"+r[1],0)),13,MUTED,true);bv.setGravity(Gravity.END);vals.addView(bv);
   rr.addView(vals);c.addView(rr);l.addView(c);}
  section(l,t("সাম্প্রতিক খেলা","Recent Games"));
  String hist=sp().getString("history","");
  if(hist.isEmpty()){LinearLayout c=card();c.addView(tv(t("এখনো কোনো খেলার রেকর্ড নেই। প্রথম গেমটা শেষ করলেই এখানে দেখা যাবে।","No game records yet. Finish your first game and it will show here."),14,MUTED));l.addView(c);}
  else{String[] parts=hist.split(";");int shown=0;
   for(String part:parts){if(shown>=10)break;String[] f=part.split(":");if(f.length<3)continue;
    if("puzzle".equals(f[0])||"quiz".equals(f[0])||"fruit".equals(f[0]))continue;shown++;
    LinearLayout c=card();LinearLayout rr=row();LinearLayout texts=col();texts.setLayoutParams(weight());
    texts.addView(tv(gameName(f[0]),14.5f,TEXT,true));
    long when=0;try{when=Long.parseLong(f[2]);}catch(Exception ignored){}texts.addView(tv(Prefs.timeLabel(this,when),12,MUTED));rr.addView(texts);
    rr.addView(tv(t("Score ","Score ")+num(f[1]),14.5f,ACCENT,true));c.addView(rr);l.addView(c);}}
  menuRow(l,"🏆",t("Achievements / Badges","Achievements / Badges"),num(unlockedBadges())+"/"+num(badges().size())+t(" আনলক"," unlocked"),()->showBadges());
  scaffold(l,"stats");}
 // ---------- profile ----------
 boolean memberCardFlipped=false;
 String memberId(){String id=sp().getString("member_id","");
  if(id.isEmpty()){Random r=new Random();id=String.format(Locale.US,"%04d %04d",1000+r.nextInt(9000),1000+r.nextInt(9000));
   sp().edit().putString("member_id",id).apply();}
  return id;}
 LinearLayout memberCard(){
  // Compact member card with in-place 3D flip (front <-> points by game),
  // like the user's other apps. Empty profile fields stay hidden.
  String name=sp().getString("profile_name","").trim(),bio=sp().getString("profile_bio","").trim();
  String uname=Gold.username(this);boolean gold=isGold();
  LinearLayout c=card();c.setPadding(dp(14),dp(10),dp(14),dp(10));c.setElevation(dp(10));
  c.setBackground(modernGrad(gold?0xFF241A04:0xFF07301E,gold?0xFF453207:0xFF0B4229,22,2,0xFFD4AF37));
  int cardText=0xFFFFF8E7,cardMuted=0xFFE8DCC0;
  LinearLayout top=row();
  Views.Logo logo=new Views.Logo(this,0xFFD4AF37);logo.setLayoutParams(new LinearLayout.LayoutParams(dp(38),dp(38)));top.addView(logo);
  LinearLayout titles=col();titles.setLayoutParams(weight());titles.setPadding(dp(9),0,dp(6),0);
  titles.addView(tv("My Gaming App",15.5f,cardText,true));
  titles.addView(tv(gold?t("👑 GOLD MEMBER","👑 GOLD MEMBER"):t("🎮 MEMBER","🎮 MEMBER"),11.5f,0xFFFFD700,true));
  top.addView(titles);
  TextView seal=tv(gold?"👑":"🎮",22,0xFFFFD700,true);seal.setGravity(Gravity.CENTER);
  seal.setBackground(modernGrad(0xFFFFFFFF,0xFFFFFFFF,999,2,0xFF1B2430));seal.setShadowLayer(dp(1),0,dp(1),0x66000000);
  seal.setLayoutParams(new LinearLayout.LayoutParams(dp(44),dp(44)));top.addView(seal);
  c.addView(top);addGap(c,7);
  FrameLayout flipBox=new FrameLayout(this);
  // ---- front ----
  LinearLayout front=col();
  LinearLayout mid=row();mid.setGravity(Gravity.CENTER_VERTICAL);
  ImageView av=avatarView(56);av.setLayoutParams(new LinearLayout.LayoutParams(dp(56),dp(56)));mid.addView(av);
  LinearLayout who=col();who.setLayoutParams(weight());who.setPadding(dp(12),0,0,0);
  TextView nm=tv(name.isEmpty()?t("My Gaming Member","My Gaming Member"):name,18,cardText,true);
  nm.setSingleLine(false);who.addView(nm);
  if(!uname.isEmpty())who.addView(tv("@"+uname,14,0xFFFFD700,true));
  if(!bio.isEmpty()){TextView bi=tv(bio,12.5f,cardMuted);bi.setSingleLine(false);who.addView(bi);}
  who.addView(tv(levelTitle()+"  •  Level "+num(level()),12.5f,cardMuted,true));
  mid.addView(who);front.addView(mid);addGap(front,7);
  LinearLayout stats=row();
  String[][] cells={{"⭐",num(profilePoints()),t("মোট Points","Total Points")},
   {"🏆",num(level()),t("Level","Level")},{"🔥",num(effectiveStreak()),t("Streak","Streak")}};
  for(int i=0;i<cells.length;i++){LinearLayout cell=col();cell.setGravity(Gravity.CENTER_HORIZONTAL);
   cell.setPadding(dp(5),dp(7),dp(5),dp(7));cell.setBackground(bg(0x33000000,13,1,0x66D4AF37));
   TextView v=tv(cells[i][0]+" "+cells[i][1],15.5f,cardText,true);v.setGravity(Gravity.CENTER);cell.addView(v);
   TextView lb=tv(cells[i][2],10.5f,cardMuted,true);lb.setGravity(Gravity.CENTER);cell.addView(lb);
   cell.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));stats.addView(cell);
   if(i<cells.length-1){View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(6),1));stats.addView(g);}}
  front.addView(stats);addGap(front,7);
  LinearLayout foot=row();
  TextView idTv=tv(t("Member ID  ","Member ID  ")+num(memberId()),12.5f,cardMuted,true);
  idTv.setLayoutParams(weight());foot.addView(idTv);
  TextView status=tv(gold?goldStatusLine():t("Normal / Free","Normal / Free"),12.5f,0xFFFFD700,true);
  status.setGravity(Gravity.END);foot.addView(status);front.addView(foot);
  // ---- back ----
  LinearLayout back=col();
  back.addView(tv(t("🎮 গেম অনুযায়ী আলাদা Points","🎮 Points by game"),15.5f,cardText,true));addGap(back,7);
  String[][] rows={{"🏎️ Racing","racing"},{"🐍 Snake","snake"},
   {"❌⭕ Tic Tac Toe","tictactoe"},{"🧠 Memory","memory"}};
  for(int rowI=0;rowI<2;rowI++){LinearLayout prow=row();prow.setGravity(Gravity.TOP);
   for(int colI=0;colI<2;colI++){String[] r=rows[rowI*2+colI];
    LinearLayout cell=col();cell.setPadding(dp(9),dp(7),dp(9),dp(7));
    cell.setBackground(bg(0x33000000,12,1,0x66D4AF37));
    cell.addView(tv(r[0],13,cardText,true));
    cell.addView(tv("⭐ "+num(gamePoints(r[1])),13.5f,0xFFFFD700,true));
    cell.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));prow.addView(cell);
    if(colI<1){View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(6),1));prow.addView(g);}}
   LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(-1,-2);pp.setMargins(0,0,0,dp(6));
   prow.setLayoutParams(pp);back.addView(prow);}
  int legacyCard=gamePoints("quiz")+gamePoints("puzzle")
   +sp().getInt("points_bonus",0)+legacyPoints();
  if(legacyCard>0)back.addView(tv(t("🕰 আগের গেম ও Badge বোনাস: ",
   "🕰 Earlier games & badge bonus: ")+num(legacyCard),12,cardMuted));
  back.addView(tv(t("⭐ মোট Points: ","⭐ Total Points: ")+num(profilePoints())
   +"  •  Member ID "+num(memberId()),13.5f,cardText,true));
  front.setVisibility(memberCardFlipped?View.GONE:View.VISIBLE);
  back.setVisibility(memberCardFlipped?View.VISIBLE:View.GONE);
  flipBox.addView(front);flipBox.addView(back);c.addView(flipBox);addGap(c,6);
  TextView flip=tv(memberCardFlipped?t("↩ কার্ডের সামনে দেখতে চাপ দিন","↩ Tap to see card front")
   :t("↪ গেম অনুযায়ী Points দেখতে কার্ডে চাপ দিন","↪ Tap card for points by game"),11.5f,cardMuted,true);
  flip.setGravity(Gravity.CENTER);c.addView(flip);
  c.setClickable(true);c.setFocusable(true);
  c.setContentDescription(t("Member Card — চাপ দিলে উল্টে যাবে","Member Card — tap to flip"));
  c.setCameraDistance(dp(900)*getResources().getDisplayMetrics().density);
  c.setOnClickListener(v->{vibrate(15);
   c.animate().rotationY(90f).setDuration(160)
    .withEndAction(()->{memberCardFlipped=!memberCardFlipped;
     front.setVisibility(memberCardFlipped?View.GONE:View.VISIBLE);
     back.setVisibility(memberCardFlipped?View.VISIBLE:View.GONE);
     flip.setText(memberCardFlipped?t("↩ কার্ডের সামনে দেখতে চাপ দিন","↩ Tap to see card front")
      :t("↪ গেম অনুযায়ী Points দেখতে কার্ডে চাপ দিন","↪ Tap card for points by game"));
     c.setRotationY(-90f);
     c.animate().rotationY(0f).setDuration(160).start();}).start();});
  return c;}
 void showProfile(){stopTimers();screen="profile";tab="profile";backTo=null;palette();LinearLayout l=col();
  pageTitle(l,t("👤 প্রোফাইল","👤 Profile"),null);
  l.addView(memberCard());
  Button edit=btn(t("✏️ Edit Profile","✏️ Edit Profile"),true);
  edit.setOnClickListener(v->showEditProfile());l.addView(edit);addGap(l,12);
  menuRow(l,"🏆",t("আমার Badges","My Badges"),num(unlockedBadges())+"/"+num(badges().size())+t(" আনলক"," unlocked"),()->showBadges());
  // v10.4: Profile keeps only what is needed (card, edit, badges);
  // one beautiful Settings card opens every needed setting inside.
  LinearLayout setCard=row();setCard.setGravity(Gravity.CENTER_VERTICAL);
  setCard.setBackground(ripple(modernGrad(0xFF07301E,0xFF0B4229,20,2,0xFFD4AF37),0x66FFD700));
  setCard.setElevation(dp(6));setCard.setPadding(dp(14),dp(14),dp(14),dp(14));
  LinearLayout.LayoutParams scp=new LinearLayout.LayoutParams(-1,-2);
  scp.setMargins(0,dp(6),0,dp(6));setCard.setLayoutParams(scp);
  TextView gear=tv("⚙️",26,0xFFFFD700,true);gear.setGravity(Gravity.CENTER);
  gear.setBackground(modernGrad(0xFFFFD700,0xFFF59E0B,999,2,0xFFFFF3C4));
  gear.setLayoutParams(new LinearLayout.LayoutParams(dp(56),dp(56)));
  setCard.addView(gear);
  LinearLayout setTexts=col();setTexts.setLayoutParams(weight());
  setTexts.setPadding(dp(14),0,dp(6),0);
  setTexts.addView(tv(t("সেটিংস","Settings"),18,0xFFFFF8E7,true));
  TextView setSub=tv(t("ভাষা • Theme • Sound • Lock • Backup • Update — সব ভিতরে",
   "Language • Theme • Sound • Lock • Backup • Update — all inside"),12.5f,0xFFE8DCC0);
  setSub.setSingleLine(false);setTexts.addView(setSub);setCard.addView(setTexts);
  TextView setChev=tv("›",28,0xFFFFD700,true);setCard.addView(setChev);
  for(int i=0;i<setCard.getChildCount();i++){View ch=setCard.getChildAt(i);
   ch.setClickable(false);ch.setFocusable(false);}
  setTexts.setClickable(false);setTexts.setFocusable(false);
  setCard.setClickable(true);setCard.setFocusable(true);
  setCard.setContentDescription(t("সেটিংস","Settings"));
  setCard.setOnClickListener(v->{feedback(true);showSettings();});
  l.addView(setCard);
  scaffold(l,"profile");}
 EditText editName,editBio,editUsername;ImageView editPhoto;boolean pendingPhoto=false;
 void showEditProfile(){stopTimers();screen="editprofile";backTo=()->showProfile();palette();
  if(!pendingPhoto){new File(getFilesDir(),"profile_pending.jpg").delete();}
  LinearLayout l=col();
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
  editName.setText(sp().getString("profile_name",""));editName.setFilters(new InputFilter[]{new InputFilter.LengthFilter(60)});l.addView(editName);
  l.addView(tv(t("Username (Gold Member-এর জন্য — একবারই বসান)","Username (for Gold Member — set once)"),14,TEXT,true));
  editUsername=input(t("যেমন: user123 (a-z, 0-9, . _)","Example: user123 (a-z, 0-9, . _)"),false,false);
  editUsername.setText(Gold.username(this));
  editUsername.setFilters(new InputFilter[]{new InputFilter.LengthFilter(20)});
  boolean goldBound=isGold()&&!sp().getString("gold_username","").isEmpty();
  if(goldBound){editUsername.setEnabled(false);
   l.addView(tv(t("Gold Code এই Username-এর সঙ্গেই বাঁধা, তাই বদলানো যাবে না।","Your Gold code is bound to this username, so it cannot be changed."),12,MUTED));}
  else if(Gold.isExpired(this))l.addView(tv(t("Gold মেয়াদ শেষ — চাইলে Username বদলে নতুন Code নিতে পারবেন।","Gold expired — you may change username and get a fresh code."),12,MUTED));
  l.addView(editUsername);
  l.addView(tv(t("🎂 জন্মতারিখ (Birthday-তে শুভেচ্ছার জন্য, ঐচ্ছিক)",
   "🎂 Date of birth (for a birthday greeting, optional)"),14,TEXT,true));
  EditText editDob=input(t("YYYY-MM-DD (যেমন: 2000-01-15)","YYYY-MM-DD (e.g. 2000-01-15)"),false,false);
  editDob.setText(sp().getString("profile_dob",""));
  editDob.setFilters(new InputFilter[]{new InputFilter.LengthFilter(10)});
  l.addView(editDob);
  l.addView(tv("Bio",14,TEXT,true));editBio=input(t("নিজের সম্পর্কে এক লাইন (যেমন: user123)","One line about you (example: user123)"),false,false);
  editBio.setText(sp().getString("profile_bio",""));editBio.setFilters(new InputFilter[]{new InputFilter.LengthFilter(200)});editBio.setSingleLine(false);editBio.setMinLines(2);l.addView(editBio);
  Button save=btn(t("💾 Save","💾 Save"),true);
  save.setOnClickListener(v->{String un=Gold.normalizeUsername(editUsername.getText().toString());
   if(!un.isEmpty()&&!Gold.validUsername(un)){toast(t("সঠিক Username দিন (3–20 অক্ষর: a-z, 0-9, . _)","Enter a valid username (3–20 chars: a-z, 0-9, . _)"));feedback(false);return;}
   if(pendingPhoto){File pend=new File(getFilesDir(),"profile_pending.jpg"),dest=new File(getFilesDir(),"profile.jpg");
    try{copyFile(pend,dest);pend.delete();}catch(Exception e){feedback(false);
     toast(t("ছবি Save করা যায়নি — আবার চেষ্টা করুন","Photo could not be saved — try again"));return;}
    pendingPhoto=false;cachedProfile=null;}
   if(Gold.isExpired(this)&&!un.isEmpty()&&!un.equals(Gold.username(this)))Gold.deactivate(this);
   String dob=editDob.getText().toString().trim();
   if(!dob.isEmpty()&&!dob.matches("\\d{4}-\\d{2}-\\d{2}")){
    toast(t("জন্মতারিখ YYYY-MM-DD আকারে দিন","Enter date of birth as YYYY-MM-DD"));
    feedback(false);return;}
   String nm=editName.getText().toString().trim(),bio=editBio.getText().toString().trim();
   if(nm.length()>60)nm=nm.substring(0,60);if(bio.length()>200)bio=bio.substring(0,200);
   sp().edit().putString("username",un).putString("profile_name",nm)
   .putString("profile_bio",bio).putString("profile_dob",dob).apply();
   feedback(true);toast(t("প্রোফাইল Save হয়েছে ✅","Profile saved ✅"));maybeAutoBackup();showProfile();});
  l.addView(save);scaffold(l,"profile");}
 void pickPhoto(){externalLaunch=true;try{Intent i=new Intent(Intent.ACTION_PICK,MediaStore.Images.Media.EXTERNAL_CONTENT_URI);i.setType("image/*");
  startActivityForResult(i,101);}catch(Exception e){try{Intent i=new Intent(Intent.ACTION_GET_CONTENT);i.setType("image/*");
  startActivityForResult(Intent.createChooser(i,t("ছবি বাছুন","Choose photo")),101);}catch(Exception e2){externalLaunch=false;toast(t("Gallery খোলা যায়নি","Could not open gallery"));}}}
 void copyFile(File a,File b)throws Exception{try(InputStream in=new FileInputStream(a);OutputStream out=new FileOutputStream(b)){
  byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1)out.write(buf,0,n);}}
 // ---------- intro ----------
 void showIntro(int page,boolean replay){stopTimers();screen="intro";backTo=null;introPage=page;introReplay=replay;palette();getWindow().getDecorView().setSystemUiVisibility(0);
  String[][] pages={{"🎮",t("My Gaming App-এ স্বাগতম!","Welcome to My Gaming App!"),t("৪টি মজার গেম এক অ্যাপে — Car Racing, Snake, Tic Tac Toe আর Memory Match। গেম Offline-ই খেলা যায়।","4 fun games in one app — Car Racing, Snake, Tic Tac Toe and Memory Match. Games play offline.")},
   {"⭐",t("Points, Level ও Badges","Points, Levels & Badges"),t("প্রতিটি খেলায় Points পাবেন। Points বাড়লে Level বাড়বে, নতুন Badge আনলক হবে, Streak ধরে রাখুন প্রতিদিন খেলে।","Earn points in every game. Level up, unlock badges, keep your daily streak alive.")},
   {"🏎️",t("Car Racing, Snake ও Tic Tac Toe","Car Racing, Snake & Tic Tac Toe"),t("Garage-এ গাড়ির Type বদলালে খেলার গাড়িও বদলায়। Snake-এ Tournament, Tic Tac Toe-তে 5×5 Board ও Hint আছে।","Change your car type in the Garage and it changes in the game. Snake has Tournament; Tic Tac Toe has a 5×5 board and hints.")},
   {"🔒",t("আপনার Data, আপনার কাছেই","Your Data Stays Yours"),t("Score ও Profile ফোনেই থাকে। চাইলে Password/PIN Lock বসান, Backup নিন, Theme ও ভাষা বদলান Settings থেকে।","Scores and profile stay on your phone. Optional lock, backup, themes and language in Settings.")},
   {"👑",t("Premium/Gold বনাম Normal/Free","Premium/Gold vs Normal/Free"),t("Normal-এ সব গেমই আছে, Premium-এ তার ওপর Unlimited Life, Unlimited Hintসহ বাড়তি সুবিধা। Gold Code সম্পূর্ণ ফ্রি — কোনো টাকা লাগবে না, Admin-এর কোনো লাভ নেই।","Normal includes every game; Premium adds Unlimited Life, unlimited hints and more on top. The Gold code is completely free — no money, admin makes no profit.")}};
  LinearLayout root=col();root.setBackgroundColor(BG);root.setPadding(dp(20),dp(24),dp(20),dp(18));root.setGravity(Gravity.CENTER_HORIZONTAL);
  boolean comparePage=page==pages.length-1;
  Views.Logo logo=new Views.Logo(this,ACCENT);int logoDp=comparePage?44:56;
  logo.setLayoutParams(new LinearLayout.LayoutParams(dp(logoDp),dp(logoDp)));root.addView(logo);addGap(root,comparePage?10:18);
  TextView emoji=iconTile(pages[page][0],comparePage?48:64,comparePage?26:36,0xFF8A6508);
  LinearLayout.LayoutParams ep=new LinearLayout.LayoutParams(dp(comparePage?48:64),dp(comparePage?48:64));
  ep.gravity=Gravity.CENTER_HORIZONTAL;emoji.setLayoutParams(ep);root.addView(emoji);addGap(root,10);
  TextView title=tv(pages[page][1],20,TEXT,true);title.setGravity(Gravity.CENTER);root.addView(title);addGap(root,10);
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
  root.addView(btns);silenceClickSounds(root);setContentView(root);}
 void finishIntro(boolean replay){if(replay){showProfile();return;}
  sp().edit().putBoolean("intro_done",true).apply();
  if(!sp().getBoolean("lock_setup_done",false))showLockSetup();else{unlocked=true;showHome();maybeUpdatePopup();backgroundUpdateCheck();}}
 void showLockSetup(){stopTimers();screen="locksetup";backTo=null;palette();getWindow().getDecorView().setSystemUiVisibility(0);getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);LinearLayout l=col();
  LinearLayout root=col();root.setBackgroundColor(BG);
  ScrollView sv=new ScrollView(this);l.setPadding(dp(20),dp(28),dp(20),dp(20));
  TextView e=iconTile("🔒",72,40,0xFF8A6508);
  LinearLayout.LayoutParams ep2=new LinearLayout.LayoutParams(dp(72),dp(72));
  ep2.gravity=Gravity.CENTER_HORIZONTAL;e.setLayoutParams(ep2);l.addView(e);
  TextView title=tv(t("App Lock বসাবেন?","Set an App Lock?"),20,TEXT,true);title.setGravity(Gravity.CENTER);l.addView(title);addGap(l,8);
  TextView desc=tv(t("Password বা PIN বসালে App খুলতে তা লাগবে। না চাইলে \"No lock\" বেছে নিন — পরে Settings থেকেও বসাতে পারবেন।","With a password/PIN, opening the app will ask for it. Or choose No lock — you can set it later in Settings."),14,MUTED);
  desc.setGravity(Gravity.CENTER);l.addView(desc);addGap(l,16);
  EditText p1=input(t("নতুন Password / PIN (কমপক্ষে ৪ অক্ষর)","New password / PIN (min 4 characters)"),true,false);l.addView(p1);
  EditText p2=input(t("আবার লিখুন","Type it again"),true,false);l.addView(p2);
  Button set=btn(t("🔒 Lock বসান","🔒 Set Lock"),true);
  set.setOnClickListener(v->{String a=p1.getText().toString(),b=p2.getText().toString();
   if(a.length()<4){toast(t("কমপক্ষে ৪ অক্ষর দিন","Use at least 4 characters"));return;}
   if(!a.equals(b)){toast(t("দুটি Password মিলেনি","Passwords do not match"));feedback(false);return;}
   if(!setLock(a)){toast(t("Lock বসানো যায়নি — আবার চেষ্টা করুন","Could not set lock — try again"));return;}
   sp().edit().putBoolean("lock_setup_done",true).apply();unlocked=true;feedback(true);
   toast(t("Lock বসানো হয়েছে 🔒","Lock set 🔒"));showHome();maybeUpdatePopup();backgroundUpdateCheck();});
  l.addView(set);addGap(l,10);
  Button no=btn(t("No lock — Lock ছাড়াই চলুক","No lock"),false);
  no.setOnClickListener(v->{sp().edit().putBoolean("lock_setup_done",true).apply();unlocked=true;showHome();maybeUpdatePopup();backgroundUpdateCheck();});
  l.addView(no);sv.addView(l);root.addView(sv);silenceClickSounds(root);setContentView(root);}
 // ---------- lock ----------
 boolean hasLock(){return !sp().getString("lock_hash","").isEmpty();}
 boolean setLock(String pass){try{byte[] salt=new byte[16];new SecureRandom().nextBytes(salt);
  boolean ok=sp().edit().putString("lock_salt",Base64.encodeToString(salt,Base64.NO_WRAP))
   .putString("lock_hash",hashPass(pass,salt)).putInt("lock_fails",0).remove("lockout_until").commit();
  return ok&&hasLock()&&verifyLock(pass);}catch(Exception ignored){return false;}}
 String hashPass(String pass,byte[] salt)throws Exception{
  PBEKeySpec spec=new PBEKeySpec(pass.toCharArray(),salt,120000,256);
  byte[] hash=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
  return Base64.encodeToString(hash,Base64.NO_WRAP);}
 long lockoutRemainingMs(){
  long wall=sp().getLong("lockout_until",0)-System.currentTimeMillis();
  long setElapsed=sp().getLong("lockout_set_elapsed",-1);
  long dur=sp().getLong("lockout_duration_ms",0);
  long elapsedLeft=0;
  if(setElapsed>=0&&dur>0&&SystemClock.elapsedRealtime()>=setElapsed)
   elapsedLeft=dur-(SystemClock.elapsedRealtime()-setElapsed);
  // Wall clock can be moved; elapsed time cannot (until reboot, then wall applies).
  return Math.max(0,Math.max(elapsedLeft,Math.min(wall,dur>0?dur:wall)));}
 void noteLockFailure(){int fails=sp().getInt("lock_fails",0)+1;
  if(fails>=5){int level=sp().getInt("lockout_level",0)+1;long wait=Math.min(300,30L*level);
   sp().edit().putInt("lock_fails",0).putInt("lockout_level",level)
    .putLong("lockout_until",System.currentTimeMillis()+wait*1000)
    .putLong("lockout_set_elapsed",SystemClock.elapsedRealtime())
    .putLong("lockout_duration_ms",wait*1000).apply();}
  else sp().edit().putInt("lock_fails",fails).apply();}
 boolean verifyLock(String pass){try{byte[] salt=Base64.decode(sp().getString("lock_salt",""),Base64.NO_WRAP);
  String h=hashPass(pass,salt);return MessageDigest.isEqual(h.getBytes("UTF-8"),sp().getString("lock_hash","").getBytes("UTF-8"));}catch(Exception e){return false;}}
 void showLock(){dismissAllDialogs();stopTimers();screen="lock";backTo=null;unlocked=false;palette();getWindow().getDecorView().setSystemUiVisibility(0);getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  LinearLayout root=col();root.setBackgroundColor(BG);root.setPadding(dp(20),dp(28),dp(20),dp(18));root.setGravity(Gravity.CENTER_HORIZONTAL);
  Views.Logo logo=new Views.Logo(this,ACCENT);logo.setLayoutParams(new LinearLayout.LayoutParams(dp(72),dp(72)));root.addView(logo);addGap(root,12);
  TextView title=tv(t("🔒 My Gaming App Locked","🔒 My Gaming App Locked"),20,TEXT,true);title.setGravity(Gravity.CENTER);root.addView(title);addGap(root,8);
  long remain=lockoutRemainingMs()/1000;
  TextView desc=tv(remain>0?t("বারবার ভুল হয়েছে। ","Too many wrong attempts. ")+num(remain)+t(" সেকেন্ড অপেক্ষা করুন।"," seconds left.")
   :t("Password / PIN দিয়ে Unlock করুন।","Enter your password / PIN to unlock."),14,MUTED);
  desc.setGravity(Gravity.CENTER);root.addView(desc);addGap(root,16);
  EditText p=input(t("Password / PIN","Password / PIN"),true,false);root.addView(p);
  Button unlock=btn(t("🔓 Unlock","🔓 Unlock"),true);
  unlock.setOnClickListener(v->{long loMs=lockoutRemainingMs();
   if(loMs>0){toast(t("অপেক্ষা করুন: ","Please wait: ")+num((loMs+999)/1000)+t(" সেকেন্ড"," sec"));return;}
   if(verifyLock(p.getText().toString())){sp().edit().putInt("lock_fails",0).putInt("lockout_level",0).remove("lockout_until").remove("lockout_set_elapsed").remove("lockout_duration_ms").apply();
    unlocked=true;feedback(true);showHome();maybeUpdatePopup();backgroundUpdateCheck();}
   else{int fails=sp().getInt("lock_fails",0)+1;feedback(false);
    if(fails>=5){int level=sp().getInt("lockout_level",0)+1;long wait=Math.min(300,30L*level);
     sp().edit().putInt("lock_fails",0).putInt("lockout_level",level)
      .putLong("lockout_until",System.currentTimeMillis()+wait*1000)
      .putLong("lockout_set_elapsed",SystemClock.elapsedRealtime())
      .putLong("lockout_duration_ms",wait*1000).apply();
     toast(t("৫ বার ভুল! ","5 wrong attempts! ")+num(wait)+t(" সেকেন্ড অপেক্ষা করুন।"," sec wait."));showLock();}
    else{sp().edit().putInt("lock_fails",fails).apply();
     toast(t("ভুল Password। বাকি চেষ্টা: ","Wrong password. Tries left: ")+num(5-fails));}}});
  root.addView(unlock);
  TextView hint=tv(t("Password ভুলে গেলে App-এর Data মুছে (Clear Data) নতুন করে শুরু করতে হবে — তাই Backup রেখে দিন।","If you forget it, clearing app data is the only way back — keep a backup."),12,MUTED);
  hint.setGravity(Gravity.CENTER);addGap(root,14);root.addView(hint);
  silenceClickSounds(root);setContentView(root);}
 // ---------- Snake scenery & prop artwork ----------
 // Every map is a real place, not a recolour: mowed field with grass
 // and flowers, rippled desert dunes, a lily pond, a firefly jungle
 // at night, and a pine snowfield. Decor is ground-level or clipped
 // at the edges so it never reads as a collidable cell; obstacles get
 // their own solid map-specific props (drawSnakeObstacle).
 float sHash(int a,int b,int c){int h=a*374761393+b*668265263+c*224682251;
  h=(h^(h>>13))*1274126177;return ((h^(h>>16))&0xFFFF)/65535f;}
 void sLeaf(Canvas cv,Paint p,float x,float y,float len,float ang,int col){
  cv.save();cv.translate(x,y);cv.rotate(ang);p.setStyle(Paint.Style.FILL);
  p.setColor(col);Path lf=new Path();lf.moveTo(0,0);
  lf.quadTo(len*0.5f,-len*0.30f,len,0);lf.quadTo(len*0.5f,len*0.30f,0,0);
  lf.close();cv.drawPath(lf,p);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,len*0.045f));
  p.setColor(0x55000000);cv.drawLine(0,0,len*0.92f,0,p);cv.restore();}
 void sGrassTuft(Canvas cv,Paint p,float x,float y,float s,float sway,int c1,int c2){
  p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
  for(int i=-2;i<=2;i++){p.setColor(i%2==0?c1:c2);
   p.setStrokeWidth(Math.max(1.2f,s*0.10f));
   Path bl=new Path();bl.moveTo(x+i*s*0.16f,y);
   bl.quadTo(x+i*s*0.22f+sway,y-s*0.55f,x+i*s*0.34f+sway*1.6f,
    y-s*(0.85f-Math.abs(i)*0.12f));cv.drawPath(bl,p);}}
 void sFlower(Canvas cv,Paint p,float x,float y,float r,int petal){
  p.setStyle(Paint.Style.FILL);
  for(int i=0;i<5;i++){double a=i*Math.PI*2/5-Math.PI/2;
   p.setColor(petal);cv.drawCircle(x+(float)Math.cos(a)*r,y+(float)Math.sin(a)*r,r*0.78f,p);}
  p.setColor(0xFFF59E0B);cv.drawCircle(x,y,r*0.62f,p);
  p.setColor(0xFF92400E);cv.drawCircle(x,y,r*0.26f,p);}
 void sPine(Canvas cv,Paint p,float x,float base,float h,boolean snow){
  p.setStyle(Paint.Style.FILL);p.setColor(0xFF4A2C14);
  cv.drawRect(x-h*0.045f,base-h*0.16f,x+h*0.045f,base,p);
  for(int i=0;i<3;i++){float w=h*(0.52f-i*0.13f),top=base-h*(0.30f+i*0.26f);
   float bot=base-h*(0.08f+i*0.24f);
   p.setColor(i==0?0xFF14532D:i==1?0xFF166534:0xFF1B7A43);
   Path tr=new Path();tr.moveTo(x-w/2,bot);tr.lineTo(x,top);tr.lineTo(x+w/2,bot);
   tr.close();cv.drawPath(tr,p);
   if(snow){p.setColor(0xE6F8FAFC);Path sn=new Path();
    sn.moveTo(x-w*0.20f,top+h*0.10f);sn.lineTo(x,top);
    sn.lineTo(x+w*0.20f,top+h*0.10f);
    sn.quadTo(x,top+h*0.16f,x-w*0.20f,top+h*0.10f);sn.close();
    cv.drawPath(sn,p);}}}
 void drawSnakeScenery(Canvas cv,Paint p,float W,float H,int map,long now){
  float cell=W/GRID;boolean anim=animOn();
  float sway=anim?(float)Math.sin(now/700.0)*cell*0.06f:0;
  cv.save();Path clip=new Path();
  clip.addRoundRect(new RectF(0,0,W,H),dp(20),dp(20),Path.Direction.CW);
  cv.clipPath(clip);
  int[][] base={{0xFF2F7A3E,0xFF1E5C2C,0xFF123D1E},
   {0xFFF6DC9A,0xFFE9BE73,0xFFD29A4B},
   {0xFF0E6E8C,0xFF0A4E6E,0xFF06334A},
   {0xFF123524,0xFF0A2417,0xFF04120B},
   {0xFF7FA8C9,0xFF4E7596,0xFF2C4A66}};
  int m=Math.max(0,Math.min(4,map));
  p.setStyle(Paint.Style.FILL);
  p.setShader(new LinearGradient(0,0,W*0.35f,H,base[m],null,Shader.TileMode.CLAMP));
  cv.drawRect(0,0,W,H,p);p.setShader(null);
  if(m==0){ // green field: mowing stripes, soil, grass, flowers, bushes
   for(int i=0;i<7;i++){if(i%2==0)continue;p.setColor(0x14FFFFFF);
    Path st=new Path();float x0=W*i/7f;
    st.moveTo(x0,0);st.lineTo(x0+W/7f,0);st.lineTo(x0+W/7f-H*0.18f,H);
    st.lineTo(x0-H*0.18f,H);st.close();cv.drawPath(st,p);}
   for(int i=0;i<26;i++){float x=sHash(i,3,1)*W,y=sHash(i,7,2)*H;
    float r=cell*(0.7f+sHash(i,11,3)*1.5f);
    p.setColor(i%3==0?0x2E5C3A17:0x2414532D);
    cv.drawOval(x-r,y-r*0.42f,x+r,y+r*0.42f,p);}
   for(int i=0;i<46;i++){float x=sHash(i,21,4)*W,y=sHash(i,31,5)*H;
    sGrassTuft(cv,p,x,y,cell*0.55f,sway*(0.6f+sHash(i,41,6)),
     0xFF3FA34D,0xFF7BC96F);}
   int[] petals={0xFFF472B6,0xFFFACC15,0xFFC084FC,0xFFFB923C};
   for(int i=0;i<14;i++){float x=(0.06f+0.88f*sHash(i,51,7))*W;
    float y=(0.06f+0.88f*sHash(i,61,8))*H;
    sFlower(cv,p,x,y,cell*0.13f,petals[i%4]);}
   for(int i=0;i<7;i++){float x=W*(i/6f),y=i%2==0?-cell*0.25f:H+cell*0.25f;
    for(int k=0;k<5;k++){p.setColor(k%2==0?0xFF14532D:0xFF1E6B3A);
     cv.drawCircle(x+(k-2)*cell*0.42f,y+(k%2)*cell*0.22f
      *(i%2==0?1:-1),cell*0.52f,p);}}
  }else if(m==1){ // desert: dunes, ripples, pebbles, dry shrubs, sun
   p.setShader(new RadialGradient(W*0.86f,H*0.10f,W*0.42f,
    new int[]{0x66FFE9B0,0x00FFE9B0},null,Shader.TileMode.CLAMP));
   cv.drawCircle(W*0.86f,H*0.10f,W*0.42f,p);p.setShader(null);
   p.setColor(0xFFFFE9B0);cv.drawCircle(W*0.88f,H*0.09f,cell*0.62f,p);
   p.setColor(0xFFF6C453);cv.drawCircle(W*0.88f,H*0.09f,cell*0.50f,p);
   for(int d=0;d<5;d++){float y0=H*(0.16f+d*0.20f);
    p.setColor(d%2==0?0x59FFF6D8:0x4D9A6224);
    Path dune=new Path();dune.moveTo(0,y0);
    dune.cubicTo(W*0.30f,y0-H*0.075f,W*0.62f,y0+H*0.075f,W,y0-H*0.03f);
    dune.lineTo(W,y0+H*0.10f);
    dune.cubicTo(W*0.62f,y0+H*0.16f,W*0.30f,y0+H*0.02f,0,y0+H*0.10f);
    dune.close();cv.drawPath(dune,p);}
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
   for(int i=0;i<34;i++){float x=sHash(i,13,9)*W,y=sHash(i,17,10)*H;
    float r=cell*(0.35f+sHash(i,19,11)*0.7f);
    p.setColor(0x739A6224);p.setStrokeWidth(Math.max(1f,cell*0.07f));
    cv.drawArc(new RectF(x-r,y-r*0.36f,x+r,y+r*0.36f),15,150,false,p);}
   for(int i=0;i<20;i++){float x=sHash(i,23,12)*W,y=sHash(i,29,13)*H;
    float r=cell*(0.10f+sHash(i,37,14)*0.13f);
    p.setStyle(Paint.Style.FILL);p.setColor(0x66000000);
    cv.drawOval(x-r,y+r*0.35f,x+r,y+r*0.85f,p);
    p.setColor(i%2==0?0xFF9A7B52:0xFFB08D5F);
    cv.drawOval(x-r,y-r*0.62f,x+r,y+r*0.62f,p);
    p.setColor(0x66FFF3D6);cv.drawOval(x-r*0.55f,y-r*0.48f,x+r*0.1f,y-r*0.05f,p);}
   p.setStyle(Paint.Style.FILL);
   for(int i=0;i<240;i++){float x=sHash(i,181,91)*W,y=sHash(i,191,92)*H;
    p.setColor(i%3==0?0x8C8A5A24:i%3==1?0x99FFF3D6:0x66B97F35);
    cv.drawCircle(x,y,Math.max(1f,cell*(0.025f+sHash(i,197,93)*0.035f)),p);}
   for(int i=0;i<10;i++){float x=(0.05f+0.9f*sHash(i,43,15))*W;
    float y=(0.08f+0.86f*sHash(i,47,16))*H;
    p.setStyle(Paint.Style.STROKE);p.setColor(0xFF6B4A26);
    p.setStrokeWidth(Math.max(1.2f,cell*0.06f));
    for(int b=-2;b<=2;b++)cv.drawLine(x,y,x+b*cell*0.16f+sway,
     y-cell*(0.34f-Math.abs(b)*0.06f),p);}
  }else if(m==2){ // pond: ripples, lily pads, lotus, reeds, muddy bank
   for(int i=0;i<16;i++){float x=sHash(i,53,17)*W,y=sHash(i,59,18)*H;
    float ph=anim?((now/2600f)+sHash(i,67,19))%1f:0.45f;
    p.setStyle(Paint.Style.STROKE);
    p.setColor(Color.argb((int)(110*(1-ph)),190,235,255));
    p.setStrokeWidth(Math.max(1f,cell*0.05f));
    float r=cell*(0.25f+ph*0.95f);
    cv.drawOval(x-r,y-r*0.42f,x+r,y+r*0.42f,p);
    cv.drawOval(x-r*0.62f,y-r*0.26f,x+r*0.62f,y+r*0.26f,p);}
   for(int i=0;i<13;i++){float x=(0.07f+0.86f*sHash(i,71,20))*W;
    float y=(0.07f+0.86f*sHash(i,73,21))*H;
    float r=cell*(0.42f+sHash(i,79,22)*0.34f);
    float bob=anim?(float)Math.sin(now/900.0+i*1.7)*cell*0.035f:0;
    p.setStyle(Paint.Style.FILL);p.setColor(0x44000000);
    cv.drawOval(x-r,y-r*0.8f+bob+cell*0.08f,x+r,y+r*0.8f+bob+cell*0.08f,p);
    p.setColor(i%2==0?0xFF1E7A46:0xFF2E9E5B);
    Path pad=new Path();pad.moveTo(x,y+bob);
    pad.arcTo(new RectF(x-r,y-r*0.82f+bob,x+r,y+r*0.82f+bob),
     28,304,false);pad.close();cv.drawPath(pad,p);
    p.setStyle(Paint.Style.STROKE);p.setColor(0x5514532D);
    p.setStrokeWidth(Math.max(1f,cell*0.04f));
    for(int v=0;v<5;v++){double a=Math.toRadians(50+v*62);
     cv.drawLine(x,y+bob,x+(float)Math.cos(a)*r*0.88f,
      y+bob+(float)Math.sin(a)*r*0.72f,p);}
    if(i%4==0)sFlower(cv,p,x+r*0.35f,y-r*0.25f+bob,cell*0.16f,0xFFF9A8D4);}
   for(int side=0;side<2;side++)for(int i=0;i<9;i++){
    float x=(side==0?cell*0.28f:W-cell*0.28f)+(sHash(i,83,23)-0.5f)*cell*0.5f;
    float baseY=H*(0.10f+i*0.10f),hgt=cell*(1.5f+sHash(i,89,24)*0.9f);
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setColor(0xFF2E7D4F);p.setStrokeWidth(Math.max(1.4f,cell*0.09f));
    Path reed=new Path();reed.moveTo(x,baseY);
    reed.quadTo(x+sway,baseY-hgt*0.6f,x+sway*2.2f,baseY-hgt);
    cv.drawPath(reed,p);
    if(i%3==0){p.setStyle(Paint.Style.FILL);p.setColor(0xFF6B3F1D);
     cv.drawRoundRect(x+sway*2.2f-cell*0.09f,baseY-hgt-cell*0.34f,
      x+sway*2.2f+cell*0.09f,baseY-hgt+cell*0.10f,cell*0.09f,cell*0.09f,p);}}
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(cell*0.55f);
   p.setColor(0xFF5C4326);cv.drawRoundRect(cell*0.24f,cell*0.24f,
    W-cell*0.24f,H-cell*0.24f,dp(18),dp(18),p);
   p.setStrokeWidth(cell*0.16f);p.setColor(0xFF7A5C36);
   cv.drawRoundRect(cell*0.42f,cell*0.42f,W-cell*0.42f,H-cell*0.42f,dp(16),dp(16),p);
  }else if(m==3){ // night jungle: canopy, vines, ferns, mist, fireflies
   p.setStyle(Paint.Style.FILL);p.setColor(0xFFF5EFD0);
   cv.drawCircle(W*0.86f,H*0.10f,cell*0.58f,p);
   p.setColor(base[3][1]);cv.drawCircle(W*0.86f+cell*0.30f,H*0.10f-cell*0.14f,cell*0.50f,p);
   for(int i=0;i<22;i++){float x=W*(i/21f);
    sLeaf(cv,p,x,-cell*0.15f,cell*(1.15f+sHash(i,97,25)*0.8f),
     55+sHash(i,101,26)*70,i%2==0?0xFF0E3A24:0xFF15522F);}
   for(int i=0;i<7;i++){float x=W*(0.08f+i*0.14f);
    float len=H*(0.14f+sHash(i,103,27)*0.16f);
    float swayV=anim?(float)Math.sin(now/1100.0+i)*cell*0.16f:0;
    p.setStyle(Paint.Style.STROKE);p.setColor(0xFF1E6B3A);
    p.setStrokeWidth(Math.max(1.4f,cell*0.07f));
    Path vine=new Path();vine.moveTo(x,0);
    vine.quadTo(x+swayV,len*0.55f,x+swayV*1.7f,len);cv.drawPath(vine,p);
    for(int k=1;k<=3;k++)sLeaf(cv,p,x+swayV*k*0.55f,len*k/3.4f,
     cell*0.42f,k%2==0?25:145,0xFF2E8B57);}
   for(int c=0;c<4;c++){float cx=c%2==0?cell*0.3f:W-cell*0.3f;
    float cy=c<2?H-cell*0.25f:cell*0.55f;
    for(int f=0;f<6;f++)sLeaf(cv,p,cx,cy,cell*(0.9f+sHash(c*7+f,107,28)*0.5f),
     (c%2==0?-65+f*24:245-f*24)+(c<2?0:55),f%2==0?0xFF14532D:0xFF1E7A46);}
   for(int i=0;i<3;i++){float y=H*(0.30f+i*0.24f)
     +(anim?(float)Math.sin(now/2400.0+i*2)*cell*0.22f:0);
    p.setShader(new LinearGradient(0,y-cell*0.7f,0,y+cell*0.7f,
     new int[]{0x00D9F2E4,0x26D9F2E4,0x00D9F2E4},null,Shader.TileMode.CLAMP));
    cv.drawRect(0,y-cell*0.7f,W,y+cell*0.7f,p);p.setShader(null);}
   for(int i=0;i<16;i++){ // fireflies: warm glowing insects, drifting
    float fx=(sHash(i,109,29)+ (anim?0.018f*(float)Math.sin(now/1500.0+i*2.3):0))*W;
    float fy=(sHash(i,113,30)+ (anim?0.016f*(float)Math.cos(now/1800.0+i*1.9):0))*H;
    float glow=anim?0.45f+0.55f*(float)Math.abs(Math.sin(now/620.0+i*1.37)):0.8f;
    p.setStyle(Paint.Style.FILL);
    p.setColor(Color.argb((int)(70*glow),255,205,80));
    cv.drawCircle(fx,fy,cell*0.20f,p);
    p.setColor(Color.argb((int)(235*glow),255,214,100));
    cv.drawOval(fx-cell*0.055f,fy-cell*0.085f,fx+cell*0.055f,fy+cell*0.085f,p);
    p.setColor(0xFF2A1E05);cv.drawCircle(fx,fy-cell*0.09f,cell*0.04f,p);}
  }else{ // snowfield: drifts, pines, ice cracks, real snowflakes
   for(int i=0;i<8;i++){float y=H*(0.10f+i*0.125f);
    p.setStyle(Paint.Style.FILL);p.setColor(i%2==0?0x30F8FAFC:0x1E2C4A66);
    Path drift=new Path();drift.moveTo(0,y);
    drift.cubicTo(W*0.3f,y-H*0.045f,W*0.65f,y+H*0.045f,W,y-H*0.02f);
    drift.lineTo(W,y+H*0.07f);
    drift.cubicTo(W*0.65f,y+H*0.11f,W*0.3f,y+H*0.02f,0,y+H*0.07f);
    drift.close();cv.drawPath(drift,p);}
   p.setStyle(Paint.Style.STROKE);p.setColor(0x66DCEFFF);
   p.setStrokeWidth(Math.max(1f,cell*0.045f));
   for(int i=0;i<9;i++){float x=sHash(i,127,31)*W,y=sHash(i,131,32)*H;
    float a=sHash(i,137,33)*6.28f;
    for(int seg=0;seg<3;seg++){float nx=x+(float)Math.cos(a)*cell*0.55f;
     float ny=y+(float)Math.sin(a)*cell*0.30f;cv.drawLine(x,y,nx,ny,p);
     x=nx;y=ny;a+=0.8f;}}
   for(int i=0;i<6;i++){float x=W*(0.045f+i*0.182f);
    sPine(cv,p,x,H+cell*0.15f,cell*(2.0f+sHash(i,139,34)*0.9f),true);
    if(i%2==0)sPine(cv,p,x+cell*0.75f,cell*0.55f,
     cell*(1.25f+sHash(i,149,35)*0.6f),true);}
   for(int i=0;i<22;i++){ // six-arm snowflakes, never plain dots
    float fx=((sHash(i,151,36)+(anim?now/26000f*(0.5f+sHash(i,157,37)):0))%1f)*W;
    float fy=((sHash(i,163,38)+(anim?now/15000f*(0.6f+sHash(i,167,39)):0))%1f)*H;
    float r=cell*(0.11f+sHash(i,173,40)*0.09f);
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setColor(0xD9F2F8FF);p.setStrokeWidth(Math.max(1f,r*0.20f));
    for(int arm=0;arm<6;arm++){double a=arm*Math.PI/3
      +(anim?now/3200.0+i:0);
     float ex=fx+(float)Math.cos(a)*r,ey=fy+(float)Math.sin(a)*r;
     cv.drawLine(fx,fy,ex,ey,p);
     float mx=fx+(float)Math.cos(a)*r*0.62f,my=fy+(float)Math.sin(a)*r*0.62f;
     cv.drawLine(mx,my,mx+(float)Math.cos(a+0.7)*r*0.34f,
      my+(float)Math.sin(a+0.7)*r*0.34f,p);
     cv.drawLine(mx,my,mx+(float)Math.cos(a-0.7)*r*0.34f,
      my+(float)Math.sin(a-0.7)*r*0.34f,p);}}
  }
  // soft inner shade keeps the playfield readable on bright maps
  p.setStyle(Paint.Style.FILL);
  p.setShader(new RadialGradient(W/2f,H/2f,W*0.74f,
   new int[]{0x00000000,0x00000000,m==1?0x14000000:0x38000000},
   new float[]{0f,0.68f,1f},Shader.TileMode.CLAMP));
  cv.drawRect(0,0,W,H,p);p.setShader(null);cv.restore();
 }
 void drawSnakeObstacle(Canvas cv,Paint p,float cx,float cy,float cell,
   int map,int seed){
  float r=cell*0.46f;float v=sHash(seed,7,41);
  p.setStyle(Paint.Style.FILL);p.setColor(0x55000000);
  cv.drawOval(cx-r,cy+r*0.52f,cx+r,cy+r*0.92f,p);
  if(map==1&&v>0.45f){ // desert cactus with arms, spines, flower
   p.setShader(new LinearGradient(cx-r*0.4f,cy-r,cx+r*0.4f,cy+r,
    new int[]{0xFF3FA34D,0xFF1E6B3A,0xFF14532D},null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(cx-r*0.34f,cy-r,cx+r*0.34f,cy+r*0.86f,r*0.32f,r*0.32f,p);
   cv.drawRoundRect(cx-r*0.92f,cy-r*0.42f,cx-r*0.30f,cy-r*0.05f,r*0.20f,r*0.20f,p);
   cv.drawRoundRect(cx-r*0.92f,cy-r*0.78f,cx-r*0.58f,cy-r*0.05f,r*0.17f,r*0.17f,p);
   cv.drawRoundRect(cx+r*0.30f,cy-r*0.18f,cx+r*0.90f,cy+r*0.16f,r*0.20f,r*0.20f,p);
   cv.drawRoundRect(cx+r*0.56f,cy-r*0.58f,cx+r*0.90f,cy+r*0.16f,r*0.17f,r*0.17f,p);
   p.setShader(null);p.setStyle(Paint.Style.STROKE);
   p.setColor(0x66E7F6DF);p.setStrokeWidth(Math.max(1f,cell*0.035f));
   for(int i=-1;i<=1;i++)cv.drawLine(cx+i*r*0.18f,cy-r*0.82f,
    cx+i*r*0.18f,cy+r*0.66f,p);
   sFlower(cv,p,cx,cy-r*1.02f,r*0.20f,0xFFF472B6);return;}
  if(map==3&&v>0.45f){ // jungle stump: bark, growth rings, roots, moss
   p.setShader(new LinearGradient(cx-r,cy-r*0.6f,cx+r,cy+r,
    new int[]{0xFF8A5A33,0xFF5C3A1E,0xFF3A2412},null,Shader.TileMode.CLAMP));
   Path stump=new Path();stump.moveTo(cx-r*0.78f,cy-r*0.42f);
   stump.lineTo(cx+r*0.78f,cy-r*0.42f);stump.lineTo(cx+r*0.92f,cy+r*0.82f);
   stump.quadTo(cx,cy+r*0.62f,cx-r*0.92f,cy+r*0.82f);stump.close();
   cv.drawPath(stump,p);p.setShader(null);
   p.setColor(0xFFC89B62);cv.drawOval(cx-r*0.80f,cy-r*0.78f,
    cx+r*0.80f,cy-r*0.10f,p);
   p.setStyle(Paint.Style.STROKE);p.setColor(0xFF8A5A33);
   for(int i=1;i<=3;i++){p.setStrokeWidth(Math.max(1f,cell*0.035f));
    cv.drawOval(cx-r*0.80f*i/3.6f,cy-r*0.44f-r*0.34f*i/3.6f,
     cx+r*0.80f*i/3.6f,cy-r*0.44f+r*0.34f*i/3.6f,p);}
   p.setStyle(Paint.Style.FILL);p.setColor(0xFF2E8B57);
   cv.drawOval(cx-r*0.95f,cy+r*0.30f,cx-r*0.35f,cy+r*0.72f,p);
   cv.drawOval(cx+r*0.30f,cy+r*0.42f,cx+r*0.92f,cy+r*0.80f,p);return;}
  // faceted boulder, dressed for its map (moss / sandstone / wet /
  // jungle moss / ice) — never a plain grey circle
  int[] rock=map==1?new int[]{0xFFC89B62,0xFF9A6B3A,0xFF6B4423}
   :map==2?new int[]{0xFF7D94A0,0xFF4E6B78,0xFF2E4552}
   :map==4?new int[]{0xFFDCEFFF,0xFF9CC4E4,0xFF5E8AB0}
   :new int[]{0xFF8B9486,0xFF5C6658,0xFF39423A};
  float[] px={-0.88f,-0.55f,0.05f,0.62f,0.92f,0.72f,0.10f,-0.62f};
  float[] py={0.45f,-0.42f,-0.86f,-0.55f,0.18f,0.78f,0.88f,0.80f};
  Path body=new Path();
  for(int i=0;i<px.length;i++){float x=cx+px[i]*r*(0.9f+v*0.18f);
   float y=cy+py[i]*r;if(i==0)body.moveTo(x,y);else body.lineTo(x,y);}
  body.close();
  p.setShader(new LinearGradient(cx-r,cy-r,cx+r,cy+r,rock,null,
   Shader.TileMode.CLAMP));cv.drawPath(body,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.4f,cell*0.055f));
  p.setColor(0x66000000);cv.drawPath(body,p);
  p.setStrokeWidth(Math.max(1f,cell*0.04f));p.setColor(0x55000000);
  cv.drawLine(cx-r*0.55f,cy-r*0.42f,cx+r*0.10f,cy+r*0.88f,p);
  cv.drawLine(cx+r*0.05f,cy-r*0.86f,cx+r*0.10f,cy+r*0.88f,p);
  cv.drawLine(cx-r*0.88f,cy+r*0.45f,cx+r*0.72f,cy+r*0.78f,p);
  p.setStyle(Paint.Style.FILL);
  if(map==0||map==3){p.setColor(map==0?0xFF3FA34D:0xFF2E8B57);
   cv.drawOval(cx-r*0.62f,cy-r*0.78f,cx+r*0.28f,cy-r*0.30f,p);
   cv.drawOval(cx+r*0.05f,cy-r*0.62f,cx+r*0.72f,cy-r*0.18f,p);
   sGrassTuft(cv,p,cx-r*0.72f,cy+r*0.82f,cell*0.42f,0,0xFF3FA34D,0xFF7BC96F);}
  else if(map==4){p.setColor(0xF2FFFFFF);
   cv.drawOval(cx-r*0.66f,cy-r*0.96f,cx+r*0.55f,cy-r*0.48f,p);
   p.setStyle(Paint.Style.STROKE);p.setColor(0xAAFFFFFF);
   p.setStrokeWidth(Math.max(1f,cell*0.04f));
   cv.drawLine(cx-r*0.2f,cy-r*0.3f,cx+r*0.35f,cy+r*0.45f,p);}
  else if(map==2){p.setStyle(Paint.Style.STROKE);
   p.setColor(0xCCBFEFFF);p.setStrokeWidth(Math.max(1.2f,cell*0.05f));
   cv.drawArc(new RectF(cx-r*1.05f,cy+r*0.42f,cx+r*1.05f,cy+r*1.02f),
    10,160,false,p);}
  else{p.setColor(0x55FFF3D6);
   cv.drawOval(cx-r*0.58f,cy-r*0.74f,cx+r*0.30f,cy-r*0.34f,p);}
 }
 void sCoinArt(Canvas cv,Paint p,float cx,float cy,float r,long now){
  float sq=animOn()?0.72f+0.28f*(float)Math.abs(Math.cos(now/420.0)):1f;
  p.setStyle(Paint.Style.FILL);p.setColor(0x55000000);
  cv.drawOval(cx-r,cy+r*0.62f,cx+r,cy+r*1.02f,p);
  p.setShader(new RadialGradient(cx-r*0.35f,cy-r*0.4f,r*1.5f,
   new int[]{0xFFFFF3C4,0xFFFFD700,0xFFB8860B},null,Shader.TileMode.CLAMP));
  cv.drawOval(cx-r*sq,cy-r,cx+r*sq,cy+r,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.4f,r*0.14f));
  p.setColor(0xFF8A6508);cv.drawOval(cx-r*sq,cy-r,cx+r*sq,cy+r,p);
  p.setStrokeWidth(Math.max(1f,r*0.07f));p.setColor(0xFFB8860B);
  cv.drawOval(cx-r*0.72f*sq,cy-r*0.72f,cx+r*0.72f*sq,cy+r*0.72f,p);
  if(sq>0.55f){p.setStyle(Paint.Style.FILL);p.setColor(0xFF8A6508);
   p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
   p.setTextSize(r*0.95f);cv.drawText("৳",cx,cy+r*0.34f,p);
   p.setTypeface(Typeface.DEFAULT);}}
 void sGemArt(Canvas cv,Paint p,float cx,float cy,float r,long now){
  float bob=animOn()?(float)Math.sin(now/520.0)*r*0.10f:0;cy+=bob;
  p.setStyle(Paint.Style.FILL);p.setColor(0x55000000);
  cv.drawOval(cx-r,cy+r*0.72f,cx+r,cy+r*1.05f,p);
  float[] gx={-0.85f,-0.42f,0.42f,0.85f,0f};
  float[] gy={-0.42f,-0.82f,-0.82f,-0.42f,0.92f};
  int[] gc={0xFF67E8F9,0xFF22D3EE,0xFF0891B2,0xFF155E75};
  int[][] facets={{0,1,4},{1,2,4},{2,3,4}};
  for(int f=0;f<3;f++){Path fp=new Path();
   for(int k=0;k<3;k++){float x=cx+gx[facets[f][k]]*r;
    float y=cy+gy[facets[f][k]]*r;
    if(k==0)fp.moveTo(x,y);else fp.lineTo(x,y);}
   fp.close();p.setColor(gc[f]);cv.drawPath(fp,p);}
  Path top=new Path();top.moveTo(cx-r*0.85f,cy-r*0.42f);
  top.lineTo(cx-r*0.42f,cy-r*0.82f);top.lineTo(cx+r*0.42f,cy-r*0.82f);
  top.lineTo(cx+r*0.85f,cy-r*0.42f);top.close();
  p.setColor(0xFFA5F3FC);cv.drawPath(top,p);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.2f,r*0.09f));
  p.setColor(0xFFECFEFF);cv.drawPath(top,p);
  p.setStrokeCap(Paint.Cap.ROUND);
  float tw=animOn()?0.5f+0.5f*(float)Math.sin(now/300.0):0.8f;
  p.setColor(Color.argb((int)(220*tw),255,255,255));
  float sxp=cx+r*0.55f,syp=cy-r*0.72f,sr=r*0.30f*tw;
  cv.drawLine(sxp-sr,syp,sxp+sr,syp,p);cv.drawLine(sxp,syp-sr,sxp,syp+sr,p);}
 void sBossArt(Canvas cv,Paint p,float cx,float cy,float r,long now){
  float bob=animOn()?(float)Math.sin(now/460.0)*r*0.08f:0;cy+=bob;
  p.setStyle(Paint.Style.FILL);p.setColor(0x55000000);
  cv.drawOval(cx-r,cy+r*0.66f,cx+r,cy+r*1.04f,p);
  p.setShader(new RadialGradient(cx-r*0.35f,cy-r*0.35f,r*1.55f,
   new int[]{0xFFFFF3C4,0xFFF59E0B,0xFF92400E},null,Shader.TileMode.CLAMP));
  cv.drawOval(cx-r*0.82f,cy-r*0.62f,cx+r*0.82f,cy+r*0.88f,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.3f,r*0.10f));
  p.setColor(0xFF7C4A03);
  cv.drawOval(cx-r*0.82f,cy-r*0.62f,cx+r*0.82f,cy+r*0.88f,p);
  p.setStyle(Paint.Style.FILL);p.setColor(0xFF5C3A1E);
  cv.drawRoundRect(cx-r*0.07f,cy-r*0.98f,cx+r*0.07f,cy-r*0.58f,r*0.06f,r*0.06f,p);
  sLeaf(cv,p,cx+r*0.06f,cy-r*0.88f,r*0.62f,-32,0xFF22C55E);
  // crown: band, points and jewels
  Path crown=new Path();float cw=r*0.92f,ch=r*0.52f,ct=cy-r*1.28f;
  crown.moveTo(cx-cw/2,ct+ch);crown.lineTo(cx-cw/2,ct+ch*0.28f);
  crown.lineTo(cx-cw*0.24f,ct+ch*0.62f);crown.lineTo(cx,ct);
  crown.lineTo(cx+cw*0.24f,ct+ch*0.62f);crown.lineTo(cx+cw/2,ct+ch*0.28f);
  crown.lineTo(cx+cw/2,ct+ch);crown.close();
  p.setShader(new LinearGradient(cx,ct,cx,ct+ch,
   new int[]{0xFFFFF3C4,0xFFFFD700,0xFFB8860B},null,Shader.TileMode.CLAMP));
  cv.drawPath(crown,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,r*0.07f));
  p.setColor(0xFF8A6508);cv.drawPath(crown,p);
  p.setStyle(Paint.Style.FILL);
  int[] jewels={0xFFEF4444,0xFF22D3EE,0xFFEF4444};
  for(int i=-1;i<=1;i++){p.setColor(jewels[i+1]);
   cv.drawCircle(cx+i*cw*0.28f,ct+ch*0.78f,r*0.11f,p);}
  for(int i=0;i<Math.max(0,sBossHp);i++){ // remaining hits, readable
   p.setColor(0xFFEF4444);
   cv.drawCircle(cx+(i-(sBossHp-1)/2f)*r*0.42f,cy+r*1.18f,r*0.14f,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,r*0.05f));
   p.setColor(0xFFFFFFFF);
   cv.drawCircle(cx+(i-(sBossHp-1)/2f)*r*0.42f,cy+r*1.18f,r*0.14f,p);
   p.setStyle(Paint.Style.FILL);}}
 void drawSnakeItemArt(Canvas cv,Paint p,int kind,float cx,float cy,
   float cell,long now){
  float r=cell*0.40f;
  float pulse=animOn()?1f+0.07f*(float)Math.sin(now/240.0):1f;
  p.setStyle(Paint.Style.FILL);
  p.setShader(new RadialGradient(cx,cy,r*1.65f*pulse,
   new int[]{0x55FFD700,0x00FFD700},null,Shader.TileMode.CLAMP));
  cv.drawCircle(cx,cy,r*1.65f*pulse,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.4f,cell*0.055f));
  p.setColor(0xCCFFD700);
  cv.drawOval(cx-r*1.12f,cy+r*0.62f,cx+r*1.12f,cy+r*1.08f,p);
  p.setStyle(Paint.Style.FILL);
  switch(kind){
   case 0:{ // golden fruit with leaf and shine
    p.setShader(new RadialGradient(cx-r*0.35f,cy-r*0.4f,r*1.5f,
     new int[]{0xFFFFF3C4,0xFFFBBF24,0xFFB45309},null,Shader.TileMode.CLAMP));
    cv.drawOval(cx-r*0.82f,cy-r*0.72f,cx+r*0.82f,cy+r*0.92f,p);p.setShader(null);
    p.setColor(0xFF5C3A1E);
    cv.drawRoundRect(cx-r*0.06f,cy-r*1.05f,cx+r*0.06f,cy-r*0.66f,r*0.05f,r*0.05f,p);
    sLeaf(cv,p,cx+r*0.05f,cy-r*0.96f,r*0.66f,-30,0xFF22C55E);
    p.setColor(0x88FFFFFF);
    cv.drawOval(cx-r*0.52f,cy-r*0.52f,cx-r*0.14f,cy-r*0.02f,p);break;}
   case 1:{ // portal: swirling ring with orbiting sparks
    for(int ring=0;ring<3;ring++){float rr=r*(1.02f-ring*0.26f);
     p.setStyle(Paint.Style.STROKE);
     p.setStrokeWidth(Math.max(1.6f,r*(0.24f-ring*0.05f)));
     p.setStrokeCap(Paint.Cap.ROUND);
     p.setColor(ring==0?0xFF7C3AED:ring==1?0xFF22D3EE:0xFFF0ABFC);
     float start=(animOn()?now/(5f+ring*2.5f):ring*70)%360;
     cv.drawArc(new RectF(cx-rr,cy-rr,cx+rr,cy+rr),start,255,false,p);}
    p.setStyle(Paint.Style.FILL);
    p.setShader(new RadialGradient(cx,cy,r*0.55f,
     new int[]{0xFFF5D0FE,0xFF7C3AED,0x001E1B4B},null,Shader.TileMode.CLAMP));
    cv.drawCircle(cx,cy,r*0.55f,p);p.setShader(null);break;}
   case 2:{ // poison bottle: glass, cork, skull mark, bubbles
    p.setShader(new LinearGradient(cx-r*0.6f,cy-r,cx+r*0.6f,cy+r,
     new int[]{0xFF4ADE80,0xFF15803D,0xFF052E16},null,Shader.TileMode.CLAMP));
    Path bottle=new Path();bottle.moveTo(cx-r*0.28f,cy-r*0.72f);
    bottle.lineTo(cx+r*0.28f,cy-r*0.72f);bottle.lineTo(cx+r*0.30f,cy-r*0.30f);
    bottle.cubicTo(cx+r*0.86f,cy-r*0.02f,cx+r*0.80f,cy+r*0.88f,cx,cy+r*0.92f);
    bottle.cubicTo(cx-r*0.80f,cy+r*0.88f,cx-r*0.86f,cy-r*0.02f,cx-r*0.30f,cy-r*0.30f);
    bottle.close();cv.drawPath(bottle,p);p.setShader(null);
    p.setColor(0xFFC89B62);
    cv.drawRoundRect(cx-r*0.30f,cy-r*1.02f,cx+r*0.30f,cy-r*0.68f,r*0.08f,r*0.08f,p);
    p.setColor(0xFFF8FAFC);cv.drawCircle(cx,cy+r*0.18f,r*0.34f,p);
    cv.drawRect(cx-r*0.20f,cy+r*0.36f,cx+r*0.20f,cy+r*0.60f,p);
    p.setColor(0xFF052E16);
    cv.drawCircle(cx-r*0.14f,cy+r*0.14f,r*0.09f,p);
    cv.drawCircle(cx+r*0.14f,cy+r*0.14f,r*0.09f,p);
    Path nose=new Path();nose.moveTo(cx,cy+r*0.24f);
    nose.lineTo(cx-r*0.07f,cy+r*0.40f);nose.lineTo(cx+r*0.07f,cy+r*0.40f);
    nose.close();cv.drawPath(nose,p);
    p.setColor(0x99D9F99D);
    cv.drawCircle(cx-r*0.42f,cy+r*0.55f,r*0.10f,p);
    cv.drawCircle(cx+r*0.46f,cy+r*0.30f,r*0.08f,p);break;}
   case 3:{ // horseshoe magnet with pole caps and field arcs
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.BUTT);
    p.setStrokeWidth(r*0.52f);p.setColor(0xFFDC2626);
    cv.drawArc(new RectF(cx-r*0.72f,cy-r*0.88f,cx+r*0.72f,cy+r*0.56f),
     180,180,false,p);
    p.setColor(0xFFB91C1C);
    cv.drawLine(cx-r*0.72f,cy-r*0.16f,cx-r*0.72f,cy+r*0.62f,p);
    cv.drawLine(cx+r*0.72f,cy-r*0.16f,cx+r*0.72f,cy+r*0.62f,p);
    p.setStyle(Paint.Style.FILL);p.setColor(0xFFE5E7EB);
    cv.drawRect(cx-r*0.98f,cy+r*0.42f,cx-r*0.46f,cy+r*0.86f,p);
    cv.drawRect(cx+r*0.46f,cy+r*0.42f,cx+r*0.98f,cy+r*0.86f,p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,r*0.06f));
    p.setColor(0xFF6B7280);
    cv.drawRect(cx-r*0.98f,cy+r*0.42f,cx-r*0.46f,cy+r*0.86f,p);
    cv.drawRect(cx+r*0.46f,cy+r*0.42f,cx+r*0.98f,cy+r*0.86f,p);
    p.setColor(0x88F472B6);p.setStrokeWidth(Math.max(1.2f,r*0.08f));
    for(int i=0;i<2;i++)cv.drawArc(new RectF(cx-r*(0.55f+i*0.3f),
     cy+r*0.55f,cx+r*(0.55f+i*0.3f),cy+r*(1.15f+i*0.3f)),15,150,false,p);
    break;}
   case 4:{ // freeze: detailed six-arm snowflake in ice
    p.setShader(new RadialGradient(cx,cy,r*1.15f,
     new int[]{0xCCBAE6FD,0x660284C7,0x000284C7},null,Shader.TileMode.CLAMP));
    cv.drawCircle(cx,cy,r*1.15f,p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setColor(0xFFF0F9FF);p.setStrokeWidth(Math.max(1.8f,r*0.16f));
    float rot=animOn()?(float)Math.sin(now/1400.0)*0.22f:0;
    for(int arm=0;arm<6;arm++){double a=arm*Math.PI/3+rot;
     float ex=cx+(float)Math.cos(a)*r,ey=cy+(float)Math.sin(a)*r;
     cv.drawLine(cx,cy,ex,ey,p);
     for(float f=0.45f;f<0.95f;f+=0.28f){
      float mx=cx+(float)Math.cos(a)*r*f,my=cy+(float)Math.sin(a)*r*f;
      float bl=r*0.30f*(1-f*0.5f);
      cv.drawLine(mx,my,mx+(float)Math.cos(a+0.75)*bl,
       my+(float)Math.sin(a+0.75)*bl,p);
      cv.drawLine(mx,my,mx+(float)Math.cos(a-0.75)*bl,
       my+(float)Math.sin(a-0.75)*bl,p);}}
    p.setStyle(Paint.Style.FILL);p.setColor(0xFFBAE6FD);
    cv.drawCircle(cx,cy,r*0.20f,p);break;}
   case 5:{ // double: twin coins with a bold x2 badge
    sCoinArt(cv,p,cx-r*0.42f,cy+r*0.18f,r*0.66f,now+300);
    sCoinArt(cv,p,cx+r*0.42f,cy-r*0.16f,r*0.72f,now);
    p.setStyle(Paint.Style.FILL);p.setColor(0xFFDC2626);
    cv.drawCircle(cx+r*0.62f,cy+r*0.62f,r*0.46f,p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.2f,r*0.09f));
    p.setColor(0xFFFFFFFF);cv.drawCircle(cx+r*0.62f,cy+r*0.62f,r*0.46f,p);
    p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
    p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(r*0.52f);
    cv.drawText("×2",cx+r*0.62f,cy+r*0.80f,p);
    p.setTypeface(Typeface.DEFAULT);break;}
   case 6:{ // shield: layered heraldic shield with boss and rivets
    Path sh=new Path();sh.moveTo(cx,cy-r*1.02f);
    sh.cubicTo(cx+r*0.45f,cy-r*0.82f,cx+r*0.82f,cy-r*0.86f,cx+r*0.86f,cy-r*0.86f);
    sh.cubicTo(cx+r*0.86f,cy+r*0.28f,cx+r*0.52f,cy+r*0.78f,cx,cy+r*1.02f);
    sh.cubicTo(cx-r*0.52f,cy+r*0.78f,cx-r*0.86f,cy+r*0.28f,cx-r*0.86f,cy-r*0.86f);
    sh.cubicTo(cx-r*0.82f,cy-r*0.86f,cx-r*0.45f,cy-r*0.82f,cx,cy-r*1.02f);
    sh.close();
    p.setShader(new LinearGradient(cx-r,cy-r,cx+r,cy+r,
     new int[]{0xFF93C5FD,0xFF2563EB,0xFF1E3A8A},null,Shader.TileMode.CLAMP));
    cv.drawPath(sh,p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.6f,r*0.13f));
    p.setColor(0xFFFFD700);cv.drawPath(sh,p);
    p.setStyle(Paint.Style.FILL);
    p.setShader(new RadialGradient(cx-r*0.18f,cy-r*0.25f,r*0.62f,
     new int[]{0xFFFFF3C4,0xFFFFD700,0xFFB8860B},null,Shader.TileMode.CLAMP));
    cv.drawCircle(cx,cy-r*0.08f,r*0.40f,p);p.setShader(null);
    p.setColor(0xFF1E3A8A);cv.drawCircle(cx,cy-r*0.08f,r*0.17f,p);
    p.setColor(0xFFFFF3C4);
    for(int i=0;i<6;i++){double a=i*Math.PI/3+0.5;
     cv.drawCircle(cx+(float)Math.cos(a)*r*0.66f,
      cy-r*0.05f+(float)Math.sin(a)*r*0.66f,r*0.07f,p);}break;}
   default:{ // mystery chest: wood, bands, glowing question mark
    p.setStyle(Paint.Style.FILL);p.setColor(0x55000000);
    cv.drawOval(cx-r,cy+r*0.72f,cx+r,cy+r*1.02f,p);
    p.setShader(new LinearGradient(cx,cy-r,cx,cy+r,
     new int[]{0xFFA16207,0xFF713F12,0xFF451A03},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(cx-r*0.92f,cy-r*0.18f,cx+r*0.92f,cy+r*0.86f,r*0.14f,r*0.14f,p);
    Path lid=new Path();lid.moveTo(cx-r*0.92f,cy-r*0.14f);
    lid.cubicTo(cx-r*0.92f,cy-r*0.92f,cx+r*0.92f,cy-r*0.92f,cx+r*0.92f,cy-r*0.14f);
    lid.close();cv.drawPath(lid,p);p.setShader(null);
    p.setColor(0xFFFFD700);
    cv.drawRect(cx-r*0.16f,cy-r*0.80f,cx+r*0.16f,cy+r*0.86f,p);
    cv.drawRect(cx-r*0.92f,cy-r*0.24f,cx+r*0.92f,cy-r*0.02f,p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.2f,r*0.08f));
    p.setColor(0xFF7C4A03);
    cv.drawRoundRect(cx-r*0.92f,cy-r*0.18f,cx+r*0.92f,cy+r*0.86f,r*0.14f,r*0.14f,p);
    p.setStyle(Paint.Style.FILL);
    p.setShader(new RadialGradient(cx,cy+r*0.30f,r*0.46f,
     new int[]{0xFFFFF3C4,0xFFFFD700,0xFFB8860B},null,Shader.TileMode.CLAMP));
    cv.drawCircle(cx,cy+r*0.30f,r*0.42f,p);p.setShader(null);
    p.setColor(0xFF451A03);p.setTextAlign(Paint.Align.CENTER);
    p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(r*0.66f);
    cv.drawText("?",cx,cy+r*0.54f,p);p.setTypeface(Typeface.DEFAULT);break;}
  }
 }

 // Realistic map effects ON and around the snake (user idea):
 // pond = moving ripples + wet glistening body + droplets; desert =
 // blowing sand + grains stuck on the body + dust trail; snow =
 // snow resting on the back + frost sparkle + breath puff; jungle =
 // falling leaves + light rain + droplets; field = drifting pollen
 // + dew sparkle. Subtle and translucent — the snake stays clear.
 void drawSnakeMapEffects(Canvas cv,Paint p,float[] sx,float[] sy,
   int nSeg,float cell,long now,float W,float H){
  if(nSeg==0)return;boolean anim=animOn();
  p.setStyle(Paint.Style.FILL);
  if(sMap==2){ // pond: ripples from the body, wet sheen, droplets
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
   for(int i=0;i<nSeg;i+=3){float ph=anim?((now/1500f)+i*0.31f)%1f:0.5f;
    float r=cell*(0.42f+ph*0.75f);
    p.setStrokeWidth(Math.max(1.1f,cell*0.05f));
    p.setColor(Color.argb((int)(150*(1-ph)),186,230,253));
    cv.drawOval(sx[i]-r,sy[i]-r*0.42f,sx[i]+r,sy[i]+r*0.42f,p);}
   for(int i=nSeg-1;i>0;i--){float t=(float)i/Math.max(1,nSeg-1);
    float wdt=cell*(0.88f-0.54f*t);
    p.setColor(0x4DBFEFFF);p.setStrokeWidth(wdt*0.52f);
    cv.drawLine(sx[i],sy[i]-wdt*0.16f,sx[i-1],sy[i-1]-wdt*0.16f,p);}
   p.setStyle(Paint.Style.FILL);
   for(int i=0;i<nSeg;i+=2){float ph=anim?((now/900f)+i*0.47f)%1f:0.4f;
    float dx=sx[i]+(sHash(i,7,61)-0.5f)*cell*0.5f;
    float dy=sy[i]-cell*0.30f+ph*cell*0.55f;
    p.setColor(Color.argb((int)(190*(1-ph)),224,242,254));
    cv.drawOval(dx-cell*0.045f,dy-cell*0.075f,dx+cell*0.045f,dy+cell*0.075f,p);}
  }else if(sMap==1){ // desert: blowing sand, grains on body, dust
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
   for(int i=0;i<64;i++){float ph=anim?((now/1800f)*(0.7f+sHash(i,11,62))
      +sHash(i,13,63))%1f:sHash(i,13,63);
    float x=ph*(W+cell*2)-cell;
    float y=H*sHash(i,17,64)+(anim?(float)Math.sin(now/700.0+i)*cell*0.12f:0);
    float len=cell*(1.1f+sHash(i,19,65)*1.8f);
    p.setStrokeWidth(Math.max(2f,cell*0.10f));
    p.setColor(Color.argb((int)(170+80*sHash(i,23,66)),251,191,36));
    cv.drawLine(x,y,x+len,y-len*0.16f,p);}
   p.setStyle(Paint.Style.FILL);
   for(int i=0;i<nSeg;i++)for(int k=0;k<3;k++){
    float gx=sx[i]+(sHash(i*3+k,29,67)-0.5f)*cell*0.55f;
    float gy=sy[i]+(sHash(i*3+k,31,68)-0.5f)*cell*0.45f;
    p.setColor(k==0?0xCCF6C453:0x99D9A45B);
    cv.drawCircle(gx,gy,Math.max(2f,cell*0.09f),p);}
   for(int i=0;i<7;i++){float ph=anim?((now/1100f)+i*0.29f)%1f:0.5f;
    float tx=sx[nSeg-1]-ph*cell*1.5f,ty=sy[nSeg-1]+ph*cell*0.35f;
    p.setColor(Color.argb((int)(95*(1-ph)),217,164,91));
    cv.drawCircle(tx,ty,cell*(0.16f+ph*0.30f),p);}
  }else if(sMap==4){ // snow: snow on the back, frost, breath puff
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
   for(int i=nSeg-1;i>0;i--){float t=(float)i/Math.max(1,nSeg-1);
    float wdt=cell*(0.88f-0.54f*t);
    p.setColor(0xD9F8FAFC);p.setStrokeWidth(wdt*0.34f);
    cv.drawLine(sx[i],sy[i]-wdt*0.30f,sx[i-1],sy[i-1]-wdt*0.30f,p);}
   p.setStyle(Paint.Style.FILL);
   for(int i=0;i<nSeg;i+=2){float tw=anim?0.4f+0.6f*(float)Math.abs(
      Math.sin(now/420.0+i*1.6)):0.8f;
    float fx=sx[i]+(sHash(i,37,69)-0.5f)*cell*0.5f;
    float fy=sy[i]-cell*0.34f;
    p.setColor(Color.argb((int)(220*tw),255,255,255));
    float r=cell*0.09f*tw;
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,cell*0.035f));
    cv.drawLine(fx-r,fy,fx+r,fy,p);cv.drawLine(fx,fy-r,fx,fy+r,p);
    p.setStyle(Paint.Style.FILL);}
   float ph=anim?((now/1800f))%1f:0.5f;
   p.setColor(Color.argb((int)(110*(1-ph)),240,249,255));
   cv.drawCircle(sx[0]+cell*(0.55f+ph*0.6f),sy[0]-cell*0.18f,
    cell*(0.14f+ph*0.22f),p);
  }else if(sMap==3){ // jungle: falling leaves, light rain, droplets
   for(int i=0;i<12;i++){float ph=anim?((now/5200f)*(0.6f+sHash(i,41,70))
      +sHash(i,43,71))%1f:sHash(i,43,71);
    float x=W*sHash(i,47,72)+(anim?(float)Math.sin(now/900.0+i*2.1)*cell*0.5f:0);
    float y=ph*(H+cell)-cell*0.5f;
    sLeaf(cv,p,x,y,cell*0.42f,(anim?now/14f+i*47:i*47)%360,
     i%3==0?0xCC2E8B57:i%3==1?0xCC57A773:0xCC8FBC5A);}
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
   for(int i=0;i<24;i++){float x=W*sHash(i,53,73);
    float y=(H*sHash(i,59,74)+(anim?now*0.30f*(1+i%3):0))%H;
    p.setStrokeWidth(Math.max(1f,cell*0.035f));p.setColor(0x6693C5FD);
    cv.drawLine(x,y,x-cell*0.08f,y+cell*0.30f,p);}
   p.setStyle(Paint.Style.FILL);
   for(int i=0;i<nSeg;i+=2){float ph=anim?((now/1200f)+i*0.53f)%1f:0.4f;
    p.setColor(Color.argb((int)(170*(1-ph)),186,230,253));
    cv.drawCircle(sx[i]+(sHash(i,61,75)-0.5f)*cell*0.45f,
     sy[i]-cell*0.28f+ph*cell*0.45f,Math.max(1.1f,cell*0.05f),p);}
  }else{ // field: drifting pollen, dew sparkle on the body
   for(int i=0;i<18;i++){float ph=anim?((now/7000f)*(0.5f+sHash(i,67,76))
      +sHash(i,71,77))%1f:sHash(i,71,77);
    float x=ph*(W+cell)-cell*0.5f;
    float y=H*sHash(i,73,78)+(anim?(float)Math.sin(now/1100.0+i*1.8)*cell*0.3f:0);
    p.setColor(0xE6FEF9C3);cv.drawCircle(x,y,Math.max(2f,cell*0.09f),p);}
   for(int i=0;i<nSeg;i+=2){float tw=anim?0.35f+0.65f*(float)Math.abs(
      Math.sin(now/520.0+i*1.9)):0.75f;
    float fx=sx[i]+(sHash(i,79,79)-0.5f)*cell*0.5f,fy=sy[i]-cell*0.30f;
    float r=cell*0.10f*tw;
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,cell*0.035f));
    p.setColor(Color.argb((int)(210*tw),254,249,195));
    cv.drawLine(fx-r,fy,fx+r,fy,p);cv.drawLine(fx,fy-r,fx,fy+r,p);
    p.setStyle(Paint.Style.FILL);}}
  p.setStyle(Paint.Style.FILL);}
 class SnakeMapPreview extends View{
  SnakeMapPreview(Context c){super(c);}
  protected void onDraw(Canvas cv){super.onDraw(cv);
   Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   drawSnakeScenery(cv,p,getWidth(),getHeight(),snakeMapIdx(),
    System.currentTimeMillis());
   // miniature snake + food so the map reads at a glance
   float W=getWidth(),H=getHeight();
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
   p.setColor(0xFF02140C);p.setStrokeWidth(H*0.20f);
   Path body=new Path();body.moveTo(W*0.14f,H*0.72f);
   body.cubicTo(W*0.34f,H*0.30f,W*0.52f,H*0.86f,W*0.70f,H*0.46f);
   cv.drawPath(body,p);
   int[] sc=snakeSkinColorsFor(snakeSkinIdx());
   p.setColor(sc[0]);p.setStrokeWidth(H*0.155f);cv.drawPath(body,p);
   p.setColor(0x66FEF9C3);p.setStrokeWidth(H*0.05f);
   cv.save();cv.translate(0,-H*0.045f);cv.drawPath(body,p);cv.restore();
   p.setStyle(Paint.Style.FILL);p.setColor(sc[0]);
   cv.drawOval(W*0.68f,H*0.34f,W*0.82f,H*0.58f,p);
   p.setColor(0xFF052E16);
   cv.drawCircle(W*0.765f,H*0.425f,H*0.035f,p);
   cv.drawCircle(W*0.765f,H*0.515f,H*0.035f,p);
   drawFrog(cv,p,W*0.90f,H*0.52f,H*0.52f,System.currentTimeMillis());
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));
   p.setColor(0xFFFFD700);
   cv.drawRoundRect(dp(1),dp(1),W-dp(1),H-dp(1),dp(14),dp(14),p);
   if(animOn())postInvalidateDelayed(90);}}
 // ---------- Snake ----------
 class SnakeBoard extends View{float downX,downY;
  SnakeBoard(Context c){super(c);}
  protected void onMeasure(int w,int h){int availW=MeasureSpec.getSize(w);
   int availH=MeasureSpec.getMode(h)==MeasureSpec.UNSPECIFIED?dp(340):MeasureSpec.getSize(h);
   int size=Math.max(dp(96),Math.min(Math.min(availW,availH),dp(480)));
   setMeasuredDimension(size,size);}
  public boolean onTouchEvent(MotionEvent e){
   if(e.getAction()==MotionEvent.ACTION_DOWN){downX=e.getX();downY=e.getY();
    if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);return true;}
   if(e.getAction()==MotionEvent.ACTION_MOVE){
    float dx=e.getX()-downX,dy=e.getY()-downY;
    if(Math.max(Math.abs(dx),Math.abs(dy))>dp(8)){
     if(Math.abs(dx)>Math.abs(dy))setDir(dx>0?1:3);else setDir(dy>0?2:0);
     downX=e.getX();downY=e.getY();}return true;}
   if(e.getAction()==MotionEvent.ACTION_UP||e.getAction()==MotionEvent.ACTION_CANCEL){
    if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);return true;}
   return true;}
  protected void onDraw(Canvas cv){super.onDraw(cv);float cell=(float)getWidth()/GRID;Paint p=snakePaint;p.reset();p.setFlags(Paint.ANTI_ALIAS_FLAG);
   long now=System.currentTimeMillis();
   // The chosen map is a real environment (field / desert / pond /
   // night jungle / snowfield) with its own scenery and props —
   // no checkerboard, no grid, no unexplained white dots.
   drawSnakeScenery(cv,p,getWidth(),getHeight(),sMap,now);
   int sWeather=sp().getInt("snake_weather",0);
   if((sWeather==1||sWeather==3)&&sMap!=3){ // night weather: dusk + moon
    p.setStyle(Paint.Style.FILL);p.setColor(sMap==1?0x260B1026:0x4D0B1026);
    cv.drawRect(0,0,getWidth(),getHeight(),p);
    float mx=getWidth()-dp(36),my=dp(36);
    p.setShader(new RadialGradient(mx,my,dp(34),
     new int[]{0x55FDE68A,0x00FDE68A},null,Shader.TileMode.CLAMP));
    cv.drawCircle(mx,my,dp(34),p);p.setShader(null);
    p.setColor(0xFFF5EFD0);cv.drawCircle(mx,my,dp(13),p);
    p.setColor(0xFF1B2440);cv.drawCircle(mx+dp(6),my-dp(3),dp(11),p);}
   if(sWeather==2||sWeather==3){ // rain: streaks + ground splashes
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    for(int i=0;i<42;i++){float rx=getWidth()*sHash(i,61,51);
     float ry=(getHeight()*sHash(i,37,52)
      +(animOn()?now*0.42f*(1+i%3):0))%getHeight();
     p.setStrokeWidth(dp(1.5f));p.setColor(0x99BFDBFE);
     cv.drawLine(rx,ry,rx-dp(4),ry+dp(12),p);
     float sph=animOn()?((now/700f)+sHash(i,71,53))%1f:0.5f;
     p.setStrokeWidth(dp(1.1f));
     p.setColor(Color.argb((int)(130*(1-sph)),191,219,254));
     float sr=dp(2)+sph*dp(7);
     cv.drawOval(rx-sr,ry+dp(13)-sr*0.34f,rx+sr,ry+dp(13)+sr*0.34f,p);}
    p.setStyle(Paint.Style.FILL);}
   {int season=seasonalKind();
    if(season==4||season==5||season==6){ // hanging lanterns, drawn
     for(int i=0;i<5;i++){float lx=getWidth()*(0.10f+i*0.20f);
      float swayL=animOn()?(float)Math.sin(now/900.0+i*1.3)*dp(3):0;
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.4f));
      p.setColor(0xAA2A1E05);cv.drawLine(lx,0,lx+swayL,dp(14),p);
      p.setStyle(Paint.Style.FILL);
      p.setShader(new RadialGradient(lx+swayL,dp(26),dp(26),
       new int[]{0x66FFC46B,0x00FFC46B},null,Shader.TileMode.CLAMP));
      cv.drawCircle(lx+swayL,dp(26),dp(26),p);p.setShader(null);
      p.setShader(new LinearGradient(lx+swayL-dp(9),dp(14),
       lx+swayL+dp(9),dp(38),new int[]{0xFFF59E0B,0xFFDC2626,0xFF991B1B},
       null,Shader.TileMode.CLAMP));
      cv.drawOval(lx+swayL-dp(9),dp(14),lx+swayL+dp(9),dp(38),p);
      p.setShader(null);p.setColor(0xFFFFD700);
      cv.drawRect(lx+swayL-dp(5),dp(12),lx+swayL+dp(5),dp(15),p);
      cv.drawRect(lx+swayL-dp(5),dp(37),lx+swayL+dp(5),dp(40),p);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1f));
      p.setColor(0x66FFD700);
      cv.drawOval(lx+swayL-dp(5),dp(15),lx+swayL+dp(5),dp(37),p);}}
    else if(season==1&&sMap!=4){ // winter: six-arm flakes, not dots
     for(int i=0;i<20;i++){
      float fx2=((sHash(i,61,54)+(animOn()?now/30000f:0))%1f)*getWidth();
      float fy2=((sHash(i,37,55)+(animOn()?now/17000f*(0.6f+sHash(i,41,56)):0))%1f)*getHeight();
      float r=dp(4)+sHash(i,43,57)*dp(3);
      p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
      p.setColor(0xD9F2F8FF);p.setStrokeWidth(dp(1.2f));
      for(int arm=0;arm<6;arm++){double a=arm*Math.PI/3
        +(animOn()?now/3600.0+i:0);
       cv.drawLine(fx2,fy2,fx2+(float)Math.cos(a)*r,
        fy2+(float)Math.sin(a)*r,p);}}}}
   for(int oc:sObstacles) // solid map prop: rock/cactus/stump/ice
    drawSnakeObstacle(cv,p,(oc%GRID+0.5f)*cell,(oc/GRID+0.5f)*cell,
     cell,sMap,oc);
   if(sCoinCell>=0)sCoinArt(cv,p,(sCoinCell%GRID+0.5f)*cell,
    (sCoinCell/GRID+0.5f)*cell,cell*0.40f,now);
   if(sTreasureCell>=0)sGemArt(cv,p,(sTreasureCell%GRID+0.5f)*cell,
    (sTreasureCell/GRID+0.5f)*cell,cell*0.44f,now);
   if(sBossCell>=0)sBossArt(cv,p,(sBossCell%GRID+0.5f)*cell,
    (sBossCell/GRID+0.5f)*cell,cell*0.42f,now);
   if(sPredatorUntilMs>now||sRivalUntilMs>now){
    boolean pred=sPredatorUntilMs>now;
    long until=pred?sPredatorUntilMs:sRivalUntilMs;
    float frac=Math.max(0f,Math.min(1f,(until-now)/5000f));
    p.setStyle(Paint.Style.FILL);
    p.setShader(new LinearGradient(dp(10),dp(10),getWidth()-dp(10),dp(44),
     pred?new int[]{0xF27F1D1D,0xF2450A0A,0xF22A0505}
      :new int[]{0xF214532D,0xF207331E,0xF2041F12},
     null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(dp(10),dp(10),getWidth()-dp(10),dp(44),dp(16),dp(16),p);
    p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.6f));
    p.setColor(pred?0xFFFCA5A5:0xFF6EE7B7);
    cv.drawRoundRect(dp(10),dp(10),getWidth()-dp(10),dp(44),dp(16),dp(16),p);
    p.setStyle(Paint.Style.FILL);
    p.setColor(pred?0xFFEF4444:0xFF22C55E);
    cv.drawRoundRect(dp(14),dp(36),dp(14)+(getWidth()-dp(28))*frac,dp(41),dp(2.5f),dp(2.5f),p);
    if(pred){ // eagle silhouette sweeping across the banner
     float ex=dp(34)+(getWidth()-dp(68))*(1-frac),ey=dp(25);
     float flap=animOn()?(float)Math.sin(now/130.0)*dp(5):0;
     p.setColor(0xFFFFF3C4);
     Path wing=new Path();wing.moveTo(ex,ey);
     wing.quadTo(ex-dp(16),ey-dp(10)-flap,ex-dp(30),ey-dp(3)-flap);
     wing.quadTo(ex-dp(15),ey+dp(2),ex,ey+dp(3));
     wing.quadTo(ex+dp(15),ey+dp(2),ex+dp(30),ey-dp(3)-flap);
     wing.quadTo(ex+dp(16),ey-dp(10)-flap,ex,ey);wing.close();
     cv.drawPath(wing,p);
     cv.drawOval(ex-dp(5),ey-dp(4),ex+dp(7),ey+dp(5),p);
     p.setColor(0xFFF59E0B);
     Path beak=new Path();beak.moveTo(ex+dp(7),ey-dp(2));
     beak.lineTo(ex+dp(13),ey+dp(1));beak.lineTo(ex+dp(7),ey+dp(4));
     beak.close();cv.drawPath(beak,p);}
    p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
    p.setTextSize(dp(13.5f));p.setColor(0xFFFFFFFF);
    p.setShadowLayer(dp(3),0,dp(1),0xAA000000);
    cv.drawText(pred?t("ঈগল তাড়া করছে — খাবার খেয়ে পালান!","Eagle chase — eat to escape!")
     :t("Rival Snake — ১টি খাবার খেলেই জিতবেন!","Rival snake — eat 1 food to win!"),
     getWidth()/2f,dp(30),p);p.clearShadowLayer();
    p.setTypeface(Typeface.DEFAULT);}
   if(sZoneX>=0&&now<sZoneUntilMs){ // speed zone: chevron track
    float zx=sZoneX*cell,zy=sZoneY*cell,zw=4*cell;
    p.setStyle(Paint.Style.FILL);p.setColor(0x2E4ADE80);
    cv.drawRoundRect(zx,zy,zx+zw,zy+zw,dp(12),dp(12),p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setStrokeWidth(dp(2.4f));p.setColor(0xFF4ADE80);
    cv.drawRoundRect(zx+dp(1),zy+dp(1),zx+zw-dp(1),zy+zw-dp(1),dp(12),dp(12),p);
    float off=animOn()?(now/9f)%(cell*0.9f):0;
    p.setStrokeWidth(dp(3));p.setColor(0xAA86EFAC);
    for(int i=0;i<4;i++){float cxp=zx+off+i*cell*0.9f;
     if(cxp>zx+zw-cell*0.4f)continue;
     cv.drawLine(cxp,zy+zw*0.38f,cxp+cell*0.34f,zy+zw*0.5f,p);
     cv.drawLine(cxp+cell*0.34f,zy+zw*0.5f,cxp,zy+zw*0.62f,p);}
    p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
    p.setTypeface(Typeface.DEFAULT_BOLD);
    p.setTextSize(Math.max(dp(10),cell*0.46f));p.setColor(0xFFDCFCE7);
    p.setShadowLayer(dp(3),0,dp(1),0xAA052E16);
    cv.drawText("SPEED ZONE",zx+zw/2f,zy+dp(16),p);
    p.clearShadowLayer();p.setTypeface(Typeface.DEFAULT);}
   if(sItemKind>=0&&sItem.x>=0){
    java.util.List<Point> cells=new ArrayList<>();
    if(sItemKind==1){cells.add(sPortalA);cells.add(sPortalB);}
    else cells.add(sItem);
    for(Point c:cells)if(c.x>=0)
     drawSnakeItemArt(cv,p,sItemKind,(c.x+0.5f)*cell,(c.y+0.5f)*cell,cell,now);}
   if(sRivalUntilMs>now){ // rival snake actually drawn, slithering across
    long rNow=sPaused?sRivalUntilMs-2500:now;
    float prog=1f-Math.max(0f,Math.min(1f,(sRivalUntilMs-rNow)/5000f));
    float headX=getWidth()*(0.08f+0.84f*prog),baseY=getHeight()*0.30f;
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    for(int i=11;i>=0;i--){float rx2=headX-i*cell*0.62f;
     float ry2=baseY+(float)Math.sin(rNow/180.0-i*0.85)*cell*0.42f;
     float rx3=headX-(i+1)*cell*0.62f;
     float ry3=baseY+(float)Math.sin(rNow/180.0-(i+1)*0.85)*cell*0.42f;
     float taper=1f-i*0.045f;
     p.setColor(0xFF1A0505);p.setStrokeWidth(cell*0.86f*taper);
     cv.drawLine(rx2,ry2,rx3,ry3,p);
     p.setColor(i%2==0?0xFFDC2626:0xFF7F1D1D);p.setStrokeWidth(cell*0.68f*taper);
     cv.drawLine(rx2,ry2,rx3,ry3,p);
     p.setColor(0xFFFFD700);p.setStrokeWidth(cell*0.16f);
     cv.drawLine(rx2,ry2-cell*0.18f*taper,rx3,ry3-cell*0.18f*taper,p);}
    float hy2=baseY+(float)Math.sin(rNow/180.0)*cell*0.42f;
    p.setStyle(Paint.Style.FILL);p.setColor(0xFF991B1B);
    cv.drawOval(headX-cell*0.28f,hy2-cell*0.34f,headX+cell*0.62f,hy2+cell*0.34f,p);
    p.setColor(0xFFFDE68A);cv.drawCircle(headX+cell*0.22f,hy2-cell*0.14f,cell*0.11f,p);
    p.setColor(0xFF000000);cv.drawOval(headX+cell*0.20f,hy2-cell*0.22f,headX+cell*0.25f,hy2-cell*0.06f,p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(2f,cell*0.08f));
    p.setColor(0xFFE11D48);
    cv.drawLine(headX+cell*0.58f,hy2,headX+cell*1.05f,hy2,p);
    cv.drawLine(headX+cell*1.05f,hy2,headX+cell*1.28f,hy2-cell*0.16f,p);
    cv.drawLine(headX+cell*1.05f,hy2,headX+cell*1.28f,hy2+cell*0.16f,p);
    p.setColor(0xFFFDE68A);cv.drawCircle(headX+cell*0.22f,hy2+cell*0.14f,cell*0.11f,p);
    p.setColor(0xFF000000);cv.drawOval(headX+cell*0.20f,hy2+cell*0.06f,headX+cell*0.25f,hy2+cell*0.22f,p);
    p.setStyle(Paint.Style.FILL);p.setColor(0xE67F1D1D);
    float labelX=Math.max(dp(34),Math.min(getWidth()-dp(34),headX));
    cv.drawRoundRect(labelX-dp(30),hy2-cell*0.95f,labelX+dp(30),hy2-cell*0.52f,dp(10),dp(10),p);
    p.setColor(0xFFFFFFFF);p.setTextAlign(Paint.Align.CENTER);
    p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(10));
    cv.drawText("RIVAL",labelX,hy2-cell*0.95f+dp(14),p);p.setTypeface(Typeface.DEFAULT);}
   float fx=(food.x+0.5f)*cell,fy=(food.y+0.5f)*cell;
   float bob=animOn()?cell*0.03f*(float)Math.sin(now/260.0):0;
   p.setColor(0x55000000);cv.drawOval(fx-cell*0.27f,fy+cell*0.24f,fx+cell*0.27f,fy+cell*0.38f,p);
   if(animOn()){float ring=((now%1100)/1100f);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(sFoodSpecial?2.2f:1.5f));
    p.setColor(sFoodSpecial?Color.argb((int)(220*(1-ring)),0xFF,0xD7,0x00)
     :Color.argb((int)(140*(1-ring)),0xFB,0x71,0x85));
    cv.drawCircle(fx,fy+bob,cell*(0.34f+0.30f*ring),p);p.setStyle(Paint.Style.FILL);}
   // Food is a NORMAL size (v5.0): about 0.92 cell wide, clear from
   // its outline/label but never bigger than the snake's head area.
   // The v4.9 1.45-cell food was oversized (user feedback).
   p.setColor(sFoodSpecial?0x55FFD700:0x33FEF9C3);
   cv.drawCircle(fx,fy+bob,cell*0.54f,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.3f,cell*0.05f));
   p.setColor(sFoodSpecial?0xFFFFD700:0x88FEF9C3);
   cv.drawCircle(fx,fy+bob,cell*0.54f,p);p.setStyle(Paint.Style.FILL);
   if(sFoodSpecial){
    p.setShader(new RadialGradient(fx,fy+bob,cell*0.68f,
     new int[]{0x88FFD700,0x33FFD700,0x00FFD700},null,Shader.TileMode.CLAMP));
    cv.drawCircle(fx,fy+bob,cell*0.68f,p);p.setShader(null);
    drawEgg(cv,p,fx,fy+bob,cell*1.02f,true,now);
    // twinkling sparkles around it
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    for(int i=0;i<4;i++){double a=i*Math.PI/2+now/700.0;
     float sxp=fx+(float)Math.cos(a)*cell*0.44f,syp=fy+bob+(float)Math.sin(a)*cell*0.40f;
     float r=cell*(0.07f+0.035f*(float)Math.sin(now/180.0+i*1.7));
     p.setColor(0xFFFFE082);p.setStrokeWidth(Math.max(1.4f,cell*0.05f));
     cv.drawLine(sxp-r,syp,sxp+r,syp,p);cv.drawLine(sxp,syp-r,sxp,syp+r,p);}
    p.setStyle(Paint.Style.FILL);
   }else if(sFoodKind==0)drawFrog(cv,p,fx,fy+bob,cell*0.92f,now);
   else if(sFoodKind==1)drawMouse(cv,p,fx,fy+bob,cell*0.92f,now);
   else if(sFoodKind==3)drawGrasshopper(cv,p,fx,fy+bob,cell*0.92f,now);
   else drawEgg(cv,p,fx,fy+bob,cell*0.92f,false,now);
   // clear growth label above food
   {String fl=sFoodSpecial?t("+২ ভাগ","+2"):t("+১ ভাগ","+1");
    p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextAlign(Paint.Align.CENTER);
    p.setTextSize(Math.max(dp(10),cell*0.48f));
    float fw=p.measureText(fl)+dp(10),fh=dp(18);
    float lx=Math.max(fw/2+dp(3),Math.min(getWidth()-fw/2-dp(3),fx));
    float ly=Math.max(fh/2+dp(3),fy-cell*0.78f+bob);
    p.setShader(new LinearGradient(lx-fw/2,ly-fh/2,lx+fw/2,ly+fh/2,
     sFoodSpecial?new int[]{0xFFFFF3C4,0xFFFFD700,0xFFD97706}
      :new int[]{0xF20B4229,0xF204231A,0xF202140C},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(lx-fw/2,ly-fh/2,lx+fw/2,ly+fh/2,dp(10),dp(10),p);
    p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.5f));
    p.setColor(0xFFFFD700);cv.drawRoundRect(lx-fw/2,ly-fh/2,lx+fw/2,ly+fh/2,dp(10),dp(10),p);
    p.setStyle(Paint.Style.FILL);p.setColor(sFoodSpecial?0xFF1A1405:0xFFFFF8E7);
    cv.drawText(fl,lx,ly+dp(4),p);p.setTypeface(Typeface.DEFAULT);}
   // ---- realistic snake: smooth tapered body along interpolated spine,
   // scale arcs + dorsal stripe, oriented head, eyes, flicking forked tongue
   float sFrac=(!animOn()||sPaused||sOver||!sRunning||prevSnake.isEmpty())?1f
    :Math.max(0f,Math.min(1f,(now-sLastStepMs)/(float)snakeIntervalMs()));
   int nSeg=snake.size();
   if(snakeDrawX.length<nSeg){snakeDrawX=new float[nSeg+32];snakeDrawY=new float[nSeg+32];}float[] sx=snakeDrawX,sy=snakeDrawY;
   for(int i=0;i<nSeg;i++){Point cur=snake.get(i);
    Point pv=prevSnake.isEmpty()?cur:(i<prevSnake.size()?prevSnake.get(i):prevSnake.getLast());
    sx[i]=(pv.x+(cur.x-pv.x)*sFrac+0.5f)*cell;
    sy[i]=(pv.y+(cur.y-pv.y)*sFrac+0.5f)*cell;}
   if(nSeg>0){
    p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
    // soft shadow under body
    p.setStyle(Paint.Style.STROKE);p.setColor(0x50000000);
    for(int i=nSeg-1;i>0;i--){float t=(float)i/Math.max(1,nSeg-1);
     p.setStrokeWidth(cell*(0.86f-0.52f*t));
     cv.drawLine(sx[i]+dp(2),sy[i]+dp(3),sx[i-1]+dp(2),sy[i-1]+dp(3),p);}
    // high-contrast dark outline under the whole body
    p.setStyle(Paint.Style.STROKE);p.setColor(0xFF02140C);
    for(int i=nSeg-1;i>0;i--){float t=(float)i/Math.max(1,nSeg-1);
     p.setStrokeWidth(cell*(0.98f-0.56f*t));
     cv.drawLine(sx[i],sy[i],sx[i-1],sy[i-1],p);}
    // body segments tail -> head, tapering, bright lime gradient
    p.setStyle(Paint.Style.STROKE);
    int[] skin=snakeSkinColors();
    for(int i=nSeg-1;i>0;i--){float t=(float)i/Math.max(1,nSeg-1);
     float wdt=cell*(0.88f-0.54f*t);
     int skinIdx=snakeSkinIdx();
     if(skinIdx==7)p.setColor(i%2==0?0xFF111827:0xFFF8FAFC);
     else if(skinIdx==8){p.setColor(SNAKE_RAINBOW[i%SNAKE_RAINBOW.length]);}
     else if(skinIdx==9){p.setColor(SNAKE_FIRE[i%SNAKE_FIRE.length]);}
     else if(skinIdx==10){p.setColor(SNAKE_ICE[i%SNAKE_ICE.length]);}
     else if(skinIdx==11){p.setColor(SNAKE_GALAXY[i%SNAKE_GALAXY.length]);}
     else if(skinIdx==6)p.setColor(blend(0xFF374151,0xFF05070D,t));
     else p.setColor(blend(skin[0],skin[1],t*0.75f));
     if(skinIdx>=5){p.setShadowLayer(dp(8),0,0,
      skinIdx==9?0xFFFF6B00:skinIdx==10?0xFF7DD3FC:0xFFFFD700);}
     p.setStrokeWidth(wdt);
     cv.drawLine(sx[i],sy[i],sx[i-1],sy[i-1],p);
     // bright top highlight gives the rounded body without a
     // fresh gradient allocation for every segment/frame
     p.setColor(0x55FEF9C3);p.setStrokeWidth(wdt*0.34f);
     cv.drawLine(sx[i],sy[i]-wdt*0.20f,sx[i-1],sy[i-1]-wdt*0.20f,p);
     p.clearShadowLayer();
     // skins 0-5: distinct oriented pattern, not just colour
     float mx2=(sx[i]+sx[i-1])/2f,my2=(sy[i]+sy[i-1])/2f;
     float sdx=sx[i-1]-sx[i],sdy=sy[i-1]-sy[i];
     float slen=Math.max(1f,(float)Math.hypot(sdx,sdy));
     float ux2=sdx/slen,uy2=sdy/slen,px2=-uy2,py2=ux2;
     if(skinIdx==0&&i%2==0){
      p.setStyle(Paint.Style.FILL);p.setColor(0xFF14532D);
      Path dia2=new Path();
      dia2.moveTo(mx2+ux2*wdt*0.34f,my2+uy2*wdt*0.34f);
      dia2.lineTo(mx2+px2*wdt*0.26f,my2+py2*wdt*0.26f);
      dia2.lineTo(mx2-ux2*wdt*0.34f,my2-uy2*wdt*0.34f);
      dia2.lineTo(mx2-px2*wdt*0.26f,my2-py2*wdt*0.26f);dia2.close();
      cv.drawPath(dia2,p);p.setColor(0xFFBEF264);cv.drawCircle(mx2,my2,wdt*0.09f,p);}
     else if(skinIdx==1&&i%2==0){
      p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
      p.setColor(0xFFFFF3C4);p.setStrokeWidth(wdt*0.30f);
      cv.drawLine(mx2-px2*wdt*0.40f,my2-py2*wdt*0.40f,mx2+px2*wdt*0.40f,my2+py2*wdt*0.40f,p);
      p.setColor(0xFF7C2D12);p.setStrokeWidth(wdt*0.16f);
      cv.drawLine(mx2-px2*wdt*0.40f,my2-py2*wdt*0.40f,mx2+px2*wdt*0.40f,my2+py2*wdt*0.40f,p);}
     else if(skinIdx==2){
      p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
      p.setColor(0xFFE0F2FE);p.setStrokeWidth(Math.max(1.4f,wdt*0.13f));
      for(int s2=-1;s2<=1;s2+=2)
       cv.drawLine(sx[i]+px2*wdt*0.22f*s2,sy[i]+py2*wdt*0.22f*s2,
        sx[i-1]+px2*wdt*0.22f*s2,sy[i-1]+py2*wdt*0.22f*s2,p);}
     else if(skinIdx==3){
      p.setStyle(Paint.Style.FILL);float off=(i%2==0?1:-1)*wdt*0.20f;
      p.setColor(0xFFFFFFFF);cv.drawCircle(mx2+px2*off,my2+py2*off,wdt*0.16f,p);
      p.setColor(0xFF831843);cv.drawCircle(mx2+px2*off,my2+py2*off,wdt*0.08f,p);}
     else if(skinIdx==4){
      p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
      p.setColor(0xFFFDE68A);p.setStrokeWidth(Math.max(1.4f,wdt*0.14f));
      cv.drawLine(sx[i],sy[i],sx[i-1],sy[i-1],p);
      if(i%2==1){p.setStyle(Paint.Style.FILL);p.setColor(0xFF2E1065);
       cv.drawCircle(mx2,my2,wdt*0.09f,p);}}
     else if(skinIdx==5){
      p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
      p.setStrokeJoin(Paint.Join.ROUND);
      p.setColor(0xFF92400E);p.setStrokeWidth(Math.max(1.6f,wdt*0.17f));
      cv.drawLine(mx2-ux2*wdt*0.20f-px2*wdt*0.34f,my2-uy2*wdt*0.20f-py2*wdt*0.34f,
       mx2+ux2*wdt*0.30f,my2+uy2*wdt*0.30f,p);
      cv.drawLine(mx2+ux2*wdt*0.30f,my2+uy2*wdt*0.30f,
       mx2-ux2*wdt*0.20f+px2*wdt*0.34f,my2-uy2*wdt*0.20f+py2*wdt*0.34f,p);
      p.setStyle(Paint.Style.FILL);p.setColor(0xFFFFFFFF);
      cv.drawCircle(mx2-px2*wdt*0.26f,my2-py2*wdt*0.26f,wdt*0.07f,p);}
     p.setStyle(Paint.Style.STROKE);}
    if(now-sLastEatAtMs<750&&sLastGrowSeg>0){
     float ga=1f-(now-sLastEatAtMs)/750f;
     p.setStyle(Paint.Style.STROKE);p.setColor(Color.argb((int)(210*ga),255,215,0));
     for(int i=Math.max(1,nSeg-sLastGrowSeg);i<nSeg;i++){
      float t=(float)i/Math.max(1,nSeg-1);
      p.setStrokeWidth(cell*(1.02f-0.56f*t));
      cv.drawLine(sx[i],sy[i],sx[i-1],sy[i-1],p);}}
    // scale arcs + diamond dorsal markings along the spine
    p.setStyle(Paint.Style.STROKE);
    for(int i=nSeg-1;i>=1;i--){float t=(float)i/Math.max(1,nSeg-1);
     float wdt=cell*(0.88f-0.54f*t);
     float dx=sx[i-1]-sx[i],dy=sy[i-1]-sy[i];float len=(float)Math.hypot(dx,dy);
     if(len<1)continue;float ux=dx/len,uy=dy/len,px=-uy,py=ux;
     for(float f=0.25f;f<1f;f+=0.38f){
      float cxp=sx[i]+dx*f,cyp=sy[i]+dy*f;
      p.setColor(0x4014532D);p.setStrokeWidth(Math.max(1f,cell*0.045f));
      cv.drawLine(cxp-px*wdt*0.34f-ux*wdt*0.10f,cyp-py*wdt*0.34f-uy*wdt*0.10f,
       cxp+px*wdt*0.34f-ux*wdt*0.10f,cyp+py*wdt*0.34f-uy*wdt*0.10f,p);
      p.setColor(0x2EFEF9C3);
      cv.drawLine(cxp-px*wdt*0.30f,cyp-py*wdt*0.30f,
       cxp+px*wdt*0.30f,cyp+py*wdt*0.30f,p);}
     int dSkin=snakeSkinIdx();
     if(i%2==0&&dSkin>=6){ // diamond only premium skins
      float mxp=(sx[i]+sx[i-1])/2f,myp=(sy[i]+sy[i-1])/2f;
      float dl=wdt*0.30f,dw=wdt*0.20f;
      p.setStyle(Paint.Style.FILL);
      p.setColor(dSkin==11?0xFFC4B5FD:dSkin==9?0xFF7F1D1D
       :dSkin==10?0xFF075985:dSkin==6?0xFF9CA3AF:0xB314532D);
      Path dia=new Path();dia.moveTo(mxp+ux*dl,myp+uy*dl);
      dia.lineTo(mxp+px*dw,myp+py*dw);dia.lineTo(mxp-ux*dl,myp-uy*dl);
      dia.lineTo(mxp-px*dw,myp-py*dw);dia.close();cv.drawPath(dia,p);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,cell*0.03f));
      p.setColor(0x66FDE68A);cv.drawPath(dia,p);}}
    // head, oriented along neck -> head direction
    float hx=sx[0],hy=sy[0];
    float hdx=nSeg>1?hx-sx[1]:(sDir==1?1:sDir==3?-1:0);
    float hdy=nSeg>1?hy-sy[1]:(sDir==2?1:sDir==0?-1:0);
    if(Math.hypot(hdx,hdy)<1){hdx=sDir==1?1:sDir==3?-1:0;hdy=sDir==2?1:sDir==0?-1:0;}
    float ang=(float)Math.toDegrees(Math.atan2(hdy,hdx));
    cv.save();cv.translate(hx,hy);cv.rotate(ang);
    // head shape: rounded, wider at jaw, tapered snout
    Path head=new Path();
    head.moveTo(cell*0.52f,0);
    head.cubicTo(cell*0.50f,-cell*0.30f,cell*0.16f,-cell*0.46f,-cell*0.14f,-cell*0.44f);
    head.cubicTo(-cell*0.44f,-cell*0.42f,-cell*0.52f,-cell*0.20f,-cell*0.52f,0);
    head.cubicTo(-cell*0.52f,cell*0.20f,-cell*0.44f,cell*0.42f,-cell*0.14f,cell*0.44f);
    head.cubicTo(cell*0.16f,cell*0.46f,cell*0.50f,cell*0.30f,cell*0.52f,0);
    head.close();
    p.setStyle(Paint.Style.FILL);
    if(snakeSkinIdx()==6){p.setColor(0xFF111827); // cobra hood behind head
     cv.drawOval(-cell*0.95f,-cell*0.85f,cell*0.15f,cell*0.85f,p);
     p.setColor(0xFFF8FAFC);cv.drawOval(-cell*0.72f,-cell*0.58f,-cell*0.18f,cell*0.58f,p);
     p.setColor(0xFF111827);cv.drawOval(-cell*0.58f,-cell*0.42f,-cell*0.28f,cell*0.42f,p);}
    int[] headSkin=snakeSkinColors();
    p.setShader(new LinearGradient(0,-cell*0.46f,0,cell*0.46f,
     new int[]{headSkin[0],blend(headSkin[0],headSkin[1],0.55f),headSkin[1]},
     new float[]{0f,0.5f,1f},Shader.TileMode.CLAMP));
    cv.drawPath(head,p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(2f,cell*0.07f));
    p.setColor(0xFF02140C);cv.drawPath(head,p);
    // head scale marks
    p.setColor(0x4014532D);
    cv.drawArc(new RectF(-cell*0.34f,-cell*0.34f,cell*0.30f,cell*0.30f),200,140,false,p);
    cv.drawArc(new RectF(-cell*0.10f,-cell*0.40f,cell*0.44f,cell*0.40f),190,160,false,p);
    // nostrils
    p.setStyle(Paint.Style.FILL);p.setColor(0xFF052E16);
    cv.drawCircle(cell*0.42f,-cell*0.10f,Math.max(1.1f,cell*0.035f),p);
    cv.drawCircle(cell*0.42f,cell*0.10f,Math.max(1.1f,cell*0.035f),p);
    // eyes: golden iris, vertical slit pupil, shine
    for(int side=-1;side<=1;side+=2){
     float ex=cell*0.08f,ey=side*cell*0.27f;
     p.setColor(0xFF052E16);cv.drawCircle(ex,ey,cell*0.165f,p);
     p.setShader(new RadialGradient(ex-cell*0.04f,ey-side*cell*0.04f,cell*0.16f,
      new int[]{0xFFFDE68A,0xFFF59E0B,0xFF92400E},null,Shader.TileMode.CLAMP));
     cv.drawCircle(ex,ey,cell*0.145f,p);p.setShader(null);
     p.setColor(0xFF000000);
     cv.drawOval(ex-cell*0.035f,ey-cell*0.11f,ex+cell*0.035f,ey+cell*0.11f,p);
     p.setColor(0xE6FFFFFF);
     cv.drawCircle(ex-cell*0.05f,ey-side*cell*0.05f,cell*0.04f,p);}
    // Forked tongue AFTER the head, visible most of the cycle and
    // thick enough to see; still shown half-out when paused / with
    // animation off, so it never seems missing.
    {long ph=now%1400;
     float ext=(!animOn()||sPaused||sOver)?0.55f
      :ph<900?0.30f+0.70f*(float)Math.sin(ph/900.0*Math.PI):0.18f;
     float tl=cell*(0.34f+0.52f*ext);
     p.setStyle(Paint.Style.STROKE);
     p.setStrokeWidth(Math.max(dp(1.7f),cell*0.095f));
     p.setColor(0xFFE11D48);p.setStrokeCap(Paint.Cap.ROUND);
     cv.drawLine(cell*0.42f,0,cell*0.42f+tl,0,p);
     cv.drawLine(cell*0.42f+tl,0,cell*0.42f+tl+cell*0.24f,-cell*0.16f,p);
     cv.drawLine(cell*0.42f+tl,0,cell*0.42f+tl+cell*0.24f,cell*0.16f,p);
     p.setStyle(Paint.Style.FILL);}
    cv.restore();
    p.setStyle(Paint.Style.FILL);
    drawSnakeMapEffects(cv,p,sx,sy,nSeg,cell,now,getWidth(),getHeight());}
   // queued-turn preview arrow at the head
   if(!sDirQueue.isEmpty()&&nSeg>0&&!sOver){
    int qd=sDirQueue.peekFirst();
    float qx=sx[0]+(qd==1?cell*0.85f:qd==3?-cell*0.85f:0);
    float qy=sy[0]+(qd==2?cell*0.85f:qd==0?-cell*0.85f:0);
    p.setStyle(Paint.Style.FILL);
    p.setShader(new RadialGradient(qx-cell*0.1f,qy-cell*0.12f,cell*0.42f,
     new int[]{0xFFFFF3C4,0xFFFFD700,0xFFB8860B},null,Shader.TileMode.CLAMP));
    cv.drawCircle(qx,qy,cell*0.34f,p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.6f));
    p.setColor(0xFF8A6508);cv.drawCircle(qx,qy,cell*0.34f,p);
    float qdx=qd==1?1:qd==3?-1:0,qdy=qd==2?1:qd==0?-1:0;
    p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(cell*0.11f);
    p.setColor(0xFF1A1405);
    cv.drawLine(qx-qdx*cell*0.13f-qdy*cell*0.15f,
     qy-qdy*cell*0.13f+qdx*cell*0.15f,qx+qdx*cell*0.16f,qy+qdy*cell*0.16f,p);
    cv.drawLine(qx+qdx*cell*0.16f,qy+qdy*cell*0.16f,
     qx-qdx*cell*0.13f+qdy*cell*0.15f,qy-qdy*cell*0.13f-qdx*cell*0.15f,p);
    p.setStyle(Paint.Style.FILL);}
   if(sOver&&sCrashCell!=null&&!sOverReason.startsWith("🏆")){
    float cxp=(sCrashCell.x+0.5f)*cell,cyp=(sCrashCell.y+0.5f)*cell;
    float pulse=0.75f+0.25f*(float)Math.sin(now/90.0);
    p.setColor(0x66DC2626);cv.drawCircle(cxp,cyp,cell*0.72f*pulse,p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setStrokeWidth(Math.max(dp(2.5f),cell*0.13f));p.setColor(0xFFEF4444);
    cv.drawLine(cxp-cell*0.34f,cyp-cell*0.34f,cxp+cell*0.34f,cyp+cell*0.34f,p);
    cv.drawLine(cxp+cell*0.34f,cyp-cell*0.34f,cxp-cell*0.34f,cyp+cell*0.34f,p);
    p.setStyle(Paint.Style.FILL);}
   // eat burst particles + floating growth text
   Iterator<Fx> fit=snakeFx.iterator();
   while(fit.hasNext()){Fx f=fit.next();float age=(now-f.start)/900f;
    if(age>=1){fit.remove();continue;}
    for(int i=0;i<10;i++){double a=i*Math.PI/5;
     float d=cell*(0.3f+1.1f*age);
     float px2=f.x*getWidth()+(float)Math.cos(a)*d;
     float py2=f.y*getHeight()+(float)Math.sin(a)*d-age*dp(10);
     if(i%2==0){p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
      p.setStrokeWidth(dp(2));float sr=dp(6)*(1-age*0.45f);
      p.setColor(Color.argb((int)(235*(1-age)),0xFF,0xD7,0x00));
      cv.drawLine(px2-sr,py2,px2+sr,py2,p);
      cv.drawLine(px2,py2-sr,px2,py2+sr,p);p.setStyle(Paint.Style.FILL);}
     else sLeaf(cv,p,px2,py2,dp(11)*(1-age*0.4f),
      (float)Math.toDegrees(a)+age*160,Color.argb((int)(220*(1-age)),0x4A,0xDE,0x80));}
    if(f.text!=null&&!f.text.isEmpty()){
     p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextAlign(Paint.Align.CENTER);
     p.setTextSize(dp(17));
     float tw=p.measureText(f.text)+dp(18),th=dp(30);
     float lx=Math.max(tw/2+dp(4),Math.min(getWidth()-tw/2-dp(4),f.x*getWidth()));
     float ly=Math.max(th/2+dp(4),f.y*getHeight()-dp(34+34*age));
     p.setColor(Color.argb((int)(235*(1-age*0.55f)),4,18,11));
     cv.drawRoundRect(lx-tw/2,ly-th/2,lx+tw/2,ly+th/2,dp(14),dp(14),p);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));
     p.setColor(Color.argb((int)(255*(1-age*0.55f)),
      Color.red(f.color),Color.green(f.color),Color.blue(f.color)));
     cv.drawRoundRect(lx-tw/2,ly-th/2,lx+tw/2,ly+th/2,dp(14),dp(14),p);
     p.setStyle(Paint.Style.FILL);
     p.setColor(Color.argb((int)(255*(1-age*0.55f)),255,248,231));
     cv.drawText(f.text,lx,ly+dp(6),p);p.setTypeface(Typeface.DEFAULT);}}
   p.setShader(new RadialGradient(getWidth()/2f,getHeight()/2f,
    getWidth()*0.72f,new int[]{0x00000000,0x00000000,sMap==1?0x1F000000:0x4D000000},
    new float[]{0f,0.65f,1f},Shader.TileMode.CLAMP));
   cv.drawRect(0,0,getWidth(),getHeight(),p);p.setShader(null);
   if(sPaused&&!sOver){p.setStyle(Paint.Style.FILL);
    p.setColor(0xB302140C);cv.drawRect(0,0,getWidth(),getHeight(),p);
    float pcx=getWidth()/2f,pcy=getHeight()/2f-dp(24);
    p.setShader(new RadialGradient(pcx-dp(12),pcy-dp(14),dp(46),
     new int[]{0xFFFFF3C4,0xFFFFD700,0xFFB8860B},null,Shader.TileMode.CLAMP));
    cv.drawCircle(pcx,pcy,dp(34),p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2.4f));
    p.setColor(0xFFFFFFFF);cv.drawCircle(pcx,pcy,dp(34),p);
    p.setStyle(Paint.Style.FILL);p.setColor(0xFF1A1405);
    cv.drawRoundRect(pcx-dp(13),pcy-dp(15),pcx-dp(4),pcy+dp(15),dp(3),dp(3),p);
    cv.drawRoundRect(pcx+dp(4),pcy-dp(15),pcx+dp(13),pcy+dp(15),dp(3),dp(3),p);
    p.setColor(0xFFFFF8E7);p.setTextSize(dp(24));
    p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextAlign(Paint.Align.CENTER);
    p.setShadowLayer(dp(4),0,dp(2),0xAA000000);
    cv.drawText(t("থামানো আছে","Paused"),pcx,pcy+dp(72),p);
    p.clearShadowLayer();p.setTypeface(Typeface.DEFAULT);}
   if(sOver&&!sOverReason.isEmpty()){
    p.setColor(0xE604120B);
    float bw=Math.min(getWidth()-dp(24),dp(330)),bh=dp(42);
    float bx=(getWidth()-bw)/2f,by=dp(12);
    cv.drawRoundRect(bx,by,bx+bw,by+bh,dp(16),dp(16),p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(0xFFFFD700);
    cv.drawRoundRect(bx,by,bx+bw,by+bh,dp(16),dp(16),p);p.setStyle(Paint.Style.FILL);
    p.setColor(0xFFFFF8E7);p.setTextAlign(Paint.Align.CENTER);
    p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(13));
    cv.drawText(sOverReason.replace("🏆 ",""),getWidth()/2f,by+dp(27),p);p.setTypeface(Typeface.DEFAULT);}
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(3));
   p.setColor(0xFFFFD700);
   cv.drawRoundRect(dp(2),dp(2),getWidth()-dp(2),getHeight()-dp(2),dp(18),dp(18),p);
   p.setStrokeWidth(dp(1.2f));p.setColor(0x88FFF3C4);
   cv.drawRoundRect(dp(6),dp(6),getWidth()-dp(6),getHeight()-dp(6),dp(15),dp(15),p);
   p.setStyle(Paint.Style.FILL);
   if("snake".equals(screen)&&(!sOver||now-sCrashAtMs<1000||!snakeFx.isEmpty())
    &&(!sPaused||!snakeFx.isEmpty()))
    postInvalidateDelayed(16); // ~60fps smooth glide between steps
  }}

 // ---- Snake food artwork (v4.4): what a real snake eats ----
 void drawFrog(Canvas cv,Paint p,float fx,float fy,float cell,long now){
  float hop=animOn()?Math.abs((float)Math.sin(now/420.0))*cell*0.05f:0;
  fy-=hop;
  // folded hind legs
  p.setStyle(Paint.Style.FILL);
  for(int side=-1;side<=1;side+=2){
   p.setShader(new RadialGradient(fx+side*cell*0.30f,fy+cell*0.10f,cell*0.30f,
    new int[]{0xFF4ADE80,0xFF15803D},null,Shader.TileMode.CLAMP));
   cv.drawOval(fx+side*cell*0.44f-cell*0.16f,fy-cell*0.02f,
    fx+side*cell*0.44f+cell*0.16f,fy+cell*0.38f,p);p.setShader(null);
   // hind feet toes
   p.setColor(0xFF166534);
   for(int toe=-1;toe<=1;toe++)
    cv.drawCircle(fx+side*cell*0.46f+toe*cell*0.09f,fy+cell*0.40f,cell*0.045f,p);}
  // body
  p.setShader(new RadialGradient(fx-cell*0.14f,fy-cell*0.22f,cell*0.62f,
   new int[]{0xFFBBF7D0,0xFF22C55E,0xFF14532D},new float[]{0f,0.5f,1f},
   Shader.TileMode.CLAMP));
  cv.drawOval(fx-cell*0.40f,fy-cell*0.34f,fx+cell*0.40f,fy+cell*0.42f,p);
  p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.6f,cell*0.06f));
  p.setColor(0xFF052E16);
  cv.drawOval(fx-cell*0.40f,fy-cell*0.34f,fx+cell*0.40f,fy+cell*0.42f,p);
  p.setStyle(Paint.Style.FILL);
  // pale belly / throat (pulses like a real frog)
  float throat=animOn()?1f+0.10f*(float)Math.sin(now/300.0):1f;
  p.setColor(0xE6FEF9C3);
  cv.drawOval(fx-cell*0.20f*throat,fy+cell*0.02f,fx+cell*0.20f*throat,fy+cell*0.38f,p);
  // back spots
  p.setColor(0x6614532D);
  cv.drawCircle(fx-cell*0.24f,fy-cell*0.08f,cell*0.06f,p);
  cv.drawCircle(fx+cell*0.26f,fy-cell*0.14f,cell*0.05f,p);
  cv.drawCircle(fx-cell*0.10f,fy-cell*0.22f,cell*0.045f,p);
  // front legs
  p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
  p.setStrokeWidth(Math.max(2f,cell*0.09f));p.setColor(0xFF16A34A);
  cv.drawLine(fx-cell*0.28f,fy+cell*0.16f,fx-cell*0.34f,fy+cell*0.40f,p);
  cv.drawLine(fx+cell*0.28f,fy+cell*0.16f,fx+cell*0.34f,fy+cell*0.40f,p);
  p.setStyle(Paint.Style.FILL);
  // wide mouth smile
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.4f,cell*0.045f));
  p.setColor(0xFF052E16);
  cv.drawArc(new RectF(fx-cell*0.28f,fy-cell*0.24f,fx+cell*0.28f,fy+cell*0.14f),
   25,130,false,p);
  p.setStyle(Paint.Style.FILL);
  // bulging eyes on top of the head
  for(int side=-1;side<=1;side+=2){
   float ex=fx+side*cell*0.21f,ey=fy-cell*0.34f;
   p.setColor(0xFF16A34A);cv.drawCircle(ex,ey,cell*0.17f,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.4f,cell*0.05f));
   p.setColor(0xFF052E16);cv.drawCircle(ex,ey,cell*0.17f,p);
   p.setStyle(Paint.Style.FILL);
   p.setShader(new RadialGradient(ex-cell*0.04f,ey-cell*0.05f,cell*0.15f,
    new int[]{0xFFFDE68A,0xFFF59E0B,0xFF92400E},null,Shader.TileMode.CLAMP));
   cv.drawCircle(ex,ey,cell*0.135f,p);p.setShader(null);
   p.setColor(0xFF000000);cv.drawCircle(ex,ey,cell*0.075f,p);
   p.setColor(0xE6FFFFFF);cv.drawCircle(ex-cell*0.04f,ey-cell*0.05f,cell*0.035f,p);}}
 void drawMouse(Canvas cv,Paint p,float fx,float fy,float cell,long now){
  float wig=animOn()?(float)Math.sin(now/240.0)*cell*0.05f:0;
  // long pink tail curving behind
  p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
  p.setStrokeWidth(Math.max(1.8f,cell*0.07f));p.setColor(0xFFF9A8D4);
  Path tail=new Path();tail.moveTo(fx-cell*0.34f,fy+cell*0.16f);
  tail.cubicTo(fx-cell*0.62f,fy+cell*0.30f+wig,fx-cell*0.58f,fy-cell*0.18f-wig,
   fx-cell*0.38f,fy-cell*0.34f+wig);
  cv.drawPath(tail,p);
  // body: grey, lighter belly
  p.setStyle(Paint.Style.FILL);
  p.setShader(new RadialGradient(fx-cell*0.10f,fy-cell*0.20f,cell*0.60f,
   new int[]{0xFFF3F4F6,0xFF9CA3AF,0xFF4B5563},new float[]{0f,0.55f,1f},
   Shader.TileMode.CLAMP));
  cv.drawOval(fx-cell*0.40f,fy-cell*0.30f,fx+cell*0.30f,fy+cell*0.40f,p);
  p.setShader(null);
  // pointed snout
  Path snout=new Path();
  snout.moveTo(fx+cell*0.16f,fy-cell*0.24f);
  snout.quadTo(fx+cell*0.52f,fy-cell*0.02f,fx+cell*0.54f,fy+cell*0.08f);
  snout.quadTo(fx+cell*0.34f,fy+cell*0.30f,fx+cell*0.12f,fy+cell*0.34f);
  snout.close();
  p.setShader(new LinearGradient(fx,fy-cell*0.24f,fx,fy+cell*0.34f,
   new int[]{0xFFE5E7EB,0xFF9CA3AF,0xFF6B7280},null,Shader.TileMode.CLAMP));
  cv.drawPath(snout,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.5f,cell*0.055f));
  p.setColor(0xFF1F2937);
  cv.drawOval(fx-cell*0.40f,fy-cell*0.30f,fx+cell*0.30f,fy+cell*0.40f,p);
  p.setStyle(Paint.Style.FILL);
  p.setColor(0xFFF9FAFB);
  cv.drawOval(fx-cell*0.26f,fy+cell*0.08f,fx+cell*0.20f,fy+cell*0.38f,p);
  // round ears with pink inner
  for(int i=0;i<2;i++){
   float ex=fx+(i==0?-cell*0.10f:cell*0.16f),ey=fy-cell*(i==0?0.34f:0.30f);
   float r=cell*(i==0?0.17f:0.15f);
   p.setColor(0xFF6B7280);cv.drawCircle(ex,ey,r,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.3f,cell*0.045f));
   p.setColor(0xFF1F2937);cv.drawCircle(ex,ey,r,p);p.setStyle(Paint.Style.FILL);
   p.setColor(0xFFFBCFE8);cv.drawCircle(ex,ey,r*0.58f,p);}
  // eye, pink nose, whiskers, little feet
  p.setColor(0xFF111827);cv.drawCircle(fx+cell*0.24f,fy-cell*0.06f,cell*0.065f,p);
  p.setColor(0xE6FFFFFF);cv.drawCircle(fx+cell*0.22f,fy-cell*0.09f,cell*0.025f,p);
  p.setColor(0xFFEC4899);cv.drawCircle(fx+cell*0.53f,fy+cell*0.08f,cell*0.055f,p);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,cell*0.03f));
  p.setColor(0xCCFFFFFF);
  for(int i=-1;i<=1;i++)
   cv.drawLine(fx+cell*0.44f,fy+cell*0.10f,fx+cell*0.68f,fy+cell*(0.10f+i*0.13f),p);
  p.setStyle(Paint.Style.FILL);p.setColor(0xFFF9A8D4);
  cv.drawOval(fx-cell*0.30f,fy+cell*0.36f,fx-cell*0.10f,fy+cell*0.46f,p);
  cv.drawOval(fx+cell*0.08f,fy+cell*0.36f,fx+cell*0.28f,fy+cell*0.46f,p);}
 void drawGrasshopper(Canvas cv,Paint p,float fx,float fy,float cell,long now){
  float hop=animOn()?Math.abs((float)Math.sin(now/380.0))*cell*0.04f:0;
  fy-=hop;
  // long folded hind legs (the unmistakable grasshopper silhouette)
  p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
  p.setStrokeWidth(Math.max(2f,cell*0.10f));p.setColor(0xFF3F6212);
  cv.drawLine(fx-cell*0.05f,fy+cell*0.05f,fx-cell*0.42f,fy-cell*0.28f,p);
  cv.drawLine(fx-cell*0.42f,fy-cell*0.28f,fx-cell*0.30f,fy+cell*0.38f,p);
  cv.drawLine(fx+cell*0.02f,fy+cell*0.10f,fx-cell*0.30f,fy-cell*0.18f,p);
  cv.drawLine(fx-cell*0.30f,fy-cell*0.18f,fx-cell*0.16f,fy+cell*0.40f,p);
  // small front legs
  p.setStrokeWidth(Math.max(1.5f,cell*0.06f));p.setColor(0xFF65A30D);
  cv.drawLine(fx+cell*0.22f,fy+cell*0.16f,fx+cell*0.34f,fy+cell*0.38f,p);
  cv.drawLine(fx+cell*0.08f,fy+cell*0.18f,fx+cell*0.12f,fy+cell*0.40f,p);
  p.setStyle(Paint.Style.FILL);
  // segmented body, tail low-left to head right
  p.setShader(new LinearGradient(fx-cell*0.45f,fy,fx+cell*0.45f,fy,
   new int[]{0xFF365314,0xFF84CC16,0xFFBEF264},null,Shader.TileMode.CLAMP));
  Path body=new Path();
  body.moveTo(fx-cell*0.46f,fy+cell*0.20f);
  body.quadTo(fx-cell*0.10f,fy-cell*0.30f,fx+cell*0.30f,fy-cell*0.22f);
  body.quadTo(fx+cell*0.50f,fy-cell*0.10f,fx+cell*0.46f,fy+cell*0.10f);
  body.quadTo(fx+cell*0.10f,fy+cell*0.30f,fx-cell*0.30f,fy+cell*0.30f);
  body.quadTo(fx-cell*0.48f,fy+cell*0.28f,fx-cell*0.46f,fy+cell*0.20f);
  body.close();cv.drawPath(body,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.4f,cell*0.05f));
  p.setColor(0xFF1A2E05);cv.drawPath(body,p);
  // wing line + body segments
  p.setColor(0xAA365314);p.setStrokeWidth(Math.max(1.2f,cell*0.04f));
  cv.drawLine(fx-cell*0.40f,fy+cell*0.16f,fx+cell*0.30f,fy-cell*0.14f,p);
  for(int i=0;i<3;i++){float xx=fx-cell*(0.22f-i*0.16f);
   cv.drawLine(xx,fy-cell*0.16f,xx-cell*0.05f,fy+cell*0.24f,p);}
  p.setStyle(Paint.Style.FILL);
  // head, big eye, long antennae
  p.setColor(0xFF65A30D);cv.drawCircle(fx+cell*0.38f,fy-cell*0.08f,cell*0.17f,p);
  p.setStyle(Paint.Style.STROKE);p.setColor(0xFF1A2E05);
  cv.drawCircle(fx+cell*0.38f,fy-cell*0.08f,cell*0.17f,p);
  p.setStrokeWidth(Math.max(1.4f,cell*0.045f));p.setColor(0xFF365314);
  float sway=animOn()?(float)Math.sin(now/300.0)*cell*0.04f:0;
  cv.drawLine(fx+cell*0.46f,fy-cell*0.20f,fx+cell*0.72f,fy-cell*0.52f+sway,p);
  cv.drawLine(fx+cell*0.40f,fy-cell*0.23f,fx+cell*0.52f,fy-cell*0.58f-sway,p);
  p.setStyle(Paint.Style.FILL);
  p.setColor(0xFF111827);cv.drawCircle(fx+cell*0.42f,fy-cell*0.12f,cell*0.075f,p);
  p.setColor(0xE6FFFFFF);cv.drawCircle(fx+cell*0.40f,fy-cell*0.15f,cell*0.028f,p);}
 void drawEgg(Canvas cv,Paint p,float fx,float fy,float cell,boolean golden,long now){
  float rock=animOn()?(float)Math.sin(now/500.0)*3f:0;
  cv.save();cv.translate(fx,fy);cv.rotate(rock);
  // little nest under a normal egg
  if(!golden){p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
   p.setStrokeWidth(Math.max(1.6f,cell*0.06f));p.setColor(0xFF92400E);
   for(int i=0;i<5;i++){float yy=cell*(0.30f+i*0.045f);
    cv.drawArc(new RectF(-cell*0.42f,yy-cell*0.22f,cell*0.42f,yy+cell*0.22f),
     15,150,false,p);}
   p.setStyle(Paint.Style.FILL);}
  Path egg=new Path();
  egg.moveTo(0,-cell*0.46f);
  egg.cubicTo(cell*0.30f,-cell*0.44f,cell*0.40f,-cell*0.05f,cell*0.38f,cell*0.16f);
  egg.cubicTo(cell*0.36f,cell*0.40f,cell*0.18f,cell*0.46f,0,cell*0.46f);
  egg.cubicTo(-cell*0.18f,cell*0.46f,-cell*0.36f,cell*0.40f,-cell*0.38f,cell*0.16f);
  egg.cubicTo(-cell*0.40f,-cell*0.05f,-cell*0.30f,-cell*0.44f,0,-cell*0.46f);
  egg.close();
  p.setStyle(Paint.Style.FILL);
  p.setShader(new RadialGradient(-cell*0.14f,-cell*0.20f,cell*0.66f,
   golden?new int[]{0xFFFFF7CC,0xFFFFD700,0xFFB8860B}
         :new int[]{0xFFFFFFFF,0xFFFEF3C7,0xFFD6C48F},
   new float[]{0f,0.5f,1f},Shader.TileMode.CLAMP));
  cv.drawPath(egg,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.6f,cell*0.06f));
  p.setColor(golden?0xFF92400E:0xFF78716C);cv.drawPath(egg,p);
  p.setStyle(Paint.Style.FILL);
  if(golden){
   // star stamped on the special egg
   p.setColor(0xFFFF8F00);
   Path star=new Path();
   for(int i=0;i<10;i++){double a=-Math.PI/2+i*Math.PI/5;
    float r=(i%2==0?cell*0.22f:cell*0.10f);
    float x=(float)Math.cos(a)*r,y=cell*0.02f+(float)Math.sin(a)*r;
    if(i==0)star.moveTo(x,y);else star.lineTo(x,y);}
   star.close();cv.drawPath(star,p);
  }else{
   // speckles
   p.setColor(0x66A16207);
   cv.drawCircle(-cell*0.16f,cell*0.10f,cell*0.045f,p);
   cv.drawCircle(cell*0.14f,-cell*0.12f,cell*0.04f,p);
   cv.drawCircle(cell*0.20f,cell*0.24f,cell*0.05f,p);
   cv.drawCircle(-cell*0.05f,cell*0.30f,cell*0.035f,p);}
  p.setColor(0xB3FFFFFF);
  cv.drawOval(-cell*0.26f,-cell*0.34f,-cell*0.10f,-cell*0.04f,p);
  cv.restore();}
 /** Split Snake controls (user design): bottom-LEFT cluster = Left/Right
     buttons, bottom-RIGHT cluster = Up/Down buttons, small centre
     Start/Pause between them. Both thumbs stay in reach, board stays
     maximum. Press OR slide within a cluster; board swipe also works. */
 class SnakePad extends View{int pressedDir=-1;boolean centerDown=false;
  SnakePad(Context c){super(c);setClickable(true);setSoundEffectsEnabled(false);}
  // Button rectangles: [dir] = {x,y,w,h}; dirs 0=Up 1=Right 2=Down 3=Left
  float[][] btnRects(){float W=getWidth(),H=getHeight();
   float gap=dp(8),lx=dp(10);
   float bh=Math.min(dp(64),H-dp(8)); // landscape: never taller than pad
   float bw=Math.min(dp(64),Math.max(dp(40),Math.min(bh,(W-dp(28)-gap)/3f)));
   float ly=(H-bh)/2f;
   float rx=W-dp(10)-bw,uh=Math.max(dp(20),(H-gap-dp(8))/2f),uy=Math.max(dp(2),(H-(uh*2+gap))/2f);
   return new float[][]{
    {rx,uy,bw,uh},                 // Up (right cluster, top)
    {lx+bw+gap,ly,bw,bh},          // Right (left cluster, right)
    {rx,uy+uh+gap,bw,uh},          // Down (right cluster, bottom)
    {lx,ly,bw,bh}};}               // Left (left cluster, left)
  int zoneDir(float x,float y){float W=getWidth(),H=getHeight();
   if(Math.hypot(x-W/2f,y-H/2f)<dp(30))return -2; // centre Start/Pause
   float[][] r=btnRects();
   for(int d=0;d<4;d++){float pad=dp(7);
    if(x>=r[d][0]-pad&&x<=r[d][0]+r[d][2]+pad
     &&y>=r[d][1]-pad&&y<=r[d][1]+r[d][3]+pad)return d;}
   return -1;}
  public boolean onTouchEvent(MotionEvent e){
   if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);
   int a=e.getActionMasked();
   if(a==MotionEvent.ACTION_DOWN||a==MotionEvent.ACTION_MOVE){
    int z=zoneDir(e.getX(),e.getY());
    if(z>=0){centerDown=false;
     if(z!=pressedDir){pressedDir=z;setDir(z);vibrate(10);invalidate();}}
    else if(a==MotionEvent.ACTION_DOWN&&z==-2){centerDown=true;invalidate();}
    return true;}
   if(a==MotionEvent.ACTION_UP||a==MotionEvent.ACTION_CANCEL){
    boolean tapCenter=centerDown&&a==MotionEvent.ACTION_UP
     &&zoneDir(e.getX(),e.getY())==-2;
    pressedDir=-1;centerDown=false;invalidate();
    if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);
    if(tapCenter){performClick();toggleSnakeStartPause();}
    return true;}
   return true;}
  protected void onDraw(Canvas cv){super.onDraw(cv);
   float W=getWidth(),H=getHeight();Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   // base panel: solid in every mode so arrows never wash out
   p.setShader(new LinearGradient(0,0,W,H,
    lightMode()?new int[]{0xFFFFFFFF,0xFFEAF3E4}:new int[]{0xFF0B4229,0xFF04120B},
    null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(0,0,W,H,dp(24),dp(24),p);p.setShader(null);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(0xFFFFD700);
   cv.drawRoundRect(dp(1),dp(1),W-dp(1),H-dp(1),dp(23),dp(23),p);
   p.setStyle(Paint.Style.FILL);
   float[][] r=btnRects();
   for(int d=0;d<4;d++){float x=r[d][0],y=r[d][1],w=r[d][2],h=r[d][3];
    boolean pressed=d==pressedDir;
    p.setShader(new LinearGradient(x,y,x+w,y+h,
     pressed?new int[]{0xFFFFE082,0xFFFFD700,0xFFF59E0B}
      :new int[]{0xFF177A4C,0xFF0B5A34,0xFF06301F},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(x,y,x+w,y+h,dp(16),dp(16),p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.5f));
    p.setColor(pressed?0xFFFFFFFF:0xAAFFD700);
    cv.drawRoundRect(x,y,x+w,y+h,dp(16),dp(16),p);
    // raised chevron arrow, drawn (no glyph)
    float acx=x+w/2f,acy=y+h/2f+(pressed?dp(1.5f):0);
    float adx=d==1?1:d==3?-1:0,ady=d==2?1:d==0?-1:0,as=Math.min(dp(11),h*0.34f);
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setStrokeJoin(Paint.Join.ROUND);
    p.setStrokeWidth(dp(6.5f));p.setColor(pressed?0xFF8A6508:0x66000000);
    cv.drawLine(acx-adx*as*0.55f-ady*as,acy-ady*as*0.55f+adx*as+dp(2),
     acx+adx*as*0.75f,acy+ady*as*0.75f+dp(2),p);
    cv.drawLine(acx+adx*as*0.75f,acy+ady*as*0.75f+dp(2),
     acx-adx*as*0.55f+ady*as,acy-ady*as*0.55f-adx*as+dp(2),p);
    p.setStrokeWidth(dp(5.5f));
    p.setColor(pressed?0xFF1A1405:0xFFFFFFFF);
    cv.drawLine(acx-adx*as*0.55f-ady*as,acy-ady*as*0.55f+adx*as,
     acx+adx*as*0.75f,acy+ady*as*0.75f,p);
    cv.drawLine(acx+adx*as*0.75f,acy+ady*as*0.75f,
     acx-adx*as*0.55f+ady*as,acy-ady*as*0.55f-adx*as,p);
    p.setStyle(Paint.Style.FILL);}
   // centre: compact Start/Pause between the two clusters
   float cx=W/2f,cy=H/2f,rad=Math.min(dp(24),H/2f-dp(4));
   p.setShader(new RadialGradient(cx,cy-rad*0.4f,rad*1.15f,
    centerDown?new int[]{0xFFFFFFFF,0xFFFFD700,0xFFF59E0B}
     :new int[]{0xFFFFF3C4,0xFFFFD700,0xFFB8860B},null,Shader.TileMode.CLAMP));
   cv.drawCircle(cx,cy,rad,p);p.setShader(null);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(0xFFFFFFFF);
   cv.drawCircle(cx,cy,rad,p);p.setStyle(Paint.Style.FILL);
   p.setColor(0xFF1A1405);
   if(sRunning&&!sPaused&&!sOver){ // pause bars
    cv.drawRoundRect(cx-dp(8),cy-dp(9),cx-dp(2.5f),cy+dp(9),dp(2),dp(2),p);
    cv.drawRoundRect(cx+dp(2.5f),cy-dp(9),cx+dp(8),cy+dp(9),dp(2),dp(2),p);}
   else{Path play=new Path();play.moveTo(cx-dp(6),cy-dp(10));
    play.lineTo(cx+dp(11),cy);play.lineTo(cx-dp(6),cy+dp(10));
    play.close();cv.drawPath(play,p);}}}
 void scheduleSnakeAmbientSounds(boolean freshStart){
  long now=System.currentTimeMillis();
  // First calls come soon enough to notice, then only occasionally.
  sNextHissAtMs=now+(freshStart?900+sSoundRandom.nextInt(800)
   :3200+sSoundRandom.nextInt(2600));
  sNextPreyCallAtMs=now+(freshStart?2000+sSoundRandom.nextInt(1200)
   :4200+sSoundRandom.nextInt(3200));}
 void maybePlaySnakeAmbientSounds(){
  if(!"snake".equals(screen)||!sRunning||sPaused||sOver||!activityResumed||!unlocked)return;
  long now=System.currentTimeMillis();
  if(sNextHissAtMs==0||sNextPreyCallAtMs==0){scheduleSnakeAmbientSounds(true);return;}
  boolean soundOff=!sp().getBoolean("sound",true)||effectVolume()==0;
  if(now>=sNextHissAtMs){
   if(soundOff){sNextHissAtMs=now+5000;return;}
   if(!playGameSound("snakeHiss")){
    sNextHissAtMs=now+700;return;} // pool still loading: retry, never lose it
   sNextHissAtMs=now+6000+sSoundRandom.nextInt(4500);
   // Keep animal calls separate so each one is recognisable.
   if(sNextPreyCallAtMs<now+1800)sNextPreyCallAtMs=now+1800+sSoundRandom.nextInt(1200);
   return;}
  if(now>=sNextPreyCallAtMs){
   if(sFoodKind==0||sFoodKind==1||sFoodKind==3){
    if(soundOff){sNextPreyCallAtMs=now+5000;return;}
    String call=sFoodKind==0?"frogCroak":sFoodKind==1?"mouseSqueak":"insectChirp";
    if(!playGameSound(call)){sNextPreyCallAtMs=now+700;return;}
    sNextPreyCallAtMs=now+7000+sSoundRandom.nextInt(4500);}
   else sNextPreyCallAtMs=now+2200; // egg: silent, retry soon for next food
  }}
 void toggleSnakeStartPause(){
  if(sOver){showSnake();return;}
  if(!sRunning){preloadSnakeSounds();playGameSound("start");sRunning=true;sPaused=false;
   scheduleSnakeAmbientSounds(true);sLastStepMs=System.currentTimeMillis();
   sNextTickAtMs=sLastStepMs+snakeIntervalMs();
   handler.removeCallbacks(snakeTick);handler.postDelayed(snakeTick,snakeIntervalMs());}
  else{sPaused=!sPaused;
   handler.removeCallbacks(snakeTick);
   if(!sPaused){scheduleSnakeAmbientSounds(false);
    sLastStepMs=System.currentTimeMillis();sNextTickAtMs=sLastStepMs+snakeIntervalMs();
    handler.postDelayed(snakeTick,snakeIntervalMs());}}
  refreshSnakeToggle();
  if(snakeBoard!=null)snakeBoard.invalidate();
  if(snakePad!=null)snakePad.invalidate();}
 void setDir(int d){int last=sDirQueue.isEmpty()?sDir:sDirQueue.peekLast();
  if(d==last||Math.abs(d-last)==2)return; // no U-turn, even with rapid double turns
  if(sDirQueue.size()>=3){vibrate(25);return;}
  sDirQueue.addLast(d);sNextDir=d;
  if(sRunning&&!sPaused&&!sOver){
   playGameSound("turn");
   // Responsive input: if most of this step has already elapsed,
   // take the queued turn now instead of waiting a whole interval.
   long now=System.currentTimeMillis();
   if(sDirQueue.size()==1&&now-sLastStepMs>=snakeIntervalMs()*0.55f){
    handler.removeCallbacks(snakeTick);stepSnake();
    if(sRunning&&!sPaused&&!sOver){
     sNextTickAtMs=System.currentTimeMillis()+snakeIntervalMs();
     handler.postDelayed(snakeTick,snakeIntervalMs());}}}
  if(snakeBoard!=null)snakeBoard.invalidate();
  if(snakePad!=null)snakePad.invalidate();}
 void resetSnake(){snake.clear();snake.add(new Point(10,10));snake.add(new Point(9,10));snake.add(new Point(8,10));
  prevSnake=new LinkedList<>(snake);sLastStepMs=System.currentTimeMillis();snakeFx.clear();
  sDir=1;sNextDir=1;sDirQueue.clear();sScore=0;sPartialBase=0;sOver=false;sPaused=false;sRecorded=false;
  sLivesUsed=0;sLifeGraceUntilMs=0;sEndCounted=false;sResultGen++;sMissionFood=0;
  sFoodEaten=0;sSinceSpecial=0;sGrowPending=0;
  sNextHissAtMs=0;sNextPreyCallAtMs=0;sOverReason="";sCrashCell=null;sLastGrowSeg=0;
  sNextSpecialIn=3+new Random().nextInt(2); // special after 3 or 4 normal foods
  sGolden.set(-1,-1);sPortalA.set(-1,-1);sPortalB.set(-1,-1);
  sPoison.set(-1,-1);sMagnet.set(-1,-1);sItem.set(-1,-1);sItemKind=-1;
  sZoneX=-1;sShield=false;sFreezeUntilMs=0;sDoubleUntilMs=0;
  sMagnetActiveUntilMs=0;
  sCoinsRun=0;sCombo=0;sBestComboRun=0;sLastEatMs=0;sCoinCell=-1;
  sPredatorUntilMs=0;sPredatorCoolUntilMs=0;sTreasureCell=-1;
  sRivalUntilMs=0;sBossCell=-1;sBossHp=0;sEventCoolUntilMs=0;
  sCoinCellUntilMs=0;sTreasureUntilMs=0;sRivalUntilMs=0;sBossUntilMs=0;
  sItemCycle=new Random().nextInt(8); // a different item leads each run
  placeSnakeObstacles();
  long nowMs=System.currentTimeMillis();
  sItemNextMs=nowMs+7000;sZoneNextMs=nowMs+18000;
  placeFood();}
 void placeFood(){if(snake.size()>=GRID*GRID)return;Random r=new Random();
  // after 3-4 normal foods the next food is the SPECIAL golden egg
  sFoodSpecial=sSinceSpecial>=sNextSpecialIn;
  sFoodKind=sFoodSpecial?2:r.nextInt(4); // frog / mouse / egg / grasshopper
  food=null;
  for(int tries=0;tries<400&&food==null;tries++){
   Point cand=new Point(r.nextInt(GRID),r.nextInt(GRID));
   if(!snake.contains(cand)&&!snakeCellBlocked(cand.x,cand.y)
    &&!cand.equals(sItem)&&!cand.equals(sPortalA)&&!cand.equals(sPortalB)
    &&cand.y*GRID+cand.x!=sCoinCell&&cand.y*GRID+cand.x!=sTreasureCell
    &&cand.y*GRID+cand.x!=sBossCell)food=cand;}
  if(food==null)for(int y=0;y<GRID&&food==null;y++)
   for(int x=0;x<GRID;x++){Point cand=new Point(x,y);
    if(!snake.contains(cand)&&!snakeCellBlocked(x,y))food=cand;}
  if(food==null)return;
  // A living prey announces itself soon after appearing, then only
  // occasionally (see maybePlaySnakeAmbientSounds).
  if(sRunning&&!sPaused&&!sOver&&sFoodKind!=2)
   sNextPreyCallAtMs=Math.min(sNextPreyCallAtMs==0?Long.MAX_VALUE:sNextPreyCallAtMs,
    System.currentTimeMillis()+1000+sSoundRandom.nextInt(1200));}
 boolean snakeBlocked(int x,int y){
  if(x<0||y<0||x>=GRID||y>=GRID)return !snakeWrapOn();
  if(snakeCellBlocked(x,y))return true;
  List<Point> body=new ArrayList<>(snake);
  if(sGrowPending<=0&&!body.isEmpty())body.remove(body.size()-1);
  return body.contains(new Point(x,y));}
 int snakeSafeDir(){Point head=snake.getFirst();int best=-1,bestScore=-1000;
  int[][] dd={{0,-1},{1,0},{0,1},{-1,0}};
  for(int d=0;d<4;d++){int x=head.x+dd[d][0],y=head.y+dd[d][1];
   if(snakeBlocked(x,y))continue;
   int run=0;while(run<8&&!snakeBlocked(x+dd[d][0]*run,y+dd[d][1]*run))run++;
   int score=run*10+(d==sDir?3:0);
   if(score>bestScore){bestScore=score;best=d;}}
  return best;}

 Point freeSnakeCell(){Random r=new Random();
  for(int i=0;i<80;i++){Point c=new Point(r.nextInt(GRID),r.nextInt(GRID));
   int ci=c.y*GRID+c.x;
   if(!snake.contains(c)&&!snakeCellBlocked(c.x,c.y)&&!c.equals(food)&&!c.equals(sItem)
     &&!c.equals(sPortalA)&&!c.equals(sPortalB)
     &&ci!=sCoinCell&&ci!=sTreasureCell&&ci!=sBossCell)return c;}
  return new Point(-1,-1);}
 void maybeSpawnSnakeItems(){
  long now=System.currentTimeMillis();
  // coin pickup + brief events (predator/rival max ~5s, never always)
  if(sCoinCell>=0&&now>sCoinCellUntilMs)sCoinCell=-1;
  if(sCoinCell<0&&sFoodEaten>=2&&new Random().nextInt(90)==0){
   Point c=freeSnakeCell();if(c.x>=0){sCoinCell=c.y*GRID+c.x;
    sCoinCellUntilMs=now+12000;}}
  boolean eventsOn=sp().getBoolean("event_snake",true);
  if(sRunning&&!sPaused&&!sOver){
   if(sPredatorUntilMs>0&&now>sPredatorUntilMs){sPredatorUntilMs=0;
    sScore=Math.max(0,sScore-10);
    toast(t("ঈগল Score কমিয়ে পালালো −১০ (মৃত্যু নয়)",
     "The eagle took 10 score and left (no death)"));}
   if(sRivalUntilMs>0&&now>sRivalUntilMs){sRivalUntilMs=0;
    toast(t("Rival Snake চলে গেছে","Rival snake left"));}
   if(sTreasureCell>=0&&now>sTreasureUntilMs)sTreasureCell=-1;
   if(sBossCell>=0&&now>sBossUntilMs){sBossCell=-1;sBossHp=0;}
   // ~1/180 steps per event (about every 30-40s at Normal speed),
   // one brief event at a time, then a shared cooldown: events
   // actually happen in a normal run, never stack or run always.
   int roll=eventsOn&&now>sEventCoolUntilMs
    &&sPredatorUntilMs==0&&sRivalUntilMs==0
    &&sTreasureCell<0&&sBossCell<0?new Random().nextInt(180):-1;
   if(sFoodEaten>=4&&now>sPredatorCoolUntilMs&&roll==0){
    sEventCoolUntilMs=now+30000;
    sPredatorUntilMs=now+4500;sPredatorCoolUntilMs=now+60000;
    toast(t("ঈগল তাড়া করছে! ৪.৫ সেকেন্ডের মধ্যে খাবার খেয়ে পালান +৩০ Coin",
     "Eagle chase! Eat food within 4.5s to escape +30 coins"));
    vibrate(80);}
   else if(sFoodEaten>=5&&roll==1){
    sRivalUntilMs=now+5000;sRivalTarget=sFoodEaten+1;
    sEventCoolUntilMs=now+30000;
    toast(t("Rival Snake মাত্র ৫ সেকেন্ড! ১টি খাবার খেলেই +৪০ Coin",
     "Rival snake for only 5s! Eat 1 food for +40 coins"));}
   else if(sFoodEaten>=3&&roll==2){
    Point c=freeSnakeCell();if(c.x>=0){sTreasureCell=c.y*GRID+c.x;
     sTreasureUntilMs=now+12000;sEventCoolUntilMs=now+30000;
     toast(t("Treasure এসেছে — নিলে +৫০ Coin","Treasure! Collect for +50 coins"));}}
   else if(sFoodEaten>=8&&roll==3){
    Point c=freeSnakeCell();if(c.x>=0){sBossCell=c.y*GRID+c.x;sBossHp=3;
     sBossUntilMs=now+30000;sEventCoolUntilMs=now+45000;
     toast(t("Boss Food! ৩ বার খেলেই +৮০ Coin","Boss food! Eat 3 times for +80 coins"));}}}
  if(sZoneX>=0&&now>sZoneUntilMs)sZoneX=-1;
  if(sZoneX<0&&now>=sZoneNextMs){
   sZoneX=new Random().nextInt(GRID-4);sZoneY=new Random().nextInt(GRID-4);
   sZoneUntilMs=now+15000;sZoneNextMs=now+45000;
   toast(t("Speed Zone এসেছে — ভেতরে দ্রুত চলুন, খাবারে দ্বিগুণ Score!",
    "Speed Zone! Faster inside, double food score!"));}
  if(sItemKind>=0&&now>sItemUntilMs){sItemKind=-1;sItem.set(-1,-1);
   sPortalA.set(-1,-1);sPortalB.set(-1,-1);}
  if(sItemKind<0&&now>=sItemNextMs){
   sItemKind=sItemCycle++%8; // golden,portal,poison,magnet,freeze,double,shield,mystery
   sItem=freeSnakeCell();sItemUntilMs=now+12000;sItemNextMs=now+16000;
   if(sItem.x<0){sItemKind=-1;return;}
   if(sItemKind==1){sPortalA=new Point(sItem);sPortalB=freeSnakeCell();
    if(sPortalB.x<0){sItemKind=-1;sItem.set(-1,-1);sPortalA.set(-1,-1);return;}}
   String[] names={t("Golden Fruit এসেছে!","Golden Fruit!"),
    t("Portal এসেছে!","Portals appeared!"),
    t("Poison — খাবেন না!","Poison — don't eat it!"),
    t("Magnet এসেছে!","Magnet appeared!"),
    t("Freeze এসেছে!","Freeze appeared!"),
    t("x2 Double Score এসেছে!","x2 Double Score appeared!"),
    t("Shield এসেছে!","Shield appeared!"),
    t("Mystery এসেছে!","Mystery appeared!")};
   toast(names[sItemKind]);playGameSound("sparkle");}}
 void collectSnakeItem(Point nh){
  int kind=sItemKind;sItemKind=-1;sItem.set(-1,-1);
  long now=System.currentTimeMillis();String fx="";
  if(kind==7)kind=new int[]{0,2,3,4,5,6,8}[new Random().nextInt(7)]; // mystery: never portal (no teleport target)
  switch(kind){
   case 0:sScore+=50;sGrowPending+=2;fx=t("Golden Fruit +","Golden Fruit +")+num(50);
    addSnakeCoins(15,"Golden Fruit");break;
   case 1:fx="Portal!";break; // teleport handled by caller
   case 2:sScore=Math.max(0,sScore-20);
    for(int i=0;i<3&&snake.size()>4;i++)snake.removeLast();
    fx=t("Poison -","Poison -")+num(20);vibrate(150);break;
   case 3:sMagnetActiveUntilMs=now+10000;fx="Magnet!";break;
   case 4:sFreezeUntilMs=now+8000;fx="Freeze!";break;
   case 5:sDoubleUntilMs=now+15000;fx="x2 Double!";break;
   case 6:sShield=true;fx="Shield!";break;
   default:addSnakeCoins(25,"Mystery");fx="Mystery +"+num(25)+" Coin";break;}
  feedbackEvent(kind==2?"gameover":"star",kind!=2);
  snakeFx.add(new Fx((nh.x+0.5f)/GRID,(nh.y+0.5f)/GRID,fx,0xFFFFD700,0));
  toast(fx);}
 void stepSnake(){maybePlaySnakeAmbientSounds();maybeSpawnSnakeItems();
  prevSnake=new LinkedList<>(snake);sLastStepMs=System.currentTimeMillis();
  if(!sDirQueue.isEmpty())sDir=sDirQueue.pollFirst();
  // Life grace: for a few seconds after using Life, steer
  // away from an immediate second crash instead of dying at once.
  if(System.currentTimeMillis()<sLifeGraceUntilMs&&!snake.isEmpty()){
   Point h0=snake.getFirst();int[][] dd={{0,-1},{1,0},{0,1},{-1,0}};
   if(snakeBlocked(h0.x+dd[sDir][0],h0.y+dd[sDir][1])){
    int sd=snakeSafeDir();if(sd>=0)sDir=sd;}}
  // Magnet: nearby food slides toward the head
  if(System.currentTimeMillis()<sMagnetActiveUntilMs&&!snake.isEmpty()){
   Point h=snake.getFirst();
   if(Math.abs(food.x-h.x)+Math.abs(food.y-h.y)<=4&&!food.equals(h)){
    Point nf=new Point(food.x+Integer.signum(h.x-food.x),
     food.y+(food.x==h.x?Integer.signum(h.y-food.y):0));
    int nci=nf.y*GRID+nf.x;
    if(!snake.contains(nf)&&!snakeCellBlocked(nf.x,nf.y)
     &&!nf.equals(sItem)&&!nf.equals(sPortalA)&&!nf.equals(sPortalB)
     &&nci!=sCoinCell&&nci!=sTreasureCell&&nci!=sBossCell)food=nf;}}
  sNextDir=sDir;Point head=snake.getFirst();int nx=head.x,ny=head.y;
  if(sDir==0)ny--;else if(sDir==1)nx++;else if(sDir==2)ny++;else nx--;
  if(sWrap){nx=(nx+GRID)%GRID;ny=(ny+GRID)%GRID;}
  Point nh=new Point(nx,ny);
  boolean eat=nh.equals(food);
  // collision: walls, or body (tail cell frees up unless growing)
  boolean willGrow=eat||sGrowPending>0;
  List<Point> body=new ArrayList<>(snake);if(!willGrow&&!body.isEmpty())body.remove(body.size()-1);
  if((nx<0||ny<0||nx>=GRID||ny>=GRID||body.contains(nh)
    ||snakeCellBlocked(nx,ny))&&sShield){
   sShield=false;vibrate(120);
   toast(t("Shield বাঁচিয়ে দিল!","Shield saved you!"));
   int sd=snakeSafeDir();sDirQueue.clear();
   if(sd>=0){sDir=sd;sNextDir=sd;}
   sLifeGraceUntilMs=System.currentTimeMillis()+2500;
   if(snakeBoard!=null)snakeBoard.invalidate();return;}
  if(snakeCellBlocked(nx,ny)){
   gameOverSnake(t("পাথরে ধাক্কা লেগেছে","You hit a rock"),nh);return;}
  if(nx<0||ny<0||nx>=GRID||ny>=GRID){
   gameOverSnake(t("দেয়ালে ধাক্কা লেগেছে","You hit the wall"),
    new Point(Math.max(0,Math.min(GRID-1,nx)),Math.max(0,Math.min(GRID-1,ny))));return;}
  if(body.contains(nh)){
   gameOverSnake(t("নিজের শরীরে ধাক্কা লেগেছে","You hit your own body"),nh);return;}
  snake.addFirst(nh);
  if(eat){boolean special=sFoodSpecial;
   int gain=special?20:10;
   if(System.currentTimeMillis()<sDoubleUntilMs)gain*=2;
   if(sZoneX>=0&&nh.x>=sZoneX&&nh.x<sZoneX+4&&nh.y>=sZoneY&&nh.y<sZoneY+4)gain*=2;
   sScore+=gain;sFoodEaten++;
   {long now2=System.currentTimeMillis();
    sCombo=now2-sLastEatMs<6000?sCombo+1:1;sLastEatMs=now2;
    sBestComboRun=Math.max(sBestComboRun,sCombo);
    addSnakeCoins(special?10:2,special?t("Special ডিম","Special egg"):t("খাবার","Food"));
    if(sCombo>0&&sCombo%5==0)addSnakeCoins(10,"Combo x"+num(sCombo));
    if(sPredatorUntilMs>0&&now2<sPredatorUntilMs){sPredatorUntilMs=0;
     addSnakeCoins(30,"Escape!");
     sp().edit().putInt("stat_snake_escape",sp().getInt("stat_snake_escape",0)+1).apply();
     toast(t("পালিয়ে গেছেন! +৩০ Coin","Escaped! +30 coins"));}
    if(sRivalUntilMs>0&&now2<sRivalUntilMs&&sFoodEaten>=sRivalTarget){
     sRivalUntilMs=0;addSnakeCoins(40,"Rival!");
     sp().edit().putInt("stat_snake_rival",sp().getInt("stat_snake_rival",0)+1).apply();}}
   // normal food grows ONE segment, special golden egg grows TWO
   sGrowPending+=special?2:1;
   if(special){sSinceSpecial=0;sNextSpecialIn=3+new Random().nextInt(2);}
   else sSinceSpecial++;
   feedbackEvent("eat",true);sLastEatAtMs=System.currentTimeMillis();
   sLastGrowSeg=special?2:1;
   snakeFx.add(new Fx((nh.x+0.5f)/GRID,(nh.y+0.5f)/GRID,
    special?t("+২ ভাগ","+2 segments"):t("+১ ভাগ","+1 segment"),
    special?0xFFFFD700:0xFF6EE7B7,0));
   if(special)toast(t("Special সোনালি ডিম! সাপ ২ ভাগ বড় হলো","Special golden egg! Snake grew 2 segments"));
   popPulse(snakeScoreTv,special?1.35f:1.18f);placeFood();
   if(sFoodSpecial){playGameSound("sparkle");
    toast(t("Special সোনালি ডিম এসেছে — +২ ভাগ!","Special golden egg appeared — +2 segments!"));}}
  // special item / portal on the new head cell
  if(sItemKind==1&&(nh.equals(sPortalA)||nh.equals(sPortalB))){
   Point dest=nh.equals(sPortalA)?sPortalB:sPortalA;
   snake.set(0,new Point(dest));nh=new Point(dest);
   collectSnakeItem(nh);sPortalA.set(-1,-1);sPortalB.set(-1,-1);
   sLifeGraceUntilMs=System.currentTimeMillis()+2000;}
  else if(sItemKind>=0&&nh.equals(sItem))collectSnakeItem(nh);
  {int cellIdx=nh.y*GRID+nh.x;
   if(cellIdx==sCoinCell){sCoinCell=-1;addSnakeCoins(15,"Coin");}
   if(cellIdx==sTreasureCell&&System.currentTimeMillis()<=sTreasureUntilMs){sTreasureCell=-1;addSnakeCoins(50,"Treasure");
    sp().edit().putInt("stat_snake_treasure",sp().getInt("stat_snake_treasure",0)+1).apply();}
   if(cellIdx==sBossCell&&sBossHp>0&&System.currentTimeMillis()<=sBossUntilMs){sBossHp--;sGrowPending+=1;
    if(sBossHp<=0){sBossCell=-1;addSnakeCoins(80,"Boss");
     sp().edit().putInt("stat_snake_boss",sp().getInt("stat_snake_boss",0)+1).apply();
     toast(t("Boss Food শেষ! +৮০ Coin","Boss food beaten! +80 coins"));}
    else{Point c=freeSnakeCell();sBossCell=c.x>=0?c.y*GRID+c.x:-1;
     toast(t("Boss Food বাকি ","Boss food left ")+num(sBossHp));}}}
  if(sGrowPending>0)sGrowPending--;else snake.removeLast();
  if(snake.size()>=GRID*GRID){ // board completely filled: a win!
   if(snakeScoreTv!=null)snakeScoreTv.setText(snakeScoreText());
   gameOverSnake(t("🏆 পুরো Board ভরে গেছে — আপনি জিতেছেন!","🏆 Board completely filled — you win!"),nh);return;}
  if(snakeScoreTv!=null)snakeScoreTv.setText(snakeScoreText());
  if(snakeBoard!=null)snakeBoard.invalidate();}
 String snakeScoreText(){String foodLabel=sFoodSpecial
   ?t("Special সোনালি ডিম (+২ ভাগ)","Special golden egg (+2)")
   :sFoodKind==0?t("ব্যাঙ (+১ ভাগ)","Frog (+1)")
   :sFoodKind==1?t("ইঁদুর (+১ ভাগ)","Mouse (+1)")
   :sFoodKind==3?t("ফড়িং (+১ ভাগ)","Grasshopper (+1)")
   :t("ডিম (+১ ভাগ)","Egg (+1)");
  int left=Math.max(0,sNextSpecialIn-sSinceSpecial);
  long nowMs=System.currentTimeMillis();
  String fx=(sShield?t(" •  Shield চালু","  •  Shield on"):"")
   +(nowMs<sDoubleUntilMs?t(" •  Double Score","  •  Double score"):"")
   +(nowMs<sFreezeUntilMs?t(" •  Freeze চালু","  •  Freeze on"):"")
   +(nowMs<sMagnetActiveUntilMs?t(" •  Magnet চালু","  •  Magnet on"):"")
   +(nowMs<sPredatorUntilMs?t(" •  ঈগল তাড়া!","  •  Eagle chase!"):"")
   +(nowMs<sRivalUntilMs?t(" •  Rival Snake!","  •  Rival snake!"):"");
  return t("Score ","Score ")+num(sScore)+"  •  "+t("সেরা ","Best ")
   +num(Math.max(sScore,sp().getInt("best_snake",0)))
   +"  •  "+t("লম্বা ","Length ")+num(snake.size())
   +"  •  Coin "+num(sCoinsRun)+"  •  Combo x"+num(sCombo)+fx
   +"\n"+snakeMapNames()[Math.max(0,Math.min(4,sMap))]
   +"  •  "+foodLabel+(sFoodSpecial?"":t(" •  আর ","  •  ")+num(left)
    +t("টি খাবার পর Special ডিম"," foods to the special egg"));}
 void gameOverSnake(String reason,Point crashCell){clearSavedGame("snake");sOver=true;sRunning=false;
  sOverReason=reason;sCrashCell=crashCell;sCrashAtMs=System.currentTimeMillis();
  handler.removeCallbacks(snakeTick);
  feedbackEvent(reason.startsWith("🏆")?"win":"gameover",reason.startsWith("🏆"));
  refreshSnakeToggle();if(snakeBoard!=null)snakeBoard.invalidate();
  int earned=0;
  if(!sRecorded){sRecorded=true;sp().edit().putInt("best_snake_length",Math.max(sp().getInt("best_snake_length",0),snake.size())).putInt("stat_snake_food",sp().getInt("stat_snake_food",0)+sFoodEaten).putInt("stat_snake_best_combo",Math.max(sp().getInt("stat_snake_best_combo",0),sBestComboRun)).apply();earned=recordGame("snake",sScore,Math.max(0,sScore/5+(sScore>0?5:0)-sPartialBase));}
  String missionMsg=checkMission("snake",
   Math.max(0,sFoodEaten-sMissionFood),sScore,snake.size());
  sMissionFood=sFoodEaten;
  String weeklyMsg="";
  if(!sEndCounted){sEndCounted=true;weeklyMsg=noteWeeklyGame("snake");}
  String tourMsg="";
  if(sp().getBoolean("snake_tournament",false)&&sTourCountedGen!=sResultGen){
   sTourCountedGen=sResultGen;
   if(sScore>=100)sTourWins++;else sTourLosses++;
   tourMsg="\n"+t("Tournament — জয় ","Tournament — Wins ")
    +num(sTourWins)+" : "+num(sTourLosses)+t("হার"," Losses");
   if(sTourWins>=3){addGarageCoins(200);sTourWins=sTourLosses=0;
    tourMsg+="\n"+t("Tournament Champion! +২০০ Coin","Tournament Champion! +200 coins");}
   else if(sTourLosses>=3){sTourWins=sTourLosses=0;
    tourMsg+="\n"+t("Tournament শেষ — আবার চেষ্টা করুন","Tournament over — try again");}}
  String msg=sOverReason.replace("","")+"\n"
    +t("Map: ","Map: ")+snakeMapNames()[Math.max(0,Math.min(4,sMap))]
    +"\n"+t("লম্বা: ","Length: ")+num(snake.size())
    +"  •  "+t("খাবার: ","Food eaten: ")+num(sFoodEaten)
    +"\n"+t("আপনার Score: ","Your score: ")+num(sScore)+"\n"+t("পেয়েছেন ","Earned ")+num(earned)+t("Points"," points")+"\n"+t("সেরা Score: ","Best score: ")+num(sp().getInt("best_snake",0))
    +"\n"+t("এই Game-এ Coin: ","Coins this game: ")+num(sCoinsRun)
    +"  •  "+t("সেরা Combo: ","Best combo: ")+num(sBestComboRun)
    +"\n"+t("মোট Points: ","Total points: ")+num(profilePoints())+" (Level "+num(level())+")"
    +(missionMsg.isEmpty()?"":"\n"+missionMsg)
    +(weeklyMsg.isEmpty()?"":"\n"+weeklyMsg)+tourMsg+levelUpLine();
  final int resultGen=sResultGen;
  Runnable showResult=()->{
   if(resultGen!=sResultGen||!sOver||!"snake".equals(screen)
     ||!activityResumed||isFinishing()||isDestroyed())return;
   if(sOverReason.startsWith("🏆"))celebrate(t("আপনি জিতেছেন!","You Win!"),msg,()->showGameSetup("snake"));
   else premiumDialog(sScore>0&&sScore>=sp().getInt("best_snake",0)
     ?t("নতুন সেরা Score!","New Best Score!"):t("Game Over!","Game Over!"),msg,
    new String[]{lifeLabel(sLivesUsed),t("আবার খেলুন","Play Again"),
     t("Score Share","Share Score"),t("হোম","Home")},
    new int[]{0,1,1,1},new Runnable[]{()->useSnakeLife(),()->showGameSetup("snake"),
     ()->shareScoreImage("snake","Snake — Score "+num(sScore),
      t("লম্বা ","Length ")+num(snake.size())+t("• খাবার "," • Food ")+num(sFoodEaten)),
     ()->showHome()},false);};
  handler.postDelayed(showResult,750);}
 void useSnakeLife(){
  if(!sOver||sOverReason.startsWith("🏆"))return;
  if(!canUseLife(sLivesUsed)){lifeGate();return;} // Normal Life used: Premium is unlimited
  unrecordForLife("snake",sScore);
  sp().edit().putInt("stat_snake_food",
   Math.max(0,sp().getInt("stat_snake_food",0)-sFoodEaten)).apply();
  sPartialBase=sScore/5+(sScore>0?5:0); // already paid: never twice
  sRecorded=false;sOver=false;sPaused=false;sRunning=true;
  sCrashCell=null;sOverReason="";sDirQueue.clear();
  int sd=snakeSafeDir();
  while(sd<0&&snake.size()>3){snake.removeLast();sd=snakeSafeDir();}
  if(sd>=0){sDir=sd;sNextDir=sd;}
  prevSnake=new LinkedList<>(snake);
  sLifeGraceUntilMs=System.currentTimeMillis()+3000;sLivesUsed++;
  playGameSound("sparkle");
  toast(lifeToast("ওইখান থেকেই আবার শুরু","Continuing from there"));
  if(animOn()&&!snake.isEmpty())snakeFx.add(new Fx(
   (snake.getFirst().x+0.5f)/GRID,(snake.getFirst().y+0.5f)/GRID,
   lifeUnlimited()?"👑 Life!":"❤️ Life!",0xFFFFD700,0));
  scheduleSnakeAmbientSounds(false);
  sLastStepMs=System.currentTimeMillis();
  sNextTickAtMs=sLastStepMs+snakeIntervalMs();
  handler.removeCallbacks(snakeTick);
  handler.postDelayed(snakeTick,snakeIntervalMs());
  refreshSnakeToggle();saveCurrentGame();
  if(snakeScoreTv!=null)snakeScoreTv.setText(snakeScoreText());
  if(snakeBoard!=null)snakeBoard.invalidate();
  if(snakePad!=null)snakePad.invalidate();}
 void refreshSnakeToggle(){
  setBigStart(sOver?t("↻ আবার খেলুন","↻ Play Again")
   :!sRunning?t("▶ গেম শুরু করুন","▶ Start Game")
   :sPaused?t("▶ চালিয়ে যান","▶ Resume"):t("⏸ থামান","⏸ Pause"),
   !sRunning||sPaused||sOver);}
 void showSnake(){stopTimers();screen="snake";preloadSnakeSounds();backTo=()->showGames();palette();if(sSpeed==3&&!hasTier(Gold.TIER_SNAKE_EXTREME))sSpeed=1;resetSnake();LinearLayout l=col();
  compactTitle(l,"Snake",()->showGames());
  // Slim HUD only — score stays clear (Snake has no Hint).
  LinearLayout scoreCard=hudPanel(8,3);
  {int[][] hudCols={{0xFF0B4229,0xFF06301F,0xFF02140C},
    {0xFF713F12,0xFF451A03,0xFF1C0A00},{0xFF164E63,0xFF083344,0xFF02141C},
    {0xFF123524,0xFF0A2417,0xFF04120B},{0xFF2C4A66,0xFF1E3448,0xFF0E1E2E}};
   int[] hc=hudCols[Math.max(0,Math.min(4,sMap))];
   scoreCard.setBackground(grad3(hc[0],hc[1],hc[2],16,2,0xFFFFD700));}
  ((LinearLayout.LayoutParams)scoreCard.getLayoutParams()).setMargins(0,0,0,dp(4));
  snakeScoreTv=tv(snakeScoreText(),isLandscape()?13:15,hudAccent(),true);snakeScoreTv.setSingleLine(false);
  snakeScoreTv.setEllipsize(null);snakeScoreTv.setMaxLines(2);
  snakeScoreTv.setGravity(Gravity.CENTER);scoreCard.addView(snakeScoreTv);l.addView(scoreCard);
  LinearLayout boardFrame=card();boardFrame.setPadding(dp(4),dp(4),dp(4),dp(4));
  ((LinearLayout.LayoutParams)boardFrame.getLayoutParams()).setMargins(0,0,0,0);
  {int[][] frameCols={{0xFF14532D,0xFF06301F,0xFF02140C},
    {0xFFE9BE73,0xFFC98A3D,0xFF8A5A1D},{0xFF0E6E8C,0xFF083344,0xFF02141C},
    {0xFF15522F,0xFF0A2417,0xFF04120B},{0xFF4E7596,0xFF2C4A66,0xFF122636}};
   int[] fc=frameCols[Math.max(0,Math.min(4,sMap))];
   boardFrame.setBackground(grad3(fc[0],fc[1],fc[2],24,2,0xFFFFD700));}
  boardFrame.setElevation(dp(12));boardFrame.setGravity(Gravity.CENTER);
  snakeBoard=new SnakeBoard(this);boardFrame.addView(snakeBoard);
  FrameLayout boardWrap=wrapBigStart(boardFrame,t("▶ গেম শুরু করুন","▶ Start Game"),
   ()->toggleSnakeStartPause());
  snakeStartBtn=bigStartBtn;snakePauseBtn=bigStartBtn;
  addOptionsOverlay(boardWrap,"snake");
  boardWrap.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1f));
  l.addView(boardWrap);addGap(l,4);
  LinearLayout padWrap=row();padWrap.setGravity(Gravity.CENTER);
  snakePad=new SnakePad(this);
  snakePad.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(isLandscape()?84:104)));
  snakePad.setElevation(dp(10));
  snakePad.setContentDescription(t("Snake চালানোর বোতাম — বাম দিকে ◀ ▶, ডান দিকে ▲ ▼, মাঝখানে চাপ দিলে শুরু/থামবে","Snake controls — ◀ ▶ on the left, ▲ ▼ on the right, centre tap starts/pauses"));
  padWrap.addView(snakePad);l.addView(padWrap);
  refreshSnakeToggle();
  scaffold(l,"games",true);}
 void showSnakeKeep(boolean wasRunning){LinkedList<Point> keepSnake=new LinkedList<>(snake);
  Point keepFood=new Point(food.x,food.y);int keepScore=sScore,keepDir=sDir,keepNext=sNextDir,keepSpeed=sSpeed;
  boolean keepOver=sOver,keepPaused=sPaused,keepRec=sRecorded,keepRunning=sRunning;
  int keepPartial=sPartialBase;Deque<Integer> keepQueue=new ArrayDeque<>(sDirQueue);
  int keepKind=sFoodKind,keepEaten=sFoodEaten,keepSince=sSinceSpecial,
   keepNextIn=sNextSpecialIn,keepGrow=sGrowPending;boolean keepSpecial=sFoodSpecial;
  int keepLives=sLivesUsed,keepItemKind=sItemKind,keepZoneX=sZoneX,keepZoneY=sZoneY;
  boolean keepShield=sShield,keepEndCounted=sEndCounted;
  Point keepItem=new Point(sItem),keepPA=new Point(sPortalA),keepPB=new Point(sPortalB);
  long keepFreeze=sFreezeUntilMs,keepDouble=sDoubleUntilMs,
   keepMagnet=sMagnetActiveUntilMs,keepItemUntil=sItemUntilMs,
   keepItemNext=sItemNextMs,keepZoneUntil=sZoneUntilMs,keepZoneNext=sZoneNextMs;
  int keepCoins=sCoinsRun,keepCombo=sCombo,keepBestCombo=sBestComboRun,
   keepCoinCell=sCoinCell,keepTreasure=sTreasureCell,
   keepBoss=sBossCell,keepBossHp=sBossHp,keepRivalTarget=sRivalTarget;
  long keepLastEat=sLastEatMs,keepCoinUntil=sCoinCellUntilMs,
   keepPred=sPredatorUntilMs,keepPredCool=sPredatorCoolUntilMs,
   keepTreasureUntil=sTreasureUntilMs,keepRivalUntil=sRivalUntilMs,
   keepBossUntil=sBossUntilMs,keepEventCool=sEventCoolUntilMs;
  showSnake();snake=keepSnake;food=keepFood;sScore=keepScore;sDir=keepDir;sNextDir=keepNext;sSpeed=keepSpeed;
  sOver=keepOver;sPaused=keepPaused;sRecorded=keepRec;sPartialBase=keepPartial;sDirQueue=keepQueue;
  sFoodKind=keepKind;sFoodSpecial=keepSpecial;sFoodEaten=keepEaten;
  sSinceSpecial=keepSince;sNextSpecialIn=keepNextIn;sGrowPending=keepGrow;
  sLivesUsed=keepLives;sShield=keepShield;sEndCounted=keepEndCounted;
  sItemKind=keepItemKind;sItem=keepItem;sPortalA=keepPA;sPortalB=keepPB;
  sZoneX=keepZoneX;sZoneY=keepZoneY;sFreezeUntilMs=keepFreeze;
  sDoubleUntilMs=keepDouble;sMagnetActiveUntilMs=keepMagnet;
  sItemUntilMs=keepItemUntil;sItemNextMs=keepItemNext;
  sZoneUntilMs=keepZoneUntil;sZoneNextMs=keepZoneNext;
  sCoinsRun=keepCoins;sCombo=keepCombo;sBestComboRun=keepBestCombo;
  sCoinCell=keepCoinCell;sTreasureCell=keepTreasure;
  sBossCell=keepBoss;sBossHp=keepBossHp;sRivalTarget=keepRivalTarget;
  sLastEatMs=keepLastEat;sCoinCellUntilMs=keepCoinUntil;
  sPredatorUntilMs=keepPred;sPredatorCoolUntilMs=keepPredCool;
  sTreasureUntilMs=keepTreasureUntil;sRivalUntilMs=keepRivalUntil;
  sBossUntilMs=keepBossUntil;sEventCoolUntilMs=keepEventCool;
  if(sSpeed==3&&!hasTier(Gold.TIER_SNAKE_EXTREME))sSpeed=1;
  prevSnake=new LinkedList<>(snake);sLastStepMs=System.currentTimeMillis();
  sRunning=(keepRunning||keepPaused)&&!keepOver;
  if(snakeScoreTv!=null)snakeScoreTv.setText(snakeScoreText());
  if(snakeBoard!=null)snakeBoard.invalidate();
  refreshSnakeToggle();
  if(wasRunning&&!sOver){sRunning=true;sPaused=false;scheduleSnakeAmbientSounds(false);handler.removeCallbacks(snakeTick);handler.postDelayed(snakeTick,snakeIntervalMs());}}
 // ---------- Tic Tac Toe (replaced Quiz in v2.4) ----------
 int tttCells(){return tttSize*tttSize;}
 int tttNeed(){return tttSize==6?5:tttSize>=4?4:3;}
 int tttMoves(){int n=0;for(int i=0;i<tttCells();i++)if(ttt[i]!=0)n++;return n;}
 int tttHuman=1,tttFirst=0,tttRound=1;
 static final int[][] TTT_LINES={{0,1,2},{3,4,5},{6,7,8},{0,3,6},{1,4,7},{2,5,8},{0,4,8},{2,4,6}};
 int tttWinnerOf(int[] b){
  if(b.length==9){for(int i=0;i<8;i++){int a=TTT_LINES[i][0];
   if(b[a]!=0&&b[a]==b[TTT_LINES[i][1]]&&b[a]==b[TTT_LINES[i][2]])return b[a];}
   return 0;}
  int size=tttSize,need=tttNeed();
  int[][] dirs={{1,0},{0,1},{1,1},{1,-1}};
  for(int y=0;y<size;y++)for(int x=0;x<size;x++){
   int v=b[y*size+x];if(v==0||v==3)continue; // 3 = blocked cell
   for(int[] d:dirs){boolean ok=true;
    for(int k=1;k<need;k++){int nx=x+d[0]*k,ny=y+d[1]*k;
     if(nx<0||ny<0||nx>=size||ny>=size||b[ny*size+nx]!=v){ok=false;break;}}
    if(ok)return v;}}
  return 0;}
 int[] tttWinCellsOf(int[] b){
  int size=b.length==9?3:tttSize,need=size==6?5:size>=4?4:3;
  int[][] dirs={{1,0},{0,1},{1,1},{1,-1}};
  for(int y=0;y<size;y++)for(int x=0;x<size;x++){
   int v=b[y*size+x];if(v==0)continue;
   for(int[] d:dirs){boolean ok=true;int[] cells=new int[need];
    for(int k=0;k<need;k++){int nx=x+d[0]*k,ny=y+d[1]*k;
     if(nx<0||ny<0||nx>=size||ny>=size||b[ny*size+nx]!=v){ok=false;break;}
     cells[k]=ny*size+nx;}
    if(ok)return cells;}}
  return new int[0];}
 int tttWinLineOf(int[] b){return tttWinCellsOf(b).length>0?0:-1;}
 boolean tttFull(int[] b){int n=b.length==9?9:tttCells();
  for(int i=0;i<n;i++)if(b[i]==0)return false;return true;}
 int tttMinimax(int[] b,int turn,int me,int depth){
  int w=tttWinnerOf(b);if(w==me)return 10-depth;if(w!=0)return depth-10;
  if(tttFull(b))return 0;int best=turn==me?-99:99;
  for(int i=0;i<9;i++)if(b[i]==0){b[i]=turn;
   int sc=tttMinimax(b,3-turn,me,depth+1);b[i]=0;
   best=turn==me?Math.max(best,sc):Math.min(best,sc);}return best;}
 List<Integer> tttBestMoves(int me){List<Integer> out=new ArrayList<>();int best=-99999;
  if(tttSize==3){int[] b=new int[9];System.arraycopy(ttt,0,b,0,9);
   for(int i=0;i<9;i++)if(b[i]==0){b[i]=me;int sc=tttMinimax(b,3-me,me,0);b[i]=0;
    if(sc>best){best=sc;out.clear();out.add(i);}else if(sc==best)out.add(i);}
   return out;}
  for(int i=0;i<tttCells();i++)if(ttt[i]==0){
   ttt[i]=me;int sc=tttWinnerOf(ttt)==me?10000:tttHeuristic(me);ttt[i]=0;
   ttt[i]=3-me;if(tttWinnerOf(ttt)==3-me)sc+=5000;ttt[i]=0;
   if(sc>best){best=sc;out.clear();out.add(i);}else if(sc==best)out.add(i);}
  return out;}
 int tttHeuristic(int me){
  int size=tttSize,need=tttNeed(),score=0;
  int[][] dirs={{1,0},{0,1},{1,1},{1,-1}};
  for(int y=0;y<size;y++)for(int x=0;x<size;x++)for(int[] d:dirs){
   int mine=0,opp=0,empty=0;boolean ok=true;
   for(int k=0;k<need;k++){int nx=x+d[0]*k,ny=y+d[1]*k;
    if(nx<0||ny<0||nx>=size||ny>=size){ok=false;break;}
    int v=ttt[ny*size+nx];
    if(v==3){ok=false;break;} // blocked: line can never complete
    if(v==me)mine++;else if(v==0)empty++;else opp++;}
   if(!ok)continue;
   if(opp==0)score+=mine*mine*10;
   if(mine==0)score+=opp*opp*8;}
  return score;}
 int tttComputerMove(){int me=3-tttHuman;Random r=new Random();
  List<Integer> empty=new ArrayList<>();for(int i=0;i<tttCells();i++)if(ttt[i]==0)empty.add(i);
  if(empty.isEmpty())return -1;
  if(tttDiff==0){ // Easy: mostly random, sometimes sensible — varies every round
   if(r.nextInt(100)<85)return empty.get(r.nextInt(empty.size())); // Easy: easily beatable
   List<Integer> good=tttBestMoves(me);return good.get(r.nextInt(good.size()));}
  if(tttDiff==1){ // Normal: win/block, else varied good-ish move
   for(int i:empty){ttt[i]=me;boolean win=tttWinnerOf(ttt)==me;ttt[i]=0;if(win)return i;}
   for(int i:empty){ttt[i]=tttHuman;boolean block=tttWinnerOf(ttt)==tttHuman;ttt[i]=0;
    if(block&&r.nextInt(100)<70)return i;}
   if(r.nextInt(100)<35)return empty.get(r.nextInt(empty.size()));
   List<Integer> good=tttBestMoves(me);return good.get(r.nextInt(good.size()));}
  if(tttDiff==2){ // Hard: strong, occasionally not perfect
   if(r.nextInt(100)<8)return empty.get(r.nextInt(empty.size())); // Hard: rarely slips
   List<Integer> good=tttBestMoves(me);return good.get(r.nextInt(good.size()));}
  // Extreme: minimax best possible (unbeatable, draw at best),
  // random among equally best moves so rounds differ.
  List<Integer> best=tttBestMoves(me);return best.get(r.nextInt(best.size()));}
 void maybeTttEvents(){
  tttTreasureCell=-1;tttChampion=false;tttMysteryPending=false;
  if(!sp().getBoolean("event_ttt",true))return;
  java.util.Random r=new java.util.Random();
  if(r.nextInt(3)==0){int c=r.nextInt(tttCells());
   tttTreasureCell=c;}
  tttStreak=Math.max(tttStreak,sp().getInt("ttt_streak",0));
  if(tttMode==0&&(tttStreak>=2||r.nextInt(8)==0))tttChampion=true;
  if(r.nextInt(4)==0)tttMysteryPending=true;}
 void loadTttFriendScore(){if(tttFriendLoaded)return;tttFriendLoaded=true;
  tttFriendP1=sp().getInt("ttt_friend_p1",0);
  tttFriendP2=sp().getInt("ttt_friend_p2",0);
  tttFriendDraw=sp().getInt("ttt_friend_draw",0);}
 void saveTttFriendScore(){sp().edit()
  .putInt("ttt_friend_p1",tttFriendP1).putInt("ttt_friend_p2",tttFriendP2)
  .putInt("ttt_friend_draw",tttFriendDraw).apply();}
 String tttInfoText(){
  loadTttFriendScore();
  String p1=sp().getString("ttt_p1_name","").trim();
  String p2=sp().getString("ttt_p2_name","").trim();
  String series=tttMode==1
   ?"🏆 "+(p1.isEmpty()?t("খেলোয়াড় ১","Player 1"):p1)+" "+num(tttFriendP1)
    +" : "+num(tttFriendP2)+" "+(p2.isEmpty()?t("খেলোয়াড় ২","Player 2"):p2)
    +t("  •  ড্র ","  •  Draws ")+num(tttFriendDraw)
   :"🏆 "+num(sp().getInt("ttt_wins",0))+"W • "+num(sp().getInt("ttt_losses",0))
   +"L • "+num(sp().getInt("ttt_draws",0))+"D";
  if(tttOver){
   if(tttWinner==0)return t("🤝 ড্র!  ","🤝 Draw!  ")+series;
   // Winner label follows who actually held that mark this round:
   // X belongs to tttXSide (starter), O to the other side.
   int winSide=tttWinner==1?tttXSide:3-tttXSide;
   String who=tttMode==1?(winSide==1
     ?t("খেলোয়াড় ১","Player 1"):t("খেলোয়াড় ২","Player 2"))
     +(tttWinner==1?" (X) ":" (O) ")+t("জিতেছে! 🎉","wins! 🎉")
    :tttWinner==tttHuman?t("🎉 আপনি জিতেছেন!  ","🎉 You win!  ")
     :t("Computer জিতেছে  ","Computer wins  ");
   return who+"  "+series;}
  String turnTxt;
  if(tttAwaitStart){ // say plainly who opens, before Start is pressed
   turnTxt=tttMode==1?(tttXSide==1
     ?t("খেলোয়াড় ১ প্রথম চাল দেবে (X)","Player 1 moves first (X)")
     :t("খেলোয়াড় ২ প্রথম চাল দেবে (X)","Player 2 moves first (X)"))
    :tttXSide==1?t("আপনি প্রথম চাল দেবেন (X)","You move first (X)")
     :t("Computer প্রথম চাল দেবে (X)","Computer moves first (X)");}
  else if(tttMode==1){int side=tttTurn==1?tttXSide:3-tttXSide;
   turnTxt=(side==1?t("খেলোয়াড় ১-এর চাল","Player 1's turn")
     :t("খেলোয়াড় ২-এর চাল","Player 2's turn"))
    +(tttTurn==1?" (X)":" (O)");}
  else turnTxt=tttTurn==tttHuman?t("আপনার চাল (","Your turn (")+(tttHuman==1?"X":"O")+")"
    :t("Computer ভাবছে… (","Computer is thinking… (")+(tttHuman==1?"O":"X")+")";
  String extra="";
  if(tttStreak>=2)extra+="  •  🔥 "+t("Streak ","Streak ")+num(tttStreak);
  if(tttChampion&&tttMode==0)extra+="  •  👑 "+t("Champion Match — জিতলে বাড়তি Coin","Champion match — bonus coins");
  if(tttMysteryPending&&tttMode==0)extra+="  •  ❓ "+t("Mystery Reward","Mystery reward");
  if(sp().getBoolean("ttt_tournament",false))
   extra+="  •  🏆 Tournament "+num(tttTourYou)+":"+num(tttTourComp)
    +(tttMode==1?t("  •  ড্র ","  •  Draws ")+num(tttTourDraw):"");
  if(!tttAwaitStart&&tttDeadlineMs>0){
   long left=Math.max(0,(tttDeadlineMs-System.currentTimeMillis()+999)/1000);
   extra+="  •  ⏱️ "+num(left)+"s";}
  return turnTxt+"  •  "+series+extra;}

 Runnable tttTimerTick=new Runnable(){public void run(){
  if(!"tictactoe".equals(screen)||tttOver||tttAwaitStart)return;
  if(dialogShowing||!activityResumed||!unlocked){
   tttDeadlineMs+=500;handler.postDelayed(this,500);return;}
  if(tttInfoTv!=null)tttInfoTv.setText(tttInfoText());
  if(tttDeadlineMs>0&&System.currentTimeMillis()>=tttDeadlineMs
    &&(tttMode==1||tttTurn==tttHuman)&&!tttBusy){
   toast(t("⏱️ সময় শেষ! নিজে থেকে চাল দেওয়া হলো","⏱️ Time up! A move was made for you"));
   vibrate(120);
   List<Integer> empty=new ArrayList<>();
   for(int i=0;i<tttCells();i++)if(ttt[i]==0)empty.add(i);
   if(!empty.isEmpty()){placeTtt(empty.get(tttRandom.nextInt(empty.size())),tttTurn);
    return;}}
  handler.postDelayed(this,500);}};
 void armTttTimer(){
  handler.removeCallbacks(tttTimerTick);
  if(tttOver||tttAwaitStart){tttDeadlineMs=0;return;}
  int timerIdx=Math.max(0,Math.min(3,sp().getInt("ttt_timer",2)));
  if(timerIdx==0){tttDeadlineMs=0;return;}
  tttDeadlineMs=System.currentTimeMillis()
   +new int[]{0,10000,15000,30000}[timerIdx];
  handler.postDelayed(tttTimerTick,500);}
 void useTttPower(int kind){
  if(tttOver||tttAwaitStart){shakeView(tttBoard);return;}
  if(kind==0){ // freeze: computer skips its next move
   if(tttMode!=0){toast(t("❄️ Freeze শুধু Computer-এর বিপক্ষে","❄️ Freeze is vs Computer only"));return;}
   if(tttFreezeUsed){toast(t("❄️ Freeze এই Round-এ ব্যবহার হয়ে গেছে","❄️ Freeze already used this round"));return;}
   if(tttBusy||tttTurn!=tttHuman){toast(t("❄️ নিজের চালের সময় Freeze চাপুন","❄️ Use Freeze on your turn"));return;}
   tttFreeze=true;tttFreezeUsed=true;toast(t("❄️ Freeze! Computer পরের চাল বাদ দেবে","❄️ Freeze! Computer skips its next move"));}
  else if(kind==1){ // shield: undo computer's last move
   if(tttShield){toast(t("🛡️ Shield ব্যবহার হয়ে গেছে","🛡️ Shield already used"));return;}
   if(tttBusy||(tttMode==0&&tttTurn!=tttHuman)){
    toast(t("🛡️ নিজের চালের সময় Shield চাপুন","🛡️ Use Shield on your turn"));return;}
   boolean done=false;
   for(int i=tttMoveHistory.size()-1;i>=0;i--){
    int idx=tttMoveHistory.get(i);
    if(ttt[idx]==0||ttt[idx]==3)continue; // stale (Change/Block)
    if(tttMode==1||ttt[idx]!=tttHuman){
     ttt[idx]=0;tttAnim[idx]=0;tttMoveHistory.remove(i);
     tttTurn=tttMode==1?(tttTurn==1?2:1):tttHuman;done=true;break;}}
   if(!done){toast(t("🛡️ ফেরানোর মতো চাল নেই","🛡️ No move to undo"));return;}
   tttShield=true;toast(t("🛡️ Shield! প্রতিপক্ষের শেষ চাল ফেরত","🛡️ Shield! Opponent's last move undone"));}
  else if(kind==2){
   if(tttDouble){toast(t("✖️2 ইতিমধ্যে চালু","✖️2 already on"));return;}
   tttDouble=true;toast(t("✖️2 Double! জিতলে দ্বিগুণ Points","✖️2 Double! Double points if you win"));}
  else{ // mystery: only a power that can still work this round
   java.util.List<Integer> avail=new ArrayList<>();
   if(tttMode==0&&!tttFreezeUsed&&tttTurn==tttHuman&&!tttBusy)avail.add(0);
   if(!tttShield)avail.add(1);
   if(!tttDouble)avail.add(2);
   if(avail.isEmpty()){toast(t("❓ Mystery — এই Round-এর সব Power শেষ","❓ Mystery — all powers used this round"));return;}
   useTttPower(avail.get(tttRandom.nextInt(avail.size())));return;}
  feedbackEvent("star",true); // timer keeps running: no free reset
  if(tttInfoTv!=null)tttInfoTv.setText(tttInfoText());
  if(tttBoard!=null)tttBoard.invalidate();}
 void useTttMovePower(int kind){
  if(tttOver||tttAwaitStart||tttBusy){shakeView(tttBoard);return;}
  if(tttMode==0&&tttTurn!=tttHuman){shakeView(tttBoard);return;}
  int limit=isGold()?2:1;
  int used=kind==0?tttBlockUsed:kind==1?tttChangeUsed:tttExtraUsed;
  if(used>=limit){toast(t("এই Power এই Round-এ শেষ (Normal ১বার, Premium ২বার)",
   "Power used up this round (Normal 1, Premium 2)"));return;}
  if(kind==2){tttExtraTurn=true;tttExtraUsed++;
   toast(t("➕ Extra Turn চালু — চালের পর আবার চাল পাবেন",
    "➕ Extra turn on — move again after this move"));return;}
  tttPendingPower=kind;
  toast(kind==0?t("🧱 খালি ঘরে চাপ দিন — ওই ঘর Block হবে",
    "🧱 Tap an empty cell to block it")
   :t("🔄 নিজের চিহ্নে চাপ দিন — চাল বদলাতে পারবেন",
    "🔄 Tap your own mark to change it"));}
 void showTttDailyPuzzle(){showTttDailyPuzzle(false);}
 void showTttDailyPuzzle(boolean backToPause){
  String today=new java.text.SimpleDateFormat("yyyy-MM-dd",Locale.US)
   .format(new java.util.Date());
  boolean done=today.equals(sp().getString("ttt_puzzle_day",""));
  int which=Math.floorMod(daySeed(),4);
  int[][] start={{1,1,0,2,2,0,0,0,0},{2,0,1,0,2,0,1,0,0},
   {1,0,0,0,2,0,0,0,1},{1,2,0,0,1,2,0,0,0}};
  int[] playerMark={1,1,2,1};
  int[][] correct={{2},{8},{1,3,5,7},{8}};
  int[][] winLine={{0,1,2},{8},{1},{0,4,8}};
  String[] asks={
   t("❌-এর চাল। কোন ঘরে দিলে জিতবে?","X to move. Which cell wins?"),
   t("❌-এর চাল। ⭕ জিততে যাচ্ছে — কোন ঘরে আটকাবেন?","X to move. O is about to win — where do you block?"),
   t("⭕-এর চাল। ❌ দুই কোণে — কোন ঘরে দিলে হার এড়াবেন?","O to move. X holds two corners — which move avoids losing?"),
   t("❌-এর চাল। কোন ঘরে দিলে জিতবে?","X to move. Which cell wins?")};
  final int[] board=start[which].clone();
  final boolean[] solved={false},busy={false};
  final int[][] hl={new int[0]};
  LinearLayout box=col();
  TextView status=tv(done
   ?t("✅ আজকের Puzzle হয়ে গেছে — অনুশীলন করুন","✅ Today's puzzle done — practise freely")
   :t("খালি ঘরে চাপ দিয়ে চাল দিন","Tap an empty cell to move"),13.5f,TEXT,true);
  status.setGravity(Gravity.CENTER);status.setSingleLine(false);
  box.addView(status);addGap(box,8);
  View boardView=new View(this){
   protected void onDraw(Canvas cv){super.onDraw(cv);
    float s2=Math.min(getWidth(),getHeight());if(s2<=0)return;
    drawTttBoard(cv,(getWidth()-s2)/2f,(getHeight()-s2)/2f,s2,tttThemeIdx(),
     board,3,hl[0],-1,playerMark[which],-1,null,null,false);}
   public boolean onTouchEvent(MotionEvent e){
    if(e.getAction()!=MotionEvent.ACTION_DOWN)return true;
    if(solved[0]||busy[0])return true;
    float s2=Math.min(getWidth(),getHeight());
    int col=(int)((e.getX()-(getWidth()-s2)/2f)/(s2/3f));
    int row=(int)((e.getY()-(getHeight()-s2)/2f)/(s2/3f));
    if(col<0||col>2||row<0||row>2)return true;
    int idx=row*3+col;if(board[idx]!=0)return true;
    board[idx]=playerMark[which];
    boolean ok=false;for(int c:correct[which])if(c==idx)ok=true;
    if(ok){solved[0]=true;
     hl[0]=which==2?new int[]{idx}:winLine[which];invalidate();
     if(!today.equals(sp().getString("ttt_puzzle_day",""))){
      sp().edit().putString("ttt_puzzle_day",today).apply();
      addGarageCoins(50);playGameSound("star");
      status.setText(t("🧩 ঠিক! +৫০ Coin","🧩 Correct! +50 coins"));}
     else status.setText(t("✅ ঠিক! আজকের Puzzle আগেই হয়ে গেছে",
      "✅ Correct! Already done today"));}
    else{busy[0]=true;invalidate();shakeView(this);vibrate(120);
     status.setText(t("❌ হয়নি — আবার ভাবুন","❌ Not that one — think again"));
     handler.postDelayed(()->{if(!solved[0])board[idx]=0;
      busy[0]=false;invalidate();},650);}
    return true;}};
  boardView.setContentDescription(asks[which]);
  boolean land=getResources().getDisplayMetrics().widthPixels
   >getResources().getDisplayMetrics().heightPixels;
  LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(
   dp(land?205:264),dp(land?205:264));
  blp.gravity=Gravity.CENTER;boardView.setLayoutParams(blp);
  box.addView(boardView);
  if(backToPause)nextDialogCancelAction=()->showGameOptions("tictactoe");
  suppressNextDialogX=true;nextDialogContentFraction=0.72f;
  premiumDialog(t("🧩 আজকের Daily Puzzle","🧩 Daily Puzzle"),asks[which],box,
   new String[]{backToPause?t("⬅ Back — Options-এ ফিরুন","⬅ Back — Options")
    :t("বন্ধ করুন","Close")},
   new int[]{2},
   new Runnable[]{backToPause?()->showGameOptions("tictactoe"):null},true);}
 void showTicTacToe(){tttMode=sp().getInt("ttt_mode",0);tttDiff=sp().getInt("ttt_diff",1);
  // Alternate starter is the DEFAULT (user rule): this round Computer
  // (or Player 2) opens, next round You (or Player 1), swapping every
  // round. One-time migration so existing installs get the new default
  // on update; You/Computer/Random stay selectable in Options after.
  if(!sp().getBoolean("ttt_alt_default_v25",false))
   sp().edit().putBoolean("ttt_alt_default_v25",true).putInt("ttt_first",3).apply();
  tttFirst=sp().getInt("ttt_first",3);tttSize=Math.max(3,Math.min(6,sp().getInt("ttt_size",3)));startTttRound(true);showTicTacToeKeep();}
 void startTttRound(boolean resetRound){
  Arrays.fill(ttt,0);Arrays.fill(tttAnim,0);tttOver=false;tttRecorded=false;
  tttMoveHistory.clear();tttPartialBase=0;tttDeathPoints=0;tttLivesUsed=0;
  tttWinner=0;tttWinLine=-1;tttWinCells=new int[0];tttHint=-1;tttBusy=false;tttMoveGen++;
  tttFreeze=false;tttDouble=false;tttShield=false;tttFreezeUsed=false;tttEndCounted=false;tttDeadlineMs=0;tttPendingPower=-1;tttBlockUsed=0;tttChangeUsed=0;tttExtraUsed=0;tttExtraTurn=false; // stale computer moves die
  if(resetRound)tttRound=1;
  int starter; // side holding X: 1 = You/Player 1, 2 = Computer/Player 2
  if(tttFirst==0)starter=1;else if(tttFirst==1)starter=2;
  else if(tttFirst==2)starter=tttRandom.nextBoolean()?1:2; // truly random
  else starter=(tttRound%2==1)?2:1; // Alternate: Computer/P2 opens round 1,
                                    // You/P1 round 2, swapping each round
  tttXSide=starter;
  tttHuman=starter==1?1:2; // vs Computer: human mark (X if human opens, else O)
  tttTurn=1; // X always moves first, whoever holds it
  maybeTttEvents();
  tttAwaitStart=true; // big Start button in the middle first
 }
 /** Pressing Start (or Next Round) actually begins the round: if the
     Computer holds X it makes the opening move itself after a short
     natural delay — the user never has to move first for it. */
 void beginTttRound(){
  tttAwaitStart=false;setBigStart("",false);armTttTimer();
  if(tttInfoTv!=null)tttInfoTv.setText(tttInfoText());
  if(tttMode==0&&!tttOver&&tttTurn!=tttHuman)scheduleComputerMove();}
 void showTicTacToeKeep(){stopTimers();screen="tictactoe";backTo=()->showGames();palette();
  LinearLayout l=col();
  compactTitle(l,"❌⭕ Tic Tac Toe",()->showGames());
  LinearLayout hud=hudPanel(8,3);
  ((LinearLayout.LayoutParams)hud.getLayoutParams()).setMargins(0,0,0,dp(4));
  tttInfoTv=tv(tttInfoText(),isLandscape()?13:15,hudAccent(),true);tttInfoTv.setSingleLine(false);
  tttInfoTv.setEllipsize(null);tttInfoTv.setMaxLines(2);tttInfoTv.setGravity(Gravity.CENTER);
  hud.addView(tttInfoTv);l.addView(hud);
  LinearLayout boardFrame=card();boardFrame.setPadding(dp(5),dp(5),dp(5),dp(5));
  ((LinearLayout.LayoutParams)boardFrame.getLayoutParams()).setMargins(0,0,0,0);
  int[] thF=TTT_THEME[tttThemeIdx()];boardFrame.setBackground(grad3(thF[2],thF[3],thF[4],28,2,thF[8]|0xFF000000));
  boardFrame.setElevation(dp(12));boardFrame.setGravity(Gravity.CENTER);
  tttBoard=new TttBoard(this);
  LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-2,-2);bp.gravity=Gravity.CENTER;
  tttBoard.setLayoutParams(bp);boardFrame.addView(tttBoard);
  FrameLayout boardWrap=wrapBigStart(boardFrame,
   tttOver?t("▶ পরের Round","▶ Next Round"):t("▶ গেম শুরু করুন","▶ Start Game"),()->{
    playGameSound("start");
    if(tttOver){ // Next Round begins at once (starter may be Computer)
     clearSavedGame("tictactoe");tttRound++;startTttRound(false);
     showTicTacToeKeep();beginTttRound();return;}
    beginTttRound();});
  addOptionsOverlay(boardWrap,"tictactoe");
  tttHintBtn=addHintOverlay(boardWrap,"tictactoe",()->useTttHint());
  boardWrap.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1f));l.addView(boardWrap);
  {LinearLayout pr=row();
   String[] powers={"❄️ Freeze","🛡️ Shield","✖️2 Double","❓ Mystery"};
   for(int i=0;i<powers.length;i++){final int kind=i;
    Button pb=btn(powers[i],false);
    pb.setLayoutParams(new LinearLayout.LayoutParams(0,dp(46),1f));
    compactBtn(pb,46,12.5f);pb.setSingleLine(false);
    pb.setOnClickListener(v->useTttPower(kind));pr.addView(pb);
    if(i<powers.length-1)addHGap(pr,6);}
   addGap(l,6);l.addView(pr);
   LinearLayout pr2=row();
   String[] powers2={t("🧱 Block","🧱 Block"),t("🔄 Change","🔄 Change"),
    t("➕ Extra Turn","➕ Extra Turn")};
   for(int i=0;i<powers2.length;i++){final int kind=i;
    Button pb=btn(powers2[i],false);
    pb.setLayoutParams(new LinearLayout.LayoutParams(0,dp(42),1f));
    compactBtn(pb,42,12f);pb.setSingleLine(false);
    pb.setOnClickListener(v->useTttMovePower(kind));pr2.addView(pb);
    if(i<powers2.length-1)addHGap(pr2,6);}
   addGap(l,6);l.addView(pr2);}
  refreshTttToggle();
  scaffold(l,"games",true);
  if(!tttAwaitStart&&tttMode==0&&!tttOver&&tttTurn!=tttHuman)scheduleComputerMove();}
 void drawTttBoard(Canvas cv,float ox,float oy,float W,int ti,int[] cells,
   int n,int[] winCells,int hintCell,int hintMark,int treasureCell,
   long[] anim,View host,boolean ambient){
  int[] th=TTT_THEME[Math.max(0,Math.min(TTT_THEME.length-1,ti))];
  float cell=W/n;Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  long now=System.currentTimeMillis();
  p.setShader(new LinearGradient(ox,oy,ox+W,oy+W,
   new int[]{th[2],th[3],th[4]},null,Shader.TileMode.CLAMP));
  cv.drawRoundRect(ox,oy,ox+W,oy+W,W*0.065f,W*0.065f,p);p.setShader(null);
  drawAssetCover(cv,"bg_tictactoe.webp",ox,oy,W,W,th[9]);
  if(ambient){int season=seasonalKind();
   if(season==4||season==5||season==6){p.setTextAlign(Paint.Align.CENTER);
    p.setTextSize(W*0.052f);String[] lant={"🏮","🌙","⭐","🏮","🌙"};
    for(int i=0;i<lant.length;i++)
     cv.drawText(lant[i],ox+W*(0.10f+i*0.20f),oy+W*0.067f,p);}
   else if(season==1){p.setStyle(Paint.Style.STROKE);
    p.setStrokeCap(Paint.Cap.ROUND);p.setColor(0xD9F2F8FF);
    p.setStrokeWidth(Math.max(1f,W*0.004f));
    for(int i=0;i<22;i++){float fx=ox+W*((i*61%100)/100f)
      +(animOn()?(float)Math.sin(now/1300.0+i)*W*0.018f:0);
     float fy=oy+(W*((i*37%100)/100f)+(animOn()?now*0.028f*(1+i%3):0))%W;
     float r=W*0.012f+(i%3)*W*0.005f;
     for(int arm=0;arm<6;arm++){double a2=arm*Math.PI/3+(animOn()?now/3400.0+i:0);
      cv.drawLine(fx,fy,fx+(float)Math.cos(a2)*r,fy+(float)Math.sin(a2)*r,p);}}
    p.setStyle(Paint.Style.FILL);p.setColor(0x33FFFFFF);
    cv.drawRoundRect(ox,oy+W-W*0.048f,ox+W,oy+W,W*0.03f,W*0.03f,p);}
   if(sp().getInt("ttt_weather",0)>=1){p.setColor(0x440B1026);
    cv.drawRect(ox,oy,ox+W,oy+W,p);}
   if(sp().getInt("ttt_weather",0)>=2){p.setStyle(Paint.Style.STROKE);
    p.setStrokeWidth(Math.max(1f,W*0.0045f));p.setColor(0x8893C5FD);
    for(int i=0;i<36;i++){float rx=ox+W*((i*61%100)/100f);
     float ry=oy+(W*((i*37%100)/100f)+now*0.4f*(1+i%3))%W;
     cv.drawLine(rx,ry,rx-W*0.012f,ry+W*0.033f,p);
     float sph=animOn()?((now/650f)+i*0.37f)%1f:0.5f;
     p.setColor(Color.argb((int)(120*(1-sph)),147,197,253));
     float sr=W*0.006f+sph*W*0.021f;
     cv.drawOval(rx-sr,ry+W*0.036f-sr*0.32f,rx+sr,ry+W*0.036f+sr*0.32f,p);
     p.setColor(0x8893C5FD);}
    p.setStyle(Paint.Style.FILL);}}
  for(int i=0;i<n*n;i++){float x=ox+(i%n)*cell,y=oy+(i/n)*cell,in=cell*0.045f;
   boolean hinted=i==hintCell,winCell=false;
   for(int c:winCells)if(c==i)winCell=true;
   p.setShader(new LinearGradient(x,y,x+cell,y+cell,
    hinted?new int[]{0xFFFFF3C4,0xFFFFD700,0xFFD97706}
     :winCell?new int[]{0xFF065F46,0xFF047857,0xFF022C22}
     :new int[]{th[5],th[6],th[7]},null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(x+in,y+in,x+cell-in,y+cell-in,cell*0.145f,cell*0.145f,p);
   p.setShader(null);
   p.setStyle(Paint.Style.STROKE);
   p.setStrokeWidth(cell*(hinted?0.055f:winCell?0.028f:0.014f));
   p.setColor(hinted?0xFFFFFFFF:winCell?0xFF6EE7B7:th[8]);
   cv.drawRoundRect(x+in,y+in,x+cell-in,y+cell-in,cell*0.145f,cell*0.145f,p);
   p.setStyle(Paint.Style.FILL);
   float cx=x+cell/2f,cy=y+cell/2f;
   if(hinted){float hp=animOn()?1f+0.16f*(float)Math.sin(now/130.0):1f;
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setStrokeWidth(cell*0.045f);p.setColor(0xFFFFFFFF);
    cv.drawCircle(cx,cy,cell*0.40f*hp,p);
    p.setStrokeWidth(cell*0.027f);p.setColor(0xFFB8860B);
    cv.drawCircle(cx,cy,cell*0.40f*hp,p);
    float gr=cell*0.24f*hp;p.setStrokeWidth(cell*0.09f);p.setColor(0xFF1A1405);
    if(hintMark==1){cv.drawLine(cx-gr,cy-gr,cx+gr,cy+gr,p);
     cv.drawLine(cx+gr,cy-gr,cx-gr,cy+gr,p);}
    else cv.drawCircle(cx,cy,gr,p);
    p.setStyle(Paint.Style.FILL);
    if(animOn()&&host!=null)host.postInvalidateDelayed(33);}
   if(cells[i]==3){p.setTextAlign(Paint.Align.CENTER);
    p.setTextSize(cell*0.44f);cv.drawText("🧱",cx,cy+cell*0.16f,p);}
   if(i==treasureCell&&cells[i]==0){p.setTextAlign(Paint.Align.CENTER);
    p.setTextSize(cell*0.42f);cv.drawText("💎",cx,cy+cell*0.15f,p);}
   float scale=1f;
   if(animOn()&&anim!=null&&i<anim.length&&anim[i]>0){
    float age=(now-anim[i])/260f;
    if(age<1){scale=0.3f+0.7f*age;if(host!=null)host.postInvalidateDelayed(16);}}
   float r=cell*0.30f*scale;
   if(ti>=5&&cells[i]!=0&&cells[i]!=3){p.setTextAlign(Paint.Align.CENTER);
    p.setTextSize(cell*0.52f*scale);
    cv.drawText(cells[i]==1?TTT_SYM_X[ti]:TTT_SYM_O[ti],cx,cy+cell*0.19f*scale,p);}
   else if(cells[i]==1||cells[i]==2){int mark=cells[i]==1?th[0]:th[1];
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setShadowLayer(cell*0.08f,0,cell*0.018f,
     Color.argb(170,Color.red(mark),Color.green(mark),Color.blue(mark)));
    p.setStrokeWidth(cell*0.082f);p.setColor(mark);
    if(cells[i]==1){cv.drawLine(cx-r,cy-r,cx+r,cy+r,p);
     cv.drawLine(cx+r,cy-r,cx-r,cy+r,p);}else cv.drawCircle(cx,cy,r,p);
    p.setShadowLayer(0,0,0,0);p.setStrokeWidth(cell*0.036f);
    p.setColor(blend(mark,0xFFFFFFFF,0.65f));
    if(cells[i]==1){cv.drawLine(cx-r,cy-r,cx+r,cy+r,p);
     cv.drawLine(cx+r,cy-r,cx-r,cy+r,p);}else cv.drawCircle(cx,cy,r,p);
    p.setStyle(Paint.Style.FILL);}}
  if(ti==9){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(W*0.015f);
   p.setColor(0xCCF42A41);cv.drawCircle(ox+W/2,oy+W/2,W*0.17f,p);
   p.setStrokeWidth(W*0.005f);p.setColor(0x66FFFFFF);
   cv.drawCircle(ox+W/2,oy+W/2,W*0.17f+W*0.012f,p);p.setStyle(Paint.Style.FILL);}
  if(ti==5){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(W*0.006f);
   p.setColor(0x66451A03);
   for(int i=1;i<8;i++)cv.drawLine(ox,oy+W*i/8f,ox+W,oy+W*i/8f,p);
   p.setStyle(Paint.Style.FILL);}
  if(ti==8){p.setTextAlign(Paint.Align.CENTER);p.setTextSize(W*0.067f);
   cv.drawText("🌸",ox+W*0.073f,oy+W*0.09f,p);
   cv.drawText("🌼",ox+W*0.927f,oy+W*0.09f,p);
   cv.drawText("🌼",ox+W*0.073f,oy+W*0.958f,p);
   cv.drawText("🌸",ox+W*0.927f,oy+W*0.958f,p);}
  if(winCells.length>=2){int[] ln=winCells;
   float x1=ox+(ln[0]%n+0.5f)*cell,y1=oy+(ln[0]/n+0.5f)*cell;
   float x2=ox+(ln[ln.length-1]%n+0.5f)*cell,
    y2=oy+(ln[ln.length-1]/n+0.5f)*cell;
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
   p.setStrokeWidth(cell*0.064f);p.setColor(0xFFFFD700);
   cv.drawLine(x1,y1,x2,y2,p);
   p.setStrokeWidth(cell*0.027f);p.setColor(0xFFFFFFFF);
   cv.drawLine(x1,y1,x2,y2,p);p.setStyle(Paint.Style.FILL);}}
 class TttThemePreview extends View{final int ti;
  TttThemePreview(int ti){super(MainActivity.this);this.ti=ti;
   setSoundEffectsEnabled(false);}
  protected void onDraw(Canvas cv){super.onDraw(cv);
   float s2=Math.min(getWidth(),getHeight());if(s2<=0)return;
   drawTttBoard(cv,(getWidth()-s2)/2f,(getHeight()-s2)/2f,s2,ti,
    new int[]{1,2,1,2,1,0,0,0,2},3,new int[0],-1,1,-1,null,null,false);}}
 class TttBoard extends View{
  TttBoard(Context c){super(c);setSoundEffectsEnabled(false);
   setContentDescription(t("Tic Tac Toe Board — খালি ঘরে চাপ দিন","Tic Tac Toe board — tap an empty cell"));}
  protected void onMeasure(int w,int h){int availW=MeasureSpec.getSize(w);
   int availH=MeasureSpec.getMode(h)==MeasureSpec.UNSPECIFIED?dp(330):MeasureSpec.getSize(h);
   int size=Math.max(dp(110),Math.min(Math.min(availW,availH),dp(480)));
   setMeasuredDimension(size,size);}
  public boolean onTouchEvent(MotionEvent e){
   if(e.getAction()==MotionEvent.ACTION_DOWN){
    int col=(int)(e.getX()/(getWidth()/(float)tttSize)),
     rowI=(int)(e.getY()/(getHeight()/(float)tttSize));
    if(col>=0&&col<tttSize&&rowI>=0&&rowI<tttSize)tapTtt(rowI*tttSize+col);
    return true;}
   return true;}
  protected void onDraw(Canvas cv){super.onDraw(cv);
   float W=getWidth();
   drawTttBoard(cv,0,0,W,tttThemeIdx(),ttt,tttSize,tttWinCells,
    (tttHint>=0&&System.currentTimeMillis()<tttHintUntil)?tttHint:-1,
    tttTurn,tttTreasureCell,tttAnim,this,true);
   if(tttWinCells.length>=2&&animOn()){
    Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);long now=System.currentTimeMillis();
    int[] conf={tttThemeColor(1),tttThemeColor(2),0xFFFFD700,0xFFFFFFFF};
    for(int i=0;i<36;i++){float px=W*((i*37%100)/100f);
     float py=(W*((i*53%100)/100f)+now*0.12f*(1+i%3))%W;
     p.setColor(conf[i%conf.length]);cv.drawCircle(px,py,dp(3),p);}
    postInvalidateDelayed(50);}}}
 int tttThemeColor(int mark){int[] c=tttThemeColorsFor(tttThemeIdx());return mark==1?c[0]:c[1];}
 void tapTtt(int idx){
  if(tttAwaitStart&&!tttOver){ // board tap = Start/Resume, never dead
   playGameSound("start");beginTttRound();return;}
  if(tttOver||tttBusy)return;
  if(tttMode==0&&tttTurn!=tttHuman)return;
  if(tttPendingPower==0){if(ttt[idx]!=0){shakeView(tttBoard);return;}
   ttt[idx]=3;tttPendingPower=-1;tttBlockUsed++;
   toast(t("🧱 ঘর Block হয়েছে","🧱 Cell blocked"));
   if(tttBoard!=null)tttBoard.invalidate();saveCurrentGame();
   if(checkTttEnd())return;return;}
  if(tttPendingPower==1){if(ttt[idx]!=tttTurn){shakeView(tttBoard);return;}
   ttt[idx]=0;tttAnim[idx]=0;tttPendingPower=-1;tttChangeUsed++;
   toast(t("🔄 চাল বদলান — নতুন ঘরে চাপ দিন","🔄 Move changed — tap a new cell"));
   if(tttBoard!=null)tttBoard.invalidate();return;}
  if(ttt[idx]!=0)return;
  placeTtt(idx,tttTurn);}
 void placeTtt(int idx,int who){ttt[idx]=who;tttAnim[idx]=System.currentTimeMillis();
  if(idx==tttTreasureCell){tttTreasureCell=-1;
   if(tttMode==1||who==tttHuman){int reward=isGold()&&new Random().nextInt(4)==0?60:30;
    addGarageCoins(reward);
    sp().edit().putInt("stat_ttt_treasure",sp().getInt("stat_ttt_treasure",0)+1).apply();
    toast(t("💎 Treasure Cell! +","💎 Treasure cell! +")+num(reward)+" 🪙");
    playGameSound("sparkle");}}
  tttMoveHistory.add(idx);
  tttHint=-1;feedbackEvent(who==1?"tttX":"tttO",true);
  if(tttBoard!=null)tttBoard.invalidate();
  if(checkTttEnd())return;
  if(tttExtraTurn&&(tttMode==1||who==tttHuman)){tttExtraTurn=false;
   toast(t("➕ Extra Turn! আবার চাল দিন","➕ Extra turn! Move again"));}
  else tttTurn=3-tttTurn;
  armTttTimer();
  if(tttInfoTv!=null)tttInfoTv.setText(tttInfoText());
  saveCurrentGame();
  if(tttMode==0&&tttTurn!=tttHuman){
   if(tttFreeze){tttFreeze=false;
    toast(t("❄️ Computer Freeze — আপনার আবার চাল!","❄️ Computer frozen — your turn again!"));
    tttTurn=tttHuman;armTttTimer();
    if(tttInfoTv!=null)tttInfoTv.setText(tttInfoText());}
   else scheduleComputerMove();}}
 void scheduleComputerMove(){if(tttBusy||tttOver||tttAwaitStart)return;tttBusy=true;
  final int gen=tttMoveGen;
  handler.postDelayed(new Runnable(){public void run(){
   if(gen!=tttMoveGen)return; // round restarted/changed: stale move dies
   if(!activityResumed||!unlocked){tttBusy=false;return;} // never move in background
   if(!"tictactoe".equals(screen)||tttOver||tttMode!=0||tttTurn==tttHuman){
    tttBusy=false;return;}
   if(dialogShowing||tttAwaitStart){ // Options popup open: wait, don't move behind it
    handler.postDelayed(this,300);return;}
   tttBusy=false;
   int mv=tttComputerMove();if(mv>=0)placeTtt(mv,tttTurn);}},520);}
 boolean checkTttEnd(){int w=tttWinnerOf(ttt);
  if(w==0&&!tttFull(ttt))return false;
  tttOver=true;tttWinner=w;tttWinCells=tttWinCellsOf(ttt);tttWinLine=tttWinCells.length>0?0:-1;tttDeadlineMs=0;handler.removeCallbacks(tttTimerTick);clearSavedGame("tictactoe");refreshTttToggle();
  if(tttBoard!=null)tttBoard.invalidate();
  if(tttInfoTv!=null)tttInfoTv.setText(tttInfoText());
  if(!tttRecorded){tttRecorded=true;
   tttStreakBeforeEnd=tttStreak;tttTourYouBeforeEnd=tttTourYou;
   tttTourCompBeforeEnd=tttTourComp;tttTourDrawBeforeEnd=tttTourDraw;
   loadTttFriendScore();
   tttFriendP1BeforeEnd=tttFriendP1;tttFriendP2BeforeEnd=tttFriendP2;
   tttFriendDrawBeforeEnd=tttFriendDraw;
   SharedPreferences.Editor e=sp().edit();int points;
   if(tttMode==1){e.putInt("ttt_2p_games",sp().getInt("ttt_2p_games",0)+1);
    points=w==0?10:50;} // draw 10, win 50
   else if(w==tttHuman){e.putInt("ttt_wins",sp().getInt("ttt_wins",0)+1);
    if(tttDiff>=2)e.putInt("ttt_hard_wins",sp().getInt("ttt_hard_wins",0)+1);
    points=50;} // win = 50 points (all modes)
   else if(w==0){e.putInt("ttt_draws",sp().getInt("ttt_draws",0)+1);
    points=10;} // draw = 10 points
   else{e.putInt("ttt_losses",sp().getInt("ttt_losses",0)+1);points=5;} // lose = 5 points
   if(tttDouble&&((tttMode==1&&w!=0)||w==tttHuman))points*=2;
   e.apply();tttDeathPoints=points;
   if(tttMode==1){ // friend scoreboard: any friend match counts
    if(w==0)tttFriendDraw++;
    else{int winSideF=w==1?tttXSide:3-tttXSide;
     if(winSideF==1)tttFriendP1++;else tttFriendP2++;}
    saveTttFriendScore();
    if(tttInfoTv!=null)tttInfoTv.setText(tttInfoText());}
   if(tttMode==0){
    if(w==tttHuman){tttStreak++;
     sp().edit().putInt("ttt_best_streak",
      Math.max(sp().getInt("ttt_best_streak",0),tttStreak))
      .putInt("ttt_streak",tttStreak).apply();}
    else if(w!=0){tttStreak=0;
     sp().edit().putInt("ttt_streak",0).apply();}}
   int earned=recordGame("tictactoe",points,Math.max(0,points-tttPartialBase));
   if(tttInfoTv!=null)tttInfoTv.setText(tttInfoText());
   String missionMsg="",weeklyMsg="";
   boolean firstEnd=!tttEndCounted;tttEndCounted=true;
   if(firstEnd){missionMsg=checkMission("tictactoe",
     (tttMode==0&&w==tttHuman)?1:0,tttMoves(),(tttMode==0&&w==tttHuman)?1:0);
    weeklyMsg=noteWeeklyGame("tictactoe");}
   String tourMsg="";
   if(firstEnd&&sp().getBoolean("ttt_tournament",false)){
    if(w==0)tttTourDraw++;
    else if(tttMode==1){int winSideT=w==1?tttXSide:3-tttXSide;if(winSideT==1)tttTourYou++;else tttTourComp++;}
    else if(w==tttHuman)tttTourYou++;else tttTourComp++;
    tourMsg="\n"+t("🏆 Tournament — ","🏆 Tournament — ")
     +num(tttTourYou)+":"+num(tttTourComp)
     +t("  •  ড্র ","  •  Draws ")+num(tttTourDraw);
    if(tttTourYou>=3){addGarageCoins(200);
     int badges=sp().getInt("ttt_champion_badges",0)+1;
     sp().edit().putInt("ttt_champion_badges",badges).apply();
     tourMsg+="\n"+t("🎖️ Champion Badge পেয়েছেন! (মোট ","🎖️ Champion Badge earned! (total ")
      +num(badges)+t(")  •  +২০০ Coin",")  •  +200 coins");
     tttTourYou=tttTourComp=tttTourDraw=0;}
    else if(tttTourComp>=3){tttTourYou=tttTourComp=tttTourDraw=0;
     tourMsg+="\n"+t("Tournament শেষ — আবার চেষ্টা করুন","Tournament over — try again");}}
   String eventMsg="";
   if(firstEnd&&tttMode==0&&w==tttHuman){
    if(tttChampion){int reward=isGold()?100:60;addGarageCoins(reward);
     sp().edit().putInt("stat_ttt_champion",sp().getInt("stat_ttt_champion",0)+1).apply();
     eventMsg+="\n"+t("👑 Champion-কে হারিয়েছেন! +","👑 Beat the Champion! +")+num(reward)+" 🪙";}
    if(tttMysteryPending){int reward=20+new Random().nextInt(5)*10;
     if(isGold()&&new Random().nextInt(4)==0)reward*=2;
     addGarageCoins(reward);
     sp().edit().putInt("stat_ttt_mystery",sp().getInt("stat_ttt_mystery",0)+1).apply();
     eventMsg+="\n"+t("❓ Mystery Reward +","❓ Mystery reward +")+num(reward)+" 🪙";}
    if(tttStreak>=3){int streakReward=Math.min(100,20*tttStreak);
     addGarageCoins(streakReward);
     eventMsg+="\n"+t("🔥 Streak ","🔥 Streak ")+num(tttStreak)
      +t(" Bonus +"," bonus +")+num(streakReward)+" 🪙";}}
   String msg=tttInfoText()+eventMsg
    +(tttStreak>=2?"\n🔥 "+t("Streak ","Streak ")+num(tttStreak):"")
    +"\n"+t("পেয়েছেন ","Earned ")+num(earned)+t(" Points"," points")
    +"\n"+t("মোট Points: ","Total: ")+num(profilePoints())
    +(missionMsg.isEmpty()?"":"\n"+missionMsg)
    +(weeklyMsg.isEmpty()?"":"\n"+weeklyMsg)+tourMsg+levelUpLine();
   if(w!=0&&(tttMode==1||w==tttHuman)){playGameSound("tttWin");suppressCelebrateSound=true;
    celebrate(t("🎉 জিতেছেন!","🎉 Winner!"),msg,
     ()->{tttRound++;startTttRound(false);showTicTacToeKeep();beginTttRound();},
     t("▶ পরের Round","▶ Next Round"));}
   else{feedbackEvent(w==0?"draw":"lose",w==0);
    premiumDialog(w==0?t("🤝 ড্র!","🤝 Draw!"):t("🤖 Computer জিতেছে","🤖 Computer wins"),msg,
     new String[]{lifeLabel(tttLivesUsed),t("▶ পরের Round","▶ Next Round"),
      t("📸 Score Share","📸 Share Score"),t("🏠 হোম","🏠 Home")},
     new int[]{0,1,1,1},
     new Runnable[]{()->useTttLife(),
      ()->{tttRound++;startTttRound(false);showTicTacToeKeep();beginTttRound();},
      ()->shareScoreImage("tictactoe","❌⭕ Tic Tac Toe",
       tttInfoText()),
      ()->showHome()},false);}}
  return true;}
 void useTttLife(){
  if(!tttOver)return;
  if(tttMode==0&&tttWinner==tttHuman)return; // already won: no Life needed
  if(!canUseLife(tttLivesUsed)){lifeGate();return;} // Normal Life used: Premium is unlimited
  unrecordForLife("tictactoe",tttDeathPoints);
  SharedPreferences.Editor e=sp().edit();
  if(tttMode==1)e.putInt("ttt_2p_games",Math.max(0,sp().getInt("ttt_2p_games",0)-1));
  else if(tttWinner==0)e.putInt("ttt_draws",Math.max(0,sp().getInt("ttt_draws",0)-1));
  else e.putInt("ttt_losses",Math.max(0,sp().getInt("ttt_losses",0)-1));
  e.apply();
  tttPartialBase=tttDeathPoints; // already paid: never twice
  tttRecorded=false;tttEndCounted=false;
  tttStreak=tttStreakBeforeEnd;tttTourYou=tttTourYouBeforeEnd;
  tttTourComp=tttTourCompBeforeEnd;tttTourDraw=tttTourDrawBeforeEnd;
  tttFriendP1=tttFriendP1BeforeEnd;tttFriendP2=tttFriendP2BeforeEnd;
  tttFriendDraw=tttFriendDrawBeforeEnd;saveTttFriendScore();
  sp().edit().putInt("ttt_streak",tttStreak).apply();
  if(tttMode==1){ // 2 players draw: take back the last move only
   if(!tttMoveHistory.isEmpty()){
    int idx=tttMoveHistory.remove(tttMoveHistory.size()-1);
    tttTurn=ttt[idx];ttt[idx]=0;}
   else{for(int i=tttCells()-1;i>=0;i--)if(ttt[i]!=0){tttTurn=ttt[i];ttt[i]=0;break;}}}
  else{ // vs computer: take back computer + your last move, your turn
   boolean removedComp=false,removedHuman=false;
   while(!tttMoveHistory.isEmpty()&&!(removedComp&&removedHuman)){
    int idx=tttMoveHistory.remove(tttMoveHistory.size()-1);
    if(ttt[idx]==tttHuman){if(removedHuman){tttMoveHistory.add(idx);break;}removedHuman=true;}
    else{if(removedComp){tttMoveHistory.add(idx);break;}removedComp=true;}
    ttt[idx]=0;tttAnim[idx]=0;}
   if(!removedComp&&tttWinLine>=0) // restored game: no history kept
    for(int c:tttWinCells)if(ttt[c]!=0&&ttt[c]!=tttHuman){ttt[c]=0;break;}
   if(!removedHuman)
    for(int i=tttCells()-1;i>=0;i--)if(ttt[i]==tttHuman){ttt[i]=0;break;}
   tttTurn=tttHuman;}
  tttOver=false;tttWinner=0;tttWinLine=-1;tttWinCells=new int[0];tttHint=-1;tttBusy=false;armTttTimer();
  tttAwaitStart=false;tttMoveGen++;tttLivesUsed++;
  playGameSound("sparkle");
  toast(lifeToast("একই Round আবার খেলুন","Same round continues"));
  setBigStart("",false);refreshTttToggle();
  if(tttInfoTv!=null)tttInfoTv.setText(tttInfoText());
  if(tttBoard!=null)tttBoard.invalidate();
  saveCurrentGame();}
 /** Visual hint: best move glows in the board; player taps it themselves.
     Free ৩/দিন, Premium unlimited for the whole game, every press. */
 void useTttHint(){if(tttOver||tttBusy||tttAwaitStart||(tttMode==0&&tttTurn!=tttHuman)){shakeView(tttBoard);return;}
  List<Integer> best=tttBestMoves(tttTurn);
  if(best.isEmpty()){shakeView(tttBoard);return;}
  if(tttHint>=0&&best.contains(tttHint)
   &&System.currentTimeMillis()<tttHintUntil)return; // same clue: no double charge
  if(!tryConsumeHint("tictactoe","Tic Tac Toe-তে Premium Unlimited ∞ Hint (Free-তে দিনে ৩টি)",
     "Premium unlimited Tic Tac Toe hints (free: 3/day)"))return;
  tttHint=best.get(0);tttHintUntil=System.currentTimeMillis()+20000;
  feedbackEvent("hint",true);refreshHintButtons();
  if(tttBoard!=null)tttBoard.invalidate();}
 // ---------- Quiz ----------
 String qCategory="all";boolean qHard=false;
 Map<String,Button> qCatRows=new LinkedHashMap<>(),qModeRows=new LinkedHashMap<>();Map<String,LinearLayout> qCountRows=new LinkedHashMap<>();
 Map<String,String> qCatBaseSub=new LinkedHashMap<>(),qModeBaseSub=new LinkedHashMap<>(),qCountBaseSub=new LinkedHashMap<>();
 List<Button> qStartBtns=new ArrayList<>();Map<String,Button> qCountBtns=new LinkedHashMap<>();TextView qCountInfo;
 TextView qSelectionInfo;
 static final int[] QUIZ_COUNTS={5,10,15,20,30};
 int quizQuestionCount(){int n=sp().getInt("quiz_question_count",10);
  for(int c:QUIZ_COUNTS)if(c==n)return n;return 10;}
 int quizRoundSize(){return Math.min(quizQuestionCount(),Math.max(1,quizCountFor(qCategory)));}
 int quizCountFor(String key){
  if(key.startsWith("gold:")){String want=key.substring(5);int n=0;for(QuizData.Q q:QuizBank.gold())if(want.equals("all")||want.equals(q.catEn))n++;return n;}
  if(key.equals("all"))return QuizBank.free().size();
  int n=0;for(QuizData.Q q:QuizBank.free())if(key.equals(q.catEn))n++;return n;}
 void styleQuizChoice(Button b,boolean sel){
  b.setTextColor(sel?ONACCENT:TEXT);
  b.setBackground(ripple(sel?modernGrad(blend(ACCENT,0xFFFFFFFF,0.18f),shade(ACCENT,0.82f),13,2,blend(ACCENT,0xFFFFFFFF,0.4f))
   :bg(hudBg(),13,2,lightMode()?0xFF5F8268:blend(LINE,0xFFFFFFFF,0.35f)),blend(ACCENT,0x00000000,0.5f)));}
 void refreshQuizSelection(){
  for(Map.Entry<String,Button> e:qCatRows.entrySet()){
   boolean sel=e.getKey().equals(qCategory);Button b=e.getValue();
   b.setText((sel?"✅ ":"")+qCatBaseSub.getOrDefault(e.getKey(),""));styleQuizChoice(b,sel);}
  for(Map.Entry<String,Button> e:qModeRows.entrySet()){
   boolean sel=("hard".equals(e.getKey())==qHard);Button b=e.getValue();
   b.setText((sel?"✅ ":"")+qModeBaseSub.getOrDefault(e.getKey(),""));styleQuizChoice(b,sel);}
  for(Map.Entry<String,Button> e:qCountBtns.entrySet()){
   boolean sel=Integer.parseInt(e.getKey())==quizQuestionCount();Button cb=e.getValue();
   cb.setText((sel?"✅ ":"")+num(e.getKey()));styleQuizChoice(cb,sel);}
  if(qCountInfo!=null)qCountInfo.setText(qCountBaseSub.getOrDefault(String.valueOf(quizQuestionCount()),""));
  int available=quizCountFor(qCategory),round=quizRoundSize();
  if(qSelectionInfo!=null)qSelectionInfo.setText(t("Category-তে ","")+num(available)
   +t("টি প্রশ্ন • এই রাউন্ডে "," questions • This round: ")+num(round)+t("টি","")
   +(round<quizQuestionCount()?t(" (এর বেশি নেই)"," (no more)"): "")
   +(quizHardActive()?t(" • 🔥 Hard"," • 🔥 Hard"):""));
  for(Button b:qStartBtns)b.setText(t("▶ ","▶ ")+num(round)+t("টি প্রশ্নের Quiz শুরু করুন","-question Quiz — Start"));}
 void showQuizStart(){qGen++;stopTimers();screen="quizstart";checkQuizBank(true);backTo=()->showGames();palette();LinearLayout l=col();
  qCatRows.clear();qModeRows.clear();qCountRows.clear();qCountBtns.clear();qCatBaseSub.clear();qModeBaseSub.clear();qCountBaseSub.clear();qStartBtns.clear();
  compactTitle(l,"🧠 Quiz",()->showGames()).addView(gameInfoBtn("quiz"));
  TextView summary=tv(t("বাংলা সাধারণ জ্ঞান • মোট ","Bangla GK • ")+num(QuizBank.free().size())
   +t("টি প্রশ্ন"," questions")+(hasTier(Gold.TIER_QUIZ_EXTRA)?" + "+num(QuizBank.gold().size())+" Gold ⭐":"")
   +t(" • সেরা: "," • Best: ")+num(sp().getInt("best_quiz",0))
   +t(" • Points: "," • Points: ")+num(gamePoints("quiz")),12,MUTED,true);
  summary.setGravity(Gravity.CENTER);summary.setSingleLine(true);summary.setEllipsize(TextUtils.TruncateAt.END);
  summary.setTextColor(hudAccent());
  LinearLayout summaryPanel=hudPanel(8,4);summaryPanel.addView(summary);l.addView(summaryPanel);
  compactLabel(l,t("❓ কয়টি প্রশ্ন?","❓ How many questions?"));
  LinearLayout countRow=row();
  for(int qc:QUIZ_COUNTS){final int count=qc;
   String base=t("প্রতি প্রশ্নে ২০ সেকেন্ড","20 seconds per question")
    +(count==5?t(" • ছোট্ট রাউন্ড"," • Quick round"):count==10?t(" • সাধারণ রাউন্ড"," • Standard round")
     :count==30?t(" • লম্বা রাউন্ড, বেশি Points-এর সুযোগ"," • Long round, more points to earn"):"");
   qCountBaseSub.put(String.valueOf(count),base);
   Button cb=btn(num(count),quizQuestionCount()==count);cb.setLayoutParams(weight());compactBtn(cb,38,13);
   cb.setContentDescription(num(count)+t("টি প্রশ্ন"," questions"));
   cb.setOnClickListener(v->{sp().edit().putInt("quiz_question_count",count).apply();refreshQuizSelection();});
   qCountBtns.put(String.valueOf(count),cb);countRow.addView(cb);
   if(count!=30){View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(5),1));countRow.addView(g);}}
  l.addView(countRow);
  qCountInfo=tv("",11,hudMuted(),true);qCountInfo.setGravity(Gravity.CENTER);qCountInfo.setSingleLine(true);l.addView(qCountInfo);
  compactLabel(l,t("Category বাছুন (⭐ = Gold)","Choose Category (⭐ = Gold)"));
  LinkedHashMap<String,String> cats=new LinkedHashMap<>();
  cats.put("all",t("🌐 সব","🌐 All"));
  for(String wanted:new String[]{"Recent Bangladesh","Recent World"})
   for(QuizData.Q q:QuizBank.free())if(wanted.equals(q.catEn))cats.put(q.catEn,(bn()?q.catBn:q.catEn));
  for(QuizData.Q q:QuizBank.free())cats.put(q.catEn,(bn()?q.catBn:q.catEn));
  for(QuizData.Q q:QuizBank.gold())cats.put("gold:"+q.catEn,(bn()?q.catBn:q.catEn));
  cats.put("gold:all",t("👑 সব Gold","👑 All Gold"));
  LinearLayout catRow=null;int catCol=0;
  for(Map.Entry<String,String> e:cats.entrySet()){final String key=e.getKey();
   if(catCol==0){catRow=row();l.addView(catRow);addGap(l,4);}
   String icon=key.equals("Recent Bangladesh")?"🇧🇩 ":key.equals("Recent World")?"🌍 ":key.startsWith("gold:")?"👑 ":"";
   String label=icon+e.getValue()+" ("+num(quizCountFor(key))+")";
   qCatBaseSub.put(key,label);
   Button b=btn(label,key.equals(qCategory));b.setLayoutParams(weight());compactBtn(b,40,11);
   b.setMaxLines(2);b.setEllipsize(TextUtils.TruncateAt.END);
   b.setContentDescription(e.getValue()+", "+num(quizCountFor(key))+t("টি প্রশ্ন"," questions"));
   b.setOnClickListener(v->{if(key.startsWith("gold:")&&!hasTier(Gold.TIER_QUIZ_EXTRA)){
     goldGate(t("Gold Quiz Category: ","Gold quiz category: ")+e.getValue(),e.getValue(),Gold.TIER_QUIZ_EXTRA);return;}
    qCategory=key;refreshQuizSelection();});
   qCatRows.put(key,b);catRow.addView(b);catCol++;
   if(catCol<3){View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(5),1));catRow.addView(g);}
   if(catCol==3)catCol=0;}
  compactLabel(l,t("Mode","Mode"));
  LinearLayout modeRow=row();
  qModeBaseSub.put("normal",t("😊 সাধারণ • ২০ সেকেন্ড","😊 Normal • 20 sec"));
  Button normal=btn(qModeBaseSub.get("normal"),!qHard);normal.setLayoutParams(weight());compactBtn(normal,40,12);
  normal.setOnClickListener(v->{qHard=false;refreshQuizSelection();});
  qModeRows.put("normal",normal);modeRow.addView(normal);
  View mg=new View(this);mg.setLayoutParams(new LinearLayout.LayoutParams(dp(6),1));modeRow.addView(mg);
  qModeBaseSub.put("hard",t("🔥 Hard ⭐ • ১০ সেকেন্ড, দ্বিগুণ Points","🔥 Hard ⭐ • 10 sec, double points"));
  Button hard=btn(qModeBaseSub.get("hard"),qHard);hard.setLayoutParams(weight());compactBtn(hard,40,12);
  hard.setOnClickListener(v->{if(!hasTier(Gold.TIER_QUIZ_HARD)){goldGate("Quiz Hard Mode","Quiz Hard Mode",Gold.TIER_QUIZ_HARD);return;}qHard=true;refreshQuizSelection();});
  qModeRows.put("hard",hard);modeRow.addView(hard);l.addView(modeRow);addGap(l,6);
  qSelectionInfo=tv("",13,hudAccent(),true);qSelectionInfo.setGravity(Gravity.CENTER);qSelectionInfo.setSingleLine(true);
  qSelectionInfo.setEllipsize(TextUtils.TruncateAt.END);l.addView(qSelectionInfo);addGap(l,5);
  Button start=btn(t("▶ Quiz শুরু করুন","▶ Start Quiz"),true);compactBtn(start,48,16);
  start.setOnClickListener(v->startQuiz());l.addView(start);qStartBtns.add(start);
  scaffold(l,"games",true);refreshQuizSelection();}
 void startQuiz(){List<QuizData.Q> pool=new ArrayList<>();
  if(qCategory.startsWith("gold:")){if(!hasTier(Gold.TIER_QUIZ_EXTRA)){goldGate("Gold Quiz","Gold Quiz",Gold.TIER_QUIZ_EXTRA);return;}
   String want=qCategory.substring(5);
   for(QuizData.Q q:QuizBank.gold())if(want.equals("all")||want.equals(q.catEn))pool.add(q);
}
  else for(QuizData.Q q:QuizBank.free())if(qCategory.equals("all")||qCategory.equals(q.catEn))pool.add(q);
  if(pool.isEmpty())pool.addAll(QuizBank.free());
  Collections.shuffle(pool);qRound=new ArrayList<>(pool.subList(0,Math.min(quizQuestionCount(),pool.size())));
  qIdx=0;qScore=0;qCorrect=0;qLife=false;qRecorded=false;qPaused=false;qPartialBase=0;qGen++;showQuizQuestion();playGameSound("start");}
 List<Integer> qOrder=new ArrayList<>();List<Button> qBtns=new ArrayList<>();Button qLifeBtn;TextView quizHeadTv;
 void showQuizQuestion(){stopTimers();screen="quiz";backTo=()->showQuizStart();palette();qAnswered=false;
  qLifeUsedThis=false;qPaused=false;
  qTime=quizHardActive()?10:20;qDeadlineMs=System.currentTimeMillis()+qTime*1000L;
  QuizData.Q q=qRound.get(qIdx);
  qOrder=new ArrayList<>(Arrays.asList(0,1,2,3));Collections.shuffle(qOrder);
  LinearLayout l=col();compactTitle(l,"🧠 Quiz",()->{confirm(t("Quiz ছাড়বেন?","Quit quiz?"),
   qScore>0?t("এ পর্যন্ত পাওয়া Points জমা হয়ে যাবে, রাউন্ড শেষ হবে না।","Points earned so far will be collected; the round will end.")
    :t("এই রাউন্ড ছেড়ে যাবেন?","Leave this round?"),
   ()->{collectPartialPoints();showQuizStart();});}).addView(gameInfoBtn("quiz"));
  LinearLayout quizHud=hudPanel(10,6);
  quizHeadTv=tv(t("প্রশ্ন ","Question ")+num(qIdx+1)+"/"+num(qRound.size())+"  •  "+(bn()?q.catBn:q.catEn)
   +"  •  Score: "+num(qScore)+(quizHardActive()?"  •  🔥 Hard":""),15,hudAccent(),true);
  quizHeadTv.setSingleLine(true);quizHeadTv.setEllipsize(TextUtils.TruncateAt.END);
  quizHeadTv.setGravity(Gravity.CENTER);quizHud.addView(quizHeadTv);addGap(quizHud,4);
  ProgressBar roundBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
  roundBar.setMax(Math.max(1,qRound.size()));roundBar.setProgress(qIdx);
  roundBar.setScaleY(2.2f);
  roundBar.getProgressDrawable().setColorFilter(0xFF38BDF8,PorterDuff.Mode.SRC_IN);
  quizHud.addView(roundBar);addGap(quizHud,5);
  LinearLayout timerRow=row();quizTimerTv=tv("",17,hudText(),true);timerRow.addView(quizTimerTv);
  Button pauseBtn=btn(t("⏸ Pause","⏸ Pause"),false);compactBtn(pauseBtn,36,12.5f);
  pauseBtn.setOnClickListener(v->{if(qAnswered||qPaused)return;qPaused=true;
   qPauseLeftMs=Math.max(0,qDeadlineMs-System.currentTimeMillis());handler.removeCallbacks(quizTick);
   premiumDialog(t("⏸ Quiz থামানো আছে","⏸ Quiz paused"),
    t("প্রশ্ন লুকানো আছে। তৈরি হলে চালিয়ে যান — বাকি সময় থেকেই শুরু হবে।","The question is hidden. Resume when ready — the clock continues where it stopped."),
    new String[]{t("▶ চালিয়ে যান","▶ Resume")},new int[]{0},
    new Runnable[]{()->{qPaused=false;
     qDeadlineMs=System.currentTimeMillis()+qPauseLeftMs;
     handler.removeCallbacks(quizTick);handler.postDelayed(quizTick,250);}},false);});
  timerRow.addView(pauseBtn);
  quizBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);quizBar.setMax(quizHardActive()?10:20);quizBar.setProgress(qTime);quizBar.setScaleY(2.2f);
  quizBar.getProgressDrawable().setColorFilter(ACCENT,PorterDuff.Mode.SRC_IN);
  LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-2,1f);bp.setMargins(dp(12),0,0,0);quizBar.setLayoutParams(bp);timerRow.addView(quizBar);
  quizHud.addView(timerRow);l.addView(quizHud);
  LinearLayout qc=card();qc.setBackground(grad3(0xFF0B3B6E,0xFF155E8A,0xFF3B1D6E,26,2,0xFF38BDF8));qc.setElevation(dp(12));
  qc.setPadding(dp(12),dp(9),dp(12),dp(9));LinearLayout.LayoutParams qcp=new LinearLayout.LayoutParams(-1,-2);qcp.setMargins(0,0,0,dp(7));qc.setLayoutParams(qcp);
  qc.addView(chip(bn()?q.catBn:q.catEn,0xFF38BDF8));addGap(qc,6);
  TextView qText=tv(bn()?q.qBn:q.qEn,18,0xFFFFF8E7,true);qText.setShadowLayer(dp(2),0,dp(1),0x88000000);qText.setMaxLines(6);qText.setEllipsize(TextUtils.TruncateAt.END);qc.addView(qText);l.addView(qc);
  qBtns.clear();String[] opts=bn()?q.bn:q.en;
  String[] letters={"ক","খ","গ","ঘ"};String[] lettersEn={"A","B","C","D"};
  for(int i=0;i<4;i++){final int optIdx=qOrder.get(i);
   Button b=btn((bn()?letters[i]:lettersEn[i])+"   "+opts[optIdx],false);
   b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);b.setPadding(dp(12),dp(6),dp(12),dp(6));b.setMinHeight(dp(46));setTextDp(b,14.5f);b.setMaxLines(3);b.setEllipsize(TextUtils.TruncateAt.END);
   LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,0,0,dp(6));b.setLayoutParams(p);
   b.setOnClickListener(v->answerQuiz(optIdx,b));qBtns.add(b);l.addView(b);}
  qLifeBtn=btn(hintUnlimited("quiz")?t("🆘 50/50 Lifeline ∞ Unlimited","🆘 50/50 Lifeline ∞ Unlimited")
   :hintLabel("quiz",t("🆘 50/50 Lifeline","🆘 50/50 Lifeline")),false);
  qLifeBtn.setEnabled(hintUnlimited("quiz")||hintRemaining("quiz")>0);
  qLifeBtn.setContentDescription(hintUnlimited("quiz")
   ?t("50/50 Lifeline — Premium Unlimited ∞","50/50 lifeline — Premium unlimited")
   :t("50/50 Lifeline — আজ বাকি ","50/50 lifeline — left today ")
     +num(hintRemaining("quiz"))+"/"+num(freeHintLimit("quiz")));
  qLifeBtn.setOnClickListener(v->{if(qAnswered||qPaused||qLifeUsedThis)return;
   List<Button> wrong=new ArrayList<>();
   for(int i=0;i<4;i++)if(qOrder.get(i)!=0&&qBtns.get(i).getVisibility()==View.VISIBLE)wrong.add(qBtns.get(i));
   Collections.shuffle(wrong);
   if(wrong.size()<2)return;
   // Consumed only now that a real clue will be shown.
   if(!tryConsumeHint("quiz","Quiz-এ Premium Unlimited ∞ 50/50 Lifeline (Free-তে দিনে ৫টি)",
      "Premium unlimited 50/50 lifelines (free: 5/day)"))return;
   qLife=true;qLifeUsedThis=true;
   if(wrong.size()>=2){for(int wi=0;wi<2;wi++){final Button wb=wrong.get(wi);
     if(animOn())wb.animate().alpha(0f).scaleX(0.85f).scaleY(0.7f).setDuration(300)
       .withEndAction(()->{wb.setVisibility(View.GONE);wb.setAlpha(1f);
        wb.setScaleX(1f);wb.setScaleY(1f);}).start();
     else wb.setVisibility(View.GONE);}
    // Visual clue only: the two remaining options glow gold in place.
    for(Button b:qBtns)if(b.getVisibility()==View.VISIBLE&&!wrong.subList(0,2).contains(b)){
     b.setBackground(grad3(lightMode()?0xFFFFFFFF:0xFF2A1E05,
      lightMode()?0xFFFFF3C4:0xFF4A3205,lightMode()?0xFFFDE68A:0xFF2A1E05,16,3,0xFFFFD700));
     b.setTextColor(hudText());popPulse(b,1.035f);}}
   qLifeBtn.setEnabled(false);
   qLifeBtn.setText(hintUnlimited("quiz")
    ?t("🆘 50/50 ∞ এই প্রশ্নে হয়েছে (পরের প্রশ্নে আবার)","🆘 50/50 ∞ used here (again next question)")
    :hintLabel("quiz",t("🆘 50/50 Lifeline","🆘 50/50 Lifeline")));
   feedbackEvent("lifeline",true);});
  compactBtn(qLifeBtn,42,13.5f);qLifeBtn.setSingleLine(true);qLifeBtn.setEllipsize(TextUtils.TruncateAt.END);l.addView(qLifeBtn);
  scaffold(l,"games",true);updateQuizTimer();
  handler.removeCallbacks(quizTick);handler.postDelayed(quizTick,250);}
 void updateQuizTimer(){if(quizTimerTv!=null){quizTimerTv.setText("⏱ "+num(Math.max(0,qTime)));
   quizTimerTv.setTextColor(qTime<=5?(lightMode()?0xFFC62828:0xFFFF8A80):hudText());
   if(qTime<=5&&qTime>0)popPulse(quizTimerTv,1.22f);}
  if(quizBar!=null){quizBar.setProgress(Math.max(0,qTime));
   quizBar.getProgressDrawable().setColorFilter(qTime<=5?0xFFEF4444:ACCENT,PorterDuff.Mode.SRC_IN);}}
 void answerQuiz(int optIdx,Button clicked){if(qAnswered)return;qAnswered=true;handler.removeCallbacks(quizTick);
  QuizData.Q q=qRound.get(qIdx);boolean correct=optIdx==0;
  for(int i=0;i<4;i++){Button b=qBtns.get(i);b.setEnabled(false);
   if(qOrder.get(i)==0){b.setBackground(grad3(0xFF6EE7B7,0xFF10B981,0xFF047857,20,3,0xFFFFFFFF));
    b.setTextColor(0xFF052E16);b.setElevation(dp(10));popPulse(b,1.045f);}
   else if(b==clicked){b.setBackground(grad3(0xFFFCA5A5,0xFFF87171,0xFFDC2626,20,3,0xFFFFFFFF));
    b.setTextColor(0xFFFFFFFF);shakeView(b);}
   else b.setAlpha(0.55f);}
  if(correct){int pts=15+Math.max(0,qTime/2);if(quizHardActive())pts*=2;qScore+=pts;qCorrect++;feedbackEvent("correct",true);
   popPulse(quizHeadTv,1.12f);toast(t("✅ সঠিক! +","✅ Correct! +")+num(pts));}
  else{feedbackEvent(optIdx==-1?"timeout":"wrong",false);toast(optIdx==-1?t("⏱ সময় শেষ! সঠিক উত্তর সবুজে দেখানো হয়েছে।","⏱ Time up! Correct answer shown in green.")
   :t("❌ ভুল। সঠিক উত্তর সবুজে দেখানো হয়েছে।","❌ Wrong. Correct answer shown in green."));}
  final int gen=qGen,atIdx=qIdx;
  handler.postDelayed(()->{if(gen!=qGen||!"quiz".equals(screen)||qIdx!=atIdx)return;qIdx++;
   if(qIdx>=qRound.size())finishQuiz();else showQuizQuestion();},1300);}
 void finishQuiz(){clearSavedGame("quiz");qGen++;boolean celebrateWin=qCorrect>0&&(qCorrect*5>=qRound.size()*4||qScore>=sp().getInt("best_quiz",0));
  if(celebrateWin)playGameSound("win");
  if(qCategory.startsWith("gold:")&&qCorrect>0)sp().edit().putBoolean("badge_goldquiz",true).apply();
  screen="quizresult";stopTimers();
  int completionBonus=qCorrect>0?20+(qCorrect==qRound.size()&&qRound.size()>0?30:0):0;
  int earned=0;
  if(!qRecorded){qRecorded=true;sp().edit().putInt("stat_quiz_correct",sp().getInt("stat_quiz_correct",0)+qCorrect).putInt("stat_quiz_perfect",sp().getInt("stat_quiz_perfect",0)+(qRound.size()>=5&&qCorrect==qRound.size()?1:0)).apply();earned=recordGame("quiz",qScore,Math.max(0,qScore+completionBonus-qPartialBase));}
  String msg=t("সঠিক উত্তর: ","Correct: ")+num(qCorrect)+"/"+num(qRound.size())
   +"\nScore: "+num(qScore)+"\n"+t("পেয়েছেন ","Earned ")+num(earned)+t(" Points (শেষ করার বোনাসসহ)"," points (incl. completion bonus)")+"\n"+t("সেরা Score: ","Best score: ")+num(sp().getInt("best_quiz",0))
   +"\n"+t("মোট Points: ","Total points: ")+num(profilePoints())+" (Level "+num(level())+")"
   +(qCorrect*5>=qRound.size()*4?t("\n🌟 অসাধারণ!"," \n🌟 Excellent!"):qCorrect*2>=qRound.size()?t("\n👍 ভালো করেছেন!","\n👍 Well done!"):t("\n💪 আবার চেষ্টা করুন, পারবেন!","\n💪 Try again, you can do it!"));
  if(celebrateWin)celebrate(t("🧠 Quiz শেষ!","🧠 Quiz Finished!"),msg,()->startQuiz());
  else premiumDialog(t("🧠 Quiz শেষ!","🧠 Quiz Finished!"),msg,
   new String[]{t("↻ আবার খেলুন","↻ Play Again"),"Category",t("🏠 হোম","🏠 Home")},
   new int[]{0,1,2},
   new Runnable[]{()->startQuiz(),()->showQuizStart(),()->showHome()},false);}
 // ---------- Car Racing (replaced Fruit Catch in v2.8) ----------
 int raceMode(){return Math.max(0,Math.min(3,rMode));}
 int raceTopKmh(){return RACE_MAX_KMH[raceMode()]+upgradeLevel("engine")*4;}
 int raceKmh(){return Math.round(raceTopKmh()
  *Math.max(0f,Math.min(1f,rSpeedFrac)));}
 String racingInfoText(){return t("🏆 স্কোর: ","🏆 Score: ")+num(rScore)
  +"  •  "+t("সেরা: ","Best: ")+num(Math.max(rScore,sp().getInt("best_racing",0)))
  +"  •  🪙 "+num(rCoins)
  +(rRaceMode?"  •  🏁 "+t("Position ","Pos ")+num(racePosition())+"/"+num(5)
     +"  •  "+num(Math.max(0,RACE_FINISH_M-(int)rDistance))+" m":"")
  +(rCombo>=2&&rElapsedMs<rComboUntilMs?"  •  🔥 COMBO x"+num(rCombo):"")
  +"\n🏁 "+num((int)rDistance)+t(" মিটার"," m")
  +"  •  "+fuelIcon()+" "+num(Math.round(rFuel))+"%"
  +"  •  "+(rThrottle>0?"⚡ ":"")+num(raceKmh())+" km/h";}
 int racingScoreNow(){
  int base=(int)(rDistance/15)+Math.min(rCoins,150)+rOvertaken+rBonusScore/2; // balanced: Coin +1 (cap 150), Overtake +1
  return (int)(base*(1f+rRunMode*0.25f));} // snapshot: mid-run mode change can't inflate score
 // ---- Realistic top-down vehicles (v3.0) ----
 // Drawn with real proportions (car length ~2.05x width), layered
 // shading, glass, wheels in arches, lights, mirrors and soft shadow
 // so they read as actual cars/trucks/motorcycles, not flat shapes.
 void vehShadow(Canvas cv,Paint p,float cx,float cy,float w,float h){
  p.setShader(new RadialGradient(cx,cy+h*0.06f,w*0.72f,
   new int[]{0x88000000,0x00000000},null,Shader.TileMode.CLAMP));
  cv.save();cv.scale(1f,1.9f,cx,cy);cv.drawCircle(cx,cy,w*0.66f,p);cv.restore();
  p.setShader(null);}
 void vehWheel(Canvas cv,Paint p,float cx,float cy,float ww,float wh){
  p.setColor(0xFF0B0F14);
  cv.drawRoundRect(cx-ww/2,cy-wh/2,cx+ww/2,cy+wh/2,ww*0.42f,ww*0.42f,p);
  p.setColor(0xFF1F2937);
  cv.drawRoundRect(cx-ww*0.34f,cy-wh*0.42f,cx+ww*0.34f,cy+wh*0.42f,ww*0.3f,ww*0.3f,p);
  p.setShader(new RadialGradient(cx-ww*0.08f,cy-wh*0.08f,ww*0.42f,
   new int[]{0xFFF3F4F6,0xFF9CA3AF,0xFF4B5563},null,Shader.TileMode.CLAMP));
  cv.drawOval(cx-ww*0.26f,cy-wh*0.26f,cx+ww*0.26f,cy+wh*0.26f,p);p.setShader(null);
  p.setColor(0xFF374151);cv.drawCircle(cx,cy,ww*0.10f,p);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,ww*0.07f));
  p.setColor(0xFF6B7280);
  for(int i=0;i<5;i++){double a=i*Math.PI*2/5;
   cv.drawLine(cx,cy,cx+(float)Math.cos(a)*ww*0.24f,
    cy+(float)Math.sin(a)*wh*0.24f,p);}
  p.setStyle(Paint.Style.FILL);}
 void drawCar(Canvas cv,float cx,float cy,float w,float h,int color,boolean player){drawCar(cv,cx,cy,w,h,color,player,0);}
 void drawCar(Canvas cv,float cx,float cy,float w,float h,int color,boolean player,int variant){
  Paint p=vehPaint;p.reset();p.setFlags(Paint.ANTI_ALIAS_FLAG);
  vehShadow(cv,p,cx+dp(3),cy+dp(4),w,h);
  // wheels tucked in arches (front pair steers visually with tilt via cx)
  float ww=w*0.17f,wh=h*0.155f;
  vehWheel(cv,p,cx-w*0.455f,cy-h*0.315f,ww,wh);
  vehWheel(cv,p,cx+w*0.455f,cy-h*0.315f,ww,wh);
  vehWheel(cv,p,cx-w*0.455f,cy+h*0.315f,ww,wh);
  vehWheel(cv,p,cx+w*0.455f,cy+h*0.315f,ww,wh);
  // body shell: tapered nose, wide fenders, squared tail
  Path body=new Path();
  body.moveTo(cx-w*0.30f,cy-h*0.495f);
  body.quadTo(cx-w*0.47f,cy-h*0.485f,cx-w*0.495f,cy-h*0.36f);
  body.quadTo(cx-w*0.515f,cy-h*0.10f,cx-w*0.50f,cy+h*0.18f);
  body.lineTo(cx-w*0.50f,cy+h*0.42f);
  body.quadTo(cx-w*0.50f,cy+h*0.50f,cx-w*0.38f,cy+h*0.50f);
  body.lineTo(cx+w*0.38f,cy+h*0.50f);
  body.quadTo(cx+w*0.50f,cy+h*0.50f,cx+w*0.50f,cy+h*0.42f);
  body.lineTo(cx+w*0.50f,cy+h*0.18f);
  body.quadTo(cx+w*0.515f,cy-h*0.10f,cx+w*0.495f,cy-h*0.36f);
  body.quadTo(cx+w*0.47f,cy-h*0.485f,cx+w*0.30f,cy-h*0.495f);
  body.quadTo(cx,cy-h*0.52f,cx-w*0.30f,cy-h*0.495f);
  body.close();
  p.setShader(new LinearGradient(cx-w/2,cy,cx+w/2,cy,
   new int[]{shade(color,0.52f),blend(color,0xFFFFFFFF,0.34f),color,
    shade(color,0.78f),shade(color,0.45f)},
   new float[]{0f,0.24f,0.5f,0.78f,1f},Shader.TileMode.CLAMP));
  cv.drawPath(body,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.6f));
  p.setColor(0x66000000);cv.drawPath(body,p);p.setStyle(Paint.Style.FILL);
  // hood with centre creases + front bumper/grille
  p.setShader(new LinearGradient(cx,cy-h*0.50f,cx,cy-h*0.20f,
   new int[]{blend(color,0xFFFFFFFF,0.22f),shade(color,0.88f)},
   null,Shader.TileMode.CLAMP));
  Path hood=new Path();
  hood.moveTo(cx-w*0.36f,cy-h*0.475f);
  hood.quadTo(cx,cy-h*0.50f,cx+w*0.36f,cy-h*0.475f);
  hood.lineTo(cx+w*0.40f,cy-h*0.21f);hood.lineTo(cx-w*0.40f,cy-h*0.21f);
  hood.close();cv.drawPath(hood,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.4f));p.setColor(0x44000000);
  cv.drawLine(cx-w*0.20f,cy-h*0.46f,cx-w*0.24f,cy-h*0.23f,p);
  cv.drawLine(cx+w*0.20f,cy-h*0.46f,cx+w*0.24f,cy-h*0.23f,p);
  p.setStyle(Paint.Style.FILL);
  p.setColor(0xFF111827);
  cv.drawRoundRect(cx-w*0.30f,cy-h*0.50f,cx+w*0.30f,cy-h*0.452f,dp(4),dp(4),p);
  p.setColor(0xFF9CA3AF);
  for(int i=-2;i<=2;i++)cv.drawRect(cx+i*w*0.105f-dp(1),cy-h*0.492f,
   cx+i*w*0.105f+dp(1),cy-h*0.46f,p);
  // headlights (swept, with glow for player)
  for(int sd=-1;sd<=1;sd+=2){
   if(player){p.setColor(0x2EFFF3C4);
    Path beam=new Path();
    beam.moveTo(cx+sd*w*0.30f,cy-h*0.48f);
    beam.lineTo(cx+sd*w*0.66f,cy-h*1.30f);
    beam.lineTo(cx+sd*w*0.10f,cy-h*1.30f);
    beam.close();cv.drawPath(beam,p);}
   p.setShader(new LinearGradient(cx+sd*w*0.18f,cy-h*0.49f,
    cx+sd*w*0.46f,cy-h*0.40f,
    new int[]{0xFFFFFFFF,0xFFFDE68A,0xFFF59E0B},null,Shader.TileMode.CLAMP));
   Path hl=new Path();
   hl.moveTo(cx+sd*w*0.17f,cy-h*0.475f);
   hl.lineTo(cx+sd*w*0.45f,cy-h*0.455f);
   hl.quadTo(cx+sd*w*0.47f,cy-h*0.40f,cx+sd*w*0.38f,cy-h*0.395f);
   hl.lineTo(cx+sd*w*0.19f,cy-h*0.415f);hl.close();
   cv.drawPath(hl,p);p.setShader(null);}
  // glasshouse: windshield, roof, rear window (trapezoids)
  p.setShader(new LinearGradient(cx,cy-h*0.22f,cx,cy-h*0.02f,
   new int[]{0xFFD6F0FF,0xFF5B8DB8,0xFF173A52},null,Shader.TileMode.CLAMP));
  Path ws=new Path();
  ws.moveTo(cx-w*0.40f,cy-h*0.21f);ws.lineTo(cx+w*0.40f,cy-h*0.21f);
  ws.lineTo(cx+w*0.345f,cy-h*0.035f);ws.lineTo(cx-w*0.345f,cy-h*0.035f);
  ws.close();cv.drawPath(ws,p);p.setShader(null);
  p.setShader(new LinearGradient(cx-w*0.35f,cy,cx+w*0.35f,cy,
   new int[]{shade(color,0.62f),blend(color,0xFFFFFFFF,0.28f),
    shade(color,0.58f)},null,Shader.TileMode.CLAMP));
  cv.drawRoundRect(cx-w*0.35f,cy-h*0.035f,cx+w*0.35f,cy+h*0.17f,dp(9),dp(9),p);
  p.setShader(null);
  if(player){p.setColor(0xFFFFD700);
   cv.drawRoundRect(cx-w*0.075f,cy-h*0.035f,cx+w*0.075f,cy+h*0.17f,dp(4),dp(4),p);}
  p.setShader(new LinearGradient(cx,cy+h*0.17f,cx,cy+h*0.31f,
   new int[]{0xFF2C5F82,0xFF10283C},null,Shader.TileMode.CLAMP));
  Path rw=new Path();
  rw.moveTo(cx-w*0.345f,cy+h*0.17f);rw.lineTo(cx+w*0.345f,cy+h*0.17f);
  rw.lineTo(cx+w*0.41f,cy+h*0.305f);rw.lineTo(cx-w*0.41f,cy+h*0.305f);
  rw.close();cv.drawPath(rw,p);p.setShader(null);
  // glass shine streaks
  p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
  p.setStrokeWidth(dp(4.5f));p.setColor(0x77FFFFFF);
  cv.drawLine(cx-w*0.26f,cy-h*0.19f,cx-w*0.06f,cy-h*0.07f,p);
  p.setStrokeWidth(dp(3));p.setColor(0x44FFFFFF);
  cv.drawLine(cx+w*0.08f,cy+h*0.20f,cx+w*0.26f,cy+h*0.28f,p);
  p.setStyle(Paint.Style.FILL);
  // side glass strips, mirrors, door seams + handles
  p.setColor(0xFF173A52);
  cv.drawRoundRect(cx-w*0.455f,cy-h*0.16f,cx-w*0.365f,cy+h*0.15f,dp(5),dp(5),p);
  cv.drawRoundRect(cx+w*0.365f,cy-h*0.16f,cx+w*0.455f,cy+h*0.15f,dp(5),dp(5),p);
  for(int sd=-1;sd<=1;sd+=2){
   p.setColor(shade(color,0.72f));
   cv.drawRoundRect(cx+sd*w*0.50f-(sd<0?w*0.085f:0),cy-h*0.205f,
    cx+sd*w*0.50f+(sd>0?w*0.085f:0),cy-h*0.145f,dp(4),dp(4),p);
   p.setColor(0xFFBFE3F5);
   cv.drawRoundRect(cx+sd*w*0.535f-dp(3),cy-h*0.195f,
    cx+sd*w*0.535f+dp(3),cy-h*0.155f,dp(2),dp(2),p);}
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.4f));p.setColor(0x55000000);
  for(int sd=-1;sd<=1;sd+=2){
   cv.drawLine(cx+sd*w*0.475f,cy-h*0.10f,cx+sd*w*0.475f,cy+h*0.34f,p);
   cv.drawLine(cx+sd*w*0.475f,cy+h*0.06f,cx+sd*w*0.40f,cy+h*0.06f,p);}
  p.setStyle(Paint.Style.FILL);p.setColor(0xFF111827);
  for(int sd=-1;sd<=1;sd+=2){
   cv.drawRoundRect(cx+sd*w*0.455f-dp(5),cy-h*0.015f,
    cx+sd*w*0.455f+dp(5),cy+h*0.012f,dp(2),dp(2),p);
   cv.drawRoundRect(cx+sd*w*0.455f-dp(5),cy+h*0.115f,
    cx+sd*w*0.455f+dp(5),cy+h*0.142f,dp(2),dp(2),p);}
  // trunk, spoiler lip, tail lights, rear bumper + plate
  p.setShader(new LinearGradient(cx,cy+h*0.31f,cx,cy+h*0.50f,
   new int[]{shade(color,0.92f),shade(color,0.60f)},null,Shader.TileMode.CLAMP));
  cv.drawRoundRect(cx-w*0.44f,cy+h*0.31f,cx+w*0.44f,cy+h*0.50f,dp(7),dp(7),p);
  p.setShader(null);
  p.setColor(shade(color,0.50f));
  cv.drawRoundRect(cx-w*0.50f,cy+h*0.435f,cx+w*0.50f,cy+h*0.50f,dp(6),dp(6),p);
  p.setShader(new LinearGradient(cx-w*0.45f,cy,cx+w*0.45f,cy,
   new int[]{0xFF7F1D1D,0xFFEF4444,0xFF991B1B},null,Shader.TileMode.CLAMP));
  cv.drawRoundRect(cx-w*0.45f,cy+h*0.395f,cx-w*0.14f,cy+h*0.435f,dp(4),dp(4),p);
  cv.drawRoundRect(cx+w*0.14f,cy+h*0.395f,cx+w*0.45f,cy+h*0.435f,dp(4),dp(4),p);
  p.setShader(null);p.setColor(0xFFF8FAFC);
  cv.drawRoundRect(cx-w*0.13f,cy+h*0.40f,cx+w*0.13f,cy+h*0.455f,dp(2),dp(2),p);
  p.setColor(0xFF111827);p.setTextAlign(Paint.Align.CENTER);
  p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(7));
  cv.drawText(player?"MASH":"BD",cx,cy+h*0.442f,p);
  p.setTypeface(Typeface.DEFAULT);
  // variant identity: 1 hatchback (rear spoiler), 2 SUV (roof rails), 3 pickup (open bed)
  if(variant==1){p.setColor(shade(color,0.45f));
   cv.drawRoundRect(cx-w*0.48f,cy+h*0.36f,cx+w*0.48f,cy+h*0.42f,dp(4),dp(4),p);}
  else if(variant==2){p.setColor(0xFF1F2937);
   cv.drawRoundRect(cx-w*0.38f,cy-h*0.04f,cx-w*0.30f,cy+h*0.20f,dp(3),dp(3),p);
   cv.drawRoundRect(cx+w*0.30f,cy-h*0.04f,cx+w*0.38f,cy+h*0.20f,dp(3),dp(3),p);
   p.setColor(0x33FFFFFF);
   cv.drawRoundRect(cx-w*0.28f,cy-h*0.01f,cx+w*0.28f,cy+h*0.05f,dp(4),dp(4),p);}
  else if(variant==3){p.setColor(0xFF111827);
   cv.drawRoundRect(cx-w*0.42f,cy+h*0.24f,cx+w*0.42f,cy+h*0.46f,dp(5),dp(5),p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(0xFF4B5563);
   for(int i=1;i<4;i++)cv.drawLine(cx-w*0.42f,cy+h*(0.24f+i*0.055f),
    cx+w*0.42f,cy+h*(0.24f+i*0.055f),p);
   p.setStyle(Paint.Style.FILL);}
  // body highlight sweep
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(3));p.setColor(0x33FFFFFF);
  cv.drawLine(cx-w*0.30f,cy-h*0.44f,cx-w*0.34f,cy+h*0.30f,p);
  p.setStyle(Paint.Style.FILL);}
 void drawTruck(Canvas cv,float cx,float cy,float w,float h,int color){
  Paint p=vehPaint;p.reset();p.setFlags(Paint.ANTI_ALIAS_FLAG);
  vehShadow(cv,p,cx+dp(3),cy+dp(4),w,h);
  float ww=w*0.15f,wh=h*0.10f;
  vehWheel(cv,p,cx-w*0.46f,cy-h*0.36f,ww,wh);
  vehWheel(cv,p,cx+w*0.46f,cy-h*0.36f,ww,wh);
  for(float wy:new float[]{0.24f,0.38f}){
   vehWheel(cv,p,cx-w*0.46f,cy+wy*h,ww,wh);
   vehWheel(cv,p,cx+w*0.46f,cy+wy*h,ww,wh);}
  // container box: ribbed panels, roof rails, rear doors
  p.setShader(new LinearGradient(cx-w/2,cy,cx+w/2,cy,
   new int[]{0xFFCBD5E1,0xFFF8FAFC,0xFFE2E8F0,0xFF94A3B8},
   new float[]{0f,0.3f,0.7f,1f},Shader.TileMode.CLAMP));
  cv.drawRoundRect(cx-w*0.50f,cy-h*0.10f,cx+w*0.50f,cy+h*0.50f,dp(5),dp(5),p);
  p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(0xFF64748B);
  cv.drawRoundRect(cx-w*0.50f,cy-h*0.10f,cx+w*0.50f,cy+h*0.50f,dp(5),dp(5),p);
  p.setStrokeWidth(dp(1.5f));p.setColor(0x8894A3B8);
  for(int i=1;i<7;i++){float y=cy-h*0.10f+i*h*0.085f;
   cv.drawLine(cx-w*0.48f,y,cx+w*0.48f,y,p);}
  cv.drawLine(cx,cy-h*0.08f,cx,cy+h*0.48f,p);
  p.setStyle(Paint.Style.FILL);
  p.setColor(color);cv.drawRect(cx-w*0.50f,cy+h*0.13f,cx+w*0.50f,cy+h*0.20f,p);
  p.setColor(0xFFFFFFFF);p.setTextAlign(Paint.Align.CENTER);
  p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(9));
  cv.drawText("CARGO",cx,cy+h*0.183f,p);p.setTypeface(Typeface.DEFAULT);
  p.setColor(0xFFEF4444);
  cv.drawRoundRect(cx-w*0.47f,cy+h*0.44f,cx-w*0.28f,cy+h*0.485f,dp(3),dp(3),p);
  cv.drawRoundRect(cx+w*0.28f,cy+h*0.44f,cx+w*0.47f,cy+h*0.485f,dp(3),dp(3),p);
  p.setColor(0xFF111827);
  cv.drawRect(cx-w*0.50f,cy+h*0.485f,cx+w*0.50f,cy+h*0.51f,p);
  // cab: sloped nose, big windshield, grille, mirrors, bumper
  Path cab=new Path();
  cab.moveTo(cx-w*0.34f,cy-h*0.50f);
  cab.quadTo(cx-w*0.48f,cy-h*0.49f,cx-w*0.49f,cy-h*0.38f);
  cab.lineTo(cx-w*0.49f,cy-h*0.10f);cab.lineTo(cx+w*0.49f,cy-h*0.10f);
  cab.lineTo(cx+w*0.49f,cy-h*0.38f);
  cab.quadTo(cx+w*0.48f,cy-h*0.49f,cx+w*0.34f,cy-h*0.50f);
  cab.quadTo(cx,cy-h*0.515f,cx-w*0.34f,cy-h*0.50f);cab.close();
  p.setShader(new LinearGradient(cx-w/2,cy,cx+w/2,cy,
   new int[]{shade(color,0.52f),blend(color,0xFFFFFFFF,0.32f),color,
    shade(color,0.48f)},new float[]{0f,0.28f,0.62f,1f},
   Shader.TileMode.CLAMP));
  cv.drawPath(cab,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.6f));p.setColor(0x66000000);
  cv.drawPath(cab,p);p.setStyle(Paint.Style.FILL);
  p.setShader(new LinearGradient(cx,cy-h*0.45f,cx,cy-h*0.25f,
   new int[]{0xFFD6F0FF,0xFF5B8DB8,0xFF173A52},null,Shader.TileMode.CLAMP));
  Path ws=new Path();
  ws.moveTo(cx-w*0.42f,cy-h*0.44f);ws.lineTo(cx+w*0.42f,cy-h*0.44f);
  ws.lineTo(cx+w*0.40f,cy-h*0.26f);ws.lineTo(cx-w*0.40f,cy-h*0.26f);
  ws.close();cv.drawPath(ws,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(4));p.setColor(0x66FFFFFF);
  cv.drawLine(cx-w*0.28f,cy-h*0.42f,cx-w*0.08f,cy-h*0.29f,p);
  p.setStyle(Paint.Style.FILL);
  p.setColor(0xFF173A52);
  cv.drawRoundRect(cx-w*0.475f,cy-h*0.24f,cx-w*0.40f,cy-h*0.12f,dp(4),dp(4),p);
  cv.drawRoundRect(cx+w*0.40f,cy-h*0.24f,cx+w*0.475f,cy-h*0.12f,dp(4),dp(4),p);
  for(int sd=-1;sd<=1;sd+=2){p.setColor(shade(color,0.7f));
   cv.drawRoundRect(cx+sd*w*0.50f-(sd<0?w*0.075f:0),cy-h*0.42f,
    cx+sd*w*0.50f+(sd>0?w*0.075f:0),cy-h*0.33f,dp(4),dp(4),p);}
  p.setColor(0xFF111827);
  cv.drawRoundRect(cx-w*0.34f,cy-h*0.505f,cx+w*0.34f,cy-h*0.455f,dp(4),dp(4),p);
  p.setColor(0xFF9CA3AF);
  for(int i=-3;i<=3;i++)cv.drawRect(cx+i*w*0.085f-dp(1),cy-h*0.498f,
   cx+i*w*0.085f+dp(1),cy-h*0.462f,p);
  for(int sd=-1;sd<=1;sd+=2){
   p.setShader(new RadialGradient(cx+sd*w*0.40f,cy-h*0.465f,dp(9),
    new int[]{0xFFFFFFFF,0xFFFDE68A,0xFFF59E0B},null,Shader.TileMode.CLAMP));
   cv.drawCircle(cx+sd*w*0.40f,cy-h*0.465f,dp(6.5f),p);p.setShader(null);}
  p.setColor(shade(color,0.55f));
  cv.drawRoundRect(cx-w*0.49f,cy-h*0.16f,cx+w*0.49f,cy-h*0.10f,dp(4),dp(4),p);}
 void drawMotorcycle(Canvas cv,float cx,float cy,float w,float h,int color){
  Paint p=vehPaint;p.reset();p.setFlags(Paint.ANTI_ALIAS_FLAG);
  vehShadow(cv,p,cx+dp(2),cy+dp(3),w,h);
  // tyres with tread + disc
  for(float wy:new float[]{-0.40f,0.40f}){
   p.setColor(0xFF0B0F14);
   cv.drawRoundRect(cx-w*0.13f,cy+wy*h-h*0.13f,cx+w*0.13f,cy+wy*h+h*0.13f,
    w*0.12f,w*0.12f,p);
   p.setColor(0xFF9CA3AF);cv.drawCircle(cx,cy+wy*h,w*0.075f,p);
   p.setColor(0xFF374151);cv.drawCircle(cx,cy+wy*h,w*0.04f,p);}
  // front forks + fairing nose
  p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
  p.setStrokeWidth(dp(3.5f));p.setColor(0xFF6B7280);
  cv.drawLine(cx-w*0.10f,cy-h*0.40f,cx-w*0.16f,cy-h*0.18f,p);
  cv.drawLine(cx+w*0.10f,cy-h*0.40f,cx+w*0.16f,cy-h*0.18f,p);
  p.setStyle(Paint.Style.FILL);
  Path fair=new Path();
  fair.moveTo(cx,cy-h*0.50f);
  fair.quadTo(cx+w*0.36f,cy-h*0.42f,cx+w*0.34f,cy-h*0.22f);
  fair.lineTo(cx+w*0.24f,cy-h*0.02f);
  fair.quadTo(cx,cy+h*0.05f,cx-w*0.24f,cy-h*0.02f);
  fair.lineTo(cx-w*0.34f,cy-h*0.22f);
  fair.quadTo(cx-w*0.36f,cy-h*0.42f,cx,cy-h*0.50f);fair.close();
  p.setShader(new LinearGradient(cx-w/2,cy,cx+w/2,cy,
   new int[]{shade(color,0.5f),blend(color,0xFFFFFFFF,0.36f),color,
    shade(color,0.46f)},new float[]{0f,0.3f,0.62f,1f},
   Shader.TileMode.CLAMP));
  cv.drawPath(fair,p);p.setShader(null);
  // windscreen + headlight
  p.setShader(new LinearGradient(cx,cy-h*0.46f,cx,cy-h*0.28f,
   new int[]{0xFFD6F0FF,0xFF2C5F82},null,Shader.TileMode.CLAMP));
  Path scr=new Path();
  scr.moveTo(cx-w*0.20f,cy-h*0.44f);scr.lineTo(cx+w*0.20f,cy-h*0.44f);
  scr.lineTo(cx+w*0.24f,cy-h*0.29f);scr.lineTo(cx-w*0.24f,cy-h*0.29f);
  scr.close();cv.drawPath(scr,p);p.setShader(null);
  p.setShader(new RadialGradient(cx,cy-h*0.475f,dp(9),
   new int[]{0xFFFFFFFF,0xFFFDE68A,0xFFF59E0B},null,Shader.TileMode.CLAMP));
  cv.drawOval(cx-w*0.15f,cy-h*0.50f,cx+w*0.15f,cy-h*0.445f,p);p.setShader(null);
  // handlebar, mirrors, tank, seat, tail, exhaust
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(4));p.setColor(0xFF1F2937);
  cv.drawLine(cx-w*0.46f,cy-h*0.26f,cx+w*0.46f,cy-h*0.26f,p);
  p.setStrokeWidth(dp(2.5f));
  cv.drawLine(cx-w*0.40f,cy-h*0.26f,cx-w*0.48f,cy-h*0.33f,p);
  cv.drawLine(cx+w*0.40f,cy-h*0.26f,cx+w*0.48f,cy-h*0.33f,p);
  p.setStyle(Paint.Style.FILL);p.setColor(0xFF111827);
  cv.drawOval(cx-w*0.56f,cy-h*0.365f,cx-w*0.40f,cy-h*0.30f,p);
  cv.drawOval(cx+w*0.40f,cy-h*0.365f,cx+w*0.56f,cy-h*0.30f,p);
  p.setColor(0xFFBFE3F5);
  cv.drawOval(cx-w*0.53f,cy-h*0.35f,cx-w*0.43f,cy-h*0.315f,p);
  cv.drawOval(cx+w*0.43f,cy-h*0.35f,cx+w*0.53f,cy-h*0.315f,p);
  p.setShader(new LinearGradient(cx-w*0.3f,cy,cx+w*0.3f,cy,
   new int[]{shade(color,0.55f),blend(color,0xFFFFFFFF,0.3f),
    shade(color,0.5f)},null,Shader.TileMode.CLAMP));
  cv.drawRoundRect(cx-w*0.30f,cy-h*0.16f,cx+w*0.30f,cy+h*0.10f,dp(10),dp(10),p);
  p.setShader(null);p.setColor(0xFF111827);
  cv.drawRoundRect(cx-w*0.24f,cy+h*0.08f,cx+w*0.24f,cy+h*0.34f,dp(8),dp(8),p);
  p.setShader(new LinearGradient(cx,cy+h*0.32f,cx,cy+h*0.50f,
   new int[]{color,shade(color,0.5f)},null,Shader.TileMode.CLAMP));
  Path tail=new Path();
  tail.moveTo(cx-w*0.24f,cy+h*0.32f);tail.lineTo(cx+w*0.24f,cy+h*0.32f);
  tail.lineTo(cx+w*0.10f,cy+h*0.50f);tail.lineTo(cx-w*0.10f,cy+h*0.50f);
  tail.close();cv.drawPath(tail,p);p.setShader(null);
  p.setColor(0xFFEF4444);
  cv.drawRoundRect(cx-w*0.11f,cy+h*0.44f,cx+w*0.11f,cy+h*0.485f,dp(3),dp(3),p);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(5));p.setColor(0xFF9CA3AF);
  cv.drawLine(cx+w*0.20f,cy+h*0.16f,cx+w*0.30f,cy+h*0.42f,p);
  p.setStyle(Paint.Style.FILL);
  // rider: boots/legs, jacket torso leaning forward, arms, helmet+visor
  p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
  p.setStrokeWidth(dp(8));p.setColor(0xFF1E3A5F);
  cv.drawLine(cx-w*0.12f,cy+h*0.04f,cx-w*0.34f,cy+h*0.26f,p);
  cv.drawLine(cx+w*0.12f,cy+h*0.04f,cx+w*0.34f,cy+h*0.26f,p);
  p.setStrokeWidth(dp(6));p.setColor(0xFF111827);
  cv.drawLine(cx-w*0.34f,cy+h*0.26f,cx-w*0.38f,cy+h*0.34f,p);
  cv.drawLine(cx+w*0.34f,cy+h*0.26f,cx+w*0.38f,cy+h*0.34f,p);
  p.setStrokeWidth(dp(7));p.setColor(shade(color,0.72f));
  cv.drawLine(cx-w*0.20f,cy-h*0.14f,cx-w*0.44f,cy-h*0.26f,p);
  cv.drawLine(cx+w*0.20f,cy-h*0.14f,cx+w*0.44f,cy-h*0.26f,p);
  p.setStyle(Paint.Style.FILL);
  p.setShader(new LinearGradient(cx,cy-h*0.22f,cx,cy+h*0.14f,
   new int[]{blend(color,0xFFFFFFFF,0.28f),shade(color,0.66f)},
   null,Shader.TileMode.CLAMP));
  cv.drawRoundRect(cx-w*0.30f,cy-h*0.22f,cx+w*0.30f,cy+h*0.14f,dp(13),dp(13),p);
  p.setShader(null);p.setColor(0xFFFFFFFF);
  cv.drawRect(cx-w*0.30f,cy-h*0.02f,cx+w*0.30f,cy+h*0.025f,p);
  p.setShader(new RadialGradient(cx-dp(5),cy-h*0.36f,dp(22),
   new int[]{blend(color,0xFFFFFFFF,0.6f),color,shade(color,0.45f)},
   null,Shader.TileMode.CLAMP));
  cv.drawCircle(cx,cy-h*0.30f,w*0.30f,p);p.setShader(null);
  p.setShader(new LinearGradient(cx,cy-h*0.40f,cx,cy-h*0.30f,
   new int[]{0xFFD6F0FF,0xFF10283C},null,Shader.TileMode.CLAMP));
  cv.drawRoundRect(cx-w*0.26f,cy-h*0.395f,cx+w*0.26f,cy-h*0.315f,dp(6),dp(6),p);
  p.setShader(null);p.setColor(0x66FFFFFF);
  cv.drawRoundRect(cx-w*0.20f,cy-h*0.385f,cx-w*0.02f,cy-h*0.345f,dp(3),dp(3),p);}
 // ===== v4.1 perspective highway (visualization-style interface) =====
 // Logical gameplay coordinates are unchanged (5 lanes, x 0..1,
 // player y=0.84); only the projection changed: horizon, converging
 // road, rear-view cars that grow as they approach, sky/city/coast.
 float perspT(float y){return (y+0.20f)/1.04f;} // 1 at player, <0 beyond horizon
 float signedPow(float t,double e){
  return (float)(Math.signum(t)*Math.pow(Math.abs(t),e));}
 float perspY(float y,float H){float t=perspT(y);
  float horizon=H*(rCamHigh?0.27f:0.335f);
  return horizon+(H*0.675f-horizon)*signedPow(t,1.75);}
 float roadWAt(float y,float W){float t=Math.max(0f,Math.min(1.25f,perspT(y)));
  // Capped so edge-lane centres + vehicle half-width stay on the
  // road and on screen (motorcycle/player half-off-road fix, v4.9)
  return W*(0.16f+0.86f*(float)Math.pow(t,1.45));}
 float perspX(float x,float y,float W){
  return W/2f+(x-0.5f)*roadWAt(y,W);}
 float perspScale(float y){float t=Math.min(1.3f,perspT(y));
  // continuous through the horizon: far cars shrink smoothly
  // instead of clamping to one size and popping in (v4.8)
  return Math.max(0.012f,0.02f+0.98f*signedPow(t,1.6));} // ~0 at horizon: no pop-in
 // v4.4 roadside scenery: varied, non-repetitive, easy on the eyes.
 // Each road segment gets a stable pseudo-random identity (hash of
 // its segment number + side), so what passes is a changing mix —
 // round/pine/palm/broad trees, bush, flowers, house, rock, lamp,
 // signpost, or empty breathing room — never the same tree/lamp
 // pattern repeating. Colours are muted/desaturated and sizes vary.
 void drawRoadsideItem(Canvas cv,Paint p,float gx,float sy,float sc,int sd,long seg){
  long hsh=seg*2654435761L^(sd>0?0x9E3779B9L:0x85EBCA6BL);
  hsh^=hsh>>>13;hsh*=0x5BD1E995L;hsh^=hsh>>>15;
  int kind=(int)((hsh>>>8)%12);
  float jitter=0.82f+((hsh>>>20)%40)/100f;      // 0.82..1.21 size variety
  float out=dp(26+((hsh>>>28)%30))*sc;          // varied distance from road
  float x=gx+sd*out;
  int[] greens=seasonalKind()==1?SCENERY_GREENS_WINTER:SCENERY_GREENS;
  int green=greens[(int)((hsh>>>34)%greens.length)];
  p.setStyle(Paint.Style.FILL);
  // soft ground shadow
  p.setColor(0x26000000);
  cv.drawOval(x-dp(20)*sc*jitter,sy-dp(4)*sc,x+dp(20)*sc*jitter,sy+dp(3)*sc,p);
  if(sc>0.35f){ // grass tufts + tiny flowers ground every item
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
   p.setStrokeWidth(Math.max(1f,dp(1.6f)*sc));p.setColor(green);
   for(int gi=-2;gi<=2;gi++){float gx2=x+gi*dp(9)*sc;
    cv.drawLine(gx2,sy,gx2-dp(3)*sc,sy-dp(9)*sc,p);
    cv.drawLine(gx2,sy,gx2+dp(3)*sc,sy-dp(11)*sc,p);}
   p.setStyle(Paint.Style.FILL);
   if((hsh&3)!=0){p.setColor((hsh&1)==0?0xFFF2D38A:0xFFE8B4C8);
    cv.drawCircle(x-dp(14)*sc,sy-dp(5)*sc,Math.max(1.2f,dp(2.4f)*sc),p);
    cv.drawCircle(x+dp(16)*sc,sy-dp(4)*sc,Math.max(1.2f,dp(2.2f)*sc),p);}}
  switch(kind){
   case 0: case 1: { // round tree, seasonal canopy
    int sk2=seasonalKind();
    p.setColor(0xFF6B4A2F);
    cv.drawRect(x-dp(3)*sc,sy-dp(24)*sc*jitter,x+dp(3)*sc,sy,p);
    p.setColor(sk2==0?0xFFD97706:green); // autumn orange
    cv.drawCircle(x,sy-dp(38)*sc*jitter,dp(23)*sc*jitter,p);
    cv.drawCircle(x-dp(15)*sc,sy-dp(28)*sc*jitter,dp(16)*sc*jitter,p);
    cv.drawCircle(x+dp(15)*sc,sy-dp(30)*sc*jitter,dp(17)*sc*jitter,p);
    p.setColor(0x33FFFFFF);
    cv.drawCircle(x-dp(8)*sc,sy-dp(46)*sc*jitter,dp(11)*sc*jitter,p);
    if(sk2==1){p.setColor(0xF2FFFFFF); // winter snow cap
     cv.drawOval(x-dp(20)*sc,sy-dp(62)*sc*jitter,x+dp(20)*sc,sy-dp(46)*sc*jitter,p);}
    else if(sk2==2){p.setColor(0xFFF59E0B); // summer mangoes
     for(int fi=0;fi<5;fi++)cv.drawCircle(
      x+(((hsh>>>(fi*4+3))%34)-17)*sc,
      sy-dp(26+((hsh>>>(fi*3+7))%24))*sc,Math.max(1.4f,dp(3)*sc),p);}
    else if(sk2==3){p.setColor(0x660EA5E9); // monsoon drip ring
     cv.drawOval(x-dp(24)*sc,sy-dp(4)*sc,x+dp(24)*sc,sy+dp(3)*sc,p);}
    break;}
   case 2: { // pine tree
    p.setColor(0xFF5D4037);
    cv.drawRect(x-dp(2.5f)*sc,sy-dp(14)*sc,x+dp(2.5f)*sc,sy,p);
    p.setColor(green);
    for(int i=0;i<3;i++){float wdt=dp(24-i*6)*sc*jitter;
     float top=sy-dp(58-i*16)*sc*jitter,bot=sy-dp(14+i*14)*sc*jitter;
     Path tri=new Path();tri.moveTo(x-wdt,bot);tri.lineTo(x,top);
     tri.lineTo(x+wdt,bot);tri.close();cv.drawPath(tri,p);}
    break;}
   case 3: { // palm tree (coastal highway)
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setStrokeWidth(Math.max(2f,dp(5)*sc));p.setColor(0xFF8A6D4B);
    float topX=x+sd*dp(10)*sc,topY=sy-dp(56)*sc*jitter;
    cv.drawLine(x,sy,topX,topY,p);
    p.setStrokeWidth(Math.max(1.6f,dp(3.5f)*sc));p.setColor(green);
    for(int i=0;i<6;i++){double a=Math.PI*(0.08+i*0.17);
     cv.drawLine(topX,topY,
      topX+(float)Math.cos(a)*dp(30)*sc*jitter,
      topY-(float)Math.sin(a)*dp(16)*sc*jitter+dp(8)*sc,p);}
    p.setStyle(Paint.Style.FILL);p.setColor(0xFF6B4A2F);
    cv.drawCircle(topX-dp(4)*sc,topY+dp(3)*sc,dp(4)*sc,p);
    cv.drawCircle(topX+dp(4)*sc,topY+dp(3)*sc,dp(4)*sc,p);
    break;}
   case 4: { // bush with soft flowers
    p.setColor(green);
    cv.drawCircle(x-dp(13)*sc,sy-dp(12)*sc,dp(14)*sc*jitter,p);
    cv.drawCircle(x+dp(12)*sc,sy-dp(11)*sc,dp(13)*sc*jitter,p);
    cv.drawCircle(x,sy-dp(18)*sc,dp(15)*sc*jitter,p);
    int[] fl={0xFFE8B4C8,0xFFF2D38A,0xFFC9B8E8,0xFFF5F0E6};
    for(int i=0;i<6;i++){p.setColor(fl[(int)((hsh>>>i*3)%fl.length)]);
     cv.drawCircle(x+(((hsh>>>(i*4+6))%36)-18)*sc,
      sy-dp(8+((hsh>>>(i*5+10))%20))*sc,Math.max(1.2f,dp(2.6f)*sc),p);}
    break;}
   case 5: { // small house, varied wall/roof colours
    int[] walls={0xFFE8DCC8,0xFFD9C6B0,0xFFC8D4D8,0xFFE3CFC0};
    int[] roofs={0xFF9A5B4F,0xFF6B7A8A,0xFF7A6A53,0xFF5F7161};
    float hw=dp(30)*sc*jitter,hh=dp(26)*sc*jitter;
    p.setColor(walls[(int)((hsh>>>40)%walls.length)]);
    cv.drawRect(x-hw,sy-hh,x+hw,sy,p);
    p.setColor(roofs[(int)((hsh>>>44)%roofs.length)]);
    Path roof=new Path();roof.moveTo(x-hw-dp(5)*sc,sy-hh);
    roof.lineTo(x,sy-hh-dp(18)*sc*jitter);
    roof.lineTo(x+hw+dp(5)*sc,sy-hh);roof.close();cv.drawPath(roof,p);
    p.setColor(0xFF8A6D4B); // chimney + garden path
    cv.drawRect(x+hw*0.45f,sy-hh-dp(20)*sc,x+hw*0.68f,sy-hh-dp(6)*sc,p);
    p.setColor(0xFFD6C7A8);
    cv.drawOval(x-dp(9)*sc,sy-dp(3)*sc,x+dp(9)*sc,sy+dp(5)*sc,p);
    p.setColor(0xFF5D4A36);
    cv.drawRect(x-dp(5)*sc,sy-dp(15)*sc,x+dp(5)*sc,sy,p);
    if(seasonalKind()==1){p.setColor(0xF2FFFFFF);
     cv.drawOval(x-hw-dp(6)*sc,sy-hh-dp(20)*sc,x+hw+dp(6)*sc,sy-hh-dp(8)*sc,p);}
    for(int wi=0;wi<4;wi++){float wx=x-hw+dp(5+wi*13)*sc;
     p.setColor(((hsh>>>(wi*3+2))%3)==0?0xFF334155:0xCCF2D38A);
     cv.drawRect(wx,sy-hh+dp(6)*sc,wx+dp(8)*sc,sy-hh+dp(15)*sc,p);
     p.setColor(0xFF5D4A36);
     cv.drawRect(wx+dp(3.5f)*sc,sy-hh+dp(6)*sc,wx+dp(4.5f)*sc,sy-hh+dp(15)*sc,p);}
    break;}
   case 6: { // rocks
    p.setColor(0xFF8A9299);
    cv.drawOval(x-dp(20)*sc*jitter,sy-dp(15)*sc*jitter,x+dp(4)*sc,sy,p);
    p.setColor(0xFF767F87);
    cv.drawOval(x-dp(2)*sc,sy-dp(20)*sc*jitter,x+dp(20)*sc*jitter,sy,p);
    p.setColor(0x33FFFFFF);
    cv.drawOval(x-dp(14)*sc,sy-dp(14)*sc,x-dp(2)*sc,sy-dp(7)*sc,p);
    break;}
   case 7: { // lamp post (occasional, soft glow)
    p.setColor(0xFF55606B);
    cv.drawRect(x-dp(1.5f)*sc,sy-dp(62)*sc,x+dp(1.5f)*sc,sy,p);
    cv.drawRect(Math.min(x,x-sd*dp(19)*sc),sy-dp(62)*sc,
     Math.max(x,x-sd*dp(19)*sc),sy-dp(58)*sc,p);
    p.setColor(0x33F2D38A);
    cv.drawCircle(x-sd*dp(19)*sc,sy-dp(56)*sc,dp(10)*sc,p);
    p.setColor(0xFFF2D38A);
    cv.drawCircle(x-sd*dp(19)*sc,sy-dp(56)*sc,Math.max(1.5f,dp(3.5f)*sc),p);
    break;}
   case 8: { // small direction signpost
    p.setColor(0xFF6B7280);
    cv.drawRect(x-dp(1.5f)*sc,sy-dp(34)*sc,x+dp(1.5f)*sc,sy,p);
    p.setColor(0xFF3E6B5A);
    cv.drawRoundRect(x-dp(17)*sc,sy-dp(46)*sc,x+dp(17)*sc,sy-dp(32)*sc,
     dp(3)*sc,dp(3)*sc,p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,dp(1.5f)*sc));
    p.setColor(0xCCFFFFFF);
    cv.drawRoundRect(x-dp(17)*sc,sy-dp(46)*sc,x+dp(17)*sc,sy-dp(32)*sc,
     dp(3)*sc,dp(3)*sc,p);
    p.setStyle(Paint.Style.FILL);
    if(sc>0.45f){ // real place + shrinking distance sign
     String[] places={"Dhaka","Chattogram","Cox's Bazar"};
     int[] base={120,240,390};
     int pi=(int)Math.floorMod(seg,3);
     int kmLeft=Math.max(1,base[pi]-(int)(rDistance/1000)%base[pi]);
     p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
     p.setTextSize(Math.max(dp(6),dp(9)*sc));p.setColor(0xFFFFFFFF);
     cv.drawText(places[pi],x,sy-dp(40)*sc,p);
     cv.drawText(kmLeft+" km",x,sy-dp(31)*sc,p);
     p.setTypeface(Typeface.DEFAULT);}
    else{p.setColor(0xE6FFFFFF);
     cv.drawRect(x-dp(11)*sc,sy-dp(41)*sc,x+dp(8)*sc,sy-dp(38)*sc,p);}
    break;}
   case 9: { // flower patch, no tall object
    int[] fl={0xFFE8B4C8,0xFFF2D38A,0xFFC9B8E8};
    p.setColor(green);
    cv.drawOval(x-dp(24)*sc,sy-dp(8)*sc,x+dp(24)*sc,sy+dp(2)*sc,p);
    for(int i=0;i<8;i++){p.setColor(fl[i%fl.length]);
     cv.drawCircle(x+(((hsh>>>(i*4+8))%42)-21)*sc,
      sy-dp(3+((hsh>>>(i*3+12))%9))*sc,Math.max(1.2f,dp(2.8f)*sc),p);}
    break;}
   case 10: { // roadside animal DRAWN (no emoji), season/map colours
    int season=seasonalKind();
    float hop=animOn()?Math.abs((float)Math.sin(System.currentTimeMillis()/420.0+seg))*dp(3)*sc:0;
    float aw=dp(30)*sc*jitter,ah=dp(20)*sc*jitter,ay=sy-hop;
    int kindA=(int)((hsh>>>16)%4);
    int[] bodyCols=season==1?new int[]{0xFFF8FAFC,0xFFB45309,0xFF92400E,0xFF78350F}
     :season==3?new int[]{0xFF22C55E,0xFFF8FAFC,0xFF65A30D,0xFFEA580C}
     :new int[]{0xFFF8FAFC,0xFF92400E,0xFF374151,0xFFF59E0B};
    p.setColor(0x33000000);cv.drawOval(x-aw*0.7f,sy-dp(3)*sc,x+aw*0.7f,sy+dp(3)*sc,p);
    if(kindA==3){ // bird: body, wing, beak, tail, legs
     p.setColor(bodyCols[3]);cv.drawOval(x-aw*0.55f,ay-ah*0.95f,x+aw*0.45f,ay-ah*0.15f,p);
     p.setColor(0xFF0EA5E9);cv.drawOval(x-aw*0.35f,ay-ah*0.85f,x+aw*0.25f,ay-ah*0.30f,p);
     p.setColor(bodyCols[3]);cv.drawCircle(x+aw*0.48f,ay-ah*0.95f,aw*0.24f,p);
     p.setColor(0xFFF59E0B);Path bk=new Path();bk.moveTo(x+aw*0.68f,ay-ah*1.0f);
     bk.lineTo(x+aw*0.95f,ay-ah*0.88f);bk.lineTo(x+aw*0.68f,ay-ah*0.80f);bk.close();cv.drawPath(bk,p);
     p.setColor(0xFF111827);cv.drawCircle(x+aw*0.52f,ay-ah*1.02f,Math.max(1.2f,aw*0.05f),p);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.4f,dp(2)*sc));
     p.setColor(0xFF92400E);
     cv.drawLine(x-aw*0.1f,ay-ah*0.15f,x-aw*0.1f,ay,p);
     cv.drawLine(x+aw*0.18f,ay-ah*0.15f,x+aw*0.18f,ay,p);p.setStyle(Paint.Style.FILL);
    }else{ // quadruped: body, head, ears/horns, legs, tail, spots
     p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
     p.setStrokeWidth(Math.max(2f,dp(4)*sc));p.setColor(0xFF4B2E1F);
     for(int lg=-1;lg<=1;lg+=2){cv.drawLine(x+lg*aw*0.38f,ay-ah*0.35f,x+lg*aw*0.42f,ay,p);
      cv.drawLine(x+lg*aw*0.18f,ay-ah*0.35f,x+lg*aw*0.20f,ay,p);}
     cv.drawLine(x-aw*0.62f,ay-ah*0.85f,x-aw*0.82f,ay-ah*0.25f,p);
     p.setStyle(Paint.Style.FILL);p.setColor(bodyCols[kindA]);
     cv.drawOval(x-aw*0.68f,ay-ah*1.05f,x+aw*0.55f,ay-ah*0.22f,p);
     p.setColor(kindA==0?0xFF111827:0x66FFFFFF);
     cv.drawCircle(x-aw*0.25f,ay-ah*0.72f,aw*0.16f,p);
     cv.drawCircle(x+aw*0.18f,ay-ah*0.50f,aw*0.13f,p);
     p.setColor(bodyCols[kindA]);
     cv.drawOval(x+aw*0.42f,ay-ah*1.18f,x+aw*0.92f,ay-ah*0.52f,p);
     p.setColor(0xFFF9A8D4);cv.drawOval(x+aw*0.68f,ay-ah*0.78f,x+aw*0.94f,ay-ah*0.50f,p);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.6f,dp(2.5f)*sc));
     p.setColor(0xFFD6C7A8);
     cv.drawLine(x+aw*0.52f,ay-ah*1.14f,x+aw*0.40f,ay-ah*1.42f,p);
     cv.drawLine(x+aw*0.72f,ay-ah*1.16f,x+aw*0.82f,ay-ah*1.44f,p);
     p.setStyle(Paint.Style.FILL);p.setColor(0xFF111827);
     cv.drawCircle(x+aw*0.68f,ay-ah*0.96f,Math.max(1.2f,aw*0.055f),p);}
    break;}
   default: { // 11: place scene — shop/tea-stall + people, by map
    int sk3=seasonalKind();
    float hw2=dp(30)*sc*jitter,hh2=dp(24)*sc*jitter;
    int[] shopCols={0xFF0EA5E9,0xFFF59E0B,0xFFEC4899,0xFF22C55E,0xFF8B5CF6};
    p.setColor(0xFFF1E6D2);
    cv.drawRect(x-hw2,sy-hh2,x+hw2,sy,p);
    p.setColor(shopCols[(int)((hsh>>>18)%shopCols.length)]);
    Path awn=new Path();awn.moveTo(x-hw2-dp(6)*sc,sy-hh2);
    awn.lineTo(x+hw2+dp(6)*sc,sy-hh2);
    awn.lineTo(x+hw2,sy-hh2+dp(9)*sc);
    awn.lineTo(x-hw2,sy-hh2+dp(9)*sc);awn.close();cv.drawPath(awn,p);
    p.setColor(0xFF334155);
    cv.drawRect(x-hw2*0.7f,sy-hh2*0.62f,x+hw2*0.7f,sy-hh2*0.18f,p);
    String shop=rMap==1?t("দোকান","SHOP"):rMap==2?t("চায়ের দোকান","TEA STALL")
     :rMap==3?t("নৌকা ঘাট","FERRY"):rMap==4?t("ভিউ পয়েন্ট","VIEW POINT")
     :t("বাজার","MARKET");
    if(sc>0.4f){p.setTextAlign(Paint.Align.CENTER);
     p.setTypeface(Typeface.DEFAULT_BOLD);
     p.setTextSize(Math.max(dp(7),dp(10)*sc));p.setColor(0xFF7C2D12);
     cv.drawText(shop,x,sy-hh2-dp(5)*sc,p);p.setTypeface(Typeface.DEFAULT);}
    // people waiting / walking beside the shop
    String[] folks={"🧍","🧍‍♀️","🚶","🧑‍🤝‍🧑"};
    p.setTextAlign(Paint.Align.CENTER);
    p.setTextSize(Math.max(dp(14),dp(34)*sc));
    cv.drawText(folks[(int)((hsh>>>22)%folks.length)],
     x-hw2-dp(12)*sc,sy,p);
    if((hsh&2)!=0)cv.drawText("🚲",x+hw2+dp(14)*sc,sy,p);
    if(sk3==4||sk3==5||sk3==6){ // Ramadan/Eid/Friday bunting + lantern
     int[] bunt={0xFF22C55E,0xFFFFD700,0xFFEC4899,0xFF38BDF8};
     for(int bi=0;bi<7;bi++){p.setColor(bunt[bi%bunt.length]);
      float bx5=x-hw2+bi*hw2*2/6f;
      Path tri2=new Path();tri2.moveTo(bx5-dp(4)*sc,sy-hh2-dp(14)*sc);
      tri2.lineTo(bx5+dp(4)*sc,sy-hh2-dp(14)*sc);
      tri2.lineTo(bx5,sy-hh2-dp(5)*sc);tri2.close();cv.drawPath(tri2,p);}
     p.setTextSize(Math.max(dp(13),dp(26)*sc));
     cv.drawText(sk3==5?"🎉🏮":"🌙🏮",x,sy-hh2-dp(20)*sc,p);}
    break;}
  }
  // occasional birds flying across sky (lightweight, off-road)
  if(seg%7==0&&sd>0){ // birds DRAWN: flapping wings, body, beak
   float bx2=x-dp(60)*sc+((System.currentTimeMillis()/28+seg*37)%Math.max(60,dp(120)*sc));
   for(int bi=0;bi<3;bi++){
    float bxp=bx2-bi*dp(24)*sc;
    float byp=sy-dp(120)*sc+bi*dp(10)*sc
     +(float)Math.sin(System.currentTimeMillis()/300.0+bi)*dp(3)*sc;
    float flap=(float)Math.sin(System.currentTimeMillis()/140.0+bi*1.4)*dp(7)*sc;
    float bw4=Math.max(dp(9),dp(16)*sc);
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setStrokeWidth(Math.max(1.8f,dp(3)*sc));p.setColor(0xFF1F2937);
    cv.drawLine(bxp,byp,bxp-bw4,byp-dp(4)*sc-flap,p);
    cv.drawLine(bxp,byp,bxp+bw4,byp-dp(4)*sc-flap,p);
    p.setStyle(Paint.Style.FILL);p.setColor(0xFFF8FAFC);
    cv.drawOval(bxp-bw4*0.42f,byp-dp(4)*sc,bxp+bw4*0.42f,byp+dp(4)*sc,p);
    p.setColor(0xFFF59E0B);Path bk2=new Path();
    bk2.moveTo(bxp+bw4*0.40f,byp-dp(2)*sc);bk2.lineTo(bxp+bw4*0.72f,byp);
    bk2.lineTo(bxp+bw4*0.40f,byp+dp(2)*sc);bk2.close();cv.drawPath(bk2,p);}}}
 String[] raceControlNames(){return new String[]{
  t("◀ ▶ Arrow Button","◀ ▶ Arrow buttons"),
  t("◎ Steering Wheel","◎ Steering wheel"),
  t("📱 Tilt (ফোন কাত করুন)","📱 Tilt phone")};}
 void setRaceControl(int idx){rControlMode=Math.max(0,Math.min(2,idx));
  sp().edit().putInt("racing_control",rControlMode).apply();
  clearRaceControls();wheelAngle=0;tiltSteer=0;tiltCalibrated=false;updateTiltSensor();}
 void updateTiltSensor(){
  try{SensorManager sm=(SensorManager)getSystemService(SENSOR_SERVICE);
   if(sm==null)return;
   if(tiltListener!=null)sm.unregisterListener(tiltListener);
   if(rControlMode==2&&"racing".equals(screen)){
    Sensor acc=sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
    if(acc!=null){
     if(tiltListener==null)tiltListener=new SensorEventListener(){
      public void onSensorChanged(SensorEvent e){
       if(!"racing".equals(screen)||rControlMode!=2||!rRunning||rPaused||rOver){
        tiltSteer=0;return;}
       int rot=getWindowManager().getDefaultDisplay().getRotation();
       float ax=rot==android.view.Surface.ROTATION_90?e.values[1]
        :rot==android.view.Surface.ROTATION_270?-e.values[1]:e.values[0];
       // Calibrate to how the phone is naturally held, then low-pass
       // filter: no constant pull to one side, no jitter (v4.9).
       if(!tiltCalibrated){tiltCalibrated=true;tiltBase=ax;tiltFiltered=ax;}
       tiltFiltered+=0.20f*(ax-tiltFiltered);
       float rel=-(tiltFiltered-tiltBase); // portrait: right tilt = negative ax
       float dz=0.45f;
       tiltSteer=Math.abs(rel)<dz?0f:
        Math.max(-1f,Math.min(1f,(rel-Math.signum(rel)*dz)/2.8f));}
      public void onAccuracyChanged(Sensor s,int a){}};
     sm.registerListener(tiltListener,acc,SensorManager.SENSOR_DELAY_GAME);}}
  }catch(Exception ignored){}}
 void stopTiltSensor(){tiltSteer=0;tiltCalibrated=false;
  try{SensorManager sm=(SensorManager)getSystemService(SENSOR_SERVICE);
   if(sm!=null&&tiltListener!=null)sm.unregisterListener(tiltListener);
  }catch(Exception ignored){}}
 // Rear-view vehicle: roof/rear window, spoiler, full-width tail
 // light, plate, exhausts, mirrors, wheels — like the visualization.
 void drawRearVehicle(Canvas cv,float cx,float cy,float w,int color,
  boolean player,int type,int variant,int indDir,boolean indBlink){
  drawRearVehicle(cv,cx,cy,w,color,player,type,variant,indDir,indBlink,0f);}
 void drawRearVehicle(Canvas cv,float cx,float cy,float w,int color,
  boolean player,int type,int variant,int indDir,boolean indBlink,float doorOpen){
  if(!(w>1f)||Float.isNaN(cx)||Float.isNaN(cy))return;
  Paint p=vehPaint;p.reset();p.setFlags(Paint.ANTI_ALIAS_FLAG);
  float h=w*(type==3?1.04f:type==1?0.92f:type==2?1.05f:0.66f);
  // soft shadow
  p.setShader(new RadialGradient(cx,cy+h*0.46f,w*0.58f,
   new int[]{0x99000000,0x00000000},null,Shader.TileMode.CLAMP));
  cv.save();cv.scale(1f,0.34f,cx,cy+h*0.46f);
  cv.drawCircle(cx,cy+h*0.46f,w*0.56f,p);cv.restore();p.setShader(null);
  if(type==2){ // motorcycle + rider from behind
   p.setColor(0xFF0B0F14);
   cv.drawRoundRect(cx-w*0.10f,cy+h*0.05f,cx+w*0.10f,cy+h*0.50f,w*0.09f,w*0.09f,p);
   p.setShader(new LinearGradient(cx,cy-h*0.05f,cx,cy+h*0.42f,
    new int[]{blend(color,0xFFFFFFFF,0.3f),shade(color,0.55f)},
    null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(cx-w*0.30f,cy-h*0.08f,cx+w*0.30f,cy+h*0.34f,w*0.14f,w*0.14f,p);
   p.setShader(null);
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
   p.setStrokeWidth(w*0.11f);p.setColor(shade(color,0.75f));
   cv.drawLine(cx-w*0.22f,cy-h*0.02f,cx-w*0.46f,cy+h*0.16f,p);
   cv.drawLine(cx+w*0.22f,cy-h*0.02f,cx+w*0.46f,cy+h*0.16f,p);
   p.setStyle(Paint.Style.FILL);
   p.setShader(new RadialGradient(cx-w*0.08f,cy-h*0.34f,w*0.34f,
    new int[]{blend(color,0xFFFFFFFF,0.65f),color,shade(color,0.45f)},
    null,Shader.TileMode.CLAMP));
   cv.drawCircle(cx,cy-h*0.24f,w*0.21f,p);p.setShader(null);
   p.setColor(0xFF0B2237);cv.drawRoundRect(cx-w*0.18f,cy-h*0.30f,cx+w*0.18f,cy-h*0.23f,w*0.04f,w*0.04f,p);
   p.setColor(0xFF05080D); // rear tyre + tread, grounded
   cv.drawRoundRect(cx-w*0.11f,cy+h*0.28f,cx+w*0.11f,cy+h*0.56f,w*0.09f,w*0.09f,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,w*0.02f));
   p.setColor(0xFF4B5563);
   for(int i=0;i<4;i++){float yy=cy+h*(0.34f+i*0.055f);
    cv.drawLine(cx-w*0.08f,yy,cx+w*0.08f,yy,p);}
   p.setStyle(Paint.Style.FILL);
   p.setColor(0xFF111827); // mirrors
   cv.drawRoundRect(cx-w*0.54f,cy-h*0.20f,cx-w*0.40f,cy-h*0.10f,w*0.03f,w*0.03f,p);
   cv.drawRoundRect(cx+w*0.40f,cy-h*0.20f,cx+w*0.54f,cy-h*0.10f,w*0.03f,w*0.03f,p);
   p.setColor(0xFFBAE6FD);
   cv.drawRoundRect(cx-w*0.51f,cy-h*0.175f,cx-w*0.43f,cy-h*0.125f,w*0.02f,w*0.02f,p);
   cv.drawRoundRect(cx+w*0.43f,cy-h*0.175f,cx+w*0.51f,cy-h*0.125f,w*0.02f,w*0.02f,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
   p.setStrokeWidth(w*0.06f);p.setColor(0xFF9CA3AF); // exhaust
   cv.drawLine(cx+w*0.16f,cy+h*0.24f,cx+w*0.30f,cy+h*0.44f,p);
   p.setStyle(Paint.Style.FILL);p.setColor(0xFF111827);
   cv.drawCircle(cx+w*0.30f,cy+h*0.44f,w*0.045f,p);
   p.setColor(0xFFEF4444);
   cv.drawRoundRect(cx-w*0.13f,cy+h*0.30f,cx+w*0.13f,cy+h*0.40f,w*0.04f,w*0.04f,p);
   p.setColor(0xFFFFFFFF);
   cv.drawRoundRect(cx-w*0.15f,cy+h*0.42f,cx+w*0.15f,cy+h*0.52f,w*0.02f,w*0.02f,p);
   p.setColor(0xFF111827);p.setTextAlign(Paint.Align.CENTER);
   p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(w*0.075f);
   cv.drawText(trafficPlate(color,variant),cx,cy+h*0.495f,p);
   p.setTypeface(Typeface.DEFAULT);
   drawRearIndicator(cv,cx,cy,w,h,indDir,indBlink);return;}
  if(type==3){ // BANK truck: unique oversized emerald + gold vault
   // Wide dual rear wheels: no ordinary vehicle has this stance.
   p.setColor(0xFF0B0F14);
   cv.drawRoundRect(cx-w*0.56f,cy+h*0.24f,cx-w*0.34f,cy+h*0.56f,w*0.05f,w*0.05f,p);
   cv.drawRoundRect(cx+w*0.34f,cy+h*0.24f,cx+w*0.56f,cy+h*0.56f,w*0.05f,w*0.05f,p);
   p.setColor(0xFF374151);
   cv.drawCircle(cx-w*0.45f,cy+h*0.43f,w*0.055f,p);
   cv.drawCircle(cx+w*0.45f,cy+h*0.43f,w*0.055f,p);
   // Layered gold halo + beacon glow, visible long before the
   // lettering can be read. Ordinary traffic never gets either.
   p.setColor(0x2EFFD700);cv.drawCircle(cx,cy,w*0.86f,p);
   p.setColor(0x44FFD700);cv.drawCircle(cx,cy,w*0.72f,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.5f,w*0.022f));
   p.setColor(0x99FFD700);cv.drawCircle(cx,cy,w*0.66f,p);
   p.setStyle(Paint.Style.FILL);
   p.setShader(new LinearGradient(cx-w/2,cy,cx+w/2,cy,
    new int[]{0xFF022C22,0xFF047857,0xFF10B981,0xFF065F46,0xFF022C22},
    new float[]{0f,0.28f,0.5f,0.74f,1f},Shader.TileMode.CLAMP));
   cv.drawRoundRect(cx-w*0.52f,cy-h*0.52f,cx+w*0.52f,cy+h*0.44f,w*0.06f,w*0.06f,p);
   p.setShader(null);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.5f,w*0.028f));
   p.setColor(0xFFFFD700);
   cv.drawRoundRect(cx-w*0.52f,cy-h*0.52f,cx+w*0.52f,cy+h*0.44f,w*0.06f,w*0.06f,p);
   cv.drawRoundRect(cx-w*0.45f,cy-h*0.45f,cx+w*0.45f,cy+h*0.37f,w*0.045f,w*0.045f,p);
   p.setStyle(Paint.Style.FILL);
   // Stepped vault roof, gold crown emblem and three beacon lamps:
   // a silhouette no car, cargo truck or motorcycle in the game has.
   p.setShader(new LinearGradient(cx-w/2,cy,cx+w/2,cy,
    new int[]{0xFF022C22,0xFF065F46,0xFF10B981,0xFF065F46,0xFF022C22},
    new float[]{0f,0.3f,0.5f,0.7f,1f},Shader.TileMode.CLAMP));
   cv.drawRoundRect(cx-w*0.43f,cy-h*0.61f,cx+w*0.43f,cy-h*0.48f,w*0.045f,w*0.045f,p);
   p.setShader(null);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.4f,w*0.024f));
   p.setColor(0xFFFFD700);
   cv.drawRoundRect(cx-w*0.43f,cy-h*0.61f,cx+w*0.43f,cy-h*0.48f,w*0.045f,w*0.045f,p);
   p.setStyle(Paint.Style.FILL);
   for(int i=-1;i<=1;i++){float bx=cx+i*w*0.27f;
    p.setColor(0x55FFD700);cv.drawCircle(bx,cy-h*0.545f,w*0.075f,p);
    p.setShader(new RadialGradient(bx-w*0.015f,cy-h*0.565f,w*0.055f,
     new int[]{0xFFFFFFFF,0xFFFFD700,0xFFB45309},null,Shader.TileMode.CLAMP));
    cv.drawCircle(bx,cy-h*0.545f,w*0.045f,p);p.setShader(null);}
   p.setColor(0xFF022C22);p.setTextAlign(Paint.Align.CENTER);
   p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(w*0.085f);
   cv.drawText("♛",cx,cy-h*0.515f,p);p.setTypeface(Typeface.DEFAULT);
   // Armoured rivets down both edges.
   p.setColor(0xFFFFE58A);
   for(int i=0;i<6;i++){float ry=cy-h*0.40f+i*h*0.14f;
    cv.drawCircle(cx-w*0.485f,ry,Math.max(1.2f,w*0.018f),p);
    cv.drawCircle(cx+w*0.485f,ry,Math.max(1.2f,w*0.018f),p);}
   // BANK sign band
   p.setShader(new LinearGradient(cx-w/2,cy,cx+w/2,cy,
    new int[]{0xFFB8860B,0xFFFFD700,0xFFFFF3C4,0xFFB8860B},
    new float[]{0f,0.35f,0.6f,1f},Shader.TileMode.CLAMP));
   cv.drawRoundRect(cx-w*0.47f,cy-h*0.46f,cx+w*0.47f,cy-h*0.22f,w*0.035f,w*0.035f,p);
   p.setShader(null);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.2f,w*0.018f));
   p.setColor(0xFF92400E);
   cv.drawRoundRect(cx-w*0.47f,cy-h*0.46f,cx+w*0.47f,cy-h*0.22f,w*0.035f,w*0.035f,p);
   p.setStyle(Paint.Style.FILL);
   p.setColor(0xFF1A1405);p.setTextAlign(Paint.Align.CENTER);
   p.setTypeface(Typeface.DEFAULT_BOLD);
   p.setTextSize(w*0.115f);
   while(p.measureText("BANGLADESH BANK")>w*0.88f&&p.getTextSize()>4f)
    p.setTextSize(p.getTextSize()*0.92f);
   cv.drawText("BANGLADESH BANK",cx,cy-h*0.335f,p);
   p.setTextSize(w*0.085f);p.setColor(0xFF065F46);
   cv.drawText("🏦 বাংলাদেশ ব্যাংক",cx,cy-h*0.245f,p);
   p.setTypeface(Typeface.DEFAULT);
   float doorTop=cy-h*0.18f,doorBot=cy+h*0.34f,doorHalf=w*0.36f;
   float open=Math.max(0f,Math.min(1f,doorOpen));
   // dark vault interior + gold bags inside, revealed as doors open
   p.setColor(0xFF120B02);
   cv.drawRoundRect(cx-doorHalf,doorTop,cx+doorHalf,doorBot,w*0.03f,w*0.03f,p);
   if(open>0.05f){
    p.setColor(Color.argb((int)(200*open),255,215,0));
    cv.drawRoundRect(cx-doorHalf*open,doorTop,cx+doorHalf*open,doorBot,w*0.03f,w*0.03f,p);
    for(int i=-1;i<=1;i++){
     float bx=cx+i*w*0.20f*open,by=cy+h*0.20f;
     p.setShader(new RadialGradient(bx-w*0.03f,by-w*0.05f,w*0.16f,
      new int[]{0xFFFFF3C4,0xFFFFD700,0xFFB45309},null,Shader.TileMode.CLAMP));
     cv.drawOval(bx-w*0.11f,by-w*0.10f,bx+w*0.11f,by+w*0.13f,p);p.setShader(null);}}
   // two rear doors swinging outward toward the viewer
   for(int sd=-1;sd<=1;sd+=2){
    float hingeX=cx+sd*doorHalf;
    float freeX=cx+sd*doorHalf*(1f-open*1.55f); // free edge swings out past hinge
    float lift=open*h*0.05f;
    Path door=new Path();
    door.moveTo(hingeX,doorTop);
    door.lineTo(freeX,doorTop+lift);
    door.lineTo(freeX,doorBot-lift*0.4f);
    door.lineTo(hingeX,doorBot);door.close();
    p.setShader(new LinearGradient(Math.min(hingeX,freeX),cy,
     Math.max(hingeX,freeX)+1,cy,
     new int[]{0xFF065F46,0xFF10B981,0xFF022C22},null,Shader.TileMode.CLAMP));
    cv.drawPath(door,p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.2f,w*0.02f));
    p.setColor(0xFFFFD700);cv.drawPath(door,p);p.setStyle(Paint.Style.FILL);}
   if(open<0.6f){ // round vault lock in the middle while closed
    p.setShader(new RadialGradient(cx-w*0.03f,cy-w*0.03f,w*0.15f,
     new int[]{0xFFFFF3C4,0xFFFFD700,0xFF92400E},null,Shader.TileMode.CLAMP));
    cv.drawCircle(cx,cy+h*0.06f,w*0.13f*(1f-open*0.5f),p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.2f,w*0.02f));
    p.setColor(0xFF92400E);
    cv.drawCircle(cx,cy+h*0.06f,w*0.075f*(1f-open*0.5f),p);
    for(int i=0;i<4;i++){double a=i*Math.PI/2+0.6;
     cv.drawLine(cx,cy+h*0.06f,
      cx+(float)Math.cos(a)*w*0.11f,cy+h*0.06f+(float)Math.sin(a)*w*0.11f,p);}
    p.setStyle(Paint.Style.FILL);}
   // Gold vault chevrons in both lower corners (bank truck only).
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
   p.setStrokeWidth(Math.max(1.6f,w*0.032f));p.setColor(0xFFFFD700);
   for(int sd=-1;sd<=1;sd+=2)for(int i=0;i<2;i++){
    float yy=cy+h*(0.20f+i*0.075f);
    cv.drawLine(cx+sd*w*0.48f,yy,cx+sd*w*0.40f,yy+h*0.055f,p);
    cv.drawLine(cx+sd*w*0.40f,yy+h*0.055f,cx+sd*w*0.48f,yy+h*0.11f,p);}
   p.setStyle(Paint.Style.FILL);
   if(open>0.02f){ // brake lights flare while slowing/dropping
    p.setColor(Color.argb((int)(150*open),239,68,68));
    cv.drawCircle(cx-w*0.40f,cy+h*0.37f,w*0.17f,p);
    cv.drawCircle(cx+w*0.40f,cy+h*0.37f,w*0.17f,p);}
   p.setColor(0xFFEF4444);
   cv.drawRoundRect(cx-w*0.49f,cy+h*0.32f,cx-w*0.30f,cy+h*0.42f,w*0.03f,w*0.03f,p);
   cv.drawRoundRect(cx+w*0.30f,cy+h*0.32f,cx+w*0.49f,cy+h*0.42f,w*0.03f,w*0.03f,p);
   p.setColor(0xFF111827);cv.drawRect(cx-w*0.52f,cy+h*0.44f,cx+w*0.52f,cy+h*0.52f,p);
   p.setColor(0xFFFFD700);p.setTextAlign(Paint.Align.CENTER);
   p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(w*0.10f);
   cv.drawText("500 🪙",cx,cy+h*0.505f,p);p.setTypeface(Typeface.DEFAULT);
   drawRearIndicator(cv,cx,cy,w,h,indDir,indBlink);return;}
  if(type==1){ // truck container rear
   p.setColor(0xFF0B0F14);
   cv.drawRoundRect(cx-w*0.50f,cy+h*0.28f,cx-w*0.34f,cy+h*0.52f,w*0.05f,w*0.05f,p);
   cv.drawRoundRect(cx+w*0.34f,cy+h*0.28f,cx+w*0.50f,cy+h*0.52f,w*0.05f,w*0.05f,p);
   p.setShader(new LinearGradient(cx-w/2,cy,cx+w/2,cy,
    new int[]{0xFF94A3B8,0xFFF8FAFC,0xFFE2E8F0,0xFF64748B},
    new float[]{0f,0.3f,0.72f,1f},Shader.TileMode.CLAMP));
   cv.drawRoundRect(cx-w*0.50f,cy-h*0.50f,cx+w*0.50f,cy+h*0.42f,w*0.045f,w*0.045f,p);
   p.setShader(null);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,w*0.018f));
   p.setColor(0xFF64748B);
   cv.drawRoundRect(cx-w*0.50f,cy-h*0.50f,cx+w*0.50f,cy+h*0.42f,w*0.045f,w*0.045f,p);
   p.setColor(0x8894A3B8);
   for(int i=1;i<6;i++){float yy=cy-h*0.50f+i*h*0.15f;
    cv.drawLine(cx-w*0.48f,yy,cx+w*0.48f,yy,p);}
   cv.drawLine(cx,cy-h*0.48f,cx,cy+h*0.40f,p);p.setStyle(Paint.Style.FILL);
   p.setColor(color);cv.drawRect(cx-w*0.50f,cy-h*0.06f,cx+w*0.50f,cy+h*0.08f,p);
   p.setColor(0xFFFFFFFF);p.setTextAlign(Paint.Align.CENTER);
   p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(w*0.13f);
   cv.drawText("CARGO",cx,cy+h*0.045f,p);p.setTypeface(Typeface.DEFAULT);
   p.setColor(0xFFEF4444);
   cv.drawRoundRect(cx-w*0.47f,cy+h*0.30f,cx-w*0.27f,cy+h*0.40f,w*0.03f,w*0.03f,p);
   cv.drawRoundRect(cx+w*0.27f,cy+h*0.30f,cx+w*0.47f,cy+h*0.40f,w*0.03f,w*0.03f,p);
   p.setColor(0xFF111827);cv.drawRect(cx-w*0.50f,cy+h*0.42f,cx+w*0.50f,cy+h*0.50f,p);
   drawRearIndicator(cv,cx,cy,w,h,indDir,indBlink);return;}
  // car rear
  p.setColor(0xFF0B0F14); // wheels
  cv.drawRoundRect(cx-w*0.52f,cy+h*0.16f,cx-w*0.36f,cy+h*0.52f,w*0.06f,w*0.06f,p);
  cv.drawRoundRect(cx+w*0.36f,cy+h*0.16f,cx+w*0.52f,cy+h*0.52f,w*0.06f,w*0.06f,p);
  p.setColor(0xFF374151);
  cv.drawCircle(cx-w*0.44f,cy+h*0.40f,w*0.045f,p);
  cv.drawCircle(cx+w*0.44f,cy+h*0.40f,w*0.045f,p);
  // mirrors
  for(int sd=-1;sd<=1;sd+=2){p.setColor(shade(color,0.65f));
   cv.drawRoundRect(cx+sd*w*0.50f-(sd<0?w*0.10f:0),cy-h*0.30f,
    cx+sd*w*0.50f+(sd>0?w*0.10f:0),cy-h*0.17f,w*0.035f,w*0.035f,p);}
  // body: wide haunches tapering to roof
  Path body=new Path();
  body.moveTo(cx-w*0.34f,cy-h*0.50f);
  body.quadTo(cx,cy-h*0.58f,cx+w*0.34f,cy-h*0.50f);
  body.quadTo(cx+w*0.52f,cy-h*0.18f,cx+w*0.50f,cy+h*0.18f);
  body.lineTo(cx+w*0.48f,cy+h*0.44f);
  body.quadTo(cx+w*0.48f,cy+h*0.52f,cx+w*0.36f,cy+h*0.52f);
  body.lineTo(cx-w*0.36f,cy+h*0.52f);
  body.quadTo(cx-w*0.48f,cy+h*0.52f,cx-w*0.48f,cy+h*0.44f);
  body.lineTo(cx-w*0.50f,cy+h*0.18f);
  body.quadTo(cx-w*0.52f,cy-h*0.18f,cx-w*0.34f,cy-h*0.50f);
  body.close();
  p.setShader(new LinearGradient(cx-w/2,cy,cx+w/2,cy,
   new int[]{shade(color,0.45f),blend(color,0xFFFFFFFF,0.38f),color,
    shade(color,0.80f),shade(color,0.40f)},
   new float[]{0f,0.24f,0.5f,0.78f,1f},Shader.TileMode.CLAMP));
  cv.drawPath(body,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,w*0.014f));
  p.setColor(0x77000000);cv.drawPath(body,p);p.setStyle(Paint.Style.FILL);
  // roof + rear window
  p.setShader(new LinearGradient(cx,cy-h*0.54f,cx,cy-h*0.05f,
   new int[]{blend(color,0xFFFFFFFF,0.35f),shade(color,0.72f)},
   null,Shader.TileMode.CLAMP));
  Path roof=new Path();
  roof.moveTo(cx-w*0.32f,cy-h*0.50f);
  roof.quadTo(cx,cy-h*0.57f,cx+w*0.32f,cy-h*0.50f);
  roof.lineTo(cx+w*0.38f,cy-h*0.22f);roof.lineTo(cx-w*0.38f,cy-h*0.22f);
  roof.close();cv.drawPath(roof,p);p.setShader(null);
  p.setShader(new LinearGradient(cx,cy-h*0.44f,cx,cy-h*0.10f,
   new int[]{0xFF9FD4F2,0xFF2C5F82,0xFF0B2237},null,Shader.TileMode.CLAMP));
  Path win=new Path();
  win.moveTo(cx-w*0.30f,cy-h*0.44f);win.lineTo(cx+w*0.30f,cy-h*0.44f);
  win.lineTo(cx+w*0.36f,cy-h*0.16f);win.lineTo(cx-w*0.36f,cy-h*0.16f);
  win.close();cv.drawPath(win,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
  p.setStrokeWidth(w*0.035f);p.setColor(0x88FFFFFF);
  float goff=((color>>>7)%5-2)*w*0.045f;
  cv.drawLine(cx-w*0.24f+goff,cy-h*0.40f,cx-w*0.02f+goff,cy-h*0.22f,p);
  p.setStyle(Paint.Style.FILL);
  if(player&&(variant==2||variant==5)){
   // SUV/Pickup: taller cabin hint above the standard rear body
   p.setShader(new LinearGradient(cx,cy-h*0.62f,cx,cy-h*0.30f,
    new int[]{blend(color,0xFFFFFFFF,0.30f),shade(color,0.70f)},
    null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(cx-w*0.36f,cy-h*0.62f,cx+w*0.36f,cy-h*0.30f,w*0.05f,w*0.05f,p);
   p.setShader(null);
   p.setShader(new LinearGradient(cx,cy-h*0.56f,cx,cy-h*0.34f,
    new int[]{0xFF9FD4F2,0xFF0B2237},null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(cx-w*0.30f,cy-h*0.56f,cx+w*0.30f,cy-h*0.34f,w*0.04f,w*0.04f,p);
   p.setShader(null);
   if(variant==5){p.setColor(0xFF0B1220); // pickup open bed
    cv.drawRoundRect(cx-w*0.40f,cy-h*0.10f,cx+w*0.40f,cy+h*0.10f,w*0.03f,w*0.03f,p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,w*0.018f));
    p.setColor(0xFF94A3B8);
    for(int i=-2;i<=2;i++)cv.drawLine(cx+i*w*0.15f,cy-h*0.07f,cx+i*w*0.15f,cy+h*0.07f,p);
    p.setStyle(Paint.Style.FILL);}}
  if(variant==2){p.setColor(0xFF1F2937); // SUV roof rails
   cv.drawRoundRect(cx-w*0.36f,cy-h*0.54f,cx-w*0.28f,cy-h*0.44f,w*0.03f,w*0.03f,p);
   cv.drawRoundRect(cx+w*0.28f,cy-h*0.54f,cx+w*0.36f,cy-h*0.44f,w*0.03f,w*0.03f,p);}
  // spoiler: hatchback / sports / muscle (traffic hatchback too)
  if(variant==1||(player&&(variant==3||variant==4))){
   p.setColor(0xFF0B1220);
   cv.drawRect(cx-w*0.30f,cy-h*0.10f,cx-w*0.24f,cy+h*0.02f,p);
   cv.drawRect(cx+w*0.24f,cy-h*0.10f,cx+w*0.30f,cy+h*0.02f,p);
   p.setShader(new LinearGradient(cx-w/2,cy,cx+w/2,cy,
    new int[]{0xFF0B1220,shade(color,0.85f),0xFF0B1220},
    null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(cx-w*0.50f,cy-h*0.16f,cx+w*0.50f,cy-h*0.07f,w*0.035f,w*0.035f,p);
   p.setShader(null);
   p.setColor(0xFFFFD700);
   cv.drawRect(cx-w*0.50f,cy-h*0.16f,cx-w*0.46f,cy-h*0.07f,p);
   cv.drawRect(cx+w*0.46f,cy-h*0.16f,cx+w*0.50f,cy-h*0.07f,p);}
  // full-width tail light bar with glow
  p.setColor(0x55EF4444);
  cv.drawRoundRect(cx-w*0.48f,cy+h*0.055f,cx+w*0.48f,cy+h*0.20f,w*0.05f,w*0.05f,p);
  p.setShader(new LinearGradient(cx-w*0.46f,cy,cx+w*0.46f,cy,
   new int[]{0xFF7F1D1D,0xFFFF3B30,0xFFFF6B5E,0xFF991B1B},
   new float[]{0f,0.3f,0.7f,1f},Shader.TileMode.CLAMP));
  cv.drawRoundRect(cx-w*0.46f,cy+h*0.085f,cx+w*0.46f,cy+h*0.175f,w*0.04f,w*0.04f,p);
  p.setShader(null);
  // rear bumper, diffuser, exhausts, plate
  p.setShader(new LinearGradient(cx,cy+h*0.20f,cx,cy+h*0.52f,
   new int[]{shade(color,0.88f),shade(color,0.42f)},null,Shader.TileMode.CLAMP));
  cv.drawRoundRect(cx-w*0.48f,cy+h*0.20f,cx+w*0.48f,cy+h*0.52f,w*0.05f,w*0.05f,p);
  p.setShader(null);
  p.setColor(0xFF0B1220);
  cv.drawRoundRect(cx-w*0.46f,cy+h*0.40f,cx+w*0.46f,cy+h*0.52f,w*0.04f,w*0.04f,p);
  for(int sd=-1;sd<=1;sd+=2)for(int i=0;i<2;i++){
   float ex=cx+sd*w*(0.30f+i*0.11f);
   p.setShader(new RadialGradient(ex,cy+h*0.46f,w*0.045f,
    new int[]{0xFFF3F4F6,0xFF6B7280,0xFF111827},null,Shader.TileMode.CLAMP));
   cv.drawCircle(ex,cy+h*0.46f,w*0.042f,p);p.setShader(null);}
  p.setColor(0xFF0B1220);
  cv.drawRoundRect(cx-w*0.17f,cy+h*0.23f,cx+w*0.17f,cy+h*0.385f,w*0.025f,w*0.025f,p);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,w*0.012f));
  p.setColor(0xFFFFD700);
  cv.drawRoundRect(cx-w*0.17f,cy+h*0.23f,cx+w*0.17f,cy+h*0.385f,w*0.025f,w*0.025f,p);
  p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
  p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(w*0.085f);
  p.setColor(0xFFFFF3C4);
  cv.drawText(player?carPlateName():trafficPlate(color,variant),cx,cy+h*0.345f,p);
  p.setTypeface(Typeface.DEFAULT);
  drawRearIndicator(cv,cx,cy,w,h,indDir,indBlink);}
 String trafficPlate(int color,int variant){
  String[] pre={"DHAKA","CTG","KHULNA","RAJSHAHI","SYLHET","BARISHAL"};
  int hsh=Math.abs(color*31+variant*7919);
  return pre[hsh%pre.length]+"-"+num(10+hsh%89)+"-"+num(1000+hsh%9000);}
 void drawRearIndicator(Canvas cv,float cx,float cy,float w,float h,
  int dir,boolean blink){
  if(dir==0||!blink)return;
  Paint p=vehPaint;
  float ix=cx+dir*w*0.485f;
  // side marker (upper) + rear corner (lower), ONLY chosen side
  p.setColor(0x66FFB020);
  cv.drawCircle(ix,cy-h*0.10f,w*0.085f,p);
  cv.drawCircle(ix,cy+h*0.14f,w*0.095f,p);
  p.setColor(0xFFFFB020);
  cv.drawCircle(ix,cy-h*0.10f,w*0.052f,p);
  cv.drawCircle(ix,cy+h*0.14f,w*0.058f,p);
  p.setColor(0xFFFFF3C4);
  cv.drawCircle(ix-w*0.015f,cy-h*0.115f,w*0.018f,p);
  cv.drawCircle(ix-w*0.015f,cy+h*0.125f,w*0.018f,p);}
 String raceTimeText(){
  long ms=Math.max(0,rElapsedMs);
  long m=ms/60000,s=(ms/1000)%60,ds=(ms%1000)/100;
  return num(String.format(Locale.US,"%02d",m))+":"
   +num(String.format(Locale.US,"%02d",s))+"."
   +num(String.valueOf(ds));} // tenths: no per-frame digit blur
 void hudPanelPath(Canvas cv,Paint p,float x,float y,float w,float h,float cut){
  Path path=hudPath;path.reset();
  path.moveTo(x+cut,y);path.lineTo(x+w-cut,y);path.lineTo(x+w,y+cut);
  path.lineTo(x+w,y+h-cut);path.lineTo(x+w-cut,y+h);path.lineTo(x+cut,y+h);
  path.lineTo(x,y+h-cut);path.lineTo(x,y+cut);path.close();
  p.setShader(null);p.setColor(0xFF04291D); // opaque solid (v10.4: was a new gradient per panel per frame)
  cv.drawPath(path,p);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(0xFFFFD700);
  cv.drawPath(path,p);p.setStyle(Paint.Style.FILL);}
 // v10.4: helicopter drawn AFTER the HUD, bigger and lower in the
 // sky with a white outline + POLICE label + flashing lights, so it
 // can never hide behind the top HUD panels (user: photo not visible).
 void drawPoliceHelicopter(Canvas cv,float W,float H,long now){
  if(!rHeliActive||rWanted<=0)return;
  Paint p=hudPaint;p.reset();p.setFlags(Paint.ANTI_ALIAS_FLAG);
  float px=perspX(carX,0.84f,W),py=perspY(0.84f,H);
  float pw=W*0.118f*vehicleWidthFrac();
  float hx=perspX(rHeliX,0.30f,W);
  hx=Math.max(dp(86),Math.min(W-dp(86),hx));
  float hy=H*0.295f+(float)Math.sin(now/420.0)*dp(5);
  float tx=perspX(rHeliX,0.84f,W);
  // spotlight cone + ground pool
  p.setColor(0x2EFEF9C3);
  Path cone=racePath;cone.reset();
  cone.moveTo(hx-dp(14),hy+dp(20));cone.lineTo(hx+dp(14),hy+dp(20));
  cone.lineTo(tx+pw*0.95f,py+pw*0.35f);cone.lineTo(tx-pw*0.95f,py+pw*0.35f);
  cone.close();cv.drawPath(cone,p);
  p.setColor(0x40FEF9C3);
  cv.save();cv.scale(1f,0.32f,tx,py);
  cv.drawCircle(tx,py,pw*0.95f,p);cv.restore();
  float u=dp(1); // unit; body ~150dp wide incl. tail
  // tail boom + tail rotor
  p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
  p.setStrokeWidth(9*u);p.setColor(0xFF0F172A);
  cv.drawLine(hx-38*u,hy-6*u,hx-84*u,hy-22*u,p);
  p.setStrokeWidth(5*u);p.setColor(0xFFF8FAFC);
  cv.drawLine(hx-84*u,hy-38*u,hx-84*u,hy-6*u,p);
  p.setStrokeWidth(3*u);p.setColor(0xFFEF4444);
  cv.drawLine(hx-84*u,hy-38*u,hx-84*u,hy-28*u,p);
  cv.drawLine(hx-84*u,hy-16*u,hx-84*u,hy-6*u,p);
  // body with white outline (visible on sky, night and rain)
  p.setStyle(Paint.Style.FILL);p.setColor(0xFF111827);
  cv.drawOval(hx-46*u,hy-26*u,hx+42*u,hy+24*u,p);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3.5f*u);
  p.setColor(0xFFFFFFFF);
  cv.drawOval(hx-46*u,hy-26*u,hx+42*u,hy+24*u,p);
  p.setStyle(Paint.Style.FILL);
  // cockpit glass
  p.setColor(0xFF7DD3FC);
  cv.drawOval(hx+2*u,hy-22*u,hx+40*u,hy+8*u,p);
  p.setColor(0xCCFFFFFF);
  cv.drawOval(hx+14*u,hy-19*u,hx+30*u,hy-6*u,p);
  // police stripe + label
  p.setColor(0xFFFFD700);cv.drawRect(hx-44*u,hy+2*u,hx+40*u,hy+10*u,p);
  p.setColor(0xFF111827);p.setTypeface(Typeface.DEFAULT_BOLD);
  p.setTextAlign(Paint.Align.CENTER);p.setTextSize(dp(13));
  cv.drawText("POLICE",hx-4*u,hy+9.5f*u,p);
  // main rotor: blurred disc + spinning blades
  p.setColor(0x330F172A);
  cv.drawOval(hx-86*u,hy-44*u,hx+86*u,hy-30*u,p);
  float rot=(float)Math.sin(now/24.0);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5*u);
  p.setColor(0xFF0F172A);
  cv.drawLine(hx-84*u,hy-37*u+rot*4*u,hx+84*u,hy-37*u-rot*4*u,p);
  p.setStrokeWidth(4*u);
  cv.drawLine(hx,hy-24*u,hx,hy-37*u,p);
  // skids
  p.setStrokeWidth(4.5f*u);p.setColor(0xFF0F172A);
  cv.drawLine(hx-28*u,hy+22*u,hx-22*u,hy+36*u,p);
  cv.drawLine(hx+22*u,hy+22*u,hx+28*u,hy+36*u,p);
  cv.drawLine(hx-38*u,hy+37*u,hx+40*u,hy+37*u,p);
  p.setStyle(Paint.Style.FILL);
  // flashing red/blue beacons with glow
  boolean hb=(now/200)%2==0;
  p.setColor(hb?0x66EF4444:0x663B82F6);
  cv.drawCircle(hx-2*u,hy-46*u,13*u,p);
  p.setColor(hb?0xFFEF4444:0xFF3B82F6);
  cv.drawCircle(hx-2*u,hy-46*u,6*u,p);
  p.setColor(hb?0xFF3B82F6:0xFFEF4444);
  cv.drawCircle(hx-84*u,hy-22*u,5*u,p);
  p.setTypeface(Typeface.DEFAULT);}
 void drawRacingHud(Canvas cv,float W,float H){
  Paint p=hudPaint;p.reset();p.setFlags(Paint.ANTI_ALIAS_FLAG);
  p.setShadowLayer(0,0,0,0); // crisp single TIME / speed numbers
  p.setTextAlign(Paint.Align.CENTER);
  // top-left minimap + score (below back button). Straight 5-lane
  // map: player arrow sits in the player's real lane near the
  // bottom, traffic/coins ahead above it, behind below it (v4.9).
  boolean land=W>H;
  float mx=dp(6),my=land?dp(50):dp(56),mw=land?dp(68):dp(76),mh=land?dp(90):dp(98);
  hudPanelPath(cv,p,mx,my,mw,mh,dp(12));
  float mapX=mx+dp(7),mapW=mw-dp(14),mapY=my+dp(6),mapH=mh-dp(52);
  p.setColor(0xFF1F2937);
  cv.drawRoundRect(mapX,mapY,mapX+mapW,mapY+mapH,dp(6),dp(6),p);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));
  p.setColor(0x66F8FAFC);
  for(int ln=1;ln<5;ln++){float lx=mapX+mapW*ln/5f;
   cv.drawLine(lx,mapY+dp(3),lx,mapY+mapH-dp(3),p);}
  p.setStyle(Paint.Style.FILL);
  float playerMapY=mapY+mapH*0.80f;
  // Pass 1: ordinary traffic and coins. Pass 2 below draws the
  // bank truck / bag on top so they can never hide under traffic.
  for(TrafficCar it:traffic){
   if(it.type==3||it.bag)continue;
   float relY=(it.y-0.84f)/1.15f; // ahead negative, behind positive
   if(!it.rival&&(relY<-1f||relY>0.32f))continue;
   float tx=mapX+mapW*Math.max(0.04f,Math.min(0.96f,it.x));
   float ty=playerMapY+relY*mapH*0.72f;
   if(it.rival){ // named rival: pinned at map edge when far away
    ty=Math.max(mapY+dp(7),Math.min(mapY+mapH-dp(7),ty));
    p.setColor(0x55FFD700);cv.drawCircle(tx,ty,dp(8),p);
    p.setColor(it.color);
    cv.drawRoundRect(tx-dp(4.5f),ty-dp(6),tx+dp(4.5f),ty+dp(6),dp(2),dp(2),p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.6f));
    p.setColor(0xFFFFD700);
    cv.drawRoundRect(tx-dp(4.5f),ty-dp(6),tx+dp(4.5f),ty+dp(6),dp(2),dp(2),p);
    p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
    p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(7.5f));
    p.setColor(0xFFFFFFFF);
    cv.drawText(rivalName(it).substring(0,1),tx,ty+dp(2.5f),p);
    p.setTypeface(Typeface.DEFAULT);continue;}
   if(it.fuel){ // red fuel can marker, never confused with a coin
    p.setColor(0x55EF4444);cv.drawCircle(tx,ty,dp(7),p);
    p.setColor(0xFFDC2626);
    cv.drawRoundRect(tx-dp(4),ty-dp(5.5f),tx+dp(4),ty+dp(5.5f),dp(1.5f),dp(1.5f),p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.2f));
    p.setColor(0xFFFFFFFF);
    cv.drawRoundRect(tx-dp(4),ty-dp(5.5f),tx+dp(4),ty+dp(5.5f),dp(1.5f),dp(1.5f),p);
    p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
    p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(7));
    cv.drawText(fuelIcon(),tx,ty+dp(2.5f),p);p.setTypeface(Typeface.DEFAULT);}
   else if(it.coin){p.setColor(0xFFFFD700);
    cv.drawCircle(tx,ty,dp(2.6f),p);}
   else{p.setColor(it.color);
    cv.drawRoundRect(tx-dp(3.5f),ty-dp(5),tx+dp(3.5f),ty+dp(5),dp(2),dp(2),p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));
    p.setColor(0xCCFFFFFF);
    cv.drawRoundRect(tx-dp(3.5f),ty-dp(5),tx+dp(3.5f),ty+dp(5),dp(2),dp(2),p);
    p.setStyle(Paint.Style.FILL);}}
  for(TrafficCar it:traffic){
   if(it.type!=3&&!it.bag)continue;
   float relY=(it.y-0.84f)/1.15f;
   if(relY>0.32f)continue;
   if(it.bag&&relY<-1f)continue;
   // Approaching bank truck: icon pinned at the top of the map
   // from 40 s, moving down as it nears -- never hidden.
   float tx=mapX+mapW*Math.max(0.08f,Math.min(0.92f,it.x));
   float ty=Math.max(mapY+dp(11),Math.min(mapY+mapH-dp(11),
    playerMapY+relY*mapH*0.72f));
   float pulse=animOn()?1f+0.13f*(float)Math.sin(rElapsedMs/170.0):1f;
   if(it.bag){
    p.setColor(0x55FFD700);cv.drawCircle(tx,ty,dp(8)*pulse,p);
    p.setColor(0xFFFFD700);cv.drawCircle(tx,ty,dp(5),p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.6f));
    p.setColor(0xFFFFFFFF);cv.drawCircle(tx,ty,dp(6.5f),p);
    p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
    p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(8));
    p.setColor(0xFF7C2D12);cv.drawText("৳",tx,ty+dp(3),p);
    p.setTypeface(Typeface.DEFAULT);continue;}
   // Special bank icon: much larger than every traffic marker,
   // pulsing gold halo, emerald vault body, gold roof and 🏦.
   p.setColor(0x55FFD700);cv.drawCircle(tx,ty,dp(13)*pulse,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.8f));
   p.setColor(0xFFFFD700);cv.drawCircle(tx,ty,dp(11)*pulse,p);
   p.setStyle(Paint.Style.FILL);
   p.setShader(new LinearGradient(tx,ty-dp(10),tx,ty+dp(10),
    new int[]{0xFF10B981,0xFF065F46,0xFF022C22},null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(tx-dp(8),ty-dp(10),tx+dp(8),ty+dp(10),dp(3),dp(3),p);
   p.setShader(null);
   p.setColor(0xFFFFD700);
   cv.drawRoundRect(tx-dp(8),ty-dp(10),tx+dp(8),ty-dp(5),dp(3),dp(3),p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.8f));
   p.setColor(0xFFFFFFFF);
   cv.drawRoundRect(tx-dp(8),ty-dp(10),tx+dp(8),ty+dp(10),dp(3),dp(3),p);
   p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
   p.setTextSize(dp(11));cv.drawText("🏦",tx,ty+dp(6),p);}
  { // minimap route to bank truck / bag + guard marker
   TrafficCar dest=null;for(TrafficCar it:traffic)if(it.bag)dest=it;
   if(dest==null)dest=currentBankTruck();
   if(dest!=null){float dx2=mapX+mapW*Math.max(0.04f,Math.min(0.96f,dest.x));
    float dy2=Math.max(mapY+dp(8),Math.min(mapY+mapH-dp(8),
     playerMapY+(dest.y-0.84f)/1.15f*mapH*0.72f));
    float px2=mapX+mapW*Math.max(0.04f,Math.min(0.96f,carX));
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.8f));
    p.setColor(0xCCFFD700);
    for(float f=0;f<1f;f+=0.16f)cv.drawLine(
     px2+(dx2-px2)*f,playerMapY+(dy2-playerMapY)*f,
     px2+(dx2-px2)*Math.min(1f,f+0.09f),
     playerMapY+(dy2-playerMapY)*Math.min(1f,f+0.09f),p);
    p.setStyle(Paint.Style.FILL);}
   TrafficCar gd=findGuard();
   if(gd!=null){float gx2=mapX+mapW*Math.max(0.04f,Math.min(0.96f,gd.x));
    float gy2=Math.max(mapY+dp(7),Math.min(mapY+mapH-dp(7),
     playerMapY+(gd.y-0.84f)/1.15f*mapH*0.72f));
    p.setColor(0xFF22C55E);cv.drawCircle(gx2,gy2,dp(4.5f),p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.2f));
    p.setColor(0xFFFFFFFF);cv.drawCircle(gx2,gy2,dp(4.5f),p);
    p.setStyle(Paint.Style.FILL);}}
  // player marker: bright emerald arrow + gold ring, real lane
  float pax=mapX+mapW*Math.max(0.04f,Math.min(0.96f,carX));
  p.setColor(0xFFFFD700);cv.drawCircle(pax,playerMapY,dp(9),p);
  p.setColor(0xFF047857);cv.drawCircle(pax,playerMapY,dp(7.5f),p);
  p.setColor(0xFFFFFFFF);
  Path arrow=racePath2;arrow.reset();
  arrow.moveTo(pax,playerMapY-dp(5.5f));
  arrow.lineTo(pax-dp(4),playerMapY+dp(4));
  arrow.lineTo(pax+dp(4),playerMapY+dp(4));arrow.close();cv.drawPath(arrow,p);
  p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(15));
  p.setColor(0xFFFFFFFF);
  cv.drawText(num(rScore),mx+mw/2,my+mh-dp(28),p);
  p.setColor(0xFFFFD700);
  String lifeTxt=lifeUnlimited()?"❤️∞":"❤️"+num(Math.max(0,1-rLivesUsed));
  String vehTxt=garageTypeNames()[garageTypeIdx()].replaceAll("^[^ ]+ ","");
  String footTxt=lifeTxt+" • "+vehTxt;float footTs=dp(9.5f);p.setTextSize(footTs);
  while(footTs>dp(7)&&p.measureText(footTxt)>mw-dp(6)){footTs-=dp(0.5f);p.setTextSize(footTs);}
  cv.drawText(footTxt,mx+mw/2,my+mh-dp(11),p);
  // top-centre TIME panel
  float tw=Math.min(land?dp(124):dp(138),W*0.34f),tx=W/2-tw/2,ty=dp(5),th=land?dp(40):dp(54);
  hudPanelPath(cv,p,tx,ty,tw,th,dp(16));
  p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(land?dp(18):dp(22));p.setColor(0xFFFFFFFF);
  cv.drawText(raceTimeText(),W/2,ty+(land?dp(22):dp(28)),p);
  p.setTextSize(dp(9.5f));p.setColor(0xFFFDE68A);
  cv.drawText(num(Math.max(rScore,bestRacingCached))+"  •  "+num((int)rDistance)+" m",W/2,ty+(land?dp(36):dp(47)),p);
  // Current bank truck distance, directly below TIME where it is
  // impossible to miss. Shown from 20 s before the scheduled drop
  // (40 s into the run) for the truck actually approaching.
  int bankDistanceM=bankTruckDistanceAheadM();
  float hudY=ty+th+dp(5);
  if(bankDistanceM>=0){
   float bw=Math.min(dp(108),Math.max(dp(84),W-dp(260)));
   float bx=W/2-bw/2,by=hudY;hudY+=dp(35);
   hudPanelPath(cv,p,bx,by,bw,dp(30),dp(10));
   p.setTypeface(Typeface.DEFAULT_BOLD);
   p.setTextSize(dp(15));
   p.setColor(0xFFFFD700);p.setTextAlign(Paint.Align.CENTER);
   TrafficCar bk2=currentBankTruck();
   String dir=bk2==null?"↑":bk2.x<carX-0.08f?"↖":bk2.x>carX+0.08f?"↗":"↑";
   cv.drawText("🏦 "+dir+" "+num(bankDistanceM)+" m",bx+bw/2,by+dp(21),p);}
  // Next fuel bottle distance: small pill at the top, directly
  // below the bank-truck pill when both are showing.
  {
   float fw=dp(76);
   float fx=W/2-fw/2;
   float fy=hudY;hudY+=dp(27);
   hudPanelPath(cv,p,fx,fy,fw,dp(22),dp(8));
   p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(15));
   p.setColor(rFuel<=FUEL_LOW?0xFFF87171:0xFFFCA5A5);
   p.setTextAlign(Paint.Align.CENTER);
   cv.drawText(fuelIcon()+" ↑ "+num(fuelDistanceAheadM())+"m",fx+fw/2,fy+dp(15),p);}
  // v7.5 top-centre event banner (Bank Truck/police/robbery): below
  // HUD, animated, never at the bottom, beautiful in landscape too.
  if(rElapsedMs<rEventBannerUntilMs&&!rEventBanner.isEmpty()){
   // Premium banner: word-wrapped (max 3 lines) + auto-shrink so
   // text is never clipped, portrait or landscape.
   p.setTypeface(Typeface.DEFAULT_BOLD);
   float maxBw=Math.min(W-dp(24),land?W-dp(270):dp(340));
   maxBw=Math.max(dp(200),maxBw);
   float ts=dp(11.5f);
   java.util.List<String> lines=new ArrayList<>();
   for(int attempt=0;attempt<8;attempt++){
    p.setTextSize(ts);lines.clear();
    String cur="";
    for(String w:rEventBanner.split(" ")){
     String cand=cur.isEmpty()?w:cur+" "+w;
     if(p.measureText(cand)<=maxBw-dp(30)||cur.isEmpty())cur=cand;
     else{lines.add(cur);cur=w;}}
    if(!cur.isEmpty())lines.add(cur);
    if(lines.size()<=3)break;ts-=dp(0.7f);}
   if(lines.size()>3){lines=new ArrayList<>(lines.subList(0,3));
    lines.set(2,lines.get(2)+"…");}
   float textW=0;for(String ln:lines)textW=Math.max(textW,p.measureText(ln));
   float bw2=Math.min(maxBw,textW+dp(34));
   float bh2=dp(10)+lines.size()*dp(14);
   float bx2=W/2-bw2/2,by2=hudY;hudY+=bh2+dp(4);
   float pulseB=animOn()?0.5f+0.5f*(float)Math.sin(rElapsedMs/220.0):1f;
   p.setColor((int)(0x33+0x33*pulseB)<<24|0xFFD700);
   cv.drawRoundRect(bx2-dp(3),by2-dp(3),bx2+bw2+dp(3),by2+bh2+dp(3),dp(17),dp(17),p);
   p.setShader(new LinearGradient(bx2,by2,bx2,by2+bh2,
    new int[]{0xF2053B2A,0xF2021F16},null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(bx2,by2,bx2+bw2,by2+bh2,dp(15),dp(15),p);p.setShader(null);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.8f));
   p.setColor(0xFFFFD700);
   cv.drawRoundRect(bx2,by2,bx2+bw2,by2+bh2,dp(15),dp(15),p);
   p.setStyle(Paint.Style.FILL);
   p.setShader(new LinearGradient(bx2,by2,bx2+dp(7),by2,
    new int[]{0xFFFFD700,0xFFF59E0B},null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(bx2+dp(2),by2+dp(3),bx2+dp(7),by2+bh2-dp(3),dp(3),dp(3),p);
   p.setShader(null);
   p.setColor(0xFFFFF3C4);p.setTextAlign(Paint.Align.CENTER);
   for(int i=0;i<lines.size();i++)
    cv.drawText(lines.get(i),W/2,by2+dp(16)+i*dp(14),p);}
  if(rWanted>0||rRobProgress>0||rCatchProgress>0){
   float bw2=Math.min(W-dp(240),dp(230)),bx2=W/2-bw2/2;
   float by2=hudY;
   hudPanelPath(cv,p,bx2,by2,bw2,dp(34),dp(10));
   p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(12.5f));
   p.setTextAlign(Paint.Align.CENTER);
   TrafficCar hudPolice=currentPolice();
   String stars="";for(int i=0;i<5;i++)stars+=i<rWanted?"⭐":"☆";
   String line=rWanted>0?stars+"  •  🚓 "
     +num(hudPolice==null?0:Math.max(0,Math.round((hudPolice.y-0.84f)*120)))+"m  •  "
     +num(Math.round(rEscapePct*100))+"%"+(rHeliActive?" 🚁":"")
    :rRobProgress>0?t("💰 ডাকাতি চলছে…","💰 Robbery in progress…")
    :t("🚨 ডাকাত ধরুন…","🚨 Catch the robber…");
   p.setColor(0xFFFFFFFF);cv.drawText(line,W/2,by2+dp(15),p);
   float pct=rWanted>0?rEscapePct:rRobProgress>0?rRobProgress:rCatchProgress;
   p.setColor(0xFF134E4A);
   cv.drawRoundRect(bx2+dp(12),by2+dp(22),bx2+bw2-dp(12),by2+dp(27),dp(3),dp(3),p);
   p.setColor(0xFF22C55E);
   cv.drawRoundRect(bx2+dp(12),by2+dp(22),
    bx2+dp(12)+(bw2-dp(24))*Math.max(0.03f,Math.min(1f,pct)),
    by2+dp(27),dp(3),dp(3),p);}
  if(rFuel<=FUEL_LOW&&rFuel>0&&((rElapsedMs/450)%2==0)){
   float ww=dp(118),wx=W/2-ww/2,wy=hudY+dp(38);
   hudPanelPath(cv,p,wx,wy,ww,dp(24),dp(9));
   p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(11));
   p.setColor(0xFFF87171);p.setTextAlign(Paint.Align.CENTER);
   cv.drawText("⚠️ "+fuelIcon()+" "+t("কম!","LOW!"),W/2,wy+dp(16),p);}
  // speedometer directly below the pause button (top-right stack:
  // pause -> speedometer -> coin -> nitro), so the bottom of the
  // road stays free — the horn button lives down there now.
  float sr=land?dp(34):dp(42),scx=W-dp(6)-sr,scy=(land?dp(56):dp(64))+sr;
  p.setShader(new RadialGradient(scx,scy,sr,
   new int[]{0xFF053B2A,0xFF021F16},null,Shader.TileMode.CLAMP));
  cv.drawCircle(scx,scy,sr,p);p.setShader(null);
  p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(3));p.setColor(0xFFFFD700);
  cv.drawCircle(scx,scy,sr,p);
  float a0=135f,sweep=270f;
  for(int v=0;v<=240;v+=20){
   double a=Math.toRadians(a0+sweep*v/240f);
   float r1=sr-dp(9),r2=sr-dp(4);
   p.setStrokeWidth(dp(v%60==0?2.5f:1.5f));
   p.setColor(v>=180?0xFFF59E0B:0xFFD1FAE5);
   cv.drawLine(scx+(float)Math.cos(a)*r1,scy+(float)Math.sin(a)*r1,
    scx+(float)Math.cos(a)*r2,scy+(float)Math.sin(a)*r2,p);
   if(v%80==0){p.setStyle(Paint.Style.FILL);p.setTextSize(land?dp(7.5f):dp(8.5f));
    p.setColor(0xFFD1FAE5);
    cv.drawText(num(v),scx+(float)Math.cos(a)*(sr-dp(16)),
     scy+(float)Math.sin(a)*(sr-dp(16))+dp(3),p);
    p.setStyle(Paint.Style.STROKE);}}
  double na=Math.toRadians(a0+sweep*Math.min(240,raceKmh())/240f);
  p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(dp(4));p.setColor(0xFFFFD700);
  cv.drawLine(scx,scy,scx+(float)Math.cos(na)*(sr-dp(20)),
   scy+(float)Math.sin(na)*(sr-dp(20)),p);
  p.setStyle(Paint.Style.FILL);p.setColor(0xFFFFD700);
  cv.drawCircle(scx,scy,dp(5),p);
  p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(land?dp(14):dp(20));
  p.setColor(0xFFFFFFFF);
  cv.drawText(num(raceKmh()),scx,scy+(land?dp(18):dp(24)),p);
  p.setTextSize(land?dp(8.5f):dp(10));p.setColor(0xFFFFD700);
  cv.drawText("km/h",scx,scy+(land?dp(28):dp(35)),p);
  // coin pill under the speedometer
  float cw=land?dp(62):dp(72),cx2=W-cw-dp(6),
   cy2=scy+sr+dp(6);
  hudPanelPath(cv,p,cx2,cy2,cw,dp(26),dp(8));
  p.setTextSize(dp(16));p.setColor(0xFFFFFFFF);
  cv.drawText("🪙 "+num(rCoins),cx2+cw/2,cy2+dp(18),p);
  // NITRO / speed bar under the coin pill
  float nw=land?dp(98):dp(108),nx=W-nw-dp(6),
   ny=cy2+dp(30);
  hudPanelPath(cv,p,nx,ny,nw,dp(21),dp(8));
  p.setTextSize(dp(10));p.setColor(0xFF7DD3FC);p.setTextAlign(Paint.Align.LEFT);
  cv.drawText("⚡ NITRO",nx+dp(7),ny+dp(16),p);
  float barX=nx+dp(60),barW=nw-dp(66);
  p.setColor(0xFF134E4A);
  cv.drawRoundRect(barX,ny+dp(7),barX+barW,ny+dp(19),dp(5),dp(5),p);
  p.setShader(new LinearGradient(barX,ny,barX+barW,ny,
   new int[]{0xFF22D3EE,0xFF22C55E,0xFFFFD700},null,Shader.TileMode.CLAMP));
  cv.drawRoundRect(barX,ny+dp(7),
   barX+barW*Math.max(0.04f,Math.min(1f,rSpeedFrac)),ny+dp(19),dp(5),dp(5),p);
  p.setShader(null);p.setTextAlign(Paint.Align.CENTER);
  // ---- Race Mode standings: named rivals + metres ahead/behind ----
  // Right side below the NITRO bar. Sorted by real gap: rivals
  // ahead of the player above his row, rivals behind below it.
  // Exact metres up to 100 m, then "100+ m" with the direction.
  if(rRaceMode){
   rivalSorted.clear();
   for(TrafficCar c:traffic)if(c.rival)rivalSorted.add(c);
   if(!rivalSorted.isEmpty()){
    Collections.sort(rivalSorted,
     (a,b)->Float.compare(rivalGapM(b),rivalGapM(a)));
    boolean compact=H<dp(600);
    float rowH=compact?dp(14):dp(16);
    float pw2=dp(112),px2=land?W-pw2-dp(76):W-pw2-dp(6),py2=ny+dp(25);
    float ph2=dp(20)+rowH*(rivalSorted.size()+1)+dp(4);
    hudPanelPath(cv,p,px2,py2,pw2,ph2,dp(12));
    p.setTypeface(Typeface.DEFAULT_BOLD);
    p.setTextAlign(Paint.Align.LEFT);p.setTextSize(dp(10.5f));
    p.setColor(0xFFFFD700);
    cv.drawText("🏁",px2+dp(7),py2+dp(14),p);
    p.setTextAlign(Paint.Align.RIGHT);p.setTextSize(dp(10));
    p.setColor(0xFFD1FAE5);
    cv.drawText(num(racePosition())+"/"+num(rivalSorted.size()+1),px2+pw2-dp(7),py2+dp(14),p);
    int idx=0;boolean youDrawn=false;
    for(int rank=1;rank<=rivalSorted.size()+1;rank++){
     TrafficCar rv=idx<rivalSorted.size()?rivalSorted.get(idx):null;
     boolean you=!youDrawn&&(rv==null||rivalGapM(rv)<=0);
     if(!you)idx++;
     float ry=py2+dp(20)+rowH*(rank-1);
     if(you){
      youDrawn=true;
      p.setColor(0x33FFD700);
      cv.drawRoundRect(px2+dp(4),ry+dp(1),px2+pw2-dp(4),ry+rowH-dp(1),
       dp(6),dp(6),p);
      p.setTextAlign(Paint.Align.LEFT);
      p.setTextSize(dp(10.5f));
      p.setColor(0xFFFFFFFF);
      cv.drawText(num(rank)+". "+t("আপনি","You"),
       px2+dp(7),ry+rowH-dp(4),p);
      p.setTextAlign(Paint.Align.RIGHT);p.setColor(0xFFFFD700);
      cv.drawText("🏁 "+num(Math.max(0,RACE_FINISH_M-(int)rDistance))+" m",
       px2+pw2-dp(7),ry+rowH-dp(4),p);
     }else{
      p.setColor(rv.color);
      cv.drawCircle(px2+dp(11),ry+rowH/2,dp(3.5f),p);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.2f));
      p.setColor(0xFFFFFFFF);
      cv.drawCircle(px2+dp(11),ry+rowH/2,dp(3.5f),p);
      p.setStyle(Paint.Style.FILL);
      p.setTextAlign(Paint.Align.LEFT);
      p.setTextSize(dp(10.5f));
      p.setColor(0xFFFFFFFF);
      cv.drawText(num(rank)+". "+rivalName(rv),
       px2+dp(18),ry+rowH-dp(4),p);
      p.setTextAlign(Paint.Align.RIGHT);
      p.setColor(rivalGapM(rv)>0?0xFFFCA5A5:0xFF6EE7B7);
      cv.drawText(rivalGapShort(rv),px2+pw2-dp(7),ry+rowH-dp(4),p);}}
    p.setTextAlign(Paint.Align.CENTER);}}
  // ---- vertical FUEL bar, left hand side ----
  // v6.1 (user screenshot): panel centre at the marked spot,
  // ~55.3% of the board height, middle-left where the restart
  // button used to be (restart moved up under the camera icon).
  // Clamped so it never overlaps the camera/restart stack above
  // (bottom of restart + 8dp) nor the ◀ ▶ arrows below (their
  // top is 80dp from the bottom; keep a 12dp gap) on short boards.
  // The bar runs top-to-bottom: full = green at the top, draining
  // down through yellow to flashing red near empty.
  {
   float fpw=land?dp(150):dp(50),fph=land?dp(30):dp(150);
   float fpx=dp(8);
   float fpy=land?(my+mh+dp(5)):Math.max(dp(302),Math.min(H*0.553f-fph/2,H-dp(92)-fph));
   boolean low=rFuel<=FUEL_LOW;
   boolean flash=low&&animOn()&&((rElapsedMs/320)%2==0);
   hudPanelPath(cv,p,fpx,fpy,fpw,fph,dp(14));
   if(flash){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(3));
    p.setColor(0xFFEF4444);
    cv.drawRoundRect(fpx+dp(2),fpy+dp(2),fpx+fpw-dp(2),fpy+fph-dp(2),dp(12),dp(12),p);
    p.setStyle(Paint.Style.FILL);}
   p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextAlign(Paint.Align.CENTER);
   if(land){ // horizontal fuel: icon + bar + % in one row, no overlap
    p.setTextAlign(Paint.Align.LEFT);p.setTextSize(dp(14));
    p.setColor(0xFFFFFFFF);cv.drawText(fuelIcon(),fpx+dp(6),fpy+dp(24),p);
    p.setTextSize(dp(9.5f));p.setColor(low?0xFFF87171:0xFFFFD700);
    cv.drawText((low?"⚠ ":"")+(isElectricVehicle()?"BATTERY":"FUEL"),fpx+dp(28),fpy+dp(24),p);
    float bx3=fpx+dp(88),bw3=dp(34);
    p.setColor(0xFF1F2937);
    cv.drawRoundRect(bx3,fpy+dp(11),bx3+bw3,fpy+dp(25),dp(6),dp(6),p);
    float fr2=Math.max(0f,Math.min(1f,rFuel/FUEL_MAX));
    p.setColor(rFuel>50f?0xFF22C55E:rFuel>FUEL_LOW?0xFFFACC15:0xFFEF4444);
    if(fr2>0.01f)cv.drawRoundRect(bx3,fpy+dp(11),bx3+bw3*fr2,fpy+dp(25),dp(6),dp(6),p);
    p.setTextSize(dp(12));p.setColor(low?0xFFF87171:0xFFFFFFFF);
    cv.drawText(num(Math.round(rFuel))+"%",bx3+bw3+dp(4),fpy+dp(24),p);
    p.setTextAlign(Paint.Align.CENTER);
   }else{
   p.setTextSize(dp(16));p.setColor(0xFFFFFFFF);
   cv.drawText(fuelIcon(),fpx+fpw/2,fpy+dp(21),p);
   p.setTextSize(dp(9.5f));p.setColor(low?0xFFF87171:0xFFFFD700);
   cv.drawText((low?"⚠ ":"")+(isElectricVehicle()?"BATTERY":"FUEL"),fpx+fpw/2,fpy+dp(35),p);
   float barX2=fpx+dp(17),barW2=dp(20);
   float barTop=fpy+dp(42),barBot=fpy+fph-dp(30),barH=barBot-barTop;
   p.setColor(0xFF1F2937);
   cv.drawRoundRect(barX2,barTop,barX2+barW2,barBot,dp(7),dp(7),p);
   float frac=Math.max(0f,Math.min(1f,rFuel/FUEL_MAX));
   int fuelColor=rFuel>50f?0xFF22C55E:rFuel>FUEL_LOW?0xFFFACC15:0xFFEF4444;
   if(frac>0.005f){
    float fillTop=barBot-barH*frac;
    p.setShader(new LinearGradient(barX2,fillTop,barX2,barBot,
     new int[]{blend(fuelColor,0xFFFFFFFF,0.35f),fuelColor,
      shade(fuelColor,0.65f)},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(barX2,fillTop,barX2+barW2,barBot,dp(7),dp(7),p);
    p.setShader(null);}
   // quarter ticks + labels on the right of the bar
   p.setTextSize(dp(7.5f));p.setColor(0xFFD1FAE5);
   p.setTextAlign(Paint.Align.LEFT);
   for(int q=0;q<=4;q++){
    float qy=barTop+barH*q/4f;
    p.setColor(0xAAFFFFFF);
    cv.drawRect(barX2+barW2+dp(1),qy-dp(0.7f),barX2+barW2+dp(5),qy+dp(0.7f),p);
    p.setColor(0xFFD1FAE5);
    cv.drawText(num(100-q*25),barX2+barW2+dp(6),qy+dp(2.5f),p);}
   p.setTextAlign(Paint.Align.CENTER);
   p.setTextSize(dp(13));p.setColor(low?0xFFF87171:0xFFFFFFFF);
   cv.drawText(num(Math.round(rFuel))+"%",fpx+fpw/2,fpy+fph-dp(9),p);
   }
  }
  p.setTypeface(Typeface.DEFAULT);}
 void showRacing(){stopTimers();screen="racing";backTo=()->showGames();palette();
  bestRacingCached=sp().getInt("best_racing",0);
  // Preload racing sounds on entry so no asset load happens mid-run.
  try{premiumSoundId("engine_loop.wav");premiumSoundId("engine_rev.wav");premiumSoundId("coin.wav");
   premiumSoundId("overtake.wav");premiumSoundId(hornFile());
   premiumSoundId(isElectricVehicle()?"ev_charge.wav":"fuel_fill.wav");
   premiumSoundId("police_siren.wav");premiumSoundId("robber_alert.wav");premiumSoundId("train.wav");
   premiumSoundId("crash.wav");}catch(Throwable ignored){}
  rMode=Math.max(0,Math.min(3,sp().getInt("racing_mode",rMode)));
  if(rMode==3&&!hasTier(Gold.TIER_RACING_EXTREME))rMode=1;
  rControlMode=Math.max(0,Math.min(2,sp().getInt("racing_control",0)));
  racingInfoTv=null;
  LinearLayout l=col();l.setPadding(0,0,0,0);
  racingBoard=new View(this){
   protected void onMeasure(int w,int h){
    int mh=MeasureSpec.getMode(h)==MeasureSpec.UNSPECIFIED?dp(300):MeasureSpec.getSize(h);
    setMeasuredDimension(MeasureSpec.getSize(w),Math.max(dp(170),mh));}
   protected void onDraw(Canvas cv){super.onDraw(cv);
    int saveCount=cv.save();
    try{drawRacingBoard(cv);raceDrawErrors=0;}
    catch(Throwable err){raceDrawErrors++;}
    finally{try{cv.restoreToCount(saveCount);}catch(Throwable ignored){}}}
   void drawRacingBoard(Canvas cv){
    float W=getWidth(),H=getHeight();if(W<10||H<10)return;rBoardW=W;rBoardH=H;
    Paint p=racePaint;p.reset();p.setFlags(Paint.ANTI_ALIAS_FLAG);
    cv.drawColor(0xFF052E16); // opaque base: never a half-transparent frame
    long now=System.currentTimeMillis();
    float horizon=H*(rCamHigh?0.27f:0.335f);
    // ---- sky, sun, clouds ----
    boolean night=rWeather==2||rWeather==3;
    boolean rain=rWeather==1||rWeather==3;
    int season=seasonalKind();
    int[] skyCols=night?SKY_NIGHT:rain?SKY_RAIN:season==1?SKY_WINTER
     :season==2?SKY_SUMMER:SKY_DAY;
    int sKey=(night?1:0)|(rain?2:0)|(season<<2)|(rMap<<6)|(rCamHigh?512:0);
    if(shaderW!=W||shaderH!=H||shaderKey!=sKey){shaderW=W;shaderH=H;shaderKey=sKey;
     skyShader=new LinearGradient(0,0,0,horizon,skyCols,null,Shader.TileMode.CLAMP);
     sunShader=new RadialGradient(W*0.82f,horizon*0.35f,dp(90),
      new int[]{night?0x66E0E7FF:0xCCFFF3C4,0x00FFF3C4},null,Shader.TileMode.CLAMP);
     seaShader=new LinearGradient(W*0.78f,horizon,W,H*0.62f,
      new int[]{0xFF7DD3FC,0xFF0284C7},null,Shader.TileMode.CLAMP);
     hillShader=new LinearGradient(0,horizon-dp(70),0,H*0.62f,
      new int[]{0xFF2F6B3A,0xFF14532D},null,Shader.TileMode.CLAMP);
     int[] gc=rMap==1?GND_CITY:rMap==3?GND_SEA:rMap==4?GND_HILL
      :season==1?GND_SNOW:night?GND_NIGHT:GND_DAY;
     groundShader=new LinearGradient(0,horizon,0,H,gc,null,Shader.TileMode.CLAMP);
     roadShader=new LinearGradient(0,horizon,0,H,ROAD_COLS,null,Shader.TileMode.CLAMP);
     vigShader=new RadialGradient(W/2f,H*0.45f,Math.max(W,H)*0.75f,
      new int[]{0x00000000,0x00000000,0x44000000},
      new float[]{0f,0.65f,1f},Shader.TileMode.CLAMP);}
    p.setShader(skyShader);
    cv.drawRect(0,0,W,horizon+dp(2),p);p.setShader(null);
    p.setShader(sunShader);
    cv.drawCircle(W*0.82f,horizon*0.35f,dp(90),p);p.setShader(null);
    if(night||season==4||season==5||season==6){
     p.setColor(0xFFFDE68A);cv.drawCircle(W*0.82f,horizon*0.35f,dp(17),p);
     p.setColor(skyCols[1]);cv.drawCircle(W*0.82f+dp(8),horizon*0.35f-dp(4),dp(15),p);
     p.setColor(0xFFFFFFFF);
     for(int i=0;i<26;i++){float sx2=W*((i*53%97)/97f);
      float sy2=horizon*((i*29%80)/100f);
      cv.drawCircle(sx2,sy2,dp(1.4f),p);}}
    if(season==4||season==5||season==6){ // lanterns across the sky
     String[] lant=LANTERNS;
     p.setTextAlign(Paint.Align.CENTER);p.setTextSize(dp(19));
     for(int i=0;i<lant.length;i++)
      cv.drawText(lant[i],W*(0.08f+i*0.14f),
       horizon*0.30f+(float)Math.sin(now/500.0+i)*dp(4),p);}
    p.setColor(0xE6FFFFFF);
    for(int i=0;i<7;i++){
     float cx=W*((i*37%100)/100f)+((roadOffset*dp(14)+i*40)%dp(90))-dp(45);
     float cy=horizon*(0.16f+0.11f*(i%4));
     float cw=dp(34+14*(i%3));
     cv.drawOval(cx-cw,cy-dp(9),cx+cw,cy+dp(9),p);
     cv.drawOval(cx-cw*0.55f,cy-dp(16),cx+cw*0.55f,cy+dp(6),p);}
    // distant mountains + city skyline + sea (right), hill (left)
    p.setColor(0xFF8FB4C9);
    float mtnOff=-((roadOffset*dp(3))%dp(30));
    Path mtn=racePath;mtn.reset();mtn.moveTo(W*0.55f+mtnOff,horizon);
    mtn.lineTo(W*0.72f,horizon-dp(42));mtn.lineTo(W*0.84f,horizon-dp(20));
    mtn.lineTo(W*0.94f,horizon-dp(48));mtn.lineTo(W,horizon);mtn.close();
    cv.drawPath(mtn,p);
    p.setColor(0xFF5B7C99);
    for(int i=0;i<14;i++){float bx=W*(0.68f+i*0.023f);
     float bh=dp(18+((i*29)%34));
     cv.drawRect(bx,horizon-bh,bx+dp(9),horizon,p);
     p.setColor(0xCCFDE68A);
     for(int wy=0;wy<3;wy++)cv.drawRect(bx+dp(2),horizon-bh+dp(4+wy*8),
      bx+dp(4),horizon-bh+dp(7+wy*8),p);
     p.setColor(0xFF5B7C99);}
    p.setShader(seaShader);
    Path sea=racePath;sea.reset();sea.moveTo(W*0.86f,horizon);sea.lineTo(W,horizon);
    sea.lineTo(W,H*0.60f);sea.lineTo(W*0.94f,H*0.52f);sea.close();
    cv.drawPath(sea,p);p.setShader(null);
    p.setShader(hillShader);
    Path hill=racePath;hill.reset();hill.moveTo(0,horizon-dp(64));
    hill.quadTo(W*0.16f,horizon-dp(30),W*0.24f,horizon+dp(6));
    hill.lineTo(W*0.10f,H*0.62f);hill.lineTo(0,H*0.66f);hill.close();
    cv.drawPath(hill,p);p.setShader(null);
    // ground base
    p.setShader(groundShader);
    cv.drawRect(0,horizon,W,H,p);p.setShader(null);
    // ---- road trapezoid ----
    float topHalf=roadWAt(-0.20f,W)/2f,botHalf=roadWAt(1.46f,W)/2f;
    // Road polygon follows the same nonlinear projection as the
    // vehicles, so edge lanes/motorcycles sit ON the drawn road.
    Path road=racePath2;road.reset();
    for(int i=0;i<=28;i++){float yy=-0.20f+i*(1.66f/28f);
     float ex=perspX(RACE_ROAD_L,yy,W),ey=perspY(yy,H);
     if(i==0)road.moveTo(ex,ey);else road.lineTo(ex,ey);}
    for(int i=28;i>=0;i--){float yy=-0.20f+i*(1.66f/28f);
     road.lineTo(perspX(RACE_ROAD_R,yy,W),perspY(yy,H));}
    road.close();
    p.setShader(roadShader);
    cv.drawPath(road,p);p.setShader(null);
    cv.save();cv.clipPath(road);
    // Scrolling asphalt bands (perspective segments). v4.2: 22 bands
    // = exactly 2 per lane-dash cycle below, so a dash always sits in
    // the same place relative to the bands. The old 16 bands vs 14
    // dashes beat against each other — dash contrast pulsed as the
    // two patterns drifted in/out of alignment, reading as flicker.
    for(int i=0;i<22;i++){
     float d0=((i/22f)+roadOffset*0.55f)%1f;
     float y0=-0.20f+d0*1.66f,y1=y0+1.66f/22f;
     if(i%2==0){p.setColor(0x0E000000);
      float sy0=perspY(y0,H),sy1=perspY(y1,H);
      cv.drawRect(0,Math.min(sy0,sy1),W,Math.max(sy0,sy1)+dp(2),p);}}
    // Lane dashes in perspective. v4.2 anti-flicker: 11 longer dashes
    // instead of 14 short ones (lower pass frequency + higher duty
    // cycle, so at speed a dash is present in consecutive frames
    // instead of strobing on/off), far dashes fade in instead of
    // shimmering as sub-pixel slivers near the horizon, and a soft
    // translucent smear behind each dash (temporal anti-aliasing,
    // longer with speed) bridges its position between frames so the
    // eye no longer sees a doubled dash.
    float dashTrail=(rRunning&&!rPaused&&rSpeedFrac>0.25f)
     ?0.012f+rSpeedFrac*0.030f:0f;
    for(int ln=1;ln<5;ln++){
     float lx=RACE_ROAD_L+(RACE_ROAD_R-RACE_ROAD_L)*ln/5f;
     for(int i=0;i<11;i++){
      float d=((i/11f)+roadOffset*0.55f)%1f;
      float y0=-0.20f+d*1.66f,y1=y0+0.070f;
      float fade=Math.max(0f,Math.min(1f,(perspScale(y0)-0.02f)/0.34f));
      int alpha=(int)(255f*fade);
      if(alpha<12)continue;
      float x0=perspX(lx,y0,W),x1=perspX(lx,y1,W);
      float w0=Math.max(1f,dp(4)*perspScale(y0));
      float w1=Math.max(1f,dp(4)*perspScale(y1));
      if(dashTrail>0f){
       float yt=y0-dashTrail,xt=perspX(lx,yt,W);
       float wt=Math.max(1f,dp(4)*perspScale(yt));
       p.setColor(Color.argb((int)(alpha*0.26f),248,250,252));
       Path smear=racePath;smear.reset();
       smear.moveTo(xt-wt,perspY(yt,H));smear.lineTo(xt+wt,perspY(yt,H));
       smear.lineTo(x0+w0,perspY(y0,H));smear.lineTo(x0-w0,perspY(y0,H));
       smear.close();cv.drawPath(smear,p);}
      p.setColor(Color.argb(alpha,248,250,252));
      Path dash=racePath;dash.reset();
      dash.moveTo(x0-w0,perspY(y0,H));dash.lineTo(x0+w0,perspY(y0,H));
      dash.lineTo(x1+w1,perspY(y1,H));dash.lineTo(x1-w1,perspY(y1,H));
      dash.close();cv.drawPath(dash,p);}}
    // edge lines
    for(int sd=-1;sd<=1;sd+=2){
     p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
     p.setStrokeWidth(dp(5));p.setColor(0xFFF8FAFC);
     cv.drawLine(W/2+sd*topHalf,horizon,W/2+sd*botHalf,H,p);
     p.setStyle(Paint.Style.FILL);}
    cv.restore();
    // guardrails + posts + trees/lamps scrolling toward viewer.
    // Isolated: a scenery error must never blank traffic/player/HUD.
    try{
    for(int sd=-1;sd<=1;sd+=2){
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(3));
     p.setColor(0x99A8B4C0);
     float gx0=W/2+sd*(topHalf+dp(6)),gx1=W/2+sd*(botHalf+dp(26));
     cv.drawLine(gx0,horizon-dp(4),gx1,H+dp(10),p);
     cv.drawLine(gx0,horizon+dp(2),gx1,H+dp(10),p);
     p.setStyle(Paint.Style.FILL);
     for(int i=0;i<12;i++){
      float cyc=roadOffset*0.55f;
      float d=((i/12f)+cyc)%1f;
      float y=-0.20f+d*1.66f;
      float sy=perspY(y,H),sc=perspScale(y);
      float gx=W/2+sd*(roadWAt(y,W)/2f+dp(8)*sc+dp(4));
      // guardrail post (soft grey, not bright)
      p.setColor(0xFF7A8694);
      cv.drawRect(gx-dp(2)*sc,sy-dp(24)*sc,gx+dp(2)*sc,sy,p);
      // varied scenery with a stable identity per road segment
      long seg=(long)Math.floor(cyc+i/12f)*12L+i;
      drawRoadsideItem(cv,p,gx,sy,sc,sd,seg);}}
    }catch(Throwable ignored){p.setShader(null);p.setStyle(Paint.Style.FILL);}
    // v4.4: speed white streak lines beside the car REMOVED
    // (user request) — cleaner view, less eye strain.
    // ---- traffic + coins, far to near ----
    raceSorted.clear();raceSorted.addAll(traffic);rivalLabelRects.clear();
    Collections.sort(raceSorted,(a,b)->Float.compare(a.y,b.y));
    List<TrafficCar> sorted=raceSorted;
    for(TrafficCar it:sorted){try{
     if(it.y<-0.20f||it.y>1.22f)continue; // beyond horizon / far behind: not drawn, no pop-in cluster
     float sx=perspX(it.x,it.y,W),sy=perspY(it.y,H);
     float sc=perspScale(it.y);
     if(it.roadblock){ // barriers across all lanes except the gap
      for(int ln=0;ln<5;ln++){if(ln==it.variant)continue;
       float bx3=perspX(RACE_LANES[ln],it.y,W);
       float bw3=Math.max(dp(18),roadWAt(it.y,W)/5f*0.92f);
       float bh3=Math.max(dp(12),dp(34)*sc);
       for(int st=0;st<4;st++){p.setColor(st%2==0?0xFFF8FAFC:0xFFDC2626);
        cv.drawRect(bx3-bw3/2+st*bw3/4,sy-bh3,bx3-bw3/2+(st+1)*bw3/4,sy-bh3*0.45f,p);}
       p.setColor(0xFF1F2937);
       cv.drawRect(bx3-bw3*0.42f,sy-bh3*0.45f,bx3-bw3*0.30f,sy,p);
       cv.drawRect(bx3+bw3*0.30f,sy-bh3*0.45f,bx3+bw3*0.42f,sy,p);
       boolean flash=(now/240+ln)%2==0;
       p.setColor(flash?0x55EF4444:0x553B82F6);
       cv.drawCircle(bx3,sy-bh3-dp(6)*sc,dp(12)*sc,p);
       p.setColor(flash?0xFFEF4444:0xFF3B82F6);
       cv.drawCircle(bx3,sy-bh3-dp(6)*sc,Math.max(dp(3),dp(5)*sc),p);}
      float gx3=perspX(RACE_LANES[it.variant],it.y,W);
      p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
      p.setTextSize(Math.max(dp(11),dp(16)*sc));p.setColor(0xFF22C55E);
      cv.drawText("⬇",gx3,sy-dp(30)*sc,p);p.setTypeface(Typeface.DEFAULT);
     }else if(it.spike){ // spike strip over two lanes
      for(int ln=it.variant;ln<=it.variant+1;ln++){
       float bx3=perspX(RACE_LANES[ln],it.y,W);
       float bw3=Math.max(dp(18),roadWAt(it.y,W)/5f*0.95f);
       p.setColor(0xFF111827);
       cv.drawRoundRect(bx3-bw3/2,sy-dp(5)*sc,bx3+bw3/2,sy+dp(5)*sc,dp(3),dp(3),p);
       p.setColor(0xFFF8FAFC);
       for(int sp3=0;sp3<7;sp3++){float tx3=bx3-bw3/2+bw3*(sp3+0.5f)/7f;
        Path tri=racePath;tri.reset();
        tri.moveTo(tx3-dp(3)*sc,sy);tri.lineTo(tx3,sy-dp(13)*sc);
        tri.lineTo(tx3+dp(3)*sc,sy);tri.close();cv.drawPath(tri,p);}}
      p.setTextAlign(Paint.Align.CENTER);p.setTextSize(Math.max(dp(12),dp(17)*sc));
      cv.drawText("⚠️",perspX(RACE_LANES[it.variant],it.y,W),sy-dp(22)*sc,p);
     }else if(it.hideSpot){ // green hide parking zone at road edge
      float zw=Math.max(dp(34),roadWAt(it.y,W)/5f*1.05f);
      float zh=Math.max(dp(26),dp(64)*sc);
      p.setColor(0x5522C55E);
      cv.drawRoundRect(sx-zw/2,sy-zh/2,sx+zw/2,sy+zh/2,dp(8),dp(8),p);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.6f,dp(3)*sc));
      p.setColor(0xFF22C55E);
      cv.drawRoundRect(sx-zw/2,sy-zh/2,sx+zw/2,sy+zh/2,dp(8),dp(8),p);
      p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
      p.setTextSize(Math.max(dp(16),dp(30)*sc));
      cv.drawText("🅿️",sx,sy+dp(4)*sc,p);
      p.setTypeface(Typeface.DEFAULT_BOLD);
      p.setTextSize(Math.max(dp(9),dp(12)*sc));p.setColor(0xFFFFFFFF);
      cv.drawText(t("লুকান","HIDE"),sx,sy-zh/2-dp(5),p);
      p.setTypeface(Typeface.DEFAULT);
     }else if(it.coin&&it.bag){
      // 500-coin bank bag: big golden sack, clearly labelled.
      // v5.5: it visibly FALLS from the truck's rear door --
      // drawn raised above its road position, dropping with a
      // small bounce, shadow on the road below, gold sparkles
      // trailing, so the whole drop scene is seen.
      float r=Math.max(dp(8),dp(21)*sc)*(it.vault?1.45f:it.golden?1.30f:1f);
      long bagAge=it.bornMs>0?rElapsedMs-it.bornMs:9999;
      float fallT=Math.min(1f,bagAge/950f);
      float lift=dp(52)*sc*(1f-fallT*fallT);
      if(bagAge>950&&bagAge<1300)
       lift+=dp(7)*sc*(float)Math.sin((bagAge-950)/350.0*Math.PI);
      if(lift>dp(2)){ // road shadow + sparkle trail while falling
       p.setColor(0x55000000);
       cv.save();cv.scale(1f,0.32f,sx,sy+r*0.95f);
       cv.drawCircle(sx,sy+r*0.95f,r*0.85f,p);cv.restore();
       for(int si=0;si<6;si++){
        float sa=bagAge/90f+si*1.05f;
        p.setColor(0xCCFFD700);
        cv.drawCircle(sx+(float)Math.sin(sa)*r*0.7f,
         sy-lift+r*0.4f+si*r*0.22f,Math.max(1.2f,r*0.09f),p);}}
      sy-=lift;
      float pulse=animOn()?1f+0.10f*(float)Math.sin(now/160.0):1f;
      p.setColor(it.vault?0x66059669:it.golden?0x88FFD700:0x33F59E0B);
      cv.drawCircle(sx,sy,r*(it.golden||it.vault?1.65f:1.45f)*pulse,p);
      p.setStyle(Paint.Style.STROKE);
      p.setStrokeWidth(Math.max(1.5f,dp(it.golden||it.vault?4:3)*sc));
      p.setColor(it.vault?0xFF34D399:it.golden?0xFFFFE066:0xFFD97706);
      cv.drawCircle(sx,sy,r*1.28f*pulse,p);
      if(it.golden||it.vault){p.setColor(0xAAFFFFFF);
       for(int si=0;si<10;si++){double aa=now/420.0+si*Math.PI/5;
        cv.drawCircle(sx+(float)Math.cos(aa)*r*1.45f*pulse,
         sy+(float)Math.sin(aa)*r*1.45f*pulse,Math.max(1.4f,r*0.07f),p);}}
      p.setStyle(Paint.Style.FILL);
      // sack: normal dull tan, golden bright gold, vault emerald
      p.setShader(new RadialGradient(sx-r*0.3f,sy-r*0.25f,r*1.5f,
       it.vault?new int[]{0xFFA7F3D0,0xFF059669,0xFF022C22}
        :it.golden?new int[]{0xFFFFFFFF,0xFFFFD700,0xFFB45309}
        :new int[]{0xFFFDE68A,0xFFD97706,0xFF78350F},null,Shader.TileMode.CLAMP));
      Path sack=new Path();
      sack.moveTo(sx-r*0.28f,sy-r*0.78f);
      sack.quadTo(sx,sy-r*1.02f,sx+r*0.28f,sy-r*0.78f);
      sack.quadTo(sx+r*0.95f,sy-r*0.05f,sx+r*0.82f,sy+r*0.62f);
      sack.quadTo(sx+r*0.55f,sy+r*1.0f,sx,sy+r*1.0f);
      sack.quadTo(sx-r*0.55f,sy+r*1.0f,sx-r*0.82f,sy+r*0.62f);
      sack.quadTo(sx-r*0.95f,sy-r*0.05f,sx-r*0.28f,sy-r*0.78f);
      sack.close();cv.drawPath(sack,p);p.setShader(null);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.4f,dp(2.5f)*sc));
      p.setColor(0xFF92400E);cv.drawPath(sack,p);p.setStyle(Paint.Style.FILL);
      p.setColor(0xFFB45309);
      cv.drawRoundRect(sx-r*0.34f,sy-r*0.82f,sx+r*0.34f,sy-r*0.58f,r*0.10f,r*0.10f,p);
      p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
      p.setTextSize(r*(it.vault?0.60f:0.78f));
      p.setColor(it.vault?0xFFFFD700:0xFF7C2D12);
      cv.drawText(it.vault?"🏦":it.golden?"★":"৳",sx,sy+r*0.34f,p);
      if(it.golden||it.vault){ // crown + big sparkles: unmistakably golden
       p.setColor(0xFFFFD700);Path crown=new Path();
       crown.moveTo(sx-r*0.55f,sy-r*1.05f);crown.lineTo(sx-r*0.55f,sy-r*1.45f);
       crown.lineTo(sx-r*0.22f,sy-r*1.18f);crown.lineTo(sx,sy-r*1.58f);
       crown.lineTo(sx+r*0.22f,sy-r*1.18f);crown.lineTo(sx+r*0.55f,sy-r*1.45f);
       crown.lineTo(sx+r*0.55f,sy-r*1.05f);crown.close();cv.drawPath(crown,p);
       p.setColor(0xFFDC2626);cv.drawCircle(sx,sy-r*1.22f,r*0.10f,p);
       for(int si=0;si<8;si++){double aa=now/300.0+si*Math.PI/4;
        float spx=sx+(float)Math.cos(aa)*r*1.55f,spy=sy+(float)Math.sin(aa)*r*1.35f;
        p.setColor(0xFFFFF3C4);cv.drawCircle(spx,spy,r*0.10f,p);}}
      // label pill above the bag
      String bl=(it.vault?"🏦 VAULT ":it.golden?"✨ GOLDEN ":"💰 ")+num(it.coinValue)+" 🪙";
      p.setTextSize(Math.max(dp(11),dp(15)*sc));
      float bw2=p.measureText(bl)+dp(16),bh2=dp(24);
      float bx2=Math.max(bw2/2+dp(4),Math.min(W-bw2/2-dp(4),sx));
      float by2=Math.max(bh2/2+dp(4),sy-r*1.55f);
      p.setColor(0xF204120B);
      cv.drawRoundRect(bx2-bw2/2,by2-bh2/2,bx2+bw2/2,by2+bh2/2,dp(12),dp(12),p);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(0xFFFFD700);
      cv.drawRoundRect(bx2-bw2/2,by2-bh2/2,bx2+bw2/2,by2+bh2/2,dp(12),dp(12),p);
      p.setStyle(Paint.Style.FILL);p.setColor(0xFFFFF8E7);
      cv.drawText(bl,bx2,by2+dp(5),p);p.setTypeface(Typeface.DEFAULT);
     }else if(it.fuel){
      // Red jerry can / fuel bottle on the road: handle, cap,
      // white ⛽ marking and a pulsing red glow so it is spotted
      // from far and never confused with a gold coin.
      float cw2=Math.max(dp(9),dp(25)*sc),ch2=cw2*1.18f;
      float pulse=animOn()?1f+0.12f*(float)Math.sin(now/150.0):1f;
      p.setColor(0x55EF4444);cv.drawCircle(sx,sy,cw2*0.95f*pulse,p);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.4f,dp(2.5f)*sc));
      p.setColor(0xFFF87171);cv.drawCircle(sx,sy,cw2*0.80f*pulse,p);
      p.setStyle(Paint.Style.FILL);
      p.setColor(0x55000000);
      cv.save();cv.scale(1f,0.32f,sx,sy+ch2*0.52f);
      cv.drawCircle(sx,sy+ch2*0.52f,cw2*0.55f,p);cv.restore();
      // handle
      p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
      p.setStrokeWidth(Math.max(2f,cw2*0.13f));p.setColor(0xFF991B1B);
      cv.drawRoundRect(sx-cw2*0.30f,sy-ch2*0.62f,sx+cw2*0.30f,sy-ch2*0.34f,
       cw2*0.14f,cw2*0.14f,p);
      p.setStyle(Paint.Style.FILL);
      // can body
      boolean ev=isElectricVehicle();
      p.setShader(new LinearGradient(sx-cw2/2,sy,sx+cw2/2,sy,
       ev?new int[]{0xFF082F49,0xFF0284C7,0xFFBAE6FD,0xFF0369A1,0xFF082F49}
        :new int[]{0xFF7F1D1D,0xFFEF4444,0xFFFCA5A5,0xFFB91C1C,0xFF7F1D1D},
       new float[]{0f,0.3f,0.52f,0.78f,1f},Shader.TileMode.CLAMP));
      cv.drawRoundRect(sx-cw2/2,sy-ch2/2,sx+cw2/2,sy+ch2/2,cw2*0.16f,cw2*0.16f,p);
      p.setShader(null);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.2f,dp(2)*sc));
      p.setColor(0xFF450A0A);
      cv.drawRoundRect(sx-cw2/2,sy-ch2/2,sx+cw2/2,sy+ch2/2,cw2*0.16f,cw2*0.16f,p);
      // jerry-can X ribs
      p.setStrokeWidth(Math.max(1.2f,cw2*0.07f));p.setColor(0x66FFFFFF);
      cv.drawLine(sx-cw2*0.34f,sy-ch2*0.34f,sx+cw2*0.34f,sy+ch2*0.34f,p);
      cv.drawLine(sx+cw2*0.34f,sy-ch2*0.34f,sx-cw2*0.34f,sy+ch2*0.34f,p);
      p.setStyle(Paint.Style.FILL);
      // cap
      p.setColor(0xFF111827);
      cv.drawRoundRect(sx+cw2*0.16f,sy-ch2*0.60f,sx+cw2*0.42f,sy-ch2*0.42f,
       cw2*0.06f,cw2*0.06f,p);
      // white fuel label
      p.setColor(0xF2FFFFFF);
      cv.drawRoundRect(sx-cw2*0.34f,sy-ch2*0.20f,sx+cw2*0.34f,sy+ch2*0.20f,
       cw2*0.10f,cw2*0.10f,p);
      p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
      p.setTextSize(cw2*0.42f);p.setColor(ev?0xFF0369A1:0xFFB91C1C);
      cv.drawText(ev?"🔋":"⛽",sx,sy+cw2*0.15f,p);
      p.setTypeface(Typeface.DEFAULT);
     }else if(it.ramp){ // clearly marked jump ramp on the road
      float rw=Math.max(dp(34),dp(74)*sc),rh=Math.max(dp(20),dp(44)*sc);
      Path wedge=racePath;wedge.reset();
      wedge.moveTo(sx-rw/2,sy+rh/2);wedge.lineTo(sx+rw/2,sy+rh/2);
      wedge.lineTo(sx+rw/2,sy-rh/2);wedge.close();
      p.setColor(0xFF334155);cv.drawPath(wedge,p);
      cv.save();cv.clipPath(wedge);
      for(int i=0;i<5;i++){p.setColor(i%2==0?0xFFFFD700:0xFF111827);
       float xx=sx-rw/2+i*rw/5f;
       cv.drawRect(xx,sy-rh/2,xx+rw/10f,sy+rh/2,p);}
      cv.restore();
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.5f,dp(2.5f)*sc));
      p.setColor(0xFFFFFFFF);cv.drawPath(wedge,p);p.setStyle(Paint.Style.FILL);
      p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
      p.setTextSize(Math.max(dp(11),dp(17)*sc));p.setColor(0xFF38BDF8);
      cv.drawText("⤴️ JUMP",sx,sy-rh*0.72f,p);p.setTypeface(Typeface.DEFAULT);
     }else if(it.coin&&isPickup(it)){
      float r=Math.max(dp(9),dp(19)*sc);
      float pulse=animOn()?1f+0.14f*(float)Math.sin(now/150.0):1f;
      p.setColor(0x55FFD700);cv.drawCircle(sx,sy,r*1.25f*pulse,p);
      p.setColor(0xF204120B);cv.drawCircle(sx,sy,r*pulse,p);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.5f,dp(3)*sc));
      p.setColor(0xFFFFD700);cv.drawCircle(sx,sy,r*pulse,p);
      p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
      p.setTextSize(r*0.95f);p.setColor(0xFFFFFFFF);
      cv.drawText(pickupIcon(it),sx,sy+r*0.34f,p);
     }else if(it.coin){
      float r=Math.max(dp(3.5f),dp(13)*sc);
      float pulse=animOn()?1f+0.12f*(float)Math.sin(now/140.0):1f;
      p.setColor(0x55FFD700);cv.drawCircle(sx,sy,r*1.45f*pulse,p);
      p.setShader(new RadialGradient(sx-r*0.3f,sy-r*0.35f,r*1.2f,
       new int[]{0xFFFFF3C4,0xFFFFD700,0xFFB45309},null,Shader.TileMode.CLAMP));
      cv.drawCircle(sx,sy,r*pulse,p);p.setShader(null);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.2f,dp(2)*sc));
      p.setColor(0xFFFFFFFF);cv.drawCircle(sx,sy,r*pulse,p);
      p.setStyle(Paint.Style.FILL);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,dp(2.5f)*sc));
      p.setColor(0xFF92400E);cv.drawCircle(sx,sy,r*pulse,p);
      p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
      p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(r*0.72f);
      p.setColor(0xFF92400E);cv.drawText("★",sx,sy+r*0.36f,p);
      p.setTypeface(Typeface.DEFAULT);
     }else{
      float vw=Math.max(it.type==2?dp(26):dp(15),W*0.132f*sc*vehScaleW(it)/0.96f);
      if(it.police){vw=Math.min(vw,W*0.125f);sy=Math.min(sy,H-vw*0.62f);}
      // visibility: dark shadow + light outline + tail-light glow,
      // clear in night/rain/every map and landscape
      p.setColor(0x66000000);cv.save();cv.scale(1f,0.30f,sx,sy+vw*0.42f);
      cv.drawCircle(sx,sy+vw*0.42f,vw*0.56f,p);cv.restore();
      if(it.type==2){p.setColor(0x38FFFFFF);cv.drawCircle(sx,sy,vw*0.62f,p);}
      p.setColor(0x44EF4444);
      cv.drawCircle(sx-vw*0.34f,sy+vw*0.24f,vw*0.09f,p);
      cv.drawCircle(sx+vw*0.34f,sy+vw*0.24f,vw*0.09f,p);
      boolean blink=it.hornUntil>now&&it.hornDir!=0&&((now/180)%2==0);
      float doorOpen=0f;
      if(it.type==3&&it.doorStartMs>0){
       if(!it.droppedBag)doorOpen=Math.max(0f,Math.min(1f,
        (rElapsedMs-it.doorStartMs)/1400f)); // doors swing open
       else if(it.bagDropMs>0)doorOpen=Math.max(0f,Math.min(1f,
        1f-(rElapsedMs-it.bagDropMs)/700f));} // then close as it escapes
      drawRearVehicle(cv,sx,sy,vw,it.police?0xFF111827:it.color,false,it.type,it.variant,
       it.hornUntil>now?it.hornDir:0,blink,doorOpen);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.2f,dp(2)*sc));
      p.setColor(it.guard?0xFF22C55E:it.bagRobber?0xFFEF4444:0xAAFFFFFF);
      cv.drawRoundRect(sx-vw*0.52f,sy-vw*0.55f,sx+vw*0.52f,sy+vw*0.50f,
       vw*0.14f,vw*0.14f,p);p.setStyle(Paint.Style.FILL);
      if(it.robTarget||it.robber){
       p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(2f,dp(3)*sc));
       p.setColor(it.robTarget?0xFFFFD700:0xFFEF4444);
       cv.drawRoundRect(sx-vw*0.56f,sy-vw*0.60f,sx+vw*0.56f,sy+vw*0.54f,
        vw*0.16f,vw*0.16f,p);p.setStyle(Paint.Style.FILL);
       p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
       p.setTextSize(Math.max(dp(10),vw*0.19f));
       p.setColor(it.robTarget?0xFFFFD700:0xFFFCA5A5);
       cv.drawText(it.robTarget?"💰 TARGET":"🚨 ROBBER",sx,sy-vw*0.68f,p);
       p.setTypeface(Typeface.DEFAULT);}
      if(it.guard||it.bagRobber){
       p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
       p.setTextSize(Math.max(dp(9),vw*0.17f));
       p.setColor(it.guard?0xFFBBF7D0:0xFFFECACA);
       cv.drawText(it.guard?"🛡️ GUARD":"🚨 ROBBER",sx,sy-vw*0.62f,p);
       p.setTypeface(Typeface.DEFAULT);}
      if(it.police||it.rival){
       p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
       p.setTextSize(Math.max(dp(9),vw*0.20f));
       if(it.police){boolean red=(now/220)%2==0;
        p.setColor(red?0x55EF4444:0x553B82F6);
        cv.drawCircle(sx-vw*0.22f,sy-vw*0.52f,vw*0.24f,p);
        p.setColor(red?0x553B82F6:0x55EF4444);
        cv.drawCircle(sx+vw*0.22f,sy-vw*0.52f,vw*0.24f,p);
        p.setColor(red?0xFFEF4444:0xFF3B82F6);
        cv.drawCircle(sx-vw*0.22f,sy-vw*0.52f,Math.max(dp(4),vw*0.10f),p);
        p.setColor(red?0xFF3B82F6:0xFFEF4444);
        cv.drawCircle(sx+vw*0.22f,sy-vw*0.52f,Math.max(dp(4),vw*0.10f),p);
        p.setColor(0xFFFFFFFF);cv.drawText("POLICE",sx,sy+vw*0.10f,p);}
       else{String label=rivalName(it)+" "+rivalGapShort(it);
        p.setTextSize(dp(10.5f));
        float lw=p.measureText(label)+dp(12),lh=dp(17);
        float lx=Math.max(lw/2+dp(4),Math.min(W-lw/2-dp(4),sx));
        float ly=Math.max(lh/2+dp(4),sy-vw*0.60f);
        // stack labels upward instead of overlapping each other
        for(int guard=0;guard<6;guard++){boolean hit=false;
         for(RectF q:rivalLabelRects)if(Math.abs(q.centerX()-lx)<(q.width()+lw)/2+dp(3)
          &&Math.abs(q.centerY()-ly)<lh+dp(3)){hit=true;break;}
         if(!hit)break;ly-=lh+dp(3);if(ly<lh/2+dp(4)){ly=lh/2+dp(4);break;}}
        rivalLabelRects.add(new RectF(lx-lw/2,ly-lh/2,lx+lw/2,ly+lh/2));
        p.setColor(0xE6021F16);
        cv.drawRoundRect(lx-lw/2,ly-lh/2,lx+lw/2,ly+lh/2,dp(10),dp(10),p);
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.6f));
        p.setColor(0xFFFFD700);
        cv.drawRoundRect(lx-lw/2,ly-lh/2,lx+lw/2,ly+lh/2,dp(10),dp(10),p);
        p.setStyle(Paint.Style.FILL);p.setColor(0xFFFFFFFF);
        cv.drawText(label,lx,ly+dp(3.5f),p);}
       p.setTypeface(Typeface.DEFAULT);}
      if(it.type==3&&(it.horned||!it.droppedBag)){
       boolean fb=(now/200)%2==0;
       p.setColor(fb?0x66F59E0B:0x66FFD700);
       cv.drawCircle(sx-vw*0.30f,sy-vw*0.58f,vw*0.16f,p);
       cv.drawCircle(sx+vw*0.30f,sy-vw*0.58f,vw*0.16f,p);
       p.setColor(fb?0xFFF59E0B:0xFFFFD700);
       cv.drawCircle(sx-vw*0.30f,sy-vw*0.58f,Math.max(dp(3),vw*0.06f),p);
       cv.drawCircle(sx+vw*0.30f,sy-vw*0.58f,Math.max(dp(3),vw*0.06f),p);}
      if(it.type==3&&it.y>-0.17f){
       // No big floating label over the truck. A small red arrow
       // bounces above the roof and points down at the bank truck.
       float aw=Math.max(dp(13),Math.min(dp(24),vw*0.24f));
       float ah=aw*0.92f;
       float bounce=animOn()?(float)Math.abs(Math.sin(now/230.0))*dp(6):dp(3);
       float tipY=Math.max(ah+dp(4),sy-vw*0.58f-bounce);
       float ax=Math.max(aw/2+dp(3),Math.min(W-aw/2-dp(3),sx));
       Path arrow=racePath;arrow.reset();
       arrow.moveTo(ax-aw*0.20f,tipY-ah);
       arrow.lineTo(ax+aw*0.20f,tipY-ah);
       arrow.lineTo(ax+aw*0.20f,tipY-ah*0.42f);
       arrow.lineTo(ax+aw*0.50f,tipY-ah*0.42f);
       arrow.lineTo(ax,tipY);
       arrow.lineTo(ax-aw*0.50f,tipY-ah*0.42f);
       arrow.lineTo(ax-aw*0.20f,tipY-ah*0.42f);
       arrow.close();
       p.setStyle(Paint.Style.FILL);p.setColor(0xFFE11D2E);
       cv.drawPath(arrow,p);
       p.setStyle(Paint.Style.STROKE);p.setStrokeJoin(Paint.Join.ROUND);
       p.setStrokeWidth(Math.max(1.2f,dp(1.6f)));p.setColor(0xFFFFFFFF);
       cv.drawPath(arrow,p);p.setStyle(Paint.Style.FILL);}}
     }catch(Throwable ignored){}} // one vehicle must not blank the rest
    // Bridge / tunnel / train crossing DRAWN (periodic structures)
    try{
     float cyc3=(roadOffset*0.55f)%3.6f;
     int structKind=(int)Math.floor(roadOffset*0.55f/3.6f)%3;
     float sy3=-0.20f+cyc3*0.42f;
     if(sy3>-0.10f&&sy3<0.92f){
      float baseY3=perspY(sy3,H),gs3=perspScale(sy3),gw3=roadWAt(sy3,W);
      float topY3=Math.max(horizon+dp(6),baseY3-dp(190)*gs3);
      if(structKind==0){ // bridge: towers, cables, deck, river sides
       p.setColor(0x6638BDF8);
       cv.drawRect(0,baseY3-dp(10)*gs3,W/2-gw3/2,baseY3+dp(16)*gs3,p);
       cv.drawRect(W/2+gw3/2,baseY3-dp(10)*gs3,W,baseY3+dp(16)*gs3,p);
       p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
       for(int sd=-1;sd<=1;sd+=2){float tx=W/2+sd*gw3*0.56f;
        p.setStrokeWidth(Math.max(3f,dp(9)*gs3));p.setColor(0xFF64748B);
        cv.drawLine(tx,baseY3,tx,topY3,p);
        p.setStrokeWidth(Math.max(1.4f,dp(2.5f)*gs3));p.setColor(0xFFCBD5E1);
        for(int ci=1;ci<=4;ci++)
         cv.drawLine(tx,topY3+ci*dp(16)*gs3,W/2+sd*gw3*(0.56f-ci*0.11f),baseY3-dp(8)*gs3,p);}
       p.setStrokeWidth(Math.max(3f,dp(7)*gs3));p.setColor(0xFF475569);
       cv.drawLine(W/2-gw3*0.62f,baseY3-dp(8)*gs3,W/2+gw3*0.62f,baseY3-dp(8)*gs3,p);
       p.setStyle(Paint.Style.FILL);
      }else if(structKind==1){ // tunnel portal: rock face + dark arch + lights
       p.setColor(0xFF57534E);
       cv.drawRect(W/2-gw3*0.72f,topY3,W/2+gw3*0.72f,baseY3,p);
       p.setColor(0xFF44403C);
       for(int ri=0;ri<6;ri++)cv.drawCircle(W/2-gw3*0.6f+ri*gw3*0.24f,
        topY3+dp(18)*gs3+(ri%2)*dp(16)*gs3,dp(13)*gs3,p);
       p.setColor(0xFF0B0F14);
       Path arch=new Path();
       arch.moveTo(W/2-gw3*0.52f,baseY3);
       arch.lineTo(W/2-gw3*0.52f,topY3+dp(46)*gs3);
       arch.quadTo(W/2,topY3-dp(6)*gs3,W/2+gw3*0.52f,topY3+dp(46)*gs3);
       arch.lineTo(W/2+gw3*0.52f,baseY3);arch.close();cv.drawPath(arch,p);
       p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(2f,dp(4)*gs3));
       p.setColor(0xFFFFD700);cv.drawPath(arch,p);p.setStyle(Paint.Style.FILL);
       for(int li=0;li<5;li++){p.setColor(li%2==0?0xFFFDE68A:0xFFEF4444);
        cv.drawCircle(W/2-gw3*0.44f+li*gw3*0.22f,topY3+dp(30)*gs3,
         Math.max(dp(2.5f),dp(4)*gs3),p);}
      }else{ // train crossing: tracks, barriers, drawn train passing
       float ty=baseY3-dp(26)*gs3;
       p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(2f,dp(3)*gs3));
       p.setColor(0xFF9CA3AF);
       cv.drawLine(0,ty+dp(18)*gs3,W,ty+dp(18)*gs3,p);
       cv.drawLine(0,ty+dp(26)*gs3,W,ty+dp(26)*gs3,p);
       p.setColor(0xFF6B4A2F);
       for(int ti=0;ti<14;ti++){float tx2=ti*W/13f;
        cv.drawLine(tx2,ty+dp(14)*gs3,tx2,ty+dp(30)*gs3,p);}
       float trainX=((now/14f)%(W+dp(340)))-dp(340);
       for(int carI=0;carI<3;carI++){float cx3=trainX+carI*dp(112)*Math.max(0.5f,gs3);
        float cw3=dp(104)*Math.max(0.5f,gs3),ch3=dp(42)*Math.max(0.5f,gs3);
        p.setStyle(Paint.Style.FILL);
        p.setColor(carI==0?0xFF166534:0xFF0E7490);
        cv.drawRoundRect(cx3,ty-ch3,cx3+cw3,ty+dp(16)*gs3,dp(7)*gs3,dp(7)*gs3,p);
        p.setColor(0xFFFFD700);cv.drawRect(cx3,ty-ch3*0.42f,cx3+cw3,ty-ch3*0.30f,p);
        p.setColor(0xFFBAE6FD);
        for(int wi=0;wi<4;wi++)cv.drawRoundRect(cx3+dp(8)*gs3+wi*cw3/4,
         ty-ch3+dp(7)*gs3,cx3+dp(24)*gs3+wi*cw3/4,ty-ch3+dp(20)*gs3,dp(3),dp(3),p);
        p.setColor(0xFF111827);
        cv.drawCircle(cx3+cw3*0.22f,ty+dp(20)*gs3,dp(8)*gs3,p);
        cv.drawCircle(cx3+cw3*0.78f,ty+dp(20)*gs3,dp(8)*gs3,p);}
       // crossing barriers + flashing lights both sides
       for(int sd=-1;sd<=1;sd+=2){float bx4=W/2+sd*gw3*0.60f;
        p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(3f,dp(5)*gs3));
        for(int st=0;st<4;st++){p.setColor(st%2==0?0xFFF8FAFC:0xFFDC2626);
         cv.drawLine(bx4-sd*st*dp(22)*gs3,ty-dp(34)*gs3,
          bx4-sd*(st+1)*dp(22)*gs3,ty-dp(34)*gs3,p);}
        p.setStyle(Paint.Style.FILL);
        boolean fl=(now/260)%2==0;
        p.setColor(fl?0xFFEF4444:0xFF7F1D1D);
        cv.drawCircle(bx4,ty-dp(48)*gs3,Math.max(dp(4),dp(6)*gs3),p);
        p.setColor(fl?0xFF7F1D1D:0xFFEF4444);
        cv.drawCircle(bx4+sd*dp(16)*gs3,ty-dp(48)*gs3,Math.max(dp(4),dp(6)*gs3),p);}
       p.setStyle(Paint.Style.FILL);}}
    }catch(Throwable ignored){p.setStyle(Paint.Style.FILL);}
    // Overhead sign gantries (v4.9): two, spaced far apart so they
    // do not cover the screen every few seconds. The sign stays
    // HIGH overhead — its bottom is capped well above the player
    // car's roof — the car passes UNDER it, then it fades out
    // overhead instead of descending over the car/screen.
    try{
    float signBase=(roadOffset*0.55f)%3.20f;
    long signSerial=(long)Math.floor(roadOffset*0.55f/3.20f);
    String[][] signPairs=rMap==1?new String[][]{{"City Centre ↓","🏙️ City ↓"},
      {"Dhaka ↓","Market ↓"},{"🏙️ City ↓","Station ↓"}}
     :rMap==2?new String[][]{{"🏡 Village ↓","River ↓"},
      {"Dhaka ↓","🏡 Village ↓"},{"Haat ↓","School ↓"}}
     :rMap==3?new String[][]{{"🌉 Bridge ↓","River ↓"},
      {"Dhaka ↓","🌉 Bridge ↓"},{"Padma ↓","Jamuna ↓"}}
     :rMap==4?new String[][]{{"⛰️ Hill ↓","View Point ↓"},
      {"Bandarban ↓","⛰️ Hill ↓"},{"Sajek ↓","Dhaka ↓"}}
     :new String[][]{{"Coastal Hwy ↓","✈ Airport ↓"},
      {"City Centre ↓","Sea Beach ↓"},{"Dhaka ↓","Chattogram ↓"},{"Cox's Bazar ↓","Dhaka ↓"}};
    for(int gk=0;gk<2;gk++){
     float signD=signBase+(gk-1)*3.20f;
     float sy0=-0.20f+signD*1.34f;
     if(sy0<-0.34f||sy0>0.88f)continue;
     float baseY=perspY(sy0,H),gs=perspScale(sy0);
     float gw=roadWAt(sy0,W);
     float signH=Math.min(dp(42),Math.max(dp(16),dp(38)*gs));
     float beamY=Math.min(baseY-dp(150)*gs,H*0.50f-signH);
     float signTop=beamY+dp(6)*gs;
     if(signTop+signH<=0||signTop>=H*0.54f)continue;
     float fadeIn=Math.max(0f,Math.min(1f,(sy0+0.30f)/0.18f));
     float fadeOut=sy0>0.62f?Math.max(0f,1f-(sy0-0.62f)/0.24f):1f;
     int alpha=(int)(255*Math.min(fadeIn,fadeOut));
     if(alpha<10)continue;
     float postL=W/2-gw/2-dp(6)*gs;
     float postR=W/2+gw/2+dp(6)*gs;
     p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
     p.setStrokeWidth(Math.max(2f,dp(5)*gs));
     p.setColor(Color.argb(alpha,71,85,105));
     cv.drawLine(postL,baseY,postL,beamY,p);
     cv.drawLine(postR,baseY,postR,beamY,p);
     p.setStyle(Paint.Style.FILL);
     p.setColor(Color.argb(alpha,51,65,85));
     cv.drawRect(postL,beamY-Math.max(2f,dp(4)*gs),postR,beamY+dp(3)*gs,p);
     float sw=Math.min(gw*0.40f,dp(168));
     for(int sd=-1;sd<=1;sd+=2){
      float sx=W/2+sd*gw*0.24f;
      sx=sd<0?Math.max(sw/2+dp(4),Math.min(W/2-sw/2-dp(4),sx))
             :Math.min(W-sw/2-dp(4),Math.max(W/2+sw/2+dp(4),sx));
      p.setColor(Color.argb(alpha,6,95,70));
      cv.drawRoundRect(sx-sw/2,signTop,sx+sw/2,signTop+signH,
       dp(5)*gs,dp(5)*gs,p);
      p.setStyle(Paint.Style.STROKE);
      p.setStrokeWidth(Math.max(1f,dp(2)*gs));
      p.setColor(Color.argb(alpha,255,255,255));
      cv.drawRoundRect(sx-sw/2,signTop,sx+sw/2,signTop+signH,
       dp(5)*gs,dp(5)*gs,p);
      p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
      p.setTypeface(Typeface.DEFAULT_BOLD);
      String[] pair=signPairs[(int)Math.floorMod(signSerial+gk-1,signPairs.length)];
      String label=sd<0?pair[0]:pair[1];
      float ts2=Math.min(dp(15),Math.max(dp(8),dp(13)*gs));
      p.setTextSize(ts2);
      while(ts2>dp(7)&&p.measureText(label)>sw-dp(12)){
       ts2-=dp(1);p.setTextSize(ts2);}
      p.setColor(Color.argb(alpha,255,255,255));
      cv.drawText(label,sx,signTop+signH*0.64f,p);
      p.setTypeface(Typeface.DEFAULT);}}
    }catch(Throwable ignored){p.setShader(null);p.setStyle(Paint.Style.FILL);}
    // ---- decorated finish line (v7.0): checkered road line +
    // gold arch + FINISH banner + colourful bunting, growing as
    // the player approaches the 1,500 m finish in Race Mode ----
    try{
    if(rRaceMode&&!rRaceFinished){
     float remainM=RACE_FINISH_M-(float)rDistance;
     float fy=0.84f-remainM/RACE_METRES_PER_BOARD_UNIT;
     if(fy>-0.30f&&fy<1.05f){
      float gs=perspScale(fy);
      // checkered line painted across the whole road (2 rows)
      for(int row=0;row<2;row++){
       float y0=fy+row*0.022f,y1=y0+0.022f;
       for(int col=0;col<10;col++){
        float x0=RACE_ROAD_L+(RACE_ROAD_R-RACE_ROAD_L)*col/10f;
        float x1=RACE_ROAD_L+(RACE_ROAD_R-RACE_ROAD_L)*(col+1)/10f;
        p.setColor((row+col)%2==0?0xFFF8FAFC:0xFF111827);
        Path sq=racePath;sq.reset();
        sq.moveTo(perspX(x0,y0,W),perspY(y0,H));
        sq.lineTo(perspX(x1,y0,W),perspY(y0,H));
        sq.lineTo(perspX(x1,y1,W),perspY(y1,H));
        sq.lineTo(perspX(x0,y1,W),perspY(y1,H));
        sq.close();cv.drawPath(sq,p);}}
      // gold glow strip just before the line
      p.setColor(0x66FFD700);
      Path glow=racePath;glow.reset();
      glow.moveTo(perspX(RACE_ROAD_L,fy-0.012f,W),perspY(fy-0.012f,H));
      glow.lineTo(perspX(RACE_ROAD_R,fy-0.012f,W),perspY(fy-0.012f,H));
      glow.lineTo(perspX(RACE_ROAD_R,fy,W),perspY(fy,H));
      glow.lineTo(perspX(RACE_ROAD_L,fy,W),perspY(fy,H));
      glow.close();cv.drawPath(glow,p);
      float baseY=perspY(fy,H),gw=roadWAt(fy,W);
      float postL=W/2-gw/2-dp(10)*gs,postR=W/2+gw/2+dp(10)*gs;
      float archH=Math.min(dp(170),Math.max(dp(30),dp(165)*gs));
      float beamY=Math.max(dp(46),baseY-archH);
      // posts: emerald with gold bands + ball tops
      for(float postX:new float[]{postL,postR}){
       float pw2=Math.max(dp(4),dp(11)*gs);
       p.setShader(new LinearGradient(postX-pw2/2,0,postX+pw2/2,0,
        new int[]{0xFF064E3B,0xFF10B981,0xFF064E3B},null,Shader.TileMode.CLAMP));
       cv.drawRoundRect(postX-pw2/2,beamY,postX+pw2/2,baseY,pw2*0.3f,pw2*0.3f,p);
       p.setShader(null);p.setColor(0xFFFFD700);
       for(int b=0;b<4;b++){float by=beamY+(baseY-beamY)*(b+0.5f)/4f;
        cv.drawRect(postX-pw2/2,by-dp(2.5f)*gs,postX+pw2/2,by+dp(2.5f)*gs,p);}
       p.setShader(new RadialGradient(postX-pw2*0.2f,beamY-dp(8)*gs,dp(14)*gs,
        new int[]{0xFFFFF3C4,0xFFFFD700,0xFFB45309},null,Shader.TileMode.CLAMP));
       cv.drawCircle(postX,beamY-dp(6)*gs,Math.max(dp(4),dp(11)*gs),p);
       p.setShader(null);}
      // checkered banner beam across the top
      float banH=Math.min(dp(46),Math.max(dp(15),dp(42)*gs));
      int squares=Math.max(8,(int)((postR-postL)/Math.max(dp(8),banH*0.55f)));
      float sqW=(postR-postL)/squares;
      for(int i=0;i<squares;i++)for(int row=0;row<2;row++){
       p.setColor((i+row)%2==0?0xFFF8FAFC:0xFF111827);
       cv.drawRect(postL+i*sqW,beamY+row*banH/2f,
        postL+(i+1)*sqW+1,beamY+(row+1)*banH/2f,p);}
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.5f,dp(2.5f)*gs));
      p.setColor(0xFFFFD700);
      cv.drawRect(postL,beamY,postR,beamY+banH,p);
      p.setStyle(Paint.Style.FILL);
      // FINISH label pill in the middle of the banner
      String fin=t("🏁 FINISH 🏁","🏁 FINISH 🏁");
      p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
      float fts=Math.min(dp(24),Math.max(dp(11),dp(22)*gs));
      p.setTextSize(fts);
      float fw=p.measureText(fin)+dp(26),fh=fts+dp(14);
      float fx=W/2,fy2=beamY+banH/2f;
      p.setColor(0xF2043B2A);
      cv.drawRoundRect(fx-fw/2,fy2-fh/2,fx+fw/2,fy2+fh/2,fh/2,fh/2,p);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(0xFFFFD700);
      cv.drawRoundRect(fx-fw/2,fy2-fh/2,fx+fw/2,fy2+fh/2,fh/2,fh/2,p);
      p.setStyle(Paint.Style.FILL);p.setColor(0xFFFFF8E7);
      cv.drawText(fin,fx,fy2+fts*0.36f,p);
      p.setTypeface(Typeface.DEFAULT);
      // colourful bunting swags under the banner
      int[] bunt={0xFFEF4444,0xFFF59E0B,0xFF22C55E,0xFF3B82F6,0xFFEC4899,0xFF8B5CF6};
      int flags=14;float sway=animOn()?(float)Math.sin(now/420.0)*dp(2)*gs:0;
      for(int i=0;i<flags;i++){
       float t0=(float)i/flags,t1=(float)(i+1)/flags;
       float x0=postL+(postR-postL)*t0,x1=postL+(postR-postL)*t1;
       float sag0=(float)Math.sin(t0*Math.PI)*dp(20)*gs;
       float sag1=(float)Math.sin(t1*Math.PI)*dp(20)*gs;
       float yTop0=beamY+banH+sag0,yTop1=beamY+banH+sag1;
       float drop=Math.max(dp(7),dp(20)*gs);
       p.setColor(bunt[i%bunt.length]);
       Path tri=racePath;tri.reset();
       tri.moveTo(x0,yTop0);tri.lineTo(x1,yTop1);
       tri.lineTo((x0+x1)/2+sway,Math.max(yTop0,yTop1)+drop);
       tri.close();cv.drawPath(tri,p);}
      // confetti sparkles around the arch when close
      if(remainM<45f&&animOn()){
       for(int i=0;i<22;i++){
        float cx=postL+(postR-postL)*((i*37%100)/100f);
        float cy=beamY+((now/9+i*53)%Math.max(20,(int)(baseY-beamY)));
        p.setColor(bunt[i%bunt.length]);
        cv.drawCircle(cx,cy,Math.max(1.4f,dp(3)*gs),p);}}
     }}
    }catch(Throwable ignored){p.setShader(null);p.setStyle(Paint.Style.FILL);}
    // ---- player car: emerald rear view, SMALLER than traffic at
    // the same depth (traffic ~0.185W there) so the road ahead and
    // the passable gap stay clearly visible ----
    float px=perspX(carX,0.84f,W),py=perspY(0.84f,H);
    float pw=W*0.118f*vehicleWidthFrac();
    float tilt=Math.max(-dp(8),Math.min(dp(8),carVelX*dp(9)));
    if(rRunning&&!rPaused&&rSpeedFrac>0.25f){
     for(int i=0;i<5;i++){float age=((now/90+i*37)%100)/100f;
      float ex=px+tilt+(i%2==0?-pw*0.30f:pw*0.30f);
      p.setColor(Color.argb((int)(80*(1-age)),210,220,230));
      cv.drawCircle(ex,py+pw*0.36f+age*dp(40),
       dp(3+9*age)*(0.6f+rSpeedFrac*0.6f),p);}}
    float jumpLift=0f,jumpScale=1f,jumpTilt=0f;
    if(rAirborne){float jt=Math.max(0f,Math.min(1f,
      1f-Math.max(0f,(rJumpUntilMs-rElapsedMs))/1500f));
     float arc=(float)Math.sin(jt*Math.PI);
     jumpLift=arc*dp(92);jumpScale=1f+arc*0.22f;
     jumpTilt=(jt<0.5f?-7f:7f)*arc;
     // shadow stays on road, separates and shrinks as car rises
     p.setColor(Color.argb((int)(150-90*arc),0,0,0));
     cv.save();cv.scale(1f,0.30f,px,py+pw*0.46f);
     cv.drawCircle(px,py+pw*0.46f,pw*(0.48f-0.20f*arc),p);cv.restore();
     // air streaks + banner
     p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
     p.setStrokeWidth(dp(3));p.setColor(0xAA7DD3FC);
     for(int i=-1;i<=1;i++)cv.drawLine(px+i*pw*0.55f,py-jumpLift+pw*0.45f,
      px+i*pw*0.55f,py-jumpLift+pw*0.85f,p);
     p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
     p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(19));
     String jb="⤴️ JUMP!";
     float jbw=p.measureText(jb)+dp(28);
     p.setColor(0xE6043B2A);
     cv.drawRoundRect(W/2-jbw/2,dp(74),W/2+jbw/2,dp(74)+dp(34),dp(17),dp(17),p);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(0xFFFFD700);
     cv.drawRoundRect(W/2-jbw/2,dp(74),W/2+jbw/2,dp(74)+dp(34),dp(17),dp(17),p);
     p.setStyle(Paint.Style.FILL);p.setColor(0xFFFFF8E7);
     cv.drawText(jb,W/2,dp(74)+dp(24),p);p.setTypeface(Typeface.DEFAULT);}
    else if(rElapsedMs-rLandAtMs<420&&rLandAtMs>0){
     float lt=(rElapsedMs-rLandAtMs)/420f;
     jumpLift=-(float)Math.sin(lt*Math.PI)*dp(7); // landing bounce
     p.setColor(Color.argb((int)(130*(1-lt)),214,200,170));
     for(int i=-2;i<=2;i++)cv.drawCircle(px+i*pw*0.28f,py+pw*0.48f,
      dp(4+10*lt),p);} // landing dust
    if(night){ // headlight beam
     p.setShader(new LinearGradient(px,py-pw*0.4f,px,py-dp(230),
      new int[]{0x55FEF9C3,0x00FEF9C3},null,Shader.TileMode.CLAMP));
     Path beam=new Path();beam.moveTo(px-pw*0.30f,py-pw*0.35f);
     beam.lineTo(px-pw*0.85f,py-dp(230));beam.lineTo(px+pw*0.85f,py-dp(230));
     beam.lineTo(px+pw*0.30f,py-pw*0.35f);beam.close();
     cv.drawPath(beam,p);p.setShader(null);}
    if(rElapsedMs<rHornRainbowUntilMs){ // rainbow horn trail
     int[] rb={0xFFEF4444,0xFFF97316,0xFFFACC15,0xFF22C55E,0xFF3B82F6,0xFF8B5CF6};
     p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
     for(int i=0;i<rb.length;i++){p.setColor(rb[i]);
      p.setStrokeWidth(dp(4));
      cv.drawArc(px-pw*(0.75f+i*0.10f),py-jumpLift-pw*(0.75f+i*0.10f),
       px+pw*(0.75f+i*0.10f),py-jumpLift+pw*(0.75f+i*0.10f),200,140,false,p);}
     p.setStyle(Paint.Style.FILL);}
    if(!rAirborne){p.setColor(0x66000000);cv.save();cv.scale(1f,0.30f,px,py+pw*0.46f);
     cv.drawCircle(px,py+pw*0.46f,pw*0.52f,p);cv.restore();}
    if(rThrottle>0||rElapsedMs<rTurboUntilMs){ // nitro flame
     for(int sd=-1;sd<=1;sd+=2){float fx2=px+tilt+sd*pw*0.30f;
      float fl=pw*(0.34f+0.16f*(float)Math.sin(now/45.0+sd));
      Path flame=racePath;flame.reset();
      flame.moveTo(fx2-pw*0.09f,py-jumpLift+pw*0.44f);
      flame.lineTo(fx2+pw*0.09f,py-jumpLift+pw*0.44f);
      flame.lineTo(fx2,py-jumpLift+pw*0.44f+fl);flame.close();
      p.setColor(0xCC38BDF8);cv.drawPath(flame,p);
      p.setColor(0xEEF97316);
      cv.drawCircle(fx2,py-jumpLift+pw*0.50f,pw*0.07f,p);}}
    cv.save();cv.rotate(Math.max(-4f,Math.min(4f,carVelX*4f))+jumpTilt,px,py-jumpLift);
    cv.scale(jumpScale,jumpScale,px,py-jumpLift);
    try{if(now-vehCacheAtMs>600||cachedVehType<0){vehCacheAtMs=now;
      cachedVehType=garageTypeIdx();cachedVehColor=garageColor();
      cachedVehDesign=garageDesignIdx();cachedVehSticker=garageStickerIdx();
      cachedPlate=carPlateName();}
     Views.GameArt.drawCar(cv,px+tilt,py-jumpLift,pw,cachedVehColor,cachedVehType,
      cachedVehDesign,cachedVehSticker,cachedPlate);}
    catch(Throwable ignored){}
    cv.restore();
    if(rThrottle<0){p.setColor(0x88EF4444);
     cv.drawCircle(px+tilt-pw*0.34f,py-jumpLift+pw*0.18f,pw*0.13f,p);
     cv.drawCircle(px+tilt+pw*0.34f,py-jumpLift+pw*0.18f,pw*0.13f,p);
     p.setColor(0xFFFF3B30);
     cv.drawCircle(px+tilt-pw*0.34f,py-jumpLift+pw*0.18f,pw*0.07f,p);
     cv.drawCircle(px+tilt+pw*0.34f,py-jumpLift+pw*0.18f,pw*0.07f,p);}
    {int ind=rSteerDir!=0?rSteerDir:carVelX<-0.12f?-1:carVelX>0.12f?1:0;
     if(ind!=0&&(now/200)%2==0){float ix=px+tilt+ind*pw*0.50f;
      p.setColor(0x66FFB020);cv.drawCircle(ix,py-jumpLift-pw*0.05f,pw*0.11f,p);
      cv.drawCircle(ix,py-jumpLift+pw*0.20f,pw*0.11f,p);
      p.setColor(0xFFFFB020);cv.drawCircle(ix,py-jumpLift-pw*0.05f,pw*0.065f,p);
      cv.drawCircle(ix,py-jumpLift+pw*0.20f,pw*0.065f,p);}}
    if(rElapsedMs<rShieldUntilMs){
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(3.5f));
     p.setColor(0xAA60A5FA);
     cv.drawCircle(px,py-jumpLift,pw*0.78f,p);p.setStyle(Paint.Style.FILL);}
    if((rain||season==1||season==3)&&rRunning&&!rPaused&&!rOver){
     // spray kicked up behind the wheels + wet-road sheen (rain)
     // or powder snow (winter), speed-scaled, never covering the car
     float spray=Math.min(1f,rSpeedFrac*1.6f);
     if(spray>0.08f){p.setStyle(Paint.Style.FILL);
      for(int sd=-1;sd<=1;sd+=2)for(int i=0;i<9;i++){
       float ph=((now/520f)+i*0.37f+(sd>0?0.19f:0f))%1f;
       float sxp=px+sd*pw*(0.34f+0.30f*ph);
       float syp=py+pw*0.30f+ph*pw*0.85f;
       float sr=pw*(0.05f+0.13f*ph)*spray;
       p.setColor(season==1&&!rain
        ?Color.argb((int)(150*(1-ph)*spray),248,250,252)
        :Color.argb((int)(130*(1-ph)*spray),186,230,253));
       cv.drawCircle(sxp,syp,sr,p);}
      if(rain||season==3){p.setColor(0x2EBAE6FD);
       cv.save();cv.scale(1f,0.30f,px,py+pw*0.42f);
       cv.drawCircle(px,py+pw*0.42f,pw*0.72f,p);cv.restore();}}}
    if(rain||season==1||season==3){ // rain / snow: faint dots only.
     // v6.9: the old short white streak lines clustered into ugly
     // "///" groups on the road (user report) — removed entirely.
     // Rain/snow now shows as very faint tiny droplets, no lines.
     p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
     if(season==1&&!rain){p.setColor(0x55FFFFFF);p.setStrokeWidth(dp(1.8f));
      for(int i=0;i<36;i++){float fx2=W*(float)((i*0.6180339)%1.0);
       float fy2=(H*(float)((i*0.7548777)%1.0)+now*0.05f*(1+i%3))%H;
       cv.drawPoint(fx2,fy2,p);}}
     else{p.setColor(0x3393C5FD);p.setStrokeWidth(dp(1.4f));
      for(int i=0;i<40;i++){float fx2=W*(float)((i*0.6180339)%1.0);
       float fy2=(H*(float)((i*0.7548777)%1.0)+now*0.55f*(1+i%3))%H;
       cv.drawPoint(fx2,fy2,p);}}
     p.setStyle(Paint.Style.FILL);}
    if(night){p.setColor(0x330B1026);cv.drawRect(0,0,W,H,p);}
    // vignette
    p.setShader(vigShader);
    cv.drawRect(0,0,W,H,p);p.setShader(null);
    // FX floating points / crash flash (isolated from HUD)
    try{
    Iterator<Fx> fit=racingFx.iterator();
    while(fit.hasNext()){Fx f=fit.next();
     float age=(now-f.start)/(f.text.length()>3?1200f:700f);
     if(age>=1){fit.remove();continue;}
     if(f.kind==2){p.setColor(Color.argb((int)(120*(1-age)),0xDC,0x26,0x26));
      cv.drawRect(0,0,W,H,p);}
     float fx=perspX(f.x,f.y,W),fy=perspY(f.y,H);
     for(int i=0;i<12;i++){double a=i*Math.PI/6;
      float d=dp(14+52*age);
      p.setColor(Color.argb((int)(235*(1-age)),
       Color.red(f.color),Color.green(f.color),Color.blue(f.color)));
      cv.drawCircle(fx+(float)Math.cos(a)*d,fy+(float)Math.sin(a)*d-dp(18*age),
       dp(4)*(1-age*0.4f),p);}
     if(!f.text.isEmpty()){p.setTypeface(Typeface.DEFAULT_BOLD);
      p.setTextSize(dp(19));p.setTextAlign(Paint.Align.CENTER);
      float tw=p.measureText(f.text),ty=fy-dp(44+40*age);
      float tx2=Math.max(tw/2+dp(10),Math.min(W-tw/2-dp(10),fx));
      p.setColor(Color.argb((int)(210*(1-age*0.7f)),4,18,11));
      cv.drawRoundRect(tx2-tw/2-dp(10),ty-dp(22),tx2+tw/2+dp(10),ty+dp(8),dp(14),dp(14),p);
      p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));
      p.setColor(Color.argb((int)(255*(1-age*0.7f)),255,215,0));
      cv.drawRoundRect(tx2-tw/2-dp(10),ty-dp(22),tx2+tw/2+dp(10),ty+dp(8),dp(14),dp(14),p);
      p.setStyle(Paint.Style.FILL);
      p.setColor(Color.argb((int)(255*(1-age*0.7f)),255,248,231));
      cv.drawText(f.text,tx2,ty,p);p.setTypeface(Typeface.DEFAULT);}}
    }catch(Throwable ignored){p.setShader(null);p.setStyle(Paint.Style.FILL);}
    try{drawRacingHud(cv,W,H);}catch(Throwable ignored){}
    try{drawPoliceHelicopter(cv,W,H,now);}catch(Throwable ignored){}
    if(animOn()&&"racing".equals(screen)&&!racingFx.isEmpty())
     postInvalidateDelayed(40);}
   public boolean onTouchEvent(MotionEvent e){
    if(e.getAction()==MotionEvent.ACTION_DOWN){
     if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(true);
     if(rOver)return true;
     if(!rRunning){collectPartialPoints();feedbackEvent("engineRev",true);
      startRacing();return true;}
     if(rPaused){resumeRacing();return true;}
     steerCarTo(e.getX()/Math.max(1,getWidth()));return true;}
    if(e.getAction()==MotionEvent.ACTION_MOVE){
     if(rRunning&&!rPaused&&!rOver)
      steerCarTo(e.getX()/Math.max(1,getWidth()));
     return true;}
    if(e.getAction()==MotionEvent.ACTION_UP
     ||e.getAction()==MotionEvent.ACTION_CANCEL){
     if(getParent()!=null)getParent().requestDisallowInterceptTouchEvent(false);
     return true;}
    return super.onTouchEvent(e);}};
  FrameLayout boardWrap=wrapBigStart(racingBoard,
   rOver?t("↻ আবার খেলুন","↻ Play Again")
    :rPaused?t("▶ চালিয়ে যান","▶ Resume"):t("▶ গেম শুরু করুন","▶ Start Game"),
   ()->{if(rRunning&&rPaused&&!rOver)resumeRacing();
    else if(rOver){collectPartialPoints();feedbackEvent("engineRev",true);startRacing();}
    else{collectPartialPoints();feedbackEvent("engineRev",true);startRacing();}});
  racingStartBtn=bigStartBtn;
  boardWrap.setLayoutParams(new LinearLayout.LayoutParams(-1,0,1f));
  l.addView(boardWrap);
  // back (top-left, above minimap)
  Button back=btn("←",true);
  FrameLayout.LayoutParams blp=new FrameLayout.LayoutParams(dp(44),dp(44),
   Gravity.TOP|Gravity.START);
  blp.setMargins(dp(8),dp(8),0,0);back.setLayoutParams(blp);
  if(isLandscape()){blp.width=dp(40);blp.height=dp(40);}
  compactBtn(back,isLandscape()?40:44,isLandscape()?16:18);back.setElevation(dp(23));
  back.setContentDescription(t("ফিরে যান — সব গেম","Go back — all games"));
  back.setOnClickListener(v->{collectPartialPoints();stopTimers();showGames();});
  back.setVisibility(isLandscape()?View.GONE:View.VISIBLE);
  boardWrap.addView(back);
  // pause icon top-right (visualization position)
  Button pause=addOptionsOverlay(boardWrap,"racing");
  FrameLayout.LayoutParams plp=(FrameLayout.LayoutParams)pause.getLayoutParams();
  int psz=isLandscape()?dp(44):dp(52);plp.width=psz;plp.height=psz;plp.setMargins(0,dp(6),dp(6),0);
  pause.setLayoutParams(plp);compactBtn(pause,isLandscape()?44:52,20);pause.setElevation(dp(24));
  // camera + restart buttons, left column: restart directly
  // below the camera icon, aligned (v6.1 user screenshot); the
  // fuel bar now sits at restart's old middle-left spot. Tops are
  // set from the measured board height in the layout listener
  // below so the stack always ends just above the fuel panel.
  Button cam=btn("🎥",false);
  FrameLayout.LayoutParams clp=new FrameLayout.LayoutParams(dp(50),dp(50),
   Gravity.START|Gravity.TOP);
  clp.setMargins(dp(10),dp(204),0,0);cam.setLayoutParams(clp);
  compactBtn(cam,isLandscape()?40:50,20);cam.setElevation(dp(22));
  cam.setBackground(ripple(modernGrad(0xC8053B2A,0xC8021F16,999,2,0xFFFFD700),0x66FFD700));
  cam.setContentDescription(t("Camera View বদলান","Change camera view"));
  cam.setOnClickListener(v->{rCamHigh=!rCamHigh;feedback(true);
   if(racingBoard!=null)racingBoard.invalidate();});
  boardWrap.addView(cam);
  Button rst=btn("↻",false);
  FrameLayout.LayoutParams rlp=new FrameLayout.LayoutParams(dp(50),dp(50),
   Gravity.START|Gravity.TOP);
  rlp.setMargins(dp(10),dp(264),0,0);rst.setLayoutParams(rlp);
  compactBtn(rst,isLandscape()?40:50,22);rst.setElevation(dp(22));
  rst.setBackground(ripple(modernGrad(0xC8053B2A,0xC8021F16,999,2,0xFFFFD700),0x66FFD700));
  rst.setContentDescription(t("Restart — আবার শুরু","Restart"));
  rst.setOnClickListener(v->{collectPartialPoints();
   feedbackEvent("engineRev",true);startRacing();});
  boardWrap.addView(rst);
  // Place the camera/restart stack from the real board height:
  // fuel panel centre = 55.3% H (top = centre-85dp); restart sits
  // 10dp above that, camera 10dp above restart. On short boards
  // the stack is clamped below the minimap (bottom 176dp + 8dp)
  // and the fuel panel clamps below it in drawRacingHud.
  boardWrap.addOnLayoutChangeListener((v,left,top,right,bottom,
   oLeft,oTop,oRight,oBottom)->{
   int h=bottom-top;if(h<=0||h==oBottom-oTop)return;
   int camTop=isLandscape()?dp(8):Math.max(dp(184),(int)(h*0.553f)-dp(205));
   FrameLayout.LayoutParams c2=(FrameLayout.LayoutParams)cam.getLayoutParams();
   FrameLayout.LayoutParams r2=(FrameLayout.LayoutParams)rst.getLayoutParams();
   if(isLandscape()){ // cam/restart in top row beside back, clear of fuel/minimap
    c2.leftMargin=dp(6);c2.topMargin=dp(6);c2.width=dp(40);c2.height=dp(40);
    r2.leftMargin=dp(52);r2.topMargin=dp(6);r2.width=dp(40);r2.height=dp(40);
    cam.setLayoutParams(c2);rst.setLayoutParams(r2);return;}
   if(c2.topMargin!=camTop){c2.topMargin=camTop;cam.setLayoutParams(c2);}
   if(r2.topMargin!=camTop+dp(60)){r2.topMargin=camTop+dp(60);rst.setLayoutParams(r2);}});
  // ---- bottom controls overlay ----
  LinearLayout controls=row();
  controls.setGravity(Gravity.BOTTOM);
  if(isLandscape()&&sp().getBoolean("landscape_swap",false))
   controls.setLayoutDirection(View.LAYOUT_DIRECTION_RTL); // steering right, pedals left
  controls.setMotionEventSplittingEnabled(true);
  FrameLayout.LayoutParams ctlp=new FrameLayout.LayoutParams(-1,-2,
   Gravity.BOTTOM);
  ctlp.setMargins(dp(8),0,dp(8),isLandscape()?dp(8):dp(14));controls.setLayoutParams(ctlp);
  controls.setElevation(dp(22));
  // left: chosen steering control
  if(rControlMode==1){
   // steering wheel: drag to rotate, springs back on release
   View wheel=new View(this){
    protected void onDraw(Canvas cv){super.onDraw(cv);
     float W=getWidth(),H=getHeight(),cx=W/2,cy=H/2,r=Math.min(W,H)/2-dp(6);
     Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
     p.setColor(0x33000000);cv.drawCircle(cx,cy+dp(4),r,p);
     cv.save();cv.rotate(wheelAngle,cx,cy);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(15));
     p.setShader(new LinearGradient(cx-r,cy-r,cx+r,cy+r,
      new int[]{0xFF111827,0xFF065F46,0xFF111827},null,Shader.TileMode.CLAMP));
     cv.drawCircle(cx,cy,r-dp(8),p);p.setShader(null);
     p.setStrokeWidth(dp(3));p.setColor(0xFFFFD700);
     cv.drawCircle(cx,cy,r-dp(16),p);
     p.setStrokeWidth(dp(13));p.setColor(0xFF0B2237);
     cv.drawLine(cx-r+dp(14),cy,cx-dp(24),cy,p);
     cv.drawLine(cx+dp(24),cy,cx+r-dp(14),cy,p);
     cv.drawLine(cx,cy+dp(20),cx,cy+r-dp(14),p);
     p.setStyle(Paint.Style.FILL);
     p.setShader(new RadialGradient(cx-dp(8),cy-dp(8),dp(34),
      new int[]{0xFF1F2937,0xFF05090F},null,Shader.TileMode.CLAMP));
     cv.drawCircle(cx,cy,dp(30),p);p.setShader(null);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));
     p.setColor(0xFFFFD700);cv.drawCircle(cx,cy,dp(30),p);
     p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
     p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(17));
     p.setColor(0xFFFFD700);cv.drawText("⌄⌄",cx,cy+dp(6),p);
     p.setColor(0xFF22C55E);
     cv.drawRect(cx-dp(3),cy-r+dp(1),cx+dp(3),cy-r+dp(15),p);
     cv.restore();}};
   int wsz=isLandscape()?dp(112):dp(150);
   wheel.setLayoutParams(new LinearLayout.LayoutParams(wsz,wsz));
   wheel.setContentDescription(t("Steering Wheel — ঘুরিয়ে গাড়ি চালান",
    "Steering wheel — drag to steer"));
   final float[] lastAng={0};
   wheel.setOnTouchListener((v,e)->{
    float cx=v.getWidth()/2f,cy=v.getHeight()/2f;
    float ang=(float)Math.toDegrees(Math.atan2(e.getY()-cy,e.getX()-cx));
    if(e.getAction()==MotionEvent.ACTION_DOWN){
     if(v.getParent()!=null)v.getParent().requestDisallowInterceptTouchEvent(true);
     wheelTouching=true;lastAng[0]=ang;vibrate(10);return true;}
    if(e.getAction()==MotionEvent.ACTION_MOVE){
     float d=ang-lastAng[0];
     if(d>180)d-=360;if(d<-180)d+=360;
     lastAng[0]=ang;
     wheelAngle=Math.max(-125f,Math.min(125f,wheelAngle+d));
     v.invalidate();return true;}
    if(e.getAction()==MotionEvent.ACTION_UP
     ||e.getAction()==MotionEvent.ACTION_CANCEL){
     wheelTouching=false;return true;}
    return true;});
   racingWheelView=wheel;
   controls.addView(wheel);
  }else if(rControlMode==2){
   LinearLayout tiltBox=col();
   tiltBox.setLayoutParams(new LinearLayout.LayoutParams(dp(150),dp(96)));
   tiltBox.setGravity(Gravity.CENTER);
   tiltBox.setBackground(modernGrad(0xE6053B2A,0xE6021F16,22,2,0xFFFFD700));
   TextView tt=tv("📱",30,0xFFFFFFFF,true);tt.setGravity(Gravity.CENTER);
   tiltBox.addView(tt);
   TextView tl=tv(t("ফোন কাত করুন","Tilt phone"),14,0xFFFFF3C4,true);
   tl.setGravity(Gravity.CENTER);tiltBox.addView(tl);
   tiltBox.setContentDescription(t("Tilt Steering — ফোন বামে/ডানে কাত করুন",
    "Tilt steering — tilt phone left/right"));
   controls.addView(tiltBox);
  }else{
   // two arrow steering buttons, left side as before
   Button left=btn("◀",false);Button right=btn("▶",false);
   for(Button b:new Button[]{left,right}){
    int bs=isLandscape()?dp(56):dp(70);
    b.setLayoutParams(new LinearLayout.LayoutParams(bs,bs));
    compactBtn(b,isLandscape()?56:70,28);b.setPadding(0,0,0,dp(3));
    b.setBackground(ripple(modernGrad(0xC8053B2A,0xC8021F16,999,2,0xFFFFD700),0x66FFD700));
    b.setTextColor(0xFFFFF3C4);}
   left.setContentDescription(t("গাড়ি বামে — চেপে ধরলে সরতেই থাকবে",
    "Steer left — hold to keep steering"));
   right.setContentDescription(t("গাড়ি ডানে — চেপে ধরলে সরতেই থাকবে",
    "Steer right — hold to keep steering"));
   holdSteer(left,-1);holdSteer(right,1);
   controls.addView(left);
   View cg=new View(this);cg.setLayoutParams(new LinearLayout.LayoutParams(dp(10),1));
   controls.addView(cg);controls.addView(right);
  }
  View spacer=new View(this);
  spacer.setLayoutParams(new LinearLayout.LayoutParams(0,1,1f));
  controls.addView(spacer);
  // right pedals: BRAKE (red) + GAS/Speed (green), tall like visualization
  Button brake=btn(t("⬢\nBRAKE","⬢\nBRAKE"),false);
  Button speed=btn(t("≫\nGAS","≫\nGAS"),true);
  int brakeH=isLandscape()?68:96,gasH=isLandscape()?78:108;
  brake.setLayoutParams(new LinearLayout.LayoutParams(dp(72),dp(brakeH)));
  speed.setLayoutParams(new LinearLayout.LayoutParams(dp(72),dp(gasH)));
  compactBtn(brake,brakeH,16);compactBtn(speed,gasH,17);
  brake.setBackground(ripple(modernGrad(0xB87F1D1D,0xB8450A0A,20,2,0xFFFFD700),0x66FFFFFF));
  brake.setTextColor(0xFFFFFFFF);
  speed.setBackground(ripple(modernGrad(0xB8059669,0xB8022C22,20,2,0xFFFFD700),0x66FFFFFF));
  speed.setTextColor(0xFFFFFFFF);
  brake.setContentDescription(t("Brake — চেপে ধরলে গাড়ি ধীরে হবে",
   "Brake — hold to slow down"));
  speed.setContentDescription(t("Gas/Speed — চেপে ধরলে গাড়ি জোরে চলবে",
   "Gas — hold to accelerate"));
  holdPedal(brake,-1);holdPedal(speed,1);
  controls.addView(brake);
  View cg2=new View(this);cg2.setLayoutParams(new LinearLayout.LayoutParams(dp(10),1));
  controls.addView(cg2);controls.addView(speed);
  boardWrap.addView(controls);
  // Horn: separate round button centred exactly above GAS with a
  // clear 12dp gap (v8.0 user screenshot: it sat ON the GAS button
  // because compactBtn min-height made GAS taller than the layout
  // height used here). Controls bottom margin is 14dp and GAS is
  // gasH tall, so horn bottom margin = 14+gasH+12. GAS is 72dp
  // wide with an 8dp edge margin, so its centre is 44dp from the
  // edge; horn side margin = 44 - hornSize/2 centres it over GAS.
  // Swapped landscape controls mirror both to the left edge.
  Button horn=btn("📯",true);
  boolean swapCtl=isLandscape()&&sp().getBoolean("landscape_swap",false);
  int hornSz=isLandscape()?46:58,hornSide=44-hornSz/2;
  FrameLayout.LayoutParams hlp=new FrameLayout.LayoutParams(dp(hornSz),dp(hornSz),
   Gravity.BOTTOM|(swapCtl?Gravity.START:Gravity.END));
  hlp.setMargins(swapCtl?dp(hornSide):0,0,swapCtl?0:dp(hornSide),dp((isLandscape()?8:14)+gasH+12));
  horn.setLayoutParams(hlp);
  compactBtn(horn,hornSz,isLandscape()?20:24);horn.setPadding(0,0,0,dp(2));
  horn.setBackground(ripple(modernGrad(0xC8053B2A,0xC8021F16,999,2,0xFFFFD700),0x66FFD700));
  horn.setElevation(dp(23));
  horn.setContentDescription(t("Horn — সামনের গাড়ি ফাঁকা Lane-এর দিকে সরে যাবে",
   "Horn — the car ahead moves toward a free lane"));
  horn.setOnClickListener(v->pressHorn());
  boardWrap.addView(horn);
  refreshRacingToggle();
  scaffold(l,"games",true);
  updateTiltSensor();}
 void pressHorn(){
  // The horn must ALWAYS sound when tapped (even before the race
  // starts or while paused); only the car-moving effect below
  // needs a live race.
  playGameSound("horn");vibrate(45);rHornRainbowUntilMs=rElapsedMs+2500;
  if(!rRunning||rPaused||rOver)return;
  // ONLY the immediate front car moves aside — the single nearest
  // vehicle ahead in/near the player's lane. Every other car keeps
  // driving exactly as before; far cars never react to the horn.
  TrafficCar front=null;
  for(TrafficCar car:traffic){
   // The bank truck never reacts to the horn: it holds its lane
   // and schedule so the bag drops where the distance HUD says.
   if(car.coin||car.type==3||car.police||car.guard||car.roadblock||car.spike||car.robber||car.bagRobber||car.y>=0.84f||car.y<0.30f)continue;
   if(Math.abs(car.x-carX)>0.09f)continue; // immediate front car only
   if(front==null||car.y>front.y)front=car;}
  if(front==null)return;
  front.hornUntil=System.currentTimeMillis()+1600;
  // Move AWAY from the player into the freest adjacent lane.
  // Lanes are scored by distance from the player's position, so
  // the car never slides toward the player (v4.9 horn fix), and
  // occupancy uses the real vehicle sizes so a genuinely free
  // lane is not rejected.
  int curLane=raceLaneOf(front.x);
  int bestLane=-1;float bestScore=-9f;
  for(int dir=-1;dir<=1;dir+=2){
   int lane=curLane+dir;
   if(lane<0||lane>=RACE_LANES.length)continue;
   float lx=RACE_LANES[lane];boolean free=true;
   for(TrafficCar o:traffic){
    if(o==front||o.coin)continue;
    if(Math.abs(o.x-lx)<vehHalfW(o)+vehHalfW(front)+0.015f
     &&Math.abs(o.y-front.y)<vehHalfH(o)+vehHalfH(front)+0.03f)
     {free=false;break;}}
   if(!free)continue;
   float score=Math.abs(lx-carX); // farther from player = better
   if(score>bestScore){bestScore=score;bestLane=lane;}}
  if(bestLane>=0){
   front.targetX=RACE_LANES[bestLane];
   front.hornDir=front.targetX<front.x?-1:1;
  }else{
   // No fully free lane: nudge away from the player only,
   // never toward the player / roomier-edge side.
   float away=front.x>=carX?1f:-1f;
   float tx=front.x+away*0.10f;
   tx=Math.max(RACE_LANES[0],Math.min(RACE_LANES[4],tx));
   if(Math.abs(tx-front.x)<0.01f){front.hornDir=0;return;}
   front.targetX=tx;front.hornDir=away>0?1:-1;}
  if(animOn())racingFx.add(new Fx(front.x,front.y-0.07f,"📯",0xFFFFD700,0));
  if(racingBoard!=null)racingBoard.invalidate();}
 void steerCarTo(float x){
  // Sets the target only; stepRacing moves the car toward it at a
  // capped speed with swept collision, so a fast drag can never
  // teleport through a traffic car.
  float m=0.085f;carTargetX=Math.max(RACE_ROAD_L+m,Math.min(RACE_ROAD_R-m,x));}
 // Multi-touch hold: each button tracks its own pointer id, so
 // steering (left thumb) and Brake/Speed (right thumb) work at the
 // same time, and lifting one finger never cancels the other.
 // Parent scroll containers are told not to intercept the gesture.
 void holdSteer(Button b,int dirSign){
  b.setOnClickListener(v->steerCarTo(carTargetX+dirSign*0.14f));
  final int[] activePointer={-1};
  b.setOnTouchListener((v,e)->{
   int action=e.getActionMasked(),idx=e.getActionIndex();
   int pid=e.getPointerId(idx);
   if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){
    if(v.getParent()!=null)v.getParent().requestDisallowInterceptTouchEvent(true);
    if(activePointer[0]==-1){activePointer[0]=pid;
     if(dirSign<0)rLeftHeld=true;else rRightHeld=true;syncRaceControls();
     steerCarTo(carTargetX+dirSign*0.05f);vibrate(10);
     if(animOn())v.animate().scaleX(0.93f).scaleY(0.93f).setDuration(80).start();}
    return true;}
   if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP
    ||action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_OUTSIDE){
    if(action==MotionEvent.ACTION_CANCEL||pid==activePointer[0]){
     activePointer[0]=-1;
     if(dirSign<0)rLeftHeld=false;else rRightHeld=false;syncRaceControls();
     if(animOn())v.animate().scaleX(1f).scaleY(1f).setDuration(180)
      .setInterpolator(new android.view.animation.OvershootInterpolator(2.4f)).start();}
    return true;}
   return true;});}
 void holdPedal(Button b,int val){
  final int[] activePointer={-1};
  b.setOnTouchListener((v,e)->{
   int action=e.getActionMasked(),idx=e.getActionIndex();
   int pid=e.getPointerId(idx);
   if(action==MotionEvent.ACTION_DOWN||action==MotionEvent.ACTION_POINTER_DOWN){
    if(v.getParent()!=null)v.getParent().requestDisallowInterceptTouchEvent(true);
    if(activePointer[0]==-1){activePointer[0]=pid;
     if(val<0)rBrakeHeld=true;else rSpeedHeld=true;syncRaceControls();vibrate(10);
     if(animOn())v.animate().scaleX(0.93f).scaleY(0.93f).setDuration(80).start();}
    return true;}
   if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_POINTER_UP
    ||action==MotionEvent.ACTION_CANCEL||action==MotionEvent.ACTION_OUTSIDE){
    if(action==MotionEvent.ACTION_CANCEL||pid==activePointer[0]){
     activePointer[0]=-1;
     if(val<0)rBrakeHeld=false;else rSpeedHeld=false;syncRaceControls();
     if(animOn())v.animate().scaleX(1f).scaleY(1f).setDuration(180)
      .setInterpolator(new android.view.animation.OvershootInterpolator(2.4f)).start();}
    return true;}
   return true;});}
 void resumeRacing(){rPaused=false;
  handler.removeCallbacks(racingTick);handler.postDelayed(racingTick,16);startEngineSound();
  setBigStart("",false);if(racingBoard!=null)racingBoard.invalidate();}
 void startRacing(){rRunMode=rMode;traffic.clear();racingFx.clear();
  rScore=0;rCoins=0;rOvertaken=0;rDistance=0;rElapsedMs=0;wheelAngle=0;tiltSteer=0;tiltCalibrated=false;carX=0.5f;carTargetX=0.5f;roadOffset=0;rRamp=0;
  rMode=raceMode();rRunMode=rMode;
  rSpawnMs=350;rCoinMs=1400;
  rFuel=FUEL_MAX;rFuelMs=nextFuelCanDelayMs();rFuelWarned=false;
  // BANK truck on a fixed schedule: approach + distance HUD from
  // 40 s, bag drops at exactly 1 minute of driving, then every
  // fixed 1 minute (approach 1:40, drop 2:00, ...). stepRacing
  // only runs while actually driving, so pausing does not count.
  rNextBankTruckAtMs=BANK_TRUCK_INTERVAL_MS;
  rBankTruckMs=BANK_TRUCK_INTERVAL_MS;clearRaceControls();carTargetX=carX;carVelX=0;rSpeedFrac=RACE_KMH[rMode]/(float)RACE_MAX_KMH[rMode]*0.85f; // near cruising, builds up
  rCombo=0;rBonusScore=0;rPickupMs=12000;rPickupCycle=racingRandom.nextInt(11);
  rTurboUntilMs=rMagnetUntilMs=rShieldUntilMs=rFreezeUntilMs=rDoubleUntilMs=rSlowUntilMs=0;
  rPoliceSpeedMs=0;rPoliceCoolUntilMs=0;rPoliceSlowMs=0;rWanted=0;rEscapePct=0;rHeliActive=false;rBagStreak=0;rRoadblockMs=2200;rSpikeMs=3100;rHideMs=5500;rJumpUntilMs=0;rEventBannerUntilMs=0;rEventBanner="";rRobProgress=0;rCatchProgress=0;rRobCoolUntilMs=0;rRobberCoolUntilMs=0;rHornRainbowUntilMs=0;rPoliceCloseMs=0;rWantedUpMs=0;rChaseStartMs=0;rSirenMs=0;rTrainSeg=-1;rAirborne=false;rRaceFinished=false;rFinishPos=0;rPrizeCoins=0;rPrizeBonus=0;rEndCounted=false;rCoinsBanked=0;rMissionOvertaken=0;rMissionCoins=0;rMissionDist=0;
  rWeather=isGold()?Math.max(0,Math.min(3,sp().getInt("racing_weather",0))):0;
  rMap=isGold()?Math.max(0,Math.min(4,sp().getInt("racing_map",0))):0;
  rRaceMode=sp().getBoolean("racing_race_mode",false)&&isGold();
  if(rRaceMode){int[] rl={0,1,3,4};
   int[] rc={0xFF2563EB,0xFFB91C1C,0xFF7C3AED,0xFFEA580C};
   for(int i=0;i<4;i++){TrafficCar rv=new TrafficCar(RACE_LANES[rl[i]],
     0.30f-i*0.16f,RIVAL_SPEED_FACTOR[i],rc[i],false);
    rv.rival=true;rv.rivalIdx=i;rv.variant=i%4;traffic.add(rv);}}
  rOver=false;rRecorded=false;rPartialBase=0;rPaused=false;rRunning=true;
  rLivesUsed=0;rLifeGraceUntilMs=0;
  showRacing();rRunning=true;rPaused=false;setBigStart("",false);
  if(racingInfoTv!=null)racingInfoTv.setText(racingInfoText());
  if(racingBoard!=null)racingBoard.invalidate();
  handler.removeCallbacks(racingTick);handler.postDelayed(racingTick,16);startEngineSound();}
 // v3.1 spawn guarantee: traffic comes in staggered waves of at most
 // 2 vehicles; one lane (the gap lane) is always left completely free
 // in the wave, the two vehicles are offset vertically (staggered,
 // never side-by-side wall), and a new wave only spawns once the
 // previous wave has moved well down the road. Traffic braking in
 // stepRacing additionally stops any vehicle entering a row that
 // would block the last free lane, so 3 cars can never wall off
 // the road at any moment.
 int raceLaneOf(float x){int best=0;float bd=9;
  for(int i=0;i<RACE_LANES.length;i++){float d=Math.abs(x-RACE_LANES[i]);if(d<bd){bd=d;best=i;}}return best;}
 boolean raceWallAt(float y,float band,TrafficCar self){
  // would every other lane already be filled near y (wall)?
  boolean[] occ=new boolean[RACE_LANES.length];
  for(TrafficCar o:traffic){if(o==self||o.coin||o.roadblock||o.spike||rivalOffscreen(o))continue;
   if(Math.abs(o.y-y)<band)occ[raceLaneOf(o.x)]=true;}
  int n=0;for(boolean b:occ)if(b)n++;
  return n>=RACE_LANES.length-1&&!occ[raceLaneOf(self.x)];}
 void spawnTraffic(){
  // previous wave must be clear of the spawn zone (stagger in time)
  for(TrafficCar it:traffic)
   // The approaching bank truck sits far beyond the horizon for
   // 20 s; it must never block ordinary traffic waves. Named
   // rivals drive at near-player speed and stay ahead for a long
   // time, so they must not block waves either (their lane near
   // the spawn zone is reserved below instead).
   if(!it.coin&&it.type!=3&&!it.rival&&!it.guard&&!it.roadblock&&!it.spike&&!it.bagRobber&&it.y<0.34f)return; // retry next tick (trucks fully in before next wave)
  // v3.3 five lanes: an adjacent pair of lanes is always kept free
  // in every wave, so there is always a wide passable gap.
  int gap=racingRandom.nextInt(4); // free lanes gap and gap+1
  java.util.List<Integer> lanes=new ArrayList<>();
  for(int ln=0;ln<5;ln++)if(ln!=gap&&ln!=gap+1)lanes.add(ln);
  // Easy 1, Normal 1-2, Hard 2, Extreme 2-3 vehicles per wave
  int countRoll=racingRandom.nextInt(100);
  int count=rMode==0?1:rMode==1?(countRoll<55?1:2):rMode==2?2:(countRoll<45?2:3);
  // Reserve the approaching bank truck's lane: no new ordinary
  // vehicle may spawn in it, so nothing can sit between the truck
  // and its drop point or be caught from behind by it.
  TrafficCar bankTruck=currentBankTruck();
  if(bankTruck!=null&&!bankTruck.droppedBag)
   lanes.remove(Integer.valueOf(raceLaneOf(bankTruck.x)));
  for(TrafficCar it:traffic)
   if(it.rival&&it.y>-0.75f&&it.y<0.15f)
    lanes.remove(Integer.valueOf(raceLaneOf(it.x)));
  if(lanes.isEmpty())return;
  count=Math.min(count,lanes.size());
  while(lanes.size()>count)lanes.remove(racingRandom.nextInt(lanes.size()));
  // Emerald/teal/gold are reserved for the Bangladesh Bank truck,
  // so no ordinary car, cargo stripe or motorcycle can resemble it.
  int[] colors={0xFF2563EB,0xFF7C3AED,0xFFEA580C,
   0xFF0891B2,0xFFDB2777,0xFF65A30D,0xFF475569,0xFFF8FAFC,
   0xFF111827,0xFFB91C1C,0xFF334155,0xFF9333EA};
  float stagger=0;
  for(int lane:lanes){
   int roll=racingRandom.nextInt(100);
   int type=roll<62?0:roll<80?1:2;
   TrafficCar probe=new TrafficCar(0,0,0,0,false);probe.type=type;
   float spawnY=-0.34f-vehHalfH(probe)-stagger; // far beyond horizon: grows in, no pop-in // staggered; trucks enter gradually, never cut in
   stagger+=0.20f+racingRandom.nextFloat()*0.08f;
   float rel=type==1?0.46f+racingRandom.nextFloat()*0.10f
    :type==2?0.72f+racingRandom.nextFloat()*0.10f
    :0.54f+racingRandom.nextFloat()*0.18f;
   TrafficCar nv=new TrafficCar(RACE_LANES[lane],spawnY,rel,
    colors[racingRandom.nextInt(colors.length)],false);
   nv.type=type;nv.variant=type==0?racingRandom.nextInt(4):0;traffic.add(nv);}}
 // Spawn the bank truck on its approach. This is NEVER blocked by
 // ordinary traffic (v5.3 bug: a busy spawn zone plus a fixed
 // 1.5 s retry could phase-lock and the truck never came). It
 // starts far beyond the horizon, exactly far enough that at the
 // current closing speed it reaches the drop point at dueMs; the
 // approach controller in stepRacing then holds that schedule if
 // the player speeds up or slows down.
 boolean spawnBankTruck(long dueMs){
  if(currentBankTruck()!=null)return false; // one at a time
  // Middle lane with the least ordinary traffic near the road
  // ahead, so the reserved lane is as clear as possible.
  int startLane=1+racingRandom.nextInt(3),lane=startLane,bestScore=Integer.MAX_VALUE;
  for(int k=0;k<3;k++){
   int ln=1+(startLane-1+k)%3,score=0;
   for(TrafficCar it:traffic){
    if(it.coin||raceLaneOf(it.x)!=ln)continue;
    if(it.y>-0.20f&&it.y<0.55f)score+=3;
    else if(it.y>=-0.55f&&it.y<=0.85f)score++;}
   if(score<bestScore){bestScore=score;lane=ln;}}
  float remainSec=Math.max(0.5f,(dueMs-rElapsedMs)/1000f);
  float relPlayer=Math.max(0.08f,RACE_MAX_REL*raceKmh()/180f);
  // Spawn on the approach profile (about 138 m on the HUD at
  // 20 s): far beyond the horizon, then closing eases off so the
  // truck settles big and visible ahead of the player before the
  // doors open. The servo in stepRacing holds this profile if
  // the player accelerates or brakes.
  float y=bankTruckDesiredY(remainSec);
  float startRel=Math.max(0.02f,Math.min(1.30f,
   1f-bankTruckClosing(remainSec)/relPlayer));
  TrafficCar bank=new TrafficCar(RACE_LANES[lane],y,startRel,0xFF065F46,false);
  bank.type=3;bank.bankDueMs=dueMs;bank.announced=true;
  traffic.add(bank);
  // Guard van follows in the neighbouring lane (real obstacle,
  // servoed to the truck in stepRacing, labelled GUARD).
  int gl=lane>=4?lane-1:lane+1;
  TrafficCar guard=new TrafficCar(RACE_LANES[gl],y,startRel,0xFF14532D,false);
  guard.type=1;guard.guard=true;guard.variant=1;traffic.add(guard);
  showEventBanner(t("🏦 Bangladesh Bank Truck আসছে! উপরে দূরত্ব দেখুন — ৫০০ Coin-এর ব্যাগ ফেলবে",
   "🏦 Bangladesh Bank Truck is coming! Watch the distance above — it will drop a 500-coin bag"));
  playGameSound("star");
  return true;}
 void ensureBankTruckSchedule(){
  TrafficCar bank=currentBankTruck();
  if(bank!=null){
   if(!bank.droppedBag&&bank.bankDueMs>0)
    rNextBankTruckAtMs=bank.bankDueMs;
   else if(bank.droppedBag&&bank.bankDueMs>0
    &&rNextBankTruckAtMs<=bank.bankDueMs)
    rNextBankTruckAtMs=bank.bankDueMs+BANK_TRUCK_INTERVAL_MS;
  }else{
   while(rNextBankTruckAtMs+BANK_TRUCK_APPROACH_MS<=rElapsedMs)
    rNextBankTruckAtMs+=BANK_TRUCK_INTERVAL_MS; // whole cycle missed
   if(rElapsedMs>=rNextBankTruckAtMs-BANK_TRUCK_APPROACH_MS)
    spawnBankTruck(rNextBankTruckAtMs);}
  rBankTruckMs=clampBankTruckDelay((int)Math.max(
   -BANK_TRUCK_INTERVAL_MS,Math.min(BANK_TRUCK_INTERVAL_MS,
    rNextBankTruckAtMs-rElapsedMs)));}
 void updateBankTruck(){
  // Announce clearly, open the rear door as it gets close, then drop
  // the 500-coin bag behind it for the player to collect.
  List<TrafficCar> drops=new ArrayList<>();
  for(TrafficCar car:traffic){
   if(car.type!=3)continue;
   if(!car.announced&&car.y>-0.02f){car.announced=true; // legacy/restored truck
    showEventBanner(t("🏦 Bangladesh Bank Truck এসেছে! পেছনের দরজা খুললে ৫০০ Coin-এর ব্যাগ পড়বে",
     "🏦 Bangladesh Bank Truck! A 500-coin bag will drop from its rear door"));
    if(animOn())racingFx.add(new Fx(car.x,Math.max(0.08f,car.y-0.10f),
     "🏦 BANGLADESH BANK",0xFFFFD700,0));
    playGameSound("star");}
   if(!car.horned&&bankTruckDistanceAheadM()>=0
    &&bankTruckDistanceAheadM()<=70){car.horned=true;
    playGameSound("horn");vibrate(60);
    if(animOn())racingFx.add(new Fx(car.x,Math.max(0.08f,car.y-0.12f),
     "📯 🏦",0xFFFFD700,0));}
   if(car.doorStartMs==0){
    if(car.bankDueMs>0){
     // v5.5 visible scene: rear doors swing open 2.2 s before
     // the drop, while the big truck is settled ahead of the
     // player (y~0.43), so the player clearly sees the doors
     // open and the gold bags inside. If sustained braking has
     // kept the truck far away, wait until it is close.
     if(rElapsedMs>=car.bankDueMs-2200&&car.y>=0.05f){
      car.doorStartMs=rElapsedMs;
      showEventBanner(t("🏦 Bank Truck-এর পেছনের দরজা খুলছে…",
       "🏦 The Bank Truck's rear door is opening…"));
      playGameSound("star");}}
    else if(car.y>=0.30f)car.doorStartMs=rElapsedMs;}
   if(car.doorStartMs>0&&!car.droppedBag
    &&rElapsedMs-car.doorStartMs>=2200
    &&(car.bankDueMs<=0||rElapsedMs>=car.bankDueMs)){
    car.droppedBag=true;car.bagDropMs=rElapsedMs;
    // Bag starts at the open rear door (not already on the road
    // behind the truck) and visibly falls, keeping the truck's
    // forward speed at first, then settling on the road.
    TrafficCar bag=new TrafficCar(car.x,car.y+vehHalfH(car)*0.55f,
     1f,0xFFFFD700,true);
    bag.bag=true;bag.bornMs=rElapsedMs;
    int roll=racingRandom.nextInt(100); // balanced rare big prizes
    if(roll<5){bag.vault=true;bag.golden=true;bag.coinValue=2000;}
    else if(roll<20){bag.golden=true;bag.coinValue=1000;}
    else bag.coinValue=500;
    bag.bagSpeed=car.curRel;drops.add(bag);
    // Coin trail spilling behind the bag (5 coins each, zig-zag).
    for(int i=0;i<6;i++){TrafficCar tc=new TrafficCar(
      Math.max(RACE_LANES[0],Math.min(RACE_LANES[4],
       car.x+(i%2==0?-0.07f:0.07f))),
      Math.max(0.05f,bag.y-0.10f-i*0.07f),1f,0xFFFFD700,true);
     tc.coinValue=5;drops.add(tc);}
    // Robber car races the player for the bag (40% of drops).
    if(racingRandom.nextInt(100)<40){
     TrafficCar rb=new TrafficCar(
      RACE_LANES[car.x<0.5f?4:0],1.02f,1f,0xFF7F1D1D,false);
     rb.bagRobber=true;rb.curRel=1f;drops.add(rb);
     showEventBanner(t("🚨 ডাকাত ব্যাগের দিকে আসছে — আগে তুলুন!",
      "🚨 A robber is racing for the bag — grab it first!"));}
    // Hard pull-away the moment the bag falls: the truck cannot
    // be caught or rammed, and the player watches it escape.
    car.curRel=Math.max(car.curRel,0.92f);
    if(animOn())racingFx.add(new Fx(car.x,car.y+0.10f,
     "💨",0xFFF8FAFC,0));
    if(car.bankDueMs>0)
     rNextBankTruckAtMs=car.bankDueMs+BANK_TRUCK_INTERVAL_MS;
    toast(bag.vault?t("🏦 VAULT! ২,০০০ Coin-এর ব্যাগ পড়েছে!",
       "🏦 VAULT! A 2,000-coin bag dropped!")
     :bag.golden?t("✨ Golden Bag! ১,০০০ Coin পড়েছে!",
       "✨ Golden Bag! 1,000 coins dropped!")
     :t("💰 ৫০০ Coin-এর ব্যাগ পড়েছে — তুলে নিন!",
       "💰 A 500-coin bag dropped — collect it!"));}}
  traffic.addAll(drops);}
 void spawnCoin(){
  // Coins only in clear space: no traffic car near the spawn point in
  // that lane, and no other coin there either.
  java.util.List<Integer> clear=new ArrayList<>();
  for(int ln=0;ln<5;ln++){boolean ok=true;
   for(TrafficCar it:traffic)
    if(!it.coin&&Math.abs(it.x-RACE_LANES[ln])<0.10f
     &&it.y>-0.55f&&it.y<0.78f){ok=false;break;} // whole visible lane must be clear
   if(ok)clear.add(ln);}
  if(clear.isEmpty())return;
  int lane=clear.get(racingRandom.nextInt(clear.size()));
  TrafficCar coin=new TrafficCar(RACE_LANES[lane],0,1f,0xFFFFD700,true);
  coin.y=-0.36f;traffic.add(coin);} // beyond horizon, grows in smoothly
 boolean spawnFuelCan(){
  // One bottle at a time, only in a clear lane (never inside a
  // traffic vehicle, never in the approaching bank truck's lane).
  for(TrafficCar it:traffic)if(it.fuel)return false;
  TrafficCar bank=currentBankTruck();
  java.util.List<Integer> clear=new ArrayList<>();
  for(int ln=0;ln<5;ln++){boolean ok=true;
   if(bank!=null&&!bank.droppedBag&&raceLaneOf(bank.x)==ln)ok=false;
   if(ok)for(TrafficCar it:traffic)
    if(!it.coin&&Math.abs(it.x-RACE_LANES[ln])<0.10f
     &&it.y>-0.55f&&it.y<0.78f){ok=false;break;}
   if(ok)clear.add(ln);}
  if(clear.isEmpty())return false;
  int lane=clear.get(racingRandom.nextInt(clear.size()));
  TrafficCar can=new TrafficCar(RACE_LANES[lane],-0.36f,1f,0xFFDC2626,true);
  can.fuel=true;traffic.add(can);return true;}
 // Swept AABB: does segment (x0,y0)->(x1,y1) in relative space enter
 // the box [-hx,hx]x[-hy,hy]? Catches fast pass-through between ticks.
 boolean sweptHit(float x0,float y0,float x1,float y1,float hx,float hy){
  float dx=x1-x0,dy=y1-y0,t0=0f,t1=1f;
  if(Math.abs(dx)<1e-6f){if(x0<-hx||x0>hx)return false;}
  else{float ta=(-hx-x0)/dx,tb=(hx-x0)/dx;
   if(ta>tb){float tmp=ta;ta=tb;tb=tmp;}
   t0=Math.max(t0,ta);t1=Math.min(t1,tb);if(t0>t1)return false;}
  if(Math.abs(dy)<1e-6f){if(y0<-hy||y0>hy)return false;}
  else{float ta=(-hy-y0)/dy,tb=(hy-y0)/dy;
   if(ta>tb){float tmp=ta;ta=tb;tb=tmp;}
   t0=Math.max(t0,ta);t1=Math.min(t1,tb);if(t0>t1)return false;}
  return true;}
 void stepRacing(int dtMs){
  if(dtMs<1)dtMs=1;if(dtMs>50)dtMs=50;
  pumpEventBanner();
  if(Float.isNaN(carX)||Float.isInfinite(carX))carX=0.5f;
  if(Float.isNaN(carTargetX)||Float.isInfinite(carTargetX))carTargetX=carX;
  if(Float.isNaN(carVelX)||Float.isInfinite(carVelX))carVelX=0;
  if(Float.isNaN(rSpeedFrac)||Float.isInfinite(rSpeedFrac))rSpeedFrac=0;
  if(Float.isNaN(roadOffset)||Float.isInfinite(roadOffset))roadOffset=0;
  if(traffic.size()>40)traffic.removeIf(c->c.y>1.45f&&!c.rival); // never delete a visible car or a rival
  float dt=dtMs/1000f;
  rRamp=Math.min(1f,rRamp+dt/6f);
  // Longitudinal physics: speed accelerates gradually (inertia),
  // hard steering scrubs speed off like braking, then it recovers.
  // v3.4: frac 1.0 = mode top speed (180/200/220/240 km/h).
  // Cruising per mode, ⚡ Speed boosts to the mode maximum,
  // 🛑 Brake toward 25 km/h.
  rMode=raceMode();float cruiseFrac=RACE_KMH[rMode]/(float)RACE_MAX_KMH[rMode];
  float targetFrac=cruiseFrac*(0.72f+0.28f*rRamp);
  float scrub=Math.min(0.30f,Math.abs(carVelX)*0.22f);
  targetFrac*=1f-scrub;
  float accel=targetFrac>rSpeedFrac?0.15f:0.34f; // smooth settle, no abrupt drop
  if(rElapsedMs<rTurboUntilMs){targetFrac=1f;accel=0.55f;}
  else if(rThrottle>0){targetFrac=1f-scrub*0.25f;
   accel=0.26f*vehicleAccelMul()*(1f+upgradeLevel("engine")*0.10f);}
  else if(rThrottle<0){targetFrac=25f/RACE_MAX_KMH[rMode];
   accel=(90f/RACE_MAX_KMH[rMode])*((rWeather==1||rWeather==3)?0.55f:1f)
    *(1f+upgradeLevel("brake")*0.12f);
   if(rSpeedFrac>0.45f)playGameSound("steer");} // tyre squeal under braking
  if(rSpeedFrac<targetFrac)rSpeedFrac=Math.min(targetFrac,rSpeedFrac+accel*dt);
  else rSpeedFrac=Math.max(targetFrac,rSpeedFrac-accel*dt);
  rSpeedFrac=Math.max(0f,Math.min(1f,rSpeedFrac)); // never past mode max
  if(Math.abs(carVelX)>0.85f)playGameSound("steer");
  float rel=RACE_MAX_REL*raceKmh()/180f; // board speed follows km/h
  roadOffset+=rel*dt;
  rDistance+=raceKmh()/3.6f*dt;
  rElapsedMs+=dtMs;
  if(rSteerDir!=0)steerCarTo(carTargetX+rSteerDir*1.08f*dt);
  if(rControlMode==1){
   if(!wheelTouching&&wheelAngle!=0){
    float back=Math.signum(wheelAngle)*Math.min(Math.abs(wheelAngle),420f*dt);
    wheelAngle-=back;
    if(racingWheelView!=null)racingWheelView.invalidate();}
   if(Math.abs(wheelAngle)>2f)
    steerCarTo(carTargetX+(wheelAngle/92f)*1.10f*dt);} // direct wheel response
  else if(rControlMode==2&&tiltSteer!=0)
   steerCarTo(carTargetX+tiltSteer*1.08f*dt);
  rSpawnMs-=dtMs;
  int spawnEvery=new int[]{1250,950,720,520}[rMode]; // Easy sparse traffic
  if(rSpawnMs<=0){int before=traffic.size();spawnTraffic();
   rSpawnMs=traffic.size()>before?spawnEvery:140;} // blocked: retry soon
  rCoinMs-=dtMs;
  if(rCoinMs<=0){spawnCoin();rCoinMs=1500+racingRandom.nextInt(900);}
  rFuelMs-=dtMs; // next fuel bottle every 20-25 s of driving
  if(rFuelMs<=0)rFuelMs=spawnFuelCan()?nextFuelCanDelayMs():1000;
  rPickupMs-=dtMs;
  if(rPickupMs<=0)rPickupMs=spawnPickup()?14000+racingRandom.nextInt(7000):1200;
  boolean wasAir=rAirborne;rAirborne=rElapsedMs<rJumpUntilMs;
  if(wasAir&&!rAirborne){rLandAtMs=rElapsedMs;vibrate(45);playGameSound("coin");
   if(animOn())racingFx.add(new Fx(carX,0.80f,"💨 LANDING!",0xFFBAE6FD,0));}
  // v7.5 Police/Wanted/Escape + occasional robbery & robber-catch.
  // Escape is genuinely possible: distance/speed fills Escape meter;
  // only sustained close contact catches the player.
  boolean bankNear=bankTruckDistanceAheadM()>=0;
  {TrafficCar police=currentPolice();int kmh=raceKmh();
   if(police==null&&eventOn("police")&&rElapsedMs>rPoliceCoolUntilMs){
    if(kmh>=RACE_MAX_KMH[rMode]-15){rPoliceSpeedMs+=dtMs;
     if(rPoliceSpeedMs>=2000&&rPoliceSpeedMs-dtMs<2000)
      showEventBanner(t("⚠️ বেশি Speed! Police আসতে পারে — ধীরে চালান",
       "⚠️ Speeding! Police may come — slow down"));}
    else rPoliceSpeedMs=0;
    if(rPoliceSpeedMs>=4000||rWanted>0&&rElapsedMs>rPoliceCoolUntilMs+8000){
     rPoliceSpeedMs=0;rWanted=Math.max(1,rWanted);rEscapePct=0;
     TrafficCar pc=new TrafficCar(carX,1.14f,1.05f,0xFF111827,false); // behind player but DRAWN (cull 1.22)
     rPoliceCloseMs=0;
     pc.police=true;traffic.add(pc);rChaseStartMs=rElapsedMs;rWantedUpMs=0;
     rRoadblockMs=2200;rSpikeMs=3100;rHideMs=5500;rHeliActive=false;
     policeRadio("Police Radio: সন্দেহভাজন গাড়ি থামান! Wanted "
       +rWanted+"⭐ — Escape meter ভরলেই মুক্তি",
       "Police radio: stop that car! Wanted "+rWanted
       +" — fill the Escape meter");
     rSirenMs=2400;if(sp().getBoolean("event_sound",true))
      playGameSound("policeSiren");}}
   else if(police!=null){
    // v8.1 fair chase: police top speed is always below the player's
    // top speed, so holding GAS genuinely opens the gap and escapes.
    // Wanted level / harder mode only narrow that margin a little.
    int policeKmh=raceTopKmh()-Math.max(12,30-(rWanted-1)*6-rMode*3);
    police.x+=(carX-police.x)*Math.min(1f,dt*(0.65f+0.12f*rWanted));
    float gap=police.y-0.84f;
    police.y+=dt*(kmh-policeKmh)/900f;
    if(kmh>policeKmh+5)rEscapePct=Math.min(1f,rEscapePct+dt/(rElapsedMs<rTurboUntilMs?4f:6f));
    else if(gap>0.34f)rEscapePct=Math.min(1f,rEscapePct+dt/8f);
    else if(kmh>=RACE_KMH[rMode])rEscapePct=Math.min(1f,rEscapePct+dt/12f);
    else rEscapePct=Math.max(0f,rEscapePct-dt/20f);
    police.y=Math.max(0.90f,Math.min(1.60f,police.y));
    // Caught only when really slow AND police stays right behind
    // for a sustained 3 seconds — never while driving fast.
    if(police.y<=0.94f&&kmh<policeKmh-15)rPoliceCloseMs+=dtMs;
    else rPoliceCloseMs=0;
    rSirenMs-=dtMs;
    if(rSirenMs<=0){rSirenMs=2400; // wail repeats only while wanted
     if(sp().getBoolean("event_sound",true))playGameSound("policeSiren");}
    // Wanted escalates if the chase drags on at top speed (max 5).
    if(kmh>=RACE_MAX_KMH[rMode]-10&&rWanted<5){rWantedUpMs+=dtMs;
     if(rWantedUpMs>=4500){rWantedUpMs=0;rWanted++;
      policeRadio("Wanted বেড়েছে: "+rWanted+"⭐! Roadblock আসতে পারে",
       "Wanted up: "+rWanted+"! Roadblocks may appear");}}
    else rWantedUpMs=Math.max(0,rWantedUpMs-dtMs);
    // Helicopter joins at Wanted 2+: spotlight tracks the player;
    // staying lit and slow stalls the Escape meter, swerving breaks it.
    if(rWanted>=1&&rElapsedMs-rChaseStartMs>=1500){
     if(!rHeliActive){rHeliActive=true;rHeliX=carX;
      policeRadio("Helicopter এসেছে! Spotlight এড়িয়ে চালান",
       "Helicopter overhead! Dodge the spotlight");}
     rHeliX+=(carX-rHeliX)*Math.min(1f,dt*(0.45f+0.10f*rWanted));
     if(Math.abs(rHeliX-carX)<0.10f&&kmh<RACE_KMH[rMode])
      rEscapePct=Math.max(0f,rEscapePct-dt/14f);}
    else rHeliActive=false;
    // Roadblock (Wanted 2+): barriers leave exactly one gap lane.
    rRoadblockMs-=dtMs;
    if(rWanted>=1&&rRoadblockMs<=0){
     boolean rbOut=false;for(TrafficCar c:traffic)if(c.roadblock&&c.y<0.90f)rbOut=true;
     if(rbOut){rRoadblockMs=1500;}else{rRoadblockMs=Math.max(7000,12000-(rWanted-1)*1500)+racingRandom.nextInt(3000);
     TrafficCar rb2=new TrafficCar(0.5f,-0.16f,0f,0xFF1F2937,false);
     rb2.roadblock=true;rb2.variant=racingRandom.nextInt(5);rb2.curRel=0;
     traffic.add(rb2);
     policeRadio("সামনে Roadblock! ফাঁকা Lane দিয়ে যান",
      "Roadblock ahead! Take the gap lane");}}
    // Spike strip: covers two lanes, slows hard if crossed.
    rSpikeMs-=dtMs;
    if(rWanted>=1&&rSpikeMs<=0){
     boolean spOut=false;for(TrafficCar c:traffic)if(c.spike&&c.y<0.90f)spOut=true;
     if(spOut){rSpikeMs=1500;}else{rSpikeMs=Math.max(6500,11000-(rWanted-1)*1500)+racingRandom.nextInt(3000);
     TrafficCar sp2=new TrafficCar(0.5f,-0.16f,0f,0xFF111827,false);
     sp2.spike=true;sp2.variant=racingRandom.nextInt(4);sp2.curRel=0;
     traffic.add(sp2);
     policeRadio("রাস্তায় Spike Strip! ওই Lane এড়ান",
      "Spike strip on the road! Avoid those lanes");}}
    // Hide spot: green parking zone; drive in to drop Wanted.
    rHideMs-=dtMs;
    if(rHideMs<=0){rHideMs=24000+racingRandom.nextInt(8000);
     TrafficCar hs=new TrafficCar(
      RACE_LANES[racingRandom.nextBoolean()?0:4],-0.36f,1f,0xFF22C55E,true);
     hs.hideSpot=true;traffic.add(hs);
     showEventBanner(t("🅿️ Hide Spot সামনে! ঢুকলেই Wanted কমবে",
      "🅿️ Hide spot ahead! Drive in to drop Wanted"));}
    if(police.y<=0.94f&&rPoliceCloseMs>=3000&&rEscapePct<1f){traffic.remove(police);
     int fine=Math.min(20+20*rWanted,Math.max(0,rCoins));rCoins-=fine; // balanced fine, never wipes coins
     sp().edit().putInt("stat_police_caught",
      sp().getInt("stat_police_caught",0)+1).apply();
     rWanted=0;rEscapePct=0;rPoliceCoolUntilMs=rElapsedMs+45000;
     rHeliActive=false;rSpeedFrac*=0.45f;
     showEventBanner(t("🚓 Police ধরেছে! জরিমানা ","🚓 Caught! Fine ")
      +num(fine)+t(" Coin"," coins"));vibrate(200);}
    else if(rEscapePct>=1f||police.y>1.55f){traffic.remove(police);
     int bonus=30+20*rWanted;rCoins+=bonus;rBonusScore+=25*rWanted;
     rHeliActive=false;
     sp().edit().putInt("stat_police_escaped",
      sp().getInt("stat_police_escaped",0)+1).apply();
     rWanted=0;rEscapePct=0;rPoliceCoolUntilMs=rElapsedMs+40000;
     showEventBanner(t("🎉 Police থেকে পালিয়েছেন! +","🎉 You escaped the police! +")
      +num(bonus)+t(" Coin"," coins"));playGameSound("star");}}}
   // Occasional robbery target / robber car (never with Bank Truck/race finish)
   TrafficCar robT=null,robber=null;
   for(TrafficCar c:traffic){if(c.robTarget)robT=c;if(c.robber)robber=c;}
   if(!bankNear&&!rRaceMode&&rElapsedMs>45000){
    if(robT==null&&eventOn("robbery")&&rElapsedMs>rRobCoolUntilMs
     &&racingRandom.nextInt(4000)<dtMs){
     for(TrafficCar c:traffic)if(!c.coin&&!c.police&&!c.rival&&c.type==0
      &&c.y>0.05f&&c.y<0.55f){c.robTarget=true;robT=c;break;}
     if(robT!=null)showEventBanner(t("💰 ডাকাতির Target সামনে! পাশে থাকলেই Coin",
      "💰 Robbery target ahead! Stay beside it"));
     if(sp().getBoolean("event_sound",true))playGameSound("robberAlert");}
    if(robber==null&&robT==null&&eventOn("robber")
     &&rElapsedMs>rRobberCoolUntilMs&&racingRandom.nextInt(9000)<dtMs){
     TrafficCar rc=new TrafficCar(RACE_LANES[racingRandom.nextInt(RACE_LANES.length)],
      -0.12f,0.85f,0xFF7F1D1D,false);rc.robber=true;traffic.add(rc);robber=rc;
     showEventBanner(t("🚨 ডাকাত পালাচ্ছে! ধরে ফেললেই ১,০০০ Coin",
      "🚨 Robber fleeing! Catch it for 1,000 coins"));
     if(sp().getBoolean("event_sound",true))playGameSound("robberAlert");}}
   if(robT!=null){
    boolean near=Math.abs(robT.y-0.84f)<0.24f&&Math.abs(robT.x-carX)<0.24f;
    if(near)rRobProgress=Math.min(1f,rRobProgress+dt/3f);
    else rRobProgress=Math.max(0f,rRobProgress-dt/5f);
    if(rRobProgress>=1f){robT.robTarget=false;rRobProgress=0;
     int loot=120+racingRandom.nextInt(180);rCoins+=loot;
     rWanted=Math.min(3,rWanted+1);rRobCoolUntilMs=rElapsedMs+90000;
     rPoliceCoolUntilMs=Math.min(rPoliceCoolUntilMs,rElapsedMs+3000);
     sp().edit().putInt("stat_robberies",
      sp().getInt("stat_robberies",0)+1).apply();
     showEventBanner(t("💰 ডাকাতি সফল! +","💰 Robbery done! +")+num(loot)
      +t(" Coin • Wanted "," coins • Wanted ")+rWanted+"⭐");
     playGameSound("star");}
    else if(robT.y>1.35f){robT.robTarget=false;rRobProgress=0;
     rRobCoolUntilMs=rElapsedMs+60000;}}
   if(robber!=null){
    robber.x+=(carX>robber.x?-1:1)*dt*0.05f;
    robber.x=Math.max(RACE_ROAD_L+0.08f,Math.min(RACE_ROAD_R-0.08f,robber.x));
    boolean near=Math.abs(robber.y-0.84f)<0.22f&&Math.abs(robber.x-carX)<0.20f;
    if(near)rCatchProgress=Math.min(1f,rCatchProgress+dt/3.5f);
    else rCatchProgress=Math.max(0f,rCatchProgress-dt/6f);
    if(rCatchProgress>=1f){traffic.remove(robber);rCatchProgress=0;
     rCoins+=1000;rRobberCoolUntilMs=rElapsedMs+180000;
     sp().edit().putInt("stat_robbers_caught",
      sp().getInt("stat_robbers_caught",0)+1).apply();
     showEventBanner(t("🚨 ডাকাত ধরা পড়েছে! +১,০০০ Coin",
      "🚨 Robber caught! +1,000 coins"));playGameSound("star");vibrate(150);}
    else if(robber.y>1.45f){traffic.remove(robber);rCatchProgress=0;
     rRobberCoolUntilMs=rElapsedMs+120000;
     showEventBanner(t("🚨 ডাকাত পালিয়ে গেছে!","🚨 The robber got away!"));}}
  if(rRaceMode&&!rRaceFinished&&rDistance>=RACE_FINISH_M){
   rRaceFinished=true;int pos=racePosition();
   rFinishPos=pos;rPrizeCoins=racePrizeCoins(pos);
   rPrizeBonus=racePrizeBonus(pos);
   rCoins+=rPrizeCoins;rBonusScore+=rPrizeBonus;
   toast(positionMedal(pos)+" "+t("Finish! Position ","Finish! Position ")
    +positionName(pos)+" ("+num(pos)+"/"+num(5)+")  •  +"
    +num(rPrizeCoins)+" 🪙");
   finishRacing();return;}
  ensureBankTruckSchedule(); // approach spawns at due-20 s, unblockable
  updateBankTruck();
  { // Guard van servos beside its truck; leaves when truck is gone.
   TrafficCar gd=findGuard(),bk=currentBankTruck();
   if(gd!=null){if(bk==null){gd.rel=1.5f;gd.curRel=1.5f;}
    else{gd.y+=(bk.y-0.24f-gd.y)*Math.min(1f,dt*2.2f);
     int gl=raceLaneOf(bk.x)>=4?raceLaneOf(bk.x)-1:raceLaneOf(bk.x)+1;
     gd.x+=(RACE_LANES[gl]-gd.x)*Math.min(1f,dt*1.6f);
     gd.rel=bk.curRel;gd.curRel=bk.curRel;}}
   // Bag robber drives at the bag; reaching it first steals it.
   TrafficCar bagNow=findBag();
   for(TrafficCar c:new ArrayList<>(traffic))if(c.bagRobber){
    if(bagNow==null){c.rel=1.45f;c.curRel=1.45f;c.x+=(0.5f-c.x)*dt*0.4f;}
    else{float block=Math.abs(c.y-0.84f)<0.18f
       &&Math.abs(c.x-carX)<0.20f?0.35f:1f; // player can block it
     c.x+=Math.max(-dt*0.30f*block,Math.min(dt*0.30f*block,bagNow.x-c.x));
     c.y+=Math.max(-dt*0.16f*block,Math.min(dt*0.16f*block,bagNow.y-c.y));
     c.rel=1f;c.curRel=1f;
     if(Math.abs(c.x-bagNow.x)<0.07f&&Math.abs(c.y-bagNow.y)<0.07f){
      traffic.remove(bagNow);rBagStreak=0;c.rel=1.45f;c.curRel=1.45f;
      showEventBanner(t("🚨 ডাকাত ব্যাগ নিয়ে পালাল!",
       "🚨 The robber stole the bag!"));
      if(sp().getBoolean("event_sound",true))playGameSound("robberAlert");}}}}
  { // Train crossing segment: bell/horn once as it approaches.
   long seg=(long)Math.floor((roadOffset+1.2f)/7f);
   if(seg!=rTrainSeg){rTrainSeg=seg;
    if(seg%4==2&&rRunning)playGameSound("train");}}
  float playerY=0.84f;
  // Sub-step physics (max 8ms per step) + swept collision with
  // hitboxes matching the drawn vehicles: crash triggers as the
  // cars touch, never after visual overlap, never pass-through.
  int steps=Math.max(1,(int)Math.ceil(dtMs/8f));
  float sdt=dt/steps;
  for(int step=0;step<steps;step++){
   float prevCarX=carX;
   // Lateral physics: steering force accelerates the car, tyre
   // friction damps it (inertia — no instant direction change),
   // counter-steering brakes lateral motion harder.
   float err=carTargetX-carX;
   float grip=((rWeather==1||rWeather==3)?0.60f:1f)*vehicleGripMul()*(1f+upgradeLevel("grip")*0.06f);
   float desiredVel=Math.max(-1.55f,Math.min(1.55f,err*8.5f*grip));
   boolean counterSteer=carVelX*desiredVel<0;
   float latAccel=(counterSteer?13f:8.5f)*grip;
   if(carVelX<desiredVel)carVelX=Math.min(desiredVel,carVelX+latAccel*sdt);
   else carVelX=Math.max(desiredVel,carVelX-latAccel*sdt);
   carVelX*=Math.max(0f,1f-1.1f*sdt); // rolling friction
   carX+=carVelX*sdt;
   float edgeM=0.085f; // edge-lane centre reachable, whole car still on road + screen
   if(carX<RACE_ROAD_L+edgeM){carX=RACE_ROAD_L+edgeM;carVelX=Math.max(0,carVelX);}
   if(carX>RACE_ROAD_R-edgeM){carX=RACE_ROAD_R-edgeM;carVelX=Math.min(0,carVelX);}
   // same-lane spacing is handled by braking + floor below;
   // never teleport a car to a new y (it visibly disappeared
   // and reappeared, causing unfair crashes — v4.8)
   // horned front car slides toward its free lane
   for(TrafficCar car:traffic){
    if(car.coin||car.targetX<0||rivalOffscreen(car))continue;
    if(System.currentTimeMillis()>car.hornUntil){car.targetX=-1;continue;} // horn move expires
    float dx=car.targetX-car.x;
    float hornStep=Math.signum(dx)*Math.min(Math.abs(dx),0.38f*sdt);
    boolean blocked=false;
    for(TrafficCar o:traffic){
     if(o==car||o.coin)continue;
     if(Math.abs(o.x-(car.x+hornStep))<vehHalfW(o)+vehHalfW(car)
      &&Math.abs(o.y-car.y)<vehHalfH(o)+vehHalfH(car)){blocked=true;break;}}
    if(!blocked)car.x+=hornStep;
    if(Math.abs(car.targetX-car.x)<0.004f)car.targetX=-1;}
   // Rival AI: a rival stuck behind slower traffic changes to a
   // free adjacent lane (indicator blinks), instead of crawling
   // behind it for the whole race.
   for(TrafficCar rv:traffic){
    if(!rv.rival||rivalOffscreen(rv)||rv.targetX>=0
     ||rElapsedMs<rv.rivalLaneCoolMs)continue;
    boolean blocked=false;
    for(TrafficCar o:traffic){
     if(o==rv||o.coin||rivalOffscreen(o)||o.y>=rv.y)continue;
     if(Math.abs(o.x-rv.x)<0.07f&&rv.y-o.y<vehGap(rv,o)+0.16f
      &&o.curRel<rivalWantRatio(rv)-0.05f){blocked=true;break;}}
    if(!blocked)continue;
    int curLane=raceLaneOf(rv.x);
    for(int dir=-1;dir<=1&&rv.targetX<0;dir+=2){
     int lane=curLane+dir;
     if(lane<0||lane>=RACE_LANES.length)continue;
     float lx=RACE_LANES[lane];boolean free=true;
     for(TrafficCar o:traffic){
      if(o==rv||o.coin||rivalOffscreen(o))continue;
      if(Math.abs(o.x-lx)<vehHalfW(o)+vehHalfW(rv)+0.015f
       &&Math.abs(o.y-rv.y)<vehHalfH(o)+vehHalfH(rv)+0.05f)
       {free=false;break;}}
     if(free){rv.targetX=lx;rv.hornDir=dir;
      rv.hornUntil=System.currentTimeMillis()+1600;
      rv.rivalLaneCoolMs=rElapsedMs+3500;}}}
   Iterator<TrafficCar> it=traffic.iterator();
   while(it.hasNext()){TrafficCar car=it.next();
    float prevY=car.y;
    if(car.coin){
     if(car.bag&&car.bornMs>0&&rElapsedMs-car.bornMs<1100){
      // Falling bag: keeps the truck's forward speed, easing to
      // a stop on the road as it lands (visible fall, v5.5).
      car.bagSpeed=Math.max(0f,car.bagSpeed-1.8f*sdt);
      car.y+=rel*(1f-car.bagSpeed)*sdt;}
     else car.y+=rel*sdt;}
    else{
     // Traffic physics: each vehicle accelerates/brakes toward its
     // cruising speed; brakes for a vehicle ahead in its lane, and
     // brakes rather than entering a row that would block the last
     // free lane (anti-wall), keeping a passable gap always.
     // Front vehicle = smaller y (further up the road). A faster
     // vehicle behind brakes down to the front vehicle's speed.
     float want=car.rival?rivalWantRatio(car):car.rel;float floorY=-9f;
     if(!car.rival&&car.type!=3&&!car.police&&!car.guard
       &&!car.robber&&!car.bagRobber){
      if(rElapsedMs<rFreezeUntilMs)want*=0.20f;
      else if(rElapsedMs<rSlowUntilMs)want*=0.50f;}
     if(car.type==3){
      // Bank truck behaviour: on approach it holds its schedule --
      // its speed ratio is solved each step so it reaches the
      // drop point at bankDueMs whether the player cruises,
      // accelerates or brakes (clamped to a near-stop at the
      // slowest, so only sustained hard braking can delay it, and
      // then only until the player closes the remaining gap).
      // After the drop it accelerates hard away (curRel>1 pulls
      // forward) so it cannot be caught or rammed from behind.
      if(car.droppedBag)want=1.80f; // hard pull-away, uncatchable
      else if(car.bankDueMs>0){
       // Servo onto the approach profile: closing speed follows
       // the profile plus a correction if braking/accelerating
       // pushed the truck off it, so it still settles big and
       // visible ahead and drops the bag on the minute.
       float remainSec=Math.max(0f,
        (car.bankDueMs-rElapsedMs)/1000f);
       float closingWant=bankTruckClosing(remainSec)
        +(bankTruckDesiredY(remainSec)-car.y)/1.2f;
       want=1f-closingWant/Math.max(0.05f,rel);
       want=Math.max(0.02f,Math.min(1.30f,want));}
      else want=car.y>=-0.10f?0.26f:0.44f;}
     for(TrafficCar front:traffic){
      // The approaching bank truck keeps its schedule and its lane
      // is reserved; ordinary front-braking must not stall it.
      // An offscreen rival is virtual: he neither brakes for
      // traffic nor makes traffic brake for him.
      if(car.type==3&&!car.droppedBag)break;
      if(car.roadblock||car.spike)break; // fixed road furniture
      if(rivalOffscreen(car))break;
      if(front==car||front.coin||front.y>=car.y||rivalOffscreen(front))continue;
      float gap=vehGap(car,front);
      boolean sameLane=Math.abs(front.x-car.x)<0.07f;
      boolean wallRow=!sameLane&&raceWallAt(front.y,
       vehHalfH(car)+vehHalfH(front)+0.04f,car);
      if((sameLane||wallRow)&&car.y-front.y<gap+0.18f){
       if(!(car.type==3&&car.droppedBag&&!sameLane))
        want=Math.min(want,front.curRel); // brake to front speed
       floorY=Math.max(floorY,front.y+gap);}}
     float tAccel=car.rival?3.0f
      :car.type==3?(car.droppedBag?3.0f:1.6f)
      :want>car.curRel?0.35f:1.6f; // braking stronger than accelerating; rivals track their own speed
     if(car.curRel<want)car.curRel=Math.min(want,car.curRel+tAccel*sdt);
     else car.curRel=Math.max(want,car.curRel-tAccel*sdt);
     float newY=car.y+rel*(1f-car.curRel)*sdt;
     // Never teleport toward the player (floor snap caused cars to
     // vanish/reappear into accidents): only cap the advance if the
     // car was behind the floor; if already overlapping, braking
     // above reopens the gap gradually.
     if(car.y>=floorY&&newY<floorY)newY=floorY;
     car.y=newY;}
    if(car.coin){
     // Coin must never visually enter a traffic vehicle (v4.9):
     // separation uses the DRAWN sizes (larger than hitboxes), and
     // the coin is moved to a clear lane early or removed before
     // any visual overlap. No points either way; only the player
     // collecting it earns the coin.
     boolean touchesTraffic=false;
     // The bank bag drops right behind the truck on purpose: it must
     // never be moved away or deleted by this separation rule.
     if(!car.bag&&!car.hideSpot)for(TrafficCar o:traffic){
      if(o.coin||rivalOffscreen(o))continue;
      if(Math.abs(o.x-car.x)<0.145f&&Math.abs(o.y-car.y)<0.175f)
       {touchesTraffic=true;break;}}
     if(touchesTraffic){
      boolean moved=false;
      if(car.y<0.45f||(car.fuel&&car.y<0.60f)){
       for(int ln=0;ln<5&&!moved;ln++){
        boolean clear=true;
        for(TrafficCar o:traffic){
         if(o.coin||rivalOffscreen(o))continue;
         if(Math.abs(o.x-RACE_LANES[ln])<0.145f
          &&Math.abs(o.y-car.y)<0.30f){clear=false;break;}}
        if(clear){car.x=RACE_LANES[ln];moved=true;}}}
      if(!moved&&!car.fuel&&!isPickup(car)){it.remove();continue;}
      // A late fuel bottle is never deleted: it may pass behind
      // traffic (occluded) and emerge, still collectable.
     }
     if(rElapsedMs<rMagnetUntilMs&&!car.fuel&&!isPickup(car)&&!car.hideSpot
       &&car.y>0.25f&&car.y<0.95f&&Math.abs(car.x-carX)<0.34f)
      car.x+=(carX-car.x)*Math.min(1f,sdt*5f); // coin magnet pull
     if(car.bag&&car.y>0.45f&&car.y<0.98f&&Math.abs(car.x-carX)<0.30f)
      car.x+=(carX-car.x)*Math.min(1f,sdt*(rElapsedMs<rMagnetUntilMs?6f:2.2f)); // bag magnet
     float hx=(playerHalfW()+vehHalfW(car))*0.98f;
     float hy=(playerHalfH()+vehHalfH(car))*0.98f;
     if(sweptHit(car.x-prevCarX,prevY-playerY,
        car.x-carX,car.y-playerY,hx,hy)){
      if(car.hideSpot){it.remove();
       if(rWanted>0){rWanted--;rEscapePct=Math.min(1f,rEscapePct+0.35f);
        showEventBanner(t("🅿️ লুকিয়ে গেছেন! Wanted এখন ","🅿️ Hidden! Wanted now ")
         +rWanted+"⭐");playGameSound("star");vibrate(60);
        if(rWanted==0){TrafficCar pc2=currentPolice();
         if(pc2!=null)traffic.remove(pc2);
         rHeliActive=false;rEscapePct=0;rPoliceCoolUntilMs=rElapsedMs+40000;
         sp().edit().putInt("stat_police_escaped",
          sp().getInt("stat_police_escaped",0)+1).apply();
         showEventBanner(t("🎉 Police হারিয়ে ফেলেছে আপনাকে!",
          "🎉 You lost the police!"));}}
       continue;}
      if(isPickup(car)){it.remove();collectPickup(car);continue;}
      if(car.fuel){
       it.remove();
       float before=rFuel;
       rFuel=FUEL_MAX; // fuel bottle refills the tank fully
       if(rFuel>FUEL_LOW)rFuelWarned=false;
       feedbackEvent("fuelFill",true);
       toast(fuelIcon()+" "+fuelName()+t(" Full ভরেছে! এখন "," fully refilled! Now ")
        +num(Math.round(rFuel))+"%");
       if(animOn())racingFx.add(new Fx(car.x,playerY-0.08f,
        fuelIcon()+" +"+num(Math.round(rFuel-before))+"% "+fuelName(),0xFFF87171,0));
       continue;}
      it.remove();int gain=car.coinValue
       *(rElapsedMs<rDoubleUntilMs&&!car.bag?2:1);
      rCoins+=gain;feedbackEvent("coin",true);
      if(car.bag){playGameSound("star");rBagStreak++;
       int comboBonus=Math.min(200,Math.max(0,rBagStreak-1)*50);
       if(comboBonus>0){rCoins+=comboBonus;
        showEventBanner(t("🔥 Bag Combo x","🔥 Bag combo x")+num(rBagStreak)
         +" +"+num(comboBonus)+t(" Coin"," coins"));}
       sp().edit().putInt("stat_bank_bags",
        sp().getInt("stat_bank_bags",0)+1).apply();
       toast((car.vault?"🏦 VAULT! ":car.golden?"✨ Golden Bag! ":"💰 Bank Bag! ")
        +"+"+num(car.coinValue+comboBonus)+t(" Coin"," coins"));
       if(animOn())racingFx.add(new Fx(car.x,playerY-0.08f,
        "+"+num(car.coinValue+comboBonus)+" 🪙 BANK BAG",0xFFFFD700,0));}
      else if(animOn())racingFx.add(new Fx(car.x,playerY-0.06f,"+"+num(gain)+" 🪙",0xFFFFD700,0));
      continue;}
     if(car.y>1.45f){if(car.bag)rBagStreak=0;it.remove();continue;} // fully below board
    }else{
     if((car.roadblock||car.spike)&&!car.triggered
       &&prevY<playerY&&car.y>=playerY){car.triggered=true;
      int lane=raceLaneOf(carX);
      boolean hit=car.roadblock?lane!=car.variant
       :lane==car.variant||lane==car.variant+1;
      if(hit){rSpeedFrac*=car.roadblock?0.55f:0.62f;vibrate(160);
       rEscapePct=Math.max(0f,rEscapePct-0.15f);
       showEventBanner(car.roadblock
        ?t("🚧 Roadblock-এ ধাক্কা! Speed কমে গেছে","🚧 Hit the roadblock! Slowed down")
        :t("📌 Spike Strip! টায়ার ক্ষতি — Speed কমে গেছে","📌 Spike strip! Tyres damaged — slowed"));
       playGameSound("crash");}
      else{rEscapePct=Math.min(1f,rEscapePct+0.10f);
       if(animOn())racingFx.add(new Fx(carX,0.74f,
        car.roadblock?"🚧 CLEAR!":"📌 DODGED!",0xFF6EE7B7,0));}}
     float hx=(playerHalfW()+vehHalfW(car))*0.99f;
     float hy=(playerHalfH()+vehHalfH(car))*0.99f;
     if(!car.police&&!car.roadblock&&!car.spike&&!car.bagRobber
       &&sweptHit(car.x-prevCarX,prevY-playerY,
        car.x-carX,car.y-playerY,hx,hy)){
      if(rAirborne){/* jump ramp: fly over traffic */}
      else if(rElapsedMs<rShieldUntilMs&&car.type!=3){
       rShieldUntilMs=0;vibrate(120);
       if(car.rival)car.y=Math.min(car.y,0.52f); // rival races on ahead
       else it.remove();
       rLifeGraceUntilMs=System.currentTimeMillis()+2000;
       toast(t("🛡️ Shield বাঁচিয়ে দিল!","🛡️ Shield saved you!"));
       if(animOn())racingFx.add(new Fx(carX,0.74f,"🛡️ SHIELD!",0xFF60A5FA,0));
       continue;}
      // Life grace: no instant second crash after using Life
      else if(System.currentTimeMillis()>=rLifeGraceUntilMs){
       // stop exactly at contact, then crash
       finishRacing();return;}}
     if(prevY<playerY&&car.y>=playerY&&!car.roadblock&&!car.spike
       &&!car.bagRobber&&(!car.counted||car.rival)){
      // crossing moment: whoosh as the car sweeps past. Points
      // count once per car; a rival passed again still shows the
      // new position, but never pays twice.
      boolean firstPass=!car.counted;
      car.counted=true;if(firstPass)rOvertaken++;
      rOvertakePan=car.x<carX?-1f:car.x>carX?1f:0f;
      feedbackEvent("overtake",true);
      if(firstPass){if(rElapsedMs<rComboUntilMs)rCombo++;else rCombo=1;
       rComboUntilMs=rElapsedMs+4000;}
      int bonus=0;String fx="+"+num(1)+" 💨";
      if(rCombo>=2){bonus+=rCombo*2;fx="🔥 COMBO x"+num(rCombo)+" +"+num(bonus);}
      if(Math.abs(car.x-carX)<0.155f&&!car.police){
       bonus+=10;fx="😱 NEAR MISS +"+num(10);}
      if(rElapsedMs<rDoubleUntilMs)bonus*=2;
      if(!firstPass)bonus=0;
      rBonusScore+=bonus;
      if(car.rival)fx="🏁 "+rivalName(car)+" "+t("পেছনে","behind")
       +" • "+t("Position ","Position ")+num(racePosition())+"/"+num(5);
      if(animOn())racingFx.add(new Fx(car.x,playerY,fx,0xFF6EE7B7,0));}
     if((car.guard||car.bagRobber)&&car.y<-0.85f){
      it.remove();continue;} // fled beyond horizon
     if(car.type==3&&car.droppedBag&&car.y<-0.65f){
      it.remove();continue;} // escaped beyond horizon: free the next cycle
     if(car.type==3&&!car.droppedBag&&car.y>1.20f){
      if(car.bankDueMs>0)
       rNextBankTruckAtMs=car.bankDueMs+BANK_TRUCK_INTERVAL_MS;
      it.remove();continue;} // somehow passed without dropping
     if(car.rival&&prevY>=playerY&&car.y<playerY
      &&animOn())racingFx.add(new Fx(car.x,playerY,
       "🏁 "+rivalName(car)+" "+t("এগিয়ে গেল!","pulled ahead!")
       +" • "+t("Position ","Position ")+num(racePosition())+"/"+num(5),
       0xFFFCA5A5,0));
     if(car.y>1.45f&&!car.rival){it.remove();continue;}}}} // fully below board, never mid-screen; rivals stay in the race
  // Fuel drains only while actually driving (stepRacing never
  // runs paused): full tank = exactly 50 s. Collecting a bottle
  // above happens first, so a last-frame pickup still saves you.
  rFuel=Math.max(0f,rFuel-FUEL_DRAIN_PER_SEC*dt);
  if(rFuel<=FUEL_LOW&&rFuel>0&&!rFuelWarned){
   rFuelWarned=true;feedbackEvent("timeout",false);
   toast(t("⚠️ ","⚠️ Low ")+fuelName()+t(" কম! মাত্র ","! Only ")
    +num((int)Math.ceil(rFuel/FUEL_DRAIN_PER_SEC))
    +t(" সেকেন্ড বাকি — "," seconds left — grab the ")+fuelIcon()+" "+fuelPickupName()+t(" তুলুন!","!"));}
  if(rFuel<=0){rFuel=0;finishRacing(true);return;}
  rScore=racingScoreNow();
  if(racingInfoTv!=null)racingInfoTv.setText(racingInfoText());
  if(racingBoard!=null)racingBoard.invalidate();}
 void finishRacing(){finishRacing(false);}
 void finishRacing(boolean fuelOut){if(rOver)return;rScore=racingScoreNow();clearSavedGame("racing");
  stopEngineSound();
  rOver=true;rRunning=false;rPaused=false;clearRaceControls();
  handler.removeCallbacks(racingTick);refreshRacingToggle();
  feedbackEvent(fuelOut?"gameover":"crash",false);
  if(!fuelOut)sp().edit().putInt("vehicle_damage",
   Math.min(100,sp().getInt("vehicle_damage",0)+8)).apply();
  if(animOn())racingFx.add(new Fx(carX,0.84f,fuelOut?"⛽":"💥",0xFFF87171,2));
  SharedPreferences.Editor e=sp().edit();
  if((int)rDistance>sp().getInt("best_racing_distance",0))
   e.putInt("best_racing_distance",(int)rDistance);
  if(rCoins>sp().getInt("best_racing_coins",0))
   e.putInt("best_racing_coins",rCoins);
  if(rOvertaken>sp().getInt("best_racing_overtaken",0))
   e.putInt("best_racing_overtaken",rOvertaken);
  e.putInt("stat_racing_coins",sp().getInt("stat_racing_coins",0)+rCoins);
  e.putInt("stat_racing_distance",sp().getInt("stat_racing_distance",0)+(int)rDistance);
  e.apply();
  int earned=0;
  if(!rRecorded){rRecorded=true;
   earned=recordGame("racing",rScore,
    Math.max(0,rScore/10+(rDistance>100?5:0)-rPartialBase));}
  addGarageCoins(Math.max(0,rCoins-rCoinsBanked));rCoinsBanked=rCoins;
  String missionMsg=checkMission("racing",
   Math.max(0,rOvertaken-rMissionOvertaken),
   Math.max(0,rCoins-rMissionCoins),
   Math.max(0,(int)rDistance-rMissionDist));
  rMissionOvertaken=rOvertaken;rMissionCoins=rCoins;rMissionDist=(int)rDistance;
  String weeklyMsg="";
  if(!rEndCounted){rEndCounted=true;weeklyMsg=noteWeeklyGame("racing");}
  if(!rRaceFinished){ // Normal Drive performance prize
   rPrizeCoins=drivePrizeCoins(drivePerfScore());rPrizeBonus=0;
   if(rPrizeCoins>0){rCoins+=rPrizeCoins;
    addGarageCoins(rPrizeCoins);rCoinsBanked=rCoins;
    rMissionCoins=rCoins;}} // prize is not "collected" mission coins
  String msg=(rRaceFinished?racePrizeSummary():normalPrizeSummary())
   +(fuelOut?fuelIcon()+" "+fuelName()+t(" শেষ হয়ে গেছে!\n"," empty!\n"):"")
   +t("দূরত্ব: ","Distance: ")+num((int)rDistance)+t(" মিটার"," m")
   +"\n"+fuelIcon()+" "+fuelName()+": "+num(Math.round(rFuel))+"%"
   +"\n🪙 Coin: "+num(rCoins)
   +"\n"+t("Overtake: ","Overtakes: ")+num(rOvertaken)
   +"\nScore: "+num(rScore)
   +"\n"+t("পেয়েছেন ","Earned ")+num(earned)+t(" Points"," points")
   +"\n"+t("সেরা Score: ","Best score: ")+num(sp().getInt("best_racing",0))
   +"\n"+t("Car Racing Points: ","Car Racing points: ")
   +num(gamePoints("racing"))
   +"\n"+t("মোট Points: ","Total points: ")+num(profilePoints())
   +" (Level "+num(level())+")"
   +(missionMsg.isEmpty()?"":"\n"+missionMsg)
   +(weeklyMsg.isEmpty()?"":"\n"+weeklyMsg)+levelUpLine();
  if(racingBoard!=null)racingBoard.invalidate();
  refreshRacingToggle();
  if(!activityResumed||isFinishing()||isDestroyed())return;
  premiumDialog(fuelOut?fuelIcon()+" "+fuelName()+t(" শেষ! Car Racing শেষ"," empty! Race Over")
    :rScore>=300||rScore>=sp().getInt("best_racing",0)&&rScore>0
    ?t("🏎️ Car Racing শেষ!","🏎️ Car Racing Finished!")
    :t("💥 Crash! Car Racing শেষ","💥 Crash! Race Over"),msg,
   new String[]{rRaceFinished?t("🏁 Finish — Setup","🏁 Finish — Setup")
     :lifeLabel(rLivesUsed),t("↻ আবার খেলুন","↻ Play Again"),
    t("📸 Score Share","📸 Share Score"),t("🏠 হোম","🏠 Home")},
   new int[]{0,1,1,1},
   new Runnable[]{()->{if(rRaceFinished)showGameSetup("racing");
     else useRacingLife();},()->showGameSetup("racing"),
    ()->shareScoreImage("racing","🏎️ Car Racing — Score "+num(rScore),
     t("দূরত্ব ","Distance ")+num((int)rDistance)+t(" মিটার • Coin "," m • Coins ")
     +num(rCoins)+" • Overtake "+num(rOvertaken)),
    ()->showHome()},false);}
 void useRacingLife(){
  if(!rOver||rRaceFinished)return;
  if(!canUseLife(rLivesUsed)){lifeGate();return;} // Normal Life used: Premium is unlimited
  unrecordForLife("racing",rScore);
  sp().edit().putInt("stat_racing_coins",
   Math.max(0,sp().getInt("stat_racing_coins",0)-rCoins))
   .putInt("stat_racing_distance",
    Math.max(0,sp().getInt("stat_racing_distance",0)-(int)rDistance)).apply();
  if(rPrizeCoins>0){ // performance prize is re-earned at the real finish
   rCoins=Math.max(0,rCoins-rPrizeCoins);
   addGarageCoins(-rPrizeCoins);rCoinsBanked=rCoins;
   rMissionCoins=rCoins;rPrizeCoins=0;rPrizeBonus=0;}
  rPartialBase=rScore/10+(rDistance>100?5:0); // already paid: never twice
  rRecorded=false;rOver=false;rPaused=false;rRunning=true;
  rFuel=Math.max(rFuel,FUEL_MAX/2f); // Life: at least half a tank
  if(rFuel>FUEL_LOW)rFuelWarned=false;
  // Clear traffic around the player so the same race can continue;
  // coins/bank bag stay. Brief grace stops an instant second crash.
  traffic.removeIf(c->!c.coin&&c.type!=3&&!c.rival&&c.y>0.35f);
  for(TrafficCar c:traffic){
   if(c.type==3&&c.y>0.35f)c.y=0.30f; // bank truck: move ahead, keep its cycle
   if(c.rival&&c.y>0.35f&&c.y<1.35f)
    c.y=c.y<0.84f?0.30f:1.40f;} // rivals stay in the race, clear of the player
  clearRaceControls();carVelX=0;carTargetX=carX;
  rSpeedFrac=Math.min(rSpeedFrac,
   RACE_KMH[rRunMode]/(float)RACE_MAX_KMH[rRunMode]*0.6f);
  rLifeGraceUntilMs=System.currentTimeMillis()+3000;rLivesUsed++;
  playGameSound("sparkle");
  toast(lifeToast("একই Race আবার চলছে","Same race continues"));
  if(animOn())racingFx.add(new Fx(carX,0.74f,lifeUnlimited()?"👑 Life!":"❤️ Life!",0xFFFFD700,0));
  setBigStart("",false);refreshRacingToggle();saveCurrentGame();
  if(racingInfoTv!=null)racingInfoTv.setText(racingInfoText());
  if(racingBoard!=null)racingBoard.invalidate();
  handler.removeCallbacks(racingTick);
  handler.postDelayed(racingTick,16);startEngineSound();}
 // ---------- Gold Member ----------
 Map<String,LinearLayout> goldDurationRows=new LinkedHashMap<>();View goldStepAnchor=null;
 String goldDurationKey(){String k=sp().getString("gold_duration","lifetime");
  return Arrays.asList("1m","3m","6m","1y","lifetime").contains(k)?k:"lifetime";}
 String goldDurationLabel(String key){
  switch(key){case "1m":return t("১ মাস","1 month");case "3m":return t("৩ মাস","3 months");
   case "6m":return t("৬ মাস","6 months");case "1y":return t("১ বছর","1 year");
   default:return t("Lifetime (আজীবন)","Lifetime");}}
 int durationTier(String key){switch(key){case "1m":return 1;case "3m":return 2;
  case "6m":return 3;case "1y":return 4;default:return 5;}}
 String durationSummary(String key){switch(key){
  case "1m":return t("👑 সব গেমে Unlimited Life • ♾️ Tic Tac Toe-তে Unlimited Hint • Gold Badge","👑 Unlimited Life in every game • ♾️ Unlimited Tic Tac Toe hints • Gold badge");
  case "3m":return t("১ মাসের সব (Unlimited Lifeসহ) + Snake Extreme • Car Racing Extreme","All of 1 month (incl. Unlimited Life) + Snake Extreme • Car Racing Extreme");
  case "6m":return t("৩ মাসের সব + Neon Teal Accent","All of 3 months + Neon Teal accent");
  case "1y":return t("৬ মাসের সব + Royal Purple Theme • Royal Gold Accent","All of 6 months + Royal Purple theme • Royal Gold accent");
  default:return t("সব Feature আজীবন + Ocean Theme • Hot Pink Accent • Lifetime Badge","All features for life + Ocean theme • Hot Pink accent • Lifetime badge");}}
 String durationFeatures(String key){switch(key){
  case "1m":return t("✓ Normal/Free-এর সব Feature\n✓ 👑 Unlimited Life — সব গেমে Game Over হলে ওইখান থেকেই বারবার আবার শুরু, একই Score/Coin/Level থেকে (Normal/Free-তে প্রতি খেলায় ১টি Life)\n✓ ♾️ Tic Tac Toe-তে Unlimited Hint — কোনো Limit নেই, খেলা শেষ না হওয়া পর্যন্ত বারবার নেওয়া যাবে (board-এ visual clue)\n✓ Gold Member Badge\n✓ Ad-free, গেম Offline","✓ All Normal/Free features\n✓ 👑 Unlimited Life — continue from game over again and again in every game with the same score/coins/level (Normal/Free gets 1 Life per game)\n✓ ♾️ Unlimited hints in Tic Tac Toe — no limit, keep taking hints until the game ends (visual clue in board)\n✓ Gold Member badge\n✓ Ad-free, games offline");
  case "3m":return t("✓ ১ মাসের সব Feature (👑 Unlimited Life ও Tic Tac Toe-তে ♾️ Unlimited Hintসহ)\n✓ Snake Extreme Speed\n✓ Car Racing Extreme Mode","✓ All 1-month features (incl. 👑 Unlimited Life & ♾️ unlimited Tic Tac Toe hints)\n✓ Snake Extreme speed\n✓ Car Racing Extreme mode");
  case "6m":return t("✓ ৩ মাসের সব Feature\n✓ Neon Teal Accent Color","✓ All 3-month features\n✓ Neon Teal accent colour");
  case "1y":return t("✓ ৬ মাসের সব Feature\n✓ Royal Purple Theme\n✓ Royal Gold Accent Color","✓ All 6-month features\n✓ Royal Purple theme\n✓ Royal Gold accent colour");
  default:return t("✓ ১ বছরের সব Feature — আজীবন\n✓ Ocean Theme\n✓ Hot Pink Accent Color\n✓ Exclusive Lifetime Badge\n✓ মেয়াদ শেষ হওয়ার চিন্তা নেই","✓ All 1-year features — for life\n✓ Ocean theme\n✓ Hot Pink accent colour\n✓ Exclusive Lifetime badge\n✓ No expiry to worry about");}}
 void refreshGoldDuration(){
  for(Map.Entry<String,LinearLayout> e:goldDurationRows.entrySet()){
   boolean sel=e.getKey().equals(goldDurationKey());LinearLayout r=e.getValue();TextView sub=(TextView)r.getTag();
   if(sub!=null)sub.setText((sel?t("✅ বাছাই করা আছে • ","✅ Selected • "):"")
    +durationSummary(e.getKey())+t(" • Code সম্পূর্ণ ফ্রি • এই ফোনে একবারই ব্যবহার"," • Code completely free • One-time on this device"));
   r.setBackground(ripple(modernGrad(sel?blend(CARD2,ACCENT,0.30f):blend(CARD,0xFFFFFFFF,0.04f),sel?blend(CARD,ACCENT,0.16f):CARD,20,sel?2:1,sel?ACCENT:LINE),blend(ACCENT,0x00000000,0.5f)));}}
 void showGold(){showGold(null);}
 void showGold(String from){
  if(from!=null)goldReturnScreen=from;
  else if(!"gold".equals(screen)&&!"features".equals(screen)
   &&!"home".equals(screen)&&!"settings".equals(screen)
   &&!"profile".equals(screen))goldReturnScreen="settings";
  else if(!"gold".equals(screen))goldReturnScreen=screen;
  stopTimers();screen="gold";backTo=()->returnToScreen(goldReturnScreen);
  palette();LinearLayout l=col();
  goldDurationRows.clear();
  pageTitle(l,t("👑 Gold Member (Premium)","👑 Gold Member (Premium)"),
   ()->returnToScreen(goldReturnScreen));
  LinearLayout hero=card();hero.setBackground(modernGrad(0xFF2A1E05,0xFF120B02,20,2,0xFFFFD700));
  hero.addView(tv(isGold()?t("👑 আপনি Gold Member ⭐","👑 You are a Gold Member ⭐")
   :Gold.isExpired(this)?t("⌛ Gold মেয়াদ শেষ হয়ে গেছে","⌛ Gold has expired"):t("👑 Gold Member হোন","👑 Become a Gold Member"),19,0xFFFFF8E7,true));
  if(isGold())hero.addView(tv(t("Username: @","Username: @")+Gold.username(this)
   +"\n"+t("মেয়াদ: ","Membership: ")+tierDurationLabel(goldTier())
   +(goldTier()>=5?t(" — সব Feature খোলা"," — all features unlocked")
     :"\n"+t("মেয়াদ শেষ: ","Expires: ")+Gold.expiryIso(this)+"  •  "+t("বাকি ","")+num(Math.max(0,Gold.remainingDays(this)))+t(" দিন"," days left")),15,0xFFE8DCC0,true));
  else if(Gold.isExpired(this))hero.addView(tv(t("Username: @","Username: @")+Gold.username(this)+"\n"+t("মেয়াদ শেষ হয়েছিল: ","Expired on: ")+Gold.expiryIso(this)
   +t("\nনতুন Code নিয়ে আবার চালু করুন — আপনার Score/Data সব থাকবে।","\nGet a fresh code to renew — your scores/data stay safe."),14,0xFFE8DCC0));
  Button jump=btn(isGold()?t("⬇ মেয়াদ বাড়ানো / Code বসানো","⬇ Renew / Enter Code")
   :sp().getBoolean("gold_requested",false)?t("⬇ ধাপ ২: Code বসান","⬇ Step 2: Enter Code")
   :t("⬇ ধাপ ১: ফ্রি Code চান","⬇ Step 1: Request Free Code"),true);
  jump.setOnClickListener(v->scrollToView(goldStepAnchor));
  addGap(hero,8);hero.addView(jump);
  if(Gold.isExpired(this)){Button eu=btn(t("👤 Username বদলান (Profile)","👤 Change Username (Profile)"),false);
   eu.setOnClickListener(v->showEditProfile());addGap(hero,8);hero.addView(eu);}
  l.addView(hero);
  LinearLayout free=card();free.setBackground(bg(CARD2,18,2,ACCENT));
  free.addView(tv(t("💚 Code সম্পূর্ণ ফ্রি — স্পষ্ট করে বলছি","💚 The code is completely free — clearly stated"),17,ACCENT,true));
  free.addView(tv(t("Gold Code-এর জন্য কোনো টাকা লাগবে না। এক টাকাও না। Admin-এর এতে কোনো লাভ নেই। শুধু Username দিয়ে Email-এ চাইলেই Code পাঠিয়ে দেওয়া হবে। কেউ টাকা চাইলে দেবেন না।",
   "The Gold code costs no money at all. Not a single taka. The admin makes no profit from it. Just request by email with your username. Never pay anyone for it."),14,TEXT));
  free.addView(tv(t("🔂 প্রতিটি Code এই ফোনে একবারই ব্যবহার করা যাবে — চালু হলেই Code-টি ব্যবহৃত হয়ে যাবে, একই Code আবার চালু করা যাবে না।",
   "🔂 Each code is one-time use on this device — once activated here it is consumed and cannot activate again here."),13,ACCENT,true));
  l.addView(free);
  section(l,t("⭐ Premium/Gold বনাম Normal/Free","⭐ Premium/Gold vs Normal/Free"));
  l.addView(tv(t("Category অনুযায়ী সাজানো — কোন Feature Normal-এ কেমন আর Premium-এ কেমন, এক নজরেই বোঝা যাবে। Gold Code সম্পূর্ণ ফ্রি।",
   "Organised by category — see at a glance what each feature is like in Normal and in Premium. The Gold code is completely free."),13,MUTED));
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
  l.addView(tv(t("পছন্দের মেয়াদ বেছে Email পাঠান — Code সম্পূর্ণ ফ্রি এবং এই ফোনে একবারই ব্যবহার করা যাবে।",
   "Choose a duration and send the email — the code is completely free and one-time use on this device."),13,MUTED));addGap(l,8);
  for(String key:new String[]{"1m","3m","6m","1y","lifetime"}){
   String icon=key.equals("lifetime")?"♾️":"📅";
   goldDurationRows.put(key,menuRow(l,icon,goldDurationLabel(key),durationSummary(key),
    ()->{sp().edit().putString("gold_duration",key).apply();refreshGoldDuration();}));}
  if(!isGold()){
   String uname=Gold.username(this);
   boolean requested=sp().getBoolean("gold_requested",false);
   if(!requested){
    // Step 1 only: email request. Username comes from Profile (set once).
    goldStepAnchor=section(l,t("ধাপ ১: Email-এ ফ্রি Code চান","Step 1: Request free code by email"));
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
       +"নাম: "+pname+"\nUsername: @"+uname+"\nকতদিনের জন্য চাই: "+goldDurationLabel(goldDurationKey())+"\nApp Version: "+UpdateChecker.currentVersion(this)
       +"\n\nদয়া করে আমার Username-এর জন্য Gold Code পাঠিয়ে দিন।\n\nধন্যবাদ।";
      if(sendEmail(subject,body)){pendingGoldEmail=true;externalLaunch=true;sp().edit().putBoolean("pending_gold_email",true).apply();}});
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
    goldStepAnchor=section(l,t("ধাপ ২: Email-এ পাওয়া Code বসান","Step 2: Enter the code from your email"));
    LinearLayout s2=card();
    s2.addView(tv(t("আপনার Username: @","Your username: @")+uname,16,TEXT,true));
    s2.addView(tv(t("Code Email-এ পাঠানো হবে। পেলে নিচে বসিয়ে চালু করুন। মনে রাখুন: প্রতিটি Code এই ফোনে একবারই ব্যবহার করা যাবে।",
     "Your code will arrive by email. Enter it below to activate. Remember: each code is one-time use on this device."),13,MUTED));
    EditText codeInput=input(t("Gold Code (XXXX-XXXX-XXXX-XXXX)","Gold code (XXXX-XXXX-XXXX-XXXX)"),false,false);s2.addView(codeInput);
    Button act=btn(t("👑 Gold চালু করুন","👑 Activate Gold"),true);
    act.setOnClickListener(v->{long lock=Gold.activationLockMillis(this);
     if(lock>0){toast(t("বারবার ভুল Code। অপেক্ষা করুন: ","Too many wrong codes. Wait: ")+num(lock/1000)+t(" সেকেন্ড"," sec"));return;}
     if(Gold.activateUsername(this,uname,codeInput.getText().toString())){feedback(true);awardBadgeRewards();
      sp().edit().remove("gold_requested").apply();
      celebrate(t("👑 Gold Member হয়েছেন!","👑 Welcome, Gold Member!"),
       t("Username: @","Username: @")+Gold.username(this)+"\n"+t("মেয়াদ: ","Membership: ")+tierDurationLabel(goldTier())
       +(goldTier()>=5?t("\nসব Feature খোলা ♾️","\nAll features unlocked ♾️")
        :"\n"+t("মেয়াদ শেষ: ","Expires: ")+Gold.expiryIso(this)+"\n"+t("বাকি ","")+num(Math.max(0,Gold.remainingDays(this)))+t(" দিন"," days left")),()->showGold());}
     else{feedback(false);
      if(Gold.isConsumed(this,uname,codeInput.getText().toString()))
       alert(t("🔂 Code আগেই ব্যবহার হয়েছে","🔂 Code already used"),
        t("এই Code একবার ব্যবহার হয়ে গেছে, তাই আবার চালু করা যাবে না। নতুন ফ্রি Code চেয়ে Email পাঠান।",
          "This code has already been used on this device and cannot activate again here. Request a fresh free code by email."));
      else alert(t("❌ Code মিলেনি","❌ Code did not match"),
       t("Code ঠিকমতো লিখেছেন কিনা দেখুন। Code শুধু আপনার Username (@" +uname+")-এর জন্যই কাজ করবে, মেয়াদ শেষ হয়ে গেলে নতুন Code লাগবে।",
         "Check the code. It works only for your username (@"+uname+"); expired codes need a fresh one."));}});
    s2.addView(act);
    Button again=btn(t("আবার Email পাঠান","Send email again"),false);
    again.setOnClickListener(v->{sp().edit().remove("gold_requested").apply();showGold();});
    addGap(s2,8);s2.addView(again);l.addView(s2);
   }
  }else{
   LinearLayout c=card();goldStepAnchor=c;
   Button renew=btn(t("✉️ মেয়াদ বাড়াতে নতুন Code চান (ফ্রি)","✉️ Request renewal code (free)"),false);
   renew.setOnClickListener(v->sendEmail("My Gaming App Gold Renewal - @"+Gold.username(this),
    "আসসালামু আলাইকুম,\n\nআমার Gold মেয়াদ বাড়ানোর জন্য নতুন Code চাই (সম্পূর্ণ ফ্রি)।\n\nনাম: "+sp().getString("profile_name","").trim()
    +"\nUsername: @"+Gold.username(this)+"\nবর্তমান মেয়াদ শেষ: "+Gold.expiryIso(this)
    +"\nকতদিনের জন্য চাই: "+goldDurationLabel(goldDurationKey())+"\nApp Version: "+UpdateChecker.currentVersion(this)
    +"\n\nদয়া করে নতুন Gold Code পাঠিয়ে দিন।\n\nধন্যবাদ।"));
   c.addView(renew);addGap(c,12);
   c.addView(tv(t("নতুন Code পেলে এখানে বসিয়ে মেয়াদ বাড়ান (প্রতিটি Code এই ফোনে একবারই ব্যবহার করা যাবে):",
    "Got a new code? Enter it here to extend (each code is one-time use on this device):"),13,MUTED));
   EditText renewInput=input(t("নতুন Gold Code (XXXX-XXXX-XXXX-XXXX)","New Gold code (XXXX-XXXX-XXXX-XXXX)"),false,false);c.addView(renewInput);
   Button renewAct=btn(t("👑 নতুন Code চালু করুন","👑 Activate New Code"),true);
   renewAct.setOnClickListener(v->{long glock=Gold.activationLockMillis(this);
    if(glock>0){feedback(false);toast(t("বারবার ভুল Code। অপেক্ষা করুন: ","Too many wrong codes. Wait: ")+num(glock/1000)+t(" সেকেন্ড"," sec"));return;}
    if(goldDowngradeBlocked(Gold.username(this),renewInput.getText().toString())){feedback(false);return;}
    if(Gold.isConsumed(this,Gold.username(this),renewInput.getText().toString())){
     feedback(false);alert(t("🔂 Code আগেই ব্যবহার হয়েছে","🔂 Code already used"),
      t("এই Code একবার ব্যবহার হয়ে গেছে, আবার চালু করা যাবে না।","This code has already been used on this device."));return;}
    if(Gold.activateUsername(this,Gold.username(this),renewInput.getText().toString())){awardBadgeRewards();
     feedback(true);toast(t("👑 Gold চালু হয়েছে: ","👑 Gold active: ")+tierDurationLabel(goldTier())
      +(goldTier()>=5?"":" • "+Gold.expiryIso(this)));showGold();}
    else{feedback(false);alert(t("❌ Code মিলেনি","❌ Code did not match"),
     t("Code ঠিকমতো লিখেছেন কিনা দেখুন।","Check the code and try again."));}});
   c.addView(renewAct);addGap(c,8);
   Button off=btn(t("Gold বন্ধ করুন","Turn Off Gold"),false);
   off.setOnClickListener(v->confirm(t("Gold বন্ধ করবেন?","Turn off Gold?"),
    t("Gold Feature বন্ধ হয়ে যাবে, কিন্তু Score/Data থাকবে। সতর্কতা: ব্যবহৃত Code এই ফোনে একবারই কাজ করে — বন্ধ করলে একই Code দিয়ে আবার চালু করা যাবে না, নতুন Code লাগবে।",
      "Gold features will turn off, scores/data stay. Warning: your code was one-time use on this device — turning off means it cannot re-activate; you will need a fresh code."),
    ()->{Gold.deactivate(this);toast(t("Gold বন্ধ হয়েছে","Gold turned off"));showGold();}));
   c.addView(off);l.addView(c);}
  scaffold(l,"settings");refreshGoldDuration();}
 // Open mail compose with recipient+subject+body pre-filled, so the
 // user only taps Send. Subject/body go BOTH in the mailto URI
 // (percent-encoded, Bangla included) and as extras — bare mailto +
 // extras alone left Gmail's compose empty on some phones (v1.0 bug).
 boolean goldDowngradeBlocked(String uname,String code){
  if(!isGold())return false;
  long[] dec=Gold.decodeCode(uname,code,Gold.effectiveToday(this));
  if(dec==null)return false;
  long curExp=Gold.expiryDays(this);int curTier=goldTier();
  if(dec[1]<curTier||dec[0]<curExp){
   alert(t("⚠️ এই Code আপনার বর্তমান Gold কমিয়ে দেবে","⚠️ This code would downgrade your Gold"),
    t("আপনার বর্তমান মেয়াদ: ","Your current membership: ")+tierDurationLabel(curTier)
    +(curTier>=5?"":" • "+Gold.expiryIso(this))
    +t("\nএই Code তার চেয়ে ছোট মেয়াদের, তাই চালু করা হয়নি — Code-টি ব্যবহারও হয়নি, পরে মেয়াদ শেষ হলে কাজে লাগতে পারে। বড় মেয়াদের Code নিন।",
     "\nThis code is shorter, so it was not activated and not consumed. Please use a longer-duration code."));
   return true;}
  return false;}
 boolean sendEmail(String subject,String body){
  String to="whyitworks.science@gmail.com";
  externalLaunch=true;
  try{Uri uri=Uri.parse("mailto:"+to+"?subject="+Uri.encode(subject)+"&body="+Uri.encode(body));
   Intent i=new Intent(Intent.ACTION_SENDTO,uri);
   i.putExtra(Intent.EXTRA_EMAIL,new String[]{to});
   i.putExtra(Intent.EXTRA_SUBJECT,subject);i.putExtra(Intent.EXTRA_TEXT,body);
   startActivity(i);return true;}
  catch(Exception e){externalLaunch=false;alert(t("Email App পাওয়া যায়নি","No email app found"),
   t("নিজে Email পাঠান এই ঠিকানায়:\nwhyitworks.science@gmail.com\n\nSubject: ","Send it yourself to:\nwhyitworks.science@gmail.com\n\nSubject: ")+subject+"\n\n"+body);return false;}}
 // ---------- settings ----------
 void showSettings(){stopTimers();screen="settings";tab="settings";backTo=null;palette();LinearLayout l=col();
  pageTitle(l,t("⚙️ সেটিংস","⚙️ Settings"),null);
  section(l,t("👑 Premium ও ভাষা","👑 Premium & language"));
  menuRow(l,"👑",t("Gold Member (Premium)","Gold Member (Premium)"),
   isGold()?goldStatusLine()
    :t("Code সম্পূর্ণ ফ্রি — কোনো টাকা নয়, Admin-এর লাভ নেই","Code completely free — no money, no admin profit"),()->showGold());
  menuRow(l,"🌐",t("ভাষা (Language)","Language"),bn()?"বাংলা":"English",()->showLanguage());
  section(l,t("🎨 চেহারা ও শব্দ","🎨 Look & sound"));
  menuRow(l,"🎨",t("Appearance (Theme, Accent, Text Size)","Appearance (Theme, Accent, Text Size)"),
   themeLabel()+" • "+(bn()?ACCENT_BN[accentIdx()]:ACCENT_EN[accentIdx()]),()->showAppearance());
  menuRow(l,"🔊",t("Sound, গান ও Vibration","Sound, Song & Vibration"),
   (sp().getBoolean("sound",true)?t("Sound চালু","Sound on"):t("Sound বন্ধ","Sound off"))+" • "+(sp().getBoolean("vibration",true)?t("Vibration চালু","Vibration on"):t("Vibration বন্ধ","Vibration off")),()->showSound());
  section(l,t("🎮 গেম","🎮 Game"));
  menuRow(l,"🌟",t("Major Update Hub","Major Update Hub"),
   t("Career, Collection, Lucky Box","Career, collection, lucky box"),
   ()->showMajorHub());
  menuRow(l,"🚓",t("Game Event (Police/ডাকাতি)","Game Events (Police/Robbery)"),
   t("Event চালু/বন্ধ ও Landscape Control","Event on/off & landscape controls"),
   ()->showGameEvents());
  section(l,t("🔒 নিরাপত্তা ও Backup","🔒 Security & backup"));
  menuRow(l,"🔔",t("Notification","Notifications"),sp().getBoolean("notifications",true)?t("চালু","On"):t("বন্ধ","Off"),()->showNotifications());
  menuRow(l,"🔒",t("নিরাপত্তা (App Lock)","Security (App Lock)"),hasLock()?t("Lock চালু আছে","Lock is on"):t("Lock নেই","No lock"),()->showSecurity());
  menuRow(l,"☁️",t("Google Drive Backup","Google Drive Backup"),t("Drive Folder-এ Auto Backup ও Restore","Auto-backup & restore via Drive folder"),()->showBackup());
  menuRow(l,"⬆️",t("App Update","App Update"),"v"+UpdateChecker.currentVersion(this)
   +(UpdateChecker.pendingVersion(this).isEmpty()?"":t(" • নতুন v"," • New v")+UpdateChecker.pendingVersion(this)+t(" এসেছে!"," available!")),()->showUpdate());
  section(l,t("ℹ️ তথ্য","ℹ️ Information"));
  menuRow(l,"✨",t("সব Feature","All Features"),t("এই App-এ যা যা আছে","Everything in this app"),()->showFeatures());
  menuRow(l,"🛡️",t("Privacy Policy","Privacy Policy"),"",()->showPrivacy());
  menuRow(l,"👨‍💻",t("Developer Info","Developer Info"),"Md. Mashrafe Fardoush",()->showDeveloper());
  menuRow(l,"🐞",t("Bug Report","Bug Report"),"whyitworks.science@gmail.com",()->showBugReport());
  TextView ver=tv("My Gaming App v"+UpdateChecker.currentVersion(this)+" • "+t("সব গেম Offline","All games offline"),12,MUTED);
  ver.setGravity(Gravity.CENTER);l.addView(ver);
  scaffold(l,"settings");}
 void showGameEvents(){stopTimers();screen="events";backTo=()->showSettings();
  palette();LinearLayout l=col();
  pageTitle(l,t("🚓 Game Event","🚓 Game Events"),()->showSettings());
  LinearLayout c=card();
  switchRow(c,t("🚓 Police Chase","🚓 Police Chase"),
   t("বেশি Speed-এ Police তাড়া করবে, পালানো যাবে","Speeding brings a chase you can escape"),
   eventOn("police"),v->sp().edit().putBoolean("event_police",v).apply());
  switchRow(c,t("💰 ডাকাতি Event","💰 Robbery Event"),
   t("মাঝে মাঝে 💰 Target গাড়ি আসবে","A 💰 target car appears sometimes"),
   eventOn("robbery"),v->sp().edit().putBoolean("event_robbery",v).apply());
  switchRow(c,t("🚨 ডাকাত ধরা Event","🚨 Robber-Catch Event"),
   t("মাঝে মাঝে ডাকাত পালাবে, ধরলে ১,০০০ Coin","A robber flees sometimes; catch for 1,000 coins"),
   eventOn("robber"),v->sp().edit().putBoolean("event_robber",v).apply());
  switchRow(c,t("🦅 Snake Event (ঈগল/Rival/Treasure/Boss)","🦅 Snake Events (eagle/rival/treasure/boss)"),
   t("ঈগল/Rival মাত্র ৪–৫ সেকেন্ড আসে","Eagle/rival appear for only 4-5 seconds"),
   sp().getBoolean("event_snake",true),
   v->sp().edit().putBoolean("event_snake",v).apply());
  switchRow(c,t("💎 Tic Tac Toe Event (Treasure/Champion/Mystery)","💎 Tic Tac Toe Events (treasure/champion/mystery)"),
   t("মাঝে মাঝে Treasure Cell ও Champion Match","Occasional treasure cell and champion match"),
   sp().getBoolean("event_ttt",true),
   v->sp().edit().putBoolean("event_ttt",v).apply());
  switchRow(c,t("📱 Landscape Control বদল","📱 Swap Landscape Controls"),
   t("Landscape-এ Steering ডানে, Gas/Brake বামে","Steering right, Gas/Brake left in landscape"),
   sp().getBoolean("landscape_swap",false),
   v->sp().edit().putBoolean("landscape_swap",v).apply());
  switchRow(c,t("🔊 Event Sound (Siren/Coin)","🔊 Event Sounds (siren/coin)"),
   t("শুধু গেমের ভেতরে","Inside games only"),
   sp().getBoolean("event_sound",true),
   v->sp().edit().putBoolean("event_sound",v).apply());
  switchRow(c,t("📳 Event Vibration","📳 Event Vibration"),
   t("ধরা পড়লে/ডাকাত ধরলে কাঁপবে","Vibrate on catch events"),
   sp().getBoolean("event_vibration",true),
   v->sp().edit().putBoolean("event_vibration",v).apply());
  l.addView(c);
  TextView st=tv(t("📊 Police থেকে পালিয়েছেন: ","📊 Police escapes: ")
   +num(sp().getInt("stat_police_escaped",0))
   +t("  •  ধরা পড়েছেন: ","  •  Caught: ")
   +num(sp().getInt("stat_police_caught",0))+"\n"
   +t("💰 ডাকাতি: ","💰 Robberies: ")+num(sp().getInt("stat_robberies",0))
   +t("  •  🚨 ডাকাত ধরেছেন: ","  •  🚨 Robbers caught: ")
   +num(sp().getInt("stat_robbers_caught",0))+"\n"
   +t("🐍 Snake Coin মোট: ","🐍 Snake coins total: ")+num(sp().getInt("snake_coins_total",0))
   +t("  •  🔥 সেরা Combo: ","  •  🔥 Best combo: ")+num(sp().getInt("stat_snake_best_combo",0))
   +t("  •  🦅 পালানো: ","  •  🦅 Escapes: ")+num(sp().getInt("stat_snake_escape",0))+"\n"
   +t("💎 TTT Treasure: ","💎 TTT treasure: ")+num(sp().getInt("stat_ttt_treasure",0))
   +t("  •  👑 Champion জয়: ","  •  👑 Champion wins: ")+num(sp().getInt("stat_ttt_champion",0))
   +t("  •  ❓ Mystery: ","  •  ❓ Mystery: ")+num(sp().getInt("stat_ttt_mystery",0)),13.5f,TEXT,true);
  st.setSingleLine(false);l.addView(st);
  scaffold(l,"settings");}
 String themeLabel(){if("system".equals(Prefs.themeRaw(this)))return "System";
  switch(Prefs.theme(this)){
   case "mid":return "Mid";case "light":return "Light";
   case "royal":return hasTier(Gold.TIER_THEME_ROYAL)?"Royal Purple ⭐":"Dark";
   case "ocean":return hasTier(Gold.TIER_THEME_OCEAN)?"Ocean ⭐":"Dark";
   default:return "Dark";}}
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
   {"system","📱 System",t("ফোনের Dark/Light অনুযায়ী নিজে বদলাবে","Follows your phone Dark/Light setting")},
   {"royal","👑 Royal Purple ⭐",t("Gold Member Theme","Gold Member theme")},
   {"ocean","🌊 Ocean ⭐",t("Gold Member Theme","Gold Member theme")}};
  for(String[] th:themes){final String key=th[0];
   final int themeTier=key.equals("royal")?Gold.TIER_THEME_ROYAL:key.equals("ocean")?Gold.TIER_THEME_OCEAN:0;
   menuRow(l,"🎨",th[1],(key.equals(Prefs.themeRaw(this))&&hasTier(themeTier)?t("✅ বাছাই করা আছে • ","✅ Selected • "):"")+th[2]
    +(themeTier>0?(hasTier(themeTier)?t(" • "," • ")+tierDurationLabel(themeTier)+t(" থেকে খোলা"," unlocked")
      :t(" • 🔒 "," • 🔒 ")+tierDurationLabel(themeTier)+t(" থেকে Gold (Code ফ্রি)"," Gold (free code)")):""),
    ()->{if(!hasTier(themeTier)){goldGate(th[1]+" Theme",th[1]+" theme",themeTier);return;}
     sp().edit().putString("theme",key).apply();showAppearance();});}
  section(l,t("Accent Color","Accent Color"));
  for(int rowI=0;rowI<3;rowI++){LinearLayout r=row();r.setGravity(Gravity.TOP);
   for(int colI=0;colI<3;colI++){final int idx=rowI*3+colI;boolean goldAccent=idx>=GOLD_ACCENT_FROM;
    LinearLayout cell=col();cell.setGravity(Gravity.CENTER_HORIZONTAL);
    cell.setPadding(dp(6),dp(8),dp(6),dp(8));
    boolean sel=idx==Prefs.accent(this)&&hasTier(accentTier(idx));
    cell.setBackground(ripple(bg(sel?blend(CARD2,ACCENT,0.25f):CARD,14,sel?2:1,sel?ACCENT:LINE),
     blend(ACCENT,0x00000000,0.5f)));
    View swatch=new View(this);swatch.setBackground(grad(ACCENTS[idx],shade(ACCENTS[idx],0.75f),999));
    swatch.setLayoutParams(new LinearLayout.LayoutParams(dp(34),dp(34)));cell.addView(swatch);addGap(cell,5);
    TextView nm=tv(bn()?ACCENT_BN[idx]:ACCENT_EN[idx],11.5f,TEXT,true);nm.setGravity(Gravity.CENTER);cell.addView(nm);
    TextView st=tv(sel?t("✅ বাছাই করা","✅ Selected")
     :goldAccent?(hasTier(accentTier(idx))?tierDurationLabel(accentTier(idx))+t(" থেকে খোলা"," unlocked")
       :"🔒 "+tierDurationLabel(accentTier(idx))):"",10.5f,MUTED,true);
    st.setGravity(Gravity.CENTER);cell.addView(st);
    cell.setLayoutParams(new LinearLayout.LayoutParams(0,-2,1f));
    cell.setClickable(true);cell.setContentDescription(bn()?ACCENT_BN[idx]:ACCENT_EN[idx]);
    cell.setOnClickListener(v->{if(!hasTier(accentTier(idx))){goldGate(t("Gold Accent Color","Gold accent color"),"Gold accent color",accentTier(idx));return;}
     sp().edit().putInt("accent",idx).apply();showAppearance();});
    r.addView(cell);
    if(colI<2){View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(7),1));r.addView(g);}}
   LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,-2);rp.setMargins(0,0,0,dp(7));
   r.setLayoutParams(rp);l.addView(r);}
  section(l,t("✨ Animation","✨ Animation"));
  LinearLayout animCard=card();
  switchRow(animCard,t("Premium Animation","Premium animation"),
   t("গেমে Glow, Burst, Pop, Slide ও Entrance Animation। বন্ধ করলে সব Animation থামবে, গেম একই থাকবে","Glow, bursts, pops, slides and entrance animation in games. Turn off to stop all animation; games stay the same"),
   animOn(),v->{sp().edit().putBoolean("animation",v).apply();showAppearance();});
  l.addView(animCard);
  section(l,t("Text Size (লেখার আকার)","Text Size"));
  float[] scales={0.9f,1f,1.15f,1.3f};String[] names={t("ছোট","Small"),t("সাধারণ","Normal"),t("বড়","Large"),t("অনেক বড়","Extra Large")};
  LinearLayout tsRow=row();
  for(int i=0;i<scales.length;i++){final float sc=scales[i];
   boolean sel=Math.abs(sp().getFloat("text_scale",1f)-sc)<0.01;
   Button b=btn((sel?"✅ ":"")+names[i],sel);b.setLayoutParams(weight());b.setMinHeight(dp(44));setTextDp(b,13);
   b.setOnClickListener(v->{sp().edit().putFloat("text_scale",sc).apply();showAppearance();});
   tsRow.addView(b);
   if(i<scales.length-1){View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(6),1));tsRow.addView(g);}}
  l.addView(tsRow);addGap(l,8);
  l.addView(tv(t("Theme/Accent/Text Size বদলালে পুরো App-এ সঙ্গে সঙ্গে দেখা যাবে।","Theme/accent/text size apply to the whole app instantly."),13,MUTED));
  scaffold(l,"settings");}
 SeekBar volumeRow(LinearLayout parent,String title,int value,java.util.function.Consumer<Integer> cb){
  LinearLayout r=row();TextView label=tv(title+"  "+num(value)+"%",14,TEXT,true);
  label.setLayoutParams(new LinearLayout.LayoutParams(dp(150),-2));r.addView(label);
  SeekBar seek=new SeekBar(this);seek.setMax(100);seek.setProgress(value);
  seek.setProgressTintList(ColorStateList.valueOf(ACCENT));
  seek.setThumbTintList(ColorStateList.valueOf(ACCENT));
  seek.setLayoutParams(weight());seek.setContentDescription(title);
  seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
   public void onProgressChanged(SeekBar sb,int prog,boolean fromUser){
    label.setText(title+"  "+num(prog)+"%");if(fromUser)cb.accept(prog);}
   public void onStartTrackingTouch(SeekBar sb){}
   public void onStopTrackingTouch(SeekBar sb){}});
  r.addView(seek);parent.addView(r);addGap(parent,4);return seek;}
 void showSound(){showSound(null);}
 void showSound(String from){
  if(from!=null)soundReturnScreen=from;
  else if(!"sound".equals(screen))soundReturnScreen=screen;
  stopTimers();previewButtons.clear();screen="sound";backTo=()->returnToScreen(soundReturnScreen);
  premiumSoundId("coin.wav");premiumSoundId("win.wav");
  palette();LinearLayout l=col();
  pageTitle(l,t("🔊 Sound ও Vibration","🔊 Sound & Vibration"),
   ()->returnToScreen(soundReturnScreen));
  LinearLayout c=card();
  switchRow(c,"🔊 Sound",t("শুধু গেমের ভেতরে ঘটনা অনুযায়ী শব্দ — গাড়ি Cross করলে Whoosh, Engine-এর শব্দ, Coin, Crash, Snake-এর হিস্‌স, ব্যাঙ/ইঁদুর/ফড়িংয়ের ডাক, খাওয়া/ঘোরা, Tic Tac Toe X/O, জয়/হার/ড্র। App-এর অন্য কোথাও Click-এ কোনো শব্দ হবে না; শুধু এই পেজের ▶ শুনুন বোতামে পরীক্ষামূলক Preview বাজবে","Related event sounds only inside games — overtaking whoosh, engine, coin, crash, snake hiss, frog/mouse/grasshopper calls, eat/turn, Tic Tac Toe X/O, win/lose/draw. Taps elsewhere stay silent; only the ▶ Preview buttons on this page play a test sound"),sp().getBoolean("sound",true),
   v->sp().edit().putBoolean("sound",v).apply());
  switchRow(c,"📳 Vibration",t("গেমে হালকা কাঁপন","Light vibration in games"),sp().getBoolean("vibration",true),
   v->{sp().edit().putBoolean("vibration",v).apply();if(v)vibrate(60);});
  volumeRow(c,t("🔊 Effect Volume","🔊 Effect volume"),effectVolume(),
   v->{sp().edit().putInt("effect_volume",v).apply();applyPreviewVolume();});
  volumeRow(c,t("🎵 Song Volume","🎵 Song volume"),musicVolume(),
   v->{sp().edit().putInt("music_volume",v).apply();applyMusicVolume();applyPreviewVolume();
    if(v>0)startBackgroundSong();else pauseBackgroundSong();});
  l.addView(c);
  section(l,t("🎼 Game Sound বাছুন","🎼 Choose Game Sound"));
  String[][] styles={{"classic",t("Classic (সাধারণ)","Classic"),t("ঘটনা অনুযায়ী আলাদা শব্দ","Different sound per event")},
   {"chime","Chime",t("হালকা ঘণ্টার মতো শব্দ","Light bell-like tone")},
   {"arcade","Arcade",t("পুরোনো Arcade গেমের মতো","Retro arcade style")},
   {"soft","Soft",t("নরম, কম জোরের শব্দ","Soft and gentle")},
   {"alert","Alert",t("ভুলে জোরালো সতর্ক শব্দ","Strong wrong-answer alert")},
   {"custom",t("🎵 আমার Custom Sound","🎵 My Custom Sound"),
    customSoundFile().exists()?t("Gallery/File থেকে বাছা শব্দ Start/জয়ের মুহূর্তে বাজবে; গেমের ঘটনার শব্দ আগের মতোই থাকবে","Your audio plays at start/win moments; in-game event sounds stay related")
     :t("এখনো বাছা হয়নি — নিচে বাছুন","Not chosen yet — pick below")}};
  String curStyle=sp().getString("sound_style","classic");
  for(String[] st:styles){final String key=st[0];
   boolean canPreview=!"custom".equals(key)||customSoundFile().exists();
   soundOptionRow(l,"🎼",st[1],(key.equals(curStyle)?t("✅ বাছাই করা আছে • ","✅ Selected • "):"")+st[2],
    canPreview?"style:"+key:null,canPreview?()->previewSoundStyle(key):null,
    ()->{if("custom".equals(key)&&!customSoundFile().exists()){pickAudio(105);return;}
     sp().edit().putString("sound_style",key).apply();showSound();});}
  LinearLayout customCard=card();
  customCard.addView(tv(t("🎵 Custom Sound (Gallery/File থেকে)","🎵 Custom Sound (from Gallery/File)"),15,TEXT,true));
  customCard.addView(tv(customSoundFile().exists()
   ?t("বাছা আছে ✅ — Start/জয়ের মুহূর্তে এই শব্দ বাজবে।","Chosen ✅ — plays at start/win moments.")
   :t("নিজের পছন্দের ছোট Audio ফাইল বাছুন (সর্বোচ্চ ১০ MB)।","Pick a short audio file you like (max 10 MB)."),12.5f,MUTED));
  addGap(customCard,8);
  LinearLayout cr=row();
  Button pickCustom=btn(t("📁 Audio বাছুন","📁 Choose Audio"),true);pickCustom.setLayoutParams(weight());
  pickCustom.setOnClickListener(v->pickAudio(105));cr.addView(pickCustom);
  if(customSoundFile().exists()){View g2=new View(this);g2.setLayoutParams(new LinearLayout.LayoutParams(dp(7),1));cr.addView(g2);
   Button prevCustom=btn(t("▶ শুনুন","▶ Preview"),false);prevCustom.setLayoutParams(weight());
   prevCustom.setOnClickListener(v->previewSoundStyle("custom"));
   registerPreviewButton("style:custom",prevCustom);cr.addView(prevCustom);
   View g3=new View(this);g3.setLayoutParams(new LinearLayout.LayoutParams(dp(7),1));cr.addView(g3);
   Button delCustom=btn(t("🗑 মুছুন","🗑 Remove"),false);delCustom.setLayoutParams(weight());
   delCustom.setOnClickListener(v->{customSoundFile().delete();
    if("custom".equals(sp().getString("sound_style","")))sp().edit().putString("sound_style","classic").apply();
    toast(t("Custom Sound মুছে ফেলা হয়েছে","Custom sound removed"));showSound();});cr.addView(delCustom);}
  customCard.addView(cr);l.addView(customCard);
  section(l,t("🎶 Background Song (শুধু গেমে বাজবে)","🎶 Background Song (plays only in games)"));
  String curBg=sp().getString("bg_music","off");
  JSONArray tracks=playlistTracks();int curTrack=playlistIndex(tracks);
  String[][] bgModes={{"off",t("বন্ধ (Off)","Off"),t("গেমেও কোনো গান নয়","No music in games either")},
   {"calm",t("🌿 Calm (Built-in)","🌿 Calm (built-in)"),t("শান্ত সুর, App-এর ভেতরেই তৈরি","Calm loop, made inside the app")},
   {"arcade",t("🕹 Arcade (Built-in)","🕹 Arcade (built-in)"),t("মজার Arcade সুর","Fun arcade loop")},
   {"focus",t("🎯 Focus (Built-in)","🎯 Focus (built-in)"),t("গভীর, মনোযোগের সুর","Deep focus loop")},
   {"drive",t("🏎️ Drive (Built-in)","🏎️ Drive (built-in)"),t("Racing-এর জন্য জোরালো Beat ও Bass","Strong beat and bass for racing")},
   {"night",t("🌙 Night Drive (Built-in)","🌙 Night Drive (built-in)"),t("রাতের শান্ত Synth সুর","Calm night synth melody")},
   {"energy",t("⚡ Energy (Built-in)","⚡ Energy (built-in)"),t("দ্রুত, উত্তেজনাপূর্ণ Game সুর","Fast, exciting game music")},
   {"custom",t("🎵 আমার Playlist","🎵 My Playlist"),
    tracks.length()>0?t("Playlist-এ ","")+num(tracks.length())+t("টি গান — গেমে একটার পর একটা বাজবে"," song(s) — they play one after another in games")
     :t("এখনো গান নেই — নিচে একসঙ্গে অনেক গান যোগ করুন","No songs yet — add many songs at once below")}};
  for(String[] bm:bgModes){final String key=bm[0];
   boolean canPreview=!"off".equals(key)&&(!"custom".equals(key)||tracks.length()>0);
   Runnable preview=null;
   if(canPreview&&"custom".equals(key)){JSONObject ct=tracks.optJSONObject(curTrack);
    if(ct!=null){String tid=ct.optString("id",ct.optString("file"));File tf=playlistFile(ct);
     preview=()->previewFile("track:"+tid,tf,musicVolume(),20000);}}
   else if(canPreview)preview=()->previewBackground(key);
   soundOptionRow(l,"🎶",bm[1],(key.equals(curBg)?t("✅ বাছাই করা আছে • গেমে বাজবে • ","✅ Selected • plays in games • "):"")+bm[2],
    preview==null?null:("custom".equals(key)?"track:"+tracks.optJSONObject(curTrack).optString("id",tracks.optJSONObject(curTrack).optString("file")):"bg:"+key),
    preview,
    ()->{if("custom".equals(key)&&playlistTracks().length()==0){pickAudioMultiple();return;}
     sp().edit().putString("bg_music",key).apply();stopBackgroundSong();
     if(!"off".equals(key))startBackgroundSong();
     showSound();});}
  LinearLayout bgCard=card();
  bgCard.addView(tv(t("🎵 আমার Playlist","🎵 My Playlist"),15,TEXT,true));
  long totalDur=0;for(int i=0;i<tracks.length();i++)totalDur+=tracks.optJSONObject(i).optLong("duration");
  bgCard.addView(tv(tracks.length()>0
   ?num(tracks.length())+t("টি গান • মোট "," song(s) • total ")+formatDuration(totalDur)
    +t(" — গেমে একটার পর একটা বাজবে। গানের নামে চাপ দিলে সেটা থেকে শুরু হবে, ▶ শুনুন-এ এই পেজেই Preview শোনা যাবে।",
      " — they play one after another in games. Tap a song to start from it; ▶ Preview plays it right here.")
   :t("একসঙ্গে অনেক গান বেছে Playlist বানান (সর্বোচ্চ ৫০টি, প্রতিটি সর্বোচ্চ ২৫ MB)। গেমে একটার পর একটা বাজবে।",
      "Pick many songs at once to build your playlist (max 50 songs, 25 MB each). They play one after another in games."),12.5f,MUTED));
  addGap(bgCard,8);
  LinearLayout br=row();
  Button pickBg=btn(t("📁 গান যোগ করুন (একসঙ্গে অনেক)","📁 Add Songs (many at once)"),true);
  pickBg.setLayoutParams(weight());pickBg.setOnClickListener(v->pickAudioMultiple());br.addView(pickBg);
  bgCard.addView(br);addGap(bgCard,7);
  LinearLayout optRow=row();
  boolean shuffle=sp().getBoolean("custom_playlist_shuffle",false);
  String repeat=sp().getString("custom_playlist_repeat","all");
  Button shBtn=btn((shuffle?"✅ ":"")+t("🔀 Shuffle","🔀 Shuffle"),shuffle);shBtn.setLayoutParams(weight());
  compactBtn(shBtn,44,12.5f);
  shBtn.setOnClickListener(v->{sp().edit().putBoolean("custom_playlist_shuffle",!shuffle).apply();showSound();});
  optRow.addView(shBtn);addHGap(optRow,7);
  Button repBtn=btn(t("🔁 Repeat: ","🔁 Repeat: ")+("one".equals(repeat)?t("এক গান","One")
   :"off".equals(repeat)?t("বন্ধ","Off"):t("সব গান","All")),!"off".equals(repeat));
  repBtn.setLayoutParams(weight());compactBtn(repBtn,44,12.5f);
  repBtn.setOnClickListener(v->{String next="all".equals(repeat)?"one":"one".equals(repeat)?"off":"all";
   sp().edit().putString("custom_playlist_repeat",next).apply();stopBackgroundSong();showSound();});
  optRow.addView(repBtn);bgCard.addView(optRow);
  for(int i=0;i<tracks.length();i++){final int idx=i;JSONObject tr=tracks.optJSONObject(i);
   if(tr==null)continue;String tid=tr.optString("id",tr.optString("file"));File tf=playlistFile(tr);
   addGap(bgCard,7);
   LinearLayout trRow=row();trRow.setPadding(dp(8),dp(6),dp(8),dp(6));
   trRow.setBackground(bg(idx==curTrack?blend(CARD2,ACCENT,0.22f):CARD2,14,idx==curTrack?2:1,
    idx==curTrack?ACCENT:LINE));
   LinearLayout tt=col();tt.setLayoutParams(weight());
   tt.addView(tv((idx==curTrack?"▶ ":"")+num(idx+1)+". "+tr.optString("name",t("আমার গান","My Song")),13.5f,TEXT,true));
   tt.addView(tv(formatDuration(tr.optLong("duration"))+" • "
    +String.format(Locale.US,"%.1f MB",tr.optLong("size")/1048576.0)
    +(idx==curTrack?t(" • এখনকার গান"," • current song"):""),11.5f,MUTED));
   trRow.addView(tt);
   Button pv=btn(t("▶ শুনুন","▶ Preview"),false);
   pv.setLayoutParams(new LinearLayout.LayoutParams(dp(82),dp(42)));compactBtn(pv,42,12);
   pv.setOnClickListener(v->previewFile("track:"+tid,tf,musicVolume(),20000));
   registerPreviewButton("track:"+tid,pv);trRow.addView(pv);addHGap(trRow,5);
   Button up=btn("↑",false);up.setLayoutParams(new LinearLayout.LayoutParams(dp(38),dp(42)));
   compactBtn(up,42,15);up.setContentDescription(t("উপরে নিন","Move up"));
   up.setEnabled(idx>0);up.setAlpha(idx>0?1f:0.35f);
   up.setOnClickListener(v->{JSONArray a=playlistTracks();if(idx<=0||idx>=a.length())return;
    try{JSONObject cur=a.optJSONObject(playlistIndex(a));JSONObject tmp=a.getJSONObject(idx-1);
     a.put(idx-1,a.getJSONObject(idx));a.put(idx,tmp);savePlaylist(a);
     for(int j=0;j<a.length();j++)if(a.optJSONObject(j)!=null&&cur!=null
      &&a.optJSONObject(j).optString("id").equals(cur.optString("id")))
      sp().edit().putInt("custom_playlist_index",j).apply();
    }catch(Exception ignored){}showSound();});
   trRow.addView(up);addHGap(trRow,5);
   Button down=btn("↓",false);down.setLayoutParams(new LinearLayout.LayoutParams(dp(38),dp(42)));
   compactBtn(down,42,15);down.setContentDescription(t("নিচে নিন","Move down"));
   down.setEnabled(idx<tracks.length()-1);down.setAlpha(idx<tracks.length()-1?1f:0.35f);
   down.setOnClickListener(v->{JSONArray a=playlistTracks();if(idx<0||idx>=a.length()-1)return;
    try{JSONObject cur=a.optJSONObject(playlistIndex(a));JSONObject tmp=a.getJSONObject(idx+1);
     a.put(idx+1,a.getJSONObject(idx));a.put(idx,tmp);savePlaylist(a);
     for(int j=0;j<a.length();j++)if(a.optJSONObject(j)!=null&&cur!=null
      &&a.optJSONObject(j).optString("id").equals(cur.optString("id")))
      sp().edit().putInt("custom_playlist_index",j).apply();
    }catch(Exception ignored){}showSound();});
   trRow.addView(down);addHGap(trRow,5);
   Button del=btn("🗑",false);del.setLayoutParams(new LinearLayout.LayoutParams(dp(42),dp(42)));
   compactBtn(del,42,14);del.setContentDescription(t("গান মুছুন","Remove song"));
   del.setOnClickListener(v->confirm(t("🗑 গান মুছবেন?","🗑 Remove this song?"),
    tr.optString("name",t("আমার গান","My Song")),()->{
     if(("track:"+tid).equals(previewKey))stopPreview();
     JSONArray a=playlistTracks();JSONArray na=new JSONArray();int newIdx=0;
     String curId=null;JSONObject cur=a.optJSONObject(playlistIndex(a));
     if(cur!=null)curId=cur.optString("id");
     for(int j=0;j<a.length();j++){JSONObject o=a.optJSONObject(j);if(o==null)continue;
      if(o.optString("id").equals(tid)){playlistFile(o).delete();continue;}
      if(o.optString("id").equals(curId))newIdx=na.length();na.put(o);}
     savePlaylist(na);stopBackgroundSong();
     sp().edit().putInt("custom_playlist_index",Math.min(newIdx,Math.max(0,na.length()-1))).apply();
     if(na.length()==0&&"custom".equals(sp().getString("bg_music","")))
      sp().edit().putString("bg_music","off").apply();
     toast(t("গান মুছে ফেলা হয়েছে","Song removed"));showSound();}));
   trRow.addView(del);
   trRow.setClickable(true);trRow.setFocusable(true);
   trRow.setContentDescription(tr.optString("name",""));
   trRow.setOnClickListener(v->{sp().edit().putInt("custom_playlist_index",idx)
     .putString("bg_music","custom").apply();stopBackgroundSong();showSound();
    toast(t("🎵 এই গান থেকে Playlist শুরু হবে","🎵 Playlist will start from this song"));});
   bgCard.addView(trRow);}
  if(tracks.length()>0){addGap(bgCard,8);
   Button clear=btn(t("🗑 পুরো Playlist মুছুন","🗑 Clear Whole Playlist"),false);
   clear.setOnClickListener(v->confirm(t("🗑 পুরো Playlist মুছবেন?","🗑 Clear whole playlist?"),
    num(playlistTracks().length())+t("টি গান মুছে যাবে।"," song(s) will be removed."),()->{
     stopPreview();stopBackgroundSong();JSONArray a=playlistTracks();
     for(int j=0;j<a.length();j++){JSONObject o=a.optJSONObject(j);if(o!=null)playlistFile(o).delete();}
     savePlaylist(new JSONArray());
     sp().edit().putInt("custom_playlist_index",0).apply();
     if("custom".equals(sp().getString("bg_music","")))sp().edit().putString("bg_music","off").apply();
     toast(t("Playlist মুছে ফেলা হয়েছে","Playlist cleared"));showSound();}));
   bgCard.addView(clear);}
  l.addView(bgCard);refreshPreviewButtons();
  scaffold(l,"settings");}
 void pickAudio(int req){externalLaunch=true;
  try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);
   i.setType("audio/*");startActivityForResult(i,req);}
  catch(Exception e){externalLaunch=false;toast(t("Audio বাছা খোলা যায়নি","Could not open audio picker"));}}
 void pickAudioMultiple(){externalLaunch=true;
  try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);
   i.setType("audio/*");i.putExtra(Intent.EXTRA_ALLOW_MULTIPLE,true);
   startActivityForResult(i,107);}
  catch(Exception e){externalLaunch=false;toast(t("Audio বাছা খোলা যায়নি","Could not open audio picker"));}}
 void showNotifications(){stopTimers();screen="notifications";backTo=()->showSettings();palette();LinearLayout l=col();
  pageTitle(l,t("🔔 Notification","🔔 Notifications"),()->showSettings());
  boolean granted=Build.VERSION.SDK_INT<33
   ||checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
     ==android.content.pm.PackageManager.PERMISSION_GRANTED;
  LinearLayout c=card();
  switchRow(c,t("Notification চালু রাখুন","Enable notifications"),
   t("নতুন App Update এলে জানানো হবে (প্রতি Version-এ একবার)","New update alerts (once per version)"),
   sp().getBoolean("notifications",true),
   v->{sp().edit().putBoolean("notifications",v).apply();
    if(v&&Build.VERSION.SDK_INT>=33&&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=android.content.pm.PackageManager.PERMISSION_GRANTED)
     requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},201);
    else showNotifications();});
  c.addView(tv(granted?t("✅ ফোনের Notification অনুমতি দেওয়া আছে।","✅ Notification permission granted.")
   :t("⚠️ ফোনের Notification অনুমতি দেওয়া নেই — অনুমতি ছাড়া Update-এর খবর আসবে না।","⚠️ Notification permission not granted — update alerts cannot arrive without it."),
   13,granted?ACCENT:0xFFF87171,true));
  l.addView(c);
  if(!granted){Button perm=btn(t("🔔 Notification অনুমতি দিন","🔔 Allow Notifications"),true);
   perm.setOnClickListener(v->requestPermissions(
    new String[]{android.Manifest.permission.POST_NOTIFICATIONS},201));
   l.addView(perm);addGap(l,8);}
  Button testN=btn(t("▶ Test Notification পাঠান","▶ Send Test Notification"),false);
  testN.setOnClickListener(v->{Prefs.ensureChannels(this);
   boolean sent=Prefs.notify(this,Prefs.CH_UPDATES,7402,
    t("My Gaming App — Test","My Gaming App — Test"),
    t("Notification ঠিকমতো কাজ করছে ✅","Notifications are working ✅"));
   toast(sent?t("Test Notification পাঠানো হয়েছে 🔔","Test notification sent 🔔")
    :t("Notification পাঠানো যায়নি — অনুমতি ও Toggle দেখুন","Could not send — check permission and toggle"));});
  l.addView(testN);addGap(l,8);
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
    if(!setLock(a)){toast(t("Lock বসানো যায়নি — আবার চেষ্টা করুন","Could not set lock — try again"));return;}
    sp().edit().putBoolean("lock_setup_done",true).apply();feedback(true);toast(t("Lock বসানো হয়েছে 🔒","Lock set 🔒"));showSecurity();});
   l.addView(set);
  }else{
   section(l,t("Password বদলান","Change Password"));
   EditText cur=input(t("বর্তমান Password","Current password"),true,false);l.addView(cur);
   EditText n1=input(t("নতুন Password / PIN","New password / PIN"),true,false);l.addView(n1);
   EditText n2=input(t("নতুনটি আবার লিখুন","New password again"),true,false);l.addView(n2);
   Button change=btn(t("Password বদলান","Change Password"),true);
   change.setOnClickListener(v->{long lo=lockoutRemainingMs();if(lo>0){toast(t("অপেক্ষা করুন: ","Please wait: ")+num((lo+999)/1000)+t(" সেকেন্ড"," sec"));return;}
    if(!verifyLock(cur.getText().toString())){noteLockFailure();toast(t("বর্তমান Password ভুল","Current password is wrong"));feedback(false);return;}
    String a=n1.getText().toString();
    if(a.length()<4){toast(t("কমপক্ষে ৪ অক্ষর দিন","Min 4 characters"));return;}
    if(!a.equals(n2.getText().toString())){toast(t("নতুন দুটি Password মিলেনি","New passwords don't match"));return;}
    if(!setLock(a)){toast(t("Password বদলানো যায়নি — আবার চেষ্টা করুন","Could not change password — try again"));return;}
    feedback(true);toast(t("Password বদলানো হয়েছে ✅","Password changed ✅"));showSecurity();});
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
   remove.setOnClickListener(v->{long lo=lockoutRemainingMs();if(lo>0){toast(t("অপেক্ষা করুন: ","Please wait: ")+num((lo+999)/1000)+t(" সেকেন্ড"," sec"));return;}
    if(!verifyLock(cur2.getText().toString())){noteLockFailure();toast(t("বর্তমান Password ভুল","Current password is wrong"));feedback(false);return;}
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
  root.put("profile_photo_present",photo.exists()&&photo.length()<1500000);
  if(photo.exists()&&photo.length()<1500000){byte[] bytes=new byte[(int)photo.length()];
   try(InputStream in=new FileInputStream(photo)){int off=0,n;while(off<bytes.length&&(n=in.read(bytes,off,bytes.length-off))!=-1)off+=n;}
   root.put("profile_photo_base64",Base64.encodeToString(bytes,Base64.NO_WRAP));}
  return root;}
 static final Set<String> BACKUP_BOOL_KEYS=new HashSet<>(Arrays.asList(
  "bn","sound","vibration","notifications","auto_update","intro_done","lock_setup_done",
  "badge_goldquiz","points_split_v1","fruit_points_migration_v1","racing_migration_v1","badge_rewards_v15","notif_perm_asked",
  "animation","racing_played_repair_v1","ttt_alt_default_v25",
  "racing_race_mode","snake_tournament","ttt_tournament","weekly_claimed",
  "snake_wrap","seasonal_skin_auto","event_police","event_robbery","event_robber",
  "event_snake","event_ttt","event_sound","event_vibration","landscape_swap",
  "landscape_racing","landscape_snake","landscape_tictactoe","custom_playlist_migrated","custom_playlist_shuffle",
  "mission_claimed_racing","mission_claimed_snake","mission_claimed_tictactoe"));
 static final Set<String> BACKUP_STRING_KEYS=new HashSet<>(Arrays.asList(
  "theme","username","profile_name","profile_bio","profile_dob","member_id","history","streak_last",
  "hint_day","sound_style","bg_music","rewarded_badges",
  "garage_colors_owned","garage_designs_owned","garage_types_owned","garage_horns_owned","car_plate_name",
  "spin_day","login_claim_day","mission_day","weekly_key","custom_playlist","custom_playlist_repeat"));
 boolean backupBoolKey(String k){return BACKUP_BOOL_KEYS.contains(k)
  ||k.matches("^(garage_sticker|snake_skin|ttt_theme)_[0-9]+$");}
 boolean backupKeyAllowed(String k){
  if(backupBoolKey(k)||BACKUP_STRING_KEYS.contains(k))return true;
  if(k.equals("save_puzzle"))return false;
  if(k.startsWith("hint_day_")||k.startsWith("save_"))return true;
  if(k.matches("^ttt_(wins|losses|draws|hard_wins|2p_games|mode|diff|first|size|theme|weather|best_streak|streak|champion)$"))return true;
  if(k.matches("^(garage_coins|garage_color|garage_design|garage_type|garage_sticker|garage_horn|favourite_vehicle|snake_skin|snake_weather|snake_map|snake_obstacles|snake_coins_total|racing_weather|racing_map|login_day|weekly_games|last_level_seen)$"))return true;
  if(k.matches("^upgrade_(engine|brake|grip)$"))return true;
  if(k.matches("^dm_(racing_overtake|racing_coins|racing_dist|snake_food|snake_score|snake_len|ttt_wins|ttt_games|ttt_beat)$"))return true;
  if(k.equals("custom_playlist_index"))return true;
  if(k.equals("accent")||k.equals("text_scale")||k.equals("auto_lock_min")||k.equals("racing_mode")
   ||k.equals("quiz_question_count")||k.equals("effect_volume")||k.equals("music_volume")
   ||k.equals("snake_speed")||k.equals("racing_control"))return true;
  return k.matches("^(profile_total_points|total_points|points_[a-z]+|played_[a-z]+|best_[a-z0-9_]+|streak|best_streak|hint_used|earn_count_[a-z]+|stat_[a-z0-9_]+|hint_used_[a-z]+)$")
   ||k.matches("^earn_day_[a-z]+$");}
 /** Validate + sanitise everything BEFORE touching current data, so a
     corrupt/tampered backup can never half-wipe the app. */
 void restoreBackup(JSONObject root)throws Exception{
  if(!"MyGamingApp".equals(root.optString("app")))throw new Exception("not mygaming backup");
  if(!getPackageName().equals(root.optString("package",getPackageName())))
   throw new Exception("wrong package");
  JSONObject prefs=root.optJSONObject("prefs");
  if(prefs==null)throw new Exception("no prefs");
  Map<String,Object> clean=new LinkedHashMap<>();
  Iterator<String> keys=prefs.keys();int count=0;
  while(keys.hasNext()){String k=keys.next();if(++count>600)throw new Exception("too many keys");
   if(!backupKeyAllowed(k))continue;
   Object v=prefs.get(k);
   if(backupBoolKey(k)){if(v instanceof Boolean)clean.put(k,v);continue;}
   if(k.equals("accent")){if(v instanceof Number)clean.put(k,Math.max(0,Math.min(ACCENTS.length-1,((Number)v).intValue())));continue;}
   if(k.equals("text_scale")){if(v instanceof Number)clean.put(k,Math.max(0.85f,Math.min(1.35f,((Number)v).floatValue())));continue;}
   if(k.equals("theme")){if(v instanceof String&&Arrays.asList("dark","mid","light","royal","ocean","system").contains(v))clean.put(k,v);continue;}
   if(k.equals("username")){String u=Gold.normalizeUsername(String.valueOf(v));if(Gold.validUsername(u))clean.put(k,u);continue;}
   if(k.equals("auto_lock_min")){if(v instanceof Number&&Arrays.asList(-1,0,1,5,15,30).contains(((Number)v).intValue()))clean.put(k,((Number)v).intValue());continue;}
   if(k.equals("racing_mode")){if(v instanceof Number)clean.put(k,Math.max(0,Math.min(3,((Number)v).intValue())));continue;}
   if(k.matches("^(garage_color|garage_design|garage_type|garage_sticker|garage_horn|favourite_vehicle|snake_skin|snake_weather|snake_map|snake_obstacles|racing_weather|racing_map|ttt_theme|ttt_weather|upgrade_engine|upgrade_brake|upgrade_grip)$")){
    if(v instanceof Number){int max=k.equals("garage_type")||k.equals("favourite_vehicle")?31:
      k.equals("garage_color")?15:k.equals("snake_skin")?11:k.equals("ttt_theme")?9:
      k.equals("garage_sticker")?9:k.equals("garage_design")?7:
      k.startsWith("upgrade_")?5:7;
     clean.put(k,Math.max(0,Math.min(max,((Number)v).intValue())));}continue;}
   if(k.equals("ttt_size")){if(v instanceof Number)clean.put(k,Math.max(3,Math.min(6,((Number)v).intValue())));continue;}
   if(k.equals("quiz_question_count")){if(v instanceof Number&&Arrays.asList(5,10,15,20,30).contains(((Number)v).intValue()))clean.put(k,((Number)v).intValue());continue;}
   if(k.equals("effect_volume")||k.equals("music_volume")){
    if(v instanceof Number)clean.put(k,Math.max(0,Math.min(100,((Number)v).intValue())));continue;}
   if(k.equals("sound_style")){if(v instanceof String&&Arrays.asList("classic","chime","arcade","soft","alert","custom").contains(v))clean.put(k,v);continue;}
   if(k.equals("bg_music")){if(v instanceof String&&Arrays.asList("off","calm","arcade","focus","drive","night","energy","custom").contains(v))clean.put(k,v);continue;}
   if(BACKUP_STRING_KEYS.contains(k)||k.startsWith("earn_day_")||k.startsWith("hint_day_")
     ||k.startsWith("save_")){
    if(v instanceof String&&((String)v).length()<=20000){
     String sv=(String)v;
     if(k.equals("profile_name")&&sv.length()>60)sv=sv.substring(0,60);
     if(k.equals("profile_bio")&&sv.length()>200)sv=sv.substring(0,200);
     if(k.equals("member_id")&&sv.length()>40)sv=sv.substring(0,40);
     clean.put(k,sv);}continue;}
   if(v instanceof Number){double d=((Number)v).doubleValue();
    if(Double.isNaN(d)||Double.isInfinite(d))continue;
    clean.put(k,(int)Math.max(0,Math.min(100000000,d)));}}
  if(clean.isEmpty())throw new Exception("empty backup");
  clean.remove("intro_done");clean.remove("lock_setup_done");
  // Custom audio files are not inside the backup: don't point at missing files.
  if("custom".equals(clean.get("sound_style"))&&!customSoundFile().exists())clean.put("sound_style","classic");
  if("custom".equals(clean.get("bg_music"))&&playlistTracks().length()==0)clean.put("bg_music","off");
  // Decode photo fully first; write to temp, swap only after prefs commit.
  File photoTmp=null;String b64=root.optString("profile_photo_base64","");
  if(!b64.isEmpty()){
   if(b64.length()>3000000)throw new Exception("photo too large");
   byte[] bytes=Base64.decode(b64,Base64.NO_WRAP);
   Bitmap bm=BitmapFactory.decodeByteArray(bytes,0,bytes.length);
   if(bm==null)throw new Exception("bad photo");
   float scale=Math.min(1f,512f/Math.max(bm.getWidth(),bm.getHeight()));
   Bitmap small=Bitmap.createScaledBitmap(bm,Math.max(1,(int)(bm.getWidth()*scale)),
    Math.max(1,(int)(bm.getHeight()*scale)),true);
   photoTmp=new File(getFilesDir(),"profile_restore.tmp");
   try(OutputStream out=new FileOutputStream(photoTmp)){
    if(!small.compress(Bitmap.CompressFormat.JPEG,88,out))throw new Exception("photo write");}}
  Map<String,Object> keep=new HashMap<>();
  for(Map.Entry<String,?> e:sp().getAll().entrySet()){String k=e.getKey();
   if(k.startsWith("lock_")||k.startsWith("lockout_")||k.startsWith("gold_")
    ||k.startsWith("pending_")||k.equals("notified_version")||k.equals("intro_done")
    ||k.equals("lock_setup_done")||k.equals("last_active")||k.equals("update_snooze_until")
    ||k.equals("update_snooze_version")
    ||k.equals("backup_folder_uri")||k.equals("last_auto_backup"))keep.put(k,e.getValue());}
  SharedPreferences.Editor ed=sp().edit();ed.clear();
  for(Map<String,Object> src:Arrays.asList(keep,clean))
   for(Map.Entry<String,Object> e:src.entrySet()){Object v=e.getValue();
    if(v instanceof String)ed.putString(e.getKey(),(String)v);
    else if(v instanceof Boolean)ed.putBoolean(e.getKey(),(Boolean)v);
    else if(v instanceof Integer)ed.putInt(e.getKey(),(Integer)v);
    else if(v instanceof Long)ed.putLong(e.getKey(),(Long)v);
    else if(v instanceof Float)ed.putFloat(e.getKey(),(Float)v);}
  if(!ed.commit()){if(photoTmp!=null)photoTmp.delete();throw new Exception("commit failed");}
  if(photoTmp!=null){File dest=new File(getFilesDir(),"profile.jpg");
   File old=new File(getFilesDir(),"profile_old.tmp");
   if(dest.exists())dest.renameTo(old);
   if(photoTmp.renameTo(dest)){old.delete();}
   else{try{copyFile(photoTmp,dest);photoTmp.delete();old.delete();}
    catch(Exception e){if(old.exists()){dest.delete();old.renameTo(dest);}}}
   cachedProfile=null;}
  else if(root.has("profile_photo_present")&&!root.optBoolean("profile_photo_present",true)){
   new File(getFilesDir(),"profile.jpg").delete();
   new File(getFilesDir(),"profile_pending.jpg").delete();pendingPhoto=false;cachedProfile=null;}
  // old backups without the flag: keep the current photo, never delete silently
  Prefs.scheduleUpdate(this,true);
  stopBackgroundSong();if(unlocked)startBackgroundSong();}
 void showBackup(){stopTimers();screen="backup";backTo=()->showSettings();palette();LinearLayout l=col();
  pageTitle(l,t("💾 Backup ও Restore","💾 Backup & Restore"),()->showSettings());
  l.addView(tv(t("Score, Level, Badge, Profile ও Settings Backup হয়। Password/Gold Code ও Custom Audio/গানের ফাইল Backup-এ যায় না (নিরাপত্তা ও Size-এর জন্য)। ⚠️ Backup ফাইলটি Encrypted নয় — নিরাপদ জায়গায় রাখুন, অপরিচিত কাউকে দেবেন না।",
   "Scores, level, badges, profile & settings are backed up. Password/Gold code and custom audio/song files are not included. ⚠️ The backup file is not encrypted — keep it somewhere safe."),13,MUTED));addGap(l,10);
  section(l,t("Manual Backup","Manual Backup"));
  menuRow(l,"📤",t("Backup Export করুন (JSON)","Export Backup (JSON)"),t("ফাইলটি নিজের পছন্দের জায়গায় Save করুন","Save the file anywhere you like"),()->{
   try{Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");
    i.putExtra(Intent.EXTRA_TITLE,"MyGamingApp-backup.json");externalLaunch=true;startActivityForResult(i,102);}
   catch(Exception e){toast(t("Export খোলা যায়নি","Could not open export"));}});
  menuRow(l,"📥",t("Backup Import / Restore করুন","Import / Restore Backup"),t("আগের Backup JSON ফাইল বাছুন","Choose a previous backup JSON"),()->{
   try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("*/*");externalLaunch=true;
    startActivityForResult(i,103);}catch(Exception e){toast(t("Import খোলা যায়নি","Could not open import"));}});
  section(l,t("☁️ Google Drive Backup","☁️ Google Drive Backup"));
  {LinearLayout dc=card();
   dc.addView(tv(t("Uninstall/Reinstall-এর পরেও তথ্য ফিরে পেতে: একবার Google Drive-এর একটি Folder বেছে দিন (Android-এর Folder Picker থেকে Drive বাছুন)। App-এর ভেতরে Google Password/Login লাগবে না। Manual Backup/Restore সবার জন্য। Premium/Gold হলে Points, Coin, Profile, Badge, Settings, Garage ও Progress নিজে থেকে ওই Folder-এ Auto Backup হবে; Normal-এ Backup Now/Refresh চাপতে হবে। নতুন করে Install করে একই Folder বেছে Restore চাপলেই তথ্য ফিরে আসবে।",
    "To get your data back after uninstall/reinstall: choose a Google Drive folder once (pick Drive in Android's folder picker). No Google password/login inside the app. Manual backup/restore is for everyone. Premium/Gold auto-backs-up points, coins, profile, badges, settings, garage and progress to that folder; Normal taps Backup Now/Refresh. After reinstalling, choose the same folder and tap Restore."),
    13.5f,TEXT));
   String df=sp().getString("backup_folder_uri","");
   TextView dst=tv(df.isEmpty()?t("এখনো Drive Folder বাছা হয়নি।","No Drive folder chosen yet.")
    :t("Drive Folder বাছা আছে ✅  শেষ Backup: ","Drive folder chosen ✅  Last backup: ")
     +Prefs.timeLabel(this,sp().getLong("last_auto_backup",0)),13,ACCENT,true);
   dst.setSingleLine(false);dc.addView(dst);addGap(dc,8);
   Button choose=btn(t("☁️ Google Drive Folder বাছুন","☁️ Choose Google Drive Folder"),true);
   choose.setOnClickListener(v->pickBackupFolder());dc.addView(choose);addGap(dc,8);
   Button now=btn(t("⬆️ এখনই Backup করুন (Backup Now)","⬆️ Backup Now"),false);
   now.setOnClickListener(v->{if(sp().getString("backup_folder_uri","").isEmpty()){
     pickBackupFolder();return;}
    now.setEnabled(false);
    new Thread(()->{boolean ok=writeAutoBackup();runOnUiThread(()->{
     if(isFinishing()||isDestroyed())return;
     toast(ok?t("Drive-এ Backup হয়ে গেছে ✅","Backed up to Drive ✅")
      :t("Backup করা যায়নি — Folder আবার বাছুন","Backup failed — choose folder again"));
     showBackup();});}).start();});
   dc.addView(now);addGap(dc,8);
   Button restore=btn(t("⬇️ Drive থেকে Restore করুন","⬇️ Restore from Drive"),false);
   restore.setOnClickListener(v->restoreFromBackupFolder());dc.addView(restore);
   l.addView(dc);}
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
    if(isFinishing()||isDestroyed())return;
    if(ok){feedback(true);toast(t("Backup হয়ে গেছে ✅","Backup saved ✅"));showBackup();}
    else{refresh.setEnabled(true);toast(t("Backup করা যায়নি — Folder আবার বাছুন","Backup failed — choose folder again"));}});}).start();});
  c.addView(refresh);addGap(c,8);
  Button change=btn(t("📁 Change Folder","📁 Change Folder"),false);
  change.setOnClickListener(v->pickBackupFolder());c.addView(change);
  l.addView(c);
  scaffold(l,"settings");}
 void restoreFromBackupFolder(){
  String uriStr=sp().getString("backup_folder_uri","");
  if(uriStr.isEmpty()){toast(t("আগে Google Drive Folder বাছুন",
   "Choose your Google Drive folder first"));pickBackupFolder();return;}
  new Thread(()->{JSONObject root=null;String err=null;
   try{Uri tree=Uri.parse(uriStr);
    String docId=DocumentsContract.getTreeDocumentId(tree);
    Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(tree,docId);
    String fileId=null;
    try(Cursor cur=getContentResolver().query(children,
      new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID,
       DocumentsContract.Document.COLUMN_DISPLAY_NAME},null,null,null)){
     if(cur!=null)while(cur.moveToNext())
      if("MyGamingApp-backup.json".equals(cur.getString(1)))fileId=cur.getString(0);}
    if(fileId==null)throw new Exception("no backup file");
    Uri fileUri=DocumentsContract.buildDocumentUriUsingTree(tree,fileId);
    StringBuilder sb=new StringBuilder();
    try(BufferedReader br=new BufferedReader(new InputStreamReader(
      getContentResolver().openInputStream(fileUri),"UTF-8"))){
     char[] buf=new char[8192];int n;
     while((n=br.read(buf))!=-1){sb.append(buf,0,n);
      if(sb.length()>6000000)throw new Exception("too big");}}
    root=new JSONObject(sb.toString());
    if(!"MyGamingApp".equals(root.optString("app"))
     ||root.optJSONObject("prefs")==null)throw new Exception("bad backup");
   }catch(Exception e){err=e.getMessage();}
   final JSONObject fRoot=root;
   runOnUiThread(()->{if(isFinishing()||isDestroyed())return;
    if(fRoot==null){alert(t("Restore হয়নি","Restore failed"),
     t("Drive Folder-এ সঠিক Backup পাওয়া যায়নি। বর্তমান Data অপরিবর্তিত আছে।",
      "No valid backup found in the Drive folder. Your current data is unchanged."));
     return;}
    confirm(t("Drive থেকে Restore করবেন?","Restore from Drive?"),
     t("বর্তমান Score/Profile/Settings Drive Backup-এর Data দিয়ে বদলে যাবে। Password ও Gold Membership থাকবে।",
      "Current scores/profile/settings will be replaced by the Drive backup. Password and Gold stay."),
     ()->{try{restoreBackup(fRoot);feedback(true);
       toast(t("Drive থেকে Restore হয়ে গেছে ✅","Restored from Drive ✅"));
       palette();showSettings();}
      catch(Exception e){alert(t("Restore হয়নি","Restore failed"),
       t("Backup ফাইলটি নষ্ট। বর্তমান Data অপরিবর্তিত রাখা হয়েছে।",
        "Backup file is corrupt. Your current data was kept unchanged."));}});});
  }).start();}
 void pickBackupFolder(){externalLaunch=true;try{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
  i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_WRITE_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
  startActivityForResult(i,104);}catch(Exception e){externalLaunch=false;toast(t("Folder বাছা যায়নি","Could not choose folder"));}}
 synchronized boolean writeAutoBackup(){String uriStr=sp().getString("backup_folder_uri","");
  if(uriStr.isEmpty())return false;
  try{Uri tree=Uri.parse(uriStr);String docId=DocumentsContract.getTreeDocumentId(tree);
   Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(tree,docId);
   String finalId=null,tmpId=null;
   try(Cursor cur=getContentResolver().query(children,
     new String[]{DocumentsContract.Document.COLUMN_DOCUMENT_ID,
      DocumentsContract.Document.COLUMN_DISPLAY_NAME},null,null,null)){
    if(cur!=null)while(cur.moveToNext()){
     if("MyGamingApp-backup.json".equals(cur.getString(1)))finalId=cur.getString(0);
     if("MyGamingApp-backup.tmp.json".equals(cur.getString(1)))tmpId=cur.getString(0);}}
   byte[] bytes=backupJson().toString(2).getBytes("UTF-8");
   // 1) Write the full backup to a temp file and read it back to verify.
   Uri tmpUri=tmpId!=null?DocumentsContract.buildDocumentUriUsingTree(tree,tmpId)
    :DocumentsContract.createDocument(getContentResolver(),
      DocumentsContract.buildDocumentUriUsingTree(tree,docId),
      "application/json","MyGamingApp-backup.tmp.json");
   if(tmpUri==null)return false;
   try(OutputStream out=getContentResolver().openOutputStream(tmpUri,"wt")){
    if(out==null)return false;out.write(bytes);out.flush();}
   long readBack=0;try(InputStream in=getContentResolver().openInputStream(tmpUri)){
    byte[] buf=new byte[8192];int n;while(in!=null&&(n=in.read(buf))!=-1)readBack+=n;}
   if(readBack!=bytes.length)return false;
   // 2) Swap temp -> final (rename where the provider allows it).
   boolean swapped=false;Uri bakUri=null;
   try{
    if(finalId!=null)bakUri=DocumentsContract.renameDocument(getContentResolver(),
     DocumentsContract.buildDocumentUriUsingTree(tree,finalId),
     "MyGamingApp-backup.bak.json");
    Uri renamed=DocumentsContract.renameDocument(getContentResolver(),tmpUri,
     "MyGamingApp-backup.json");
    swapped=renamed!=null;
    if(swapped&&bakUri!=null)try{DocumentsContract.deleteDocument(
     getContentResolver(),bakUri);}catch(Exception ignored){}
   }catch(Exception ignored){}
   if(!swapped){
    // Fallback: write verified bytes to a NEW final file (never a
    // deleted doc id), then remove temp + .bak. The old backup in
    // .bak survives until the new final is fully written.
    Uri finalUri=DocumentsContract.createDocument(getContentResolver(),
      DocumentsContract.buildDocumentUriUsingTree(tree,docId),
      "application/json","MyGamingApp-backup.json");
    if(finalUri==null)return false;
    try(OutputStream out=getContentResolver().openOutputStream(finalUri,"wt")){
     if(out==null)return false;out.write(bytes);out.flush();}
    try{DocumentsContract.deleteDocument(getContentResolver(),tmpUri);}catch(Exception ignored){}
    if(bakUri!=null)try{DocumentsContract.deleteDocument(
     getContentResolver(),bakUri);}catch(Exception ignored){}}
   sp().edit().putLong("last_auto_backup",System.currentTimeMillis()).apply();return true;
  }catch(Exception e){return false;}}
 void maybeAutoBackup(){if(isGold()&&!sp().getString("backup_folder_uri","").isEmpty())
  new Thread(()->writeAutoBackup()).start();}
 // ---------- update ----------
 Runnable homeUpdateRecheck=()->{if("home".equals(screen))maybeUpdatePopup();};
 Runnable updateTick=new Runnable(){public void run(){
  backgroundUpdateCheck(true);
  if(activityResumed)handler.postDelayed(this,15*60000L);}};
 /** Entering/resuming the app checks at once (user rule): if a new
     update is available the popup appears immediately with the
     numbered changelog. Only a 45-second throttle stops repeated
     foreground/background flips from hammering GitHub (rate limit);
     the 15-minute alarm + updateTick cover periodic checks. */
 void backgroundUpdateCheck(){backgroundUpdateCheck(false);}
 void backgroundUpdateCheck(boolean force){if(!Prefs.autoUpdate(this))return;
  long last=sp().getLong("last_update_attempt",0);
  // force (resume / 15-min tick) checks at once, keeping only a 5s
  // anti-hammer guard; ordinary entry checks keep the 45s throttle.
  long wait=force?5000L:45000L;
  if(System.currentTimeMillis()-last>wait)
   UpdateChecker.check(this,false,(status,msg)->runOnUiThread(()->maybeUpdatePopup()));}
 void maybeUpdatePopup(){maybeUpdatePopup(false);}
 void maybeUpdatePopup(boolean manual){
  // Auto check off: a stored pending update must not auto-popup;
  // it stays on the Update page and a manual check still shows it.
  if(!manual&&!Prefs.autoUpdate(this))return;
  if(!unlocked||!activityResumed||updatePopupShown||dialogShowing)return;
  if(splashShowing||"lock".equals(screen)||"intro".equals(screen)||"locksetup".equals(screen))return;
  if(isGameScreen()||screen.startsWith("setup_"))return; // never cover a game; shows on Home
  String pending=UpdateChecker.pendingVersion(this);if(pending.isEmpty())return;
  // No snooze: Cancel closes for now, popup returns next open/resume.
  sp().edit().remove("update_snooze_version").remove("update_snooze_until").apply();
  updatePopupShown=true;showUpdatePopup(pending);}
 void showUpdatePopup(String version){
  // Set for EVERY caller (incl. manual Update-page button): the
  // dialog-dismiss recheck must never re-show it right after Cancel.
  updatePopupShown=true;
  palette();
  LinearLayout box=col();box.setPadding(dp(20),dp(18),dp(20),dp(18));box.setBackground(premiumCardBg());box.setElevation(dp(18));
  box.addView(tv("⬆️ My Gaming App v"+version,18,TEXT,true));
  box.addView(tv("What Is New In This Version",16,ACCENT,true));addGap(box,8);
  List<String> items=UpdateChecker.changelogItems(this);
  LinearLayout listBox=col();
  if(items.isEmpty())listBox.addView(tv(t("১. নতুন Update এসেছে — আরও ভালো অভিজ্ঞতার জন্য Update করুন।","1. A new update is here — update for a better experience."),14,TEXT));
  else for(int i=0;i<items.size();i++){TextView item=tv(num(i+1)+". "+items.get(i),14,TEXT);
   item.setSingleLine(false);listBox.addView(item);addGap(listBox,4);}
  ScrollView listScroll=new ScrollView(this);listScroll.addView(listBox);
  listScroll.setLayoutParams(new LinearLayout.LayoutParams(-1,Math.min(dp(Math.min(240,56+Math.max(1,items.size())*38)),(int)(getResources().getDisplayMetrics().heightPixels*0.34f))));
  box.addView(listScroll);addGap(box,12);
  LinearLayout r=row();Button later=btn(t("✕ Cancel","✕ Cancel"),false);later.setLayoutParams(weight());
  Button update=btn(t("⬆️ Update করুন","⬆️ Update"),true);update.setLayoutParams(weight());
  r.addView(later);View g=new View(this);g.setLayoutParams(new LinearLayout.LayoutParams(dp(10),1));r.addView(g);r.addView(update);
  box.addView(r);
  Dialog d=new Dialog(this,dlgTheme());d.setContentView(box);
  d.setCancelable(true);d.setCanceledOnTouchOutside(true);
  if(d.getWindow()!=null){d.getWindow().setGravity(Gravity.BOTTOM);
   d.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
   d.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));}
  // Cancel: close only — shows again on next app open/resume.
  later.setOnClickListener(v->d.dismiss());
  d.setOnCancelListener(dlg->{});
  update.setOnClickListener(v->{d.dismiss();downloadUpdate();});
  registerDialog(d);d.show();if(d.getWindow()!=null)silenceClickSounds(d.getWindow().getDecorView());}
 void downloadUpdate(){
  ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(100);
  LinearLayout box=col();
  TextView status=tv(t("Download হচ্ছে… ০%","Downloading… 0%"),15,TEXT);box.addView(status);addGap(box,10);box.addView(pb);
  Dialog d=premiumDialog(t("⬆️ Update Download","⬆️ Downloading Update"),null,box,
   new String[]{t("✕ বাতিল (Cancel)","✕ Cancel")},new int[]{2},
   new Runnable[]{()->UpdateChecker.cancelDownload()},false);
  UpdateChecker.download(this,new UpdateChecker.DownloadCb(){
   public void onProgress(int pct){runOnUiThread(()->{pb.setProgress(pct);status.setText(t("Download হচ্ছে… ","Downloading… ")+num(pct)+"%");});}
   public void onDone(File apk,String error){runOnUiThread(()->{
    if(isFinishing()||isDestroyed())return;
    try{d.dismiss();}catch(Exception ignored){}
    if(error!=null){
     if(error.contains("বাতিল")||error.toLowerCase().contains("cancel"))
      toast(t("Download বাতিল হয়েছে","Download cancelled"));
     else alert(t("Update হয়নি","Update failed"),error);return;}
    externalLaunch=true;
    int installResult=apk==null?2:UpdateChecker.install(MainActivity.this,apk);
    if(installResult==1)
     alert(t("Install Permission লাগবে","Install permission needed"),
      t("Settings থেকে এই App-কে Install করার অনুমতি দিন, তারপর আবার Update চাপুন।","Allow this app to install updates in Settings, then tap Update again."));
    else if(installResult!=0)
     alert(t("Install শুরু করা যায়নি","Could Not Start Install"),
      t("Install File তৈরি করা যায়নি — ফোনে কিছু জায়গা খালি করে আবার Update চাপুন।","The install file could not be prepared — free some storage and tap Update again."));});}});}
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
   Prefs.autoUpdate(this),v->{sp().edit().putBoolean("auto_update",v).apply();
    if(!v)Prefs.cancelNotification(this,7401);
    Prefs.scheduleUpdate(this,true);showUpdate();});
  if(Prefs.autoUpdate(this)&&Build.VERSION.SDK_INT>=33
   &&checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
     !=android.content.pm.PackageManager.PERMISSION_GRANTED){
   c.addView(tv(t("⚠️ Notification অনুমতি নেই — Background-এ Update এলে খবর পাবেন না।","⚠️ No notification permission — background update alerts won't arrive."),13,0xFFF87171,true));
   Button perm=btn(t("🔔 Notification অনুমতি দিন","🔔 Allow Notifications"),false);
   perm.setOnClickListener(v->requestPermissions(
    new String[]{android.Manifest.permission.POST_NOTIFICATIONS},201));
   addGap(c,6);c.addView(perm);}
  l.addView(c);
  if(!pending.isEmpty()){Button up=btn(t("⬆️ এখনই Update করুন (v","⬆️ Update Now (v")+pending+")",true);
   up.setOnClickListener(v->showUpdatePopup(pending));l.addView(up);addGap(l,10);}
  Button check=btn(t("🔍 এখনই Check করুন","🔍 Check Now"),pending.isEmpty());
  check.setOnClickListener(v->{check.setEnabled(false);check.setText(t("Check হচ্ছে…","Checking…"));
   UpdateChecker.check(this,true,(status,msg)->runOnUiThread(()->{
    if(isFinishing()||isDestroyed())return;
    if("update".equals(status)){updatePopupShown=false;showUpdate();maybeUpdatePopup(true);}
    else{alert(status.equals("latest")?t("✅ সর্বশেষ Version","✅ Latest Version"):t("⚠️ Check করা যায়নি","⚠️ Could Not Check"),msg);showUpdate();}}));});
  l.addView(check);addGap(l,10);
  l.addView(tv(t("Update App-এর ভেতরেই Download হয় (GitHub-এ যেতে হয় না)। Install-এর আগে Package, Version, Signature ও Size যাচাই করা হয়।",
   "Updates download inside the app. Package, version, signature and size are verified before install."),13,MUTED));
  scaffold(l,"settings");}
 // ---------- info pages ----------
 void showFeatures(){stopTimers();screen="features";backTo=()->showSettings();palette();LinearLayout l=col();
  pageTitle(l,t("✨ সব Feature","✨ All Features"),()->showSettings());
  LinearLayout sum=card();
  sum.addView(tv(t("📌 সহজ কথায়","📌 In short"),15,TEXT,true));addGap(sum,6);
  sum.addView(tv(t("🆓 Normal/Free-তে সব গেমই আছে — Fuel System, Bangladesh Bank Truck, Points, Badge সবই, সঙ্গে প্রতি খেলায় ১টি Life আর দিনে ৩টি করে Hint।",
   "🆓 Normal/Free includes every game — fuel system, Bangladesh Bank Truck, points and badges, plus 1 Life per game and 3 hints a day."),13.5f,MUTED));addGap(sum,6);
  sum.addView(tv(t("👑 Premium/Gold-এ Normal-এর সবকিছুর ওপর বাড়তি — Unlimited Life, Unlimited Hint, Extreme Mode, বিশেষ Theme আর Gold Badge।",
   "👑 Premium/Gold adds on top of everything in Normal — Unlimited Life, unlimited hints, Extreme modes, special themes and Gold badges."),13.5f,MUTED));addGap(sum,6);
  sum.addView(tv(t("Gold Code সম্পূর্ণ ফ্রি — কোনো টাকা লাগবে না, Admin-এর কোনো লাভ নেই। নিচে Category অনুযায়ী সব Feature সাজিয়ে দেওয়া হলো।",
   "The Gold code is completely free — no money, admin makes no profit. Every feature is organised by category below."),13.5f,ACCENT,true));
  l.addView(sum);
  LinearLayout v9=card();v9.addView(tv(t("🌟 Game Hub","🌟 Game Hub"),15,TEXT,true));
  v9.addView(tv(t("🧠 Memory Match • 🗺️ Career Map • 📚 Collection Book • 🏅 Achievement Wall • 🎁 Lucky Box • 🚗 Showroom/Repair",
   "🧠 Memory Match • 🗺️ Career map • 📚 Collection book • 🏅 Achievement wall • 🎁 Lucky box • 🚗 Showroom/repair"),13,MUTED));
  l.addView(v9);
  l.addView(featureComparison(false));addGap(l,12);
  menuRow(l,"👑",t("Gold Member পেজ দেখুন","See the Gold Member Page"),
   isGold()?goldStatusLine()
    :t("Code সম্পূর্ণ ফ্রি — মেয়াদ ১/৩/৬ মাস, ১ বছর বা Lifetime, মেয়াদ বাড়লে Feature বাড়ে","Code completely free — 1/3/6 months, 1 year or Lifetime; longer unlocks more"),()->showGold());
  scaffold(l,"settings");}
 void showPrivacy(){stopTimers();screen="privacy";backTo=()->showSettings();palette();LinearLayout l=col();
  pageTitle(l,t("🛡️ Privacy Policy","🛡️ Privacy Policy"),()->showSettings());
  LinearLayout c=card();
  c.addView(tv(t("My Gaming App — Privacy Policy\n\n• সব গেম Offline-ই খেলা যায়। Score, Level, Badge, Profile ও Settings শুধু আপনার ফোনেই থাকে।\n• Internet ব্যবহার হয় শুধু App Update Check/Download (GitHub Releases)-এর জন্য, আর Developer Info-তে অন্য App-এর Open Now চাপলে সেই App-এর GitHub Download Link খুলতে।\n• কোনো Ads নেই, কোনো Tracking নেই, আপনার Data কোথাও পাঠানো হয় না।\n• Password/PIN শুধু Salted Hash (PBKDF2) হিসেবে থাকে; আসল Password Save হয় না।\n• Gold Code Backup-এ যায় না। Gold-এর জন্য Username শুধু আপনার পাঠানো Email-এই থাকে।\n• Backup ফাইল আপনি যেখানে Save করবেন, সেখানেই থাকবে — তার দায়িত্ব আপনার।\n• App মুছে ফেললে (Uninstall/Clear Data) ফোনের Data মুছে যাবে, তাই Backup রেখে দিন।\n\nযোগাযোগ: whyitworks.science@gmail.com",
   "My Gaming App — Privacy Policy\n\n• All games play fully offline. Scores, level, badges, profile and settings stay only on your phone.\n• Internet is used only for app update check/download (GitHub Releases), and to open another app’s GitHub download link when you tap Open Now in Developer Info.\n• No ads, no tracking, your data is never sent anywhere.\n• Password/PIN stored only as salted PBKDF2 hash.\n• Gold code is never in backups. Your Gold username lives only in the email you send.\n• Backup files stay wherever you save them.\n• Uninstall/clear data deletes on-device data — keep a backup.\n\nContact: whyitworks.science@gmail.com"),14,TEXT));
  l.addView(c);scaffold(l,"settings");}
 int versionCode(){try{return getPackageManager().getPackageInfo(getPackageName(),0).versionCode;}catch(Exception e){return 0;}}
 // ---------- Developer Info: my other apps (v7.4) ----------
 // Screenshot-style dark-green cards in every theme: rounded logo,
 // white name, teal English line and a green Open Now button. This
 // app itself is not promoted here. Buttons always use GitHub's
 // releases/latest/download URL, so they keep opening the newest APK.
 void openOtherApp(String name,String url){
  externalLaunch=true;
  try{Intent i=new Intent(Intent.ACTION_VIEW,Uri.parse(url));
   startActivity(i);}
  catch(Exception e){externalLaunch=false;
   toast(t("⚠️ "+name+"-এর Download Link খোলা যায়নি",
    "⚠️ Could not open the "+name+" download link"));}}
 void addOtherApps(LinearLayout l){
  TextView title=tv(t("📱 আমার অন্য App","📱 My Other Apps"),18,TEXT,true);
  title.setPadding(dp(2),dp(6),dp(2),dp(2));l.addView(title);
  TextView sub=tv(t("Open Now চাপলেই GitHub থেকে সর্বশেষ Version Download হবে।",
   "Tap Open Now to download the latest version from GitHub."),13,MUTED);
  sub.setPadding(dp(2),0,dp(2),dp(10));l.addView(sub);
  String[][] apps={
   {"01","My Strength Builder","You are stronger than the urge.",
    "https://github.com/Mashrafe0274/my-strength-builder-updates/releases/latest/download/My-Strength-Builder.apk"},
   {"02","My Step Counter","Walk daily, stay healthy.",
    "https://github.com/Mashrafe0274/MyStepCounter/releases/latest/download/MyStepCounter.apk"},
   {"03","My Expense","Track easily, spend wisely.",
    "https://github.com/Mashrafe0274/MyExpense/releases/latest/download/MyExpense.apk"},
   {"04","My Social Tracker","All your social followers in one place.",
    "https://github.com/Mashrafe0274/MySocialTracker/releases/latest/download/MySocialTracker.apk"},
   {"06","My GK Master","Grow knowledge, be a Master.",
    "https://github.com/Mashrafe0274/MyGKMaster/releases/latest/download/MyGKMaster.apk"},
   {"07","My Weather App","Weather, alerts and disasters.",
    "https://github.com/Mashrafe0274/MyWeatherApp/releases/latest/download/MyWeatherApp.apk"},
   {"08","My Calculator Pro","Fast, exact, professional.",
    "https://github.com/Mashrafe0274/MyCalculatorPro/releases/latest/download/MyCalculatorPro.apk"},
   {"09","My Theme","Dark wallpapers, themes and fonts.",
    "https://github.com/Mashrafe0274/MyTheme/releases/latest/download/MyTheme.apk"}};
  int[] logos={R.drawable.promo_strength_builder,R.drawable.promo_step_counter,
   R.drawable.promo_expense,R.drawable.promo_social_tracker,R.drawable.promo_gk_master,
   R.drawable.promo_weather_app,R.drawable.promo_calculator_pro,R.drawable.promo_theme};
  for(int i=0;i<apps.length;i++){
   final String appName=apps[i][1],appUrl=apps[i][3];
   LinearLayout c=col();c.setGravity(Gravity.CENTER_HORIZONTAL);
   c.setBackground(modernGrad(0xFF07301E,0xFF02140C,22,1,0xFF1E7A55));
   c.setElevation(dp(6));c.setPadding(dp(18),dp(16),dp(18),dp(18));
   LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);
   cp.setMargins(0,0,0,dp(12));c.setLayoutParams(cp);
   c.setClickable(true);c.setFocusable(true);c.setSoundEffectsEnabled(false);
   c.setContentDescription(appName+" — Open Now");
   c.setOnClickListener(v->openOtherApp(appName,appUrl));
   LinearLayout top=row();top.setGravity(Gravity.CENTER_VERTICAL);
   TextView serial=tv(String.valueOf(Integer.parseInt(apps[i][0])),10,0xFF1A1405,true);serial.setGravity(Gravity.CENTER);
   serial.setBackground(bg(0xFFD4AF37,999,0,0));serial.setLayoutParams(new LinearLayout.LayoutParams(dp(20),dp(20)));
   top.addView(serial);
   View spacer=new View(this);spacer.setLayoutParams(weight());top.addView(spacer);
   c.addView(top);addGap(c,8);
   ImageView logo=new ImageView(this);
   try{logo.setImageResource(logos[i]);}
   catch(Exception e){logo.setImageResource(android.R.drawable.sym_def_app_icon);}
   logo.setScaleType(ImageView.ScaleType.CENTER_CROP);
   logo.setBackground(bg(0xFF02140C,24,1,0xFF1E7A55));logo.setClipToOutline(true);
   logo.setContentDescription(appName+" logo");
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(104),dp(104));
   lp.gravity=Gravity.CENTER_HORIZONTAL;logo.setLayoutParams(lp);c.addView(logo);
   addGap(c,14);
   TextView name=tv(appName,20,0xFFFFFFFF,true);name.setGravity(Gravity.CENTER);
   c.addView(name);addGap(c,4);
   TextView line=tv(apps[i][2],14,0xFF5ED6B2);line.setGravity(Gravity.CENTER);
   c.addView(line);addGap(c,14);
   Button open=new Button(this);open.setText("Open Now");open.setAllCaps(false);
   setTextDp(open,15);open.setTypeface(Typeface.DEFAULT_BOLD);
   open.setTextColor(0xFFFFFFFF);open.setGravity(Gravity.CENTER);
   open.setSoundEffectsEnabled(false);open.setStateListAnimator(null);open.setElevation(dp(4));
   open.setBackground(ripple(modernGrad(0xFF22C55E,0xFF15803D,999,1,0xFF4ADE80),0x55FFFFFF));
   open.setPadding(dp(18),dp(8),dp(18),dp(8));open.setMinHeight(dp(46));open.setMinWidth(0);
   open.setContentDescription(appName+" — Open Now");
   open.setOnClickListener(v->openOtherApp(appName,appUrl));
   LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(dp(176),dp(46));
   bp.gravity=Gravity.CENTER_HORIZONTAL;open.setLayoutParams(bp);c.addView(open);
   l.addView(c);}}
 void showDeveloper(){stopTimers();screen="developer";backTo=()->showSettings();palette();LinearLayout l=col();
  pageTitle(l,t("👨‍💻 Developer Info","👨‍💻 Developer Info"),()->showSettings());
  LinearLayout c=card();c.setGravity(Gravity.CENTER_HORIZONTAL);
  ImageView photo=new ImageView(this);
  try{photo.setImageResource(R.drawable.dev_photo);}catch(Exception e){photo.setImageResource(android.R.drawable.sym_def_app_icon);}
  photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
  LinearLayout.LayoutParams pp=new LinearLayout.LayoutParams(dp(104),dp(104));pp.gravity=Gravity.CENTER_HORIZONTAL;photo.setLayoutParams(pp);
  GradientDrawable oval=new GradientDrawable();oval.setShape(GradientDrawable.OVAL);oval.setColor(CARD2);oval.setStroke(dp(3),ACCENT);
  photo.setBackground(oval);photo.setClipToOutline(true);c.addView(photo);addGap(c,12);
  TextView d1=tv("DESIGNED & DEVELOPED BY",12,MUTED,true);d1.setGravity(Gravity.CENTER);c.addView(d1);
  TextView d2=tv("Md. Mashrafe Fardoush",19,TEXT,true);d2.setGravity(Gravity.CENTER);c.addView(d2);addGap(c,10);
  TextView ver=tv("My Gaming App v"+UpdateChecker.currentVersion(this),15,ACCENT,true);ver.setGravity(Gravity.CENTER);
  ver.setBackground(bg(CARD2,20,1,LINE));ver.setPadding(dp(14),dp(6),dp(14),dp(6));c.addView(ver);addGap(c,14);
  String[][] rows={{t("Build","Build"),String.valueOf(versionCode())},{t("Platform","Platform"),"Android"},
   {t("Package","Package"),getPackageName()}};
  for(String[] r:rows){LinearLayout rr=row();TextView a=tv(r[0],14,MUTED,true);a.setLayoutParams(weight());rr.addView(a);
   rr.addView(tv(r[1],14,TEXT));c.addView(rr);addGap(c,6);}
  addGap(c,6);TextView copy=tv("© 2026 Md. Mashrafe Fardoush",13,MUTED);copy.setGravity(Gravity.CENTER);c.addView(copy);
  l.addView(c);
  addOtherApps(l);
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
  if(req==201){boolean granted=grants.length>0
    &&grants[0]==android.content.pm.PackageManager.PERMISSION_GRANTED;
   if(granted)toast(t("Notification অনুমতি দেওয়া হয়েছে 🔔","Notifications allowed 🔔"));
   else toast(t("Notification অনুমতি দেওয়া হয়নি","Notification permission denied"));
   if("notifications".equals(screen))showNotifications();
   else if("update".equals(screen))showUpdate();}}
 protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);
  if(res!=RESULT_OK||data==null){if(req==101){pendingPhoto=false;
   new File(getFilesDir(),"profile_pending.jpg").delete();}return;}
  try{
   if(req==106||req==107){ // custom-music playlist (many songs at once)
    List<Uri> uris=new ArrayList<>();
    if(data.getClipData()!=null)for(int i=0;i<data.getClipData().getItemCount();i++){
     Uri u=data.getClipData().getItemAt(i).getUri();if(u!=null)uris.add(u);}
    if(uris.isEmpty()&&data.getData()!=null)uris.add(data.getData());
    importPlaylistUris(uris);
   }else if(req==105&&data.getData()!=null){ // custom sound
    boolean isSong=false;long limit=10L*1024*1024;
    File dest=customSoundFile();
    File tmp=new File(getFilesDir(),dest.getName()+".tmp");long total=0;boolean tooBig=false;
    try(InputStream in=getContentResolver().openInputStream(data.getData());
        OutputStream out=new FileOutputStream(tmp)){
     byte[] buf=new byte[16384];int n;
     while((n=in.read(buf))!=-1){total+=n;if(total>limit){tooBig=true;break;}out.write(buf,0,n);}}
    if(tooBig||total==0){tmp.delete();
     toast(tooBig?t("ফাইলটি অনেক বড় — ছোট Audio বাছুন","File too large — choose smaller audio")
      :t("Audio ফাইলটি পড়া যায়নি","Could not read that audio file"));showSound();return;}
    // Verify it really plays before replacing the old one.
    boolean playable=false;
    try{MediaPlayer probe=new MediaPlayer();probe.setDataSource(tmp.getAbsolutePath());
     probe.prepare();playable=probe.getDuration()>0;probe.release();}catch(Exception ignored){}
    if(!playable){tmp.delete();toast(t("এই Audio ফাইলটি বাজানো যায় না","That audio file cannot be played"));showSound();return;}
    if(dest.exists())dest.delete();
    if(!tmp.renameTo(dest)){copyFile(tmp,dest);tmp.delete();}
    if(isSong){sp().edit().putString("bg_music","custom").apply();stopBackgroundSong();startBackgroundSong();
     toast(t("🎵 আপনার গান বসানো হয়েছে — শুধু গেমে বাজবে","🎵 Your song is set — it plays only in games"));}
    else{sp().edit().putString("sound_style","custom").apply();
     toast(t("🎵 Custom Sound বসানো হয়েছে — গেমে বাজবে","🎵 Custom sound set — it will play in games"));}
    showSound();
   }else if(req==101&&data.getData()!=null){ // profile photo from gallery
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
     boolean wrote;try(OutputStream out=new FileOutputStream(new File(getFilesDir(),"profile_pending.jpg"))){
      wrote=small.compress(Bitmap.CompressFormat.JPEG,88,out);}
     if(!wrote)throw new Exception("photo write failed");
     pendingPhoto=true;
     if(editPhoto!=null){editPhoto.setImageBitmap(small);editPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);editPhoto.setPadding(0,0,0,0);}
     toast(t("ছবি বাছা হয়েছে — Save চাপলেই বসবে ✅","Photo chosen — tap Save to apply ✅"));}
    else{pendingPhoto=false;
     toast(t("ছবিটি পড়া যায়নি — অন্য ছবি বাছুন","That photo could not be read — choose another"));}
   }else if(req==102&&data.getData()!=null){ // export
    try(OutputStream out=getContentResolver().openOutputStream(data.getData(),"wt")){
     out.write(backupJson().toString(2).getBytes("UTF-8"));}
    toast(t("Backup Export হয়েছে ✅","Backup exported ✅"));
   }else if(req==103&&data.getData()!=null){ // import
    StringBuilder sb=new StringBuilder();boolean tooBig=false;
    try(BufferedReader br=new BufferedReader(new InputStreamReader(getContentResolver().openInputStream(data.getData()),"UTF-8"))){
     char[] buf=new char[8192];int n;
     while((n=br.read(buf))!=-1){sb.append(buf,0,n);if(sb.length()>6000000){tooBig=true;break;}}}
    if(tooBig){alert(t("Restore হয়নি","Restore failed"),
     t("ফাইলটি অনেক বড় — এটি My Gaming App-এর Backup নয়।","File too large — not a My Gaming App backup."));return;}
    JSONObject root;
    try{root=new JSONObject(sb.toString());
     if(!"MyGamingApp".equals(root.optString("app"))||root.optJSONObject("prefs")==null)
      throw new Exception("bad backup");}
    catch(Exception e){alert(t("Restore হয়নি","Restore failed"),
     t("ফাইলটি My Gaming App-এর সঠিক Backup নয়। বর্তমান Data অপরিবর্তিত আছে।","This file is not a valid My Gaming App backup. Your current data is unchanged."));return;}
    confirm(t("Restore করবেন?","Restore backup?"),
     t("বর্তমান Score/Profile/Settings Backup-এর Data দিয়ে বদলে যাবে। Password ও Gold Membership থাকবে।","Current scores/profile/settings will be replaced by the backup. Password and Gold membership stay."),
     ()->{try{restoreBackup(root);feedback(true);toast(t("Restore হয়ে গেছে ✅","Restored ✅"));palette();showSettings();}
      catch(Exception e){alert(t("Restore হয়নি","Restore failed"),t("Backup ফাইলটি নষ্ট। বর্তমান Data অপরিবর্তিত রাখা হয়েছে।","Backup file is corrupt. Your current data was kept unchanged."));}});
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
