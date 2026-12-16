#!/usr/bin/env python3
"""Generate the poster-style store graphics: writes src/*.html, renders out/*.png with headless chromium.
Run: python3 store/graphics/build.py   (needs chromium-browser, Pillow)"""
import os, subprocess
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
RAW = "../../shots/raw/"  # relative to src/*.html
CHROME = "chromium-browser"

CSS = """
@font-face{font-family:"Adwaita Sans Local";src:url(../fonts/AdwaitaSans-Regular.ttf);font-weight:100 900}
*{box-sizing:border-box;margin:0}
html,body{width:%(w)dpx;height:%(h)dpx;overflow:hidden}
body{position:relative;background:radial-gradient(ellipse 55%% 45%% at 0%% 100%%,rgba(5,8,15,.8),rgba(5,8,15,0)),linear-gradient(90deg,rgba(5,8,15,.72) 0%%,rgba(5,8,15,.35) 38%%,rgba(5,8,15,0) 60%%),#05080f url(../bg/night-sky.png) center/cover no-repeat;font-family:"Adwaita Sans Local",system-ui,sans-serif;-webkit-font-smoothing:antialiased}
.grid{position:absolute;display:flex;gap:%(gap)dpx;transform:translate(-50%%,-50%%) rotate(-30deg)}
.col{display:flex;flex-direction:column;gap:%(gap)dpx;flex:none}
.card{position:relative;width:%(cw)dpx;border-radius:%(cr)dpx;overflow:hidden;flex:none;border:1px solid #3a3a3a;background:#000}
.card i{position:absolute;inset:0;background-repeat:no-repeat}
.hd{display:flex;align-items:center;justify-content:flex-start;padding:0 %(hp)dpx;font-weight:800;text-transform:uppercase;letter-spacing:.04em;line-height:1.02}
.hd.w{background:#fff;color:#000}.hd.b{background:#000;color:#fff;}
.cap{position:absolute;display:flex;align-items:center;gap:%(lg)dpx;color:#fff;font-weight:400;letter-spacing:.14em;text-transform:uppercase;font-size:%(fs)dpx;white-space:nowrap}
.cap.bare{background:none;border:0;padding:0}
.cap img{width:%(lo)dpx;height:%(lo)dpx;border-radius:22%%;display:block}
.h1{position:absolute;color:#fff;font-weight:400;text-transform:uppercase;letter-spacing:.06em;line-height:1.05}
"""

SITE_IMG = "../../../site/img/"  # public site screens, used by the og target

def card(shot, y, h, cw, raw=None):
    s = cw / 1080.0
    return (f'<div class="card" style="height:{round(h*s)}px"><i style="background-image:url({raw or RAW}{shot}.png);'
            f'background-size:{cw}px auto;background-position:0 -{round(y*s)}px"></i></div>')

def hdcard(text, tone, hpx, fs):
    return f'<div class="card hd {tone}" style="height:{hpx}px;font-size:{fs}px">{text}</div>'

def page(name, w, h, body, *, ang=120, cut=52, gap=36, cw=380, cr=44, hp=40, fs=26):
    big = w > 1000 and h > 1000
    css = CSS % dict(w=w, h=h, ang=ang, cut=cut, gap=gap, cw=cw, cr=cr, hp=hp, fs=fs, lg=14 if big else 8, cp=10 if big else 5, cq=22 if big else 12, lo=56 if big else 28)
    html = f'<!doctype html><meta charset="utf-8"><title>{name}</title><style>{css}</style><body>{body}</body>'
    open(os.path.join(HERE, "src", name + ".html"), "w").write(html)
    out = os.path.join(HERE, "out", name + ".png")
    tmp = out + ".tmp.png"
    subprocess.run([CHROME, "--headless", "--no-sandbox", "--disable-gpu", "--hide-scrollbars",
                    "--allow-file-access-from-files", f"--window-size={w},{h}", "--force-device-scale-factor=1",
                    "--virtual-time-budget=3000", f"--screenshot={tmp}",
                    "file://" + os.path.join(HERE, "src", name + ".html")], check=True, capture_output=True)
    Image.open(tmp).convert("RGB").save(out, optimize=True)  # 24-bit, no alpha
    os.remove(tmp)

def corners(w, h, m, fs, bottom_left=False, bare=True, badge=True):
    side = "left" if bottom_left else "right"
    b = f'<div class="cap{" bare" if bare else ""}" style="left:{m}px;top:{m}px"><img src="../../../site/favicon.svg" alt=""><span>Sukkiri Launcher</span></div>' if badge else ""
    return (b +
            f'<div class="cap" style="{side}:{m}px;{"bottom" if bottom_left else "top"}:{m}px;{"" if bottom_left else "height:%dpx;"%(fs*2+10)}text-transform:none;letter-spacing:.05em;font-weight:400;opacity:.7">sukkirilauncher.com</div>')

def grid(cols, cx, cy, offs):
    cs = "".join(f'<div class="col" style="margin-top:{o}px">{"".join(c)}</div>' for c, o in zip(cols, offs))
    return f'<div class="grid" style="left:{cx}px;top:{cy}px">{cs}</div>'

# ---- collages (1080x1920): upright headline, tilted pair of big card columns below ----
CW = 500
def collage1():
    c = lambda s, y, h: card(s, y, h, CW)
    cols = [
        [c("apps-dark", 140, 1500), c("settings-light", 300, 1400)],
        [c("menu-light", 1340, 1060), c("theme-light", 330, 1500)],
    ]
    body = ('<div class="h1" style="left:80px;top:190px;font-size:84px">Sukkiri<br>launcher</div>'
            + grid(cols, 690, 1320, [-90, 150]) + corners(1080, 1920, 64, 26))
    page("screenshot-1-collage", 1080, 1920, body, cw=CW, gap=40, cr=46, hp=36)

def collage2():
    c = lambda s, y, h: card(s, y, h, CW)
    cols = [
        [c("settings-dark", 300, 1500), c("apps-light", 140, 1400)],
        [c("home-light", 150, 1300), c("theme-dark", 330, 1500)],
    ]
    body = ('<div class="h1" style="left:80px;top:190px;font-size:84px">Lightweight<br>low RAM</div>'
            + grid(cols, 690, 1320, [-90, 150]) + corners(1080, 1920, 64, 26))
    page("screenshot-2-collage", 1080, 1920, body, cw=CW, gap=40, cr=46, hp=36)

# ---- upright (1080x1920) ----
def upright(n, name, shot, line1, line2, tone="a", crop=(100, 2000)):
    pw = 700
    y0, hh = crop
    ph = round(hh * pw / 1080)
    body = (f'<div class="h1" style="left:80px;top:210px;font-size:84px">{line1}<br>{line2}</div>'
            f'<div style="position:absolute;right:90px;top:520px;width:{pw}px;height:{ph}px;border-radius:64px;overflow:hidden;border:1px solid #3a3a3a;background:#000">'
            f'<img src="{RAW}{shot}.png" style="width:100%;display:block;margin-top:-{round(y0*pw/1080)}px"></div>'
            + corners(1080, 1920, 64, 26))
    page(f"screenshot-{n}-{name}", 1080, 1920, body)

# ---- feature graphic (1024x500) ----
def feature():
    cw = 250
    c = lambda s, y, h: card(s, y, h, cw)
    cols = [
        [c("apps-dark", 140, 1500), c("settings-light", 300, 1900)],
        [c("theme-light", 330, 1500), c("home-light", 150, 1900)],
    ]
    body = ('<img src="../../../site/favicon.svg" alt="" style="position:absolute;left:48px;top:96px;width:76px;height:76px;border-radius:22%">'
            '<div class="h1" style="left:48px;top:192px;font-size:50px">Sukkiri<br>launcher</div>'
            + grid(cols, 790, 250, [-50, 60]) + corners(1024, 500, 28, 14, True, False, False))
    page("feature-graphic", 1024, 500, body, cw=cw, gap=24, cr=30, hp=22)

# ---- social card (1200x630, site/img/og.png) ----
def og():
    cw = 300
    c = lambda s, y, h: card(s, y, h, cw, SITE_IMG)
    cols = [
        [c("apps-light", 140, 1500), c("settings", 300, 1900)],
        [c("theme-light", 330, 1500), c("home", 150, 1900)],
    ]
    body = ('<img src="../../../site/favicon.svg" alt="" style="position:absolute;left:56px;top:104px;width:164px;height:164px;border-radius:22%">'
            '<div class="h1" style="left:56px;top:298px;font-size:64px">Sukkiri<br>launcher</div>'
            + grid(cols, 1010, 330, [-40, 20]) + corners(1200, 630, 34, 17, True, False, False))
    page("og", 1200, 630, body, cw=cw, gap=28, cr=34, hp=26, fs=30)
    import shutil
    shutil.copyfile(os.path.join(HERE, "out", "og.png"), os.path.join(HERE, "..", "..", "site", "img", "og.png"))

if __name__ == "__main__":
    os.makedirs(os.path.join(HERE, "src"), exist_ok=True); os.makedirs(os.path.join(HERE, "out"), exist_ok=True)
    import sys
    if sys.argv[1:] == ["og"]:  # social card only (needs just site/img)
        og(); sys.exit()
    og(); feature(); collage1(); collage2()
    upright(3, "home", "home", "Clean", "home", crop=(120, 1850))
    upright(4, "apps", "apps-light", "Find apps", "fast", "b", crop=(100, 1700))
    upright(5, "themes", "theme-light", "Pick a", "theme", crop=(100, 1800))
    upright(6, "settings", "settings-dark", "Your", "way", "b", crop=(100, 1750))
