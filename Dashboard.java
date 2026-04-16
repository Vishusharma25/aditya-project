package tourism;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

/**
 * Main Dashboard — the central JFrame after login.
 * Hosts a fully styled JMenuBar with all modules accessible from menus.
 */
public class Dashboard extends JFrame implements ActionListener {

    private String loggedInUser;

    // Colours
    private static final Color BG      = new Color(0x0D1B2A);
    private static final Color ACCENT  = new Color(0x00D4FF);
    private static final Color SIDEBAR = new Color(0x16213E);
    private static final Color CARD    = new Color(0x1A2E40);
    private static final Color TEXT    = Color.WHITE;

    // Menu items
    private JMenuItem miAddCustomer, miViewCustomers, miUpdateCustomer, miDeleteCustomer, miAddFeedback, miViewFeedback;
    private JMenuItem miViewPackages, miAddPackage, miDeletePackage;
    private JMenuItem miAddBooking, miViewBookings, miCheckin, miAddItinerary, miViewItinerary;
    private JMenuItem miPayment, miViewPayments;
    private JMenuItem miAddAgent, miDeleteAgent, miViewAgents, miAgentAttendance, miViewAgentAttendance;
    private JMenuItem miChangePass, miLogout;

    public Dashboard(String user) {
        this.loggedInUser = user;
        setTitle("Tourismo – Dashboard | Welcome, " + user);
        setSize(1200, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        buildMenuBar();
        buildContent();
        setVisible(true);
    }

    // ----------------------------------------------------------------- menu
    private void buildMenuBar() {
        JMenuBar mb = new JMenuBar();
        mb.setBackground(SIDEBAR);
        mb.setBorder(new MatteBorder(0, 0, 1, 0, ACCENT));
        mb.setPreferredSize(new Dimension(1200, 42));

        // Brand label
        JLabel brand = new JLabel("  ✈ TOURISMO  ");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 16));
        brand.setForeground(ACCENT);
        mb.add(brand);
        mb.add(Box.createHorizontalStrut(20));

        // Customer
        JMenu mCustomer = menuItem("Customer");
        miAddCustomer    = item("Add Customer",    mCustomer);
        miViewCustomers  = item("View Customers",  mCustomer);
        miUpdateCustomer = item("Update Customer", mCustomer);
        miDeleteCustomer = item("Delete Customer", mCustomer);
        mCustomer.addSeparator();
        miAddFeedback    = item("Submit Feedback", mCustomer);
        miViewFeedback   = item("View Feedbacks",  mCustomer);
        mb.add(mCustomer);

        // Packages
        JMenu mPackages = menuItem("Packages");
        miViewPackages = item("Browse Packages", mPackages);
        miAddPackage   = item("Add Package",     mPackages);
        miDeletePackage= item("Delete Package",  mPackages);
        mb.add(mPackages);

        // Bookings
        JMenu mBookings = menuItem("Bookings");
        miAddBooking   = item("Book a Tour",      mBookings);
        miViewBookings = item("View Bookings",     mBookings);
        miCheckin      = item("Customer Check-In", mBookings);
        mBookings.addSeparator();
        miAddItinerary = item("Assign Itinerary",  mBookings);
        miViewItinerary= item("View Itineraries",  mBookings);
        mb.add(mBookings);

        // Payment
        JMenu mPayment = menuItem("Payment");
        miPayment     = item("Process Payment",  mPayment);
        miViewPayments= item("Payment History",  mPayment);
        mb.add(mPayment);

        // Admin
        JMenu mAdmin = menuItem("Admin");
        miAddAgent   = item("Add Travel Agent",   mAdmin);
        miViewAgents = item("View Travel Agents",  mAdmin);
        miDeleteAgent= item("Delete Travel Agent", mAdmin);
        mAdmin.addSeparator();
        miAgentAttendance = item("Mark Agent Attendance", mAdmin);
        miViewAgentAttendance = item("View Agent Attendance", mAdmin);
        mAdmin.addSeparator();
        miChangePass = item("Change Password",     mAdmin);
        miLogout     = item("Logout",              mAdmin);
        mb.add(mAdmin);

        mb.add(Box.createHorizontalGlue());
        JLabel userLbl = new JLabel("  👤 " + loggedInUser + "  ");
        userLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userLbl.setForeground(new Color(0xAAAAAA));
        mb.add(userLbl);

        setJMenuBar(mb);
    }

    private JMenu menuItem(String text) {
        JMenu m = new JMenu(text);
        m.setFont(new Font("Segoe UI", Font.BOLD, 13));
        m.setForeground(TEXT);
        m.getPopupMenu().setBackground(SIDEBAR);
        m.setBorder(new EmptyBorder(0, 6, 0, 6));
        return m;
    }

    private JMenuItem item(String text, JMenu parent) {
        JMenuItem mi = new JMenuItem(text);
        mi.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        mi.setForeground(TEXT);
        mi.setBackground(SIDEBAR);
        mi.setBorder(new EmptyBorder(6, 12, 6, 12));
        mi.addActionListener(this);
        parent.add(mi);
        return mi;
    }

    // --------------------------------------------------------------- content
    private void buildContent() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG);

        // Left sidebar with quick stats
        JPanel sidebar = new JPanel(null);
        sidebar.setBackground(SIDEBAR);
        sidebar.setPreferredSize(new Dimension(240, 750));

        JLabel sTitle = new JLabel("Quick Navigation", SwingConstants.CENTER);
        sTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sTitle.setForeground(ACCENT);
        sTitle.setBounds(0, 20, 240, 25);
        sidebar.add(sTitle);

        String[][] shortcuts = {
            {"👤 Add Customer",    "AddCustomer"},
            {"📋 View Customers",  "ViewCustomers"},
            {"🧳 Browse Packages", "ViewPackages"},
            {"📅 Book a Tour",     "BookPackage"},
            {"✅ Check-In",        "Checkin"},
            {"💳 Process Payment", "Payment"},
            {"👔 Add Agent",       "AddAgent"}
        };
        int sy = 70;
        for (String[] sc : shortcuts) {
            JButton sb = sideBtn(sc[0]);
            sb.setBounds(20, sy, 200, 40);
            sb.setActionCommand(sc[1]);
            sb.addActionListener(this);
            sidebar.add(sb);
            sy += 54;
        }

        root.add(sidebar, BorderLayout.WEST);

        // Main canvas
        JPanel canvas = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG);
                g2.fillRect(0, 0, getWidth(), getHeight());

                // Decorative arc
                g2.setColor(new Color(0, 212, 255, 18));
                g2.fillArc(getWidth() - 300, -100, 400, 400, 0, 360);
                g2.fillArc(-100, getHeight() - 250, 350, 350, 0, 360);
            }
        };

        // Welcome heading
        JLabel welcome = new JLabel("Welcome to Tourismo Management System");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 28));
        welcome.setForeground(Color.WHITE);
        welcome.setBounds(30, 35, 750, 40);
        canvas.add(welcome);

        JLabel sub = new JLabel("Manage customers, packages, bookings and payments from one place.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        sub.setForeground(new Color(0xAAAAAA));
        sub.setBounds(30, 80, 700, 25);
        canvas.add(sub);

        // KPI cards
        String[][] kpis = {
            {"Customers",  "👥", "#1A4A6A"},
            {"Packages",   "🧳", "#1A4A3A"},
            {"Bookings",   "📅", "#3A2A5A"},
            {"Revenue",    "💰", "#4A3A1A"}
        };
        int cx = 30, cy = 130;
        for (String[] kpi : kpis) {
            JPanel card = kpiCard(kpi[0], kpi[1], Color.decode(kpi[2]));
            card.setBounds(cx, cy, 190, 110);
            canvas.add(card);
            cx += 210;
        }

        // Feature highlights
        JLabel featTitle = new JLabel("System Modules");
        featTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        featTitle.setForeground(ACCENT);
        featTitle.setBounds(30, 270, 300, 28);
        canvas.add(featTitle);

        String[][] features = {
            {"Customer Management", "Add, view, update and remove customer profiles with ID verification."},
            {"Tour Packages",       "Browse and manage our catalogue of domestic & international packages."},
            {"Booking System",      "Real-time cost calculations, booking confirmations and status tracking."},
            {"Finance Module",      "Integrated payment processing with transaction receipts."},
            {"Staff Management",    "Travel agent profiles, departments, salaries and contact management."},
            {"Check-In System",     "Track customer arrivals and attendance for booked tours."}
        };
        cx = 30; cy = 315;
        for (int i = 0; i < features.length; i++) {
            JPanel fc = featureCard(features[i][0], features[i][1]);
            fc.setBounds(cx, cy, 280, 95);
            canvas.add(fc);
            cx += 300;
            if ((i + 1) % 3 == 0) { cx = 30; cy += 115; }
        }

        root.add(canvas, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 4));
        statusBar.setBackground(new Color(0x0A1520));
        statusBar.setBorder(new MatteBorder(1, 0, 0, 0, ACCENT));
        statusBar.setPreferredSize(new Dimension(1200, 28));
        JLabel status = new JLabel("✅ Connected to Database  |  User: " + loggedInUser + "  |  Tourismo v1.0");
        status.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        status.setForeground(new Color(0x888888));
        statusBar.add(status);
        root.add(statusBar, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JPanel kpiCard(String label, String icon, Color bg) {
        JPanel p = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillOval(100, -20, 120, 120);
            }
        };
        JLabel ic = new JLabel(icon, SwingConstants.CENTER);
        ic.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        ic.setBounds(0, 12, 190, 35);
        p.add(ic);
        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lbl.setForeground(Color.WHITE);
        lbl.setBounds(0, 55, 190, 25);
        p.add(lbl);
        JLabel sub = new JLabel("Click menu to manage", SwingConstants.CENTER);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        sub.setForeground(new Color(0xCCCCCC));
        sub.setBounds(0, 78, 190, 18);
        p.add(sub);
        return p;
    }

    private JPanel featureCard(String title, String desc) {
        JPanel p = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(ACCENT);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
            }
        };
        JLabel t = new JLabel(title);
        t.setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.setForeground(ACCENT);
        t.setBounds(12, 10, 260, 20);
        p.add(t);
        JTextArea ta = new JTextArea(desc);
        ta.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        ta.setForeground(new Color(0xBBBBBB));
        ta.setBackground(CARD);
        ta.setEditable(false);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setBounds(12, 35, 256, 50);
        p.add(ta);
        return p;
    }

    private JButton sideBtn(String text) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isRollover())
                    g2.setColor(new Color(0x1E4060));
                else
                    g2.setColor(new Color(0x162740));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(new Color(0x00D4FF));
                g2.setStroke(new BasicStroke(1f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), 14,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            }
        };
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    // ---------------------------------------------------------------- events
    @Override
    public void actionPerformed(ActionEvent e) {
        Object src = e.getSource();

        if (src == miAddCustomer    || "AddCustomer".equals(e.getActionCommand()))    new AddCustomer().setVisible(true);
        else if (src == miViewCustomers  || "ViewCustomers".equals(e.getActionCommand()))  new ViewCustomers().setVisible(true);
        else if (src == miUpdateCustomer)                                                    new UpdateCustomer().setVisible(true);
        else if (src == miDeleteCustomer)                                                    new DeleteCustomer().setVisible(true);
        else if (src == miAddFeedback)                                                       new CustomerFeedback().setVisible(true);
        else if (src == miViewFeedback)                                                      new ViewFeedback().setVisible(true);
        else if (src == miViewPackages   || "ViewPackages".equals(e.getActionCommand()))   new CheckPackage().setVisible(true);
        else if (src == miAddPackage)                                                        new AddPackage().setVisible(true);
        else if (src == miDeletePackage)                                                     new DeletePackage().setVisible(true);
        else if (src == miAddBooking     || "BookPackage".equals(e.getActionCommand()))    new BookPackage().setVisible(true);
        else if (src == miViewBookings)                                                      new ViewBookings().setVisible(true);
        else if (src == miCheckin        || "Checkin".equals(e.getActionCommand()))        new Checkin().setVisible(true);
        else if (src == miAddItinerary)                                                      new TourItinerary().setVisible(true);
        else if (src == miViewItinerary)                                                     new ViewItinerary().setVisible(true);
        else if (src == miPayment        || "Payment".equals(e.getActionCommand()))        new Payment().setVisible(true);
        else if (src == miViewPayments)                                                      new ViewPayments().setVisible(true);
        else if (src == miAddAgent       || "AddAgent".equals(e.getActionCommand()))       new AddTravelAgent().setVisible(true);
        else if (src == miViewAgents)                                                        new ViewTravelAgents().setVisible(true);
        else if (src == miDeleteAgent)                                                       new DeleteTravelAgent().setVisible(true);
        else if (src == miAgentAttendance)                                                   new AgentAttendance().setVisible(true);
        else if (src == miViewAgentAttendance)                                               new ViewAgentAttendance().setVisible(true);
        else if (src == miChangePass)                                                        new ChangePassword(loggedInUser).setVisible(true);
        else if (src == miLogout) {
            int r = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
                    "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) { dispose(); new Login().setVisible(true); }
        }
    }
}
