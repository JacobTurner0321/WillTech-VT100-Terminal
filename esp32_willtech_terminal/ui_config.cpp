#include "ui_config.h"
#include "ui_styles.h"
#include "board_config.h"

struct RowClickData {
    UiConfig *ui;
    int index;
};

struct PwdCtx {
    lv_obj_t *overlay;
    String *buf;
    UiMultitapKeyboard *kb;
    std::function<void(bool)> cb;
};

static void pwdCleanup(PwdCtx *c, bool ok) {
    if (c->cb) c->cb(ok);
    lv_obj_del(c->overlay);
    delete c->kb;
    delete c->buf;
    delete c;
}

static void pwdOkEventCb(lv_event_t *e) {
    PwdCtx *c = (PwdCtx *)lv_event_get_user_data(e);
    bool ok = (*c->buf) == CONFIG_PASSWORD;
    pwdCleanup(c, ok);
}

static void pwdCancelEventCb(lv_event_t *e) {
    pwdCleanup((PwdCtx *)lv_event_get_user_data(e), false);
}

bool UiConfig::isWifiMultiTapField(int idx) const {
    return idx == FIELD_SSID || idx == FIELD_WIFI_PASS;
}

void UiConfig::configureKeyboardForField(int idx) {
    if (isWifiMultiTapField(idx)) {
        _keyboard.setDirectMode(false);
        _keyboard.setMaxLength(idx == FIELD_SSID ? WIFI_SSID_MAX : WIFI_PASS_MAX);
    } else if (idx >= 0 && idx < FIELD_COUNT && idx != 8) {
        _keyboard.setDirectMode(true);
        _keyboard.setMaxLength(32);
    }
}

void UiConfig::refreshEditor() {
    if (!_editorLabel || _activeField < 0) return;
    String display = _fieldText[_activeField];
    display += "|";
    lv_label_set_text(_editorLabel, display.c_str());
}

void UiConfig::refreshFieldLabel(int idx) {
    if (!_valueLabels[idx]) return;
    if (idx == 8) return;
    lv_label_set_text(_valueLabels[idx], _fieldText[idx].c_str());
}

void UiConfig::refreshActiveHighlight() {
    for (int i = 0; i < FIELD_COUNT; i++) {
        if (!_rows[i]) continue;
        if (i == _activeField) {
            lv_color_t hi = isWifiMultiTapField(i) ? lv_color_hex(0xFFD080) : lv_color_hex(0xE0E0E0);
            lv_obj_set_style_bg_color(_rows[i], hi, 0);
            lv_obj_set_style_bg_opa(_rows[i], LV_OPA_COVER, 0);
        } else {
            lv_obj_set_style_bg_opa(_rows[i], LV_OPA_TRANSP, 0);
        }
    }
}

void UiConfig::selectField(int idx) {
    if (idx < 0 || idx >= FIELD_COUNT || idx == 8) return;

    _activeField = idx;
    _keyboard.setBuffer(&_fieldText[idx]);
    configureKeyboardForField(idx);
    _keyboard.show();

    if (_editorHint) {
        if (idx == FIELD_SSID) {
            lv_label_set_text(_editorHint, "Multi-tap: editando SSID (toque tecla varias vezes p/ letras)");
        } else if (idx == FIELD_WIFI_PASS) {
            lv_label_set_text(_editorHint, "Multi-tap: editando Senha WiFi");
        } else {
            lv_label_set_text(_editorHint, "Modo direto: 1 toque = 1 caractere");
        }
    }

    refreshActiveHighlight();
    refreshFieldLabel(idx);
    refreshEditor();
}

void UiConfig::rowClickCb(lv_event_t *e) {
    RowClickData *d = (RowClickData *)lv_event_get_user_data(e);
    if (d && d->ui) d->ui->selectField(d->index);
}

lv_obj_t *UiConfig::addFieldRow(int idx, const char *label, int y, bool wifiField) {
    lv_obj_t *row = lv_obj_create(_scroll);
    lv_obj_set_size(row, BOARD_LCD_WIDTH - 20, 28);
    lv_obj_set_pos(row, 4, y);
    lv_obj_set_style_border_width(row, 1, 0);
    lv_obj_set_style_border_color(row, wifiField ? lv_color_hex(0xF28C33) : lv_color_hex(0xCCCCCC), 0);
    lv_obj_set_style_pad_hor(row, 6, 0);
    lv_obj_clear_flag(row, LV_OBJ_FLAG_SCROLLABLE);

    lv_obj_t *lbl = lv_label_create(row);
    lv_label_set_text(lbl, label);
    lv_obj_set_style_text_font(lbl, &lv_font_montserrat_12, 0);
    if (wifiField) lv_obj_set_style_text_color(lbl, lv_color_hex(0xF28C33), 0);
    lv_obj_align(lbl, LV_ALIGN_LEFT_MID, 0, 0);

    lv_obj_t *val = lv_label_create(row);
    lv_label_set_text(val, "");
    lv_obj_set_width(val, 165);
    lv_label_set_long_mode(val, LV_LABEL_LONG_DOT);
    lv_obj_align(val, LV_ALIGN_RIGHT_MID, 0, 0);
    _valueLabels[idx] = val;

    RowClickData *d = new RowClickData{this, idx};
    lv_obj_add_event_cb(row, rowClickCb, LV_EVENT_CLICKED, d);
    return row;
}

void UiConfig::create(lv_obj_t *parent) {
    _screen = parent;

    _panel = lv_obj_create(_screen);
    lv_obj_set_size(_panel, BOARD_LCD_WIDTH, BOARD_LCD_HEIGHT);
    lv_obj_center(_panel);
    lv_obj_set_style_bg_color(_panel, UI_COLOR_HEADER, 0);
    lv_obj_add_flag(_panel, LV_OBJ_FLAG_HIDDEN);

    lv_obj_t *title = lv_label_create(_panel);
    lv_label_set_text(title, "Configuracoes");
    lv_obj_set_style_text_font(title, &lv_font_montserrat_16, 0);
    lv_obj_align(title, LV_ALIGN_TOP_MID, 0, 6);

    lv_obj_t *closeBtn = lv_btn_create(_panel);
    lv_obj_set_size(closeBtn, 36, 28);
    uiStyleBtn(closeBtn, lv_color_hex(0x888888), lv_color_white());
    lv_obj_align(closeBtn, LV_ALIGN_TOP_LEFT, 4, 4);
    lv_obj_t *xLbl = lv_label_create(closeBtn);
    lv_label_set_text(xLbl, "X");
    lv_obj_center(xLbl);
    lv_obj_add_event_cb(closeBtn, closeCb, LV_EVENT_CLICKED, this);

    lv_obj_t *saveBtn = lv_btn_create(_panel);
    lv_obj_set_size(saveBtn, 72, 28);
    uiStyleBtn(saveBtn, UI_COLOR_SCAN, UI_COLOR_KEY_TXT);
    lv_obj_align(saveBtn, LV_ALIGN_TOP_RIGHT, -4, 4);
    lv_obj_t *saveLbl = lv_label_create(saveBtn);
    lv_label_set_text(saveLbl, "SALVAR");
    lv_obj_set_style_text_font(saveLbl, &lv_font_montserrat_12, 0);
    lv_obj_center(saveLbl);
    lv_obj_add_event_cb(saveBtn, saveCb, LV_EVENT_CLICKED, this);

    // WiFi SSID + Senha (destaque)
    _rows[FIELD_SSID] = lv_obj_create(_panel);
    lv_obj_set_size(_rows[FIELD_SSID], BOARD_LCD_WIDTH - 12, 30);
    lv_obj_set_pos(_rows[FIELD_SSID], 6, 36);
    lv_obj_set_style_border_width(_rows[FIELD_SSID], 2, 0);
    lv_obj_set_style_border_color(_rows[FIELD_SSID], lv_color_hex(0xF28C33), 0);
    lv_obj_set_style_pad_hor(_rows[FIELD_SSID], 6, 0);
    lv_obj_t *ssidLbl = lv_label_create(_rows[FIELD_SSID]);
    lv_label_set_text(ssidLbl, "SSID:");
    lv_obj_set_style_text_color(ssidLbl, lv_color_hex(0xF28C33), 0);
    lv_obj_align(ssidLbl, LV_ALIGN_LEFT_MID, 0, 0);
    _valueLabels[FIELD_SSID] = lv_label_create(_rows[FIELD_SSID]);
    lv_obj_set_width(_valueLabels[FIELD_SSID], 200);
    lv_label_set_long_mode(_valueLabels[FIELD_SSID], LV_LABEL_LONG_DOT);
    lv_obj_align(_valueLabels[FIELD_SSID], LV_ALIGN_RIGHT_MID, 0, 0);
    RowClickData *dSsid = new RowClickData{this, FIELD_SSID};
    lv_obj_add_event_cb(_rows[FIELD_SSID], rowClickCb, LV_EVENT_CLICKED, dSsid);

    _rows[FIELD_WIFI_PASS] = lv_obj_create(_panel);
    lv_obj_set_size(_rows[FIELD_WIFI_PASS], BOARD_LCD_WIDTH - 12, 30);
    lv_obj_set_pos(_rows[FIELD_WIFI_PASS], 6, 70);
    lv_obj_set_style_border_width(_rows[FIELD_WIFI_PASS], 2, 0);
    lv_obj_set_style_border_color(_rows[FIELD_WIFI_PASS], lv_color_hex(0xF28C33), 0);
    lv_obj_set_style_pad_hor(_rows[FIELD_WIFI_PASS], 6, 0);
    lv_obj_t *passLbl = lv_label_create(_rows[FIELD_WIFI_PASS]);
    lv_label_set_text(passLbl, "Senha WiFi:");
    lv_obj_set_style_text_color(passLbl, lv_color_hex(0xF28C33), 0);
    lv_obj_align(passLbl, LV_ALIGN_LEFT_MID, 0, 0);
    _valueLabels[FIELD_WIFI_PASS] = lv_label_create(_rows[FIELD_WIFI_PASS]);
    lv_obj_set_width(_valueLabels[FIELD_WIFI_PASS], 190);
    lv_label_set_long_mode(_valueLabels[FIELD_WIFI_PASS], LV_LABEL_LONG_DOT);
    lv_obj_align(_valueLabels[FIELD_WIFI_PASS], LV_ALIGN_RIGHT_MID, 0, 0);
    RowClickData *dPass = new RowClickData{this, FIELD_WIFI_PASS};
    lv_obj_add_event_cb(_rows[FIELD_WIFI_PASS], rowClickCb, LV_EVENT_CLICKED, dPass);

    // Editor grande (texto digitado + cursor)
    _editorBox = lv_obj_create(_panel);
    lv_obj_set_size(_editorBox, BOARD_LCD_WIDTH - 12, 44);
    lv_obj_set_pos(_editorBox, 6, 104);
    lv_obj_set_style_bg_color(_editorBox, lv_color_white(), 0);
    lv_obj_set_style_border_width(_editorBox, 1, 0);
    lv_obj_set_style_border_color(_editorBox, lv_color_hex(0xF28C33), 0);
    lv_obj_set_style_pad_all(_editorBox, 6, 0);

    _editorHint = lv_label_create(_editorBox);
    lv_label_set_text(_editorHint, "Toque SSID ou Senha WiFi acima");
    lv_obj_set_style_text_font(_editorHint, &lv_font_montserrat_10, 0);
    lv_obj_set_style_text_color(_editorHint, lv_color_hex(0x888888), 0);
    lv_obj_align(_editorHint, LV_ALIGN_TOP_LEFT, 0, 0);

    _editorLabel = lv_label_create(_editorBox);
    lv_label_set_text(_editorLabel, "|");
    lv_obj_set_style_text_font(_editorLabel, &lv_font_montserrat_14, 0);
    lv_obj_set_width(_editorLabel, BOARD_LCD_WIDTH - 28);
    lv_label_set_long_mode(_editorLabel, LV_LABEL_LONG_SCROLL_CIRCULAR);
    lv_obj_align(_editorLabel, LV_ALIGN_BOTTOM_LEFT, 0, 0);

    // Demais campos (scroll)
    _scroll = lv_obj_create(_panel);
    lv_obj_set_size(_scroll, BOARD_LCD_WIDTH, 72);
    lv_obj_set_pos(_scroll, 0, 152);
    lv_obj_set_style_bg_opa(_scroll, LV_OPA_TRANSP, 0);
    lv_obj_set_style_border_width(_scroll, 0, 0);
    lv_obj_add_flag(_scroll, LV_OBJ_FLAG_SCROLLABLE);

    const char *labels[] = {
        "Servidor:", "Terminal:", "Gateway:", "Mascara:",
        "Porta:", "", "", "Baud:", "Protocolo:"
    };
    int mapIdx[] = {0, 1, 2, 3, 4, -1, -1, 7, 8};
    int y = 0;
    for (int i = 0; i < 5; i++) {
        _rows[mapIdx[i]] = addFieldRow(mapIdx[i], labels[mapIdx[i]], y, false);
        y += 30;
    }
    _rows[7] = addFieldRow(7, "Baud leitor:", y, false);

    lv_obj_t *protoRow = lv_obj_create(_scroll);
    lv_obj_set_size(protoRow, BOARD_LCD_WIDTH - 20, 28);
    lv_obj_set_pos(protoRow, 4, y + 30);
    lv_obj_set_style_bg_opa(protoRow, LV_OPA_TRANSP, 0);
    lv_obj_set_style_border_width(protoRow, 1, 0);
    _rows[8] = protoRow;
    lv_obj_t *protoLbl = lv_label_create(protoRow);
    lv_label_set_text(protoLbl, "Protocolo:");
    lv_obj_align(protoLbl, LV_ALIGN_LEFT_MID, 6, 0);
    _protoDropdown = lv_dropdown_create(protoRow);
    lv_dropdown_set_options(_protoDropdown, "VT-100\nSTX");
    lv_obj_set_width(_protoDropdown, 140);
    lv_obj_align(_protoDropdown, LV_ALIGN_RIGHT_MID, -4, 0);

    _keyboard.create(_panel, 228);
    _keyboard.setChangeCallback([this]() {
        if (_activeField >= 0) {
            refreshFieldLabel(_activeField);
            refreshEditor();
        }
    });
    _keyboard.setEnterCallback([this]() {
        if (_activeField == FIELD_SSID) {
            selectField(FIELD_WIFI_PASS);
        } else if (_activeField == FIELD_WIFI_PASS) {
            selectField(FIELD_SSID);
        }
    });
}

void UiConfig::loadEditToFields() {
    _fieldText[0] = _edit.serverIp;
    _fieldText[1] = _edit.terminalIp;
    _fieldText[2] = _edit.gateway;
    _fieldText[3] = _edit.netmask;
    _fieldText[4] = String(_edit.remotePort);
    _fieldText[5] = _edit.wifiSsid;
    _fieldText[6] = _edit.wifiPassword;
    _fieldText[7] = String((unsigned long)_edit.barcodeBaud);
    for (int i = 0; i < 8; i++) refreshFieldLabel(i);
    lv_dropdown_set_selected(_protoDropdown, _edit.protocol);
}

void UiConfig::loadFromConfig(const AppConfig &cfg) {
    _edit = cfg;
    loadEditToFields();
    selectField(FIELD_SSID);
}

void UiConfig::applyFieldToEdit(int idx) {
    switch (idx) {
        case 0: strncpy(_edit.serverIp, _fieldText[0].c_str(), sizeof(_edit.serverIp) - 1); _edit.serverIp[sizeof(_edit.serverIp)-1]=0; break;
        case 1: strncpy(_edit.terminalIp, _fieldText[1].c_str(), sizeof(_edit.terminalIp) - 1); _edit.terminalIp[sizeof(_edit.terminalIp)-1]=0; break;
        case 2: strncpy(_edit.gateway, _fieldText[2].c_str(), sizeof(_edit.gateway) - 1); _edit.gateway[sizeof(_edit.gateway)-1]=0; break;
        case 3: strncpy(_edit.netmask, _fieldText[3].c_str(), sizeof(_edit.netmask) - 1); _edit.netmask[sizeof(_edit.netmask)-1]=0; break;
        case 4: _edit.remotePort = (uint16_t)_fieldText[4].toInt(); break;
        case 5: strncpy(_edit.wifiSsid, _fieldText[5].c_str(), sizeof(_edit.wifiSsid) - 1); _edit.wifiSsid[sizeof(_edit.wifiSsid)-1]=0; break;
        case 6: strncpy(_edit.wifiPassword, _fieldText[6].c_str(), sizeof(_edit.wifiPassword) - 1); _edit.wifiPassword[sizeof(_edit.wifiPassword)-1]=0; break;
        case 7: _edit.barcodeBaud = normalizeBarcodeBaud((uint32_t)_fieldText[7].toInt()); break;
        default: break;
    }
}

void UiConfig::show() {
    lv_obj_clear_flag(_panel, LV_OBJ_FLAG_HIDDEN);
    selectField(FIELD_SSID);
}

void UiConfig::hide() {
    lv_obj_add_flag(_panel, LV_OBJ_FLAG_HIDDEN);
    _activeField = -1;
    _keyboard.hide();
}

bool UiConfig::isVisible() const {
    return !lv_obj_has_flag(_panel, LV_OBJ_FLAG_HIDDEN);
}

void UiConfig::tick() {
    _keyboard.tick();
    if (_activeField >= 0) refreshEditor();
}

void UiConfig::saveCb(lv_event_t *e) {
    UiConfig *self = (UiConfig *)lv_event_get_user_data(e);
    for (int i = 0; i < 8; i++) self->applyFieldToEdit(i);
    self->_edit.protocol = lv_dropdown_get_selected(self->_protoDropdown);
    self->_edit.barcodeBaud = normalizeBarcodeBaud(self->_edit.barcodeBaud);
    if (self->_onSave) self->_onSave(self->_edit);
    self->hide();
}

void UiConfig::closeCb(lv_event_t *e) {
    UiConfig *self = (UiConfig *)lv_event_get_user_data(e);
    self->hide();
    if (self->_onClose) self->_onClose();
}

bool UiConfig::showPasswordDialog(lv_obj_t *parent, std::function<void(bool ok)> cb) {
    lv_obj_t *overlay = lv_obj_create(parent);
    lv_obj_set_size(overlay, BOARD_LCD_WIDTH, BOARD_LCD_HEIGHT);
    lv_obj_set_style_bg_color(overlay, lv_color_hex(0xE8E8E8), 0);
    lv_obj_set_pos(overlay, 0, 0);
    lv_obj_clear_flag(overlay, LV_OBJ_FLAG_SCROLLABLE);

    lv_obj_t *lbl = lv_label_create(overlay);
    lv_label_set_text(lbl, "Digite a senha (123456):");
    lv_obj_align(lbl, LV_ALIGN_TOP_MID, 0, 8);

    String *pwdBuf = new String("");
    lv_obj_t *editorBox = lv_obj_create(overlay);
    lv_obj_set_size(editorBox, BOARD_LCD_WIDTH - 16, 40);
    lv_obj_align(editorBox, LV_ALIGN_TOP_MID, 0, 28);
    lv_obj_set_style_bg_color(editorBox, lv_color_white(), 0);

    lv_obj_t *valLbl = lv_label_create(editorBox);
    lv_label_set_text(valLbl, "|");
    lv_obj_set_width(valLbl, BOARD_LCD_WIDTH - 32);
    lv_label_set_long_mode(valLbl, LV_LABEL_LONG_SCROLL_CIRCULAR);
    lv_obj_center(valLbl);

    UiMultitapKeyboard *kb = new UiMultitapKeyboard();
    kb->create(overlay, 78);
    kb->setBuffer(pwdBuf);
    kb->setDirectMode(true);
    kb->setMaxLength(16);
    kb->setChangeCallback([valLbl, pwdBuf]() {
        String s = *pwdBuf;
        s += "|";
        lv_label_set_text(valLbl, s.c_str());
    });

    lv_obj_t *cancelBtn = lv_btn_create(overlay);
    lv_obj_set_size(cancelBtn, 100, 32);
    lv_obj_align(cancelBtn, LV_ALIGN_BOTTOM_LEFT, 8, -8);
    uiStyleBtn(cancelBtn, lv_color_hex(0xAAAAAA), lv_color_white());
    lv_obj_t *cLbl = lv_label_create(cancelBtn);
    lv_label_set_text(cLbl, "Cancel");
    lv_obj_center(cLbl);

    lv_obj_t *okBtn = lv_btn_create(overlay);
    lv_obj_set_size(okBtn, 100, 32);
    lv_obj_align(okBtn, LV_ALIGN_BOTTOM_RIGHT, -8, -8);
    uiStyleBtn(okBtn, UI_COLOR_SCAN, UI_COLOR_KEY_TXT);
    lv_obj_t *oLbl = lv_label_create(okBtn);
    lv_label_set_text(oLbl, "OK");
    lv_obj_center(oLbl);

    PwdCtx *ctx = new PwdCtx{overlay, pwdBuf, kb, cb};

    lv_obj_add_event_cb(cancelBtn, pwdCancelEventCb, LV_EVENT_CLICKED, ctx);
    lv_obj_add_event_cb(okBtn, pwdOkEventCb, LV_EVENT_CLICKED, ctx);
    kb->setEnterCallback([ctx]() {
        bool ok = (*ctx->buf) == CONFIG_PASSWORD;
        pwdCleanup(ctx, ok);
    });

    return true;
}
