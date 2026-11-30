package dao;

import config.DatabaseConnection;
import model.Pembayaran;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PembayaranDAO {

    public int insertPembayaran(Pembayaran pembayaran)
            throws SQLException, IOException {

        String sql = "INSERT INTO pembayaran " +
                "(id_transaksi, tanggal_bayar, jumlah_bayar, " +
                "metode_pembayaran, status_pembayaran) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, pembayaran.getIdTransaksi());
            stmt.setObject(2, pembayaran.getTanggalBayar());
            stmt.setBigDecimal(3, pembayaran.getJumlahBayar());
            stmt.setString(4, pembayaran.getMetodePembayaran());
            stmt.setString(5, pembayaran.getStatusPembayaran());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

            throw new SQLException("ID pembayaran gagal diperoleh.");
        }
    }

    public List<Pembayaran> getPembayaranByTransaksi(int idTransaksi)
            throws SQLException, IOException {

        List<Pembayaran> list = new ArrayList<>();

        String sql = "SELECT * FROM pembayaran " +
                "WHERE id_transaksi = ? " +
                "ORDER BY tanggal_bayar DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idTransaksi);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    Pembayaran pembayaran = new Pembayaran();

                    pembayaran.setIdPembayaran(
                            rs.getInt("id_pembayaran"));

                    pembayaran.setIdTransaksi(
                            rs.getInt("id_transaksi"));

                    Timestamp tanggal = rs.getTimestamp("tanggal_bayar");

                    if (tanggal != null) {
                        pembayaran.setTanggalBayar(
                                tanggal.toLocalDateTime());
                    }

                    pembayaran.setJumlahBayar(
                            rs.getBigDecimal("jumlah_bayar"));

                    pembayaran.setMetodePembayaran(
                            rs.getString("metode_pembayaran"));

                    pembayaran.setStatusPembayaran(
                            rs.getString("status_pembayaran"));

                    list.add(pembayaran);
                }
            }
        }

        return list;
    }

    public BigDecimal getTotalPembayaran(int idTransaksi)
            throws SQLException, IOException {

        String sql = "SELECT COALESCE(SUM(jumlah_bayar), 0) " +
                "AS total_bayar FROM pembayaran " +
                "WHERE id_transaksi = ? " +
                "AND status_pembayaran = 'berhasil'";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idTransaksi);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total_bayar");
                }
            }
        }

        return BigDecimal.ZERO;
    }

    public BigDecimal getTotalTagihan(int idTransaksi)
            throws SQLException, IOException {

        String sql = "SELECT total_harga FROM transaksi " +
                "WHERE id_transaksi = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idTransaksi);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total_harga");
                }
            }
        }

        throw new SQLException("Transaksi tidak ditemukan.");
    }
}