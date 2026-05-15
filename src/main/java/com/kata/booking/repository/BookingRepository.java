package com.kata.booking.repository;

import com.kata.booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByRoomIdOrderByStartTime(Long roomId);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.room.id = :roomId " +
           "AND b.status = 'confirmed' " +
           "AND b.startTime < :endTime " +
           "AND b.endTime > :startTime")
    long countConflicts(@Param("roomId") Long roomId,
                        @Param("startTime") String startTime,
                        @Param("endTime") String endTime);
}
