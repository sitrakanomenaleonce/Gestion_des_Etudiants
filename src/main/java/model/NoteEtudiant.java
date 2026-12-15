package model;

public class NoteEtudiant {
	private int idEtudiant;
	private String nom;
	private String prenom;
	private Double valeur ;
	
	
	public NoteEtudiant() {
		
	}
	
	public NoteEtudiant(int idEtudiant,String nom,String prenom,Double valeur) throws EtudiantExeption {
		this.idEtudiant =idEtudiant;
		setNom(nom);
		setPrenom(prenom);
		setValeur(valeur);
	}
	
	public int getIdEtudiant() {return idEtudiant;}
	public void setIdEtudiant(int idEtudiant) {this.idEtudiant=idEtudiant;}
	
	public String getNom() {return nom;}
	public void setNom(String nom) throws EtudiantExeption {
		this.nom = verifierTexte(nom,"Le nom");
	}
	
	public String getPrenom() {return prenom;}
	public void setPrenom(String prenom) throws EtudiantExeption {
		this.prenom = verifierTexte(prenom,"Le prenom");
	}
	
	public Double getValeur() {return valeur;}
	public void setValeur(Double valeur) throws EtudiantExeption {
		if (valeur != null ) {
			if(valeur < 0 || valeur > 20) {
		
			throw new EtudiantExeption ("Les notes doivent compris entre 0 et 20 ");
		   }
		}
		
		this.valeur = valeur ;
	}
	
	
	public static String verifierTexte(String chaine,String champ) throws EtudiantExeption {
		if (chaine == null || chaine.trim().isEmpty()) {
			throw new EtudiantExeption (champ + "a remplir obligatoire!");
		}
		
		return chaine.trim();
	}
	
	@Override
	public String toString() {
		return "NoteEtudiant [idEtudiant: "+idEtudiant+", nom: "+nom+", prenom:"+prenom+", Valeur_Note"+valeur+"]";
	}
	
}

