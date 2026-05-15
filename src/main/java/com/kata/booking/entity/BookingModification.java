package com.kata.booking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "booking_modifications")
@Getter
@Setter
@NoArgsConstructor
public class BookingModification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recurring_booking_id", nullable = false)
    private RecurringBooking recurringBooking;

    @Column(name = "occurrence_date", nullable = false)
    private String occurrenceDate;

    @Column(nullable = false)
    private String action;

    @Column(name = "new_start_time")
    private String newStartTime;

    @Column(name = "new_end_time")
    private String newEndTime;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "new_room_id")
    private Room newRoom;

    private String reason;

    @Column(name = "created_at", nullable = false)
    private String createdAt;

    @PrePersist
    private void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now().toString();
        }
    }
}
