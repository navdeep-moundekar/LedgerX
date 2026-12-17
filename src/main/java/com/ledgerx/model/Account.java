package com.ledgerx.model;
import java.math.BigDecimal;
public record Account(long id, String number, long customerId, BigDecimal balance) {}
