<div align="center">

<img src="images/blendfuel-banner.svg" alt="BlendFuel logo banner (rendered graphic, not an app screenshot)" width="760" />

# BlendFuel

**Know your exact mix at the pump.**

[![CI](https://github.com/RoXoR98/BlendFuel/actions/workflows/ci.yml/badge.svg)](https://github.com/RoXoR98/BlendFuel/actions/workflows/ci.yml)
![Platform](https://img.shields.io/badge/Android-8.0%2B-2563EB)
![Licence](https://img.shields.io/badge/Licence-All%20Rights%20Reserved-525866)

Amount-based ethanol blend calculator, mileage tracker, and XP100 station finder for Android.  
Enter your budget in rupees, pick **E0**, **E10**, **E20**, or a custom percentage, and see the exact ₹ and litre split for each nozzle.

</div>

## Screenshots

No real device screenshots have been captured yet. Once tested on a physical Android phone, real captures will be placed in [`images/`](images/README.md).

| Blend | Stations | History | Profile |
| :---: | :---: | :---: | :---: |
| *Pending capture* | *Pending capture* | *Pending capture* | *Pending capture* |

## Features

| Feature | What it does |
| :--- | :--- |
| **Amount-based blend** | Calculates exact ₹ and litre split between E0 (XP100) and E20 from your rupee budget (`₹200` / `₹500` / `₹1000` / `₹1500` presets or custom). |
| **Daily fuel prices** | Dropdown for IndianOil, HPCL, BPCL, Jio-bp, and Shell. Attempts a live refresh on app boot with city reference fallback and manual editing. |
| **Tank memory** | Estimates fuel remaining and ethanol % from your saved fills, then adjusts the next fill to hit your target blend. |
| **Cost comparison** | Compares `₹/L` and extra cost per litre vs E20 (at Bangalore reference prices, E10 costs **+₹27.84/L** more). |
| **Station finder** | Interactive OpenStreetMap (`osmdroid`) map with live pump pins, Overpass API search, Nominatim geocoding, and Google Maps navigation intent. |
| **Verified pumps** | Lets you mark stations where you actually got XP100; verified pins turn emerald, persist locally, and have their own filter pill. |
| **Mileage tracker** | Records odometer readings on each fill-up and ranks blends by lowest `₹/km` in the History tab. |
| **Rider profile** | Left sidebar profile storing your photo, name, bike make/model/year, tank capacity, expected km/L, and default city. |

## Quick start

Clone the repository and build the debug APK (requires JDK 17/21, Android SDK 35, and Gradle 8.8+):

```bash
git clone https://github.com/RoXoR98/BlendFuel.git
cd BlendFuel
bash scripts/build.sh
```

A prebuilt debug-signed APK (`BlendFuel-v2.0.apk`, Android 8.0+) is available on the private [`downloads`](https://github.com/RoXoR98/BlendFuel/tree/downloads/downloads) branch. See [docs/INSTALLATION.md](docs/INSTALLATION.md) for full instructions.

## Use it

1. Open the top-left sidebar and set up your bike once under **Profile**.
2. Choose your fuel provider at the top of **Blend** and enter your rupee budget.
3. Read the exact ₹ and litre split for E0 and E20 (never split money 50/50 for E10).
4. Tap **Save Fill-Up** with your odometer reading to update **Tank memory** and **History** (`km/L` and `₹/km`).

## The math

```text
ethanol_fraction = (0.00 * V_e0 + 0.20 * V_e20) / (V_e0 + V_e20)
blended_price    = alpha_0 * P_e0 + alpha_20 * P_e20
```

At Bangalore reference prices (**XP100:** `₹167.35/L`, **Regular E20:** `₹111.68/L`), a **₹500** budget for **E10** splits into **1.79 L XP100 (`₹299.88`) + 1.79 L E20 (`₹200.12`)** — equal *volume*, not equal *money*. Full derivation and Tank Memory 2×2 solver: [docs/CALCULATIONS.md](docs/CALCULATIONS.md).

## Known limitations

- Debug-signed APK only (`CN=Android Debug`). Physical Android device testing (GPS, map tiles, photo picker, live fuel API) is **NOT VERIFIED** from this headless build host.
- `android:usesCleartextTraffic="true"` is enabled in `AndroidManifest.xml`; switch to HTTPS-only network security config before any public release.
- Daily fuel prices use a best-effort public endpoint (`daily-petrol-diesel-price.vercel.app`) with local city reference fallback; always verify against the pump board.
- All user data is stored locally in `SharedPreferences` (`blendfuel_prefs_v2`) with no cloud sync or CSV export yet.

## Project layout

| Path | Purpose |
| :--- | :--- |
| `app/src/main/java/.../data/` | Domain models, `BlendCalculator`, `PriceService`, `StationService`, `Repository`. |
| `app/src/main/java/.../ui/` | Compose theme tokens, 24 dp outline icons, Liquid Glass controls, and 4 screens. |
| `docs/` | Installation, user guide, technical docs, architecture, calculations, FAQ, roadmap, and publishing checklist. |
| `scripts/` | Build wrapper (`build.sh`) and secret scanner (`check_secrets.sh`). |
| `tests/` | Zero-dependency unit tests verifying fuel blend math (`verify_blend_math.py`). |
| `.github/workflows/` | GitHub Actions CI running secret scan, math tests, and debug APK build. |

Tech stack: **Kotlin 1.9.24 · Jetpack Compose (BOM 2024.09.00) · Material 3 · osmdroid 6.1.20 · Coil 2.7.0**

## More

[Installation](docs/INSTALLATION.md) · [User Guide](docs/USER_GUIDE.md) · [Technical Docs](docs/TECHNICAL_DOCUMENTATION.md) · [Architecture](docs/ARCHITECTURE.md) · [Calculations](docs/CALCULATIONS.md) · [FAQ](docs/FAQ.md) · [Roadmap](docs/ROADMAP.md) · [Publishing Checklist](docs/PUBLISHING.md)

## Licence and author

Copyright © 2026 **RoXoR98** (`RoXoR98@users.noreply.github.com`).  
**All Rights Reserved** — see [LICENSE](LICENSE). Third-party libraries, map/API terms, and trademark notices are listed in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).
