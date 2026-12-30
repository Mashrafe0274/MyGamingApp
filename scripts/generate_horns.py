import math,struct,wave,os
SR=44100; OUT='app/src/main/assets/sounds'
def save(name,samples):
    peak=max(abs(x) for x in samples) or 1
    scale=0.92/peak
    with wave.open(os.path.join(OUT,name),'wb') as w:
        w.setnchannels(2);w.setsampwidth(2);w.setframerate(SR)
        frames=b''.join(struct.pack('<hh',int(max(-1,min(1,x*scale))*32767),
                                     int(max(-1,min(1,x*scale))*32767)) for x in samples)
        w.writeframes(frames)
    print(name,len(samples)/SR)
def tone(dur,notes,harmonics=(1,.5,.25),attack=.012):
    # notes: list of (start,dur,[freqs])
    n=int(SR*dur); out=[0.0]*n
    for st,d,freqs in notes:
        for i in range(int(SR*d)):
            idx=int(SR*st)+i
            if idx>=n: break
            t=i/SR; u=i/(SR*d)
            env=min(1,t/attack)*min(1,(1-u)*6)
            v=0
            for f in freqs:
                for h,a in enumerate(harmonics,1):
                    v+=a*math.sin(2*math.pi*f*h*t)/len(freqs)
            out[idx]+=v*env
    return out
# Truck: deep dual air horn, two blasts
save('horn_truck.wav',tone(1.5,[(0,.55,[196,247]),(.7,.7,[196,247])],(1,.7,.45,.25)))
# Sports: high sharp dual, quick double beep
save('horn_sports.wav',tone(1.0,[(0,.28,[622,740]),(.38,.5,[622,740])],(1,.45,.2)))
# Musical: cheerful 5-note melody horn
notes=[(i*.17,.20,[f]) for i,f in enumerate([523,659,784,659,1047])]
save('horn_musical.wav',tone(1.25,notes,(1,.55,.3,.15)))
# Train: deep chord, long
save('horn_train.wav',tone(1.9,[(0,1.75,[147,185,220,294])],(1,.6,.35,.18)))
# Royal fanfare: rising triad blasts
notes=[(0,.30,[392,494]),(.36,.30,[523,659]),(.72,.75,[659,784,1047])]
save('horn_royal.wav',tone(1.65,notes,(1,.55,.3,.16)))
