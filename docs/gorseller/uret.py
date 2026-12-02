# -*- coding: utf-8 -*-
"""EkransızÇocuk etkinlikleri için 4 aşamalı SVG görseller + galeri üretir."""
import io, os

OUT = r"C:\Users\Ege\Documents\ekransizcocuk\docs\gorseller"
os.makedirs(OUT, exist_ok=True)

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
PURPLE = "#C3BFFB"

S = []


def add(x):
    S.append(x)


# ----------------------------------------------------------------- temel parçalar
def person(cx, top, scale, shirt, hair_col=HAIR, skin=SKIN, smile=True,
           eyes="open", seated=False, legs=True):
    w = 108 * scale
    h = 118 * scale
    head_r = 42 * scale
    head_cy = top - head_r - 8 * scale
    if legs and not seated:
        add(f'<rect x="{cx-34*scale:.1f}" y="{top+h-6:.1f}" width="{26*scale:.1f}" '
            f'height="{72*scale:.1f}" rx="{13*scale:.1f}" fill="{shirt}"/>')
        add(f'<rect x="{cx+8*scale:.1f}" y="{top+h-6:.1f}" width="{26*scale:.1f}" '
            f'height="{72*scale:.1f}" rx="{13*scale:.1f}" fill="{shirt}"/>')
        add(f'<ellipse cx="{cx-21*scale:.1f}" cy="{top+h+70*scale:.1f}" rx="{15*scale:.1f}" '
            f'ry="{9*scale:.1f}" fill="{SKIN_D}"/>')
        add(f'<ellipse cx="{cx+21*scale:.1f}" cy="{top+h+70*scale:.1f}" rx="{15*scale:.1f}" '
            f'ry="{9*scale:.1f}" fill="{SKIN_D}"/>')
    if seated:
        add(f'<ellipse cx="{cx-24*scale:.1f}" cy="{top+h+10*scale:.1f}" rx="{30*scale:.1f}" '
            f'ry="{16*scale:.1f}" fill="{shirt}"/>')
        add(f'<ellipse cx="{cx+24*scale:.1f}" cy="{top+h+10*scale:.1f}" rx="{30*scale:.1f}" '
            f'ry="{16*scale:.1f}" fill="{shirt}"/>')
    add(f'<rect x="{cx - w/2:.1f}" y="{top:.1f}" width="{w:.1f}" height="{h:.1f}" '
        f'rx="{26*scale:.1f}" fill="{shirt}"/>')
    add(f'<rect x="{cx - 10*scale:.1f}" y="{head_cy + head_r - 6:.1f}" width="{20*scale:.1f}" '
        f'height="{16*scale:.1f}" fill="{SKIN_D}"/>')
    add(f'<circle cx="{cx:.1f}" cy="{head_cy:.1f}" r="{head_r:.1f}" fill="{skin}"/>')
    add(f'<path d="M {cx-head_r:.1f} {head_cy-4*scale:.1f} '
        f'a {head_r:.1f} {head_r:.1f} 0 0 1 {2*head_r:.1f} 0 '
        f'q {-6*scale:.1f} {-16*scale:.1f} {-head_r:.1f} {-14*scale:.1f} '
        f'q {-head_r+6*scale:.1f} {-2*scale:.1f} {-head_r:.1f} {14*scale:.1f} z" '
        f'fill="{hair_col}"/>')
    ey = head_cy + 2 * scale
    if eyes == "happy":
        for dx in (-16, 6):
            add(f'<path d="M {cx+dx*scale:.1f} {ey:.1f} q {5*scale:.1f} {-6*scale:.1f} {10*scale:.1f} 0" '
                f'stroke="{INK}" stroke-width="{3.2*scale:.1f}" fill="none" stroke-linecap="round"/>')
    else:
        for dx in (-11, 11):
            add(f'<circle cx="{cx+dx*scale:.1f}" cy="{ey:.1f}" r="{3.6*scale:.1f}" fill="{INK}"/>')
    if smile:
        add(f'<path d="M {cx-11*scale:.1f} {head_cy+18*scale:.1f} q {11*scale:.1f} {11*scale:.1f} {22*scale:.1f} 0" '
            f'stroke="{INK}" stroke-width="{3.2*scale:.1f}" fill="none" stroke-linecap="round"/>')
    else:
        add(f'<line x1="{cx-8*scale:.1f}" y1="{head_cy+20*scale:.1f}" '
            f'x2="{cx+8*scale:.1f}" y2="{head_cy+20*scale:.1f}" stroke="{INK}" '
            f'stroke-width="{3.2*scale:.1f}" stroke-linecap="round"/>')
    for dx in (-24, 24):
        add(f'<circle cx="{cx+dx*scale:.1f}" cy="{head_cy+12*scale:.1f}" r="{5*scale:.1f}" '
            f'fill="#E89B8A" opacity="0.45"/>')
    return head_cy


def arm(x1, y1, x2, y2, scale=1.0, shirt=TEAL, skin=SKIN):
    add(f'<path d="M {x1:.1f} {y1:.1f} Q {(x1+x2)/2:.1f} {(y1+y2)/2 + 18*scale:.1f} {x2:.1f} {y2:.1f}" '
        f'stroke="{shirt}" stroke-width="{17*scale:.1f}" fill="none" stroke-linecap="round"/>')
    add(f'<circle cx="{x2:.1f}" cy="{y2:.1f}" r="{10*scale:.1f}" fill="{skin}"/>')


def floor(rug=True):
    add(f'<rect x="0" y="410" width="550" height="140" fill="{TEAL_L}" opacity="0.45"/>')
    if rug:
        add(f'<ellipse cx="275" cy="470" rx="215" ry="52" fill="#FFFFFF" opacity="0.55"/>')


def table():
    add(f'<ellipse cx="275" cy="424" rx="205" ry="16" fill="{INK}" opacity="0.07"/>')
    add(f'<rect x="80" y="352" width="390" height="62" rx="16" fill="{WOOD}"/>')
    add(f'<rect x="80" y="352" width="390" height="12" rx="6" fill="{WOOD_D}"/>')


def bowl(cx, with_water=False, level=1.0, beans=0, lift=0.0):
    y = 300 - lift
    add(f'<path d="M {cx-52} {y} L {cx+52} {y} L {cx+38} {y+52} Q {cx} {y+62} {cx-38} {y+52} Z" '
        f'fill="#FFFFFF" stroke="{MUTED}" stroke-width="3" stroke-linejoin="round"/>')
    add(f'<ellipse cx="{cx}" cy="{y}" rx="52" ry="10" fill="#FFFFFF" stroke="{MUTED}" stroke-width="3"/>')
    if with_water:
        top = y + (1 - level) * 14
        add(f'<path d="M {cx-45:.1f} {top+6:.1f} Q {cx:.1f} {top-6:.1f} {cx+45:.1f} {top+6:.1f} '
            f'L {cx+40:.1f} {y+8+14*level:.1f} Q {cx:.1f} {y+18+14*level:.1f} '
            f'{cx-40:.1f} {y+8+14*level:.1f} Z" fill="{WATER}"/>')
        add(f'<path d="M {cx-30:.1f} {top+8:.1f} q 12 -5 24 0" stroke="#FFFFFF" opacity="0.6" '
            f'stroke-width="3" fill="none" stroke-linecap="round"/>')
    for i in range(beans):
        bx = cx - 34 + (i % 7) * 11
        by = y + 4 + (i // 7) * 10
        add(f'<ellipse cx="{bx}" cy="{by}" rx="4.4" ry="3.2" fill="#C98B4B"/>')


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


def panel(px, py, n, caption, draw, cap_color=MUTED):
    add(f'<g transform="translate({px},{py})">')
    add(f'<rect width="550" height="550" rx="30" fill="#FFFFFF"/>')
    add(f'<rect x="1.5" y="1.5" width="547" height="547" rx="29" fill="none" stroke="{TEAL_L}" stroke-width="3"/>')
    add(f'<g clip-path="url(#panelClip)">')
    draw()
    add('</g>')
    badge(n)
    add(f'<text x="275" y="518" text-anchor="middle" font-family="Nunito, Segoe UI, sans-serif" '
        f'font-size="24" font-weight="600" fill="{cap_color}">{caption}</text>')
    add('</g>')


# ----------------------------------------------------------------- yeni nesneler
def block(x, y, w=62, h=40, color="#F2C14E"):
    add(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="9" fill="{color}"/>')
    add(f'<rect x="{x}" y="{y}" width="{w}" height="{h*0.32:.0f}" rx="9" fill="#FFFFFF" opacity="0.28"/>')


def spoon(x, y, rot=0, scale=1.0):
    add(f'<g transform="rotate({rot} {x} {y})">'
        f'<rect x="{x-4*scale}" y="{y-38*scale}" width="{8*scale}" height="{70*scale}" rx="{4*scale}" fill="{WOOD}"/>'
        f'<ellipse cx="{x}" cy="{y-42*scale}" rx="{17*scale}" ry="{12*scale}" fill="{WOOD}" stroke="{WOOD_D}" stroke-width="2"/>'
        f'</g>')


def bottle(cx, cy, color=WATER, fill=0.8, shake=0):
    w, h = 92, 190
    x = cx - w / 2
    y = cy - h / 2
    add(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="26" fill="#FFFFFF" opacity="0.9" '
        f'stroke="{MUTED}" stroke-width="3"/>')
    fh = (h - 24) * fill
    add(f'<rect x="{x+6}" y="{y+h-12-fh:.1f}" width="{w-12}" height="{fh:.1f}" rx="20" fill="{color}"/>')
    add(f'<rect x="{cx-16}" y="{y-16}" width="32" height="20" rx="6" fill="{MUTED}"/>')
    add(f'<rect x="{cx-20}" y="{y-26}" width="40" height="14" rx="7" fill="{TEAL}"/>')
    if shake:
        for i, dy in enumerate((-14, 0, 14)):
            add(f'<path d="M {cx+w/2+16} {cy+dy} q 12 -6 22 0" stroke="{AMBER}" stroke-width="5" '
                f'fill="none" stroke-linecap="round" opacity="0.8"/>')


def flashlight(x, y, beam_to=(550, 250)):
    add(f'<rect x="{x}" y="{y-16}" width="76" height="32" rx="10" fill="{INDIGO}"/>')
    add(f'<rect x="{x+66}" y="{y-22}" width="18" height="44" rx="7" fill={chr(34)+AMBER+chr(34)}/>')
    add(f'<path d="M {x+84} {y-22} L {beam_to[0]} {beam_to[1]-90} L {beam_to[0]} {beam_to[1]+90} '
        f'L {x+84} {y+22} Z" fill="#FFF3C4" opacity="0.55"/>')


def shadow_rabbit(cx, cy, s=1.0):
    add(f'<ellipse cx="{cx}" cy="{cy}" rx="{46*s}" ry="{34*s}" fill="{INK}" opacity="0.55"/>')
    add(f'<circle cx="{cx-16*s}" cy="{cy-40*s}" r="{26*s}" fill="{INK}" opacity="0.55"/>')
    for dx in (-30, -4):
        add(f'<ellipse cx="{cx+dx*s}" cy="{cy-82*s}" rx="{9*s}" ry="{26*s}" fill="{INK}" opacity="0.55"/>')
    add(f'<circle cx="{cx-24*s}" cy="{cy-46*s}" r="{4*s}" fill="{CREAM}"/>')
    add(f'<circle cx="{cx-8*s}" cy="{cy-46*s}" r="{4*s}" fill="{CREAM}"/>')


def mirror_frame(cx, cy, w=190, h=240):
    add(f'<rect x="{cx-w/2}" y="{cy-h/2}" width="{w}" height="{h}" rx="24" fill="{AMBER_L}" '
        f'stroke="{AMBER}" stroke-width="6"/>')
    add(f'<ellipse cx="{cx}" cy="{cy}" rx="{w/2-26}" ry="{h/2-26}" fill="#DDF3F8"/>')
    add(f'<path d="M {cx-52} {cy-40} q 22 -26 54 -18" stroke="#FFFFFF" stroke-width="7" fill="none" '
        f'stroke-linecap="round" opacity="0.8"/>')


def cloth(cx, cy, w=150, h=110, rot=0):
    add(f'<g transform="rotate({rot} {cx} {cy})">'
        f'<path d="M {cx-w/2} {cy-h/2} Q {cx} {cy-h/2-16} {cx+w/2} {cy-h/2} '
        f'L {cx+w/2-10} {cy+h/2} Q {cx} {cy+h/2+14} {cx-w/2+10} {cy+h/2} Z" '
        f'fill="{PURPLE}" opacity="0.9"/>'
        f'<path d="M {cx-w/2+12} {cy-6} Q {cx} {cy-18} {cx+w/2-12} {cy-6}" stroke="#FFFFFF" '
        f'stroke-width="4" fill="none" opacity="0.6"/></g>')


def tape_grid():
    add(f'<rect x="0" y="410" width="550" height="140" fill="{TEAL_L}" opacity="0.45"/>')
    for i in range(4):
        x = 150 + i * 68
        add(f'<rect x="{x}" y="452" width="60" height="60" rx="6" fill="none" stroke="{AMBER}" '
            f'stroke-width="5" stroke-dasharray="10 6"/>')
    add(f'<text x="180" y="492" font-family="Nunito, sans-serif" font-size="22" font-weight="700" '
        f'fill="{MUTED}" text-anchor="middle">1</text>')
    add(f'<text x="248" y="492" font-family="Nunito, sans-serif" font-size="22" font-weight="700" '
        f'fill="{MUTED}" text-anchor="middle">2</text>')
    add(f'<text x="316" y="492" font-family="Nunito, sans-serif" font-size="22" font-weight="700" '
        f'fill="{MUTED}" text-anchor="middle">3</text>')
    add(f'<text x="384" y="492" font-family="Nunito, sans-serif" font-size="22" font-weight="700" '
        f'fill="{MUTED}" text-anchor="middle">4</text>')


def paper_sheet(cx, cy, w=170, h=120, rot=0):
    add(f'<g transform="rotate({rot} {cx} {cy})">'
        f'<rect x="{cx-w/2}" y="{cy-h/2}" width="{w}" height="{h}" rx="10" fill="#FFFFFF" '
        f'stroke="{WOOD_D}" stroke-width="3"/>'
        f'<line x1="{cx-w/2+16}" y1="{cy-14}" x2="{cx+w/2-20}" y2="{cy-14}" stroke="{TEAL_L}" stroke-width="5"/>'
        f'<line x1="{cx-w/2+16}" y1="{cy+10}" x2="{cx+w/2-40}" y2="{cy+10}" stroke="{TEAL_L}" stroke-width="5"/>'
        f'</g>')


def chair(cx, floor_y, color=WOOD):
    add(f'<rect x="{cx-46}" y="{floor_y-150}" width="92" height="14" rx="6" fill="{color}"/>')
    add(f'<rect x="{cx-46}" y="{floor_y-150}" width="14" height="110" rx="6" fill="{color}"/>')
    add(f'<rect x="{cx+32}" y="{floor_y-150}" width="14" height="110" rx="6" fill="{color}"/>')
    add(f'<rect x="{cx-46}" y="{floor_y-150}" width="92" height="52" rx="8" fill="{color}" opacity="0.55"/>')


def sparkle(cx, cy, s=1.0, color=AMBER):
    add(f'<path d="M {cx} {cy-14*s} L {cx+4*s} {cy-4*s} L {cx+14*s} {cy} L {cx+4*s} {cy+4*s} '
        f'L {cx} {cy+14*s} L {cx-4*s} {cy+4*s} L {cx-14*s} {cy} L {cx-4*s} {cy-4*s} Z" fill="{color}"/>')


# ----------------------------------------------------------------- belge iskeleti
def svg_doc(title, subtitle, panels, file_name, safety="", cap_color=MUTED):
    S.clear()
    W, H = 1160, 1300
    add(f'<svg xmlns="http://www.w3.org/2000/svg" width="{W}" height="{H}" viewBox="0 0 {W} {H}">')
    add('<defs><clipPath id="panelClip"><rect width="550" height="550" rx="30"/></clipPath></defs>')
    add(f'<rect width="{W}" height="{H}" fill="{CREAM}"/>')
    add(f'<text x="25" y="58" font-family="Nunito, Segoe UI, sans-serif" font-size="40" '
        f'font-weight="800" fill="{INK}">{title}</text>')
    add(f'<text x="25" y="94" font-family="Nunito, Segoe UI, sans-serif" font-size="22" '
        f'font-weight="600" fill="{MUTED}">{subtitle}</text>')
    add(f'<rect x="25" y="108" width="120" height="6" rx="3" fill="{AMBER}"/>')
    coords = [(20, 130), (590, 130), (20, 700), (590, 700)]
    for i, (cap, fn) in enumerate(panels):
        panel(coords[i][0], coords[i][1], i + 1, cap, fn, cap_color)
    if safety:
        add(f'<text x="25" y="1285" font-family="Nunito, Segoe UI, sans-serif" font-size="19" '
            f'fill="{MUTED}">EkransızÇocuk · {safety}</text>')
    add('</svg>')
    path = os.path.join(OUT, file_name)
    io.open(path, "w", encoding="utf-8", newline="\n").write("\n".join(S))
    return path


# ================================================================= 1. BLOK KULESİ
def blok_1():
    floor()
    person(150, 250, 1.0, TEAL, seated=True, smile=True)
    person(380, 288, 0.7, AMBER, "#4A2F1E", seated=True, smile=True)
    block(238, 412, 66, 42)
    block(312, 412, 66, 42, "#7FD8E8")
    block(386, 412, 66, 42, "#C3BFFB")
    arm(196, 286, 258, 410, 1.0, TEAL)


def blok_2():
    floor()
    person(150, 250, 1.0, TEAL, seated=True, smile=True)
    person(380, 288, 0.7, AMBER, "#4A2F1E", seated=True, smile=True, eyes="open")
    block(238, 412, 66, 42)
    block(312, 412, 66, 42, "#7FD8E8")
    block(275, 366, 66, 42, "#C3BFFB")
    arm(352, 336, 396, 420, 0.7, AMBER)
    sparkle(420, 380, 0.8)


def blok_3():
    floor()
    person(150, 250, 1.0, TEAL, seated=True, smile=True, eyes="happy")
    person(372, 288, 0.7, AMBER, "#4A2F1E", seated=True, smile=True, eyes="happy")
    # dağılmış bloklar
    block(206, 438, 66, 42)
    block(276, 456, 66, 42, "#7FD8E8")
    block(346, 440, 66, 42, "#C3BFFB")
    block(412, 458, 66, 42)
    arm(352, 336, 330, 430, 0.7, AMBER)
    for cx, cy in ((250, 400), (300, 376), (350, 402)):
        add(f'<path d="M {cx} {cy} l 16 -10 M {cx} {cy} l 10 -14 M {cx} {cy} l 16 4" '
            f'stroke="{AMBER}" stroke-width="5" stroke-linecap="round"/>')


def blok_4():
    floor()
    person(150, 250, 1.0, TEAL, seated=True, smile=True, eyes="happy")
    person(388, 288, 0.7, AMBER, "#4A2F1E", seated=True, smile=True, eyes="happy")
    block(248, 420, 66, 42)
    block(312, 420, 66, 42, "#7FD8E8")
    block(280, 374, 66, 42, "#C3BFFB")
    arm(196, 286, 240, 420, 1.0, TEAL)
    for cx, cy in ((300, 330), (330, 312), (360, 334)):
        sparkle(cx, cy, 0.7, AMBER)


# ================================================================= 2. KAŞIK TERAZİSİ
def kt_1():
    add(f'<rect x="0" y="0" width="550" height="550" rx="30" fill="{AMBER_L}" opacity="0.35"/>')
    person(150, 232, 1.0, TEAL, smile=True)
    person(400, 268, 0.74, AMBER, "#4A2F1E", smile=True)
    table()
    bowl(238, beans=21)
    bowl(362, beans=5)
    arm(196, 268, 250, 306, 1.0, TEAL)


def kt_2():
    add(f'<rect x="0" y="0" width="550" height="550" rx="30" fill="{AMBER_L}" opacity="0.35"/>')
    person(150, 232, 1.0, TEAL, smile=True)
    person(400, 268, 0.74, AMBER, "#4A2F1E", smile=True, eyes="open")
    table()
    bowl(238, beans=21)
    bowl(362, beans=5)
    spoon(300, 300, rot=-32, scale=1.0)
    arm(372, 300, 306, 288, 0.74, AMBER)


def kt_3():
    add(f'<rect x="0" y="0" width="550" height="550" rx="30" fill="{AMBER_L}" opacity="0.35"/>')
    person(150, 232, 1.0, TEAL, smile=True)
    person(400, 268, 0.74, AMBER, "#4A2F1E", smile=True)
    table()
    bowl(238, beans=14)
    bowl(362, beans=12)
    spoon(362, 296, rot=12, scale=1.0)
    for i in range(5):
        add(f'<ellipse cx="{344+i*7}" cy="{282-i%3*4}" rx="4" ry="3" fill="#C98B4B"/>')
    arm(372, 300, 366, 292, 0.74, AMBER)


def kt_4():
    add(f'<rect x="0" y="0" width="550" height="550" rx="30" fill="{AMBER_L}" opacity="0.35"/>')
    person(150, 232, 1.0, TEAL, smile=True, eyes="happy")
    person(400, 268, 0.74, AMBER, "#4A2F1E", smile=True, eyes="happy")
    table()
    bowl(238, beans=13)
    bowl(362, beans=13)
    arm(426, 300, 468, 250, 0.74, AMBER)
    sparkle(300, 260, 0.8)


# ================================================================= 3. RENKLİ SU ŞİŞESİ
def rs_1():
    floor(rug=False)
    person(160, 250, 0.95, TEAL, seated=True, smile=True)
    person(390, 282, 0.72, AMBER, "#4A2F1E", seated=True, smile=True)
    bottle(390, 400, WATER, 0.8)
    arm(196, 286, 320, 420, 0.95, TEAL)


def rs_2():
    floor(rug=False)
    person(160, 250, 0.95, TEAL, seated=True, smile=True)
    person(390, 282, 0.72, AMBER, "#4A2F1E", seated=True, smile=True)
    bottle(380, 396, WATER, 0.8, shake=1)
    arm(372, 330, 392, 360, 0.72, AMBER)
    add(f'<path d="M 330 300 q 10 -12 20 0" stroke="{TEAL}" stroke-width="4" fill="none" stroke-linecap="round"/>')


def rs_3():
    floor(rug=False)
    person(160, 250, 0.95, TEAL, seated=True, smile=True)
    person(390, 282, 0.72, AMBER, "#4A2F1E", seated=True, smile=True, eyes="open")
    bottle(360, 400, WATER_D, 0.75)
    # girdap
    add(f'<path d="M 350 384 q 14 -10 22 0 q -14 10 -22 0" stroke="#FFFFFF" stroke-width="3" '
        f'fill="none" opacity="0.7"/>')
    arm(372, 330, 350, 372, 0.72, AMBER)


def rs_4():
    floor(rug=False)
    person(160, 250, 0.95, TEAL, seated=True, smile=True, eyes="happy")
    person(390, 282, 0.72, AMBER, "#4A2F1E", seated=True, smile=True, eyes="happy")
    bottle(360, 400, WATER, 0.75)
    add(f'<path d="M 300 300 q 22 -18 44 0" stroke="{TEAL}" stroke-width="5" fill="none" '
        f'stroke-linecap="round" opacity="0.8"/>')
    sparkle(440, 330, 0.8)


# ================================================================= 4. FENER GÖLGE
def fg_1():
    add(f'<rect x="0" y="0" width="550" height="550" rx="30" fill="#1B302D"/>')
    add(f'<rect x="0" y="410" width="550" height="140" fill="#12302B"/>')
    person(120, 250, 1.0, TEAL, seated=True, smile=True)
    flashlight(180, 300, (520, 300))
    add(f'<circle cx="300" cy="300" r="66" fill="#FFF3C4" opacity="0.35"/>')


def fg_2():
    add(f'<rect x="0" y="0" width="550" height="550" rx="30" fill="#1B302D"/>')
    add(f'<rect x="0" y="410" width="550" height="140" fill="#12302B"/>')
    person(120, 250, 1.0, TEAL, seated=True, smile=True)
    flashlight(180, 300, (520, 300))
    shadow_rabbit(400, 300, 1.25)
    add(f'<circle cx="330" cy="300" r="52" fill="#FFF3C4" opacity="0.30"/>')


def fg_3():
    add(f'<rect x="0" y="0" width="550" height="550" rx="30" fill="#1B302D"/>')
    add(f'<rect x="0" y="410" width="550" height="140" fill="#12302B"/>')
    person(120, 250, 1.0, TEAL, seated=True, smile=True, eyes="open")
    person(300, 288, 0.7, AMBER, "#4A2F1E", seated=True, smile=True)
    flashlight(360, 320, (540, 300))
    add(f'<circle cx="440" cy="300" r="46" fill="#FFF3C4" opacity="0.35"/>')


def fg_4():
    add(f'<rect x="0" y="0" width="550" height="550" rx="30" fill="#1B302D"/>')
    add(f'<rect x="0" y="410" width="550" height="140" fill="#12302B"/>')
    person(120, 250, 1.0, TEAL, seated=True, smile=True, eyes="happy")
    person(290, 288, 0.7, AMBER, "#4A2F1E", seated=True, smile=True, eyes="happy")
    flashlight(360, 320, (540, 300))
    shadow_rabbit(430, 290, 1.6)
    for cx, cy in ((300, 220), (340, 200), (380, 224)):
        sparkle(cx, cy, 0.7, "#FFE9A8")


# ================================================================= 5. AYNA CE-EE
def ayna_1():
    add(f'<rect x="0" y="0" width="550" height="550" rx="30" fill="{TEAL_L}" opacity="0.5"/>')
    floor(rug=True)
    mirror_frame(275, 250, 210, 260)
    person(195, 320, 0.62, AMBER, "#4A2F1E", seated=True, smile=True)
    person(470, 250, 0.95, TEAL, smile=True)


def ayna_2():
    add(f'<rect x="0" y="0" width="550" height="550" rx="30" fill="{TEAL_L}" opacity="0.5"/>')
    floor(rug=True)
    mirror_frame(265, 250, 210, 260)
    person(195, 320, 0.62, AMBER, "#4A2F1E", seated=True, smile=True, eyes="happy")
    person(455, 250, 0.95, TEAL, smile=True, eyes="happy")
    arm(430, 296, 300, 320, 0.95, TEAL)
    add(f'<text x="120" y="150" font-family="Nunito, sans-serif" font-size="30" font-weight="700" '
        f'fill="{TEAL}">ce-ee!</text>')


def ayna_3():
    add(f'<rect x="0" y="0" width="550" height="550" rx="30" fill="{TEAL_L}" opacity="0.5"/>')
    floor(rug=True)
    mirror_frame(275, 250, 210, 260)
    cloth(275, 250, 190, 250)
    person(195, 320, 0.62, AMBER, "#4A2F1E", seated=True, smile=False)
    person(470, 250, 0.95, TEAL, smile=True)
    arm(446, 296, 360, 250, 0.95, TEAL)


def ayna_4():
    add(f'<rect x="0" y="0" width="550" height="550" rx="30" fill="{TEAL_L}" opacity="0.5"/>')
    floor(rug=True)
    mirror_frame(275, 250, 210, 260)
    person(195, 320, 0.62, AMBER, "#4A2F1E", seated=True, smile=True, eyes="happy")
    person(470, 250, 0.95, TEAL, smile=True, eyes="happy")
    cloth(120, 430, 90, 70, rot=-14)
    for cx, cy in ((400, 170), (430, 150), (460, 174)):
        sparkle(cx, cy, 0.7)


# ================================================================= üretim
JOBS = [
    dict(file="blok-kulesi-asamalar.svg", title="Blok Kulesi ve Yıkma",
         sub="6-12 ay · Bilişsel · Hazırlık yok · 4 aşama",
         panels=[("Bloklar dizilir", blok_1), ("Bebeğe uzatılır", blok_2),
                 ("Kule devrilir", blok_3), ("Yeniden kurulur", blok_4)],
         safety="bloklar yumuşak olmalı, bebek yanında oturmalı."),
    dict(file="kasik-terazisi-asamalar.svg", title="Mutfakta Kaşık Terazisi",
         sub="2-3 yaş · Bilişsel · Hazırlık 1 dk · 4 aşama",
         panels=[("İki kase hazırlanır", kt_1), ("Kaşıkla alınır", kt_2),
                 ("Boş kaseye dökülür", kt_3), ("Ağırlıklar eşitlenir", kt_4)],
         safety="nohut ağza götürülmesin, çocuk yakından izlenmeli."),
    dict(file="renkli-su-sisesi-asamalar.svg", title="Renkli Su Şişesi",
         sub="2-3 yaş · Bilişsel · Hazırlık 3 dk · 4 aşama",
         panels=[("Şişe doldurulur", rs_1), ("Birlikte sallanır", rs_2),
                 ("Suyun dönüşü izlenir", rs_3), ("Su durulur, sakinleşilir", rs_4)],
         safety="kapak bantla sabitlenmeli, cam yerine plastik şişe."),
    dict(file="fener-golge-asamalar.svg", title="El Feneriyle Gölge Avı",
         sub="2-3 yaş · Bilişsel · Hazırlık yok · 4 aşama",
         panels=[("Oda loşlaştırılır", fg_1), ("El gölgesi yapılır", fg_2),
                 ("Çocuk feneri alır", fg_3), ("Gölge büyütülür", fg_4)],
         safety="fener göze tutulmamalı.", cap_color="#DDF3F8"),
    dict(file="ayna-ce-ee-asamalar.svg", title="Ayna Karşısında Ce-ee",
         sub="6-12 ay · Dil ve ortak dikkat · Hazırlık 1 dk · 4 aşama",
         panels=[("Ayna göz hizasına konur", ayna_1), ("Mimikler yapılır", ayna_2),
                 ("Ayna örtülür", ayna_3), ("“Ce-ee!” denir", ayna_4)],
         safety="kırılmaz ayna kullanılmalı."),
]

made = []
for job in JOBS:
    p = svg_doc(job["title"], job["sub"], job["panels"], job["file"], job["safety"])
    made.append((job["title"], job["sub"], job["file"], os.path.getsize(p)))
    print("yazildi:", job["file"], os.path.getsize(p), "bayt")

# ----------------------------------------------------------------- galeri
cards = []
all_items = [
    ("Süngerle Su Aktarma", "13-24 ay · Motor ve duyusal · Hırçın", "sunger-su-aktarma-asamalar.svg"),
    ("Ayna Karşısında Ce-ee", "6-12 ay · Dil ve ortak dikkat · Sıkılmış", "ayna-ce-ee-asamalar.svg"),
    ("Blok Kulesi ve Yıkma", "6-12 ay · Bilişsel · Enerjik", "blok-kulesi-asamalar.svg"),
    ("Mutfakta Kaşık Terazisi", "2-3 yaş · Bilişsel · Sıkılmış", "kasik-terazisi-asamalar.svg"),
    ("Renkli Su Şişesi", "2-3 yaş · Bilişsel · Hırçın", "renkli-su-sisesi-asamalar.svg"),
    ("El Feneriyle Gölge Avı", "2-3 yaş · Bilişsel · Sıkılmış", "fener-golge-asamalar.svg"),
]
for title, sub, file in all_items:
    cards.append(f"""
      <a class="card" href="{file}" target="_blank" rel="noopener">
        <div class="thumb"><img src="{file}" alt="{title}" loading="lazy"></div>
        <div class="meta"><b>{title}</b><span>{sub}</span></div>
      </a>""")

html = f"""<!DOCTYPE html>
<html lang="tr"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">
<title>EkransızÇocuk · Etkinlik görselleri</title>
<style>
 :root{{--bg:#EAF4F1;--card:#fff;--ink:#12302B;--mu:#4F6E69;--teal:#0F766E;--amber:#D97706}}
 *{{box-sizing:border-box}}
 body{{margin:0;background:var(--bg);color:var(--ink);font-family:Nunito,'Segoe UI',system-ui,sans-serif}}
 header{{max-width:1180px;margin:0 auto;padding:28px 20px 8px;display:flex;align-items:center;gap:12px;flex-wrap:wrap}}
 h1{{font-size:30px;margin:0}}
 .pill{{background:#D5F0EA;color:var(--teal);border-radius:99px;padding:5px 12px;font-weight:800;font-size:13px}}
 .pill.amber{{background:#FDEBC8;color:#8A4B04}}
 main{{max-width:1180px;margin:0 auto;padding:8px 20px 48px}}
 .grid{{display:grid;grid-template-columns:repeat(auto-fill,minmax(330px,1fr));gap:18px}}
 .card{{background:var(--card);border-radius:22px;text-decoration:none;color:inherit;
   box-shadow:0 10px 26px -20px rgba(15,70,62,.6);overflow:hidden;display:block;
   transition:transform .15s ease, box-shadow .15s ease}}
 .card:hover{{transform:translateY(-3px);box-shadow:0 18px 34px -22px rgba(15,70,62,.75)}}
 .thumb{{aspect-ratio:1/1;overflow:hidden;background:#F4FAF8}}
 .thumb img{{width:100%;height:100%;object-fit:contain;object-position:top center;display:block;padding:6px}}
 .meta{{padding:12px 16px 16px}}
 .meta b{{display:block;font-size:17px}}
 .meta span{{font-size:13px;color:var(--mu)}}
 footer{{max-width:1180px;margin:0 auto;padding:0 20px 40px;color:var(--mu);font-size:13px}}
 code{{background:#fff;padding:2px 6px;border-radius:6px}}
</style></head>
<body>
<header>
  <h1>Etkinlik görselleri</h1>
  <span class="pill">4 aşamalı</span>
  <span class="pill">vektör · SVG</span>
  <span class="pill amber">EkransızÇocuk</span>
</header>
<main><div class="grid">{''.join(cards)}</div></main>
<footer>Kartlara tıklayınca görselin büyük hâli açılır. Dosyalar <code>docs/gorseller/</code> altında;
uygulamada kapak, sunumda veya baskıda bozulmadan kullanılabilir.</footer>
</body></html>
"""
gal = os.path.join(OUT, "galeri.html")
io.open(gal, "w", encoding="utf-8", newline="\n").write(html)
print("galeri:", gal)
