#pragma once

#include <lvgl.h>

#define UI_COLOR_BG         lv_color_hex(0xE0E0E0)
#define UI_COLOR_DISPLAY    lv_color_hex(0xC8C8C8)
#define UI_COLOR_HEADER     lv_color_hex(0xF5F5F5)
#define UI_COLOR_FOOTER     lv_color_hex(0x2B2B2B)
#define UI_COLOR_FOOTER_TXT lv_color_hex(0xB0B0B0)
#define UI_COLOR_SCAN       lv_color_hex(0xE6B35C)
#define UI_COLOR_KEY_BLACK  lv_color_hex(0x0A0502)
#define UI_COLOR_KEY_GRAY   lv_color_hex(0xA7A7A7)
#define UI_COLOR_KEY_YELLOW lv_color_hex(0xF5E641)
#define UI_COLOR_KEY_RED    lv_color_hex(0xBE565B)
#define UI_COLOR_KEY_GREEN  lv_color_hex(0x589F7D)
#define UI_COLOR_KEY_TXT    lv_color_hex(0x555555)
#define UI_COLOR_KEY_WHITE  lv_color_hex(0xFEFEFE)
#define UI_COLOR_ORANGE     lv_color_hex(0xF28C33)

inline void uiStyleBtn(lv_obj_t *btn, lv_color_t bg, lv_color_t fg) {
    lv_obj_set_style_bg_color(btn, bg, 0);
    lv_obj_set_style_bg_opa(btn, LV_OPA_COVER, 0);
    lv_obj_set_style_border_width(btn, 1, 0);
    lv_obj_set_style_border_color(btn, lv_color_hex(0xFFFFFF), 0);
    lv_obj_set_style_radius(btn, 0, 0);
    lv_obj_set_style_text_color(btn, fg, 0);
    lv_obj_set_style_shadow_width(btn, 0, 0);
}
