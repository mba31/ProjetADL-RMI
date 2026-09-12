package tp_RMI;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface Animal extends Remote {
    String getNom() throws RemoteException;
    String getNomMaitre() throws RemoteException;
    Espece getEspece() throws RemoteException;  // pour Q1: String (simple)
    String getRace() throws RemoteException;
    String getNomComplet() throws RemoteException; // "nom + nom du maître"
    
    
    DossierSuivi getDossier() throws RemoteException;         // renvoie une COPIE (Serializable)
    void mettreAJourDossier(DossierSuivi nouveau) throws RemoteException; // pour persister 
}
