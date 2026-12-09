# POS Voice Command & Report Android App

**A voice-powered Android application for accessing and managing POS sales reports using natural language.**

Turn your voice into actionable business insights. Simply speak a reporting request, and the application retrieves sales information from the Prime POS system, displays key business metrics, and reads the report aloud.

[![Android](https://img.shields.io/badge/Platform-Android-green?logo=android)](https://developer.android.com/)
[![Java](https://img.shields.io/badge/Language-Java-orange?logo=openjdk)](https://www.java.com/)
[![Minimum SDK](https://img.shields.io/badge/Min%20SDK-17-blue)](https://developer.android.com/)
[![Target SDK](https://img.shields.io/badge/Target%20SDK-35-brightgreen)](https://developer.android.com/)

---

## Overview

POS Voice Command & Report is an Android application designed to make business reporting faster and easier through voice interaction.

Instead of manually navigating a POS dashboard and selecting report filters, users can simply tap the microphone and ask questions such as:

- "Show today's sales report."
- "Show yesterday's sales and profit."
- "Show last 7 days sales."
- "Show last month's report."
- "Show sales for November 2026."
- "Show sales from 1 November to 30 November."

The application understands supported date-related commands, communicates with the Prime POS reporting API, and presents the results in an easy-to-understand dashboard.

## Key Features

### 1. Voice-Controlled Reporting
- Tap the microphone to activate speech recognition.
- Convert spoken requests into text.
- Automatically identify supported reporting periods.
- Process natural-language date requests.
- Fetch reports without manually entering API parameters.

### 2. Quick Report Filters

Access frequently used reports with one tap:

- Today's Sales
- Yesterday's Sales
- Last 7 Days
- Last Month
- Last Year
- Custom Date Selection

### 3. Custom Date Selection

Select a specific date or a custom date range using the Android Material Date Picker.

Supported options:
- Single-date report
- Date-range report
- Automatic date formatting for API requests.

### 4. Live POS Report Dashboard

Display important business metrics:

| Metric | Description |
|---|---|
| Total Sales | Net sales amount |
| Total Orders | Number of orders |
| Items Sold | Total quantity sold |
| Net Profit | Net profit amount |

Currency values are displayed in Bangladeshi Taka (৳).

### 5. Text-to-Speech Report

The application automatically reads the generated report aloud.

Example:

"Report for today: Total sales is 25,000 Taka across 15 orders with 32 sold items. Net profit is 5,000 Taka."

### 6. Natural Language Date Recognition

The application supports several date expressions, including:

- Today
- Yesterday
- This month
- Last month
- This week
- Last week
- This year
- Last year
- Last 7 days
- Last 30 days
- November
- November 2026
- 7 November 2026
- November 7, 2026
- 2026-11-07
- 1 November to 30 November

It also recognizes date ranges using `to`, `until`, and `through`.

### 7. Additional Features
- Voice command help guide.
- WhatsApp support shortcut.
- Live API connectivity.
- Automatic loading of today's report when the application starts.
- Loading and network error handling.
- Responsive Android interface.

## Screenshots

Add application screenshots to the repository and update the image paths below.

| Home Screen | Voice Reporting | Report Dashboard |
|---|---|---|
## Screenshots

<table>
  <tr>
    <td align="center">
      <img src="https://github.com/user-attachments/assets/2a733daf-3f4f-4b0c-b3d8-80935948aee5" width="85%" alt="Home Screen" />
      <br/>
      <b>Home Screen</b>
    </td>
    <td align="center">
      <img src="https://github.com/user-attachments/assets/7b1a52ea-6b34-41cd-8264-612724f90a7a" width="85%" alt="Voice Command" />
      <br/>
      <b>Voice Command</b>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="https://github.com/user-attachments/assets/a0560f42-fd3d-4065-a478-e02c22dab0a9" width="85%" alt="Report Dashboard" />
      <br/>
      <b>Report Dashboard</b>
    </td>
    <td align="center">
      <img src="https://github.com/user-attachments/assets/990a4639-32e7-439c-84b6-e733aaaceb71" width="85%" alt="Speech Recognition" />
      <br/>
      <b>Speech Recognition</b>
    </td>
  </tr>
</table>

## Technology Stack

| Technology | Purpose |
|---|---|
| Java | Application development |
| Android SDK | Android platform |
| XML | User interface layouts |
| Retrofit 2 | REST API communication |
| Gson | JSON response parsing |
| Android Speech Recognizer | Voice input |
| Android TextToSpeech | Spoken report output |
| Material Components | Date picker and dialogs |
| AndroidX AppCompat | Android compatibility |
| CardView | Report dashboard cards |
| Gradle Kotlin DSL | Build configuration |

## Project Configuration

| Configuration | Value |
|---|---|
| Application Name | POS Voice Command & Report |
| Package Name | `com.mniprince.voicereport` |
| Language | Java |
| Namespace | `com.mniprince.voicereport` |
| Minimum SDK | 17 |
| Target SDK | 35 |
| Compile SDK | 35 |
| Version Code | 1 |
| Version Name | 1.0 |
| Java Compatibility | Java 11 |
| Android Gradle Plugin | 8.13.2 |

## API Integration

The application connects to the Prime POS reporting backend.

**Base URL:**

`Use Yours`

**API Endpoint:**

`GET /api/reports/voice`

**Complete Endpoint:**

`https://yourdomain/api/reports/voice`

### Request Parameters

| Parameter | Description | Example |
|---|---|---|
| `period` | Reporting period | `today` |
| `from` | Starting date | `2026-11-01` |
| `to` | Ending date | `2026-11-30` |

The application sends the reporting period and date parameters through Retrofit.

### API Response Structure

The application expects a JSON response containing the following fields:

```json
{
  "status": true,
  "period": "daily",
  "from": "2026-11-01",
  "to": "2026-11-30",
  "summary": {
    "orders": 150,
    "qty": 250,
    "sales": 30000,
    "discount": 1000,
    "returns": 500,
    "net_sales": 28500,
    "profit": 8000,
    "net_profit": 7500
  }
}
```

The application uses the following response values:

- `summary.net_sales`
- `summary.orders`
- `summary.qty`
- `summary.net_profit`

**Note:** The example above illustrates the expected response structure, not live API data.

## Voice Command Processing

The application uses `ReportQueryParser.java` to interpret recognized speech.

The processing workflow:

1. User taps the microphone.
2. Android Speech Recognizer captures the voice request.
3. Recognized text is passed to the query parser.
4. The parser identifies the requested reporting period.
5. Date parameters are generated.
6. Retrofit sends the request to the POS API.
7. The application receives the JSON response.
8. Dashboard metrics are updated.
9. Text-to-Speech reads the report summary.

### Supported Reporting Categories

Currently implemented:
- Sales reports
- Profit reports

Not currently supported:
- Stock reports
- Inventory reports
- Product reports
- Customer reports
- Supplier reports
- Employee reports

Requests for unsupported categories receive an explanatory response.

## Installation & Setup

### Requirements

- Android Studio
- Android SDK 35
- Java 11 source compatibility
- Internet connection
- Android device or emulator
- Speech recognition service available on the device

### Clone Repository

```bash
git clone https://github.com/mniprince/Pos-Voice-Aomand-report-Android-App.git
```

### Open Project

1. Open Android Studio.
2. Select **Open**.
3. Choose the cloned project directory.
4. Allow Gradle synchronization to complete.
5. Connect an Android device or start an emulator.
6. Run the application.

### Build APK

Using Android Studio:

`Build → Build Bundle(s) / APK(s) → Build APK(s)`

Or using the Gradle command line:

```bash
./gradlew assembleDebug
```

The generated APK will be available at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## Required Android Permissions

The application requires the following permissions:

| Permission | Purpose |
|---|---|
| `INTERNET` | Connect to the POS reporting API |
| `RECORD_AUDIO` | Capture voice commands |

Speech recognition is handled through Android's speech recognition interface.

## Project Structure

```text
Pos-Voice-Aomand-report-Android-App/
│
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/mniprince/voicereport/
│   │       │   ├── MainActivity.java
│   │       │   ├── PosApiService.java
│   │       │   ├── ReportQueryParser.java
│   │       │   ├── VoiceReportResponse.java
│   │       │   │
│   │       │   └── ui/theme/
│   │       │       ├── Color.kt
│   │       │       ├── Theme.kt
│   │       │       └── Type.kt
│   │       │
│   │       ├── res/
│   │       │   ├── drawable/
│   │       │   ├── layout/
│   │       │   │   ├── activity_main.xml
│   │       │   │   └── dialog_date_range_bottom_sheet.xml
│   │       │   ├── mipmap/
│   │       │   └── values/
│   │       │
│   │       └── AndroidManifest.xml
│   │
│   ├── build.gradle.kts
│   └── proguard-rules.pro
│
├── gradle/
│   └── libs.versions.toml
│
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Dependencies

Main application dependencies:

```kotlin
implementation("androidx.appcompat:appcompat:1.6.1")

implementation("androidx.cardview:cardview:1.0.0")

implementation("com.google.android.material:material:1.11.0")

implementation("com.squareup.retrofit2:retrofit:2.11.0")

implementation("com.squareup.retrofit2:converter-gson:2.11.0")
```

## Privacy & Security

- The application requires microphone access for voice recognition.
- Internet access is required to retrieve POS reports.
- Report information is retrieved from the configured POS backend.
- No separate analytics or advertising SDK is included in the declared application dependencies.

Speech recognition availability and its handling of voice data depend on the Android speech recognition service in use.

**Deployment note:** The current Android manifest enables cleartext traffic and Android backup. Production deployments should review these settings and use appropriate backend authentication and transport security.

## Current Limitations

- Reporting is currently limited to sales and profit.
- Stock, inventory, customer, supplier, and employee reports are not implemented.
- Voice recognition depends on an available Android speech recognition service.
- API connectivity is required to retrieve reports.
- The application currently uses a predefined POS backend URL.

## Developer

**Monirul Islam Prince**

Full Stack Developer | Android Developer | Software Engineer

- Website: https://princefullstack.com
- GitHub: https://github.com/mniprince

## Support

For technical assistance or application-related queries, contact:

**WhatsApp:** https://wa.me/MonirulIslamPrince

## License

No explicit open-source license is currently specified in this repository. All rights reserved by the repository owner unless a license is added.

---

**POS Voice Command & Report — Making business reporting smarter, faster, and easier with voice.**
