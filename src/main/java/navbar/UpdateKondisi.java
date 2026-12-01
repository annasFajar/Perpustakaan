/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package navbar;

import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import koneksi.koneksi;
/**
 *
 * @author ACER
 */
public class UpdateKondisi extends javax.swing.JPanel {
    // ===== Warna (dari CSS HTML) =====
    private static final Color NAVBAR    = new Color(11, 11, 101);
    private static final Color BG        = new Color(0xeef0f4);
    private static final Color BORDER    = new Color(0xdee2e6);
    private static final Color CARD_HEAD = new Color(0xf8f9fa);
    private static final Color TH_BG     = new Color(0xf1f3f5);
    private static final Color TEXT_MUTE = new Color(0x495057);
    private static final Color INPUT_BRD = new Color(0xadb5bd);
    private static final Color RO_BG     = new Color(0xe9ecef);
    private static final Color GREEN     = new Color(0x2e7d32);
    private static final Color GRAY      = new Color(0x546e7a);

    private static final String[] KONDISI = {"Baik", "Rusak ringan", "Rusak berat", "Hilang"};
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    // ===== Komponen =====
    private JComboBox<String> cbBuku, cbKondisiBaru;
    private JTextField txtKondisiSekarang, txtTanggal, txtRak;
    private JTextArea txtKeterangan;
    private JTable tblRiwayat;
    private DefaultTableModel model;

    private final List<String> kodeBuku = new ArrayList<>();
    private boolean loading = false; // cegah event combo saat diisi ulang

    public UpdateKondisi() {
        initUI();
        loadBuku();
        loadRiwayat();
    }

    // =====================================================================
    //  UI
    // =====================================================================
    private void initUI() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(780, 540));
        add(buildNavbar(), BorderLayout.NORTH);

        // Dua kolom (g2 di HTML), rata atas
        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(15, 15, 15, 15));

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;
        gc.weightx = 0.5;
        gc.weighty = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.NORTH;

        gc.gridx = 0;
        gc.insets = new Insets(0, 0, 0, 7);
        content.add(buildFormCard(), gc);

        gc.gridx = 1;
        gc.insets = new Insets(0, 7, 0, 0);
        content.add(buildRiwayatCard(), gc);

        // pengisi agar kartu menempel di atas
        gc.gridx = 0;
        gc.gridy = 1;
        gc.gridwidth = 2;
        gc.weighty = 1;
        gc.fill = GridBagConstraints.BOTH;
        gc.insets = new Insets(0, 0, 0, 0);
        JPanel filler = new JPanel();
        filler.setOpaque(false);
        content.add(filler, gc);

        JScrollPane scroll = new JScrollPane(content,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.getViewport().setBackground(BG);
        add(scroll, BorderLayout.CENTER);
    }

    private JPanel buildNavbar() {
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        nav.setBackground(NAVBAR);
        nav.setPreferredSize(new Dimension(780, 50));
        nav.add(navLabel("Update Kondisi", 18, true));
        nav.add(navLabel(">", 12, false));
        nav.add(navLabel("Transaksi", 12, false));
        nav.add(navLabel(">", 12, false));
        nav.add(navLabel("Kondisi Buku", 12, false));
        return nav;
    }

    private JLabel navLabel(String text, int size, boolean bold) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Baskerville Old Face", bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(Color.WHITE);
        return l;
    }

    // ---------- Card form (kiri) ----------
    private JPanel buildFormCard() {
        cbBuku = new JComboBox<>();
        cbBuku.setBackground(Color.WHITE);
        cbBuku.addActionListener(e -> {
            if (!loading) isiDataBuku();
        });

        txtKondisiSekarang = readOnlyField();
        txtTanggal = readOnlyField();
        txtTanggal.setText(LocalDate.now().format(FMT));

        cbKondisiBaru = new JComboBox<>(KONDISI);
        cbKondisiBaru.setBackground(Color.WHITE);
        txtRak = new JTextField();
        styleInput(txtRak);

        txtKeterangan = new JTextArea(2, 20);
        txtKeterangan.setLineWrap(true);
        txtKeterangan.setWrapStyleWord(true);
        txtKeterangan.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtKeterangan.setBorder(new EmptyBorder(4, 8, 4, 8));
        JScrollPane ketScroll = new JScrollPane(txtKeterangan);
        ketScroll.setBorder(new LineBorder(INPUT_BRD));
        ketScroll.setPreferredSize(new Dimension(100, 52));

        JButton btnReset = flatButton("Reset", GRAY);
        JButton btnSimpan = flatButton("Simpan update", GREEN);
        btnReset.addActionListener(e -> isiDataBuku());
        btnSimpan.addActionListener(e -> simpanUpdate());

        JPanel acts = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        acts.setOpaque(false);
        acts.setBorder(new MatteBorder(1, 0, 0, 0, new Color(0xe9ecef)));
        acts.add(btnReset);
        acts.add(btnSimpan);

        JPanel row1 = twoCols(field("Kondisi saat ini", txtKondisiSekarang),
                              field("Tanggal update", txtTanggal));
        JPanel row2 = twoCols(field("Kondisi baru", cbKondisiBaru),
                              field("Lokasi rak", txtRak));

        JPanel body = new JPanel();
        body.setOpaque(false);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        for (JComponent c : new JComponent[]{
                field("Pilih buku", cbBuku), row1, row2, field("Keterangan", ketScroll), acts}) {
            c.setAlignmentX(Component.LEFT_ALIGNMENT);
            body.add(c);
        }
        return card("Update kondisi buku", body);
    }

    // ---------- Card riwayat (kanan) ----------
    private JPanel buildRiwayatCard() {
        model = new DefaultTableModel(new Object[][]{},
                new String[]{"Kode", "Judul", "Kondisi", "Rak", "Tanggal", "Keterangan"}) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblRiwayat = new JTable(model);
        styleTable();

        JScrollPane sp = new JScrollPane(tblRiwayat);
        sp.setBorder(new LineBorder(BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        sp.setPreferredSize(new Dimension(340, 300));

        return card("Riwayat update kondisi", sp);
    }

    private void styleTable() {
        tblRiwayat.setRowHeight(28);
        tblRiwayat.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblRiwayat.setShowVerticalLines(false);
        tblRiwayat.setGridColor(new Color(0xf1f3f5));
        tblRiwayat.setFillsViewportHeight(true);
        tblRiwayat.setAutoResizeMode(JTable.AUTO_RESIZE_OFF); // scroll horizontal bila sempit

        JTableHeader th = tblRiwayat.getTableHeader();
        th.setReorderingAllowed(false);
        th.setPreferredSize(new Dimension(100, 30));
        th.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, false, false, r, c);
                l.setBackground(TH_BG);
                l.setForeground(TEXT_MUTE);
                l.setFont(new Font("Segoe UI", Font.BOLD, 11));
                l.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(0, 10, 0, 10)));
                l.setHorizontalAlignment(SwingConstants.LEFT);
                return l;
            }
        });

        int[] w = {60, 150, 95, 45, 80, 150};
        for (int i = 0; i < w.length; i++) {
            tblRiwayat.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        }

        DefaultTableCellRenderer base = new DefaultTableCellRenderer();
        base.setBorder(new EmptyBorder(0, 10, 0, 10));
        tblRiwayat.setDefaultRenderer(Object.class, base);
        tblRiwayat.getColumnModel().getColumn(2).setCellRenderer(new BadgeRenderer());
    }

    // ---------- Helper komponen ----------
    private JPanel card(String title, JComponent body) {
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(CARD_HEAD);
        head.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(10, 14, 10, 14)));
        head.add(lbl, BorderLayout.WEST);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(14, 14, 14, 14));
        wrap.add(body, BorderLayout.CENTER);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(BORDER));
        card.add(head, BorderLayout.NORTH);
        card.add(wrap, BorderLayout.CENTER);
        return card;
    }

    private JPanel field(String label, JComponent comp) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(TEXT_MUTE);
        if (!(comp instanceof JScrollPane)) comp.setPreferredSize(new Dimension(100, 30));

        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 10, 0));
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JPanel twoCols(JComponent a, JComponent b) {
        JPanel p = new JPanel(new GridLayout(1, 2, 10, 0));
        p.setOpaque(false);
        p.add(a);
        p.add(b);
        return p;
    }

    private JTextField readOnlyField() {
        JTextField t = new JTextField();
        t.setEditable(false);
        t.setBackground(RO_BG);
        t.setForeground(TEXT_MUTE);
        t.setFont(new Font("Segoe UI", Font.BOLD, 12));
        t.setBorder(new CompoundBorder(new LineBorder(INPUT_BRD), new EmptyBorder(4, 8, 4, 8)));
        return t;
    }

    private void styleInput(JTextField t) {
        t.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        t.setBorder(new CompoundBorder(new LineBorder(INPUT_BRD), new EmptyBorder(4, 8, 4, 8)));
    }

    private JButton flatButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    /** Badge warna untuk kolom Kondisi. */
    private static class BadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            String k = v == null ? "" : v.toString();
            Color bg, fg;
            switch (k) {
                case "Baik":         bg = new Color(0xd1fae5); fg = new Color(0x065f46); break;
                case "Rusak ringan": bg = new Color(0xfef3c7); fg = new Color(0x78350f); break;
                case "Rusak berat":
                case "Hilang":       bg = new Color(0xfee2e2); fg = new Color(0x7f1d1d); break;
                default:             bg = new Color(0xdbeafe); fg = new Color(0x1e3a8a);
            }
            final Color fbg = bg;
            JLabel pill = new JLabel(k, SwingConstants.CENTER) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(fbg);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                    g2.dispose();
                    super.paintComponent(g);
                }
            };
            pill.setOpaque(false);
            pill.setForeground(fg);
            pill.setFont(new Font("Segoe UI", Font.BOLD, 11));
            pill.setBorder(new EmptyBorder(1, 8, 1, 8));

            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
            cell.setBackground(Color.WHITE);
            cell.add(pill);
            return cell;
        }
    }

    // =====================================================================
    //  LOGIKA
    // =====================================================================

    /** Isi combo "Pilih buku" dari tabel buku. */
    public final void loadBuku() {
        try {
            Connection conn = koneksi.getConnection();
            loading = true;
            kodeBuku.clear();
            cbBuku.removeAllItems();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT kode, judul FROM buku ORDER BY kode")) {
                while (rs.next()) {
                    kodeBuku.add(rs.getString("kode"));
                    cbBuku.addItem(rs.getString("kode") + " – " + rs.getString("judul"));
                }
            }
            loading = false;
            if (cbBuku.getItemCount() > 0) {
                cbBuku.setSelectedIndex(0);
                isiDataBuku();
            }
        } catch (Exception e) {
            loading = false;
            JOptionPane.showMessageDialog(this, "Gagal load buku: " + e.getMessage());
        }
    }

    /** Isi kondisi saat ini, kondisi baru, dan rak sesuai buku terpilih (juga dipakai untuk Reset). */
    private void isiDataBuku() {
        int idx = cbBuku.getSelectedIndex();
        if (idx < 0) return;
        try {
            Connection conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("SELECT kondisi, rak FROM buku WHERE kode = ?")) {
                ps.setString(1, kodeBuku.get(idx));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        txtKondisiSekarang.setText(rs.getString("kondisi"));
                        cbKondisiBaru.setSelectedItem(rs.getString("kondisi"));
                        txtRak.setText(rs.getString("rak"));
                    }
                }
            }
            txtTanggal.setText(LocalDate.now().format(FMT));
            txtKeterangan.setText("");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal membaca data buku: " + e.getMessage());
        }
    }

    /** Muat riwayat (terbaru di atas). */
    public final void loadRiwayat() {
        try {
            Connection conn = koneksi.getConnection();
            model.setRowCount(0);
            String sql = "SELECT l.kode_buku, b.judul, l.kondisi, l.rak, l.tgl, l.keterangan "
                    + "FROM log_kondisi l JOIN buku b ON b.kode = l.kode_buku "
                    + "ORDER BY l.id_log DESC";
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("kode_buku"),
                        rs.getString("judul"),
                        rs.getString("kondisi"),
                        rs.getString("rak"),
                        rs.getDate("tgl").toLocalDate().format(FMT),
                        rs.getString("keterangan")
                    });
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load riwayat: " + e.getMessage());
        }
    }

    /**
     * Simpan update (logika sama dengan saveKond() di HTML):
     * - Kondisi "Hilang"  : kondisi buku tidak diubah, eksemplar berkurang 1 (minimal 0,
     *                         dan tidak di bawah jumlah yang sedang dipinjam)
     * - Kondisi lain      : kondisi buku diganti
     * - Rak kosong        : tetap memakai rak lama
     * - Selalu menambah baris riwayat; keterangan kosong -> "-"
     */
    private void simpanUpdate() {
        int idx = cbBuku.getSelectedIndex();
        if (idx < 0) {
            JOptionPane.showMessageDialog(this, "Pilih buku terlebih dahulu!");
            return;
        }
        String kode = kodeBuku.get(idx);
        String baru = (String) cbKondisiBaru.getSelectedItem();
        String ket = txtKeterangan.getText().trim();
        if (ket.isEmpty()) ket = "-";
        if (txtRak.getText().trim().length() > 10) {
            JOptionPane.showMessageDialog(this, "Lokasi rak maksimal 10 karakter.");
            return;
        }
        if (ket.length() > 200) {
            JOptionPane.showMessageDialog(this, "Keterangan maksimal 200 karakter.");
            return;
        }

        Connection conn = null;
        try {
            conn = koneksi.getConnection();
            conn.setAutoCommit(false);

            String rakFinal = txtRak.getText().trim();
            if (rakFinal.isEmpty()) {
                try (PreparedStatement ps = conn.prepareStatement("SELECT rak FROM buku WHERE kode = ?")) {
                    ps.setString(1, kode);
                    try (ResultSet rs = ps.executeQuery()) {
                        rakFinal = rs.next() ? rs.getString("rak") : "";
                    }
                }
            }

            // Buku hilang: eksemplar berkurang 1, tetapi tidak boleh di bawah jumlah yang sedang dipinjam
            if ("Hilang".equals(baru)) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT eksemplar, dipinjam FROM v_buku_stok WHERE kode = ?")) {
                    ps.setString(1, kode);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && rs.getInt("eksemplar") - 1 < rs.getInt("dipinjam")) {
                            conn.rollback();
                            JOptionPane.showMessageDialog(this,
                                    "Semua eksemplar sedang dipinjam. Selesaikan pengembalian dulu sebelum menandai hilang.");
                            return;
                        }
                    }
                }
            }

            String sql = "Hilang".equals(baru)
                    ? "UPDATE buku SET eksemplar = GREATEST(0, eksemplar - 1), rak = ? WHERE kode = ?"
                    : "UPDATE buku SET kondisi = ?, rak = ? WHERE kode = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if ("Hilang".equals(baru)) {
                    ps.setString(1, rakFinal);
                    ps.setString(2, kode);
                } else {
                    ps.setString(1, baru);
                    ps.setString(2, rakFinal);
                    ps.setString(3, kode);
                }
                ps.executeUpdate();
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO log_kondisi (kode_buku, kondisi, rak, tgl, keterangan) VALUES (?,?,?,?,?)")) {
                ps.setString(1, kode);
                ps.setString(2, baru);
                ps.setString(3, rakFinal);
                ps.setDate(4, java.sql.Date.valueOf(LocalDate.now()));
                ps.setString(5, ket);
                ps.executeUpdate();
            }

            conn.commit();
            JOptionPane.showMessageDialog(this, "Kondisi diperbarui");
            isiDataBuku();
            loadRiwayat();

        } catch (Exception e) {
            try { if (conn != null) conn.rollback(); } catch (Exception ignored) { }
            JOptionPane.showMessageDialog(this, "Gagal menyimpan, dibatalkan: " + e.getMessage());
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (Exception ignored) { }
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
