package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Transaksi {
    private int idTransaksi;
    private String kodeTransaksi;
    private int idPelanggan;
    private int idUser;
    private LocalDateTime tanggalMasuk;
    private LocalDate estimasiSelesai;
    private LocalDateTime tanggalSelesai;
    private BigDecimal totalHarga;
    private String statusLaundry;
    private String catatan;

    public Transaksi() {
        this.totalHarga = BigDecimal.ZERO;
        this.statusLaundry = "menunggu";
    }

    public Transaksi(int idTransaksi, String kodeTransaksi,
                     int idPelanggan, int idUser,
                     LocalDateTime tanggalMasuk,
                     LocalDate estimasiSelesai,
                     LocalDateTime tanggalSelesai,
                     BigDecimal totalHarga,
                     String statusLaundry, String catatan) {

        this.idTransaksi = idTransaksi;
        this.kodeTransaksi = kodeTransaksi;
        this.idPelanggan = idPelanggan;
        this.idUser = idUser;
        this.tanggalMasuk = tanggalMasuk;
        this.estimasiSelesai = estimasiSelesai;
        this.tanggalSelesai = tanggalSelesai;
        this.totalHarga = totalHarga;
        this.statusLaundry = statusLaundry;
        this.catatan = catatan;
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public String getKodeTransaksi() {
        return kodeTransaksi;
    }

    public void setKodeTransaksi(String kodeTransaksi) {
        this.kodeTransaksi = kodeTransaksi;
    }

    public int getIdPelanggan() {
        return idPelanggan;
    }

    public void setIdPelanggan(int idPelanggan) {
        this.idPelanggan = idPelanggan;
    }

    public int getIdUser() {
        return idUser;
    }

    public void setIdUser(int idUser) {
        this.idUser = idUser;
    }

    public LocalDateTime getTanggalMasuk() {
        return tanggalMasuk;
    }

    public void setTanggalMasuk(LocalDateTime tanggalMasuk) {
        this.tanggalMasuk = tanggalMasuk;
    }

    public LocalDate getEstimasiSelesai() {
        return estimasiSelesai;
    }

    public void setEstimasiSelesai(LocalDate estimasiSelesai) {
        this.estimasiSelesai = estimasiSelesai;
    }

    public LocalDateTime getTanggalSelesai() {
        return tanggalSelesai;
    }

    public void setTanggalSelesai(LocalDateTime tanggalSelesai) {
        this.tanggalSelesai = tanggalSelesai;
    }

    public BigDecimal getTotalHarga() {
        return totalHarga;
    }

    public void setTotalHarga(BigDecimal totalHarga) {
        this.totalHarga = totalHarga;
    }

    public String getStatusLaundry() {
        return statusLaundry;
    }

    public void setStatusLaundry(String statusLaundry) {
        this.statusLaundry = statusLaundry;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }
}