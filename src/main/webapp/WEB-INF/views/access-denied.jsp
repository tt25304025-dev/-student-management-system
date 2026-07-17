<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/sidebar.jsp" %>
<div class="main-content">
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>
<div class="page-body">
<div class="card card-panel">
    <div class="card-body text-center py-5">
        <h2 class="h4 text-warning">アクセス権限がありません</h2>
        <p class="text-muted">このページを表示する権限がありません。</p>
        <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary">ダッシュボードへ戻る</a>
    </div>
</div>
<%@ include file="/WEB-INF/views/common/footer.jsp" %>
