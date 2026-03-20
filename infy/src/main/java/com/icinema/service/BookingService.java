package com.icinema.service;

import com.icinema.dto.BookingConfirmationDTO;
import com.icinema.dto.BookingRequestDTO;

public interface BookingService {
    
    BookingConfirmationDTO processBooking(BookingRequestDTO request);

}
