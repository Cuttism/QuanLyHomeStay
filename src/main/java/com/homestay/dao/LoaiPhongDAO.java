package com.homestay.dao;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import com.homestay.entity.LoaiPhong;
import com.homestay.util.JdbcUtil;

public class LoaiPhongDAO implements CrudDAO<LoaiPhong, Integer> {

    @Override
    public int create(LoaiPhong entity) {
        String sql = "{CALL sp_ThemLoaiPhong(?, ?, ?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, 
                    entity.getTenLoai(), 
                    entity.getGia(), 
                    entity.getSucChua(), 
                    entity.getMoTa());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(LoaiPhong entity) {
        String sql = "{CALL sp_SuaLoaiPhong(?, ?, ?, ?, ?)}";
        try {
            return JdbcUtil.executeUpdate(sql, 
                    entity.getIdLoaiPhong(),
                    entity.getTenLoai(), 
                    entity.getGia(), 
                    entity.getSucChua(), 
                    entity.getMoTa());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        String sql = "{CALL sp_XoaLoaiPhong(?)}";
        try {
            return JdbcUtil.executeUpdate(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<LoaiPhong> findAll() {
        List<LoaiPhong> list = new ArrayList<>();
        String sql = "SELECT * FROM LoaiPhong";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql);
            while (rs.next()) {
                LoaiPhong lp = new LoaiPhong(
                        rs.getInt("idLoaiPhong"),
                        rs.getString("tenLoai"),
                        rs.getDouble("gia"),
                        rs.getInt("sucChua"),
                        rs.getString("moTa"));
                list.add(lp);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public LoaiPhong findById(Integer id) {
        LoaiPhong lp = null;
        String sql = "SELECT * FROM LoaiPhong WHERE idLoaiPhong = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, id);
            if (rs.next()) {
                lp = new LoaiPhong(
                        rs.getInt("idLoaiPhong"),
                        rs.getString("tenLoai"),
                        rs.getDouble("gia"),
                        rs.getInt("sucChua"),
                        rs.getString("moTa"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return lp;
    }
}