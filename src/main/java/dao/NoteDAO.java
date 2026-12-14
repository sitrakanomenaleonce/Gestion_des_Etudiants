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

public List<Matiere> listerMatieresParProf (int idProf ) throws SQLException ,MatiereException {
	  List<Matiere> liste = new ArrayList<>();
	  
	  String sql = "SELECT m.id ,m.nom , m.coefficient, m.semestre,m.id_parcours,p.libelle " +
	               "FROM matieres m JOIN parcours p ON m.id_parcours = p.id " +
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

//Lister les etudiants du parcours d une matiere avec leur note 

public List<NoteEtudiant> listerEtudiantsPourMatiere(int idMatiere,String session) throws SQLException ,EtudiantExeption {
	  List<NoteEtudiant> liste = new ArrayList<>();
	  
	  String sql = "SELECT e.id,e.nom,e.prenom,n.valeur " +
	               "FROM etudiants e " +
			       "JOIN matieres m ON e.id_parcours = m.id_parcours " +
	               "LEFT JOIN notes n ON n.id_etudiant = e.id AND n.id_matiere = m.id AND n.session= ? "+
			       "WHERE m.id = ? ORDER BY e.nom ,e.prenom";
	  
	  try(Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)){
		  ps.setString(1, session);
		  ps.setInt(2, idMatiere);
		  
		  try(ResultSet rs = ps.executeQuery()){
			  while(rs.next()) {
				  Object valObj = rs.getObject("valeur");
				  Double valeur =(valObj != null) ? ((Number) valObj).doubleValue() : null ;
				  
				  liste.add(new NoteEtudiant(
						  rs.getInt("id"),
						  rs.getString("nom"),
						  rs.getString("prenom"),
						  valeur
						  ));
			  }
		  }
	  }
	  
	return liste;
}

//inserer une nouvelle note (ou mis a jour du note)

public void enregistrerNote(int idEtudiant,int idMatiere,double valeur, String session) throws SQLException {
	
	String sql ="INSERT INTO notes (id_etudiant,id_matiere,valeur,session) VALUE (?,?,?,?) "+
	             "ON DUPLICATE KEY UPDATE valeur = ? ";
	
	try (Connection conn = getConnection() ; PreparedStatement ps = conn.prepareStatement(sql)){
		ps.setInt(1, idEtudiant);
		ps.setInt(2, idMatiere);
		ps.setDouble(3,valeur);
		ps.setString(4, session);
		ps.setDouble(5,valeur);
		
		ps.executeUpdate();
	}
}

}



/*

package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.EtudiantExeption;
import model.Matiere;
import model.MatiereException;
import model.NoteEtudiant;

public class NoteDAO {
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

	// Lister les matieres du prof connecté
	public List<Matiere> listerMatieresParProf(int idProf) throws SQLException, MatiereException {
		List<Matiere> liste = new ArrayList<>();

		// CORRECTION 1 : Ajout d'espaces en fin de ligne + correction de "coefficient"
		String sql = "SELECT m.id, m.nom, m.coefficient, m.semestre, m.id_parcours, p.libelle " +
		             "FROM matieres m JOIN parcours p ON m.id_parcours = p.id " +
		             "WHERE m.id_prof = ? ORDER BY m.semestre, m.nom";

		try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, idProf);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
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
		return liste;
	}

	// Lister les etudiants du parcours d'une matiere avec leur note
	public List<NoteEtudiant> listerEtudiantsPourMatiere(int idMatiere, String session) throws SQLException, EtudiantExeption {
		List<NoteEtudiant> liste = new ArrayList<>();

		// CORRECTION 2 : Ajout d'espaces à la fin de chaque morceau de requête SQL
		String sql = "SELECT e.id, e.nom, e.prenom, n.valeur " +
		             "FROM etudiants e " +
		             "JOIN matieres m ON e.id_parcours = m.id_parcours " +
		             "LEFT JOIN notes n ON n.id_etudiant = e.id AND n.id_matiere = m.id AND n.session = ? " +
		             "WHERE m.id = ? ORDER BY e.nom, e.prenom";

		try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setString(1, session);
			ps.setInt(2, idMatiere);

			try (ResultSet rs = ps.executeQuery()) {
				while (rs.next()) {
					Object valObj = rs.getObject("valeur");
					Double valeur = (valObj != null) ? ((Number) valObj).doubleValue() : null;

					liste.add(new NoteEtudiant(
							rs.getInt("id"),
							rs.getString("nom"),
							rs.getString("prenom"),
							valeur
					));
				}
			}
		}
		return liste;
	}

	// Inserer une nouvelle note (ou mise a jour de la note)
	public void enregistrerNote(int idEtudiant, int idMatiere, double valeur, String session) throws SQLException {

		// CORRECTION 3 : Espace avant "ON DUPLICATE" + utilisation de VALUES (standard SQL)
		String sql = "INSERT INTO notes (id_etudiant, id_matiere, valeur, session) VALUES (?, ?, ?, ?) " +
		             "ON DUPLICATE KEY UPDATE valeur = ?";

		try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
			ps.setInt(1, idEtudiant);
			ps.setInt(2, idMatiere);
			ps.setDouble(3, valeur);
			ps.setString(4, session);
			ps.setDouble(5, valeur);

			ps.executeUpdate();
		}
	}
}
*/