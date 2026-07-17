<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/sidebar.jsp" %>
<div class="main-content">
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>
<div class="page-body">
<%@ include file="/WEB-INF/views/common/alerts.jsp" %>

<div class="d-flex justify-content-between mb-3">
    <h2 class="h5 mb-0">出席登録</h2>
    <a href="${pageContext.request.contextPath}/attendance/history" class="btn btn-outline-primary">履歴を表示</a>
</div>

<div class="card card-panel mb-3">
    <div class="card-body">
        <form class="row g-2 align-items-end" method="get" action="${pageContext.request.contextPath}/attendance">
            <div class="col-md-5">
                <label class="form-label">コース *</label>
                <select name="courseId" class="form-select" required>
                    <option value="">選択してください</option>
                    <c:forEach var="course" items="${courses}">
                        <option value="${course.courseId}" ${courseId == course.courseId ? 'selected' : ''}>
                            <c:out value="${course.courseCode}"/> - <c:out value="${course.courseName}"/>
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-3">
                <label class="form-label">日付 *</label>
                <input type="date" name="attendanceDate" class="form-control" required value="${attendanceDate}">
            </div>
            <div class="col-md-2">
                <button type="submit" class="btn btn-primary">学生を読込</button>
            </div>
        </form>
    </div>
</div>

<c:if test="${not empty enrolledStudents}">
    <div class="card card-panel">
        <div class="card-body">
            <form method="post" action="${pageContext.request.contextPath}/attendance">
                <input type="hidden" name="courseId" value="${courseId}">
                <input type="hidden" name="attendanceDate" value="${attendanceDate}">
                <div class="table-responsive">
                    <table class="table align-middle">
                        <thead>
                        <tr>
                            <th>学生</th>
                            <th>学籍番号</th>
                            <th>状態</th>
                            <th>備考</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="e" items="${enrolledStudents}">
                            <tr>
                                <td>
                                    <c:out value="${e.studentName}"/>
                                    <input type="hidden" name="studentIds" value="${e.studentId}">
                                </td>
                                <td><c:out value="${e.registrationNo}"/></td>
                                <td>
                                    <select name="status_${e.studentId}" class="form-select form-select-sm" required>
                                        <option value="PRESENT">出席</option>
                                        <option value="ABSENT">欠席</option>
                                        <option value="LATE">遅刻</option>
                                        <option value="EXCUSED">公欠</option>
                                    </select>
                                </td>
                                <td>
                                    <input type="text" name="remark_${e.studentId}" class="form-control form-control-sm">
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
                <button type="submit" class="btn btn-success">出席を保存</button>
            </form>
        </div>
    </div>
</c:if>

<c:if test="${not empty courseId and empty enrolledStudents}">
    <div class="alert alert-info">選択したコースに履修登録された学生がいません。</div>
</c:if>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
