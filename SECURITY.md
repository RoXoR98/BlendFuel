# Security Policy

## Supported Versions

| Version | Supported |
|---|---|
| `2.0.x` | Yes |

## Reporting a Vulnerability

If you discover a security or privacy issue in BlendFuel, please report it privately to **RoXoR98** (`RoXoR98@users.noreply.github.com`) or open a private GitHub Security Advisory if enabled on the repository.

Please do **not** post secrets, credentials, or sensitive details in public issues.

## Key Security Practices

- No API keys, keystores, or signing passwords are stored in this repository.
- Release signing keys must always be kept outside source control.
- Note that `AndroidManifest.xml` currently sets `android:usesCleartextTraffic="true"` for compatibility; restrict this to HTTPS-only network security config before a public release.
- User profile data, fill-up history, and verified pump IDs are stored locally on the device via `SharedPreferences`.
