package com.homestay.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

import com.homestay.ui.pages.LoaiPhongPage;

/** Selenium: CRUD loại phòng với tài khoản Admin (Y4). Dữ liệu tạo ra được dọn sau mỗi test. */
class LoaiPhongUiTest extends UiTestBase {
    private final List<String> createdNames = new ArrayList<>();
    private LoaiPhongPage page;

    @BeforeEach
    void loginAndOpen() {
        loginAs("admin", "123");
        page = new LoaiPhongPage(driver, BASE_URL).open();
    }

    @AfterEach
    void cleanUp() {
        for (String name : createdNames) {
            try {
                page.open();
                if (page.hasRow(name)) {
                    page.select(name).clickDelete(true);
                }
            } catch (RuntimeException ignored) {
                // dọn dẹp thất bại không làm hỏng kết quả test
            }
        }
    }

    private String newName() {
        String name = "Phòng Test " + System.currentTimeMillis();
        createdNames.add(name);
        return name;
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_LP_01 Trang quản lý hiển thị các loại phòng mẫu")
    void listShowsSeedData() {
        assertTrue(page.hasRow("Phòng đơn"));
        assertTrue(page.hasRow("Phòng đôi"));
        assertTrue(page.hasRow("Phòng gia đình"));
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_LP_04 Thêm loại phòng mới")
    void createNewType() {
        String name = newName();
        page.create(name, "650000", "3", "View hồ");
        assertEquals("Thêm loại phòng thành công!", page.successText());
        assertTrue(page.hasRow(name));
    }

    @Test
    @DisplayName("TC_LP_16 Cập nhật loại phòng")
    void updateType() {
        String name = newName();
        page.create(name, "650000", "3", "View hồ");
        page.select(name).fillForm(name, "700000", "4", "View núi").clickUpdate();
        assertEquals("Cập nhật loại phòng thành công!", page.successText());
    }

    @Test
    @DisplayName("TC_LP_19 Xóa loại phòng chưa có phòng tham chiếu")
    void deleteUnusedType() {
        String name = newName();
        page.create(name, "650000", "3", "");
        page.select(name).clickDelete(true);
        assertEquals("Xóa loại phòng thành công!", page.successText());
        assertFalse(page.hasRow(name));
    }

    @Test
    @DisplayName("TC_LP_20 Xóa loại phòng đang có phòng -> báo lỗi, dữ liệu giữ nguyên")
    void deleteTypeInUse() {
        page.select("Phòng đơn").clickDelete(true);
        assertEquals("Không thể xóa: vẫn còn phòng thuộc loại này!", page.errorText());
        assertTrue(page.open().hasRow("Phòng đơn"));
    }

    @Test
    @DisplayName("TC_LP_23 Hủy hộp thoại xác nhận -> không xóa")
    void cancelDelete() {
        String name = newName();
        page.create(name, "650000", "3", "");
        page.select(name).clickDelete(false);
        assertTrue(page.open().hasRow(name));
    }

    /** DEF-01: home.jsp trước đây in ${lp.moTa} không thoát ký tự -> Stored XSS. Test nằm nhóm regression. */
    @Test
    @Tag("regression")
    @DisplayName("TC_LP_25 Mô tả loại phòng chứa HTML không được render thành thẻ ở trang chủ")
    void homePageEscapesDescription() {
        String probe = "<i id=\"xss-probe\">x</i>";
        try {
            page.select("Phòng đơn").fillForm("Phòng đơn", "300000", "1", probe).clickUpdate();
            driver.get(BASE_URL + "/home");
            assertTrue(driver.findElements(By.id("xss-probe")).isEmpty(),
                    "home.jsp phải thoát ký tự HTML của mô tả loại phòng (c:out)");
        } finally {
            new LoaiPhongPage(driver, BASE_URL).open().select("Phòng đơn")
                    .fillForm("Phòng đơn", "300000", "1", "1 giường đơn").clickUpdate();
        }
    }
}
