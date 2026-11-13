package com.homestay.dao;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import com.homestay.entity.HoaDon;
import com.homestay.util.JdbcUtil;

public class HoaDonDAO implements CrudDAO<HoaDon, Integer> {

    @Override
    public int create(HoaDon entity) {
        String sql = "INSERT INTO HoaDon(tongTien, trangThai, idDatPhong) VALUES (?, ?, ?)";
        try {
            return JdbcUtil.executeUpdate(sql, 
                    entity.getTongTien(), 
                    entity.getTrangThai(), 
                    entity.getIdDatPhong());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(HoaDon entity) {
        String sql = "UPDATE HoaDon SET tongTien = ?, trangThai = ?, idDatPhong = ? WHERE idHoaDon = ?";
        try {
            return JdbcUtil.executeUpdate(sql, 
                    entity.getTongTien(), 
                    entity.getTrangThai(), 
                    entity.getIdDatPhong(), 
                    entity.getIdHoaDon());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        String sql = "DELETE FROM HoaDon WHERE idHoaDon = ?";
        try {
            return JdbcUtil.executeUpdate(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<HoaDon> findAll() {
        List<HoaDon> list = new ArrayList<>();
        String sql = "SELECT * FROM HoaDon ORDER BY ngayLap DESC";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql);
            while (rs.next()) {
                HoaDon hd = new HoaDon(
                        rs.getInt("idHoaDon"),
                        rs.getTimestamp("ngayLap"),
                        rs.getDouble("tongTien"),
                        rs.getString("trangThai"),
                        rs.getInt("idDatPhong"));
                list.add(hd);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public HoaDon findById(Integer id) {
        HoaDon hd = null;
        String sql = "SELECT * FROM HoaDon WHERE idHoaDon = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, id);
            if (rs.next()) {
                hd = new HoaDon(
                        rs.getInt("idHoaDon"),
                        rs.getTimestamp("ngayLap"),
                        rs.getDouble("tongTien"),
                        rs.getString("trangThai"),
                        rs.getInt("idDatPhong"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return hd;
    }

    // Tự động tính tiền phòng + dịch vụ và lập hóa đơn bằng sp_LapHoaDon
    public HoaDon createOrUpdateInvoiceByDatPhong(Integer idDatPhong) {
        String sql = "{CALL sp_LapHoaDon(?)}";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, idDatPhong);
            if (rs.next()) {
                return new HoaDon(
                        rs.getInt("idHoaDon"),
                        rs.getTimestamp("ngayLap"),
                        rs.getDouble("tongTien"),
                        rs.getString("trangThai"),
                        rs.getInt("idDatPhong"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}