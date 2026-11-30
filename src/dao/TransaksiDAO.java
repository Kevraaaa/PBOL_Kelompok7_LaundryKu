package dao;

import config.DatabaseConnection;
import model.Transaksi;
import model.DetailTransaksi;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransaksiDAO {

    public int insertTransaksi(Transaksi transaksi,
                               List<DetailTransaksi> daftarDetail)
            throws SQLException, IOException {

        String sqlTransaksi = "INSERT INTO transaksi " +
                "(kode_transaksi, id_pelanggan, id_user, " +
                "tanggal_masuk, estimasi_selesai, total_harga, " +
                "status_laundry, catatan) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String sqlDetail = "INSERT INTO detail_transaksi " +
                "(id_transaksi, id_layanan, berat_kg, " +
                "harga_per_kg, subtotal) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                int idTransaksi;

                try (PreparedStatement stmt = conn.prepareStatement(
                        sqlTransaksi, Statement.RETURN_GENERATED_KEYS)) {

                    stmt.setString(1, transaksi.getKodeTransaksi());
                    stmt.setInt(2, transaksi.getIdPelanggan());
                    stmt.setInt(3, transaksi.getIdUser());
                    stmt.setObject(4, transaksi.getTanggalMasuk());
                    stmt.setObject(5, transaksi.getEstimasiSelesai());
                    stmt.setBigDecimal(6, transaksi.getTotalHarga());
                    stmt.setString(7, transaksi.getStatusLaundry());
                    stmt.setString(8, transaksi.getCatatan());

                    stmt.executeUpdate();

                    try (ResultSet rs = stmt.getGeneratedKeys()) {
                        if (rs.next()) {
                            idTransaksi = rs.getInt(1);
                        } else {
                            throw new SQLException(
                                    "ID transaksi gagal diperoleh.");
                        }
                    }
                }

                try (PreparedStatement stmt =
                             conn.prepareStatement(sqlDetail)) {

                    for (DetailTransaksi detail : daftarDetail) {
                        stmt.setInt(1, idTransaksi);
                        stmt.setInt(2, detail.getIdLayanan());
                        stmt.setBigDecimal(3, detail.getBeratKg());
                        stmt.setBigDecimal(4, detail.getHargaPerKg());
                        stmt.setBigDecimal(5, detail.getSubtotal());

                        stmt.addBatch();
                    }

                    stmt.executeBatch();
                }

                conn.commit();
                return idTransaksi;

            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Transaksi> getAllTransaksi()
            throws SQLException, IOException {

        List<Transaksi> list = new ArrayList<>();

        String sql = "SELECT * FROM transaksi " +
                     "ORDER BY id_transaksi DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Transaksi transaksi = new Transaksi();

                transaksi.setIdTransaksi(rs.getInt("id_transaksi"));
                transaksi.setKodeTransaksi(rs.getString("kode_transaksi"));
                transaksi.setIdPelanggan(rs.getInt("id_pelanggan"));
                transaksi.setIdUser(rs.getInt("id_user"));

                Timestamp masuk = rs.getTimestamp("tanggal_masuk");
                if (masuk != null) {
                    transaksi.setTanggalMasuk(masuk.toLocalDateTime());
                }

                Date estimasi = rs.getDate("estimasi_selesai");
                if (estimasi != null) {
                    transaksi.setEstimasiSelesai(estimasi.toLocalDate());
                }

                Timestamp selesai = rs.getTimestamp("tanggal_selesai");
                if (selesai != null) {
                    transaksi.setTanggalSelesai(selesai.toLocalDateTime());
                }

                transaksi.setTotalHarga(rs.getBigDecimal("total_harga"));
                transaksi.setStatusLaundry(rs.getString("status_laundry"));
                transaksi.setCatatan(rs.getString("catatan"));

                list.add(transaksi);
            }
        }

        return list;
    }

    public boolean updateStatus(int idTransaksi, String status)
            throws SQLException, IOException {

        String sql = "UPDATE transaksi SET status_laundry = ?, " +
                "tanggal_selesai = CASE " +
                "WHEN ? = 'selesai' THEN " +
                "COALESCE(tanggal_selesai, CURRENT_TIMESTAMP) " +
                "ELSE tanggal_selesai END " +
                "WHERE id_transaksi = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, status);
            stmt.setString(2, status);
            stmt.setInt(3, idTransaksi);

            return stmt.executeUpdate() > 0;
        }
    }
}