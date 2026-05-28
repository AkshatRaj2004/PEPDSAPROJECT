import java.util.*;

// ─────────────────────────────────────────────
//  Transaction — node for LinkedList
// ─────────────────────────────────────────────
class Transaction {
    String type;      // DEPOSIT, WITHDRAW, TRANSFER
    double amount;
    String details;
    Transaction next; // LinkedList pointer

    Transaction(String type, double amount, String details) {
        this.type    = type;
        this.amount  = amount;
        this.details = details;
        this.next    = null;
    }

    @Override
    public String toString() {
        return String.format("  %-10s | ₹%8.2f | %s", type, amount, details);
    }
}

// ─────────────────────────────────────────────
//  TransactionHistory — Singly LinkedList
//  Stores all transactions for an account
// ─────────────────────────────────────────────
class TransactionHistory {
    private Transaction head;
    private int size;

    public void add(String type, double amount, String details) {
        Transaction t = new Transaction(type, amount, details);
        // Insert at front (O(1))
        t.next = head;
        head   = t;
        size++;
    }

    public void print() {
        if (head == null) { System.out.println("  No transactions yet."); return; }
        Transaction cur = head;
        while (cur != null) {
            System.out.println(cur);
            cur = cur.next;
        }
        System.out.println("  Total transactions: " + size);
    }
}

// ─────────────────────────────────────────────
//  Account — uses array for fixed-size PIN storage
// ─────────────────────────────────────────────
class Account {
    String accountNo;
    String holderName;
    double balance;
    int[]  pin;          // Array of 4 digits stores PIN
    TransactionHistory history;

    Account(String accountNo, String holderName, double initialDeposit, int[] pin) {
        this.accountNo   = accountNo;
        this.holderName  = holderName;
        this.balance     = initialDeposit;
        this.pin         = Arrays.copyOf(pin, 4);  // defensive array copy
        this.history     = new TransactionHistory();
        this.history.add("DEPOSIT", initialDeposit, "Account opened");
    }

    boolean verifyPin(int[] inputPin) {
        return Arrays.equals(this.pin, inputPin); // Array comparison
    }

    @Override
    public String toString() {
        return String.format("Account[%s] %s | Balance: ₹%.2f",
                accountNo, holderName, balance);
    }
}

// ─────────────────────────────────────────────
//  Bank — core system
//
//  Data Structures:
//   • Account[] accounts  — fixed-size Array to store accounts
//   • TransactionHistory  — Singly LinkedList per account
//   • int[] pin           — Array for PIN digits
// ─────────────────────────────────────────────
class Bank {

    private Account[] accounts;   // Array of accounts
    private int       count;      // current number of accounts
    private int       nextAccNo;  // auto-increment account number

    Bank(int capacity) {
        accounts  = new Account[capacity];
        count     = 0;
        nextAccNo = 1001;
    }

    // ── Linear search through array ──────────
    private int findIndex(String accountNo) {
        for (int i = 0; i < count; i++) {
            if (accounts[i].accountNo.equals(accountNo)) return i;
        }
        return -1;
    }

    private Account find(String accountNo) {
        int i = findIndex(accountNo);
        return i == -1 ? null : accounts[i];
    }

    // ── Create Account ───────────────────────
    public String createAccount(String name, double deposit, int[] pin) {
        if (count == accounts.length) {
            // Grow array by 2x (similar to ArrayList internals)
            accounts = Arrays.copyOf(accounts, accounts.length * 2);
            System.out.println("  [Array resized to " + accounts.length + "]");
        }
        if (pin.length != 4) { System.out.println("  PIN must be 4 digits."); return null; }
        if (deposit < 500)   { System.out.println("  Minimum opening deposit is ₹500."); return null; }

        String accNo = "ACC" + (nextAccNo++);
        accounts[count++] = new Account(accNo, name, deposit, pin);
        System.out.println("  Account created: " + accounts[count - 1]);
        return accNo;
    }

    // ── Deposit ──────────────────────────────
    public void deposit(String accountNo, double amount) {
        Account a = find(accountNo);
        if (a == null)     { System.out.println("  Account not found."); return; }
        if (amount <= 0)   { System.out.println("  Invalid amount.");    return; }

        a.balance += amount;
        a.history.add("DEPOSIT", amount, "Cash deposit");
        System.out.printf("  ₹%.2f deposited. New balance: ₹%.2f%n", amount, a.balance);
    }

    // ── Withdraw ─────────────────────────────
    public void withdraw(String accountNo, int[] pin, double amount) {
        Account a = find(accountNo);
        if (a == null)            { System.out.println("  Account not found.");    return; }
        if (!a.verifyPin(pin))    { System.out.println("  Incorrect PIN.");        return; }
        if (amount <= 0)          { System.out.println("  Invalid amount.");       return; }
        if (a.balance < amount)   { System.out.println("  Insufficient balance."); return; }

        a.balance -= amount;
        a.history.add("WITHDRAW", amount, "Cash withdrawal");
        System.out.printf("  ₹%.2f withdrawn. Remaining balance: ₹%.2f%n", amount, a.balance);
    }

    // ── Transfer ─────────────────────────────
    public void transfer(String fromAccNo, int[] pin, String toAccNo, double amount) {
        Account from = find(fromAccNo);
        Account to   = find(toAccNo);

        if (from == null)           { System.out.println("  Sender account not found.");   return; }
        if (to == null)             { System.out.println("  Receiver account not found."); return; }
        if (!from.verifyPin(pin))   { System.out.println("  Incorrect PIN.");              return; }
        if (from.balance < amount)  { System.out.println("  Insufficient balance.");       return; }

        from.balance -= amount;
        to.balance   += amount;
        from.history.add("TRANSFER", amount, "Sent to " + toAccNo);
        to.history.add  ("TRANSFER", amount, "Received from " + fromAccNo);
        System.out.printf("  ₹%.2f transferred from %s to %s%n", amount, fromAccNo, toAccNo);
    }

    // ── Balance Inquiry ──────────────────────
    public void checkBalance(String accountNo, int[] pin) {
        Account a = find(accountNo);
        if (a == null)          { System.out.println("  Account not found."); return; }
        if (!a.verifyPin(pin))  { System.out.println("  Incorrect PIN.");     return; }
        System.out.printf("  Balance for %s (%s): ₹%.2f%n",
                a.accountNo, a.holderName, a.balance);
    }

    // ── Transaction History ──────────────────
    public void printHistory(String accountNo) {
        Account a = find(accountNo);
        if (a == null) { System.out.println("  Account not found."); return; }
        System.out.println("  Transaction history for " + a.holderName + " (" + accountNo + "):");
        a.history.print();
    }

    // ── Delete Account ───────────────────────
    public void deleteAccount(String accountNo, int[] pin) {
        int idx = findIndex(accountNo);
        if (idx == -1)                       { System.out.println("  Account not found."); return; }
        if (!accounts[idx].verifyPin(pin))   { System.out.println("  Incorrect PIN.");     return; }

        System.out.println("  Deleted: " + accounts[idx]);
        // Shift array left (standard array deletion)
        for (int i = idx; i < count - 1; i++) {
            accounts[i] = accounts[i + 1];
        }
        accounts[--count] = null;
    }

    // ── Sort accounts by balance (Bubble Sort on Array) ──
    public void listAccountsByBalance() {
        Account[] sorted = Arrays.copyOf(accounts, count);
        // Bubble sort descending
        for (int i = 0; i < count - 1; i++) {
            for (int j = 0; j < count - i - 1; j++) {
                if (sorted[j].balance < sorted[j + 1].balance) {
                    Account tmp  = sorted[j];
                    sorted[j]    = sorted[j + 1];
                    sorted[j + 1]= tmp;
                }
            }
        }
        System.out.println("  ── Accounts by Balance (High → Low) ──");
        for (int i = 0; i < count; i++) {
            System.out.println("  " + (i + 1) + ". " + sorted[i]);
        }
    }

    // ── Bank Summary ─────────────────────────
    public void bankSummary() {
        double total = 0;
        for (int i = 0; i < count; i++) total += accounts[i].balance;
        System.out.printf("  Total accounts: %d | Total deposits held: ₹%.2f%n", count, total);
    }
}

// ─────────────────────────────────────────────
//  Main — demo
// ─────────────────────────────────────────────
public class BankingManagementSystem {

    public static void main(String[] args) {

        Bank bank = new Bank(3); // start with capacity 3 to demo array resize

        sep("Create Accounts");
        String acc1 = bank.createAccount("Alice",   50000, new int[]{1,2,3,4});
        String acc2 = bank.createAccount("Bob",     30000, new int[]{5,6,7,8});
        String acc3 = bank.createAccount("Charlie", 20000, new int[]{9,0,1,2});
        String acc4 = bank.createAccount("Diana",   15000, new int[]{3,3,3,3}); // triggers resize

        sep("Deposit");
        bank.deposit(acc1, 10000);
        bank.deposit(acc2, 5000);

        sep("Withdraw");
        bank.withdraw(acc1, new int[]{1,2,3,4}, 8000);
        bank.withdraw(acc3, new int[]{9,9,9,9}, 5000);  // wrong PIN

        sep("Transfer");
        bank.transfer(acc2, new int[]{5,6,7,8}, acc3, 10000);
        bank.transfer(acc4, new int[]{3,3,3,3}, acc1, 50000); // insufficient

        sep("Balance Inquiry");
        bank.checkBalance(acc1, new int[]{1,2,3,4});
        bank.checkBalance(acc3, new int[]{9,0,1,2});

        sep("Accounts sorted by Balance");
        bank.listAccountsByBalance();

        sep("Transaction History — Bob");
        bank.printHistory(acc2);

        sep("Transaction History — Charlie");
        bank.printHistory(acc3);

        sep("Delete Account — Diana");
        bank.deleteAccount(acc4, new int[]{3,3,3,3});

        sep("Bank Summary");
        bank.bankSummary();
        bank.listAccountsByBalance();
    }

    static void sep(String title) {
        System.out.println("\n══ " + title + " ══");
    }
}
