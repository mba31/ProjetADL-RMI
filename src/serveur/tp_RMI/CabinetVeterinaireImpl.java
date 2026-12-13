package tp_RMI;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Implémentation du cabinet vétérinaire : il connaît sa collection de patients
 * et prévient les vétérinaires abonnés quand un seuil est franchi.
 */
public class CabinetVeterinaireImpl extends UnicastRemoteObject implements CabinetVeterinaire {
    private static final long serialVersionUID = 1L;

    /**
     * Seuils d'alerte de l'énoncé : 100, 500 et 1000 patients.
     * Pour tester rapidement on peut les changer au lancement du serveur :
     * -Dcabinet.seuils=2,4,10
     */
    private final int[] seuils;

    private final Map<String, Animal> patients = new LinkedHashMap<>();

    /** Clients abonnés (liste thread-safe : on peut la parcourir pendant un ajout). */
    private final List<AlertClient> abonnes = new CopyOnWriteArrayList<>();

    /** Nombre de seuils actuellement atteints (0 = sous le 1er seuil, 1 = >= 1er seuil, ...). */
    private int palier;

    public CabinetVeterinaireImpl() throws RemoteException {
        super();
        seuils = lireSeuils(System.getProperty("cabinet.seuils", "100,500,1000"));
        System.out.println("Seuils d'alerte : " + Arrays.toString(seuils));

        patients.put("Rex", new AnimalImpl("Rex", "Mme Martin", "Chien", "Labrador"));
        palier = calculePalier(patients.size()); // palier de départ, sans alerte
    }

    private static int[] lireSeuils(String texte) {
        return Arrays.stream(texte.split(","))
                .map(String::trim).filter(s -> !s.isEmpty())
                .mapToInt(Integer::parseInt).sorted().toArray();
    }

    // ------------------------------------------------------------------ consultation

    @Override
    public synchronized Animal getAnimal(String nom) throws RemoteException {
        return patients.get(nom); // null si inconnu
    }

    @Override
    public synchronized List<String> listerAnimaux() throws RemoteException {
        return new ArrayList<>(patients.keySet()); // copie sérialisable
    }

    @Override
    public synchronized int getNombrePatients() throws RemoteException {
        return patients.size();
    }

    // ------------------------------------------------------------------ création / suppression

    @Override
    public void addAnimal(String nom, String nomMaitre, String especeNom, String race) throws RemoteException {
        ajouter(nom, new AnimalImpl(nom, nomMaitre, especeNom, race));
    }

    @Override
    public void addAnimal(String nom, String nomMaitre, Espece espece, String race) throws RemoteException {
        // Si 'espece' est une sous-classe définie uniquement chez le client (ex. EspeceExotique),
        // sa classe a été téléchargée depuis le codebase du client lors de la désérialisation.
        System.out.println("Espèce reçue : classe " + espece.getClass().getName()
                + " chargée par " + espece.getClass().getClassLoader());
        ajouter(nom, new AnimalImpl(nom, nomMaitre, espece, race));
    }

    private void ajouter(String nom, Animal animal) throws RemoteException {
        String alerte;
        synchronized (this) {
            if (patients.containsKey(nom)) {
                throw new RemoteException("Un patient nommé '" + nom + "' existe déjà.");
            }
            patients.put(nom, animal);
            System.out.println("Nouveau patient ajouté : " + nom + " (total " + patients.size() + ")");
            alerte = verifierSeuil();
        }
        notifierTous(alerte); // hors du verrou : un client lent ne bloque pas le cabinet
    }

    @Override
    public boolean removeAnimal(String nom) throws RemoteException {
        String alerte;
        Animal retire;
        synchronized (this) {
            retire = patients.remove(nom);
            if (retire == null) return false;
            System.out.println("Patient supprimé : " + nom + " (total " + patients.size() + ")");
            alerte = verifierSeuil();
        }
        // l'objet distant n'est plus utilisé : on arrête de l'exporter
        UnicastRemoteObject.unexportObject(retire, true);
        notifierTous(alerte);
        return true;
    }

    // ------------------------------------------------------------------ alertes (partie 5)

    @Override
    public void registerClient(AlertClient client) throws RemoteException {
        if (client != null && !abonnes.contains(client)) {
            abonnes.add(client);
            System.out.println("Client inscrit aux alertes (" + abonnes.size() + " abonné(s)).");
        }
    }

    @Override
    public void unregisterClient(AlertClient client) throws RemoteException {
        if (abonnes.remove(client)) {
            System.out.println("Client désinscrit (" + abonnes.size() + " abonné(s)).");
        }
    }

    /** Nombre de seuils <= n. */
    private int calculePalier(int n) {
        int p = 0;
        for (int s : seuils) if (n >= s) p++;
        return p;
    }

    /**
     * À appeler (sous verrou) après chaque ajout/suppression.
     * Renvoie le message d'alerte si un seuil a été franchi, sinon null.
     * Ajout/suppression se font un par un : on ne franchit qu'un seuil à la fois.
     */
    private String verifierSeuil() {
        int taille = patients.size();
        int nouveau = calculePalier(taille);
        if (nouveau == palier) return null;

        String msg;
        if (nouveau > palier) {
            msg = "[ALERTE] Seuil de " + seuils[nouveau - 1] + " patients franchi à la HAUSSE ("
                    + taille + " patients).";
        } else {
            msg = "[ALERTE] Seuil de " + seuils[nouveau] + " patients franchi à la BAISSE ("
                    + taille + " patients).";
        }
        palier = nouveau;
        System.out.println(msg);
        return msg;
    }

    /** Appel distant (callback) vers chaque client abonné. */
    private void notifierTous(String message) {
        if (message == null) return;
        for (AlertClient c : abonnes) {
            try {
                c.alerte(message);
            } catch (RemoteException e) {
                // client arrêté / injoignable : on le retire de la liste
                abonnes.remove(c);
                System.out.println("Client injoignable retiré des abonnés.");
            }
        }
    }
}
