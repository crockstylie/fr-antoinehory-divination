# CODING_STANDARDS.md — Standards de Code & Best Practices (Oraknium)

> Ce document définit les conventions Kotlin, Jetpack Compose, Room, Hilt et de test appliquées à **Oraknium** (`fr.antoinehory.divination`).

---

## 1. Conventions Kotlin & Pureté du Domaine

- **Pureté absolue de `domain/usecase/`** :
  - Aucun import `android.*`, `androidx.*` ou Hilt runtime complexe dans les use cases : logique 100 % Kotlin pur testable en quelques millisecondes via `./gradlew :app:testDebugUnitTest`.
- **ViewModels sans `AndroidViewModel`** :
  - Utiliser `androidx.lifecycle.ViewModel` + `StringProvider` (`ui/common/StringProvider.kt`) afin de ne jamais coupler les ViewModels à `Application` ou `Context`.
  - Injecter `Random`, délais d'animation et `AppDispatchers` via un constructeur `internal` dédié aux tests unitaires déterministes.
- **Immuabilité & Null-safety** :
  - Proscrire `!!` : préférer `?:`, `let`, `require(...)` ou des retours anticipés explicites (ex. `CreateEditDiceSetViewModel#saveDiceSet`).
  - Modéliser les états et cibles d'action avec des `sealed interface` explicites (`ClearStatsTarget`, `UiEvent`, `InteractionEvent`).

---

## 2. Coroutines, Cycle de Vie & Capteurs

- **Collecte consciente du cycle de vie** :
  - Collecter les `StateFlow` dans Compose via `collectAsStateWithLifecycle()`.
  - Collecter les événements d'interaction (`interactionEvent`) avec `repeatOnLifecycle(Lifecycle.State.RESUMED)` et `rememberUpdatedState` pour éviter les réabonnements inutiles lors des recompositions.
- **Gestion stricte de l'accéléromètre (`ShakeDetector`)** :
  - Utiliser `LifecycleResumeEffect` sur les 4 écrans de jeu pour appeler `interactionViewModel.setDetectionActive(true)` au premier plan et `false` dès que l'écran passe en pause/arrière-plan.
- **Dispatchers injectables (`AppDispatchers`)** :
  - Isoler les opérations bloquantes DAO/DataStore hors du Main Thread via `Dispatchers.IO`.

---

## 3. Jetpack Compose, Edge-to-Edge & Performance

- **Edge-to-Edge natif** :
  - Appeler `enableEdgeToEdge(...)` **avant** `super.onCreate()` dans `MainActivity`, et forcer `window.isNavigationBarContrastEnforced = false` (API 29+).
  - Configurer `contentWindowInsets = WindowInsets.safeDrawing` sur les `Scaffold` et consommer proprement `paddingValues` via `.consumeWindowInsets(paddingValues)` (ne jamais empiler `imePadding()` par-dessus un `Scaffold` qui consomme déjà `safeDrawing`).
  - Dans `BottomAppNavigationBar`, appliquer `windowInsetsPadding(BottomAppBarDefaults.windowInsets)` à l'intérieur d'une `Surface` pleine largeur pour éviter les coupures visuelles derrière la barre gestuelle.
- **Zéro allocation inutile en recomposition / `Canvas`** :
  - Pré-allouer avec `remember` les `Rect`, `SimpleDateFormat` (indexé par `Locale`) et tris/agrégations dérivés (`Charts.kt`, `FullGameHistoryList.kt`).
  - Animer l'opacité via `Modifier.graphicsLayer { alpha = ... }` plutôt que de re-mesurer des `alpha` inline sur des arbres complexes.
  - Utiliser `painterResource(...)` plutôt que de convertir des drawables vectoriels en `Bitmap` à chaque recomposition (`CoinFlipScreen`).
  - Fournir des `key` et `contentType` stables sur tous les `LazyColumn` / `LazyVerticalGrid`.
- **Clics plein écran propres** :
  - Toujours passer `interactionSource = remember { MutableInteractionSource() }` et `indication = null` sur les `.clickable` couvrant tout un écran de jeu pour éviter les effets de vague indésirables.

---

## 4. Persistance Room, DataStore & Hilt

- **Room non-destructif** :
  - Exporter les schémas JSON (`app/schemas/`) via KSP (`room.schemaLocation`).
  - Ajouter systématiquement des `Migration` explicites (`MIGRATION_1_2`, `MIGRATION_2_3`) et ne jamais utiliser `fallbackToDestructiveMigration()`.
  - Indexer les colonnes de filtrage/agrégation fréquentes (`launch_logs.gameType`).
- **DataStore robuste** :
  - Lire les enums persistés (`InteractionMode`) via `runCatching { InteractionMode.valueOf(...) }.getOrDefault(InteractionMode.TAP)` et appliquer `.distinctUntilChanged()`.
- **Hilt DI propre** :
  - Utiliser `@param:ApplicationContext` sur les constructeurs Kotlin (`AndroidStringProvider`, `UserPreferencesRepositoryImpl`) pour éviter les avertissements Kotlin 2.2+.

---

## 5. Build Release R8, Tests & Générateurs

- **R8 global (`app/build.gradle.kts`)** :
  - `isMinifyEnabled = true` et `isShrinkResources = true` en `release` sans `packageScope` partiel.
  - Règles `app/proguard-rules.pro` conservant `EdgeToEdge.enable*` et les entités/modèles sérialisés.
- **Suite de tests automatisée** :
  - Tests unitaires JVM (`app/src/test/`) sans dépendance Android (`FakeStringProvider`, `FakeLaunchLogRepository`, `FakeDiceSetDao`, `FakeUserPreferencesRepository`, `MainDispatcherRule`).
  - Tests instrumentés Room (`app/src/androidTest/.../AppDatabaseInstrumentedTest.kt`) couvrant les DAO et les migrations `1 -> 2 -> 3`.
- **Générateur Store isolé** :
  - `PlayStoreAssetsGeneratorTest.kt` est conditionné par `-PgenerateStoreAssets=true` (`Assume.assumeTrue`) afin de laisser `docs/` intact pendant `./gradlew :app:testDebugUnitTest`.
