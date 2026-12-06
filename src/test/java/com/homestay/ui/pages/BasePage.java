package com.homestay.ui.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/** Lớp cha của các Page Object: gom các thao tác chờ/gõ/bấm dùng chung. */
public abstract class BasePage {
    protected final WebDriver driver;
    protected final WebDriverWait wait;
    protected final String baseUrl;

    protected BasePage(WebDriver driver, String baseUrl) {
        this.driver = driver;
        this.baseUrl = baseUrl;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    protected WebElement visible(By by) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(by));
    }

    protected void type(By by, String text) {
        WebElement e = visible(by);
        e.clear();
        if (text != null && !text.isEmpty()) {
            e.sendKeys(text);
        }
    }

    protected void click(By by) {
        wait.until(ExpectedConditions.elementToBeClickable(by)).click();
    }

    protected String textOf(By by) {
        return visible(by).getText().trim();
    }

    protected boolean exists(By by) {
        return !driver.findElements(by).isEmpty();
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    /** Chờ URL hiện tại chứa đoạn path mong đợi (dùng sau khi submit/redirect) */
    public void waitForUrlContaining(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    /** Nhãn vai trò trên thanh điều hướng: ADMIN / STAFF / MEMBER ("" nếu chưa đăng nhập) */
    public String roleBadge() {
        By badge = By.cssSelector("nav .badge");
        return exists(badge) ? driver.findElement(badge).getText().trim() : "";
    }

    public boolean isLoginButtonVisible() {
        return exists(By.cssSelector("nav a[href$='/login']"));
    }
}
