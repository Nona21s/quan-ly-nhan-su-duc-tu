# Tổng Hợp Tính Năng & Mã Nguồn Tiêu Biểu

Tài liệu tóm tắt các kỹ thuật và đoạn mã tiêu biểu nhất trong dự án Quản Lý Nhân Sự Công Ty Đức Tú.

---

## 1. Tìm Kiếm & Lọc Dữ Liệu Thời Gian Thực
- **Mô tả:** Lọc dữ liệu ngay khi người dùng nhập ký tự thông qua `DocumentListener`. Hỗ trợ lọc khoảng số (`min-max`) cho độ tuổi và thâm niên.
- **Mã nguồn:**
```java
// Bắt sự kiện gõ phím trên JTextField
filterInput.getDocument().addDocumentListener(new DocumentListener() {
    public void insertUpdate(DocumentEvent e) { updateFilterText(); }
    public void removeUpdate(DocumentEvent e) { updateFilterText(); }
    public void changedUpdate(DocumentEvent e) { updateFilterText(); }
});

// Xử lý lọc khoảng số min-max
if (filter.contains("-")) {
    String[] parts = filter.split("-", -1);
    if (parts.length == 2) {
        int min = Integer.parseInt(parts[0].trim());
        int max = Integer.parseInt(parts[1].trim());
        return min >= 0 && max >= min && number >= min && number <= max;
    }
}
```

---

## 2. Chỉnh Sửa Trực Tiếp Trên Bảng (Inline-Editing)
- **Mô tả:** Ghi đè `DefaultTableModel` để giới hạn cột được phép sửa, phân tích dữ liệu nhập vào (ngày tháng, chuỗi) và nhúng `JComboBox` cho Giới tính / Trạng thái.
- **Mã nguồn:**
```java
private final DefaultTableModel nhanVienModel = new DefaultTableModel(...) {
    @Override
    public boolean isCellEditable(int row, int column) {
        return column <= 6; // Khóa cột 7 (Vị trí) và 8 (Ngày công)
    }

    @Override
    public void setValueAt(Object aValue, int row, int column) {
        NhanVien nv = displayedNhanViens.get(row);
        String val = aValue.toString().trim();
        switch (column) {
            case 0: nv.setID(val); break;
            case 1: nv.setFullName(val); break;
            case 2: nv.setBirthDate(DATE_FORMAT.parse(val)); break;
            case 5: nv.setGioiTinh("Nam".equals(val)); break;
            case 6: nv.setTrangThai(val); break;
        }
        super.setValueAt(aValue, row, column);
    }
};

// Nhúng ComboBox vào bảng
nhanVienTable.getColumnModel().getColumn(5).setCellEditor(new DefaultCellEditor(new JComboBox<>(GIOI_TINH)));
```

---

## 3. Chỉnh Sửa Trạng Thái Hàng Loạt (Bulk-Editing)
- **Mô tả:** Bôi đen nhiều nhân viên và đổi trạng thái đồng loạt. Sử dụng `convertRowIndexToModel` để tránh cập nhật sai nhân viên khi bảng đang được sắp xếp.
- **Mã nguồn:**
```java
int[] selectedRows = nhanVienTable.getSelectedRows();
if (selectedRows.length > 0 && newStatus != null) {
    for (int viewRow : selectedRows) {
        int modelRow = nhanVienTable.convertRowIndexToModel(viewRow);
        displayedNhanViens.get(modelRow).setTrangThai(newStatus);
    }
    refreshNhanVienTable();
}
```

---

## 4. Menu Ngữ Cảnh Chuột Phải Thông Minh
- **Mô tả:** Bảo toàn danh sách nhiều dòng đang được chọn nếu người dùng click chuột phải vào vùng bôi đen; nếu click ngoài vùng bôi đen thì chuyển sang chọn dòng mới.
- **Mã nguồn:**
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

## 5. Tự Động Kết Thúc Chức Vụ Cũ & Cập Nhật Vị Trí
- **Mô tả:** Khi nhân viên nhận chức vụ mới, chức vụ chưa kết thúc trước đó sẽ tự động được gán ngày kết thúc bằng ngày bắt đầu của chức vụ mới, sau đó cập nhật vị trí hiện tại.
- **Mã nguồn:**
```java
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

## 6. Đệ Quy Định Dạng Giao Diện (Recursive UI Styling)
- **Mô tả:** Hàm đệ quy duyệt toàn bộ cây phân cấp component và áp dụng định dạng thống nhất từ `UITheme` (nút bấm, ô nhập, bảng biểu).
- **Mã nguồn:**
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
