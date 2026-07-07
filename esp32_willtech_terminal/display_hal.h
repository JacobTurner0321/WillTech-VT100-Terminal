#pragma once

#include <lvgl.h>
#include <Wire.h>
#include "board_config.h"

bool displayHalInit();
void displayHalTick();
void displayHalRefresh();
bool displayHalLock(int timeoutMs = -1);
void displayHalUnlock();
lv_disp_t *displayHalGetLvgl();

class TouchDriver {
public:
    bool begin();
    bool read(int16_t &x, int16_t &y);
};
