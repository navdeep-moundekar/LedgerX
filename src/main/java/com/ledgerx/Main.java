package com.ledgerx;
import com.ledgerx.config.Database;
import com.ledgerx.service.*;
import com.ledgerx.ui.ConsoleUI;
public final class Main {
    public static void main(String[] args){
        try{
            Database db=Database.load();
            try(var c=db.open();var s=c.createStatement();var r=s.executeQuery("SELECT 1 FROM accounts LIMIT 1")){ /* Verify schema access. */ }
            new ConsoleUI(new AuthService(db),new BankService(db)).run();
        }catch(Exception e){System.err.println("Startup failed: "+e.getMessage());System.err.println("Check MySQL, JDBC driver, database/schema.sql and db.properties. See README.md.");System.exit(1);}
    }
}
