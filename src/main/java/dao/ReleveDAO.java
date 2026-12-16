package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import model.Etudiant;
import model.EtudiantExeption;
import model.MatiereException;
import model.LigneReleve;
import model.ReleveAnnuel;

public class ReleveDAO {
	private static final String URL = "jdbc:mysql://localhost:3306/bdd_etudiants?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
    private static final String USER = "Etudiants";
    private static final String PASSWORD = "123456789";

    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Pilote JDBC introuvable", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
    
    public ReleveAnnuel genererReleve(int idEtudiant) throws SQLException, EtudiantExeption,MatiereException{
    	String sqlInfo = "SELECT e.id, e.nom, e.prenom,COALESCE(p.libelle, e.filiere) AS filiere_nom, e.age, e.id_parcours, p.libelle "+
    			         "FROM etudiants e LEFT JOIN parcours p ON e.id_parcours = p.id WHERE e.id = ? ";
    	
    	Etudiant etudiant = null; 
    	int idParcours = 0;
    	String libelleParcours = "Non défini";
    	
    	try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sqlInfo)) {
    		         ps.setInt(1, idEtudiant);
    		         
    		         try (ResultSet rs = ps.executeQuery()) {
    		        	 if (rs.next()) {
    		        		 idParcours = rs.getInt("id_parcours");  //Lu avant constructeur
    		        		 
    		        		 etudiant = new Etudiant(
    		        				 rs.getInt("id"),
    		        				 rs.getString("nom"),
    		        				 rs.getString("prenom"),
    		        				 rs.getString("filiere_nom"),
    		        				 rs.getInt("age"),
    		        				 idParcours);

    		        		 if (rs.getString("libelle") != null)
    		        			 libelleParcours = rs.getString("libelle");
    		        	 }
    		         }
    	}
    	
    	if (etudiant == null) return null;
    	
    	ReleveAnnuel releve = new ReleveAnnuel(etudiant,libelleParcours);
    	
    if (idParcours > 0) { //Evite une requete inutile si l'etudiant n'a pas de parcours
    	String sqlNotes = "SELECT m.nom, m.coefficient,m.semestre, MAX(n.valeur) AS meilleure_note "+
    			          "FROM matieres m " +
    			          "LEFT JOIN notes n ON n.id_matiere = m.id AND n.id_etudiant = ? " +
    			          "WHERE m.id_parcours = ? " +
    			          "GROUP BY m.id, m.nom, m.coefficient, m.semestre " +
    			          "ORDER BY m.semestre, m.nom";
    	try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sqlNotes)) {
    		ps.setInt(1, idEtudiant);
    		ps.setInt(2, idParcours);
    		try (ResultSet rs = ps.executeQuery()) {
    			while (rs.next()) {
    				Object noteObj = rs.getObject("meilleure_note");
    				Double note = (noteObj != null) ? rs.getDouble("meilleure_note") : null;
    				int semestre = rs.getInt("semestre");
    				LigneReleve ligne = new LigneReleve(rs.getString("nom"),rs.getInt("coefficient"),semestre,note);
    				if (semestre == 1) {
    					releve.getNotesS1().add(ligne);
    				}
    				else {
    					releve.getNotesS2().add(ligne);
    					}
    			}
    		}
    	}
    }
    return releve;
    }
    
}
