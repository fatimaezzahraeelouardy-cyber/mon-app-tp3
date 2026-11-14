
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Tableau de bord</title>
</head>
<body>

    <h1>Bienvenue <c:out value="${user}"/> !</h1>

    <p>Vous êtes connecté à l'application de gestion des produits.</p>

    <h2>Menu principal</h2>

    <ul>
        <li>
            <a href="${pageContext.request.contextPath}/produits">
                Gérer les produits
            </a>
        </li>

        <li>
            <a href="${pageContext.request.contextPath}/logout">
                Déconnexion
            </a>
        </li>
    </ul>

</body>
</html>
