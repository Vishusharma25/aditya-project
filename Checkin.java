package tourism;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * Checkin — Mark a booking as 'Checked-In'  for attendance tracking.
 * Shows all Confirmed bookings and lets staff mark arrivals.
 */
public class Checkin extends JFrame implements ActionListener {

    private JTable            table;
    private DefaultTableModel model;
    private JButton           btnCheckin, btnRefresh, btnClose;

    private static final Color PANEL     = new Color(0x1C3A4A);
    private static final Color ACCENT    = new Color(0x00D4FF);
    private static final Color TABLE_HDR = new Color(0x0F3460);
    private static final Color TABLE_ROW = new Color(0x162840);
    private static final Color TABLE_ALT = new Color(0x1A3050);

    public Checkin() {
        setTitle("Tourismo – Customer Check-In");
        setSize(900, 550);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PANEL);

        // Header
        JPanel header = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0,0,new Color(0x0A3020),getWidth(),0,new Color(0x143020)));
                g2.fillRect(0,0,getWidth(),getHeight());
            }
        };
        header.setLayout(null); header.setPreferredSize(new Dimension(900,75));
        JLabel title=new JLabel("Customer Check-In / Attendance", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI",Font.BOLD,20)); title.setForeground(new Color(0x00FF88));
        title.setBounds(0,12,900,30); header.add(title);
        JLabel sub=new JLabel("Select a confirmed booking below and mark customer as arrived.", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI",Font.PLAIN,12)); sub.setForeground(new Color(0xAAAAAA));
        sub.setBounds(0,48,900,20); header.add(sub);
        root.add(header,BorderLayout.NORTH);

        // Toolbar
        JPanel toolbar=new JPanel(new FlowLayout(FlowLayout.LEFT,10,8));
        toolbar.setBackground(new Color(0x14283C));
        toolbar.setBorder(new MatteBorder(0,0,1,0,ACCENT));
        btnCheckin=toolBtn("✅ Mark Check-In"); btnCheckin.addActionListener(this); toolbar.add(btnCheckin);
        btnRefresh=toolBtn("↻ Refresh");       btnRefresh.addActionListener(this); toolbar.add(btnRefresh);
        btnClose  =toolBtn("⬅ Close");         btnClose.addActionListener(this);   toolbar.add(btnClose);

        String[] cols={"Booking ID","Customer ID","Package","Persons","Total (₹)","Status"};
        model=new DefaultTableModel(cols,0){@Override public boolean isCellEditable(int r,int c){return false;}};
        table=new JTable(model);
        styleTable();

        JScrollPane sp=new JScrollPane(table);
        sp.getViewport().setBackground(TABLE_ROW);
        sp.setBorder(new EmptyBorder(8,12,8,12));

        JPanel center=new JPanel(new BorderLayout());
        center.setBackground(PANEL);
        center.add(toolbar,BorderLayout.NORTH);
        center.add(sp,BorderLayout.CENTER);
        root.add(center,BorderLayout.CENTER);

        // Legend
        JPanel legend=new JPanel(new FlowLayout(FlowLayout.LEFT,18,6));
        legend.setBackground(new Color(0x0A1520));
        legend.setBorder(new MatteBorder(1,0,0,0,ACCENT));
        addLegend(legend,"Confirmed",new Color(0x00FF88));
        addLegend(legend,"Checked-In",new Color(0x00D4FF));
        addLegend(legend,"Cancelled",new Color(0xFF6B6B));
        root.add(legend,BorderLayout.SOUTH);

        loadData();
        setContentPane(root);
        setVisible(true);
    }

    private void addLegend(JPanel p, String text, Color c){
        JLabel dot=new JLabel("●");
        dot.setForeground(c); dot.setFont(new Font("Segoe UI",Font.BOLD,14));
        p.add(dot);
        JLabel l=new JLabel(text); l.setForeground(Color.WHITE); l.setFont(new Font("Segoe UI",Font.PLAIN,12));
        p.add(l);
    }

    private void loadData(){
        model.setRowCount(0);
        try{
            Conn c=new Conn();
            ResultSet rs=c.s.executeQuery("SELECT * FROM Bookings ORDER BY booking_id DESC");
            while(rs.next()){
                model.addRow(new Object[]{
                    rs.getInt("booking_id"),
                    rs.getString("customer_id"),
                    rs.getString("package_name"),
                    rs.getInt("number_of_persons"),
                    String.format("₹%,.2f",rs.getDouble("total_price")),
                    rs.getString("status")
                });
            }
            if(model.getRowCount()==0) model.addRow(new Object[]{"No bookings","","","","",""});
        }catch(SQLException ex){
            JOptionPane.showMessageDialog(this,"DB Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void styleTable(){
        table.setFont(new Font("Segoe UI",Font.PLAIN,13));
        table.setBackground(TABLE_ROW); table.setForeground(Color.WHITE);
        table.setSelectionBackground(new Color(0x1A5080)); table.setSelectionForeground(Color.WHITE);
        table.setRowHeight(34); table.setGridColor(new Color(0x2A4560));
        table.setShowHorizontalLines(true); table.setShowVerticalLines(false);
        JTableHeader hdr=table.getTableHeader();
        hdr.setFont(new Font("Segoe UI",Font.BOLD,13)); hdr.setForeground(ACCENT);
        hdr.setBackground(TABLE_HDR); hdr.setBorder(new MatteBorder(0,0,2,0,ACCENT));

        table.setDefaultRenderer(Object.class,new DefaultTableCellRenderer(){
            @Override
            public Component getTableCellRendererComponent(JTable t,Object v,boolean sel,boolean foc,int row,int col){
                super.getTableCellRendererComponent(t,v,sel,foc,row,col);
                if(!sel) setBackground(row%2==0?TABLE_ROW:TABLE_ALT);
                if(col==5&&v!=null){
                    String s=v.toString();
                    if("Confirmed".equalsIgnoreCase(s)) setForeground(new Color(0x00FF88));
                    else if("Checked-In".equalsIgnoreCase(s)) setForeground(new Color(0x00D4FF));
                    else if("Cancelled".equalsIgnoreCase(s)) setForeground(new Color(0xFF6B6B));
                    else setForeground(Color.WHITE);
                }else setForeground(Color.WHITE);
                setBorder(new EmptyBorder(0,8,0,8));
                return this;
            }
        });
    }

    private JButton toolBtn(String text){
        JButton b=new JButton(text);
        b.setFont(new Font("Segoe UI",Font.BOLD,12)); b.setForeground(Color.WHITE);
        b.setBackground(new Color(0x1A4060)); b.setFocusPainted(false);
        b.setBorder(new EmptyBorder(6,14,6,14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    @Override
    public void actionPerformed(ActionEvent e){
        if(e.getSource()==btnClose){dispose();return;}
        if(e.getSource()==btnRefresh){loadData();return;}
        if(e.getSource()==btnCheckin){
            int row=table.getSelectedRow();
            if(row<0){JOptionPane.showMessageDialog(this,"Select a booking row to check-in.","Select Row",JOptionPane.WARNING_MESSAGE);return;}
            Object bId=model.getValueAt(row,0);
            Object status=model.getValueAt(row,5);
            if("Checked-In".equalsIgnoreCase(status!=null?status.toString():"")){
                JOptionPane.showMessageDialog(this,"Customer already checked in.","Already Done",JOptionPane.INFORMATION_MESSAGE);return;
            }
            if("Cancelled".equalsIgnoreCase(status!=null?status.toString():"")){
                JOptionPane.showMessageDialog(this,"Cannot check-in a cancelled booking.","Cancelled",JOptionPane.ERROR_MESSAGE);return;
            }
            int confirm=JOptionPane.showConfirmDialog(this,"Mark customer as Checked-In for Booking ID: "+bId+"?","Confirm Check-In",JOptionPane.YES_NO_OPTION);
            if(confirm==JOptionPane.YES_OPTION){
                try{
                    Conn c=new Conn();
                    c.s.executeUpdate("UPDATE Bookings SET status='Checked-In' WHERE booking_id="+bId);
                    JOptionPane.showMessageDialog(this,"Customer checked-in successfully! ✅","Check-In",JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                }catch(SQLException ex){
                    JOptionPane.showMessageDialog(this,"DB Error: "+ex.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}
