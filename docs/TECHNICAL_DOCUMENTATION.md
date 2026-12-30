# Technical Documentation

## Overview
- **Package / Application ID:** `com.blendfuel.app`
- **Version:** `2.0.0` (`versionCode = 2`)
- **Language:** Kotlin `1.9.24`
- **UI Toolkit:** Jetpack Compose (BOM `2024.09.00`) + Material 3
- **Build System:** Gradle `8.8` + Android Gradle Plugin `8.5.2`
- **SDK Targets:** `minSdk = 26`, `compileSdk = 35`, `targetSdk = 35`
- **JVM Target:** Java 17 (compiled with OpenJDK 21)

## Entry Point
- `app/src/main/java/com/blendfuel/app/MainActivity.kt` — edge-to-edge `ComponentActivity` hosting `ModalNavigationDrawer`, screen switching (`HOME`, `HISTORY`, `FINDER`, `PROFILE`), automatic boot price refresh, and floating Liquid Glass navigation pill.

## Android Permissions (`AndroidManifest.xml`)
- `INTERNET` — fetch fuel prices, map tiles, Overpass fuel stations, and Nominatim geocoding.
- `ACCESS_NETWORK_STATE` — required by `osmdroid`.
- `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` — optional runtime GPS detection for the Station Finder map.

## External Services
- `daily-petrol-diesel-price.vercel.app/api/petrol/{city}` — best-effort boot price fetch with local city reference fallback. Live availability: **NOT VERIFIED**.
- `overpass-api.de/api/interpreter` — OpenStreetMap `amenity=fuel` query within 7 km.
- `nominatim.openstreetmap.org/search` — text-to-coordinates geocoding.
- OpenStreetMap `MAPNIK` raster tile servers via `osmdroid`.

## Known Limits & Audit Notes
- Local persistence uses `SharedPreferences` + `org.json` (`blendfuel_prefs_v2`). There is no cloud backup or Room migration layer yet.
- `android:usesCleartextTraffic="true"` is currently enabled in `AndroidManifest.xml`; switch to HTTPS-only network security config before public release.
- AGP `8.5.2` emits a warning that it was tested up to `compileSdk = 34` when compiling against `35`.
- Live runtime GPS, camera/gallery photo picker, Overpass/Nominatim responses, and map rendering on physical hardware are **NOT VERIFIED** from this headless Linux build environment.
