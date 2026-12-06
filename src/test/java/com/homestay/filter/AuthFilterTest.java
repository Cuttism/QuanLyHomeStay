package com.homestay.filter;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import com.homestay.support.Mocks;
import com.homestay.util.AuthUtil;

import jakarta.servlet.FilterChain;

/** Test AuthFilter - bảng quyết định Vai trò x Vùng URL (Y2 phân quyền). */
class AuthFilterTest {
    private final AuthFilter filter = new AuthFilter();
    private final FilterChain chain = mock(FilterChain.class);

    private Mocks request(String servletPath, String requestUri, String query, Integer role) {
        Mocks m = new Mocks().servletPath(servletPath);
        when(m.req.getRequestURI()).thenReturn(Mocks.CTX + requestUri);
        when(m.req.getQueryString()).thenReturn(query);
        if (role != null) {
            m.loggedIn(role);
        }
        return m;
    }

    @ParameterizedTest(name = "TC_FLT_01 Guest vào {0} -> redirect /login + lưu vết")
    @CsvSource({ "/manager/loai-phong", "/staff/phong", "/account/doi-mat-khau" })
    void guestIsRedirectedAndUriSaved(String path) throws Exception {
        Mocks m = request(path, path, null, null);
        filter.doFilter(m.req, m.resp, chain);
        assertTrue(m.redirectedTo().startsWith(Mocks.CTX + "/login?message="));
        assertEquals(path, m.sessionAttrs.get(AuthUtil.SECURITY_URI));
        verify(chain, never()).doFilter(any(), any());
    }

    @Test
    @DisplayName("TC_FLT_02 Guest: securityUri giữ nguyên cả query string")
    void guestUriKeepsQueryString() throws Exception {
        Mocks m = request("/manager/loai-phong", "/manager/loai-phong/edit", "id=2", null);
        filter.doFilter(m.req, m.resp, chain);
        assertEquals("/manager/loai-phong/edit?id=2", m.sessionAttrs.get(AuthUtil.SECURITY_URI));
    }

    @ParameterizedTest(name = "TC_FLT_04..10 vai trò {0} vào {1} -> cho phép = {2}")
    @CsvSource({
            "3,/manager/loai-phong,false", "2,/manager/loai-phong,false", "1,/manager/loai-phong,true",
            "3,/staff/phong,false", "2,/staff/phong,true", "1,/staff/phong,true",
            "3,/account/doi-mat-khau,true", "2,/account/doi-mat-khau,true", "1,/account/doi-mat-khau,true" })
    void roleMatrix(int role, String path, boolean allowed) throws Exception {
        Mocks m = request(path, path, null, role);
        filter.doFilter(m.req, m.resp, chain);
        if (allowed) {
            verify(chain).doFilter(m.req, m.resp);
            verify(m.resp, never()).sendRedirect(anyString());
        } else {
            verify(chain, never()).doFilter(any(), any());
            String url = m.redirectedTo();
            assertTrue(url.startsWith(Mocks.CTX + "/login?message="));
            assertTrue(URLDecoder.decode(url, StandardCharsets.UTF_8).contains("không đủ quyền"));
            assertEquals(path, m.sessionAttrs.get(AuthUtil.SECURITY_URI));
        }
    }
}
