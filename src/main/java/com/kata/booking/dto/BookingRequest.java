package com.kata.booking.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BookingRequest {
    private String room;
    private String title;
    private String start;
    private String end;
}
