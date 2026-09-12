package tp_RMI;

import java.rmi.Naming;

public class Client {
	public static void main(String[] args) throws Exception {
		
		System.setProperty(
		        "java.security.policy",
		        "file:/home/etudiant/Bureau/RMI/src/tp_RMI/client.policy"
		    );
		
		if (System.getSecurityManager() == null) {
	        System.setSecurityManager(new SecurityManager());
	    }
		
        //Animal a = (Animal) Naming.lookup("rmi://localhost/AnimalRex");
		CabinetVeterinaire cabinet = (CabinetVeterinaire) Naming.lookup("rmi://localhost/CabinetVet");
		Animal a = cabinet.getAnimal("Rex");
		
		 AlertClient moi = new ClientImpl("Client vétérinaire 1");
	     cabinet.registerClient(moi); 
		
		
		cabinet.addAnimal("Minou", "M. Durant", "Chat", "Européen");
		
		cabinet.addAnimal("Bella", "Mme Rossi", "Chien", "Caniche"); 
		
		cabinet.addAnimal("Chouchou", "Mme Ella", "Chat", "Européen");
		
		cabinet.addAnimal("Kouki", "Mme Jana", "Oiseau", "Peroke");
        
		Animal minou = cabinet.getAnimal("Minou");
		
		
		//Espece e = a.getEspece(); 
        
		if (a==null) {
			System.out.println("Animal 'Rex' introuvable.");
			return;
		} 

        System.out.println("Nom complet : " + a.getNomComplet());
        System.out.println("Espèce      : " + a.getEspece());
        System.out.println("Race        : " + a.getRace());
        System.out.println("Espece      : " + a.getEspece());
        
        System.out.println("Nouveau patient récupéré à distance :");
        System.out.println("Nom complet : " + minou.getNomComplet());
        System.out.println("Espèce      : " + minou.getEspece());
        System.out.println("Race        : " + minou.getRace());
        
        DossierSuivi d = a.getDossier();
        System.out.println("Avant: " + d.getContenu());
        
        d.setContenu(d.getContenu() + "\n Controle annuel: rien à signaler"); //on renvoie la version modifié
        a.mettreAJourDossier(d);
        
        System.out.println("Après: " + a.getDossier().getContenu());
    }
}


