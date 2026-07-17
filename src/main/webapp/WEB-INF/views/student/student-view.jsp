<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/sidebar.jsp" %>
<div class="main-content">
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>
<div class="page-body">
<%@ include file="/WEB-INF/views/common/alerts.jsp" %>

<div class="card card-panel">
    <div class="card-header bg-white d-flex justify-content-between align-items-center">
        <span class="fw-semibold">学生詳細</span>
        <div>
            <a href="${pageContext.request.contextPath}/students/edit?id=${student.studentId}" class="btn btn-sm btn-primary">編集</a>
            <a href="${pageContext.request.contextPath}/students" class="btn btn-sm btn-outline-secondary">戻る</a>
        </div>
    </div>
    <div class="card-body">
        <div class="row g-3">
            <div class="col-md-4"><strong>学生ID:</strong> <c:out value="${student.studentId}"/></div>
            <div class="col-md-4"><strong>学籍番号:</strong> <c:out value="${student.registrationNo}"/></div>
            <div class="col-md-4"><strong>状態:</strong> <c:out value="${student.status}"/></div>
            <div class="col-md-4"><strong>氏名:</strong> <c:out value="${student.fullName}"/></div>
            <div class="col-md-4"><strong>性別:</strong> <c:out value="${student.gender}"/></div>
            <div class="col-md-4"><strong>生年月日:</strong> <c:out value="${student.dateOfBirth}"/></div>
            <div class="col-md-4"><strong>メール:</strong> <c:out value="${student.email}"/></div>
            <div class="col-md-4"><strong>電話番号:</strong> <c:out value="${student.phone}"/></div>
            <div class="col-md-4"><strong>入学日:</strong> <c:out value="${student.enrollmentDate}"/></div>
            <div class="col-12"><strong>住所:</strong> <c:out value="${student.address}"/></div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
