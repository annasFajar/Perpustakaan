/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package navbar;



import com.github.lgooddatepicker.components.DatePicker;
import com.github.lgooddatepicker.components.DatePickerSettings;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import koneksi.koneksi;
/**
 *
 * @author ACER
 */
public class Pengembalian extends javax.swing.JPanel {

     /* ===================== SQL (sesuai db_perpustakaan.sql) ===================== */

    private static final String SQL_DENDA_PER_HARI =
        "SELECT nilai FROM pengaturan WHERE kunci = 'denda_per_hari'";

    /** Semua peminjaman yang belum dikembalikan (+ judul bukunya digabung). */
    private static final String SQL_AKTIF =
        "SELECT p.no_pinjam, p.tgl_pinjam, p.jatuh_tempo, m.nama, m.kelas, " +
        "       GROUP_CONCAT(b.judul ORDER BY b.judul SEPARATOR ', ') AS buku " +
        "FROM peminjaman p " +
        "JOIN peminjam m ON m.id_peminjam = p.id_peminjam " +
        "JOIN detail_peminjaman d ON d.no_pinjam = p.no_pinjam " +
        "JOIN buku b ON b.kode = d.kode_buku " +
        "WHERE p.status = 'Dipinjam' " +
        "GROUP BY p.no_pinjam, p.tgl_pinjam, p.jatuh_tempo, m.nama, m.kelas " +
        "ORDER BY p.jatuh_tempo ASC, p.no_pinjam ASC";

    private static final String SQL_BUKU_PINJAM =
        "SELECT d.kode_buku, b.judul FROM detail_peminjaman d " +
        "JOIN buku b ON b.kode = d.kode_buku " +
        "WHERE d.no_pinjam = ? ORDER BY d.kode_buku";

    private static final String SQL_RIWAYAT =
        "SELECT p.no_pinjam, m.nama, p.tgl_kembali, p.denda FROM peminjaman p " +
        "JOIN peminjam m ON m.id_peminjam = p.id_peminjam " +
        "WHERE p.status = 'Dikembalikan' " +
        "ORDER BY p.tgl_kembali DESC, p.no_pinjam DESC";

    private static final String SQL_UPDATE_PINJAM =
        "UPDATE peminjaman SET status = 'Dikembalikan', tgl_kembali = ?, denda = ? " +
        "WHERE no_pinjam = ? AND status = 'Dipinjam'";
    private static final String SQL_UPDATE_DETAIL =
        "UPDATE detail_peminjaman SET kondisi_kembali = ? WHERE no_pinjam = ? AND kode_buku = ?";
    private static final String SQL_BUKU_HILANG =
        "UPDATE buku SET eksemplar = GREATEST(eksemplar - 1, 0) WHERE kode = ?";
    private static final String SQL_BUKU_KONDISI =
        "UPDATE buku SET kondisi = ? WHERE kode = ?";
    private static final String SQL_LOG =
        "INSERT INTO log_kondisi (kode_buku, kondisi, rak, tgl, keterangan) " +
        "SELECT kode, ?, rak, ?, ? FROM buku WHERE kode = ?";

    /* ===================== Konstanta tampilan ===================== */

    private static final String[] KOND = {"Baik", "Rusak ringan", "Rusak berat", "Hilang"};

    private static final Color BG_PAGE = new Color(0xEE, 0xF0, 0xF4);
    private static final Color BORDER  = new Color(0xDE, 0xE2, 0xE6);
    private static final Color BG_HEAD = new Color(0xF8, 0xF9, 0xFA);
    private static final Color TH_BG   = new Color(0xF1, 0xF3, 0xF5);
    private static final Color TH_FG   = new Color(0x49, 0x50, 0x57);
    private static final Color TEXT    = new Color(0x21, 0x25, 0x29);
    private static final Color OK      = new Color(0x2E, 0x7D, 0x32);
    private static final Color GRAY    = new Color(0x54, 0x6E, 0x7A);

    private static final Font F_BASE = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font F_BOLD = new Font("Segoe UI", Font.BOLD, 12);

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final NumberFormat NF = NumberFormat.getInstance(Locale.forLanguageTag("id-ID"));

    private record Pinjaman(String no, LocalDate tgl, LocalDate due, String nama, String kelas, String buku) {
        @Override public String toString() {
            boolean telat = hariTelat(due, LocalDate.now()) > 0;
            return no + " – " + nama + (telat ? " (terlambat)" : "");
        }
    }

    /* ===================== State ===================== */

    private Connection conn;
    private final List<Pinjaman> aktif = new ArrayList<>();
    private Pinjaman terpilih;
    private boolean loading;
    private long dendaPerHari = 500;   // dibaca dari tabel pengaturan

    private final JComboBox<Object> cmbTransaksi = new JComboBox<>();
    private final JTextField tfNama = roField(), tfKelas = roField(),
                             tfTglPinjam = roField(), tfJatuh = roField(),
                             tfTelat = roField(), tfDenda = roField();
    private final JLabel lblDenda = new JLabel();
    private DatePicker dpKembali;
    private DefaultTableModel mdlBuku;
    private JTable tblBuku;
    private CardLayout detailLayout;
    private JPanel detailPanel;
    private ListCard cardTerlambat, cardRiwayat;

    public Pengembalian() {
        initUI();
        muatData();
    }

    /* ===================== UI ===================== */

    private void initUI() {
        setPreferredSize(new Dimension(780, 540));
        setMinimumSize(new Dimension(780, 540));
        setLayout(new BorderLayout());
        add(buildNavbar(), BorderLayout.PAGE_START);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(BG_PAGE);
        content.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        content.setPreferredSize(new Dimension(748, 462));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;

        gc.gridx = 0; gc.weightx = 0.57;
        gc.insets = new java.awt.Insets(0, 0, 0, 7);
        content.add(buildFormCard(), gc);

        cardTerlambat = new ListCard("Buku terlambat",
            new String[]{"No. pinjam", "Peminjam", "Buku", "Terlambat"},
            new int[]{100, 80, 100, 80}, 3, "Tidak ada yang terlambat",
            t -> new Color[]{new Color(0xFE, 0xE2, 0xE2), new Color(0x7F, 0x1D, 0x1D)});
        cardRiwayat = new ListCard("Riwayat pengembalian",
            new String[]{"No. pinjam", "Peminjam", "Tgl kembali", "Denda"},
            new int[]{100, 90, 80, 80}, 3, "Belum ada data",
            t -> "Rp 0".equals(t)
                ? new Color[]{new Color(0xD1, 0xFA, 0xE5), new Color(0x06, 0x5F, 0x46)}
                : new Color[]{new Color(0xFE, 0xF3, 0xC7), new Color(0x78, 0x35, 0x0F)});

        JPanel right = new JPanel(new GridLayout(2, 1, 0, 12));
        right.setOpaque(false);
        right.add(cardTerlambat);
        right.add(cardRiwayat);

        gc.gridx = 1; gc.weightx = 0.43;
        gc.insets = new java.awt.Insets(0, 7, 0, 0);
        content.add(right, gc);

        JScrollPane sp = new JScrollPane(content,
            ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getViewport().setBackground(BG_PAGE);
        add(sp, BorderLayout.CENTER);
    }

    private JPanel buildNavbar() {
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        nav.setBackground(new Color(11, 11, 101));
        nav.setPreferredSize(new Dimension(780, 50));
        Font big = new Font("Baskerville Old Face", Font.BOLD, 18);
        Font small = new Font("Baskerville Old Face", Font.PLAIN, 12);
        for (String[] t : new String[][]{{"Pengembalian", "b"}, {">", "s"}, {"Transaksi", "s"}}) {
            JLabel l = new JLabel(t[0]);
            l.setFont("b".equals(t[1]) ? big : small);
            l.setForeground(Color.WHITE);
            nav.add(l);
        }
        return nav;
    }

    private JPanel buildFormCard() {
        // --- Pemilihan transaksi (selalu tampil) ---
        cmbTransaksi.setFont(F_BASE);
        cmbTransaksi.setPreferredSize(new Dimension(100, 28));
        cmbTransaksi.addActionListener(e -> { if (!loading) pilihTransaksi(); });

        // --- Tabel kondisi buku ---
        mdlBuku = new DefaultTableModel(new String[]{"Kode", "Judul", "Kondisi"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 2; }
        };
        tblBuku = new JTable(mdlBuku);
        styleTable(tblBuku);
        tblBuku.getColumnModel().getColumn(0).setPreferredWidth(60);
        tblBuku.getColumnModel().getColumn(1).setPreferredWidth(190);
        tblBuku.getColumnModel().getColumn(2).setPreferredWidth(110);
        JComboBox<String> cbKond = new JComboBox<>(KOND);
        cbKond.setFont(F_BASE);
        tblBuku.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(cbKond));
        JScrollPane spBuku = new JScrollPane(tblBuku);
        spBuku.setBorder(BorderFactory.createLineBorder(BORDER));
        spBuku.getViewport().setBackground(Color.WHITE);
        spBuku.setPreferredSize(new Dimension(100, 104));
        spBuku.setMaximumSize(new Dimension(Integer.MAX_VALUE, 104));
        spBuku.setAlignmentX(Component.LEFT_ALIGNMENT);

        // --- Tanggal kembali ---
        DatePickerSettings ds = new DatePickerSettings();
        ds.setFormatForDatesCommonEra("dd-MM-yyyy");
        ds.setAllowEmptyDates(false);
        dpKembali = new DatePicker(ds);
        dpKembali.setDate(LocalDate.now());
        dpKembali.addDateChangeListener(e -> hitungDenda());

        // --- Panel form (tampil setelah transaksi dipilih) ---
        lblDenda.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblDenda.setForeground(TH_FG);
        lblDenda.setText("Denda (Rp " + NF.format(dendaPerHari) + "/hari/buku)");

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.add(row(field("Peminjam", tfNama), field("Kelas / Jabatan", tfKelas)));
        form.add(gap(8));
        form.add(row(field("Tgl pinjam", tfTglPinjam), field("Jatuh tempo", tfJatuh),
                     field("Tgl kembali aktual", dpKembali)));
        form.add(gap(8));
        form.add(row(field("Hari terlambat", tfTelat), field(lblDenda, tfDenda)));
        form.add(gap(8));
        JLabel lblKond = new JLabel("Kondisi buku saat dikembalikan");
        lblKond.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblKond.setForeground(TH_FG);
        lblKond.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(lblKond);
        form.add(gap(3));
        form.add(spBuku);
        form.add(gap(8));

        JButton btnReset = makeButton("Reset", GRAY);
        btnReset.addActionListener(e -> cmbTransaksi.setSelectedIndex(0));
        JButton btnSimpan = makeButton("Simpan pengembalian", OK);
        btnSimpan.addActionListener(e -> simpan());
        JPanel acts = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acts.setOpaque(false);
        acts.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xE9, 0xEC, 0xEF)));
        acts.add(btnReset);
        acts.add(btnSimpan);
        acts.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        acts.setAlignmentX(Component.LEFT_ALIGNMENT);
        form.add(acts);

        // --- Hint (tampil sebelum dipilih) ---
        JLabel hintLbl = new JLabel("<html>Pilih transaksi untuk menampilkan data peminjam, denda, dan kondisi buku.</html>");
        hintLbl.setFont(F_BASE);
        hintLbl.setForeground(new Color(0x28, 0x35, 0x93));
        JPanel hint = new JPanel(new BorderLayout());
        hint.setBackground(new Color(0xE8, 0xEA, 0xF6));
        hint.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 3, 0, 0, new Color(0x39, 0x49, 0xAB)),
            BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        hint.add(hintLbl, BorderLayout.CENTER);
        JPanel hintWrap = new JPanel(new BorderLayout());
        hintWrap.setOpaque(false);
        hintWrap.add(hint, BorderLayout.NORTH);

        detailLayout = new CardLayout();
        detailPanel = new JPanel(detailLayout);
        detailPanel.setOpaque(false);
        detailPanel.add(hintWrap, "hint");
        detailPanel.add(form, "form");
        detailPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        body.add(field("Pilih transaksi peminjaman", cmbTransaksi), BorderLayout.NORTH);
        body.add(detailPanel, BorderLayout.CENTER);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(BORDER));
        card.add(cardHeader("Form pengembalian"), BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    /* ===================== DATA ===================== */

    public void muatData() {
        try {
            conn = koneksi.getConnection();

            // Tarif denda dari tabel pengaturan (default 500 bila tidak ada)
            try (PreparedStatement ps = conn.prepareStatement(SQL_DENDA_PER_HARI);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) dendaPerHari = Long.parseLong(rs.getString("nilai").trim());
            } catch (NumberFormatException ignored) { /* pakai default */ }
            lblDenda.setText("Denda (Rp " + NF.format(dendaPerHari) + "/hari/buku)");

            // Peminjaman aktif
            aktif.clear();
            try (PreparedStatement ps = conn.prepareStatement(SQL_AKTIF);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    aktif.add(new Pinjaman(
                        rs.getString("no_pinjam"),
                        rs.getDate("tgl_pinjam").toLocalDate(),
                        rs.getDate("jatuh_tempo").toLocalDate(),
                        rs.getString("nama"), rs.getString("kelas"), rs.getString("buku")));
                }
            }

            // Combo transaksi
            loading = true;
            cmbTransaksi.removeAllItems();
            cmbTransaksi.addItem("-- pilih no. pinjam --");
            for (Pinjaman p : aktif) cmbTransaksi.addItem(p);
            cmbTransaksi.setSelectedIndex(0);
            loading = false;
            terpilih = null;
            detailLayout.show(detailPanel, "hint");

            // Buku terlambat
            LocalDate today = LocalDate.now();
            List<Object[]> telat = new ArrayList<>();
            for (Pinjaman p : aktif) {
                long h = hariTelat(p.due(), today);
                if (h > 0) telat.add(new Object[]{p.no(), p.nama(), p.buku(), h + " hari"});
            }
            cardTerlambat.setRows(telat);

            // Riwayat pengembalian
            List<Object[]> riwayat = new ArrayList<>();
            try (PreparedStatement ps = conn.prepareStatement(SQL_RIWAYAT);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date tk = rs.getDate("tgl_kembali");
                    riwayat.add(new Object[]{
                        rs.getString("no_pinjam"), rs.getString("nama"),
                        tk == null ? "-" : tk.toLocalDate().format(FMT),
                        rp(rs.getLong("denda"))});
                }
            }
            cardRiwayat.setRows(riwayat);

        } catch (Exception e) {
            loading = false;
            JOptionPane.showMessageDialog(this, "Gagal load data pengembalian: " + e.getMessage());
        }
    }

    private void pilihTransaksi() {
        Object o = cmbTransaksi.getSelectedItem();
        if (!(o instanceof Pinjaman p)) {
            terpilih = null;
            detailLayout.show(detailPanel, "hint");
            return;
        }
        terpilih = p;
        tfNama.setText(p.nama());
        tfKelas.setText(p.kelas());
        tfTglPinjam.setText(p.tgl().format(FMT));
        tfJatuh.setText(p.due().format(FMT));

        mdlBuku.setRowCount(0);
        try {
            conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(SQL_BUKU_PINJAM)) {
                ps.setString(1, p.no());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        mdlBuku.addRow(new Object[]{rs.getString("kode_buku"), rs.getString("judul"), "Baik"});
                    }
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load buku pinjaman: " + e.getMessage());
        }

        dpKembali.setDate(LocalDate.now());
        hitungDenda();
        detailLayout.show(detailPanel, "form");
    }

    private void hitungDenda() {
        if (terpilih == null || dpKembali == null || dpKembali.getDate() == null) return;
        long hari = hariTelat(terpilih.due(), dpKembali.getDate());
        tfTelat.setText(hari + " hari");
        tfDenda.setText(rp(hari * dendaPerHari * mdlBuku.getRowCount()));
    }

    /* ===================== SIMPAN ===================== */

    private void simpan() {
        if (terpilih == null) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi terlebih dahulu!");
            return;
        }
        if (tblBuku.isEditing()) tblBuku.getCellEditor().stopCellEditing();

        LocalDate tk = dpKembali.getDate();
        if (tk == null) {
            JOptionPane.showMessageDialog(this, "Tanggal kembali harus diisi!");
            return;
        }
        if (tk.isBefore(terpilih.tgl())) {
            JOptionPane.showMessageDialog(this, "Tanggal kembali tidak boleh sebelum tanggal pinjam!");
            return;
        }

        long hari = hariTelat(terpilih.due(), tk);
        long denda = hari * dendaPerHari * mdlBuku.getRowCount();

        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);

            // 1. Tutup peminjaman (hanya jika masih berstatus Dipinjam)
            try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_PINJAM)) {
                ps.setDate(1, java.sql.Date.valueOf(tk));
                ps.setLong(2, denda);
                ps.setString(3, terpilih.no());
                if (ps.executeUpdate() == 0) {
                    throw new java.sql.SQLException(
                        "Transaksi " + terpilih.no() + " sudah dikembalikan atau tidak ditemukan.");
                }
            }

            // 2. Per buku: kondisi kembali, stok/kondisi buku, log kondisi
            for (int i = 0; i < mdlBuku.getRowCount(); i++) {
                String kode = (String) mdlBuku.getValueAt(i, 0);
                String kond = (String) mdlBuku.getValueAt(i, 2);

                try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE_DETAIL)) {
                    ps.setString(1, kond);
                    ps.setString(2, terpilih.no());
                    ps.setString(3, kode);
                    ps.executeUpdate();
                }

                if ("Hilang".equals(kond)) {
                    try (PreparedStatement ps = conn.prepareStatement(SQL_BUKU_HILANG)) {
                        ps.setString(1, kode);
                        ps.executeUpdate();
                    }
                } else if (!"Baik".equals(kond)) {
                    try (PreparedStatement ps = conn.prepareStatement(SQL_BUKU_KONDISI)) {
                        ps.setString(1, kond);
                        ps.setString(2, kode);
                        ps.executeUpdate();
                    }
                }

                if (!"Baik".equals(kond)) {
                    try (PreparedStatement ps = conn.prepareStatement(SQL_LOG)) {
                        ps.setString(1, kond);
                        ps.setDate(2, java.sql.Date.valueOf(tk));
                        ps.setString(3, "Saat pengembalian " + terpilih.no());
                        ps.setString(4, kode);
                        ps.executeUpdate();
                    }
                }
            }

            conn.commit();
            JOptionPane.showMessageDialog(this,
                "Pengembalian tersimpan" + (denda > 0 ? " · denda " + rp(denda) : ""));
            muatData();

        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (Exception ex) { ex.printStackTrace(); }
            JOptionPane.showMessageDialog(this, "Gagal simpan, transaksi dibatalkan: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (Exception ex) { ex.printStackTrace(); }
        }
    }

    /* ===================== HELPER ===================== */

    private static long hariTelat(LocalDate due, LocalDate kembali) {
        return Math.max(0, ChronoUnit.DAYS.between(due, kembali));
    }

    private static String rp(long n) { return "Rp " + NF.format(n); }

    private static JTextField roField() {
        JTextField t = new JTextField();
        t.setEditable(false);
        t.setFont(F_BOLD);
        t.setForeground(TH_FG);
        t.setBackground(new Color(0xE9, 0xEC, 0xEF));
        t.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createDashedBorder(new Color(0xAD, 0xB5, 0xBD)),
            BorderFactory.createEmptyBorder(3, 6, 3, 6)));
        t.setPreferredSize(new Dimension(60, 28));
        return t;
    }

    private static JPanel field(String label, JComponent c) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(TH_FG);
        return field(l, c);
    }

    private static JPanel field(JLabel l, JComponent c) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        p.add(l, BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        p.setAlignmentX(Component.LEFT_ALIGNMENT);
        return p;
    }

    private static JPanel row(JComponent... items) {
        JPanel r = new JPanel(new GridLayout(1, items.length, 10, 0));
        r.setOpaque(false);
        for (JComponent c : items) r.add(c);
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        r.setAlignmentX(Component.LEFT_ALIGNMENT);
        return r;
    }

    private static Component gap(int h) {
        return javax.swing.Box.createRigidArea(new Dimension(0, h));
    }

    private static JPanel cardHeader(String title) {
        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(BG_HEAD);
        head.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
            BorderFactory.createEmptyBorder(9, 14, 9, 14)));
        JLabel l = new JLabel(title);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(TEXT);
        head.add(l, BorderLayout.WEST);
        return head;
    }

    private static JButton makeButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        return b;
    }

    private static void styleTable(JTable t) {
        t.setFont(F_BASE);
        t.setForeground(TEXT);
        t.setRowHeight(26);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(TH_BG);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(new Color(0xE8, 0xEA, 0xF6));
        t.setSelectionForeground(TEXT);
        JTableHeader th = t.getTableHeader();
        th.setReorderingAllowed(false);
        th.setPreferredSize(new Dimension(0, 28));
        th.setDefaultRenderer(new HeaderRenderer());
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        cell.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        t.setDefaultRenderer(Object.class, cell);
    }

    /* ===================== KOMPONEN KHUSUS ===================== */

    /** Card berisi tabel read-only + pesan kosong, dengan badge pada satu kolom. */
    private static class ListCard extends JPanel {
        private final DefaultTableModel model;
        private final CardLayout cl = new CardLayout();
        private final JPanel body = new JPanel(cl);

        ListCard(String title, String[] cols, int[] widths, int badgeCol,
                 String emptyText, Function<String, Color[]> colors) {
            super(new BorderLayout());
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createLineBorder(BORDER));
            add(cardHeader(title), BorderLayout.NORTH);

            model = new DefaultTableModel(cols, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            JTable t = new JTable(model);
            styleTable(t);
            for (int i = 0; i < widths.length; i++) t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
            t.getColumnModel().getColumn(badgeCol).setCellRenderer(new BadgeRenderer(colors));

            JScrollPane sp = new JScrollPane(t);
            sp.setBorder(null);
            sp.getViewport().setBackground(Color.WHITE);

            JLabel empty = new JLabel(emptyText, SwingConstants.CENTER);
            empty.setFont(F_BASE);
            empty.setForeground(new Color(0x6C, 0x75, 0x7D));

            body.add(sp, "tabel");
            body.add(empty, "kosong");
            add(body, BorderLayout.CENTER);
        }

        void setRows(List<Object[]> rows) {
            model.setRowCount(0);
            for (Object[] r : rows) model.addRow(r);
            cl.show(body, rows.isEmpty() ? "kosong" : "tabel");
        }
    }

    private static class HeaderRenderer implements TableCellRenderer {
        private final JLabel lbl = new JLabel();
        HeaderRenderer() {
            lbl.setOpaque(true);
            lbl.setBackground(TH_BG);
            lbl.setForeground(TH_FG);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                BorderFactory.createEmptyBorder(0, 8, 0, 8)));
        }
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            lbl.setText(v == null ? "" : v.toString());
            return lbl;
        }
    }

    private static class BadgeRenderer implements TableCellRenderer {
        private final JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 3));
        private final Pill pill = new Pill();
        private final Function<String, Color[]> colors;
        BadgeRenderer(Function<String, Color[]> colors) { this.colors = colors; wrap.add(pill); }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean f, int r, int c) {
            String s = v == null ? "-" : v.toString();
            wrap.setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            pill.setText(s);
            Color[] cc = colors.apply(s);
            pill.setColors(cc[0], cc[1]);
            return wrap;
        }
    }

    private static class Pill extends JLabel {
        private Color bg = Color.LIGHT_GRAY;
        Pill() {
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setBorder(BorderFactory.createEmptyBorder(2, 8, 2, 8));
        }
        void setColors(Color bg, Color fg) { this.bg = bg; setForeground(fg); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }
   
     
    
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        navbar = new javax.swing.JPanel();
        divNavbar = new javax.swing.JPanel();
        nav9 = new javax.swing.JLabel();
        nav10 = new javax.swing.JLabel();
        nav11 = new javax.swing.JLabel();
        nav12 = new javax.swing.JLabel();
        nav13 = new javax.swing.JLabel();
        layout = new javax.swing.JPanel();
        mainContain = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        nav14 = new javax.swing.JLabel();
        nav15 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        nav16 = new javax.swing.JLabel();
        nav17 = new javax.swing.JLabel();
        jTextField3 = new javax.swing.JTextField();
        nav18 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jTextField5 = new javax.swing.JTextField();
        nav19 = new javax.swing.JLabel();
        nav20 = new javax.swing.JLabel();
        jTextField6 = new javax.swing.JTextField();
        jTextField7 = new javax.swing.JTextField();
        nav21 = new javax.swing.JLabel();
        nav22 = new javax.swing.JLabel();
        jTextField8 = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jComboBox1 = new javax.swing.JComboBox<>();
        nav24 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        nav23 = new javax.swing.JLabel();
        nav27 = new javax.swing.JLabel();
        nav28 = new javax.swing.JLabel();
        nav29 = new javax.swing.JLabel();
        cetakTransaksi = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        labelTotal = new javax.swing.JLabel();
        kembalian = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        inputBayar = new javax.swing.JTextField();

        setMaximumSize(new java.awt.Dimension(780, 540));
        setMinimumSize(new java.awt.Dimension(780, 540));
        setLayout(new java.awt.BorderLayout());

        navbar.setBackground(new java.awt.Color(11, 11, 101));
        navbar.setMaximumSize(new java.awt.Dimension(780, 50));
        navbar.setMinimumSize(new java.awt.Dimension(780, 50));
        navbar.setPreferredSize(new java.awt.Dimension(780, 50));

        divNavbar.setOpaque(false);

        nav9.setFont(new java.awt.Font("Baskerville Old Face", 1, 18)); // NOI18N
        nav9.setForeground(new java.awt.Color(255, 255, 255));
        nav9.setText("Form Pembelian");

        nav10.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav10.setForeground(new java.awt.Color(255, 255, 255));
        nav10.setText(">");

        nav11.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav11.setForeground(new java.awt.Color(255, 255, 255));
        nav11.setText("Transaksi");

        nav12.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav12.setForeground(new java.awt.Color(255, 255, 255));
        nav12.setText(">");

        nav13.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav13.setForeground(new java.awt.Color(255, 255, 255));
        nav13.setText("Pembelian");

        javax.swing.GroupLayout divNavbarLayout = new javax.swing.GroupLayout(divNavbar);
        divNavbar.setLayout(divNavbarLayout);
        divNavbarLayout.setHorizontalGroup(
            divNavbarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(divNavbarLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(nav9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(nav10, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(nav11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(nav12, javax.swing.GroupLayout.PREFERRED_SIZE, 6, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(nav13)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        divNavbarLayout.setVerticalGroup(
            divNavbarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(divNavbarLayout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addGroup(divNavbarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(nav9, javax.swing.GroupLayout.DEFAULT_SIZE, 28, Short.MAX_VALUE)
                    .addComponent(nav10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(nav11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(nav12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(nav13))
                .addContainerGap())
        );

        javax.swing.GroupLayout navbarLayout = new javax.swing.GroupLayout(navbar);
        navbar.setLayout(navbarLayout);
        navbarLayout.setHorizontalGroup(
            navbarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(navbarLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(divNavbar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(501, Short.MAX_VALUE))
        );
        navbarLayout.setVerticalGroup(
            navbarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(navbarLayout.createSequentialGroup()
                .addGap(5, 5, 5)
                .addComponent(divNavbar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(5, 5, 5))
        );

        add(navbar, java.awt.BorderLayout.PAGE_START);

        layout.setBackground(new java.awt.Color(204, 204, 255));
        layout.setMaximumSize(new java.awt.Dimension(780, 540));
        layout.setMinimumSize(new java.awt.Dimension(780, 540));

        mainContain.setBackground(new java.awt.Color(204, 204, 255));
        mainContain.setMaximumSize(new java.awt.Dimension(695, 310));
        mainContain.setMinimumSize(new java.awt.Dimension(695, 310));
        mainContain.setPreferredSize(new java.awt.Dimension(695, 310));

        jPanel1.setMaximumSize(new java.awt.Dimension(330, 0));
        jPanel1.setMinimumSize(new java.awt.Dimension(330, 0));
        jPanel1.setPreferredSize(new java.awt.Dimension(330, 0));

        nav14.setFont(new java.awt.Font("Baskerville Old Face", 1, 18)); // NOI18N
        nav14.setText("Input Barang");

        nav15.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav15.setText("Id. Pembelian");

        jTextField1.addActionListener(this::jTextField1ActionPerformed);

        jTextField2.addActionListener(this::jTextField2ActionPerformed);

        nav16.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav16.setText("No. PO");

        nav17.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav17.setText("Tanggal Pembelian ");

        jTextField3.addActionListener(this::jTextField3ActionPerformed);

        nav18.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav18.setText("Cari kode / nama barang");

        jTextField4.addActionListener(this::jTextField4ActionPerformed);

        jTextField5.addActionListener(this::jTextField5ActionPerformed);

        nav19.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav19.setText("Nama barang ");

        nav20.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav20.setText("Harga Beli");

        jTextField6.addActionListener(this::jTextField6ActionPerformed);

        jTextField7.addActionListener(this::jTextField7ActionPerformed);

        nav21.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav21.setText("Qty");

        nav22.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav22.setText("Keterangan ");

        jTextField8.addActionListener(this::jTextField8ActionPerformed);

        jButton1.setBackground(new java.awt.Color(255, 51, 51));
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("Reset");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        jButton2.setBackground(new java.awt.Color(51, 204, 0));
        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("+ Tambah Ke Keranjang");
        jButton2.addActionListener(this::jButton2ActionPerformed);

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        nav24.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav24.setText("Supplier");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(nav14)
                        .addGap(129, 129, 129))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(nav18)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(6, 6, 6)
                                .addComponent(nav22)))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jTextField8, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jTextField4, javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(nav15))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(nav16)
                                        .addGap(124, 124, 124))
                                    .addComponent(jTextField2)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(nav17))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(nav19)
                                        .addGap(83, 83, 83))
                                    .addComponent(jTextField5)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(nav20)
                                    .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGap(36, 36, 36)
                                        .addComponent(nav21))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGap(28, 28, 28)
                                        .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(26, 26, 26)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(nav24)
                                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(23, 23, 23))))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jButton1)
                .addGap(35, 35, 35)
                .addComponent(jButton2)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addComponent(nav14)
                .addGap(34, 34, 34)
                .addComponent(nav18)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(nav15)
                                    .addGap(0, 0, 0)
                                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(nav16)
                                    .addGap(22, 22, 22)))
                            .addComponent(jTextField2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(nav19)
                                    .addGap(22, 22, 22))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(nav17)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(jTextField5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(nav20)
                            .addComponent(nav24)
                            .addComponent(nav21))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jComboBox1)
                            .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(nav22)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, 52, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2))
                .addGap(36, 36, 36))
        );

        jPanel2.setMaximumSize(new java.awt.Dimension(330, 0));
        jPanel2.setMinimumSize(new java.awt.Dimension(330, 0));

        nav23.setFont(new java.awt.Font("Baskerville Old Face", 1, 18)); // NOI18N
        nav23.setText("Keranjang Belanja");

        nav27.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav27.setText("Total");

        nav28.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav28.setText("Uang Bayar");

        nav29.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav29.setText("Kembalian");

        cetakTransaksi.setBackground(new java.awt.Color(51, 204, 0));
        cetakTransaksi.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        cetakTransaksi.setForeground(new java.awt.Color(255, 255, 255));
        cetakTransaksi.setText("Cetak Transaksi");
        cetakTransaksi.addActionListener(this::cetakTransaksiActionPerformed);

        jButton4.setBackground(new java.awt.Color(255, 51, 51));
        jButton4.setForeground(new java.awt.Color(255, 255, 255));
        jButton4.setText("Batal");
        jButton4.addActionListener(this::jButton4ActionPerformed);

        labelTotal.setFont(new java.awt.Font("Baskerville Old Face", 0, 14)); // NOI18N
        labelTotal.setText("Rp -");

        kembalian.setFont(new java.awt.Font("Baskerville Old Face", 0, 14)); // NOI18N
        kembalian.setText("Rp -");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Nama Barang", "Qty", "Subtotal"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.Integer.class, java.lang.Double.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane3.setViewportView(jTable1);

        inputBayar.setText("-");
        inputBayar.addActionListener(this::inputBayarActionPerformed);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(107, 107, 107)
                        .addComponent(nav23))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(nav27)
                                    .addComponent(labelTotal, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(nav29)
                                    .addComponent(kembalian, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(40, 40, 40)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(nav28)
                                    .addComponent(inputBayar)))
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 325, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(43, 43, 43)
                                .addComponent(jButton4)
                                .addGap(40, 40, 40)
                                .addComponent(cetakTransaksi, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(12, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(nav23)
                .addGap(34, 34, 34)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 143, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(nav27)
                    .addComponent(nav28))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(labelTotal)
                        .addGap(18, 18, 18)
                        .addComponent(nav29)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(kembalian))
                    .addComponent(inputBayar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(50, 50, 50)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cetakTransaksi)
                    .addComponent(jButton4))
                .addGap(27, 27, 27))
        );

        javax.swing.GroupLayout mainContainLayout = new javax.swing.GroupLayout(mainContain);
        mainContain.setLayout(mainContainLayout);
        mainContainLayout.setHorizontalGroup(
            mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainContainLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 373, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        mainContainLayout.setVerticalGroup(
            mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, mainContainLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 448, Short.MAX_VALUE))
                .addContainerGap())
        );

        javax.swing.GroupLayout layoutLayout = new javax.swing.GroupLayout(layout);
        layout.setLayout(layoutLayout);
        layoutLayout.setHorizontalGroup(
            layoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layoutLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(mainContain, javax.swing.GroupLayout.PREFERRED_SIZE, 750, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(15, Short.MAX_VALUE))
        );
        layoutLayout.setVerticalGroup(
            layoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layoutLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(mainContain, javax.swing.GroupLayout.PREFERRED_SIZE, 460, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(65, Short.MAX_VALUE))
        );

        add(layout, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField2ActionPerformed

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField3ActionPerformed

    private void jTextField4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField4ActionPerformed
        
    }//GEN-LAST:event_jTextField4ActionPerformed

    private void jTextField5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField5ActionPerformed

    private void jTextField6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField6ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField6ActionPerformed

    private void jTextField7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField7ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField7ActionPerformed

    private void jTextField8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField8ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField8ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed

    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
       
    }//GEN-LAST:event_jButton2ActionPerformed

    private void cetakTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cetakTransaksiActionPerformed
       
    }//GEN-LAST:event_cetakTransaksiActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed

     
    }//GEN-LAST:event_jButton4ActionPerformed

    private void inputBayarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_inputBayarActionPerformed
        
    }//GEN-LAST:event_inputBayarActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton cetakTransaksi;
    private javax.swing.JPanel divNavbar;
    private javax.swing.JTextField inputBayar;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton4;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField6;
    private javax.swing.JTextField jTextField7;
    private javax.swing.JTextField jTextField8;
    private javax.swing.JLabel kembalian;
    private javax.swing.JLabel labelTotal;
    private javax.swing.JPanel layout;
    private javax.swing.JPanel mainContain;
    private javax.swing.JLabel nav10;
    private javax.swing.JLabel nav11;
    private javax.swing.JLabel nav12;
    private javax.swing.JLabel nav13;
    private javax.swing.JLabel nav14;
    private javax.swing.JLabel nav15;
    private javax.swing.JLabel nav16;
    private javax.swing.JLabel nav17;
    private javax.swing.JLabel nav18;
    private javax.swing.JLabel nav19;
    private javax.swing.JLabel nav20;
    private javax.swing.JLabel nav21;
    private javax.swing.JLabel nav22;
    private javax.swing.JLabel nav23;
    private javax.swing.JLabel nav24;
    private javax.swing.JLabel nav27;
    private javax.swing.JLabel nav28;
    private javax.swing.JLabel nav29;
    private javax.swing.JLabel nav9;
    private javax.swing.JPanel navbar;
    // End of variables declaration//GEN-END:variables
}
