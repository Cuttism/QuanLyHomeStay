package com.homestay.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import com.homestay.dao.TaiKhoanDAO;
import com.homestay.util.AuthUtil;
import com.homestay.util.ParamUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Đăng ký tài khoản khách hàng (vai trò User) - dùng sp_DangKy qua TaiKhoanDAO.registerCustomer().
 *  GET  /register : hiển thị form
 *  POST /register : kiểm tra dữ liệu -> kiểm tra trùng -> đăng ký -> chuyển về /login
 */
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
    private static final String VIEW = "/WEB-INF/views/auth/register.jsp";
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{4,50}$");
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^0\\d{9}$");
    private static final Pattern CCCD = Pattern.compile("^\\d{12}$");

    private final TaiKhoanDAO dao;

    public RegisterServlet() {
        this(new TaiKhoanDAO());
    }

    /** Dùng cho unit test: truyền DAO giả (mock) vào */
    RegisterServlet(TaiKhoanDAO dao) {
        this.dao = dao;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (AuthUtil.isAuthenticated(req)) {
            resp.sendRedirect(req.getContextPath() + "/home");
            return;
        }
        req.getRequestDispatcher(VIEW).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String username = ParamUtil.getString(req, "username", "");
        String email = ParamUtil.getString(req, "email", "");
        String password = ParamUtil.getString(req, "password", "");
        String confirm = ParamUtil.getString(req, "confirmPassword", "");
        String hoTen = ParamUtil.getString(req, "hoTen", "");
        String sdt = ParamUtil.getString(req, "sdt", "");
        String cccd = ParamUtil.getString(req, "cccd", "");
        String diaChi = ParamUtil.getString(req, "diaChi", "");

        String error = validate(username, email, password, confirm, hoTen, sdt, cccd, diaChi);
        if (error == null && dao.findByUsername(username) != null) {
            error = "Tên đăng nhập đã tồn tại!";
        }
        if (error == null && dao.findByEmail(email) != null) {
            error = "Email đã được sử dụng!";
        }
        if (error == null) {
            dao.registerCustomer(username, password, email, hoTen,
                    sdt.isEmpty() ? null : sdt, cccd.isEmpty() ? null : cccd, diaChi.isEmpty() ? null : diaChi);
            // DAO nuốt exception nên kiểm tra lại bằng cách tìm tài khoản vừa tạo
            if (dao.findByUsername(username) == null) {
                error = "Đăng ký thất bại, vui lòng thử lại!";
            }
        }

        if (error != null) {
            req.setAttribute("error", error);
            req.setAttribute("username", username);
            req.setAttribute("email", email);
            req.setAttribute("hoTen", hoTen);
            req.setAttribute("sdt", sdt);
            req.setAttribute("cccd", cccd);
            req.setAttribute("diaChi", diaChi);
            req.getRequestDispatcher(VIEW).forward(req, resp);
            return;
        }
        String msg = URLEncoder.encode("Đăng ký thành công! Vui lòng đăng nhập.", StandardCharsets.UTF_8);
        resp.sendRedirect(req.getContextPath() + "/login?message=" + msg);
    }

    private String validate(String username, String email, String password, String confirm, String hoTen,
            String sdt, String cccd, String diaChi) {
        if (!USERNAME.matcher(username).matches()) return "Tên đăng nhập gồm 4-50 ký tự chữ, số hoặc gạch dưới!";
        if (email.length() > 100 || !EMAIL.matcher(email).matches()) return "Email không hợp lệ!";
        if (password.length() < 6 || password.length() > 100) return "Mật khẩu phải từ 6 đến 100 ký tự!";
        if (!password.equals(confirm)) return "Mật khẩu xác nhận không khớp!";
        if (hoTen.isEmpty()) return "Họ tên không được để trống!";
        if (hoTen.length() > 100) return "Họ tên tối đa 100 ký tự!";
        if (!sdt.isEmpty() && !PHONE.matcher(sdt).matches()) return "Số điện thoại không hợp lệ!";
        if (!cccd.isEmpty() && !CCCD.matcher(cccd).matches()) return "CCCD phải gồm 12 chữ số!";
        if (diaChi.length() > 200) return "Địa chỉ tối đa 200 ký tự!";
        return null;
    }
}
