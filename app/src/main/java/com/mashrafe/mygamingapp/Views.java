package com.mashrafe.mygamingapp;
import android.content.Context;import android.graphics.*;import android.view.View;
import android.widget.Button;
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
  static final Paint ART_PAINT=new Paint(Paint.ANTI_ALIAS_FLAG);
  // v10.4 perf: unit-space gradients cached per colour, repositioned
  // with a local matrix — no shader/array allocation per car per frame.
  static final java.util.HashMap<Long,Shader> SHADER_CACHE=new java.util.HashMap<>();
  static final Matrix SHADER_MTX=new Matrix();
  static Shader bodyShader(int color,int kind,float x0,float y0,float sx,float sy){
   long key=((long)color<<3)|kind;Shader sh=SHADER_CACHE.get(key);
   if(sh==null){
    if(kind==0)sh=new LinearGradient(0,0,1,0,
     new int[]{shade(color,0.45f),blend(color,0xFFFFFFFF,0.45f),color,shade(color,0.4f)},
     new float[]{0f,0.35f,0.7f,1f},Shader.TileMode.CLAMP);
    else if(kind==1)sh=new LinearGradient(0,0,0,1,
     new int[]{blend(color,0xFFFFFFFF,0.25f),shade(color,0.7f)},null,Shader.TileMode.CLAMP);
    else if(kind==2)sh=new RadialGradient(0,0,1,
     new int[]{blend(color,0xFFFFFFFF,0.7f),color,shade(color,0.45f)},null,Shader.TileMode.CLAMP);
    else if(kind==3)sh=new LinearGradient(0,0,1,0,
     new int[]{shade(color,0.5f),blend(color,0xFFFFFFFF,0.55f),color,shade(color,0.45f)},
     new float[]{0f,0.35f,0.7f,1f},Shader.TileMode.CLAMP);
    else sh=new LinearGradient(0,0,1,0,
     new int[]{shade(color,0.5f),blend(color,0xFFFFFFFF,0.35f),color,shade(color,0.45f)},
     new float[]{0f,0.3f,0.7f,1f},Shader.TileMode.CLAMP);
    if(SHADER_CACHE.size()>256)SHADER_CACHE.clear();
    SHADER_CACHE.put(key,sh);}
   SHADER_MTX.setScale(sx,sy);SHADER_MTX.postTranslate(x0,y0);
   sh.setLocalMatrix(SHADER_MTX);return sh;}
  static final Path ART_PATH=new Path();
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
   int base="snake".equals(game)?0xFF064E3B:"tictactoe".equals(game)?0xFF123B63:"memory".equals(game)?0xFF3B0764:"runner".equals(game)?0xFF0C3B2E:"parking".equals(game)?0xFF082F49:0xFF3B1D05;
   int glow="snake".equals(game)?0xFF34D399:"tictactoe".equals(game)?0xFF38BDF8:"memory".equals(game)?0xFFC084FC:0xFFFFB020;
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
   }else if("memory".equals(game)){
    // Memory Match: fanned pair cards, one face-down one matched pair
    String[] faces={"\u2605","\u2764","\u2600","\u2666"};
    int[] cols={0xFF7C3AED,0xFFDB2777,0xFFF59E0B,0xFF0284C7};
    float cw=w*0.30f,ch=h*0.62f;
    for(int i=0;i<4;i++){
     float cx=w*(0.20f+i*0.20f),cy=h*0.52f+(i%2==0?-h*0.05f:h*0.05f);
     cv.save();cv.rotate(-14+i*9,cx,cy);
     p.setColor(Color.argb(120,0,0,0));
     cv.drawRoundRect(cx-cw/2+dp(3),cy-ch/2+dp(4),cx+cw/2+dp(3),cy+ch/2+dp(4),dp(9),dp(9),p);
     boolean faceUp=i==1||i==2;
     p.setShader(new LinearGradient(cx-cw/2,cy-ch/2,cx+cw/2,cy+ch/2,
      faceUp?new int[]{0xFFFFFBEB,0xFFFDE68A}:new int[]{cols[i],shade(cols[i],0.45f)},
      null,Shader.TileMode.CLAMP));
     cv.drawRoundRect(cx-cw/2,cy-ch/2,cx+cw/2,cy+ch/2,dp(9),dp(9),p);p.setShader(null);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));
     p.setColor(faceUp?0xFFD4AF37:0xFFFFD700);
     cv.drawRoundRect(cx-cw/2,cy-ch/2,cx+cw/2,cy+ch/2,dp(9),dp(9),p);
     p.setStrokeWidth(dp(1));p.setColor(Color.argb(150,255,255,255));
     cv.drawRoundRect(cx-cw/2+dp(4),cy-ch/2+dp(4),cx+cw/2-dp(4),cy+ch/2-dp(4),dp(6),dp(6),p);
     p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
     p.setTypeface(Typeface.DEFAULT_BOLD);
     if(faceUp){p.setColor(0xFFB45309);p.setTextSize(ch*0.44f);
      cv.drawText(faces[0],cx,cy+ch*0.16f,p);}
     else{p.setColor(0xFFFFF8E7);p.setTextSize(ch*0.40f);
      cv.drawText("?",cx,cy+ch*0.15f,p);}
     cv.restore();}
    // match glow ring around the revealed pair
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2.4f));
    p.setColor(Color.argb(200,255,215,0));
    cv.drawRoundRect(w*0.24f,h*0.10f,w*0.76f,h*0.92f,dp(18),dp(18),p);
    p.setStyle(Paint.Style.FILL);
   }else if("parking".equals(game)){
    // top-down parking lot: bays, parked cars, green target bay
    p.setShader(new LinearGradient(0,0,0,h,new int[]{0xFF334155,0xFF111827},null,Shader.TileMode.CLAMP));cv.drawRect(0,0,w,h,p);p.setShader(null);
    float bw=w*0.20f,bh=h*0.62f,by=h*0.10f;
    int[] cols={0xFF2563EB,0xFFDC2626,0xFFF59E0B,0xFF7C3AED};
    for(int i=0;i<4;i++){float bx=w*0.06f+i*(bw+w*0.025f);
     boolean target=i==2;
     p.setColor(target?0x5534D399:0x22FFFFFF);cv.drawRect(bx,by,bx+bw,by+bh,p);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2.2f));
     p.setColor(target?0xFF34D399:0xE6FFFFFF);cv.drawRect(bx,by,bx+bw,by+bh,p);p.setStyle(Paint.Style.FILL);
     if(target){p.setColor(0xFF34D399);p.setTypeface(Typeface.DEFAULT_BOLD);
      p.setTextAlign(Paint.Align.CENTER);p.setTextSize(h*0.30f);
      cv.drawText("P",bx+bw/2,by+bh*0.62f,p);}
     else drawCar(cv,bx+bw/2,by+bh/2,bw*0.82f,cols[i],0,0,0);}
    // player car below, angled toward the target bay + guide dashes
    p.setColor(0xAA34D399);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(2));
    p.setPathEffect(new DashPathEffect(new float[]{dp(5),dp(4)},0));
    cv.drawLine(w*0.50f,h*0.98f,w*0.565f,by+bh+dp(2),p);p.setPathEffect(null);p.setStyle(Paint.Style.FILL);
    cv.save();cv.rotate(-16,w*0.48f,h*0.86f);
    drawCar(cv,w*0.48f,h*0.86f,w*0.30f,0xFF059669,3,1,0);cv.restore();
   }else if("runner".equals(game)){
    p.setShader(new LinearGradient(0,0,0,h,new int[]{0xFF7EC8F7,0xFFFDE9C8},null,Shader.TileMode.CLAMP));cv.drawRect(0,0,w,h*0.72f,p);p.setShader(null);
    p.setColor(0xFFF59E0B);cv.drawCircle(w*0.82f,h*0.20f,h*0.13f,p);
    p.setColor(0xFF14532D);Path hill=new Path();hill.moveTo(0,h*0.72f);hill.quadTo(w*0.25f,h*0.38f,w*0.52f,h*0.72f);hill.quadTo(w*0.78f,h*0.44f,w,h*0.72f);hill.close();cv.drawPath(hill,p);
    p.setColor(0xFF374151);cv.drawRect(0,h*0.72f,w,h,p);p.setColor(0xFFFFFFFF);
    for(int i=0;i<5;i++)cv.drawRect(w*(0.05f+i*0.22f),h*0.85f,w*(0.16f+i*0.22f),h*0.885f,p);
    // runner figure mid-stride
    float rx=w*0.42f,ry=h*0.52f,u=h/100f;
    p.setColor(0xFFF2C6A0);cv.drawCircle(rx+8*u,ry-24*u,9*u,p);
    p.setColor(0xFF111827);cv.drawArc(rx-1*u,ry-34*u,rx+17*u,ry-16*u,180,180,true,p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeWidth(8*u);p.setColor(0xFF059669);
    cv.drawLine(rx+4*u,ry-14*u,rx-2*u,ry+8*u,p);
    p.setStrokeWidth(6.5f*u);p.setColor(0xFFF2C6A0);
    cv.drawLine(rx+2*u,ry-10*u,rx-14*u,ry+2*u,p);cv.drawLine(rx+2*u,ry-10*u,rx+16*u,ry-2*u,p);
    p.setColor(0xFF1E3A5F);p.setStrokeWidth(7.5f*u);
    cv.drawLine(rx-2*u,ry+8*u,rx+14*u,ry+20*u,p);cv.drawLine(rx+14*u,ry+20*u,rx+12*u,ry+34*u,p);
    cv.drawLine(rx-2*u,ry+8*u,rx-16*u,ry+18*u,p);cv.drawLine(rx-16*u,ry+18*u,rx-24*u,ry+30*u,p);
    p.setStyle(Paint.Style.FILL);p.setColor(0xFFDC2626);
    cv.drawRoundRect(rx+6*u,ry+32*u,rx+20*u,ry+38*u,3*u,3*u,p);cv.drawRoundRect(rx-30*u,ry+28*u,rx-16*u,ry+34*u,3*u,3*u,p);
    p.setColor(0xFFF59E0B);cv.drawCircle(w*0.72f,h*0.58f,h*0.07f,p);cv.drawCircle(w*0.84f,h*0.58f,h*0.07f,p);
    p.setColor(0xFF92400E);cv.drawRect(w*0.66f,h*0.64f,w*0.74f,h*0.72f,p);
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
   drawCar(cv,cx,cy,w,color,type,design,sticker,"");}
  static void drawCar(Canvas cv,float cx,float cy,float w,int color,int type,int design,int sticker,String plate){
   int origType=type;
   // identity vehicles keep their real colours
   if(type==8||type==18)color=0xFFF8FAFC;
   else if(type==9)color=0xFFFACC15;
   else if(type==10)color=0xFFFFFFFF;
   else if(type==22)color=0xFFDC2626;
   else if(type==26)color=0xFFFFD700;
   else if(type==27)color=0xFF164E63;
   else if(type==28)color=0xFFDB2777;
   else if(type==29)color=0xFF006A4E;
   else if(type==30)color=0xFF0F766E;
   else if(type==31)color=0xFF4C1D95;
   Paint p=ART_PAINT;p.reset();p.setFlags(Paint.ANTI_ALIAS_FLAG);
   if(type>=14&&type<=19){ // bikes: elongated top/rear view, real proportions
    float h=w*1.02f;
    // shadow
    p.setColor(Color.argb(110,0,0,0));cv.save();cv.scale(1f,0.28f,cx,cy+h*0.50f);
    cv.drawCircle(cx,cy+h*0.50f,w*0.36f,p);cv.restore();
    // rear tyre (wide, bottom) + tread
    float tyreW=type==16?w*0.15f:type==19?w*0.24f:w*0.20f;
    p.setColor(0xFF05080D);
    cv.drawRoundRect(cx-tyreW/2,cy+h*0.18f,cx+tyreW/2,cy+h*0.54f,tyreW*0.45f,tyreW*0.45f,p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,w*0.018f));
    p.setColor(0xFF374151);
    for(int i=0;i<5;i++){float yy=cy+h*(0.24f+i*0.06f);
     cv.drawLine(cx-tyreW*0.36f,yy,cx+tyreW*0.36f,yy,p);}
    p.setStyle(Paint.Style.FILL);
    // front tyre (narrow, top)
    cv.drawRoundRect(cx-w*0.055f,cy-h*0.52f,cx+w*0.055f,cy-h*0.30f,w*0.05f,w*0.05f,p);
    // handlebar + mirrors + grips
    float barHalf=type==15?w*0.46f:type==16?w*0.34f:w*0.40f;
    float barY=cy-h*0.34f;
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setStrokeWidth(w*0.045f);p.setColor(0xFF1F2937);
    cv.drawLine(cx-barHalf,barY+h*0.05f,cx-w*0.08f,barY,p);
    cv.drawLine(cx+w*0.08f,barY,cx+barHalf,barY+h*0.05f,p);
    p.setStrokeWidth(w*0.07f);p.setColor(0xFF05080D);
    cv.drawLine(cx-barHalf,barY+h*0.05f,cx-barHalf+w*0.10f,barY+h*0.035f,p);
    cv.drawLine(cx+barHalf-w*0.10f,barY+h*0.035f,cx+barHalf,barY+h*0.05f,p);
    p.setStyle(Paint.Style.FILL);p.setColor(0xFF111827);
    cv.drawRoundRect(cx-barHalf-w*0.03f,barY-h*0.10f,cx-barHalf+w*0.09f,barY-h*0.02f,w*0.03f,w*0.03f,p);
    cv.drawRoundRect(cx+barHalf-w*0.09f,barY-h*0.10f,cx+barHalf+w*0.03f,barY-h*0.02f,w*0.03f,w*0.03f,p);
    p.setColor(0xFFBAE6FD);
    cv.drawRoundRect(cx-barHalf-w*0.01f,barY-h*0.085f,cx-barHalf+w*0.07f,barY-h*0.035f,w*0.02f,w*0.02f,p);
    cv.drawRoundRect(cx+barHalf-w*0.07f,barY-h*0.085f,cx+barHalf+w*0.01f,barY-h*0.035f,w*0.02f,w*0.02f,p);
    // fuel tank / scooter body
    p.setShader(bodyShader(color,0,cx-w*0.25f,cy,w*0.5f,1f));
    if(type==16){ // scooter: leg shield + floorboard + rounded rear
     cv.drawRoundRect(cx-w*0.20f,cy-h*0.38f,cx+w*0.20f,cy-h*0.05f,w*0.10f,w*0.10f,p);
     cv.drawRoundRect(cx-w*0.26f,cy+h*0.02f,cx+w*0.26f,cy+h*0.34f,w*0.12f,w*0.12f,p);
    }else if(type==14){ // sports: pointed fairing
     Path fair=ART_PATH;fair.reset();fair.moveTo(cx,cy-h*0.46f);
     fair.quadTo(cx+w*0.30f,cy-h*0.20f,cx+w*0.22f,cy+h*0.10f);
     fair.lineTo(cx-w*0.22f,cy+h*0.10f);
     fair.quadTo(cx-w*0.30f,cy-h*0.20f,cx,cy-h*0.46f);fair.close();
     cv.drawPath(fair,p);
    }else cv.drawRoundRect(cx-w*0.24f,cy-h*0.36f,cx+w*0.24f,cy+h*0.12f,w*0.12f,w*0.12f,p);
    p.setShader(null);
    // seat
    p.setColor(0xFF111827);
    cv.drawRoundRect(cx-w*0.17f,cy+h*0.08f,cx+w*0.17f,cy+h*0.30f,w*0.08f,w*0.08f,p);
    // rider: torso, arms to grips, legs
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setStrokeWidth(w*0.11f);p.setColor(shade(color,0.55f));
    cv.drawLine(cx-w*0.14f,cy-h*0.12f,cx-barHalf+w*0.05f,barY+h*0.04f,p);
    cv.drawLine(cx+w*0.14f,cy-h*0.12f,cx+barHalf-w*0.05f,barY+h*0.04f,p);
    p.setStrokeWidth(w*0.12f);p.setColor(0xFF1E3A5F);
    cv.drawLine(cx-w*0.12f,cy+h*0.10f,cx-w*0.30f,cy+h*0.30f,p);
    cv.drawLine(cx+w*0.12f,cy+h*0.10f,cx+w*0.30f,cy+h*0.30f,p);
    p.setStyle(Paint.Style.FILL);
    p.setShader(bodyShader(color,1,cx,cy-h*0.22f,1f,h*0.38f));
    cv.drawRoundRect(cx-w*0.20f,cy-h*0.20f,cx+w*0.20f,cy+h*0.14f,w*0.10f,w*0.10f,p);
    p.setShader(null);
    // helmet with visor stripe (small, not a chick head)
    p.setShader(bodyShader(color,2,cx-w*0.05f,cy-h*0.34f,w*0.20f,w*0.20f));
    cv.drawCircle(cx,cy-h*0.28f,w*0.155f,p);p.setShader(null);
    p.setColor(0xFF0B2237);
    cv.drawRoundRect(cx-w*0.14f,cy-h*0.34f,cx+w*0.14f,cy-h*0.27f,w*0.04f,w*0.04f,p);
    p.setColor(0xFFFFFFFF);
    cv.drawRect(cx-w*0.025f,cy-h*0.435f,cx+w*0.025f,cy-h*0.20f,p);
    // exhaust pipe (side) + tail light + plate
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setStrokeWidth(w*0.07f);p.setColor(0xFF9CA3AF);
    cv.drawLine(cx+w*0.16f,cy+h*0.22f,cx+w*0.30f,cy+h*0.44f,p);
    p.setStyle(Paint.Style.FILL);p.setColor(0xFF111827);
    cv.drawCircle(cx+w*0.30f,cy+h*0.44f,w*0.045f,p);
    p.setColor(0xFFEF4444);
    cv.drawRoundRect(cx-w*0.11f,cy+h*0.34f,cx+w*0.11f,cy+h*0.42f,w*0.03f,w*0.03f,p);
    p.setColor(0xFFFFFFFF);
    cv.drawRoundRect(cx-w*0.16f,cy+h*0.44f,cx+w*0.16f,cy+h*0.53f,w*0.02f,w*0.02f,p);
    if(plate!=null&&!plate.isEmpty()){p.setColor(0xFF111827);
     p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
     p.setTextSize(w*0.075f);cv.drawText(plate,cx,cy+h*0.505f,p);
     p.setTypeface(Typeface.DEFAULT);}
    // type details
    if(type==15){p.setColor(shade(color,0.6f)); // cruiser saddlebags
     cv.drawRoundRect(cx-w*0.44f,cy+h*0.14f,cx-w*0.24f,cy+h*0.38f,w*0.05f,w*0.05f,p);
     cv.drawRoundRect(cx+w*0.24f,cy+h*0.14f,cx+w*0.44f,cy+h*0.38f,w*0.05f,w*0.05f,p);}
    if(type==17){p.setColor(0xFFF59E0B); // delivery box behind seat
     cv.drawRoundRect(cx-w*0.34f,cy+h*0.24f,cx+w*0.34f,cy+h*0.56f,w*0.05f,w*0.05f,p);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w*0.025f);p.setColor(0xFF92400E);
     cv.drawRoundRect(cx-w*0.34f,cy+h*0.24f,cx+w*0.34f,cy+h*0.56f,w*0.05f,w*0.05f,p);
     p.setStyle(Paint.Style.FILL);p.setColor(0xFF111827);
     p.setTextAlign(Paint.Align.CENTER);p.setTextSize(w*0.22f);
     cv.drawText("📦",cx,cy+h*0.47f,p);}
    if(type==18){p.setColor(0xFFEF4444);cv.drawCircle(cx-w*0.20f,cy-h*0.50f,w*0.07f,p);
     p.setColor(0xFF3B82F6);cv.drawCircle(cx+w*0.20f,cy-h*0.50f,w*0.07f,p);
     p.setColor(0xFFFFFFFF);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(w*0.13f);
     cv.drawText("POLICE",cx,cy+h*0.02f,p);}
    if(type==19){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w*0.06f);
     p.setColor(shade(color,0.8f)); // high front mudguard
     cv.drawArc(cx-w*0.20f,cy-h*0.62f,cx+w*0.20f,cy-h*0.28f,180,180,false,p);
     p.setStyle(Paint.Style.FILL);p.setColor(0xFFFFFFFF);
     cv.drawRoundRect(cx-w*0.13f,cy-h*0.52f,cx+w*0.13f,cy-h*0.36f,w*0.03f,w*0.03f,p);
     p.setColor(0xFF111827);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(w*0.16f);
     cv.drawText("19",cx,cy-h*0.40f,p);}
    if(type==14){p.setColor(0xFF0B1220); // sports rear winglet
     cv.drawRoundRect(cx-w*0.34f,cy+h*0.26f,cx+w*0.34f,cy+h*0.33f,w*0.03f,w*0.03f,p);}
    return;}
   if(type>=20&&type<=25){ // trucks/bus: big box rear, variant details
    float h=w*0.92f;
    p.setColor(Color.argb(120,0,0,0));cv.save();cv.scale(1f,0.3f,cx,cy+h*0.48f);
    cv.drawCircle(cx,cy+h*0.48f,w*0.52f,p);cv.restore();
    p.setColor(0xFF05080D);
    cv.drawRoundRect(cx-w*0.52f,cy+h*0.22f,cx-w*0.34f,cy+h*0.54f,w*0.05f,w*0.05f,p);
    cv.drawRoundRect(cx+w*0.34f,cy+h*0.22f,cx+w*0.52f,cy+h*0.54f,w*0.05f,w*0.05f,p);
    if(type==21){ // tanker: round tank
     p.setShader(bodyShader(color,3,cx-w/2,cy,w,1f));
     cv.drawOval(cx-w*0.48f,cy-h*0.48f,cx+w*0.48f,cy+h*0.40f,p);p.setShader(null);
     p.setColor(0xFFFFFFFF);p.setTextAlign(Paint.Align.CENTER);p.setTextSize(w*0.24f);
     cv.drawText("⛽",cx,cy+h*0.08f,p);
    }else{
     p.setShader(bodyShader(color,4,cx-w/2,cy,w,1f));
     cv.drawRoundRect(cx-w*0.50f,cy-h*0.50f,cx+w*0.50f,cy+h*0.42f,w*0.05f,w*0.05f,p);
     p.setShader(null);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,w*0.018f));
     p.setColor(Color.argb(120,0,0,0));
     if(type==23){for(int i=0;i<4;i++){float wx=cx-w*0.42f+i*w*0.22f;
       p.setStyle(Paint.Style.FILL);p.setColor(0xFFBAE6FD);
       cv.drawRoundRect(wx,cy-h*0.40f,wx+w*0.17f,cy-h*0.14f,w*0.03f,w*0.03f,p);}
      p.setStyle(Paint.Style.STROKE);p.setColor(Color.argb(120,0,0,0));}
     else if(type==25){p.setStyle(Paint.Style.FILL);p.setColor(0xFF78350F);
       cv.drawOval(cx-w*0.42f,cy-h*0.58f,cx+w*0.42f,cy-h*0.30f,p);
       p.setStyle(Paint.Style.STROKE);p.setColor(Color.argb(140,0,0,0));
       for(int i=1;i<4;i++){float yy=cy-h*0.30f+i*h*0.18f;
       cv.drawLine(cx-w*0.48f,yy,cx+w*0.48f,yy,p);}}
     else{for(int i=1;i<6;i++){float xx=cx-w*0.50f+i*w*0.167f;
       cv.drawLine(xx,cy-h*0.48f,xx,cy+h*0.40f,p);}}
     p.setStyle(Paint.Style.FILL);
     p.setTextAlign(Paint.Align.CENTER);p.setTextSize(w*0.26f);
     cv.drawText(type==22?"🚒":type==23?"🚌":type==24?"📦":type==25?"🏗️":"🚚",cx,cy+h*0.16f,p);
     if(type==22){p.setColor(0xFFEF4444);cv.drawCircle(cx-w*0.28f,cy-h*0.56f,w*0.07f,p);
      p.setColor(0xFF3B82F6);cv.drawCircle(cx+w*0.28f,cy-h*0.56f,w*0.07f,p);}}
    p.setColor(0xFFEF4444);
    cv.drawRoundRect(cx-w*0.48f,cy+h*0.32f,cx-w*0.28f,cy+h*0.42f,w*0.03f,w*0.03f,p);
    cv.drawRoundRect(cx+w*0.28f,cy+h*0.32f,cx+w*0.48f,cy+h*0.42f,w*0.03f,w*0.03f,p);
    p.setColor(0xFF111827);cv.drawRect(cx-w*0.50f,cy+h*0.44f,cx+w*0.50f,cy+h*0.52f,p);
    if(plate!=null&&!plate.isEmpty()){p.setColor(0xFFFFFFFF);
     cv.drawRoundRect(cx-w*0.17f,cy+h*0.445f,cx+w*0.17f,cy+h*0.515f,w*0.02f,w*0.02f,p);
     p.setColor(0xFF111827);p.setTextAlign(Paint.Align.CENTER);
     p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(w*0.075f);
     cv.drawText(plate,cx,cy+h*0.50f,p);p.setTypeface(Typeface.DEFAULT);}
    return;}
   // map new cars onto distinct silhouettes
   type=origType==1?1:origType==2?2:origType==3||origType==12?3:
    origType==4?4:origType==5?5:origType==6?1:0;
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
   Path body=ART_PATH;body.reset();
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
    Path win=ART_PATH;win.reset();
    float winTop=roofY+h*0.07f,winBot=cy-h*(type==1?0.02f:type==2?0.10f:0.08f);
    float winHalf=bodyW*(type==2?0.35f:type==1?0.34f:type==3?0.27f:0.31f);
    win.moveTo(cx-winHalf,winTop);win.lineTo(cx+winHalf,winTop);
    win.lineTo(cx+winHalf*1.12f,winBot);win.lineTo(cx-winHalf*1.12f,winBot);win.close();
    p.setShader(new LinearGradient(cx,winTop,cx,winBot,
     new int[]{0xFFBFE3F5,0xFF2C5F82,0xFF0B2237},null,Shader.TileMode.CLAMP));
    cv.drawPath(win,p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
    p.setStrokeWidth(w*0.028f);p.setColor(Color.argb(150,255,255,255));
    float goff=((origType*37)%5-2)*w*0.03f;
    cv.drawLine(cx-winHalf*0.75f+goff,winTop+h*0.05f,cx-winHalf*0.15f+goff,winBot-h*0.04f,p);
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
    cv.drawText(design==2?"🔥":design==3?"⭐":design==4?"👑":design==5?"🌌":
     design==6?"🇧🇩":"💡",cx,cy+h*0.16f,p);}
   // distinct vehicle details
   p.setTextAlign(Paint.Align.CENTER);
   if(origType==8){p.setColor(0xFFEF4444);cv.drawCircle(cx-w*0.16f,roofY-h*0.06f,w*0.07f,p);
    p.setColor(0xFF3B82F6);cv.drawCircle(cx+w*0.16f,roofY-h*0.06f,w*0.07f,p);
    p.setColor(0xFF111827);p.setTextSize(w*0.15f);
    cv.drawText("POLICE",cx,cy+h*0.20f,p);
    p.setColor(0xFF1D4ED8);cv.drawRect(cx-bodyW*0.46f,cy+h*0.24f,cx+bodyW*0.46f,cy+h*0.30f,p);}
   else if(origType==9){p.setColor(0xFFFFD700);
    cv.drawRoundRect(cx-w*0.16f,roofY-h*0.14f,cx+w*0.16f,roofY-h*0.02f,w*0.03f,w*0.03f,p);
    p.setColor(0xFF111827);p.setTextSize(w*0.11f);cv.drawText("TAXI",cx,roofY-h*0.045f,p);
    for(int i=0;i<6;i++)if(i%2==0)cv.drawRect(cx-bodyW*0.45f+i*bodyW*0.15f,
     cy+h*0.24f,cx-bodyW*0.30f+i*bodyW*0.15f,cy+h*0.32f,p);}
   else if(origType==10){p.setTextSize(w*0.30f);cv.drawText("✚",cx,cy+h*0.10f,p);}
   else if(origType==7){p.setColor(0xFF111827); // convertible open cabin + headrests
    cv.drawRoundRect(cx-bodyW*0.36f,roofY+h*0.04f,cx+bodyW*0.36f,cy-h*0.02f,w*0.05f,w*0.05f,p);
    p.setColor(0xFF7C2D12);
    cv.drawRoundRect(cx-bodyW*0.28f,roofY+h*0.08f,cx-bodyW*0.08f,roofY+h*0.24f,w*0.04f,w*0.04f,p);
    cv.drawRoundRect(cx+bodyW*0.08f,roofY+h*0.08f,cx+bodyW*0.28f,roofY+h*0.24f,w*0.04f,w*0.04f,p);}
   else if(origType==6){p.setColor(0xFFFFFFFF);p.setTextSize(w*0.13f);
    cv.drawText("CITY",cx,cy+h*0.20f,p);}
   else if(origType==11){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w*0.03f);
    p.setColor(0xFFFDE68A);cv.drawLine(cx-bodyW*0.46f,cy+h*0.28f,cx+bodyW*0.46f,cy+h*0.28f,p);
    p.setStyle(Paint.Style.FILL);p.setTextSize(w*0.24f);cv.drawText("👑",cx,cy+h*0.08f,p);}
   else if(origType==12){p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w*0.035f);
    p.setColor(0xFF22D3EE);cv.drawRoundRect(cx-bodyW*0.48f,roofY-h*0.02f,
     cx+bodyW*0.48f,cy+h*0.52f,w*0.07f,w*0.07f,p);p.setStyle(Paint.Style.FILL);
    p.setTextSize(w*0.26f);cv.drawText("⚡",cx,cy+h*0.12f,p);}
   else if(origType==13){p.setColor(0xFFF8FAFC);
    cv.drawCircle(cx-bodyW*0.34f,cy+h*0.18f,w*0.075f,p);
    cv.drawCircle(cx+bodyW*0.34f,cy+h*0.18f,w*0.075f,p);
    p.setColor(0xFF111827);cv.drawCircle(cx-bodyW*0.34f,cy+h*0.18f,w*0.035f,p);
    cv.drawCircle(cx+bodyW*0.34f,cy+h*0.18f,w*0.035f,p);
    p.setColor(0xFFC0C6CE);cv.drawRoundRect(cx-bodyW*0.48f,cy+h*0.42f,
     cx+bodyW*0.48f,cy+h*0.50f,w*0.03f,w*0.03f,p);}
   else if(origType>=26){p.setTextSize(w*0.34f);
    cv.drawText(origType==26?"👑":origType==27?"💡":origType==28?"🌈":
     origType==29?"🇧🇩":origType==30?"🌙":"🕌",cx,cy+h*0.02f,p);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(w*0.025f);
    p.setColor(origType==26?0xFFFFD700:origType==27?0xFF22D3EE:0xFFFFD700);
    cv.drawRoundRect(cx-bodyW*0.52f,roofY-h*0.04f,cx+bodyW*0.52f,cy+h*0.56f,w*0.06f,w*0.06f,p);
    p.setStyle(Paint.Style.FILL);
    if(origType==28){int[] rb={0xFFEF4444,0xFFF59E0B,0xFFFACC15,0xFF22C55E,0xFF3B82F6};
     for(int i=0;i<rb.length;i++){p.setColor(rb[i]);
      cv.drawRect(cx-bodyW*0.44f,cy+h*(0.18f+i*0.045f),
       cx+bodyW*0.44f,cy+h*(0.225f+i*0.045f),p);}}
    if(origType==29){p.setColor(0xFFF42A41);
     cv.drawCircle(cx,cy+h*0.22f,w*0.13f,p);}}
   if(sticker>0){String[] st={"","🔥","🌙","🏆","🦁","🌈","⚡","🐯","🦅","💎"};
    p.setTextAlign(Paint.Align.CENTER);p.setTextSize(w*0.24f);
    cv.drawText(st[Math.max(0,Math.min(9,sticker))],cx+bodyW*0.34f,roofY+h*0.10f,p);}
   // chrome side trim + rear door seams (real-car detail)
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,w*0.014f));
   p.setColor(Color.argb(150,255,255,255));
   cv.drawLine(cx-bodyW*0.47f,cy+h*0.02f,cx-bodyW*0.47f,cy+h*0.34f,p);
   cv.drawLine(cx+bodyW*0.47f,cy+h*0.02f,cx+bodyW*0.47f,cy+h*0.34f,p);
   p.setColor(Color.argb(90,0,0,0));
   cv.drawLine(cx-bodyW*0.38f,cy-h*0.02f,cx-bodyW*0.38f,cy+h*0.34f,p);
   cv.drawLine(cx+bodyW*0.38f,cy-h*0.02f,cx+bodyW*0.38f,cy+h*0.34f,p);
   p.setStyle(Paint.Style.FILL);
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
   if(plate!=null&&!plate.isEmpty()){p.setColor(0xFFFFF3C4);
    p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
    p.setTextSize(w*0.085f);cv.drawText(plate,cx,cy+h*0.345f,p);
    p.setTypeface(Typeface.DEFAULT);}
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
  final int light,dark,idx;
  public SkinPreview(Context c,int light,int dark){this(c,light,dark,0);}
  public SkinPreview(Context c,int light,int dark,int idx){super(c);this.light=light;this.dark=dark;this.idx=idx;}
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
   p.setColor(light);p.setStrokeWidth(h*0.045f);cv.drawPath(body,p);
   if(idx<6){ // preview patterns match in-game skins 0-5
    android.graphics.PathMeasure pm=new android.graphics.PathMeasure(body,false);
    float len=pm.getLength();float[] pos=new float[2];float[] tan=new float[2];
    for(int i=0;i<12;i++){pm.getPosTan(len*(i+0.5f)/12f,pos,tan);
     float tl=Math.max(0.01f,(float)Math.hypot(tan[0],tan[1]));
     float ux=tan[0]/tl,uy=tan[1]/tl,px=-uy,py=ux;float r=h*0.075f;
     if(idx==0&&i%2==0){p.setStyle(Paint.Style.FILL);p.setColor(0xFF14532D);
      Path d=new Path();d.moveTo(pos[0]+ux*r*1.4f,pos[1]+uy*r*1.4f);
      d.lineTo(pos[0]+px*r,pos[1]+py*r);d.lineTo(pos[0]-ux*r*1.4f,pos[1]-uy*r*1.4f);
      d.lineTo(pos[0]-px*r,pos[1]-py*r);d.close();cv.drawPath(d,p);}
     else if(idx==1&&i%2==0){p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
      p.setColor(0xFF7C2D12);p.setStrokeWidth(h*0.045f);
      cv.drawLine(pos[0]-px*r*1.1f,pos[1]-py*r*1.1f,pos[0]+px*r*1.1f,pos[1]+py*r*1.1f,p);}
     else if(idx==2){p.setStyle(Paint.Style.FILL);p.setColor(0xFFE0F2FE);
      cv.drawCircle(pos[0]+px*r*0.55f,pos[1]+py*r*0.55f,r*0.32f,p);
      cv.drawCircle(pos[0]-px*r*0.55f,pos[1]-py*r*0.55f,r*0.32f,p);}
     else if(idx==3){float off=(i%2==0?1:-1)*r*0.5f;
      p.setStyle(Paint.Style.FILL);p.setColor(0xFFFFFFFF);
      cv.drawCircle(pos[0]+px*off,pos[1]+py*off,r*0.42f,p);
      p.setColor(0xFF831843);cv.drawCircle(pos[0]+px*off,pos[1]+py*off,r*0.20f,p);}
     else if(idx==4){p.setStyle(Paint.Style.FILL);p.setColor(0xFFFDE68A);
      cv.drawCircle(pos[0],pos[1],r*0.30f,p);}
     else if(idx==5){p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);
      p.setColor(0xFF92400E);p.setStrokeWidth(h*0.04f);
      cv.drawLine(pos[0]-ux*r-px*r,pos[1]-uy*r-py*r,pos[0]+ux*r,pos[1]+uy*r,p);
      cv.drawLine(pos[0]+ux*r,pos[1]+uy*r,pos[0]-ux*r+px*r,pos[1]-uy*r+py*r,p);}}
    p.setStyle(Paint.Style.STROKE);}
   if(idx>=6){int[] pat=idx==8?new int[]{0xFFEF4444,0xFFF59E0B,0xFFFACC15,0xFF22C55E,0xFF3B82F6,0xFF8B5CF6}:
     idx==9?new int[]{0xFFFDE68A,0xFFF59E0B,0xFFF97316,0xFFDC2626}:
     idx==10?new int[]{0xFFFFFFFF,0xFFBAE6FD,0xFF7DD3FC,0xFF0284C7}:
     idx==11?new int[]{0xFF2E1065,0xFF4C1D95,0xFF7C3AED,0xFF1E1B4B}:
     idx==7?new int[]{0xFF111827,0xFFF8FAFC}:
     new int[]{0xFF374151,0xFF05070D};
    // coloured bands drawn ON the body path itself (never floating dots)
    android.graphics.PathMeasure pm=new android.graphics.PathMeasure(body,false);
    float len=pm.getLength();int bands=14;
    p.setStrokeWidth(h*0.165f);
    for(int i=0;i<bands;i++){p.setColor(pat[i%pat.length]);
     Path seg=new Path();
     pm.getSegment(len*i/bands,len*(i+1)/bands,seg,true);
     cv.drawPath(seg,p);}
    if(idx==11){p.setStyle(Paint.Style.FILL);p.setColor(0xFFFFFFFF);
     float[] pos=new float[2];
     for(int i=0;i<12;i++){pm.getPosTan(len*(i+0.5f)/12f,pos,null);
      cv.drawCircle(pos[0],pos[1],dp(1.6f),p);}
     p.setStyle(Paint.Style.STROKE);}}
   p.setStyle(Paint.Style.FILL);
   float hx=w*0.87f,hy=h*0.33f;
   if(idx==6){p.setStyle(Paint.Style.FILL);p.setColor(0xFF111827);
    cv.drawOval(hx-h*0.34f,hy-h*0.30f,hx+h*0.06f,hy+h*0.30f,p);
    p.setColor(0xFFF8FAFC);
    cv.drawOval(hx-h*0.26f,hy-h*0.21f,hx-h*0.02f,hy+h*0.21f,p);
    p.setColor(0xFF111827);
    cv.drawOval(hx-h*0.20f,hy-h*0.14f,hx-h*0.06f,hy+h*0.14f,p);}
   p.setShader(new RadialGradient(hx-h*0.04f,hy-h*0.05f,h*0.20f,new int[]{light,dark},null,Shader.TileMode.CLAMP));
   cv.drawOval(hx-h*0.16f,hy-h*0.12f,hx+h*0.17f,hy+h*0.12f,p);p.setShader(null);
   p.setColor(0xFFFFD700);cv.drawCircle(hx+h*0.05f,hy-h*0.04f,h*0.042f,p);
   p.setColor(0xFF111827);cv.drawOval(hx+h*0.04f,hy-h*0.075f,hx+h*0.062f,hy-h*0.005f,p);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.2f));p.setColor(Color.argb(170,255,215,0));
   cv.drawRoundRect(dp(1),dp(1),w-dp(1),h-dp(1),dp(12),dp(12),p);p.setStyle(Paint.Style.FILL);}}
 public static class ThemePreview extends View{
  final int xCol,oCol,idx;
  public ThemePreview(Context c,int xCol,int oCol){this(c,xCol,oCol,0);}
  public ThemePreview(Context c,int xCol,int oCol,int idx){super(c);this.xCol=xCol;this.oCol=oCol;this.idx=idx;}
  int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
  protected void onDraw(Canvas cv){super.onDraw(cv);float w=getWidth(),h=getHeight();
   Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   int[] board=idx==5?new int[]{0xFF92400E,0xFF451A03}:idx==6?new int[]{0xFF111827,0xFF312E81}:
    idx==7?new int[]{0xFF1E1B4B,0xFF020617}:idx==8?new int[]{0xFF831843,0xFF14532D}:
    idx==9?new int[]{0xFF006A4E,0xFF022C22}:new int[]{0xFF164E7E,0xFF0B2237};
   p.setShader(new LinearGradient(0,0,w,h,board,null,Shader.TileMode.CLAMP));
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

 /** Memory Match card: fully drawn face/back (no plain emoji button).
     Face = saturated per-icon colour grading + white inner plate +
     large glyph + name label (+ gold/treasure banner when earned).
     Back = themed diamond pattern, gold-ringed "?" medallion and
     MEMORY wordmark, so it reads at any board size/orientation. */
 public static class MemoryCardView extends Button{
  String glyph="",label="",banner="";
  boolean up=false,done=false;
  int c1=0xFF064E3B,c2=0xFF34D399,face1=0xFF7C3AED,face2=0xFFC084FC;
  public MemoryCardView(Context c){super(c);setText("");setAllCaps(false);
   setBackground(null);setPadding(0,0,0,0);setMinHeight(0);setMinWidth(0);
   setSoundEffectsEnabled(false);}
  public void setCard(String glyph,String label,String banner,boolean up,
   boolean done,int c1,int c2,int face1,int face2){
   this.glyph=glyph;this.label=label;this.banner=banner;this.up=up;
   this.done=done;this.c1=c1;this.c2=c2;this.face1=face1;this.face2=face2;
   invalidate();}
  int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
  float fit(Paint p,String text,float size,float maxW){
   p.setTextSize(size);
   while(size>6f&&p.measureText(text)>maxW){size*=0.92f;p.setTextSize(size);}
   return size;}
  protected void onDraw(Canvas cv){
   float w=getWidth(),h=getHeight();if(w<8||h<8)return;
   float s=Math.min(w,h),r=s*0.16f;
   Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);
   // soft shadow
   p.setColor(Color.argb(110,0,0,0));
   cv.drawRoundRect(dp(2),dp(3),w-dp(1),h-dp(1),r,r,p);
   RectF card=new RectF(dp(1),dp(1),w-dp(2),h-dp(3));
   if(up){
    p.setShader(new LinearGradient(0,0,w,h,
     new int[]{face2,face1,GameArt.shade(face1,0.55f)},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(card,r,r,p);p.setShader(null);
    // white inner plate: glyph colours pop on every theme/mode
    float in=Math.max(dp(4),s*0.07f);
    RectF plate=new RectF(card.left+in,card.top+in,card.right-in,card.bottom-in);
    p.setShader(new LinearGradient(0,plate.top,0,plate.bottom,
     new int[]{0xFFFFFFFF,0xFFFFF3D6},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(plate,r*0.75f,r*0.75f,p);p.setShader(null);
    // large distinct glyph, centred above the name label
    p.setColor(0xFF1A1405);
    p.setShadowLayer(dp(2),0,dp(1),Color.argb(90,0,0,0));
    fit(p,glyph,s*0.56f,plate.width()*0.92f);
    float gy=plate.centerY()+s*0.10f;
    cv.drawText(glyph,plate.centerX(),gy,p);
    p.setShadowLayer(0,0,0,0);
    // name label pill (never colour-only identification)
    float lh=Math.max(dp(13),s*0.20f);
    RectF lab=new RectF(plate.left+dp(3),plate.bottom-lh-dp(3),
     plate.right-dp(3),plate.bottom-dp(3));
    p.setColor(done?0xFF14532D:0xFF1F2937);
    cv.drawRoundRect(lab,lh/2,lh/2,p);
    p.setColor(0xFFFFF8E7);
    fit(p,label,lh*0.62f,lab.width()*0.92f);
    cv.drawText(label,lab.centerX(),lab.centerY()+lh*0.22f,p);
    // golden / treasure banner across the top
    if(banner!=null&&!banner.isEmpty()){
     float bh=Math.max(dp(14),s*0.22f);
     RectF ban=new RectF(plate.left+dp(2),plate.top+dp(2),
      plate.right-dp(2),plate.top+bh+dp(2));
     p.setShader(new LinearGradient(ban.left,0,ban.right,0,
      new int[]{0xFFB45309,0xFFFFD700,0xFFB45309},null,Shader.TileMode.CLAMP));
     cv.drawRoundRect(ban,bh/2,bh/2,p);p.setShader(null);
     p.setColor(0xFF2A1503);
     fit(p,banner,bh*0.60f,ban.width()*0.94f);
     cv.drawText(banner,ban.centerX(),ban.centerY()+bh*0.22f,p);}
    // matched check badge
    if(done){
     float bx=card.right-s*0.14f,by=card.top+s*0.14f,br=s*0.115f;
     p.setColor(0xFF16A34A);cv.drawCircle(bx,by,br,p);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(dp(1.5f),s*0.025f));
     p.setColor(0xFFFFFFFF);cv.drawCircle(bx,by,br,p);
     p.setStrokeCap(Paint.Cap.ROUND);
     cv.drawLine(bx-br*0.45f,by,bx-br*0.1f,by+br*0.4f,p);
     cv.drawLine(bx-br*0.1f,by+br*0.4f,bx+br*0.5f,by-br*0.42f,p);
     p.setStyle(Paint.Style.FILL);}
    p.setStyle(Paint.Style.STROKE);
    p.setStrokeWidth(Math.max(dp(2),s*0.035f));
    p.setColor(done?0xFF16A34A:0xFFFFD700);
    cv.drawRoundRect(card,r,r,p);p.setStyle(Paint.Style.FILL);
   }else{
    p.setShader(new LinearGradient(0,0,w,h,
     new int[]{c2,c1,GameArt.shade(c1,0.42f)},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(card,r,r,p);p.setShader(null);
    // diamond pattern, clipped to the card
    cv.save();Path clip=new Path();
    clip.addRoundRect(card,r,r,Path.Direction.CW);cv.clipPath(clip);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(1f,s*0.014f));
    p.setColor(Color.argb(70,255,255,255));
    float step=Math.max(dp(11),s*0.20f);
    for(float x=-h;x<w+h;x+=step){
     cv.drawLine(x,0,x+h,h,p);cv.drawLine(x+h,0,x,h,p);}
    p.setStyle(Paint.Style.FILL);cv.restore();
    // inner gold frame
    float in=Math.max(dp(4),s*0.07f);
    p.setStyle(Paint.Style.STROKE);
    p.setStrokeWidth(Math.max(dp(1.5f),s*0.025f));
    p.setColor(Color.argb(220,255,215,0));
    cv.drawRoundRect(card.left+in,card.top+in,card.right-in,card.bottom-in,
     r*0.7f,r*0.7f,p);p.setStyle(Paint.Style.FILL);
    // "?" medallion
    float cx=w/2f,cy=h*0.44f,mr=s*0.27f;
    p.setColor(Color.argb(90,255,215,0));cv.drawCircle(cx,cy,mr*1.22f,p);
    p.setShader(new RadialGradient(cx-mr*0.3f,cy-mr*0.35f,mr*1.25f,
     new int[]{0xFF374151,0xFF0B1020},null,Shader.TileMode.CLAMP));
    cv.drawCircle(cx,cy,mr,p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(Math.max(dp(2),s*0.035f));
    p.setColor(0xFFFFD700);cv.drawCircle(cx,cy,mr,p);
    p.setStyle(Paint.Style.FILL);
    p.setColor(0xFFFFD700);fit(p,"?",mr*1.25f,mr*1.5f);
    cv.drawText("?",cx,cy+mr*0.46f,p);
    // wordmark + corner stars
    p.setColor(0xFFFFF8E7);p.setLetterSpacing(0.18f);
    fit(p,"MEMORY",s*0.15f,w*0.86f);
    cv.drawText("MEMORY",cx,Math.min(h-dp(6),cy+mr+s*0.24f),p);
    p.setLetterSpacing(0f);p.setColor(0xFFFFD700);
    fit(p,"\u2605",s*0.16f,s*0.2f);
    cv.drawText("\u2605",card.left+s*0.16f,card.top+s*0.22f,p);
    cv.drawText("\u2605",card.right-s*0.16f,card.top+s*0.22f,p);
    p.setStyle(Paint.Style.STROKE);
    p.setStrokeWidth(Math.max(dp(2),s*0.035f));p.setColor(0xFFFFD700);
    cv.drawRoundRect(card,r,r,p);p.setStyle(Paint.Style.FILL);
   }
   if(isPressed()){p.setColor(Color.argb(46,255,255,255));
    cv.drawRoundRect(card,r,r,p);}
  }
 }

 public static class MemoryPreview extends View{
  final int c1,c2,idx;
  public MemoryPreview(Context c,int c1,int c2,int idx){super(c);this.c1=c1;this.c2=c2;this.idx=idx;}
  int dp(float v){return (int)(v*getResources().getDisplayMetrics().density+0.5f);}
  protected void onDraw(Canvas cv){super.onDraw(cv);float w=getWidth(),h=getHeight();
   Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   p.setShader(new LinearGradient(0,0,w,h,new int[]{GameArt.shade(c1,0.55f),0xFF0B1020},null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(0,0,w,h,dp(12),dp(12),p);p.setShader(null);
   String[] faces={"\uD83C\uDF4E","\u2605","\uD83D\uDE80"};
   int[] faceCols={0xFFDC2626,0xFFF59E0B,0xFF0284C7};
   float cw=w*0.24f,ch=h*0.66f;
   for(int i=0;i<3;i++){float cx=w*(0.24f+i*0.26f),cy=h*0.52f;
    cv.save();cv.rotate(-10+i*10,cx,cy);
    boolean up=i!=1;
    p.setShader(new LinearGradient(cx-cw/2,cy-ch/2,cx+cw/2,cy+ch/2,
     up?new int[]{0xFFFFFFFF,0xFFFFF3D6}:new int[]{c2,GameArt.shade(c2,0.5f)},null,Shader.TileMode.CLAMP));
    cv.drawRoundRect(cx-cw/2,cy-ch/2,cx+cw/2,cy+ch/2,dp(8),dp(8),p);p.setShader(null);
    p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.8f));p.setColor(0xFFFFD700);
    cv.drawRoundRect(cx-cw/2,cy-ch/2,cx+cw/2,cy+ch/2,dp(8),dp(8),p);
    p.setStyle(Paint.Style.FILL);p.setTextAlign(Paint.Align.CENTER);
    p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(ch*0.42f);
    p.setColor(up?faceCols[i]:0xFFFFF8E7);
    cv.drawText(up?faces[i]:"?",cx,cy+ch*0.15f,p);
    if(i==2){p.setColor(0xFFFFD700);p.setTextSize(ch*0.20f);
     cv.drawText("\u2605",cx,cy-ch*0.30f,p);}cv.restore();}
   if(idx==4){p.setColor(0xFFF42A41);cv.drawCircle(w*0.86f,h*0.20f,dp(7),p);}
   if(idx==7){p.setColor(0xFFFFFFFF);for(int i=0;i<14;i++)
    cv.drawCircle((i*37%100)/100f*w,(i*53%100)/100f*h,dp(1.4f),p);}
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1.2f));
   p.setColor(Color.argb(170,255,215,0));
   cv.drawRoundRect(dp(1),dp(1),w-dp(1),h-dp(1),dp(12),dp(12),p);
   p.setStyle(Paint.Style.FILL);}}

 public static class GlyphIcon extends View{
  final int kind,accent;final boolean dark;
  public GlyphIcon(Context c,int kind,int accent,boolean dark){super(c);this.kind=kind;this.accent=accent;this.dark=dark;}
  protected void onDraw(Canvas cv){super.onDraw(cv);float w=getWidth(),h=getHeight(),u=Math.min(w,h)/48f,cx=w/2,cy=h/2;
   Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
   p.setShader(new LinearGradient(0,0,w,h,dark?new int[]{0xFF0E2E20,0xFF071A12}:new int[]{0xFFFFFFFF,0xFFE8F5EE},null,Shader.TileMode.CLAMP));
   cv.drawRoundRect(1,1,w-1,h-1,12*u,12*u,p);p.setShader(null);
   p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.6f*u);p.setColor(0xFF10B981);
   cv.drawRoundRect(1.5f*u,1.5f*u,w-1.5f*u,h-1.5f*u,11*u,11*u,p);p.setStyle(Paint.Style.FILL);
   int em=0xFF059669,gold=0xFFF59E0B,red=0xFFDC2626,blue=0xFF0284C7,ink=dark?0xFFF2F7F4:0xFF10231A;
   p.setColor(em);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);
   Path pa=new Path();
   switch(kind){
    case 1:pa.moveTo(cx-13*u,cy+2*u);pa.lineTo(cx,cy-13*u);pa.lineTo(cx+13*u,cy+2*u);pa.lineTo(cx+9*u,cy+2*u);pa.lineTo(cx+9*u,cy+13*u);pa.lineTo(cx+3*u,cy+13*u);pa.lineTo(cx+3*u,cy+5*u);pa.lineTo(cx-3*u,cy+5*u);pa.lineTo(cx-3*u,cy+13*u);pa.lineTo(cx-9*u,cy+13*u);pa.lineTo(cx-9*u,cy+2*u);pa.close();cv.drawPath(pa,p);break;
    case 2:p.setColor(ink);cv.drawRoundRect(cx-15*u,cy-8*u,cx+15*u,cy+10*u,8*u,8*u,p);p.setColor(dark?0xFF0E2E20:0xFFFFFFFF);
     cv.drawRect(cx-10*u,cy-2*u,cx-4*u,cy+3*u,p);cv.drawRect(cx-8.5f*u,cy-5*u,cx-5.5f*u,cy+6*u,p);
     int[] cc={red,gold,blue,em};float[][] pp={{8,-4},{12,0},{4,0},{8,4}};
     for(int i=0;i<4;i++){p.setColor(cc[i]);cv.drawCircle(cx+pp[i][0]*u,cy+pp[i][1]*u,2.6f*u,p);}break;
    case 3:p.setColor(blue);cv.drawRoundRect(cx-13*u,cy+2*u,cx-5*u,cy+13*u,2*u,2*u,p);p.setColor(em);cv.drawRoundRect(cx-3*u,cy-6*u,cx+5*u,cy+13*u,2*u,2*u,p);p.setColor(gold);cv.drawRoundRect(cx+7*u,cy-12*u,cx+15*u,cy+13*u,2*u,2*u,p);break;
    case 4:p.setColor(blue);cv.drawCircle(cx,cy-6*u,7*u,p);pa.moveTo(cx-12*u,cy+14*u);pa.quadTo(cx,cy-2*u,cx+12*u,cy+14*u);pa.close();cv.drawPath(pa,p);break;
    case 5:p.setColor(ink);for(int i=0;i<8;i++){double a=i*Math.PI/4;cv.save();cv.rotate((float)(a*180/Math.PI),cx,cy);cv.drawRoundRect(cx-3*u,cy-15*u,cx+3*u,cy-8*u,2*u,2*u,p);cv.restore();}
     cv.drawCircle(cx,cy,10*u,p);p.setColor(dark?0xFF0E2E20:0xFFFFFFFF);cv.drawCircle(cx,cy,4.5f*u,p);break;
    case 6:p.setColor(gold);cv.drawRoundRect(cx-9*u,cy-13*u,cx+9*u,cy+4*u,3*u,3*u,p);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3*u);cv.drawArc(cx-16*u,cy-12*u,cx-6*u,cy+2*u,90,180,false,p);cv.drawArc(cx+6*u,cy-12*u,cx+16*u,cy+2*u,-90,180,false,p);p.setStyle(Paint.Style.FILL);
     cv.drawRect(cx-2*u,cy+4*u,cx+2*u,cy+10*u,p);cv.drawRoundRect(cx-8*u,cy+10*u,cx+8*u,cy+14*u,2*u,2*u,p);break;
    case 7:p.setColor(gold);cv.drawCircle(cx,cy,13*u,p);p.setColor(0xFFB45309);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2*u);cv.drawCircle(cx,cy,10*u,p);p.setStyle(Paint.Style.FILL);
     p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(17*u);cv.drawText("C",cx,cy+6*u,p);break;
    case 8:pa.moveTo(cx,cy-15*u);pa.lineTo(cx+12*u,cy-10*u);pa.lineTo(cx+12*u,cy+2*u);pa.quadTo(cx+12*u,cy+11*u,cx,cy+15*u);pa.quadTo(cx-12*u,cy+11*u,cx-12*u,cy+2*u);pa.lineTo(cx-12*u,cy-10*u);pa.close();cv.drawPath(pa,p);
     p.setColor(0xFFFFFFFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3.4f*u);pa.reset();pa.moveTo(cx-6*u,cy);pa.lineTo(cx-1*u,cy+6*u);pa.lineTo(cx+7*u,cy-6*u);cv.drawPath(pa,p);p.setStyle(Paint.Style.FILL);break;
    case 9:p.setColor(red);pa.moveTo(cx,cy+13*u);pa.cubicTo(cx-16*u,cy+2*u,cx-12*u,cy-12*u,cx-5*u,cy-12*u);pa.cubicTo(cx-1*u,cy-12*u,cx,cy-8*u,cx,cy-6*u);pa.cubicTo(cx,cy-8*u,cx+1*u,cy-12*u,cx+5*u,cy-12*u);pa.cubicTo(cx+12*u,cy-12*u,cx+16*u,cy+2*u,cx,cy+13*u);cv.drawPath(pa,p);break;
    case 10:p.setColor(gold);pa.moveTo(cx-9*u,cy+8*u);pa.quadTo(cx-9*u,cy-10*u,cx,cy-12*u);pa.quadTo(cx+9*u,cy-10*u,cx+9*u,cy+8*u);pa.lineTo(cx+12*u,cy+11*u);pa.lineTo(cx-12*u,cy+11*u);pa.close();cv.drawPath(pa,p);cv.drawCircle(cx,cy+14*u,3.4f*u,p);break;
    case 11:p.setColor(0xFF7C3AED);cv.drawRect(cx+5*u,cy-13*u,cx+8*u,cy+8*u,p);pa.moveTo(cx+5*u,cy-13*u);pa.quadTo(cx+15*u,cy-11*u,cx+14*u,cy-4*u);pa.quadTo(cx+10*u,cy-8*u,cx+5*u,cy-7*u);pa.close();cv.drawPath(pa,p);cv.drawOval(cx-6*u,cy+4*u,cx+8*u,cy+13*u,p);break;
    case 12:p.setColor(red);cv.drawRoundRect(cx-15*u,cy-1*u,cx+15*u,cy+9*u,4*u,4*u,p);pa.moveTo(cx-9*u,cy-1*u);pa.lineTo(cx-5*u,cy-9*u);pa.lineTo(cx+7*u,cy-9*u);pa.lineTo(cx+11*u,cy-1*u);pa.close();cv.drawPath(pa,p);
     p.setColor(0xFFBAE6FD);cv.drawRoundRect(cx-5*u,cy-7*u,cx+6*u,cy-2*u,2*u,2*u,p);p.setColor(0xFF111827);cv.drawCircle(cx-9*u,cy+10*u,4.4f*u,p);cv.drawCircle(cx+9*u,cy+10*u,4.4f*u,p);p.setColor(0xFFF8FAFC);cv.drawCircle(cx-9*u,cy+10*u,1.8f*u,p);cv.drawCircle(cx+9*u,cy+10*u,1.8f*u,p);break;
    case 13:p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(7*u);p.setColor(em);pa.moveTo(cx-13*u,cy+10*u);pa.cubicTo(cx-4*u,cy-8*u,cx+4*u,cy+10*u,cx+10*u,cy-6*u);cv.drawPath(pa,p);p.setStyle(Paint.Style.FILL);
     cv.drawCircle(cx+11*u,cy-8*u,5.5f*u,p);p.setColor(0xFFFFFFFF);cv.drawCircle(cx+12.5f*u,cy-9.5f*u,1.7f*u,p);p.setColor(red);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f*u);cv.drawLine(cx+16*u,cy-8*u,cx+20*u,cy-8*u,p);p.setStyle(Paint.Style.FILL);break;
    case 14:p.setColor(0xFFFFFFFF);cv.save();cv.rotate(-8,cx,cy);cv.drawRoundRect(cx-11*u,cy-14*u,cx+5*u,cy+14*u,3*u,3*u,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f*u);p.setColor(em);cv.drawRoundRect(cx-11*u,cy-14*u,cx+5*u,cy+14*u,3*u,3*u,p);p.setStyle(Paint.Style.FILL);p.setColor(red);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(15*u);cv.drawText("A",cx-3*u,cy+5*u,p);cv.restore();
     p.setColor(em);cv.save();cv.rotate(10,cx,cy);cv.drawRoundRect(cx-2*u,cy-14*u,cx+14*u,cy+14*u,3*u,3*u,p);p.setColor(0xFFFFFFFF);p.setTextSize(15*u);cv.drawText("?",cx+6*u,cy+5*u,p);cv.restore();break;
    case 15:p.setColor(gold);cv.drawCircle(cx,cy,8*u,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3*u);for(int i=0;i<8;i++){double a=i*Math.PI/4;cv.drawLine(cx+(float)Math.cos(a)*11*u,cy+(float)Math.sin(a)*11*u,cx+(float)Math.cos(a)*15*u,cy+(float)Math.sin(a)*15*u,p);}p.setStyle(Paint.Style.FILL);break;
    case 16:p.setColor(gold);pa.moveTo(cx+10*u,cy-13*u);pa.cubicTo(cx-6*u,cy-14*u,cx-13*u,cy-4*u,cx-13*u,cy+3*u);pa.cubicTo(cx-13*u,cy+12*u,cx-3*u,cy+15*u,cx+10*u,cy+13*u);pa.cubicTo(cx+1*u,cy+8*u,cx-3*u,cy+2*u,cx-2*u,cy-5*u);pa.cubicTo(cx-1*u,cy-10*u,cx+4*u,cy-12*u,cx+10*u,cy-13*u);cv.drawPath(pa,p);break;
    case 17:p.setColor(blue);cv.drawOval(cx-14*u,cy-10*u,cx+2*u,cy+3*u,p);cv.drawOval(cx-4*u,cy-13*u,cx+14*u,cy+3*u,p);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.6f*u);for(int i=-1;i<=1;i++)cv.drawLine(cx+i*8*u,cy+6*u,cx+i*8*u-3*u,cy+13*u,p);p.setStyle(Paint.Style.FILL);break;
    case 18:p.setColor(0xFFFEF3C7);cv.drawRoundRect(cx-14*u,cy-11*u,cx+14*u,cy+11*u,3*u,3*u,p);p.setColor(em);pa.moveTo(cx-14*u,cy-11*u);pa.lineTo(cx-5*u,cy-11*u);pa.lineTo(cx-5*u,cy+11*u);pa.lineTo(cx-14*u,cy+11*u);pa.close();cv.drawPath(pa,p);p.setColor(0xFFBAE6FD);pa.reset();pa.moveTo(cx+5*u,cy-11*u);pa.lineTo(cx+14*u,cy-11*u);pa.lineTo(cx+14*u,cy+11*u);pa.lineTo(cx+5*u,cy+11*u);pa.close();cv.drawPath(pa,p);p.setColor(red);cv.drawCircle(cx+1*u,cy-2*u,4*u,p);break;
    case 19:p.setColor(gold);cv.drawRoundRect(cx-11*u,cy-1*u,cx+11*u,cy+14*u,3*u,3*u,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(4*u);p.setColor(ink);cv.drawArc(cx-8*u,cy-14*u,cx+8*u,cy+3*u,180,180,false,p);p.setStyle(Paint.Style.FILL);p.setColor(ink);cv.drawCircle(cx,cy+6*u,3.4f*u,p);break;
    case 20:p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5*u);pa.moveTo(cx-12*u,cy);pa.lineTo(cx-3*u,cy+10*u);pa.lineTo(cx+13*u,cy-11*u);cv.drawPath(pa,p);p.setStyle(Paint.Style.FILL);break;
    case 21:pa.moveTo(cx-8*u,cy-13*u);pa.lineTo(cx+13*u,cy);pa.lineTo(cx-8*u,cy+13*u);pa.close();cv.drawPath(pa,p);break;
    case 22:cv.drawRoundRect(cx-11*u,cy-13*u,cx-3*u,cy+13*u,2*u,2*u,p);cv.drawRoundRect(cx+3*u,cy-13*u,cx+11*u,cy+13*u,2*u,2*u,p);break;
    case 23:p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(4.4f*u);cv.drawArc(cx-12*u,cy-12*u,cx+12*u,cy+12*u,-40,300,false,p);p.setStyle(Paint.Style.FILL);pa.moveTo(cx+13*u,cy-13*u);pa.lineTo(cx+14*u,cy-3*u);pa.lineTo(cx+5*u,cy-7*u);pa.close();cv.drawPath(pa,p);break;
    case 24:p.setColor(ink);pa.moveTo(cx-13*u,cy-4*u);pa.lineTo(cx-6*u,cy-4*u);pa.lineTo(cx+3*u,cy-12*u);pa.lineTo(cx+3*u,cy+12*u);pa.lineTo(cx-6*u,cy+4*u);pa.lineTo(cx-13*u,cy+4*u);pa.close();cv.drawPath(pa,p);
     p.setColor(em);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.8f*u);cv.drawArc(cx+2*u,cy-9*u,cx+15*u,cy+9*u,-55,110,false,p);cv.drawArc(cx-1*u,cy-14*u,cx+19*u,cy+14*u,-55,110,false,p);p.setStyle(Paint.Style.FILL);break;
    case 25:p.setColor(blue);cv.drawCircle(cx,cy,14*u,p);p.setColor(0xFFFFFFFF);p.setTextAlign(Paint.Align.CENTER);p.setTypeface(Typeface.DEFAULT_BOLD);p.setTextSize(20*u);cv.drawText("?",cx,cy+7*u,p);break;
    case 26:p.setColor(blue);cv.drawOval(cx-15*u,cy-6*u,cx+1*u,cy+9*u,p);cv.drawOval(cx-6*u,cy-12*u,cx+15*u,cy+9*u,p);p.setColor(0xFFFFFFFF);pa.moveTo(cx,cy-5*u);pa.lineTo(cx+6*u,cy+2*u);pa.lineTo(cx+2*u,cy+2*u);pa.lineTo(cx+2*u,cy+9*u);pa.lineTo(cx-2*u,cy+9*u);pa.lineTo(cx-2*u,cy+2*u);pa.lineTo(cx-6*u,cy+2*u);pa.close();cv.drawPath(pa,p);break;
    case 27:p.setColor(0xFFF8FAFC);cv.drawCircle(cx,cy,14*u,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f*u);p.setColor(0xFFCBD5E1);cv.drawCircle(cx,cy,14*u,p);p.setStyle(Paint.Style.FILL);
     int[] pc={red,gold,em,blue,0xFF7C3AED};for(int i=0;i<5;i++){double a=i*1.256; p.setColor(pc[i]);cv.drawCircle(cx+(float)Math.cos(a)*8*u,cy+(float)Math.sin(a)*8*u,3.6f*u,p);}break;
    case 28:p.setColor(red);cv.drawRoundRect(cx-13*u,cy-4*u,cx+13*u,cy+14*u,3*u,3*u,p);p.setColor(gold);cv.drawRect(cx-2.5f*u,cy-4*u,cx+2.5f*u,cy+14*u,p);cv.drawRoundRect(cx-15*u,cy-11*u,cx+15*u,cy-4*u,2*u,2*u,p);
     p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3*u);cv.drawCircle(cx-6*u,cy-13*u,4.5f*u,p);cv.drawCircle(cx+6*u,cy-13*u,4.5f*u,p);p.setStyle(Paint.Style.FILL);break;
    case 29:p.setColor(red);cv.drawCircle(cx,cy,14*u,p);p.setColor(0xFFFFFFFF);cv.drawCircle(cx,cy,10*u,p);p.setColor(red);cv.drawCircle(cx,cy,6*u,p);p.setColor(0xFFFFFFFF);cv.drawCircle(cx,cy,2.6f*u,p);break;
    case 30:p.setColor(0xFFEA580C);pa.moveTo(cx,cy-15*u);pa.cubicTo(cx+9*u,cy-5*u,cx+13*u,cy+1*u,cx+11*u,cy+8*u);pa.cubicTo(cx+8*u,cy+14*u,cx-8*u,cy+14*u,cx-11*u,cy+8*u);pa.cubicTo(cx-13*u,cy+1*u,cx-6*u,cy-4*u,cx-3*u,cy-9*u);pa.cubicTo(cx-1*u,cy-5*u,cx+1*u,cy-4*u,cx+2*u,cy-1*u);pa.cubicTo(cx+5*u,cy-5*u,cx+2*u,cy-11*u,cx,cy-15*u);cv.drawPath(pa,p);p.setColor(gold);cv.drawOval(cx-5*u,cy+3*u,cx+5*u,cy+13*u,p);break;
    case 31:p.setColor(gold);pa.moveTo(cx+3*u,cy-15*u);pa.lineTo(cx-9*u,cy+3*u);pa.lineTo(cx-1*u,cy+3*u);pa.lineTo(cx-4*u,cy+15*u);pa.lineTo(cx+10*u,cy-3*u);pa.lineTo(cx+2*u,cy-3*u);pa.close();cv.drawPath(pa,p);break;
    case 32:p.setColor(blue);pa.moveTo(cx-13*u,cy-7*u);pa.lineTo(cx-6*u,cy-14*u);pa.lineTo(cx+6*u,cy-14*u);pa.lineTo(cx+13*u,cy-7*u);pa.lineTo(cx,cy+15*u);pa.close();cv.drawPath(pa,p);p.setColor(0xFFBAE6FD);pa.reset();pa.moveTo(cx-13*u,cy-7*u);pa.lineTo(cx+13*u,cy-7*u);pa.lineTo(cx+6*u,cy-14*u);pa.lineTo(cx-6*u,cy-14*u);pa.close();cv.drawPath(pa,p);break;
    case 33:p.setColor(gold);pa.moveTo(cx-14*u,cy+10*u);pa.lineTo(cx-12*u,cy-8*u);pa.lineTo(cx-5*u,cy+1*u);pa.lineTo(cx,cy-13*u);pa.lineTo(cx+5*u,cy+1*u);pa.lineTo(cx+12*u,cy-8*u);pa.lineTo(cx+14*u,cy+10*u);pa.close();cv.drawPath(pa,p);cv.drawRoundRect(cx-14*u,cy+10*u,cx+14*u,cy+14*u,2*u,2*u,p);break;
    case 34:p.setColor(blue);cv.drawRoundRect(cx-12*u,cy-14*u,cx+12*u,cy+14*u,3*u,3*u,p);p.setColor(0xFFFFFFFF);cv.drawRect(cx-8*u,cy-9*u,cx+8*u,cy-5*u,p);cv.drawRect(cx-8*u,cy-1*u,cx+8*u,cy+2*u,p);cv.drawRect(cx-8*u,cy+6*u,cx+4*u,cy+9*u,p);break;
    case 35:p.setColor(ink);cv.drawRoundRect(cx-15*u,cy-9*u,cx+15*u,cy+12*u,4*u,4*u,p);cv.drawRoundRect(cx-6*u,cy-13*u,cx+6*u,cy-9*u,2*u,2*u,p);p.setColor(blue);cv.drawCircle(cx,cy+1*u,7*u,p);p.setColor(0xFFBAE6FD);cv.drawCircle(cx-2*u,cy-1*u,2.6f*u,p);break;
    case 36:p.setColor(ink);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(5*u);cv.drawLine(cx-9*u,cy+11*u,cx+7*u,cy-5*u,p);p.setStyle(Paint.Style.FILL);cv.drawCircle(cx+10*u,cy-9*u,7*u,p);p.setColor(dark?0xFF0E2E20:0xFFFFFFFF);pa.moveTo(cx+10*u,cy-16*u);pa.lineTo(cx+17*u,cy-12*u);pa.lineTo(cx+11*u,cy-6*u);pa.close();cv.drawPath(pa,p);break;
    case 37:p.setColor(0xFFFFFFFF);cv.drawCircle(cx,cy,14*u,p);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.4f*u);p.setColor(ink);cv.drawCircle(cx,cy,14*u,p);p.setStrokeWidth(3.2f*u);cv.drawLine(cx,cy,cx,cy-9*u,p);cv.drawLine(cx,cy,cx+7*u,cy+3*u,p);p.setStyle(Paint.Style.FILL);break;
    case 38:p.setColor(ink);cv.drawRect(cx-11*u,cy-14*u,cx-8*u,cy+14*u,p);for(int r2=0;r2<3;r2++)for(int c2=0;c2<4;c2++){p.setColor((r2+c2)%2==0?0xFF111827:0xFFFFFFFF);cv.drawRect(cx-8*u+c2*5.5f*u,cy-14*u+r2*5.5f*u,cx-2.5f*u+c2*5.5f*u,cy-8.5f*u+r2*5.5f*u,p);}break;
    case 39:p.setColor(0xFFFFFFFF);pa.moveTo(cx-15*u,cy);pa.quadTo(cx,cy-13*u,cx+15*u,cy);pa.quadTo(cx,cy+13*u,cx-15*u,cy);cv.drawPath(pa,p);p.setColor(blue);cv.drawCircle(cx,cy,6.5f*u,p);p.setColor(0xFF111827);cv.drawCircle(cx,cy,3*u,p);break;
    case 40:p.setColor(0xFF92400E);cv.drawRoundRect(cx-14*u,cy-10*u,cx+14*u,cy+12*u,4*u,4*u,p);p.setColor(0xFFB45309);cv.drawRoundRect(cx+2*u,cy-3*u,cx+14*u,cy+5*u,3*u,3*u,p);p.setColor(gold);cv.drawCircle(cx+9*u,cy+1*u,2.6f*u,p);break;
    default:p.setColor(gold);for(int i=0;i<10;i++){double a=-Math.PI/2+i*Math.PI/5;float rr=i%2==0?14*u:6*u;float x=cx+(float)Math.cos(a)*rr,y=cy+(float)Math.sin(a)*rr;if(i==0)pa.moveTo(x,y);else pa.lineTo(x,y);}pa.close();cv.drawPath(pa,p);break;
   }}}
}
