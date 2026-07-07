#include "ui_multitap_keyboard.h"
#include "ui_styles.h"
#include "board_config.h"

struct MtKeyData {
    UiMultitapKeyboard *kb;
    MultiTapKey key;
};

void UiMultitapKeyboard::onKey(MultiTapKey key) {
    if (!_buffer) return;
    MultiTapEngine::Action act = _engine.handleKey(key, *_buffer, _maxLen);
    if (act == MultiTapEngine::ACTION_UPDATED && _onChange) {
        _onChange();
    } else if (act == MultiTapEngine::ACTION_ENTER && _onEnter) {
        _onEnter();
    }
}

void UiMultitapKeyboard::setDirectMode(bool direct) {
    _engine.setDirectMode(direct);
}

void UiMultitapKeyboard::setMaxLength(size_t maxLen) {
    _maxLen = maxLen;
}

void UiMultitapKeyboard::keyCb(lv_event_t *e) {
    MtKeyData *d = (MtKeyData *)lv_event_get_user_data(e);
    if (d && d->kb) d->kb->onKey(d->key);
}

lv_obj_t *UiMultitapKeyboard::makeKey(const char *label, lv_color_t bg, lv_color_t fg, MultiTapKey key, int w, int h, int x, int y) {
    lv_obj_t *btn = lv_btn_create(_container);
    lv_obj_set_size(btn, w, h);
    lv_obj_set_pos(btn, x, y);
    uiStyleBtn(btn, bg, fg);
    lv_obj_t *lbl = lv_label_create(btn);
    lv_label_set_text(lbl, label);
    lv_obj_set_style_text_align(lbl, LV_TEXT_ALIGN_CENTER, 0);
    lv_obj_center(lbl);
    MtKeyData *d = new MtKeyData{this, key};
    lv_obj_add_event_cb(btn, keyCb, LV_EVENT_CLICKED, d);
    return btn;
}

lv_obj_t *UiMultitapKeyboard::makeDigitKey(const char *letters, const char *digit, lv_color_t bg, MultiTapKey key, int w, int h, int x, int y) {
    lv_obj_t *btn = lv_btn_create(_container);
    lv_obj_set_size(btn, w, h);
    lv_obj_set_pos(btn, x, y);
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

    MtKeyData *d = new MtKeyData{this, key};
    lv_obj_add_event_cb(btn, keyCb, LV_EVENT_CLICKED, d);
    return btn;
}

void UiMultitapKeyboard::create(lv_obj_t *parent, int yTop) {
    const int kw = BOARD_LCD_WIDTH / 4;
    const int kh = 48;

    _container = lv_obj_create(parent);
    lv_obj_set_size(_container, BOARD_LCD_WIDTH, kh * 5);
    lv_obj_set_pos(_container, 0, yTop);
    lv_obj_set_style_bg_color(_container, UI_COLOR_BG, 0);
    lv_obj_set_style_border_width(_container, 0, 0);
    lv_obj_set_style_pad_all(_container, 0, 0);
    lv_obj_clear_flag(_container, LV_OBJ_FLAG_SCROLLABLE);

    makeKey("F1", UI_COLOR_KEY_BLACK, UI_COLOR_KEY_WHITE, MTK_F1, kw, kh, 0, 0);
    makeKey("F2", UI_COLOR_KEY_BLACK, UI_COLOR_KEY_WHITE, MTK_F2, kw, kh, kw, 0);
    makeKey("F3", UI_COLOR_KEY_BLACK, UI_COLOR_KEY_WHITE, MTK_F3, kw, kh, kw * 2, 0);
    makeKey("F4", UI_COLOR_KEY_BLACK, UI_COLOR_KEY_WHITE, MTK_F4, kw, kh, kw * 3, 0);

    makeDigitKey("RST", "7", UI_COLOR_KEY_GRAY, MTK_7, kw, kh, 0, kh);
    makeDigitKey("UVW", "8", UI_COLOR_KEY_GRAY, MTK_8, kw, kh, kw, kh);
    makeDigitKey("XYZ", "9", UI_COLOR_KEY_GRAY, MTK_9, kw, kh, kw * 2, kh);
    makeKey("<<", UI_COLOR_KEY_YELLOW, UI_COLOR_KEY_TXT, MTK_BACK, kw, kh, kw * 3, kh);

    makeDigitKey("IJK", "4", UI_COLOR_KEY_GRAY, MTK_4, kw, kh, 0, kh * 2);
    makeDigitKey("LMN", "5", UI_COLOR_KEY_GRAY, MTK_5, kw, kh, kw, kh * 2);
    makeDigitKey("OPQ", "6", UI_COLOR_KEY_GRAY, MTK_6, kw, kh, kw * 2, kh * 2);
    makeKey("DEL", UI_COLOR_KEY_RED, UI_COLOR_KEY_TXT, MTK_DEL, kw, kh, kw * 3, kh * 2);

    makeDigitKey("AB", "1", UI_COLOR_KEY_GRAY, MTK_1, kw, kh, 0, kh * 3);
    makeDigitKey("CDE", "2", UI_COLOR_KEY_GRAY, MTK_2, kw, kh, kw, kh * 3);
    makeDigitKey("FGH", "3", UI_COLOR_KEY_GRAY, MTK_3, kw, kh, kw * 2, kh * 3);

    lv_obj_t *enterBtn = lv_btn_create(_container);
    lv_obj_set_size(enterBtn, kw, kh * 2);
    lv_obj_set_pos(enterBtn, kw * 3, kh * 3);
    uiStyleBtn(enterBtn, UI_COLOR_KEY_GREEN, UI_COLOR_KEY_TXT);
    lv_obj_t *entLbl = lv_label_create(enterBtn);
    lv_label_set_text(entLbl, "E\nN\nT\nE\nR");
    lv_obj_set_style_text_align(entLbl, LV_TEXT_ALIGN_CENTER, 0);
    lv_obj_set_style_text_font(entLbl, &lv_font_montserrat_14, 0);
    lv_obj_center(entLbl);
    MtKeyData *entD = new MtKeyData{this, MTK_ENTER};
    lv_obj_add_event_cb(enterBtn, keyCb, LV_EVENT_CLICKED, entD);

    makeKey(".", UI_COLOR_KEY_BLACK, UI_COLOR_KEY_WHITE, MTK_DOT, kw, kh, 0, kh * 4);
    makeDigitKey("Simbols", "0", UI_COLOR_KEY_GRAY, MTK_0, kw, kh, kw, kh * 4);
    makeKey(",", UI_COLOR_KEY_BLACK, UI_COLOR_KEY_WHITE, MTK_COMMA, kw, kh, kw * 2, kh * 4);
}

void UiMultitapKeyboard::setBuffer(String *buffer) {
    _buffer = buffer;
    _engine.reset();
}

void UiMultitapKeyboard::tick() {
    if (!_buffer) return;
    _engine.tick();
}

void UiMultitapKeyboard::show() {
    if (_container) lv_obj_clear_flag(_container, LV_OBJ_FLAG_HIDDEN);
}

void UiMultitapKeyboard::hide() {
    if (_container) lv_obj_add_flag(_container, LV_OBJ_FLAG_HIDDEN);
}

bool UiMultitapKeyboard::isVisible() const {
    return _container && !lv_obj_has_flag(_container, LV_OBJ_FLAG_HIDDEN);
}
