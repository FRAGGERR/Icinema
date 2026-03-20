package com.icinema.dto;

import java.util.List;
import javax.validation.constraints.NotNull;
import javax.validation.Valid;

public class BookingRequestDTO {

    @NotNull(message = "User ID is required")
    private Integer userId;

    @NotNull(message = "Show ID is required")
    private Integer showId;

    @NotNull(message = "Seat IDs are required")
    private List<Integer> seatIds;

    @NotNull(message = "Card Details are required")
    @Valid
    private PaymentDetailsDTO cardDetails;

    public BookingRequestDTO() {}

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public Integer getShowId() {
        return showId;
    }

    public void setShowId(Integer showId) {
        this.showId = showId;
    }

    public List<Integer> getSeatIds() {
        return seatIds;
    }

    public void setSeatIds(List<Integer> seatIds) {
        this.seatIds = seatIds;
    }

    public PaymentDetailsDTO getCardDetails() {
        return cardDetails;
    }

    public void setCardDetails(PaymentDetailsDTO cardDetails) {
        this.cardDetails = cardDetails;
    }
}
