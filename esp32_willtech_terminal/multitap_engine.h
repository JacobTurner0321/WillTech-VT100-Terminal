#pragma once

#include <Arduino.h>

/** Multi-tap key identifiers (T9-style, celular antigo). */
enum MultiTapKey {
    MTK_NONE = -1,
    MTK_F1, MTK_F2, MTK_F3, MTK_F4,
    MTK_7, MTK_8, MTK_9, MTK_BACK,
    MTK_4, MTK_5, MTK_6, MTK_DEL,
    MTK_1, MTK_2, MTK_3,
    MTK_DOT, MTK_0, MTK_COMMA,
    MTK_ENTER,
};

/** Character set for a multi-tap key (null-terminated). */
const char *multitapKeySet(MultiTapKey key);

/**
 * T9 multi-tap input engine.
 * Same key within timeout cycles characters; << backspace; DEL clears all.
 */
class MultiTapEngine {
public:
    static const uint32_t CYCLE_TIMEOUT_MS = 800;

    enum Action {
        ACTION_NONE,
        ACTION_UPDATED,
        ACTION_ENTER,
    };

    void reset();
    void tick();
    void setDirectMode(bool direct);
    bool directMode() const { return _directMode; }
    Action handleKey(MultiTapKey key, String &buffer, size_t maxLen = 128);

private:
    MultiTapKey _lastKey = MTK_NONE;
    int _cycleIndex = 0;
    uint32_t _lastPressMs = 0;
    bool _directMode = false;

    void resetCycle();
};
