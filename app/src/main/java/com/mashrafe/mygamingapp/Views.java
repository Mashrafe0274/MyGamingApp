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
  public Bars(Context c,List<String> l,List<Integer> v,int a,int t,int m,boolean bn){
   super(c);labels=l;values=v;accent=a;textCol=t;mutedCol=m;this.bn=bn;
   StringBuilder cd=new StringBuilder(bn?"সেরা Score-এর Graph: ":"Best scores graph: ");
   for(int i=0;i<labels.size()&&i<values.size();i++)
    cd.append(labels.get(i)).append(' ').append(Prefs.num(c,String.valueOf(values.get(i)))).append(", ");
   setContentDescription(cd.toString());}
  protected void onMeasure(int w,int h){setMeasuredDimension(MeasureSpec.getSize(w),dp(238));}
  int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
  /** Nice axis ceiling: 4 grid steps of 1/2/5 x 10^k covering max. */
  static int axisStep(int max){
   if(max<=0)return 25;
   double raw=max/4.0,mag=Math.pow(10,Math.floor(Math.log10(raw))),norm=raw/mag;
   int step=(int)(mag*(norm<=1?1:norm<=2?2:norm<=5?5:10));
   return Math.max(1,step);}
  protected void onDraw(Canvas cv){super.onDraw(cv);
   if(startMs==0)startMs=System.currentTimeMillis();
   float anim=Math.min(1f,(System.currentTimeMillis()-startMs)/650f);
   anim=1f-(1f-anim)*(1f-anim);
   if(anim<1f)postInvalidateDelayed(16);
   Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   int max=0;for(int v:values)max=Math.max(max,v);
   int step=axisStep(max),axisMax=step*4;
   float W=getWidth(),H=getHeight();
   // Plot area: left room for Y labels, top for value labels,
   // bottom for two-line X labels.
   p.setTextSize(dp(11));p.setTypeface(Typeface.DEFAULT_BOLD);
   float yLabelW=p.measureText(Prefs.num(getContext(),String.valueOf(axisMax)));
   float left=dp(10)+yLabelW+dp(8),right=W-dp(10),top=dp(26),base=H-dp(44);
   // Gridlines + Y-axis scale values (0 .. axisMax, labelled)
   for(int i=0;i<=4;i++){float y=base-(base-top)*i/4f;int val=step*i;
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(i==0?2:1));
    p.setColor(mutedCol);p.setAlpha(i==0?255:110);
    if(i>0)p.setPathEffect(new DashPathEffect(new float[]{dp(5),dp(5)},0));
    cv.drawLine(left,y,right,y,p);p.setPathEffect(null);p.setAlpha(255);
    p.setStyle(Paint.Style.FILL);p.setColor(mutedCol);
    p.setTextAlign(Paint.Align.RIGHT);p.setTextSize(dp(11));
    p.setTypeface(Typeface.DEFAULT_BOLD);
    cv.drawText(Prefs.num(getContext(),String.valueOf(val)),left-dp(7),y+dp(4),p);}
   // Axis lines (L shape)
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));p.setColor(mutedCol);
   cv.drawLine(left,top-dp(6),left,base,p);
   p.setStyle(Paint.Style.FILL);
   int n=Math.max(1,values.size());
   float slot=(right-left)/n,bw=Math.min(dp(52),slot*0.56f);
   int[][] grads={{0xFF6EE7B7,0xFF059669},{0xFFC4B5FD,0xFF7C3AED},
    {0xFF7DD3FC,0xFF0284C7},{0xFFFFF3C4,0xFFD97706}};
   p.setTextAlign(Paint.Align.CENTER);
   for(int i=0;i<values.size();i++){
    float cx=left+slot*i+slot/2;int v=Math.max(0,values.get(i));
    float bh=(base-top)*(float)v/axisMax*anim;
    if(v>0){float drawH=Math.max(bh,dp(7)); // tiny values stay visible
     int[] g=grads[i%grads.length];
     p.setShader(new LinearGradient(0,base-drawH,0,base,g[0],g[1],Shader.TileMode.CLAMP));
     RectF r=new RectF(cx-bw/2,base-drawH,cx+bw/2,base);
     cv.drawRoundRect(r,dp(9),dp(9),p);
     cv.drawRect(cx-bw/2,base-dp(9),cx+bw/2,base,p);p.setShader(null);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.5f));
     p.setColor(0xCCFFFFFF);cv.drawRoundRect(r,dp(9),dp(9),p);
     p.setStyle(Paint.Style.FILL);}
    else{ // zero: clear baseline tick, no fake bar
     p.setColor(mutedCol);
     cv.drawRoundRect(new RectF(cx-bw/2,base-dp(4),cx+bw/2,base),dp(2),dp(2),p);}
    // value on top of the bar
    p.setColor(textCol);p.setTextSize(dp(13.5f));p.setTypeface(Typeface.DEFAULT_BOLD);
    cv.drawText(Prefs.num(getContext(),String.valueOf(v)),cx,
     base-Math.max(bh,v>0?dp(7):dp(4))-dp(7),p);
    // X label, wrapped to two lines instead of truncated
    p.setTextSize(dp(11.5f));p.setColor(textCol);
    String label=labels.get(i);
    if(p.measureText(label)<=slot-dp(4))
     cv.drawText(label,cx,H-dp(24),p);
    else{String[] words=label.split(" ");
     String l1="",l2="";
     for(String w:words){if(p.measureText((l1+" "+w).trim())<=slot-dp(4))l1=(l1+" "+w).trim();
      else l2=(l2+" "+w).trim();}
     if(l2.isEmpty()){l2=l1;l1="";}
     cv.drawText(l1,cx,H-dp(26),p);cv.drawText(l2,cx,H-dp(11),p);}}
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

 /** Code-drawn premium game artwork (no flat stock-like tiles). */
 public static class GameArt extends View{
  final String game;final int accent;
  public GameArt(Context c,String game,int accent){super(c);this.game=game;this.accent=accent;
   setContentDescription(game);}
  int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
  static int shade(int c,float f){return Color.rgb(
   Math.min(255,(int)(Color.red(c)*f)),Math.min(255,(int)(Color.green(c)*f)),
   Math.min(255,(int)(Color.blue(c)*f)));}
  static int blend(int a,int b,float f){return Color.rgb(
   (int)(Color.red(a)+(Color.red(b)-Color.red(a))*f),
   (int)(Color.green(a)+(Color.green(b)-Color.green(a))*f),
   (int)(Color.blue(a)+(Color.blue(b)-Color.blue(a))*f));}
  protected void onDraw(Canvas cv){super.onDraw(cv);
   float w=getWidth(),h=getHeight();if(w<4||h<4)return;
   Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   int base="snake".equals(game)?0xFF064E3B:"tictactoe".equals(game)?0xFF123B63:0xFF3B1D05;
   int glow="snake".equals(game)?0xFF34D399:"tictactoe".equals(game)?0xFF38BDF8:0xFFFFB020;
   p.setShader(new LinearGradient(0,0,w,h,new int[]{shade(base,1.35f),base,0xFF020A06},null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(0,0,w,h,dp(16),dp(16),p);p.setShader(null);
   // subtle diagonal light bands + sparkles
   p.setColor(Color.argb(28,255,255,255));p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));
   for(int i=-2;i<7;i++)cv.drawLine(i*w/5f,h,(i+2)*w/5f,0,p);
   p.setStyle(Paint.Style.FILL);
   for(int i=0;i<22;i++){float x=(i*47%100)/100f*w,y=(i*71%100)/100f*h;
    p.setColor(Color.argb(90+(i%4)*35,255,240,190));cv.drawCircle(x,y,dp(i%5==0?1.8f:1f),p);}
   if("racing".equals(game)){
    // perspective road
    Path road=new Path();road.moveTo(w*0.38f,0);road.lineTo(w*0.62f,0);
    road.lineTo(w*0.94f,h);road.lineTo(w*0.06f,h);road.close();
    p.setShader(new LinearGradient(0,0,0,h,new int[]{0xFF263241,0xFF0B1220},null,Shader.TileMode.CLAMP));
    cv.drawPath(road,p);p.setShader(null);
    p.setColor(0xFFFFD700);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));
    cv.drawLine(w*0.38f,0,w*0.06f,h,p);cv.drawLine(w*0.62f,0,w*0.94f,h,p);
    p.setColor(0xE6FFFFFF);p.setStrokeWidth(dp(2.4f));p.setStrokeCap(Paint.Cap.ROUND);
    cv.drawLine(w*0.5f,h*0.05f,w*0.5f,h*0.22f,p);
    cv.drawLine(w*0.5f,h*0.36f,w*0.5f,h*0.58f,p);
    p.setStyle(Paint.Style.FILL);
    drawCar(cv,w*0.5f,h*0.72f,Math.min(w*0.62f,h*0.95f),0xFFDC2626,3,1,0);
    drawCar(cv,w*0.30f,h*0.30f,Math.min(w*0.34f,h*0.48f),0xFF2563EB,0,0,0);
   }else if("snake".equals(game)){
    // checker glow board
    float cell=Math.min(w,h)/5f;
    for(int y=0;y<5;y++)for(int x=0;x<6;x++)if((x+y)%2==0){
     p.setColor(Color.argb(34,255,255,255));
     cv.drawRect(x*cell,y*cell,(x+1)*cell,(y+1)*cell,p);}
    Path body=new Path();body.moveTo(w*0.06f,h*0.78f);
    body.cubicTo(w*0.24f,h*0.30f,w*0.38f,h*0.92f,w*0.55f,h*0.58f);
    body.cubicTo(w*0.68f,h*0.32f,w*0.76f,h*0.42f,w*0.84f,h*0.34f);
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
    p.setColor(Color.argb(90,52,211,153));p.setStrokeWidth(h*0.24f);cv.drawPath(body,p);
    p.setShader(new LinearGradient(0,0,w,0,new int[]{0xFF059669,0xFF34D399,0xFFA3E635},null,Shader.TileMode.CLAMP));
    p.setStrokeWidth(h*0.16f);cv.drawPath(body,p);p.setShader(null);
    p.setColor(0xFFD9F99D);p.setStrokeWidth(h*0.045f);cv.drawPath(body,p);
    p.setStyle(Paint.Style.FILL);
    // head
    float hx=w*0.86f,hy=h*0.32f;
    p.setShader(new RadialGradient(hx-h*0.05f,hy-h*0.07f,h*0.22f,
     new int[]{0xFFA3E635,0xFF16A34A,0xFF065F46},null,Shader.TileMode.CLAMP));
    cv.drawOval(hx-h*0.17f,hy-h*0.13f,hx+h*0.18f,hy+h*0.13f,p);p.setShader(null);
    p.setColor(0xFFFFD700);cv.drawCircle(hx+h*0.05f,hy-h*0.045f,h*0.045f,p);
    p.setColor(0xFF111827);cv.drawOval(hx+h*0.04f,hy-h*0.085f,hx+h*0.065f,hy-h*0.005f,p);
    p.setColor(0xFFEF4444);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));
    cv.drawLine(hx+h*0.17f,hy,hx+h*0.27f,hy,p);
    cv.drawLine(hx+h*0.27f,hy,hx+h*0.33f,hy-h*0.05f,p);
    cv.drawLine(hx+h*0.27f,hy,hx+h*0.33f,hy+h*0.05f,p);p.setStyle(Paint.Style.FILL);
    // golden egg
    float ex=w*0.78f,ey=h*0.76f;
    p.setColor(Color.argb(70,255,215,0));cv.drawCircle(ex,ey,h*0.20f,p);
    p.setShader(new RadialGradient(ex-h*0.04f,ey-h*0.06f,h*0.17f,
     new int[]{0xFFFFF3C4,0xFFFFD700,0xFFB45309},null,Shader.TileMode.CLAMP));
    cv.drawOval(ex-h*0.11f,ey-h*0.15f,ex+h*0.11f,ey+h*0.15f,p);p.setShader(null);
   }else{
    float m=Math.min(w,h)*0.10f,bw=w-2*m,bh=h-2*m;
    p.setColor(Color.argb(55,56,189,248));
    cv.drawRoundRect(m-dp(5),m-dp(5),w-m+dp(5),h-m+dp(5),dp(16),dp(16),p);
    p.setShader(new LinearGradient(0,0,w,h,new int[]{0xFF164E7E,0xFF0B2237},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(m,m,w-m,h-m,dp(14),dp(14),p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setColor(0xFFBAE6FD);p.setStrokeWidth(dp(2.2f));
    cv.drawLine(m+bw/3f,m+dp(5),m+bw/3f,h-m-dp(5),p);
    cv.drawLine(m+2*bw/3f,m+dp(5),m+2*bw/3f,h-m-dp(5),p);
    cv.drawLine(m+dp(5),m+bh/3f,w-m-dp(5),m+bh/3f,p);
    cv.drawLine(m+dp(5),m+2*bh/3f,w-m-dp(5),m+2*bh/3f,p);
    float u=Math.min(bw,bh)*0.105f;
    p.setColor(0xFFFFD700);p.setStrokeWidth(dp(5));
    float x1=m+bw/6f,y1=m+bh/6f;
    cv.drawLine(x1-u,y1-u,x1+u,y1+u,p);cv.drawLine(x1+u,y1-u,x1-u,y1+u,p);
    p.setColor(0xFF38BDF8);
    cv.drawCircle(m+bw/2f,m+bh/2f,u*1.05f,p);
    p.setColor(0xFFFFD700);
    float x2=m+5*bw/6f,y2=m+5*bh/6f;
    cv.drawLine(x2-u,y2-u,x2+u,y2+u,p);cv.drawLine(x2+u,y2-u,x2-u,y2+u,p);
    p.setStyle(Paint.Style.FILL);
   }
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.6f));p.setColor(Color.argb(190,255,215,0));
   cv.drawRoundRect(dp(1),dp(1),w-dp(1),h-dp(1),dp(16),dp(16),p);p.setStyle(Paint.Style.FILL);
  }
  static void drawCar(Canvas cv,float cx,float cy,float w,int color,int type,int design,int sticker){
   // type: 0 sedan 1 hatchback 2 SUV 3 sports 4 muscle 5 pickup
   Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   float h=w*(type==2?0.82f:type==5?0.78f:type==1?0.74f:type==4?0.64f:type==3?0.58f:0.68f);
   float bodyW=w*(type==3?1.02f:type==4?1.0f:type==2?0.96f:0.92f);
   // shadow + wheels
   p.setColor(Color.argb(120,0,0,0));
   cv.save();cv.scale(1f,0.30f,cx,cy+h*0.48f);cv.drawCircle(cx,cy+h*0.48f,w*0.52f,p);cv.restore();
   p.setColor(0xFF05080D);
   float wheelW=w*(type==2||type==5?0.17f:type==4?0.16f:0.13f);
   cv.drawRoundRect(cx-bodyW*0.52f,cy+h*0.10f,cx-bodyW*0.52f+wheelW,cy+h*0.52f,w*0.05f,w*0.05f,p);
   cv.drawRoundRect(cx+bodyW*0.52f-wheelW,cy+h*0.10f,cx+bodyW*0.52f,cy+h*0.52f,w*0.05f,w*0.05f,p);
   p.setColor(0xFF475569);
   cv.drawCircle(cx-bodyW*0.52f+wheelW/2,cy+h*0.39f,w*0.038f,p);
   cv.drawCircle(cx+bodyW*0.52f-wheelW/2,cy+h*0.39f,w*0.038f,p);
   // mirrors
   p.setColor(shade(color,0.62f));
   float mirrorY=cy-h*(type==2||type==5?0.34f:0.28f);
   cv.drawRoundRect(cx-bodyW*0.58f,mirrorY,cx-bodyW*0.46f,mirrorY+h*0.13f,w*0.035f,w*0.035f,p);
   cv.drawRoundRect(cx+bodyW*0.46f,mirrorY,cx+bodyW*0.58f,mirrorY+h*0.13f,w*0.035f,w*0.035f,p);
   // body silhouette per type
   Path body=new Path();
   float roofHalf=bodyW*(type==2?0.40f:type==5?0.38f:type==1?0.37f:type==3?0.30f:type==4?0.34f:0.34f);
   float roofY=cy-h*(type==2?0.52f:type==5?0.50f:type==1?0.48f:type==3?0.42f:0.46f);
   float shoulderY=cy-h*(type==3?0.08f:type==4?0.02f:0.12f);
   body.moveTo(cx-roofHalf,roofY);
   body.quadTo(cx,roofY-h*0.07f,cx+roofHalf,roofY);
   body.quadTo(cx+bodyW*0.52f,shoulderY,cx+bodyW*0.50f,cy+h*0.22f);
   body.lineTo(cx+bodyW*0.47f,cy+h*0.47f);
   body.quadTo(cx+bodyW*0.47f,cy+h*0.54f,cx+bodyW*0.35f,cy+h*0.54f);
   body.lineTo(cx-bodyW*0.35f,cy+h*0.54f);
   body.quadTo(cx-bodyW*0.47f,cy+h*0.54f,cx-bodyW*0.47f,cy+h*0.47f);
   body.lineTo(cx-bodyW*0.50f,cy+h*0.22f);
   body.quadTo(cx-bodyW*0.52f,shoulderY,cx-roofHalf,roofY);body.close();
   p.setShader(new LinearGradient(cx-bodyW/2,cy,cx+bodyW/2,cy,
    new int[]{shade(color,0.42f),blend(color,0xFFFFFFFF,0.42f),color,shade(color,0.78f),shade(color,0.38f)},
    new float[]{0f,0.24f,0.5f,0.78f,1f},Shader.TileMode.CLAMP));
   cv.drawPath(body,p);p.setShader(null);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,w*0.014f));
   p.setColor(Color.argb(130,0,0,0));cv.drawPath(body,p);p.setStyle(Paint.Style.FILL);
   // cabin / bed
   if(type==5){
    // pickup cab + open cargo bed with rails
    p.setShader(new LinearGradient(cx,roofY,cx,cy+h*0.10f,
     new int[]{0xFFBFE3F5,0xFF2C5F82,0xFF0B2237},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(cx-bodyW*0.34f,roofY+h*0.05f,cx+bodyW*0.34f,cy-h*0.12f,w*0.045f,w*0.045f,p);p.setShader(null);
    p.setColor(0xFF0B1220);
    cv.drawRoundRect(cx-bodyW*0.42f,cy-h*0.08f,cx+bodyW*0.42f,cy+h*0.20f,w*0.035f,w*0.035f,p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1.2f,w*0.022f));p.setColor(0xFF94A3B8);
    for(int i=-2;i<=2;i++)cv.drawLine(cx+i*bodyW*0.16f,cy-h*0.05f,cx+i*bodyW*0.16f,cy+h*0.17f,p);
    p.setStyle(Paint.Style.FILL);
   }else{
    Path win=new Path();
    float winTop=roofY+h*0.07f,winBot=cy-h*(type==1?0.02f:type==2?0.10f:0.08f);
    float winHalf=bodyW*(type==2?0.35f:type==1?0.34f:type==3?0.27f:0.31f);
    win.moveTo(cx-winHalf,winTop);win.lineTo(cx+winHalf,winTop);
    win.lineTo(cx+winHalf*1.12f,winBot);win.lineTo(cx-winHalf*1.12f,winBot);win.close();
    p.setShader(new LinearGradient(cx,winTop,cx,winBot,
     new int[]{0xFFBFE3F5,0xFF2C5F82,0xFF0B2237},null,Shader.TileMode.CLAMP));
    cv.drawPath(win,p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setStrokeWidth(w*0.028f);p.setColor(Color.argb(150,255,255,255));
    cv.drawLine(cx-winHalf*0.75f,winTop+h*0.05f,cx-winHalf*0.15f,winBot-h*0.04f,p);
    p.setStyle(Paint.Style.FILL);
    if(type==2){p.setColor(0xFF111827); // SUV roof rails + spare-wheel hint
     cv.drawRoundRect(cx-bodyW*0.38f,roofY-h*0.035f,cx-bodyW*0.29f,roofY+h*0.08f,w*0.025f,w*0.025f,p);
     cv.drawRoundRect(cx+bodyW*0.29f,roofY-h*0.035f,cx+bodyW*0.38f,roofY+h*0.08f,w*0.025f,w*0.025f,p);}
   }
   // spoiler / wing: hatchback small, sports big, muscle ducktail
   if(type==1||type==3||type==4){
    float wingY=type==3?cy-h*0.18f:type==1?cy-h*0.10f:cy+h*0.02f;
    float wingHalf=bodyW*(type==3?0.54f:type==1?0.46f:0.48f);
    p.setColor(0xFF0B1220);
    if(type!=4){cv.drawRect(cx-bodyW*0.30f,wingY,cx-bodyW*0.23f,wingY+h*0.16f,p);
     cv.drawRect(cx+bodyW*0.23f,wingY,cx+bodyW*0.30f,wingY+h*0.16f,p);}
    p.setShader(new LinearGradient(cx-wingHalf,cy,cx+wingHalf,cy,
     new int[]{0xFF0B1220,shade(color,0.85f),0xFF0B1220},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(cx-wingHalf,wingY,cx+wingHalf,wingY+h*(type==4?0.07f:0.10f),w*0.035f,w*0.035f,p);
    p.setShader(null);p.setColor(0xFFFFD700);
    cv.drawRect(cx-wingHalf,wingY,cx-wingHalf+w*0.035f,wingY+h*0.10f,p);
    cv.drawRect(cx+wingHalf-w*0.035f,wingY,cx+wingHalf,wingY+h*0.10f,p);
   }
   // design overlay
   if(design==1){p.setColor(Color.argb(235,255,215,0));
    cv.drawRect(cx-w*0.085f,roofY+h*0.02f,cx-w*0.025f,cy+h*0.30f,p);
    cv.drawRect(cx+w*0.025f,roofY+h*0.02f,cx+w*0.085f,cy+h*0.30f,p);}
   else if(design>=2){p.setTextAlign(Paint.Align.CENTER);p.setTextSize(w*0.30f);
    cv.drawText(design==2?"🔥":design==3?"⭐":"👑",cx,cy+h*0.16f,p);}
   if(sticker>0){String[] st={"","🔥","🌙","🏆","🦁","🌈"};
    p.setTextAlign(Paint.Align.CENTER);p.setTextSize(w*0.24f);
    cv.drawText(st[Math.max(0,Math.min(5,sticker))],cx+bodyW*0.34f,roofY+h*0.10f,p);}
   // tail lights: shape differs by type
   float lightY=cy+h*(type==5?0.24f:0.13f);
   p.setColor(Color.argb(85,239,68,68));
   cv.drawRoundRect(cx-bodyW*0.48f,lightY-h*0.035f,cx+bodyW*0.48f,lightY+h*0.13f,w*0.05f,w*0.05f,p);
   p.setShader(new LinearGradient(cx-bodyW/2,cy,cx+bodyW/2,cy,
    new int[]{0xFF7F1D1D,0xFFFF3B30,0xFFFF6B5E,0xFF991B1B},
    new float[]{0f,0.3f,0.7f,1f},Shader.TileMode.CLAMP));
   if(type==2||type==5){ // vertical lamps
    cv.drawRoundRect(cx-bodyW*0.47f,lightY-h*0.08f,cx-bodyW*0.36f,lightY+h*0.16f,w*0.035f,w*0.035f,p);
    cv.drawRoundRect(cx+bodyW*0.36f,lightY-h*0.08f,cx+bodyW*0.47f,lightY+h*0.16f,w*0.035f,w*0.035f,p);}
   else if(type==4){ // muscle triple bars
    for(int sd=-1;sd<=1;sd+=2)for(int i=0;i<3;i++){
     float lx=cx+sd*bodyW*(0.20f+i*0.11f);
     cv.drawRoundRect(lx-w*0.035f,lightY,lx+w*0.035f,lightY+h*0.10f,w*0.025f,w*0.025f,p);}}
   else cv.drawRoundRect(cx-bodyW*0.46f,lightY,cx+bodyW*0.46f,lightY+h*0.095f,w*0.04f,w*0.04f,p);
   p.setShader(null);
   // bumper/diffuser/exhaust/plate
   p.setColor(0xFF0B1220);
   cv.drawRoundRect(cx-bodyW*0.46f,cy+h*0.38f,cx+bodyW*0.46f,cy+h*0.54f,w*0.045f,w*0.045f,p);
   int exhausts=type==3||type==4?2:1;
   for(int sd=-1;sd<=1;sd+=2)for(int i=0;i<exhausts;i++){
    float ex=cx+sd*w*(0.30f+i*0.11f);
    p.setShader(new RadialGradient(ex,cy+h*0.46f,w*0.045f,
     new int[]{0xFFF3F4F6,0xFF6B7280,0xFF111827},null,Shader.TileMode.CLAMP));
    cv.drawCircle(ex,cy+h*0.46f,w*0.040f,p);p.setShader(null);}
   p.setColor(0xFF0B1220);
   cv.drawRoundRect(cx-w*0.16f,cy+h*0.24f,cx+w*0.16f,cy+h*0.38f,w*0.025f,w*0.025f,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,w*0.012f));p.setColor(0xFFFFD700);
   cv.drawRoundRect(cx-w*0.16f,cy+h*0.24f,cx+w*0.16f,cy+h*0.38f,w*0.025f,w*0.025f,p);
   p.setStyle(Paint.Style.FILL);
  }
 }
 public static class CarPreview extends View{
  final int color,type,design,sticker;
  public CarPreview(Context c,int color,int type,int design,int sticker){
   super(c);this.color=color;this.type=type;this.design=design;this.sticker=sticker;}
  int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
  protected void onDraw(Canvas cv){super.onDraw(cv);
   float w=getWidth(),h=getHeight();if(w<4||h<4)return;
   Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   p.setShader(new LinearGradient(0,0,0,h,new int[]{0xFF123B2A,0xFF071A12},null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(0,0,w,h,dp(12),dp(12),p);p.setShader(null);
   // road trapezoid + centre dashes
   Path road=new Path();road.moveTo(w*0.34f,0);road.lineTo(w*0.66f,0);
   road.lineTo(w*0.96f,h);road.lineTo(w*0.04f,h);road.close();
   p.setColor(0xFF1F2937);cv.drawPath(road,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
   p.setColor(0xFFFFD700);p.setStrokeWidth(dp(1.6f));
   cv.drawLine(w*0.34f,0,w*0.04f,h,p);cv.drawLine(w*0.66f,0,w*0.96f,h,p);
   p.setColor(Color.argb(210,255,255,255));p.setStrokeWidth(dp(2));
   cv.drawLine(w*0.5f,h*0.04f,w*0.5f,h*0.20f,p);
   p.setStyle(Paint.Style.FILL);
   GameArt.drawCar(cv,w*0.5f,h*0.56f,Math.min(w*0.78f,h*1.05f),color,type,design,sticker);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.2f));
   p.setColor(Color.argb(170,255,215,0));
   cv.drawRoundRect(dp(1),dp(1),w-dp(1),h-dp(1),dp(12),dp(12),p);p.setStyle(Paint.Style.FILL);
  }
 }

 public static class SkinPreview extends View{
  final int light,dark;public SkinPreview(Context c,int light,int dark){super(c);this.light=light;this.dark=dark;}
  int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
  protected void onDraw(Canvas cv){super.onDraw(cv);float w=getWidth(),h=getHeight();
   Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   p.setShader(new LinearGradient(0,0,w,h,new int[]{0xFF14532D,0xFF052E1B},null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(0,0,w,h,dp(12),dp(12),p);p.setShader(null);
   float cell=Math.min(w,h)/4f;
   for(int y=0;y<4;y++)for(int x=0;x<6;x++)if((x+y)%2==0){p.setColor(Color.argb(30,255,255,255));cv.drawRect(x*cell,y*cell,(x+1)*cell,(y+1)*cell,p);}
   Path body=new Path();body.moveTo(w*0.08f,h*0.78f);
   body.cubicTo(w*0.28f,h*0.25f,w*0.42f,h*0.92f,w*0.60f,h*0.55f);
   body.cubicTo(w*0.72f,h*0.30f,w*0.80f,h*0.40f,w*0.86f,h*0.34f);
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
   p.setColor(Color.argb(90,Color.red(dark),Color.green(dark),Color.blue(dark)));p.setStrokeWidth(h*0.25f);cv.drawPath(body,p);
   p.setShader(new LinearGradient(0,0,w,0,new int[]{dark,light,dark},null,Shader.TileMode.CLAMP));
   p.setStrokeWidth(h*0.17f);cv.drawPath(body,p);p.setShader(null);
   p.setColor(light);p.setStrokeWidth(h*0.045f);cv.drawPath(body,p);p.setStyle(Paint.Style.FILL);
   float hx=w*0.87f,hy=h*0.33f;
   p.setShader(new RadialGradient(hx-h*0.04f,hy-h*0.05f,h*0.20f,new int[]{light,dark},null,Shader.TileMode.CLAMP));
   cv.drawOval(hx-h*0.16f,hy-h*0.12f,hx+h*0.17f,hy+h*0.12f,p);p.setShader(null);
   p.setColor(0xFFFFD700);cv.drawCircle(hx+h*0.05f,hy-h*0.04f,h*0.042f,p);
   p.setColor(0xFF111827);cv.drawOval(hx+h*0.04f,hy-h*0.075f,hx+h*0.062f,hy-h*0.005f,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.2f));p.setColor(Color.argb(170,255,215,0));
   cv.drawRoundRect(dp(1),dp(1),w-dp(1),h-dp(1),dp(12),dp(12),p);p.setStyle(Paint.Style.FILL);}}
 public static class ThemePreview extends View{
  final int xCol,oCol;public ThemePreview(Context c,int xCol,int oCol){super(c);this.xCol=xCol;this.oCol=oCol;}
  int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
  protected void onDraw(Canvas cv){super.onDraw(cv);float w=getWidth(),h=getHeight();
   Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   p.setShader(new LinearGradient(0,0,w,h,new int[]{0xFF164E7E,0xFF0B2237},null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(0,0,w,h,dp(12),dp(12),p);p.setShader(null);
   float m=Math.min(w,h)*0.12f;
   p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
   p.setColor(Color.argb(190,186,230,253));p.setStrokeWidth(dp(2));
   cv.drawLine(w/3f,m,w/3f,h-m,p);cv.drawLine(2*w/3f,m,2*w/3f,h-m,p);
   cv.drawLine(m,h/3f,w-m,h/3f,p);cv.drawLine(m,2*h/3f,w-m,2*h/3f,p);
   float u=Math.min(w,h)*0.11f;p.setStrokeWidth(dp(5));
   p.setColor(xCol);float x1=w/6f,y1=h/6f;
   cv.drawLine(x1-u,y1-u,x1+u,y1+u,p);cv.drawLine(x1+u,y1-u,x1-u,y1+u,p);
   p.setColor(oCol);cv.drawCircle(w/2f,h/2f,u*1.05f,p);
   p.setColor(xCol);float x2=5*w/6f,y2=5*h/6f;
   cv.drawLine(x2-u,y2-u,x2+u,y2+u,p);cv.drawLine(x2+u,y2-u,x2-u,y2+u,p);
   p.setStrokeWidth(dp(1.2f));p.setColor(Color.argb(170,255,215,0));
   cv.drawRoundRect(dp(1),dp(1),w-dp(1),h-dp(1),dp(12),dp(12),p);p.setStyle(Paint.Style.FILL);}}
}
