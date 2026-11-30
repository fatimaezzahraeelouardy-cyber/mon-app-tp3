<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Erreur de formulaire</title>
</head>
<body>

<h2>Erreur dans le formulaire</h2>

<p style="color:red">
    ${requestScope.erreur}
</p>

<a href="${pageContext.request.contextPath}/produits">
    Retour à la liste
</a>

</body>
</html>