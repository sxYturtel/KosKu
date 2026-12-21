<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <title>Login - KosKu</title>
</head>
<body>
    <h1>KosKu</h1>
    <h2>Login</h2>

    <c:if test="${not empty error}">
        <p style="color: red;"><c:out value="${error}"/></p>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/login">
        <p>
            <label for="username">Username</label><br>
            <input type="text" id="username" name="username" value="<c:out value='${param.username}'/>" required>
        </p>
        <p>
            <label for="password">Password</label><br>
            <input type="password" id="password" name="password" required>
        </p>
        <button type="submit">Masuk</button>
    </form>
</body>
</html>
