package hostel;
import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StudentRoomSelect extends JFrame {
    // UI components
    JTable table;
    JButton selectBtn, refreshBtn;
    JComboBox<String> capacityFilter;
    JCheckBox onlyAvailableCheck;
    DefaultTableModel tableModel;
    TableRowSorter<DefaultTableModel> sorter;
    JLabel statusLabel;

    // The currently logged-in student's id
    int sid;

    public StudentRoomSelect(int id) {
        sid = id;
        setTitle("Available Rooms - Student ID: " + sid);
        setSize(800, 550);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(245, 247, 250));
        setLayout(null);

        // Title at the top
        JLabel title = new JLabel("Select Your Room");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBounds(30, 20, 400, 36);
        add(title);

        // Status label to show current room info
        statusLabel = new JLabel("Checking your current room...");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setBounds(30, 60, 400, 20);
        add(statusLabel);

        // Filter panel
        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(null);
        filterPanel.setBackground(new Color(255, 255, 255));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filters"));
        filterPanel.setBounds(30, 85, 700, 60);
        add(filterPanel);

        // Capacity filter
        JLabel capLbl = new JLabel("Capacity:");
        capLbl.setBounds(20, 25, 70, 24);
        filterPanel.add(capLbl);

        capacityFilter = new JComboBox<>(new String[]{"All", "1", "2", "3", "4", "5+"});
        capacityFilter.setBounds(80, 25, 100, 24);
        filterPanel.add(capacityFilter);

        // Only show available rooms checkbox
        onlyAvailableCheck = new JCheckBox("Show only available rooms", true);
        onlyAvailableCheck.setBounds(200, 25, 200, 24);
        filterPanel.add(onlyAvailableCheck);

        // Refresh button
        refreshBtn = new JButton("Refresh");
        refreshBtn.setBounds(420, 25, 100, 24);
        refreshBtn.addActionListener(e -> refreshTable());
        filterPanel.add(refreshBtn);

        // Table setup
        String[] cols = {"Room No", "Capacity", "Occupied", "Available", "Status"};
        tableModel = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));

        // Enable sorting
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        // Color coding for rooms
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean sel, boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, val, sel, foc, row, col);
                int modelRow = tbl.convertRowIndexToModel(row);
                int available = Integer.parseInt(tableModel.getValueAt(modelRow, 3).toString());

                if (available == 0) {
                    c.setBackground(new Color(255, 235, 238)); // Light red for full
                    c.setForeground(Color.GRAY);
                } else if (available >= 2) {
                    c.setBackground(new Color(232, 245, 233)); // Light green for plenty available
                } else {
                    c.setBackground(new Color(255, 243, 224)); // Light orange for limited
                }

                if (sel) {
                    c.setBackground(new Color(59, 130, 246)); // Blue for selection
                    c.setForeground(Color.WHITE);
                }
                return c;
            }
        });

        JScrollPane pane = new JScrollPane(table);
        pane.setBounds(30, 160, 700, 250);
        add(pane);

        // Action buttons panel
        JPanel buttonPanel = new JPanel();
        buttonPanel.setLayout(new FlowLayout());
        buttonPanel.setBounds(30, 420, 700, 50);
        add(buttonPanel);

        selectBtn = new JButton("Select This Room");
        selectBtn.setBackground(new Color(34, 197, 94)); // Green
        selectBtn.setForeground(Color.WHITE);
        selectBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        selectBtn.setPreferredSize(new Dimension(150, 35));
        selectBtn.setEnabled(false);
        selectBtn.addActionListener(e -> selectRoom());

        JButton viewCurrentBtn = new JButton("View My Room");
        viewCurrentBtn.setBackground(new Color(59, 130, 246)); // Blue
        viewCurrentBtn.setForeground(Color.WHITE);
        viewCurrentBtn.setPreferredSize(new Dimension(150, 35));
        viewCurrentBtn.addActionListener(e -> viewCurrentRoom());

        JButton closeBtn = new JButton("Close");
        closeBtn.setPreferredSize(new Dimension(100, 35));
        closeBtn.addActionListener(e -> dispose());

        buttonPanel.add(selectBtn);
        buttonPanel.add(viewCurrentBtn);
        buttonPanel.add(closeBtn);

        // Enable select button only when available room is selected
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int viewRow = table.getSelectedRow();
                boolean enabled = false;
                if (viewRow != -1) {
                    int modelRow = table.convertRowIndexToModel(viewRow);
                    int available = Integer.parseInt(tableModel.getValueAt(modelRow, 3).toString());
                    enabled = available > 0;
                }
                selectBtn.setEnabled(enabled);
            }
        });

        capacityFilter.addActionListener(e -> applyFilters());
        onlyAvailableCheck.addActionListener(e -> applyFilters());

        // Load data and check current room
        refreshTable();
        checkCurrentRoom();
        setVisible(true);
    }

    // Check and display student's current room
    void checkCurrentRoom() {
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT s.room_no, r.capacity FROM students s " +
                    "LEFT JOIN rooms r ON s.room_no = r.room_no " +
                    "WHERE s.student_id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, sid);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int roomNo = rs.getInt("room_no");
                if (roomNo > 0) {
                    int capacity = rs.getInt("capacity");
                    statusLabel.setText("Your current room: " + roomNo + " (Capacity: " + capacity + ")");
                    statusLabel.setForeground(Color.BLUE);
                } else {
                    statusLabel.setText("You don't have a room allocated yet.");
                    statusLabel.setForeground(Color.RED);
                }
            }
        } catch (Exception e) {
            statusLabel.setText("Error checking your room status");
            statusLabel.setForeground(Color.RED);
        }
    }

    // View current room details
    void viewCurrentRoom() {
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT s.room_no, r.capacity, r.occupied FROM students s " +
                    "LEFT JOIN rooms r ON s.room_no = r.room_no " +
                    "WHERE s.student_id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, sid);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                int roomNo = rs.getInt("room_no");
                if (roomNo > 0) {
                    int capacity = rs.getInt("capacity");
                    int occupied = rs.getInt("occupied");
                    int available = capacity - occupied;

                    JOptionPane.showMessageDialog(this,
                            "Your Room Details:\n\n" +
                                    "Room Number: " + roomNo + "\n" +
                                    "Capacity: " + capacity + "\n" +
                                    "Currently Occupied: " + occupied + "\n" +
                                    "Available Beds: " + available,
                            "My Room Information",
                            JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this,
                            "You don't have a room allocated yet.\nPlease select a room from the list.",
                            "No Room Allocated",
                            JOptionPane.WARNING_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error retrieving room information");
        }
    }

    // Room selection with confirmation
    void selectRoom() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a room first!");
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        String roomNo = tableModel.getValueAt(modelRow, 0).toString();
        int capacity = Integer.parseInt(tableModel.getValueAt(modelRow, 1).toString());
        int occupied = Integer.parseInt(tableModel.getValueAt(modelRow, 2).toString());
        int available = Integer.parseInt(tableModel.getValueAt(modelRow, 3).toString());

        if (available <= 0) {
            JOptionPane.showMessageDialog(this, "Selected room is full! Please choose another room.");
            return;
        }

        // Confirmation dialog
        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirm Room Selection:\n\n" +
                        "Room Number: " + roomNo + "\n" +
                        "Capacity: " + capacity + "\n" +
                        "Currently Occupied: " + occupied + "\n" +
                        "Available Beds: " + available + "\n\n" +
                        "Do you want to select this room?",
                "Confirm Room Selection",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            if (con == null) {
                JOptionPane.showMessageDialog(this, "Database not available. Try again later.");
                return;
            }

            // Simple allocation without complex transactions
            String updateSql = "UPDATE students SET room_no = ? WHERE student_id = ?";
            PreparedStatement ps = con.prepareStatement(updateSql);
            ps.setInt(1, Integer.parseInt(roomNo));
            ps.setInt(2, sid);

            int result = ps.executeUpdate();

            if (result > 0) {
                JOptionPane.showMessageDialog(this,
                        "✅ Room " + roomNo + " selected successfully!\n\n" +
                                "You have been allocated to Room " + roomNo + ".\n" +
                                "Capacity: " + capacity + " students\n" +
                                "Your bed is now reserved.",
                        "Room Selected",
                        JOptionPane.INFORMATION_MESSAGE);

                refreshTable();
                checkCurrentRoom();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to select room. Please try again.");
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error selecting room: " + e.getMessage());
        }
    }

    // Apply filters
    void applyFilters() {
        RowFilter<DefaultTableModel, Object> rf = new RowFilter<DefaultTableModel, Object>() {
            public boolean include(Entry<? extends DefaultTableModel, ? extends Object> entry) {
                String capacitySel = capacityFilter.getSelectedItem().toString();
                boolean onlyAvailable = onlyAvailableCheck.isSelected();

                String capacity = entry.getStringValue(1);
                int available;
                try { available = Integer.parseInt(entry.getStringValue(3)); } catch (Exception ex) { available = 0; }

                boolean matchesCapacity;
                if ("All".equals(capacitySel)) {
                    matchesCapacity = true;
                } else if ("5+".equals(capacitySel)) {
                    try { matchesCapacity = Integer.parseInt(capacity) >= 5; } catch (Exception ex) { matchesCapacity = false; }
                } else {
                    matchesCapacity = capacity.equals(capacitySel);
                }
                boolean matchesAvailability = !onlyAvailable || available > 0;
                return matchesCapacity && matchesAvailability;
            }
        };
        sorter.setRowFilter(rf);
    }

    // Reload table data
    void refreshTable() {
        if (tableModel == null) return;
        tableModel.setRowCount(0);

        try {
            Connection con = DBConnection.getConnection();
            ResultSet rs = con.createStatement().executeQuery(
                    "SELECT room_no, capacity, COALESCE(occupied,0) AS occupied FROM rooms ORDER BY room_no"
            );

            while (rs.next()) {
                int roomNo = rs.getInt("room_no");
                int capacity = rs.getInt("capacity");
                int occupied = rs.getInt("occupied");
                int available = Math.max(capacity - occupied, 0);
                String status = available > 0 ? "Available" : "Full";

                tableModel.addRow(new Object[]{
                        String.valueOf(roomNo),
                        String.valueOf(capacity),
                        String.valueOf(occupied),
                        String.valueOf(available),
                        status
                });
            }

            // Update window title with room count
            setTitle("Available Rooms - " + tableModel.getRowCount() + " rooms found");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading room data");
        }
    }
}