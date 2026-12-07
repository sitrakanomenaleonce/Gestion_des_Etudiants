package model;

public class Utilisateur {
    private int id;
    private String email;
    private String role; // "ADMIN", "PROF", "ETUDIANT"
    private Integer idEtudiant;
    private Integer idProf;

    public Utilisateur(int id, String email, String role, Integer idEtudiant, Integer idProf) {
        this.id = id;
        this.email = email;
        this.role = role;
        this.idEtudiant = idEtudiant;
        this.idProf = idProf;
    }

    public int getId() { return id; }
    public String getEmail() { return email; }
    public String getRole() { return role; }
    public Integer getIdEtudiant() { return idEtudiant; }
    public Integer getIdProf() { return idProf; }
}
