package tp_RMI;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class AnimalImpl extends UnicastRemoteObject implements Animal {
	private final String nom;
	private final String nomMaitre;
	private final Espece especeObj;
	private final String race;
	
	public AnimalImpl (String nom, String nomMaitre, String especeNom, String race) throws RemoteException { 
		super();
		this.nom = nom;
		this.nomMaitre = nomMaitre;
		this.especeObj = new Espece(especeNom, 12) ; 
		this.race = race;
	}
	
	public String getNom() throws RemoteException { return nom; }
    public String getNomMaitre() throws RemoteException { return nomMaitre; }
    public Espece getEspece() throws RemoteException { return especeObj; } 
    public String getRace() throws RemoteException { return race; } 
    
    
    public String getNomComplet() throws RemoteException { return nom + " - " + nomMaitre; }
    
    private DossierSuivi dossier = new DossierSuivi ("Entrée initiale : vaccination ok.");

    public synchronized DossierSuivi getDossier() throws RemoteException {
        // transmis par valeur (Serializable)
        return dossier;
    } 

    public synchronized void mettreAJourDossier(DossierSuivi nouveau) throws RemoteException {
        if (nouveau != null) {this.dossier = nouveau; } // on remplace par la nouvelle version envoyée
    }

    
}
	

