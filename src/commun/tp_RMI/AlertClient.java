package tp_RMI;

import java.rmi.Remote;
import java.rmi.RemoteException;

/**
 * Partie 5 (callback) : interface distante implémentée par le CLIENT.
 * Le client s'enregistre auprès du cabinet en lui passant son stub ;
 * le serveur peut alors l'appeler pour lui envoyer des alertes.
 */
public interface AlertClient extends Remote {
    void alerte(String message) throws RemoteException;
}
