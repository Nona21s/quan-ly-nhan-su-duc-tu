# Hướng Dẫn Code: TimKiemNhanVienDialog.java

Lớp `TimKiemNhanVienDialog.java` là hộp thoại `JDialog` dạng Non-Modal, cung cấp công cụ lọc và tìm kiếm nhân viên thời gian thực trên phòng ban đang được chọn.

---

## 1. Khởi Tạo Hộp Thoại Non-Modal
```java
public TimKiemNhanVienDialog(Window owner, PhongBan phongBan, SimpleDateFormat dateFormat,
                             String initialCriterion, Runnable onChanged) {
    super(owner, "Tìm kiếm nhân viên - " + (phongBan == null ? "" : phongBan.getTenPB()),
          Dialog.ModalityType.MODELESS);
    this.phongBan = phongBan;
    this.dateFormat = dateFormat;
    this.onChanged = onChanged;
    buildInterface();
}
```
- Sử dụng `Dialog.ModalityType.MODELESS`: Cho phép người dùng vừa tương tác với hộp thoại tìm kiếm vừa xem màn hình chính.

---

## 2. Giao Diện Bộ Lọc Linh Hoạt (`CardLayout`)
Cung cấp 7 tiêu chí tìm kiếm: Họ tên, Mã nhân viên, Trạng thái, Vị trí, Tuổi, Giới tính, Thâm niên. Dùng `CardLayout` để chuyển đổi giữa `JTextField` (cho chuỗi, số) và `JComboBox` (cho Giới tính):
```java
criterionBox.addActionListener(event -> {
    String selected = (String) criterionBox.getSelectedItem();
    if ("Giới tính".equals(selected)) {
        filterValueLayout.show(filterValuePanel, "gender");
    } else {
        filterValueLayout.show(filterValuePanel, "text");
    }
    applyFilter();
});
```

---

## 3. Lắng Nghe Sự Kiện & Lọc Thời Gian Thực (`DocumentListener`)
Lọc dữ liệu ngay khi người dùng nhập hoặc xóa ký tự trên trường tìm kiếm:
```java
valueField.getDocument().addDocumentListener(new DocumentListener() {
    @Override
    public void insertUpdate(DocumentEvent e) { applyFilter(); }
    @Override
    public void removeUpdate(DocumentEvent e) { applyFilter(); }
    @Override
    public void changedUpdate(DocumentEvent e) { applyFilter(); }
});
```

---

## 4. Thuật Toán Lọc & Hỗ Trợ Khoảng Số
- **Tìm kiếm chuỗi:** So sánh không phân biệt hoa thường (`toLowerCase().contains(...)`).
- **Tìm kiếm số (Tuổi, Thâm niên):** Hỗ trợ tìm số chính xác hoặc khoảng số `min-max` (VD: `25-35`):
```java
private boolean matchesAgeOrSeniority(int number, String filter) {
    if (filter == null || filter.trim().isEmpty()) return true;
    try {
        if (filter.contains("-")) {
            String[] parts = filter.split("-", -1);
            if (parts.length != 2) return false;
            int min = Integer.parseInt(parts[0].trim());
            int max = Integer.parseInt(parts[1].trim());
            return min >= 0 && max >= min && number >= min && number <= max;
        }
        return number == Integer.parseInt(filter.trim());
    } catch (NumberFormatException exception) {
        return false;
    }
}
```
Sau mỗi lần lọc, hệ thống tự động cập nhật nhãn số lượng:
```java
ketQuaLocLabel.setText("Số lượng đã lọc: " + displayedEmployees.size());
```

---

## 5. Bảng Dữ Liệu & Đồng Bộ Ngược (Callback `onChanged`)
- Bảng hỗ trợ sắp xếp qua `TableRowSorter` với `Comparator` ngày tháng chuẩn.
- Hỗ trợ chỉnh sửa trực tiếp trên bảng hoặc click chuột phải -> *Chỉnh sửa nhanh ô này*.
- Khi dữ liệu nhân viên được cập nhật từ hộp thoại tìm kiếm, lệnh `onChanged.run()` được gọi để làm mới bảng ở màn hình chính.
