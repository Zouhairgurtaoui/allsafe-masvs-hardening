# F05 – Injection SQL dans le mécanisme d'authentification

Application AllSafe – projet *allsafe-masvs-hardening*

## Fiche récapitulative

| Champ | Valeur |
|---|---|
| Identifiant | F05 |
| Vulnérabilité | Injection SQL (SQL Injection) |
| Composant | `app/src/main/java/infosecadventures/allsafe/challenges/SQLInjection.kt` |
| Catégorie MASVS | MASVS-CODE |
| Contrôle MASVS | MASVS-CODE-4 – l'application valide et assainit toutes les entrées non fiables |
| CWE | CWE-89 – Improper Neutralization of Special Elements used in an SQL Command |
| OWASP Mobile Top 10 (2024) | M4 – Insufficient Input/Output Validation |
| Sévérité | Moyenne – CVSS 3.1 : 6.8 (`AV:L/AC:L/PR:N/UI:N/S:U/C:H/I:L/A:N`) |
| Remédiation | Requête SQL paramétrée, sélection limitée à la colonne `id`, suppression de l'affichage des données |
| Statut | Corrigée – correction vérifiée par retest |

## Sommaire

1. [Constat](#1-constat)
2. [Environnement de test](#2-environnement-de-test)
3. [Localisation du code vulnérable](#3-localisation-du-code-vulnérable)
4. [Cause](#4-cause)
5. [Exploitation (avant correction)](#5-exploitation-avant-correction)
6. [Impact](#6-impact)
7. [Correction](#7-correction)
8. [Retest](#8-retest)
9. [Risques résiduels et recommandations](#9-risques-résiduels-et-recommandations)
10. [Conclusion](#10-conclusion)

## 1. Constat

Une vulnérabilité d'injection SQL a été identifiée dans le mécanisme d'authentification du challenge « SQL Injection » de l'application AllSafe. Les valeurs saisies dans le formulaire de connexion sont insérées telles quelles dans la requête SQL exécutée sur la base SQLite locale. Un utilisateur peut donc modifier la logique de la requête et se connecter sans connaître de mot de passe valide.

## 2. Environnement de test

Les tests ont été réalisés sur un émulateur Android lancé depuis Android Studio, à partir du dépôt local du projet sur la branche `main`.

![Android Studio et émulateurs Android](../../figures/F05/fig01-android-studio-emulateurs.png)

*Figure 1 : Android Studio et émulateurs Android utilisés pour les tests*

![Accès au dossier du projet](../../figures/F05/fig02a-cd-projet.png)
![git status](../../figures/F05/fig02b-git-status.png)
![git branch](../../figures/F05/fig02c-git-branch.png)

*Figure 2 : Dépôt du projet : état du dépôt et branche main avant correction*

## 3. Localisation du code vulnérable

Le fichier source du challenge a été localisé dans l'arborescence du projet, puis son contenu a été affiché pour identifier la requête de connexion.

![Recherche des fichiers SQLInjection](../../figures/F05/fig03-recherche-sqlinjection.png)

*Figure 3 : Recherche des fichiers liés au challenge SQLInjection*

![Affichage de SQLInjection.kt](../../figures/F05/fig04a-type-sqlinjection.png)
![Requête vulnérable](../../figures/F05/fig04b-requete-vulnerable.png)

*Figure 4 : Requête SQL vulnérable dans SQLInjection.kt*

![Code avant correction](../../figures/F05/fig05-code-avant-correction.png)

*Figure 5 : Gestionnaire du bouton de connexion avant correction*

## 4. Cause

La méthode `rawQuery()` reçoit une requête construite par concaténation de chaînes, sans paramètre lié :

```kotlin
login.setOnClickListener {
    val cursor: Cursor = db.rawQuery("select * from user where username = '"
        + username.text.toString() + "' and password = '"
        + md5(password.text.toString()) + "'", null)
    val data = StringBuilder()
    if (cursor.count > 0) {
        cursor.moveToFirst()
        do {
            val user = cursor.getString(1)
            val pass = cursor.getString(2)
            data.append("User: $user \nPass: $pass\n")
        } while (cursor.moveToNext())
    }
    cursor.close()
    Toast.makeText(context, data, Toast.LENGTH_LONG).show()
}
```

Trois défauts se cumulent dans ce code :

- le nom d'utilisateur saisi est inséré dans la requête sans neutralisation, ce qui permet d'en modifier la structure ;
- la requête utilise `select *` et renvoie toutes les colonnes de la table `user`, y compris l'empreinte du mot de passe ;
- le résultat est parcouru ligne par ligne et le nom d'utilisateur et l'empreinte de chaque ligne sont affichés dans un Toast, y compris lors d'une connexion normale.

## 5. Exploitation (avant correction)

### 5.1 Comportement normal

Avec un compte valide (`admin`), l'application affiche déjà le nom d'utilisateur et l'empreinte MD5 du mot de passe dans le Toast de confirmation.

<p align="center">
  <img src="../../figures/F05/fig06a-menu-allsafe.png" height="420" alt="Menu AllSafe">
  <img src="../../figures/F05/fig06b-ecran-connexion.png" height="420" alt="Écran de connexion">
  <img src="../../figures/F05/fig06c-connexion-normale-hash.png" height="420" alt="Connexion normale avec affichage de l'empreinte">
</p>

*Figure 6 : Menu de l'application, écran de connexion et connexion normale avec le compte admin*

### 5.2 Injection SQL

La charge suivante a été saisie dans le champ Username, avec un mot de passe quelconque :

```text
' OR '1'='1' --
```

La requête exécutée devient :

```sql
select * from user where username = '' OR '1'='1' --' and password = '…'
```

La condition `'1'='1'` est toujours vraie et `--` transforme la vérification du mot de passe en commentaire. La requête renvoie donc toutes les lignes de la table `user`, et l'application affiche le nom d'utilisateur et l'empreinte MD5 de chaque ligne renvoyée (la capture montre l'enregistrement `admin`).

<p align="center">
  <img src="../../figures/F05/fig07a-saisie-payload.png" height="420" alt="Saisie de la charge d'injection">
  <img src="../../figures/F05/fig07b-resultat-injection.png" height="420" alt="Résultat de l'injection">
</p>

*Figure 7 : Saisie de la charge d'injection et résultat : authentification contournée et empreinte affichée*

## 6. Impact

- Contournement de l'authentification sans connaître aucun mot de passe.
- Divulgation des noms d'utilisateur et des empreintes de mots de passe stockés dans la base SQLite locale.
- Les empreintes divulguées sont des MD5 non salés, faciles à retrouver dans des tables publiques : l'empreinte `21232f297a57a5a5743894a0e4a801fc` correspond par exemple au mot de passe « admin ».

## 7. Correction

Le gestionnaire du bouton de connexion a été réécrit dans `SQLInjection.kt`. La correction apporte trois changements :

- **Requête paramétrée** : les valeurs saisies sont passées dans `selectionArgs` via les marqueurs `?`, et SQLite les traite comme des données, jamais comme du code SQL.
- **Données minimales** : la requête ne sélectionne plus que la colonne `id`, au lieu de `select *`.
- **Plus de divulgation** : l'application n'affiche plus les noms d'utilisateur ni les empreintes, seulement « Authentification réussie » ou « Identifiants incorrects ». Ce message générique n'indique pas lequel des deux champs est erroné. Le curseur est fermé automatiquement par `cursor.use { }`.

```kotlin
login.setOnClickListener {

    val enteredUsername = username.text.toString().trim()
    val enteredPassword = md5(password.text.toString())

    val cursor: Cursor = db.rawQuery(
        "SELECT id FROM user WHERE username = ? AND password = ?",
        arrayOf(enteredUsername, enteredPassword)
    )

    val isAuthenticated = cursor.use {
        it.moveToFirst()
    }

    val message = if (isAuthenticated) {
        "Authentification réussie"
    } else {
        "Identifiants incorrects"
    }

    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}
```

![Code après correction](../../figures/F05/fig08-code-apres-correction.png)

*Figure 8 : Gestionnaire du bouton de connexion après correction*

L'application a ensuite été recompilée puis réinstallée sur l'émulateur.

![Build successful](../../figures/F05/fig09a-build-successful.png)
![adb install](../../figures/F05/fig09b-adb-install.png)

*Figure 9 : Compilation réussie et installation de l'APK corrigé*

## 8. Retest

| Test | Saisie | Résultat attendu | Résultat obtenu |
|---|---|---|---|
| Test 1 | Compte valide : `admin` et son mot de passe | Authentification réussie | Authentification réussie – conforme |
| Test 2 | Username : `' OR '1'='1' --`, mot de passe quelconque | Identifiants incorrects | Identifiants incorrects – conforme |

<p align="center">
  <img src="../../figures/F05/fig10a-retest-connexion-normale.png" height="460" alt="Retest : connexion normale">
  <img src="../../figures/F05/fig10b-retest-injection.png" height="460" alt="Retest : tentative d'injection SQL">
</p>

*Figure 10 : Retest : connexion normale (à gauche) et tentative d'injection SQL (à droite)*

La connexion normale fonctionne toujours et la charge d'injection est désormais traitée comme un simple nom d'utilisateur, ce qui confirme la correction. Aucune donnée de la table `user` n'est plus affichée.

## 9. Risques résiduels et recommandations

- **Hachage des mots de passe** : les mots de passe restent stockés en MD5 non salé (CWE-916, MASVS-CRYPTO-1). Il faut les migrer vers un algorithme adapté (Argon2, bcrypt ou PBKDF2 avec sel). Ce point relève du finding « Weak Cryptography ».
- **Validation des saisies** : refuser les champs vides avant d'exécuter la requête.
- **Thread principal** : la requête est exécutée sur le thread de l'interface. Il est recommandé de la déplacer dans une coroutine (`Dispatchers.IO`) pour ne pas bloquer l'application.

## 10. Conclusion

La vulnérabilité F05 permettait de contourner l'authentification et d'exposer les empreintes des mots de passe. L'utilisation d'une requête paramétrée, la limitation des données renvoyées et la suppression de leur affichage corrigent la faille, comme le confirme le retest. Le stockage des mots de passe en MD5 reste à corriger séparément.
