<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/sidebar.jsp" %>
<div class="main-content">
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>
<div class="page-body">
<%@ include file="/WEB-INF/views/common/alerts.jsp" %>

<div class="card card-panel">
    <div class="card-header bg-white d-flex justify-content-between">
        <span class="fw-semibold">教員詳細</span>
        <div>
            <a href="${pageContext.request.contextPath}/teachers/edit?id=${teacher.teacherId}" class="btn btn-sm btn-primary">編集</a>
            <a href="${pageContext.request.contextPath}/teachers" class="btn btn-sm btn-outline-secondary">戻る</a>
        </div>
    </div>
    <div class="card-body row g-3">
        <div class="col-md-4"><strong>教員ID:</strong> <c:out value="${teacher.teacherId}"/></div>
        <div class="col-md-4"><strong>社員番号:</strong> <c:out value="${teacher.employeeNo}"/></div>
        <div class="col-md-4"><strong>状態:</strong> <c:out value="${teacher.status}"/></div>
        <div class="col-md-4"><strong>氏名:</strong> <c:out value="${teacher.fullName}"/></div>
        <div class="col-md-4"><strong>メール:</strong> <c:out value="${teacher.email}"/></div>
        <div class="col-md-4"><strong>電話番号:</strong> <c:out value="${teacher.phone}"/></div>
        <div class="col-md-6"><strong>専門分野:</strong> <c:out value="${teacher.specialization}"/></div>
        <div class="col-md-6"><strong>入社日:</strong> <c:out value="${teacher.hireDate}"/></div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
