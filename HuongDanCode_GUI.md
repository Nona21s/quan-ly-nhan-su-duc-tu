# Hướng Dẫn Code: GUI.java

Lớp `GUI.java` là cửa sổ chính của ứng dụng, kế thừa từ `JFrame`, chịu trách nhiệm điều phối toàn bộ giao diện và dữ liệu giữa phòng ban, nhân viên và các tính năng phụ trợ.

---

## 1. Khởi Tạo Cửa Sổ & Giao Diện Chung
```java
public GUI() {
    super("Quản lý nhân sự công ty Đức Tú");
    UIManager.put("Panel.background", BACKGROUND);
    UIManager.put("OptionPane.background", BACKGROUND);
    UIManager.put("OptionPane.messageFont", APP_FONT);
    DATE_FORMAT.setLenient(false);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    buildInterface();
    setExtendedState(JFrame.MAXIMIZED_BOTH);
}
```
- **Thiết lập:** Cấu hình màu nền, font chữ qua `UIManager`, khóa định dạng ngày nghiêm ngặt (`setLenient(false)`), và phóng to toàn màn hình khi khởi chạy.

---

## 2. Quản Lý Phòng Ban (`JList` & `DefaultListModel`)
Dữ liệu phòng ban được quản lý qua `DefaultListModel<PhongBan>`:
```java
private final DefaultListModel<PhongBan> phongBanModel = new DefaultListModel<>();
private final JList<PhongBan> phongBanList = new JList<>(phongBanModel);

// Hiển thị tên phòng, trưởng phòng và số lượng nhân viên
phongBanList.setCellRenderer((list, value, index, selected, focus) -> {
    JLabel label = new JLabel(value == null ? "" : createPhongBanDisplayText(value));
    ...
    return label;
});

// Khi chọn phòng ban khác, đồng bộ thông tin form và bảng nhân viên
phongBanList.addListSelectionListener(event -> {
    if (!event.getValueIsAdjusting()) {
        loadSelectedPhongBan();
    }
});
```

---

## 3. Bảng Nhân Viên & Chỉnh Sửa Trực Tiếp (Inline-Editing)
Khởi tạo bảng với `DefaultTableModel` tùy biến để kiểm soát ô nào được chỉnh sửa trực tiếp:
```java
private DefaultTableModel createFeature7InlineEditingModel() {
    return new DefaultTableModel(
            new Object[] { "Mã NV", "Họ tên", "Ngày sinh", "Ngày vào làm", "Số điện thoại", "Giới tính", "Trạng thái", "Vị trí", "Ngày công" }, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return column <= 6; // Cột 7 (Vị trí) và 8 (Ngày công) không sửa trực tiếp
        }

        @Override
        public void setValueAt(Object aValue, int row, int column) {
            if (row < 0 || row >= displayedNhanViens.size() || aValue == null) return;
            NhanVien nv = displayedNhanViens.get(row);
            String val = aValue.toString().trim();
            try {
                switch (column) {
                    case 0: nv.setID(val); break;
                    case 1: nv.setFullName(val); break;
                    case 2: nv.setBirthDate(DATE_FORMAT.parse(val)); break;
                    case 3: nv.setNgayVaoLam(DATE_FORMAT.parse(val)); break;
                    case 4: nv.setSoDT(val); break;
                    case 5: nv.setGioiTinh("Nam".equals(val)); break;
                    case 6: nv.setTrangThai(val); break;
                    default: return;
                }
            } catch (ParseException e) {
                showError("Định dạng ngày không hợp lệ.");
                return;
            }
            super.setValueAt(aValue, row, column);
        }
    };
}
```
Nhúng menu thả xuống cho Giới tính và Trạng thái:
```java
nhanVienTable.getColumnModel().getColumn(5).setCellEditor(new DefaultCellEditor(new JComboBox<>(GIOI_TINH)));
nhanVienTable.getColumnModel().getColumn(6).setCellEditor(new DefaultCellEditor(new JComboBox<>(TRANG_THAI)));
```

---

## 4. Sắp Xếp Bảng & Khóa Cố Định Cột
```java
private void setupFeature6SmartSorting() {
    TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(nhanVienModel);
    nhanVienTable.setRowSorter(sorter);
    Comparator<String> dateComparator = (s1, s2) -> {
        try {
            if (s1 == null || s1.isEmpty()) return s2 == null || s2.isEmpty() ? 0 : -1;
            if (s2 == null || s2.isEmpty()) return 1;
            return DATE_FORMAT.parse(s1).compareTo(DATE_FORMAT.parse(s2));
        } catch (ParseException e) {
            return s1.compareTo(s2);
        }
    };
    sorter.setComparator(2, dateComparator);
    sorter.setComparator(3, dateComparator);
}
// Khóa kéo thả cột để đảm bảo thứ tự index
nhanVienTable.getTableHeader().setReorderingAllowed(false);
```

---

## 5. Thao Tác Chuột Phải & Sửa Hàng Loạt (Bulk-Editing)
- **Menu chuột phải:** Bắt sự kiện thông minh, bảo toàn các dòng đã được bôi đen.
- **Sửa trạng thái hàng loạt:** Quy đổi chỉ số hiển thị sang mô hình dữ liệu qua `convertRowIndexToModel`:
```java
private void bulkEditStatus() {
    int[] selectedRows = nhanVienTable.getSelectedRows();
    if (selectedRows.length == 0) return;

    String newStatus = (String) JOptionPane.showInputDialog(this,
            "Chọn trạng thái mới:", "Sửa trạng thái hàng loạt",
            JOptionPane.QUESTION_MESSAGE, null, TRANG_THAI, TRANG_THAI[0]);

    if (newStatus != null) {
        for (int viewRow : selectedRows) {
            getNhanVienAt(viewRow).setTrangThai(newStatus);
        }
        refreshNhanVienTable();
    }
}

private NhanVien getNhanVienAt(int viewRow) {
    return displayedNhanViens.get(nhanVienTable.convertRowIndexToModel(viewRow));
}
```

---

## 6. Tính Ngày Công & Reset Ngày Công
Lấy dữ liệu ngày làm và ngày chuẩn (mặc định 26), tạo đối tượng `NgayCong` gắn vào nhân viên:
```java
double soNgayDaLam = Double.parseDouble(ngayCongField.getText().trim());
double soNgayChuan = Double.parseDouble(ngayChuanField.getText().trim());
NhanVien nhanVien = getNhanVienAt(viewIndex);
NgayCong ngayCong = new NgayCong(nhanVien, soNgayDaLam, soNgayChuan);
nhanVien.setNgayCong(ngayCong);
refreshNhanVienTable();
```
