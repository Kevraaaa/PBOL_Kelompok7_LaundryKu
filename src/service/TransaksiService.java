package service;

import dao.TransaksiDAO;
import model.Transaksi;
import model.DetailTransaksi;
import model.Layanan;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class TransaksiService {

    private final TransaksiDAO transaksiDAO = new TransaksiDAO();

    public String generateKodeTransaksi() {
        return "TRX-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 20)
                .toUpperCase();
    }

    public BigDecimal hitungSubtotal(BigDecimal beratKg,
                                     BigDecimal hargaPerKg) {

        if (beratKg == null || beratKg.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Berat laundry harus lebih dari 0 kg.");
        }

        if (beratKg.stripTrailingZeros().scale() > 2
                || beratKg.compareTo(new BigDecimal("999999.99")) > 0) {
            throw new IllegalArgumentException(
                    "Berat laundry melebihi batas atau presisi database.");
        }

        if (hargaPerKg == null || hargaPerKg.signum() <= 0) {
            throw new IllegalArgumentException(
                    "Harga layanan harus lebih dari 0.");
        }

        BigDecimal subtotal = beratKg.multiply(hargaPerKg)
                .setScale(2, RoundingMode.HALF_UP);

        if (subtotal.compareTo(new BigDecimal("9999999999.99")) > 0) {
            throw new IllegalArgumentException(
                    "Total harga melebihi batas database.");
        }

        return subtotal;
    }

    public int buatTransaksi(int idPelanggan,
                             int idUser,
                             Layanan layanan,
                             BigDecimal beratKg,
                             String catatan)
            throws SQLException, IOException {

        if (idPelanggan <= 0 || idUser <= 0) {
            throw new IllegalArgumentException(
                    "Pelanggan dan pengguna harus valid.");
        }

        if (layanan == null || layanan.getIdLayanan() <= 0) {
            throw new IllegalArgumentException(
                    "Jenis layanan harus dipilih.");
        }

        BigDecimal hargaPerKg =
                BigDecimal.valueOf(layanan.getHargaPerKg())
                        .setScale(2, RoundingMode.HALF_UP);

        BigDecimal subtotal = hitungSubtotal(
                beratKg, hargaPerKg);

        LocalDateTime sekarang = LocalDateTime.now();

        Transaksi transaksi = new Transaksi();

        transaksi.setKodeTransaksi(generateKodeTransaksi());
        transaksi.setIdPelanggan(idPelanggan);
        transaksi.setIdUser(idUser);
        transaksi.setTanggalMasuk(sekarang);

        transaksi.setEstimasiSelesai(
                sekarang.toLocalDate()
                        .plusDays(layanan.getEstimasiHari()));

        transaksi.setTotalHarga(subtotal);
        transaksi.setStatusLaundry("menunggu");
        transaksi.setCatatan(catatan);

        DetailTransaksi detail = new DetailTransaksi();

        detail.setIdLayanan(layanan.getIdLayanan());
        detail.setBeratKg(beratKg);
        detail.setHargaPerKg(hargaPerKg);
        detail.setSubtotal(subtotal);

        List<DetailTransaksi> daftarDetail = new ArrayList<>();
        daftarDetail.add(detail);

        return transaksiDAO.insertTransaksi(
                transaksi, daftarDetail);
    }

    public List<Transaksi> getAllTransaksi()
            throws SQLException, IOException {

        return transaksiDAO.getAllTransaksi();
    }

    public boolean ubahStatus(int idTransaksi, String status)
            throws SQLException, IOException {

        if (idTransaksi <= 0) {
            throw new IllegalArgumentException(
                    "ID transaksi tidak valid.");
        }

        if (status == null || !List.of(
                "menunggu",
                "diproses",
                "selesai",
                "diambil").contains(status)) {

            throw new IllegalArgumentException(
                    "Status laundry tidak valid.");
        }

        return transaksiDAO.updateStatus(idTransaksi, status);
    }
}