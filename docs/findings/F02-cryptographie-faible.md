# F02 — Utilisation de mécanismes cryptographiques faibles

**Responsable :** Salma Maaninou
**Statut :** corrigé / re-testé

## Partie A – Analyse initiale

- **Module / fichier / méthode / ligne :**
  - Fichier : `app/src/main/java/infosecadventures/allsafe/challenges/WeakCryptography.java`
  - Fichier de référence vulnérable : `evidence/F02/before/WeakCryptography.java`
  - Ligne 30 : clé AES codée en dur.
  - Ligne 35 : utilisation du mode `AES/ECB/PKCS5PADDING`.
  - Ligne 53 : utilisation de `MD5`.
  - Ligne 64 : utilisation de `new Random()`.

- **MASVS v2 :**
  - MASVS-CRYPTO-1 — Cryptographic Best Practices.
  - MASVS-CRYPTO-2 — Cryptographic Key Management.

  **MASWE :**
  - MASWE-0003 — Cryptographic Keys Stored Outside of Platform Keystore.
  - MASWE-0007 — Improper Encryption.
  - MASWE-0008 — Improper Hashing.
  - MASWE-0012 — Improper Random Number Generation.

  **MASTG :**
  - MASTG-TEST-0212 — Use of Hardcoded Cryptographic Keys in Code (Android).
  - MASTG-TEST-0221 — Broken Symmetric Encryption Algorithms (Android).
  - MASTG-TEST-0232 — Broken Symmetric Encryption Modes (Android).
  - MASTG-TEST-0204 — Insecure Random API Usage (Android).

- **Description et risque :**

  Le challenge `WeakCryptography` présentait plusieurs mauvaises pratiques cryptographiques :

  1. Une clé AES était directement codée en dur dans le code source (`KEY`).
  2. Le chiffrement utilisait le mode AES-ECB, qui ne fournit pas de protection adaptée contre l'analyse des motifs dans les données chiffrées.
  3. L'algorithme MD5 était utilisé pour le hachage, alors qu'il est considéré comme cryptographiquement faible.
  4. La classe `java.util.Random` était utilisée pour générer des nombres pseudo-aléatoires, sans garantie adaptée aux usages de sécurité.

  **Impact :** exposition potentielle de la clé cryptographique, affaiblissement de la confidentialité des données chiffrées et prévisibilité des valeurs pseudo-aléatoires.

- **Preuve avant :**
  - Code vulnérable : `evidence/F02/before/WeakCryptography.java`
  - Captures :
    - `evidence/F02/before/captures/F02_1 Clé AES codée en dur.png`
    - `evidence/F02/before/captures/F02_2_Utilisation du chiffrement AES en mode ECB.png`
    - `evidence/F02/before/captures/F02_3_Utilisation de MD5.png`
    - `evidence/F02/before/captures/F02_4_Utilisation de Random().png`

## Partie B – Volet sécurité ajouté

- **Correction :**

  Plusieurs modifications ont été apportées à `WeakCryptography.java` :

  **1. Gestion sécurisée de la clé AES**

  La clé codée en dur a été supprimée. Une clé AES est désormais générée et conservée dans Android Keystore, à l'aide de `KeyStore`, `KeyGenerator` et `KeyGenParameterSpec`.

  Méthode concernée : `getSecretKey()`.

  **2. Chiffrement AES-GCM**

  Le mode AES-ECB a été remplacé par `AES/GCM/NoPadding`.

  Un vecteur d'initialisation (IV) est généré pour le chiffrement et conservé avec le texte chiffré afin de permettre le déchiffrement.

  Méthodes concernées : `encrypt(String value)` et `decrypt(String encryptedValue)`.

  **3. Remplacement de MD5 par SHA-256**

  L'algorithme MD5 a été remplacé par SHA-256 pour améliorer la robustesse du hachage utilisé dans le challenge.

  Méthode concernée : `sha256Hash(String text)`.

  **4. Remplacement de Random par SecureRandom**

  La classe `java.util.Random` a été remplacée par `java.security.SecureRandom` pour générer des valeurs pseudo-aléatoires adaptées aux usages de sécurité.

  Méthode concernée : `randomNumber()`.

  Extraits représentatifs du code corrigé :

  ```java
  KeyStore keyStore = KeyStore.getInstance("AndroidKeyStore");
  ```

  ```java
  Cipher.getInstance("AES/GCM/NoPadding");
  ```

  ```java
  MessageDigest.getInstance("SHA-256");
  ```

  ```java
  SecureRandom secureRandom = new SecureRandom();
  ```

  - Fichier corrigé : `app/src/main/java/infosecadventures/allsafe/challenges/WeakCryptography.java`
  - Lignes repérées dans la version corrigée :
    - Ligne 43 : `getSecretKey()`.
    - Ligne 88 : initialisation du chiffrement AES-GCM.
    - Ligne 140 : initialisation du déchiffrement AES-GCM.
    - Ligne 170 : utilisation de SHA-256.
    - Ligne 198 : utilisation de SecureRandom.

- **Commit / PR :**

  - Commit de correction : `0c8d373` — `fix: harden F01 storage and F02 cryptography`
  - Commit documentaire et ajout des preuves : `684fade` — `docs: add F01 and F02 security evidence`
  - Branche : `corrections/F01-F02`

- **Pourquoi elle répond au MASVS :**

  La correction applique des mécanismes cryptographiques plus robustes et améliore la gestion des clés :

  - Android Keystore protège la clé AES en évitant son stockage direct dans le code source.
  - AES-GCM fournit un chiffrement authentifié, contrairement au mode ECB.
  - SHA-256 remplace l'algorithme MD5 dans le challenge.
  - SecureRandom fournit une génération pseudo-aléatoire adaptée aux usages de sécurité.

  Ces changements répondent aux objectifs de bonnes pratiques cryptographiques et de gestion des clés définis par MASVS-CRYPTO-1 et MASVS-CRYPTO-2.

- **Preuve après :**
  - Code corrigé : `evidence/F02/after/WeakCryptography.java`
  - Captures :
    - `evidence/F02/after/captures/F02_5_correction_Android Keystore.png`
    - `evidence/F02/after/captures/F02_6_correction_Chiffrement AES-GCM.png`
    - `evidence/F02/after/captures/F02_8_correction_SecureRandom.png`
    - `evidence/F02/after/captures/F02_correction_Hachage SHA-256.png`
    - `evidence/F02/after/captures/f02_dechiffrement.png`
    - `evidence/F02/after/captures/F02_BUILD SUCCESSFUL.png`
    - `evidence/F02/after/captures/f02_im5.png` à `f02_im9.png`

  Les captures permettent de présenter les modifications du code, la compilation et les opérations de chiffrement et de déchiffrement du challenge.

- **Limites restantes :**

  Android Keystore ne garantit pas systématiquement que la clé est protégée par un composant matériel : cela dépend de l'appareil et de son implémentation.

  AES-GCM exige un IV unique pour chaque opération de chiffrement avec une même clé. Cette exigence doit être respectée pour éviter de compromettre la sécurité du chiffrement.

  SHA-256 est un algorithme de hachage général et ne doit pas être utilisé seul pour stocker des mots de passe. Un mécanisme spécialisé tel qu'Argon2id, scrypt ou PBKDF2 avec un sel unique serait nécessaire pour cette finalité.