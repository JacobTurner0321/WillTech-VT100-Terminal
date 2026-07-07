#pragma once

#include <Arduino.h>
#include <functional>

// Terminal buffer: 20 columns x 4 lines (vertical mode, matching Android Display.java)
class TerminalDisplay {
public:
    static const int COLS = 20;
    static const int ROWS = 4;

    static const int CLEAR_TO_EOL = 3;
    static const int CLEAR_TO_EOS = 4;

    TerminalDisplay();

    void clear();
    void clearPartial(int mode);
    void position(int row, int col);      // 1-based row/col from server
    void positionRelative(int dx, int dy);
    void backspace(int count = 1);
    void writeChar(char c);
    void writeString(const char *s);
    String getScreenText() const;
    int cursorIndex() const { return _cursor; }

    void setUpdateCallback(std::function<void()> cb) { _onUpdate = cb; }

private:
    char _buffer[ROWS * COLS];
    int _cursor;
    int _row;
    int _col;
    std::function<void()> _onUpdate;

    int indexFor(int row, int col) const;
    void ensureCursor();
    void notify();
};
