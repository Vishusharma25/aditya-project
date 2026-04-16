package tourism;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * CheckPackage — Browse available tour packages in a beautiful card-table layout.
 */
public class CheckPackage extends JFrame implements ActionListener {

    private JTable table;
    private DefaultTableModel model;
    private JButton btnClose, btnRefresh;

    private static final Color BG     = new Color(0x0D1B2A);
    private static final Color PANEL  = new Color(0x1C3A4A);
    private static final Color ACCENT = new Color(0x00D4FF);
    private static final Color TABLE_HDR = new Color(0x0F3460);
    private static final Color TABLE_ROW = new Color(0x162840);
    private static final Color TABLE_ALT = new Color(0x1A3050);

    public CheckPackage() {
        setTitle("Tourismo – Browse Tour Packages");
        setSize(1000, 600);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PANEL);

        // Header
        JPanel header = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0,0,new Color(0x0F3460),getWidth(),0,new Color(0x2C5364)));
                g2.fillRect(0,0,getWidth(),getHeight());
                // Globe icon
                g2.setColor(ACCENT);
                g2.setStroke(new BasicStroke(2f));
                g2.drawOval(888, 12, 50, 50);
                g2.drawLine(913, 12, 913, 62);
                g2.drawLine(888, 37, 938, 37);
            }
        };
        header.setLayout(null); header.setPreferredSize(new Dimension(1000, 80));
        JLabel title = new JLabel("Available Tour Packages", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(ACCENT);
        title.setBounds(0, 18, 1000, 40);
        header.add(title);
        JLabel sub = new JLabel("Explore our curated selection of domestic & international destinations", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(new Color(0xAAAAAA));
        sub.setBounds(0, 55, 1000, 20);
        header.add(sub);
        root.add(header, BorderLayout.NORTH);

        // Toolbar
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 8));
        toolbar.setBackground(new Color(0x14283C));
        toolbar.setBorder(new MatteBorder(0, 0, 1, 0, ACCENT));
        btnRefresh = toolBtn("↻ Refresh"); btnRefresh.addActionListener(this); toolbar.add(btnRefresh);
        btnClose   = toolBtn("✕ Close");   btnClose.addActionListener(this);   toolbar.add(btnClose);

        // Table
        String[] cols = {"#", "Package Name", "Duration", "Cost/Head (₹)", "Inclusions"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        styleTable();

        // Col widths
        table.getColumnModel().getColumn(0).setPreferredWidth(35);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(2).setPreferredWidth(145);
        table.getColumnModel().getColumn(3).setPreferredWidth(120);
        table.getColumnModel().getColumn(4).setPreferredWidth(450);

        JScrollPane sp = new JScrollPane(table);
        sp.getViewport().setBackground(TABLE_ROW);
        sp.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(PANEL);
        center.add(toolbar, BorderLayout.NORTH);
        center.add(sp,      BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);

        loadData();
        setContentPane(root);
        setVisible(true);
    }

    private void loadData() {
        model.setRowCount(0);
        try {
            Conn c = new Conn();
            ResultSet rs = c.s.executeQuery("SELECT * FROM Tour_Packages ORDER BY package_id");
            int idx = 1;
            while (rs.next()) {
                model.addRow(new Object[]{
                    idx++,
                    rs.getString("name"),
                    rs.getString("duration"),
                    String.format("₹%,.0f", rs.getDouble("cost_per_head")),
                    rs.getString("inclusions")
                });
            }
            if (model.getRowCount() == 0)
                model.addRow(new Object[]{"—", "No packages found", "", "", ""});
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void styleTable() {
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setForeground(Color.WHITE);
        table.setBackground(TABLE_ROW);
        table.setSelectionBackground(new Color(0x1A5080));
        table.setSelectionForeground(Color.WHITE);
        table.setRowHeight(36);
        table.setGridColor(new Color(0x2A4560));
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);

        JTableHeader hdr = table.getTableHeader();
        hdr.setFont(new Font("Segoe UI", Font.BOLD, 13));
        hdr.setForeground(ACCENT);
        hdr.setBackground(TABLE_HDR);
        hdr.setBorder(new MatteBorder(0, 0, 2, 0, ACCENT));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setForeground(col == 3 ? new Color(0x00FF88) : Color.WHITE);
                if (!sel) setBackground(row % 2 == 0 ? TABLE_ROW : TABLE_ALT);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return this;
            }
        });
    }

    private JButton toolBtn(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(0x1A4060));
        b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(6, 14, 6, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnClose)   dispose();
        if (e.getSource() == btnRefresh) loadData();
    }
}
