<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/sidebar.jsp" %>
<div class="main-content">
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>
<div class="page-body">
<%@ include file="/WEB-INF/views/common/alerts.jsp" %>

<div class="d-flex justify-content-between mb-3 no-print">
    <h2 class="h5 mb-0">レポート</h2>
    <button type="button" class="btn btn-outline-secondary" onclick="window.print()">
        <i class="bi bi-printer"></i> 印刷
    </button>
</div>

<div class="row g-3">
    <div class="col-lg-6">
        <div class="card card-panel">
            <div class="card-header bg-white fw-semibold">状態別学生数</div>
            <div class="table-responsive">
                <table class="table mb-0">
                    <thead><tr><th>状態</th><th>合計</th></tr></thead>
                    <tbody>
                    <c:forEach var="row" items="${studentsByStatus}">
                        <tr><td><c:out value="${row.label}"/></td><td><c:out value="${row.total}"/></td></tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
    <div class="col-lg-6">
        <div class="card card-panel">
            <div class="card-header bg-white fw-semibold">出席サマリー</div>
            <div class="table-responsive">
                <table class="table mb-0">
                    <thead><tr><th>状態</th><th>合計</th></tr></thead>
                    <tbody>
                    <c:forEach var="row" items="${attendanceSummary}">
                        <tr><td><c:out value="${row.label}"/></td><td><c:out value="${row.total}"/></td></tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
    <div class="col-lg-6">
        <div class="card card-panel">
            <div class="card-header bg-white fw-semibold">試験成績サマリー</div>
            <div class="table-responsive">
                <table class="table mb-0">
                    <thead><tr><th>評価</th><th>合計</th></tr></thead>
                    <tbody>
                    <c:forEach var="row" items="${resultSummary}">
                        <tr><td><c:out value="${row.label}"/></td><td><c:out value="${row.total}"/></td></tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
    <div class="col-lg-6">
        <div class="card card-panel">
            <div class="card-header bg-white fw-semibold">コース別履修者数</div>
            <div class="table-responsive">
                <table class="table mb-0">
                    <thead><tr><th>コード</th><th>コース</th><th>履修者数</th></tr></thead>
                    <tbody>
                    <c:forEach var="row" items="${courseEnrollmentCount}">
                        <tr>
                            <td><c:out value="${row.courseCode}"/></td>
                            <td><c:out value="${row.courseName}"/></td>
                            <td><c:out value="${row.total}"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
    <div class="col-12">
        <div class="card card-panel">
            <div class="card-header bg-white fw-semibold">コース別学生数</div>
            <div class="table-responsive">
                <table class="table mb-0">
                    <thead><tr><th>コード</th><th>コース</th><th>学生数</th></tr></thead>
                    <tbody>
                    <c:forEach var="row" items="${studentsByCourse}">
                        <tr>
                            <td><c:out value="${row.courseCode}"/></td>
                            <td><c:out value="${row.courseName}"/></td>
                            <td><c:out value="${row.total}"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
