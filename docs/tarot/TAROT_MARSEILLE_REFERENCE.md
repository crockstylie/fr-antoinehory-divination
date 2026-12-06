# TAROT_MARSEILLE_REFERENCE.md — Référentiel Complet du Tarot de Marseille (78 Lames)

> **Source de vérité fonctionnelle et symbolique** pour le module Tarot de Marseille d'**Oraknium**.
> Ce référentiel s'appuie sur la tradition historique du **Tarot de Marseille** (type Nicolas Conver / Paul Marteau) et respecte strictement le socle modulaire `OracleSymbol` de `domain/divination/`.

---

## Histoire & Utilisation (Contenu Codex In-App)

- **Origines & Histoire** : Né en Italie du Nord au XVe siècle (*tarocchi* de cour) puis codifié en France dès le XVIIe siècle par les maîtres cartiers de Lyon et Marseille (Jean Noblet, Nicolas Conver), le Tarot de Marseille compte 78 lames : 22 Arcanes Majeurs allégoriques et 56 Arcanes Mineurs répartis en quatre enseignes médiévales (*Bâtons, Coupes, Épées, Deniers*).
- **Utilisation dans Oraknium** : Choisissez entre les 22 Arcanes Majeurs seuls (idéal pour les questions de fond) ou le jeu complet de 78 lames, puis sélectionnez un tirage (*Lame du Jour, 3 Lames, Croix de Marseille à 5 lames, Croix Celtique, Roue Astrologique*). Touchez ou secouez pour tirer, explorez chaque carte et la synthèse théosophique.

---

## 1. Structure & Spécificités du Tarot de Marseille

- **Nombre total de lames** : **78 cartes**, divisées en deux ensembles :
  - **22 Arcanes Majeurs** (*Atouts* + *Le Mat*), numérotés en chiffres romains (avec les graphies marseillaises historiques `IIII` pour IV, `VIIII` pour IX, `XIIII` pour XIV, `XVIIII` pour XIX).
  - **56 Arcanes Mineurs** répartis en **4 Enseignes** (*Bâtons*, *Coupes*, *Épées*, *Deniers*) de **14 lames** chacune (`As` à `10` + `Valet`, `Cavalier`, `Reine`, `Roi`).
- **Spécificités marseillaises obligatoires** (à ne pas confondre avec le Rider-Waite-Smith) :
  - **VIII = La Justice** et **XI = La Force** (positions traditionnelles françaises).
  - **XIII = L'Arcane sans nom** (historiquement non titré sur la carte, intitulé `ARCANE_XIII` dans l'enum et affiché *"L'Arcane sans nom"*).
  - **Le Mat** ne porte **aucun numéro** (`order = 0` ou `22` selon le mode de tri ; valeur **22** lors du calcul théosophique de la lame de synthèse).
- **Orientation (Endroit vs Renversée)** :
  - Les **78 lames sont toutes asymétriques** (`canBeReversed = true` pour chaque `TarotCard`).
  - L'utilisateur peut activer/désactiver l'option *"Autoriser les cartes renversées"* avant le tirage (comme pour les runes) et choisir le jeu complet (**78 lames**) ou uniquement les **22 Arcanes Majeurs** (mode classique recommandé pour les tirages synthétiques).

---

## 2. Spécifications des Assets Vectoriels (`ic_tarot_*.xml` & Rendu Canvas)

Pour concilier légèreté d'APK (R8 + VectorDrawable) et esthétique **Mystic Arcana** (or `#FFC947`, cyan `#5CE1E6`, améthyste `#251146`, émeraude `#4CD994`) :

- **Format de carte** : Ratio classique **1 : 1.75** (`120×210 dp` en plateau, `64×112` viewport interne pour les icônes ou `160×280` pour le rendu détaillé).
- **Dos de carte (`ic_tarot_card_back.xml`)** : Motif géométrique gravé *Mystic Arcana* (cadre double doré, rosace centrale à 8 pointes, croissants lunaires aux angles).
- **22 Arcanes Majeurs (`ic_tarot_maj_00_mat.xml` … `ic_tarot_maj_21_monde.xml`)** :
  - Cartouche supérieur avec chiffre romain (`I`..`XXI`, vide pour *Le Mat*), médaillon central illustré en **VectorDrawable stylisé gravure sur bois / trait d'or** (ex. balance & glaive pour Justice VIII, étoile & verseau pour XVII, soleil rayonnant pour XVIIII), cartouche inférieur pour le titre localisé rendu en Compose.
- **56 Arcanes Mineurs (`TarotMinorCardCanvas`)** :
  - Plutôt que 56 XML redondants, un composant **`TarotMinorCardCanvas`** mis en cache (`Modifier.drawWithCache`) compose dynamiquement les **4 emblèmes vectoriels** (`ic_tarot_suit_baton.xml`, `ic_tarot_suit_coupe.xml`, `ic_tarot_suit_epee.xml`, `ic_tarot_suit_denier.xml`) selon des dispositions géométriques traditionnelles marseillaises (symétries florales/entrelacs pour 2 à 10, et 4 icônes de couronne/figure `Valet`, `Cavalier`, `Reine`, `Roi` pour les Honneurs).

---

## 3. Les 22 Arcanes Majeurs (`TarotMajorArcana`)

| # | ID Enum | Titre | Élément / Polarité | Mots-clés | À l'endroit | Renversée |
| :---: | :--- | :--- | :--- | :--- | :--- | :--- |
| **I** | `LE_BATELEUR` | Le Bateleur | Air / Constructive | Initiative, Potentiel, Habileté | Nouveau départ, talents disponibles, créativité concrète, audace d'entreprendre. | Dispersion, hésitation, doute de soi, ruse ou manque de préparation. |
| **II** | `LA_PAPESSE` | La Papesse | Eau / Introspection | Intuition, Sagesse, Secret | Écoute intérieure, gestation silencieuse, connaissance approfondie, patience. | Intuition ignorée, secret pesant, fermeture émotionnelle, repli excessif. |
| **III** | `LIMPERATRICE` | L'Impératrice | Terre-Air / Constructive | Créativité, Fécondité, Parole | Éclosion d'idées, expression fluide, abondance intellectuelle ou matérielle. | Blocage créatif, nervosité, superficialité, difficulté à concrétiser. |
| **IIII** | `LEMPEREUR` | L'Empereur | Terre / Structure | Stabilité, Autorité, Cadre | Solidité, maîtrise matérielle, organisation fiable, protection structurée. | Rigidité, contrôle excessif, abus d'autorité ou manque d'ancrage. |
| **V** | `LE_PAPE` | Le Pape | Air / Guidance | Transmission, Éthique, Conseil | Sagesse partagée, médiation bienveillante, alliance loyale, enseignement. | Dogmatisme, passivité, conseil inadapté, rupture avec les règles. |
| **VI** | `LAMOUREUX` | L'Amoureux | Air / Choix | Décision, Union, Cœur | Choix assumé avec le cœur, harmonie relationnelle, engagement sincère. | Indécision prolongée, tiraillement, conflit de valeurs, fuite d'engagement. |
| **VII** | `LE_CHARIOT` | Le Chariot | Feu / Dynamique | Élan, Victoire, Maîtrise | Progression rapide, triomphe par la volonté, maîtrise des forces opposées. | Dispersion, précipitation, blocage sur la route, perte de cap. |
| **VIII** | `LA_JUSTICE` | La Justice | Air / Équilibre | Équité, Vérité, Rigueur | Décision juste, contrat clair, responsabilité assumée, justesse morale. | Déséquilibre, jugement sévère, injustice subie, refus de trancher. |
| **VIIII** | `LHERMITE` | L'Hermite | Terre / Introspection | Recul, Prudence, Lumière | Recherche de vérité, maturation sage, progression lente mais sûre. | Isolement subi, entêtement, fuite dans le passé, refus de conseil. |
| **X** | `LA_ROUE_DE_FORTUNE` | La Roue de Fortune | Feu / Cycle | Tournant, Chance, Mouvement | Opportunité nouvelle, déblocage cyclique, changement favorable à saisir. | Résistance au changement, stagnation, impression de tourner en rond. |
| **XI** | `LA_FORCE` | La Force | Feu / Maîtrise | Courage, Douceur, Énergie | Puissance tranquille, maîtrise des pulsions, endurance et confiance. | Colère, fatigue, perte de sang-froid, doute face à l'effort. |
| **XII** | `LE_PENDU` | Le Pendu | Eau / Pause | Lâcher-prise, Regard neuf, Attente | Pause fertile, changement de perspective salutaire, don désintéressé. | Blocage stérile, sacrifice inutile, refus d'accepter la réalité. |
| **XIII** | `ARCANE_XIII` | L'Arcane sans nom | Terre-Eau / Transition | Transformation, Libération, Renouveau | Fin d'un cycle dépassé, épuration radicale ouvrant un espace neuf. | Peur du changement, attachement au passé, transition douloureuse. |
| **XIIII** | `TEMPERANCE` | Tempérance | Air-Eau / Harmonie | Modération, Guérison, Fluidité | Conciliation, apaisement, communication fluide, équilibre retrouvé. | Impatience, excès, instabilité émotionnelle, dialogue brouillé. |
| **XV** | `LE_DIABLE` | Le Diable | Feu-Terre / Ambivalente | Passion, Magnétisme, Attachement | Énergie vitale intense, ambition, désir créateur ou lien passionnel fort. | Emprise, dépendance, tentation aveuglante ou libération d'une chaîne. |
| **XVI** | `LA_MAISON_DIEU` | La Maison-Dieu | Feu / Catalyseur | Révélation, Rupture, Éveil | Choc libérateur qui brise l'illusion, vérité soudaine, reconstruction saine. | Crise contenue, peur de l'effondrement, secousse intérieure retardée. |
| **XVII** | `LETOILE` | L'Étoile | Air-Eau / Très favorable | Espoir, Inspiration, Grâce | Apaisement profond, authenticité, protection douce, voie éclairée. | Découragement passager, perte de foi, sensibilité à fleur de peau. |
| **XVIII** | `LA_LUNE` | La Lune | Eau / Mystère | Inconscient, Rêves, Sensibilité | Intuition puissante, créativité onirique, exploration des profondeurs. | Confusion, illusions, anxiété nocturne ou voile qui commence à se lever. |
| **XVIIII** | `LE_SOLEIL` | Le Soleil | Feu / Très favorable | Joie, Clarté, Réussite | Rayonnement, bonheur partagé, succès limpide, vitalité et franchise. | Succès atténué ou retardé, orgueil, recherche excessive de validation. |
| **XX** | `LE_JUGEMENT` | Le Jugement | Air-Feu / Éveil | Renaissance, Appel, Bilan | Prise de conscience décisive, nouvelle libératrice, vocation révélée. | Doute de soi, culpabilité, hésitation à répondre à l'appel du renouveau. |
| **XXI** | `LE_MONDE` | Le Monde | Terre-Air / Très favorable | Accomplissement, Plénitude, Ouverture | Couronnement d'un cycle, réussite globale, harmonie avec son environnement. | Inachèvement, obstacle de dernière ligne droite, peur de s'ouvrir. |
| *(—)* | `LE_MAT` | Le Mat | Air-Feu / Mouvement | Liberté, Audace, Voyage | Élan spontané vers l'inconnu, confiance instinctive, affranchissement. | Errance sans but, imprudence, fuite des responsabilités. |

---

## 4. Les 56 Arcanes Mineurs (`TarotSuit` × `TarotRank`)

Pour préserver une lisibilité maximale et une modélisation Kotlin concise, chaque mineur croise une **Enseigne** et un **Rang** :

### Les 4 Enseignes (`TarotSuit`)
1. **`BATONS` (Feu)** — Volonté, action, entreprise, énergie créatrice, carrière, désir d'avancer.
2. **`COUPES` (Eau)** — Émotions, amour, intuition, liens affectifs, accueil, rêve.
3. **`EPEES` (Air)** — Pensée, parole, vérité, décision tranchante, analyse, défis intellectuels.
4. **`DENIERS` (Terre)** — Matière, finances, travail concret, corps, sécurité, récolte tangible.

### Les 10 Nombres (`AS`..`DIX`) + 4 Figures (`VALET`, `CAVALIER`, `REINE`, `ROI`)
| Rang | Valeur | Essence à l'endroit | Nuance renversée |
| :--- | :---: | :--- | :--- |
| **As** | 1 | Impulsion pure, don ou opportunité naissante dans l'élément. | Retard de démarrage, occasion manquée, énergie contenue. |
| **Deux** | 2 | Dualité, partenariat, choix ou gestation silencieuse. | Indécision, déséquilibre dans l'échange, friction latente. |
| **Trois** | 3 | Première expansion, collaboration, élan créatif. | Dispersion, effort mal coordonné, attente de résultat. |
| **Quatre** | 4 | Stabilité, cadre concret, repos ou consolidation. | Enlisement, rigidité, peur de sortir de sa zone de confort. |
| **Cinq** | 5 | Défi dynamique, adaptation nécessaire, remise en question. | Conflit stérile, découragement ou résistance au changement. |
| **Six** | 6 | Harmonisation, passage, beauté, soutien reçu ou donné. | Désaccord passager, déséquilibre entre donner et recevoir. |
| **Sept** | 7 | Maîtrise en action, persévérance, affirmation de soi. | Doute, dispersion des efforts, sentiment d'être dépassé. |
| **Huit** | 8 | Rigueur, précision, perfectionnement, mouvement rapide. | Blocage perfectionniste, impatience ou surcharge. |
| **Neuf** | 9 | Maturation, aboutissement proche, bilan intérieur. | Solitude pesante, lassitude juste avant l'arrivée. |
| **Dix** | 10 | Plénitude du cycle, accomplissement total (ou saturation). | Fin difficile, surcharge à alléger, transition inachevée. |
| **Valet** | 11 | Apprenti, message, curiosité, projet à l'état de germe. | Immaturité, nouvelle retardée, manque de méthode. |
| **Cavalier** | 12 | Mouvement actif, quête, initiative, déplacement rapide. | Impulsivité, agitation sans cap ou immobilisme soudain. |
| **Reine** | 13 | Maîtrise réceptive, écoute, gestion bienveillante de l'élément. | Susceptibilité, contrôle émotionnel ou repli protecteur. |
| **Roi** | 14 | Maîtrise accomplie, autorité juste, concrétisation souveraine. | Autoritarisme, rigidité ou perte de maîtrise dans ce domaine. |
