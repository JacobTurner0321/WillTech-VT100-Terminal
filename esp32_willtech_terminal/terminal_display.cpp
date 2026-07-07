#include "terminal_display.h"

TerminalDisplay::TerminalDisplay() : _cursor(0), _row(0), _col(0) {
    clear();
}

void TerminalDisplay::clear() {
    memset(_buffer, ' ', sizeof(_buffer));
    _cursor = 0;
    _row = 0;
    _col = 0;
    notify();
}

int TerminalDisplay::indexFor(int row, int col) const {
    if (row < 0) row = 0;
    if (row >= ROWS) row = ROWS - 1;
    if (col < 0) col = 0;
    if (col >= COLS) col = COLS - 1;
    return row * COLS + col;
}

void TerminalDisplay::ensureCursor() {
    while (_cursor < 0) _cursor = 0;
    while (_cursor >= ROWS * COLS) _cursor = ROWS * COLS - 1;
    _row = _cursor / COLS;
    _col = _cursor % COLS;
}

void TerminalDisplay::notify() {
    if (_onUpdate) _onUpdate();
}

void TerminalDisplay::position(int row, int col) {
    // Android uses X=line(1-4), Y=column(1-20) in VT100 callback
    int r = row - 1;
    int c = col - 1;
    if (r < 0) r = 0;
    if (c < 0) c = 0;
    _cursor = indexFor(r, c);
    ensureCursor();
    notify();
}

void TerminalDisplay::positionRelative(int dx, int dy) {
    _col += dx;
    _row += dy;
    if (_col < 0) _col = 0;
    if (_col >= COLS) _col = COLS - 1;
    if (_row < 0) _row = 0;
    if (_row >= ROWS) _row = ROWS - 1;
    _cursor = indexFor(_row, _col);
    notify();
}

void TerminalDisplay::backspace(int count) {
    for (int i = 0; i < count && _cursor > 0; i++) {
        _cursor--;
        _buffer[_cursor] = ' ';
    }
    ensureCursor();
    notify();
}

void TerminalDisplay::writeChar(char c) {
    if (c == '\r') return;
    if (c == '\n') {
        _row++;
        if (_row >= ROWS) _row = ROWS - 1;
        _cursor = _row * COLS;
        _col = 0;
        notify();
        return;
    }
    if (_cursor >= ROWS * COLS) return;
    _buffer[_cursor++] = c;
    ensureCursor();
    notify();
}

void TerminalDisplay::writeString(const char *s) {
    if (!s) return;
    while (*s) writeChar(*s++);
}

void TerminalDisplay::clearPartial(int mode) {
    ensureCursor();
    if (mode == CLEAR_TO_EOL) {
        for (int i = _cursor; i < (_row + 1) * COLS && i < ROWS * COLS; i++) {
            _buffer[i] = ' ';
        }
    } else if (mode == CLEAR_TO_EOS) {
        for (int i = _cursor; i < ROWS * COLS; i++) {
            _buffer[i] = ' ';
        }
    }
    notify();
}

String TerminalDisplay::getScreenText() const {
    String out;
    for (int r = 0; r < ROWS; r++) {
        for (int c = 0; c < COLS; c++) {
            out += _buffer[r * COLS + c];
        }
        if (r < ROWS - 1) out += '\n';
    }
    return out;
}
