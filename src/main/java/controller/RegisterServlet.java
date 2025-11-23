package controller;

import model.BEAN.User;
import model.BO.UserBO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {
    private UserBO userBO = new UserBO();

    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        // 1. Nhận dữ liệu
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String fullName = request.getParameter("fullName");
        String confirmPass = request.getParameter("confirmPassword");

        // 2. Validate cơ bản ở Controller (Khớp mật khẩu)
        if (!password.equals(confirmPass)) {
            request.setAttribute("errorMessage", "Mật khẩu xác nhận không khớp!");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        // 3. Gọi BO xử lý
        User newUser = new User(0, username, fullName); // ID tự tăng nên để 0
        newUser.setPassword(password); // Lưu ý: Nên hash password ở đây hoặc trong BO

        if (userBO.registerUser(newUser)) {
            // Thành công -> Chuyển qua trang login
            response.sendRedirect("login.jsp?message=Register_Success");
        } else {
            // Thất bại (do trùng tên hoặc lỗi khác)
            request.setAttribute("errorMessage", "Đăng ký thất bại! Tên đăng nhập có thể đã tồn tại.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
        }
    }
}