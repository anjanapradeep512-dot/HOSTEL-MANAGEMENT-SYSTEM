package hostel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.sql.*;

public class PaidStudentsList extends JFrame {
    private JTable paidTable;

    public PaidStudentsList() {
        setTitle("Student Fee Status");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setupUI();
        loadAllStudents();
        setVisible(true);
    }

    private void setupUI() {
        setLayout(new BorderLayout());

        JLabel title = new JLabel("Student Fee Payment Status", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setForeground(new Color(0, 100, 0));
        add(title, BorderLayout.NORTH);

        String[] columns = {"Student ID", "Student Name", "Paid Amount", "Due Amount", "Status"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        paidTable = new JTable(model);

        // Color coding for rows
        paidTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                                                           boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

                String status = (String) table.getValueAt(row, 4);
                if ("FULLY PAID".equals(status)) {
                    c.setBackground(new Color(220, 255, 220)); // Light green
                } else if ("PARTIAL".equals(status)) {
                    c.setBackground(new Color(255, 255, 200)); // Light yellow
                } else {
                    c.setBackground(new Color(255, 220, 220)); // Light red
                }

                if (isSelected) {
                    c.setBackground(new Color(150, 200, 255)); // Blue for selection
                }

                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(paidTable);
        add(scrollPane, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel();
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadAllStudents());
        buttonPanel.add(refreshBtn);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void loadAllStudents() {
        DefaultTableModel model = (DefaultTableModel) paidTable.getModel();
        model.setRowCount(0);

        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT s.student_id, s.name, " +
                    "COALESCE(f.paid_amount, 0) as paid_amount, " +
                    "COALESCE(f.due_amount, 6500) as due_amount " +
                    "FROM students s " +
                    "LEFT JOIN fee_records f ON s.student_id = f.student_id " +
                    "ORDER BY f.paid_amount DESC, s.student_id";

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            int totalCount = 0;
            int fullPaidCount = 0;
            int partialPaidCount = 0;
            int notPaidCount = 0;

            while (rs.next()) {
                totalCount++;
                int studentId = rs.getInt("student_id");
                String name = rs.getString("name");
                double paid = rs.getDouble("paid_amount");
                double due = rs.getDouble("due_amount");

                String status;
                if (paid == 0) {
                    status = "NOT PAID";
                    notPaidCount++;
                } else if (due == 0) {
                    status = "FULLY PAID";
                    fullPaidCount++;
                } else {
                    status = "PARTIAL";
                    partialPaidCount++;
                }

                Object[] row = {studentId, name, "₹" + paid, "₹" + due, status};
                model.addRow(row);
            }

            setTitle("Fee Status - " + fullPaidCount + " Paid, " + partialPaidCount +
                    " Partial, " + notPaidCount + " Not Paid");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}