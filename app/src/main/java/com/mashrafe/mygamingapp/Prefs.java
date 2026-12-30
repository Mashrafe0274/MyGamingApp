package com.mashrafe.mygamingapp;
import android.app.*;import android.content.*;import android.os.Build;
import java.text.SimpleDateFormat;import java.util.*;
public class Prefs{
 public static SharedPreferences sp(Context c){return c.getSharedPreferences("settings",Context.MODE_PRIVATE);}
 public static boolean bn(Context c){return sp(c).getBoolean("bn",true);}
 public static String theme(Context c){return sp(c).getString("theme","dark");}
 public static int accent(Context c){return sp(c).getInt("accent",0);}
 public static boolean autoUpdate(Context c){return sp(c).getBoolean("auto_update",true);}
 public static boolean notifications(Context c){return sp(c).getBoolean("notifications",true);}
 private static final String[] D={"০","১","২","৩","৪","৫","৬","৭","৮","৯"};
 public static String num(Context c,String s){if(!bn(c)||s==null)return s;StringBuilder b=new StringBuilder();for(char ch:s.toCharArray())b.append(ch>='0'&&ch<='9'?D[ch-'0']:String.valueOf(ch));return b.toString();}
 public static String fmt(Context c,long v){return num(c,String.format(Locale.US,"%,d",v));}
 public static String timeLabel(Context c,long ms){if(ms<=0)return bn(c)?"কখনো নয়":"never";String s=new SimpleDateFormat("d MMM yyyy, h:mm a",bn(c)?new Locale("bn","BD"):Locale.ENGLISH).format(new Date(ms));return num(c,s);}
 public static final String CH_UPDATES="app_updates";
 public static void ensureChannels(Context c){NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(nm==null)return;nm.createNotificationChannel(new NotificationChannel(CH_UPDATES,bn(c)?"App Update":"App updates",NotificationManager.IMPORTANCE_DEFAULT));}
 public static boolean canNotify(Context c){if(!notifications(c))return false;if(Build.VERSION.SDK_INT<33)return true;return c.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)==android.content.pm.PackageManager.PERMISSION_GRANTED;}
 public static void notify(Context c,String channel,int id,String title,String body){if(!canNotify(c))return;try{ensureChannels(c);Intent open=new Intent(c,MainActivity.class);open.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP|Intent.FLAG_ACTIVITY_SINGLE_TOP);PendingIntent pi=PendingIntent.getActivity(c,id,open,PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);Notification n=new Notification.Builder(c,channel).setSmallIcon(android.R.drawable.stat_notify_sync).setContentTitle(title).setContentText(body).setStyle(new Notification.BigTextStyle().bigText(body)).setContentIntent(pi).setAutoCancel(true).build();NotificationManager nm=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);if(nm!=null)nm.notify(id,n);}catch(Exception ignored){}}
 public static void scheduleAll(Context c){scheduleUpdate(c);}
 public static void scheduleUpdate(Context c){AlarmManager am=(AlarmManager)c.getSystemService(Context.ALARM_SERVICE);if(am==null)return;PendingIntent pi=PendingIntent.getBroadcast(c,7102,new Intent(c,Receivers.Update.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);if(autoUpdate(c)){long at=System.currentTimeMillis()+15*60000L;try{am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,at,pi);}catch(Exception e){am.set(AlarmManager.RTC_WAKEUP,at,pi);}}else am.cancel(pi);}
}
