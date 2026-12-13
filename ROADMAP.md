# ROADMAP.md — Oracle Engine Modulaire, Refonte UX/UI & Nouveaux Arts Divinatoires (Oraknium)

> Plan directeur produit et technique d'**Oraknium** (`fr.antoinehory.divination`) à partir de la `v2.7.0`.
> Chaque module divinatoire respecte les garde-fous de [`AGENTS.md`](./AGENTS.md) et [`docs/CODING_STANDARDS.md`](./docs/CODING_STANDARDS.md) : **100 % hors-ligne**, **domaine pur Kotlin** (zéro import `android.*`), **entropie hybride matérielle + SHA-256**, **5 locales maintenues** (`EN, FR, ES, DE, PT`) et **Room non-destructif**.

---

## 1. Index des Sources de Vérité par Système Divinatoire

| Lot | Système Divinatoire | Référentiel (Symboles & Assets) | Tirages / Calculs & Synthèse |
| :---: | :--- | :--- | :--- |
| **Livré (`v2.7.0`)** | **Runes Vikings (Ancien Futhark)** | [`RUNES_FUTHARK_REFERENCE.md`](./docs/runes/RUNES_FUTHARK_REFERENCE.md) | [`RUNES_TIRAGES_ET_SYNTHESE.md`](./docs/runes/RUNES_TIRAGES_ET_SYNTHESE.md) |
| **D1 (Livré)** | **Tarot de Marseille (78 lames)** | [`TAROT_MARSEILLE_REFERENCE.md`](./docs/tarot/TAROT_MARSEILLE_REFERENCE.md) | [`TAROT_TIRAGES_ET_SYNTHESE.md`](./docs/tarot/TAROT_TIRAGES_ET_SYNTHESE.md) |
| **D2 (Livré)** | **Yi Jing (64 hexagrammes)** | [`YIJING_HEXAGRAMMES_REFERENCE.md`](./docs/yijing/YIJING_HEXAGRAMMES_REFERENCE.md) | [`YIJING_TIRAGES_ET_SYNTHESE.md`](./docs/yijing/YIJING_TIRAGES_ET_SYNTHESE.md) |
| **D3 (Livré)** | **Lithomancie (13/18 pierres)** | [`LITHOMANCIE_PIERRES_REFERENCE.md`](./docs/lithomancy/LITHOMANCIE_PIERRES_REFERENCE.md) | [`LITHOMANCIE_TIRAGES_ET_SYNTHESE.md`](./docs/lithomancy/LITHOMANCIE_TIRAGES_ET_SYNTHESE.md) |
| **D7 (Livré)** | **Charm Casting (Magpie Oracle)** | [`CHARM_CASTING_REFERENCE.md`](./docs/charm_casting/CHARM_CASTING_REFERENCE.md) | [`CHARM_CASTING_TIRAGES_ET_SYNTHESE.md`](./docs/charm_casting/CHARM_CASTING_TIRAGES_ET_SYNTHESE.md) |
| **D9 (Livré)** | **Conchyomancie (Cauris)** | [`CONCHYOMANCIE_REFERENCE.md`](./docs/conchyomancy/CONCHYOMANCIE_REFERENCE.md) | [`CONCHYOMANCIE_TIRAGES_ET_SYNTHESE.md`](./docs/conchyomancy/CONCHYOMANCIE_TIRAGES_ET_SYNTHESE.md) |
| **D4 (Livré)** | **Astragalomancie (Osselets)** | [`ASTRAGALOMANCIE_REFERENCE.md`](./docs/astragalomancy/ASTRAGALOMANCIE_REFERENCE.md) | [`ASTRAGALOMANCIE_TIRAGES_ET_SYNTHESE.md`](./docs/astragalomancy/ASTRAGALOMANCIE_TIRAGES_ET_SYNTHESE.md) |
| **D8** | **Bâtonnets Taoïstes (Kau Cim)** | [`KAU_CIM_REFERENCE.md`](./docs/kau_cim/KAU_CIM_REFERENCE.md) | [`KAU_CIM_TIRAGES_ET_SYNTHESE.md`](./docs/kau_cim/KAU_CIM_TIRAGES_ET_SYNTHESE.md) |
| **D5** | **Astrologie Complète** | [`ASTROLOGIE_REFERENTIEL.md`](./docs/astrology/ASTROLOGIE_REFERENTIEL.md) | [`ASTROLOGIE_CALCULS_ET_SYNTHESE.md`](./docs/astrology/ASTROLOGIE_CALCULS_ET_SYNTHESE.md) |
| **D6** | **Numérologie Pythagoricienne** | [`NUMEROLOGIE_REFERENCE.md`](./docs/numerology/NUMEROLOGIE_REFERENCE.md) | [`NUMEROLOGIE_CALCULS_ET_SYNTHESE.md`](./docs/numerology/NUMEROLOGIE_CALCULS_ET_SYNTHESE.md) |

---

## 2. Socle Acquis (`v2.7.0`) — Runes Vikings & Oracle Engine v1

Les 6 jalons initiaux du socle **Oracle Engine** et des **Runes Vikings** sont intégralement livrés en `v2.7.0` :
- [x] **J1** : Socle pur Kotlin (`domain/divination/` : `DivinationSystem`, `OracleSymbol`, `SpreadDefinition`, `DrawnSymbol`, `ReadingSynthesis`, `DrawOracleSymbolUseCase`) + module `domain/divination/runes/` (`Rune` 24 runes, `RuneSpreadType` 1/3/5/7, `InterpretRuneReadingUseCase`).
- [x] **J2** : 24 VectorDrawables + `ic_rune_stone_back.xml` + `strings_runes.xml` (5 locales).
- [x] **J3** : Room `v4` (`MIGRATION_3_4`, table générique `divination_readings`, `DrawnItemsJsonCodec`, `GameType.RUNES`).
- [x] **J4–J5** : Briques UI réutilisables `ui/divination/` (`SpreadSelectorPanel`, `InteractiveDrawTray`, `SpreadBoardLayout`, `ReadingDetailAndSynthesisSection`), `RuneDrawViewModel` et `RuneDrawScreen`.
- [x] **J6** : Suite JVM + instrumentée + Lint + R8 Release validés.

---

## 3. Évolution Architecturale — Oracle Engine v2 & Socles Transverses

Pour accueillir les 9 nouveaux arts, le Codex encyclopédique et les statistiques avancées sans dupliquer d'écrans ni multiplier les migrations Room, le socle `domain/divination/` et `ui/` s'étend autour de **5 moteurs de tirage** et **2 socles transverses réutilisables** :

```mermaid
flowchart TB
    Core["Oracle Engine Core (domain/divination/ + Entropy SHA-256 + divination_readings)"]
    M1["1. Spread Engine (Pioche sans remise)\nRunes · Tarot de Marseille · Coquillages 3"]
    M2["2. Line Casting Engine (Construction par traits)\nYi Jing (6 traits 6/7/8/9, mutation)"]
    M3["3. Spatial Mat Engine (Lancer sur tapis 2D)\nLithomancie · Charm Casting · Conchyomancie 16"]
    M4["4. Cleromancy & Tube Engine (Jets pondérés / Rituel)\nAstragalomancie · Kau Cim (+ Jiaobei) · Obi 4"]
    M5["5. Deterministic Chart Engine (Calculs & Profils)\nAstrologie Complète · Numérologie"]

    Codex["Socle Transverse A : Codex & Lore Engine\nOracleCodexScreen · OracleSymbolDetailDialog · OracleLoreSheet"]
    Charts["Socle Transverse B : Analytics & Chart Engine\nComputeAdvancedStatsUseCase · Radar · Courbes · Histogrammes · Barres"]

    Core --> M1 & M2 & M3 & M4 & M5
    Core -.-> Codex
    Core -.-> Charts
```

- **Persistance Profils (Prérequis D5 & D6)** : Ajout d'une table Room `user_profiles` (`MIGRATION_4_5` unique) stockant localement les profils de naissance (`displayName`, `birthDateIso`, `birthTimeIso?`, `cityName`, `latitude`, `longitude`, `timeZoneId`, `fullBirthName`), partagée entre **Astrologie** et **Numérologie**.
- **Contrat Modulaire Codex (`domain/divination/codex/`)** : Chaque art divinatoire fournit un `OracleCodexCatalog` décrivant son texte **Histoire & Utilisation** et la liste de ses `OracleCodexEntry` (prévisualisation vectorielle/Canvas, groupe/élément, mots-clés, sens endroit, sens renversé/ombre, conseil). Un **unique écran générique `OracleCodexScreen`** et un **unique pop-up `OracleSymbolDetailDialog`** servent les 10 systèmes sans duplication de code.
- **Contrat Modulaire Analytics (`domain/stats/` + `ui/common/charts/`)** : Extension de [`Charts.kt`](./app/src/main/java/fr/antoinehory/divination/ui/common/charts/Charts.kt) avec des composants Compose Canvas réutilisables (60 fps, `drawWithCache`, zéro allocation en draw) alimentés par des modèles purs Kotlin agnostiques du jeu (`RadarChartData`, `TrendSeriesData`, `HistogramData`, `StackedBarData`).

---

## 4. Lots Transverses d'Amélioration UX / UI (À Prioriser avant ou avec D1)

### Lot UX-1 — Refonte du Menu Principal (`MenuScreen`) pour 14+ Modules
**Problème actuel :** `MenuScreen` empile une seule colonne verticale de `ArcaneGameCard` pleine largeur. Avec 14 entrées (4 mini-jeux + 10 arts divinatoires), la liste devient trop longue, peu hiérarchisée et oblige à scroller sans repère.
**Inspirations :** *Labyrinthos*, *Moonly*, *Co-Star*, *Apple Arcade* (navigation par pôles thématiques, grille aérée et raccourci contextuel).

- [x] **UX-1.1 — Bandeau « Tirage du Jour / Reprendre »** : en haut du Hub, une carte compacte *Accès Rapide* (dernier module utilisé ou suggestion quotidienne type *Rune du Jour* / *Lame du Jour* / *Météo Astrale*) + champ de recherche rapide activable en 1 tap.
- [x] **UX-1.2 — Filtrage par Catégories (`FilterChip` horizontaux)** :
  - `Tous` (défaut)
  - `Oracles & Cartes` *(Runes, Tarot de Marseille, Yi Jing, Kau Cim)*
  - `Jets & Sorts` *(Lithomancie, Charm Casting, Astragalomancie, Conchyomancie)*
  - `Astres & Nombres` *(Astrologie, Numérologie)*
  - `Mini-Jeux` *(Magic 8-Ball, Coin Flip, Rock Paper Scissors, Dice Roll)*
- [x] **UX-1.3 — Grille Adaptative Compacte (`LazyVerticalGrid`)** :
  - `2 colonnes` en portrait mobile (`3–4 colonnes` sur tablette / paysage via `WindowSizeClass`).
  - Cartes carrées/rectangulaires **Mystic Arcana** (`MysticGridTile`) avec badge icône centré ou aligné, titre court, sous-titre `1 ligne` (ex. *78 lames • 5 tirages*) et indicateur discret favori/épinglé (appui long pour épingler en tête).

---

### Lot UX-2 — Refonte Navigation Basse & Ergonomie des Dés (`BottomAppNavigationBar` + Dice Flow)
**Problèmes actuels constatés :**
1. **Menu du bas trop présent :** `BottomAppNavigationBar` apparaît sur *tous* les écrans de jeu (`MagicBallScreen`, `CoinFlipScreen`, `RockPaperScissorsScreen`, `DiceRollScreen`, `RuneDrawScreen`), réduisant la hauteur de l'arène de jeu/tirage et doublonnant la navigation arrière.
2. **Settings des dés confusants :**
   - Sur `DiceRollScreen`, l'icône engrenage `"Settings"` de `BottomAppNavigationBar` redirige vers `DiceSetManagementScreen` au lieu des paramètres généraux — contre-intuitif.
   - Changer de set demande trop d'étapes avec une boîte de dialogue de confirmation bloquante (*« Activer ce set ? »*).
   - `CreateEditDiceSetScreen` impose un formulaire caché (*« Ajouter un dé » → dropdown → champ numérique → « Confirmer »*) puis une liste séparée en dessous pour ajuster les quantités.

**Cible UX inspirée des meilleures apps Material 3 / Tabletop (*D&D Beyond*, *Fabulous*, *Google Clock*) :**

- [x] **UX-2.1 — Navigation Basse Réservée au Hub Racine** :
  - Supprimer `BottomAppNavigationBar` de **tous** les écrans de jeu et de divination (`MagicBallScreen`, `CoinFlipScreen`, `RockPaperScissorsScreen`, `DiceRollScreen`, `RuneDrawScreen` et futurs modules).
  - La conserver **uniquement** sur les destinations racines du Hub (`MenuScreen`, `GameStatsScreen`, `SettingsScreen`, `InfoScreen`) sous forme d'une `NavigationBar` Material 3 épurée avec état actif visuellement souligné (Or `#FFC947` + pilule translucide).
  - Sur les écrans de jeu/divination, placer uniquement dans la `TopAppBar` : bouton Retour à gauche, et **1 à 2 icônes contextuelles discrètes à droite** (`Insights` = Stats de ce jeu, `Tune` ou `HelpOutline` si pertinent).
- [x] **UX-2.2 — Sélecteur Rapide de Set de Dés directement sur `DiceRollScreen`** :
  - Remplacer le titre tronqué + icône Settings détournée par un **bouton/pilule cliquable explicite** dans l'en-tête ou juste au-dessus des dés : `🎲 <Nom du Set Actif>  ▾` (ex. `Aventure Quotidienne • 1d20 + 2d6 ▾`).
  - Un tap ouvre un **`ModalBottomSheet` (`DiceSetQuickPickerSheet`)** listant les sets favoris et récents : **1 tap active immédiatement le set** et ferme la feuille (zéro modal de confirmation inutile), avec un bouton clair en bas *« Gérer ou créer un set »* vers `DiceSetManagementScreen`.
- [x] **UX-2.3 — Simplification de `DiceSetManagementScreen`** :
  - Tap sur une carte = active le set et revient directement au lancer.
  - Favori (cœur) accessible en 1 tap ; actions secondaires (*Éditer, Dupliquer, Supprimer*) regroupées proprement dans un menu `⋮` (`DropdownMenu`) ou glissement pour alléger visuellement chaque carte.
- [x] **UX-2.4 — Éditeur Visuel Direct dans `CreateEditDiceSetScreen`** :
  - Remplacer le sous-formulaire caché + dropdown par une **grille directe des polyèdres (`D2, D3, D4, D6, D8, D10, D12, D20`)** chacun doté d'un compteur visuel **`−  [count]  +`** (avec tap sur le nombre pour saisie clavier directe jusqu'à `1000` et icône miniature du dé).
  - Ajouter une rangée de **Modèles Rapides (Presets)** en 1 tap lors de la création (*Classique 2d6*, *D20 Aventurier*, *Set D&D Complet*, *Yahtzee 5d6*).
  - Afficher en haut un **badge résumé dynamique** (*ex. `3 dés • Somme possible : 3–28`*) et un bouton *Enregistrer* clair en bas / TopAppBar.
- [x] **UX-2.5 — Clarification de `SettingsScreen`** :
  - Regrouper les réglages par sections lisibles : **1. Gestes & Retours** (`Tap` / `Shake`, futur *Haptique / Son*), **2. Profils Personnels** (pour Astrologie/Numérologie), **3. Données & Historique** (purge par jeu ou globale).

---

### Lot UX-3 — Codex Universel des Assets, Pop-up de Signification & Guides « Histoire & Utilisation »
**Objectif :** Offrir pour **chaque** art divinatoire (dès maintenant pour les **Runes Vikings**, puis automatiquement hérité par **D1 → D9**) une page d'exploration encyclopédique interactive et pédagogique sans dupliquer d'UI.

- [x] **UX-3.1 — Modèles Génériques Codex & Lore (`domain/divination/codex/`)** :
  - `OracleLoreInfo` : histoire synthétique (origines, tradition) + mode d'emploi pas-à-pas dans Oraknium (`historyResKey`, `usageGuideResKey`, `tipsResKey`).
  - `OracleCodexEntry` : identifiant, nom, sous-titre (ex. *Ætt de Freyr*, *Arcane Majeur VIII*, *Élément Feu*), `canBeReversed`, mots-clés, texte endroit, texte renversé/ombre, domaines thématiques et clé visuelle (`iconRes` ou `CanvasRenderer`).
  - `OracleCodexRegistry` : registre Hilt injectant les catalogues par `DivinationSystem` (démarrage immédiat avec les **24 Runes de l'Ancien Futhark** — en promouvant l'aperçu interne `AllRunesGlyphsPreview` vers un vrai catalogue joueur).
- [x] **UX-3.2 — Écran Modulaire `OracleCodexScreen` (`ui/divination/codex/`)** :
  - Accessible depuis la `TopAppBar` de chaque écran divinatoire (`Icons.Outlined.AutoStories` / *"Codex"*) ou un accès rapide depuis le Hub.
  - En-tête dépliable **"Histoire & Utilisation"** (`OracleLoreCard`) résumant l'histoire de l'art divinatoire et comment effectuer un tirage dans Oraknium.
  - Barre de recherche instantanée + `FilterChip` dynamiques par groupe/famille (ex. *Tous / Freyr / Heimdall / Týr* pour les Runes ; *Majeurs / Bâtons / Coupes / Épées / Deniers* pour le Tarot…).
  - Grille adaptative `LazyVerticalGrid` (`3` à `5` colonnes selon `WindowSizeClass`) affichant chaque asset avec son glyphe/illustration et son nom court.
- [x] **UX-3.3 — Pop-up Détaillé au Clic (`OracleSymbolDetailDialog`)** :
  - Au tap sur n'importe quel asset de la grille (ou depuis un tirage terminé), ouverture d'un dialogue **Mystic Arcana** (`Dialog` / `AlertDialog` stylisé) présentant :
    - L'asset agrandi dans un médaillon doré/améthyste,
    - Un interrupteur **Endroit / Renversée** (si `canBeReversed == true`) pivotant/inversant visuellement l'asset en direct (`graphicsLayer { rotationZ = 180f }`),
    - Badges de catégorie/élément/polarité, puces mots-clés, signification complète *Endroit*, signification *Renversée / Ombre* et conseil pratique.
- [x] **UX-3.4 — Feuille Contextuelle `OracleLoreSheet` (`?`)** :
  - Bouton `?` discret dans la `TopAppBar` de chaque écran divinatoire ouvrant un `ModalBottomSheet` avec **Histoire**, **Comment tirer**, **Règles du moteur** et un lien direct **« Explorer tous les symboles (Codex) »**.

---

### Lot UX-4 — Bibliothèque de Graphiques Modulaires & Statistiques Avancées (Runes, Mini-Jeux Existants, Synthèse Globale & Nouveaux Arts)
**Objectif :** Transformer [`GameStatsScreen.kt`](./app/src/main/java/fr/antoinehory/divination/ui/screens/GameStatsScreen.kt) et [`Charts.kt`](./app/src/main/java/fr/antoinehory/divination/ui/common/charts/Charts.kt) en véritable tableau de bord analytique réutilisable, pur Kotlin côté calcul et 60 fps côté Canvas.

- [x] **UX-4.1 — Kit de Composants Graphiques Réutilisables (`ui/common/charts/`)** :
  - **`MysticRadarChart` (Graphe Araignée)** : `N` axes (`3..12`), toile polygonale dorée avec cercles/polygones de graduation, polygone de valeurs rempli en dégradé translucide + bordure néon, labels auto-positionnés et points sélectionnables au tap (comparaison optionnelle 2 séries, ex. *Profil A vs Profil B* ou *Actuel vs Théorique*).
  - **`MysticTrendLineChart` (Courbe)** : courbe lissée (Bézier cubique / polyligne) avec aire dégradée sous la courbe, grille horizontale discrète, axes configurables (`7j / 30j / Tout`), multi-courbes optionnel et bulle d'inspection au tap sur un point.
  - **`MysticHistogramChart` (Histogramme)** : barres jointives par classes/intervalles avec étiquettes de fréquence, ligne de moyenne/médiane et courbe/marqueurs de **référence théorique** superposables (idéal pour Dés & Astragalomancie).
  - **`MysticStackedBarChart` & `MysticHorizontalBarChart` (Barres)** : barres de ratio animées (ex. `Endroit 68% | Renversée 32%`) et barres horizontales classées pour Top-N symboles/réponses.
- [x] **UX-4.2 — Moteur d'Agrégation Pur Kotlin (`domain/stats/ComputeAdvancedStatsUseCase.kt`)** :
  - Extension de `GameStatsViewModel` pour lire conjointement `launch_logs` **et** `divination_readings` (via `DrawnItemsJsonCodec` et filtres temporels `7j / 30j / Tout`), testable à 100 % sur JVM sans `android.*`.
- [x] **UX-4.3 — Enrichissement de la Synthèse Globale (`GameStatsScreen` global)** :
  - **Bandeau KPIs** : Total sessions, Série de jours consécutifs (*Streak*), Art/Jeu favori, Heure/moment le plus actif.
  - **Courbe d'Activité (`MysticTrendLineChart`)** : volume de tirages/lancers par jour sur les 7 ou 30 derniers jours.
  - **Barres de Répartition (`MysticStackedBarChart`)** : proportion *Mini-Jeux vs Arts Divinatoires* + ratio d'interaction *Tap vs Shake*.
  - **Graphe Araignée Global (`MysticRadarChart`)** : empreinte d'affinité par pôle (*Oracles & Cartes, Jets & Sorts, Astres & Nombres, Mini-Jeux*) et équilibre élémentaire agrégé (*Feu / Eau / Air / Terre*) sur l'ensemble des tirages divinatoires enregistrés.
  - **Barres Globales (`GlobalDistributionChart` amélioré)** : tap sur une barre ouvre directement les stats détaillées du module concerné.
- [x] **UX-4.4 — Stats Enrichies pour les Runes Vikings (existant)** :
  - **Graphe Araignée** : équilibre des **3 Ættir** (`Freyr`, `Heimdall`, `Týr`) + axes de polarité.
  - **Histogramme / Barres horizontales** : Top Runes les plus fréquentes sur vos tirages.
  - **Barre empilée** : ratio **Endroit vs Renversée (*Merkstave*)**.
  - **Courbe de Tendance** : évolution de l'indice de **Fluidité** (`Fluide / Équilibré / Exigeant`) sur les derniers tirages + donut/barres des formats (`1 / 3 / 5 / 7 runes`).
- [x] **UX-4.5 — Stats Enrichies pour les 4 Mini-Jeux Existants** :
  - **Magic 8-Ball** : *Barre empilée* des polarités (`Positif / Hésitant / Négatif`), *Courbe* du taux de réponses positives dans le temps, *Barres horizontales* des réponses les plus fréquentes.
  - **Coin Flip** : *Courbe de convergence* du ratio Pile/Face vers `50 %` au fil des lancers, *Histogramme* des longueurs de séries consécutives (*plus longue série Pile/Face*), *Barre empilée* globale.
  - **Rock Paper Scissors** : *Graphe Araignée* (`Pierre / Feuille / Ciseaux`), *Courbe* des tirages récents, *Barres horizontales* de répartition.
  - **Dice Roll** : *Histogramme* de distribution des sommes obtenues (comparé à la moyenne théorique du set), *KPIs* (`Min, Moyenne, Max, Médiane`), *Courbe* d'évolution des sommes récentes, *Barres horizontales* des *Dice Sets* et types de dés (`D2..D20`) les plus joués.

---

### Lot UX-5 — Guidance d'Intention & Posture Pendant la Pioche (`OracleIntentionGuidanceCard`)
**Objectif :** Dans chaque interface de pioche divinatoire, rappeler au pratiquant *ce qu'il faut faire et à quoi penser* (type de question ouverte/fermée, visualisation temporelle ou thématique, recentrage) selon **l'art divinatoire** et **le tirage choisi**.

- [x] **UX-5.1 — Contrat Domaine & Composant Réutilisable** :
  - Ajout de `intentionPromptResKey` sur `SpreadDefinition` (`domain/divination/model/SpreadModels.kt`), implémenté pour chaque tirage (avec gestion des variantes comme `TarotThreeLineVariant`).
  - Composant Compose repliable `OracleIntentionGuidanceCard` (`ui/divination/OracleIntentionGuidanceCard.kt`) affiché en tête des plateaux de pioche (`InteractiveDrawTray` pour les Runes, `TarotDrawTray` pour le Tarot), localisé dans les 5 langues.
- [x] **UX-5.2 — Standard Obligatoire pour `D2 → D9`** :
  - Tout nouveau module divinatoire (`Yi Jing`, `Lithomancie`, `Astragalomancie`, `Charm Casting`, `Kau Cim`, `Conchyomancie`, ainsi que les modes intuitifs/dés d'Astrologie et Numérologie) **doit** intégrer `OracleIntentionGuidanceCard` avec des consignes spécifiques à l'art et au tirage/rituel sélectionné.

---

## 5. Lots de Développement des Nouveaux Tirages (D1 → D9)

> Chaque lot suit le standard de recette Oraknium : **Tests unitaires JVM 100 % Kotlin pur** + **5 locales (`strings_*.xml`)** + **Lint 0 `MissingTranslation`** + **Build Release R8**.

---

### Lot D1 — Tarot de Marseille (78 Lames)
**Specs :** [`TAROT_MARSEILLE_REFERENCE.md`](./docs/tarot/TAROT_MARSEILLE_REFERENCE.md) • [`TAROT_TIRAGES_ET_SYNTHESE.md`](./docs/tarot/TAROT_TIRAGES_ET_SYNTHESE.md)

- [x] **D1.1 — Domaine Pur Kotlin (`domain/divination/tarot/`)** :
  - `TarotSuit` (`MAJOR`, `BATONS`, `COUPES`, `EPEES`, `DENIERS`), `TarotRank` (`AS`..`ROI`), `TarotCard` (22 Majeurs avec numéros historiques `Justice=8`, `Force=11`, `Arcane XIII`, `Le Mat` + 56 Mineurs).
  - `TarotSpreadType` (`DAILY_ONE`, `THREE_LINE` [Chrono/Analytique], `CROSS_FIVE`, `CELTIC_CROSS_10`, `ASTRO_WHEEL_12`).
  - Calcul théosophique automatique de la **5e lame de Synthèse** (mode 22 Majeurs du Tirage en Croix) et **Lame Résultante** globale.
  - `InterpretTarotReadingUseCase` (ratio Majeurs/Mineurs, élément dominant, fluidité, paires archétypales, conseil final).
- [x] **D1.2 — Assets & Localisation** :
  - `ic_tarot_card_back.xml`, 22 `ic_tarot_maj_*.xml`, 4 emblèmes `ic_tarot_suit_*.xml` + composant `TarotMinorCardCanvas` (`drawWithCache` pour les 56 mineurs), `ic_tarot_menu.xml`.
  - `strings_tarot.xml` dans les 5 locales.
- [x] **D1.3 — UI, Codex, Stats & Recette** :
  - `GameType.TAROT`, persistance `divination_readings` (`systemType = "TAROT"` — zéro migration Room !).
  - Réutilisation de `ui/divination/` + layout dédié Croix Celtique 10 & Roue Astrologique 12, support `Tap/Shake` + `SHA-256`.
  - **Codex & Lore (`UX-3`)** : catalogue filtrable des 78 lames (*Majeurs / Bâtons / Coupes / Épées / Deniers*), pop-up avec bascule *Endroit/Renversée* et fiche *Histoire & Utilisation*.
  - **Stats (`UX-4`)** : *Graphe Araignée* des 4 Enseignes/Éléments, *Barre empilée* Majeurs vs Mineurs & Endroit vs Renversé, *Histogramme* Top lames tirées, *Courbe* de fluidité.
  - Tests `TarotDomainTest`, `TarotDrawViewModelTest`, `lintDebug`, `assembleRelease`.

---

### Lot D2 — Yi Jing (Livre des Mutations — 64 Hexagrammes)
**Specs :** [`YIJING_HEXAGRAMMES_REFERENCE.md`](./docs/yijing/YIJING_HEXAGRAMMES_REFERENCE.md) • [`YIJING_TIRAGES_ET_SYNTHESE.md`](./docs/yijing/YIJING_TIRAGES_ET_SYNTHESE.md)

- [x] **D2.1 — Domaine Pur Kotlin (`domain/divination/yijing/`)** :
  - `YiJingLineValue` (`6` Vieux Yin, `7` Jeune Yang, `8` Jeune Yin, `9` Vieux Yang), `YiJingTrigram` (8 *Ba Gua*), `YiJingHexagram` (64 figures + table Roi Wen `8×8`).
  - `CastYiJingLineUseCase` gérant les probabilités exactes **3 Pièces (`1/8, 3/8, 3/8, 1/8`)** et **Baguettes d'Achillée (`1/16, 5/16, 7/16, 3/16`)**.
  - Calcul déterministe de l'hexagramme initial, muté (perspective), **nucléaire** (`2-3-4 / 3-4-5`) et **opposé**, plus `InterpretYiJingReadingUseCase` (règle selon le nombre de traits mutants `0..6`).
- [x] **D2.2 — Assets & Localisation** :
  - `YiJingHexagramCanvas` (`drawWithCache`, tracé animé de bas en haut + marqueurs mutants `×`/`○`), `ic_yijing_bagua.xml`, sapèques chinoises (`ic_yijing_coin_yang/yin.xml`) & tiges d'achillée (`ic_yijing_stalks.xml`).
  - `strings_yijing.xml` (8 trigrammes + 64 hexagrammes : nom, Jugement, Grande Image, 6 lignes) dans les 5 locales.
- [x] **D2.3 — UI, Codex, Stats & Recette** :
  - `GameType.YIJING`, persistance `divination_readings` (`systemType = "YIJING"`), `YiJingDrawScreen` (`Tap/Shake` trait par trait ou éclair) + guidance d'intention (`UX-5`).
  - **Codex & Lore (`UX-3`)** : explorateur des 8 Trigrammes & 64 Hexagrammes (recherche par numéro Roi Wen ou trigrammes sup./inf.), pop-up détaillé (Jugement, Grande Image, 6 traits) + guide *Histoire & Méthode (Pièces / Achillée)*.
  - **Stats (`UX-4`)** : *Graphe Araignée* des 8 Trigrammes (*Ba Gua*), *Barre empilée* ratio Yang vs Yin & traits stables vs mutants (`6/9`), *Histogramme* du nombre de traits mutants par tirage (`0..6`), *Courbe* d'intensité des mutations.
  - Tests `YiJingDomainTest` (validation des 64 index Roi Wen, nucléaires, probabilités, règles `0..6`), `YiJingDrawViewModelTest`, `OracleCodexTest`, `ComputeAdvancedStatsUseCaseTest`, `lintDebug`, `assembleRelease`.

---

### Lot D3 — Lithomancie (Pierres & Cristaux) — **[Livré]**
**Specs :** [`LITHOMANCIE_PIERRES_REFERENCE.md`](./docs/lithomancy/LITHOMANCIE_PIERRES_REFERENCE.md) • [`LITHOMANCIE_TIRAGES_ET_SYNTHESE.md`](./docs/lithomancy/LITHOMANCIE_TIRAGES_ET_SYNTHESE.md)

- [x] **D3.1 — Domaine Pur Kotlin (`domain/divination/lithomancy/` + `domain/divination/spatial/`)** :
  - `LithomancyStone` (13 pierres traditionnelles Doreen Valiente + 5 optionnelles `CLASSIC_13` / `EXTENDED_18`), couleurs et éléments pondérés.
  - `CastObjectsOnMatUseCase` générique (réutilisable pour D7 et D9 !) : projection spatiale `(x, y)` par `EntropySeedGenerator`, calcul des zones (*Cœur, Cercle actif, Périphérie, Hors-cercle*) et détection de **clusters** ($d < 0.28$).
  - `InterpretLithomancyUseCase` (pierres pivots, clusters dont *Nouvelles*, dominante élémentaire pondérée, verdict Soleil vs Saturne).
- [x] **D3.2 — Assets & Localisation** :
  - `OrakniumStoneCanvas` (galets/cabochons polygonaux organiques avec reflets minéraux), `LithomancyMatCanvas` (3 cercles concentriques + boussole éléments), `ic_lithomancy_menu.xml`, `ic_lithomancy_pouch.xml`.
  - `strings_lithomancy.xml` dans les 5 locales.
- [x] **D3.3 — UI, Codex, Stats & Recette** :
  - Modes *Jet sur tapis (13/18 pierres)*, *Pioche au sac (3 pierres)*, *Pierre du jour*, *Oui/Non* avec `OracleIntentionGuidanceCard` (`UX-5`).
  - `GameType.LITHOMANCY`, sauvegarde des coordonnées `(x, y, zone)` dans `drawnItemsJson` pour relecture fidèle du tapis.
  - **Codex & Lore (`UX-3`)** : vitrine des 13 + 5 pierres (filtre *Planétaires / Thématiques / Extension*), pop-up minéral (astre, élément, lumière/ombre) + guide *Histoire & Lecture sur Tapis*.
  - **Stats (`UX-4`)** : *Graphe Araignée* des 4 Éléments & Zones du tapis (*Cœur / Actif / Périphérie / Hors-cercle*), *Barres* pierres pivots les plus fréquentes & formats, *Barre* fréquence des clusters.
  - Tests `LithomancyDomainTest`, `LithomancyDrawViewModelTest`, `OracleCodexTest`, `ComputeAdvancedStatsUseCaseTest`, `DomainUseCasesTest`, `lintDebug`, `assembleRelease`.

---

### Lot D7 — Charm Casting (Magpie Oracle) — **[Livré]**
**Specs :** [`CHARM_CASTING_REFERENCE.md`](./docs/charm_casting/CHARM_CASTING_REFERENCE.md) • [`CHARM_CASTING_TIRAGES_ET_SYNTHESE.md`](./docs/charm_casting/CHARM_CASTING_TIRAGES_ET_SYNTHESE.md)

- [x] **D7.1 — Domaine Pur Kotlin (`domain/divination/charms/`)** :
  - `CharmSymbol` (26 breloques équilibrées + `SIGNIFIER_RING` + directionnalité & face cachée `15 %`).
  - Réutilisation et extension de `CastObjectsOnMatUseCase` (introduit en D3) avec angle d'orientation `0..360°`, ordre de couche (`spatialLayerIndex`), chevauchements (`d < 0.12`), clusters (`d < 0.28`), cônes directionnels (`±30°`) et 7 tirages (`4` tapis : `SELF_CONCENTRIC`, `TIMELINE_BANDS`, `LIFE_QUADRANTS`, `ZODIAC_WHEEL_12` + `3` pioches au sac : 3, 5, 7 charmes).
  - `InterpretCharmCastUseCase` (proximité Significateur, clusters, influence de superposition, cônes directionnels `±30°`, synthèse et conseil final).
- [x] **D7.2 — Assets, UI, Codex, Stats & Recette** :
  - 26 VectorDrawables `ic_charm_*.xml` + `ic_charm_casting_menu.xml`, `CharmCastingMatCanvas` (4 tapis interactifs avec sélection/superposition/flèches directionnelles), `CharmCastingDrawTray`, `CharmCastingResultSection`, `strings_charm_casting.xml` (5 locales).
  - **Codex & Lore (`UX-3`)** : grille des 26 breloques (filtre par catégorie & tag directionnel `filterTags`), pop-up avec bascule *Face Visible / Face Cachée* + guide *Histoire du Magpie Oracle & Lecture spatiale*.
  - **Stats (`UX-4`)** : *Graphe Araignée* des **Éléments / Domaines**, *Barres* Zones de chute, Top Charmes & Formats, *Barre empilée* Face Visible vs Cachée.
  - `GameType.CHARM_CASTING`, support `Tap/Shake` + `SHA-256`, tests JVM (`CharmCastingDomainTest`, `CharmCastingDrawViewModelTest`, `OracleCodexTest`, `ComputeAdvancedStatsUseCaseTest`, `DomainUseCasesTest`), `lintDebug`, `assembleRelease`.

---

### Lot D9 — Conchyomancie (Cauris & Coquillages) — **[Livré]**
**Specs :** [`CONCHYOMANCIE_REFERENCE.md`](./docs/conchyomancy/CONCHYOMANCIE_REFERENCE.md) • [`CONCHYOMANCIE_TIRAGES_ET_SYNTHESE.md`](./docs/conchyomancy/CONCHYOMANCIE_TIRAGES_ET_SYNTHESE.md)

- [x] **D9.1 — Domaine Pur Kotlin (`domain/divination/conchyomancy/`)** :
  - `ObiFigure` (5 figures à 4 cauris + règle de confirmation sur *Alafia* / *Etawa*), `OduSign` (16 *Odu* du *Merindinlogun* + *Opira*, mode simple & double 256 chemins), `ShellSymbol` (tirage intuitif 3 coquillages).
  - Réutilisation de `CastObjectsOnMatUseCase` (D3/D7) sur la natte *Ate* pour le lancer à 16 cauris (détection *Iré* vs *Osogbo* et *Dedans vs Dehors*).
  - `InterpretConchyomancyUseCase`.
- [x] **D9.2 — Assets, UI, Codex, Stats & Recette** :
  - `ic_cowrie_open.xml`, `ic_cowrie_closed.xml`, `CowrieMatCanvas`, 6 VectorDrawables coquillages intuitifs, `ic_conchyomancy_menu.xml`.
  - `strings_conchyomancy.xml` (5 locales).
  - **Codex & Lore (`UX-3`)** : encyclopédie des **5 figures *Obi***, **16+1 *Odu* du *Merindinlogun*** et **6 Coquillages intuitifs** avec pop-up détaillé + guide *Histoire des cauris & Systèmes divinatoires*.
  - **Stats (`UX-4`)** : *Histogramme* des **16 Odu** / **5 figures Obi**, *Barres empilées* **Iré vs Osogbo** et **Cauris Ouverts vs Fermés**, *Courbe* de tendance *Oui / Nuancé / Non*.
  - `GameType.CONCHYOMANCY`, `ConchyomancyScreen` (`Tap/Shake` + `SHA-256`), tests JVM + `lintDebug`, R8 Release.

---

### Lot D4 — Astragalomancie (Osselets Antiques) — **[Livré]**
**Specs :** [`ASTRAGALOMANCIE_REFERENCE.md`](./docs/astragalomancy/ASTRAGALOMANCIE_REFERENCE.md) • [`ASTRAGALOMANCIE_TIRAGES_ET_SYNTHESE.md`](./docs/astragalomancy/ASTRAGALOMANCIE_TIRAGES_ET_SYNTHESE.md)

- [x] **D4.1 — Domaine Pur Kotlin (`domain/divination/astragalomancy/`)** :
  - `AstragalFace` (`CHIOS_1`, `HYPTIOS_3`, `PRANES_4`, `KOOS_6`) avec distribution pondérée réaliste (`10/40/40/10 %`) ou équiprobable (`25 %`).
  - Tables complètes **Oracle de Boura (35 combinaisons à 4 osselets)**, **Asie Mineure (56 combinaisons à 5 osselets)** et **24 Lettres grecques**.
  - `InterpretAstragalomancyUseCase` (lookup tuple trié, nom mythologique, degré d'augure, conseil).
- [x] **D4.2 — Assets & Localisation** :
  - 4 VectorDrawables anatomiques d'osselet (`ic_astragal_face_1/3/4/6.xml`), `AstragalTableCanvas` (marbre gravé + rebond), `ic_astragalomancy_menu.xml`.
  - `strings_astragalomancy.xml` dans les 5 locales.
- [x] **D4.3 — UI, Codex, Stats & Recette** :
  - `GameType.ASTRAGALOMANCY`, `AstragalomancyDrawScreen` (`Tap/Shake` + `SHA-256`).
  - **Codex & Lore (`UX-3`)** : catalogue complet des 4 faces d'osselet, des 35 coups de Boura, des 56 oracles d'Asie Mineure et des 24 lettres grecques avec pop-up de sentence & mythologie + guide *Histoire & Probabilités antiques*.
  - **Stats (`UX-4`)** : *Histogramme comparatif* des faces obtenues (`1, 3, 4, 6`) **Observé vs Théorique (`10/40/40/10 %`)**, *Courbe* du degré d'augure, *Barres horizontales* des combinaisons/divinités les plus fréquentes.
  - Tests JVM vérifiant l'exhaustivité exacte des 35 et 56 combinaisons (`AstragalomancyDomainTest`, `AstragalomancyDrawViewModelTest`, `OracleCodexTest`, `ComputeAdvancedStatsUseCaseTest`, `DomainUseCasesTest`), `lintDebug`, R8 Release.

---

### Lot D8 — Bâtonnets Taoïstes (Kau Cim / Qiu Qian + Jiaobei) — **[Livré]**
**Specs :** [`KAU_CIM_REFERENCE.md`](./docs/kau_cim/KAU_CIM_REFERENCE.md) • [`KAU_CIM_TIRAGES_ET_SYNTHESE.md`](./docs/kau_cim/KAU_CIM_TIRAGES_ET_SYNTHESE.md)

- [x] **D8.1 — Domaine Pur Kotlin (`domain/divination/kaucim/`)** :
  - `KauCimLot` (`1..100` lots), `KauCimFortuneGrade` (`SHANG_SHANG` .. `XIA_XIA`), `JiaobeiResult` (`SHENG_JIAO`, `XIAO_JIAO`, `YIN_JIAO`).
  - `DrawKauCimStickUseCase` & `ThrowJiaobeiUseCase` (machine à états rituelle 2 temps avec écartement des bâtonnets refusés en session).
  - `InterpretKauCimUseCase` (sceau de fortune + poème + allusion + grille thématique *Jieqian* ciblée).
- [x] **D8.2 — Assets, UI, Codex, Stats & Recette** :
  - `QiantongCanvas` (tube de bambou secouable animé), `ic_kau_cim_jiaobei_yang/yin.xml`, `QianshiPaperCard`, `ic_kau_cim_menu.xml`.
  - `strings_kau_cim.xml` (corpus complet des 100 poèmes & grilles *Jieqian* dans les 5 locales).
  - **Codex & Lore (`UX-3`)** : recueil consultable des **100 Bâtonnets *Qianshi*** (filtre par niveau de fortune *Shang-Shang → Xia-Xia* ou recherche par numéro) avec pop-up poème + *Jieqian*, + guide *Histoire des temples taoïstes & Rituel Jiaobei*.
  - **Stats (`UX-4`)** : *Histogramme* des **5 Niveaux de Fortune** tirés, *Barre empilée* du taux de validation **Jiaobei** (*Sheng / Xiao / Yin Jiao*), *Courbe* d'évolution de la fortune.
  - `GameType.KAU_CIM`, `KauCimDrawScreen` (`Tap/Shake` + `SHA-256`), tests JVM (`KauCimDomainTest`, `KauCimDrawViewModelTest`, `OracleCodexTest`, `ComputeAdvancedStatsUseCaseTest`, `DomainUseCasesTest`) + `lintDebug`, R8 Release.

---

### Lot D5 — Astrologie Complète (Thème Natal, Transits & Synastrie Hors-Ligne) — **[Livré]**
**Specs :** [`ASTROLOGIE_REFERENTIEL.md`](./docs/astrology/ASTROLOGIE_REFERENTIEL.md) • [`ASTROLOGIE_CALCULS_ET_SYNTHESE.md`](./docs/astrology/ASTROLOGIE_CALCULS_ET_SYNTHESE.md)

- [x] **D5.1 — Socle Données Profils (`MIGRATION_4_5` Room)** :
  - Ajouter `UserProfileEntity` (table `user_profiles`) dans `AppDatabase` (`version = 5`, `MIGRATION_4_5` non-destructive + tests instrumentés `AppDatabaseInstrumentedTest`).
  - Embarquer un gazetteer compact hors-ligne (`assets/cities_offline.bin`) pour auto-complétion ville → `(lat, lon, ZoneId)`.
- [x] **D5.2 — Moteur Astronomique Pur Kotlin (`domain/divination/astrology/`)** :
  - `AstroEphemerisEngine` (Meeus / JPL Standish pur Kotlin, 0 réseau, 0 GPL) pour longitudes géocentriques (`Soleil`..`Pluton`, détection rétrograde, Nœud Nord/Sud, Lilith, Chiron).
  - `CalculateHousesUseCase` (Temps Sidéral Local, obliquité vraie, cuspides **Placidus** avec repli polaire Porphyry `|lat| ≥ 66,5°`, **Whole Sign**, **Equal**, **Porphyry**).
  - `ComputeAspectsUseCase` (aspects majeurs + mineurs configurables, applicatif/séparatif) et `InterpretAstrologyChartUseCase` (Big Three, éléments/modes, Grand Trigone / T-Carré / Stellium / Yod).
- [x] **D5.3 — Assets, UI, Codex, Stats & Recette** :
  - `NatalChartWheelCanvas` (`360°` interactive anti-collision, bi-roue pour Transits & Synastrie), 28 glyphes VectorDrawable (`ic_astro_sign_*`, `ic_astro_planet_*`, maison/aspect/menu), `strings_astrology.xml` (5 locales) et gestion de profils partagée `AstroProfileSheet` dans `AstrologyDrawScreen` et `SettingsScreen`.
  - 4 modes : *Thème Natal*, *Transits du jour*, *Synastrie*, *Dés Astrologiques (entropie SHA-256)*.
  - **Codex & Lore (`UX-3`)** : encyclopédie interactive des **12 Signes, 14 Astres, 12 Maisons & 11 Aspects** (49 fiches avec nuance rétrograde/ombre) + guide *Histoire & Lecture d'un Thème*.
  - **Stats (`UX-4`)** : *Graphe Araignée* des **4 Éléments** & **3 Modes** (*Cardinal / Fixe / Mutable*), *Barre empilée* Aspects (*Harmoniques vs Dynamiques*) et *Barres* Top Signes & Modes consultés.
  - Tests astronomiques JVM validés (`AstrologyDomainTest`, `AstrologyDrawViewModelTest`, `OracleCodexTest`, `ComputeAdvancedStatsUseCaseTest`, `DomainUseCasesTest`, `ManagementAndStatsViewModelsTest`), `GameType.ASTROLOGY`, `lintDebug`, R8.

---

### Lot D6 — Numérologie Pythagoricienne — **[Livré]**
**Specs :** [`NUMEROLOGIE_REFERENCE.md`](./docs/numerology/NUMEROLOGIE_REFERENCE.md) • [`NUMEROLOGIE_CALCULS_ET_SYNTHESE.md`](./docs/numerology/NUMEROLOGIE_CALCULS_ET_SYNTHESE.md)

- [x] **D6.1 — Domaine Pur Kotlin (`domain/divination/numerology/`)** :
  - `PythagoreanTable`, normalisation Unicode NFD sans accents, réduction théosophique préservant `11/2`, `22/4`, `33/6` et dettes karmiques `13, 14, 16, 19`.
  - `CalculateNumerologyProfileUseCase` : Chemin de vie, Expression, Intime, Réalisation, Actif, Héréditaire, Maturité, Année/Mois/Jour personnels, 4 Réalisations/Défis, **Grille d'Inclusion (1–9)** et **Flèches de Pythagore**.
  - `InterpretNumerologyProfileUseCase` (synthèse croisée + compatibilité 2 profils + vibration de mot/projet + Nombre Guide du jour SHA-256).
- [x] **D6.2 — Assets, UI, Codex, Stats & Recette** :
  - Réutilisation directe de `user_profiles` (D5).
  - `InclusionGridCard` (carré `3×3` interactif) & `NumerologyMandalaCanvas`, `ic_numerology_menu.xml`, `strings_numerology.xml` (5 locales).
  - **Codex & Lore (`UX-3`)** : galerie des **9 Nombres + 3 Maîtres Nombres (`11, 22, 33`) + 4 Dettes Karmiques (`13, 14, 16, 19`)** avec pop-up forces/défis/mots-clés + guide *Histoire pythagoricienne & Méthodes de calcul*.
  - **Stats (`UX-4`)** : *Graphe Araignée* & *Histogramme* de la **Grille d'Inclusion (`1..9`)** du profil actif (avec seuil d'équilibre), *Courbe* de vibration des 12 mois de l'Année Personnelle.
  - `GameType.NUMEROLOGY`, tests JVM complets sur cas réels connus (`NumerologyDomainTest`, `NumerologyDrawViewModelTest`, `OracleCodexTest`, `ComputeAdvancedStatsUseCaseTest`, `DomainUseCasesTest`, `ManagementAndStatsViewModelsTest`), `lintDebug`, R8.

---

## 6. Ordre d'Exécution Recommandé

> **Règle de cadence :** Pause obligatoire à la fin de chaque lot livré (tests, Lint, Release R8 et documentation à jour) afin que l'utilisateur puisse tester sur téléphone et valider avant de lancer le lot suivant.

1. **Phase A — Fondation UX/UI (`Lot UX-1` + `Lot UX-2`)** : assainir le menu principal, la navigation basse et l'ergonomie des dés *avant* d'ajouter de nouveaux écrans pour éviter de propager la dette UX *(Livré)*.
2. **Phase B — Socles Transverses Immédiats (`Lot UX-3` + `Lot UX-4` + `Lot UX-5`)** : livrer le **Codex + Pop-ups + Guide Histoire/Utilisation**, déployer la **bibliothèque de graphiques (`Barres, Courbes, Araignée, Histogrammes`) + Stats avancées** et ajouter la **guidance d'intention pendant la pioche (`OracleIntentionGuidanceCard`)** *(Livré)*.
3. **Phase C — Socles Textuels & Visuels (`Lot D1 Tarot` [Livré] → `Lot D2 Yi Jing` [Livré])** : les deux grands classiques les plus attendus, qui réutilisent directement l'architecture `divination_readings`, `UX-3`, `UX-4` et `UX-5` sans migration Room.
4. **Phase D — Socle Spatial 2D (`Lot D3 Lithomancie` [Livré] → `Lot D7 Charm Casting` [Livré] → `Lot D9 Conchyomancie` [Livré])** : création du moteur partagé `CastObjectsOnMatUseCase` en D3, amorti immédiatement sur D7 et D9.
5. **Phase E — Rituels & Cléromancie (`Lot D4 Astragalomancie` [Livré] → `Lot D8 Kau Cim` [Livré])** : mécaniques de lancer pondéré / rituel en 2 temps.
6. **Phase F — Moteurs Analytiques & Profils (`Lot D5 Astrologie` [Livré] → `Lot D6 Numérologie` [Livré])** : introduction unique de `MIGRATION_4_5` (`user_profiles`), amortie entre les deux modules.
7. **Phase G — Recettage Final (`Lots R1, R2` [Livrés] & `Lot R3` [Planifié] — Post-D6)** : scalabilité stats/pagination, grimoire/sauvegarde locale, moteur audio natif chill & haptique, passe qualité/accessibilité, puis ergonomie des profils (rouleaux date/heure & gazetteer hors-ligne haute densité) et chorégraphies physiques des lancers.

---

## 7. Lots de Recettage Final (Post-D6)

### Lot R1 — Scalabilité Stats, Pagination, Grimoire & Sauvegarde Locale — **[Livré]**
- [x] **R1.1 — Pagination de l'Historique & Calcul Stats Off-Main-Thread** :
  - Déporter l'exécution de `ComputeGameStatsUseCase` et `ComputeAdvancedStatsUseCase` dans `GameStatsViewModel` sur `dispatchers.default` (`withContext`) pour garantir 0 jank sur le Main Thread même avec plusieurs milliers de tirages.
  - Remplacer le chargement brut complet de l'historique dans `FullGameHistoryList` / `GameStatsScreen` par une **pagination SQLite Room** (`LIMIT / OFFSET` ou `Paging 3` sur `LaunchLogDao` et `DivinationReadingDao`) permettant de **consulter 100 % de l'historique sans limite** tout en gardant une empreinte mémoire constante.
  - Ajouter des tests de non-régression JVM/DAO vérifiant le chargement multi-pages et le maintien de l'exactitude des agrégats globaux (`7j / 30j / Tout`).
- [x] **R1.2 — Explorateur / Journal Unifié des Tirages Rejouables (Paginé)** :
  - Compléter le tiroir rapide (`MAX_RECENT_ITEMS` récents) par un **Journal des Tirages Unifié** paginé et consultable sans limite, avec filtres par art divinatoire, statut favori et recherche texte.
  - Permettre de rouvrir et rejouer fidèlement **n'importe quel ancien tirage** (`divination_readings`, y compris les tapis 2D et thèmes astrologiques/numérologiques), quelle que soit son ancienneté.
- [x] **R1.3 — Grimoire Personnel : Questions, Notes & Favoris (`MIGRATION_5_6` Room)** :
  - Ajouter de façon non destructive (`MIGRATION_5_6` + schéma `6.json` + test `AppDatabaseInstrumentedTest`) les colonnes `questionText`, `personalNote` et `isFavorite` sur `divination_readings`.
  - Permettre de saisir/éditer la question posée avant ou après le tirage, d'ajouter une note de ressenti post-tirage et de marquer un tirage en favori depuis la vue résultat ou le Journal.
- [x] **R1.4 — Sauvegarde & Restauration Locale JSON (100 % Hors-Ligne)** :
  - Ajouter dans `SettingsScreen` un export / import complet en JSON versionné (`launch_logs`, `divination_readings`, `dice_sets`, `user_profiles`, préférences utiles) via le Storage Access Framework Android (`ACTION_CREATE_DOCUMENT` / `ACTION_OPEN_DOCUMENT`, **zéro permission stockage requise**).
  - Validation stricte du schéma à l'import, gestion fusion ou remplacement avec confirmation explicite, et tests unitaires de sérialisation/désérialisation R8-safe (sans réflexion).

### Lot R2 — Moteur Audio Natif *Chill*, Haptique & Passe Qualité Transverse — **[Livré]**
- [x] **R2.1 — Moteur Audio Natif Procédural *Chill* (`AudioTrack` PCM pur Kotlin, zéro asset lourd)** :
  - Créer un synthétiseur audio natif 100 % Kotlin basé sur `android.media.AudioTrack` (synthèse PCM temps réel / pré-calculée en mémoire en coroutines `Dispatchers.Default`, **0 fichier `.mp3`/`.wav`** pour préserver le poids minimal de l'APK et zéro dépendance externe).
  - Concevoir une palette sonore douce, apaisante et *chill* (enveloppes ADSR sans clic, harmoniques chaudes de bol chantant / carillon cristallin / bois taoïste / parchemin / pierre minérale / dés) adaptée aux gestes clés :
    - Ouverture / révélation d'oracle (carillon harmonique pentatonique doux / bol tibétain subtil),
    - Pioche ou retournement de lame / rune / hexagramme,
    - Secousse & impact feutré (dés, osselets, cauris, tube *Qiantong*, pierres/charmes sur tapis).
  - Respecter le focus audio système / mode silencieux (`AudioAttributes.USAGE_GAME` / `CONTENT_TYPE_SONIFICATION`) et libérer proprement les buffers à l'arrêt (`DefaultLifecycleObserver` / `DisposableEffect`).
- [x] **R2.2 — Retour Haptique & Préférences Sensorielles (`SettingsScreen` + `DataStore`)** :
  - Ajouter dans `UserPreferencesRepository` et la section *Gestes & Retours* de `SettingsScreen` deux interrupteurs dédiés (**Vibrations haptiques** et **Sons chill** + contrôle/aperçu rapide), persistés dans `user_settings`.
  - Câbler les micro-retours haptiques natifs (`HapticFeedbackConstants`) sur les moments clés (secousse détectée, sélection de symbole, révélation finale) sans gêner l'interaction `Tap` / `Shake`.
- [x] **R2.3 — Passe Transverse Qualité : Adaptatif, Accessibilité TalkBack, Compose 60 fps & 5 Locales** :
  - Audit complet *Edge-to-Edge* et dispositions adaptatives paysage / tablette / pliable (`WindowSizeClass`) sur les 14 modules, le Codex et les Stats.
  - Passe accessibilité TalkBack : `contentDescription` et sémantique claire sur les `Canvas` interactifs (`NatalChartWheelCanvas`, tapis 2D, `YiJingHexagramCanvas`, graphiques `Charts.kt`) et vérification des contrastes.
  - Audit `jetpack-compose-performance` (stabilité des états, `drawWithCache`, zéro allocation en phase draw pendant les animations de lancer) et revue anti-troncature UI dans les **5 locales (`EN, FR, ES, DE, PT`)**.

### Lot R3 — Ergonomie des Profils (Rouleaux Date/Heure & Villes Hors-Ligne Haute Densité) & Chorégraphies Physiques des Lancers — **[À faire]**

> **Règle d'exécution :** Marquer une **pause obligatoire après chaque sous-lot (`R3.1`, `R3.2`, `R3.3`)** une fois les tests JVM, `lintDebug`, `assembleRelease` R8 et les mises à jour documentaires validés, afin de permettre le test sur téléphone avant de passer au sous-lot suivant.

- [x] **R3.1 — Sélecteurs à Rouleaux Crantés pour Date & Heure de Naissance (`MysticBirthDatePickerDialog` & `MysticBirthTimePickerDialog`)** :
  - Créer dans `ui/common/` un sélecteur de date de naissance **Mystic Arcana** à **3 rouleaux fluides crantés** (`LazyColumn` + `rememberSnapFlingBehavior` + micro-retour haptique `CLOCK_TICK` via `LocalOrakniumFeedback`) pour **`Jour (1..31 adapté dynamiquement au mois et aux années bissextiles) | Mois nommé localisé | Année (1900..2100)`**, complété par un **bandeau horizontal de saut rapide par décennies** (`1940, 1950, …, 2020`).
  - Créer un sélecteur compagnon à **2 rouleaux crantés** **`Heure (00..23) | Minute (00..59)`** pour l'heure de naissance.
  - Remplacer les 5 `OutlinedTextField` numériques bruts dans **`AstroProfileSheet`** (date + heure) **ainsi que** le champ texte ISO brut dans **`NumerologyDrawTray`** (`IdentityBlockFields` pour Profil A et Profil B) par des cartes/champs cliquables affichant la date et l'heure formatées selon la locale active, accessibles à TalkBack et traduits dans les **5 locales (`EN, FR, ES, DE, PT`)**.

- [x] **R3.2 — Gazetteer Hors-Ligne Haute Densité (~47 000 Villes GZIP) & Refonte UX du Sélecteur de Lieu (Zéro Permission `INTERNET`)** :
  - **Maintien strict du 100 % hors-ligne (`ADR-031`)** : aucune permission `android.permission.INTERNET` ajoutée dans `AndroidManifest.xml`, préservant intégralement la Politique de Confidentialité et la fiche *Data Safety* Google Play.
  - **Gazetteer GeoNames GZIP (`assets/cities_offline.bin`, `< 1 Mo`)** : remplacer l'échantillon initial (~310 villes) par une base compressée GZIP issue de **GeoNames (`CC-BY 4.0`, attribution ajoutée dans `InfoScreen`)** couvrant **~35 000 à 45 000 villes mondiales** (toutes les villes mondiales `> 15 000` hab. + maillage densifié `> 2 000–5 000` hab. sur les bassins des 5 locales `FR/DOM-TOM, BE, CH, CA, ES, DE, AT, PT, BR, US, GB…`), incluant `Ville | Pays | Région/Dépt | Lat | Lon | TimeZoneId | Population`.
  - **Moteur de recherche pur Kotlin (`OfflineCity` & `CityGazetteerParser`)** : rétrocompatibilité 5 ou 7 colonnes, normalisation insensible aux accents, tirets, apostrophes et espaces (`st malo` → `Saint-Malo`, `st etienne` → `Saint-Étienne`), filtrage combiné `Ville + Pays` (`Paris FR` vs `Paris US`) et tri par pertinence (**correspondance exacte > préfixe pondéré par population > inclusion**), couvert par tests unitaires JVM.
  - **Refonte UX dans `AstroProfileSheet`** :
    - Ouvrir au tap un **dialogue / sélecteur de recherche dédié plein-hauteur** pour que la liste scrollable (jusqu'à 25 suggestions affichant `Ville • Région/Dépt • Pays` + `Fuseau`) ne soit jamais masquée par le clavier virtuel dans la `ModalBottomSheet`.
    - Afficher une **carte « Lieu validé » explicite** distincte de la requête texte (corrigeant le bug où taper un nom sans cliquer conservait silencieusement les coordonnées par défaut de Paris).
    - Ajouter un état vide explicite *« Aucune ville trouvée »* avec bouton de bascule directe vers la saisie GPS manuelle, et remplacer la saisie texte libre de fuseau horaire par un **sélecteur `ZoneId` recherchable**.

- [ ] **R3.3 — Chorégraphies d'Animation Physique des Lancers (60 fps `graphicsLayer`)** :
  - Remplacer les attentes figées (`380–450 ms`) par de véritables **chorégraphies physiques de lancer en 2 temps** (*1. Élan / secousse du récipient* → *2. Projection balistique, rotation, atterrissage échelonné `stagger` et rebond*), pilotées à 100 % via `Modifier.graphicsLayer` (zéro allocation en phase draw, `ADR-032`), synchronisées avec `LocalOrakniumFeedback` (haptique + `ChillSoundCue` à l'impact), **désactivées lors de la relecture d'un tirage sauvegardé (`?readingId=`)**, respectueuses du facteur système d'animations réduites et de `revealTransitionDelayMs = 0L` dans les tests unitaires JVM :
    1. **Jets spatiaux sur tapis 2D (`LithomancyDrawTray` / `LithomancyMatCanvas`, `CharmCastingDrawTray` / `CharmCastingMatCanvas`, `ConchyomancyDrawTray` / `CowrieMatCanvas` 16 cauris)** : oscillation énergétique de la coupe/bol/panier avec brassage interne au déclenchement, puis dispersion balistique radiale des pierres/breloques/cauris depuis le point de jet vers leurs coordonnées finales `(x, y)` avec rotation en vol, léger rebond échelonné à l'impact et fondu des lignes de clusters une fois les objets stabilisés.
    2. **Cléromancie, Bâtonnets, Pièces & Pioches au sac (`AstragalomancyDrawTray` / `AstragalTableCanvas`, `ConchyomancyDrawTray` Obi 4 & Croix 8, `KauCimDrawTray` Qiantong + Jiaobei, `YiJingDrawTray` 3 sapèques & tiges d'achillée, `AstrologyDrawTray` Astro-Dés, et bourses velours Lithomancie / Charmes / Coquillages)** : agitation du gobelet d'osselets et roulement des 3 dés astrologiques (*Astre / Signe / Maison*) ; secousse verticale/angulaire du tube `Qiantong` avec **émergence visuelle du bâtonnet élu** hors du cylindre et jet en cloche + rebond des deux blocs `Jiaobei` ; tournoiement aérien des **3 sapèques** (ou division animée du faisceau d'achillée) avant tracé du trait d'hexagramme ; frémissement de la bourse et sortie glissée de l'objet pour les pioches séquentielles.
    3. **Lancer de Dés (`OrakniumDiceCanvas` sur `DiceRollScreen`, zéro modification fonctionnelle des mini-jeux)** : enrichir l'animation visuelle des polyèdres non verrouillés avec un saut parabolique, un roulis multi-tours, un défilement rapide de valeurs intermédiaires pendant `isRolling` et un rebond d'atterrissage décalé (*stagger*), tout en laissant les dés verrouillés parfaitement ancrés.
  - **Préparation de la release production** : incrémenter `versionCode` / `versionName` dans `app/build.gradle.kts` (si pas déjà fait), mettre à jour `CHANGELOG.md` et `PLAY_STORE.md` (notes de version multi-locales `<= 500` car.), puis valider `testDebugUnitTest`, `lintDebug` et le build Release R8 signé (`assembleRelease` / `bundleRelease`).
