package view;

import model.LaporanTransaksi;
import service.LaporanService;
import service.LaporanExporter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class LaporanView extends JPanel {

    private final Color BACKGROUND = new Color(240, 245, 252);
    private final Color PRIMARY = new Color(21, 49, 86);

    private final LaporanService laporanService =
            new LaporanService();

    private final LaporanExporter laporanExporter =
            new LaporanExporter();

    private final JTextField txtTanggalAwal =
            new JTextField(12);

    private final JTextField txtTanggalAkhir =
            new JTextField(12);

    private final JLabel lblTotalTransaksi =
            new JLabel("0");

    private final JLabel lblTotalPendapatan =
            new JLabel("Rp 0");

    private final NumberFormat formatRupiah =
            NumberFormat.getCurrencyInstance(
                    Locale.forLanguageTag("id-ID"));

    private final DateTimeFormatter formatTanggal =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private List<LaporanTransaksi> daftarLaporan =
            new ArrayList<>();

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "ID",
                            "Kode Transaksi",
                            "Pelanggan",
                            "Tanggal Masuk",
                            "Total Harga",
                            "Total Bayar",
                            "Sisa Tagihan",
                            "Status Laundry",
                            "Pelunasan"
                    }, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(tableModel);

    public LaporanView() {

        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND);

        setBorder(BorderFactory.createEmptyBorder(
                25, 25, 25, 25));

        JLabel judul = new JLabel("Laporan Laundry");

        judul.setFont(new Font(
                "Arial", Font.BOLD, 30));

        judul.setForeground(PRIMARY);

        JPanel panelAtas = new JPanel();

        panelAtas.setLayout(
                new BoxLayout(panelAtas, BoxLayout.Y_AXIS));

        panelAtas.setOpaque(false);

        judul.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelAtas.add(judul);
        panelAtas.add(Box.createVerticalStrut(20));

        JPanel panelFilter = buatPanelFilter();

        panelFilter.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelAtas.add(panelFilter);
        panelAtas.add(Box.createVerticalStrut(15));

        JPanel panelRingkasan = buatPanelRingkasan();

        panelRingkasan.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelAtas.add(panelRingkasan);

        add(panelAtas, BorderLayout.NORTH);

        table.setRowHeight(28);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);

        table.getTableHeader().setReorderingAllowed(false);

        table.getColumnModel()
                .getColumn(0).setPreferredWidth(40);

        table.getColumnModel()
                .getColumn(1).setPreferredWidth(190);

        table.getColumnModel()
                .getColumn(3).setPreferredWidth(145);

        JScrollPane scrollPane = new JScrollPane(table);

        scrollPane.setBorder(
                BorderFactory.createTitledBorder(
                        "Data Laporan Transaksi"));

        add(scrollPane, BorderLayout.CENTER);

        add(buatPanelExport(), BorderLayout.SOUTH);

        muatLaporan();
    }

    private JPanel buatPanelFilter() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 12, 12));

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createTitledBorder(
                        "Filter Tanggal"));

        JButton btnCari = buatTombol("Cari Laporan");
        JButton btnReset = new JButton("Reset");
        JButton btnRefresh = new JButton("Refresh");

        panel.add(new JLabel("Tanggal Awal:"));
        panel.add(txtTanggalAwal);

        panel.add(new JLabel("Tanggal Akhir:"));
        panel.add(txtTanggalAkhir);

        panel.add(btnCari);
        panel.add(btnReset);
        panel.add(btnRefresh);

        panel.add(new JLabel("Format: yyyy-MM-dd"));

        btnCari.addActionListener(e -> muatLaporan());

        btnReset.addActionListener(e -> {

            txtTanggalAwal.setText("");
            txtTanggalAkhir.setText("");

            muatLaporan();
        });

        btnRefresh.addActionListener(e -> muatLaporan());

        return panel;
    }

    private JPanel buatPanelRingkasan() {

        JPanel panel = new JPanel(
                new GridLayout(1, 2, 15, 0));

        panel.setOpaque(false);

        panel.add(buatKartu(
                "Total Transaksi",
                lblTotalTransaksi));

        panel.add(buatKartu(
                "Total Pendapatan",
                lblTotalPendapatan));

        return panel;
    }

    private JPanel buatKartu(String judul, JLabel nilai) {

        JPanel kartu = new JPanel(
                new BorderLayout(5, 10));

        kartu.setBackground(Color.WHITE);

        kartu.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(210, 220, 235)),
                        BorderFactory.createEmptyBorder(
                                15, 20, 15, 20)));

        JLabel labelJudul = new JLabel(judul);

        labelJudul.setFont(
                new Font("Arial", Font.BOLD, 14));

        nilai.setFont(
                new Font("Arial", Font.BOLD, 24));

        nilai.setForeground(PRIMARY);

        kartu.add(labelJudul, BorderLayout.NORTH);
        kartu.add(nilai, BorderLayout.CENTER);

        return kartu;
    }

    private JPanel buatPanelExport() {

        JPanel panel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT));

        panel.setOpaque(false);

        JButton btnCSV = buatTombol("Export CSV");
        JButton btnTXT = buatTombol("Export TXT");

        panel.add(btnCSV);
        panel.add(btnTXT);

        btnCSV.addActionListener(e -> exportLaporan("csv"));
        btnTXT.addActionListener(e -> exportLaporan("txt"));

        return panel;
    }

    private JButton buatTombol(String teks) {

        JButton tombol = new JButton(teks);

        tombol.setBackground(PRIMARY);
        tombol.setForeground(Color.WHITE);

        tombol.setFont(
                new Font("Arial", Font.BOLD, 13));

        tombol.setFocusPainted(false);
        tombol.setOpaque(true);

        return tombol;
    }

    private void muatLaporan() {

        try {

            LocalDate tanggalAwal =
                    bacaTanggal(txtTanggalAwal.getText());

            LocalDate tanggalAkhir =
                    bacaTanggal(txtTanggalAkhir.getText());

            if (tanggalAwal == null && tanggalAkhir == null) {

                daftarLaporan =
                        laporanService.getAllLaporan();

            } else {

                daftarLaporan =
                        laporanService.getLaporan(
                                tanggalAwal,
                                tanggalAkhir);
            }

            tableModel.setRowCount(0);

            for (LaporanTransaksi laporan : daftarLaporan) {

                tableModel.addRow(new Object[]{

                        laporan.getIdTransaksi(),

                        laporan.getKodeTransaksi(),

                        laporan.getNamaPelanggan(),

                        laporan.getTanggalMasuk()
                                .format(formatTanggal),

                        formatRupiah.format(
                                laporan.getTotalHarga()),

                        formatRupiah.format(
                                laporan.getTotalBayar()),

                        formatRupiah.format(
                                laporan.getSisaTagihan()),

                        laporan.getStatusLaundry(),

                        laporan.getStatusPelunasan()
                });
            }

            lblTotalTransaksi.setText(
                    String.valueOf(daftarLaporan.size()));

            lblTotalPendapatan.setText(
                    formatRupiah.format(
                            laporanService.hitungTotalPendapatan(
                                    daftarLaporan)));

        } catch (java.time.format.DateTimeParseException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Gunakan format tanggal yyyy-MM-dd.",
                    "Peringatan",
                    JOptionPane.ERROR_MESSAGE);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Gagal Memuat Laporan",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private LocalDate bacaTanggal(String teks) {

        if (teks == null || teks.trim().isEmpty()) {
            return null;
        }

        return LocalDate.parse(teks.trim());
    }

    private void exportLaporan(String format) {

        if (daftarLaporan.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Tidak ada data laporan untuk diexport.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE);

            return;
        }

        JFileChooser chooser = new JFileChooser();

        chooser.setDialogTitle("Simpan Laporan Laundry");

        chooser.setSelectedFile(
                new File("LaporanLaundry." + format));

        if (chooser.showSaveDialog(this)
                != JFileChooser.APPROVE_OPTION) {

            return;
        }

        File file = chooser.getSelectedFile();

        String lokasiFile = file.getAbsolutePath();

        if (!lokasiFile.toLowerCase()
                .endsWith("." + format)) {

            lokasiFile += "." + format;
        }

        if (new File(lokasiFile).exists()) {

            int pilihan = JOptionPane.showConfirmDialog(
                    this,
                    "File sudah ada. Apakah ingin menggantinya?",
                    "Konfirmasi",
                    JOptionPane.YES_NO_OPTION);

            if (pilihan != JOptionPane.YES_OPTION) {
                return;
            }
        }

        try {

            if ("csv".equals(format)) {

                laporanExporter.exportCSV(
                        daftarLaporan,
                        lokasiFile);

            } else {

                laporanExporter.exportTXT(
                        daftarLaporan,
                        lokasiFile);
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Laporan berhasil disimpan.\n"
                            + lokasiFile,
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Export Gagal",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}