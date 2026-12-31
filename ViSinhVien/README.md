# Ví Sinh Viên

Ứng dụng Android quản lý thu chi cá nhân dành cho sinh viên, chạy **hoàn toàn offline**, không cần đăng nhập, không sử dụng API bên thứ ba hay API key.

---

## Ý tưởng

Sinh viên thường có nguồn tiền hàng tháng cố định từ gia đình gửi, làm thêm hoặc học bổng, nhưng rất dễ chi tiêu vượt kế hoạch cho ăn uống, đi lại, nhà trọ và giải trí. **Ví Sinh Viên** giúp ghi chép nhanh các khoản thu/chi hàng ngày ngay trên điện thoại, lưu lại ảnh hóa đơn cho các khoản chi, theo dõi hạn mức chi tiêu theo tháng và cảnh báo kịp thời khi chạm mốc **80%** hoặc **100%** hạn mức.

Mọi dữ liệu (giao dịch, hạn mức, ảnh hóa đơn) đều được lưu cục bộ trên thiết bị để đảm bảo riêng tư và sử dụng được ngay cả khi không có mạng.

---

## Chức năng chính

1. **Trang chủ**
   - Hiển thị **số dư hiện tại** (`Tổng thu - Tổng chi`).
   - Hiển thị **tổng thu** và **tổng chi** trong tháng hiện tại.
   - **Thanh hạn mức chi tiêu tháng**:
     - Xanh lá: dưới 80%.
     - Vàng: từ 80% đến dưới 100%.
     - Đỏ: từ 100% trở lên.
   - Danh sách **5 giao dịch gần nhất** (có thể chạm để sửa hoặc xem ảnh hóa đơn).
   - Nút **+** (FAB) để thêm giao dịch mới nhanh chóng.

2. **Thêm / Sửa giao dịch**
   - Chọn loại giao dịch: **Thu** (màu xanh) hoặc **Chi** (màu đỏ).
   - Nhập số tiền (VND, hiển thị định dạng kiểu `35.000 đ`) kèm các mốc gợi ý nhanh.
   - Chọn danh mục theo loại:
     - **Chi:** Ăn uống, Đi lại, Học tập, Nhà trọ, Giải trí, Khác.
     - **Thu:** Gia đình gửi, Làm thêm, Học bổng, Khác.
   - Chọn ngày bằng DatePicker (hiển thị định dạng `dd/MM/yyyy`) và thêm ghi chú (không bắt buộc).
   - **Ảnh hóa đơn (chỉ dành cho khoản Chi, không bắt buộc):**
     - Mở camera hệ thống qua `ActivityResultContracts.TakePicture` + `FileProvider`.
     - Xem trước ảnh, **Chụp lại** hoặc **Xóa ảnh**.
     - Tự động xoay đúng hướng EXIF, nén JPEG và lưu trong bộ nhớ riêng của ứng dụng (`filesDir/receipts`); Room chỉ lưu đường dẫn file.
     - Tự động xóa file ảnh khi xóa giao dịch, bỏ ảnh, chụp lại hoặc chuyển khoản Chi thành Thu.
   - Kiểm tra hợp lệ: chỉ cho phép lưu khi **số tiền > 0** và **đã chọn danh mục**.
   - **Cảnh báo hạn mức:** nếu đã đặt hạn mức tháng và khi lưu khoản Chi khiến tổng chi trong tháng đạt **80%** hoặc **100%**, ứng dụng hiển thị hộp thoại cảnh báo ghi rõ **tổng đã chi** và **số còn lại / vượt hạn mức**. Nếu chưa đặt hạn mức thì không cảnh báo.

3. **Lịch sử giao dịch**
   - Lọc giao dịch theo **tháng** và theo loại (**Tất cả / Thu / Chi**).
   - Nhóm giao dịch **theo ngày** kèm chênh lệch thu/chi trong ngày.
   - Hiển thị **ảnh nhỏ (thumbnail)** cho khoản Chi có đính kèm hóa đơn; chạm vào ảnh để xem **phóng to toàn màn hình** (hỗ trợ kéo/phóng to bằng hai ngón).
   - Chạm vào giao dịch để **chỉnh sửa**.
   - **Vuốt sang trái để xóa** (có hộp thoại xác nhận trước khi xóa cả bản ghi và file ảnh).

4. **Thống kê**
   - Chọn tháng cần xem thống kê.
   - **Biểu đồ cột** so sánh **Tổng thu** và **Tổng chi** kèm số dư/thiếu trong tháng.
   - **Biểu đồ tròn (Donut)** phân bổ **chi tiêu theo danh mục** kèm tỷ lệ phần trăm và thanh tiến trình chi tiết.

5. **Cài đặt**
   - Đặt hoặc xóa **hạn mức chi mỗi tháng** (có các mức gợi ý nhanh: 1tr, 2tr, 3tr, 4tr, 5tr).
   - Xem giải thích quy tắc cảnh báo hạn mức và thông tin ứng dụng.

---

## Công nghệ sử dụng

- **Ngôn ngữ:** Kotlin
- **Giao diện:** Jetpack Compose, Material 3 (Navigation Compose, Canvas Charts)
- **Lưu trữ cục bộ:** Room Database (SQLite), SharedPreferences (hạn mức tháng)
- **Camera & ảnh:** `ActivityResultContracts.TakePicture`, `FileProvider`, `ExifInterface`, lưu file nội bộ (`filesDir/receipts`)
- **Kiến trúc:** MVVM + Repository + `StateFlow` / Coroutines
- **Offline hoàn toàn:** Không khai báo quyền `INTERNET`, không đăng nhập, không dùng API key.

---

## Cách mở và chạy dự án

1. Mở thư mục `ViSinhVien` bằng **Android Studio** (Hedgehog/Iguana/Jellyfish/Ladybug trở lên).
2. Đợi Android Studio đồng bộ Gradle (JDK 17 trở lên, Android SDK 35, `minSdk 26`).
3. Chọn thiết bị ảo (Emulator) hoặc điện thoại Android thật, sau đó bấm **Run** (`Shift + F10`).

Hoặc build / chạy unit test bằng dòng lệnh:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

---

## Thông tin tác giả

- **Họ và tên:** Nguyễn Văn Tuân
- **MSSV:** K235480106075
- **Lớp:** [ĐIỀN LỚP]
