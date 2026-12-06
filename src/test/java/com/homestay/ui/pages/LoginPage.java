package com.homestay.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object trang đăng nhập /login */
public class LoginPage extends BasePage {
    private static final By LOGIN = By.name("login");
    private static final By PASSWORD = By.name("password");
    private static final By SUBMIT = By.cssSelector("form[action$='/login'] button");
    private static final By ERROR = By.cssSelector(".alert-danger");
    private static final By NOTICE = By.cssSelector(".alert-warning");
    private static final By SAVED_URI = By.cssSelector(".alert-warning code");
    private static final By REGISTER_LINK = By.id("link-register");

    public LoginPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public LoginPage open() {
        driver.get(baseUrl + "/login");
        return this;
    }

    public void loginAs(String user, String password) {
        type(LOGIN, user);
        type(PASSWORD, password);
        click(SUBMIT);
    }

    public String errorText() {
        return textOf(ERROR);
    }

    public String noticeText() {
        return textOf(NOTICE);
    }

    public boolean hasNotice() {
        return exists(NOTICE);
    }

    /** Đường dẫn được lưu vết (securityUri) hiển thị trong khung cảnh báo */
    public String savedUri() {
        return textOf(SAVED_URI);
    }

    public void goToRegister() {
        click(REGISTER_LINK);
    }
}
