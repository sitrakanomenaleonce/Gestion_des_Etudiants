package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;                    //pour Statement.RETURN_GENERATED_KEYS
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
    public void ajouterAvecCompte(Etudiant etudiant, String email, String motDePasse) throws SQLException {
        String sqlEtu = "INSERT INTO etudiants (nom, prenom, filiere, age,id_parcours) " +
        		        "SELECT ?, ?, libelle, ?, id FROM parcours WHERE id = ?";
        
        String sqlUser = "INSERT INTO utilisateurs (email, mot_de_passe, role, id_etudiant) VALUES (?, ?, 'ETUDIANT', ?)";
        
        try (Connection conn = getConnection()){
        	conn.setAutoCommit(false);   //transaction atomique
           try {
        	   int idEtudiantGenere = -1;         //Stockera l'ID auto-genere de l'etudiant
           
                  try ( PreparedStatement psEtu = conn.prepareStatement(sqlEtu , Statement.RETURN_GENERATED_KEYS)) {
            psEtu.setString(1, etudiant.getNom());
            psEtu.setString(2, etudiant.getPrenom());
            psEtu.setInt(3, etudiant.getAge());          //Index 3 pour age car (filiere vient du SELECT)
            psEtu.setInt(4, etudiant.getIdParcours());   // Index 4 pour WHERE id = ?
             int lignes = psEtu.executeUpdate();
             if (lignes == 0) {
            	 throw new SQLException("Parcours introuvable pour id_parcours = " + etudiant.getIdParcours());
             }
             
                     try (ResultSet keys = psEtu.getGeneratedKeys()) { // [AJOUT] Lecture de l'ID genere
                 if (keys.next()) {
                     idEtudiantGenere = keys.getInt(1);
                 } else {
                     throw new SQLException("Echec de recuperation de l'ID etudiant genere.");
                        }
                     }
                   }
                  
                  //Insertion du compte dans la table utilisateurs
                try (PreparedStatement psUser = conn.prepareStatement(sqlUser)) { 
                      psUser.setString(1, email);
                      psUser.setString(2, motDePasse);
                      psUser.setInt(3, idEtudiantGenere);
                      psUser.executeUpdate();
                  }
                conn.commit();  //validation definitive des deux insertions
                }
                  catch (SQLException e) {
                       conn.rollback();           //  Annulation totale si une erreur survient
                       throw e;
                      }
            
            }
        
          
    }

    // READ (tous)
    public List<Etudiant> listerTout() throws SQLException {
        List<Etudiant> liste = new ArrayList<>();
        String sql = "SELECT e.id, e.nom, e.prenom, COALESCE(p.libelle, e.filiere) AS parcours_nom, e.age, e.id_parcours " +
        		     "FROM etudiants e LEFT JOIN parcours p ON e.id_parcours = p.id ORDER BY e.id";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                try {
                    liste.add(new Etudiant(
                        rs.getInt("id"),                  //lire ou recupere de chq cellule
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("parcours_nom"),
                        rs.getInt("age"),
                        rs.getInt("id_parcours") 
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
        String sql = "SELECT e.id, e.nom, e.prenom, COALESCE(p.libelle, e.filiere) AS parcours_nom, e.age, e.id_parcours " +
        		     "FROM etudiants e LEFT JOIN parcours p ON e.id_parcours = p.id WHERE e.id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    try {
                        return new Etudiant(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("parcours_nom"),
                            rs.getInt("age"),
                            rs.getInt("id_parcours")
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
    	//Jointure avec parcours pour synchroniser automatiquement e.filiere = p.libelle et e.id_parcours
        String sql = "UPDATE etudiants e JOIN parcours p ON p.id = ? " +
               		 "SET e.nom = ?, e.prenom = ?, e.filiere = p.libelle, e.age = ?, e.id_parcours = ? " +
               		 "WHERE e.id = ?";
        
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
        	ps.setInt(1, etudiant.getIdParcours());
            ps.setString(2, etudiant.getNom());
            ps.setString(3, etudiant.getPrenom());
            ps.setInt(4, etudiant.getAge());
            ps.setInt(5, etudiant.getIdParcours());
            ps.setInt(6, etudiant.getId()); 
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
    
    
    
 // SEARCH (par nom, prénom ou filière ou parcours)
    public List<Etudiant> rechercher(String motCle) throws SQLException {
        List<Etudiant> liste = new ArrayList<>();
        String sql = "SELECT e.id, e.nom, e.prenom, COALESCE(p.libelle, e.filiere) AS parcours_nom, e.age, e.id_parcours " +
                     "FROM etudiants e LEFT JOIN parcours p ON e.id_parcours = p.id " +
                     "WHERE e.nom LIKE ? OR e.prenom LIKE ? OR p.libelle LIKE ? OR e.filiere LIKE ? " ;
        
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            String filtre = "%" + motCle + "%";
            ps.setString(1, filtre);
            ps.setString(2, filtre);
            ps.setString(3, filtre);
            ps.setString(4, filtre);   //la  4eme parametre pour e.filiere LIKE ?
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    try {
                        liste.add(new Etudiant(
                            rs.getInt("id"),
                            rs.getString("nom"),
                            rs.getString("prenom"),
                            rs.getString("parcours_nom"),
                            rs.getInt("age"),
                            rs.getInt("id_parcours")      //la 6eme argument du constructeur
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
