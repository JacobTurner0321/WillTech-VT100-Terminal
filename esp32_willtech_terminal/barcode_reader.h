#pragma once

#include <HardwareSerial.h>
#include <functional>
#include "board_config.h"

class BarcodeReader {
public:
    using ScanCallback = std::function<void(const String &code)>;

    void begin(ScanCallback cb, uint32_t baud = BARCODE_BAUD_DEFAULT);
    void setBaudRate(uint32_t baud);
    uint32_t baudRate() const { return _baud; }
    void loop();

private:
    HardwareSerial _serial{1};
    ScanCallback _onScan;
    String _buffer;
    uint32_t _baud = BARCODE_BAUD_DEFAULT;

    void startUart(uint32_t baud);
};
