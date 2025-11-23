package model.SERVICE;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class TaskQueue {
    // BlockingQueue là loại hàng đợi an toàn cho đa luồng (Thread-safe)
    // Nó tự động bắt luồng chờ đợi nếu hàng đợi rỗng
    private static final BlockingQueue<Integer> queue = new LinkedBlockingQueue<>();

    // Thêm một Job ID vào hàng đợi
    public static void addJob(int taskId) {
        queue.offer(taskId);
    }

    // Lấy một Job ID ra để xử lý (Hàm này sẽ treo/chờ nếu không có job nào)
    public static int takeJob() throws InterruptedException {
        return queue.take();
    }
}