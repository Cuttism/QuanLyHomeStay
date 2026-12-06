<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="pageTitle" value="Đăng ký tài khoản" scope="request" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-8 col-lg-6">
            <div class="pcx-panel">
                <div class="pcx-panel-header text-center py-3">
                    <span class="pcx-brand-badge me-2"><i class="bi bi-person-plus-fill"></i></span>
                    <span class="fs-5 fw-bolder">ĐĂNG KÝ TÀI KHOẢN KHÁCH HÀNG</span>
                </div>
                <div class="p-4">
                    <c:if test="${not empty error}">
                        <div class="alert alert-danger d-flex align-items-center gap-2 py-2 small">
                            <i class="bi bi-x-circle-fill fs-5"></i>
                            <div><c:out value="${error}"/></div>
                        </div>
                    </c:if>

                    <form method="post" action="${ctx}/register">
                        <div class="row g-3">
                            <div class="col-md-6">
                                <label class="form-label small fw-bold text-uppercase text-muted">Tên đăng nhập <span class="text-danger">*</span></label>
                                <input type="text" name="username" value="<c:out value='${username}'/>" class="form-control" required>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-bold text-uppercase text-muted">Email <span class="text-danger">*</span></label>
                                <input type="text" name="email" value="<c:out value='${email}'/>" class="form-control" required>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-bold text-uppercase text-muted">Mật khẩu <span class="text-danger">*</span></label>
                                <input type="password" name="password" class="form-control" required>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-bold text-uppercase text-muted">Nhập lại mật khẩu <span class="text-danger">*</span></label>
                                <input type="password" name="confirmPassword" class="form-control" required>
                            </div>
                            <div class="col-12">
                                <label class="form-label small fw-bold text-uppercase text-muted">Họ tên <span class="text-danger">*</span></label>
                                <input type="text" name="hoTen" value="<c:out value='${hoTen}'/>" class="form-control" required>
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-bold text-uppercase text-muted">Số điện thoại</label>
                                <input type="text" name="sdt" value="<c:out value='${sdt}'/>" class="form-control">
                            </div>
                            <div class="col-md-6">
                                <label class="form-label small fw-bold text-uppercase text-muted">CCCD (12 số)</label>
                                <input type="text" name="cccd" value="<c:out value='${cccd}'/>" class="form-control">
                            </div>
                            <div class="col-12">
                                <label class="form-label small fw-bold text-uppercase text-muted">Địa chỉ</label>
                                <input type="text" name="diaChi" value="<c:out value='${diaChi}'/>" class="form-control">
                            </div>
                        </div>
                        <button class="btn btn-pcx w-100 py-2 mt-4">
                            <i class="bi bi-person-check me-1"></i> Đăng ký
                        </button>
                    </form>

                    <div class="text-center mt-3 small">
                        Đã có tài khoản? <a href="${ctx}/login">Đăng nhập</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
