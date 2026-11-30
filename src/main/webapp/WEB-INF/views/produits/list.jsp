<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="ma.app.model.Produit" %>

<%
    List<Produit> produits =
        (List<Produit>) request.getAttribute("produits");

    String motCle = (String) request.getAttribute("motCle");
    String tri = (String) request.getAttribute("tri");

    if (motCle == null) motCle = "";
    if (tri == null) tri = "nom";

    String message = (String) session.getAttribute("message");
    String erreur = (String) session.getAttribute("erreur");

    session.removeAttribute("message");
    session.removeAttribute("erreur");
%>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Liste des produits</title>
    <style>
        body { font-family: Arial; margin: 30px; }
        table { border-collapse: collapse; width: 100%; }
        th, td { border: 1px solid #ddd; padding: 10px; }
        th { background: #172554; color: white; }
        .success { color: green; }
        .error { color: red; }
        a, button { margin: 4px; }
    </style>
</head>
<body>

<h1>Gestion des produits</h1>

<% if (message != null) { %>
    <p class="success"><%= message %></p>
<% } %>

<% if (erreur != null) { %>
    <p class="error"><%= erreur %></p>
<% } %>

<form method="get" action="${pageContext.request.contextPath}/produits">

    <input type="text"
           name="q"
           placeholder="Rechercher un produit"
           value="<%= motCle %>">

    <select name="tri">
        <option value="nom" <%= "nom".equals(tri) ? "selected" : "" %>>
            Nom
        </option>

        <option value="prix" <%= "prix".equals(tri) ? "selected" : "" %>>
            Prix croissant
        </option>

        <option value="prix_desc"
            <%= "prix_desc".equals(tri) ? "selected" : "" %>>
            Prix décroissant
        </option>

        <option value="stock"
            <%= "stock".equals(tri) ? "selected" : "" %>>
            Stock
        </option>
    </select>

    <button type="submit">Rechercher</button>
</form>

<p>
    <a href="${pageContext.request.contextPath}/produits?action=nouveau">
        Ajouter un produit
    </a>
</p>

<table>
    <thead>
        <tr>
            <th>ID</th>
            <th>Nom</th>
            <th>Description</th>
            <th>Prix</th>
            <th>Stock</th>
            <th>Actions</th>
        </tr>
    </thead>

    <tbody>
    <% if (produits != null) {
        for (Produit p : produits) { %>

        <tr>
            <td><%= p.getId() %></td>
            <td><%= p.getNom() %></td>
            <td><%= p.getDescription() == null ? "" : p.getDescription() %></td>
            <td><%= p.getPrix() %></td>
            <td><%= p.getStock() %></td>

            <td>
                <a href="${pageContext.request.contextPath}/produits?action=modifier&id=<%= p.getId() %>">
                    Modifier
                </a>

                <form method="post"
                      action="${pageContext.request.contextPath}/produits"
                      style="display:inline">

                    <input type="hidden" name="action" value="supprimer">
                    <input type="hidden" name="id" value="<%= p.getId() %>">

                    <button type="submit"
                            onclick="return confirm('Supprimer ce produit ?')">
                        Supprimer
                    </button>
                </form>

                <form method="post"
                      action="${pageContext.request.contextPath}/ventes">

                    <input type="hidden"
                           name="produitId"
                           value="<%= p.getId() %>">

                    <input type="number"
                           name="quantite"
                           min="1"
                           max="<%= p.getStock() %>"
                           required
                           placeholder="Quantité"
                           style="width:80px">

                    <button type="submit"
                            <%= p.getStock() <= 0 ? "disabled" : "" %>>
                        Vendre
                    </button>
                </form>
            </td>
        </tr>

    <%  }
       } %>
    </tbody>
</table>

</body>
</html>