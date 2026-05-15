package com.kata.booking.dto;

import com.kata.booking.entity.RecurringBooking;
import lombok.Getter;

import java.util.List;

@Getter
public class RecurringBookingResponse {
    private final Long id;
    private final String room;
    private final String title;
    private final String dayOfWeek;
    private final String startTime;
    private final String endTime;
    private final String startDate;
    private final int weeks;
    private final String status;
    private final List<BookingResponse> occurrences;
    private final List<String> conflictDates;

    public RecurringBookingResponse(RecurringBooking rb, List<BookingResponse> occurrences, List<String> conflictDates) {
        this.id = rb.getId();
        this.room = rb.getRoom().getName();
        this.title = rb.getTitle();
        this.dayOfWeek = rb.getDayOfWeek();
        this.startTime = rb.getStartTime();
        this.endTime = rb.getEndTime();
        this.startDate = rb.getStartDate();
        this.weeks = rb.getWeeks();
        this.status = rb.getStatus();
        this.occurrences = occurrences;
        this.conflictDates = conflictDates;
    }
}
