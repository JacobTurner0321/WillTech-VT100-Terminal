#include "ui_terminal.h"
#include "ui_styles.h"
#include "board_config.h"
#include "logo_willtech.h"
#include <cstring>

static UiTerminal *s_ui = nullptr;

struct KeyEventData {
    UiTerminal *ui;
    char value;
};

void UiTerminal::onKeyPressed(char value) {
    if (_onKey) _onKey(value);
}

void UiTerminal::keyEventCb(lv_event_t *e) {
    KeyEventData *d = (KeyEventData *)lv_event_get_user_data(e);
    if (d && d->ui) d->ui->onKeyPressed(d->value);
}

void UiTerminal::logoEventCb(lv_event_t *e) {
    UiTerminal *ui = (UiTerminal *)lv_event_get_user_data(e);
    if (!ui) return;
    lv_event_code_t code = lv_event_get_code(e);
    if (code == LV_EVENT_PRESSED) {
        ui->_logoPressStart = millis();
    } else if (code == LV_EVENT_RELEASED) {
        if (millis() - ui->_logoPressStart > 1200 && ui->_onConfig) {
            ui->_onConfig();
        }
    }
}

lv_obj_t *UiTerminal::makeKey(lv_obj_t *parent, const char *label, lv_color_t bg, lv_color_t fg, char value, int w, int h) {
    lv_obj_t *btn = lv_btn_create(parent);
    lv_obj_set_size(btn, w, h);
    uiStyleBtn(btn, bg, fg);
    lv_obj_t *lbl = lv_label_create(btn);
    lv_label_set_text(lbl, label);
    lv_obj_set_style_text_align(lbl, LV_TEXT_ALIGN_CENTER, 0);
    lv_obj_center(lbl);

    KeyEventData *data = new KeyEventData{this, value};
    lv_obj_add_event_cb(btn, keyEventCb, LV_EVENT_CLICKED, data);
    return btn;
}

lv_obj_t *UiTerminal::makeDigitKey(lv_obj_t *parent, const char *letters, const char *digit, lv_color_t bg, char value, int w, int h) {
    lv_obj_t *btn = lv_btn_create(parent);
    lv_obj_set_size(btn, w, h);
    uiStyleBtn(btn, bg, UI_COLOR_KEY_TXT);

    lv_obj_t *top = lv_label_create(btn);
    lv_label_set_text(top, letters);
    lv_obj_set_style_text_font(top, &lv_font_montserrat_10, 0);
    lv_obj_set_style_text_color(top, UI_COLOR_KEY_TXT, 0);
    lv_obj_align(top, LV_ALIGN_TOP_MID, 0, 3);

    lv_obj_t *bot = lv_label_create(btn);
    lv_label_set_text(bot, digit);
    lv_obj_set_style_text_font(bot, &lv_font_montserrat_20, 0);
    lv_obj_set_style_text_color(bot, UI_COLOR_KEY_TXT, 0);
    lv_obj_align(bot, LV_ALIGN_BOTTOM_MID, 0, -2);

    KeyEventData *data = new KeyEventData{this, value};
    lv_obj_add_event_cb(btn, keyEventCb, LV_EVENT_CLICKED, data);
    return btn;
}

void UiTerminal::create(lv_obj_t *parent) {
    s_ui = this;
    _screen = parent;
    lv_obj_set_style_bg_color(_screen, UI_COLOR_BG, 0);
    lv_obj_set_style_pad_all(_screen, 0, 0);
    lv_obj_clear_flag(_screen, LV_OBJ_FLAG_SCROLLABLE);

    // Header with WillTech logo image
    _logoArea = lv_obj_create(_screen);
    lv_obj_set_size(_logoArea, BOARD_LCD_WIDTH, 52);
    lv_obj_align(_logoArea, LV_ALIGN_TOP_MID, 0, 0);
    lv_obj_set_style_bg_color(_logoArea, UI_COLOR_HEADER, 0);
    lv_obj_set_style_border_width(_logoArea, 0, 0);
    lv_obj_set_style_pad_all(_logoArea, 4, 0);
    lv_obj_add_event_cb(_logoArea, logoEventCb, LV_EVENT_ALL, this);

    lv_obj_t *logoImg = lv_img_create(_logoArea);
    lv_img_set_src(logoImg, logo_willtech_get());
    lv_obj_set_size(logoImg, 200, 44);
    lv_obj_align(logoImg, LV_ALIGN_CENTER, 0, 0);

    // Terminal display area (20x4)
    lv_obj_t *dispBox = lv_obj_create(_screen);
    lv_obj_set_size(dispBox, BOARD_LCD_WIDTH - 8, 108);
    lv_obj_align(dispBox, LV_ALIGN_TOP_MID, 0, 56);
    lv_obj_set_style_bg_color(dispBox, UI_COLOR_DISPLAY, 0);
    lv_obj_set_style_border_width(dispBox, 1, 0);
    lv_obj_set_style_border_color(dispBox, lv_color_hex(0x999999), 0);
    lv_obj_set_style_pad_all(dispBox, 6, 0);

    _displayLabel = lv_label_create(dispBox);
    lv_label_set_text(_displayLabel, "OPERADOR : |");
    lv_obj_set_style_text_font(_displayLabel, &lv_font_unscii_8, 0);
    lv_obj_set_style_text_color(_displayLabel, lv_color_black(), 0);
    lv_obj_set_width(_displayLabel, BOARD_LCD_WIDTH - 24);
    lv_label_set_long_mode(_displayLabel, LV_LABEL_LONG_WRAP);

    // Keypad grid 4 columns x 5 rows (19 keys, ENTER spans 2 rows)
    // SCAN removed — keypad starts right below display, keys enlarged
    const int kw = BOARD_LCD_WIDTH / 4;
    const int kh = 56;
    const int y0 = 168;

    const char *fkeys[] = {"F1", "F2", "F3", "F4"};
    char fvals[] = {(char)0x11, (char)0x12, (char)0x13, (char)0x14};
    for (int i = 0; i < 4; i++) {
        makeKey(_screen, fkeys[i], UI_COLOR_KEY_BLACK, UI_COLOR_KEY_WHITE, fvals[i], kw, kh);
        lv_obj_align(lv_obj_get_child(_screen, lv_obj_get_child_cnt(_screen) - 1), LV_ALIGN_TOP_LEFT, i * kw, y0);
    }

    const char *r2l[] = {"RST", "UVW", "XYZ"};
    const char *r2d[] = {"7", "8", "9"};
    for (int i = 0; i < 3; i++) {
        makeDigitKey(_screen, r2l[i], r2d[i], UI_COLOR_KEY_GRAY, r2d[i][0], kw, kh);
        lv_obj_align(lv_obj_get_child(_screen, lv_obj_get_child_cnt(_screen) - 1), LV_ALIGN_TOP_LEFT, i * kw, y0 + kh);
    }
    makeKey(_screen, "<<", UI_COLOR_KEY_YELLOW, UI_COLOR_KEY_TXT, (char)8, kw, kh);
    lv_obj_align(lv_obj_get_child(_screen, lv_obj_get_child_cnt(_screen) - 1), LV_ALIGN_TOP_LEFT, 3 * kw, y0 + kh);

    const char *r3l[] = {"IJK", "LMN", "OPQ"};
    const char *r3d[] = {"4", "5", "6"};
    for (int i = 0; i < 3; i++) {
        makeDigitKey(_screen, r3l[i], r3d[i], UI_COLOR_KEY_GRAY, r3d[i][0], kw, kh);
        lv_obj_align(lv_obj_get_child(_screen, lv_obj_get_child_cnt(_screen) - 1), LV_ALIGN_TOP_LEFT, i * kw, y0 + kh * 2);
    }
    makeKey(_screen, "DEL", UI_COLOR_KEY_RED, UI_COLOR_KEY_TXT, (char)27, kw, kh);
    lv_obj_align(lv_obj_get_child(_screen, lv_obj_get_child_cnt(_screen) - 1), LV_ALIGN_TOP_LEFT, 3 * kw, y0 + kh * 2);

    const char *r4l[] = {"AB", "CDE", "FGH"};
    const char *r4d[] = {"1", "2", "3"};
    for (int i = 0; i < 3; i++) {
        makeDigitKey(_screen, r4l[i], r4d[i], UI_COLOR_KEY_GRAY, r4d[i][0], kw, kh);
        lv_obj_align(lv_obj_get_child(_screen, lv_obj_get_child_cnt(_screen) - 1), LV_ALIGN_TOP_LEFT, i * kw, y0 + kh * 3);
    }

    lv_obj_t *enterBtn = lv_btn_create(_screen);
    lv_obj_set_size(enterBtn, kw, kh * 2);
    uiStyleBtn(enterBtn, UI_COLOR_KEY_GREEN, UI_COLOR_KEY_TXT);
    lv_obj_align(enterBtn, LV_ALIGN_TOP_LEFT, 3 * kw, y0 + kh * 3);
    lv_obj_t *entLbl = lv_label_create(enterBtn);
    lv_label_set_text(entLbl, "E\nN\nT\nE\nR");
    lv_obj_set_style_text_align(entLbl, LV_TEXT_ALIGN_CENTER, 0);
    lv_obj_set_style_text_font(entLbl, &lv_font_montserrat_14, 0);
    lv_obj_center(entLbl);
    KeyEventData *entData = new KeyEventData{this, (char)13};
    lv_obj_add_event_cb(enterBtn, keyEventCb, LV_EVENT_CLICKED, entData);

    makeKey(_screen, ".", UI_COLOR_KEY_BLACK, UI_COLOR_KEY_WHITE, (char)46, kw, kh);
    lv_obj_align(lv_obj_get_child(_screen, lv_obj_get_child_cnt(_screen) - 1), LV_ALIGN_TOP_LEFT, 0, y0 + kh * 4);
    makeDigitKey(_screen, "Simbols", "0", UI_COLOR_KEY_GRAY, '0', kw, kh);
    lv_obj_align(lv_obj_get_child(_screen, lv_obj_get_child_cnt(_screen) - 1), LV_ALIGN_TOP_LEFT, kw, y0 + kh * 4);
    makeKey(_screen, ",", UI_COLOR_KEY_BLACK, UI_COLOR_KEY_WHITE, (char)44, kw, kh);
    lv_obj_align(lv_obj_get_child(_screen, lv_obj_get_child_cnt(_screen) - 1), LV_ALIGN_TOP_LEFT, kw * 2, y0 + kh * 4);

    // Footer status bar
    lv_obj_t *footer = lv_obj_create(_screen);
    lv_obj_set_size(footer, BOARD_LCD_WIDTH, 28);
    lv_obj_align(footer, LV_ALIGN_BOTTOM_MID, 0, 0);
    lv_obj_set_style_bg_color(footer, UI_COLOR_FOOTER, 0);
    lv_obj_set_style_border_width(footer, 0, 0);
    lv_obj_set_style_pad_hor(footer, 8, 0);

    _statusLeft = lv_label_create(footer);
    lv_label_set_text(_statusLeft, "192.168.0.35:1001");
    lv_obj_set_style_text_color(_statusLeft, UI_COLOR_FOOTER_TXT, 0);
    lv_obj_align(_statusLeft, LV_ALIGN_LEFT_MID, 0, 0);

    _statusRight = lv_label_create(footer);
    lv_label_set_text_fmt(_statusRight, "Versao %s", FIRMWARE_VERSION);
    lv_obj_set_style_text_color(_statusRight, UI_COLOR_FOOTER_TXT, 0);
    lv_obj_align(_statusRight, LV_ALIGN_RIGHT_MID, 0, 0);
}

void UiTerminal::bindTerminal(TerminalDisplay *term) {
    _terminal = term;
    if (_terminal) {
        _terminal->setUpdateCallback([this]() { refreshDisplay(); });
    }
}

void UiTerminal::refreshDisplay() {
    if (!_displayLabel || !_terminal) return;
    String text = _terminal->getScreenText();
    text += "|";
    lv_label_set_text(_displayLabel, text.c_str());
}

void UiTerminal::updateStatusBar(const String &left, const String &right) {
    if (_statusLeft) lv_label_set_text(_statusLeft, left.c_str());
    if (_statusRight) lv_label_set_text(_statusRight, right.c_str());
}

void UiTerminal::applyKeyConfig(const AppConfig &cfg) {
    (void)cfg;
}
