package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Utilisateur;

public class UtilisateurDAO {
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

    public Utilisateur authentifier(String email, String motDePasse) throws SQLException {
        String sql = "SELECT id, email, role, id_etudiant, id_prof FROM utilisateurs WHERE email = ? AND mot_de_passe = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, motDePasse);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Integer idEtudiant = (Integer) rs.getObject("id_etudiant");
                    Integer idProf = (Integer) rs.getObject("id_prof");
                    return new Utilisateur(
                        rs.getInt("id"),
                        rs.getString("email"),
                        rs.getString("role"),
                        idEtudiant,
                        idProf
                    );
                }
            }
        }
        return null; // Identifiants incorrects
    }
}
