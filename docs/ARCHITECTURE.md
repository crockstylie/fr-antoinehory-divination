# ARCHITECTURE.md — Architecture & Cartographie du Code (Oraknium)

> Ce document décrit les parcours fonctionnels d'**Oraknium**, son architecture Clean MVVM + UDF, la gestion des capteurs et la cartographie vivante de ses fichiers.

---

## 1. Parcours Fonctionnels Nominaux

- **Acteur** : Utilisateur souhaitant consulter un tirage de runes Vikings (Ancien Futhark), prendre une décision rapide ou jouer avec le hasard 100 % hors-ligne via 4 mini-jeux, suivre ses statistiques/historique et gérer ses sets de dés personnalisés.
- **Menu Principal (`MenuScreen`)** : Hub adaptatif en grille (`2/3/4` colonnes) avec carte *Accès Rapide* (Tirage du jour / Reprendre), recherche instantanée, filtres par catégorie (`FilterChip`), tuiles épinglables (`MysticGridTile`) et `NavigationBar` Material 3 réservée aux destinations racines (*Oracle*, *Stats*, *Paramètres*, *Info*).
- **Mini-Jeux, Tirage de Runes & Modes d'Interaction** :
  - **Magic 8-Ball (`MagicBallScreen`)** : Réponse aléatoire parmi le pool localisé sans répétition immédiate + historique des 10 derniers tirages.
  - **Coin Flip (`CoinFlipScreen`)** : Tirage *Pile* / *Face* avec animation et historique des 10 derniers lancers.
  - **Rock Paper Scissors (`RockPaperScissorsScreen`)** : Tirage *Pierre* / *Feuille* / *Ciseaux* avec historique des 10 dernières parties.
  - **Dice Roll (`DiceRollScreen`)** : Lancer d'un *Dice Set* actif (`D2` à `D20`), somme totale, **verrouillage individuel de dés** pour les relances sélectives, sélecteur rapide `ModalBottomSheet` en 1 tap (`DiceSetQuickPickerSheet`) et historique des 5 derniers lancers.
  - **Viking Runes (`RuneDrawScreen`)** : Socle modulaire *Oracle Engine* proposant 4 tirages de l'Ancien Futhark (1 Rune du jour, 3 Nornes, 5 en Croix, 7 Grand Tirage d'Odin) avec option *Runes renversées* (15 asymétriques / 9 symétriques), carte d'intention contextuelle (`OracleIntentionGuidanceCard`), pioche séquentielle sans remise (Tap sur pierre ou Secousse), plateau géométrique adaptatif, matrice d'interprétation *(Position × Orientation)*, synthèse globale (Ætt dominant, fluidité, synergies, conseil final) et relecture des tirages sauvegardés.
  - **Tarot de Marseille (`TarotDrawScreen`)** : 78 lames (22 Arcanes Majeurs en ordre historique Marseille `Justice VIII / Force XI / Arcane XIII / Le Mat` + 56 Mineurs rendus en Canvas `TarotMinorCardCanvas`), choix de portée (*22 Majeurs* ou *78 Lames*), 5 tirages (1 Lame, 3 Lames Chronologique ou Analytique, Tirage en Croix à 5 lames avec 5e lame calculée par réduction théosophique en mode 22 Majeurs, Croix Celtique 10, Roue Astrologique 12), éventail interactif (`Tap`/`Shake`), carte d'intention (`OracleIntentionGuidanceCard`) et synthèse globale avec Lame Résultante.
  - **Yi Jing (`YiJingDrawScreen`)** : Livre des Mutations complet (8 Trigrammes *Ba Gua* & 64 Hexagrammes du Roi Wen), sélection de méthode (**3 Pièces** `1/8, 3/8, 3/8, 1/8` ou **49 Baguettes d'Achillée** `1/16, 5/16, 7/16, 3/16`) et de cadence (*Trait par trait* ou *Tirage Éclair*), construction animée de bas en haut (`YiJingHexagramCanvas`), hexagramme initial, hexagramme muté (perspective), figures cachées (**Nucléaire** `2-3-4 / 3-4-5` & **Opposé**), synthèse en 3 temps avec règles classiques `0..6` traits mutants et relecture des tirages persistés dans `divination_readings` (`systemType = "YIJING"`).
  - **Lithomancie (`LithomancyDrawScreen`)** : Art des pierres & cristaux (13 pierres traditionnelles de Doreen Valiente ou jeu étendu à 18 cristaux), 4 rituels (**Jet sur tapis 2D**, **Pioche au sac 3 pierres**, **Pierre du jour**, **Oui / Non Soleil vs Saturne**), moteur spatial 2D partagé (`CastObjectsOnMatUseCase`), rendu organique `OrakniumStoneCanvas` + tapis concentrique `LithomancyMatCanvas` (*Cœur / Actif / Périphérie / Hors-cercle*), détection de clusters ($d < 0.28$), règle *Unakite (Nouvelles) × voisine*, carte d'intention (`OracleIntentionGuidanceCard`) et relecture spatiale fidèle des coordonnées `(x, y, zone)` persistées dans `divination_readings` (`systemType = "LITHOMANCY"`).
  - **Charm Casting / Magpie Oracle (`CharmCastingDrawScreen`)** : 26 breloques vectorielles (`ic_charm_*.xml`) + Significateur (`SIGNIFIER_RING`), 7 modes (4 tapis spatiaux : *Cercles de soi*, *3 Temps*, *4 Domaines*, *12 Maisons* + 3 pioches au sac : 3, 5, 7 charmes), extension du moteur `CastObjectsOnMatUseCase` avec angle `0..360°`, couches de superposition (`d < 0.12`), face cachée optionnelle (`15 %`), cônes directionnels (`±30°`), carte d'intention (`OracleIntentionGuidanceCard`) et relecture spatiale complète persistée dans `divination_readings` (`systemType = "CHARM_CASTING"`).
  - **Conchyomancie (`ConchyomancyDrawScreen`)** : Oracle aux cauris et coquillages marins proposant 4 rituels (**Obi 4 cauris** avec 2e lancer de confirmation sur *Alafia*/*Etawa*, **Croix des 4 Vents à 8 cauris**, **Merindinlogun à 16 cauris** en mode Simple *16+1 Odu* ou Double *256 chemins* sur la natte tressée *Ate* avec cercle *Dedans* `r ≤ 0.62` vs *Dehors* et détection des amas *Iré*/*Osogbo*, et **Coquillages Intuitifs** à 3 coquillages parmi 6 espèces `ic_shell_*.xml`), carte d'intention (`OracleIntentionGuidanceCard`) et relecture complète dans `divination_readings` (`systemType = "CONCHYOMANCY"`).
  - **Astragalomancie (`AstragalomancyDrawScreen`)** : Oracle antique aux osselets (4 faces anatomiques `Chios 1 / Hyptios 3 / Pranes 4 / Koos 6` avec bascule physique réaliste `10/40/40/10 %` vs uniforme `25 %`) proposant 3 méthodes (**Oracle d'Héraclès à Boura** : 35 combinaisons à 4 osselets ; **Piliers d'Asie Mineure** : 56 combinaisons à 5 osselets + domaine conseillé ; **Acrostiche Grec** : 24 lettres `Α–Ω` indexées par ordre de lancer), table de marbre gravé interactive `AstragalTableCanvas` (`Tap`/`Shake` + `SHA-256`), carte d'intention (`OracleIntentionGuidanceCard`) et relecture fidèle depuis `divination_readings` (`systemType = "ASTRAGALOMANCY"`).
  - **Kau Cim / Bâtonnets Taoïstes (`KauCimDrawScreen`)** : Oracle des 100 bâtonnets *Qianshi* (`第一籤..第一百籤`) avec répartition traditionnelle (`6% 上上 / 24% 上吉 / 30% 中吉 / 26% 中平 / 14% 下下`), cylindre de bambou secouable (`QiantongCanvas`), 2 modes (*Rituel du Temple* en 2 temps avec validation par blocs lunaires **Jiaobei** `Sheng/Xiao/Yin Jiao` + mode puriste 3 *Sheng Jiao* et contournement direct, ou *Tirage Direct*), focalisation thématique *Jieqian* (`Général, Carrière, Amour, Finances, Santé & Voyage`), parchemin à sceau vermillon `QianshiPaperCard`, carte d'intention (`OracleIntentionGuidanceCard`) et relecture fidèle depuis `divination_readings` (`systemType = "KAU_CIM"`).
  - **Astrologie Complète (`AstrologyDrawScreen`)** : Moteur astronomique 100 % hors-ligne (Meeus & JPL Standish pur Kotlin : Soleil → Pluton, Nœuds Lunaires Vrais, Chiron, Lilith Moyenne, détection rétrograde, nutation & Temps Sidéral Local) avec **4 systèmes de domification** (**Placidus** avec repli automatique en **Porphyry** au-delà de `|lat| ≥ 66,5°`, **Signes Entiers**, **Maisons Égales**, **Porphyry**), gestion complète de l'heure de naissance inconnue, **4 modes** (*Thème Natal*, *Transits du jour*, *Synastrie* en bi-roue, *Dés Astrologiques SHA-256*), roue interactive `NatalChartWheelCanvas` (`360°`), carte d'intention (`OracleIntentionGuidanceCard`), profils locaux (`user_profiles`, Room `v5`) avec recherche hors-ligne dans le gazetteer embarqué (`assets/cities_offline.bin`) via `AstroProfileSheet` et relecture exacte depuis `divination_readings` (`systemType = "ASTROLOGY"`).
  - **Numérologie Pythagoricienne (`NumerologyDrawScreen`)** : Calculateur pythagoricien 100 % hors-ligne (normalisation `Normalizer.Form.NFD` + expansion ligatures, bascule *Y voyelle/consonne*, préservation des **Maîtres Nombres `11/2, 22/4, 33/6`** et **Dettes Karmiques `13/14/16/19`**) proposant **4 modes** (*Profil Complet* : 7 nombres clés, cycles *Année/Mois/Jour personnels*, 4 *Réalisations/Défis*, **Grille d'Inclusion 1–9** & **Flèches de Pythagore** ; *Météo Personnelle* avec courbe 12 mois ; *Compatibilité* 2 profils ; *Vibration d'un Mot / Projet* avec **Nombre Guide SHA-256** optionnel), mandala interactif `NumerologyMandalaCanvas`, carré `3×3` `InclusionGridCard`, réutilisation directe des profils `user_profiles` (`AstroProfileSheet`), carte d'intention (`OracleIntentionGuidanceCard`) et relecture fidèle depuis `divination_readings` (`systemType = "NUMEROLOGY"`).
  - **Codex & Lore Universel (`OracleCodexScreen`, `OracleSymbolDetailDialog`, `ZoomableOracleAssetDialog`, `OracleLoreSheet`)** : Catalogue filtrable et recherchable des symboles (24 Runes, 78 Lames de Tarot, 8 Trigrammes + 64 Hexagrammes Yi Jing avec recherche par numéro Roi Wen, 18 pierres de Lithomancie, 26 breloques Charm Casting avec filtres par catégorie et tag directionnel, 5 figures *Obi* + 17 signes *Odu* + 6 Coquillages de Conchyomancie, 119 entrées d'Astragalomancie, 100 bâtonnets *Qianshi* de Kau Cim, 49 fiches d'Astrologie et 16 fiches de Numérologie : 9 Nombres, 3 Maîtres Nombres & 4 Dettes Karmiques) avec navigation par balayage horizontal (`HorizontalPager`), visionneuse plein écran zoomable/retournable (`1x..4x`) et rotation 180° animée pour le sens renversé.
  - **Modes `TAP` / `SHAKE`** : Déclenchement par toucher écran (`captureArenaTapEntropy` + `TapDetector` ou appui direct sur pierre runique) ou secousse physique (accéléromètre `ShakeDetector` actif uniquement quand l'écran de jeu est `RESUMED`).
  - **Entropie Hybride Matérielle + SHA-256 (`domain/entropy/` + `SensorEntropyCollector`)** : Chaque tirage capture l'échantillon temps réel du gyroscope/accéléromètre, les coordonnées et la durée du toucher (`Tap`), le delta temporel (`System.nanoTime()`), un compteur de tirage et un sel cryptographique `SecureRandom` pour hacher une graine `SHA-256` (`EntropySeedGenerator`), consultable via la pastille interactive `SHA-256 #XXXXXX` (`EntropyTraceDialog`).
- **Gestion & Édition des Sets de Dés (`DiceSetManagementScreen`, `CreateEditDiceSetScreen`)** : Activation directe en 1 tap, badge *Actif*, favori rapide, menu `⋮` (*Éditer / Dupliquer / Supprimer*), et éditeur visuel direct des 8 polyèdres (`D2` à `D20`) avec presets rapides, badge résumé dynamique (*N dés • Somme min–max*) et saisie directe.
- **Statistiques & Historique (`GameStatsScreen`, `FullGameHistoryList`, `Charts.kt`, `MysticAdvancedCharts.kt`)** : Vue globale (avec `NavigationBar` Hub, barre de répartition défilable horizontalement, radar horaire par moment de la journée) ou filtrée par jeu (légendes de camembert repliables par défaut, compteurs, pourcentages, analytics isolés par Set et par type de dé, indice d'équilibre Shannon RPS, et historique complet paginé SQLite `LIMIT / OFFSET` sans plafond de rétention). Calculs `ComputeGameStatsUseCase` et `ComputeAdvancedStatsUseCase` exécutés hors Main Thread (`dispatchers.default`).
- **Journal Unifié & Grimoire Personnel (`OracleJournalScreen`, `GrimoireComponents`)** : Explorateur unifié et paginé (`LIMIT / OFFSET`) de tous les tirages sauvegardés sur les 10 arts divinatoires, filtrable par système, statut favori et recherche plein texte, avec suppression confirmée et relecture interactive complète (`?readingId=`). Chaque tirage accepte une question préalable facultative ainsi qu'une édition post-tirage de la question, des notes de ressenti et du statut favori (`GrimoireEntryViewModel`, Room `v6`).
- **Paramètres & Informations (`SettingsScreen`, `InfoScreen`)** : Paramètres structurés en 4 sections (*1. Gestes & Retours* avec mode `Tap`/`Shake` + interrupteurs & aperçus **Vibrations haptiques** et **Sons chill**, *2. Profils Personnels* avec gestionnaire local de profils de naissance `AstroProfileSheet` + gazetteer hors-ligne, *3. Sauvegarde & Restauration Locale JSON* via SAF sans permission stockage en mode *Fusionner* ou *Remplacer*, *4. Données & Historique*). Fiche développeur complète (version dynamique, GitHub, Play Store, notation, garantie vie privée hors-ligne).

---

## 2. Vue d'Ensemble (Clean MVVM + UDF)

```mermaid
flowchart LR
    UI["Compose UI (Screens / Edge-to-Edge / LifecycleResumeEffect)"] -->|User Action| VM["ViewModels (@HiltViewModel)"]
    VM -->|StateFlow + Channel| UI
    VM <--> UC["Domain Use Cases & Entropy SHA-256 (Kotlin Pur)"]
    VM <--> SP["StringProvider (ui/common)"]
    VM <--> Repo["LaunchLogRepository, DivinationReadingRepository, UserProfileRepository, OfflineCityRepository, BackupRepository & UserPreferencesRepository"]
    Repo <--> DB["Room v6 (LaunchLogDao / DiceSetDao / DivinationReadingDao / UserProfileDao)"]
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
│   ├── DatabaseModule.kt                    # Fournit AppDatabase, LaunchLogDao, DiceSetDao, DivinationReadingDao, UserProfileDao
│   └── RepositoryModule.kt                  # Lie LaunchLogRepository, DivinationReadingRepository, UserProfileRepository, OfflineCityRepository, BackupRepository, UserPreferencesRepository, StringProvider, EntropyCollector & ChillAudioPlayer
├── domain/
│   ├── audio/                               # KOTLIN PUR (zéro import android.*) — Synthèse PCM procédurale chill
│   │   ├── ChillAudioPlayer.kt              # Contrat lecture audio procédurale (prewarm, play, stopAll)
│   │   └── ChillPcmSynthesizer.kt           # Synthèse PCM 16-bit 24 kHz ADSR sans clic (6 cues : bol, parchemin, dés, pierre, bois, sélection)
│   ├── divination/                          # KOTLIN PUR (zéro import android.*) — Socle Modulaire Oracle Engine
│   │   ├── codex/                           # OracleCodexModels, GetOracleCodexCatalogUseCase (catalogue universel + Lore)
│   │   ├── model/                           # DivinationSystem, OracleSymbol, SpreadModels, DrawnSymbol, ReadingSynthesis
│   │   ├── usecase/                         # DrawOracleSymbolUseCase (pioche sans remise + orientation)
│   │   ├── runes/                           # RuneAett, Rune (24), RuneCodexProvider, RuneSpreadType (1/3/5/7), InterpretRuneReadingUseCase
│   │   ├── astragalomancy/                  # AstragalModels (Faces 1/3/4/6, Physics), AstragalTables (35+56+24), AstragalSpreadType (4 modes), CastAstragalsUseCase, InterpretAstragalomancyUseCase, AstragalomancyCodexProvider
│   │   ├── astrology/                       # AstrologyModels, AstroEphemerisEngine (Meeus/JPL), CalculateHousesUseCase, ComputeAspectsUseCase, InterpretAstrologyChartUseCase, CityGazetteerParser, AstrologyCodexProvider
│   │   ├── kaucim/                          # KauCimModels (100 Qianshi, Grades, Jiaobei, Topic), KauCimSpreadType (2 modes), DrawKauCimStickUseCase, ThrowJiaobeiUseCase, InterpretKauCimUseCase, KauCimCodexProvider
│   │   ├── spatial/                         # SpatialMatModels (MatZone, MatCluster), CastObjectsOnMatUseCase (moteur 2D D3/D7/D9)
│   │   ├── charms/                          # CharmSymbol (26 + Significateur), CharmSpreadType (7 modes), CastCharmsUseCase, InterpretCharmCastUseCase, CharmCodexProvider
│   │   ├── conchyomancy/                    # ConchyomancyModels (ObiFigure, OduSign, ShellSymbol, CowrieToken), ConchyomancySpreadType (4 modes), CastConchyomancyUseCase, InterpretConchyomancyUseCase, ConchyomancyCodexProvider
│   │   ├── lithomancy/                      # LithomancyStone (13/18), LithomancySpreadType, InterpretLithomancyUseCase, LithomancyCodexProvider
│   │   ├── numerology/                      # NumerologyModels, PythagoreanTable (NFD), CalculateNumerologyProfileUseCase, InterpretNumerologyProfileUseCase, NumerologyReadingCodec, NumerologyCodexProvider
│   │   ├── tarot/                           # TarotModels (78 lames), TarotSpreadType (1/3/5/10/12), InterpretTarotReadingUseCase, TarotCodexProvider
│   │   └── yijing/                          # YiJingModels (8 Trigrammes + 64 Hexagrammes), YiJingSpreadType, CastYiJingLineUseCase, InterpretYiJingReadingUseCase, YiJingCodexProvider
│   ├── entropy/                             # KOTLIN PUR (zéro import android.*)
│   │   ├── EntropyCollector.kt              # Interface + FallbackEntropyCollector
│   │   └── EntropySeedGenerator.kt          # Hachage SHA-256 -> graine Long + EntropySnapshot
│   ├── model/
│   │   └── EntropySnapshot.kt               # EntropyTrigger, EntropyRawSample, EntropySnapshot
│   ├── stats/                               # KOTLIN PUR — Moteur d'analytics avancés (Radar, Courbes, Histogrammes, Barres)
│   │   ├── AdvancedStatsModels.kt           # StatsTimeFilter, RadarChartData, TrendSeriesData, HistogramData, StackedBarData
│   │   └── ComputeAdvancedStatsUseCase.kt   # Agrégation conjointe launch_logs + divination_readings (7j / 30j / Tout)
│   └── usecase/                             # KOTLIN PUR (zéro import android.*)
│       ├── GetCoinFlipResultUseCase.kt      # Tirage Pile/Face injectable
│       ├── GetRpsOutcomeUseCase.kt          # Tirage Pierre/Feuille/Ciseaux injectable
│       ├── PickMagicBallAnswerUseCase.kt    # Tirage boule magique anti-répétition
│       ├── RollDiceSetUseCase.kt            # Lancer + relance avec dés verrouillés
│       └── ComputeGameStatsUseCase.kt       # Agrégation stats globales, par jeu, sets de dés, runes, tarot, yi jing, lithomancie, charm casting, conchyomancie, astragalomancie, kau cim, astrologie & numérologie
├── data/
│   ├── audio/
│   │   └── AndroidChillAudioEngine.kt       # Lecteur AudioTrack MODE_STATIC (USAGE_GAME, mode silencieux, DefaultLifecycleObserver)
│   ├── backup/
│   │   └── OrakniumBackupCodec.kt           # Codec JSON pur Kotlin (sans réflexion, R8-safe) + modèle d'archive v1
│   ├── database/
│   │   ├── AppDatabase.kt                   # Room v6 + MIGRATION_1_2 .. MIGRATION_5_6
│   │   ├── dao/ (LaunchLogDao, DiceSetDao, DivinationReadingDao, UserProfileDao)
│   │   ├── entity/ (LaunchLog, DivinationReadingEntity + DrawnItemsJsonCodec, UserProfileEntity)
│   │   └── util/ (DateConverter, DiceConfigListConverter, GameTypeConverter)
│   ├── model/ (DiceConfig, DiceSet, DiceType, GameType, InteractionModels)
│   ├── repository/ (LaunchLogRepository[Impl], DivinationReadingRepository[Impl], UserProfileRepository[Impl], OfflineCityRepository[Impl], UserPreferencesRepository[Impl], BackupRepository, LocalBackupRepositoryImpl)
│   └── sensors/
│       └── SensorEntropyCollector.kt        # Capture gyroscope + accéléromètre (lifecycle-aware)
├── navigation/
│   └── AppNavigation.kt                     # AppDestinations + NavHost Compose (10 routes divination avec ?readingId=, ORACLE_JOURNAL_ROUTE, ORACLE_CODEX_ROUTE)
├── viewmodels/
│   ├── MenuViewModel.kt                     # État Hub (dernier module ouvert + tuiles épinglées)
│   ├── OracleCodexViewModel.kt              # État du Codex universel (recherche, filtres catégories/tags, lore, fiche détail)
│   ├── OracleJournalViewModel.kt            # État du Journal unifié paginé (filtres système/favoris, recherche, suppression)
│   ├── CoinFlipViewModel.kt                 # État Pile ou Face + EntropySnapshot
│   ├── MagicBallViewModel.kt                # État Magic 8-Ball + EntropySnapshot
│   ├── RockPaperScissorsViewModel.kt        # État Pierre-Feuille-Ciseaux + EntropySnapshot
│   ├── DiceRollViewModel.kt                 # État lancer de dés, sélecteur rapide, verrouillage & EntropySnapshot
│   ├── RuneDrawViewModel.kt                 # État tirage de runes séquentiel, synthèse & relecture historique
│   ├── TarotDrawViewModel.kt                # État tirage Tarot (22/78, variantes, synthèse théosophique & relecture)
│   ├── YiJingDrawViewModel.kt               # État tirage Yi Jing (3 Pièces / Achillée, Pas à pas / Éclair, synthèse & relecture)
│   ├── LithomancyDrawViewModel.kt           # État Lithomancie (Tapis 13/18, Sac 3, Jour, Oui/Non & relecture spatiale)
│   ├── CharmCastingDrawViewModel.kt         # État Charm Casting (4 tapis spatiaux, 3 pioches au sac, face cachée & relecture)
│   ├── ConchyomancyDrawViewModel.kt         # État Conchyomancie (Obi 1/2 lancers + persistance différée, Croix 8, Merindinlogun Simple/Double 256, Coquillages 3)
│   ├── AstragalomancyDrawViewModel.kt       # État Astragalomancie (5 osselets Boura 35 / Asie Mineure 56 / Alphabétique 24 / Oui-Non, physique réaliste/équitable, relecture)
│   ├── KauCimDrawViewModel.kt               # État Kau Cim (Qiantong + Jiaobei Sheng/Xiao/Yin, mode puriste 3 Sheng Jiao, thème Jieqian & relecture)
│   ├── AstrologyDrawViewModel.kt            # État Astrologie (profils, recherche villes hors-ligne, Thème Natal / Transits / Synastrie / Astro-Dés & relecture)
│   ├── NumerologyDrawViewModel.kt           # État Numérologie (profils, Profil Complet / Météo / Compatibilité / Vibration Mot + Guide SHA-256 & relecture)
│   ├── DiceSetViewModel.kt                  # CRUD sets de dés + activation 1-tap + set par défaut
│   ├── CreateEditDiceSetViewModel.kt        # Éditeur grille polyèdres + presets + validation (<= 1000 dés)
│   ├── GameStatsViewModel.kt                # Stats localisées off-main-thread, analytics avancés (7j/30j/Tout) & historique paginé SQLite
│   ├── SettingsViewModel.kt                 # Mode d'interaction, profils, sauvegarde/restauration JSON (SAF) & purge ciblée
│   ├── InteractionDetectViewModel.kt        # Orchestrateur Tap/Shake & écoute capteur entropie
│   ├── InteractionEvent.kt                  # Événements TapEvent / ShakeEvent avec télémétrie
│   ├── ShakeDetector.kt                     # Écoute SensorManager (accéléromètre)
│   └── TapDetector.kt                       # Relai événements tactiles (coordonnées/durée)
└── ui/
    ├── theme/ (Color, Shapes, Theme, Type)
    ├── common/ (AppScaffold, BottomAppNavigationBar, DiceSetItemCard, EntropyComponents, FullGameHistoryList, GameHistoryDisplay, MysticCityAndZonePickers, MysticComponents, MysticDateTimePickers, OrakniumThrowMotion, StringProvider, charts/Charts, charts/MysticAdvancedCharts, charts/ChartAccessibilityFormatter, feedback/OrakniumFeedback)
    ├── components/ (MysticEightBallCanvas, OrakniumDiceCanvas)
    ├── divination/                          # Briques UI réutilisables Oracle Engine + Codex + Grimoire + ressources des 10 arts
    │   ├── codex/                           # OracleCodexScreen, OracleSymbolDetailDialog, ZoomableOracleAssetDialog, OracleLoreSheet, OracleLoreCard, OracleCodexResources
    │   ├── GrimoireEntryViewModel.kt        # Édition question, notes personnelles & favori sur tout tirage sauvegardé
    │   ├── GrimoireComponents.kt            # GrimoireQuestionInputCard & ReadingGrimoireCard
    │   ├── OracleBackNavigation.kt          # Retour unifié TopBar + Back système (NavigationBackHandler) vers l'accueil du module ou le Journal
    │   ├── OracleIntentionGuidanceCard.kt   # Bannière repliable d'intention & posture pendant la pioche (Runes, Tarot, Yi Jing, Lithomancie, Charm Casting, Conchyomancie, Astragalomancie, Kau Cim, futurs arts)
    │   ├── SpreadSelectorPanel.kt           # Sélecteur de tirage avec aperçu géométrique & option renversée
    │   ├── InteractiveDrawTray.kt           # Plateau de 24 pierres face cachée (Tap & Shake + flip 3D)
    │   ├── SpreadBoardLayout.kt             # Disposition adaptative 1, 3, 5-Croix, 6+1 + AllRunesGlyphsPreview
    │   ├── ReadingDetailAndSynthesisSection.kt # Cartes par emplacement (+ inspection Codex) & Synthèse globale
    │   ├── astragalomancy/                  # AstragalTableCanvas, AstragalomancyDrawTray, AstragalomancyResultSection, AstragalomancyResources
    │   ├── astrology/                       # NatalChartWheelCanvas, AstroProfileSheet, AstrologyDrawTray, AstrologyResultSection, AstrologyResources
    │   ├── charms/                          # CharmResources, CharmCastingMatCanvas, CharmCastingDrawTray, CharmCastingResultSection
    │   ├── conchyomancy/                    # ConchyPatternCanvas (Obi/Odu), CowrieMatCanvas (natte Ate), ConchyomancyDrawTray, ConchyomancyResultSection, ConchyomancyResources
    │   ├── kaucim/                          # QiantongCanvas, QianshiPaperCard, KauCimDrawTray, KauCimResultSection, KauCimResources
    │   ├── lithomancy/                      # OrakniumStoneCanvas, LithomancyMatCanvas, LithomancyDrawTray, LithomancyResultSection, LithomancyResources
    │   ├── numerology/                      # NumerologyMandalaCanvas, InclusionGridCard, NumerologyDrawTray, NumerologyResultSection, NumerologyResources
    │   ├── runes/RuneResources.kt           # Mappers @DrawableRes/@StringRes & codec log RUNES
    │   ├── tarot/                           # TarotCardComponents (Canvas mineurs), TarotDrawTray, TarotSpreadBoardLayout, TarotSynthesisAndDetailSection, TarotResources
    │   └── yijing/                          # YiJingHexagramCanvas, YiJingDrawTray, YiJingReadingResultSection, YiJingResources
    └── screens/ (MenuScreen, OracleJournalScreen, SettingsScreen, GameStatsScreen, DiceSetManagementScreen, CreateEditDiceSetScreen, DiceRollScreen, InfoScreen, coinflip/, magicball/, rps/, runes/, tarot/, yijing/, lithomancy/, charms/, conchyomancy/, astragalomancy/, kaucim/, astrology/, numerology/)
```

---

## 4. Cartographie des Fichiers Clés

| Chemin relatif | Responsabilité | Statut |
| :--- | :--- | :--- |
| `AGENTS.md` | Index documentaire, stack, skills et garde-fous | Actif |
| `docs/ARCHITECTURE.md` | Architecture Clean MVVM, Use Cases, Room & cartographie | Actif |
| `docs/CODING_STANDARDS.md` | Conventions Kotlin/Compose, Edge-to-Edge, Room, Hilt, R8 & tests | Actif |
| `docs/DECISIONS.md` | Journal des décisions d'architecture (ADR-001 à ADR-032) | Actif |
| `ROADMAP.md` | Roadmap modulaire Divination, UX (`UX-1..UX-5`), Runes, Tarot, Yi Jing, Lithomancie, Charm Casting, Conchyomancie, Astragalomancie, Kau Cim, Astrologie, Numérologie & Recettage (`D1..D9` + `R1..R3`) | Actif |
| `docs/runes/RUNES_FUTHARK_REFERENCE.md` | Source de vérité des 24 runes (Ancien Futhark) | Actif |
| `docs/runes/RUNES_TIRAGES_ET_SYNTHESE.md` | Source de vérité des tirages (1/3/5/7) et de la synthèse | Actif |
| `docs/tarot/TAROT_MARSEILLE_REFERENCE.md` | Source de vérité des 78 lames du Tarot de Marseille | Actif |
| `docs/tarot/TAROT_TIRAGES_ET_SYNTHESE.md` | Source de vérité des 5 tirages Tarot et de la réduction théosophique | Actif |
| `docs/yijing/YIJING_HEXAGRAMMES_REFERENCE.md` | Source de vérité des 8 Trigrammes Ba Gua & 64 Hexagrammes du Roi Wen | Actif |
| `docs/yijing/YIJING_TIRAGES_ET_SYNTHESE.md` | Source de vérité des méthodes (Pièces / Achillée), traits mutants & synthèse | Actif |
| `docs/lithomancy/LITHOMANCIE_PIERRES_REFERENCE.md` | Source de vérité des 13 pierres traditionnelles + 5 cristaux étendus | Actif |
| `docs/lithomancy/LITHOMANCIE_TIRAGES_ET_SYNTHESE.md` | Source de vérité du jet spatial 2D, clusters, pioche au sac & Oui/Non | Actif |
| `docs/charm_casting/CHARM_CASTING_REFERENCE.md` | Source de vérité des 26 breloques + Significateur du Charm Casting | Actif |
| `docs/charm_casting/CHARM_CASTING_TIRAGES_ET_SYNTHESE.md` | Source de vérité des 4 tapis spatiaux, pioches au sac, superpositions & cônes directionnels | Actif |
| `docs/conchyomancy/CONCHYOMANCIE_REFERENCE.md` | Source de vérité des cauris, 5 figures *Obi*, 16+1 *Odu Merindinlogun* & 6 coquillages intuitifs | Actif |
| `docs/conchyomancy/CONCHYOMANCIE_TIRAGES_ET_SYNTHESE.md` | Source de vérité des rituels Obi (confirmation), Croix 8, natte *Ate* 16 (Simple/Double) & coquillages 3 | Actif |
| `docs/astragalomancy/ASTRAGALOMANCIE_REFERENCE.md` | Source de vérité des faces d'osselets (`1/3/4/6`, probas `10/40/40/10 %`), Boura (35), Asie Mineure (56) & Acrostiche (24) | Actif |
| `docs/astragalomancy/ASTRAGALOMANCIE_TIRAGES_ET_SYNTHESE.md` | Source de vérité des tirages à 4/5 osselets, variante alphabétique et synthèse par degré d'augure | Actif |
| `docs/kau_cim/KAU_CIM_REFERENCE.md` | Source de vérité des 100 bâtonnets *Qianshi*, grades (`6/24/30/26/14 %`), Qiantong & Jiaobei | Actif |
| `docs/kau_cim/KAU_CIM_TIRAGES_ET_SYNTHESE.md` | Source de vérité du rituel 2 temps (secousse + validation Jiaobei), grille *Jieqian* & synthèse *Wu Wei* | Actif |
| `docs/astrology/ASTROLOGIE_REFERENTIEL.md` | Source de vérité des 14 corps célestes, 12 Signes, 12 Maisons (Placidus/Whole Sign/Equal/Porphyry) & Aspects | Actif |
| `docs/astrology/ASTROLOGIE_CALCULS_ET_SYNTHESE.md` | Source de vérité des éphémérides hors-ligne (Meeus/JPL), Temps Sidéral, transits, synastrie & synthèse | Actif |
| `docs/numerology/NUMEROLOGIE_REFERENCE.md` | Source de vérité de la table pythagoricienne, des nombres `1..9`, Maîtres Nombres (`11/22/33`), Dettes Karmiques & Grille d'Inclusion | Actif |
| `docs/numerology/NUMEROLOGIE_CALCULS_ET_SYNTHESE.md` | Source de vérité du calcul des nombres clés, cycles, réalisations, flèches, compatibilité & vibration d'un mot | Actif |
| `PLAY_STORE.md` | Fiche Store 4 langues + release notes | Actif |
| `POLITIQUE_DE_CONFIDENTIALITE.md` | Politique de confidentialité 100 % hors-ligne | Actif |
| `app/src/main/java/fr/antoinehory/divination/domain/divination/*` | Socle modulaire Oracle Engine, Ancien Futhark, Tarot de Marseille, Yi Jing, Spatial 2D, Lithomancie, Charm Casting, Conchyomancie, Astragalomancie, Kau Cim, Astrologie & Numérologie pur Kotlin | Actif |
| `app/src/main/java/fr/antoinehory/divination/domain/usecase/*` | 5 use cases pur Kotlin testables sur JVM | Actif |
| `app/src/main/java/fr/antoinehory/divination/domain/entropy/*` | Générateur de graine SHA-256 & contrat d'entropie pur Kotlin | Actif |
| `app/src/main/java/fr/antoinehory/divination/data/backup/OrakniumBackupCodec.kt` | Codec JSON pur Kotlin (zéro réflexion, R8-safe) pour export/import hors-ligne | Actif |
| `app/src/main/java/fr/antoinehory/divination/data/sensors/SensorEntropyCollector.kt` | Capture capteurs matériels (gyroscope/accéléromètre) | Actif |
| `app/src/main/java/fr/antoinehory/divination/ui/components/*` | Visuels Canvas sur mesure (`MysticEightBallCanvas`, `OrakniumDiceCanvas`) | Actif |
| `app/src/main/java/fr/antoinehory/divination/ui/divination/*` | Composants Compose réutilisables (`OracleBackNavigation`, `OracleIntentionGuidanceCard`, `GrimoireComponents`, `GrimoireEntryViewModel`, Runes, Tarot, Yi Jing, Lithomancie, Charm Casting, Conchyomancie, Astragalomancie, Kau Cim, Astrologie, Numérologie, Codex) | Actif |
| `app/src/main/java/fr/antoinehory/divination/data/database/AppDatabase.kt` | Base Room v6 + migrations `1->2->3->4->5->6` + schémas `2.json`..`6.json` | Actif |
| `app/src/main/assets/cities_offline.bin` | Gazetteer hors-ligne GeoNames GZIP (`CC-BY 4.0`, 47 086 villes, 855,2 Ko, format 7 col. avec région/dépt & population) | Actif |
| `app/src/main/java/fr/antoinehory/divination/ui/screens/InfoScreen.kt` | Fiche développeur standardisée (GitHub, Play Store, version dynamique, garantie vie privée, attribution GeoNames `CC-BY 4.0`) | Actif |
| `app/src/main/java/fr/antoinehory/divination/domain/audio/*` | Synthétiseur PCM pur Kotlin `ChillPcmSynthesizer` & contrat `ChillAudioPlayer` | Actif |
| `app/src/main/java/fr/antoinehory/divination/data/audio/AndroidChillAudioEngine.kt` | Moteur audio `AudioTrack` lifecycle-aware & respectueux du mode silencieux | Actif |
| `app/src/main/java/fr/antoinehory/divination/ui/common/feedback/OrakniumFeedback.kt` | Contrôleur unifié `LocalOrakniumFeedback` (`HapticFeedbackConstants` + sons chill) | Actif |
| `app/src/main/java/fr/antoinehory/divination/ui/common/MysticDateTimePickers.kt` | Sélecteurs à rouleaux crantés `MysticBirthDatePickerDialog` & `MysticBirthTimePickerDialog`, champs cliquables localisés & helpers purs `MysticDateTimeDefaults` | Actif |
| `app/src/main/java/fr/antoinehory/divination/ui/common/MysticCityAndZonePickers.kt` | Carte `MysticValidatedLocationCard`, dialogues plein-hauteur `MysticCitySearchDialog` (25 résultats, état vide + bascule GPS manuel) & `MysticTimeZonePickerDialog` (`ZoneId`) | Actif |
| `app/src/main/java/fr/antoinehory/divination/ui/common/OrakniumThrowMotion.kt` | Helpers mathématiques purs (`ThrowMotionMath`) & chorégraphies Compose 60 fps `graphicsLayer` (`rememberReducedMotionEnabled`, `rememberActiveShakeWave`, `rememberCastTimeline`, `rememberDrawEmergence`) — ADR-032 | Actif |
| `app/src/test/java/fr/antoinehory/divination/*` | Suite unitaire JVM (`ConvertersTest`, `LaunchLogRepositoryImplTest`, `OrakniumBackupCodecTest`, `ChillPcmSynthesizerTest`, `ChartAccessibilityFormatterTest`, `MysticDateTimeDefaultsTest`, `ThrowMotionMathTest`, `EntropySeedGeneratorTest`, `RuneDomainTest`, `TarotDomainTest`, `YiJingDomainTest`, `LithomancyDomainTest`, `CharmCastingDomainTest`, `ConchyomancyDomainTest`, `AstragalomancyDomainTest`, `KauCimDomainTest`, `AstrologyDomainTest`, `NumerologyDomainTest`, `OracleCodexTest`, `ComputeAdvancedStatsUseCaseTest`, `DomainUseCasesTest`, `GameViewModelsTest`, `RuneDrawViewModelTest`, `TarotDrawViewModelTest`, `YiJingDrawViewModelTest`, `LithomancyDrawViewModelTest`, `CharmCastingDrawViewModelTest`, `ConchyomancyDrawViewModelTest`, `AstragalomancyDrawViewModelTest`, `KauCimDrawViewModelTest`, `AstrologyDrawViewModelTest`, `NumerologyDrawViewModelTest`, `OracleJournalViewModelTest`, `GrimoireEntryViewModelTest`, `ManagementAndStatsViewModelsTest`) | Actif |
| `app/src/test/java/fr/antoinehory/divination/tools/PlayStoreAssetsGeneratorTest.kt` | Générateur JVM des visuels Store (`512x512` et `1024x500`) | Actif |
| `app/src/androidTest/java/fr/antoinehory/divination/AppDatabaseInstrumentedTest.kt` | Tests instrumentés DAO Room & migrations `1->2->3->4->5->6` (`user_profiles`, `divination_readings` Grimoire) | Actif |
