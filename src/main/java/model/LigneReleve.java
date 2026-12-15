package model;

public class LigneReleve {
	private String matiere;
	private int coefficient;
	private int semestre;
	private Double note;
	
	public LigneReleve(String matiere, int coefficient,int semestre, Double note) {
		this.matiere = matiere;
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
