# Bank Account (No Overdraft)

A small Java program that models a bank account which **refuses an overdraft** instead of allowing a negative balance.

## What's included

Everything is in a single file, `Main.java`, which contains three classes:

| Class | Purpose |
|-------|---------|
| `BankAccount` | The account: `deposit`, `withdraw`, `getBalance`, and a printable transaction list |
| `InsufficientFundsException` | Custom checked exception thrown when a withdrawal exceeds the balance |
| `Main` | Driver that demonstrates each case |

## How to run

Requires JDK 8 or newer.

```bash
javac Main.java
java Main
```

## Expected output

```
=== 1. New account ===
Balance: 0.00

=== 2. Deposit 500 ===
Balance: 500.00

=== 3. Withdraw 200 (allowed) ===
Balance: 300.00

=== 4. Withdraw 1000 (overdraft, must be refused) ===
Refused: Insufficient funds: balance is 300.00, requested 1000.00 (short by 700.00)
Balance unchanged: 300.00

=== 5. Withdraw the exact balance (allowed, ends at 0) ===
Balance: 0.00

=== 6. Invalid amounts are rejected ===
Refused: Amount must be greater than zero: -50.0
Refused: Amount must be greater than zero: 0.0

=== 7. Transaction list ===
Transactions for Asha:
   1. DEPOSIT        500.00   balance:     500.00
   2. WITHDRAW       200.00   balance:     300.00
   3. WITHDRAW       300.00   balance:       0.00
```

## Design decisions

- **Checked exception for overdrafts.** `InsufficientFundsException` extends `Exception`, so callers must handle a refused withdrawal. It carries the balance, the requested amount and the shortfall.
- **Failed operations change nothing.** A refused withdrawal leaves the balance unchanged and is not added to the transaction list.
- **Invalid amounts** (zero or negative) throw `IllegalArgumentException`. That is a programming error, not a funds problem, so it is kept separate from the custom exception.
- **Withdrawing the exact balance is allowed**, ending at 0. Only an amount greater than the balance is refused.
- **Read-only history.** `getTransactions()` returns an unmodifiable list so outside code cannot alter the record.
- **Single file.** All classes live in `Main.java` to keep the project simple. Only `Main` is public, so the file name must stay `Main.java`.
- **`double` for money** keeps the code simple for this exercise. A real banking system should use `BigDecimal` or integer cents to avoid rounding errors.
