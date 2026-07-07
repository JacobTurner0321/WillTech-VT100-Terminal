#!/usr/bin/env python3
"""Generate delivery / process report PDF for WillTech ESP32 project."""

from fpdf import FPDF
from datetime import date
import os

OUTPUT = os.path.join(os.path.dirname(__file__), "Relatorio_Entrega_WillTech_ESP32.pdf")


class ReportPDF(FPDF):
    def header(self):
        self.set_font("Helvetica", "B", 11)
        self.set_text_color(80, 80, 80)
        self.cell(0, 8, "WillTech - Migracao Terminal VT100 para ESP32-S3", align="C", new_x="LMARGIN", new_y="NEXT")
        self.ln(2)

    def footer(self):
        self.set_y(-15)
        self.set_font("Helvetica", "I", 8)
        self.set_text_color(120, 120, 120)
        self.cell(0, 10, f"Pagina {self.page_no()}/{{nb}}", align="C")

    def section_title(self, title):
        self.ln(4)
        self.set_font("Helvetica", "B", 13)
        self.set_text_color(230, 120, 30)
        self.cell(0, 9, title, new_x="LMARGIN", new_y="NEXT")
        self.set_draw_color(230, 120, 30)
        self.line(10, self.get_y(), 200, self.get_y())
        self.ln(4)

    def body_text(self, text):
        self.set_font("Helvetica", "", 10)
        self.set_text_color(30, 30, 30)
        self.multi_cell(0, 5.5, text)
        self.ln(2)

    def bullet(self, text):
        self.set_font("Helvetica", "", 10)
        self.set_text_color(30, 30, 30)
        x = self.get_x()
        self.cell(5, 5.5, "-")
        self.multi_cell(0, 5.5, text)
        self.set_x(x)


def build_pdf():
    pdf = ReportPDF()
    pdf.alias_nb_pages()
    pdf.set_auto_page_break(auto=True, margin=18)
    pdf.add_page()

    # Cover block
    pdf.set_font("Helvetica", "B", 20)
    pdf.set_text_color(30, 30, 30)
    pdf.ln(8)
    pdf.cell(0, 12, "RELATORIO DE ENTREGA", align="C", new_x="LMARGIN", new_y="NEXT")
    pdf.set_font("Helvetica", "", 14)
    pdf.set_text_color(230, 120, 30)
    pdf.cell(0, 10, "Firmware ESP32-S3 + Interface LVGL", align="C", new_x="LMARGIN", new_y="NEXT")
    pdf.ln(6)
    pdf.set_font("Helvetica", "", 11)
    pdf.set_text_color(60, 60, 60)
    pdf.cell(0, 7, "Projeto: Terminal Wibox VT100 (Android) -> Elecrow ESP32-S3 3.5\"", align="C", new_x="LMARGIN", new_y="NEXT")
    pdf.cell(0, 7, f"Data: {date.today().strftime('%d/%m/%Y')}", align="C", new_x="LMARGIN", new_y="NEXT")
    pdf.cell(0, 7, "Cliente: WillTech Equipamentos e Solucoes", align="C", new_x="LMARGIN", new_y="NEXT")
    pdf.cell(0, 7, "Desenvolvedor: Trung Nguyen", align="C", new_x="LMARGIN", new_y="NEXT")
    pdf.ln(10)

    pdf.section_title("1. Resumo executivo")
    pdf.body_text(
        "Este documento descreve a entrega do firmware para migracao do aplicativo Android "
        "Terminal Nanodev/WiTerm para a placa Elecrow ESP32-S3 com display IPS 3.5 polegadas "
        "(320x480). O codigo-fonte foi desenvolvido em Arduino IDE com biblioteca LVGL, "
        "replicando a interface, o teclado de 19 teclas, a comunicacao VT100 via WiFi/TCP "
        "e a integracao com leitor de codigo de barras UART TTL."
    )

    pdf.section_title("2. Escopo do projeto (conforme especificacao)")
    items_scope = [
        "Display terminal 20 colunas x 4 linhas (modo vertical do app original).",
        "Teclado virtual de 19 teclas com layout e cores equivalentes ao Android.",
        "Comunicacao ESC/VT100 com servidor remoto via WiFi (cliente TCP).",
        "Teclas enviando caracteres ASCII configuraveis (F1-F4, DEL, ENTER, etc.).",
        "Leitor de codigo de barras via UART TTL com baud configuravel de 1200 a 115200.",
        "Tela de configuracoes protegida por senha com IP, gateway, mascara, porta, SSID e protocolo.",
        "Logo WillTech na tela principal.",
        "Armazenamento de parametros em memoria NVS (flash).",
        "Manual de instalacao e gravacao do firmware (README.md).",
    ]
    for item in items_scope:
        pdf.bullet(item)

    pdf.section_title("3. Processo de desenvolvimento")
    pdf.body_text(
        "Etapa 1 - Analise do codigo Android (WiTermApp.zip): foram estudados os modulos "
        "ConexaoCliente.java (TCP/WiFi), Protocolo.java (VT100 e STX), Display.java (buffer "
        "20x4), DefaultKeyboard.java (mapeamento das 19 teclas) e ConfigurarActivity.java "
        "(parametros de rede)."
    )
    pdf.body_text(
        "Etapa 2 - Definicao de arquitetura embarcada: separacao em modulos display HAL "
        "(LVGL + ST77922 QSPI), UI (telas principal e configuracao), protocolo VT100, "
        "gerenciador de rede WiFi/TCP, leitor UART e persistencia NVS."
    )
    pdf.body_text(
        "Etapa 3 - Implementacao da interface LVGL: replicacao visual do app com cabecalho "
        "WillTech, area de terminal, botao SCAN, teclado 4x5 com tecla ENTER dupla altura "
        "e barra de status (IP:porta + versao 2.1)."
    )
    pdf.body_text(
        "Etapa 4 - Port do protocolo e comunicacao: parser VT100 com comandos ESC[H, ESC[J, "
        "ESC[K, posicionamento de cursor, backspace e modo STX alternativo; envio de teclas "
        "e codigos de barras ao servidor TCP na porta configurada."
    )
    pdf.body_text(
        "Etapa 5 - Documentacao: README em portugues com instrucoes de instalacao Arduino IDE, "
        "bibliotecas necessarias, configuracao da placa e esquema de ligacao do scanner."
    )

    pdf.section_title("4. Estrutura de arquivos entregues")
    files = [
        ("esp32_willtech_terminal.ino", "Programa principal Arduino"),
        ("terminal_display.cpp/h", "Emulador de display 20x4"),
        ("vt100_protocol.cpp/h", "Parser protocolo VT100/STX"),
        ("network_manager.cpp/h", "WiFi estatico + cliente TCP"),
        ("barcode_reader.cpp/h", "Leitor UART codigo de barras"),
        ("ui_terminal.cpp/h", "Interface LVGL - tela principal"),
        ("ui_config.cpp/h", "Interface LVGL - configuracoes"),
        ("display_hal.cpp/h", "Driver display/touch + LVGL"),
        ("app_config.cpp/h", "Configuracoes NVS"),
        ("esp_panel_board_custom_conf.h", "Pinos placa Elecrow DLE06235B"),
        ("board_config.h / lv_conf.h", "Constantes e configuracao LVGL"),
        ("README.md", "Manual de instalacao e uso"),
    ]
    pdf.set_font("Helvetica", "B", 9)
    pdf.set_fill_color(240, 240, 240)
    pdf.cell(75, 7, "Arquivo", border=1, fill=True)
    pdf.cell(115, 7, "Descricao", border=1, fill=True, new_x="LMARGIN", new_y="NEXT")
    pdf.set_font("Helvetica", "", 9)
    for fname, desc in files:
        pdf.cell(75, 6, fname, border=1)
        pdf.cell(115, 6, desc, border=1, new_x="LMARGIN", new_y="NEXT")

    pdf.ln(4)
    pdf.section_title("5. Configuracao padrao entregue")
    pdf.set_font("Helvetica", "", 10)
    defaults = [
        ("IP Servidor", "192.168.0.100"),
        ("IP Terminal", "192.168.0.35"),
        ("Gateway", "192.168.0.1"),
        ("Mascara", "255.255.255.0"),
        ("Porta remota", "1001"),
        ("Protocolo", "VT-100"),
        ("SSID WiFi", "Wterm"),
        ("Senha WiFi", "AAAFFF1234"),
        ("Senha configuracao", "123456 (long-press logo)"),
        ("Baud leitor UART", "9600 padrao (1200 a 115200 configuravel)"),
    ]
    for k, v in defaults:
        pdf.cell(55, 6, k + ":")
        pdf.cell(0, 6, v, new_x="LMARGIN", new_y="NEXT")

    pdf.section_title("6. Hardware suportado")
    pdf.body_text(
        "Placa: Elecrow ESP32-S3 3.5\" IPS 320x480 (modelo DLE06235B). "
        "Driver LCD: ST77922 via QSPI. Touch capacitivo I2C. "
        "Scanner: modulo GROW UART TTL (AliExpress ref. 4000868096089) - "
        "TX do scanner no GPIO45, RX no GPIO46. Baud configuravel 1200 a 115200 "
        "(padrao 9600). Botao fisico S1 da PCB do scanner aciona leitura automaticamente."
    )

    pdf.section_title("7. Instrucoes para o cliente gravar o firmware")
    steps = [
        "Instalar Arduino IDE 2.x e pacote esp32 (Espressif) versao 3.0 ou superior.",
        "Instalar bibliotecas: lvgl 8.3.x, ESP32_Display_Panel, ESP32_IO_Expander.",
        "Selecionar placa ESP32S3 Dev Module, PSRAM OPI, Flash 16MB, USB CDC Enabled.",
        "Abrir pasta esp32_willtech_terminal e compilar (Verificar).",
        "Conectar placa via USB-C, selecionar porta COM e carregar (Upload).",
        "Seguir README.md para configuracao de rede e teste com servidor VT100.",
    ]
    for i, s in enumerate(steps, 1):
        pdf.body_text(f"{i}. {s}")

    pdf.section_title("8. Status e proximos passos (homologacao)")
    pdf.body_text(
        "STATUS ATUAL: Codigo-fonte completo e documentado, pronto para compilacao e "
        "teste em hardware. A placa Elecrow ainda estava em transito no momento do "
        "desenvolvimento; a validacao final em hardware (display, touch, WiFi, TCP e "
        "scanner) deve ser realizada assim que a placa chegar."
    )
    pdf.body_text(
        "Homologacao recomendada pelo cliente:"
    )
    homolog = [
        "Compilar e gravar firmware conforme README.",
        "Configurar rede WiFi e IP estatico na tela de configuracoes.",
        "Conectar ao servidor VT100 na porta 1001 e validar teclas.",
        "Testar leitor de codigo de barras (botao S1 e envio ao servidor).",
        "Confirmar layout visual e logo WillTech na tela.",
    ]
    for h in homolog:
        pdf.bullet(h)

    pdf.section_title("9. Atualizacao v2.3 (multi-tap e senha)")
    pdf.body_text(
        "Versao 2.3 implementa teclado multi-tap (T9) nas configuracoes para entrada de "
        "SSID e senha WiFi, conforme layout WillTech (F1-F4, teclas com sublabels AB/CDE/etc.). "
        "Senha de acesso as configuracoes alterada para 123456. Teclas << (backspace), "
        "DEL (apaga tudo) e ENTER conforme especificacao."
    )

    pdf.section_title("10. Atualizacao v2.2 (baud leitor)")
    pdf.body_text(
        "Conforme solicitado, a velocidade UART do leitor de codigo de barras deixou de ser "
        "fixa em 9600 baud. Agora o campo 'Baud leitor' na tela de configuracoes permite "
        "definir qualquer valor entre 1200 e 115200 baud. O valor e salvo em NVS e a UART "
        "e reinicializada automaticamente ao salvar, permitindo compatibilidade com "
        "diferentes modelos de leitores sem recompilar o firmware."
    )

    pdf.section_title("11. Observacoes tecnicas")
    pdf.body_text(
        "O app Android original utiliza display 20x4 no modo vertical (nao 8x20). "
        "O firmware seguiu o comportamento real do codigo-fonte Android analisado. "
        "Ajustes finos de touch ou cores podem ser necessarios apos primeiro teste "
        "na placa fisica. A sub-tela 'Configurar Teclado' (mapeamento ASCII avancado) "
        "pode ser adicionada em iteracao futura se solicitada."
    )

    pdf.section_title("12. Conclusao")
    pdf.body_text(
        "O entregavel atende aos requisitos principais do projeto: migracao do terminal "
        "VT100 para ESP32-S3 com interface LVGL fiel ao app Android, comunicacao WiFi, "
        "teclado de 19 teclas, scanner UART e tela de configuracao. O pacote inclui "
        "codigo-fonte, configuracao de hardware e manual de instalacao para uso imediato "
        "assim que a placa estiver disponivel."
    )

    pdf.ln(8)
    pdf.set_font("Helvetica", "I", 9)
    pdf.set_text_color(100, 100, 100)
    pdf.cell(0, 6, "Documento gerado automaticamente como parte da entrega do projeto.", align="C")

    pdf.output(OUTPUT)
    return OUTPUT


if __name__ == "__main__":
    path = build_pdf()
    print(f"PDF gerado: {path}")
