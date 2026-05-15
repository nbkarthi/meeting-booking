package com.kata.booking.service;

import com.kata.booking.dto.*;
import com.kata.booking.entity.Booking;
import com.kata.booking.entity.BookingModification;
import com.kata.booking.entity.RecurringBooking;
import com.kata.booking.entity.Room;
import com.kata.booking.repository.BookingModificationRepository;
import com.kata.booking.repository.BookingRepository;
import com.kata.booking.repository.RecurringBookingRepository;
import com.kata.booking.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecurringBookingService {

    private final RecurringBookingRepository recurringBookingRepository;
    private final BookingRepository bookingRepository;
    private final BookingModificationRepository modificationRepository;
    private final RoomRepository roomRepository;

    @Transactional
    public RecurringBookingResponse createRecurringBooking(RecurringBookingRequest request) {
        Room room = roomRepository.findByName(request.getRoom())
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + request.getRoom()));

        // Check ALL slots first before creating anything
        LocalDate date = LocalDate.parse(request.getStartDate());
        List<String> conflictDates = new ArrayList<>();
        for (int i = 0; i < request.getWeeks(); i++) {
            LocalDate occDate = date.plusWeeks(i);
            String dateStr = occDate.format(DateTimeFormatter.ISO_LOCAL_DATE);
            String startDT = dateStr + " " + request.getStartTime();
            String endDT = dateStr + " " + request.getEndTime();

            long conflicts = bookingRepository.countConflicts(room.getId(), startDT, endDT);
            if (conflicts > 0) {
                conflictDates.add(dateStr);
            }
        }

        if (!conflictDates.isEmpty()) {
            throw new ConflictException("Cannot create recurring series: "
                    + conflictDates.size() + " slot(s) already booked on "
                    + String.join(", ", conflictDates));
        }

        // All slots clear — create the series
        RecurringBooking rb = new RecurringBooking(
                room, request.getTitle(), request.getDayOfWeek(),
                request.getStartTime(), request.getEndTime(),
                request.getStartDate(), request.getWeeks());
        recurringBookingRepository.save(rb);

        List<Booking> occurrences = new ArrayList<>();
        for (int i = 0; i < request.getWeeks(); i++) {
            LocalDate occDate = date.plusWeeks(i);
            String dateStr = occDate.format(DateTimeFormatter.ISO_LOCAL_DATE);
            String startDT = dateStr + " " + request.getStartTime();
            String endDT = dateStr + " " + request.getEndTime();

            Booking booking = new Booking(room, request.getTitle(), startDT, endDT);
            booking.setRecurringBooking(rb);
            booking.setOccurrenceDate(dateStr);
            bookingRepository.save(booking);
            occurrences.add(booking);
        }

        List<BookingResponse> responses = occurrences.stream().map(BookingResponse::new).toList();
        return new RecurringBookingResponse(rb, responses, List.of());
    }

    @Transactional
    public BookingResponse modifyOccurrence(Long recurringBookingId, ModifyOccurrenceRequest request) {
        RecurringBooking rb = recurringBookingRepository.findById(recurringBookingId)
                .orElseThrow(() -> new IllegalArgumentException("Recurring booking not found: " + recurringBookingId));

        String occurrenceDate = request.getOccurrenceDate();
        Booking occurrence = bookingRepository
                .findByRecurringBookingIdAndOccurrenceDateAndStatus(recurringBookingId, occurrenceDate, "confirmed")
                .orElseThrow(() -> new IllegalArgumentException(
                        "No confirmed occurrence found on " + occurrenceDate + " for series: " + rb.getTitle()));

        BookingModification mod = new BookingModification();
        mod.setRecurringBooking(rb);
        mod.setOccurrenceDate(occurrenceDate);
        mod.setAction(request.getAction());
        mod.setReason(request.getReason());

        if ("cancel".equalsIgnoreCase(request.getAction())) {
            occurrence.setStatus("cancelled");
            bookingRepository.save(occurrence);
            modificationRepository.save(mod);
            return new BookingResponse(occurrence);
        }

        if ("reschedule".equalsIgnoreCase(request.getAction())) {
            occurrence.setStatus("cancelled");
            bookingRepository.save(occurrence);

            Room newRoom = rb.getRoom();
            if (request.getNewRoom() != null && !request.getNewRoom().isBlank()) {
                newRoom = roomRepository.findByName(request.getNewRoom())
                        .orElseThrow(() -> new IllegalArgumentException("Room not found: " + request.getNewRoom()));
            }
            mod.setNewRoom(newRoom);

            String newStart = request.getNewStart() != null ? request.getNewStart() : rb.getStartTime();
            String newEnd = request.getNewEnd() != null ? request.getNewEnd() : rb.getEndTime();
            mod.setNewStartTime(newStart);
            mod.setNewEndTime(newEnd);

            String newStartDT = occurrenceDate + " " + newStart;
            String newEndDT = occurrenceDate + " " + newEnd;

            long conflicts = bookingRepository.countConflicts(newRoom.getId(), newStartDT, newEndDT);
            if (conflicts > 0) {
                throw new ConflictException("Rescheduled time conflicts with existing booking in " + newRoom.getName());
            }

            Booking rescheduled = new Booking(newRoom, rb.getTitle(), newStartDT, newEndDT);
            rescheduled.setRecurringBooking(rb);
            rescheduled.setOccurrenceDate(occurrenceDate);
            bookingRepository.save(rescheduled);
            modificationRepository.save(mod);
            return new BookingResponse(rescheduled);
        }

        throw new IllegalArgumentException("Unknown action: " + request.getAction() + ". Use 'cancel' or 'reschedule'.");
    }

    @Transactional(readOnly = true)
    public List<RecurringBookingResponse> getAllRecurringBookings() {
        return recurringBookingRepository.findAll().stream()
                .map(rb -> {
                    List<BookingResponse> occurrences = bookingRepository
                            .findByRecurringBookingId(rb.getId()).stream()
                            .map(BookingResponse::new).toList();
                    return new RecurringBookingResponse(rb, occurrences, List.of());
                }).toList();
    }

    @Transactional(readOnly = true)
    public RecurringBookingResponse getRecurringBooking(Long id) {
        RecurringBooking rb = recurringBookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Recurring booking not found: " + id));
        List<BookingResponse> occurrences = bookingRepository
                .findByRecurringBookingId(rb.getId()).stream()
                .map(BookingResponse::new).toList();
        return new RecurringBookingResponse(rb, occurrences, List.of());
    }

    @Transactional
    public void cancelSeries(Long id) {
        RecurringBooking rb = recurringBookingRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Recurring booking not found: " + id));
        rb.setStatus("cancelled");
        recurringBookingRepository.save(rb);

        bookingRepository.findByRecurringBookingId(id).stream()
                .filter(b -> "confirmed".equals(b.getStatus()))
                .forEach(b -> {
                    b.setStatus("cancelled");
                    bookingRepository.save(b);
                });
    }
}
