# NUMEROLOGIE_CALCULS_ET_SYNTHESE.md — Calculs Déterministes & Synthèse

> **Source de vérité technique et algorithmique** pour le moteur de **Numérologie Pythagoricienne** d'**Oraknium** (`100 %` hors-ligne, Kotlin pur).

---

## 1. Les Formules Exactes de Calcul (`CalculateNumerologyProfileUseCase`)

À partir de : `firstNames` (tous les prénoms d'état civil), `birthLastName` (nom de naissance), `birthDate` (`LocalDate`), et `referenceDate` (`LocalDate.now()`).

1. **Chemin de vie (`lifePath`)** :
   - Méthode standard par composantes (préservant les maîtres nombres intermédiaires) :
     `reduceMaster(reduceMaster(day) + reduceMaster(month) + reduceMaster(year))`
   - *(Note : afficher aussi l'éventuel nombre karmique `13, 14, 16, 19` avant réduction finale.)*
2. **Nombre d'Expression (`expression`)** :
   - Somme réduite de **toutes les lettres** (`firstNames + birthLastName`).
3. **Nombre Intime / Élan Spirituel (`soulUrge`)** :
   - Somme réduite des **voyelles uniquement**.
4. **Nombre de Réalisation / Personnalité (`personality`)** :
   - Somme réduite des **consonnes uniquement**.
5. **Nombre Actif (`activeNumber`)** & **Nombre Héréditaire (`hereditaryNumber`)** :
   - Actif = somme réduite du **prénom usuel** ; Héréditaire = somme réduite du **nom de famille**.
6. **Nombre de Maturité (`maturity`)** :
   - `reduceMaster(lifePath + expression)` (s'active pleinement à partir de ~40 ans).
7. **Cycles Temporaires** :
   - **Année Personnelle (`personalYear`)** : `reduceStandard(birthDay + birthMonth + targetYear)` (`1..9` sur cycle de 9 ans).
   - **Mois Personnel (`personalMonth`)** : `reduceStandard(personalYear + currentMonth)`.
   - **Jour Personnel (`personalDay`)** : `reduceStandard(personalMonth + currentDay)`.
8. **Les 4 Grandes Réalisations (Pinnacles) & 4 Défis** :
   - Âge de fin du 1er cycle = `36 - reduced(lifePath)`, puis tranches de `9` ans (`9`, `9`, reste de la vie).
9. **Grille d'Inclusion & Flèches de Pythagore** :
   - Histogramme `counts[1..9]` sur l'identité complète + détection des **lignes complètes ou vides** (ex. *Flèche de Détermination `1-5-9`*, *Flèche d'Intellect `3-6-9`*, *Flèche d'Action `1-4-7`*, *Flèche d'Émotion `2-5-8`*).

---

## 2. Les 4 Modes de Consultation Numérologique

1. **Thème Numérologique Complet** (Profils sauvegardés localement dans Room).
2. **Météo du Jour / Année Personnelle** (Année, Mois et Jour personnels en un coup d'œil).
3. **Compatibilité Numérologique (2 Profils)** : comparaison *Chemin de vie*, *Expression* et *Nombre Intime* entre deux personnes.
4. **Vibration d'un Mot, Prénom ou Projet** : calcul instantané de la valeur pythagoricienne d'un nom d'entreprise, lieu ou projet (avec option d'ajouter une **Vibration Aléatoire / Entropie SHA-256** pour tirer un Nombre Guide du jour !).

---

## 3. Algorithme de Synthèse (`InterpretNumerologyProfileUseCase`)

1. **Axe Central (`Chemin de vie × Expression`)** : évalue si les talents naturels (*Expression*) soutiennent fluidement la mission globale (*Chemin de vie*) ou créent une tension motrice (ex. `1` et `2` = apprendre à allier initiative et coopération).
2. **Cohérence Intérieur / Extérieur (`Intime × Réalisation`)** : met en regard les aspirations profondes et l'image projetée.
3. **Diagnostic de la Grille d'Inclusion** : pointe la maison dominante (force) et les éventuelles maisons vides (leçons à travailler) + dettes karmiques (`13, 14, 16, 19`).
4. **Conseil du Cycle Présent** : croise le *Chemin de vie* avec l'*Année Personnelle* en cours.
