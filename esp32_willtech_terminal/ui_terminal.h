#pragma once

#include <lvgl.h>
#include <functional>
#include "terminal_display.h"
#include "app_config.h"

class UiTerminal {
public:
    using KeyCallback = std::function<void(char c)>;
    using ConfigRequestCallback = std::function<void()>;

    void create(lv_obj_t *parent);
    void bindTerminal(TerminalDisplay *term);
    void setKeyCallback(KeyCallback cb) { _onKey = cb; }
    void setConfigRequestCallback(ConfigRequestCallback cb) { _onConfig = cb; }
    void refreshDisplay();
    void updateStatusBar(const String &left, const String &right);
    void applyKeyConfig(const AppConfig &cfg);

private:
    lv_obj_t *_screen = nullptr;
    lv_obj_t *_displayLabel = nullptr;
    lv_obj_t *_statusLeft = nullptr;
    lv_obj_t *_statusRight = nullptr;
    lv_obj_t *_logoArea = nullptr;
    TerminalDisplay *_terminal = nullptr;
    KeyCallback _onKey;
    ConfigRequestCallback _onConfig;
    uint32_t _logoPressStart = 0;

    lv_obj_t *makeKey(lv_obj_t *parent, const char *label, lv_color_t bg, lv_color_t fg, char value, int w, int h);
    lv_obj_t *makeDigitKey(lv_obj_t *parent, const char *letters, const char *digit, lv_color_t bg, char value, int w, int h);
    void onKeyPressed(char value);
    static void keyEventCb(lv_event_t *e);
    static void logoEventCb(lv_event_t *e);
};
