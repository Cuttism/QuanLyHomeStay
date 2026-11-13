package com.homestay.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class JdbcUtil {
    static String driver = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
    static String dburl = "jdbc:sqlserver://localhost:1433;database=HomestayDB;encrypt=false;trustServerCertificate=true";
    static String username = "sa";
    static String password = "748423";

    // nạp driver
    static {
        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    /** Mở kết nối */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dburl, username, password);
    }

    /**
     * Tạo PreparedStatement làm việc với SQL hoặc PROC
     * @throws SQLException
     */
    public static PreparedStatement createPreStmt(String sql, Object... values) throws SQLException {
        Connection connection = getConnection();
        PreparedStatement stmt = null;
        if (sql.trim().startsWith("{")) {
            stmt = connection.prepareCall(sql);
        } else {
            stmt = connection.prepareStatement(sql);
        }
        for (int i = 0; i < values.length; i++) {
            if (values[i] == null) {
                stmt.setNull(i + 1, Types.NULL);
            } else {
                stmt.setObject(i + 1, values[i]);
            }
        }
        return stmt;
    }

    /** Thao tác dữ liệu */
    public static int executeUpdate(String sql, Object... values) throws SQLException {
        PreparedStatement stmt = JdbcUtil.createPreStmt(sql, values);
        return stmt.executeUpdate();
    }

    /** Truy vấn dữ liệu */
    public static ResultSet executeQuery(String sql, Object... values) throws SQLException {
        PreparedStatement stmt = JdbcUtil.createPreStmt(sql, values);
        return stmt.executeQuery();
    }
    
 // Hàm main kiểm tra nhanh kết nối SQL Server và dữ liệu mẫu
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("✅ KẾT NỐI SQL SERVER (HomestayDB) THÀNH CÔNG!");
                
                // Test đọc thử danh sách Loại Phòng từ Database
                ResultSet rs = executeQuery("SELECT idLoaiPhong, tenLoai, gia FROM LoaiPhong");
                System.out.println("--- Danh sách loại phòng hiện có ---");
                while (rs.next()) {
                    System.out.println("ID: " + rs.getInt("idLoaiPhong") 
                            + " | Tên: " + rs.getString("tenLoai") 
                            + " | Giá: " + String.format("%,.0f", rs.getDouble("gia")) + " VNĐ");
                }
            }
        } catch (Exception e) {
            System.err.println("❌ LỖI KẾT NỐI CSDL: " + e.getMessage());
            e.printStackTrace();
        }
    }
}