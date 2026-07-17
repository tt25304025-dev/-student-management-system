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
        <span class="fw-semibold">履修登録詳細</span>
        <div>
            <a href="${pageContext.request.contextPath}/enrollments/edit?id=${enrollment.enrollmentId}" class="btn btn-sm btn-primary">編集</a>
            <a href="${pageContext.request.contextPath}/enrollments" class="btn btn-sm btn-outline-secondary">戻る</a>
        </div>
    </div>
    <div class="card-body row g-3">
        <div class="col-md-4"><strong>履修登録ID:</strong> <c:out value="${enrollment.enrollmentId}"/></div>
        <div class="col-md-4"><strong>状態:</strong> <c:out value="${enrollment.status}"/></div>
        <div class="col-md-4"><strong>年度:</strong> <c:out value="${enrollment.academicYear}"/></div>
        <div class="col-md-6"><strong>学生:</strong> <c:out value="${enrollment.studentName}"/> (<c:out value="${enrollment.registrationNo}"/>)</div>
        <div class="col-md-6"><strong>コース:</strong> <c:out value="${enrollment.courseCode}"/> - <c:out value="${enrollment.courseName}"/></div>
        <div class="col-md-4"><strong>履修登録日:</strong> <c:out value="${enrollment.enrollmentDate}"/></div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
