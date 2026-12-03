# 🌙 MoonSaver

Application Android (Android 8 à 14, optimisée pour **Android 10**) qui surveille et protège la batterie.
Langues : **Français, English, 繁體中文** (choix dans Réglages, ou langue du système).

## Fonctions

| Écran | Ce qu'il fait |
|---|---|
| **Batterie** | Jauge animée, autonomie ou temps de charge, estimation d'Android, température, tension, courant instantané et moyen, puissance, vitesse en %/h, charge restante (mAh), énergie restante (Wh), source d'alimentation, puissance du chargeur et type de charge (lente/normale/rapide), état Android, technologie, **session en cours** (durée, variation, mAh, vitesse), **santé estimée**, capacité, cycles. |
| **Historique** | Courbes du niveau, de la température, du courant et de la tension (24 h / 7 j / 30 j), statistiques (décharge et charge moyennes, recharges, temps sur chargeur, températures max et moyenne) et **journal des sessions** de charge/décharge. |
| **Applis** | Classement des applications selon leur impact estimé (temps d'écran + données réseau). |
| **Optimiser** | **Mode veille**, Mode Éco, alertes de fin de charge et de surchauffe, réglages rapides, arrêt des processus en arrière-plan, conseils. |
| **Réglages** (⚙ en haut à droite) | Langue, **Mode actif et widget**, **activation/désactivation de chaque information**, fréquence des relevés (15/30/60 min), capacité d'origine, **mise à jour depuis GitHub**. |

### Mode veille
À activer dans **Optimiser**, toute la journée ou sur une plage horaire (23 h → 7 h par défaut) :
- ferme les applications en arrière-plan quand l'écran est éteint ;
- option **Ne pas déranger** (alarmes uniquement) pour que les notifications ne rallument plus l'écran ; le réglage précédent est restauré à la fin de la plage.

### Mode actif et widget
À activer dans **Réglages → Mode actif et widget**. MoonSaver reste actif même après fermeture :
- **widget d'écran d'accueil** (jauge + état + éléments choisis), ajoutable en un geste ;
- **notification discrète** (sans son ni vibration) et **pourcentage dans la barre d'état** ;
- éléments affichés au choix, marqués 🍃 *léger* ou ⚡ *mesure du courant* ;
- 3 fréquences : **Économe** (seulement aux changements de batterie, recommandé), **Équilibré** (30 s), **Temps réel** (5 s) — toujours en pause écran éteint ;
- bouton **« Réglage le plus économe »** ; relance automatique après redémarrage ou mise à jour.

Même sans Mode actif, le widget se met à jour à chaque relevé (15 min).
Deux widgets dans la liste : **MoonSaver – Batterie** (3×1) et **MoonSaver mini** (1×1, jauge seule).

### Notifications sur la montre (Garmin vívoactive 5…)
Réglages → **Notifications téléphone et montre** : fin de charge, surchauffe, batterie faible, branchement/débranchement, paliers de 10 %, bouton **Envoyer un test**.
Dans Garmin Connect : Menu → Paramètres → Notifications → Notifications des applications → activer **MoonSaver**.
La notification permanente du Mode actif n'est pas transmise aux montres ; ce sont ces alertes ponctuelles qui le sont.
Garmin Connect respecte le mode Ne pas déranger du téléphone : si le Mode veille l'active, la montre ne vibre pas pendant la plage horaire.

### Faible consommation en veille
Aucun service permanent. Un relevé toutes les 15 min (ou 30/60), regroupé par Android avec les autres tâches. Vérifications plus fréquentes uniquement chargeur branché. Les mesures en direct s'arrêtent dès que l'appli n'est plus à l'écran.

## Obtenir l'APK avec GitHub

1. Créez un dépôt **public** sur github.com (par ex. `MoonSaver`).
2. **Add file → Upload files**, glissez **tout le contenu** du dossier `MoonSaver` (y compris le dossier caché `.github`), puis **Commit changes**.
   - Si `.github` n'est pas envoyé : **Add file → Create new file**, nom `.github/workflows/build.yml`, collez le contenu du fichier.
3. Onglet **Actions** : la compilation démarre seule (≈ 5 min). Téléchargez **MoonSaver-apk** sur l'exécution terminée.

## Publier une mise à jour (pour la mise à jour depuis l'appli)

1. Modifiez le code et envoyez-le sur GitHub.
2. **Releases → Draft a new release → Choose a tag**, tapez par ex. `v1.2.0`, puis **Publish release**.
3. GitHub Actions compile et attache automatiquement `MoonSaver.apk` à la Release (≈ 5 min).
4. Dans l'appli : **Réglages → Mise à jour → Rechercher une mise à jour → Télécharger et installer**.

Le nom du dépôt est inscrit automatiquement dans l'APK au moment de la compilation ; il reste modifiable dans Réglages.
Le dépôt doit être **public** (l'API GitHub ne donne pas accès aux Releases privées sans identifiant).

## Autorisations demandées au besoin
- **Accès aux données d'utilisation** (Applis) · **Modifier les paramètres système** (Mode Éco)
- **Accès « Ne pas déranger »** (Mode veille) · **Installer des applications** (mise à jour)
- **Notifications** (Android 13+) · **Internet** (uniquement pour la mise à jour)

## Limites (imposées par Android)
- La consommation exacte en mAh par application n'est pas accessible aux applis ordinaires : elle est **estimée**.
- Courant moyen, énergie restante, puissance du chargeur et estimation d'Android dépendent du téléphone ; « — » s'affiche s'ils ne sont pas fournis.
- Android 10 ne permet plus aux applis de couper le Wi-Fi, le Bluetooth ou d'activer l'économiseur : MoonSaver ouvre les réglages correspondants.
- Sur certains téléphones (Xiaomi, Huawei, Samsung…), désactivez l'optimisation de batterie *pour MoonSaver* si les relevés sont trop espacés.

## Technique
Kotlin · Jetpack Compose (Material 3, thème sombre) · WorkManager · minSdk 26 / targetSdk 34.
Clé de signature `app/moonsaver.keystore` (mot de passe `moonsaver`) pour que les mises à jour s'installent par-dessus. Pour le Play Store, utilisez votre propre clé.
