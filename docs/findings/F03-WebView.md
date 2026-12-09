
# F03 — Configuration non sécurisée de la WebView

## Composants concernés

- Classe : `VulnerableWebView.java`
- Layout : `fragment_vulnerable_web_view.xml`
- Configuration réseau : `network_security_config.xml`

## Observations de l'audit statique

- JavaScript était activé avec `setJavaScriptEnabled(true)`.
- L'accès aux fichiers était activé avec `setAllowFileAccess(true)`.
- Le contenu fourni par l'utilisateur pouvait être chargé avec `loadData()`.
- Les URL étaient chargées après une simple validation syntaxique avec `URLUtil.isValidUrl()`.
- Aucun `addJavascriptInterface()` n'a été identifié dans le code source examiné.
- Le WebViewClient initial ne comportait aucun filtrage personnalisé des URL.
- Le trafic HTTP en clair était autorisé pour le domaine configuré.

## Risques identifiés

Le chargement de contenu HTML non fiable avec JavaScript activé et l'accès aux fichiers autorisé augmente la surface d'exposition de la WebView.

Une validation syntaxique d'URL ne garantit pas la fiabilité de sa destination.

L'absence de contrôle des navigations peut permettre le chargement de destinations non prévues.

## Mesures correctives implémentées

1. Désactivation de JavaScript.
2. Désactivation de l'accès aux fichiers et au contenu.
3. Désactivation des accès depuis les URL `file://`.
4. Interdiction du contenu mixte.
5. Désactivation du DOM Storage.
6. Activation de Safe Browsing sur Android 8 et versions ultérieures.
7. Restriction des URL saisies au protocole HTTPS et au domaine autorisé `infosecadventures.io` et ses sous-domaines.
8. Filtrage des navigations et interception des ressources secondaires non autorisées.
9. Désactivation du trafic HTTP en clair pour le domaine configuré.
10. Arrêt et destruction de la WebView à la fermeture du fragment.

## Tests dynamiques réalisés

| Test | Résultat |
|---|---|
| Affichage du contenu HTML statique | Réussi |
| Exécution du JavaScript | Bloquée |
| URL HTTPS vers un domaine non autorisé | Rejetée |
| URL HTTP saisie | Rejetée |
| URL `file://` saisie | Rejetée |
| Navigation vers un domaine externe depuis un lien HTML | Bloquée |

Les tests confirment le comportement observé dans l'émulateur. Ils ne constituent pas une preuve exhaustive de résistance à tous les scénarios de navigation ou de redirection.

## Preuves avant correction

- `evidence/before/F03/VulnerableWebView.java`
- `evidence/before/F03/fragment_vulnerable_web_view.xml`
- `evidence/before/F03/network_security_config.xml`

## Preuves après correction

### Captures d'écran

- `evidence/after/F03/01-hardened-webview.png`
- `evidence/after/F03/02-html-static.png`
- `evidence/after/F03/03-javascript-disabled.png`
- `evidence/after/F03/04-external-url-blocked.png`
- `evidence/after/F03/05-external-link-blocked.png`
- `evidence/after/F03/06-network-security-config.png`

### Fichiers sources corrigés

- `evidence/after/F03/VulnerableWebView.java`
- `evidence/after/F03/fragment_vulnerable_web_view.xml`
- `evidence/after/F03/network_security_config.xml`

## Statut

Correction implémentée — compilation réussie — application installée sur l'émulateur — tests dynamiques réalisés — preuves avant/après constituées.
