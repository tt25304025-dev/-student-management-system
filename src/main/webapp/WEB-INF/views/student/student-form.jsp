<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ include file="/WEB-INF/views/common/header.jsp" %>
<%@ include file="/WEB-INF/views/common/sidebar.jsp" %>
<div class="main-content">
<%@ include file="/WEB-INF/views/common/navbar.jsp" %>
<div class="page-body">
<%@ include file="/WEB-INF/views/common/alerts.jsp" %>

<div class="card card-panel">
    <div class="card-header bg-white fw-semibold">${pageTitle}</div>
    <div class="card-body">
        <c:set var="isEdit" value="${not empty student and not empty student.studentId}"/>
        <form method="post"
              action="${pageContext.request.contextPath}/students/${isEdit ? 'edit' : 'add'}">
            <c:if test="${isEdit}">
                <input type="hidden" name="studentId" value="${student.studentId}">
            </c:if>
            <div class="row g-3">
                <div class="col-md-4">
                    <label class="form-label">学籍番号 *</label>
                    <input type="text" name="registrationNo" class="form-control" required
                           value="<c:out value='${student.registrationNo}'/>">
                </div>
                <div class="col-md-4">
                    <label class="form-label">名 *</label>
                    <input type="text" name="firstName" class="form-control" required
                           value="<c:out value='${student.firstName}'/>">
                </div>
                <div class="col-md-4">
                    <label class="form-label">姓 *</label>
                    <input type="text" name="lastName" class="form-control" required
                           value="<c:out value='${student.lastName}'/>">
                </div>
                <div class="col-md-4">
                    <label class="form-label">生年月日 *</label>
                    <input type="date" name="dateOfBirth" class="form-control" required
                           value="${student.dateOfBirth}">
                </div>
                <div class="col-md-4">
                    <label class="form-label">性別 *</label>
                    <select name="gender" class="form-select" required>
                        <option value="">選択してください</option>
                        <option value="MALE" ${student.gender == 'MALE' ? 'selected' : ''}>男性</option>
                        <option value="FEMALE" ${student.gender == 'FEMALE' ? 'selected' : ''}>女性</option>
                        <option value="OTHER" ${student.gender == 'OTHER' ? 'selected' : ''}>その他</option>
                    </select>
                </div>
                <div class="col-md-4">
                    <label class="form-label">状態 *</label>
                    <select name="status" class="form-select" required>
                        <c:forEach var="st" items="${statusOptions}">
                            <option value="${st}" ${student.status == st ? 'selected' : ''}>${st}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="col-md-6">
                    <label class="form-label">メールアドレス *</label>
                    <input type="email" name="email" class="form-control" required
                           value="<c:out value='${student.email}'/>">
                </div>
                <div class="col-md-6">
                    <label class="form-label">電話番号 *</label>
                    <input type="text" name="phone" class="form-control" required
                           value="<c:out value='${student.phone}'/>">
                </div>
                <div class="col-12">
                    <label class="form-label">住所 *</label>
                    <textarea name="address" class="form-control" rows="2" required><c:out value='${student.address}'/></textarea>
                </div>
                <div class="col-md-4">
                    <label class="form-label">入学日 *</label>
                    <input type="date" name="enrollmentDate" class="form-control" required
                           value="${student.enrollmentDate}">
                </div>
            </div>
            <div class="mt-4">
                <button type="submit" class="btn btn-primary">保存</button>
                <a href="${pageContext.request.contextPath}/students" class="btn btn-outline-secondary">キャンセル</a>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
