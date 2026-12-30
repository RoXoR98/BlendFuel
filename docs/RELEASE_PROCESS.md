# Release Process

1. Update `versionCode` and `versionName` in `app/build.gradle.kts`.
2. Add release notes to `CHANGELOG.md`.
3. Run safety and automated checks:
   ```bash
   bash scripts/check_secrets.sh
   bash scripts/build.sh
   ```
4. Verify on a physical Android device (navigation drawer, boot price refresh, blend math, Save Fill-Up, History mileage calculation, GPS/search map pins, Verified toggle, Google Maps intent).
5. Sign the release APK using an external keystore **never** committed to Git.
6. Tag the release (`git tag vX.Y.Z && git push origin vX.Y.Z`) and upload the signed APK to GitHub Releases.
