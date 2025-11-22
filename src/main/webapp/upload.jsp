<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head><title>Tải File PDF để Chuyển đổi</title></head>
<body>
<h1>Tải File PDF để Chuyển đổi</h1>
<form action="UploadController" method="POST" enctype="multipart/form-data">
    <label for="pdfFile">Chọn File PDF:</label>
    <input type="file" id="pdfFile" name="pdfFile" accept=".pdf" required><br><br>
    <input type="submit" value="Convert và Gửi Yêu cầu">
</form>
<p>Bạn có thể theo dõi tiến trình tại <a href="tracking.jsp">Trang Theo dõi</a>.</p>
</body>
</html>