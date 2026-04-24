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
 * Modern Admin Dashboard — redesigned with card layout, sidebar nav,
 * dark/light theme toggle, hover effects, and clean typography.
 */
public class AdminDashboard extends JFrame {

    // ─── Palette (Light theme defaults) ───────────────────────────────────────
    private static final Color C_BG_SIDEBAR   = new Color(15,  23,  42);   // slate-900
    private static final Color C_BG_SIDEBAR_H = new Color(30,  41,  59);   // slate-800 hover
    private static final Color C_ACCENT       = new Color(99, 102, 241);   // indigo-500
    private static final Color C_ACCENT_DARK  = new Color(67,  56, 202);   // indigo-700
    private static final Color C_SUCCESS      = new Color(34, 197,  94);   // green-500
    private static final Color C_DANGER       = new Color(239,  68,  68);  // red-500
    private static final Color C_WARNING      = new Color(234, 179,   8);  // yellow-500
    private static final Color C_TEXT_SIDEBAR = new Color(148, 163, 184);  // slate-400
    private static final Color C_TEXT_ACTIVE  = Color.WHITE;

    private Color C_BG_MAIN    = new Color(241, 245, 249);   // slate-100
    private Color C_BG_CARD    = Color.WHITE;
    private Color C_BG_TABLE_H = new Color(224, 231, 255);   // indigo-100
    private Color C_BG_TABLE_A = new Color(248, 250, 252);   // slate-50
    private Color C_TEXT_MAIN  = new Color(15,  23,  42);    // slate-900
    private Color C_TEXT_MUTED = new Color(100, 116, 139);   // slate-500
    private Color C_BORDER     = new Color(226, 232, 240);   // slate-200
    private boolean darkMode   = false;

    // ─── State ────────────────────────────────────────────────────────────────
    private final User currentUser;
    private final FlightController  flightController  = new FlightController();
    private final BookingController bookingController = new BookingController();

    // ─── Panels ───────────────────────────────────────────────────────────────
    private JPanel    mainContent;
    private CardLayout cardLayout;
    private JPanel    dashboardPanel, flightPanel, bookingsPanel;

    // ─── Flight form fields ───────────────────────────────────────────────────
    private JTextField txtFlightNo, txtAirline, txtSource, txtDest,
                       txtDate, txtDepTime, txtArrTime, txtSeats, txtPrice;
    private JComboBox<String> cmbStatus;

    // ─── Tables ───────────────────────────────────────────────────────────────
    private JTable            flightTable, bookingTable;
    private DefaultTableModel flightModel, bookingModel;

    // ─── Sidebar nav labels ───────────────────────────────────────────────────
    private JLabel lblNavDashboard, lblNavFlights, lblNavBookings;
    private JLabel activeNav;

    // ─── Stats labels (dashboard cards) ──────────────────────────────────────
    private JLabel lblStatFlights, lblStatBookings, lblStatActive, lblStatRevenue;

    // ─── Search ───────────────────────────────────────────────────────────────
    private JTextField txtSearch;

    // ─── Theme toggle button ──────────────────────────────────────────────────
    private JButton btnTheme;

    // ═════════════════════════════════════════════════════════════════════════
    public AdminDashboard(User user) {
        this.currentUser = user;
        applyLookAndFeel();
        buildFrame();
        loadFlights();
        loadAllBookings();
        refreshStats();
    }

    // ─── LAF ─────────────────────────────────────────────────────────────────
    private void applyLookAndFeel() {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}
        UIManager.put("OptionPane.background",       C_BG_CARD);
        UIManager.put("Panel.background",            C_BG_CARD);
        UIManager.put("OptionPane.messageForeground", C_TEXT_MAIN);
    }

    // ─── Frame ────────────────────────────────────────────────────────────────
    private void buildFrame() {
        setTitle("SkyAdmin Pro");
        setSize(1200, 720);
        setMinimumSize(new Dimension(1000, 600));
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
        sidebar.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

        // ── Brand ──
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 22));
        brand.setBackground(C_BG_SIDEBAR);
        brand.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        JLabel logo = new JLabel("✈  SkyAdmin");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        logo.setForeground(Color.WHITE);
        brand.add(logo);
        sidebar.add(brand);

        // ── Divider ──
        sidebar.add(thinDivider(new Color(30, 41, 59)));

        // ── Nav items ──
        sidebar.add(Box.createVerticalStrut(12));
        lblNavDashboard = navItem("⊞  Dashboard",  "DASHBOARD");
        lblNavFlights   = navItem("✈  Flights",     "FLIGHTS");
        lblNavBookings  = navItem("📋  Bookings",    "BOOKINGS");
        sidebar.add(lblNavDashboard);
        sidebar.add(lblNavFlights);
        sidebar.add(lblNavBookings);
        sidebar.add(Box.createVerticalGlue());

        // ── Theme toggle ──
        btnTheme = new JButton("🌙  Dark Mode");
        styleGhostButton(btnTheme, C_TEXT_SIDEBAR);
        btnTheme.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btnTheme.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnTheme.addActionListener(e -> toggleDarkMode());
        JPanel themeWrap = new JPanel(new BorderLayout());
        themeWrap.setBackground(C_BG_SIDEBAR);
        themeWrap.setBorder(BorderFactory.createEmptyBorder(0, 12, 8, 12));
        themeWrap.add(btnTheme);
        themeWrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        sidebar.add(themeWrap);

        // ── User / Logout ──
        JPanel userRow = new JPanel(new BorderLayout(10, 0));
        userRow.setBackground(C_BG_SIDEBAR);
        userRow.setBorder(BorderFactory.createEmptyBorder(14, 16, 18, 16));
        userRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

        JLabel avatar = new JLabel(initials(currentUser.getFullName()));
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 13));
        avatar.setForeground(Color.WHITE);
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setOpaque(true);
        avatar.setBackground(C_ACCENT);
        avatar.setPreferredSize(new Dimension(36, 36));
        avatar.setBorder(BorderFactory.createLineBorder(C_ACCENT_DARK, 2));

        JPanel nameRow = new JPanel(new GridLayout(2, 1));
        nameRow.setBackground(C_BG_SIDEBAR);
        JLabel uName = new JLabel(currentUser.getFullName());
        uName.setFont(new Font("Segoe UI", Font.BOLD, 12));
        uName.setForeground(Color.WHITE);
        JLabel uRole = new JLabel("Administrator");
        uRole.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        uRole.setForeground(C_TEXT_SIDEBAR);
        nameRow.add(uName); nameRow.add(uRole);

        JLabel logoutBtn = new JLabel("⏻");
        logoutBtn.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        logoutBtn.setForeground(C_TEXT_SIDEBAR);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setToolTipText("Logout");
        logoutBtn.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { logout(); }
            public void mouseEntered(MouseEvent e) { logoutBtn.setForeground(C_DANGER); }
            public void mouseExited(MouseEvent e)  { logoutBtn.setForeground(C_TEXT_SIDEBAR); }
        });

        userRow.add(avatar, BorderLayout.WEST);
        userRow.add(nameRow, BorderLayout.CENTER);
        userRow.add(logoutBtn, BorderLayout.EAST);
        sidebar.add(userRow);

        // activate default
        setActive(lblNavDashboard);
        return sidebar;
    }

    private JLabel navItem(String text, String panelKey) {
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
                cardLayout.show(mainContent, panelKey);
                if ("FLIGHTS".equals(panelKey))  loadFlights();
                if ("BOOKINGS".equals(panelKey)) loadAllBookings();
                if ("DASHBOARD".equals(panelKey)) refreshStats();
            }
            public void mouseEntered(MouseEvent e) {
                if (lbl != activeNav) {
                    lbl.setBackground(C_BG_SIDEBAR_H);
                    lbl.setForeground(Color.WHITE);
                }
            }
            public void mouseExited(MouseEvent e) {
                if (lbl != activeNav) {
                    lbl.setBackground(C_BG_SIDEBAR);
                    lbl.setForeground(C_TEXT_SIDEBAR);
                }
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

        dashboardPanel = buildDashboardPanel();
        flightPanel    = buildFlightPanel();
        bookingsPanel  = buildBookingsPanel();

        mainContent.add(dashboardPanel, "DASHBOARD");
        mainContent.add(flightPanel,    "FLIGHTS");
        mainContent.add(bookingsPanel,  "BOOKINGS");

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
        JLabel title = new JLabel("Flight Management System");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(C_TEXT_MAIN);
        bar.add(title, BorderLayout.WEST);

        JLabel clock = new JLabel(java.time.LocalDate.now().toString());
        clock.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        clock.setForeground(C_TEXT_MUTED);
        bar.add(clock, BorderLayout.EAST);
        return bar;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  DASHBOARD PANEL
    // ═════════════════════════════════════════════════════════════════════════
    private JPanel buildDashboardPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 0));
        p.setBackground(C_BG_MAIN);
        p.setBorder(BorderFactory.createEmptyBorder(28, 28, 28, 28));

        JLabel heading = new JLabel("Overview");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(C_TEXT_MAIN);
        heading.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        p.add(heading, BorderLayout.NORTH);

        // Stats grid
        JPanel stats = new JPanel(new GridLayout(1, 4, 16, 0));
        stats.setBackground(C_BG_MAIN);
        stats.setPreferredSize(new Dimension(0, 120));

        lblStatFlights  = new JLabel("—");
        lblStatBookings = new JLabel("—");
        lblStatActive   = new JLabel("—");
        lblStatRevenue  = new JLabel("—");

        stats.add(statCard("Total Flights",   lblStatFlights,  "✈", C_ACCENT));
        stats.add(statCard("Total Bookings",  lblStatBookings, "📋", C_SUCCESS));
        stats.add(statCard("Active Flights",  lblStatActive,   "🟢", C_WARNING));
        stats.add(statCard("Est. Revenue",    lblStatRevenue,  "₹", new Color(168, 85, 247)));

        p.add(stats, BorderLayout.CENTER);

        // Quick info
        JPanel info = new JPanel(new BorderLayout());
        info.setBackground(C_BG_MAIN);
        info.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        JLabel tip = new JLabel("Use the sidebar to manage flights and bookings.");
        tip.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        tip.setForeground(C_TEXT_MUTED);
        info.add(tip, BorderLayout.NORTH);
        p.add(info, BorderLayout.SOUTH);
        return p;
    }

    private JPanel statCard(String title, JLabel valueLbl, String icon, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(C_BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_BORDER, 1, true),
            BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JLabel iconLbl = new JLabel(icon + "  " + title);
        iconLbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        iconLbl.setForeground(C_TEXT_MUTED);

        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 32));
        valueLbl.setForeground(accent);

        card.add(iconLbl, BorderLayout.NORTH);
        card.add(valueLbl, BorderLayout.CENTER);
        return card;
    }

    private void refreshStats() {
        List<Flight>  flights  = flightController.getAllFlights();
        List<Booking> bookings = bookingController.getAllBookings();
        long active = flights.stream().filter(f -> "ACTIVE".equals(f.getStatus())).count();
        double rev = bookings.stream()
            .filter(b -> !"CANCELLED".equalsIgnoreCase(b.getStatus()))
            .mapToDouble(b -> {
                Flight f = flights.stream()
                    .filter(ff -> ff.getFlightNumber().equals(b.getFlightNumber()))
                    .findFirst().orElse(null);
                return f != null ? f.getPrice().doubleValue() : 0;
            }).sum();

        lblStatFlights.setText(String.valueOf(flights.size()));
        lblStatBookings.setText(String.valueOf(bookings.size()));
        lblStatActive.setText(String.valueOf(active));
        lblStatRevenue.setText("₹" + String.format("%,.0f", rev));
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  FLIGHT PANEL
    // ═════════════════════════════════════════════════════════════════════════
    private JPanel buildFlightPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(C_BG_MAIN);
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // ── Section heading ──
        JLabel heading = new JLabel("Manage Flights");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heading.setForeground(C_TEXT_MAIN);
        p.add(heading, BorderLayout.NORTH);

        // ── Form card ──
        JPanel formCard = buildFlightFormCard();
        p.add(formCard, BorderLayout.CENTER);

        // ── Table card ──
        JPanel tableCard = buildFlightTableCard();
        p.add(tableCard, BorderLayout.SOUTH);

        return p;
    }

    private JPanel buildFlightFormCard() {
        JPanel card = card();
        card.setLayout(new BorderLayout(0, 14));
        card.setPreferredSize(new Dimension(0, 230));

        JLabel lbl = sectionLabel("Flight Details");
        card.add(lbl, BorderLayout.NORTH);

        // Grid of fields
        JPanel grid = new JPanel(new GridLayout(3, 6, 10, 10));
        grid.setBackground(C_BG_CARD);

        txtFlightNo = field(); txtAirline = field(); txtSource = field();
        txtDest     = field(); txtDate    = field(); txtDepTime = field();
        txtArrTime  = field(); txtSeats   = field(); txtPrice  = field();
        cmbStatus   = new JComboBox<>(new String[]{"ACTIVE", "CANCELLED"});
        styleCombo(cmbStatus);

        addFieldPair(grid, "Flight No", txtFlightNo);
        addFieldPair(grid, "Airline", txtAirline);
        addFieldPair(grid, "Source", txtSource);
        addFieldPair(grid, "Destination", txtDest);
        addFieldPair(grid, "Date (YYYY-MM-DD)", txtDate);
        addFieldPair(grid, "Depart (HH:MM)", txtDepTime);
        addFieldPair(grid, "Arrive (HH:MM)", txtArrTime);
        addFieldPair(grid, "Total Seats", txtSeats);
        addFieldPair(grid, "Price (₹)", txtPrice);

        JPanel statusWrap = new JPanel(new BorderLayout(0, 4));
        statusWrap.setBackground(C_BG_CARD);
        statusWrap.add(fieldLabel("Status"), BorderLayout.NORTH);
        statusWrap.add(cmbStatus, BorderLayout.CENTER);
        grid.add(statusWrap);

        // padding spacers
        grid.add(new JLabel()); grid.add(new JLabel());
        grid.setOpaque(false);
        card.add(grid, BorderLayout.CENTER);

        // Buttons row
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.setBackground(C_BG_CARD);

        JButton btnAdd    = actionButton("➕  Add",     C_SUCCESS);
        JButton btnUpdate = actionButton("✏  Update",   C_ACCENT);
        JButton btnDelete = actionButton("🗑  Delete",   C_DANGER);
        JButton btnRef    = actionButton("⟳  Refresh",  new Color(100,116,139));
        JButton btnClear  = ghostButton("Clear");

        btnAdd.addActionListener(e    -> addFlight());
        btnUpdate.addActionListener(e -> updateFlight());
        btnDelete.addActionListener(e -> deleteFlight());
        btnRef.addActionListener(e    -> { loadFlights(); refreshStats(); });
        btnClear.addActionListener(e  -> clearFlightForm());

        btnRow.add(btnAdd); btnRow.add(btnUpdate); btnRow.add(btnDelete);
        btnRow.add(btnRef); btnRow.add(btnClear);
        card.add(btnRow, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildFlightTableCard() {
        JPanel card = card();
        card.setLayout(new BorderLayout(0, 12));

        JLabel lbl = sectionLabel("All Flights");
        card.add(lbl, BorderLayout.NORTH);

        String[] cols = {"ID","Flight#","Airline","From","To","Date","Depart","Arrive","Seats","Avail","Price","Status"};
        flightModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        flightTable = styledTable(flightModel);
        flightTable.getSelectionModel().addListSelectionListener(e -> populateFlightForm());

        // Status column coloring
        flightTable.getColumnModel().getColumn(11).setCellRenderer(new StatusRenderer());

        card.add(new JScrollPane(flightTable) {{
            setBorder(BorderFactory.createLineBorder(C_BORDER));
            getViewport().setBackground(C_BG_CARD);
        }}, BorderLayout.CENTER);
        return card;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  BOOKINGS PANEL
    // ═════════════════════════════════════════════════════════════════════════
    private JPanel buildBookingsPanel() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(C_BG_MAIN);
        p.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel heading = new JLabel("All Bookings");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heading.setForeground(C_TEXT_MAIN);
        p.add(heading, BorderLayout.NORTH);

        JPanel card = card();
        card.setLayout(new BorderLayout(0, 12));

        // Search bar
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        searchRow.setBackground(C_BG_CARD);
        txtSearch = field();
        txtSearch.setPreferredSize(new Dimension(280, 34));
        txtSearch.putClientProperty("JTextField.placeholderText", "Search bookings...");
        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e)  { filterBookings(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e)  { filterBookings(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { filterBookings(); }
        });
        JLabel searchIcon = new JLabel("🔍  ");
        searchIcon.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchRow.add(searchIcon);
        searchRow.add(txtSearch);
        searchRow.add(Box.createHorizontalStrut(12));
        JButton btnRefB = actionButton("⟳  Refresh", new Color(100,116,139));
        btnRefB.addActionListener(e -> { loadAllBookings(); refreshStats(); });
        searchRow.add(btnRefB);
        card.add(searchRow, BorderLayout.NORTH);

        String[] cols = {"ID","Ref","User","Flight#","From","To","Date","Seat","Passenger","Status"};
        bookingModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        bookingTable = styledTable(bookingModel);
        bookingTable.getColumnModel().getColumn(9).setCellRenderer(new StatusRenderer());

        card.add(new JScrollPane(bookingTable) {{
            setBorder(BorderFactory.createLineBorder(C_BORDER));
            getViewport().setBackground(C_BG_CARD);
        }}, BorderLayout.CENTER);

        p.add(card, BorderLayout.CENTER);
        return p;
    }

    private void filterBookings() {
        String q = txtSearch.getText().trim().toLowerCase();
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(bookingModel);
        bookingTable.setRowSorter(sorter);
        sorter.setRowFilter(q.isEmpty() ? null : RowFilter.regexFilter("(?i)" + q));
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  DATA METHODS
    // ═════════════════════════════════════════════════════════════════════════
    private void loadFlights() {
        flightModel.setRowCount(0);
        for (Flight f : flightController.getAllFlights()) {
            flightModel.addRow(new Object[]{
                f.getId(), f.getFlightNumber(), f.getAirline(), f.getSource(), f.getDestination(),
                f.getDepartureDate(), f.getDepartureTime(), f.getArrivalTime(),
                f.getTotalSeats(), f.getAvailableSeats(), "₹" + f.getPrice().doubleValue(), f.getStatus()
            });
        }
    }

    private void loadAllBookings() {
        bookingModel.setRowCount(0);
        for (Booking b : bookingController.getAllBookings()) {
            bookingModel.addRow(new Object[]{
                b.getId(), b.getBookingRef(), b.getUsername(), b.getFlightNumber(),
                b.getSource(), b.getDestination(), b.getDepartureDate(),
                b.getSeatNumber(), b.getPassengerName(), b.getStatus()
            });
        }
    }

    private void populateFlightForm() {
        int row = flightTable.getSelectedRow();
        if (row == -1) return;
        int model = flightTable.convertRowIndexToModel(row);
        txtFlightNo.setText(flightModel.getValueAt(model, 1).toString());
        txtAirline.setText(flightModel.getValueAt(model, 2).toString());
        txtSource.setText(flightModel.getValueAt(model, 3).toString());
        txtDest.setText(flightModel.getValueAt(model, 4).toString());
        txtDate.setText(flightModel.getValueAt(model, 5).toString());
        txtDepTime.setText(flightModel.getValueAt(model, 6).toString().substring(0, 5));
        txtArrTime.setText(flightModel.getValueAt(model, 7).toString().substring(0, 5));
        txtSeats.setText(flightModel.getValueAt(model, 8).toString());
        txtPrice.setText(flightModel.getValueAt(model, 10).toString().replace("₹", ""));
        cmbStatus.setSelectedItem(flightModel.getValueAt(model, 11).toString());
    }

    private void addFlight() {
        if (!validateFlight()) return;
        try {
            boolean ok = flightController.addFlight(
                txtFlightNo.getText().trim(), txtAirline.getText().trim(),
                txtSource.getText().trim(),   txtDest.getText().trim(),
                txtDate.getText().trim(),     txtDepTime.getText().trim(), txtArrTime.getText().trim(),
                Integer.parseInt(txtSeats.getText().trim()),
                Double.parseDouble(txtPrice.getText().trim())
            );
            if (ok) { toast("Flight added successfully!", true);  loadFlights(); clearFlightForm(); refreshStats(); }
            else      toast("Failed to add flight.", false);
        } catch (Exception ex) { toast("Error: " + ex.getMessage(), false); }
    }

    private void updateFlight() {
        int row = flightTable.getSelectedRow();
        if (row == -1) { toast("Please select a flight to update.", false); return; }
        if (!validateFlight()) return;
        try {
            int id = (int) flightModel.getValueAt(flightTable.convertRowIndexToModel(row), 0);
            boolean ok = flightController.updateFlight(id,
                txtFlightNo.getText().trim(), txtAirline.getText().trim(),
                txtSource.getText().trim(),   txtDest.getText().trim(),
                txtDate.getText().trim(),     txtDepTime.getText().trim(), txtArrTime.getText().trim(),
                Integer.parseInt(txtSeats.getText().trim()),
                Double.parseDouble(txtPrice.getText().trim()),
                cmbStatus.getSelectedItem().toString()
            );
            if (ok) { toast("Flight updated!", true); loadFlights(); refreshStats(); }
            else      toast("Update failed.", false);
        } catch (Exception ex) { toast("Error: " + ex.getMessage(), false); }
    }

    private void deleteFlight() {
        int row = flightTable.getSelectedRow();
        if (row == -1) { toast("Select a flight to delete.", false); return; }
        int c = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this flight?", "Confirm Delete",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (c == JOptionPane.YES_OPTION) {
            int id = (int) flightModel.getValueAt(flightTable.convertRowIndexToModel(row), 0);
            if (flightController.deleteFlight(id)) {
                toast("Flight deleted.", true); loadFlights(); clearFlightForm(); refreshStats();
            } else toast("Delete failed.", false);
        }
    }

    private boolean validateFlight() {
        JTextField[] fields = {txtFlightNo, txtAirline, txtSource, txtDest,
                               txtDate, txtDepTime, txtArrTime, txtSeats, txtPrice};
        for (JTextField f : fields) {
            if (f.getText().trim().isEmpty()) {
                toast("All fields are required.", false);
                f.requestFocus();
                f.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(C_DANGER, 1, true),
                    BorderFactory.createEmptyBorder(4, 8, 4, 8)
                ));
                return false;
            }
            f.setBorder(fieldBorder());
        }
        try { Integer.parseInt(txtSeats.getText().trim()); }
        catch (NumberFormatException e) { toast("Seats must be a number.", false); return false; }
        try { Double.parseDouble(txtPrice.getText().trim()); }
        catch (NumberFormatException e) { toast("Price must be a number.", false); return false; }
        return true;
    }

    private void clearFlightForm() {
        for (JTextField f : new JTextField[]{txtFlightNo, txtAirline, txtSource, txtDest,
                                              txtDate, txtDepTime, txtArrTime, txtSeats, txtPrice}) {
            f.setText(""); f.setBorder(fieldBorder());
        }
        cmbStatus.setSelectedIndex(0);
        flightTable.clearSelection();
    }

    private void logout() {
        dispose();
        new LoginFrame().setVisible(true);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  DARK MODE TOGGLE
    // ═════════════════════════════════════════════════════════════════════════
    private void toggleDarkMode() {
        darkMode = !darkMode;
        if (darkMode) {
            C_BG_MAIN    = new Color(15,  23,  42);
            C_BG_CARD    = new Color(30,  41,  59);
            C_TEXT_MAIN  = new Color(226, 232, 240);
            C_TEXT_MUTED = new Color(148, 163, 184);
            C_BORDER     = new Color(51,  65,  85);
            C_BG_TABLE_H = new Color(49,  46,  129);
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
        SwingUtilities.updateComponentTreeUI(this);
        // Rebuild panels to pick up new colors
        mainContent.removeAll();
        dashboardPanel = buildDashboardPanel();
        flightPanel    = buildFlightPanel();
        bookingsPanel  = buildBookingsPanel();
        mainContent.add(dashboardPanel, "DASHBOARD");
        mainContent.add(flightPanel,    "FLIGHTS");
        mainContent.add(bookingsPanel,  "BOOKINGS");
        cardLayout.show(mainContent, "DASHBOARD");
        setActive(lblNavDashboard);
        loadFlights(); loadAllBookings(); refreshStats();
        mainContent.revalidate(); mainContent.repaint();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  STYLING HELPERS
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
        f.setBorder(fieldBorder());
        f.setCaretColor(C_ACCENT);
        return f;
    }

    private Border fieldBorder() {
        return BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_BORDER, 1, true),
            BorderFactory.createEmptyBorder(5, 9, 5, 9)
        );
    }

    private void styleCombo(JComboBox<String> cb) {
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cb.setBackground(C_BG_CARD);
        cb.setForeground(C_TEXT_MAIN);
        cb.setBorder(BorderFactory.createLineBorder(C_BORDER, 1, true));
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

    private JButton ghostButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        b.setForeground(C_TEXT_MUTED);
        b.setContentAreaFilled(false);
        b.setOpaque(false);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(C_BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 14, 6, 14)
        ));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setFocusPainted(false);
        b.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { b.setForeground(C_TEXT_MAIN); }
            public void mouseExited(MouseEvent e)  { b.setForeground(C_TEXT_MUTED); }
        });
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

    /** Toast-style notification using JOptionPane */
    private void toast(String msg, boolean success) {
        JOptionPane.showMessageDialog(this, msg,
            success ? "✅ Success" : "❌ Error",
            success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
    }

    private String initials(String name) {
        if (name == null || name.isBlank()) return "A";
        String[] parts = name.trim().split("\\s+");
        return parts.length >= 2
            ? String.valueOf(parts[0].charAt(0)) + parts[1].charAt(0)
            : String.valueOf(parts[0].charAt(0));
    }

    // ─── Status Renderer ─────────────────────────────────────────────────────
    private class StatusRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(
                JTable t, Object v, boolean sel, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, focus, row, col);
            String s = v == null ? "" : v.toString().toUpperCase();
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(new Font("Segoe UI", Font.BOLD, 11));
            switch (s) {
                case "ACTIVE":    setForeground(C_SUCCESS); break;
                case "CANCELLED": setForeground(C_DANGER);  break;
                case "CONFIRMED": setForeground(C_ACCENT);  break;
                default:          setForeground(C_TEXT_MUTED);
            }
            return this;
        }
    }
}