package view;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTextField;
import javax.swing.border.Border;

/** Shared visual style for LaundryKu's customer and service pages. */
public final class UIStyle {
    public static final Color NAVY = new Color(20, 52, 94);
    public static final Color BLUE = new Color(38, 112, 190);
    public static final Color BACKGROUND = new Color(244, 247, 251);
    public static final Color WHITE = Color.WHITE;
    public static final Color TEXT = new Color(36, 48, 65);
    public static final Color MUTED = new Color(105, 121, 142);
    public static final Color BORDER = new Color(227, 233, 241);
    public static final Color DANGER = new Color(190, 55, 55);
    public static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 26);
    public static final Font SUBTITLE_FONT = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 13);

    private UIStyle() { }

    public static Border cardBorder() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(16, 18, 16, 18));
    }

    public static JButton button(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(background);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setOpaque(true);
        return button;
    }

    public static JTextField searchField(String placeholder) {
        JTextField field = new JTextField();
        field.setFont(BODY_FONT);
        field.setToolTipText(placeholder);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(9, 12, 9, 12)));
        return field;
    }
}
