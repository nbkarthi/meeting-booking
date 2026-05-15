package com.kata.booking.dto;

import com.kata.booking.entity.Room;
import lombok.Getter;

import java.util.List;

@Getter
public class RoomResponse {
    private final Long id;
    private final String name;
    private final Integer capacity;
    private final List<String> equipment;

    public RoomResponse(Room room) {
        this.id = room.getId();
        this.name = room.getName();
        this.capacity = room.getCapacity();
        this.equipment = room.getEquipmentList();
    }
}
