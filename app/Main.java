package app;

import service.BankService;
import service.impl.BankServiceImpl;

import java.sql.ResultSet;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        BankService bankService = new BankServiceImpl();
        boolean running = true;
        System.out.println("Welcome to Console Bank");
        while (running) {
            System.out.println("""
                    1) Open Account
                    2) Deposit
                    3) Withdraw
                    4) Transfer
                    5) Account Statement
                    6) List Accounts
                    7) Search Accounts by Customer Name
                    0) Exit
                    """);
            System.out.print("CHOOSE: ");
            String choice = scanner.nextLine().trim();
//            System.out.println("CHOICE: " + choice);

            switch (choice) {
                case "1" -> openAccount(scanner, bankService);
                case "2" -> deposit(scanner, bankService);
                case "3" -> withdraw(scanner, bankService);
                case "4" -> transfer(scanner, bankService);
                case "5" -> statement(scanner, bankService);
                case "6" -> listAccounts(scanner, bankService);
                case "7" -> searchAccount(scanner);
                case "0" -> running = false;
            }

        }
    }
    private static void openAccount(Scanner scanner, BankService bankService ){
        System.out.println("Customer name: ");
        String name = scanner.nextLine().trim();
        System.out.println("Customer email: ");
        String email = scanner.nextLine().trim();
        System.out.println("Account Type (SAVING/CURRENT): ");
        String type = scanner.nextLine().trim();

//        String accountNumber =  bankService.openAccount(name, email, type, balance);
        System.out.println("Initial deposit (optional, blank for 0: ");
        String depositInput = scanner.nextLine().trim();
        Double balance = depositInput.isEmpty() ? 0.0 : Double.valueOf(depositInput);

        String accountNumber = bankService.openAccount(name, email, type, balance);
        if(balance> 0){
            bankService.deposit(accountNumber, balance, "INITIAL DEPOSITE");
        }
        System.out.println("Account opened : " + accountNumber);
    }
    private static void deposit(Scanner scanner, BankService bankService){
        System.out.println("Account number : ");
        String accountNumber = scanner.nextLine().trim();

        System.out.println("Amount: ");
        Double amount = Double.valueOf(scanner.nextLine().trim());

//       Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.deposit(accountNumber, amount, "Deposit");
        System.out.println("Deposited: " + amount);

//        String deposited = scanner.nextLine().trim();
    }
    private static void withdraw(Scanner scanner, BankService bankService){
        System.out.println("Account number: ");
        String accountNumber = scanner.nextLine().trim();
        System.out.println("Amount: ");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.withdraw(accountNumber, amount, "Withdrawal");
        System.out.println("Withdrawal");

    }
    private static void transfer(Scanner scanner, BankService bankService){
        System.out.println("From Account : ");
        String from = scanner.nextLine().trim();
        System.out.println("To Account : ");
        String to = scanner.nextLine().trim();
        System.out.println("Amount :");
        Double amount = Double.valueOf(scanner.nextLine().trim());
        bankService.transfer(from, to, amount, "Transfer");

    }
    private static void statement(Scanner scanner, BankService bankService){
        System.out.println("Account number : ");
        String account = scanner.nextLine().trim();
         bankService.getStatement(account).forEach( t -> {
             System.out.println(t.getTimestamp() + " | " + t.getType() + " | " + t.getAmount() + " | " + t.getNote());
         });

    }
    private static void listAccounts(Scanner scanner, BankService bankService){
        bankService.listAccounts().forEach(a -> {
            System.out.println(a.getAccountNumber() + " | " + a.getAccountType() + " | " + a.getBalance());
        });
    }
    private static void searchAccount(Scanner scanner){

    }
}
