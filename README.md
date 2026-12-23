# Mây Tải

Ứng dụng Android tiếng Việt để tải nhạc và video từ liên kết công khai. Yêu cầu Android 10 trở lên.

**[Tải APK mới nhất](https://github.com/VOVANNAM2812/MayTai/releases/latest/download/MayTai-1.1.apk)** · [Các bản phát hành](https://github.com/VOVANNAM2812/MayTai/releases)

## Sử dụng

1. Dán liên kết hoặc chọn Mây Tải trong menu Chia sẻ.
2. Chọn Video hoặc Âm thanh, định dạng và chất lượng ưu tiên.
3. Nhấn Tải xuống và cho phép thông báo để xem tiến trình. Có thể chuyển ứng dụng hoặc tắt màn hình. Tệp được lưu vào `Download/Mây Tải`.

Bộ tải có trình trích xuất cho YouTube, Facebook, TikTok, Instagram, SoundCloud, X, Vimeo và link trực tiếp. Khả năng tải phụ thuộc vào từng trang và quyền truy cập. Chỉ tải nội dung bạn có quyền lưu.

## Kiểm thử bản 1.1

Đã cài cập nhật từ 1.0 trên máy ảo Pixel 9 Android 16 x86_64. Các tệp mẫu được tạo và phục vụ qua HTTP nội bộ.

- Video MP4 35 giây tải xong khi màn hình tắt, SHA-256 khớp bản gốc.
- Tách MP3 192 kbps từ video khi màn hình tắt.
- Tải nhạc MP3 10 phút và chuyển mã ở 192 kbps khi về màn hình chính. Đã kiểm tra thông báo tiến trình và giải mã toàn bộ tệp đầu ra.

Thanh tải phản ánh số byte của luồng hiện tại. Với video có hình và tiếng tải riêng, phần trăm có thể bắt đầu lại cho luồng tiếp theo. Khi chưa biết tổng dung lượng hoặc thời lượng, ứng dụng hiển thị số byte hoặc thời gian đã xử lý. Không buộc dừng ứng dụng khi đang tải.

Chưa kiểm thử từng nền tảng hoặc điện thoại ARM thật. Mỗi lần tải xử lý một mục.

## Biên dịch

Dùng Android SDK 36, JDK 25 và Gradle 9.2.0. Đặt ANDROID_HOME trỏ đến Android SDK và chạy `gradle assembleDebug`. APK nằm trong `build/outputs/apk/debug/`.

Để ký bản riêng, dùng kho khóa PKCS12 của bạn tên `may.p12`, alias `may` và biến môi trường `KEYPASS`. Chạy `gradle assembleRelease`. Không đưa khóa hoặc mật khẩu lên GitHub.

## Thành phần

- Giao diện Java Android, tích hợp Python và FFmpeg qua [youtubedl-android 0.18.1](https://github.com/yausername/youtubedl-android).
- [yt-dlp 2026.12.12](https://github.com/yt-dlp/yt-dlp/releases/tag/2026.12.12) trong `src/main/res/raw/ytdlp`. Xem [giấy phép thành phần bên thứ ba](https://github.com/yt-dlp/yt-dlp/blob/2026.12.12/THIRD_PARTY_LICENSES.txt).
