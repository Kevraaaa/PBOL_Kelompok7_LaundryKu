package model;

import java.math.BigDecimal;

public class DetailTransaksi {
    private int idDetail;
    private int idTransaksi;
    private int idLayanan;
    private BigDecimal beratKg;
    private BigDecimal hargaPerKg;
    private BigDecimal subtotal;

    public DetailTransaksi() {
    }

    public DetailTransaksi(int idDetail, int idTransaksi,
                           int idLayanan, BigDecimal beratKg,
                           BigDecimal hargaPerKg,
                           BigDecimal subtotal) {
        this.idDetail = idDetail;
        this.idTransaksi = idTransaksi;
        this.idLayanan = idLayanan;
        this.beratKg = beratKg;
        this.hargaPerKg = hargaPerKg;
        this.subtotal = subtotal;
    }

    public int getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(int idDetail) {
        this.idDetail = idDetail;
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public int getIdLayanan() {
        return idLayanan;
    }

    public void setIdLayanan(int idLayanan) {
        this.idLayanan = idLayanan;
    }

    public BigDecimal getBeratKg() {
        return beratKg;
    }

    public void setBeratKg(BigDecimal beratKg) {
        this.beratKg = beratKg;
    }

    public BigDecimal getHargaPerKg() {
        return hargaPerKg;
    }

    public void setHargaPerKg(BigDecimal hargaPerKg) {
        this.hargaPerKg = hargaPerKg;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
}