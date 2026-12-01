package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.util.Arrays;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class Login extends JPanel {
    public interface LoginListener {
        void onLogin(String username, char[] password);
    }

    private final JTextField usernameField = new JTextField(22);
    private final JPasswordField passwordField = new JPasswordField(22);
    private final JButton loginButton = new JButton("Masuk ke Dashboard");
    private final JLabel messageLabel = new JLabel(" ", SwingConstants.CENTER);
    private final JCheckBox showPasswordBox = new JCheckBox("Tampilkan password");
    private final JCheckBox rememberMeBox = new JCheckBox("Ingat saya");

    private Runnable onRegisterRequested;

    public Login(LoginListener listener) {
        setLayout(new BorderLayout());
        setBackground(LoginCard.BG_LIGHT);
        setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));

        JPanel page = LoginCard.background();
        JPanel card = LoginCard.card(440, 560);

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridx = 0;
        constraints.fill = GridBagConstraints.HORIZONTAL;
        constraints.weightx = 1;
        constraints.insets = new Insets(6, 0, 6, 0);

        LoginCard.brandHeader("Masuk untuk mengelola operasional laundry", constraints, card);

        constraints.insets = new Insets(0, 0, 4, 0);
        LoginCard.addRow(card, constraints, LoginCard.fieldLabel("Username"), 2);
        LoginCard.styleField(usernameField);
        constraints.insets = new Insets(0, 0, 16, 0);
        LoginCard.addRow(card, constraints, usernameField, 3);

        constraints.insets = new Insets(0, 0, 4, 0);
        LoginCard.addRow(card, constraints, LoginCard.fieldLabel("Password"), 4);
        LoginCard.styleField(passwordField);
        constraints.insets = new Insets(0, 0, 8, 0);
        LoginCard.addRow(card, constraints, passwordField, 5);

        JPanel optionsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        optionsRow.setOpaque(false);
        LoginCard.styleCheckbox(showPasswordBox);
        LoginCard.styleCheckbox(rememberMeBox);
        optionsRow.add(showPasswordBox);
        optionsRow.add(Box.createHorizontalStrut(16));
        optionsRow.add(rememberMeBox);
        constraints.insets = new Insets(0, 0, 14, 0);
        LoginCard.addRow(card, constraints, optionsRow, 6);

        showPasswordBox.addActionListener(event -> {
            boolean show = showPasswordBox.isSelected();
            if (show) {
                passwordField.setEchoChar((char) 0);
            } else {
                passwordField.setEchoChar('\u25CF');
            }
        });

        // JLabel biasa akan memotong teks panjang (lebar kartu terbatas), jadi
        // pesan peringatan memakai HTML agar otomatis turun baris dan tetap utuh.
        messageLabel.setText(" ");
        messageLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        messageLabel.setForeground(LoginCard.ERROR);
        messageLabel.setHorizontalAlignment(SwingConstants.LEFT);
        constraints.insets = new Insets(0, 0, 14, 0);
        LoginCard.addRow(card, constraints, messageLabel, 7);

        LoginCard.stylePrimaryButton(loginButton, "Masuk ke Dashboard");
        loginButton.addActionListener(event -> {
            String username = usernameField.getText().trim();
            char[] password = passwordField.getPassword();
            if (username.isEmpty() && password.length == 0) {
                Arrays.fill(password, '\0');
                showError("Username dan password belum diisi.");
                usernameField.requestFocusInWindow();
                return;
            }
            if (username.isEmpty()) {
                Arrays.fill(password, '\0');
                showError("Username belum diisi.");
                usernameField.requestFocusInWindow();
                return;
            }
            if (password.length == 0) {
                showError("Password belum diisi.");
                passwordField.requestFocusInWindow();
                return;
            }
            showMessage(" ", LoginCard.ERROR);
            listener.onLogin(username, password);
        });
        LoginCard.addRow(card, constraints, loginButton, 8);

        JPanel registerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 0));
        registerRow.setOpaque(false);
        JLabel registerPrompt = new JLabel("Belum punya akun?");
        registerPrompt.setFont(new Font("SansSerif", Font.PLAIN, 12));
        registerPrompt.setForeground(LoginCard.MUTED);
        JLabel registerLink = LoginCard.link("Daftar", this::requestRegister);
        registerRow.add(registerPrompt);
        registerRow.add(registerLink);
        constraints.insets = new Insets(0, 0, 0, 0);
        LoginCard.addRow(card, constraints, registerRow, 9);

        constraints.insets = new Insets(14, 0, 0, 0);
        LoginCard.addRow(card, constraints, LoginCard.footer(), 10);

        LoginCard.addCentered(page, card);
        add(page, BorderLayout.CENTER);

        DocumentListener fieldListener = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { checkFields(); }
            @Override public void removeUpdate(DocumentEvent e) { checkFields(); }
            @Override public void changedUpdate(DocumentEvent e) { checkFields(); }
        };
        usernameField.getDocument().addDocumentListener(fieldListener);
        passwordField.getDocument().addDocumentListener(fieldListener);
        checkFields();
    }

    private void requestRegister() {
        if (onRegisterRequested != null) {
            onRegisterRequested.run();
        }
    }

    /** Dipanggil controller saat pengguna menekan tautan "Daftar". */
    public void setOnRegisterRequested(Runnable handler) {
        this.onRegisterRequested = handler;
    }

    private void checkFields() {
        boolean ready = checkFieldsReady();
        // Tombol tetap bisa diklik walau belum lengkap, agar user mendapat pesan
        // peringatan yang jelas (password belum diisi / username belum diisi).
        loginButton.setEnabled(true);
        if (!ready) {
            loginButton.setBackground(LoginCard.NAVY_DARK);
        } else {
            loginButton.setBackground(LoginCard.BLUE);
        }
    }

    public void setLoading(boolean loading) {
        loginButton.setEnabled(!loading);
        loginButton.setText(loading ? "Memeriksa..." : "Masuk ke Dashboard");
        if (loading) {
            loginButton.setBackground(LoginCard.NAVY_DARK);
        } else {
            loginButton.setBackground(checkFieldsReady() ? LoginCard.BLUE : LoginCard.NAVY_DARK);
        }
    }

    /** Peringatan kredensial salah (username tidak ada atau password salah). */
    public void showLoginError() {
        clearPassword();
        showError("Password Anda salah atau username tidak terdaftar.");
        passwordField.requestFocusInWindow();
    }

    private static String toHtml(String message) {
        if (message.trim().isEmpty()) {
            return message;
        }
        return "<html><div style='width:300px;text-align:center;'>" + message.replace(" ", "&nbsp;") + "</div></html>";
    }

    /** Menampilkan pesan peringatan berwarna merah. */
    public void showError(String message) {
        messageLabel.setText(toHtml(message));
        messageLabel.setForeground(LoginCard.ERROR);
    }

    private boolean checkFieldsReady() {
        return !usernameField.getText().trim().isEmpty()
                && passwordField.getPassword().length > 0;
    }

    public void showMessage(String message) {
        messageLabel.setText(toHtml(message));
        messageLabel.setForeground(LoginCard.ERROR);
    }

    public void showMessage(String message, Color color) {
        messageLabel.setText(toHtml(message));
        messageLabel.setForeground(color);
    }

    public void clearPassword() {
        passwordField.setText("");
        showMessage(" ", LoginCard.ERROR);
    }

    /** Mengosongkan form saat pengguna kembali dari halaman registrasi. */
    public void prepareAfterRegister() {
        usernameField.setText("");
        clearPassword();
        showMessage(" " , LoginCard.ERROR);
        usernameField.requestFocusInWindow();
    }
}
