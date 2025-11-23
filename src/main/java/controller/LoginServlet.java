package controller;

import model.BEAN.User;
import model.BO.UserBO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

// Đường dẫn này khớp với action="LoginServlet" trong form login.jsp
@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    // Khai báo UserBO để xử lý logic nghiệp vụ
    private UserBO userBO = new UserBO();

    // Xử lý khi người dùng nhấn nút Đăng Nhập (Method POST)
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. Nhận dữ liệu từ form gửi lên
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // 2. Gọi BO để kiểm tra đăng nhập
        // BO sẽ tự gọi xuống DAO để truy vấn Database
        User user = userBO.checkLogin(username, password);

        // 3. Xử lý kết quả trả về
        if (user != null) {
            // --- TRƯỜNG HỢP ĐĂNG NHẬP THÀNH CÔNG ---

            // Tạo Session để lưu phiên làm việc của người dùng
            HttpSession session = request.getSession();
            session.setAttribute("USER", user); // Lưu đối tượng User vào session

            // Chuyển hướng sang trang Lịch sử (HistoryServlet)
            // Lưu ý: Phải chuyển sang Servlet "/history", KHÔNG chuyển thẳng sang "history.jsp"
            response.sendRedirect("history");

        } else {
            // --- TRƯỜNG HỢP ĐĂNG NHẬP THẤT BẠI ---

            // Gán thông báo lỗi để hiển thị lại trên trang login
            request.setAttribute("errorMessage", "Tên đăng nhập hoặc mật khẩu không đúng!");

            // Quay lại trang login.jsp (giữ nguyên dữ liệu request)
            request.getRequestDispatcher("login.jsp").forward(request, response);
        }
    }

    // Nếu người dùng cố truy cập trực tiếp bằng đường dẫn /LoginServlet thì đẩy về trang JSP
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher("login.jsp").forward(request, response);
    }
}