# ASTRAGALOMANCIE_TIRAGES_ET_SYNTHESE.md — Tirages & Synthèse d'Astragalomancie

> **Source de vérité fonctionnelle et algorithmique** pour le module **Astragalomancie** d'**Oraknium** (`100 %` hors-ligne, Kotlin pur).

---

## 1. Parcours Utilisateur

1. **Choix du Sanctuaire (`SpreadSelection`)** :
   - **Oracle de Boura (`BOURA_4` — 4 osselets, 35 combinaisons)** : réponse ciblée à une question, nom mythologique du coup et conseil direct.
   - **Pilier d'Asie Mineure (`ASIA_MINOR_5` — 5 osselets, 56 oracles)** : consultation approfondie avec divinité tutélaire et orientation par domaine (*Voyage, Affaires, Action*).
   - **Oracle Alphabétique (`ALPHABET_24`)** : sentence brève acrostiche (Alpha $\rightarrow$ Oméga).
   - Toggle **"Physique réaliste des osselets (10 / 40 / 40 / 10 %)"** vs **"Équiprobable"**.
2. **Lancer (`Tap` ou `Shake`)** :
   - Capture d'entropie matérielle + `SHA-256` (`EntropySeedGenerator`).
   - Animation de jet et rebond des 4 ou 5 osselets sur le plateau de marbre gravé.
   - Tri canonique croissant du tuple (ex. `[1, 3, 4, 6]`) pour lookup déterministe O(1) dans la table des 35 ou 56 combinaisons.

---

## 2. Algorithme de Synthèse (`InterpretAstragalomancyUseCase`)

1. **Identification Exacte** : recherche du tuple trié dans `BOURA_35_TABLE` ou `ASIA_MINOR_56_TABLE`.
2. **Analyse Structurelle du Jet** :
   - Détection de **figure pure** : *Carré/Quinte* (tous identiques), *Diversité maximale* (toutes faces représentées), *Paire double*, *Prédominance Chios (1)* ou *Koos (6)*.
   - **Score d'Augure** calculé à partir du profil de la combinaison (`AUSPICIOUS`, `FAVORABLE`, `BALANCED`, `CAUTION`, `UNFAVORABLE`).
3. **Synthèse en 3 Blocs** :
   - **Nom du coup & Divinité tutélaire** + badge d'augure.
   - **Sentence oraculaire** traduite et localisée dans les 5 langues.
   - **Conseil d'action** (*Agir maintenant*, *Attendre un signe*, *Sécuriser le voyage/accord*, *Différer*).
