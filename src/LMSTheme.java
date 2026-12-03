import java.awt.*;
import javax.swing.*;
import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.table.*;

public class LMSTheme {
    // COLORS
    public static final Color GOLD = new Color(212, 175, 55);
    public static final Color MAROON = new Color(91, 23, 37);
    public static final Color DARK_MAROON = new Color(75, 15, 27);
    public static final Color WHITE = Color.WHITE;
    public static final Color CREAM = new Color(250, 248, 243);

    // TABLE STYLING (Grades, Users)
    public static void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(230, 224, 214));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(GOLD);
        table.setSelectionForeground(MAROON);
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(DARK_MAROON);
        header.setForeground(GOLD);
        header.setFont(new Font("Arial", Font.BOLD, 13));
        header.setReorderingAllowed(false);

        // Zebra rows + padding; set on Object so it survives setModel()
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                                                           boolean focus, int row, int col) {
                super.getTableCellRendererComponent(t, value, selected, false, row, col);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!selected) {
                    setBackground(row % 2 == 0 ? WHITE : CREAM);
                    setForeground(Color.DARK_GRAY);
                    String name = t.getColumnName(col);
                    String text = value == null ? "" : value.toString();
                    // Score column status colors (Grades table)
                    if (name.equals("Score")) {
                        setFont(getFont().deriveFont(Font.BOLD));
                        if (text.equals("Missing")) setForeground(new Color(180, 40, 40));
                        else if (text.equals("Not graded")) setForeground(Color.GRAY);
                        else setForeground(new Color(30, 120, 60));
                    }
                    // Account type badge color (Users table)
                    if (name.equals("Type")) {
                        setFont(getFont().deriveFont(Font.BOLD));
                        setForeground(text.equals("Admin") ? MAROON : text.equals("Teacher") ? new Color(150, 110, 0) : Color.DARK_GRAY);
                    }
                }
                return this;
            }
        });
    }

    // LIST STYLING (People, Teacher, Assignments)
    public static void styleList(JList<String> list) {
        list.setFont(new Font("Arial", Font.PLAIN, 13));
        list.setBackground(CREAM);
        list.setSelectionBackground(GOLD);
        list.setSelectionForeground(MAROON);
        list.setFixedCellHeight(30);
        list.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index,
                                                          boolean selected, boolean focus) {
                super.getListCellRendererComponent(l, value, index, selected, false);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                if (!selected) {
                    setBackground(index % 2 == 0 ? CREAM : WHITE);
                }
                return this;
            }
        });
    }

    // Gold outline around a scroll pane, cream background inside
    public static void styleScrollPane(JComponent component) {
        JScrollPane scroll = (JScrollPane) SwingUtilities.getAncestorOfClass(JScrollPane.class, component);
        if (scroll != null) {
            scroll.setBorder(BorderFactory.createLineBorder(GOLD, 2));
            scroll.getViewport().setBackground(CREAM);
        }
    }

    // Read-only details boxes
    public static void styleTextArea(JTextArea area) {
        area.setBackground(CREAM);
        area.setForeground(Color.DARK_GRAY);
        area.setFont(new Font("Arial", Font.PLAIN, 13));
        area.setMargin(new Insets(10, 12, 10, 12));
    }



    // INITIALIZE THEME
    public static void setup() {
        FlatLightLaf.setup();

        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 100);
        UIManager.put("TextComponent.arc", 100);
    }

    // BUTTON STYLING
    public static void styleGoldButton(JButton button) {
        button.setBackground(GOLD);
        button.setForeground(MAROON);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
    }

    public static void styleMarronButton(JButton button) {
        button.setBackground(MAROON);
        button.setForeground(GOLD);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
    }

    public static void styleBlackButton(JButton button) {
        button.setBackground(Color.BLACK);
        button.setForeground(GOLD);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
    }

    // PANEL STYLING
    public static void styleMaroonPanel(JPanel panel) {
        panel.setBackground(MAROON);
    }
}