package hostel;
import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class StudentDashboard extends JFrame {
    int sid;
    String studentName;

    public StudentDashboard(int id){
        sid = id;
        studentName = getStudentName(sid); // Get student name from database

        setTitle("Student Dashboard - " + studentName);
        setSize(800,600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Set gradient background
        setContentPane(new GradientPanel());
        setLayout(null);

        // Main content panel
        JPanel mainPanel = new JPanel();
        mainPanel.setBounds(150, 80, 500, 400);
        mainPanel.setBackground(new Color(255, 255, 255, 220));
        mainPanel.setLayout(null);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 150), 2),
                BorderFactory.createEmptyBorder(30, 20, 30, 20)
        ));
        add(mainPanel);

        JLabel title = new JLabel("🎓 Welcome "+studentName);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(41, 128, 185));
        title.setBounds(100, 20, 400, 40);
        mainPanel.add(title);

        // Student ID label
        JLabel idLabel = new JLabel("Student ID: " + sid);
        idLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        idLabel.setForeground(new Color(100, 100, 100));
        idLabel.setBounds(100, 90, 400, 25);
        mainPanel.add(idLabel);

        JButton room = btn("🏠 View / Select Room", 130);
        JButton fee = btn("💰 Pay Fees", 190);
        JButton comp = btn("📝 Register Complaint", 250);
        JButton leave = btn("📋 Leave / Return Log", 310);

        room.addActionListener(e -> new StudentRoomSelect(sid));
        fee.addActionListener(e -> new FeeManagement(sid));
        comp.addActionListener(e -> new StudentComplaint(sid));
        leave.addActionListener(e -> new LeaveLog(sid));

        mainPanel.add(room);
        mainPanel.add(fee);
        mainPanel.add(comp);
        mainPanel.add(leave);
        setVisible(true);
    }

    // Method to get student name from database
    private String getStudentName(int studentId) {
        String name = "Student"; // Default name
        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT name FROM students WHERE student_id = ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, studentId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                name = rs.getString("name");
            }
        } catch (Exception e) {
            e.printStackTrace();
            name = "Student " + studentId; // Fallback name
        }
        return name;
    }

    JButton btn(String text, int y) {
        JButton b = new JButton(text);
        b.setBounds(50, y, 400, 50);
        b.setBackground(new Color(70, 130, 180));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 16));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(50, 110, 160), 2),
                BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));

        // Add hover effect
        b.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                b.setBackground(new Color(65, 105, 225));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                b.setBackground(new Color(70, 130, 180));
            }
        });
        return b;
    }

    // Gradient background panel
    class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color color1 = new Color(135, 206, 250);
            Color color2 = new Color(70, 130, 180);
            GradientPaint gp = new GradientPaint(0, 0, color1, getWidth(), getHeight(), color2);
            g2d.setPaint(gp);
            g2d.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}