package tp_RMI;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;

public class ClientImpl extends UnicastRemoteObject implements AlertClient {

    private String nomClient;

    public ClientImpl(String nomClient) throws RemoteException {
        super();
        this.nomClient = nomClient;
    }

    @Override
    public void alerte(String message) throws RemoteException {
        System.out.println(" ALERTE pour " + nomClient + " : " + message);
    }
}


