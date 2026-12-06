# ARCHITECTURE.md — Architecture & Cartographie du Code (Oraknium)

> Ce document décrit les parcours fonctionnels d'**Oraknium**, son architecture Clean MVVM + UDF, la gestion des capteurs et la cartographie vivante de ses fichiers.

---

## 1. Parcours Fonctionnels Nominaux

- **Acteur** : Utilisateur souhaitant prendre une décision rapide ou jouer avec le hasard 100 % hors-ligne via 4 mini-jeux, suivre ses statistiques/historique et gérer ses sets de dés personnalisés.
- **Menu Principal (`MenuScreen`)** : Accès direct aux 4 mini-jeux (*Magic 8-Ball*, *Coin Flip*, *Rock Paper Scissors*, *Dice Roll*) ainsi qu'à la barre de navigation inférieure (*Menu*, *Stats*, *Settings*, *Info*).
- **Mini-Jeux & Modes d'Interaction** :
  - **Magic 8-Ball (`MagicBallScreen`)** : Réponse aléatoire parmi le pool localisé sans répétition immédiate + historique des 10 derniers tirages.
  - **Coin Flip (`CoinFlipScreen`)** : Tirage *Pile* / *Face* avec animation et historique des 10 derniers lancers.
  - **Rock Paper Scissors (`RockPaperScissorsScreen`)** : Tirage *Pierre* / *Feuille* / *Ciseaux* avec historique des 10 dernières parties.
  - **Dice Roll (`DiceRollScreen`)** : Lancer d'un *Dice Set* actif (`D2` à `D20`), somme totale, **verrouillage individuel de dés** pour les relances sélectives et historique des 5 derniers lancers.
  - **Modes `TAP` / `SHAKE`** : Déclenchement par toucher écran (`captureArenaTapEntropy` + `TapDetector`) ou secousse physique (accéléromètre `ShakeDetector` actif uniquement quand l'écran de jeu est `RESUMED`).
  - **Entropie Hybride Matérielle + SHA-256 (`domain/entropy/` + `SensorEntropyCollector`)** : Chaque tirage capture l'échantillon temps réel du gyroscope/accéléromètre, les coordonnées et la durée du toucher (`Tap`), le delta temporel (`System.nanoTime()`), un compteur de tirage et un sel cryptographique `SecureRandom` pour hacher une graine `SHA-256` (`EntropySeedGenerator`), consultable via la pastille interactive `SHA-256 #XXXXXX` (`EntropyTraceDialog`).
- **Gestion & Édition des Sets de Dés (`DiceSetManagementScreen`, `CreateEditDiceSetScreen`)** : Création, modification, copie, suppression (avec réassignation automatique du set actif), mise en favori et activation immédiate.
- **Statistiques & Historique (`GameStatsScreen`, `Charts.kt`)** : Vue globale (répartition entre jeux sur Canvas) ou filtrée par jeu (compteurs, pourcentages, graphique de distribution et historique complet horodaté).
- **Paramètres & Informations (`SettingsScreen`, `InfoScreen`)** : Choix du mode `TAP` / `SHAKE`, suppression ciblée ou totale des statistiques (`ClearStatsTarget`), fiche développeur complète (version dynamique, GitHub, Play Store, notation, garantie vie privée hors-ligne).

---

## 2. Vue d'Ensemble (Clean MVVM + UDF)

```mermaid
flowchart LR
    UI["Compose UI (Screens / Edge-to-Edge / LifecycleResumeEffect)"] -->|User Action| VM["ViewModels (@HiltViewModel)"]
    VM -->|StateFlow + Channel| UI
    VM <--> UC["Domain Use Cases & Entropy SHA-256 (Kotlin Pur)"]
    VM <--> SP["StringProvider (ui/common)"]
    VM <--> Repo["LaunchLogRepository & UserPreferencesRepository"]
    Repo <--> DB["Room v3 (LaunchLogDao / DiceSetDao)"]
    Repo <--> DS["DataStore Preferences"]
    UI <--> Sensors["InteractionDetectViewModel + ShakeDetector / TapDetector / SensorEntropyCollector"]
```

---

## 3. Organisation des Packages (`fr.antoinehory.divination`)

```text
fr.antoinehory.divination/
├── DivinationApplication.kt                 # Application @HiltAndroidApp
├── MainActivity.kt                          # Point d'entrée unique (SplashScreen, EdgeToEdge)
├── di/
│   ├── AppDispatchers.kt                    # Dispatchers injectables (io, default, main)
│   ├── DatabaseModule.kt                    # Fournit AppDatabase, LaunchLogDao, DiceSetDao
│   └── RepositoryModule.kt                  # Lie LaunchLogRepository, UserPreferencesRepository, StringProvider, EntropyCollector
├── domain/
│   ├── entropy/                             # KOTLIN PUR (zéro import android.*)
│   │   ├── EntropyCollector.kt              # Interface + FallbackEntropyCollector
│   │   └── EntropySeedGenerator.kt          # Hachage SHA-256 -> graine Long + EntropySnapshot
│   ├── model/
│   │   └── EntropySnapshot.kt               # EntropyTrigger, EntropyRawSample, EntropySnapshot
│   └── usecase/                             # KOTLIN PUR (zéro import android.*)
│       ├── GetCoinFlipResultUseCase.kt      # Tirage Pile/Face injectable
│       ├── GetRpsOutcomeUseCase.kt          # Tirage Pierre/Feuille/Ciseaux injectable
│       ├── PickMagicBallAnswerUseCase.kt    # Tirage boule magique anti-répétition
│       ├── RollDiceSetUseCase.kt            # Lancer + relance avec dés verrouillés
│       └── ComputeGameStatsUseCase.kt       # Agrégation stats globales, par jeu et sets de dés
├── data/
│   ├── database/
│   │   ├── AppDatabase.kt                   # Room v3 + MIGRATION_1_2 + MIGRATION_2_3
│   │   ├── dao/ (LaunchLogDao, DiceSetDao)
│   │   ├── entity/ (LaunchLog)
│   │   └── util/ (DateConverter, DiceConfigListConverter, GameTypeConverter)
│   ├── model/ (DiceConfig, DiceSet, DiceType, GameType, InteractionModels)
│   ├── repository/ (LaunchLogRepository[Impl], UserPreferencesRepository[Impl])
│   └── sensors/
│       └── SensorEntropyCollector.kt        # Capture gyroscope + accéléromètre (lifecycle-aware)
├── navigation/
│   └── AppNavigation.kt                     # AppDestinations + NavHost Compose
├── viewmodels/
│   ├── CoinFlipViewModel.kt                 # État Pile ou Face + EntropySnapshot
│   ├── MagicBallViewModel.kt                # État Magic 8-Ball + EntropySnapshot
│   ├── RockPaperScissorsViewModel.kt        # État Pierre-Feuille-Ciseaux + EntropySnapshot
│   ├── DiceRollViewModel.kt                 # État lancer de dés, verrouillage & EntropySnapshot
│   ├── DiceSetViewModel.kt                  # CRUD sets de dés + set par défaut
│   ├── CreateEditDiceSetViewModel.kt        # Édition/validation set de dés (<= 1000 dés)
│   ├── GameStatsViewModel.kt                # Stats localisées & historique
│   ├── SettingsViewModel.kt                 # Mode d'interaction & purge ciblée
│   ├── InteractionDetectViewModel.kt        # Orchestrateur Tap/Shake & écoute capteur entropie
│   ├── InteractionEvent.kt                  # Événements TapEvent / ShakeEvent avec télémétrie
│   ├── ShakeDetector.kt                     # Écoute SensorManager (accéléromètre)
│   └── TapDetector.kt                       # Relai événements tactiles (coordonnées/durée)
└── ui/
    ├── theme/ (Color, Shapes, Theme, Type)
    ├── common/ (AppScaffold, BottomAppNavigationBar, DiceSetItemCard, EntropyComponents, FullGameHistoryList, GameHistoryDisplay, MysticComponents, StringProvider, charts/Charts)
    ├── components/ (MysticEightBallCanvas, OrakniumDiceCanvas)
    └── screens/ (MenuScreen, SettingsScreen, GameStatsScreen, DiceSetManagementScreen, CreateEditDiceSetScreen, DiceRollScreen, InfoScreen, coinflip/, magicball/, rps/)
```

---

## 4. Cartographie des Fichiers Clés

| Chemin relatif | Responsabilité | Statut |
| :--- | :--- | :--- |
| `AGENTS.md` | Index documentaire, stack, skills et garde-fous | Actif |
| `docs/ARCHITECTURE.md` | Architecture Clean MVVM, Use Cases, Room & cartographie | Actif |
| `docs/CODING_STANDARDS.md` | Conventions Kotlin/Compose, Edge-to-Edge, Room, Hilt, R8 & tests | Actif |
| `docs/DECISIONS.md` | Journal des décisions d'architecture (ADR-001 à ADR-014) | Actif |
| `ROADMAP.md` | Roadmap modulaire Divination & Runes Vikings (futur Tarot) | Actif |
| `docs/runes/RUNES_FUTHARK_REFERENCE.md` | Source de vérité des 24 runes (Ancien Futhark) | Actif |
| `docs/runes/RUNES_TIRAGES_ET_SYNTHESE.md` | Source de vérité des tirages (1/3/5/7) et de la synthèse | Actif |
| `PLAY_STORE.md` | Fiche Store 4 langues + release notes 14 locales | Actif |
| `POLITIQUE_DE_CONFIDENTIALITE.md` | Politique de confidentialité 100 % hors-ligne | Actif |
| `app/src/main/java/fr/antoinehory/divination/domain/usecase/*` | 5 use cases pur Kotlin testables sur JVM | Actif |
| `app/src/main/java/fr/antoinehory/divination/domain/entropy/*` | Générateur de graine SHA-256 & contrat d'entropie pur Kotlin | Actif |
| `app/src/main/java/fr/antoinehory/divination/data/sensors/SensorEntropyCollector.kt` | Capture capteurs matériels (gyroscope/accéléromètre) | Actif |
| `app/src/main/java/fr/antoinehory/divination/ui/components/*` | Visuels Canvas sur mesure (`MysticEightBallCanvas`, `OrakniumDiceCanvas`) | Actif |
| `app/src/main/java/fr/antoinehory/divination/data/database/AppDatabase.kt` | Base Room v3 + migrations `1->2` et `2->3` + schémas `2.json`/`3.json` | Actif |
| `app/src/main/java/fr/antoinehory/divination/ui/screens/InfoScreen.kt` | Fiche développeur standardisée (GitHub, Play Store, version dynamique, garantie vie privée) | Actif |
| `app/src/test/java/fr/antoinehory/divination/*` | Suite unitaire JVM (`ConvertersTest`, `LaunchLogRepositoryImplTest`, `EntropySeedGeneratorTest`, `DomainUseCasesTest`, `GameViewModelsTest`, `ManagementAndStatsViewModelsTest`) | Actif |
| `app/src/test/java/fr/antoinehory/divination/tools/PlayStoreAssetsGeneratorTest.kt` | Générateur JVM des visuels Store (`512x512` et `1024x500`) | Actif |
| `app/src/androidTest/java/fr/antoinehory/divination/AppDatabaseInstrumentedTest.kt` | Tests instrumentés DAO Room & migrations `1->2->3` | Actif |
