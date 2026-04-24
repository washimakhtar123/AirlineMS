// package view;

// import controller.BookingController;
// import controller.FlightController;
// import model.Booking;
// import model.Flight;
// import model.User;

// import javax.swing.*;
// import javax.swing.table.DefaultTableModel;
// import java.awt.*;
// import java.util.List;

// /**
//  * User Dashboard - Search flights, book tickets, view bookings, cancel.
//  */
// public class UserDashboard extends JFrame {
//     private final User currentUser;
//     private final FlightController flightController = new FlightController();
//     private final BookingController bookingController = new BookingController();

//     private JTextField txtSource, txtDestination, txtDate;
//     private JTable flightTable, bookingTable;
//     private DefaultTableModel flightTableModel, bookingTableModel;

//     public UserDashboard(User user) {
//         this.currentUser = user;
//         setTitle("Airline Reservation - Welcome, " + user.getFullName());
//         setSize(900, 600);
//         setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//         setLocationRelativeTo(null);

//         JTabbedPane tabs = new JTabbedPane();
//         tabs.setFont(new Font("Segoe UI", Font.PLAIN, 14));
//         tabs.addTab("🔍 Search Flights", createSearchPanel());
//         tabs.addTab("📋 My Bookings", createBookingsPanel());

//         // Logout button in menu bar
//         JMenuBar menuBar = new JMenuBar();
//         JMenu userMenu = new JMenu("👤 " + user.getUsername());
//         JMenuItem logoutItem = new JMenuItem("Logout");
//         logoutItem.addActionListener(e -> { dispose(); new LoginFrame().setVisible(true); });
//         userMenu.add(logoutItem);
//         menuBar.add(Box.createHorizontalGlue());
//         menuBar.add(userMenu);
//         setJMenuBar(menuBar);

//         add(tabs);
//     }

//     private JPanel createSearchPanel() {
//         JPanel panel = new JPanel(new BorderLayout(10, 10));
//         panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

//         // Search bar
//         JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
//         searchBar.add(new JLabel("From:"));
//         txtSource = new JTextField(10);
//         searchBar.add(txtSource);
//         searchBar.add(new JLabel("To:"));
//         txtDestination = new JTextField(10);
//         searchBar.add(txtDestination);
//         searchBar.add(new JLabel("Date (YYYY-MM-DD):"));
//         txtDate = new JTextField(10);
//         searchBar.add(txtDate);

//         JButton btnSearch = new JButton("Search");
//         btnSearch.setBackground(new Color(0, 102, 204));
//         btnSearch.setForeground(Color.WHITE);
//         btnSearch.addActionListener(e -> searchFlights());
//         searchBar.add(btnSearch);

//         JButton btnBook = new JButton("Book Selected");
//         btnBook.setBackground(new Color(0, 153, 76));
//         btnBook.setForeground(Color.WHITE);
//         btnBook.addActionListener(e -> bookFlight());
//         searchBar.add(btnBook);

//         panel.add(searchBar, BorderLayout.NORTH);

//         // Flight results table
//         String[] columns = {"ID", "Flight#", "Airline", "From", "To", "Date", "Depart", "Arrive", "Seats", "Price"};
//         flightTableModel = new DefaultTableModel(columns, 0) {
//             @Override public boolean isCellEditable(int row, int col) { return false; }
//         };
//         flightTable = new JTable(flightTableModel);
//         flightTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
//         flightTable.setRowHeight(25);
//         panel.add(new JScrollPane(flightTable), BorderLayout.CENTER);

//         return panel;
//     }

//     private JPanel createBookingsPanel() {
//         JPanel panel = new JPanel(new BorderLayout(10, 10));
//         panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

//         // Action buttons
//         JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
//         JButton btnRefresh = new JButton("🔄 Refresh");
//         btnRefresh.addActionListener(e -> loadBookings());
//         actionBar.add(btnRefresh);

//         JButton btnCancel = new JButton("❌ Cancel Booking");
//         btnCancel.setForeground(Color.RED);
//         btnCancel.addActionListener(e -> cancelBooking());
//         actionBar.add(btnCancel);

//         JButton btnPDF = new JButton("📄 Download Ticket PDF");
//         btnPDF.addActionListener(e -> downloadTicket());
//         actionBar.add(btnPDF);

//         panel.add(actionBar, BorderLayout.NORTH);

//         // Bookings table
//         String[] columns = {"ID", "Booking Ref", "Flight#", "From", "To", "Date", "Seat", "Passenger", "Status"};
//         bookingTableModel = new DefaultTableModel(columns, 0) {
//             @Override public boolean isCellEditable(int row, int col) { return false; }
//         };
//         bookingTable = new JTable(bookingTableModel);
//         bookingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
//         bookingTable.setRowHeight(25);
//         panel.add(new JScrollPane(bookingTable), BorderLayout.CENTER);

//         // Load bookings on tab creation
//         SwingUtilities.invokeLater(this::loadBookings);

//         return panel;
//     }

//     private void searchFlights() {
//         String source = txtSource.getText().trim();
//         String destination = txtDestination.getText().trim();
//         String date = txtDate.getText().trim();

//         if (source.isEmpty() || destination.isEmpty() || date.isEmpty()) {
//             JOptionPane.showMessageDialog(this, "Please fill in all search fields.", "Validation", JOptionPane.WARNING_MESSAGE);
//             return;
//         }

//         try {
//             List<Flight> flights = flightController.searchFlights(source, destination, date);
//             flightTableModel.setRowCount(0);
//             for (Flight f : flights) {
//                 flightTableModel.addRow(new Object[]{
//                     f.getId(), f.getFlightNumber(), f.getAirline(), f.getSource(), f.getDestination(),
//                     f.getDepartureDate(), f.getDepartureTime(), f.getArrivalTime(), f.getAvailableSeats(), "₹" + f.getPrice()
//                 });
//             }
//             if (flights.isEmpty()) {
//                 JOptionPane.showMessageDialog(this, "No flights found for the given criteria.", "Info", JOptionPane.INFORMATION_MESSAGE);
//             }
//         } catch (Exception e) {
//             JOptionPane.showMessageDialog(this, "Error searching flights: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
//         }
//     }

//     private void bookFlight() {
//         int row = flightTable.getSelectedRow();
//         if (row == -1) {
//             JOptionPane.showMessageDialog(this, "Please select a flight to book.", "Info", JOptionPane.WARNING_MESSAGE);
//             return;
//         }

//         int flightId = (int) flightTableModel.getValueAt(row, 0);
//         Flight flight = flightController.getFlightById(flightId);

//         // Show seat selection dialog
//         SeatSelectionDialog seatDialog = new SeatSelectionDialog(this, flight, flightController);
//         seatDialog.setVisible(true);
//         String selectedSeat = seatDialog.getSelectedSeat();

//         if (selectedSeat == null) return; // User cancelled

//         String passengerName = JOptionPane.showInputDialog(this, "Enter passenger name:", currentUser.getFullName());
//         if (passengerName == null || passengerName.trim().isEmpty()) return;

//         String bookingRef = bookingController.bookFlight(currentUser.getId(), flightId, selectedSeat, passengerName);
//         if (bookingRef != null) {
//             JOptionPane.showMessageDialog(this,
//                 "Booking Confirmed!\nBooking Reference: " + bookingRef + "\nSeat: " + selectedSeat,
//                 "Success", JOptionPane.INFORMATION_MESSAGE);
//             searchFlights(); // Refresh flight list
//         } else {
//             JOptionPane.showMessageDialog(this, "Booking failed. Please try again.", "Error", JOptionPane.ERROR_MESSAGE);
//         }
//     }

//     private void loadBookings() {
//         List<Booking> bookings = bookingController.getUserBookings(currentUser.getId());
//         bookingTableModel.setRowCount(0);
//         for (Booking b : bookings) {
//             bookingTableModel.addRow(new Object[]{
//                 b.getId(), b.getBookingRef(), b.getFlightNumber(), b.getSource(), b.getDestination(),
//                 b.getDepartureDate(), b.getSeatNumber(), b.getPassengerName(), b.getStatus()
//             });
//         }
//     }

//     private void cancelBooking() {
//         int row = bookingTable.getSelectedRow();
//         if (row == -1) {
//             JOptionPane.showMessageDialog(this, "Please select a booking to cancel.", "Info", JOptionPane.WARNING_MESSAGE);
//             return;
//         }

//         String status = (String) bookingTableModel.getValueAt(row, 8);
//         if ("CANCELLED".equals(status)) {
//             JOptionPane.showMessageDialog(this, "This booking is already cancelled.", "Info", JOptionPane.INFORMATION_MESSAGE);
//             return;
//         }

//         int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to cancel this booking?", "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
//         if (confirm == JOptionPane.YES_OPTION) {
//             int bookingId = (int) bookingTableModel.getValueAt(row, 0);
//             if (bookingController.cancelBooking(bookingId)) {
//                 JOptionPane.showMessageDialog(this, "Booking cancelled successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
//                 loadBookings();
//             } else {
//                 JOptionPane.showMessageDialog(this, "Failed to cancel booking.", "Error", JOptionPane.ERROR_MESSAGE);
//             }
//         }
//     }

//     private void downloadTicket() {
//         int row = bookingTable.getSelectedRow();
//         if (row == -1) {
//             JOptionPane.showMessageDialog(this, "Please select a booking.", "Info", JOptionPane.WARNING_MESSAGE);
//             return;
//         }

//         String bookingRef = (String) bookingTableModel.getValueAt(row, 1);
//         JFileChooser fileChooser = new JFileChooser();
//         fileChooser.setSelectedFile(new java.io.File("ticket_" + bookingRef + ".pdf"));
//         int result = fileChooser.showSaveDialog(this);
//         if (result == JFileChooser.APPROVE_OPTION) {
//             String filePath = fileChooser.getSelectedFile().getAbsolutePath();
//             if (!filePath.endsWith(".pdf")) filePath += ".pdf";
//             if (bookingController.generateTicketPDF(bookingRef, filePath)) {
//                 JOptionPane.showMessageDialog(this, "Ticket PDF saved to:\n" + filePath, "Success", JOptionPane.INFORMATION_MESSAGE);
//             } else {
//                 JOptionPane.showMessageDialog(this, "Failed to generate PDF.", "Error", JOptionPane.ERROR_MESSAGE);
//             }
//         }
//     }
// }





package view;

import controller.BookingController;
import controller.FlightController;
import model.Booking;
import model.Flight;
import model.User;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.List;

/**
 * Modern User Dashboard — matches AdminDashboard design system.
 * Sidebar nav, card layout, dark-mode toggle, hover effects.
 */
public class UserDashboard extends JFrame {

    // ─── Palette (Light theme defaults) ───────────────────────────────────────
    private static final Color C_BG_SIDEBAR   = new Color(15,  23,  42);
    private static final Color C_BG_SIDEBAR_H = new Color(30,  41,  59);
    private static final Color C_ACCENT       = new Color(99, 102, 241);
    private static final Color C_ACCENT_DARK  = new Color(67,  56, 202);
    private static final Color C_SUCCESS      = new Color(34, 197,  94);
    private static final Color C_DANGER       = new Color(239,  68,  68);
    private static final Color C_WARNING      = new Color(234, 179,   8);
    private static final Color C_TEXT_SIDEBAR = new Color(148, 163, 184);
    private static final Color C_TEXT_ACTIVE  = Color.WHITE;

    private Color C_BG_MAIN    = new Color(241, 245, 249);
    private Color C_BG_CARD    = Color.WHITE;
    private Color C_BG_TABLE_H = new Color(224, 231, 255);
    private Color C_BG_TABLE_A = new Color(248, 250, 252);
    private Color C_TEXT_MAIN  = new Color(15,  23,  42);
    private Color C_TEXT_MUTED = new Color(100, 116, 139);
    private Color C_BORDER     = new Color(226, 232, 240);
    private boolean darkMode   = false;

    // ─── State ────────────────────────────────────────────────────────────────
    private final User currentUser;
    private final FlightController  flightController  = new FlightController();
    private final BookingController bookingController = new BookingController();

    // ─── Layout ───────────────────────────────────────────────────────────────
    private JPanel    mainContent;
    private CardLayout cardLayout;
    private JPanel    homePanel, searchPanel, bookingsPanel;

    // ─── Search fields ────────────────────────────────────────────────────────
    private JTextField txtSource, txtDestination, txtDate, txtBookingSearch;

    // ─── Tables ───────────────────────────────────────────────────────────────
    private JTable            flightTable, bookingTable;
    private DefaultTableModel flightModel, bookingModel;

    // ─── Sidebar nav ──────────────────────────────────────────────────────────
    private JLabel lblNavHome, lblNavSearch, lblNavBookings, activeNav;

    // ─── Stats ────────────────────────────────────────────────────────────────
    private JLabel lblStatBookings, lblStatActive, lblStatCancelled;

    // ─── Theme ────────────────────────────────────────────────────────────────
    private JButton btnTheme;

    // ═════════════════════════════════════════════════════════════════════════
    public UserDashboard(User user) {
        this.currentUser = user;
        applyLookAndFeel();
        buildFrame();
        loadBookings();
        refreshStats();
    }

    // ─── LAF ─────────────────────────────────────────────────────────────────
    private void applyLookAndFeel() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
    }

    // ─── Frame ───────────────────────────────────────────────────────────────
    private void buildFrame() {
        setTitle("SkyBook — Passenger Portal");
        setSize(1150, 700);
        setMinimumSize(new Dimension(960, 580));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.add(buildSidebar(),   BorderLayout.WEST);
        root.add(buildRightPane(), BorderLayout.CENTER);
        setContentPane(root);
        setVisible(true);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  SIDEBAR
    // ═════════════════════════════════════════════════════════════════════════
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(C_BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(220, 0));

        // Brand
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 22));
        brand.setBackground(C_BG_SIDEBAR);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        JLabel logo = new JLabel("✈  SkyBook");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        brand.add(logo);
        sidebar.add(brand);

        sidebar.add(thinDivider(new Color(30, 41, 59)));
        sidebar.add(Box.createVerticalStrut(12));

        // Nav items
        lblNavHome     = navItem("⊞  Home",          "HOME");
        lblNavSearch   = navItem("🔍  Search Flights", "SEARCH");
        lblNavBookings = navItem("🎫  My Bookings",    "BOOKINGS");
        sidebar.add(lblNavHome);
        sidebar.add(lblNavSearch);
        sidebar.add(lblNavBookings);
        sidebar.add(Box.createVerticalGlue());

        // Dark mode toggle
        btnTheme = new JButton("🌙  Dark Mode");
        styleGhostButton(btnTheme, C_TEXT_SIDEBAR);
        btnTheme.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnTheme.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnTheme.addActionListener(e -> toggleDarkMode());
        JPanel themeWrap = new JPanel(new BorderLayout());
        themeWrap.setBackground(C_BG_SIDEBAR);
        themeWrap.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        themeWrap.add(btnTheme);
        themeWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        sidebar.add(themeWrap);

        // User / Logout row
        JPanel userRow = new JPanel(new BorderLayout(10, 0));
        userRow.setBackground(C_BG_SIDEBAR);
        userRow.setBorder(BorderFactory.createEmptyBorder(14, 16, 18, 16));
        userRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JLabel avatar = new JLabel(initials(currentUser.getFullName()));
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        avatar.setForeground(Color.WHITE);
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(C_SUCCESS);
        avatar.setPreferredSize(new Dimension(36, 36));
        avatar.setBorder(BorderFactory.createLineBorder(new Color(22, 163, 74), 2));

        JPanel nameRow = new JPanel(new GridLayout(2, 1));
        nameRow.setBackground(C_BG_SIDEBAR);
        JLabel uName = new JLabel(currentUser.getFullName());
        uName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        uName.setForeground(Color.WHITE);
        JLabel uRole = new JLabel("Passenger");
        uRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        uRole.setForeground(C_TEXT_SIDEBAR);
        nameRow.add(uName); nameRow.add(uRole);

        JLabel logoutBtn = new JLabel("⏻");
        logoutBtn.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        logoutBtn.setForeground(C_TEXT_SIDEBAR);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setToolTipText("Logout");
        logoutBtn.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { dispose(); new LoginFrame().setVisible(true); }
            public void mouseEntered(MouseEvent e) { logoutBtn.setForeground(C_DANGER); }
            public void mouseExited(MouseEvent e)  { logoutBtn.setForeground(C_TEXT_SIDEBAR); }
        });

        userRow.add(avatar, BorderLayout.WEST);
        userRow.add(nameRow, BorderLayout.CENTER);
        userRow.add(logoutBtn, BorderLayout.EAST);
        sidebar.add(userRow);

        setActive(lblNavHome);
        return sidebar;
    }

    private JLabel navItem(String text, String key) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lbl.setForeground(C_TEXT_SIDEBAR);
        lbl.setOpaque(true);
        lbl.setBackground(C_BG_SIDEBAR);
        lbl.setBorder(BorderFactory.createEmptyBorder(11, 20, 11, 12));
        lbl.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        lbl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                setActive(lbl);
                cardLayout.show(mainContent, key);
                if ("BOOKINGS".equals(key)) loadBookings();
                if ("HOME".equals(key))     refreshStats();
            }
            public void mouseEntered(MouseEvent e) {
                if (lbl != activeNav) { lbl.setBackground(C_BG_SIDEBAR_H); lbl.setForeground(Color.WHITE); }
            }
            public void mouseExited(MouseEvent e) {
                if (lbl != activeNav) { lbl.setBackground(C_BG_SIDEBAR); lbl.setForeground(C_TEXT_SIDEBAR); }
            }
        });
        return lbl;
    }

    private void setActive(JLabel lbl) {
        if (activeNav != null) {
            activeNav.setBackground(C_BG_SIDEBAR);
            activeNav.setForeground(C_TEXT_SIDEBAR);
            activeNav.setBorder(BorderFactory.createEmptyBorder(11, 20, 11, 12));
        }
        activeNav = lbl;
        lbl.setBackground(C_ACCENT);
        lbl.setForeground(C_TEXT_ACTIVE);
        lbl.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 3, 0, 0, Color.WHITE),
            BorderFactory.createEmptyBorder(11, 17, 11, 12)
        ));
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  RIGHT PANE
    // ═════════════════════════════════════════════════════════════════════════
    private JPanel buildRightPane() {
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(C_BG_MAIN);
        right.add(buildTopBar(), BorderLayout.NORTH);

        cardLayout  = new CardLayout();
        mainContent = new JPanel(cardLayout);
        mainContent.setBackground(C_BG_MAIN);

        homePanel     = buildHomePanel();
        searchPanel   = buildSearchPanel();
        bookingsPanel = buildBookingsPanel();

        mainContent.add(homePanel,     "HOME");
        mainContent.add(searchPanel,   "SEARCH");
        mainContent.add(bookingsPanel, "BOOKINGS");

        right.add(mainContent, BorderLayout.CENTER);
        return right;
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(C_BG_CARD);
        bar.setPreferredSize(new Dimension(0, 56));
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, C_BORDER),
            BorderFactory.createEmptyBorder(0, 24, 0, 24)
        ));
        JLabel title = new JLabel("Airline Reservation System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(C_TEXT_MAIN);
        bar.add(title, BorderLayout.WEST);

        JLabel welcome = new JLabel("Welcome, " + currentUser.getFullName() + "  •  " + java.time.LocalDate.now());
        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        welcome.setForeground(C_TEXT_MUTED);
        bar.add(welcome, BorderLayout.EAST);
        return bar;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  HOME PANEL  — unique redesign
    // ═════════════════════════════════════════════════════════════════════════
    private JPanel buildHomePanel() {
        // Root uses BoxLayout Y so every child is FIXED height — no stretching
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(C_BG_MAIN);
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // ── Hero banner ──────────────────────────────────────────────────────
        JPanel hero = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // gradient background
                GradientPaint gp = new GradientPaint(
                    0, 0,             new Color(67, 56, 202),   // indigo-700
                    getWidth(), getHeight(), new Color(15, 118, 110) // teal-700
                );
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                // decorative circle top-right
                g2.setColor(new Color(255, 255, 255, 18));
                g2.fillOval(getWidth() - 120, -40, 180, 180);
                g2.fillOval(getWidth() - 60, getHeight() - 60, 120, 120);
                g2.dispose();
            }
        };
        hero.setOpaque(false);
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));
        hero.setPreferredSize(new Dimension(0, 130));
        hero.setBorder(BorderFactory.createEmptyBorder(22, 28, 22, 28));

        JPanel heroText = new JPanel(new GridLayout(3, 1, 0, 2));
        heroText.setOpaque(false);
        JLabel greet = new JLabel("Good day, " + currentUser.getFullName() + " ✈");
        greet.setFont(new Font("Segoe UI", Font.BOLD, 22));
        greet.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("Your journey begins here — search, book, and fly.");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tagline.setForeground(new Color(199, 210, 254));  // indigo-200
        JLabel dateStr = new JLabel("📅  " + java.time.LocalDate.now()
            .format(java.time.format.DateTimeFormatter.ofPattern("EEEE, MMMM d yyyy")));
        dateStr.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateStr.setForeground(new Color(167, 243, 208));  // green-200
        heroText.add(greet); heroText.add(tagline); heroText.add(dateStr);
        hero.add(heroText, BorderLayout.WEST);

        // Hero right: quick-book shortcut
        JButton heroBtn = new JButton("Search Flights  →") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255,255,255, getModel().isRollover() ? 230 : 200));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        heroBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        heroBtn.setForeground(new Color(67, 56, 202));
        heroBtn.setContentAreaFilled(false);
        heroBtn.setOpaque(false);
        heroBtn.setFocusPainted(false);
        heroBtn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        heroBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        heroBtn.addActionListener(e -> { setActive(lblNavSearch); cardLayout.show(mainContent, "SEARCH"); });
        JPanel heroRight = new JPanel(new GridBagLayout());
        heroRight.setOpaque(false);
        heroRight.add(heroBtn);
        hero.add(heroRight, BorderLayout.EAST);

        p.add(hero);
        p.add(Box.createVerticalStrut(20));

        // ── Stats row — FIXED height via wrapper ──────────────────────────────
        JLabel statsTitle = new JLabel("Your Stats");
        statsTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        statsTitle.setForeground(C_TEXT_MUTED);
        statsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        statsTitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        p.add(statsTitle);
        p.add(Box.createVerticalStrut(10));

        // Stats 3-column grid at FIXED height
        lblStatBookings  = new JLabel("—");
        lblStatActive    = new JLabel("—");
        lblStatCancelled = new JLabel("—");

        JPanel stats = new JPanel(new GridLayout(1, 3, 14, 0));
        stats.setBackground(C_BG_MAIN);
        stats.setOpaque(false);
        stats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        stats.setPreferredSize(new Dimension(0, 100));
        stats.setAlignmentX(Component.LEFT_ALIGNMENT);
        stats.add(statCard("Total Bookings", lblStatBookings,  new Color(99, 102, 241),  new Color(238,242,255)));
        stats.add(statCard("Confirmed",      lblStatActive,    new Color(34, 197,  94),  new Color(240,253,244)));
        stats.add(statCard("Cancelled",      lblStatCancelled, new Color(239,  68,  68), new Color(254,242,242)));
        p.add(stats);
        p.add(Box.createVerticalStrut(22));

        // ── Quick actions row ─────────────────────────────────────────────────
        JLabel qaTitle = new JLabel("Quick Actions");
        qaTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
        qaTitle.setForeground(C_TEXT_MUTED);
        qaTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        qaTitle.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        p.add(qaTitle);
        p.add(Box.createVerticalStrut(10));

        JPanel qaRow = new JPanel(new GridLayout(1, 3, 14, 0));
        qaRow.setOpaque(false);
        qaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        qaRow.setPreferredSize(new Dimension(0, 80));
        qaRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        qaRow.add(quickActionCard("🔍  Search Flights", "Find and compare routes", C_ACCENT,
            e -> { setActive(lblNavSearch);   cardLayout.show(mainContent, "SEARCH"); }));
        qaRow.add(quickActionCard("🎫  My Bookings",    "View your travel history", C_SUCCESS,
            e -> { setActive(lblNavBookings); cardLayout.show(mainContent, "BOOKINGS"); loadBookings(); }));
        qaRow.add(quickActionCard("📄  Download Ticket","Get your boarding pass",   C_WARNING,
            e -> { setActive(lblNavBookings); cardLayout.show(mainContent, "BOOKINGS"); loadBookings(); }));
        p.add(qaRow);
        p.add(Box.createVerticalGlue());

        return p;
    }

    /** Compact stat card: accent left-bar + icon row + big number */
    private JPanel statCard(String title, JLabel valueLbl, Color accent, Color bgTint) {
        // Use actual bgTint only in light mode; in dark mode use card bg
        Color bg = darkMode ? C_BG_CARD : bgTint;
        JPanel card = new JPanel(new BorderLayout(0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                // left accent bar
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 5, getHeight(), 4, 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(darkMode ? C_BORDER : accent.brighter(), 1, true),
            BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        top.setOpaque(false);
        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        titleLbl.setForeground(C_TEXT_MUTED);
        top.add(titleLbl);

        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 30));
        valueLbl.setForeground(accent);
        valueLbl.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));

        card.add(top,      BorderLayout.NORTH);
        card.add(valueLbl, BorderLayout.CENTER);
        return card;
    }

    /** Quick action clickable card */
    private JPanel quickActionCard(String title, String sub, Color accent, java.awt.event.ActionListener action) {
        JPanel card = new JPanel(new BorderLayout(0, 4)) {
            private boolean hover = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hover = true;  repaint(); setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); }
                    public void mouseExited(MouseEvent e)  { hover = false; repaint(); setCursor(Cursor.getDefaultCursor()); }
                    public void mouseClicked(MouseEvent e) { action.actionPerformed(null); }
                });
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hover ? accent : C_BG_CARD);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(accent, 1, true),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)
        ));

        JLabel t = new JLabel(title) {
            { addMouseListener(new MouseAdapter() { public void mouseClicked(MouseEvent e){ action.actionPerformed(null); } }); }
        };
        t.setFont(new Font("Segoe UI", Font.BOLD, 13));
        t.setForeground(accent);
        t.setOpaque(false);

        JLabel s = new JLabel(sub);
        s.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        s.setForeground(C_TEXT_MUTED);
        s.setOpaque(false);

        card.add(t, BorderLayout.NORTH);
        card.add(s, BorderLayout.SOUTH);
        return card;
    }

    private void refreshStats() {
        List<Booking> bookings = bookingController.getUserBookings(currentUser.getId());
        long confirmed  = bookings.stream().filter(b -> !"CANCELLED".equalsIgnoreCase(b.getStatus())).count();
        long cancelled  = bookings.stream().filter(b ->  "CANCELLED".equalsIgnoreCase(b.getStatus())).count();
        lblStatBookings.setText(String.valueOf(bookings.size()));
        lblStatActive.setText(String.valueOf(confirmed));
        lblStatCancelled.setText(String.valueOf(cancelled));
    }


    // ═════════════════════════════════════════════════════════════════════════
    //  SEARCH PANEL  — fixed layout + Show All button
    // ═════════════════════════════════════════════════════════════════════════
    private JPanel buildSearchPanel() {
        // BoxLayout so form card is fixed height and table fills the rest
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBackground(C_BG_MAIN);
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Heading
        JLabel heading = new JLabel("Search Flights");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heading.setForeground(C_TEXT_MAIN);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        heading.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        p.add(heading);
        p.add(Box.createVerticalStrut(14));

        // Search form card — fixed 150px height
        JPanel formCard = card();
        formCard.setLayout(new BorderLayout(0, 12));
        formCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));
        formCard.setPreferredSize(new Dimension(0, 150));
        formCard.setAlignmentX(Component.LEFT_ALIGNMENT);
        formCard.add(sectionLabel("Enter Route & Date"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridLayout(1, 5, 12, 0));
        fields.setBackground(C_BG_CARD);

        txtSource      = field();
        txtDestination = field();
        txtDate        = field();

        // Press Enter in any field to search
        java.awt.event.ActionListener doSearch = e -> searchFlights();
        txtSource.addActionListener(doSearch);
        txtDestination.addActionListener(doSearch);
        txtDate.addActionListener(doSearch);

        addFieldPair(fields, "From (City)",       txtSource);
        addFieldPair(fields, "To (City)",         txtDestination);
        addFieldPair(fields, "Date (YYYY-MM-DD)", txtDate);

        JPanel btnWrap = new JPanel(new BorderLayout(0, 4));
        btnWrap.setBackground(C_BG_CARD);
        btnWrap.add(fieldLabel(""), BorderLayout.NORTH);
        JButton btnSearch = actionButton("🔍  Search", C_ACCENT);
        btnSearch.addActionListener(doSearch);
        btnWrap.add(btnSearch, BorderLayout.CENTER);
        fields.add(btnWrap);

        JPanel allWrap = new JPanel(new BorderLayout(0, 4));
        allWrap.setBackground(C_BG_CARD);
        allWrap.add(fieldLabel(""), BorderLayout.NORTH);
        JButton btnAll = actionButton("📋  Show All", new Color(100, 116, 139));
        btnAll.addActionListener(e -> loadAllFlights());
        allWrap.add(btnAll, BorderLayout.CENTER);
        fields.add(allWrap);

        formCard.add(fields, BorderLayout.CENTER);

        JLabel hint = new JLabel("  💡 Fill all 3 fields to search a specific route  •  \"Show All\" lists every available flight");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(C_TEXT_MUTED);
        formCard.add(hint, BorderLayout.SOUTH);

        p.add(formCard);
        p.add(Box.createVerticalStrut(14));

        // Results table card — fills remaining space
        JPanel tableCard = card();
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel tableHead = new JPanel(new BorderLayout());
        tableHead.setBackground(C_BG_CARD);
        tableHead.add(sectionLabel("Available Flights"), BorderLayout.WEST);
        JButton btnBook = actionButton("🎫  Book Selected Flight", C_SUCCESS);
        btnBook.addActionListener(e -> bookFlight());
        tableHead.add(btnBook, BorderLayout.EAST);
        tableCard.add(tableHead, BorderLayout.NORTH);

        String[] cols = {"ID","Flight#","Airline","From","To","Date","Depart","Arrive","Avail. Seats","Price"};
        flightModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        flightTable = styledTable(flightModel);
        flightTable.getColumnModel().getColumn(9).setCellRenderer(new PriceRenderer());

        JScrollPane sp = new JScrollPane(flightTable);
        sp.setBorder(BorderFactory.createLineBorder(C_BORDER));
        sp.getViewport().setBackground(C_BG_CARD);
        tableCard.add(sp, BorderLayout.CENTER);

        // Wrap in a panel that fills the remaining vertical space
        JPanel tableWrap = new JPanel(new BorderLayout());
        tableWrap.setBackground(C_BG_MAIN);
        tableWrap.setAlignmentX(Component.LEFT_ALIGNMENT);
        tableWrap.add(tableCard, BorderLayout.CENTER);
        p.add(tableWrap);

        return p;
    }

    /** Loads ALL flights — no filter */
    private void loadAllFlights() {
        try {
            List<Flight> flights = flightController.getAllFlights();
            flightModel.setRowCount(0);
            for (Flight f : flights) {
                flightModel.addRow(new Object[]{
                    f.getId(), f.getFlightNumber(), f.getAirline(),
                    f.getSource(), f.getDestination(),
                    f.getDepartureDate(), f.getDepartureTime(), f.getArrivalTime(),
                    f.getAvailableSeats(), "₹" + f.getPrice().doubleValue()
                });
            }
            if (flights.isEmpty()) toast("No flights available in the system.", false);
        } catch (Exception ex) {
            toast("Error loading flights: " + ex.getMessage(), false);
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  BOOKINGS PANEL
    // ═════════════════════════════════════════════════════════════════════════
    private JPanel buildBookingsPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(C_BG_MAIN);
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel heading = new JLabel("My Bookings");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heading.setForeground(C_TEXT_MAIN);
        p.add(heading, BorderLayout.NORTH);

        JPanel card = card();
        card.setLayout(new BorderLayout(0, 12));

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setBackground(C_BG_CARD);

        JPanel leftTools = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        leftTools.setBackground(C_BG_CARD);
        JLabel searchIcon = new JLabel("🔍  ");
        searchIcon.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtBookingSearch = field();
        txtBookingSearch.setPreferredSize(new Dimension(260, 34));
        txtBookingSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filterBookings(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filterBookings(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterBookings(); }
        });
        leftTools.add(searchIcon);
        leftTools.add(txtBookingSearch);

        JPanel rightTools = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightTools.setBackground(C_BG_CARD);
        JButton btnRefresh = actionButton("⟳  Refresh",         new Color(100, 116, 139));
        JButton btnCancel  = actionButton("❌  Cancel Booking",  C_DANGER);
        JButton btnPDF     = actionButton("📄  Download Ticket", C_WARNING);
        btnRefresh.addActionListener(e -> { loadBookings(); refreshStats(); });
        btnCancel.addActionListener(e  -> cancelBooking());
        btnPDF.addActionListener(e     -> downloadTicket());
        rightTools.add(btnRefresh); rightTools.add(btnCancel); rightTools.add(btnPDF);

        toolbar.add(leftTools,  BorderLayout.WEST);
        toolbar.add(rightTools, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        // Bookings table
        String[] cols = {"ID", "Booking Ref", "Flight#", "From", "To", "Date", "Seat", "Passenger", "Status"};
        bookingModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        bookingTable = styledTable(bookingModel);
        bookingTable.getColumnModel().getColumn(8).setCellRenderer(new StatusRenderer());

        JScrollPane sp = new JScrollPane(bookingTable);
        sp.setBorder(BorderFactory.createLineBorder(C_BORDER));
        sp.getViewport().setBackground(C_BG_CARD);
        card.add(sp, BorderLayout.CENTER);

        p.add(card, BorderLayout.CENTER);
        return p;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  DATA METHODS
    // ═════════════════════════════════════════════════════════════════════════
    private void searchFlights() {
        String src  = txtSource.getText().trim();
        String dest = txtDestination.getText().trim();
        String date = txtDate.getText().trim();

        // Validate — all 3 must be filled
        if (src.isEmpty() || dest.isEmpty() || date.isEmpty()) {
            // Highlight empty fields in red
            if (src.isEmpty())  txtSource.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_DANGER, 1, true), BorderFactory.createEmptyBorder(5, 9, 5, 9)));
            if (dest.isEmpty()) txtDestination.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_DANGER, 1, true), BorderFactory.createEmptyBorder(5, 9, 5, 9)));
            if (date.isEmpty()) txtDate.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(C_DANGER, 1, true), BorderFactory.createEmptyBorder(5, 9, 5, 9)));
            toast("Please fill in From, To and Date. Or click \"Show All\" to list all flights.", false);
            return;
        }

        // Reset borders
        Border normalBorder = BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_BORDER, 1, true), BorderFactory.createEmptyBorder(5, 9, 5, 9));
        txtSource.setBorder(normalBorder);
        txtDestination.setBorder(normalBorder);
        txtDate.setBorder(normalBorder);

        try {
            // Pass inputs as-is to controller (SQL uses ILIKE or LOWER on DB side)
            // Also do a local case-insensitive fallback filter in case DB is case-sensitive
            List<Flight> flights = flightController.searchFlights(src, dest, date);

            // If DB returned nothing, try case-insensitive client-side filter from getAllFlights
            if (flights.isEmpty()) {
                List<Flight> all = flightController.getAllFlights();
                String srcL = src.toLowerCase();
                String dstL = dest.toLowerCase();
                flights = all.stream()
                    .filter(f -> f.getSource().toLowerCase().contains(srcL)
                              && f.getDestination().toLowerCase().contains(dstL)
                              && f.getDepartureDate().toString().contains(date)
                              && "ACTIVE".equalsIgnoreCase(f.getStatus()))
                    .collect(java.util.stream.Collectors.toList());
            }

            flightModel.setRowCount(0);
            for (Flight f : flights) {
                flightModel.addRow(new Object[]{
                    f.getId(), f.getFlightNumber(), f.getAirline(),
                    f.getSource(), f.getDestination(),
                    f.getDepartureDate(), f.getDepartureTime(), f.getArrivalTime(),
                    f.getAvailableSeats(), "₹" + f.getPrice().doubleValue()
                });
            }
            if (flights.isEmpty())
                toast("No flights found for \"" + src + " → " + dest + "\" on " + date
                    + ".\nTry different spelling or click \"Show All\".", false);
        } catch (Exception ex) {
            toast("Search error: " + ex.getMessage(), false);
        }
    }

    private void bookFlight() {
        int row = flightTable.getSelectedRow();
        if (row == -1) { toast("Please select a flight to book.", false); return; }

        int    flightId = (int) flightModel.getValueAt(flightTable.convertRowIndexToModel(row), 0);
        Flight flight   = flightController.getFlightById(flightId);

        SeatSelectionDialog seatDialog = new SeatSelectionDialog(this, flight, flightController);
        seatDialog.setVisible(true);
        String selectedSeat = seatDialog.getSelectedSeat();
        if (selectedSeat == null) return;

        String passengerName = JOptionPane.showInputDialog(this, "Enter passenger name:", currentUser.getFullName());
        if (passengerName == null || passengerName.trim().isEmpty()) return;

        String bookingRef = bookingController.bookFlight(currentUser.getId(), flightId, selectedSeat, passengerName.trim());
        if (bookingRef != null) {
            showBookingConfirmation(bookingRef, selectedSeat, flight);
            searchFlights();
            refreshStats();
        } else {
            toast("Booking failed. Please try again.", false);
        }
    }

    private void showBookingConfirmation(String ref, String seat, Flight f) {
        String msg = "<html><body style='font-family:Segoe UI; padding:8px'>"
            + "<b style='font-size:14px;color:#22c55e'>✅ Booking Confirmed!</b><br><br>"
            + "<table>"
            + "<tr><td><b>Booking Ref:&nbsp;</b></td><td>" + ref + "</td></tr>"
            + "<tr><td><b>Flight:&nbsp;</b></td><td>"       + f.getFlightNumber() + " — " + f.getAirline() + "</td></tr>"
            + "<tr><td><b>Route:&nbsp;</b></td><td>"        + f.getSource() + " → " + f.getDestination() + "</td></tr>"
            + "<tr><td><b>Date:&nbsp;</b></td><td>"         + f.getDepartureDate() + "</td></tr>"
            + "<tr><td><b>Seat:&nbsp;</b></td><td>"         + seat + "</td></tr>"
            + "</table></body></html>";
        JOptionPane.showMessageDialog(this, msg, "Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);
    }

    private void loadBookings() {
        bookingModel.setRowCount(0);
        for (Booking b : bookingController.getUserBookings(currentUser.getId())) {
            bookingModel.addRow(new Object[]{
                b.getId(), b.getBookingRef(), b.getFlightNumber(),
                b.getSource(), b.getDestination(), b.getDepartureDate(),
                b.getSeatNumber(), b.getPassengerName(), b.getStatus()
            });
        }
    }

    private void filterBookings() {
        String q = txtBookingSearch.getText().trim();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(bookingModel);
        bookingTable.setRowSorter(sorter);
        sorter.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + q));
    }

    private void cancelBooking() {
        int row = bookingTable.getSelectedRow();
        if (row == -1) { toast("Please select a booking to cancel.", false); return; }

        int    mRow  = bookingTable.convertRowIndexToModel(row);
        String status = bookingModel.getValueAt(mRow, 8).toString();
        if ("CANCELLED".equalsIgnoreCase(status)) { toast("This booking is already cancelled.", false); return; }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to cancel this booking?",
            "Confirm Cancellation", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            int bookingId = (int) bookingModel.getValueAt(mRow, 0);
            if (bookingController.cancelBooking(bookingId)) {
                toast("Booking cancelled successfully.", true);
                loadBookings(); refreshStats();
            } else {
                toast("Failed to cancel booking.", false);
            }
        }
    }

    private void downloadTicket() {
        int row = bookingTable.getSelectedRow();
        if (row == -1) { toast("Please select a booking first.", false); return; }

        int    mRow      = bookingTable.convertRowIndexToModel(row);
        String bookingRef = bookingModel.getValueAt(mRow, 1).toString();

        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("ticket_" + bookingRef + ".pdf"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String path = chooser.getSelectedFile().getAbsolutePath();
            if (!path.endsWith(".pdf")) path += ".pdf";
            if (bookingController.generateTicketPDF(bookingRef, path)) {
                toast("Ticket saved to: " + path, true);
            } else {
                toast("Failed to generate PDF.", false);
            }
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  DARK MODE
    // ═════════════════════════════════════════════════════════════════════════
    private void toggleDarkMode() {
        darkMode = !darkMode;
        if (darkMode) {
            C_BG_MAIN    = new Color(15,  23,  42);
            C_BG_CARD    = new Color(30,  41,  59);
            C_TEXT_MAIN  = new Color(226, 232, 240);
            C_TEXT_MUTED = new Color(148, 163, 184);
            C_BORDER     = new Color(51,  65,  85);
            C_BG_TABLE_H = new Color(49,  46, 129);
            C_BG_TABLE_A = new Color(30,  41,  59);
            btnTheme.setText("☀  Light Mode");
        } else {
            C_BG_MAIN    = new Color(241, 245, 249);
            C_BG_CARD    = Color.WHITE;
            C_TEXT_MAIN  = new Color(15,  23,  42);
            C_TEXT_MUTED = new Color(100, 116, 139);
            C_BORDER     = new Color(226, 232, 240);
            C_BG_TABLE_H = new Color(224, 231, 255);
            C_BG_TABLE_A = new Color(248, 250, 252);
            btnTheme.setText("🌙  Dark Mode");
        }
        mainContent.removeAll();
        homePanel     = buildHomePanel();
        searchPanel   = buildSearchPanel();
        bookingsPanel = buildBookingsPanel();
        mainContent.add(homePanel,     "HOME");
        mainContent.add(searchPanel,   "SEARCH");
        mainContent.add(bookingsPanel, "BOOKINGS");
        cardLayout.show(mainContent, "HOME");
        setActive(lblNavHome);
        loadBookings(); refreshStats();
        mainContent.revalidate(); mainContent.repaint();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  STYLING HELPERS  (mirrors AdminDashboard helpers exactly)
    // ═════════════════════════════════════════════════════════════════════════
    private JPanel card() {
        JPanel c = new JPanel();
        c.setBackground(C_BG_CARD);
        c.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_BORDER, 1, true),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));
        return c;
    }

    private JLabel sectionLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 14));
        l.setForeground(C_TEXT_MAIN);
        l.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
        return l;
    }

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        l.setForeground(C_TEXT_MUTED);
        return l;
    }

    private JTextField field() {
        JTextField f = new JTextField();
        f.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        f.setForeground(C_TEXT_MAIN);
        f.setBackground(C_BG_CARD);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_BORDER, 1, true),
            BorderFactory.createEmptyBorder(5, 9, 5, 9)
        ));
        f.setCaretColor(C_ACCENT);
        return f;
    }

    private void addFieldPair(JPanel grid, String label, JTextField tf) {
        JPanel wrap = new JPanel(new BorderLayout(0, 4));
        wrap.setBackground(C_BG_CARD);
        wrap.add(fieldLabel(label), BorderLayout.NORTH);
        wrap.add(tf, BorderLayout.CENTER);
        grid.add(wrap);
    }

    private JButton actionButton(String text, Color bg) {
        JButton b = new JButton(text) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isRollover() ? bg.darker() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(Color.WHITE);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFocusPainted(false);
        return b;
    }

    private void styleGhostButton(JButton b, Color fg) {
        b.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        b.setForeground(fg);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setHorizontalAlignment(SwingConstants.LEFT);
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    c.setBackground(row % 2 == 0 ? C_BG_CARD : C_BG_TABLE_A);
                } else {
                    c.setBackground(C_BG_TABLE_H);
                }
                c.setForeground(C_TEXT_MAIN);
                return c;
            }
        };
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setSelectionBackground(C_BG_TABLE_H);
        table.setSelectionForeground(C_TEXT_MAIN);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(C_ACCENT);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setBorder(BorderFactory.createEmptyBorder());
        ((DefaultTableCellRenderer) table.getTableHeader().getDefaultRenderer())
            .setHorizontalAlignment(SwingConstants.LEFT);
        table.setAutoCreateRowSorter(true);
        return table;
    }

    private JComponent thinDivider(Color col) {
        JPanel d = new JPanel();
        d.setBackground(col);
        d.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        d.setPreferredSize(new Dimension(0, 1));
        return d;
    }

    private void toast(String msg, boolean success) {
        JOptionPane.showMessageDialog(this, msg,
            success ? "✅ Success" : "❌ Notice",
            success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    private String initials(String name) {
        if (name == null || name.isBlank()) return "U";
        String[] parts = name.trim().split("\\s+");
        return parts.length >= 2
            ? String.valueOf(parts[0].charAt(0)) + parts[1].charAt(0)
            : String.valueOf(parts[0].charAt(0));
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  RENDERERS
    // ═════════════════════════════════════════════════════════════════════════
    private class StatusRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            String s = v == null ? "" : v.toString().toUpperCase();
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            switch (s) {
                case "CONFIRMED": setForeground(C_SUCCESS); break;
                case "CANCELLED": setForeground(C_DANGER);  break;
                case "PENDING":   setForeground(C_WARNING); break;
                default:          setForeground(C_TEXT_MUTED);
            }
            return this;
        }
    }

    private class PriceRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(sel ? C_TEXT_MAIN : C_ACCENT);
            setHorizontalAlignment(SwingConstants.RIGHT);
            return this;
        }
    }
}