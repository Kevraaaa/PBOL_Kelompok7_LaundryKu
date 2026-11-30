package dao;

import config.DatabaseConnection;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import model.User;

public class UserDAO {
    private static final Logger LOGGER = Logger.getLogger(UserDAO.class.getName());

    public User login(String username, String password) {
        try {
            return loginOrThrow(username, password);
        } catch (SQLException | IOException exception) {
            LOGGER.log(Level.SEVERE, "Error saat login.", exception);
            return null;
        }
    }

    public User loginOrThrow(String username, String password) throws SQLException, IOException {
        String sql = "SELECT id_user, nama, username, role " +
                     "FROM users " +
                     "WHERE username = ? AND password = SHA2(?, 256) " +
                     "LIMIT 1";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setIdUser(rs.getInt("id_user"));
                    user.setNama(rs.getString("nama"));
                    user.setUsername(rs.getString("username"));
                    user.setRole(rs.getString("role"));
                    return user;
                }
            }
        }

        return null;
    }

    /** Role default untuk setiap akun baru yang mendaftar dari aplikasi. */
    public static final String ROLE_DEFAULT = "petugas";

    private static final String SQL_INSERT_USER =
            "INSERT INTO users (nama, username, password, role) " +
            "VALUES (?, ?, SHA2(?, 256), ?)";

    /**
     * Mendaftarkan akun baru dengan role default "petugas".
     *
     * @return {@code true} bila akun tersimpan, {@code false} bila username
     *         sudah dipakai.
     * @throws SQLException bila terjadi kegagalan database selain duplikasi username.
     */
    public boolean registerOrThrow(String nama, String username, String password)
            throws SQLException, IOException {
        String normalizedUsername = username == null ? "" : username.trim();

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (isUsernameTaken(conn, normalizedUsername)) {
                return false;
            }

            try (PreparedStatement stmt = conn.prepareStatement(SQL_INSERT_USER)) {
                stmt.setString(1, nama == null ? "" : nama.trim());
                stmt.setString(2, normalizedUsername);
                stmt.setString(3, password == null ? "" : password);
                stmt.setString(4, ROLE_DEFAULT);
                return stmt.executeUpdate() == 1;
            } catch (SQLIntegrityConstraintViolationException duplicate) {
                // Username bisa terpakai di antara pengecekan dan insert (race condition).
                LOGGER.log(Level.INFO, "Username sudah digunakan: {0}", normalizedUsername);
                return false;
            }
        }
    }

    /**
     * Memeriksa apakah username sudah dipakai. Bersifat case-insensitive sesuai
     * kolasi MySQL default, sehingga "Admin" dan "admin" dianggap sama.
     *
     * @throws SQLException bila query gagal dijalankan.
     */
    public boolean isUsernameTaken(String username) throws SQLException, IOException {
        try (Connection conn = DatabaseConnection.getConnection()) {
            return isUsernameTaken(conn, username == null ? "" : username.trim());
        }
    }

    private boolean isUsernameTaken(Connection conn, String username) throws SQLException {
        String sql = "SELECT 1 FROM users WHERE username = ? LIMIT 1";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<User> getAllUsers() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT id_user, nama, username, role FROM users ORDER BY id_user ASC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                User user = new User();
                user.setIdUser(rs.getInt("id_user"));
                user.setNama(rs.getString("nama"));
                user.setUsername(rs.getString("username"));
                user.setRole(rs.getString("role"));
                list.add(user);
            }
        } catch (SQLException | java.io.IOException e) {
            System.out.println("Error saat mengambil data users: " + e.getMessage());
        }

        return list;
    }
}