# LaneDeck

LaneDeck is an offline-first professional swim companion app engineered for competitive swimmers, Masters squads, and swimming coaches. It combines a poolside 4-color sweep-hand pace clock, Critical Swim Speed (CSS) calculation, SWOLF stroke efficiency tracking, and wet-finger card set management.

## Features

- **Poolside Pace Clock**: Analog/digital 4-color sweep-hand timer optimized for bright pool decks and water-resistant use.
- **Critical Swim Speed (CSS) Calculator**: Instantly computes exact 100m threshold paces from 400m and 200m time trials.
- **SWOLF Tracker**: Real-time stroke counting and interval timing for swimming golf optimization.
- **Wet-Finger Set Deck**: Manage custom swim workouts and rep sets seamlessly without fumbling with water droplets.
- **Quick Settings Tile & Widgets**: Launch the pace clock instantly from your notification shade or homescreen.
- **Gemini Whiteboard OCR**: Scan coach workout whiteboards offline to convert handwriting into structured digital sets.
- **Dual-Tier Entitlement**: Fully functional free offline tier with optional Pro upgrade for cloud sync and advanced analytics.

## Dual-Tier Feature Matrix

| Feature | Free Tier | Pro Tier |
| :--- | :---: | :---: |
| Poolside Pace Clock & Tile | Yes | Yes |
| CSS & SWOLF Calculator | Yes | Yes |
| Wet-Finger Set Deck | Yes | Yes |
| Whiteboard OCR Scans | Local Only | Cloud Enhanced |
| Advanced Interval Analytics | Basic | Full |
| Cloud Sync & Backup | No | Yes |

## Build Instructions

1. Ensure JDK 17 and Android SDK 35 (`ANDROID_HOME`) are configured.
2. Run debug build:
   ```bash
   ./gradlew assembleFossDebug
   ```
3. Run full QA and verification:
   ```bash
   powershell -ExecutionPolicy Bypass -File ../../scripts/verify-app.ps1 -AppSlug lane-deck
   ```

## Privacy Policy

LaneDeck is 100% offline-first with zero telemetry or tracking. Read the full privacy policy at [Northfield Software LTD Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lane-deck).

## License

Copyright 2026 Northfield Software LTD. Licensed under the Apache-2.0 License.
