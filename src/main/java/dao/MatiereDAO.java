package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.Matiere;
import model.MatiereException;

public class MatiereDAO {

    private static final String SELECT_BASE =
        "SELECT m.id, m.nom, m.coefficient, m.semestre, m.id_parcours, " +
        "p.libelle AS libelle_parcours, m.description " +
        "FROM matieres m " +
        "INNER JOIN parcours p ON m.id_parcours = p.id ";

    // Lister toutes les matières d'un parcours donné (triées par semestre puis par nom)
    public List<Matiere> listerParParcours(int idParcours) throws SQLException, MatiereException {
        List<Matiere> liste = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE m.id_parcours = ? ORDER BY m.semestre, m.nom";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idParcours);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapperMatiere(rs));
                }
            }
        }
        return liste;
    }

    // Lister toutes les matières (tous parcours confondus)
    public List<Matiere> listerToutesLesMatieres() throws SQLException, MatiereException {
        List<Matiere> liste = new ArrayList<>();
        String sql = SELECT_BASE + "ORDER BY p.code, m.semestre, m.nom";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(mapperMatiere(rs));
            }
        }
        return liste;
    }

    // Trouver une matière par son ID
    public Matiere trouverParId(int id) throws SQLException, MatiereException {
        String sql = SELECT_BASE + "WHERE m.id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapperMatiere(rs);
                }
            }
        }
        return null;
    }

    // Méthode interne de mapping ResultSet -> Matiere (constructeur à 7 paramètres)
    private Matiere mapperMatiere(ResultSet rs) throws SQLException, MatiereException {
        return new Matiere(
            rs.getInt("id"),
            rs.getString("nom"),
            rs.getInt("coefficient"),
            rs.getInt("semestre"),
            rs.getInt("id_parcours"),
            rs.getString("libelle_parcours"),
            rs.getString("description")
        );
    }
}
