# BlendFuel

Amount-based ethanol fuel blend calculator, mileage tracker, and XP100 station finder for Android.

> **Owner:** RoXoR98 · **Visibility:** Private · **Licence:** All Rights Reserved ([LICENSE](LICENSE))  
> **Device Status:** APK compiled and debug-signed in headless Linux. Physical Android device testing (GPS, map tiles, photo picker, live fuel API) is **NOT VERIFIED**.

## Features

- **Amount-Based Blend Calculator (₹):** Enter your rupee budget instead of litres to get the exact **₹ and litre split** between E0 (XP100 / poWer100 / Speed 100) and E20 regular petrol for **E0, E10, E20, or custom 0–20%**.
- **Top Fuel Provider Selector & Daily Prices:** Dropdown for IndianOil, HPCL, BPCL, Jio-bp, and Shell. Attempts a live refresh on app boot with built-in city reference fallback (Bangalore baseline: ₹167.35 XP100 / ₹111.68 E20) and manual price override.
- **Tank Memory:** Estimates remaining fuel and ethanol percentage from saved fills so the next fill hits your target blend.
- **Blend Cost Comparison:** Shows `₹/L` and extra cost per litre vs E20 (at Bangalore reference prices, E10 costs **+₹27.84/L** more than E20).
- **Mileage & Cost-per-km Tracker:** Log odometer readings to compare real-world `km/L` and `₹/km` across blends in **History**.
- **Station Finder (Map + Pins):** Uses OpenStreetMap (`osmdroid`), Overpass API, Nominatim geocoding, and curated metro XP100 stations — no Google Maps API key required. Mark **Verified XP100** pumps locally and open turn-by-turn routing in Google Maps.
- **Left Sidebar Navigation:** **Profile** (photo, name, bike make/model/year, tank capacity, expected km/L, default city) and **History** (saved fill-ups & mileage stats).

## Documentation

- [Installation Guide](docs/INSTALLATION.md)
- [User Guide](docs/USER_GUIDE.md)
- [Technical Documentation](docs/TECHNICAL_DOCUMENTATION.md)
- [Architecture](docs/ARCHITECTURE.md)
- [Fuel Blend Calculations](docs/CALCULATIONS.md)
- [FAQ](docs/FAQ.md)
- [Roadmap](docs/ROADMAP.md)
- [Release Process](docs/RELEASE_PROCESS.md)
- [Publishing Checklist](docs/PUBLISHING.md)

## Governance & Legal

- [LICENSE](LICENSE) — All Rights Reserved (proprietary)
- [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) — dependencies, APIs, and trademarked names
- [CONTRIBUTING.md](CONTRIBUTING.md) · [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) · [SECURITY.md](SECURITY.md) · [CHANGELOG.md](CHANGELOG.md)

## Quick Checks & Build

```bash
bash scripts/check_secrets.sh
python3 tests/verify_blend_math.py
bash scripts/build.sh
```
