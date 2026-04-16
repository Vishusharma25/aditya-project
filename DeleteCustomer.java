package tourism;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * Delete Customer — confirm with JOptionPane before removing.
 */
public class DeleteCustomer extends JFrame implements ActionListener {

    private JTextField tfId;
    private JButton btnDelete, btnClose;

    private static final Color PANEL  = new Color(0x1C3A4A);
    private static final Color ACCENT = new Color(0x00D4FF);
    private static final Color BG     = new Color(0x0F2027);
    private static final Color RED    = new Color(0xC0392B);

    public DeleteCustomer() {
        setTitle("Tourismo – Delete Customer");
        setSize(480, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(null);
        root.setBackground(PANEL);

        // Header
        JPanel header = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0,0,new Color(0x3D0000),getWidth(),0,new Color(0x600000)));
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        header.setLayout(null); header.setBounds(0, 0, 480, 65);
        JLabel t = new JLabel("Delete Customer", SwingConstants.CENTER);
        t.setFont(new Font("Segoe UI", Font.BOLD, 20));
        t.setForeground(new Color(0xFF6B6B));
        t.setBounds(0, 15, 480, 35); header.add(t);
        root.add(header);

        // Warning
        JLabel warn = new JLabel("⚠  This action cannot be undone. All bookings will also be removed.", SwingConstants.CENTER);
        warn.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        warn.setForeground(new Color(0xFFAA00));
        warn.setBounds(10, 78, 460, 18); root.add(warn);

        JLabel lbl = new JLabel("Enter Customer ID Number to delete:");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lbl.setForeground(new Color(0xCCCCCC));
        lbl.setBounds(60, 115, 300, 20); root.add(lbl);

        tfId = new JTextField();
        tfId.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tfId.setForeground(Color.WHITE);
        tfId.setBackground(new Color(0x0F2A3A));
        tfId.setCaretColor(ACCENT);
        tfId.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(0xFF6B6B), 1, true), new EmptyBorder(2, 8, 2, 8)));
        tfId.setBounds(60, 140, 360, 36); root.add(tfId);

        btnDelete = roundBtn("Delete Customer", RED, Color.WHITE, 60, 210, 200);
        btnDelete.addActionListener(this); root.add(btnDelete);
        btnClose  = roundBtn("Cancel",          new Color(0x2A3A4A), Color.WHITE, 275, 210, 145);
        btnClose.addActionListener(this); root.add(btnClose);

        setContentPane(root);
        setVisible(true);
    }

    private JButton roundBtn(String text, Color bg, Color fg, int x, int y, int w) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
                g2.setColor(fg);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false); b.setBorderPainted(false); b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBounds(x, y, w, 38);
        return b;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnClose) { dispose(); return; }

        String id = tfId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a Customer ID.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            Conn c = new Conn();
            ResultSet rs = c.s.executeQuery("SELECT name FROM Customer WHERE id_number='" + id + "'");
            if (!rs.next()) {
                JOptionPane.showMessageDialog(this, "No customer found with ID: " + id, "Not Found", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String name = rs.getString("name");
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to permanently delete customer:\n" + name + " (ID: " + id + ")?",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                c.s.executeUpdate("DELETE FROM Customer WHERE id_number='" + id + "'");
                JOptionPane.showMessageDialog(this, "Customer deleted successfully.", "Deleted", JOptionPane.INFORMATION_MESSAGE);
                tfId.setText("");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
