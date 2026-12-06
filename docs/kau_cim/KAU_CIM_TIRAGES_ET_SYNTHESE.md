# KAU_CIM_TIRAGES_ET_SYNTHESE.md — Protocole Rituel & Synthèse Kau Cim

> **Source de vérité fonctionnelle et algorithmique** pour le module **Kau Cim (Bâtonnets Taoïstes)** d'**Oraknium** (`100 %` hors-ligne, Kotlin pur).

---

## 1. Parcours Utilisateur en 2 Étapes Authentiques

### Mode 1 — Rituel Complet du Temple (`KAU_CIM_TEMPLE_RITUAL` — défaut)
1. **Intention & Secousse du Tube (`ShakingTube`)** :
   - L'utilisateur se concentre sur sa question (ou sélectionne optionnellement le domaine visé : *Général, Carrière, Amour, Finances, Voyage*).
   - En **secouant l'appareil (`SHAKE`)** ou en **tapotant/maintenant le cylindre (`TAP`)**, les bâtonnets s'agitent jusqu'à ce qu'**un seul bâtonnet** (`1..100`) glisse et tombe hors du *Qiantong* (sélectionné via `EntropySeedGenerator` `SHA-256`).
2. **Confirmation par les *Jiaobei* (`JiaobeiConfirmation`)** :
   - L'utilisateur lance les **2 blocs de lune** (`TAP` / `SHAKE`, entropie `SHA-256` dédiée) :
     - **Sheng Jiao (`1 Yin + 1 Yang`, ~50 %)** → **Validé !** Passage immédiat à la fiche *Qianshi* n° $N$.
     - **Xiao Jiao (`2 Yang`, ~25 %)** → *Rire des dieux* : un message bienveillant invite à clarifier la question et relancer les *Jiaobei*.
     - **Yin Jiao (`2 Yin`, ~25 %)** → *Refus* : ce bâtonnet n'était pas le bon ; retour automatique au cylindre (le bâtonnet refusé est écarté temporairement de la session pour garantir la progression).
   - *(Option "Confirmation en 3 Sheng Jiao consécutifs" activable pour les puristes, avec garde-fou anti-frustration ou bouton "Passage direct".)*

### Mode 2 — Tirage Direct (`KAU_CIM_QUICK_DRAW`)
- Extrait directement un bâtonnet validé en 1 geste pour les consultations rapides (ou tirage quotidien).

---

## 2. Algorithme de Synthèse (*Jieqian*, `InterpretKauCimUseCase`)

1. **Sceau du Grade** : affiche le niveau de fortune (`上上` à `下下`) et son indicateur de tempo (*Agir avec confiance*, *Avancer par étapes*, *Temporiser et observer*).
2. **Lecture du Quatrain & Allusion** : met en regard la métaphore du poème et le contexte historique.
3. **Grille Thématique (*Jieqian*)** : met en avant en priorité le domaine sélectionné par l'utilisateur (ou affiche les 4 domaines en accordéon/cartes).
4. **Conseil Final & Trace** : synthétise l'attitude taoïste juste (*Wu Wei* / action opportune / prudence) + pastille `SHA-256 #XXXXXX` et sauvegarde dans `divination_readings` (`systemType = "KAU_CIM"`).
