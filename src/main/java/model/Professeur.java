package model;

public class Professeur {
	private int id;
	private String nom;
	private String prenom;
	private String specialite;
	
	public Professeur(int id, String nom, String prenom, String specialite) throws MatiereException {
		if (id < 0 || id == 0 ) {
            throw new MatiereException("L'identifiant du professeur ne peut pas être négatif ou null : " + id);
        }
		if (nom == null || nom.trim().isEmpty()) {
            throw new MatiereException("Le nom du professeur est obligatoire.");
        }
		if (prenom == null || prenom.trim().isEmpty()) {
            throw new MatiereException("Le prenom du professeur est obligatoire.");
        }
		if (specialite == null || specialite.trim().isEmpty()) {
            throw new MatiereException("Le specialite du professeur est obligatoire.");
        }
		this.id = id;
		this.nom = nom;
		this.prenom = prenom;
		this.specialite = specialite;
		}
	
	public int getId() { return id; } 
	public String getNom() { return nom; }
	public String getPrenom() { return prenom; }
	public String getSpecialite() { return specialite ; }
}
