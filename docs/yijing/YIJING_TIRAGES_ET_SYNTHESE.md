# YIJING_TIRAGES_ET_SYNTHESE.md — Méthodes de Tirage & Synthèse du Yi Jing

> **Source de vérité fonctionnelle et algorithmique** pour la consultation du **Yi Jing** dans **Oraknium** (`100 %` hors-ligne, Kotlin pur).

---

## 1. Parcours Utilisateur & Modes de Tirage

1. **Configuration (`MethodSelection`)** :
   - Choix de la méthode de génération des 6 traits :
     - **Méthode des 3 Pièces** *(Rapide, probabilités symétriques)* :
       - `6` (Vieux Yin mutant) : $1/8$ (`12,5 %`)
       - `7` (Jeune Yang stable) : $3/8$ (`37,5 %`)
       - `8` (Jeune Yin stable) : $3/8$ (`37,5 %`)
       - `9` (Vieux Yang mutant) : $1/8$ (`12,5 %`)
     - **Méthode des Baguettes d'Achillée (`49` tiges)** *(Traditionnelle, probabilités asymétriques fidèles à l'historique)* :
       - `6` (Vieux Yin mutant) : $1/16$ (`6,25 %`)
       - `7` (Jeune Yang stable) : $5/16$ (`31,25 %`)
       - `8` (Jeune Yin stable) : $7/16$ (`43,75 %`)
       - `9` (Vieux Yang mutant) : $3/16$ (`18,75 %`)
   - Option *"Mode complet (6 traits étape par étape)"* vs *"Tirage éclair"* (tirage séquentiel automatisé avec pause visuelle par trait).
2. **Construction Trait par Trait (`LineCasting` — Traits 1 à 6, de bas en haut)** :
   - À chaque action (`TAP` sur l'arène ou `SHAKE` du téléphone), `EntropySeedGenerator` génère 1 trait (`6, 7, 8 ou 9`) selon la loi de probabilité exacte de la méthode choisie :
     - En mode **3 Pièces** : animation de 3 sapèques retournées (`Pile = 2`, `Face = 3`, somme = `6..9`).
     - En mode **Achillée** : animation stylisée de 3 divisions de faisceau (`49` tiges divisées mod 4).
   - Le trait se dessine immédiatement de bas en haut dans le Canvas de l'hexagramme (`1/6` $\rightarrow$ `6/6`), en identifiant en direct le trigramme inférieur à `3/6` puis l'hexagramme complet à `6/6`.
3. **Consultation & Analyse (`ReadingReveal`)** :
   - Affichage côte à côte de l'**Hexagramme de Situation** (initial) et, s'il y a au moins un trait mutant, de l'**Hexagramme de Perspective** (mutation).
   - Onglet/accordéon optionnel **"Figures Cachées"** affichant l'**Hexagramme Nucléaire** (traits `2-3-4` et `3-4-5`) et l'**Hexagramme Opposé** (inversion complète Yin ↔ Yang).
   - Pastille interactive `SHA-256 #XXXXXX` (`EntropyTraceDialog`) + sauvegarde dans `divination_readings` (`systemType = "YIJING"`).

---

## 2. Règles Traditionnelles de Lecture des Traits Mutants (`InterpretYiJingReadingUseCase`)

Le nombre de traits mutants ($m \in [0..6]$) détermine l'axe de lecture selon la règle classique :
- **$m = 0$ (Aucun trait mutant)** : Situation stable. Lire le Jugement et la Grande Image de l'hexagramme initial.
- **$m = 1$** : Le message central se concentre sur **ce trait mutant unique** + le contexte de l'hexagramme initial et la tendance de l'hexagramme de perspective.
- **$m = 2$** : Lire les deux traits mutants, en accordant le poids principal au **trait supérieur** (ou au plus haut en dynamique).
- **$m = 3$** : Équilibre entre situation et évolution : lire le Jugement initial ET le Jugement de l'hexagramme de perspective (le 2e trait mutant sert de pivot).
- **$m = 4$** : La transformation domine ; focus sur les **2 traits stables** de l'hexagramme de perspective (en particulier le plus bas).
- **$m = 5$** : Mutation quasi totale ; focus sur l'**unique trait stable** dans l'hexagramme de perspective.
- **$m = 6$** : Basculement complet :
  - Si `Qian` (6 `9`) ou `Kun` (6 `6`) → lire la règle spéciale des *Dragons sans tête* / *Persévérance éternelle*.
  - Sinon → lire principalement le Jugement de l'**Hexagramme de Perspective**.

---

## 3. Algorithme Déterministe de Synthèse (`InterpretYiJingReadingUseCase`)

En Kotlin pur (0 dépendance réseau), la synthèse croise :
1. **Dynamique Intérieur / Extérieur** : dialogue entre le **trigramme inférieur** (attitude intérieure) et le **trigramme supérieur** (climat extérieur) de l'hexagramme initial.
2. **Indice de Mutation (`0` à `6` traits mutants)** :
   - `0-1` : *Situation ancrée / évolution ciblée*
   - `2-3` : *Transition active / bascule équilibrée*
   - `4-6` : *Transformation majeure / changement de cycle*
3. **Moteur Caché (Nucléaire)** : indique en une phrase la motivation ou le ressort sous-jacent révélé par l'hexagramme nucléaire (`traits 2-3-4` / `3-4-5`).
4. **Sortie Structurée en 3 Blocs** :
   - **Climat actuel** (Hexagramme initial + dialogue Trigramme inférieur / supérieur).
   - **Point de bascule** (Règle exacte selon le nombre de traits mutants + Hexagramme nucléaire).
   - **Perspective & Conseil** (Hexagramme de mutation ou conseil d'équilibre Yin/Yang).
