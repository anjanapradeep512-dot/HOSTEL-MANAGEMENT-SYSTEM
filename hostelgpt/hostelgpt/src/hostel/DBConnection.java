package hostel;
import java.sql.*;
import javax.swing.JOptionPane;

public class DBConnection {
    private static Connection con;
    public static Connection getConnection() {
        try {
            if (con == null || con.isClosed()) {
                try {
                    Class.forName("com.mysql.cj.jdbc.Driver");
                } catch (ClassNotFoundException cnf) {
                    JOptionPane.showMessageDialog(null,
                            "MySQL driver not found. Please ensure mysql-connector-j is on the classpath.",
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
                try {
                    con = DriverManager.getConnection(
                            "jdbc:mysql://localhost:3306/hostel",
                            "admin","admin@123");
                } catch (SQLException se) {
                    JOptionPane.showMessageDialog(null,
                            "Unable to connect to database. Please start MySQL and verify credentials.",
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                    return null;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return con;
    }
}
/*package hostel;
import java.sql.*;

public class DBConnection {
    static Connection con;

    public static Connection getConnection() {
        try {
            if (con == null) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                con = DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/hostel", // your DB name
                        "admin",                              // your MySQL username
                        "admin@123"                           // your MySQL password
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return con;
    }
}*/

