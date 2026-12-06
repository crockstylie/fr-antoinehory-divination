# ASTRAGALOMANCIE_REFERENCE.md — Référentiel Historique des Osselets Antiques

> **Source de vérité fonctionnelle et symbolique** pour le module **Astragalomancie** (oracles gréco-romains à osselets) d'**Oraknium**.

---

## Histoire & Utilisation (Contenu Codex In-App)

- **Origines & Histoire** : Dans la Grèce et la Rome antiques, les *astragaloi* (os du tarse de mouton à 4 faces stables : `1, 3, 4, 6`) étaient jetés dans des sanctuaires publics — comme l'oracle d'Héraclès à Boura (Pausanias) ou les piliers gravés d'Asie Mineure — pour obtenir une sentence attribuée à une divinité.
- **Utilisation dans Oraknium** : Choisissez entre l'**Oracle de Boura (4 osselets, 35 combinaisons)**, les **Oracles d'Asie Mineure (5 osselets, 56 combinaisons)** ou l'**Oracle Alphabétique (24 lettres grecques)**. La physique réaliste (`10/40/40/10 %`) reflète fidèlement la rareté des faces `1` et `6` ; le jet désigne la combinaison et son degré d'augure.

---

## 1. L'Osselet (*Astragalos*) & ses Probabilités Réalistes

Un astragale réel (os du tarse de mouton/chèvre) ne possède que **4 faces stables** (les deux extrémités arrondies empêchent l'arrêt). Les valeurs **2 et 5 n'existent pas**.

| Face | Valeur | Nom Grec | Nom Latin | Forme | Probabilité Réaliste (Historique) | Probabilité Équiprobable (Option) |
| :--- | :---: | :--- | :--- | :--- | :---: | :---: |
| Étroit plat | **1** | *Chios / Kyôn* (Chien) | *Planum* | Plane étroite | **10 %** (`0.10`) | `25 %` |
| Large creux | **3** | *Hyptios* | *Supinum* | Concave large | **40 %** (`0.40`) | `25 %` |
| Large bombé | **4** | *Pranes* | *Pronum* | Convexe large | **40 %** (`0.40`) | `25 %` |
| Étroit sinueux | **6** | *Koos* | *Tortuosum* | Sinueuse étroite | **10 %** (`0.10`) | `25 %` |

*(Les faces opposées somment à 7 : `1 ↔ 6`, `3 ↔ 4`. L'option "Physique réaliste des osselets (10/40/40/10)" est activée par défaut pour l'authenticité historique, avec bascule possible vers "Équiprobable 25 %").*

---

## 2. Les Systèmes Oraculaires Supportés

### A. L'Oracle d'Héraclès à Boura (4 Osselets — 35 Combinaisons)
Chaque jet de 4 astragales (trié par valeurs croissantes) produit l'une des **35 combinaisons uniques** possibles :
- **Coup d'Aphrodite / Vénus (`1 - 3 - 4 - 6`, somme `14`)** : toutes faces différentes — *Augure suprême d'harmonie, grâce et réussite*.
- **Coup de Zeus / Royal (`6 - 6 - 6 - 6`, somme `24`)** : *Souveraineté, autorité, accomplissement rare*.
- **Coup d'Héraclès (`4 - 4 - 6 - 6`, somme `20`)** : *Force victorieuse après l'épreuve*.
- **Coup du Chien / *Kyôn* (`1 - 1 - 1 - 1`, somme `4`)** : *Mise en garde absolue, renoncer ou différer l'action*.
- Chaque des **35 combinaisons** reçoit un **Nom traditionnel / Divinité tutélaire**, un **Degré d'augure** (`Très Favorable`, `Favorable`, `Neutre / Nuancé`, `Prudence`, `Défavorable`), une **Sentence oraculaire** et un **Conseil pratique**.

### B. Les Oracles Publics d'Asie Mineure (5 Osselets — 56 Combinaisons)
Inspirés des piliers gravés de Pisidie, Pamphylie et Lycie (Termessos, Kibyra, Sagalassos) :
- Lancer de **5 astragales** (somme de **5 à 30**), donnant exactement **56 combinaisons uniques** (partitions avec répétition $\binom{5+4-1}{5} = 56$).
- Chaque combinaison porte :
  1. **Patronage divin** (Zeus, Athéna, Hermès, Apollon, Tyché, Arès, Artémis, Aphrodite, Cronos, Poséidon…).
  2. **Sentence en style antique** (courte sentence rythmée).
  3. **Domaines conseillés** : *Voyage & Déplacements*, *Commerce & Projets*, *Justice & Décisions*.

### C. L'Oracle Alphabétique (24 Lettres Grecques)
- Option complémentaire inspirée des inscriptions à **24 vers acrostiches** (Alpha $\alpha$ à Oméga $\omega$) reliée à la somme/indexation des osselets.

---

## 3. Spécifications des Assets (`ic_astragal_face_1/3/4/6.xml` & Canvas)

- **4 VectorDrawables distincts** (`64×64`) représentant fidèlement les 4 vues anatomiques stylisées de l'osselet en ivoire/or (`#F5E6C4` / `#FFC947`) avec gravure du chiffre grec/valeur (`I`, `III`, `IIII`, `VI`).
- **Plateau d'oracle antique (`AstragalTableCanvas`)** : surface de marbre violet sombre gravée d'un cercle d'offrande et d'un rebond physique animé des 4 ou 5 osselets.
