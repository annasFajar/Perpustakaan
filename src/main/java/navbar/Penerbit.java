/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package navbar;

/**
 *
 * @author ACER
 */
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import koneksi.koneksi;

public class Penerbit extends javax.swing.JPanel {
 /* ====== SESUAI SKEMA db_perpustakaan.sql ======
       penerbit(kode_penerbit, nama, kota, telp, email)
       buku(kode, ..., kode_penerbit, ...)  -> FK ke penerbit            */
    private static final String T_PENERBIT = "penerbit";
    private static final String C_KODE  = "kode_penerbit";
    private static final String C_NAMA  = "nama";
    private static final String C_KOTA  = "kota";
    private static final String C_TELP  = "telp";
    private static final String C_EMAIL = "email";
    private static final String T_BUKU  = "buku";
    private static final String C_BUKU_PENERBIT = "kode_penerbit";   // FK di tabel buku
    private static final String C_BUKU_KODE     = "kode";            // PK tabel buku
    private static final String PREFIX = "PNB-";
    /* ================================================================== */

    // palet warna (sama dengan CSS HTML)
    private static final Color NAVY   = new Color(0x1A237E);
    private static final Color INDIGO = new Color(0x3949AB);
    private static final Color BG     = new Color(0xEEF0F4);
    private static final Color BORDER = new Color(0xDEE2E6);
    private static final Color HEAD   = new Color(0xF8F9FA);
    private static final Color GREEN  = new Color(0x2E7D32);
    private static final Color GRAY   = new Color(0x546E7A);
    private static final Color INK    = new Color(0x212529);
    private static final Color MUTED  = new Color(0x495057);
    private static final Color FIELD_BORDER = new Color(0xADB5BD);
    private static final Font  F_BASE = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font  F_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font  F_LBL  = new Font("Segoe UI", Font.BOLD, 11);

    private JTextField txtKode, txtNama, txtKota, txtTelp, txtEmail, txtCari;
    private JLabel lblFormTitle, lblBadge, lblStatus;
    private JButton btnSimpan, btnReset;
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private Timer statusTimer;

    /** null = mode tambah, selain itu = kode penerbit yang sedang diubah */
    private String editKode = null;

    public Penerbit() {
        buildUI();
        loadPenerbit();
        resetForm();
    }

    /* =====================================================================
       UI
       ===================================================================== */
    private void buildUI() {
        setPreferredSize(new Dimension(780, 540));
        setLayout(new BorderLayout());

        add(buildNavbar(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(16, 16, 16, 16));
        content.add(buildFormCard(), BorderLayout.NORTH);
        content.add(buildListCard(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    /** Bar atas: judul + breadcrumb */
    private JPanel buildNavbar() {
        JPanel bar = new JPanel(new GridBagLayout());
        bar.setBackground(NAVY);
        bar.setPreferredSize(new Dimension(780, 50));

        JLabel title = new JLabel("Penerbit");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);

        JLabel crumb = new JLabel("›  Master Data  ›  Penerbit");
        crumb.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        crumb.setForeground(new Color(255, 255, 255, 170));

        JPanel box = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        box.setOpaque(false);
        box.add(title);
        box.add(crumb);

        GridBagConstraints gc = new GridBagConstraints();
        gc.anchor = GridBagConstraints.WEST;
        gc.weightx = 1;
        gc.insets = new Insets(0, 8, 0, 0);
        bar.add(box, gc);
        return bar;
    }

    /** Card form tambah / ubah */
    private JPanel buildFormCard() {
        txtKode  = createField();
        txtKode.setEditable(false);
        txtKode.setBackground(new Color(0xE9ECEF));
        txtKode.setForeground(MUTED);
        txtKode.setFont(F_BOLD);
        txtNama  = createField();
        txtKota  = createField();
        txtTelp  = createField();
        txtEmail = createField();

        JPanel grid = new JPanel(new GridLayout(2, 3, 10, 0));
        grid.setOpaque(false);
        grid.add(labeled("Kode penerbit (otomatis)", txtKode));
        grid.add(labeled("Nama penerbit", txtNama));
        grid.add(labeled("Kota", txtKota));
        grid.add(labeled("Telepon", txtTelp));
        grid.add(labeled("Email", txtEmail));
        grid.add(emptyCell());

        btnReset  = createButton("Reset", GRAY);
        btnSimpan = createButton("Simpan penerbit", GREEN);
        btnReset.addActionListener(e -> resetForm());
        btnSimpan.addActionListener(e -> simpan());

        lblStatus = new JLabel(" ");
        lblStatus.setFont(F_BOLD);

        JPanel acts = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acts.setOpaque(false);
        acts.add(lblStatus);
        acts.add(btnReset);
        acts.add(btnSimpan);

        JPanel actsWrap = new JPanel(new BorderLayout());
        actsWrap.setOpaque(false);
        actsWrap.setBorder(new CompoundBorder(
                new MatteBorder(1, 0, 0, 0, new Color(0xE9ECEF)),
                new EmptyBorder(8, 0, 0, 0)));
        actsWrap.add(acts, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(12, 14, 10, 14));
        body.add(grid, BorderLayout.CENTER);
        body.add(actsWrap, BorderLayout.SOUTH);

        lblFormTitle = new JLabel("Tambah penerbit baru");
        return card(lblFormTitle, null, body);
    }

    /** Card daftar penerbit */
    private JPanel buildListCard() {
        lblBadge = new JLabel("0 data", SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xDBEAFE));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lblBadge.setOpaque(false);
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblBadge.setForeground(new Color(0x1E3A8A));
        lblBadge.setBorder(new EmptyBorder(2, 10, 2, 10));

        // pencarian
        txtCari = createField();
        txtCari.putClientProperty("JTextField.placeholderText", "Cari kode / nama / kota / telepon / email...");
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { filter(); }
            public void removeUpdate(DocumentEvent e)  { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });

        JPanel searchWrap = new JPanel(new BorderLayout());
        searchWrap.setBackground(Color.WHITE);
        searchWrap.setBorder(new EmptyBorder(10, 14, 8, 14));
        searchWrap.add(txtCari, BorderLayout.CENTER);

        // tabel
        model = new DefaultTableModel(new Object[]{
            "Kode", "Nama penerbit", "Kota", "Telepon", "Email", "Judul buku", "Aksi"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                return c == 5 ? Integer.class : String.class;
            }
        };
        table = new JTable(model);
        styleTable();

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Color.WHITE);
        body.add(searchWrap, BorderLayout.NORTH);
        body.add(sp, BorderLayout.CENTER);

        return card(new JLabel("Daftar penerbit"), lblBadge, body);
    }

    private void styleTable() {
        table.setFont(F_BASE);
        table.setForeground(INK);
        table.setRowHeight(28);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(0xF1F3F5));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(0xE8EAF6));
        table.setSelectionForeground(INK);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);

        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);

        // header
        DefaultTableCellRenderer head = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, false, false, r, c);
                setBackground(new Color(0xF1F3F5));
                setForeground(MUTED);
                setFont(F_LBL);
                setBorder(new CompoundBorder(
                        new MatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(0, 10, 0, 10)));
                setHorizontalAlignment(c >= 5 ? SwingConstants.CENTER : SwingConstants.LEFT);
                return this;
            }
        };
        table.getTableHeader().setDefaultRenderer(head);
        table.getTableHeader().setPreferredSize(new Dimension(0, 30));

        // sel biasa
        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int r, int c) {
                super.getTableCellRendererComponent(t, v, sel, false, r, c);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(c == 5 ? SwingConstants.CENTER : SwingConstants.LEFT);
                setFont(c == 0 ? F_BOLD : F_BASE);
                return this;
            }
        };
        for (int i = 0; i < 6; i++) table.getColumnModel().getColumn(i).setCellRenderer(cell);

        // kolom Aksi -> tombol Edit
        table.getColumnModel().getColumn(6).setCellRenderer((t, v, sel, foc, r, c) -> {
            JPanel p = new JPanel(new GridBagLayout());
            p.setOpaque(true);
            p.setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            JButton b = createButton("Edit", NAVY);
            b.setFont(new Font("Segoe UI", Font.BOLD, 11));
            b.setMargin(new Insets(2, 10, 2, 10));
            p.add(b);
            return p;
        });

        int[] w = {70, 170, 90, 105, 170, 75, 70};
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        table.getColumnModel().getColumn(6).setMaxWidth(80);

        // klik tombol Edit
        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int vr = table.rowAtPoint(e.getPoint());
                int vc = table.columnAtPoint(e.getPoint());
                if (vr < 0 || vc != 6) return;
                int mr = table.convertRowIndexToModel(vr);
                startEdit(String.valueOf(model.getValueAt(mr, 0)));
            }
        });
        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                table.setCursor(table.columnAtPoint(e.getPoint()) == 6
                        ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });
    }

    /* ---------- helper komponen ---------- */

    private JTextField createField() {
        JTextField t = new JTextField();
        t.setFont(F_BASE);
        t.setForeground(INK);
        t.setPreferredSize(new Dimension(100, 30));
        t.setBorder(fieldBorder(FIELD_BORDER));
        t.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { if (t.isEditable()) t.setBorder(fieldBorder(INDIGO)); }
            @Override public void focusLost(FocusEvent e)   { t.setBorder(fieldBorder(FIELD_BORDER)); }
        });
        return t;
    }

    private Border fieldBorder(Color c) {
        return new CompoundBorder(new LineBorder(c, 1, true), new EmptyBorder(3, 8, 3, 8));
    }

    private JPanel labeled(String text, JComponent comp) {
        JLabel l = new JLabel(text);
        l.setFont(F_LBL);
        l.setForeground(MUTED);
        l.setBorder(new EmptyBorder(0, 0, 3, 0));
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 10, 0));
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    private JPanel emptyCell() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        return p;
    }

    private JButton createButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(F_BOLD);
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(6, 14, 6, 14));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(bg.brighter()); }
            @Override public void mouseExited(MouseEvent e)  { b.setBackground(bg); }
        });
        return b;
    }

    /** Card putih bergaris tepi dengan header abu-abu (class .card/.ch di HTML) */
    private JPanel card(JLabel title, JComponent headerRight, JComponent body) {
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(INK);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(HEAD);
        header.setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(8, 14, 8, 14)));
        header.add(title, BorderLayout.WEST);
        if (headerRight != null) header.add(headerRight, BorderLayout.EAST);

        JPanel c = new JPanel(new BorderLayout());
        c.setBackground(Color.WHITE);
        c.setBorder(new LineBorder(BORDER, 1, true));
        c.add(header, BorderLayout.NORTH);
        c.add(body, BorderLayout.CENTER);
        return c;
    }

    /* =====================================================================
       LOGIKA
       ===================================================================== */

    private void filter() {
        String q = txtCari.getText().trim();
        if (q.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(q), 0, 1, 2, 3, 4));
        }
    }

    /** Muat daftar penerbit + jumlah judul buku per penerbit */
    public void loadPenerbit() {
        String sql = "SELECT p." + C_KODE + ", p." + C_NAMA + ", p." + C_KOTA + ", p." + C_TELP
                + ", p." + C_EMAIL + ", COUNT(b." + C_BUKU_KODE + ") AS jml "
                + "FROM " + T_PENERBIT + " p "
                + "LEFT JOIN " + T_BUKU + " b ON b." + C_BUKU_PENERBIT + " = p." + C_KODE + " "
                + "GROUP BY p." + C_KODE + ", p." + C_NAMA + ", p." + C_KOTA + ", p." + C_TELP + ", p." + C_EMAIL + " "
                + "ORDER BY p." + C_KODE + " ASC";
        try {
            Connection conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                model.setRowCount(0);
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString(1), rs.getString(2), rs.getString(3),
                        nz(rs.getString(4)), nz(rs.getString(5)), rs.getInt("jml"), "Edit"});
                }
            }
            lblBadge.setText(model.getRowCount() + " data");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load penerbit: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Kode berikutnya: PNB-001, PNB-002, ... */
    private String nextKode() {
        String sql = "SELECT MAX(CAST(SUBSTRING(" + C_KODE + ", " + (PREFIX.length() + 1)
                + ") AS UNSIGNED)) FROM " + T_PENERBIT;
        try {
            Connection conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                int max = rs.next() ? rs.getInt(1) : 0;   // NULL -> 0
                return String.format("%s%03d", PREFIX, max + 1);
            }
        } catch (Exception e) {
            return PREFIX + "001";
        }
    }

    /** Kembali ke mode "Tambah penerbit baru" */
    private void resetForm() {
        editKode = null;
        lblFormTitle.setText("Tambah penerbit baru");
        btnSimpan.setText("Simpan penerbit");
        txtKode.setText(nextKode());
        txtNama.setText("");
        txtKota.setText("");
        txtTelp.setText("");
        txtEmail.setText("");
        table.clearSelection();
    }

    /** Isi form dari data yang dipilih (tombol Edit) */
    private void startEdit(String kode) {
        String sql = "SELECT " + C_KODE + ", " + C_NAMA + ", " + C_KOTA + ", " + C_TELP + ", " + C_EMAIL
                + " FROM " + T_PENERBIT + " WHERE " + C_KODE + " = ?";
        try {
            Connection conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, kode);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return;
                    editKode = kode;
                    lblFormTitle.setText("Ubah penerbit: " + kode);
                    btnSimpan.setText("Simpan perubahan");
                    txtKode.setText(rs.getString(1));
                    txtNama.setText(nz(rs.getString(2)));
                    txtKota.setText(nz(rs.getString(3)));
                    txtTelp.setText(nz(rs.getString(4)));
                    txtEmail.setText(nz(rs.getString(5)));
                    txtNama.requestFocusInWindow();
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal membuka data: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void simpan() {
        String nama  = txtNama.getText().trim();
        String kota  = txtKota.getText().trim();
        String telp  = txtTelp.getText().trim();
        String email = txtEmail.getText().trim();

        // validasi (sesuai batas kolom & NOT NULL di database)
        if (nama.isEmpty()) { showStatus("Lengkapi: Nama penerbit", false); txtNama.requestFocus(); return; }
        if (kota.isEmpty()) { showStatus("Lengkapi: Kota", false); txtKota.requestFocus(); return; }
        if (nama.length() > 80)  { showStatus("Nama maksimal 80 karakter", false); txtNama.requestFocus(); return; }
        if (kota.length() > 50)  { showStatus("Kota maksimal 50 karakter", false); txtKota.requestFocus(); return; }
        if (telp.length() > 20)  { showStatus("Telepon maksimal 20 karakter", false); txtTelp.requestFocus(); return; }
        if (email.length() > 80) { showStatus("Email maksimal 80 karakter", false); txtEmail.requestFocus(); return; }
        if (!email.isEmpty() && !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            showStatus("Format email tidak valid", false); txtEmail.requestFocus(); return;
        }

        try {
            Connection conn = koneksi.getConnection();
            if (editKode == null) {
                String kode = nextKode();   // hitung ulang agar tidak bentrok
                String sql = "INSERT INTO " + T_PENERBIT + " (" + C_KODE + ", " + C_NAMA + ", " + C_KOTA
                        + ", " + C_TELP + ", " + C_EMAIL + ") VALUES (?,?,?,?,?)";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, kode);
                    ps.setString(2, nama);
                    ps.setString(3, kota);
                    ps.setString(4, nullIfEmpty(telp));
                    ps.setString(5, nullIfEmpty(email));
                    ps.executeUpdate();
                }
            } else {
                String sql = "UPDATE " + T_PENERBIT + " SET " + C_NAMA + "=?, " + C_KOTA + "=?, "
                        + C_TELP + "=?, " + C_EMAIL + "=? WHERE " + C_KODE + "=?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, nama);
                    ps.setString(2, kota);
                    ps.setString(3, nullIfEmpty(telp));
                    ps.setString(4, nullIfEmpty(email));
                    ps.setString(5, editKode);
                    ps.executeUpdate();
                }
            }
            loadPenerbit();
            resetForm();
            showStatus("Data tersimpan", true);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /** Pesan singkat di samping tombol (pengganti toast di HTML) */
    private void showStatus(String msg, boolean ok) {
        lblStatus.setForeground(ok ? GREEN : new Color(0xC62828));
        lblStatus.setText(msg);
        if (statusTimer != null) statusTimer.stop();
        statusTimer = new Timer(2400, e -> lblStatus.setText(" "));
        statusTimer.setRepeats(false);
        statusTimer.start();
    }

    private static String nz(String s) { return s == null ? "" : s; }

    private static String nullIfEmpty(String s) { return (s == null || s.isEmpty()) ? null : s; }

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
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        cariSupplier = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        nav14 = new javax.swing.JLabel();

        setMaximumSize(new java.awt.Dimension(780, 540));
        setMinimumSize(new java.awt.Dimension(780, 540));
        setPreferredSize(new java.awt.Dimension(780, 540));
        setLayout(new java.awt.BorderLayout());

        navbar.setBackground(new java.awt.Color(11, 11, 101));
        navbar.setMaximumSize(new java.awt.Dimension(780, 50));
        navbar.setMinimumSize(new java.awt.Dimension(780, 50));
        navbar.setPreferredSize(new java.awt.Dimension(780, 50));

        divNavbar.setOpaque(false);

        nav9.setFont(new java.awt.Font("Baskerville Old Face", 1, 18)); // NOI18N
        nav9.setForeground(new java.awt.Color(255, 255, 255));
        nav9.setText("Supplier");

        nav10.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav10.setForeground(new java.awt.Color(255, 255, 255));
        nav10.setText(">");

        nav11.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav11.setForeground(new java.awt.Color(255, 255, 255));
        nav11.setText("Master Data");

        nav12.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav12.setForeground(new java.awt.Color(255, 255, 255));
        nav12.setText(">");

        nav13.setFont(new java.awt.Font("Baskerville Old Face", 0, 12)); // NOI18N
        nav13.setForeground(new java.awt.Color(255, 255, 255));
        nav13.setText("Supplier");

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
                .addContainerGap(561, Short.MAX_VALUE))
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

        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Kode", "Nama Supplier", "Telepon", "Pic"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jTable3.setMaximumSize(new java.awt.Dimension(375, 60));
        jTable3.setMinimumSize(new java.awt.Dimension(375, 60));
        jTable3.setPreferredSize(new java.awt.Dimension(375, 400));
        jScrollPane3.setViewportView(jTable3);

        cariSupplier.setText("Cari nama / Kode supplier...");
        cariSupplier.setHighlighter(null);
        cariSupplier.setMaximumSize(new java.awt.Dimension(92, 22));
        cariSupplier.setMinimumSize(new java.awt.Dimension(92, 22));
        cariSupplier.addActionListener(this::cariSupplierActionPerformed);

        jButton1.setText("Tambah Supplier");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        nav14.setFont(new java.awt.Font("Baskerville Old Face", 1, 14)); // NOI18N
        nav14.setText("Daftar Supplier");

        javax.swing.GroupLayout mainContainLayout = new javax.swing.GroupLayout(mainContain);
        mainContain.setLayout(mainContainLayout);
        mainContainLayout.setHorizontalGroup(
            mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainContainLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(nav14)
                    .addGroup(mainContainLayout.createSequentialGroup()
                        .addComponent(cariSupplier, javax.swing.GroupLayout.PREFERRED_SIZE, 560, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 151, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane3))
                .addContainerGap(15, Short.MAX_VALUE))
        );
        mainContainLayout.setVerticalGroup(
            mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, mainContainLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cariSupplier, javax.swing.GroupLayout.DEFAULT_SIZE, 32, Short.MAX_VALUE)
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, 32, Short.MAX_VALUE))
                .addGap(32, 32, 32)
                .addComponent(nav14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 352, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layoutLayout = new javax.swing.GroupLayout(layout);
        layout.setLayout(layoutLayout);
        layoutLayout.setHorizontalGroup(
            layoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layoutLayout.createSequentialGroup()
                .addContainerGap(15, Short.MAX_VALUE)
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

    private void cariSupplierActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cariSupplierActionPerformed
       
    }//GEN-LAST:event_cariSupplierActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed

    }//GEN-LAST:event_jButton1ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField cariSupplier;
    private javax.swing.JPanel divNavbar;
    private javax.swing.JButton jButton1;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable jTable3;
    private javax.swing.JPanel layout;
    private javax.swing.JPanel mainContain;
    private javax.swing.JLabel nav10;
    private javax.swing.JLabel nav11;
    private javax.swing.JLabel nav12;
    private javax.swing.JLabel nav13;
    private javax.swing.JLabel nav14;
    private javax.swing.JLabel nav9;
    private javax.swing.JPanel navbar;
    // End of variables declaration//GEN-END:variables
}
