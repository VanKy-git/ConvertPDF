package config;

import model.BEAN.Job;
import model.DAO.JobDAO;
import model.Worker.ConversionQueue;
import model.Worker.WorkerRunnable;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@WebListener
public class AppContextListener implements ServletContextListener {

    private ExecutorService executor;
    private static final int MAX_WORKER_THREADS = 3; // Giới hạn 3 luồng xử lý file lớn

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("🚀 --------------------------------------------------");
        System.out.println("🚀 SERVER STARTING: KHỞI TẠO HỆ THỐNG WORKER...");

        // 1. Nạp lại các Job cũ (đang WAITING) từ DB vào Hàng đợi
        // Để phòng trường hợp server bị tắt khi chưa làm xong
        JobDAO jobDAO = new JobDAO();
        try {
            List<Job> waitingJobs = jobDAO.getWaitingJobs();
            if (!waitingJobs.isEmpty()) {
                System.out.println("♻️ Tìm thấy " + waitingJobs.size() + " job cũ chưa xử lý. Đang nạp lại vào Queue...");
                for (Job job : waitingJobs) {
                    ConversionQueue.enqueue(job);
                }
            }
        } catch (Exception e) {
            System.err.println("⚠️ Không thể tải các job cũ: " + e.getMessage());
            e.printStackTrace();
        }

        // 2. Khởi tạo Thread Pool
        executor = Executors.newFixedThreadPool(MAX_WORKER_THREADS);

        // 3. Kích hoạt các Worker ngồi chờ sẵn
        for (int i = 0; i < MAX_WORKER_THREADS; i++) {
            executor.submit(new WorkerRunnable());
        }

        System.out.println("🚀 " + MAX_WORKER_THREADS + " WORKER ĐÃ SẴN SÀNG PHỤC VỤ!");
        System.out.println("🚀 --------------------------------------------------");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (executor != null) {
            System.out.println("🛑 Đang dừng hệ thống Worker...");
            executor.shutdownNow();
        }
    }
}