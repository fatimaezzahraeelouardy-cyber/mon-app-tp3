package ma.app.dao;

public interface VenteDao {

    /**
     * Diminue le stock et enregistre la vente dans une seule transaction.
     *
     * @throws StockInsuffisantException si le stock ne suffit pas (rien n'est modifié)
     * @throws DonneesException          pour toute autre erreur SQL ou produit inconnu
     */
    void vendre(long produitId, int quantite) throws StockInsuffisantException;
}
