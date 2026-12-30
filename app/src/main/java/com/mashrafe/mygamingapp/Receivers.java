package com.mashrafe.mygamingapp;
import android.content.*;
public class Receivers{
 public static class Boot extends BroadcastReceiver{public void onReceive(Context c,Intent i){Prefs.scheduleAll(c);}}
 public static class Update extends BroadcastReceiver{public void onReceive(Context c,Intent i){final PendingResult pr=goAsync();final Context app=c.getApplicationContext();new Thread(()->{try{UpdateChecker.check(app,false,null);}catch(Exception ignored){}finally{Prefs.scheduleUpdate(app);try{pr.finish();}catch(Exception ignored){}}},"bg-update").start();}}
}
