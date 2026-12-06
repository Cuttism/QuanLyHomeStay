package com.homestay.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import com.homestay.ui.pages.LoginPage;

/** Selenium: đăng nhập, đăng xuất, đăng nhập mức 2 và phân quyền (Y4). */
class AuthUiTest extends UiTestBase {

    @Test
    @Tag("smoke")
    @DisplayName("TC_AUTH_01 Đăng nhập Admin -> vào trang quản lý loại phòng, badge ADMIN")
    void adminLogin() {
        LoginPage page = loginPage().open();
        page.loginAs("admin", "123");
        page.waitForUrlContaining("/manager/loai-phong");
        assertEquals("ADMIN", page.roleBadge());
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_AUTH_02 Đăng nhập Employee bằng email -> /home, badge STAFF")
    void staffLoginByEmail() {
        LoginPage page = loginPage().open();
        page.loginAs("nv01@homestay.com", "123");
        page.waitForUrlContaining("/home");
        assertEquals("STAFF", page.roleBadge());
    }

    @Test
    @DisplayName("TC_AUTH_03 Đăng nhập khách hàng -> /home, badge MEMBER")
    void memberLogin() {
        LoginPage page = loginPage().open();
        page.loginAs("khach01", "123");
        page.waitForUrlContaining("/home");
        assertEquals("MEMBER", page.roleBadge());
    }

    @Test
    @DisplayName("TC_AUTH_04 Sai mật khẩu -> báo lỗi đỏ, vẫn ở trang đăng nhập")
    void wrongPassword() {
        LoginPage page = loginPage().open();
        page.loginAs("admin", "sai123");
        assertEquals("Sai email/tên đăng nhập hoặc mật khẩu!", page.errorText());
        assertTrue(page.currentUrl().contains("/login"));
    }

    @Test
    @DisplayName("TC_AUTH_10 SQL Injection ở ô đăng nhập không đăng nhập được")
    void sqlInjection() {
        LoginPage page = loginPage().open();
        page.loginAs("' OR '1'='1' --", "x");
        assertEquals("Sai email/tên đăng nhập hoặc mật khẩu!", page.errorText());
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_AUTH_13 Đăng xuất -> về /home, hiện lại nút Đăng nhập")
    void logout() {
        loginAs("khach01", "123");
        driver.get(BASE_URL + "/logout");
        LoginPage page = loginPage();
        page.waitForUrlContaining("/home");
        assertTrue(page.isLoginButtonVisible());
        assertEquals("", page.roleBadge());
    }

    @Test
    @DisplayName("TC_AUTH_16 Sau đăng xuất, truy cập lại URL quản trị bị chặn")
    void adminUrlBlockedAfterLogout() {
        loginAs("admin", "123");
        driver.get(BASE_URL + "/logout");
        driver.get(BASE_URL + "/manager/loai-phong");
        LoginPage page = loginPage();
        page.waitForUrlContaining("/login");
        assertTrue(page.noticeText().contains("Vui lòng đăng nhập để tiếp tục truy cập!"));
    }

    @Test
    @DisplayName("TC_AUTH_15 Tham số message chứa HTML được thoát ký tự, không tạo thẻ mới")
    void messageParamIsEscaped() {
        String payload = URLEncoder.encode("<b id=\"probe\">x</b>", StandardCharsets.UTF_8);
        driver.get(BASE_URL + "/login?message=" + payload);
        assertTrue(driver.findElements(By.id("probe")).isEmpty(), "Thẻ HTML trong message không được render");
    }

    // ---------------- Phân quyền + Đăng nhập mức 2 ----------------

    @Test
    @Tag("smoke")
    @DisplayName("TC_FLT_03 Guest vào /manager/loai-phong -> bị chuyển về /login, lưu vết URL")
    void guestBlockedAndUriSaved() {
        driver.get(BASE_URL + "/manager/loai-phong");
        LoginPage page = loginPage();
        page.waitForUrlContaining("/login");
        assertTrue(page.noticeText().contains("Vui lòng đăng nhập để tiếp tục truy cập!"));
        assertEquals("/manager/loai-phong", page.savedUri());
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_FLT_11 Đăng nhập mức 2: bị chặn rồi đăng nhập Admin -> nhảy thẳng tới trang đã lưu vết")
    void level2AdminLandsOnSavedPage() {
        driver.get(BASE_URL + "/manager/loai-phong");
        LoginPage page = loginPage();
        page.waitForUrlContaining("/login");
        page.loginAs("admin", "123");
        page.waitForUrlContaining("/manager/loai-phong");
        assertEquals("ADMIN", page.roleBadge());
    }

    @Test
    @DisplayName("TC_FLT_04 Khách hàng vào /manager/loai-phong -> báo không đủ quyền")
    void memberDenied() {
        loginAs("khach01", "123");
        driver.get(BASE_URL + "/manager/loai-phong");
        LoginPage page = loginPage();
        page.waitForUrlContaining("/login");
        assertTrue(page.noticeText().contains("không đủ quyền"));
    }

    @Test
    @DisplayName("TC_FLT_12 Đăng nhập mức 2: tài khoản Employee vẫn bị chặn lại ở trang quản trị")
    void level2StaffStillBlocked() {
        loginAs("khach01", "123");
        driver.get(BASE_URL + "/manager/loai-phong");
        LoginPage page = loginPage();
        page.waitForUrlContaining("/login");
        page.loginAs("nv01", "123");
        // nv01 được chuyển tới URL đã lưu vết nhưng AuthFilter chặn lại -> quay về /login kèm cảnh báo
        assertTrue(page.noticeText().contains("không đủ quyền"));
    }
}
