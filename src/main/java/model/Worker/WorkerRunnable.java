package model.Worker;

import model.BEAN.Job;
import model.BO.S3Service;
import model.DAO.JobDAO; // Import JobDAO để update trạng thái
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.io.MemoryUsageSetting;
import org.apache.poi.xwpf.usermodel.XWPFDocument;

import java.io.*;

public class WorkerRunnable implements Runnable {

    private final S3Service s3Service = new S3Service();

    // 1. CONSTRUCTOR RỖNG (Để AppContextListener có thể khởi tạo)
    public WorkerRunnable() {
    }

    @Override
    public void run() {
        System.out.println("✅ Worker Thread đang chạy và chờ Job...");

        // 2. VÒNG LẶP VÔ TẬN (Worker sống mãi để chờ việc)
        while (!Thread.currentThread().isInterrupted()) {
            Job job = null;
            File tempPdf = null;
            File tempDocx = null;

            try {
                // 3. LẤY JOB TỪ HÀNG ĐỢI (Sẽ dừng chờ ở đây nếu không có job)
                job = ConversionQueue.dequeue();

                System.out.println("▶ Worker nhận được Job ID: " + job.getJobId());
                updateJobStatus(job, "PROCESSING");

                // --- BẮT ĐẦU XỬ LÝ FILE 100MB ---

                // A. Tạo file tạm & Tải về
                tempPdf = File.createTempFile("input_" + job.getJobId(), ".pdf");
                s3Service.downloadToFile(job.getInputKey(), tempPdf);

                // B. Check size
                if (tempPdf.length() > 100 * 1024 * 1024) {
                    throw new IllegalArgumentException("❌ PDF vượt quá 100MB");
                }

                // C. Convert (Dùng đĩa cứng làm RAM ảo)
                MemoryUsageSetting memSetting = MemoryUsageSetting.setupMixed(200 * 1024 * 1024);
                String text;
                try (PDDocument pdfDoc = PDDocument.load(tempPdf, memSetting)) {
                    text = new org.apache.pdfbox.text.PDFTextStripper().getText(pdfDoc);
                }

                // D. Ghi ra DOCX
                tempDocx = File.createTempFile("output_" + job.getJobId(), ".docx");
                try (XWPFDocument doc = new XWPFDocument();
                     FileOutputStream fos = new FileOutputStream(tempDocx)) {
                    doc.createParagraph().createRun().setText(text);
                    doc.write(fos);
                }

                // E. Upload kết quả
                String outputKey = job.getInputKey().replace(".pdf", ".docx").replace("pdf/", "docx/");
                s3Service.uploadFromFile(outputKey, tempDocx);

                // F. Cập nhật DB hoàn tất
                // (Lưu ý: Bạn cần đảm bảo JobDAO có hàm updateJobResult)
                // job.setOutputKey(outputKey); // Nếu cần set vào object
                updateJobResult(job.getJobId(), outputKey);

                System.out.println("✅ Hoàn thành job: " + job.getJobId());

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break; // Thoát vòng lặp khi server tắt
            } catch (Exception e) {
                e.printStackTrace();
                System.err.println("❌ Lỗi job " + (job != null ? job.getJobId() : "?") + ": " + e.getMessage());
                if (job != null) updateJobStatus(job, "FAILED");
            } finally {
                // 4. DỌN DẸP FILE TẠM (Quan trọng)
                if (tempPdf != null && tempPdf.exists()) tempPdf.delete();
                if (tempDocx != null && tempDocx.exists()) tempDocx.delete();
            }
        }
    }

    // Helper để update trạng thái nhanh
    private void updateJobStatus(Job job, String status) {
        try {
            JobDAO.updateJobStatus(job.getJobId(), status);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void updateJobResult(int jobId, String outputKey) {
        try {
            // Giả sử JobDAO có hàm này (như các bước trước đã làm)
            // Nếu JobDAO của bạn tên hàm khác (ví dụ updateJobOutput), hãy sửa lại cho khớp
            new JobDAO().updateJobResult(jobId, outputKey, "COMPLETED");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}