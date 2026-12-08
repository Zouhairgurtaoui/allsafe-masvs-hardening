# F02 — Utilisation de mécanismes cryptographiques faibles



## 1. Identification de la vulnérabilité



- **Identifiant :** F02

- **Nom :** Utilisation de mécanismes cryptographiques faibles

- **Composant concerné :** `WeakCryptography.java`

- **Catégorie :** Cryptographie et gestion des clés

- **Références OWASP MASVS :** MASVS-CRYPTO



## 2. Analyse initiale



### 2.1 Description



L'analyse du code initial de l'application Allsafe a permis d'identifier plusieurs mauvaises pratiques cryptographiques susceptibles de compromettre la confidentialité et l'intégrité des données.



Les faiblesses identifiées sont :



- Utilisation d'une clé AES codée directement dans le code source.

- Utilisation du mode AES-ECB, qui ne garantit pas une protection suffisante des motifs des données.

- Utilisation de MD5, un algorithme de hachage cryptographiquement obsolète.

- Utilisation de `Random()` pour la génération de valeurs aléatoires destinées à des opérations sensibles.



Ces pratiques exposent les données à différents risques liés à la faiblesse du chiffrement et à la gestion des clés.



### 2.2 Localisation dans le code



Fichier concerné :



`app/src/main/java/infosecadventures/allsafe/challenges/WeakCryptography.java`



Code vulnérable conservé dans :



`evidence/F02/before/WeakCryptography.java`



### 2.3 Preuves avant correction



Les captures du code initial sont disponibles dans :



`evidence/F02/before/captures/`



Elles illustrent notamment la clé AES codée en dur, le mode ECB, MD5 et l'utilisation de Random().



## 3. Volet sécurité ajouté



### 3.1 Corrections apportées



Le mécanisme cryptographique a été renforcé à travers plusieurs modifications :



- **Android Keystore :** protection et gestion sécurisée de la clé cryptographique.

- **AES-GCM :** remplacement du mode ECB par un mode de chiffrement authentifié.

- **SHA-256 :** remplacement de MD5 par un algorithme de hachage plus robuste.

- **SecureRandom :** utilisation d'un générateur cryptographiquement sécurisé pour les valeurs aléatoires.



Ces modifications permettent d'améliorer la confidentialité et l'intégrité des données ainsi que la protection des clés cryptographiques.

L'IV utilisé par AES-GCM est généré automatiquement lors de l'initialisation du chiffrement. Il est ensuite associé aux données chiffrées afin de permettre leur déchiffrement.

La méthode `randomNumber()` utilise séparément `SecureRandom` pour générer des valeurs aléatoires.

### 3.2 Localisation du code corrigé



Code corrigé conservé dans :



`evidence/F02/after/WeakCryptography.java`



### 3.3 Vérifications réalisées



Les preuves disponibles documentent notamment :



- La compilation réussie de l'application.

- Le fonctionnement du chiffrement AES-GCM.

- Le déchiffrement des données.

- Les traces techniques associées dans Logcat.

- L'utilisation des mécanismes cryptographiques corrigés.



### 3.4 Preuves après correction



Les captures et traces sont disponibles dans :



`evidence/F02/after/captures/`



Elles comprennent notamment les preuves relatives à Android Keystore, AES-GCM, SHA-256, SecureRandom et au déchiffrement.



## 4. Conclusion



La correction F02 remplace les pratiques cryptographiques faibles identifiées dans le code initial par des mécanismes plus robustes.



Les modifications apportées renforcent la protection des clés, la confidentialité et l'intégrité des données traitées par l'application Allsafe.


