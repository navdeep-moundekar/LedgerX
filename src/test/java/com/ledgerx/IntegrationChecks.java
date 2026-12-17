package com.ledgerx;
import com.ledgerx.config.Database;
import com.ledgerx.service.*;
import com.ledgerx.model.Customer;
import com.ledgerx.util.Money;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
import java.util.concurrent.*;
public class IntegrationChecks {
    static void check(boolean b,String label){if(!b)throw new AssertionError(label);System.out.println("PASS: "+label);}
    static void balance(BankService b,Customer c,String expected)throws SQLException{check(b.account(c).balance().compareTo(new BigDecimal(expected))==0,"balance "+expected);}
    public static void main(String[] args)throws Exception{
        Database db=Database.load();AuthService auth=new AuthService(db);BankService bank=new BankService(db);
        String tag=UUID.randomUUID().toString();String email="a-"+tag+"@example.test";char[] pw="test-password".toCharArray();
        // Only use a disposable local database; these demo users and records remain there.
        Customer a=auth.register("Test A",email,pw),b=auth.register("Test B","b-"+tag+"@example.test",pw);
        check(auth.login(email,pw).isPresent(),"login");check(auth.login(email,"bad".toCharArray()).isEmpty(),"bad login");
        bank.deposit(a,Money.parse("1000"));bank.deposit(b,Money.parse("100"));bank.withdraw(a,Money.parse("100"));
        String to=bank.account(b).number();bank.transfer(a,to,Money.parse("300"));balance(bank,a,"600");balance(bank,b,"400");
        int history=bank.history(a,100).size();
        try{bank.transfer(a,to,Money.parse("601"));throw new AssertionError("insufficient funds");}catch(IllegalArgumentException e){check(true,"overdraft rejected");}
        balance(bank,a,"600");balance(bank,b,"400");check(bank.history(a,100).size()==history,"failed transfer has no ledger entry");
        // Force a SQL error after a successful update, verify the first update was rolled back.
        try{db.transaction(c->{try(PreparedStatement p=c.prepareStatement("UPDATE accounts SET balance=balance-1 WHERE customer_id=?")){p.setLong(1,a.id());p.executeUpdate();}throw new SQLException("intentional rollback test");});throw new AssertionError("expected SQL failure");}catch(SQLException e){check(e.getMessage().equals("intentional rollback test"),"forced SQL failure");}
        balance(bank,a,"600");
        String from=bank.account(a).number();ExecutorService pool=Executors.newFixedThreadPool(2);
        try{var x=pool.submit(()->bank.transfer(a,to,Money.parse("50")));var y=pool.submit(()->bank.transfer(b,from,Money.parse("50")));x.get(20,TimeUnit.SECONDS);y.get(20,TimeUnit.SECONDS);}finally{pool.shutdownNow();}
        balance(bank,a,"600");balance(bank,b,"400");check(bank.history(a,100).size()==history+2,"both concurrent transfers recorded");
        Arrays.fill(pw,'\0');System.out.println("Integration checks passed. Demo records remain in your test database.");
    }
}
