package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.Utilisateur;

public class UtilisateurDAO {
   
    public Utilisateur authentifier(String email, String motDePasse) throws SQLException {
        String sql = "SELECT id, email, role, id_etudiant, id_prof FROM utilisateurs WHERE email = ? AND mot_de_passe = ?";
        try (Connection conn = ConnexionDB.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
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
