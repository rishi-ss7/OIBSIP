import java.util.ArrayList;
import java.util.List;

/**
 * Represents a bank account with balance and its own transaction history.
 */
public class Account {
    private String accountId;
    private String userId;
    private String pin;
    private double balance;
    private List<Transaction> transactionHistory;

    public Account(String accountId, String userId, String pin, double balance) {
        this.accountId = accountId;
        this.userId = userId;
        this.pin = pin;
        this.balance = balance;
        this.transactionHistory = new ArrayList<>();
    }

    public String getAccountId() {
        return accountId;
    }

    public String getUserId() {
        return userId;
    }

    public boolean validatePin(String enteredPin) {
        return this.pin.equals(enteredPin);
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        balance += amount;
        transactionHistory.add(new Transaction("DEPOSIT", amount, balance));
    }

    public boolean withdraw(double amount) {
        if (amount > balance) {
            return false; // insufficient funds
        }
        balance -= amount;
        transactionHistory.add(new Transaction("WITHDRAW", amount, balance));
        return true;
    }

    public void recordTransferOut(double amount, String toAccountId) {
        balance -= amount;
        transactionHistory.add(new Transaction("TRANSFER OUT to " + toAccountId, amount, balance));
    }

    public void recordTransferIn(double amount, String fromAccountId) {
        balance += amount;
        transactionHistory.add(new Transaction("TRANSFER IN from " + fromAccountId, amount, balance));
    }

    public List<Transaction> getTransactionHistory() {
        return transactionHistory;
    }
}
