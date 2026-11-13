package com.homestay.util;

import java.text.SimpleDateFormat;
import java.util.Date;
import jakarta.servlet.http.HttpServletRequest;

public class ParamUtil {
    public static String getString(HttpServletRequest req, String name, String defaultValue) {
        String value = req.getParameter(name);
        return (value != null && !value.trim().isEmpty()) ? value.trim() : defaultValue;
    }

    public static int getInt(HttpServletRequest req, String name, int defaultValue) {
        try {
            return Integer.parseInt(req.getParameter(name));
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static double getDouble(HttpServletRequest req, String name, double defaultValue) {
        try {
            return Double.parseDouble(req.getParameter(name));
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public static Date getDate(HttpServletRequest req, String name, String pattern) {
        try {
            String value = req.getParameter(name);
            if (value != null && !value.trim().isEmpty()) {
                return new SimpleDateFormat(pattern).parse(value);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}