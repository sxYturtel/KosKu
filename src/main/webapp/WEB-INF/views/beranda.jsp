<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <title>Beranda - KosKu</title>
</head>
<body>
    <h1>Halo, <c:out value="${sessionScope.user.nama}"/></h1>
    <p>Masuk sebagai <c:out value="${sessionScope.user.role}"/></p>

    <h2>Menu</h2>
    <ul>
        <c:forEach var="item" items="${menu}">
            <li><c:out value="${item}"/></li>
        </c:forEach>
    </ul>

    <a href="${pageContext.request.contextPath}/logout">Logout</a>
</body>
</html>
