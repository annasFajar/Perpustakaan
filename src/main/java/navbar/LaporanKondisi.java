/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package navbar;

/**
 *
 * @author ACER
 */
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import koneksi.koneksi;

public class LaporanKondisi extends javax.swing.JPanel {
    // ===== Warna (dari CSS HTML) =====
    private static final Color NAVY      = new Color(0x1a237e);
    private static final Color NAVBAR    = new Color(11, 11, 101);
    private static final Color BG        = new Color(0xeef0f4);
    private static final Color BORDER    = new Color(0xdee2e6);
    private static final Color CARD_HEAD = new Color(0xf8f9fa);
    private static final Color TH_BG     = new Color(0xf1f3f5);
    private static final Color TEXT_MUTE = new Color(0x495057);
    private static final Color GRAY      = new Color(0x546e7a);

    private static final String[] HEAD = {"Kode", "Judul", "Eks.", "Kondisi", "Rak", "Tindak lanjut"};

    private DefaultTableModel model;
    private JTable tblKondisi;
    private JLabel lblFooter;
    private JasperReport compiledReport; // di-cache agar tidak compile berulang

    private static final String SEKOLAH      = "SMA Negeri 1 Contoh";
    private static final String ALAMAT       = "Jl. Raya Jatiwaringin No.8 Jaticempaka Pondok Gede Bekasi";
    private static final String TELEPON      = "(021) 000-0001";
    private static final String EMAIL        = "perpustakaan@sman1.sch.id";
    private static final String KEPALA_NAMA  = "Fadlan Jani, S.T.";
    private static final String KEPALA_NIP   = "196801012005011001";
    private static final String PETUGAS_NAMA = "Bahari Nur, S.Pd";
    private static final String PETUGAS_NIP  = "198503152010012002";

    public LaporanKondisi() {
        initUI();
        loadKondisi();
    }

    // =====================================================================
    //  UI
    // =====================================================================
    private void initUI() {
        setLayout(new BorderLayout());
        setPreferredSize(new Dimension(780, 540));
        add(buildNavbar(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(BG);
        content.setBorder(new EmptyBorder(15, 15, 15, 15));
        content.add(buildCard(), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    private JPanel buildNavbar() {
        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 12));
        nav.setBackground(NAVBAR);
        nav.setPreferredSize(new Dimension(780, 50));
        nav.add(navLabel("Laporan Kondisi", 18, true));
        nav.add(navLabel(">", 12, false));
        nav.add(navLabel("Laporan", 12, false));
        nav.add(navLabel(">", 12, false));
        nav.add(navLabel("Kondisi", 12, false));
        return nav;
    }

    private JLabel navLabel(String text, int size, boolean bold) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Baskerville Old Face", bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(Color.WHITE);
        return l;
    }

    private JPanel buildCard() {
        // ---- Header card: judul kiri, tombol kanan ----
        JLabel title = new JLabel("Laporan kondisi buku");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton btnPdf = smallButton("Cetak / PDF", NAVY);
        JButton btnCsv = smallButton("Export CSV", GRAY);
        btnPdf.addActionListener(e -> exportPdf());
        btnCsv.addActionListener(e -> exportCsv());

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btns.setOpaque(false);
        btns.add(btnPdf);
        btns.add(btnCsv);

        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(CARD_HEAD);
        head.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(8, 14, 8, 14)));
        head.add(title, BorderLayout.WEST);
        head.add(btns, BorderLayout.EAST);

        // ---- Tabel ----
        model = new DefaultTableModel(new Object[][]{}, HEAD) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                return c == 2 ? Integer.class : String.class;
            }
        };
        tblKondisi = new JTable(model);
        styleTable();

        JScrollPane sp = new JScrollPane(tblKondisi);
        sp.setBorder(null);
        sp.getViewport().setBackground(Color.WHITE);

        // ---- Footer total ----
        lblFooter = new JLabel("Baik 0 · Rusak ringan 0 · Rusak berat 0 · Hilang 0");
        lblFooter.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JPanel foot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        foot.setBackground(CARD_HEAD);
        foot.setBorder(new CompoundBorder(new MatteBorder(1, 0, 0, 0, BORDER), new EmptyBorder(9, 14, 9, 14)));
        foot.add(lblFooter);

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(BORDER));
        card.add(head, BorderLayout.NORTH);
        card.add(sp, BorderLayout.CENTER);
        card.add(foot, BorderLayout.SOUTH);
        return card;
    }

    private void styleTable() {
        tblKondisi.setRowHeight(28);
        tblKondisi.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblKondisi.setShowVerticalLines(false);
        tblKondisi.setGridColor(new Color(0xf1f3f5));
        tblKondisi.setSelectionBackground(new Color(0xf8f9fa));
        tblKondisi.setSelectionForeground(Color.BLACK);
        tblKondisi.setFillsViewportHeight(true);
        tblKondisi.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader th = tblKondisi.getTableHeader();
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

        int[] w = {60, 215, 45, 95, 60, 150};
        for (int i = 0; i < w.length; i++) {
            tblKondisi.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        }

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            {
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(SwingConstants.LEFT);
            }
        };
        tblKondisi.setDefaultRenderer(String.class, cell);
        tblKondisi.setDefaultRenderer(Integer.class, cell);
    }

    private JButton smallButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 11));
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(4, 10, 4, 10));
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // =====================================================================
    //  DATA
    // =====================================================================
    /**
     * Muat laporan dari view v_laporan_kondisi.
     * Tindak lanjut sudah dihitung di view:
     *   Rusak ringan -> Ajukan perbaikan, Rusak berat -> Ajukan penggantian, lainnya -> "-"
     * Urutan: berdasarkan kode buku.
     */
    public final void loadKondisi() {
        String sql = "SELECT kode, judul, eksemplar, kondisi, rak, tindak_lanjut "
                + "FROM v_laporan_kondisi "
                + "ORDER BY kode ASC";
        try {
            Connection conn = koneksi.getConnection();
            model.setRowCount(0);
            int baik = 0, ringan = 0, berat = 0, hilang = 0; // jumlah eksemplar per kondisi
            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    int eks = rs.getInt("eksemplar");
                    String kondisi = rs.getString("kondisi");
                    if ("Baik".equals(kondisi)) baik += eks;
                    else if ("Rusak ringan".equals(kondisi)) ringan += eks;
                    else if ("Rusak berat".equals(kondisi)) berat += eks;
                    else if ("Hilang".equals(kondisi)) hilang += eks;
                    model.addRow(new Object[]{
                        rs.getString("kode"),
                        rs.getString("judul"),
                        eks,
                        kondisi,
                        rs.getString("rak"),
                        rs.getString("tindak_lanjut")
                    });
                }
            }
            lblFooter.setText("Baik " + baik + " · Rusak ringan " + ringan
                    + " · Rusak berat " + berat + " · Hilang " + hilang);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load laporan kondisi: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // =====================================================================
    //  EXPORT
    // =====================================================================
    private File pilihFile(String namaDefault, String ekstensi, String deskripsi) {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File(namaDefault));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(deskripsi, ekstensi));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return null;
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith("." + ekstensi)) {
            f = new File(f.getParentFile(), f.getName() + "." + ekstensi);
        }
        if (f.exists() && JOptionPane.showConfirmDialog(this,
                "File sudah ada. Timpa?", "Konfirmasi", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return null;
        }
        return f;
    }

    /** Export CSV (dengan BOM UTF-8 agar terbuka benar di Excel), sama seperti csv() di HTML. */
    private void exportCsv() {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk diexport.");
            return;
        }
        File f = pilihFile("r4_perpustakaan.csv", "csv", "File CSV (*.csv)");
        if (f == null) return;
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(new FileOutputStream(f), StandardCharsets.UTF_8))) {
            pw.write('\uFEFF');
            pw.println(csvRow(HEAD));
            for (int r = 0; r < model.getRowCount(); r++) {
                String[] row = new String[HEAD.length];
                for (int c = 0; c < HEAD.length; c++) {
                    Object v = model.getValueAt(r, c);
                    row[c] = v == null ? "" : v.toString();
                }
                pw.println(csvRow(row));
            }
            JOptionPane.showMessageDialog(this, "CSV tersimpan:\n" + f.getAbsolutePath());
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal export CSV: " + e.getMessage());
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

/** Cetak / PDF memakai JasperReports (report/LaporanKondisi.jrxml). */
private void exportPdf() {
    if (model.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "Tidak ada data untuk dicetak.");
        return;
    }
    File f = pilihFile("laporan_kondisi_buku.pdf", "pdf", "File PDF (*.pdf)");
    if (f == null) return;

    try {
        if (compiledReport == null) {
            try (InputStream in = getClass().getResourceAsStream("/report/LaporanKondisi.jrxml")) {
                if (in == null) {
                    throw new FileNotFoundException("report/LaporanKondisi.jrxml tidak ditemukan di classpath");
                }
                compiledReport = JasperCompileManager.compileReport(in);
            }
        }

        LocalDate now = LocalDate.now();
        boolean ganjil = now.getMonthValue() >= 7;               // Jul-Des = Semester 1
        int awal = ganjil ? now.getYear() : now.getYear() - 1;

        Map<String, Object> p = new HashMap<>();
        p.put("SEKOLAH", SEKOLAH);
        p.put("ALAMAT", ALAMAT);
        p.put("TELEPON", TELEPON);
        p.put("EMAIL", EMAIL);
        p.put("TAHUN_AJARAN", awal + "/" + (awal + 1));
        p.put("SEMESTER", ganjil ? "Semester 1" : "Semester 2");
        p.put("TANGGAL", now.format(DateTimeFormatter.ofPattern("d MMMM yyyy", new Locale("id", "ID"))));
        p.put("KEPALA_NAMA", KEPALA_NAMA);
        p.put("KEPALA_NIP", KEPALA_NIP);
        p.put("PETUGAS_NAMA", PETUGAS_NAMA);
        p.put("PETUGAS_NIP", PETUGAS_NIP);

        JasperPrint jp = JasperFillManager.fillReport(compiledReport, p, koneksi.getConnection());
        JasperExportManager.exportReportToPdfFile(jp, f.getAbsolutePath());

        if (Desktop.isDesktopSupported()) {
            try { Desktop.getDesktop().open(f); } catch (Exception ignored) { }
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Gagal membuat PDF: " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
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
