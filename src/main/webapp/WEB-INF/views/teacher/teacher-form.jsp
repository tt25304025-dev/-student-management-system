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
        <c:set var="isEdit" value="${not empty teacher and not empty teacher.teacherId}"/>
        <form method="post" action="${pageContext.request.contextPath}/teachers/${isEdit ? 'edit' : 'add'}">
            <c:if test="${isEdit}">
                <input type="hidden" name="teacherId" value="${teacher.teacherId}">
            </c:if>
            <div class="row g-3">
                <div class="col-md-4">
                    <label class="form-label">社員番号 *</label>
                    <input type="text" name="employeeNo" class="form-control" required
                           value="<c:out value='${teacher.employeeNo}'/>">
                </div>
                <div class="col-md-4">
                    <label class="form-label">名 *</label>
                    <input type="text" name="firstName" class="form-control" required
                           value="<c:out value='${teacher.firstName}'/>">
                </div>
                <div class="col-md-4">
                    <label class="form-label">姓 *</label>
                    <input type="text" name="lastName" class="form-control" required
                           value="<c:out value='${teacher.lastName}'/>">
                </div>
                <div class="col-md-6">
                    <label class="form-label">メール *</label>
                    <input type="email" name="email" class="form-control" required
                           value="<c:out value='${teacher.email}'/>">
                </div>
                <div class="col-md-6">
                    <label class="form-label">電話番号 *</label>
                    <input type="text" name="phone" class="form-control" required
                           value="<c:out value='${teacher.phone}'/>">
                </div>
                <div class="col-md-6">
                    <label class="form-label">専門分野 *</label>
                    <input type="text" name="specialization" class="form-control" required
                           value="<c:out value='${teacher.specialization}'/>">
                </div>
                <div class="col-md-3">
                    <label class="form-label">入社日 *</label>
                    <input type="date" name="hireDate" class="form-control" required value="${teacher.hireDate}">
                </div>
                <div class="col-md-3">
                    <label class="form-label">状態 *</label>
                    <select name="status" class="form-select" required>
                        <option value="ACTIVE" ${teacher.status == 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
                        <option value="INACTIVE" ${teacher.status == 'INACTIVE' ? 'selected' : ''}>INACTIVE</option>
                    </select>
                </div>
            </div>
            <div class="mt-4">
                <button type="submit" class="btn btn-primary">保存</button>
                <a href="${pageContext.request.contextPath}/teachers" class="btn btn-outline-secondary">キャンセル</a>
            </div>
        </form>
    </div>
</div>

<%@ include file="/WEB-INF/views/common/footer.jsp" %>
