<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/sidebar.jsp" %>
<div class="main-content">
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>
<div class="page-body">
<%@ include file="/WEB-INF/views/common/alerts.jsp" %>

<div class="d-flex justify-content-between mb-3">
    <h2 class="h5 mb-0">出席履歴</h2>
    <a href="${pageContext.request.contextPath}/attendance" class="btn btn-outline-primary">出席登録</a>
</div>

<div class="card card-panel mb-3">
    <div class="card-body">
        <form class="row g-2 align-items-end" method="get">
            <div class="col-md-3">
                <label class="form-label">学生</label>
                <select name="studentId" class="form-select">
                    <option value="">すべて</option>
                    <c:forEach var="s" items="${students}">
                        <option value="${s.studentId}" ${studentId == s.studentId ? 'selected' : ''}>
                            <c:out value="${s.fullName}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-3">
                <label class="form-label">コース</label>
                <select name="courseId" class="form-select">
                    <option value="">すべて</option>
                    <c:forEach var="course" items="${courses}">
                        <option value="${course.courseId}" ${courseId == course.courseId ? 'selected' : ''}>
                            <c:out value="${course.courseCode}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-3">
                <label class="form-label">日付</label>
                <input type="date" name="attendanceDate" class="form-control" value="${attendanceDate}">
            </div>
            <div class="col-md-3">
                <button type="submit" class="btn btn-primary">絞り込み</button>
                <a href="${pageContext.request.contextPath}/attendance/history" class="btn btn-outline-secondary">リセット</a>
            </div>
        </form>
    </div>
</div>

<div class="card card-panel">
    <div class="table-responsive">
        <table class="table table-hover mb-0 align-middle">
            <thead>
            <tr>
                <th>日付</th>
                <th>学生</th>
                <th>コース</th>
                <th>状態</th>
                <th>備考</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="a" items="${records}">
                <tr>
                    <td><c:out value="${a.attendanceDate}"/></td>
                    <td><c:out value="${a.studentName}"/></td>
                    <td><c:out value="${a.courseCode}"/></td>
                    <td><span class="badge bg-primary"><c:out value="${a.status}"/></span></td>
                    <td><c:out value="${a.remark}"/></td>
                </tr>
            </c:forEach>
            <c:if test="${empty records}">
                <tr><td colspan="5" class="text-center text-muted py-4">出席記録が見つかりません</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
