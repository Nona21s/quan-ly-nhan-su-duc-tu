# Tổng Quan Ứng Dụng Quản Lý Nhân Sự Công Ty Đức Tú

Tài liệu tóm tắt cấu trúc màn hình, luồng dữ liệu và hướng dẫn sử dụng nhanh hệ thống quản lý nhân sự.

---

## 1. Bố Cục Giao Diện Chính (`GUI.java`)

- **Thanh Menu (JMenuBar):**
  - **Dữ liệu:** Xuất danh sách nhân viên ra console.
  - **Tìm kiếm nhân viên:** Mở hộp thoại tìm kiếm theo tiêu chí đã chọn hoặc hiển thị tất cả.
  - **Trợ giúp:** Xem danh sách 10 tính năng cốt lõi.
- **Cột bên trái:**
  - Danh sách phòng ban (`JList`) kèm thông tin trưởng phòng và số lượng nhân sự.
  - Form thông tin phòng ban (Tên PB, Trưởng phòng, Tổng NV).
  - Các nút: **Lưu**, **Xóa**, **Thêm**, **Nạp dữ liệu mẫu**.
- **Khu vực trung tâm:**
  - Bảng nhân viên (`JTable`) hiển thị 9 cột: Mã NV, Họ tên, Ngày sinh, Ngày vào làm, SĐT, Giới tính, Trạng thái, Vị trí, Ngày công.
  - Thanh thống kê trên cùng: Tổng số nhân viên toàn công ty.
  - Menu ngữ cảnh (chuột phải trên bảng): Chỉnh sửa nhanh, sửa trạng thái hàng loạt, mở hồ sơ, xóa nhân viên.
- **Khu vực phía dưới:**
  - Form nhập thông tin nhân viên (Mã NV, Họ tên, Ngày sinh, Ngày vào làm, SĐT, Quê quán, Giới tính, Trạng thái, Vị trí).
  - Khu vực tính ngày công (Số ngày làm, Số ngày chuẩn 26, kết quả tỷ lệ và xếp loại).
  - Các nút chức năng: **Lưu nhân viên**, **Thêm nhân viên**, **Làm mới**, **Mở hồ sơ**, **Xóa nhân viên**, **Tính ngày công**, **Reset ngày công phòng ban**.

---

## 2. Hướng Dẫn Thao Tác Nhanh

### Bước 1: Khởi tạo dữ liệu thử nghiệm
- Nhấn nút **Nạp dữ liệu mẫu** ở khung phòng ban (hoặc click chuột phải vào vùng trống danh sách phòng ban -> chọn **Tạo dữ liệu mẫu**).
- Hệ thống sẽ sinh 4 phòng ban cùng các nhân viên với dữ liệu ngẫu nhiên.

### Bước 2: Quản lý Phòng Ban
- **Thêm:** Nhấn nút **Thêm**, nhập Tên PB và Mã trưởng phòng, sau đó nhấn **Lưu**.
- **Sửa:** Chọn phòng ban ở danh sách trái, sửa thông tin trong form rồi nhấn **Lưu**.
- **Xóa:** Chọn phòng ban cần xóa rồi nhấn **Xóa**.

### Bước 3: Quản lý Nhân Viên
- **Thêm mới:** Chọn phòng ban đích -> nhập thông tin vào form bên dưới -> nhấn **Thêm nhân viên**.
- **Sửa trực tiếp:** Nhấp đúp vào ô trên bảng (Mã NV, Họ tên, Ngày sinh, Ngày vào làm, SĐT, Giới tính, Trạng thái) để sửa và nhấn Enter.
- **Mở hồ sơ chi tiết:** Chọn nhân viên và nhấn **Mở hồ sơ** (hoặc click phải -> **Mở hồ sơ nhân viên**). Trong cửa sổ hồ sơ có 3 tab: *Thông tin cá nhân*, *Trình độ học vấn*, *Lịch sử chức vụ*.
- **Tính ngày công:** Chọn nhân viên trên bảng -> nhập số ngày đã làm -> nhấn **Tính ngày công**.
- **Sửa trạng thái hàng loạt:** Giữ `Ctrl` hoặc kéo chuột chọn nhiều nhân viên -> click phải chọn **Chỉnh sửa trạng thái hàng loạt** -> chọn trạng thái mới.

### Bước 4: Tìm Kiếm Nâng Cao
- Chọn phòng ban cần tra cứu trên danh sách.
- Vào menu **Tìm kiếm nhân viên** -> chọn tiêu chí (hoặc chọn **Hiển thị tất cả**).
- Hộp thoại tìm kiếm cho phép lọc thời gian thực khi gõ phím.
- Với tiêu chí **Tuổi** hoặc **Thâm niên**, hỗ trợ cú pháp khoảng (ví dụ: `25-35`).
- Kết quả lọc và tổng số lượng thỏa mãn được hiển thị ngay tại góc cửa sổ.
