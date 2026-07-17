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
                <input type="text" name="q" class="form-control" placeholder="氏名、社員番号、メール..."
                       value="<c:out value='${q}'/>">
            </div>
            <div class="col-md-3">
                <button type="submit" class="btn btn-primary">検索</button>
                <a href="${pageContext.request.contextPath}/teachers" class="btn btn-outline-secondary">リセット</a>
            </div>
        </form>
    </div>
</div>

<div class="d-flex justify-content-between mb-3">
    <h2 class="h5 mb-0">教員一覧</h2>
    <a href="${pageContext.request.contextPath}/teachers/add" class="btn btn-success">教員を追加</a>
</div>

<div class="card card-panel">
    <div class="table-responsive">
        <table class="table table-hover mb-0 align-middle">
            <thead>
            <tr>
                <th>社員番号</th>
                <th>氏名</th>
                <th>メール</th>
                <th>専門分野</th>
                <th>状態</th>
                <th class="text-end">操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="t" items="${teachers}">
                <tr>
                    <td><c:out value="${t.employeeNo}"/></td>
                    <td><c:out value="${t.fullName}"/></td>
                    <td><c:out value="${t.email}"/></td>
                    <td><c:out value="${t.specialization}"/></td>
                    <td><span class="badge bg-primary"><c:out value="${t.status}"/></span></td>
                    <td class="text-end">
                        <a class="btn btn-sm btn-outline-info" href="${pageContext.request.contextPath}/teachers/view?id=${t.teacherId}">詳細</a>
                        <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/teachers/edit?id=${t.teacherId}">編集</a>
                        <button type="button" class="btn btn-sm btn-outline-danger"
                                data-bs-toggle="modal" data-bs-target="#deleteConfirmModal"
                                data-action="${pageContext.request.contextPath}/teachers/delete"
                                data-id="${t.teacherId}">削除</button>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty teachers}">
                <tr><td colspan="6" class="text-center text-muted py-4">教員が見つかりません</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
