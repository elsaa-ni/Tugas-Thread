package gui;

import dao.TreatmentDAO;
import model.Treatment;
import util.AsyncRunner;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * GUI utama: Daftar Perawatan Salon.
 *
 * Aturan emas yang dipakai di seluruh class ini:
 *  1. Query database TIDAK boleh jalan di EDT (thread GUI)  -> lewat AsyncRunner.
 *  2. Hasilnya dipasang ke komponen Swing lewat invokeLater  -> sudah diurus AsyncRunner.
 *  3. Selama proses berjalan: tombol di-disable + label "Saving..." (lihat setBusy).
 */
public class SalonGUI extends JFrame {

    // ---- Palet warna (soft rose) ----
    private static final Color BG        = new Color(0xFFF5F7);
    private static final Color CARD      = Color.WHITE;
    private static final Color ROSE      = new Color(0xD6779A);
    private static final Color ROSE_DARK = new Color(0xA94F72);
    private static final Color GOLD      = new Color(0xC9A27E);
    private static final Color GREY_BTN  = new Color(0x9A8F94);
    private static final Color RED_BTN   = new Color(0xC9566B);
    private static final Color TEXT      = new Color(0x4A3A42);
    private static final Color ZEBRA     = new Color(0xFFF0F4);

    /**
     * Jeda buatan (ms) supaya tulisan "Saving..." sempat terlihat saat demo/screenshot.
     * Query asli ke database lokal terlalu cepat. Set 0 untuk mematikan.
     */
    private static final int DEMO_DELAY_MS = 3000;

    private final TreatmentDAO dao = new TreatmentDAO();
    private final NumberFormat rupiah = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"));

    // form
    private final JTextField tfNama = new JTextField();
    private final JComboBox<String> cbKategori = new JComboBox<>(
            new String[]{"Facial", "Hair", "Body", "Nail", "Makeup"});
    private final JSpinner spDurasi = new JSpinner(new SpinnerNumberModel(60, 5, 600, 5));
    private final JSpinner spHarga = new JSpinner(new SpinnerNumberModel(100000, 0, 50_000_000, 5000));
    private final JTextField tfCari = new JTextField();

    // aksi massal
    private final JComboBox<String> cbKategoriMassal = new JComboBox<>();
    private final JSpinner spPersen = new JSpinner(new SpinnerNumberModel(10.0, -90.0, 100.0, 5.0));

    // tabel
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nama Perawatan", "Kategori", "Durasi", "Harga"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    // tombol + status
    private final RoundedButton btnTambah  = new RoundedButton("Tambah", ROSE);
    private final RoundedButton btnUbah    = new RoundedButton("Ubah", GOLD);
    private final RoundedButton btnHapus   = new RoundedButton("Hapus", RED_BTN);
    private final RoundedButton btnReset   = new RoundedButton("Reset Form", GREY_BTN);
    private final RoundedButton btnCari    = new RoundedButton("Cari", ROSE_DARK);
    private final RoundedButton btnContoh  = new RoundedButton("Isi Contoh Data", GREY_BTN);
    private final RoundedButton btnTerapkan = new RoundedButton("Terapkan", ROSE_DARK);
    private final JLabel lblStatus = new JLabel("Siap.");

    private final List<AbstractButton> allButtons = new ArrayList<>();
    private int selectedId = -1;

    public SalonGUI() {
        super("Luna Beauty Salon - Daftar Perawatan");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildCenter(), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        for (AbstractButton b : new AbstractButton[]{btnTambah, btnUbah, btnHapus, btnReset, btnCari, btnContoh, btnTerapkan}) {
            allButtons.add(b);
        }
        wireEvents();
        styleTable();

        setSize(980, 640);
        setMinimumSize(new Dimension(860, 560));
        setLocationRelativeTo(null);

        loadData();          // data awal, juga lewat thread
        loadCategories();
    }

    // =====================================================================
    //  Tampilan
    // =====================================================================
    private JComponent buildHeader() {
        JPanel p = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(0xE79AB6), getWidth(), 0, new Color(0xC9A27E)));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        p.setBorder(new EmptyBorder(18, 28, 18, 28));
        JLabel title = new JLabel("Luna Beauty Salon");
        title.setFont(new Font("Serif", Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Daftar perawatan, durasi, dan harga");
        sub.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sub.setForeground(new Color(0xFFF5F7));
        JPanel texts = new JPanel(new GridLayout(2, 1));
        texts.setOpaque(false);
        texts.add(title);
        texts.add(sub);
        p.add(texts, BorderLayout.WEST);
        return p;
    }

    private JComponent buildCenter() {
        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.setBorder(new EmptyBorder(16, 24, 8, 24));
        center.add(buildFormCard(), BorderLayout.NORTH);
        center.add(buildTableCard(), BorderLayout.CENTER);
        return center;
    }

    private JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xF2D9E2), 1, true),
                new EmptyBorder(14, 16, 14, 16)));
        return p;
    }

    private JLabel fieldLabel(String s) {
        JLabel l = new JLabel(s);
        l.setFont(new Font("SansSerif", Font.BOLD, 12));
        l.setForeground(ROSE_DARK);
        return l;
    }

    private JComponent buildFormCard() {
        JPanel p = card();
        p.setLayout(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        c.gridy = 0; c.weightx = 1;
        c.gridx = 0; p.add(fieldLabel("Nama Perawatan"), c);
        c.gridx = 1; p.add(fieldLabel("Kategori"), c);
        c.gridx = 2; p.add(fieldLabel("Durasi (menit)"), c);
        c.gridx = 3; p.add(fieldLabel("Harga (Rp)"), c);

        c.gridy = 1;
        c.gridx = 0; c.weightx = 2.2; p.add(tfNama, c);
        c.gridx = 1; c.weightx = 1;   cbKategori.setEditable(true); p.add(cbKategori, c);
        c.gridx = 2; p.add(spDurasi, c);
        c.gridx = 3; p.add(spHarga, c);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btns.setOpaque(false);
        btns.add(btnTambah); btns.add(btnUbah); btns.add(btnHapus); btns.add(btnReset);
        c.gridy = 2; c.gridx = 0; c.gridwidth = 4; c.insets = new Insets(12, 2, 0, 6);
        p.add(btns, c);
        return p;
    }

    private JComponent buildTableCard() {
        JPanel p = card();
        p.setLayout(new BorderLayout(0, 10));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        tfCari.setToolTipText("Cari nama atau kategori, lalu Enter");
        JPanel left = new JPanel(new BorderLayout(8, 0));
        left.setOpaque(false);
        left.add(fieldLabel("Cari"), BorderLayout.WEST);
        left.add(tfCari, BorderLayout.CENTER);
        top.add(left, BorderLayout.CENTER);
        top.add(btnCari, BorderLayout.EAST);
        p.add(top, BorderLayout.NORTH);

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(new Color(0xF2D9E2)));
        sp.getViewport().setBackground(Color.WHITE);
        p.add(sp, BorderLayout.CENTER);

        // aksi massal (memakai transaction)
        JPanel bulk = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bulk.setOpaque(false);
        bulk.add(fieldLabel("Ubah harga satu kategori:"));
        bulk.add(cbKategoriMassal);
        bulk.add(spPersen);
        bulk.add(new JLabel("%"));
        bulk.add(btnTerapkan);
        bulk.add(Box.createHorizontalStrut(18));
        bulk.add(btnContoh);
        p.add(bulk, BorderLayout.SOUTH);
        return p;
    }

    private JComponent buildFooter() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(0xFBE4EC));
        p.setBorder(new EmptyBorder(8, 28, 8, 28));
        lblStatus.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblStatus.setForeground(ROSE_DARK);
        p.add(lblStatus, BorderLayout.WEST);
        return p;
    }

    private void styleTable() {
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setForeground(TEXT);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(new Color(0xF4B8CC));
        table.setSelectionForeground(Color.WHITE);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JTableHeader h = table.getTableHeader();
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(0, 34));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setBackground(ROSE);
                l.setForeground(Color.WHITE);
                l.setFont(new Font("SansSerif", Font.BOLD, 13));
                l.setBorder(new EmptyBorder(0, 10, 0, 10));
                l.setHorizontalAlignment(c == 0 ? SwingConstants.CENTER
                        : (c >= 3 ? SwingConstants.RIGHT : SwingConstants.LEFT));
                return l;
            }
        });

        DefaultTableCellRenderer base = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                l.setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!s) l.setBackground(r % 2 == 0 ? Color.WHITE : ZEBRA);
                if (c == 0) l.setHorizontalAlignment(SwingConstants.CENTER);
                else if (c == 3) { l.setHorizontalAlignment(SwingConstants.RIGHT); l.setText(v + " mnt"); }
                else if (c == 4) { l.setHorizontalAlignment(SwingConstants.RIGHT); l.setText("Rp " + rupiah.format(v)); }
                else l.setHorizontalAlignment(SwingConstants.LEFT);
                return l;
            }
        };
        table.setDefaultRenderer(Object.class, base);
        table.setDefaultRenderer(Integer.class, base);
        table.getColumnModel().getColumn(0).setMaxWidth(60);
    }

    // =====================================================================
    //  Event
    // =====================================================================
    private void wireEvents() {
        btnTambah.addActionListener(e -> doInsert());
        btnUbah.addActionListener(e -> doUpdate());
        btnHapus.addActionListener(e -> doDelete());
        btnReset.addActionListener(e -> resetForm());
        btnCari.addActionListener(e -> loadData());
        tfCari.addActionListener(e -> loadData());
        btnContoh.addActionListener(e -> doSeed());
        btnTerapkan.addActionListener(e -> doAdjustPrice());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) return;
            int r = table.getSelectedRow();
            if (r < 0) return;
            selectedId = (int) model.getValueAt(r, 0);
            tfNama.setText((String) model.getValueAt(r, 1));
            cbKategori.setSelectedItem(model.getValueAt(r, 2));
            spDurasi.setValue(model.getValueAt(r, 3));
            spHarga.setValue(model.getValueAt(r, 4));
        });
    }

    /** Disable semua tombol + tampilkan pesan proses (poin 4 soal). Dipanggil di EDT. */
    private void setBusy(boolean busy, String message) {
        for (AbstractButton b : allButtons) b.setEnabled(!busy);
        lblStatus.setText(message);
        setCursor(Cursor.getPredefinedCursor(busy ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    private void demoDelay() throws InterruptedException {
        if (DEMO_DELAY_MS > 0) Thread.sleep(DEMO_DELAY_MS);
    }

    private void showError(Exception ex) {
        setBusy(false, "Gagal: " + ex.getMessage());
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Terjadi kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    // =====================================================================
    //  Aksi. Pola tiap aksi:  setBusy -> AsyncRunner.run(DB di thread) -> (invokeLater) UI
    // =====================================================================
    private Treatment readForm(int id) {
        String nama = tfNama.getText().trim();
        if (nama.isEmpty()) throw new IllegalArgumentException("Nama perawatan tidak boleh kosong.");
        Object kat = cbKategori.getSelectedItem();
        String kategori = kat == null ? "" : kat.toString().trim();
        if (kategori.isEmpty()) throw new IllegalArgumentException("Kategori tidak boleh kosong.");
        return new Treatment(id, nama, kategori, (int) spDurasi.getValue(), (int) spHarga.getValue());
    }

    private void doInsert() {
        Treatment t;
        try { t = readForm(0); }
        catch (IllegalArgumentException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); return; }

        setBusy(true, "Saving...");
        AsyncRunner.run(() -> { demoDelay(); return dao.insert(t); },
                id -> { resetForm(); setBusy(false, "Tersimpan (id " + id + ")."); loadData(); loadCategories(); },
                this::showError);
    }

    private void doUpdate() {
        if (selectedId < 0) { JOptionPane.showMessageDialog(this, "Pilih dulu baris yang mau diubah."); return; }
        Treatment t;
        try { t = readForm(selectedId); }
        catch (IllegalArgumentException ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); return; }

        setBusy(true, "Saving...");
        AsyncRunner.run(() -> { demoDelay(); return dao.update(t); },
                rows -> { setBusy(false, "Perubahan tersimpan."); loadData(); loadCategories(); },
                this::showError);
    }

    private void doDelete() {
        if (selectedId < 0) { JOptionPane.showMessageDialog(this, "Pilih dulu baris yang mau dihapus."); return; }
        int ok = JOptionPane.showConfirmDialog(this, "Hapus perawatan ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (ok != JOptionPane.YES_OPTION) return;

        final int id = selectedId;
        setBusy(true, "Deleting...");
        AsyncRunner.run(() -> { demoDelay(); return dao.delete(id); },
                rows -> { resetForm(); setBusy(false, "Data dihapus."); loadData(); loadCategories(); },
                this::showError);
    }

    private void doSeed() {
        List<Treatment> list = new ArrayList<>();
        list.add(new Treatment("Facial Brightening",  "Facial", 60, 150000));
        list.add(new Treatment("Facial Acne Care",    "Facial", 75, 180000));
        list.add(new Treatment("Creambath",           "Hair",   45, 90000));
        list.add(new Treatment("Hair Spa",            "Hair",   60, 130000));
        list.add(new Treatment("Body Scrub",          "Body",   60, 175000));
        list.add(new Treatment("Aromatherapy Massage","Body",   90, 250000));
        list.add(new Treatment("Manicure Gel",        "Nail",   60, 120000));
        list.add(new Treatment("Pedicure Spa",        "Nail",   60, 110000));
        list.add(new Treatment("Makeup Pesta",        "Makeup", 90, 300000));

        setBusy(true, "Saving...");
        AsyncRunner.run(() -> { demoDelay(); return dao.insertBatch(list); },
                n -> { setBusy(false, n + " data contoh tersimpan (1 transaksi)."); loadData(); loadCategories(); },
                this::showError);
    }

    private void doAdjustPrice() {
        Object kat = cbKategoriMassal.getSelectedItem();
        if (kat == null) { JOptionPane.showMessageDialog(this, "Belum ada kategori."); return; }
        final String kategori = kat.toString();
        final double persen = (double) spPersen.getValue();

        setBusy(true, "Saving...");
        AsyncRunner.run(() -> { demoDelay(); return dao.adjustPriceByCategory(kategori, persen); },
                rows -> { setBusy(false, rows + " perawatan kategori " + kategori + " diperbarui."); loadData(); },
                this::showError);
    }

    private void loadData() {
        final String keyword = tfCari.getText();
        setBusy(true, "Loading...");
        AsyncRunner.run(() -> dao.findAll(keyword),
                list -> {
                    model.setRowCount(0);
                    for (Treatment t : list) {
                        model.addRow(new Object[]{t.getId(), t.getNamaPerawatan(), t.getKategori(), t.getDurasiMenit(), t.getHarga()});
                    }
                    setBusy(false, list.size() + " perawatan ditampilkan.");
                },
                this::showError);
    }

    private void loadCategories() {
        AsyncRunner.run(dao::findCategories,
                cats -> {
                    Object current = cbKategoriMassal.getSelectedItem();
                    cbKategoriMassal.removeAllItems();
                    for (String c : cats) cbKategoriMassal.addItem(c);
                    if (current != null) cbKategoriMassal.setSelectedItem(current);
                },
                ex -> { /* pesan error sudah ditampilkan oleh loadData */ });
    }

    private void resetForm() {
        selectedId = -1;
        tfNama.setText("");
        cbKategori.setSelectedIndex(0);
        spDurasi.setValue(60);
        spHarga.setValue(100000);
        table.clearSelection();
    }

    public static void main(String[] args) {
        // Semua pembuatan GUI wajib di EDT
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
            catch (Exception ignored) { }
            new SalonGUI().setVisible(true);
        });
    }
}
