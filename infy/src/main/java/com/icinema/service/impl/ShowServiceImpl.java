package com.icinema.service.impl;

import com.icinema.dto.BookingPricingDTO;
import com.icinema.dto.SeatLayoutDTO;
import com.icinema.dto.ShowAvailabilityDTO;
import com.icinema.dto.ShowDTO;
import com.icinema.dto.TheatreShowsDTO;
import com.icinema.entity.Seat;
import com.icinema.entity.Show;
import com.icinema.entity.Theatre;
import com.icinema.repository.SeatRepository;
import com.icinema.repository.ShowRepository;
import com.icinema.repository.ShowSeatStatusRepository;
import com.icinema.service.ShowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ShowServiceImpl implements ShowService {

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private ShowSeatStatusRepository showSeatStatusRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Override
    public List<TheatreShowsDTO> getScreenMatrixForMovie(Integer movieId, Date showDate) {
        // Fetch all active shows for this movie and date
        List<Show> rawShows = showRepository.findActiveShowsForMovie(movieId, showDate);

        // Group by Theatre while maintaining the insertion/sort order
        Map<Theatre, List<Show>> groupedShows = rawShows.stream()
                .collect(Collectors.groupingBy(
                        show -> show.getScreen().getTheatre(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ));

        // Convert the map to our DTO list
        List<TheatreShowsDTO> result = new ArrayList<>();
        for (Map.Entry<Theatre, List<Show>> entry : groupedShows.entrySet()) {
            Theatre theatre = entry.getKey();
            List<Show> showList = entry.getValue();

            // Map each entity Show to a ShowDTO
            List<ShowDTO> showDTOs = showList.stream()
                    .map(s -> new ShowDTO(
                            s.getShowId(),
                            s.getShowTime().toString(),
                            s.getScreen().getScreenName(),
                            s.getBasePrice(),
                            s.getStatus()
                    ))
                    .collect(Collectors.toList());

            // Build the Theatre parent DTO
            TheatreShowsDTO theatreShowsDTO = new TheatreShowsDTO(
                    theatre.getTheatreId(),
                    theatre.getName(),
                    theatre.getLocation(),
                    theatre.getCity(),
                    showDTOs
            );

            result.add(theatreShowsDTO);
        }

        return result;
    }

    @Override
    public ShowAvailabilityDTO checkShowAvailability(Integer showId, Integer requestedSeats) {
        Show show = showRepository.findById(showId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Show ID"));

        int availableSeats = showSeatStatusRepository.countByShowShowIdAndStatus(showId, "AVAILABLE");

        if (availableSeats == 0) {
            throw new IllegalStateException("All seats are booked already");
        }
        
        if (requestedSeats > availableSeats) {
            throw new IllegalArgumentException("Required number of seats are not available");
        }

        java.math.BigDecimal totalCost = show.getBasePrice()
                .multiply(java.math.BigDecimal.valueOf(requestedSeats));

        return new ShowAvailabilityDTO(
                show.getShowId(),
                show.getBasePrice(),
                requestedSeats,
                availableSeats,
                totalCost
        );
    }

    @Override
    public List<SeatLayoutDTO> getSeatLayoutForShow(Integer showId) {
        showRepository.findById(showId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Show ID"));

        return showSeatStatusRepository.findByShowShowId(showId).stream()
                .map(status -> new SeatLayoutDTO(
                        status.getSeat().getSeatId(),
                        status.getSeat().getSeatNumber(),
                        status.getSeat().getSeatType(),
                        status.getSeat().getSeatPrice(),
                        status.getStatus()
                ))
                .collect(java.util.stream.Collectors.toList());
    }

    @Override
    public BookingPricingDTO calculateBookingPricing(Integer showId, List<Integer> selectedSeatIds) {
        if (selectedSeatIds == null || selectedSeatIds.isEmpty()) {
            throw new IllegalArgumentException("No seats selected for booking");
        }

        showRepository.findById(showId)
                .orElseThrow(() -> new IllegalArgumentException("Invalid Show ID"));

        List<Seat> selectedSeats = seatRepository.findAllById(selectedSeatIds);
        
        if (selectedSeats.size() != selectedSeatIds.size()) {
            throw new IllegalArgumentException("One or more invalid seats selected");
        }

        java.math.BigDecimal totalSeatPrice = java.math.BigDecimal.ZERO;
        for (Seat seat : selectedSeats) {
            totalSeatPrice = totalSeatPrice.add(seat.getSeatPrice());
        }

        // Fixed convenience fee per ticket scenario (e.g. 30 INR per ticket)
        java.math.BigDecimal convenienceFeePerTicket = new java.math.BigDecimal("30.00");
        java.math.BigDecimal totalConvenienceFee = convenienceFeePerTicket.multiply(
                java.math.BigDecimal.valueOf(selectedSeats.size()));

        // GST is 18% of (Total Seat Price + Convenience Fee)
        java.math.BigDecimal preTaxAmount = totalSeatPrice.add(totalConvenienceFee);
        java.math.BigDecimal gstAmount = preTaxAmount.multiply(new java.math.BigDecimal("0.18"))
                .setScale(2, java.math.RoundingMode.HALF_UP);

        java.math.BigDecimal finalTotal = preTaxAmount.add(gstAmount)
                .setScale(2, java.math.RoundingMode.HALF_UP);

        return new BookingPricingDTO(
                totalSeatPrice,
                totalConvenienceFee,
                gstAmount,
                finalTotal
        );
    }
}
