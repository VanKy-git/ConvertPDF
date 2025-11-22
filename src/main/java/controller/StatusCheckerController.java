package controller;

import model.DAO.JobDAO;
import model.BEAN.Job;
import model.BEAN.JobStatusDTO; // DTO vừa tạo
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.fasterxml.jackson.databind.ObjectMapper; // Dùng Jackson

import java.io.IOException;

@WebServlet("/StatusCheckerController")
public class StatusCheckerController extends HttpServlet {

    private final JobDAO jobDAO = new JobDAO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Cấu hình phản hồi là JSON
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // 1. Lấy Job ID
        String jobIdParam = request.getParameter("jobId");
        if (jobIdParam == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thiếu Job ID.");
            return;
        }

        try {
            int jobId = Integer.parseInt(jobIdParam);

            // 2. Lấy Job từ CSDL (Giả định JobDAO có phương thức getJobById)
            Job job = jobDAO.getJobById(jobId);

            if (job == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Job không tồn tại.");
                return;
            }

            // 3. Tạo DTO để chuyển đổi thành JSON
            JobStatusDTO statusDto = new JobStatusDTO(
                    job.getStatus(),
                    job.getOutputKey() != null ? job.getOutputKey() : "" // Tránh null nếu chưa xong
            );

            // 4. Chuyển đổi DTO thành JSON và gửi về Client
            ObjectMapper mapper = new ObjectMapper();
            mapper.writeValue(response.getWriter(), statusDto);

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Job ID không hợp lệ.");
        } catch (Exception e) {
            // Thường là lỗi SQL, hãy log lỗi
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi Server.");
        }
    }
}