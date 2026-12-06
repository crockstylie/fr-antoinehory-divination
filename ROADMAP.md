# ROADMAP.md — Module Divination Modulaire & Tirage de Runes Vikings (Oraknium)

> Plan d'architecture et d'exécution incrémentale pour intégrer le **tirage de runes Vikings (Ancien Futhark)** dans **Oraknium** tout en posant un **socle modulaire réutilisable** pour les futurs systèmes divinatoires (**Tarot**, oracles, Yi Jing, etc.).
>
> **Sources de vérité associées :**
> - [`docs/runes/RUNES_FUTHARK_REFERENCE.md`](./docs/runes/RUNES_FUTHARK_REFERENCE.md) — Référentiel complet des 24 runes (endroit, renversée, mots-clés, géométrie XML)
> - [`docs/runes/RUNES_TIRAGES_ET_SYNTHESE.md`](./docs/runes/RUNES_TIRAGES_ET_SYNTHESE.md) — Tirages (1, 3, 5, 7 runes), emplacements et algorithme de synthèse
> - [`AGENTS.md`](./AGENTS.md) & [`docs/CODING_STANDARDS.md`](./docs/CODING_STANDARDS.md) — Garde-fous Clean MVVM, Kotlin pur, Room non-destructif & R8

---

## 1. Vision Architecturale Modulaire ("Oracle Engine")

L'objectif est d'éviter un écran monolithique spécifique aux runes qui devrait être dupliqué lors de l'ajout du **Tarot**. On sépare donc :
1. **Un socle générique de divination par tirage (`SpreadBasedDivination`)** : gestion des decks, définition de tirages à $N$ emplacements, pioche séquentielle sans remise avec entropie SHA-256, retournement endroit/renversé, lecture par emplacement et synthèse globale.
2. **Des modules métiers spécialisés** : `runes` aujourd'hui, `tarot` demain, qui n'apportent que leur catalogue de symboles/arcanes, leurs tirages, leurs assets XML/Canvas et leurs règles d'interprétation/synthèse.

```mermaid
flowchart TB
    subgraph Domain["domain/divination/ (Kotlin Pur — Zéro android.*)"]
        Core["Contrats Génériques\nOracleSymbol · SpreadDefinition · SpreadSlot\nDrawnSymbol<T> · DivinationReading<T> · ReadingSynthesizer<T>"]
        Engine["Moteur de Pioche\nDrawFromDeckUseCase (SHA-256 + sans remise)"]
        RunesDomain["Module Runes\nRune (24) · RuneAett · RuneSpreadType (1/3/5/7)\nInterpretRuneReadingUseCase"]
        TarotFuture["Futur Module Tarot\nTarotCard (22/78) · TarotSpreadType\nInterpretTarotReadingUseCase"]
        Core --> Engine
        Core --> RunesDomain
        Core -.-> TarotFuture
    end

    subgraph Data["data/ (Room v4 + DataStore)"]
        Logs["launch_logs (GameType.RUNES, futur TAROT)"]
        Readings["divination_readings (Table générique par systemType)"]
    end

    subgraph UI["ui/divination/ & ui/screens/runes/ (Compose M3)"]
        SharedUI["Composants Partagés\nSpreadPicker · InteractiveDrawTray\nSpreadBoardLayout · ReadingResultPanel"]
        RunesUI["RuneDrawScreen + RuneDrawViewModel"]
        TarotUI["Futur TarotDrawScreen + TarotDrawViewModel"]
        SharedUI --> RunesUI
        SharedUI -.-> TarotUI
    end

    Domain --> UI
    Data --> UI
```

### Contrats Clés du Socle Modulaire (`domain/divination/model/`)

- **`DivinationSystem`** : `RUNES` *(v2.7)*, puis `TAROT`, etc.
- **`OracleSymbol`** *(interface)* :
  - `id: String` (ex. `"FEHU"`, futur `"TAROT_00_FOOL"`)
  - `order: Int`
  - `canBeReversed: Boolean`
  - `groupKey: String` (Ætt pour les runes ; Arcane Majeur / Coupe / Épée… pour le Tarot)
- **`SpreadSlot`** :
  - `index: Int` (0..N-1)
  - `role: SlotCategory` (`CONTEXT_OR_PRESENT`, `PAST_OR_ROOT`, `OBSTACLE_OR_CAUTION`, `RESOURCE_OR_ADVICE`, `OUTCOME_OR_SYNTHESIS`)
  - `titleResKey: String` / `descriptionResKey: String`
- **`SpreadDefinition`** :
  - `id: String`, `symbolCount: Int`, `layoutType: SpreadLayoutType` (`SINGLE`, `LINE_3`, `CROSS_5`, `ODIN_6_PLUS_1`, futur `CELTIC_CROSS_10`), `slots: List<SpreadSlot>`
- **`DrawnSymbol<T : OracleSymbol>`** :
  - `symbol: T`, `slot: SpreadSlot`, `isReversed: Boolean`, `drawOrder: Int`, `entropySnapshot: EntropySnapshot`
- **`SymbolSlotInterpretation<T>`** & **`ReadingSynthesis`** :
  - Sépare proprement les clés/données pures du domaine de la résolution localisée via `StringProvider`.

---

## 2. Jalons de Développement (Phases J1 → J6)

### Jalon 1 — Socle Modulaire Pur Kotlin (`domain/divination/`)
**Objectif** : Mettre en place les abstractions réutilisables et le moteur de pioche/interprétation runique 100 % testable sur JVM.
- [x] Créer `domain/divination/model/` : `DivinationSystem`, `OracleSymbol`, `SpreadSlot`, `SlotCategory`, `SpreadLayoutType`, `SpreadDefinition`, `DrawnSymbol`, `ReadingSynthesis`.
- [x] Créer `domain/divination/usecase/DrawOracleSymbolUseCase.kt` :
  - Pioche **sans remise** dans le pool restant (`availableDeck`) à l'aide de `EntropySeedGenerator` (à chaque pioche unitaire !).
  - Tirage d'orientation (`isReversed`) uniquement si `allowReversals && symbol.canBeReversed`.
- [x] Créer le module `domain/divination/runes/` :
  - `Rune.kt` (enum des 24 runes de l'Ancien Futhark avec `RuneAett`, `RunePolarity`, `canBeReversed`, clés de ressources).
  - `RuneSpreadType.kt` (`DAILY_ONE`, `NORNS_THREE`, `CROSS_FIVE`, `ODIN_SEVEN`) implémentant `SpreadDefinition`.
  - `InterpretRuneReadingUseCase.kt` :
    - Calcule l'interprétation de chaque rune selon `(isReversed × slot.role)`.
    - Calcule la synthèse globale (Ætt dominant, fluidité, synergies entre paires de runes, conseil final).
- [x] **Critère d'acceptation J1** : Suite de tests JVM (`RuneDomainTest.kt`) vérifiant les 24 runes, la non-inversibilité des 9 symétriques, l'absence de doublons lors d'une pioche complète, et le déterminisme des synthèses — 0 import `android.*`.

### Jalon 2 — Assets Vectoriels XML & Localisation (5 Locales)
**Objectif** : Produire des visuels VectorDrawable fidèles au screenshot de référence et préparer les ressources textuelles dans les 5 langues conservées (`values/`, `values-fr/`, `values-es/`, `values-de/`, `values-pt/`).
- [x] Créer les **24 drawables vectoriels** `app/src/main/res/drawable/ic_rune_01_fehu.xml` … `ic_rune_24_othala.xml` (viewport `64×64`, tracés géométriques fidèles au screenshot, `strokeLineCap="round"`, teintables).
- [x] Créer `ic_rune_stone_back.xml` (pierre runique face cachée avec motif gravé Mystic Arcana pour la pioche) et un visuel carte/icône pour `MenuScreen`.
- [x] Créer un fichier dédié `strings_runes.xml` dans chacun des 5 répertoires (`values/`, `values-fr/`, `values-es/`, `values-de/`, `values-pt/`) pour garder la base modulaire (et faciliter le futur `strings_tarot.xml`) :
  - Noms, sons, sens littéraux, 3 mots-clés du visuel, descriptions *Endroit* / *Renversée*, modificateurs de position, textes de synthèse, noms/descriptions des 4 tirages.
- [x] **Critère d'acceptation J2** : `./gradlew :app:lintDebug` avec 0 erreur `MissingTranslation` et rendu inspecté sur Compose `@Preview` pour les 24 glyphes.

### Jalon 3 — Persistance Room `v3 → v4` & Statistiques
**Objectif** : Historiser à la fois la statistique globale (compatibilité `GameStatsScreen`) et le détail complet des tirages divinatoires de façon non-destructive.
- [x] Ajouter `RUNES` à `GameType` (et mettre à jour `displayNameResourceId` + `GameStatsViewModel` / `GameHistoryDisplay`).
- [x] Créer l'entité générique `DivinationReadingEntity` (table `divination_readings`) :
  - `id`, `systemType` (`"RUNES"`), `spreadId`, `allowReversals`, `drawnItemsJson` (liste ordonnée `{symbolId, slotIndex, isReversed}`), `dominantGroup`, `fluidityLevel`, `seedHex`, `timestamp`.
  - Avantage : **zéro nouvelle migration Room nécessaire pour le Tarot**, qui réutilisera exactement la même table avec `systemType = "TAROT"` !
- [x] Ajouter `MIGRATION_3_4` dans `AppDatabase.kt` (création de `divination_readings` + index sur `(systemType, timestamp)`), incrémenter `version = 4`, exporter `app/schemas/.../4.json`.
- [x] Mettre à jour `AppDatabaseInstrumentedTest.kt` pour tester `MIGRATION_3_4` et `1 -> 2 -> 3 -> 4`.
- [x] **Critère d'acceptation J3** : Tests instrumentés Room + tests unitaires `ComputeGameStatsUseCase` verts.

### Jalon 4 — Composants UI Réutilisables (`ui/divination/`) & Animation de Pioche
**Objectif** : Construire les briques visuelles partagées du moteur de tirage dans le style **Mystic Arcana** à 60 fps (`graphicsLayer`, `drawWithCache`, zéro allocation en recomposition).
- [x] `SpreadSelectorPanel` : cartes de choix du tirage avec mini-aperçu géométrique des positions (1, 3, 5 en croix, 7 en 6+1) et toggle *Runes renversées*.
- [x] `InteractiveDrawTray` :
  - Grille/éventail de 24 pierres runiques face cachée (les pierres déjà piochées disparaissent ou restent grisées/scellées).
  - Support complet **`TAP` et `SHAKE`** via `InteractionDetectViewModel` + `LifecycleResumeEffect` :
    - En mode `TAP` : l'utilisateur touche la pierre de son choix parmi les 24.
    - En mode `SHAKE` : secouer le téléphone extrait la prochaine pierre du sac avec capture d'entropie accéléromètre/gyroscope (et possibilité de tapoter aussi si besoin).
  - Animation de retournement (`rotationY` 0° → 180°, `graphicsLayer`) et vol/placement vers l'emplacement actif (`1/N`).
- [x] `SpreadBoardLayout` : disposition adaptative portrait/paysage/tablette des runes révélées (avec rotation `180f` si `isReversed` + badge d'orientation). Sélectionner une rune sur le plateau fait défiler ou met en focus son interprétation.
- [x] `ReadingDetailAndSynthesisSection` :
  - Liste/cartes par emplacement (`Emplacement + Sens + Signification complète`).
  - Carte dédiée **Synthèse du Tirage** (Fil conducteur, Synergies/Point clé, Conseil final).
  - Pastille interactive `SHA-256 #XXXXXX` ouvrant `EntropyTraceDialog`.

### Jalon 5 — Écran Runes, ViewModel, Navigation & Intégration Menu
**Objectif** : Assembler l'expérience complète et l'exposer depuis le Hub principal.
- [x] Créer `RuneDrawViewModel` (`@HiltViewModel`, sans `Context`, avec `StringProvider`, `AppDispatchers`, `DrawOracleSymbolUseCase`, `InterpretRuneReadingUseCase`, `LaunchLogRepository`, `DivinationReadingRepository`).
- [x] Créer `RuneDrawScreen` (machine à états claire : `ChoosingSpread` → `DrawingOneByOne` → `ReadingComplete` + accès à l'historique récent des tirages).
- [x] Ajouter la route `AppDestinations.RUNES_ROUTE` dans `AppNavigation.kt` et une 5e `ArcaneGameCard` dans `MenuScreen.kt` (icône runique dorée/cyan, sous-titre *"Ancien Futhark • 1 à 7 runes"*).
- [x] **Critère d'acceptation J5** : Tests unitaires `RuneDrawViewModelTest` (machine à états complète, pioche une à une jusqu'au tirage complet, persistance log + reading) + vérification UI portrait/paysage et Edge-to-Edge.

### Jalon 6 — Recette Globale, R8 Release & Documentation
- [x] Vérifier les tests unitaires (`./gradlew :app:testDebugUnitTest`), Lint (`./gradlew :app:lintDebug`) et le build Release R8 (`./gradlew :app:assembleRelease`) pour s'assurer qu'aucune classe/enum sérialisée de `divination/` n'est strippée par R8.
- [x] Mettre à jour `docs/ARCHITECTURE.md`, `docs/DECISIONS.md` (nouvel ADR), `CHANGELOG.md` et `PLAY_STORE.md` (v2.7.0).

---

## 3. Comment le Futur Module "Tarot" s'emboîtera dans cette Architecture

Grâce à ce découpage, l'ajout ultérieur du **Tarot** nécessitera uniquement :
1. **`domain/divination/tarot/`** : `TarotCard` (22 Arcanes Majeurs puis 56 Mineurs) implémentant `OracleSymbol`, `TarotSpreadType` (1 carte, 3 cartes Passé/Présent/Futur, Tirage en Croix 5 cartes, Croix Celtique 10 cartes) implémentant `SpreadDefinition`, et `InterpretTarotReadingUseCase`.
2. **Assets & Strings** : `ic_tarot_*.xml` + `strings_tarot.xml` (5 locales).
3. **Zéro modification Room** : `GameType.TAROT` + réutilisation directe de `divination_readings` (`systemType = "TAROT"`).
4. **Réutilisation UI > 70 %** : `SpreadSelectorPanel`, `InteractiveDrawTray` (adapté en éventail de cartes face cachée), `SpreadBoardLayout`, `ReadingDetailAndSynthesisSection` et `EntropyTraceDialog`.
