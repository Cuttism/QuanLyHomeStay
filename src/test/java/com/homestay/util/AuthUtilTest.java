package com.homestay.util;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.homestay.support.Mocks;

class AuthUtilTest {

    @ParameterizedTest(name = "TC_FLT_14 vai trò {0}: isManager={1}, isStaff={2}")
    @CsvSource({ "1,true,true", "2,false,true", "3,false,false" })
    void roleChecks(int role, boolean manager, boolean staff) {
        Mocks m = new Mocks().loggedIn(role);
        assertEquals(manager, AuthUtil.isManager(m.req));
        assertEquals(staff, AuthUtil.isStaff(m.req));
    }

    @Test
    @DisplayName("TC_FLT_14 Tài khoản không có idVaiTro (null) không có quyền nào")
    void nullRoleHasNoPermission() {
        Mocks m = new Mocks().loggedIn(null);
        assertFalse(AuthUtil.isManager(m.req));
        assertFalse(AuthUtil.isStaff(m.req));
        assertTrue(AuthUtil.isAuthenticated(m.req));
    }
}
