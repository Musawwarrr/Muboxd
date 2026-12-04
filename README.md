# Muboxd

A personal, offline-first Android tracker for the movies and TV shows you have watched.
No account, no backend, no telemetry. Everything lives in a local Room database and a
poster cache on the device.

## Stack

| Concern | Choice |
|---|---|
| Language / UI | Kotlin 2.1.21, Jetpack Compose (BOM 2025.06.01), Material 3 |
| Build | AGP 8.12.3, Gradle 8.13, JDK 17 target (built with Android Studio's JBR 21) |
| Storage | Room 2.7.2 over SQLite, KSP codegen |
| Networking | Retrofit 2.11 + OkHttp 4.12 + kotlinx.serialization |
| Images | Coil 3.2, 300 MB disk cache in `filesDir` (survives OS cache eviction) |
| Navigation | Navigation Compose 2.9 |
| DI | Manual `AppContainer`, no Hilt |

`minSdk 26`, `compileSdk`/`targetSdk 36`, package `com.musaw.muboxd`.

## Setup: TMDB credential

The app needs a TMDB API credential. Both credential styles work:

* **v4 Read Access Token** (recommended, the long `eyJ...` JWT) — sent as a bearer token.
* **v3 API key** (32 chars) — appended as `api_key`.

1. Sign in at <https://www.themoviedb.org>, then *Settings → API* and create a key.
2. Open `local.properties` in the project root and set:

   ```properties
   TMDB_TOKEN=eyJhbGciOi...
   ```

3. Rebuild and reinstall. The token is compiled into `BuildConfig`; it is never in source
   and `local.properties` is git-ignored.

Without a token the app still runs: the library works, and the search screen explains what
is missing.

## Build and run

```powershell
# debug APK -> app/build/outputs/apk/debug/app-debug.apk
.\gradlew.bat :app:assembleDebug

# install on a USB device with debugging enabled
adb install -r app\build\outputs\apk\debug\app-debug.apk

# unit tests
.\gradlew.bat :app:testDebugUnitTest
```

The R8-shrunk release APK is ~1.5 MB but unsigned; add a signing config in
`app/build.gradle.kts` if you want to install it directly.

## Screens

* **Movies** / **TV** — two-column scrollable poster grid, split by a `Watched | Watchlist`
  segmented control. Watched titles show their 1–10 rating in the top-right corner; TV
  posters carry a thin progress bar. The `Add` FAB opens search.
* **Search** — global TMDB search across movies and TV, debounced 350 ms, with `All /
  Movies / TV` filter chips. `+` saves to the watchlist, `✓` saves as already watched.
* **Detail** — backdrop, poster, status switch, rating chips, overview, remove action.
  Shows add episode progress and an accordion of seasons.
* **Report** — total watch time for movies and TV separately, counts, average rating,
  rating histogram, and an offline notes queue for titles you watched without a connection.

## Data model

```
media(id, tmdb_id, media_type, title, original_title, year, overview, poster_path,
      backdrop_path, runtime_minutes, genres, status, rating, added_at, total_episodes)
episodes(id, media_id -> media.id ON DELETE CASCADE, season_number, episode_number,
         name, overview, runtime_minutes, air_date, still_path, watched)
notes(id, title, rating, created_at)
```

No `seasons` table: season groups are derived from episodes, so there is one less thing to
keep in sync. Watched counts and watched minutes are computed by correlated subqueries in
`MediaDao.observeLibrary()`, so the grids and the report never need a second round trip.

Schema v2 added `notes`. `MIGRATION_1_2` is hand-written on purpose: the database is built
with destructive fallback, so a missing migration would drop the whole library on upgrade.

## Behaviour worth knowing

* **Metadata is cached, not refetched.** Adding a title stores everything the UI needs, so
  browsing, rating, and episode ticking work with no connection. Only search and the
  first episode sync need the network.
* **Episodes load lazily.** They are fetched when a show's detail screen is first opened
  (plus a manual refresh button), not when the show is added. Adding ten shows costs ten
  requests instead of a hundred.
* **Status is a single field.** A title is either `WATCHLIST` or `WATCHED`; marking watched
  moves it rather than duplicating it.
* **Completing every episode promotes a show to Watched** — one-way only, so un-ticking an
  episode never pushes it back into the watchlist.
* **TV watch time** is the sum of watched episode runtimes, falling back to TMDB's average
  episode runtime when an episode has none. Specials (season 0) are excluded.
* **Ratings** are integers 1–10, only meaningful on watched titles, and tapping the current
  value clears it.
* **Offline notes** are a queue, not part of the library: each note is a title plus an
  optional 1–10 rating, saved the moment you add it. Tapping a note opens Search with the
  title filled in and the rating shown underneath, so nothing is retyped. The note is not
  deleted automatically when you add the title, and its rating is not applied for you —
  check the title first, then rate it on the detail screen.
* **The half-written note is autosaved** to SharedPreferences (debounced 250 ms), so
  killing the app mid-sentence does not lose it. While the note input has focus the stats
  and histogram collapse, because the keyboard would otherwise squeeze the card to nothing.
* **Theme is fixed dark.** No dynamic colour, so the palette is identical on every device.

## Layout

```
app/src/main/java/com/musaw/muboxd/
  AppContainer.kt        manual DI: Room, OkHttp, Retrofit, repository
  MuboxdApp.kt           Application + Coil image loader / disk cache
  data/db/               entities, DAO, database
  data/remote/           TMDB DTOs, Retrofit interface, auth interceptor
  data/MediaRepository.kt  mapping, add/refresh/toggle logic, error translation
  data/NoteRepository.kt   offline notes queue
  data/NoteDraftStore.kt   autosaved in-progress note (SharedPreferences)
  model/                 UI models + ReportStats aggregation (unit tested)
  ui/library/            the two grid tabs
  ui/search/             search + debounced ViewModel
  ui/detail/             movie and show detail, shared parts
  ui/report/             stats screen
  ui/MuboxdRoot.kt       nav graph and bottom bar
```

## Verified on an emulator (API 36)

Launch, both grids, watched/watchlist switching, rating badges, poster loading from the
CDN, movie and show detail, episode toggling persisted to SQLite, season grouping,
report totals and histogram, and the 401 error path for a bad credential. The populated
screenshots were produced with seeded rows; the app itself never ships sample data.

The v1 → v2 migration was tested by seeding a v1 database, installing the new build over
it, and confirming `user_version = 2`, the `notes` table, and every existing row survived.
Offline notes were exercised end to end: add with a rating, process-kill and restore the
draft, tap through to a prefilled search, save the title, delete the note.

## Not included (deliberately)

Backup/export, sort and filter controls, rewatch counts, watch dates, widgets, and
in-library search. See the notes in the handover for what is worth adding next.
