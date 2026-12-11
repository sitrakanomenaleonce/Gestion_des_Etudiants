package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

import model.EtudiantExeption;
import model.MatiereException;
import model.Matiere;
import model.NoteEtudiant;

public class NoteDAO {
	private static final String URL="jdbc:mysql://localhost:3306/bdd_etudiants?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";
	private static final String USER="Etudiants";
	private static final String PASSWORD="123456789";
	
	private Connection getConnection() throws SQLException {
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			throw new SQLException("Pilote JDBC introuvable", e);
		}
		return DriverManager.getConnection(URL,USER,PASSWORD);
	}



//Lister les matieres du prof connecté

public List<Matiere> listerMatiereParProf (int idProf ) throws SQLException ,MatiereException {
	  List<Matiere> liste = new ArrayList<>();
	  
	  String sql = "SELECT m.id ,m.nom , m.coeffificient, m.semestre,m.id_parcours,p.libelle" +
	               "FROM matieres m JOIN parcours p ON m.id_parcours = p.id" +
			       "WHERE m.id_prof = ? ORDER BY m.semestre,m.nom";
	  
	  try(Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)){
		  ps.setInt(1,  idProf);
		  
		  try(ResultSet rs = ps.executeQuery()){
			  while(rs.next()) {
				  liste.add(new Matiere(
						  rs.getInt("id"),
						  rs.getString("nom"),
						  rs.getInt("coefficient"),
						  rs.getInt("semestre"),
						  rs.getInt("id_parcours"),
						  rs.getString("libelle")
						  ));
			  }
		  }
	  }
	  return liste ;
}




}