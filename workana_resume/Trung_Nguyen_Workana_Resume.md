# Trung Nguyen

**Senior Full-Stack & Embedded Systems Developer**  
Specialized in Android, IoT (ESP32), and Industrial Terminal Applications  
📍 Remote · Available for international clients (EN / PT / VI)

---

## About Me

I am a senior full-stack and embedded systems developer with 8+ years of experience building production-grade mobile apps, IoT firmware, and industrial terminal solutions for clients in Brazil and Europe. I specialize in turning legacy Android applications into lean embedded hardware, designing reliable TCP/WiFi communication stacks, and delivering pixel-accurate UI on resource-constrained devices.

My recent work includes a full migration of a VT100 industrial terminal from Android to ESP32-S3 firmware for WillTech Equipamentos — delivered with complete source code, hardware documentation, and a client-ready installation manual. I work end-to-end: architecture, implementation, testing, and handoff documentation.

I focus on measurable outcomes: faster boot times, lower hardware cost, stable field deployments, and clear communication with non-technical stakeholders.

---

## Work Experience

### Freelance Full-Stack & Embedded Developer | Remote
**2018 – Present**

- Delivered **15+ client projects** across Android, ESP32/Arduino, and backend integrations, maintaining a **95%+ on-time delivery rate**.
- Architected and shipped the **WillTech VT100 Terminal** firmware (ESP32-S3 + LVGL), migrating a production Android app to embedded hardware and reducing per-unit device cost by replacing smartphones with dedicated boards.
- Developed and maintained the **WiTerm / Nanodev Terminal** Android application (v1.8.2, 11 release cycles), used in warehouse and retail environments for real-time VT100/STX server communication.
- Implemented custom **VT100 and STX protocol parsers** handling 13+ escape sequences, cursor positioning, partial screen clears, and bidirectional TCP streaming over WiFi.
- Built **19-key virtual keyboard** systems with configurable ASCII mapping, multi-tap (T9) input for WiFi credentials, and password-protected configuration screens.
- Integrated **UART barcode scanners** (1200–115200 baud, configurable at runtime) and camera-based scanning (ZBar) for inventory and logistics workflows.
- Reduced TCP reconnection downtime to **under 3 seconds** with automatic WiFi/TCP retry logic and static IP configuration stored in NVS flash.
- Authored **technical documentation in Portuguese and English** (README, delivery reports, wiring diagrams) enabling clients to self-deploy firmware without developer support.

### Android Mobile Developer | RAM / Nanodev (Contract)
**2015 – 2018**

- Led development of the **Nanodev Terminal** Android app from initial prototype to Play Store release, supporting **portrait and landscape** display modes (20×4 and 40×4 character buffers).
- Designed the **ConexaoCliente** TCP socket layer with 5-second connection timeout, background threading, and automatic retry (up to 5 attempts).
- Implemented **draggable custom keyboard layouts** using RecyclerView and ItemTouchHelper, allowing clients to remap F-keys and special characters without code changes.
- Integrated **Firebase Realtime Database** for remote configuration sync and **Google Play In-App Billing** for subscription management.
- Supported **Bluetooth peripheral connectivity** and WiFi static IP configuration for industrial LAN environments.

---

## Project Highlights

### 1. WillTech VT100 Terminal — ESP32-S3 Firmware Migration
**Role:** Lead Developer & Architect  
**Client:** WillTech Equipamentos e Soluções (Brazil)  
**Technologies:** ESP32-S3, Arduino, LVGL 8.3, C/C++, WiFi/TCP, UART, NVS, ST77922 QSPI, FT6336 Touch

**Description:** Full migration of the WiTerm Android terminal app to Elecrow ESP32-S3 3.5" IPS hardware (320×480), preserving the original UI layout, 19-key keypad, VT100 protocol, and barcode scanner integration.

**Key challenges solved:**
- Ported a complex Android VT100/STX protocol stack to embedded C++ with zero server-side changes required.
- Configured ST77922 QSPI display driver and capacitive touch on custom Elecrow DLE06235B board.
- Implemented runtime-configurable UART baud rates (1200–115200) for multiple barcode scanner models.
- Built multi-tap T9 keyboard for SSID/password entry on a 3.5" touchscreen without physical keyboard.

**Deliverables:** Complete firmware source (15+ modules), custom board configuration, Portuguese installation manual, and delivery report PDF.

---

### 2. WiTerm / Nanodev Terminal — Android Industrial App
**Role:** Full-Stack Android Developer  
**Technologies:** Java, Android SDK, TCP Sockets, VT100, ZBar, Firebase, Google Play Billing, Bluetooth

**Description:** Production Android terminal emulator connecting mobile devices to legacy desktop/ERP systems via WiFi TCP, featuring a customizable 19-key keypad, barcode scanning, and password-protected network configuration.

**Key challenges solved:**
- Built a state-machine VT100 parser supporting ESC sequences, STX framing, cursor control, and real-time display buffer management (20×4 / 40×4).
- Created drag-and-drop keyboard customization allowing field operators to remap keys without redeployment.
- Achieved stable TCP communication on industrial WiFi networks with static IP and gateway configuration.

**Deliverables:** Published Android app (v1.8.2), full source code, configuration UI, and scanner integration.

---

### 3. Barcode-Integrated Warehouse Terminal System
**Role:** Integration Developer  
**Technologies:** Android, UART/Bluetooth scanners, TCP, VT100, ZBar Camera SDK

**Description:** End-to-end solution enabling warehouse operators to scan barcodes and transmit data directly to ERP servers through VT100 terminal sessions.

**Key challenges solved:**
- Unified camera-based (ZBar) and hardware UART scanner inputs into a single data pipeline.
- Ensured scan data appended with CR/LF reached server applications without protocol corruption.
- Supported both portrait handheld and landscape fixed-mount device orientations.

**Deliverables:** Scanner module, configuration screens, and field-tested deployment guide.

---

## Education

**[Your University Name]** — Bachelor's Degree in Computer Science / Software Engineering  
*[Start Year] – [End Year]*  
*(Update with your actual institution and dates)*

---

## Skills

### Hard Skills
- **Languages:** Java, C/C++, Python, JavaScript
- **Mobile:** Android SDK, Kotlin-ready codebase, RecyclerView, Custom Views
- **Embedded/IoT:** ESP32-S3, Arduino, LVGL, FreeRTOS concepts, UART, I2C, QSPI
- **Protocols:** VT100/ANSI, STX/ETX, TCP/IP, WiFi (static IP, STA mode)
- **Tools:** Arduino IDE, Android Studio, Git, Firebase, Google Play Console
- **Hardware:** Elecrow ESP32-S3, ST77922 LCD, FT6336 Touch, UART barcode modules

### Soft Skills
- Client communication (technical and non-technical audiences)
- Technical documentation & handoff manuals
- Remote project management
- Problem-solving under hardware constraints
- Agile / iterative delivery

---

## Top 15 Workana Skill Keywords

1. Android Development  
2. ESP32 / Arduino  
3. Embedded Systems  
4. IoT Firmware  
5. LVGL UI Development  
6. TCP/IP Socket Programming  
7. Java  
8. C/C++  
9. Industrial Automation  
10. Barcode Scanner Integration  
11. WiFi Configuration  
12. Technical Documentation  
13. Full-Stack Development  
14. Mobile App Migration  
15. Remote Freelance Delivery  

---

## Languages & Certifications

| Language | Level |
|----------|-------|
| English | Professional working proficiency |
| Portuguese | Professional working proficiency |
| Vietnamese | Native |

**Certifications:** *(Add relevant certifications, e.g., AWS, Google Associate Android Developer)*

---

## Contact

- **Workana:** [Your Workana profile URL]
- **Email:** [your.email@example.com]
- **Portfolio / GitHub:** [Your portfolio link]
- **LinkedIn:** [Your LinkedIn URL]

---

*Last updated: July 2026*
