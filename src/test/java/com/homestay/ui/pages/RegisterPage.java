package com.homestay.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object trang đăng ký /register */
public class RegisterPage extends BasePage {
    private static final By SUBMIT = By.cssSelector("form[action$='/register'] button");
    private static final By ERROR = By.cssSelector(".alert-danger");

    public RegisterPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public RegisterPage open() {
        driver.get(baseUrl + "/register");
        return this;
    }

    public void register(String username, String email, String password, String confirm, String hoTen) {
        type(By.name("username"), username);
        type(By.name("email"), email);
        type(By.name("password"), password);
        type(By.name("confirmPassword"), confirm);
        type(By.name("hoTen"), hoTen);
        click(SUBMIT);
    }

    public String errorText() {
        return textOf(ERROR);
    }
}
