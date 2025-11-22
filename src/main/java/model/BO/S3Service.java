package model.BO;

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.File;
import java.io.InputStream;

public class S3Service {

    private static final String BUCKET_NAME = "project-convertpdf-file";
    private static final Region AWS_REGION = Region.AP_SOUTHEAST_2;

    // Đặt thông tin xác thực
    private static final String ACCESS_KEY = "AKIARBBB53NB3DNHOYZ6"; // THAY BẰNG KEY THẬT
    private static final String SECRET_KEY = "HNrxCw32wLcZyOF0EQAMTSfXNs0e179XxKPBcHGD";

    // KHAI BÁO BIẾN S3 CLIENT LÀ STATIC VÀ FINAL, CHƯA GÁN GIÁ TRỊ BAN ĐẦU
    private static final S3Client S3_CLIENT;

    // KHỐI STATIC: Khởi tạo S3 Client MỘT LẦN DUY NHẤT (Giải quyết lỗi Dòng 20, 25)
    static {
        try {
            AwsBasicCredentials credentials = AwsBasicCredentials.create(ACCESS_KEY, SECRET_KEY);
            S3_CLIENT = S3Client.builder()
                    .region(AWS_REGION)
                    .credentialsProvider(StaticCredentialsProvider.create(credentials))
                    .build();
        } catch (Exception e) {
            System.err.println("FATAL ERROR: Failed to initialize AWS S3 Client.");
            e.printStackTrace();
            // Ném RuntimeException để ngăn ứng dụng khởi động nếu S3 không kết nối được
            throw new RuntimeException("Lỗi khởi tạo AWS S3 Client.", e);
        }
    }

    // Constructor đã được làm sạch: KHÔNG CÓ LỆNH GÁN NÀO Ở ĐÂY
    public S3Service() {
    }

    // Phương thức Upload (sử dụng S3_CLIENT đã được khởi tạo static)
    public void uploadFile(String objectKey, InputStream inputStream, long fileSize) {
        PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(BUCKET_NAME)
                .key(objectKey)
                .build();
        // SỬ DỤNG S3_CLIENT VÀ KHÔNG DÙNG this.
        S3_CLIENT.putObject(putRequest, RequestBody.fromInputStream(inputStream, fileSize));
    }

    // Phương thức Download (sử dụng S3_CLIENT đã được khởi tạo static)
    public byte[] downloadFile(String objectKey) {
        GetObjectRequest getRequest = GetObjectRequest.builder()
                .bucket(BUCKET_NAME)
                .key(objectKey)
                .build();

        // SỬ DỤNG S3_CLIENT VÀ KHÔNG DÙNG this.
        try (InputStream is = S3_CLIENT.getObject(getRequest)) {
            return is.readAllBytes();
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi tải file từ S3: " + objectKey, e);
        }
    }
    public void downloadToFile(String objectKey, File destinationFile) {
        GetObjectRequest getRequest = GetObjectRequest.builder()
                .bucket(BUCKET_NAME).key(objectKey).build();
        S3_CLIENT.getObject(getRequest, ResponseTransformer.toFile(destinationFile));
    }

    // 2. Upload thẳng từ ổ cứng (Không tốn RAM)
    public void uploadFromFile(String objectKey, File sourceFile) {
        PutObjectRequest putRequest = PutObjectRequest.builder()
                .bucket(BUCKET_NAME).key(objectKey).build();
        S3_CLIENT.putObject(putRequest, RequestBody.fromFile(sourceFile));
    }
}