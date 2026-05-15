package com.kata.booking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "recurring_bookings")
@Getter
@Setter
@NoArgsConstructor
public class RecurringBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(nullable = false)
    private String title;

    @Column(name = "day_of_week", nullable = false)
    private String dayOfWeek;

    @Column(name = "start_time", nullable = false)
    private String startTime;

    @Column(name = "end_time", nullable = false)
    private String endTime;

    @Column(name = "start_date", nullable = false)
    private String startDate;

    @Column(nullable = false)
    private int weeks;

    @Column(nullable = false)
    private String status = "active";

    @Column(name = "created_at", nullable = false)
    private String createdAt;

    @OneToMany(mappedBy = "recurringBooking", cascade = CascadeType.ALL)
    private List<Booking> bookings = new ArrayList<>();

    @OneToMany(mappedBy = "recurringBooking", cascade = CascadeType.ALL)
    private List<BookingModification> modifications = new ArrayList<>();

    public RecurringBooking(Room room, String title, String dayOfWeek,
                            String startTime, String endTime, String startDate, int weeks) {
        this.room = room;
        this.title = title;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.startDate = startDate;
        this.weeks = weeks;
        this.status = "active";
        this.createdAt = LocalDateTime.now().toString();
    }

    @PrePersist
    private void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now().toString();
        }
    }
}
