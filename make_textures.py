"""Generates all textures for the Boss NPC and the beetle car."""
import os, math, random
from PIL import Image, ImageDraw, ImageFilter, ImageEnhance
HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, '..', 'src/main/resources/assets/bossbeetle/textures')
random.seed(11)
def box(u, v, w, h, d):
    return dict(top=(u+d, v, w, d), bottom=(u+d+w, v, w, d), right=(u, v+d, d, h),
                front=(u+d, v+d, w, h), left=(u+d+w, v+d, d, h), back=(u+2*d+w, v+d, w, h))
def lerp(a, b, t): return tuple(int(a[i]+(b[i]-a[i])*max(0, min(1, t))) for i in range(3))

# ============================ BOSS (grid 64, 8 px / unit) ============================
S = 8
tex = Image.new('RGBA', (64*S, 64*S), (0, 0, 0, 0))
def px(r): return tuple(int(x*S) for x in r)
def noise(size, base, var):
    im = Image.new('RGB', size); p = im.load()
    for y in range(size[1]):
        for x in range(size[0]):
            n = random.randint(-var, var); p[x, y] = tuple(max(0, min(255, c+n)) for c in base)
    return im
src = Image.open(os.path.join(HERE, 'boss_source.png')).convert('RGB')
face = src.crop((560, 42, 599, 86)).resize((8*S, 8*S), Image.LANCZOS)   # tiny source photo -> soft face
face = ImageEnhance.Contrast(face).enhance(1.15)
face = face.filter(ImageFilter.SMOOTH)
cx = face.crop((20, 30, 44, 50)).resize((1, 1), Image.BOX).getpixel((0, 0))
SKIN = tuple(int(c) for c in cx)
HAIR = (14, 12, 14)
HEAD = box(0, 0, 8, 8, 8); BODY = box(16, 16, 8, 12, 4); ARM = box(40, 16, 4, 12, 4)
THIGH = box(0, 16, 4, 6, 4); SHIN = box(0, 26, 4, 6, 4)
for n, r in HEAD.items():
    x, y, w, h = px(r)
    if n == 'front': tex.paste(face.convert('RGBA'), (x, y))
    elif n in ('top', 'back'): tex.paste(noise((w, h), HAIR, 6).convert('RGBA'), (x, y))
    else:
        im = noise((w, h), SKIN, 5); d = ImageDraw.Draw(im)
        d.rectangle((0, 0, w, int(h*0.45)), fill=HAIR)
        tex.paste(im.convert('RGBA'), (x, y))
BLAZER = (20, 20, 26); SHIRT = (228, 222, 206)
for n, r in BODY.items():
    x, y, w, h = px(r); im = noise((w, h), BLAZER, 5); d = ImageDraw.Draw(im)
    if n == 'front':
        d.polygon([(w*0.36, 0), (w*0.64, 0), (w*0.5, h*0.55)], fill=SHIRT)
        d.polygon([(w*0.2, 0), (w*0.36, 0), (w*0.5, h*0.55), (w*0.3, h*0.5)], fill=(12, 12, 16))
        d.polygon([(w*0.8, 0), (w*0.64, 0), (w*0.5, h*0.55), (w*0.7, h*0.5)], fill=(12, 12, 16))
    tex.paste(im.convert('RGBA'), (x, y))
for n, r in ARM.items():
    x, y, w, h = px(r)
    if n in ('front', 'back', 'left', 'right'):
        im = noise((w, h), BLAZER, 5); hh = int(h*0.25)
        im.paste(noise((w, hh), SKIN, 5), (0, h-hh))
    else:
        im = noise((w, h), BLAZER, 5)
    tex.paste(im.convert('RGBA'), (x, y))
def shorts(w, h):
    im = noise((w, h), (46, 46, 50), 6); d = ImageDraw.Draw(im)
    for _ in range(int(w*h/260)):
        a, b = random.randint(0, w), random.randint(0, h); r = random.randint(3, 9)
        d.ellipse((a-r, b-r*0.6, a+r, b+r*0.6), outline=(205, 205, 210), width=2)
    return im
for n, r in THIGH.items():
    x, y, w, h = px(r); tex.paste(shorts(w, h).convert('RGBA'), (x, y))
for n, r in SHIN.items():
    x, y, w, h = px(r); im = noise((w, h), SKIN, 5)
    if n in ('front', 'back', 'left', 'right'):
        ImageDraw.Draw(im).rectangle((0, int(h*0.55), w, h), fill=(10, 10, 12))   # black socks
    tex.paste(im.convert('RGBA'), (x, y))
tex.save(os.path.join(OUT, 'entity/boss.png'))

# ============================ BEETLE CAR (grid 128, 8 px / unit) ============================
G = 128
car = Image.new('RGBA', (G*S, G*S), (0, 0, 0, 0))
eyes = Image.new('RGBA', (G*S, G*S), (0, 0, 0, 0))
SHELL = box(0, 0, 20, 9, 26); UNDER = box(0, 36, 18, 6, 24); HEADB = box(0, 67, 12, 7, 10)
HORN = box(48, 67, 3, 3, 14); LEG = box(0, 85, 2, 14, 2)
DARK, MID, LIGHT, SPEC = (46, 26, 10), (140, 92, 38), (222, 170, 88), (255, 236, 190)
def bronze(w, h, spec=True, darkness=0.0):
    im = Image.new('RGB', (w, h)); p = im.load()
    for y in range(h):
        for x in range(w):
            u, v = x/w, y/h
            b = 0.30 + 0.55*(1-abs(u-0.5)*2)**0.8
            b *= (0.75+0.25*(1-v))
            if spec: b += 0.40*math.exp(-((u-0.30)/0.045)**2) * (0.4+0.6*(1-v))
            b += random.uniform(-0.03, 0.03); b -= darkness
            c = lerp(DARK, MID, b*1.6) if b < 0.625 else lerp(MID, LIGHT, (b-0.625)*2.2)
            if b > 0.95: c = lerp(LIGHT, SPEC, (b-0.95)*6)
            p[x, y] = c
    return im
for n, r in SHELL.items():
    x, y, w, h = px(r); im = bronze(w, h, spec=(n in ('top', 'front')))
    d = ImageDraw.Draw(im)
    if n == 'top': d.line((w//2, 0, w//2, h), fill=(30, 16, 6), width=4)        # wing-case seam
    if n == 'back': d.line((w//2, 0, w//2, h), fill=(30, 16, 6), width=3)
    if n == 'front':   # generic emblem (NOT a real brand logo) - replace with your own!
        ex, ey, rx, ry = w*0.5, h*0.5, w*0.12, h*0.30
        d.ellipse((ex-rx, ey-ry, ex+rx, ey+ry), outline=(235, 235, 240), width=4, fill=(120, 80, 36))
        d.arc((ex-rx*0.9, ey-ry*0.2, ex, ey+ry*0.8), 200, 340, fill=(240, 240, 245), width=3)
        d.arc((ex, ey-ry*0.2, ex+rx*0.9, ey+ry*0.8), 200, 340, fill=(240, 240, 245), width=3)
        d.line((ex, ey-ry*0.6, ex, ey+ry*0.2), fill=(240, 240, 245), width=3)
    car.paste(im.convert('RGBA'), (x, y))
for n, r in UNDER.items():
    x, y, w, h = px(r); car.paste(noise((w//3+1, h//3+1), (40, 26, 14), 8).resize((w, h)).convert('RGBA'), (x, y))
for n, r in HEADB.items():
    x, y, w, h = px(r); car.paste(bronze(w, h, spec=(n == 'top'), darkness=0.12).convert('RGBA'), (x, y))
for n, r in HORN.items():
    x, y, w, h = px(r); car.paste(bronze(w, h, spec=False, darkness=0.2).convert('RGBA'), (x, y))
for n, r in LEG.items():
    x, y, w, h = px(r); im = bronze(w, h, spec=False, darkness=0.18); d = ImageDraw.Draw(im)
    for yy in range(0, h, 22): d.line((0, yy, w, yy), fill=(25, 14, 6), width=2)   # joint rings
    car.paste(im.convert('RGBA'), (x, y))
car.save(os.path.join(OUT, 'entity/beetle_car.png'))
# glowing headlights = beetle eyes (front of the head)
hx, hy, hw, hh = px(HEADB['front']); ed = ImageDraw.Draw(eyes)
for ox in (0.2, 0.8):
    X, Y = hx+hw*ox, hy+hh*0.5
    for r, a in ((26, 40), (19, 90), (13, 170), (8, 255)):
        ed.ellipse((X-r, Y-r*0.8, X+r, Y+r*0.8), fill=(255, 215-int(a*0.1), 130-int(a*0.3), a))
eyes.filter(ImageFilter.GaussianBlur(1.5)).save(os.path.join(OUT, 'entity/beetle_car_eyes.png'))

# item icon 16x16 (top view of the beetle)
ic = Image.new('RGBA', (16, 16), (0, 0, 0, 0)); d = ImageDraw.Draw(ic)
d.ellipse((3, 4, 12, 15), fill=(150, 98, 40, 255), outline=(60, 32, 12, 255))
d.line((7, 5, 7, 14), fill=(60, 32, 12, 255)); d.ellipse((4, 5, 7, 8), fill=(240, 190, 110, 255))
d.ellipse((5, 1, 10, 5), fill=(110, 70, 28, 255), outline=(60, 32, 12, 255)); d.line((7, 0, 7, 2), fill=(40, 22, 8, 255))
d.point([(5, 3), (9, 3)], fill=(255, 220, 120, 255))
for yy in (6, 9, 12): d.line((1, yy, 3, yy+1), fill=(60, 32, 12, 255)); d.line((12, yy+1, 14, yy), fill=(60, 32, 12, 255))
ic.save(os.path.join(OUT, 'item/beetle_car.png'))
print('textures ok', SKIN)
