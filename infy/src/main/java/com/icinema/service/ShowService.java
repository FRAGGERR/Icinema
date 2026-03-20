package com.icinema.service;

import com.icinema.dto.TheatreShowsDTO;
import com.icinema.dto.ShowAvailabilityDTO;
import com.icinema.dto.SeatLayoutDTO;
import com.icinema.dto.BookingPricingDTO;
import java.sql.Date;
import java.util.List;

public interface ShowService {
    
    List<TheatreShowsDTO> getScreenMatrixForMovie(Integer movieId, Date showDate);
    
    ShowAvailabilityDTO checkShowAvailability(Integer showId, Integer requestedSeats);

    List<SeatLayoutDTO> getSeatLayoutForShow(Integer showId);

    BookingPricingDTO calculateBookingPricing(Integer showId, List<Integer> selectedSeatIds);
}
