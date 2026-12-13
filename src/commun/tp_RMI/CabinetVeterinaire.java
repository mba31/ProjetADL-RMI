package tp_RMI;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/**
 * Partie 2 : objet distribué représentant le cabinet vétérinaire.
 * C'est le SEUL objet publié dans le registre RMI ; les animaux sont obtenus
 * à travers lui (sous forme de stubs).
 */
public interface CabinetVeterinaire extends Remote {

    /** Recherche d'un patient par son nom (null si inconnu). */
    Animal getAnimal(String nom) throws RemoteException;

    /** Noms de tous les patients (une List est Serializable : elle est copiée). */
    List<String> listerAnimaux() throws RemoteException;

    int getNombrePatients() throws RemoteException;

    /** Partie 3 : création d'un patient depuis le client (espèce donnée par son nom). */
    void addAnimal(String nom, String nomMaitre, String especeNom, String race) throws RemoteException;

    /**
     * Partie 4 : création d'un patient avec un objet Espece fourni par le client.
     * Si le client envoie une SOUS-CLASSE d'Espece que le serveur ne connaît pas,
     * le serveur doit télécharger cette classe (codebase).
     */
    void addAnimal(String nom, String nomMaitre, Espece espece, String race) throws RemoteException;

    /** Partie 5 : suppression d'un patient (permet de franchir les seuils à la baisse). */
    boolean removeAnimal(String nom) throws RemoteException;

    /** Partie 5 : abonnement / désabonnement aux alertes. */
    void registerClient(AlertClient client) throws RemoteException;
    void unregisterClient(AlertClient client) throws RemoteException;
}
