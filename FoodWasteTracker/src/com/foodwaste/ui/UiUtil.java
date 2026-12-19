package com.foodwaste.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.ComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Container;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

final class UiUtil {
    private static final Color ACCENT = new Color(0, 122, 255);
    private static final Color TEXT = new Color(28, 28, 30);
    private static final Color MUTED = new Color(99, 99, 102);
    private static final Color SURFACE = Color.WHITE;
    private static final Color BORDER = new Color(229, 229, 234);

    private UiUtil() { }

    static DefaultTableModel model(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    /** Baca angka dari textfield; null jika tidak valid (status diisi pesan error). */
    static Double number(JTextField f, String field, JLabel status) {
        try {
            return Double.parseDouble(f.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            status.setForeground(new Color(180, 0, 0));
            status.setText("Error: " + field + " harus berupa angka");
            return null;
        }
    }

    static JPanel formRow(Component... parts) {
        JPanel p = new RoundedSurface(new FlowLayout(FlowLayout.LEFT, 12, 8));
        p.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        for (Component c : parts) {
            if (c instanceof JLabel label) {
                label.setForeground(MUTED);
                label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            } else if (c instanceof JTextField field) {
                styleField(field);
            } else if (c instanceof JComboBox<?> combo) {
                styleComboBox(combo);
            } else if (c instanceof JSpinner spinner) {
                spinner.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                spinner.setPreferredSize(new Dimension(spinner.getPreferredSize().width, 40));
                if (spinner.getEditor() instanceof JSpinner.DefaultEditor editor) {
                    styleField(editor.getTextField());
                }
            }
            p.add(c);
        }
        return p;
    }

    static JPanel pageTop(Component... components) {
        JPanel p = new JPanel();
        p.setLayout(new javax.swing.BoxLayout(p, javax.swing.BoxLayout.Y_AXIS));
        p.setOpaque(false);
        for (int i = 0; i < components.length; i++) {
            p.add(components[i]);
            if (i < components.length - 1) p.add(javax.swing.Box.createVerticalStrut(12));
        }
        return p;
    }

    static JPanel sectionHeader(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 2, 2, 2));
        JLabel heading = new JLabel(title);
        heading.setForeground(TEXT);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JLabel description = new JLabel(subtitle);
        description.setForeground(MUTED);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(heading, BorderLayout.NORTH);
        panel.add(description, BorderLayout.SOUTH);
        return panel;
    }

    static JScrollPane scrollTable(JTable table) {
        JScrollPane pane = new JScrollPane(table);
        pane.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(1, 1, 1, 1)));
        pane.setBackground(SURFACE);
        pane.getViewport().setBackground(SURFACE);
        return pane;
    }

    static JButton primaryButton(String text) {
        return new StyledButton(text, ACCENT, Color.WHITE);
    }

    static JButton successButton(String text) {
        return new StyledButton(text, new Color(52, 199, 89), Color.WHITE);
    }

    static JButton editButton(String text) {
        return new StyledButton(text, new Color(88, 86, 214), Color.WHITE);
    }

    static JButton secondaryButton(String text) {
        return new StyledButton(text, new Color(242, 242, 247), TEXT);
    }

    static JButton dangerButton(String text) {
        return new StyledButton(text, new Color(255, 59, 48), Color.WHITE);
    }

    static void fitComboBoxWidth(JComboBox<?> combo) {
        Font font = combo.getFont();
        int width = combo.getFontMetrics(font).stringWidth("Pilih") + 52;
        ComboBoxModel<?> model = combo.getModel();
        for (int i = 0; i < model.getSize(); i++) {
            Object item = model.getElementAt(i);
            if (item != null) {
                width = Math.max(width, combo.getFontMetrics(font).stringWidth(item.toString()) + 52);
            }
        }
        combo.setPreferredSize(new Dimension(Math.max(width, 150), 40));
        combo.setMinimumSize(new Dimension(Math.max(width, 150), 40));
        combo.revalidate();
        Container parent = combo.getParent();
        if (parent != null) parent.revalidate();
    }

    private static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        combo.setBackground(SURFACE);
        combo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)));
        fitComboBoxWidth(combo);
    }

    private static void styleField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 40));
        Border normal = fieldBorder(BORDER);
        Border focused = fieldBorder(ACCENT);
        field.setBorder(normal);
        field.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { field.setBorder(focused); }
            @Override public void focusLost(FocusEvent e) { field.setBorder(normal); }
        });
    }

    private static Border fieldBorder(Color color) {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10));
    }

    static void styleTable(JTable table) {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(38);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(235, 235, 240));
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(220, 235, 255));
        table.setSelectionForeground(new Color(0, 64, 150));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focused, int row, int column) {
                Component cell = super.getTableCellRendererComponent(
                        t, value, selected, focused, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                if (!selected) cell.setBackground(row % 2 == 0 ? Color.WHITE : new Color(250, 250, 252));
                return cell;
            }
        });
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(250, 250, 252));
        table.getTableHeader().setForeground(new Color(72, 72, 74));
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean selected, boolean focused, int row, int column) {
                JLabel heading = (JLabel) super.getTableCellRendererComponent(
                        t, value, selected, focused, row, column);
                heading.setOpaque(true);
                heading.setBackground(new Color(250, 250, 252));
                heading.setForeground(new Color(72, 72, 74));
                heading.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                return heading;
            }
        });
    }

    static void pad(JPanel p) {
        p.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        p.setBackground(new Color(245, 245, 247));
    }

    private static final class RoundedSurface extends JPanel {
        private RoundedSurface(LayoutManager layout) {
            super(layout);
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.setColor(new Color(229, 229, 234));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
            g2.dispose();
        }
    }

    private static final class StyledButton extends JButton {
        private final Color fill;
        private final Color textColor;

        private StyledButton(String text, Color fill, Color foreground) {
            super(text);
            this.fill = fill;
            this.textColor = foreground;
            setUI(new BasicButtonUI());
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setForeground(foreground);
            setOpaque(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
            setRolloverEnabled(true);
        }

        @Override public Color getForeground() {
            return isEnabled() ? textColor : MUTED;
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color background = !isEnabled() ? new Color(229, 229, 234)
                    : getModel().isPressed() ? fill.darker()
                    : getModel().isRollover() ? fill.darker() : fill;
            g2.setColor(background);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
