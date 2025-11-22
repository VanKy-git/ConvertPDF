package controller;

import model.BO.JobService;
import model.BEAN.Job;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.UUID;

@WebServlet("/UploadController")
@MultipartConfig
public class UploadController extends HttpServlet {

    private final JobService jobService = new JobService();

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect("login.jsp?error=loginRequired");
            return;
        }
        int userId = (int) session.getAttribute("userId");

        try {
            Part filePart = request.getPart("pdfFile");
            String fileName = filePart.getSubmittedFileName();

            String objectKey = "pdf/" + userId + "/" + UUID.randomUUID().toString() + "_" + fileName;

            // GỌI SERVICE LAYER ĐỂ XỬ LÝ
            Job job = jobService.processNewJob(
                    userId,
                    objectKey,
                    filePart.getInputStream(),
                    filePart.getSize()
            );

            request.setAttribute("jobId", job.getJobId());
            // Chuyển hướng ngay đến trang theo dõi để bắt đầu AJAX Polling
            request.getRequestDispatcher("/tracking.jsp").forward(request, response);

        } catch (Exception e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi khi xử lý tác vụ: " + e.getMessage());
        }
    }
}