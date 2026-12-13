# Banking Management System (Java + MySQL)

Beginner-friendly console project with account creation, login, deposits, withdrawals,
balance inquiry, and transaction history.

## Requirements
- JDK 17 or newer
- MySQL Server and MySQL Workbench
- MySQL Connector/J JDBC driver

## 1. Create the database
Open MySQL Workbench, connect to your local server, open `database/schema.sql`, and run it.

## 2. Configure the MySQL password
Open `src/DBConnection.java` and replace `CHANGE_ME` with your local MySQL password.
Do not publish your real database password to GitHub.

## 3. Add MySQL Connector/J
Download Connector/J from:
https://dev.mysql.com/downloads/connector/j/

Extract the download and locate the `mysql-connector-j-<version>.jar` file.

### Windows PowerShell
From the `BankingManagementSystem` folder, compile (replace the jar path with your actual path):

```powershell
javac -cp ".;C:\path\to\mysql-connector-j-<version>.jar" -d out src\*.java
java -cp "out;C:\path\to\mysql-connector-j-<version>.jar" Main
```

### macOS/Linux
```bash
javac -cp ".:/path/to/mysql-connector-j-<version>.jar" -d out src/*.java
java -cp "out:/path/to/mysql-connector-j-<version>.jar" Main
```

## Features
1. Create account with an automatically generated account number
2. Authenticate using account number and PIN/password
3. Deposit money
4. Withdraw money only when sufficient funds exist
5. Check balance
6. View transaction history

## Learning notes
- `Main.java`: console menu and user input
- `DBConnection.java`: JDBC connection settings
- `BankService.java`: SQL and banking operations
- `PinUtil.java`: educational PIN hashing helper
- `database/schema.sql`: database tables

## Important limitations
This is a learning/demo project, not a real banking system. SHA-256 alone is not a production-grade password hashing scheme; production authentication should use a password-hashing algorithm such as Argon2id, scrypt, bcrypt, or PBKDF2 with unique salts, plus rate limiting and other controls. Never use real customer or financial data.
