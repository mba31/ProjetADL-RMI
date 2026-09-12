package tp_RMI;

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface CabinetVeterinaire extends Remote{
	
	Animal getAnimal(String nom) throws RemoteException;
	
	void addAnimal(String nom, String nomMaitre, String especeNom, String race) throws RemoteException;
	
	void registerClient(AlertClient client) throws RemoteException;
	

}
