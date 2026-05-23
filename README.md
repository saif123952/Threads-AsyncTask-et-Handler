# Rapport de Laboratoire : Programmation Asynchrone sous Android

## Présentation du Projet
Ce projet illustre la gestion des tâches de fond dans une application Android afin de garantir une expérience utilisateur fluide. L'application met en œuvre deux méthodes classiques pour exécuter des processus longs sans geler l'interface graphique (UI).

## Structure de l'Interface
L'interface utilisateur (`activity_main.xml`) est composée de :
- Un indicateur de statut (`TextView`).
- Une barre de progression (`ProgressBar`).
- Une zone d'affichage d'image (`ImageView`).
- Trois boutons permettant de tester les différents comportements asynchrones.

## Implémentation Technique

### 1. Threads et Handlers (Chargement d'image)
Lorsqu'on clique sur "Charger via Thread", l'application crée un nouveau fil d'exécution (`new Thread`). Comme Android n'autorise pas la modification de l'UI depuis un thread secondaire, un `Handler` est utilisé pour "poster" les changements (affichage de l'image, mise à jour du texte) sur le thread principal.

### 2. AsyncTask (Calcul intensif)
Pour le calcul lourd, une classe `MoteurCalculAsynchrone` héritant de `AsyncTask` est utilisée. Elle gère automatiquement le passage entre le thread de fond et le thread UI :
- `doInBackground` : Effectue le calcul.
- `onProgressUpdate` : Met à jour la barre de progression pendant le calcul.
- `onPostExecute` : Affiche le résultat final.
*Note : Une `WeakReference` a été intégrée pour optimiser la gestion de la mémoire et éviter les fuites.*

### 3. Preuve de Non-Blocage
Le bouton de test de réactivité permet d'afficher un `Toast` à tout moment. Cela confirme que même pendant un calcul complexe de 10 secondes ou un chargement, l'utilisateur peut toujours interagir avec l'application.

---
**Développeur :** [Votre Nom/ID]
**Projet :** LAB8 - Threads & AsyncTasks
