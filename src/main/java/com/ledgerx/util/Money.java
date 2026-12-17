package com.ledgerx.util;
import java.math.*;
public final class Money {
    public static final BigDecimal MAX_BALANCE=new BigDecimal("99999999999999999.99");
    private Money(){}
    public static BigDecimal positive(BigDecimal value){
        if(value==null || value.signum()<=0 || value.scale()>2 || value.compareTo(MAX_BALANCE)>0)
            throw new IllegalArgumentException("Enter a positive amount with at most two decimal places within the supported range.");
        return value.setScale(2,RoundingMode.UNNECESSARY);
    }
    public static BigDecimal parse(String text){
        if(!text.matches("[0-9]{1,17}(\\.[0-9]{1,2})?"))throw new IllegalArgumentException("Enter an amount such as 500 or 500.25.");
        return positive(new BigDecimal(text));
    }
    public static BigDecimal credit(BigDecimal balance,BigDecimal amount){
        BigDecimal result=balance.add(amount);
        if(result.compareTo(MAX_BALANCE)>0) throw new IllegalArgumentException("Account balance limit exceeded.");
        return result;
    }
    public static BigDecimal debit(BigDecimal balance,BigDecimal amount){
        if(balance.compareTo(amount)<0)throw new IllegalArgumentException("Insufficient balance.");
        return balance.subtract(amount);
    }
}
