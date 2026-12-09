# F06 – Fuite de données sensibles dans Logcat (Insecure Logging)
**Responsable :** Zouhair Guertaoui (M4) | **Statut :** confirmé (preuve avant réalisée le 2026-12-08), correction à implémenter

## Partie A – Analyse initiale

- **Module / fichier / méthode / ligne :**
  - Défi « Insecure Logging » (Challenge 03, « Logcat information disclosure »).
  - Classe : `infosecadventures.allsafe.challenges.InsecureLogging` (nom à confirmer dans l'arborescence JADX, il n'apparaît pas sur la capture).
  - Méthode : `onCreateView`, plus précisément la lambda du `OnEditorActionListener` du champ « Secret input » (nommée `lambda$onCreateView$0` dans JADX).
  - Ligne : TODO (ligne de l'appel `Log.d` dans le code source Kotlin).

- **Code concerné (décompilé par JADX) :**

```java
static boolean lambda$onCreateView$0(TextInputEditText secret, TextView v, int actionId, KeyEvent event) {
    if (actionId == 6 && !((Editable) Objects.requireNonNull(secret.getText())).toString().equals("")) {
        Log.d("ALLSAFE", "User entered secret: " + secret.getText().toString());
        return false;
    }
    return false;
}
```

- **MASVS v2 :** catégorie MASVS-STORAGE, contrôle MASVS-STORAGE-2 (l'application empêche la fuite de données sensibles). Intitulé exact à vérifier sur le site officiel.
- **MASWE :** MASWE-0001 (insertion de données sensibles dans les journaux), intitulé à re-vérifier.
- **MASTG :** MASTG-TEST-0203 « Leakage of Sensitive Data via Logging APIs » (test Android, contenu en bêta). Ici, le test est appliqué par analyse statique (JADX) et observation de Logcat.

- **Description et risque :**
  - Lorsque l'utilisateur valide le champ (action clavier « Terminé », `actionId` égal à 6) et que le champ n'est pas vide, l'application écrit la phrase `User entered secret: ` suivie de la valeur saisie, avec `Log.d` et l'étiquette `ALLSAFE`.
  - La valeur saisie est donc enregistrée en clair dans le journal système (Logcat).
  - Actif concerné : la donnée saisie par l'utilisateur et présentée comme un secret.
  - Prérequis pour l'exploiter : pouvoir lire les journaux, par exemple avec `adb` et le débogage USB, via un rapport de bogue, avec un outil de collecte de journaux ou avec une application système disposant de la permission `READ_LOGS`.
  - Nuance : depuis Android 4.1, seules les applications système privilégiées peuvent lire Logcat. Une application tierce ordinaire ne peut donc pas lire ces journaux. Le risque est limité mais réel. La documentation Android déconseille de journaliser des données sensibles dans Logcat.
  - Impact : divulgation d'un secret à toute personne ou tout outil ayant accès aux journaux.
  - Gravité estimée : faible à moyenne, selon la sensibilité réelle de la donnée.

- **Preuve avant :**
  - Environnement : émulateur Android 11 (API 30), build issu du code non modifié.
  - Valeur de test fictive saisie : `ENSIASD`.
  - `evidence/F06/before/01-app-input.png` : l'écran du défi avec la valeur saisie dans le champ « Secret input ».
  - `evidence/F06/before/02-logcat-line.png` : Logcat d'Android Studio avec la ligne de niveau Debug `User entered secret: ENSIASD`.
  - `evidence/F06/before/03-jadx-code.png` : le code décompilé avec l'appel `Log.d("ALLSAFE", "User entered secret: " + ...)`.
  - Procédure détaillée : `evidence/F06/before/commands.md`.

## Partie B – Volet sécurité ajouté

- **Correction prévue :** supprimer l'appel `Log.d` qui écrit la valeur saisie. La validation du champ et le comportement fonctionnel restent inchangés. Aucun journal ne doit contenir la valeur du secret, même en version de débogage.

  Exemple de principe (à confirmer sur le code source Kotlin réel après modification) :

```kotlin
// Avant
Log.d("ALLSAFE", "User entered secret: " + secret.text.toString())

// Après : aucune donnée sensible dans le journal
// (ligne supprimée, ou message sans valeur si un repère est utile)
```

- **Commit / PR :** TODO (identifiant du commit `fix(F06): ...` et lien de la Pull Request).

- **Pourquoi la correction répond au MASVS :** la donnée sensible n'est plus écrite dans le journal système, ce qui répond à l'objectif de MASVS-STORAGE-2 (empêcher la fuite de données sensibles). La correction agit à la source : la donnée n'est plus produite, il n'y a donc plus rien à protéger ni à masquer.

- **Mesure complémentaire (défense en profondeur, optionnelle) :** retirer les appels `Log.d`, `Log.v` et `Log.i` des versions release avec R8, en activant la minification et en ajoutant une règle `-assumenosideeffects` dans `proguard-rules.pro`. Cette mesure est un filet de sécurité et ne remplace pas la suppression de la donnée, car les arguments d'un appel peuvent rester présents dans le code. Elle n'est pas testée sur les versions de débogage utilisées dans ce laboratoire.

- **Preuve après :** TODO. Rejouer exactement le même test : même valeur `ENSIASD`, mêmes étapes, Logcat filtré sur le paquet de l'application. La ligne `User entered secret` ne doit plus apparaître.
  - `evidence/F06/after/01-app-input.png`
  - `evidence/F06/after/02-logcat-no-secret.png`

- **Limites restantes :**
  - La correction supprime cette fuite précise. Les autres appels `Log.*` de l'application doivent être relus (recherche du texte `Log.` dans JADX).
  - Les journaux produits par des composants externes, par exemple le clavier ou des services Android, ne sont pas sous le contrôle de l'application.
  - Le résultat vaut pour la version d'Allsafe et l'environnement testés (voir `docs/03-environment.md`).