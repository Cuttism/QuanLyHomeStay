<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<%@ taglib uri="jakarta.tags.fmt" prefix="fmt" %>
<c:set var="pageTitle" value="Trang chủ - Danh sách phòng" scope="request" />
<jsp:include page="/WEB-INF/views/layout/header.jsp" />

<!-- HERO SHOWCASE (Phong Cách Xanh Dark Tech Banner) -->
<section class="pcx-hero py-5 mb-4">
    <div class="container py-2">
        <div class="row align-items-center g-4">
            <div class="col-lg-8">
                <span class="pcx-hero-tag mb-3">
                    <i class="bi bi-stars"></i> Bộ sưu tập không gian nghỉ dưỡng
                </span>
                <h1 class="display-6 fw-bolder mb-2">
                    Trải Nghiệm Homestay <span style="color:#22c55e;">Chuẩn Phong Cách Xanh</span>
                </h1>
                <p class="text-secondary mb-0" style="max-width: 620px; color:#94a3b8 !important;">
                    Không gian tối giản, tiện nghi hiện đại, tra cứu thông số phòng và tình trạng phòng trống theo thời gian thực.
                </p>
            </div>
            <div class="col-lg-4 text-lg-end">
                <div class="d-inline-block text-start p-3 rounded-4" style="background: rgba(255,255,255,0.05); border: 1px solid rgba(255,255,255,0.1);">
                    <div class="small text-uppercase fw-bold" style="color:#94a3b8;">Đang hiển thị</div>
                    <div class="fs-2 fw-bolder text-white">${listPhong.size()} <span class="fs-6 fw-normal" style="color:#4ade80;">phòng</span></div>
                    <div class="small" style="color:#cbd5e1;">Trên tổng ${mapLoaiPhong.size()} phân khúc loại phòng</div>
                </div>
            </div>
        </div>
    </div>
</section>

<div class="container">
    <!-- BỘ LỌC & CATEGORY PILLS (Phong Cách Xanh Collection Filter) -->
    <div class="pcx-filter-box mb-4">
        <div class="d-flex flex-wrap align-items-center gap-2 mb-3 pb-3 border-bottom">
            <span class="small fw-bold text-uppercase text-muted me-2"><i class="bi bi-funnel me-1"></i>Phân loại:</span>
            <a href="${ctx}/home" class="pcx-cat-pill ${empty selectedLoai ? 'active' : ''}">
                Tất cả (${mapLoaiPhong.size()} loại)
            </a>
            <c:forEach var="lp" items="${mapLoaiPhong.values()}">
                <a href="${ctx}/home?loai=${lp.idLoaiPhong}&trangThai=${selectedTrangThai}&keyword=${keyword}"
                   class="pcx-cat-pill ${lp.idLoaiPhong == selectedLoai ? 'active' : ''}">
                    <c:out value="${lp.tenLoai}"/>
                </a>
            </c:forEach>
        </div>

        <form class="row g-2 align-items-center" method="get" action="${ctx}/home">
            <div class="col-md-5">
                <div class="input-group">
                    <span class="input-group-text bg-white border-end-0 text-muted"><i class="bi bi-search"></i></span>
                    <input type="text" name="keyword" value="<c:out value='${keyword}'/>" class="form-control border-start-0"
                           placeholder="Tìm nhanh theo mã / số phòng (VD: P101, P202)...">
                </div>
            </div>
            <div class="col-md-3">
                <select name="loai" class="form-select">
                    <option value="">-- Mọi loại phòng --</option>
                    <c:forEach var="lp" items="${mapLoaiPhong.values()}">
                        <option value="${lp.idLoaiPhong}" ${lp.idLoaiPhong == selectedLoai ? 'selected' : ''}>
                            <c:out value="${lp.tenLoai}"/> (<fmt:formatNumber value="${lp.gia}" pattern="#,###"/>đ)
                        </option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-2">
                <select name="trangThai" class="form-select">
                    <option value="">-- Trạng thái --</option>
                    <c:forEach var="tt" items="Trống,Đang ở,Bảo trì">
                        <option value="${tt}" ${tt == selectedTrangThai ? 'selected' : ''}>${tt}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-2 d-flex gap-2">
                <button class="btn btn-pcx flex-grow-1"><i class="bi bi-sliders me-1"></i>Lọc</button>
                <a href="${ctx}/home" class="btn btn-pcx-outline" title="Xóa bộ lọc"><i class="bi bi-arrow-counterclockwise"></i></a>
            </div>
        </form>
    </div>

    <!-- LƯỚI SẢN PHẨM / PHÒNG (Gear Showcase Cards) -->
    <c:choose>
        <c:when test="${empty listPhong}">
            <div class="pcx-panel p-5 text-center">
                <i class="bi bi-inbox fs-1 text-muted"></i>
                <h5 class="fw-bold mt-3 mb-1">Không tìm thấy phòng phù hợp</h5>
                <p class="text-muted small mb-3">Thử thay đổi từ khóa hoặc xóa bộ lọc để xem toàn bộ danh sách phòng.</p>
                <a href="${ctx}/home" class="btn btn-pcx btn-sm">Xem tất cả phòng</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="row row-cols-1 row-cols-sm-2 row-cols-lg-3 row-cols-xl-4 g-4">
                <c:forEach var="p" items="${listPhong}">
                    <c:set var="lp" value="${mapLoaiPhong[p.idLoaiPhong]}" />
                    <div class="col">
                        <div class="pcx-card h-100 d-flex flex-column">
                            <div class="pcx-card-img-wrap">
                                <img src="${ctx}/images/${empty p.hinhAnh ? 'no-image.svg' : p.hinhAnh}"
                                     onerror="this.onerror=null;this.src='${ctx}/images/no-image.svg'"
                                     class="pcx-card-img" alt="Phòng ${p.soPhong}">
                                <span class="pcx-status-badge
                                    ${p.trangThai == 'Trống' ? 'pcx-status-available' : (p.trangThai == 'Đang ở' ? 'pcx-status-busy' : 'pcx-status-maint')}">
                                    <i class="bi ${p.trangThai == 'Trống' ? 'bi-check-circle-fill' : (p.trangThai == 'Đang ở' ? 'bi-dash-circle-fill' : 'bi-tools')} me-1"></i>${p.trangThai}
                                </span>
                                <span class="pcx-code-badge">#${p.soPhong}</span>
                            </div>

                            <div class="p-3 d-flex flex-column flex-grow-1">
                                <div class="pcx-card-category mb-1"><c:out value="${lp.tenLoai}"/></div>
                                <h5 class="pcx-card-title mb-2">Phòng ${p.soPhong}</h5>

                                <!-- Spec chips kiểu thông số kỹ thuật Gear -->
                                <div class="d-flex flex-wrap gap-1 mb-3">
                                    <span class="pcx-spec-chip">
                                        <i class="bi bi-people-fill text-success"></i> ${lp.sucChua} khách
                                    </span>
                                    <c:if test="${not empty lp.moTa}">
                                        <span class="pcx-spec-chip">
                                            <i class="bi bi-stars text-success"></i> <c:out value="${lp.moTa}"/>
                                        </span>
                                    </c:if>
                                </div>

                                <div class="mt-auto pt-3 border-top d-flex justify-content-between align-items-end">
                                    <div>
                                        <div class="text-muted" style="font-size: 0.72rem; font-weight:600; text-transform:uppercase;">Giá niêm yết</div>
                                        <div class="pcx-price">
                                            <fmt:formatNumber value="${lp.gia}" pattern="#,###" />₫
                                            <small class="fs-6 fw-normal text-muted">/đêm</small>
                                        </div>
                                    </div>
                                    <c:choose>
                                        <c:when test="${p.trangThai == 'Trống'}">
                                            <span class="btn btn-pcx btn-sm"><i class="bi bi-bag-check me-1"></i>Sẵn sàng</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="btn btn-pcx-outline btn-sm disabled">${p.trangThai}</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="/WEB-INF/views/layout/footer.jsp" />
