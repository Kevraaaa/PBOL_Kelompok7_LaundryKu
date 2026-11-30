package controller;

import dao.DashboardDAO;
import dao.UserDAO;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import model.DashboardStats;
import model.RecentTransaction;
import model.User;
import view.Dashboard;
import view.Login;
import view.Registrasi;

public class AppController {
    private static final Logger LOGGER = Logger.getLogger(AppController.class.getName());
    private static final String LOGIN_CARD = "login";
    private static final String REGISTER_CARD = "registrasi";
    private static final String DASHBOARD_CARD = "dashboard";

    private final JFrame frame = new JFrame("LaundryKu");
    private final JPanel cards = new JPanel(new CardLayout());
    private final CardLayout cardLayout = (CardLayout) cards.getLayout();
    private final UserDAO userDAO = new UserDAO();
    private final DashboardDAO dashboardDAO = new DashboardDAO();
    private final Login loginView = new Login(this::authenticate);
    private final Registrasi registrasiView = new Registrasi(this::register);
    private Dashboard dashboardView;

    public void start() {
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setMinimumSize(new Dimension(900, 700));
        frame.setSize(1180, 800);
        loginView.setOnRegisterRequested(this::openRegistrasi);
        registrasiView.setOnBackRequested(this::showLogin);
        cards.add(loginView, LOGIN_CARD);
        cards.add(registrasiView, REGISTER_CARD);
        frame.setContentPane(cards);
        frame.setLocationRelativeTo(null);
        cardLayout.show(cards, LOGIN_CARD);
        frame.setVisible(true);
    }

    private void authenticate(String username, char[] enteredPassword) {
        char[] password = enteredPassword.clone();
        Arrays.fill(enteredPassword, '\0');
        loginView.clearPassword();
        loginView.setLoading(true);

        new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws Exception {
                try {
                    return userDAO.loginOrThrow(username, new String(password));
                } finally {
                    Arrays.fill(password, '\0');
                }
            }

            @Override
            protected void done() {
                loginView.setLoading(false);
                try {
                    User user = get();
                    if (user == null) {
                        loginView.showLoginError();
                        return;
                    }
                    openDashboard(user);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    LOGGER.log(Level.SEVERE, "Proses autentikasi terhenti.", exception);
                    loginView.showMessage("Proses login terhenti. Silakan coba lagi.");
                } catch (ExecutionException exception) {
                    LOGGER.log(Level.SEVERE, "Autentikasi gagal karena masalah database.", exception.getCause());
                    loginView.showMessage("Tidak dapat mengakses database. Periksa konfigurasi koneksi.");
                    loginView.clearPassword();
                }
            }
        }.execute();
    }

    private void openRegistrasi() {
        registrasiView.clearForm();
        cardLayout.show(cards, REGISTER_CARD);
        registrasiView.focusNama();
    }

    private void showLogin() {
        loginView.prepareAfterRegister();
        cardLayout.show(cards, LOGIN_CARD);
    }

    private void register(String nama, String username, char[] enteredPassword, char[] enteredConfirm) {
        String password = new String(enteredPassword);
        Arrays.fill(enteredPassword, '\0');
        Arrays.fill(enteredConfirm, '\0');

        final String namaLengkap = nama;
        final String namaUser = username;
        registrasiView.setLoading(true);

        new SwingWorker<Boolean, Void>() {
            private String syncMessage;

            @Override
            protected Boolean doInBackground() throws Exception {
                try {
                    return userDAO.registerOrThrow(namaLengkap, namaUser, password);
                } catch (SQLException | java.io.IOException exception) {
                    LOGGER.log(Level.SEVERE, "Registrasi gagal karena masalah database.", exception);
                    syncMessage = "Tidak dapat mengakses database. Periksa konfigurasi koneksi.";
                    return false;
                }
            }

            @Override
            protected void done() {
                registrasiView.setLoading(false);
                try {
                    boolean created = get();
                    if (syncMessage != null) {
                        registrasiView.showError(syncMessage);
                        return;
                    }
                    if (!created) {
                        registrasiView.showError("Username \"" + namaUser + "\" sudah digunakan. Pilih username lain.");
                        return;
                    }
                    loginView.showMessage(
                            "Registrasi berhasil, silakan masuk.",
                            view.LoginCard.SUCCESS);
                    showLogin();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    LOGGER.log(Level.SEVERE, "Proses registrasi terhenti.", exception);
                    registrasiView.showError("Proses registrasi terhenti. Silakan coba lagi.");
                } catch (ExecutionException exception) {
                    LOGGER.log(Level.SEVERE, "Registrasi gagal.", exception.getCause());
                    registrasiView.showError("Registrasi gagal. Silakan coba lagi.");
                }
            }
        }.execute();
    }

    private void openDashboard(User user) {
        if (dashboardView != null) {
            cards.remove(dashboardView);
        }
        dashboardView = new Dashboard(user, this::logout);
        cards.add(dashboardView, DASHBOARD_CARD);
        cardLayout.show(cards, DASHBOARD_CARD);
        loadDashboardData(dashboardView);
    }

    private void loadDashboardData(Dashboard target) {
        new SwingWorker<DashboardData, Void>() {
            @Override
            protected DashboardData doInBackground() throws Exception {
                return new DashboardData(
                        dashboardDAO.getStats(),
                        dashboardDAO.getRecentTransactions());
            }

            @Override
            protected void done() {
                try {
                    DashboardData data = get();
                    target.showData(data.stats, data.transactions);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    LOGGER.log(Level.SEVERE, "Pemuatan dashboard terhenti.", exception);
                    target.showLoadError();
                } catch (ExecutionException exception) {
                    LOGGER.log(Level.SEVERE, "Gagal memuat data dashboard.", exception.getCause());
                    target.showLoadError();
                }
            }
        }.execute();
    }

    private void logout() {
        if (dashboardView != null) {
            cards.remove(dashboardView);
            dashboardView = null;
        }
        loginView.clearPassword();
        loginView.showMessage(" ");
        cardLayout.show(cards, LOGIN_CARD);
    }

    private static final class DashboardData {
        private final DashboardStats stats;
        private final List<RecentTransaction> transactions;

        private DashboardData(DashboardStats stats, List<RecentTransaction> transactions) {
            this.stats = stats;
            this.transactions = transactions;
        }
    }
}
