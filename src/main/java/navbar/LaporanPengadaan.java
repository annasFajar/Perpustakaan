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
import java.io.File;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import koneksi.koneksi;

public class LaporanPengadaan extends javax.swing.JPanel {
    // ===== Palet warna (dari CSS HTML) =====
    private static final Color C_SIDEBAR = new Color(0x1a237e);
    private static final Color C_BG      = new Color(0xeef0f4);
    private static final Color C_BORDER  = new Color(0xdee2e6);
    private static final Color C_HEAD    = new Color(0xf8f9fa);
    private static final Color C_TH      = new Color(0xf1f3f5);
    private static final Color C_INPUT   = new Color(0xadb5bd);
    private static final Color C_LABEL   = new Color(0x495057);
    private static final Color C_TEXT    = new Color(0x212529);
    private static final Color C_MUTED   = new Color(0x6c757d);
    private static final Color B_MAIN    = new Color(0x1a237e);
    private static final Color B_GRAY    = new Color(0x546e7a);

    private static final Font F_BASE  = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font F_BOLD  = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font F_LABEL = new Font("Segoe UI", Font.BOLD, 11);

    private static final String[] KOLOM =
        {"Tanggal", "No. PO", "Judul", "Penerbit", "Eks.", "Harga", "Subtotal"};
    private static final DateTimeFormatter FMT_TGL = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    // ===== Komponen =====
    private JComboBox<Opt> cmbSemester, cmbTahunAjaran;
    private JButton btnCetak, btnCsv;
    private JTable tblLaporan;
    private DefaultTableModel model;
    private JLabel lblFooter, lblKosong;
    private JPanel tableHolder;
    private boolean loading = false;

    public LaporanPengadaan() {
        initUI();
        isiFilter();
        tampilkanLaporan();
    }

    // =====================================================================
    //  UI
    // =====================================================================
    private void initUI() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(780, 540));

        add(buildNavbar(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(C_BG);
        content.setBorder(new EmptyBorder(12, 12, 12, 12));
        content.add(buildCard(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JPanel buildNavbar() {
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 11));
        nav.setBackground(C_SIDEBAR);
        nav.setPreferredSize(new Dimension(780, 50));

        JLabel judul = new JLabel("Lap. Pengadaan");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 18));
        judul.setForeground(Color.WHITE);

        JLabel crumb = new JLabel(">   Laporan   >   Pengadaan Buku");
        crumb.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        crumb.setForeground(new Color(255, 255, 255, 180));

        nav.add(judul);
        nav.add(crumb);
        return nav;
    }

    private JPanel buildCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(C_BORDER));

        // ----- Header card: judul + tombol -----
        JLabel title = new JLabel("Laporan pengadaan buku");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(C_TEXT);

        btnCetak = smallButton("Cetak / PDF", B_MAIN);
        btnCsv   = smallButton("Export CSV", B_GRAY);
        btnCetak.addActionListener(e -> cetak());
        btnCsv.addActionListener(e -> exportCsv());

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btns.setOpaque(false);
        btns.add(btnCetak);
        btns.add(btnCsv);

        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(C_HEAD);
        head.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, C_BORDER), new EmptyBorder(7, 14, 7, 14)));
        head.add(title, BorderLayout.WEST);
        head.add(btns, BorderLayout.EAST);

        // ----- Filter: semester + tahun ajaran -----
        cmbSemester = combo();
        cmbTahunAjaran = combo();
        cmbSemester.addItem(new Opt("1", "Semester 1 (Jul–Des)"));
        cmbSemester.addItem(new Opt("2", "Semester 2 (Jan–Jun)"));
        cmbSemester.addActionListener(e -> { if (!loading) tampilkanLaporan(); });
        cmbTahunAjaran.addActionListener(e -> { if (!loading) tampilkanLaporan(); });

        JPanel filter = new JPanel(new GridBagLayout());
        filter.setBackground(Color.WHITE);
        filter.setBorder(new EmptyBorder(12, 14, 10, 14));
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 0;
        g.gridy = 0; g.gridx = 0; g.insets = new Insets(0, 0, 3, 10); filter.add(label("Semester"), g);
        g.gridx = 1;                                                    filter.add(label("Tahun ajaran"), g);
        g.gridy = 1; g.gridx = 0; g.insets = new Insets(0, 0, 0, 10);
        g.ipadx = 40;                                                   filter.add(cmbSemester, g);
        g.gridx = 1;                                                    filter.add(cmbTahunAjaran, g);
        g.gridx = 2; g.gridy = 0; g.gridheight = 2; g.weightx = 1; g.ipadx = 0;
        filter.add(Box.createHorizontalGlue(), g);

        // ----- Tabel -----
        model = new DefaultTableModel(KOLOM, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblLaporan = styledTable(model);
        int[] lebar = {85, 100, 190, 120, 40, 85, 95};
        for (int i = 0; i < lebar.length; i++) {
            tblLaporan.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        tblLaporan.getColumnModel().getColumn(4).setCellRenderer(alignRenderer(SwingConstants.CENTER));
        tblLaporan.getColumnModel().getColumn(5).setCellRenderer(alignRenderer(SwingConstants.RIGHT));
        tblLaporan.getColumnModel().getColumn(6).setCellRenderer(alignRenderer(SwingConstants.RIGHT));

        JScrollPane sp = new JScrollPane(tblLaporan);
        sp.setBorder(new MatteBorder(1, 0, 0, 0, C_BORDER));
        sp.getViewport().setBackground(Color.WHITE);

        lblKosong = new JLabel("Tidak ada data pada periode ini", SwingConstants.CENTER);
        lblKosong.setFont(F_BASE);
        lblKosong.setForeground(C_MUTED);

        tableHolder = new JPanel(new CardLayout());
        tableHolder.setBackground(Color.WHITE);
        JPanel kosong = new JPanel(new BorderLayout());
        kosong.setBackground(Color.WHITE);
        kosong.setBorder(new MatteBorder(1, 0, 0, 0, C_BORDER));
        kosong.add(tableHeaderOnly(), BorderLayout.NORTH);
        kosong.add(lblKosong, BorderLayout.CENTER);
        tableHolder.add(sp, "tabel");
        tableHolder.add(kosong, "kosong");

        // ----- Footer -----
        lblFooter = new JLabel("Total pengadaan: Rp 0");
        lblFooter.setFont(F_BOLD);
        lblFooter.setForeground(C_TEXT);
        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 9));
        foot.setBackground(C_HEAD);
        foot.setBorder(new MatteBorder(1, 0, 0, 0, C_BORDER));
        foot.add(lblFooter);

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Color.WHITE);
        body.add(filter, BorderLayout.NORTH);
        body.add(tableHolder, BorderLayout.CENTER);

        card.add(head, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        card.add(foot, BorderLayout.SOUTH);
        return card;
    }

    /** Header tabel saja (dipakai saat data kosong, seperti pesan kosong di HTML). */
    private JComponent tableHeaderOnly() {
        JTableHeader h = new JTableHeader(tblLaporan.getColumnModel());
        h.setDefaultRenderer(tblLaporan.getTableHeader().getDefaultRenderer());
        h.setPreferredSize(new Dimension(0, 28));
        return h;
    }

    // =====================================================================
    //  Helper komponen
    // =====================================================================
    private JLabel label(String t) {
        JLabel l = new JLabel(t);
        l.setFont(F_LABEL);
        l.setForeground(C_LABEL);
        return l;
    }

    private JComboBox<Opt> combo() {
        JComboBox<Opt> c = new JComboBox<>();
        c.setFont(F_BASE);
        c.setBackground(Color.WHITE);
        c.setForeground(C_TEXT);
        c.setBorder(new LineBorder(C_INPUT));
        return c;
    }

    private JButton smallButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(F_LABEL);
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(5, 11, 5, 11));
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
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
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
                int al = (c == 4) ? CENTER : (c >= 5 ? RIGHT : LEFT);
                l.setHorizontalAlignment(al);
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

    private DefaultTableCellRenderer alignRenderer(int align) {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer();
        r.setHorizontalAlignment(align);
        r.setBorder(new EmptyBorder(0, 10, 0, 10));
        return r;
    }

    // =====================================================================
    //  Logika
    // =====================================================================
    private static String rp(double n) {
        return String.format(Locale.forLanguageTag("id-ID"), "Rp %,.0f", n);
    }

    /** Sama dengan rumus kolom generated di tabel pengadaan. */
    private static int semester(LocalDate d) {
        return d.getMonthValue() >= 7 ? 1 : 2;
    }

    private static String tahunAjaran(LocalDate d) {
        int y = d.getYear();
        return d.getMonthValue() >= 7 ? y + "/" + (y + 1) : (y - 1) + "/" + y;
    }

    /** Isi pilihan tahun ajaran dari tabel pengadaan + tahun ajaran saat ini; pilih periode saat ini. */
    private void isiFilter() {
        loading = true;
        LocalDate now = LocalDate.now();

        // urut terbaru -> terlama; LinkedHashSet menjaga urutan & membuang duplikat
        Set<String> ta = new LinkedHashSet<>();
        String sql = "SELECT DISTINCT tahun_ajaran FROM pengadaan ORDER BY tahun_ajaran DESC";
        try {
            Connection conn = koneksi.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ta.add(rs.getString(1));
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load tahun ajaran: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
        ta.add(tahunAjaran(now));

        java.util.List<String> urut = new java.util.ArrayList<>(ta);
        urut.sort(java.util.Collections.reverseOrder());

        cmbTahunAjaran.removeAllItems();
        for (String s : urut) cmbTahunAjaran.addItem(new Opt(s, s));
        selectByValue(cmbTahunAjaran, tahunAjaran(now));
        selectByValue(cmbSemester, String.valueOf(semester(now)));
        loading = false;
    }

    private void selectByValue(JComboBox<Opt> cb, String val) {
        for (int i = 0; i < cb.getItemCount(); i++) {
            if (cb.getItemAt(i).val.equals(val)) {
                cb.setSelectedIndex(i);
                return;
            }
        }
    }

    /** Ambil data periode terpilih dari view v_laporan_pengadaan. */
    private void tampilkanLaporan() {
        Opt s = (Opt) cmbSemester.getSelectedItem();
        Opt t = (Opt) cmbTahunAjaran.getSelectedItem();
        model.setRowCount(0);
        double total = 0;

        if (s != null && t != null) {
            String sql = "SELECT tgl_masuk, no_po, judul, penerbit, jumlah, harga_satuan, subtotal "
                    + "FROM v_laporan_pengadaan "
                    + "WHERE semester = ? AND tahun_ajaran = ? "
                    + "ORDER BY tgl_masuk, no_po, judul";
            try {
                Connection conn = koneksi.getConnection();
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, Integer.parseInt(s.val));
                    ps.setString(2, t.val);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            double sub = rs.getDouble("subtotal");
                            total += sub;
                            model.addRow(new Object[]{
                                rs.getDate("tgl_masuk").toLocalDate().format(FMT_TGL),
                                rs.getString("no_po"),
                                rs.getString("judul"),
                                rs.getString("penerbit"),
                                rs.getInt("jumlah"),
                                rp(rs.getDouble("harga_satuan")),
                                rp(sub)
                            });
                        }
                    }
                }
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal load laporan pengadaan: " + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }

        lblFooter.setText("Total pengadaan: " + rp(total));
        ((CardLayout) tableHolder.getLayout()).show(tableHolder, model.getRowCount() == 0 ? "kosong" : "tabel");
    }

    /** Dipanggil dari luar (mis. saat menu dibuka) agar data selalu terbaru. */
    public void refresh() {
        isiFilter();
        tampilkanLaporan();
    }

    // ----- Cetak / PDF -----
    // ----- Cetak / PDF (JasperReports) -----
private static JasperReport reportCache;

private static JasperReport loadReport() throws Exception {
    if (reportCache == null) {
        try (InputStream in = LaporanPengadaan.class
                .getResourceAsStream("/report/LaporanPengadaan.jrxml")) {
            if (in == null) {
                throw new FileNotFoundException("/report/LaporanPengadaan.jrxml tidak ditemukan di classpath");
            }
            reportCache = JasperCompileManager.compileReport(in);
        }
    }
    return reportCache;
}

private void cetak() {
    if (model.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "Tidak ada data pada periode ini");
        return;
    }
    Opt s = (Opt) cmbSemester.getSelectedItem();
    Opt t = (Opt) cmbTahunAjaran.getSelectedItem();
    try {
        Locale id = Locale.forLanguageTag("id-ID");
        String[] th = t.val.split("/");   // "2026/2027"
        String periode = "1".equals(s.val)
                ? "Juli — Desember " + th[0]
                : "Januari — Juni " + th[1];

        Map<String, Object> p = new HashMap<>();
        p.put("P_SEMESTER", Integer.valueOf(s.val));
        p.put("P_TAHUN_AJARAN", t.val);
        p.put("P_PERIODE", periode);
        p.put("P_TGL_CETAK", LocalDate.now().format(DateTimeFormatter.ofPattern("d MMMM yyyy", id)));
        p.put(net.sf.jasperreports.engine.JRParameter.REPORT_LOCALE, id); // Rp 95.000

        JasperPrint jp = JasperFillManager.fillReport(loadReport(), p, koneksi.getConnection());
        JasperViewer.viewReport(jp, false);   // ada tombol Save (PDF) & Print di viewer
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Gagal cetak: " + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
    // ----- Export CSV -----
    private void exportCsv() {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada data pada periode ini");
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("pengadaan_perpustakaan.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".csv")) f = new File(f.getPath() + ".csv");

        try (PrintWriter w = new PrintWriter(new OutputStreamWriter(
                new java.io.FileOutputStream(f), StandardCharsets.UTF_8))) {
            w.write('\uFEFF'); // BOM agar Excel membaca UTF-8
            w.println(csvRow(KOLOM));
            for (int r = 0; r < model.getRowCount(); r++) {
                String[] row = new String[KOLOM.length];
                for (int c = 0; c < KOLOM.length; c++) row[c] = String.valueOf(model.getValueAt(r, c));
                w.println(csvRow(row));
            }
            JOptionPane.showMessageDialog(this, "Berhasil diekspor ke:\n" + f.getAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal export CSV: " + ex.getMessage());
        }
    }

    private String csvRow(String[] cols) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cols.length; i++) {
            if (i > 0) sb.append(',');
            sb.append('"').append(cols[i].replace("\"", "\"\"")).append('"');
        }
        return sb.toString();
    }

    /** Item combo: nilai + teks yang ditampilkan. */
    private static class Opt {
        final String val, label;

        Opt(String val, String label) {
            this.val = val;
            this.label = label;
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
