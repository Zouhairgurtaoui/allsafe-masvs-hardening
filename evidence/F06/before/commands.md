# F06 – Preuve avant : procédure suivie

Date : 2026-12-08
Environnement : émulateur Android 11 (API 30, x86), application Allsafe issue du code non modifié (`v0-baseline`).
Outils : Android Studio (panneau Logcat), JADX.

## Étapes réalisées
1. Lancer l'application et ouvrir le défi **Insecure Logging** (Challenge 03).
2. Dans Android Studio, ouvrir le panneau **Logcat**, filtrer sur le paquet `infosecadventures.allsafe` et vider le journal.
3. Saisir la valeur de test fictive `ENSIASD` dans le champ « Secret input ».
4. Valider avec la touche « Terminé » du clavier (action IME, `actionId` égal à 6 dans le code).
5. Observer Logcat : une ligne de niveau Debug `User entered secret: ENSIASD` apparaît.
6. Ouvrir l'APK dans JADX, retrouver la lambda `lambda$onCreateView$0` du défi et relever l'appel `Log.d("ALLSAFE", "User entered secret: " + ...)`.

## Fichiers de preuve
| Fichier | Contenu |
|---|---|
| `01-app-input.png` | Écran du défi avec la valeur `ENSIASD` dans le champ |
| `02-logcat-line.png` | Ligne Logcat `User entered secret: ENSIASD` |
| `03-jadx-code.png` | Code décompilé avec l'appel `Log.d` |

## Condition de re-test
Pour la preuve « après », rejouer exactement les mêmes étapes avec la même valeur de test, sur l'application corrigée, et vérifier que la ligne `User entered secret` n'apparaît plus.
