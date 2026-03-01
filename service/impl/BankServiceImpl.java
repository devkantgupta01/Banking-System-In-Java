package service.impl;

import domain.Account;
import domain.Transaction;
import domain.Type;
import repository.AccountRepository;
import repository.TransactionRepository;
import service.BankService;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class BankServiceImpl implements BankService {

    private final AccountRepository accountRepository = new AccountRepository();
    private final TransactionRepository transactionRepository = new TransactionRepository() ;

    @Override
    public String openAccount(String name, String email, String accountType, Double balance) {
        String customerId = UUID.randomUUID().toString();

        // CHANGE LATER --> 10 + 1 = AC11
       // String accountNumber = UUID.randomUUID().toString();

        String accountNumber = getAccountNumber();
        Account account = new Account(accountNumber, accountType, (double)0,customerId);
        accountRepository.save(account);

        return accountNumber;
    }

    @Override
    public List<Account> listAccounts() {
          return accountRepository.findAll().stream()
                  .sorted(Comparator.comparing(Account::getAccountNumber))
                  .collect(Collectors.toList());
    }

    @Override
    public void deposit(String accountNumber, Double amount, String note) {
         Account account = accountRepository.findByNumber(accountNumber)
                 .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));

         account.setBalance(account.getBalance() + amount);

        Transaction transaction = new Transaction(


                UUID.randomUUID().toString(),   // id
                Type.DEPOSIT,                  // type
                account.getAccountNumber(),    // accountNumber
                amount,                        // amount
                LocalDateTime.now(),           // timestamp
                note                           // note
        );



        transactionRepository.add(transaction);
    }

    @Override
    public void withdraw(String accountNumber, Double amount, String note) {
        Account account = accountRepository.findByNumber(accountNumber)
                .orElseThrow(() -> new RuntimeException("Account not found: " + accountNumber));
        if (account.getBalance().compareTo(amount) < 0)
            throw new RuntimeException("Insufficient Balance");

        account.setBalance(account.getBalance() - amount);

        Transaction transaction = new Transaction(


                UUID.randomUUID().toString(),   // id
                Type.DEPOSIT,                  // type
                account.getAccountNumber(),    // accountNumber
                amount,                        // amount
                LocalDateTime.now(),           // timestamp
                note                          // note
        );
                transactionRepository.add(transaction);

    }

    @Override
    public void transfer(String from, String to, Double amount, String note) {
        if (from.equals(to))
            throw new RuntimeException("Cannot transfer to your own account");

        Account fromAccount = accountRepository.findByNumber(from)
                .orElseThrow(() -> new RuntimeException("Account not found: " + from));

        Account toAccount = accountRepository.findByNumber(to)
                .orElseThrow(() -> new RuntimeException("Account not found: " + to));

        if (fromAccount.getBalance().compareTo(amount) < 0)
            throw new RuntimeException("Insufficient Balance");

        fromAccount.setBalance(fromAccount.getBalance() - amount);
        toAccount.setBalance(toAccount.getBalance() + amount);

        Transaction fromTransaction = new Transaction(
                UUID.randomUUID().toString(),
                Type.TRANSFER_OUT,
                fromAccount.getAccountNumber(),
                amount,
                LocalDateTime.now(),
                note
        );

        Transaction toTransaction = new Transaction(
                UUID.randomUUID().toString(),
                Type.TRANSFER_IN,
                toAccount.getAccountNumber(),
                amount,
                LocalDateTime.now(),
                note
        );

        transactionRepository.add(fromTransaction);
        transactionRepository.add(toTransaction);
    }

    @Override
    public List<Transaction> getStatement(String account) {
        return transactionRepository.findByAccount(account).stream()
                .sorted(Comparator.comparing(Transaction::getTimestamp))
                .collect(Collectors.toList());
    }

    private String getAccountNumber() {
        int size = accountRepository.findAll().size() + 1;
        return String.format("AC%06d", size);
    }
}
