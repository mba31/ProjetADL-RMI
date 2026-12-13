# TP 1 HAI704I : Java RMI, cabinet vétérinaire

## Organisation

```
src/commun/tp_RMI/   classes connues des DEUX côtés
    Animal, CabinetVeterinaire, AlertClient   interfaces distantes (Remote)
    Espece, DossierSuivi                      classes Serializable (passées par copie)
    Securite                                  installation du gestionnaire de sécurité
src/serveur/tp_RMI/  AnimalImpl, CabinetVeterinaireImpl, Serveur
src/client/tp_RMI/   Client (menu), ClientImpl (callback d'alerte), EspeceExotique
policies/            serveur.policy, client.policy
```

Le serveur et le client sont compilés dans des répertoires séparés (`out/serveur`, `out/client`).
Le serveur ne voit donc pas `EspeceExotique` : c'est ce qui rend le scénario de codebase (partie 4) possible.

## Java

Le téléchargement de code RMI a besoin d'un `SecurityManager`, qui est **supprimé à partir de Java 24**.
Les scripts utilisent automatiquement Java 21 (`/usr/lib/jvm/java-21-openjdk-amd64`).
Pour en choisir un autre : `JAVA_HOME=/chemin/jdk ./compile.sh`.

## Lancement

```bash
./compile.sh
./lancer_serveur.sh               # seuils 100,500,1000 (énoncé)
./lancer_serveur.sh 2,4,10        # seuils réduits pour tester les alertes
./lancer_client.sh [hote] [nom]   # dans un ou plusieurs autres terminaux
./lancer_client.sh --sans-codebase   # partie 4 : provoque l'erreur de chargement de classe
```

Dans le menu du client, l'option 9 enchaîne les questions 1 à 4. Les options 7 et 8 ajoutent ou suppriment
N patients, ce qui permet de franchir les seuils dans les deux sens.

## Correspondance avec l'énoncé

| Question | Où |
|---|---|
| 1. Animal distribué | `Animal` (Remote) + `AnimalImpl` (UnicastRemoteObject) |
| 2. Gestionnaire de sécurité | `Securite.installer()` + `policies/*.policy` |
| 3. Dossier de suivi | `DossierSuivi` Serializable : `getDossier()` donne une copie, `mettreAJourDossier()` la renvoie |
| 4. Espèce = classe, copie non modifiable | `Espece` Serializable, champs `final`, sans setter |
| Partie 2. CabinetVeterinaire | seul objet publié (`CabinetVet`), avec `getAnimal(nom)` pour la recherche |
| Partie 3. Création de patient | `addAnimal(...)` appelé depuis le client |
| Partie 4. Téléchargement de code | le client envoie un `EspeceExotique` (sous-classe d'`Espece` inconnue du serveur). Sans codebase : `ClassNotFoundException`. Avec `-Djava.rmi.server.codebase=file:.../out/client/` côté client et `-Djava.rmi.server.useCodebaseOnly=false` côté serveur, le serveur télécharge la classe |
| Partie 5. Alertes | callback : le client exporte `ClientImpl` (AlertClient) et s'inscrit avec `registerClient`. Le cabinet appelle `alerte()` sur chaque abonné quand un seuil est franchi à la hausse ou à la baisse (`removeAnimal`) |
