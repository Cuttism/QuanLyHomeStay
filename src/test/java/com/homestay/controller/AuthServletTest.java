package com.homestay.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import com.homestay.dao.TaiKhoanDAO;
import com.homestay.entity.TaiKhoan;
import com.homestay.support.Mocks;
import com.homestay.util.AuthUtil;

/** Test AuthServlet (doGet/doPost cho /login và /logout) - Y1 trong tài liệu test case. */
class AuthServletTest {
    private static final String ERR_WRONG = "Sai email/tên đăng nhập hoặc mật khẩu!";
    private static final String ERR_EMPTY = "Vui lòng nhập email/tên đăng nhập và mật khẩu!";
    private static final String ERR_LOCKED = "Tài khoản của bạn đã bị khóa. Vui lòng liên hệ quản trị viên!";

    private final TaiKhoanDAO dao = mock(TaiKhoanDAO.class);
    private final AuthServlet servlet = new AuthServlet(dao);
    private Mocks m;

    @BeforeEach
    void setUp() {
        m = new Mocks().servletPath("/login");
    }

    private static TaiKhoan acc(String username, String password, String trangThai, int role) {
        return TaiKhoan.builder().idTaiKhoan(1).username(username).password(password)
                .email(username + "@homestay.com").trangThai(trangThai).idVaiTro(role).build();
    }

    private void submit(String login, String password) throws Exception {
        m.param("login", login).param("password", password);
        servlet.doPost(m.req, m.resp);
    }

    private void assertLoginRejected(String expectedError) throws Exception {
        assertEquals(expectedError, m.attribute("error"));
        verify(m.dispatcher).forward(m.req, m.resp);
        assertNull(m.sessionAttrs.get(AuthUtil.USER_SESSION), "Không được lưu currentUser khi đăng nhập thất bại");
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_AUTH_01 Đăng nhập Admin bằng username -> /manager/loai-phong")
    void adminLoginRedirectsToManager() throws Exception {
        when(dao.findByEmailOrUsername("admin")).thenReturn(acc("admin", "123", "Hoạt động", 1));
        submit("admin", "123");
        assertEquals(Mocks.CTX + "/manager/loai-phong", m.redirectedTo());
        assertNotNull(m.sessionAttrs.get(AuthUtil.USER_SESSION));
    }

    @ParameterizedTest(name = "TC_AUTH_02/03 đăng nhập bằng {0} -> /home")
    @CsvSource({ "nv01@homestay.com,nv01,2", "khach01,khach01,3" })
    void nonAdminLoginRedirectsToHome(String login, String username, int role) throws Exception {
        when(dao.findByEmailOrUsername(login)).thenReturn(acc(username, "123", "Hoạt động", role));
        submit(login, "123");
        assertEquals(Mocks.CTX + "/home", m.redirectedTo());
        assertNotNull(m.sessionAttrs.get(AuthUtil.USER_SESSION));
    }

    @Test
    @DisplayName("TC_AUTH_04 Sai mật khẩu -> báo lỗi, giữ lại ô login")
    void wrongPassword() throws Exception {
        when(dao.findByEmailOrUsername("admin")).thenReturn(acc("admin", "123", "Hoạt động", 1));
        submit("admin", "sai123");
        assertLoginRejected(ERR_WRONG);
        assertEquals("admin", m.attribute("login"));
    }

    @Test
    @DisplayName("TC_AUTH_05 Username không tồn tại -> báo lỗi")
    void unknownUser() throws Exception {
        submit("ghost", "123"); // dao trả null theo mặc định của mock
        assertLoginRejected(ERR_WRONG);
    }

    @ParameterizedTest(name = "TC_AUTH_06/07 login=[{0}] password=[{1}] -> báo thiếu thông tin")
    @CsvSource({ "'',123", "admin,''", "'   ',123" })
    void emptyInputs(String login, String password) throws Exception {
        submit(login, password);
        assertLoginRejected(ERR_EMPTY);
        verify(dao, never()).findByEmailOrUsername(any());
    }

    @Test
    @DisplayName("TC_AUTH_08 Tài khoản bị khóa + đúng mật khẩu -> báo bị khóa")
    void lockedAccountWithCorrectPassword() throws Exception {
        when(dao.findByEmailOrUsername("khach02")).thenReturn(acc("khach02", "123", "Bị khóa", 3));
        submit("khach02", "123");
        assertLoginRejected(ERR_LOCKED);
    }

    @Test
    @DisplayName("TC_AUTH_09 Tài khoản bị khóa + sai mật khẩu -> báo sai thông tin (kiểm tra mật khẩu trước)")
    void lockedAccountWithWrongPassword() throws Exception {
        when(dao.findByEmailOrUsername("khach02")).thenReturn(acc("khach02", "123", "Bị khóa", 3));
        submit("khach02", "sai");
        assertLoginRejected(ERR_WRONG);
    }

    @Test
    @DisplayName("TC_AUTH_12 Đăng nhập thành công phải đổi Session ID (chống Session Fixation)")
    void sessionIdChangedAfterLogin() throws Exception {
        when(dao.findByEmailOrUsername("khach01")).thenReturn(acc("khach01", "123", "Hoạt động", 3));
        submit("khach01", "123");
        verify(m.req).changeSessionId();
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_AUTH_13 Đăng xuất -> hủy session, về /home")
    void logoutInvalidatesSession() throws Exception {
        m.servletPath("/logout").loggedIn(3);
        servlet.doGet(m.req, m.resp);
        verify(m.session).invalidate();
        assertEquals(Mocks.CTX + "/home", m.redirectedTo());
    }

    @Test
    @DisplayName("TC_AUTH_14 Đã đăng nhập mà vào /login -> chuyển về /home")
    void loggedInUserVisitingLoginGoesHome() throws Exception {
        m.loggedIn(3);
        servlet.doGet(m.req, m.resp);
        assertEquals(Mocks.CTX + "/home", m.redirectedTo());
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_FLT_11 Đăng nhập mức 2: sau khi đăng nhập nhảy về URL đã lưu vết (kèm query)")
    void level2RedirectsToSavedUri() throws Exception {
        m.sessionAttrs.put(AuthUtil.SECURITY_URI, "/manager/loai-phong/edit?id=2");
        when(dao.findByEmailOrUsername("admin")).thenReturn(acc("admin", "123", "Hoạt động", 1));
        submit("admin", "123");
        assertEquals(Mocks.CTX + "/manager/loai-phong/edit?id=2", m.redirectedTo());
        // (thuộc TC_FLT_11) securityUri phải bị xóa sau khi dùng
        assertNull(m.sessionAttrs.get(AuthUtil.SECURITY_URI));
    }

    @ParameterizedTest(name = "TC_FLT_13 securityUri=[{0}] bị bỏ qua (chống Open Redirect)")
    @ValueSource(strings = { "//evil.com", "http://evil.com", "evil.com" })
    void openRedirectIsIgnored(String maliciousUri) throws Exception {
        m.sessionAttrs.put(AuthUtil.SECURITY_URI, maliciousUri);
        when(dao.findByEmailOrUsername("khach01")).thenReturn(acc("khach01", "123", "Hoạt động", 3));
        submit("khach01", "123");
        assertEquals(Mocks.CTX + "/home", m.redirectedTo());
    }
}
