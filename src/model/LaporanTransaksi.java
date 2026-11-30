package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class LaporanTransaksi {

    private int idTransaksi;
    private String kodeTransaksi;
    private String namaPelanggan;
    private LocalDateTime tanggalMasuk;
    private BigDecimal totalHarga;
    private BigDecimal totalBayar;
    private BigDecimal sisaTagihan;
    private String statusLaundry;
    private String statusPelunasan;

    public LaporanTransaksi() {
    }

    public LaporanTransaksi(int idTransaksi,
                            String kodeTransaksi,
                            String namaPelanggan,
                            LocalDateTime tanggalMasuk,
                            BigDecimal totalHarga,
                            BigDecimal totalBayar,
                            BigDecimal sisaTagihan,
                            String statusLaundry,
                            String statusPelunasan) {

        this.idTransaksi = idTransaksi;
        this.kodeTransaksi = kodeTransaksi;
        this.namaPelanggan = namaPelanggan;
        this.tanggalMasuk = tanggalMasuk;
        this.totalHarga = totalHarga;
        this.totalBayar = totalBayar;
        this.sisaTagihan = sisaTagihan;
        this.statusLaundry = statusLaundry;
        this.statusPelunasan = statusPelunasan;
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public String getKodeTransaksi() {
        return kodeTransaksi;
    }

    public String getNamaPelanggan() {
        return namaPelanggan;
    }

    public LocalDateTime getTanggalMasuk() {
        return tanggalMasuk;
    }

    public BigDecimal getTotalHarga() {
        return totalHarga;
    }

    public BigDecimal getTotalBayar() {
        return totalBayar;
    }

    public BigDecimal getSisaTagihan() {
        return sisaTagihan;
    }

    public String getStatusLaundry() {
        return statusLaundry;
    }

    public String getStatusPelunasan() {
        return statusPelunasan;
    }
}