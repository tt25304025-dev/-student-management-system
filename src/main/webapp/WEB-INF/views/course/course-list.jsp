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
            <div class="col-md-6">
                <label class="form-label">検索</label>
                <input type="text" name="q" class="form-control" value="<c:out value='${q}'/>"
                       placeholder="コースコードまたはコース名">
            </div>
            <div class="col-md-3">
                <button type="submit" class="btn btn-primary">検索</button>
                <a href="${pageContext.request.contextPath}/courses" class="btn btn-outline-secondary">リセット</a>
            </div>
        </form>
    </div>
</div>

<div class="d-flex justify-content-between mb-3">
    <h2 class="h5 mb-0">コース一覧</h2>
    <c:if test="${sessionScope.loggedUser.role == 'ADMIN'}">
        <a href="${pageContext.request.contextPath}/courses/add" class="btn btn-success">コースを追加</a>
    </c:if>
</div>

<div class="card card-panel">
    <div class="table-responsive">
        <table class="table table-hover mb-0 align-middle">
            <thead>
            <tr>
                <th>コード</th>
                <th>コース名</th>
                <th>期間</th>
                <th>受講料</th>
                <th>状態</th>
                <th class="text-end">操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="course" items="${courses}">
                <tr>
                    <td><c:out value="${course.courseCode}"/></td>
                    <td><c:out value="${course.courseName}"/></td>
                    <td><c:out value="${course.durationMonths}"/>か月</td>
                    <td><c:out value="${course.courseFee}"/></td>
                    <td><span class="badge bg-primary"><c:out value="${course.status}"/></span></td>
                    <td class="text-end">
                        <a class="btn btn-sm btn-outline-info" href="${pageContext.request.contextPath}/courses/view?id=${course.courseId}">詳細</a>
                        <c:if test="${sessionScope.loggedUser.role == 'ADMIN'}">
                            <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/courses/edit?id=${course.courseId}">編集</a>
                            <button type="button" class="btn btn-sm btn-outline-danger"
                                    data-bs-toggle="modal" data-bs-target="#deleteConfirmModal"
                                    data-action="${pageContext.request.contextPath}/courses/delete"
                                    data-id="${course.courseId}">削除</button>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty courses}">
                <tr><td colspan="6" class="text-center text-muted py-4">コースが見つかりません</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
