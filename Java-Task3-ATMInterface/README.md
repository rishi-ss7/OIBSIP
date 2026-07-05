# Task 3 · ATM Interface

**Track:** Java Development — Oasis Infobyte SIP

## Objective
A console-based simulation of an ATM machine that allows users to authenticate
with a User ID + PIN and perform standard banking transactions: view
transaction history, withdraw, deposit, and transfer money.

## Tech Stack
- Java (Object-Oriented, console application)
- No external libraries required

## Project Structure / Classes
| Class | Responsibility |
|---|---|
| `Main.java` | Entry point — starts the ATM session |
| `ATM.java` | Handles login flow and the main menu / user interaction |
| `Account.java` | Stores balance, PIN, and per-account transaction history |
| `Bank.java` | Stores all accounts, handles authentication and transfers |
| `Transaction.java` | Represents a single logged transaction (type, amount, timestamp) |

## How to Run
```bash
javac *.java
java Main
```

## Demo Accounts (pre-seeded for evaluation)
| User ID | PIN | Starting Balance |
|---|---|---|
| 1001 | 1234 | 5000.00 |
| 1002 | 4321 | 10000.00 |
| 1003 | 0000 | 2500.00 |

## Features Implemented
- [x] Login with User ID + PIN; **denies access after 3 incorrect attempts**
- [x] Main menu with:
  - Transaction History — shows a log of all transactions in the current session
  - Withdraw — validates sufficient balance before updating
  - Deposit — updates balance and logs transaction
  - Transfer — validates recipient + balance, updates both accounts, logs transaction
  - Quit — goodbye message and exit
- [x] Balance check before withdrawal/transfer — shows **"Insufficient Funds!"** if too low
- [x] All transactions stored in an `ArrayList<Transaction>` per account and displayed
      clearly in Transaction History
- [x] 5 distinct Java classes: `ATM`, `Account`, `Transaction`, `Bank`, `Main`

## Sample Run
```
Enter User ID: 1001
Enter PIN: 1234

Login successful! Welcome, User 1001

---------------- MAIN MENU ----------------
1. Transaction History
2. Withdraw
3. Deposit
4. Transfer
5. Quit
Choose an option: 3
Enter amount to deposit: 1000
Deposit successful. New balance: 6000.00
```

## Notes
- PINs and balances are stored in-memory only (reset on every run) — this is a
  learning/demo project, not a production banking system.
- Encapsulation is used throughout (private fields with controlled access via methods).
