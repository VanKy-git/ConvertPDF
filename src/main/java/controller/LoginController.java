package controller;

import model.DAO.UserDAO;
import model.BEAN.User;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/login")
public class LoginController extends HttpServlet {

    // Khởi tạo DAO (Giả định UserDAO đã được định nghĩa)
    private final UserDAO userDAO = new UserDAO();

    /**
     * Xử lý yêu cầu GET: Chuyển hướng đến trang đăng nhập (login.jsp).
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Kiểm tra nếu người dùng đã đăng nhập, chuyển hướng đến trang chính
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            response.sendRedirect(request.getContextPath() + "/upload");
            return;
        }

        // Chuyển tiếp đến trang JSP hiển thị form đăng nhập
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    /**
     * Xử lý yêu cầu POST: Xử lý xác thực người dùng.
     */
    /**
     * Xử lý yêu cầu POST: Xử lý xác thực người dùng (Sử dụng kiểm tra chuỗi thường).
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        try {
            // 1. Tìm người dùng theo Username
            User user = userDAO.getUserByUsername(username);

            // 2. Kiểm tra xác thực BỎ QUA HASH (Giả định DAO so sánh chuỗi thường)
            boolean isAuthenticated = false;
            if (user != null) {
                // *** GIẢ ĐỊNH hàm này so sánh password người dùng nhập (chuỗi thường)
                // với password đã lưu trong DB (chuỗi thường) ***
                isAuthenticated = userDAO.checkPassword(user, password);
            }

            if (isAuthenticated) {
                // 3. Đăng nhập thành công: Tạo Session
                HttpSession session = request.getSession(true);
                session.setAttribute("userId", user.getUserId());
                session.setAttribute("username", user.getUsername());
                System.out.println(session.getAttribute("username") + " " + session.getAttribute("userId"));

                // Chuyển hướng đến trang chính
                response.sendRedirect(request.getContextPath() + "/upload.jsp");
            } else {
                // 4. Đăng nhập thất bại: Chuyển hướng về trang đăng nhập kèm lỗi
                response.sendRedirect(request.getContextPath() + "/login.jsp?error=true");
            }

        } catch (Exception e) {
            // Log lỗi server
            System.err.println("Lỗi xác thực người dùng: " + e.getMessage());
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi Server nội bộ trong quá trình xác thực.");
        }
    }
}