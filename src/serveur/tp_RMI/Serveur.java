package tp_RMI;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

/**
 * Partie 2 : le serveur se contente de créer et de publier le cabinet vétérinaire.
 *
 * Lancer avec le script ../../lancer_serveur.sh, qui passe :
 *   -Djava.security.manager -Djava.security.policy=policies/serveur.policy
 *   -Djava.rmi.server.useCodebaseOnly=false   (accepter le codebase envoyé par le client)
 */
public class Serveur {
    public static final int PORT = 1099;
    public static final String NOM = "CabinetVet";

    public static void main(String[] args) throws Exception {
        Securite.installer("policies/serveur.policy");

        try {
            LocateRegistry.createRegistry(PORT);
            System.out.println("Registre RMI démarré sur le port " + PORT + ".");
        } catch (Exception e) {
            System.out.println("Registre RMI déjà actif sur le port " + PORT + ".");
        }

        CabinetVeterinaire cabinet = new CabinetVeterinaireImpl();
        Naming.rebind("rmi://localhost:" + PORT + "/" + NOM, cabinet);
        System.out.println("Serveur OK : " + NOM + " publié. En attente des vétérinaires...");
    }
}
