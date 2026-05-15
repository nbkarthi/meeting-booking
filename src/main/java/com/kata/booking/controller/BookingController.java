package com.kata.booking.controller;

import com.kata.booking.dto.BookingRequest;
import com.kata.booking.dto.BookingResponse;
import com.kata.booking.dto.SmartBookingRequest;
import com.kata.booking.service.BookingService;
import com.kata.booking.service.ConflictException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @GetMapping
    public List<BookingResponse> getAllBookings(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        if (from != null && to != null) {
            return bookingService.getBookingsInRange(from, to);
        }
        return bookingService.getAllBookings();
    }

    @GetMapping(params = "room")
    public List<BookingResponse> getBookingsByRoom(@RequestParam String room,
                                                    @RequestParam(required = false) String date) {
        if (date != null) {
            return bookingService.getBookingsForRoomOnDate(room, date);
        }
        return bookingService.getBookingsForRoom(room);
    }

    @GetMapping("/available-rooms")
    public List<Map<String, Object>> getAvailableRooms(
            @RequestParam String start,
            @RequestParam String end,
            @RequestParam(defaultValue = "1") int minCapacity,
            @RequestParam(required = false) List<String> equipment) {
        return bookingService.getAvailableRooms(start, end, minCapacity, equipment);
    }

    @GetMapping("/recurring-preview")
    public List<Map<String, Object>> previewRecurringSlots(
            @RequestParam String room,
            @RequestParam String startTime,
            @RequestParam String endTime,
            @RequestParam String startDate,
            @RequestParam String dayOfWeek,
            @RequestParam(defaultValue = "4") int weeks) {
        return bookingService.previewRecurringSlots(room, startTime, endTime, startDate, dayOfWeek, weeks);
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(bookingService.cancelBooking(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest request) {
        try {
            BookingResponse response = bookingService.createBooking(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (ConflictException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/smart")
    public ResponseEntity<?> smartBook(@RequestBody SmartBookingRequest request) {
        try {
            BookingResponse response = bookingService.smartBook(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (ConflictException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }
}
