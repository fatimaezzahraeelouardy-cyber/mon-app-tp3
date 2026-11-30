package ma.app.listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import ma.app.model.ProduitDao;
import ma.app.model.ProduitDaoJdbc;
import ma.app.model.VenteDao;
import ma.app.model.VenteDaoJdbc;

@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {

        ServletContext context = event.getServletContext();

        ProduitDao produitDao = new ProduitDaoJdbc();
        VenteDao venteDao = new VenteDaoJdbc();

        context.setAttribute("produitDao", produitDao);
        context.setAttribute("venteDao", venteDao);

        context.log("Application démarrée : DAO JDBC initialisés.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        event.getServletContext().log("Application arrêtée.");
    }
}