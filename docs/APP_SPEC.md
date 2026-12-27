# LaneDeck (`lane-deck`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #24 of 150 (Wave 1 · Position #24/30)
- **Package ID:** `com.northfield.lanedeck`
- **Google Play Title (`<= 30` chars):** `LaneDeck: Swim CSS & SWOLF`
- **Cluster & Pillar:** `C2` — Endurance Sports, Precision Athletics, Climbing, Cycling & Dive Logs (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **91/100**
- **Firebase Blaze Project:** `fleet-02-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `lane-deck-fw42h`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `lane-deck`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lane-deck`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** High-contrast poolside CSS clock, SWOLF tracker & interval deck.
- **Competitor Gap Verified:** MySwimPro and Swim.com face widespread Play Store backlash over $100+/yr paywalls locking basic drill sets and analytics, Android/Wear OS sync drops that lose lap data, and cluttered interfaces unusable with wet hands or poolside glare without a smartwatch.
- **Primary ASO Keyword:** `swim interval timer`
- **Secondary ASO Keywords:** `critical swim speed`, `SWOLF calculator`, `poolside interval clock`, `swim workout timer offline`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **High-Contrast Poolside Card Deck**
- **Design Archetype:** Poolside High-Vis
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F0F7FA` · Dark Surface: `#06141B`
  - Primary Accent: `#00A8E8` · Secondary Accent: `#FF6B35`
- **Typography Pairing:** JetBrains Mono (tabular clock) + Plus Jakarta Sans (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Custom Sweep-Hand Pace Clock Canvas (4-color 60-second swimmer's pace clock with high-visibility send-off sector arcs and wet-finger oversized card swipe)
- **Native Android Superpower:** Quick Settings Tile (Instant Poolside Pace Clock) + Foreground Service High-Contrast Audio/Flash Send-Off Timer with Media-Volume Ducking
- **Permissions Policy:** `android.permission.FOREGROUND_SERVICE`, `android.permission.POST_NOTIFICATIONS`

## 3. Core Pure-Kotlin Domain Engine
Computes Critical Swim Speed (CSS m/s = (D400 - D200) / (T400 - T200)) and pace per 100m/100yd, SWOLF efficiency score (strokes per length + seconds per length) across 25m/25yd/50m pools, send-off interval clock math (base CSS + zone offset), and structured workout block engine stored in Room (SwimSetDeckEntity, CssTestEntity, SwolfLogEntity).

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline CSS (400m/200m test) calculator and SWOLF stroke-efficiency calculator with zero login or ads
- High-contrast waterproof-friendly poolside set card deck with giant tap-anywhere send-off countdown clock and audio/visual beep cues
- Single active workout builder supporting Pyramid, Ladder, and CSS Threshold sets with text/CSV session export
- Quick Settings Tile to launch the high-visibility poolside pace clock directly from the lock/notification shade

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`lanedeck_pro_monthly`): `$4.99/mo`
  - Annual Subscription (`lanedeck_pro_yearly`): `$29.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`lanedeck_pro_lifetime`): `$54.99`
- **Pro Features:**
- AI Coach Whiteboard OCR-to-Set-Deck importer via Firebase AI Logic (gemini-2.5-flash) converting messy deck boards into timed interval cards
- Cloud backup & squad-template sync across phone and tablet via Firebase Auth and Cloud Firestore
- Printable laminated kickboard/lane-end PDF workout sheets and season SWOLF/CSS progress dossier
- Multi-stroke CSS/SWOLF longitudinal analytics matrix (Free, Back, Breast, Fly, IM) with custom pool-length conversion presets
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Coach Whiteboard & Printed Workout Scanner (gemini-2.5-flash): photographs a handwritten poolside coach whiteboard or PDF team practice sheet and outputs structured JSON warm-up, main-set, send-off interval, and CSS zone targets ready for the deck clock.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`swim_decks`, `css_history`, `swolf_sessions`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `android-qa-testing`
- `android-release-aso`
- `release-readiness-gate`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-css-swolf-calculator.yaml`
- `.maestro/02-poolside-set-deck-clock.yaml`
- `.maestro/03-whiteboard-ai-import-pro.yaml`
