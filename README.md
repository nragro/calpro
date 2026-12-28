# Cal Pro 🧮🌾

> **Calculate anything. Think in numbers. Solve the number.**
> Official open-source Android release by **NR Technology** & **Bengal Bytes**.

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.21-purple.svg)](https://kotlinlang.org)
[![Android](https://img.shields.io/badge/Android-API%2026%2B-green.svg)](https://developer.android.com)

---

## 📖 Overview

**Cal Pro** is a modern, offline-first Android calculator and daily math solution tool built with **Kotlin**, **Jetpack Compose**, **Material 3**, and **Room**. It bridges the gap between basic keypad calculators and complex spreadsheets by combining an exact Pratt-parsed decimal math engine with a problem-first **Solve Hub**, **Due & Money Tasks**, and a **Cal Pro Farm** agriculture suite.

---

## ✨ Features

### 1. 🧮 Core Calculator & Tape
* **Pratt-Parsed Math Engine:** Pure Kotlin engine with 34-digit precision (`BigDecimal`), exact rational fractions (`Rational`), and safety execution budgets.
* **Interactive Expression Cursor:** Tap anywhere on the expression display to position the cursor and edit numbers or operators without soft-keyboard overlays.
* **Units & Dimensional Analysis:** Converts Length, Mass, Volume, Area, Speed, Time, Temperature, and Data Size. Prevents mismatched additions (e.g. `5 kg + 3 m`).
* **Percent that behaves like a phone calculator:** `50%` = 0.5, `15% of 200` = 30, `200 * 10%` = 20, `200 + 10%` = 220, `200 − 10%` = 180 — while `10 % 3` and `10 mod 3` still give the remainder 1.
* **Real calculator notation:** scientific notation (`1.5e3`), fractional powers (`27 ^ (1/3)`), thousand separators (`1,000 + 2`), `π`, and functions `sin cos tan asin acos atan sqrt cbrt ln log log2 exp abs floor ceil round min max pow`.
* **Bangladesh land units built in:** `1 bigha in katha` = 20 katha, `1 decimal in sqft` = 435.6 sq ft, plus maund / seer / quintal weights.

### 2. 💡 Problem-First Solve Hub (13 Core Tools)
* 💰 **Money & Bills:** Split & Settle, Check a Bill, Real Cost, Offer Compare.
* 🛍️ **Shopping & Deals:** Which Pack is Cheaper?, Foreign Travel Price, Discount Stack.
* ⚡ **Utilities & Fuel:** Utility Meter, Trip Fuel Cost, Unit Converter (length, weight, volume, speed, time, data, temperature and **katha / bigha / decimal** land units with a Bangladesh land cheat sheet).
* 📅 **Dates & Math:** Working Days Counter (pick any two dates, US / UK / Bangladesh / weekends-only calendars, public holidays calculated for any year), Savings Goal, Percentage Truth.

### 3. 🌾 Cal Pro Farm (Agriculture Suite)
* 🌱 **Field Area:** GPS boundary walking or manual area calculation.
* 🌾 **Seed Rate:** Seeding density, TKW, germination %, purity % -> kg/ha & purchase total.
* 🧪 **Fertilizer Blend:** Nutrient needs (N, P, K), oxide conversions (P₂O₅, K₂O) & bag rounding.
* 🚜 **Spray Mix:** Rate per hectare scaled to tank size.
* 💧 **Irrigation Need:** Daily ET₀ (Hargreaves-Samani) & gross water volume (m³/ha).
* ☀️ **Growing Degree Days:** Daily thermal units with temperature clamping.
* 🛡️ **Safe Harvest Date:** Pre-harvest interval (PHI) safe dates.
* 📈 **Yield & Margin:** Maize yield, grain bin capacity & gross margin per ha.
* 📓 **Farm Logbook:** Dated operation record keeping per field.

### 4. 🎛️ Modern Material 3 UX
* Calculator-first layout with a live result preview, ANS / % / π / x² / convert quick keys, tabular figures, swipe-to-edit and tap-to-reuse tape rows.
* Solve Hub with search, category filter chips and an empty state that offers to clear filters.
* Every detail screen has a real Material back arrow with an accessibility label (no text arrows).
* Six themes (Graphite, Paper, Mint, Terminal, Midnight, Dynamic) with matching contrast.

### 5. 📋 Due & Money Tasks
* Tasks with amount, currency, due date, category badges, and pending money due totals.

### 6. 📱 Android Native Home Screen Widgets (Glance)
* **Last History Widget:** Displays recent calculations and latest result.
* **ToDo Tasks Widget:** Displays open due & money tasks with category icons and amounts.

---

## 🔒 Security & Privacy

* **100% Offline-First:** All calculations, farm data, and history stay on the device.
* **App Lock:** Biometric fingerprint authentication or 4-digit PIN lock overlay.
* **Secure Screen (`FLAG_SECURE`):** Prevents screenshots and recents previews.
* **Encrypted Backups:** AES-256-GCM encryption with PBKDF2 passphrase key derivation.

---

## 🛠️ Building & Running

### Requirements
* Android Studio Ladybug / Narwhal or newer.
* JDK 17.
* Android SDK 35 (minSdk 26).

### Gradle Commands
```bash
# Build debug APK
./gradlew app:assembleDebug

# Run unit tests
./gradlew app:testDebugUnitTest
```

---

## 📄 License

Licensed under the **Apache License, Version 2.0**. See [LICENSE](LICENSE) for details.

Copyright © 2026 **NR Technology** & **Bengal Bytes**.
