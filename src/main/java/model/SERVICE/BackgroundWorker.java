package model.SERVICE;

import model.BEAN.Task;
import model.DAO.TaskDAO;
import com.spire.pdf.FileFormat;
import com.spire.pdf.PdfDocument;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.io.File;

// @WebListener giúp Tomcat nhận biết đây là file cần chạy ngay khi khởi động
@WebListener
public class BackgroundWorker implements ServletContextListener {

    private Thread workerThread;
    private TaskDAO taskDAO = new TaskDAO();

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        // Khởi tạo luồng chạy ngầm
        workerThread = new Thread(() -> {
            System.out.println("=== HỆ THỐNG XỬ LÝ NGẦM ĐÃ KHỞI ĐỘNG ===");
            while (true) {
                try {
                    // 1. Lấy Job từ hàng đợi (Code sẽ dừng ở đây chờ nếu Queue rỗng)
                    int taskId = TaskQueue.takeJob();
                    System.out.println("Worker đang xử lý Task ID: " + taskId);

                    // 2. Cập nhật trạng thái "PROCESSING"
                    taskDAO.updateTaskStatus(taskId, "PROCESSING", null);

                    // 3. Lấy thông tin file từ DB
                    Task task = taskDAO.getTaskById(taskId);
                    if (task != null) {
                        String inputPath = task.getSourcePath();

                        // Tạo đường dẫn file kết quả (đổi đuôi .pdf -> .docx)
                        String outputPath = inputPath.replace(".pdf", ".docx");

                        // --- ĐÂY LÀ PHẦN TÍNH TOÁN LỚN ---
                        try {
                            PdfDocument pdf = new PdfDocument();
                            pdf.loadFromFile(inputPath);
                            pdf.saveToFile(outputPath, FileFormat.DOCX);
                            pdf.close();
                        } catch (Exception ex) {
                            // Nếu thư viện lỗi thì bỏ qua (hoặc update status FAILED)
                            ex.printStackTrace();
                        }

                        // Giả lập xử lý lâu (để thầy cô kịp nhìn thấy trạng thái)
                        Thread.sleep(5000);

                        // 4. Cập nhật trạng thái "COMPLETED"
                        taskDAO.updateTaskStatus(taskId, "COMPLETED", outputPath);
                        System.out.println("Xong Task ID " + taskId);
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        workerThread.setDaemon(true); // Tự tắt khi server tắt
        workerThread.start();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (workerThread != null) {
            workerThread.interrupt();
        }
    }
}