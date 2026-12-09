# Modèle de menaces – Allsafe

Dernière mise à jour : 2026-12-08

## Périmètre
Application Android Allsafe (application volontairement vulnérable), testée uniquement dans un émulateur Android 11 (API 30), sans donnée réelle ni service tiers. Les valeurs de test sont fictives (par exemple `ENSIASD`).

## Actifs et menaces

| Actif | Menace à examiner | Impact potentiel | Constat lié |
|---|---|---|---|
| Données saisies par l'utilisateur (secrets) | Écriture dans les journaux système (Logcat) puis lecture des journaux | Divulgation de données sensibles | F06 |
| Identifiants et secrets embarqués | Extraction depuis l'APK, le code décompilé ou les ressources | Usurpation d'identité ou accès non autorisé | F07 |
| Données locales (préférences, bases, fichiers) | Lecture ou modification | Divulgation ou altération de données | F01 |
| Clés et données chiffrées | Clé fixe, algorithme faible, mauvaise gestion des paramètres | Déchiffrement, perte de confidentialité | F02 |
| Contenu chargé dans la WebView | JavaScript, accès aux fichiers, chargement d'URL arbitraires | Accès local non prévu, exécution de contenu non fiable | F03 |
| Composants Android | Composant exporté ou entrée non validée | Déclenchement non autorisé, exposition de données | F04 |
| Requêtes SQL | Requête construite par concaténation | Contournement de la logique d'authentification | F05 |

Le choix final des constats dépend de ce qui est effectivement confirmé et reproductible dans la version testée.

## Profils d'attaquant retenus
- **Application malveillante installée sur le même appareil**, sans privilège particulier (pertinent pour les composants exposés, le stockage local, la WebView).
- **Utilisateur ou attaquant disposant de l'appareil**, avec le débogage USB activé ou un appareil de test rooté (pertinent pour les journaux, l'analyse de l'APK, l'inspection des fichiers).
- **Attaquant réseau** dans un environnement contrôlé, uniquement si un scénario réseau est retenu.

Remarque sur les journaux (F06) : depuis Android 4.1, seules les applications système privilégiées peuvent obtenir la permission de lecture de Logcat (`READ_LOGS`). Une application tierce ordinaire ne peut donc pas lire les journaux d'une autre application. Le profil réaliste est celui d'une personne disposant d'un accès `adb` ou d'un rapport de bogue, ou d'un composant système ou outil de collecte déjà privilégié.

## Hypothèses et limites
- Les résultats ne valent que pour la version d'Allsafe et l'environnement testés (voir `03-environment.md`).
- Une correction ciblée réduit un risque identifié, elle ne rend pas l'application infaillible.
- Les protections côté client peuvent être contournées par un attaquant disposant de l'appareil. Les contrôles sensibles doivent être placés côté serveur lorsque l'architecture le permet.

## Règles éthiques
Essais exclusivement sur Allsafe, dans l'émulateur. Aucune donnée réelle, aucun compte personnel et aucun service tiers ne sont ciblés.
