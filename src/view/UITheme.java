package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Rectangle;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicGraphicsUtils;
import javax.swing.table.DefaultTableCellRenderer;

final class UITheme {
    static final Color BACKGROUND = Color.decode("#F4F7F6");
    static final Color WHITE = Color.WHITE;
    static final Color BORDER = Color.decode("#CFD8DC");
    static final Color TEAL = Color.decode("#004D40");
    static final Color PRIMARY = Color.decode("#00796B");
    static final Color OCEAN = Color.decode("#1565C0");
    private static final Color LIGHT_PRIMARY = Color.decode("#D9EEF7");
    static final Color SELECTED = Color.decode("#CDEBE7");
    static final Color TABLE_ALT = Color.decode("#F7FBFA");
    static final Color GRID = Color.decode("#E3EAE8");
    static final Color DANGER = Color.decode("#C62828");

    private static final Color STATUS_WORKING = Color.decode("#2E7D32");
    private static final Color STATUS_TRIAL = Color.decode("#1565C0");
    private static final Color STATUS_LEAVE = Color.decode("#B45309");
    private static final Color WORKDAY_GOOD = Color.decode("#2E7D32");
    private static final Color WORKDAY_EXCELLENT = Color.decode("#1B5E20");

    private UITheme() {
    }

    static TitledBorder sectionBorder(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(BORDER), title);
        border.setTitleColor(OCEAN);
        border.setTitleFont(new Font("Segoe UI", Font.BOLD, 13));
        return border;
    }

    static void styleButton(JButton button) {
        String text = button.getText();
        boolean danger = text.startsWith("Xóa") || text.startsWith("Reset");
        boolean lightPrimary = text.equals("Thêm nhân viên") || text.equals("Tính ngày công");
        boolean primary = text.startsWith("Thêm") || text.startsWith("Tính")
                || text.startsWith("Lưu") || text.equals("Áp dụng");
        Color background = danger ? WHITE : lightPrimary ? LIGHT_PRIMARY
                : primary ? PRIMARY : Color.decode("#E0E4E6");
        Color foreground = danger ? DANGER : primary && !lightPrimary ? WHITE : Color.BLACK;
        Color border = danger ? DANGER : lightPrimary ? OCEAN
                : primary ? PRIMARY.darker() : BORDER;

        button.setUI(new ModernButtonUI());
        button.setBackground(background);
        button.setForeground(foreground);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setFocusPainted(false);
        button.setFont(button.getFont().deriveFont(Font.BOLD));
        button.setRolloverEnabled(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border),
                BorderFactory.createEmptyBorder(6, 11, 6, 11)));
    }

    static void styleTextField(JTextField field) {
        field.setBackground(WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(5, 7, 5, 7)));
    }

    static void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setBackground(WHITE);
        table.setShowGrid(true);
        table.setShowVerticalLines(false);
        table.setGridColor(GRID);
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(Color.BLACK);
        table.getTableHeader().setFont(table.getFont().deriveFont(Font.BOLD));
        table.getTableHeader().setBackground(OCEAN);
        table.getTableHeader().setForeground(WHITE);
        table.getTableHeader().setReorderingAllowed(false);
        table.setDefaultRenderer(Object.class, new SemanticCellRenderer());
    }

    private static final class SemanticCellRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean selected, boolean focused, int row, int column) {
            Component cell = super.getTableCellRendererComponent(
                    table, value, selected, focused, row, column);
            cell.setBackground(selected ? SELECTED : row % 2 == 0 ? WHITE : TABLE_ALT);
            cell.setForeground(textColor(value, column));
            if (column == 6 || column == 8) {
                cell.setFont(cell.getFont().deriveFont(Font.BOLD));
            } else {
                cell.setFont(cell.getFont().deriveFont(Font.PLAIN));
            }
            return cell;
        }

        private Color textColor(Object value, int column) {
            String text = value == null ? "" : value.toString();
            if (column == 6) {
                if ("Đang làm".equals(text)) return STATUS_WORKING;
                if ("Thử việc".equals(text)) return STATUS_TRIAL;
                if ("Nghỉ phép".equals(text)) return STATUS_LEAVE;
                if ("Nghỉ việc".equals(text)) return DANGER;
            }
            if (column == 8) {
                if (text.contains("Kém")) return DANGER;
                if (text.contains("Trung bình")) return STATUS_LEAVE;
                if (text.contains("Khá") || text.contains("Giỏi")) return WORKDAY_GOOD;
                if (text.contains("Xuất sắc")) return WORKDAY_EXCELLENT;
            }
            return Color.BLACK;
        }
    }
}
