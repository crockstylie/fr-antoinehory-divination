# CONCHYOMANCIE_TIRAGES_ET_SYNTHESE.md — Tirages & Synthèse de Conchyomancie

> **Source de vérité fonctionnelle et algorithmique** pour le module **Conchyomancie** d'**Oraknium** (`100 %` hors-ligne, Kotlin pur).

---

## 1. Les 4 Types de Tirages (`ConchyomancySpreadType`)

1. **Oracle *Obi* à 4 Cauris (`CONCHY_OBI_FOUR`)** :
   - Réponse rapide à une question directe (*Alafia, Etawa, Eyeife, Okana, Oyekun*).
   - Si le premier jet donne **Alafia (4/0)** ou **Etawa (3/1)**, l'UI propose le **2e lancer de confirmation** authentique pour valider ou nuancer l'issue !
2. **Tirage en Croix à 8 Cauris (`CONCHY_CROSS_EIGHT`)** :
   - Répartit 8 cauris sur les 4 axes (*Haut = Protection, Bas = Blocage/Ancrage, Gauche = Passé, Droite = Avenir*, 2 cauris par axe) + lecture globale du ratio Ouverts/Fermés (`0..8`).
3. **Tirage *Merindinlogun* à 16 Cauris (`CONCHY_ODU_SIXTEEN`)** :
   - Lance les 16 cauris sur la natte circulaire *Ate* (mode **Simple 1 jet** ou **Double 2 jets / 256 chemins**).
   - Identifie l'**Odu** (`0..16`), affiche la disposition spatiale réelle sur la natte (*Dedans vs Dehors* du cercle) et repère les amas *Iré* (chance) / *Osogbo* (vigilance).
4. **Coquillages Intuitifs (`CONCHY_SHELL_PICK` — 3 coquillages marins)** :
   - Pioche séquentielle de 3 coquillages symboliques (*Cauri [Abondance], Saint-Jacques [Voyage/Cap], Conque [Parole], Ormeau [Protection], Spirale [Évolution], Bivalve [Union]*) sur *Passé / Présent / Conseil*.

---

## 2. Algorithme de Synthèse (`InterpretConchyomancyUseCase`)

1. **Ratio & Polarité** : proportion de faces ouvertes vs fermées (tendance *Ouverte / Équilibrée / Réservée*).
2. **Lecture de l'Odu ou de la Figure Obi** : message central + confirmation éventuelle du 2e jet.
3. **Analyse Spatiale sur Natte** (pour le 16 cauris) :
   - Compare le ratio ouvert/fermé **à l'intérieur du cercle** (état personnel) vs **à l'extérieur** (contexte ambiant).
   - Détecte si $\ge 3$ cauris ouverts tombent groupés (*Cluster Iré*) ou $\ge 3$ fermés (*Cluster Osogbo*).
4. **Conseil Final** : action pratique recommandée + pastille `SHA-256 #XXXXXX` et sauvegarde dans `divination_readings` (`systemType = "CONCHYOMANCY"`).
