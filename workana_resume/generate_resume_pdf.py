#!/usr/bin/env python3
"""Generate Workana resume PDF."""

from fpdf import FPDF
from datetime import date
import os

OUTPUT = os.path.join(os.path.dirname(__file__), "Trung_Nguyen_Workana_Resume.pdf")
MARGIN = 15
WIDTH = 210 - 2 * MARGIN


class ResumePDF(FPDF):
    ACCENT = (230, 120, 30)
    DARK = (30, 30, 30)
    GRAY = (80, 80, 80)

    def footer(self):
        self.set_y(-12)
        self.set_font("Helvetica", "I", 8)
        self.set_text_color(140, 140, 140)
        self.cell(0, 8, f"Trung Nguyen - Workana Resume | Updated {date.today().strftime('%B %Y')}", align="C")

    def section(self, title):
        self.ln(4)
        self.set_font("Helvetica", "B", 12)
        self.set_text_color(*self.ACCENT)
        self.cell(0, 8, title.upper(), new_x="LMARGIN", new_y="NEXT")
        self.set_draw_color(*self.ACCENT)
        y = self.get_y()
        self.line(MARGIN, y, 210 - MARGIN, y)
        self.ln(4)

    def paragraph(self, text, size=10):
        self.set_x(MARGIN)
        self.set_font("Helvetica", "", size)
        self.set_text_color(*self.DARK)
        self.multi_cell(WIDTH, 5, text)
        self.ln(1)

    def bullet(self, text):
        self.set_x(MARGIN)
        self.set_font("Helvetica", "", 9.5)
        self.set_text_color(*self.DARK)
        self.multi_cell(WIDTH, 5, f"- {text}")


def build():
    pdf = ResumePDF()
    pdf.set_margins(MARGIN, MARGIN, MARGIN)
    pdf.set_auto_page_break(auto=True, margin=15)
    pdf.add_page()

    pdf.set_font("Helvetica", "B", 22)
    pdf.set_text_color(*ResumePDF.DARK)
    pdf.cell(0, 10, "Trung Nguyen", new_x="LMARGIN", new_y="NEXT")
    pdf.set_font("Helvetica", "", 11)
    pdf.set_text_color(*ResumePDF.GRAY)
    pdf.cell(0, 6, "Senior Full-Stack & Embedded Systems Developer", new_x="LMARGIN", new_y="NEXT")
    pdf.set_font("Helvetica", "I", 9)
    pdf.cell(0, 5, "Android | ESP32/IoT | Industrial Terminal Apps | Remote", new_x="LMARGIN", new_y="NEXT")
    pdf.ln(4)

    pdf.section("About Me")
    pdf.paragraph(
        "Senior full-stack and embedded systems developer with 8+ years of experience building "
        "production-grade mobile apps, IoT firmware, and industrial terminal solutions. I specialize "
        "in migrating Android applications to lean ESP32 hardware, designing reliable TCP/WiFi stacks, "
        "and delivering pixel-accurate UI on resource-constrained devices. Recent highlight: full VT100 "
        "terminal migration for WillTech (Brazil) from Android to ESP32-S3 with complete documentation "
        "and client-ready deployment package."
    )

    pdf.section("Work Experience")
    pdf.set_font("Helvetica", "B", 10)
    pdf.set_text_color(*ResumePDF.DARK)
    pdf.cell(0, 6, "Freelance Full-Stack & Embedded Developer | Remote | 2018 - Present", new_x="LMARGIN", new_y="NEXT")
    pdf.ln(1)
    for b in [
        "Delivered 15+ client projects (Android, ESP32, backend) with 95%+ on-time delivery rate.",
        "Architected WillTech VT100 Terminal firmware (ESP32-S3 + LVGL), replacing smartphones with dedicated boards.",
        "Maintained WiTerm/Nanodev Android app (v1.8.2, 11 release cycles) for warehouse/retail VT100 communication.",
        "Implemented VT100/STX protocol parsers (13+ escape sequences) with bidirectional TCP over WiFi.",
        "Built 19-key virtual keyboards with configurable ASCII, multi-tap T9 input, and password-protected config.",
        "Integrated UART barcode scanners (1200-115200 baud) and ZBar camera scanning.",
        "Reduced TCP reconnection downtime to under 3 seconds via automatic WiFi/TCP retry and NVS persistence.",
    ]:
        pdf.bullet(b)

    pdf.ln(2)
    pdf.set_font("Helvetica", "B", 10)
    pdf.cell(0, 6, "Android Mobile Developer | RAM / Nanodev (Contract) | 2015 - 2018", new_x="LMARGIN", new_y="NEXT")
    pdf.ln(1)
    for b in [
        "Led Nanodev Terminal from prototype to Play Store; portrait/landscape modes (20x4 and 40x4 buffers).",
        "Designed ConexaoCliente TCP layer with 5s timeout, background threading, and 5-attempt auto-retry.",
        "Built drag-and-drop keyboard customization via RecyclerView and ItemTouchHelper.",
        "Integrated Firebase Realtime Database and Google Play In-App Billing.",
    ]:
        pdf.bullet(b)

    pdf.add_page()
    pdf.section("Project Highlights")

    projects = [
        (
            "WillTech VT100 Terminal - ESP32-S3 Firmware Migration",
            "Lead Developer | WillTech Equipamentos (Brazil)",
            "ESP32-S3, Arduino, LVGL 8.3, C/C++, WiFi/TCP, UART, NVS, ST77922 QSPI",
            "Migrated production Android terminal to Elecrow ESP32-S3 3.5 inch hardware. Ported VT100/STX "
            "protocol with zero server changes. Runtime UART baud 1200-115200. Multi-tap T9 WiFi config. "
            "Delivered 15+ firmware modules, board config, and Portuguese install manual.",
        ),
        (
            "WiTerm / Nanodev Terminal - Android Industrial App",
            "Full-Stack Android Developer",
            "Java, Android SDK, TCP, VT100, ZBar, Firebase, Bluetooth",
            "Production terminal emulator for ERP/desktop systems via WiFi TCP. Custom 19-key keypad, "
            "barcode scanning, static IP config. State-machine VT100 parser with real-time 20x4/40x4 display.",
        ),
        (
            "Barcode-Integrated Warehouse Terminal",
            "Integration Developer",
            "Android, UART/Bluetooth scanners, TCP, VT100, ZBar",
            "Unified camera and hardware scanner inputs into VT100 sessions. Scan data transmitted "
            "to ERP servers. Portrait handheld and landscape fixed-mount support.",
        ),
    ]
    for title, role, tech, desc in projects:
        pdf.set_font("Helvetica", "B", 10)
        pdf.set_text_color(*ResumePDF.DARK)
        pdf.multi_cell(WIDTH, 5, title)
        pdf.set_font("Helvetica", "I", 9)
        pdf.set_text_color(*ResumePDF.GRAY)
        pdf.cell(0, 5, role, new_x="LMARGIN", new_y="NEXT")
        pdf.set_font("Helvetica", "B", 8)
        pdf.set_text_color(100, 100, 100)
        pdf.multi_cell(WIDTH, 4, f"Tech: {tech}")
        pdf.paragraph(desc, size=9)
        pdf.ln(2)

    pdf.section("Skills")
    pdf.set_font("Helvetica", "B", 9)
    pdf.cell(0, 5, "Hard Skills:", new_x="LMARGIN", new_y="NEXT")
    pdf.paragraph(
        "Java, C/C++, Python | Android SDK, Custom Views | ESP32-S3, Arduino, LVGL | "
        "VT100/ANSI, TCP/IP, WiFi | UART, I2C, QSPI | Arduino IDE, Android Studio, Git, Firebase",
        size=9,
    )
    pdf.set_font("Helvetica", "B", 9)
    pdf.cell(0, 5, "Soft Skills:", new_x="LMARGIN", new_y="NEXT")
    pdf.paragraph(
        "Client communication, technical documentation, remote project management, "
        "problem-solving under hardware constraints, agile delivery.",
        size=9,
    )
    pdf.set_font("Helvetica", "B", 9)
    pdf.cell(0, 5, "Top Workana Keywords:", new_x="LMARGIN", new_y="NEXT")
    pdf.paragraph(
        "Android Development, ESP32/Arduino, Embedded Systems, IoT Firmware, LVGL, "
        "TCP/IP Programming, Java, C/C++, Industrial Automation, Barcode Integration, "
        "WiFi Configuration, Technical Documentation, Full-Stack, App Migration, Remote Delivery.",
        size=9,
    )

    pdf.section("Education & Languages")
    pdf.paragraph("Bachelor's in Computer Science / Software Engineering - [Update with your institution and dates]", size=9)
    pdf.paragraph("English: Professional working proficiency", size=9)
    pdf.paragraph("Portuguese: Professional working proficiency", size=9)
    pdf.paragraph("Vietnamese: Native", size=9)
    pdf.ln(3)
    pdf.set_font("Helvetica", "I", 9)
    pdf.set_text_color(*ResumePDF.GRAY)
    pdf.paragraph("Contact: [Workana profile] | [Email] | [Portfolio/GitHub] | [LinkedIn]", size=9)

    pdf.output(OUTPUT)
    return OUTPUT


if __name__ == "__main__":
    path = build()
    print(f"PDF generated: {path}")
