
package ma.app.web;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import ma.app.model.Produit;
import ma.app.model.ProduitDAO;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private ProduitDAO dao;

   
    @Override
    public void init() {

        dao = (ProduitDAO) getServletContext()
                .getAttribute("produitDAO");
    }


    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

      
        if ("new".equals(action)) {

            req.setAttribute("produit", new Produit());

            req.getRequestDispatcher(
                "/WEB-INF/views/produits/form.jsp"
            ).forward(req, resp);

        }

    
        else if ("edit".equals(action)) {

            try {

                Long id = Long.valueOf(req.getParameter("id"));

                Produit produit = dao.findById(id);

                if (produit == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                req.setAttribute("produit", produit);

                req.getRequestDispatcher(
                    "/WEB-INF/views/produits/form.jsp"
                ).forward(req, resp);

            } catch (NumberFormatException e) {

                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }

        }

      
        else {

            req.setAttribute("produits", dao.findAll());

            req.getRequestDispatcher(
                "/WEB-INF/views/produits/list.jsp"
            ).forward(req, resp);
        }
    }


    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");

      
        if ("delete".equals(action)) {

            try {

                Long id = Long.valueOf(req.getParameter("id"));

                Produit produit = dao.findById(id);

                if (produit == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

                dao.delete(id);

                HttpSession session = req.getSession();
                session.setAttribute(
                    "flash",
                    "Produit supprimé avec succès."
                );

                resp.sendRedirect(
                    req.getContextPath() + "/produits"
                );

            } catch (NumberFormatException e) {

                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }

            return;
        }



        String idParam = req.getParameter("id");
        String nom = req.getParameter("nom");
        String description = req.getParameter("description");
        String prixParam = req.getParameter("prix");
        String stockParam = req.getParameter("stock");

        Map<String, String> erreurs = new HashMap<>();

        Long id = null;
        BigDecimal prix = null;
        int stock = 0;

       
        if (idParam != null && !idParam.isBlank()) {

            try {
                id = Long.valueOf(idParam);

                if (dao.findById(id) == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }

            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }

  
        if (nom == null || nom.trim().length() < 2
                || nom.trim().length() > 50) {

            erreurs.put(
                "nom",
                "Le nom est obligatoire et doit contenir entre 2 et 50 caractères."
            );
        }

     
        if (prixParam == null || prixParam.isBlank()) {

            erreurs.put("prix", "Le prix est obligatoire.");

        } else {

            try {

                prix = new BigDecimal(prixParam.trim());

                if (prix.compareTo(BigDecimal.ZERO) <= 0) {
                    erreurs.put(
                        "prix",
                        "Le prix doit être strictement positif."
                    );
                }

            } catch (NumberFormatException e) {

                erreurs.put(
                    "prix",
                    "Veuillez saisir un prix décimal valide."
                );
            }
        }

     
        if (stockParam == null || stockParam.isBlank()) {

            stock = 0;

        } else {

            try {

                stock = Integer.parseInt(stockParam.trim());

                if (stock < 0) {
                    erreurs.put(
                        "stock",
                        "Le stock doit être supérieur ou égal à zéro."
                    );
                }

            } catch (NumberFormatException e) {

                erreurs.put(
                    "stock",
                    "Le stock doit être un entier valide."
                );
            }
        }

       
        if (description != null && description.length() > 255) {

            erreurs.put(
                "description",
                "La description ne doit pas dépasser 255 caractères."
            );
        }

      
        Produit produit = new Produit(
            id,
            nom == null ? "" : nom.trim(),
            description == null ? "" : description,
            prix,
            stock
        );

   
        if (!erreurs.isEmpty()) {

            req.setAttribute("erreurs", erreurs);
            req.setAttribute("produit", produit);

            req.getRequestDispatcher(
                "/WEB-INF/views/produits/form.jsp"
            ).forward(req, resp);

            return;
        }

    
        dao.save(produit);

   
        HttpSession session = req.getSession();

        if (id == null) {

            session.setAttribute(
                "flash",
                "Produit ajouté avec succès."
            );

        } else {

            session.setAttribute(
                "flash",
                "Produit modifié avec succès."
            );
        }

   
        resp.sendRedirect(
            req.getContextPath() + "/produits"
        );
    }
}
