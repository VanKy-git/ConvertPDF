package controller;

import model.BEAN.Task;
import model.BEAN.User;
import model.BO.TaskBO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet("/history") // Đường dẫn để truy cập trang này
public class HistoryServlet extends HttpServlet {
    private TaskBO taskBO = new TaskBO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. Kiểm tra session xem đã đăng nhập chưa
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("USER");

        if (user == null) {
            // Chưa đăng nhập thì đá về trang login
            response.sendRedirect("login.jsp");
            return;
        }

        // 2. Gọi BO lấy danh sách lịch sử của user này
        List<Task> tasks = taskBO.getHistory(user.getId());

        // 3. Gắn danh sách vào request để JSP hiển thị
        request.setAttribute("taskList", tasks);

        // 4. Chuyển hướng sang file giao diện (View)
        request.getRequestDispatcher("history.jsp").forward(request, response);
    }
}