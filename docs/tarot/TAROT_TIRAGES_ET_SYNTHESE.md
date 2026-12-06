# TAROT_TIRAGES_ET_SYNTHESE.md — Tirages & Moteur de Synthèse du Tarot de Marseille

> **Source de vérité fonctionnelle et algorithmique** pour les tirages du Tarot de Marseille dans **Oraknium** (`100 %` hors-ligne, Kotlin pur).

---

## 1. Parcours Utilisateur & Options de Session

1. **Configuration (`SpreadSelection`)** :
   - Choix du tirage parmi **5 méthodes** (1, 3, 5, 10 ou 12 lames).
   - Choix du **Deck** : **22 Arcanes Majeurs seuls** (défaut historique pour le Tirage en Croix) ou **Jeu complet (78 lames)**.
   - Toggle **"Autoriser les lames renversées"** (`allowReversals = true` par défaut).
   - Mode **3 cartes configurable** : *Chronologique (Passé/Présent/Futur)* ou *Analytique (Situation/Obstacle/Conseil)*.
2. **Pioche Séquentielle (`InteractiveDrawing`)** :
   - Éventail incurvé interactif (ou grille) des cartes face cachée mélangées par `EntropySeedGenerator` (`TAP` direct sur une carte ou `SHAKE` pour tirer la lame suivante).
   - Retournement 3D (`rotationY` `0° -> 180°`) + rotation `180°` si renversée.
   - Particularité du **Tirage en Croix avec 22 Majeurs** : l'utilisateur pioche **4 cartes** (Pour, Contre, Conseil, Résultat), puis la **5e carte (Synthèse)** est révélée automatiquement par **réduction théosophique** !
3. **Lecture & Synthèse (`ReadingReveal`)** :
   - Plateau géométrique interactif, détail par position (`Sens × Emplacement`), synthèse qualitative + numérique, et pastille `SHA-256 #XXXXXX`.

---

## 2. Les 5 Types de Tirages (`TarotSpreadType`)

### 1. La Lame du Jour (`TAROT_DAILY_ONE` — 1 carte)
- **Disposition** : 1 carte centrée (`SINGLE`).
- **Emplacement** : `1. Énergie & Conseil du jour` (`CONTEXT_OR_PRESENT`).

### 2. Le Tirage à 3 Lames (`TAROT_THREE_LINE` — 3 cartes)
- **Disposition** : 3 cartes en ligne (`LINE_3`).
- **Variante A (Chronologique)** : `1. Passé / Origines` (`PAST_OR_ROOT`) • `2. Présent / Enjeu` (`CONTEXT_OR_PRESENT`) • `3. Futur / Direction` (`OUTCOME_OR_SYNTHESIS`).
- **Variante B (Analytique)** : `1. Situation` (`CONTEXT_OR_PRESENT`) • `2. Obstacle / Défi` (`OBSTACLE_OR_CAUTION`) • `3. Conseil` (`RESOURCE_OR_ADVICE`).

### 3. Le Tirage en Croix (`TAROT_CROSS_FIVE` — 5 cartes)
- **Disposition** : Croix centrée (`CROSS_5`) — `[3 Haut]` / `[1 Gauche] [5 Centre] [2 Droite]` / `[4 Bas]`.
- **Emplacements** :
  1. **Le Pour (Gauche)** (`RESOURCE_OR_ADVICE`) : atouts, appuis et énergie favorable.
  2. **Le Contre (Droite)** (`OBSTACLE_OR_CAUTION`) : freins, résistances ou oppositions.
  3. **Le Conseil / Le Juge (Haut)** (`CONTEXT_OR_PRESENT`) : axe directeur qui éclaire la tension entre le Pour et le Contre.
  4. **Le Résultat (Bas)** (`OUTCOME_OR_SYNTHESIS`) : issue probable si le conseil est intégré.
  5. **La Synthèse (Centre)** (`OUTCOME_OR_SYNTHESIS`) :
     - *Si Deck = 22 Majeurs* : **calculée automatiquement** par réduction théosophique des 4 premières lames (avec `Justice = 8`, `Force = 11`, `Mat = 22` ; si la somme $> 22$, somme des chiffres jusqu'à $\le 22$, ex. `44 -> 8`).
     - *Si Deck = 78 lames* : **piochée directement** en 5e position.

### 4. La Croix Celtique (`TAROT_CELTIC_CROSS` — 10 cartes)
- **Disposition** : Croix centrale (1-6, avec 2 croisée sur 1) + colonne verticale droite lue de bas en haut (7-10) (`CELTIC_CROSS_10`, adaptable en deux volets sur mobile portrait).
- **Emplacements** :
  1. **Situation présente** (`CONTEXT_OR_PRESENT`)
  2. **Défi / Ce qui croise** (`OBSTACLE_OR_CAUTION`)
  3. **Fondations / Racines** (`PAST_OR_ROOT`)
  4. **Passé récent** (`PAST_OR_ROOT`)
  5. **But conscient / Idéal** (`RESOURCE_OR_ADVICE`)
  6. **Futur proche** (`OUTCOME_OR_SYNTHESIS`)
  7. **Attitude intérieure** (`CONTEXT_OR_PRESENT`)
  8. **Environnement extérieur** (`CONTEXT_OR_PRESENT`)
  9. **Espoirs et craintes** (`OBSTACLE_OR_CAUTION`)
  10. **Résultat final** (`OUTCOME_OR_SYNTHESIS`)

### 5. La Roue Astrologique (`TAROT_ASTRO_WHEEL` — 12 cartes)
- **Disposition** : Cercle des 12 Maisons (numérotation anti-horaire sur Canvas ou grille 12 secteurs navigables).
- **Emplacements** : Maisons I (Identité) à XII (Vie intérieure), chacune étiquetée par son domaine de vie.

---

## 3. Algorithme Déterministe de Synthèse (`InterpretTarotReadingUseCase`)

1. **Analyse des Enseignes & Majeurs** :
   - Ratio **Arcanes Majeurs vs Mineurs** : si $\ge 60\%$ de Majeurs → *Enjeu profond / tournant de vie* ; si majorité de Mineurs → *Ancrage concret et quotidien*.
   - **Élément / Enseigne dominante** (`FEU/Bâtons`, `EAU/Coupes`, `AIR/Épées`, `TERRE/Deniers`) → détermine le climat général de l'action.
2. **Indice de Fluidité** :
   - Ratio entre lames droites constructives et lames renversées ou catalysantes (*Arcane XIII, Maison-Dieu, Pendu, 5/10 d'Épées*) → `FLOWING` / `BALANCED` / `CHALLENGING`.
3. **Synthèse Numérique (Lame Résultante / Occulte)** :
   - Pour tout tirage (ou uniquement sur les Majeurs tirés), calcul de la **Lame Résultante** par réduction théosophique ($1..22$) et détection si cette lame figure déjà dans le tirage (*résonance majeure*).
4. **Détection de Paires & Regroupements Archétypaux** :
   - Paires notables codifiées : `BATELEUR + MONDE` (*Maîtrise d'un cycle complet*), `PAPESSE + HERMITE` (*Sagesse intérieure profonde*), `JUSTICE + TEMPERANCE` (*Équilibre et conciliation*), `MAISON_DIEU + ETOILE` (*Révélation salvatrice et apaisement*), `LUNE + SOLEIL` (*Clarté après le doute*), `ROUE + CHARIOT` (*Accélération décisive*), `PENDU + ARCANE_XIII` (*Mutation incontournable*).
   - Répétitions de rangs dans les Mineurs (ex. 2+ As = *foisonnement de départs*, 2+ Figures = *forte dimension relationnelle/humaine*).
5. **Sortie Structurée en 3 Blocs** :
   - **Fil conducteur** (Enjeu Majeur/Mineur + Élément dominant + fluidité).
   - **Point clé / Lame Résultante & Synergie** (mise en exergue de la lame calculée ou de la paire la plus parlante).
   - **Conseil final** (issu du Conseil/Résultat ou de la Synthèse).
