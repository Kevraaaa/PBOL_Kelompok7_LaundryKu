package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/**
 * Halaman registrasi akun baru. Akun yang dibuat selalu memiliki role
 * "petugas" (tidak ada pilihan role di form).
 */
public class Registrasi extends JPanel {
    public interface RegistrasiListener {
        void onRegister(String nama, String username, char[] password, char[] confirmPassword);
    }

    private final JTextField namaField = new JTextField(22);
    private final JTextField usernameField = new JTextField(22);
    private final JPasswordField passwordField = new JPasswordField(22);
    private final JPasswordField confirmPasswordField = new JPasswordField(22);
    private final JCheckBox showPasswordBox = new JCheckBox("Tampilkan password");
    private final JButton registerButton = new JButton("Daftar");
    private final JButton backButton = new JButton("Kembali ke Login");
    private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);

    private Runnable onBackRequested;
    private RegistrasiListener listener;

    public Registrasi(RegistrasiListener listener) {
        this.listener = listener;

        setLayout(new BorderLayout());
        setBackground(LoginCard.BG_LIGHT);
        setBorder(BorderFactory.createEmptyBorder());

        JPanel page = LoginCard.background();
        JPanel card = LoginCard.card(440, 660);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        constraints.insets = new Insets(6, 0, 6, 0);

        LoginCard.brandHeader("Buat akun untuk mengelola operasional laundry", constraints, card);

        constraints.insets = new Insets(0, 0, 4, 0);
        LoginCard.addRow(card, constraints, LoginCard.fieldLabel("Nama Lengkap"), 2);
        LoginCard.styleField(namaField);
        constraints.insets = new Insets(0, 0, 14, 0);
        LoginCard.addRow(card, constraints, namaField, 3);

        constraints.insets = new Insets(0, 0, 4, 0);
        LoginCard.addRow(card, constraints, LoginCard.fieldLabel("Username"), 4);
        LoginCard.styleField(usernameField);
        constraints.insets = new Insets(0, 0, 14, 0);
        LoginCard.addRow(card, constraints, usernameField, 5);

        constraints.insets = new Insets(0, 0, 4, 0);
        LoginCard.addRow(card, constraints, LoginCard.fieldLabel("Password"), 6);
        LoginCard.styleField(passwordField);
        constraints.insets = new Insets(0, 0, 14, 0);
        LoginCard.addRow(card, constraints, passwordField, 7);

        constraints.insets = new Insets(0, 0, 4, 0);
        LoginCard.addRow(card, constraints, LoginCard.fieldLabel("Konfirmasi Password"), 8);
        LoginCard.styleField(confirmPasswordField);
        constraints.insets = new Insets(0, 0, 8, 0);
        LoginCard.addRow(card, constraints, confirmPasswordField, 9);

        JPanel optionsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        optionsRow.setOpaque(false);
        LoginCard.styleCheckbox(showPasswordBox);
        optionsRow.add(showPasswordBox);
        constraints.insets = new Insets(0, 0, 12, 0);
        LoginCard.addRow(card, constraints, optionsRow, 10);

        showPasswordBox.addActionListener(event -> {
            char echo = showPasswordBox.isSelected() ? (char) 0 : '\u25CF';
            passwordField.setEchoChar(echo);
            confirmPasswordField.setEchoChar(echo);
        });

        messageLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        messageLabel.setForeground(LoginCard.ERROR);
        constraints.insets = new Insets(0, 0, 12, 0);
        LoginCard.addRow(card, constraints, messageLabel, 11);

        LoginCard.stylePrimaryButton(registerButton, "Daftar");
        registerButton.addActionListener(event -> submit());
        constraints.insets = new Insets(0, 0, 10, 0);
        LoginCard.addRow(card, constraints, registerButton, 12);

        LoginCard.styleSecondaryButton(backButton, "Kembali ke Login");
        backButton.addActionListener(event -> requestBack());
        constraints.insets = new Insets(0, 0, 0, 0);
        LoginCard.addRow(card, constraints, backButton, 13);

        constraints.insets = new Insets(14, 0, 0, 0);
        LoginCard.addRow(card, constraints, LoginCard.footer(), 14);

        LoginCard.addCentered(page, card);
        add(page, BorderLayout.CENTER);

        DocumentListener fieldListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                clearMessageOnEdit();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                clearMessageOnEdit();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                clearMessageOnEdit();
            }
        };
        namaField.getDocument().addDocumentListener(fieldListener);
        usernameField.getDocument().addDocumentListener(fieldListener);
        passwordField.getDocument().addDocumentListener(fieldListener);
        confirmPasswordField.getDocument().addDocumentListener(fieldListener);
    }

    private void clearMessageOnEdit() {
        if (!messageLabel.getText().trim().isEmpty()) {
            showMessage(" ", LoginCard.ERROR);
        }
    }

    private void submit() {
        String nama = namaField.getText().trim();
        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();
        char[] confirmPassword = confirmPasswordField.getPassword();

        String validationError = validate(nama, username, password, confirmPassword);
        if (validationError != null) {
            wipe(password);
            wipe(confirmPassword);
            showMessage(validationError, LoginCard.ERROR);
            return;
        }

        if (listener != null) {
            // Listener bertanggung jawab mengosongkan array password.
            listener.onRegister(nama, username, password, confirmPassword);
        } else {
            wipe(password);
            wipe(confirmPassword);
        }
    }

    /** Validasi di sisi UI; keunikan username tetap diperiksa ke database. */
    static String validate(String nama, String username, char[] password, char[] confirmPassword) {
        if (nama.isEmpty()) {
            return "Nama lengkap wajib diisi.";
        }
        if (username.isEmpty()) {
            return "Username wajib diisi.";
        }
        if (!username.matches("[A-Za-z0-9._]{3,50}")) {
            return "Username 3-50 karakter, hanya huruf, angka, titik, atau garis bawah.";
        }
        if (password.length < 6) {
            return "Password minimal 6 karakter.";
        }
        if (!Arrays.equals(password, confirmPassword)) {
            return "Konfirmasi password tidak sama.";
        }
        return null;
    }

    private static void wipe(char[] value) {
        if (value != null) {
            Arrays.fill(value, '\0');
        }
    }

    private void requestBack() {
        if (onBackRequested != null) {
            onBackRequested.run();
        }
    }

    /** Dipanggil controller saat pengguna menekan "Kembali ke Login". */
    public void setOnBackRequested(Runnable handler) {
        this.onBackRequested = handler;
    }

    /**
     * Mengosongkan form dan memusatkan fokus. Dipanggil controller saat halaman
     * registrasi ditampilkan atau setelah pendaftaran berhasil.
     */
    public void clearForm() {
        namaField.setText("");
        usernameField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        showPasswordBox.setSelected(false);
        passwordField.setEchoChar('\u25CF');
        confirmPasswordField.setEchoChar('\u25CF');
        showMessage(" ", LoginCard.ERROR);
    }

    public void focusNama() {
        namaField.requestFocusInWindow();
    }

    public void setLoading(boolean loading) {
        registerButton.setEnabled(!loading);
        backButton.setEnabled(!loading);
        namaField.setEnabled(!loading);
        usernameField.setEnabled(!loading);
        passwordField.setEnabled(!loading);
        confirmPasswordField.setEnabled(!loading);
        registerButton.setText(loading ? "Menyimpan..." : "Daftar");
    }

    public void showMessage(String message, Color color) {
        messageLabel.setText(message);
        messageLabel.setForeground(color);
    }

    public void showError(String message) {
        showMessage(message, LoginCard.ERROR);
    }

    public void showSuccess(String message) {
        showMessage(message, LoginCard.SUCCESS);
    }
}
