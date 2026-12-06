# KAU_CIM_REFERENCE.md — Bâtonnets Taoïstes (Kau Cim / Qiu Qian) & Blocs Jiaobei

> **Source de vérité fonctionnelle et symbolique** pour le module **Bâtonnets de Fortune Taoïstes (*Kau Cim* / *Qiu Qian*)** d'**Oraknium** (`100 %` hors-ligne, Kotlin pur).

---

## Histoire & Utilisation (Contenu Codex In-App)

- **Origines & Histoire** : Pratiqué depuis des siècles dans les temples taoïstes et bouddhistes chinois (célèbre à Wong Tai Sin et via les 100 poèmes de Guanyin), le *Kau Cim* (*Qiu Qian*, litt. « demander un bâtonnet ») associe le secouement d'un tube en bambou (*Qiantong*) à la validation par les deux croissants de bois *Jiaobei*.
- **Utilisation dans Oraknium** : Concentrez-vous sur une question précise, secouez le cylindre jusqu'à faire jaillir un bâtonnet (`1–100`), puis **lancez les blocs *Jiaobei*** pour confirmer la réponse (*Sheng Jiao* valide le lot ; *Yin Jiao* invite à retirer un autre bâtonnet). Lisez ensuite le poème classique et les 4 rubriques pratiques (*Jieqian*).

---

## 1. Tradition & Instruments du Rituel

Pratique millénaire des temples taoïstes et bouddhistes (notamment **Wong Tai Sin** à Hong Kong et les **100 poèmes de Guanyin**, *Guanyin Lingqian*) :
1. **Le Cylindre *Qiantong* (籤筒)** : tube en bambou contenant **100 bâtonnets numérotés (`1` à `100`)**.
2. **Les Bâtonnets *Qian* (籤)** : tiges plates de bambou à pointe rouge portant le numéro en chiffres arabes et en caractères chinois.
3. **Les *Jiaobei* (筊杯 — Blocs de Lune)** : paire de croissants de bois comportant chacun une face **plate (Yang)** et une face **bombée (Yin)**, lancés pour confirmer si le bâtonnet tombé est validé par l'oracle :
   - **Sheng Jiao (聖筊 — 1 plate + 1 bombée)** : **OUI — Bâtonnet validé !**
   - **Xiao Jiao (笑筊 — 2 faces plates)** : **Rire des dieux** (question ambiguë, évidence ou moment inopportun — invite à recentrer l'intention et relancer).
   - **Yin Jiao (陰筊 — 2 faces bombées)** : **NON — Refus du bâtonnet** (ce numéro n'est pas la réponse ; il faut secouer de nouveau le cylindre).

---

## 2. Les 5 Niveaux de Fortune (`KauCimFortuneGrade`)

Sur le modèle traditionnel des 100 fiches *Qianshi* (avec distribution authentique rare aux extrêmes) :

| Grade | Caractères | Libellé | Répartition sur 100 | Signification |
| :--- | :---: | :--- | :---: | :--- |
| `SHANG_SHANG` | 上上 | Fortune Suprême | ~6 bâtons | Alignement exceptionnel, voie grande ouverte, succès honorable. |
| `SHANG_JI` | 上吉 | Bonne Fortune | ~24 bâtons | Climat très favorable, soutien, progression fluide. |
| `ZHONG_JI` | 中吉 | Fortune Modérée-Bonne | ~30 bâtons | Progrès positif avec patience, effort mesuré et discernement. |
| `ZHONG_PING` | 中平 | Neutre / Équilibre | ~26 bâtons | Statu quo ou résultat dépendant entièrement de votre prudence. |
| `XIA_XIA` | 下下 | Vigilance / Épreuve | ~14 bâtons | Mise en garde salutaire : différer les risques, cultiver l'humilité et la patience. |

---

## 3. Structure Complète des 100 Fiches *Qianshi* (`KauCimLot`)

Chaque lot (`1..100`) embarque dans `domain/divination/kaucim/` + `strings_kau_cim.xml` :
1. **`number: Int`** (`1..100`) + écriture chinoise (`第一籤` … `第一百籤`).
2. **`grade: KauCimFortuneGrade`** (`SHANG_SHANG` .. `XIA_XIA`).
3. **`historicalTitleResKey`** : référence classique / allusion historique ou poétique (ex. *« La lune perce les nuages »*, *« Liu Bei visite la chaumière de Zhuge Liang »*).
4. **`poemResKey`** : quatrain métaphorique en **4 vers** adaptés et localisés dans les 5 langues (fidèles à l'imagerie taoïste : montagne, fleuve, printemps, pin, phénix, barque…).
5. **`thematicReadings` (*Jieqian*)** : interprétation structurée en **4 domaines concrets** :
   - **Carrière & Projets**
   - **Amour & Relations**
   - **Finances & Biens**
   - **Santé, Voyages & Décision**

---

## 4. Spécifications des Assets (`KauCimCanvas` & `ic_kau_cim_*.xml`)

- **`ic_kau_cim_tube.xml` / `QiantongCanvas`** : cylindre de bambou sculpté (tons dorés/ambre/bois sombre) contenant un faisceau de bâtonnets à pointes rouges qui vibrent et s'inclinent à chaque secousse (`SHAKE` ou `TAP`).
- **`ic_kau_cim_stick.xml`** : bâtonnet tombé au premier plan avec numéro gravé et sceau rouge taoïste.
- **`ic_kau_cim_jiaobei_yang.xml` & `ic_kau_cim_jiaobei_yin.xml`** : blocs en croissant de lune rouge laqué / bois naturel pour l'étape de confirmation *Jiaobei*.
- **`QianshiPaperCard`** : présentation en billet de temple parcheminé sombre *Mystic Arcana* avec sceau rouge du grade en caractères chinois (`上上`..`下下`).
