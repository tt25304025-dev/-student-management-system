<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/sidebar.jsp" %>
<div class="main-content">
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>
<div class="page-body">
<%@ include file="/WEB-INF/views/common/alerts.jsp" %>

<div class="row g-3 mb-4">
    <div class="col-md-4 col-xl">
        <div class="card stat-card">
            <div class="card-body">
                <div class="text-muted small">学生数</div>
                <div class="stat-value">${summary.totalStudents}</div>
            </div>
        </div>
    </div>
    <div class="col-md-4 col-xl">
        <div class="card stat-card">
            <div class="card-body">
                <div class="text-muted small">教員数</div>
                <div class="stat-value">${summary.totalTeachers}</div>
            </div>
        </div>
    </div>
    <div class="col-md-4 col-xl">
        <div class="card stat-card accent">
            <div class="card-body">
                <div class="text-muted small">コース数</div>
                <div class="stat-value">${summary.totalCourses}</div>
            </div>
        </div>
    </div>
    <div class="col-md-6 col-xl">
        <div class="card stat-card accent">
            <div class="card-body">
                <div class="text-muted small">履修登録数</div>
                <div class="stat-value">${summary.totalEnrollments}</div>
            </div>
        </div>
    </div>
    <div class="col-md-6 col-xl">
        <div class="card stat-card">
            <div class="card-body">
                <div class="text-muted small">本日の出席記録</div>
                <div class="stat-value">${summary.todayAttendanceCount}</div>
            </div>
        </div>
    </div>
</div>

<div class="row g-3">
    <div class="col-lg-6">
        <div class="card card-panel">
            <div class="card-header bg-white fw-semibold">最近追加された学生</div>
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover mb-0">
                        <thead>
                        <tr>
                            <th>学籍番号</th>
                            <th>氏名</th>
                            <th>状態</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="s" items="${summary.recentStudents}">
                            <tr>
                                <td><c:out value="${s.registrationNo}"/></td>
                                <td><c:out value="${s.fullName}"/></td>
                                <td><span class="badge bg-primary badge-status"><c:out value="${s.status}"/></span></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty summary.recentStudents}">
                            <tr><td colspan="3" class="text-center text-muted">学生データがありません</td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
    <div class="col-lg-6">
        <div class="card card-panel">
            <div class="card-header bg-white fw-semibold">コース別履修状況</div>
            <div class="card-body p-0">
                <div class="table-responsive">
                    <table class="table table-hover mb-0">
                        <thead>
                        <tr>
                            <th>コード</th>
                            <th>コース名</th>
                            <th>履修者数</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="row" items="${summary.courseEnrollmentSummary}">
                            <tr>
                                <td><c:out value="${row.courseCode}"/></td>
                                <td><c:out value="${row.courseName}"/></td>
                                <td><c:out value="${row.total}"/></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty summary.courseEnrollmentSummary}">
                            <tr><td colspan="3" class="text-center text-muted">履修データがありません</td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
