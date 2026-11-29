package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Pembayaran {
    private int idPembayaran;
    private int idTransaksi;
    private LocalDateTime tanggalBayar;
    private BigDecimal jumlahBayar;
    private String metodePembayaran;
    private String statusPembayaran;

    public Pembayaran() {
        this.statusPembayaran = "berhasil";
    }

    public Pembayaran(int idPembayaran, int idTransaksi,
                      LocalDateTime tanggalBayar,
                      BigDecimal jumlahBayar,
                      String metodePembayaran,
                      String statusPembayaran) {

        this.idPembayaran = idPembayaran;
        this.idTransaksi = idTransaksi;
        this.tanggalBayar = tanggalBayar;
        this.jumlahBayar = jumlahBayar;
        this.metodePembayaran = metodePembayaran;
        this.statusPembayaran = statusPembayaran;
    }

    public int getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran(int idPembayaran) {
        this.idPembayaran = idPembayaran;
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public LocalDateTime getTanggalBayar() {
        return tanggalBayar;
    }

    public void setTanggalBayar(LocalDateTime tanggalBayar) {
        this.tanggalBayar = tanggalBayar;
    }

    public BigDecimal getJumlahBayar() {
        return jumlahBayar;
    }

    public void setJumlahBayar(BigDecimal jumlahBayar) {
        this.jumlahBayar = jumlahBayar;
    }

    public String getMetodePembayaran() {
        return metodePembayaran;
    }

    public void setMetodePembayaran(String metodePembayaran) {
        this.metodePembayaran = metodePembayaran;
    }

    public String getStatusPembayaran() {
        return statusPembayaran;
    }

    public void setStatusPembayaran(String statusPembayaran) {
        this.statusPembayaran = statusPembayaran;
    }
}