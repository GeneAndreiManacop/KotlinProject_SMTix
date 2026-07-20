# TicketEasy Requirements

## 1. Project overview

TicketEasy is a Kotlin Android application for reserving simulated movie tickets and cinema seats at Glorietta 4, Ayala Center, Makati City.

Glorietta 4 has seven cinemas located on the fourth level. TicketEasy will display a simulated collection of movies, cinema assignments, schedules, available seats, reservations, payments, tickets, orders, and notifications.

This is a school-project simulation. It must not process real payments, contact real cinemas, or claim that its schedules and seat availability are live.

## 2. Required project technologies

- Android Studio
- Kotlin
- Jetpack Compose
- Material 3
- One Android `app` module
- One `MainActivity`
- Navigation Compose
- ViewModels for screen state and application logic
- Volley for OMDb API integration
- SQLiteOpenHelper for structured local data
- SharedPreferences for login session and dark-mode settings
- Minimum SDK 24
- Stable Android and Jetpack APIs

Do not use:

- Firebase
- Hilt or Dagger
- Room
- Real payment gateways
- Experimental APIs
- Multiple application modules
- XML layouts for new screens
- Unnecessary third-party architecture libraries

## 3. Project priorities

The completed application must demonstrate:

1. A complete and connected transaction flow.
2. API integration using OMDb.
3. Local data persistence.
4. Consistent visual design.
5. Correct screen navigation.
6. Input validation.
7. Error handling and fallback content.
8. A build that runs without errors during presentation.

## 4. Application identity

- Application name: TicketEasy
- Package name: `com.ticketeasy.app`
- Target location: Glorietta 4, Ayala Center, Makati City
- Number of cinemas: Seven
- Application type: Movie-ticket reservation simulation

The application must not be displayed as SMTix or Project_SMTix.

## 5. Design system

### Main colors

- Primary red: `#C80F2E`
- Primary blue: `#0080D2`
- White: `#FFFFFF`

### Supporting colors

- Muted red: `#923A41`
- Bright blue: `#13C7FD`
- Slate blue: `#47728D`
- Pale blue: `#DAE1FC`

### Color distribution

Follow the approximate 60-30-10 rule:

- 60% white or neutral backgrounds
- 15% primary red
- 15% primary blue
- 10% supporting colors

### Typography

Use two consistent typography roles:

1. Heading typography for titles, page labels, section headings, and important values.
2. Body typography for descriptions, supporting text, form labels, and messages.

### Icons

- Use Android Studio or Material icons.
- Use one consistent icon style, preferably outlined icons.
- Every interactive icon must have an accessibility description.
- Do not download unrelated icon packs.
- GCash and Maya may temporarily use generic wallet or mobile-payment icons with visible text labels.

### Images

Until final images are provided, use reusable placeholders for:

- TicketEasy logo
- Login and signup hero image
- Home hero banners
- Movie posters
- Movie banners
- Payment-method images
- QR ticket

Future local images must be placed in:

`app/src/main/res/drawable-nodpi/`

Image filenames must contain only lowercase letters, numbers, and underscores.

Examples:

- `ticketeasy_logo.png`
- `glorietta_login_hero.jpg`
- `home_cinema_hero_01.jpg`
- `poster_moana.jpg`

## 6. Navigation structure

### Authentication routes

- Login
- Sign Up

### Main bottom-navigation destinations

1. Home
2. Movies
3. Orders
4. Profile

### Child destinations

- Notifications
- Movie Details
- Reservation and Seat Selection
- Reservation Summary
- Payment
- Payment Success
- Ticket Details
- Favorite Movies
- Edit Profile

Payment is a child destination in the reservation flow. It is not a bottom-navigation destination.

## 7. Complete user flow

### Authentication flow

App Launch  
→ Check saved login session  
→ Login or Home

A user without a saved session sees Login.

A user with a valid saved session proceeds to Home.

Login  
→ Successful validation  
→ Home

Login  
→ “Create Account”  
→ Sign Up  
→ Successful registration  
→ Home

Profile  
→ Logout  
→ Clear active session  
→ Login

### Reservation flow

Home or Movies  
→ Movie Details  
→ Select date  
→ Select showtime  
→ Continue  
→ Select seats  
→ Reservation Summary  
→ Checkout  
→ Select payment method  
→ Confirm simulated payment  
→ Payment Success  
→ Ticket Details  
→ Orders

A successful payment must:

1. Save the confirmed reservation.
2. Mark the selected seats as unavailable for the same schedule.
3. Generate a unique ticket ID.
4. Save a notification.
5. Display the new reservation in Orders.

## 8. Login screen

The Login screen must contain:

- Glorietta 4 hero-image placeholder
- TicketEasy logo placeholder
- Email input
- Password input
- Show or hide password icon
- Login button
- Link to Sign Up
- Validation messages

Validation requirements:

- Email cannot be empty.
- Email must have a valid format.
- Password cannot be empty.
- Login must fail clearly when the account does not exist or the password is incorrect.

## 9. Sign Up screen

The Sign Up screen must contain:

- Complete name
- Age
- Email
- Mobile number
- Password
- Confirm password
- Sign Up button
- Link back to Login

Validation requirements:

- All fields are required.
- Name must contain meaningful characters.
- Age must be numeric and within an acceptable range.
- Email must be valid and unique.
- Mobile number must contain a valid number of digits.
- Password must meet the project’s minimum length.
- Password and confirm password must match.

After successful registration:

1. Save the user locally.
2. Save the active session.
3. Navigate to Home.
4. Prevent returning to Sign Up with the Back button.

## 10. Shared application top bar

Authenticated screens must use a reusable TicketEasy top bar.

The top bar may display:

- Back arrow on child screens
- Centered TicketEasy logo or page title
- Notification icon on applicable screens
- Edit action on Profile

The same dimensions, colors, typography, and spacing must be used consistently.

## 11. Shared bottom navigation

The bottom navigation must display:

- Home icon and label
- Movies icon and label
- Orders icon and label
- Profile icon and label

The selected destination must be visually highlighted.

The bottom navigation must not appear on Login or Sign Up.

Child transaction screens may retain the authenticated application shell where practical, but their Back button must return to the correct previous step.

## 12. Home screen

The Home screen must contain:

1. Greeting using the active user’s name.
2. TicketEasy top bar.
3. Notification action.
4. Clickable hero-banner placeholder or simple carousel.
5. Currently Screening section.
6. Coming Soon section.
7. “View More” actions.

### Currently Screening

- Use a horizontal movie list.
- Display two or three partial cards when practical.
- “View More” navigates to Movies with the Now Showing filter selected.

### Coming Soon

- Use a two-column grid.
- Initially display up to eight movies.
- Selecting a movie opens Movie Details.

## 13. Reusable movie card

Every movie card must consistently contain:

- Poster or poster placeholder
- Movie title
- Genre or primary category
- Screening status
- Assigned cinema
- Favorite heart icon

Pressing the card opens Movie Details.

Pressing the heart saves or removes the movie from the active user’s favorites.

Supported example statuses:

- Now Showing
- Coming Soon
- Advance Booking
- Special Screening

## 14. Movies screen

The Movies screen must contain:

- Search input
- Filter action
- Movie list or grid
- Loading state
- Empty state
- API error or fallback state

Users must be able to search by movie title.

### Filters

Filters may be selected individually or together.

#### Status

- Now Showing
- Coming Soon
- Advance Booking
- Special Screening

#### Cinema

- Cinema 1
- Cinema 2
- Cinema 3
- Cinema 4
- Cinema 5
- Cinema 6
- Cinema 7

#### Genre examples

- Action
- Adventure
- Comedy
- Romance
- Horror
- Family
- Animation
- Thriller

#### Schedule

- Selected date
- Start time
- End time

The screen must provide:

- Apply Filters
- Clear Filters

Applying filters must visibly update the displayed movies.

## 15. Movie Details screen

The Movie Details screen must contain:

- Movie banner or placeholder
- Movie title
- Favorite icon
- Age rating
- Runtime
- Genre
- Plot summary
- Assigned cinema
- Horizontally scrollable date selector
- Available showtime choices
- Continue or Book button

Only one date may be selected at a time.

Only one showtime may be selected at a time.

The Continue button remains disabled until both a date and showtime are selected.

## 16. Reservation and Seat Selection screen

The Reservation screen must display:

- Selected movie
- Cinema number
- Selected date
- Selected time
- Screen indicator
- Seat legend
- Seat-selection grid
- Selected-seat count
- Running total
- Continue button

Seat states:

- Available
- Selected
- Unavailable

Unavailable seats cannot be selected.

Users may select more than one seat, subject to a reasonable project limit.

Seat availability must be based on reservations with the same:

- Movie
- Cinema
- Date
- Showtime
- Seat number

The Continue button remains disabled until at least one seat is selected.

## 17. Reservation Summary screen

The summary must display:

- Movie poster or placeholder
- Movie title
- Cinema number
- Date
- Showtime
- Selected seats
- Price per seat
- Number of seats
- Total amount
- Edit or Back option
- Checkout button

No reservation is marked confirmed before simulated payment succeeds.

## 18. Payment screen

The Payment screen must display:

- Reservation summary
- Total amount
- Payment-method choices
- Confirm Payment button

Payment methods:

- GCash
- Maya
- Debit or Credit Card

Only one method may be selected.

The Confirm Payment button remains disabled until a payment method is selected.

No account number, card number, OTP, or real payment credentials are required.

Pressing Confirm Payment simulates a successful transaction.

## 19. Payment Success and Ticket screens

Payment Success must display:

- Success message
- Generated ticket ID
- View Ticket action
- Go to Orders action

Ticket Details must display:

- TicketEasy branding
- QR-code placeholder
- Ticket ID
- Movie title
- Cinema
- Date
- Showtime
- Seats
- Payment method
- Total amount
- Reservation status

Ticket ID format example:

`TCKEY-20260720-0001`

The generated ID must be unique within the local database.

## 20. Orders screen

The Orders screen displays the active user’s transactions.

Each order card must show:

- Movie title
- Poster placeholder
- Ticket ID
- Cinema
- Schedule
- Seats
- Total
- Payment status
- Reservation status

Selecting an order opens Ticket Details.

Provide a clear empty state when the user has no orders.

## 21. Notifications screen

Notifications may include:

- Reservation confirmed
- Payment successful
- Ticket generated
- Upcoming movie reminder

Each notification must contain:

- Title
- Message
- Date or time
- Read or unread status
- Related ticket ID when applicable

Selecting a reservation notification may open its Ticket Details screen.

The application is only required to save and display local in-app notifications. A system notification is optional unless time permits.

## 22. Profile screen

The Profile screen must display:

- Complete name
- Age
- Email
- Mobile number
- Edit button
- Dark-mode control
- Favorite Movies action
- Logout action

Profile information is read-only by default.

Pressing Edit enables only the editable fields and displays a Save Changes button.

Email uniqueness must still be validated during editing.

## 23. Favorite Movies screen

Favorite Movies must display movies saved by the active user.

Users must be able to:

- Open Movie Details
- Remove a favorite
- See an empty state when nothing is saved

Favorites must remain saved after closing and reopening the application.

## 24. OMDb API requirements

Use the OMDb API to retrieve movie metadata such as:

- Title
- Year
- Rated
- Runtime
- Genre
- Plot
- Poster URL
- IMDb ID
- Response status

OMDb does not provide TicketEasy’s:

- Glorietta cinema assignments
- Local schedules
- Screening statuses
- Seat availability
- Prices

These values must come from local simulation data.

The application must handle:

- Loading
- Successful response
- Movie not found
- Missing fields or `N/A`
- Network failure
- Missing API key
- Offline operation

Local movie information and placeholders must remain usable when OMDb fails.

The real API key must not be written directly in Kotlin source files or committed publicly.

## 25. Local persistence requirements

### SharedPreferences

Store only lightweight settings:

- Logged-in state
- Current user ID
- Dark-mode preference

### SQLite

Store structured data:

- Users
- Favorites
- Reservations and orders
- Notifications

The application must demonstrate create, read, update, and delete operations where appropriate.

Persistent records must remain available after the app closes and reopens.

## 26. Error handling

The application must not crash when:

- The device is offline.
- OMDb returns an error.
- The poster value is `N/A`.
- The database is empty.
- A user enters invalid information.
- No filters match.
- No movie is selected.
- No date or showtime is selected.
- No seat is selected.
- No payment method is selected.
- The user presses Back during the reservation flow.

Errors must be shown using understandable field messages, Snackbar messages, or empty/error states.

## 27. Accessibility and usability

- Interactive controls must be large enough to press comfortably.
- Icons must have meaningful descriptions unless purely decorative.
- Text must remain readable against its background.
- Information must not rely on color alone.
- Forms must use appropriate keyboard types.
- Password inputs must hide their contents by default.
- Disabled buttons must appear visibly disabled.
- Loading operations must show progress.

## 28. Definition of project completion

TicketEasy is complete when:

- The project builds without compilation errors.
- The application launches on an API 24 or newer emulator.
- Registration and login work.
- Login and dark-mode state persist.
- The Home and Movies screens display movie data.
- At least one real OMDb request can be demonstrated.
- Local fallback data appears when the API is unavailable.
- Search and filters work.
- Favorites persist.
- Date, showtime, and seat selection work.
- Previously reserved seats cannot be selected for the same schedule.
- Simulated payment creates a confirmed reservation.
- A unique ticket is generated.
- Orders and notifications persist.
- Profile information can be viewed and updated.
- Placeholders can later be replaced without redesigning every screen.
- No real payment is performed.
- The application consistently identifies itself as TicketEasy.