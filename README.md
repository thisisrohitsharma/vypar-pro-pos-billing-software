# VyaparPro — Open Source GST Billing, POS & Udhaar Khata Android App

**VyaparPro** is an open-source, offline-first Android application built with **Kotlin** and **Jetpack Compose** for Indian retail shops, Kirana stores, and small businesses. It provides GST billing, fast POS checkout, barcode scanning, dynamic UPI QR payments, dual Thermal & A4 invoice printing, inventory management, and Udhaar (Khata) ledger tracking.

## Features

- **Home Dashboard & Live Alerts**
  - Date-filtered KPIs (`Today`, `Yesterday`, `This Week`, `This Month`, `Custom Date`) for Total Sales, Market Udhaar, Cash + Online Balance, and Low Stock counts.
  - Notification Bell center with 1-tap `+ Restock` for low-stock products and 1-tap WhatsApp reminders for overdue Udhaar accounts.
  - Quick-Access App Module Grid for instant navigation across billing, customers, inventory, sales bills, Udhaar Khata, GST reports, and settings.
- **POS Billing & Live Barcode Scanner**
  - Searchable Customer Selector by name or 10-digit mobile number, 1-tap Walk-in Customer, and quick customer creation.
  - 3-Tab Item Picker: **Photo Grid** (POS touch mode), **Live Camera Barcode/QR Scanner** (CameraX + ZXing), and **+ Custom Item** open billing.
  - Offline synthesized POS tap and supermarket scanner beep sound effects (`AudioTrack`).
  - Automatic intra-state (`CGST + SGST`) vs inter-state (`IGST`) tax calculation, discounts, round-off, and 4-mode checkout (`Cash`, `UPI QR`, `Udhaar`, `Split`).
- **Dual Print Invoice System (Thermal 80mm & A4 GST)**
  - Dedicated full-page Invoice Detail screen with live switcher between **POS Thermal Machine Receipt (80mm)** and **A4 GST Tax Invoice** (with HSN summary, GST split, Indian Rupees amount-in-words, and dynamic UPI QR).
  - Native Android Print / Save PDF support and 1-tap WhatsApp invoice dispatch.
- **Inventory & Low-Stock Tracking**
  - Category filters, Low Stock filter, product photo picker, barcode auto-generation, stock adjustment, and automatic stock deduction on sales.
- **Udhaar (Khata) & GST Reports**
  - Party-wise debit/credit passbook, Jama payment recording, bulk WhatsApp Udhaar reminders, P&L, Day Book, GSTR-1, GSTR-3B, and Stock Valuation reports.
- **Offline Room Database**
  - All shop settings, products, parties, invoices, payments, and expenses are stored locally using Room SQLite.

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Persistence:** AndroidX Room + KSP
- **Camera & Barcodes:** CameraX + ZXing Core
- **Images:** Coil + Android Photo Picker
- **Networking (Optional WhatsApp Cloud API):** OkHttp + Moshi

## Getting Started

1. Clone the repository:
   ```bash
   git clone https://github.com/<your-username>/vyaparpro.git
   cd vyaparpro
   ```
2. Open the project in **Android Studio** (Ladybug or newer) with JDK 17+.
3. Build and run on an Android device or emulator:
   ```bash
   ./gradlew :app:assembleDebug
   ```
4. The debug APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.

## License

This project is open source and available under the [MIT License](LICENSE).
