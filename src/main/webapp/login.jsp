<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head><title>Đăng nhập - ConvertPDF</title></head>
<body>
<h1>Đăng nhập Hệ thống</h1>
<%-- Nếu có lỗi từ Controller, hiển thị ở đây --%>
<% if (request.getParameter("error") != null) { %>
<p style="color: red;">Lỗi: Vui lòng kiểm tra tên người dùng/mật khẩu.</p>
<% } %>

<form action="${pageContext.request.contextPath}/login" method="POST">
    <label>Username:</label> <input type="text" name="username" required><br>
    <label>Password:</label> <input type="password" name="password" required><br>
    <input type="submit" value="Đăng nhập">
</form>
<hr>
</body>
</html>