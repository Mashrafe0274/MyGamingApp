package com.mashrafe.mygamingapp;
import android.app.*;import android.content.*;import android.content.res.Configuration;import android.os.Build;
import java.text.SimpleDateFormat;import java.util.*;
public class Prefs{
 private static SharedPreferences cachedSp;private static boolean cachedBn=true;
 private static long bnCacheAtMs=0;
 public static SharedPreferences sp(Context c){
  if(cachedSp==null)cachedSp=c.getApplicationContext()
   .getSharedPreferences("settings",Context.MODE_PRIVATE);
  return cachedSp;}
 public static boolean bn(Context c){long n=System.currentTimeMillis();
  if(n-bnCacheAtMs>800){bnCacheAtMs=n;cachedBn=sp(c).getBoolean("bn",true);}
  return cachedBn;}
 public static String themeRaw(Context c){return sp(c).getString("theme","dark");}
 public static String theme(Context c){String t=themeRaw(c);
  if("system".equals(t)){int night=c.getResources().getConfiguration().uiMode
    &Configuration.UI_MODE_NIGHT_MASK;
   return night==Configuration.UI_MODE_NIGHT_YES?"dark":"light";}
  return t;}
 public static int accent(Context c){return sp(c).getInt("accent",0);}
 public static boolean autoUpdate(Context c){return sp(c).getBoolean("auto_update",true);}
 public static boolean notifications(Context c){return sp(c).getBoolean("notifications",true);}
 private static final String[] D={"০","১","২","৩","৪","৫","৬","৭","৮","৯"};
 public static String num(Context c,String s){if(!bn(c)||s==null)return s;StringBuilder b=new StringBuilder();for(char ch:s.toCharArray())b.append(ch>='0'&&ch<='9'?D[ch-'0']:String.valueOf(ch));return b.toString();}
 public static String fmt(Context c,long v){return num(c,String.format(Locale.US,"%,d",v));}
 public static String timeLabel(Context c,long ms){if(ms<=0)return bn(c)?"কখনো নয়":"never";String s=new SimpleDateFormat("d MMM yyyy, h:mm a",bn(c)?new Locale("bn","BD"):Locale.ENGLISH).format(new Date(ms));return num(c,s);}
 public static final String CH_UPDATES="app_updates_silent";
 public static void ensureChannels(Context c){NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(nm==null)return;try{nm.deleteNotificationChannel("app_updates");}catch(Exception ignored){}NotificationChannel ch=new NotificationChannel(CH_UPDATES,bn(c)?"App Update":"App updates",NotificationManager.IMPORTANCE_LOW);ch.setSound(null,null);ch.enableVibration(false);nm.createNotificationChannel(ch);}
 public static boolean canNotify(Context c){if(!notifications(c))return false;if(Build.VERSION.SDK_INT<33)return true;return c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)==android.content.pm.PackageManager.PERMISSION_GRANTED;}
 public static boolean notify(Context c,String channel,int id,String title,String body){if(!canNotify(c))return false;try{ensureChannels(c);Intent open=new Intent(c,MainActivity.class);open.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);PendingIntent pi=PendingIntent.getActivity(c,id,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);Notification n=new Notification.Builder(c,channel).setSmallIcon(android.R.drawable.stat_notify_sync).setContentTitle(title).setContentText(body).setStyle(new Notification.BigTextStyle().bigText(body)).setContentIntent(pi).setAutoCancel(true).setSound(null).setOnlyAlertOnce(true).build();NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(nm==null)return false;nm.notify(id,n);return true;}catch(Exception ignored){return false;}}
 public static void cancelNotification(Context c,int id){try{NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(nm!=null)nm.cancel(id);}catch(Exception ignored){}}
 public static void scheduleAll(Context c){scheduleUpdate(c);}
 public static void scheduleUpdate(Context c){scheduleUpdate(c,false);}
 public static void scheduleUpdate(Context c,boolean force){
  AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(am==null)return;
  PendingIntent pi=PendingIntent.getBroadcast(c,7102,new Intent(c,Receivers.Update.class),
   PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
  if(!autoUpdate(c)){am.cancel(pi);sp(c).edit().remove("next_update_alarm").apply();return;}
  long now=System.currentTimeMillis();
  long existing=sp(c).getLong("next_update_alarm",0);
  // Do not push the alarm forward on every app open, or it would never fire.
  if(!force&&existing>now+30000&&existing<now+20*60000L)return;
  long at=now+15*60000L;
  sp(c).edit().putLong("next_update_alarm",at).apply();
  try{am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);}
  catch(Exception e){try{am.set(AlarmManager.RTC_WAKEUP,at,pi);}catch(Exception ignored){}}}
}
