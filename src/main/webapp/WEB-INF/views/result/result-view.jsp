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
        <span class="fw-semibold">成績詳細</span>
        <div>
            <a href="${pageContext.request.contextPath}/results/edit?id=${result.resultId}" class="btn btn-sm btn-primary">編集</a>
            <a href="${pageContext.request.contextPath}/results" class="btn btn-sm btn-outline-secondary">戻る</a>
        </div>
    </div>
    <div class="card-body row g-3">
        <div class="col-md-4"><strong>成績ID:</strong> <c:out value="${result.resultId}"/></div>
        <div class="col-md-4"><strong>評価:</strong> <c:out value="${result.grade}"/></div>
        <div class="col-md-4"><strong>点数:</strong> <c:out value="${result.marks}"/></div>
        <div class="col-md-6"><strong>学生:</strong> <c:out value="${result.studentName}"/></div>
        <div class="col-md-6"><strong>コース:</strong> <c:out value="${result.courseCode}"/> - <c:out value="${result.courseName}"/></div>
        <div class="col-md-6"><strong>科目:</strong> <c:out value="${result.subjectName}"/></div>
        <div class="col-md-6"><strong>試験:</strong> <c:out value="${result.examName}"/></div>
        <div class="col-md-4"><strong>試験日:</strong> <c:out value="${result.examDate}"/></div>
        <div class="col-12"><strong>備考:</strong> <c:out value="${result.remark}"/></div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
