package hostel;

import java.sql.*;

public class FixDatabase {
    public static void main(String[] args) {
        try (Connection con = DBConnection.getConnection()) {
            // Fix overpaid amounts
            String fixSql = "UPDATE fee_records SET paid_amount = total_fee, due_amount = 0 WHERE due_amount < 0";
            PreparedStatement ps = con.prepareStatement(fixSql);
            int fixedRows = ps.executeUpdate();

            System.out.println("Fixed " + fixedRows + " overpaid records");

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}