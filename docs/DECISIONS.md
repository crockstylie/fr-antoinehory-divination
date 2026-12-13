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

## ADR-011 : Graine d'Entropie Hybride Matérielle + SHA-256 (Inspirée de Neon5K)
- **Date** : 2026-12-06
- **Contexte** : Remplacer la génération purement pseudo-aléatoire par une approche transparente et auditable inspirée de *Neon5K*, en combinant l'entropie physique des capteurs et des gestes de l'utilisateur avec un hachage cryptographique `SHA-256`.
- **Décision** : Créer `EntropySnapshot`, `EntropySeedGenerator` (`domain/entropy/`, pur Kotlin) et `SensorEntropyCollector` (`data/sensors/`) qui capturent les vecteurs gyroscope/accéléromètre en direct, la position/durée du `Tap`, le delta temporel haute précision (`System.nanoTime()`), un compteur de tirage et un sel `SecureRandom`. Chaque tirage produit un `EntropySnapshot` exposé via la pastille `SHA-256 #XXXXXX` et la modale `EntropyTraceDialog` sur les 4 écrans de jeu.
- **Conséquences** : Aléa enrichi par l'interaction physique réelle, traçabilité cryptographique visible par l'utilisateur sans aucune permission supplémentaire et testabilité complète sur JVM grâce à l'injection de `EntropyCollector` / `Random`.

## ADR-012 : Refonte Graphique « Mystic Arcana » & Rendus Canvas Sur Mesure
- **Date** : 2026-12-06
- **Contexte** : L'interface initiale utilisait des composants basiques, souffrait d'une erreur typographique (`bodyLarge = 36.sp`) ainsi que d'un contraste faible sur les graphiques, et manquait d'identité visuelle marquante pour la Boule Magique n° 8, les dés polyédriques et l'icône d'application.
- **Décision** : Déployer un système de design unifié (*Mystic Arcana* : fond cosmique `#1A0736`/`#0D031F`, cartes améthyste `#251146`, accents or `#FFC947`, émeraude `#4CD994` et cyan `#5CE1E6`), corriger `Type.kt` (`bodyLarge = 16.sp`) et `OrakniumChartPalette`, et implémenter des rendus Canvas mis en cache (`Modifier.drawWithCache` + `graphicsLayer`) : `MysticEightBallCanvas`, `OrakniumDiceCanvas` (D2 à D20, points dorés pour D6, lueur de verrouillage), pièce 3D `rotationY` et arène Pierre-Feuille-Ciseaux, ainsi qu'un nouvel avant-plan vectoriel d'icône adaptative (`ic_launcher_foreground_mystic.xml`).
- **Conséquences** : Identité visuelle cohérente et fluide à 60 fps, meilleure lisibilité sur l'ensemble des écrans et conservation stricte des fonctionnalités des 4 mini-jeux.

## ADR-013 : Réduction des Locales Maintenues à 5 Langues & Socle Modulaire Runes / Divination
- **Date** : 2026-12-06
- **Contexte** : Maintenir 34 fichiers `strings.xml` lors de l'ajout de nouveaux contenus riches (Runes Vikings, puis Tarot) représente une charge de maintenance inutile alors que la Google Play Console permet désormais la traduction assistée par Gemini.
- **Décision** : Conserver uniquement les 5 locales de référence (`values/` [EN], `values-fr`, `values-es`, `values-de`, `values-pt`) dans `app/src/main/res/`, et préparer l'arrivée du module Runes via une architecture divinatoire modulaire (`ROADMAP.md`) et deux sources de vérité dédiées (`docs/runes/RUNES_FUTHARK_REFERENCE.md` et `docs/runes/RUNES_TIRAGES_ET_SYNTHESE.md`).
- **Conséquences** : Maintenance des ressources XML divisée par ~7, zéro erreur Lint sur les nouvelles fonctionnalités à venir, et séparation claire entre le socle réutilisable (`SpreadBasedDivination`) et chaque système divinatoire (Runes aujourd'hui, Tarot ensuite).

## ADR-014 : Migration AGP 9.5.3, Gradle 9.6.0, Target/Compile API 37 & Alignement Dépendances (`LeFouteux`)
- **Date** : 2026-12-06
- **Contexte** : Synchroniser Oraknium sur les versions récentes de build et SDK de `LeFouteux` (`agp = 9.5.3`, `gradle = 9.6.0`, `compileSdk = 37`, `targetSdk = 37`) avant le démarrage du module Runes.
- **Décision** : Migrer `gradle-wrapper.properties` vers `gradle-9.6.0-bin.zip` (avec `distributionSha256Sum`), activer AGP `9.5.3` avec Kotlin intégré (suppression du plugin `org.jetbrains.kotlin.android` et du bloc `kotlin { compilerOptions }` dans `app/build.gradle.kts`), passer `compileSdk { version = release(37) }` et `targetSdk = 37`, mettre à niveau Dagger Hilt (`2.61` + `hilt-navigation-compose 1.4.0` pour compatibilité AGP 9) ainsi que les bibliothèques AndroidX (`core-ktx 1.19.1`, `activity-compose/ktx 1.13.0`, `lifecycle 2.11.1`, `navigation-compose 2.10.2`, `datastore-preferences 1.3.0`, `appcompat 1.8.0`, `material 1.14.0`, `kotlinx-coroutines-test 1.11.0`). Corriger au passage `NonObservableLocale` dans `FullGameHistoryList.kt` via `LocalConfiguration.current.locales`.
- **Conséquences** : Socle technique aligné sur `LeFouteux` et Android 17 (API 37), zéro avertissement AGP déprécié, tests unitaires JVM, Lint et build Release R8 validés avant l'implémentation des runes.

## ADR-015 : Socle Modulaire Oracle Engine, Runes Vikings (Ancien Futhark) & Room `v3 -> v4`
- **Date** : 2026-12-06
- **Contexte** : Intégrer le tirage de runes Vikings (1, 3, 5 et 7 runes) en posant une architecture réutilisable pour de futurs systèmes divinatoires (Tarot) sans dupliquer les écrans ni multiplier les migrations Room.
- **Décision** :
  1. Créer un socle pur Kotlin dans `domain/divination/` (`DivinationSystem`, `OracleSymbol`, `SpreadDefinition`, `DrawnSymbol`, `ReadingSynthesis`, `DrawOracleSymbolUseCase`) et un module spécialisé `domain/divination/runes/` (`Rune` avec 24 runes dont 9 symétriques non inversibles, `RuneSpreadType`, `InterpretRuneReadingUseCase` avec matrice Position × Orientation, Ætt dominant, fluidité et 10 synergies).
  2. Ajouter la table générique `divination_readings` (Room `version = 4`, `MIGRATION_3_4`, index sur `(systemType, timestamp)`) et `GameType.RUNES`. Utiliser un codec JSON pur Kotlin sans réflexion ni dépendance `org.json` (`DrawnItemsJsonCodec`) afin d'être 100 % R8-safe et directement testable sur JVM.
  3. Réutiliser `ui/divination/` (`SpreadSelectorPanel`, `InteractiveDrawTray`, `SpreadBoardLayout`, `ReadingDetailAndSynthesisSection`) avec support complet Tap/Shake (`LifecycleResumeEffect`), disposition adaptative 2 panneaux sur grand écran/paysage et localisation dans les 5 langues via `strings_runes.xml`.
- **Conséquences** : Le futur module Tarot réutilisera directement `divination_readings` (`systemType = "TAROT"`), le moteur de pioche et les composants UI partagés sans nouvelle migration Room.

## ADR-016 : Refonte UX/UI Phase A — Hub Modulaire, Navigation Basse Hub-Only & Ergonomie Dés
- **Date** : 2026-12-06
- **Contexte** : Avant l'ajout de 9 nouveaux arts divinatoires (`D1–D9`), la liste verticale simple du menu, la présence de la barre inférieure sur les écrans de jeu/tirage et les confirmations bloquantes dans la gestion/création des sets de dés créaient de la friction et encombraient l'arène de jeu.
- **Décision** :
  1. **Hub `MenuScreen` (`Lot UX-1`)** : Introduire [`MenuViewModel`](app/src/main/java/fr/antoinehory/divination/viewmodels/MenuViewModel.kt) avec persistance DataStore (`last_used_game_type`, `pinned_game_types`), carte *Accès Rapide* contextuelle, recherche instantanée, `FilterChip` par catégorie et grille adaptative `LazyVerticalGrid` (`2/3/4` colonnes) avec tuiles épinglables.
  2. **Navigation Basse Hub-Only (`UX-2.1`)** : Réserver `BottomAppNavigationBar` (`NavigationBar` Material 3 avec `HubDestination`) exclusivement aux 4 écrans racines (`MenuScreen`, `GameStatsScreen` global, `SettingsScreen`, `InfoScreen`) ; les écrans de jeu/divination déplacent les raccourcis contextuels (`Insights`, `Tune`) dans la `TopAppBar`.
  3. **Ergonomie Dés (`UX-2.2` – `UX-2.4`)** : Ajouter un sélecteur rapide `ModalBottomSheet` à activation en 1 tap sur `DiceRollScreen`, simplifier `DiceSetManagementScreen` (tap carte = activation immédiate, actions secondaires dans un menu `⋮`), et refondre `CreateEditDiceSetScreen` autour d'une grille visuelle directe des 8 polyèdres (`D2` à `D20`, dont `D3`) avec presets rapides, badge résumé dynamique (`somme min–max`) et dialogue de saisie numérique directe.
  4. **Paramètres (`UX-2.5`)** : Structurer `SettingsScreen` en 3 sections (*Gestes & Retours*, *Profils Personnels*, *Données & Historique*).
- **Conséquences** : Arènes de jeu et de divination maximisées, changement et création de sets de dés sans friction, et Hub prêt pour accueillir les lots `UX-3`, `UX-4` et `D1–D9`.

---

## ADR-017 : Socles Transverses Phase B — Codex Universel (`UX-3`) & Analytics Canvas (`UX-4`)
- **Date** : 2026-12-06
- **Contexte** : Chaque art divinatoire (`Runes` puis `D1–D9`) requiert un guide *Histoire & Utilisation*, un explorateur de symboles avec pop-up détaillé (endroit/renversé), ainsi que des visualisations analytiques riches (radars, courbes, histogrammes, barres) dans `GameStatsScreen`. Dupliquer ces écrans ou graphiques par module ralentirait les lots `D1–D9`.
- **Décision** :
  1. **Codex Universel (`Lot UX-3`)** : Introduire des modèles pur Kotlin dans [`domain/divination/codex/`](app/src/main/java/fr/antoinehory/divination/domain/divination/codex/OracleCodexModels.kt) (`OracleCodexCatalog`, `OracleCodexEntry`, `OracleLoreInfo`) servis par [`GetOracleCodexCatalogUseCase`](app/src/main/java/fr/antoinehory/divination/domain/divination/codex/GetOracleCodexCatalogUseCase.kt) et consommés par un écran unique [`OracleCodexScreen`](app/src/main/java/fr/antoinehory/divination/ui/divination/codex/OracleCodexScreen.kt), un pop-up [`OracleSymbolDetailDialog`](app/src/main/java/fr/antoinehory/divination/ui/divination/codex/OracleSymbolDetailDialog.kt) (avec rotation 180° animée) et une feuille [`OracleLoreSheet`](app/src/main/java/fr/antoinehory/divination/ui/divination/codex/OracleLoreSheet.kt).
  2. **Kit Graphique & Moteur Analytics (`Lot UX-4`)** : Introduire [`ComputeAdvancedStatsUseCase`](app/src/main/java/fr/antoinehory/divination/domain/stats/ComputeAdvancedStatsUseCase.kt) en Kotlin pur (lecture conjointe `launch_logs` + `divination_readings`, filtres temporels `7j/30j/Tout`, zéro `android.*`) et un kit Canvas 60 fps dans [`MysticAdvancedCharts.kt`](app/src/main/java/fr/antoinehory/divination/ui/common/charts/MysticAdvancedCharts.kt) (`MysticRadarChart`, `MysticTrendLineChart`, `MysticHistogramChart`, `MysticStackedBarChart`, `MysticHorizontalBarChart`).
- **Conséquences** : Les lots `D1–D9` n'ont plus qu'à enregistrer leur catalogue Codex et leurs agrégateurs de domaine sans réécrire d'écran encyclopédique ni de moteur graphique.

---

## ADR-018 : Module Tarot de Marseille (78 Lames), Canvas Mineurs & Guidance d'Intention (`Lot D1` + `Lot UX-5`)
- **Date** : 2026-12-07
- **Contexte** : Implémenter le Tarot de Marseille complet (22 Majeurs + 56 Mineurs) dans l'architecture Oracle Engine sans inflation d'assets XML ni migration Room, tout en guidant l'utilisateur sur la formulation de son intention pendant la pioche (`Lot UX-5`).
- **Décision** :
  1. **Modèle `TarotCard` scellé (`TarotCard.Major` / `TarotCard.Minor`)** dans `domain/divination/tarot/` respectant la numérotation historique de Marseille (`VIII = La Justice`, `XI = La Force`, `XIII = L'Arcane sans nom`, `Le Mat = 22`) et 5 tirages (`1`, `3` Chronologique/Analytique, `Croix 5` avec 4 pioches + 5e synthèse théosophique automatique en mode 22 Majeurs, `Croix Celtique 10`, `Roue Astrologique 12`).
  2. **Rendu hybride Vector + Canvas** : 22 `VectorDrawable` pour les Arcanes Majeurs, 4 emblèmes d'enseigne + `TarotMinorCardCanvas` (`drawWithCache`) générant les 56 Mineurs (répétition géométrique `1..10` et figures *Valet/Cavalier/Reine/Roi*) sans 56 XML redondants ; persistance directe dans `divination_readings` (`systemType = "TAROT"`) sans migration Room.
  3. **Guidance d'Intention pendant la pioche (`Lot UX-5`)** : ajout de `intentionPromptResKey` à `SpreadDefinition` et du composant repliable `OracleIntentionGuidanceCard` intégré dans `InteractiveDrawTray` (Runes) et `TarotDrawTray` (Tarot), localisé dans les 5 langues et imposé comme standard pour `D2 → D9`.
- **Conséquences** : Empreinte APK maîtrisée malgré 78 cartes localisées et inspectables dans le Codex, zéro migration Room supplémentaire, et expérience de pioche guidée adaptée à chaque art et tirage.

---

## ADR-019 : Module Yi Jing (64 Hexagrammes du Roi Wen), Probabilités Pièces/Achillée & Stockage `YiJingLineSymbol` (`Lot D2`)
- **Date** : 2026-12-07
- **Contexte** : Intégrer le Yi Jing complet (8 Trigrammes *Ba Gua* + 64 Hexagrammes du Roi Wen, méthodes 3 Pièces et 49 Baguettes d'Achillée, traits mutants `6/7/8/9`, hexagrammes muté/nucléaire/opposé) dans l'Oracle Engine sans ajouter de migration Room ni 64 fichiers XML de vecteurs.
- **Décision** :
  1. **Modélisation des tirages par 6 traits (`YiJingLineSymbol` `LINE_6..LINE_9`)** dans `domain/divination/yijing/` : permet de persister chaque consultation dans `divination_readings` (`systemType = "YIJING"`, 6 entrées ordonnées `slotIndex = 0..5`) et de recalculer de façon déterministe à la relecture l'hexagramme initial, l'hexagramme de perspective, le nucléaire (`2-3-4 / 3-4-5`), l'opposé et la règle classique `0..6` traits mutants sans migration Room.
  2. **Probabilités authentiques & Entropie SHA-256** : `CastYiJingLineUseCase` implémente les cotes symétriques des 3 Pièces (`1/8, 3/8, 3/8, 1/8`) et asymétriques des 49 Baguettes d'Achillée (`1/16, 5/16, 7/16, 3/16`), pilotées par `EntropyCollector` en mode *Trait par trait* (`Tap`/`Shake`) ou *Tirage Éclair*.
  3. **Rendu Canvas mis en cache & Codex 72 entrées** : `YiJingHexagramCanvas` (`drawWithCache`) trace dynamiquement les traits de bas en haut avec césure de trigramme et marqueurs mutants (`×`/`○`) ; `YiJingCodexProvider` expose les 8 Trigrammes + 64 Hexagrammes (avec recherche exacte par numéro Roi Wen) dans `OracleCodexScreen`.
- **Conséquences** : Base Room stable en `version = 4`, zéro asset XML redondant pour les 64 figures, analytics complets (`Ba Gua` 8 axes, Yin/Yang, Stables/Mutants, histogramme `0..6`, évolution des mutations) et couverture de tests JVM complète.

---

## ADR-020 : Recettage Visuel Tarot, Zoom & Swipe Codex, et Analytics Isolés Dés / RPS / Rythme Horaire
- **Date** : 2026-12-07
- **Contexte** : Avant le démarrage du lot D3 (*Lithomancie*), les retours de recettage ont mis en évidence plusieurs axes d'amélioration ergonomique et analytique : (1) illustrations Tarot monochromes et symboles mineurs trop petits, (2) impossibilité d'inspecter en plein écran les cartes/runes/hexagrammes ou de naviguer par glissement dans le Codex, (3) écrasement des statistiques globales de dés lorsqu'un set extrême (ex. `1000d6`) cohabite avec un set classique (`2d6`), et (4) surcharge visuelle des légendes de camemberts et du graphique global à barres serrées.
- **Décision** :
  1. **Assets Tarot polychromes & proportions agrandies** : enrichissement des 22 vecteurs `ic_tarot_maj_*` et 4 enseignes `ic_tarot_suit_*` dans la palette *Mystic Arcana* avec rendu sans teinte monochrome (`Color.Unspecified` / `colorFilter = null`) et agrandissement des enseignes/blasons dans `TarotMinorCardCanvas`.
  2. **Zoom plein écran (`ZoomableOracleAssetDialog`) & Swipe Codex (`HorizontalPager`)** : ajout d'une visionneuse interactive (`1f..4f` pincement/glissement, double-tap, boutons `-/reset/+`, retournement endroit/renversée) accessible depuis le Codex et les plateaux de tirage Runes/Tarot, et navigation fluide gauche/droite synchronisée dans `OracleSymbolDetailDialog`.
  3. **Analytics Dés isolés & métriques normalisées** : ajout dans [`ComputeAdvancedStatsUseCase`](app/src/main/java/fr/antoinehory/divination/domain/stats/ComputeAdvancedStatsUseCase.kt) d'un indice de chance normalisé (`0–100 %`), de statistiques isolées **par Set** (`DiceSetDetailStats`) et **par type de dé `D2..D20`** (`DiceTypeDetailStats` avec moyenne observée vs théorique, critiques, fumbles et histogramme de faces comparé à l'espérance uniforme), d'un indice d'équilibre Shannon (`0–100 %`) pour Pierre-Feuille-Ciseaux, d'un radar horaire *Matin/Après-midi/Soirée/Nuit*, d'un graphique global horizontal défilable à libellés sur 2 lignes, et du repliement par défaut des légendes de camemberts dans [`GameStatsScreen`](app/src/main/java/fr/antoinehory/divination/ui/screens/GameStatsScreen.kt).
- **Conséquences** : Lisibilité et inspection artistique nettement renforcées sur les tirages et le Codex, zéro distorsion statistique entre sets de dés hétérogènes, et synchronisation complète des 5 locales (`values`, `values-fr`, `values-es`, `values-de`, `values-pt`).

---

## ADR-021 : Module Lithomancie (13/18 Pierres), Moteur Spatial 2D Réutilisable (`CastObjectsOnMatUseCase`) & Relecture Sans Migration (`Lot D3`)
- **Date** : 2026-12-07
- **Contexte** : Introduire la Lithomancie (13 pierres traditionnelles de Doreen Valiente + 5 cristaux étendus, 4 modes : *Jet sur tapis*, *Pioche au sac*, *Pierre du jour*, *Oui/Non Soleil vs Saturne*) tout en posant le socle spatial 2D qui sera amorti immédiatement sur les prochains lots spatiaux (`D7 Charm Casting` et `D9 Conchyomancie`).
- **Décision** :
  1. **Moteur Spatial 2D Pur Kotlin (`domain/divination/spatial/`)** : création de `MatZone` (*Cœur* `r ≤ 0.35`, *Actif* `0.35–0.85`, *Périphérie* `0.85–1.0`, *Hors-cercle* `> 1.0`), `CastMatOutcome` et `CastObjectsOnMatUseCase` avec projection polaire alimentée par `EntropySeedGenerator` (SHA-256), relaxation légère anti-chevauchement, détection de composantes connexes en clusters (`d < 0.28`) et méthode `analyzePlacedItems` pour la relecture déterministe.
  2. **Persistance spatiale dans `divination_readings` (Room `v4`, zéro migration)** : extension rétrocompatible de `DrawnItemRecord` / `DrawnItemsJsonCodec` avec les champs optionnels `x`, `y` et `zone` permettant de rejouer à l'identique la géométrie du tapis lors de la consultation des tirages récents et d'alimenter les statistiques de zones et de clusters.
  3. **Rendu minéral procédural & Codex/Stats intégrés** : `OrakniumStoneCanvas` (`drawWithCache`) dessine des galets polygonaux organiques sans multiplier les XML, associé au tapis concentrique `LithomancyMatCanvas` (`AIR/FIRE/EARTH/WATER`), à `OracleIntentionGuidanceCard` (`UX-5`), au catalogue 18 pierres dans `OracleCodexScreen` (`UX-3`), au pôle *Jets & Sorts* du Hub (`MenuCategory.CASTING`) et aux graphiques dédiés dans `ComputeAdvancedStatsUseCase` / `GameStatsScreen` (`UX-4`).
- **Conséquences** : Base Room stable en `version = 4`, moteur spatial 2D immédiatement réutilisable pour **D7 (Charm Casting)** et **D9 (Conchyomancie 16 cauris)**, et réordonnancement de la roadmap sur la séquence `D3 → D7 → D9 → D4 → D8 → D5 → D6`.

---

## ADR-022 : Module Charm Casting / Magpie Oracle (26 Breloques + Significateur), Extension Spatiale 2D & Tags Codex Multi-Filtres (`Lot D7`)
- **Date** : 2026-12-07
- **Contexte** : Déployer le Charm Casting (26 breloques métalliques + Anneau Significateur, 4 tapis à géométries distinctes + 3 pioches au sac, orientation `0..360°`, face cachée optionnelle `15 %`, superpositions et cônes directionnels `±30°`) sans migration Room et en amortissant `CastObjectsOnMatUseCase` introduit en D3.
- **Décision** :
  1. **Extension rétrocompatible du socle spatial & JSON (`DrawnItemsJsonCodec`, Room `v4`)** : ajout de `spatialAngleDeg` et `spatialLayerIndex` (avec `faceDownProbability` dans `CastObjectsOnMatUseCase`) et de `SpreadLayoutType.TIMELINE_BANDS` / `LIFE_QUADRANTS` pour supporter les 4 tapis (`SELF_CONCENTRIC`, `TIMELINE_BANDS`, `LIFE_QUADRANTS`, `ZODIAC_WHEEL_12`) et rejouer fidèlement les tirages depuis `divination_readings` (`systemType = "CHARM_CASTING"`).
  2. **Analyse directionnelle et de superposition (`domain/divination/charms/`)** : `CastCharmsUseCase` et `InterpretCharmCastUseCase` calculent les paires superposées (`d < 0.12`), les clusters (`d < 0.28`), les cônes directionnels `±30°` des charmes orientés (*Arrow, Key, Bird, Eye, Anchor, Compass, Feather, Sword, Lantern, Ship*) ainsi que la proximité au Significateur.
  3. **Filtrage Codex multi-critères (`filterTags`)** : ajout de `filterTags` sur `OracleCodexEntry` et `ResolvedCodexEntry` afin de filtrer les breloques à la fois par catégorie principale (*Fortune, Action, Obstacle, Relation, Mystique*) et par attribut transversal (*Directionnels*), avec conservation des couleurs métalliques natives (`useOriginalColors = true`).
- **Conséquences** : Aucune migration Room supplémentaire (`version = 4` inchangée), réutilisation directe du socle spatial pour le dernier lot spatial **D9 (Conchyomancie)**, et couverture complète par `CharmCastingDomainTest`, `CharmCastingDrawViewModelTest`, `OracleCodexTest` et `ComputeAdvancedStatsUseCaseTest` avec 0 erreur Lint et build R8 validé.

---

## ADR-023 : Module Conchyomancie (Obi 4, Croix 8, Merindinlogun 16 Simple/Double 256 & Coquillages Intuitifs) (`Lot D9`)
- **Date** : 2026-12-07
- **Contexte** : Implémenter la Conchyomancie (*Obi*, Croix des 4 Vents à 8 cauris, *Merindinlogun* à 16 cauris sur natte *Ate* en mode Simple *16+1 Odu* ou Double *256 chemins*, et pioche intuitive de 3 coquillages marins) dans l'Oracle Engine sans migration Room et en réutilisant le moteur spatial `CastObjectsOnMatUseCase` (`D3/D7`).
- **Décision** :
  1. **Modélisation pure Kotlin (`domain/divination/conchyomancy/`) & réutilisation `CastObjectsOnMatUseCase`** : `CowrieToken` (`COWRIE_01..COWRIE_16`) avec état binaire 50/50 *Ouvert* (`isReversed = false`) vs *Fermé* (`isReversed = true`), 5 figures *Obi* (`Alafia`, `Etawa`, `Eji Ogbe`/`Ejife`, `Okanran`, `Oyeku`), 16+1 *Odu* du *Merindinlogun* (`Okonran..Alafia` + `Opira`) indexés par nombre de cauris ouverts `0..16`, et 6 coquillages marins (`ShellSymbol`). En *Merindinlogun*, les 16 cauris sont projetés sur la natte circulaire tressée *Ate* (`r ≤ 0.62` *Dedans / Vie personnelle* vs *Dehors / Extérieur*) avec détection des amas *Iré* (`≥3` ouverts) et *Osogbo* (`≥3` fermés).
  2. **Persistance différée du 2e lancer *Obi* et zéro migration Room (`v4`)** : lorsqu'un tirage *Obi* donne *Alafia* (`4/4`) ou *Etawa* (`3/4`), l'enregistrement Room (`divination_readings` + `launch_logs`) est différé jusqu'à la réalisation du 2e lancer de confirmation (ou persisté immédiatement à la navigation/fermeture via `commitPendingObiIfNeeded()` dans un scope `NonCancellable`), garantissant une seule entrée cohérente dans l'historique et les statistiques. En mode Double *Odu*, les deux lancers de 16 cauris (`32` enregistrements dans `drawnItemsJson`) sont stockés dans la même ligne `DivinationReadingEntity` (`systemType = "CONCHYOMANCY"`), et les symboles sont relus par `CowrieToken.fromId(rec.symbolId)` pour préserver l'identité exacte de chaque cauri après tri spatial par `layerIndex`.
  3. **Codex (`UX-3`) & Analytics (`UX-4`)** : `ConchyomancyCodexProvider` expose 28 entrées (`5 Obi + 17 Odu + 6 Coquillages`) avec aperçus vectoriels dédiés (`ConchyPatternCanvas` + 6 `ic_shell_*.xml`), et `ComputeAdvancedStatsUseCase` / `GameStatsScreen` ajoutent l'histogramme des *Odu* / *Obi*, les barres empilées *Cauris Ouverts vs Fermés* et *Iré vs Osogbo*, ainsi que la courbe de polarité *Oui / Nuancé / Non*.
- **Conséquences** : Dernier module spatial livré sans migration Room (`version = 4`), persistance historique propre sans doublon lors des confirmations *Obi*, 5 locales synchronisées et validation complète par `ConchyomancyDomainTest`, `ConchyomancyDrawViewModelTest`, `OracleCodexTest`, `ComputeAdvancedStatsUseCaseTest`, `DomainUseCasesTest`, `lintDebug` et R8 Release.

---

## ADR-024 : Module Astragalomancie (Osselets Antiques — Boura 35, Asie Mineure 56 & Acrostiche Grec 24) (`Lot D4`)
- **Date** : 2026-12-07
- **Contexte** : Intégrer l'Astragalomancie antique (osselets à 4 faces anatomiques `1, 3, 4, 6` sans `2` ni `5`, lois physiques historiques `10/40/40/10 %`, tables exhaustives de **Boura 35** à 4 osselets, des **Piliers d'Asie Mineure 56** à 5 osselets et de l'**Acrostiche Grec à 24 lettres**) dans l'Oracle Engine sans nouvelle migration Room.
- **Décision** :
  1. **Modélisation probabiliste duale & tables O(1) (`domain/divination/astragalomancy/`)** : `AstragalFace` encode les 4 faces anatomiques (`CHIOS_1 = 10%`, `HYPTIOS_3 = 40%`, `PRANES_4 = 40%`, `KOOS_6 = 10%`, faces opposées sommant à `7`) avec option UI/domaine permettant de basculer vers un tirage équiprobable `25 %` persistée via `allowReversals` dans `divination_readings` (`systemType = "ASTRAGALOMANCY"` — zéro migration Room). `AstragalTables` pré-indexe par tuple trié en `O(1)` les 35 combinaisons de Boura ($C_{4+4-1}^4$) et les 56 d'Asie Mineure ($C_{5+4-1}^5$), et associe de façon déterministe chaque lancer ordonné de 4 osselets à l'une des 24 lettres grecques `Α–Ω` via `(f0*64 + f1*16 + f2*4 + f3) mod 24` (relecture exacte depuis `slotIndex = 0..3`).
  2. **Rendu marbre gravé & 4 VectorDrawables anatomiques** : création de `ic_astragal_face_1/3/4/6.xml` et du plateau interactif `AstragalTableCanvas` (`Tap`/`Shake` + SHA-256, coordonnées `(x, y, angleDeg)` sauvegardées dans `DrawnItemsJsonCodec` pour relecture spatiale fidèle) accompagné d'`OracleIntentionGuidanceCard` (`UX-5`).
  3. **Codex (`UX-3`) & Histogramme Observé vs Théorique (`UX-4`)** : `AstragalomancyCodexProvider` expose un catalogue complet de 119 entrées (`4 Faces + 35 Boura + 56 Asie Mineure + 24 Lettres grecques`), tandis que `ComputeAdvancedStatsUseCase` et `GameStatsScreen` ajoutent un `MysticHistogramChart` comparant les fréquences observées des faces `(1, 3, 4, 6)` à leurs repères théoriques `10/40/40/10 %`, la courbe du degré d'augure (`1–5`), les divinités tutélaires et les combinaisons favorites.
- **Conséquences** : Couverture mathématique et encyclopédique complète des 3 grands rituels d'astragalomancie, 5 locales synchronisées sans avertissement de formatage (`formatted="false"`), et validation par `AstragalomancyDomainTest`, `AstragalomancyDrawViewModelTest`, `OracleCodexTest`, `ComputeAdvancedStatsUseCaseTest`, `DomainUseCasesTest`, `lintDebug` et R8 Release.

---

## ADR-025 : Module Kau Cim / Qiu Qian (100 Qianshi, Qiantong & Validation Jiaobei) (`Lot D8`)
- **Date** : 2026-12-07
- **Contexte** : Implémenter les bâtonnets taoïstes **Kau Cim (Qiu Qian)** dans l'Oracle Engine avec les 100 poèmes *Qianshi*, leur répartition traditionnelle (`6% 上上 / 24% 上吉 / 30% 中吉 / 26% 中平 / 14% 下下`), le rituel authentique en 2 temps (**Qiantong** puis blocs lunaires **Jiaobei**), la grille thématique *Jieqian* et le suivi statistique sans migration Room.
- **Décision** :
  1. **Machine à états rituelle 2 temps & convergence garantie (`domain/divination/kaucim/`)** : `KauCimDrawViewModel` orchestre `ShakingTube` → `JiaobeiConfirmation` → `ReadingComplete` (ou saut immédiat en mode *Tirage Direct*). Sur **Yin Jiao** (`25 %`), le bâtonnet candidat est ajouté à `excludedLotNumbers` pour la session en cours et `DrawKauCimStickUseCase` garantit une convergence sans remise répétitive (repli sur les 100 bâtonnets si tous étaient exclus). Sur **Xiao Jiao** (`25 %`), le pratiquant reste sur le même bâtonnet pour affiner son intention et relancer. Option **Mode Puriste (3 Sheng Jiao consécutifs)** persistée via `allowReversals` dans `DivinationReadingEntity`, avec bouton *Valider directement* évitant tout blocage UX.
  2. **Persistance sans migration Room (`v4`)** : réutilisation de `DivinationReadingEntity` (`systemType = "KAU_CIM"`) en encodant le thème *Jieqian* consulté, l'historique complet des lancers *Jiaobei* et le compteur de bâtonnets refusés dans `DrawnItemRecord.zone` via `InterpretKauCimUseCase.encodeZoneMeta` / `decodeZoneMeta`, assurant relecture exacte et agrégation statistique JVM sans nouvelle migration.
  3. **Rendu Canvas, Codex 100 Qianshi (`UX-3`) & Analytics (`UX-4`)** : `QiantongCanvas` (tube de bambou secouable animé), `QianshiPaperCard` (parchemin vertical à sceau vermillon `上上..下下` et quatrain classique), 5 locales synchronisées (`strings_kau_cim.xml`), `KauCimCodexProvider` exposant les 100 lots filtrables par niveau de fortune, et `ComputeAdvancedStatsUseCase` / `GameStatsScreen` affichant l'histogramme observé vs théorique (`6/24/30/26/14 %`), la barre empilée *Sheng/Xiao/Yin Jiao*, la courbe d'évolution (`1–5`) et les domaines *Jieqian* favoris.
- **Conséquences** : Dernier module de la Phase E livré sans migration Room (`version = 4`), 100 % testable sur JVM (`KauCimDomainTest`, `KauCimDrawViewModelTest`, `OracleCodexTest`, `ComputeAdvancedStatsUseCaseTest`, `DomainUseCasesTest`), 0 erreur `lintDebug` et build R8 Release validé.

---

## ADR-026 : Module Astrologie Complète (Éphémérides Meeus/JPL Pur Kotlin, Gazetteer Hors-Ligne, Profils Room v5 & Bi-Roue Interactive) (`Lot D5`)
- **Date** : 2026-12-07
- **Contexte** : Déployer un module complet d'Astrologie tropicale occidentale (*Thème Natal*, *Transits du jour*, *Synastrie* et *Dés Astrologiques SHA-256*) 100 % hors-ligne sans dépendance GPL ni réseau, tout en posant la table partagée des profils de naissance (`user_profiles`) réutilisée ensuite par la Numérologie (`Lot D6`).
- **Décision** :
  1. **Moteur astronomique pur Kotlin (`AstroEphemerisEngine`, `CalculateHousesUseCase`, `ComputeAspectsUseCase`)** : implémentation autonome des algorithmes de Jean Meeus (*Astronomical Algorithms*) et des éléments JPL Standish (Soleil, Lune, Mercure→Pluton, Nœud Nord/Sud Vrais, Chiron, Lilith Moyenne, ΔT, nutation, obliquité vraie et Temps Sidéral Local `RAMC`) avec zéro import `android.*` et zéro licence GPL. Quatre systèmes de domification supportés (**Placidus** avec repli automatique documenté en **Porphyry** dès `|lat| ≥ 66,5°`, **Signes Entiers**, **Maisons Égales**, **Porphyry**) et gestion stricte de l'heure inconnue (calcul 12:00 UT + masquage des Maisons/Ascendant/MC).
  2. **Base Room `v5` (`MIGRATION_4_5` non-destructive) & Gazetteer embarqué (`assets/cities_offline.bin`)** : création de `UserProfileEntity` (`user_profiles`), `UserProfileDao` (tri par profil principal + bascule atomique `@Transaction setPrimaryProfile`) et `OfflineCityRepository` / `CityGazetteerParser` (flux UTF-8 ou GZIP, recherche insensible aux accents via `Normalizer.Form.NFD`). Les paramètres complets des consultations (`pName`, `pY..pTz`, `sName..sTz`, `hs`, `min`, `sec`, `ref`, `dP/dS/dH`) sont sérialisés dans `DrawnItemRecord.zone` via `AstroReadingCodec` pour assurer une relecture 100 % exacte dans `divination_readings` (`systemType = "ASTROLOGY"`).
  3. **Bi-Roue interactive `NatalChartWheelCanvas`, Codex 49 fiches (`UX-3`), Profils dans Paramètres & Analytics (`UX-4`)** : création de 28 VectorDrawables astrologiques (12 signes, 14 corps célestes, icônes maison/aspect/menu), roue Canvas `360°` anti-collision supportant les bi-roues Transits/Synastrie et le zoom tactile, intégration directe d'`AstroProfileSheet` dans `AstrologyDrawScreen` et `SettingsScreen` (section *2. Profils Personnels* remplaçant le badge *Bientôt*), 49 entrées dans `AstrologyCodexProvider` et graphiques Éléments/Modalités/Aspects/Signes/Modes dans `ComputeAdvancedStatsUseCase` & `GameStatsScreen`.
- **Conséquences** : Socle `user_profiles` (Room `v5` + schéma `5.json`) prêt pour `Lot D6 Numérologie` sans nouvelle migration Room, éphémérides hors-ligne testées sur J2000/solstice/rétrogradations (`AstrologyDomainTest`, `AstrologyDrawViewModelTest`), 5 locales synchronisées sans erreur Lint et build R8 Release validé.

---

## ADR-027 : Module Numérologie Pythagoricienne (Table NFD, Maîtres Nombres `11/22/33`, Grille d'Inclusion & Relecture Room v5) (`Lot D6`)
- **Date** : 2026-12-07
- **Contexte** : Implémenter le dernier art divinatoire de la Phase F (**Numérologie Pythagoricienne**) dans l'Oracle Engine en réutilisant la table `user_profiles` (Room `v5`, zéro migration) et le socle d'entropie SHA-256, avec 4 modes de consultation (*Profil Complet*, *Météo Personnelle*, *Compatibilité 2 profils* et *Vibration d'un Mot / Projet* avec *Nombre Guide* optionnel).
- **Décision** :
  1. **Moteur arithmétique pur Kotlin (`domain/divination/numerology/`)** : `PythagoreanTable` gère la normalisation Unicode `Normalizer.Form.NFD` (suppression des diacritiques et expansion des ligatures `æ/œ/ß/ø/ł/ð/þ`), la bascule **Y voyelle / consonne**, la préservation des **Maîtres Nombres (`11/2`, `22/4`, `33/6`)** et la détection des **Dettes Karmiques (`13/4`, `14/5`, `16/7`, `19/1`)** dès l'étape intermédiaire de réduction. `CalculateNumerologyProfileUseCase` calcule les 7 nombres clés (*Chemin de vie* par méthode des composantes, *Expression*, *Intime*, *Réalisation*, *Actif*, *Héréditaire*, *Maturité*), les cycles temporels (*Année/Mois/Jour personnels* + courbe 12 mois avec option de réduction des maîtres dans les cycles), les 4 *Réalisations & Défis*, la **Grille d'Inclusion `1..9`** et les **8 Flèches de Pythagore**.
  2. **Orchestrateur, Compatibilité & Persistance sans migration (`v5`)** : `InterpretNumerologyProfileUseCase` synthétise l'axe central, l'accord interne/externe, le score d'harmonie de compatibilité par triades pythagoriciennes et la vibration d'un mot/projet. `NumerologyReadingCodec` sérialise l'intégralité des paramètres (`m`, `yv`, `rm`, `ry/rmt/rd`, identités `pN..pD` / `sN..sD`, `w`, `gn`, `lp/ex/su/pe/py`, `inc`) dans `DrawnItemRecord.zone` (`divination_readings`, `systemType = "NUMEROLOGY"`) avec échappement R8-safe pour relecture déterministe et agrégation statistique JVM.
  3. **Canvas dédiés, Codex 16 fiches (`UX-3`) & Analytics (`UX-4`)** : `NumerologyMandalaCanvas` (mandala sacré à 9 sommets animés), `InclusionGridCard` (carré `3×3` interactif avec codes couleur *Manquant / Équilibré / Excès* et flèches actives), `NumerologyNumberBadgeCanvas` dans `OracleCodexScreen`/`OracleSymbolDetailDialog`/`ZoomableOracleAssetDialog` (9 Nombres + 3 Maîtres Nombres + 4 Dettes Karmiques dans `NumerologyCodexProvider`), `strings_numerology.xml` dans les 5 locales et graphiques dédiés (*Radar & Histogramme Grille d'Inclusion 1–9*, *Courbe 12 mois Année Personnelle*, *Top Nombres Clés*, *Modes*) dans `ComputeAdvancedStatsUseCase` & `GameStatsScreen`.
- **Conséquences** : Clôture de la Phase F (tous les arts divinatoires D1→D9 livrés hors-ligne sans dette Room), couverture JVM complète (`NumerologyDomainTest`, `NumerologyDrawViewModelTest`, `OracleCodexTest`, `ComputeAdvancedStatsUseCaseTest`, `DomainUseCasesTest`, `ManagementAndStatsViewModelsTest`), 0 erreur `lintDebug` et build R8 Release validé.

---

## ADR-028 : Scalabilité Stats/Pagination, Journal Unifié, Grimoire Personnel (Room v6) & Sauvegarde Locale JSON (`Lot R1`)
- **Date** : 2026-12-07
- **Contexte** : Préparer l'application à plusieurs milliers de tirages sans jank UI ni plafond de rétention, offrir un explorateur complet des consultations rejouables, permettre d'associer question, notes et favoris à chaque lecture, et garantir la portabilité locale des données 100 % hors-ligne via JSON.
- **Décision** :
  1. **Calculs Stats Off-Main-Thread & Pagination SQLite `LIMIT / OFFSET` (`R1.1`)** : exécution de `ComputeGameStatsUseCase` et `ComputeAdvancedStatsUseCase` sur `dispatchers.default` dans `GameStatsViewModel`, et remplacement de l'historique tronqué par une pagination incrémentielle SQLite (`LaunchLogDao.getLogsPaged` / `getLogsByGameTypePaged` + `observeTotalLogsCount` / `observeLogsCountByGameType`) dans `FullGameHistoryList`.
  2. **Journal Unifié Paginé & Rejouabilité Complète (`R1.2`)** : ajout d'`OracleJournalViewModel` et `OracleJournalScreen` (accessible depuis l'en-tête de `MenuScreen` et les tiroirs récents) s'appuyant sur `DivinationReadingDao.getReadingsPaged` et `observeReadingsCount` (filtres par `DivinationSystem`, favoris, recherche plein texte). Navigation de relecture unifiée via l'argument optionnel `?readingId={readingId}` sur les 10 routes divinatoires et `loadReadingById(readingId)` sur chacun des 10 ViewModels.
  3. **Grimoire Personnel via `MIGRATION_5_6` non-destructive (`R1.3`)** : passage d'`AppDatabase` en `version = 6` (`schema 6.json`) ajoutant `questionText`, `personalNote` et `isFavorite` sur `divination_readings`, piloté par `GrimoireEntryViewModel` et `GrimoireComponents` (`GrimoireQuestionInputCard` en préparation, `ReadingGrimoireCard` en résultat/relecture) sans modifier le comportement des 4 mini-jeux ni des modes Tap/Shake.
  4. **Sauvegarde & Restauration Locale JSON via SAF + Codec Pur Kotlin (`R1.4`)** : création d'`OrakniumBackupCodec` (sérialiseur et parseur JSON récursif-descendant pur Kotlin, zéro réflexion, R8-safe, schéma `schemaVersion = 1`) et `LocalBackupRepositoryImpl` (`AppDatabase.withTransaction`, stratégies `MERGE` dédupliquée et `REPLACE` atomique), exposés dans `SettingsScreen` via Storage Access Framework (`CreateDocument` / `OpenDocument`) avec zéro permission stockage.
- **Conséquences** : Application scalable sans blocage UI, 100 % des lectures consultables/annotables/rejouables hors-ligne, archive JSON portable validée par `OrakniumBackupCodecTest`, `OracleJournalViewModelTest`, `GrimoireEntryViewModelTest`, `RuneDrawViewModelTest`, `ManagementAndStatsViewModelsTest`, 0 erreur `lintDebug` et build R8 Release validé.

---

## ADR-029 : Moteur Audio Natif Procédural *Chill* (`AudioTrack` PCM) & Retour Haptique Natif (`Lots R2.1 & R2.2`)
- **Date** : 2026-12-07
- **Contexte** : Enrichir l'immersion tactile et sonore des 14 modules (4 mini-jeux + 10 arts divinatoires) tout en préservant un poids d'APK minimal (0 fichier `.mp3`/`.wav`), zéro permission supplémentaire, zéro blocage du Main Thread et un respect strict du mode silencieux.
- **Décision** :
  1. **Synthétiseur PCM pur Kotlin (`domain/audio/ChillPcmSynthesizer.kt`) (`R2.1`)** : génération procédurale en 16-bit mono `24 000 Hz` avec enveloppes ADSR douces sans clic (bornes nulles), harmoniques chaudes (bol chantant / carillon, parchemin, impact de dés, pierre sur tapis, bois taoïste *Qiantong* / *Jiaobei*, sélection cristalline), bruit rose/filtré déterministe et saturation douce `tanh`, testable sur JVM (`ChillPcmSynthesizerTest`).
  2. **Lecteur `AudioTrack` lifecycle-aware (`data/audio/AndroidChillAudioEngine.kt`) (`R2.1`)** : pré-calcul asynchrone sur `AppDispatchers.default`, lecture `MODE_STATIC` avec `AudioAttributes.USAGE_GAME` / `CONTENT_TYPE_SONIFICATION`, vérification de `AudioManager.ringerMode == RINGER_MODE_NORMAL`, limitation à 3 pistes actives et libération automatique + via `DefaultLifecycleObserver` (`MainActivity`) et `DisposableEffect` (`ProvideOrakniumFeedback`).
  3. **Haptique native & préférences DataStore (`R2.2`)** : extension d'`InteractionPreferences` et `UserPreferencesSnapshot` (`hapticEnabled`, `soundEnabled`, rétrocompatible dans `OrakniumBackupCodec`), deux interrupteurs avec aperçu rapide dans `SettingsScreen` (*1. Gestes & Retours*), et contrôleur Compose `LocalOrakniumFeedback` mappant les micro-impulsions sur `HapticFeedbackConstants` (`CLOCK_TICK`, `CONTEXT_CLICK`, `VIRTUAL_KEY`, `CONFIRM`) sur l'ensemble des 14 écrans de jeu et de divination.
- **Conséquences** : Zéro asset audio binaire dans l'APK, aucune permission `VIBRATE` requise, aucune opération bloquante sur le Main Thread, validation par `ChillPcmSynthesizerTest`, `OrakniumBackupCodecTest`, `lintDebug` et `assembleRelease` R8.

---

## ADR-030 : Passe Transverse Qualité — Adaptatif (`NavigationRail` / 2-Panes), TalkBack Canvas, Compose 60 fps & Anti-Troncature 5 Locales (`Lot R2.3`)
- **Date** : 2026-12-07
- **Contexte** : Avant publication majeure, garantir que les 14 modules (4 mini-jeux + 10 arts divinatoires), le Codex, le Journal et les Stats offrent une ergonomie responsive en paysage/tablette/pliable, une lecture TalkBack complète des rendus `Canvas`, 0 allocation/recomposition superflue à 60 fps et aucune troncature disgracieuse dans les 5 locales maintenues (`EN, FR, ES, DE, PT`).
- **Décision** :
  1. **Dispositions adaptatives & Edge-to-Edge complet** : passage de `AppScaffold` à `HubNavigationRail` latéral dès `width >= 600.dp`, grilles et doubles panneaux côte à côte sur les écrans Hub (`MenuScreen`, `GameStatsScreen`, `SettingsScreen`, `InfoScreen`, `OracleJournalScreen`, `DiceSetManagementScreen`, `CreateEditDiceSetScreen`), les 4 mini-jeux et les 10 écrans divinatoires (`maxWidth >= 720.dp`), généralisation de `.consumeWindowInsets(paddingValues)` et préservation des états UI éphémères (dialogues, feuilles, zoom, retournement, inspection) via `rememberSaveable`.
  2. **Accessibilité TalkBack & cibles tactiles `>= 48.dp`** : création de `ChartAccessibilityFormatter` (pur Kotlin testable sur JVM) pour générer des descriptions synthétiques de tous les graphiques (`Charts.kt` & `MysticAdvancedCharts.kt`) ; ajout de `semantics` / `contentDescription` sur `OrakniumDiceCanvas`, `NatalChartWheelCanvas` (+ rangée `FilterChip` d'aspect accessible), `NumerologyMandalaCanvas`, `OrakniumStoneCanvas`, `YiJingHexagramCanvas`, `ConchyPatternCanvas`, `QiantongCanvas`, les 4 tapis spatiaux (`LithomancyMatCanvas`, `CharmCastingMatCanvas`, `CowrieMatCanvas`, `AstragalTableCanvas`) ; enveloppement des jetons `34.dp`/`36.dp` des tapis spatiaux dans des zones cliquables `48.dp` et suppression des réductions `34.dp` sur les boutons d'action du Journal.
  3. **Optimisations `jetpack-compose-performance` & anti-troncature 5 locales** : refactorisation vers `Modifier.drawWithCache` + `Path.rewind()` + `rememberUpdatedState` + `TextLayoutResult` pré-mesurés (`NatalChartWheelCanvas`, `NumerologyMandalaCanvas`, `TarotCardComponents`, `Charts`, `MysticAdvancedCharts`, `OduPatternCanvas`, `CharmCastingMatCanvas`), `graphicsLayer { alpha = ... }`, clés `contentType` sur les `LazyList`/`LazyGrid`, mémorisation de `searchableEntries` dans `OracleCodexScreen` et élargissement des `maxLines` (`2–3`) sur les libellés localisés des tuiles, sélecteurs et cartes.
- **Conséquences** : Validation complète par `./gradlew :app:testDebugUnitTest` (dont `ChartAccessibilityFormatterTest`), `:app:lintDebug` (0 erreur, 0 `MissingTranslation`, 0 `ExtraTranslation`) et `./gradlew :app:assembleRelease` R8.

---

## ADR-031 : Maintien du 100 % Hors-Ligne pour le Sélecteur de Ville (Gazetteer GeoNames GZIP ~40 000 Villes) & Sélecteurs à Rouleaux Crantés Date/Heure (`Lots R3.1 & R3.2`)
- **Date** : 2026-12-13
- **Contexte** : Lors du recettage utilisateur des profils de naissance (`AstroProfileSheet` et `NumerologyDrawTray`), deux frictions majeures ont été identifiées : (1) la saisie manuelle au clavier numérique des champs `Jour / Mois / Année` (et d'une chaîne ISO brute `YYYY-MM-DD` en Numérologie) est fastidieuse ; (2) le fichier initial `assets/cities_offline.bin` (~310 grandes villes) est trop restreint pour les villes moyennes/sous-préfectures et l'UI inline de la `ModalBottomSheet` peut conserver par erreur les coordonnées par défaut de Paris si aucune suggestion n'est cliquée. La question d'ajouter une recherche de ville par Internet s'est posée.
- **Décision** :
  1. **Rejet d'une API réseau & maintien strict de zéro permission `INTERNET` (`R3.2`)** : ajouter une requête de géocodage en ligne transmettrait une donnée personnelle (lieu de naissance + IP) à un tiers, imposerait la permission `android.permission.INTERNET`, invaliderait l'engagement « zéro réseau » de `POLITIQUE_DE_CONFIDENTIALITE.md` et de la fiche *Data Safety* Google Play, exposerait l'app aux quotas d'autocomplétion (Nominatim) et ne fournirait généralement pas le fuseau historique IANA (`ZoneId`) requis pour l'Ascendant et les Maisons. À la place, `assets/cities_offline.bin` (déjà compatible `GZIP` dans `CityGazetteerParser`) est étendu à **47 086 villes mondiales** (dont 4 733 en France ≥ 2 000 hab. avec départements) issues de **GeoNames (`CC-BY 4.0`, attribution dans `InfoScreen`)** (**855,2 Ko** compressé), avec région/département, population pour le tri de pertinence, tolérance complète aux tirets/espaces/accents (`st malo` → `Saint-Malo`), dialogue de recherche dédié plein-hauteur, carte explicite de « Lieu validé » et sélecteur `ZoneId` recherchable.
  2. **Sélecteurs tactiles à rouleaux crantés (`MysticBirthDatePickerDialog` & `MysticBirthTimePickerDialog`) (`R3.1`)** : remplacement des champs numériques bruts dans `AstroProfileSheet` et du champ ISO brut dans `NumerologyDrawTray` par des rouleaux fluides crantés (`LazyColumn` + `rememberSnapFlingBehavior` + micro-haptique `CLOCK_TICK`) `Jour | Mois nommé localisé | Année (1900..2100)` dotés d'un bandeau de saut rapide par décennies, ainsi que `Heure | Minute` pour l'heure natale.
- **Conséquences** : Zéro permission Android ajoutée, confidentialité hors-ligne 100 % préservée, couverture mondiale et francophone/européenne/américaine quasi exhaustive pour une précision d'Ascendant `< 0,1°`, et ergonomie de saisie unifiée entre Astrologie, Numérologie et Paramètres.

---

## ADR-032 : Chorégraphies Physiques des Lancers à 60 fps (`graphicsLayer`) & Préservation du Déterminisme JVM (`Lot R3.3`)
- **Date** : 2026-12-13
- **Contexte** : Sur la majorité des modules de lancer (Lithomancie, Charm Casting, Conchyomancie, Astragalomancie, Kau Cim / Jiaobei, Yi Jing, Astro-Dés) et sur `OrakniumDiceCanvas`, le déclenchement `Tap` / `Shake` se limitait à une courte attente quasi statique (`380–450 ms`) suivie d'un affichage direct du résultat, donnant un ressenti « sec » manquant de sensation physique de jet.
- **Décision** :
  1. **Chorégraphie en 2 temps purement visuelle (`Modifier.graphicsLayer`)** : (a) *Élan / agitation du contenant* (coupe, bol, panier, gobelet, tube `Qiantong` avec émergence du bâtonnet, bourse de velours) au déclenchement ; (b) *Vol balistique, roulis/tournoiement et rebond d'atterrissage échelonné (`stagger`)* (dispersion radiale du centre vers `(x, y)` sur les tapis 2D avant fondu des clusters, jet en cloche des `Jiaobei` et des 3 sapèques Yi Jing, saut + roulis + défilement de faces intermédiaires sur les polyèdres non verrouillés d'`OrakniumDiceCanvas`), synchronisés avec `LocalOrakniumFeedback` (haptique + `ChillSoundCue` à l'impact).
  2. **Zéro impact métier, performance 60 fps & compatibilité tests/accessibilité** : toutes les transformations passent exclusivement par `graphicsLayer` (`translationX/Y`, `rotationX/Y/Z`, `scaleX/Y`, `alpha`) sans allocation en phase draw ni altération de la graine `SHA-256` ou des règles fonctionnelles des 4 mini-jeux ; les animations de lancer sont désactivées lors de la relecture d'un tirage sauvegardé (`?readingId=`), respectent le réglage système d'animations réduites et conservent l'exécution instantanée (`revealTransitionDelayMs = 0L`) dans toute la suite unitaire JVM.
- **Conséquences** : Sensation tactile et organique de lancer sur l'ensemble des jets divinatoires et des dés à 60 fps, sans régression d'accessibilité ni ralentissement des tests automatisés.







