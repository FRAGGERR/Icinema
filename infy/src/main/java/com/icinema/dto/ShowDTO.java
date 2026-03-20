package com.icinema.dto;

import java.math.BigDecimal;

public class ShowDTO {
    private Integer showId;
    private String showTime;
    private String screenName;
    private BigDecimal basePrice;
    private String status;

    public ShowDTO(Integer showId, String showTime, String screenName, BigDecimal basePrice, String status) {
        this.showId = showId;
        this.showTime = showTime;
        this.screenName = screenName;
        this.basePrice = basePrice;
        this.status = status;
    }

    public Integer getShowId() {
        return showId;
    }

    public void setShowId(Integer showId) {
        this.showId = showId;
    }

    public String getShowTime() {
        return showTime;
    }

    public void setShowTime(String showTime) {
        this.showTime = showTime;
    }

    public String getScreenName() {
        return screenName;
    }

    public void setScreenName(String screenName) {
        this.screenName = screenName;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
