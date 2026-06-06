package hostel;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminLeaveView extends JFrame {
    private JTable leaveTable;

    public AdminLeaveView() {
        setTitle("Student Leave Management");
        setSize(800, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Title
        JLabel title = new JLabel("Student Leave Applications", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 18));
        add(title, BorderLayout.NORTH);

        // Table
        String[] columns = {"Leave ID", "Student ID", "Leave Date", "Return Date", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        leaveTable = new JTable(model);
        add(new JScrollPane(leaveTable), BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel();
        JButton refreshBtn = new JButton("Refresh");
        JButton approveBtn = new JButton("Approve");
        JButton rejectBtn = new JButton("Reject");

        refreshBtn.addActionListener(e -> loadLeaveRequests());
        approveBtn.addActionListener(e -> approveLeave());
        rejectBtn.addActionListener(e -> rejectLeave());

        buttonPanel.add(refreshBtn);
        buttonPanel.add(approveBtn);
        buttonPanel.add(rejectBtn);
        add(buttonPanel, BorderLayout.SOUTH);

        loadLeaveRequests();
        setVisible(true);
    }

    private void loadLeaveRequests() {
        DefaultTableModel model = (DefaultTableModel) leaveTable.getModel();
        model.setRowCount(0);

        try {
            // First, ensure table has correct structure
            createTableIfNeeded();

            Connection con = DBConnection.getConnection();
            Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM leave_log ORDER BY leave_id");

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("leave_id"),
                        rs.getInt("student_id"),
                        rs.getDate("leave_date"),
                        rs.getDate("return_date"),
                        rs.getString("status")
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }

    private void createTableIfNeeded() {
        try {
            Connection con = DBConnection.getConnection();
            Statement stmt = con.createStatement();

            // Create table with correct structure if it doesn't exist
            String sql = "CREATE TABLE IF NOT EXISTS leave_log (" +
                    "leave_id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "student_id INT NOT NULL, " +
                    "leave_date DATE NOT NULL, " +
                    "return_date DATE NOT NULL, " +
                    "status VARCHAR(20) DEFAULT 'Pending')";
            stmt.executeUpdate(sql);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Table creation error: " + e.getMessage());
        }
    }

    private void approveLeave() {
        updateStatus("Approved");
    }

    private void rejectLeave() {
        updateStatus("Rejected");
    }

    private void updateStatus(String status) {
        int row = leaveTable.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a leave request");
            return;
        }

        int leaveId = (int) leaveTable.getValueAt(row, 0);

        try {
            Connection con = DBConnection.getConnection();
            String sql = "UPDATE leave_log SET status = ? WHERE leave_id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, status);
            ps.setInt(2, leaveId);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Leave " + status);
            loadLeaveRequests();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Update error: " + e.getMessage());
        }
    }
}