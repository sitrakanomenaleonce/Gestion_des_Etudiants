package model;

import java.util.Objects;

public class Matiere {

    private static final int SEMESTRE_MIN = 1;
    private static final int SEMESTRE_MAX = 10;

    private final int id;
    private final String nom;
    private final int coefficient;
    private final int semestre;
    private final int idParcours;
    private final String libelleParcours;

    public Matiere(int id, String nom, int coefficient, int semestre, int idParcours,
            String libelleParcours) throws MatiereException {

        if (id < 0 || id == 0) {
            throw new MatiereException("L'identifiant de la matière ne peut pas être négatif ou null: " + id);
        }
        if (nom == null || nom.trim().isEmpty()) {
            throw new MatiereException("Le nom de la matière est obligatoire.");
        }
        if (coefficient <= 0) {
            throw new MatiereException("Le coefficient doit être strictement positif : " + coefficient);
        }
        if (semestre < SEMESTRE_MIN || semestre > SEMESTRE_MAX) {
            throw new MatiereException("Le semestre doit être compris entre " + SEMESTRE_MIN
                    + " et " + SEMESTRE_MAX + " : " + semestre);
        }
        if (idParcours <= 0) {
            throw new MatiereException("L'identifiant du parcours est invalide : " + idParcours);
        }
        if (libelleParcours == null || libelleParcours.trim().isEmpty()) {
            throw new MatiereException("Le libellé du parcours est obligatoire.");
        }

        this.id = id;
        this.nom = nom.trim();
        this.coefficient = coefficient;
        this.semestre = semestre;
        this.idParcours = idParcours;
        this.libelleParcours = libelleParcours.trim();
    }

    public int getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public int getCoefficient() {
        return coefficient;
    }

    public int getSemestre() {
        return semestre;
    }

    public int getIdParcours() {
        return idParcours;
    }

    public String getLibelleParcours() {
        return libelleParcours;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Matiere)) return false;
        Matiere m = (Matiere) o;
        return id == m.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Matiere [id=" + id + ", nom=" + nom + ", coefficient=" + coefficient
                + ", semestre=" + semestre + ", parcours=" + libelleParcours + "]";
    }
}