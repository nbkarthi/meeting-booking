package com.kata.booking.repository;

import com.kata.booking.entity.BookingModification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BookingModificationRepository extends JpaRepository<BookingModification, Long> {
    List<BookingModification> findByRecurringBookingId(Long recurringBookingId);
    Optional<BookingModification> findByRecurringBookingIdAndOccurrenceDate(Long recurringBookingId, String occurrenceDate);
}
