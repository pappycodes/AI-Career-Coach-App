# Android app (Kotlin + Jetpack Compose)

The native client lives in this standalone Gradle project. The existing React
frontend and Node backend remain unchanged. No Gemini, JSearch, or M-Pesa
credentials belong in the Android app; all provider calls must go through the
backend gateway.

## Clean Architecture layout

```text
app/src/main/java/com/aicareercoach/android/
├── core/                 # Shared dispatchers, utilities, result types
├── data/
│   ├── local/
│   │   ├── dao/          # Room DAOs
│   │   ├── entity/       # Room persistence models
│   │   ├── Converters.kt
│   │   └── CareerCoachDatabase.kt
│   ├── remote/           # Retrofit DTOs and API services (next slice)
│   └── repository/       # Domain repository implementations (next slice)
├── di/                   # Hilt modules
├── domain/
│   ├── model/            # Framework-independent domain models
│   ├── repository/       # Repository contracts
│   └── usecase/          # Application use cases (next slice)
└── ui/
    ├── navigation/       # Navigation Compose routes (next slice)
    ├── feature/          # Feature screens and ViewModels (next slice)
    └── theme/            # Material 3 themes (next slice)
```

Room is the source of truth for cached and user-authored data. Remote
repositories should update Room after successful gateway responses, while
screens observe DAO-backed flows through domain repository interfaces.

## Local build

Open `android/` in Android Studio (or run Gradle there) with JDK 17 and Android
SDK Platform 35 installed. Room schema snapshots are exported to
`app/schemas/`; retain generated schema versions in source control and add
explicit migrations for future database version changes.

Database tables in version 1: `jobs`, `tailored_cvs`, `applications`,
`scam_checks`, and `credit_transactions`. Timestamps are epoch milliseconds;
credit amounts use minor currency units, and a transaction's signed
`creditsDelta` is the ledger source for the locally cached balance.
