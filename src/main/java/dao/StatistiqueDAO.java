package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatistiqueDAO {

    /**
     * Compte le nombre total d'éléments pour chaque table de la base.
     */
    public Map<String, Integer> getCompteursGlobaux() throws SQLException {
        Map<String, Integer> compteurs = new HashMap<>();
        String[] tables = {"etudiants", "professeurs", "parcours", "matieres"};

        try (Connection conn = ConnexionDB.getConnection()) {
            for (String table : tables) {
                compteurs.put(table, compterLignes(conn, table));
            }
        }
        return compteurs;
    }

    /**
     * Méthode utilitaire privée pour exécuter un SELECT COUNT(*) sur une table.
     */
    private int compterLignes(Connection conn, String nomTable) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + nomTable;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /**
     * Récupère l'effectif et la moyenne générale de chaque parcours.
     */
    public List<String[]> getStatsParParcours() throws SQLException {
        List<String[]> resultats = new ArrayList<>();
        String sql = "SELECT p.code, p.libelle, "
                   + "COUNT(DISTINCT e.id) AS nb_etu, "
                   + "ROUND(AVG(n.valeur), 2) AS moy_parcours "
                   + "FROM parcours p "
                   + "LEFT JOIN etudiants e ON e.id_parcours = p.id "
                   + "LEFT JOIN notes n ON n.id_etudiant = e.id "
                   + "GROUP BY p.id, p.code, p.libelle "
                   + "ORDER BY p.code";

        try (Connection conn = ConnexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                resultats.add(extraireLigneParcours(rs));
            }
        }
        return resultats;
    }

    /**
     * Transforme une ligne du ResultSet en tableau de chaînes formatées.
     */
    private String[] extraireLigneParcours(ResultSet rs) throws SQLException {
        Object moyenne = rs.getObject("moy_parcours");
        String moyenneTexte = (moyenne != null) ? moyenne + " / 20" : "Aucune note";

        return new String[]{
            rs.getString("code"),
            rs.getString("libelle"),
            String.valueOf(rs.getInt("nb_etu")),
            moyenneTexte
        };
    }
}
