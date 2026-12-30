# FAQ

**Why can't I just pay ₹250 XP100 + ₹250 E20 for ₹500 of E10?**
Because XP100 costs more per litre than E20. Splitting money 50/50 buys fewer litres of XP100 and more litres of E20, shifting your blend closer to E12 instead of E10.

**Does the Station Finder need a Google Maps API key?**
No. The embedded map uses OpenStreetMap (`osmdroid`) and Overpass API so pins load with zero API key setup. Tapping **Navigate in Google Maps** opens Google Maps directly on your phone for turn-by-turn routing.

**Are live daily fuel prices guaranteed?**
No. The app makes a best-effort request on startup and falls back to built-in city reference prices (Bangalore: ₹167.35 / ₹111.68). You can always tap **Edit prices** to enter exact rates at your pump.

**Where is my data stored?**
Everything (profile, fill-up history, and verified XP100 pump IDs) is stored locally on your device in `SharedPreferences`. Nothing is uploaded to a BlendFuel server.

**Why does it say "NOT VERIFIED" in technical docs?**
Because the APK was compiled and checked in a headless Linux environment. Real-world GPS, map tile loading, and Android device installation should be confirmed on your phone before public release.
