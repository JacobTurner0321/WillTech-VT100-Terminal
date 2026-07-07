#pragma once

#include <lvgl.h>
#include <functional>
#include "app_config.h"
#include "ui_multitap_keyboard.h"

class UiConfig {
public:
    static const int FIELD_SSID = 5;
    static const int FIELD_WIFI_PASS = 6;
    static const int FIELD_COUNT = 9;
    static const size_t WIFI_SSID_MAX = 32;
    static const size_t WIFI_PASS_MAX = 64;

    using SaveCallback = std::function<void(const AppConfig &cfg)>;
    using CloseCallback = std::function<void()>;

    void create(lv_obj_t *parent);
    void show();
    void hide();
    bool isVisible() const;
    void loadFromConfig(const AppConfig &cfg);
    void tick();
    void setSaveCallback(SaveCallback cb) { _onSave = cb; }
    void setCloseCallback(CloseCallback cb) { _onClose = cb; }

    static bool showPasswordDialog(lv_obj_t *parent, std::function<void(bool ok)> cb);

private:
    lv_obj_t *_screen = nullptr;
    lv_obj_t *_panel = nullptr;
    lv_obj_t *_scroll = nullptr;
    lv_obj_t *_rows[FIELD_COUNT] = {};
    lv_obj_t *_valueLabels[FIELD_COUNT] = {};
    lv_obj_t *_editorBox = nullptr;
    lv_obj_t *_editorLabel = nullptr;
    lv_obj_t *_editorHint = nullptr;
    lv_obj_t *_protoDropdown = nullptr;
    UiMultitapKeyboard _keyboard;
    SaveCallback _onSave;
    CloseCallback _onClose;
    AppConfig _edit;
    String _fieldText[FIELD_COUNT];
    int _activeField = -1;

    lv_obj_t *addFieldRow(int idx, const char *label, int y, bool wifiField);
    void selectField(int idx);
    void refreshFieldLabel(int idx);
    void refreshEditor();
    void refreshActiveHighlight();
    void applyFieldToEdit(int idx);
    void loadEditToFields();
    bool isWifiMultiTapField(int idx) const;
    void configureKeyboardForField(int idx);

    static void saveCb(lv_event_t *e);
    static void closeCb(lv_event_t *e);
    static void rowClickCb(lv_event_t *e);
};
