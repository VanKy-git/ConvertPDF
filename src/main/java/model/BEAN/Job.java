package model.BEAN;

import java.time.LocalDateTime;

public class Job {
    private int jobId;
    private int userId;
    private String inputKey;
    private String outputKey;
    private String status;
    private LocalDateTime createdAt;

    public Job() {}
    public Job(int userId, String inputKey) {
        this.userId = userId;
        this.inputKey = inputKey;
    }

    // Getters and Setters (Tối giản)
    public int getJobId() { return jobId; }
    public void setJobId(int jobId) { this.jobId = jobId; }
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    public String getInputKey() { return inputKey; }
    public void setInputKey(String inputKey) { this.inputKey = inputKey; }
    public String getOutputKey() { return outputKey; }
    public void setOutputKey(String outputKey) { this.outputKey = outputKey; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}