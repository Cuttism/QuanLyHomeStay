package com.homestay.servlet;

import java.io.IOException;
import com.homestay.dao.LoaiPhongDAO;
import com.homestay.dao.PhongDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet({"/home", "/index"})
public class HomeServlet extends HttpServlet {
    private PhongDAO phongDAO = new PhongDAO();
    private LoaiPhongDAO loaiPhongDAO = new LoaiPhongDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("listPhong", phongDAO.findAll());
        req.setAttribute("listLoaiPhong", loaiPhongDAO.findAll());
        req.getRequestDispatcher("/views/home.jsp").forward(req, resp);
    }
}