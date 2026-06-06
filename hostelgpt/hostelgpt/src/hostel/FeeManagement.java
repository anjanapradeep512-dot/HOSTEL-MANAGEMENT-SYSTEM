package hostel;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class FeeManagement extends JFrame {
    private static final double STANDARD_FEE = 6500.0;
    private int studentId;
    private JLabel statusLabel;

    public FeeManagement(int studentId) {
        this.studentId = studentId;
        setupFrame();
        createUI();
        checkPaymentStatus();
        setVisible(true);
    }

    private void setupFrame() {
        setTitle("Pay Fee - Student: " + studentId);
        setSize(450, 300);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Color.WHITE);
    }

    private void createUI() {
        setLayout(null);

        JLabel title = new JLabel("Hostel Fee Payment", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBounds(50, 20, 350, 30);
        add(title);

        JLabel idLabel = new JLabel("Student ID: " + studentId);
        idLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        idLabel.setBounds(50, 60, 200, 25);
        add(idLabel);

        JLabel feeLabel = new JLabel("Fee Amount: ₹" + (int)STANDARD_FEE);
        feeLabel.setFont(new Font("Arial", Font.BOLD, 16));
        feeLabel.setForeground(Color.BLUE);
        feeLabel.setBounds(50, 100, 200, 25);
        add(feeLabel);

        statusLabel = new JLabel("Checking status...");
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        statusLabel.setBounds(50, 130, 350, 25);
        add(statusLabel);

        JButton payBtn = new JButton("PAY FEE");
        payBtn.setBounds(150, 170, 150, 40);
        payBtn.setBackground(Color.GREEN);
        payBtn.setForeground(Color.WHITE);
        payBtn.setFont(new Font("Arial", Font.BOLD, 16));
        payBtn.addActionListener(e -> payFee());
        add(payBtn);
    }

    private void checkPaymentStatus() {
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT paid_amount, due_amount FROM fee_records WHERE student_id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                double paid = rs.getDouble("paid_amount");
                double due = rs.getDouble("due_amount");

                if (due <= 0) {
                    statusLabel.setText("✅ Already paid fully: ₹" + paid + "/₹6500");
                    statusLabel.setForeground(Color.GREEN);
                } else if (paid > 0) {
                    statusLabel.setText("⚠️ Partially paid: ₹" + paid + " paid, ₹" + due + " due");
                    statusLabel.setForeground(Color.ORANGE);
                } else {
                    statusLabel.setText("❌ Payment due: ₹6500");
                    statusLabel.setForeground(Color.RED);
                }
            } else {
                statusLabel.setText("❌ No payment record - ₹6500 due");
                statusLabel.setForeground(Color.RED);
            }
        } catch (Exception e) {
            statusLabel.setText("Error checking status");
            statusLabel.setForeground(Color.RED);
        }
    }

    private void payFee() {
        try (Connection con = DBConnection.getConnection()) {
            String checkSql = "SELECT due_amount FROM fee_records WHERE student_id = ?";
            PreparedStatement checkPs = con.prepareStatement(checkSql);
            checkPs.setInt(1, studentId);
            ResultSet rs = checkPs.executeQuery();

            if (rs.next()) {
                double due = rs.getDouble("due_amount");
                if (due <= 0) {
                    JOptionPane.showMessageDialog(this, "You have already paid the full fee!");
                    return;
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error checking payment status");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirm payment of ₹" + (int)STANDARD_FEE + "?",
                "Confirm Payment",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        try (Connection con = DBConnection.getConnection()) {
            boolean success = false;
            String checkSql = "SELECT * FROM fee_records WHERE student_id = ?";
            PreparedStatement checkPs = con.prepareStatement(checkSql);
            checkPs.setInt(1, studentId);
            ResultSet rs = checkPs.executeQuery();

            if (rs.next()) {
                String updateSql = "UPDATE fee_records SET " +
                        "paid_amount = LEAST(paid_amount + ?, total_fee), " +
                        "due_amount = GREATEST(total_fee - (paid_amount + ?), 0), " +
                        "last_payment_date = CURDATE() " +
                        "WHERE student_id = ?";
                PreparedStatement updatePs = con.prepareStatement(updateSql);
                updatePs.setDouble(1, STANDARD_FEE);
                updatePs.setDouble(2, STANDARD_FEE);
                updatePs.setInt(3, studentId);
                success = updatePs.executeUpdate() > 0;
            } else {
                String insertSql = "INSERT INTO fee_records (student_id, total_fee, paid_amount, due_amount, last_payment_date) " +
                        "VALUES (?, ?, ?, ?, CURDATE())";
                PreparedStatement insertPs = con.prepareStatement(insertSql);
                insertPs.setInt(1, studentId);
                insertPs.setDouble(2, STANDARD_FEE);
                insertPs.setDouble(3, STANDARD_FEE);
                insertPs.setDouble(4, 0);
                success = insertPs.executeUpdate() > 0;
            }

            if (success) {
                JOptionPane.showMessageDialog(this, "✅ Payment Successful!\n₹" + (int)STANDARD_FEE + " paid.");
                checkPaymentStatus();
            } else {
                JOptionPane.showMessageDialog(this, "Payment failed. Try again.");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
}
