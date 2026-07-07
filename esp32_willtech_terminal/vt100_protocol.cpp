#include "vt100_protocol.h"

static const char *kVtCommands[] = {
    "\x1b[H",    // 0 cursor home
    "\x1b[J",    // 1 clear to EOS
    "\x1b[K",    // 2 clear to EOL
    "\x1b[A",    // 3 cursor up
    "\x1b[C",    // 4 cursor right (Android has typo using [J])
    "^H",        // 5 backspace
    "^J",        // 6 linefeed
    "\x1b[4i",   // 7
    "\x1b[5i",   // 8
    "\x1b[?24h", // 9
    "\x1b[?24l", // 10
    "\x1b[?24c", // 11
    "\x1b[?24r", // 12 position cursor ESC[row;colH
};

Vt100Protocol::Vt100Protocol(Callback cb) : _cb(cb), _protocol(0) {}

void Vt100Protocol::receiveMessage(const String &message) {
    if (_protocol == 1) {
        processStx(message);
    } else {
        processVt100(message);
    }
    _cb(VT_CMD_UPDATE, 0, "", 0, 0);
}

int Vt100Protocol::checkCommandStx(const String &cmd) const {
    const char stx = 2, etx = 3;
    String apaga = String(stx) + "L" + String(etx);
    String apaga2 = String(stx) + String((char)0) + "L" + String(etx);
    String prefixCursor = String(stx) + "C";
    String apagaChar = String(stx) + "D" + String((char)8) + String(etx);
    String enterCmd = String(stx) + "D" + String((char)13) + String(etx);

    if (cmd.equalsIgnoreCase(apaga) || cmd.equalsIgnoreCase(apaga2)) return 13;
    if (cmd.startsWith(prefixCursor)) return 14;
    if (cmd.startsWith(apagaChar)) return 17;
    if (cmd.startsWith(enterCmd)) return 8;
    if (cmd.startsWith(String(stx) + "D")) return 15;
    return 12;
}

void Vt100Protocol::processStx(const String &message) {
    int comm = checkCommandStx(message);
    if (comm == 13) {
        _cb(VT_CMD_CLEAR, 0, "", TerminalDisplay::CLEAR_TO_EOS, 0);
    } else if (comm == 14 && message.length() >= 5) {
        int ll = message.charAt(2) - '0';
        int cc = message.substring(3, 5).toInt();
        _cb(VT_CMD_POSITION, 0, "", cc, ll);
    } else if (comm == 8) {
        _cb(VT_CMD_WRITE, '\r', message, 0, 0);
    } else if (comm == 17) {
        _cb(VT_CMD_BACKSPACE, 0, "", 1, 0);
    } else if (message.length() > 0) {
        _cb(VT_CMD_WRITE, message.charAt(0), message, 0, 0);
    }
}

int Vt100Protocol::checkCommand(const String &command) const {
    for (int i = 0; i < 13; i++) {
        if (command.indexOf(kVtCommands[i]) >= 0) return i;
        if (command.indexOf(';') >= 0) return 12;
    }
    return -1;
}

void Vt100Protocol::processVt100(const String &message) {
    int len = message.length();
    for (int i = 0; i < len; i++) {
        char ch = message.charAt(i);
        if (ch == 8) {
            _cb(VT_CMD_BACKSPACE, 0, "", 1, 0);
        } else if (ch == 10) {
            _cb(VT_CMD_LINEFEED, 0, "", 0, 0);
        } else if (ch == 27) {
            String command = message.substring(i);
            int comm = checkCommand(command);
            if (comm == 0) {
                _cb(VT_CMD_POSITION, 0, "", 1, 1);
            } else if (comm == 1) {
                _cb(VT_CMD_CLEAR_PARTIAL, 0, "", TerminalDisplay::CLEAR_TO_EOS, 0);
            } else if (comm == 2) {
                _cb(VT_CMD_CLEAR_PARTIAL, 0, "", TerminalDisplay::CLEAR_TO_EOL, 0);
            } else if (comm == 3) {
                _cb(VT_CMD_POSITION_REL, 0, "", 0, -1);
            } else if (comm == 4) {
                _cb(VT_CMD_POSITION_REL, 0, "", 1, 0);
            } else if (comm == 5) {
                _cb(VT_CMD_BACKSPACE, 0, "", 1, 0);
            } else if (comm == 12 && command.length() >= 7) {
                int ll = command.substring(2, 4).toInt();
                int cc = command.substring(5, 7).toInt();
                _cb(VT_CMD_POSITION, 0, "", cc, ll);
                i += 6;
                continue;
            }
            if (comm >= 0 && comm != 12) {
                i += strlen(kVtCommands[comm]) - 1;
            }
        } else {
            _cb(VT_CMD_WRITE, ch, "", 0, 0);
        }
    }
}
