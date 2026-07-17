<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="ja">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>エラー | 学生管理システム</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/app.css" rel="stylesheet">
</head>
<body class="bg-light">
<div class="container py-5">
    <div class="card mx-auto" style="max-width: 560px;">
        <div class="card-body text-center p-4">
            <h1 class="h4 text-danger mb-3">エラーが発生しました</h1>
            <p class="text-muted">
                処理中に問題が発生しました。もう一度お試しいただくか、管理者にお問い合わせください。
            </p>
            <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary">ダッシュボードへ</a>
            <a href="${pageContext.request.contextPath}/login" class="btn btn-outline-secondary">ログイン</a>
        </div>
    </div>
</div>
</body>
</html>
