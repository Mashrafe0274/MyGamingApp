#!/usr/bin/env python3
"""Generate original premium graphics + synthesized stereo audio assets.
All artwork is procedural/original (no copied assets, no padding)."""
import math, random, struct, wave
from pathlib import Path
from PIL import Image, ImageDraw, ImageFilter

ROOT=Path(__file__).resolve().parent.parent
IMG=ROOT/"app/src/main/assets/premium"; SND=ROOT/"app/src/main/assets/sounds"
IMG.mkdir(parents=True,exist_ok=True); SND.mkdir(parents=True,exist_ok=True)
R=random.Random(20261230)

def grad(w,h,top,bottom,diag=True):
    im=Image.new("RGB",(w,h)); px=im.load()
    for y in range(h):
        for x in range(0,w,4):
            u=(x/w*.45+y/h*.55) if diag else y/h
            c=tuple(int(top[i]+(bottom[i]-top[i])*u) for i in range(3))
            for dx in range(4):
                if x+dx<w: px[x+dx,y]=c
    return im

def noise(im,amount=14,alpha=38):
    w,h=im.size; n=Image.effect_noise((w,h),amount).convert("L")
    ov=Image.merge("RGBA",(n,n,n,Image.new("L",(w,h),alpha)))
    im.paste(Image.alpha_composite(im.convert("RGBA"),ov).convert("RGB"),(0,0)); return im

def glow(im,draw_fn,blur=18):
    layer=Image.new("RGBA",im.size,(0,0,0,0)); d=ImageDraw.Draw(layer); draw_fn(d)
    im.paste(Image.alpha_composite(im.convert("RGBA"),layer.filter(ImageFilter.GaussianBlur(blur))).convert("RGB"),(0,0))
    d=ImageDraw.Draw(im); draw_fn(d); return d

def particles(d,w,h,n=260,cols=((255,215,0),(110,231,183),(125,211,252),(255,255,255))):
    for _ in range(n):
        x,y=R.uniform(0,w),R.uniform(0,h); r=R.uniform(1,5)
        d.ellipse([x-r,y-r,x+r,y+r],fill=R.choice(cols))

def save(im,name,q=90):
    im.save(IMG/name,"WEBP",quality=q,method=6); print(name,(IMG/name).stat().st_size)

def car(d,cx,cy,w,h,color,angle=0):
    # top-down detailed sports car on transparent layer, then rotate
    layer=Image.new("RGBA",(int(w*1.5),int(h*1.25)),(0,0,0,0)); c=ImageDraw.Draw(layer)
    x0,y0=w*.25,h*.12
    c.rounded_rectangle([x0+8,y0+14,x0+w+8,y0+h+14],w*.28,fill=(0,0,0,130))
    for wx,wy in [(x0-8,y0+h*.16),(x0+w-18,y0+h*.16),(x0-8,y0+h*.70),(x0+w-18,y0+h*.70)]:
        c.rounded_rectangle([wx,wy,wx+26,wy+h*.20],10,fill=(8,10,14,255),outline=(90,100,115,255),width=3)
    c.rounded_rectangle([x0,y0,x0+w,y0+h],w*.30,fill=color+(255,),outline=(255,255,255,220),width=4)
    c.rounded_rectangle([x0+w*.10,y0+h*.06,x0+w*.90,y0+h*.94],w*.24,outline=(255,255,255,90),width=3)
    c.rounded_rectangle([x0+w*.16,y0+h*.22,x0+w*.84,y0+h*.58],w*.18,fill=(10,25,45,255),outline=(160,220,255,255),width=4)
    c.polygon([(x0+w*.24,y0+h*.26),(x0+w*.48,y0+h*.26),(x0+w*.34,y0+h*.52),(x0+w*.20,y0+h*.52)],fill=(190,235,255,150))
    c.rectangle([x0+w*.42,y0+h*.08,x0+w*.58,y0+h*.92],fill=(255,215,0,235))
    c.rounded_rectangle([x0+w*.06,y0+h*.84,x0+w*.94,y0+h*.98],12,fill=(20,20,28,255))
    for lx in (x0+w*.13,x0+w*.76):
        c.ellipse([lx,y0+4,lx+w*.13,y0+h*.075],fill=(255,246,180,255),outline=(255,180,0,255),width=3)
        c.ellipse([lx,y0+h*.92,lx+w*.13,y0+h*.985],fill=(255,45,70,255))
    if angle: layer=layer.rotate(angle,resample=Image.BICUBIC,expand=True)
    return layer,(int(cx-layer.width/2),int(cy-layer.height/2))

def paste_car(im,cx,cy,w,h,color,angle=0):
    layer,pos=car(None,cx,cy,w,h,color,angle)
    base=im.convert("RGBA"); base.alpha_composite(layer,pos); im.paste(base.convert("RGB"),(0,0))

# Hero banner
im=grad(2048,1024,(3,45,32),(2,12,28)); d=ImageDraw.Draw(im)
for i in range(9):
    y=120+i*105; d.line([(0,y),(2048,y-260)],fill=(16,185,129),width=3)
particles(d,2048,1024,420)
# road perspective
d.polygon([(760,1024),(1120,330),(1420,330),(1900,1024)],fill=(24,32,44))
for i in range(7):
    y=390+i*92; wdt=8+i*7; d.line([(1270,y),(1270,y+48)],fill=(248,250,252),width=wdt)
paste_car(im,1280,700,330,560,(220,38,38),-4); paste_car(im,1010,520,190,330,(37,99,235),3); paste_car(im,1570,500,180,310,(245,158,11),-3)
d=ImageDraw.Draw(im)
# snake curve + apple, puzzle tiles, XO
pts=[(120+ i*38,760-math.sin(i*.75)*130) for i in range(15)]
d.line(pts,fill=(34,197,94),width=64,joint="curve"); d.line(pts,fill=(190,242,100),width=18,joint="curve")
d.ellipse([650,560,760,670],fill=(225,29,72),outline=(255,255,255),width=5); d.ellipse([705,525,770,575],fill=(16,185,129))
for r in range(3):
    for c in range(3):
        x,y=1650+c*118,90+r*118; col=[(124,58,237),(16,185,129),(245,158,11)][(r+c)%3]
        d.rounded_rectangle([x,y,x+104,y+104],22,fill=col,outline=(255,255,255),width=4)
d.line([(180,150),(330,300)],fill=(255,215,0),width=34); d.line([(330,150),(180,300)],fill=(255,215,0),width=34)
d.ellipse([390,140,570,320],outline=(56,189,248),width=32)
noise(im,16,30); save(im,"hero_banner.webp",91)

# Game card art
def card(name,top,bottom,fn):
    im=grad(1200,900,top,bottom); d=ImageDraw.Draw(im); particles(d,1200,900,220); fn(im,d); noise(im,15,28); save(im,name,90)
def racing_art(im,d):
    d.polygon([(330,900),(520,0),(760,0),(980,900)],fill=(25,34,48))
    for i in range(8): d.line([(640,i*120),(640,i*120+62)],fill=(255,255,255),width=10+i)
    paste_car(im,640,560,300,520,(220,38,38),-5); paste_car(im,470,300,170,300,(37,99,235),4)
def snake_art(im,d):
    for y in range(0,900,100):
        for x in range(0,1200,100):
            if (x//100+y//100)%2==0: d.rectangle([x,y,x+100,y+100],fill=(8,70,45))
    pts=[(90+i*62,650-math.sin(i*.8)*210) for i in range(17)]
    d.line(pts,fill=(22,163,74),width=92,joint="curve"); d.line(pts,fill=(190,242,100),width=26,joint="curve")
    d.ellipse([930,170,1080,320],fill=(225,29,72),outline=(255,255,255),width=6); d.ellipse([1005,125,1090,190],fill=(16,185,129))
def puzzle_art(im,d):
    cols=[(124,58,237),(16,185,129),(245,158,11),(14,165,233),(225,29,72),(99,102,241)]
    for r in range(3):
        for c in range(3):
            x,y=210+c*270,90+r*270
            if r==2 and c==2: d.rounded_rectangle([x,y,x+240,y+240],36,fill=(15,10,35),outline=(255,215,0),width=7)
            else:
                d.rounded_rectangle([x,y,x+240,y+240],36,fill=cols[(r*3+c)%6],outline=(255,255,255),width=6)
                d.ellipse([x+35,y+28,x+105,y+78],fill=(255,255,255))
def ttt_art(im,d):
    for i in range(1,3):
        d.line([(i*400,60),(i*400,840)],fill=(56,189,248),width=18); d.line([(80,i*300),(1120,i*300)],fill=(56,189,248),width=18)
    d.line([(130,110),(330,290)],fill=(255,215,0),width=52); d.line([(330,110),(130,290)],fill=(255,215,0),width=52)
    d.ellipse([500,390,760,650],outline=(56,189,248),width=48)
    d.line([(870,690),(1070,850)],fill=(255,215,0),width=46); d.line([(1070,690),(870,850)],fill=(255,215,0),width=46)
card("card_racing.webp",(70,20,5),(3,20,35),racing_art)
card("card_snake.webp",(3,60,38),(2,18,12),snake_art)
card("card_puzzle.webp",(55,20,110),(8,5,35),puzzle_art)
card("card_tictactoe.webp",(5,45,90),(3,10,30),ttt_art)

# Board backgrounds / textures
im=grad(1600,1600,(4,70,45),(2,25,18)); d=ImageDraw.Draw(im)
for _ in range(900):
    x,y=R.uniform(0,1600),R.uniform(0,1600); r=R.uniform(8,42)
    d.ellipse([x-r,y-r,x+r,y+r],fill=R.choice([(6,95,60),(10,120,70),(4,55,38),(22,163,74)]))
particles(d,1600,1600,260); noise(im,18,34); save(im,"bg_snake.webp",89)
im=grad(1600,1600,(8,55,105),(3,12,35)); d=ImageDraw.Draw(im); particles(d,1600,1600,700)
for _ in range(45):
    x,y=R.uniform(0,1600),R.uniform(0,1600); r=R.uniform(50,190)
    d.ellipse([x-r,y-r*.55,x+r,y+r*.55],outline=R.choice([(56,189,248),(167,139,250),(255,215,0)]),width=3)
noise(im,14,26); save(im,"bg_tictactoe.webp",89)
im=grad(1600,1600,(70,30,130),(10,6,40)); d=ImageDraw.Draw(im); particles(d,1600,1600,420)
for r in range(6):
    for c in range(6):
        x,y=c*270+25,r*270+25; d.rounded_rectangle([x,y,x+220,y+220],34,outline=(196,181,253),width=4)
noise(im,15,28); save(im,"bg_puzzle.webp",89)
im=Image.new("RGB",(1024,2048),(34,42,54)); d=ImageDraw.Draw(im)
for _ in range(26000):
    x,y=R.uniform(0,1024),R.uniform(0,2048); r=R.uniform(.7,3.2); v=R.randint(18,105)
    d.ellipse([x-r,y-r,x+r,y+r],fill=(v,v+4,v+10))
for x in (180,512,844): d.rectangle([x-70,0,x+70,2048],fill=(25,31,42))
noise(im,22,42); save(im,"texture_asphalt.webp",88)
im=Image.new("RGB",(1024,1024),(20,95,48)); d=ImageDraw.Draw(im)
for _ in range(18000):
    x,y=R.uniform(0,1024),R.uniform(0,1024); ln=R.uniform(8,34)
    d.line([(x,y),(x+R.uniform(-7,7),y-ln)],fill=R.choice([(22,163,74),(34,197,94),(12,80,42),(132,204,22)]),width=2)
noise(im,16,30); save(im,"texture_grass.webp",88)
im=grad(1600,900,(120,82,5),(45,28,2)); d=ImageDraw.Draw(im); particles(d,1600,900,500,((255,230,130),(255,200,40),(255,255,220)))
for i in range(-8,18): d.line([(i*140,900),(i*140+520,0)],fill=(255,205,55),width=5)
noise(im,18,30); save(im,"texture_gold.webp",90)

# ---- Stereo synthesized audio (original) ----
RATE=44100
def write_wav(name,samples):
    # samples: list of (l,r) float -1..1
    with wave.open(str(SND/name),"wb") as wf:
        wf.setnchannels(2); wf.setsampwidth(2); wf.setframerate(RATE)
        frames=b"".join(struct.pack("<hh",max(-32767,min(32767,int(l*32767))),max(-32767,min(32767,int(r*32767)))) for l,r in samples)
        wf.writeframes(frames)
    print(name,(SND/name).stat().st_size)

def tone(dur,fn):
    n=int(RATE*dur); return [fn(i/RATE,i/n) for i in range(n)]
def stereo(v,pan=0.0):
    return (v*math.sqrt((1-pan)/2)*1.414, v*math.sqrt((1+pan)/2)*1.414)

# Effects with stereo movement / harmonics / noise
nr=random.Random(7); lp=[0.0]
def noise_s(a=.18):
    lp[0]+=a*((nr.random()*2-1)-lp[0]); return lp[0]
write_wav("win.wav",tone(2.4,lambda t,u: stereo(sum(math.sin(2*math.pi*f*(t-k*.16))*.22*math.exp(-(t-k*.16)*3.2) if t>=k*.16 else 0 for k,f in enumerate([523,659,784,1047,1319,1568]))*(1-u*.25),math.sin(u*5)*.35)))
write_wav("coin.wav",tone(.85,lambda t,u: stereo((math.sin(2*math.pi*1568*t)*.35*math.exp(-t*10)+ (math.sin(2*math.pi*2349*(t-.11))*.38*math.exp(-(t-.11)*9) if t>.11 else 0)),-.25+u*.5)))
write_wav("crash.wav",tone(1.35,lambda t,u: stereo(noise_s(.10)*1.5*math.exp(-t*5)+math.sin(2*math.pi*52*t)*.65*math.exp(-t*4.5),math.sin(u*22)*.25)))
write_wav("overtake.wav",tone(1.7,lambda t,u: stereo((noise_s(.05+.25*math.sin(math.pi*u))*1.25+math.sin(2*math.pi*(1250-650*u)*t)*.10)*(math.sin(math.pi*u)**1.4),-0.85+1.7*u)))
write_wav("engine_rev.wav",tone(2.0,lambda t,u: stereo((math.sin(2*math.pi*(55+135*math.sin(math.pi*min(1,u*1.15)))*t)*.5+math.sin(2*math.pi*(110+270*math.sin(math.pi*min(1,u*1.15)))*t)*.24+noise_s(.16)*.28)*min(1,u*8)*(1-u*.3),math.sin(u*4)*.15)))
write_wav("eat.wav",tone(.75,lambda t,u: stereo(math.sin(2*math.pi*(480+620*math.sin(math.pi*u))*t)*.62*math.sin(math.pi*u),-.3+u*.6)))
write_wav("slide.wav",tone(.65,lambda t,u: stereo(noise_s(.13)*1.05*math.sin(math.pi*u)+math.sin(2*math.pi*180*t)*.42*math.exp(-t*18),-.5+u)))
write_wav("ttt_x.wav",tone(.6,lambda t,u: stereo(noise_s(.42)*1.25*math.sin(math.pi*((u*2)%1)),-.55+u*1.1)))
write_wav("ttt_o.wav",tone(.65,lambda t,u: stereo(math.sin(2*math.pi*(540+460*math.sin(math.pi*u))*t)*.65*math.sin(math.pi*u),.35-u*.7)))
write_wav("horn.wav",tone(1.15,lambda t,u: stereo((math.sin(2*math.pi*400*t)*.42+math.sin(2*math.pi*500*t)*.38+math.sin(2*math.pi*800*t)*.16+math.sin(2*math.pi*1000*t)*.10)*min(1,t*18)*min(1,(1.15-t)*7),math.sin(u*3)*.12)))
write_wav("gameover.wav",tone(1.8,lambda t,u: stereo(math.sin(2*math.pi*[392,330,262,196][min(3,int(u*4))]*t)*.55*math.exp(-((u*4)%1)*1.4)*(1-u*.3),0)))

# Richer 24-second stereo music loops (chords, bass, arp, soft percussion)
def music(name,chords,tempo,bright):
    dur=24.0; n=int(RATE*dur); out=[]
    beat=60/tempo; bar=beat*4
    for i in range(n):
        t=i/RATE; chord=chords[int(t/bar)%len(chords)]; bt=t%bar; step=int(bt/(beat/2))
        v=0.0
        for f in chord: v+=math.sin(2*math.pi*f*t)*.105+math.sin(2*math.pi*f*2*t)*.025
        bass=chord[0]/2; v+=math.sin(2*math.pi*bass*t)*.24*(0.65+0.35*math.sin(2*math.pi*t/bar))
        arp=chord[step%len(chord)]*2; at=bt%(beat/2)
        v+=math.sin(2*math.pi*arp*t)*.16*math.exp(-at*7)
        if step%2==0: v+=math.sin(2*math.pi*72*t)*.20*math.exp(-at*16)
        else: v+= (nr.random()*2-1)*.035*math.exp(-at*28)
        fade=min(1,t/1.2,(dur-t)/1.2)
        out.append(stereo(v*bright*fade,math.sin(t*.7)*.28))
    write_wav(name,out)
music("music_calm.wav",[[262,330,392],[220,262,330],[175,220,262],[196,247,294]],76,.9)
music("music_arcade.wav",[[523,659,784],[587,740,880],[440,554,659],[494,622,740]],132,.78)
music("music_focus.wav",[[220,262,330],[196,247,294],[175,220,262],[165,208,247]],92,.95)
print("TOTAL",sum(p.stat().st_size for p in IMG.glob('*'))+sum(p.stat().st_size for p in SND.glob('*')))


def engine_loop():
    """Seamless steady engine loop (v4.9): every partial completes a
    whole number of cycles in the file, so SoundPool looping has no
    click or pulse; pitch/volume are driven by speed at runtime."""
    sr = 44100
    dur = 1.6
    n = int(sr * dur)
    frames = []
    for i in range(n):
        t = i / sr
        f = 75.0
        v = (0.52 * math.sin(2 * math.pi * f * t)
             + 0.30 * math.sin(2 * math.pi * 2 * f * t + 0.4)
             + 0.18 * math.sin(2 * math.pi * 3 * f * t + 1.1)
             + 0.10 * math.sin(2 * math.pi * 4.5 * f * t + 2.0)
             + 0.06 * math.sin(2 * math.pi * 6 * f * t + 0.7))
        ph = (t * 25) % 1.0
        v += 0.22 * math.exp(-ph * 9) * math.sin(2 * math.pi * 150 * t)
        v *= 0.72
        frames.append(struct.pack(
            '<hh',
            int(max(-1, min(1, v)) * 30000),
            int(max(-1, min(1, v * 0.96)) * 30000)))
    with wave.open(str(SND / 'engine_loop.wav'), 'wb') as w:
        w.setnchannels(2); w.setsampwidth(2); w.setframerate(sr)
        w.writeframes(b''.join(frames))

engine_loop()
