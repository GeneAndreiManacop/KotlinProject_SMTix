# TicketEasy Image Asset Manifest

This document tracks the final image assets integrated into the application.

## Raster Assets (`res/drawable-nodpi`)
Raster images are stored in `nodpi` to allow the application to handle scaling through Compose `ContentScale` without automatic platform resizing.

| Filename | Purpose | Description |
| :--- | :--- | :--- |
| `logo_ticketeasy_mark.png` | App Branding | Centered mark used in top bars and login. |
| `hero_home_promo_01.webp` | Home Screen | Hero banner for special promotions. |
| `hero_home_promo_02.webp` | Home Screen | Hero banner for coming soon movies. |
| `hero_home_promo_03.webp` | Home Screen | Hero banner for cinema amenities. |
| `poster_moana.webp` | Movie Card | Movie poster for "Moana". |
| `poster_toy_story_5.webp` | Movie Card | Movie poster for "Toy Story 5". |
| `poster_the_odyssey.webp` | Movie Card | Movie poster for "The Odyssey". |
| `poster_backrooms.webp` | Movie Card | Movie poster for "Backrooms". |

## Vector Assets (`res/drawable`)
Vector drawables used for standard iconography and the adaptive launcher icon.

- `ic_launcher_background.xml`
- `ic_launcher_foreground.xml`

## Placeholder Status
Whenever a resource ID is `null` or an OMDb URL fails, the application uses `AppImagePlaceholder` with one of the following types:
- `LOGO`
- `HERO`
- `POSTER`
- `PAYMENT`
- `QR_CODE`
