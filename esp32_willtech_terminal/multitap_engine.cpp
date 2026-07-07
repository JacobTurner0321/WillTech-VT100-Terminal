#include "multitap_engine.h"

const char *multitapKeySet(MultiTapKey key) {
    switch (key) {
        case MTK_1:   return "1ABab";
        case MTK_2:   return "2CDEcde";
        case MTK_3:   return "3FGHfgh";
        case MTK_4:   return "4IJKijk";
        case MTK_5:   return "5LMNlmn";
        case MTK_6:   return "6OPQopq";
        case MTK_7:   return "7RSTrst";
        case MTK_8:   return "8UVWuvw";
        case MTK_9:   return "9XYZxyz";
        case MTK_0:   return "0 @-_~#$%&*!?()";  // 0, space, symbols
        case MTK_DOT: return ".";
        case MTK_COMMA: return ",";
        default:      return "";
    }
}

void MultiTapEngine::setDirectMode(bool direct) {
    _directMode = direct;
    resetCycle();
}

void MultiTapEngine::reset() {
    resetCycle();
}

void MultiTapEngine::resetCycle() {
    _lastKey = MTK_NONE;
    _cycleIndex = 0;
    _lastPressMs = 0;
}

void MultiTapEngine::tick() {
    if (_lastKey != MTK_NONE && (millis() - _lastPressMs) > CYCLE_TIMEOUT_MS) {
        resetCycle();
    }
}

MultiTapEngine::Action MultiTapEngine::handleKey(MultiTapKey key, String &buffer, size_t maxLen) {
    tick();

    if (key == MTK_BACK) {
        resetCycle();
        if (buffer.length() > 0) {
            buffer.remove(buffer.length() - 1);
            return ACTION_UPDATED;
        }
        return ACTION_NONE;
    }

    if (key == MTK_DEL) {
        resetCycle();
        buffer = "";
        return ACTION_UPDATED;
    }

    if (key == MTK_ENTER) {
        resetCycle();
        return ACTION_ENTER;
    }

    if (key == MTK_F1 || key == MTK_F2 || key == MTK_F3 || key == MTK_F4) {
        return ACTION_NONE;
    }

    const char *set = multitapKeySet(key);
    if (!set || set[0] == '\0') {
        return ACTION_NONE;
    }

    if (buffer.length() >= maxLen) {
        return ACTION_NONE;
    }

    if (_directMode) {
        resetCycle();
        buffer += set[0];
        return ACTION_UPDATED;
    }

    size_t setLen = strlen(set);
    uint32_t now = millis();

    if (key == _lastKey && (now - _lastPressMs) < CYCLE_TIMEOUT_MS) {
        _cycleIndex = (_cycleIndex + 1) % (int)setLen;
        if (buffer.length() > 0) {
            buffer.setCharAt(buffer.length() - 1, set[_cycleIndex]);
        } else {
            buffer += set[_cycleIndex];
        }
    } else {
        resetCycle();
        _lastKey = key;
        _cycleIndex = 0;
        buffer += set[0];
    }

    _lastPressMs = now;
    return ACTION_UPDATED;
}
