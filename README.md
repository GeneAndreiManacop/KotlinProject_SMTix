# TicketEasy - Movie Ticket Reservation Simulation

TicketEasy is an Android application developed as a school project to simulate movie ticket reservations for Glorietta 4 cinemas. It demonstrates modern Android development practices using Kotlin, Jetpack Compose, and Material 3.

## Purpose & Disclaimer
**School Simulation**: This application is for educational purposes only. It does not process real payments, contact real cinemas, or provide live movie schedules. All data is simulated for classroom presentation.

## Core Features
- **Authentication**: User registration and login with persistent sessions.
- **Movie Catalog**: Browsing of currently screening and upcoming movies with metadata enriched via OMDb API.
- **Seat Selection**: Interactive 30-seat grid layout for specific movie schedules.
- **Reservation Summary**: Breakdown of selections before final confirmation.
- **Simulated Payment**: A mocked transaction flow supporting GCash, Maya, and Card payments.
- **Ticket History**: User-specific history of confirmed reservations.
- **In-App Notifications**: Real-time confirmation alerts and unread status tracking.
- **User Profile**: Persistent user settings, including Profile Editing and Dark Mode support.

## Required Technologies
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material 3 (Stable APIs)
- **Networking**: Volley for OMDb API integration
- **Persistence**: SQLite (via `SQLiteOpenHelper`) for structured data; `SharedPreferences` for session and theme settings.
- **Navigation**: Navigation Compose
- **Architecture**: MVVM with Repositories and Manual Dependency Injection.

## Setup Instructions
1.  **Clone the repository**.
2.  **OMDb API Key**: Create a `secrets.properties` file in the root directory and add:
    ```properties
    OMDB_API_KEY=YOUR_8_CHARACTER_KEY
    ```
    Alternatively, use the `secrets.properties.example` if provided.
3.  **Build and Run**: Open the project in Android Studio (Ladybug or newer) and run on an emulator with API level 24+.

## Local Data
- **Database**: `ticketeasy.db` (Version 4)
- **Isolation**: Each user's orders and notifications are private and persistent.
- **Schedules**: Glorietta 4 schedules are local simulations found in `LocalMovieDataSource.kt`.

## Application Flow
Login/Sign Up → Home → Movies/Search → Movie Details → Select Date & Showtime → Select Seats → Summary → Payment → Success → Ticket Details → Orders history.

## Known Limitations
- Movie posters and banners are local placeholders until final assets are fully integrated.
- QR codes on tickets are visual placeholders.
- No integration with real financial systems.
- Offline support relies on cached local data and fallback metadata.
