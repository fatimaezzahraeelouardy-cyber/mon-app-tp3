package ma.app.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ProduitDaoMemoire implements ProduitDao {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong compteur = new AtomicLong(0);

    @Override
    public List<Produit> trouverTous() {
        return new ArrayList<>(produits.values());
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String recherche = motCle == null ? "" : motCle.toLowerCase();

        List<Produit> resultat = new ArrayList<>();

        for (Produit p : produits.values()) {
            if (p.getNom().toLowerCase().contains(recherche)
                    || (p.getDescription() != null
                    && p.getDescription().toLowerCase().contains(recherche))) {
                resultat.add(p);
            }
        }

        Comparator<Produit> comparator;

        switch (tri == null ? "nom" : tri) {
            case "prix":
                comparator = Comparator.comparing(Produit::getPrix);
                break;
            case "prix_desc":
                comparator = Comparator.comparing(Produit::getPrix).reversed();
                break;
            case "stock":
                comparator = Comparator.comparingInt(Produit::getStock);
                break;
            default:
                comparator = Comparator.comparing(
                    Produit::getNom,
                    String.CASE_INSENSITIVE_ORDER
                );
        }

        resultat.sort(comparator);
        return resultat;
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        return Optional.ofNullable(produits.get(id));
    }

    @Override
    public Produit creer(Produit produit) {
        long id = compteur.incrementAndGet();

        Produit nouveau = new Produit(
            id,
            produit.getNom(),
            produit.getDescription(),
            produit.getPrix(),
            produit.getStock()
        );

        produits.put(id, nouveau);
        return nouveau;
    }

    @Override
    public void modifier(Produit produit) {
        if (!produits.containsKey(produit.getId())) {
            throw new DonneesException("Produit introuvable");
        }

        produits.put(produit.getId(), produit);
    }

    @Override
    public void supprimer(long id) {
        produits.remove(id);
    }
}