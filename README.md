# BlendFuel

Amount-based ethanol fuel blend calculator, mileage tracker, and XP100 station finder for Android.

## Features

- **Amount-Based Blend Calculator (₹)**: Enter your rupee budget instead of litres to get the exact **₹ and litre split** between E0 (XP100 / poWer100 / Speed 100) and E20 regular petrol for **E0, E10, E20, or custom %**.
- **Top Fuel Provider Selector & Daily Prices**: Dropdown for IndianOil, HPCL, BPCL, Jio-bp, and Shell. Prices refresh automatically on every app boot with city reference fallback (Bangalore baseline: ₹167.35 XP100 / ₹111.68 E20) and manual override.
- **Tank Memory**: Estimates remaining fuel and ethanol percentage from your previous fills so you can adjust your target blend accurately.
- **Blend Cost Comparison**: Shows ₹/L and extra cost per litre vs E20 (at Bangalore prices, E10 costs ~₹27.84/L more than E20).
- **Mileage & Cost-per-km Tracker**: Log your odometer at each fill-up to compare real-world `km/L` and `₹/km` across blends in the History tab.
- **Station Finder (Interactive Map + Pins)**: Uses OpenStreetMap (`osmdroid`) + Overpass API + Nominatim geocoding + curated metro XP100 stations so map pins always render without needing a paid Google Maps API key. Mark **Verified XP100** pumps locally and jump directly to Google Maps turn-by-turn navigation.
- **Left Sidebar Navigation**:
  - **Profile**: Rider photo, name, bike make/model/year, tank capacity, expected mileage, default blend, and default city (set once).
  - **History**: Saved fill-ups with date, station, blend, amount, litres, split, and odometer.

## Design System

Built with a strict 6-pillar visual system:
1. **Visual hierarchy**: One clear title per screen, hero split result card, progressive disclosure for cost comparison & tank memory, single primary CTA.
2. **Icons, not emojis**: Single outline vector family on a 24 dp grid, 1.5 dp stroke, rounded caps, inheriting text color, 48 dp touch targets.
3. **Color usage**: 60-30-10 semantic neutrals + one Electric Cobalt accent (`#2563EB` dark / `#1D4ED8` light), no decorative gradients.
4. **8-point spacing**: `8, 16, 24, 32, 48` dp tokens with consistent `16 dp` screen margins.
5. **Type scale**: 4 styles (`Title`, `Headline`, `Body`, `Caption`), one typeface, two weights (`400`, `600`), line height `1.2–1.5`.
6. **Liquid Glass**: Applied to floating layers only (bottom navigation pill, map search/filter bar, station detail sheet) with hairline specular edge highlights, concentric radii, zero drop shadows, and solid high-contrast primary CTAs.

## Building from Source

```bash
gradle assembleDebug
```

Output APK: `app/build/outputs/apk/debug/app-debug.apk`
