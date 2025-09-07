package atm;
import java.util.*;

//---------------- CLASS 1: Main ATM ----------------
public class ATM {
 private static Scanner sc = new Scanner(System.in);
 private static Bank bank = new Bank();
 private static User currentUser;

 public static void main(String[] args) {
     // Seed demo users
     bank.addUser(new User("user1", "1234", 5000.0));
     bank.addUser(new User("user2", "4321", 3000.0));

     System.out.println("===== Welcome to Java ATM System =====");

     // Login
     while (true) {
         System.out.print("Enter User ID: ");
         String userId = sc.nextLine();
         System.out.print("Enter PIN: ");
         String pin = sc.nextLine();

         currentUser = bank.authenticate(userId, pin);
         if (currentUser != null) {
             System.out.println("\nLogin Successful! Welcome " + currentUser.getUserId() + "\n");
             showMenu();
             break;
         } else {
             System.out.println("Invalid ID or PIN. Try again.\n");
         }
     }
 }

 // ATM Menu
 private static void showMenu() {
     while (true) {
         System.out.println("===== ATM Menu =====");
         System.out.println("1. Transaction History");
         System.out.println("2. Withdraw");
         System.out.println("3. Deposit");
         System.out.println("4. Transfer");
         System.out.println("5. Quit");
         System.out.print("Choose an option: ");
         int choice = sc.nextInt();
         sc.nextLine(); // clear buffer

         switch (choice) {
             case 1 -> currentUser.getHistory().printHistory();
             case 2 -> doWithdraw();
             case 3 -> doDeposit();
             case 4 -> doTransfer();
             case 5 -> {
                 System.out.println("Thank you for using Java ATM. Goodbye!");
                 return;
             }
             default -> System.out.println("Invalid choice. Try again.");
         }
         System.out.println();
     }
 }

 private static void doWithdraw() {
     System.out.print("Enter amount to withdraw: ");
     double amt = sc.nextDouble();
     sc.nextLine();
     if (currentUser.withdraw(amt)) {
         System.out.println("Withdrawal successful!");
     } else {
         System.out.println("Insufficient balance or invalid amount.");
     }
 }

 private static void doDeposit() {
     System.out.print("Enter amount to deposit: ");
     double amt = sc.nextDouble();
     sc.nextLine();
     currentUser.deposit(amt);
     System.out.println("Deposit successful!");
 }

 private static void doTransfer() {
     System.out.print("Enter recipient User ID: ");
     String recipientId = sc.nextLine();
     User recipient = bank.findUser(recipientId);

     if (recipient == null) {
         System.out.println("Recipient not found.");
         return;
     }

     System.out.print("Enter amount to transfer: ");
     double amt = sc.nextDouble();
     sc.nextLine();

     if (currentUser.transfer(recipient, amt)) {
         System.out.println("Transfer successful to " + recipient.getUserId());
     } else {
         System.out.println("Transfer failed. Check balance or amount.");
     }
 }
}

//---------------- CLASS 2: User ----------------
class User {
 private String userId;
 private String pin;
 private double balance;
 private TransactionHistory history;

 public User(String userId, String pin, double balance) {
     this.userId = userId;
     this.pin = pin;
     this.balance = balance;
     this.history = new TransactionHistory();
 }

 public String getUserId() { return userId; }
 public boolean validatePin(String enteredPin) { return pin.equals(enteredPin); }
 public double getBalance() { return balance; }
 public TransactionHistory getHistory() { return history; }

 public boolean withdraw(double amount) {
     if (amount > 0 && balance >= amount) {
         balance -= amount;
         history.addTransaction(new Transaction("Withdraw", amount, balance));
         return true;
     }
     return false;
 }

 public void deposit(double amount) {
     if (amount > 0) {
         balance += amount;
         history.addTransaction(new Transaction("Deposit", amount, balance));
     }
 }

 public boolean transfer(User recipient, double amount) {
     if (amount > 0 && balance >= amount) {
         balance -= amount;
         recipient.balance += amount;

         history.addTransaction(new Transaction("Transfer to " + recipient.getUserId(), amount, balance));
         recipient.history.addTransaction(new Transaction("Transfer from " + this.userId, amount, recipient.balance));
         return true;
     }
     return false;
 }
}

//---------------- CLASS 3: Bank ----------------
class Bank {
 private Map<String, User> users = new HashMap<>();

 public void addUser(User user) {
     users.put(user.getUserId(), user);
 }

 public User authenticate(String userId, String pin) {
     User user = users.get(userId);
     if (user != null && user.validatePin(pin)) {
         return user;
     }
     return null;
 }

 public User findUser(String userId) {
     return users.get(userId);
 }
}

//---------------- CLASS 4: Transaction ----------------
class Transaction {
 private String type;
 private double amount;
 private double balanceAfter;
 private Date date;

 public Transaction(String type, double amount, double balanceAfter) {
     this.type = type;
     this.amount = amount;
     this.balanceAfter = balanceAfter;
     this.date = new Date();
 }

 @Override
 public String toString() {
     return date + " | " + type + " | Amount: " + amount + " | Balance: " + balanceAfter;
 }
}

//---------------- CLASS 5: TransactionHistory ----------------
class TransactionHistory {
 private List<Transaction> transactions = new ArrayList<>();

 public void addTransaction(Transaction t) {
     transactions.add(t);
 }

 public void printHistory() {
     if (transactions.isEmpty()) {
         System.out.println("No transactions yet.");
         return;
     }
     System.out.println("===== Transaction History =====");
     for (Transaction t : transactions) {
         System.out.println(t);
     }
 }
}
