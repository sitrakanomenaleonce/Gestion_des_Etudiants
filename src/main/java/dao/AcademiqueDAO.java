package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.MatiereException;
import model.Matiere;
import model.Parcours;
import model.Professeur;


public class AcademiqueDAO {
	
    //LISTER PARCOURS
    public List<Parcours> listerParcours() throws SQLException ,MatiereException{
    	List<Parcours> liste = new ArrayList<>();
    	String sql ="SELECT id, code, libelle FROM parcours "+
    			     "ORDER BY code";
    	
    	try (Connection conn = ConnexionDB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)){
    		try (ResultSet rs = ps.executeQuery()){
    			while(rs.next()) {
    				liste.add(new Parcours(rs.getInt("id"),rs.getString("code"),rs.getString("libelle")));
    			}
    		}catch (SQLException ex) {
                throw new SQLException("Donnée invalide en base : " + ex.getMessage(), ex);
            }
    		return liste ;
    	}
      }
    
    
    //AJOUTER PARCOURS
    public void ajouterParcours(String code, String libelle) throws SQLException {
    	String sqlAjout = "INSERT INTO parcours (code, libelle) VALUES (?, ?) ";
    	try (Connection conn = ConnexionDB.getConnection();PreparedStatement ps = conn.prepareStatement(sqlAjout)){
    		ps.setString(1, code.toUpperCase());
    		ps.setString(2, libelle);
    		ps.executeUpdate();
    	}
    			
    }
   
    
    //SUPPRIMER PARCOURS
    public void supprimerParcours(int id) throws SQLException {
    	String sqlSupp = "DELETE FROM parcours WHERE id = ? ";
    	try (Connection conn = ConnexionDB.getConnection();PreparedStatement ps = conn.prepareStatement(sqlSupp)) {
    	    ps.setInt(1, id);
    	    ps.executeUpdate();
    	  }
    	}
    
    
    
    
    
    
    //LISTER PROFESSEUR 
    public List<Professeur> listerProfesseurs() throws SQLException ,MatiereException{
    	List<Professeur> liste = new ArrayList<>();
        String sql ="SELECT id, nom, prenom, specialite FROM professeurs " +
        		     "ORDER BY nom";
        
        try(Connection conn = ConnexionDB.getConnection() ; PreparedStatement ps = conn.prepareStatement(sql)){
        	try (ResultSet rs = ps.executeQuery()){
    			while(rs.next()) {
    				liste.add(new Professeur(rs.getInt("id"),rs.getString("nom"),rs.getString("prenom"),rs.getString("specialite")));
    			}
    		}catch (SQLException ex) {
                throw new SQLException("Donnée invalide en base : " + ex.getMessage(), ex);
            }
    		return liste ;
        }
    }
    
    
    //AJOUTER PROF
    public void ajouterProfesseurAvecCompte(String nom, String prenom,String specialite ,String email,String motDePasse) throws SQLException {
    	String sqlProf = "INSERT INTO professeurs (nom, prenom, specialite) VALUES (?, ?, ?) ";
    	String sqlUser = "INSERT INTO utilisateurs (email, mot_de_passe, role, id_prof) VALUES (?, ?,'PROF', ?)";
    	
    	try (Connection conn = ConnexionDB.getConnection()){
    		conn.setAutoCommit(false);
    	
    		 try(PreparedStatement psProf = conn.prepareStatement(sqlProf, Statement.RETURN_GENERATED_KEYS)){
    			 psProf.setString(1, nom);
    			 psProf.setString(2, prenom);
    			 psProf.setString(3, specialite);
    			 psProf.executeUpdate();
    			 
    			 try (ResultSet keys = psProf.getGeneratedKeys()) {
    				 if (keys.next()) {
    				    try (PreparedStatement psUser = conn.prepareStatement(sqlUser)) {
    				           psUser.setString(1, email);
    			           	   psUser.setString(2, motDePasse);
    				           psUser.setInt(3, keys.getInt(1));
    				           psUser.executeUpdate();
    				     }
    		          }
    		      }
    			 
    			conn.commit(); 
    	  } 
    	  catch (SQLException e) {
    			 conn.rollback();
    			 throw e;
    		 }
      }
   }
    
    
    
    //SUPPRIMER PROF
    public void supprimerProfesseur(int id) throws SQLException{
      try (Connection conn = ConnexionDB.getConnection();
    	PreparedStatement ps = conn.prepareStatement("DELETE FROM professeurs WHERE id = ?")) {
    	     ps.setInt(1, id);
    	     ps.executeUpdate();
       }
    }
    
    
    //LISTER MATIERE
    public List<Matiere> listerToutesMatieres() throws SQLException , MatiereException  {
    	List<Matiere> liste = new ArrayList<>();
    	String sqlMat = "SELECT m.id, m.nom, m.coefficient, m.semestre, m.id_parcours, m.description, CONCAT(p.code,' (Prof. ', pr.nom, ')') AS info "+
    	                 "FROM matieres m JOIN parcours p ON m.id_parcours = p.id "+
    			          "JOIN professeurs pr ON m.id_prof = pr.id ORDER BY p.code, m.semestre, m.nom ";
    	
    	try(Connection conn = ConnexionDB.getConnection();PreparedStatement ps = conn.prepareStatement(sqlMat) ;ResultSet rs =ps.executeQuery()){
    		while(rs.next()) {
    			liste.add(new Matiere(
    					rs.getInt("id"), 
    					rs.getString("nom"),
    					rs.getInt("coefficient"),
    					rs.getInt("semestre"),
    					rs.getInt("id_parcours"),
    					rs.getString("info"),
    					rs.getString("description")
    					));
    		}
    	}
    	return liste;
    }
    
    
    //AJOUTER MATIERE 
    public void ajouterMatiere(String nom, int coef, int semestre, int idParcours, int idProf, String description) throws SQLException {
         String sql = "INSERT INTO matieres (nom, coefficient, semestre, id_parcours, id_prof, description) VALUES (?, ?, ?, ?, ?,?)";
         
         try (Connection conn = ConnexionDB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, nom);
                ps.setInt(2, coef);
                ps.setInt(3, semestre);
                ps.setInt(4, idParcours);
                ps.setInt(5, idProf);
                ps.setString(6, (description != null) ? description.trim() : "");
                ps.executeUpdate();
           }
    }
    
    
    //SUPPRIMER MATIERE
    public void supprimerMatiere(int id) throws SQLException {
    	try (Connection conn = ConnexionDB.getConnection();PreparedStatement ps = conn.prepareStatement("DELETE FROM matieres WHERE id = ?")) {
    	      ps.setInt(1, id);
    	         ps.executeUpdate();
    	 }
    }
    
}
