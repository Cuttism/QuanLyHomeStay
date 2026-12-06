package com.homestay.support;

import static org.mockito.Mockito.*;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import org.mockito.ArgumentCaptor;

import com.homestay.entity.TaiKhoan;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/** Bộ giả lập Request/Response/Session dùng chung cho các test controller và filter (không cần Tomcat). */
public final class Mocks {
    public static final String CTX = "/QuanLyHomestay_Nhom3";

    public final HttpServletRequest req = mock(HttpServletRequest.class);
    public final HttpServletResponse resp = mock(HttpServletResponse.class);
    public final HttpSession session = mock(HttpSession.class);
    public final RequestDispatcher dispatcher = mock(RequestDispatcher.class);
    /** Thuộc tính session giả lập (currentUser, securityUri, flash...) */
    public final Map<String, Object> sessionAttrs = new HashMap<>();

    public Mocks() {
        when(req.getContextPath()).thenReturn(CTX);
        when(req.getSession()).thenReturn(session);
        when(req.getSession(true)).thenReturn(session);
        when(req.getSession(false)).thenReturn(session);
        when(req.getRequestDispatcher(anyString())).thenReturn(dispatcher);

        doAnswer(i -> {
            sessionAttrs.put(i.getArgument(0), i.getArgument(1));
            return null;
        }).when(session).setAttribute(anyString(), any());
        when(session.getAttribute(anyString())).thenAnswer(i -> sessionAttrs.get(i.<String>getArgument(0)));
        doAnswer(i -> {
            sessionAttrs.remove(i.<String>getArgument(0));
            return null;
        }).when(session).removeAttribute(anyString());
        doAnswer(i -> {
            sessionAttrs.clear();
            return null;
        }).when(session).invalidate();
    }

    public Mocks param(String name, String value) {
        when(req.getParameter(name)).thenReturn(value);
        return this;
    }

    public Mocks servletPath(String path) {
        when(req.getServletPath()).thenReturn(path);
        return this;
    }

    public Mocks pathInfo(String pathInfo) {
        when(req.getPathInfo()).thenReturn(pathInfo);
        return this;
    }

    /** Đặt người dùng đã đăng nhập vào session với vai trò idVaiTro (1=Admin, 2=Employee, 3=User) */
    public Mocks loggedIn(Integer idVaiTro) {
        sessionAttrs.put("currentUser", TaiKhoan.builder().idTaiKhoan(1).username("tester").password("123")
                .email("tester@homestay.com").trangThai("Hoạt động").idVaiTro(idVaiTro).build());
        return this;
    }

    /** URL mà servlet/filter đã sendRedirect tới (kiểm tra gọi đúng 1 lần) */
    public String redirectedTo() throws IOException {
        ArgumentCaptor<String> c = ArgumentCaptor.forClass(String.class);
        verify(resp).sendRedirect(c.capture());
        return c.getValue();
    }

    /** Giá trị request.setAttribute(name, ...) mà servlet đã gán (kiểm tra gọi đúng 1 lần) */
    public Object attribute(String name) {
        ArgumentCaptor<Object> c = ArgumentCaptor.forClass(Object.class);
        verify(req).setAttribute(eq(name), c.capture());
        return c.getValue();
    }
}
