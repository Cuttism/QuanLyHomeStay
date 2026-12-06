package com.homestay.ui;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import com.homestay.ui.pages.LoginPage;
import com.homestay.ui.pages.RegisterPage;

/** Selenium: đăng ký tài khoản mới (Y4). Mỗi lần chạy dùng tên đăng nhập duy nhất theo thời gian. */
class RegisterUiTest extends UiTestBase {

    private RegisterPage registerPage() {
        return new RegisterPage(driver, BASE_URL).open();
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_REG_01 Đăng ký hợp lệ rồi đăng nhập bằng tài khoản vừa tạo")
    void registerThenLogin() {
        String suffix = String.valueOf(System.currentTimeMillis());
        String username = "sv" + suffix;
        RegisterPage page = registerPage();
        page.register(username, username + "@gmail.com", "123456", "123456", "Sinh Viên Test");

        LoginPage login = loginPage();
        login.waitForUrlContaining("/login");
        assertTrue(login.noticeText().contains("Đăng ký thành công"));

        login.loginAs(username, "123456");
        login.waitForUrlContaining("/home");
        assertEquals("MEMBER", login.roleBadge());
    }

    @Test
    @DisplayName("TC_REG_02 Đăng ký với tên đăng nhập đã tồn tại")
    void duplicateUsername() {
        RegisterPage page = registerPage();
        page.register("admin", "moi" + System.currentTimeMillis() + "@gmail.com", "123456", "123456", "Test");
        assertEquals("Tên đăng nhập đã tồn tại!", page.errorText());
    }

    @Test
    @DisplayName("TC_REG_04 Mật khẩu xác nhận không khớp")
    void passwordMismatch() {
        RegisterPage page = registerPage();
        page.register("svmismatch", "mismatch@gmail.com", "123456", "654321", "Test");
        assertEquals("Mật khẩu xác nhận không khớp!", page.errorText());
    }
}
