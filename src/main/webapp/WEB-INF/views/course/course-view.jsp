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
        <span class="fw-semibold">コース詳細</span>
        <div>
            <c:if test="${sessionScope.loggedUser.role == 'ADMIN'}">
                <a href="${pageContext.request.contextPath}/courses/edit?id=${course.courseId}" class="btn btn-sm btn-primary">編集</a>
            </c:if>
            <a href="${pageContext.request.contextPath}/courses" class="btn btn-sm btn-outline-secondary">戻る</a>
        </div>
    </div>
    <div class="card-body row g-3">
        <div class="col-md-4"><strong>コースID:</strong> <c:out value="${course.courseId}"/></div>
        <div class="col-md-4"><strong>コースコード:</strong> <c:out value="${course.courseCode}"/></div>
        <div class="col-md-4"><strong>状態:</strong> <c:out value="${course.status}"/></div>
        <div class="col-md-8"><strong>コース名:</strong> <c:out value="${course.courseName}"/></div>
        <div class="col-md-4"><strong>期間:</strong> <c:out value="${course.durationMonths}"/>か月</div>
        <div class="col-md-4"><strong>受講料:</strong> <c:out value="${course.courseFee}"/></div>
        <div class="col-12"><strong>説明:</strong> <c:out value="${course.description}"/></div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
