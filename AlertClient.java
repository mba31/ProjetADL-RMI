package tp_RMI;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface AlertClient extends Remote {
    void alerte(String message) throws RemoteException;
} 

