# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [3.0.0] - 2026-12-13

### Added
- **Lot R3.3 — Physical Throw Choreographies (60 fps `graphicsLayer`, ADR-032):**
  - Added pure-Kotlin `ThrowMotionMath` and reusable Compose helpers (`rememberReducedMotionEnabled`, `rememberActiveShakeWave`, `rememberCastTimeline`, `rememberDrawEmergence`) in `ui/common/OrakniumThrowMotion.kt` (covered by `ThrowMotionMathTest`).
  - Added 2-phase throw choreographies (*agitation / vessel shake* → *ballistic radial flight, spin, staggered landing & bounce*) across spatial mats (`LithomancyMatCanvas`, `CharmCastingMatCanvas`, `CowrieMatCanvas` 16 cowries), cleromancy & rituals (`AstragalTableCanvas`, `ObiThrowCard`, `CrossEightBoard`, `QiantongCanvas` with emerging bamboo stick & `JiaobeiBlocksVisual` arc toss, `YiJingDrawTray` spinning coins & yarrow stalk split, `AstroDiceOutcomeCard`), velvet pouches, and `OrakniumDiceCanvas` (intermediate face cycling, parabolic jump, roll & staggered bounce for unlocked dice while keeping locked dice anchored).
  - Guarded replay animations (`animateCast` / `animateReveal` disabled on `?readingId=` history replay), synchronized haptic `SELECT` cues on impact, and honored system reduced-motion (`ANIMATOR_DURATION_SCALE`).
- **Lots R3.1 & R3.2 — Profile Ergonomics & High-Density Offline City Gazetteer (~47k Cities):**
  - Added `MysticBirthDatePickerDialog` & `MysticBirthTimePickerDialog` notched wheel pickers (with decade quick-jump strip and `CLOCK_TICK` haptics) in `AstroProfileSheet` and `NumerologyDrawTray`.
  - Replaced the initial city sample with a compressed GeoNames GZIP database (`assets/cities_offline.bin`, 47 086 cities, `CC-BY 4.0`, zero `INTERNET` permission), accent/hyphen-normalized relevance search, full-height `MysticCitySearchDialog`, explicit `MysticValidatedLocationCard`, and searchable `MysticTimeZonePickerDialog`.
- **Lots R1 & R2 — Scalability, Grimoire, Offline Backup, Chill Audio/Haptics & Quality Pass:**
  - Moved `ComputeGameStatsUseCase` / `ComputeAdvancedStatsUseCase` off the main thread, added Room SQLite pagination for full history (`LaunchLogDao`, `DivinationReadingDao`), personal Grimoire (question, notes, favorites via Room `v6` / `MIGRATION_5_6`), and R8-safe JSON export/import (`OrakniumBackupCodec`, SAF).
  - Added pure-Kotlin PCM `ChillPcmSynthesizer`, lifecycle-aware `AndroidChillAudioEngine`, unified `LocalOrakniumFeedback` (native `HapticFeedbackConstants` + gentle sounds persisted in DataStore), TalkBack semantics on interactive canvases, adaptive layout polish, and 5-locale string audits (`EN, FR, ES, DE, PT`).
- **Lots D1–D4 & D7–D9 — Modular Oracle Engine Expansion & Codex (`UX-1..UX-5`):**
  - Added **Tarot de Marseille** (78 cards, 5 spreads, theosophical reduction), **Yi Jing** (64 hexagrams, 3 coins & 49 yarrow stalks), **Lithomancy** (18 stones, 2D spatial mat & bag draw), **Charm Casting** (26 charms + significator, 4 mats), **Conchyomancy** (Obi 4, Cross 8, 16 Odu Merindinlogun, 3 shells), **Astragalomancy** (4/5 knucklebones, weighted faces `1/3/4/6`, Boura & Asia Minor oracles), and **Kau Cim** (100 Qianshi sticks, Qiantong & Jiaobei 2-step ritual).
  - Added illustrated **Oracle Codex** (`OracleCodexScreen`), **Oracle Journal**, **Oracle Intention Guidance Card**, and advanced charts (`Charts.kt`, `MysticAdvancedCharts.kt`).
- **Lot D6 — Pythagorean Numerology (Full Profile, Personal Weather, Compatibility & Word Vibration):**
  - Added pure-Kotlin numerology engine (`PythagoreanTable` with Unicode NFD normalization, ligature expansion, Y-as-vowel toggle, Master Numbers `11/2`, `22/4`, `33/6`, and Karmic Debts `13, 14, 16, 19`, `CalculateNumerologyProfileUseCase`, `InterpretNumerologyProfileUseCase`, `NumerologyReadingCodec`) computing Life Path, Expression, Soul Urge, Personality, Active, Hereditary, Maturity, Personal Year/Month/Day + 12-month forecast, 4 Pinnacles & Challenges, 1–9 Inclusion Grid, Pythagorean Arrows, 2-profile compatibility, and Word Vibration with optional SHA-256 Guide Number.
  - Added `NumerologyMandalaCanvas`, `InclusionGridCard`, `NumerologyNumberBadgeCanvas` (Codex), `NumerologyDrawViewModel`, `NumerologyDrawScreen` reusing Room `v5` `user_profiles` (`AstroProfileSheet`) and `divination_readings` (`systemType = "NUMEROLOGY"`, zero migration), `ic_numerology_menu.xml`, localized `strings_numerology.xml` (5 locales), 16-entry `NumerologyCodexProvider`, `GameType.NUMEROLOGY`, and Numerology analytics in `ComputeAdvancedStatsUseCase` / `GameStatsScreen`.
  - Added `NumerologyDomainTest`, `NumerologyDrawViewModelTest`, and updated `OracleCodexTest`, `ComputeAdvancedStatsUseCaseTest`, `DomainUseCasesTest`, and `ManagementAndStatsViewModelsTest`.
- **Lot D5 — Western Tropical Astrology (Offline Ephemerides, Natal/Transits/Synastry & Astro-Dice):**
  - Added pure-Kotlin astronomical engine (`AstroEphemerisEngine`, `CalculateHousesUseCase`, `ComputeAspectsUseCase`, `InterpretAstrologyChartUseCase`) implementing Meeus & JPL Standish algorithms offline (Sun through Pluto, True Nodes, Chiron, Mean Lilith, retrograde speed, Nutation, Local Sidereal Time), 4 house systems (Placidus with Porphyry polar fallback `|lat| >= 66.5°`, Whole Sign, Equal, Porphyry), unknown birth time support, aspect configurations (Grand Trine, T-Square, Stellium, Yod), and SHA-256 seeded Astro-Dice.
  - Added Room `v5` (`UserProfileEntity` / `user_profiles` table, `UserProfileDao`, `MIGRATION_4_5`) and compact offline city gazetteer (`assets/cities_offline.bin`, `CityGazetteerParser`, `OfflineCityRepository`).
  - Added `NatalChartWheelCanvas` (360° interactive single/bi-wheel), `AstroProfileSheet` (shared between `AstrologyDrawScreen` and `SettingsScreen`), 28 astrology `VectorDrawable` assets, localized `strings_astrology.xml` (5 locales), 49-entry `AstrologyCodexProvider`, `GameType.ASTROLOGY`, and Astrology analytics in `ComputeAdvancedStatsUseCase` / `GameStatsScreen`.
  - Added `AstrologyDomainTest`, `AstrologyDrawViewModelTest`, updated `OracleCodexTest`, `ComputeAdvancedStatsUseCaseTest`, `DomainUseCasesTest`, `ManagementAndStatsViewModelsTest`, and `AppDatabaseInstrumentedTest` (`user_profiles` & `MIGRATION_4_5`).

### Changed
- Bumped `versionCode = 12` / `versionName = "3.0.0"` for production release.

## [2.7.0] - 2026-12-06

### Added
- **Viking Runes (Elder Futhark) & Modular Oracle Engine:**
  - Built pure-Kotlin modular divination core (`domain/divination/`) and Elder Futhark module (`Rune` with all 24 runes and 9 non-reversible symmetric runes, `RuneSpreadType` with 1, 3, 5-Cross, and 7-Odin spreads, `DrawOracleSymbolUseCase` without replacement, and `InterpretRuneReadingUseCase` with Position × Orientation modulation, Ætt dominance, fluidity balance, 10 rune synergies, and final counsel).
  - Created 24 custom `VectorDrawable` glyphs (`ic_rune_01_fehu.xml` … `ic_rune_24_othala.xml`), `ic_rune_stone_back.xml`, `ic_rune_menu_emblem.xml`, and modular `strings_runes.xml` across all 5 maintained locales (`values/`, `values-fr`, `values-es`, `values-de`, `values-pt`).
  - Added reusable `ui/divination/` components (`SpreadSelectorPanel`, `InteractiveDrawTray` with Tap/Shake + 3D reveal, adaptive `SpreadBoardLayout`, `ReadingDetailAndSynthesisSection`), `RuneDrawViewModel`, `RuneDrawScreen` (responsive 2-pane landscape/tablet support + recent reading replay), and 5th hub card in `MenuScreen`.
  - Added `DivinationReadingEntity` (`divination_readings`), pure-Kotlin `DrawnItemsJsonCodec`, `DivinationReadingDao`, `DivinationReadingRepository`, `GameType.RUNES`, and non-destructive Room `MIGRATION_3_4` (database v4).
  - Added `RuneDomainTest`, `RuneDrawViewModelTest`, updated `DomainUseCasesTest`, `ManagementAndStatsViewModelsTest`, and `AppDatabaseInstrumentedTest` (`MIGRATION_3_4` + `1 -> 2 -> 3 -> 4`).

### Changed
- Upgraded build & Android SDK stack to AGP `9.5.3`, Gradle `9.6.0`, `compileSdk = 37` / `targetSdk = 37` (Android 17), Dagger Hilt `2.61`, and AndroidX dependencies, bumping `versionCode = 11` / `versionName = "2.7.0"`.

## [2.6.0] - 2026-12-06

### Added
- **Neon5K-Inspired Hybrid Hardware + SHA-256 Entropy RNG:**
  - Added pure-Kotlin `EntropySnapshot` & `EntropySeedGenerator` (`domain/entropy/`) and lifecycle-scoped `SensorEntropyCollector` (`data/sensors/`) combining live gyroscope/accelerometer vectors, touch coordinates & duration (`captureArenaTapEntropy`), high-precision `System.nanoTime()` delta, draw counter, and `SecureRandom` salt into a `SHA-256` seed.
  - Added interactive `SHA-256 #XXXXXX` badge and `EntropyTraceDialog` across all 4 mini-games (`MagicBallScreen`, `CoinFlipScreen`, `RockPaperScissorsScreen`, `DiceRollScreen`).
- **Clean Architecture & Domain Use Cases:**
  - Extracted pure Kotlin use cases (`GetCoinFlipResultUseCase`, `GetRpsOutcomeUseCase`, `PickMagicBallAnswerUseCase`, `RollDiceSetUseCase`, `ComputeGameStatsUseCase`).
  - Added `StringProvider`, `AppDispatchers`, `RepositoryModule`, and explicit Room migrations (`MIGRATION_1_2`, `MIGRATION_2_3`) with `index_launch_logs_gameType`.
- **Testing & Play Store Assets:**
  - Added JVM unit test suite covering converters, repositories, `EntropySeedGeneratorTest`, domain use cases, and all ViewModels (including `EntropySnapshot` propagation).
  - Added `AppDatabaseInstrumentedTest` covering Room DAOs and migrations `1 -> 2 -> 3`.
  - Added `PlayStoreAssetsGeneratorTest` (`-PgenerateStoreAssets=true`) producing `512x512` icon and `1024x500` feature graphic in `docs/play_store_assets/`.
- **Documentation & Governance:**
  - Added `AGENTS.md`, `docs/ARCHITECTURE.md`, `docs/CODING_STANDARDS.md`, `docs/DECISIONS.md` (ADR-001 to ADR-012), `PLAY_STORE.md`, and `POLITIQUE_DE_CONFIDENTIALITE.md`.

### Changed
- **Mystic Arcana Visual Overhaul & Custom Canvas Artwork:**
  - Redesigned the app palette (`#1A0736` / `#0D031F` cosmic backdrop, `#251146` amethyst cards, `#FFC947` celestial gold, `#4CD994` emerald, `#5CE1E6` cyan), fixed `Type.kt` (`bodyLarge` from `36.sp` to `16.sp`), and upgraded `Charts.kt` with high-contrast `OrakniumChartPalette`.
  - Built cached `Canvas` visuals (`MysticEightBallCanvas`, polyhedral `OrakniumDiceCanvas` D2–D20 with D6 pips & lock glow, 3D `rotationY` coin flip, RPS arcane triad) and a new adaptive launcher icon foreground (`ic_launcher_foreground_mystic.xml`).
- **Target API 36 & Dependency Stack:**
  - Updated `compileSdk` and `targetSdk` to `36` (Android 16), bumped `versionCode = 10` / `versionName = "2.6.0"`, upgraded Kotlin `2.2.10`, KSP2 `2.3.13`, Compose BOM `2026.02.01`, Room `2.8.5`, Lifecycle `2.9.4`, Navigation `2.9.7`, and Core Splashscreen `1.2.0`.
- **Edge-to-Edge, Lifecycle & Compose Performance:**
  - Added Android 12+ `installSplashScreen()`, full `enableEdgeToEdge` with `isNavigationBarContrastEnforced = false`, `WindowInsets.safeDrawing` + `consumeWindowInsets`, lifecycle-aware `ShakeDetector` (`RESUMED` only), `collectAsStateWithLifecycle()`, `graphicsLayer` animations, and zero-allocation Canvas/list optimizations (`Modifier.drawWithCache`).
- **Info Screen & Localization:**
  - Aligned `InfoScreen` with dynamic version/build code, GitHub repository link, Play Store rate/more-apps buttons, and offline privacy card; completed translations across all 34 `values*/strings.xml` locales.

### Fixed
- **ViewModels & Release Build:**
  - Replaced `AndroidViewModel` with pure `ViewModel` + `StringProvider`; fixed `DiceSetViewModel` init race & active set reassignment on deletion; removed `!!` and added loading state in `CreateEditDiceSetViewModel`; introduced `ClearStatsTarget` in `SettingsViewModel`.
  - Enabled full R8 `isShrinkResources = true` and `EdgeToEdge.enable*` ProGuard rules for Release builds.

## [2.5.1] - 2025-08-09

### Fixed
- **UI:**
  - Fix D10 and D20 display
  - Fix overall ui 
- **UX:**
  - limit the max number of dices from each set to 1000

## [2.5] - 2025-08-09

### Added
- **Dice sets management:**
  - Create, modify, delete, copy and load dice sets.
- **Launches history display:**
  - Added a new functionality which displays the last 10 launches of each minigame.
  - Added a new functionality which displays launches history of each minigame in their stats screen.

### Changed
- **Settings:**
  - Added the choice of game data to erase
- **Bottom Menu:**
  - A brand new menu bar at the bottom of the app

### Fixed
- **Gradle:**
  - Upgrade AGP version from 8.5.0 to 8.12.0
  - Upgrade Kotlin version from 2.0.0 to 2.2.0
  - Upgrade KSP version from 2.0.0-1.0.21 to 2.2.0-2.0.2
  - Upgrade Room version from 2.6.1 to 2.7.2
- **Build Warnings:**
  - Changing deprecated functions

## [2.4] - 2025-08-08

### Changed
- **Target SDK:**
  - Following Play Console warning, I had to change target SDK from 34 to 35.
- **Screen:**
  - Improved UI for landscape orientation.

## [2.3] - 2025-08-07

### Added
- **Launches statistics:** 
    - Added a new functionality which logs the launches of each minigames and displays stats.
- **Localization:** Added more translations for key UI strings in multiple languages:
    - Turkish - tr
    - Hebrew - he
    - Vietnamese - vi
    - Thai - th
    - Polish - pl
    - Czech - cs
    - Croatian - hr
    - Slovak - sk
    - Slovenian - sl
    - Finnish - fi
    - Hungarian - hu
    - Swedish - sv
    - Norwegian - no
    - Bulgarian - bg
    - Danish - da
    - Chinese (Traditional) - zh-TW
    - Chinese (Traditional) - zh-HK)

### Changed
- **Localization:**
    - extraction of hardcoded text from the info page for internationalization.

### Fixed
- **Gradle dependencies:**
    - Changing many versions of libraries for using the stables ones instead of the last ones. It worked until I wanted to use ksp 

## [2.2] - 2025-07-28

### Added
- **Localization:** Added translations for key UI strings in multiple languages:
    - French (fr)
    - Japanese (ja)
    - Arabic (ar)
    - Spanish (es)
    - Italian (it)
    - German (de)
    - Dutch (nl)
    - Russian (ru)
    - Romanian (ro)
    - Greek (el)
    - Portuguese (pt)
    - Korean (ko)
    - Chinese (Simplified) (zh-CN)
    - Hindi (hi)
    - Indonesian (in)
- **Interaction System:**
    - Defined a clear `InteractionEvent` interface and specific event objects (`ShakeEvent`, `TapEvent`, `BlowEvent`) for better event handling.
    - Implemented dedicated ViewModels for each interaction type: `ShakeDetectViewModel`, `TapDetectViewModel`, (and presumably `BlowDetectViewModel`).
    - Introduced an `InteractionDetectViewModel` to orchestrate various interaction methods (shake, tap, blow) based on user preferences.
- **Settings Screen:**
    - Improved logic for requesting microphone permission on the Settings screen.
    - Added rationale and permanently denied dialogs for microphone permission.

### Changed
- **Interaction System Refactoring:**
    - Refactored interaction detection logic into a more modular and maintainable structure with separate detector ViewModels and an orchestrator ViewModel.
    - Standardized event emission from specific detectors to the orchestrator.
- **Code Structure:**
    - Ensured `InteractionPreferences` data class is correctly located in the `data` package and imported appropriately across UI and ViewModel layers.
- **String Resources:**
    - Updated English base strings for clarity and consistency.

### Fixed
- **ViewModel Logic:**
    - Resolved issues with `InteractionEvent` and specific event object (e.g., `TapEvent`, `ShakeEvent`) resolution across different ViewModel files by ensuring proper imports and single definitions.
    - Corrected import paths for `InteractionPreferences` in `SettingsScreen.kt` and other relevant files.
    - Addressed potential cooldown conflicts and ensured specific detectors reset their state correctly via `completeInteractionProcessing()` callbacks from the orchestrator.
- **Shake Detection:**
    - Refined shake detection algorithm in `ShakeDetectViewModel` for more reliable event triggering.

## [2.1] - 2025-07-24

### Added
- `README.md` file for the project. (7c0fc59)

### Changed
- Improved Dice Roll functionality and visual colors. (575d023)
- Improvements to Rock Paper Scissors (Shifoumi). (adbbd30)

## [2.0] - 2025-07-24

### Changed
- General application improvements. (ae60a09)
- Started replacing hardcoded text with string resources. (ae60a09)
- Visuals added for the Coin Flip feature. (ae60a09)
- Added basic functionalities for other sub-applications. (aaa284e)

### Fixed
- Addressed feedback from the Play Console. (4ff206d)

## [1.2] - 2025-07-24

### Changed
- Significant UI improvements. (4f894e6)
- UI improvements and replacement of the old icon with a new one. (6b4314d)

## [1.1] - 2025-07-21

### Added
- New features including a home page with a menu. (27b60a0)
- Menu links to 4 activities including the Magic 8 Ball. (27b60a0)
- Information button added. (27b60a0)

### Changed
- Basic interface improvements (full screen and title bar removal). (79bf8b2)

## [1.0] - 2025-07-07

### Added
- Start of the Divination app development. (b387b24)

### Changed
- `.gitignore` improvements. (489bcbd)
- Git repository cleanup. (114aeb6)

# Template

## [X.X] - XXXX-XX-XX

### Added
- **title 1:**
  - item 1.1
- **title 2:**
  - item 2.1

### Changed
- **title 1:**
  - item 1.1
- **title 2:**
  - item 2.1

### Fixed
- **title 1:**
  - item 1.1
- **title 2:**
  - item 2.1