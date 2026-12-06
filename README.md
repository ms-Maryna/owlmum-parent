# OwlMum Parent

Android companion app for **OwlMum** – a camera-free night monitor for children aged 3–10
(Raspberry Pi 5 + DHT22 temperature/humidity sensor, website owlmum.online).

Mobile Integration CA3 – DkIT, AY 2026/27, Semester 1 – Maryna Hordiienko

## What the app does
- **Home** – compact animated status mark and nursery conditions based on the latest received temperature,
  humidity and an animated chart of the night.
- **History** – history of nights as expandable cards; open a night to see every reading and add notes
  ("Woke up", "Bad dream" …). Tablets get a side-by-side list-detail layout.
- **Tips** – sleep tips with photos downloaded from the internet, filterable by category.
- **Settings** – child's name, comfort temperature range, °C/°F, night theme, and the URL of the OwlMum device feed.

## Tech / CodeLab topics
Jetpack Compose · Material 3 · LazyColumn / LazyVerticalGrid + Cards · Animation (infinite transition, animateColorAsState,
animateContentSize, AnimatedVisibility, Crossfade, Animatable chart, navigation transitions) · ViewModel + StateFlow + Repository ·
Navigation Compose with arguments · Retrofit + kotlinx.serialization · WindowSizeClass (NavigationBar / NavigationRail / list-detail) ·
Coil · Room (readings cache + notes) · DataStore Preferences · Logcat logging.

## Data
The app reads JSON from `mock-api/readings.json` and `mock-api/tips.json` in this repository (served by
raw.githubusercontent.com). This is the same format the OwlMum Raspberry Pi produces, so the feed URL can be changed
to the real device in Settings. Offline-first: network → Room cache → bundled sample data in `app/src/main/assets`.

Feed format:
```json
{ "deviceId": "owlmum-pi5-01", "room": "Kids' bedroom", "sensor": "DHT22",
  "readings": [ { "id": 1, "timestamp": "2026-11-29T20:00:00", "temperatureC": 19.4, "humidity": 51.2 } ] }
```

## Run
Open in Android Studio → Sync Gradle → Run on an emulator or phone (min SDK 26).

## Design update
Sage Material 3 palette, compact status card, clear data-source labels and full reading date. The original sensor scope (temperature and humidity), notes, tips, navigation and persistence are retained. The demo URL is not a live device.

## First run
Open the folder containing `settings.gradle.kts` in Android Studio. Use the Gradle wrapper, JDK 17 or compatible bundled JDK, and Android SDK 35. Internet is required for initial dependency sync. Bundled JSON supports the offline fallback. This redesign has not been compiled or run in an Android emulator in the editing environment.
