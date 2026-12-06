# CHARM_CASTING_REFERENCE.md — Référentiel des Charmes / Breloques (Magpie Oracle)

> **Source de vérité fonctionnelle et symbolique** pour le module **Charm Casting** d'**Oraknium** (`100 %` hors-ligne, Kotlin pur).

---

## Histoire & Utilisation (Contenu Codex In-App)

- **Origines & Histoire** : Héritier des bourses de curiosités populaires (*osteomancy*, *bone throwing* et breloques porte-bonheur européennes), le *Charm Casting* (ou *Magpie Oracle*) transforme de petits objets du quotidien — clé, ancre, flèche, anneau — en langage symbolique projeté dans l'espace.
- **Utilisation dans Oraknium** : Choisissez votre tapis (*Cercles de soi, Ligne du temps, Quadrants de vie* ou *Roue zodiacale*) puis secouez ou touchez pour lancer la poignée de charmes. Repérez la proximité avec l'**Anneau Significateur**, les breloques face cachée, les chevauchements et la direction des charmes orientés (*Flèche, Oiseau, Clé*).

---

## 1. Principe du Charm Casting

Le **Charm Casting** (ou *Magpie Oracle*) consiste à lancer une poignée de breloques symboliques (ou à en tirer un nombre précis) sur un **tapis à zones** et à interpréter :
1. **La symbolique de chaque breloque**,
2. **La zone du tapis** où elle atterrit (ou hors tapis),
3. **Son état** (Face visible / Face cachée ou renversée = bloqué/latent),
4. **Sa direction** (pour les charmes directionnels comme la Flèche, la Clé, l'Oiseau — pointant vers une autre breloque ou une zone),
5. **Les regroupements (*clusters*) et superpositions** (la breloque du dessus domine ou protège celle du dessous).

---

## 2. Catalogue Équilibré des 26 Charmes (`CharmSymbol`)

Chaque set inclut des symboles constructifs, introspectifs et des « charmes de défi » pour des lectures réalistes et nuancées :

| # | ID | Breloque | Catégorie | Directionnel | Face Visible (Signification) | Face Cachée / Ombre |
| :---: | :--- | :--- | :--- | :---: | :--- | :--- |
| 1 | `SIGNIFIER_RING` | Anneau Significateur | Pivot (`isSignifier`) | Non | Représente le consultant ; les charmes les plus proches sont les plus urgents. | Besoin de recentrage sur soi avant d'agir. |
| 2 | `KEY` | Clé | Opportunité | Oui | Solution trouvée, accès débloqué, secret révélé, nouvelle porte. | Porte encore close, recherche du bon outil ou impatience. |
| 3 | `ANCHOR` | Ancre | Stabilité | Non | Sécurité, enracinement, persévérance, loyauté durable. | Immobilisme, peur de lever l'ancre ou attachement lourd. |
| 4 | `HEART` | Cœur | Relation | Non | Amour, affection sincère, réconciliation, passion créative. | Vulnérabilité affective, fermeture du cœur ou attente déçue. |
| 5 | `STAR` | Étoile | Guidance | Non | Espoir, inspiration, vœu protégé, cap lumineux. | Doute sur sa direction, perte passagère de confiance. |
| 6 | `MOON` | Croissant de Lune | Intuition | Oui | Rêves, cycle émotionnel, sensibilité intuitive, gestation. | Illusion, anxiété nocturne, intuition brouillée. |
| 7 | `SUN` | Soleil | Réussite | Non | Clarté totale, vitalité, joie partagée, succès rayonnant. | Rayonnement freiné par l'orgueil ou fatigue. |
| 8 | `ARROW` | Flèche | Direction | **Oui** | Élan net, objectif ciblé, décision rapide (pointe vers la cible). | Dispersion, tir précipité ou changement de cible nécessaire. |
| 9 | `OWL` | Hibou | Sagesse | Non | Discernement, voir dans l'obscurité, conseil avisé, étude. | Secret caché, méfiance excessive ou rumination. |
| 10 | `BUTTERFLY` | Papillon | Mutation | Non | Transformation heureuse, légèreté, nouveau chapitre. | Transition instable, peur de sortir de sa chrysalide. |
| 11 | `FEATHER` | Plume | Spiritualité | Oui | Message subtil, apaisement, protection douce, vérité légère. | Manque d'ancrage, fuite dans l'imaginaire. |
| 12 | `COIN` | Pièce d'Or | Abondance | Non | Prospérité, gain concret, valeur reconnue, choix équitable. | Dépense imprudente, blocage financier ou doute sur sa valeur. |
| 13 | `TREE` | Arbre de Vie | Racines | Non | Croissance organique, famille, santé solide, héritage. | Poids des racines, croissance ralentie. |
| 14 | `BIRD` | Oiseau | Nouvelles | **Oui** | Message imminent, voyage, liberté d'esprit, échange joyeux. | Rumeur, nouvelle retardée ou agitation mentale. |
| 15 | `BEAR` | Ours | Force | Non | Courage protecteur, leadership calme, défense de son territoire. | Entêtement, colère contenue ou repli hivernal. |
| 16 | `BEE` | Abeille | Travail | Non | Effort récompensé, coopération fertile, organisation efficace. | Surmenage, travail ingrat ou dispersion. |
| 17 | `CAT` | Chat | Indépendance | Non | Liberté, flair instinctif, autonomie sereine, mystère. | Détachement excessif, solitude subie ou caprice. |
| 18 | `TURTLE` | Tortue | Patience | Oui | Progrès lent mais sûr, protection de soi, longévité. | Retard frustrant, repli dans sa carapace. |
| 19 | `ACORN` | Gland | Potentiel | Non | Graine d'un grand projet, patience fertile, promesse d'avenir. | Potentiel encore dormant, besoin de passer à l'action. |
| 20 | `WISHBONE` | Bréchet (Vœu) | Chance | Non | Souhait exaucé, choix chanceux, synchronicité heureuse. | Vœu irréaliste ou attente passive sans effort. |
| 21 | `PHOENIX` | Phénix | Renaissance | Non | Rebond spectaculaire après une épreuve, force renouvelée. | Épuisement avant la mue, refus de laisser partir l'ancien. |
| 22 | `FISH` | Poisson | Flux | Oui | Fluidité matérielle et émotionnelle, fertilité, abondance. | Glissement hors de contrôle, confusion. |
| 23 | `SCISSORS` | Ciseaux *(Défi)* | Coupure | **Oui** | Trancher net ce qui ne convient plus, libération décisive. | Rupture brutale, conflit ou décision coupante mal dosée. |
| 24 | `BROKEN_CHAIN` | Chaîne Brisée *(Défi)* | Rupture / Libération | Non | Fin d'une contrainte ou d'un lien toxique, émancipation. | Fragilité d'un lien, manque de cohésion à réparer. |
| 25 | `THORN` | Épine *(Défi)* | Vigilance | Non | Limite nécessaire, mise en garde contre un piège discret. | Irritation, blessure d'orgueil ou obstacle piquant. |
| 26 | `HOURGLASS` | Sablier *(Défi)* | Temps | Non | Le timing est déterminant : urgence ou attente comptée. | Sensation de manque de temps, retard ou urgence mal gérée. |

---

## 3. Spécifications des Assets (`ic_charm_*.xml` & `CharmCastingMatCanvas`)

- **26 VectorDrawables** (`64×64`, style médaillon doré/argenté gravé `#FFC947` / `#5CE1E6` avec silhouette nette et lisible même à `36 dp` sur le tapis).
- **Face cachée (`isFaceDown`)** : rendu inversé/assombri avec halo mystique en pointillés indiquant une énergie *latente ou voilée*.
- **Tapis interactifs (`CharmMatType`)** : 4 tapis vectoriels haute précision rendus via `Canvas` (`drawWithCache`) avec zoom/pan ou tap sur chaque breloque pour inspecter son rôle exact.
