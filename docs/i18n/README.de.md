# LaneDeck (Deutsch)

LaneDeck ist eine professionelle Offline-Schwimm-App, entwickelt für Leistungsschwimmer, Masters-Gruppen und Trainer. Sie kombiniert eine 4-farbige Beckenrand-Pace-Clock, die Berechnung der kritischen Schwimmgeschwindigkeit (CSS), SWOLF-Effizienz-Tracking und eine wasserfeste, taktile Trainingsset-Verwaltung.

## Hauptfunktionen

- **Becken-Pace-Clock**: Analoger/digitaler 4-Farben-Intervalltimer, optimiert für helle Hallenbäder und den Einsatz am Wasser.
- **CSS-Rechner (Critical Swim Speed)**: Berechnet sekundenschnell deine Schwellen-Pace pro 100m aus 400m- und 200m-Zeittests.
- **SWOLF-Tracker**: Echtzeit-Zugzählung und Intervallmessung zur Optimierung der Schwimmgolf-Effizienz.
- **Trainingsset-Verwaltung**: Verwalte benutzerdefinierte Workouts und Wiederholungsserien problemlos ohne Probleme bei nassem Bildschirm.
- **Schnellstart-Kacheln & Widgets**: Starte die Pace-Clock sofort über die Benachrichtigungsleiste oder den Startbildschirm.
- **Whiteboard-KI-OCR**: Scanne Trainer-Whiteboards offline, um handschriftliche Notizen in strukturierte digitale Sätze zu konvertieren.
- **Zweistufiges Modell**: Voll funktionsfähige, werbefreie Offline-Gratisversion mit optionalem Pro-Upgrade für Cloud-Sync und erweiterte Analysen.

## Funktionsmatrix

| Funktion | Free-Stufe | Pro-Stufe |
| :--- | :---: | :---: |
| Pace-Clock & Widgets | Ja | Ja |
| CSS- & SWOLF-Rechner | Ja | Ja |
| Trainingsset-Verwaltung | Ja | Ja |
| Whiteboard-OCR-Scans | Nur lokal | Cloud-erweitert |
| Erweiterte Intervallanalysen | Basis | Vollständig |
| Cloud-Sync & Backup | Nein | Ja |

## Build-Anleitung

1. Stelle sicher, dass JDK 17 und Android SDK 35 (`ANDROID_HOME`) konfiguriert sind.
2. Führe den Debug-Build aus:
   ```bash
   ./gradlew assembleFossDebug
   ```
3. Führe die vollständige QA-Verifizierung aus:
   ```bash
   powershell -ExecutionPolicy Bypass -File ../../scripts/verify-app.ps1 -AppSlug lane-deck
   ```

## Datenschutzrichtlinie

LaneDeck ist zu 100 % lokal und offline ausgelegt, ohne Telemetrie oder Tracking. Lies die vollständige Richtlinie unter [Datenschutzrichtlinie von Northfield Software LTD](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lane-deck).

## Lizenz

Copyright 2026 Northfield Software LTD. Lizenziert unter der Apache-2.0-Lizenz.
