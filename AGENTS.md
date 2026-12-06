# AGENTS.md — Source de Vérité Principale (Oraknium)

> **RÈGLE CRITIQUE POUR L'AGENT IA :**
> Ce fichier est le point d'entrée obligatoire pour toute intervention sur **Oraknium** (`fr.antoinehory.divination`). Pour préserver la fenêtre de contexte et garantir un code cohérent, **ne lis pas l'intégralité du codebase à l'aveugle**. Consulte d'abord cet index et uniquement le fichier de documentation ou le Skill correspondant à ta tâche.

---

## 1. Index des Sources de Vérité

| Fichier | Rôle | Quand le lire / mettre à jour ? |
| :--- | :--- | :--- |
| [`AGENTS.md`](./AGENTS.md) | Règles globales, stack technique, skills, garde-fous | Au début de chaque tâche |
| [`docs/ARCHITECTURE.md`](./docs/ARCHITECTURE.md) | Structure Clean MVVM, Use Cases `domain/`, Room/DataStore, capteurs Tap/Shake, cartographie des fichiers | Avant de créer/modifier une classe ou l'architecture |
| [`docs/CODING_STANDARDS.md`](./docs/CODING_STANDARDS.md) | Standards Kotlin/Compose, Edge-to-Edge, Room migrations non-destructives, Hilt DI, R8 & tests | Avant d'écrire ou refactoriser du code |
| [`docs/DECISIONS.md`](./docs/DECISIONS.md) | Décisions techniques (ADR-001 à ADR-015) : Room, Use Cases, capteurs RESUMED, R8, AGP 9 / API 37, Oracle Engine | Lors d'un choix technique ou d'un arbitrage |
| [`ROADMAP.md`](./ROADMAP.md) | Roadmap modulaire Divination & Tirage de Runes Vikings (futur Tarot) | Avant d'implémenter le module divination / runes / tarot |
| [`docs/runes/RUNES_FUTHARK_REFERENCE.md`](./docs/runes/RUNES_FUTHARK_REFERENCE.md) | Référentiel des 24 runes de l'Ancien Futhark (endroit, renversée, mots-clés, géométrie XML) | Avant de coder les runes, textes ou SVG XML |
| [`docs/runes/RUNES_TIRAGES_ET_SYNTHESE.md`](./docs/runes/RUNES_TIRAGES_ET_SYNTHESE.md) | Types de tirages (1, 3, 5, 7 runes), emplacements et algorithme de synthèse | Avant de coder les tirages ou la synthèse runique |
| [`README.md`](./README.md) | Présentation d'Oraknium, fonctionnalités, stack et commandes Gradle | Lors d'un changement majeur de fonctionnalité ou de build |
| [`CHANGELOG.md`](./CHANGELOG.md) | Historique des versions (`1.0` → `2.7.0`) | À chaque nouvelle release |
| [`PLAY_STORE.md`](./PLAY_STORE.md) | Fiche Google Play Store (EN, FR, ES, PT) + notes de version multi-locales (`<= 500` car.) | Avant publication sur le Play Store |
| [`POLITIQUE_DE_CONFIDENTIALITE.md`](./POLITIQUE_DE_CONFIDENTIALITE.md) | Politique de confidentialité officielle (100 % hors-ligne, Room/DataStore local, zéro pub, zéro traceur) | En cas d'évolution touchant aux données ou permissions |

---

## 2. Protocole d'Économie de Contexte

1. **Ciblage chirurgical** : Utilise la cartographie dans [`docs/ARCHITECTURE.md`](./docs/ARCHITECTURE.md) pour ouvrir uniquement les fichiers concernés.
2. **Respect absolu des specs fonctionnelles** : Ne jamais altérer les 4 mini-jeux de base (*Magic 8-Ball*, *Coin Flip*, *Rock Paper Scissors*, *Dice Roll* avec *Dice Sets* verrouillables), les modes *Tap* / *Shake*, les statistiques/historique ni les préférences.
3. **Mise à jour continue** :
   - Dès qu'un fichier Kotlin est créé, déplacé ou supprimé, mets à jour la cartographie dans [`docs/ARCHITECTURE.md`](./docs/ARCHITECTURE.md).
   - Dès qu'une décision d'architecture est prise, ajoute une entrée dans [`docs/DECISIONS.md`](./docs/DECISIONS.md).
   - À chaque version livrée, mets à jour [`CHANGELOG.md`](./CHANGELOG.md) et [`PLAY_STORE.md`](./PLAY_STORE.md).

---

## 3. Skills Agentiques à Activer selon la Tâche

| Domaine d'intervention | Skill à activer | Chemin du Skill |
| :--- | :--- | :--- |
| **Insets & Affichage plein écran** (Barres système, gestion Edge-to-Edge, clavier IME) | `edge-to-edge` | `~/.android-studio/skills/edge-to-edge/SKILL.md` |
| **Performance UI Compose** (Stabilité 60 fps, recompositions, animations `graphicsLayer`) | `jetpack-compose-performance` | `~/.android-studio/skills/jetpack-compose-performance/SKILL.md` |
| **Audit ANR & Threading** (Room, DataStore, capteurs accéléromètre) | `anr-audit-and-fix` | `~/.android-studio/skills/anr-audit-and-fix/SKILL.md` |
| **UI Adaptative** (Portrait, Paysage, tablettes, pliables) | `adaptive` | `~/.android-studio/skills/adaptive/SKILL.md` |
| **Tests Unitaires & Instrumentés** (JUnit JVM, Room `MigrationTestHelper`, DAO) | `testing-setup` | `~/.android-studio/skills/testing-setup/SKILL.md` |

---

## 4. Stack Technique de Référence

- **Nom de l'application** : `Oraknium`
- **Package racine / Namespace** : `fr.antoinehory.divination`
- **SDK** : `minSdk = 29`, `targetSdk = 37`, `compileSdk = 37`
- **Version actuelle** : `2.7.0` (`versionCode = 11`)
- **Langage & Build** : Kotlin `2.2.10` (`jvmTarget = 11`, Kotlin intégré AGP 9), AGP `9.5.3`, Gradle `9.6.0`, KSP `2.3.13` (`ksp.useKSP2=true`), Version Catalog (`gradle/libs.versions.toml`)
- **UI & Thème** :
  - Jetpack Compose (BOM `2026.02.01`), Material 3, `core-ktx 1.19.1`, `lifecycle 2.11.1`, `activity-compose 1.13.0`, `navigation-compose 2.10.2`, Splash Screen Android 12+ (`core-splashscreen:1.2.0`).
  - Palette mystique Oraknium : fond violet profond (`#2B0757`), or (`#FFBF2A`), surface sombre (`#2A292E`).
  - Edge-to-Edge activé avant `super.onCreate()` (`enableEdgeToEdge` + `isNavigationBarContrastEnforced = false`).
  - **5 locales** maintenues dans le repo (`values/` [EN], `values-fr`, `values-es`, `values-de`, `values-pt`) — traduction des autres langues déléguée à la Google Play Console (Gemini).
- **DI, Persistance & Capteurs** :
  - Dagger Hilt (`2.61`, `hilt-navigation-compose 1.4.0`, `@HiltViewModel`, `@param:ApplicationContext`).
  - AndroidX Room (`2.8.5` via KSP) : base `divination_database` (v4) avec migrations non-destructives `1 -> 2 -> 3 -> 4`, index sur `launch_logs.gameType` et table générique `divination_readings`.
  - AndroidX DataStore Preferences (`1.3.0`) : mode d'interaction (`TAP` / `SHAKE`) et set de dés actif.
  - Capteur accéléromètre (`ShakeDetector`) géré proprement sur cycle de vie `RESUMED`.

---

## 5. Garde-Fous Critiques

1. **Isolation stricte du domaine (`domain/usecase/`)** : Tous les use cases (`GetCoinFlipResultUseCase`, `GetRpsOutcomeUseCase`, `PickMagicBallAnswerUseCase`, `RollDiceSetUseCase`, `ComputeGameStatsUseCase`) doivent être du **Kotlin pur sans aucun import `android.*`**, testables à 100 % sur JVM.
2. **ViewModels découplés du `Context`** : Aucun `AndroidViewModel` ni `Context` injecté dans les `ViewModel`s ; utiliser `StringProvider` pour résoudre les chaînes localisées.
3. **Migrations Room toujours non-destructives** : Proscrire `fallbackToDestructiveMigration()` en production ; toute évolution de schéma exige une `Migration` testée dans `AppDatabaseInstrumentedTest`.
4. **R8 complet en Release** : `isMinifyEnabled = true` et `isShrinkResources = true` sans `packageScope` partiel, avec conservation de `androidx.activity.EdgeToEdge.enable*` dans `app/proguard-rules.pro`.
5. **Générateur Store isolé** : `PlayStoreAssetsGeneratorTest` est protégé par `Assume.assumeTrue(System.getProperty("generateStoreAssets") == "true")` pour ne jamais modifier `docs/` lors des tests unitaires standard.
