import java.io.*;
import java.util.Scanner;

/* ================= INTERFACE ================= */
interface InterestCalculator {
    double calculateInterest();
}

/* ================= CUSTOM EXCEPTION ================= */
class InsufficientBalanceException extends Exception {
    public InsufficientBalanceException(String message) {
        super(message);
    }
}

/* ================= ABSTRACT CLASS ================= */
abstract class BankAccount implements InterestCalculator, Serializable {

    private int accountNumber;
    private String accountHolderName;
    protected double balance;

    public BankAccount(int accountNumber, String accountHolderName, double balance) {
        this.accountNumber = accountNumber;
        this.accountHolderName = accountHolderName;
        this.balance = balance;
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        if (amount > 0) {
            balance += amount;
            System.out.println("Deposit successful.");
        } else {
            System.out.println("Invalid deposit amount.");
        }
    }

    public void withdraw(double amount) throws InsufficientBalanceException {
        if (amount <= balance) {
            balance -= amount;
            System.out.println("Withdrawal successful.");
        } else {
            throw new InsufficientBalanceException("Insufficient balance!");
        }
    }

    public void displayDetails() {
        System.out.println("\n--- Account Details ---");
        System.out.println("Account Number : " + accountNumber);
        System.out.println("Account Holder : " + accountHolderName);
        System.out.println("Balance        : " + balance);
    }
}

/* ================= SAVINGS ACCOUNT ================= */
class SavingsAccount extends BankAccount {

    private static final double INTEREST_RATE = 0.04;

    public SavingsAccount(int accNo, String name, double balance) {
        super(accNo, name, balance);
    }

    @Override
    public double calculateInterest() {
        return balance * INTEREST_RATE;
    }
}

/* ================= CURRENT ACCOUNT ================= */
class CurrentAccount extends BankAccount {

    private double overdraftLimit = 5000;

    public CurrentAccount(int accNo, String name, double balance) {
        super(accNo, name, balance);
    }

    @Override
    public void withdraw(double amount) throws InsufficientBalanceException {
        if (amount <= balance + overdraftLimit) {
            balance -= amount;
            System.out.println("Withdrawal successful (Overdraft allowed).");
        } else {
            throw new InsufficientBalanceException("Overdraft limit exceeded!");
        }
    }

    @Override
    public double calculateInterest() {
        return 0; // No interest
    }
}

/* ================= FIXED DEPOSIT ACCOUNT ================= */
class FixedDepositAccount extends BankAccount {

    private int tenure; // years

    public FixedDepositAccount(int accNo, String name, double balance, int tenure) {
        super(accNo, name, balance);
        this.tenure = tenure;
    }

    @Override
    public double calculateInterest() {
        return balance * 0.06 * tenure;
    }
}

/* ================= FILE HANDLING ================= */
class FileManager {

    private static final String FILE_NAME = "account.dat";

    public static void saveAccount(BankAccount account) {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(account);
            System.out.println("Account saved to file.");
        } catch (IOException e) {
            System.out.println("File saving error.");
        }
    }

    public static BankAccount loadAccount() {
        try (ObjectInputStream ois =
                     new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            return (BankAccount) ois.readObject();
        } catch (Exception e) {
            return null;
        }
    }
}

/* ================= MAIN CLASS ================= */
public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        BankAccount account;

        System.out.println("=== Bank Account Management System ===");
        System.out.println("1. Savings Account");
        System.out.println("2. Current Account");
        System.out.println("3. Fixed Deposit Account");
        System.out.print("Choose account type: ");
        int choice = sc.nextInt();

        System.out.print("Enter Account Number: ");
        int accNo = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Account Holder Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Initial Balance: ");
        double balance = sc.nextDouble();

        switch (choice) {
            case 1:
                account = new SavingsAccount(accNo, name, balance);
                break;
            case 2:
                account = new CurrentAccount(accNo, name, balance);
                break;
            case 3:
                System.out.print("Enter tenure (years): ");
                int tenure = sc.nextInt();
                account = new FixedDepositAccount(accNo, name, balance, tenure);
                break;
            default:
                System.out.println("Invalid choice!");
                return;
        }

        try {
            System.out.print("Enter deposit amount: ");
            account.deposit(sc.nextDouble());

            System.out.print("Enter withdrawal amount: ");
            account.withdraw(sc.nextDouble());
        } catch (InsufficientBalanceException e) {
            System.out.println("Error: " + e.getMessage());
        }

        double interest = account.calculateInterest();
        System.out.println("Calculated Interest: " + interest);

        account.displayDetails();

        FileManager.saveAccount(account);
        sc.close();
    }
}

