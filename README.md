# Ví Sinh Viên

Ứng dụng Android hỗ trợ sinh viên ghi chép thu chi cá nhân, theo dõi số dư và kiểm soát hạn mức chi tiêu theo tháng. Ứng dụng hướng đến việc sử dụng offline, không yêu cầu đăng nhập.

## Thông tin bài tập

- **Học phần:** Phát triển ứng dụng trên thiết bị di động (Android)
- **Mã học phần:** TEE0419
- **Bài tập:** Bài tập số 2 – Vibe coding ứng dụng Android với AI Studio
- **Sinh viên:** Nguyễn Văn Tuân
- **MSSV:** K235480106075
- **Lớp:** K59KTP.K01
- **Công cụ hỗ trợ xây dựng prompt:** Claude
- **Công cụ sinh mã nguồn:** Antigravity
- **Repository GitHub Public:** https://github.com/k235480106075/baitap

## Ý tưởng

Sinh viên có các khoản thu như tiền gia đình gửi, làm thêm, học bổng và các khoản chi như ăn uống, đi lại, học tập, nhà trọ. Ví Sinh Viên giúp ghi lại các giao dịch, xem số dư, theo dõi chi tiêu và nhận biết khi gần hoặc vượt hạn mức tháng.

## Chức năng chính

- Trang chủ hiển thị số dư, tổng thu/chi tháng, hạn mức và 5 giao dịch gần nhất.
- Thêm và sửa giao dịch thu/chi; hỗ trợ ghi số tiền, danh mục, ngày và ghi chú.
- Lịch sử giao dịch theo ngày, lọc theo tháng, sửa và xóa giao dịch.
- Thống kê chi tiêu theo danh mục và so sánh tổng thu với tổng chi.
- Cài đặt hạn mức chi tiêu hằng tháng, hiển thị các ngưỡng 80% và 100%.
- Chụp ảnh hóa đơn cho khoản chi (không bắt buộc), lưu ảnh cục bộ.

## Công nghệ

- Kotlin
- Jetpack Compose và Material 3
- Room (SQLite)
- Ứng dụng chạy offline, không yêu cầu đăng nhập hoặc API key.

## Cấu trúc repository

- `README.md`: giới thiệu ứng dụng.
- `nhatky.md`: nhật ký thực hiện bài tập.
- `images/`: ảnh minh chứng quá trình thực hiện và giao diện ứng dụng.
- `ViSinhVien/`: thư mục dự án Android chứa `app/`, `gradle/` và các tệp cấu hình Gradle.

## Mở dự án

Mở thư mục con `ViSinhVien/` trong Android Studio (thư mục chứa `settings.gradle.kts` và `app/`), chờ Gradle đồng bộ, sau đó chọn máy ảo hoặc kết nối điện thoại Android để chạy ứng dụng.

## Tác giả

**Nguyễn Văn Tuân**  
MSSV: **K235480106075**  
Lớp: **K59KTP.K01**
