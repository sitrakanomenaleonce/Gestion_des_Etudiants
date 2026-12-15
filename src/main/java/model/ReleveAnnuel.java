package model;

import java.util.ArrayList;
import java.util.List;

public class ReleveAnnuel {
	private Etudiant etudiant;
	private String libelleParcours;
	private List<LigneReleve> notesS1 = new ArrayList<>();
	private List<LigneReleve> notesS2 = new ArrayList<>();		
	
	public ReleveAnnuel(Etudiant etudiant, String libelleParcours) {
		this.etudiant = etudiant;
		this.libelleParcours = libelleParcours;
	}
	public Etudiant getEtudiant() { return etudiant; }
	public String getLibelleParcours() { return libelleParcours; }
	
	public List<LigneReleve> getNotesS1() { return notesS1; }
	public List<LigneReleve> getNotesS2() { return notesS2; }
	
	public Double calculerMoyenneSemestre(List<LigneReleve> lignes) {
		double sommePoints = 0;
		int sommeCoefs = 0;
		for (LigneReleve l : lignes) {
			if (l.getNote() != null) {
				sommePoints += l.getNote() * l.getCoefficient();
				sommeCoefs += l.getCoefficient();
			}
		}
		return (sommeCoefs > 0) ? (sommePoints / sommeCoefs) : null;
	}
	
	public Double getMoyenneS1() { return calculerMoyenneSemestre(notesS1); }
	public Double getMoyenneS2() { return calculerMoyenneSemestre(notesS2); }
	
	public Double getMoyenneAnnuelle() {
		Double m1 = getMoyenneS1();
		Double m2 = getMoyenneS2();
		if (m1 != null && m2 != null) { return (m1 + m2) / 2.0; }
		return null;
	}
	
	public String getDecision() {
		Double moy = getMoyenneAnnuelle();
		if (moy == null) return "En attente des notes des deux semestres";
		return (moy >= 10.0) ? "ADMIS(E)" : "AJOURNÉ(E) / RATTRAPAGE";
	}
	
	public String getMention() {
		Double moy = getMoyenneAnnuelle();
		if (moy == null || moy < 10.0) return "-";
		if (moy >= 16.0) return "Très Bien";
		if (moy >= 14.0) return "Bien";
		if (moy >= 12.0) return "Assez Bien";
		return "Passable";
	}
}
