package model.BO;

import model.BEAN.Task;
import model.DAO.TaskDAO;
import model.SERVICE.TaskQueue;

import java.util.List;

public class TaskBO {
    private TaskDAO taskDAO = new TaskDAO();

    // Controller gọi hàm này để thêm task mới
    public void createTask(int userId, String fileName, String filePath) {
        // 1. Tạo đối tượng Task
        Task newTask = new Task(userId, fileName, filePath);

        // 2. Gọi DAO lưu vào DB
        int taskId = taskDAO.insertTask(newTask);

        // 3. Logic nghiệp vụ quan trọng: Đẩy vào hàng đợi xử lý ngầm
        if (taskId != -1) {
            TaskQueue.addJob(taskId);
        }
    }

    // Lấy lịch sử task
    public List<Task> getHistory(int userId) {
        return taskDAO.getTasksByUserId(userId);
    }

    // Lấy chi tiết 1 task (để download)
    public Task getTaskDetail(int taskId) {
        return taskDAO.getTaskById(taskId);
    }
}