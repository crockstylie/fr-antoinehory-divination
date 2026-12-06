# RUNES_TIRAGES_ET_SYNTHESE.md — Types de Tirages, Emplacements & Moteur de Synthèse

> **Source de vérité fonctionnelle et algorithmique** pour les tirages de runes dans **Oraknium**, basée sur les méthodes progressives présentées par [Garaulion](https://garaulion.fr/comment-utiliser-les-runes-viking-divinatoires/) et adaptée à une exécution **100 % hors-ligne** en Kotlin pur.

---

## 1. Parcours Utilisateur du Tirage (UX Cible)

1. **Étape 1 — Choix du tirage (`SpreadSelection`)** :
   - L'utilisateur choisit parmi les **4 tirages disponibles** (1, 3, 5 ou 7 runes), chacun affiché avec :
     - son titre, son niveau de profondeur (*Découverte*, *Intermédiaire*, *Avancé*, *Approfondi*),
     - un mini-schéma géométrique des emplacements,
     - la liste des positions et leur signification,
     - un toggle optionnel *"Autoriser les runes renversées"* (activé par défaut ou activable selon la préférence).
2. **Étape 2 — Pioche progressive une à une (`InteractiveDrawing`)** :
   - Un plateau de **24 pierres runiques face cachée** (mélangées via `EntropySeedGenerator` + `SensorEntropyCollector`) est présenté à l'utilisateur.
   - L'utilisateur **pioche les runes une à une** (en touchant une pierre ou en secouant l'appareil selon le mode `TAP`/`SHAKE`, chaque pioche capturant une nouvelle entropie matérielle).
   - À chaque pioche :
     - la rune tirée se retourne avec animation (`rotationY` / révélation Mystic Arcana),
     - son orientation (`Droite` ou `Renversée` si `canBeReversed == true`) est déterminée par le tirage SHA-256,
     - elle vient se placer dans l'emplacement actif (`1/3`, `2/3`, `3/3`…),
     - un aperçu rapide du nom + mots-clés s'affiche sans couper l'élan du tirage.
3. **Étape 3 — Lecture détaillée & Synthèse (`ReadingReveal`)** :
   - Vue du plateau complet (disposition spatiale du tirage) cliquable emplacement par emplacement.
   - **Section 1 — Détail par rune (Sens × Emplacement)** : pour chaque rune tirée, affichage :
     - de sa position et du rôle de l'emplacement (*ex. « Position 2 — L'Obstacle »*),
     - de son orientation (*À l'endroit* / *Renversée — Merkstave* / *Symétrique*),
     - de sa signification adaptée **à la fois à son sens et à l'emplacement qu'elle occupe**.
   - **Section 2 — Synthèse globale du tirage** : lecture transversale générée automatiquement (Ætt dominant, équilibre fluidité/vigilance, synergies entre runes tirées, conseil final).
   - **Traçabilité** : pastille interactive `SHA-256 #XXXXXX` (`EntropyTraceDialog`) + enregistrement dans l'historique local.

---

## 2. Les 4 Types de Tirages (Référentiel Garaulion)

### Tirage 1 — La Rune du Jour (`DAILY_ONE` — 1 Rune)
- **Niveau** : Découverte / Quotidien
- **Disposition** : 1 rune centrée
- **Emplacement** :
  1. **Énergie & Conseil du jour** (`DAILY_GUIDANCE`) : éclaire le thème principal du moment, une question simple ou l'attitude à adopter.

### Tirage 2 — Le Tirage des Nornes (`NORNS_THREE` — 3 Runes)
- **Niveau** : Classique / Équilibré
- **Disposition** : 3 runes alignées de gauche à droite (`[1] [2] [3]`)
- **Emplacements** :
  1. **Passé / Contexte** (`CONTEXT_PAST` — *Urðr*) : ce qui précède la situation et les bases déjà posées.
  2. **Présent / Point d'attention** (`PRESENT_FOCUS` — *Verðandi*) : l'énergie active maintenant et ce qui demande votre attention.
  3. **Futur / Évolution possible** (`FUTURE_OUTCOME` — *Skuld*) : la piste à explorer ou la direction vers laquelle la situation tend.

### Tirage 3 — Le Tirage en Croix (`CROSS_FIVE` — 5 Runes)
- **Niveau** : Intermédiaire / Complet
- **Disposition** : Croix centrée (`[Haut]` / `[Gauche] [Centre] [Droite]` / `[Bas]`)
- **Emplacements** (inspirés de Garaulion) :
  1. **Le Contexte (Centre)** (`HEART_CONTEXT`) : ce qui entoure et résume actuellement la situation.
  2. **L'Obstacle (Haut)** (`OBSTACLE`) : ce qui freine, bloque ou complique les choses.
  3. **La Ressource (Bas)** (`RESOURCE`) : ce sur quoi vous pouvez vous appuyer pour avancer.
  4. **La Piste (Gauche)** (`PATH_ACTION`) : une direction concrète ou une attitude à considérer.
  5. **L'Évolution possible (Droite)** (`EVOLUTION`) : ce vers quoi la situation peut tendre si vous intégrez la piste.

### Tirage 4 — Le Grand Tirage d'Odin (`ODIN_SEVEN` — 7 Runes)
- **Niveau** : Approfondi
- **Disposition** : 6 runes en rangée (ou grille `3×2` sur mobile portrait) + 1 rune de synthèse centrée en dessous (`[1][2] [3][4] [5][6]` + `[7]`)
- **Emplacements** (fidèles à Garaulion) :
  1. **Situation — Aspect visible** (`SITUATION_VISIBLE`) : les faits manifestes de la problématique.
  2. **Situation — Aspect sous-jacent** (`SITUATION_HIDDEN`) : l'enjeu émotionnel ou implicite de la problématique.
  3. **Origine — Facteur interne** (`ROOT_INTERNAL`) : vos choix, attitudes ou acquis qui ont conduit ici.
  4. **Origine — Facteur externe** (`ROOT_EXTERNAL`) : le contexte ou les influences extérieures qui ont mené à cette situation.
  5. **Piste — Opportunité à saisir** (`ADVICE_OPPORTUNITY`) : le levier positif à activer maintenant.
  6. **Piste — Point de vigilance** (`ADVICE_CAUTION`) : l'écueil à éviter ou la limite à poser.
  7. **Synthèse / Évolution** (`SYNTHESIS_OUTCOME`) : le message clé et l'évolution probable du tirage.

---

## 3. Matrice d'Interprétation : Sens × Emplacement

Pour éviter une simple concaténation mécanique de mots-clés, chaque rune possède :
1. **Sa polarité intrinsèque** (`RunePolarity`) :
   - `CONSTRUCTIVE` (*Fehu, Uruz, Ansuz, Raidho, Kenaz, Gebo, Wunjo, Jera, Algiz, Sowilo, Tiwaz, Berkano, Ehwaz, Laguz, Inguz, Dagaz, Othala*)
   - `CATALYST_CHALLENGE` (*Thurisaz, Hagalaz, Nauthiz*)
   - `PAUSE_MYSTERY` (*Isa, Eihwaz, Perthro, Mannaz*)
2. **Son sens** (`isReversed = false | true`) :
   - Si `isReversed == false` → texte principal *À l'endroit*.
   - Si `isReversed == true` → texte *Renversée (Merkstave)*.
3. **Le modulateur d'emplacement** (`SlotCategory`) :
   - **`CONTEXT_OR_PRESENT`** (*Contexte, Présent, Situation, Énergie du jour*) : décrit l'état actuel tel qu'il se manifeste.
   - **`PAST_OR_ROOT`** (*Passé, Origines*) : relie la rune aux acquis ou expériences qui expliquent le présent.
   - **`OBSTACLE_OR_CAUTION`** (*Obstacle, Vigilance*) :
     - Si la rune est **à l'endroit et constructive** → attention à l'**excès** ou à la **dépendance** à cette qualité (ex. *Fehu en obstacle = focalisation excessive sur le matériel*).
     - Si la rune est **renversée ou de friction** → met en lumière le **frein précis** à lever.
   - **`RESOURCE_OR_ADVICE`** (*Ressource, Piste, Opportunité*) :
     - Si la rune est **constructive** → levier direct à mobiliser.
     - Si la rune est **renversée ou d'épreuve** (*ex. Hagalaz, Isa, Nauthiz en ressource*) → indique que la **force naît de la sobriété, de la patience ou d'une remise en question lucide**.
   - **`OUTCOME_OR_SYNTHESIS`** (*Futur, Évolution, Synthèse*) : projette la tendance résultante et invite à l'action finale.

### Structure d'affichage par emplacement dans l'UI
Chaque carte de résultat d'emplacement présente :
1. **En-tête** : Numéro + Nom de l'emplacement (ex. `2 • L'Obstacle`) + Badge d'orientation (`À l'endroit` / `Renversée` / `Symétrique`).
2. **Identité de la rune** : Glyphe SVG + Nom + 3 mots-clés du visuel.
3. **Lecture contextualisée** : Phrase d'accroche reliant le **rôle de l'emplacement** au **sens de la rune**, suivie de la signification complète et d'un conseil court.

---

## 4. Algorithme Déterministe de Synthèse Globale (`InterpretRuneReadingUseCase`)

La synthèse doit rester **100 % hors-ligne**, **déterministe** (reproductible en tests unitaires JVM) et **localisable** via `StringProvider` dans les 5 langues (EN, FR, ES, DE, PT).

### Étape A — Analyse structurelle du tirage
Pour un tirage `drawnRunes: List<DrawnRune>` (taille 1, 3, 5 ou 7) :
1. **Comptage des Ættir** :
   - `freyrCount`, `heimdallCount`, `tyrCount` → détermine l'**Ætt dominant** (ou **Équilibre des trois Ættir** si égalité ou présence des 3 sans majorité nette) :
     - *Dominante Freyr* : enjeux concrets, ressources, vitalité et construction matérielle.
     - *Dominante Heimdall* : phase de transformation, épreuves structurantes, patience et protection.
     - *Dominante Týr* : dimension humaine, choix éthiques, intuition, clarté intérieure et accomplissement.
     - *Équilibre* : situation transversale mêlant action concrète, transformation et sens personnel.
2. **Indice de Fluidité (`fluidityBalance`)** :
   - Calcul du score normalisé selon `(runes droites constructives)` vs `(runes renversées ou d'épreuve/pause)` :
     - `FLOWING` (majorité fluide/constructive) : dynamique ouverte et porteuse.
     - `BALANCED` (équilibre forces/vigilance) : progression possible moyennant discernement.
     - `CHALLENGING` (majorité renversée ou épreuves *Hagalaz/Nauthiz/Isa*) : période charnière demandant patience, lucidité et recentrage.
3. **Détection de Synergies / Archétypes notables** (table de paires prioritaires si présentes dans le tirage) :
   - Exemples de synergies codifiées en Kotlin pur :
     - `FEHU + JERA` → *Récolte prospère* (efforts récompensés dans la durée).
     - `ISA + RAIDHO` → *Déblocage après la pause* (ou tension entre attente et besoin d'avancer).
     - `HAGALAZ + DAGAZ` → *Percée libératrice* (une secousse ouvre vers une clarté nouvelle).
     - `ANSUZ + KENAZ` → *Éclair de lucidité* (parole juste et compréhension profonde).
     - `GEBO + EHWAZ` → *Alliance fidèle* (partenariat équilibré et coopératif).
     - `THURISAZ + ALGIZ` → *Bouclier actif* (protection forte et limites saines).
     - `SOWILO + TIWAZ` → *Victoire honorable* (courage récompensé par le succès).
     - `LAGUZ + PERTHRO` → *Intuition révélatrice* (écoute des synchronicités et du ressenti).
     - `BERKANO + INGUZ` → *Nouveau cycle fertile* (maturation aboutissant à une renaissance).
     - `NAUTHIZ + EIHWAZ` → *Résilience inébranlable* (endurance dans la transition).
   *(Si le tirage est à 1 rune, aucune paire n'est cherchée ; on s'appuie sur l'Ætt, la polarité et le sens.)*

### Étape B — Construction de la Synthèse en 3 Blocs
1. **Titre archétypal du tirage** : ex. *"Élan créateur & clarté"* / *"Transition protégée"* / *"Patience avant le renouveau"*.
2. **Bloc 1 — Fil conducteur (Ætt dominant + dynamique globale)** : résume le climat général du tirage et la tension ou l'harmonie entre le début et la fin du tirage (notamment en comparant la 1re rune et la dernière rune / rune pivot).
3. **Bloc 2 — Synergie ou Point clé détecté** : met en avant la paire de runes la plus parlante (ou la rune en position *Cœur / Ressource / Obstacle* si aucune paire prédéfinie).
4. **Bloc 3 — Conseil de synthèse** : action recommandée tirée de la rune finale (`OUTCOME` / `SYNTHESIS`) ou de la rune de ressource (`RESOURCE`).

---

## 5. Intégration au Système d'Entropie & Statistiques d'Oraknium

- **Entropie SHA-256** :
  - Chaque pioche capture un `EntropyTrigger` (`Tap` avec coordonnées/durée ou `Shake`) + `SensorEntropyCollector`.
  - Le tirage complet conserve le `EntropySnapshot` de la dernière pioche (ou la liste des empreintes par rune consultable dans `EntropyTraceDialog`).
- **Statistiques (`GameStatsScreen`)** :
  - `GameType.RUNES` est loggué dans `launch_logs` (pour garder la compatibilité exacte avec le graphique global de répartition des jeux) avec un `result` synthétique formaté (ex. `"CROSS_FIVE:FEHU+,ISA+,DAGAZ+"`), tandis que le détail complet du tirage (emplacements, orientations, synthèse) est persisté dans une table dédiée `divination_readings`.
