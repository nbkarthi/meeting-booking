package com.kata.booking.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RecurringBookingRequest {
    private String room;
    private String title;
    private String dayOfWeek;
    private String startTime;
    private String endTime;
    private String startDate;
    private int weeks;
}
