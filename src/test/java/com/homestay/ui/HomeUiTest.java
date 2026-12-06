package com.homestay.ui;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;

/** Selenium: trang chủ danh sách phòng và bộ lọc (dữ liệu mẫu HomestayDB.sql: 6 phòng). */
class HomeUiTest extends UiTestBase {
    private static final By ROOM_CARD = By.cssSelector(".pcx-card");

    @Test
    @Tag("smoke")
    @DisplayName("TC_HOME_01 Trang chủ hiển thị đủ 6 phòng khi chưa đăng nhập")
    void showsAllRooms() {
        driver.get(BASE_URL + "/home");
        assertEquals(6, driver.findElements(ROOM_CARD).size());
    }

    @Test
    @DisplayName("TC_HOME_06 Tìm theo từ khóa 'p2' -> 2 phòng (P201, P202)")
    void searchByKeyword() {
        driver.get(BASE_URL + "/home?keyword=p2");
        assertEquals(2, driver.findElements(ROOM_CARD).size());
    }

    @Test
    @DisplayName("TC_HOME_08 Từ khóa không khớp -> hiện thông báo không tìm thấy phòng")
    void noResult() {
        driver.get(BASE_URL + "/home?keyword=zzz");
        assertTrue(driver.getPageSource().contains("Không tìm thấy phòng phù hợp"));
        assertTrue(driver.findElements(ROOM_CARD).isEmpty());
    }
}
