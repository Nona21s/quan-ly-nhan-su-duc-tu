# Hướng Dẫn Code: GUINhanVien.java

Lớp `GUINhanVien.java` là hộp thoại `JDialog` dạng Modal, quản lý hồ sơ chi tiết nhân viên với 3 tab: **Thông tin cá nhân**, **Trình độ học vấn**, và **Lịch sử chức vụ**.

---

## 1. Khởi Tạo Modal JDialog & Điều Hướng Tab
```java
public class GUINhanVien extends JDialog {
    private final JTabbedPane tabs = new JTabbedPane();
    private final NhanVien nhanVien;
    private final Runnable onSaved;

    public GUINhanVien(Window owner, NhanVien nhanVien, SimpleDateFormat dateFormat, Runnable onSaved) {
        super(owner, "Hồ sơ nhân viên - " + nhanVien.getFullName(),
              Dialog.ModalityType.APPLICATION_MODAL);
        this.nhanVien = nhanVien;
        this.dateFormat = dateFormat;
        this.onSaved = onSaved;
        nhanVien.capNhatViTriTheoChucVuHienTai();
        buildInterface();
    }

    // Nhảy trực tiếp đến tab chỉ định (VD: Tab 2 - Lịch sử chức vụ)
    public void setSelectedTab(int index) {
        if (index >= 0 && index < tabs.getTabCount()) {
            tabs.setSelectedIndex(index);
        }
    }
}
```

---

## 2. Tab Thông Tin Cá Nhân
Sử dụng `GridLayout` kết hợp `CalendarDateField` cho trường ngày sinh và ngày vào làm; khóa ô Vị trí vì vị trí phụ thuộc vào lịch sử chức vụ:
```java
private JPanel createBasicInfoPanel() {
    JPanel form = new JPanel(new GridLayout(9, 2, 8, 8));
    addField(form, "Mã nhân viên:", idField);
    addField(form, "Họ tên:", nameField);
    addField(form, "Ngày sinh (dd/MM/yyyy):", birthDateField);
    addField(form, "Ngày vào làm (dd/MM/yyyy):", hireDateField);
    addField(form, "Số điện thoại:", phoneField);
    addField(form, "Quê quán:", queQuanField);
    addField(form, "Giới tính:", genderBox);
    addField(form, "Trạng thái:", statusBox);
    addField(form, "Vị trí hiện tại:", positionField);
    positionField.setEditable(false); // Không sửa tay
    return form;
}
```

---

## 3. Lưu Thông Tin & Kích Hoạt Callback
Khi người dùng bấm **Lưu hồ sơ**, thông tin cơ bản được kiểm tra hợp lệ, gán vào đối tượng `NhanVien`, đóng hộp thoại và kích hoạt `onSaved` để màn hình chính cập nhật lại:
```java
private void saveBasicInfo() {
    if (idField.getText().trim().isEmpty() || nameField.getText().trim().isEmpty()) {
        showError("Mã nhân viên và họ tên không được để trống.");
        return;
    }
    nhanVien.setID(idField.getText().trim());
    nhanVien.setFullName(nameField.getText().trim());
    nhanVien.setBirthDate(birthDateField.getDate());
    nhanVien.setNgayVaoLam(hireDateField.getDate());
    nhanVien.setSoDT(phoneField.getText().trim());
    nhanVien.setQueQuan(queQuanField.getText().trim());
    nhanVien.setGioiTinh(genderBox.getSelectedIndex() == 0);
    nhanVien.setTrangThai((String) statusBox.getSelectedItem());
    dispose();
    if (onSaved != null) {
        onSaved.run();
    }
}
```

---

## 4. Quản Lý Chức Vụ & Tự Động Kết Thúc Chức Vụ Cũ
Khi thêm chức vụ mới (`row < 0`), phương thức `themChucVu` trong `NhanVien` kiểm tra trùng lặp và tự động cập nhật ngày kết thúc cho chức vụ trước đó:
```java
private void editChucVu(int row) {
    ...
    ChucVu candidate = new ChucVu(nameField.getText().trim(), start, end);
    if (row < 0) {
        List<ChucVu> history = nhanVien.getLichSuChucVu();
        ChucVu previousOpen = history.isEmpty() ? null : history.get(history.size() - 1);
        nhanVien.themChucVu(candidate); // Tự chốt ngày kết thúc cho previousOpen nếu còn mở
        if (previousOpen != null && previousOpen.getNgayKetthuc() != null) {
            chucVuModel.setValueAt(formatDate(previousOpen.getNgayKetthuc()), history.size() - 2, 2);
        }
        chucVuModel.addRow(new Object[] { candidate.getTenChucVu(), formatDate(start), formatDate(end) });
    } else {
        nhanVien.validateChucVu(candidate, current);
        current.setTenChucVu(candidate.getTenChucVu());
        current.setNgayNhan(start);
        current.setNgayKetthuc(end);
        chucVuModel.setValueAt(current.getTenChucVu(), row, 0);
        chucVuModel.setValueAt(formatDate(start), row, 1);
        chucVuModel.setValueAt(formatDate(end), row, 2);
    }
    nhanVien.capNhatViTriTheoChucVuHienTai();
    positionField.setText(value(nhanVien.getViTri()));
}
```

---

## 5. Đệ Quy Định Dạng Giao Diện
Quét đệ quy toàn bộ các component con để áp dụng giao diện nhất quán qua `UITheme`:
```java
private void styleComponents(Container container) {
    container.setBackground(BACKGROUND);
    for (Component component : container.getComponents()) {
        component.setFont(APP_FONT);
        if (component instanceof JButton button) {
            UITheme.styleButton(button);
        } else if (component instanceof JTextField field) {
            UITheme.styleTextField(field);
        } else if (component instanceof JTable table) {
            UITheme.styleTable(table);
        }
        if (component instanceof Container child) {
            styleComponents(child);
        }
    }
}
```
