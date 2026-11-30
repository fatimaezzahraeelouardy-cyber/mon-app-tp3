<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="ma.app.model.Produit" %>

<%
    Produit produit = (Produit) request.getAttribute("produit");

    boolean modification = produit != null;
%>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Formulaire produit</title>
</head>
<body>

<h1>
    <%= modification ? "Modifier le produit" : "Ajouter un produit" %>
</h1>

<% if (request.getAttribute("erreur") != null) { %>
    <p style="color:red">
        <%= request.getAttribute("erreur") %>
    </p>
<% } %>

<form method="post"
      action="${pageContext.request.contextPath}/produits">

    <% if (modification) { %>
        <input type="hidden" name="id" value="<%= produit.getId() %>">
    <% } %>

    <label>Nom :</label>
    <input type="text"
           name="nom"
           required
           value="<%= modification ? produit.getNom() : "" %>">

    <br><br>

    <label>Description :</label>
    <textarea name="description"><%= modification && produit.getDescription() != null
        ? produit.getDescription() : "" %></textarea>

    <br><br>

    <label>Prix :</label>
    <input type="number"
           name="prix"
           step="0.01"
           min="0"
           required
           value="<%= modification ? produit.getPrix() : "" %>">

    <br><br>

    <label>Stock :</label>
    <input type="number"
           name="stock"
           min="0"
           required
           value="<%= modification ? produit.getStock() : "" %>">

    <br><br>

    <button type="submit">Enregistrer</button>

    <a href="${pageContext.request.contextPath}/produits">
        Annuler
    </a>

</form>

</body>
</html>