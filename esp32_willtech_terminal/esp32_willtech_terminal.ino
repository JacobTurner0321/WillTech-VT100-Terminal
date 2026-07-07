/**
 * WillTech VT100 Terminal - ESP32-S3 3.5" IPS  (Firmware 2.7.0)
 * Elecrow DLE06235B | LVGL UI | WiFi TCP | UART Barcode
 *
 * LEIA INSTALAR.txt antes de compilar.
 *
 * Required libraries (Arduino Library Manager):
 *   - lvgl (8.3.11 only — do NOT use 9.x)
 *   - ESP32_Display_Panel
 *   - ESP32_IO_Expander (dependency)
 *
 * Board: ESP32S3 Dev Module
 * PSRAM: OPI | Flash: 16MB | Partition: 16MB flash (3MB APP/9.9MB FATFS)
 * USB CDC On Boot: Enabled
 *
 * IMPORTANT: extract to a SHORT path, e.g. C:\WillTech\esp32_willtech_terminal\
 */
#define LV_CONF_INCLUDE_SIMPLE
#include <lvgl.h>
#include <Arduino.h>

#include "board_config.h"
#include "app_config.h"
#include "display_hal.h"
#include "terminal_display.h"
#include "vt100_protocol.h"
#include "network_manager.h"
#include "barcode_reader.h"
#include "ui_terminal.h"
#include "ui_config.h"

ConfigStore configStore;
TerminalDisplay terminal;
WillTechNetwork terminalNetwork;
BarcodeReader barcode;
Vt100Protocol *protocol = nullptr;
UiTerminal uiTerminal;
UiConfig uiConfig;

lv_obj_t *mainScreen = nullptr;

char mapKeyFromConfig(char key, const AppConfig &cfg) {
    if (key == (char)55) {
        // F keys resolved in UI labels A-D - values from config applied in main
        return key;
    }
    if (key == (char)27) return (char)cfg.delChar;
    if (key == (char)46) return (char)cfg.dotAscii;
    if (key == (char)44) return (char)cfg.commaAscii;
    return key;
}

void handleVt100(Vt100Cmd cmd, char ch, const String &text, int p1, int p2) {
    switch (cmd) {
        case VT_CMD_CLEAR:
            terminal.clear();
            break;
        case VT_CMD_CLEAR_PARTIAL:
            terminal.clearPartial(p1);
            break;
        case VT_CMD_POSITION:
            terminal.position(p2, p1);
            break;
        case VT_CMD_POSITION_REL:
            terminal.positionRelative(p1, p2);
            break;
        case VT_CMD_WRITE:
            if (text.length() > 0) terminal.writeString(text.c_str());
            else terminal.writeChar(ch);
            break;
        case VT_CMD_BACKSPACE:
            terminal.backspace(p1 > 0 ? p1 : 1);
            break;
        case VT_CMD_LINEFEED:
            terminal.writeChar('\n');
            break;
        case VT_CMD_UPDATE:
        default:
            break;
    }
}

void onKeyPressed(char key) {
    if (key == (char)8) {
        terminalNetwork.writeChar((char)8);
        terminal.backspace(1);
        return;
    }

    char mapped = key;
    if (key == (char)0x11) mapped = (char)g_config.f1Ascii;
    else if (key == (char)0x12) mapped = (char)g_config.f2Ascii;
    else if (key == (char)0x13) mapped = (char)g_config.f3Ascii;
    else if (key == (char)0x14) mapped = (char)g_config.f4Ascii;
    else mapped = mapKeyFromConfig(key, g_config);

    if (mapped == (char)g_config.delChar || mapped == (char)127) {
        terminal.clear();
        terminalNetwork.writeChar(mapped);
        return;
    }

    terminalNetwork.writeChar(mapped);
    if (mapped == '\r' || mapped == '\n') terminal.writeChar('\n');
    else terminal.writeChar(mapped);
}

void onConfigRequest() {
    UiConfig::showPasswordDialog(mainScreen, [](bool ok) {
        if (ok) {
            uiConfig.loadFromConfig(g_config);
            uiConfig.show();
        }
    });
}

void onConfigSaved(const AppConfig &cfg) {
    g_config = cfg;
    g_config.barcodeBaud = normalizeBarcodeBaud(g_config.barcodeBaud);
    configStore.save(g_config);
    protocol->setProtocolMode(g_config.protocol);
    terminalNetwork.begin(g_config);
    barcode.setBaudRate(g_config.barcodeBaud);
    uiTerminal.updateStatusBar(terminalNetwork.statusText(), String("Versao ") + FIRMWARE_VERSION);
}

void onBarcode(const String &code) {
    Serial.printf("[Barcode] %s\n", code.c_str());
    terminalNetwork.writeBarcode(code);
    terminal.writeString(code.c_str());
    terminal.writeChar('\n');
}

void setup() {
    Serial.begin(115200);
    delay(500);
    Serial.println("\n=== WillTech VT100 Terminal v" FIRMWARE_VERSION " ===");

    configStore.begin();
    configStore.load(g_config);

    bool displayOk = false;
    for (int attempt = 1; attempt <= 3; attempt++) {
        Serial.printf("[Display] Init attempt %d/3\n", attempt);
        if (displayHalInit()) {
            displayOk = true;
            break;
        }
        delay(500);
    }
    if (!displayOk) {
        Serial.println("FATAL: Display init failed after 3 attempts.");
        Serial.println("Check: instalar_placa.bat, esp_panel_drivers_conf.h, Serial log.");
    }

    if (displayHalLock()) {
        mainScreen = lv_obj_create(NULL);
        lv_scr_load(mainScreen);

        uiTerminal.create(mainScreen);
        uiTerminal.bindTerminal(&terminal);
        uiTerminal.setKeyCallback(onKeyPressed);
        uiTerminal.setConfigRequestCallback(onConfigRequest);

        uiConfig.create(mainScreen);
        uiConfig.setSaveCallback(onConfigSaved);
        uiConfig.setCloseCallback([]() {});

        uiTerminal.updateStatusBar(displayOk ? "Iniciando..." : "Erro display",
                                   String("Versao ") + FIRMWARE_VERSION);
        displayHalUnlock();
    }

    displayHalRefresh();

    protocol = new Vt100Protocol(handleVt100);
    protocol->setProtocolMode(g_config.protocol);

    terminalNetwork.setDataCallback([](const String &data) {
        if (protocol) protocol->receiveMessage(data);
    });

    barcode.begin(onBarcode, g_config.barcodeBaud);

    Serial.println("UI pronta. WiFi/TCP iniciam no loop (nao bloqueia a tela).");
}

static bool s_networkStarted = false;

void loop() {
    if (!s_networkStarted) {
        s_networkStarted = true;
        terminalNetwork.begin(g_config);
        if (displayHalLock()) {
            uiTerminal.updateStatusBar(terminalNetwork.statusText(), String("Versao ") + FIRMWARE_VERSION);
            displayHalUnlock();
        }
        displayHalRefresh();
        Serial.println("Sistema pronto.");
    }

    terminalNetwork.loop();
    barcode.loop();

    if (displayHalLock(0)) {
        uiConfig.tick();
        displayHalUnlock();
    }

    static uint32_t lastStatus = 0;
    if (millis() - lastStatus > 2000) {
        lastStatus = millis();
        if (displayHalLock(0)) {
            uiTerminal.updateStatusBar(terminalNetwork.statusText(), String("Versao ") + FIRMWARE_VERSION);
            displayHalUnlock();
        }
    }
    delay(5);
}
