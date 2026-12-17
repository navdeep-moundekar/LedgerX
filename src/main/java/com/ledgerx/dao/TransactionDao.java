package com.ledgerx.dao;
import com.ledgerx.model.*;
import java.math.BigDecimal;
import java.sql.*;
import java.util.*;
public final class TransactionDao {
    public void insert(Connection c,String ref,TransactionType type,Long from,Long to,BigDecimal amount)throws SQLException{
        try(PreparedStatement p=c.prepareStatement("INSERT INTO transactions(reference_id,type,from_account_id,to_account_id,amount) VALUES(?,?,?,?,?)")){
            p.setString(1,ref);p.setString(2,type.name());
            if(from==null)p.setNull(3,Types.BIGINT);else p.setLong(3,from);
            if(to==null)p.setNull(4,Types.BIGINT);else p.setLong(4,to);
            p.setBigDecimal(5,amount);p.executeUpdate();
        }
    }
    public List<Transaction> history(Connection c,long id,int limit)throws SQLException{
        String sql="SELECT t.reference_id,t.type,a.account_number,b.account_number,t.amount,t.created_at FROM transactions t LEFT JOIN accounts a ON a.id=t.from_account_id LEFT JOIN accounts b ON b.id=t.to_account_id WHERE t.from_account_id=? OR t.to_account_id=? ORDER BY t.id DESC LIMIT ?";
        try(PreparedStatement p=c.prepareStatement(sql)){p.setLong(1,id);p.setLong(2,id);p.setInt(3,limit);try(ResultSet r=p.executeQuery()){
            List<Transaction> result=new ArrayList<>();while(r.next())result.add(new Transaction(r.getString(1),TransactionType.valueOf(r.getString(2)),r.getString(3),r.getString(4),r.getBigDecimal(5),r.getTimestamp(6).toLocalDateTime()));return result;
        }}
    }
}
