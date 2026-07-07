# WillTech VT100 Terminal — Firmware ESP32-S3

Firmware Arduino para a placa **Elecrow ESP32-S3 3.5" IPS 320x480** (DLE06235B), migrando o aplicativo Android **WiTerm / Nanodev** para hardware embarcado com LVGL.

## Funcionalidades

- Display terminal **20 colunas × 4 linhas** em **modo vertical (retrato 320×480)** — igual ao app Android em portrait, não landscape
- Teclado virtual de **19 teclas** com cores e layout do app original
- Comunicação **VT100** (e modo STX) via **WiFi TCP** com servidor remoto
- Leitor de **código de barras UART TTL** (baud configurável 1200–115200, GPIO45/46)
- Tela de **configurações protegida por senha** com teclado **multi-tap** (T9) para SSID e senha WiFi
- Logo **WillTech** (imagem oficial) no cabeçalho
- Leitor de **código de barras UART TTL** com botão físico no scanner (sem botão SCAN na tela)
- Parâmetros salvos em **NVS** (memória flash)

## Hardware

| Item | Detalhe |
|------|---------|
| Placa | Elecrow 3.5" ESP32-S3 IPS 320×480 |
| Display | ST77922 QSPI |
| Touch | Capacitivo I2C (FT6336 compatível) |
| Scanner UART | TX→GPIO45, RX→GPIO46, GND, 5V |
| Baud scanner | **1200 a 115200** (padrão 9600, configurável na tela) |

### Ligação do leitor de código de barras

```
Scanner GND  → GND da placa
Scanner 5V   → 5V (ou fonte externa)
Scanner TX   → GPIO45 (RX do ESP32)
Scanner RX   → GPIO46 (TX do ESP32)
```

O botão físico **S1** na PCB do scanner dispara leitura automaticamente; o firmware recebe o código pela UART. Não há botão SCAN na interface — conforme solicitado.

### Velocidade UART do leitor (baud rate)

O baud rate do leitor é **configurável de 1200 a 115200** na tela de configurações (campo **Baud leitor**). O valor padrão é **9600** (compatível com o módulo GROW). Após alterar e tocar em **SALVAR**, a UART é reinicializada automaticamente com a nova velocidade — sem necessidade de recompilar o firmware.

Valores comuns: `1200`, `2400`, `4800`, `9600`, `19200`, `38400`, `57600`, `115200`.

## Instalação — Arduino IDE

### 1. Instalar Arduino IDE 2.x

Baixe em: https://www.arduino.cc/en/software

### 2. Instalar suporte ESP32

1. **Arquivo → Preferências → URLs adicionais:**
   ```
   https://espressif.github.io/arduino-esp32/package_esp32_index.json
   ```
2. **Ferramentas → Placa → Gerenciador de placas** → instale **esp32** (versão **3.0.x** ou superior)

### 3. Instalar bibliotecas

Via **Sketch → Incluir Biblioteca → Gerenciar Bibliotecas**:

| Biblioteca | Versão sugerida |
|------------|-----------------|
| lvgl | 8.3.11 |
| ESP32_Display_Panel | mais recente |
| ESP32_IO_Expander | mais recente |

Copie também `lv_conf.h` deste projeto para a pasta da biblioteca LVGL **ou** mantenha no sketch (já incluído).

### 4. Configurar a placa

| Parâmetro | Valor |
|-----------|-------|
| Placa | ESP32S3 Dev Module |
| USB CDC On Boot | Enabled |
| CPU Frequency | 240 MHz |
| Flash Size | 16MB |
| Partition Scheme | 16MB flash (3MB APP/9.9MB FATFS) |
| PSRAM | OPI PSRAM |
| Upload Speed | 921600 |

### 5. Abrir e compilar o firmware

1. Abra `esp32_willtech_terminal/esp32_willtech_terminal.ino`
2. Conecte a placa via **USB-C**
3. Selecione a porta COM correta
4. Clique em **Verificar** e depois **Carregar**

> **Nota:** O arquivo `esp_panel_board_custom_conf.h` na pasta do sketch configura o display ST77922 QSPI com os pinos da Elecrow. Se a biblioteca ESP32_Display_Panel pedir ativação de placa customizada, defina `ESP_PANEL_BOARD_DEFAULT_USE_CUSTOM` como `1`.

## Uso

### Tela principal

- **Teclado:** envia caracteres ASCII ao servidor via TCP (igual ao app Android)
- **Rodapé:** mostra IP:porta e versão do firmware

### Acessar configurações

1. **Pressione e segure** a área do logo WillTech por ~1,2 segundos
2. Digite a senha: `123456` (padrão) — use o teclado multi-tap na tela
3. Toque em **SSID** ou **Senha WiFi** para editar com multi-tap
4. Configure os demais campos (toque na linha para selecionar)

| Campo | Exemplo |
|-------|---------|
| IP Servidor | 192.168.0.100 |
| IP Terminal | 192.168.0.35 |
| IP Gateway | 192.168.0.1 |
| Máscara | 255.255.255.0 |
| Porta | 1001 |
| SSID | Wterm |
| Senha WiFi | AAAFFF1234 |
| Baud leitor | 9600 (ou 1200–115200) |
| Protocolo | VT-100 |

4. Toque em **SALVAR** — a placa reinicia WiFi, reconecta ao servidor e reaplica o baud do leitor

### Editar SSID e Senha WiFi (multi-tap)

1. Na tela de configurações, toque na linha **SSID** ou **Senha WiFi** (borda laranja)
2. O texto aparece na **caixa branca** abaixo com cursor `|`
3. Use o teclado inferior:
   - **SSID/Senha:** multi-tap — mesma tecla várias vezes alterna letras (ex.: tecla `8` → 8, U, V, **W**)
   - Aguarde ~0,8 s entre caracteres diferentes
   - Tecla `0` alterna espaço e símbolos (`@`, `-`, `_`, etc.) — útil em senhas
4. **ENTER** alterna entre SSID e Senha WiFi
5. **<<** apaga último caractere | **DEL** apaga tudo no campo
6. Toque **SALVAR** para gravar

**Exemplo SSID `Wterm`:** tecla `8`×4 (W) → pausa → `8`×1 (8) → `7`×2 (R) → ...

**Exemplo senha `AAAFFF1234`:** tecla `1`×2 (A) repetir, ou multi-tap conforme necessário; números com 1 toque cada.

| Tecla | Caracteres |
|-------|------------|
| 1 | 1 A B a b |
| 2 | 2 C D E c d e |
| 3 | 3 F G H f g h |
| 4 | 4 I J K i j k |
| 5 | 5 L M N l m n |
| 6 | 6 O P Q o p q |
| 7 | 7 R S T r s t |
| 8 | 8 U V W u v w |
| 9 | 9 X Y Z x y z |
| 0 | 0 espaço @ - _ ~ # $ % & * ! ? ( ) |
| . | . |
| , | , |
| << | Backspace (apaga último caractere) |
| DEL | Apaga tudo no campo ativo |
| ENTER | Confirma / alterna entre SSID e Senha |

### Mapeamento das 19 teclas (tela principal)

```
┌──────┬──────┬──────┬──────┐
│  F1  │  F2  │  F3  │  F4  │
├──────┼──────┼──────┼──────┤
│  RST │ UVW  │ XYZ  │  <<  │  → backspace (Chr 08)
│  7   │  8   │  9   │      │
├──────┼──────┼──────┼──────┤
│  IJK │ LMN  │ OPQ  │ DEL  │  → apaga tudo (Chr 27)
├──────┼──────┼──────┼──────┤
│  AB  │ CDE  │ FGH  │      │
│  1   │  2   │  3   │  E   │
├──────┼──────┼──────┤  N   │
│  .   │Simbols│  ,  │  T   │  → ENTER (Chr 13)
│      │  0   │      │  E   │
│      │      │      │  R   │
└──────┴──────┴──────┴──────┘
```

## Estrutura do projeto

```
esp32_willtech_terminal/
├── esp32_willtech_terminal.ino   # Programa principal
├── board_config.h                # Pinos e constantes
├── esp_panel_board_custom_conf.h # Config display Elecrow
├── lv_conf.h                     # Configuração LVGL
├── app_config.cpp/h              # NVS / parâmetros
├── terminal_display.cpp/h        # Buffer 20×4
├── vt100_protocol.cpp/h          # Parser VT100/STX
├── network_manager.cpp/h         # WiFi + TCP
├── barcode_reader.cpp/h          # UART scanner
├── display_hal.cpp/h             # LVGL + display/touch
├── ui_terminal.cpp/h             # Interface principal
├── ui_config.cpp/h               # Tela de configuração
└── assets/LOGO_WILLTECH.png     # Logo oficial WillTech
```

## Solução de problemas

| Problema | Solução |
|----------|---------|
| Tela branca | Verifique PSRAM OPI e `esp_panel_board_custom_conf.h` |
| WiFi não conecta | Confira SSID/senha nas configurações |
| TCP falha | Verifique IP do servidor e porta 1001 |
| Scanner sem dados | Confira fiação TX/RX cruzada e baud na config (1200–115200) |
| Touch impreciso | Recalibre offset no `display_hal.cpp` se necessário |

## Referências

- [Wiki Elecrow 3.5" ESP32-S3 IPS](https://www.elecrow.com/wiki/3.5_ESP32-S3_Display_with_320x480_Capacitive_IPS_Touch_Panel.html)
- Projeto Android original: `WiTermApp` (pasta `app/`)

## Versão

Firmware **2.6** — orientação vertical (320×480), layout conforme imagem de referência.
