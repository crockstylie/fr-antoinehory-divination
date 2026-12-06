# CHARM_CASTING_TIRAGES_ET_SYNTHESE.md — Tapis, Physique de Lancer & Synthèse

> **Source de vérité fonctionnelle et algorithmique** pour le module **Charm Casting** d'**Oraknium** (`100 %` hors-ligne, Kotlin pur).

---

## 1. Les 4 Tapis & Modes de Tirage (`CharmSpreadType`)

1. **Le Cercle du Soi (`SELF_CONCENTRIC` — 9 charmes + Significateur)** :
   - **Zone 1 (Cercle Intérieur, `r <= 0.42`)** : Monde intérieur, ce qui vous anime directement.
   - **Zone 2 (Anneau Intermédiaire, `0.42 < r <= 0.78`)** : Interactions, relations et actions concrètes.
   - **Zone 3 (Anneau Externe, `0.78 < r <= 1.0`)** : Influences extérieures, contexte ambiant.
   - **Hors Tapis (`r > 1.0`)** : Éléments qui quittent votre vie ou échappent au sujet.
2. **Le Tapis des 3 Temps (`TIMELINE_BANDS` — 7 charmes)** :
   - Trois bandes verticales : **Passé** (`x < -0.33`) • **Présent** (`-0.33 <= x <= 0.33`) • **Futur** (`x > 0.33`).
3. **La Rose des 4 Domaines (`LIFE_QUADRANTS` — 9 charmes)** :
   - 4 quadrants : **Cœur & Relations** • **Travail & Projets** • **Énergie & Corps** • **Esprit & Intuition** + Centre (**Synthèse immédiate**).
4. **La Roue des 12 Maisons (`ZODIAC_WHEEL_12` — 12 charmes)** :
   - Cercle divisé en 12 secteurs (`30°` chacun) correspondant aux 12 Maisons de la vie (de *I. Identité* à *XII. Inconscient*).
5. **Option Pioche Ciblée (`3`, `5` ou `7` charmes au sac)** : réutilise `InteractiveDrawTray` sans lancer spatial pour des questions rapides.

---

## 2. Simulation Physique & Spatiale (`CastCharmsUseCase`)

Alimentée à 100 % par `EntropySeedGenerator` (`SHA-256`) :
- Pour chaque charme tiré, génère :
  - Position `(x, y)` sur le tapis (avec gravité légère vers le centre pour éviter que tout tombe hors-tapis).
  - Angle d'orientation `angleDeg ∈ [0f, 360f)` (crucial pour `ARROW`, `KEY`, `BIRD`…).
  - État `isFaceDown` (probabilité configurable `15 %`, ou `0 %` si option désactivée).
  - Détection de **chevauchement** (`overlapCount` : si deux charmes ont $d < 0.12$, l'ordre de tirage détermine lequel est **au-dessus**).

---

## 3. Algorithme Déterministe de Synthèse (`InterpretCharmCastUseCase`)

1. **Proximité au Significateur / Centre** : identifie les 2 charmes les plus proches du Significateur (ou du centre) comme **Thème Dominant**.
2. **Analyse des Clusters & Superpositions** :
   - Regroupe les charmes séparés par $d < 0.28$ en **constellations narratives** (ex. `HEART + KEY` = *ouverture sentimentale*).
   - Si un charme est **posé sur** un autre, génère une phrase d'influence (*« X domine / protège / freine Y »*).
3. **Flèches Directionnelles** : pour `ARROW` / `BIRD` / `KEY`, calcule le charme le plus proche dans le cône d'orientation ($\pm 30^\circ$) et signale vers quoi pointe l'énergie (*« La Flèche dirige votre attention vers La Pièce d'Or »*).
4. **Équilibre Défis / Ressources & Zones** : synthétise les zones les plus peuplées vs les zones vides, puis conclut par un conseil concret.
