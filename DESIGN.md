# DESIGN.md — Haho Store ("Pocket Instrument")

> **Design System:** Pocket Instrument — Industrial Hardware (Braun / Teenage Engineering inspired)  
> **Platform:** Android (Kotlin + Jetpack Compose + Material 3)  
> **Zero Glass Policy:** No frosted glass, no translucent blur panels, no ambient chromatic glow orbs, no generic blue pill defaults.

---

## 1. Visual Philosophy & Material Language
Haho Store is designed like a precision physical pocket instrument—anodized aluminum faceplates, warm matte ceramic surfaces, recessed LCD readout slots, machined seams, numbered catalog index rails (`01`–`15`), micro-perforated chassis grille backgrounds, and physical keycaps with real vertical press travel and haptic clicks.

---

## 2. Color Tokens (WCAG AA ≥ 4.5:1 Verified)

### Dark Mode — Anodized Graphite Chassis (Default)
| Token | Hex | Role |
| :--- | :--- | :--- |
| `background` | `#111214` | Bead-blasted graphite chassis bed + micro-perforated dot grille |
| `cardSurface` | `#191B1E` | Machined module faceplate |
| `elevatedSurface` | `#22252A` | Beveled control deck / secondary keycap |
| `recessedWell` | `#0B0C0E` | Sunken LCD search slot, SHA-256 readout, rocker track |
| `cardBorder` | `#2E323A` | 1.25dp machined seam |
| `strongBorder` | `#474C57` | High-emphasis rim & active switch border |
| `textPrimary` | `#F4F1EA` | Warm alabaster silkscreen print (15.8:1) |
| `textSecondary` | `#B5B2AA` | Warm titanium legend (7.6:1) |
| `textMuted` | `#8C8A83` | Etched technical metadata (4.7:1) |
| `accent` | `#FF521B` | International Safety Orange primary keycap (`onAccent: #0E0F11`) |
| `highContrastButton` | `#F4F1EA` | High-contrast Alabaster UPDATE keycap (`on: #111214`) |
| `success` | `#2ED47A` | Phosphor Signal Green LED (`container: #10281C`) |
| `newBadge` | `#38BDF8` | Signal Cyan NEW stamp (`container: #102634`) |
| `betaAmber` | `#F5B82E` | Caution Ochre DEMO / BETA stamp (`container: #2E240E`) |
| `danger` | `#FF4D5A` | Emergency Stop Vermilion (`container: #331418`) |

### Light Mode — Braun Ceramic / Warm Bone Chassis
| Token | Hex | Role |
| :--- | :--- | :--- |
| `background` | `#E7E4DB` | Warm matte stone chassis bed + micro-perforated dot grille |
| `cardSurface` | `#F5F3EC` | Alabaster module faceplate |
| `elevatedSurface` | `#DDD9CE` | Milled control deck / secondary keycap |
| `recessedWell` | `#D2CEC2` | Sunken LCD slot / rocker track |
| `cardBorder` | `#C2BEB2` | 1.25dp machined seam |
| `strongBorder` | `#16171A` | Stark carbon outline |
| `textPrimary` | `#141517` | Matte silkscreen carbon ink (16.5:1) |
| `textSecondary` | `#46453F` | Graphite legend (8.2:1) |
| `textMuted` | `#5D5B54` | Stamped serial text (5.6:1) |
| `accent` | `#E04300` | Safety Orange primary keycap (`onAccent: #FFFFFF`) |
| `highContrastButton` | `#141517` | Solid Carbon UPDATE keycap (`on: #F5F3EC`) |

---

## 3. Typography & Spacing Grid
- **Display & App Titles:** `Bricolage Grotesque` (Bold, tight tracking `-0.9sp` to `-0.25sp`)
- **UI Body & Descriptions:** `IBM Plex Sans` (Normal / SemiBold, comfortable `1.45`–`1.5` leading)
- **Technical Specs, Indices, Versions, Sizes, Hashes, Keycap Labels:** `JetBrains Mono` with `fontFeatureSettings = "tnum"` (tabular figures everywhere)
- **Spacing Scale:** Strict 8dp grid (`4, 8, 12, 16, 24, 32dp`).
- **Corner Radii:** Crisp architectural radii — `4dp` badges, `8dp` keycaps, `10dp` cartridges/wells, `12dp` module cards, `16dp` bottom sheet drawers.

---

## 4. Signature Hardware Components
1. **PocketChassisBackground:** Matte anodized/ceramic bed with a `20dp` pitch micro-perforated dot-matrix grille and subtle margin registration lines.
2. **PocketInstrumentTopDeck:** Solid Safety-Orange `H` emblem block, tight-tracked title, monospace live module telemetry (`HAHO STUDIO · 15 APPS`), optional `DEMO` caution stamp with LED pip, and beveled Settings keycap.
3. **PocketConsoleBottomDock (Phone < 600dp) / HahoNavigationRail (Tablet ≥ 600dp):** Grounded hardware control dock housing recessed numbered deck keys (`01 STORE`, `02 UPDATES`) with Safety-Orange active LED bars and live counter badge.
4. **AppStoreCard:** Numbered hardware faceplate (`01`..`15`), category code + status LED pip, `50dp` cartridge icon with top-right accent LED, bold title + monospace version/NEW/BETA stamps, physical `TactileKeycap` CTA, tagline, machined hairline divider, uppercase platform stamps, and tabular file size.
5. **TactileKeycap & SegmentedLedProgressBar:** 3D bottom-lip keycaps that physically depress downward (`+2.5–3dp` Y travel) with snappy spring physics and haptic click. During APK download, switches into a recessed LCD bay with a live segmented LED bar gauge, tabular `%`, and tactile square Stop switch.
6. **Adaptive App Icon:** Dual matte-charcoal hardware sliders forming an `H` with ivory crossbar and LED notch on solid `#FF4A00` International Safety Orange.

---

## 5. Motion, Accessibility & Responsive Rules
- **Touch Targets:** Minimum `48dp × 48dp` across all interactive controls.
- **Reduced Motion:** Respects Android `Settings.Global.ANIMATOR_DURATION_SCALE == 0f` (`snap()` fallback).
- **Responsive Reflow:** 1-column list on `< 600dp` phones; 2-column grid + side `NavigationRail` on `>= 600dp` foldables/tablets (`widthIn(max = 1040.dp)`).
- **Functional Guarantees Preserved:** Real OkHttp streaming APK downloader, SHA-256 verifier, Android `PackageInstaller` silent updates (API 31+) & dynamic `context.packageName` self-update, WorkManager notifications, Demo Mode toggle, ShareSheet, Pull-to-Refresh, and all `Modifier.testTag(...)` hooks.
