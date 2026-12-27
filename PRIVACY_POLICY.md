# Privacy Policy — LaneDeck

**Effective Date:** 2026-12-27  
**Developer:** Northfield Software LTD (Maani Singh)  
**Registered Address:** 89 Queens Head Road, Birmingham, UK  
**Contact Email:** maanindersinghsidhu@gmail.com  
**Package ID:** `com.northfield.lanedeck`

## 1. Local-First & Offline Architecture
LaneDeck is designed to run completely offline at the pool deck without requiring an account. Workout decks, Critical Swim Speed (CSS) test entries, SWOLF stroke logs, and display preferences are stored locally on your device in an encrypted-at-rest Room SQLite database and Jetpack DataStore. We do not collect analytics, behavioral telemetry, or third-party advertising identifiers.

## 2. Optional Google Sign-In & Cloud Squad Sync
If you choose to sign in via Google Credential Manager inside the Pro & Sync screen:
- Authentication uses Google Identity Platform tenant isolation (`lane-deck-fw42h`).
- Your signed-in UID and email are used solely to scope your private documents inside our named Cloud Firestore database (`lane-deck`), protected by tenant-locked security rules.
- You may sign out at any time; local decks remain accessible offline.

## 3. Optional Coach Whiteboard OCR (Firebase AI Logic)
When a Pro user taps **Import to Deck** on a whiteboard note or attached practice photo, the selected image and coach shorthand prompt are sent over TLS to Firebase AI Logic (`gemini-2.5-flash`) strictly to parse structured workout blocks for your deck. Images are never sold, used for advertising, or scanned in the background. If offline or unconfigured, LaneDeck falls back to its on-device deterministic parser.

## 4. Google Play Billing
Subscriptions (`lanedeck_pro_monthly`, `lanedeck_pro_yearly`) and lifetime unlocks (`lanedeck_pro_lifetime`) are processed exclusively by Google Play Billing Library v8. Northfield Software LTD never receives or stores your payment card details.

## 5. Exports & Permissions
- `POST_NOTIFICATIONS` and `FOREGROUND_SERVICE_SPECIAL_USE`: used solely when you start the active poolside send-off timer notification.
- CSV, JSON, and laminated kickboard PDF exports are written to app-scoped files or shown for explicit user sharing; exported spreadsheets neutralize CSV formula prefixes.

## 6. Data Deletion & Support
To request deletion of optional cloud-synced decks or ask privacy questions, contact `maanindersinghsidhu@gmail.com` or write to Northfield Software LTD, 89 Queens Head Road, Birmingham, UK.
