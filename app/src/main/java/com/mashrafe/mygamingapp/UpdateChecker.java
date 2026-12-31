package com.mashrafe.mygamingapp;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Update system via GitHub Releases (Mashrafe0274/MyGamingApp),
 * asset MyGamingApp.apk. Repo may not exist yet — every failure
 * (404 / offline / rate-limit) is handled gracefully with an honest
 * message, never a crash or a fake "up to date".
 *
 * Release body must NOT show a readable changelog on GitHub:
 *   # <!--MSC1:<base64 of numbered Bangla changelog lines>-->
 * The app decodes it for the "What Is New In This Version" popup only.
 */
public class UpdateChecker {
    public static final String OWNER="Mashrafe0274", REPO="MyGamingApp",
        ASSET="MyGamingApp.apk";
    public interface Callback{ void onResult(String status,String message); }
    // status: update | latest | error

    public static String currentVersion(Context c){
        try{ return c.getPackageManager()
            .getPackageInfo(c.getPackageName(),0).versionName; }
        catch(Exception e){ return "1.0"; }
    }
    /** Pending update version, or "" if none. A pending version
     *  that is not newer than the installed one is STALE (the user
     *  already installed it) — clear it and report none, so the
     *  popup never offers the same version again. */
    public static String pendingVersion(Context c){
        String v=Prefs.sp(c).getString("pending_version","");
        if(v.isEmpty()) return "";
        if(cmpVersion(v,currentVersion(c))<=0){
            clearPending(c);
            return "";
        }
        return v;
    }
    public static void clearPending(Context c){
        Prefs.sp(c).edit()
            .remove("pending_version").remove("pending_changelog")
            .remove("pending_apk_url").remove("pending_digest")
            .remove("pending_size").apply();
        Prefs.cancelNotification(c,7401);
    }
    public static List<String> changelogItems(Context c){
        List<String> out=new ArrayList<>();
        String body=Prefs.sp(c).getString("pending_changelog","");
        String decoded=decodeChangelog(body);
        if(decoded!=null)
            for(String line:decoded.split("\n")){
                String t=line.trim().replaceFirst("^[0-9\u09E6-\u09EF]+[.)]\\s*","");
                if(!t.isEmpty()) out.add(t);}
        return out;
    }
    /** Decode MSC1 block; null if absent/invalid. */
    public static String decodeChangelog(String body){
        if(body==null||body.isEmpty()) return null;
        Matcher m=Pattern.compile("MSC1:([A-Za-z0-9+/=_\\-\\s]+?)(?:-->|$)")
            .matcher(body);
        if(!m.find()) return null;
        String b64=m.group(1).replaceAll("\\s+","")
            .replace('-','+').replace('_','/');
        while(b64.length()%4!=0) b64+="=";
        try{
            byte[] raw=java.util.Base64.getDecoder().decode(b64);
            String s=new String(raw,StandardCharsets.UTF_8).trim();
            return s.isEmpty()?null:s;
        }catch(Exception e){ return null; }
    }
    static int cmpVersion(String a,String b){ // a vs b
        String[] pa=a.replaceAll("[^0-9.]","").split("\\."),
                 pb=b.replaceAll("[^0-9.]","").split("\\.");
        int n=Math.max(pa.length,pb.length);
        for(int i=0;i<n;i++){
            int x=part(pa,i), y=part(pb,i);
            if(x!=y) return Integer.compare(x,y);
        }
        return 0;
    }
    private static int part(String[] p,int i){
        if(i>=p.length||p[i].isEmpty()) return 0;
        try{ return Integer.parseInt(p[i].substring(0,Math.min(6,p[i].length()))); }
        catch(Exception e){ return 0; }
    }

    /** Background check. manual=true -> always report via callback.
     *  GitHub API first; if it fails for ANY reason (rate-limit 403,
     *  timeout, blocked api.github.com) fall back to the plain
     *  github.com/releases/latest redirect, which needs no API quota.
     *  Only if both fail is it reported as an internet error. */
    public static void check(Context ctx,boolean manual,Callback cb){
        final Context app=ctx.getApplicationContext();
        new Thread(()->checkSync(app,manual,cb),"update-check").start();
    }
    /** Synchronous check for the background receiver (goAsync): the
     *  process must stay alive until this returns. */
    public static void checkSync(Context ctx,boolean manual,Callback cb){
        if(!CHECKING.compareAndSet(false,true)){
            if(manual&&cb!=null) cb.onResult("error",Prefs.bn(ctx)
                ?"Update চেক চলছে…":"Update check already running…");
            return;
        }
        final Context app=ctx.getApplicationContext();
        Prefs.sp(app).edit().putLong("last_update_attempt",System.currentTimeMillis()).apply();
        try{
            boolean bn=Prefs.bn(app);
            lastError="";
            if(checkViaApi(app,manual,cb,bn)) return;
            if(checkViaRedirect(app,manual,cb,bn)) return;
            String detail=lastError.isEmpty()?"":(bn?" ("+lastError+")":" ("+lastError+")");
            finish(app,manual,cb,"error",bn
                ?"Update চেক করা যায়নি — Internet চালু আছে কিনা দেখে আবার চেষ্টা করুন।"+detail
                :"Could not check for updates — check your internet and try again."+detail);
        }finally{ CHECKING.set(false); }
    }
    private static volatile String lastError="";
    private static boolean checkViaApi(Context app,boolean manual,
                                       Callback cb,boolean bn){
        try{
            HttpURLConnection con=(HttpURLConnection)new URL(
                "https://api.github.com/repos/"+OWNER+"/"+REPO
                +"/releases/latest").openConnection();
            con.setConnectTimeout(10000); con.setReadTimeout(12000);
            con.setRequestProperty("Accept","application/vnd.github+json");
            con.setRequestProperty("User-Agent","MyGamingApp");
            int code=con.getResponseCode();
            if(code<200||code>=300){
                lastError=code==403?"GitHub rate limit":code==404?"no release yet":"HTTP "+code;
                return false;
            }
            StringBuilder sb=new StringBuilder();
            try(BufferedReader br=new BufferedReader(new InputStreamReader(
                    con.getInputStream(),StandardCharsets.UTF_8))){
                char[] buf=new char[8192]; int n;
                while((n=br.read(buf))!=-1){ sb.append(buf,0,n);
                    if(sb.length()>1000000) return false; }
            }
            JSONObject rel=new JSONObject(sb.toString());
            String tag=rel.optString("tag_name","");
            Matcher vm=Pattern.compile("(\\d+(?:\\.\\d+)*)").matcher(tag);
            String ver=vm.find()?vm.group(1):"";
            if(ver.isEmpty()){ lastError="bad release tag"; return false; }
            String apkUrl="",digest=""; long apkSize=0;
            JSONArray assets=rel.optJSONArray("assets");
            if(assets!=null) for(int i=0;i<assets.length();i++){
                JSONObject a=assets.optJSONObject(i);
                if(a!=null&&ASSET.equals(a.optString("name"))){
                    apkUrl=a.optString("browser_download_url","");
                    digest=a.optString("digest","");
                    apkSize=a.optLong("size",0);
                }
            }
            if(apkUrl.isEmpty())
                apkUrl="https://github.com/"+OWNER+"/"+REPO
                    +"/releases/download/"+Uri.encode(tag)+"/"+ASSET;
            finishWithVersion(app,manual,cb,bn,ver,
                rel.optString("body",""),apkUrl,digest,apkSize);
            return true;
        }catch(Exception e){
            lastError=e instanceof java.net.UnknownHostException?"no internet"
                :e instanceof java.net.SocketTimeoutException?"timeout":"network error";
            return false;
        }
    }
    private static boolean checkViaRedirect(Context app,boolean manual,
                                            Callback cb,boolean bn){
        try{
            HttpURLConnection con=(HttpURLConnection)new URL(
                "https://github.com/"+OWNER+"/"+REPO+"/releases/latest")
                .openConnection();
            con.setConnectTimeout(10000); con.setReadTimeout(12000);
            con.setInstanceFollowRedirects(false);
            con.setRequestProperty("User-Agent","MyGamingApp");
            int code=con.getResponseCode();
            String loc=con.getHeaderField("Location");
            if(loc==null||code<300||code>=400) return false;
            Matcher tm=Pattern.compile("/releases/tag/([^/?#]+)").matcher(loc);
            if(!tm.find()) return false;
            String tag=Uri.decode(tm.group(1));
            Matcher vm=Pattern.compile("(\\d+(?:\\.\\d+)*)").matcher(tag);
            String ver=vm.find()?vm.group(1):"";
            if(ver.isEmpty()) return false;
            String apkUrl="https://github.com/"+OWNER+"/"+REPO
                +"/releases/download/"+Uri.encode(tag)+"/"+ASSET;
            // Rate-limit fallback must still show WHAT changed:
            // the release page HTML carries the encoded MSC1 block.
            finishWithVersion(app,manual,cb,bn,ver,
                fetchChangelogBody(tag),apkUrl,"",0);
            return true;
        }catch(Exception e){ return false; }
    }
    /** Best-effort MSC1 body from the public release page (no API
     *  quota). Returns "" if unavailable; popup then uses its
     *  generic line and download verification is unchanged. */
    private static String fetchChangelogBody(String tag){
        try{
            HttpURLConnection con=(HttpURLConnection)new URL(
                "https://github.com/"+OWNER+"/"+REPO
                +"/releases/tag/"+Uri.encode(tag)).openConnection();
            con.setConnectTimeout(10000); con.setReadTimeout(12000);
            con.setRequestProperty("User-Agent","MyGamingApp");
            if(con.getResponseCode()<200||con.getResponseCode()>=300)
                return "";
            StringBuilder sb=new StringBuilder();
            try(BufferedReader br=new BufferedReader(new InputStreamReader(
                    con.getInputStream(),StandardCharsets.UTF_8))){
                char[] buf=new char[8192]; int n;
                while((n=br.read(buf))!=-1){ sb.append(buf,0,n);
                    if(sb.length()>2000000) break; }
            }
            Matcher m=Pattern.compile("MSC1:[A-Za-z0-9+/=_\\-\\s]+?-->")
                .matcher(sb.toString());
            return m.find()?m.group(0):"";
        }catch(Exception e){ return ""; }
    }
    private static void finishWithVersion(Context app,boolean manual,
            Callback cb,boolean bn,String ver,String body,String apkUrl,
            String digest,long apkSize){
        Prefs.sp(app).edit()
            .putLong("last_update_check",System.currentTimeMillis()).apply();
        String status,msg;
        if(cmpVersion(ver,currentVersion(app))>0){
            // keep an earlier API-fetched changelog for same version
            String oldBody=ver.equals(Prefs.sp(app)
                .getString("pending_version",""))
                ?Prefs.sp(app).getString("pending_changelog",""):"";
            Prefs.sp(app).edit()
                .putString("pending_version",ver)
                .putString("pending_changelog",
                    body.isEmpty()?oldBody:body)
                .putString("pending_apk_url",apkUrl)
                .putString("pending_digest",digest.isEmpty()
                    &&ver.equals(Prefs.sp(app).getString("pending_version",""))
                    ?Prefs.sp(app).getString("pending_digest",""):digest)
                .putLong("pending_size",apkSize==0
                    &&ver.equals(Prefs.sp(app).getString("pending_version",""))
                    ?Prefs.sp(app).getLong("pending_size",0):apkSize)
                .apply();
            status="update";
            msg=(bn?"নতুন Version ":"New version ")+ver
                +(bn?" পাওয়া গেছে!":" available!");
            if(!ver.equals(
                    Prefs.sp(app).getString("notified_version",""))){
                boolean sent=Prefs.notify(app,Prefs.CH_UPDATES,7401,
                    "My Gaming App "+ver,msg);
                // Only mark notified when it truly went out, so a
                // missing permission doesn't swallow the alert forever.
                if(sent) Prefs.sp(app).edit()
                    .putString("notified_version",ver).apply();
            }
        }else{
            clearPending(app);
            status="latest";
            msg=bn?"আপনি সর্বশেষ Version ব্যবহার করছেন (v"
                    +currentVersion(app)+")।"
                  :"You are on the latest version (v"
                    +currentVersion(app)+").";
        }
        finish(app,manual,cb,status,msg);
    }
    private static void finish(Context app,boolean manual,Callback cb,
                               String status,String msg){
        if(cb!=null) cb.onResult(status,msg);
    }

    public interface DownloadCb{
        void onProgress(int pct); void onDone(File apk,String error);
    }
    private static volatile HttpURLConnection activeDownload;
    private static volatile boolean downloadCancelled;
    private static final java.util.concurrent.atomic.AtomicBoolean
        DOWNLOADING=new java.util.concurrent.atomic.AtomicBoolean(false);
    private static final java.util.concurrent.atomic.AtomicBoolean
        CHECKING=new java.util.concurrent.atomic.AtomicBoolean(false);
    /** Cancel an in-flight update download; partial file is removed. */
    public static void cancelDownload(){
        downloadCancelled=true;
        HttpURLConnection c=activeDownload;
        if(c!=null) try{ c.disconnect(); }catch(Exception ignored){}
    }
    /** Download pending APK with progress; verify zip + package +
     *  version + signing certificate matches installed app. */
    public static void download(Context ctx,DownloadCb cb){
        if(!DOWNLOADING.compareAndSet(false,true)){
            if(cb!=null) cb.onDone(null,Prefs.bn(ctx)
                ?"Download চলছে…":"Download already running…");
            return;
        }
        downloadCancelled=false;
        final Context app=ctx.getApplicationContext();
        new Thread(()->{
            boolean bn=Prefs.bn(app);
            File outFile=null;
            try{
                // never download a version that is not newer
                if(pendingVersion(app).isEmpty()){
                    if(cb!=null) cb.onDone(null,bn
                        ?"আপনি সর্বশেষ Version ব্যবহার করছেন (v"
                            +currentVersion(app)+")।"
                        :"You are already on the latest version (v"
                            +currentVersion(app)+").");
                    return;
                }
                String url=Prefs.sp(app).getString("pending_apk_url","");
                if(url.isEmpty()) throw new Exception("no download url");
                File dir=new File(app.getFilesDir(),"updates");
                if(!dir.exists()) dir.mkdirs();
                File out=new File(dir,ASSET); outFile=out;
                // Reuse an already-downloaded, fully verified APK
                // (e.g. after granting install permission) — no re-download.
                if(out.exists()&&out.length()>10000&&verify(app,out)==null){
                    if(cb!=null){cb.onProgress(100);cb.onDone(out,null);}
                    return;
                }
                HttpURLConnection con=(HttpURLConnection)
                    new URL(url).openConnection();
                con.setConnectTimeout(15000); con.setReadTimeout(60000);
                con.setInstanceFollowRedirects(true);
                con.setRequestProperty("User-Agent","MyGamingApp");
                activeDownload=con;
                int http=con.getResponseCode();
                if(http<200||http>=300)
                    throw new Exception(http==404
                        ?(bn?"Update ফাইলটি GitHub-এ পাওয়া যায়নি (404)।":"Update file not found on GitHub (404).")
                        :(bn?"Download ব্যর্থ (HTTP ":"Download failed (HTTP ")+http+")");
                long total=con.getContentLengthLong();
                if(total<=0) total=Prefs.sp(app).getLong("pending_size",0);
                long done=0;
                if(cb!=null) cb.onProgress(0);
                try(InputStream in=con.getInputStream();
                    FileOutputStream fos=new FileOutputStream(out)){
                    byte[] buf=new byte[16384]; int n,lastPct=-1;
                    while((n=in.read(buf))!=-1){
                        if(downloadCancelled)
                            throw new Exception("cancelled");
                        fos.write(buf,0,n); done+=n;
                        if(done>100L*1024*1024) throw new Exception("too large");
                        if(total>0&&cb!=null){
                            int pct=(int)(done*100/total);
                            if(pct!=lastPct){ lastPct=pct; cb.onProgress(pct); }
                        }
                    }
                }
                String err=verify(app,out);
                if(err!=null){ out.delete(); if(cb!=null)cb.onDone(null,err); return; }
                if(cb!=null) cb.onDone(out,null);
            }catch(Exception e){
                if(outFile!=null) outFile.delete(); // no partial APK
                String em=e.getMessage();
                if(cb!=null) cb.onDone(null,downloadCancelled
                    ?(bn?"Download বাতিল করা হয়েছে।":"Download cancelled.")
                    :(em!=null&&(em.contains("HTTP")||em.contains("404")||em.contains("GitHub"))?em
                    :e instanceof java.io.IOException&&em!=null&&em.toLowerCase().contains("space")
                        ?(bn?"ফোনে জায়গা নেই — কিছু জায়গা খালি করে আবার চেষ্টা করুন।":"Not enough storage — free some space and try again.")
                    :(bn?"Download করা যায়নি। Internet দেখে আবার চেষ্টা করুন।"
                        :"Download failed. Check internet and try again.")));
            }finally{
                activeDownload=null; DOWNLOADING.set(false);
            }
        },"update-download").start();
    }
    private static String verify(Context app,File apk){
        boolean bn=Prefs.bn(app);
        try{
            // exact size from the GitHub release asset
            long expectedSize=Prefs.sp(app).getLong("pending_size",0);
            if(expectedSize>0&&apk.length()!=expectedSize)
                return bn?"Download করা File-এর Size মিলেনি। আবার চেষ্টা করুন।"
                         :"Downloaded file size does not match. Try again.";
            if(apk.length()<10000)
                return bn?"Download করা File ঠিক নেই। আবার চেষ্টা করুন।"
                         :"Downloaded file looks incomplete. Try again.";
            // SHA-256 digest from GitHub when provided ("sha256:...")
            String digest=Prefs.sp(app).getString("pending_digest","");
            if(digest.startsWith("sha256:")){
                MessageDigest md=MessageDigest.getInstance("SHA-256");
                try(InputStream in=new java.io.FileInputStream(apk)){
                    byte[] buf=new byte[16384]; int n;
                    while((n=in.read(buf))!=-1) md.update(buf,0,n);
                }
                StringBuilder hex=new StringBuilder();
                for(byte b:md.digest()) hex.append(String.format("%02x",b));
                if(!hex.toString().equalsIgnoreCase(digest.substring(7)))
                    return bn?"Download করা File ঠিক নেই (SHA-256 মিলেনি)। আবার চেষ্টা করুন।"
                             :"Downloaded file failed SHA-256 check. Try again.";
            }
            PackageManager pm=app.getPackageManager();
            int certFlag=Build.VERSION.SDK_INT>=28
                ?PackageManager.GET_SIGNING_CERTIFICATES
                :PackageManager.GET_SIGNATURES;
            PackageInfo info=pm.getPackageArchiveInfo(apk.getAbsolutePath(),certFlag);
            if(info==null||!app.getPackageName().equals(info.packageName))
                return bn?"এই File এই App-এর Update নয়।"
                         :"This file is not an update for this app.";
            long newCode=Build.VERSION.SDK_INT>=28?info.getLongVersionCode()
                :info.versionCode;
            PackageInfo cur=pm.getPackageInfo(app.getPackageName(),certFlag);
            long curCode=Build.VERSION.SDK_INT>=28?cur.getLongVersionCode()
                :cur.versionCode;
            if(newCode<=curCode)
                return bn?"এই Version নতুন নয়।":"This version is not newer.";
            // versionName must match the release tag we offered
            String pending=pendingVersion(app);
            if(!pending.isEmpty()&&info.versionName!=null
                    &&cmpVersion(info.versionName,pending)!=0)
                return bn?"Update-এর Version মিলেনি — Install করা হবে না।"
                         :"Update version does not match the release.";
            // Same signer required for in-place update.
            java.util.Set<String> a=certHashes(info),b=certHashes(cur);
            if(a.isEmpty()||b.isEmpty()
                    ||java.util.Collections.disjoint(a,b))
                return bn?"Update-এর Signature মিলেনি — Install করা যাবে না।"
                         :"Update signature does not match — cannot install.";
            return null;
        }catch(Exception e){
            return bn?"Update File যাচাই করা যায়নি।"
                     :"Could not verify the update file.";
        }
    }
    private static java.util.Set<String> certHashes(PackageInfo info){
        java.util.Set<String> out=new java.util.HashSet<>();
        try{
            Signature[] sigs=null;
            if(Build.VERSION.SDK_INT>=28){
                if(info.signingInfo!=null)
                    sigs=info.signingInfo.getApkContentsSigners();
            }else{
                sigs=info.signatures; // Android 8 path
            }
            if(sigs!=null) for(Signature s:sigs){
                MessageDigest md=MessageDigest.getInstance("SHA-256");
                StringBuilder hex=new StringBuilder();
                for(byte b:md.digest(s.toByteArray()))
                    hex.append(String.format("%02x",b));
                out.add(hex.toString());
            }
        }catch(Exception ignored){}
        return out;
    }
    /** Launch installer. Returns 0=started, 1=install permission
     *  needed (Settings opened), 2=install file could not be
     *  prepared/started (e.g. copy failed, storage full) — the
     *  caller must not blame permission for case 2. */
    public static int install(Context ctx,File apk){
        if(Build.VERSION.SDK_INT>=26
                &&!ctx.getPackageManager().canRequestPackageInstalls()){
            try{
                ctx.startActivity(new Intent(
                    Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:"+ctx.getPackageName()))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            }catch(Exception ignored){}
            return 1;
        }
        File staged=apk.getParentFile()!=null
            &&apk.getParentFile().getName().equals("updates")
            ?copyToFiles(ctx,apk):apk;
        if(staged==null) return 2; // copy failed; never serve partial
        Uri uri;
        try{
            uri=ShareProvider.uriFor(ctx,staged);
        }catch(Exception e){ return 2; }
        Intent i=new Intent(Intent.ACTION_VIEW);
        i.setDataAndType(uri,"application/vnd.android.package-archive");
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
            |Intent.FLAG_ACTIVITY_NEW_TASK);
        try{ctx.startActivity(i);}catch(Exception e){return 2;}
        return 0;
    }
    /** Stage at files root for ShareProvider; null on any failure
     *  (partial copy deleted, so the installer never sees it). */
    private static File copyToFiles(Context ctx,File apk){
        File dest=new File(ctx.getFilesDir(),ASSET);
        try(InputStream in=new java.io.FileInputStream(apk);
            FileOutputStream out=new FileOutputStream(dest)){
            byte[] buf=new byte[16384]; int n;
            while((n=in.read(buf))!=-1) out.write(buf,0,n);
            out.flush();
        }catch(Exception e){ dest.delete(); return null; }
        if(dest.length()!=apk.length()){ dest.delete(); return null; }
        return dest;
    }
}
