# TicketEasy Module & Package Guide

This document explains the organization of the TicketEasy application.

## Package Structure (`com.ticketeasy.app`)

### `data`
- **`local`**: Contains `TicketEasyDatabaseHelper` (SQLite) and `PreferenceManager` (SharedPreferences).
- **`model`**: Data classes for `User`, `Movie`, `Showtime`, `Seat`, `TicketReservation`, and `AppNotification`.
- **`remote`**: `OmdbService` and Volley networking components.
- **`repository`**: Intermediate layer providing clean data access for ViewModels (`AuthRepository`, `MovieRepository`, `ReservationRepository`, etc.).

### `ui`
- **`components`**: Reusable UI elements like `TicketEasyTopBar`, `MovieCard`, and `AppImagePlaceholder`.
- **`screens`**: Individual screen implementations using Jetpack Compose.
- **`theme`**: Material 3 theme definitions, colors, and typography.
- **`viewmodel`**: Application logic and UI state management.

### `navigation`
- **`Screen.kt`**: Route definitions and argument helpers.
- **`TicketEasyNavHost.kt`**: The root navigation graph for the application.

### `util`
- **`Validator.kt`**: Shared logic for form and business rule validation.
- **`PasswordUtils.kt`**: Hashing and salting utilities for local security.

## Core Workflows

### 1. Authentication
Managed by `AuthViewModel`, which interacts with `AuthRepository`. Sessions are restored from `PreferenceManager` on launch.

### 2. Movie Enrichment
The `MovieRepository` combines local schedule data with descriptive metadata fetched from OMDb via `OmdbService`.

### 3. Reservation Transaction
Implemented atomically in `TicketEasyDatabaseHelper`. Confirmed seats, ticket creation, and notification insertion occur within a single SQLite transaction to ensure consistency.

### 4. User Data Isolation
All orders and notifications are queried using the active user ID, ensuring privacy between different registered accounts on the same device.
