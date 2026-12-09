# F03 — Configuration non sécurisée de la WebView

**Responsable :** MOUMNI SALMA
**Statut :** corrigé / re-testé

## Partie A – Analyse initiale

- **Module / fichier / méthode / ligne :**
  - Classe : `VulnerableWebView.java`
  - Layout : `fragment_vulnerable_web_view.xml`
  - Configuration réseau : `network_security_config.xml`
  - Méthodes et paramètres concernés : configuration de `WebSettings`, chargement du contenu HTML avec `loadData()` et gestion des navigations avec `WebViewClient`.
  - Fichiers de référence vulnérables :
    - `evidence/before/F03/VulnerableWebView.java`
    - `evidence/before/F03/fragment_vulnerable_web_view.xml`
    - `evidence/before/F03/network_security_config.xml`

- **MASVS v2 :**
  - `MASVS-PLATFORM-2` — The app uses WebViews securely.
  - `MASVS-NETWORK-1` — The app encrypts all network traffic.

  **MASWE :**
  - `MASWE-0034` — WebViews Allow Access to Local Resources with Untrusted Content.
  - `MASWE-0035` — WebViews Loading Untrusted Content.
  - `MASWE-0026` — Network Traffic Not Encrypted.

  **MASTG :**
  - `MASTG-TEST-0250` — References to Content Provider Access in WebViews.
  - `MASTG-TEST-0252` — References to Local File Access in WebViews.
  - `MASTG-TEST-0235` — Android App Configurations Allowing Cleartext Traffic.

  Ces références correspondent aux catégories de faiblesses et aux vérifications pertinentes. Leur présence dans ce rapport ne signifie pas que toutes les procédures MASTG ont été exécutées intégralement.

- **Description et risque :**

  L'audit statique du composant `VulnerableWebView` a mis en évidence plusieurs configurations insuffisamment restrictives :

  1. JavaScript était activé avec `setJavaScriptEnabled(true)`.
  2. L'accès aux fichiers était activé avec `setAllowFileAccess(true)`.
  3. Le contenu fourni par l'utilisateur pouvait être chargé avec `loadData()`.
  4. Les URL étaient chargées après une simple validation syntaxique avec `URLUtil.isValidUrl()`.
  5. Aucun `addJavascriptInterface()` n'a été identifié dans le code source examiné.
  6. Le `WebViewClient` initial ne comportait aucun filtrage personnalisé des URL.
  7. Le trafic HTTP en clair était autorisé pour le domaine configuré.

  **Impact :**

  Le chargement de contenu HTML non fiable avec JavaScript activé et l'accès aux ressources locales augmentent la surface d'exposition de la WebView.

  Une validation syntaxique d'URL ne garantit pas que sa destination est autorisée ou fiable.

  L'absence de contrôle des navigations peut également permettre le chargement de destinations non prévues.

  Enfin, l'autorisation du trafic HTTP en clair expose les communications concernées à des risques d'interception et de modification.

- **Preuve avant :**
  - Code vulnérable : `evidence/before/F03/VulnerableWebView.java`
  - Layout vulnérable : `evidence/before/F03/fragment_vulnerable_web_view.xml`
  - Configuration réseau initiale : `evidence/before/F03/network_security_config.xml`

## Partie B – Volet sécurité ajouté

- **Correction :**

  Plusieurs mesures de sécurisation ont été implémentées dans `VulnerableWebView.java` et dans la configuration réseau de l'application.

  **1. Désactivation de JavaScript**

  JavaScript est désactivé afin de limiter l'exécution de scripts dans la WebView.

  **2. Désactivation des accès aux ressources locales**

  Les accès aux fichiers et au contenu sont désactivés. Les accès depuis les URL `file://` sont également interdits.

  **3. Interdiction du contenu mixte**

  Le chargement de ressources HTTP depuis une page HTTPS est interdit.

  **4. Désactivation du DOM Storage**

  Le stockage DOM est désactivé afin de limiter les mécanismes de stockage accessibles depuis la WebView.

  **5. Activation de Safe Browsing**

  Safe Browsing est activé sur Android 8 et les versions ultérieures.

  **6. Restriction des destinations autorisées**

  Les URL saisies doivent utiliser HTTPS et appartenir au domaine autorisé `infosecadventures.io` ou à l'un de ses sous-domaines.

  **7. Filtrage des navigations**

  Les navigations sont contrôlées et les destinations non autorisées sont rejetées.

  **8. Filtrage des ressources secondaires**

  Les ressources secondaires provenant de destinations non autorisées sont également filtrées.

  **9. Désactivation du trafic HTTP en clair**

  La configuration `network_security_config.xml` interdit le trafic HTTP en clair pour le domaine configuré.

  **10. Nettoyage de la WebView**

  La WebView est arrêtée et détruite lors de la fermeture du fragment afin de libérer ses ressources.

  - Fichier corrigé : `app/src/main/java/infosecadventures/allsafe/challenges/VulnerableWebView.java`
  - Layout corrigé : `app/src/main/res/layout/fragment_vulnerable_web_view.xml`
  - Configuration réseau corrigée : `app/src/main/res/xml/network_security_config.xml`

- **Commit / PR :**

  - Commit de sécurisation F03/F04 : `2516816` — `Harden Android WebView and component security (F03-F04)`.
  - Branche : `integration/F03-F04`.
  - Pull Request : `#3 — Security Hardening — F03 & F04`.
  - La présente mise à jour documentaire reste à enregistrer dans un commit distinct.

- **Pourquoi elle répond au MASVS :**

  Les mesures implémentées répondent principalement aux objectifs de sécurité de `MASVS-PLATFORM-2`.

  - La désactivation de JavaScript et des accès aux fichiers et au contenu réduit les possibilités d'interaction entre le contenu Web et les ressources locales de l'application.
  - Le filtrage des URL et des navigations limite le chargement de contenus provenant de destinations non autorisées.
  - L'interdiction du contenu mixte contribue à empêcher le chargement de ressources non sécurisées dans un contexte HTTPS.
  - Safe Browsing ajoute une protection complémentaire contre certaines destinations dangereuses.

  La configuration réseau restrictive répond également à l'objectif de `MASVS-NETWORK-1`, relatif à la protection des communications réseau.

  Ces mesures correspondent aux objectifs décrits dans `MASWE-0034`, `MASWE-0035` et `MASWE-0026`.

- **Preuve après :**

  **Captures d'écran :**

  - `evidence/after/F03/01-hardened-webview.png`
  - `evidence/after/F03/02-html-static.png`
  - `evidence/after/F03/03-javascript-disabled.png`
  - `evidence/after/F03/04-external-url-blocked.png`
  - `evidence/after/F03/05-external-link-blocked.png`
  - `evidence/after/F03/06-network-security-config.png`

  **Fichiers sources corrigés :**

  - `evidence/after/F03/VulnerableWebView.java`
  - `evidence/after/F03/fragment_vulnerable_web_view.xml`
  - `evidence/after/F03/network_security_config.xml`

  **Tests dynamiques réalisés :**

  | Test | Résultat |
  |---|---|
  | Affichage du contenu HTML statique | Réussi |
  | Exécution du JavaScript | Bloquée |
  | URL HTTPS vers un domaine non autorisé | Rejetée |
  | URL HTTP saisie | Rejetée |
  | URL `file://` saisie | Rejetée |
  | Navigation vers un domaine externe depuis un lien HTML | Bloquée |

  Les résultats correspondent aux comportements observés dans l'émulateur. Ils ne constituent pas une preuve exhaustive de résistance à tous les scénarios de navigation ou de redirection.

- **Limites restantes :**

  - Les tests dynamiques réalisés couvrent les scénarios documentés, mais ne constituent pas une validation exhaustive de toutes les possibilités de navigation et de redirection.
  - Le chargement de contenu HTML statique a été vérifié. Le traitement de toutes les formes possibles de contenu HTML arbitraire ou non fiable n'a pas été couvert exhaustivement.
  - Aucun `addJavascriptInterface()` n'a été identifié dans le code source examiné. Cette observation porte sur le périmètre analysé.
  - Safe Browsing est activé uniquement sur Android 8 et les versions ultérieures.
  - Le comportement de certaines protections réseau peut varier selon la version Android. La compatibilité avec les versions ciblées doit être prise en compte lors de la validation.
