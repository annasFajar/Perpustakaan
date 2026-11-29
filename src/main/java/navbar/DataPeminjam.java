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
import java.sql.*;
import java.time.LocalDate;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.*;
import koneksi.koneksi;

public class DataPeminjam extends javax.swing.JPanel {
    Connection conn;
    /**
     * Creates new form 
     */
    // ====== SQL (ubah di sini bila nama tabel/kolom berbeda) ======
    private static final String SQL_LIST_AKTIF =
        "SELECT p.ID_Peminjam, p.NIS_NIP, p.Nama_Peminjam, p.Jenis, p.Kelas_Jabatan, p.Telepon, " +
        "(SELECT COUNT(*) FROM peminjaman m JOIN detail_peminjaman d ON d.No_Pinjam = m.No_Pinjam " +
        "  WHERE m.ID_Peminjam = p.ID_Peminjam AND m.Status = 'Dipinjam') AS aktif " +
        "FROM peminjam p ORDER BY p.ID_Peminjam ASC";
    private static final String SQL_LIST =
        "SELECT ID_Peminjam, NIS_NIP, Nama_Peminjam, Jenis, Kelas_Jabatan, Telepon, 0 AS aktif " +
        "FROM peminjam ORDER BY ID_Peminjam ASC";
    private static final String SQL_GET =
        "SELECT * FROM peminjam WHERE ID_Peminjam = ?";
    private static final String SQL_LAST_ID =
        "SELECT ID_Peminjam FROM peminjam ORDER BY LENGTH(ID_Peminjam) DESC, ID_Peminjam DESC LIMIT 1";
    private static final String SQL_INSERT =
        "INSERT INTO peminjam (ID_Peminjam, NIS_NIP, Nama_Peminjam, Jenis, Kelas_Jabatan, Telepon, Tgl_Daftar) " +
        "VALUES (?,?,?,?,?,?,?)";
    private static final String SQL_UPDATE =
        "UPDATE peminjam SET NIS_NIP=?, Nama_Peminjam=?, Jenis=?, Kelas_Jabatan=?, Telepon=? WHERE ID_Peminjam=?";
    private static final String PREFIX = "PMJ-";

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
    private static final Color GRAY     = new Color(0x546E7A);
    private static final Font  F        = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font  FB       = new Font("Segoe UI", Font.BOLD, 12);

    private static final int COL_AKSI = 7;

    
    private String editId = null;

    private JTextField txtId, txtNis, txtNama, txtKelas, txtTelp, txtTgl, txtCari;
    private JComboBox<String> cmbJenis;
    private JLabel lblFormTitle, lblCount;
    private RoundButton btnSimpan;
    private JTable table;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;
    private JScrollPane scrollMain;

    public DataPeminjam() {
        setPreferredSize(new Dimension(780, 540));
        setMinimumSize(new Dimension(780, 540));
        setLayout(new BorderLayout());
        add(buildNavbar(), BorderLayout.PAGE_START);
        add(buildContent(), BorderLayout.CENTER);
        resetForm();
        loadPeminjam();
    }

    // =========================================================
    //  NAVBAR
    // =========================================================
    private JPanel buildNavbar() {
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        nav.setBackground(NAVY);
        nav.setPreferredSize(new Dimension(780, 50));

        JLabel title = new JLabel("Data Peminjam");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(Color.WHITE);
        title.setBorder(new EmptyBorder(11, 0, 0, 0));
        nav.add(title);

        for (String s : new String[]{">", "Master Data", ">", "Peminjam"}) {
            JLabel l = new JLabel(s);
            l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            l.setForeground(new Color(255, 255, 255, 180));
            l.setBorder(new EmptyBorder(16, 0, 0, 0));
            nav.add(l);
        }
        return nav;
    }

    // =========================================================
    //  KONTEN (scrollable)
    // =========================================================
    private JComponent buildContent() {
        JPanel stack = new JPanel();
        stack.setLayout(new BoxLayout(stack, BoxLayout.Y_AXIS));
        stack.setBackground(BG);
        stack.setBorder(new EmptyBorder(16, 16, 16, 16));

        JComponent formCard = buildFormCard();
        JComponent listCard = buildListCard();
        formCard.setAlignmentX(LEFT_ALIGNMENT);
        listCard.setAlignmentX(LEFT_ALIGNMENT);
        stack.add(formCard);
        stack.add(Box.createVerticalStrut(14));
        stack.add(listCard);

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

    // ---------- Kartu form ----------
    private JComponent buildFormCard() {
        txtId    = input(true);
        txtNis   = input(false);
        txtNama  = input(false);
        txtKelas = input(false);
        txtTelp  = input(false);
        txtTgl   = input(true);
        cmbJenis = new JComboBox<>(new String[]{"Siswa", "Guru", "Staf"});
        cmbJenis.setFont(F);
        cmbJenis.setBackground(Color.WHITE);

        JPanel grid = new JPanel(new GridLayout(3, 3, 10, 6));
        grid.setOpaque(false);
        grid.add(field("ID peminjam (otomatis)", txtId));
        grid.add(field("NIS / NIP", txtNis));
        grid.add(field("Nama lengkap", txtNama));
        grid.add(field("Jenis", cmbJenis));
        grid.add(field("Kelas / Jabatan", txtKelas));
        grid.add(field("Telepon", txtTelp));
        grid.add(field("Tanggal daftar (otomatis)", txtTgl));

        RoundButton btnReset = new RoundButton("Reset", GRAY);
        btnReset.addActionListener(e -> resetForm());
        btnSimpan = new RoundButton("Simpan peminjam", OK);
        btnSimpan.addActionListener(e -> simpan());

        JPanel acts = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        acts.setOpaque(false);
        acts.setBorder(new MatteBorder(1, 0, 0, 0, new Color(0xE9ECEF)));
        acts.add(btnReset);
        acts.add(btnSimpan);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(14, 14, 0, 14));
        body.add(grid, BorderLayout.CENTER);
        body.add(acts, BorderLayout.SOUTH);

        lblFormTitle = new JLabel("Tambah peminjam baru");
        return card(lblFormTitle, null, body);
    }

    // ---------- Kartu daftar ----------
    private JComponent buildListCard() {
        lblCount = new JLabel("0 data");
        JPanel badge = pillPanel(lblCount, new Color(0xDBEAFE), new Color(0x1E3A8A));

        txtCari = new JTextField();
        txtCari.setFont(F);
        txtCari.putClientProperty("JTextField.placeholderText", "Cari...");
        txtCari.setBorder(new CompoundBorder(new LineBorder(INPUT_BD, 1, true), new EmptyBorder(3, 8, 3, 8)));
        txtCari.setPreferredSize(new Dimension(0, 30));
        txtCari.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { filter(); }
            public void removeUpdate(DocumentEvent e)  { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });

        model = new DefaultTableModel(new Object[]{
            "ID", "NIS/NIP", "Nama", "Jenis", "Kelas/Jab.", "Telepon", "Sedang pinjam", "Aksi"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);
        sorter = new TableRowSorter<>(model);
        table.setRowSorter(sorter);
        styleTable();

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(new MatteBorder(1, 0, 0, 0, BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        sp.setPreferredSize(new Dimension(0, 235));

        JPanel searchWrap = new JPanel(new BorderLayout());
        searchWrap.setBackground(Color.WHITE);
        searchWrap.setBorder(new EmptyBorder(10, 14, 10, 14));
        searchWrap.add(txtCari, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Color.WHITE);
        body.add(searchWrap, BorderLayout.NORTH);
        body.add(sp, BorderLayout.CENTER);

        return card(new JLabel("Daftar peminjam"), badge, body);
    }

    private void styleTable() {
        table.setFont(F);
        table.setForeground(TEXT);
        table.setRowHeight(30);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(TH_BG);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(0xE8EAF6));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader th = table.getTableHeader();
        th.setReorderingAllowed(false);
        th.setPreferredSize(new Dimension(0, 30));
        th.setDefaultRenderer((t, v, sel, foc, r, c) -> {
            JLabel l = new JLabel(String.valueOf(v));
            l.setOpaque(true);
            l.setBackground(TH_BG);
            l.setForeground(MUTED);
            l.setFont(new Font("Segoe UI", Font.BOLD, 11));
            l.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(0, 10, 0, 10)));
            return l;
        });

        // padding sel default
        DefaultTableCellRenderer text = new DefaultTableCellRenderer();
        text.setBorder(new EmptyBorder(0, 10, 0, 10));
        table.setDefaultRenderer(Object.class, text);

        int[] w = {70, 90, 170, 70, 90, 100, 90, 60};
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);

        TableCellRenderer pills = new PillRenderer();
        table.getColumnModel().getColumn(3).setCellRenderer(pills);
        table.getColumnModel().getColumn(COL_AKSI).setCellRenderer(pills);
        table.getColumnModel().getColumn(COL_AKSI).setMaxWidth(70);
        table.getColumnModel().getColumn(COL_AKSI).setMinWidth(70);

        table.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint()), c = table.columnAtPoint(e.getPoint());
                if (r < 0 || c != COL_AKSI) return;
                String id = String.valueOf(model.getValueAt(table.convertRowIndexToModel(r), 0));
                editPeminjam(id);
            }
        });
        table.addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int r = table.rowAtPoint(e.getPoint()), c = table.columnAtPoint(e.getPoint());
                table.setCursor(Cursor.getPredefinedCursor(r >= 0 && c == COL_AKSI ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }
        });
    }

    // =========================================================
    //  LOGIKA DATA
    // =========================================================
    public void loadPeminjam() {
        try {
            conn = koneksi.getConnection();
            model.setRowCount(0);
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(SQL_LIST_AKTIF)) {
                fillTable(rs);
            } catch (SQLException ex) {          // tabel peminjaman belum ada -> tampilkan 0
                model.setRowCount(0);
                try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(SQL_LIST)) {
                    fillTable(rs);
                }
            }
            lblCount.setText(model.getRowCount() + " data");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load peminjam: " + e.getMessage());
        }
    }

    private void fillTable(ResultSet rs) throws SQLException {
        while (rs.next()) {
            model.addRow(new Object[]{
                rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4),
                rs.getString(5), rs.getString(6), rs.getInt("aktif") + " buku", "Edit"});
        }
    }

    private String nextId() {
        try {
            conn = koneksi.getConnection();
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(SQL_LAST_ID)) {
                if (rs.next()) {
                    String digits = rs.getString(1).replaceAll("\\D", "");
                    int n = digits.isEmpty() ? 0 : Integer.parseInt(digits);
                    return String.format("%s%03d", PREFIX, n + 1);
                }
            }
        } catch (Exception ignored) { }
        return PREFIX + "001";
    }

    private void editPeminjam(String id) {
        try {
            conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(SQL_GET)) {
                ps.setString(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return;
                    editId = id;
                    txtId.setText(rs.getString("ID_Peminjam"));
                    txtNis.setText(rs.getString("NIS_NIP"));
                    txtNama.setText(rs.getString("Nama_Peminjam"));
                    cmbJenis.setSelectedItem(rs.getString("Jenis"));
                    txtKelas.setText(rs.getString("Kelas_Jabatan"));
                    txtTelp.setText(rs.getString("Telepon"));
                    txtTgl.setText(String.valueOf(rs.getDate("Tgl_Daftar")));
                }
            }
            lblFormTitle.setText("Ubah peminjam: " + id);
            btnSimpan.setText("Simpan perubahan");
            scrollMain.getVerticalScrollBar().setValue(0);
            txtNis.requestFocusInWindow();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal membuka data: " + e.getMessage());
        }
    }

    private void simpan() {
        String nis = txtNis.getText().trim(), nama = txtNama.getText().trim(),
               kelas = txtKelas.getText().trim(), telp = txtTelp.getText().trim();
        String jenis = String.valueOf(cmbJenis.getSelectedItem());

        if (nis.isEmpty())   { warn("Lengkapi: NIS / NIP", txtNis);   return; }
        if (nama.isEmpty())  { warn("Lengkapi: Nama lengkap", txtNama); return; }
        if (kelas.isEmpty()) { warn("Lengkapi: Kelas / Jabatan", txtKelas); return; }

        try {
            conn = koneksi.getConnection();
            if (editId != null) {
                try (PreparedStatement ps = conn.prepareStatement(SQL_UPDATE)) {
                    ps.setString(1, nis);  ps.setString(2, nama); ps.setString(3, jenis);
                    ps.setString(4, kelas); ps.setString(5, telp); ps.setString(6, editId);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(SQL_INSERT)) {
                    ps.setString(1, txtId.getText());
                    ps.setString(2, nis);  ps.setString(3, nama); ps.setString(4, jenis);
                    ps.setString(5, kelas); ps.setString(6, telp);
                    ps.setDate(7, java.sql.Date.valueOf(LocalDate.parse(txtTgl.getText())));
                    ps.executeUpdate();
                }
            }
            JOptionPane.showMessageDialog(this, "Data tersimpan");
            resetForm();
            loadPeminjam();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + e.getMessage());
        }
    }

    private void resetForm() {
        editId = null;
        txtId.setText(nextId());
        txtNis.setText("");
        txtNama.setText("");
        cmbJenis.setSelectedIndex(0);
        txtKelas.setText("");
        txtTelp.setText("");
        txtTgl.setText(LocalDate.now().toString());
        lblFormTitle.setText("Tambah peminjam baru");
        btnSimpan.setText("Simpan peminjam");
    }

    private void filter() {
        String q = txtCari.getText().trim();
        sorter.setRowFilter(q.isEmpty() ? null
                : RowFilter.regexFilter("(?i)" + Pattern.quote(q), 0, 1, 2, 3, 4, 5));
    }

    private void warn(String msg, JComponent focus) {
        JOptionPane.showMessageDialog(this, msg);
        focus.requestFocusInWindow();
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
        p.setBorder(new EmptyBorder(0, 0, 6, 0));
        return p;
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
        Pill p = new Pill(l, bg, fg);
        JPanel w = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        w.setOpaque(false);
        w.add(p);
        return w;
    }

    /** Label berbentuk pil (badge). */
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

    /** Renderer badge "Jenis" dan tombol "Edit" di dalam tabel. */
    private class PillRenderer implements TableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            String s = String.valueOf(v);
            Color bg, fg;
            if (c == COL_AKSI)          { bg = NAVY;                fg = Color.WHITE; }
            else if (s.equals("Siswa")) { bg = new Color(0xDBEAFE); fg = new Color(0x1E3A8A); }
            else                        { bg = new Color(0xEDE9FE); fg = new Color(0x4C1D95); }
            Pill pill = new Pill(new JLabel(s), bg, fg);
            JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
            p.setOpaque(true);
            p.setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            p.add(pill);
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
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        cariPegawai = new javax.swing.JTextField();
        nav14 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();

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
        nav9.setText("Data Pegawai");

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
        nav13.setText("Pegawai");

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
                .addContainerGap(524, Short.MAX_VALUE))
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
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Id_Pegawai", "Nama ", "Jabatan", "Telepon"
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
        jTable3.setPreferredSize(new java.awt.Dimension(375, 300));
        jScrollPane3.setViewportView(jTable3);

        cariPegawai.setText("Cari nama / Kode pegawai...");
        cariPegawai.setMaximumSize(new java.awt.Dimension(92, 22));
        cariPegawai.setMinimumSize(new java.awt.Dimension(92, 22));
        cariPegawai.addActionListener(this::cariPegawaiActionPerformed);

        nav14.setFont(new java.awt.Font("Baskerville Old Face", 1, 14)); // NOI18N
        nav14.setText("Daftar Spare Part");

        jButton1.setText("Tambah Pegawai");
        jButton1.addActionListener(this::jButton1ActionPerformed);

        javax.swing.GroupLayout mainContainLayout = new javax.swing.GroupLayout(mainContain);
        mainContain.setLayout(mainContainLayout);
        mainContainLayout.setHorizontalGroup(
            mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainContainLayout.createSequentialGroup()
                .addContainerGap(10, Short.MAX_VALUE)
                .addGroup(mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 730, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(nav14)
                    .addGroup(mainContainLayout.createSequentialGroup()
                        .addComponent(cariPegawai, javax.swing.GroupLayout.PREFERRED_SIZE, 560, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap(10, Short.MAX_VALUE))
        );
        mainContainLayout.setVerticalGroup(
            mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainContainLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, 32, Short.MAX_VALUE)
                    .addComponent(cariPegawai, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(32, 32, 32)
                .addComponent(nav14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 355, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(14, Short.MAX_VALUE))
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

    private void cariPegawaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cariPegawaiActionPerformed

    }//GEN-LAST:event_cariPegawaiActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed

    }//GEN-LAST:event_jButton1ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField cariPegawai;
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
