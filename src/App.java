import java.sql.*;
import java.util.Scanner;

public class App {
    static Connection con;
    static Scanner sc = new Scanner(System.in);
    static int acc;
    static int pass;

    public static void main(String[] args) throws Exception {

        Class.forName("com.mysql.cj.jdbc.Driver");

        con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/atm_machine", "root",
                "root");

        System.out.println("Connection Establish");

        System.out.println("Enter your Account number: ");
        acc = sc.nextInt();

        System.out.println("Enter Password: ");
        pass = sc.nextInt();

        while (true) {
            System.out.println("Welcome to ATM MACHINE");
            System.out.println("1. Check Balance");
            System.out.println("2. Withdraw cash.");
            System.out.println("3. Deposit cash.");
            System.out.println("4. Change Password.");
            System.out.println("5. Exit");

            System.out.println("Enter your Choice: ");
            String choice = sc.nextLine();

            switch (choice) {
                case "1":
                    checkBalance();
                    break;
                case "2":
                    withdrawCash();
                    break;
                case "3":
                    depositCash();
                    break;
                case "4":
                    changePass();
                    break;
                case "5":
                    sc.close();
                    return;

                default:
                    System.out.println("Enter Correct Option");
                    break;
            }
        } // loop end
    }// main method end

    static void checkBalance() throws SQLException {
        String sql = "SELECT Balance FROM ATM WHERE Acc_no = ? AND Pass = ?";
        try (PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setInt(1, acc);
            pst.setInt(2, pass);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Your Balance is: " + rs.getDouble("Balance"));
                } else {
                    System.out.println("Invalid Account Number or Password!");
                }
            }
        }
    }

    static void withdrawCash() throws SQLException {
        System.out.print("Enter amount to withdraw: ");
        double amount = Double.parseDouble(sc.nextLine().trim());
        if (amount <= 0) {
            System.out.println("Enter a positive amount.");
            return;
        }

        // Check balance
        String sel = "SELECT Balance FROM ATM WHERE Acc_no = ? AND Pass = ? FOR UPDATE";
        String upd = "UPDATE ATM SET Balance = Balance - ? WHERE Acc_no = ?";

        try {
            con.setAutoCommit(false);
            try (PreparedStatement pst = con.prepareStatement(sel)) {
                pst.setInt(1, acc);
                pst.setInt(2, pass);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        double bal = rs.getDouble("Balance");
                        if (bal >= amount) {
                            try (PreparedStatement up = con.prepareStatement(upd)) {
                                up.setDouble(1, amount);
                                up.setInt(2, acc);
                                int updated = up.executeUpdate();
                                if (updated == 1) {
                                    con.commit();
                                    System.out.println("Withdrawal successful. New balance:");
                                    checkBalance();
                                } else {
                                    con.rollback();
                                    System.out.println("Withdrawal failed.");
                                }
                            }
                        } else {
                            con.rollback();
                            System.out.println("Insufficient balance.");
                        }
                    } else {
                        con.rollback();
                        System.out.println("Invalid Account Number or Password!");
                    }
                }
            }
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

    static void depositCash() throws SQLException {
        System.out.print("Enter amount to deposit: ");
        double amount = Double.parseDouble(sc.nextLine().trim());
        if (amount <= 0) {
            System.out.println("Enter a positive amount.");
            return;
        }

        String upd = "UPDATE ATM SET Balance = Balance + ? WHERE Acc_no = ? AND Pass = ?";
        try (PreparedStatement pst = con.prepareStatement(upd)) {
            pst.setDouble(1, amount);
            pst.setInt(2, acc);
            pst.setInt(3, pass);
            int updated = pst.executeUpdate();
            if (updated == 1) {
                System.out.println("Deposit successful. New balance:");
                checkBalance();
            } else {
                System.out.println("Invalid Account Number or Password! Deposit failed.");
            }
        }
    }

    static void changePass() throws SQLException {
        System.out.print("Enter current password: ");
        int current = Integer.parseInt(sc.nextLine().trim());
        if (current != pass) {
            System.out.println("Current password is incorrect.");
            return;
        }
        System.out.print("Enter new password: ");
        int newPass = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Confirm new password: ");
        int conf = Integer.parseInt(sc.nextLine().trim());
        if (newPass != conf) {
            System.out.println("Passwords do not match.");
            return;
        }

        String upd = "UPDATE ATM SET Pass = ? WHERE Acc_no = ? AND Pass = ?";
        try (PreparedStatement pst = con.prepareStatement(upd)) {
            pst.setInt(1, newPass);
            pst.setInt(2, acc);
            pst.setInt(3, pass);
            int updated = pst.executeUpdate();
            if (updated == 1) {
                pass = newPass; // update local copy
                System.out.println("Password changed successfully.");
            } else {
                System.out.println("Password change failed.");
            }
        }
    }
}