package model;

public class Parcours {
	private int id;
	private String code;
	private String libelle;
	
	public Parcours(int id, String code, String libelle) throws MatiereException {
		if (id < 0) {
            throw new MatiereException("L'identifiant du parcours ne peut pas être négatif ou null : " + id);
        }
		if (code == null || code.trim().isEmpty()) {
            throw new MatiereException("Le code du parcours est obligatoire.");
        }
		if (libelle == null || libelle.trim().isEmpty()) {
	            throw new MatiereException("Le libellé du parcours est obligatoire.");
	        }
		
		this.id = id;
		this.code = code;
		this.libelle = libelle;
	}
		public int getId() { return id; }
		public String getCode() { return code; }
		public String getLibelle() { return libelle;}
		
}
