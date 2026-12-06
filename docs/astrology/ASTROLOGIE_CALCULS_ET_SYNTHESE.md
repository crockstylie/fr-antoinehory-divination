# ASTROLOGIE_CALCULS_ET_SYNTHESE.md — Moteur Astronomique Hors-Ligne & Synthèse

> **Source de vérité technique et algorithmique** pour le calcul astronomique **100 % hors-ligne** et l'interprétation astrologique dans **Oraknium**.

---

## 1. Moteur Astronomique 100 % Hors-Ligne (Zéro Réseau, Zéro Licence GPL)

Pour respecter strictement [`POLITIQUE_DE_CONFIDENTIALITE.md`](../../POLITIQUE_DE_CONFIDENTIALITE.md) (zéro permission Internet) et éviter la licence AGPL/GPL de *Swiss Ephemeris*, Oraknium utilise une approche **autonome MIT / Apache 2.0 / Pur Kotlin** :

1. **Éphémérides Planétaires (`cosinekitty:astronomy` — MIT, ou port pur Kotlin VSOP87 + Jean Meeus)** :
   - Calcule les longitudes écliptiques géocentriques (Soleil, Lune, Mercure à Pluton) avec une précision $\le 1'$ d'arc sur plusieurs siècles, **sans fichier binaire externe de plusieurs Go** et sans appel réseau.
   - Détection des **planètes rétrogrades** par dérivée numérique de la longitude écliptique ($\Delta \lambda / \Delta t < 0$).
   - Calcul de la **Lune Noire Moyenne** (formule polynomiale de l'apogée lunaire), du **Nœud Lunaire Vrai/Moyen** (formules de Jean Meeus Ch. 47) et de l'approximation orbitale de **Chiron** (éléments képlériens + perturbations majeures pour 1900–2100).
2. **Temps Sidéral & Domification (`CalculateHousesUseCase` — Pur Kotlin)** :
   - Conversion Date/Heure locale + `ZoneId` $\rightarrow$ Jour Julien UT (`JD_UT`) et Temps Dynamique (`ΔT`).
   - Calcul de l'obliquité vraie de l'écliptique $\varepsilon$ et du Temps Sidéral Local (`LST` / `RAMC`).
   - Calcul exact de `MC`, `IC`, `ASC`, `DSC` et des 12 cuspides selon **Placidus** (résolution itérative par point fixe de l'arc semi-diurne, avec repli automatique vers **Porphyre** au-delà du cercle polaire $|\phi| \ge 66.5^\circ$), **Whole Sign**, **Equal** et **Porphyry**.

---

## 2. Les 4 Modes de Consultation Astrologique

1. **Thème Natal Complet (`NATAL_CHART`)** :
   - Roue du zodiaque interactive + Tableau des Positions (`Planète • Signe • Degré • Maison • Rétrograde`) + Matrice des Aspects + Interprétation détaillée *(Planète en Signe × Planète en Maison × Aspects majeurs)*.
2. **Ciel du Jour & Transits Personnels (`DAILY_TRANSITS`)** :
   - Carte bi-roue (Thème Natal à l'intérieur, Planètes du jour à l'extérieur), mise en avant des **transits exacts du jour** (orbe $< 2^\circ$) et **Phase Lunaire actuelle** + Signe de la Lune du jour.
3. **Synastrie / Comparaison de Deux Thèmes (`SYNASTRY`)** :
   - Superposition de deux profils enregistrés, calcul des **aspects inter-thèmes** et synthèse relationnelle (*Affinités émotionnelles, communication, dynamiques et défis*).
4. **Tirage Astral / Question Instantanée (Horary / Astro-Dice)** :
   - Intégration avec `EntropySeedGenerator` (`SHA-256`) pour tirer symboliquement **1 Planète × 1 Signe × 1 Maison** (dés astrologiques) pour une réponse rapide, ou dresser la **carte du moment présent**.

---

## 3. Algorithme Déterministe de Synthèse (`InterpretAstrologyChartUseCase`)

1. **Répartition Élémentaire & Modale** (pondérée : Luminaires & ASC = `3 pts`, Planètes personnelles = `2 pts`, Sociales = `1.5 pts`, Transpersonnelles = `1 pt`) :
   - Pourcentages **Feu / Terre / Air / Eau** et **Cardinal / Fixe / Mutable** (affichés en barres/radar Compose).
   - Détection d'**excès** ou de **manque** élémentaire ($< 10\%$ ou $> 45\%$).
2. **Signature du Thème (« Big Three »)** :
   - Synthèse croisée **Soleil + Lune + Ascendant** (ex. *Vitalité Feu, Sensibilité Eau, Approche Air*).
3. **Maître d'Ascendant & Planète Dominante** :
   - Identifie le maître du signe Ascendant (sa maison et ses aspects) et la planète la plus aspectée / angulaire.
4. **Détection de Configurations Majeures** :
   - **Grand Trigone** (3 planètes à $120^\circ$), **T-Carré** (2 en opposition + 1 au carré), **Stellium** ($\ge 3$ planètes dans un même signe ou maison), **Yod** (2 quinconces + 1 sextile).
5. **Sortie Structurée** :
   - *Portrait du Big Three* • *Équilibre Élémentaire & Dominante* • *Configurations & Aspects Clés* • *Axe d'évolution (Nœuds Lunaires & Chiron)*.
