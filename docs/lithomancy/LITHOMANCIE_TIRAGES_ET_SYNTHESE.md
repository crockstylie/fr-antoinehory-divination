# LITHOMANCIE_TIRAGES_ET_SYNTHESE.md — Méthodes de Tirage & Synthèse Spatiale

> **Source de vérité fonctionnelle et algorithmique** pour les tirages de **Lithomancie** dans **Oraknium** (`100 %` hors-ligne, Kotlin pur).

---

## 1. Les 4 Modes de Consultation (`LithomancySpreadType`)

### 1. Le Jet Traditionnel sur Tapis (`LITHOMANCY_CAST_MAT` — 13 pierres lancées)
- **Expérience** : L'utilisateur secoue le téléphone (`SHAKE`) ou appuie/relâche sur le bol de pierres (`TAP`).
- **Moteur Spatial Déterministe (`CastObjectsOnMatUseCase`)** :
  - Alimenté par `EntropySeedGenerator` (`SHA-256`), il attribue à chacune des 13 pierres une coordonnée normalisée `(x, y)` dans `[-1.15, 1.15]²` (avec physique simple de rebond/non-superposition partielle).
  - **Zones lues** :
    - **Cœur (`r <= 0.35`)** : influences immédiates et décisives (poids $\times 3$).
    - **Cercle actif (`0.35 < r <= 0.85`)** : contexte actif et dynamique en cours (poids $\times 2$).
    - **Périphérie (`0.85 < r <= 1.0`)** : influences naissantes ou s'éloignant (poids $\times 1$).
    - **Hors du cercle (`r > 1.0`)** : facteurs extérieurs ou secondaires hors contrôle direct.
  - **Détection de Clusters** : deux pierres dont la distance euclidienne $d < 0.28$ forment un **regroupement** qui combine leurs messages (ex. `NEWS_UNAKITE` + `LOVE_ROSE_QUARTZ` = *nouvelle sentimentale imminente*).

### 2. La Pioche au Sac à 3 Pierres (`LITHOMANCY_BAG_THREE` — 3 pierres)
- **Réutilise `InteractiveDrawTray`** (bourse de pierres en tissu sombre, pioche séquentielle 1 à 1).
- **Emplacements** : `1. Situation / Énergie présente` • `2. Obstacle / Point de vigilance` • `3. Ressource / Évolution`.

### 3. La Pierre du Jour (`LITHOMANCY_DAILY_ONE` — 1 pierre)
- Pioche rapide d'une pierre guide avec couleur, élément et conseil pratique.

### 4. Tirage Binaire Oui / Non (`LITHOMANCY_YES_NO` — 2 pierres opposées / jet)
- Compare l'attraction vers le centre entre le pôle **Soleil / Lumière** (`SUN_TIGER_EYE`) et le pôle **Saturne / Limite** (`SATURN_OBSIDIAN`) + distance relative.

---

## 2. Algorithme de Synthèse (`InterpretLithomancyUseCase`)

1. **Pour le Jet sur Tapis (13 pierres)** :
   - Identifie les **1 à 3 pierres les plus proches du centre** (pierre pivot).
   - Calcule l'**élément dominant pondéré par la distance** (`Feu`, `Eau`, `Air`, `Terre`).
   - Repère le **cluster le plus serré** (paire la plus proche dans le cercle actif) et génère son interprétation combinée (notamment pour `NEWS_UNAKITE` dont le sens dépend de sa plus proche voisine).
   - Mentionne si `SATURN_OBSIDIAN` ou `JUPITER_AMETHYST` tombe au cœur vs hors cercle.
2. **Pour la Pioche 3 Pierres** :
   - Lecture Situation × Obstacle × Ressource + élément dominant.
3. **Persistance** : `divination_readings` (`systemType = "LITHOMANCY"`, `drawnItemsJson` incluant `x`, `y` et `zone` pour relecture exacte du tapis !).
