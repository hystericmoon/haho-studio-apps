# Haho Store — Design System & Handoff (`DESIGN.md`)

**Visual Direction:** Material 3 Expressive + Native Liquid Glass (Android / Jetpack Compose)
**Product Archetype:** Personal Mobile App Store & Background Updater (Phone 1-col → Tablet/Foldable 2-col + Navigation Rail)

---

## 1. Color & Material Tokens (`ui/theme/Color.kt`, `Theme.kt`)

| Role | Dark Mode (Default) | Light Mode | Notes |
| --- | --- | --- | --- |
| Canvas Background | `#08090D` | `#F2F4F8` | Deep obsidian / crisp cool paper |
| Glass Surface Base | `#161922` (74–80% α) | `#FFFFFF` (78–86% α) | Smoked dark / luminous milky glass |
| Elevated Glass | `#1D2230` | `#E7ECF5` | Sub-cards, pills, chips |
| Primary Text | `#F4F7FC` | `#0D1321` | High contrast (> 13:1) |
| Secondary Text | `#AAB8CC` | `#3E4C63` | WCAG AA compliant (> 7:1) |
| Muted Text | `#8B99B0` | `#516077` | WCAG AA compliant (>= 5.2:1 on glass) |
| Primary Accent | `#6C9BFF` (`onAccent: #071022`) | `#2D64F0` (`onAccent: #FFFFFF`) | Primary CTAs, active optical lens |
| Success / Silent Ready | `#34D399` (`#0F2D24` fill) | `#0B8A61` (`#D6F6EA` fill) | SHA-256 verified, up to date, silent updates |
| New Release Pill | `#2DD4BF` (`#102E2C` fill) | `#0F766E` (`#CCFBF1` fill) | Releases within 7 days |
| Beta / Warning | `#FBBF24` (`#302410` fill) | `#B45309` (`#FEF3C7` fill) | Prereleases, Demo badge, Unknown Apps prompt |
| Danger / Error | `#F87171` (`#33161B` fill) | `#DC2626` (`#FEE2E2` fill) | Inline error banner, Retry pill, Uninstall |

### Ambient Backdrop Orbs (`LiquidGlassCanvasBackground`)
- Architectural grid: `28.dp` spacing, `0.75.dp` hairline (`3.6%` white dark / `4.5%` slate light).
- 3 Chromatic Glow Orbs blurred exclusively on the background layer via `Modifier.blur(52.dp)` (`RenderEffect`) on Android 12+ (API 31+), with radial gradient softness fallback on API 24–30:
  - Top-Left Cobalt: `#5386FF` (dark) / `#93C5FD` (light)
  - Mid-Right Orchid: `#9F7AEA` (dark) / `#D8B4FE` (light)
  - Bottom-Left Teal: `#2DD4BF` (dark) / `#99F6E4` (light)

---

## 2. Typography (`ui/theme/Type.kt`, `res/font/`)
Bundled locally via `res/font/` (zero runtime font download failures):
- **Display / App Title:** `Space Grotesk` Bold (`25–28.sp`, tight tracking `-0.65sp` to `-0.8sp`)
- **UI Body & Labels:** `Plus Jakarta Sans` Regular / Medium / SemiBold (`12–16.sp`)
- **Hashes & Checksums:** `JetBrains Mono` (`11.5.sp`)
- **Tabular Figures:** `fontFeatureSettings = "tnum"` enforced on all versions, byte sizes, download percentages, filter counts, timestamps, and update badges.

---

## 3. Shape & Spacing System (8dp Grid)
- **App Cards & Dialogs:** `28.dp` squircle (`RoundedCornerShape(28.dp)`)
- **Bottom Sheets:** `32.dp` top corners (`topStart = 32.dp, topEnd = 32.dp`) with luminous horizontal top specular rim
- **Sub-Cards (Changelog, SHA-256, Desktop Links, Settings Groups):** `22.dp` squircle
- **App Icon Badges:** `52.dp` (`16.dp` radius) on cards, `64.dp` (`18.dp` radius) in detail sheet
- **Controls (Search Bar, Filter Chips, CTA Pills, Floating Nav Pill):** Full capsule (`RoundedCornerShape(percent = 50)`)
- **Touch Targets:** Minimum `48.dp` interactive height/size on all buttons, nav items, icon actions, and clear buttons.

---

## 4. Motion & Tactile Feedback (`ui/components/LiquidGlass.kt`)
- **Spring Press-Swell:** `spring(dampingRatio = 0.65f, stiffness = 420f)` scaling pressed targets to `0.96f` (cards `0.985f`).
- **Floating Nav Optical Lens:** `animateDpAsState` sliding capsule with `expressiveSpring()`.
- **Reduced Motion:** `rememberReducedMotion()` checks Android `Settings.Global.ANIMATOR_DURATION_SCALE == 0f` and snaps transitions to `0ms` / `snap()`.
- **Haptics (`rememberHahoHaptics`):**
  - `tap()` on CTA buttons, copy actions, and share sheet trigger
  - `selection()` on tab switches, filter chips, segmented selectors, and switches
  - `success()` (`CONFIRM` on API 30+) on completed app installs/updates

---

## 5. Responsive Breakpoints & Component Map
- **Compact (`< 600.dp`, Phone — verified 390dp-safe):**
  - 1-column vertical grid, bottom clearance `116.dp`, centered `284.dp` Floating Liquid Glass Bottom Nav Pill above `navigationBarsPadding()`.
- **Medium / Expanded (`>= 600.dp`, Tablet / Foldable):**
  - Left `NavigationRail` + 2-column `LazyVerticalGrid` (`widthIn(max = 1040.dp)`), full-span headers/banners via `GridItemSpan(maxLineSpan)`.
- **Core Modules:**
  - `ui/components/LiquidGlass.kt` — `Modifier.liquidGlass`, `LiquidGlassCanvasBackground`, `springClickable`, `HahoHaptics`, `rememberReducedMotion`
  - `ui/components/AppStoreCard.kt` — Two-zone modular card, `InlineInstallErrorBanner`, `AppStoreCardSkeleton`, `VersionPill`, `NewReleasePill`, `BetaPill`
  - `ui/components/AppActionButton.kt` — Stateful CTA pill (Install / Update / Open / Links / Queued / Cancelable Download Ring / Verifying / Installing / Retry)
  - `ui/sheets/AppDetailBottomSheet.kt` — ShareSheet button, Silent-Update badge, Verified SHA-256 copy card, screenshots carousel, changelog, desktop links, Uninstall
  - `ui/sheets/SettingsBottomSheet.kt` — Check now, background frequency (WorkManager), Wi-Fi only, silent update status, Unknown Apps onboarding, Theme switcher, Demo Mode
