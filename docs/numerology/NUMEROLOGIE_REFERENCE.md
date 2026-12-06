# NUMEROLOGIE_REFERENCE.md — Référentiel Pythagoricien & Grille d'Inclusion

> **Source de vérité fonctionnelle et symbolique** pour le module **Numérologie** d'**Oraknium** (`100 %` hors-ligne, Kotlin pur).

---

## Histoire & Utilisation (Contenu Codex In-App)

- **Origines & Histoire** : Inspirée de la philosophie pythagoricienne du VIe siècle av. J.-C. (« tout est nombre ») et formalisée à l'époque moderne (L. Dow Balliett, Julia Seton), la numérologie attribue aux chiffres `1–9` et aux Maîtres Nombres (`11, 22, 33`) une symbolique qualitative issue de la date de naissance et des lettres du nom.
- **Utilisation dans Oraknium** : Renseignez ou sélectionnez un profil pour calculer vos nombres fondamentaux (*Chemin de vie, Expression, Intime, Réalisation*), votre **Grille d'Inclusion (1–9)** et vos **Cycles Personnels** (Année/Mois/Jour). Utilisez aussi la compatibilité à deux ou le calcul vibratoire d'un mot/projet.

---

## 1. Table Pythagoricienne & Normalisation

### Correspondance Lettres → Chiffres (`1..9`)
| Valeur | 1 | 2 | 3 | 4 | 5 | 6 | 7 | 8 | 9 |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| **Lettres** | A, J, S | B, K, T | C, L, U | D, M, V | E, N, W | F, O, X | G, P, Y | H, Q, Z | I, R |

- **Normalisation Unicode (`Normalizer.Form.NFD`)** : suppression des diacritiques (`é -> E`, `ç -> C`, `ñ -> N`, `ü -> U`, ligatures `æ -> AE`, `œ -> OE`), conservation des lettres `[A-Z]` uniquement.
- **Voyelles vs Consonnes** :
  - Voyelles standard : `A, E, I, O, U` (+ `Y` configurable selon la tradition française : voyelle par défaut lorsqu'elle joue un rôle vocalique, option toggle *"Y comme voyelle"*).
- **Réduction Théosophique & Maîtres Nombres** :
  - Addition itérative des chiffres jusqu'à obtenir `1..9`, en préservant **`11`, `22`, `33`** lorsqu'ils apparaissent (notation `11/2`, `22/4`, `33/6`), avec option *"Réduire aussi les maîtres nombres dans les cycles temporaires"*.

---

## 2. Les 9 Nombres Fondamentaux & 3 Maîtres Nombres (`NumerologyNumber`)

| Nombre | Archétype | Mots-clés | Forces | Défis / Vigilance |
| :---: | :--- | :--- | :--- | :--- |
| **1** | Le Pionnier | Initiative, Autonomie, Volonté | Leadership, originalité, courage d'entreprendre. | Individualisme, impatience, orgueil. |
| **2** | Le Diplomate | Union, Sensibilité, Équilibre | Écoute, médiation, coopération, intuition fine. | Hésitation, dépendance affective, susceptibilité. |
| **3** | Le Créateur | Expression, Joie, Parole | Créativité, sociabilité, optimisme communicatif. | Dispersion, superficialité, besoin de validation. |
| **4** | Le Bâtisseur | Structure, Travail, Stabilité | Fiabilité, méthode, persévérance, ancrage concret. | Rigidité, entêtement, peur du changement. |
| **5** | Le Voyageur | Liberté, Mouvement, Audace | Adaptabilité, curiosité, polyvalence, charisme. | Instabilité, impulsivité, fuite des contraintes. |
| **6** | Le Protecteur | Harmonie, Foyer, Responsabilité | Bienveillance, sens artistique, dévouement juste. | Perfectionnisme, sacrifice de soi, ingérence. |
| **7** | Le Chercheur | Sagesse, Analyse, Introspection | Esprit critique, profondeur, intuition analytique. | Isolement, scepticisme excessif, froideur apparente. |
| **8** | Le Maître Matériel | Puissance, Réalisation, Justice | Ambition constructive, gestion, équilibre matériel. | Lutte de pouvoir, excès de contrôle, matérialisme. |
| **9** | L'Humaniste | Altruisme, Accomplissement, Vision | Générosité, ouverture universelle, empathie, bilan. | Idéalisme déçu, attachement au passé, dispersion. |
| **11/2** | Le Visionnaire | Intuition, Inspiration, Éveil | Magnétisme créateur, perception fulgurante, guidance. | Tension nerveuse, doute de soi, hypersensibilité. |
| **22/4** | Le Grand Bâtisseur | Vision Concrète, Envergure | Capacité à matérialiser de grands projets collectifs. | Pression intérieure, surmenage, peur de l'échec. |
| **33/6** | Le Guide Bienveillant | Compassion, Transmission, Soin | Amour universel, enseignement, rayonnement apaisant. | Épuisement émotionnel, oubli de ses propres limites. |

---

## 3. Les 9 Maisons de la Grille d'Inclusion

La **Grille d'Inclusion** compte la fréquence des chiffres `1` à `9` dans l'identité complète (prénoms + nom de naissance) :
- **0 occurrence (Maison vide / Leçon karmique)** : domaine à développer consciemment au cours de la vie.
- **1–2 occurrences** : énergie équilibrée.
- **3+ occurrences (Excès)** : force dominante pouvant tendre vers l'impulsivité si elle n'est pas canalisée.
- **Nombres Karmiques spéciaux détectés avant réduction** : `13/4`, `14/5`, `16/7`, `19/1`.

---

## 4. Spécifications Visuelles (`NumerologyMandalaCanvas` & `InclusionGridCard`)

- **Grille d'Inclusion `3×3` interactive** (`1..9` disposés en carré sacré Lo Shu ou matrice 1-9) avec code couleur par intensité (vide = contour cyan pointillé, équilibré = or, excès = ambre lumineux) et tap sur chaque case pour afficher sa signification.
- **Arbre / Diagramme des Nombres Clés** : médaillons dorés connectés (*Chemin de vie* au centre, *Expression*, *Intime*, *Réalisation*, *Année personnelle*).
- **Icône Menu** : `ic_numerology_menu.xml` (ennéagramme / géométrie sacrée à 9 sommets avec chiffre doré stylisé).
