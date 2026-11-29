package view;

import dao.PelangganDAO;
import dao.LayananDAO;
import model.Pelanggan;
import model.Layanan;
import model.Transaksi;
import model.User;
import service.TransaksiService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class TransaksiView extends JPanel {

    private static final Color NAVY = new Color(20, 52, 94);
    private static final Color BACKGROUND = new Color(244, 247, 251);

    private final User user;

    private final PelangganDAO pelangganDAO = new PelangganDAO();
    private final LayananDAO layananDAO = new LayananDAO();
    private final TransaksiService transaksiService = new TransaksiService();

    private List<Pelanggan> pelangganList = new ArrayList<>();
    private List<Layanan> layananList = new ArrayList<>();

    private final JComboBox<String> comboPelanggan = new JComboBox<>();
    private final JComboBox<String> comboLayanan = new JComboBox<>();

    private final JTextField txtBerat = new JTextField();
    private final JTextField txtHarga = new JTextField();
    private final JTextField txtTotal = new JTextField();
    private final JTextField txtCatatan = new JTextField();

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{
                    "ID", "Kode Transaksi", "Tanggal Masuk",
                    "Total Harga", "Status"
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabelTransaksi = new JTable(tableModel);

    public TransaksiView(User user) {
        this.user = user;

        setLayout(new BorderLayout(0, 18));
        setBackground(BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel judul = new JLabel("Transaksi Laundry");
        judul.setFont(new Font("SansSerif", Font.BOLD, 27));
        judul.setForeground(NAVY);

        add(judul, BorderLayout.NORTH);

        JPanel panelUtama = new JPanel(new BorderLayout(0, 15));
        panelUtama.setOpaque(false);

        panelUtama.add(buatForm(), BorderLayout.NORTH);
        panelUtama.add(buatTabel(), BorderLayout.CENTER);

        add(panelUtama, BorderLayout.CENTER);

        muatDataMaster();
        muatTransaksi();
    }

    private JPanel buatForm() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createTitledBorder(
                "Tambah Transaksi"
        ));

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 10));
        form.setBackground(Color.WHITE);

        txtHarga.setEditable(false);
        txtTotal.setEditable(false);

        form.add(new JLabel("Pelanggan"));
        form.add(comboPelanggan);

        form.add(new JLabel("Jenis Layanan"));
        form.add(comboLayanan);

        form.add(new JLabel("Berat Laundry (kg)"));
        form.add(txtBerat);

        form.add(new JLabel("Harga per Kg"));
        form.add(txtHarga);

        form.add(new JLabel("Total Harga"));
        form.add(txtTotal);

        form.add(new JLabel("Catatan"));
        form.add(txtCatatan);

        JButton btnHitung = buatTombol("Hitung Total");
        JButton btnSimpan = buatTombol("Simpan Transaksi");
        JButton btnReset = new JButton("Reset");

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.setOpaque(false);

        tombol.add(btnHitung);
        tombol.add(btnSimpan);
        tombol.add(btnReset);

        panel.add(form, BorderLayout.CENTER);
        panel.add(tombol, BorderLayout.SOUTH);

        comboLayanan.addActionListener(e -> tampilkanHarga());
        btnHitung.addActionListener(e -> hitungTotal());
        btnSimpan.addActionListener(e -> simpanTransaksi());
        btnReset.addActionListener(e -> resetForm());

        return panel;
    }

    private JPanel buatTabel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);

        panel.setBorder(BorderFactory.createTitledBorder(
                "Daftar Transaksi"
        ));

        tabelTransaksi.setRowHeight(28);
        tabelTransaksi.setFillsViewportHeight(true);
        tabelTransaksi.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        panel.add(
                new JScrollPane(tabelTransaksi),
                BorderLayout.CENTER
        );

        JButton btnRefresh = buatTombol("Refresh");
        JButton btnStatus = buatTombol("Ubah Status");

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        tombol.setOpaque(false);

        tombol.add(btnRefresh);
        tombol.add(btnStatus);

        panel.add(tombol, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> {
            muatDataMaster();
            muatTransaksi();
        });

        btnStatus.addActionListener(e -> ubahStatus());

        return panel;
    }

    private JButton buatTombol(String teks) {

        JButton tombol = new JButton(teks);

        tombol.setBackground(NAVY);
        tombol.setForeground(Color.WHITE);
        tombol.setFocusPainted(false);
        tombol.setFont(new Font("SansSerif", Font.BOLD, 12));

        return tombol;
    }

    private void muatDataMaster() {

        try {
            pelangganList = pelangganDAO.getAllPelanggan();
            layananList = layananDAO.getAllLayanan();

            comboPelanggan.removeAllItems();
            comboLayanan.removeAllItems();

            for (Pelanggan pelanggan : pelangganList) {
                comboPelanggan.addItem(pelanggan.getNama());
            }

            for (Layanan layanan : layananList) {
                comboLayanan.addItem(layanan.getNamaLayanan());
            }

            tampilkanHarga();

        } catch (Exception e) {
            tampilkanError(e.getMessage());
        }
    }

    private void tampilkanHarga() {

        txtTotal.setText("");

        int index = comboLayanan.getSelectedIndex();

        if (index >= 0 && index < layananList.size()) {

            Layanan layanan = layananList.get(index);

            txtHarga.setText(
                    String.valueOf(layanan.getHargaPerKg())
            );

        } else {
            txtHarga.setText("");
        }
    }

    private void hitungTotal() {

        try {
            int index = comboLayanan.getSelectedIndex();

            if (index < 0) {
                throw new IllegalArgumentException(
                        "Pilih layanan terlebih dahulu."
                );
            }

            Layanan layanan = layananList.get(index);

            BigDecimal berat = new BigDecimal(
                    txtBerat.getText().trim()
            );

            BigDecimal harga = BigDecimal.valueOf(
                    layanan.getHargaPerKg()
            );

            BigDecimal total = transaksiService.hitungSubtotal(
                    berat, harga
            );

            txtTotal.setText(total.toPlainString());

        } catch (NumberFormatException e) {
            tampilkanError("Masukkan berat laundry yang valid.");
        } catch (Exception e) {
            tampilkanError(e.getMessage());
        }
    }

    private void simpanTransaksi() {

        try {
            int indexPelanggan = comboPelanggan.getSelectedIndex();
            int indexLayanan = comboLayanan.getSelectedIndex();

            if (indexPelanggan < 0 || indexLayanan < 0) {
                throw new IllegalArgumentException(
                        "Pilih pelanggan dan layanan."
                );
            }

            Pelanggan pelanggan = pelangganList.get(indexPelanggan);
            Layanan layanan = layananList.get(indexLayanan);

            BigDecimal berat = new BigDecimal(
                    txtBerat.getText().trim()
            );

            transaksiService.buatTransaksi(
                    pelanggan.getIdPelanggan(),
                    user.getIdUser(),
                    layanan,
                    berat,
                    txtCatatan.getText().trim()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Transaksi berhasil disimpan."
            );

            resetForm();
            muatTransaksi();

        } catch (NumberFormatException e) {
            tampilkanError("Masukkan berat laundry yang valid.");
        } catch (Exception e) {
            tampilkanError(e.getMessage());
        }
    }

    private void muatTransaksi() {

        try {
            List<Transaksi> transaksiList =
                    transaksiService.getAllTransaksi();

            tableModel.setRowCount(0);

            for (Transaksi transaksi : transaksiList) {

                tableModel.addRow(new Object[]{
                        transaksi.getIdTransaksi(),
                        transaksi.getKodeTransaksi(),
                        transaksi.getTanggalMasuk(),
                        transaksi.getTotalHarga(),
                        transaksi.getStatusLaundry()
                });
            }

        } catch (Exception e) {
            tampilkanError(e.getMessage());
        }
    }

    private void ubahStatus() {

        int baris = tabelTransaksi.getSelectedRow();

        if (baris < 0) {
            tampilkanError("Pilih transaksi terlebih dahulu.");
            return;
        }

        int idTransaksi = (int) tableModel.getValueAt(baris, 0);

        String[] pilihanStatus = {
                "menunggu",
                "diproses",
                "selesai",
                "diambil"
        };

        String status = (String) JOptionPane.showInputDialog(
                this,
                "Pilih status laundry:",
                "Ubah Status",
                JOptionPane.QUESTION_MESSAGE,
                null,
                pilihanStatus,
                tableModel.getValueAt(baris, 4)
        );

        if (status == null) {
            return;
        }

        try {
            boolean berhasil = transaksiService.ubahStatus(
                    idTransaksi, status
            );

            if (berhasil) {
                JOptionPane.showMessageDialog(
                        this,
                        "Status berhasil diperbarui."
                );

                muatTransaksi();
            } else {
                tampilkanError("Status gagal diperbarui.");
            }

        } catch (Exception e) {
            tampilkanError(e.getMessage());
        }
    }

    private void resetForm() {

        if (comboPelanggan.getItemCount() > 0) {
            comboPelanggan.setSelectedIndex(0);
        }

        if (comboLayanan.getItemCount() > 0) {
            comboLayanan.setSelectedIndex(0);
        }

        txtBerat.setText("");
        txtTotal.setText("");
        txtCatatan.setText("");

        tampilkanHarga();
    }

    private void tampilkanError(String pesan) {

        JOptionPane.showMessageDialog(
                this,
                pesan,
                "Peringatan",
                JOptionPane.ERROR_MESSAGE
        );
    }
}