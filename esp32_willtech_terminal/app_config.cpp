#include "app_config.h"
#include "board_config.h"

AppConfig g_config;

uint32_t normalizeBarcodeBaud(uint32_t baud) {
    if (baud < BARCODE_BAUD_MIN) return BARCODE_BAUD_DEFAULT;
    if (baud > BARCODE_BAUD_MAX) return BARCODE_BAUD_MAX;
    return baud;
}

void ConfigStore::begin() {
    _prefs.begin("witerm", false);
}

void ConfigStore::setDefaults(AppConfig &cfg) {
    strncpy(cfg.serverIp, "192.168.0.100", sizeof(cfg.serverIp));
    strncpy(cfg.terminalIp, "192.168.0.35", sizeof(cfg.terminalIp));
    strncpy(cfg.gateway, "192.168.0.1", sizeof(cfg.gateway));
    strncpy(cfg.netmask, "255.255.255.0", sizeof(cfg.netmask));
    cfg.remotePort = 1001;
    cfg.protocol = 0;
    strncpy(cfg.wifiSsid, "Wterm", sizeof(cfg.wifiSsid));
    strncpy(cfg.wifiPassword, "AAAFFF1234", sizeof(cfg.wifiPassword));
    cfg.f1Ascii = 55;
    cfg.f2Ascii = 55;
    cfg.f3Ascii = 55;
    cfg.f4Ascii = 55;
    cfg.dotAscii = 46;
    cfg.commaAscii = 44;
    cfg.delChar = 27;
    cfg.displayMode = 1;
    cfg.orientation = 1;
    cfg.barcodeBaud = BARCODE_BAUD_DEFAULT;
}

void ConfigStore::load(AppConfig &cfg) {
    setDefaults(cfg);
    _prefs.getString("srv", cfg.serverIp).toCharArray(cfg.serverIp, sizeof(cfg.serverIp));
    _prefs.getString("term", cfg.terminalIp).toCharArray(cfg.terminalIp, sizeof(cfg.terminalIp));
    _prefs.getString("gw", cfg.gateway).toCharArray(cfg.gateway, sizeof(cfg.gateway));
    _prefs.getString("mask", cfg.netmask).toCharArray(cfg.netmask, sizeof(cfg.netmask));
    cfg.remotePort = _prefs.getUShort("port", cfg.remotePort);
    cfg.protocol = _prefs.getUChar("proto", cfg.protocol);
    _prefs.getString("ssid", cfg.wifiSsid).toCharArray(cfg.wifiSsid, sizeof(cfg.wifiSsid));
    _prefs.getString("wpass", cfg.wifiPassword).toCharArray(cfg.wifiPassword, sizeof(cfg.wifiPassword));
    cfg.f1Ascii = _prefs.getInt("f1", cfg.f1Ascii);
    cfg.f2Ascii = _prefs.getInt("f2", cfg.f2Ascii);
    cfg.f3Ascii = _prefs.getInt("f3", cfg.f3Ascii);
    cfg.f4Ascii = _prefs.getInt("f4", cfg.f4Ascii);
    cfg.dotAscii = _prefs.getInt("dot", cfg.dotAscii);
    cfg.commaAscii = _prefs.getInt("comma", cfg.commaAscii);
    cfg.delChar = _prefs.getInt("delch", cfg.delChar);
    cfg.displayMode = _prefs.getInt("mode", cfg.displayMode);
    cfg.orientation = _prefs.getInt("orient", cfg.orientation);
    cfg.barcodeBaud = normalizeBarcodeBaud(_prefs.getUInt("bbaud", cfg.barcodeBaud));
}

void ConfigStore::save(const AppConfig &cfg) {
    _prefs.putString("srv", cfg.serverIp);
    _prefs.putString("term", cfg.terminalIp);
    _prefs.putString("gw", cfg.gateway);
    _prefs.putString("mask", cfg.netmask);
    _prefs.putUInt("port", cfg.remotePort);
    _prefs.putUChar("proto", cfg.protocol);
    _prefs.putString("ssid", cfg.wifiSsid);
    _prefs.putString("wpass", cfg.wifiPassword);
    _prefs.putInt("f1", cfg.f1Ascii);
    _prefs.putInt("f2", cfg.f2Ascii);
    _prefs.putInt("f3", cfg.f3Ascii);
    _prefs.putInt("f4", cfg.f4Ascii);
    _prefs.putInt("dot", cfg.dotAscii);
    _prefs.putInt("comma", cfg.commaAscii);
    _prefs.putInt("delch", cfg.delChar);
    _prefs.putInt("mode", cfg.displayMode);
    _prefs.putInt("orient", cfg.orientation);
    _prefs.putUInt("bbaud", normalizeBarcodeBaud(cfg.barcodeBaud));
}
