/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package navbar;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import koneksi.koneksi;
/**
 *
 * @author ACER
 */
public class PengadaanBuku extends javax.swing.JPanel {

     // ===== Palet warna (dari CSS HTML) =====
    private static final Color C_SIDEBAR = new Color(0x1a237e);
    private static final Color C_BG      = new Color(0xeef0f4);
    private static final Color C_BORDER  = new Color(0xdee2e6);
    private static final Color C_HEAD    = new Color(0xf8f9fa);
    private static final Color C_TH      = new Color(0xf1f3f5);
    private static final Color C_INPUT   = new Color(0xadb5bd);
    private static final Color C_RO      = new Color(0xe9ecef);
    private static final Color C_LABEL   = new Color(0x495057);
    private static final Color C_TEXT    = new Color(0x212529);
    private static final Color C_HINT_BG = new Color(0xe8eaf6);
    private static final Color C_HINT_FG = new Color(0x283593);
    private static final Color C_ACCENT  = new Color(0x3949ab);
    private static final Color B_OK      = new Color(0x2e7d32);
    private static final Color B_WARN    = new Color(0xe65100);
    private static final Color B_NO      = new Color(0xc62828);
    private static final Color B_GRAY    = new Color(0x546e7a);

    private static final Font F_BASE  = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font F_BOLD  = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font F_LABEL = new Font("Segoe UI", Font.BOLD, 11);

    private static final String PREFIX_ID = "PGD-";
    private static final String PREFIX_PO = "PO-";
    private static final int    MAX_RIWAYAT = 50;
    private static final double MAX_HARGA = 9_999_999_999.0;   // DECIMAL(12,2)

    // ===== Komponen =====
    private JTextField txtIdPengadaan, txtNoPo, txtTanggal, txtPeriode, txtJumlah, txtHarga;
    private JComboBox<Item> cmbPenerbit, cmbBuku;
    private JButton btnTambah, btnBatal, btnSimpan;
    private JTable tblKeranjang, tblRiwayat;
    private DefaultTableModel mdlKeranjang, mdlRiwayat;
    private JLabel lblTotalEks, lblTotalRp;

    // ===== Data sementara (keranjang) =====
    /** {kodeBuku, judul, qty(Integer), harga(Double)} */
    private final List<Object[]> keranjang = new ArrayList<>();

    private LocalDate tglMasuk = LocalDate.now();
    private boolean loading = false;   // cegah listener combo saat mengisi data

    public PengadaanBuku() {
        initUI();
        loadPenerbit();
        loadBuku();
        refreshHeader();
        refreshKeranjang();
        loadRiwayat();
    }

    // =====================================================================
    //  UI
    // =====================================================================
    private void initUI() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(780, 540));

        add(buildNavbar(), BorderLayout.NORTH);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(C_BG);
        content.setBorder(new EmptyBorder(12, 12, 12, 12));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.weighty = 1;
        g.anchor = GridBagConstraints.NORTH;

        g.gridx = 0; g.weightx = 0.47; g.insets = new Insets(0, 0, 0, 12);
        content.add(buildFormCard(), g);

        JPanel right = new JPanel();
        right.setOpaque(false);
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        JPanel cKeranjang = buildKeranjangCard();
        JPanel cRiwayat = buildRiwayatCard();
        cKeranjang.setAlignmentX(LEFT_ALIGNMENT);
        cRiwayat.setAlignmentX(LEFT_ALIGNMENT);
        right.add(cKeranjang);
        right.add(Box.createVerticalStrut(12));
        right.add(cRiwayat);

        g.gridx = 1; g.weightx = 0.53; g.insets = new Insets(0, 0, 0, 0);
        content.add(right, g);

        JScrollPane sp = new JScrollPane(content);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getViewport().setBackground(C_BG);
        add(sp, BorderLayout.CENTER);
    }

    private JPanel buildNavbar() {
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 11));
        nav.setBackground(C_SIDEBAR);
        nav.setPreferredSize(new Dimension(780, 50));

        JLabel judul = new JLabel("Pengadaan Buku");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        judul.setForeground(Color.WHITE);

        JLabel crumb = new JLabel(">   Transaksi   >   Pengadaan");
        crumb.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        crumb.setForeground(new Color(255, 255, 255, 180));

        nav.add(judul);
        nav.add(crumb);
        return nav;
    }

    // ----- Card kiri: form -----
    private JPanel buildFormCard() {
        txtIdPengadaan = roField();
        txtNoPo        = roField();
        txtTanggal     = roField();
        txtPeriode     = roField();
        cmbPenerbit    = combo();
        cmbBuku        = combo();
        txtJumlah      = field("1");
        txtHarga       = field("");
        txtHarga.putClientProperty("JTextField.placeholderText", "85000");

        btnTambah = button("+ Tambah ke daftar", B_WARN);
        btnTambah.addActionListener(e -> tambahKeDaftar());

        // Penerbit dipilih -> daftar buku difilter sesuai penerbit tsb
        // (1 transaksi pengadaan = 1 penerbit, sesuai tabel pengadaan)
        cmbPenerbit.addActionListener(e -> { if (!loading) loadBuku(); });

        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(12, 12, 12, 12));

        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        g.insets = new Insets(0, 0, 10, 0);
        body.add(buildHint(), g);

        int y = 1;
        y = addPair(body, y, "ID pengadaan (otomatis)", txtIdPengadaan, "No. PO (otomatis)", txtNoPo);
        y = addPair(body, y, "Tanggal masuk", txtTanggal, "Periode (otomatis)", txtPeriode);
        y = addFull(body, y, "Penerbit", cmbPenerbit);
        y = addFull(body, y, "Buku yang diadakan", cmbBuku);
        y = addPair(body, y, "Jumlah eksemplar", txtJumlah, "Harga satuan (Rp)", txtHarga);

        JPanel acts = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acts.setBackground(Color.WHITE);
        acts.setBorder(new MatteBorder(1, 0, 0, 0, new Color(0xe9ecef)));
        acts.add(btnTambah);
        g.gridy = y; g.gridx = 0; g.gridwidth = 2;
        g.insets = new Insets(6, 0, 0, 0);
        body.add(acts, g);

        return card("Form pengadaan buku", body);
    }

    private JComponent buildHint() {
        JLabel hint = new JLabel("<html><body style='width:270px'>Buku harus sudah terdaftar di <b>Master Buku</b>. "
                + "Judul baru? Daftarkan dulu di menu Master Buku. "
                + "Satu transaksi hanya untuk satu penerbit.</body></html>");
        hint.setFont(F_BASE);
        hint.setForeground(C_HINT_FG);
        hint.setOpaque(true);
        hint.setBackground(C_HINT_BG);
        hint.setBorder(new CompoundBorder(new MatteBorder(0, 3, 0, 0, C_ACCENT), new EmptyBorder(8, 10, 8, 10)));
        return hint;
    }

    // ----- Card kanan atas: keranjang -----
    private JPanel buildKeranjangCard() {
        mdlKeranjang = new DefaultTableModel(new Object[]{"Judul", "Eks.", "Harga", "Subtotal", ""}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblKeranjang = styledTable(mdlKeranjang);
        tblKeranjang.getColumnModel().getColumn(1).setPreferredWidth(40);
        tblKeranjang.getColumnModel().getColumn(4).setPreferredWidth(60);
        tblKeranjang.getColumnModel().getColumn(4).setMaxWidth(70);

        // Kolom "Hapus"
        DefaultTableCellRenderer hapus = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, false, false, r, c);
                l.setHorizontalAlignment(CENTER);
                l.setForeground(B_NO);
                l.setFont(F_LABEL);
                return l;
            }
        };
        tblKeranjang.getColumnModel().getColumn(4).setCellRenderer(hapus);
        tblKeranjang.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int row = tblKeranjang.rowAtPoint(e.getPoint());
                int col = tblKeranjang.columnAtPoint(e.getPoint());
                if (row >= 0 && col == 4 && row < keranjang.size()) {
                    keranjang.remove(row);
                    refreshKeranjang();
                }
            }
        });

        JScrollPane sp = tableScroll(tblKeranjang, 130);

        lblTotalEks = new JLabel("Total 0 eks.");
        lblTotalRp  = new JLabel("Rp 0");
        lblTotalEks.setFont(F_BOLD);
        lblTotalRp.setFont(F_BOLD);
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 8));
        foot.setBackground(C_HEAD);
        foot.setBorder(new MatteBorder(1, 0, 1, 0, C_BORDER));
        foot.add(lblTotalEks);
        foot.add(lblTotalRp);

        btnBatal  = button("Batal", B_GRAY);
        btnSimpan = button("Simpan pengadaan", B_OK);
        btnBatal.addActionListener(e -> { keranjang.clear(); refreshKeranjang(); });
        btnSimpan.addActionListener(e -> simpanPengadaan());
        JPanel acts = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        acts.setBackground(Color.WHITE);
        acts.add(btnBatal);
        acts.add(btnSimpan);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(foot, BorderLayout.NORTH);
        bottom.add(acts, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Color.WHITE);
        body.add(sp, BorderLayout.CENTER);
        body.add(bottom, BorderLayout.SOUTH);

        return card("Daftar buku yang diadakan", body);
    }

    // ----- Card kanan bawah: riwayat -----
    private JPanel buildRiwayatCard() {
        mdlRiwayat = new DefaultTableModel(new Object[]{"No. PO", "Tanggal", "Penerbit", "Eks.", "Total"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblRiwayat = styledTable(mdlRiwayat);
        return card("Riwayat pengadaan", tableScroll(tblRiwayat, 110));
    }

    // =====================================================================
    //  Helper komponen
    // =====================================================================
    private JPanel card(String title, JComponent body) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new LineBorder(C_BORDER));

        JLabel h = new JLabel(title);
        h.setFont(new Font("Segoe UI", Font.BOLD, 13));
        h.setForeground(C_TEXT);
        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(C_HEAD);
        head.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, C_BORDER), new EmptyBorder(9, 14, 9, 14)));
        head.add(h, BorderLayout.WEST);

        p.add(head, BorderLayout.NORTH);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    private JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setFont(F_LABEL);
        l.setForeground(C_LABEL);
        return l;
    }

    private JTextField field(String text) {
        JTextField f = new JTextField(text);
        f.setFont(F_BASE);
        f.setForeground(C_TEXT);
        f.setBorder(new CompoundBorder(new LineBorder(C_INPUT), new EmptyBorder(5, 8, 5, 8)));
        return f;
    }

    private JTextField roField() {
        JTextField f = field("");
        f.setEditable(false);
        f.setBackground(C_RO);
        f.setForeground(C_LABEL);
        f.setFont(F_BOLD);
        return f;
    }

    private JComboBox<Item> combo() {
        JComboBox<Item> c = new JComboBox<>();
        c.setFont(F_BASE);
        c.setBackground(Color.WHITE);
        return c;
    }

    private JButton button(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(F_BOLD);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(7, 14, 7, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JTable styledTable(DefaultTableModel m) {
        JTable t = new JTable(m);
        t.setFont(F_BASE);
        t.setForeground(C_TEXT);
        t.setRowHeight(26);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(C_TH);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setSelectionBackground(new Color(0xe8eaf6));
        t.setSelectionForeground(C_TEXT);

        JTableHeader th = t.getTableHeader();
        th.setReorderingAllowed(false);
        th.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, false, false, r, c);
                l.setFont(F_LABEL);
                l.setForeground(C_LABEL);
                l.setBackground(C_TH);
                l.setOpaque(true);
                l.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, C_BORDER), new EmptyBorder(0, 10, 0, 10)));
                return l;
            }
        });
        th.setPreferredSize(new Dimension(0, 28));

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer();
        cell.setBorder(new EmptyBorder(0, 10, 0, 10));
        t.setDefaultRenderer(Object.class, cell);
        return t;
    }

    private JScrollPane tableScroll(JTable t, int height) {
        JScrollPane sp = new JScrollPane(t);
        sp.setBorder(null);
        sp.getViewport().setBackground(Color.WHITE);
        sp.setPreferredSize(new Dimension(100, height));
        return sp;
    }

    private int addFull(JPanel p, int y, String lbl, JComponent c) {
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        g.gridx = 0; g.gridwidth = 2;
        g.gridy = y;     g.insets = new Insets(0, 0, 3, 0);  p.add(label(lbl), g);
        g.gridy = y + 1; g.insets = new Insets(0, 0, 10, 0); p.add(c, g);
        return y + 2;
    }

    private int addPair(JPanel p, int y, String l1, JComponent c1, String l2, JComponent c2) {
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 0.5;
        g.gridwidth = 1;
        g.gridx = 0; g.gridy = y;     g.insets = new Insets(0, 0, 3, 5);  p.add(label(l1), g);
        g.gridx = 1;                  g.insets = new Insets(0, 5, 3, 0);  p.add(label(l2), g);
        g.gridx = 0; g.gridy = y + 1; g.insets = new Insets(0, 0, 10, 5); p.add(c1, g);
        g.gridx = 1;                  g.insets = new Insets(0, 5, 10, 0); p.add(c2, g);
        return y + 2;
    }

    // =====================================================================
    //  Logika
    // =====================================================================
    private static String rp(double n) {
        return String.format(Locale.forLanguageTag("id-ID"), "Rp %,.0f", n);
    }

    private static void err(Component parent, String msg, Exception e) {
        JOptionPane.showMessageDialog(parent, msg + ": " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }

    /** ID berikutnya: PGD-001, PGD-002, ... (dihitung dari data di database) */
    private String nextId(Connection conn) throws Exception {
        String sql = "SELECT MAX(CAST(SUBSTRING(id_pengadaan, " + (PREFIX_ID.length() + 1)
                + ") AS UNSIGNED)) FROM pengadaan";
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            int max = rs.next() ? rs.getInt(1) : 0;   // NULL -> 0
            return String.format("%s%03d", PREFIX_ID, max + 1);
        }
    }

    /** No. PO berikutnya: PO-yyyyMMdd + urut 2 digit per hari (mis. PO-2026071001) */
    private String nextPo(Connection conn, LocalDate t) throws Exception {
        String prefix = PREFIX_PO + t.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String sql = "SELECT MAX(CAST(SUBSTRING(no_po, " + (prefix.length() + 1)
                + ") AS UNSIGNED)) FROM pengadaan WHERE no_po LIKE ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                int max = rs.next() ? rs.getInt(1) : 0;
                return String.format("%s%02d", prefix, max + 1);
            }
        }
    }

    private void refreshHeader() {
        tglMasuk = LocalDate.now();
        try {
            Connection conn = koneksi.getConnection();
            txtIdPengadaan.setText(nextId(conn));
            txtNoPo.setText(nextPo(conn, tglMasuk));
        } catch (Exception e) {
            txtIdPengadaan.setText(PREFIX_ID + "001");
            txtNoPo.setText(PREFIX_PO + tglMasuk.format(DateTimeFormatter.ofPattern("yyyyMMdd")) + "01");
            err(this, "Gagal membuat nomor pengadaan", e);
        }
        txtTanggal.setText(tglMasuk.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));

        // sama dengan kolom generated di tabel: Jul-Des = Semester 1, Jan-Jun = Semester 2
        int m = tglMasuk.getMonthValue(), y = tglMasuk.getYear();
        int semester = m >= 7 ? 1 : 2;
        String ta = m >= 7 ? y + "/" + (y + 1) : (y - 1) + "/" + y;
        txtPeriode.setText("Semester " + semester + " · " + ta);
    }

    private void tambahKeDaftar() {
        Item pen = (Item) cmbPenerbit.getSelectedItem();
        Item buku = (Item) cmbBuku.getSelectedItem();
        if (pen == null) {
            JOptionPane.showMessageDialog(this, "Pilih penerbit terlebih dahulu!");
            return;
        }
        if (buku == null) {
            JOptionPane.showMessageDialog(this, "Pilih buku terlebih dahulu! (penerbit ini belum punya buku di Master Buku)");
            return;
        }
        int q;
        double h;
        try {
            q = Integer.parseInt(txtJumlah.getText().trim());
            // izinkan input seperti "85.000" atau "Rp 85000"
            h = Double.parseDouble(txtHarga.getText().replaceAll("[^0-9]", ""));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah dan harga satuan harus berupa angka!");
            return;
        }
        if (q < 1 || h < 1) {
            JOptionPane.showMessageDialog(this, "Isi jumlah dan harga satuan (minimal 1)");
            return;
        }
        if (h > MAX_HARGA) {
            JOptionPane.showMessageDialog(this, "Harga satuan terlalu besar");
            return;
        }

        // Buku yang sama digabung (PK detail_pengadaan = id_pengadaan + kode_buku), harga diperbarui
        boolean ada = false;
        for (Object[] it : keranjang) {
            if (it[0].equals(buku.kode)) {
                it[2] = (int) it[2] + q;
                it[3] = h;
                ada = true;
                break;
            }
        }
        if (!ada) keranjang.add(new Object[]{buku.kode, buku.judul, q, h});

        refreshKeranjang();
        txtJumlah.setText("1");
        txtHarga.setText("");
    }

    private void refreshKeranjang() {
        mdlKeranjang.setRowCount(0);
        int eks = 0;
        double tot = 0;
        for (Object[] it : keranjang) {
            int q = (int) it[2];
            double h = (double) it[3];
            mdlKeranjang.addRow(new Object[]{it[1], q, rp(h), rp(q * h), "Hapus"});
            eks += q;
            tot += q * h;
        }
        lblTotalEks.setText("Total " + eks + " eks.");
        lblTotalRp.setText(rp(tot));

        // penerbit dikunci selama keranjang berisi (1 pengadaan = 1 penerbit)
        cmbPenerbit.setEnabled(keranjang.isEmpty());
    }

    /** Simpan ke pengadaan + detail_pengadaan dalam satu transaksi. Stok ditambah oleh trigger. */
    private void simpanPengadaan() {
        if (keranjang.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tambahkan buku terlebih dahulu");
            return;
        }
        Item pen = (Item) cmbPenerbit.getSelectedItem();
        if (pen == null) {
            JOptionPane.showMessageDialog(this, "Pilih penerbit terlebih dahulu!");
            return;
        }

        Connection conn = null;
        boolean oldAuto = true;
        try {
            conn = koneksi.getConnection();
            oldAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);

            // hitung ulang di dalam transaksi agar tidak bentrok dengan input lain
            String id = nextId(conn);
            String po = nextPo(conn, tglMasuk);

            // id_petugas tidak diisi -> memakai DEFAULT 1 dari tabel
            String sqlH = "INSERT INTO pengadaan (id_pengadaan, no_po, tgl_masuk, kode_penerbit) VALUES (?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlH)) {
                ps.setString(1, id);
                ps.setString(2, po);
                ps.setDate(3, Date.valueOf(tglMasuk));
                ps.setString(4, pen.kode);
                ps.executeUpdate();
            }

            String sqlD = "INSERT INTO detail_pengadaan (id_pengadaan, kode_buku, jumlah, harga_satuan) VALUES (?,?,?,?)";
            try (PreparedStatement ps = conn.prepareStatement(sqlD)) {
                for (Object[] it : keranjang) {
                    ps.setString(1, id);
                    ps.setString(2, (String) it[0]);
                    ps.setInt(3, (int) it[2]);
                    ps.setBigDecimal(4, java.math.BigDecimal.valueOf((double) it[3]));
                    ps.addBatch();
                }
                ps.executeBatch();   // trigger trg_dpgd_ai menambah buku.eksemplar
            }

            conn.commit();

            JOptionPane.showMessageDialog(this, "Pengadaan " + po + " tersimpan, stok buku bertambah");
            keranjang.clear();
            refreshKeranjang();
            refreshHeader();
            loadRiwayat();
        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (Exception ignore) { }
            err(this, "Gagal menyimpan pengadaan", e);
        } finally {
            try { if (conn != null) conn.setAutoCommit(oldAuto); } catch (Exception ignore) { }
        }
    }

    // =====================================================================
    //  Data dari database
    // =====================================================================

    /** SELECT kode_penerbit, nama FROM penerbit */
    private void loadPenerbit() {
        loading = true;
        try {
            cmbPenerbit.removeAllItems();
            Connection conn = koneksi.getConnection();
            String sql = "SELECT kode_penerbit, nama FROM penerbit ORDER BY kode_penerbit";
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) cmbPenerbit.addItem(new Item(rs.getString(1), rs.getString(2), false));
            }
        } catch (Exception e) {
            err(this, "Gagal load penerbit", e);
        } finally {
            loading = false;
        }
    }

    /** SELECT kode, judul FROM buku WHERE kode_penerbit = <penerbit terpilih> */
    private void loadBuku() {
        cmbBuku.removeAllItems();
        Item pen = (Item) cmbPenerbit.getSelectedItem();
        if (pen == null) return;
        String sql = "SELECT kode, judul FROM buku WHERE kode_penerbit = ? ORDER BY judul";
        try {
            Connection conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, pen.kode);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) cmbBuku.addItem(new Item(rs.getString(1), rs.getString(2), true));
                }
            }
        } catch (Exception e) {
            err(this, "Gagal load buku", e);
        }
    }

    /** Riwayat: ringkasan per pengadaan (jumlah eksemplar & total nilai) */
    private void loadRiwayat() {
        String sql = "SELECT g.no_po, g.tgl_masuk, p.nama, "
                + "SUM(d.jumlah) AS eks, SUM(d.jumlah * d.harga_satuan) AS total "
                + "FROM pengadaan g "
                + "JOIN penerbit p ON p.kode_penerbit = g.kode_penerbit "
                + "JOIN detail_pengadaan d ON d.id_pengadaan = g.id_pengadaan "
                + "GROUP BY g.id_pengadaan, g.no_po, g.tgl_masuk, p.nama "
                + "ORDER BY g.tgl_masuk DESC, g.id_pengadaan DESC "
                + "LIMIT " + MAX_RIWAYAT;
        try {
            Connection conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                mdlRiwayat.setRowCount(0);
                DateTimeFormatter df = DateTimeFormatter.ofPattern("dd-MM-yyyy");
                while (rs.next()) {
                    mdlRiwayat.addRow(new Object[]{
                        rs.getString(1),
                        rs.getDate(2).toLocalDate().format(df),
                        rs.getString(3),
                        rs.getInt(4),
                        rp(rs.getDouble(5))
                    });
                }
            }
        } catch (Exception e) {
            err(this, "Gagal load riwayat pengadaan", e);
        }
    }

    /** Item combo: kode + nama. */
    private static class Item {
        final String kode, judul, label;

        Item(String kode, String judul, boolean tampilKode) {
            this.kode = kode;
            this.judul = judul;
            this.label = tampilKode ? kode + " – " + judul : judul;
        }

        @Override public String toString() { return label; }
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
        jPanel2 = new javax.swing.JPanel();
        nav23 = new javax.swing.JLabel();
        nav27 = new javax.swing.JLabel();
        nav28 = new javax.swing.JLabel();
        nav29 = new javax.swing.JLabel();
        cetakTransaksi = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        total = new javax.swing.JLabel();
        kembalian = new javax.swing.JLabel();
        bayar = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();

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
        nav9.setText("Form Penjualan");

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
        nav13.setText("Penjualan");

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
                .addContainerGap(510, Short.MAX_VALUE))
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
        nav15.setText("No. Nota");

        jTextField1.addActionListener(this::jTextField1ActionPerformed);

        jTextField2.addActionListener(this::jTextField2ActionPerformed);

        nav16.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav16.setText("Tanggal");

        nav17.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav17.setText("Pembeli (ketik bebas / pilih)");

        jTextField3.addActionListener(this::jTextField3ActionPerformed);

        nav18.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav18.setText("Cari kode / nama barang");

        jTextField4.addActionListener(this::jTextField4ActionPerformed);

        jTextField5.addActionListener(this::jTextField5ActionPerformed);

        nav19.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav19.setText("Nama barang ");

        nav20.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav20.setText("Harga Jual");

        jTextField6.addActionListener(this::jTextField6ActionPerformed);

        jTextField7.addActionListener(this::jTextField7ActionPerformed);

        nav21.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav21.setText("Qty");

        nav22.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav22.setText("Diskon (Rp) ");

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

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jButton1)
                .addGap(35, 35, 35)
                .addComponent(jButton2)
                .addGap(21, 21, 21))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(nav14)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(nav17))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(nav19)))
                    .addComponent(jTextField4)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(nav20)
                                    .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(nav21)
                                    .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(53, 53, 53)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(nav22)
                                    .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(nav15))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 39, Short.MAX_VALUE)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(nav16))))
                        .addContainerGap())))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(nav18)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(nav14)
                .addGap(61, 61, 61)
                .addComponent(nav18)
                .addGap(0, 0, 0)
                .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(nav15)
                        .addGap(0, 0, 0)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(12, 12, 12)
                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(nav16))
                .addGap(21, 21, 21)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGap(12, 12, 12)
                            .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(nav19))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(nav17)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(26, 26, 26)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(nav20)
                        .addGap(0, 0, 0)
                        .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                        .addComponent(nav21)
                        .addGap(0, 0, 0)
                        .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(nav22)
                        .addGap(0, 0, 0)
                        .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 52, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2))
                .addGap(57, 57, 57))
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

        total.setFont(new java.awt.Font("Baskerville Old Face", 0, 14)); // NOI18N
        total.setText("Rp -");

        kembalian.setFont(new java.awt.Font("Baskerville Old Face", 0, 14)); // NOI18N
        kembalian.setText("Rp -");

        bayar.setFont(new java.awt.Font("Baskerville Old Face", 0, 14)); // NOI18N
        bayar.setText("Rp -");

        jTable3.setModel(new javax.swing.table.DefaultTableModel(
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
        jScrollPane3.setViewportView(jTable3);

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
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 325, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(nav28)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(bayar, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jButton4, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(nav27, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(total, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 157, Short.MAX_VALUE))
                                .addGap(40, 40, 40)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(cetakTransaksi, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(nav29)
                                    .addComponent(kembalian, javax.swing.GroupLayout.PREFERRED_SIZE, 92, javax.swing.GroupLayout.PREFERRED_SIZE))))))
                .addContainerGap(12, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(nav23)
                .addGap(34, 34, 34)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(nav28)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(bayar)
                        .addGap(18, 18, 18)
                        .addComponent(nav27)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(total))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(nav29)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(kembalian)))
                .addGap(53, 53, 53)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cetakTransaksi)
                    .addComponent(jButton4))
                .addGap(52, 52, 52))
        );

        javax.swing.GroupLayout mainContainLayout = new javax.swing.GroupLayout(mainContain);
        mainContain.setLayout(mainContainLayout);
        mainContainLayout.setHorizontalGroup(
            mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainContainLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 351, Short.MAX_VALUE)
                .addGap(18, 18, 18)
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


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel bayar;
    private javax.swing.JButton cetakTransaksi;
    private javax.swing.JPanel divNavbar;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable jTable3;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField6;
    private javax.swing.JTextField jTextField7;
    private javax.swing.JTextField jTextField8;
    private javax.swing.JLabel kembalian;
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
    private javax.swing.JLabel nav27;
    private javax.swing.JLabel nav28;
    private javax.swing.JLabel nav29;
    private javax.swing.JLabel nav9;
    private javax.swing.JPanel navbar;
    private javax.swing.JLabel total;
    // End of variables declaration//GEN-END:variables
}
