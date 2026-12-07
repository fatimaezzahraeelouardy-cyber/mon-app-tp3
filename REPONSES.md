# TP 4 : Persistance JDBC — Réponses

**Nom / Prénom :** ______________________  **Groupe :** GINF2

---

## Question 1 : Classes modifiées / inchangées, intérêt du MVC et de l'interface DAO

**Modifiées ou ajoutées (modèle + câblage) :**
- `ProduitDAO` (TP 3) → remplacée par l'interface `ProduitDao`, `ProduitDaoMemoire` et `ProduitDaoJdbc` ;
- `AppInitListener` : une ligne change (`new ProduitDaoJdbc()` au lieu de `new ProduitDaoMemoire()`) ;
- `ProduitServlet` : le type du champ devient `ProduitDao` et les appels sont renommés (`trouverParId`, `creer`, `modifier`, `supprimer`) ; la logique HTTP (validation, PRG, flash) est identique ;
- `list.jsp` : ajout de la liste de tri, des messages d'erreur et du formulaire « Vendre » ;
- `web.xml` (`error-page`), `AuthFilter` (ajout de `/ventes`), `pom.xml` (pilote MySQL).
- Nouvelles classes : `FabriqueConnexion`, `VenteDao`, `VenteDaoJdbc`, `VenteServlet`, exceptions, `erreur-bd.jsp`.

**Inchangées :** `Produit`, `LoginServlet`, `LogoutServlet`, `DashboardServlet`, `ThemeServlet`, `login.jsp`, `form.jsp`, `dashboard.jsp`, `header.jsp`, `404.jsp` (et `AuthFilter` à une URL près).

**Conclusion :** passer de la mémoire à MySQL n'a touché que la couche modèle. Le contrôleur ne connaît que l'interface `ProduitDao` et les vues ne connaissent que des attributs de requête : on peut changer le stockage (Map, JDBC, JPA…) sans réécrire le reste, et tester le contrôleur avec le DAO mémoire. C'est la séparation des responsabilités du MVC.

---

## Question 2 : Pourquoi pas `ORDER BY ?` ; protection contre l'injection ; test `' OR '1'='1`

**Pourquoi pas `ORDER BY ?` :** un `?` d'un `PreparedStatement` représente une **valeur** (littéral) : la requête est analysée et planifiée avant la liaison des paramètres. `ORDER BY ?` trierait par une chaîne constante (« 'prix' ») et non par la colonne `prix` : un nom de colonne est un identifiant, il fait partie de la structure de la requête.

**Comment j'ai empêché l'injection par `tri` :** le texte de la clause `ORDER BY` ne vient jamais de l'utilisateur. Une **liste blanche** (`enum TriProduit`) associe les valeurs acceptées (`nom`, `prix`, `prix_desc`, `stock`) à des clauses SQL écrites en dur ; toute autre valeur (par exemple `nom;DROP TABLE produit`) retombe sur le tri par défaut `nom`. De plus, l'utilisateur MySQL `boutique` n'a pas le droit `DROP`, et le driver refuse par défaut les requêtes multiples.

**Test `' OR '1'='1` :** la recherche utilise `WHERE nom LIKE ?` avec le paramètre `%' OR '1'='1%`. Il est transmis comme **donnée** : MySQL cherche un produit dont le nom contient littéralement ce texte. Résultat : **aucun produit**, la liste n'est pas « ouverte ». Avec une concaténation de chaînes, la condition `OR '1'='1'` serait devenue vraie et tous les produits auraient été renvoyés. (Les `%` et `_` saisis sont en plus échappés pour être cherchés littéralement.)

---

## Question 3 : Faute dans le nom de table de l'INSERT (`ventes`)

- **(a) Avec transaction** : l'`UPDATE` du stock réussit, puis l'`INSERT` échoue (`Table 'boutique.ventes' doesn't exist`) → `rollback()`. Le **stock est inchangé** (5 reste 5), aucune ligne dans `vente`, et l'utilisateur voit la page `erreur-bd.jsp`.
- **(b) Sans `setAutoCommit(false)`** : chaque instruction est validée immédiatement (auto-commit). L'`UPDATE` est définitivement enregistré, l'`INSERT` échoue : le **stock a diminué (5 → 3) sans aucune vente enregistrée**. Les données sont incohérentes et `rollback()` ne peut plus rien annuler.

**Conclusion :** deux écritures qui doivent réussir ou échouer ensemble (atomicité) exigent une **transaction** sur une **même connexion** : `setAutoCommit(false)`, `commit()` si tout va bien, `rollback()` au moindre échec.

---

## Question 4 : Pourquoi recopier le prix unitaire dans `vente` ?

Le prix d'un produit **évolue** (promotion, hausse). Une vente est un fait historique : le client a payé le prix **au moment de la vente**. Si on relisait `produit.prix` à l'affichage, l'historique et les totaux changeraient rétroactivement (et deviendraient faux pour la comptabilité). On **dénormalise** donc volontairement le prix dans la ligne de vente (même logique que les lignes de facture). Cela évite aussi une jointure pour calculer le total d'une vente.
