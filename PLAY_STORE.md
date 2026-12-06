# Fiche Google Play Store — Oraknium

Ce document rassemble les textes prêts à être copiés-collés dans la **Google Play Console** pour les langues principales de l'application (**Anglais**, **Français**, **Espagnol**, **Portugais**) ainsi que les notes de version pour les 14 variantes régionales Play Console.

> **Limites Google Play Console vérifiées :**
> - **Titre** : 30 caractères max (`Oraknium` = 8 car.)
> - **Description courte** : 80 caractères max
> - **Description complète** : 4 000 caractères max
> - **Notes de version** : 500 caractères max

---

## Visuels Store Générés (`docs/play_store_assets/`)

| Asset | Dimensions / Format | Fichier |
| :--- | :--- | :--- |
| **Icône Play Store** | `512x512 px` PNG 32-bit | [`docs/play_store_assets/play_store_icon_512x512.png`](./docs/play_store_assets/play_store_icon_512x512.png) |
| **Feature Graphic** | `1024x500 px` PNG 32-bit | [`docs/play_store_assets/play_store_feature_graphic_1024x500.png`](./docs/play_store_assets/play_store_feature_graphic_1024x500.png) |
| **Notes de version XML** | 14 locales (`<= 500` car.) | [`docs/play_store_assets/RELEASE_NOTES_PLAY_CONSOLE.txt`](./docs/play_store_assets/RELEASE_NOTES_PLAY_CONSOLE.txt) |

---

# 1. ENGLISH (`en-US` / `en-GB`) — *Langue par défaut recommandée*

### App Title *(8 / 30 characters)*
```text
Oraknium
```

### Short Description *(76 / 80 characters)*
```text
Offline pocket oracle: Magic 8-Ball, Coin Flip, RPS & custom Dice Sets.
```

### Full Description
```text
Need a quick answer, a fair coin toss, or custom RPG dice sets on the go? Oraknium brings four classic chance & divination mini-games together in a sleek mystic purple & gold pocket companion — 100% free, ad-free, and completely offline.

✨ FOUR CLASSIC MINI-GAMES
• Magic 8-Ball: Ask a question, tap or shake your phone, and let the mystic sphere reveal its answer without immediate repeats.
• Coin Flip: Crisp animated Heads or Tails toss whenever you need an instant tie-breaker.
• Rock Paper Scissors: Quick randomized draws for friendly duels or solo decisions.
• Custom Dice Roller (D2 to D20): Create, favorite, copy, and roll custom dice sets up to 1,000 dice, and lock individual dice between re-rolls!

📱 TAP OR SHAKE TO PLAY
• Choose your preferred interaction mode in Settings: simple screen Tap or physical Shake gesture using your device accelerometer.

📊 LOCAL STATISTICS & FULL HISTORY
• Track your global distribution across all four games or inspect detailed charts and timestamped roll histories per mini-game.
• Clear statistics globally or selectively for a single game at any time.

🌍 MULTILINGUAL & PRIVACY-FIRST
• Translated into 34 languages, with full Edge-to-Edge Material 3 UI.
• Zero ads, zero tracking, zero internet permission required: every roll and dice set stays strictly on your device.
```

### Release Notes (`v2.6.0 / Build 10`) *(356 / 500 characters)*
```text
Oraknium 2.6.0 — Android 16 (API 36), Mystic Arcana & SHA-256 RNG:
• Complete Mystic Arcana visual redesign: custom Canvas Magic 8-Ball, polyhedral dice (D2–D20), 3D coin flip, charts & launcher icon.
• Hybrid hardware + SHA-256 entropy RNG with inspectable seed badge on all 4 games.
• Target SDK 36, full Edge-to-Edge, Splash Screen, safer Room migrations & 34 locales.
```

---

# 2. FRANÇAIS (`fr-FR`)

### Titre de l'application *(8 / 30 caractères)*
```text
Oraknium
```

### Description courte *(78 / 80 caractères)*
```text
Oracle de poche hors-ligne : Boule Magique, Pile/Face, PFC et Sets de dés.
```

### Description complète
```text
Besoin d'une réponse rapide, d'un tirage au sort équitable ou de lancer vos sets de dés favoris ? Oraknium réunit quatre mini-jeux de hasard et de divination dans une interface violette et or soignée — 100 % gratuite, sans publicité et entièrement hors-ligne.

✨ QUATRE MINI-JEUX ESSENTIELS
• Boule Magique (Magic 8-Ball) : Posez votre question, touchez ou secouez votre téléphone et obtenez une prédiction sans répétition immédiate.
• Pile ou Face : Un lancer animé clair pour trancher instantanément.
• Pierre-Feuille-Ciseaux : Tirez votre coup d'un geste pour vos défis entre amis.
• Lanceur de Dés personnalisés (D2 à D20) : Créez, copiez, mettez en favoris vos sets de dés sur mesure et verrouillez certains dés avant de relancer !

📱 TOUCHEZ OU SECOUEZ
• Choisissez votre mode d'interaction favori dans les Paramètres : toucher l'écran ou secouer l'appareil grâce à l'accéléromètre.

📊 STATISTIQUES & HISTORIQUE LOCAUX
• Consultez la répartition globale de vos parties ou les graphiques détaillés et l'historique horodaté de chaque jeu.
• Effacez vos statistiques globalement ou jeu par jeu à tout moment.

🌍 MULTILINGUE & 100 % PRIVÉ
• Disponible en 34 langues avec affichage plein écran Edge-to-Edge.
• Zéro pub, zéro traceur, aucune connexion requise : toutes vos données restent exclusivement sur votre appareil.
```

### Notes de version (`v2.6.0 / Build 10`) *(368 / 500 caractères)*
```text
Oraknium 2.6.0 — Android 16 (API 36), Refonte Graphique & Entropie SHA-256 :
• Nouveau thème Mystic Arcana : Boule Magique Canvas, dés polyédriques (D2-D20), pièce 3D, graphiques et icône repensés.
• Aléa hybride capteurs + SHA-256 avec pastille d'inspection sur les 4 mini-jeux.
• Target SDK 36, Edge-to-Edge intégral, Splash Screen, migrations Room sûres et 34 langues.
```

---

# 3. ESPAÑOL (`es-ES` / `es-419`)

### Título *(8 / 30 caracteres)*
```text
Oraknium
```

### Descripción breve *(79 / 80 caracteres)*
```text
Oráculo de bolsillo offline: Bola Mágica, Moneda, PPT y Sets de dados propios.
```

### Notes de version (`v2.6.0 / Build 10`) *(363 / 500 caracteres)*
```text
Oraknium 2.6.0 — Android 16 (API 36), Diseño Mystic Arcana y RNG SHA-256:
• Rediseño completo Mystic Arcana: Bola 8 en Canvas, dados poliédricos (D2–D20), moneda 3D, gráficos e icono.
• Aleatoriedad híbrida con sensores y SHA-256 e insignia de semilla verificable en los 4 juegos.
• Target SDK 36, Edge-to-Edge, Splash Screen, migraciones Room seguras y 34 idiomas.
```

---

# 4. PORTUGUÊS (`pt-PT` / `pt-BR`)

### Título *(8 / 30 caracteres)*
```text
Oraknium
```

### Breve descrição *(78 / 80 caracteres)*
```text
Oráculo de bolso offline: Bola Mágica, Cara/Coroa, Jokenpô e Sets de dados.
```

### Notes de version (`v2.6.0 / Build 10`) *(359 / 500 caracteres)*
```text
Oraknium 2.6.0 — Android 16 (API 36), Visual Mystic Arcana e RNG SHA-256:
• Novo visual Mystic Arcana: Bola Mágica em Canvas, dados poliédricos (D2–D20), moeda 3D, gráficos e ícone.
• Aleatoriedade híbrida com sensores e SHA-256 com selo de semente verificável nos 4 jogos.
• Target SDK 36, Edge-to-Edge, Splash Screen, migrações Room seguras e 34 idiomas.
```
