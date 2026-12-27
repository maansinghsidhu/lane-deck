# LaneDeck — Guida e Panoramica

LaneDeck è un\'applicazione professionale di nuoto orientata alla modalità offline, progettata specificamente per nuotatori agonistici, squadre Masters e allenatori di nuoto. Combina un orologio a lancette a scorrimento a 4 colori a bordo vasca, il calcolo della Velocità Critica di Nuoto (CSS), il tracciamento dell\'efficienza di bracciata SWOLF e la gestione dei set di allenamento con tocco bagnato.

## Caratteristiche Principali

- **Orologio Passo a Bordo Vasca**: Timer analogico/digitale a 4 colori ottimizzato per ambienti piscina luminosi e utilizzo con mani bagnate.
- **Calcolatore CSS (Critical Swim Speed)**: Calcola istantaneamente il passo soglia sui 100m partendo da test sui 400m e 200m.
- **Tracciatore SWOLF**: Conteggio delle bracciate in tempo reale e cronometraggio degli intervalli per l\'ottimizzazione del golf natatorio.
- **Gestore Set a Tondo**: Gestisci allenamenti di nuoto personalizzati e serie di ripetizioni senza difficoltà con le mani bagnate.
- **Tile Impostazioni Rapide e Widget**: Avvia istantaneamente l\'orologio passo dalla tendina delle notifiche o dalla schermata iniziale.
- **OCR Lavagna Gemini**: Scansiona offline le lavagne degli allenatori per convertire la grafia in set digitali strutturati.
- **Doppio Livello di Sconto (Free/Pro)**: Livello gratuito offline completamente funzionante con aggiornamento Pro opzionale per sincronizzazione cloud e analisi avanzate.

## Matrice delle Funzionalità

| Funzionalità | Livello Free | Livello Pro |
| :--- | :---: | :---: |
| Orologio passo e Tile bordo vasca | Sì | Sì |
| Calcolatore CSS & SWOLF | Sì | Sì |
| Gestione Set Allenamento | Sì | Sì |
| Scansioni OCR Lavagna | Solo Locale | Cloud Avanzato |
| Analisi Avanzate Intervalli | Base | Completa |
| Sincronizzazione & Backup Cloud | No | Sì |

## Istruzioni di Compilazione

1. Assicurarsi che JDK 17 e Android SDK 35 (`ANDROID_HOME`) siano configurati.
2. Eseguire la build di debug:
   ```bash
   ./gradlew assembleFossDebug
   ```
3. Eseguire i test di QA e verifica:
   ```bash
   powershell -ExecutionPolicy Bypass -File ../../scripts/verify-app.ps1 -AppSlug lane-deck
   ```

## Informativa sulla Privacy

LaneDeck è un\'app al 100% offline-first senza telemetria o tracciamento. Leggi l'informativa completa su [Northfield Software LTD Privacy Policy](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lane-deck).

## Licenza

Copyright 2026 Northfield Software LTD. Concesso in licenza secondo i termini della Licenza Apache-2.0.
