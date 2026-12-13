package tp_RMI;

/**
 * Q2 : installation du gestionnaire de sécurité (utilisé par le serveur et le client).
 *
 * Le SecurityManager est obligatoire pour que RMI accepte de TÉLÉCHARGER du code
 * (partie 4). Il est déprécié depuis Java 17 et SUPPRIMÉ à partir de Java 24 :
 * il faut donc exécuter ce TP avec Java 21 (ou 17 / 11 / 8).
 * Sous Java 18 à 23, il faut lancer la JVM avec -Djava.security.manager
 * (ou -Djava.security.manager=allow), ce que font les scripts fournis.
 */
@SuppressWarnings("removal")
public final class Securite {
    private Securite() {}

    public static void installer(String policyParDefaut) {
        if (System.getProperty("java.security.policy") == null) {
            System.setProperty("java.security.policy", policyParDefaut);
        }
        if (System.getSecurityManager() == null) {
            try {
                System.setSecurityManager(new SecurityManager());
            } catch (UnsupportedOperationException e) {
                System.err.println("ATTENTION : impossible d'installer le SecurityManager ("
                        + "Java " + Runtime.version().feature() + "). Le téléchargement de code "
                        + "(codebase) ne fonctionnera pas. Utilisez Java 21 ou lancez avec "
                        + "-Djava.security.manager.");
                return;
            }
        }
        System.out.println("Gestionnaire de sécurité actif (politique : "
                + System.getProperty("java.security.policy") + ").");
    }
}
