package com.homestay.dao;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import com.homestay.entity.ChiTietDichVu;
import com.homestay.util.JdbcUtil;

public class ChiTietDichVuDAO implements CrudDAO<ChiTietDichVu, Integer> {

    @Override
    public int create(ChiTietDichVu entity) {
        String sql = "{CALL sp_ThemYeuCauDichVu(?, ?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, 
                    entity.getIdDatPhong(), 
                    entity.getIdDichVu(), 
                    entity.getSoLuong());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(ChiTietDichVu entity) {
        String sql = "UPDATE ChiTietDichVu SET soLuong = ?, donGia = ?, trangThai = ?, idDatPhong = ?, idDichVu = ? WHERE idChiTietDV = ?";
        try {
            return JdbcUtil.executeUpdate(sql, 
                    entity.getSoLuong(), 
                    entity.getDonGia(), 
                    entity.getTrangThai(), 
                    entity.getIdDatPhong(), 
                    entity.getIdDichVu(), 
                    entity.getIdChiTietDV());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        String sql = "DELETE FROM ChiTietDichVu WHERE idChiTietDV = ?";
        try {
            return JdbcUtil.executeUpdate(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<ChiTietDichVu> findAll() {
        List<ChiTietDichVu> list = new ArrayList<>();
        String sql = "SELECT * FROM ChiTietDichVu";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql);
            while (rs.next()) {
                ChiTietDichVu ct = new ChiTietDichVu(
                        rs.getInt("idChiTietDV"),
                        rs.getInt("soLuong"),
                        rs.getDouble("donGia"),
                        rs.getDouble("thanhTien"),
                        rs.getString("trangThai"),
                        rs.getInt("idDatPhong"),
                        rs.getInt("idDichVu"));
                list.add(ct);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public ChiTietDichVu findById(Integer id) {
        ChiTietDichVu ct = null;
        String sql = "SELECT * FROM ChiTietDichVu WHERE idChiTietDV = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, id);
            if (rs.next()) {
                ct = new ChiTietDichVu(
                        rs.getInt("idChiTietDV"),
                        rs.getInt("soLuong"),
                        rs.getDouble("donGia"),
                        rs.getDouble("thanhTien"),
                        rs.getString("trangThai"),
                        rs.getInt("idDatPhong"),
                        rs.getInt("idDichVu"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ct;
    }

    // Lấy danh sách dịch vụ của 1 đơn đặt phòng
    public List<ChiTietDichVu> findByDatPhongId(Integer idDatPhong) {
        List<ChiTietDichVu> list = new ArrayList<>();
        String sql = "SELECT * FROM ChiTietDichVu WHERE idDatPhong = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, idDatPhong);
            while (rs.next()) {
                ChiTietDichVu ct = new ChiTietDichVu(
                        rs.getInt("idChiTietDV"),
                        rs.getInt("soLuong"),
                        rs.getDouble("donGia"),
                        rs.getDouble("thanhTien"),
                        rs.getString("trangThai"),
                        rs.getInt("idDatPhong"),
                        rs.getInt("idDichVu"));
                list.add(ct);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
}