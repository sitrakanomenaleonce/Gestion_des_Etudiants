package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Etudiant;
import model.EtudiantExeption;

public class EtudiantDAO {
    private static final String URL = "jdbc:mysql://localhost:3306/bdd_etudiants?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
    private static final String USER = "Etudiants";
    private static final String PASSWORD = "123456789";

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Pilote JDBC MySQL introuvable dans WEB-INF/lib", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // CREATE
    public void ajouter(Etudiant etudiant) throws SQLException {
        String sql = "INSERT INTO etudiants (nom, prenom, filiere, age) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, etudiant.getNom());
            ps.setString(2, etudiant.getPrenom());
            ps.setString(3, etudiant.getFiliere());
            ps.setInt(4, etudiant.getAge());
            ps.executeUpdate();
        }
    }

    // READ (tous)
    public List<Etudiant> listerTout() throws SQLException {
        List<Etudiant> liste = new ArrayList<>();
        String sql = "SELECT * FROM etudiants";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                try {
                    liste.add(new Etudiant(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("filiere"),
                        rs.getInt("age")
                    ));
                } catch (EtudiantExeption ex) {
                    throw new SQLException("Donnée invalide en base : " + ex.getMessage(), ex);
                }
            }
        }
        return liste;
    }

    // READ (un seul)
    public Etudiant trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM etudiants WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    try {
                        return new Etudiant(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("filiere"),
                            rs.getInt("age")
                        );
                    } catch (EtudiantExeption ex) {
                        throw new SQLException("Donnée invalide en base : " + ex.getMessage(), ex);
                    }
                }
            }
        }
        return null;
    }

    // UPDATE
    public void modifier(Etudiant etudiant) throws SQLException {
        String sql = "UPDATE etudiants SET nom = ?, prenom = ?, filiere = ?, age = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, etudiant.getNom());
            ps.setString(2, etudiant.getPrenom());
            ps.setString(3, etudiant.getFiliere());
            ps.setInt(4, etudiant.getAge());
            ps.setInt(5, etudiant.getId());
            ps.executeUpdate();
        }
    }

    // DELETE
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM etudiants WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
    
    
    
 // SEARCH (par nom, prénom ou filière)
    public List<Etudiant> rechercher(String motCle) throws SQLException {
        List<Etudiant> liste = new ArrayList<>();
        String sql = "SELECT * FROM etudiants WHERE nom LIKE ? OR prenom LIKE ? OR filiere LIKE ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String filtre = "%" + motCle + "%";
            ps.setString(1, filtre);
            ps.setString(2, filtre);
            ps.setString(3, filtre);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    try {
                        liste.add(new Etudiant(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("filiere"),
                            rs.getInt("age")
                        ));
                    } catch (EtudiantExeption ex) {
                        throw new SQLException("Donnée invalide en base : " + ex.getMessage(), ex);
                    }
                }
            }
        }
        return liste;
    }

}


/*package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Etudiant;

public class EtudiantDAO {
    // 1. Paramètres de connexion (À ADAPTER selon votre base et utilisateur MySQL)
    private static final String URL = "jdbc:mysql://localhost:3306/bdd_etudiants?useSSL=false&serverTimezone=UTC";
    private static final String USER = "Etudiants";
    private static final String PASSWORD = "123456789"; // Mettez votre mot de passe MySQL ici

    // Méthode utilitaire pour ouvrir la connexion
    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Pilote JDBC MySQL introuvable dans WEB-INF/lib", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // CREATE : Ajouter un étudiant
    public void ajouter(Etudiant etudiant) throws SQLException {
        String sql = "INSERT INTO etudiants (nom, prenom, filiere,age) VALUES (?, ?, ?,?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, etudiant.getNom());
            ps.setString(2, etudiant.getPrenom());
            ps.setString(3, etudiant.getFiliere());
            ps.setInt(4, etudiant.getAge());
            ps.executeUpdate();
        }
    }

    // READ (Tous) : Lister tous les étudiants
    public List<Etudiant> listerTout() throws SQLException {
        List<Etudiant> liste = new ArrayList<>();
        String sql = "SELECT * FROM etudiants";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Etudiant e = new Etudiant(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("filiere"),
                    rs.getInt("age")
                );
                liste.add(e);
            }
        }
        return liste;
    }

    // READ (Un seul) : Récupérer un étudiant par son ID (utile pour pré-remplir le formulaire de modification)          ampin String nom , String prenom)
    public Etudiant trouverParId(int id) throws SQLException {
        String sql = "SELECT * FROM etudiants WHERE id = ? ";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Etudiant(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("filiere"),
                        rs.getInt("age")
                    );
                }
            }
        }
        return null;
    }

    // UPDATE : Modifier un étudiant existant
    public void modifier(Etudiant etudiant) throws SQLException {
        String sql = "UPDATE etudiants SET nom = ?, prenom = ?, filiere = ? , age = ? WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, etudiant.getNom());
            ps.setString(2, etudiant.getPrenom());
            ps.setString(3, etudiant.getFiliere());
            ps.setInt(4, etudiant.getAge());
            ps.setInt(5, etudiant.getId());
            ps.executeUpdate();
        }
    }

    // DELETE : Supprimer un étudiant par son ID
    public void supprimer(int id) throws SQLException {
        String sql = "DELETE FROM etudiants WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
    
    
    
    
    public void message() throws Exception {
    	
    	
    	
    }
    
}

   */




//anaty controle no asian lay exception


//------------------------------------------------------------------------------------------------------------------------------
// READ (Un seul) : Récupérer un étudiant par son ID (utile pour pré-remplir le formulaire de modification)           String nom , String prenom)
/*public Etudiant trouverParId(int id) throws SQLException {
    String sql = "SELECT * FROM etudiants WHERE id = ?";
    try (Connection conn = getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {
        ps.setInt(1, id);
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return new Etudiant(
                    rs.getInt("id"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("filiere")
                );
            }
        }
    }
    return null;
}
*/
