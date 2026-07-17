<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/sidebar.jsp" %>
<div class="main-content">
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>
<div class="page-body">
<%@ include file="/WEB-INF/views/common/alerts.jsp" %>

<div class="card card-panel mb-3">
    <div class="card-body">
        <form class="row g-2 align-items-end" method="get">
            <div class="col-md-4">
                <label class="form-label">コース</label>
                <select name="courseId" class="form-select">
                    <option value="">すべて</option>
                    <c:forEach var="course" items="${courses}">
                        <option value="${course.courseId}" ${courseId == course.courseId ? 'selected' : ''}>
                            <c:out value="${course.courseCode}"/> - <c:out value="${course.courseName}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-3">
                <label class="form-label">年度</label>
                <input type="text" name="academicYear" class="form-control" value="<c:out value='${academicYear}'/>"
                       placeholder="2024/2025">
            </div>
            <div class="col-md-3">
                <button type="submit" class="btn btn-primary">絞り込み</button>
                <a href="${pageContext.request.contextPath}/enrollments" class="btn btn-outline-secondary">リセット</a>
            </div>
        </form>
    </div>
</div>

<div class="d-flex justify-content-between mb-3">
    <h2 class="h5 mb-0">履修登録一覧</h2>
    <a href="${pageContext.request.contextPath}/enrollments/add" class="btn btn-success">履修登録を追加</a>
</div>

<div class="card card-panel">
    <div class="table-responsive">
        <table class="table table-hover mb-0 align-middle">
            <thead>
            <tr>
                <th>学生</th>
                <th>学籍番号</th>
                <th>コース</th>
                <th>年度</th>
                <th>状態</th>
                <th class="text-end">操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="e" items="${enrollments}">
                <tr>
                    <td><c:out value="${e.studentName}"/></td>
                    <td><c:out value="${e.registrationNo}"/></td>
                    <td><c:out value="${e.courseCode}"/> - <c:out value="${e.courseName}"/></td>
                    <td><c:out value="${e.academicYear}"/></td>
                    <td><span class="badge bg-primary"><c:out value="${e.status}"/></span></td>
                    <td class="text-end">
                        <a class="btn btn-sm btn-outline-info" href="${pageContext.request.contextPath}/enrollments/view?id=${e.enrollmentId}">詳細</a>
                        <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/enrollments/edit?id=${e.enrollmentId}">編集</a>
                        <button type="button" class="btn btn-sm btn-outline-danger"
                                data-bs-toggle="modal" data-bs-target="#deleteConfirmModal"
                                data-action="${pageContext.request.contextPath}/enrollments/delete"
                                data-id="${e.enrollmentId}">削除</button>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty enrollments}">
                <tr><td colspan="6" class="text-center text-muted py-4">履修登録が見つかりません</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
