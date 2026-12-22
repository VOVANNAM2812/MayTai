# Mây Tải

Ứng dụng Android tiếng Việt để tải nhạc và video từ liên kết công khai. Yêu cầu Android 10 trở lên.

**[Tải APK mới nhất](https://github.com/VOVANNAM2812/MayTai/releases/latest/download/MayTai-1.0.apk)** · [Các bản phát hành](https://github.com/VOVANNAM2812/MayTai/releases)

## Sử dụng

1. Dán liên kết hoặc chọn Mây Tải trong menu Chia sẻ.
2. Chọn Video hoặc Âm thanh, định dạng và chất lượng ưu tiên.
3. Nhấn Tải xuống và giữ ứng dụng mở. Tệp được lưu vào `Download/Mây Tải`.

Bộ tải có trình trích xuất cho YouTube, Facebook, TikTok, Instagram, SoundCloud, X, Vimeo và link trực tiếp. Khả năng tải phụ thuộc vào từng trang và quyền truy cập. Chỉ tải nội dung bạn có quyền lưu.

## Trạng thái bản 1.0

Đã kiểm tra chữ ký APK và thử tải, chuyển đổi tệp mẫu trên Windows. Chưa kiểm thử trên thiết bị Android hay xác nhận từng trang. Mỗi lần tải xử lý một mục.

## Biên dịch

Dùng Android SDK 36, JDK 25 và Gradle 9.2.0. Đặt ANDROID_HOME trỏ đến Android SDK và chạy `gradle assembleDebug`. APK nằm trong `build/outputs/apk/debug/`.

Để ký bản riêng, dùng kho khóa PKCS12 của bạn tên `may.p12`, alias `may` và biến môi trường `KEYPASS`. Chạy `gradle assembleRelease`. Không đưa khóa hoặc mật khẩu lên GitHub.

## Thành phần

- Giao diện Java Android, tích hợp Python và FFmpeg qua [youtubedl-android 0.18.1](https://github.com/yausername/youtubedl-android).
- [yt-dlp 2026.12.12](https://github.com/yt-dlp/yt-dlp/releases/tag/2026.12.12) trong `src/main/res/raw/ytdlp`. Xem [giấy phép thành phần bên thứ ba](https://github.com/yt-dlp/yt-dlp/blob/2026.12.12/THIRD_PARTY_LICENSES.txt).
