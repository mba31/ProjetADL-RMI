package tp_RMI;


import java.io.Serializable;

public final class Espece implements Serializable {
	private static final long serialVersionUID = 1L;
	
	private final String nom;
	private final int esperanceVie;
	
	public Espece (String nom, int esperanceVie) {
		this.nom = nom;
		this.esperanceVie = esperanceVie;
	}
	
	public String getNom() { return nom; }
	public int getEsperanceVie() { return esperanceVie; }
	
	@Override
	public String toString () { return nom + " " + esperanceVie + " ans."; } 

}
