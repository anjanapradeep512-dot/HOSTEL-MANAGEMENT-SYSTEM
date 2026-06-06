package hostel;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class StudentLogin extends JFrame {
    JTextField sidField;
    JPasswordField passField;

    public StudentLogin() {
        setTitle("Student Login");
        setSize(500, 350);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Enhanced background with gradient
        setContentPane(new GradientPanel());

        setLayout(null);

        JLabel head = new JLabel("Student Login");
        head.setFont(new Font("Verdana", Font.BOLD, 28));
        head.setForeground(Color.WHITE); // Added white color for better visibility
        head.setBounds(150, 40, 300, 40);
        add(head);

        JLabel idl = new JLabel("Student ID:");
        idl.setForeground(Color.WHITE); // White text for better contrast
        idl.setBounds(120, 120, 100, 25);
        add(idl);
        sidField = new JTextField();
        sidField.setBounds(220, 120, 150, 25);
        add(sidField);

        JLabel pl = new JLabel("Password:");
        pl.setForeground(Color.WHITE); // White text for better contrast
        pl.setBounds(120, 160, 100, 25);
        add(pl);
        passField = new JPasswordField();
        passField.setBounds(220, 160, 150, 25);
        add(passField);

        JButton log = new JButton("LOGIN");
        log.setBounds(200, 210, 100, 30);
        log.setBackground(new Color(0, 102, 204));
        log.setForeground(Color.WHITE);
        add(log);

        log.addActionListener(e -> login());

        setVisible(true);
    }

    void login() {
        String idText = sidField.getText().trim();
        if(idText.isEmpty()) { JOptionPane.showMessageDialog(this, "Enter Student ID"); return; }
        try {
            int id = Integer.parseInt(idText);
            Connection con = DBConnection.getConnection();
            if(con == null){ JOptionPane.showMessageDialog(this, "Database not available. Try again later."); return; }
            try(PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM students WHERE student_id=? AND password=?")){
                ps.setInt(1, id);
                ps.setString(2, new String(passField.getPassword()));
                try(ResultSet rs = ps.executeQuery()){
                    if (rs.next()) {
                        JOptionPane.showMessageDialog(this, "Login Successful!");
                        dispose();
                        new StudentDashboard(rs.getInt("student_id"));
                    } else {
                        JOptionPane.showMessageDialog(this, "Invalid ID or Password");
                    }
                }
            }
        } catch (NumberFormatException nfe){
            JOptionPane.showMessageDialog(this, "Student ID must be numeric.");
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Unexpected error. Please try again.");
        }
    }

    public static void main(String[] args) {
        new StudentLogin();
    }

    // Inner class for gradient background
    class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            // Create gradient from blue to light blue
            Color color1 = new Color(0, 102, 204);  // Dark blue
            Color color2 = new Color(51, 153, 255); // Light blue
            GradientPaint gradient = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);

            g2d.setPaint(gradient);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}