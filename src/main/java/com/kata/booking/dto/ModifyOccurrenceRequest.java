package com.kata.booking.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ModifyOccurrenceRequest {
    private String action;
    private String occurrenceDate;
    private String newStart;
    private String newEnd;
    private String newRoom;
    private String reason;
}
