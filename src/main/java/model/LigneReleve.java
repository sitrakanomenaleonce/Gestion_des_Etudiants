package model;

public class LigneReleve {
	private String matiere;
	private int coefficient;
	private int semestre;
	private Double note;
	
	public LigneReleve(String matiere, int coefficient,int semestre, Double note) throws MatiereException {
		 if (matiere == null || matiere.trim().isEmpty()) {
	            throw new MatiereException("Le nom de la matière est obligatoire.");
	        }
		 if (coefficient <= 0) {
	            throw new MatiereException("Le coefficient doit être strictement positif : " + coefficient);
	        }
		 if (semestre < 1 || semestre > 10) {
	            throw new MatiereException("Le semestre doit être compris entre 1 et 10 : " + semestre);
	        }
		 if (note != null && (note < 0 || note > 20)) {
	            throw new MatiereException("La note doit être comprise entre 0 et 20 : " + note);
	        }
		 
		this.matiere = matiere.trim();
		this.coefficient = coefficient;
		this.semestre = semestre;
		this.note = note;
	}
	public String getMatiere() { return matiere; }
	public int getCoefficient() { return coefficient; }
	public int getSemestre() { return semestre; }
	public Double getNote() { return note; }
	public Double getPoints() {
		return (note != null) ? note * coefficient : null;
	}
}
