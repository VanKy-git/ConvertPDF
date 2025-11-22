package model.DAO;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    // THAY ĐỔI CÁC HẰNG SỐ NÀY CHO PHÙ HỢP VỚI CSDL CỦA BẠN
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/conversation";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "";

    // Tên driver JDBC (cần thiết cho các phiên bản Java cũ hơn hoặc khi dùng Driver khác)
    private static final String JDBC_DRIVER = "com.mysql.cj.jdbc.Driver";

    /**
     * Phương thức thiết lập và trả về một kết nối CSDL mới.
     * @return Đối tượng Connection đã được mở.
     * @throws SQLException Nếu có lỗi xảy ra trong quá trình kết nối.
     */
    public static Connection getConnection() throws SQLException {
        // Đăng ký driver (thường không cần thiết từ Java 6 trở đi, nhưng là thói quen tốt)
        try {
            Class.forName(JDBC_DRIVER);
        } catch (ClassNotFoundException e) {
            System.err.println("Lỗi: Không tìm thấy JDBC Driver.");
            throw new SQLException(e);
        }

        // Trả về kết nối
        return DriverManager.getConnection(JDBC_URL, DB_USER, DB_PASSWORD);
    }
}