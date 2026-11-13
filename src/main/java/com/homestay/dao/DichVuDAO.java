package com.homestay.dao;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import com.homestay.entity.DichVu;
import com.homestay.util.JdbcUtil;

public class DichVuDAO implements CrudDAO<DichVu, Integer> {

    @Override
    public int create(DichVu entity) {
        String sql = "{CALL sp_ThemDichVu(?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, entity.getTenDichVu(), entity.getDonGia());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(DichVu entity) {
        String sql = "{CALL sp_SuaDichVu(?, ?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, entity.getIdDichVu(), entity.getTenDichVu(), entity.getDonGia());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        String sql = "{CALL sp_XoaDichVu(?)}";
        try {
            return JdbcUtil.executeUpdate(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<DichVu> findAll() {
        List<DichVu> list = new ArrayList<>();
        String sql = "SELECT * FROM DichVu";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql);
            while (rs.next()) {
                list.add(new DichVu(rs.getInt("idDichVu"), rs.getString("tenDichVu"), rs.getDouble("donGia")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public DichVu findById(Integer id) {
        String sql = "SELECT * FROM DichVu WHERE idDichVu = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, id);
            if (rs.next()) {
                return new DichVu(rs.getInt("idDichVu"), rs.getString("tenDichVu"), rs.getDouble("donGia"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}