package tourism;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * BookPackage — Book a tour with dynamic cost calculation.
 * Loads package list from DB, calculates total = persons × cost_per_head.
 */
public class BookPackage extends JFrame implements ActionListener {

    private JTextField       tfCustomerId, tfPersons, tfTotalCost;
    private JComboBox<String> cbPackage;
    private JLabel           lblPackageInfo;
    private JButton          btnCalculate, btnBook, btnClose;

    private double       costPerHead  = 0;
    private String[]     packageNames;
    private double[]     packageCosts;

    private static final Color PANEL  = new Color(0x1C3A4A);
    private static final Color ACCENT = new Color(0x00D4FF);
    private static final Color BG     = new Color(0x0F2027);
    private static final Color GREEN  = new Color(0x00FF88);

    public BookPackage() {
        setTitle("Tourismo – Book a Tour");
        setSize(580, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(null);
        root.setBackground(PANEL);
        root.add(header("Book a Tour Package"));

        // Load packages from DB
        loadPackages();

        int y = 85, gap = 56;

        // Customer ID
        root.add(lbl("Customer ID Number *", 60, y));
        tfCustomerId = field(60, y+20, 450, 34); root.add(tfCustomerId); y += gap;

        // Package selector
        root.add(lbl("Select Tour Package *", 60, y));
        cbPackage = new JComboBox<>(packageNames);
        styleCombo(cbPackage, 60, y+20, 450, 34);
        cbPackage.addActionListener(this);
        root.add(cbPackage); y += gap;

        // Package info strip
        lblPackageInfo = new JLabel("  ℹ Duration & inclusions will appear here");
        lblPackageInfo.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblPackageInfo.setForeground(new Color(0xAAAAAA));
        lblPackageInfo.setBackground(new Color(0x0F2A3A));
        lblPackageInfo.setOpaque(true);
        lblPackageInfo.setBorder(new EmptyBorder(4, 10, 4, 10));
        lblPackageInfo.setBounds(60, y-10, 450, 28); root.add(lblPackageInfo);
        y += 34;

        // Persons
        root.add(lbl("Number of Persons *", 60, y));
        tfPersons = field(60, y+20, 200, 34); root.add(tfPersons);

        btnCalculate = btn("Calculate Cost", new Color(0x1A5A3A), GREEN, 275, y+20, 160);
        btnCalculate.addActionListener(this); root.add(btnCalculate);
        y += gap;

        // Total cost
        root.add(lbl("Total Cost (₹)", 60, y));
        tfTotalCost = field(60, y+20, 450, 38);
        tfTotalCost.setEditable(false);
        tfTotalCost.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tfTotalCost.setForeground(GREEN);
        root.add(tfTotalCost); y += 65;

        // Buttons
        btnBook  = btn("Confirm Booking", ACCENT, BG, 60, y, 200);  btnBook.addActionListener(this);  root.add(btnBook);
        btnClose = btn("Close",  new Color(0x3A2040), Color.WHITE, 430, y, 90); btnClose.addActionListener(this); root.add(btnClose);

        // Init package info for first item
        updatePackageInfo(0);

        setContentPane(root);
        setVisible(true);
    }

    // ---------------------------------------------------------------- DB
    private void loadPackages() {
        java.util.List<String> names = new java.util.ArrayList<>();
        java.util.List<Double> costs = new java.util.ArrayList<>();
        try {
            Conn c = new Conn();
            ResultSet rs = c.s.executeQuery("SELECT name, cost_per_head FROM Tour_Packages ORDER BY package_id");
            while (rs.next()) {
                names.add(rs.getString("name"));
                costs.add(rs.getDouble("cost_per_head"));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        packageNames = names.toArray(new String[0]);
        packageCosts = costs.stream().mapToDouble(Double::doubleValue).toArray();
        if (packageNames.length == 0) {
            packageNames = new String[]{"No packages available"};
            packageCosts = new double[]{0};
        }
    }

    private void updatePackageInfo(int idx) {
        if (packageCosts.length == 0 || idx < 0) return;
        costPerHead = packageCosts[idx];
        try {
            Conn c = new Conn();
            ResultSet rs = c.s.executeQuery(
                "SELECT duration, inclusions FROM Tour_Packages WHERE name='" + packageNames[idx] + "'");
            if (rs.next()) {
                lblPackageInfo.setText("  ⏱ " + rs.getString("duration") + "  |  ✔ " + rs.getString("inclusions"));
            }
        } catch (SQLException ex) { /* silent */ }
    }

    // ---------------------------------------------------------------- helpers
    private JPanel header(String title) {
        JPanel h = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0,0,new Color(0x0F3460),getWidth(),0,new Color(0x2C5364)));
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        h.setLayout(null); h.setBounds(0,0,580,65);
        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(new Font("Segoe UI",Font.BOLD,20)); t.setForeground(ACCENT); t.setBounds(0,15,580,35); h.add(t);
        return h;
    }

    private JLabel lbl(String text, int x, int y) {
        JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI",Font.BOLD,12));
        l.setForeground(new Color(0xCCCCCC)); l.setBounds(x,y,360,18); return l;
    }

    private JTextField field(int x, int y, int w, int h) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI",Font.PLAIN,13)); tf.setForeground(Color.WHITE);
        tf.setBackground(new Color(0x0F2A3A)); tf.setCaretColor(ACCENT);
        tf.setBorder(BorderFactory.createCompoundBorder(new LineBorder(ACCENT,1,true),new EmptyBorder(2,8,2,8)));
        tf.setBounds(x,y,w,h); return tf;
    }

    private void styleCombo(JComboBox<?> cb, int x, int y, int w, int h) {
        cb.setFont(new Font("Segoe UI",Font.PLAIN,13));
        cb.setBackground(new Color(0x0F2A3A)); cb.setForeground(Color.WHITE);
        cb.setBorder(new LineBorder(ACCENT,1,true)); cb.setBounds(x,y,w,h);
    }

    private JButton btn(String text, Color bg, Color fg, int x, int y, int w) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover()?bg.brighter():bg);
                g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
                g2.setColor(fg); g2.setFont(getFont()); FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        b.setFont(new Font("Segoe UI",Font.BOLD,13));
        b.setFocusPainted(false); b.setBorderPainted(false); b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.setBounds(x,y,w,38); return b;
    }

    // ---------------------------------------------------------------- logic
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnClose) { dispose(); return; }

        if (e.getSource() == cbPackage) {
            updatePackageInfo(cbPackage.getSelectedIndex());
            tfTotalCost.setText("");
            return;
        }

        if (e.getSource() == btnCalculate) {
            String persStr = tfPersons.getText().trim();
            if (persStr.isEmpty()) {
                JOptionPane.showMessageDialog(this,"Enter number of persons.","Validation",JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                int pers = Integer.parseInt(persStr);
                if (pers <= 0) throw new NumberFormatException();
                double total = pers * costPerHead;
                tfTotalCost.setText(String.format("₹ %,.2f", total));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,"Enter a valid positive number of persons.","Invalid",JOptionPane.ERROR_MESSAGE);
            }
        }

        if (e.getSource() == btnBook) {
            String custId    = tfCustomerId.getText().trim();
            String pkgName   = (String) cbPackage.getSelectedItem();
            String persStr   = tfPersons.getText().trim();
            String totalStr  = tfTotalCost.getText().trim();

            if (custId.isEmpty() || persStr.isEmpty() || totalStr.isEmpty()) {
                JOptionPane.showMessageDialog(this,"Please fill all fields and calculate cost first.","Validation",JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                // Verify customer exists
                Conn c = new Conn();
                ResultSet rs = c.s.executeQuery("SELECT name FROM Customer WHERE id_number='"+custId+"'");
                if (!rs.next()) {
                    JOptionPane.showMessageDialog(this,"No customer found with ID: "+custId,"Not Found",JOptionPane.ERROR_MESSAGE);
                    return;
                }
                String custName = rs.getString("name");
                int    pers     = Integer.parseInt(persStr);
                double total    = pers * costPerHead;

                int confirm = JOptionPane.showConfirmDialog(this,
                    "Confirm booking for:\nCustomer: "+custName+"\nPackage: "+pkgName+
                    "\nPersons: "+pers+"\nTotal: ₹"+String.format("%,.2f",total),
                    "Confirm Booking", JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    c.s.executeUpdate("INSERT INTO Bookings(customer_id,package_name,number_of_persons,total_price,status) VALUES('"
                        +custId+"','"+pkgName+"',"+pers+","+total+",'Confirmed')");
                    JOptionPane.showMessageDialog(this,"Booking confirmed successfully! 🎉","Booking Confirmed",JOptionPane.INFORMATION_MESSAGE);
                    tfCustomerId.setText(""); tfPersons.setText(""); tfTotalCost.setText("");
                }
            } catch (SQLException | NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,"Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
