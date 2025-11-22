package controller;

import model.BO.S3Service;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.OutputStream;

@WebServlet("/DownloadController")
public class DownloadController extends HttpServlet {

    private final S3Service s3Service = new S3Service();

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Lấy Output Key từ tham số URL
        String outputKey = request.getParameter("key");

        if (outputKey == null || outputKey.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Thiếu Key tải về.");
            return;
        }

        try {
            // 2. Tải file từ S3
            byte[] fileData = s3Service.downloadFile(outputKey);

            // 3. Cấu hình HTTP Response để tải file
            response.setContentType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"); // Kiểu file DOCX

            // Đặt tên file (Lấy từ Output Key)
            String fileName = outputKey.substring(outputKey.lastIndexOf('/') + 1);
            response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
            response.setContentLength(fileData.length);

            // 4. Ghi file ra Response Stream
            try (OutputStream os = response.getOutputStream()) {
                os.write(fileData);
                os.flush();
            }

        } catch (Exception e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi khi tải file: " + e.getMessage());
        }
    }
}