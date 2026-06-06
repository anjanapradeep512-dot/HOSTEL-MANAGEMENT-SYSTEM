package hostel;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class RoomAllocation extends JFrame {
    JTextField sidField, roomField;
    JButton allocBtn, viewBtn, deallocBtn;
    JTable roomTable;
    DefaultTableModel tableModel;

    public RoomAllocation() {
        setTitle("Room Allocation");
        setSize(700, 500);
        setLayout(null);
        getContentPane().setBackground(new Color(240, 248, 255));

        // Header
        JLabel title = new JLabel("Room Allocation Management", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBounds(200, 10, 300, 30);
        add(title);

        // Input Panel
        JPanel inputPanel = new JPanel();
        inputPanel.setLayout(null);
        inputPanel.setBackground(Color.WHITE);
        inputPanel.setBorder(BorderFactory.createTitledBorder("Allocate Room"));
        inputPanel.setBounds(20, 50, 300, 150);
        add(inputPanel);

        inputPanel.add(new JLabel("Student ID:")).setBounds(20, 30, 80, 25);
        sidField = new JTextField();
        sidField.setBounds(100, 30, 150, 25);
        inputPanel.add(sidField);

        inputPanel.add(new JLabel("Room No:")).setBounds(20, 70, 80, 25);
        roomField = new JTextField();
        roomField.setBounds(100, 70, 150, 25);
        inputPanel.add(roomField);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBounds(20, 110, 250, 30);
        buttonPanel.setBackground(Color.WHITE);
        inputPanel.add(buttonPanel);

        allocBtn = new JButton("Allocate");
        allocBtn.setBackground(Color.GREEN);
        allocBtn.setForeground(Color.WHITE);
        allocBtn.addActionListener(e -> allocate());

        deallocBtn = new JButton("Deallocate");
        deallocBtn.setBackground(Color.RED);
        deallocBtn.setForeground(Color.WHITE);
        deallocBtn.addActionListener(e -> deallocate());

        buttonPanel.add(allocBtn);
        buttonPanel.add(deallocBtn);

        // View Rooms Button
        viewBtn = new JButton("View All Rooms");
        viewBtn.setBounds(20, 210, 150, 30);
        viewBtn.addActionListener(e -> loadRoomStatus());
        add(viewBtn);

        // Room Status Table
        String[] columns = {"Room No", "Capacity", "Occupied", "Available", "Status"};
        tableModel = new DefaultTableModel(columns, 0);
        roomTable = new JTable(tableModel);
        roomTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(roomTable);
        scrollPane.setBounds(340, 50, 320, 350);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Room Status"));
        add(scrollPane);

        // Load room status on startup
        loadRoomStatus();
        setVisible(true);
    }

    void allocate() {
        String sidText = sidField.getText().trim();
        String roomText = roomField.getText().trim();

        if(sidText.isEmpty() || roomText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Student ID and Room No");
            return;
        }

        try {
            int studentId = Integer.parseInt(sidText);
            int roomNo = Integer.parseInt(roomText);

            Connection con = DBConnection.getConnection();

            // Check if student exists
            String checkStudent = "SELECT name FROM students WHERE student_id = ?";
            PreparedStatement checkStmt = con.prepareStatement(checkStudent);
            checkStmt.setInt(1, studentId);
            ResultSet rs = checkStmt.executeQuery();

            if(!rs.next()) {
                JOptionPane.showMessageDialog(this, "Student ID not found!");
                return;
            }
            String studentName = rs.getString("name");

            // Check if room exists and has capacity
            String checkRoom = "SELECT capacity, COALESCE(occupied,0) as occupied FROM rooms WHERE room_no = ?";
            PreparedStatement roomStmt = con.prepareStatement(checkRoom);
            roomStmt.setInt(1, roomNo);
            ResultSet roomRs = roomStmt.executeQuery();

            if(!roomRs.next()) {
                JOptionPane.showMessageDialog(this, "Room number not found!");
                return;
            }

            int capacity = roomRs.getInt("capacity");
            int occupied = roomRs.getInt("occupied");

            if(occupied >= capacity) {
                JOptionPane.showMessageDialog(this, "Room is full! Capacity: " + capacity);
                return;
            }

            // Check if student already has a room
            String checkCurrentRoom = "SELECT room_no FROM students WHERE student_id = ? AND room_no IS NOT NULL";
            PreparedStatement currentStmt = con.prepareStatement(checkCurrentRoom);
            currentStmt.setInt(1, studentId);
            ResultSet currentRs = currentStmt.executeQuery();

            if(currentRs.next()) {
                int currentRoom = currentRs.getInt("room_no");
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Student already has Room " + currentRoom + ". Reallocate to Room " + roomNo + "?",
                        "Confirm Reallocation",
                        JOptionPane.YES_NO_OPTION);
                if(confirm != JOptionPane.YES_OPTION) return;
            }

            // Allocate room to student
            String allocateSql = "UPDATE students SET room_no = ? WHERE student_id = ?";
            PreparedStatement allocStmt = con.prepareStatement(allocateSql);
            allocStmt.setInt(1, roomNo);
            allocStmt.setInt(2, studentId);
            allocStmt.executeUpdate();

            // Update room occupancy
            String updateRoom = "UPDATE rooms SET occupied = occupied + 1 WHERE room_no = ?";
            PreparedStatement updateStmt = con.prepareStatement(updateRoom);
            updateStmt.setInt(1, roomNo);
            updateStmt.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Room " + roomNo + " allocated to " + studentName + " (ID: " + studentId + ")");

            // Clear fields and refresh
            sidField.setText("");
            roomField.setText("");
            loadRoomStatus();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter valid numbers for Student ID and Room No");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void deallocate() {
        String sidText = sidField.getText().trim();

        if(sidText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter Student ID");
            return;
        }

        try {
            int studentId = Integer.parseInt(sidText);

            Connection con = DBConnection.getConnection();

            // Check if student has a room
            String checkRoom = "SELECT room_no, name FROM students WHERE student_id = ? AND room_no IS NOT NULL";
            PreparedStatement checkStmt = con.prepareStatement(checkRoom);
            checkStmt.setInt(1, studentId);
            ResultSet rs = checkStmt.executeQuery();

            if(!rs.next()) {
                JOptionPane.showMessageDialog(this, "Student doesn't have a room allocated!");
                return;
            }

            int roomNo = rs.getInt("room_no");
            String studentName = rs.getString("name");

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Deallocate Room " + roomNo + " from " + studentName + "?",
                    "Confirm Deallocation",
                    JOptionPane.YES_NO_OPTION);

            if(confirm != JOptionPane.YES_OPTION) return;

            // Remove room from student
            String deallocSql = "UPDATE students SET room_no = NULL WHERE student_id = ?";
            PreparedStatement deallocStmt = con.prepareStatement(deallocSql);
            deallocStmt.setInt(1, studentId);
            deallocStmt.executeUpdate();

            // Update room occupancy
            String updateRoom = "UPDATE rooms SET occupied = occupied - 1 WHERE room_no = ?";
            PreparedStatement updateStmt = con.prepareStatement(updateRoom);
            updateStmt.setInt(1, roomNo);
            updateStmt.executeUpdate();

            JOptionPane.showMessageDialog(this,
                    "Room deallocated from " + studentName + " (ID: " + studentId + ")");

            // Clear fields and refresh
            sidField.setText("");
            roomField.setText("");
            loadRoomStatus();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid Student ID");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    void loadRoomStatus() {
        tableModel.setRowCount(0); // Clear existing data

        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT room_no, capacity, COALESCE(occupied,0) as occupied FROM rooms ORDER BY room_no";
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            int totalRooms = 0;
            int availableRooms = 0;

            while(rs.next()) {
                totalRooms++;
                int roomNo = rs.getInt("room_no");
                int capacity = rs.getInt("capacity");
                int occupied = rs.getInt("occupied");
                int available = capacity - occupied;
                String status = available > 0 ? "Available" : "Full";

                if(available > 0) availableRooms++;

                tableModel.addRow(new Object[]{
                        roomNo, capacity, occupied, available, status
                });
            }

            setTitle("Room Allocation - " + availableRooms + "/" + totalRooms + " Rooms Available");

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading room status");
        }
    }
}