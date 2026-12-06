# CONCHYOMANCIE_REFERENCE.md — Référentiel des Cauris & Coquillages (Obi & Merindinlogun)

> **Source de vérité fonctionnelle et symbolique** pour le module **Conchyomancie** (divination par les cauris et coquillages marins) d'**Oraknium**.

---

## Histoire & Utilisation (Contenu Codex In-App)

- **Origines & Histoire** : La divination par les cauris (*Monetaria moneta*) et coquillages marins est attestée sur tous les littoraux et rayonne particulièrement dans les traditions ouest-africaines Yoruba (*Obi* à 4 cauris, *Merindinlogun* à 16 cauris) et afro-brésiliennes (*Jogo de Búzios*), où la face fendue (« bouche qui parle ») s'oppose au dos bombé.
- **Utilisation dans Oraknium** : Sélectionnez l'**Oracle Obi (4 cauris)** pour une réponse Oui/Non nuancée avec confirmation si nécessaire, le **Merindinlogun (16 cauris)** pour identifier l'*Odu* dominant et sa polarité *Iré / Osogbo*, ou le **Tirage Intuitif (3 coquillages)**.

---

## 1. Le Cauri (*Monetaria moneta*) & Principe Binaire

Chaque cauri lancé retombe sur l'une des **2 faces** :
- **Face Ouverte (`OPEN`)** — fente dentelée tournée vers le haut : principe réceptif/ouvert, lumière, manifestation, « Oui », énergie circulante.
- **Face Fermée (`CLOSED`)** — dos bombé tourné vers le haut : principe caché/fermé, gestation, frein, prudence, « Non ».

---

## 2. Les 5 Figures de l'Oracle *Obi* (4 Cauris)

Basé sur le nombre de faces ouvertes sur 4 coquillages :

| Ouverts / Fermés | Nom Traditionnel | Réponse Directe | Signification Détaillée |
| :---: | :--- | :--- | :--- |
| **4 / 0** | **Alafia** | **Oui lumineux** *(à confirmer)* | Paix, bénédiction, ouverture fluide et abondance. Traditionnellement, un second lancer vérifie la stabilité de cette promesse. |
| **3 / 1** | **Etawa (Itagua)** | **Oui nuancé / Instable** | Quelque chose manque encore ; demande un second jet de confirmation ou un effort d'ajustement concret. |
| **2 / 2** | **Eyeife** | **OUI catégorique & stable** | Équilibre parfait entre visible et caché : réponse ferme, claire et définitive, sans besoin de relancer. |
| **1 / 3** | **Okana** | **NON / Vigilance** | Mise en garde, obstacle ou déséquilibre. Invite à corriger la trajectoire avant de poursuivre. |
| **0 / 4** | **Oyekun** | **Non absolu / Silence** | Fermeture totale ou fin d'un cycle, moment inopportun ; invite à la prudence, au repos et à l'écoute intérieure. |

---

## 3. Les 16 *Odu* du *Merindinlogun* / *Jogo de Búzios* (16 Cauris)

En comptant le nombre de cauris tombés **face ouverte** (`1` à `16`, plus `0 = Opira`) :

| Ouverts | Odu | Archétype / Énergie | Message Principal |
| :---: | :--- | :--- | :--- |
| **0** | *Opira* | Silence profond | Refus de réponse immédiate ; lâcher prise et purifier ses intentions. |
| **1** | *Okanran* | L'Éclair / L'Avertissement | Tension, parole impulsive ou nouvelle inattendue : garder son calme. |
| **2** | *Ejioko* | Les Jumeaux / Dualité | Association, hésitation entre deux voies, besoin de fermeté et d'unité. |
| **3** | *Ogunda* | Le Fer / L'Action | Trancher un obstacle, courage actif, avancée nette en évitant la colère. |
| **4** | *Irosun* | Le Feu / L'Éclat | Lucidité face aux apparences, patience dans les épreuves, vigilance familiale. |
| **5** | *Oshe* | L'Eau Douce / La Grâce | Charme, abondance, créativité et réconciliation par la douceur. |
| **6** | *Obara* | L'Abondance / La Parole | Prospérité méritée, force de conviction, attention aux promesses irréalistes. |
| **7** | *Odi* | Le Seuil / La Protection | Clôture d'un passage, protection du foyer, besoin de se préserver. |
| **8** | *Ejionle* | La Couronne / La Clarté | Très favorable : paix de l'esprit, rectitude morale, réussite et soutien. |
| **9** | *Osa* | Le Vent / Le Mouvement | Changement rapide, voyage, libération d'une inquiétude ou d'un blocage. |
| **10** | *Ofun* | La Lumière Blanche | Sagesse, bénédiction, patience récompensée, respect des règles morales. |
| **11** | *Owonrin* | Le Tourbillon / L'Imprévu | Instabilité passagère, retournement de situation, adaptabilité requise. |
| **12** | *Ejila Sebora* | Le Tonnerre / La Victoire | Justice rendue, triomphe après effort, leadership assumé avec droiture. |
| **13** | *Metanla* | La Transformation / Le Soin | Temps de guérison, remise en ordre physique ou émotionnelle. |
| **14** | *Merinla* | Le Calme Profond | Apaisement après la tempête, recueillement, protection discrète. |
| **15** | *Marunla* | L'Ouverture | Nouvelles opportunités en approche, préparation patiente. |
| **16** | *Merindinlogun* | La Plénitude | Accomplissement rare, sagesse achevée, alignement global. |

*(En tirage double — 2 lancers de 16 cauris — la paire `(Odu1, Odu2)` désigne l'un des **256 chemins** en croisant le message porteur de `Odu1` avec la nuance d'aboutissement de `Odu2`.)*

---

## 4. Spécifications des Assets (`ic_cowrie_open.xml`, `ic_cowrie_closed.xml` & `CowrieMatCanvas`)

- **`ic_cowrie_open.xml`** : cauri nacre ivoire/or (`#F8ECD4` / `#FFC947`) montrant la fente dentelée centrale ombrée.
- **`ic_cowrie_closed.xml`** : dos bombé nacré améthyste/ivoire avec reflet courbe doux.
- **`CowrieMatCanvas`** : natte circulaire tressée (*Ate*) stylisée Mystic Arcana avec zones Cercle Intérieur (*Vie personnelle*), Cercle Extérieur (*Influences externes*) et détection des chevauchements *Iré* (ouverts groupés) vs *Osogbo* (fermés groupés).
