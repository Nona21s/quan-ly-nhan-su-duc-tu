package view;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;

final class UITheme {
   
    static final Color BACKGROUND = Color.decode("#F5F7FA");   
    static final Color WHITE = Color.WHITE;
    static final Color BORDER = Color.decode("#CBD5E1");       
    static final Color TEAL = Color.decode("#0F766E");         
    static final Color PRIMARY = Color.decode("#0284C7");      
    static final Color OCEAN = Color.decode("#1D4ED8");        
    private static final Color LIGHT_PRIMARY = Color.decode("#E0F2FE"); 
    static final Color SELECTED = Color.decode("#DBEAFE");     
    static final Color TABLE_ALT = Color.decode("#F8FAFC");    
    static final Color GRID = Color.decode("#E2E8F0");         
    static final Color DANGER = Color.decode("#DC2626");       
    private static final Color LIGHT_DANGER = Color.decode("#FEE2E2");  

    
    private static final Color STATUS_WORKING = Color.decode("#15803D");    
    private static final Color STATUS_TRIAL = Color.decode("#1D4ED8");    
    private static final Color STATUS_LEAVE = Color.decode("#B45309");      
    private static final Color WORKDAY_GOOD = Color.decode("#15803D");
    private static final Color WORKDAY_EXCELLENT = Color.decode("#0F766E");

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
        String text = button.getText() == null ? "" : button.getText();
        boolean danger = text.startsWith("Xóa") || text.startsWith("Reset");
        boolean primary = text.startsWith("Thêm") || text.startsWith("Tính")
                || text.startsWith("Lưu") || text.equals("Áp dụng");

        // Dùng nền pastel kết hợp chữ đậm màu để không bao giờ bị chìm chữ
        Color background = danger ? LIGHT_DANGER
                : primary ? LIGHT_PRIMARY
                : Color.decode("#F1F5F9");
        Color foreground = danger ? DANGER
                : primary ? OCEAN
                : Color.decode("#1E293B");
        Color border = danger ? Color.decode("#FCA5A5")
                : primary ? Color.decode("#7DD3FC")
                : BORDER;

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
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
    }

    static void styleTextField(JTextField field) {
        field.setBackground(WHITE);
        field.setForeground(Color.decode("#0F172A"));
        field.setCaretColor(OCEAN);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    }

    static void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setBackground(WHITE);
        table.setForeground(Color.decode("#1E293B"));
        table.setShowGrid(true);
        table.setShowVerticalLines(false);
        table.setGridColor(GRID);
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));
        table.setSelectionBackground(SELECTED);
        table.setSelectionForeground(Color.decode("#0F172A"));

    
        table.getTableHeader().setFont(table.getFont().deriveFont(Font.BOLD));
        table.getTableHeader().setBackground(LIGHT_PRIMARY);
        table.getTableHeader().setForeground(OCEAN);
        table.getTableHeader().setOpaque(true);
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
            return Color.decode("#1E293B");
        }
    }
}
