# Publishing Checklist (Before Making Public)

`RoXoR98/BlendFuel` starts **private** under an **All Rights Reserved** licence. Before ever flipping visibility to public, complete every check below:

- [ ] **No secrets:** Confirm `bash scripts/check_secrets.sh` passes with zero matches (no keystores, tokens, passwords, `.env`, or local paths).
- [ ] **Licence confirmed:** Decide whether to keep **All Rights Reserved** (`LICENSE`) or switch to an open-source licence (MIT/Apache 2.0/GPLv3).
- [ ] **Third-party permissions & trademarks:** Review `THIRD_PARTY_NOTICES.md` — confirm OSM tile usage policy, Overpass/Nominatim rate limits, and trademark wording for IndianOil/HPCL/BPCL/Jio-bp/Shell.
- [ ] **Network security:** Remove `android:usesCleartextTraffic="true"` from `AndroidManifest.xml` and add an HTTPS-only network security config.
- [ ] **Real device testing:** Install and test every flow on a physical Android phone and remove **NOT VERIFIED** flags only after confirming.
- [ ] **Commit email privacy:** Verify commits use `RoXoR98@users.noreply.github.com` rather than a personal email.
- [ ] **Screenshots:** Add real device screenshots under `images/` and update `README.md`.
