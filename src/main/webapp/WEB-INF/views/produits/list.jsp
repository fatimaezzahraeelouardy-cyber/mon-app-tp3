
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <title>Liste des produits</title>
</head>

<body>

    <h1>Gestion des produits</h1>

    <p>
        <a href="${pageContext.request.contextPath}/dashboard">
            Retour au tableau de bord
        </a>
    </p>

    <h2>Liste des produits</h2>

    <!-- Message de confirmation -->
    <c:if test="${not empty sessionScope.flash}">
        <p style="color: green;">
            <c:out value="${sessionScope.flash}"/>
        </p>

        <c:remove var="flash" scope="session"/>
    </c:if>

    <!-- Bouton Ajouter -->
    <p>
        <a href="${pageContext.request.contextPath}/produits?action=new">
            Ajouter un nouveau produit
        </a>
    </p>

    <!-- Vérifier si la liste est vide -->
    <c:if test="${empty produits}">
        <p>Aucun produit disponible.</p>
    </c:if>

    <!-- Tableau des produits -->
    <c:if test="${not empty produits}">

        <table border="1" cellpadding="10" cellspacing="0">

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

                <c:forEach var="produit" items="${produits}">

                    <tr>
                        <td>
                            <c:out value="${produit.id}"/>
                        </td>

                        <td>
                            <c:out value="${produit.nom}"/>
                        </td>

                        <td>
                            <c:out value="${produit.description}"/>
                        </td>

                        <td>
                            <fmt:formatNumber
                                value="${produit.prix}"
                                minFractionDigits="2"
                                maxFractionDigits="2"/>
                            DH
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${produit.stock == 0}">
                                    <span style="color: red;">
                                        Rupture de stock
                                    </span>
                                </c:when>

                                <c:otherwise>
                                    <c:out value="${produit.stock}"/>
                                </c:otherwise>
                            </c:choose>
                        </td>

                        <td>

                            <!-- Modifier -->
                            <a href="${pageContext.request.contextPath}/produits?action=edit&id=${produit.id}">
                                Modifier
                            </a>

                            <!-- Supprimer -->
                            <form method="post"
                                  action="${pageContext.request.contextPath}/produits?action=delete"
                                  onsubmit="return confirm('Voulez-vous vraiment supprimer ce produit ?');">

                                <input type="hidden"
                                       name="id"
                                       value="${produit.id}"/>

                                <button type="submit">
                                    Supprimer
                                </button>

                            </form>

                        </td>

                    </tr>

                </c:forEach>

            </tbody>

        </table>

    </c:if>

</body>
</html>
