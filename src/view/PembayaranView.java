package view;

import dao.PembayaranDAO;
import model.Pembayaran;
import model.Transaksi;
import service.PembayaranService;
import service.TransaksiService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class PembayaranView extends JPanel {

    private final PembayaranService pembayaranService =
            new PembayaranService();

    private final TransaksiService transaksiService =
            new TransaksiService();

    private final PembayaranDAO pembayaranDAO =
            new PembayaranDAO();

    private final JComboBox<String> cmbTransaksi =
            new JComboBox<>();

    private final JTextField txtTotalTagihan =
            new JTextField();

    private final JTextField txtTotalBayar =
            new JTextField();

    private final JTextField txtSisaTagihan =
            new JTextField();

    private final JTextField txtJumlahBayar =
            new JTextField();

    private final JTextField txtStatus =
            new JTextField();

    private final JComboBox<String> cmbMetode =
            new JComboBox<>(new String[]{
                    "tunai", "transfer", "qris"
            });

    private List<Transaksi> daftarTransaksi;

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{
                            "ID Pembayaran",
                            "Tanggal Bayar",
                            "Jumlah Bayar",
                            "Metode",
                            "Status"
                    }, 0
            ) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    public PembayaranView() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(242, 246, 252));

        setBorder(BorderFactory.createEmptyBorder(
                20, 20, 20, 20
        ));

        JLabel judul = new JLabel("Pembayaran Laundry");

        judul.setFont(new Font(
                "SansSerif", Font.BOLD, 28
        ));

        judul.setForeground(new Color(20, 50, 90));

        add(judul, BorderLayout.NORTH);

        JPanel panelUtama = new JPanel(
                new BorderLayout(15, 15)
        );

        panelUtama.setOpaque(false);

        panelUtama.add(
                buatFormPembayaran(),
                BorderLayout.NORTH
        );

        panelUtama.add(
                buatTabelPembayaran(),
                BorderLayout.CENTER
        );

        add(panelUtama, BorderLayout.CENTER);

        cmbTransaksi.addActionListener(
                e -> tampilkanDetailTransaksi()
        );

        muatTransaksi();
    }

    private JPanel buatFormPembayaran() {

        JPanel panel = new JPanel(
                new BorderLayout(10, 10)
        );

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createTitledBorder(
                        "Form Pembayaran"
                )
        );

        JPanel form = new JPanel(
                new GridLayout(7, 2, 10, 10)
        );

        form.setBackground(Color.WHITE);

        txtTotalTagihan.setEditable(false);
        txtTotalBayar.setEditable(false);
        txtSisaTagihan.setEditable(false);
        txtStatus.setEditable(false);

        form.add(new JLabel("Pilih Transaksi"));
        form.add(cmbTransaksi);

        form.add(new JLabel("Total Tagihan"));
        form.add(txtTotalTagihan);

        form.add(new JLabel("Total Sudah Dibayar"));
        form.add(txtTotalBayar);

        form.add(new JLabel("Sisa Tagihan"));
        form.add(txtSisaTagihan);

        form.add(new JLabel("Jumlah Pembayaran"));
        form.add(txtJumlahBayar);

        form.add(new JLabel("Metode Pembayaran"));
        form.add(cmbMetode);

        form.add(new JLabel("Status Pelunasan"));
        form.add(txtStatus);

        panel.add(form, BorderLayout.CENTER);

        JButton btnBayar =
                new JButton("Simpan Pembayaran");

        JButton btnReset =
                new JButton("Reset");

        JButton btnRefresh =
                new JButton("Refresh");

        btnBayar.setBackground(
                new Color(20, 50, 90)
        );

        btnBayar.setForeground(Color.WHITE);

        btnBayar.addActionListener(
                e -> simpanPembayaran()
        );

        btnReset.addActionListener(e -> {
            txtJumlahBayar.setText("");
            cmbMetode.setSelectedIndex(0);
        });

        btnRefresh.addActionListener(
                e -> muatTransaksi()
        );

        JPanel tombol = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        tombol.setBackground(Color.WHITE);

        tombol.add(btnBayar);
        tombol.add(btnReset);
        tombol.add(btnRefresh);

        panel.add(tombol, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buatTabelPembayaran() {

        JPanel panel = new JPanel(
                new BorderLayout()
        );

        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createTitledBorder(
                        "Riwayat Pembayaran"
                )
        );

        JTable tabel = new JTable(tableModel);

        tabel.setRowHeight(28);

        panel.add(
                new JScrollPane(tabel),
                BorderLayout.CENTER
        );

        return panel;
    }

    private void muatTransaksi() {

        try {

            daftarTransaksi =
                    transaksiService.getAllTransaksi();

            cmbTransaksi.removeAllItems();

            for (Transaksi transaksi : daftarTransaksi) {

                cmbTransaksi.addItem(
                        transaksi.getIdTransaksi()
                                + " - "
                                + transaksi.getKodeTransaksi()
                );
            }

            tampilkanDetailTransaksi();

        } catch (Exception e) {

            tampilkanError(e.getMessage());
        }
    }

    private int getIdTransaksiTerpilih() {

        int index = cmbTransaksi.getSelectedIndex();

        if (daftarTransaksi == null
                || index < 0
                || index >= daftarTransaksi.size()) {

            return -1;
        }

        return daftarTransaksi.get(index)
                .getIdTransaksi();
    }

    private void tampilkanDetailTransaksi() {

        int idTransaksi = getIdTransaksiTerpilih();

        if (idTransaksi == -1) {

            txtTotalTagihan.setText("");
            txtTotalBayar.setText("");
            txtSisaTagihan.setText("");
            txtStatus.setText("");

            tableModel.setRowCount(0);

            return;
        }

        try {

            BigDecimal totalTagihan =
                    pembayaranDAO.getTotalTagihan(
                            idTransaksi
                    );

            BigDecimal totalBayar =
                    pembayaranDAO.getTotalPembayaran(
                            idTransaksi
                    );

            BigDecimal sisaTagihan =
                    pembayaranService.getSisaTagihan(
                            idTransaksi
                    );

            String status =
                    pembayaranService.getStatusPelunasan(
                            idTransaksi
                    );

            txtTotalTagihan.setText(
                    totalTagihan.toPlainString()
            );

            txtTotalBayar.setText(
                    totalBayar.toPlainString()
            );

            txtSisaTagihan.setText(
                    sisaTagihan.toPlainString()
            );

            txtStatus.setText(status);

            muatRiwayatPembayaran(idTransaksi);

        } catch (Exception e) {

            tampilkanError(e.getMessage());
        }
    }

    private void muatRiwayatPembayaran(
            int idTransaksi
    ) throws Exception {

        tableModel.setRowCount(0);

        List<Pembayaran> riwayat =
                pembayaranService.getRiwayatPembayaran(
                        idTransaksi
                );

        for (Pembayaran pembayaran : riwayat) {

            tableModel.addRow(new Object[]{

                    pembayaran.getIdPembayaran(),

                    pembayaran.getTanggalBayar(),

                    pembayaran.getJumlahBayar(),

                    pembayaran.getMetodePembayaran(),

                    pembayaran.getStatusPembayaran()
            });
        }
    }

    private void simpanPembayaran() {

        int idTransaksi = getIdTransaksiTerpilih();

        if (idTransaksi == -1) {

            tampilkanError("Pilih transaksi terlebih dahulu.");

            return;
        }

        if (txtJumlahBayar.getText().trim().isEmpty()) {

            tampilkanError("Jumlah pembayaran wajib diisi.");

            return;
        }

        try {

            BigDecimal jumlahBayar = new BigDecimal(
                    txtJumlahBayar.getText().trim()
            );

            String metode =
                    (String) cmbMetode.getSelectedItem();

            int idPembayaran =
                    pembayaranService.bayar(
                            idTransaksi,
                            jumlahBayar,
                            metode
                    );

            JOptionPane.showMessageDialog(
                    this,
                    "Pembayaran berhasil disimpan."
                            + "\nID Pembayaran: "
                            + idPembayaran,
                    "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE
            );

            txtJumlahBayar.setText("");

            tampilkanDetailTransaksi();

        } catch (NumberFormatException e) {

            tampilkanError(
                    "Jumlah pembayaran harus berupa angka."
            );

        } catch (Exception e) {

            tampilkanError(e.getMessage());
        }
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
