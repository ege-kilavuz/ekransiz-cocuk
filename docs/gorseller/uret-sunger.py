# -*- coding: utf-8 -*-
"""Süngerle su aktarma etkinliği için 4 aşamalı SVG görsel üretir."""
import io, os

OUT_DIR = r"C:\Users\Ege\Documents\ekransizcocuk\docs\gorseller"
os.makedirs(OUT_DIR, exist_ok=True)

CREAM = "#EAF4F1"
TEAL = "#0F766E"
TEAL_L = "#D5F0EA"
INDIGO = "#4338CA"
AMBER = "#D97706"
AMBER_L = "#FDEBC8"
INK = "#12302B"
MUTED = "#4F6E69"
SKIN = "#E8B48A"
SKIN_D = "#D79A6C"
HAIR = "#3B2A22"
WATER = "#7FD8E8"
WATER_D = "#4FB6CC"
WOOD = "#F0E2CC"
WOOD_D = "#DCC7A8"

S = []


def add(x):
    S.append(x)


def person(cx, top, scale, shirt, hair_col, skin=SKIN, smile=True, eyes="open"):
    """Üst gövde + kafa. top: gövdenin üst y'si."""
    w = 108 * scale
    h = 118 * scale
    head_r = 42 * scale
    head_cy = top - head_r - 8 * scale
    add(f'<rect x="{cx - w/2:.1f}" y="{top:.1f}" width="{w:.1f}" height="{h:.1f}" '
        f'rx="{26*scale:.1f}" fill="{shirt}"/>')
    # boyun
    add(f'<rect x="{cx - 10*scale:.1f}" y="{head_cy + head_r - 6:.1f}" width="{20*scale:.1f}" '
        f'height="{16*scale:.1f}" fill="{SKIN_D}"/>')
    # kafa
    add(f'<circle cx="{cx:.1f}" cy="{head_cy:.1f}" r="{head_r:.1f}" fill="{skin}"/>')
    # saç
    add(f'<path d="M {cx-head_r:.1f} {head_cy-4*scale:.1f} '
        f'a {head_r:.1f} {head_r:.1f} 0 0 1 {2*head_r:.1f} 0 '
        f'q {-6*scale:.1f} {-16*scale:.1f} {-head_r:.1f} {-14*scale:.1f} '
        f'q {-head_r+6*scale:.1f} {-2*scale:.1f} {-head_r:.1f} {14*scale:.1f} z" '
        f'fill="{hair_col}"/>')
    # gözler
    ey = head_cy + 2 * scale
    if eyes == "happy":
        add(f'<path d="M {cx-16*scale:.1f} {ey:.1f} q {5*scale:.1f} {-6*scale:.1f} {10*scale:.1f} 0" '
            f'stroke="{INK}" stroke-width="{3.2*scale:.1f}" fill="none" stroke-linecap="round"/>')
        add(f'<path d="M {cx+6*scale:.1f} {ey:.1f} q {5*scale:.1f} {-6*scale:.1f} {10*scale:.1f} 0" '
            f'stroke="{INK}" stroke-width="{3.2*scale:.1f}" fill="none" stroke-linecap="round"/>')
    else:
        add(f'<circle cx="{cx-11*scale:.1f}" cy="{ey:.1f}" r="{3.6*scale:.1f}" fill="{INK}"/>')
        add(f'<circle cx="{cx+11*scale:.1f}" cy="{ey:.1f}" r="{3.6*scale:.1f}" fill="{INK}"/>')
    # ağız
    if smile:
        add(f'<path d="M {cx-11*scale:.1f} {head_cy+18*scale:.1f} q {11*scale:.1f} {11*scale:.1f} {22*scale:.1f} 0" '
            f'stroke="{INK}" stroke-width="{3.2*scale:.1f}" fill="none" stroke-linecap="round"/>')
    else:
        add(f'<line x1="{cx-8*scale:.1f}" y1="{head_cy+20*scale:.1f}" '
            f'x2="{cx+8*scale:.1f}" y2="{head_cy+20*scale:.1f}" stroke="{INK}" '
            f'stroke-width="{3.2*scale:.1f}" stroke-linecap="round"/>')
    # yanak
    add(f'<circle cx="{cx-24*scale:.1f}" cy="{head_cy+12*scale:.1f}" r="{5*scale:.1f}" fill="#E89B8A" opacity="0.45"/>')
    add(f'<circle cx="{cx+24*scale:.1f}" cy="{head_cy+12*scale:.1f}" r="{5*scale:.1f}" fill="#E89B8A" opacity="0.45"/>')
    return head_cy


def arm(x1, y1, x2, y2, scale, shirt, skin=SKIN):
    add(f'<path d="M {x1:.1f} {y1:.1f} Q {(x1+x2)/2:.1f} {(y1+y2)/2 + 18*scale:.1f} {x2:.1f} {y2:.1f}" '
        f'stroke="{shirt}" stroke-width="{17*scale:.1f}" fill="none" stroke-linecap="round"/>')
    add(f'<circle cx="{x2:.1f}" cy="{y2:.1f}" r="{10*scale:.1f}" fill="{skin}"/>')


def table():
    add(f'<ellipse cx="275" cy="424" rx="205" ry="16" fill="{INK}" opacity="0.07"/>')
    add(f'<rect x="80" y="352" width="390" height="62" rx="16" fill="{WOOD}"/>')
    add(f'<rect x="80" y="352" width="390" height="12" rx="6" fill="{WOOD_D}"/>')


def bowl(cx, with_water, fill_level=1.0):
    add(f'<path d="M {cx-52} 300 L {cx+52} 300 L {cx+38} 352 Q {cx} 362 {cx-38} 352 Z" '
        f'fill="#FFFFFF" stroke="{MUTED}" stroke-width="3" stroke-linejoin="round"/>')
    add(f'<ellipse cx="{cx}" cy="300" rx="52" ry="10" fill="#FFFFFF" stroke="{MUTED}" stroke-width="3"/>')
    if with_water:
        top = 300 + (1 - fill_level) * 14
        add(f'<path d="M {cx-45} {top+4} Q {cx} {top-4} {cx+45} {top+4} '
            f'Q {cx} {top+16} {cx-45} {top+4} Z" fill="{WATER}"/>' if False else
            f'<path d="M {cx-45:.1f} {top+6:.1f} Q {cx:.1f} {top-6:.1f} {cx+45:.1f} {top+6:.1f} '
            f'L {cx+40:.1f} {308+14*fill_level:.1f} Q {cx:.1f} {318+14*fill_level:.1f} '
            f'{cx-40:.1f} {308+14*fill_level:.1f} Z" fill="{WATER}"/>')
        add(f'<path d="M {cx-30:.1f} {top+8:.1f} q 12 -5 24 0" stroke="#FFFFFF" opacity="0.6" '
            f'stroke-width="3" fill="none" stroke-linecap="round"/>')


def sponge(cx, cy, rot=0):
    add(f'<g transform="rotate({rot} {cx} {cy})">'
        f'<rect x="{cx-34}" y="{cy-20}" width="68" height="40" rx="12" fill="#F2C14E"/>'
        f'<rect x="{cx-34}" y="{cy-20}" width="68" height="12" rx="6" fill="#FFD97A"/>'
        f'<circle cx="{cx-12}" cy="{cy+4}" r="3" fill="#D9A32E"/>'
        f'<circle cx="{cx+6}" cy="{cy+10}" r="2.6" fill="#D9A32E"/>'
        f'<circle cx="{cx+18}" cy="{cy-2}" r="2.4" fill="#D9A32E"/>'
        f'</g>')


def drop(cx, cy, s=1.0):
    add(f'<path d="M {cx:.1f} {cy-10*s:.1f} q {7*s:.1f} {12*s:.1f} 0 {18*s:.1f} '
        f'q {-7*s:.1f} {-6*s:.1f} 0 {-18*s:.1f} z" fill="{WATER_D}"/>')


def badge(n):
    add(f'<circle cx="70" cy="70" r="28" fill="{TEAL}"/>')
    add(f'<text x="70" y="81" text-anchor="middle" font-family="Nunito, Segoe UI, sans-serif" '
        f'font-size="30" font-weight="700" fill="#FFFFFF">{n}</text>')


def panel(px, py, n, caption, draw):
    add(f'<g transform="translate({px},{py})">')
    add(f'<rect width="550" height="550" rx="30" fill="#FFFFFF"/>')
    add(f'<rect x="1.5" y="1.5" width="547" height="547" rx="29" fill="none" stroke="{TEAL_L}" stroke-width="3"/>')
    draw()
    badge(n)
    add(f'<text x="275" y="518" text-anchor="middle" font-family="Nunito, Segoe UI, sans-serif" '
        f'font-size="24" font-weight="600" fill="{MUTED}">{caption}</text>')
    add('</g>')


# ------------------------------------------------------------------ PANEL 1
def p1():
    add(f'<rect x="0" y="0" width="550" height="550" rx="30" fill="{CREAM}" opacity="0.55"/>')
    person(150, 232, 1.0, TEAL, HAIR, smile=True)
    person(400, 268, 0.74, AMBER, "#4A2F1E", smile=True)
    table()
    bowl(238, True, 1.0)
    bowl(362, False)
    # ebeveyn kasesini işaret ediyor
    arm(196, 268, 256, 302, 1.0, TEAL)
    # çocuk ellerini masaya koyuyor
    arm(372, 300, 344, 344, 0.74, AMBER)
    arm(428, 300, 452, 344, 0.74, AMBER)


# ------------------------------------------------------------------ PANEL 2
def p2():
    add(f'<rect x="0" y="0" width="550" height="550" rx="30" fill="{CREAM}" opacity="0.55"/>')
    person(150, 232, 1.0, TEAL, HAIR, smile=False)
    person(400, 268, 0.74, AMBER, "#4A2F1E", smile=True)
    table()
    bowl(238, True, 0.8)
    bowl(362, False)
    sponge(238, 316, rot=-10)
    arm(196, 268, 244, 310, 1.0, TEAL)
    arm(372, 300, 340, 344, 0.74, AMBER)
    arm(428, 300, 452, 344, 0.74, AMBER)
    # dikkat çizgileri
    add(f'<path d="M 300 268 q 10 -10 20 0" stroke="{AMBER}" stroke-width="4" fill="none" stroke-linecap="round"/>')
    add(f'<path d="M 312 252 q 10 -10 20 0" stroke="{AMBER}" stroke-width="4" fill="none" stroke-linecap="round"/>')


# ------------------------------------------------------------------ PANEL 3
def p3():
    add(f'<rect x="0" y="0" width="550" height="550" rx="30" fill="{CREAM}" opacity="0.55"/>')
    person(140, 236, 0.98, TEAL, HAIR, smile=True)
    person(392, 266, 0.78, AMBER, "#4A2F1E", smile=True)
    table()
    bowl(238, True, 0.5)
    bowl(366, True, 0.25)
    sponge(366, 272, rot=16)
    # çocuk süngeri kase üstünde sıkıyor
    arm(404, 300, 388, 276, 0.78, AMBER)
    add(f'<circle cx="378" cy="286" r="9" fill="{SKIN}"/>')
    drop(352, 306, 0.9)
    drop(366, 320, 1.0)
    drop(380, 304, 0.8)
    # ebeveyn izliyor
    arm(184, 272, 250, 320, 0.98, TEAL)


# ------------------------------------------------------------------ PANEL 4
def p4():
    add(f'<rect x="0" y="0" width="550" height="550" rx="30" fill="{CREAM}" opacity="0.55"/>')
    person(150, 232, 1.0, TEAL, HAIR, smile=True, eyes="happy")
    person(400, 268, 0.74, AMBER, "#4A2F1E", smile=True, eyes="happy")
    table()
    bowl(238, True, 0.45)
    bowl(362, True, 0.85)
    # su birikintileri
    add(f'<ellipse cx="300" cy="352" rx="22" ry="5" fill="{WATER}" opacity="0.75"/>')
    add(f'<ellipse cx="424" cy="350" rx="14" ry="4" fill="{WATER}" opacity="0.6"/>')
    # ebeveyn baş parmak yukarı
    arm(196, 268, 214, 210, 1.0, TEAL)
    add(f'<circle cx="214" cy="200" r="12" fill="{SKIN}"/>')
    add(f'<rect x="208" y="176" width="10" height="18" rx="5" fill="{SKIN}"/>')
    # çocuk kollarını kaldırıyor
    arm(426, 300, 468, 250, 0.74, AMBER)
    arm(374, 300, 332, 250, 0.74, AMBER)


# ------------------------------------------------------------------ belge
W, H = 1160, 1300
add(f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}">')
add(f'<rect width="{W}" height="{H}" fill="{CREAM}"/>')
add(f'<text x="25" y="58" font-family="Nunito, Segoe UI, sans-serif" font-size="40" '
    f'font-weight="800" fill="{INK}">Süngerle Su Aktarma</text>')
add(f'<text x="25" y="94" font-family="Nunito, Segoe UI, sans-serif" font-size="22" '
    f'font-weight="600" fill="{MUTED}">13-24 ay · Motor ve duyusal · Hazırlık 1 dk · 4 aşama</text>')
add(f'<rect x="25" y="108" width="120" height="6" rx="3" fill="{AMBER}"/>')

panel(20, 130, 1, "İki kase hazırlanır", p1)
panel(590, 130, 2, "Sünger suya batırılır", p2)
panel(20, 700, 3, "Boş kaseye sıkılır", p3)
panel(590, 700, 4, "Aktarım tamamlanır", p4)

add(f'<text x="25" y="1285" font-family="Nunito, Segoe UI, sans-serif" font-size="19" '
    f'fill="{MUTED}">EkransızÇocuk · ebeveyn rehberi görseli — su yüksekliği 2-3 cm’yi geçmemeli, çocuk yanında olmalı.</text>')
add('</svg>')

svg_path = os.path.join(OUT_DIR, "sunger-su-aktarma-asamalar.svg")
io.open(svg_path, "w", encoding="utf-8", newline="\n").write("\n".join(S))

html = f"""<!DOCTYPE html>
<html lang="tr"><head><meta charset="utf-8">
<title>EkransızÇocuk · Süngerle Su Aktarma</title>
<style>
  html,body{{margin:0;background:#DCEBE6;font-family:Nunito,'Segoe UI',sans-serif;color:#12302B}}
  .wrap{{max-width:1200px;margin:0 auto;padding:24px}}
  .top{{display:flex;align-items:center;gap:12px;margin-bottom:16px}}
  .pill{{background:#D5F0EA;color:#0F766E;border-radius:99px;padding:5px 12px;font-weight:800;font-size:13px}}
  .card{{background:#fff;border-radius:24px;box-shadow:0 12px 30px -18px rgba(15,70,62,.5);padding:16px}}
  img{{display:block;width:100%;height:auto;border-radius:16px}}
  p{{color:#4F6E69;font-size:14px;line-height:1.6;margin:14px 4px 0}}
  code{{background:#EAF4F1;padding:2px 6px;border-radius:6px}}
</style></head>
<body><div class="wrap">
  <div class="top"><span class="pill">EkransızÇocuk</span><span class="pill">13-24 ay</span>
  <span class="pill">Motor ve duyusal</span><span class="pill">Hırçın · sakinleştirici</span></div>
  <div class="card"><img src="sunger-su-aktarma-asamalar.svg" alt="Süngerle su aktarma, 4 aşama"></div>
  <p>Su yüksekliği 2-3 cm’yi geçmemeli; çocuk oyun boyunca yanınızda olmalı.
  Dosya: <code>docs/gorseller/sunger-su-aktarma-asamalar.svg</code> — vektör olduğu için
  uygulamada ve baskıda bozulmadan büyür.</p>
</div></body></html>
"""
html_path = os.path.join(OUT_DIR, "sunger-su-aktarma-onizleme.html")
io.open(html_path, "w", encoding="utf-8", newline="\n").write(html)

print("svg:", svg_path, os.path.getsize(svg_path), "bayt")
print("html:", html_path, os.path.getsize(html_path), "bayt")
