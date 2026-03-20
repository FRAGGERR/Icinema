package com.icinema.service.impl;

import com.icinema.dto.BookingConfirmationDTO;
import com.icinema.dto.BookingPricingDTO;
import com.icinema.dto.BookingRequestDTO;
import com.icinema.dto.PaymentDetailsDTO;
import com.icinema.entity.*;
import com.icinema.repository.*;
import com.icinema.service.BookingService;
import com.icinema.service.ShowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.UUID;

@Service
public class BookingServiceImpl implements BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private BookingSeatRepository bookingSeatRepository;

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ShowRepository showRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private ShowSeatStatusRepository showSeatStatusRepository;

    @Autowired
    private ShowService showService;

    @Override
    @Transactional
    public BookingConfirmationDTO processBooking(BookingRequestDTO request) {
        // 1. Validate Card Details strictly
        PaymentDetailsDTO card = request.getCardDetails();
        if (card == null)
            throw new IllegalArgumentException("Payment details are required");

        validateCardDetails(card);

        // 2. Fetch dependencies
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid User ID"));

        Show show = showRepository.findById(request.getShowId())
                .orElseThrow(() -> new IllegalArgumentException("Invalid Show ID"));

        // 3. Verify Seats are still AVAILABLE and flip them to BOOKED
        for (Integer seatId : request.getSeatIds()) {
            ShowSeatStatus status = showSeatStatusRepository.findByShowShowIdAndSeatSeatId(show.getShowId(), seatId)
                    .orElseThrow(() -> new IllegalArgumentException("Seat " + seatId + " not mapped to this show"));

            if (!"AVAILABLE".equalsIgnoreCase(status.getStatus())) {
                throw new IllegalStateException("Seat " + seatId + " is already booked or unavailable!");
            }
            status.setStatus("BOOKED");
            showSeatStatusRepository.save(status);
        }

        // 4. Calculate Base Pricing
        BookingPricingDTO pricing = showService.calculateBookingPricing(show.getShowId(), request.getSeatIds());

        // 5. Apply Discounts
        BigDecimal discountRate = BigDecimal.ZERO;
        if ("CREDIT".equalsIgnoreCase(card.getCardType())) {
            discountRate = new BigDecimal("0.10"); // 10%
        } else if ("DEBIT".equalsIgnoreCase(card.getCardType())) {
            discountRate = new BigDecimal("0.05"); // 5%
        } else {
            throw new IllegalArgumentException("Invalid Card Type. Must be CREDIT or DEBIT.");
        }

        BigDecimal discountAmount = pricing.getTotalPaymentAmount().multiply(discountRate).setScale(2,
                RoundingMode.HALF_UP);
        BigDecimal finalAmount = pricing.getTotalPaymentAmount().subtract(discountAmount);

        // 6. Save Booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setShow(show);
        booking.setBookingStatus("CONFIRMED");
        booking.setBookingDate(new java.sql.Date(System.currentTimeMillis()));
        booking.setTotalSeatPrice(pricing.getTotalSeatPrice());
        booking.setConvenienceFee(pricing.getConvenienceFee());
        booking.setGstAmount(pricing.getGstAmount());
        booking.setDiscountAmount(discountAmount);
        booking.setFinalAmount(finalAmount);

        Booking savedBooking = bookingRepository.save(booking);

        // 7. Save Booking Seats
        for (Integer seatId : request.getSeatIds()) {
            Seat seat = seatRepository.findById(seatId).get();
            BookingSeat bs = new BookingSeat(savedBooking, seat, seat.getSeatPrice());
            bookingSeatRepository.save(bs);
        }

        // 8. Save Payment
        Payment payment = new Payment();
        payment.setBooking(savedBooking);
        payment.setPaymentMethod(card.getCardType());
        payment.setTransactionRef("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        payment.setPaymentStatus("SUCCESS");
        payment.setPaidAmount(finalAmount);
        payment.setCardLast4(card.getCardNumber().substring(12));
        payment.setPaidDate(new java.sql.Date(System.currentTimeMillis()));

        Payment savedPayment = paymentRepository.save(payment);

        return new BookingConfirmationDTO(
                savedBooking.getBookingId(),
                savedPayment.getTransactionRef(),
                "Payment processed successfully! Tickets Booked.",
                finalAmount,
                discountAmount);
    }

    private void validateCardDetails(PaymentDetailsDTO card) {
        // Card Number: exactly 16 digits
        if (card.getCardNumber() == null || !card.getCardNumber().matches("^\\d{16}$")) {
            throw new IllegalArgumentException("Card number must be exactly 16 digits long.");
        }

        // CVV: exactly 3 digits
        if (card.getCvv() == null || !card.getCvv().matches("^\\d{3}$")) {
            throw new IllegalArgumentException("CVV code must be exactly 3 digits.");
        }

        // Expiry Date: MM/YY format & future validation
        if (card.getExpiryDate() == null || !card.getExpiryDate().matches("^(0[1-9]|1[0-2])/\\d{2}$")) {
            throw new IllegalArgumentException("Expiration date must be in a valid format (MM/YY).");
        }

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MM/yy");
            YearMonth expiryDate = YearMonth.parse(card.getExpiryDate(), formatter);
            if (expiryDate.isBefore(YearMonth.now())) {
                throw new IllegalArgumentException("Expiration date must be in the future.");
            }
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid Expiration Date format.");
        }
    }
}
