package tp_RMI;

import java.io.Serializable;

/**
 * Q4 : l'espèce devient une classe. Elle est Serializable (et non Remote) :
 * le client en reçoit une COPIE, pas une référence distante.
 * Elle est immuable (champs final, pas de setter) : on peut la consulter
 * mais pas la modifier.
 *
 * La classe n'est plus "final" afin que le client puisse en définir une
 * sous-classe (EspeceExotique) : c'est le scénario de téléchargement de code (partie 4).
 */
public class Espece implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String nom;
    private final int esperanceVie; // en années

    public Espece(String nom, int esperanceVie) {
        this.nom = nom;
        this.esperanceVie = esperanceVie;
    }

    public String getNom() { return nom; }
    public int getEsperanceVie() { return esperanceVie; }

    @Override
    public String toString() { return nom + " (espérance de vie : " + esperanceVie + " ans)"; }
}
