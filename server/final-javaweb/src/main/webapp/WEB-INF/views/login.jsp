<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>登录 - 实验室设备预约系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<div class="login-wrap">
    <div class="login-card">
        <h1>实验室设备预约系统</h1>
        <p class="sub">JavaWeb 版 · Servlet + JSP + JDBC</p>

        <c:if test="${not empty error}">
            <div class="alert error">${error}</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login">
            <div class="field">
                <label for="username">用户名</label>
                <input type="text" id="username" name="username" value="${username}"
                       placeholder="请输入用户名" autocomplete="username" required>
            </div>
            <div class="field">
                <label for="password">密码</label>
                <input type="password" id="password" name="password"
                       placeholder="请输入密码" autocomplete="current-password" required>
            </div>
            <button type="submit" class="btn">登 录</button>
        </form>

        <div class="tip">
            演示账号：admin / 123456（管理员）<br>
            student / 123456（学生）
        </div>
    </div>
</div>
</body>
</html>
