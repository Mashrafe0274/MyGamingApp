#!/usr/bin/env python3
"""Six deliberately distinct original built-in loops.

Calm=piano/pentatonic, Arcade=chiptune square, Focus=drone+bells,
Drive=rock bass/drums, Night=lo-fi swung Rhodes, Energy=EDM stabs.
Each is RMS-normalised so every track is clearly audible, with a
loop crossfade so the repeat has no click.
"""
import math,random,struct,wave,os
SR=24000;DUR=24;N=SR*DUR;FADE=SR//20
def n2f(n): return 440*2**((n-69)/12)
def env_exp(x,k): return math.exp(-max(0,x)*k)
def make(name,fn):
    rnd=random.Random(name)
    raw=[fn(i/SR,rnd) for i in range(N+FADE)]
    # crossfade tail into head for seamless loop
    out=[]
    for i in range(N):
        a,b=raw[i],raw[i+N] if i<FADE else raw[i]
        if i<FADE:
            u=i/FADE; out.append((a[0]*(u)+b[0]*(1-u),a[1]*u+b[1]*(1-u)))
        else: out.append(a)
    # soft clip then RMS normalise to clearly audible level
    out=[(math.tanh(a*1.15),math.tanh(b*1.15)) for a,b in out]
    rms=math.sqrt(sum(a*a+b*b for a,b in out)/(2*N)) or 1
    gain=min(0.92/max(max(abs(a),abs(b)) for a,b in out),0.17/rms)
    path=f'app/src/main/assets/sounds/music_{name}.wav'
    with wave.open(path,'wb') as w:
        w.setnchannels(2);w.setsampwidth(2);w.setframerate(SR)
        w.writeframes(b''.join(struct.pack('<hh',max(-32767,min(32767,int(a*gain*32767))),max(-32767,min(32767,int(b*gain*32767)))) for a,b in out))
    print(name,os.path.getsize(path),'rms',round(rms*gain,3))

# CALM: slow piano-like major pentatonic, no drums
mel=[72,76,79,76,74,72,69,72, 74,79,81,79,76,74,72,0]
chords=[[48,55,60,64],[45,52,57,60],[41,48,53,57],[43,50,55,59]]
def calm(t,r):
    bar=int(t//3)%4; lt=t%3; v=0
    for j,n in enumerate(chords[bar]):
        f=n2f(n); v+=(math.sin(2*math.pi*f*t+j)+.3*math.sin(4*math.pi*f*t))*0.10*(0.7+0.3*math.sin(math.pi*lt/3))
    step=int(t/0.75)%16; st=t%0.75; n=mel[step]
    if n:
        f=n2f(n); v+=(math.sin(2*math.pi*f*t)+.45*math.sin(4*math.pi*f*t)+.15*math.sin(6*math.pi*f*t))*0.28*env_exp(st,2.4)
    return v*0.92,v
make('calm',calm)
# ARCADE: chiptune square arpeggio + triangle bass + noise hats
def arcade(t,r):
    bpm=150; beat=60/bpm; step=int(t/(beat/2))%32; bar=(step//8)%4
    roots=[48,53,45,50]; chord=[roots[bar],roots[bar]+4,roots[bar]+7,roots[bar]+12]
    f=n2f(chord[step%4]+12); ph=(f*t)%1; sq=0.55 if ph<.5 else -0.55
    arp=sq*0.20*env_exp((t%(beat/2)),7)
    bf=n2f(roots[bar]-12); bass=(2*abs(2*((bf*t)%1)-1)-1)*0.30
    hat=(r.uniform(-1,1))*0.10*env_exp(t%(beat/2),28) if step%2 else 0
    kick=math.sin(2*math.pi*70*t)*0.35*env_exp(t%beat,12)
    return arp+bass+kick-hat,arp+bass+kick+hat
make('arcade',arcade)
# FOCUS: deep drone, sparse bells, no beat
def focus(t,r):
    roots=[41,39,36,38]; bar=int(t//6)%4; root=n2f(roots[bar])
    v=(math.sin(2*math.pi*root*t)+.6*math.sin(2*math.pi*root*1.5*t)+.35*math.sin(2*math.pi*root*2*t))*0.22*(0.8+0.2*math.sin(2*math.pi*t/12))
    bells=[(0,72),(2.7,67),(5.1,74),(8.3,69),(11.6,72),(14.2,65),(17.5,70),(20.8,67)]
    for st,n in bells:
        lt=t-st
        if 0<=lt<2.5:
            f=n2f(n); v+=(math.sin(2*math.pi*f*lt)+.4*math.sin(2*math.pi*f*2.76*lt))*0.20*env_exp(lt,1.5)
    return v,v*0.94
make('focus',focus)
# DRIVE: rock eighth-note saw bass, power chords, kick/snare
def drive(t,r):
    bpm=132; beat=60/bpm; eighth=beat/2; step=int(t/eighth)%32; bar=(step//8)%4
    roots=[45,41,43,40]; root=roots[bar]
    bf=n2f(root-12 if step%4!=3 else root-5); saw=2*((bf*t)%1)-1
    bass=saw*0.28*env_exp(t%eighth,3)
    chord=0
    if step%8 in (0,3,6):
        for iv in (0,7,12):
            f=n2f(root+iv); chord+=(2*((f*t)%1)-1)*0.07*env_exp(t%eighth,5)
    bt=t%beat; kick=math.sin(2*math.pi*(60+50*env_exp(bt,20))*t)*0.5*env_exp(bt,10)
    snare=r.uniform(-1,1)*0.30*env_exp((t-beat)%(2*beat),18) if (t%(2*beat))>=beat else 0
    hat=r.uniform(-1,1)*0.07*env_exp(t%eighth,30)
    v=bass+chord+kick+snare
    return v-hat,v+hat
make('drive',drive)
# NIGHT: lo-fi swung minor7 Rhodes + soft vinyl
lp=[0.0]
def night(t,r):
    bpm=82; beat=60/bpm; bar_t=beat*4; bar=int(t//bar_t)%4; lt=t%bar_t
    chords=[[50,53,57,60],[48,52,55,59],[46,50,53,57],[45,49,52,55]]
    v=0
    for j,n in enumerate(chords[bar]):
        f=n2f(n); trem=0.75+0.25*math.sin(2*math.pi*(3+j)*t)
        v+=(math.sin(2*math.pi*f*t+j)+.25*math.sin(4*math.pi*f*t))*0.11*trem*env_exp(lt,0.35)
    # swung melody
    swing=beat*0.62; step=int(lt/swing)%6; notes=[69,72,70,67,65,67]; n=notes[(step+bar)%6]
    st=lt%swing; f=n2f(n); v+=math.sin(2*math.pi*f*t)*0.14*env_exp(st,2)
    noise=r.uniform(-1,1); lp[0]+=0.08*(noise-lp[0]); vinyl=(noise-lp[0])*0.018
    kick=math.sin(2*math.pi*58*t)*0.28*env_exp(lt%beat,8)
    return v+kick+vinyl,v*0.96+kick-vinyl
make('night',night)
# ENERGY: EDM four-on-floor, supersaw stabs, rising arp
def energy(t,r):
    bpm=140; beat=60/bpm; step=int(t/(beat/2))%32; bar=(step//8)%4
    roots=[50,46,48,45]; root=roots[bar]
    bt=t%beat; kick=math.sin(2*math.pi*(52+70*env_exp(bt,24))*t)*0.62*env_exp(bt,11)
    side=0.35+0.65*min(1,bt/beat*2.2)
    stab=0
    if step%8 in (2,5,7):
        for iv in (0,3,7,12):
            for det in (-0.004,0,0.004):
                f=n2f(root+12+iv)*(1+det); stab+=(2*((f*t)%1)-1)*0.045*env_exp(t%(beat/2),7)
    arp_f=n2f(root+24+[0,3,7,12,15,12,7,3][step%8])
    arp=math.sin(2*math.pi*arp_f*t)*0.13*env_exp(t%(beat/2),6)
    bf=n2f(root-12); bass=math.sin(2*math.pi*bf*t)*0.34*side
    hat=r.uniform(-1,1)*0.11*env_exp((t-beat/2)%beat,26) if bt>=beat/2 else 0
    v=kick+(stab+arp+bass)*side
    return v-hat,v+hat
make('energy',energy)
