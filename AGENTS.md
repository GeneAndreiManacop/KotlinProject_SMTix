# TicketEasy Agent Instructions

## Project identity

- The application name is TicketEasy.
- Do not call the application SMTix or Project_SMTix.
- Use the package and application ID `com.ticketeasy.app`.
- 
- This is a school simulation of a movie-ticket reservation application for the seven cinemas at Glorietta 4.
- The application must remain understandable to amateur Kotlin students.

## Required technology

- Use Kotlin.
- Use Jetpack Compose and Material 3 for all new UI.
- Use a single `app` module and a single `MainActivity`.
- Use Navigation Compose for navigation.
- Place screen state and application logic in ViewModels.
- Use Volley for OMDb API requests because it follows Module 8.
- Use `SQLiteOpenHelper` for users, favorites, reservations, orders, and notifications.
- Use SharedPreferences only for login session, active user ID, and dark mode.
- Do not add Hilt, Dagger, Firebase, Room, or experimental APIs.
- Keep the implementation simple and modular.

## Design rules

- Primary red: `#C80F2E`
- Primary blue: `#0080D2`
- White: `#FFFFFF`
- Supporting colors: `#923A41`, `#13C7FD`, `#47728D`, and `#DAE1FC`
- Follow the approximate 60-30-10 color rule.
- Use one typography style for headings and another for body text.
- Use Material icons supplied by Android Studio.
- Do not download custom icon packs.
- Use reusable placeholders for the logo, hero banners, movie posters, payment icons, and QR ticket until final images are supplied.
- All main authenticated screens must use the same top bar and bottom navigation.

## Main navigation

The four bottom destinations are:

1. Home
2. Movies
3. Orders
4. Profile

Payment is part of the reservation process and is not a bottom-navigation destination.

## Reservation flow

Login or Sign Up
→ Home
→ Movies
→ Movie Details
→ Select date and showtime
→ Select seats
→ Reservation Summary
→ Simulated Payment
→ Payment Success
→ Ticket
→ Orders

## Data rules

- OMDb provides movie metadata only.
- Glorietta cinema numbers, schedules, prices, statuses, and seats are local simulation data.
- Never assume OMDb provides real Glorietta schedules.
- The app must show local sample data and image placeholders when OMDb is unavailable.
- Never put the real OMDb API key directly in Kotlin source files.
- Payment is simulated; no real financial transaction is allowed.
- A successful payment must save the reservation, generate a ticket ID, and create a local notification.

## Development rules

- Work on only the task requested in the current prompt.
- Inspect existing files before modifying them.
- Do not remove course materials or documentation.
- Do not rewrite unrelated working code.
- Keep functions short and names understandable.
- Comments should be brief and straightforward.
- Build the project after every task.
- Resolve compilation errors before declaring the task complete.
- At completion, list the files created or changed.

## Project references

@./docs/TicketEasy_Requirements.md
@./docs/Course_Implementation_Notes.md