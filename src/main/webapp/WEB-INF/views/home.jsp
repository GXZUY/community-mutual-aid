<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>首页 · 社区互助平台</title>
    <style>
        body {
            margin: 0; font-family: "Microsoft YaHei", system-ui, sans-serif;
            background: #f6f9f8; color: #16342b;
        }
        .top {
            display: flex; align-items: center; justify-content: space-between;
            padding: 14px 28px; background: #fff; box-shadow: 0 1px 8px rgba(0,0,0,.05);
        }
        .brand { display: flex; align-items: center; gap: 10px; font-weight: 700; }
        .logo {
            width: 34px; height: 34px; border-radius: 9px; background: #18a058; color: #fff;
            display: flex; align-items: center; justify-content: center;
        }
        .logout { border: 1px solid #d8e2de; background: #fff; border-radius: 8px; padding: 7px 14px; cursor: pointer; }
        main { max-width: 760px; margin: 40px auto; padding: 0 20px; }
        .card {
            background: #fff; border-radius: 14px; padding: 28px;
            box-shadow: 0 10px 30px rgba(20, 60, 45, .08);
        }
        h1 { margin: 0 0 8px; font-size: 22px; }
        .muted { color: #7a8a84; font-size: 14px; }
        .roles { margin-top: 16px; }
        .tag {
            display: inline-block; margin: 4px 8px 4px 0; padding: 4px 10px;
            border-radius: 999px; background: #e8f5f0; color: #12734a; font-size: 13px;
        }
        .nav { margin-top: 24px; display: flex; gap: 12px; flex-wrap: wrap; }
        .nav a {
            text-decoration: none; color: #12734a; background: #e8f5f0;
            padding: 9px 14px; border-radius: 8px; font-size: 14px;
        }
        .note { margin-top: 20px; color: #8a9a94; font-size: 13px; line-height: 1.8; }
    </style>
</head>
<body>
<div class="top">
    <div class="brand"><div class="logo">邻</div>社区互助平台</div>
    <form method="post" action="${pageContext.request.contextPath}/portal/logout">
        <button class="logout" type="submit">退出登录</button>
    </form>
</div>

<main>
    <div class="card">
        <h1>欢迎，${sessionScope.LOGIN_USER.realName}</h1>
        <div class="muted">账号：${sessionScope.LOGIN_USER.username}</div>

        <div class="roles">
            <c:forEach items="${sessionScope.LOGIN_USER.roleCodes}" var="role">
                <span class="tag">${role}</span>
            </c:forEach>
        </div>

        <div class="nav">
            <a href="${pageContext.request.contextPath}/portal/me">查看 /portal/me</a>
            <c:if test="${sessionScope.LOGIN_USER.roleCodes.contains('admin')
                          or sessionScope.LOGIN_USER.roleCodes.contains('staff')}">
                <a href="${pageContext.request.contextPath}/admin/orders">管理端工单（待实现）</a>
            </c:if>
        </div>

        <p class="note">
            这是骨架阶段的临时首页，用来验证：登录 → Session → Filter → JSP 的完整链路。<br>
            业务页面由三位成员按任务书继续实现。
        </p>
    </div>
</main>
</body>
</html>
