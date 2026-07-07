@echo off
chcp 65001 >nul
echo Verificando arquivos do firmware WillTech v2.7.0...
echo.

set ERR=0
set "DIR=%~dp0"

for %%F in (
  esp32_willtech_terminal.ino
  board_config.h
  app_config.cpp
  app_config.h
  display_hal.cpp
  display_hal.h
  terminal_display.cpp
  terminal_display.h
  vt100_protocol.cpp
  vt100_protocol.h
  network_manager.cpp
  network_manager.h
  barcode_reader.cpp
  barcode_reader.h
  ui_terminal.cpp
  ui_terminal.h
  ui_config.cpp
  ui_config.h
  ui_multitap_keyboard.cpp
  ui_multitap_keyboard.h
  multitap_engine.cpp
  multitap_engine.h
  logo_willtech.h
  esp_panel_board_custom_conf.h
  esp_panel_drivers_conf.h
  lv_conf.h
  build_opt.h
  INSTALAR.txt
  LEIA-ME_PRIMEIRO.txt
) do (
  if not exist "%DIR%%%F" (
    echo [FALTA] %%F
    set ERR=1
  ) else (
    echo [OK]    %%F
  )
)

echo.
if %ERR%==0 (
  echo Todos os arquivos estao presentes. Pode compilar.
) else (
  echo ERRO: extraia o ZIP completo em C:\WillTech\esp32_willtech_terminal\
)
echo.
pause
