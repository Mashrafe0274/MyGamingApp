package com.mashrafe.mygamingapp;
import android.content.*;import android.provider.Settings;import android.os.SystemClock;
import java.nio.charset.StandardCharsets;import java.util.Locale;
import javax.crypto.Mac;import javax.crypto.spec.SecretKeySpec;
/** Gold Member (Premium) activation by unique username.
 *  Code is COMPLETELY FREE — no money, admin makes no profit.
 *  Duration tiers (cumulative — longer duration unlocks more):
 *    tier 1 = 1 month, 2 = 3 months, 3 = 6 months, 4 = 1 year, 5 = Lifetime.
 *  v2 code (16 symbols): first 4 = base32(expiryEpochDay*8 + tier),
 *  last 12 = HMAC check over username+expiry+tier.
 *  Legacy v1 codes (first 4 = expiry epoch-day only) still validate; their
 *  tier is inferred from the time left at activation (far-future expiry =
 *  Lifetime tier 5), so already-issued codes keep working.
 *  Secret stored obfuscated (XOR), private registry gitignored (never committed).
 *  Codes are ONE-TIME: activation consumes the code on this device, stores only
 *  a device-bound proof + expiry (never the code), and the same code can never
 *  activate again here — even after turning Gold off. Offline limit: secret
 *  ships in APK (obfuscated) and there is no server, so cross-device one-time
 *  enforcement needs the owner's private registry; clock guard stops rollback. */
public class Gold{
 private static final int[] S={56,106,108,62,63,57,62,105,104,62,99,63,62,104,111,107,62,99,98,111,98,56,105,106,57,105,111,107,110,59,56,63,60,99,104,62,99,107,110,60,109,60,59,59,62,57,56,99};
 private static final String ALPHABET="ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
 private static final String[] REVOKED={};
 private static String secret(){byte[] b=new byte[S.length];for(int i=0;i<S.length;i++)b[i]=(byte)(S[i]^0x5A);return new String(b,StandardCharsets.UTF_8);}
 public static String normalizeUsername(String u){if(u==null)return "";u=u.trim();if(u.startsWith("@"))u=u.substring(1).trim();return u.toLowerCase(Locale.US);}
 public static boolean validUsername(String u){u=normalizeUsername(u);return u.length()>=3&&u.matches("[a-z0-9]([a-z0-9._]{1,18}[a-z0-9])?")&&!u.contains("..");}
 public static String normalizeCode(String c){return c==null?"":c.replaceAll("[^A-Za-z0-9]","").toUpperCase(Locale.US);}
 public static boolean isRevoked(String u){u=normalizeUsername(u);for(String r:REVOKED)if(r.equals(u))return true;return false;}
 private static String derive(String msg){try{Mac mac=Mac.getInstance("HmacSHA256");mac.init(new SecretKeySpec(secret().getBytes(StandardCharsets.UTF_8),"HmacSHA256"));
  byte[] h=mac.doFinal(msg.getBytes(StandardCharsets.UTF_8));StringBuilder sb=new StringBuilder();
  for(int i=0;i<12;i++)sb.append(ALPHABET.charAt((h[i]&0xFF)%32));return sb.toString();}catch(Exception e){return "";}}
 public static long effectiveToday(Context c){long today=java.time.LocalDate.now().toEpochDay();
  long seen=Prefs.sp(c).getLong("gold_max_seen_day",0);
  // Only ratchet forward in small steps: a big forward clock jump
  // (then correcting it) must not permanently expire membership.
  if(today>seen&&(seen==0||today-seen<=2)){Prefs.sp(c).edit().putLong("gold_max_seen_day",today).apply();seen=today;}
  return Math.max(today,seen);}
 private static long decodeExpiry(String code){if(code.length()!=16)return -1;long v=0;
  for(int i=0;i<4;i++){int idx=ALPHABET.indexOf(code.charAt(i));if(idx<0)return -1;v=v*32+idx;}return v;}
 // Feature tier thresholds (cumulative).
 public static final int TIER_QUIZ_EXTRA=1;      // 1 month: extra quiz categories/questions
 public static final int TIER_TTT_HINT=1;     // 1 month: unlimited Tic Tac Toe hints
 public static final int TIER_LIFE=1;          // 1 month: Unlimited Life in every game (Normal/Free: 1 Life per game/run)
 public static final int TIER_LIFELINE=2;        // 3 months: unlimited 50/50 lifelines
 public static final int TIER_SNAKE_EXTREME=2;   // 3 months: Snake Extreme speed
 public static final int TIER_RACING_EXTREME=2; // 3 months: Car Racing Extreme mode
 public static final int TIER_QUIZ_HARD=3;       // 6 months: Quiz Hard Mode (double points)
 public static final int TIER_ACCENT_NEON=3;     // 6 months: Neon Teal accent
 public static final int TIER_THEME_ROYAL=4;     // 1 year: Royal Purple theme
 public static final int TIER_ACCENT_ROYAL=4;    // 1 year: Royal Gold accent
 public static final int TIER_THEME_OCEAN=5;     // Lifetime: Ocean theme
 public static final int TIER_ACCENT_HOT=5;      // Lifetime: Hot Pink accent
 public static final int TIER_LIFETIME_BADGE=5;  // Lifetime: exclusive Lifetime badge
 private static boolean macOk(String msg,String tail){String mac=derive(msg);
  if(mac.length()!=12)return false;int diff=0;
  for(int i=0;i<12;i++)diff|=mac.charAt(i)^tail.charAt(i);return diff==0;}
 /** Returns {expiryEpochDay, tier} for a valid code, else null.
  *  v2 codes encode tier explicitly; legacy v1 codes get tier inferred
  *  from days left at activation (needs a Context-free "today", so the
  *  caller passes effective today). */
 public static long[] decodeCode(String username,String code,long today){
  String u=normalizeUsername(username),got=normalizeCode(code);
  if(!validUsername(u)||got.length()!=16)return null;
  long packed=decodeExpiry(got);if(packed<0)return null;String tail=got.substring(4);
  long tier=packed%8,exp=packed/8;
  if(tier>=1&&tier<=5&&macOk("mygamingapp-gold-username-v2:"+u+":"+exp+":"+tier,tail))
   return new long[]{exp,tier};
  // Legacy v1: packed value is the expiry epoch-day itself.
  if(macOk("mygamingapp-gold-username-v1:"+u+":"+packed,tail)){
   long left=packed-today;long inferred=left>500?5:left>240?4:left>120?3:left>45?2:1;
   return new long[]{packed,inferred};}
  return null;}
 public static long codeExpiryDays(String username,String code){
  long[] d=decodeCode(username,code,java.time.LocalDate.now().toEpochDay());
  return d==null?-1:d[0];}
 private static String cachedDeviceTag=null;
 private static boolean cachedGold=false;private static long goldCacheAtMs=0;
 static void invalidateCache(){goldCacheAtMs=0;}
 private static String deviceTag(Context c){
  if(cachedDeviceTag!=null)return cachedDeviceTag;
  try{String id=Settings.Secure.getString(c.getContentResolver(),Settings.Secure.ANDROID_ID);
  if(id==null||id.isEmpty())return "";byte[] h=java.security.MessageDigest.getInstance("SHA-256").digest(("mygamingapp-device:"+id).getBytes(StandardCharsets.UTF_8));
  StringBuilder sb=new StringBuilder();for(int i=0;i<8;i++)sb.append(String.format("%02x",h[i]));cachedDeviceTag=sb.toString();return cachedDeviceTag;}catch(Exception e){return "";}}
 private static boolean deviceOk(Context c){String tag=deviceTag(c);if(tag.isEmpty())return true;
  String stored=Prefs.sp(c).getString("gold_device","");if(stored.isEmpty()){Prefs.sp(c).edit().putString("gold_device",tag).apply();return true;}
  return stored.equals(tag);}
 private static String sha256Hex(String text){try{byte[] h=java.security.MessageDigest.getInstance("SHA-256")
   .digest(text.getBytes(StandardCharsets.UTF_8));StringBuilder sb=new StringBuilder();
   for(byte b:h)sb.append(String.format("%02x",b));return sb.toString();}catch(Exception e){return "";}}
 private static String consumedHash(String username,String code){
  return sha256Hex("mygamingapp-consumed-v1:"+normalizeUsername(username)+":"+normalizeCode(code));}
 public static boolean isConsumed(Context c,String username,String code){
  String hash=consumedHash(username,code);if(hash.isEmpty())return false;
  String stored=Prefs.sp(c).getString("gold_consumed_codes","");
  for(String item:stored.split(","))if(item.equals(hash))return true;return false;}
 private static String activationProof(Context c,String username,long expiry,long tier){
  return sha256Hex(secret()+":mygamingapp-activated-v2:"+normalizeUsername(username)+":"+expiry+":"+tier+":"+deviceTag(c));}
 private static String legacyProof(Context c,String username,long expiry){
  return sha256Hex(secret()+":mygamingapp-activated-v1:"+normalizeUsername(username)+":"+expiry+":"+deviceTag(c));}
 private static boolean proofOk(Context c){
  String u=normalizeUsername(Prefs.sp(c).getString("gold_username",""));
  long exp=Prefs.sp(c).getLong("gold_expiry_days",-1);
  long tier=Prefs.sp(c).getInt("gold_tier",0);
  String proof=Prefs.sp(c).getString("gold_proof","");
  return validUsername(u)&&exp>=0&&tier>=1&&tier<=5&&!proof.isEmpty()
   &&proof.equals(activationProof(c,u,exp,tier));}
 /** Members activated before tiers existed (v1.2 and earlier) keep ALL
  *  features until their existing expiry — nothing is taken away mid-term.
  *  Their next code (renewal) is tiered normally. */
 private static void migrateTier(Context c){
  if(proofOk(c))return;
  String u=normalizeUsername(Prefs.sp(c).getString("gold_username",""));
  long exp=Prefs.sp(c).getLong("gold_expiry_days",-1);
  String proof=Prefs.sp(c).getString("gold_proof","");
  if(!validUsername(u)||exp<0||proof.isEmpty()||!proof.equals(legacyProof(c,u,exp)))return;
  Prefs.sp(c).edit().putInt("gold_tier",5)
   .putString("gold_proof",activationProof(c,u,exp,5)).commit();}
 /** Convert a pre-v1.2 stored code into a consumed one-time activation. */
 private static void migrateLegacy(Context c){
  String u=normalizeUsername(Prefs.sp(c).getString("gold_username",""));
  String code=Prefs.sp(c).getString("gold_code","");
  if(u.isEmpty()||code.isEmpty()||proofOk(c))return;
  long[] dec=decodeCode(u,code,effectiveToday(c));if(dec==null)return;
  long exp=dec[0],tier=dec[1];
  String hash=consumedHash(u,code);String stored=Prefs.sp(c).getString("gold_consumed_codes","");
  if(!isConsumed(c,u,code))stored=stored.isEmpty()?hash:stored+","+hash;
  Prefs.sp(c).edit().putLong("gold_expiry_days",exp).putInt("gold_tier",(int)tier)
   .putString("gold_proof",activationProof(c,u,exp,tier))
   .putString("gold_consumed_codes",stored).remove("gold_code").commit();}
 public static long activationLockMillis(Context c){
  long wall=Prefs.sp(c).getLong("gold_lock_until_wall",0)-System.currentTimeMillis();
  long setElapsed=Prefs.sp(c).getLong("gold_lock_set_elapsed",-1);
  long dur=Prefs.sp(c).getLong("gold_lock_duration_ms",0);
  long elapsedLeft=0;
  if(setElapsed>=0&&dur>0&&SystemClock.elapsedRealtime()>=setElapsed)
   elapsedLeft=dur-(SystemClock.elapsedRealtime()-setElapsed);
  return Math.max(0,Math.max(elapsedLeft,Math.min(wall,dur>0?dur:wall)));}
 private static void noteFailure(Context c){int fails=Prefs.sp(c).getInt("gold_fail_count",0)+1;
  SharedPreferences.Editor ed=Prefs.sp(c).edit().putInt("gold_fail_count",fails);
  if(fails>=5){long wait=Math.min(900000L,30000L<<Math.min(5,fails-5));
   ed.putLong("gold_lock_until_wall",System.currentTimeMillis()+wait)
    .putLong("gold_lock_set_elapsed",SystemClock.elapsedRealtime())
    .putLong("gold_lock_duration_ms",wait);}
  ed.commit();}
 public static boolean isGold(Context c){
  // v10.4 perf: was ~50 calls/frame, each doing Settings IPC +
  // SHA-256 + regex — the main hang. Cache 3 s; activate/deactivate
  // invalidate immediately.
  long now=System.currentTimeMillis();
  if(now-goldCacheAtMs<3000)return cachedGold;
  boolean r=computeIsGold(c);cachedGold=r;goldCacheAtMs=now;return r;}
 private static boolean computeIsGold(Context c){if(!deviceOk(c))return false;
  migrateLegacy(c);migrateTier(c);
  String u=normalizeUsername(Prefs.sp(c).getString("gold_username",""));
  if(u.isEmpty()||isRevoked(u)||!proofOk(c))return false;
  return Prefs.sp(c).getLong("gold_expiry_days",-1)>=effectiveToday(c);}
 public static String username(Context c){String gu=normalizeUsername(Prefs.sp(c).getString("gold_username",""));
  return !gu.isEmpty()?gu:normalizeUsername(Prefs.sp(c).getString("username",""));}
 /** Current tier 1-5, or 0 when not a Gold Member / expired (expiry auto-ends). */
 public static int tier(Context c){return isGold(c)?Prefs.sp(c).getInt("gold_tier",0):0;}
 public static boolean hasTier(Context c,int minTier){return tier(c)>=minTier;}
 public static long expiryDays(Context c){migrateLegacy(c);migrateTier(c);
  return proofOk(c)?Prefs.sp(c).getLong("gold_expiry_days",-1):-1;}
 public static long remainingDays(Context c){long e=expiryDays(c);return e<0?Long.MIN_VALUE:e-effectiveToday(c);}
 public static String expiryIso(Context c){long e=expiryDays(c);return e<0?"":java.time.LocalDate.ofEpochDay(e).toString();}
 public static boolean isExpired(Context c){long e=expiryDays(c);return e>=0&&e<effectiveToday(c);}
 public static boolean activateUsername(Context c,String username,String code){invalidateCache();
  if(activationLockMillis(c)>0)return false;String u=normalizeUsername(username);
  migrateLegacy(c);
  // One-time use: a consumed code never activates again on this device.
  if(isConsumed(c,u,code))return false;
  long[] dec=decodeCode(u,code,effectiveToday(c));
  long exp=dec==null?-1:dec[0],tier=dec==null?0:dec[1];
  if(!validUsername(u)||isRevoked(u)||exp<effectiveToday(c)){noteFailure(c);return false;}
  // Never downgrade an active membership, and never switch username mid-term.
  // The new code is NOT consumed in either case.
  if(isGold(c)){
   String curUser=normalizeUsername(Prefs.sp(c).getString("gold_username",""));
   if(!curUser.isEmpty()&&!curUser.equals(u))return false;
   if(tier<Prefs.sp(c).getInt("gold_tier",0)
    ||exp<Prefs.sp(c).getLong("gold_expiry_days",-1))return false;}
  String hash=consumedHash(u,code);String stored=Prefs.sp(c).getString("gold_consumed_codes","");
  stored=stored.isEmpty()?hash:stored+","+hash;
  Prefs.sp(c).edit().remove("gold_fail_count").remove("gold_lock_until_wall").remove("gold_lock_set_elapsed").remove("gold_lock_duration_ms").commit();
  // Consume the code: keep only expiry + device-bound proof, never the code.
  return Prefs.sp(c).edit().putString("gold_username",u).putString("username",u)
   .putLong("gold_expiry_days",exp).putInt("gold_tier",(int)tier)
   .putString("gold_proof",activationProof(c,u,exp,tier))
   .putString("gold_consumed_codes",stored).remove("gold_code")
   .putString("gold_device",deviceTag(c)).commit();}
 public static void deactivate(Context c){invalidateCache();
  // Consumed-code hashes stay, so the same one-time code cannot be reused.
  Prefs.sp(c).edit().remove("gold_username").remove("gold_code").remove("gold_device")
   .remove("gold_expiry_days").remove("gold_tier").remove("gold_proof").remove("gold_requested").commit();}
}
