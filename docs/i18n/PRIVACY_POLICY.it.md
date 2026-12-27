# Informativa sulla Privacy — LaneDeck

**Data di entrata in vigore:** 27-12-2026  
**Sviluppatore:** Northfield Software LTD (Maani Singh)  
**Indirizzo Registrato:** 89 Queens Head Road, Birmingham, Regno Unito  
**Email di Contatto:** maanindersinghsidhu@gmail.com  
**ID Pacchetto:** `com.northfield.lanedeck`

## 1. Architettura Locale e Offline
LaneDeck è progettato per funzionare completamente offline a bordo vasca senza richiedere un account. I mazzi di allenamento, le voci dei test CSS (Critical Swim Speed), i log di bracciata SWOLF e le preferenze di visualizzazione sono memorizzati localmente sul dispositivo in un database Room SQLite crittografato e in Jetpack DataStore. Non raccogliamo dati analitici, telemetria comportamentale o identificativi pubblicitari di terze parti.

## 2. Accesso Google Opzionale e Sincronizzazione Cloud
Se si sceglie di accedere tramite Google Credential Manager all\'interno della schermata Pro e Sincronizzazione:
- L\'autenticazione utilizza l\'isolamento dei tenant di Google Identity Platform (`lane-deck-fw42h`).
- Il tuo UID e la tua email di accesso vengono utilizzati esclusivamente per delimitare i tuoi documenti privati all\'interno del nostro database Cloud Firestore denominato (`lane-deck`), protetto da regole di sicurezza con blocco dei tenant.
- È possibile disconnettersi in qualsiasi momento; i mazzi locali rimangono accessibili offline.

## 3. OCR Lavagna Allenatore Opzionale (Firebase AI Logic)
Quando un utente Pro tocca **Importa nel mazzo** su una nota della lavagna o su una foto di allenamento allegata, l\'immagine selezionata e il prompt di stenografia dell\'allenatore vengono inviati tramite TLS a Firebase AI Logic (`gemini-2.5-flash`) rigorosamente per analizzare i blocchi di allenamento strutturati per il tuo mazzo. Le immagini non vengono mai vendute, utilizzate per pubblicità o scansionate in background. Se offline o non configurato, LaneDeck ricorre al suo parser deterministico su dispositivo.

## 4. Fatturazione Google Play
Gli abbonamenti (`lanedeck_pro_monthly`, `lanedeck_pro_yearly`) e gli sblocchi a vita (`lanedeck_pro_lifetime`) sono elaborati esclusivamente da Google Play Billing Library v8. Northfield Software LTD non riceve né memorizza mai i dati della tua carta di pagamento.

## 5. Esportazioni e Autorizzazioni
- `POST_NOTIFICATIONS` e `FOREGROUND_SERVICE_SPECIAL_USE`: utilizzati esclusivamente quando si avvia la notifica attiva del timer di partenza a bordo vasca.
- Le esportazioni di fogli CSV, JSON e PDF plastificati per tavoletta vengono scritte su file con accesso limitato all\'app o mostrate per un\'esplicita condivisione da parte dell\'utente; i fogli di calcolo esportati neutralizzano i prefissi di formula CSV.

## 6. Cancellazione dei Dati e Supporto
Per richiedere la cancellazione dei mazzi sincronizzati nel cloud o porre domande sulla privacy, contattare `maanindersinghsidhu@gmail.com` o scrivere a Northfield Software LTD, 89 Queens Head Road, Birmingham, Regno Unito.
