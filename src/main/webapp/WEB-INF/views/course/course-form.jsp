<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/sidebar.jsp" %>
<div class="main-content">
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>
<div class="page-body">
<%@ include file="/WEB-INF/views/common/alerts.jsp" %>

<div class="card card-panel">
    <div class="card-header bg-white fw-semibold">${pageTitle}</div>
    <div class="card-body">
        <c:set var="isEdit" value="${not empty course and not empty course.courseId}"/>
        <form method="post" action="${pageContext.request.contextPath}/courses/${isEdit ? 'edit' : 'add'}">
            <c:if test="${isEdit}">
                <input type="hidden" name="courseId" value="${course.courseId}">
            </c:if>
            <div class="row g-3">
                <div class="col-md-4">
                    <label class="form-label">コースコード *</label>
                    <input type="text" name="courseCode" class="form-control" required
                           value="<c:out value='${course.courseCode}'/>">
                </div>
                <div class="col-md-8">
                    <label class="form-label">コース名 *</label>
                    <input type="text" name="courseName" class="form-control" required
                           value="<c:out value='${course.courseName}'/>">
                </div>
                <div class="col-12">
                    <label class="form-label">説明</label>
                    <textarea name="description" class="form-control" rows="3"><c:out value='${course.description}'/></textarea>
                </div>
                <div class="col-md-4">
                    <label class="form-label">期間（月） *</label>
                    <input type="number" name="durationMonths" class="form-control" min="1" required
                           value="${course.durationMonths}">
                </div>
                <div class="col-md-4">
                    <label class="form-label">受講料 *</label>
                    <input type="number" step="0.01" name="courseFee" class="form-control" min="0" required
                           value="${course.courseFee}">
                </div>
                <div class="col-md-4">
                    <label class="form-label">状態 *</label>
                    <select name="status" class="form-select" required>
                        <option value="ACTIVE" ${course.status == 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
                        <option value="INACTIVE" ${course.status == 'INACTIVE' ? 'selected' : ''}>INACTIVE</option>
                    </select>
                </div>
            </div>
            <div class="mt-4">
                <button type="submit" class="btn btn-primary">保存</button>
                <a href="${pageContext.request.contextPath}/courses" class="btn btn-outline-secondary">キャンセル</a>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
