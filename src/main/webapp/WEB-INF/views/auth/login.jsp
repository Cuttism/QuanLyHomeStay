<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Đăng nhập hệ thống" scope="request" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-6 col-lg-5">
            <div class="pcx-panel">
                <div class="pcx-panel-header text-center py-3">
                    <span class="pcx-brand-badge me-2"><i class="bi bi-shield-lock-fill"></i></span>
                    <span class="fs-5 fw-bolder">ĐĂNG NHẬP TÀI KHOẢN</span>
                </div>
                <div class="p-4">
                    <!-- Thông báo khi bị AuthFilter chặn (Đăng nhập mức 2) -->
                    <c:if test="${not empty message}">
                        <div class="alert alert-warning d-flex align-items-center gap-2 py-2 small">
                            <i class="bi bi-exclamation-triangle-fill fs-5"></i>
                            <div>
                                <c:out value="${message}" />
                                <c:if test="${not empty sessionScope.securityUri}">
                                    <div class="text-muted mt-1">
                                        Đích đến đã lưu vết: <code><c:out value="${sessionScope.securityUri}"/></code>
                                    </div>
                                </c:if>
                            </div>
                        </div>
                    </c:if>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger d-flex align-items-center gap-2 py-2 small">
                            <i class="bi bi-x-circle-fill fs-5"></i>
                            <div>${error}</div>
                        </div>
                    </c:if>

                    <form method="post" action="${ctx}/login">
                        <div class="mb-3">
                            <label class="form-label fw-semibold small text-uppercase text-muted">Email hoặc Tên đăng nhập</label>
                            <div class="input-group">
                                <span class="input-group-text bg-light"><i class="bi bi-person"></i></span>
                                <input type="text" name="login" value="<c:out value='${login}'/>"
                                       class="form-control" placeholder="VD: admin@homestay.com hoặc admin" required autofocus>
                            </div>
                        </div>
                        <div class="mb-4">
                            <label class="form-label fw-semibold small text-uppercase text-muted">Mật khẩu</label>
                            <div class="input-group">
                                <span class="input-group-text bg-light"><i class="bi bi-key"></i></span>
                                <input type="password" name="password" class="form-control" placeholder="Nhập mật khẩu..." required>
                            </div>
                        </div>
                        <button class="btn btn-pcx w-100 py-2">
                            <i class="bi bi-box-arrow-in-right me-1"></i> Đăng nhập ngay
                        </button>
                    </form>

                    <div class="text-center mt-3 small">
                        Chưa có tài khoản? <a href="${ctx}/register" id="link-register">Đăng ký ngay</a>
                    </div>

                    <div class="mt-4 pt-3 border-top small text-muted">
                        <div class="fw-bold text-dark mb-1"><i class="bi bi-info-circle text-success me-1"></i>Tài khoản mẫu trong CSDL:</div>
                        <div>&bull; Quản trị (Admin): <code>admin</code> / <code>admin@homestay.com</code> (MK: <code>123</code>)</div>
                        <div>&bull; Nhân viên: <code>nv01</code> / <code>nv01@homestay.com</code> (MK: <code>123</code>)</div>
                        <div>&bull; Khách hàng: <code>khach01</code> / <code>khach01@gmail.com</code> (MK: <code>123</code>)</div>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
