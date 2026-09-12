package tp_RMI;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

public class Serveur {
	public static void main(String[] args) throws Exception {
		
		System.setProperty(
			    "java.security.policy",
			    "file:/home/etudiant/Bureau/RMI/src/tp_RMI/serveur.policy"
			);
		
		if (System.getSecurityManager() == null) {
	        System.setSecurityManager(new SecurityManager());
	    }
		
		//try { LocateRegistry.createRegistry(1099); } catch (Exception ignored) {}
		try {
            LocateRegistry.createRegistry(1099);
            System.out.println("Registre RMI démarré sur le port 1099.");
        } catch (Exception e) {
            System.out.println("Registre RMI déjà actif.");
        }
		
		//Animal a = new AnimalImpl ("Rex" , "Mme Martin", "Chien", "Labrador");
		// On crée le cabinet vétérinaire distribué
        CabinetVeterinaire cabinet = new CabinetVeterinaireImpl();
        
		//Naming.rebind("rmi://localhost/AnimalRex", a);
		//System.out.print("Serveur OK: AnimalRex publié.");
        
        // On publie le cabinet sous le nom "CabinetVet"
        Naming.rebind("rmi://localhost/CabinetVet", cabinet);
        System.out.println("Serveur OK: CabinetVet publié.");
	}

}


