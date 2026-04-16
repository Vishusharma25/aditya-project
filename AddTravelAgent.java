package tourism;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * AddTravelAgent — form to register a new travel agent / staff member.
 */
public class AddTravelAgent extends JFrame implements ActionListener {

    private JTextField tfEmpId, tfName, tfDept, tfPhone, tfEmail, tfSalary;
    private JButton btnAdd, btnClear, btnClose;

    private static final Color PANEL  = new Color(0x1C3A4A);
    private static final Color ACCENT = new Color(0x00D4FF);
    private static final Color BG     = new Color(0x0F2027);

    public AddTravelAgent() {
        setTitle("Tourismo – Add Travel Agent");
        setSize(580, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(null);
        root.setBackground(PANEL);
        root.add(header("Register Travel Agent"));

        int y = 85, gap = 56;

        root.add(lbl("Employee ID *",             60, y));
        tfEmpId  = field(60, y+20, 220, 34); root.add(tfEmpId);
        root.add(lbl("Full Name *",               310, y));
        tfName   = field(310, y+20, 210, 34); root.add(tfName); y += gap;

        root.add(lbl("Department *",              60, y));
        tfDept   = field(60, y+20, 460, 34); root.add(tfDept); y += gap;

        root.add(lbl("Phone *",                   60, y));
        tfPhone  = field(60, y+20, 210, 34); root.add(tfPhone);
        root.add(lbl("Email *",                   310, y));
        tfEmail  = field(310, y+20, 210, 34); root.add(tfEmail); y += gap;

        root.add(lbl("Monthly Salary (₹) *",      60, y));
        tfSalary = field(60, y+20, 210, 34); root.add(tfSalary); y += gap + 5;

        btnAdd   = btn("Add Agent",  ACCENT,               BG,         60, y, 180);
        btnClear = btn("Clear",      new Color(0x2A4A3A),  Color.WHITE, 260, y, 120);
        btnClose = btn("Close",      new Color(0x3A2040),  Color.WHITE, 400, y, 120);
        for(JButton b : new JButton[]{btnAdd,btnClear,btnClose}){ b.addActionListener(this); root.add(b); }

        setContentPane(root);
        setVisible(true);
    }

    private JPanel header(String title){
        JPanel h = new JPanel(){@Override protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g;
            g2.setPaint(new GradientPaint(0,0,new Color(0x0F3460),getWidth(),0,new Color(0x2C5364)));
            g2.fillRect(0,0,getWidth(),getHeight());
        }};
        h.setLayout(null); h.setBounds(0,0,580,65);
        JLabel t=new JLabel(title,SwingConstants.CENTER);
        t.setFont(new Font("Segoe UI",Font.BOLD,20)); t.setForeground(ACCENT); t.setBounds(0,15,580,35); h.add(t);
        return h;
    }

    private JLabel lbl(String text,int x,int y){
        JLabel l=new JLabel(text); l.setFont(new Font("Segoe UI",Font.BOLD,12));
        l.setForeground(new Color(0xCCCCCC)); l.setBounds(x,y,260,18); return l;
    }

    private JTextField field(int x,int y,int w,int h){
        JTextField tf=new JTextField();
        tf.setFont(new Font("Segoe UI",Font.PLAIN,13)); tf.setForeground(Color.WHITE);
        tf.setBackground(new Color(0x0F2A3A)); tf.setCaretColor(ACCENT);
        tf.setBorder(BorderFactory.createCompoundBorder(new LineBorder(ACCENT,1,true),new EmptyBorder(2,8,2,8)));
        tf.setBounds(x,y,w,h); return tf;
    }

    private JButton btn(String text,Color bg,Color fg,int x,int y,int w){
        JButton b=new JButton(text){@Override protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isRollover()?bg.brighter():bg);
            g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
            g2.setColor(fg); g2.setFont(getFont()); FontMetrics fm=g2.getFontMetrics();
            g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);
        }};
        b.setFont(new Font("Segoe UI",Font.BOLD,13));
        b.setFocusPainted(false); b.setBorderPainted(false); b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.setBounds(x,y,w,38); return b;
    }

    @Override
    public void actionPerformed(ActionEvent e){
        if(e.getSource()==btnClose){dispose();return;}
        if(e.getSource()==btnClear){tfEmpId.setText("");tfName.setText("");tfDept.setText("");tfPhone.setText("");tfEmail.setText("");tfSalary.setText("");return;}
        String id    =tfEmpId.getText().trim();
        String name  =tfName.getText().trim();
        String dept  =tfDept.getText().trim();
        String phone =tfPhone.getText().trim();
        String email =tfEmail.getText().trim();
        String sal   =tfSalary.getText().trim();
        if(id.isEmpty()||name.isEmpty()||dept.isEmpty()||phone.isEmpty()||email.isEmpty()||sal.isEmpty()){
            JOptionPane.showMessageDialog(this,"All fields are required.","Validation",JOptionPane.WARNING_MESSAGE);return;
        }
        try{
            double salary=Double.parseDouble(sal);
            Conn c=new Conn();
            c.s.executeUpdate("INSERT INTO Travel_Agent VALUES('"+id+"','"+name+"','"+dept+"','"+phone+"','"+email+"',"+salary+")");
            JOptionPane.showMessageDialog(this,"Travel agent added successfully!","Success",JOptionPane.INFORMATION_MESSAGE);
            tfEmpId.setText("");tfName.setText("");tfDept.setText("");tfPhone.setText("");tfEmail.setText("");tfSalary.setText("");
        }catch(NumberFormatException ex){
            JOptionPane.showMessageDialog(this,"Salary must be a valid number.","Invalid",JOptionPane.ERROR_MESSAGE);
        }catch(SQLIntegrityConstraintViolationException ex){
            JOptionPane.showMessageDialog(this,"Employee ID already exists.","Duplicate",JOptionPane.ERROR_MESSAGE);
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this,"DB Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }
}
