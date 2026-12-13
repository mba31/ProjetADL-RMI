package tp_RMI;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

/**
 * Partie 5 : objet distant côté CLIENT, appelé par le serveur (callback).
 * L'alerte se traduit par une écriture sur la sortie standard du client.
 */
public class ClientImpl extends UnicastRemoteObject implements AlertClient {
    private static final long serialVersionUID = 1L;

    private final String nomClient;

    public ClientImpl(String nomClient) throws RemoteException {
        super();
        this.nomClient = nomClient;
    }

    @Override
    public void alerte(String message) throws RemoteException {
        System.out.println("\n>>> ALERTE reçue par " + nomClient + " : " + message);
    }
}
