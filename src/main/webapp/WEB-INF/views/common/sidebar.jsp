<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<aside class="sidebar" id="appSidebar">
    <div class="brand">
        <i class="bi bi-mortarboard-fill me-1"></i> 学生管理システム
    </div>
    <nav class="nav flex-column py-2">
        <a class="nav-link ${activeMenu == 'dashboard' ? 'active' : ''}"
           href="${pageContext.request.contextPath}/dashboard">
            <i class="bi bi-speedometer2 me-2"></i> ダッシュボード
        </a>
        <a class="nav-link ${activeMenu == 'students' ? 'active' : ''}"
           href="${pageContext.request.contextPath}/students">
            <i class="bi bi-people me-2"></i> 学生
        </a>
        <c:if test="${sessionScope.loggedUser.role == 'ADMIN'}">
            <a class="nav-link ${activeMenu == 'teachers' ? 'active' : ''}"
               href="${pageContext.request.contextPath}/teachers">
                <i class="bi bi-person-badge me-2"></i> 教員
            </a>
        </c:if>
        <a class="nav-link ${activeMenu == 'courses' ? 'active' : ''}"
           href="${pageContext.request.contextPath}/courses">
            <i class="bi bi-journal-bookmark me-2"></i> コース
        </a>
        <c:if test="${sessionScope.loggedUser.role == 'ADMIN'}">
            <a class="nav-link ${activeMenu == 'enrollments' ? 'active' : ''}"
               href="${pageContext.request.contextPath}/enrollments">
                <i class="bi bi-clipboard-check me-2"></i> 履修登録
            </a>
        </c:if>
        <a class="nav-link ${activeMenu == 'attendance' ? 'active' : ''}"
           href="${pageContext.request.contextPath}/attendance">
            <i class="bi bi-calendar-check me-2"></i> 出席
        </a>
        <a class="nav-link ${activeMenu == 'results' ? 'active' : ''}"
           href="${pageContext.request.contextPath}/results">
            <i class="bi bi-award me-2"></i> 成績
        </a>
        <c:if test="${sessionScope.loggedUser.role == 'ADMIN'}">
            <a class="nav-link ${activeMenu == 'reports' ? 'active' : ''}"
               href="${pageContext.request.contextPath}/reports">
                <i class="bi bi-bar-chart me-2"></i> レポート
            </a>
        </c:if>
        <a class="nav-link" href="${pageContext.request.contextPath}/logout">
            <i class="bi bi-box-arrow-right me-2"></i> ログアウト
        </a>
    </nav>
</aside>
