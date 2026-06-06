package hostel;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LeaveLog extends JFrame {
    private JTextField leaveDate, returnDate;
    private int studentId;
    private JButton submitBtn, checkStatusBtn;

    public LeaveLog(int id) {
        studentId = id;
        setTitle("Leave Management - Student ID: " + studentId);
        setSize(500, 400); // Increased height for status check
        setLocationRelativeTo(null);
        setResizable(false);

        // Set gradient background
        setContentPane(new GradientPanel());
        setLayout(null);

        // Main content panel
        JPanel mainPanel = new JPanel();
        mainPanel.setBounds(50, 30, 400, 300);
        mainPanel.setBackground(new Color(255, 255, 255, 230));
        mainPanel.setLayout(null);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        add(mainPanel);

        // Header
        JLabel header = new JLabel("📅 Leave Management");
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setForeground(new Color(41, 128, 185));
        header.setBounds(100, 10, 250, 30);
        mainPanel.add(header);

        // Leave Date
        JLabel leaveLabel = new JLabel("Leave Date (YYYY-MM-DD):");
        leaveLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        leaveLabel.setBounds(30, 60, 200, 25);
        mainPanel.add(leaveLabel);

        leaveDate = new JTextField();
        leaveDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        leaveDate.setBounds(200, 60, 150, 30);
        leaveDate.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(150, 150, 150)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        mainPanel.add(leaveDate);

        // Return Date
        JLabel returnLabel = new JLabel("Return Date (YYYY-MM-DD):");
        returnLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        returnLabel.setBounds(30, 100, 200, 25);
        mainPanel.add(returnLabel);

        returnDate = new JTextField();
        returnDate.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        returnDate.setBounds(200, 100, 150, 30);
        returnDate.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(150, 150, 150)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        mainPanel.add(returnDate);

        // Submit Button
        submitBtn = new JButton("🚀 SUBMIT LEAVE APPLICATION");
        submitBtn.setBounds(100, 150, 250, 40);
        submitBtn.setBackground(new Color(46, 204, 113));
        submitBtn.setForeground(Color.WHITE);
        submitBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        submitBtn.setFocusPainted(false);
        submitBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(39, 174, 96), 2),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        // Check Status Button
        checkStatusBtn = new JButton("📋 CHECK LEAVE STATUS");
        checkStatusBtn.setBounds(100, 200, 250, 40);
        checkStatusBtn.setBackground(new Color(52, 152, 219));
        checkStatusBtn.setForeground(Color.WHITE);
        checkStatusBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        checkStatusBtn.setFocusPainted(false);
        checkStatusBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        checkStatusBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(41, 128, 185), 2),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        // Hover effects
        submitBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                submitBtn.setBackground(new Color(39, 174, 96));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                submitBtn.setBackground(new Color(46, 204, 113));
            }
        });

        checkStatusBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                checkStatusBtn.setBackground(new Color(41, 128, 185));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                checkStatusBtn.setBackground(new Color(52, 152, 219));
            }
        });

        submitBtn.addActionListener(e -> submitLeave());
        checkStatusBtn.addActionListener(e -> checkLeaveStatus());

        mainPanel.add(submitBtn);
        mainPanel.add(checkStatusBtn);

        setVisible(true);
    }

    // Gradient background panel
    class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Soft green gradient
            Color color1 = new Color(230, 255, 230);
            Color color2 = new Color(200, 230, 255);
            GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    private void submitLeave() {
        String leave = leaveDate.getText().trim();
        String returnDt = returnDate.getText().trim();

        if (leave.isEmpty() || returnDt.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please fill both date fields.",
                    "Input Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            String sql = "INSERT INTO leave_log (student_id, leave_date, return_date, status) VALUES (?, ?, ?, 'Pending')";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, studentId);
            ps.setString(2, leave);
            ps.setString(3, returnDt);
            int rows = ps.executeUpdate();

            if (rows > 0) {
                JOptionPane.showMessageDialog(this,
                        "✅ Leave application submitted successfully!\n\n" +
                                "Your leave request has been recorded.\n" +
                                "Status: Pending Approval\n\n" +
                                "You can check your status anytime using 'Check Leave Status' button.",
                        "Application Submitted",
                        JOptionPane.INFORMATION_MESSAGE);
                leaveDate.setText("");
                returnDate.setText("");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error submitting leave application: " + e.getMessage(),
                    "Submission Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void checkLeaveStatus() {
        try {
            Connection con = DBConnection.getConnection();
            String sql = "SELECT leave_id, leave_date, return_date, status " +
                    "FROM leave_log " +
                    "WHERE student_id = ? " +
                    "ORDER BY leave_id DESC";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            StringBuilder statusMessage = new StringBuilder();
            statusMessage.append("📋 Your Leave Applications:\n\n");

            boolean hasApplications = false;
            int pendingCount = 0, approvedCount = 0, rejectedCount = 0;

            while (rs.next()) {
                hasApplications = true;
                int leaveId = rs.getInt("leave_id");
                String leaveDate = rs.getString("leave_date");
                String returnDate = rs.getString("return_date");
                String status = rs.getString("status");

                // Count status types
                if ("Approved".equals(status)) approvedCount++;
                else if ("Rejected".equals(status)) rejectedCount++;
                else if ("Pending".equals(status)) pendingCount++;

                // Add emoji based on status
                String emoji = "⏳";
                if ("Approved".equals(status)) emoji = "✅";
                else if ("Rejected".equals(status)) emoji = "❌";

                statusMessage.append(emoji).append(" Application #").append(leaveId).append("\n");
                statusMessage.append("   Leave: ").append(leaveDate).append("\n");
                statusMessage.append("   Return: ").append(returnDate).append("\n");
                statusMessage.append("   Status: ").append(status).append("\n\n");
            }

            if (!hasApplications) {
                statusMessage.append("No leave applications found.\nPlease submit a new application.");
            } else {
                statusMessage.append("--- Summary ---\n");
                statusMessage.append("✅ Approved: ").append(approvedCount).append("\n");
                statusMessage.append("❌ Rejected: ").append(rejectedCount).append("\n");
                statusMessage.append("⏳ Pending: ").append(pendingCount).append("\n");
            }

            JOptionPane.showMessageDialog(this,
                    statusMessage.toString(),
                    "Your Leave Status",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error checking leave status: " + e.getMessage(),
                    "Status Check Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}