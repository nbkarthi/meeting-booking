package com.kata.booking.repository;

import com.kata.booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByRoomIdOrderByStartTime(Long roomId);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.room.id = :roomId " +
           "AND b.status = 'confirmed' " +
           "AND b.startTime < :endTime " +
           "AND b.endTime > :startTime")
    long countConflicts(@Param("roomId") Long roomId,
                        @Param("startTime") String startTime,
                        @Param("endTime") String endTime);

    List<Booking> findByRecurringBookingId(Long recurringBookingId);

    Optional<Booking> findByRecurringBookingIdAndOccurrenceDateAndStatus(
            Long recurringBookingId, String occurrenceDate, String status);

    @Query("SELECT b FROM Booking b WHERE b.status = 'confirmed' " +
           "AND b.startTime >= :from AND b.startTime < :to " +
           "ORDER BY b.startTime")
    List<Booking> findByDateRange(@Param("from") String from, @Param("to") String to);

    @Query("SELECT b FROM Booking b WHERE b.room.id = :roomId " +
           "AND b.status = 'confirmed' " +
           "AND b.startTime >= :dayStart AND b.startTime < :dayEnd " +
           "ORDER BY b.startTime")
    List<Booking> findByRoomAndDate(@Param("roomId") Long roomId,
                                    @Param("dayStart") String dayStart,
                                    @Param("dayEnd") String dayEnd);
}
