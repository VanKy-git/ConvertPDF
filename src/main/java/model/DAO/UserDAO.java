package model.DAO;

import model.BEAN.User;
import java.sql.*;

public class UserDAO {

    /**
     * Tìm kiếm người dùng trong CSDL dựa trên tên đăng nhập.
     *
     * @param username Tên đăng nhập
     * @return Đối tượng User nếu tìm thấy, ngược lại là null.
     * @throws SQLException Nếu có lỗi truy vấn CSDL.
     */
    public User getUserByUsername(String username) throws SQLException {
        String sql = "SELECT user_id, username, password_hash FROM users WHERE username = ?";

        // Sử dụng try-with-resources để đảm bảo Connection, PreparedStatement và ResultSet được đóng
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setPasswordHash(rs.getString("password_hash"));
                    return user;
                }
            }

        } catch (SQLException e) {
            System.err.println("Lỗi truy vấn người dùng theo username: " + username);
            e.printStackTrace();
            throw e; // Ném lỗi để tầng Controller xử lý (ví dụ: trả về lỗi 500)
        }
        return null; // Không tìm thấy người dùng
    }

    public boolean checkPassword(User user, String plainPassword) {
        // Kiểm tra cơ bản
        if (user == null || user.getPasswordHash() == null || plainPassword == null) {
            return false;
        }
        return plainPassword.equals(user.getPasswordHash());
    }
}