package tourism;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/** Change password for the currently logged-in user. */
public class ChangePassword extends JFrame implements ActionListener {

    private final String username;
    private JPasswordField tfOld, tfNew, tfConfirm;
    private JButton btnChange, btnClose;

    private static final Color PANEL  = new Color(0x1C3A4A);
    private static final Color ACCENT = new Color(0x00D4FF);
    private static final Color BG     = new Color(0x0F2027);

    public ChangePassword(String username) {
        this.username = username;
        setTitle("Tourismo – Change Password");
        setSize(460, 360);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(null);
        root.setBackground(PANEL);

        JPanel header = new JPanel(){@Override protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g;
            g2.setPaint(new GradientPaint(0,0,new Color(0x0F3460),getWidth(),0,new Color(0x2C5364)));
            g2.fillRect(0,0,getWidth(),getHeight());
        }};
        header.setLayout(null); header.setBounds(0,0,460,65);
        JLabel t=new JLabel("Change Password",SwingConstants.CENTER);
        t.setFont(new Font("Segoe UI",Font.BOLD,20)); t.setForeground(ACCENT); t.setBounds(0,15,460,35); header.add(t);
        root.add(header);

        int y=85, gap=55;

        root.add(lbl("Current Password:", 60, y));
        tfOld=pass(60,y+20,340,34); root.add(tfOld); y+=gap;

        root.add(lbl("New Password:", 60, y));
        tfNew=pass(60,y+20,340,34); root.add(tfNew); y+=gap;

        root.add(lbl("Confirm New Password:", 60, y));
        tfConfirm=pass(60,y+20,340,34); root.add(tfConfirm); y+=gap;

        btnChange=btn("Update Password", ACCENT, BG, 60, y, 200);
        btnChange.addActionListener(this); root.add(btnChange);
        btnClose =btn("Cancel", new Color(0x3A2040), Color.WHITE, 275, y, 120);
        btnClose.addActionListener(this); root.add(btnClose);

        setContentPane(root);
        setVisible(true);
    }

    private JLabel lbl(String text,int x,int y){
        JLabel l=new JLabel(text); l.setFont(new Font("Segoe UI",Font.BOLD,12));
        l.setForeground(new Color(0xCCCCCC)); l.setBounds(x,y,300,18); return l;
    }

    private JPasswordField pass(int x,int y,int w,int h){
        JPasswordField p=new JPasswordField();
        p.setFont(new Font("Segoe UI",Font.PLAIN,13)); p.setForeground(Color.WHITE);
        p.setBackground(new Color(0x0F2A3A)); p.setCaretColor(ACCENT);
        p.setBorder(BorderFactory.createCompoundBorder(new LineBorder(ACCENT,1,true),new EmptyBorder(2,8,2,8)));
        p.setBounds(x,y,w,h); return p;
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
        String old  =new String(tfOld.getPassword()).trim();
        String nw   =new String(tfNew.getPassword()).trim();
        String conf =new String(tfConfirm.getPassword()).trim();
        if(old.isEmpty()||nw.isEmpty()){JOptionPane.showMessageDialog(this,"All fields required.","Validation",JOptionPane.WARNING_MESSAGE);return;}
        if(!nw.equals(conf)){JOptionPane.showMessageDialog(this,"New passwords do not match.","Mismatch",JOptionPane.ERROR_MESSAGE);return;}
        try{
            Conn c=new Conn();
            ResultSet rs=c.s.executeQuery("SELECT username FROM Account WHERE username='"+username+"' AND password='"+old+"'");
            if(!rs.next()){JOptionPane.showMessageDialog(this,"Current password is incorrect.","Error",JOptionPane.ERROR_MESSAGE);return;}
            c.s.executeUpdate("UPDATE Account SET password='"+nw+"' WHERE username='"+username+"'");
            JOptionPane.showMessageDialog(this,"Password changed successfully!","Success",JOptionPane.INFORMATION_MESSAGE);
            dispose();
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this,"DB Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }
}
