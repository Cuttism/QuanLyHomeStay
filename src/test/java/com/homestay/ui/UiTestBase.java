package com.homestay.ui;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import com.homestay.ui.pages.LoginPage;
import com.homestay.ui.support.ExtentExtension;

/**
 * Lớp cha cho các test Selenium. Cần ứng dụng đang chạy tại base.url (mặc định: Tomcat local).
 *  mvn test -Pui                      : chạy toàn bộ test giao diện
 *  mvn test -Psmoke                   : chỉ chạy nhóm smoke
 *  mvn test -Pui -Dheadless=true      : chạy Chrome ẩn (dùng trên CI)
 *  mvn test -Pui -Dbase.url=http://localhost:8080 : đổi địa chỉ ứng dụng
 */
@Tag("ui")
@ExtendWith(ExtentExtension.class)
public abstract class UiTestBase {
    protected static final String BASE_URL = System.getProperty("base.url", "http://localhost:8080/QuanLyHomestay_Nhom3");

    protected WebDriver driver;

    @BeforeEach
    void startBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1366,900", "--no-sandbox", "--disable-dev-shm-usage");
        if (Boolean.parseBoolean(System.getProperty("headless", "false"))) {
            options.addArguments("--headless=new");
        }
        driver = new ChromeDriver(options); // Selenium Manager tự tải ChromeDriver phù hợp
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
    }

    @AfterEach
    void stopBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected LoginPage loginPage() {
        return new LoginPage(driver, BASE_URL);
    }

    /** Đăng nhập nhanh bằng tài khoản mẫu và chờ đăng nhập xong */
    protected void loginAs(String username, String password) {
        LoginPage page = loginPage().open();
        page.loginAs(username, password);
        page.waitForUrlContaining(username.equals("admin") ? "/manager/loai-phong" : "/home");
    }
}
