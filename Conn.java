package tourism;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;

/**
 * Centralized Database Connection Manager.
 * Auto-initializes the schema so the user never has a sign-in issue.
 * Automatically asks for MySQL password if "root" fails.
 */
public class Conn {

    public static String currentPassword = "root";  // Default fallback password

    public Connection c;
    public Statement  s;

    public Conn() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connectAndInit(currentPassword);
        } catch (SQLException e) {
            if (e.getErrorCode() == 1045) { // Access denied
                String pwd = JOptionPane.showInputDialog(null, 
                    "MySQL Access Denied.\nPlease enter your MySQL 'root' password to auto-setup the database:", 
                    "Database Security Setup", JOptionPane.QUESTION_MESSAGE);
                if (pwd != null) {
                    currentPassword = pwd;
                    try {
                        connectAndInit(currentPassword);
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(null, "Database Connection Failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                        System.exit(1);
                    }
                } else {
                    System.exit(1);
                }
            } else {
                JOptionPane.showMessageDialog(null, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void connectAndInit(String pass) throws SQLException {
        // Connect without specifying database first
        c = DriverManager.getConnection("jdbc:mysql://localhost:3306/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC", "root", pass);
        s = c.createStatement();
        
        // Ensure Database exists
        s.executeUpdate("CREATE DATABASE IF NOT EXISTS tourismmanagementsystem");
        s.execute("USE tourismmanagementsystem");

        // Initialize Tables
        s.executeUpdate("CREATE TABLE IF NOT EXISTS Account(username VARCHAR(50) PRIMARY KEY, name VARCHAR(100), password VARCHAR(255), sec_ques VARCHAR(255), sec_ans VARCHAR(255))");
        s.executeUpdate("CREATE TABLE IF NOT EXISTS Customer(name VARCHAR(100), id_proof_type VARCHAR(50), id_number VARCHAR(50) PRIMARY KEY, gender VARCHAR(10), country VARCHAR(80), address TEXT, phone VARCHAR(20), email VARCHAR(100))");
        s.executeUpdate("CREATE TABLE IF NOT EXISTS Travel_Agent(emp_id VARCHAR(20) PRIMARY KEY, name VARCHAR(100), department VARCHAR(80), phone VARCHAR(20), email VARCHAR(100), salary DECIMAL(10,2))");
        s.executeUpdate("CREATE TABLE IF NOT EXISTS Tour_Packages(package_id INT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(150), duration VARCHAR(50), cost_per_head DECIMAL(10,2), inclusions TEXT)");
        s.executeUpdate("CREATE TABLE IF NOT EXISTS Bookings(booking_id INT PRIMARY KEY AUTO_INCREMENT, customer_id VARCHAR(50), package_name VARCHAR(150), number_of_persons INT, total_price DECIMAL(10,2), status VARCHAR(30))");
        s.executeUpdate("CREATE TABLE IF NOT EXISTS Payments(transaction_id VARCHAR(50) PRIMARY KEY, customer_id VARCHAR(50), package_name VARCHAR(150), amount_paid DECIMAL(10,2), date DATE)");
        
        // Additional Tables matching the requested functionality
        s.executeUpdate("CREATE TABLE IF NOT EXISTS Agent_Attendance(emp_id VARCHAR(20), date VARCHAR(50), first_half VARCHAR(20), second_half VARCHAR(20), PRIMARY KEY(emp_id, date))");
        s.executeUpdate("CREATE TABLE IF NOT EXISTS Tour_Itinerary(booking_id INT PRIMARY KEY, act1 VARCHAR(150), act2 VARCHAR(150), act3 VARCHAR(150), act4 VARCHAR(150), act5 VARCHAR(150))");
        s.executeUpdate("CREATE TABLE IF NOT EXISTS Customer_Feedback(booking_id INT PRIMARY KEY, hotel INT, transport INT, food INT, guide INT, overall INT)");

        // Auto-Seed Data for all tables (Min 7 rows each)
        String[] queries = {
            // Account
            "INSERT IGNORE INTO Account VALUES ('admin', 'Administrator', 'admin123', 'What is your pet name?', 'tommy')",
            "INSERT IGNORE INTO Account VALUES ('user1', 'User One', 'pass1', 'Your childhood Name ?', 'user1')",
            "INSERT IGNORE INTO Account VALUES ('user2', 'User Two', 'pass2', 'Your Lucky Number?', '7')",
            "INSERT IGNORE INTO Account VALUES ('user3', 'User Three', 'pass3', 'Your child SuperHero?', 'batman')",
            "INSERT IGNORE INTO Account VALUES ('user4', 'User Four', 'pass4', 'Your NickName?', 'user4')",
            "INSERT IGNORE INTO Account VALUES ('user5', 'User Five', 'pass5', 'Your childhood Name ?', 'user5')",
            "INSERT IGNORE INTO Account VALUES ('user6', 'User Six', 'pass6', 'Your Lucky Number?', '9')",

            // Customer
            "INSERT IGNORE INTO Customer VALUES ('Vikas', 'Aadhar Card', '229876589745', 'Male', 'India', 'Bangalore', '9809809576', 'vikas@vmail.com')",
            "INSERT IGNORE INTO Customer VALUES ('Raja', 'Passport', 'P0987654', 'Male', 'India', 'Bangalore', '9897909984', 'raja@vmail.com')",
            "INSERT IGNORE INTO Customer VALUES ('Gopi', 'PAN Card', 'PAN1234567', 'Male', 'India', 'Kolar', '7809087090', 'gopi@vmail.com')",
            "INSERT IGNORE INTO Customer VALUES ('Akash', 'Aadhar Card', '906895789687', 'Male', 'India', 'Mangalore', '7879096896', 'akash@vmail.com')",
            "INSERT IGNORE INTO Customer VALUES ('Mohan', 'Aadhar Card', '987089780988', 'Male', 'India', 'Bangalore', '7809809005', 'mohan@vmail.com')",
            "INSERT IGNORE INTO Customer VALUES ('Lakshmi', 'Voter ID', 'VOT8976543', 'Female', 'India', 'Mysore', '8876659766', 'lakshmi@vmail.com')",
            "INSERT IGNORE INTO Customer VALUES ('Naveen', 'Passport', 'P7654321', 'Male', 'India', 'Delhi', '8978987687', 'naveen@vmail.com')",

            // Travel_Agent
            "INSERT IGNORE INTO Travel_Agent VALUES ('EMP001', 'Ravi Sharma', 'Domestic Tours', '9876543210', 'ravi@tourismo.com', 55000.00)",
            "INSERT IGNORE INTO Travel_Agent VALUES ('EMP002', 'Priya Mehta', 'International Tours', '9123456780', 'priya@tourismo.com', 62000.00)",
            "INSERT IGNORE INTO Travel_Agent VALUES ('EMP003', 'Arjun Kapoor', 'Adventure Packages', '9988776655', 'arjun@tourismo.com', 48000.00)",
            "INSERT IGNORE INTO Travel_Agent VALUES ('EMP004', 'Mahesh G', 'International Tours', '7897869876', 'mahesh@tourismo.com', 56000.00)",
            "INSERT IGNORE INTO Travel_Agent VALUES ('EMP005', 'Rakesh C', 'Domestic Tours', '8876659766', 'rakesh@tourismo.com', 45000.00)",
            "INSERT IGNORE INTO Travel_Agent VALUES ('EMP006', 'Prakash K', 'Domestic Tours', '9067976976', 'prakash@tourismo.com', 49000.00)",
            "INSERT IGNORE INTO Travel_Agent VALUES ('EMP007', 'Naveen B M', 'Adventure Packages', '8978987687', 'naveenb@tourismo.com', 50000.00)",

            // Tour_Packages
            "INSERT IGNORE INTO Tour_Packages (package_id, name, duration, cost_per_head, inclusions) VALUES (1, 'Golden Triangle Delhi-Agra-Jaipur', '6 Days / 5 Nights', 18500.00, 'Hotel, Breakfast, AC Transport, Guide, Entry Tickets')",
            "INSERT IGNORE INTO Tour_Packages (package_id, name, duration, cost_per_head, inclusions) VALUES (2, 'Kerala Backwaters Bliss', '5 Days / 4 Nights', 22000.00, 'Houseboat Stay, All Meals, Sightseeing, Airport Transfer')",
            "INSERT IGNORE INTO Tour_Packages (package_id, name, duration, cost_per_head, inclusions) VALUES (3, 'Rajasthan Royal Heritage', '8 Days / 7 Nights', 32000.00, 'Luxury Hotel, Breakfast & Dinner, Cultural Shows, Guide')",
            "INSERT IGNORE INTO Tour_Packages (package_id, name, duration, cost_per_head, inclusions) VALUES (4, 'Goa Beach Paradise', '4 Days / 3 Nights', 14000.00, 'Beach Resort, Breakfast, Water Sports, Sightseeing Tour')",
            "INSERT IGNORE INTO Tour_Packages (package_id, name, duration, cost_per_head, inclusions) VALUES (5, 'Himalayan Adventure Manali', '7 Days / 6 Nights', 25000.00, 'Hotel, All Meals, Trekking, Snow Activities, Transport')",
            "INSERT IGNORE INTO Tour_Packages (package_id, name, duration, cost_per_head, inclusions) VALUES (6, 'Andaman Island Escape', '6 Days / 5 Nights', 35000.00, 'Resort, All Meals, Scuba Diving, Ferry, Flight Transfer')",
            "INSERT IGNORE INTO Tour_Packages (package_id, name, duration, cost_per_head, inclusions) VALUES (7, 'Varanasi Spiritual Journey', '3 Days / 2 Nights', 9500.00, 'Hotel, Breakfast, Ganga Aarti, Boat Ride, City Tour')",

            // Bookings
            "INSERT IGNORE INTO Bookings (booking_id, customer_id, package_name, number_of_persons, total_price, status) VALUES (1, '229876589745', 'Golden Triangle Delhi-Agra-Jaipur', 2, 37000.00, 'Confirmed')",
            "INSERT IGNORE INTO Bookings (booking_id, customer_id, package_name, number_of_persons, total_price, status) VALUES (2, 'P0987654', 'Kerala Backwaters Bliss', 2, 44000.00, 'Pending')",
            "INSERT IGNORE INTO Bookings (booking_id, customer_id, package_name, number_of_persons, total_price, status) VALUES (3, 'PAN1234567', 'Rajasthan Royal Heritage', 4, 128000.00, 'Confirmed')",
            "INSERT IGNORE INTO Bookings (booking_id, customer_id, package_name, number_of_persons, total_price, status) VALUES (4, '906895789687', 'Goa Beach Paradise', 3, 42000.00, 'Confirmed')",
            "INSERT IGNORE INTO Bookings (booking_id, customer_id, package_name, number_of_persons, total_price, status) VALUES (5, '987089780988', 'Himalayan Adventure Manali', 2, 50000.00, 'Pending')",
            "INSERT IGNORE INTO Bookings (booking_id, customer_id, package_name, number_of_persons, total_price, status) VALUES (6, 'VOT8976543', 'Andaman Island Escape', 2, 70000.00, 'Confirmed')",
            "INSERT IGNORE INTO Bookings (booking_id, customer_id, package_name, number_of_persons, total_price, status) VALUES (7, 'P7654321', 'Varanasi Spiritual Journey', 1, 9500.00, 'Pending')",

            // Payments
            "INSERT IGNORE INTO Payments VALUES ('TXN001', '229876589745', 'Golden Triangle Delhi-Agra-Jaipur', 37000.00, '2026-04-01')",
            "INSERT IGNORE INTO Payments VALUES ('TXN002', 'P0987654', 'Kerala Backwaters Bliss', 44000.00, '2026-04-02')",
            "INSERT IGNORE INTO Payments VALUES ('TXN003', 'PAN1234567', 'Rajasthan Royal Heritage', 128000.00, '2026-04-03')",
            "INSERT IGNORE INTO Payments VALUES ('TXN004', '906895789687', 'Goa Beach Paradise', 42000.00, '2026-04-04')",
            "INSERT IGNORE INTO Payments VALUES ('TXN005', '987089780988', 'Himalayan Adventure Manali', 50000.00, '2026-04-05')",
            "INSERT IGNORE INTO Payments VALUES ('TXN006', 'VOT8976543', 'Andaman Island Escape', 70000.00, '2026-04-06')",
            "INSERT IGNORE INTO Payments VALUES ('TXN007', 'P7654321', 'Varanasi Spiritual Journey', 9500.00, '2026-04-07')"
        };

        for (String q : queries) {
            try {
                s.executeUpdate(q);
            } catch (Exception ignored) {}
        }
    }

    public static void close(ResultSet rs, Statement st, Connection conn) {
        try { if (rs != null) rs.close(); } catch (SQLException ignored) {}
        try { if (st != null) st.close(); } catch (SQLException ignored) {}
        try { if (conn != null) conn.close(); } catch (SQLException ignored) {}
    }
}
