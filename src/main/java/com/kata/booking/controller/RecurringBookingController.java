package com.kata.booking.controller;

import com.kata.booking.dto.ModifyOccurrenceRequest;
import com.kata.booking.dto.RecurringBookingRequest;
import com.kata.booking.dto.RecurringBookingResponse;
import com.kata.booking.service.ConflictException;
import com.kata.booking.service.RecurringBookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/recurring-bookings")
@RequiredArgsConstructor
public class RecurringBookingController {

    private final RecurringBookingService recurringBookingService;

    @GetMapping
    public List<RecurringBookingResponse> getAll() {
        return recurringBookingService.getAllRecurringBookings();
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getOne(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(recurringBookingService.getRecurringBooking(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody RecurringBookingRequest request) {
        try {
            RecurringBookingResponse response = recurringBookingService.createRecurringBooking(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (ConflictException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PutMapping("/{id}/modify")
    public ResponseEntity<?> modifyOccurrence(@PathVariable Long id,
                                              @RequestBody ModifyOccurrenceRequest request) {
        try {
            return ResponseEntity.ok(recurringBookingService.modifyOccurrence(id, request));
        } catch (ConflictException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", e.getMessage()));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> cancelSeries(@PathVariable Long id) {
        try {
            recurringBookingService.cancelSeries(id);
            return ResponseEntity.ok(Map.of("message", "Series cancelled"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
