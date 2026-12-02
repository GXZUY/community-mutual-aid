<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>登录 · 社区互助平台</title>
    <style>
        * { box-sizing: border-box; }
        body {
            margin: 0; min-height: 100vh; display: flex; align-items: center; justify-content: center;
            font-family: "Microsoft YaHei", system-ui, sans-serif;
            background: linear-gradient(135deg, #e8f5f0 0%, #f7fafc 55%, #eef4ff 100%);
        }
        .card {
            width: 380px; background: #fff; border-radius: 14px; padding: 34px 32px;
            box-shadow: 0 18px 50px rgba(20, 60, 45, .12);
        }
        .brand { display: flex; align-items: center; gap: 10px; margin-bottom: 6px; }
        .logo {
            width: 38px; height: 38px; border-radius: 10px; background: #18a058; color: #fff;
            display: flex; align-items: center; justify-content: center; font-weight: 700;
        }
        h1 { font-size: 20px; margin: 0; color: #16342b; }
        .sub { color: #7a8a84; font-size: 13px; margin: 4px 0 24px; }
        label { display: block; font-size: 13px; color: #40524b; margin: 14px 0 6px; }
        input {
            width: 100%; height: 42px; padding: 0 12px; border: 1px solid #d8e2de;
            border-radius: 8px; font-size: 14px; outline: none;
        }
        input:focus { border-color: #18a058; box-shadow: 0 0 0 3px rgba(24, 160, 88, .12); }
        button {
            width: 100%; height: 44px; margin-top: 22px; border: 0; border-radius: 8px;
            background: #18a058; color: #fff; font-size: 15px; font-weight: 600; cursor: pointer;
        }
        button:hover { background: #148a4c; }
        .error {
            margin-top: 14px; padding: 10px 12px; border-radius: 8px;
            background: #fff1f0; color: #c0392b; font-size: 13px;
        }
        .hint { margin-top: 18px; color: #8a9a94; font-size: 12px; line-height: 1.7; }
    </style>
</head>
<body>
<div class="card">
    <div class="brand">
        <div class="logo">邻</div>
        <h1>社区互助平台</h1>
    </div>
    <p class="sub">社区多元互助与志愿服务匹配平台</p>

    <c:if test="${not empty error}">
        <div class="error">${error}</div>
    </c:if>

    <form method="post" action="${pageContext.request.contextPath}/portal/login">
        <label for="username">用户名</label>
        <input id="username" name="username" type="text" autocomplete="username" required>
        <label for="password">密码</label>
        <input id="password" name="password" type="password" autocomplete="current-password" required>
        <button type="submit">登 录</button>
    </form>

    <p class="hint">
        演示账号：admin / zhangsan / lisi，密码均为 123456（仅本地演示库）。
    </p>
</div>
</body>
</html>
