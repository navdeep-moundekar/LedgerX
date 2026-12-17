package com.ledgerx.dao;
import com.ledgerx.model.Account;
import java.math.BigDecimal;
import java.sql.*;
import java.util.Optional;
public final class AccountDao {
    private static final String COLS="SELECT id,account_number,customer_id,balance FROM accounts WHERE ";
    public void insert(Connection c,long customer,String number)throws SQLException{
        try(PreparedStatement p=c.prepareStatement("INSERT INTO accounts(customer_id,account_number) VALUES(?,?)")){p.setLong(1,customer);p.setString(2,number);p.executeUpdate();}
    }
    public Optional<Account> byCustomer(Connection c,long id)throws SQLException{return find(c,COLS+"customer_id=?",id);}
    public Optional<Account> byNumber(Connection c,String number)throws SQLException{return find(c,COLS+"account_number=?",number);}
    public Account lock(Connection c,long id)throws SQLException{return find(c,COLS+"id=? FOR UPDATE",id).orElseThrow(()->new IllegalArgumentException("Account not found."));}
    private Optional<Account> find(Connection c,String sql,Object param)throws SQLException{
        try(PreparedStatement p=c.prepareStatement(sql)){p.setObject(1,param);try(ResultSet r=p.executeQuery()){
            return r.next()?Optional.of(new Account(r.getLong(1),r.getString(2),r.getLong(3),r.getBigDecimal(4))):Optional.empty();}}
    }
    public void setBalance(Connection c,long id,BigDecimal balance)throws SQLException{
        try(PreparedStatement p=c.prepareStatement("UPDATE accounts SET balance=? WHERE id=?")){p.setBigDecimal(1,balance);p.setLong(2,id);if(p.executeUpdate()!=1)throw new SQLException("Balance update failed");}
    }
}
