package view;

import dao.PelangganDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import model.Pelanggan;

/** CRUD page for LaundryKu customers. */
public class PelangganView extends JPanel {
    private final PelangganDAO dao = new PelangganDAO();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Nama pelanggan", "No. telepon", "Alamat"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField searchField = UIStyle.searchField("Cari nama / telepon / alamat");
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private List<Pelanggan> allCustomers = new ArrayList<>();

    public PelangganView() {
        setLayout(new BorderLayout(0, 18));
        setBackground(UIStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        add(createHeader(), BorderLayout.NORTH);
        add(createTablePanel(), BorderLayout.CENTER);
        loadData();
    }

    private JPanel createHeader() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 15));
        wrapper.setOpaque(false);
        JLabel title = new JLabel("Data Pelanggan");
        title.setFont(UIStyle.TITLE_FONT);
        title.setForeground(UIStyle.NAVY);
        JLabel subtitle = new JLabel("Kelola informasi pelanggan LaundryKu.");
        subtitle.setFont(UIStyle.SUBTITLE_FONT);
        subtitle.setForeground(UIStyle.MUTED);
        JPanel labels = new JPanel(new GridLayout(2, 1, 0, 5));
        labels.setOpaque(false);
        labels.add(title); labels.add(subtitle);

        JPanel tools = new JPanel(new BorderLayout(10, 0));
        tools.setOpaque(false);
        searchField.setPreferredSize(new java.awt.Dimension(280, 40));
        searchField.addActionListener(e -> filterRows());
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterRows(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterRows(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterRows(); }
        });
        tools.add(searchField, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        javax.swing.JButton refresh = UIStyle.button("Muat ulang", UIStyle.NAVY);
        refresh.addActionListener(e -> loadData());
        javax.swing.JButton add = UIStyle.button("+ Tambah pelanggan", UIStyle.BLUE);
        add.addActionListener(e -> showForm(null));
        buttons.add(refresh); buttons.add(add);
        tools.add(buttons, BorderLayout.EAST);
        wrapper.add(labels, BorderLayout.NORTH);
        wrapper.add(tools, BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(UIStyle.cardBorder());
        JLabel heading = new JLabel("Daftar pelanggan");
        heading.setFont(new Font("SansSerif", Font.BOLD, 16));
        heading.setForeground(UIStyle.NAVY);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        table.setRowHeight(32);
        table.setFont(UIStyle.BODY_FONT);
        table.setForeground(UIStyle.TEXT);
        table.setSelectionBackground(new Color(220, 235, 250));
        table.setSelectionForeground(UIStyle.TEXT);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(238, 243, 249));
        table.setFillsViewportHeight(true);
        table.setRowSorter(sorter);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER));
        panel.add(heading, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        actions.setOpaque(false);
        javax.swing.JButton edit = UIStyle.button("Edit", UIStyle.BLUE);
        edit.addActionListener(e -> editSelected());
        javax.swing.JButton delete = UIStyle.button("Hapus", UIStyle.DANGER);
        delete.addActionListener(e -> deleteSelected());
        actions.add(edit); actions.add(delete);
        panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void loadData() {
        allCustomers = dao.getAllPelanggan();
        model.setRowCount(0);
        for (Pelanggan p : allCustomers) {
            model.addRow(new Object[]{p.getIdPelanggan(), p.getNama(), p.getNoTelepon(), p.getAlamat()});
        }
        filterRows();
    }

    private void filterRows() {
        String text = searchField.getText().trim();
        if (text.isEmpty()) sorter.setRowFilter(null);
        else sorter.setRowFilter(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text)));
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { message("Pilih pelanggan yang ingin diedit."); return; }
        int modelRow = table.convertRowIndexToModel(row);
        int id = (int) model.getValueAt(modelRow, 0);
        for (Pelanggan p : allCustomers) if (p.getIdPelanggan() == id) { showForm(p); return; }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { message("Pilih pelanggan yang ingin dihapus."); return; }
        int modelRow = table.convertRowIndexToModel(row);
        int id = (int) model.getValueAt(modelRow, 0);
        String nama = String.valueOf(model.getValueAt(modelRow, 1));
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus data pelanggan '" + nama + "'?", "Konfirmasi hapus",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (dao.deletePelanggan(id)) { loadData(); message("Data pelanggan berhasil dihapus."); }
            else message("Data gagal dihapus. Pelanggan mungkin sudah memiliki transaksi.");
        }
    }

    private void showForm(Pelanggan selected) {
        boolean edit = selected != null;
        JTextField nama = new JTextField(edit ? selected.getNama() : "", 22);
        JTextField telepon = new JTextField(edit ? selected.getNoTelepon() : "", 22);
        JTextArea alamat = new JTextArea(edit ? safe(selected.getAlamat()) : "", 4, 22);
        alamat.setLineWrap(true); alamat.setWrapStyleWord(true);
        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Nama pelanggan *")); form.add(nama);
        form.add(new JLabel("Nomor telepon *")); form.add(telepon);
        form.add(new JLabel("Alamat")); form.add(new JScrollPane(alamat));
        int result = JOptionPane.showConfirmDialog(this, form,
                edit ? "Edit pelanggan" : "Tambah pelanggan",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        if (nama.getText().trim().isEmpty() || telepon.getText().trim().isEmpty()) {
            message("Nama dan nomor telepon wajib diisi."); return;
        }
        Pelanggan p = new Pelanggan(edit ? selected.getIdPelanggan() : 0,
                nama.getText().trim(), telepon.getText().trim(), alamat.getText().trim());
        boolean success = edit ? dao.updatePelanggan(p) : dao.insertPelanggan(p);
        if (success) { loadData(); message(edit ? "Data pelanggan diperbarui." : "Pelanggan berhasil ditambahkan."); }
        else message("Data gagal disimpan. Periksa koneksi database dan input.");
    }

    private static String safe(String value) { return value == null ? "" : value; }
    private void message(String text) { JOptionPane.showMessageDialog(this, text, "LaundryKu", JOptionPane.INFORMATION_MESSAGE); }
}
