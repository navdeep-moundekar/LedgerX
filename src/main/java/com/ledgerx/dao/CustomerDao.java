package com.ledgerx.dao;
import com.ledgerx.model.Customer;
import java.sql.*;
import java.util.Optional;
public final class CustomerDao {
    public record Credential(Customer customer,String hash){}
    public long insert(Connection c,String name,String email,String hash)throws SQLException{
        try(PreparedStatement p=c.prepareStatement("INSERT INTO customers(name,email,password_hash) VALUES(?,?,?)",Statement.RETURN_GENERATED_KEYS)){
            p.setString(1,name);p.setString(2,email);p.setString(3,hash);p.executeUpdate();
            try(ResultSet r=p.getGeneratedKeys()){if(r.next())return r.getLong(1);throw new SQLException("Missing customer ID");}
        }
    }
    public Optional<Credential> findByEmail(Connection c,String email)throws SQLException{
        try(PreparedStatement p=c.prepareStatement("SELECT id,name,email,password_hash FROM customers WHERE email=?")){
            p.setString(1,email);try(ResultSet r=p.executeQuery()){
                if(!r.next())return Optional.empty();return Optional.of(new Credential(new Customer(r.getLong(1),r.getString(2),r.getString(3)),r.getString(4)));
            }
        }
    }
}
