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
	
	
}
