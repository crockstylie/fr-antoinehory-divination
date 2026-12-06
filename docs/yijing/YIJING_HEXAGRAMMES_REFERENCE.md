# YIJING_HEXAGRAMMES_REFERENCE.md — Référentiel des 8 Trigrammes & 64 Hexagrammes

> **Source de vérité fonctionnelle et symbolique** pour le module **Yi Jing** (*Livre des Mutations*) d'**Oraknium**.

---

## Histoire & Utilisation (Contenu Codex In-App)

- **Origines & Histoire** : Le *Yi Jing* (易經, *Classique des Changements*) est l'un des textes fondateurs de la pensée chinoise (dynastie Zhou, env. XIe–VIIIe s. av. J.-C., commenté ensuite par la tradition confucéenne et taoïste). Ses 64 hexagrammes modélisent les cycles de transformation du Yin et du Yang à partir de 8 trigrammes (*Ba Gua*).
- **Utilisation dans Oraknium** : Posez une question claire sur une dynamique ou un choix, sélectionnez la méthode (**3 Pièces** ou **Achillée**), puis lancez les 6 traits **de bas en haut** (ou en tirage éclair). Lisez l'hexagramme initial, les traits mutants (`6` et `9`) et l'hexagramme de perspective résultant.

---

## 1. Principes Fondamentaux

- **Polarités** :
  - **Yang** (`⚊` trait continu) : impulsion, lumière, clarté, action, structure, ciel.
  - **Yin** (`⚋` trait brisé) : réceptivité, accueil, souplesse, gestation, terre.
- **Les 4 états d'un trait (6, 7, 8, 9)** :
  - **6 — Vieux Yin** (`⚋` avec croix `×`) : Yin **mutant** $\rightarrow$ devient Yang (`⚊`).
  - **7 — Jeune Yang** (`⚊`) : Yang **stable**.
  - **8 — Jeune Yin** (`⚋`) : Yin **stable**.
  - **9 — Vieux Yang** (`⚊` avec cercle `○`) : Yang **mutant** $\rightarrow$ devient Yin (`⚋`).
- **Sens de construction** : Un hexagramme se tire et se lit toujours **de bas en haut** (`trait 1` en bas $\rightarrow$ `trait 6` en haut).
  - *Trigramme inférieur (traits 1–3)* : monde intérieur, base, consultant.
  - *Trigramme supérieur (traits 4–6)* : monde extérieur, contexte, manifestation.

---

## 2. Les 8 Trigrammes (*Ba Gua*)

Code binaire de bas en haut (`0 = Yin`, `1 = Yang`) :

| ID | Nom (Pinyin / Car.) | Symbole | Code (1→3) | Image | Qualité |
| :--- | :--- | :---: | :---: | :--- | :--- |
| `QIAN` | Qian (乾) | ☰ | `111` | Ciel | Créateur, force pure, élan |
| `KUN` | Kun (坤) | ☷ | `000` | Terre | Réceptif, accueil, soutien |
| `ZHEN` | Zhen (震) | ☳ | `100` | Tonnerre | Éveil, secousse, impulsion |
| `KAN` | Kan (坎) | ☵ | `010` | Eau / Abîme | Profondeur, danger à traverser |
| `GEN` | Gen (艮) | ☶ | `001` | Montagne | Calme, arrêt juste, méditation |
| `XUN` | Xun (巽) | ☴ | `011` | Vent / Bois | Douceur, pénétration progressive |
| `LI` | Li (離) | ☲ | `101` | Feu | Clarté, discernement, lien |
| `DUI` | Dui (兌) | ☱ | `110` | Lac / Brume | Joie, échange, ouverture |

---

## 3. Spécifications Visuelles (`YiJingHexagramCanvas`)

- **Rendu pur Compose Canvas (`drawWithCache`)** : aucun besoin de 64 XML distincts !
  - Tracé vectoriel net de 6 barres horizontales empilées de bas en haut avec espacement uniforme et séparation visuelle entre trigramme inférieur et supérieur.
  - **Trait Yang** : barre dorée continue (`OrakniumGold #FFC947`) à extrémités arrondies.
  - **Trait Yin** : deux demi-barres séparées au centre.
  - **Traits mutants (`6` ou `9`)** : halo cyan (`OrakniumCyan #5CE1E6`) + glyphe traditionnel (`×` pour Vieux Yin, `○` pour Vieux Yang) et flèche discrète vers l'hexagramme de perspective.
  - **Animation de construction** : chaque trait tiré s'allume/se grave de bas en haut avec un léger effet d'éclat au fur et à mesure des 6 lancers.
- **Iconographie Menu & Pièces** : `ic_yijing_bagua.xml` (embleme Bagua stylisé), `ic_yijing_coin_yin.xml` / `ic_yijing_coin_yang.xml` (sapèques chinoises carrées trouées), `ic_yijing_stalks.xml` (faisceau de tiges d'achillée).

---

## 4. Matrice Complète des 64 Hexagrammes (Séquence du Roi Wen)

L'identification d'un hexagramme est **100 % déterministe** via la table `KING_WEN_MATRIX[lowerTrigram][upperTrigram]`.

### Correspondance Numérique (1 à 64)

| # | Pinyin | Nom | Inf / Sup | Polarité / Thème clé |
| :---: | :--- | :--- | :--- | :--- |
| **1** | *Qian* | Le Créateur | Ciel / Ciel | Énergie pure, initiative souveraine, persévérance. |
| **2** | *Kun* | Le Réceptif | Terre / Terre | Accueil fécond, soutien patient, souplesse active. |
| **3** | *Zhun* | La Difficulté Initiale | Tonnerre / Eau | Gestation laborieuse d'un début, chercher de l'aide et structurer. |
| **4** | *Meng* | La Folie Juvénile | Eau / Montagne | Apprentissage, humilité face au maître, dissiper le brouillard. |
| **5** | *Xu* | L'Attente | Ciel / Eau | Patience confiante, mûrir avant de traverser le danger. |
| **6** | *Song* | Le Conflit | Eau / Ciel | Tension, désaccord ; chercher la médiation plutôt que l'escalade. |
| **7** | *Shi* | L'Armée | Eau / Terre | Discipline collective, organisation juste et leadership intègre. |
| **8** | *Bi* | L'Union / Solidarité | Terre / Eau | Alliance sincère, rassemblement autour d'un axe commun. |
| **9** | *Xiao Chu* | Le Pouvoir d'Apprivoisement du Petit | Ciel / Vent | Nuages sans pluie encore : progrès modestes par la douceur. |
| **10** | *Lü* | La Marche / Conduite | Lac / Ciel | Marcher sur la queue du tigre avec tact, respect et prudence. |
| **11** | *Tai* | La Paix | Ciel / Terre | Harmonie fluide, échange fécond entre ciel et terre, prospérité. |
| **12** | *Pi* | La Stagnation | Terre / Ciel | Blocage communicationnel, repli sage en attendant la bascule. |
| **13** | *Tong Ren* | La Communauté | Feu / Ciel | Fraternité ouverte, coopération large sans sectarisme. |
| **14** | *Da You* | Le Grand Avoir | Ciel / Feu | Abondance lumineuse, réussite rayonnante par la modestie. |
| **15** | *Qian* | L'Humilité | Montagne / Terre | Simplicité droite qui égalise les excès et attire le respect. |
| **16** | *Yu* | L'Enthousiasme | Terre / Tonnerre | Élan collectif, mise en mouvement inspirée et préparée. |
| **17** | *Sui* | La Suite | Tonnerre / Lac | S'adapter avec justesse au rythme du moment sans s'entêter. |
| **18** | *Gu* | Le Travail sur ce qui est Corrompu | Vent / Montagne | Réparer les erreurs du passé, assainir et renouveler. |
| **19** | *Lin* | L'Approche | Lac / Terre | Avancée bienveillante et généreuse, vigilance pour la suite. |
| **20** | *Guan* | La Contemplation | Terre / Vent | Observer en hauteur, comprendre avant d'agir, exemplarité. |
| **21** | *Shi He* | Mordre au Travers | Tonnerre / Feu | Lever un obstacle net par une décision claire et juste. |
| **22** | *Bi* | La Grâce | Feu / Montagne | Beauté de forme, raffinement, soigner l'apparence sans oublier le fond. |
| **23** | *Bo* | L'Éclatement | Terre / Montagne | Érosion d'une situation usée : lâcher prise et préserver l'essentiel. |
| **24** | *Fu* | Le Retour | Tonnerre / Terre | Retour de la lumière après l'hiver, renouveau doux et cyclique. |
| **25** | *Wu Wang* | L'Innocence / Spontanéité | Tonnerre / Ciel | Action droite et sincère, libérée des calculs égoïstes. |
| **26** | *Da Chu* | Le Pouvoir d'Apprivoisement du Grand | Ciel / Montagne | Accumulation de force et de savoir avant un grand accomplissement. |
| **27** | *Yi* | Les Commissures / Nourriture | Tonnerre / Montagne | Veiller à ce qui nourrit le corps, l'esprit et les paroles. |
| **28** | *Da Guo* | La Prépondérance du Grand | Vent / Lac | Poutre trop chargée : agir vite pour franchir une crise critique. |
| **29** | *Kan* | L'Insondable (L'Eau) | Eau / Eau | Épreuve répétée ; avancer avec sincérité comme l'eau qui coule. |
| **30** | *Li* | Le Feu (Ce qui S'attache) | Feu / Feu | Clarté, lucidité, s'appuyer sur ce qui est lumineux et durable. |
| **31** | *Xian* | L'Influence (L'Attrait) | Montagne / Lac | Résonance mutuelle, séduction sincère, réceptivité ouverte. |
| **32** | *Heng* | La Durée | Vent / Tonnerre | Constance dans le mouvement, fidélité à sa direction sur le long terme. |
| **33** | *Dun* | La Retraite | Montagne / Ciel | Recul stratégique digne face à une poussée contraire ; ne pas fuir. |
| **34** | *Da Zhuang* | La Puissance du Grand | Ciel / Tonnerre | Force abondante à canaliser avec droiture et retenue. |
| **35** | *Jin* | Le Progrès | Terre / Feu | Le soleil s'élève : reconnaissance rapide et dons valorisés. |
| **36** | *Ming Yi* | L'Obscurcissement de la Lumière | Feu / Terre | Protéger sa lumière intérieure en terrain difficile, discrétion sage. |
| **37** | *Jia Ren* | La Famille / Le Clan | Feu / Vent | Ordre juste dans la sphère proche, cohérence entre paroles et actes. |
| **38** | *Kui* | L'Opposition | Lac / Feu | Divergences superficielles : rester uni sur les petites choses. |
| **39** | *Jian* | L'Obstacle | Montagne / Eau | Passage bloqué : se retourner vers soi, s'entourer d'alliés sûrs. |
| **40** | *Xie* | La Libération | Eau / Tonnerre | Orage qui dissipe la tension ; pardonner vite et agir sobrement. |
| **41** | *Sun* | La Diminution | Lac / Montagne | Simplifier, réduire le superflu pour nourrir l'essentiel. |
| **42** | *Yi* | L'Augmentation | Tonnerre / Vent | Élan généreux, partager ses ressources, saisir le moment propice. |
| **43** | *Guai* | La Percée | Ciel / Lac | Résolution ferme et transparente pour trancher un problème mûr. |
| **44** | *Gou* | Venir à la Rencontre | Vent / Ciel | Rencontre puissante mais imprévue ; poser des limites saines. |
| **45** | *Cui* | Le Rassemblement | Terre / Lac | Convergence des volontés, force du collectif, prévoir les imprévus. |
| **46** | *Sheng* | La Poussée vers le Haut | Vent / Terre | Croissance organique régulière, étape par étape sans brûler les stades. |
| **47** | *Kun* | L'Accablement (L'Épuisement) | Eau / Lac | Période aride : garder la parole sobre et préserver sa joie intérieure. |
| **48** | *Jing* | Le Puits | Vent / Eau | Source profonde et constante : entretenir le lien avec l'essentiel. |
| **49** | *Ge* | La Révolution (La Mue) | Feu / Lac | Transformation radicale arrivée à maturité : assumer le changement. |
| **50** | *Ding* | Le Chaudron | Vent / Feu | Alchimie créatrice, raffinement, nourriture spirituelle et accomplissement. |
| **51** | *Zhen* | L'Ébranlement (Le Tonnerre) | Tonnerre / Tonnerre | Choc soudain qui réveille : garder son sang-froid et sourire à l'épreuve. |
| **52** | *Gen* | L'Immobilisation (La Montagne) | Montagne / Montagne | Silence intérieur, arrêter l'agitation pour retrouver son axe. |
| **53** | *Jian* | Le Développement (Progrès graduel) | Montagne / Vent | Progression patiente et ordonnée, comme l'arbre sur la montagne. |
| **54** | *Gui Mei* | L'Épousée | Lac / Tonnerre | Position subalterne ou précipitée : clarifier ses attentes et la durée. |
| **55** | *Feng* | L'Abondance | Feu / Tonnerre | Apogée rayonnant mais éphémère : agir avec clarté sans regret. |
| **56** | *Lü* | Le Voyageur | Montagne / Feu | Passage en terre étrangère : prudence, souplesse et légèreté. |
| **57** | *Xun* | Le Doux (Le Vent) | Vent / Vent | Persuasion patiente et constante qui pénètre sans heurter. |
| **58** | *Dui* | Le Joyeux (Le Lac) | Lac / Lac | Échange sincère, encouragement mutuel, joie calme et partagée. |
| **59** | *Huan* | La Dissolution | Eau / Vent | Dissiper les blocages rigides et l'égoïsme pour relancer l'unité. |
| **60** | *Jie* | La Limitation | Lac / Eau | Mesure juste : poser des limites saines sans tomber dans l'austérité. |
| **61** | *Zhong Fu* | La Vérité Intérieure | Lac / Vent | Sincérité profonde qui touche même les cœurs les plus fermés. |
| **62** | *Xiao Guo* | La Prépondérance du Petit | Montagne / Tonnerre | Rester humble, soigner les détails plutôt que viser trop haut. |
| **63** | *Ji Ji* | Après l'Accomplissement | Feu / Eau | Ordre parfait atteint : redoubler de vigilance avant le déclin naturel. |
| **64** | *Wei Ji* | Avant l'Accomplissement | Eau / Feu | Dernière étape avant le succès : discernement et prudence finale. |

*Note : Pour chaque hexagramme, la base de ressources `strings_yijing.xml` contiendra le titre localisé, la sentence synthétique (Jugement), l'image poétique (Grande Image) et les mots-clés d'orientation des 6 lignes.*
