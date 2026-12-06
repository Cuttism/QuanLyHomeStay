package com.homestay.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;

import com.homestay.dao.LoaiPhongDAO;
import com.homestay.entity.LoaiPhong;
import com.homestay.support.Mocks;

/** Test LoaiPhongServlet - CRUD loại phòng: kỹ thuật phân vùng tương đương + giá trị biên. */
class LoaiPhongServletTest {
    private static final String VIEW = "/WEB-INF/views/manager/loai-phong.jsp";
    private static final String LIST_URL = Mocks.CTX + "/manager/loai-phong";

    private final LoaiPhongDAO dao = mock(LoaiPhongDAO.class);
    private final LoaiPhongServlet servlet = new LoaiPhongServlet(dao);

    /** Dựng request POST với các tham số của form loại phòng */
    private Mocks form(String action, String id, String ten, String gia, String suc, String moTa) {
        Mocks m = new Mocks().pathInfo(action);
        return m.param("idLoaiPhong", id).param("tenLoai", ten).param("gia", gia).param("sucChua", suc)
                .param("moTa", moTa);
    }

    private void assertShowsError(Mocks m, String expected) throws Exception {
        assertEquals(expected, m.attribute("error"));
        verify(m.req).getRequestDispatcher(VIEW);
        verify(m.dispatcher).forward(m.req, m.resp);
    }

    // ---------------- GET ----------------

    @Test
    @Tag("smoke")
    @DisplayName("TC_LP_01 Mở trang: form trống + danh sách loại phòng")
    void listPage() throws Exception {
        List<LoaiPhong> data = List.of(new LoaiPhong(1, "Phòng đơn", 300000d, 1, "1 giường đơn"));
        when(dao.findAll()).thenReturn(data);
        Mocks m = new Mocks().pathInfo(null);
        servlet.doGet(m.req, m.resp);
        assertEquals(data, m.attribute("items"));
        assertNull(((LoaiPhong) m.attribute("form")).getIdLoaiPhong());
        verify(m.dispatcher).forward(m.req, m.resp);
    }

    @Test
    @DisplayName("TC_LP_02 /edit?id=1 đổ dữ liệu lên form")
    void editFillsForm() throws Exception {
        LoaiPhong lp = new LoaiPhong(1, "Phòng đơn", 300000d, 1, "1 giường đơn");
        when(dao.findById(1)).thenReturn(lp);
        Mocks m = new Mocks().pathInfo("/edit").param("id", "1");
        servlet.doGet(m.req, m.resp);
        assertSame(lp, m.attribute("form"));
    }

    @ParameterizedTest(name = "TC_LP_03 /edit với id=[{0}] -> không tìm thấy")
    @NullSource
    @ValueSource(strings = { "999", "abc" })
    void editNotFound(String id) throws Exception {
        Mocks m = new Mocks().pathInfo("/edit").param("id", id);
        servlet.doGet(m.req, m.resp);
        assertEquals("Không tìm thấy loại phòng cần sửa!", m.attribute("error"));
    }

    @Test
    @DisplayName("TC_LP_05 Thông báo flash chỉ hiện 1 lần (Post/Redirect/Get)")
    void flashMessageShownOnce() throws Exception {
        Mocks m = new Mocks().pathInfo(null);
        m.sessionAttrs.put("flash", "Thêm loại phòng thành công!");
        servlet.doGet(m.req, m.resp);
        assertEquals("Thêm loại phòng thành công!", m.attribute("message"));
        assertNull(m.sessionAttrs.get("flash"));
    }

    // ---------------- POST /create ----------------

    static Stream<Arguments> validCreateData() {
        return Stream.of(
                Arguments.of("TC_LP_04 dữ liệu hợp lệ", "Phòng Deluxe", "650000", "3", "View hồ"),
                Arguments.of("TC_LP_07 tên đúng 100 ký tự", "a".repeat(100), "500000", "2", "mô tả"),
                Arguments.of("TC_LP_09 giá = 0", "Phòng khuyến mãi", "0", "2", "mô tả"),
                Arguments.of("TC_LP_11 sức chứa = 1", "Phòng đơn mini", "300000", "1", "mô tả"),
                Arguments.of("TC_LP_13 mô tả đúng 500 ký tự", "Phòng Deluxe", "650000", "3", "m".repeat(500)),
                Arguments.of("TC_LP_15 mô tả để trống", "Phòng Deluxe", "650000", "3", ""));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("validCreateData")
    void createValid(String name, String ten, String gia, String suc, String moTa) throws Exception {
        when(dao.create(any())).thenReturn(1);
        Mocks m = form("/create", null, ten, gia, suc, moTa);
        servlet.doPost(m.req, m.resp);

        ArgumentCaptor<LoaiPhong> saved = ArgumentCaptor.forClass(LoaiPhong.class);
        verify(dao).create(saved.capture());
        assertEquals(ten, saved.getValue().getTenLoai());
        assertEquals(Double.valueOf(gia), saved.getValue().getGia());
        assertEquals(Integer.valueOf(suc), saved.getValue().getSucChua());
        assertEquals("Thêm loại phòng thành công!", m.sessionAttrs.get("flash"));
        assertEquals(LIST_URL, m.redirectedTo());
    }

    static Stream<Arguments> invalidCreateData() {
        String errTen = "Tên loại phòng không được để trống!";
        String errGia = "Giá phải là số và không được âm!";
        String errSuc = "Sức chứa phải là số nguyên lớn hơn 0!";
        return Stream.of(
                Arguments.of("TC_LP_06a tên rỗng", "", "500000", "2", "", errTen),
                Arguments.of("TC_LP_06b tên toàn khoảng trắng", "   ", "500000", "2", "", errTen),
                Arguments.of("TC_LP_08 tên 101 ký tự", "a".repeat(101), "500000", "2", "",
                        "Tên loại phòng tối đa 100 ký tự!"),
                Arguments.of("TC_LP_10a giá âm (-1)", "Deluxe", "-1", "2", "", errGia),
                Arguments.of("TC_LP_10b giá là chữ", "Deluxe", "abc", "2", "", errGia),
                Arguments.of("TC_LP_10c giá để trống", "Deluxe", "", "2", "", errGia),
                Arguments.of("TC_LP_12a sức chứa = 0", "Deluxe", "500000", "0", "", errSuc),
                Arguments.of("TC_LP_12b sức chứa âm (-3)", "Deluxe", "500000", "-3", "", errSuc),
                Arguments.of("TC_LP_12c sức chứa là số thập phân", "Deluxe", "500000", "2.5", "", errSuc),
                Arguments.of("TC_LP_14 mô tả 501 ký tự", "Deluxe", "500000", "2", "m".repeat(501),
                        "Mô tả tối đa 500 ký tự!"),
                Arguments.of("TC_LP_06c nhiều trường sai: chỉ báo lỗi đầu tiên (tên)", "", "-5", "0", "", errTen));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidCreateData")
    void createInvalid(String name, String ten, String gia, String suc, String moTa, String expectedError)
            throws Exception {
        Mocks m = form("/create", null, ten, gia, suc, moTa);
        servlet.doPost(m.req, m.resp);
        assertShowsError(m, expectedError);
        verify(dao, never()).create(any());
    }

    // ---------------- POST /update ----------------

    @Test
    @DisplayName("TC_LP_16 Cập nhật hợp lệ")
    void updateValid() throws Exception {
        when(dao.update(any())).thenReturn(1);
        Mocks m = form("/update", "1", "Phòng đơn", "350000", "1", "1 giường đơn");
        servlet.doPost(m.req, m.resp);
        assertEquals("Cập nhật loại phòng thành công!", m.sessionAttrs.get("flash"));
        assertEquals(LIST_URL, m.redirectedTo());
    }

    @Test
    @DisplayName("TC_LP_17 Cập nhật khi chưa chọn loại phòng")
    void updateWithoutId() throws Exception {
        Mocks m = form("/update", null, "Phòng đơn", "350000", "1", "");
        servlet.doPost(m.req, m.resp);
        assertShowsError(m, "Vui lòng chọn loại phòng cần cập nhật!");
        verify(dao, never()).update(any());
    }

    @Test
    @DisplayName("TC_LP_18 Cập nhật id không tồn tại (DAO trả 0) -> Cập nhật thất bại")
    void updateUnknownId() throws Exception {
        when(dao.update(any())).thenReturn(0);
        Mocks m = form("/update", "999", "Phòng đơn", "350000", "1", "");
        servlet.doPost(m.req, m.resp);
        assertShowsError(m, "Cập nhật thất bại!");
    }

    // ---------------- POST /delete ----------------

    @Test
    @DisplayName("TC_LP_19 Xóa loại phòng không còn phòng tham chiếu")
    void deleteValid() throws Exception {
        when(dao.delete(7)).thenReturn(1);
        Mocks m = form("/delete", "7", "", "", "", "");
        servlet.doPost(m.req, m.resp);
        assertEquals("Xóa loại phòng thành công!", m.sessionAttrs.get("flash"));
        assertEquals(LIST_URL, m.redirectedTo());
    }

    @Test
    @DisplayName("TC_LP_20 Xóa loại phòng đang có phòng (DAO trả 0 do lỗi khóa ngoại)")
    void deleteInUse() throws Exception {
        when(dao.delete(1)).thenReturn(0);
        Mocks m = form("/delete", "1", "", "", "", "");
        servlet.doPost(m.req, m.resp);
        assertShowsError(m, "Không thể xóa: vẫn còn phòng thuộc loại này!");
    }

    @Test
    @DisplayName("TC_LP_21 Xóa khi chưa chọn loại phòng")
    void deleteWithoutId() throws Exception {
        Mocks m = form("/delete", null, "", "", "", "");
        servlet.doPost(m.req, m.resp);
        assertShowsError(m, "Vui lòng chọn loại phòng cần xóa!");
        verify(dao, never()).delete(any());
    }

    @Test
    @DisplayName("TC_LP_22 Xóa id không tồn tại: hiện cùng thông báo 'vẫn còn phòng' (thông báo gây hiểu nhầm - góp ý cải tiến)")
    void deleteUnknownIdShowsSameMessage() throws Exception {
        when(dao.delete(999)).thenReturn(0);
        Mocks m = form("/delete", "999", "", "", "", "");
        servlet.doPost(m.req, m.resp);
        assertShowsError(m, "Không thể xóa: vẫn còn phòng thuộc loại này!");
    }

    // ---------------- POST không có action ----------------

    @ParameterizedTest(name = "TC_LP_24 POST với pathInfo=[{0}] -> quay về danh sách")
    @NullSource
    @ValueSource(strings = { "/", "/abc", "/edit" })
    void unknownActionRedirectsToList(String pathInfo) throws Exception {
        Mocks m = form(pathInfo, null, "", "", "", "");
        servlet.doPost(m.req, m.resp);
        assertEquals(LIST_URL, m.redirectedTo());
        verifyNoInteractions(dao);
    }
}
