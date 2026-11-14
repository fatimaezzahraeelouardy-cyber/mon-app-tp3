
package ma.app.listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import ma.app.model.ProduitDAO;

@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {

        ServletContext context = event.getServletContext();

    
        ProduitDAO dao = new ProduitDAO();

        context.setAttribute("produitDAO", dao);

        System.out.println("Application démarrée : ProduitDAO initialisé.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {

        System.out.println("Application arrêtée.");
    }
}
