#!/usr/bin/env python3
"""Generate portrait (320x480) LVGL UI preview matching WillTech terminal layout v2.6."""

from PIL import Image, ImageDraw, ImageFont
import os

W, H = 320, 480
DIR = os.path.dirname(__file__)
OUT = os.path.join(DIR, "WillTech_LVGL_UI_Preview_Portrait_v2.6.png")
LOGO = os.path.join(DIR, "assets", "logo_willtech_scaled.png")

ORANGE = (0xF5, 0x7C, 0x00)
GRAY_BG = (0xE0, 0xE0, 0xE0)
DISP_BG = (0xC8, 0xC8, 0xC8)
KEY_GRAY = (0xA7, 0xA7, 0xA7)
KEY_BLACK = (0x0A, 0x05, 0x02)
KEY_YELLOW = (0xF5, 0xE6, 0x41)
KEY_RED = (0xBE, 0x56, 0x5B)
KEY_GREEN = (0x58, 0x9F, 0x7D)
FOOTER = (0x2B, 0x2B, 0x2B)
WHITE = (255, 255, 255)
TXT_DARK = (0x55, 0x55, 0x55)


def font(size, bold=False):
    names = ["arialbd.ttf", "arial.ttf", "segoeui.ttf", "DejaVuSans.ttf"]
    if bold:
        names = ["arialbd.ttf", "segoeuib.ttf", "DejaVuSans-Bold.ttf"] + names
    for name in names:
        try:
            return ImageFont.truetype(name, size)
        except OSError:
            continue
    return ImageFont.load_default()


def draw_key(draw, x, y, w, h, label, bg, fg):
    draw.rectangle([x, y, x + w - 1, y + h - 1], fill=bg, outline=(0xFF, 0xFF, 0xFF))
    f_main = font(14, bold=bg == KEY_BLACK)
    bbox = draw.textbbox((0, 0), label, font=f_main)
    tw, th = bbox[2] - bbox[0], bbox[3] - bbox[1]
    draw.text((x + (w - tw) // 2, y + (h - th) // 2), label, fill=fg, font=f_main)


def draw_digit_key(draw, x, y, w, h, letters, digit, bg):
    draw.rectangle([x, y, x + w - 1, y + h - 1], fill=bg, outline=(0xFF, 0xFF, 0xFF))
    f_top = font(9)
    f_bot = font(20)
    bbox_t = draw.textbbox((0, 0), letters, font=f_top)
    bbox_b = draw.textbbox((0, 0), digit, font=f_bot)
    tw_t = bbox_t[2] - bbox_t[0]
    tw_b = bbox_b[2] - bbox_b[0]
    draw.text((x + (w - tw_t) // 2, y + 4), letters, fill=TXT_DARK, font=f_top)
    draw.text((x + (w - tw_b) // 2, y + h - 28), digit, fill=TXT_DARK, font=f_bot)


def draw_enter(draw, x, y, w, h):
    draw.rectangle([x, y, x + w - 1, y + h - 1], fill=KEY_GREEN, outline=(0xFF, 0xFF, 0xFF))
    f = font(14, bold=True)
    letters = list("ENTER")
    line_h = h // 5
    for i, ch in enumerate(letters):
        bbox = draw.textbbox((0, 0), ch, font=f)
        tw = bbox[2] - bbox[0]
        draw.text((x + (w - tw) // 2, y + i * line_h + 6), ch, fill=WHITE, font=f)


def main():
    img = Image.new("RGB", (W, H), GRAY_BG)
    d = ImageDraw.Draw(img)

    # Header with logo image
    d.rectangle([0, 0, W, 52], fill=WHITE)
    if os.path.isfile(LOGO):
        logo = Image.open(LOGO).convert("RGBA")
        lx = (W - logo.width) // 2
        ly = (52 - logo.height) // 2
        img.paste(logo, (lx, ly), logo)

    # Terminal display 20x4
    d.rectangle([4, 56, W - 4, 164], fill=DISP_BG, outline=(0x99, 0x99, 0x99))
    f_disp = font(11)
    d.text((12, 66), "OPERADOR :", fill=TXT_DARK, font=f_disp)
    d.text((12, 82), "                    |", fill=TXT_DARK, font=f_disp)

    kw, kh = W // 4, 56
    y0 = 168

    for i, lbl in enumerate(["F1", "F2", "F3", "F4"]):
        draw_key(d, i * kw, y0, kw, kh, lbl, KEY_BLACK, WHITE)

    row2 = [("RST", "7"), ("UVW", "8"), ("XYZ", "9")]
    for i, (letters, digit) in enumerate(row2):
        draw_digit_key(d, i * kw, y0 + kh, kw, kh, letters, digit, KEY_GRAY)
    draw_key(d, 3 * kw, y0 + kh, kw, kh, "<<", KEY_YELLOW, TXT_DARK)

    row3 = [("IJK", "4"), ("LMN", "5"), ("OPQ", "6")]
    for i, (letters, digit) in enumerate(row3):
        draw_digit_key(d, i * kw, y0 + kh * 2, kw, kh, letters, digit, KEY_GRAY)
    draw_key(d, 3 * kw, y0 + kh * 2, kw, kh, "DEL", KEY_RED, WHITE)

    row4 = [("AB", "1"), ("CDE", "2"), ("FGH", "3")]
    for i, (letters, digit) in enumerate(row4):
        draw_digit_key(d, i * kw, y0 + kh * 3, kw, kh, letters, digit, KEY_GRAY)
    draw_enter(d, 3 * kw, y0 + kh * 3, kw, kh * 2)

    draw_key(d, 0, y0 + kh * 4, kw, kh, ".", KEY_BLACK, WHITE)
    draw_digit_key(d, kw, y0 + kh * 4, kw, kh, "Simbols", "0", KEY_GRAY)
    draw_key(d, kw * 2, y0 + kh * 4, kw, kh, ",", KEY_BLACK, WHITE)

    d.rectangle([0, H - 28, W, H], fill=FOOTER)
    f_foot = font(10)
    d.text((8, H - 22), "192.168.0.35:1001", fill=(0xB0, 0xB0, 0xB0), font=f_foot)
    ver = "Versao 2.6.1"
    bbox = d.textbbox((0, 0), ver, font=f_foot)
    d.text((W - (bbox[2] - bbox[0]) - 8, H - 22), ver, fill=(0xB0, 0xB0, 0xB0), font=f_foot)

    img.save(OUT)
    print(f"Saved {OUT} ({W}x{H} portrait)")


if __name__ == "__main__":
    main()
