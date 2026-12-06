package com.homestay.ui.pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

/** Page Object trang quản lý loại phòng /manager/loai-phong (CRUD) */
public class LoaiPhongPage extends BasePage {
    private static final By TEN = By.name("tenLoai");
    private static final By GIA = By.name("gia");
    private static final By SUC_CHUA = By.name("sucChua");
    private static final By MO_TA = By.name("moTa");
    private static final By BTN_CREATE = By.cssSelector("button[formaction$='/create']");
    private static final By BTN_UPDATE = By.cssSelector("button[formaction$='/update']");
    private static final By BTN_DELETE = By.cssSelector("button[formaction$='/delete']");
    private static final By SUCCESS = By.cssSelector(".alert-success");
    private static final By ERROR = By.cssSelector(".alert-danger");

    public LoaiPhongPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public LoaiPhongPage open() {
        driver.get(baseUrl + "/manager/loai-phong");
        return this;
    }

    private By row(String tenLoai) {
        return By.xpath("//table[contains(@class,'pcx-table')]//tr[td[2][normalize-space()='" + tenLoai + "']]");
    }

    public boolean hasRow(String tenLoai) {
        return exists(row(tenLoai));
    }

    /** Điền form (chưa bấm nút) */
    public LoaiPhongPage fillForm(String ten, String gia, String sucChua, String moTa) {
        type(TEN, ten);
        type(GIA, gia);
        type(SUC_CHUA, sucChua);
        type(MO_TA, moTa);
        return this;
    }

    public void create(String ten, String gia, String sucChua, String moTa) {
        fillForm(ten, gia, sucChua, moTa);
        click(BTN_CREATE);
    }

    /** Bấm nút "Chọn" ở dòng có tên loại phòng để đổ dữ liệu lên form */
    public LoaiPhongPage select(String tenLoai) {
        driver.findElement(row(tenLoai)).findElement(By.cssSelector("a[href*='/edit']")).click();
        visible(BTN_UPDATE);
        return this;
    }

    public void clickUpdate() {
        click(BTN_UPDATE);
    }

    /** Bấm Xóa rồi chấp nhận (true) hoặc hủy (false) hộp thoại xác nhận của trình duyệt */
    public void clickDelete(boolean acceptConfirm) {
        click(BTN_DELETE);
        Alert alert = wait.until(ExpectedConditions.alertIsPresent());
        if (acceptConfirm) {
            alert.accept();
        } else {
            alert.dismiss();
        }
    }

    public String successText() {
        return textOf(SUCCESS);
    }

    public String errorText() {
        return textOf(ERROR);
    }
}
