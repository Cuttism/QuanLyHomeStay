package com.homestay.dao;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import com.homestay.entity.DanhGia;
import com.homestay.util.JdbcUtil;

public class DanhGiaDAO implements CrudDAO<DanhGia, Integer> {

    @Override
    public int create(DanhGia entity) {
        String sql = "{CALL sp_GuiDanhGia(?, ?, ?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, 
                    entity.getIdDatPhong(), 
                    entity.getSoSaoPhong(), 
                    entity.getSoSaoDichVu(), 
                    entity.getNoiDung());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(DanhGia entity) {
        String sql = "UPDATE DanhGia SET soSaoPhong = ?, soSaoDichVu = ?, noiDung = ? WHERE idDanhGia = ?";
        try {
            return JdbcUtil.executeUpdate(sql, entity.getSoSaoPhong(), entity.getSoSaoDichVu(), entity.getNoiDung(), entity.getIdDanhGia());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        String sql = "DELETE FROM DanhGia WHERE idDanhGia = ?";
        try {
            return JdbcUtil.executeUpdate(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<DanhGia> findAll() {
        List<DanhGia> list = new ArrayList<>();
        String sql = "SELECT * FROM DanhGia ORDER BY ngayDanhGia DESC";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql);
            while (rs.next()) {
                list.add(new DanhGia(rs.getInt("idDanhGia"), rs.getInt("soSaoPhong"), rs.getInt("soSaoDichVu"), rs.getString("noiDung"), rs.getTimestamp("ngayDanhGia"), rs.getInt("idDatPhong")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public DanhGia findById(Integer id) {
        String sql = "SELECT * FROM DanhGia WHERE idDanhGia = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, id);
            if (rs.next()) {
                return new DanhGia(rs.getInt("idDanhGia"), rs.getInt("soSaoPhong"), rs.getInt("soSaoDichVu"), rs.getString("noiDung"), rs.getTimestamp("ngayDanhGia"), rs.getInt("idDatPhong"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}