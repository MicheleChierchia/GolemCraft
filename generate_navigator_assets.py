import os
from PIL import Image

ROOT_DIR = os.path.dirname(os.path.abspath(__file__))
COPPER_BASE = os.path.join(ROOT_DIR, "copper golem", "copper_golem.png")
TEXTURE_DIR = os.path.join(ROOT_DIR, "src/main/resources/assets/golemcraft/textures/entity")

EYE_PIXELS = {
    (11, 12), (12, 12), (15, 12), (16, 12),
    (11, 13), (12, 13), (15, 13), (16, 13),
}

COBALT_RAMP = [
    (20, 44, 118),
    (30, 66, 160),
    (44, 92, 202),
    (66, 122, 228),
    (98, 154, 244),
]

BANDANA_DARK = (18, 18, 22, 255)
BANDANA_MID = (32, 32, 38, 255)
BANDANA_LIGHT = (48, 48, 56, 255)
CUFF_COLOR = (72, 64, 58, 255)
HOOK_STEEL = (196, 206, 218, 255)
HOOK_HIGHLIGHT = (232, 238, 244, 255)
EYE_CORE = (255, 232, 140, 255)
EYE_EDGE = (235, 185, 70, 255)


def sample_ramp(ramp, t):
    t = max(0.0, min(1.0, t))
    scaled = t * (len(ramp) - 1)
    idx = int(scaled)
    frac = scaled - idx
    if idx >= len(ramp) - 1:
        return ramp[-1]
    c0 = ramp[idx]
    c1 = ramp[idx + 1]
    return (
        round(c0[0] + (c1[0] - c0[0]) * frac),
        round(c0[1] + (c1[1] - c0[1]) * frac),
        round(c0[2] + (c1[2] - c0[2]) * frac),
    )


def shade_color(base_rgb, lum):
    factor = 0.65 + 0.55 * min(1.0, lum)
    return (
        max(0, min(255, round(base_rgb[0] * factor))),
        max(0, min(255, round(base_rgb[1] * factor))),
        max(0, min(255, round(base_rgb[2] * factor))),
    )


def fill_rect(px, x0, y0, w, h, color):
    for dy in range(h):
        for dx in range(w):
            px[x0 + dx, y0 + dy] = color


def main():
    os.makedirs(TEXTURE_DIR, exist_ok=True)
    base = Image.open(COPPER_BASE).convert("RGBA")
    out = Image.new("RGBA", base.size, (0, 0, 0, 0))
    bpx = base.load()
    opx = out.load()

    for y in range(base.height):
        for x in range(base.width):
            r, g, b, a = bpx[x, y]
            if a == 0:
                continue
            # Skip vanilla antenna UVs (removed on Navigator model)
            if 37 <= x <= 52 and 0 <= y <= 13:
                continue

            lum = (0.299 * r + 0.587 * g + 0.114 * b) / 255.0

            is_body = 0 <= x <= 27 and 15 <= y <= 26
            is_arm_top = (39 <= x <= 44 and 16 <= y <= 19) or (53 <= x <= 58 and 16 <= y <= 19)
            is_arm_sides = 36 <= x <= 63 and 20 <= y <= 29
            is_arm_sleeve = is_arm_top or (is_arm_sides and y <= 25)

            is_leg_area = 0 <= x <= 31 and 27 <= y <= 35
            is_shoe_bottom = (8 <= x <= 11 and 27 <= y <= 30) or (24 <= x <= 27 and 27 <= y <= 30)
            is_shoe_side = is_leg_area and y >= 33

            if is_body or is_arm_sleeve:
                stripe_base = (192, 36, 40) if (y % 2 == 0) else (238, 236, 228)
                nr, ng, nb = shade_color(stripe_base, lum)
            elif is_shoe_bottom or is_shoe_side:
                nr, ng, nb = shade_color((26, 26, 30), lum)
            elif is_leg_area:
                nr, ng, nb = shade_color((114, 72, 40), lum)
            else:
                nr, ng, nb = sample_ramp(COBALT_RAMP, lum * 1.1)

            opx[x, y] = (nr, ng, nb, a)

    # Pirate bandana cap at texOffs(0, 38): box 8x2x10 -> UV x: 0..35, y: 38..49
    for y in range(38, 50):
        for x in range(0, 36):
            if (x + y) % 5 == 0:
                opx[x, y] = BANDANA_LIGHT
            elif (x + y) % 2 == 0:
                opx[x, y] = BANDANA_MID
            else:
                opx[x, y] = BANDANA_DARK

    # Bandana knot & tails (x: 26..35, y: 38..46)
    fill_rect(opx, 26, 38, 10, 9, BANDANA_DARK)
    fill_rect(opx, 28, 39, 4, 2, BANDANA_MID)

    # Left arm cuff (x: 36..47, y: 38..41)
    fill_rect(opx, 36, 38, 12, 4, CUFF_COLOR)

    # Metallic hook (x: 48..59, y: 38..45)
    fill_rect(opx, 48, 38, 12, 8, HOOK_STEEL)
    fill_rect(opx, 52, 38, 4, 2, HOOK_HIGHLIGHT)

    # Eyes on main texture & emissive eyes overlay
    eyes = Image.new("RGBA", base.size, (0, 0, 0, 0))
    epx = eyes.load()
    for ex, ey in EYE_PIXELS:
        c = EYE_CORE if ey == 12 else EYE_EDGE
        opx[ex, ey] = c
        epx[ex, ey] = c

    out.save(os.path.join(TEXTURE_DIR, "navigator_golem.png"))
    eyes.save(os.path.join(TEXTURE_DIR, "navigator_golem_eyes.png"))
    print("Generated navigator_golem.png and navigator_golem_eyes.png")


if __name__ == "__main__":
    main()
