# Politique de Confidentialité — Oraknium

**Dernière mise à jour :** 6 décembre 2026

La présente Politique de Confidentialité décrit la manière dont l'application mobile **Oraknium** (`fr.antoinehory.divination`), développée par **Antoine « Crock » Hory**, traite les données sur votre appareil.

L'Application fonctionne selon un principe de **confidentialité absolue et de zéro collecte réseau** : aucune connexion Internet n'est demandée, aucune publicité n'est affichée et aucune donnée n'est transmise à un serveur tiers.

---

## 1. Données traitées exclusivement en local

Toutes les données manipulées par Oraknium restent strictement confinées dans l'espace privé de l'application sur votre téléphone :

- **Historique et statistiques des tirages (`divination_database` — AndroidX Room) :** Les résultats et horodatages de vos lancers (Boule Magique, Pile ou Face, Pierre-Feuille-Ciseaux, Dés) sont enregistrés localement afin d'afficher vos graphiques de statistiques et votre historique récent.
- **Sets de dés personnalisés (`dice_sets` — AndroidX Room) :** Vos configurations de dés (`D2` à `D20`), noms et statuts favoris sont stockés uniquement sur votre appareil.
- **Préférences d'interaction (`DataStore Preferences`) :** Votre choix de mode d'interaction (*Toucher* ou *Secouer*) et l'identifiant du set de dés actif sont mémorisés localement.

---

## 2. Capteurs matériels

- **Accéléromètre :** Si vous sélectionnez le mode *Secouer* dans les paramètres, l'Application écoute l'accéléromètre uniquement lorsque l'un des écrans de mini-jeu est activement affiché à l'écran (`RESUMED`). Aucune donnée de mouvement n'est enregistrée, stockée ni transmise.

---

## 3. Permissions, Publicité et Partage avec des tiers

- **Zéro permission Internet, zéro traceur, zéro SDK publicitaire :** Oraknium ne déclare aucune permission réseau (`INTERNET` non utilisé par l'application) et n'intègre ni analytique, ni publicité, ni profilage commercial.

---

## 4. Suppression des données

Vous pouvez supprimer à tout moment tout ou partie de vos statistiques depuis l'écran **Paramètres** de l'Application (par jeu ou globalement), supprimer vos sets de dés depuis le gestionnaire de dés, ou désinstaller l'Application pour effacer l'ensemble des données locales.

---

## 5. Liens externes

L'écran **Informations** propose des liens externes facultatifs vers le dépôt GitHub du projet, le site du développeur, ses profils sociaux, Google Play Store ou une page de don volontaire (PayPal). En ouvrant ces liens dans votre navigateur ou sur Google Play, vous quittez Oraknium et êtes soumis aux politiques de confidentialité des services concernés.

---

## 6. Contact

Pour toute question relative à cette Politique de Confidentialité :

- **Développeur :** Antoine « Crock » Hory
- **Courriel :** [contact@antoinehory.fr](mailto:contact@antoinehory.fr)
- **Site web :** [https://antoinehory.fr](https://antoinehory.fr)
