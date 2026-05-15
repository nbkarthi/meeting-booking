package com.kata.booking.dto;

import com.kata.booking.entity.Booking;
import lombok.Getter;

@Getter
public class BookingResponse {
    private final Long id;
    private final String room;
    private final String title;
    private final String start;
    private final String end;
    private final String status;

    public BookingResponse(Booking booking) {
        this.id = booking.getId();
        this.room = booking.getRoom().getName();
        this.title = booking.getTitle();
        this.start = booking.getStartTime();
        this.end = booking.getEndTime();
        this.status = booking.getStatus();
    }
}
