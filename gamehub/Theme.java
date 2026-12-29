package gamehub;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

// Shared colours, spacing and controls for the Swing dashboard.
final class Theme {
    static final Color BG = new Color(17, 20, 33);
    static final Color PANEL = new Color(30, 35, 54);
    static final Color SOFT = new Color(47, 54, 80);
    static final Color SELECTED = new Color(57, 53, 102);
    static final Color ACCENT = new Color(103, 82, 221);
    static final Color LILAC = new Color(185, 173, 255);
    static final Color WHITE = new Color(247, 248, 255);
    static final Color MUTED = new Color(183, 191, 213);
    static final Color GREEN = new Color(113, 225, 184);
    static final Color GOLD = new Color(255, 199, 118);
    static final Color BLUE = new Color(128, 203, 255);

    static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    static JPanel row(JComponent left, JComponent right) {
        JPanel p = panel(new BorderLayout(10, 0));
        p.add(left, BorderLayout.CENTER);
        p.add(right, BorderLayout.EAST);
        return p;
    }

    static JLabel text(String value, int size, Color color) {
        JLabel label = new JLabel(value);
        label.putClientProperty("html.disable", true);
        label.setFont(new Font("SansSerif", Font.BOLD, size));
        label.setForeground(color);
        return label;
    }

    static JButton button(String label, Color color) {
        JButton b = new JButton(label) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D pen = (Graphics2D) g.create();
                pen.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = getBackground();
                if (getModel().isPressed()) fill = fill.darker();
                else if (getModel().isRollover()) fill = fill.brighter();
                pen.setColor(fill);
                pen.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                if (isFocusOwner()) {
                    pen.setColor(LILAC);
                    pen.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
                }
                pen.dispose();
                super.paintComponent(g);
            }
        };
        b.setBackground(color);
        b.setForeground(WHITE);
        b.setFont(new Font("SansSerif", Font.BOLD, 14));
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setBorder(new EmptyBorder(9, 13, 9, 13));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    static JCheckBox check(String label) {
        JCheckBox box = new JCheckBox(label);
        box.setOpaque(false);
        box.setForeground(WHITE);
        box.setFont(new Font("SansSerif", Font.PLAIN, 15));
        return box;
    }
}
