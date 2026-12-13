package tp_RMI;

import java.io.Serializable;

/**
 * Q3 : dossier de suivi d'un animal.
 * Serializable (et PAS Remote) : il voyage par VALEUR. Le client reçoit une copie,
 * la modifie localement, puis la renvoie avec Animal.mettreAJourDossier().
 */
public class DossierSuivi implements Serializable {
    private static final long serialVersionUID = 1L;

    private String contenu;

    public DossierSuivi(String contenu) {
        this.contenu = contenu;
    }

    public String getContenu() { return contenu; }

    public void setContenu(String contenu) { this.contenu = contenu; }

    /** Petit utilitaire : ajoute une ligne au dossier. */
    public void ajouterEntree(String entree) {
        contenu = (contenu == null || contenu.isEmpty()) ? entree : contenu + "\n" + entree;
    }

    @Override
    public String toString() { return contenu; }
}
