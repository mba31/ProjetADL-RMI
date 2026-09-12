package tp_RMI;

import java.io.Serializable;

public class DossierSuivi implements Serializable {
	public static final long serialVersionUID = 1L;
	private String contenu;
	
	public DossierSuivi (String contenu) {
		this.contenu = contenu;
	}
	public String getContenu() {
		return contenu;
	}
	public void setContenu(String contenu) {
		this.contenu = contenu;
	}
	
	@Override
	public String toString() {
		return contenu;
	}

}

