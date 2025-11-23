package model.BEAN;


import java.sql.Timestamp;

public class Task {
    private int id;
    private int userId;
    private String originalName;
    private String sourcePath;
    private String targetPath;
    private String status;
    private Timestamp createdAt;

    // Constructor đầy đủ
    public Task(int id, int userId, String originalName, String sourcePath, String targetPath, String status, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.originalName = originalName;
        this.sourcePath = sourcePath;
        this.targetPath = targetPath;
        this.status = status;
        this.createdAt = createdAt;
    }

    // Constructor để tạo mới
    public Task(int userId, String originalName, String sourcePath) {
        this.userId = userId;
        this.originalName = originalName;
        this.sourcePath = sourcePath;
        this.status = "PENDING";
    }

    // Getter & Setter...
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getOriginalName() { return originalName; }
    public String getStatus() { return status; }
    public String getTargetPath() { return targetPath; }
    // ... thêm các getter setter khác cần thiết

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setOriginalName(String originalName) {
        this.originalName = originalName;
    }

    public String getSourcePath() {
        return sourcePath;
    }

    public void setSourcePath(String sourcePath) {
        this.sourcePath = sourcePath;
    }

    public void setTargetPath(String targetPath) {
        this.targetPath = targetPath;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}