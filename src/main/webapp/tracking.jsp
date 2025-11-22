<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>Theo dõi Tác vụ</title>
</head>
<body>
<h3>Theo dõi Trạng thái Chuyển đổi</h3>
<%-- Lấy jobId được gửi từ UploadController sau khi Job được queue --%>
<%
    Integer jobIdObj = (Integer) request.getAttribute("jobId");
    if (jobIdObj == null) {
        // Điều hướng hoặc hiển thị lỗi nếu không có Job ID
        response.sendRedirect("login.jsp");
        return;
    }
    int jobId = jobIdObj.intValue();
%>

<p>Mã Job: <b><%= jobId %></b></p>
<div id="status-display">
    <p>Trạng thái hiện tại: <span id="job-status" style="color: blue;">Đang chờ xử lý...</span></p>
</div>
<div id="download-area">
</div>

<script>
    const JOB_ID = <%= jobId %>;
    let intervalId;

    function checkStatus() {
        // Gửi yêu cầu AJAX đến StatusCheckerController
        fetch('StatusCheckerController?jobId=' + JOB_ID)
            .then(response => {
                if (!response.ok) {
                    throw new Error('Lỗi HTTP: ' + response.status);
                }
                return response.json();
            })
            .then(data => {
                const statusDiv = document.getElementById('status-display');
                const downloadDiv = document.getElementById('download-area');

                document.getElementById('job-status').innerText = data.status;

                if (data.status === 'COMPLETED') {
                    clearInterval(intervalId); // Dừng Polling

                    // Chèn Nút Tải xuống (DownloadController sẽ xử lý việc tải file từ S3)
                    const downloadHtml = `<a href="DownloadController?key=${data.outputKey}" style="padding: 10px; background-color: green; color: white; text-decoration: none; border-radius: 5px;">
                                                Tải về File DOCX
                                              </a>`;
                    downloadDiv.innerHTML = downloadHtml;
                    statusDiv.innerHTML = '<p style="color: green;">✅ Xử lý HOÀN TẤT!</p>';

                } else if (data.status === 'FAILED') {
                    clearInterval(intervalId);
                    statusDiv.innerHTML = '<p style="color: red;">❌ Xử lý THẤT BẠI!</p>';
                }
                // Nếu là WAITING/PROCESSING, tiếp tục polling
            })
            .catch(error => {
                console.error('Lỗi khi kiểm tra trạng thái:', error);
                clearInterval(intervalId);
                document.getElementById('status-display').innerHTML = '<p style="color: red;">Lỗi kết nối Server.</p>';
            });
    }

    // Bắt đầu Polling sau mỗi 5 giây
    intervalId = setInterval(checkStatus, 5000);

    // Chạy lần đầu tiên ngay lập tức
    checkStatus();
</script>
</body>
</html>