# F01 — Stockage non sécurisé des données sensibles



## 1. Identification de la vulnérabilité



- **Identifiant :** F01

- **Nom :** Stockage non sécurisé des données sensibles

- **Composant concerné :** `InsecureSharedPreferences.java`

- **Catégorie :** Sécurité du stockage local

- **Référence OWASP MASVS :** MASVS-STORAGE



## 2. Analyse initiale



### 2.1 Description



L'analyse du code initial a mis en évidence une gestion non sécurisée des données sensibles stockées localement dans l'application Allsafe.



L'utilisation de SharedPreferences sans protection cryptographique adaptée peut exposer les informations enregistrées à une consultation non autorisée en cas de compromission de l'environnement Android.



Cette faiblesse présente un risque pour la confidentialité des données de l'utilisateur.



### 2.2 Localisation dans le code



Fichier concerné :



`app/src/main/java/infosecadventures/allsafe/challenges/InsecureSharedPreferences.java`



Code vulnérable conservé dans :



`evidence/F01/before/InsecureSharedPreferences.java`



### 2.3 Preuves avant correction



Les captures du comportement initial et du code vulnérable sont disponibles dans :



`evidence/F01/before/captures/`



## 3. Volet sécurité ajouté

### 3.1 Correction apportée

Le stockage local a été modifié afin de ne conserver que le nom d'utilisateur.

Les principales modifications sont :

- Suppression de l'enregistrement du mot de passe en clair.
- Utilisation de `editor.remove("password")` pour supprimer une éventuelle ancienne valeur du mot de passe.
- Conservation du nom d'utilisateur dans SharedPreferences.
- Effacement des champs de saisie du mot de passe après l'inscription.

Cette correction réduit l'exposition des informations d'authentification dans le stockage local de l'application.


### 3.2 Vérifications réalisées



Les vérifications documentées comprennent :



- La compilation de l'application.

- Le fonctionnement de l'inscription après correction.

- La vérification de l'absence du mot de passe en clair dans les données stockées.

- L'examen du code corrigé.



### 3.3 Preuves après correction



Les éléments de preuve sont disponibles dans :



`evidence/F01/after/captures/`



Le dossier contient notamment les captures du code corrigé, de la compilation et de la vérification du stockage.



## 4. Conclusion



La correction F01 renforce la confidentialité des données sensibles enregistrées localement dans l'application Allsafe.



Les preuves avant/après permettent de documenter la faiblesse initiale, la modification apportée et les vérifications réalisées.


