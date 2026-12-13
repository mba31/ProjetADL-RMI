package tp_RMI;

/**
 * Partie 4 : classe qui n'existe QUE chez le client (elle n'est pas compilée
 * dans le répertoire du serveur).
 *
 * Quand le client appelle cabinet.addAnimal(..., new EspeceExotique(...), ...),
 * l'objet est sérialisé et envoyé au serveur. Pour le désérialiser, le serveur
 * a besoin du bytecode de EspeceExotique :
 *   - sans codebase  -> java.lang.ClassNotFoundException: tp_RMI.EspeceExotique
 *   - avec codebase  -> le serveur télécharge la classe depuis l'URL indiquée
 *                       par -Djava.rmi.server.codebase côté client.
 */
public class EspeceExotique extends Espece {
    private static final long serialVersionUID = 1L;

    private final String paysOrigine;
    private final boolean protegee;

    public EspeceExotique(String nom, int esperanceVie, String paysOrigine, boolean protegee) {
        super(nom, esperanceVie);
        this.paysOrigine = paysOrigine;
        this.protegee = protegee;
    }

    public String getPaysOrigine() { return paysOrigine; }
    public boolean isProtegee() { return protegee; }

    @Override
    public String toString() {
        return super.toString() + " [exotique, origine : " + paysOrigine
                + (protegee ? ", espèce protégée (CITES)" : "") + "]";
    }
}
