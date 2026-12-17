package com.ledgerx.service;
import com.ledgerx.config.Database;
import com.ledgerx.dao.*;
import com.ledgerx.model.*;
import com.ledgerx.security.Passwords;
import java.security.SecureRandom;
import java.sql.*;
import java.util.*;
public final class AuthService {
    private final Database db; private final CustomerDao customers=new CustomerDao(); private final AccountDao accounts=new AccountDao();
    private static final SecureRandom RANDOM=new SecureRandom();
    public AuthService(Database db){this.db=db;}
    public Customer register(String name,String email,char[] password)throws SQLException{
        String n=name.strip(), e=normalize(email);
        if(n.isEmpty()||n.length()>100)throw new IllegalArgumentException("Name must contain 1-100 characters.");
        if(!e.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")||e.length()>254)throw new IllegalArgumentException("Enter a valid email address.");
        if(password.length<8||password.length>128)throw new IllegalArgumentException("Password must contain 8-128 characters.");
        String hash=Passwords.hash(password);
        try{return db.transaction(c->{long id=customers.insert(c,n,e,hash);accounts.insert(c,id,number());return new Customer(id,n,e);});}
        catch(SQLIntegrityConstraintViolationException ex){throw new IllegalArgumentException("Email already registered or account number collision; check details and try again.",ex);}
    }
    public Optional<Customer> login(String email,char[] password)throws SQLException{
        if(password.length>128)return Optional.empty();
        try(Connection c=db.open()){
            var found=customers.findByEmail(c,normalize(email));
            return found.filter(x->Passwords.matches(password,x.hash())).map(CustomerDao.Credential::customer);
        }
    }
    private static String normalize(String e){return e.strip().toLowerCase(Locale.ROOT);}
    private static String number(){StringBuilder s=new StringBuilder("LX");for(int i=0;i<14;i++)s.append(RANDOM.nextInt(10));return s.toString();}
}
