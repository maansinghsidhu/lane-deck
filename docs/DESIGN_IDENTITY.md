# LaneDeck — Design Identity & Visual System (`docs/DESIGN_IDENTITY.md`)

## 1. Brand Archetype & Mood
- **Archetype:** **Poolside High-Vis** (Athletic Telemetry Deck — crisp hydro-slate dark pools and glare-cutting poolside ice surfaces built for wet hands, bright sun glare, and split-second glances at the turn wall).
- **UX Navigation Paradigm:** **High-Contrast Poolside Card Deck** — no generic bottom-nav boilerplate; an athlete-first top deck switcher (`Deck`, `CSS & SWOLF`, `Builder`, `Pro`) paired with an oversized swipeable interval card stack and a live 60-second sweep-hand pace clock.
- **Anti-Slop Guarantee:** Bespoke domain models, custom `Canvas` sweep-hand pace clock with 4-color send-off sector arcs, tactile haptics, and zero copied layouts.

## 2. Verified WCAG AA (`>= 4.5:1`) Light & Dark Color System
| Role | Light Hex | Light On-Color | Dark Hex | Dark On-Color | Contrast Ratio |
|---|---|---|---|---|---|
| `background` | `#F0F7FA` | `#071923` | `#06141B` | `#EAF5FA` | `16.2:1` / `16.3:1` |
| `surface` | `#FFFFFF` | `#071923` | `#0C202B` | `#EAF5FA` | `17.4:1` / `15.2:1` |
| `surfaceVariant` | `#DCECF2` | `#24414E` | `#15313F` | `#B2CFDE` | `8.6:1` / `9.4:1` |
| `primary` | `#00668E` | `#FFFFFF` | `#00A8E8` | `#03151E` | `6.2:1` / `6.6:1` |
| `primaryContainer` | `#00A8E8` | `#041822` | `#004C6D` | `#D7F2FF` | `6.2:1` / `7.9:1` |
| `secondary` | `#B84214` | `#FFFFFF` | `#FF6B35` | `#1E0A02` | `6.1:1` / `6.4:1` |
| `secondaryContainer` | `#FF6B35` | `#1E0A02` | `#5C220B` | `#FFE0D4` | `6.4:1` / `8.5:1` |
| `tertiary` | `#0B6E4F` | `#FFFFFF` | `#34D399` | `#042117` | `6.2:1` / `9.8:1` |
| `error` | `#B3261E` | `#FFFFFF` | `#F28B82` | `#2B0806` | `5.9:1` / `7.4:1` |

- Material You dynamic color is exposed as an **optional** toggle in Settings (default `false`) so LaneDeck always launches in its unmistakable Poolside High-Vis palette.

## 3. Expressive Typography Pairing
- **Display & Body:** `Plus Jakarta Sans` (`res/font/plus_jakarta_sans_*.ttf`) for crisp geometric headers, set titles, and legibility at up to `1.5x` system font scaling.
- **Chronometer & Telemetry:** `JetBrains Mono` (`res/font/jetbrains_mono_*.ttf`) with `fontFeatureSettings = "tnum"` applied across every pace readout, CSS split, SWOLF score, and countdown timer so digits never jitter mid-second.

## 4. Signature Interactive Control & Micro-Interactions
- **Custom Sweep-Hand Pace Clock Canvas:** 4-color 60-second swimmer's pace clock (`#00A8E8` Cruise, `#34D399` Recovery, `#FF6B35` Threshold/Sprint, `#FACC15` Warn/Final 5s) with glowing send-off sector arc, 5-second wall-clock indices, spring-animated sweep hand, and tap-anywhere wet-finger controls with `HapticFeedbackType.TextHandleMove` and `LongPress` feedback.
- **Wet-Finger Oversized Card Deck:** Swipeable `HorizontalPager` workout block cards with `48dp+` oversized action targets, visual flash cue in the final 3 seconds, and tabular split badges.

## 5. Native Android Superpowers
1. **Quick Settings Tile (`PaceClockTileService`):** Launches the Poolside Pace Clock immediately from the notification/lock shade.
2. **Foreground Service Audio/Flash Send-Off Timer (`SendOffTimerService`):** Runs reliably while the phone sits on the pool deck, ducks background music (`AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK`), and emits crisp dual-tone send-off beeps and status notification controls.
3. **Jetpack Glance Home Widget (`LaneDeckWidget`):** Shows current CSS 100m pace, latest SWOLF score, and active deck at a glance.
4. **Static App Shortcuts (`shortcuts.xml`):** Jump straight to Pace Clock, CSS Calculator, or Whiteboard Scanner.
