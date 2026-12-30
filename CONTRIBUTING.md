# Contributing to BlendFuel

BlendFuel is currently a **private, All Rights Reserved** project maintained by **RoXoR98**.

If you have been granted collaborator access:

1. **Branching:** Create a feature branch from `main` (e.g., `feat/short-description` or `fix/short-description`).
2. **Design System:** Follow the 6-pillar rules in [`skills/ui-ux-pro-max-liquid-glass/SKILL.md`](skills/ui-ux-pro-max-liquid-glass/SKILL.md) — no emojis in UI, 24 dp outline icons, 8-point spacing tokens, 4-style type scale, and Liquid Glass on floating layers only.
3. **Math Changes:** Any modification to `BlendCalculator.kt` must include matching unit tests in `app/src/test/`.
4. **Safety Check:** Run `bash scripts/check_secrets.sh` before committing. Never commit keystores, tokens, `.env` files, or local absolute paths.
5. **Pull Requests:** Describe what changed, what was verified, and mark anything untested on a physical device as **NOT VERIFIED**.
