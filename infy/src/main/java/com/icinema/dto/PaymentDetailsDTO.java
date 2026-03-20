package com.icinema.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

public class PaymentDetailsDTO {
    
    @NotBlank(message = "Card type is required")
    private String cardType; // "CREDIT" or "DEBIT"
    @NotBlank(message = "Card number is required")
    @Pattern(regexp = "^\\d{16}$", message = "Card number must be exactly 16 digits long.")
    private String cardNumber;
    @NotBlank(message = "Expiry date is required")
    @Pattern(regexp = "^(0[1-9]|1[0-2])/\\d{2}$", message = "Invalid expiry date format. Use MM/YY.")
    private String expiryDate;
    @NotBlank(message = "CVV is required")
    @Pattern(regexp = "^\\d{3}$", message = "CVV code must be a 3-digit number.")
    private String cvv;

    public PaymentDetailsDTO() {}

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(String expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getCvv() {
        return cvv;
    }

    public void setCvv(String cvv) {
        this.cvv = cvv;
    }
}
