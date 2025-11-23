<%@ page import="java.util.List" %>
<%@ page import="model.BEAN.Task" %>
<%@ page import="model.BEAN.User" %>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<%
    // 1. Lấy thông tin User từ Session (Java thuần)
    User user = (User) session.getAttribute("USER");
    String fullName = (user != null) ? user.getFullName() : "Khach";

    // 2. Lấy danh sách Task từ Request do Servlet gửi sang
    List<Task> taskList = (List<Task>) request.getAttribute("taskList");
%>

<html>
<head>
    <title>Dashboard</title>
</head>
<body>
<h2>Xin chao, <%= fullName %></h2>
<a href="login.jsp">Dang Xuat</a> | <a href="history">Tai lai trang (Refresh)</a>
<hr>

<h3>Tai len file PDF</h3>
<form action="upload" method="post" enctype="multipart/form-data">
    Chon file: <input type="file" name="file" accept=".pdf" required>
    <button type="submit">Convert sang Word</button>
</form>
<p>He thong xu ly ngam. Vui long tai lai trang sau vai giay de xem ket qua.</p>
<hr>

<h3>Lich su chuyen doi</h3>
<table border="1" cellpadding="5" cellspacing="0">
    <tr>
        <th>ID</th>
        <th>Ten File Goc</th>
        <th>Ngay Gui</th>
        <th>Trang Thai</th>
        <th>Hanh Dong</th>
    </tr>

    <%
        // 3. Dùng vòng lặp Java để duyệt danh sách
        if (taskList != null && !taskList.isEmpty()) {
            for (Task task : taskList) {
    %>
    <tr>
        <td><%= task.getId() %></td>
        <td><%= task.getOriginalName() %></td>
        <td><%= task.getCreatedAt() %></td>
        <td><%= task.getStatus() %></td>
        <td>
            <%
                // 4. Dùng if-else Java để kiểm tra trạng thái
                if ("COMPLETED".equals(task.getStatus())) {
            %>
            <!-- Nếu xong thì hiện link tải -->
            <a href="download?id=<%= task.getId() %>">Tai ve DOCX</a>
            <%
            } else if ("FAILED".equals(task.getStatus())) {
            %>
            Loi xu ly
            <%
            } else {
            %>
            Dang xu ly...
            <%
                }
            %>
        </td>
    </tr>
    <%
        } // Kết thúc vòng for
    } else {
    %>
    <!-- Trường hợp danh sách rỗng -->
    <tr>
        <td colspan="5">Chua co du lieu</td>
    </tr>
    <%
        } // Kết thúc if
    %>
</table>
</body>
</html>