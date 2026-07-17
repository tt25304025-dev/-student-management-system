<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<header class="top-navbar d-flex justify-content-between align-items-center">
    <div class="d-flex align-items-center gap-2">
        <button class="btn btn-outline-secondary d-md-none" type="button" id="sidebarToggle">
            <i class="bi bi-list"></i>
        </button>
        <h1 class="h5 mb-0">${empty pageTitle ? '学生管理システム' : pageTitle}</h1>
    </div>
    <div class="d-flex align-items-center gap-3">
        <span class="text-muted small d-none d-sm-inline">
            <c:out value="${sessionScope.loggedUser.fullName}"/>
            <span class="badge bg-secondary ms-1">
                <c:choose>
                    <c:when test="${sessionScope.loggedUser.role == 'ADMIN'}">管理者</c:when>
                    <c:when test="${sessionScope.loggedUser.role == 'STAFF'}">スタッフ</c:when>
                    <c:otherwise><c:out value="${sessionScope.loggedUser.role}"/></c:otherwise>
                </c:choose>
            </span>
        </span>
        <a class="btn btn-sm btn-outline-danger" href="${pageContext.request.contextPath}/logout">ログアウト</a>
    </div>
</header>
