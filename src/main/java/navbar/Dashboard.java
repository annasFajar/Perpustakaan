/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package navbar;

/**
 *
 * @author ACER
 */
import javax.swing.*;
import java.awt.*;
import java.sql.*;
import javax.swing.border.*;
import javax.swing.table.*;
import koneksi.koneksi;
import javax.swing.table.DefaultTableModel;

public class Dashboard extends JPanel {

    /**
     * Creates new form Dashboard
     */

    // ===== Warna (diambil dari desain HTML) =====
    private static final Color C_BG      = new Color(0xEEF0F4);
    private static final Color C_BORDER  = new Color(0xDEE2E6);
    private static final Color C_HEAD    = new Color(0xF8F9FA);
    private static final Color C_THEAD   = new Color(0xF1F3F5);
    private static final Color C_TEXT    = new Color(0x212529);
    private static final Color C_MUTED   = new Color(0x6C757D);
    private static final Color C_SELECT  = new Color(0xE8EAF6);

    private static final Color C_BLUE    = new Color(0x1565C0);
    private static final Color C_GREEN   = new Color(0x2E7D32);
    private static final Color C_ORANGE  = new Color(0xE65100);
    private static final Color C_RED     = new Color(0xB71C1C);

    private static final String FONT = "Segoe UI";

    // ===== Komponen yang diisi data =====
    private final StatCard cardJudul    = new StatCard(C_BLUE,   "Total judul");
    private final StatCard cardPeminjam = new StatCard(C_GREEN,  "Peminjam");
    private final StatCard cardDipinjam = new StatCard(C_ORANGE, "Sedang dipinjam");
    private final StatCard cardTindakan = new StatCard(C_RED,    "Perlu tindakan");

    private final DefaultTableModel modelPinjam = newModel("No. pinjam", "Peminjam", "Buku", "Status");
    private final DefaultTableModel modelTindak = newModel("Judul", "Rak", "Kondisi");

    private Connection conn;

    public Dashboard() {
        buildUI();
        loadDashboard();
    }

    // =====================================================================
    //  UI
    // =====================================================================
    private void buildUI() {
        setLayout(new BorderLayout());
        setBackground(C_BG);

        // --- Top bar: "Dashboard  › Master Data"
        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font(FONT, Font.BOLD, 14));
        title.setForeground(C_TEXT);
        JLabel crumb = new JLabel("\u203A Master Data");
        crumb.setFont(new Font(FONT, Font.PLAIN, 13));
        crumb.setForeground(C_MUTED);
        JPanel topWrap = new JPanel(new GridBagLayout());
        topWrap.setBackground(Color.WHITE);
        topWrap.setPreferredSize(new Dimension(0, 48));
        topWrap.setBorder(new MatteBorder(0, 0, 1, 0, C_BORDER));
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.WEST;
        g.weightx = 1;
        g.insets = new Insets(0, 20, 0, 0);
        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        titleRow.setOpaque(false);
        titleRow.add(title);
        titleRow.add(crumb);
        topWrap.add(titleRow, g);
        add(topWrap, BorderLayout.NORTH);

        // --- Isi
        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(C_BG);
        content.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel stats = new JPanel(new GridLayout(1, 4, 12, 0));
        stats.setOpaque(false);
        stats.setPreferredSize(new Dimension(0, 92));
        stats.add(cardJudul);
        stats.add(cardPeminjam);
        stats.add(cardDipinjam);
        stats.add(cardTindakan);

        JPanel tables = new JPanel(new GridLayout(1, 2, 14, 0));
        tables.setOpaque(false);
        tables.add(wrapCard("Peminjaman terbaru", newTable(modelPinjam, 3)));
        tables.add(wrapCard("Buku perlu tindakan", newTable(modelTindak, 2)));

        content.add(stats, BorderLayout.NORTH);
        content.add(tables, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);
    }

    /** Kartu putih dengan header abu-abu, seperti .card di HTML. */
    private JPanel wrapCard(String heading, JTable table) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(new LineBorder(C_BORDER, 1));

        JLabel h = new JLabel(heading);
        h.setFont(new Font(FONT, Font.BOLD, 13));
        h.setForeground(C_TEXT);
        h.setOpaque(true);
        h.setBackground(C_HEAD);
        h.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, C_BORDER),
                new EmptyBorder(10, 14, 10, 14)));

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(null);
        sp.getViewport().setBackground(Color.WHITE);

        card.add(h, BorderLayout.NORTH);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private static DefaultTableModel newModel(String... cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private JTable newTable(DefaultTableModel model, int badgeCol) {
        JTable t = new JTable(model);
        t.setRowHeight(30);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(C_THEAD);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setFillsViewportHeight(true);
        t.setFont(new Font(FONT, Font.PLAIN, 12));
        t.setForeground(C_TEXT);
        t.setSelectionBackground(C_SELECT);
        t.setSelectionForeground(C_TEXT);
        t.setFocusable(false);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        // Header
        JTableHeader th = t.getTableHeader();
        th.setReorderingAllowed(false);
        th.setPreferredSize(new Dimension(0, 30));
        th.setDefaultRenderer((tbl, val, sel, foc, r, c) -> {
            JLabel l = new JLabel(val == null ? "" : val.toString());
            l.setOpaque(true);
            l.setBackground(C_THEAD);
            l.setForeground(new Color(0x495057));
            l.setFont(new Font(FONT, Font.BOLD, 11));
            l.setBorder(new CompoundBorder(new MatteBorder(0, 0, 1, 0, C_BORDER),
                    new EmptyBorder(0, 10, 0, 10)));
            return l;
        });

        // Sel biasa: beri padding kiri-kanan
        DefaultTableCellRenderer plain = new DefaultTableCellRenderer();
        plain.setBorder(new EmptyBorder(0, 10, 0, 10));
        t.setDefaultRenderer(Object.class, plain);

        // Kolom badge (status / kondisi)
        t.getColumnModel().getColumn(badgeCol).setCellRenderer(new BadgeRenderer());
        return t;
    }

    // =====================================================================
    //  DATA
    //  Sesuaikan nama tabel/kolom di bawah dengan skema database Anda.
    // =====================================================================
    private static final String SQL_JUDUL =
            "SELECT COUNT(*), COALESCE(SUM(eksemplar),0) FROM buku";

    private static final String SQL_PEMINJAM =
            "SELECT COUNT(*) FROM peminjam";

    private static final String SQL_DIPINJAM =
            "SELECT COUNT(*) FROM detail_peminjaman d " +
            "JOIN peminjaman p ON p.no_pinjam = d.no_pinjam " +
            "WHERE p.status = 'Dipinjam'";

    private static final String SQL_TERLAMBAT =
            "SELECT COUNT(*) FROM peminjaman " +
            "WHERE status = 'Dipinjam' AND jatuh_tempo < CURDATE()";

    private static final String SQL_RUSAK =
            "SELECT COUNT(*) FROM buku WHERE kondisi <> 'Baik'";

    private static final String SQL_PINJAM_TERBARU =
            "SELECT p.no_pinjam, m.nama, " +
            "  GROUP_CONCAT(b.judul SEPARATOR ', ') AS buku, " +
            "  CASE " +
            "    WHEN p.status = 'Dikembalikan' THEN 'Dikembalikan' " +
            "    WHEN p.jatuh_tempo < CURDATE() " +
            "      THEN CONCAT('Terlambat ', DATEDIFF(CURDATE(), p.jatuh_tempo), ' hari') " +
            "    ELSE 'Dipinjam' " +
            "  END AS status_label " +
            "FROM peminjaman p " +
            "JOIN peminjam m ON m.id_peminjam = p.id_peminjam " +
            "JOIN detail_peminjaman d ON d.no_pinjam = p.no_pinjam " +
            "JOIN buku b ON b.kode = d.kode_buku " +
            "GROUP BY p.no_pinjam, m.nama, p.status, p.jatuh_tempo, p.tgl_pinjam " +
            "ORDER BY p.tgl_pinjam DESC, p.no_pinjam DESC LIMIT 6";

    private static final String SQL_BUKU_TINDAKAN =
            "SELECT judul, rak, kondisi FROM buku " +
            "WHERE kondisi <> 'Baik' ORDER BY kondisi, judul LIMIT 10";

    public void loadDashboard() {
        try {
            conn = koneksi.getConnection();

            try (Statement st = conn.createStatement()) {
                // Total judul + eksemplar
                try (ResultSet rs = st.executeQuery(SQL_JUDUL)) {
                    rs.next();
                    cardJudul.setData(String.valueOf(rs.getInt(1)), rs.getInt(2) + " eksemplar");
                }
                // Peminjam
                cardPeminjam.setData(String.valueOf(scalar(st, SQL_PEMINJAM)), "Siswa, guru & staf");
                // Sedang dipinjam + terlambat
                cardDipinjam.setData(String.valueOf(scalar(st, SQL_DIPINJAM)),
                        scalar(st, SQL_TERLAMBAT) + " terlambat");
                // Perlu tindakan
                cardTindakan.setData(String.valueOf(scalar(st, SQL_RUSAK)), "Buku rusak / hilang");

                // Tabel peminjaman terbaru
                modelPinjam.setRowCount(0);
                try (ResultSet rs = st.executeQuery(SQL_PINJAM_TERBARU)) {
                    while (rs.next()) {
                        modelPinjam.addRow(new Object[]{
                            rs.getString("no_pinjam"),
                            rs.getString("nama"),
                            rs.getString("buku"),
                            rs.getString("status_label")
                        });
                    }
                }

                // Tabel buku perlu tindakan
                modelTindak.setRowCount(0);
                try (ResultSet rs = st.executeQuery(SQL_BUKU_TINDAKAN)) {
                    while (rs.next()) {
                        modelTindak.addRow(new Object[]{
                            rs.getString("judul"),
                            rs.getString("rak"),
                            rs.getString("kondisi")
                        });
                    }
                }
                if (modelTindak.getRowCount() == 0) {
                    modelTindak.addRow(new Object[]{"Semua buku dalam kondisi baik", "", ""});
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal load dashboard: " + e.getMessage());
        }
    }

    private static int scalar(Statement st, String sql) throws SQLException {
        try (ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // =====================================================================
    //  Komponen kustom
    // =====================================================================

    /** Kartu statistik berwarna dengan sudut membulat. */
    private static class StatCard extends JPanel {
        private final Color color;
        private final JLabel lblCaption = new JLabel();
        private final JLabel lblValue   = new JLabel("0");
        private final JLabel lblSub     = new JLabel(" ");

        StatCard(Color color, String caption) {
            this.color = color;
            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(12, 16, 12, 16));

            lblCaption.setText(caption);
            lblCaption.setFont(new Font(FONT, Font.PLAIN, 11));
            lblValue.setFont(new Font(FONT, Font.BOLD, 26));
            lblSub.setFont(new Font(FONT, Font.PLAIN, 11));
            for (JLabel l : new JLabel[]{lblCaption, lblValue, lblSub}) {
                l.setForeground(Color.WHITE);
                l.setAlignmentX(LEFT_ALIGNMENT);
                add(l);
            }
        }

        void setData(String value, String sub) {
            lblValue.setText(value);
            lblSub.setText(sub);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Warna badge berdasarkan teks status/kondisi. */
    private static Color[] badgeColors(String s) {
        if (s == null) s = "";
        if (s.startsWith("Terlambat") || s.equals("Rusak berat") || s.equals("Hilang"))
            return new Color[]{new Color(0xFEE2E2), new Color(0x7F1D1D)};
        if (s.equals("Dikembalikan") || s.equals("Baik"))
            return new Color[]{new Color(0xD1FAE5), new Color(0x065F46)};
        if (s.equals("Dipinjam"))
            return new Color[]{new Color(0xFFEDD5), new Color(0x7C2D12)};
        if (s.equals("Rusak ringan"))
            return new Color[]{new Color(0xFEF3C7), new Color(0x78350F)};
        return new Color[]{new Color(0xDBEAFE), new Color(0x1E3A8A)};
    }

    /** Label berbentuk pil (badge). */
    private static class Pill extends JLabel {
        private Color bg = Color.LIGHT_GRAY;

        Pill() {
            setOpaque(false);
            setFont(new Font(FONT, Font.BOLD, 11));
            setBorder(new EmptyBorder(2, 9, 2, 9));
        }

        void setBadge(String text) {
            Color[] c = badgeColors(text);
            bg = c[0];
            setForeground(c[1]);
            setText(text);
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

    /** Renderer kolom status/kondisi: menampilkan Pill berwarna. */
    private static class BadgeRenderer extends JPanel implements TableCellRenderer {
        private final Pill pill = new Pill();

        BadgeRenderer() {
            super(new FlowLayout(FlowLayout.LEFT, 10, 4));
            setOpaque(true);
            add(pill);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                boolean focus, int row, int col) {
            String s = v == null ? "" : v.toString();
            pill.setVisible(!s.isEmpty());
            pill.setBadge(s);
            setBackground(sel ? C_SELECT : Color.WHITE);
            return this;
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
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
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jPanel4 = new javax.swing.JPanel();
        jLabel15 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jPanel5 = new javax.swing.JPanel();
        jLabel23 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabel32 = new javax.swing.JLabel();
        jPanel6 = new javax.swing.JPanel();
        jLabel28 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();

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
        nav9.setText("Dashboard");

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
        nav13.setText("Dashboard");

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
                .addContainerGap(528, Short.MAX_VALUE))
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

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "Nama Barang", "Stok", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.Integer.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane2.setViewportView(jTable2);

        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "No. Nota", "Pembeli", "Total", "Status"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane3.setViewportView(jTable3);

        jPanel3.setBackground(new java.awt.Color(51, 204, 255));
        jPanel3.setMaximumSize(new java.awt.Dimension(124, 90));
        jPanel3.setMinimumSize(new java.awt.Dimension(124, 90));

        jLabel5.setFont(new java.awt.Font("Baskerville Old Face", 0, 14)); // NOI18N
        jLabel5.setText("Total judul");

        jLabel6.setFont(new java.awt.Font("Baskerville Old Face", 0, 36)); // NOI18N
        jLabel6.setText("221");

        jLabel11.setFont(new java.awt.Font("Baskerville Old Face", 0, 14)); // NOI18N
        jLabel11.setText("12");

        jLabel13.setFont(new java.awt.Font("Baskerville Old Face", 0, 14)); // NOI18N
        jLabel13.setText("Eksamplar");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(jLabel6)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel11)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel13)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(jLabel13))
                .addContainerGap())
        );

        jPanel4.setBackground(new java.awt.Color(255, 255, 153));
        jPanel4.setMaximumSize(new java.awt.Dimension(155, 90));
        jPanel4.setMinimumSize(new java.awt.Dimension(155, 90));

        jLabel15.setFont(new java.awt.Font("Baskerville Old Face", 0, 14)); // NOI18N
        jLabel15.setText("Peminjam");

        jLabel17.setFont(new java.awt.Font("Baskerville Old Face", 0, 36)); // NOI18N
        jLabel17.setText("8");

        jLabel19.setFont(new java.awt.Font("Baskerville Old Face", 0, 14)); // NOI18N
        jLabel19.setText("Siswa, guru");

        jLabel21.setFont(new java.awt.Font("Baskerville Old Face", 0, 14)); // NOI18N
        jLabel21.setText("& staf");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel15)
                    .addComponent(jLabel17)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jLabel19)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel21)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel15)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel17)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(jLabel21))
                .addContainerGap())
        );

        jPanel5.setBackground(new java.awt.Color(255, 153, 153));
        jPanel5.setMaximumSize(new java.awt.Dimension(127, 90));
        jPanel5.setMinimumSize(new java.awt.Dimension(127, 90));

        jLabel23.setFont(new java.awt.Font("Baskerville Old Face", 0, 14)); // NOI18N
        jLabel23.setText("Sedang dipinjam");

        jLabel25.setFont(new java.awt.Font("Baskerville Old Face", 0, 36)); // NOI18N
        jLabel25.setText("Rp");

        jLabel26.setFont(new java.awt.Font("Baskerville Old Face", 0, 14)); // NOI18N
        jLabel26.setText("12");

        jLabel27.setFont(new java.awt.Font("Baskerville Old Face", 0, 14)); // NOI18N
        jLabel27.setText("Terlambat");

        jLabel32.setFont(new java.awt.Font("Baskerville Old Face", 0, 36)); // NOI18N
        jLabel32.setText("3");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel23)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel25)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel32))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addComponent(jLabel26)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel27)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel23)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel25)
                    .addComponent(jLabel32))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel26)
                    .addComponent(jLabel27))
                .addContainerGap())
        );

        jPanel6.setBackground(new java.awt.Color(153, 255, 153));
        jPanel6.setMaximumSize(new java.awt.Dimension(134, 90));
        jPanel6.setMinimumSize(new java.awt.Dimension(134, 90));

        jLabel28.setFont(new java.awt.Font("Baskerville Old Face", 0, 14)); // NOI18N
        jLabel28.setText("Perlu tindakan");

        jLabel29.setFont(new java.awt.Font("Baskerville Old Face", 0, 36)); // NOI18N
        jLabel29.setText("6");

        jLabel30.setFont(new java.awt.Font("Baskerville Old Face", 0, 14)); // NOI18N
        jLabel30.setText("Buku rusak/hilang");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel28)
                    .addComponent(jLabel29)
                    .addComponent(jLabel30))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel28)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel29)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel30)
                .addContainerGap())
        );

        jLabel16.setFont(new java.awt.Font("Baskerville Old Face", 0, 18)); // NOI18N
        jLabel16.setText("Peminjaman terbaru");

        jLabel18.setFont(new java.awt.Font("Baskerville Old Face", 0, 18)); // NOI18N
        jLabel18.setText("Buku perlu tindakan");

        javax.swing.GroupLayout mainContainLayout = new javax.swing.GroupLayout(mainContain);
        mainContain.setLayout(mainContainLayout);
        mainContainLayout.setHorizontalGroup(
            mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(mainContainLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 325, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(mainContainLayout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(mainContainLayout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGroup(mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(mainContainLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, mainContainLayout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 138, Short.MAX_VALUE)
                        .addGroup(mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, mainContainLayout.createSequentialGroup()
                                .addComponent(jLabel18, javax.swing.GroupLayout.PREFERRED_SIZE, 163, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(102, 102, 102)))))
                .addContainerGap())
        );
        mainContainLayout.setVerticalGroup(
            mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, mainContainLayout.createSequentialGroup()
                .addContainerGap()
                .addGroup(mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel5, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 174, Short.MAX_VALUE)
                .addGroup(mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel16, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel18, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(mainContainLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE))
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

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JPanel divNavbar;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTable jTable2;
    private javax.swing.JTable jTable3;
    private javax.swing.JPanel layout;
    private javax.swing.JPanel mainContain;
    private javax.swing.JLabel nav10;
    private javax.swing.JLabel nav11;
    private javax.swing.JLabel nav12;
    private javax.swing.JLabel nav13;
    private javax.swing.JLabel nav9;
    private javax.swing.JPanel navbar;
    // End of variables declaration//GEN-END:variables
}
