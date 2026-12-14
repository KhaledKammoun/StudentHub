# Tests StudentHub

Ce document indique ce qui est vérifié automatiquement et ce qu'il reste à
tester dans l'application.

| Test | Résultat attendu | Automatisé |
|---|---|---|
| Hacher deux fois le même mot de passe | Les deux valeurs sont différentes ; le bon mot de passe est accepté et un mauvais est refusé. | Oui, test unitaire |
| Vérifier les champs du formulaire | Les champs obligatoires vides, les valeurs trop courtes et les mots de passe différents sont refusés. | Oui, test unitaire |
| Vérifier une adresse e-mail | Les formats valides sont acceptés et les formats invalides sont refusés. | Oui, test instrumenté |
| Gérer un utilisateur | Créer le compte, le retrouver, modifier ses informations, puis le supprimer. | Oui, test instrumenté |
| Gérer une matière | Ajouter la matière, la lire, la modifier, puis la supprimer. | Oui, test instrumenté |
| Gérer une tâche | Ajouter la tâche, la lire, la modifier, puis la supprimer. | Oui, test instrumenté |
| Se connecter avec le bon mot de passe | L'utilisateur est reconnu. | Oui, test instrumenté |
| Se connecter avec un mauvais mot de passe | La connexion échoue. | Oui, test instrumenté |
| Se connecter avec une adresse inconnue | La connexion échoue. | Oui, test instrumenté |
| Saisir l'adresse avec une casse différente | Le compte est tout de même retrouvé. | Oui, test instrumenté |
| Mettre à jour une base en version 7 | Les mots de passe sont hachés et les informations des utilisateurs sont conservées. | Oui, test instrumenté |
| Mettre à jour une base en version 8 | La table des sessions de travail est créée et les informations des tâches sont conservées. | Oui, test instrumenté |
| Démarrer, mettre en pause et terminer une tâche | Le statut et le temps enregistré sont corrects ; le temps est conservé après une pause. | Oui, test instrumenté |
| Démarrer le chronomètre d'une autre tâche | Le chronomètre précédent est mis en pause et un seul reste actif. | Oui, test instrumenté |
| Calculer et afficher le temps écoulé | Les durées s'affichent en minutes, puis en heures si nécessaire. | Oui, test unitaire |
| Consulter le temps travaillé cette semaine | Le total et le temps par matière ne comptent que les sessions de l'utilisateur commencées depuis lundi. | Oui, test instrumenté |
| Chercher les tâches à rappeler | Seules les tâches non terminées de l'utilisateur, dues aujourd'hui ou demain, sont retenues. | Oui, test instrumenté |
| Activer les rappels sans autorisation de notification | Les rappels restent désactivés et l'application propose d'ouvrir ses paramètres. | Non, à vérifier sur Android 13+ |
| Désactiver les rappels | Le travail périodique est annulé et aucun nouveau rappel n'est envoyé. | Non, à vérifier dans l'application |
| Vérifier le message affiché lors d'une connexion refusée | Le même message est affiché pour un mauvais mot de passe et une adresse inconnue. | Non, à vérifier dans l'application |

Les tests de connexion vérifient le service utilisé par l'écran de connexion.
Ils ne simulent pas les clics dans l'interface.

## Lancer les tests

Depuis le dossier du projet, dans PowerShell, lancer les tests unitaires :

```powershell
.\gradlew.bat testDebugUnitTest
```

Pour les tests instrumentés, démarrer un émulateur ou connecter un téléphone
avec le débogage USB activé, puis lancer :

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

Pour lancer les deux groupes à la suite :

```powershell
.\gradlew.bat testDebugUnitTest connectedDebugAndroidTest
```

Les tests instrumentés utilisent une base SQLite temporaire, supprimée à la
fin du test.
