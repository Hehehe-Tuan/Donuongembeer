ĐỒ NƯỚNG EM BEER – ANDROID 2.0
===================================

Bản 2.0 thay thế giao diện thử nghiệm màu trắng bằng giao diện đen than – cam lửa.

ĐÃ CÓ TRONG BẢN 2.0
- Trang tổng quan: doanh thu, số đơn, chi phí và lợi nhuận tạm tính.
- Đăng nhập bằng số điện thoại và xác minh mã OTP SMS qua Firebase Authentication.
- Bán hàng theo giỏ: chọn nhiều món, tăng/giảm số lượng, giảm giá, ghi chú, hình thức thanh toán.
- Lịch sử đơn hàng và xóa đơn.
- Quản lý thực đơn: thêm/sửa/xóa món, danh mục, giá bán, giá vốn, số lượng tồn.
- Theo dõi nguyên liệu: thêm nguyên liệu, nhập/xuất tồn.
- Ghi nhận chi phí theo nhóm.
- Quản lý nhiều cửa hàng trên cùng thiết bị.
- Hồ sơ nhân viên và vai trò nội bộ.
- Báo cáo doanh thu, giá vốn, chi phí, lợi nhuận tạm tính.
- Xuất/nhập tệp sao lưu JSON.
- Lưu dữ liệu nghiệp vụ cục bộ trên thiết bị bằng WebView localStorage.

CẤU HÌNH FIREBASE ĐÃ ĐƯA VÀO
- Android package: com.hoangnhat.donuong
- Firebase project: hnv25226
- Firebase Android app: 1:558788879680:android:e34a734b9c4bb8499486a5
- Firebase Authentication và Firestore SDK đã được thêm vào Gradle.
- Màn hình đăng nhập OTP dùng Firebase Phone Authentication.

CẦN LÀM TRÊN FIREBASE CONSOLE TRƯỚC KHI ĐĂNG NHẬP OTP
1. Vào Firebase Console > Authentication > Sign-in method và bật Phone.
2. Thêm SHA-1 và SHA-256 của khóa ký ứng dụng trong Project Settings > Your apps.
3. Kiểm tra số điện thoại thử nghiệm (nếu muốn kiểm thử không gửi SMS thật).

GIỚI HẠN CẦN NÓI RÕ
- OTP Firebase đã được tích hợp vào màn hình đăng nhập, nhưng phải bật nhà cung cấp Phone và đăng ký SHA trên Firebase thì mới xác minh được.
- Dữ liệu bán hàng, kho, chi phí, cửa hàng và hồ sơ nhân viên trong bản này hiện lưu cục bộ trên điện thoại. Chưa đồng bộ Firestore giữa nhiều máy.
- Phân quyền nhân viên hiện là hồ sơ nội bộ trên thiết bị, chưa được bảo vệ bằng quy tắc máy chủ. Không cấp máy nhân viên quyền chủ cửa hàng khi chưa hoàn tất phần máy chủ.
- Firestore SDK đã thêm vào dự án, nhưng chưa triển khai đồng bộ đơn hàng/kho/chi phí hoặc quy tắc bảo mật hoàn chỉnh.
- Trước khi đổi điện thoại, cập nhật hoặc gỡ ứng dụng, hãy xuất tệp sao lưu JSON.

CÁCH TẠO APK BẰNG GITHUB
1. Giải nén gói này và chép toàn bộ nội dung vào repository Donuongembeer, cho phép ghi đè các tệp cũ.
2. Commit lên nhánh main.
3. Mở Actions, chọn workflow “Xây dựng ứng dụng Android”.
4. Chờ dấu tích xanh; mở lần chạy đó, tải tệp trong mục Artifacts.
5. Cài APK lên điện thoại để kiểm tra giao diện và đăng nhập OTP.
