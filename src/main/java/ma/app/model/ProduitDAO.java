
package ma.app.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class ProduitDAO {


    private final ConcurrentHashMap<Long, Produit> produits =
            new ConcurrentHashMap<>();

   
    private final AtomicLong compteur = new AtomicLong(2);

    public ProduitDAO() {

        Produit p1 = new Produit(
                1L,
                "Laptop Dell XPS 13",
                "Ordinateur portable Dell",
                new BigDecimal("9500.00"),
                5
        );

        Produit p2 = new Produit(
                2L,
                "Souris Logitech MX Master",
                "Souris sans fil Logitech",
                new BigDecimal("650.00"),
                20
        );

        produits.put(p1.getId(), p1);
        produits.put(p2.getId(), p2);
    }

 
    public List<Produit> findAll() {

        List<Produit> liste = new ArrayList<>(produits.values());

        liste.sort(Comparator.comparing(Produit::getId));

        return liste;
    }

   
    public Produit findById(Long id) {

        return produits.get(id);
    }


    public void save(Produit produit) {

        if (produit.getId() == null) {
            produit.setId(compteur.incrementAndGet());
        }

        produits.put(produit.getId(), produit);
    }


    public void delete(Long id) {

        produits.remove(id);
    }
}
