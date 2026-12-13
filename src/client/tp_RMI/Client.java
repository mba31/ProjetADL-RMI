package tp_RMI;

import java.rmi.Naming;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.Scanner;

/**
 * Programme d'un vétérinaire.
 * Usage : Client [hote] [nom du vétérinaire]
 *
 * Lancer avec ../../lancer_client.sh (gestionnaire de sécurité + codebase).
 */
public class Client {

    private final CabinetVeterinaire cabinet;
    private final Scanner in = new Scanner(System.in);

    private Client(CabinetVeterinaire cabinet) {
        this.cabinet = cabinet;
    }

    public static void main(String[] args) throws Exception {
        String hote = args.length > 0 ? args[0] : "localhost";
        String nomVeto = args.length > 1 ? args[1] : "Vétérinaire-" + ProcessHandle.current().pid();

        Securite.installer("policies/client.policy");

        // Partie 2 : on ne récupère plus un animal mais le cabinet
        CabinetVeterinaire cabinet = (CabinetVeterinaire) Naming.lookup("rmi://" + hote + ":1099/CabinetVet");
        System.out.println("Connecté au cabinet sur " + hote + " en tant que " + nomVeto + ".");

        // Partie 5 : on s'abonne aux alertes en passant notre propre objet distant
        AlertClient moi = new ClientImpl(nomVeto);
        cabinet.registerClient(moi);

        try {
            new Client(cabinet).menu();
        } finally {
            try { cabinet.unregisterClient(moi); } catch (RemoteException ignored) { }
            UnicastRemoteObject.unexportObject(moi, true); // pour que la JVM puisse s'arrêter
        }
        System.out.println("Au revoir.");
    }

    // ------------------------------------------------------------------ menu

    private void menu() {
        while (true) {
            System.out.println();
            System.out.println("===== Cabinet vétérinaire =====");
            System.out.println(" 1. Lister les patients");
            System.out.println(" 2. Afficher la fiche d'un patient");
            System.out.println(" 3. Ajouter un patient");
            System.out.println(" 4. Ajouter un patient d'espèce exotique (test codebase)");
            System.out.println(" 5. Ajouter une entrée au dossier de suivi");
            System.out.println(" 6. Supprimer un patient");
            System.out.println(" 7. Ajouter N patients de test (test alertes)");
            System.out.println(" 8. Supprimer N patients de test (test alertes)");
            System.out.println(" 9. Démonstration automatique (questions 1 à 4)");
            System.out.println(" 0. Quitter");
            String choix = lire("Choix");
            if (choix == null || choix.equals("0")) return;
            try {
                switch (choix) {
                    case "1" -> lister();
                    case "2" -> afficher(lire("Nom de l'animal"));
                    case "3" -> ajouter();
                    case "4" -> ajouterExotique();
                    case "5" -> modifierDossier();
                    case "6" -> supprimer();
                    case "7" -> ajouterEnMasse(Integer.parseInt(lire("Combien")));
                    case "8" -> supprimerEnMasse(Integer.parseInt(lire("Combien")));
                    case "9" -> demo();
                    default -> System.out.println("Choix inconnu.");
                }
            } catch (RemoteException e) {
                System.out.println("Erreur RMI : " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Nombre invalide.");
            }
        }
    }

    private String lire(String invite) {
        System.out.print(invite + " : ");
        return in.hasNextLine() ? in.nextLine().trim() : null;
    }

    // ------------------------------------------------------------------ actions

    private void lister() throws RemoteException {
        List<String> noms = cabinet.listerAnimaux();
        System.out.println(noms.size() + " patient(s) : " + noms);
    }

    private void afficher(String nom) throws RemoteException {
        Animal a = cabinet.getAnimal(nom);   // stub vers l'objet du serveur
        if (a == null) {
            System.out.println("Animal '" + nom + "' introuvable.");
            return;
        }
        Espece e = a.getEspece();            // COPIE locale de l'espèce
        System.out.println("Nom complet : " + a.getNomComplet());
        System.out.println("Espèce      : " + e);
        System.out.println("Race        : " + a.getRace());
        System.out.println("Dossier     :\n  " + a.getDossier().getContenu().replace("\n", "\n  "));
    }

    private void ajouter() throws RemoteException {
        String nom = lire("Nom");
        String maitre = lire("Nom du maître");
        String espece = lire("Espèce (Chien, Chat, Oiseau...)");
        String race = lire("Race");
        cabinet.addAnimal(nom, maitre, espece, race);
        System.out.println("Patient " + nom + " ajouté.");
    }

    private void ajouterExotique() throws RemoteException {
        String nom = lire("Nom");
        String maitre = lire("Nom du maître");
        String espece = lire("Espèce (ex. Perroquet gris du Gabon)");
        String pays = lire("Pays d'origine");
        String race = lire("Race / variété");
        // EspeceExotique n'existe que chez le client -> le serveur devra la télécharger
        cabinet.addAnimal(nom, maitre, new EspeceExotique(espece, 50, pays, true), race);
        System.out.println("Patient exotique " + nom + " ajouté.");
    }

    private void modifierDossier() throws RemoteException {
        String nom = lire("Nom de l'animal");
        Animal a = cabinet.getAnimal(nom);
        if (a == null) {
            System.out.println("Animal '" + nom + "' introuvable.");
            return;
        }
        DossierSuivi d = a.getDossier();        // copie locale
        d.ajouterEntree(lire("Nouvelle entrée"));
        a.mettreAJourDossier(d);                // on renvoie la copie modifiée au serveur
        System.out.println("Dossier enregistré :\n" + a.getDossier().getContenu());
    }

    private void supprimer() throws RemoteException {
        String nom = lire("Nom de l'animal");
        System.out.println(cabinet.removeAnimal(nom) ? "Supprimé." : "Animal introuvable.");
    }

    private void ajouterEnMasse(int n) throws RemoteException {
        int base = cabinet.getNombrePatients();
        int ajoutes = 0;
        for (int i = 0; ajoutes < n; i++) {
            String nom = "Test" + (base + i);
            if (cabinet.getAnimal(nom) != null) continue;
            cabinet.addAnimal(nom, "Maître test", "Chat", "Européen");
            ajoutes++;
        }
        System.out.println(n + " patient(s) ajouté(s). Total : " + cabinet.getNombrePatients());
    }

    private void supprimerEnMasse(int n) throws RemoteException {
        int supprimes = 0;
        List<String> noms = cabinet.listerAnimaux();
        for (int i = noms.size() - 1; i >= 0 && supprimes < n; i--) {
            if (noms.get(i).startsWith("Test") && cabinet.removeAnimal(noms.get(i))) supprimes++;
        }
        System.out.println(supprimes + " patient(s) supprimé(s). Total : " + cabinet.getNombrePatients());
    }

    /** Reprend le scénario du code d'origine : questions 1 à 4 enchaînées. */
    private void demo() throws RemoteException {
        System.out.println("--- Q1/Q2 : fiche de Rex (stub d'un objet distant) ---");
        afficher("Rex");

        System.out.println("\n--- Q3 : modification du dossier de suivi (copie modifiée puis renvoyée) ---");
        Animal rex = cabinet.getAnimal("Rex");
        DossierSuivi d = rex.getDossier();
        System.out.println("Avant : " + d.getContenu());
        d.ajouterEntree("Contrôle annuel : rien à signaler.");
        System.out.println("Copie locale modifiée, serveur pas encore à jour : "
                + rex.getDossier().getContenu().contains("Contrôle annuel"));
        rex.mettreAJourDossier(d);
        System.out.println("Après mettreAJourDossier : " + rex.getDossier().getContenu());

        System.out.println("\n--- Q4 : l'espèce est une copie (Serializable), pas une référence distante ---");
        Espece e = rex.getEspece();
        System.out.println("Classe de l'espèce reçue : " + e.getClass().getName()
                + " (objet local, pas un stub : " + !(e instanceof java.rmi.Remote) + ")");

        System.out.println("\n--- Partie 3 : création de patients depuis le client ---");
        for (String[] p : new String[][] {
                {"Minou", "M. Durant", "Chat", "Européen"},
                {"Bella", "Mme Rossi", "Chien", "Caniche"},
                {"Kouki", "Mme Jana", "Oiseau", "Perruche"}}) {
            if (cabinet.getAnimal(p[0]) == null) cabinet.addAnimal(p[0], p[1], p[2], p[3]);
        }
        afficher("Minou");

        System.out.println("\n--- Partie 4 : patient d'espèce exotique (classe téléchargée par le serveur) ---");
        if (cabinet.getAnimal("Coco") == null) {
            cabinet.addAnimal("Coco", "M. Diallo",
                    new EspeceExotique("Perroquet gris du Gabon", 50, "Gabon", true), "Psittacus erithacus");
        }
        afficher("Coco");
        lister();
    }
}
