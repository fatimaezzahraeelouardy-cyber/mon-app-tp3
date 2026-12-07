package ma.app.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class VenteDaoJdbc implements VenteDao {

    @Override
    public void vendre(long produitId, int quantite) throws StockInsuffisantException {
        // UNE seule connexion pour les deux écritures : la transaction est liée à la connexion.
        try (Connection cn = FabriqueConnexion.obtenir()) {
            try {
                cn.setAutoCommit(false);

                // Verrouille la ligne produit jusqu'au commit : deux ventes simultanées ne se croisent pas.
                java.math.BigDecimal prix;
                int stock;
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT prix, stock FROM produit WHERE id = ? FOR UPDATE")) {
                    ps.setLong(1, produitId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new DonneesException("Produit introuvable : " + produitId);
                        }
                        prix = rs.getBigDecimal("prix");
                        stock = rs.getInt("stock");
                    }
                }
                if (stock < quantite) {
                    throw new StockInsuffisantException(stock, quantite);
                }

                // 1re écriture : diminuer le stock (garde-fou "stock >= ?" en plus)
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?")) {
                    ps.setInt(1, quantite);
                    ps.setLong(2, produitId);
                    ps.setInt(3, quantite);
                    if (ps.executeUpdate() != 1) {
                        throw new StockInsuffisantException(stock, quantite);
                    }
                }

                // 2e écriture : la vente, avec le prix unitaire AU MOMENT de la vente
                try (PreparedStatement ps = cn.prepareStatement(
                        "INSERT INTO vente (produit_id, quantite, prix_unitaire) VALUES (?, ?, ?)")) {
                    ps.setLong(1, produitId);
                    ps.setInt(2, quantite);
                    ps.setBigDecimal(3, prix);
                    ps.executeUpdate();
                }

                cn.commit();

            } catch (SQLException | RuntimeException | StockInsuffisantException e) {
                annuler(cn, e);
                if (e instanceof SQLException) {
                    throw new DonneesException("Vente annulée (produit " + produitId + ")", e);
                }
                throw e;
            } finally {
                try {
                    cn.setAutoCommit(true);   // remet la connexion dans son état normal (utile avec un pool)
                } catch (SQLException ignore) {
                    // la connexion va être fermée
                }
            }
        } catch (SQLException e) {
            throw new DonneesException("Connexion à la base impossible", e);
        }
    }

    private static void annuler(Connection cn, Exception cause) {
        try {
            cn.rollback();
        } catch (SQLException e) {
            cause.addSuppressed(e);
        }
    }
}
