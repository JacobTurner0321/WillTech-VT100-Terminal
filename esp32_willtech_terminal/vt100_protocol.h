#pragma once

#include "terminal_display.h"
#include <functional>

enum Vt100Cmd {
    VT_CMD_UPDATE = 0,
    VT_CMD_CLEAR,
    VT_CMD_CLEAR_PARTIAL,
    VT_CMD_POSITION,
    VT_CMD_POSITION_REL,
    VT_CMD_WRITE,
    VT_CMD_BACKSPACE,
    VT_CMD_LINEFEED
};

class Vt100Protocol {
public:
    using Callback = std::function<void(Vt100Cmd cmd, char ch, const String &text, int p1, int p2)>;

    explicit Vt100Protocol(Callback cb);

    void setProtocolMode(uint8_t mode) { _protocol = mode; }  // 0=VT100, 1=STX
    void receiveMessage(const String &message);

private:
    Callback _cb;
    uint8_t _protocol;

    int checkCommandStx(const String &cmd) const;
    int checkCommand(const String &cmd) const;
    void processVt100(const String &message);
    void processStx(const String &message);
};
