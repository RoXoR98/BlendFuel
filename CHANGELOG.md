# Changelog

All notable changes to **BlendFuel** are documented here.

## [2.0.0] - 2026-12-30

### Added
- **Amount-based fuel blend calculator (₹)** in `HomeScreen.kt` and `BlendCalculator.kt` supporting E0, E10, E20, and custom 0–20% ethanol targets.
- **Left sidebar drawer** (`ModalNavigationDrawer`) with **Profile** (photo, name, bike make/model/year, tank capacity, expected km/L, default city) and **History**.
- **Top fuel provider dropdown** (IndianOil, HPCL, BPCL, Jio-bp, Shell) with individual E0/XP100 and E20 prices, automatic boot fetch (`PriceService.kt`), city reference fallback, and manual price editor.
- **Tank Memory** toggle solving the 2×2 blending linear system for existing fuel in the tank.
- **Blend Cost Comparison** table (e.g., Bangalore XP100 ₹167.35/L vs E20 ₹111.68/L → E10 costs +₹27.84/L more).
- **Save Fill-Up** CTA storing date, provider, station, blend, amount, litres, split, and optional odometer reading locally (`Repository.kt`).
- **Mileage & Cost-per-km Tracker** (`HistoryScreen.kt`) comparing real-world `km/L` and `₹/km` across blends.
- **Interactive Station Finder Map** (`FinderScreen.kt`, `StationService.kt`) powered by `osmdroid`, OpenStreetMap Overpass API, Nominatim geocoding, and curated Indian metro XP100 stations.
- **Verified XP100 Pumps** toggle persisted locally with emerald map pin styling and filter pill.
- **6-Pillar UI/UX Pro Max Design System** (`Theme.kt`, `Icons.kt`, `LiquidGlass.kt`): zero emojis, 24 dp 1.5 dp-stroke outline icons, 60-30-10 semantic tokens, 8-point spacing grid, 4-style type scale, and Liquid Glass floating controls.
- Repository documentation, `LICENSE` (All Rights Reserved), `THIRD_PARTY_NOTICES.md`, `tests/`, `scripts/`, and GitHub Actions CI workflow.
