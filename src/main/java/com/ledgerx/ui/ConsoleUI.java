package com.ledgerx.ui;
import com.ledgerx.model.*;
import com.ledgerx.service.*;
import com.ledgerx.util.*;
import java.io.*;
import java.nio.file.*;
import java.sql.SQLException;
import java.util.*;
public final class ConsoleUI {
    private final AuthService auth; private final BankService bank;
    private final Console console=System.console(); private final Scanner scanner=console==null?new Scanner(System.in):null;
    public ConsoleUI(AuthService auth,BankService bank){this.auth=auth;this.bank=bank;}
    private String ask(String prompt){if(console!=null){String v=console.readLine("%s",prompt);if(v==null)throw new NoSuchElementException();return v.strip();}System.out.print(prompt);if(!scanner.hasNextLine())throw new NoSuchElementException();return scanner.nextLine().strip();}
    private char[] password(String prompt){if(console!=null){char[] v=console.readPassword("%s",prompt);if(v==null)throw new NoSuchElementException();return v;}System.out.println("[Warning: this terminal echoes password input. Use CMD or PowerShell for hidden input.]");System.out.print(prompt);if(!scanner.hasNextLine())throw new NoSuchElementException();return scanner.nextLine().toCharArray();}
    public void run(){
        System.out.println("\n==============================================\n  LEDGERX | JAVA BANKING SIMULATOR\n  Local demo only - no real money\n==============================================");
        try{while(true){
            System.out.println("\n1. Register   2. Login   0. Exit");
            try{switch(ask("Choose: ")){
                case "1" -> {String n=ask("Full name: "),e=ask("Email: ");char[] p=password("Password (8+ characters): ");try{Customer c=auth.register(n,e,p);System.out.println("Account created: "+bank.account(c).number());}finally{Arrays.fill(p,'\0');}}
                case "2" -> {String e=ask("Email: ");char[] p=password("Password: ");Optional<Customer> c;try{c=auth.login(e,p);}finally{Arrays.fill(p,'\0');}if(c.isPresent())dashboard(c.get());else System.out.println("Invalid email or password.");}
                case "0" -> {System.out.println("Goodbye.");return;}
                default -> System.out.println("Choose 1, 2 or 0.");
            }}catch(IllegalArgumentException e){System.out.println("Error: "+e.getMessage());}catch(SQLException e){sqlError(e);}
        }}catch(NoSuchElementException e){System.out.println("\nSession ended.");}
    }
    private void dashboard(Customer c){
        while(true){try{
            Account a=bank.account(c);
            System.out.printf("%n----------------------------------------------%n  %s | %s%n  Available: INR %s%n----------------------------------------------%n",c.name(),a.number(),a.balance().toPlainString());
            System.out.println("1. Deposit   2. Withdraw   3. Transfer\n4. Balance   5. History    6. Export CSV\n0. Logout");
            switch(ask("Choose: ")){
                case "1" -> receipt(bank.deposit(c,Money.parse(ask("Deposit amount (INR): "))));
                case "2" -> receipt(bank.withdraw(c,Money.parse(ask("Withdrawal amount (INR): "))));
                case "3" -> {String to=ask("Recipient account number: ");var amount=Money.parse(ask("Transfer amount (INR): "));if(ask("Send INR "+amount+" to "+to+"? (y/n): ").equalsIgnoreCase("y"))receipt(bank.transfer(c,to,amount));else System.out.println("Cancelled.");}
                case "4" -> System.out.println("Current balance: INR "+a.balance().toPlainString());
                case "5" -> {var rows=bank.history(c,20);if(rows.isEmpty())System.out.println("No transactions yet.");for(Transaction t:rows){boolean incoming=a.number().equals(t.to());System.out.printf("%s | %-10s | %s%s INR | %s%n",t.time(),t.type(),incoming?"+":"-",t.amount(),t.reference());}}
                case "6" -> {Path p=Path.of("exports", "statement-"+a.number()+"-"+UUID.randomUUID()+".csv");System.out.println("Latest 10,000 transactions exported to: "+StatementExporter.export(bank.history(c,10000),p));}
                case "0" -> {return;}
                default -> System.out.println("Invalid option.");
            }
        }catch(IllegalArgumentException|IOException e){System.out.println("Error: "+e.getMessage());}catch(SQLException e){sqlError(e);return;}}
    }
    private static void receipt(String reference){System.out.println("Transaction committed. Reference: "+reference);}
    private static void sqlError(SQLException e){System.out.println("Database operation failed (SQLState "+e.getSQLState()+"). Check balance/history before retrying; a lost connection during commit can leave the outcome uncertain.");}
}
