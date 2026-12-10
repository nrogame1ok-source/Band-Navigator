# Band Navigator (prototype 0.1)

Ứng dụng Android mẫu chuyển tiếp thông báo điều hướng Google Maps thành thông báo của Band Navigator. Huawei Health có thể phản chiếu thông báo này lên Huawei Band 11 nếu ứng dụng/firmware hỗ trợ.

## Tải APK
Mỗi lần có thay đổi trên nhánh `main`, GitHub Actions tự build APK debug. Mở tab **Actions** → chọn lần chạy mới nhất **Build Android APK** → phần **Artifacts** → tải `Band-Navigator-debug-apk`. Giải nén ZIP để lấy `app-debug.apk`.

## Cách cài và thử
1. Cài APK trên điện thoại Android.
2. Mở Band Navigator, bấm **CẤP QUYỀN ĐỌC THÔNG BÁO**.
3. Trong cài đặt Android, bật quyền cho Band Navigator.
4. Mở Huawei Health → thiết bị Band 11 → Thông báo; bật cho phép thông báo từ Band Navigator nếu có mục này.
5. Mở Google Maps và bắt đầu điều hướng để thử.

## Giới hạn quan trọng
- Đây là bản thử nghiệm chuyển tiếp nội dung thông báo, không phải bản đồ trực tiếp trên vòng tay.
- Nội dung phụ thuộc những gì Google Maps gửi trong notification; app không tự truy cập tuyến đường hoặc vị trí trong Maps.
- Phải kiểm tra thực tế xem Huawei Band 11/Huawei Health có nhận thông báo từ ứng dụng bên thứ ba hay không.
- Android/iQOO có thể giới hạn chạy nền; nếu bị dừng, cho phép chạy nền/tự khởi động và bỏ hạn chế pin cho Band Navigator.
- App xử lý thông báo ngay trên điện thoại, không gửi dữ liệu lên máy chủ.
