/**
 * Display HAL for Elecrow ESP32-S3 3.5" IPS (ST77922 QSPI).
 * Uses ESP32_Display_Panel v1.x Board API + official LVGL flush pattern.
 */
#include <Arduino.h>
#include "display_hal.h"

#include <lvgl.h>
#include <esp_heap_caps.h>
#include <freertos/FreeRTOS.h>
#include <freertos/semphr.h>
#include <freertos/task.h>

#if __has_include(<esp_display_panel.hpp>)
#define WT_USE_ESP_PANEL_V1 1
#include <esp_display_panel.hpp>
using namespace esp_panel::drivers;
using namespace esp_panel::board;
#else
#include <ESP_Panel_Library.h>
#endif

static lv_disp_draw_buf_t draw_buf;
static lv_color_t *buf1 = nullptr;
static lv_color_t *buf2 = nullptr;
static lv_disp_drv_t disp_drv;
static lv_indev_drv_t indev_drv;
static TouchDriver touchDrv;

static SemaphoreHandle_t s_lvglMux = nullptr;
static TaskHandle_t s_lvglTask = nullptr;

static void backlightOn() {
    pinMode(LCD_PIN_BL, OUTPUT);
    digitalWrite(LCD_PIN_BL, HIGH);
}

#if WT_USE_ESP_PANEL_V1

static Board *s_board = nullptr;
static LCD *s_lcd = nullptr;

static void lvglRounderCb(lv_disp_drv_t *drv, lv_area_t *area) {
    LCD *lcd = (LCD *)drv->user_data;
    if (!lcd) return;

    uint8_t x_align = lcd->getBasicAttributes().basic_bus_spec.x_coord_align;
    uint8_t y_align = lcd->getBasicAttributes().basic_bus_spec.y_coord_align;

    if (x_align > 1) {
        area->x1 &= ~(x_align - 1);
        area->x2 = (area->x2 & ~(x_align - 1)) + x_align - 1;
    }
    if (y_align > 1) {
        area->y1 &= ~(y_align - 1);
        area->y2 = (area->y2 & ~(y_align - 1)) + y_align - 1;
    }
}

static void lvglFlushCb(lv_disp_drv_t *drv, const lv_area_t *area, lv_color_t *color_map) {
    LCD *lcd = (LCD *)drv->user_data;
    if (!lcd) {
        lv_disp_flush_ready(drv);
        return;
    }

    lcd->drawBitmap(area->x1, area->y1, area->x2 - area->x1 + 1, area->y2 - area->y1 + 1,
                    (const uint8_t *)color_map);

    if (lcd->getBus()->getBasicAttributes().type == ESP_PANEL_BUS_TYPE_RGB) {
        lv_disp_flush_ready(drv);
    }
}

IRAM_ATTR static bool onDrawBitmapFinishCallback(void *user_data) {
    lv_disp_drv_t *drv = (lv_disp_drv_t *)user_data;
    lv_disp_flush_ready(drv);
    return false;
}

static void configureQspiBus(LCD *lcd) {
    if (!lcd) return;
    Bus *bus = lcd->getBus();
    if (!bus || bus->getBasicAttributes().type != ESP_PANEL_BUS_TYPE_QSPI) return;

    BusQSPI *qspi = static_cast<BusQSPI *>(bus);
    qspi->configQSPI_TransQueueDepth(1);
    Serial.println("[Display] QSPI queue depth = 1");
}

static void drawBootSplash(LCD *lcd) {
    if (!lcd) return;

    static uint16_t line[BOARD_LCD_WIDTH];
    for (int x = 0; x < BOARD_LCD_WIDTH; x++) {
        line[x] = 0xFFFF;
    }

    for (int y = 0; y < BOARD_LCD_HEIGHT; y++) {
        lcd->drawBitmap(0, y, BOARD_LCD_WIDTH, 1, (const uint8_t *)line);
    }
    delay(120);
    Serial.println("[Display] Boot splash drawn");
}

#else

static ESP_Panel *s_panel = nullptr;

static void lvglFlushCb(lv_disp_drv_t *drv, const lv_area_t *area, lv_color_t *color_map) {
    if (s_panel) {
        ESP_PanelLcd *lcd = s_panel->getLcd();
        if (lcd) {
            lcd->drawBitmap(area->x1, area->y1, area->x2 - area->x1 + 1, area->y2 - area->y1 + 1,
                            (uint8_t *)color_map);
        }
    }
    lv_disp_flush_ready(drv);
}

#endif

static void lvglTouchReadCb(lv_indev_drv_t *drv, lv_indev_data_t *data) {
    (void)drv;
    int16_t x = 0, y = 0;
    if (touchDrv.read(x, y)) {
        data->state = LV_INDEV_STATE_PRESSED;
        data->point.x = x;
        data->point.y = y;
    } else {
        data->state = LV_INDEV_STATE_RELEASED;
    }
}

static void lvglTask(void *arg) {
    (void)arg;
    while (true) {
        if (xSemaphoreTakeRecursive(s_lvglMux, portMAX_DELAY) == pdTRUE) {
            uint32_t delayMs = lv_timer_handler();
            xSemaphoreGiveRecursive(s_lvglMux);
            if (delayMs > 30) delayMs = 30;
            if (delayMs < 2) delayMs = 2;
            vTaskDelay(pdMS_TO_TICKS(delayMs));
        }
    }
}

bool TouchDriver::begin() {
    pinMode(TOUCH_PIN_RST, OUTPUT);
    digitalWrite(TOUCH_PIN_RST, LOW);
    delay(10);
    digitalWrite(TOUCH_PIN_RST, HIGH);
    delay(50);
    Wire.begin(TOUCH_PIN_SDA, TOUCH_PIN_SCL);
    return true;
}

bool TouchDriver::read(int16_t &x, int16_t &y) {
    Wire.beginTransmission(TOUCH_I2C_ADDR);
    Wire.write(0x03);
    if (Wire.endTransmission(false) != 0) return false;
    if (Wire.requestFrom(TOUCH_I2C_ADDR, (uint8_t)4) != 4) return false;

    uint8_t xh = Wire.read();
    uint8_t xl = Wire.read();
    uint8_t yh = Wire.read();
    uint8_t yl = Wire.read();
    if ((xh >> 4) == 0) return false;

    x = ((xh & 0x0F) << 8) | xl;
    y = ((yh & 0x0F) << 8) | yl;
    if (x > BOARD_LCD_WIDTH) x = BOARD_LCD_WIDTH - 1;
    if (y > BOARD_LCD_HEIGHT) y = BOARD_LCD_HEIGHT - 1;
    return true;
}

static bool initLvgl(void *lcdUserData) {
    lv_init();

    const size_t buf_pixels = (size_t)BOARD_LCD_WIDTH * 20;
    buf1 = (lv_color_t *)heap_caps_malloc(buf_pixels * sizeof(lv_color_t), MALLOC_CAP_INTERNAL | MALLOC_CAP_8BIT);
    buf2 = (lv_color_t *)heap_caps_malloc(buf_pixels * sizeof(lv_color_t), MALLOC_CAP_INTERNAL | MALLOC_CAP_8BIT);
    if (!buf1 || !buf2) {
        Serial.println("[Display] FATAL: LVGL buffer alloc failed");
        return false;
    }

    lv_disp_draw_buf_init(&draw_buf, buf1, buf2, buf_pixels);

    lv_disp_drv_init(&disp_drv);
    disp_drv.hor_res = BOARD_LCD_WIDTH;
    disp_drv.ver_res = BOARD_LCD_HEIGHT;
    disp_drv.flush_cb = lvglFlushCb;
    disp_drv.draw_buf = &draw_buf;
    disp_drv.user_data = lcdUserData;

#if WT_USE_ESP_PANEL_V1
    LCD *lcd = (LCD *)lcdUserData;
    if (lcd) {
        const auto &spec = lcd->getBasicAttributes().basic_bus_spec;
        if (spec.x_coord_align > 1 || spec.y_coord_align > 1) {
            disp_drv.rounder_cb = lvglRounderCb;
        }
    }
#endif

    lv_disp_drv_register(&disp_drv);

#if WT_USE_ESP_PANEL_V1
    if (s_lcd && s_lcd->getBus()->getBasicAttributes().type != ESP_PANEL_BUS_TYPE_RGB) {
        s_lcd->attachDrawBitmapFinishCallback(onDrawBitmapFinishCallback, (void *)&disp_drv);
        Serial.println("[Display] QSPI draw-finish callback attached");
    }
#endif

    lv_indev_drv_init(&indev_drv);
    indev_drv.type = LV_INDEV_TYPE_POINTER;
    indev_drv.read_cb = lvglTouchReadCb;
    lv_indev_drv_register(&indev_drv);

    s_lvglMux = xSemaphoreCreateRecursiveMutex();
    if (!s_lvglMux) {
        Serial.println("[Display] FATAL: LVGL mutex alloc failed");
        return false;
    }

    BaseType_t ok = xTaskCreatePinnedToCore(lvglTask, "lvgl", 6144, nullptr, 2, &s_lvglTask, 1);
    if (ok != pdPASS) {
        Serial.println("[Display] FATAL: LVGL task create failed");
        return false;
    }

    return true;
}

bool displayHalInit() {
    backlightOn();
    Serial.println("[Display] Backlight GPIO41 HIGH");

#if WT_USE_ESP_PANEL_V1
    Serial.println("[Display] Board init (ESP32_Display_Panel v1.x)...");

    s_board = new Board();
    if (!s_board) {
        Serial.println("[Display] board alloc failed");
        return false;
    }
    if (!s_board->init()) {
        Serial.println("[Display] board->init() failed — run instalar_placa.bat");
        return false;
    }

    s_lcd = s_board->getLCD();
    configureQspiBus(s_lcd);

    if (!s_board->begin()) {
        Serial.println("[Display] board->begin() failed — check esp_panel_drivers_conf.h (ST77922)");
        return false;
    }

    if (s_lcd) {
        s_lcd->displayOn();
        Serial.printf("[Display] LCD %dx%d\n", s_lcd->getFrameWidth(), s_lcd->getFrameHeight());
        drawBootSplash(s_lcd);
    }

    Backlight *bl = s_board->getBacklight();
    if (bl) {
        bl->on();
        Serial.println("[Display] Backlight ON (library)");
    }
    backlightOn();

#else
    Serial.println("[Display] Panel init (ESP32_Display_Panel v0.2.x)...");
    s_panel = new ESP_Panel();
    if (!s_panel) return false;
    s_panel->init();
    s_panel->begin();
    ESP_PanelLcd *lcd = s_panel->getLcd();
    if (lcd) lcd->displayOn();
#endif

    touchDrv.begin();

#if WT_USE_ESP_PANEL_V1
    if (!initLvgl(s_lcd)) return false;
#else
    if (!initLvgl(s_panel ? s_panel->getLcd() : nullptr)) return false;
#endif

    Serial.println("[Display] LVGL ready");
    return true;
}

bool displayHalLock(int timeoutMs) {
    if (!s_lvglMux) return true;
    TickType_t ticks = (timeoutMs < 0) ? portMAX_DELAY : pdMS_TO_TICKS(timeoutMs);
    return xSemaphoreTakeRecursive(s_lvglMux, ticks) == pdTRUE;
}

void displayHalUnlock() {
    if (s_lvglMux) {
        xSemaphoreGiveRecursive(s_lvglMux);
    }
}

void displayHalTick() {
    // LVGL runs in dedicated FreeRTOS task.
}

void displayHalRefresh() {
    if (displayHalLock()) {
        lv_refr_now(NULL);
        displayHalUnlock();
    }
}

lv_disp_t *displayHalGetLvgl() {
    return lv_disp_get_default();
}
