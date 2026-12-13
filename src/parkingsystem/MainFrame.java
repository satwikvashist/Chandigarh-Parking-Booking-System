package parkingsystem;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.Date;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;

/**
 * Complete 3-Tab Workspace:
 *   Tab 1: Book a Spot (Calendar Date + Time + Fee Estimate + Chandigarh Sector)
 *   Tab 2: Chandigarh Locations (Live Spot Counts, Summary & Status Colors)
 *   Tab 3: My Bookings & Filter (View, Filter, Parking Pass Receipt & Cancel)
 */
public class MainFrame extends javax.swing.JFrame {

    private final User currentUser;

    // Shared DAOs
    private final LocationDAO locationDAO = new LocationDAO();
    private final BookingDAO  bookingDAO  = new BookingDAO();

    // Tab 1: Book Spot components
    private JComboBox<Location> locationCombo;
    private JLabel              availSpotsLabel;
    private JSpinner            dateSpinner;
    private JSpinner            startHourSpinner, startMinSpinner;
    private JSpinner            endHourSpinner,   endMinSpinner;
    private JTextField          vehicleNumField;
    private JComboBox<String>   vehicleTypeCombo;
    private JLabel              estimatedFeeLabel;

    // Tab 2: Locations table & summary
    private DefaultTableModel   locationsModel;
    private JLabel              summaryLabel;

    // Tab 3: My Bookings + Filter
    private JCheckBox           useDateFilter;
    private JSpinner            filterDateSpinner;
    private JComboBox<String>   filterLocationCombo;
    private JTable              bookingsTable;
    private DefaultTableModel   bookingsModel;

    public MainFrame(User user) {
        this.currentUser = user;
        initComponents();
        refreshAllTabs();
        setLocationRelativeTo(null);
        setTitle("Chandigarh Parking System - " + user.getFullName());
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());

        // ---- Top Header ----
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(25, 118, 210));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel titleLbl = new JLabel("Chandigarh Parking Booking System");
        titleLbl.setFont(new Font("Segoe UI", Font.BOLD, 19));
        titleLbl.setForeground(Color.WHITE);

        JPanel userBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        userBar.setOpaque(false);
        JLabel userLbl = new JLabel(currentUser.getFullName() + " (" + currentUser.getPhone() + ")");
        userLbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        userLbl.setForeground(new Color(225, 240, 255));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            dispose();
        });
        userBar.add(userLbl);
        userBar.add(logoutBtn);

        headerPanel.add(titleLbl, BorderLayout.WEST);
        headerPanel.add(userBar,  BorderLayout.EAST);

        // ---- Tabbed Workspace ----
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.addTab("Book a Spot",          createBookSpotPanel());
        tabs.addTab("Chandigarh Locations", createLocationsPanel());
        tabs.addTab("My Bookings",          createBookingsPanel());

        root.add(headerPanel, BorderLayout.NORTH);
        root.add(tabs,        BorderLayout.CENTER);

        setContentPane(root);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(880, 590);
        setResizable(false);
    }

    // =========================================================
    // TAB 1: BOOK A PARKING SPOT
    // =========================================================
    private JPanel createBookSpotPanel() {
        JPanel panel     = new JPanel(new BorderLayout());
        JPanel formPanel = new JPanel(new GridBagLayout());
        JPanel btnPanel  = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 14));

        locationCombo = new JComboBox<>();
        locationCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        locationCombo.setPreferredSize(new Dimension(280, 32));
        locationCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Location loc) {
                    setText(loc.getLocationName() + "  [" + loc.getAvailableSpots()
                            + "/" + loc.getTotalSpots() + " free]");
                    if (loc.getAvailableSpots() == 0 && !isSelected) {
                        setForeground(Color.RED);
                    }
                }
                return this;
            }
        });
        locationCombo.addActionListener(e -> updateSpotsLabel());

        availSpotsLabel = new JLabel(" ");
        availSpotsLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Built-in Calendar Date Picker (JSpinner)
        SpinnerDateModel dateModel = new SpinnerDateModel();
        dateModel.setValue(Calendar.getInstance().getTime());
        dateSpinner = new JSpinner(dateModel);
        dateSpinner.setEditor(new JSpinner.DateEditor(dateSpinner, "dd-MMM-yyyy"));
        dateSpinner.setPreferredSize(new Dimension(180, 30));
        dateSpinner.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Time Spinners
        startHourSpinner = new JSpinner(new SpinnerNumberModel(9,  0, 23, 1));
        startMinSpinner  = new JSpinner(new SpinnerNumberModel(0,  0, 59, 5));
        endHourSpinner   = new JSpinner(new SpinnerNumberModel(11, 0, 23, 1));
        endMinSpinner    = new JSpinner(new SpinnerNumberModel(0,  0, 59, 5));

        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        timePanel.setOpaque(false);
        timePanel.add(startHourSpinner);
        timePanel.add(new JLabel(":"));
        timePanel.add(startMinSpinner);
        timePanel.add(new JLabel("  to  "));
        timePanel.add(endHourSpinner);
        timePanel.add(new JLabel(":"));
        timePanel.add(endMinSpinner);

        for (JSpinner s : new JSpinner[]{startHourSpinner, startMinSpinner, endHourSpinner, endMinSpinner}) {
            s.setPreferredSize(new Dimension(58, 30));
            s.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        }

        vehicleNumField = new JTextField();
        vehicleNumField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        vehicleNumField.setPreferredSize(new Dimension(280, 30));
        vehicleNumField.setToolTipText("Example: CH01AB1234");

        vehicleTypeCombo = new JComboBox<>(new String[]{"Four Wheeler", "Two Wheeler", "Heavy Vehicle"});
        vehicleTypeCombo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        vehicleTypeCombo.setPreferredSize(new Dimension(280, 30));

        estimatedFeeLabel = new JLabel(" ");
        estimatedFeeLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        estimatedFeeLabel.setForeground(new Color(25, 118, 210));

        vehicleTypeCombo.addActionListener(e -> updateFeeLabel());
        for (JSpinner s : new JSpinner[]{startHourSpinner, startMinSpinner, endHourSpinner, endMinSpinner}) {
            s.addChangeListener(e -> updateFeeLabel());
        }
        updateFeeLabel();

        GridBagConstraints lblGbc = new GridBagConstraints();
        lblGbc.anchor = GridBagConstraints.WEST;
        lblGbc.insets = new Insets(9, 20, 9, 12);

        GridBagConstraints fldGbc = new GridBagConstraints();
        fldGbc.anchor  = GridBagConstraints.WEST;
        fldGbc.insets  = new Insets(9, 0, 9, 20);
        fldGbc.fill    = GridBagConstraints.HORIZONTAL;
        fldGbc.weightx = 1.0;

        Object[][] rows = {
            {"Chandigarh Location:", locationCombo},
            {"Spot Status:",         availSpotsLabel},
            {"Booking Date:",        dateSpinner},
            {"Time Slot (HH:MM):",   timePanel},
            {"Vehicle Number:",      vehicleNumField},
            {"Vehicle Type:",        vehicleTypeCombo},
            {"Estimated Fee:",       estimatedFeeLabel}
        };

        Font labelFont = new Font("Segoe UI", Font.BOLD, 13);
        for (int i = 0; i < rows.length; i++) {
            JLabel lbl = new JLabel((String) rows[i][0]);
            lbl.setFont(labelFont);
            lblGbc.gridx = 0; lblGbc.gridy = i;
            fldGbc.gridx = 1; fldGbc.gridy = i;
            formPanel.add(lbl,                 lblGbc);
            formPanel.add((Component) rows[i][1], fldGbc);
        }
        formPanel.setBorder(BorderFactory.createEmptyBorder(15, 110, 5, 110));

        JButton confirmBtn = new JButton("Confirm Booking");
        confirmBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        confirmBtn.setBackground(new Color(25, 118, 210));
        confirmBtn.setForeground(Color.WHITE);
        confirmBtn.setPreferredSize(new Dimension(180, 40));
        confirmBtn.addActionListener(e -> handleBooking());
        btnPanel.add(confirmBtn);

        panel.add(formPanel, BorderLayout.CENTER);
        panel.add(btnPanel,  BorderLayout.SOUTH);
        return panel;
    }

    // =========================================================
    // TAB 2: CHANDIGARH LOCATIONS LIVE AVAILABILITY
    // =========================================================
    private JPanel createLocationsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 4));
        addLegendChip(legend, new Color(200, 230, 201), "Available");
        addLegendChip(legend, new Color(255, 236, 179), "Almost Full (<5)");
        addLegendChip(legend, new Color(255, 205, 210), "FULL (0)");

        String[] cols = {"Location", "Total Spots", "Available", "Occupied", "Status"};
        locationsModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable locTable = new JTable(locationsModel);
        locTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        locTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        locTable.setRowHeight(28);
        locTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (!sel) {
                    int avail = (int) t.getValueAt(row, 2);
                    c.setBackground(avail == 0 ? new Color(255, 205, 210)
                                  : avail < 5  ? new Color(255, 236, 179)
                                               : new Color(200, 230, 201));
                }
                return c;
            }
        });

        summaryLabel = new JLabel("Loading Chandigarh capacity...");
        summaryLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        summaryLabel.setForeground(new Color(30, 41, 59));

        JButton refreshBtn = new JButton("Refresh Counts");
        refreshBtn.addActionListener(e -> refreshAllTabs());
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(summaryLabel, BorderLayout.WEST);
        bottom.add(refreshBtn,   BorderLayout.EAST);

        panel.add(legend,                    BorderLayout.NORTH);
        panel.add(new JScrollPane(locTable), BorderLayout.CENTER);
        panel.add(bottom,                    BorderLayout.SOUTH);
        return panel;
    }

    // =========================================================
    // TAB 3: MY BOOKINGS + DATE/LOCATION FILTER + CANCEL
    // =========================================================
    private JPanel createBookingsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // Filter bar
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filterBar.setBorder(BorderFactory.createTitledBorder("Filter My Bookings"));

        useDateFilter = new JCheckBox("Date:");
        SpinnerDateModel fDateModel = new SpinnerDateModel();
        fDateModel.setValue(new java.util.Date());
        filterDateSpinner = new JSpinner(fDateModel);
        filterDateSpinner.setEditor(new JSpinner.DateEditor(filterDateSpinner, "dd-MMM-yyyy"));
        filterDateSpinner.setPreferredSize(new Dimension(135, 28));
        filterDateSpinner.setEnabled(false);
        useDateFilter.addActionListener(e -> filterDateSpinner.setEnabled(useDateFilter.isSelected()));

        filterLocationCombo = new JComboBox<>();
        filterLocationCombo.setPreferredSize(new Dimension(200, 28));

        JButton filterBtn  = new JButton("Filter");
        JButton showAllBtn = new JButton("Show All");
        filterBtn.addActionListener(e -> loadUserBookings());
        showAllBtn.addActionListener(e -> {
            useDateFilter.setSelected(false);
            filterDateSpinner.setEnabled(false);
            if (filterLocationCombo.getItemCount() > 0) filterLocationCombo.setSelectedIndex(0);
            loadUserBookings();
        });

        filterBar.add(useDateFilter);
        filterBar.add(filterDateSpinner);
        filterBar.add(new JLabel("Location:"));
        filterBar.add(filterLocationCombo);
        filterBar.add(filterBtn);
        filterBar.add(showAllBtn);

        // Bookings table (cols 0 & 1 are hidden booking_id & location_id)
        String[] cols = {"ID", "LocID", "Location", "Vehicle No.", "Type", "Date", "Start", "End", "Spot #", "Status"};
        bookingsModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        bookingsTable = new JTable(bookingsModel);
        bookingsTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        bookingsTable.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        bookingsTable.setRowHeight(26);
        bookingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookingsTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (!sel) {
                    String status = (String) t.getValueAt(row, 9);
                    c.setBackground("Cancelled".equals(status) ? new Color(255, 235, 235)
                                  : "Active".equals(status)    ? new Color(232, 245, 233)
                                                               : Color.WHITE);
                }
                return c;
            }
        });
        // Hide ID and LocID columns
        for (int c : new int[]{0, 1}) {
            bookingsTable.getColumnModel().getColumn(c).setMinWidth(0);
            bookingsTable.getColumnModel().getColumn(c).setMaxWidth(0);
            bookingsTable.getColumnModel().getColumn(c).setWidth(0);
        }

        // Bottom actions
        JButton ticketBtn = new JButton("View Parking Ticket");
        ticketBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        ticketBtn.setBackground(new Color(25, 118, 210));
        ticketBtn.setForeground(Color.WHITE);
        ticketBtn.addActionListener(e -> handleViewTicket());

        JButton cancelBtn = new JButton("Cancel Selected Booking");
        cancelBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        cancelBtn.setBackground(new Color(198, 40, 40));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.addActionListener(e -> handleCancelBooking());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        bottom.add(ticketBtn);
        bottom.add(cancelBtn);

        panel.add(filterBar,                     BorderLayout.NORTH);
        panel.add(new JScrollPane(bookingsTable), BorderLayout.CENTER);
        panel.add(bottom,                        BorderLayout.SOUTH);
        return panel;
    }

    // =========================================================
    // BUSINESS ACTIONS & DATA SYNC
    // =========================================================
    private void refreshAllTabs() {
        List<Location> locations = locationDAO.getAllLocations();

        // Preserve selected location ID if already selected
        Location prevSelected = (Location) locationCombo.getSelectedItem();
        int prevId = prevSelected != null ? prevSelected.getLocationId() : -1;

        locationCombo.removeAllItems();
        filterLocationCombo.removeAllItems();
        filterLocationCombo.addItem("-- All Locations --");
        locationsModel.setRowCount(0);

        int totalCapacity = 0;
        int totalAvailable = 0;
        for (Location loc : locations) {
            locationCombo.addItem(loc);
            filterLocationCombo.addItem(loc.getLocationName());
            if (loc.getLocationId() == prevId) {
                locationCombo.setSelectedItem(loc);
            }
            int occupied = loc.getTotalSpots() - loc.getAvailableSpots();
            totalCapacity  += loc.getTotalSpots();
            totalAvailable += loc.getAvailableSpots();
            String status = loc.getAvailableSpots() == 0 ? "FULL"
                          : loc.getAvailableSpots() < 5  ? "Almost Full"
                                                         : "Available";
            locationsModel.addRow(new Object[]{
                loc.getLocationName(), loc.getTotalSpots(), loc.getAvailableSpots(), occupied, status
            });
        }
        summaryLabel.setText(String.format(
            "Sectors: %d   |   Total Capacity: %d   |   Free: %d   |   Occupied: %d",
            locations.size(), totalCapacity, totalAvailable, totalCapacity - totalAvailable));
        updateSpotsLabel();
        loadUserBookings();
    }

    private void updateSpotsLabel() {
        Location loc = (Location) locationCombo.getSelectedItem();
        if (loc == null) return;
        int avail = loc.getAvailableSpots();
        int total = loc.getTotalSpots();
        availSpotsLabel.setText(avail + " / " + total + " spots free" + (avail == 0 ? " (FULL)" : ""));
        availSpotsLabel.setForeground(avail == 0 ? Color.RED
                                  : avail < 5  ? new Color(230, 81, 0)
                                               : new Color(27, 94, 32));
    }

    private void handleBooking() {
        Location loc = (Location) locationCombo.getSelectedItem();
        if (loc == null) return;
        if (loc.getAvailableSpots() <= 0) {
            JOptionPane.showMessageDialog(this, "No spots available at " + loc.getLocationName() + "!",
                "Location Full", JOptionPane.ERROR_MESSAGE);
            return;
        }

        java.util.Date picked = (java.util.Date) dateSpinner.getValue();
        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0); today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);      today.set(Calendar.MILLISECOND, 0);
        if (picked.before(today.getTime())) {
            JOptionPane.showMessageDialog(this, "Please select today or a future date.",
                "Invalid Date", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int sH = (int) startHourSpinner.getValue(), sM = (int) startMinSpinner.getValue();
        int eH = (int) endHourSpinner.getValue(),   eM = (int) endMinSpinner.getValue();
        if (eH < sH || (eH == sH && eM <= sM)) {
            JOptionPane.showMessageDialog(this, "End time must be after start time.",
                "Invalid Time", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String vehicleNum = vehicleNumField.getText().trim().toUpperCase();
        if (vehicleNum.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter your vehicle number.",
                "Missing Vehicle Number", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Date   sqlDate = new Date(picked.getTime());
        Time   startT  = Time.valueOf(String.format("%02d:%02d:00", sH, sM));
        Time   endT    = Time.valueOf(String.format("%02d:%02d:00", eH, eM));
        String vType   = (String) vehicleTypeCombo.getSelectedItem();
        int    fee     = calculateFee(vType, sH * 60 + sM, eH * 60 + eM);
        String dateFmt = new SimpleDateFormat("dd-MMM-yyyy").format(picked);
        String timeFmt = String.format("%02d:%02d to %02d:%02d", sH, sM, eH, eM);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Location: " + loc.getLocationName() +
            "\nDate: " + dateFmt +
            "\nTime: " + timeFmt +
            "\nVehicle: " + vehicleNum + " (" + vType + ")" +
            "\nEstimated Fee: Rs. " + fee,
            "Confirm Booking", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String result = bookingDAO.bookSpot(currentUser.getUserId(), loc.getLocationId(),
                                            vehicleNum, vType, sqlDate, startT, endT);
        boolean ok = result.contains("successfully");
        if (ok) {
            JOptionPane.showMessageDialog(this,
                "=== CHANDIGARH PARKING TICKET ===\n" +
                result + "\n" +
                "Holder: " + currentUser.getFullName() + "\n" +
                "Location: " + loc.getLocationName() + "\n" +
                "Date: " + dateFmt + "  (" + timeFmt + ")\n" +
                "Vehicle: " + vehicleNum + " [" + vType + "]\n" +
                "Parking Fee: Rs. " + fee,
                "Booking Confirmed", JOptionPane.INFORMATION_MESSAGE);
            vehicleNumField.setText("");
            refreshAllTabs();
        } else {
            JOptionPane.showMessageDialog(this, result,
                "Booking Failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadUserBookings() {
        String dateFilter = "";
        if (useDateFilter.isSelected() && filterDateSpinner.getValue() != null) {
            dateFilter = new SimpleDateFormat("yyyy-MM-dd").format((java.util.Date) filterDateSpinner.getValue());
        }
        String locFilter = filterLocationCombo.getSelectedIndex() > 0
                         ? (String) filterLocationCombo.getSelectedItem() : "";

        bookingsModel.setRowCount(0);
        for (Booking b : bookingDAO.getUserBookings(currentUser.getUserId(), dateFilter, locFilter)) {
            bookingsModel.addRow(new Object[]{
                b.getBookingId(), b.getLocationId(), b.getLocationName(),
                b.getVehicleNumber(), b.getVehicleType(),
                b.getBookingDate(), b.getStartTime(), b.getEndTime(),
                b.getSpotNumber(), b.getStatus()
            });
        }
    }

    private void handleCancelBooking() {
        int row = bookingsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a booking row first.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String status = (String) bookingsModel.getValueAt(row, 9);
        if (!"Active".equals(status)) {
            JOptionPane.showMessageDialog(this, "Only Active bookings can be cancelled.",
                "Cannot Cancel", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int bookingId   = (int) bookingsModel.getValueAt(row, 0);
        int locationId  = (int) bookingsModel.getValueAt(row, 1);
        String locName  = (String) bookingsModel.getValueAt(row, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
            "Cancel booking at " + locName + " and free up the spot?",
            "Confirm Cancellation", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        if (bookingDAO.cancelBooking(bookingId, locationId)) {
            JOptionPane.showMessageDialog(this, "Booking cancelled and spot restored!",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            refreshAllTabs();
        } else {
            JOptionPane.showMessageDialog(this, "Could not cancel booking.",
                "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleViewTicket() {
        int row = bookingsTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a booking row first.",
                "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int    bookingId = (int) bookingsModel.getValueAt(row, 0);
        String locName   = (String) bookingsModel.getValueAt(row, 2);
        String vehNum    = (String) bookingsModel.getValueAt(row, 3);
        String vehType   = (String) bookingsModel.getValueAt(row, 4);
        Object dateObj   = bookingsModel.getValueAt(row, 5);
        Time   startT    = (Time) bookingsModel.getValueAt(row, 6);
        Time   endT      = (Time) bookingsModel.getValueAt(row, 7);
        int    spotNo    = (int) bookingsModel.getValueAt(row, 8);
        String status    = (String) bookingsModel.getValueAt(row, 9);

        String[] sParts = startT.toString().split(":");
        String[] eParts = endT.toString().split(":");
        int startMins = Integer.parseInt(sParts[0]) * 60 + Integer.parseInt(sParts[1]);
        int endMins   = Integer.parseInt(eParts[0]) * 60 + Integer.parseInt(eParts[1]);
        int fee       = calculateFee(vehType, startMins, endMins);

        JOptionPane.showMessageDialog(this,
            "=== CHANDIGARH PARKING PASS ===\n" +
            "Booking ID: #" + bookingId + "  [" + status + "]\n" +
            "Holder: " + currentUser.getFullName() + "\n" +
            "Location: " + locName + " (Spot #" + spotNo + ")\n" +
            "Date: " + dateObj + "  |  " + startT + " - " + endT + "\n" +
            "Vehicle: " + vehNum + " (" + vehType + ")\n" +
            "Calculated Fee: Rs. " + fee,
            "Parking Ticket", JOptionPane.INFORMATION_MESSAGE);
    }

    private void updateFeeLabel() {
        int sMins = (int) startHourSpinner.getValue() * 60 + (int) startMinSpinner.getValue();
        int eMins = (int) endHourSpinner.getValue()   * 60 + (int) endMinSpinner.getValue();
        String vType = (String) vehicleTypeCombo.getSelectedItem();
        if (eMins <= sMins) {
            estimatedFeeLabel.setText("Invalid time range (End must be after Start)");
            estimatedFeeLabel.setForeground(Color.RED);
            return;
        }
        int rate = getHourlyRate(vType);
        int hours = (int) Math.ceil((eMins - sMins) / 60.0);
        int fee = hours * rate;
        estimatedFeeLabel.setText("Rs. " + fee + "  (" + hours + (hours == 1 ? " hr" : " hrs") + " @ Rs. " + rate + "/hr)");
        estimatedFeeLabel.setForeground(new Color(25, 118, 210));
    }

    private int getHourlyRate(String vehicleType) {
        if ("Two Wheeler".equals(vehicleType))   return 20;
        if ("Heavy Vehicle".equals(vehicleType)) return 80;
        return 40; // Four Wheeler
    }

    private int calculateFee(String vehicleType, int startMins, int endMins) {
        int hours = (int) Math.ceil(Math.max(1, endMins - startMins) / 60.0);
        return hours * getHourlyRate(vehicleType);
    }

    private void addLegendChip(JPanel panel, Color color, String text) {
        JPanel box = new JPanel();
        box.setBackground(color);
        box.setPreferredSize(new Dimension(14, 14));
        box.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        panel.add(box);
        panel.add(new JLabel(text));
    }
}
