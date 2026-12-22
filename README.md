# Mes marchés

Widget Android pour l'écran d'accueil, indépendant de Claude :

- **Bitcoin** en €, avec son évolution sur 6 mois et son plus haut historique (ATH)
- **S&P 500** en $, avec son évolution sur 6 mois et son ATH
- **Ouster** (OUST) en $

Le fond est vraiment transparent : ton fond d'écran apparaît derrière, où que tu places le widget. Le texte est blanc avec une ombre légère, comme les widgets Samsung.

- Les cours viennent de Yahoo Finance, sans clé ni compte.
- Le widget se met à jour environ toutes les 15 minutes (le minimum d'Android), ou quand tu appuies dessus.

## Obtenir l'APK

1. Dépose tout le contenu de ce dossier dans un dépôt GitHub, y compris le dossier `.github`.
2. Dans l'onglet **Actions** du dépôt, le travail « Construire l'APK » démarre tout seul. Il prend environ 3 à 5 minutes.
3. Une fois terminé (coche verte), ouvre-le et télécharge **MesMarches-apk** en bas de la page. C'est un fichier .zip qui contient `app-debug.apk`.

## L'installer sur le téléphone

1. Copie `app-debug.apk` sur le téléphone et ouvre-le.
2. Android demande d'autoriser l'installation d'applis inconnues pour l'appli qui ouvre le fichier (Mes fichiers, Chrome…) : accepte.
3. Ajoute le widget : appui long sur l'écran d'accueil, puis **Widgets**, puis **Mes marchés**.

Chaque nouvelle construction est signée avec une clé de test différente. Pour installer une nouvelle version, désinstalle d'abord l'ancienne.

## Modifier

- Les symboles suivis : `UpdateWorker.java` (`BTC-EUR`, `^GSPC`, `OUST`)
- Le texte et les couleurs : `res/layout/widget_markets.xml` et `res/values/styles.xml`
