package com.homestay.dao;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import com.homestay.entity.DatPhong;
import com.homestay.util.JdbcUtil;

public class DatPhongDAO implements CrudDAO<DatPhong, Integer> {

    @Override
    public int create(DatPhong entity) {
        String sql = "INSERT INTO DatPhong(ngayCheckin, ngayCheckout, hinhThuc, trangThai, giaPhong, idKhachHang, idPhong, idNhanVien) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            return JdbcUtil.executeUpdate(sql,
                    entity.getNgayCheckin(),
                    entity.getNgayCheckout(),
                    entity.getHinhThuc(),
                    entity.getTrangThai(),
                    entity.getGiaPhong(),
                    entity.getIdKhachHang(),
                    entity.getIdPhong(),
                    entity.getIdNhanVien());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(DatPhong entity) {
        String sql = "UPDATE DatPhong SET ngayCheckin = ?, ngayCheckout = ?, hinhThuc = ?, trangThai = ?, giaPhong = ?, idKhachHang = ?, idPhong = ?, idNhanVien = ? WHERE idDatPhong = ?";
        try {
            return JdbcUtil.executeUpdate(sql,
                    entity.getNgayCheckin(),
                    entity.getNgayCheckout(),
                    entity.getHinhThuc(),
                    entity.getTrangThai(),
                    entity.getGiaPhong(),
                    entity.getIdKhachHang(),
                    entity.getIdPhong(),
                    entity.getIdNhanVien(),
                    entity.getIdDatPhong());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        String sql = "DELETE FROM DatPhong WHERE idDatPhong = ?";
        try {
            return JdbcUtil.executeUpdate(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<DatPhong> findAll() {
        List<DatPhong> list = new ArrayList<>();
        String sql = "SELECT * FROM DatPhong ORDER BY ngayDat DESC";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql);
            while (rs.next()) {
                Integer idNV = rs.getObject("idNhanVien") != null ? rs.getInt("idNhanVien") : null;
                DatPhong dp = new DatPhong(
                        rs.getInt("idDatPhong"),
                        rs.getTimestamp("ngayDat"),
                        rs.getDate("ngayCheckin"),
                        rs.getDate("ngayCheckout"),
                        rs.getString("hinhThuc"),
                        rs.getString("trangThai"),
                        rs.getDouble("giaPhong"),
                        rs.getInt("idKhachHang"),
                        rs.getInt("idPhong"),
                        idNV);
                list.add(dp);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public DatPhong findById(Integer id) {
        DatPhong dp = null;
        String sql = "SELECT * FROM DatPhong WHERE idDatPhong = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, id);
            if (rs.next()) {
                Integer idNV = rs.getObject("idNhanVien") != null ? rs.getInt("idNhanVien") : null;
                dp = new DatPhong(
                        rs.getInt("idDatPhong"),
                        rs.getTimestamp("ngayDat"),
                        rs.getDate("ngayCheckin"),
                        rs.getDate("ngayCheckout"),
                        rs.getString("hinhThuc"),
                        rs.getString("trangThai"),
                        rs.getDouble("giaPhong"),
                        rs.getInt("idKhachHang"),
                        rs.getInt("idPhong"),
                        idNV);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return dp;
    }

    // Gọi sp_CheckIn
    public int checkIn(Integer idDatPhong, Integer idNhanVien) {
        String sql = "{CALL sp_CheckIn(?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, idDatPhong, idNhanVien);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Gọi sp_CheckOut
    public int checkOut(Integer idDatPhong, Integer idNhanVien) {
        String sql = "{CALL sp_CheckOut(?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, idDatPhong, idNhanVien);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    // Gọi sp_HuyDatPhong
    public int cancelBooking(Integer idDatPhong) {
        String sql = "{CALL sp_HuyDatPhong(?)}";
        try {
            return JdbcUtil.executeUpdate(sql, idDatPhong);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }
}