package ma.app.model;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class VenteDaoJdbc implements VenteDao {

    @Override
    public void vendre(long produitId, int quantite) {

        if (quantite <= 0) {
            throw new IllegalArgumentException(
                "La quantité doit être supérieure à zéro."
            );
        }

        String sqlProduit =
            "SELECT prix FROM produit WHERE id = ? FOR UPDATE";

        String sqlStock =
            "UPDATE produit SET stock = stock - ? "
            + "WHERE id = ? AND stock >= ?";

        String sqlVente =
            "INSERT INTO vente (produit_id, quantite, prix_unitaire) "
            + "VALUES (?, ?, ?)";

        try (Connection cn = FabriqueConnexion.obtenirConnexion()) {

            cn.setAutoCommit(false);

            try {
                BigDecimal prix;

                // 1. Lire le prix et verrouiller la ligne du produit.
                try (PreparedStatement ps =
                        cn.prepareStatement(sqlProduit)) {

                    ps.setLong(1, produitId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new DonneesException(
                                "Produit introuvable."
                            );
                        }

                        prix = rs.getBigDecimal("prix");
                    }
                }

            
                try (PreparedStatement ps =
                        cn.prepareStatement(sqlStock)) {

                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);
                    ps.setInt(3, quantite);

                    int lignes = ps.executeUpdate();

                    if (lignes == 0) {
                        throw new StockInsuffisantException(
                            "Stock insuffisant pour effectuer cette vente."
                        );
                    }
                }

               
                try (PreparedStatement ps =
                        cn.prepareStatement(sqlVente)) {

                    ps.setLong(1, produitId);
                    ps.setInt(2, quantite);
                    ps.setBigDecimal(3, prix);

                    ps.executeUpdate();
                }

              
                cn.commit();

            } catch (Exception e) {

            
                try {
                    cn.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                if (e instanceof RuntimeException) {
                    throw (RuntimeException) e;
                }

                throw new DonneesException(
                    "Erreur pendant la vente", e
                );
            }

        } catch (SQLException e) {
            throw new DonneesException(
                "Erreur de connexion ou de transaction", e
            );
        }
    }
}