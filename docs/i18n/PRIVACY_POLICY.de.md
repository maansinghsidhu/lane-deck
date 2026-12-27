# Datenschutzrichtlinie — LaneDeck

**Gültig ab:** 27. Dezember 2026  
**Entwickler:** Northfield Software LTD (Maani Singh)  
**Registrierte Adresse:** 89 Queens Head Road, Birmingham, UK  
**Kontakt-E-Mail:** maanindersinghsidhu@gmail.com  
**Paket-ID:** `com.northfield.lanedeck`

## 1. Lokale und Offline-Architektur
LaneDeck ist so konzipiert, dass es vollständig offline am Beckenrand ohne zwingende Kontoerstellung funktioniert. Trainingssets, CSS-Testergebnisse (Critical Swim Speed), SWOLF-Werte und Anzeigeeinstellungen werden lokal auf deinem Gerät in einer verschlüsselten Room SQLite-Datenbank und im Jetpack DataStore gespeichert. Wir erheben keinerlei Analysen, Verhaltens-Telemetrie oder Werbe-IDs von Drittanbietern.

## 2. Optionaler Google-Login & Cloud-Synchronisierung
Wenn du dich über den Google Credential Manager im Pro- und Sync-Bildschirm anmeldest:
- Die Authentifizierung nutzt die Mandantenisolierung der Google Identity Platform (`lane-deck-fw42h`).
- Deine Nutzer-ID (UID) und E-Mail-Adresse werden ausschließlich dazu verwendet, deine privaten Dokumente innerhalb unserer benannten Cloud Firestore-Datenbank (`lane-deck`) zu schützen, abgesichert durch strenge Sicherheitsregeln.
- Du kannst dich jederzeit abmelden; deine lokalen Trainingssets bleiben offline uneingeschränkt zugänglich.

## 3. Optionales Trainer-Whiteboard-OCR (Firebase AI Logic)
Wenn ein Pro-Nutzer auf **In Deck importieren** bei einer Whiteboard-Notiz oder einem angehängten Trainingsfoto tippt, werden das ausgewählte Bild und der Trainer-Hinweis per TLS verschlüsselt an Firebase AI Logic (`gemini-2.5-flash`) gesendet – ausschließlich zur Analyse und Strukturierung deiner Trainingsblöcke. Bilder werden niemals verkauft, für Werbung verwendet oder im Hintergrund gescannt. Bei Offline-Nutzung oder fehlender Konfiguration greift LaneDeck auf einen lokalen, deterministischen Parser auf dem Gerät zurück.

## 4. Google Play Abrechnung
Abonnements (`lanedeck_pro_monthly`, `lanedeck_pro_yearly`) und lebenslange Freischaltungen (`lanedeck_pro_lifetime`) werden ausschließlich über die Google Play Billing Library v8 abwickelt. Northfield Software LTD erhält oder speichert zu keinem Zeitpunkt deine Zahlungskartendaten.

## 5. Exporte und Berechtigungen
- `POST_NOTIFICATIONS` und `FOREGROUND_SERVICE_SPECIAL_USE`: Werden ausschließlich verwendet, wenn du die aktive Abgangs-Timer-Benachrichtigung am Beckenrand startest.
- CSV-, JSON- und laminierte Kickboard-PDF-Exporte werden in zugänglichen lokalen Dateien gespeichert oder zur expliziten Freigabe angezeigt; Tabellenkalkulationen neutralisieren CSV-Formelpräfixe zur Sicherheit.

## 6. Datenlöschung und Support
Um die Löschung von Cloud-synchronisierten Trainingssets zu beantragen oder Datenschutzfragen zu stellen, kontaktiere `maanindersinghsidhu@gmail.com` oder schreibe an Northfield Software LTD, 89 Queens Head Road, Birmingham, UK.
