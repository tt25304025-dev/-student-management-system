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
        <form class="row g-2 align-items-end" method="get" action="${pageContext.request.contextPath}/students">
            <div class="col-md-3">
                <label class="form-label">氏名</label>
                <input type="text" name="name" class="form-control" value="<c:out value='${name}'/>">
            </div>
            <div class="col-md-3">
                <label class="form-label">学籍番号</label>
                <input type="text" name="registrationNo" class="form-control" value="<c:out value='${registrationNo}'/>">
            </div>
            <div class="col-md-3">
                <label class="form-label">状態</label>
                <select name="status" class="form-select">
                    <option value="">すべて</option>
                    <c:forEach var="st" items="${statusOptions}">
                        <option value="${st}" ${status == st ? 'selected' : ''}>${st}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-3">
                <button type="submit" class="btn btn-primary">検索</button>
                <a href="${pageContext.request.contextPath}/students" class="btn btn-outline-secondary">リセット</a>
            </div>
        </form>
    </div>
</div>

<div class="d-flex justify-content-between align-items-center mb-3">
    <h2 class="h5 mb-0">学生一覧</h2>
    <a href="${pageContext.request.contextPath}/students/add" class="btn btn-success">
        <i class="bi bi-plus-lg"></i> 学生を追加
    </a>
</div>

<div class="card card-panel">
    <div class="table-responsive">
        <table class="table table-hover mb-0 align-middle">
            <thead>
            <tr>
                <th>学籍番号</th>
                <th>氏名</th>
                <th>メール</th>
                <th>電話番号</th>
                <th>状態</th>
                <th class="text-end">操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="s" items="${students}">
                <tr>
                    <td><c:out value="${s.registrationNo}"/></td>
                    <td><c:out value="${s.fullName}"/></td>
                    <td><c:out value="${s.email}"/></td>
                    <td><c:out value="${s.phone}"/></td>
                    <td><span class="badge bg-primary"><c:out value="${s.status}"/></span></td>
                    <td class="text-end">
                        <a class="btn btn-sm btn-outline-info" href="${pageContext.request.contextPath}/students/view?id=${s.studentId}">詳細</a>
                        <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/students/edit?id=${s.studentId}">編集</a>
                        <c:if test="${sessionScope.loggedUser.role == 'ADMIN'}">
                            <button type="button" class="btn btn-sm btn-outline-danger"
                                    data-bs-toggle="modal" data-bs-target="#deleteConfirmModal"
                                    data-action="${pageContext.request.contextPath}/students/delete"
                                    data-id="${s.studentId}">削除</button>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty students}">
                <tr><td colspan="6" class="text-center text-muted py-4">学生が見つかりません</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
