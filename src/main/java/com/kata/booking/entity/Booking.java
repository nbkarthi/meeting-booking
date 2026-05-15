package com.kata.booking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
@Getter
@Setter
@NoArgsConstructor
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(nullable = false)
    private String title;

    @Column(name = "start_time", nullable = false)
    private String startTime;

    @Column(name = "end_time", nullable = false)
    private String endTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recurring_booking_id")
    private RecurringBooking recurringBooking;

    @Column(name = "occurrence_date")
    private String occurrenceDate;

    @Column(nullable = false)
    private String status = "confirmed";

    @Column(name = "created_at", nullable = false)
    private String createdAt;

    public Booking(Room room, String title, String startTime, String endTime) {
        this.room = room;
        this.title = title;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = "confirmed";
        this.createdAt = LocalDateTime.now().toString();
    }

    @PrePersist
    private void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now().toString();
        }
    }
}
