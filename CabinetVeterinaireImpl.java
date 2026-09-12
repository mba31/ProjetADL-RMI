package tp_RMI;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;


public class CabinetVeterinaireImpl extends UnicastRemoteObject implements CabinetVeterinaire {
	private Map<String, Animal> patients = new HashMap<> ();
	
	// liste des clients abonnés pour recevoir les alertes
	private List<AlertClient> abonnés = new ArrayList<>();
	
	// pour suivre le dernier "seuil" atteint
	private int dernierSeuil = 0; // 0, 100, 500, 1000
	
	public CabinetVeterinaireImpl() throws RemoteException {
		super ();
		
		Animal rex = new AnimalImpl("Rex", "Mme Martin", "Chien", "Labrador");
		patients.put("Rex", rex);
		majSeuilEtNotifier(); // met à jour le seuil de départ
	}
	
	@Override
    public synchronized Animal getAnimal(String nom) throws RemoteException {
        return patients.get(nom);  // peut retourner null si pas trouvé
    }
	
	@Override
	public synchronized void addAnimal (String nom, String nomMaitre, String especeNom, String race) throws RemoteException{
		Animal nouveau = new AnimalImpl(nom, nomMaitre, especeNom, race);
		patients.put(nom,  nouveau);
		System.out.println("Nouveau patient ajouté: "+ nom);
		// après ajout : vérifier si on franchit un seuil
        majSeuilEtNotifier();
	}
	
	@Override
    public synchronized void registerClient(AlertClient client) throws RemoteException {
        if (!abonnés.contains(client)) {
            abonnés.add(client);
            System.out.println("Nouveau client inscrit aux alertes.");
        }
    }
	
	// --- Fonction interne : on vérifie les seuils ---
    private void majSeuilEtNotifier() {
        int taille = patients.size();
        int nouveauSeuil = calculeSeuil(taille);

        if (nouveauSeuil != dernierSeuil) {
            // on est passé sur un nouveau palier (ex: 99->100 ou 101->100, etc.)
            String msg = "[ALERTE] Le cabinet a maintenant " + taille + " patients (seuil " + nouveauSeuil + ").";
            notifierTous(msg);
            dernierSeuil = nouveauSeuil;
        }
    }
    
 // renvoie 0, 100, 500 ou 1000 selon la fourchette
    private int calculeSeuil(int n) {
        if (n >= 10) return 10;
        if (n >= 4) return 4;
        if (n >= 2) return 2;
        return 0;
    }
    
 // envoie le message à tous les clients abonnés
    private void notifierTous(String message) {
        Iterator<AlertClient> it = abonnés.iterator();
        while (it.hasNext()) {
            try {
                AlertClient c = it.next();
                c.alerte(message); // appel distant vers le client
            } catch (Exception e) {
                // si le client est mort / déconnecté, on le retire
                it.remove();
            }
        }
    }
        

}
