# DESIGN.md — Haho Store (Apple Minimalist)

> **Design System:** Clean Minimalist Apple App Store / iOS Grouped Aesthetic  
> **Platform:** Android (Kotlin + Jetpack Compose + Material 3)  
> **Core Principle:** Quiet whitespace, pure flat system surfaces, whisper-thin hairlines, crisp neo-grotesque typography, and unmistakable hierarchy—zero visual clutter.

---

## 1. Color Tokens (WCAG AA ≥ 4.5:1 Verified)

### Light Mode — System Grouped Light (Default)
| Token | Hex | Role |
| :--- | :--- | :--- |
| `background` | `#F2F2F7` | iOS system grouped canvas |
| `cardSurface` | `#FFFFFF` | Pure crisp white app & inset grouped cards |
| `elevatedSurface` | `#EEEEF3` | Secondary pill fill (`Open`, `Links`, `Copy`, segmented track) |
| `recessedWell` | `#E5E5EA` | Search bar & subtle recessed well |
| `cardBorder` | `#E5E5EA` | Whisper-thin `0.5dp` hairline divider |
| `textPrimary` | `#1C1C1E` | Rich charcoal ink (>16:1 on white) |
| `textSecondary` | `#5A5A60` | Taglines & descriptions (6.7:1 on white) |
| `textMuted` | `#6E6E73` | Captions, platforms, file sizes (5.0:1 on white) |
| `accent` | `#007AFF` | Apple System Blue primary actions & active tab |
| `accentContainer` | `#EAF3FF` | Iconic soft-blue `Install` ("Get") pill (`on: #0062CC`) |
| `success` | `#1F7A38` | Verified / Silent updates / iOS toggles (`tint: #E7F6EB`) |
| `betaAmber` | `#A85500` | Demo / Beta pill (`tint: #FFF2E2`) |
| `danger` | `#D70015` | Uninstall, Retry, Updates badge (`tint: #FFECEF`) |

### Dark Mode — True OLED Dark
| Token | Hex | Role |
| :--- | :--- | :--- |
| `background` | `#000000` | True OLED black canvas |
| `cardSurface` | `#1C1C1E` | Elevated graphite cards & tab bar |
| `elevatedSurface` | `#2C2C2E` | Secondary pills & active segmented thumb |
| `cardBorder` | `#2C2C2E` | Subtle `0.75dp` dark hairline |
| `textPrimary` | `#F5F5F7` | Crisp off-white primary ink |
| `textSecondary` | `#AEAEB2` | Secondary copy (7.8:1 on `#1C1C1E`) |
| `textMuted` | `#8E8E93` | Quiet metadata (5.2:1 on `#1C1C1E`) |
| `accent` | `#0A84FF` | Apple Dark Mode System Blue |
| `accentContainer` | `#132842` | Tinted blue pill (`on: #64B0FF`) |
| `success` | `#30D158` | Apple Dark Green |
| `danger` | `#FF453A` | Apple Dark Red |

---

## 2. Typography & Spacing Grid
- **Display & Titles:** `Outfit` (bundled in `res/font/outfit.ttf`) — geometric modern sans for large titles, headers, and app names with tight display tracking (`-0.7sp` to `-0.2sp`).
- **UI Body & Controls:** `Geist` (bundled in `res/font/geist.ttf`) — ultra-clean modern neo-grotesque for descriptions, buttons, tabs, and metadata.
- **Checksums Only:** `JetBrains Mono` for SHA-256 hex digests.
- **Tabular Figures:** `fontFeatureSettings = "tnum"` on all versions, file sizes, download percentages, and badges.
- **Radii:** `12dp` search field, `14dp` app icon squircles, `16–18dp` grouped detail/settings cards, `20dp` app store cards, `24dp` bottom sheets, full capsules for CTAs and filter pills.

---

## 3. Key Components & Layouts
1. **Large Title Header (`HahoStoreApp.kt`):** Clean spacious large bold title (`Haho Store` / `Updates`) + quiet circular Settings icon button.
2. **Classic Apple Tab Bar (Phone < 600dp) / NavigationRail (Tablet ≥ 600dp):** Grounded crisp bar with `0.5dp` hairline divider, icon + sentence-case label, System Blue active tint, and red numeric badge on `Updates`.
3. **App Store Cards (`AppStoreCard.kt`):** Pure white/graphite `20dp` cards with `56dp` squircle icon, clean title + version + quiet `New`/`Beta` capsule, iconic Apple `Install` / `Update` / `Open` capsule button or circular download ring with centered stop square, uncut 1–2 line tagline, and quiet `Platform · Size` footer.
4. **App Detail Sheet (`AppDetailBottomSheet.kt`):** 68dp squircle icon, circular Share button, full-width Apple Blue CTA, 4-column App Store horizontal spec strip (`VERSION | SIZE | REQUIRES | RELEASED`), Silent-Update badge, clean preview carousel, inset grouped cards for `About`, `What's New`, `Verified by Haho Studio · SHA-256` with one-tap `Copy`, `Also on Desktop`, and clean Apple Red `Uninstall`.
5. **Inset Grouped Settings (`SettingsBottomSheet.kt`):** Authentic iOS grouped inset cards with `UPDATES`, `INSTALLS`, `APPEARANCE`, and `TESTING` headers, crisp segmented controls, and Apple Green switches.
6. **Adaptive Launcher Icon:** Minimalist pure white geometric `H` silhouette on solid Apple System Blue (`#027DFE`).
