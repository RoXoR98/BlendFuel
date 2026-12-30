---
name: ui-ux-pro-max-liquid-glass
description: Strict 6-pillar mobile & web UI refinement system covering visual hierarchy, unified 24px outline icons (no emojis), 60-30-10 semantic color tokens, 8-point spacing grid, 4-style type scale, and Liquid Glass floating layer rules.
---

# UI/UX Pro Max — 6-Pillar Refinement Skill

Use this checklist and token specification whenever auditing, building, or refining any mobile (Android/iOS/Flutter) or web interface.

## 1. Visual Hierarchy
- Audit every element on the screen and rank it by value to the user's **primary task**.
- Give the most important output/action the most **space, size, and contrast**.
- Move secondary controls, comparisons, and metadata behind **progressive disclosure** (expandable rows, drawers, bottom sheets).
- Maintain **one clear headline/title** per screen and **one solid primary CTA**.
- Remove any badge, hint, border, or decoration that does not actively support the main task.

## 2. Icons, Not Emojis
- Replace **all emojis** with a **single outline icon family**.
- Grid: `24 × 24` px/dp.
- Stroke: `1.5` px/dp, **rounded caps** and **rounded joins**.
- Alignment: optically centered to the adjacent text baseline.
- Color: always inherit the parent text color (`currentColor` / `LocalContentColor` / explicit semantic token).
- Touch target: minimum **`44 × 44` pt (`48 × 48` dp on Android)** for every interactive icon.

## 3. Color Usage (60-30-10 + Semantic Tokens)
- Define semantic tokens only (never hardcode hex values inside components):
  - `surface` (60%): base neutral background
  - `surfaceCard` / `surfaceMuted` (30%): cards, inputs, dividers
  - `textPrimary`: high-contrast primary text (≥ 12:1 on `surface`)
  - `textSecondary`: muted supporting text (≥ 4.5:1 WCAG AA on `surface`)
  - `border`: hairline 1 dp/px structural separator
  - `accent` (10%): **one single brand accent**, reserved strictly for the primary CTA, active states, and key data readouts
- Mute everything that competes with the primary task.
- **No decorative gradients** on cards, backgrounds, or buttons.

## 4. 8-Point Spacing Grid
- Use **only** spacing tokens: `8, 16, 24, 32, 48` (px/dp).
- Pick **one consistent horizontal screen margin** (typically `16`).
- Apply the **proximity principle**: tighter spacing inside related groups (`8`), wider spacing between distinct sections (`16`–`24`–`32`).
- Fix every off-grid value (e.g. `10, 14, 18, 22, 26`).

## 5. Type Scale (4 Styles Maximum)
- Consolidate all typography into **4 text styles**:
  - `Title`: `28` sp/px, line-height `34` (`1.21x`), weight `600` (SemiBold)
  - `Headline`: `18` sp/px, line-height `24` (`1.33x`), weight `600` (SemiBold)
  - `Body`: `15` sp/px, line-height `22` (`1.47x`), weight `400` (Normal)
  - `Caption`: `12` sp/px, line-height `16` (`1.33x`), weight `400` (Normal)
- **One typeface**, **two weights** (`400` Regular, `600` SemiBold), line-height `1.2–1.5`.
- Build hierarchy through **size and color** before weight.
- Map every single text node on the screen to one of the 4 styles.

## 6. Liquid Glass (Floating Layer Only)
- Reserve Liquid Glass **exclusively for the floating layer**:
  - Bottom navigation pill / bar
  - Floating search & filter controls
  - Overlay sheets & popovers
- Properties:
  - Translucent frosted fill with subtle backdrop blur
  - **1 px/dp specular edge highlight** (brighter top edge, softer bottom edge) to simulate refraction
  - **Concentric corner radii**: `innerRadius = outerRadius - padding` (e.g. `24` sheet → `16` card → `12` control)
  - **Zero drop shadows** (`elevation = 0`)
- Keep the **primary CTA solid** (never glass) with text contrast ≥ **4.5:1 (WCAG AA)**.

## Audit Output Template
When reviewing a screen, always report:
1. Top 3 hierarchy fixes (what moved down, what got larger, what was deleted)
2. Emojis removed & icon specs verified
3. Semantic palette tokens & contrast ratios (CTA text vs accent, secondary text vs surface)
4. Off-grid spacing values fixed to `8/16/24/32/48`
5. Typography consolidation table mapping every label to `Title/Headline/Body/Caption`
6. Which floating elements received Liquid Glass (and confirmation of 0 drop shadows)
