
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <title>Formulaire produit</title>
</head>

<body>

    <h1>
        <c:choose>
            <c:when test="${empty produit.id}">
                Ajouter un produit
            </c:when>
            <c:otherwise>
                Modifier un produit
            </c:otherwise>
        </c:choose>
    </h1>

    <!-- Afficher les erreurs -->
    <c:if test="${not empty erreurs}">
        <div style="color: red;">
            <h3>Veuillez corriger les erreurs suivantes :</h3>

            <ul>
                <c:forEach var="erreur" items="${erreurs}">
                    <li>
                        <c:out value="${erreur.value}"/>
                    </li>
                </c:forEach>
            </ul>
        </div>
    </c:if>

    <!-- Formulaire -->
    <form method="post"
          action="${pageContext.request.contextPath}/produits">

        <!-- ID caché : utilisé uniquement pour la modification -->
        <c:if test="${not empty produit.id}">
            <input type="hidden" name="id" value="${produit.id}"/>
        </c:if>

        <!-- Nom -->
        <div>
            <label for="nom">Nom du produit :</label>
            <br>

            <input type="text"
                   id="nom"
                   name="nom"
                   value="<c:out value='${produit.nom}'/>"
                   required
                   minlength="2"
                   maxlength="50"/>
        </div>

        <br>

        <!-- Description -->
        <div>
            <label for="description">Description :</label>
            <br>

            <textarea id="description"
                      name="description"
                      rows="4"
                      cols="40"
                      maxlength="255"><c:out value="${produit.description}"/></textarea>
        </div>

        <br>

        <!-- Prix -->
        <div>
            <label for="prix">Prix (DH) :</label>
            <br>

            <input type="number"
                   id="prix"
                   name="prix"
                   value="${produit.prix}"
                   step="0.01"
                   min="0.01"
                   required/>
        </div>

        <br>

        <!-- Stock -->
        <div>
            <label for="stock">Quantité en stock :</label>
            <br>

            <input type="number"
                   id="stock"
                   name="stock"
                   value="${produit.stock}"
                   min="0"
                   step="1"
                   required/>
        </div>

        <br>

        <!-- Bouton -->
        <button type="submit">Enregistrer</button>

    </form>

    <br>

    <a href="${pageContext.request.contextPath}/produits">
        Retour à la liste des produits
    </a>

</body>
</html>
