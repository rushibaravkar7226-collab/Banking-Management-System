import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class BankService {

    public long createAccount(String name, String pin, BigDecimal openingBalance)
            throws SQLException {
        if (openingBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Opening balance cannot be negative.");
        }

        String sql = "INSERT INTO accounts (customer_name, pin_hash, balance) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, name);
            ps.setString(2, PinUtil.hash(pin));
            ps.setBigDecimal(3, openingBalance);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long accountNumber = keys.getLong(1);
                    if (openingBalance.compareTo(BigDecimal.ZERO) > 0) {
                        recordTransaction(con, accountNumber, "DEPOSIT", openingBalance);
                    }
                    return accountNumber;
                }
            }
        }
        throw new SQLException("Account was created but no account number was returned.");
    }

    public boolean authenticate(long accountNumber, String pin) throws SQLException {
        String sql = "SELECT pin_hash FROM accounts WHERE account_number = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getString("pin_hash").equals(PinUtil.hash(pin));
            }
        }
    }

    public BigDecimal getBalance(long accountNumber) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE account_number = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Account not found.");
                }
                return rs.getBigDecimal("balance");
            }
        }
    }

    public void deposit(long accountNumber, BigDecimal amount) throws SQLException {
        requirePositive(amount);
        String update = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(update)) {
                ps.setBigDecimal(1, amount);
                ps.setLong(2, accountNumber);
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("Account not found.");
                }
                recordTransaction(con, accountNumber, "DEPOSIT", amount);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public void withdraw(long accountNumber, BigDecimal amount) throws SQLException {
        requirePositive(amount);
        String update = "UPDATE accounts SET balance = balance - ? "
                + "WHERE account_number = ? AND balance >= ?";
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(update)) {
                ps.setBigDecimal(1, amount);
                ps.setLong(2, accountNumber);
                ps.setBigDecimal(3, amount);
                int changed = ps.executeUpdate();
                if (changed != 1) {
                    throw new SQLException("Account not found or insufficient balance.");
                }
                recordTransaction(con, accountNumber, "WITHDRAWAL", amount);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public void printTransactions(long accountNumber) throws SQLException {
        String sql = "SELECT transaction_type, amount, transaction_date "
                + "FROM transactions WHERE account_number = ? "
                + "ORDER BY transaction_date DESC, transaction_id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                System.out.println("\n--- Transaction History ---");
                boolean found = false;
                while (rs.next()) {
                    found = true;
                    System.out.printf("%s | ₹%s | %s%n",
                            rs.getString("transaction_type"),
                            rs.getBigDecimal("amount"),
                            rs.getTimestamp("transaction_date"));
                }
                if (!found) {
                    System.out.println("No transactions found.");
                }
            }
        }
    }

    private static void requirePositive(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
    }

    private static void recordTransaction(Connection con, long accountNumber,
                                           String type, BigDecimal amount)
            throws SQLException {
        String sql = "INSERT INTO transactions (account_number, transaction_type, amount) "
                + "VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            ps.setString(2, type);
            ps.setBigDecimal(3, amount);
            ps.executeUpdate();
        }
    }
}
