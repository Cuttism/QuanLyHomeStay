package com.homestay.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.homestay.dao.LoaiPhongDAO;
import com.homestay.dao.PhongDAO;
import com.homestay.entity.LoaiPhong;
import com.homestay.entity.Phong;
import com.homestay.support.Mocks;

/** Test HomeServlet.doGet - lọc danh sách phòng theo loại / trạng thái / từ khóa (dữ liệu mẫu giống HomestayDB.sql). */
class HomeServletTest {
    private final PhongDAO phongDAO = mock(PhongDAO.class);
    private final LoaiPhongDAO loaiPhongDAO = mock(LoaiPhongDAO.class);
    private final HomeServlet servlet = new HomeServlet(phongDAO, loaiPhongDAO);

    private static Phong room(int id, String so, String trangThai, int loai) {
        return Phong.builder().idPhong(id).soPhong(so).trangThai(trangThai).idLoaiPhong(loai).build();
    }

    @BeforeEach
    void seed() {
        when(loaiPhongDAO.findAll()).thenReturn(List.of(
                new LoaiPhong(1, "Phòng đơn", 300000d, 1, "1 giường đơn"),
                new LoaiPhong(2, "Phòng đôi", 500000d, 2, "1 giường đôi"),
                new LoaiPhong(3, "Phòng gia đình", 800000d, 4, "2 giường đôi")));
        when(phongDAO.findAll()).thenReturn(List.of(
                room(1, "P101", "Đang ở", 1), room(2, "P102", "Trống", 2), room(3, "P201", "Trống", 2),
                room(4, "P202", "Trống", 3), room(5, "P301", "Bảo trì", 1), room(6, "P302", "Trống", 3)));
    }

    /** Gọi doGet với tham số lọc và trả về danh sách số phòng hiển thị */
    @SuppressWarnings("unchecked")
    private List<String> search(String loai, String trangThai, String keyword) throws Exception {
        Mocks m = new Mocks().param("loai", loai).param("trangThai", trangThai).param("keyword", keyword);
        servlet.doGet(m.req, m.resp);
        verify(m.req).getRequestDispatcher("/WEB-INF/views/home.jsp");
        verify(m.dispatcher).forward(m.req, m.resp);
        return ((List<Phong>) m.attribute("listPhong")).stream().map(Phong::getSoPhong).toList();
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_HOME_01 Không lọc -> hiển thị đủ 6 phòng và 3 loại phòng")
    void noFilterShowsAllRooms() throws Exception {
        Mocks m = new Mocks();
        servlet.doGet(m.req, m.resp);
        assertEquals(6, ((List<?>) m.attribute("listPhong")).size());
        verify(m.req).setAttribute(eq("mapLoaiPhong"), argThat(map -> ((Map<?, ?>) map).size() == 3));
    }

    @Test
    @DisplayName("TC_HOME_02 Lọc loai=2 -> P102, P201")
    void filterByType() throws Exception {
        assertEquals(List.of("P102", "P201"), search("2", null, null));
    }

    @Test
    @DisplayName("TC_HOME_03 loai=999 (không tồn tại) -> danh sách rỗng")
    void unknownTypeReturnsEmpty() throws Exception {
        assertTrue(search("999", null, null).isEmpty());
    }

    @Test
    @DisplayName("TC_HOME_04 loai=abc (không phải số) -> bỏ qua bộ lọc, hiện đủ 6 phòng")
    void invalidTypeIgnored() throws Exception {
        assertEquals(6, search("abc", null, null).size());
    }

    @ParameterizedTest(name = "TC_HOME_05 trangThai=[{0}] -> {1} phòng (không phân biệt hoa/thường)")
    @CsvSource({ "Trống,4", "trống,4", "TRỐNG,4", "Đang ở,1", "Bảo trì,1" })
    void statusFilterIsCaseInsensitive(String trangThai, int expected) throws Exception {
        assertEquals(expected, search(null, trangThai, null).size());
    }

    @ParameterizedTest(name = "TC_HOME_06 keyword=[{0}] -> {1}")
    @CsvSource({ "p2,'P201,P202'", "P2,'P201,P202'", "p3,'P301,P302'" })
    void keywordFilter(String keyword, String expected) throws Exception {
        assertEquals(List.of(expected.split(",")), search(null, null, keyword));
    }

    @Test
    @DisplayName("TC_HOME_07 Kết hợp loai=2 + trangThai=Trống + keyword=p1 -> chỉ P102")
    void combinedFilters() throws Exception {
        assertEquals(List.of("P102"), search("2", "Trống", "p1"));
    }
}
