package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Komponen tampilan bersama untuk halaman autentikasi (Login dan Registrasi)
 * agar kedua halaman memiliki desain yang konsisten.
 */
public final class LoginCard {
    static final Color NAVY = new Color(20, 52, 94);
    static final Color NAVY_DARK = new Color(13, 36, 65);
    public static final Color BLUE = new Color(38, 112, 190);
    static final Color BLUE_HOVER = new Color(30, 90, 150);
    static final Color MUTED = new Color(105, 121, 142);
    static final Color BORDER = new Color(222, 230, 239);
    static final Color BORDER_FOCUS = new Color(38, 112, 190);
    static final Color BG_LIGHT = new Color(241, 246, 252);
    public static final Color ERROR = new Color(184, 55, 55);
    public static final Color SUCCESS = new Color(38, 128, 84);
    static final Color INPUT_BG = Color.WHITE;

    /** Tinggi standar tombol utama pada halaman autentikasi. */
    public static final int BUTTON_HEIGHT = 44;

    private LoginCard() {
    }

    /** Latar halaman yang sama untuk Login dan Registrasi. */
    public static JPanel background() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_LIGHT);
        panel.setBorder(new EmptyBorder(0, 0, 0, 0));

        JPanel topAccent = new JPanel();
        topAccent.setBackground(NAVY);
        topAccent.setPreferredSize(new Dimension(0, 4));
        panel.add(topAccent, BorderLayout.NORTH);
        return panel;
    }

    /** Kartu putih berbingkai yang menjadi wadah form. */
    public static JPanel card(int width, int height) {
        JPanel card = new JPanel(new java.awt.GridBagLayout());
        card.setBackground(INPUT_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(40, 44, 36, 44)));
        card.setPreferredSize(new Dimension(width, height));
        return card;
    }

    /** Membungkus kartu dengan ruang tepi lalu menaruhnya di tengah halaman. */
    public static void addCentered(JPanel page, JPanel card) {
        JPanel shadow = new JPanel(new BorderLayout());
        shadow.setBackground(BG_LIGHT);
        shadow.setBorder(new EmptyBorder(8, 8, 8, 8));
        shadow.add(card, BorderLayout.CENTER);

        JPanel center = new JPanel(new java.awt.GridBagLayout());
        center.setOpaque(false);
        java.awt.GridBagConstraints constraints = new java.awt.GridBagConstraints();
        constraints.gridx = 0;
        constraints.gridy = 0;
        center.add(shadow, constraints);
        page.add(center, BorderLayout.CENTER);
    }

    /** Header merek "LaundryKu" dengan subjudul. */
    public static JPanel brandHeader(String subtitleText, java.awt.GridBagConstraints constraints,
            JPanel card) {
        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        brandRow.setOpaque(false);
        JLabel brandIcon = new JLabel("\u270F");
        brandIcon.setFont(new Font("SansSerif", Font.PLAIN, 30));
        brandIcon.setForeground(BLUE);
        JLabel brand = new JLabel("LaundryKu");
        brand.setFont(new Font("SansSerif", Font.BOLD, 30));
        brand.setForeground(NAVY);
        brandRow.add(brandIcon);
        brandRow.add(brand);
        constraints.insets = new java.awt.Insets(0, 0, 8, 0);
        addRow(card, constraints, brandRow, 0);

        JLabel subtitle = new JLabel(subtitleText, SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(MUTED);
        constraints.insets = new java.awt.Insets(0, 0, 26, 0);
        addRow(card, constraints, subtitle, 1);
        return brandRow;
    }

    public static void addRow(JPanel panel, java.awt.GridBagConstraints constraints,
            java.awt.Component component, int row) {
        constraints.gridy = row;
        panel.add(component, constraints);
    }

    public static JLabel fieldLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(NAVY);
        return label;
    }

    public static void styleField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setForeground(NAVY);
        field.setBackground(INPUT_BG);
        field.setBorder(fieldBorder(BORDER));
        field.setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
        addFocusEffect(field);
    }

    public static void styleField(JPasswordField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setForeground(NAVY);
        field.setBackground(INPUT_BG);
        field.setEchoChar('\u25CF');
        field.setBorder(fieldBorder(BORDER));
        field.setCursor(Cursor.getPredefinedCursor(Cursor.TEXT_CURSOR));
        addFocusEffect(field);
    }

    private static javax.swing.border.Border fieldBorder(Color color) {
        return BorderFactory.createCompoundBorder(
                new LineBorder(color, 1, true),
                BorderFactory.createEmptyBorder(11, 14, 11, 14));
    }

    private static void addFocusEffect(JTextField field) {
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(fieldBorder(BORDER_FOCUS));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(fieldBorder(BORDER));
            }
        });
    }

    public static void styleCheckbox(JCheckBox box) {
        box.setFont(new Font("SansSerif", Font.PLAIN, 12));
        box.setForeground(MUTED);
        box.setBackground(INPUT_BG);
        box.setFocusPainted(false);
        box.setBorder(BorderFactory.createEmptyBorder(2, 4, 2, 4));
        box.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    public static void stylePrimaryButton(JButton button, String text) {
        button.setText(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(BLUE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(0, BUTTON_HEIGHT));
        button.setOpaque(true);
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled())
                    button.setBackground(BLUE_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (button.isEnabled())
                    button.setBackground(BLUE);
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (button.isEnabled())
                    button.setBackground(NAVY_DARK);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (button.isEnabled())
                    button.setBackground(BLUE_HOVER);
            }
        });
    }

    /** Tombol sekunder bergaya outline navy (mis. "Kembali ke Login"). */
    public static void styleSecondaryButton(JButton button, String text) {
        button.setText(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setForeground(NAVY);
        button.setBackground(INPUT_BG);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER, 1, true),
                BorderFactory.createEmptyBorder(13, 16, 13, 16)));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(0, BUTTON_HEIGHT));
        button.setOpaque(true);
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled())
                    button.setBackground(BG_LIGHT);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (button.isEnabled())
                    button.setBackground(INPUT_BG);
            }
        });
    }

    /** Membuat label tautan yang bisa diklik (warna biru + kursor tangan). */
    public static JLabel link(String text, Runnable action) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 12));
        label.setForeground(BLUE);
        label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (label.isEnabled())
                    action.run();
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                label.setForeground(BLUE_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                label.setForeground(BLUE);
            }
        });
        return label;
    }

    public static JLabel footer() {
        JLabel footer = new JLabel("\u00A9 2026 LaundryKu. Sistem Manajemen Laundry.", SwingConstants.CENTER);
        footer.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footer.setForeground(MUTED);
        return footer;
    }
}
