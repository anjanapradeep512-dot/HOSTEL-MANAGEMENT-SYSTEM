package hostel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminComplaintsView extends JFrame {
    private JTable complaintsTable;

    public AdminComplaintsView() {
        setTitle("Student Complaints - Admin View");
        setSize(1000, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setupUI();
        loadComplaints();
        setVisible(true);
    }

    private void setupUI() {
        setLayout(new BorderLayout());

        // Header
        JLabel title = new JLabel("📋 Student Complaints", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        add(title, BorderLayout.NORTH);

        // Table with student names
        String[] columns = {"Complaint ID", "Student ID", "Student Name", "Description", "Status", "Created Date"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        complaintsTable = new JTable(model);
        complaintsTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(complaintsTable);
        add(scrollPane, BorderLayout.CENTER);

        // Control panel
        JPanel controlPanel = new JPanel(new FlowLayout());

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadComplaints());

        JButton resolveBtn = new JButton("Mark Resolved");
        resolveBtn.addActionListener(e -> markComplaintResolved());

        JButton closeBtn = new JButton("Close");
        closeBtn.addActionListener(e -> dispose());

        controlPanel.add(refreshBtn);
        controlPanel.add(resolveBtn);
        controlPanel.add(closeBtn);
        add(controlPanel, BorderLayout.SOUTH);
    }

    private void loadComplaints() {
        DefaultTableModel model = (DefaultTableModel) complaintsTable.getModel();
        model.setRowCount(0);

        try (Connection con = DBConnection.getConnection()) {
            // Join with students table to get names
            String sql = "SELECT c.complaint_id, c.student_id, s.name, c.description, c.status, c.created_on " +
                    "FROM complaints c " +
                    "LEFT JOIN students s ON c.student_id = s.student_id " +
                    "ORDER BY c.created_on DESC";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            int count = 0;
            while (rs.next()) {
                count++;
                Object[] row = {
                        rs.getInt("complaint_id"),
                        rs.getInt("student_id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("status"),
                        rs.getDate("created_on")
                };
                model.addRow(row);
            }

            setTitle("Student Complaints - " + count + " complaints found");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error loading complaints: " + e.getMessage());
        }
    }

    private void markComplaintResolved() {
        int selectedRow = complaintsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a complaint to mark as resolved.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int complaintId = (int) complaintsTable.getValueAt(selectedRow, 0);
        int studentId = (int) complaintsTable.getValueAt(selectedRow, 1);
        String description = (String) complaintsTable.getValueAt(selectedRow, 3);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Mark this complaint as resolved?\n\n" +
                        "Student ID: " + studentId + "\n" +
                        "Complaint: " + description,
                "Confirm Resolution",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection con = DBConnection.getConnection()) {
                String sql = "UPDATE complaints SET status = 'Resolved' WHERE complaint_id = ?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, complaintId);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Complaint marked as resolved!");
                loadComplaints(); // Refresh the list
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                        "Error updating complaint: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        new AdminComplaintsView();
    }
}