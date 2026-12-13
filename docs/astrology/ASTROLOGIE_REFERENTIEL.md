# ASTROLOGIE_REFERENTIEL.md — Référentiel Complet d'Astrologie Occidentale

> **Source de vérité fonctionnelle et symbolique** pour le module **Astrologie Complète** d'**Oraknium** (100 % hors-ligne, éphémérides autonomes embarquées).

---

## Histoire & Utilisation (Contenu Codex In-App)

- **Origines & Histoire** : Issue des observations babyloniennes puis structurée à l'époque hellénistique (Ptolémée) et médiévale, l'astrologie occidentale relie la position des astres sur le zodiaque tropical à la carte du ciel natale (Signes, Planètes, Maisons et Aspects angulaires).
- **Utilisation dans Oraknium** : Enregistrez un profil local (date, heure et ville via l'index hors-ligne) pour générer votre **Thème Natal** complet (`Placidus / Whole Sign / Equal`), suivre les **Transits du jour**, comparer deux profils en **Synastrie** ou lancer les **Dés Astrologiques** (Planète + Signe + Maison). Tout est calculé à 100 % sur l'appareil.

---

## 1. Données d'Entrée & Profils Sauvegardés

Pour dresser un thème astral précis **sans aucune requête réseau** :
- **Date de naissance** (jour, mois, année — support `1900..2100+`, saisie via sélecteur à rouleaux crantés avec saut par décennies — `Lot R3.1`).
- **Heure de naissance exacte** (option *"Heure inconnue"* prise en charge : calcule les planètes à midi UT et masque Ascendant/Maisons ; saisie via rouleaux crantés `Heure | Minute` — `Lot R3.1`).
- **Lieu de naissance** : gazetteer compressé GZIP embarqué 100 % hors-ligne (`assets/cities_offline.bin`, cible `Lot R3.2` : ~35 000–45 000 villes mondiales issues de GeoNames `CC-BY 4.0`, `< 1 Mo`) fournissant `région/département`, `population`, `latitude`, `longitude` et identifiant de fuseau horaire IANA (`ZoneId` Android natif pour conversion automatique heure locale $\rightarrow$ Temps Universel UT avec gestion historique de l'heure d'été !), plus dialogue de recherche dédié plein-hauteur, confirmation explicite du lieu validé, saisie manuelle `lat/lon` et sélecteur `ZoneId` recherchable (zéro permission `INTERNET`, `ADR-031`).
- **Table Room dédiée ou JSON** : sauvegarde de plusieurs **Profils Astraux** (Soi, Proches) pour consulter son thème natal, ses transits quotidiens et des synastries en 1 tap.

---

## 2. Les Corps Célestes & Points Calculés (`CelestialBody`)

### 10 Astres Principaux
| ID | Nom | Type | Rétrogradation | Fonction Astrologique |
| :--- | :--- | :--- | :---: | :--- |
| `SUN` | Soleil (☉) | Luminaire | Non | Identité centrale, volonté, vitalité, direction de vie |
| `MOON` | Lune (☽) | Luminaire | Non | Émotions, besoins affectifs, réflexes, mémoire, foyer |
| `MERCURY` | Mercure (☿) | Personnelle | Oui (`R`) | Intellect, communication, logique, apprentissages |
| `VENUS` | Vénus (♀) | Personnelle | Oui (`R`) | Amour, valeurs, esthétique, plaisir, harmonie |
| `MARS` | Mars (♂) | Personnelle | Oui (`R`) | Action, désir, affirmation, courage, combativité |
| `JUPITER` | Jupiter (♃) | Sociale | Oui (`R`) | Expansion, sens, chance, philosophie, transmission |
| `SATURN` | Saturne (♄) | Sociale | Oui (`R`) | Structure, limites, responsabilité, temps long |
| `URANUS` | Uranus (♅) | Transpersonnelle | Oui (`R`) | Liberté, innovation, rupture, originalité |
| `NEPTUNE` | Neptune (♆) | Transpersonnelle | Oui (`R`) | Rêve, spiritualité, compassion, imaginaire |
| `PLUTO` | Pluton (♇) | Transpersonnelle | Oui (`R`) | Transformation profonde, crise, régénération, pouvoir |

### Points Mathématiques & Secondaires (Optionnels / Mode Expert)
- **Ascendant (`ASC`)** & **Milieu du Ciel (`MC`)** (plus `DSC`, `IC`).
- **Nœud Nord (`NORTH_NODE`)** & **Nœud Sud (`SOUTH_NODE`)** (Vrai ou Moyen) — axe karmique d'évolution.
- **Chiron (`CHIRON` ⚷)** — blessure et don de guérison.
- **Lilith / Lune Noire (`LILITH` ⚸)** — apogée lunaire, part d'ombre et affranchissement.

---

## 3. Les 12 Signes, 12 Maisons & Domification

- **12 Signes du Zodiaque Tropical (`30°` chacun)** : Bélier (`Feu/Cardinal`), Taureau (`Terre/Fixe`), Gémeaux (`Air/Mutable`), Cancer (`Eau/Cardinal`), Lion (`Feu/Fixe`), Vierge (`Terre/Mutable`), Balance (`Air/Cardinal`), Scorpion (`Eau/Fixe`), Sagittaire (`Feu/Mutable`), Capricorne (`Terre/Cardinal`), Verseau (`Air/Fixe`), Poissons (`Eau/Mutable`).
- **Systèmes de Domification (`HouseSystem`)** :
  - **Placidus** *(défaut moderne)* avec repli propre au-delà des cercles polaires ($|\phi| \ge 66.5^\circ$).
  - **Signes Entiers (*Whole Sign*)** *(traditionnel hellénistique, zéro interception)*.
  - **Maisons Égales (*Equal*)** & **Porphyre**.
- **Les 12 Maisons** : I (Identité), II (Ressources), III (Communication), IV (Foyer/Racines), V (Créativité/Amours), VI (Quotidien/Santé), VII (Partenariats/Couple), VIII (Transformations/Partages), IX (Horizon/Philosophie), X (Vocation/Carrière), XI (Collectif/Projets), XII (Vie intérieure/Inconscient).

---

## 4. Les Aspects & Orbes (`AstroAspect`)

- **Aspects Majeurs** :
  - `CONJUNCTION` ($0^\circ$, orbe $8^\circ$) — Fusion, intensification (neutre/puissant)
  - `SEXTILE` ($60^\circ$, orbe $5^\circ$) — Opportunité, synergie (harmonique)
  - `SQUARE` ($90^\circ$, orbe $7^\circ$) — Friction constructive, défi (tendu)
  - `TRINE` ($120^\circ$, orbe $7^\circ$) — Fluidité, talent naturel (harmonique)
  - `OPPOSITION` ($180^\circ$, orbe $8^\circ$) — Polarité, miroir, équilibre (tendu)
- **Aspects Mineurs** *(activables en mode Expert, orbe serrée $1^\circ\text{–}2^\circ$, $3^\circ$ pour Quinconce)* :
  - `SEMI_SEXTILE` ($30^\circ$), `SEMI_SQUARE` ($45^\circ$), `QUINTILE` ($72^\circ$, créativité), `SESQUI_SQUARE` ($135^\circ$), `BIQUINTILE` ($144^\circ$), `QUINCUNX` ($150^\circ$, ajustement).
- Indication systématique **Applicatif / Séparatif** et **Exactitude** (en degrés/minutes).

---

## 5. Spécifications Visuelles (`NatalChartWheelCanvas`)

- **Roue Zodiacale Interactive (`360°`) en Compose Canvas (`drawWithCache`)** :
  - Anneau externe coloré par les **4 Éléments** (Feu or/corail, Terre émeraude, Air cyan, Eau améthyste/bleu) avec les 12 glyphes vectoriels.
  - Anneau intermédiaire des **12 Maisons** avec cuspides numérotées et axes `ASC–DSC` / `MC–IC` mis en relief.
  - Placement des **10+ glyphes planétaires** avec algorithme anti-collision angulaire (décalage radial/angulaire propre si conjonction serrée) + indicateur `R` si rétrograde.
  - **Cordes d'aspects au centre** : traits colorés (cyan/émeraude pour harmoniques, ambre/corail pour tendus, doré pour conjonctions), cliquables/filtrables par planète.
- **26+ VectorDrawables** : `ic_astro_sign_*.xml` (12) + `ic_astro_planet_*.xml` (14) + `ic_astro_menu.xml`.
