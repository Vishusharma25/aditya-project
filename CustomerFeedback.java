package tourism;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.ResultSet;

public class CustomerFeedback extends JFrame implements ActionListener {
    private JComboBox<String> cbBooking;
    private JTextField tfHotel, tfTransport, tfFood, tfGuide, tfOverall;
    private JButton btnSubmit, btnClose;

    public CustomerFeedback() {
        setTitle("Tourismo – Customer Feedback");
        setSize(450, 450);
        setLocationRelativeTo(null);
        JPanel root = new JPanel(null);

        int y = 20, gap = 40;
        root.add(lbl("Select Booking ID", 50, y));
        cbBooking = new JComboBox<>(); cbBooking.setBounds(200, y, 150, 25); root.add(cbBooking); y+=gap;
        
        root.add(lbl("Hotel Rating (1-100)", 50, y)); tfHotel = field(200, y, 150, 25); root.add(tfHotel); y+=gap;
        root.add(lbl("Transport Rating (1-100)", 50, y)); tfTransport = field(200, y, 150, 25); root.add(tfTransport); y+=gap;
        root.add(lbl("Food Rating (1-100)", 50, y)); tfFood = field(200, y, 150, 25); root.add(tfFood); y+=gap;
        root.add(lbl("Guide Rating (1-100)", 50, y)); tfGuide = field(200, y, 150, 25); root.add(tfGuide); y+=gap;
        root.add(lbl("Overall Experience", 50, y)); tfOverall = field(200, y, 150, 25); root.add(tfOverall); y+=60;

        btnSubmit = new JButton("Submit"); btnSubmit.setBounds(50, y, 120, 30); btnSubmit.addActionListener(this); root.add(btnSubmit);
        btnClose = new JButton("Close"); btnClose.setBounds(200, y, 120, 30); btnClose.addActionListener(this); root.add(btnClose);

        loadBookings();
        setContentPane(root);
        setVisible(true);
    }
    
    private void loadBookings() {
        try {
            Conn c = new Conn();
            ResultSet rs = c.s.executeQuery("SELECT booking_id FROM Bookings");
            while(rs.next()){ cbBooking.addItem(rs.getString("booking_id")); }
        } catch(Exception e){}
    }

    private JLabel lbl(String text, int x, int y){
        JLabel l=new JLabel(text); l.setBounds(x,y,150,25); return l;
    }
    private JTextField field(int x,int y,int w,int h){
        JTextField tf=new JTextField(); tf.setBounds(x,y,w,h); return tf;
    }

    public void actionPerformed(ActionEvent e){
        if(e.getSource()==btnClose) dispose();
        if(e.getSource()==btnSubmit){
            if (cbBooking.getSelectedItem() == null) return;
            String bId = cbBooking.getSelectedItem().toString();
            try {
                Conn c = new Conn();
                c.s.executeUpdate("INSERT INTO Customer_Feedback VALUES('"+bId+"',"+tfHotel.getText()+","+tfTransport.getText()+","+tfFood.getText()+","+tfGuide.getText()+","+tfOverall.getText()+") ON DUPLICATE KEY UPDATE hotel="+tfHotel.getText()+", transport="+tfTransport.getText()+", food="+tfFood.getText()+", guide="+tfGuide.getText()+", overall="+tfOverall.getText());
                JOptionPane.showMessageDialog(this, "Feedback Saved!");
                dispose();
            } catch(Exception ex){ JOptionPane.showMessageDialog(this, ex.getMessage()); }
        }
    }
}
