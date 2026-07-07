#pragma once

#include <Arduino.h>
#include <Preferences.h>

struct AppConfig {
    char serverIp[16];
    char terminalIp[16];
    char gateway[16];
    char netmask[16];
    uint16_t remotePort;
    uint8_t protocol;       // 0 = VT100, 1 = STX
    char wifiSsid[33];
    char wifiPassword[65];
    int f1Ascii;
    int f2Ascii;
    int f3Ascii;
    int f4Ascii;
    int dotAscii;
    int commaAscii;
    int delChar;            // 27 = ESC or 127 = DEL
    int displayMode;        // 1 or 2
    int orientation;        // 1 = vertical 20x4, 2 = horizontal 40x4
    uint32_t barcodeBaud;   // UART scanner: 1200 .. 115200
};

/** Clamp scanner baud to supported range (1200–115200). */
uint32_t normalizeBarcodeBaud(uint32_t baud);

class ConfigStore {
public:
    void begin();
    void load(AppConfig &cfg);
    void save(const AppConfig &cfg);
    void setDefaults(AppConfig &cfg);

private:
    Preferences _prefs;
};

extern AppConfig g_config;
