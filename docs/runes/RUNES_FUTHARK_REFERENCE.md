# RUNES_FUTHARK_REFERENCE.md — Référentiel Complet des 24 Runes de l'Ancien Futhark

> **Source de vérité fonctionnelle et symbolique** pour le module de divination runique d'**Oraknium**.
> Ce document combine la nomenclature et les mots-clés du visuel de référence utilisateur, les principes de lecture du guide [Garaulion](https://garaulion.fr/comment-utiliser-les-runes-viking-divinatoires/) et la tradition de l'**Ancien Futhark** (*Elder Futhark*).

---

## Histoire & Utilisation (Contenu Codex In-App)

- **Origines & Histoire** : L'Ancien Futhark (*Elder Futhark*, env. IIe–VIIIe siècles) est le plus ancien alphabet runique germanique et scandinave, composé de 24 signes regroupés en trois familles (*Ættir*). Gravées sur bois, pierre ou os, les runes servaient à la fois à l'écriture, aux inscriptions rituelles et au tirage divinatoire (*hlaut*, décrit dès Tacite au Ier siècle).
- **Utilisation dans Oraknium** : Formulez une question ouverte, choisissez un tirage (`1, 3, 5` ou `7` runes) et activez ou non les runes renversées (*Merkstave*). Secouez l'appareil ou touchez l'arène pour puiser vos runes sans remise, puis consultez chaque pierre et la synthèse par *Ættir* et fluidité.

---

## 1. Principes Généraux de l'Ancien Futhark

- **Nombre de runes historiques** : **24 runes**, réparties en **3 familles (*Ættir*) de 8 runes** chacune :
  1. **Ætt de Freyr (1–8)** : monde matériel, ressources, vitalité, création, lien social.
  2. **Ætt d'Heimdall / Hagal (9–16)** : épreuves, cycles naturels, transformation, destin, protection.
  3. **Ætt de Týr (17–24)** : justice, accomplissement humain, intuition, éveil, héritage.
- **Note sur la 25e rune (Rune blanche / Wyrd)** : utilisée dans certaines pratiques modernes, elle n'appartient pas à l'Ancien Futhark historique ni au jeu de 24 runes du visuel de référence. Elle est **exclue du jeu de base** (pourra être envisagée plus tard comme option facultative dans les paramètres du tirage).
- **Orientation (Endroit vs Renversée / *Merkstave*)** :
  - **À l'endroit (Upright)** : l'énergie de la rune s'exprime de façon directe, fluide et constructive.
  - **Renversée (*Merkstave*)** : l'énergie est freinée, intériorisée, retardée ou appelle une vigilance particulière (aspect d'ombre).
  - **9 runes symétriques (non inversables)** : rotation à 180° visuellement identique : **Gebo (7), Hagalaz (9), Nauthiz (10), Isa (11), Jera (12), Eihwaz (13), Sowilo (16), Ingwaz (22), Dagaz (23)**. Dans l'application, `canBeReversed = false` garantit qu'elles apparaissent toujours à l'endroit.
  - **15 runes inversables** : **Fehu (1), Uruz (2), Thurisaz (3), Ansuz (4), Raidho (5), Kenaz (6), Wunjo (8), Perthro (14), Algiz (15), Tiwaz (17), Berkano (18), Ehwaz (19), Mannaz (20), Laguz (21), Othala (24)**.
- **Harmonisation des graphies (visuel vs norme académique)** :
  - `URUS` sur le visuel = **Uruz** (code interne `URUZ`, label affiché `Uruz` / variante `Urus` mentionnée).
  - `LAGUS` sur le visuel = **Laguz** (code interne `LAGUZ`, label affiché `Laguz` / variante `Lagus` mentionnée).
  - `INGUZ` sur le visuel = **Ingwaz / Inguz** (code interne `INGWAZ`, label courant `Inguz` / `Ingwaz`).

---

## 2. Spécifications des Assets Vectoriels XML (`ic_rune_*.xml`)

Pour rester homogène avec `res/drawable/ic_*.xml` et le thème **Mystic Arcana** :
- **Format** : Android VectorDrawable (`<vector>`), `android:width="64dp"`, `android:height="64dp"`, `android:viewportWidth="64"`, `android:viewportHeight="64"`.
- **Style du trait** : reproduire la géométrie épurée du visuel de référence — traits épais uniformes (`android:strokeWidth="5"`, `android:strokeLineCap="round"`, `android:strokeLineJoin="round"`, `android:fillColor="@android:color/transparent"`), sans remplissage fermé.
- **Couleur** : utiliser une teinte neutre `#FFFFFFFF` afin de pouvoir teinter dynamiquement chaque rune en Compose (`OrakniumGold #FFC947` à l'endroit, `OrakniumCyan #5CE1E6` ou améthyste/ambre en mode renversé avec `Modifier.graphicsLayer { rotationZ = 180f }`).
- **Nommage des fichiers** : `ic_rune_01_fehu.xml` à `ic_rune_24_othala.xml` + `ic_rune_stone_back.xml` (dos de pierre runique pour la pioche).

---

## 3. Référentiel Détaillé des 24 Runes

### Premier Ætt — Ætt de Freyr (Monde matériel, forces créatrices & lien)

#### 1. FEHU (ᚠ)
- **Code / Son** : `FEHU` • Son `F` • **Sens littéral** : Bétail, richesse mobile
- **Inversible** : Oui (`canBeReversed = true`) • **Élément / Polarité** : Feu / Constructive
- **Mots-clés visuel** : `RÉUSSITE` • `PROSPÉRITÉ` • `OBJECTIF`
- **Mots-clés étendus** : Ressources, abondance, circulation, récompense méritée, nouveau départ matériel
- **À l'endroit** :
  - *Général* : Période favorable aux gains concrets et à l'aboutissement d'efforts engagés. Fehu invite à reconnaître les ressources déjà disponibles (temps, compétences, finances) et à les faire circuler intelligemment plutôt que de les figer.
  - *Relations* : Chaleur, générosité partagée, investissement mutuel gratifiant.
  - *Travail & Projets* : Récompense financière, signature avantageuse, objectif atteint grâce à la persévérance.
  - *Conseil* : Valorisez ce que vous possédez déjà et partagez vos avancées pour entretenir l'abondance.
- **Renversée (*Merkstave*)** :
  - *Général* : Risque de perte, de blocage matériel, d'épuisement des ressources ou d'attachement excessif à la possession.
  - *Vigilance* : Dépenses impulsives, frustration face à un retard de récompense, peur du manque.
  - *Conseil* : Sécurisez vos acquis, reportez les engagements financiers risqués et réévaluez vos priorités.
- **Géométrie XML** : Tige verticale centrale-gauche + deux branches obliques montantes vers la droite (branche supérieure partant du haut/milieu, branche inférieure partant du milieu).

#### 2. URUZ / URUS (ᚢ)
- **Code / Son** : `URUZ` • Son `U` • **Sens littéral** : Aurochs (bovidé sauvage)
- **Inversible** : Oui (`canBeReversed = true`) • **Élément / Polarité** : Terre / Dynamique
- **Mots-clés visuel** : `REFUGE` • `AMOUR` • `PROTECTION`
- **Mots-clés étendus** : Force brute, vitalité, santé, courage, endurance, potentiel indompté
- **À l'endroit** :
  - *Général* : Énergie vitale puissante, résilience physique et morale. Uruz offre un ancrage solide qui protège ce qui compte et donne le courage de franchir un cap exigeant.
  - *Relations* : Attachement protecteur, passion authentique, besoin d'un foyer ou d'un lien sûr.
  - *Travail & Projets* : Capacité à soutenir un effort intense, détermination, prise d'initiative courageuse.
  - *Conseil* : Appuyez-vous sur votre vitalité et osez mobiliser pleinement votre potentiel.
- **Renversée (*Merkstave*)** :
  - *Général* : Fatigue, baisse d'élan, manque de confiance ou résistance face à une transformation nécessaire.
  - *Vigilance* : S'entêter par orgueil ou laisser la peur freiner votre énergie.
  - *Conseil* : Prenez le temps de récupérer physiquement et réalignez vos forces avant d'agir.
- **Géométrie XML** : Montant vertical gauche, puis segment oblique descendant vers le haut-droit jusqu'à la colonne droite verticale qui redescend.

#### 3. THURISAZ (ᚦ)
- **Code / Son** : `THURISAZ` • Son `TH` • **Sens littéral** : Géant, épine
- **Inversible** : Oui (`canBeReversed = true`) • **Élément / Polarité** : Feu / Catalyseur (ambivalente)
- **Mots-clés visuel** : `FORCE` • `CHANGEMENT` • `FERTILITÉ`
- **Mots-clés étendus** : Protection active, défense, limite claire, catalyseur, vigilance, percée décisive
- **À l'endroit** :
  - *Général* : Force instinctive de défense et de transformation. Comme l'épine protège la plante, Thurisaz invite à poser des limites saines, à observer la situation avant de frapper ou de décider, et à canaliser une énergie puissante vers un changement fécond.
  - *Relations* : Besoin de clarté et de respect des frontières personnelles ; attraction intense.
  - *Travail & Projets* : Moment charnière exigeant lucidité stratégique, capacité à écarter un obstacle.
  - *Conseil* : Ne réagissez pas dans la précipitation ; utilisez votre force avec discernement.
- **Renversée (*Merkstave*)** :
  - *Général* : Impulsivité, conflit évitable, vulnérabilité ou refus d'entendre un avertissement.
  - *Vigilance* : Décision prise sous le coup de la colère ou entêtement contre-productif.
  - *Conseil* : Temporisez, prenez du recul émotionnel et évitez l'affrontement frontal.
- **Géométrie XML** : Tige verticale gauche complète + triangle pointant à droite centré à mi-hauteur.

#### 4. ANSUZ (ᚨ)
- **Code / Son** : `ANSUZ` • Son `A` • **Sens littéral** : Dieu (Odin), souffle divin, parole
- **Inversible** : Oui (`canBeReversed = true`) • **Élément / Polarité** : Air / Constructive
- **Mots-clés visuel** : `PUISSANCE` • `HARMONIE` • `SAGESSE`
- **Mots-clés étendus** : Communication, message, inspiration, écoute, enseignement, conseil avisé
- **À l'endroit** :
  - *Général* : Clarté d'esprit, parole juste et inspiration féconde. Ansuz annonce souvent un échange décisif, une prise de conscience, un mentorat ou une nouvelle qui éclaire la situation.
  - *Relations* : Dialogue sincère, compréhension mutuelle, harmonie par les mots.
  - *Travail & Projets* : Négociation réussie, apprentissage rapide, idée brillante, prise de parole influente.
  - *Conseil* : Écoutez attentivement les signes et les conseils autour de vous, et exprimez votre pensée avec justesse.
- **Renversée (*Merkstave*)** :
  - *Général* : Malentendu, silence pesant, désinformation, doute sur les intentions d'un interlocuteur ou refus d'écouter.
  - *Vigilance* : Paroles ambiguës, promesses vides, confusion mentale.
  - *Conseil* : Vérifiez les faits avant de croire ou de vous engager, et clarifiez vos propos.
- **Géométrie XML** : Tige verticale gauche + deux branches parallèles obliques descendantes vers la droite (partant du sommet et du tiers supérieur).

#### 5. RAIDHO (ᚱ)
- **Code / Son** : `RAIDHO` • Son `R` • **Sens littéral** : Chevauchée, char, voyage
- **Inversible** : Oui (`canBeReversed = true`) • **Élément / Polarité** : Air / Dynamique
- **Mots-clés visuel** : `PROGRÈS` • `NOUVEAUTÉ` • `CHANGEMENT`
- **Mots-clés étendus** : Chemin, déplacement, mouvement juste, rythme, progression, alignement
- **À l'endroit** :
  - *Général* : Mouvement fluide et progression dans la bonne direction. Peut annoncer un voyage physique, un déménagement, ou une évolution personnelle et professionnelle structurée.
  - *Relations* : Avancer ensemble au même rythme, nouveau chapitre partagé.
  - *Travail & Projets* : Déplacement professionnel, déblocage d'un dossier, stratégie qui porte ses fruits.
  - *Conseil* : Mettez-vous en mouvement avec méthode ; le timing est aligné avec votre trajectoire.
- **Renversée (*Merkstave*)** :
  - *Général* : Retard, contretemps de trajet ou de planning, sensation de tourner en rond ou mauvaise orientation.
  - *Vigilance* : Précipitation vers une voie inadaptée, blocage logistique.
  - *Conseil* : Ralentissez pour vérifier votre cap plutôt que d'accélérer dans le brouillard.
- **Géométrie XML** : Tige verticale gauche + boucle angulaire supérieure droite (comme un R majuscule) + jambe oblique descendante vers la droite.

#### 6. KENAZ (ᚲ)
- **Code / Son** : `KENAZ` • Son `K` • **Sens littéral** : Torche, flamme maîtrisée
- **Inversible** : Oui (`canBeReversed = true`) • **Élément / Polarité** : Feu / Constructive
- **Mots-clés visuel** : `SAVOIR` • `CRÉATIVITÉ` • `UNION`
- **Mots-clés étendus** : Lumière, révélation, savoir-faire, inspiration artistique, passion lucide
- **À l'endroit** :
  - *Général* : Illumination intérieure qui dissipe le doute. Kenaz représente la connaissance pratique, la créativité, la chaleur humaine et la capacité à comprendre ce qui restait obscur.
  - *Relations* : Complicité lumineuse, attirance sincère, ouverture du cœur.
  - *Travail & Projets* : Étincelle créative, maîtrise technique, solution trouvée à un problème complexe.
  - *Conseil* : Éclairez la situation par l'observation et exprimez votre créativité sans retenue.
- **Renversée (*Merkstave*)** :
  - *Général* : Panne d'inspiration, zone d'ombre, fin d'un cycle ou refus de voir une vérité évidente.
  - *Vigilance* : Découragement créatif, illusion, refroidissement émotionnel.
  - *Conseil* : Acceptez cette phase de repos pour laisser renaître une nouvelle flamme.
- **Géométrie XML** : Chevron ouvert vers la droite (`<` aux branches nettes et arrondies).

#### 7. GEBO (ᚷ)
- **Code / Son** : `GEBO` • Son `G` • **Sens littéral** : Don, présent
- **Inversible** : Non (`canBeReversed = false` — symétrique) • **Élément / Polarité** : Air / Constructive
- **Mots-clés visuel** : `RELATION` • `GÉNÉROSITÉ` • `LIENS`
- **Mots-clés étendus** : Échange, réciprocité, partenariat, contrat, équilibre, gratitude
- **À l'endroit** :
  - *Général* : Symbole d'alliance équilibrée entre donner et recevoir. Gebo souligne l'importance des accords justes, de la générosité désintéressée et des collaborations harmonieuses.
  - *Relations* : Engagement mutuel, amour réciproque, réconciliation ou amitié précieuse.
  - *Travail & Projets* : Partenariat gagnant-gagnant, contrat équitable, entraide décisive.
  - *Conseil* : Veillez à la réciprocité dans vos échanges — donnez sans vous oublier, recevez avec gratitude.
- **Renversée** : *Non inversable.* En position d'obstacle ou entourée de runes de friction, Gebo questionne un déséquilibre entre ce qui est donné et ce qui est reçu.
- **Géométrie XML** : Croix diagonale symétrique (`X`).

#### 8. WUNJO (ᚹ)
- **Code / Son** : `WUNJO` • Son `W` • **Sens littéral** : Joie, bannière du clan
- **Inversible** : Oui (`canBeReversed = true`) • **Élément / Polarité** : Terre / Air / Constructive
- **Mots-clés visuel** : `JOIE` • `HARMONIE` • `PLAISIR`
- **Mots-clés étendus** : Satisfaction, bien-être, reconnaissance, appartenance, paix intérieure
- **À l'endroit** :
  - *Général* : Épanouissement, sérénité retrouvée et satisfaction méritée. Wunjo invite à célébrer ce qui fonctionne déjà et à savourer l'harmonie avec votre entourage.
  - *Relations* : Tendresse, complicité joyeuse, sentiment d'être à sa place.
  - *Travail & Projets* : Reconnaissance du travail accompli, ambiance fluide, succès collectif.
  - *Conseil* : Accueillez la joie simple du moment présent et partagez-la.
- **Renversée (*Merkstave*)** :
  - *Général* : Tristesse passagère, déception, sentiment de décalage ou difficulté à apprécier vos acquis.
  - *Vigilance* : Insatisfaction chronique, isolement émotionnel, tensions de groupe.
  - *Conseil* : Identifiez ce qui pèse sur votre moral et ne confondez pas un nuage passager avec une impasse.
- **Géométrie XML** : Tige verticale gauche + triangle supérieur droit fermé (comme un P anguleux).

---

### Deuxième Ætt — Ætt d'Heimdall / Hagal (Épreuves, cycles & destin)

#### 9. HAGALAZ (ᚺ)
- **Code / Son** : `HAGALAZ` • Son `H` • **Sens littéral** : Grêle
- **Inversible** : Non (`canBeReversed = false` — symétrique) • **Élément / Polarité** : Eau / Glace / Transformation (ambivalente)
- **Mots-clés visuel** : `CYCLE` • `ÉVOLUTION` • `MÛRIR`
- **Mots-clés étendus** : Bouleversement soudain, imprévu, crise salutaire, rupture d'équilibre, purification
- **À l'endroit** :
  - *Général* : Comme une averse de grêle qui fond ensuite pour nourrir la terre, Hagalaz signale une perturbation extérieure imprévue qui bouscule les plans établis, mais nettoie le terrain pour une évolution nécessaire.
  - *Relations* : Mise à l'épreuve révélatrice, vérité qui éclate pour assainir un lien.
  - *Travail & Projets* : Changement brutal de contexte exigeant souplesse et adaptation rapide.
  - *Conseil* : Ne luttez pas contre l'orage ; laissez passer la secousse et observez ce qu'elle libère.
- **Renversée** : *Non inversable.*
- **Géométrie XML** : Deux montants verticaux reliés par une barre diagonale descendante de gauche à droite (`H` à barre oblique).

#### 10. NAUTHIZ (ᚾ)
- **Code / Son** : `NAUTHIZ` • Son `N` • **Sens littéral** : Besoin, contrainte
- **Inversible** : Non (`canBeReversed = false` — symétrique à 180°) • **Élément / Polarité** : Feu / Friction & Endurance
- **Mots-clés visuel** : `ÉPREUVE` • `PLÉNITUDE` • `NÉCESSITÉ`
- **Mots-clés étendus** : Patience, discipline, résistance, tri entre besoin réel et désir, dépassement
- **À l'endroit** :
  - *Général* : Nauthiz confronte à une contrainte ou un manque pour forger la maîtrise de soi. Elle invite à distinguer l'essentiel du superflu et à avancer avec patience et sobriété.
  - *Relations* : Besoin de patience, attentes à réajuster, fidélité dans la durée.
  - *Travail & Projets* : Période exigeante demandant rigueur et persévérance avant l'ouverture.
  - *Conseil* : Acceptez la contrainte temporaire comme un creuset : c'est en maîtrisant l'effort que vous gagnez en plénitude.
- **Renversée** : *Non inversable.* (En position d'obstacle, signale l'épuisement ou l'auto-privation excessive.)
- **Géométrie XML** : Tige verticale centrale croisée en son milieu par une barre oblique descendante de gauche à droite.

#### 11. ISA (ᛁ)
- **Code / Son** : `ISA` • Son `I` • **Sens littéral** : Glace
- **Inversible** : Non (`canBeReversed = false` — symétrique) • **Élément / Polarité** : Eau / Glace / Pause
- **Mots-clés visuel** : `EXPRESSION` • `REPLI` • `AFFIRMATION`
- **Mots-clés étendus** : Immobilité, attente, concentration, introspection, suspension temporelle
- **À l'endroit** :
  - *Général* : Temps d'arrêt nécessaire. Comme l'eau gelée, la situation est momentanément figée : forcer le passage serait vain. Isa invite au calme intérieur, à la clarté froide et à la consolidation de son axe personnel avant le dégel.
  - *Relations* : Distance temporaire, besoin d'espace pour réfléchir sereinement.
  - *Travail & Projets* : Gel ou attente d'une réponse ; période propice à l'analyse et à la préparation silencieuse.
  - *Conseil* : N'agissez pas dans la précipitation ; observez, recentrez-vous et laissez mûrir.
- **Renversée** : *Non inversable.*
- **Géométrie XML** : Simple barre verticale centrale (`|`).

#### 12. JERA (ᛃ)
- **Code / Son** : `JERA` • Son `J / Y` • **Sens littéral** : Année, moisson
- **Inversible** : Non (`canBeReversed = false` — symétrique) • **Élément / Polarité** : Terre / Constructive
- **Mots-clés visuel** : `ABONDANCE` • `HARMONIE` • `RÉCOMPENSE`
- **Mots-clés étendus** : Cycle naturel, récolte, maturation, justice du temps, patience récompensée
- **À l'endroit** :
  - *Général* : On récolte ce que l'on a semé. Jera garantit que les efforts constants portent leurs fruits au moment juste. Elle rappelle le respect des cycles naturels : rien ne se bouscule sans dommage, mais le résultat vient sûrement.
  - *Relations* : Relation qui mûrit dans la durée, apaisement, engagement durable.
  - *Travail & Projets* : Aboutissement d'un projet au long cours, récolte financière ou reconnaissance.
  - *Conseil* : Ayez confiance dans le rythme du temps et poursuivez vos efforts avec régularité.
- **Renversée** : *Non inversable.*
- **Géométrie XML** : Deux chevrons opposés et décalés verticalement sans se toucher (chevron gauche ouvrant à gauche `<` en haut/milieu, chevron droit ouvrant à droite `>` légèrement plus bas, ou inversement selon le tracé — sur le visuel utilisateur : chevron haut-gauche `<` et chevron bas-droit `>` imbriqués en diagonale).

#### 13. EIHWAZ (ᛇ)
- **Code / Son** : `EIHWAZ` • Son `EI` • **Sens littéral** : L'If (arbre sacré longévif)
- **Inversible** : Non (`canBeReversed = false` — symétrique) • **Élément / Polarité** : Terre / Air / Protection & Transition
- **Mots-clés visuel** : `SAVOIR` • `PROTECTION` • `TRANSITION`
- **Mots-clés étendus** : Endurance, axe vertical, transformation profonde, résilience, passage d'un état à un autre
- **À l'endroit** :
  - *Général* : L'if plonge ses racines profondément et résiste aux siècles. Eihwaz incarne la stabilité dans le changement, la protection invisible et la capacité à traverser une transition majeure sans perdre son alignement.
  - *Relations* : Lien profond et résilient capable de se transformer sans rompre.
  - *Travail & Projets* : Reconversion maîtrisée, stratégie de long terme, solidité face aux aléas.
  - *Conseil* : Restez fidèle à vos valeurs profondes pendant que la forme extérieure évolue.
- **Renversée** : *Non inversable.*
- **Géométrie XML** : Tige verticale centrale avec crochet descendant en haut à droite et crochet montant en bas à gauche.

#### 14. PERTHRO (ᛈ)
- **Code / Son** : `PERTHRO` • Son `P` • **Sens littéral** : Cornet à dés, coupe du destin
- **Inversible** : Oui (`canBeReversed = true`) • **Élément / Polarité** : Eau / Mystère (ambivalente)
- **Mots-clés visuel** : `INITIATION` • `CONTRÔLE` • `ALIGNEMENT`
- **Mots-clés étendus** : Destin, hasard fécond, secret révélé, synchronicité, part d'inconnu
- **À l'endroit** :
  - *Général* : Perthro touche à ce qui échappe au contrôle strict : synchronicités, révélations, heureuses coïncidences et compréhension des lois invisibles. Tout n'est pas encore dévoilé, mais l'alignement est favorable.
  - *Relations* : Rencontre inattendue, révélation sincère qui rapproche.
  - *Travail & Projets* : Opportunité imprévue, intuition juste dans une décision incertaine.
  - *Conseil* : Acceptez la part de mystère sans vouloir tout verrouiller ; restez ouvert aux synchronicités.
- **Renversée (*Merkstave*)** :
  - *Général* : Impression d'impasse, mauvaise surprise, secret mal gardé ou tentation de forcer le destin par le contrôle.
  - *Vigilance* : Désillusion, schémas répétitifs stériles, manque de transparence.
  - *Conseil* : Ne misez pas sur un coup de chance ; reprenez pied dans le concret et clarifiez les zones floues.
- **Géométrie XML** : Tige verticale gauche avec deux bras horizontaux-obliques vers la droite se terminant par de courts retours verticaux (forme de `[` aux extrémités repliées vers l'intérieur).

#### 15. ALGIZ (ᛉ)
- **Code / Son** : `ALGIZ` • Son `Z` • **Sens littéral** : Élan, laîche coupante, main tendue vers le ciel
- **Inversible** : Oui (`canBeReversed = true`) • **Élément / Polarité** : Air / Protection & Éveil
- **Mots-clés visuel** : `RÉSISTANCE` • `AUTO-DÉFENSE` • `PUISSANCE`
- **Mots-clés étendus** : Protection spirituelle, instinct sûr, sanctuaire, vigilance, guidance supérieure
- **À l'endroit** :
  - *Général* : Rune majeure de bouclier et de lucidité. Algiz indique que vous êtes protégé(e) si vous écoutez votre instinct et maintenez des limites claires face aux influences extérieures.
  - *Relations* : Respect mutuel, lien sain et sécurisant, loyauté.
  - *Travail & Projets* : Protection contre une erreur ou un conflit, bon flair stratégique.
  - *Conseil* : Faites confiance à votre intuition première et préservez votre espace intérieur.
- **Renversée (*Merkstave*)** :
  - *Général* : Baisse de vigilance, vulnérabilité, signaux d'alerte ignorés ou entourage drainant votre énergie.
  - *Vigilance* : Naïveté excessive, engagement sans filet, fatigue protectrice.
  - *Conseil* : Rétablissez vos limites et protégez votre énergie avant d'aider les autres.
- **Géométrie XML** : Tige verticale centrale s'ouvrant en Y à mi-hauteur avec un prolongement vertical au centre (fourche à 3 branches).

#### 16. SOWILO (ᛊ)
- **Code / Son** : `SOWILO` • Son `S` • **Sens littéral** : Soleil
- **Inversible** : Non (`canBeReversed = false` — symétrique) • **Élément / Polarité** : Feu / Très favorable
- **Mots-clés visuel** : `VICTOIRE` • `HONNEUR` • `SUCCÈS`
- **Mots-clés étendus** : Clarté totale, rayonnement, vitalité, triomphe, guérison, voie illuminée
- **À l'endroit** :
  - *Général* : Lumière solaire qui dissipe les doutes et confirme le succès. Sowilo apporte énergie, confiance, clarté de direction et accomplissement honorable.
  - *Relations* : Rayonnement chaleureux, franchise, bonheur partagé.
  - *Travail & Projets* : Réussite éclatante, reconnaissance publique, projet mené à la victoire.
  - *Conseil* : Avancez avec assurance et authenticité ; votre clarté entraîne les autres.
- **Renversée** : *Non inversable.*
- **Géométrie XML** : Éclair à 3 segments (diagonale haut-droit vers centre-gauche, barre horizontale/légèrement oblique vers centre-droit, diagonale vers bas-gauche — exactement comme le visuel utilisateur).

---

### Troisième Ætt — Ætt de Týr (Accomplissement, société humaine & héritage)

#### 17. TIWAZ (ᛏ)
- **Code / Son** : `TIWAZ` • Son `T` • **Sens littéral** : Le dieu Týr, l'étoile polaire / la lance
- **Inversible** : Oui (`canBeReversed = true`) • **Élément / Polarité** : Air / Constructive
- **Mots-clés visuel** : `JUSTICE` • `ÉQUILIBRE` • `VOLONTÉ`
- **Mots-clés étendus** : Honneur, courage moral, décision ferme, engagement, victoire juste, leadership
- **À l'endroit** :
  - *Général* : Droiture et force de caractère. Tiwaz appelle à défendre ce qui est juste avec constance, même si cela demande un effort ou un renoncement secondaire. Elle favorise les décisions nettes et les causes légitimes.
  - *Relations* : Loyauté sans faille, parole tenue, relation fondée sur le respect.
  - *Travail & Projets* : Leadership affirmé, réussite juridique ou administrative, décision stratégique courageuse.
  - *Conseil* : Agissez selon vos principes et assumez pleinement vos choix.
- **Renversée (*Merkstave*)** :
  - *Général* : Indécision, déséquilibre, sentiment d'injustice, combat mal choisi ou baisse de motivation.
  - *Vigilance* : Compromission avec ses valeurs, dispersion, conflit d'ego.
  - *Conseil* : Recalibrez votre boussole morale et ne sacrifiez pas l'essentiel pour un gain immédiat.
- **Géométrie XML** : Flèche verticale pointant vers le haut (`↑`).

#### 18. BERKANO (ᛒ)
- **Code / Son** : `BERKANO` • Son `B` • **Sens littéral** : Bouleau
- **Inversible** : Oui (`canBeReversed = true`) • **Élément / Polarité** : Terre / Constructive
- **Mots-clés visuel** : `RENAISSANCE` • `FOYER` • `VIE`
- **Mots-clés étendus** : Naissance, fertilité, croissance douce, guérison, soin, nouveau départ
- **À l'endroit** :
  - *Général* : Énergie nourricière de renouveau et de maturation bienveillante. Quelque chose prend vie, guérit ou grandit durablement grâce à votre attention patiente.
  - *Relations* : Tendresse, harmonie familiale, projet de foyer ou réconciliation douce.
  - *Travail & Projets* : Lancement d'un nouveau projet prometteur, développement organique durable.
  - *Conseil* : Prenez soin de ce qui commence avec patience et douceur ; ne brusquez pas la pousse.
- **Renversée (*Merkstave*)** :
  - *Général* : Croissance freinée, tensions domestiques, négligence de soi ou projet qui tarde à éclore.
  - *Vigilance* : S'épuiser à s'occuper des autres en oubliant ses propres besoins.
  - *Conseil* : Revenez à l'essentiel, assainissez le climat du foyer et prenez soin de votre propre équilibre.
- **Géométrie XML** : Tige verticale gauche + deux triangles superposés pointant à droite (comme un `B` anguleux).

#### 19. EHWAZ (ᛖ)
- **Code / Son** : `EHWAZ` • Son `E` • **Sens littéral** : Cheval
- **Inversible** : Oui (`canBeReversed = true`) • **Élément / Polarité** : Terre / Constructive
- **Mots-clés visuel** : `LOYAUTÉ` • `RELATION` • `MAITRISE`
- **Mots-clés étendus** : Coopération, confiance mutuelle, progression fluide, binôme, mouvement harmonieux
- **À l'endroit** :
  - *Général* : Comme le cavalier et sa monture avancent d'un même élan, Ehwaz symbolise l'alliance fondée sur la confiance, le travail d'équipe efficace et les changements maîtrisés.
  - *Relations* : Complicité fidèle, partenariat solide, progression commune.
  - *Travail & Projets* : Collaboration fructueuse, co-création, avancement régulier vers l'objectif.
  - *Conseil* : Avancez en confiance et misez sur la coopération plutôt que sur le solo.
- **Renversée (*Merkstave*)** :
  - *Général* : Blocage dans une collaboration, méfiance, impatience ou divergence de rythme entre partenaires.
  - *Vigilance* : Tirer dans des directions opposées, manque de communication dans le binôme.
  - *Conseil* : Rétablissez le dialogue et accordez vos rythmes avant de repartir.
- **Géométrie XML** : Deux montants verticaux reliés en haut par un V descendant jusqu'au centre (comme un `M` aux sommets pointus).

#### 20. MANNAZ (ᛗ)
- **Code / Son** : `MANNAZ` • Son `M` • **Sens littéral** : Être humain, humanité
- **Inversible** : Oui (`canBeReversed = true`) • **Élément / Polarité** : Air / Introspection & Collectif
- **Mots-clés visuel** : `ÉVEIL` • `INTELLIGENCE` • `RÉFLEXION`
- **Mots-clés étendus** : Conscience de soi, solidarité, discernement, place dans le collectif, sagesse humaine
- **À l'endroit** :
  - *Général* : Appel à la lucidité sur soi-même et sur ses liens avec les autres. Mannaz valorise l'intelligence réfléchie, l'entraide et la reconnaissance de notre humanité partagée.
  - *Relations* : Échanges constructifs, amitié lucide, compréhension de l'autre sans jugement.
  - *Travail & Projets* : Réseau solidaire, analyse fine, mentorat ou réussite par l'intelligence collective.
  - *Conseil* : Observez votre propre rôle dans la situation et n'hésitez pas à demander un regard extérieur bienveillant.
- **Renversée (*Merkstave*)** :
  - *Général* : Repli sur soi, sentiment d'isolement, jugement excessif envers soi ou les autres, manque d'objectivité.
  - *Vigilance* : Orgueil, refus d'aide, incompréhension sociale.
  - *Conseil* : Sortez de votre bulle et confrontez vos idées avec humilité.
- **Géométrie XML** : Deux montants verticaux reliés par deux diagonales croisées en X entre les sommets et le milieu (comme un `M` et un `X` superposés en haut).

#### 21. LAGUZ / LAGUS (ᛚ)
- **Code / Son** : `LAGUZ` • Son `L` • **Sens littéral** : Eau, lac, mer
- **Inversible** : Oui (`canBeReversed = true`) • **Élément / Polarité** : Eau / Intuition
- **Mots-clés visuel** : `ÉMOTIONS` • `INTUITION` • `AVENTURE`
- **Mots-clés étendus** : Fluidité, inconscient, rêves, sensibilité créative, adaptabilité, lâcher-prise
- **À l'endroit** :
  - *Général* : Laguz invite à suivre le courant de l'intuition et de l'intelligence émotionnelle. Plus souple que la force brute, elle permet de contourner les obstacles et d'accueillir l'inconnu comme une aventure féconde.
  - *Relations* : Sensibilité profonde, empathie, connexion intuitive forte.
  - *Travail & Projets* : Inspiration artistique, flair intuitif, adaptation fluide au changement.
  - *Conseil* : Écoutez vos ressentis profonds et laissez-vous guider sans rigidité.
- **Renversée (*Merkstave*)** :
  - *Général* : Débordement émotionnel, confusion, peurs irrationnelles ou refus d'écouter son intuition.
  - *Vigilance* : Illusion, fuite de la réalité, indécision noyée dans l'émotion.
  - *Conseil* : Ancrez-vous dans des repères concrets et apaisez vos émotions avant de trancher.
- **Géométrie XML** : Tige verticale gauche avec un court bras oblique descendant vers la droite depuis le sommet.

#### 22. INGUZ / INGWAZ (ᛜ)
- **Code / Son** : `INGWAZ` • Son `NG` • **Sens littéral** : Le dieu Ing (Freyr), la graine
- **Inversible** : Non (`canBeReversed = false` — symétrique) • **Élément / Polarité** : Terre / Gestation & Accomplissement
- **Mots-clés visuel** : `CROISSANCE` • `ISOLATION` • `DÉLIVRANCE`
- **Mots-clés étendus** : Potentiel latent, maturation silencieuse, repos réparateur, fin de cycle, renouveau imminent
- **À l'endroit** :
  - *Général* : Comme la graine sous terre avant le printemps, Inguz indique un travail intérieur discret mais décisif. Un cycle s'achève proprement pour libérer un potentiel neuf et prêt à éclore.
  - *Relations* : Apaisement après tension, besoin de calme pour consolider un engagement.
  - *Travail & Projets* : Finalisation d'une étape, gestation d'un grand projet avant lancement.
  - *Conseil* : Accordez-vous ce retrait fertile pour boucler l'ancien cycle avant d'ouvrir le suivant.
- **Renversée** : *Non inversable.*
- **Géométrie XML** : Deux diagonales croisées formant un losange central prolongé par quatre bras courts vers le haut et le bas (double croisement vertical, fidèle au visuel utilisateur).

#### 23. DAGAZ (ᛞ)
- **Code / Son** : `DAGAZ` • Son `D` • **Sens littéral** : Jour, aube
- **Inversible** : Non (`canBeReversed = false` — symétrique) • **Élément / Polarité** : Feu / Air / Très favorable
- **Mots-clés visuel** : `LUMIÈRE` • `ÉQUILIBRE` • `CONSCIENCE`
- **Mots-clés étendus** : Percée décisive, éveil, passage de l'ombre à la lumière, transformation claire
- **À l'endroit** :
  - *Général* : L'instant précis où la nuit bascule vers le jour. Dagaz annonce une prise de conscience libératrice, un tournant positif et une clarté nouvelle qui réconcilie les contraires.
  - *Relations* : Renouveau lumineux, dépassement d'un malentendu, compréhension profonde.
  - *Travail & Projets* : Déclic décisif, percée après une longue attente, nouvelle ère prometteuse.
  - *Conseil* : Accueillez le changement de perspective et osez franchir ce seuil avec confiance.
- **Renversée** : *Non inversable.*
- **Géométrie XML** : Deux montants verticaux reliés par deux diagonales croisées en son centre (forme de nœud papillon / sablier horizontal).

#### 24. OTHALA (ᛟ)
- **Code / Son** : `OTHALA` • Son `O` • **Sens littéral** : Domaine ancestral, héritage (*odal*)
- **Inversible** : Oui (`canBeReversed = true`) • **Élément / Polarité** : Terre / Accomplissement & Racines
- **Mots-clés visuel** : `LIBERTÉ` • `HÉRITAGE` • `KARMA`
- **Mots-clés étendus** : Racines, famille, patrimoine matériel ou spirituel, transmission, foyer, expérience acquise
- **À l'endroit** :
  - *Général* : Othala relie aux racines, à l'expérience accumulée et à ce qui mérite d'être transmis. Elle incarne la vraie liberté qui naît d'un socle solide : savoir d'où l'on vient pour bâtir durablement.
  - *Relations* : Attachement familial, valeurs partagées, construction d'un foyer pérenne.
  - *Travail & Projets* : Capitalisation sur l'expérience, transmission de savoir, projet patrimonial ou immobilier.
  - *Conseil* : Honorez vos racines et utilisez vos acquis avec discernement pour gagner en liberté.
- **Renversée (*Merkstave*)** :
  - *Général* : Poids du passé, attachement rigide aux habitudes, conflits familiaux ou déracinement.
  - *Vigilance* : Répéter d'anciens schémas limitants ou rejeter en bloc son histoire.
  - *Conseil* : Triez ce que vous voulez garder de votre héritage et libérez-vous des conditionnements dépassés.
- **Géométrie XML** : Losange supérieur fermé dont les deux côtés descendent et se prolongent en deux jambes croisées vers le bas-gauche et bas-droit (`ᛟ`).

---

## 4. Tableau Récapitulatif Rapide (Implémentation Kotlin)

| # | Enum / ID | Visuel | Ætt | Inversible | Polarité de base |
|---|---|---|---|---|---|
| 1 | `FEHU` | Fehu | Freyr | Oui | Constructive |
| 2 | `URUZ` | Urus / Uruz | Freyr | Oui | Dynamique |
| 3 | `THURISAZ` | Thurisaz | Freyr | Oui | Ambivalente (Catalyseur) |
| 4 | `ANSUZ` | Ansuz | Freyr | Oui | Constructive |
| 5 | `RAIDHO` | Raidho | Freyr | Oui | Dynamique |
| 6 | `KENAZ` | Kenaz | Freyr | Oui | Constructive |
| 7 | `GEBO` | Gebo | Freyr | **Non** | Constructive |
| 8 | `WUNJO` | Wunjo | Freyr | Oui | Constructive |
| 9 | `HAGALAZ` | Hagalaz | Heimdall | **Non** | Transformation / Rupture |
| 10 | `NAUTHIZ` | Nauthiz | Heimdall | **Non** | Friction / Endurance |
| 11 | `ISA` | Isa | Heimdall | **Non** | Pause / Introspection |
| 12 | `JERA` | Jera | Heimdall | **Non** | Constructive (Cycle) |
| 13 | `EIHWAZ` | Eihwaz | Heimdall | **Non** | Transition / Protection |
| 14 | `PERTHRO` | Perthro | Heimdall | Oui | Ambivalente (Mystère) |
| 15 | `ALGIZ` | Algiz | Heimdall | Oui | Protection / Éveil |
| 16 | `SOWILO` | Sowilo | Heimdall | **Non** | Très favorable |
| 17 | `TIWAZ` | Tiwaz | Týr | Oui | Constructive |
| 18 | `BERKANO` | Berkano | Týr | Oui | Constructive |
| 19 | `EHWAZ` | Ehwaz | Týr | Oui | Constructive |
| 20 | `MANNAZ` | Mannaz | Týr | Oui | Introspection / Collectif |
| 21 | `LAGUZ` | Lagus / Laguz | Týr | Oui | Intuition / Fluide |
| 22 | `INGWAZ` | Inguz / Ingwaz | Týr | **Non** | Gestation / Accomplissement |
| 23 | `DAGAZ` | Dagaz | Týr | **Non** | Très favorable (Percée) |
| 24 | `OTHALA` | Othala | Týr | Oui | Racines / Accomplissement |
