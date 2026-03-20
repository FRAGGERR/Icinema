package com.icinema.dto;

import java.math.BigDecimal;

public class BookingPricingDTO {
    
    private BigDecimal totalSeatPrice;
    private BigDecimal convenienceFee;
    private BigDecimal gstAmount;
    private BigDecimal totalPaymentAmount;

    public BookingPricingDTO(BigDecimal totalSeatPrice, BigDecimal convenienceFee, BigDecimal gstAmount, BigDecimal totalPaymentAmount) {
        this.totalSeatPrice = totalSeatPrice;
        this.convenienceFee = convenienceFee;
        this.gstAmount = gstAmount;
        this.totalPaymentAmount = totalPaymentAmount;
    }

    public BigDecimal getTotalSeatPrice() {
        return totalSeatPrice;
    }

    public void setTotalSeatPrice(BigDecimal totalSeatPrice) {
        this.totalSeatPrice = totalSeatPrice;
    }

    public BigDecimal getConvenienceFee() {
        return convenienceFee;
    }

    public void setConvenienceFee(BigDecimal convenienceFee) {
        this.convenienceFee = convenienceFee;
    }

    public BigDecimal getGstAmount() {
        return gstAmount;
    }

    public void setGstAmount(BigDecimal gstAmount) {
        this.gstAmount = gstAmount;
    }

    public BigDecimal getTotalPaymentAmount() {
        return totalPaymentAmount;
    }

    public void setTotalPaymentAmount(BigDecimal totalPaymentAmount) {
        this.totalPaymentAmount = totalPaymentAmount;
    }
}
