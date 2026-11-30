package ma.app.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ProduitDaoJdbc implements ProduitDao {

    private static final String COLONNES =
        "id, nom, description, prix, stock";

    private Produit versProduit(ResultSet rs) throws SQLException {
        Produit p = new Produit();

        p.setId(rs.getLong("id"));
        p.setNom(rs.getString("nom"));
        p.setDescription(rs.getString("description"));
        p.setPrix(rs.getBigDecimal("prix"));
        p.setStock(rs.getInt("stock"));

        return p;
    }

    @Override
    public List<Produit> trouverTous() {
        String sql = "SELECT " + COLONNES + " FROM produit ORDER BY nom";

        List<Produit> produits = new ArrayList<>();

        try (Connection cn = FabriqueConnexion.obtenirConnexion();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                produits.add(versProduit(rs));
            }

            return produits;

        } catch (SQLException e) {
            throw new DonneesException(
                "Erreur lors de la récupération des produits", e
            );
        }
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {

        String colonneTri;

       
        switch (tri == null ? "nom" : tri) {
            case "prix":
                colonneTri = "prix ASC";
                break;
            case "prix_desc":
                colonneTri = "prix DESC";
                break;
            case "stock":
                colonneTri = "stock ASC";
                break;
            default:
                colonneTri = "nom ASC";
        }

        String sql = "SELECT " + COLONNES
            + " FROM produit "
            + "WHERE nom LIKE ? OR description LIKE ? "
            + "ORDER BY " + colonneTri;

        String recherche = "%" + (motCle == null ? "" : motCle.trim()) + "%";

        List<Produit> produits = new ArrayList<>();

        try (Connection cn = FabriqueConnexion.obtenirConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, recherche);
            ps.setString(2, recherche);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    produits.add(versProduit(rs));
                }
            }

            return produits;

        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la recherche", e);
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {

        String sql = "SELECT " + COLONNES + " FROM produit WHERE id = ?";

        try (Connection cn = FabriqueConnexion.obtenirConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(versProduit(rs));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la recherche par ID", e);
        }
    }

    @Override
    public Produit creer(Produit produit) {

        String sql = "INSERT INTO produit "
            + "(nom, description, prix, stock) VALUES (?, ?, ?, ?)";

        try (Connection cn = FabriqueConnexion.obtenirConnexion();
             PreparedStatement ps = cn.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    produit.setId(rs.getLong(1));
                }
            }

            return produit;

        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la création", e);
        }
    }

    @Override
    public void modifier(Produit produit) {

        String sql = "UPDATE produit SET nom = ?, description = ?, "
            + "prix = ?, stock = ? WHERE id = ?";

        try (Connection cn = FabriqueConnexion.obtenirConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setString(1, produit.getNom());
            ps.setString(2, produit.getDescription());
            ps.setBigDecimal(3, produit.getPrix());
            ps.setInt(4, produit.getStock());
            ps.setLong(5, produit.getId());

            int lignes = ps.executeUpdate();

            if (lignes == 0) {
                throw new DonneesException("Produit introuvable");
            }

        } catch (SQLException e) {
            throw new DonneesException("Erreur lors de la modification", e);
        }
    }

    @Override
    public void supprimer(long id) {

        String sql = "DELETE FROM produit WHERE id = ?";

        try (Connection cn = FabriqueConnexion.obtenirConnexion();
             PreparedStatement ps = cn.prepareStatement(sql)) {

            ps.setLong(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {

          
            if (e.getErrorCode() == 1451) {
                throw new ContrainteException(
                    "Impossible de supprimer ce produit : il possède des ventes.",
                    e
                );
            }

            throw new DonneesException(
                "Erreur lors de la suppression du produit", e
            );
        }
    }
}