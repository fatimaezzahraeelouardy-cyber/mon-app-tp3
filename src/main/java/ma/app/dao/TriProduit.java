package ma.app.dao;

import ma.app.model.Produit;

import java.util.Comparator;

/**
 * Liste blanche des tris autorisés. Le texte SQL ne vient JAMAIS de l'utilisateur :
 * toute valeur inconnue retombe sur NOM. Protège contre l'injection par le paramètre "tri".
 */
enum TriProduit {
    NOM("nom ASC, id ASC", Comparator.comparing((Produit p) -> p.getNom().toLowerCase())),
    PRIX("prix ASC, id ASC", Comparator.comparing(Produit::getPrix)),
    PRIX_DESC("prix DESC, id ASC", Comparator.comparing(Produit::getPrix).reversed()),
    STOCK("stock ASC, id ASC", Comparator.comparingInt(Produit::getStock));

    final String clauseSql;
    final Comparator<Produit> comparateur;

    TriProduit(String clauseSql, Comparator<Produit> comparateur) {
        this.clauseSql = clauseSql;
        this.comparateur = comparateur;
    }

    static TriProduit depuis(String valeur) {
        if (valeur != null) {
            switch (valeur) {
                case "prix":      return PRIX;
                case "prix_desc": return PRIX_DESC;
                case "stock":     return STOCK;
                default:          break;
            }
        }
        return NOM;
    }
}
