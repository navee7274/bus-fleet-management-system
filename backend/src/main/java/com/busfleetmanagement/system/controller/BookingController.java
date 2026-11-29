package com.busfleetmanagement.system.controller;

import com.busfleetmanagement.system.dto.BookingRequest;
import com.busfleetmanagement.system.dto.BookingResponse;
import com.busfleetmanagement.system.dto.BusAvailabilityRequest;
import com.busfleetmanagement.system.dto.BusAvailabilityResponse;
import com.busfleetmanagement.system.entity.Booking;
import com.busfleetmanagement.system.entity.Bus;
import com.busfleetmanagement.system.enums.BookingStatus;
import com.busfleetmanagement.system.exception.BadRequestException;
import com.busfleetmanagement.system.exception.ResourceNotFoundException;
import com.busfleetmanagement.system.service.AvailabilityService;
import com.busfleetmanagement.system.service.BookingService;

import com.busfleetmanagement.system.service.BusService;
import com.busfleetmanagement.system.service.SettingsService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    private final BookingService bookingService;
    private final AvailabilityService availabilityService;
    private final BusService busService;
    private final SettingsService settingsService;

    public BookingController(
            BookingService bookingService,
            AvailabilityService availabilityService, BusService busService, SettingsService settingsService
    ) {
        this.bookingService = bookingService;
        this.availabilityService = availabilityService;
        this.busService = busService;
        this.settingsService = settingsService;
    }


    // =========================================================
    // RESPONSE MAPPER
    // =========================================================

    private BookingResponse toResponse(Booking booking) {

        BookingResponse response = new BookingResponse();

        response.setBookingID(booking.getBookingID());

        // Customer Details
        response.setCustomerFirstName(booking.getCustomerFirstName());
        response.setCustomerLastName(booking.getCustomerLastName());
        response.setCustomerContactPhone(booking.getCustomerContactPhone());
        response.setCustomerContactEmail(booking.getCustomerContactEmail());
        response.setCustomerAddress(booking.getCustomerAddress());
        response.setCustomerCity(booking.getCustomerCity());

        // Booking Details
        response.setStartDateTime(booking.getStartDateTime());
        response.setEndDateTime(booking.getEndDateTime());
        response.setStartLocation(booking.getStartLocation());
        response.setDestination(booking.getDestination());
        response.setPassengerCount(booking.getPassengerCount());

        // Bus
        if (booking.getBus() != null) {
            response.setBusRegistrationNo(
                    booking.getBus().getBusRegistrationNo()
            );
        }

        // Driver
        if (booking.getDriver() != null) {
            response.setDriverID(
                    booking.getDriver().getDriverID()
            );
        }

        // Pricing
        response.setEstimatedCost(booking.getEstimatedCost());
        response.setFinalPrice(booking.getFinalPrice());
        response.setAdvanceAmount(booking.getAdvanceAmount());

        // Status & creation time
        response.setStatus(booking.getStatus());
        response.setCreatedAt(booking.getCreatedAt());

        response.setDistanceKM(booking.getDistanceKM());

        // Journey
        if (booking.getJourney() != null) {
            response.setJourneyID(
                    booking.getJourney().getJourneyID()
            );
        }

        return response;
    }

    private List<BookingResponse> toResponse(List<Booking> bookings) {
        return bookings.stream()
                .map(this::toResponse)
                .toList();
    }


    // =========================================================
    // CUSTOMER
    // =========================================================

    /**
     * Create a temporary booking request.
     * Customer does NOT need to be logged in.
     */
    @PostMapping("/customer/new-booking")
    public ResponseEntity<BookingResponse> createBooking(
            @Valid @RequestBody BookingRequest request) {

        Booking booking = new Booking();

        // =========================
        // Customer Details
        // =========================
        booking.setCustomerFirstName(request.getCustomerFirstName());
        booking.setCustomerLastName(request.getCustomerLastName());
        booking.setCustomerContactPhone(request.getCustomerContactPhone());
        booking.setCustomerContactEmail(request.getCustomerContactEmail());
        booking.setCustomerAddress(request.getCustomerAddress());
        booking.setCustomerCity(request.getCustomerCity());

        // =========================
        // Booking Details
        // =========================
        booking.setStartDateTime(request.getStartDateTime());
        booking.setEndDateTime(request.getEndDateTime());
        booking.setStartLocation(request.getStartLocation());
        booking.setDestination(request.getDestination());
        booking.setPassengerCount(request.getPassengerCount());
        booking.setDistanceKM(request.getDistanceKM());

        BigDecimal estimatedCost = new BigDecimal(request.getEstimatedCost());

        // =========================
        // Bus
        // =========================
        Bus bus = busService.getBusById(
                request.getBusRegistrationNo()
        ).orElseThrow(()-> new ResourceNotFoundException("Bus not found"));

        if(!availabilityService.isBusAvailable(bus, request.getStartDateTime(), request.getEndDateTime())){
            throw new BadRequestException("Bus not available");
        }

        booking.setBus(bus);

        // Driver is NOT assigned when booking is created
        booking.setDriver(null);

        // =========================
        // Initial Booking State
        // =========================
        booking.setStatus(BookingStatus.PENDING);

        // =========================
        // Initial Pricing
        // =========================

        booking.setEstimatedCost(estimatedCost);
        booking.setAdvanceAmount(BigDecimal.valueOf(8000.00));
        booking.setFinalPrice(null);

        // =========================
        // Created Timestamp
        // =========================
        booking.setCreatedAt(LocalDateTime.now());

        // AdvanceAmount is already initialized
        // to 8000 in the Booking entity

        Booking savedBooking = bookingService.createBooking(booking);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(savedBooking));
    }

    @GetMapping("/customer/track-booking")
    public ResponseEntity<BookingResponse> trackBooking(
            @RequestParam Integer bookingId,
            @RequestParam String bookingContactNumber) {

        bookingService.validateTrackingRequest(bookingId, bookingContactNumber);
        Booking booking = bookingService.validateTrackingRequest(bookingId, bookingContactNumber);

        return ResponseEntity.ok(toResponse(booking));
    }

    @PostMapping("/customer/available-buses")
    public ResponseEntity<List<BusAvailabilityResponse>> getAvailableBuses(
            @RequestBody BusAvailabilityRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Availability request cannot be empty."
            );
        }

        BigDecimal minimumDistance = new BigDecimal(settingsService.getSetting("MINIMUM_BOOKING_DISTANCE"));
        BigDecimal maximumDistance = new BigDecimal(settingsService.getSetting("MAXIMUM_BOOKING_DISTANCE"));

        if (request.getDistance().compareTo(minimumDistance) < 0 || request.getDistance().compareTo(maximumDistance) > 0) {
            throw new BadRequestException("Distance must be between " + minimumDistance + " and " + maximumDistance);
        }

        if (request.getStartDateTime() == null) {
            throw new IllegalArgumentException(
                    "Start date and time are required."
            );
        }

        if (request.getEndDateTime() == null) {
            throw new IllegalArgumentException(
                    "End date and time are required."
            );
        }

        if (!request.getStartDateTime()
                .isBefore(request.getEndDateTime())) {

            throw new IllegalArgumentException(
                    "End date and time must be after start date and time."
            );
        }

        if (request.getPassengerCount() <= 0) {
            throw new IllegalArgumentException(
                    "Passenger count must be greater than zero."
            );
        }

        List<Bus> availableBuses =
                availabilityService.getAvailableBuses(
                        request.getStartDateTime(),
                        request.getEndDateTime(),
                        request.getPassengerCount()
                );

        BigDecimal hillSideCost = new BigDecimal(settingsService.getSetting("COST_PER_KM_HILL"));
        BigDecimal plainRoadCost = new BigDecimal(settingsService.getSetting("COST_PER_KM_PLAIN"));

        List<BusAvailabilityResponse> busAvailabilityResponses = new ArrayList<>();

        for (Bus bus : availableBuses) {
            BusAvailabilityResponse busAvailabilityResponse = new BusAvailabilityResponse();

            busAvailabilityResponse.setBusRegistrationNo(bus.getBusRegistrationNo());
            busAvailabilityResponse.setPassengerCapacity(bus.getCapacity());
            busAvailabilityResponse.setCostForPlainRoutes(request.getDistance().multiply(plainRoadCost).multiply(bus.getCostMultiplier()).setScale(2, RoundingMode.HALF_UP));
            busAvailabilityResponse.setCostForHillSideRoutes(request.getDistance().multiply(hillSideCost).multiply(bus.getCostMultiplier()).setScale(2, RoundingMode.HALF_UP));
            busAvailabilityResponse.setNotes(bus.getNotes());

            busAvailabilityResponses.add(busAvailabilityResponse);
        }

        return ResponseEntity.ok(busAvailabilityResponses);
    }


    // =========================================================
    // OWNER
    // =========================================================

    /**
     * Get all bookings (owner).
     */
    @GetMapping
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        return ResponseEntity.ok(
                toResponse(bookingService.getAllBookings())
        );
    }

    /**
     * Get booking details using booking ID.
     */
    @GetMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> getBooking(
            @PathVariable Integer bookingId) {

        Booking booking = bookingService.getBooking(bookingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Booking not found")
                );

        return ResponseEntity.ok(toResponse(booking));
    }

    /**
     * Get all pending booking requests.
     */
    @GetMapping("/pending")
    public ResponseEntity<List<BookingResponse>> getPendingBookings() {

        return ResponseEntity.ok(
                toResponse(bookingService.getPendingBookings())
        );
    }

    /**
     * Update customer/trip details of a booking.
     */
    @PutMapping("/{bookingId}")
    public ResponseEntity<BookingResponse> updateBooking(
            @PathVariable Integer bookingId,
            @Valid @RequestBody BookingRequest request) {

        Booking booking = new Booking();

        // Customer Details
        booking.setCustomerFirstName(request.getCustomerFirstName());
        booking.setCustomerLastName(request.getCustomerLastName());
        booking.setCustomerContactPhone(request.getCustomerContactPhone());
        booking.setCustomerContactEmail(request.getCustomerContactEmail());
        booking.setCustomerAddress(request.getCustomerAddress());
        booking.setCustomerCity(request.getCustomerCity());

        // Trip Details
        booking.setStartDateTime(request.getStartDateTime());
        booking.setEndDateTime(request.getEndDateTime());
        booking.setStartLocation(request.getStartLocation());
        booking.setDestination(request.getDestination());
        booking.setPassengerCount(request.getPassengerCount());

        Booking updatedBooking =
                bookingService.updateBooking(bookingId, booking);

        return ResponseEntity.ok(toResponse(updatedBooking));
    }

    /**
     * Owner sets the final price.
     * This enables payment for the customer.
     */

    @PutMapping("/{bookingId}/price")
    public ResponseEntity<BookingResponse> setBookingPrice(
            @PathVariable Integer bookingId,
            @RequestParam BigDecimal price) {

        return ResponseEntity.ok(
                toResponse(
                        bookingService.setPrice(bookingId, price)
                )
        );
    }

    @PutMapping("/{bookingId}/advance-amount")
    public ResponseEntity<BookingResponse> setAdvanceAmount(
            @PathVariable Integer bookingId,
            @RequestParam BigDecimal advanceAmount) {

        return ResponseEntity.ok(
                toResponse(
                        bookingService.setAdvanceAmount(bookingId, advanceAmount)
                )
        );
    }

    public BigDecimal parseAmount(String value) {
        try {
            return new BigDecimal(value);
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(
                    "Invalid amount: " + value
            );
        }
    }

    //POST http://localhost:8080/api/bookings/2/approve?paymentMethod=Card_Payment&driverID=DRV001&advanceAmount=8000.00&finalPrice=25000.00

    @PostMapping("/{bookingId}/approve")
    public ResponseEntity<BookingResponse> approveBooking(
            @PathVariable Integer bookingId,
            @RequestParam String paymentMethod,
            @RequestParam String driverID,
            @RequestParam String advanceAmount,
            @RequestParam String finalPrice) {

        return ResponseEntity.ok(
                toResponse(
                        bookingService.approveBooking(bookingId, paymentMethod, driverID, parseAmount(advanceAmount), parseAmount(finalPrice))
                )
        );
    }

    @PutMapping("/{bookingId}/bus")
    public ResponseEntity<BookingResponse> setBookingBus(
            @PathVariable Integer bookingId,
            @RequestParam String busRegistrationNo) {

        return ResponseEntity.ok(
                toResponse(
                        bookingService.assignBus(
                                bookingId,
                                busRegistrationNo
                        )
                )
        );
    }

    @PutMapping("/{bookingId}/driver")
    public ResponseEntity<BookingResponse> setBookingDriver(
            @PathVariable Integer bookingId,
            @RequestParam String driverID) {

        return ResponseEntity.ok(
                toResponse(
                        bookingService.assignDriver(
                                bookingId,
                                driverID
                        )
                )
        );
    }

    @PostMapping("/{bookingId}/confirm")
    public ResponseEntity<BookingResponse> confirmBooking(
            @PathVariable Integer bookingId) {

        return ResponseEntity.ok(
                toResponse(
                        bookingService.confirmBooking(bookingId)
                )
        );
    }

    @PostMapping("/{bookingId}/complete")
    public ResponseEntity<BookingResponse> completeBooking(
            @PathVariable Integer bookingId,
            @RequestParam BigDecimal startOdo,
            @RequestParam BigDecimal endOdo) {

        return ResponseEntity.ok(
                toResponse(
                        bookingService.completeBooking(bookingId, startOdo, endOdo)
                )
        );
    }

    @PostMapping("/{bookingId}/reject")
    public ResponseEntity<BookingResponse> rejectBooking(
            @PathVariable Integer bookingId) {

        return ResponseEntity.ok(
                toResponse(
                        bookingService.rejectBooking(bookingId)
                )
        );
    }

    @PostMapping("/{bookingId}/cancel")
    public ResponseEntity<BookingResponse> cancelBooking(
            @PathVariable Integer bookingId) {

        return ResponseEntity.ok(
                toResponse(
                        bookingService.cancelBooking(bookingId)
                )
        );
    }
}
