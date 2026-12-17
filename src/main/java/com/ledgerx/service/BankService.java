package com.ledgerx.service;
import com.ledgerx.config.Database;
import com.ledgerx.dao.*;
import com.ledgerx.model.*;
import com.ledgerx.util.Money;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
public final class BankService {
    private final Database db; private final AccountDao accounts=new AccountDao(); private final TransactionDao ledger=new TransactionDao();
    public BankService(Database db){this.db=db;}
    private Account own(Connection c,Customer customer)throws SQLException{
        return accounts.byCustomer(c,customer.id()).orElseThrow(()->new IllegalArgumentException("Account not found."));
    }
    public Account account(Customer customer)throws SQLException{try(Connection c=db.open()){return own(c,customer);}}
    public String deposit(Customer customer,BigDecimal input)throws SQLException{return change(customer,input,true);}
    public String withdraw(Customer customer,BigDecimal input)throws SQLException{return change(customer,input,false);}
    private String change(Customer customer,BigDecimal input,boolean deposit)throws SQLException{
        BigDecimal amount=Money.positive(input);String ref=UUID.randomUUID().toString();
        return db.transaction(c->{
            Account a=accounts.lock(c,own(c,customer).id());
            BigDecimal next=deposit?Money.credit(a.balance(),amount):Money.debit(a.balance(),amount);
            accounts.setBalance(c,a.id(),next);
            ledger.insert(c,ref,deposit?TransactionType.DEPOSIT:TransactionType.WITHDRAWAL,deposit?null:a.id(),deposit?a.id():null,amount);
            return ref;
        });
    }
    public String transfer(Customer customer,String recipient,BigDecimal input)throws SQLException{
        BigDecimal amount=Money.positive(input);String ref=UUID.randomUUID().toString();
        String number=recipient.strip().toUpperCase(Locale.ROOT);
        if(!number.matches("LX[0-9]{14}"))throw new IllegalArgumentException("Invalid recipient account number.");
        return db.transaction(c->{
            long sender=own(c,customer).id();
            long receiver=accounts.byNumber(c,number).orElseThrow(()->new IllegalArgumentException("Recipient not found.")).id();
            if(sender==receiver)throw new IllegalArgumentException("Cannot transfer to your own account.");
            // Acquire both row locks in ascending ID order, even for opposite transfers.
            Account first=accounts.lock(c,Math.min(sender,receiver));
            Account second=accounts.lock(c,Math.max(sender,receiver));
            Account from=first.id()==sender?first:second, to=first.id()==receiver?first:second;
            BigDecimal remaining=Money.debit(from.balance(),amount), increased=Money.credit(to.balance(),amount);
            accounts.setBalance(c,from.id(),remaining);accounts.setBalance(c,to.id(),increased);
            ledger.insert(c,ref,TransactionType.TRANSFER,from.id(),to.id(),amount);
            return ref;
        });
    }
    public List<Transaction> history(Customer customer,int limit)throws SQLException{
        if(limit<1||limit>10_000)throw new IllegalArgumentException("History limit must be 1-10000.");
        try(Connection c=db.open()){return ledger.history(c,own(c,customer).id(),limit);}
    }
}
