package com.icinema.dto;

import java.math.BigDecimal;

public class BookingConfirmationDTO {
    
    private Integer bookingId;
    private String transactionRef;
    private String message;
    private BigDecimal finalAmountPaid;
    private BigDecimal discountApplied;

    public BookingConfirmationDTO(Integer bookingId, String transactionRef, String message, BigDecimal finalAmountPaid, BigDecimal discountApplied) {
        this.bookingId = bookingId;
        this.transactionRef = transactionRef;
        this.message = message;
        this.finalAmountPaid = finalAmountPaid;
        this.discountApplied = discountApplied;
    }

    public Integer getBookingId() {
        return bookingId;
    }

    public void setBookingId(Integer bookingId) {
        this.bookingId = bookingId;
    }

    public String getTransactionRef() {
        return transactionRef;
    }

    public void setTransactionRef(String transactionRef) {
        this.transactionRef = transactionRef;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public BigDecimal getFinalAmountPaid() {
        return finalAmountPaid;
    }

    public void setFinalAmountPaid(BigDecimal finalAmountPaid) {
        this.finalAmountPaid = finalAmountPaid;
    }

    public BigDecimal getDiscountApplied() {
        return discountApplied;
    }

    public void setDiscountApplied(BigDecimal discountApplied) {
        this.discountApplied = discountApplied;
    }
}
