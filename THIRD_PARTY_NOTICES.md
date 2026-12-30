# Third-Party Notices

BlendFuel uses the following open-source libraries, services, and data sources. Each remains governed by its respective licence and terms.

## Software Libraries

| Library | Version | Licence | Purpose |
|---|---|---|---|
| AndroidX Core KTX | `1.13.1` | Apache License 2.0 | Kotlin Android platform extensions |
| AndroidX Lifecycle Runtime KTX | `2.8.6` | Apache License 2.0 | Lifecycle-aware coroutines |
| AndroidX Activity Compose | `1.9.2` | Apache License 2.0 | Jetpack Compose Activity integration & photo picker |
| Jetpack Compose BOM (`ui`, `ui-graphics`, `ui-tooling-preview`, `material3`, `foundation`) | `2024.09.00` | Apache License 2.0 | Declarative UI framework |
| kotlinx-coroutines-android | `1.8.1` | Apache License 2.0 | Asynchronous network & UI operations |
| osmdroid-android | `6.1.20` | Apache License 2.0 | Interactive OpenStreetMap view & marker overlays |
| Coil Compose | `2.7.0` | Apache License 2.0 | Profile photo URI loading |

## External Map, Geocoding & Data Services

- **OpenStreetMap Map Tiles (`TileSourceFactory.MAPNIK`):** Map data © OpenStreetMap contributors, licensed under the Open Data Commons Open Database License (ODbL). Note: OpenStreetMap's public tile server usage policy asks high-volume apps to self-host or use a commercial tile provider.
- **Overpass API (`overpass-api.de`):** Used on demand to query nearby `amenity=fuel` nodes. Subject to Overpass public instance fair-use limits.
- **Nominatim (`nominatim.openstreetmap.org`):** Used on demand to geocode user-entered locations. Subject to the Nominatim Usage Policy (including custom `User-Agent`, which BlendFuel sends).
- **Community Fuel Price Endpoint (`daily-petrol-diesel-price.vercel.app`):** Best-effort public endpoint attempted on app boot; NOT affiliated with IndianOil, HPCL, BPCL, Jio-bp, or Shell.

## Brand Names & Trademarks Flagged for Review

The app references the following fuel provider names and product labels for informational price selection and station categorization only:
- **IndianOil** / **XP100**
- **Hindustan Petroleum (HPCL)** / **poWer100**
- **Bharat Petroleum (BPCL)** / **Speed 100**
- **Jio-bp** / **Active**
- **Shell** / **V-Power 100**
- **Google Maps** (invoked via standard Android `geo:` / `google.navigation:` intents)

BlendFuel is **not** affiliated with, endorsed by, or sponsored by any of the above companies. All trademarks belong to their respective owners. Review trademark usage guidelines before publishing publicly or distributing on an app store.
