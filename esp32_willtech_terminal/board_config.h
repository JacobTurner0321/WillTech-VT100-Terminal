#pragma once

// Elecrow ESP32-S3 3.5" IPS 320x480 (DLE06235B) - ST77922 QSPI
// Pin map: https://www.elecrow.com/wiki/3.5_ESP32-S3_Display_with_320x480_Capacitive_IPS_Touch_Panel.html

// Portrait only (vertical), matching Android MainActivity / Display 20x4 — not landscape 40x4
#define BOARD_LCD_WIDTH   320
#define BOARD_LCD_HEIGHT  480
#define BOARD_LCD_PORTRAIT 1

// LCD QSPI
#define LCD_PIN_CS        10
#define LCD_PIN_SCK       12
#define LCD_PIN_D0        11
#define LCD_PIN_D1        13
#define LCD_PIN_D2        14
#define LCD_PIN_D3        9
#define LCD_PIN_RST       -1   // Shared with ESP EN
#define LCD_PIN_BL        41

// Touch I2C (FT6336 / compatible)
#define TOUCH_PIN_SDA     38
#define TOUCH_PIN_SCL     39
#define TOUCH_PIN_RST     48
#define TOUCH_PIN_INT     47
#define TOUCH_I2C_ADDR    0x38

// Barcode scanner UART TTL (expansion header GPIO45/46)
#define BARCODE_UART_RX   45   // Connect to scanner TX
#define BARCODE_UART_TX   46   // Connect to scanner RX
#define BARCODE_BAUD_MIN      1200
#define BARCODE_BAUD_MAX      115200
#define BARCODE_BAUD_DEFAULT  9600

// Firmware version shown in status bar
#define FIRMWARE_VERSION  "2.7.0"

// Senha padrao configuracoes (long-press logo ~1,2s)
#define CONFIG_PASSWORD   "123456"
