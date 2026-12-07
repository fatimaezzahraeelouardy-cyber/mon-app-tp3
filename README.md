# mon-app — TP 4 : Persistance JDBC (suite du TP 3)

Environnement : Tomcat 10.1, Jakarta EE (jakarta.*), Java 17, Maven.

## Base de données

1. Exécuter `sql/boutique.sql` dans MySQL (en root).
2. Vérifier `src/main/resources/db.properties` (copie de `db.properties.example`, ignoré par git).

## Lancer le projet

1. Construire le WAR : `mvn clean package` -> `target/mon-app.war`
2. Copier `mon-app.war` dans `TOMCAT/webapps/` et démarrer Tomcat 10.1
   (ou, dans Eclipse/IntelliJ, ajouter le projet à un serveur Tomcat 10.1).
3. Ouvrir http://localhost:8080/mon-app/  (contexte = nom du WAR ; adaptez si le vôtre est `/app`)

Identifiants : `admin` / `password`

## Structure

- `model/` : `Produit`
- `dao/` : `ProduitDao` (interface), `ProduitDaoMemoire`, `ProduitDaoJdbc`, `VenteDao`, `VenteDaoJdbc`, `FabriqueConnexion`, exceptions (`DonneesException`, `ContrainteException`, `StockInsuffisantException`)
- `web/` : `LoginServlet`, `LogoutServlet`, `DashboardServlet`, `ProduitServlet`, `VenteServlet`, `ThemeServlet` (bonus)
- `filter/AuthFilter` : contrôle d'accès
- `listener/AppInitListener` : crée le DAO au démarrage
- `webapp/WEB-INF/views/` : JSP (EL + JSTL, aucun scriptlet)
