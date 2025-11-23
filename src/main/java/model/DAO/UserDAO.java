package model.DAO;

import model.BEAN.User;
import model.DAO.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserDAO {

    // 1. Hàm kiểm tra đăng nhập
    // Trả về đối tượng User nếu đúng, trả về null nếu sai
    public User checkLogin(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, password); // Lưu ý: Thực tế nên mã hóa password (MD5/BCrypt)

            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("full_name")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null; // Đăng nhập thất bại
    }

    // 2. Hàm đăng ký tài khoản mới
    public boolean registerUser(User user) {
        String sql = "INSERT INTO users (username, password, full_name) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getFullName());

            int result = ps.executeUpdate();
            return result > 0; // Trả về true nếu insert thành công
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // 3. Hàm kiểm tra username đã tồn tại chưa (để validate khi đăng ký)
    public boolean isUsernameExist(String username) {
        String sql = "SELECT id FROM users WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            return rs.next(); // True nếu đã có, False nếu chưa có
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}