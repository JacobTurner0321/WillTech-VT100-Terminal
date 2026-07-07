#include <Arduino.h>
#include "network_manager.h"

void WillTechNetwork::begin(const AppConfig &cfg) {
    _cfg = cfg;
    _connected = false;
    _lastReconnect = 0;
    configureWifi();
    connectTcp();
}

bool WillTechNetwork::configureWifi() {
    WiFi.mode(WIFI_STA);
    WiFi.disconnect(true);
    delay(100);

    IPAddress ip, gw, mask, dns;
    ip.fromString(_cfg.terminalIp);
    gw.fromString(_cfg.gateway);
    mask.fromString(_cfg.netmask);
    dns.fromString(_cfg.gateway);
    if (!WiFi.config(ip, gw, mask, dns)) {
        Serial.println("[WiFi] Static IP config failed, using DHCP fallback");
    }

    WiFi.begin(_cfg.wifiSsid, _cfg.wifiPassword);
    uint32_t start = millis();
    while (WiFi.status() != WL_CONNECTED && millis() - start < 15000) {
        delay(250);
        Serial.print(".");
    }
    Serial.println();
    if (WiFi.status() == WL_CONNECTED) {
        Serial.printf("[WiFi] Connected %s\n", WiFi.localIP().toString().c_str());
        return true;
    }
    Serial.println("[WiFi] Connection failed");
    return false;
}

bool WillTechNetwork::connectTcp() {
    if (_client.connected()) {
        _connected = true;
        return true;
    }
    _client.stop();
  _connected = _client.connect(_cfg.serverIp, _cfg.remotePort, 5000);
    if (_connected) {
        Serial.printf("[TCP] Connected to %s:%u\n", _cfg.serverIp, _cfg.remotePort);
    } else {
        Serial.println("[TCP] Connection failed");
    }
    return _connected;
}

void WillTechNetwork::reconnect() {
    if (WiFi.status() != WL_CONNECTED) configureWifi();
    connectTcp();
}

void WillTechNetwork::loop() {
    if (!_client.connected()) {
        _connected = false;
        if (millis() - _lastReconnect > 3000) {
            _lastReconnect = millis();
            reconnect();
        }
        return;
    }
    _connected = true;
    while (_client.available()) {
        char c = (char)_client.read();
        _rxBuffer += c;
    }
    if (_rxBuffer.length() > 0 && _onData) {
        _onData(_rxBuffer);
        _rxBuffer = "";
    }
}

bool WillTechNetwork::write(const String &text) {
    if (!_connected) reconnect();
    if (!_connected) return false;
    size_t n = _client.print(text);
    return n == text.length();
}

bool WillTechNetwork::writeChar(char c) {
    return write(String(c));
}

void WillTechNetwork::writeBarcode(const String &code) {
    write(code);
    write(String('\r'));
}

String WillTechNetwork::statusText() const {
    if (_connected) {
        return String(_cfg.terminalIp) + ":" + String(_cfg.remotePort);
    }
  return String("Desconectado");
}
