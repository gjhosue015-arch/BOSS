#!/usr/bin/env python3
"""Genera modelos GeckoLib basicos (con volumen), animaciones, texturas, sonidos y la estructura de la arena.
Son modelos de partida: abrelos en Blockbench para esculpirlos mejor."""
import json, os, gzip, struct, random, subprocess, math
from PIL import Image, ImageDraw

R = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "src", "main", "resources")
A = os.path.join(R, "assets", "vharok")
D = os.path.join(R, "data", "vharok")
def w(path, data, raw=False):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(data if raw else json.dumps(data, indent=1))

def cube(o, s, uv, rot=None, pivot=None, inflate=0):
    c = {"origin": o, "size": s, "uv": uv}
    if inflate: c["inflate"] = inflate
    if rot: c["rotation"] = rot; c["pivot"] = pivot
    return c

def geo(ident, tw, th, bones, h=4, off=1.5):
    return {"format_version": "1.12.0", "minecraft:geometry": [{
        "description": {"identifier": ident, "texture_width": tw, "texture_height": th,
                        "visible_bounds_width": 6, "visible_bounds_height": h, "visible_bounds_offset": [0, off, 0]},
        "bones": bones}]}

def bone(name, pivot, parent=None, cubes=None, rot=None):
    b = {"name": name, "pivot": pivot}
    if parent: b["parent"] = parent
    if rot: b["rotation"] = rot
    if cubes: b["cubes"] = cubes
    return b

# ---------------- VHAROK (aprox. 3 bloques = 48 px) ----------------
vh = [
 bone("root", [0, 0, 0]),
 bone("leg_l", [2.5, 18, 0], "root", [cube([0, 0, -2.5], [5, 18, 5], [0, 0]), cube([-0.5, 0, -3.5], [6, 3, 7], [20, 0])]),
 bone("leg_r", [-2.5, 18, 0], "root", [cube([-5, 0, -2.5], [5, 18, 5], [0, 24]), cube([-5.5, 0, -3.5], [6, 3, 7], [20, 24])]),
 bone("body", [0, 18, 0], "root", [cube([-6, 18, -3.5], [12, 10, 7], [40, 0]), cube([-7.5, 28, -4.5], [15, 8, 9], [40, 17]),
                                   cube([-4, 18, -3], [8, 3, 6], [0, 48])]),
 bone("head", [0, 36, 0], "body", [cube([-4, 36, -4], [8, 8, 8], [0, 60]), cube([-2.5, 35, -4.8], [5, 3, 2], [32, 60])]),
 bone("horn_l", [3, 43, 0], "head", [cube([2.5, 43, -1], [2, 4, 2], [64, 60]), cube([3.5, 46.5, -0.8], [1.6, 4, 1.6], [64, 66]),
                                      cube([4.2, 50, -0.6], [1.2, 3, 1.2], [64, 72])]),
 bone("horn_r", [-3, 43, 0], "head", [cube([-4.5, 43, -1], [2, 4, 2], [76, 60]), cube([-5.1, 46.5, -0.8], [1.6, 4, 1.6], [76, 66]),
                                       cube([-5.4, 50, -0.6], [1.2, 3, 1.2], [76, 72])]),
 bone("arm_l", [9, 34, 0], "body", [cube([7.5, 20, -2.5], [5, 16, 5], [0, 82]), cube([7, 16, -3], [6, 5, 6], [20, 82]),
                                     cube([12, 33, -3], [3, 3, 6], [44, 82])]),
 bone("arm_r", [-9, 34, 0], "body", [cube([-12.5, 20, -2.5], [5, 16, 5], [0, 98]), cube([-13, 16, -3], [6, 5, 6], [20, 98]),
                                      cube([-15, 33, -3], [3, 3, 6], [44, 98])]),
 bone("cloak", [0, 30, 4], "body", [cube([-7, 8, 3.5], [14, 24, 2], [64, 82]), cube([-6, 2, 4.5], [12, 8, 2], [64, 108]),
                                     cube([-4.5, -2, 5.5], [9, 5, 2], [90, 108])]),
 bone("ring1", [0, 26, 0], "root", [cube([-14, 25, -0.75], [28, 1.5, 1.5], [0, 112]), cube([-0.75, 25, -14], [1.5, 1.5, 28], [0, 116]),
                                     cube([10, 25, -10], [3, 1.5, 3], [0, 120])]),
 bone("ring2", [0, 40, 0], "root", [cube([-10, 39, -0.75], [20, 1.5, 1.5], [0, 112]), cube([-0.75, 39, -10], [1.5, 1.5, 20], [0, 116])]),
]
w(f"{A}/geo/entity/vharok.geo.json", geo("geometry.vharok", 128, 128, vh, h=5, off=2))

# ---------------- GUSANO (sin ojos) ----------------
worm = [bone("root", [0, 0, 0])]
for i, (sz, y) in enumerate([(7, 0), (6, 0), (5, 0), (4, 0), (3, 0)]):
    worm.append(bone(f"seg{i}", [0, 0, -i * 5], "root",
                     [cube([-sz / 2, 0, -i * 5 - 2.5], [sz, sz * 0.8, 5], [0, i * 14])]))
worm.append(bone("mouth", [0, 3, 3], "root", [cube([-3, 0, 2.5], [6, 4, 4], [32, 0]), cube([-2, -1, 6], [1, 2, 1], [32, 10]),
                                              cube([1, -1, 6], [1, 2, 1], [36, 10])]))
w(f"{A}/geo/entity/void_worm.geo.json", geo("geometry.void_worm", 64, 128, worm, h=1, off=0.3))

# ---------------- ESPADA NEGRA (cae punta abajo) ----------------
sw = [bone("root", [0, 0, 0]),
      bone("sword", [0, 16, 0], "root", [cube([-1, 4, -0.5], [2, 22, 1], [0, 0]), cube([-0.5, 0, -0.4], [1, 4, 0.8], [8, 0]),
                                         cube([-3.5, 25, -1.5], [7, 2, 3], [0, 26]), cube([-1, 27, -1], [2, 8, 2], [0, 32])])]
w(f"{A}/geo/entity/black_sword.geo.json", geo("geometry.black_sword", 32, 48, sw, h=3, off=1))

# ---------------- KATANA ----------------
kt = [bone("root", [0, 0, 0]),
      bone("blade", [0, 6, 0], "root", [cube([-0.5, 6, -0.75], [1, 24, 1.5], [0, 0]), cube([-0.25, 6, -1.1], [0.5, 24, 0.6], [8, 0]),
                                         cube([-0.5, 30, -0.5], [1, 2, 1], [16, 0])]),
      bone("guard", [0, 5, 0], "root", [cube([-1.8, 5, -1.8], [3.6, 1, 3.6], [0, 28])]),
      bone("grip", [0, 0, 0], "root", [cube([-0.8, -6, -0.8], [1.6, 11, 1.6], [0, 34]), cube([-1, -7, -1], [2, 1, 2], [8, 34])])]
w(f"{A}/geo/item/black_katana.geo.json", geo("geometry.black_katana", 32, 48, kt, h=3, off=0.5))

# ---------------- ANIMACIONES ----------------
def kf(frames): return {str(k): v for k, v in frames.items()}
def anim(length, bones, loop=False, hold=False):
    a = {"animation_length": length, "bones": bones}
    if loop: a["loop"] = True
    elif hold: a["loop"] = "hold_on_last_frame"
    return a

vanim = {
 "animation.vharok.idle": anim(3, {
    "body": {"position": kf({0: [0, 0, 0], 1.5: [0, 0.6, 0], 3: [0, 0, 0]}), "rotation": kf({0: [0, 0, 0], 1.5: [2, 0, 0], 3: [0, 0, 0]})},
    "arm_l": {"rotation": kf({0: [0, 0, -4], 1.5: [0, 0, -8], 3: [0, 0, -4]})},
    "arm_r": {"rotation": kf({0: [0, 0, 4], 1.5: [0, 0, 8], 3: [0, 0, 4]})},
    "cloak": {"rotation": kf({0: [4, 0, 0], 1.5: [9, 0, 2], 3: [4, 0, 0]})},
    "ring1": {"rotation": kf({0: [0, 0, 0], 3: [0, 360, 0]}), "position": kf({0: [0, 0, 0], 1.5: [0, 1, 0], 3: [0, 0, 0]})},
    "ring2": {"rotation": kf({0: [0, 360, 0], 3: [0, 0, 0]})}}, loop=True),
 "animation.vharok.walk": anim(1, {
    "leg_l": {"rotation": kf({0: [30, 0, 0], 0.5: [-30, 0, 0], 1: [30, 0, 0]})},
    "leg_r": {"rotation": kf({0: [-30, 0, 0], 0.5: [30, 0, 0], 1: [-30, 0, 0]})},
    "arm_l": {"rotation": kf({0: [-25, 0, -4], 0.5: [25, 0, -4], 1: [-25, 0, -4]})},
    "arm_r": {"rotation": kf({0: [25, 0, 4], 0.5: [-25, 0, 4], 1: [25, 0, 4]})},
    "body": {"rotation": kf({0: [8, 0, 0], 1: [8, 0, 0]}), "position": kf({0: [0, 0, 0], 0.25: [0, 0.8, 0], 0.5: [0, 0, 0], 0.75: [0, 0.8, 0], 1: [0, 0, 0]})},
    "cloak": {"rotation": kf({0: [15, 0, 0], 0.5: [22, 0, 0], 1: [15, 0, 0]})},
    "ring1": {"rotation": kf({0: [0, 0, 0], 1: [0, 360, 0]})}}, loop=True),
 "animation.vharok.spawn": anim(4, {
    "root": {"position": kf({0: [0, -48, 0], 2: [0, -6, 0], 3: [0, 0, 0]})},
    "head": {"rotation": kf({0: [50, 0, 0], 2.5: [50, 0, 0], 3.2: [-20, 0, 0], 4: [0, 0, 0]})},
    "arm_l": {"rotation": kf({0: [0, 0, 0], 2.6: [0, 0, -10], 3.4: [0, 0, -80], 4: [0, 0, -30]})},
    "arm_r": {"rotation": kf({0: [0, 0, 0], 2.6: [0, 0, 10], 3.4: [0, 0, 80], 4: [0, 0, 30]})},
    "ring1": {"rotation": kf({0: [0, 0, 0], 4: [0, 720, 0]})}}),
 "animation.vharok.melee": anim(0.8, {
    "arm_r": {"rotation": kf({0: [0, 0, 0], 0.25: [-140, 0, 20], 0.45: [40, 0, -10], 0.8: [0, 0, 0]})},
    "body": {"rotation": kf({0: [0, 0, 0], 0.25: [-10, 25, 0], 0.45: [15, -30, 0], 0.8: [0, 0, 0]})}}),
 "animation.vharok.portal": anim(2, {
    "arm_l": {"rotation": kf({0: [0, 0, 0], 0.4: [-150, 0, -20], 1.6: [-150, 0, -20], 2: [0, 0, 0]})},
    "arm_r": {"rotation": kf({0: [0, 0, 0], 0.4: [-150, 0, 20], 1.6: [-150, 0, 20], 2: [0, 0, 0]})},
    "head": {"rotation": kf({0: [0, 0, 0], 0.5: [-25, 0, 0], 1.6: [-25, 0, 0], 2: [0, 0, 0]})},
    "ring1": {"rotation": kf({0: [0, 0, 0], 2: [0, 1080, 0]})}}),
 "animation.vharok.rain": anim(2.5, {
    "arm_r": {"rotation": kf({0: [0, 0, 0], 0.5: [-175, 0, 10], 2: [-175, 0, 10], 2.5: [0, 0, 0]})},
    "body": {"rotation": kf({0: [0, 0, 0], 0.5: [-12, 0, 0], 2: [-12, 0, 0], 2.5: [0, 0, 0]})},
    "head": {"rotation": kf({0: [0, 0, 0], 0.5: [-30, 0, 0], 2: [-30, 0, 0], 2.5: [0, 0, 0]})},
    "ring2": {"rotation": kf({0: [0, 0, 0], 2.5: [0, 900, 0]})}}),
 "animation.vharok.death": anim(4, {
    "leg_l": {"rotation": kf({0: [0, 0, 0], 1.5: [-70, 0, 0], 4: [-70, 0, 0]})},
    "leg_r": {"rotation": kf({0: [0, 0, 0], 1.5: [-70, 0, 0], 4: [-70, 0, 0]})},
    "body": {"rotation": kf({0: [0, 0, 0], 1.5: [25, 0, 0], 3: [60, 0, 0], 4: [90, 0, 0]}), "position": kf({0: [0, 0, 0], 3: [0, -12, 0], 4: [0, -16, 0]})},
    "head": {"rotation": kf({0: [0, 0, 0], 2: [40, 0, 0], 4: [60, 0, 0]})},
    "arm_l": {"rotation": kf({0: [0, 0, 0], 4: [0, 0, -60]})},
    "arm_r": {"rotation": kf({0: [0, 0, 0], 4: [0, 0, 60]})},
    "ring1": {"position": kf({0: [0, 0, 0], 4: [0, -26, 0]})},
    "ring2": {"position": kf({0: [0, 0, 0], 4: [0, -38, 0]})}}, hold=True),
}
w(f"{A}/animations/entity/vharok.animation.json", {"format_version": "1.8.0", "animations": vanim})

segs = {f"seg{i}": {"position": kf({0: [0, 0, 0], 0.4: [math.sin(i) * 1.2, 0, 0], 0.8: [0, 0, 0]})} for i in range(5)}
w(f"{A}/animations/entity/void_worm.animation.json", {"format_version": "1.8.0", "animations": {
  "animation.worm.idle": anim(2, {"mouth": {"rotation": kf({0: [0, 0, 0], 1: [8, 0, 0], 2: [0, 0, 0]})}}, loop=True),
  "animation.worm.crawl": anim(0.8, {**{f"seg{i}": {"position": kf({0: [math.sin(i) * 1.5, 0, 0], 0.4: [-math.sin(i) * 1.5, 0, 0], 0.8: [math.sin(i) * 1.5, 0, 0]})} for i in range(5)},
                                      "mouth": {"rotation": kf({0: [0, 0, 0], 0.4: [10, 0, 0], 0.8: [0, 0, 0]})}}, loop=True)}})
w(f"{A}/animations/entity/black_sword.animation.json", {"format_version": "1.8.0", "animations": {
  "animation.sword.fall": anim(1, {"sword": {"rotation": kf({0: [0, 0, 0], 1: [0, 360, 0]})}}, loop=True)}})
w(f"{A}/animations/item/black_katana.animation.json", {"format_version": "1.8.0", "animations": {
  "animation.katana.swing": anim(0.5, {"root": {"rotation": kf({0: [0, 0, 0], 0.15: [-50, 0, 20], 0.3: [40, 0, -25], 0.5: [0, 0, 0]})}}),
  "animation.katana.slash": anim(0.6, {"root": {"rotation": kf({0: [0, 0, 0], 0.2: [-70, 0, 60], 0.4: [60, 0, -120], 0.6: [0, 0, 0]}),
                                                 "position": kf({0: [0, 0, 0], 0.3: [0, 0, 4], 0.6: [0, 0, 0]})}})}})

# ---------------- TEXTURAS ----------------
random.seed(7)
def tex(path, size, base, glow=None, rects=(), noise=14):
    img = Image.new("RGBA", size, (0, 0, 0, 0 if glow else 255))
    px = img.load()
    if glow:  # textura de brillo: solo las zonas indicadas
        d = ImageDraw.Draw(img)
        for r in rects: d.rectangle(r, fill=glow)
    else:
        for x in range(size[0]):
            for y in range(size[1]):
                n = random.randint(-noise, noise)
                px[x, y] = tuple(max(0, min(255, c + n)) for c in base) + (255,)
        d = ImageDraw.Draw(img)
        for r in rects: d.rectangle(r, fill=(120, 40, 200, 255))
    os.makedirs(os.path.dirname(path), exist_ok=True); img.save(path)

# ojos/runas de Vharok: franja de la cara (cubo del hocico) y anillos
tex(f"{A}/textures/entity/vharok.png", (128, 128), (22, 12, 32), rects=[(0, 112, 64, 128)])
tex(f"{A}/textures/entity/vharok_glowing.png", (128, 128), None, glow=(170, 70, 255, 255), rects=[(0, 112, 64, 128), (8, 66, 16, 68), (40, 60, 44, 62)])
tex(f"{A}/textures/entity/void_worm.png", (64, 128), (28, 10, 40), noise=18)
tex(f"{A}/textures/entity/black_sword.png", (32, 48), (14, 10, 20), rects=[(0, 26, 20, 30)])
tex(f"{A}/textures/item/black_katana.png", (32, 48), (12, 12, 16), rects=[(8, 0, 12, 24), (0, 28, 16, 30)])
tex(f"{A}/textures/item/black_katana_glowing.png", (32, 48), None, glow=(170, 70, 255, 255), rects=[(8, 0, 12, 24), (0, 28, 16, 30)])

# ---------------- SONIDOS (sinteticos con ffmpeg, reemplazalos por los tuyos) ----------------
S = f"{A}/sounds"
def snd(rel, expr, dur, extra=""):
    p = f"{S}/{rel}.ogg"; os.makedirs(os.path.dirname(p), exist_ok=True)
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "lavfi", "-i", f"{expr}", "-t", str(dur),
                    "-af", extra or "volume=0.8", "-ac", "1", "-ar", "44100", "-c:a", "libvorbis", p], check=True)
snd("vharok/ambient", "sine=f=55:d=3", 3, "tremolo=f=3:d=0.7,afade=t=in:d=0.5,afade=t=out:st=2:d=1,volume=0.9")
snd("vharok/spawn", "anoisesrc=d=4:c=brown:a=0.9", 4, "lowpass=f=300,afade=t=in:d=2,afade=t=out:st=3:d=1,volume=2")
snd("vharok/rumble", "anoisesrc=d=1:c=brown:a=0.9", 1, "lowpass=f=120,volume=2.5")
snd("vharok/attack1", "anoisesrc=d=0.5:c=pink:a=0.8", 0.5, "highpass=f=800,afade=t=out:st=0.2:d=0.3")
snd("vharok/attack2", "anoisesrc=d=0.5:c=white:a=0.6", 0.5, "highpass=f=1500,afade=t=out:st=0.15:d=0.35")
snd("vharok/hurt1", "sine=f=140:d=0.6", 0.6, "vibrato=f=12:d=0.6,afade=t=out:st=0.2:d=0.4,volume=1.2")
snd("vharok/hurt2", "sine=f=180:d=0.5", 0.5, "vibrato=f=9:d=0.7,afade=t=out:st=0.2:d=0.3,volume=1.2")
snd("vharok/death", "sine=f=90:d=4", 4, "vibrato=f=5:d=0.8,afade=t=out:st=1:d=3,volume=1.5")
snd("vharok/portal", "sine=f=300:d=2", 2, "vibrato=f=20:d=0.9,aecho=0.8:0.8:60:0.5,afade=t=out:st=1:d=1")
snd("vharok/sword_warn", "sine=f=900:d=1.5", 1.5, "tremolo=f=12:d=0.9,afade=t=out:st=1:d=0.5")
snd("vharok/sword_impact", "anoisesrc=d=0.6:c=brown:a=1", 0.6, "lowpass=f=900,afade=t=out:st=0.1:d=0.5,volume=2")
snd("worm/bite", "sine=f=500:d=0.3", 0.3, "vibrato=f=30:d=1,afade=t=out:st=0.1:d=0.2")
snd("katana/swing", "anoisesrc=d=0.4:c=white:a=0.5", 0.4, "highpass=f=2000,afade=t=in:d=0.1,afade=t=out:st=0.15:d=0.25")
snd("katana/slash", "sine=f=1200:d=0.6", 0.6, "vibrato=f=6:d=0.5,aecho=0.8:0.7:40:0.4,afade=t=out:st=0.2:d=0.4")

ev = lambda *names: {"sounds": [f"vharok:{n}" for n in names]}
w(f"{A}/sounds.json", {
 "vharok.ambient": {"subtitle": "subtitles.vharok.ambient", **ev("vharok/ambient")},
 "vharok.spawn": {"subtitle": "subtitles.vharok.spawn", **ev("vharok/spawn")},
 "vharok.rumble": ev("vharok/rumble"),
 "vharok.attack": {"subtitle": "subtitles.vharok.attack", **ev("vharok/attack1", "vharok/attack2")},
 "vharok.hurt": {"subtitle": "subtitles.vharok.hurt", **ev("vharok/hurt1", "vharok/hurt2")},
 "vharok.death": {"subtitle": "subtitles.vharok.death", **ev("vharok/death")},
 "vharok.portal": {"subtitle": "subtitles.vharok.portal", **ev("vharok/portal")},
 "vharok.sword_warn": {"subtitle": "subtitles.vharok.sword_warn", **ev("vharok/sword_warn")},
 "vharok.sword_impact": {"subtitle": "subtitles.vharok.sword_impact", **ev("vharok/sword_impact")},
 "worm.bite": ev("worm/bite"),
 "katana.swing": {"subtitle": "subtitles.katana.swing", **ev("katana/swing")},
 "katana.slash": {"subtitle": "subtitles.katana.slash", **ev("katana/slash")},
})

# ---------------- LANG / MODELOS / BLOCKSTATE ----------------
w(f"{A}/lang/es_es.json", {
 "itemGroup.vharok": "Vharok", "block.vharok.altar": "Altar Runico", "item.vharok.black_katana": "Katana Umbria",
 "item.vharok.vharok_spawn_egg": "Huevo generador de Vharok", "entity.vharok.vharok": "Vharok", "entity.vharok.void_worm": "Gusano del Vacio",
 "entity.vharok.black_sword": "Espada Negra",
 "subtitles.vharok.ambient": "Vharok murmura", "subtitles.vharok.spawn": "Vharok emerge", "subtitles.vharok.attack": "Vharok ataca",
 "subtitles.vharok.hurt": "Vharok se queja", "subtitles.vharok.death": "Vharok cae", "subtitles.vharok.portal": "Se abre un portal",
 "subtitles.vharok.sword_warn": "Espadas se aproximan", "subtitles.vharok.sword_impact": "Espada impacta",
 "subtitles.katana.swing": "Katana golpea", "subtitles.katana.slash": "Corte morado"})
w(f"{A}/lang/en_us.json", {
 "itemGroup.vharok": "Vharok", "block.vharok.altar": "Runic Altar", "item.vharok.black_katana": "Umbral Katana",
 "item.vharok.vharok_spawn_egg": "Vharok Spawn Egg", "entity.vharok.vharok": "Vharok", "entity.vharok.void_worm": "Void Worm",
 "entity.vharok.black_sword": "Black Sword"})
w(f"{A}/blockstates/altar.json", {"variants": {"": {"model": "vharok:block/altar"}}})
w(f"{A}/models/block/altar.json", {"parent": "minecraft:block/cube_all", "textures": {"all": "vharok:block/altar"}})
w(f"{A}/models/item/altar.json", {"parent": "vharok:block/altar"})
w(f"{A}/models/item/vharok_spawn_egg.json", {"parent": "minecraft:item/template_spawn_egg"})
w(f"{A}/models/item/black_katana.json", {"parent": "minecraft:builtin/entity", "gui_light": "front", "display": {
  "thirdperson_righthand": {"rotation": [0, 90, 55], "translation": [0, 4, 0.5], "scale": [0.85, 0.85, 0.85]},
  "firstperson_righthand": {"rotation": [0, -90, 25], "translation": [1.13, 3.2, 1.13], "scale": [0.68, 0.68, 0.68]},
  "gui": {"rotation": [30, 225, 0], "scale": [0.6, 0.6, 0.6]}, "ground": {"scale": [0.5, 0.5, 0.5]}}})
# textura del altar (negro con runas moradas)
img = Image.new("RGBA", (16, 16), (15, 8, 22, 255)); d = ImageDraw.Draw(img)
d.rectangle((0, 0, 15, 15), outline=(40, 15, 70, 255)); d.rectangle((6, 3, 9, 12), fill=(150, 60, 230, 255)); d.rectangle((3, 6, 12, 9), fill=(150, 60, 230, 255))
os.makedirs(f"{A}/textures/block", exist_ok=True); img.save(f"{A}/textures/block/altar.png")

# ---------------- DATA ----------------
w(f"{D}/loot_tables/entities/vharok.json", {"type": "minecraft:entity", "pools": [{"rolls": 1, "entries": [{"type": "minecraft:item", "name": "vharok:black_katana"}]}]})
w(f"{D}/worldgen/structure/arena.json", {"type": "minecraft:jigsaw", "biomes": "#vharok:has_arena", "step": "surface_structures",
  "spawn_overrides": {}, "terrain_adaptation": "beard_thin", "start_pool": "vharok:arena/start", "size": 1,
  "start_height": {"absolute": 0}, "project_start_to_heightmap": "WORLD_SURFACE_WG", "max_distance_from_center": 80, "use_expansion_hack": False})
w(f"{D}/worldgen/template_pool/arena/start.json", {"fallback": "minecraft:empty", "elements": [{"weight": 1, "element": {
  "element_type": "minecraft:single_pool_element", "location": "vharok:arena", "processors": "minecraft:empty", "projection": "rigid"}}]})
w(f"{D}/worldgen/structure_set/arena.json", {"structures": [{"structure": "vharok:arena", "weight": 1}],
  "placement": {"type": "minecraft:random_spread", "spacing": 48, "separation": 20, "salt": 1469283}})
w(f"{D}/tags/worldgen/biome/has_arena.json", {"values": ["#minecraft:is_overworld"]})
w(f"{D}/tags/blocks/mineable_none.json", {"values": []})

# ---------------- ESTRUCTURA arena.nbt (arena circular negra, sin paredes) ----------------
def s_(v): b = v.encode(); return struct.pack(">H", len(b)) + b
def tag(t, name, payload): return bytes([t]) + s_(name) + payload
def i_(n): return struct.pack(">i", n)
def comp(items): return b"".join(items) + b"\x00"
def lst(t, payloads): return bytes([t]) + i_(len(payloads)) + b"".join(payloads)

palette = ["minecraft:polished_blackstone", "minecraft:blackstone", "minecraft:crying_obsidian", "vharok:altar", "minecraft:air", "minecraft:polished_blackstone_bricks"]
RAD, H = 20, 7
size = 2 * RAD + 1
blocks = []
for x in range(size):
    for z in range(size):
        dx, dz = x - RAD, z - RAD; dist = math.hypot(dx, dz)
        if dist > RAD + 0.3: continue
        if dist < 0.5: floor = 3 if False else 0
        elif int(dist) in (6, 13, 19): floor = 2 if (x + z) % 3 == 0 else 5
        elif (x + z) % 7 == 0: floor = 1
        else: floor = 0
        blocks.append((x, 0, z, floor if (dx, dz) != (0, 0) else 0))
        for y in range(1, H): blocks.append((x, y, z, 4))
# altar al centro (y=1)
blocks = [b for b in blocks if not (b[0] == RAD and b[2] == RAD and b[1] == 1)]
blocks.append((RAD, 1, RAD, 3))
bl = []
for (x, y, z, st) in blocks:
    bl.append(comp([tag(9, "pos", lst(3, [i_(x), i_(y), i_(z)])), tag(3, "state", i_(st))]))
pal = [comp([tag(8, "Name", s_(n))]) for n in palette]
root = tag(10, "", comp([
    tag(3, "DataVersion", i_(3465)),
    tag(9, "size", lst(3, [i_(size), i_(H), i_(size)])),
    tag(9, "palette", lst(10, pal)),
    tag(9, "blocks", lst(10, bl)),
    tag(9, "entities", lst(10, []))]))
os.makedirs(f"{D}/structures", exist_ok=True)
with gzip.open(f"{D}/structures/arena.nbt", "wb") as f: f.write(root)
print("Assets generados OK")
