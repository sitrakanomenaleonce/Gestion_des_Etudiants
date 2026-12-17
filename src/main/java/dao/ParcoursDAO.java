package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.MatiereException;
import model.Parcours;

public class ParcoursDAO {

    public List<Parcours> listerTousLesParcours() throws MatiereException {
        List<Parcours> liste = new ArrayList<>();
        String sql = "SELECT id, code, libelle FROM parcours ORDER BY code";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                liste.add(mapperParcours(rs));
            }
        } catch (SQLException e) {
            throw new MatiereException("Erreur lors de la récupération des parcours : " + e.getMessage());
        }
        return liste;
    }

    public void ajouterParcours(Parcours p) throws MatiereException {
        if (p == null) {
            throw new MatiereException("Le parcours à ajouter ne peut pas être null.");
        }
        String sql = "INSERT INTO parcours (code, libelle) VALUES (?, ?)";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getCode().trim());
            ps.setString(2, p.getLibelle().trim());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new MatiereException("Erreur lors de l'ajout du parcours : " + e.getMessage());
        }
    }

    public Parcours trouverParId(int id) throws MatiereException {
        String sql = "SELECT id, code, libelle FROM parcours WHERE id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapperParcours(rs);
                }
            }
        } catch (SQLException e) {
            throw new MatiereException("Erreur lors de la recherche du parcours ID " + id + " : " + e.getMessage());
        }
        return null;
    }

    public void modifierParcours(Parcours p) throws MatiereException {
        if (p == null) {
            throw new MatiereException("Le parcours à modifier ne peut pas être null.");
        }
        String sql = "UPDATE parcours SET code = ?, libelle = ? WHERE id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getCode().trim());
            ps.setString(2, p.getLibelle().trim());
            ps.setInt(3, p.getId());
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new MatiereException("Erreur lors de la modification du parcours : " + e.getMessage());
        }
    }

    public void supprimerParcours(int id) throws MatiereException {
        String sql = "DELETE FROM parcours WHERE id = ?";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new MatiereException("Impossible de supprimer le parcours (vérifiez s'il contient des matières) : " + e.getMessage());
        }
    }

    private Parcours mapperParcours(ResultSet rs) throws SQLException, MatiereException {
        return new Parcours(
            rs.getInt("id"),
            rs.getString("code"),
            rs.getString("libelle")
        );
    }
}

