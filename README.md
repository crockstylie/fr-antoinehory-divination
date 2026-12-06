# Oraknium — The Mystic Pocket Divination App

**Oraknium** (`fr.antoinehory.divination`) is a 100% offline, ad-free Android companion built with Kotlin and Jetpack Compose for quick decisions, tabletop dice rolls, and playful chance mini-games.

---

## Features

- **Magic 8-Ball:** Ask a question, tap or shake your phone, and reveal a non-repeating localized answer.
- **Coin Flip:** Animated Heads or Tails toss with local play history.
- **Rock Paper Scissors:** Instant randomized Rock, Paper, Scissors draw.
- **Custom Dice Sets (`D2`–`D20`):** Create, edit, copy, favorite, and roll custom dice configurations (up to 1,000 dice per set), and lock individual dice between re-rolls.
- **Tap or Shake Interaction:** Trigger games via screen tap or accelerometer shake (active only while a game screen is `RESUMED`).
- **Statistics & History:** Global game share chart, per-game outcome breakdown charts, timestamped roll history, and selective or global stats reset in Settings.
- **34 Languages:** Full localization across 34 `values*/strings.xml` locales, native Edge-to-Edge Material 3 UI, and Android 12+ Splash Screen.

---

## Tech Stack

- **SDK:** `minSdk = 29`, `targetSdk = 36`, `compileSdk = 36`
- **Language & Build:** Kotlin `2.2.10` (`jvmTarget = 11`), AGP `8.12.0`, KSP `2.3.13` (`ksp.useKSP2=true`), Version Catalog (`gradle/libs.versions.toml`), global R8 + resource shrinking in Release.
- **Architecture:** Clean MVVM + pure Kotlin `domain/usecase/` layer + `StringProvider` + injectable `AppDispatchers`.
- **UI:** Jetpack Compose (BOM `2026.02.01`), Material 3, Navigation Compose `2.9.7`, Lifecycle `2.9.4`, Core Splashscreen `1.2.0`.
- **DI & Persistence:** Dagger Hilt `2.57`, Room `2.8.5` (non-destructive migrations `1 -> 2 -> 3` with exported JSON schemas), DataStore Preferences `1.2.0`.

---

## Useful Gradle Commands

- **Run JVM unit tests:**
  ```bash
  ./gradlew :app:testDebugUnitTest
  ```
- **Regenerate Play Store assets (`512x512` icon & `1024x500` feature graphic in `docs/play_store_assets/`):**
  ```bash
  ./gradlew :app:testDebugUnitTest -PgenerateStoreAssets=true
  ```
- **Run Android Lint:**
  ```bash
  ./gradlew :app:lintDebug
  ```
- **Build Release APK (R8 minified & resource-shrunk):**
  ```bash
  ./gradlew :app:assembleRelease
  ```

---

## Documentation

- [`AGENTS.md`](./AGENTS.md) — AI entry point & project guardrails
- [`docs/ARCHITECTURE.md`](./docs/ARCHITECTURE.md) — Clean MVVM architecture & file map
- [`docs/CODING_STANDARDS.md`](./docs/CODING_STANDARDS.md) — Kotlin, Compose, Room & testing standards
- [`docs/DECISIONS.md`](./docs/DECISIONS.md) — Architectural Decision Records (ADRs)
- [`PLAY_STORE.md`](./PLAY_STORE.md) — Google Play Store listings & multi-locale release notes
- [`POLITIQUE_DE_CONFIDENTIALITE.md`](./POLITIQUE_DE_CONFIDENTIALITE.md) — Offline privacy policy
- [`CHANGELOG.md`](./CHANGELOG.md) — Version history

---

## Contact

**Antoine "Crock" Hory**
- Website: [https://antoinehory.fr](https://antoinehory.fr)
- GitHub: [crockstylie/fr-antoinehory-divination](https://github.com/crockstylie/fr-antoinehory-divination)
- Email: [contact@antoinehory.fr](mailto:contact@antoinehory.fr)
