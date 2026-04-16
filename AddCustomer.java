package tourism;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * Add Customer — form to insert a new customer record into the DB.
 */
public class AddCustomer extends JFrame implements ActionListener {

    private JTextField tfName, tfIdNumber, tfPhone, tfEmail, tfAddress;
    private JComboBox<String> cbIdType, cbGender, cbCountry;
    private JButton btnAdd, btnClear, btnClose;

    private static final Color BG     = new Color(0x0F2027);
    private static final Color PANEL  = new Color(0x1C3A4A);
    private static final Color ACCENT = new Color(0x00D4FF);

    private static final String[] ID_TYPES = {
        "Aadhaar Card", "Passport", "Voter ID", "Driving Licence", "PAN Card"
    };
    private static final String[] GENDERS  = {"Male", "Female", "Other"};
    private static final String[] COUNTRIES = {
        "India", "USA", "UK", "UAE", "Canada", "Australia", "Germany",
        "France", "Japan", "Singapore", "Other"
    };

    public AddCustomer() {
        setTitle("Tourismo – Add Customer");
        setSize(620, 600);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = buildRoot("Add New Customer");

        int y = 80, gap = 58;

        tfName     = row(root, "Full Name *",          75, y,       470, 36); y += gap;
        cbIdType   = combo(root, "ID Proof Type *",    75, y,       220, 36, ID_TYPES); y += gap;
        tfIdNumber = row(root, "ID Number *",          75, y,       470, 36); y += gap;

        JLabel gl = lbl("Gender *", 75, y); root.add(gl);
        cbGender   = new JComboBox<>(GENDERS);
        styleCombo(cbGender, 75, y + 20, 220, 34);
        root.add(cbGender);

        JLabel cl = lbl("Country *", 320, y); root.add(cl);
        cbCountry  = new JComboBox<>(COUNTRIES);
        styleCombo(cbCountry, 320, y + 20, 225, 34);
        root.add(cbCountry);
        y += gap;

        tfAddress  = row(root, "Address *",            75, y,       470, 36); y += gap;
        tfPhone    = row(root, "Phone Number *",       75, y,       220, 36);

        JLabel el = lbl("Email Address *", 320, y); root.add(el);
        JTextField tfE = field(320, y + 20, 225, 36); root.add(tfE);
        tfEmail = tfE;
        y += gap;

        // Buttons
        btnAdd   = btn("Add Customer", ACCENT,                  BG,                75, y + 10, 180);
        btnClear = btn("Clear Form",   new Color(0x2A5A4A),     Color.WHITE,       270, y + 10, 140);
        btnClose = btn("Close",        new Color(0x3A2040),     Color.WHITE,       425, y + 10, 120);
        for (JButton b : new JButton[]{btnAdd, btnClear, btnClose}) {
            b.addActionListener(this);
            root.add(b);
        }

        setContentPane(root);
        setVisible(true);
    }

    // ------- helpers -------------------------------------------------------
    private JPanel buildRoot(String title) {
        JPanel p = new JPanel(null);
        p.setBackground(PANEL);

        JPanel header = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0,0,new Color(0x0F3460),getWidth(),0,new Color(0x2C5364)));
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        header.setLayout(null);
        header.setBounds(0, 0, 620, 65);
        JLabel t = new JLabel(title, SwingConstants.CENTER);
        t.setFont(new Font("Segoe UI", Font.BOLD, 20));
        t.setForeground(ACCENT);
        t.setBounds(0, 15, 620, 35);
        header.add(t);
        p.add(header);
        return p;
    }

    private JTextField row(JPanel p, String label, int x, int y, int w, int h) {
        p.add(lbl(label, x, y));
        JTextField tf = field(x, y + 20, w, h);
        p.add(tf);
        return tf;
    }

    private JComboBox<String> combo(JPanel p, String label, int x, int y, int w, int h, String[] items) {
        p.add(lbl(label, x, y));
        JComboBox<String> cb = new JComboBox<>(items);
        styleCombo(cb, x, y + 20, w, h);
        p.add(cb);
        return cb;
    }

    private JLabel lbl(String text, int x, int y) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        l.setForeground(new Color(0xCCCCCC));
        l.setBounds(x, y, 320, 18);
        return l;
    }

    private JTextField field(int x, int y, int w, int h) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setForeground(Color.WHITE);
        tf.setBackground(new Color(0x0F2A3A));
        tf.setCaretColor(ACCENT);
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(ACCENT, 1, true), new EmptyBorder(2, 8, 2, 8)));
        tf.setBounds(x, y, w, h);
        return tf;
    }

    private void styleCombo(JComboBox<?> cb, int x, int y, int w, int h) {
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBackground(new Color(0x0F2A3A));
        cb.setForeground(Color.WHITE);
        cb.setBorder(new LineBorder(ACCENT, 1, true));
        cb.setBounds(x, y, w, h);
    }

    private JButton btn(String text, Color bg, Color fg, int x, int y, int w) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.setColor(fg);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                        (getHeight()+fm.getAscent()-fm.getDescent())/2);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBounds(x, y, w, 38);
        return b;
    }

    // ------- logic ---------------------------------------------------------
    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnClose) { dispose(); return; }
        if (e.getSource() == btnClear) { clearForm(); return; }

        // Validate
        String name   = tfName.getText().trim();
        String idN    = tfIdNumber.getText().trim();
        String phone  = tfPhone.getText().trim();
        String email  = tfEmail.getText().trim();
        String addr   = tfAddress.getText().trim();
        String idT    = (String) cbIdType.getSelectedItem();
        String gender = (String) cbGender.getSelectedItem();
        String country= (String) cbCountry.getSelectedItem();

        if (name.isEmpty() || idN.isEmpty() || phone.isEmpty() || email.isEmpty() || addr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields marked * are required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Conn c = new Conn();
            String sql = "INSERT INTO Customer VALUES('" + name + "','" + idT + "','" + idN + "','" +
                    gender + "','" + country + "','" + addr + "','" + phone + "','" + email + "')";
            c.s.executeUpdate(sql);
            JOptionPane.showMessageDialog(this, "Customer added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
        } catch (SQLIntegrityConstraintViolationException ex) {
            JOptionPane.showMessageDialog(this,
                    "Duplicate entry: A customer with this ID, phone or email already exists.",
                    "Duplicate", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "DB Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        tfName.setText(""); tfIdNumber.setText(""); tfPhone.setText("");
        tfEmail.setText(""); tfAddress.setText("");
        cbIdType.setSelectedIndex(0); cbGender.setSelectedIndex(0); cbCountry.setSelectedIndex(0);
    }
}
