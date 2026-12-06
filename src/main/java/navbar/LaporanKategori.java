/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package navbar;

/**
 *
 * @author ACER
 */
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;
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
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import koneksi.koneksi;

public class LaporanKategori extends javax.swing.JPanel {
    // ===== Warna =====
    private static final Color NAVY      = new Color(0x1a237e);
    private static final Color NAVBAR    = new Color(11, 11, 101);
    private static final Color BG        = new Color(0xeef0f4);
    private static final Color BORDER    = new Color(0xdee2e6);
    private static final Color CARD_HEAD = new Color(0xf8f9fa);
    private static final Color TH_BG     = new Color(0xf1f3f5);
    private static final Color TEXT_MUTE = new Color(0x495057);
    private static final Color GRAY      = new Color(0x546e7a);

    private static final String[] HEAD = {"Kategori", "Judul", "Eksemplar", "% dari total"};

    private static final Locale ID = new Locale("id", "ID");
private static final String REPORT_PATH = "/report/laporanKategori.jrxml";

private static final String NAMA_SEKOLAH = "SMA Negeri 1 Contoh";
private static final String ALAMAT_SEKOLAH = "Jl. Raya Jatiwaringin No.8 Jaticempaka Pondok Gede Bekasi"
        + "  ·  Telp. (021) 000-0001  ·  perpustakaan@sman1.sch.id";
private static final String KEPSEK     = "Fadlan Jani, S.T.";
private static final String NIP_KEPSEK = "196801012005011001";
private static final String PETUGAS    = "Bahari Nur, S.Pd";
private static final String NIP_PETUGAS = "198503152010012002";
    private DefaultTableModel model;
    private JTable tblKategori;
    private JLabel lblFooter;
private JasperReport compiledReport;
    public LaporanKategori() {
        initUI();
        loadKategori();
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
        nav.add(navLabel("Laporan Kategori", 18, true));
        nav.add(navLabel(">", 12, false));
        nav.add(navLabel("Laporan", 12, false));
        nav.add(navLabel(">", 12, false));
        nav.add(navLabel("Per Kategori", 12, false));
        return nav;
    }

    private JLabel navLabel(String text, int size, boolean bold) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Baskerville Old Face", bold ? Font.BOLD : Font.PLAIN, size));
        l.setForeground(Color.WHITE);
        return l;
    }

    private JPanel buildCard() {
        JLabel title = new JLabel("Laporan koleksi per kategori");
        title.setFont(new Font("Segoe UI", Font.BOLD, 13));

        JButton btnRefresh = smallButton("Refresh", GRAY);
        JButton btnPdf = smallButton("Cetak / PDF", NAVY);
        JButton btnCsv = smallButton("Export CSV", GRAY);
        btnRefresh.addActionListener(e -> loadKategori());
        btnPdf.addActionListener(e -> exportPdf());
        btnCsv.addActionListener(e -> exportCsv());

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        btns.setOpaque(false);
        btns.add(btnRefresh);
        JButton btnPreview = smallButton("Pratinjau", GRAY);
        btnPreview.addActionListener(e -> pratinjau());        // di bawah listener btnRefresh
btns.add(btnPreview);       
        btns.add(btnPdf);
        btns.add(btnCsv);
        
        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(CARD_HEAD);
        head.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(8, 14, 8, 14)));
        head.add(title, BorderLayout.WEST);
        head.add(btns, BorderLayout.EAST);

        model = new DefaultTableModel(new Object[][]{}, HEAD) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                return (c == 1 || c == 2) ? Integer.class : String.class;
            }
        };
        tblKategori = new JTable(model);
        styleTable();

        JScrollPane sp = new JScrollPane(tblKategori);
        sp.setBorder(null);
        sp.getViewport().setBackground(Color.WHITE);

        lblFooter = new JLabel("Total: 0 judul · 0 eksemplar");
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
        tblKategori.setRowHeight(28);
        tblKategori.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblKategori.setShowVerticalLines(false);
        tblKategori.setGridColor(new Color(0xf1f3f5));
        tblKategori.setSelectionBackground(new Color(0xf8f9fa));
        tblKategori.setSelectionForeground(Color.BLACK);
        tblKategori.setFillsViewportHeight(true);
        tblKategori.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader th = tblKategori.getTableHeader();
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

        int[] w = {260, 120, 120, 120};
        for (int i = 0; i < w.length; i++) {
            tblKategori.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        }

        DefaultTableCellRenderer cell = new DefaultTableCellRenderer() {
            {
                setBorder(new EmptyBorder(0, 10, 0, 10));
                setHorizontalAlignment(SwingConstants.LEFT);
            }
        };
        tblKategori.setDefaultRenderer(String.class, cell);
        tblKategori.setDefaultRenderer(Integer.class, cell);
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
    //  DATA  (db_perpustakaan: kategori LEFT JOIN buku)
    // =====================================================================
    public final void loadKategori() {
        // Semua kategori tetap tampil walau belum punya buku (LEFT JOIN),
        // urut sesuai id_kategori. Sama dengan view v_laporan_kategori.
        String sql = "SELECT k.nama AS kategori, "
                   + "       COUNT(b.kode) AS jumlah_judul, "
                   + "       COALESCE(SUM(b.eksemplar), 0) AS eksemplar "
                   + "FROM kategori k "
                   + "LEFT JOIN buku b ON b.id_kategori = k.id_kategori "
                   + "GROUP BY k.id_kategori, k.nama "
                   + "ORDER BY k.id_kategori";
        try {
            Connection conn = koneksi.getConnection();
            java.util.List<Object[]> rows = new java.util.ArrayList<>();
            int totalJudul = 0, totalEks = 0;

            try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    int judul = rs.getInt("jumlah_judul");
                    int eks = rs.getInt("eksemplar");
                    totalJudul += judul;
                    totalEks += eks;
                    rows.add(new Object[]{rs.getString("kategori"), judul, eks});
                }
            }

            int pembagi = totalEks == 0 ? 1 : totalEks; // hindari bagi nol

            model.setRowCount(0);
            for (Object[] r : rows) {
                double persen = ((Integer) r[2]) * 100.0 / pembagi;
                model.addRow(new Object[]{
                    r[0], r[1], r[2],
                    String.format(ID, "%.1f", persen) + "%"
                });
            }
            lblFooter.setText("Total: " + totalJudul + " judul · " + totalEks + " eksemplar");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load laporan kategori: " + e.getMessage());
        }
    }
public static Image barImage(double persen) {
    int w = 500, h = 40;
    BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
    Graphics2D g = img.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setColor(new Color(0xE3E6F0));
    g.fillRoundRect(0, 0, w, h, h, h);
    int isi = (int) Math.round(w * Math.max(0, Math.min(100, persen)) / 100.0);
    if (isi > 0) {
        g.setColor(new Color(0x5C6BC0));
        g.fillRoundRect(0, 0, Math.max(isi, h), h, h, h);
    }
    g.dispose();
    return img;
}

private JasperReport getReport() throws Exception {
    if (compiledReport == null) {
        try (InputStream in = LaporanKategori.class.getResourceAsStream(REPORT_PATH)) {
            if (in == null) {
                throw new FileNotFoundException("Template tidak ditemukan di classpath: " + REPORT_PATH);
            }
            compiledReport = JasperCompileManager.compileReport(in);
        }
    }
    return compiledReport;
}

private JasperPrint buatPrint() throws Exception {
    LocalDate now = LocalDate.now();
    int y = now.getYear();
    boolean semester1 = now.getMonthValue() >= 7;

    Map<String, Object> p = new HashMap<>();
    p.put("P_NAMA_SEKOLAH", NAMA_SEKOLAH);
    p.put("P_ALAMAT", ALAMAT_SEKOLAH);
    p.put("P_SEMESTER", semester1 ? "Semester 1" : "Semester 2");
    p.put("P_PERIODE", semester1 ? "Juli — Desember " + y : "Januari — Juni " + y);
    p.put("P_TAHUN_AJARAN", semester1 ? y + "/" + (y + 1) : (y - 1) + "/" + y);
    p.put("P_TANGGAL_CETAK", now.format(DateTimeFormatter.ofPattern("d MMMM yyyy", ID)));
    p.put("P_KEPSEK", KEPSEK);
    p.put("P_NIP_KEPSEK", NIP_KEPSEK);
    p.put("P_PETUGAS", PETUGAS);
    p.put("P_NIP_PETUGAS", NIP_PETUGAS);

    return JasperFillManager.fillReport(getReport(), p, koneksi.getConnection());
}

private void pratinjau() {
    if (model.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "Tidak ada data untuk dicetak.");
        return;
    }
    try {
        JasperViewer.viewReport(buatPrint(), false);
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Gagal membuat pratinjau: " + e.getMessage());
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

    /** Export CSV (BOM UTF-8 agar terbuka benar di Excel). */
    private void exportCsv() {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tidak ada data untuk diexport.");
            return;
        }
        File f = pilihFile("laporan_kategori.csv", "csv", "File CSV (*.csv)");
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

    /** Cetak / PDF memakai iText (com.lowagie). */
   private void exportPdf() {
    if (model.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this, "Tidak ada data untuk dicetak.");
        return;
    }
    File f = pilihFile("laporan_koleksi_per_kategori.pdf", "pdf", "File PDF (*.pdf)");
    if (f == null) return;

    try {
        JasperExportManager.exportReportToPdfFile(buatPrint(), f.getAbsolutePath());
        if (Desktop.isDesktopSupported()) {
            try { Desktop.getDesktop().open(f); } catch (Exception ignored) { }
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Gagal membuat PDF: " + e.getMessage());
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
