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
        <c:set var="isEdit" value="${not empty result and not empty result.resultId}"/>
        <form method="post" action="${pageContext.request.contextPath}/results/${isEdit ? 'edit' : 'add'}">
            <c:if test="${isEdit}">
                <input type="hidden" name="resultId" value="${result.resultId}">
            </c:if>
            <div class="row g-3">
                <div class="col-md-6">
                    <label class="form-label">学生 *</label>
                    <select name="studentId" class="form-select" required>
                        <option value="">選択してください</option>
                        <c:forEach var="s" items="${students}">
                            <option value="${s.studentId}" ${result.studentId == s.studentId ? 'selected' : ''}>
                                <c:out value="${s.fullName}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-6">
                    <label class="form-label">コース *</label>
                    <select name="courseId" class="form-select" required>
                        <option value="">選択してください</option>
                        <c:forEach var="course" items="${courses}">
                            <option value="${course.courseId}" ${result.courseId == course.courseId ? 'selected' : ''}>
                                <c:out value="${course.courseCode}"/> - <c:out value="${course.courseName}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-6">
                    <label class="form-label">科目 *</label>
                    <input type="text" name="subjectName" class="form-control" required
                           value="<c:out value='${result.subjectName}'/>">
                </div>
                <div class="col-md-6">
                    <label class="form-label">試験 *</label>
                    <input type="text" name="examName" class="form-control" required
                           value="<c:out value='${result.examName}'/>">
                </div>
                <div class="col-md-4">
                    <label class="form-label">点数（0～100） *</label>
                    <input type="number" step="0.01" min="0" max="100" name="marks" class="form-control" required
                           value="${result.marks}">
                </div>
                <div class="col-md-4">
                    <label class="form-label">試験日 *</label>
                    <input type="date" name="examDate" class="form-control" required value="${result.examDate}">
                </div>
                <div class="col-md-4">
                    <label class="form-label">評価</label>
                    <input type="text" class="form-control" value="<c:out value='${result.grade}'/>" disabled
                           placeholder="自動計算">
                </div>
                <div class="col-12">
                    <label class="form-label">備考</label>
                    <textarea name="remark" class="form-control" rows="2"><c:out value='${result.remark}'/></textarea>
                </div>
            </div>
            <div class="mt-4">
                <button type="submit" class="btn btn-primary">保存</button>
                <a href="${pageContext.request.contextPath}/results" class="btn btn-outline-secondary">キャンセル</a>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
