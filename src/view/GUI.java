package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JList;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

import model.NgayCong;
import model.NhanVien;
import model.PhongBan;
import model.ChucVu;
import model.TrinhDo;

public class GUI extends JFrame {
	private static final long serialVersionUID = 1L;
	private static final Color BACKGROUND = UITheme.BACKGROUND;
	private static final Color TEAL_DARK = UITheme.TEAL;
	private static final Color TEAL_LIGHT = UITheme.SELECTED;
	private static final Color BORDER = UITheme.BORDER;
	private static final Font APP_FONT = new Font("Segoe UI", Font.PLAIN, 13);
	private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy");
	private static final String[] GIOI_TINH = { "Nam", "Nữ" };
	private static final String[] TRANG_THAI = { "Đang làm", "Nghỉ phép", "Nghỉ việc", "Thử việc" };

	// Dữ liệu dùng để sinh nhân viên mẫu
	private static final String[] HO = {"Nguyễn", "Trần", "Lê", "Phạm", "Hoàng", "Huỳnh", "Phan", "Vũ", "Võ", "Đặng", "Bùi", "Đỗ", "Ngô", "Lý", "Dương"};
	private static final String[] DEM_NAM = {"Văn", "Hữu", "Quang", "Đình", "Xuân", "Công", "Thành", "Minh", "Tiến", "Quốc"};
	private static final String[] DEM_NU = {"Thị", "Thu", "Ngọc", "Bích", "Kim", "Thanh", "Hồng", "Lan", "Mai", "Tuyết"};
	private static final String[] TEN = {"An", "Bình", "Cường", "Dũng", "Hoa", "Hùng", "Linh", "Minh", "Nghĩa", "Phúc", "Quân", "Sáng", "Thảo", "Trang", "Tuấn", "Vinh", "Sơn", "Tiến", "Phát", "Tài", "Giang", "Phong", "Kiên", "Lâm", "My", "Nhung", "Oanh", "Quyên", "Sinh", "Tâm", "Uyên", "Vy", "Yến"};
	private static final String[] QUE_QUAN = {"Hà Nội", "Hồ Chí Minh", "Đà Nẵng", "Cần Thơ", "Hải Phòng", "Quảng Ninh", "Nghệ An", "Thanh Hóa", "Đồng Nai", "Bình Dương", "Bắc Ninh", "Vĩnh Phúc"};

	private final JLabel tongSoCongTyLabel = new JLabel("Tổng số nhân viên toàn công ty: 0");
	private final DefaultListModel<PhongBan> phongBanModel = new DefaultListModel<>();
	private final JList<PhongBan> phongBanList = new JList<>(phongBanModel);
	private int lastClickedCol = -1;
	private int lastClickedRow = -1;
	private final DefaultTableModel nhanVienModel = createFeature7InlineEditingModel();
	private final JTable nhanVienTable = new JTable(nhanVienModel);
	private final List<NhanVien> displayedNhanViens = new ArrayList<>();

	private final JTextField tenPhongBanField = new JTextField();
	private final JTextField truongPhongField = new JTextField();
	private final JTextField tongSoNhanVienField = new JTextField();
	private final JTextField maNhanVienField = new JTextField();
	private final JTextField hoTenField = new JTextField();
	private final CalendarDateField ngaySinhField = new CalendarDateField(null, false);
	private final CalendarDateField ngayVaoLamField = new CalendarDateField(null, false);
	private final JTextField soDienThoaiField = new JTextField();
	private final JComboBox<String> gioiTinhBox = new JComboBox<>(GIOI_TINH);
	private final JComboBox<String> trangThaiBox = new JComboBox<>(TRANG_THAI);
	private final JTextField viTriField = new JTextField();
	private final JTextField queQuanField = new JTextField();
	private final JTextField ngayCongField = new JTextField();
	private final JTextField ngayChuanField = new JTextField("26");
	private final JLabel ketQuaNgayCongLabel = new JLabel("Chưa có dữ liệu ngày công");

	public GUI() {
		super("Quản lý nhân sự công ty Đức Tú");
		UIManager.put("Panel.background", BACKGROUND);
		UIManager.put("OptionPane.background", BACKGROUND);
		UIManager.put("OptionPane.messageFont", APP_FONT);
		DATE_FORMAT.setLenient(false);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setMinimumSize(new Dimension(1000, 620));
		buildInterface();
		setExtendedState(JFrame.MAXIMIZED_BOTH);
	}

	private void buildInterface() {
		setJMenuBar(createMenuBar());
		phongBanList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		phongBanList.setBorder(UITheme.sectionBorder("Phòng ban"));
		phongBanList.setCellRenderer((list, value, index, selected, focus) -> {
			JLabel label = new JLabel(value == null ? "" : createPhongBanDisplayText(value));
			label.setOpaque(true);
			label.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
			if (selected) {
				label.setBackground(list.getSelectionBackground());
				label.setForeground(list.getSelectionForeground());
				label.setBorder(BorderFactory.createCompoundBorder(
						BorderFactory.createMatteBorder(0, 3, 0, 0, UITheme.PRIMARY),
						BorderFactory.createEmptyBorder(6, 5, 6, 8)));
			} else {
				label.setBackground(list.getBackground());
				label.setForeground(list.getForeground());
			}
			return label;
		});
		phongBanList.addListSelectionListener(event -> {
			if (!event.getValueIsAdjusting()) {
				loadSelectedPhongBan();
			}
		});
		addPhongBanContextMenu();

		JPanel leftPanel = new JPanel(new BorderLayout(8, 8));
		leftPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 4));
		leftPanel.add(new JScrollPane(phongBanList), BorderLayout.CENTER);
		leftPanel.add(createPhongBanButtons(), BorderLayout.SOUTH);

		JPanel rightPanel = new JPanel(new BorderLayout(8, 8));
		rightPanel.setBorder(BorderFactory.createEmptyBorder(8, 4, 8, 8));
		rightPanel.add(createPhongBanForm(), BorderLayout.NORTH);
		rightPanel.add(new JScrollPane(nhanVienTable), BorderLayout.CENTER);
		rightPanel.add(createNhanVienPanel(), BorderLayout.SOUTH);

		JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
		splitPane.setDividerLocation(220);
		splitPane.setBorder(null);
		splitPane.setBackground(BACKGROUND);
		add(splitPane, BorderLayout.CENTER);

		JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		tongSoCongTyLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
		tongSoCongTyLabel.setForeground(TEAL_DARK);
		statusBar.add(tongSoCongTyLabel);
		add(statusBar, BorderLayout.SOUTH);

		styleComponents(getContentPane());
	}

	private JMenuBar createMenuBar() {
		JMenu searchMenu = new JMenu("Tìm kiếm nhân viên");
		// { tên hiển thị trong menu, tiêu chí truyền vào hộp thoại tìm kiếm }
		String[][] searchItems = {
			{ "Theo họ tên", "Họ tên" }, { "Theo mã nhân viên", "Mã nhân viên" },
			{ "Theo trạng thái", "Trạng thái" }, { "Theo vị trí", "Vị trí" },
			{ "Theo tuổi", "Tuổi" }, { "Theo giới tính", "Giới tính" },
			{ "Theo thâm niên", "Thâm niên" } };
		for (String[] item : searchItems) {
			searchMenu.add(createMenuItem(item[0], () -> showSearchDialog(item[1])));
		}
		searchMenu.addSeparator();
		searchMenu.add(createMenuItem("Hiển thị tất cả", () -> showSearchDialog("Họ tên")));

		JMenu helpMenu = new JMenu("Trợ giúp");
		helpMenu.add(createMenuItem("Danh sách tính năng", this::showFeatureList));

		JMenuBar menuBar = new JMenuBar();
		menuBar.add(searchMenu);
		menuBar.add(helpMenu);
		return menuBar;
	}

	private JMenuItem createMenuItem(String text, Runnable action) {
		JMenuItem item = new JMenuItem(text);
		item.addActionListener(event -> action.run());
		return item;
	}

	private JButton createButton(String text, Runnable action) {
		JButton button = new JButton(text);
		button.addActionListener(event -> action.run());
		return button;
	}

	// Dùng chung cho menu chuột phải: popup có thể xuất hiện ở mousePressed hoặc mouseReleased tùy hệ điều hành
	private static MouseAdapter popupAdapter(Consumer<MouseEvent> action) {
		return new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent event) {
				action.accept(event);
			}

			@Override
			public void mouseReleased(MouseEvent event) {
				action.accept(event);
			}
		};
	}

	private void showFeatureList() {
		String features = "<html><body style='width: 500px; font-family: Segoe UI, sans-serif; font-size: 13px;'>"
			+ "<h2 style='color: #004d40; margin-top: 0;'>Danh sách tính năng ứng dụng</h2>"
			+ "<ul style='margin-left: 15px;'>"
			+ "<li><b>Quản lý phòng ban:</b> Xem, thêm, sửa, xóa phòng ban.</li>"
			+ "<li><b>Quản lý nhân viên:</b> Hiển thị danh sách nhân viên theo phòng ban với đầy đủ thông tin chi tiết.</li>"
			+ "<li><b>Hồ sơ chi tiết:</b> Quản lý lịch sử chức vụ và bằng cấp. <b>Đặc biệt:</b> Vị trí hiện tại tự động cập nhật, và khi thêm chức vụ mới, hệ thống tự động điền 'Ngày kết thúc' cho chức vụ cũ.</li>"
			+ "<li><b>Tính ngày công:</b> Tính toán số ngày đi làm, hiển thị tỷ lệ % hoàn thành và phân loại tự động thành các mức: Kém, Trung bình, Khá, Giỏi, Xuất sắc.</li>"
			+ "<li><b>Tìm kiếm nâng cao:</b> Tìm kiếm linh hoạt theo nhiều tiêu chí (họ tên, mã NV, trạng thái, vị trí, giới tính, tuổi, thâm niên). <b>Đặc biệt:</b> Hỗ trợ tìm theo khoảng (ví dụ '20-30').</li>"
			+ "<li><b>Sắp xếp thông minh & Cố định bảng:</b> Bấm vào tiêu đề cột Ngày sinh / Ngày vào làm (và các cột khác) để tự động sắp xếp. Cấu trúc bảng được khóa cố định chống kéo thả sai lệch.</li>"
			+ "<li><b>Chỉnh sửa ngay trên bảng (Inline-Editing):</b> Nhấn đúp chuột vào bất kỳ ô nào trên bảng để sửa văn bản, sửa ngày, hoặc chọn Trạng thái/Giới tính bằng menu thả xuống tiện lợi.</li>"
			+ "<li><b>Chỉnh sửa nhanh Vị trí:</b> Khi click đúp vào cột Vị trí, hệ thống sẽ mở thẳng sang tab 'Lịch sử chức vụ' cực kỳ nhanh chóng.</li>"
			+ "<li><b>Thao tác chuột phải đa năng:</b> Click chuột phải vào nhân viên để sửa hồ sơ, xóa nhanh, chỉnh sửa nhanh ô đang trỏ chuột.</li>"
			+ "<li><b>Sửa trạng thái hàng loạt:</b> Bôi đen nhiều nhân viên cùng lúc, click chuột phải chọn 'Chỉnh sửa trạng thái hàng loạt' để thay đổi trạng thái đồng thời.</li>"
			+ "</ul>"
			+ "</body></html>";

		JOptionPane.showMessageDialog(this, features, "Hướng dẫn tính năng", JOptionPane.INFORMATION_MESSAGE);
	}

	private JPanel createPhongBanButtons() {
		JPanel panel = new JPanel(new GridLayout(2, 1, 5, 5));
		panel.add(createButton("Thêm", this::addPhongBan));
		panel.add(createButton("Nạp dữ liệu mẫu", this::loadSampleData));
		return panel;
	}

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
			} else if (component instanceof JList<?> list) {
				list.setBackground(Color.WHITE);
				list.setSelectionBackground(TEAL_LIGHT);
				list.setSelectionForeground(Color.BLACK);
			}
			if (component instanceof Container child) {
				styleComponents(child);
			}
		}
	}

	private static int demNhanVien(PhongBan phongBan) {
		return phongBan.getNhanVien() == null ? 0 : phongBan.getNhanVien().size();
	}

	private String createPhongBanDisplayText(PhongBan phongBan) {
		return "<html><b>" + phongBan.getTenPB() + "</b><br>Trưởng phòng: "
				+ timTenTruongPhong(phongBan) + "<br>Tổng nhân viên: " + demNhanVien(phongBan) + "</html>";
	}

	private String timTenTruongPhong(PhongBan phongBan) {
		if (phongBan.getNhanVien() != null) {
			for (NhanVien nhanVien : phongBan.getNhanVien()) {
				if (phongBan.getIdTruongPhong() != null
						&& phongBan.getIdTruongPhong().equals(nhanVien.getId())) {
					return nhanVien.getFullName();
				}
			}
		}
		return phongBan.getIdTruongPhong() == null || phongBan.getIdTruongPhong().isEmpty()
				? "Chưa có" : phongBan.getIdTruongPhong();
	}

	private void addPhongBanContextMenu() {
		JPopupMenu contextMenu = new JPopupMenu();
		contextMenu.add(createMenuItem("Sửa phòng ban", this::showEditPhongBanDialog));
		contextMenu.add(createMenuItem("Xóa phòng ban", this::showDeletePhongBanDialog));
		phongBanList.addMouseListener(popupAdapter(event -> showPhongBanContextMenu(event, contextMenu)));
	}

	private void showPhongBanContextMenu(MouseEvent event, JPopupMenu contextMenu) {
		if (!event.isPopupTrigger()) {
			return;
		}
		int index = phongBanList.locationToIndex(event.getPoint());
		if (index < 0 || !phongBanList.getCellBounds(index, index).contains(event.getPoint())) {
			return;
		}
		phongBanList.setSelectedIndex(index);
		contextMenu.show(phongBanList, event.getX(), event.getY());
	}

	private void showEditPhongBanDialog() {
		PhongBan phongBan = phongBanList.getSelectedValue();
		if (phongBan == null) {
			return;
		}
		JTextField nameField = new JTextField(phongBan.getTenPB());
		JTextField managerField = new JTextField(phongBan.getIdTruongPhong());
		JPanel form = new JPanel(new GridLayout(2, 2, 6, 6));
		form.add(new JLabel("Tên phòng ban:"));
		form.add(nameField);
		form.add(new JLabel("Mã trưởng phòng:"));
		form.add(managerField);

		int result = JOptionPane.showConfirmDialog(this, form, "Sửa thông tin phòng ban",
				JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
		if (result != JOptionPane.OK_OPTION) {
			return;
		}
		if (nameField.getText().trim().isEmpty()) {
			showError("Tên phòng ban không được để trống.");
			return;
		}
		phongBan.setTenPB(nameField.getText().trim());
		phongBan.setIdTruongPhong(managerField.getText().trim());
		phongBanList.repaint();
		loadSelectedPhongBan(); // nạp lại tên + mã trưởng phòng lên form
	}

	private void showDeletePhongBanDialog() {
		PhongBan phongBan = phongBanList.getSelectedValue();
		if (phongBan == null) {
			return;
		}
		int result = JOptionPane.showConfirmDialog(this,
				"Bạn có chắc muốn xóa phòng ban " + phongBan.getTenPB() + "?",
				"Xóa phòng ban", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (result == JOptionPane.YES_OPTION) {
			phongBanModel.remove(phongBanList.getSelectedIndex());
			clearPhongBanForm();
			nhanVienModel.setRowCount(0);
			clearNhanVienForm();
			updateTongSoCongTy();
		}
	}

	private JPanel createPhongBanForm() {
		JPanel panel = new JPanel(new GridBagLayout());
		panel.setBorder(UITheme.sectionBorder("Thông tin phòng ban"));
		addField(panel, "Tên phòng ban:", tenPhongBanField, 0, 0);
		addField(panel, "Mã trưởng phòng:", truongPhongField, 0, 1);
		addField(panel, "Tổng số nhân viên:", tongSoNhanVienField, 0, 2);
		tongSoNhanVienField.setEditable(false); // Không cho sửa
		return panel;
	}

	private JPanel createNhanVienPanel() {
		JPanel panel = new JPanel(new BorderLayout(5, 5));
		panel.setBorder(UITheme.sectionBorder("Thông tin nhân viên"));

		JPanel fields = new JPanel(new GridBagLayout());
		addField(fields, "Mã NV:", maNhanVienField, 0, 0);
		addField(fields, "Họ tên:", hoTenField, 1, 0);
		addField(fields, "Ngày sinh:", ngaySinhField, 0, 1);
		addField(fields, "Ngày vào làm:", ngayVaoLamField, 1, 1);
		addField(fields, "Số điện thoại:", soDienThoaiField, 0, 2);
		addField(fields, "Quê quán:", queQuanField, 1, 2);
		addField(fields, "Giới tính:", gioiTinhBox, 0, 3);
		addField(fields, "Trạng thái:", trangThaiBox, 1, 3);
		addField(fields, "Vị trí:", viTriField, 0, 4);
		addField(fields, "Ngày đã làm:", ngayCongField, 1, 4);
		addField(fields, "Ngày chuẩn:", ngayChuanField, 0, 5);
		panel.add(fields, BorderLayout.CENTER);

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		buttons.add(createButton("Thêm nhân viên", this::addNhanVien));
		buttons.add(createButton("Làm mới", this::clearNhanVienForm));
		buttons.add(createButton("Mở hồ sơ", this::showEditNhanVienDialog));
		buttons.add(createButton("Xóa nhân viên", this::showDeleteNhanVienDialog));
		buttons.add(createButton("Tính ngày công", this::calculateNgayCong));
		buttons.add(createButton("Reset ngày công phòng ban", this::resetNgayCong));
		JPanel footer = new JPanel(new BorderLayout());
		footer.add(ketQuaNgayCongLabel, BorderLayout.WEST);
		footer.add(buttons, BorderLayout.EAST);
		panel.add(footer, BorderLayout.SOUTH);

		nhanVienTable.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
		nhanVienTable.getTableHeader().setReorderingAllowed(false);
		nhanVienTable.getColumnModel().getColumn(5).setCellEditor(new DefaultCellEditor(new JComboBox<>(GIOI_TINH)));
		nhanVienTable.getColumnModel().getColumn(6).setCellEditor(new DefaultCellEditor(new JComboBox<>(TRANG_THAI)));
		setupFeature6SmartSorting();

		nhanVienTable.getSelectionModel().addListSelectionListener(event -> {
			if (!event.getValueIsAdjusting()) {
				loadSelectedNhanVien();
			}
		});
		addNhanVienContextMenu();
		return panel;
	}

	private void addNhanVienContextMenu() {
		JPopupMenu contextMenu = new JPopupMenu();
		contextMenu.add(createMenuItem("Chỉnh sửa nhanh ô này", () -> quickEditCell(lastClickedRow, lastClickedCol)));
		contextMenu.add(createMenuItem("Chỉnh sửa trạng thái hàng loạt", this::bulkEditStatus));
		contextMenu.addSeparator();
		contextMenu.add(createMenuItem("Mở hồ sơ nhân viên", this::showEditNhanVienDialog));
		contextMenu.add(createMenuItem("Xóa nhân viên", this::showDeleteNhanVienDialog));
		nhanVienTable.addMouseListener(popupAdapter(event -> showNhanVienContextMenu(event, contextMenu)));
	}

	private void clearNgayCongFields() {
		ngayCongField.setText("");
		ngayChuanField.setText("26");
		ketQuaNgayCongLabel.setText("Chưa có dữ liệu ngày công");
	}

	private void showError(String message) {
		JOptionPane.showMessageDialog(this, message, "Dữ liệu không hợp lệ", JOptionPane.WARNING_MESSAGE);
	}

	public static void main(String[] args) {
		SwingUtilities.invokeLater(() -> new GUI().setVisible(true));
	}

	// =========================================================================
	// ==================== DANH SÁCH 10 TÍNH NĂNG CHÍNH =====================
	// =========================================================================

	// TÍNH NĂNG 1 & 2: THỐNG KÊ TỔNG SỐ NHÂN VIÊN TOÀN CÔNG TY
	// Thuật toán vòng lặp quét qua tất cả phòng ban và cộng dồn số lượng nhân viên
	private void updateTongSoCongTy() {
		int total = 0;
		for (int i = 0; i < phongBanModel.getSize(); i++) {
			total += demNhanVien(phongBanModel.getElementAt(i));
		}
		tongSoCongTyLabel.setText("Tổng số nhân viên toàn công ty: " + total);
	}

	private void refreshNhanVienTable() {
		nhanVienModel.setRowCount(0);
		displayedNhanViens.clear();
		PhongBan phongBan = phongBanList.getSelectedValue();
		if (phongBan == null || phongBan.getNhanVien() == null) {
			return;
		}
		for (NhanVien nhanVien : phongBan.getNhanVien()) {
			displayedNhanViens.add(nhanVien);
			nhanVien.capNhatViTriTheoChucVuHienTai();
			NgayCong ngayCong = nhanVien.getNgayCong();
			nhanVienModel.addRow(new Object[] {
					nhanVien.getId(), nhanVien.getFullName(), formatDate(nhanVien.getBirthDate()),
					formatDate(nhanVien.getNgayVaoLam()), nhanVien.getSoDT(),
					Boolean.TRUE.equals(nhanVien.getGioiTinh()) ? "Nam" : "Nữ",
					nhanVien.getTrangThai(), nhanVien.getViTri(),
					ngayCong == null ? "Chưa tính" : String.format("%.1f/%.1f (%.1f%%) - %s",
							ngayCong.getSoNgayDaLam(), ngayCong.getSoNgayChuan(),
							ngayCong.tinhPhanTramHoanThanh(), ngayCong.getPhanLoai())
			});
		}
	}

	// Làm mới bảng + danh sách phòng ban + tổng công ty sau khi dữ liệu nhân viên thay đổi
	private void refreshAfterChange() {
		refreshNhanVienTable();
		phongBanList.repaint();
		updateTongSoCongTy();
	}

	private PhongBan getSelectedPhongBan() {
		PhongBan phongBan = phongBanList.getSelectedValue();
		if (phongBan == null) {
			showError("Vui lòng chọn phòng ban trước.");
		}
		return phongBan;
	}

	// Đổi chỉ số dòng đang hiển thị (có thể đã bị sắp xếp) thành nhân viên tương ứng
	private NhanVien getNhanVienAt(int viewRow) {
		return displayedNhanViens.get(nhanVienTable.convertRowIndexToModel(viewRow));
	}

	// Trả về nhân viên đang chọn; null nếu chưa chọn phòng ban (có báo lỗi) hoặc chưa chọn nhân viên
	private NhanVien getSelectedNhanVien() {
		if (getSelectedPhongBan() == null) {
			return null;
		}
		int viewIndex = nhanVienTable.getSelectedRow();
		return viewIndex < 0 ? null : getNhanVienAt(viewIndex);
	}

	private String formatDate(Date date) {
		return date == null ? "" : DATE_FORMAT.format(date);
	}

	private void clearPhongBanForm() {
		tenPhongBanField.setText("");
		truongPhongField.setText("");
		tongSoNhanVienField.setText("");
	}

	private void clearNhanVienForm() {
		maNhanVienField.setText("");
		hoTenField.setText("");
		ngaySinhField.setDate(null);
		ngayVaoLamField.setDate(null);
		soDienThoaiField.setText("");
		queQuanField.setText("");
		gioiTinhBox.setSelectedIndex(0);
		trangThaiBox.setSelectedIndex(0);
		viTriField.setText("");
		clearNgayCongFields();
		nhanVienTable.clearSelection();
	}

	// TÍNH NĂNG 3: HỒ SƠ CHI TIẾT & TỰ ĐỘNG HÓA LỊCH SỬ CHỨC VỤ
	// Mở cửa sổ hồ sơ, nơi phần mềm sẽ tự động chốt sổ ngày kết thúc khi thêm chức vụ mới
	private void showEditNhanVienDialog() {
		NhanVien nhanVien = getSelectedNhanVien();
		if (nhanVien == null) {
			return;
		}
		new GUINhanVien(this, nhanVien, DATE_FORMAT, () -> {
			refreshAfterChange();
			loadSelectedNhanVien();
		}).setVisible(true);
	}

	private void showDeleteNhanVienDialog() {
		NhanVien nhanVien = getSelectedNhanVien();
		if (nhanVien == null) {
			return;
		}
		int result = JOptionPane.showConfirmDialog(this,
				"Bạn có chắc muốn xóa nhân viên " + nhanVien.getFullName() + "?",
				"Xóa nhân viên", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
		if (result == JOptionPane.YES_OPTION) {
			phongBanList.getSelectedValue().getNhanVien().remove(nhanVien);
			refreshAfterChange();
			clearNhanVienForm();
		}
	}

	private void addField(JPanel panel, String labelText, Component field, int column, int row) {
		GridBagConstraints constraints = new GridBagConstraints();
		constraints.gridx = column * 2;
		constraints.gridy = row;
		constraints.insets = new Insets(4, 4, 4, 4);
		constraints.anchor = GridBagConstraints.WEST;
		panel.add(new JLabel(labelText), constraints);

		constraints.gridx++;
		constraints.weightx = 1;
		constraints.fill = GridBagConstraints.HORIZONTAL;
		panel.add(field, constraints);
	}

	private void addPhongBan() {
		if (tenPhongBanField.getText().trim().isEmpty()) {
			showError("Vui lòng nhập tên phòng ban.");
			return;
		}
		PhongBan phongBan = new PhongBan(tenPhongBanField.getText().trim(),
				truongPhongField.getText().trim(), new ArrayList<>());
		phongBanModel.addElement(phongBan);
		phongBanList.setSelectedValue(phongBan, true);
		clearPhongBanForm();
	}

	private void loadSampleData() {
		try {
			phongBanModel.clear();
			Random rand = new Random(12345);

			// 1. Phòng Kinh Doanh
			NhanVien tpKinhDoanh = createTruongPhong("Nguyễn Văn An", "12/03/1985", "0901000001", true, "NV001", "Hà Nội", "01/08/2007", 22);
			tpKinhDoanh.getTrinhDos().add(new TrinhDo("Đại học Quản trị kinh doanh", "15/06/2007"));
			tpKinhDoanh.getLichSuChucVu().add(new ChucVu("Nhân viên kinh doanh", DATE_FORMAT.parse("01/08/2007"), DATE_FORMAT.parse("31/12/2015")));
			tpKinhDoanh.getLichSuChucVu().add(new ChucVu("Trưởng phòng kinh doanh", DATE_FORMAT.parse("01/01/2016"), null));
			tpKinhDoanh.capNhatViTriTheoChucVuHienTai();
			int nextId = addSamplePhongBan("Kinh doanh", tpKinhDoanh, "Nhân viên kinh doanh", 15, 100, rand);

			// 2. Phòng Kỹ Thuật
			NhanVien tpKyThuat = createTruongPhong("Lê Văn Cường", "08/11/1982", "0901000002", true, "NV002", "Hồ Chí Minh", "15/05/2010", 26);
			tpKyThuat.getTrinhDos().add(new TrinhDo("Thạc sĩ CNTT", "20/09/2006"));
			tpKyThuat.getLichSuChucVu().add(new ChucVu("Trưởng phòng kỹ thuật", DATE_FORMAT.parse("15/05/2010"), null));
			tpKyThuat.capNhatViTriTheoChucVuHienTai();
			nextId = addSamplePhongBan("Kỹ thuật", tpKyThuat, "Kỹ sư phần mềm", 20, nextId, rand);

			// 3. Phòng Nhân Sự
			NhanVien tpNhanSu = createTruongPhong("Ngô Thanh Trúc", "22/11/1988", "0901000003", false, "NV003", "Đà Nẵng", "01/03/2012", 24);
			nextId = addSamplePhongBan("Nhân sự", tpNhanSu, "Chuyên viên nhân sự", 10, nextId, rand);

			// 4. Phòng Kế Toán
			NhanVien tpKeToan = createTruongPhong("Đoàn Văn Toàn", "30/01/1980", "0901000004", true, "NV004", "Cần Thơ", "10/10/2005", 25);
			tpKeToan.getTrinhDos().add(new TrinhDo("Thạc sĩ Kế toán", "15/06/2004"));
			tpKeToan.getLichSuChucVu().add(new ChucVu("Kế toán viên", DATE_FORMAT.parse("15/06/2005"), DATE_FORMAT.parse("15/06/2010")));
			tpKeToan.getLichSuChucVu().add(new ChucVu("Kế toán trưởng", DATE_FORMAT.parse("16/06/2010"), null));
			tpKeToan.capNhatViTriTheoChucVuHienTai();
			addSamplePhongBan("Kế toán", tpKeToan, "Kế toán viên", 10, nextId, rand);

			phongBanList.setSelectedIndex(0);
			phongBanList.repaint();
			updateTongSoCongTy();
		} catch (ParseException exception) {
			showError("Không thể khởi tạo dữ liệu mẫu.");
		}
	}

	// Tạo trưởng phòng mẫu (trạng thái "Đang làm", ngày chuẩn 26)
	private NhanVien createTruongPhong(String hoTen, String ngaySinh, String soDT, boolean nam, String id,
			String queQuan, String ngayVaoLam, int soNgayDaLam) throws ParseException {
		NhanVien nhanVien = new NhanVien(hoTen, DATE_FORMAT.parse(ngaySinh), soDT, nam, id,
				"Đang làm", "Trưởng phòng", queQuan, null);
		nhanVien.setNgayVaoLam(DATE_FORMAT.parse(ngayVaoLam));
		nhanVien.setNgayCong(new NgayCong(nhanVien, soNgayDaLam, 26));
		return nhanVien;
	}

	// Thêm 1 phòng ban mẫu gồm trưởng phòng + soNhanVien nhân viên ngẫu nhiên; trả về mã số kế tiếp để dùng tiếp
	private int addSamplePhongBan(String tenPB, NhanVien truongPhong, String chucVu, int soNhanVien,
			int idBatDau, Random rand) throws ParseException {
		ArrayList<NhanVien> danhSach = new ArrayList<>();
		danhSach.add(truongPhong);
		for (int i = 0; i < soNhanVien; i++) {
			danhSach.add(generateRandomNhanVien(idBatDau++, chucVu, rand));
		}
		phongBanModel.addElement(new PhongBan(tenPB, truongPhong.getId(), danhSach));
		return idBatDau;
	}

	private Date randomDate(String tuNgay, String denNgay, Random rand) throws ParseException {
		long start = DATE_FORMAT.parse(tuNgay).getTime();
		long end = DATE_FORMAT.parse(denNgay).getTime();
		return new Date(start + (long) (rand.nextDouble() * (end - start)));
	}

	private NhanVien generateRandomNhanVien(int id, String chucVu, Random rand) throws ParseException {
		boolean isNam = rand.nextBoolean();
		String[] dem = isNam ? DEM_NAM : DEM_NU;
		String fullName = HO[rand.nextInt(HO.length)] + " " + dem[rand.nextInt(dem.length)] + " " + TEN[rand.nextInt(TEN.length)];
		String soDT = String.format("09%08d", rand.nextInt(100000000));
		String queQuan = QUE_QUAN[rand.nextInt(QUE_QUAN.length)];
		Date birthDate = randomDate("01/01/1980", "31/12/2000", rand);
		Date hireDate = randomDate("01/01/2015", "31/12/2023", rand);

		NhanVien nv = new NhanVien(fullName, birthDate, soDT, isNam, String.format("NV%03d", id), "Đang làm", chucVu, queQuan, null);
		nv.setNgayVaoLam(hireDate);
		nv.setNgayCong(new NgayCong(nv, 20 + rand.nextInt(7), 26)); // Random 20-26

		Calendar cal = Calendar.getInstance();
		cal.setTime(birthDate);
		nv.getTrinhDos().add(new TrinhDo("Cử nhân", "15/07/" + (cal.get(Calendar.YEAR) + 22)));
		nv.getLichSuChucVu().add(new ChucVu(chucVu, hireDate, null));
		nv.capNhatViTriTheoChucVuHienTai();
		return nv;
	}

	private void addNhanVien() {
		PhongBan phongBan = getSelectedPhongBan();
		if (phongBan == null) {
			return;
		}
		NhanVien nhanVien = readNhanVienForm();
		if (nhanVien == null) {
			return;
		}
		phongBan.getNhanVien().add(nhanVien);
		nhanVien.setNgayCong(new NgayCong(nhanVien, 0, 26));
		refreshAfterChange();
		clearNhanVienForm();
	}

	private NhanVien readNhanVienForm() {
		if (maNhanVienField.getText().trim().isEmpty() || hoTenField.getText().trim().isEmpty()) {
			showError("Mã nhân viên và họ tên không được để trống.");
			return null;
		}
		Date birthDate = ngaySinhField.getDate();
		if (birthDate == null) {
			showError("Ngày sinh phải có định dạng dd/MM/yyyy.");
			return null;
		}
		Date hireDate = ngayVaoLamField.getDate();
		if (hireDate == null) {
			showError("Ngày vào làm phải có định dạng dd/MM/yyyy.");
			return null;
		}
		if (hireDate.before(birthDate)) {
			showError("Ngày vào làm không được trước ngày sinh.");
			return null;
		}
		return new NhanVien(hoTenField.getText().trim(), birthDate,
				soDienThoaiField.getText().trim(), gioiTinhBox.getSelectedIndex() == 0,
				maNhanVienField.getText().trim(), (String) trangThaiBox.getSelectedItem(),
				viTriField.getText().trim(), queQuanField.getText().trim(), hireDate, null);
	}

	// TÍNH NĂNG 4: TÍNH NGÀY CÔNG & PHÂN LOẠI
	// Cập nhật số ngày đã làm và tính toán tỷ lệ % hoàn thành tự động
	private void calculateNgayCong() {
		if (getSelectedPhongBan() == null) {
			return;
		}
		int viewIndex = nhanVienTable.getSelectedRow();
		if (viewIndex < 0) {
			showError("Vui lòng chọn nhân viên cần tính ngày công.");
			return;
		}
		try {
			double soNgayDaLam = Double.parseDouble(ngayCongField.getText().trim());
			double soNgayChuan = Double.parseDouble(ngayChuanField.getText().trim());
			if (soNgayDaLam < 0 || soNgayChuan <= 0 || soNgayDaLam > soNgayChuan) {
				showError("Số ngày công không hợp lệ.");
				return;
			}
			NhanVien nhanVien = getNhanVienAt(viewIndex);
			NgayCong ngayCong = new NgayCong(nhanVien, soNgayDaLam, soNgayChuan);
			nhanVien.setNgayCong(ngayCong);
			refreshNhanVienTable();
			nhanVienTable.setRowSelectionInterval(viewIndex, viewIndex);
			JOptionPane.showMessageDialog(this,
					String.format("Ngày công: %.1f/%.1f (%.1f%%)\nPhân loại: %s", soNgayDaLam,
							soNgayChuan, ngayCong.tinhPhanTramHoanThanh(), ngayCong.getPhanLoai()),
					"Kết quả ngày công", JOptionPane.INFORMATION_MESSAGE);
		} catch (NumberFormatException exception) {
			showError("Ngày công và ngày chuẩn phải là số hợp lệ.");
		}
	}

	private void resetNgayCong() {
		PhongBan phongBan = getSelectedPhongBan();
		if (phongBan == null) {
			return;
		}
		int result = JOptionPane.showConfirmDialog(this,
				"Bạn có chắc muốn reset ngày công của toàn bộ phòng ban "
						+ phongBan.getTenPB() + "?",
				"Reset ngày công phòng ban", JOptionPane.YES_NO_OPTION,
				JOptionPane.WARNING_MESSAGE);
		if (result == JOptionPane.YES_OPTION) {
			if (phongBan.getNhanVien() != null) {
				for (NhanVien nhanVien : phongBan.getNhanVien()) {
					nhanVien.setNgayCong(new NgayCong(nhanVien, 0, 26));
				}
			}
			refreshNhanVienTable();
			clearNgayCongFields();
		}
	}

	private void loadSelectedPhongBan() {
		PhongBan phongBan = phongBanList.getSelectedValue();
		if (phongBan == null) {
			clearPhongBanForm();
			nhanVienModel.setRowCount(0);
			return;
		}
		tenPhongBanField.setText(phongBan.getTenPB());
		truongPhongField.setText(phongBan.getIdTruongPhong());
		tongSoNhanVienField.setText(String.valueOf(demNhanVien(phongBan)));
		refreshNhanVienTable();
		clearNhanVienForm();
	}

	private void loadSelectedNhanVien() {
		int viewIndex = nhanVienTable.getSelectedRow();
		PhongBan phongBan = phongBanList.getSelectedValue();
		if (phongBan == null || viewIndex < 0) {
			return;
		}
		int index = nhanVienTable.convertRowIndexToModel(viewIndex);
		if (index >= phongBan.getNhanVien().size()) {
			return;
		}
		NhanVien nhanVien = displayedNhanViens.get(index);
		nhanVien.capNhatViTriTheoChucVuHienTai();
		maNhanVienField.setText(nhanVien.getId());
		hoTenField.setText(nhanVien.getFullName());
		ngaySinhField.setDate(nhanVien.getBirthDate());
		ngayVaoLamField.setDate(nhanVien.getNgayVaoLam());
		soDienThoaiField.setText(nhanVien.getSoDT());
		queQuanField.setText(nhanVien.getQueQuan());
		gioiTinhBox.setSelectedIndex(Boolean.TRUE.equals(nhanVien.getGioiTinh()) ? 0 : 1);
		trangThaiBox.setSelectedItem(nhanVien.getTrangThai() != null ? nhanVien.getTrangThai() : "Đang làm");
		viTriField.setText(nhanVien.getViTri());
		NgayCong ngayCong = nhanVien.getNgayCong();
		if (ngayCong == null) {
			clearNgayCongFields();
		} else {
			ngayCongField.setText(String.valueOf(ngayCong.getSoNgayDaLam()));
			ngayChuanField.setText(String.valueOf(ngayCong.getSoNgayChuan()));
			ketQuaNgayCongLabel.setText(String.format("Kết quả: %.1f%% - Xếp loại: %s",
					ngayCong.tinhPhanTramHoanThanh(), ngayCong.getPhanLoai()));
		}
	}

	// TÍNH NĂNG 5: TÌM KIẾM NÂNG CAO
	// Mở hộp thoại tìm kiếm hỗ trợ lọc theo khoảng (VD: '20-30') và thống kê thời gian thực
	private void showSearchDialog(String criterion) {
		PhongBan phongBan = phongBanList.getSelectedValue();
		if (phongBan == null) {
			showError("Vui lòng chọn phòng ban trước khi tìm kiếm.");
			return;
		}
		new TimKiemNhanVienDialog(this, phongBan, DATE_FORMAT, criterion, this::refreshAfterChange).setVisible(true);
	}

	// TÍNH NĂNG 6: SẮP XẾP THÔNG MINH BẢNG DỮ LIỆU
	// Khởi tạo TableRowSorter để cho phép người dùng click tiêu đề cột để sắp xếp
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

	// TÍNH NĂNG 7: CHỈNH SỬA TRỰC TIẾP TRÊN BẢNG (Inline-Editing)
	// Cho phép click đúp vào các ô của bảng để sửa dữ liệu nhanh chóng.
	private DefaultTableModel createFeature7InlineEditingModel() {
		return new DefaultTableModel(
				new Object[] { "Mã NV", "Họ tên", "Ngày sinh", "Ngày vào làm", "Số điện thoại", "Giới tính", "Trạng thái", "Vị trí", "Ngày công" }, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return column <= 6;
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
					showError((column == 2 ? "Ngày sinh" : "Ngày vào làm") + " không hợp lệ (dd/MM/yyyy).");
					return;
				}
				super.setValueAt(aValue, row, column);
			}
		};
	}

	// TÍNH NĂNG 8: CHỈNH SỬA NHANH VỊ TRÍ (Shortcut nhảy Tab)
	// Cho phép click đúp vào cột Vị trí để mở thẳng sang Tab Lịch sử chức vụ của Hồ sơ
	private void quickEditCell(int viewRow, int viewCol) {
		if (viewRow < 0 || viewCol < 0) return;
		NhanVien nv = getNhanVienAt(viewRow);
		int modelCol = nhanVienTable.convertColumnIndexToModel(viewCol);
		boolean changed = false;

		switch (modelCol) {
			case 0: {
				String newId = promptText("Nhập Mã NV mới:", nv.getId());
				if (newId != null) { nv.setID(newId); changed = true; }
				break;
			}
			case 1: {
				String newName = promptText("Nhập Họ tên mới:", nv.getFullName());
				if (newName != null) { nv.setFullName(newName); changed = true; }
				break;
			}
			case 2:
			case 3: {
				boolean isBirth = modelCol == 2;
				String newDateStr = promptText(isBirth ? "Ngày sinh (dd/MM/yyyy):" : "Ngày vào làm (dd/MM/yyyy):",
						formatDate(isBirth ? nv.getBirthDate() : nv.getNgayVaoLam()));
				if (newDateStr != null) {
					try {
						Date newDate = DATE_FORMAT.parse(newDateStr);
						if (isBirth) nv.setBirthDate(newDate);
						else nv.setNgayVaoLam(newDate);
						changed = true;
					} catch (ParseException e) {
						showError("Định dạng ngày không hợp lệ.");
					}
				}
				break;
			}
			case 4: {
				String newPhone = promptText("Nhập Số điện thoại mới:", nv.getSoDT());
				if (newPhone != null) { nv.setSoDT(newPhone); changed = true; }
				break;
			}
			case 5: {
				int choice = JOptionPane.showOptionDialog(this, "Chọn giới tính:", "Giới tính",
						JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null, GIOI_TINH,
						Boolean.TRUE.equals(nv.getGioiTinh()) ? GIOI_TINH[0] : GIOI_TINH[1]);
				if (choice >= 0) { nv.setGioiTinh(choice == 0); changed = true; }
				break;
			}
			case 6: {
				String newStatus = (String) JOptionPane.showInputDialog(this, "Chọn trạng thái:", "Trạng thái",
						JOptionPane.QUESTION_MESSAGE, null, TRANG_THAI, nv.getTrangThai());
				if (newStatus != null) { nv.setTrangThai(newStatus); changed = true; }
				break;
			}
			case 7: {
				GUINhanVien dialog = new GUINhanVien(this, nv, DATE_FORMAT, this::refreshNhanVienTable);
				dialog.setSelectedTab(2);
				dialog.setVisible(true);
				break;
			}
			case 8:
				showError("Vui lòng sử dụng tính năng 'Tính ngày công' ở bên dưới.");
				break;
			default:
				break;
		}
		if (changed) {
			refreshNhanVienTable();
		}
	}

	// Hộp thoại nhập 1 dòng; trả về null nếu người dùng bấm Hủy hoặc để trống
	private String promptText(String message, String currentValue) {
		String input = JOptionPane.showInputDialog(this, message, currentValue);
		return input == null || input.trim().isEmpty() ? null : input.trim();
	}

	// TÍNH NĂNG 9: THAO TÁC CHUỘT PHẢI ĐA NĂNG
	// Bắt sự kiện chuột phải thông minh, không làm mất bôi đen hiện tại nếu click trúng vùng xanh.
	private void showNhanVienContextMenu(MouseEvent event, JPopupMenu contextMenu) {
		if (!event.isPopupTrigger()) {
			return;
		}
		int row = nhanVienTable.rowAtPoint(event.getPoint());
		if (row < 0) {
			return;
		}
		if (!nhanVienTable.isRowSelected(row)) {
			nhanVienTable.setRowSelectionInterval(row, row);
		}
		lastClickedRow = row;
		lastClickedCol = nhanVienTable.columnAtPoint(event.getPoint());
		contextMenu.show(nhanVienTable, event.getX(), event.getY());
	}

	// TÍNH NĂNG 10: SỬA TRẠNG THÁI HÀNG LOẠT (Bulk-Editing)
	// Quét các dòng đang bôi đen và dùng convertRowIndexToModel để sửa dữ liệu an toàn.
	private void bulkEditStatus() {
		int[] selectedRows = nhanVienTable.getSelectedRows();
		if (selectedRows.length == 0) {
			showError("Vui lòng chọn ít nhất một nhân viên.");
			return;
		}

		String newStatus = (String) JOptionPane.showInputDialog(this,
				"Chọn trạng thái mới cho " + selectedRows.length + " nhân viên:",
				"Sửa trạng thái hàng loạt",
				JOptionPane.QUESTION_MESSAGE, null, TRANG_THAI, TRANG_THAI[0]);

		if (newStatus != null) {
			for (int viewRow : selectedRows) {
				getNhanVienAt(viewRow).setTrangThai(newStatus);
			}
			refreshNhanVienTable();
			JOptionPane.showMessageDialog(this, "Đã cập nhật trạng thái cho " + selectedRows.length + " nhân viên.");
		}
	}
}
