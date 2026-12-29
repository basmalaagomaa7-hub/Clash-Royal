"""Generates original game art for Clash Royale 2D (team project).
All shapes are drawn from scratch with cairo. Run: python3 make_sprites.py OUTDIR
"""
import math, os, sys
import cairocffi as cairo

OUT_DIR = sys.argv[1]
os.makedirs(OUT_DIR, exist_ok=True)
S = 2  # images are made at 2x and drawn at 1x in Java (sharper)

TEAMS = {
    "blue": ((0.20, 0.47, 0.93), (0.10, 0.26, 0.62), (0.55, 0.75, 1.0)),
    "red": ((0.88, 0.22, 0.20), (0.56, 0.10, 0.10), (1.0, 0.62, 0.55)),
}
SKIN = (0.98, 0.80, 0.62)
SKIN_D = (0.85, 0.62, 0.45)
INK = (0.13, 0.10, 0.14)
STEEL = (0.80, 0.83, 0.88)
STEEL_D = (0.52, 0.55, 0.62)
WOOD = (0.62, 0.40, 0.20)
WOOD_D = (0.42, 0.26, 0.12)
GOLD = (1.0, 0.82, 0.15)
GOLD_D = (0.80, 0.55, 0.05)


def canvas(w, h):
    surf = cairo.ImageSurface(cairo.FORMAT_ARGB32, w * S, h * S)
    ctx = cairo.Context(surf)
    ctx.scale(S, S)
    ctx.set_line_join(cairo.LINE_JOIN_ROUND)
    ctx.set_line_cap(cairo.LINE_CAP_ROUND)
    return surf, ctx


def save(surf, name):
    surf.write_to_png(os.path.join(OUT_DIR, name + ".png"))


def fill_stroke(ctx, fill, stroke=INK, lw=1.2):
    ctx.set_source_rgb(*fill)
    ctx.fill_preserve()
    ctx.set_source_rgb(*stroke)
    ctx.set_line_width(lw)
    ctx.stroke()


def ellipse(ctx, cx, cy, rx, ry):
    ctx.save()
    ctx.translate(cx, cy)
    ctx.scale(rx, ry)
    ctx.arc(0, 0, 1, 0, 2 * math.pi)
    ctx.restore()


def rrect(ctx, x, y, w, h, r):
    ctx.new_sub_path()
    ctx.arc(x + w - r, y + r, r, -math.pi / 2, 0)
    ctx.arc(x + w - r, y + h - r, r, 0, math.pi / 2)
    ctx.arc(x + r, y + h - r, r, math.pi / 2, math.pi)
    ctx.arc(x + r, y + r, r, math.pi, 3 * math.pi / 2)
    ctx.close_path()


def shadow(ctx, cx, cy, rx, ry):
    ellipse(ctx, cx, cy, rx, ry)
    ctx.set_source_rgba(0, 0, 0, 0.25)
    ctx.fill()


def eyes(ctx, cx, cy, gap=3.0, r=1.1, angry=False):
    for dx in (-gap, gap):
        ctx.arc(cx + dx, cy, r, 0, 2 * math.pi)
        ctx.set_source_rgb(*INK)
        ctx.fill()
    if angry:
        ctx.set_line_width(1.2)
        ctx.set_source_rgb(*INK)
        ctx.move_to(cx - gap - 2, cy - 3)
        ctx.line_to(cx - 1, cy - 1.8)
        ctx.move_to(cx + gap + 2, cy - 3)
        ctx.line_to(cx + 1, cy - 1.8)
        ctx.stroke()


def highlight(ctx, cx, cy, rx, ry, a=0.35):
    ellipse(ctx, cx, cy, rx, ry)
    ctx.set_source_rgba(1, 1, 1, a)
    ctx.fill()


# ---------------------------------------------------------------- troops
def knight(team):
    c, d, l = TEAMS[team]
    surf, ctx = canvas(40, 40)
    shadow(ctx, 20, 35, 13, 3.5)
    # legs
    for lx in (15, 22):
        rrect(ctx, lx, 28, 4, 6, 1.5)
        fill_stroke(ctx, STEEL_D)
    # sword (behind arm)
    ctx.set_line_width(3.2)
    ctx.set_source_rgb(*INK)
    ctx.move_to(31, 25); ctx.line_to(36, 5); ctx.stroke()
    ctx.set_line_width(2.0)
    ctx.set_source_rgb(*STEEL)
    ctx.move_to(31, 25); ctx.line_to(36, 5); ctx.stroke()
    ctx.set_line_width(2.6)
    ctx.set_source_rgb(*WOOD_D)
    ctx.move_to(28, 23); ctx.line_to(35, 25); ctx.stroke()
    # body
    rrect(ctx, 11, 17, 18, 14, 6)
    fill_stroke(ctx, c)
    ctx.rectangle(11.5, 25, 17, 2.2)
    ctx.set_source_rgb(*WOOD_D); ctx.fill()
    ctx.arc(20, 26.1, 1.4, 0, 2 * math.pi)
    ctx.set_source_rgb(*GOLD); ctx.fill()
    # head + helmet
    ctx.arc(20, 13, 7.5, 0, 2 * math.pi)
    fill_stroke(ctx, SKIN)
    ctx.save()
    ctx.arc(20, 13, 8.2, math.pi, 2 * math.pi)
    ctx.line_to(28.2, 14)
    ctx.line_to(11.8, 14)
    ctx.close_path()
    fill_stroke(ctx, STEEL)
    ctx.restore()
    ctx.rectangle(19, 9, 2, 8)
    fill_stroke(ctx, STEEL_D, lw=0.8)
    highlight(ctx, 16.5, 8.5, 2.5, 1.5)
    eyes(ctx, 20, 16, gap=3.2, r=1.0)
    # plume
    ctx.move_to(20, 5)
    ctx.curve_to(23, 0, 28, 1, 29, 4)
    ctx.curve_to(26, 3, 23, 4, 21, 6)
    ctx.close_path()
    fill_stroke(ctx, c, lw=0.9)
    # shield
    ellipse(ctx, 10, 24, 6, 7)
    fill_stroke(ctx, d)
    ctx.set_source_rgb(*GOLD)
    ctx.set_line_width(1.6)
    ctx.move_to(10, 19); ctx.line_to(10, 29)
    ctx.move_to(6, 23.5); ctx.line_to(14, 23.5)
    ctx.stroke()
    save(surf, "knight_" + team)


def archer(team):
    c, d, l = TEAMS[team]
    surf, ctx = canvas(36, 36)
    shadow(ctx, 18, 31, 11, 3)
    # quiver
    ctx.save(); ctx.translate(25, 15); ctx.rotate(0.35)
    rrect(ctx, -2.5, -6, 5, 13, 1.5); fill_stroke(ctx, WOOD)
    for i in (-1.2, 1.2):
        ctx.move_to(i, -6); ctx.line_to(i, -9)
        ctx.set_source_rgb(*INK); ctx.set_line_width(1); ctx.stroke()
        ctx.move_to(i - 1.2, -9); ctx.line_to(i, -11); ctx.line_to(i + 1.2, -9); ctx.close_path()
        ctx.set_source_rgb(*STEEL); ctx.fill()
    ctx.restore()
    # legs + body
    for lx in (13.5, 19):
        rrect(ctx, lx, 24, 3.5, 5.5, 1.3); fill_stroke(ctx, WOOD_D)
    rrect(ctx, 10.5, 16, 15, 11, 5); fill_stroke(ctx, c)
    # hood + face
    ctx.arc(18, 11, 8, 0, 2 * math.pi); fill_stroke(ctx, d)
    ctx.move_to(18, 1); ctx.curve_to(22, 2, 25, 5, 24, 8); ctx.line_to(18, 5); ctx.close_path()
    fill_stroke(ctx, d, lw=0.9)
    ctx.arc(18, 12.5, 5.3, 0, 2 * math.pi); fill_stroke(ctx, SKIN)
    ctx.move_to(13, 8.5); ctx.curve_to(15, 6.5, 21, 6.5, 23, 8.5)
    ctx.set_source_rgb(0.98, 0.72, 0.25); ctx.set_line_width(2.2); ctx.stroke()
    eyes(ctx, 18, 13, gap=2.3, r=0.9)
    # bow
    ctx.arc(6.5, 20, 8.5, -1.25, 1.25)
    ctx.set_source_rgb(*INK); ctx.set_line_width(3); ctx.stroke()
    ctx.arc(6.5, 20, 8.5, -1.25, 1.25)
    ctx.set_source_rgb(*WOOD); ctx.set_line_width(1.8); ctx.stroke()
    ctx.move_to(6.5 + 8.5 * math.cos(-1.25), 20 + 8.5 * math.sin(-1.25))
    ctx.line_to(6.5 + 8.5 * math.cos(1.25), 20 + 8.5 * math.sin(1.25))
    ctx.set_source_rgb(0.95, 0.95, 0.95); ctx.set_line_width(0.6); ctx.stroke()
    save(surf, "archer_" + team)


def giant(team):
    c, d, l = TEAMS[team]
    surf, ctx = canvas(58, 58)
    shadow(ctx, 29, 51, 19, 4.5)
    for lx in (19, 32):
        rrect(ctx, lx, 40, 7, 9, 2.5); fill_stroke(ctx, WOOD_D)
    # arms
    for side in (-1, 1):
        ellipse(ctx, 29 + side * 18, 32, 5.5, 8); fill_stroke(ctx, SKIN)
        ctx.arc(29 + side * 19, 41, 5, 0, 2 * math.pi); fill_stroke(ctx, SKIN)
    # body / shirt
    ellipse(ctx, 29, 33, 15, 13); fill_stroke(ctx, c)
    ctx.move_to(20, 22); ctx.line_to(29, 31); ctx.line_to(38, 22)
    ctx.set_source_rgb(*d); ctx.set_line_width(2); ctx.stroke()
    ctx.rectangle(15, 38, 28, 3.5); ctx.set_source_rgb(*WOOD_D); ctx.fill()
    rrect(ctx, 26, 37.5, 6, 4.5, 1); fill_stroke(ctx, GOLD, lw=0.8)
    highlight(ctx, 23, 27, 5, 3, 0.25)
    # head
    ctx.arc(29, 15, 10.5, 0, 2 * math.pi); fill_stroke(ctx, SKIN)
    highlight(ctx, 25, 9.5, 4, 2.2, 0.45)
    # ears
    for side in (-1, 1):
        ellipse(ctx, 29 + side * 10.5, 16, 2.2, 3); fill_stroke(ctx, SKIN_D, lw=1)
    # beard
    ctx.move_to(20, 18); ctx.curve_to(21, 29, 37, 29, 38, 18)
    ctx.curve_to(34, 22, 24, 22, 20, 18); ctx.close_path()
    fill_stroke(ctx, (0.85, 0.45, 0.12))
    eyes(ctx, 29, 14, gap=4, r=1.3, angry=True)
    save(surf, "giant_" + team)


def musketeer(team):
    c, d, l = TEAMS[team]
    surf, ctx = canvas(40, 40)
    shadow(ctx, 20, 35, 12, 3.3)
    for lx in (15, 21.5):
        rrect(ctx, lx, 27, 3.8, 6.5, 1.3); fill_stroke(ctx, INK)
    # coat
    ctx.move_to(12, 19); ctx.line_to(28, 19); ctx.line_to(30, 31); ctx.line_to(10, 31); ctx.close_path()
    fill_stroke(ctx, c)
    ctx.move_to(20, 19); ctx.line_to(20, 31); ctx.set_source_rgb(*d); ctx.set_line_width(1.2); ctx.stroke()
    # musket (diagonal in front)
    ctx.set_line_width(3.6); ctx.set_source_rgb(*INK)
    ctx.move_to(8, 30); ctx.line_to(36, 9); ctx.stroke()
    ctx.set_line_width(2.4); ctx.set_source_rgb(*STEEL_D)
    ctx.move_to(17, 23.3); ctx.line_to(36, 9); ctx.stroke()
    ctx.set_source_rgb(*WOOD)
    ctx.move_to(8, 30); ctx.line_to(17, 23.3); ctx.stroke()
    # hair + face
    ellipse(ctx, 20, 15, 8, 7.5); fill_stroke(ctx, (0.35, 0.22, 0.15))
    ctx.arc(20, 14.5, 5.6, 0, 2 * math.pi); fill_stroke(ctx, SKIN)
    eyes(ctx, 20, 15, gap=2.3, r=0.9)
    # hat
    ellipse(ctx, 20, 9, 12, 3.5); fill_stroke(ctx, d)
    rrect(ctx, 14, 2.5, 12, 7, 3); fill_stroke(ctx, d)
    ctx.rectangle(14.5, 7, 11, 1.8); ctx.set_source_rgb(*GOLD); ctx.fill()
    # feather
    ctx.move_to(24, 6); ctx.curve_to(29, -1, 36, 1, 37, 6)
    ctx.curve_to(32, 4, 28, 5, 25, 8); ctx.close_path()
    fill_stroke(ctx, (1, 1, 1), lw=0.9)
    save(surf, "musketeer_" + team)


def skeleton(team):
    c, d, l = TEAMS[team]
    surf, ctx = canvas(22, 22)
    shadow(ctx, 11, 19.5, 6.5, 2)
    bone = (0.96, 0.95, 0.90)
    ctx.set_source_rgb(*INK); ctx.set_line_width(2.6)
    for (x1, y1, x2, y2) in ((9, 15, 8, 19), (13, 15, 14, 19), (6, 12, 3, 15), (16, 12, 19, 15)):
        ctx.move_to(x1, y1); ctx.line_to(x2, y2)
    ctx.stroke()
    ctx.set_source_rgb(*bone); ctx.set_line_width(1.4)
    for (x1, y1, x2, y2) in ((9, 15, 8, 19), (13, 15, 14, 19), (6, 12, 3, 15), (16, 12, 19, 15)):
        ctx.move_to(x1, y1); ctx.line_to(x2, y2)
    ctx.stroke()
    rrect(ctx, 7, 11, 8, 5.5, 2); fill_stroke(ctx, bone, lw=1)
    ctx.set_source_rgb(*INK); ctx.set_line_width(0.6)
    for yy in (12.8, 14.6):
        ctx.move_to(8, yy); ctx.line_to(14, yy)
    ctx.stroke()
    ctx.arc(11, 6.5, 5.5, 0, 2 * math.pi); fill_stroke(ctx, bone, lw=1)
    for dx in (-2.1, 2.1):
        ellipse(ctx, 11 + dx, 6.8, 1.4, 1.6); ctx.set_source_rgb(*INK); ctx.fill()
    ctx.rectangle(9.5, 9.6, 3, 1.4); ctx.set_source_rgb(*INK); ctx.fill()
    # team scarf
    ctx.rectangle(7, 10.4, 8, 1.8); fill_stroke(ctx, c, lw=0.6)
    save(surf, "skeleton_" + team)


# ---------------------------------------------------------------- buildings
def cannon(team):
    c, d, l = TEAMS[team]
    surf, ctx = canvas(40, 40)
    shadow(ctx, 20, 33, 15, 4)
    ctx.arc(20, 20, 13, 0, 2 * math.pi); fill_stroke(ctx, WOOD)
    ctx.arc(20, 20, 13, 0, 2 * math.pi)
    ctx.set_source_rgb(*c); ctx.set_line_width(3); ctx.stroke()
    for i in range(8):
        a = i * math.pi / 4
        ctx.arc(20 + 10.5 * math.cos(a), 20 + 10.5 * math.sin(a), 1.3, 0, 2 * math.pi)
        ctx.set_source_rgb(*GOLD); ctx.fill()
    ctx.arc(20, 20, 7, 0, 2 * math.pi); fill_stroke(ctx, WOOD_D)
    save(surf, "cannon_base_" + team)

    # barrel points RIGHT, pivot at image center (Java rotates it)
    surf, ctx = canvas(40, 40)
    rrect(ctx, 16, 15, 22, 10, 4); fill_stroke(ctx, (0.30, 0.30, 0.34))
    rrect(ctx, 33, 14, 5, 12, 2); fill_stroke(ctx, (0.22, 0.22, 0.25))
    highlight(ctx, 26, 17.3, 7, 1.3, 0.3)
    ctx.arc(20, 20, 7, 0, 2 * math.pi); fill_stroke(ctx, (0.35, 0.35, 0.40))
    highlight(ctx, 18, 17.5, 2.5, 1.6, 0.35)
    save(surf, "cannon_barrel")


def stone_wall(ctx, x, y, w, h):
    rrect(ctx, x, y, w, h, 3)
    fill_stroke(ctx, (0.66, 0.66, 0.70), lw=1.4)
    ctx.save()
    rrect(ctx, x, y, w, h, 3); ctx.clip()
    ctx.set_source_rgba(0.35, 0.35, 0.42, 0.55); ctx.set_line_width(0.8)
    row = 0
    yy = y + 6
    while yy < y + h:
        ctx.move_to(x, yy); ctx.line_to(x + w, yy)
        off = 0 if row % 2 == 0 else 5
        xx = x + off
        while xx < x + w:
            ctx.move_to(xx, yy - 6); ctx.line_to(xx, yy)
            xx += 10
        yy += 6
        row += 1
    ctx.stroke()
    ctx.restore()


def princess_tower(team):
    c, d, l = TEAMS[team]
    surf, ctx = canvas(60, 72)
    shadow(ctx, 30, 64, 26, 6)
    stone_wall(ctx, 6, 26, 48, 38)
    # crenellations
    for i in range(5):
        rrect(ctx, 6 + i * 10, 20, 8, 8, 1.5); fill_stroke(ctx, (0.72, 0.72, 0.76), lw=1.2)
    # door
    ctx.move_to(24, 64); ctx.line_to(24, 52); ctx.arc(30, 52, 6, math.pi, 2 * math.pi); ctx.line_to(36, 64)
    ctx.close_path(); fill_stroke(ctx, WOOD_D)
    # team roof (cone)
    ctx.move_to(12, 22); ctx.line_to(30, 2); ctx.line_to(48, 22); ctx.close_path()
    fill_stroke(ctx, c, lw=1.4)
    ctx.move_to(30, 2); ctx.line_to(30, 22); ctx.set_source_rgb(*d); ctx.set_line_width(1); ctx.stroke()
    ctx.arc(30, 2, 2.5, 0, 2 * math.pi); fill_stroke(ctx, GOLD, lw=0.8)
    # banners
    for bx in (12, 42):
        ctx.move_to(bx, 32); ctx.line_to(bx + 6, 32); ctx.line_to(bx + 6, 44); ctx.line_to(bx + 3, 41)
        ctx.line_to(bx, 44); ctx.close_path(); fill_stroke(ctx, c, lw=0.9)
    save(surf, "princess_tower_" + team)


def crown(ctx, cx, cy, w):
    h = w * 0.6
    ctx.move_to(cx - w / 2, cy + h / 2)
    ctx.line_to(cx - w / 2, cy - h / 2)
    ctx.line_to(cx - w / 4, cy)
    ctx.line_to(cx, cy - h / 2 - 2)
    ctx.line_to(cx + w / 4, cy)
    ctx.line_to(cx + w / 2, cy - h / 2)
    ctx.line_to(cx + w / 2, cy + h / 2)
    ctx.close_path()
    fill_stroke(ctx, GOLD, GOLD_D, 1.2)
    for dx in (-w / 2, 0, w / 2):
        ctx.arc(cx + dx, cy - h / 2 - (2 if dx == 0 else 0), 1.6, 0, 2 * math.pi)
        ctx.set_source_rgb(0.9, 0.2, 0.3); ctx.fill()


def king_tower(team):
    c, d, l = TEAMS[team]
    surf, ctx = canvas(78, 84)
    shadow(ctx, 39, 76, 34, 7)
    stone_wall(ctx, 5, 30, 68, 46)
    for i in range(7):
        rrect(ctx, 5 + i * 9.9, 24, 8, 8, 1.5); fill_stroke(ctx, (0.72, 0.72, 0.76), lw=1.2)
    # team platform + king
    rrect(ctx, 16, 14, 46, 14, 4); fill_stroke(ctx, c)
    ctx.arc(39, 14, 8.5, 0, 2 * math.pi); fill_stroke(ctx, SKIN)
    ctx.move_to(31, 16); ctx.curve_to(32, 24, 46, 24, 47, 16); ctx.curve_to(43, 19, 35, 19, 31, 16)
    ctx.close_path(); fill_stroke(ctx, (0.95, 0.95, 0.95), lw=1)
    eyes(ctx, 39, 13, gap=3, r=1.1)
    crown(ctx, 39, 4.5, 16)
    # big banner
    ctx.move_to(31, 40); ctx.line_to(47, 40); ctx.line_to(47, 62); ctx.line_to(39, 56); ctx.line_to(31, 62)
    ctx.close_path(); fill_stroke(ctx, c)
    crown(ctx, 39, 47, 9)
    save(surf, "king_tower_" + team)


# ---------------------------------------------------------------- spell
def fireball():
    surf, ctx = canvas(48, 48)
    # tail
    ctx.move_to(24, 30); ctx.curve_to(10, 34, 4, 44, 2, 47); ctx.curve_to(12, 42, 18, 40, 28, 34)
    ctx.close_path()
    ctx.set_source_rgba(1, 0.55, 0.1, 0.8); ctx.fill()
    g = cairo.RadialGradient(30, 18, 2, 28, 20, 16)
    g.add_color_stop_rgb(0, 1, 1, 0.75)
    g.add_color_stop_rgb(0.45, 1, 0.78, 0.15)
    g.add_color_stop_rgb(1, 0.92, 0.30, 0.05)
    ctx.arc(28, 20, 15, 0, 2 * math.pi)
    ctx.set_source(g); ctx.fill_preserve()
    ctx.set_source_rgb(0.55, 0.15, 0.02); ctx.set_line_width(1.3); ctx.stroke()
    save(surf, "fireball")


def explosion():
    surf, ctx = canvas(64, 64)
    g = cairo.RadialGradient(32, 32, 2, 32, 32, 31)
    g.add_color_stop_rgba(0, 1, 1, 0.8, 1)
    g.add_color_stop_rgba(0.35, 1, 0.75, 0.15, 0.95)
    g.add_color_stop_rgba(0.75, 0.95, 0.30, 0.05, 0.7)
    g.add_color_stop_rgba(1, 0.6, 0.1, 0.0, 0)
    pts = 14
    for i in range(pts * 2):
        a = i * math.pi / pts
        r = 31 if i % 2 == 0 else 22
        x, y = 32 + r * math.cos(a), 32 + r * math.sin(a)
        (ctx.move_to if i == 0 else ctx.line_to)(x, y)
    ctx.close_path()
    ctx.set_source(g); ctx.fill()
    save(surf, "explosion")


# ---------------------------------------------------------------- card icons
def place(ctx, name, x, y, scale=1.0):
    img = cairo.ImageSurface.create_from_png(os.path.join(OUT_DIR, name + ".png"))
    ctx.save()
    ctx.translate(x, y)
    ctx.scale(scale / S, scale / S)
    ctx.set_source_surface(img, 0, 0)
    ctx.paint()
    ctx.restore()
    return img.get_width() / S * scale, img.get_height() / S * scale


def card_icon(name, parts):
    surf, ctx = canvas(64, 64)
    for (sprite, x, y, sc) in parts:
        place(ctx, sprite, x, y, sc)
    save(surf, "card_" + name)


def arena():
    W, H = 480, 640
    surf = cairo.ImageSurface(cairo.FORMAT_RGB24, W, H)
    ctx = cairo.Context(surf)
    # checkered grass
    for ty in range(0, H, 32):
        for tx in range(0, W, 32):
            dark = ((tx // 32) + (ty // 32)) % 2 == 0
            ctx.rectangle(tx, ty, 32, 32)
            ctx.set_source_rgb(*((0.42, 0.70, 0.30) if dark else (0.46, 0.75, 0.33)))
            ctx.fill()
    # darker outer border (field edge)
    ctx.set_source_rgba(0.15, 0.35, 0.12, 0.55)
    ctx.set_line_width(14)
    ctx.rectangle(0, 0, W, H); ctx.stroke()
    # dirt paths: king -> princess -> bridge, both sides
    ctx.set_source_rgba(0.80, 0.68, 0.45, 0.55)
    ctx.set_line_join(cairo.LINE_JOIN_ROUND)
    ctx.set_line_width(26)
    for (ky, py, by) in ((55, 125, 300), (585, 515, 340)):
        for bx in (100, 380):
            ctx.move_to(240, ky); ctx.line_to(bx, py); ctx.line_to(bx, by)
    ctx.stroke()
    # river
    ctx.rectangle(0, 300, W, 40)
    g = cairo.LinearGradient(0, 300, 0, 340)
    g.add_color_stop_rgb(0, 0.20, 0.50, 0.80)
    g.add_color_stop_rgb(0.5, 0.33, 0.66, 0.92)
    g.add_color_stop_rgb(1, 0.20, 0.50, 0.80)
    ctx.set_source(g); ctx.fill()
    ctx.set_source_rgba(1, 1, 1, 0.35); ctx.set_line_width(1.5)
    for i in range(0, W, 40):
        for yy in (310, 328):
            ctx.move_to(i + (10 if yy == 328 else 0), yy)
            ctx.curve_to(i + 8, yy - 3, i + 16, yy + 3, i + 24, yy)
    ctx.stroke()
    # river banks
    ctx.set_source_rgb(0.55, 0.42, 0.25)
    ctx.rectangle(0, 296, W, 4); ctx.fill()
    ctx.rectangle(0, 340, W, 4); ctx.fill()
    # bridges (wood planks)
    for bx in (100, 380):
        x0 = bx - 24
        rrect(ctx, x0, 292, 48, 56, 4)
        ctx.set_source_rgb(0.70, 0.48, 0.25); ctx.fill_preserve()
        ctx.set_source_rgb(0.40, 0.25, 0.12); ctx.set_line_width(2); ctx.stroke()
        ctx.set_source_rgb(0.48, 0.31, 0.15); ctx.set_line_width(1)
        for yy in range(298, 348, 7):
            ctx.move_to(x0 + 2, yy); ctx.line_to(x0 + 46, yy)
        ctx.stroke()
        for rx in (x0 + 3, x0 + 45):
            ctx.move_to(rx, 293); ctx.line_to(rx, 347)
        ctx.set_source_rgb(0.35, 0.22, 0.10); ctx.set_line_width(3); ctx.stroke()
    # decorations: bushes and rocks on the edges
    import random
    rnd = random.Random(7)
    spots = [(22, 220), (458, 230), (24, 420), (456, 410), (30, 600), (450, 30), (200, 260), (290, 380),
             (455, 600), (25, 40), (240, 230), (240, 410)]
    for (x, y) in spots:
        if rnd.random() < 0.5:
            for k in range(3):
                ctx.arc(x - 6 + k * 6, y - (3 if k == 1 else 0), 7, 0, 2 * math.pi)
                ctx.set_source_rgb(0.22, 0.52, 0.20); ctx.fill()
            ctx.arc(x - 2, y - 5, 3, 0, 2 * math.pi)
            ctx.set_source_rgba(1, 1, 1, 0.2); ctx.fill()
        else:
            ellipse(ctx, x, y, 8, 5.5)
            ctx.set_source_rgb(0.58, 0.58, 0.62); ctx.fill_preserve()
            ctx.set_source_rgb(0.35, 0.35, 0.40); ctx.set_line_width(1.2); ctx.stroke()
    surf.write_to_png(os.path.join(OUT_DIR, "arena.png"))


if __name__ == "__main__":
    for t in TEAMS:
        knight(t); archer(t); giant(t); musketeer(t); skeleton(t)
        cannon(t); princess_tower(t); king_tower(t)
    fireball(); explosion(); arena()
    card_icon("knight", [("knight_blue", 8, 6, 1.25)])
    card_icon("archers", [("archer_blue", 2, 14, 1.15), ("archer_blue", 24, 14, 1.15)])
    card_icon("giant", [("giant_blue", 3, 3, 1.0)])
    card_icon("musketeer", [("musketeer_blue", 8, 6, 1.25)])
    card_icon("skeletons", [("skeleton_blue", 6, 10, 1.3), ("skeleton_blue", 30, 10, 1.3), ("skeleton_blue", 18, 32, 1.3)])
    card_icon("skeleton_army", [("skeleton_blue", 2 + (i % 4) * 14, 4 + (i // 4) * 16, 1.0) for i in range(12)])
    card_icon("cannon", [("cannon_base_blue", 8, 10, 1.2), ("cannon_barrel", 8, 10, 1.2)])
    card_icon("fireball", [("fireball", 6, 6, 1.1)])
    print("sprites done:", len(os.listdir(OUT_DIR)))
