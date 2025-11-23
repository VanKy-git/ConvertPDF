<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Đăng Nhập - PDF Converter</title>
    <style>
        body { font-family: Arial, sans-serif; display: flex; justify-content: center; align-items: center; height: 100vh; background-color: #f0f2f5; }
        .login-container { background: white; padding: 30px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); width: 300px; }
        input { width: 100%; padding: 10px; margin: 10px 0; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box;}
        button { width: 100%; padding: 10px; background-color: #007bff; color: white; border: none; border-radius: 4px; cursor: pointer; }
        button:hover { background-color: #0056b3; }
        .error { color: red; font-size: 14px; text-align: center; }
        .link { text-align: center; margin-top: 10px; font-size: 14px; }
    </style>
</head>
<body>
<div class="login-container">
    <h2 style="text-align: center">Đăng Nhập</h2>

    <!-- Hiển thị lỗi nếu có -->
    <p class="error">${errorMessage}</p>
    <p style="color: green; text-align: center">${param.message}</p>

    <form action="LoginServlet" method="post">
        <input type="text" name="username" placeholder="Tên đăng nhập" required>
        <input type="password" name="password" placeholder="Mật khẩu" required>
        <button type="submit">Đăng Nhập</button>
    </form>

    <div class="link">
        Chưa có tài khoản? <a href="register.jsp">Đăng ký ngay</a>
    </div>
</div>
</body>
</html>