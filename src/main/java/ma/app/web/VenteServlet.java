package ma.app.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.app.dao.ProduitDao;
import ma.app.dao.StockInsuffisantException;
import ma.app.dao.VenteDao;
import ma.app.model.Produit;

import java.io.IOException;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    private VenteDao venteDao;
    private ProduitDao produitDao;

    @Override
    public void init() {
        venteDao = (VenteDao) getServletContext().getAttribute("venteDao");
        produitDao = (ProduitDao) getServletContext().getAttribute("produitDao");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.sendRedirect(req.getContextPath() + "/produits");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");

        long id;
        int quantite;
        try {
            id = Long.parseLong(req.getParameter("produitId").trim());
        } catch (NumberFormatException | NullPointerException e) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        Produit produit = produitDao.trouverParId(id).orElse(null);
        if (produit == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {
            quantite = Integer.parseInt(req.getParameter("quantite").trim());
        } catch (NumberFormatException | NullPointerException e) {
            quantite = 0;
        }

        if (quantite <= 0) {
            req.getSession().setAttribute("flashErreur", "La quantité doit être un entier strictement positif.");
        } else {
            try {
                venteDao.vendre(id, quantite);
                req.getSession().setAttribute("flash",
                        "Vente enregistrée : " + quantite + " × « " + produit.getNom() + " ».");
            } catch (StockInsuffisantException e) {
                req.getSession().setAttribute("flashErreur",
                        "Stock insuffisant pour « " + produit.getNom() + " » : " + e.getStockDisponible()
                                + " disponible(s), " + quantite + " demandé(s).");
            }
        }
        resp.sendRedirect(req.getContextPath() + "/produits");   // PRG
    }
}
