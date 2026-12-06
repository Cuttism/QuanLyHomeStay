<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" scope="request" />
<c:set var="user" value="${sessionScope.currentUser}" />
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${empty pageTitle ? 'Homestay Nhóm 3' : pageTitle} | Homestay Phong Cách Xanh</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.2/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css" rel="stylesheet">
    <link href="${ctx}/css/style.css" rel="stylesheet">
</head>
<body class="d-flex flex-column min-vh-100">

<!-- Thanh thông báo đỉnh trang (Phong Cách Xanh Announcement Bar) -->
<div class="pcx-topbar py-2">
    <div class="container d-flex flex-wrap justify-content-between align-items-center">
        <div>
            <i class="bi bi-lightning-charge-fill text-success me-1"></i>
            <span class="highlight">HOMESTAY SERIES 2026</span> &mdash; Đặt phòng trực tuyến &bull; Nhận phòng nhanh 24/7
        </div>
        <div class="d-none d-md-flex gap-3">
            <span><i class="bi bi-shield-check text-success me-1"></i>Giá niêm yết minh bạch</span>
            <span><i class="bi bi-headset text-success me-1"></i>Hotline: 1900 6868</span>
        </div>
    </div>
</div>

<!-- Thanh điều hướng chính (Dark Slate + Emerald Accent) -->
<nav class="navbar navbar-expand-lg navbar-dark pcx-navbar sticky-top">
    <div class="container">
        <a class="navbar-brand pcx-brand" href="${ctx}/home">
            <span class="pcx-brand-badge"><i class="bi bi-house-heart-fill"></i></span>
            <span>HOMESTAY<span class="accent">XANH</span></span>
        </a>
        <button class="navbar-toggler border-0" type="button" data-bs-toggle="collapse" data-bs-target="#mainNav">
            <span class="navbar-toggler-icon"></span>
        </button>
        <div class="collapse navbar-collapse" id="mainNav">
            <ul class="navbar-nav me-auto ms-lg-3 gap-1">
                <li class="nav-item">
                    <a class="nav-link" href="${ctx}/home"><i class="bi bi-grid-1x2 me-1"></i>Danh sách phòng</a>
                </li>
                <li class="nav-item">
                    <a class="nav-link" href="${ctx}/manager/loai-phong">
                        <i class="bi bi-Sliders2-vertical bi-sliders me-1"></i>Quản lý loại phòng
                    </a>
                </li>
            </ul>

            <ul class="navbar-nav align-items-lg-center gap-2">
                <c:choose>
                    <c:when test="${empty user}">
                        <li class="nav-item">
                            <a class="btn btn-pcx btn-sm px-3" href="${ctx}/login">
                                <i class="bi bi-person-fill me-1"></i> Đăng nhập
                            </a>
                        </li>
                    </c:when>
                    <c:otherwise>
                        <li class="nav-item dropdown">
                            <a class="nav-link dropdown-toggle d-flex align-items-center gap-2" href="#" data-bs-toggle="dropdown">
                                <i class="bi bi-person-circle text-success fs-5"></i>
                                <span>${user.username}</span>
                                <span class="badge rounded-pill" style="background: rgba(0,177,79,0.2); color:#4ade80; border:1px solid rgba(0,177,79,0.4);">
                                    ${user.idVaiTro == 1 ? 'ADMIN' : (user.idVaiTro == 2 ? 'STAFF' : 'MEMBER')}
                                </span>
                            </a>
                            <ul class="dropdown-menu dropdown-menu-end shadow border-0 mt-2">
                                <li class="px-3 py-1 small text-muted">${user.email}</li>
                                <li><hr class="dropdown-divider"></li>
                                <c:if test="${user.idVaiTro == 1}">
                                    <li>
                                        <a class="dropdown-item" href="${ctx}/manager/loai-phong">
                                            <i class="bi bi-layers me-2 text-success"></i>Quản lý loại phòng
                                        </a>
                                    </li>
                                </c:if>
                                <li>
                                    <a class="dropdown-item text-danger" href="${ctx}/logout">
                                        <i class="bi bi-box-arrow-right me-2"></i>Đăng xuất
                                    </a>
                                </li>
                            </ul>
                        </li>
                    </c:otherwise>
                </c:choose>
            </ul>
        </div>
    </div>
</nav>
<main class="flex-grow-1">
