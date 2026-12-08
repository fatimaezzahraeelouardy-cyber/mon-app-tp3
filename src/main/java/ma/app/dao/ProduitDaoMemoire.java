package ma.app.dao;

import ma.app.model.Produit;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/** DAO en mémoire (TP 3, thread-safe) : conservé pour comparaison et tests. */
public class ProduitDaoMemoire implements ProduitDao {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public ProduitDaoMemoire() {
        creer(new Produit(null, "Laptop", "Dell XPS 13", new BigDecimal("9500.00"), 5));
        creer(new Produit(null, "Souris", "Logitech MX Master", new BigDecimal("650.00"), 20));
    }

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String aiguille = motCle == null ? "" : motCle.trim().toLowerCase(Locale.ROOT);
        return produits.values().stream()
                .filter(p -> aiguille.isEmpty()
                        || (p.getNom() != null && p.getNom().toLowerCase(Locale.ROOT).contains(aiguille)))
                .sorted(TriProduit.depuis(tri).comparateur)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        return Optional.ofNullable(produits.get(id));
    }

    @Override
    public Produit creer(Produit produit) {
        produit.setId(sequence.incrementAndGet());
        produits.put(produit.getId(), produit);
        return produit;
    }

    @Override
    public void modifier(Produit produit) {
        if (produit.getId() == null || !produits.containsKey(produit.getId())) {
            throw new DonneesException("Produit introuvable : " + produit.getId());
        }
        produits.put(produit.getId(), produit);
    }

    @Override
    public void supprimer(long id) {
        produits.remove(id);
    }
}
