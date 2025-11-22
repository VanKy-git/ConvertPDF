package model.BEAN;

public class JobStatusDTO {
    private String status;
    private String outputKey;

    public JobStatusDTO(String status, String outputKey) {
        this.status = status;
        this.outputKey = outputKey;
    }

    // *Cần có Getters để Jackson có thể đọc và chuyển thành JSON*
    public String getStatus() { return status; }
    public String getOutputKey() { return outputKey; }
}