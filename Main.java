import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Thrown when a withdrawal would take the account balance below zero. */
class InsufficientFundsException extends Exception {

    private final double balance;
    private final double requested;

    public InsufficientFundsException(double balance, double requested) {
        super(String.format("Insufficient funds: balance is %.2f, requested %.2f (short by %.2f)",
                balance, requested, requested - balance));
        this.balance = balance;
        this.requested = requested;
    }

    public double getBalance() {
        return balance;
    }

    public double getRequested() {
        return requested;
    }

    public double getShortfall() {
        return requested - balance;
    }
}

/** A bank account that never allows a negative balance. */
class BankAccount {

    /** One entry in the transaction history. */
    public static class Transaction {
        private final String type;
        private final double amount;
        private final double balanceAfter;

        Transaction(String type, double amount, double balanceAfter) {
            this.type = type;
            this.amount = amount;
            this.balanceAfter = balanceAfter;
        }

        public String getType() {
            return type;
        }

        public double getAmount() {
            return amount;
        }

        public double getBalanceAfter() {
            return balanceAfter;
        }

        @Override
        public String toString() {
            return String.format("%-10s %10.2f   balance: %10.2f", type, amount, balanceAfter);
        }
    }

    private final String owner;
    private double balance;
    private final List<Transaction> transactions = new ArrayList<>();

    public BankAccount(String owner) {
        this.owner = owner;
        this.balance = 0.0;
    }

    public String getOwner() {
        return owner;
    }

    public double getBalance() {
        return balance;
    }

    /** Adds money to the account. The amount must be greater than zero. */
    public void deposit(double amount) {
        requirePositive(amount);
        balance += amount;
        transactions.add(new Transaction("DEPOSIT", amount, balance));
    }

    /**
     * Removes money from the account.
     * Throws InsufficientFundsException (and changes nothing) if the
     * amount is more than the current balance.
     */
    public void withdraw(double amount) throws InsufficientFundsException {
        requirePositive(amount);
        if (amount > balance) {
            throw new InsufficientFundsException(balance, amount);
        }
        balance -= amount;
        transactions.add(new Transaction("WITHDRAW", amount, balance));
    }

    /** Read-only view of the transaction history. */
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    /** Prints the full transaction history to the console. */
    public void printTransactions() {
        System.out.println("Transactions for " + owner + ":");
        if (transactions.isEmpty()) {
            System.out.println("  (no transactions yet)");
            return;
        }
        int i = 1;
        for (Transaction t : transactions) {
            System.out.printf("  %2d. %s%n", i++, t);
        }
    }

    private void requirePositive(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero: " + amount);
        }
    }
}

/** Driver that demonstrates each case. */
public class Main {

    public static void main(String[] args) {
        BankAccount account = new BankAccount("Asha");

        System.out.println("=== 1. New account ===");
        System.out.printf("Balance: %.2f%n%n", account.getBalance());

        System.out.println("=== 2. Deposit 500 ===");
        account.deposit(500);
        System.out.printf("Balance: %.2f%n%n", account.getBalance());

        System.out.println("=== 3. Withdraw 200 (allowed) ===");
        try {
            account.withdraw(200);
            System.out.printf("Balance: %.2f%n%n", account.getBalance());
        } catch (InsufficientFundsException e) {
            System.out.println("Unexpected: " + e.getMessage());
        }

        System.out.println("=== 4. Withdraw 1000 (overdraft, must be refused) ===");
        try {
            account.withdraw(1000);
            System.out.println("Unexpected: withdrawal went through!");
        } catch (InsufficientFundsException e) {
            System.out.println("Refused: " + e.getMessage());
            System.out.printf("Balance unchanged: %.2f%n%n", account.getBalance());
        }

        System.out.println("=== 5. Withdraw the exact balance (allowed, ends at 0) ===");
        try {
            account.withdraw(account.getBalance());
            System.out.printf("Balance: %.2f%n%n", account.getBalance());
        } catch (InsufficientFundsException e) {
            System.out.println("Unexpected: " + e.getMessage());
        }

        System.out.println("=== 6. Invalid amounts are rejected ===");
        try {
            account.deposit(-50);
        } catch (IllegalArgumentException e) {
            System.out.println("Refused: " + e.getMessage());
        }
        try {
            account.withdraw(0);
        } catch (IllegalArgumentException e) {
            System.out.println("Refused: " + e.getMessage());
        } catch (InsufficientFundsException e) {
            System.out.println("Unexpected: " + e.getMessage());
        }
        System.out.println();

        System.out.println("=== 7. Transaction list ===");
        account.printTransactions();
    }
}