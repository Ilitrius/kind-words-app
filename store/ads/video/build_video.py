import sys, subprocess, math, wave
import numpy as np
from PIL import Image, ImageDraw, ImageFont

SP = '/tmp/claude-0/-home-user/e2b963f9-4ba5-5d54-8ef4-3192d6dd7aef'
SHOTS = '/home/user/kind-words-app/store/graphics/screenshots'
W, H, FPS, DUR = 1080, 1920, 30, 15.0
BG = (255, 248, 240); INK = (60, 35, 20); ACC = (194, 65, 12)
BOLD = '/usr/share/fonts/truetype/liberation/LiberationSans-Bold.ttf'
REG = '/usr/share/fonts/truetype/liberation/LiberationSans-Regular.ttf'
F_SUB = ImageFont.truetype(BOLD, 66); F_SMALL = ImageFont.truetype(REG, 44)
F_CHAT = ImageFont.truetype(REG, 46); F_HEAD = ImageFont.truetype(BOLD, 48)

STR = {
 'de': dict(subs=['Was schreib ich nur?','Kind Words','Nette Sätze, einen Tipp entfernt','Teilen','Sag es liebevoll.','Kind Words für Android – jetzt laden'],
            name='Schatz', hello='Hey, wie war dein Tag?', typed='Ich wollte dir sagen, dass…', field='Nachricht'),
 'en': dict(subs=['What do I write?','Kind Words','Kind words, one tap away','Share','Say something sweet.','Kind Words for Android – get it now'],
            name='Honey', hello='Hey, how was your day?', typed='I wanted to tell you that…', field='Message'),
}
lang = sys.argv[1]; S = STR[lang]
OUT = f'{SP}/scratchpad/video/kindwords-video1-{lang}'

def webp(n): return Image.open(f'{SP}/images/{n}.webp').convert('RGB')
IMG_WOMAN, IMG_WOMEN, IMG_KITCHEN = webp(1), webp(5), webp(2)
scr_home = Image.open(f'{SHOTS}/{lang}_1_home.png').convert('RGB')
scr_two  = Image.open(f'{SHOTS}/{lang}_2_emoji.png').convert('RGB')
scr_share= Image.open(f'{SHOTS}/{lang}_3_share.png').convert('RGB')
endcard = Image.open(f'{SP}/scratchpad/video/endkarte-aelteres-paar-{lang}-1080x1920.png').convert('RGB')

def ease(x): x=max(0,min(1,x)); return x*x*(3-2*x)

def sub(im, text, y=1420, font=F_SUB):
    d = ImageDraw.Draw(im)
    w = d.textlength(text, font=font)
    if w > W-120:  # zweizeilig
        words = text.split(); best=None
        for i in range(1,len(words)):
            a,b=' '.join(words[:i]),' '.join(words[i:])
            m=max(d.textlength(a,font=font),d.textlength(b,font=font))
            if best is None or m<best[0]: best=(m,a,b)
        for k,line in enumerate((best[1],best[2])):
            lw=d.textlength(line,font=font); d.text(((W-lw)/2,y+k*84),line,font=font,fill=INK)
    else:
        d.text(((W-w)/2,y),text,font=font,fill=INK)

def photo_scene(src, box, focus, z0, z1, t01):
    x0,y0,x1,y1 = box; bw,bh = x1-x0, y1-y0
    z = z0 + (z1-z0)*ease(t01)
    cw,ch = bw/z, bh/z
    cx = min(max(focus[0], x0+cw/2), x1-cw/2); cy = min(max(focus[1], y0+ch/2), y1-ch/2)
    crop = src.crop((int(cx-cw/2),int(cy-ch/2),int(cx+cw/2),int(cy+ch/2))).resize((1080,1080), Image.BICUBIC)
    im = Image.new('RGB',(W,H),BG); im.paste(crop,(0,0)); return im

def rounded(img, r=48):
    m = Image.new('L', img.size, 0); ImageDraw.Draw(m).rounded_rectangle((0,0,img.size[0]-1,img.size[1]-1), radius=r, fill=255)
    out = Image.new('RGB', img.size, BG); out.paste(img,(0,0),m); return out

def screen_scene(screen, region, y_at=150, ripple=None, t=0):
    x0,y0,x1,y1 = region
    crop = rounded(screen.crop(region))
    im = Image.new('RGB',(W,H),BG); d = ImageDraw.Draw(im)
    d.rounded_rectangle((-2,y_at-4,W+1,y_at+(y1-y0)+3), radius=52, outline=(230,205,190), width=4)
    im.paste(crop,(0,y_at))
    if ripple:
        (tx,ty,ts) = ripple; p = (t-ts)/0.45
        if 0 <= p <= 1:
            r = 24 + 80*ease(p); cx, cy = tx, ty - y0 + y_at
            col = (int(194+(255-194)*p), int(65+(248-65)*p), int(12+(240-12)*p))
            d.ellipse((cx-r,cy-r,cx+r,cy+r), outline=col, width=9)
    return im

def chat_scene(t):
    im = Image.new('RGB',(W,H),BG); d = ImageDraw.Draw(im)
    top = 150; h = 1110
    d.rounded_rectangle((0,top,W-1,top+h), radius=52, fill=(250,250,252), outline=(220,220,225), width=4)
    d.rounded_rectangle((0,top,W-1,top+130), radius=52, fill=(236,238,245))
    d.rectangle((0,top+70,W-1,top+130), fill=(236,238,245))
    d.ellipse((40,top+30,110,top+100), fill=(194,65,12)); d.text((140,top+36), S['name'], font=F_HEAD, fill=INK)
    d.rounded_rectangle((40,top+180,40+int(d.textlength(S['hello'],font=F_CHAT))+60,top+270), radius=36, fill=(228,232,242))
    d.text((70,top+198), S['hello'], font=F_CHAT, fill=INK)
    # Tastatur
    ky = top+h-420
    d.rectangle((0,ky,W-1,top+h-30), fill=(222,224,232))
    for row,(n,ox) in enumerate(((10,14),(9,50),(8,90))):
        kw = (W-2*ox)//n
        for k in range(n):
            x = ox+k*kw; y = ky+22+row*92
            d.rounded_rectangle((x+5,y,x+kw-5,y+78), radius=14, fill=(250,250,252))
    d.rounded_rectangle((200,ky+22+3*92,W-200,ky+22+3*92+78), radius=14, fill=(250,250,252))
    # Eingabefeld
    iy = ky-110
    d.rounded_rectangle((30,iy,W-30,iy+90), radius=45, fill=(255,255,255), outline=(205,205,215), width=3)
    full = S['typed']; n = len(full)
    if t < 1.1: k = int(n*min(1,t/1.0))
    else: k = int(n*max(0,1-(t-1.1)/0.8))
    txt = full[:k]
    if k == 0 and (int(t*3)%2==0) is False: pass
    d.text((70,iy+20), txt if txt else (S['field'] if int(t*3)%2 else ''), font=F_CHAT, fill=INK if txt else (150,150,160))
    cx = 70+d.textlength(txt,font=F_CHAT)+4
    if int(t*3)%2==0: d.line((cx,iy+18,cx,iy+72), fill=INK, width=3)
    return im

REG_APP = (0,130,1080,1240)  # App-Bereich (Titel bis Aktionsleiste)
TAP_NEW  = (540, 967, 5.55)    # 'Neuer Vorschlag'
TAP_SHARE= (248,1135, 8.35)    # 'Teilen'

def scene(t):
    """liefert (Szenenindex, Bild) für Zeit t"""
    subs = S['subs']
    if t < 2.0:
        im = chat_scene(t); sub(im, subs[0], 1440); return 0, im
    if t < 3.0:
        im = photo_scene(IMG_WOMAN,(280,0,1402,1122),(700,420),1.0,1.07,(t-2)/1.0); sub(im, subs[0], 1240); return 1, im
    if t < 5.0:
        im = screen_scene(scr_home, REG_APP); sub(im, subs[1], 1440); return 2, im
    if t < 8.0:
        sc = scr_home if t < 6.0 else scr_two
        im = screen_scene(sc, REG_APP, ripple=TAP_NEW, t=t); sub(im, subs[2], 1440); return 3, im
    if t < 11.0:
        if t < 8.8: im = screen_scene(scr_two, REG_APP, ripple=TAP_SHARE, t=t)
        else: im = screen_scene(scr_share, (0,1100,1080,2030))
        sub(im, subs[3], 1440); return 4, im
    if t < 12.0:
        im = photo_scene(IMG_WOMEN,(150,0,1272,1122),(560,640),1.0,1.10,(t-11)/1.0); sub(im, subs[4], 1240); return 5, im
    if t < 13.0:
        im = photo_scene(IMG_KITCHEN,(240,0,1362,1122),(520,400),1.0,1.10,(t-12)/1.0); sub(im, subs[4], 1240); return 6, im
    p = (t-13)/2.0; z = 1+0.03*ease(p)
    ec = endcard.resize((int(W*z),int(H*z)), Image.BICUBIC); ox=(ec.size[0]-W)//2; oy=0
    im = ec.crop((ox,oy,ox+W,oy+H)); sub(im, subs[5], 1760, F_SMALL); return 7, im

BOUND = [2.0,3.0,5.0,8.0,11.0,12.0,13.0]
def frame(t):
    idx, im = scene(t)
    for b in BOUND:
        if b <= t < b+0.2 and b != 8.8:
            _, prev = scene(b-0.001)
            return Image.blend(prev, im, (t-b)/0.2)
    if 5.95 <= t < 6.1:  # Wechsel 'Neuer Vorschlag'
        _, prev = scene(5.94); return Image.blend(prev, im, (t-5.95)/0.15)
    if 8.8 <= t < 8.95:
        _, prev = scene(8.79); return Image.blend(prev, im, (t-8.8)/0.15)
    if t < 0.25: return Image.blend(Image.new('RGB',(W,H),BG), im, t/0.25)
    return im

# ---------- Ton ----------
SR = 44100; N = int(SR*DUR); tt = np.arange(N)/SR
rng = np.random.default_rng(7)
def env_exp(t0, dur, k): 
    e = np.zeros(N); i0=int(t0*SR); n=int(dur*SR); x=np.arange(n)/SR; e[i0:i0+n] = np.exp(-k*x)[:max(0,min(n,N-i0))] if i0<N else 0; return e
def tone(f, t0, dur, k, amp, harm=(1,0.35,0.12)):
    sig = np.zeros(N); i0=int(t0*SR); n=min(int(dur*SR), N-i0); x=np.arange(n)/SR
    w = sum(a*np.sin(2*np.pi*f*h*x) for h,a in enumerate(harm,1))
    a = np.minimum(1, x/0.012)
    sig[i0:i0+n] = w*np.exp(-k*x)*a*amp; return sig
music = np.zeros(N)
chords = [(261.63,329.63,392.0),(196.0,246.94,392.0),(220.0,261.63,329.63),(174.61,220.0,261.63)]  # C G Am F
cl = 3.75
for ci,ch in enumerate(chords):
    t0 = ci*cl
    for f in ch:
        for oct_ in (0.5,1):
            x = np.clip(tt-t0, 0, None); win = np.where((tt>=t0)&(tt<t0+cl+0.6), np.minimum(1,x/0.9)*np.exp(-np.clip(x-cl,0,None)*4), 0)
            music += 0.035*np.sin(2*np.pi*f*oct_*tt)*win
    step = 60/96/2
    for j in range(int(cl/step)):
        f = ch[[0,1,2,1][j%4]]*2
        music += tone(f, t0+j*step, 1.4, 3.2, 0.10, harm=(1,0.4,0.15))
# leichtes Echo
echo = np.zeros(N); d1=int(0.31*SR); echo[d1:] += music[:-d1]*0.35; d2=int(0.62*SR); echo[d2:] += music[:-d2]*0.18; music += echo
gain = np.interp(tt,[0,2.0,3.0,5.0,11.0,13.0,15.0],[0.25,0.30,0.5,0.85,1.1,1.1,0.0]); music *= gain
sfx = np.zeros(N)
def click(t0, amp=0.5, f=1800, dur=0.03):
    i0=int(t0*SR); n=int(dur*SR); x=np.arange(n)/SR; sfx[i0:i0+n] += amp*(rng.standard_normal(n)*0.5+np.sin(2*np.pi*f*x))*np.exp(-x*140)
for k in range(int(len(S['typed'])*1.0)): click(0.04+k*(1.0/len(S['typed'])), 0.22, 2200+rng.integers(-300,300), 0.02)
for k in range(12): click(1.1+k*0.07, 0.16, 1500, 0.02)
click(5.55,0.35,1300); click(8.35,0.35,1300)
sfx += tone(660,3.0,0.5,6,0.05)
# Sende-Whoosh
i0=int(8.95*SR); n=int(0.5*SR); x=np.arange(n)/SR; nz=rng.standard_normal(n); sweep=np.sin(2*np.pi*(500+2500*x)*x)
sfx[i0:i0+n] += 0.12*(sweep*0.6+nz*0.2)*np.sin(np.pi*x/0.5)
sfx += tone(1318.5,10.95,0.8,6,0.18,(1,0.2)); sfx += tone(1760,11.05,0.9,6,0.14,(1,0.2))
mix = music + sfx*1.0
mix = np.tanh(mix*1.4)*0.85
st = np.stack([mix, np.roll(mix,18)*0.97],1)  # leichte Stereobreite
pcm = (np.clip(st,-1,1)*32767).astype('<i2')
with wave.open(OUT+'.wav','wb') as w: w.setnchannels(2); w.setsampwidth(2); w.setframerate(SR); w.writeframes(pcm.tobytes())

# ---------- Video ----------
cmd = ['ffmpeg','-y','-loglevel','error','-f','rawvideo','-pix_fmt','rgb24','-s',f'{W}x{H}','-r',str(FPS),'-i','-',
       '-i',OUT+'.wav','-c:v','libx264','-preset','medium','-crf','18','-pix_fmt','yuv420p','-c:a','aac','-b:a','192k','-shortest','-movflags','+faststart',OUT+'.mp4']
p = subprocess.Popen(cmd, stdin=subprocess.PIPE)
for i in range(int(DUR*FPS)):
    p.stdin.write(frame(i/FPS).tobytes())
p.stdin.close(); p.wait(); print('fertig', OUT+'.mp4')
