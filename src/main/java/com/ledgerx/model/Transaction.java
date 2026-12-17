package com.ledgerx.model;
import java.math.BigDecimal;
import java.time.LocalDateTime;
public record Transaction(String reference, TransactionType type, String from, String to, BigDecimal amount, LocalDateTime time) {}
