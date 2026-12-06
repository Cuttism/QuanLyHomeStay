<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Quản lý danh mục loại phòng" scope="request" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />
<c:set var="base" value="${ctx}/manager/loai-phong" />

<div class="container py-4">
    <div class="d-flex flex-wrap justify-content-between align-items-center mb-4">
        <div>
            <span class="badge bg-success-subtle text-success border border-success-subtle mb-1">ADMIN CONSOLE &bull; LAB 4 BÀI 4</span>
            <h3 class="fw-bolder mb-0"><i class="bi bi-layers-half text-success me-2"></i>Quản lý danh mục Loại Phòng</h3>
        </div>
        <a href="${ctx}/home" class="btn btn-pcx-outline btn-sm">
            <i class="bi bi-arrow-left me-1"></i>Xem trang trưng bày
        </a>
    </div>

    <c:if test="${not empty message}">
        <div class="alert alert-success d-flex align-items-center gap-2 py-2">
            <i class="bi bi-check-circle-fill"></i><div>${message}</div>
        </div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger d-flex align-items-center gap-2 py-2">
            <i class="bi bi-exclamation-octagon-fill"></i><div>${error}</div>
        </div>
    </c:if>

    <div class="row g-4">
        <!-- FORM CRUD -->
        <div class="col-lg-4">
            <div class="pcx-panel">
                <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                    <span><i class="bi bi-sliders me-2 text-success"></i>${empty form.idLoaiPhong ? 'Thêm loại phòng mới' : 'Chỉnh sửa loại phòng'}</span>
                    <c:if test="${not empty form.idLoaiPhong}">
                        <span class="badge bg-success">#${form.idLoaiPhong}</span>
                    </c:if>
                </div>
                <div class="p-3 p-md-4">
                    <form method="post">
                        <div class="mb-3">
                            <label class="form-label small fw-bold text-uppercase text-muted">Mã loại phòng</label>
                            <input name="idLoaiPhong" value="${form.idLoaiPhong}" class="form-control bg-light" readonly placeholder="Tự động sinh (IDENTITY)">
                        </div>
                        <div class="mb-3">
                            <label class="form-label small fw-bold text-uppercase text-muted">Tên loại phòng <span class="text-danger">*</span></label>
                            <input name="tenLoai" value="<c:out value='${form.tenLoai}'/>" class="form-control" maxlength="100" placeholder="VD: Phòng Deluxe, Phòng Đơn..." required>
                        </div>
                        <div class="row">
                            <div class="col-7 mb-3">
                                <label class="form-label small fw-bold text-uppercase text-muted">Đơn giá / đêm (₫) <span class="text-danger">*</span></label>
                                <input name="gia" type="number" min="0" step="1000" class="form-control" required
                                       value="<fmt:formatNumber value='${form.gia}' pattern='0' />">
                            </div>
                            <div class="col-5 mb-3">
                                <label class="form-label small fw-bold text-uppercase text-muted">Sức chứa <span class="text-danger">*</span></label>
                                <input name="sucChua" type="number" min="1" value="${form.sucChua}" class="form-control" required>
                            </div>
                        </div>
                        <div class="mb-4">
                            <label class="form-label small fw-bold text-uppercase text-muted">Thông số / Mô tả tiện nghi</label>
                            <textarea name="moTa" rows="3" maxlength="500" class="form-control" placeholder="VD: 1 giường đôi, ban công, view đồi thông..."><c:out value="${form.moTa}"/></textarea>
                        </div>
                        <div class="d-flex flex-wrap gap-2">
                            <button formaction="${base}/create" class="btn btn-pcx" ${empty form.idLoaiPhong ? '' : 'disabled'}>
                                <i class="bi bi-plus-lg me-1"></i>Thêm mới
                            </button>
                            <button formaction="${base}/update" class="btn btn-pcx-dark" ${empty form.idLoaiPhong ? 'disabled' : ''}>
                                <i class="bi bi-check2-circle me-1"></i>Cập nhật
                            </button>
                            <button formaction="${base}/delete" class="btn btn-outline-danger" formnovalidate ${empty form.idLoaiPhong ? 'disabled' : ''}
                                    onclick="return confirm('Bạn chắc chắn muốn xóa loại phòng này?')">
                                <i class="bi bi-trash"></i> Xóa
                            </button>
                            <a href="${base}" class="btn btn-pcx-outline ms-auto">
                                <i class="bi bi-arrow-counterclockwise"></i> Làm mới
                            </a>
                        </div>
                    </form>
                </div>
            </div>
        </div>

        <!-- BẢNG DANH SÁCH -->
        <div class="col-lg-8">
            <div class="pcx-panel">
                <div class="pcx-panel-header d-flex justify-content-between align-items-center">
                    <span><i class="bi bi-table me-2 text-success"></i>Danh sách phân khúc loại phòng</span>
                    <span class="badge bg-secondary">${items.size()} danh mục</span>
                </div>
                <div class="table-responsive">
                    <table class="table table-hover align-middle mb-0 pcx-table">
                        <thead>
                        <tr>
                            <th>Mã</th>
                            <th>Tên loại phòng</th>
                            <th class="text-end">Giá niêm yết</th>
                            <th class="text-center">Sức chứa</th>
                            <th>Thông số / Mô tả</th>
                            <th class="text-end">Thao tác</th>
                        </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="item" items="${items}">
                            <tr class="${item.idLoaiPhong == form.idLoaiPhong ? 'table-success' : ''}">
                                <td class="fw-bold text-muted">#${item.idLoaiPhong}</td>
                                <td class="fw-bold text-dark"><c:out value="${item.tenLoai}"/></td>
                                <td class="text-end fw-bold" style="color: var(--pcx-green-dark);">
                                    <fmt:formatNumber value="${item.gia}" pattern="#,###" />₫
                                </td>
                                <td class="text-center">
                                    <span class="pcx-spec-chip"><i class="bi bi-people-fill text-success"></i> ${item.sucChua}</span>
                                </td>
                                <td class="text-muted small"><c:out value="${item.moTa}"/></td>
                                <td class="text-end">
                                    <a href="${base}/edit?id=${item.idLoaiPhong}" class="btn btn-sm btn-pcx-outline">
                                        <i class="bi bi-pencil-square me-1"></i>Chọn
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty items}">
                            <tr><td colspan="6" class="text-center text-muted py-4">Chưa có dữ liệu loại phòng.</td></tr>
                        </c:if>
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
