package ma.app.listener;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.app.dao.ProduitDao;
import ma.app.dao.ProduitDaoJdbc;
import ma.app.dao.VenteDao;
import ma.app.dao.VenteDaoJdbc;

@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // Seule ligne à changer pour passer de la mémoire (ProduitDaoMemoire) à MySQL :
        ProduitDao produitDao = new ProduitDaoJdbc();
        sce.getServletContext().setAttribute("produitDao", produitDao);
        VenteDao venteDao = new VenteDaoJdbc();
        sce.getServletContext().setAttribute("venteDao", venteDao);
    }
}
