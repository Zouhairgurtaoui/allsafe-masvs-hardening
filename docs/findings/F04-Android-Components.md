# F04 — Configuration non sécurisée des composants Android

**Responsable :** MOUMNI SALMA
**Statut :** corrigé / re-testé

## Partie A – Analyse initiale

- **Module / fichier / méthode / ligne :**
  - Manifeste : `AndroidManifest.xml`
  - Classe Application : `ArbitraryCodeExecution.kt`
  - Content Provider : `DataProvider.java`
  - Deep Link : `DeepLinkTask.java`
  - Broadcast Receivers : `InsecureBroadcastReceiver.java` et `NoteReceiver.java`
  - Services : `InsecureService.java` et `RecorderService.java`
  - Layout : `fragment_insecure_service.xml`
  - Fichiers de référence vulnérables :
    - `evidence/before/F04/AndroidManifest.xml`
    - `evidence/before/F04/ArbitraryCodeExecution.kt`
    - `evidence/before/F04/DataProvider.java`
    - `evidence/before/F04/DeepLinkTask.java`
    - `evidence/before/F04/InsecureBroadcastReceiver.java`
    - `evidence/before/F04/InsecureService.java`
    - `evidence/before/F04/NoteReceiver.java`
    - `evidence/before/F04/RecorderService.java`
    - `evidence/before/F04/fragment_insecure_service.xml`

- **MASVS v2 :**
  - `MASVS-PLATFORM-1` — The app uses IPC mechanisms securely.
  - `MASVS-AUTH-1` — The app enforces authentication and authorization on its components.

  **MASWE :**
  - `MASWE-0018` — Lack of Authentication or Authorization on App Components.
  - `MASWE-0029` — Insecure Deep Links.
  - `MASWE-0032` — Insecure Intents.

  **MASTG :**
  - `MASTG-TEST-0254` — Dangerous App Permissions.
  - `MASTG-TEST-0262` — References to Backup Configurations Not Excluding Sensitive Data.
  - `MASTG-TEST-0364` — Exported And Unprotected Activities That Expose Sensitive Functionality.
  - `MASTG-TEST-0365` — Exported And Unprotected Services That Expose Sensitive Functionality.
  - `MASTG-TEST-0366` — Exported And Unprotected Broadcast Receivers That Expose Sensitive Functionality.
  - `MASTG-TEST-0394` — Missing Input Validation in Custom URL Scheme Handlers.

  Ces références constituent le cadre méthodologique associé aux faiblesses examinées. Leur présence ne signifie pas que toutes les procédures MASTG ont été exécutées intégralement. Les vérifications réalisées et leurs limites sont précisées dans ce rapport.

- **Description et risque :**

  L'audit statique des composants Android a mis en évidence plusieurs configurations insuffisamment restrictives :

  1. Le manifeste déclarait des permissions qui n'étaient pas nécessaires au fonctionnement attendu de l'application, notamment celles liées à l'enregistrement audio et au stockage externe.
  2. La sauvegarde des données de l'application était initialement autorisée.
  3. La classe `ArbitraryCodeExecution.kt` contenait un mécanisme de chargement dynamique de code externe.
  4. Le Content Provider nécessitait un contrôle plus strict de son exposition, de ses URI, de ses colonnes et de ses paramètres de requête.
  5. Le traitement des Deep Links nécessitait une validation stricte de l'action et des éléments de l'URI.
  6. Les échanges par broadcasts devaient être limités aux actions et composants attendus.
  7. Le service de démonstration ne devait pas nécessiter de capture audio ni d'accès injustifié aux ressources sensibles.

  **Impact :**

  Une exposition excessive des composants Android peut permettre à d'autres applications d'interagir avec des fonctionnalités qui devraient rester internes.

  Le chargement dynamique de code depuis un emplacement externe augmente le risque d'exécution de code non maîtrisé.

  Un Content Provider insuffisamment protégé peut exposer des données ou permettre des opérations non prévues.

  Une validation insuffisante des Deep Links et des Intents peut conduire à l'acceptation de paramètres ou de destinations non autorisés.

  Enfin, les permissions inutiles et les mécanismes de sauvegarde insuffisamment restrictifs augmentent la surface d'exposition de l'application.

- **Preuve avant :**
  - Manifeste initial : `evidence/before/F04/AndroidManifest.xml`
  - Sources initiales : fichiers listés dans la section « Module / fichier / méthode / ligne ».

## Partie B – Volet sécurité ajouté

- **Correction :**

  Plusieurs mesures de sécurisation ont été implémentées sur le manifeste et les composants Android concernés.

  **1. Réduction des permissions**

  Les permissions non nécessaires au fonctionnement corrigé ont été supprimées, notamment :
  - `RECORD_AUDIO`
  - `READ_EXTERNAL_STORAGE`
  - `WRITE_EXTERNAL_STORAGE`

  La permission `QUERY_ALL_PACKAGES` a également été supprimée après le retrait du mécanisme de chargement dynamique de plugins.

  **2. Désactivation de la sauvegarde**

  L'attribut `android:allowBackup` a été défini à `false` afin de désactiver la sauvegarde des données de l'application.

  **3. Suppression du chargement dynamique de code**

  Le mécanisme de chargement dynamique de code externe a été supprimé de `ArbitraryCodeExecution.kt`. La configuration du thème de l'application a été conservée.

  **4. Restriction de l'exposition des composants**

  Les composants internes ont été déclarés avec `android:exported="false"`.

  Les exceptions nécessaires au fonctionnement de l'application ont été conservées :
  - `MainActivity` reste exportée pour permettre le lancement de l'application.
  - `DeepLinkTask` reste exportée pour traiter le Deep Link prévu.

  **5. Restriction du Deep Link**

  Le filtre du Deep Link a été limité aux éléments attendus :
  - Schéma : `allsafe`
  - Hôte : `infosecadventures`
  - Chemin : `/congrats`

  **6. Validation des entrées du Deep Link**

  `DeepLinkTask.java` vérifie l'action et les éléments de l'URI avant de poursuivre le traitement. Les paramètres incorrects ou les destinations non autorisées sont rejetés.

  **7. Sécurisation du Content Provider**

  `DataProvider.java` applique plusieurs contrôles :
  - Validation de l'URI à l'aide du mécanisme de correspondance prévu.
  - Restriction de la projection aux colonnes autorisées.
  - Restriction des colonnes modifiables afin d'empêcher la modification de l'identifiant.
  - Validation de `selection` par une expression régulière restrictive, limitée aux colonnes et opérateurs autorisés.
  - Vérification du nombre de paramètres de sélection.
  - Validation de `sortOrder` avec une liste de colonnes et de directions autorisées.
  - Obligation de fournir une condition pour les opérations de mise à jour et de suppression.

  Ces contrôles limitent les requêtes acceptées par le fournisseur de contenu et réduisent les possibilités d'utilisation de paramètres non prévus.

  **8. Restriction des broadcasts**

  L'envoi de notification utilise un Intent explicite dirigé vers `NoteReceiver`, plutôt qu'une diffusion non ciblée.

  **9. Validation du contenu reçu**

  `NoteReceiver.java` vérifie l'action attendue et le contenu reçu, notamment en limitant la taille de la note.

  **10. Suppression de la synchronisation réseau initiale**

  La logique de synchronisation réseau initiale du traitement de note a été supprimée. Elle reposait sur une destination configurable et un mécanisme d'authentification intégré au code.

  **11. Simplification du service de démonstration**

  Le service a été adapté pour fonctionner comme un service de démonstration, sans capture audio ni écriture de fichiers.

  **12. Utilisation d'Intents explicites pour le service**

  Les opérations de démarrage et d'arrêt utilisent des Intents explicites ciblant le service interne.

  **13. Gestion du cycle de vie**

  L'état des boutons est géré pendant les opérations de démarrage et d'arrêt. Le service est également arrêté à la fermeture du fragment selon le comportement implémenté.

  - Manifeste corrigé : `app/src/main/AndroidManifest.xml`
  - Classe Application corrigée : `app/src/main/java/infosecadventures/allsafe/ArbitraryCodeExecution.kt`
  - Content Provider corrigé : `app/src/main/java/infosecadventures/allsafe/challenges/DataProvider.java`
  - Deep Link corrigé : `app/src/main/java/infosecadventures/allsafe/challenges/DeepLinkTask.java`
  - Receivers concernés : `app/src/main/java/infosecadventures/allsafe/challenges/`
  - Services concernés : `app/src/main/java/infosecadventures/allsafe/challenges/`
  - Layout corrigé : `app/src/main/res/layout/fragment_insecure_service.xml`

- **Commit / PR :**

  - Commit initial de sécurisation F03/F04 : `2516816` — `Harden Android WebView and component security (F03-F04)`.
  - Commit complémentaire DataProvider : `d9cb56f` — `Harden DataProvider query and write validation`.
  - Branche : `integration/F03-F04`.
  - Pull Request : `#3 — Security Hardening — F03 & F04`.
  - La présente mise à jour documentaire doit être enregistrée dans un commit distinct.

- **Pourquoi elle répond au MASVS :**

  Les mesures implémentées répondent principalement à `MASVS-PLATFORM-1`, qui porte sur l'utilisation sécurisée des mécanismes de communication inter-processus (IPC).

  - La restriction des composants exportés limite les interactions externes avec les composants internes.
  - La validation du Deep Link réduit les risques liés aux schémas URL personnalisés et aux paramètres contrôlés par une source externe.
  - L'utilisation d'Intents explicites limite les risques d'interception ou de redirection des communications internes.
  - La validation des URI et des paramètres du Content Provider réduit les possibilités d'opérations non prévues.

  Les contrôles d'accès aux composants contribuent également à l'objectif de `MASVS-AUTH-1`.

  La suppression des permissions inutiles et la désactivation de la sauvegarde renforcent la réduction de la surface d'exposition de l'application.

  Les mesures sont cohérentes avec les faiblesses décrites dans `MASWE-0018`, `MASWE-0029` et `MASWE-0032`.

- **Preuve après :**

  **Captures d'écran :**

  - `evidence/after/F04/01a-manifest-permissions.png`
  - `evidence/after/F04/01b-manifest-components.png`
  - `evidence/after/F04/02-deeplink-authorized.png`
  - `evidence/after/F04/03-deeplink-invalid-key.png`
  - `evidence/after/F04/04-broadcast-notification.png`
  - `evidence/after/F04/05-service-started.png`
  - `evidence/after/F04/06-service-stopped.png`

  **Fichiers sources corrigés :**

  - `evidence/after/F04/AndroidManifest.xml`
  - `evidence/after/F04/ArbitraryCodeExecution.kt`
  - `evidence/after/F04/DataProvider.java`
  - `evidence/after/F04/DeepLinkTask.java`
  - `evidence/after/F04/InsecureBroadcastReceiver.java`
  - `evidence/after/F04/InsecureService.java`
  - `evidence/after/F04/NoteReceiver.java`
  - `evidence/after/F04/RecorderService.java`
  - `evidence/after/F04/fragment_insecure_service.xml`

  **Tests dynamiques réalisés :**

  | Test | Résultat |
  |---|---|
  | Compilation de l'application avec `assembleDebug` | Réussie |
  | Installation et lancement de l'application | Réussis |
  | Résolution du Deep Link autorisé | Réussie |
  | Deep Link avec un paramètre incorrect | Clé rejetée |
  | Deep Link sans paramètre `key` | Message « No key provided! » |
  | Deep Link avec un hôte non autorisé | Non résolu |
  | Broadcast interne et affichage de la notification | Réussis |
  | Démarrage du service de démonstration | Réussi |
  | Arrêt du service de démonstration | Réussi |
  | Vérification des composants et attributs du manifeste fusionné | Réalisée |

  Les résultats correspondent aux comportements observés sur l'émulateur. Ils ne constituent pas une preuve exhaustive de sécurité de tous les composants Android.

- **Limites restantes :**

  - Les validations de `DataProvider.java` sont volontairement restrictives : les conditions de sélection acceptées sont limitées à une seule condition avec un paramètre. Cette restriction peut limiter les requêtes plus complexes si de nouveaux usages sont ajoutés.
  - Les validations de `DataProvider` ont été renforcées dans le commit `d9cb56f`, mais aucun jeu de tests automatisés dédié couvrant directement toutes les branches de validation du fournisseur n'a été exécuté.
  - La clé utilisée par le challenge Deep Link est intégrée aux ressources de l'application. Elle peut donc être extraite de l'APK et ne doit pas être considérée comme un secret de production.
  - Le manifeste fusionné peut contenir des composants déclarés par des bibliothèques tierces. Leur présence et leur configuration doivent être évaluées séparément.
  - Les tests dynamiques réalisés couvrent les scénarios fonctionnels documentés, mais pas toutes les interactions possibles entre applications Android.
  - La vérification de `android:allowBackup="false"` dans le manifeste ne remplace pas un test complet de sauvegarde et de restauration des données sur toutes les versions Android ciblées.
