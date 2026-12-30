package com.mashrafe.mygamingapp;
import android.content.*;import android.provider.Settings;import android.os.SystemClock;
import java.nio.charset.StandardCharsets;import java.util.Locale;
import javax.crypto.Mac;import javax.crypto.spec.SecretKeySpec;
/** Gold Member (Premium) activation by unique username, expiry encoded in code.
 *  Code is COMPLETELY FREE — no money, admin makes no profit.
 *  16 symbols: first 4 = expiry epoch-day (base32), last 12 = HMAC check.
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
 static long effectiveToday(Context c){long today=java.time.LocalDate.now().toEpochDay();
  long seen=Prefs.sp(c).getLong("gold_max_seen_day",0);
  if(today>seen&&(seen==0||today-seen<=400)){Prefs.sp(c).edit().putLong("gold_max_seen_day",today).apply();seen=today;}
  return Math.max(today,seen);}
 private static long decodeExpiry(String code){if(code.length()!=16)return -1;long v=0;
  for(int i=0;i<4;i++){int idx=ALPHABET.indexOf(code.charAt(i));if(idx<0)return -1;v=v*32+idx;}return v;}
 public static long codeExpiryDays(String username,String code){String u=normalizeUsername(username),got=normalizeCode(code);
  if(!validUsername(u)||got.length()!=16)return -1;long exp=decodeExpiry(got);if(exp<0)return -1;
  String mac=derive("mygamingapp-gold-username-v1:"+u+":"+exp);String tail=got.substring(4);
  if(mac.length()!=12)return -1;int diff=0;for(int i=0;i<12;i++)diff|=mac.charAt(i)^tail.charAt(i);
  return diff==0?exp:-1;}
 private static String deviceTag(Context c){try{String id=Settings.Secure.getString(c.getContentResolver(),Settings.Secure.ANDROID_ID);
  if(id==null||id.isEmpty())return "";byte[] h=java.security.MessageDigest.getInstance("SHA-256").digest(("mygamingapp-device:"+id).getBytes(StandardCharsets.UTF_8));
  StringBuilder sb=new StringBuilder();for(int i=0;i<8;i++)sb.append(String.format("%02x",h[i]));return sb.toString();}catch(Exception e){return "";}}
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
 private static String activationProof(Context c,String username,long expiry){
  return sha256Hex(secret()+":mygamingapp-activated-v1:"+normalizeUsername(username)+":"+expiry+":"+deviceTag(c));}
 private static boolean proofOk(Context c){
  String u=normalizeUsername(Prefs.sp(c).getString("gold_username",""));
  long exp=Prefs.sp(c).getLong("gold_expiry_days",-1);
  String proof=Prefs.sp(c).getString("gold_proof","");
  return validUsername(u)&&exp>=0&&!proof.isEmpty()&&proof.equals(activationProof(c,u,exp));}
 /** Convert a pre-v1.2 stored code into a consumed one-time activation. */
 private static void migrateLegacy(Context c){
  String u=normalizeUsername(Prefs.sp(c).getString("gold_username",""));
  String code=Prefs.sp(c).getString("gold_code","");
  if(u.isEmpty()||code.isEmpty()||proofOk(c))return;
  long exp=codeExpiryDays(u,code);if(exp<0)return;
  String hash=consumedHash(u,code);String stored=Prefs.sp(c).getString("gold_consumed_codes","");
  if(!isConsumed(c,u,code))stored=stored.isEmpty()?hash:stored+","+hash;
  Prefs.sp(c).edit().putLong("gold_expiry_days",exp)
   .putString("gold_proof",activationProof(c,u,exp))
   .putString("gold_consumed_codes",stored).remove("gold_code").commit();}
 public static long activationLockMillis(Context c){long until=Prefs.sp(c).getLong("gold_lock_until_wall",0);
  return Math.max(0,until-System.currentTimeMillis());}
 private static void noteFailure(Context c){int fails=Prefs.sp(c).getInt("gold_fail_count",0)+1;
  SharedPreferences.Editor ed=Prefs.sp(c).edit().putInt("gold_fail_count",fails);
  if(fails>=5)ed.putLong("gold_lock_until_wall",System.currentTimeMillis()+Math.min(900000L,30000L<<Math.min(5,fails-5)));
  ed.commit();}
 public static boolean isGold(Context c){if(!deviceOk(c))return false;
  migrateLegacy(c);
  String u=normalizeUsername(Prefs.sp(c).getString("gold_username",""));
  if(u.isEmpty()||isRevoked(u)||!proofOk(c))return false;
  return Prefs.sp(c).getLong("gold_expiry_days",-1)>=effectiveToday(c);}
 public static String username(Context c){String gu=normalizeUsername(Prefs.sp(c).getString("gold_username",""));
  return !gu.isEmpty()?gu:normalizeUsername(Prefs.sp(c).getString("username",""));}
 public static long expiryDays(Context c){migrateLegacy(c);
  return proofOk(c)?Prefs.sp(c).getLong("gold_expiry_days",-1):-1;}
 public static long remainingDays(Context c){long e=expiryDays(c);return e<0?Long.MIN_VALUE:e-effectiveToday(c);}
 public static String expiryIso(Context c){long e=expiryDays(c);return e<0?"":java.time.LocalDate.ofEpochDay(e).toString();}
 public static boolean isExpired(Context c){long e=expiryDays(c);return e>=0&&e<effectiveToday(c);}
 public static boolean activateUsername(Context c,String username,String code){
  if(activationLockMillis(c)>0)return false;String u=normalizeUsername(username);
  migrateLegacy(c);
  // One-time use: a consumed code never activates again on this device.
  if(isConsumed(c,u,code))return false;
  long exp=codeExpiryDays(u,code);
  if(!validUsername(u)||isRevoked(u)||exp<effectiveToday(c)){noteFailure(c);return false;}
  String hash=consumedHash(u,code);String stored=Prefs.sp(c).getString("gold_consumed_codes","");
  stored=stored.isEmpty()?hash:stored+","+hash;
  Prefs.sp(c).edit().remove("gold_fail_count").remove("gold_lock_until_wall").commit();
  // Consume the code: keep only expiry + device-bound proof, never the code.
  return Prefs.sp(c).edit().putString("gold_username",u).putString("username",u)
   .putLong("gold_expiry_days",exp).putString("gold_proof",activationProof(c,u,exp))
   .putString("gold_consumed_codes",stored).remove("gold_code")
   .putString("gold_device",deviceTag(c)).commit();}
 public static void deactivate(Context c){
  // Consumed-code hashes stay, so the same one-time code cannot be reused.
  Prefs.sp(c).edit().remove("gold_username").remove("gold_code").remove("gold_device")
   .remove("gold_expiry_days").remove("gold_proof").remove("gold_requested").commit();}
}
