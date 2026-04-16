package tourism;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDate;

public class AgentAttendance extends JFrame implements ActionListener {
    private JComboBox<String> cbEmpId, cbFirst, cbSecond;
    private JTextField tfDate;
    private JButton btnSubmit, btnClose;
    private static final Color PANEL = new Color(0x1C3A4A);
    private static final Color ACCENT = new Color(0x00D4FF);
    private static final Color BG = new Color(0x0F2027);

    public AgentAttendance() {
        setTitle("Tourismo – Agent Attendance");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setResizable(false);
        JPanel root = new JPanel(null);
        root.setBackground(PANEL);

        JPanel header = new JPanel(){@Override protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g;
            g2.setPaint(new GradientPaint(0,0,new Color(0x0F3460),getWidth(),0,new Color(0x2C5364)));
            g2.fillRect(0,0,getWidth(),getHeight());
        }};
        header.setLayout(null); header.setBounds(0,0,500,60);
        JLabel t = new JLabel("Mark Agent Attendance", SwingConstants.CENTER);
        t.setFont(new Font("Segoe UI", Font.BOLD, 20)); t.setForeground(ACCENT); t.setBounds(0,12,500,35); header.add(t);
        root.add(header);

        int y = 80, gap = 50;
        root.add(lbl("Select Agent ID *", 50, y));
        cbEmpId = new JComboBox<>();
        styleCombo(cbEmpId, 50, y+20, 400, 32); root.add(cbEmpId); y+=gap;
        
        root.add(lbl("Date *", 50, y));
        tfDate = field(50, y+20, 400, 32); 
        tfDate.setText(LocalDate.now().toString());
        tfDate.setEditable(false);
        root.add(tfDate); y+=gap;

        root.add(lbl("First Half *", 50, y));
        cbFirst = new JComboBox<>(new String[]{"Present", "Absent", "Leave"});
        styleCombo(cbFirst, 50, y+20, 190, 32); root.add(cbFirst);

        root.add(lbl("Second Half *", 260, y));
        cbSecond = new JComboBox<>(new String[]{"Present", "Absent", "Leave"});
        styleCombo(cbSecond, 260, y+20, 190, 32); root.add(cbSecond); y+=65;

        btnSubmit = btn("Submit", ACCENT, BG, 50, y, 190); btnSubmit.addActionListener(this); root.add(btnSubmit);
        btnClose = btn("Close", new Color(0x3A2040), Color.WHITE, 260, y, 190); btnClose.addActionListener(this); root.add(btnClose);

        loadAgents();
        setContentPane(root);
        setVisible(true);
    }
    
    private void loadAgents() {
        try {
            Conn c = new Conn();
            ResultSet rs = c.s.executeQuery("SELECT emp_id FROM Travel_Agent");
            while(rs.next()){ cbEmpId.addItem(rs.getString("emp_id")); }
        } catch(Exception e){}
    }

    private JLabel lbl(String text, int x, int y){
        JLabel l=new JLabel(text); l.setFont(new Font("Segoe UI",Font.BOLD,12));
        l.setForeground(new Color(0xCCCCCC)); l.setBounds(x,y,200,18); return l;
    }
    private JTextField field(int x,int y,int w,int h){
        JTextField tf=new JTextField(); tf.setFont(new Font("Segoe UI",Font.PLAIN,13)); 
        tf.setForeground(Color.WHITE); tf.setBackground(new Color(0x0F2A3A)); tf.setCaretColor(ACCENT);
        tf.setBorder(BorderFactory.createCompoundBorder(new LineBorder(ACCENT,1,true),new EmptyBorder(2,8,2,8)));
        tf.setBounds(x,y,w,h); return tf;
    }
    private void styleCombo(JComboBox<?> cb, int x, int y, int w, int h) {
        cb.setFont(new Font("Segoe UI",Font.PLAIN,13)); cb.setBackground(new Color(0x0F2A3A)); 
        cb.setForeground(Color.WHITE); cb.setBorder(new LineBorder(ACCENT,1,true)); cb.setBounds(x,y,w,h);
    }
    private JButton btn(String text,Color bg,Color fg,int x,int y,int w){
        JButton b=new JButton(text){@Override protected void paintComponent(Graphics g){
            Graphics2D g2=(Graphics2D)g; g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getModel().isRollover()?bg.brighter():bg); g2.fillRoundRect(0,0,getWidth(),getHeight(),16,16);
            g2.setColor(fg); g2.setFont(getFont()); FontMetrics fm=g2.getFontMetrics();
            g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);
        }};
        b.setFont(new Font("Segoe UI",Font.BOLD,13)); b.setFocusPainted(false); b.setBorderPainted(false); 
        b.setContentAreaFilled(false); b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); b.setBounds(x,y,w,38); return b;
    }

    public void actionPerformed(ActionEvent e){
        if(e.getSource()==btnClose) dispose();
        if(e.getSource()==btnSubmit){
            if (cbEmpId.getSelectedItem() == null) return;
            String emp = cbEmpId.getSelectedItem().toString();
            String dt = tfDate.getText();
            String f = cbFirst.getSelectedItem().toString();
            String s = cbSecond.getSelectedItem().toString();
            try {
                Conn c = new Conn();
                c.s.executeUpdate("INSERT INTO Agent_Attendance VALUES('"+emp+"','"+dt+"','"+f+"','"+s+"') ON DUPLICATE KEY UPDATE first_half='"+f+"', second_half='"+s+"'");
                JOptionPane.showMessageDialog(this, "Attendance Marked!");
            } catch(Exception ex){ JOptionPane.showMessageDialog(this, ex.getMessage()); }
        }
    }
}
