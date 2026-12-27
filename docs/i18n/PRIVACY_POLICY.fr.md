# Politique de confidentialité — LaneDeck

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh)  
**Adresse enregistrée :** 89 Queens Head Road, Birmingham, Royaume-Uni  
**E-mail de contact :** maanindersinghsidhu@gmail.com  
**ID du paquet :** `com.northfield.lanedeck`

## 1. Architecture locale et hors ligne
LaneDeck est conçu pour fonctionner entièrement hors ligne au bord de la bâche ou du bassin, sans nécessiter de compte obligatoire. Les séries d'entraînement, les enregistrements de tests de vitesse critique de nage (CSS), les scores SWOLF et les préférences d'affichage sont stockés localement sur votre appareil dans une base de données Room SQLite chiffrée au repos et via Jetpack DataStore. Nous ne collectons aucune analyse, télémétrie comportementale ou identifiant publicitaire tiers.

## 2. Connexion Google facultative et synchronisation cloud
Si vous choisissez de vous connecter via Google Credential Manager dans l'écran Pro et Synchronisation :
- L'authentification utilise l'isolation des locataires de Google Identity Platform (`lane-deck-fw42h`).
- Votre identifiant (UID) et votre e-mail sont utilisés exclusivement pour cloisonner vos documents privés au sein de notre base de données Cloud Firestore nommée `lane-deck`, protégée par des règles de sécurité strictes.
- Vous pouvez vous déconnecter à tout moment ; vos séries locales restent accessibles hors ligne.

## 3. OCR de tableau d'entraîneur facultatif (Firebase AI Logic)
Lorsqu'un utilisateur Pro appuie sur **Importer dans la série** sur une note de tableau ou une photo d'entraînement jointe, l'image sélectionnée et les abréscriptions sont transmises de manière sécurisée (TLS) à Firebase AI Logic (`gemini-2.5-flash`) strictement pour analyser et structurer les blocs d'entraînement de votre fiche. Les images ne sont jamais vendues, utilisées à des fins publicitaires ou analysées en arrière-plan. En cas de hors ligne ou de non-configuration, LaneDeck utilise son analyseur déterministe local sur l'appareil.

## 4. Facturation Google Play
Les abonnements (`lanedeck_pro_monthly`, `lanedeck_pro_yearly`) et les achats à vie (`lanedeck_pro_lifetime`) sont traités exclusivement via Google Play Billing Library v8. Northfield Software LTD ne reçoit ni ne stocke jamais les détails de votre carte bancaire.

## 5. Exportations et autorisations
- `POST_NOTIFICATIONS` et `FOREGROUND_SERVICE_SPECIAL_USE` : utilisés exclusivement lorsque vous lancez la notification active du minuteur de départ au bord du bassin.
- Les exportations CSV, JSON et les PDF plastifiés d'entraînement sont enregistrés dans des fichiers locaux accessibles ou affichés pour un partage explicite ; les tableurs neutralisent les préfixes de formules CSV par sécurité.

## 6. Suppression des données et support
Pour demander la suppression de séries synchronisées dans le cloud ou pour toute question relative à la confidentialité, contactez `maanindersinghsidhu@gmail.com` ou écrivez à Northfield Software LTD, 89 Queens Head Road, Birmingham, Royaume-Uni.
