<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="id">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Login - KosKu</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
<div class="login-wrap">
    <div class="kartu">
        <h1>KosKu</h1>
        <c:if test="${not empty errorLogin}"><div class="error"><c:out value="${errorLogin}"/></div></c:if>
        <c:if test="${not empty error}"><div class="error"><c:out value="${error}"/></div></c:if>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <div class="field">
                <label for="username">Username</label>
                <input type="text" id="username" name="username" value="<c:out value='${param.username}'/>" required autofocus>
            </div>
            <div class="field">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" required>
            </div>
            <button type="submit">Masuk</button>
        </form>
    </div>
</div>
</body>
</html>
