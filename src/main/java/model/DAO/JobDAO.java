package model.DAO;

import model.BEAN.Job;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List; // Cần cho phương thức truy vấn danh sách

public class JobDAO {

    private Job mapResultSetToJob(ResultSet rs) throws SQLException {
        Job job = new Job();
        job.setJobId(rs.getInt("job_id"));
        job.setUserId(rs.getInt("user_id"));
        job.setInputKey(rs.getString("input_key"));
        job.setOutputKey(rs.getString("output_key"));
        job.setStatus(rs.getString("status"));

        // Xử lý cột DATETIME
        Timestamp createdTimestamp = rs.getTimestamp("created_at");
        if (createdTimestamp != null) {
            job.setCreatedAt(createdTimestamp.toLocalDateTime());
        }
        // Các cột khác (completed_at) cũng xử lý tương tự

        return job;
    }

    public int createJob(int userId, String inputKey, String status) throws SQLException {
        String sql = "INSERT INTO jobs (user_id, input_key, status) VALUES (?, ?, ?)";
        int jobId = -1;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, userId);
            stmt.setString(2, inputKey);
            stmt.setString(3, status);
            stmt.executeUpdate();

            // Lấy Job ID tự tăng
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    jobId = rs.getInt(1);
                }
            }
        }
        return jobId;
    }

    public static void updateJobStatus(int jobId, String status) throws SQLException {
        String sql = "UPDATE jobs SET status = ? WHERE job_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setInt(2, jobId);

            stmt.executeUpdate();
        }
    }

    public void updateJobResult(int jobId, String outputKey, String status) throws SQLException {
        String sql = "UPDATE jobs SET output_key = ?, status = ?, completed_at = ? WHERE job_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, outputKey);
            stmt.setString(2, status);
            stmt.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setInt(4, jobId);

            stmt.executeUpdate();
        }
    }

    public Job getJobById(int jobId) throws SQLException {
        String sql = "SELECT * FROM jobs WHERE job_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, jobId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToJob(rs);
                }
            }
        }
        return null;
    }

    // Thêm hàm này để lấy tất cả các Job đang bị kẹt ở trạng thái WAITING
    public List<Job> getWaitingJobs() throws SQLException {
        List<Job> jobs = new ArrayList<>();
        // Lấy các job WAITING, ưu tiên job cũ nhất làm trước
        String sql = "SELECT * FROM conversion_jobs WHERE status = 'WAITING' ORDER BY job_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                // Tận dụng hàm mapResultSetToJob cũ để đỡ viết lại
                jobs.add(mapResultSetToJob(rs));
            }
        }
        return jobs;
    }

    // *Bổ sung thêm phương thức getJobsByUserId(int userId) cho trang theo dõi tổng thể*
    // public List<Job> getJobsByUserId(int userId) throws SQLException { ... }
}