package com.mashrafe.mygamingapp;
import android.content.Context;import android.graphics.*;import android.view.View;
import java.util.List;
public class Views{
 public static class Logo extends View{
  int accent; public Logo(Context c,int accent){super(c);this.accent=accent;}
  protected void onDraw(Canvas cv){super.onDraw(cv);float w=getWidth(),h=getHeight(),s=Math.min(w,h);
   Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   p.setShader(new LinearGradient(0,0,w,h,new int[]{0xFF0B4229,0xFF032116,0xFF120B02},null,Shader.TileMode.CLAMP));cv.drawRoundRect(0,0,w,h,s*0.28f,s*0.28f,p);p.setShader(null);
   p.setColor(0x33FFD700);cv.drawCircle(w*0.82f,h*0.16f,s*0.20f,p);p.setColor(0x2210B981);cv.drawCircle(w*0.14f,h*0.86f,s*0.24f,p);
   p.setColor(accent);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(s*0.05f);
   cv.drawRoundRect(s*0.04f,s*0.04f,w-s*0.04f,h-s*0.04f,s*0.24f,s*0.24f,p);p.setStyle(Paint.Style.FILL);
   // controller body
   RectF body=new RectF(w*0.11f,h*0.32f,w*0.89f,h*0.68f);
   p.setShader(new LinearGradient(body.left,body.top,body.right,body.bottom,new int[]{0xFFFFF3C4,0xFFFFD700,0xFFB8860B},null,Shader.TileMode.CLAMP));cv.drawRoundRect(body,s*0.17f,s*0.17f,p);p.setShader(null);
   p.setColor(0xFFFFFFFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(s*0.035f);
   cv.drawRoundRect(body,s*0.17f,s*0.17f,p);p.setStyle(Paint.Style.FILL);
   p.setColor(0xFF07301E);RectF inner=new RectF(w*0.16f,h*0.37f,w*0.84f,h*0.63f);cv.drawRoundRect(inner,s*0.12f,s*0.12f,p);
   // dpad
   p.setColor(0xFFFFFFFF);float cx=w*0.32f,cy=h*0.5f,u=s*0.065f;
   cv.drawRect(cx-u,cy-3*u,cx+u,cy+3*u,p);cv.drawRect(cx-3*u,cy-u,cx+3*u,cy+u,p);
   // buttons
   int[] cols={0xFF10B981,0xFFFB7185,0xFF38BDF8,0xFFFFF8E7};
   float[][] pts={{0.68f,0.43f},{0.76f,0.5f},{0.60f,0.5f},{0.68f,0.57f}};
   for(int i=0;i<4;i++){p.setColor(cols[i]);cv.drawCircle(w*pts[i][0],h*pts[i][1],s*0.058f,p);p.setColor(0xFFFFFFFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(s*0.02f);cv.drawCircle(w*pts[i][0],h*pts[i][1],s*0.058f,p);p.setStyle(Paint.Style.FILL);}
   // M
   p.setColor(accent);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(s*0.055f);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
   Path m=new Path();m.moveTo(w*0.38f,h*0.28f);m.lineTo(w*0.5f,h*0.16f);m.lineTo(w*0.62f,h*0.28f);cv.drawPath(m,p);
  }
 }
 public static class Bars extends View{
  List<String> labels;List<Integer> values;int accent,textCol,mutedCol;boolean bn;long startMs=0;
  public Bars(Context c,List<String> l,List<Integer> v,int a,int t,int m,boolean bn){super(c);labels=l;values=v;accent=a;textCol=t;mutedCol=m;this.bn=bn;}
  protected void onMeasure(int w,int h){setMeasuredDimension(MeasureSpec.getSize(w),dp(170));}
  int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
  protected void onDraw(Canvas cv){super.onDraw(cv);if(startMs==0)startMs=System.currentTimeMillis();float anim=Math.min(1f,(System.currentTimeMillis()-startMs)/650f);anim=1f-(1f-anim)*(1f-anim);Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   int max=1;for(int v:values)max=Math.max(max,v);
   float W=getWidth(),H=getHeight(),base=H-dp(32),top=dp(24);
   p.setColor(mutedCol);p.setStrokeWidth(dp(1));cv.drawLine(dp(8),base,W-dp(8),base,p);
   int n=Math.max(1,values.size());float slot=(W-dp(16))/n,bw=Math.min(dp(46),slot*0.55f);
   p.setTextAlign(Paint.Align.CENTER);
   for(int i=0;i<values.size();i++){float cx=dp(8)+slot*i+slot/2;float bh=(base-top)*values.get(i)/max*anim;
    int[] cols={0xFF10B981,0xFFA78BFA,0xFF38BDF8,0xFFF59E0B};p.setShader(new LinearGradient(0,base-bh,0,base,cols[i%cols.length],accent,Shader.TileMode.CLAMP));float drawH=Math.max(bh,dp(3));
    RectF r=new RectF(cx-bw/2,base-drawH,cx+bw/2,base);cv.drawRoundRect(r,dp(8),dp(8),p);p.setShader(null);
    p.setColor(textCol);p.setTextSize(dp(13));p.setTypeface(Typeface.DEFAULT_BOLD);
    cv.drawText(Prefs.num(getContext(),String.valueOf(values.get(i))),cx,base-Math.max(bh,dp(3))-dp(6),p);
    p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(dp(11));p.setColor(textCol);
    String label=labels.get(i);
    while(p.measureText(label)>slot-4&&label.length()>3)label=label.substring(0,label.length()-1);
    cv.drawText(label,cx,H-dp(11),p);}
  }
 }

 public static class Confetti extends View{
  java.util.Random r=new java.util.Random(42);float[][] parts=new float[150][5];long start=0;
  static final int[] COLS={0xFFD4AF37,0xFF10B981,0xFF38BDF8,0xFFFB7185,0xFFA78BFA,0xFFFFF8E7};
  int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
  public Confetti(Context c){super(c);for(int i=0;i<parts.length;i++){parts[i][0]=r.nextFloat();parts[i][1]=-r.nextFloat();parts[i][2]=0.25f+r.nextFloat()*0.6f;parts[i][3]=r.nextFloat()*360;parts[i][4]=i%COLS.length;}}
  protected void onMeasure(int w,int h){setMeasuredDimension(MeasureSpec.getSize(w),dp(128));}
  protected void onDraw(Canvas cv){super.onDraw(cv);if(start==0)start=System.currentTimeMillis();
   float t=(System.currentTimeMillis()-start)/1000f;Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   int alpha=t>3?Math.max(0,(int)(255*(4-t))):255;
   for(float[] a:parts){float y=((a[1]+t*a[2])%1.2f)*getHeight();float x=a[0]*getWidth()+ (float)Math.sin(t*3+a[3])*dp(8);
    p.setColor(COLS[(int)a[4]]);p.setAlpha(alpha);cv.save();cv.translate(x,y);cv.rotate(a[3]+t*180);
    if(((int)a[4])%3==0)cv.drawCircle(0,0,dp(4.5f),p);else if(((int)a[4])%3==1)cv.drawRect(-dp(6),-dp(2.5f),dp(6),dp(2.5f),p);else{Path star=new Path();star.moveTo(0,-dp(5));star.lineTo(dp(2),-dp(1));star.lineTo(dp(5),0);star.lineTo(dp(2),dp(2));star.lineTo(0,dp(5));star.lineTo(-dp(2),dp(2));star.lineTo(-dp(5),0);star.lineTo(-dp(2),-dp(1));star.close();cv.drawPath(star,p);}cv.restore();}
   if(t<4)postInvalidateDelayed(16);}
 }
}
