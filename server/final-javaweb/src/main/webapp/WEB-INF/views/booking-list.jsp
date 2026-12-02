<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>预约记录 - 实验室设备预约系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>

<div class="topbar">
    <div class="brand">实验室设备预约系统<span>JavaWeb 版</span></div>
    <nav>
        <a href="${pageContext.request.contextPath}/device/list">设备列表</a>
        <a href="${pageContext.request.contextPath}/booking/list" class="active">预约记录</a>
        <span class="user">${loginUser.realName}</span>
        <a href="${pageContext.request.contextPath}/logout">退出</a>
    </nav>
</div>

<div class="container">
    <div class="card">
        <h2 class="page-title">预约记录</h2>
        <p class="page-desc">
            <c:choose>
                <c:when test="${loginUser.role == 1}">管理员视图：显示全部用户的预约申请。</c:when>
                <c:otherwise>学生视图：仅显示你自己的预约申请。</c:otherwise>
            </c:choose>
        </p>

        <c:if test="${not empty sessionScope.flash}">
            <div class="alert success">${sessionScope.flash}</div>
            <c:remove var="flash" scope="session"/>
        </c:if>

        <c:choose>
            <c:when test="${empty bookings}">
                <div class="empty">还没有预约记录，去设备列表发起一条吧</div>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                    <tr>
                        <th>设备</th>
                        <th>申请人</th>
                        <th>预约时段</th>
                        <th>用途</th>
                        <th>状态</th>
                        <th>审批意见</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="b" items="${bookings}">
                        <tr>
                            <td>
                                <div>${b.deviceName}</div>
                                <div style="font-size:12px;color:#9aa5b4">${b.deviceCode} · ${b.deviceLocation}</div>
                            </td>
                            <td>${b.userName}</td>
                            <td style="white-space:nowrap">
                                    ${fn:replace(b.startTime, 'T', ' ')}<br>
                                <span style="color:#9aa5b4">至 ${fn:replace(b.endTime, 'T', ' ')}</span>
                            </td>
                            <td>${empty b.purpose ? '—' : b.purpose}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${b.status == 0}"><span class="tag amber">待审批</span></c:when>
                                    <c:when test="${b.status == 1}"><span class="tag green">已通过</span></c:when>
                                    <c:when test="${b.status == 2}"><span class="tag red">已驳回</span></c:when>
                                    <c:when test="${b.status == 3}"><span class="tag gray">已取消</span></c:when>
                                    <c:otherwise><span class="tag blue">已完成</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>${empty b.auditRemark ? '—' : b.auditRemark}</td>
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
