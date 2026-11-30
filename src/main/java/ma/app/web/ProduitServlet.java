package ma.app.web;

import java.io.IOException;
import java.math.BigDecimal;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import ma.app.model.ContrainteException;
import ma.app.model.DonneesException;
import ma.app.model.Produit;
import ma.app.model.ProduitDao;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ProduitDao dao;

    @Override
    public void init() throws ServletException {
        dao = (ProduitDao) getServletContext()
            .getAttribute("produitDao");

        if (dao == null) {
            throw new ServletException("ProduitDao non initialisé.");
        }
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        try {
            if ("nouveau".equals(action)) {
                request.getRequestDispatcher(
                    "/WEB-INF/views/produits/form.jsp"
                ).forward(request, response);
                return;
            }

            if ("modifier".equals(action)) {
                long id = Long.parseLong(request.getParameter("id"));

                Produit produit = dao.trouverParId(id)
                    .orElseThrow(() ->
                        new DonneesException("Produit introuvable"));

                request.setAttribute("produit", produit);

                request.getRequestDispatcher(
                    "/WEB-INF/views/produits/form.jsp"
                ).forward(request, response);
                return;
            }

            String motCle = request.getParameter("q");
            String tri = request.getParameter("tri");

            request.setAttribute(
                "produits",
                dao.rechercher(motCle, tri)
            );

            request.setAttribute("motCle", motCle);
            request.setAttribute("tri", tri == null ? "nom" : tri);

            request.getRequestDispatcher(
                "/WEB-INF/views/produits/liste.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Identifiant invalide"
            );
        } catch (DonneesException e) {
            throw e;
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        try {
            if ("supprimer".equals(action)) {
                long id = Long.parseLong(request.getParameter("id"));
                dao.supprimer(id);

                request.getSession().setAttribute(
                    "message", "Produit supprimé avec succès."
                );

            } else {
                String idParam = request.getParameter("id");
                String nom = request.getParameter("nom");
                String description = request.getParameter("description");
                BigDecimal prix = new BigDecimal(
                    request.getParameter("prix")
                );
                int stock = Integer.parseInt(
                    request.getParameter("stock")
                );

                if (nom == null || nom.trim().isEmpty()
                        || prix.compareTo(BigDecimal.ZERO) < 0
                        || stock < 0) {
                    throw new IllegalArgumentException(
                        "Veuillez vérifier les informations du produit."
                    );
                }

                Produit produit = new Produit(
                    nom.trim(),
                    description,
                    prix,
                    stock
                );

                if (idParam == null || idParam.isBlank()) {
                    dao.creer(produit);

                    request.getSession().setAttribute(
                        "message", "Produit ajouté avec succès."
                    );
                } else {
                    produit.setId(Long.parseLong(idParam));
                    dao.modifier(produit);

                    request.getSession().setAttribute(
                        "message", "Produit modifié avec succès."
                    );
                }
            }

            response.sendRedirect(
                request.getContextPath() + "/produits"
            );

        } catch (ContrainteException e) {
            request.getSession().setAttribute("erreur", e.getMessage());

            response.sendRedirect(
                request.getContextPath() + "/produits"
            );

        } catch ( IllegalArgumentException e) {
            request.setAttribute("erreur", e.getMessage());

            request.getRequestDispatcher(
                "/WEB-INF/views/produits/erreur-formulaire.jsp"
            ).forward(request, response);
        }
    }
}