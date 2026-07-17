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
        <c:set var="isEdit" value="${not empty enrollment and not empty enrollment.enrollmentId}"/>
        <form method="post" action="${pageContext.request.contextPath}/enrollments/${isEdit ? 'edit' : 'add'}">
            <c:if test="${isEdit}">
                <input type="hidden" name="enrollmentId" value="${enrollment.enrollmentId}">
            </c:if>
            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label">学生 *</label>
                    <select name="studentId" class="form-select" required>
                        <option value="">選択してください</option>
                        <c:forEach var="s" items="${students}">
                            <option value="${s.studentId}" ${enrollment.studentId == s.studentId ? 'selected' : ''}>
                                <c:out value="${s.registrationNo}"/> - <c:out value="${s.fullName}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-6">
                    <label class="form-label">コース *</label>
                    <select name="courseId" class="form-select" required>
                        <option value="">選択してください</option>
                        <c:forEach var="course" items="${courses}">
                            <option value="${course.courseId}" ${enrollment.courseId == course.courseId ? 'selected' : ''}>
                                <c:out value="${course.courseCode}"/> - <c:out value="${course.courseName}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-4">
                    <label class="form-label">履修登録日 *</label>
                    <input type="date" name="enrollmentDate" class="form-control" required
                           value="${enrollment.enrollmentDate}">
                </div>
                <div class="col-md-4">
                    <label class="form-label">年度 *</label>
                    <input type="text" name="academicYear" class="form-control" required
                           placeholder="2024/2025" value="<c:out value='${enrollment.academicYear}'/>">
                </div>
                <div class="col-md-4">
                    <label class="form-label">状態 *</label>
                    <select name="status" class="form-select" required>
                        <option value="ENROLLED" ${enrollment.status == 'ENROLLED' ? 'selected' : ''}>ENROLLED</option>
                        <option value="COMPLETED" ${enrollment.status == 'COMPLETED' ? 'selected' : ''}>COMPLETED</option>
                        <option value="CANCELLED" ${enrollment.status == 'CANCELLED' ? 'selected' : ''}>CANCELLED</option>
                    </select>
                </div>
            </div>
            <div class="mt-4">
                <button type="submit" class="btn btn-primary">保存</button>
                <a href="${pageContext.request.contextPath}/enrollments" class="btn btn-outline-secondary">キャンセル</a>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
