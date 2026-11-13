package com.homestay.dao;

import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import com.homestay.entity.VaiTro;
import com.homestay.util.JdbcUtil;

public class VaiTroDAO implements CrudDAO<VaiTro, Integer> {

    @Override
    public int create(VaiTro entity) {
        String sql = "INSERT INTO VaiTro(tenVaiTro, moTa) VALUES (?, ?)";
        try {
            return JdbcUtil.executeUpdate(sql, entity.getTenVaiTro(), entity.getMoTa());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int update(VaiTro entity) {
        String sql = "UPDATE VaiTro SET tenVaiTro = ?, moTa = ? WHERE idVaiTro = ?";
        try {
            return JdbcUtil.executeUpdate(sql, entity.getTenVaiTro(), entity.getMoTa(), entity.getIdVaiTro());
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public int delete(Integer id) {
        String sql = "DELETE FROM VaiTro WHERE idVaiTro = ?";
        try {
            return JdbcUtil.executeUpdate(sql, id);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<VaiTro> findAll() {
        List<VaiTro> list = new ArrayList<>();
        String sql = "SELECT * FROM VaiTro";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql);
            while (rs.next()) {
                list.add(new VaiTro(rs.getInt("idVaiTro"), rs.getString("tenVaiTro"), rs.getString("moTa")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public VaiTro findById(Integer id) {
        String sql = "SELECT * FROM VaiTro WHERE idVaiTro = ?";
        try {
            ResultSet rs = JdbcUtil.executeQuery(sql, id);
            if (rs.next()) {
                return new VaiTro(rs.getInt("idVaiTro"), rs.getString("tenVaiTro"), rs.getString("moTa"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}