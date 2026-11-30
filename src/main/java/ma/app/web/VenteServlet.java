package ma.app.web;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.app.model.StockInsuffisantException;
import ma.app.model.VenteDao;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private VenteDao venteDao;

    @Override
    public void init() throws ServletException {
        venteDao = (VenteDao) getServletContext()
            .getAttribute("venteDao");

        if (venteDao == null) {
            throw new ServletException("VenteDao non initialisé.");
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {
            long produitId = Long.parseLong(
                request.getParameter("produitId")
            );

            int quantite = Integer.parseInt(
                request.getParameter("quantite")
            );

            venteDao.vendre(produitId, quantite);

            request.getSession().setAttribute(
                "message", "Vente enregistrée avec succès."
            );

        } catch (StockInsuffisantException e) {

            request.getSession().setAttribute(
                "erreur", e.getMessage()
            );

        } catch ( IllegalArgumentException e) {

            request.getSession().setAttribute(
                "erreur", "Identifiant ou quantité invalide."
            );
        }

        response.sendRedirect(
            request.getContextPath() + "/produits"
        );
    }
}