import java.util.HashMap;
import java.util.Map;

/**
 * Holds all accounts and provides lookup / authentication / transfer logic.
 */
public class Bank {
    private Map<String, Account> accounts;

    public Bank() {
        accounts = new HashMap<>();
        seedDemoAccounts();
    }

    // Pre-loaded demo accounts so the interviewer/evaluator can log in immediately.
    private void seedDemoAccounts() {
        accounts.put("1001", new Account("1001", "1001", "1234", 5000.00));
        accounts.put("1002", new Account("1002", "1002", "4321", 10000.00));
        accounts.put("1003", new Account("1003", "1003", "0000", 2500.00));
    }

    public Account authenticate(String userId, String pin) {
        Account acc = accounts.get(userId);
        if (acc != null && acc.validatePin(pin)) {
            return acc;
        }
        return null;
    }

    public Account getAccountById(String accountId) {
        return accounts.get(accountId);
    }

    /**
     * Transfers money from one account to another.
     * Returns true if successful, false if insufficient funds or invalid recipient.
     */
    public boolean transfer(Account from, String toAccountId, double amount) {
        Account to = accounts.get(toAccountId);
        if (to == null || to.getAccountId().equals(from.getAccountId())) {
            return false;
        }
        if (amount > from.getBalance()) {
            return false;
        }
        from.recordTransferOut(amount, toAccountId);
        to.recordTransferIn(amount, from.getAccountId());
        return true;
    }
}
