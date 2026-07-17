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
            <div class="col-md-4">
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
            <div class="col-md-4">
                <button type="submit" class="btn btn-primary">絞り込み</button>
                <a href="${pageContext.request.contextPath}/results" class="btn btn-outline-secondary">リセット</a>
            </div>
        </form>
    </div>
</div>

<div class="d-flex justify-content-between mb-3">
    <h2 class="h5 mb-0">成績一覧</h2>
    <a href="${pageContext.request.contextPath}/results/add" class="btn btn-success">成績を追加</a>
</div>

<div class="card card-panel">
    <div class="table-responsive">
        <table class="table table-hover mb-0 align-middle">
            <thead>
            <tr>
                <th>学生</th>
                <th>コース</th>
                <th>科目</th>
                <th>試験</th>
                <th>点数</th>
                <th>評価</th>
                <th class="text-end">操作</th>
            </tr>
            </thead>
            <tbody>
            <c:forEach var="r" items="${results}">
                <tr>
                    <td><c:out value="${r.studentName}"/></td>
                    <td><c:out value="${r.courseCode}"/></td>
                    <td><c:out value="${r.subjectName}"/></td>
                    <td><c:out value="${r.examName}"/></td>
                    <td><c:out value="${r.marks}"/></td>
                    <td><span class="badge bg-success"><c:out value="${r.grade}"/></span></td>
                    <td class="text-end">
                        <a class="btn btn-sm btn-outline-info" href="${pageContext.request.contextPath}/results/view?id=${r.resultId}">詳細</a>
                        <a class="btn btn-sm btn-outline-primary" href="${pageContext.request.contextPath}/results/edit?id=${r.resultId}">編集</a>
                        <c:if test="${sessionScope.loggedUser.role == 'ADMIN'}">
                            <button type="button" class="btn btn-sm btn-outline-danger"
                                    data-bs-toggle="modal" data-bs-target="#deleteConfirmModal"
                                    data-action="${pageContext.request.contextPath}/results/delete"
                                    data-id="${r.resultId}">削除</button>
                        </c:if>
                    </td>
                </tr>
            </c:forEach>
            <c:if test="${empty results}">
                <tr><td colspan="7" class="text-center text-muted py-4">成績が見つかりません</td></tr>
            </c:if>
            </tbody>
        </table>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
