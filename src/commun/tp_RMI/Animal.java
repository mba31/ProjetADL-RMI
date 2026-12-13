package tp_RMI;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Interface distante d'un animal (patient du cabinet).
 * Le client manipule un STUB : chaque appel part sur le réseau vers l'objet
 * AnimalImpl qui reste sur le serveur (passage par référence distante).
 */
public interface Animal extends Remote {
    String getNom() throws RemoteException;
    String getNomMaitre() throws RemoteException;
    String getRace() throws RemoteException;
    String getNomComplet() throws RemoteException;   // "nom - nom du maître"

    /** Q4 : l'espèce est renvoyée par COPIE (Espece est Serializable et non Remote). */
    Espece getEspece() throws RemoteException;

    /** Q3 : renvoie une COPIE du dossier de suivi (DossierSuivi est Serializable). */
    DossierSuivi getDossier() throws RemoteException;

    /** Q3 : la copie modifiée par le client est renvoyée au serveur pour être enregistrée. */
    void mettreAJourDossier(DossierSuivi nouveau) throws RemoteException;
}
