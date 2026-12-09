

# F04 — Configuration non sécurisée des composants Android



## Composants concernés



- Manifeste : `AndroidManifest.xml`

- Classe Application : `ArbitraryCodeExecution.kt`

- Content Provider : `DataProvider.java`

- Deep Link : `DeepLinkTask.java`

- Broadcast Receiver : `InsecureBroadcastReceiver.java` et `NoteReceiver.java`

- Service : `InsecureService.java` et `RecorderService.java`

- Layout : `fragment_insecure_service.xml`



## Observations de l'audit statique



- Le manifeste déclarait plusieurs permissions qui n'étaient pas nécessaires au fonctionnement corrigé de l'application, notamment les permissions liées à l'enregistrement audio et à l'accès au stockage externe.

- La configuration initiale autorisait la sauvegarde de données de l'application.

- La classe `ArbitraryCodeExecution` contenait un mécanisme de chargement dynamique de code externe.

- Le chargement de code depuis un emplacement externe augmentait les risques d'exécution de code non maîtrisé.

- Le Content Provider nécessitait une restriction de son exposition et une validation des URI et des données reçues.

- Le traitement des Deep Links nécessitait une validation stricte de l'action et des éléments de l'URI.

- Le traitement des broadcasts devait être limité aux actions attendues et aux composants internes.

- Le service de démonstration ne devait pas nécessiter de capture audio ni d'accès injustifié aux ressources sensibles.



## Risques identifiés



L'exposition inutile des composants Android peut permettre à d'autres applications d'interagir avec des fonctionnalités qui devraient rester internes.



Le chargement dynamique de code provenant d'un emplacement externe augmente le risque d'exécution de code non fiable.



Un Content Provider insuffisamment protégé peut exposer des données ou permettre des opérations non prévues.



Un traitement insuffisamment strict des Deep Links et des Intents peut conduire à l'acceptation de paramètres ou de destinations non autorisés.



L'utilisation de permissions non nécessaires augmente la surface d'exposition de l'application.



## Mesures correctives implémentées



1. Suppression des permissions non nécessaires, notamment `RECORD_AUDIO`, `READ_EXTERNAL_STORAGE` et `WRITE_EXTERNAL_STORAGE`.

2. Suppression de `QUERY_ALL_PACKAGES` après retrait du mécanisme de chargement dynamique de plugins.

3. Désactivation de la sauvegarde de l'application avec `android:allowBackup="false"`.

4. Suppression du chargement dynamique de code externe dans `ArbitraryCodeExecution.kt`, tout en conservant la configuration du thème.

5. Restriction de l'exposition des composants internes avec `android:exported="false"`.

6. Conservation de l'exposition de `MainActivity` pour le lancement de l'application et de `DeepLinkTask` pour le traitement du Deep Link prévu.

7. Restriction du filtre Deep Link au schéma `allsafe`, à l'hôte `infosecadventures` et au chemin `/congrats`.

8. Validation de l'action, du schéma, de l'hôte et du chemin dans `DeepLinkTask.java`.

9. Validation des URI, des colonnes autorisées et des données reçues dans `DataProvider.java`.

10. Remplacement du traitement de broadcast par un envoi explicite vers `NoteReceiver`.

11. Vérification de l'action et du contenu reçu dans `NoteReceiver.java`, avec limitation de la taille de la note.

12. Suppression de la synchronisation réseau initiale du traitement de note, qui utilisait une destination configurable et un mécanisme d'authentification intégré au code.

13. Remplacement de la logique de service initiale par un service de démonstration sans capture audio ni écriture de fichiers.

14. Utilisation d'Intents explicites pour démarrer et arrêter le service interne.

15. Gestion de l'état des boutons et arrêt du service à la fermeture du fragment.



## Tests dynamiques réalisés



| Test | Résultat |

|---|---|

| Compilation de l'application avec `assembleDebug` | Réussie |

| Installation et lancement de l'application | Réussis |

| Résolution du Deep Link autorisé | Réussie |

| Ouverture de `DeepLinkTask` avec un paramètre incorrect | Réussie, clé rejetée |

| Ouverture du Deep Link sans paramètre `key` | Message « No key provided! » |

| Résolution d'un Deep Link avec un hôte non autorisé | Non résolue |

| Réception du broadcast interne et affichage de la notification | Réussis |

| Démarrage du service de démonstration | Réussi |

| Arrêt du service de démonstration | Réussi |

| Vérification des composants et attributs du manifeste fusionné | Réalisée |



Les tests dynamiques confirment les comportements observés sur l'émulateur. Ils ne constituent pas une preuve exhaustive de sécurité de tous les composants Android.



## Limites restantes



- Dans `DataProvider.java`, les paramètres `selection` et `sortOrder` ne font pas l'objet d'une validation stricte par liste blanche. Leur utilisation doit être davantage encadrée pour renforcer la sécurité des requêtes.

- La clé utilisée par le challenge Deep Link est intégrée aux ressources de l'application. Elle peut donc être extraite de l'APK et ne doit pas être considérée comme un secret de production.

- Le manifeste fusionné peut contenir des composants déclarés par des bibliothèques tierces. Leur présence doit être évaluée séparément des composants développés dans l'application.

- Les tests réalisés portent sur les scénarios fonctionnels vérifiés et ne couvrent pas toutes les interactions possibles entre applications Android.



## Preuves avant correction



- `evidence/before/F04/AndroidManifest.xml`

- `evidence/before/F04/ArbitraryCodeExecution.kt`

- `evidence/before/F04/DataProvider.java`

- `evidence/before/F04/DeepLinkTask.java`

- `evidence/before/F04/InsecureBroadcastReceiver.java`

- `evidence/before/F04/InsecureService.java`

- `evidence/before/F04/NoteReceiver.java`

- `evidence/before/F04/RecorderService.java`

- `evidence/before/F04/fragment_insecure_service.xml`



## Preuves après correction



### Fichiers sources corrigés



- `evidence/after/F04/AndroidManifest.xml`

- `evidence/after/F04/ArbitraryCodeExecution.kt`

- `evidence/after/F04/DataProvider.java`

- `evidence/after/F04/DeepLinkTask.java`

- `evidence/after/F04/InsecureBroadcastReceiver.java`

- `evidence/after/F04/InsecureService.java`

- `evidence/after/F04/NoteReceiver.java`

- `evidence/after/F04/RecorderService.java`

- `evidence/after/F04/fragment_insecure_service.xml`



## Statut



Corrections implémentées — compilation réussie — application installée sur l'émulateur — tests dynamiques réalisés — preuves sources avant/après constituées.
