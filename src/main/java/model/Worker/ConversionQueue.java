package model.Worker;

import model.BEAN.Job;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Lớp ConversionQueue: Quản lý hàng đợi (Queue) cho các tác vụ chuyển đổi file.
 * Sử dụng BlockingQueue để đảm bảo tính thread-safe giữa Producer (UploadController)
 * và Consumer (WorkerRunnable).
 */
public class ConversionQueue {

    // Khởi tạo BlockingQueue tĩnh, thread-safe, sử dụng Entity Job
    // Bạn có thể giới hạn kích thước Queue ở đây nếu cần (ví dụ: new LinkedBlockingQueue<>(100))
    private static final BlockingQueue<Job> QUEUE = new LinkedBlockingQueue<>(100);

    // Phương thức enqueue (Thêm Job vào hàng đợi)
    // Được gọi bởi UploadController (Producer). Phương thức put() sẽ chặn nếu Queue đầy.
    public static void enqueue(Job job) throws InterruptedException {
        System.out.println("📥 Đang thêm Job " + job.getJobId() + " vào hàng đợi...");
        QUEUE.put(job);
        System.out.println("✅ Job " + job.getJobId() + " added to queue.");
    }

    // Phương thức dequeue (Lấy Job từ hàng đợi)
    // Được gọi bởi WorkerRunnable (Consumer). Phương thức take() sẽ chặn nếu Queue rỗng.
    public static Job dequeue() throws InterruptedException {
        Job job = QUEUE.take();
        System.out.println("🔥 model.Worker is processing Job: " + job.getJobId());
        return job;
    }
}