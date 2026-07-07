@echo off
chcp 65001 >nul
echo ============================================
echo  WillTech - config placa Elecrow (v2.7)
echo ============================================
echo.

set "SRC_BOARD=%~dp0esp_panel_board_custom_conf.h"
set "SRC_DRV=%~dp0esp_panel_drivers_conf.h"

if not exist "%SRC_BOARD%" (
  echo ERRO: nao encontrei esp_panel_board_custom_conf.h nesta pasta.
  pause
  exit /b 1
)
if not exist "%SRC_DRV%" (
  echo ERRO: nao encontrei esp_panel_drivers_conf.h nesta pasta.
  pause
  exit /b 1
)

set "LIB1=%USERPROFILE%\Documents\Arduino\libraries\ESP32_Display_Panel"
set "LIB2=%USERPROFILE%\Documentos\Arduino\libraries\ESP32_Display_Panel"
set "LIB3=%USERPROFILE%\OneDrive\Documents\Arduino\libraries\ESP32_Display_Panel"
set "LIB4=%USERPROFILE%\OneDrive\Documentos\Arduino\libraries\ESP32_Display_Panel"

set "DEST="
if exist "%LIB1%" set "DEST=%LIB1%"
if exist "%LIB2%" set "DEST=%LIB2%"
if exist "%LIB3%" set "DEST=%LIB3%"
if exist "%LIB4%" set "DEST=%LIB4%"

if "%DEST%"=="" (
  echo ERRO: Biblioteca ESP32_Display_Panel nao encontrada.
  echo Instale pelo Gerenciador de Bibliotecas do Arduino.
  pause
  exit /b 1
)

copy /Y "%SRC_BOARD%" "%DEST%\esp_panel_board_custom_conf.h" >nul
if errorlevel 1 (
  echo ERRO ao copiar esp_panel_board_custom_conf.h
  pause
  exit /b 1
)

copy /Y "%SRC_DRV%" "%DEST%\esp_panel_drivers_conf.h" >nul
if errorlevel 1 (
  echo ERRO ao copiar esp_panel_drivers_conf.h
  pause
  exit /b 1
)

echo OK - arquivos copiados para:
echo   %DEST%\esp_panel_board_custom_conf.h
echo   %DEST%\esp_panel_drivers_conf.h
echo.
echo IMPORTANTE: execute este .bat sempre que atualizar o firmware.
echo Depois compile novamente no Arduino IDE.
echo.
pause
