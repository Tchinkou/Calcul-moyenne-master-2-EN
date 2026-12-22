# Ma Moyenne

Application Android pour calculer sa moyenne de semestre. Elle marche sans Internet et garde toutes les notes sur le téléphone.

## Installer

1. Télécharger `Ma-Moyenne.apk` depuis ce dépôt, sur le téléphone.
2. Ouvrir le fichier et autoriser l'installation depuis cette source si Android le demande.

Android 7.0 ou plus récent.

## Fonctions

- Plusieurs utilisateurs, chacun avec ses semestres et ses modules
- Coefficient et répartition examen / CA réglables pour chaque module
- Moyenne recalculée à chaque note saisie
- Sauvegarde et restauration dans un fichier

## Calcul

- Note du module = % examen × note d'examen + % CA × note de CA
- Moyenne = Σ(coef × note du module) / Σ coef

Un module dont une note manque n'entre pas dans le calcul : la moyenne est alors indiquée comme provisoire.

## Modifier

Toute l'application est dans `app/assets/index.html` (il s'ouvre aussi dans un navigateur). `MainActivity.java` gère le stockage du téléphone. `build.sh` compile l'APK ; il faut augmenter `VERSION_CODE` à chaque nouvelle version et signer avec la même clé.
