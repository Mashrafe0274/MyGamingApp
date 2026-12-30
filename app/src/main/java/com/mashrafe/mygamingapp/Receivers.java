package com.mashrafe.mygamingapp;
import android.content.*;
public class Receivers{
 public static class Boot extends BroadcastReceiver{public void onReceive(Context c,Intent i){Prefs.scheduleUpdate(c,true);}}
 public static class Update extends BroadcastReceiver{public void onReceive(Context c,Intent i){
  final PendingResult pr=goAsync();final Context app=c.getApplicationContext();
  Prefs.sp(app).edit().remove("next_update_alarm").apply();
  new Thread(()->{try{if(Prefs.autoUpdate(app))UpdateChecker.checkSync(app,false,null);}catch(Exception ignored){}
   finally{Prefs.scheduleUpdate(app,true);try{pr.finish();}catch(Exception ignored){}}},"bg-update").start();}}
}
