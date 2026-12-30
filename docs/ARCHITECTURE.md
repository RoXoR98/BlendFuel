# Architecture

BlendFuel uses a lightweight, zero-DI, single-module Android architecture built with Kotlin and Jetpack Compose.

```
app/src/main/java/com/blendfuel/app/
├── MainActivity.kt              # Navigation drawer, state orchestration, floating pill nav
├── data/
│   ├── Models.kt                # Immutable domain models (FuelProvider, BlendResult, FillEntry, etc.)
│   ├── BlendCalculator.kt       # Pure Kotlin math engine (budget split, tank memory, ₹/km stats)
│   ├── PriceService.kt          # Boot price fetch + city reference presets + provider spreads
│   ├── StationService.kt        # Overpass API + Nominatim geocoding + curated XP100 seed pumps
│   └── Repository.kt            # SharedPreferences + org.json local persistence
└── ui/
    ├── theme/Theme.kt           # 60-30-10 semantic color tokens, 8pt spacing, 4-style type scale
    ├── components/Icons.kt      # Single-family 24dp 1.5dp-stroke outline vector icons (no emojis)
    ├── components/LiquidGlass.kt# Floating Liquid Glass surface, FlatCard, PrimaryCtaButton
    └── screens/
        ├── HomeScreen.kt        # Fuel prices, ₹ calculator, blend result, comparison, Save CTA
        ├── HistoryScreen.kt     # Mileage/cost-per-km summary + fill-up history list
        ├── FinderScreen.kt      # Interactive osmdroid map, pin filters, verified XP100 sheet
        └── ProfileScreen.kt     # Photo picker, rider name, bike details, default city
```

## Data Flow
1. `MainActivity` loads `BikeProfile`, `FillEntry` list, and `verifiedPumpIds` from `Repository`.
2. On boot (and when `defaultCity` changes), `PriceService.fetchLatestPrices()` runs on `Dispatchers.IO` and updates UI state.
3. `BlendCalculator` runs synchronously in Compose `remember(...)` blocks for instant recalculation as the user edits ₹ budget, target blend, prices, or Tank Memory.
4. `FinderScreen` renders `osmdroid` directly via `AndroidView` and queries `StationService.fetchNearbyStations()` asynchronously.
