/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package navbar;

/**
 *
 * @author ACER
 */

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.view.JasperViewer;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import koneksi.koneksi;

public class LaporanMapel extends javax.swing.JPanel {
   private static final String SQL_MAPEL =
        "SELECT mapel, judul, kelas, eksemplar, kondisi " +
        "FROM v_laporan_mapel ORDER BY mapel ASC, judul ASC";

    private static final String JRXML_PATH = "/report/LaporanMapel.jrxml";
private JasperReport compiledReport;   
    /* Warna (diambil dari CSS HTML) */
    private static final Color BG_PAGE   = new Color(0xEE, 0xF0, 0xF4);
    private static final Color BORDER    = new Color(0xDE, 0xE2, 0xE6);
    private static final Color BG_HEAD   = new Color(0xF8, 0xF9, 0xFA);
    private static final Color TH_BG     = new Color(0xF1, 0xF3, 0xF5);
    private static final Color TH_FG     = new Color(0x49, 0x50, 0x57);
    private static final Color TEXT      = new Color(0x21, 0x25, 0x29);
    private static final Color BTN_MAIN  = new Color(0x1A, 0x23, 0x7E);
    private static final Color BTN_GRAY  = new Color(0x54, 0x6E, 0x7A);

    private static final Font F_BASE = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font F_BOLD = new Font("Segoe UI", Font.BOLD, 12);

    private Connection conn;
    private JTable tabel;
    private DefaultTableModel model;
    private JLabel lblTotal;

    public LaporanMapel() {
        initUI();
        loadMapel();
    }

    /* ===================== UI ===================== */

    private void initUI() {
        setPreferredSize(new Dimension(780, 540));
        setMinimumSize(new Dimension(780, 540));
        setLayout(new BorderLayout());
        add(buildNavbar(), BorderLayout.PAGE_START);

        JPanel page = new JPanel(new BorderLayout());
        page.setBackground(BG_PAGE);
        page.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        page.add(buildCard(), BorderLayout.CENTER);
        add(page, BorderLayout.CENTER);
    }

    private JPanel buildNavbar() {
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        nav.setBackground(new Color(11, 11, 101));
        nav.setPreferredSize(new Dimension(780, 50));

        JLabel judul = new JLabel("Lap. Mapel");
        judul.setFont(new Font("Baskerville Old Face", Font.BOLD, 18));
        judul.setForeground(Color.WHITE);

        JLabel sep = new JLabel(">");
        sep.setFont(new Font("Baskerville Old Face", Font.PLAIN, 12));
        sep.setForeground(Color.WHITE);

        JLabel grup = new JLabel("Laporan");
        grup.setFont(new Font("Baskerville Old Face", Font.PLAIN, 12));
        grup.setForeground(Color.WHITE);

        nav.add(judul);
        nav.add(sep);
        nav.add(grup);
        return nav;
    }

    private JPanel buildCard() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(BORDER));

        card.add(buildCardHeader(), BorderLayout.NORTH);
        card.add(buildTable(), BorderLayout.CENTER);
        card.add(buildCardFooter(), BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildCardHeader() {
        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(BG_HEAD);
        head.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
            BorderFactory.createEmptyBorder(8, 14, 8, 14)));

        JLabel title = new JLabel("Laporan buku per mata pelajaran");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));
        title.setForeground(TEXT);
        head.add(title, BorderLayout.WEST);

        JButton btnCetak = makeButton("Cetak / PDF", BTN_MAIN);
        btnCetak.addActionListener(e -> cetak());
        JButton btnCsv = makeButton("Export CSV", BTN_GRAY);
        btnCsv.addActionListener(e -> exportCsv());

        JPanel acts = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        acts.setOpaque(false);
        acts.add(btnCetak);
        acts.add(btnCsv);
        head.add(acts, BorderLayout.EAST);
        return head;
    }

    private JButton makeButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 11));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        return b;
    }

    private JScrollPane buildTable() {
        model = new DefaultTableModel(
            new String[]{"Mata pelajaran", "Judul", "Kelas", "Eks.", "Kondisi"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tabel = new JTable(model);
        tabel.setFont(F_BASE);
        tabel.setForeground(TEXT);
        tabel.setRowHeight(30);
        tabel.setShowVerticalLines(false);
        tabel.setShowHorizontalLines(true);
        tabel.setGridColor(TH_BG);
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setFillsViewportHeight(true);
        tabel.setSelectionBackground(new Color(0xE8, 0xEA, 0xF6));
        tabel.setSelectionForeground(TEXT);
        tabel.getTableHeader().setReorderingAllowed(false);

        int[] w = {160, 300, 80, 60, 130};
        for (int i = 0; i < w.length; i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        }

        // Header
        JTableHeader th = tabel.getTableHeader();
        th.setPreferredSize(new Dimension(0, 32));
        th.setDefaultRenderer(new HeaderRenderer());

        // Isi sel
        TextRenderer teks = new TextRenderer(SwingConstants.LEFT);
        TextRenderer tengah = new TextRenderer(SwingConstants.CENTER);
        tabel.getColumnModel().getColumn(0).setCellRenderer(teks);
        tabel.getColumnModel().getColumn(1).setCellRenderer(teks);
        tabel.getColumnModel().getColumn(2).setCellRenderer(teks);
        tabel.getColumnModel().getColumn(3).setCellRenderer(tengah);
        tabel.getColumnModel().getColumn(4).setCellRenderer(new BadgeRenderer());

        JScrollPane sp = new JScrollPane(tabel);
        sp.setBorder(null);
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    private JPanel buildCardFooter() {
        JPanel foot = new JPanel(new BorderLayout());
        foot.setBackground(BG_HEAD);
        foot.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER),
            BorderFactory.createEmptyBorder(9, 14, 9, 14)));

        lblTotal = new JLabel("0 judul buku");
        lblTotal.setFont(F_BOLD);
        lblTotal.setForeground(TEXT);
        foot.add(Box.createHorizontalGlue(), BorderLayout.CENTER);
        foot.add(lblTotal, BorderLayout.EAST);
        return foot;
    }

    /* ===================== DATA ===================== */

    public void loadMapel() {
        try {
            conn = koneksi.getConnection();
            model.setRowCount(0);
            try (PreparedStatement ps = conn.prepareStatement(SQL_MAPEL);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getString("mapel"),
                        rs.getString("judul"),
                        rs.getString("kelas"),
                        rs.getInt("eksemplar"),
                        rs.getString("kondisi")
                    });
                }
            }
            lblTotal.setText(model.getRowCount() + " judul buku");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load laporan mapel: " + e.getMessage());
        }
    }

    /* ===================== AKSI ===================== */

    /** Cetak lewat dialog printer; pilih "Microsoft Print to PDF" untuk menyimpan PDF. */
    private void cetak() {
    try {
        if (compiledReport == null) {
            try (InputStream in = LaporanMapel.class.getResourceAsStream(JRXML_PATH)) {
                if (in == null) throw new IOException("Template tidak ditemukan: " + JRXML_PATH);
                compiledReport = JasperCompileManager.compileReport(in);
            }
        }

        LocalDate now = LocalDate.now();
        Map<String, Object> p = new HashMap<>();
        p.put("P_TANGGAL_CETAK",
              now.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.of("id", "ID"))));
        // parameter lain (P_SEKOLAH, P_KEPALA, dst.) memakai nilai default di jrxml

        JasperPrint jp = JasperFillManager.fillReport(compiledReport, p, koneksi.getConnection());
        new JasperViewer(jp, false).setVisible(true);
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, "Gagal membuat laporan: " + ex.getMessage());
    }
}
    private void exportCsv() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("mapel_perpustakaan.csv"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".csv")) {
            f = new File(f.getParentFile(), f.getName() + ".csv");
        }

        try (PrintWriter out = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
            out.print('\uFEFF'); // BOM agar Excel membaca UTF-8
            int cols = model.getColumnCount();
            for (int c = 0; c < cols; c++) {
                out.print(csv(model.getColumnName(c)));
                out.print(c < cols - 1 ? "," : "\n");
            }
            for (int r = 0; r < model.getRowCount(); r++) {
                for (int c = 0; c < cols; c++) {
                    Object v = model.getValueAt(r, c);
                    out.print(csv(v == null ? "" : v.toString()));
                    out.print(c < cols - 1 ? "," : "\n");
                }
            }
            JOptionPane.showMessageDialog(this, "Export berhasil:\n" + f.getAbsolutePath());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Gagal export CSV: " + ex.getMessage());
        }
    }

    private static String csv(String s) {
        return "\"" + s.replace("\"", "\"\"") + "\"";
    }

    /* ===================== RENDERER ===================== */

    private static class HeaderRenderer implements TableCellRenderer {
        private final JLabel lbl = new JLabel();
        HeaderRenderer() {
            lbl.setOpaque(true);
            lbl.setBackground(TH_BG);
            lbl.setForeground(TH_FG);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        }
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                boolean focus, int row, int col) {
            lbl.setText(v == null ? "" : v.toString());
            lbl.setHorizontalAlignment(col == 3 ? SwingConstants.CENTER : SwingConstants.LEFT);
            return lbl;
        }
    }

    private static class TextRenderer extends DefaultTableCellRenderer {
        TextRenderer(int align) {
            setHorizontalAlignment(align);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        }
    }

    /** Badge berbentuk pil untuk kolom Kondisi. */
    private static class BadgeRenderer implements TableCellRenderer {
        private final JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        private final Pill pill = new Pill();
        BadgeRenderer() { wrap.add(pill); }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                boolean focus, int row, int col) {
            String k = v == null ? "-" : v.toString();
            wrap.setBackground(sel ? t.getSelectionBackground() : Color.WHITE);
            pill.setText(k);
            switch (k) {
                case "Baik"         -> pill.setColors(new Color(0xD1FAE5), new Color(0x06, 0x5F, 0x46));
                case "Rusak ringan" -> pill.setColors(new Color(0xFE, 0xF3, 0xC7), new Color(0x78, 0x35, 0x0F));
                case "Rusak berat", "Hilang"
                                    -> pill.setColors(new Color(0xFE, 0xE2, 0xE2), new Color(0x7F, 0x1D, 0x1D));
                default             -> pill.setColors(new Color(0xDB, 0xEA, 0xFE), new Color(0x1E, 0x3A, 0x8A));
            }
            return wrap;
        }
    }

    private static class Pill extends JLabel {
        private Color bg = Color.LIGHT_GRAY;
        Pill() {
            setOpaque(false);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            setBorder(BorderFactory.createEmptyBorder(2, 9, 2, 9));
        }
        void setColors(Color bg, Color fg) { this.bg = bg; setForeground(fg); }
        @Override
        protected void paintComponent(Graphics g) {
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
        String keyword = cariSupplier.getText().trim().toLowerCase();

        if (keyword.isEmpty() || keyword.equals("cari nama / kode supplier...")) {
        
            return;
        }

        try {
            conn = koneksi.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(
                "SELECT ID_Supplier, Nama_Supplier, Telepon, Pic " +
                "FROM supplier " +
                "WHERE LOWER(ID_Supplier)    LIKE '%" + keyword + "%' " +
                "   OR LOWER(Nama_Supplier)  LIKE '%" + keyword + "%' " +
                "   OR LOWER(Telepon)        LIKE '%" + keyword + "%' " +
                "   OR LOWER(Pic)            LIKE '%" + keyword + "%' " +
                "ORDER BY ID_Supplier ASC");

            DefaultTableModel model = (DefaultTableModel) jTable3.getModel();
            model.setRowCount(0);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("ID_Supplier"),
                    rs.getString("Nama_Supplier"),
                    rs.getString("Telepon"),
                    rs.getString("Pic")
                });
            }

            if (model.getRowCount() == 0) {
                javax.swing.JOptionPane.showMessageDialog(this,
                    "Supplier dengan kata kunci \"" + keyword + "\" tidak ditemukan.");
               
            }

        } catch (Exception e) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal mencari: " + e.getMessage());
        }
    }//GEN-LAST:event_cariSupplierActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        layout.removeAll();
        layout.setLayout(new java.awt.BorderLayout());
        layout.revalidate();
        layout.repaint();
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
