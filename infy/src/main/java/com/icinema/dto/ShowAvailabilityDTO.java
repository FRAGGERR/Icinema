package com.icinema.dto;

import java.math.BigDecimal;

public class ShowAvailabilityDTO {

    private Integer showId;
    private BigDecimal pricePerSeat;
    private Integer requestedSeats;
    private Integer availableSeats;
    private BigDecimal totalCost;

    public ShowAvailabilityDTO(Integer showId, BigDecimal pricePerSeat, Integer requestedSeats, Integer availableSeats, BigDecimal totalCost) {
        this.showId = showId;
        this.pricePerSeat = pricePerSeat;
        this.requestedSeats = requestedSeats;
        this.availableSeats = availableSeats;
        this.totalCost = totalCost;
    }

    public Integer getShowId() {
        return showId;
    }

    public void setShowId(Integer showId) {
        this.showId = showId;
    }

    public BigDecimal getPricePerSeat() {
        return pricePerSeat;
    }

    public void setPricePerSeat(BigDecimal pricePerSeat) {
        this.pricePerSeat = pricePerSeat;
    }

    public Integer getRequestedSeats() {
        return requestedSeats;
    }

    public void setRequestedSeats(Integer requestedSeats) {
        this.requestedSeats = requestedSeats;
    }

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Integer availableSeats) {
        this.availableSeats = availableSeats;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }
}
