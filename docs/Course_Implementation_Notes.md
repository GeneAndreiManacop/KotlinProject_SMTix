# TicketEasy Course Implementation Notes

## 1. Purpose of this document

This document explains how concepts from the Kotlin modules and activities should be applied to TicketEasy.

The course materials include both traditional XML-based Android examples and newer Compose/API concepts. TicketEasy will preserve the course concepts while implementing its screens using Jetpack Compose, as required by the project guideline.

The goal is a simple, understandable implementation that the student developers can explain during presentation.

## 2. Relationship between course concepts and TicketEasy

| Course concept | TicketEasy application |
|---|---|
| Variables and data types | Form values, prices, seat counts, dates, and statuses |
| Conditions | Input validation, button enabling, seat availability |
| Loops and collections | Movie lists, seats, filters, orders, notifications |
| Functions | Validation, filtering, calculations, database operations |
| Classes and objects | Movie, User, Reservation, Seat, Notification |
| Android resources | Colors, strings, icons, fonts, and images |
| Activities and lifecycle | MainActivity and lifecycle-aware ViewModels |
| Intents and screen communication | Navigation Compose arguments and shared ViewModel state |
| Menus and navigation | TopAppBar, NavigationBar, filter sheet |
| RecyclerView | LazyColumn, LazyRow, and LazyVerticalGrid |
| Dialogs | Date, time, confirmation, and error dialogs |
| SharedPreferences | Session and dark-mode settings |
| SQLite | Users, favorites, reservations, and notifications |
| CRUD | Registration, profile editing, favorites, orders |
| JSON | Parsing OMDb responses |
| Volley | Asynchronous OMDb network calls |
| API errors | Loading, error, empty, and fallback states |

## 3. Kotlin fundamentals

### Variables and primitive values

TicketEasy will use:

- `String` for names, emails, titles, dates, times, ticket IDs, and seat labels.
- `Int` for user age, cinema number, and seat count.
- `Double` for ticket prices and totals.
- `Boolean` for login status, dark mode, favorite status, and notification-read state.
- `List` for movies, seats, reservations, filters, and notifications.
- `Set` where duplicate selected filters or seats must be prevented.

Prefer immutable `val` values. Use `var` only when a value must change.

### Conditional logic

Conditions are required for:

- Checking required inputs.
- Comparing passwords.
- Validating login credentials.
- Enabling and disabling buttons.
- Determining whether seats are available.
- Showing loading, success, empty, or error UI.
- Applying one or more filters.
- Checking whether a movie is already a favorite.
- Preventing duplicate email accounts.

### Loops and collections

Compose list components handle most visual iteration, but Kotlin collections remain important.

Examples include:

- `filter` for movie search and filters.
- `map` for converting database rows or API responses.
- `any` for checking whether a seat is already reserved.
- `find` for locating a movie or reservation.
- `sortedBy` or `sortedByDescending` for orders and notifications.
- `distinct` for avoiding duplicated categories.

Avoid unnecessarily complicated collection operations.

## 4. Classes and objects

Use Kotlin data classes for application data.

### User

Suggested properties:

- `id`
- `fullName`
- `age`
- `email`
- `mobileNumber`
- `password`
- `createdAt`

### Movie

Suggested properties:

- `movieKey`
- `imdbId`
- `title`
- `year`
- `rated`
- `runtime`
- `genres`
- `plot`
- `posterUrl`
- `localPosterResource`
- `status`
- `cinemaNumber`
- `showtimes`
- `ticketPrice`

The model combines OMDb information with local TicketEasy schedule information.

### Showtime

Suggested properties:

- `id`
- `movieKey`
- `cinemaNumber`
- `date`
- `time`
- `price`

### Seat

Suggested properties:

- `label`
- `row`
- `number`
- `state`

Example seat states:

- `AVAILABLE`
- `SELECTED`
- `UNAVAILABLE`

### Reservation

Suggested properties:

- `id`
- `ticketId`
- `userId`
- `movieKey`
- `movieTitle`
- `cinemaNumber`
- `showDate`
- `showTime`
- `selectedSeats`
- `pricePerSeat`
- `totalAmount`
- `paymentMethod`
- `status`
- `createdAt`

### AppNotification

Suggested properties:

- `id`
- `userId`
- `title`
- `message`
- `ticketId`
- `isRead`
- `createdAt`

Use enums or clearly defined constants for statuses and payment methods instead of repeated arbitrary strings where practical.

## 5. Android project structure

Use one Android application module named `app`.

Recommended package organization:

```text
com.ticketeasy.app/
├── MainActivity.kt
├── navigation/
├── data/
│   ├── model/
│   ├── local/
│   ├── remote/
│   └── repository/
├── ui/
│   ├── components/
│   ├── screens/
│   ├── theme/
│   └── viewmodel/
└── util/
```

### Responsibilities

`MainActivity`

- Starts the Compose interface.
- Applies the TicketEasy theme.
- Displays the root navigation host.
- Must not contain database, API, or reservation logic.

`navigation`

- Defines routes.
- Defines the navigation host.
- Controls top-level and child navigation.

`data/model`

- Contains data classes and enums.

`data/local`

- Contains SharedPreferences and SQLite helpers.

`data/remote`

- Contains Volley and OMDb request logic.

`data/repository`

- Provides simple interfaces between data sources and ViewModels.

`ui/components`

- Contains reusable top bars, bottom bars, movie cards, buttons, placeholders, filters, and seat components.

`ui/screens`

- Contains screen composables.

`ui/viewmodel`

- Contains UI state and event-handling logic.

`util`

- Contains validation, ticket ID generation, formatting, and other small helpers.

## 6. Jetpack Compose adaptation

Several course activities use XML views and `findViewById`. TicketEasy uses Compose equivalents.

| Traditional lesson | Compose equivalent |
|---|---|
| XML layout file | `@Composable` function |
| TextView | `Text` |
| EditText | `OutlinedTextField` |
| Button | `Button` |
| ImageView | `Image` or `Icon` |
| RecyclerView | `LazyColumn` or `LazyRow` |
| GridLayout | `LazyVerticalGrid` |
| BottomNavigationView | `NavigationBar` |
| Toolbar or ActionBar | `TopAppBar` |
| Visibility changes | Conditional composition |
| Adapter | List content lambda |
| `findViewById` | Composable parameters and state |
| Intent extras | Navigation arguments or shared state |

The concepts of reusable layouts, navigation, validation, and dynamic lists remain the same even though the syntax differs.

## 7. Navigation implementation

Use one `MainActivity` and Navigation Compose.

Suggested routes:

```text
login
signup
home
movies
movie/{movieKey}
reservation
reservationSummary
payment
paymentSuccess/{ticketId}
ticket/{ticketId}
orders
notifications
profile
profileEdit
favorites
```

Use navigation arguments only for small identifiers such as:

- Movie key
- User ID
- Reservation ID
- Ticket ID

Do not pass complete large objects through route strings.

The receiving screen should use the identifier to retrieve the required data from its ViewModel or repository.

### Back-stack rules

- Login must not remain underneath Home after successful login.
- Sign Up returns to Login when cancelled.
- Movie Details returns to the screen that opened it.
- Reservation returns to Movie Details.
- Payment returns to Reservation Summary before confirmation.
- Payment Success should not return to an unpaid Payment screen.
- Logout clears authenticated navigation and opens Login.

## 8. ViewModels and UI state

Each major feature should use a small ViewModel.

Suggested ViewModels:

- `AuthViewModel`
- `HomeViewModel`
- `MoviesViewModel`
- `MovieDetailsViewModel`
- `ReservationViewModel`
- `OrdersViewModel`
- `NotificationsViewModel`
- `ProfileViewModel`

Avoid creating a separate ViewModel for every minor reusable component.

A screen state should explicitly represent:

- Initial or idle
- Loading
- Success
- Empty
- Error

Example conceptual states:

```text
Loading
Content(data)
Empty(message)
Error(message, fallbackData)
```

The UI displays state. It should not directly perform SQL queries or Volley requests.

## 9. SharedPreferences implementation

The activities demonstrate using a preference manager instead of writing SharedPreferences logic in every Activity.

TicketEasy should create a `PreferenceManager` responsible for:

- Saving login status.
- Reading login status.
- Saving the active user ID.
- Reading the active user ID.
- Saving dark-mode preference.
- Reading dark-mode preference.
- Clearing the session during logout.

Suggested keys:

```text
is_logged_in
current_user_id
dark_mode
```

Do not store:

- Full reservation records
- Complete movie records
- Notifications
- Favorites
- Seat availability

Those values are structured data and belong in SQLite.

## 10. SQLiteOpenHelper implementation

Use a `TicketEasyDatabaseHelper` extending `SQLiteOpenHelper`.

The helper is responsible for:

- Creating tables.
- Upgrading the database schema.
- Inserting records.
- Reading records.
- Updating records.
- Deleting records.
- Converting Cursor rows into Kotlin models.

### Users table

Suggested columns:

```text
id INTEGER PRIMARY KEY AUTOINCREMENT
full_name TEXT NOT NULL
age INTEGER NOT NULL
email TEXT NOT NULL UNIQUE
mobile_number TEXT NOT NULL
password TEXT NOT NULL
created_at TEXT NOT NULL
```

Required operations:

- Insert user
- Find user by email
- Find user by ID
- Validate login
- Update profile
- Check whether email exists

### Favorites table

Suggested columns:

```text
id INTEGER PRIMARY KEY AUTOINCREMENT
user_id INTEGER NOT NULL
movie_key TEXT NOT NULL
movie_title TEXT NOT NULL
saved_at TEXT NOT NULL
UNIQUE(user_id, movie_key)
```

Required operations:

- Add favorite
- Remove favorite
- Check favorite
- Get favorites for user

### Reservations table

Suggested columns:

```text
id INTEGER PRIMARY KEY AUTOINCREMENT
ticket_id TEXT NOT NULL UNIQUE
user_id INTEGER NOT NULL
movie_key TEXT NOT NULL
movie_title TEXT NOT NULL
cinema_number INTEGER NOT NULL
show_date TEXT NOT NULL
show_time TEXT NOT NULL
selected_seats TEXT NOT NULL
price_per_seat REAL NOT NULL
total_amount REAL NOT NULL
payment_method TEXT NOT NULL
status TEXT NOT NULL
created_at TEXT NOT NULL
```

Selected seats may be stored as a simple comma-separated value for this classroom simulation:

```text
A1,A2,A3
```

Required operations:

- Insert confirmed reservation
- Get reservations for a user
- Get reservation by ticket ID
- Check reserved seats for a movie schedule
- Update reservation status if required

### Notifications table

Suggested columns:

```text
id INTEGER PRIMARY KEY AUTOINCREMENT
user_id INTEGER NOT NULL
title TEXT NOT NULL
message TEXT NOT NULL
ticket_id TEXT
is_read INTEGER NOT NULL DEFAULT 0
created_at TEXT NOT NULL
```

Required operations:

- Insert notification
- Get notifications for user
- Mark notification as read
- Delete notification if implemented

## 11. CRUD application

The SQLite activities teach Create, Read, Update, and Delete.

TicketEasy demonstrates CRUD through:

### Create

- Register user
- Add favorite
- Save reservation
- Add notification

### Read

- Load user profile
- Display favorite movies
- Display orders
- Display notifications
- Check reserved seats

### Update

- Edit profile
- Mark notification read
- Update reservation status if required

### Delete

- Remove favorite
- Optionally delete a notification
- Logout does not delete the user; it only clears the session

Reservation deletion is not required because confirmed ticket transactions should remain in Orders.

## 12. Volley and OMDb integration

Module 8 explains:

1. Creating a Volley request queue.
2. Creating a JSON request.
3. Adding success and error listeners.
4. Adding the request to the queue.
5. Reading JSON properties.
6. Updating the application after the response.

TicketEasy should implement these steps inside `OmdbService`, not inside a composable.

### Request structure

OMDb commonly accepts:

```text
https://www.omdbapi.com/?apikey=API_KEY&t=MOVIE_TITLE
```

The actual key must come from local configuration.

### Fields to parse

- `Title`
- `Year`
- `Rated`
- `Runtime`
- `Genre`
- `Plot`
- `Poster`
- `imdbID`
- `Response`
- `Error`

Every field should have a safe fallback.

Examples:

- Missing rating → `Not Rated`
- Missing runtime → `Runtime unavailable`
- Missing plot → `Movie description unavailable`
- `Poster = N/A` → use local poster placeholder

### Local and remote data combination

OMDb is responsible for descriptive movie metadata.

Local TicketEasy data is responsible for:

- Screening status
- Cinema number
- Date
- Showtime
- Ticket price
- Seat layout

The repository combines both sources into the movie displayed by the UI.

## 13. API-state handling

A network request must never freeze the interface.

Volley already performs requests asynchronously. The ViewModel should update the screen state when callbacks return.

Required cases:

### Loading

Show a progress indicator or placeholder cards.

### Success

Display the combined OMDb and local movie data.

### Movie not found

Display local movie data with a message that online details are unavailable.

### Network failure

Display local fallback content and a retry action.

### Missing API key

Display local content. Log or show an understandable development message without crashing.

### Missing poster

Display `AppImagePlaceholder` with the `POSTER` type.

## 14. Movie schedule simulation

Because OMDb does not supply Glorietta schedules, create a small local catalog.

Each local schedule entry contains:

- Search title used for OMDb
- Local movie key
- Status
- Cinema number
- Available dates
- Available times
- Ticket price

Start with a small number of movies. Do not attempt the complete final catalog before one movie works from API request through confirmed reservation.

Example conceptual entry:

```text
Movie key: toy_story_5
OMDb search title: Toy Story 5
Status: Coming Soon
Cinema: 3
Dates: 2026-07-20, 2026-07-21
Times: 13:00, 16:00, 19:00
Price: 350.00
```

## 15. Seat-selection logic

Generate a simple seat layout, such as:

```text
A1 A2 A3 A4 A5 A6
B1 B2 B3 B4 B5 B6
C1 C2 C3 C4 C5 C6
D1 D2 D3 D4 D5 D6
E1 E2 E3 E4 E5 E6
```

When the user opens Seat Selection:

1. Read the selected movie, cinema, date, and time.
2. Query reservations matching that schedule.
3. Collect their selected seat labels.
4. Mark those seats unavailable.
5. Allow the user to select available seats.
6. Recalculate the total after every selection.

Formula:

```text
total = selected seat count × price per seat
```

Before saving the final reservation, check availability again. This prevents a stale selection from accidentally duplicating an occupied seat.

## 16. Simulated payment logic

Payment must not contact an external payment API.

Process:

1. Display the reservation summary.
2. Allow exactly one payment method.
3. Enable Confirm only after a method is selected.
4. Recheck seat availability.
5. Generate a ticket ID.
6. Insert the confirmed reservation into SQLite.
7. Insert a confirmation notification.
8. Clear temporary reservation state.
9. Navigate to Payment Success.

If saving fails, do not show success. Display an error and allow the user to try again.

## 17. Ticket ID generation

Use a readable format, for example:

```text
TCKEY-YYYYMMDD-NNNN
```

Example:

```text
TCKEY-20260720-0001
```

Before using an ID, check that it does not already exist in SQLite.

The QR code may remain a placeholder for the final project unless a QR implementation is later approved.

## 18. Image and resource handling

### Placeholders

Create one reusable component:

```text
AppImagePlaceholder
```

Supported types:

- LOGO
- HERO
- POSTER
- PAYMENT
- QR_CODE

The placeholder component should accept:

- Type
- Modifier
- Accessibility description
- Optional label

### Future images

Store local images in:

```text
app/src/main/res/drawable-nodpi/
```

Use `painterResource` for local raster or vector resources.

Keep application colors in the Compose theme rather than hard-coding colors inside every screen.

Keep user-visible text in string resources where practical.

## 19. Input validation

Create simple reusable validation functions.

Suggested functions:

- Validate name
- Validate age
- Validate email
- Validate mobile number
- Validate password
- Validate password confirmation

Validation should occur before database operations.

Forms should show field-specific messages instead of only displaying a generic Toast.

The UI should also prevent submission while required fields are invalid.

## 20. Development phases

Implement TicketEasy incrementally.

### Phase 1: Foundation

- Rename application to TicketEasy
- Convert starter to Compose
- Add Material theme
- Add placeholder component
- Verify build

### Phase 2: Application shell

- Navigation routes
- Shared top bar
- Shared bottom navigation
- Empty Home, Movies, Orders, and Profile screens

### Phase 3: Authentication

- Users table
- Preference manager
- Sign Up
- Login
- Session restoration
- Logout

### Phase 4: Profile

- View profile
- Edit profile
- Dark-mode persistence

### Phase 5: Local movie UI

- Local movie data
- Home lists
- Movies grid
- Movie card
- Search and filters

### Phase 6: OMDb

- Volley dependency
- OMDb service
- JSON mapping
- Loading and error states
- Local fallback

### Phase 7: Favorites

- Favorites table
- Heart actions
- Favorite Movies screen

### Phase 8: Movie Details

- Metadata
- Date selector
- Showtime selector
- Continue validation

### Phase 9: Reservation

- Seat grid
- Availability query
- Selected-seat state
- Price calculation
- Reservation summary

### Phase 10: Payment and ticket

- Payment-method selection
- Simulated confirmation
- Reservation insertion
- Ticket generation
- Success and Ticket Details

### Phase 11: Orders and notifications

- Order history
- Notification list
- Read status
- Ticket navigation

### Phase 12: Finalization

- Replace placeholders
- Test dark mode
- Test offline behavior
- Test database persistence
- Test the complete flow
- Clean comments
- Prepare README
- Rehearse presentation

## 21. Testing guidance

### Foundation tests

- Project sync succeeds.
- Debug build succeeds.
- Application launches.
- TicketEasy name appears correctly.

### Authentication tests

- Empty fields fail.
- Invalid email fails.
- Password mismatch fails.
- Duplicate email fails.
- Correct account logs in.
- Incorrect password fails.
- Session remains after restart.
- Logout returns to Login.

### API tests

- Valid title returns metadata.
- Invalid title shows fallback.
- No network does not crash.
- Missing poster shows placeholder.
- Missing API key does not crash.

### Reservation tests

- Continue is disabled without a date and time.
- Unavailable seats cannot be selected.
- Total updates correctly.
- Payment requires a method.
- Success saves an order.
- Reserved seats remain unavailable after restart.
- The same seat remains available for a different schedule.

### Persistence tests

- Profile changes remain after restart.
- Favorites remain after restart.
- Orders remain after restart.
- Notifications remain after restart.
- Dark mode remains after restart.

## 22. Presentation guidance

During the project presentation, demonstrate:

1. Application launch.
2. Registration or login.
3. Restored login session.
4. Home and movie browsing.
5. A successful OMDb request.
6. Offline or error fallback.
7. Search and filtering.
8. Favorite saving.
9. Date and showtime selection.
10. Seat selection.
11. Simulated payment.
12. Generated ticket.
13. Order history.
14. Notification.
15. Profile editing.
16. Dark-mode persistence.
17. Data remaining after closing and reopening the app.

Team members should be able to explain:

- Why OMDb cannot provide cinema schedules.
- Why schedules are local simulation data.
- Why SharedPreferences is used for settings.
- Why SQLite is used for structured transactions.
- How Volley retrieves JSON.
- How Compose replaces the XML and RecyclerView examples.
- How an already-reserved seat is detected.

## 23. Code-quality restrictions

- Keep MainActivity small.
- Do not perform database work directly inside composables.
- Do not perform Volley requests directly inside composables.
- Avoid very large Kotlin files.
- Reuse common components.
- Use descriptive names.
- Keep comments brief.
- Remove unused imports.
- Do not suppress errors without understanding them.
- Do not continue to the next phase while the current phase fails to build.
- Commit each completed phase separately.