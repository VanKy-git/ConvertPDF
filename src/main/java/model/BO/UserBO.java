package model.BO;

import model.BEAN.User;
import model.DAO.UserDAO;

public class UserBO {
    private UserDAO userDAO = new UserDAO();

    // Hàm xử lý đăng nhập (Gọi từ Controller)
    public User checkLogin(String username, String password) {
        // 1. Logic nghiệp vụ: Kiểm tra dữ liệu đầu vào
        if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
            return null; // Trả về null nếu dữ liệu không hợp lệ
        }

        // 2. Gọi xuống DAO để lấy dữ liệu
        return userDAO.checkLogin(username, password);
    }

    // Hàm xử lý đăng ký
    public boolean registerUser(User user) {
        // Logic nghiệp vụ: Kiểm tra user có tồn tại chưa
        if (userDAO.isUsernameExist(user.getUsername())) {
            return false; // Đã tồn tại -> Đăng ký thất bại
        }

        // Logic nghiệp vụ: Kiểm tra mật khẩu đủ mạnh không (Ví dụ đơn giản)
        if (user.getPassword().length() < 6) {
            return false; // Mật khẩu quá ngắn
        }

        // Gọi DAO để lưu
        return userDAO.registerUser(user);
    }
}