# StudentHub

[![Android CI](https://github.com/KhaledKammoun/StudentHub/actions/workflows/android-ci.yml/badge.svg?branch=main)](https://github.com/KhaledKammoun/StudentHub/actions/workflows/android-ci.yml)

StudentHub est une application Android qui aide les étudiants à suivre leurs
matières et leurs tâches.

## Fonctions principales

- Ajouter, modifier et supprimer des matières et des tâches.
- Suivre les dates limites, les priorités et l'avancement des tâches.
- Chronométrer le temps consacré à une tâche.
- Consulter le temps travaillé cette semaine, par matière.
- Recevoir des rappels quotidiens pour les tâches à rendre aujourd'hui ou demain.
- Utiliser l'application en français ou en anglais.

## Technologies

Java, Android SDK et SQLite.

## Lancer le projet

Ouvrir le projet dans Android Studio, attendre la synchronisation Gradle, puis
lancer l'application sur un émulateur ou un téléphone Android.

## Lancer les tests

Les tests unitaires peuvent être lancés sans émulateur :

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Pour les tests de la base de données, démarrer un émulateur ou connecter un
téléphone avec le débogage USB, puis lancer :

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```
