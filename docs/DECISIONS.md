# DECISIONS.md — Journal des Décisions Techniques (ADR)

> Ce fichier consigne les décisions d'architecture, de build, de persistance et d'ergonomie arbitrées pour **Oraknium** (`fr.antoinehory.divination`) lors de l'audit et la mise à niveau v2.6.0.

---

## ADR-001 : Périmètre Fonctionnel Immuable (4 Mini-Jeux & Zéro Dérive)
- **Date** : 2026-12-06
- **Contexte** : Réaliser un audit complet d'Oraknium sur le standard de qualité de *Le Fouteux* sans altérer le contrat produit historique.
- **Décision** : Préserver intégralement les 4 mini-jeux (*Magic 8-Ball*, *Coin Flip*, *Rock Paper Scissors*, *Dice Roll* + *Dice Sets* verrouillables), les modes `TAP` / `SHAKE`, les statistiques/historique, les 34 locales et les paramètres existants.
- **Conséquences** : Toutes les améliorations portent sur l'architecture, la fiabilité, la conformité Play Store, les performances Compose, les tests et la documentation.

## ADR-002 : Mise à Niveau Target API 36 sous AGP 8.12.0 & KSP2 (`2.3.13`)
- **Date** : 2026-12-06
- **Contexte** : Google Play Console émettait un avertissement sur le `targetSdk` antérieur (`35`), et la combinaison `kotlin = 2.2.0` + `ksp.useKSP2=false` avec Room `2.8.5` provoquait un crash `AbstractMethodError` dans `FieldBundle$$serializer`.
- **Décision** : Passer `compileSdk = 36` et `targetSdk = 36`, aligner `kotlin = 2.2.10`, `ksp = 2.3.13` et activer `ksp.useKSP2=true` dans `gradle.properties`, tout en restant sur `agp = 8.12.0` (le passage à API 37 étant réservé à une migration ultérieure vers AGP 9).
- **Conséquences** : Compilation KSP2/Room `2.8.5` saine, conformité Play Console API 36 validée et zéro risque de régression AGP 9 non sollicitée.

## ADR-003 : Migrations Room Non-Destructives (`1 -> 2 -> 3`) & Index `gameType`
- **Date** : 2026-12-06
- **Contexte** : `AppDatabase` utilisait `fallbackToDestructiveMigration(true)` et ne conservait pas de trace de schéma `2.json` restaurée dans l'historique actif.
- **Décision** : Restaurer `2.json`, conserver `3.json`, ajouter `MIGRATION_1_2` (création de `dice_sets`) et `MIGRATION_2_3` (création de `index_launch_logs_gameType`), et supprimer le fallback destructif.
- **Conséquences** : Aucune perte d'historique ni de sets de dés lors des mises à jour utilisateur, avec validation automatisée dans `AppDatabaseInstrumentedTest`.

## ADR-004 : Extraction des Use Cases Pur Kotlin & Suppression d'`AndroidViewModel`
- **Date** : 2026-12-06
- **Contexte** : Les règles aléatoires, l'anti-répétition Magic 8-Ball et le calcul des statistiques étaient couplés aux `AndroidViewModel` et à `Context`, rendant les tests unitaires JVM difficiles.
- **Décision** : Extraire 5 use cases pur Kotlin (`GetCoinFlipResultUseCase`, `GetRpsOutcomeUseCase`, `PickMagicBallAnswerUseCase`, `RollDiceSetUseCase`, `ComputeGameStatsUseCase`), introduire `StringProvider` et `AppDispatchers`, puis migrer tous les ViewModels vers `androidx.lifecycle.ViewModel` avec constructeurs `internal` injectables (`Random`, délais).
- **Conséquences** : Logique métier testable à 100 % sur JVM en quelques millisecondes et ViewModels propres.

## ADR-005 : Fiabilisation des ViewModels (`DiceSetViewModel`, `CreateEditDiceSetViewModel`, `SettingsViewModel`)
- **Date** : 2026-12-06
- **Contexte** : L'audit a relevé : (1) une course potentielle dans `DiceSetViewModel.init` et une absence de réassignation du set actif lors de la suppression, (2) un usage de `!!` et un état de chargement manquant dans `CreateEditDiceSetViewModel`, (3) une chaîne sentinelle `"ALL_GAMES"` ambiguë dans `SettingsViewModel`.
- **Décision** : Corriger `DiceSetViewModel` pour réassigner/effacer `activeDiceSetId` à la suppression, ajouter `isLoading` + suppression de `!!` + `Channel.BUFFERED` dans `CreateEditDiceSetViewModel`, et introduire `sealed interface ClearStatsTarget` (`None`, `AllGames`, `SpecificGame`).
- **Conséquences** : Élimination des NPE potentielles, états UI explicites et suppression sûre des sets et statistiques.

## ADR-006 : Gestion Lifecycle-Aware des Capteurs (`ShakeDetector`) & Collecte `RESUMED`
- **Date** : 2026-12-06
- **Contexte** : `ShakeDetector` restait enregistré tant que le ViewModel vivait, même en arrière-plan ou sur un autre onglet, et la collecte d'événements d'interaction était relancée à chaque état de lancer.
- **Décision** : Ajouter `setDetectionActive(Boolean)` sur `InteractionDetectViewModel` piloté par `LifecycleResumeEffect` dans les 4 écrans de jeu, et collecter les événements avec `repeatOnLifecycle(Lifecycle.State.RESUMED)` + `rememberUpdatedState`.
- **Conséquences** : Zéro consommation capteur en arrière-plan et aucune réinscription superflue pendant les animations.

## ADR-007 : Edge-to-Edge Complet, Splash Screen Android 12+ & Optimisation Compose
- **Date** : 2026-12-06
- **Contexte** : Plusieurs écrans avaient des doubles insets (`imePadding` + `safeDrawing`), des barres système avec contraste forcé ou des allocations dans `Canvas` / `LazyColumn` / `SimpleDateFormat`.
- **Décision** : Configurer `installSplashScreen()` + `enableEdgeToEdge` + `isNavigationBarContrastEnforced = false` dans `MainActivity`, unifier `WindowInsets.safeDrawing` + `consumeWindowInsets`, optimiser `Charts.kt` / `FullGameHistoryList.kt` / `CoinFlipScreen.kt` (zéro allocation `Rect`/`SimpleDateFormat`/bitmap en recomposition, `graphicsLayer` pour les alphas animés, `key` + `contentType`).
- **Conséquences** : Rendu bord à bord cohérent sous gestes système API 29-36 et défilement fluide sans allocations inutiles.

## ADR-008 : R8 Complet & Réduction de Ressources en Release
- **Date** : 2026-12-06
- **Contexte** : Le build Release n'activait ni `isShrinkResources = true`, ni les règles complètes de conservation `EdgeToEdge.enable*`.
- **Décision** : Activer `isMinifyEnabled = true` et `isShrinkResources = true` dans `app/build.gradle.kts` avec `app/proguard-rules.pro` complet (incluant `-keepclassmembers class androidx.activity.EdgeToEdge { public static void enable*(...); }`).
- **Conséquences** : APK/AAB plus léger, R8 global validé et conformité Play Console sur l'analyse Edge-to-Edge.

## ADR-009 : Alignement de `InfoScreen` (Identité Développeur) & 34 Locales Synchronisées
- **Date** : 2026-12-06
- **Contexte** : `InfoScreen` utilisait encore une version codée en dur et ne présentait pas le lien GitHub du projet ni les boutons Play Store/notation/garantie vie privée présents sur *Le Fouteux*.
- **Décision** : Aligner `InfoScreen` (version dynamique `versionName` + `longVersionCode`, logo `ic_github_logo.xml`, liens `market://` + repli HTTPS Play Store, carte *Garantie Vie Privée*) et traduire les 7 nouvelles/manquantes clés dans l'ensemble des **34 fichiers** `values*/strings.xml`.
- **Conséquences** : Expérience homogène entre les applications du catalogue et 0 erreur Lint `MissingTranslation`.

## ADR-010 : Générateur JVM Pur d'Assets Play Store (`PlayStoreAssetsGeneratorTest`)
- **Date** : 2026-12-06
- **Contexte** : Fournir des visuels Store prêts à l'emploi (`512x512` et `1024x500`) fidèles au thème violet mystique (`#2B0757`) et or (`#FFBF2A`) d'Oraknium sans dépendance graphique AWT ni effet de bord en CI.
- **Décision** : Implémenter `PlayStoreAssetsGeneratorTest` en Kotlin pur (`CRC32` + `Deflater`), protégé par `-PgenerateStoreAssets=true`, générant les PNG dans `docs/play_store_assets/`.
- **Conséquences** : Assets reproductibles en une commande Gradle sans polluer les exécutions de tests classiques.
