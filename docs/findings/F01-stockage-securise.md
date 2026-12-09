# F01 — Stockage non sécurisé des données sensibles

**Responsable :** Salma Maaninou
**Statut :** corrigé / re-testé

## Partie A – Analyse initiale

- **Module / fichier / méthode / ligne :**
  - Fichier : `app/src/main/java/infosecadventures/allsafe/challenges/InsecureSharedPreferences.java`
  - Méthode : `onCreateView()`, listener `register.setOnClickListener()`.
  - Fichier de référence vulnérable : `evidence/F01/before/InsecureSharedPreferences.java`
  - Ligne 39 : `editor.putString("password", password.getText().toString());`

- **MASVS v2 :** MASVS-STORAGE-1
  **MASWE :** MASWE-0001 — Sensitive Data Stored Unencrypted in Private Storage
  **MASTG :** MASTG-TEST-0287 — Runtime Storage of Unencrypted Data via the SharedPreferences API.

- **Description et risque :**

  Le challenge `InsecureSharedPreferences` stockait le nom d'utilisateur et le mot de passe dans un fichier `SharedPreferences` nommé `user`.

  Le mot de passe était enregistré directement en clair à l'aide de l'instruction `editor.putString("password", ...)`.

  L'utilisation de `Context.MODE_PRIVATE` limite l'accès direct au fichier aux autres applications, mais ne chiffre pas automatiquement son contenu. En cas d'accès privilégié à l'appareil ou d'extraction des données de l'application, le mot de passe peut être exposé.

  **Impact :** divulgation d'informations d'authentification et risque de réutilisation du mot de passe sur d'autres services.

- **Preuve avant :**
  - Code vulnérable : `evidence/F01/before/InsecureSharedPreferences.java`
  - Capture du code vulnérable : `evidence/F01/before/captures/F01_code_vulnérable.png`
  - Instruction concernée : ligne 39, stockage du mot de passe en clair.

## Partie B – Volet sécurité ajouté

- **Correction :**

  Le stockage du mot de passe a été supprimé. Seul le nom d'utilisateur est conservé dans `SharedPreferences`.

  L'ancienne clé `password` est explicitement supprimée afin d'éviter qu'une ancienne valeur en clair reste enregistrée. Les champs de mot de passe sont également vidés après l'inscription.

  Extrait du code corrigé :

  ```java
  SharedPreferences preferences =
          requireActivity().getSharedPreferences(
                  "user",
                  Context.MODE_PRIVATE
          );

  SharedPreferences.Editor editor = preferences.edit();

  // Store only the username.
  editor.putString("username", user);

  // Remove any previously stored plaintext password.
  editor.remove("password");

  editor.apply();

  // Clear sensitive values from the input fields.
  password.setText("");
  passwordAgain.setText("");
  ```

  - Fichier corrigé : `app/src/main/java/infosecadventures/allsafe/challenges/InsecureSharedPreferences.java`
  - Ligne 69 : `editor.remove("password");`

- **Commit / PR :**

  - Commit de correction : `0c8d373` — `fix: harden F01 storage and F02 cryptography`
  - Commit documentaire et ajout des preuves : `684fade` — `docs: add F01 and F02 security evidence`
  - Branche : `corrections/F01-F02`

- **Pourquoi elle répond au MASVS :**

  La correction empêche l'enregistrement du mot de passe en clair dans le stockage privé de l'application. Elle supprime également une éventuelle ancienne valeur de la clé `password`.

  Cette mesure répond à l'objectif de protection des données sensibles au repos défini par MASVS-STORAGE-1.

- **Preuve après :**
  - Code corrigé : `evidence/F01/after/InsecureSharedPreferences.java`
  - Fichier de préférences après correction : `evidence/F01/after/user.xml`
  - Captures disponibles :
    - `evidence/F01/after/captures/F01_BUILD SUCCESSFUL.png`
    - `evidence/F01/after/captures/F01_code_corrigé.png`
    - `evidence/F01/after/captures/F01_inscription_corrigee.png`
    - `evidence/F01/after/captures/F01_Vérification de l'absence du mot de passe.png`
    - `evidence/F01/after/captures/F01_im0.png` à `F01_im4.png`

  La vérification après correction consiste à effectuer une inscription, puis à examiner le fichier `user.xml` afin de confirmer que le mot de passe n'y est plus enregistré.

- **Limites restantes :**

  Le nom d'utilisateur reste stocké dans `SharedPreferences`. Cette donnée n'est pas chiffrée, mais elle n'est pas considérée comme un secret d'authentification dans cette correction.

  Cette correction ne met pas en place de mécanisme de stockage sécurisé pour un éventuel mot de passe qui devrait être conservé. Si une telle fonctionnalité devient nécessaire, il faudra utiliser une solution adaptée de protection des secrets, notamment Android Keystore pour protéger les clés de chiffrement.