<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>Đăng Ký - PDF Converter</title>
    <style>
        body { font-family: Arial, sans-serif; display: flex; justify-content: center; align-items: center; height: 100vh; background-color: #f0f2f5; }
        .container { background: white; padding: 30px; border-radius: 8px; box-shadow: 0 2px 10px rgba(0,0,0,0.1); width: 350px; }
        input { width: 100%; padding: 10px; margin: 8px 0; border: 1px solid #ddd; border-radius: 4px; box-sizing: border-box;}
        button { width: 100%; padding: 10px; background-color: #28a745; color: white; border: none; border-radius: 4px; cursor: pointer; margin-top: 10px;}
        button:hover { background-color: #218838; }
        .error { color: red; font-size: 14px; text-align: center; }
    </style>
</head>
<body>
<div class="container">
    <h2 style="text-align: center">Đăng Ký Tài Khoản</h2>
    <p class="error">${errorMessage}</p>

    <form action="RegisterServlet" method="post">
        <input type="text" name="username" placeholder="Tên đăng nhập" required>
        <input type="text" name="fullName" placeholder="Họ và tên đầy đủ" required>
        <input type="password" name="password" placeholder="Mật khẩu" required>
        <input type="password" name="confirmPassword" placeholder="Nhập lại mật khẩu" required>
        <button type="submit">Đăng Ký</button>
    </form>

    <div style="text-align: center; margin-top: 15px;">
        <a href="login.jsp">Quay lại đăng nhập</a>
    </div>
</div>
</body>
</html>