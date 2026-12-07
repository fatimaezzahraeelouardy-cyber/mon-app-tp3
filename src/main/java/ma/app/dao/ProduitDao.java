package ma.app.dao;

import ma.app.model.Produit;

import java.util.List;
import java.util.Optional;

/** Contrat d'accès aux produits : le contrôleur ne dépend que de cette interface. */
public interface ProduitDao {

    List<Produit> trouverTous();

    /** @param motCle filtre sur le nom (peut être null) ; @param tri nom (défaut), prix, prix_desc, stock (peut être null) */
    List<Produit> rechercher(String motCle, String tri);

    Optional<Produit> trouverParId(long id);

    /** Renvoie le produit avec son id. */
    Produit creer(Produit produit);

    void modifier(Produit produit);

    /** @throws ContrainteException si le produit est référencé par une vente */
    void supprimer(long id);
}
