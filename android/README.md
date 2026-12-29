# Android app (Kotlin + Jetpack Compose)

The native client lives in this standalone Gradle project. The existing React
frontend is unchanged; the Node backend now includes authenticated AI/payment
gateway route scaffolding. No Gemini, JSearch, or M-Pesa credentials belong in
the Android app.

## Clean Architecture layout

```text
app/src/main/java/com/aicareercoach/android/
├── core/                 # Shared dispatchers, salary calculation and reminders
├── data/
│   ├── local/
│   │   ├── dao/          # Room DAOs
│   │   ├── entity/       # Room persistence models
│   │   ├── Converters.kt
│   │   ├── SecureVaultStore.kt
│   │   └── CareerCoachDatabase.kt
│   ├── remote/           # Remote gateway client (not connected in this build)
│   └── repository/       # Offline repository implementations
├── di/                   # Hilt modules
├── domain/
│   ├── model/            # Framework-independent domain models
│   ├── repository/       # Repository contracts
│   └── usecase/          # Application use cases
└── ui/
    ├── feature/          # Navigation host, feature screens and ViewModels
    └── theme/            # Material 3 themes
```

Room is the source of truth for cached and user-authored data. Remote
repositories should update Room after successful gateway responses, while
screens observe DAO-backed flows through domain repository interfaces.

## Local build

Open `android/` in Android Studio (or run Gradle there) with JDK 17 and Android
SDK Platform 35 installed. Room schema snapshots are exported to
`app/schemas/`; retain generated schema versions in source control and add
explicit migrations for future database version changes.

Room tables include `jobs`, `tailored_cvs`, `applications`, `scam_checks`,
`credit_transactions`, `interview_sessions`, `portfolio_case_studies`,
`salary_snapshots`, and encrypted `vault_documents`. Migration 1-to-2 preserves
existing rows. Timestamps are epoch milliseconds; currency amounts use minor
units.

See [the API contract, prompt schemas and v1 roadmap](docs/Backend-API-and-MVP.md).
The Android UI provides offline capture and local utilities. Live AI, job
search and M-Pesa actions remain gated; the PDF CV exporter and authenticated
Android-to-gateway hookup are not included yet.
