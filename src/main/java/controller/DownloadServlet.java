package controller;

import model.BEAN.Task;
import model.BO.TaskBO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;

@WebServlet("/download")
public class DownloadServlet extends HttpServlet {
    private TaskBO taskBO = new TaskBO();

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 1. Lấy ID task từ URL (vd: download?id=5)
        String idStr = request.getParameter("id");
        if (idStr == null) return;

        int taskId = Integer.parseInt(idStr);
        Task task = taskBO.getTaskDetail(taskId);

        // 2. Kiểm tra file có tồn tại không
        if (task != null && task.getTargetPath() != null) {
            File downloadFile = new File(task.getTargetPath());

            if (downloadFile.exists()) {
                // 3. Cấu hình Header để trình duyệt hiểu đây là file tải về
                response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document");
                response.setContentLength((int) downloadFile.length());

                // Header này buộc trình duyệt hiện hộp thoại Save As
                String headerKey = "Content-Disposition";
                String headerValue = String.format("attachment; filename=\"%s\"", downloadFile.getName());
                response.setHeader(headerKey, headerValue);

                // 4. Ghi file ra luồng output (Stream)
                try (FileInputStream inStream = new FileInputStream(downloadFile);
                     OutputStream outStream = response.getOutputStream()) {

                    byte[] buffer = new byte[4096];
                    int bytesRead = -1;
                    while ((bytesRead = inStream.read(buffer)) != -1) {
                        outStream.write(buffer, 0, bytesRead);
                    }
                }
            } else {
                response.getWriter().println("File không tồn tại trên server (Có thể đã bị xóa).");
            }
        }
    }
}