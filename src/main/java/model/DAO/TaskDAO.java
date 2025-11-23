package model.DAO;
import model.BEAN.Task;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TaskDAO {

    // Thêm task mới vào DB (Status mặc định PENDING)
    public int insertTask(Task task) {
        String sql = "INSERT INTO tasks (user_id, original_name, source_path, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, task.getUserId());
            ps.setString(2, task.getOriginalName());
            ps.setString(3, task.getSourcePath());
            ps.setString(4, "PENDING");
            ps.executeUpdate();

            // Lấy ID vừa sinh ra để trả về (dùng đẩy vào Queue)
            ResultSet rs = ps.getGeneratedKeys();
            if (rs.next()) return rs.getInt(1);
        } catch (Exception e) { e.printStackTrace(); }
        return -1;
    }

    // Lấy thông tin Task theo ID
    public Task getTaskById(int id) {
        String sql = "SELECT * FROM tasks WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Task(
                        rs.getInt("id"), rs.getInt("user_id"), rs.getString("original_name"),
                        rs.getString("source_path"), rs.getString("target_path"),
                        rs.getString("status"), rs.getTimestamp("created_at")
                );
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // Cập nhật trạng thái và đường dẫn kết quả (Quan trọng cho Worker)
    public void updateTaskStatus(int taskId, String status, String targetPath) {
        String sql = "UPDATE tasks SET status = ?, target_path = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, targetPath);
            ps.setInt(3, taskId);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    // Lấy danh sách Task của 1 User (Để hiển thị lịch sử)
    public List<Task> getTasksByUserId(int userId) {
        List<Task> list = new ArrayList<>();
        String sql = "SELECT * FROM tasks WHERE user_id = ? ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Task(
                        rs.getInt("id"), rs.getInt("user_id"), rs.getString("original_name"),
                        rs.getString("source_path"), rs.getString("target_path"),
                        rs.getString("status"), rs.getTimestamp("created_at")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}