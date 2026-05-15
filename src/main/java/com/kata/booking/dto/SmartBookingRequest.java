package com.kata.booking.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class SmartBookingRequest {
    private String title;
    private String start;
    private String end;
    private int minCapacity;
    private List<String> requiredEquipment;
}
