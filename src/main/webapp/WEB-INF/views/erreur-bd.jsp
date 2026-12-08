<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="fr">
<head>
    <title>Erreur base de données</title>
    <jsp:include page="/WEB-INF/views/header.jsp"/>
</head>
<body class="${cookie.theme.value == 'dark' ? 'dark' : ''}">
    <h1>Service indisponible</h1>
    <div class="alerte">
        Un problème est survenu avec la base de données. Veuillez réessayer dans quelques instants.
    </div>
    <p><a href="${ctx}/dashboard">Retour au tableau de bord</a></p>
</body>
</html>
