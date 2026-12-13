import java.math.BigDecimal;
import java.util.Scanner;

/**
 * Beginner-friendly console Banking Management System.
 * Requires MySQL Server and MySQL Connector/J.
 */
public class Main {
    private static final Scanner SCANNER = new Scanner(System.in);

    public static void main(String[] args) {
        BankService bank = new BankService();
        System.out.println("==================================");
        System.out.println("   BANKING MANAGEMENT SYSTEM");
        System.out.println("==================================");

        while (true) {
            System.out.println("\n1. Create account");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            int choice = readInt("Choose an option: ");

            try {
                switch (choice) {
                    case 1 -> createAccount(bank);
                    case 2 -> login(bank);
                    case 3 -> {
                        System.out.println("Thank you for using the application.");
                        return;
                    }
                    default -> System.out.println("Please choose 1, 2, or 3.");
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private static void createAccount(BankService bank) throws Exception {
        System.out.print("Customer name: ");
        String name = SCANNER.nextLine().trim();
        System.out.print("Create a 4-12 character PIN/password: ");
        String pin = SCANNER.nextLine();

        if (name.isBlank() || pin.length() < 4 || pin.length() > 12) {
            System.out.println("Name is required and PIN/password must be 4-12 characters.");
            return;
        }

        BigDecimal openingBalance = readMoney("Opening deposit (enter 0 if none): ");
        if (openingBalance.compareTo(BigDecimal.ZERO) < 0) {
            System.out.println("Opening deposit cannot be negative.");
            return;
        }

        long accountNumber = bank.createAccount(name, pin, openingBalance);
        System.out.println("Account created successfully!");
        System.out.println("Your account number is: " + accountNumber);
        System.out.println("Keep this number for login.");
    }

    private static void login(BankService bank) throws Exception {
        long accountNumber = readLong("Account number: ");
        System.out.print("PIN/password: ");
        String pin = SCANNER.nextLine();

        if (!bank.authenticate(accountNumber, pin)) {
            System.out.println("Invalid account number or PIN/password.");
            return;
        }

        System.out.println("Login successful.");
        while (true) {
            System.out.println("\n===== ACCOUNT MENU =====");
            System.out.println("1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Check balance");
            System.out.println("4. Transaction history");
            System.out.println("5. Logout");
            int choice = readInt("Choose an option: ");

            try {
                switch (choice) {
                    case 1 -> {
                        BigDecimal amount = readMoney("Deposit amount: ");
                        bank.deposit(accountNumber, amount);
                        System.out.println("Deposit successful.");
                    }
                    case 2 -> {
                        BigDecimal amount = readMoney("Withdrawal amount: ");
                        bank.withdraw(accountNumber, amount);
                        System.out.println("Withdrawal successful.");
                    }
                    case 3 -> System.out.println("Current balance: ₹" + bank.getBalance(accountNumber));
                    case 4 -> bank.printTransactions(accountNumber);
                    case 5 -> {
                        System.out.println("Logged out.");
                        return;
                    }
                    default -> System.out.println("Please choose 1-5.");
                }
            } catch (Exception e) {
                System.out.println("Operation failed: " + e.getMessage());
            }
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(SCANNER.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a whole number.");
            }
        }
    }

    private static long readLong(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Long.parseLong(SCANNER.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid account number.");
            }
        }
    }

    private static BigDecimal readMoney(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return new BigDecimal(SCANNER.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid amount, e.g. 500 or 500.50.");
            }
        }
    }
}
