/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package navbar;

import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import koneksi.koneksi;
/**
 *
 * @author ACER
 */
public class Peminjaman extends javax.swing.JPanel {

    
    
    
// ====== Aturan & konstanta ======
    // maks_buku & masa_pinjam dibaca dari tabel `pengaturan` (nilai di bawah hanya cadangan).
    private int    maksBuku    = 3;
    private int    lamaPinjam  = 7;                 // hari
    private static final int ID_PETUGAS = 1;         // TODO: ganti dengan id_petugas yang login
    private String namaPetugas = "Administrator";    // dibaca dari tabel petugas
    private static final DateTimeFormatter DMY = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    // ====== SQL (sesuai db_perpustakaan.sql) ======
    private static final String SQL_PENGATURAN = "SELECT kunci, nilai FROM pengaturan";
    private static final String SQL_PETUGAS    = "SELECT nama FROM petugas WHERE id_petugas = ?";
    private static final String SQL_PEMINJAM =
        "SELECT id_peminjam, nis, nama, kelas FROM peminjam ORDER BY nama";
    // v_buku_stok = eksemplar - jumlah yang sedang dipinjam
    private static final String SQL_BUKU_TERSEDIA =
        "SELECT kode, judul, tersedia FROM v_buku_stok " +
        "WHERE kondisi IN ('Baik','Rusak ringan') AND tersedia > 0 ORDER BY kode";
    private static final String SQL_TERSEDIA_SATU =
        "SELECT tersedia FROM v_buku_stok WHERE kode = ? AND kondisi IN ('Baik','Rusak ringan')";
    private static final String SQL_AKTIF =
        "SELECT no_pinjam, nama_peminjam, buku, jatuh_tempo, hari_terlambat " +
        "FROM v_peminjaman WHERE status = 'Dipinjam' ORDER BY no_pinjam";
    private static final String SQL_COUNT_NO =
        "SELECT COUNT(*) FROM peminjaman WHERE no_pinjam LIKE ?";
    private static final String SQL_TERLAMBAT =
        "SELECT COUNT(*) FROM peminjaman WHERE id_peminjam = ? AND status = 'Dipinjam' AND jatuh_tempo < CURDATE()";
    private static final String SQL_INSERT_HEAD =
        "INSERT INTO peminjaman (no_pinjam, tgl_pinjam, jatuh_tempo, id_peminjam, id_petugas, status) " +
        "VALUES (?,?,?,?,?,'Dipinjam')";
    private static final String SQL_INSERT_DETAIL =
        "INSERT INTO detail_peminjaman (no_pinjam, kode_buku) VALUES (?,?)";

    // ====== Warna (sama dengan HTML) ======
    private static final Color NAVY     = new Color(0x1A237E);
    private static final Color BG       = new Color(0xEEF0F4);
    private static final Color BORDER   = new Color(0xDEE2E6);
    private static final Color HEAD_BG  = new Color(0xF8F9FA);
    private static final Color TH_BG    = new Color(0xF1F3F5);
    private static final Color TEXT     = new Color(0x212529);
    private static final Color MUTED    = new Color(0x495057);
    private static final Color INPUT_BD = new Color(0xADB5BD);
    private static final Color OK       = new Color(0x2E7D32);
    private static final Color WARN     = new Color(0xE65100);
    private static final Color NO       = new Color(0xC62828);
    private static final Color GRAY     = new Color(0x546E7A);
    private static final Font  F        = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font  FB       = new Font("Segoe UI", Font.BOLD, 12);

    // ====== State ======
    private Connection conn;
    private final List<String[]> daftarPeminjam = new ArrayList<>();   // {id, nis, nama, kelas}
    private final List<String[]> keranjang = new ArrayList<>();        // {kode, judul}
    private String[] selP = null;
    private boolean adjusting = false;

    private static class BookItem {
        final String kode, judul; final int tersedia;
        BookItem(String k, String j, int t) { kode = k; judul = j; tersedia = t; }
        @Override public String toString() { return kode + " \u2013 " + judul + " (tersedia " + tersedia + ")"; }
    }
    private final List<BookItem> bukuOk = new ArrayList<>();

    // ====== Komponen ======
    private JTextField txtNo, txtTgl, txtBatas, txtPetugas, txtNama, txtKelas, txtPeminjamEditor;
    private JComboBox<String> cmbPeminjam;
    private JComboBox<BookItem> cmbBuku;
    private JPanel hintWarn;
    private JLabel lblJumlah, lblKembali, lblAktif;
    private DefaultTableModel cartModel, aktifModel;
    private JTable cartTable, aktifTable;
    private JScrollPane scrollMain;

    public Peminjaman() {
        try { conn = koneksi.getConnection(); }
        catch (Exception e) { JOptionPane.showMessageDialog(this, "Gagal koneksi: " + e.getMessage()); }
        loadPengaturan();

        setPreferredSize(new Dimension(780, 540));
        setMinimumSize(new Dimension(780, 540));
        setLayout(new BorderLayout());
        add(buildNavbar(), BorderLayout.PAGE_START);
        add(buildContent(), BorderLayout.CENTER);
        refreshSemua();
    }

    /** Baca masa_pinjam, maks_buku (tabel pengaturan) dan nama petugas. */
    private void loadPengaturan() {
        if (conn == null) return;
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(SQL_PENGATURAN)) {
            while (rs.next()) {
                String k = rs.getString(1), v = rs.getString(2);
                try {
                    if ("masa_pinjam".equals(k)) lamaPinjam = Integer.parseInt(v.trim());
                    else if ("maks_buku".equals(k)) maksBuku = Integer.parseInt(v.trim());
                } catch (NumberFormatException ignore) { }
            }
        } catch (Exception ignore) { }
        try (PreparedStatement ps = conn.prepareStatement(SQL_PETUGAS)) {
            ps.setInt(1, ID_PETUGAS);
            try (ResultSet rs = ps.executeQuery()) { if (rs.next()) namaPetugas = rs.getString(1); }
        } catch (Exception ignore) { }
    }

    // =========================================================
    //  NAVBAR
    // =========================================================
    private JPanel buildNavbar() {
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        nav.setBackground(NAVY);
        nav.setPreferredSize(new Dimension(780, 50));
        JLabel title = new JLabel("Peminjaman");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        title.setBorder(new EmptyBorder(11, 0, 0, 0));
        nav.add(title);
        for (String s : new String[]{">", "Transaksi", ">", "Peminjaman"}) {
            JLabel l = new JLabel(s);
            l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            l.setForeground(new Color(255, 255, 255, 180));
            l.setBorder(new EmptyBorder(16, 0, 0, 0));
            nav.add(l);
        }
        return nav;
    }

    // =========================================================
    //  KONTEN
    // =========================================================
    private JComponent buildContent() {
        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setBackground(BG);
        stack.setBorder(new EmptyBorder(16, 16, 16, 16));
        JComponent form = buildFormCard(), aktif = buildAktifCard();
        form.setAlignmentX(LEFT_ALIGNMENT);
        aktif.setAlignmentX(LEFT_ALIGNMENT);
        stack.add(form);
        stack.add(Box.createVerticalStrut(14));
        stack.add(aktif);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(BG);
        wrap.add(stack, BorderLayout.NORTH);

        scrollMain = new JScrollPane(wrap, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollMain.setBorder(null);
        scrollMain.getViewport().setBackground(BG);
        scrollMain.getVerticalScrollBar().setUnitIncrement(16);
        return scrollMain;
    }

    // ---------- Kartu: Form peminjaman ----------
    private JComponent buildFormCard() {
        txtNo      = input(true);
        txtTgl     = input(true);
        txtBatas   = input(true);
        txtPetugas = input(true);
        txtNama    = input(true);
        txtKelas   = input(true);
        txtPetugas.setText(namaPetugas);

        // Peminjam: combo editable (ketik NIS/NIP atau nama, atau pilih dari daftar)
        cmbPeminjam = new JComboBox<>();
        cmbPeminjam.setEditable(true);
        cmbPeminjam.setFont(F);
        cmbPeminjam.setBackground(Color.WHITE);
        txtPeminjamEditor = (JTextField) cmbPeminjam.getEditor().getEditorComponent();
        txtPeminjamEditor.putClientProperty("JTextField.placeholderText", "Pilih dari daftar peminjam");
        txtPeminjamEditor.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { cocokkanPeminjam(); }
            public void removeUpdate(DocumentEvent e)  { cocokkanPeminjam(); }
            public void changedUpdate(DocumentEvent e) { cocokkanPeminjam(); }
        });

        cmbBuku = new JComboBox<>();
        cmbBuku.setFont(F);
        cmbBuku.setBackground(Color.WHITE);

        hintWarn = new JPanel(new BorderLayout());
        hintWarn.setBackground(new Color(0xFFF3CD));
        hintWarn.setBorder(new CompoundBorder(new MatteBorder(0, 3, 0, 0, WARN), new EmptyBorder(8, 10, 8, 10)));
        JLabel hw = new JLabel("Peminjam ini punya buku terlambat. Selesaikan pengembalian dulu.");
        hw.setFont(F);
        hw.setForeground(new Color(0x7C2D12));
        hintWarn.add(hw);
        hintWarn.setVisible(false);

        RoundButton btnTambah = new RoundButton("+ Tambah buku", WARN);
        btnTambah.addActionListener(e -> tambahBuku());

        // tabel keranjang
        cartModel = new DefaultTableModel(new Object[]{"Kode", "Judul", ""}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new EmptyTable(cartModel, "Belum ada buku (maks. " + maksBuku + ")");
        styleTable(cartTable, new int[]{80, 260, 70});
        cartTable.getColumnModel().getColumn(2).setCellRenderer(new PillRenderer(v -> new Color[]{NO, Color.WHITE}));
        cartTable.getColumnModel().getColumn(2).setMinWidth(70);
        cartTable.getColumnModel().getColumn(2).setMaxWidth(70);
        cartTable.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int r = cartTable.rowAtPoint(e.getPoint()), c = cartTable.columnAtPoint(e.getPoint());
                if (r >= 0 && c == 2) { keranjang.remove(r); renderKeranjang(); }
            }
        });
        handCursor(cartTable, 2);
        JScrollPane spCart = new JScrollPane(cartTable);
        spCart.setBorder(new LineBorder(BORDER));
        spCart.getViewport().setBackground(Color.WHITE);
        spCart.setPreferredSize(new Dimension(0, 128));

        lblJumlah  = new JLabel("0 buku");
        lblKembali = new JLabel("Kembali: -");
        for (JLabel l : new JLabel[]{lblJumlah, lblKembali}) { l.setFont(FB); l.setForeground(TEXT); }
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 8));
        foot.setBackground(HEAD_BG);
        foot.setBorder(new MatteBorder(0, 1, 1, 1, BORDER));
        foot.add(lblJumlah);
        foot.add(lblKembali);

        RoundButton btnBatal = new RoundButton("Batal", GRAY);
        btnBatal.addActionListener(e -> resetForm());
        RoundButton btnSimpan = new RoundButton("Simpan peminjaman", OK);
        btnSimpan.addActionListener(e -> simpan());
        JPanel acts = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        acts.setOpaque(false);
        acts.setBorder(new MatteBorder(1, 0, 0, 0, new Color(0xE9ECEF)));
        acts.add(btnBatal);
        acts.add(btnSimpan);

        JPanel addRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        addRow.setOpaque(false);
        addRow.setBorder(new EmptyBorder(0, 0, 10, 0));
        addRow.add(btnTambah);

        JPanel grid1 = grid(2, field("No. pinjam (otomatis)", txtNo), field("Tgl pinjam", txtTgl));
        JPanel grid2 = grid(2, field("Batas kembali (+" + lamaPinjam + " hari)", txtBatas), field("Petugas", txtPetugas));
        JPanel pRow  = field("Peminjam (ketik NIS/NIP atau nama)", cmbPeminjam);
        JPanel grid3 = grid(2, field("Nama (terisi otomatis)", txtNama), field("Kelas / Jabatan", txtKelas));
        JPanel bRow  = field("Tambah buku (hanya yang tersedia & layak pinjam)", cmbBuku);

        JPanel hintWrap = new JPanel(new BorderLayout());
        hintWrap.setOpaque(false);
        hintWrap.setBorder(new EmptyBorder(0, 0, 10, 0));
        hintWrap.add(hintWarn);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(14, 14, 0, 14));
        for (JComponent c : new JComponent[]{grid1, grid2, pRow, grid3, hintWrap, bRow, addRow, spCart, foot, acts}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            body.add(c);
        }
        return card(new JLabel("Form peminjaman"), null, body);
    }

    // ---------- Kartu: Peminjaman aktif ----------
    private JComponent buildAktifCard() {
        lblAktif = new JLabel("0 transaksi");
        JPanel badge = pillPanel(lblAktif, new Color(0xFFEDD5), new Color(0x7C2D12));

        aktifModel = new DefaultTableModel(
                new Object[]{"No. pinjam", "Peminjam", "Buku", "Jatuh tempo", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        aktifTable = new EmptyTable(aktifModel, "Tidak ada peminjaman aktif");
        styleTable(aktifTable, new int[]{110, 100, 170, 80, 120});
        aktifTable.getColumnModel().getColumn(4).setCellRenderer(new PillRenderer(v ->
            v.startsWith("Terlambat") ? new Color[]{new Color(0xFEE2E2), new Color(0x7F1D1D)}
                                      : new Color[]{new Color(0xFFEDD5), new Color(0x7C2D12)}));
        JScrollPane sp = new JScrollPane(aktifTable);
        sp.setBorder(null);
        sp.getViewport().setBackground(Color.WHITE);
        sp.setPreferredSize(new Dimension(0, 190));
        return card(new JLabel("Peminjaman aktif"), badge, sp);
    }

    // =========================================================
    //  LOGIKA
    // =========================================================
    private void refreshSemua() {
        refreshHeader();
        loadPeminjamList();
        loadBuku();
        loadAktif();
        renderKeranjang();
    }

    private void refreshHeader() {
        LocalDate t = LocalDate.now();
        txtNo.setText(nextNoPinjam(t));
        txtTgl.setText(t.format(DMY));
        LocalDate due = t.plusDays(lamaPinjam);
        txtBatas.setText(due.format(DMY));
        lblKembali.setText("Kembali: " + due.format(DMY));
    }

    /** NP-yyyyMMdd + urutan 2 digit (sama dengan nextNo() di HTML). */
    private String nextNoPinjam(LocalDate t) {
        String prefix = "NP-" + t.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        try (PreparedStatement ps = conn.prepareStatement(SQL_COUNT_NO)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return String.format("%s%02d", prefix, rs.getInt(1) + 1);
            }
        } catch (Exception e) {
            return prefix + "01";
        }
    }

    private void loadPeminjamList() {
        daftarPeminjam.clear();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(SQL_PEMINJAM)) {
            while (rs.next())
                daftarPeminjam.add(new String[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)});
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load peminjam: " + e.getMessage());
        }
        adjusting = true;
        cmbPeminjam.removeAllItems();
        for (String[] p : daftarPeminjam) cmbPeminjam.addItem(labelPeminjam(p));
        txtPeminjamEditor.setText("");
        adjusting = false;
        setPeminjam(null);
    }

    private static String labelPeminjam(String[] p) { return p[1] + " \u2013 " + p[2]; }

    private void loadBuku() {
        bukuOk.clear();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(SQL_BUKU_TERSEDIA)) {
            while (rs.next()) bukuOk.add(new BookItem(rs.getString(1), rs.getString(2), rs.getInt(3)));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load buku: " + e.getMessage());
        }
        isiComboBuku();
    }

    /** Hanya buku yang belum ada di keranjang (seperti filter !cartP.includes di HTML). */
    private void isiComboBuku() {
        cmbBuku.removeAllItems();
        for (BookItem b : bukuOk) {
            boolean sudah = keranjang.stream().anyMatch(k -> k[0].equals(b.kode));
            if (!sudah) cmbBuku.addItem(b);
        }
    }

    private void loadAktif() {
        aktifModel.setRowCount(0);
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(SQL_AKTIF)) {
            while (rs.next()) {
                int telat = Math.max(0, rs.getInt("hari_terlambat"));
                aktifModel.addRow(new Object[]{
                    rs.getString(1), rs.getString(2), rs.getString("buku"),
                    rs.getDate("jatuh_tempo").toLocalDate().format(DMY),
                    telat > 0 ? "Terlambat " + telat + " hari" : "Dipinjam"});
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load peminjaman aktif: " + e.getMessage());
        }
        lblAktif.setText(aktifModel.getRowCount() + " transaksi");
    }

    // ----- Peminjam -----
    private void cocokkanPeminjam() {
        if (adjusting) return;
        String q = txtPeminjamEditor.getText().trim();
        String[] hit = null;
        if (!q.isEmpty()) {
            for (String[] p : daftarPeminjam)
                if (labelPeminjam(p).equals(q) || p[1].equals(q)) { hit = p; break; }
        }
        setPeminjam(hit);
    }

    private void setPeminjam(String[] p) {
        selP = p;
        txtNama.setText(p == null ? "" : p[2]);
        txtKelas.setText(p == null ? "" : p[3]);
        hintWarn.setVisible(p != null && punyaTerlambat(p[0]));
    }

    private boolean punyaTerlambat(String idPeminjam) {
        try (PreparedStatement ps = conn.prepareStatement(SQL_TERLAMBAT)) {
            ps.setString(1, idPeminjam);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getInt(1) > 0; }
        } catch (Exception e) { return false; }
    }

    // ----- Keranjang -----
    private void tambahBuku() {
        BookItem b = (BookItem) cmbBuku.getSelectedItem();
        if (b == null) { JOptionPane.showMessageDialog(this, "Tidak ada buku tersedia"); return; }
        if (keranjang.size() >= maksBuku) {
            JOptionPane.showMessageDialog(this, "Maksimal " + maksBuku + " buku per transaksi");
            return;
        }
        keranjang.add(new String[]{b.kode, b.judul});
        renderKeranjang();
    }

    private void renderKeranjang() {
        cartModel.setRowCount(0);
        for (String[] k : keranjang) cartModel.addRow(new Object[]{k[0], k[1], "Hapus"});
        lblJumlah.setText(keranjang.size() + " buku");
        isiComboBuku();
    }

    // ----- Simpan & reset -----
    private void simpan() {
        if (selP == null) { JOptionPane.showMessageDialog(this, "Pilih peminjam dari daftar"); return; }
        if (keranjang.isEmpty()) { JOptionPane.showMessageDialog(this, "Tambahkan minimal satu buku"); return; }
        if (punyaTerlambat(selP[0])) {
            JOptionPane.showMessageDialog(this, "Peminjam masih punya buku terlambat");
            hintWarn.setVisible(true);
            return;
        }

        LocalDate t = LocalDate.now();
        String no = nextNoPinjam(t);
        try {
            conn.setAutoCommit(false);

            // cek ulang ketersediaan (menghindari dua transaksi mengambil eksemplar terakhir)
            for (String[] k : keranjang) {
                try (PreparedStatement ps = conn.prepareStatement(SQL_TERSEDIA_SATU)) {
                    ps.setString(1, k[0]);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next() || rs.getInt(1) <= 0)
                            throw new SQLException("Buku \"" + k[1] + "\" sudah tidak tersedia.");
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_HEAD)) {
                ps.setString(1, no);
                ps.setDate(2, java.sql.Date.valueOf(t));
                ps.setDate(3, java.sql.Date.valueOf(t.plusDays(lamaPinjam)));
                ps.setString(4, selP[0]);
                ps.setInt(5, ID_PETUGAS);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT_DETAIL)) {
                for (String[] k : keranjang) {
                    ps.setString(1, no);
                    ps.setString(2, k[0]);
                    ps.executeUpdate();
                }
            }
            conn.commit();
            JOptionPane.showMessageDialog(this, "Peminjaman tersimpan (" + no + ")");
            resetForm();
        } catch (Exception e) {
            try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            JOptionPane.showMessageDialog(this, "Gagal simpan, transaksi dibatalkan: " + e.getMessage());
        } finally {
            try { conn.setAutoCommit(true); } catch (SQLException ex) { ex.printStackTrace(); }
        }
    }

    private void resetForm() {
        keranjang.clear();
        refreshSemua();
        scrollMain.getVerticalScrollBar().setValue(0);
    }

    // =========================================================
    //  HELPER UI
    // =========================================================
    private JTextField input(boolean readOnly) {
        JTextField t = new JTextField();
        t.setFont(readOnly ? FB : F);
        t.setBorder(new CompoundBorder(new LineBorder(INPUT_BD, 1, true), new EmptyBorder(3, 8, 3, 8)));
        if (readOnly) {
            t.setEditable(false);
            t.setBackground(new Color(0xE9ECEF));
            t.setForeground(MUTED);
        }
        return t;
    }

    private JPanel field(String label, JComponent c) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(MUTED);
        c.setPreferredSize(new Dimension(0, 30));
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        p.add(l, BorderLayout.NORTH);
        p.add(c, BorderLayout.CENTER);
        p.setBorder(new EmptyBorder(0, 0, 10, 0));
        return p;
    }

    private JPanel grid(int cols, JComponent... items) {
        JPanel g = new JPanel(new GridLayout(1, cols, 10, 0));
        g.setOpaque(false);
        for (JComponent c : items) g.add(c);
        return g;
    }

    private JPanel card(JLabel title, JComponent right, JComponent body) {
        title.setFont(FB);
        title.setForeground(TEXT);
        JPanel head = new JPanel(new BorderLayout(8, 0));
        head.setBackground(HEAD_BG);
        head.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(9, 14, 9, 14)));
        head.add(title, BorderLayout.WEST);
        if (right != null) head.add(right, BorderLayout.EAST);
        JPanel c = new JPanel(new BorderLayout());
        c.setBackground(Color.WHITE);
        c.setBorder(new LineBorder(BORDER, 1, true));
        c.add(head, BorderLayout.NORTH);
        c.add(body, BorderLayout.CENTER);
        return c;
    }

    private JPanel pillPanel(JLabel l, Color bg, Color fg) {
        JPanel w = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        w.setOpaque(false);
        w.add(new Pill(l, bg, fg));
        return w;
    }

    private void styleTable(JTable t, int[] widths) {
        t.setFont(F);
        t.setForeground(TEXT);
        t.setRowHeight(30);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(TH_BG);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionBackground(new Color(0xE8EAF6));
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader th = t.getTableHeader();
        th.setReorderingAllowed(false);
        th.setPreferredSize(new Dimension(0, 30));
        th.setDefaultRenderer((tb, v, sel, foc, r, c) -> {
            JLabel l = new JLabel(String.valueOf(v));
            l.setOpaque(true);
            l.setBackground(TH_BG);
            l.setForeground(MUTED);
            l.setFont(new Font("Segoe UI", Font.BOLD, 11));
            l.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(0, 10, 0, 10)));
            return l;
        });
        DefaultTableCellRenderer text = new DefaultTableCellRenderer();
        text.setBorder(new EmptyBorder(0, 10, 0, 10));
        t.setDefaultRenderer(Object.class, text);
        for (int i = 0; i < widths.length; i++) t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
    }

    private void handCursor(JTable t, int col) {
        t.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int r = t.rowAtPoint(e.getPoint()), c = t.columnAtPoint(e.getPoint());
                t.setCursor(Cursor.getPredefinedCursor(r >= 0 && c == col ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });
    }

    /** Tabel yang menampilkan teks tengah saat kosong. */
    private static class EmptyTable extends JTable {
        private final String emptyText;
        EmptyTable(TableModel m, String emptyText) { super(m); this.emptyText = emptyText; }
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getRowCount() == 0) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(0x6C757D));
                g2.setFont(F);
                FontMetrics fm = g2.getFontMetrics();
                int y = Math.max(getHeight() / 2, 22) ;
                g2.drawString(emptyText, (getWidth() - fm.stringWidth(emptyText)) / 2, y);
                g2.dispose();
            }
        }
    }

    /** Badge berbentuk pil. */
    private static class Pill extends JPanel {
        private final Color bg;
        Pill(JLabel l, Color bg, Color fg) {
            super(new BorderLayout());
            this.bg = bg;
            setOpaque(false);
            l.setFont(new Font("Segoe UI", Font.BOLD, 11));
            l.setForeground(fg);
            l.setBorder(new EmptyBorder(2, 9, 2, 9));
            add(l);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bg);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Renderer sel berbentuk badge; warna ditentukan oleh nilai sel. */
    private static class PillRenderer implements TableCellRenderer {
        private final Function<String, Color[]> colors;
        PillRenderer(Function<String, Color[]> colors) { this.colors = colors; }
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            String s = String.valueOf(v);
            Color[] cl = colors.apply(s);
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
            p.setOpaque(true);
            p.setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            p.add(new Pill(new JLabel(s), cl[0], cl[1]));
            return p;
        }
    }

    /** Tombol rounded berwarna (tidak terpengaruh Look & Feel). */
    private static class RoundButton extends JButton {
        private final Color base;
        RoundButton(String text, Color base) {
            super(text);
            this.base = base;
            setFont(FB);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setContentAreaFilled(false);
            setBorder(new EmptyBorder(7, 14, 7, 14));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = base;
            if (getModel().isPressed()) c = base.darker();
            else if (getModel().isRollover()) c = base.brighter();
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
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
