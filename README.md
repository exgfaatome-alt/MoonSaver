# 🌙 MoonSaver

Application Android (Android 8 à 14, optimisée pour **Android 10**) qui surveille et protège la batterie.

## Fonctions

| Écran | Ce qu'il fait |
|---|---|
| **Batterie** | Jauge animée du niveau, autonomie ou temps de charge restant, température, tension, courant (mA), puissance (W), état Android, **santé estimée** (capacité mesurée ÷ capacité d'origine) et cycles estimés. |
| **Historique** | Courbes du niveau (zones de charge surlignées) et de la température sur 24 h / 7 j / 30 j, décharge moyenne en %/h, nombre de recharges, temps sur chargeur. |
| **Applis** | Classement des applications selon leur impact estimé (temps d'écran + données réseau). Toucher une appli ouvre sa fiche pour la forcer à s'arrêter ou limiter son activité. |
| **Optimiser** | Mode Éco en un geste (luminosité basse, écran éteint après 30 s, restauration ensuite), alerte de fin de charge réglable (80 % par défaut), alerte de surchauffe, raccourcis (économiseur, Wi-Fi, Bluetooth, GPS, thème sombre), arrêt des processus en arrière-plan, conseils personnalisés. |

### Faible consommation en veille
- Aucun service permanent, aucune notification persistante.
- Un relevé toutes les 15 minutes via WorkManager, regroupé par Android avec les autres tâches.
- Vérifications plus fréquentes **uniquement quand le chargeur est branché** (pour déclencher l'alerte au bon pourcentage).
- Les mesures en direct (toutes les 2 s) s'arrêtent dès que l'appli n'est plus à l'écran.

## Obtenir l'APK avec GitHub (sans rien installer)

1. Créez un dépôt sur github.com (par ex. `MoonSaver`).
2. **Add file → Upload files**, glissez **tout le contenu** du dossier `MoonSaver` (y compris le dossier caché `.github`), puis **Commit changes**.
   - Si le dossier `.github` n'est pas envoyé (dossier masqué), créez le fichier via **Add file → Create new file**, nommez-le `.github/workflows/build.yml` et collez-y le contenu du fichier fourni.
3. Ouvrez l'onglet **Actions** : la compilation démarre seule (≈ 5 min).
4. Cliquez sur l'exécution terminée (✅), puis téléchargez **MoonSaver-apk** en bas de page (fichier zip contenant `MoonSaver.apk`).
5. Copiez l'APK sur le téléphone et ouvrez-le (autorisez l'installation d'applications inconnues).

Astuce : créer un tag `v1.0.0` (onglet **Releases → Draft a new release**) publie l'APK directement dans une Release.

## Autorisations à accorder au premier lancement
- **Accès aux données d'utilisation** (écran Applis) : pour mesurer la consommation par application.
- **Modifier les paramètres système** (Mode Éco) : pour régler luminosité et délai de mise en veille.
- **Notifications** (Android 13+) : pour les alertes.

## Limites connues (imposées par Android)
- Android ne donne pas aux applications ordinaires la consommation exacte en mAh par application : MoonSaver l'**estime** à partir du temps d'écran et des données réseau.
- La santé est calculée à partir du compteur de charge du téléphone ; elle devient fiable après quelques charges. Si la capacité d'origine n'est pas détectée, saisissez-la dans **Optimiser**.
- Sur certains téléphones (notamment Xiaomi, Huawei, Samsung), désactivez l'optimisation de batterie *pour MoonSaver* si les relevés de l'historique sont trop espacés.

## Technique
Kotlin · Jetpack Compose (Material 3, thème sombre) · WorkManager · minSdk 26 / targetSdk 34.
La clé de signature `app/moonsaver.keystore` est une clé personnelle simple (mot de passe `moonsaver`) pour que les mises à jour s'installent par-dessus. Pour une publication sur le Play Store, utilisez votre propre clé.
