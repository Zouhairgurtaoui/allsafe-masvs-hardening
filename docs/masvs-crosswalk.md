# Correspondance MASVS v1 / v2 et rattachement des constats

Dernière mise à jour : 2026-12-08

## Pourquoi cette page
L'énoncé du cours parle des exigences V1 à V8, issues de la structure de la version 1 du MASVS. La version 2 est organisée en catégories nommées. Dans le rapport, on cite le contrôle MASVS v2 actuel avec son intitulé officiel, et on utilise ce tableau pour faire le lien avec l'énoncé.

## Correspondance générale

| Énoncé (MASVS v1) | Catégorie / traitement dans MASVS v2 |
|---|---|
| V1 – Architecture, conception et modélisation des menaces | Traité dans le modèle de menaces (`02-threat-model.md`) |
| V2 – Stockage des données et vie privée | MASVS-STORAGE (et, selon le cas, MASVS-PRIVACY) |
| V3 – Cryptographie | MASVS-CRYPTO |
| V4 – Authentification et gestion de session | MASVS-AUTH |
| V5 – Communication réseau | MASVS-NETWORK |
| V6 – Interaction avec la plateforme | MASVS-PLATFORM |
| V7 – Qualité du code et paramètres de build | MASVS-CODE |
| V8 – Résistance à la rétro-ingénierie | MASVS-RESILIENCE |

L'exemple « MASVS-NETWORK-3 » cité dans l'énoncé n'existe pas en MASVS v2 : la catégorie NETWORK ne définit que NETWORK-1 et NETWORK-2. Il faut donc citer l'identifiant actuel et non transposer un ancien identifiant.

## Rattachement indicatif des constats

Les contrôles ci-dessous sont indicatifs. Le responsable de chaque constat vérifie l'intitulé exact du contrôle, la référence MASWE et le test MASTG sur https://mas.owasp.org avant de rédiger sa fiche.

| ID | Constat | Catégorie MASVS v2 | Contrôle indiqué (à vérifier) | Responsable |
|---|---|---|---|---|
| F01 | Stockage local insuffisamment protégé | STORAGE | STORAGE-1 | |
| F02 | Cryptographie faible | CRYPTO | CRYPTO-1, CRYPTO-2 | |
| F03 | WebView insuffisamment sécurisée | PLATFORM, CODE | PLATFORM-2, CODE-4 | |
| F04 | Composant Android exposé | PLATFORM | PLATFORM-1 | |
| F05 | Injection SQL | CODE | CODE-4 | |
| F06 | Fuite de données sensibles dans Logcat | STORAGE | STORAGE-2 (MASWE-0001, test MASTG-TEST-0203, à re-vérifier) | Zouhair (M4) |
| F07 | Identifiants codés en dur | STORAGE, CRYPTO | à déterminer après analyse (STORAGE-1 ou CRYPTO-2 pressentis) | Zouhair (M4) |
