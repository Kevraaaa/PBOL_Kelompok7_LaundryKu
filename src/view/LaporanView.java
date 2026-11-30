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

    private final JLabel lblTotalOmzet =
            new JLabel("Rp 0");

    private final JLabel lblTotalPembayaranMasuk =
            new JLabel("Rp 0");

    private final JLabel lblTotalSisaTagihan =
            new JLabel("Rp 0");

    private static final Color WARNA_TRANSAKSI =
            new Color(21, 49, 86);

    private static final Color WARNA_OMZET =
            new Color(21, 49, 86);

    private static final Color WARNA_PEMBAYARAN =
            new Color(22, 128, 82);

    private static final Color WARNA_SISA =
            new Color(214, 126, 20);

    private static final Color WARNA_KARTU_TEPI =
            new Color(210, 220, 235);

    /** Baris kartu statistik; layout-nya menyesuaikan lebar (lihat GridKartuResponsif). */
    private final JPanel panelRingkasan =
            new JPanel(new GridLayout(1, 4, 15, 15));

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

        // FlowLayout biasa memaksa satu baris sehingga tombol terpotong saat
        // jendela sempit. WrapLayout membungkus kontrol ke baris berikutnya.
        JPanel panel = new JPanel(
                new WrapLayout(FlowLayout.LEFT, 12, 12));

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

        panelRingkasan.setOpaque(false);

        panelRingkasan.add(buatKartu(
                "Total Transaksi",
                lblTotalTransaksi,
                WARNA_TRANSAKSI));

        panelRingkasan.add(buatKartu(
                "Total Omzet",
                lblTotalOmzet,
                WARNA_OMZET));

        panelRingkasan.add(buatKartu(
                "Total Pembayaran Masuk",
                lblTotalPembayaranMasuk,
                WARNA_PEMBAYARAN));

        panelRingkasan.add(buatKartu(
                "Total Sisa Tagihan",
                lblTotalSisaTagihan,
                WARNA_SISA));

        // Jumlah kolom kartu dihitung dari lebar panel pada setiap proses
        // layout (lihat GridKartuResponsif). Dengan begitu kartu tetap rapi
        // saat jendela diperbesar/diperkecil tanpa bergantung pada event resize.
        panelRingkasan.setLayout(new GridKartuResponsif(15, LEBAR_KARTU_MIN));

        return panelRingkasan;
    }

    /** Lebar minimum tiap kartu: label "Total Pembayaran Masuk" + nilai rupiah. */
    private static final int LEBAR_KARTU_MIN = 235;

    /**
     * Grid 1 dimensi yang otomatis menentukan jumlah kolom dari lebar container.
     *
     * <p>GridLayout biasa tetap memaksa jumlah kolom yang dipasang walau lebar
     * container tidak cukup (misalnya 4 kolom di panel 500px), sehingga baris
     * bergeser dan kartu terpotong di kanan. Layout ini mengukur lebar minimum
     * kartu dari isinya (label + nilai) lalu memilih jumlah kolom yang benar-
     * benar muat: 4 kartu sejajar bila cukup lebar, 2x2 saat sedang, dan 1
     * kolom saat sangat sempit.</p>
     */
    private static final class GridKartuResponsif
            implements java.awt.LayoutManager2 {

        private final int jarak;

        private final int lebarKartuMin;

        GridKartuResponsif(int jarak, int lebarKartuMin) {
            this.jarak = jarak;
            this.lebarKartuMin = lebarKartuMin;
        }

        private static int kolomMuat(Container parent, int lebar,
                                     int jarak, int lebarKartuMin) {

            int lebarKartu = lebarKartuMin;

            if (parent.getComponentCount() > 0) {
                lebarKartu = Math.max(lebarKartu,
                        parent.getComponent(0).getMinimumSize().width);
            }

            return Math.max(1,
                    Math.min(4, (lebar + jarak) / (lebarKartu + jarak)));
        }

        @Override
        public void addLayoutComponent(String name, Component comp) { }

        @Override
        public void removeLayoutComponent(Component comp) { }

        @Override
        public void addLayoutComponent(Component comp, Object constraints) { }

        @Override
        public void invalidateLayout(Container target) { }

        private static int tinggiKartu(Container parent) {
            return parent.getComponentCount() > 0
                    ? parent.getComponent(0).getMinimumSize().height : 84;
        }

        @Override
        public Dimension preferredLayoutSize(Container parent) {

            synchronized (parent.getTreeLock()) {

                int n = parent.getComponentCount();

                if (n == 0) {
                    return new Dimension(0, 0);
                }

                int lebar = parent.getWidth() > 0
                        ? parent.getWidth() : lebarKartuMin * 4 + jarak * 3;

                int kolom = kolomMuat(parent, lebar, jarak, lebarKartuMin);

                int baris = (int) Math.ceil(n / (double) kolom);

                // Tinggi = baris * tinggi kartu; parent (BoxLayout Y_AXIS)
                // memakai ukuran ini, sehingga perlu ikut naik agar kartu di
                // baris kedua tidak terpotong. Tinggi awal tetap digunakan
                // sebagai tinggi satu kartu agar tidak terjadi umpan balik
                // antara ukuran layout dan tinggi panel.
                int tinggiKartu = tinggiKartu(parent);

                return new Dimension(
                        kolom * lebarKartuMin + (kolom - 1) * jarak,
                        tinggiKartu * baris + (baris - 1) * jarak);
            }
        }

        @Override
        public Dimension minimumLayoutSize(Container parent) {
            return preferredLayoutSize(parent);
        }

        @Override
        public Dimension maximumLayoutSize(Container target) {
            return new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE);
        }

        @Override
        public float getLayoutAlignmentX(Container target) {
            return 0.5f;
        }

        @Override
        public float getLayoutAlignmentY(Container target) {
            return 0.5f;
        }

        @Override
        public void layoutContainer(Container parent) {

            synchronized (parent.getTreeLock()) {

                int n = parent.getComponentCount();

                if (n == 0) {
                    return;
                }

                int lebar = parent.getWidth();

                if (lebar <= 0) {
                    return;
                }

                int kolom = kolomMuat(parent, lebar, jarak, lebarKartuMin);

                int baris = (int) Math.ceil(n / (double) kolom);

                // Setiap kartu memakai tinggi minimumnya sendiri agar tetap
                // terbaca walau panel lebih tinggi (mis. 1 baris).
                int tinggiKartu = tinggiKartu(parent);

                int tinggiTotal = Math.max(parent.getHeight(),
                        baris * tinggiKartu + (baris - 1) * jarak);

                for (int i = 0; i < n; i++) {

                    int r = i / kolom;
                    int c = i % kolom;

                    int lebarKartu = (lebar - (kolom - 1) * jarak) / kolom;

                    int x = c * (lebarKartu + jarak);

                    int y = r * (tinggiKartu + jarak);

                    int w = (c == kolom - 1) ? (lebar - x) : lebarKartu;

                    int h = (r == baris - 1)
                            ? (tinggiTotal - y) : tinggiKartu;

                    parent.getComponent(i).setBounds(x, y, w, h);
                }
            }
        }
    }

    private JPanel buatKartu(String judul, JLabel nilai, Color warna) {

        JPanel kartu = new JPanel(
                new BorderLayout(5, 10));

        kartu.setBackground(Color.WHITE);

        kartu.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createCompoundBorder(
                                BorderFactory.createLineBorder(WARNA_KARTU_TEPI),
                                BorderFactory.createMatteBorder(
                                        0, 4, 0, 0, warna)),
                        BorderFactory.createEmptyBorder(
                                15, 18, 15, 18)));

        JLabel labelJudul = new JLabel(judul);

        labelJudul.setFont(
                new Font("Arial", Font.BOLD, 13));

        labelJudul.setForeground(
                new Color(105, 121, 142));

        nilai.setFont(
                new Font("Arial", Font.BOLD, 22));

        nilai.setForeground(warna);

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

            lblTotalOmzet.setText(
                    formatRupiah.format(
                            laporanService.hitungTotalOmzet(
                                    daftarLaporan)));

            lblTotalPembayaranMasuk.setText(
                    formatRupiah.format(
                            laporanService.hitungTotalPembayaranMasuk(
                                    daftarLaporan)));

            lblTotalSisaTagihan.setText(
                    formatRupiah.format(
                            laporanService.hitungTotalSisaTagihan(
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

    /**
     * FlowLayout yang membungkus komponen ke baris berikutnya bila tidak cukup
     * lebar, sehingga panel filter tetap terbaca saat jendela diperkecil.
     * Tanpa kotak dialog/scroller, jumlah baris dihitung agar panel filter
     * menyesuaikan tingginya secara otomatis.
     */
    private static final class WrapLayout
            implements java.awt.LayoutManager, java.io.Serializable {

        private final int align;

        private final int hgap;

        private final int vgap;

        WrapLayout(int align, int hgap, int vgap) {
            this.align = align;
            this.hgap = hgap;
            this.vgap = vgap;
        }

        @Override
        public void addLayoutComponent(String name, Component comp) { }

        @Override
        public void removeLayoutComponent(Component comp) { }

        @Override
        public Dimension preferredLayoutSize(Container target) {
            return layoutSize(target, target.getWidth(), true);
        }

        @Override
        public Dimension minimumLayoutSize(Container target) {
            return layoutSize(target, target.getWidth(), true);
        }

        private Dimension layoutSize(Container target, int targetWidth,
                                     boolean preferred) {

            synchronized (target.getTreeLock()) {

                int lebarTersedia = targetWidth > 0
                        ? targetWidth : Integer.MAX_VALUE;

                Insets insets = target.getInsets();

                lebarTersedia -= insets.left + insets.right + hgap * 2;

                int baris = 1;
                int lebarBaris = 0;
                int tinggiBaris = 0;
                int total = 0;

                for (Component c : target.getComponents()) {

                    if (!c.isVisible()) {
                        continue;
                    }

                    Dimension d = preferred
                            ? c.getPreferredSize() : c.getMinimumSize();

                    if (lebarBaris > 0 && lebarBaris + hgap + d.width > lebarTersedia) {
                        tinggiBaris += (tinggiBaris > 0 ? vgap : 0);
                        total += tinggiBaris;
                        baris++;
                        lebarBaris = 0;
                        tinggiBaris = 0;
                    }

                    if (lebarBaris > 0) {
                        lebarBaris += hgap;
                    }

                    lebarBaris += d.width;
                    tinggiBaris = Math.max(tinggiBaris, d.height);
                }

                total += tinggiBaris;

                return new Dimension(
                        lebarTersedia + hgap * 2 + insets.left + insets.right,
                        total + vgap * 2 + insets.top + insets.bottom);
            }
        }

        @Override
        public void layoutContainer(Container target) {

            synchronized (target.getTreeLock()) {

                Insets insets = target.getInsets();

                int lebarTersedia = target.getWidth()
                        - insets.left - insets.right - hgap * 2;

                int x = insets.left + hgap;
                int y = insets.top + vgap;
                int tinggiBaris = 0;

                for (Component c : target.getComponents()) {

                    if (!c.isVisible()) {
                        continue;
                    }

                    Dimension d = c.getPreferredSize();

                    if (x > insets.left + hgap
                            && x + d.width > insets.left + lebarTersedia) {
                        x = insets.left + hgap;
                        y += tinggiBaris + vgap;
                        tinggiBaris = 0;
                    }

                    c.setBounds(x, y, d.width, d.height);

                    x += d.width + hgap;

                    tinggiBaris = Math.max(tinggiBaris, d.height);
                }
            }
        }
    }
}
