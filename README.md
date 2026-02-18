# RFL e-Service

An Android mobile application for RFL (Pran-RFL Group) service management. Built with Kotlin and Java, the app enables field technicians and service team members to manage service tickets, task assignments, warranty processing, and pickup operations.

## Features

- **Login & Authentication** – Secure user login for service technicians
- **Dashboard** – Overview of service activities and statistics
- **Task Management** – View, assign, and manage service tasks
- **Warranty Processing** – Handle warranty claims and status tracking
- **Pickup Management** – Manage product pickup operations
- **Barcode Scanner** – Scan product codes using ZXing integration
- **Bilingual Support** – English and Bangla language support

## Tech Stack

- **Language:** Kotlin, Java
- **Min SDK:** 21 (Android 5.0)
- **Target SDK:** 35
- **Architecture:** MVVM with ViewModels and Coroutines
- **Networking:** Retrofit + Gson
- **UI:** Material Design, Navigation Component, ViewBinding
- **Libraries:** Lottie, Shimmer, FlexboxLayout, ShowcaseView

## Project Structure

```
RELeService/
├── app/                    # Main application module
│   └── src/main/java/.../rele_service/
│       ├── common/         # Shared utilities and components
│       ├── dashboard/      # Dashboard feature
│       ├── login/          # Authentication
│       ├── pickup/         # Pickup management
│       ├── splash/         # Splash screen
│       ├── task/           # Task management (assigned, list)
│       └── warranty/       # Warranty processing
├── libservice/             # Service library module
│   └── src/main/java/.../libservice/
│       ├── apis/           # API service definitions
│       ├── models/         # Data models and responses
│       └── utils/          # Network client and constants
├── build.gradle            # Root build configuration
└── settings.gradle         # Project settings
```

## Getting Started

1. Clone the repository
2. Open in Android Studio
3. Sync Gradle dependencies
4. Build and run on device/emulator
