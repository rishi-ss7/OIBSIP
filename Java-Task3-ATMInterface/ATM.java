import java.util.List;
import java.util.Scanner;

/**
 * Handles the ATM session: login, menu display, and routing user choices
 * to the correct Account/Bank operation.
 */
public class ATM {
    private Bank bank;
    private Scanner scanner;
    private static final int MAX_PIN_ATTEMPTS = 3;

    public ATM(Bank bank, Scanner scanner) {
        this.bank = bank;
        this.scanner = scanner;
    }

    public void start() {
        System.out.println("=================================================");
        System.out.println("        WELCOME TO OASIS INFOBYTE ATM");
        System.out.println("=================================================");
        System.out.println("(Demo accounts -> User ID: 1001 PIN: 1234 | 1002/4321 | 1003/0000)\n");

        Account loggedInAccount = login();

        if (loggedInAccount == null) {
            System.out.println("\nToo many incorrect attempts. Access denied. Exiting...");
            return;
        }

        System.out.println("\nLogin successful! Welcome, User " + loggedInAccount.getUserId());
        runMainMenu(loggedInAccount);
    }

    private Account login() {
        int attempts = 0;
        while (attempts < MAX_PIN_ATTEMPTS) {
            System.out.print("Enter User ID: ");
            String userId = scanner.nextLine().trim();
            System.out.print("Enter PIN: ");
            String pin = scanner.nextLine().trim();

            Account account = bank.authenticate(userId, pin);
            if (account != null) {
                return account;
            }

            attempts++;
            System.out.println("Invalid User ID or PIN. Attempts remaining: " + (MAX_PIN_ATTEMPTS - attempts));
        }
        return null;
    }

    private void runMainMenu(Account account) {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    showTransactionHistory(account);
                    break;
                case "2":
                    handleWithdraw(account);
                    break;
                case "3":
                    handleDeposit(account);
                    break;
                case "4":
                    handleTransfer(account);
                    break;
                case "5":
                    running = false;
                    System.out.println("\nThank you for using Oasis Infobyte ATM. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please choose between 1-5.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n---------------- MAIN MENU ----------------");
        System.out.println("1. Transaction History");
        System.out.println("2. Withdraw");
        System.out.println("3. Deposit");
        System.out.println("4. Transfer");
        System.out.println("5. Quit");
        System.out.print("Choose an option: ");
    }

    private void showTransactionHistory(Account account) {
        List<Transaction> history = account.getTransactionHistory();
        System.out.println("\n----- TRANSACTION HISTORY -----");
        if (history.isEmpty()) {
            System.out.println("No transactions yet in this session.");
        } else {
            for (Transaction t : history) {
                System.out.println(t);
            }
        }
        System.out.printf("Current Balance: %.2f%n", account.getBalance());
    }

    private void handleWithdraw(Account account) {
        double amount = readAmount("Enter amount to withdraw: ");
        if (amount <= 0) {
            System.out.println("Invalid amount.");
            return;
        }
        boolean success = account.withdraw(amount);
        if (success) {
            System.out.printf("Withdrawal successful. New balance: %.2f%n", account.getBalance());
        } else {
            System.out.println("Insufficient Funds!");
        }
    }

    private void handleDeposit(Account account) {
        double amount = readAmount("Enter amount to deposit: ");
        if (amount <= 0) {
            System.out.println("Invalid amount.");
            return;
        }
        account.deposit(amount);
        System.out.printf("Deposit successful. New balance: %.2f%n", account.getBalance());
    }

    private void handleTransfer(Account account) {
        System.out.print("Enter recipient Account/User ID: ");
        String toId = scanner.nextLine().trim();
        double amount = readAmount("Enter amount to transfer: ");

        if (amount <= 0) {
            System.out.println("Invalid amount.");
            return;
        }
        if (amount > account.getBalance()) {
            System.out.println("Insufficient Funds!");
            return;
        }

        boolean success = bank.transfer(account, toId, amount);
        if (success) {
            System.out.printf("Transfer successful. New balance: %.2f%n", account.getBalance());
        } else {
            System.out.println("Transfer failed. Check the recipient Account ID and try again.");
        }
    }

    private double readAmount(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine().trim();
        try {
            return Double.parseDouble(input);
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
