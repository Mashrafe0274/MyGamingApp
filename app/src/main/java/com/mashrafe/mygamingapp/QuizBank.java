package com.mashrafe.mygamingapp;
import android.content.Context;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/**
 * Quiz question bank = bundled questions + remote bank.
 *
 * The remote bank is quiz-bank.json in the app's own GitHub repo
 * (Mashrafe0274/MyGamingApp, main branch). Pushing a new question
 * there (e.g. current GK minutes after an event) makes it appear
 * in installed apps without an APK update: the app checks on open,
 * on resume, when entering Quiz, and every few minutes while open,
 * caches the file on device, and merges it with the bundled bank
 * (deduplicated). Offline / any failure = bundled + cached bank,
 * silently. The request sends no personal data (plain GET of a
 * public file, no account, no identifiers).
 *
 * Gold questions: the remote file is public, so anyone can read
 * whatever is in it. Gold entries (gold:true) are only ever shown
 * behind the in-app Gold gate, but they are NOT secret — keep
 * Gold-only questions in the bundled GoldQuizData instead, and put
 * only free/current-GK questions in quiz-bank.json.
 */
public class QuizBank{
 public static final String BANK_URL=
  "https://raw.githubusercontent.com/Mashrafe0274/MyGamingApp/main/quiz-bank.json";
 private static final int MAX_BYTES=32*1024*1024;
 private static final long MIN_INTERVAL_MS=4*60*1000L;
 private static final List<QuizData.Q> remoteFree=new ArrayList<>();
 private static final List<QuizData.Q> remoteGold=new ArrayList<>();
 private static boolean cacheLoaded=false,fetching=false;
 private static long lastCheckMs=0;

 private static String key(QuizData.Q q){
  return (q.qEn==null?"":q.qEn.trim().toLowerCase(Locale.US))+"|"
   +(q.qBn==null?"":q.qBn.trim());}

 /** All free questions: bundled first, then remote-only additions. */
 public static synchronized List<QuizData.Q> free(){
  List<QuizData.Q> out=new ArrayList<>(QuizData.ALL);
  Set<String> seen=new HashSet<>();
  for(QuizData.Q q:out)seen.add(key(q));
  for(QuizData.Q q:remoteFree)if(seen.add(key(q)))out.add(q);
  return out;}
 /** All Gold questions (shown only behind the Gold gate). */
 public static synchronized List<QuizData.Q> gold(){
  List<QuizData.Q> out=new ArrayList<>(GoldQuizData.ALL);
  Set<String> seen=new HashSet<>();
  for(QuizData.Q q:out)seen.add(key(q));
  for(QuizData.Q q:remoteGold)if(seen.add(key(q)))out.add(q);
  return out;}
 public static synchronized int remoteCount(){
  return remoteFree.size()+remoteGold.size();}

 private static File cacheFile(Context c){
  return new File(c.getFilesDir(),"quiz_bank_cache.json");}

 /** Load the on-device cache (once). Safe to call repeatedly. */
 public static synchronized void loadCache(Context c){
  if(cacheLoaded)return;cacheLoaded=true;
  try{
   File f=cacheFile(c);if(!f.exists())return;
   byte[] data=readAll(new FileInputStream(f),MAX_BYTES);
   if(data!=null)parse(new String(data,StandardCharsets.UTF_8));
  }catch(Exception ignored){}}

 private static byte[] readAll(InputStream in,int cap)throws IOException{
  try(ByteArrayOutputStream bos=new ByteArrayOutputStream()){
   byte[] buf=new byte[16384];int n,total=0;
   while((n=in.read(buf))>0){total+=n;if(total>cap)return null;bos.write(buf,0,n);}
   return bos.toByteArray();}finally{try{in.close();}catch(Exception ignored){}}}

 /** Parse bank JSON into the remote lists. Returns question count,
  *  or -1 if the document is not a valid bank (lists untouched). */
 static synchronized int parse(String json){
  try{
   JSONObject root=new JSONObject(json);
   JSONArray arr=root.getJSONArray("questions");
   List<QuizData.Q> f=new ArrayList<>(),g=new ArrayList<>();
   Set<String> seen=new HashSet<>();
   for(int i=0;i<arr.length();i++){
    JSONObject o=arr.getJSONObject(i);
    String catBn=o.optString("catBn","").trim(),catEn=o.optString("catEn","").trim();
    String qBn=o.optString("qBn","").trim(),qEn=o.optString("qEn","").trim();
    JSONArray bn=o.optJSONArray("bn"),en=o.optJSONArray("en");
    if(catBn.isEmpty()||catEn.isEmpty()||qBn.isEmpty()||qEn.isEmpty()
     ||bn==null||en==null||bn.length()!=4||en.length()!=4)continue;
    String[] b=new String[4],e=new String[4];boolean ok=true;
    Set<String> ub=new HashSet<>(),ue=new HashSet<>();
    for(int j=0;j<4;j++){b[j]=bn.optString(j,"").trim();e[j]=en.optString(j,"").trim();
     if(b[j].isEmpty()||e[j].isEmpty()||!ub.add(b[j])||!ue.add(e[j]))ok=false;}
    if(!ok)continue;
    QuizData.Q q=new QuizData.Q(catBn,catEn,qBn,qEn,b,e);
    if(!seen.add(key(q)))continue;
    (o.optBoolean("gold",false)?g:f).add(q);}
   if(f.isEmpty()&&g.isEmpty())return -1;
   remoteFree.clear();remoteFree.addAll(f);
   remoteGold.clear();remoteGold.addAll(g);
   return f.size()+g.size();
  }catch(Exception ex){return -1;}}

 private static String sha256(byte[] data){
  try{byte[] h=MessageDigest.getInstance("SHA-256").digest(data);
   StringBuilder sb=new StringBuilder();
   for(byte x:h)sb.append(String.format(Locale.US,"%02x",x));
   return sb.toString();}catch(Exception e){return "";}}

 public interface Updated{void onUpdated(boolean changed);}

 /**
  * Check the remote bank (throttled unless force). Silent on any
  * failure. Callback runs on a background thread; post to UI there.
  */
 public static void checkAsync(final Context ctx,boolean force,
     final Updated cb){
  final Context c=ctx.getApplicationContext();
  loadCache(c);
  synchronized(QuizBank.class){
   long now=System.currentTimeMillis();
   if(fetching||(!force&&now-lastCheckMs<MIN_INTERVAL_MS)){
    if(cb!=null)cb.onUpdated(false);return;}
   fetching=true;lastCheckMs=now;}
  new Thread(()->{
   boolean changed=false;
   try{
    // Cache-buster so a just-pushed current-GK question is not
    // hidden behind the CDN cache for several minutes.
    URL url=new URL(BANK_URL+"?t="+(System.currentTimeMillis()/60000L));
    HttpURLConnection con=(HttpURLConnection)url.openConnection();
    con.setConnectTimeout(6000);con.setReadTimeout(10000);
    con.setRequestProperty("Accept","application/json");
    String etag=Prefs.sp(c).getString("quiz_bank_etag","");
    if(!etag.isEmpty())con.setRequestProperty("If-None-Match",etag);
    int code=con.getResponseCode();
    if(code==200){
     byte[] data=readAll(con.getInputStream(),MAX_BYTES);
     if(data!=null&&data.length>0){
      String hash=sha256(data);
      String old=Prefs.sp(c).getString("quiz_bank_hash","");
      if(!hash.equals(old)){
       String json=new String(data,StandardCharsets.UTF_8);
       if(parse(json)>=0){
        // Atomic cache replace: a corrupt/partial download can
        // never destroy the last good bank.
        File tmp=new File(c.getFilesDir(),"quiz_bank_cache.tmp");
        try(FileOutputStream fos=new FileOutputStream(tmp)){fos.write(data);}
        if(tmp.renameTo(cacheFile(c))){
         Prefs.sp(c).edit().putString("quiz_bank_hash",hash)
          .putString("quiz_bank_etag",
           con.getHeaderField("ETag")==null?"":con.getHeaderField("ETag"))
          .putLong("quiz_bank_updated_ms",System.currentTimeMillis()).apply();
         changed=true;}
       }
      }
     }
    }
    con.disconnect();
   }catch(Exception ignored){
    // Offline / 404 / rate-limit: keep bundled + cached, stay silent.
   }finally{
    synchronized(QuizBank.class){fetching=false;}
    if(cb!=null)try{cb.onUpdated(changed);}catch(Exception ignored){}
   }
  },"quiz-bank-check").start();
 }
}
