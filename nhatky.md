# NHẬT KÝ THỰC HIỆN BÀI TẬP SỐ 2

**Tên bài:** Vibe coding ứng dụng Android với AI Studio  
**Học phần:** Phát triển ứng dụng trên thiết bị di động (Android)  
**Mã học phần:** TEE0419

- **Sinh viên:** Nguyễn Văn Tuân
- **MSSV:** K235480106075
- **Lớp:** K59KTP.K01
- **Tên ứng dụng:** Ví Sinh Viên
- **Công cụ hỗ trợ xây dựng prompt:** Claude
- **Công cụ sinh mã nguồn:** Antigravity
- **Repository Public:** https://github.com/k235480106075/baitap

> Nhật ký được cập nhật theo prompt, ảnh chụp màn hình và log Git đã cung cấp. Các công đoạn chưa có ảnh minh chứng được ghi rõ để bổ sung sau.

## 1. Ý tưởng ban đầu và yêu cầu đặt ra

Ý tưởng ban đầu là xây dựng ứng dụng **Ví Sinh Viên** để giúp sinh viên quản lý các khoản thu, chi cá nhân. Ứng dụng sử dụng tiếng Việt, đơn vị tiền là đồng Việt Nam và hoạt động offline, không cần đăng nhập hoặc API key.

Các yêu cầu chính:

- Trang chủ hiển thị số dư, tổng thu/chi trong tháng, thanh hạn mức và 5 giao dịch gần nhất.
- Thêm/sửa giao dịch thu hoặc chi, gồm số tiền, danh mục, ngày và ghi chú.
- Lịch sử giao dịch theo ngày, lọc theo tháng, sửa và xóa có xác nhận.
- Thống kê chi tiêu theo danh mục và so sánh tổng thu với tổng chi.
- Cài đặt hạn mức chi tiêu theo tháng, cảnh báo tại các mốc 80% và 100%.
- Có thể chụp ảnh hóa đơn cho khoản chi; ảnh được lưu trong bộ nhớ ứng dụng.
- Sử dụng Kotlin, Jetpack Compose (Material 3) và Room.

## 2. Quá trình trao đổi với AI và prompt cuối cùng

Em sử dụng **Claude** để hỗ trợ xây dựng nội dung prompt. Sau đó, em sử dụng **Antigravity** làm công cụ sinh mã nguồn cho ứng dụng Android.

### Prompt cuối cùng

Dưới đây là nội dung prompt được cung cấp:

```text
Tạo ứng dụng Android tên "Ví Sinh Viên" bằng Kotlin, Jetpack Compose (Material 3), Room.
Chạy offline, không đăng nhập, không dùng Gemini API hay API key.
Giao diện tiếng Việt, tiền VND (vd: 35.000 đ), ngày dd/MM/yyyy.
Màu chủ đạo xanh lá; thu màu xanh, chi màu đỏ.

MÀN HÌNH (thanh điều hướng dưới: Trang chủ, Lịch sử, Thống kê, Cài đặt)
1. Trang chủ: số dư, tổng thu/chi tháng này, thanh hạn mức,
   5 giao dịch gần nhất, nút + để thêm.
2. Thêm/Sửa: chọn Thu/Chi, số tiền, danh mục, ngày, ghi chú.
3. Lịch sử: nhóm theo ngày, lọc theo tháng, chạm để sửa,
   vuốt để xóa (hỏi xác nhận).
4. Thống kê: biểu đồ chi theo danh mục, so sánh tổng thu và chi.
5. Cài đặt: đặt hạn mức chi mỗi tháng.

DANH MỤC
Chi: Ăn uống, Đi lại, Học tập, Nhà trọ, Giải trí, Khác.
Thu: Gia đình gửi, Làm thêm, Học bổng, Khác.

ẢNH (chỉ khoản Chi, không bắt buộc)
- Nút chụp ảnh mở camera hệ thống (TakePicture + FileProvider).
- Xem trước, chụp lại hoặc xóa ảnh.
- Lưu ảnh trong bộ nhớ riêng của app, Room chỉ lưu đường dẫn.
- Lịch sử hiện ảnh nhỏ, chạm vào để xem lớn.
- Xóa giao dịch hoặc bỏ ảnh thì xóa file.

QUY TẮC
- Số dư = tổng thu - tổng chi.
- Số tiền > 0 và đã chọn danh mục mới được lưu.
- Thanh hạn mức: <80% xanh, từ 80% vàng, từ 100% đỏ.
- Khi lưu khoản chi trong tháng làm tổng chi đạt 80% hoặc 100%
  hạn mức: hiện hộp thoại cảnh báo, ghi số đã chi và số còn lại/vượt.
- Chưa đặt hạn mức thì không cảnh báo.

Viết kèm README.md: tên app, ý tưởng, chức năng,
tác giả Nguyễn Văn Tuân, MSSV K235480106075, lớp [K59KTP.K01].
```

**Ảnh minh chứng trao đổi với Claude:** <img width="1920" height="1032" alt="01-y-tuong-prompt png" src="https://github.com/user-attachments/assets/d3d2b54b-2109-4dd8-88c4-91e4cb3bd21f" />


**Ảnh minh chứng sinh code bằng Antigravity:**<img width="1920" height="1032" alt="02-sinh-code png" src="https://github.com/user-attachments/assets/c1ac0ff6-daf3-415b-bc13-cf3d897b7175" />
.

## 3. Sinh code, đưa dự án lên GitHub, tải về và biên dịch APK

### 3.1. Sinh mã nguồn

Sử dụng Antigravity để hỗ trợ tạo mã nguồn ứng dụng Android theo prompt ở mục 2. Dự án Android nằm trong thư mục con `ViSinhVien/`, bên trong có thư mục `app/`, `gradle/` và các tệp cấu hình Gradle.

### 3.2. Đưa dự án lên GitHub

Repository được sử dụng là:

https://github.com/k235480106075/baitap

Theo kết quả lệnh Git đã cung cấp, commit đầu tiên có mã:

```text
035944f127b177b506a7f416a20bbbe8584843b2
```

Lệnh `git ls-remote origin refs/heads/main` trả về cùng mã SHA với `git rev-parse HEAD`, cho thấy nhánh `main` trên GitHub đã đồng bộ với commit local tại thời điểm kiểm tra.

Ảnh minh chứng repository GitHub:

<img src="images/03-push-github.png" width="600">

### 3.3. Clone hoặc pull mã nguồn về máy

Thư mục làm việc hiện tại là `C:\Users\ThihhwDayy\Downloads\ViSinhVien`. Log cho thấy thư mục này đã được khởi tạo Git và kết nối với repository ở trên.

Chưa có log hoặc ảnh chứng minh thao tác clone/pull riêng, vì vậy em không ghi nhận clone/pull là đã hoàn thành trong nhật ký này. Nếu có thực hiện thao tác đó, cần bổ sung ảnh hoặc log tương ứng.

### 3.4. Mở dự án và biên dịch APK trong Android Studio

Dự án Android cần được mở từ thư mục con `ViSinhVien/`, nơi chứa `settings.gradle.kts` và `app/`.

Ảnh đã gửi cho thấy Android Studio đang mở máy ảo **Medium Phone API 37.0** và ứng dụng đã chạy. Tuy nhiên, chưa có ảnh màn hình riêng hiển thị kết quả `BUILD SUCCESSFUL` hoặc đường dẫn APK. Cần bổ sung ảnh `images/04-android-studio-build.png` nếu có màn hình build thành công.

## 4. Chạy ứng dụng trên máy ảo và ghi nhận giao diện

Ứng dụng đã được mở trên máy ảo **Medium Phone API 37.0** trong Android Studio.

Ảnh trang chủ cho thấy giao diện Ví Sinh Viên, số dư hiện tại, tổng thu/chi tháng, hạn mức và danh sách giao dịch gần nhất:

<img src="images/05-app-chay.png" width="600">

Các ảnh giao diện bổ sung:

**Màn hình thêm khoản chi:** hiển thị loại giao dịch Chi, số tiền 35.000 đ và danh mục Ăn uống đang được chọn.

<img src="images/06-them-khoan-chi.png" width="600">

**Màn hình thêm khoản thu:** hiển thị loại giao dịch Thu, số tiền 35.000 đ và các danh mục thu.

<img src="images/07-them-khoan-thu.png" width="600">

**Màn hình cài đặt hạn mức:** hiển thị hạn mức 100.000 đ và quy tắc màu theo các mốc dưới 80%, từ 80% đến dưới 100%, từ 100% trở lên.

<img src="images/08-cai-dat-han-muc.png" width="600">

### Ghi nhận kiểm thử từ ảnh chụp

Các ảnh hiện có ghi nhận được:

- Ứng dụng mở được trên máy ảo Medium Phone API 37.0.
- Hiển thị trang chủ, số dư và tổng thu/chi trong tháng.
- Có giao diện nhập khoản chi và khoản thu.
- Có giao diện cài đặt hạn mức và hiển thị quy tắc 80%/100%.
- Trang chủ đang hiển thị mức chi 120% hạn mức 100.000 đ, tương ứng đã chi 120.000 đ và vượt 20.000 đ.

Các thao tác lưu/sửa/xóa giao dịch, chụp ảnh hóa đơn, lọc lịch sử, biểu đồ thống kê và việc bật hộp thoại cảnh báo cần được kiểm thử trực tiếp trước khi ghi là đã kiểm thử thành công.

## 5. Kết luận

Qua bài tập, em thực hành xây dựng prompt với Claude, sử dụng Antigravity hỗ trợ sinh mã nguồn và triển khai ứng dụng Android bằng Kotlin, Jetpack Compose và Room. Ứng dụng Ví Sinh Viên hướng đến việc hỗ trợ sinh viên ghi chép thu chi và theo dõi hạn mức chi tiêu cá nhân.

Em tiếp tục bổ sung ảnh minh chứng cho quá trình trao đổi prompt, sinh code và kết quả build APK trước khi hoàn thiện bài nộp.
