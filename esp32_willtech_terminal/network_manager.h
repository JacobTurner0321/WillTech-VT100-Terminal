#pragma once

#include <WiFi.h>
#include <functional>
#include "app_config.h"

// Renamed from NetworkManager — ESP32 Arduino core 3.x defines its own NetworkManager class.
class WillTechNetwork {
public:
    using DataCallback = std::function<void(const String &data)>;

    void begin(const AppConfig &cfg);
    void loop();
    bool isConnected() const { return _connected; }
    String statusText() const;

    bool write(const String &text);
    bool writeChar(char c);
    void writeBarcode(const String &code);

    void setDataCallback(DataCallback cb) { _onData = cb; }
    void reconnect();

private:
    WiFiClient _client;
    AppConfig _cfg;
    DataCallback _onData;
    bool _connected;
    uint32_t _lastReconnect;
    String _rxBuffer;

    bool connectTcp();
    bool configureWifi();
};
