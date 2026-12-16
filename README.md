# DietTracker

DietTracker est une application Android de suivi alimentaire développée en **Kotlin** avec **Jetpack Compose** dans le cadre d’un projet d’école d’ingénieurs. Elle permet de calculer les calories d’une portion, de les ajouter à un journal quotidien et de suivre son évolution en photos.

[Présentation de soutenance](Documentation/Soutenance-DietTracker.pptx) · [Installation](#installation) · [Tests unitaires](#tests-unitaires) · [Documentation](#documentation)

## Les quatre écrans

| Écran | Fonctionnalités |
| --- | --- |
| **Accueil** | Fixer un objectif, ajouter ou supprimer des aliments, saisir des calories manuellement et consulter le total restant. |
| **Produits** | Saisir un code-barres, rechercher le produit sur [Open Food Facts](https://world.openfoodfacts.org/) et calculer les calories pour une quantité en grammes. |
| **Progression** | Prendre des photos, les consulter par date, les agrandir et confirmer leur suppression. La galerie fonctionne hors ligne et sans compte. |
| **Profil** | Créer un compte avec confirmation par e-mail, se connecter, modifier son nom et sa photo, puis se déconnecter. |

## Essayer l’application

Au premier lancement, le journal contient trois aliments de démonstration. Le riz, le poulet et la pomme représentent **510 kcal** sur un objectif de **2 000 kcal**.

1. Dans **Accueil**, toucher **Ajouter une Banane**. Le total passe à 615 kcal et il reste 1 385 kcal.
2. Dans **Produits**, saisir `3017620422003` (Nutella 400 g), puis toucher **Rechercher**. Cette étape nécessite une connexion Internet.
3. Saisir une portion de **15 g**, toucher **Ajouter au journal**, puis revenir dans **Accueil** pour vérifier le nouveau total.

L’application multiplie les calories pour 100 g par le poids de la portion en grammes, puis divise le résultat par 100. Elle affiche une décimale et arrondit à l’entier lors de l’ajout au journal. Si la valeur énergétique est indisponible, l’application le signale et ne propose pas l’ajout.

## Installation

### Prérequis

- Android Studio avec le SDK Android 37 installé.
- JDK 21 pour reproduire l’environnement de compilation du projet.
- Un téléphone ou un émulateur sous Android 10 (API 29) ou une version ultérieure. Pour tester la prise de photos, utiliser un appareil avec une caméra disponible.

### Lancement dans Android Studio

```bash
git clone https://github.com/racime78/DietTracker.git
cd DietTracker
```

Ouvrir le dossier `DietTracker` dans Android Studio, attendre la synchronisation Gradle, sélectionner l’appareil cible puis lancer le module `app`. Le dépôt inclut le Gradle Wrapper.

Pour générer un APK de débogage depuis la racine du projet sous Windows, exécuter dans PowerShell

```powershell
.\gradlew.bat :app:assembleDebug
```

Gradle génère le fichier `app/build/outputs/apk/debug/app-debug.apk`. Sous macOS ou Linux, remplacer `.\gradlew.bat` par `sh ./gradlew` dans les commandes de ce guide.

## Données et stockage

| Données | Emplacement et durée de conservation |
| --- | --- |
| Journal et objectif | Le ViewModel les conserve en mémoire pendant une rotation de l’écran. Si Android arrête le processus, le journal et l’objectif reprennent leurs valeurs initiales au prochain lancement. |
| Photos de progression | L’application les enregistre dans son dossier privé `filesDir/progression`. Elle les exclut des sauvegardes Android et du transfert entre appareils. La désinstallation les efface. |
| Compte et photo de profil | Supabase Auth gère la connexion. L’application compresse la photo en JPEG, vérifie la limite de 5 Mo et l’envoie dans le compartiment `photos-profil` de Supabase Storage. |

> **Sur un téléphone partagé**, les photos de progression restent visibles dans l’application après déconnexion ou changement de compte.

### Utiliser son propre projet Supabase

Le client est configuré dans [ConnexionSupabase.kt](app/src/main/java/com/diettracker/app/ConnexionSupabase.kt). Pour utiliser une autre instance, renseigner son URL et sa clé publique cliente, activer l’authentification par e-mail et autoriser la redirection `diettracker://confirmation`. Le stockage doit permettre à chaque utilisateur connecté de lire et de remplacer son fichier `<identifiant>/profil.jpg` dans `photos-profil`.

## Architecture MVVM

[MainActivity.kt](app/src/main/java/com/diettracker/app/MainActivity.kt) gère la navigation entre les quatre écrans. Chaque écran possède son propre `ViewModel` et son propre `UiState`.

L’ajout d’un produit illustre la circulation des données dans l’application.

1. [EcranProduits.kt](app/src/main/java/com/diettracker/app/produits/EcranProduits.kt) transmet la saisie au ViewModel et affiche le chargement, le résultat ou l’erreur.
2. [ProduitsViewModel.kt](app/src/main/java/com/diettracker/app/produits/ProduitsViewModel.kt) lance la recherche avec une coroutine. [ProduitsUiState.kt](app/src/main/java/com/diettracker/app/produits/ProduitsUiState.kt) calcule les calories de la portion.
3. À la validation, `MainActivity` transmet l’aliment à [AccueilViewModel.kt](app/src/main/java/com/diettracker/app/accueil/AccueilViewModel.kt). Celui-ci met à jour son état avec `copy()`. Compose actualise alors les valeurs affichées.

## Tests unitaires

Le projet comprend **huit tests JUnit 4 dédiés aux ViewModel**, soit deux par écran. Ils s’exécutent localement sans téléphone ni connexion aux services externes.

| Classe de test | Comportements vérifiés |
| --- | --- |
| [AccueilViewModelTest](app/src/test/java/com/diettracker/app/accueil/AccueilViewModelTest.kt) | Addition des calories et réinitialisation du journal avec conservation de l’objectif |
| [ProduitsViewModelTest](app/src/test/java/com/diettracker/app/produits/ProduitsViewModelTest.kt) | Refus des lettres dans le code-barres et limite de cinq chiffres pour la quantité |
| [ProgressionViewModelTest](app/src/test/java/com/diettracker/app/progression/ProgressionViewModelTest.kt) | Changement de photo sélectionnée et fermeture de la vue agrandie |
| [ProfilViewModelTest](app/src/test/java/com/diettracker/app/profil/ProfilViewModelTest.kt) | Effacement du mot de passe au changement de mode et refus d’un mot de passe trop court à l’inscription |

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Le rapport HTML se trouve dans `app/build/reports/tests/testDebugUnitTest/index.html`. La caméra, le rendu des écrans et les échanges réels avec les services externes restent à vérifier sur appareil.

## Documentation

- [Diaporama de soutenance avec notes du présentateur](Documentation/Soutenance-DietTracker.pptx)
- [Fiche de repérage dans le code](Documentation/Fiches%20de%20Notes%20Kotlin/Fiche%20de%20Note%20Kotlin%209.pdf)
- [Premières maquettes](Documentation/Maquettes%20DietTracker.png) et [seconde planche](Documentation/Maquettes%20DietTracker%202.png)
- [Cahier des charges initial](Documentation/Cahier%20des%20Charges%20Appli%20Mobile%20Diet.pdf)

Les maquettes et le cahier des charges présentent les idées de départ. Le tableau des quatre écrans décrit les fonctionnalités de la version actuelle.

**Auteur** — Racime Houhou, projet universitaire de développement Android, décembre 2026.
