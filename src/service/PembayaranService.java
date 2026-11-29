package service;

import dao.PembayaranDAO;
import model.Pembayaran;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class PembayaranService {

    private final PembayaranDAO pembayaranDAO =
            new PembayaranDAO();

    public BigDecimal getSisaTagihan(int idTransaksi)
            throws SQLException, IOException {

        BigDecimal totalTagihan =
                pembayaranDAO.getTotalTagihan(idTransaksi);

        BigDecimal totalBayar =
                pembayaranDAO.getTotalPembayaran(idTransaksi);

        return totalTagihan.subtract(totalBayar);
    }

    public int bayar(int idTransaksi,
                     BigDecimal jumlahBayar,
                     String metodePembayaran)
            throws SQLException, IOException {

        if (idTransaksi <= 0) {
            throw new IllegalArgumentException(
                    "ID transaksi tidak valid.");
        }

        if (jumlahBayar == null || jumlahBayar.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah pembayaran harus lebih dari 0.");
        }

        if (jumlahBayar.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException(
                    "Jumlah pembayaran maksimal 2 angka desimal.");
        }

        if (metodePembayaran == null || !List.of(
                "tunai", "transfer", "qris")
                .contains(metodePembayaran)) {

            throw new IllegalArgumentException(
                    "Metode pembayaran tidak valid.");
        }

        BigDecimal sisaTagihan = getSisaTagihan(idTransaksi);

        if (sisaTagihan.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Transaksi sudah lunas.");
        }

        if (jumlahBayar.compareTo(sisaTagihan) > 0) {
            throw new IllegalArgumentException(
                    "Pembayaran melebihi sisa tagihan.");
        }

        Pembayaran pembayaran = new Pembayaran();

        pembayaran.setIdTransaksi(idTransaksi);
        pembayaran.setTanggalBayar(LocalDateTime.now());
        pembayaran.setJumlahBayar(jumlahBayar);
        pembayaran.setMetodePembayaran(metodePembayaran);
        pembayaran.setStatusPembayaran("berhasil");

        return pembayaranDAO.insertPembayaran(pembayaran);
    }

    public String getStatusPelunasan(int idTransaksi)
            throws SQLException, IOException {

        BigDecimal totalBayar =
                pembayaranDAO.getTotalPembayaran(idTransaksi);

        BigDecimal sisaTagihan = getSisaTagihan(idTransaksi);

        if (sisaTagihan.signum() <= 0) {
            return "Lunas";
        }

        if (totalBayar.signum() == 0) {
            return "Belum Bayar";
        }

        return "Belum Lunas";
    }

    public List<Pembayaran> getRiwayatPembayaran(int idTransaksi)
            throws SQLException, IOException {

        return pembayaranDAO.getPembayaranByTransaksi(idTransaksi);
    }
}
