package ma.app.dao;

import ma.app.model.Produit;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProduitDaoJdbc implements ProduitDao {

    private static final String COLONNES = "id, nom, description, prix, stock";
    private static final int MYSQL_ER_ROW_IS_REFERENCED = 1451;

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        boolean filtre = motCle != null && !motCle.trim().isEmpty();
        // Un « ? » ne peut pas remplacer un nom de colonne (ce n'est pas une valeur) :
        // la clause ORDER BY vient d'une liste blanche (TriProduit), jamais de la saisie.
        String sql = "SELECT " + COLONNES + " FROM produit"
                + (filtre ? " WHERE nom LIKE ?" : "")
                + " ORDER BY " + TriProduit.depuis(tri).clauseSql;

        try (Connection cn = FabriqueConnexion.obtenir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            if (filtre) {
                ps.setString(1, "%" + echapperLike(motCle.trim()) + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Produit> resultat = new ArrayList<>();
                while (rs.next()) {
                    resultat.add(versProduit(rs));
                }
                return resultat;
            }
        } catch (SQLException e) {
            throw new DonneesException("Impossible de lister les produits", e);
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        String sql = "SELECT " + COLONNES + " FROM produit WHERE id = ?";
        try (Connection cn = FabriqueConnexion.obtenir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(versProduit(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DonneesException("Impossible de lire le produit " + id, e);
        }
    }

    @Override
    public Produit creer(Produit produit) {
        String sql = "INSERT INTO produit (nom, description, prix, stock) VALUES (?, ?, ?, ?)";
        try (Connection cn = FabriqueConnexion.obtenir();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    produit.setId(cles.getLong(1));
                }
            }
            return produit;
        } catch (SQLException e) {
            throw new DonneesException("Impossible de créer le produit", e);
        }
    }

    @Override
    public void modifier(Produit produit) {
        String sql = "UPDATE produit SET nom = ?, description = ?, prix = ?, stock = ? WHERE id = ?";
        try (Connection cn = FabriqueConnexion.obtenir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.setLong(5, produit.getId());
            if (ps.executeUpdate() == 0) {
                throw new DonneesException("Produit introuvable : " + produit.getId());
            }
        } catch (SQLException e) {
            throw new DonneesException("Impossible de modifier le produit " + produit.getId(), e);
        }
    }

    @Override
    public void supprimer(long id) {
        String sql = "DELETE FROM produit WHERE id = ?";
        try (Connection cn = FabriqueConnexion.obtenir();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            if (e instanceof SQLIntegrityConstraintViolationException
                    || e.getErrorCode() == MYSQL_ER_ROW_IS_REFERENCED) {
                throw new ContrainteException("Le produit " + id + " est référencé par des ventes", e);
            }
            throw new DonneesException("Impossible de supprimer le produit " + id, e);
        }
    }

    private Produit versProduit(ResultSet rs) throws SQLException {
        return new Produit(
                rs.getLong("id"),
                rs.getString("nom"),
                rs.getString("description"),
                rs.getBigDecimal("prix"),
                rs.getInt("stock"));
    }

    /** Neutralise % et _ saisis par l'utilisateur pour qu'ils soient cherchés littéralement. */
    private static String echapperLike(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
