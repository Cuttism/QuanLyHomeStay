package com.homestay.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.homestay.dao.TaiKhoanDAO;
import com.homestay.entity.TaiKhoan;
import com.homestay.support.Mocks;

/** Test RegisterServlet.doPost - kiểm tra dữ liệu đăng ký, trùng tài khoản/email. */
class RegisterServletTest {
    private static final String OK_NAME = "Nguyễn Văn A";
    private static final String OK_EMAIL = "svtest@gmail.com";

    private final TaiKhoanDAO dao = mock(TaiKhoanDAO.class);
    private final RegisterServlet servlet = new RegisterServlet(dao);

    private static TaiKhoan created(String username) {
        return TaiKhoan.builder().idTaiKhoan(10).username(username).idVaiTro(3).trangThai("Hoạt động").build();
    }

    private Mocks post(String username, String email, String pw, String confirm, String hoTen, String sdt,
            String cccd) throws Exception {
        Mocks m = new Mocks().param("username", username).param("email", email).param("password", pw)
                .param("confirmPassword", confirm).param("hoTen", hoTen).param("sdt", sdt).param("cccd", cccd)
                .param("diaChi", "Quận 1");
        servlet.doPost(m.req, m.resp);
        return m;
    }

    private void assertRegistered(Mocks m) throws Exception {
        String url = m.redirectedTo();
        assertTrue(url.startsWith(Mocks.CTX + "/login?message="));
        assertTrue(URLDecoder.decode(url, StandardCharsets.UTF_8).contains("Đăng ký thành công"));
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_REG_01 Đăng ký hợp lệ -> gọi sp_DangKy và chuyển về /login")
    void registerValid() throws Exception {
        when(dao.findByUsername("svtest01")).thenReturn(null, created("svtest01"));
        Mocks m = post("svtest01", OK_EMAIL, "123456", "123456", OK_NAME, "0901234567", "079012345678");
        verify(dao).registerCustomer("svtest01", "123456", OK_EMAIL, OK_NAME, "0901234567", "079012345678", "Quận 1");
        assertRegistered(m);
    }

    @Test
    @DisplayName("TC_REG_02 Tên đăng nhập đã tồn tại")
    void duplicateUsername() throws Exception {
        when(dao.findByUsername("admin")).thenReturn(created("admin"));
        Mocks m = post("admin", OK_EMAIL, "123456", "123456", OK_NAME, "", "");
        assertEquals("Tên đăng nhập đã tồn tại!", m.attribute("error"));
        verify(dao, never()).registerCustomer(any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    @DisplayName("TC_REG_03 Email đã được sử dụng")
    void duplicateEmail() throws Exception {
        when(dao.findByEmail("admin@homestay.com")).thenReturn(created("admin"));
        Mocks m = post("svtest02", "admin@homestay.com", "123456", "123456", OK_NAME, "", "");
        assertEquals("Email đã được sử dụng!", m.attribute("error"));
        verify(dao, never()).registerCustomer(any(), any(), any(), any(), any(), any(), any());
    }

    static Stream<Arguments> invalidData() {
        String u = "Tên đăng nhập gồm 4-50 ký tự chữ, số hoặc gạch dưới!";
        return Stream.of(
                Arguments.of("TC_REG_04 mật khẩu xác nhận không khớp", "svtest03", OK_EMAIL, "123456", "654321",
                        OK_NAME, "", "", "Mật khẩu xác nhận không khớp!"),
                Arguments.of("TC_REG_05a mật khẩu 5 ký tự", "svtest03", OK_EMAIL, "12345", "12345", OK_NAME, "", "",
                        "Mật khẩu phải từ 6 đến 100 ký tự!"),
                Arguments.of("TC_REG_05c mật khẩu 101 ký tự", "svtest03", OK_EMAIL, "p".repeat(101), "p".repeat(101),
                        OK_NAME, "", "", "Mật khẩu phải từ 6 đến 100 ký tự!"),
                Arguments.of("TC_REG_06a username 3 ký tự", "abc", OK_EMAIL, "123456", "123456", OK_NAME, "", "", u),
                Arguments.of("TC_REG_06b username 51 ký tự", "a".repeat(51), OK_EMAIL, "123456", "123456", OK_NAME,
                        "", "", u),
                Arguments.of("TC_REG_06c username có ký tự đặc biệt", "ab c$", OK_EMAIL, "123456", "123456", OK_NAME,
                        "", "", u),
                Arguments.of("TC_REG_07 email sai định dạng", "svtest03", "abc@", "123456", "123456", OK_NAME, "", "",
                        "Email không hợp lệ!"),
                Arguments.of("TC_REG_08 họ tên để trống", "svtest03", OK_EMAIL, "123456", "123456", "", "", "",
                        "Họ tên không được để trống!"),
                Arguments.of("TC_REG_09 số điện thoại sai", "svtest03", OK_EMAIL, "123456", "123456", OK_NAME, "12ab",
                        "", "Số điện thoại không hợp lệ!"),
                Arguments.of("TC_REG_10 CCCD không đủ 12 số", "svtest03", OK_EMAIL, "123456", "123456", OK_NAME, "",
                        "123", "CCCD phải gồm 12 chữ số!"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidData")
    void invalidInput(String name, String username, String email, String pw, String confirm, String hoTen,
            String sdt, String cccd, String expectedError) throws Exception {
        Mocks m = post(username, email, pw, confirm, hoTen, sdt, cccd);
        assertEquals(expectedError, m.attribute("error"));
        verify(m.dispatcher).forward(m.req, m.resp);
        verify(dao, never()).registerCustomer(any(), any(), any(), any(), any(), any(), any());
    }

    static Stream<Arguments> boundaryValid() {
        return Stream.of(
                Arguments.of("TC_REG_05b mật khẩu đúng 6 ký tự", "svtest04", "123456"),
                Arguments.of("TC_REG_06d username đúng 4 ký tự", "abcd", "123456"),
                Arguments.of("TC_REG_06e username đúng 50 ký tự", "a".repeat(50), "123456"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("boundaryValid")
    void boundaryValid(String name, String username, String pw) throws Exception {
        when(dao.findByUsername(username)).thenReturn(null, created(username));
        Mocks m = post(username, OK_EMAIL, pw, pw, OK_NAME, "", "");
        assertRegistered(m);
    }

    @Test
    @DisplayName("TC_REG_11 sp_DangKy lỗi (DAO nuốt exception, không tạo được tài khoản) -> Đăng ký thất bại")
    void databaseFailure() throws Exception {
        when(dao.registerCustomer(any(), any(), any(), any(), any(), any(), any())).thenReturn(0);
        Mocks m = post("svtest05", OK_EMAIL, "123456", "123456", OK_NAME, "", "");
        assertEquals("Đăng ký thất bại, vui lòng thử lại!", m.attribute("error"));
    }
}
