<%@ page contentType="text/html;charset=UTF-8" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Erreur de base de données</title>
</head>
<body>

<h1>Une erreur est survenue</h1>

<p>
    Impossible de communiquer avec la base de données.
</p>

<p>
    Vérifiez que MySQL est démarré et que la configuration JDBC est correcte.
</p>

<a href="${pageContext.request.contextPath}/produits">
    Retour aux produits
</a>

</body>
</html>