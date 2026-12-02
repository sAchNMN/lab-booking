<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>设备列表 - 实验室设备预约系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>

<div class="topbar">
    <div class="brand">实验室设备预约系统<span>JavaWeb 版</span></div>
    <nav>
        <a href="${pageContext.request.contextPath}/device/list" class="active">设备列表</a>
        <a href="${pageContext.request.contextPath}/booking/list">预约记录</a>
        <span class="user">${loginUser.realName}</span>
        <a href="${pageContext.request.contextPath}/logout">退出</a>
    </nav>
</div>

<div class="container">
    <div class="card">
        <h2 class="page-title">可预约设备</h2>
        <p class="page-desc">共 ${devices.size()} 台设备，选择一台发起预约申请。</p>

        <form class="toolbar" method="get" action="${pageContext.request.contextPath}/device/list">
            <input type="text" name="keyword" value="${keyword}" placeholder="按名称 / 编号 / 位置搜索">
            <button type="submit" class="btn">搜索</button>
            <a class="btn ghost" href="${pageContext.request.contextPath}/device/list">重置</a>
        </form>

        <c:choose>
            <c:when test="${empty devices}">
                <div class="empty">没有找到符合条件的设备</div>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                    <tr>
                        <th>编号</th>
                        <th>设备名称</th>
                        <th>分类</th>
                        <th>存放位置</th>
                        <th>状态</th>
                        <th style="width:110px">操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="d" items="${devices}">
                        <tr>
                            <td>${d.code}</td>
                            <td>${d.name}</td>
                            <td>${d.categoryName}</td>
                            <td>${d.location}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${d.status == 0}"><span class="tag green">可预约</span></c:when>
                                    <c:when test="${d.status == 1}"><span class="tag amber">维修中</span></c:when>
                                    <c:otherwise><span class="tag gray">已停用</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${d.status == 0}">
                                        <a class="btn small"
                                           href="${pageContext.request.contextPath}/booking/create?deviceId=${d.id}">预约</a>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="tag gray">不可预约</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>
</div>

</body>
</html>
