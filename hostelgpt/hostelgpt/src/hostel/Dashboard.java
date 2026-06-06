package hostel;

import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {
    public Dashboard() {
        setTitle("Admin Dashboard - Hostel Management");
        setSize(800, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(240, 245, 255));
        setLayout(null);
        initializeComponents();
        setVisible(true);
    }

    private void initializeComponents() {
        // Header
        JLabel title = new JLabel("🏨 Hostel Management System - Admin");
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(new Color(30, 41, 59));
        title.setBounds(150, 40, 600, 50);
        add(title);

        // Subtitle
        JLabel subtitle = new JLabel("Welcome Administrator");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitle.setForeground(new Color(100, 116, 139));
        subtitle.setBounds(350, 85, 500, 25);
        add(subtitle);

        // Buttons
        JButton studReg = createButton("👤 Student Registration", 150);
        JButton room = createButton("🏠 Room Management", 220);
        JButton fee = createButton("💰 Fee Management", 290);
        JButton comp = createButton("📋 View Complaints", 360);
        JButton leave = createButton("📋 Leave Management", 430);
        JButton logout = createButton("🚪 Logout", 500);
        // In Dashboard.java, add this button:
      /*  JButton leaveMgmt = createButton("📋 Leave Management", 360);
        leaveMgmt.addActionListener(e -> new AdminLeaveView());
        add(leaveMgmt);*/
        // Add action listeners
        studReg.addActionListener(e -> openStudentRegistration());
        room.addActionListener(e -> openRoomManagement());
        fee.addActionListener(e -> openFeeManagement());
        comp.addActionListener(e -> openComplaintsView());
        leave.addActionListener(e -> openAdminLeaveView());
        logout.addActionListener(e -> logout());

        // Add buttons to frame
        add(studReg);
        add(room);
        add(fee);
        add(comp);
        add(leave);
        add(logout);
    }

    private JButton createButton(String text, int y) {
        JButton button = new JButton(text);
        button.setBounds(200, y, 400, 50);
        button.setBackground(new Color(59, 130, 246));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Segoe UI", Font.BOLD, 18));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void openStudentRegistration() {
        new StudentRegistration();
    }

    private void openRoomManagement() {
        new RoomAllocation();
    }

    private void openFeeManagement() {
        new PaidStudentsList(); // Shows who paid fees
    }

    private void openComplaintsView() {
        new AdminComplaintsView(); // View complaints
    }

    private void openAdminLeaveView(){
        new AdminLeaveView();
    }
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            new HomePage();
        }
    }

    public static void main(String[] args) {
        new Dashboard();
    }
}
