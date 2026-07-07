#pragma once

#include <lvgl.h>
#include <functional>
#include "multitap_engine.h"

/** On-screen T9 keyboard (layout conforme especificacao WillTech). */
class UiMultitapKeyboard {
public:
    using ChangeCallback = std::function<void()>;
    using EnterCallback = std::function<void()>;

    void create(lv_obj_t *parent, int yTop);
    void setBuffer(String *buffer);
    void setDirectMode(bool direct);
    void setMaxLength(size_t maxLen);
    void setChangeCallback(ChangeCallback cb) { _onChange = cb; }
    void setEnterCallback(EnterCallback cb) { _onEnter = cb; }
    void tick();
    void show();
    void hide();
    bool isVisible() const;

private:
    lv_obj_t *_container = nullptr;
    String *_buffer = nullptr;
    MultiTapEngine _engine;
    size_t _maxLen = 128;
    ChangeCallback _onChange;
    EnterCallback _onEnter;

    lv_obj_t *makeKey(const char *label, lv_color_t bg, lv_color_t fg, MultiTapKey key, int w, int h, int x, int y);
    lv_obj_t *makeDigitKey(const char *letters, const char *digit, lv_color_t bg, MultiTapKey key, int w, int h, int x, int y);
    void onKey(MultiTapKey key);
    static void keyCb(lv_event_t *e);
};
