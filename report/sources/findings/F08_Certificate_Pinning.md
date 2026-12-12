# F08 – Certificate Pinning

Audit et durcissement de l'application Android AllSafe · OWASP MASVS v2 · 12/12/2026

## Fiche du constat

Le pinning du challenge Certificate Pinning ne protège pas : les empreintes ne sont pas fixées dans le code, l'application les apprend à l'exécution à partir du certificat qu'elle reçoit.

**Constat :** Une faiblesse de certificate pinning a été identifiée dans l'écran Certificate Pinning de l'application AllSafe.

**Cause :** La méthode `extractPeerCertificateChain()` envoie d'abord une requête avec une empreinte volontairement invalide (`INVALID_HASH`). Elle lit ensuite, dans le message d'erreur, les empreintes sha256 de la chaîne réellement reçue, puis les ajoute au `CertificatePinner` avec `certificatePinner.add("httpbin.io", hash)`.

**Exploitation :** Un test réalisé sur l'émulateur Android montre que la requête vers `https://httpbin.io/json` aboutit (« Successful connection over HTTPS! »). L'application épingle la chaîne qu'on lui présente : derrière un proxy d'interception dont la CA est installée, c'est la chaîne du proxy qui serait épinglée.

**Impact :** Interception et modification possibles du trafic HTTPS (attaque de l'homme du milieu) et divulgation des données échangées avec le serveur.

- **MASVS Category :** MASVS-NETWORK
- **MASVS Control :** MASVS-NETWORK-2
- **CWE :** CWE-295 (Improper Certificate Validation)
- **Vulnerability :** Certificate pinning contournable (empreintes apprises à l'exécution)
- **Remediation :** Empreintes fixées dans le code, certificat feuille et certificat intermédiaire de secours.

## Analyse statique du code vulnérable

Le fichier `CertificatePinning.java` ne contient aucune empreinte valide : seule une empreinte factice, `INVALID_HASH`, est présente. La vraie empreinte est récupérée au moment de la connexion, en quatre étapes :

1. `extractPeerCertificateChain()` crée un `OkHttpClient` dont le `CertificatePinner` épingle `httpbin.io` sur `INVALID_HASH` (`sha256/AAAA…=`).
2. La requête vers `https://httpbin.io/json` échoue donc forcément. `onFailure()` récupère le message d'erreur, qui liste la chaîne de certificats reçue (« Peer certificate chain »).
3. Ligne 108 : chaque ligne qui commence par `sha256` et qui diffère de `INVALID_HASH` est gardée comme empreinte.
4. Ligne 50 : ces empreintes sont ajoutées au pinner avec `certificatePinner.add("httpbin.io", hash)`, puis la requête réelle est envoyée.

Le pin est donc une copie de ce que le réseau présente au premier échange. Il ne peut pas détecter un certificat substitué, ce qui est pourtant le rôle du pinning.

![Code extractPeerCertificateChain avec INVALID_HASH](../../figures/F08/fig1_extract_chain.png)

*Figure 1 – `extractPeerCertificateChain()` : épinglage sur `INVALID_HASH` pour provoquer l'échec et lire la chaîne reçue.*

![Résultat findstr dans CertificatePinning.java](../../figures/F08/fig2_findstr.png)

*Figure 2 – Recherche `findstr` dans `CertificatePinning.java` : `INVALID_HASH` (l. 32), appel de la méthode (l. 42), ajout dynamique du pin (l. 50) et filtrage des empreintes (l. 108).*

## Test sur émulateur avant correction

Avant correction, la requête HTTPS aboutit : l'application accepte la chaîne reçue, puisqu'elle vient de l'épingler elle-même.

Environnement : émulateur Pixel 6 (API 34), module Certificate Pinning (Challenge 10, niveau HARD), bouton SEND REQUEST.

1. Ouvrir le module Certificate Pinning depuis le menu d'AllSafe.
2. Appuyer sur SEND REQUEST.
3. Résultat : le message « Successful connection over HTTPS! » s'affiche.

Ce succès ne prouve pas que le serveur est le bon. Il montre seulement que le pin a été construit à partir de la chaîne présentée pendant ce même échange.

![Menu AllSafe, module Certificate Pinning](../../figures/F08/fig3_menu.png)

*Figure 3 – Menu d'AllSafe : accès au module Certificate Pinning.*

![Avant correction : Successful connection over HTTPS](../../figures/F08/fig4_avant_success.png)

*Figure 4 – Avant correction : « Successful connection over HTTPS! ».*

## Correction appliquée

Les deux empreintes de `httpbin.io` sont maintenant écrites dans le code, et le pinner ne dépend plus de ce que le réseau renvoie.

| Avant | Après | Pourquoi |
| --- | --- | --- |
| Empreinte factice `INVALID_HASH` | `HTTPBIN_LEAF_PIN = sha256/G+QSw0qJuwUD7UqjInOR+MY5s8BVHgu1BuxjH6UvFx8=` | La référence est connue avant toute connexion |
| Empreintes lues dans le message d'erreur | `HTTPBIN_INTERMEDIATE_PIN = sha256/DxH4tt40L+eduF6szpY6TONlxhZhBd+pJ9wbHlQ2fuw=` | Pin de secours si le certificat feuille est renouvelé |
| `certificatePinner.add("httpbin.io", hash)` dynamique | `.add("httpbin.io", HTTPBIN_LEAF_PIN, HTTPBIN_INTERMEDIATE_PIN)` | Une chaîne qui ne contient aucune des deux empreintes est refusée |

![Constantes HTTPBIN_LEAF_PIN et HTTPBIN_INTERMEDIATE_PIN](../../figures/F08/fig5_pins.png)

*Figure 5 – Après correction : empreintes du certificat feuille et du certificat intermédiaire déclarées en constantes.*

![CertificatePinner avec les deux empreintes fixes](../../figures/F08/fig6_pinner.png)

*Figure 6 – Après correction : `CertificatePinner` construit avec les deux empreintes fixes.*

## Vérification après correction

Après correction, la même action est refusée : OkHttp affiche « Certificate pinning failure! » suivi de la chaîne reçue (« Peer certificate chain »).

La chaîne présentée ne contient ni l'empreinte du certificat feuille ni celle du certificat intermédiaire. La connexion est donc coupée avant tout échange de données, ce qui est le comportement attendu face à un certificat non épinglé.

À préciser : la condition exacte du test (proxy d'interception actif ou connexion directe à `httpbin.io`).

![Après correction : Certificate pinning failure](../../figures/F08/fig7_apres_failure.png)

*Figure 7 – Après correction : « Certificate pinning failure! Peer certificate chain: … ».*

## Limites et recommandations

La correction ferme le contournement observé, mais elle demande un suivi des certificats de `httpbin.io`.

- **Renouvellement :** si `httpbin.io` change de clé feuille et d'autorité intermédiaire en même temps, l'application refusera aussi le vrai serveur. Il faut alors publier une mise à jour avec les nouvelles empreintes.
- **Configuration déclarative :** le même pinning peut être déclaré dans `network_security_config.xml` (`pin-set` avec date d'expiration), en plus du `CertificatePinner` d'OkHttp.
- **Contournement dynamique :** comme l'indique l'énoncé du challenge, Frida ou un APK repatché peuvent toujours désactiver le pinning sur un appareil contrôlé par l'attaquant. Le pinning protège l'utilisateur légitime, pas l'application contre son propre utilisateur.
