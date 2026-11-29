/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package navbar;

//import component.FormBarang;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableRowSorter;
import koneksi.koneksi;


/**
 *
 * @author ACER
 */

public class NavMasterBuku extends javax.swing.JPanel {

    // ===== Warna (diambil dari CSS HTML) =====
    private static final Color NAVY      = new Color(0x1a237e);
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

    private static final String[] KELAS = {"Semua", "X", "XI", "XII"};
    private static final String[] KONDISI = {"Baik", "Rusak ringan", "Rusak berat", "Hilang"};

    // ===== Komponen =====
    private JTextField txtKode, txtJudul, txtPengarang, txtTahun, txtEks, txtMasuk, txtRak;
    private JComboBox<String> cbKategori, cbMapel, cbKelas, cbPenerbit, cbKondisi;
    private JLabel lblFormTitle, lblCount;
    private JButton btnSimpan, btnReset;
    private JTextField cariBuku;
    private JTable tblBuku;
    private DefaultTableModel model;
    private TableRowSorter<DefaultTableModel> sorter;

    private final List<String> kodePenerbit = new ArrayList<>();
    private final List<Integer> idKategori = new ArrayList<>();
    private final List<Integer> idMapel = new ArrayList<>();
    private String editKode = null; // null = mode tambah

    public NavMasterBuku() {
        initUI();
        loadKategori();
        loadMapel();
        loadPenerbit();
        resetForm();
        loadBuku();
    }

    // =====================================================================
    //  UI
    // =====================================================================
    private void initUI() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(780, 540));

        add(buildNavbar(), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(15, 15, 15, 15));

        JPanel formCard = buildFormCard();
        JPanel listCard = buildListCard();
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        listCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        content.add(formCard);
        content.add(Box.createVerticalStrut(14));
        content.add(listCard);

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

        nav.add(navLabel("Master Buku", 18, true));
        nav.add(navLabel(">", 12, false));
        nav.add(navLabel("Master Data", 12, false));
        nav.add(navLabel(">", 12, false));
        nav.add(navLabel("Buku", 12, false));
        return nav;
    }

    private JLabel navLabel(String text, int size, boolean bold) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Baskerville Old Face", bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(Color.WHITE);
        return l;
    }

    // ---------- Card form ----------
    private JPanel buildFormCard() {
        lblFormTitle = new JLabel("Tambah buku baru");

        txtKode = new JTextField();
        txtKode.setEditable(false);
        txtKode.setBackground(RO_BG);
        txtKode.setFont(txtKode.getFont().deriveFont(Font.BOLD));
        txtJudul = new JTextField();
        txtPengarang = new JTextField();
        txtTahun = new JTextField();
        cbKategori = new JComboBox<>();
        cbMapel = new JComboBox<>();
        cbKelas = new JComboBox<>(KELAS);
        cbPenerbit = new JComboBox<>();
        txtEks = new JTextField();
        txtMasuk = new JTextField();
        txtRak = new JTextField();
        cbKondisi = new JComboBox<>(KONDISI);

        for (JTextField t : new JTextField[]{txtKode, txtJudul, txtPengarang, txtTahun, txtEks, txtMasuk, txtRak}) {
            styleInput(t);
        }
        txtKode.setBorder(new CompoundBorder(
                new LineBorder(INPUT_BRD), new EmptyBorder(4, 8, 4, 8)));

        // Grid 4 baris x 3 kolom (sama urutan dengan HTML)
        JPanel grid = new JPanel(new GridLayout(4, 3, 10, 0));
        grid.setOpaque(false);
        grid.add(field("Kode buku (otomatis)", txtKode));
        grid.add(field("Judul buku", txtJudul));
        grid.add(field("Pengarang", txtPengarang));
        grid.add(field("Tahun terbit", txtTahun));
        grid.add(field("Kategori", cbKategori));
        grid.add(field("Mata pelajaran", cbMapel));
        grid.add(field("Kelas", cbKelas));
        grid.add(field("Penerbit", cbPenerbit));
        grid.add(field("Jumlah eksemplar", txtEks));
        grid.add(field("Tahun masuk", txtMasuk));
        grid.add(field("Lokasi rak", txtRak));
        grid.add(field("Kondisi", cbKondisi));

        btnReset = flatButton("Reset", GRAY);
        btnSimpan = flatButton("Simpan buku", GREEN);
        btnReset.addActionListener(e -> resetForm());
        btnSimpan.addActionListener(e -> simpanBuku());

        JPanel acts = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 10));
        acts.setOpaque(false);
        acts.setBorder(new MatteBorder(1, 0, 0, 0, new Color(0xe9ecef)));
        acts.add(btnReset);
        acts.add(btnSimpan);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.add(grid, BorderLayout.CENTER);
        body.add(acts, BorderLayout.SOUTH);

        return card(lblFormTitle, null, body);
    }

    // ---------- Card daftar ----------
    private JPanel buildListCard() {
        lblCount = new JLabel("0 data", SwingConstants.CENTER);
        lblCount.setOpaque(true);
        lblCount.setBackground(new Color(0xdbeafe));
        lblCount.setForeground(new Color(0x1e3a8a));
        lblCount.setFont(lblCount.getFont().deriveFont(Font.BOLD, 11f));
        lblCount.setBorder(new EmptyBorder(2, 10, 2, 10));

        JPanel head = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        head.setOpaque(false);
        head.add(new JLabel("Daftar buku"));
        head.add(lblCount);

        cariBuku = new JTextField();
        styleInput(cariBuku);
        cariBuku.putClientProperty("JTextField.placeholderText", "Cari...");
        cariBuku.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { filter(); }
            public void removeUpdate(DocumentEvent e) { filter(); }
            public void changedUpdate(DocumentEvent e) { filter(); }
        });

        model = new DefaultTableModel(new Object[][]{},
                new String[]{"Kode", "Judul", "Kategori", "Penerbit", "Eks.", "Tersedia", "Kondisi", "Aksi"}) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                return (c == 4 || c == 5) ? Integer.class : String.class;
            }
        };
        tblBuku = new JTable(model);
        sorter = new TableRowSorter<>(model);
        tblBuku.setRowSorter(sorter);
        styleTable();

        JScrollPane sp = new JScrollPane(tblBuku);
        sp.setBorder(new LineBorder(BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        sp.setPreferredSize(new Dimension(700, 230));

        JPanel body = new JPanel(new BorderLayout(0, 10));
        body.setOpaque(false);
        body.add(cariBuku, BorderLayout.NORTH);
        body.add(sp, BorderLayout.CENTER);

        return card(null, head, body);
    }

    private void styleTable() {
        tblBuku.setRowHeight(28);
        tblBuku.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblBuku.setShowVerticalLines(false);
        tblBuku.setGridColor(new Color(0xf1f3f5));
        tblBuku.setSelectionBackground(new Color(0xe8eaf6));
        tblBuku.setSelectionForeground(Color.BLACK);
        tblBuku.setFillsViewportHeight(true);

        JTableHeader th = tblBuku.getTableHeader();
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

        int[] w = {70, 210, 120, 130, 45, 65, 95, 60};
        for (int i = 0; i < w.length; i++) {
            tblBuku.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        }

        // Padding sel standar
        DefaultTableCellRenderer base = new DefaultTableCellRenderer();
        base.setBorder(new EmptyBorder(0, 10, 0, 10));
        tblBuku.setDefaultRenderer(String.class, base);
        tblBuku.setDefaultRenderer(Integer.class, new DefaultTableCellRenderer() {
            { setHorizontalAlignment(SwingConstants.LEFT); setBorder(new EmptyBorder(0, 10, 0, 10)); }
        });

        // Badge kondisi
        tblBuku.getColumnModel().getColumn(6).setCellRenderer(new BadgeRenderer());
        // Tombol Edit
        tblBuku.getColumnModel().getColumn(7).setCellRenderer(new EditButtonRenderer());

        tblBuku.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblBuku.rowAtPoint(e.getPoint());
                int col = tblBuku.columnAtPoint(e.getPoint());
                if (row >= 0 && col == 7) {
                    int mRow = tblBuku.convertRowIndexToModel(row);
                    editBuku(String.valueOf(model.getValueAt(mRow, 0)));
                }
            }
        });
        tblBuku.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                int col = tblBuku.columnAtPoint(e.getPoint());
                tblBuku.setCursor(col == 7 ? Cursor.getPredefinedCursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });
    }

    // ---------- Helper komponen ----------
    /** Card putih: header abu + body. Salah satu dari title / headerComp diisi. */
    private JPanel card(JLabel title, JComponent headerComp, JComponent body) {
        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(CARD_HEAD);
        head.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(10, 14, 10, 14)));
        if (title != null) {
            title.setFont(new Font("Segoe UI", Font.BOLD, 13));
            head.add(title, BorderLayout.WEST);
        } else {
            for (Component c : headerComp.getComponents()) {
                if (c instanceof JLabel && ((JLabel) c).getText().equals("Daftar buku")) {
                    c.setFont(new Font("Segoe UI", Font.BOLD, 13));
                }
            }
            head.add(headerComp, BorderLayout.WEST);
        }

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(14, 14, 14, 14));
        wrap.add(body, BorderLayout.CENTER);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(BORDER));
        card.add(head, BorderLayout.NORTH);
        card.add(wrap, BorderLayout.CENTER);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
        return card;
    }

    private JPanel field(String label, JComponent comp) {
        JLabel l = new JLabel(label);
        l.setFont(new Font("Segoe UI", Font.BOLD, 11));
        l.setForeground(TEXT_MUTE);

        if (comp instanceof JComboBox) {
            comp.setBackground(Color.WHITE);
        }
        comp.setPreferredSize(new Dimension(100, 30));

        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(0, 0, 10, 0));
        p.add(l, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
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

    // ---------- Renderer ----------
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
            cell.setBackground(s ? t.getSelectionBackground() : Color.WHITE);
            cell.add(pill);
            return cell;
        }
    }

    private static class EditButtonRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            JButton b = new JButton("Edit");
            b.setFont(new Font("Segoe UI", Font.BOLD, 11));
            b.setForeground(Color.WHITE);
            b.setBackground(NAVY);
            b.setBorder(new EmptyBorder(2, 10, 2, 10));
            b.setFocusPainted(false);

            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 3));
            cell.setBackground(s ? t.getSelectionBackground() : Color.WHITE);
            cell.add(b);
            return cell;
        }
    }

    // =====================================================================
    //  LOGIKA
    // =====================================================================
    private void filter() {
        String q = cariBuku.getText().trim();
        if (q.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(q)));
        }
        lblCount.setText(tblBuku.getRowCount() + " data");
    }

    /** Isi combo kategori dari tabel kategori (id_kategori, nama). */
    public final void loadKategori() {
        try {
            Connection conn = koneksi.getConnection();
            idKategori.clear();
            cbKategori.removeAllItems();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id_kategori, nama FROM kategori ORDER BY id_kategori")) {
                while (rs.next()) {
                    idKategori.add(rs.getInt("id_kategori"));
                    cbKategori.addItem(rs.getString("nama"));
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load kategori: " + e.getMessage());
        }
    }

    /** Isi combo mata pelajaran dari tabel mapel (id_mapel, nama). */
    public final void loadMapel() {
        try {
            Connection conn = koneksi.getConnection();
            idMapel.clear();
            cbMapel.removeAllItems();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT id_mapel, nama FROM mapel ORDER BY id_mapel")) {
                while (rs.next()) {
                    idMapel.add(rs.getInt("id_mapel"));
                    cbMapel.addItem(rs.getString("nama"));
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load mapel: " + e.getMessage());
        }
    }

    /** Isi combo penerbit dari tabel penerbit (kode_penerbit, nama). */
    public final void loadPenerbit() {
        try {
            Connection conn = koneksi.getConnection();
            kodePenerbit.clear();
            cbPenerbit.removeAllItems();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT kode_penerbit, nama FROM penerbit ORDER BY kode_penerbit")) {
                while (rs.next()) {
                    kodePenerbit.add(rs.getString("kode_penerbit"));
                    cbPenerbit.addItem(rs.getString("nama"));
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load penerbit: " + e.getMessage());
        }
    }

    /** Muat daftar buku ke tabel. */
    public final void loadBuku() {
        try {
            Connection conn = koneksi.getConnection();
            String sql = "SELECT b.kode, b.judul, k.nama AS kategori, p.nama AS penerbit, "
                    + "b.eksemplar, s.tersedia, b.kondisi "
                    + "FROM buku b "
                    + "JOIN kategori k ON k.id_kategori = b.id_kategori "
                    + "JOIN penerbit p ON p.kode_penerbit = b.kode_penerbit "
                    + "JOIN v_buku_stok s ON s.kode = b.kode "
                    + "ORDER BY b.kode ASC";
            model.setRowCount(0);
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("kode"),
                        rs.getString("judul"),
                        rs.getString("kategori"),
                        rs.getString("penerbit"),
                        rs.getInt("eksemplar"),
                        rs.getInt("tersedia"),
                        rs.getString("kondisi"),
                        "Edit"
                    });
                }
            }
            filter();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load buku: " + e.getMessage());
        }
    }

    private String nextKode() {
        try {
            Connection conn = koneksi.getConnection();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery(
                         "SELECT COALESCE(MAX(CAST(SUBSTRING(kode, 4) AS UNSIGNED)), 0) + 1 FROM buku")) {
                rs.next();
                return String.format("BK-%03d", rs.getInt(1));
            }
        } catch (Exception e) {
            return "BK-001";
        }
    }

    /** Kembalikan form ke mode "Tambah buku baru". */
    private void resetForm() {
        editKode = null;
        lblFormTitle.setText("Tambah buku baru");
        btnSimpan.setText("Simpan buku");
        txtKode.setText(nextKode());
        txtJudul.setText("");
        txtPengarang.setText("");
        txtTahun.setText("");
        txtEks.setText("1");
        txtMasuk.setText(String.valueOf(java.time.Year.now().getValue()));
        txtRak.setText("");
        if (cbKategori.getItemCount() > 0) cbKategori.setSelectedIndex(0);
        if (cbMapel.getItemCount() > 0) cbMapel.setSelectedIndex(0);
        cbKelas.setSelectedIndex(0);
        cbKondisi.setSelectedIndex(0);
        if (cbPenerbit.getItemCount() > 0) cbPenerbit.setSelectedIndex(0);
        tblBuku.clearSelection();
    }

    /** Isi form dengan data buku yang dipilih (mode ubah). */
    private void editBuku(String kode) {
        try {
            Connection conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement("SELECT * FROM buku WHERE kode = ?")) {
                ps.setString(1, kode);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return;
                    editKode = kode;
                    lblFormTitle.setText("Ubah buku: " + kode);
                    btnSimpan.setText("Simpan perubahan");
                    txtKode.setText(kode);
                    txtJudul.setText(rs.getString("judul"));
                    txtPengarang.setText(rs.getString("pengarang"));
                    txtTahun.setText(String.valueOf(rs.getInt("tahun_terbit")));
                    int ik = idKategori.indexOf(rs.getInt("id_kategori"));
                    if (ik >= 0) cbKategori.setSelectedIndex(ik);
                    int im = idMapel.indexOf(rs.getInt("id_mapel"));
                    if (im >= 0) cbMapel.setSelectedIndex(im);
                    cbKelas.setSelectedItem(rs.getString("kelas"));
                    int idx = kodePenerbit.indexOf(rs.getString("kode_penerbit"));
                    if (idx >= 0) cbPenerbit.setSelectedIndex(idx);
                    txtEks.setText(String.valueOf(rs.getInt("eksemplar")));
                    txtMasuk.setText(String.valueOf(rs.getInt("tahun_masuk")));
                    txtRak.setText(rs.getString("rak"));
                    cbKondisi.setSelectedItem(rs.getString("kondisi"));
                }
            }
            // gulir ke atas agar form terlihat
            SwingUtilities.invokeLater(() -> txtJudul.requestFocusInWindow());
            scrollRectToVisible(new Rectangle(0, 0, 1, 1));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal membuka data: " + e.getMessage());
        }
    }

    private void simpanBuku() {
        // Validasi field wajib (sama seperti HTML)
        String[][] wajib = {
            {"Judul buku", txtJudul.getText()}, {"Pengarang", txtPengarang.getText()},
            {"Tahun terbit", txtTahun.getText()}, {"Jumlah eksemplar", txtEks.getText()},
            {"Tahun masuk", txtMasuk.getText()}, {"Lokasi rak", txtRak.getText()}
        };
        for (String[] w : wajib) {
            if (w[1].trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lengkapi: " + w[0], "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        int tahun, eks, masuk;
        try {
            tahun = Integer.parseInt(txtTahun.getText().trim());
            eks = Integer.parseInt(txtEks.getText().trim());
            masuk = Integer.parseInt(txtMasuk.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Tahun terbit, eksemplar, dan tahun masuk harus berupa angka.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (eks < 0) {
            JOptionPane.showMessageDialog(this, "Jumlah eksemplar tidak boleh negatif.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (cbKategori.getSelectedIndex() < 0 || cbMapel.getSelectedIndex() < 0 || cbPenerbit.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kategori, mata pelajaran, dan penerbit terlebih dahulu.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int kat = idKategori.get(cbKategori.getSelectedIndex());
        int map = idMapel.get(cbMapel.getSelectedIndex());
        String pen = kodePenerbit.get(cbPenerbit.getSelectedIndex());

        try {
            Connection conn = koneksi.getConnection();
            // Saat ubah: eksemplar tidak boleh kurang dari yang sedang dipinjam
            if (editKode != null) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT dipinjam FROM v_buku_stok WHERE kode = ?")) {
                    ps.setString(1, editKode);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && eks < rs.getInt("dipinjam")) {
                            JOptionPane.showMessageDialog(this,
                                    "Eksemplar tidak boleh kurang dari jumlah yang sedang dipinjam ("
                                    + rs.getInt("dipinjam") + ").", "Validasi", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                    }
                }
            }

            String sql;
            if (editKode == null) {
                sql = "INSERT INTO buku (judul, pengarang, tahun_terbit, id_kategori, id_mapel, kelas, "
                    + "kode_penerbit, eksemplar, tahun_masuk, rak, kondisi, kode) "
                    + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";
            } else {
                sql = "UPDATE buku SET judul=?, pengarang=?, tahun_terbit=?, id_kategori=?, id_mapel=?, kelas=?, "
                    + "kode_penerbit=?, eksemplar=?, tahun_masuk=?, rak=?, kondisi=? WHERE kode=?";
            }
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, txtJudul.getText().trim());
                ps.setString(2, txtPengarang.getText().trim());
                ps.setInt(3, tahun);
                ps.setInt(4, kat);
                ps.setInt(5, map);
                ps.setString(6, (String) cbKelas.getSelectedItem());
                ps.setString(7, pen);
                ps.setInt(8, eks);
                ps.setInt(9, masuk);
                ps.setString(10, txtRak.getText().trim());
                ps.setString(11, (String) cbKondisi.getSelectedItem());
                ps.setString(12, editKode == null ? txtKode.getText() : editKode);
                ps.executeUpdate();
            }
            JOptionPane.showMessageDialog(this, "Data tersimpan");
            resetForm();
            loadBuku();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + e.getMessage());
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
        cariBarang = new javax.swing.JTextField();
        nav14 = new javax.swing.JLabel();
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
        nav9.setText("Master Buku");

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
        nav13.setText("Buku");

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
                .addContainerGap(540, Short.MAX_VALUE))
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
        mainContain.setLayout(new java.awt.BorderLayout());

        jPanel1.setBackground(new java.awt.Color(204, 204, 255));

        cariBarang.setText("Cari nama / Kode barang...");
        cariBarang.setMaximumSize(new java.awt.Dimension(92, 22));
        cariBarang.setMinimumSize(new java.awt.Dimension(92, 22));
        cariBarang.addActionListener(this::cariBarangActionPerformed);

        nav14.setFont(new java.awt.Font("Baskerville Old Face", 1, 14)); // NOI18N
        nav14.setText("Daftar Buku");

        jScrollPane3.setBackground(new java.awt.Color(204, 255, 255));

        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Kode", "Judul", "Kategori", "Penerbit", "Eks.", "Tersedia", "Kondisi", "Aksi"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.Integer.class, java.lang.Integer.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jTable3.setMaximumSize(new java.awt.Dimension(999, 999));
        jTable3.setMinimumSize(new java.awt.Dimension(375, 60));
        jTable3.setPreferredSize(new java.awt.Dimension(375, 400));
        jScrollPane3.setViewportView(jTable3);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(cariBarang, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 729, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                        .addComponent(nav14)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(15, 15, 15))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(246, 246, 246)
                .addComponent(nav14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cariBarang, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 151, Short.MAX_VALUE)
                .addContainerGap())
        );

        mainContain.add(jPanel1, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout layoutLayout = new javax.swing.GroupLayout(layout);
        layout.setLayout(layoutLayout);
        layoutLayout.setHorizontalGroup(
            layoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layoutLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(mainContain, javax.swing.GroupLayout.DEFAULT_SIZE, 750, Short.MAX_VALUE)
                .addContainerGap(15, Short.MAX_VALUE))
        );
        layoutLayout.setVerticalGroup(
            layoutLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layoutLayout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(mainContain, javax.swing.GroupLayout.DEFAULT_SIZE, 460, Short.MAX_VALUE)
                .addContainerGap(65, Short.MAX_VALUE))
        );

        add(layout, java.awt.BorderLayout.CENTER);
    }// </editor-fold>//GEN-END:initComponents

    private void cariBarangActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cariBarangActionPerformed
        
    }//GEN-LAST:event_cariBarangActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTextField cariBarang;
    private javax.swing.JPanel divNavbar;
    private javax.swing.JPanel jPanel1;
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
