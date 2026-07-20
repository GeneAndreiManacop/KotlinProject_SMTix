# TicketEasy Test Plan

This document outlines the testing strategy for the TicketEasy application.

## 1. Unit Testing
Unit tests focus on isolated business logic and ViewModels using JUnit 4 and Mockito.

### Areas Covered:
- **Validation**: `ValidatorTest` verifies email, password, and mobile number rules.
- **Authentication**: `AuthViewModelTest` (to be added/updated) covers login, signup, and profile updates.
- **Movies & Filters**: `MoviesViewModelTest` verifies search logic and combined status/genre/cinema filtering.
- **Reservation**: `ReservationViewModelTest` checks seat selection limits, price calculations, and availability re-checks.
- **OMDb Service**: `OmdbServiceTest` verifies JSON parsing and fallback handling.

## 2. Instrumentation Testing
Instrumented tests run on an Android device/emulator to verify platform integration.

### Areas Covered:
- **Persistence**: `DatabaseMigrationTest` verifies SQLite schema upgrades (v1 → v4) and user data isolation.
- **UI Flow**: (Future) Espresso or Compose UI tests for the complete booking flow.

## 3. Manual Verification
Critical manual checks to be performed before every release:
1.  **Session Persistence**: Login, close app, reopen; confirm the session remains active.
2.  **Date/Time Support**: Verify selection on API 24 (compatibility check).
3.  **Conflict Handling**: Try to select the same seat from two different sessions (simulated).
4.  **Dark Mode**: Toggle switch and confirm immediate theme application.
5.  **Offline Behavior**: Disable Wi-Fi and confirm local movie data still appears.

## 4. Execution
To run all tests:
```bash
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
```
