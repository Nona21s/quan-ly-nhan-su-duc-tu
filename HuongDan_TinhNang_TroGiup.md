# Hướng Dẫn Code: 10 Tính Năng Trong Menu Trợ Giúp

Tài liệu giải thích ngắn gọn nguyên lý và đoạn mã nguồn đại diện cho 10 tính năng trong menu **Trợ giúp > Danh sách tính năng** của phần mềm.

---

## 1. Quản lý phòng ban (Xem, thêm, sửa, xóa)
Sử dụng `DefaultListModel<PhongBan>` kết hợp `JList`. Giao diện danh sách hiển thị tên phòng, tên trưởng phòng và số nhân viên qua `CellRenderer`:
```java
private String createPhongBanDisplayText(PhongBan phongBan) {
    return "<html><b>" + phongBan.getTenPB() + "</b><br>Trưởng phòng: "
            + timTenTruongPhong(phongBan) + "<br>Tổng nhân viên: " + demNhanVien(phongBan) + "</html>";
}
```

---

## 2. Quản lý nhân viên (Thống kê toàn công ty & hiển thị theo phòng)
Duyệt qua tất cả phòng ban để cộng dồn số lượng nhân viên và hiển thị lên giao diện:
```java
private void updateTongSoCongTy() {
    int total = 0;
    for (int i = 0; i < phongBanModel.getSize(); i++) {
        total += demNhanVien(phongBanModel.getElementAt(i));
    }
    tongSoCongTyLabel.setText("Tổng số nhân viên toàn công ty: " + total);
}
```

---

## 3. Hồ sơ chi tiết & Tự động chốt ngày kết thúc chức vụ cũ
Khi thêm chức vụ mới (`themChucVu`), nếu chức vụ gần nhất chưa có ngày kết thúc, hệ thống tự động gán ngày nhận chức mới làm ngày kết thúc chức vụ cũ, sau đó cập nhật vị trí hiện tại:
```java
// Trong model/NhanVien.java
public void themChucVu(ChucVu chucVu) {
    ChucVu chucVuCuMo = lichSuChucVu.isEmpty() ? null : lichSuChucVu.get(lichSuChucVu.size() - 1);
    ...
    if (excluded != null) {
        excluded.setNgayKetthuc(chucVu.getNgayNhan());
    }
    lichSuChucVu.add(chucVu);
    capNhatViTriTheoChucVuHienTai();
}
```

---

## 4. Tính ngày công & Phân loại tự động
Tính tỷ lệ % hoàn thành (`soNgayDaLam / soNgayChuan * 100`) và phân loại theo thang điểm:
```java
// Trong model/NgayCong.java
public double tinhPhanTramHoanThanh() {
    return soNgayChuan <= 0 ? 0 : (soNgayDaLam / soNgayChuan * 100);
}

public String getPhanLoai() {
    double tyLe = tinhPhanTramHoanThanh();
    if (tyLe >= 100) return "Xuất sắc";
    if (tyLe >= 90)  return "Giỏi";
    if (tyLe >= 75)  return "Khá";
    if (tyLe >= 50)  return "Trung bình";
    return "Kém";
}
```

---

## 5. Tìm kiếm nâng cao (Hỗ trợ khoảng số & thống kê thời gian thực)
Lọc theo 7 tiêu chí với `DocumentListener`. Tiêu chí Tuổi và Thâm niên hỗ trợ cú pháp khoảng `min-max` (VD: `20-30`):
```java
// Trong view/TimKiemNhanVienDialog.java
if (filter.contains("-")) {
    String[] parts = filter.split("-", -1);
    if (parts.length == 2) {
        int min = Integer.parseInt(parts[0].trim());
        int max = Integer.parseInt(parts[1].trim());
        return min >= 0 && max >= min && number >= min && number <= max;
    }
}
ketQuaLocLabel.setText("Số lượng đã lọc: " + displayedEmployees.size());
```

---

## 6. Sắp xếp thông minh & Cố định cấu trúc bảng
Dùng `TableRowSorter` kết hợp `Comparator` cho 2 cột ngày tháng (dd/MM/yyyy). Khóa kéo thả cột để tránh sai lệch chỉ số:
```java
TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(nhanVienModel);
nhanVienTable.setRowSorter(sorter);
sorter.setComparator(2, dateComparator); // Ngày sinh
sorter.setComparator(3, dateComparator); // Ngày vào làm
nhanVienTable.getTableHeader().setReorderingAllowed(false);
```

---

## 7. Chỉnh sửa trực tiếp trên bảng (Inline-Editing) & JComboBox
Chỉ cho phép sửa các cột 0-6. Nhúng `JComboBox` cho cột Giới tính (5) và Trạng thái (6):
```java
@Override
public boolean isCellEditable(int row, int column) {
    return column <= 6; // Cột 7 (Vị trí) và 8 (Ngày công) không sửa trực tiếp
}

nhanVienTable.getColumnModel().getColumn(5).setCellEditor(new DefaultCellEditor(new JComboBox<>(GIOI_TINH)));
nhanVienTable.getColumnModel().getColumn(6).setCellEditor(new DefaultCellEditor(new JComboBox<>(TRANG_THAI)));
```

---

## 8. Chỉnh sửa nhanh Vị trí (Shortcut nhảy Tab)
Khi chỉnh sửa ô Vị trí (cột 7), phần mềm mở hộp thoại `GUINhanVien` và nhảy thẳng sang tab Lịch sử chức vụ:
```java
case 7: {
    GUINhanVien dialog = new GUINhanVien(this, nv, DATE_FORMAT, this::refreshNhanVienTable);
    dialog.setSelectedTab(2); // Tab index 2: Lịch sử chức vụ
    dialog.setVisible(true);
    break;
}
```

---

## 9. Thao tác chuột phải đa năng (Smart Context Menu)
Nếu chuột phải vào dòng chưa được bôi đen, hệ thống chọn dòng đó; nếu click vào vùng đã bôi đen, giữ nguyên vùng chọn để hỗ trợ thao tác hàng loạt:
```java
private void showNhanVienContextMenu(MouseEvent event, JPopupMenu contextMenu) {
    if (!event.isPopupTrigger()) return;
    int row = nhanVienTable.rowAtPoint(event.getPoint());
    if (row < 0) return;
    if (!nhanVienTable.isRowSelected(row)) {
        nhanVienTable.setRowSelectionInterval(row, row);
    }
    lastClickedRow = row;
    lastClickedCol = nhanVienTable.columnAtPoint(event.getPoint());
    contextMenu.show(nhanVienTable, event.getX(), event.getY());
}
```

---

## 10. Sửa trạng thái hàng loạt (Bulk-Editing)
Lấy danh sách các dòng được chọn và ánh xạ chỉ số hiển thị (`viewRow`) sang mô hình dữ liệu (`modelRow`) qua `getNhanVienAt`:
```java
int[] selectedRows = nhanVienTable.getSelectedRows();
String newStatus = (String) JOptionPane.showInputDialog(...);
if (newStatus != null) {
    for (int viewRow : selectedRows) {
        getNhanVienAt(viewRow).setTrangThai(newStatus);
    }
    refreshNhanVienTable();
}

private NhanVien getNhanVienAt(int viewRow) {
    return displayedNhanViens.get(nhanVienTable.convertRowIndexToModel(viewRow));
}
```
