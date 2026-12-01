package view;

import dao.LayananDAO;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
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
import model.Layanan;

/** CRUD page for LaundryKu service types. */
public class LayananView extends JPanel {
    private final LayananDAO dao = new LayananDAO();
    private final NumberFormat currency = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("id-ID"));
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Nama layanan", "Harga / kg", "Estimasi (hari)", "Deskripsi"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField searchField = UIStyle.searchField("Cari nama atau deskripsi layanan");
    private final TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(model);
    private List<Layanan> allServices = new ArrayList<>();

    public LayananView() {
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
        JLabel title = new JLabel("Jenis Layanan");
        title.setFont(UIStyle.TITLE_FONT); title.setForeground(UIStyle.NAVY);
        JLabel subtitle = new JLabel("Atur layanan, tarif per kilogram, dan estimasi pengerjaan.");
        subtitle.setFont(UIStyle.SUBTITLE_FONT); subtitle.setForeground(UIStyle.MUTED);
        JPanel labels = new JPanel(new GridLayout(2, 1, 0, 5));
        labels.setOpaque(false); labels.add(title); labels.add(subtitle);
        JPanel tools = new JPanel(new BorderLayout(10, 0)); tools.setOpaque(false);
        searchField.setPreferredSize(new java.awt.Dimension(280, 40));
        searchField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { filterRows(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { filterRows(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterRows(); }
        });
        tools.add(searchField, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0)); buttons.setOpaque(false);
        javax.swing.JButton refresh = UIStyle.button("Muat ulang", UIStyle.NAVY);
        refresh.addActionListener(e -> loadData());
        javax.swing.JButton add = UIStyle.button("+ Tambah layanan", UIStyle.BLUE);
        add.addActionListener(e -> showForm(null));
        buttons.add(refresh); buttons.add(add); tools.add(buttons, BorderLayout.EAST);
        wrapper.add(labels, BorderLayout.NORTH); wrapper.add(tools, BorderLayout.SOUTH);
        return wrapper;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout()); panel.setBackground(Color.WHITE); panel.setBorder(UIStyle.cardBorder());
        JLabel heading = new JLabel("Daftar jenis layanan");
        heading.setFont(new Font("SansSerif", Font.BOLD, 16)); heading.setForeground(UIStyle.NAVY);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));
        table.setRowHeight(32); table.setFont(UIStyle.BODY_FONT); table.setForeground(UIStyle.TEXT);
        table.setSelectionBackground(new Color(220, 235, 250)); table.setSelectionForeground(UIStyle.TEXT);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(238, 243, 249)); table.setFillsViewportHeight(true);
        table.setRowSorter(sorter);
        JScrollPane scroll = new JScrollPane(table); scroll.setBorder(BorderFactory.createLineBorder(UIStyle.BORDER));
        panel.add(heading, BorderLayout.NORTH); panel.add(scroll, BorderLayout.CENTER);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12)); actions.setOpaque(false);
        javax.swing.JButton edit = UIStyle.button("Edit", UIStyle.BLUE); edit.addActionListener(e -> editSelected());
        javax.swing.JButton delete = UIStyle.button("Hapus", UIStyle.DANGER); delete.addActionListener(e -> deleteSelected());
        actions.add(edit); actions.add(delete); panel.add(actions, BorderLayout.SOUTH);
        return panel;
    }

    private void loadData() {
        allServices = dao.getAllLayanan(); model.setRowCount(0);
        for (Layanan s : allServices) model.addRow(new Object[]{s.getIdLayanan(), s.getNamaLayanan(),
                currency.format(s.getHargaPerKg()), s.getEstimasiHari(), s.getDeskripsi()});
        filterRows();
    }

    private void filterRows() {
        String text = searchField.getText().trim();
        sorter.setRowFilter(text.isEmpty() ? null : RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text)));
    }

    private void editSelected() {
        int row = table.getSelectedRow(); if (row < 0) { message("Pilih layanan yang ingin diedit."); return; }
        int modelRow = table.convertRowIndexToModel(row); int id = (int) model.getValueAt(modelRow, 0);
        for (Layanan s : allServices) if (s.getIdLayanan() == id) { showForm(s); return; }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow(); if (row < 0) { message("Pilih layanan yang ingin dihapus."); return; }
        int modelRow = table.convertRowIndexToModel(row); int id = (int) model.getValueAt(modelRow, 0);
        String name = String.valueOf(model.getValueAt(modelRow, 1));
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus layanan '" + name + "'?",
                "Konfirmasi hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (dao.deleteLayanan(id)) { loadData(); message("Layanan berhasil dihapus."); }
            else message("Layanan gagal dihapus. Layanan mungkin sudah digunakan transaksi.");
        }
    }

    private void showForm(Layanan selected) {
        boolean edit = selected != null;
        JTextField nama = new JTextField(edit ? selected.getNamaLayanan() : "", 22);
        JTextField harga = new JTextField(edit ? String.valueOf(selected.getHargaPerKg()) : "", 22);
        JTextField estimasi = new JTextField(edit ? String.valueOf(selected.getEstimasiHari()) : "", 22);
        JTextArea deskripsi = new JTextArea(edit && selected.getDeskripsi() != null ? selected.getDeskripsi() : "", 3, 22);
        deskripsi.setLineWrap(true); deskripsi.setWrapStyleWord(true);
        JPanel form = new JPanel(new GridLayout(0, 1, 5, 5));
        form.add(new JLabel("Nama layanan *")); form.add(nama);
        form.add(new JLabel("Harga per kg (Rp) *")); form.add(harga);
        form.add(new JLabel("Estimasi pengerjaan (hari) *")); form.add(estimasi);
        form.add(new JLabel("Deskripsi")); form.add(new JScrollPane(deskripsi));
        int result = JOptionPane.showConfirmDialog(this, form, edit ? "Edit layanan" : "Tambah layanan",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        if (nama.getText().trim().isEmpty()) { message("Nama layanan wajib diisi."); return; }
        double price; int days;
        try { price = Double.parseDouble(harga.getText().trim()); days = Integer.parseInt(estimasi.getText().trim()); }
        catch (NumberFormatException ex) { message("Harga harus berupa angka dan estimasi harus bilangan bulat."); return; }
        if (price <= 0 || days <= 0) { message("Harga dan estimasi harus lebih dari 0."); return; }
        Layanan s = new Layanan(edit ? selected.getIdLayanan() : 0, nama.getText().trim(), price, days, deskripsi.getText().trim());
        boolean success = edit ? dao.updateLayanan(s) : dao.insertLayanan(s);
        if (success) { loadData(); message(edit ? "Layanan berhasil diperbarui." : "Layanan berhasil ditambahkan."); }
        else message("Layanan gagal disimpan. Periksa koneksi database dan input.");
    }

    private void message(String text) { JOptionPane.showMessageDialog(this, text, "LaundryKu", JOptionPane.INFORMATION_MESSAGE); }
}
