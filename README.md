# Đồ Nướng Em Beer — Bộ dự án đóng gói APK (Capacitor + GitHub Actions)

## Cách dùng nhanh nhất (không cần cài Android Studio trên máy)
1. Tải file ZIP dự án này về và giải nén.
2. Tạo repository mới (hoặc mở repo `Hehehe-T` trên GitHub).
3. Đẩy toàn bộ nội dung bên trong thư mục `do-nuong-em-beer-apk` lên nhánh `main` (đảm bảo có `.github/workflows/build.yml`, `package.json`, `capacitor.config.json`, `www/index.html`).
4. Vào tab **Actions** trên GitHub -> chọn **Build Đồ nướng em Beer APK** -> bấm **Run workflow** (nếu chưa tự chạy).
5. Chờ build xong, vào mục **Artifacts** -> tải **Do-nuong-em-Beer-APK** -> giải nén lấy `app-debug.apk` và cài lên điện thoại Android.
