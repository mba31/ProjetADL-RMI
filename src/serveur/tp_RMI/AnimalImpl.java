package tp_RMI;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.Map;

/**
 * Implémentation de l'animal distribué. L'objet reste sur le serveur ;
 * les clients n'en manipulent que des stubs.
 */
public class AnimalImpl extends UnicastRemoteObject implements Animal {
    private static final long serialVersionUID = 1L;

    /** Espérances de vie connues par le serveur (pour addAnimal avec un nom d'espèce). */
    private static final Map<String, Integer> ESPERANCES = Map.of(
            "chien", 13,
            "chat", 15,
            "oiseau", 8,
            "lapin", 9,
            "hamster", 3,
            "cheval", 28);

    private final String nom;
    private final String nomMaitre;
    private final Espece espece;
    private final String race;
    private DossierSuivi dossier = new DossierSuivi("Entrée initiale : vaccination ok.");

    /** Construction à partir d'un objet Espece (éventuellement une sous-classe venue du client). */
    public AnimalImpl(String nom, String nomMaitre, Espece espece, String race) throws RemoteException {
        super();
        this.nom = nom;
        this.nomMaitre = nomMaitre;
        this.espece = espece;
        this.race = race;
    }

    /** Construction à partir d'un simple nom d'espèce. */
    public AnimalImpl(String nom, String nomMaitre, String especeNom, String race) throws RemoteException {
        this(nom, nomMaitre, especeDepuisNom(especeNom), race);
    }

    static Espece especeDepuisNom(String especeNom) {
        int duree = ESPERANCES.getOrDefault(especeNom == null ? "" : especeNom.toLowerCase(), 10);
        return new Espece(especeNom, duree);
    }

    @Override public String getNom() throws RemoteException { return nom; }
    @Override public String getNomMaitre() throws RemoteException { return nomMaitre; }
    @Override public String getRace() throws RemoteException { return race; }
    @Override public String getNomComplet() throws RemoteException { return nom + " - " + nomMaitre; }

    /** Espece est Serializable : RMI envoie une copie au client. */
    @Override public Espece getEspece() throws RemoteException { return espece; }

    /** DossierSuivi est Serializable : RMI envoie une copie au client. */
    @Override
    public synchronized DossierSuivi getDossier() throws RemoteException { return dossier; }

    /** On remplace le dossier par la version modifiée envoyée par le client. */
    @Override
    public synchronized void mettreAJourDossier(DossierSuivi nouveau) throws RemoteException {
        if (nouveau != null) {
            this.dossier = nouveau;
            System.out.println("Dossier de " + nom + " mis à jour.");
        }
    }
}
