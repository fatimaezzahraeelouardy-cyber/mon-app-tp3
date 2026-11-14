
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <title>Connexion</title>
</head>

<body>

    <h1>Connexion à l'application</h1>

    <!-- Afficher le message d'erreur -->
    <c:if test="${not empty erreur}">
        <p style="color: red;">
            <c:out value="${erreur}"/>
        </p>
    </c:if>

    <!-- Formulaire de connexion -->
    <form method="post"
          action="${pageContext.request.contextPath}/login">

        <div>
            <label>Nom d'utilisateur :</label>

            <input type="text"
                   name="username"
                   value="<c:out value='${username}'/>"
                   required>
        </div>

        <br>

        <div>
            <label>Mot de passe :</label>

            <input type="password"
                   name="password"
                   required>
        </div>

        <br>

        <button type="submit">Se connecter</button>

    </form>

</body>
</html>
