package com.icinema.controller;

import com.icinema.dto.BookingPricingDTO;
import com.icinema.dto.SeatLayoutDTO;
import com.icinema.dto.ShowAvailabilityDTO;
import com.icinema.dto.TheatreShowsDTO;
import com.icinema.service.ShowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class ShowController {

    @Autowired
    private ShowService showService;

    // GET: /api/movies/{id}/shows
    @GetMapping("/movies/{id}/shows")
    public ResponseEntity<List<TheatreShowsDTO>> getShowsForMovie(
            @PathVariable("id") Integer movieId,
            @RequestParam(value = "date", required = false) Date showDate) {
            
        List<TheatreShowsDTO> matrix = showService.getScreenMatrixForMovie(movieId, showDate);
        if (matrix.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(matrix);
    }

    // GET: /api/shows/{showId}/availability
    @GetMapping("/shows/{showId}/availability")
    public ResponseEntity<?> checkShowAvailability(
            @PathVariable("showId") Integer showId,
            @RequestParam("requestedSeats") Integer requestedSeats) {
        try {
            ShowAvailabilityDTO dto = showService.checkShowAvailability(showId, requestedSeats);
            return ResponseEntity.ok(dto);
        } catch (IllegalStateException | IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // GET: /api/shows/{showId}/seats
    @GetMapping("/shows/{showId}/seats")
    public ResponseEntity<?> getSeatLayout(@PathVariable("showId") Integer showId) {
        try {
            List<SeatLayoutDTO> layout = showService.getSeatLayoutForShow(showId);
            return ResponseEntity.ok(layout);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // POST: /api/shows/{showId}/calculate
    @PostMapping("/shows/{showId}/calculate")
    public ResponseEntity<?> calculatePricing(
            @PathVariable("showId") Integer showId,
            @RequestBody(required = false) List<Integer> bodySeatIds,
            @RequestParam(value = "seatIds", required = false) List<Integer> querySeatIds) {
        try {
            List<Integer> finalIds = new java.util.ArrayList<>();
            if (bodySeatIds != null) finalIds.addAll(bodySeatIds);
            if (querySeatIds != null) finalIds.addAll(querySeatIds);
            
            if (finalIds.isEmpty()) {
                return ResponseEntity.badRequest().body("No seats provided in body or query parameters.");
            }

            BookingPricingDTO pricing = showService.calculateBookingPricing(showId, finalIds);
            return ResponseEntity.ok(pricing);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
