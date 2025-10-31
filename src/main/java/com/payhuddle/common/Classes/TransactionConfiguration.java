/*
 *  Copyright (C) 2024 by PayHuddle Solutions Pvt Ltd.
 *  Author : Rekha Nagarajan
 */
package com.payhuddle.common.Classes;



/**
 * The TransactionConfiguration class holds the configuration details related to a transaction.
 * It includes account details, amounts, transaction date, currency, and transaction type.
 */

public class TransactionConfiguration {
    // Type of account involved in the transaction
    private byte[] accountType;
    // Amount authorized for the transaction
    private byte[] amountAuthorized ;
    // Amount for other transaction purposes
    private byte[] amountOther;
    // Date of the transaction
    private byte[] transactionDate;
    // Currency code of the transaction
    private byte[] transactionCurrencyCode;
    // Currency exponent used for transaction
    private byte[] transactionCurrencyExponent ;
    // Time of the transaction
    private byte[] transactionTime ;
    // Type of transaction
    private byte[] transactionType ;

    // Standard Java getter and setter methods (replacing Lombok @Data)

    public byte[] getAccountType() { return accountType; }
    public void setAccountType(byte[] accountType) { this.accountType = accountType; }

    public byte[] getAmountAuthorized() { return amountAuthorized; }
    public void setAmountAuthorized(byte[] amountAuthorized) { this.amountAuthorized = amountAuthorized; }

    public byte[] getAmountOther() { return amountOther; }
    public void setAmountOther(byte[] amountOther) { this.amountOther = amountOther; }

    public byte[] getTransactionDate() { return transactionDate; }
    public void setTransactionDate(byte[] transactionDate) { this.transactionDate = transactionDate; }

    public byte[] getTransactionCurrencyCode() { return transactionCurrencyCode; }
    public void setTransactionCurrencyCode(byte[] transactionCurrencyCode) { this.transactionCurrencyCode = transactionCurrencyCode; }

    public byte[] getTransactionCurrencyExponent() { return transactionCurrencyExponent; }
    public void setTransactionCurrencyExponent(byte[] transactionCurrencyExponent) { this.transactionCurrencyExponent = transactionCurrencyExponent; }

    public byte[] getTransactionTime() { return transactionTime; }
    public void setTransactionTime(byte[] transactionTime) { this.transactionTime = transactionTime; }

    public byte[] getTransactionType() { return transactionType; }
    public void setTransactionType(byte[] transactionType) { this.transactionType = transactionType; }
}