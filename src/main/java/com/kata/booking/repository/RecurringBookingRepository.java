package com.kata.booking.repository;

import com.kata.booking.entity.RecurringBooking;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RecurringBookingRepository extends JpaRepository<RecurringBooking, Long> {
    Optional<RecurringBooking> findByTitle(String title);
    List<RecurringBooking> findByStatus(String status);
}
