<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>ログイン | 学生管理システム</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/app.css" rel="stylesheet">
</head>
<body class="login-page">
<div class="card login-card">
    <div class="card-body p-4">
        <div class="text-center mb-4">
            <h2 class="h4 text-primary mb-1">学生管理システム</h2>
            <p class="text-muted mb-0">カレッジ SMS</p>
        </div>

        <c:if test="${not empty errorMessage}">
            <div class="alert alert-danger"><c:out value="${errorMessage}"/></div>
        </c:if>

        <form method="post" action="${pageContext.request.contextPath}/login" novalidate>
            <div class="mb-3">
                <label class="form-label" for="email">メールアドレス</label>
                <input type="email" class="form-control" id="email" name="email"
                       value="<c:out value='${email}'/>" required autofocus>
            </div>
            <div class="mb-3">
                <label class="form-label" for="password">パスワード</label>
                <input type="password" class="form-control" id="password" name="password" required>
            </div>
            <button type="submit" class="btn btn-primary w-100">ログイン</button>
        </form>
    </div>
</div>
</body>
</html>
