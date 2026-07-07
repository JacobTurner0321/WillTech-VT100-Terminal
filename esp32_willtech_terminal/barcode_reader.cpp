#include <Arduino.h>
#include "barcode_reader.h"
#include "app_config.h"

void BarcodeReader::startUart(uint32_t baud) {
    _baud = normalizeBarcodeBaud(baud);
    _serial.end();
    _serial.begin(_baud, SERIAL_8N1, BARCODE_UART_RX, BARCODE_UART_TX);
    _buffer = "";
    Serial.printf("[Barcode] UART1 RX=%d TX=%d @ %lu baud\n",
                  BARCODE_UART_RX, BARCODE_UART_TX, (unsigned long)_baud);
}

void BarcodeReader::begin(ScanCallback cb, uint32_t baud) {
    _onScan = cb;
    startUart(baud);
}

void BarcodeReader::setBaudRate(uint32_t baud) {
    uint32_t normalized = normalizeBarcodeBaud(baud);
    if (normalized == _baud) return;
    ScanCallback cb = _onScan;
    startUart(normalized);
    _onScan = cb;
}

void BarcodeReader::loop() {
    while (_serial.available()) {
        char c = (char)_serial.read();
        if (c == '\r' || c == '\n') {
            if (_buffer.length() > 0 && _onScan) {
                _onScan(_buffer);
                _buffer = "";
            }
        } else {
            _buffer += c;
            if (_buffer.length() > 128) _buffer = "";
        }
    }
}
