# Clean Phone

Clean Phone est une application mobile qui supprime les fichiers temporaires.

## Tests

### Clic sur le bouton Nettoyer :

* Le téléphone doit être branché.
* Le niveau de batterie ne doit pas être faible.

<img src="/assets/device-screen.png" height="900" width="450">

Les fichiers sont supprimés.

<img src="/assets/background-task-inspector.png" width="3419">

Le gestionnaire des tâches affiche le succès.

### Le téléphone est déchargé ou débranché

<img src="/assets/enqueu.png" width="3419">

La tâche est mise en attente. Le téléphone doit être branché et en charge pour que la tâche s'exécute automatiquement.