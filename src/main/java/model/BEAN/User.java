package model.BEAN;

import java.time.LocalDateTime;

public class User {
    private int userId;
    private String username;
    private String passwordHash; // Mật khẩu đã hash
    private String email;
    private LocalDateTime createdAt;

    // Constructor mặc định (cần thiết cho JavaBean/các thư viện)
    public User() {
    }

    // Constructor khi đọc từ CSDL
    public User(int userId, String username) {
        this.userId = userId;
        this.username = username;
    }

    // --- Getters and Setters ---

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

}