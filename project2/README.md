# Water Watch — SDG 6 (Project 2, TK2323 Mobile Programming)

- Student: **YU RUNHE (A206714)**
- Course: TK2323 Mobile Programming / Mobile Application Programming
- Project: **Project 2 — Advanced Data, APIs, & Sensor Integration**
- SDG: **SDG 6 — Clean Water and Sanitation** (continuation of Project 1)
- App package: `com.example.a206714_yurunhe_rimaniza_project2`

Water Watch lets a community member record a river water-quality reading, see what the level means,
and share it so everyone can see it. Project 2 upgrades the Project 1 app with **Room, Firebase Firestore,
Open-Meteo REST API and the GPS sensor**, adds **login/logout**, and refreshes the UI with a brighter
cyan + amber colour scheme.

---

## 1. Screens (8 screens, requirement: minimum 7)

| # | Screen | File | What the user sees |
|---|--------|------|--------------------|
| 1 | **Login / Register** | `ui/screens/LoginScreen.kt` | Email + password; toggle to create an account (Room `users` table) |
| 2 | **Home** | `ui/screens/HomeScreen.kt` | Greeting, live weather card (GPS → API), statistics, Add reading button, quick navigation, three-level legend |
| 3 | **New reading** | `ui/screens/InputScreen.kt` | Station name, score (text + slider), notes, live grade preview, **Use GPS**, live temperature/rain, **optional photo** |
| 4 | **Analysis** | `ui/screens/AnalysisScreen.kt` | Station chips, newest grade, comparison with the previous sample, points to the next level, the rule (80 / 50) |
| 5 | **Reading detail** | `ui/screens/DetailScreen.kt` | Full record with photo, note, GPS + weather, Share to community, Delete |
| 6 | **Summary** | `ui/screens/SummaryScreen.kt` | Total / stations / average, distribution bars, plain-text report, list of readings |
| 7 | **Community board** | `ui/screens/CommunityScreen.kt` | Live list of readings shared by **every** user (Firebase Firestore snapshot listener) |
| 8 | **Profile** | `ui/screens/ProfileScreen.kt` | Name, email, counts, app info, **Log out** |

Navigation: `MainActivity.kt` (`Routes` + `NavHost`), one `WaterViewModel` for the whole app.

## 2. The four required pillars

| Pillar | Implementation | Where |
|--------|----------------|-------|
| **Local persistence — Room** | `users` and `readings` tables, DAO, database; passwords stored as salted SHA-256 | `data/Entities.kt`, `data/Daos.kt`, `data/WaterDatabase.kt` |
| **Cloud — Firebase Firestore** | `community_readings` collection; real-time `addSnapshotListener`; "Share" writes a document | `data/CommunityRepository.kt` |
| **Internet — REST API** | Retrofit + Gson calls **Open-Meteo** (`https://api.open-meteo.com/v1/forecast`) for current temperature and rain; **no API key required** | `net/WeatherApi.kt`, `data/WaterRepository.kt` |
| **Sensor — GPS** | Platform `LocationManager` (no Play Services dependency); `ACCESS_FINE_LOCATION` requested at runtime | `util/LocationHelper.kt`, `HomeScreen.kt`, `InputScreen.kt` |

## 3. Run it

### Android Studio
1. Open the folder `WaterWatch2` in Android Studio.
2. Wait for Gradle sync.
3. Pick an emulator (API 26+) and press **Run**.

### Command line
```bash
cd WaterWatch2
./gradlew :app:assembleDebug          # Windows: gradlew.bat :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

> `local.properties` already points at the SDK (`C:\Users\Zodiark\AppData\Local\Android\Sdk`).
> Change it if you build on another machine.

## 4. Firebase setup (already configured)

This copy of Project 2 is connected to the Firebase project **WaterWatch A206714**
(`waterwatch-a206714`):

- `app/google-services.json` — the real Android configuration for
  `com.example.a206714_yurunhe_rimaniza_project2`.
- Firestore database `(default)` — created in **asia-southeast1 (Singapore)**.
- Security rules — published from `firestore.rules`: public read, validated create,
  no update/delete. Demo collection: `community_readings`.

To test the community board:
1. Run the app and log in.
2. Open a reading → **Share to the community board**.
3. Open **Community** — the new document in `community_readings` appears live.

If the project is ever moved to a different Firebase project, replace
`app/google-services.json` with the new Android app config and publish
`firestore.rules` again.

## 5. How to demo (VSR / Live Q&A)

Order of demonstration:
1. **Login** — register a new account, log in (Room `users`).
2. **Home** — greeting, stats, "Use GPS" → GPS sensor → Open-Meteo API (temperature + rain).
3. **New reading** — station, score slider (watch the grade preview change), notes, GPS, optional photo → Save.
4. **Analysis** — pick the station, see comparison with the previous sample and the rule 80/50.
5. **Detail** — open the reading: photo, GPS, weather; tap **Share to the community board**.
6. **Community board** — the shared reading appears (Firestore); add another reading → live update.
7. **Summary** — totals, distribution, report text.
8. **Profile → Log out** — returns to the login screen; log back in and the readings are still there (Room persistence).

Live-modification examples (Q&A):
- Change the thresholds: `model/Models.kt` → `Grade.of()` (e.g. 85 / 55).
- Change the collection name: `data/CommunityRepository.kt` → `COLLECTION`.
- Change the API query: `net/WeatherApi.kt` → `current` parameter (e.g. add `wind_speed_10m`).
- Change colour: `ui/theme/Color.kt` → `Cyan`, `Amber` values.

## 6. Project structure

```
WaterWatch2/
├─ settings.gradle.kts
├─ build.gradle.kts
├─ gradle/libs.versions.toml
├─ gradle.properties
├─ local.properties
└─ app/
   ├─ build.gradle.kts
   ├─ google-services.json          ← Firebase config (waterwatch-a206714)
   └─ src/main/
      ├─ AndroidManifest.xml
      ├─ res/…                      (strings, colours, theme, icons)
      └─ java/com/example/a206714_yurunhe_rimaniza_project2/
         ├─ WaterApp.kt             Application: database + repository
         ├─ MainActivity.kt         Routes + NavHost
         ├─ model/Models.kt         Grade enum, CommunityReading, WeatherUi
         ├─ data/                   Room entities, DAOs, DB, repositories
         ├─ net/WeatherApi.kt       Retrofit interface + client
         ├─ util/                   LocationHelper (GPS), PhotoStore
         └─ ui/                     WaterViewModel, Ui components, theme, 8 screens
```

## 7. Notes / limitations

- Accounts and readings are stored **on this device** (Room); Firestore only holds the shared
  community readings. There is no server-side user account database in this lab version.
- Firebase is configured for project `waterwatch-a206714`; the community board reads/writes
  `community_readings` in Firestore. Shared readings are public; accounts/readings stay local in Room.
- The app uses a single light colour scheme (bright cyan + amber) as requested by the lecturer's
  feedback: higher contrast colours and larger colour-coded cards.
- GPS requires location permission; on the emulator set a location via Extended Controls →
  Location, and enable GPS.

## 8. Improvements added (v1.1 — small, student-level)

| Change | Where |
|---|---|
| Deleting a reading also deletes its photo file (no orphan files); replacing/removing a photo in the form deletes the old copy | `WaterRepository.deleteReading`, `PhotoStore.delete`, `InputScreen` |
| Save button is disabled while saving, so a double tap cannot insert the same reading twice | `InputScreen` |
| Summary screen: filter chips All / GOOD / MODERATE / POOR | `SummaryScreen` |
| Community screen: search box (station or note) | `CommunityScreen` |
| Analysis screen: station chips scroll horizontally, so many stations do not overflow the row | `AnalysisScreen` |
| Profile: "Export my readings (JSON)" writes `files/exports/waterwatch_backup_*.json` and opens the system share sheet | `ProfileScreen`, `WaterViewModel.buildBackupJson()`, `res/xml/file_paths.xml` |
| Removed `fallbackToDestructiveMigration` — a future schema change must use a real Migration instead of silently wiping data | `WaterDatabase` |
| Firestore validation rules (create only, fields checked) | `firestore.rules` — paste into Firebase Console -> Firestore Database -> Rules -> Publish |
