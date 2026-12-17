package com.ledgerx;
import com.ledgerx.security.Passwords;
import com.ledgerx.util.*;
import com.ledgerx.model.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
public class UnitChecks {
    private static int count;
    static void check(boolean ok,String name){if(!ok)throw new AssertionError(name);count++;System.out.println("PASS: "+name);}
    static void reject(Runnable r,String name){try{r.run();throw new AssertionError(name);}catch(IllegalArgumentException e){check(true,name);}}
    public static void main(String[] args)throws Exception{
        check(Money.parse("500").equals(new BigDecimal("500.00")),"integer amount");
        check(Money.parse("0.25").equals(new BigDecimal("0.25")),"paise amount");
        reject(()->Money.parse("0"),"zero rejected");reject(()->Money.parse("-5"),"negative rejected");
        reject(()->Money.parse("1.234"),"fractional paise rejected");reject(()->Money.parse("1e3"),"scientific notation rejected");
        check(Money.credit(Money.parse("0.10"),Money.parse("0.20")).equals(Money.parse("0.30")),"exact decimal addition");
        check(Money.debit(Money.parse("10"),Money.parse("10")).signum()==0,"withdraw full balance");
        reject(()->Money.debit(Money.parse("10"),Money.parse("11")),"insufficient funds");
        reject(()->Money.credit(Money.MAX_BALANCE,Money.parse("1")),"overflow rejected");
        char[] pw="demo-password".toCharArray();String a=Passwords.hash(pw),b=Passwords.hash(pw);
        check(!a.equals(b),"random salt");check(Passwords.matches(pw,a),"valid password");check(!Passwords.matches("incorrect".toCharArray(),a),"wrong password");check(!Passwords.matches(pw,"invalid"),"bad hash rejected");Arrays.fill(pw,'\0');
        Path dir=Files.createTempDirectory("ledgerx-test");Path f=dir.resolve("statement.csv");
        try{
            StatementExporter.export(List.of(new Transaction("ref",TransactionType.DEPOSIT,null,"LX12345678901234",Money.parse("50"),LocalDateTime.of(2026,1,1,0,0))),f);
            check(Files.readString(f).contains("ref,DEPOSIT,,LX12345678901234,50.00"),"CSV export");
            try{StatementExporter.export(List.of(),f);throw new AssertionError("overwrite");}catch(FileAlreadyExistsException e){check(true,"CSV overwrite blocked");}
        }finally{Files.deleteIfExists(f);Files.deleteIfExists(dir);}
        System.out.println(count+" unit checks passed.");
    }
}
