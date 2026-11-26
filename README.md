# Quản Lý Nhân Sự Công Ty Đức Tú

Ứng dụng desktop Java Swing quản lý nhân sự theo mô hình Model - View, hỗ trợ phân cấp theo phòng ban, theo dõi lịch sử chức vụ, tính ngày công và tìm kiếm thời gian thực.

## 1. Cấu Trúc Dự Án

- **Gói `model`:**
  - `Person`: Lớp cơ sở chứa họ tên, ngày sinh, số điện thoại, quê quán, giới tính.
  - `NhanVien`: Mở rộng từ `Person`, quản lý mã NV, trạng thái, vị trí, ngày vào làm, ngày công, danh sách bằng cấp (`TrinhDo`) và lịch sử chức vụ (`ChucVu`).
  - `PhongBan`: Quản lý tên phòng, mã trưởng phòng và danh sách nhân viên.
  - `ChucVu`: Thông tin chức vụ, ngày nhận và ngày kết thúc.
  - `TrinhDo`: Quản lý bằng cấp và ngày đạt.
  - `NgayCong`: Tính tỷ lệ % hoàn thành và phân loại ngày công.
- **Gói `view`:**
  - `GUI`: Cửa sổ chính (`JFrame`), tích hợp quản lý phòng ban, bảng nhân viên, tính ngày công và menu chức năng.
  - `GUINhanVien`: Hộp thoại modal (`JDialog`) quản lý hồ sơ chi tiết (thông tin cá nhân, trình độ học vấn, lịch sử chức vụ).
  - `TimKiemNhanVienDialog`: Hộp thoại tìm kiếm nâng cao theo nhiều tiêu chí, hỗ trợ lọc theo khoảng giá trị.
  - `CalendarDateField`: Component chọn ngày tháng có lịch trực quan.
  - `UITheme` & `ModernButtonUI`: Tùy biến giao diện hiện đại, màu sắc trạng thái và styling đồng bộ.

## 2. 10 Tính Năng Nổi Bật

1. **Quản lý phòng ban:** Xem danh sách, thêm, sửa, xóa; tự động đếm số lượng nhân viên từng phòng và toàn công ty.
2. **Quản lý nhân viên theo phòng ban:** Hiển thị danh sách nhân viên đồng bộ khi chuyển phòng ban.
3. **Lịch sử chức vụ & Tự động cập nhật vị trí:** Khi thêm chức vụ mới, hệ thống tự động điền ngày kết thúc cho chức vụ trước đó và cập nhật vị trí công tác hiện tại.
4. **Tính ngày công & Phân loại tự động:** Tính tỷ lệ % hoàn thành theo số ngày chuẩn (mặc định 26), tự động xếp loại: *Xuất sắc (>=100%), Giỏi (>=90%), Khá (>=75%), Trung bình (>=50%), Kém (<50%)*.
5. **Tìm kiếm nâng cao thời gian thực:** Lọc theo 7 tiêu chí (Họ tên, Mã NV, Trạng thái, Vị trí, Tuổi, Giới tính, Thâm niên); hỗ trợ lọc theo khoảng số (VD: `20-30`).
6. **Sắp xếp thông minh & Khóa cấu trúc bảng:** Cho phép click tiêu đề cột để sắp xếp (hỗ trợ sắp xếp ngày tháng chuẩn qua `Comparator`), khóa kéo thả tiêu đề cột.
7. **Chỉnh sửa trực tiếp trên bảng (Inline-Editing):** Sửa nhanh các ô dữ liệu (cột 0-6), nhúng `JComboBox` cho Giới tính và Trạng thái.
8. **Chuyển nhanh sang lịch sử vị trí:** Click đúp cột Vị trí mở ngay hồ sơ và chuyển đến tab Lịch sử chức vụ.
9. **Menu chuột phải thông minh:** Giữ nguyên vùng chọn nhiều dòng khi click chuột phải, cung cấp menu thao tác nhanh: sửa ô, sửa trạng thái hàng loạt, mở hồ sơ, xóa.
10. **Chỉnh sửa trạng thái hàng loạt (Bulk-Editing):** Cập nhật trạng thái đồng loạt cho các nhân viên được chọn, bảo toàn thứ tự dòng khi bảng đang sắp xếp.

## 3. Khởi Chạy Ứng Dụng

- **Yêu cầu:** JDK 17 trở lên.
- **Main Class:** `view.GUI`.
- Chạy trực tiếp trong IDE (Eclipse, IntelliJ IDEA, VS Code) hoặc biên dịch chạy qua `javac` / `java`.
