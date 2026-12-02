<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>提交预约 - 实验室设备预约系统</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>

<div class="topbar">
    <div class="brand">实验室设备预约系统<span>JavaWeb 版</span></div>
    <nav>
        <a href="${pageContext.request.contextPath}/device/list">设备列表</a>
        <a href="${pageContext.request.contextPath}/booking/list">预约记录</a>
        <span class="user">${loginUser.realName}</span>
        <a href="${pageContext.request.contextPath}/logout">退出</a>
    </nav>
</div>

<div class="container" style="max-width:640px">
    <div class="card">
        <h2 class="page-title">提交预约申请</h2>
        <p class="page-desc">${device.name}（${device.code}）· ${device.location}</p>

        <c:if test="${not empty error}">
            <div class="alert error">${error}</div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/booking/create">
            <input type="hidden" name="deviceId" value="${device.id}">

            <div class="grid-2">
                <div class="field">
                    <label for="startTime">开始时间</label>
                    <input type="datetime-local" id="startTime" name="startTime" required>
                </div>
                <div class="field">
                    <label for="endTime">结束时间</label>
                    <input type="datetime-local" id="endTime" name="endTime" required>
                </div>
            </div>

            <div class="field">
                <label for="purpose">使用用途</label>
                <textarea id="purpose" name="purpose" placeholder="例如：电子技术实验课程，小组 4 人使用"></textarea>
                <div class="hint">同一台设备在同一时段只能有一条有效预约，提交时会自动校验冲突。</div>
            </div>

            <button type="submit" class="btn">提交申请</button>
            <a class="btn ghost" href="${pageContext.request.contextPath}/device/list">返回</a>
        </form>
    </div>
</div>

<script>
    // 默认填充为「一小时后」到「两小时后」，方便演示
    (function () {
        const pad = n => String(n).padStart(2, '0');
        const fmt = d => d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate())
            + 'T' + pad(d.getHours()) + ':' + pad(d.getMinutes());
        const now = new Date();
        const start = new Date(now.getTime() + 60 * 60 * 1000);
        const end = new Date(now.getTime() + 120 * 60 * 1000);
        document.getElementById('startTime').value = fmt(start);
        document.getElementById('endTime').value = fmt(end);
    })();
</script>
</body>
</html>
