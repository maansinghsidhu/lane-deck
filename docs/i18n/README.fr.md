# LaneDeck (Français)

LaneDeck est une application de natation professionnelle conçue pour fonctionner hors ligne, idéale pour les nageurs de compétition, les groupes Masters et les entraîneurs. Elle associe une horloge de rythme de bassin à 4 couleurs, le calcul de la vitesse critique de nage (CSS), le suivi de l'efficacité des mouvements SWOLF et la gestion de séries tactiles résistantes à l'eau.

## Fonctionnalités principales

- **Horloge de rythme de bassin** : Chronographe analogique/numérique à 4 couleurs optimisé pour les bassins lumineux et l'utilisation en milieu aquatique.
- **Calculateur de vitesse critique de nage (CSS)** : Calcule instantanément vos allures de seuil par 100m à partir de tests de 400m et 200m.
- **Suivi SWOLF** : Comptage des mouvements et chronométrage d'intervalles en temps réel pour optimiser l'efficacité de nage.
- **Gestion de séries** : Gérez vos entraînements personnalisés et séries de répétitions sans être gêné par les éclaboussures.
- **Tuiles et widgets de raccourci** : Lancez l'horloge de rythme instantanément depuis le volet des notifications ou l'écran d'accueil.
- **OCR de tableau par IA** : Numérisez les tableaux d'entraîneurs hors ligne pour convertir les notes manuscrites en fiches d'entraînement structurées.
- **Double niveau de fonctionnalités** : Version gratuite hors ligne entièrement fonctionnelle avec option Pro pour la synchronisation cloud et les analyses avancées.

## Matrice des fonctionnalités

| Fonctionnalité | Niveau Gratuit | Niveau Pro |
| :--- | :---: | :---: |
| Horloge de rythme et raccourcis | Oui | Oui |
| Calculateur CSS & SWOLF | Oui | Oui |
| Gestion de séries | Oui | Oui |
| Scans OCR de tableau | Local uniquement | Amélioré par le cloud |
| Analyse d'intervalles avancée | De base | Complète |
| Synchro et sauvegarde cloud | Non | Oui |

## Instructions de compilation

1. Assurez-vous que le JDK 17 et le SDK Android 35 (`ANDROID_HOME`) sont configurés.
2. Exécutez la compilation de débogage :
   ```bash
   ./gradlew assembleFossDebug
   ```
3. Exécutez la vérification complète de contrôle qualité :
   ```bash
   powershell -ExecutionPolicy Bypass -File ../../scripts/verify-app.ps1 -AppSlug lane-deck
   ```

## Politique de confidentialité

LaneDeck est une application 100 % locale et hors ligne, sans télémétrie ni suivi publicitaire. Lisez la politique complète sur la [Politique de confidentialité de Northfield Software LTD](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#lane-deck).

## Licence

Copyright 2026 Northfield Software LTD. Sous licence Apache-2.0.
