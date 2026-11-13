package com.homestay.util;

import com.homestay.entity.TaiKhoan;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class AuthUtil {
    public static final String USER_SESSION = "currentUser";

    public static void setUser(HttpServletRequest req, TaiKhoan user) {
        req.getSession().setAttribute(USER_SESSION, user);
    }

    public static TaiKhoan getUser(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return (session != null) ? (TaiKhoan) session.getAttribute(USER_SESSION) : null;
    }

    public static void clear(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    public static boolean isLogin(HttpServletRequest req) {
        return getUser(req) != null;
    }

    public static boolean isAdmin(HttpServletRequest req) {
        TaiKhoan user = getUser(req);
        return user != null && user.getIdVaiTro() == 1;
    }
}