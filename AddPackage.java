package tourism;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * AddPackage — Admin can add new tour packages to the catalogue.
 */
public class AddPackage extends JFrame implements ActionListener {

    private JTextField tfName, tfDuration, tfCost;
    private JTextArea  taInclusions;
    private JButton    btnAdd, btnClear, btnClose;

    private static final Color PANEL  = new Color(0x1C3A4A);
    private static final Color ACCENT = new Color(0x00D4FF);
    private static final Color BG     = new Color(0x0F2027);

    public AddPackage() {
        setTitle("Tourismo – Add Tour Package");
        setSize(560, 480);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(null);
        root.setBackground(PANEL);

        // Header
        JPanel header = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0,0,new Color(0x0F3460),getWidth(),0,new Color(0x2C5364)));
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        header.setLayout(null); header.setBounds(0,0,560,65);
        JLabel t = new JLabel("Add New Tour Package", SwingConstants.CENTER);
        t.setFont(new Font("Segoe UI", Font.BOLD, 20)); t.setForeground(ACCENT); t.setBounds(0,15,560,35);
        header.add(t); root.add(header);

        int y = 85, gap = 56;

        root.add(lbl("Package Name *", 60, y));
        tfName = field(60, y+20, 440, 34); root.add(tfName); y += gap;

        root.add(lbl("Duration (e.g. 5 Days / 4 Nights) *", 60, y));
        tfDuration = field(60, y+20, 440, 34); root.add(tfDuration); y += gap;

        root.add(lbl("Cost Per Head (₹) *", 60, y));
        tfCost = field(60, y+20, 200, 34); root.add(tfCost); y += gap;

        root.add(lbl("Inclusions * (e.g. Hotel, Meals, Transport, Guide)", 60, y));
        taInclusions = new JTextArea(3, 30);
        taInclusions.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        taInclusions.setForeground(Color.WHITE);
        taInclusions.setBackground(new Color(0x0F2A3A));
        taInclusions.setCaretColor(ACCENT);
        taInclusions.setLineWrap(true);
        taInclusions.setWrapStyleWord(true);
        JScrollPane sp = new JScrollPane(taInclusions);
        sp.setBorder(new LineBorder(ACCENT, 1, true));
        sp.setBounds(60, y+20, 440, 70); root.add(sp); y += 100;

        btnAdd   = btn("Add Package",ACCENT,BG,60,y+5,180);  btnAdd.addActionListener(this);   root.add(btnAdd);
        btnClear = btn("Clear",new Color(0x2A4A3A),Color.WHITE,260,y+5,120); btnClear.addActionListener(this); root.add(btnClear);
        btnClose = btn("Close",new Color(0x3A2040),Color.WHITE,400,y+5,100); btnClose.addActionListener(this); root.add(btnClose);

        setContentPane(root);
        setVisible(true);
    }

    private JLabel lbl(String text, int x, int y) {
        JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI",Font.BOLD,12));
        l.setForeground(new Color(0xCCCCCC)); l.setBounds(x,y,440,18); return l;
    }

    private JTextField field(int x, int y, int w, int h) {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI",Font.PLAIN,13)); tf.setForeground(Color.WHITE);
        tf.setBackground(new Color(0x0F2A3A)); tf.setCaretColor(ACCENT);
        tf.setBorder(BorderFactory.createCompoundBorder(new LineBorder(ACCENT,1,true),new EmptyBorder(2,8,2,8)));
        tf.setBounds(x,y,w,h); return tf;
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

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == btnClose) { dispose(); return; }
        if (e.getSource() == btnClear) { tfName.setText(""); tfDuration.setText(""); tfCost.setText(""); taInclusions.setText(""); return; }

        String name = tfName.getText().trim();
        String dur  = tfDuration.getText().trim();
        String cost = tfCost.getText().trim();
        String inc  = taInclusions.getText().trim();

        if (name.isEmpty()||dur.isEmpty()||cost.isEmpty()||inc.isEmpty()) {
            JOptionPane.showMessageDialog(this,"All fields are required.","Validation",JOptionPane.WARNING_MESSAGE); return;
        }
        try {
            double c = Double.parseDouble(cost);
            Conn conn = new Conn();
            conn.s.executeUpdate("INSERT INTO Tour_Packages(name,duration,cost_per_head,inclusions) VALUES('"+name+"','"+dur+"',"+c+",'"+inc+"')");
            JOptionPane.showMessageDialog(this,"Package added successfully!","Success",JOptionPane.INFORMATION_MESSAGE);
            tfName.setText(""); tfDuration.setText(""); tfCost.setText(""); taInclusions.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,"Cost must be a valid number.","Invalid Input",JOptionPane.ERROR_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,"DB Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }
}
