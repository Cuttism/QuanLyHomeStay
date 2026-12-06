package com.homestay.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import javax.sql.rowset.CachedRowSet;
import javax.sql.rowset.RowSetProvider;

public class JdbcUtil {
    static String driver = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
    // Cấu hình kết nối: ưu tiên biến môi trường (CI/CD), nếu không có thì dùng giá trị mặc định (máy local)
    static String dburl = env("DB_URL", "jdbc:sqlserver://localhost:1433;database=HomestayDB;encrypt=false;trustServerCertificate=true");
    static String username = env("DB_USER", "sa");
    static String password = env("DB_PASSWORD", "748423");

    private static String env(String key, String defaultValue) {
        String v = System.getenv(key);
        return (v == null || v.isBlank()) ? defaultValue : v;
    }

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
     * Tạo PreparedStatement làm việc với SQL hoặc PROC.
     * LƯU Ý: người gọi phải tự đóng Statement và Connection.
     */
    public static PreparedStatement createPreStmt(Connection connection, String sql, Object... values)
            throws SQLException {
        PreparedStatement stmt;
        if (sql.trim().startsWith("{")) {
            stmt = connection.prepareCall(sql);
        } else {
            stmt = connection.prepareStatement(sql);
        }
        for (int i = 0; i < values.length; i++) {
            if (values[i] == null) {
                stmt.setNull(i + 1, Types.NULL);
            } else if (values[i] instanceof java.util.Date d && !(values[i] instanceof java.sql.Date)
                    && !(values[i] instanceof java.sql.Timestamp)) {
                stmt.setTimestamp(i + 1, new java.sql.Timestamp(d.getTime()));
            } else {
                stmt.setObject(i + 1, values[i]);
            }
        }
        return stmt;
    }

    /** Thao tác dữ liệu (INSERT, UPDATE, DELETE, PROC) - tự đóng kết nối */
    public static int executeUpdate(String sql, Object... values) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement stmt = createPreStmt(conn, sql, values)) {
            return stmt.executeUpdate();
        }
    }

    /**
     * Truy vấn dữ liệu - tự đóng kết nối.
     * Kết quả được sao chép vào CachedRowSet (ngắt kết nối) nên các DAO
     * vẫn dùng như ResultSet bình thường mà không bị rò rỉ Connection.
     */
    public static ResultSet executeQuery(String sql, Object... values) throws SQLException {
        try (Connection conn = getConnection();
             PreparedStatement stmt = createPreStmt(conn, sql, values);
             ResultSet rs = stmt.executeQuery()) {
            CachedRowSet crs = RowSetProvider.newFactory().createCachedRowSet();
            crs.populate(rs);
            return crs;
        }
    }

    /** Truy vấn 1 giá trị đơn (COUNT, SUM, ...) */
    public static Object value(String sql, Object... values) throws SQLException {
        ResultSet rs = executeQuery(sql, values);
        return rs.next() ? rs.getObject(1) : null;
    }

    // Hàm main kiểm tra nhanh kết nối SQL Server và dữ liệu mẫu
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            if (conn != null) {
                System.out.println("✅ KẾT NỐI SQL SERVER (HomestayDB) THÀNH CÔNG!");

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
