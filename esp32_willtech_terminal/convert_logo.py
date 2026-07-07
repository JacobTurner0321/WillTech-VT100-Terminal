#!/usr/bin/env python3
"""Convert LOGO_WILLTECH.png to LVGL RGB565 header logo_willtech.h"""

import os
from PIL import Image

DIR = os.path.dirname(__file__)
SRC = os.path.join(DIR, "assets", "LOGO_WILLTECH.png")
OUT = os.path.join(DIR, "logo_willtech.h")
TARGET_W = 200
TARGET_H = 52


def rgb565(r, g, b):
    return ((r & 0xF8) << 8) | ((g & 0xFC) << 3) | (b >> 3)


def main():
    if not os.path.isfile(SRC):
        raise SystemExit(f"Missing {SRC}")

    img = Image.open(SRC).convert("RGBA")
    # Scale to fit header area, keep aspect
    ratio = min(TARGET_W / img.width, TARGET_H / img.height)
    nw = max(1, int(img.width * ratio))
    nh = max(1, int(img.height * ratio))
    img = img.resize((nw, nh), Image.Resampling.LANCZOS)

    canvas = Image.new("RGBA", (TARGET_W, TARGET_H), (255, 255, 255, 255))
    ox = (TARGET_W - nw) // 2
    oy = (TARGET_H - nh) // 2
    canvas.paste(img, (ox, oy), img)

    pixels = []
    for y in range(TARGET_H):
        for x in range(TARGET_W):
            r, g, b, a = canvas.getpixel((x, y))
            if a < 128:
                r, g, b = 255, 255, 255
            v = rgb565(r, g, b)
            pixels.append(v & 0xFF)
            pixels.append((v >> 8) & 0xFF)

    data_size = TARGET_W * TARGET_H * 2
    lines = []
    for i in range(0, len(pixels), 16):
        chunk = pixels[i : i + 16]
        lines.append("    " + ", ".join(f"0x{b:02X}" for b in chunk) + ",")

    scaled = os.path.join(DIR, "assets", "logo_willtech_scaled.png")
    canvas.convert("RGB").save(scaled)

    with open(OUT, "w", encoding="utf-8") as f:
        f.write("#pragma once\n#include <lvgl.h>\n#include <string.h>\n\n")
        f.write(f"// Auto-generated from assets/LOGO_WILLTECH.png ({TARGET_W}x{TARGET_H} RGB565)\n")
        f.write("static const uint8_t logo_willtech_map[] = {\n")
        f.write("\n".join(lines))
        f.write("\n};\n\n")
        f.write("static lv_img_dsc_t logo_willtech;\n\n")
        f.write("inline const lv_img_dsc_t *logo_willtech_get(void) {\n")
        f.write("    static bool ready = false;\n")
        f.write("    if (!ready) {\n")
        f.write("        memset(&logo_willtech, 0, sizeof(logo_willtech));\n")
        f.write("        logo_willtech.header.cf = LV_IMG_CF_TRUE_COLOR;\n")
        f.write(f"        logo_willtech.header.w = {TARGET_W};\n")
        f.write(f"        logo_willtech.header.h = {TARGET_H};\n")
        f.write(f"        logo_willtech.data_size = {data_size};\n")
        f.write("        logo_willtech.data = logo_willtech_map;\n")
        f.write("        ready = true;\n")
        f.write("    }\n")
        f.write("    return &logo_willtech;\n")
        f.write("}\n")

    print(f"Wrote {OUT} ({TARGET_W}x{TARGET_H})")
    print(f"Preview logo: {scaled}")


if __name__ == "__main__":
    main()
