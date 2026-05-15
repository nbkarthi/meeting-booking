package com.kata.booking.controller;

import com.kata.booking.dto.RoomResponse;
import com.kata.booking.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {

    private final RoomRepository roomRepository;

    @GetMapping
    public List<RoomResponse> listRooms() {
        return roomRepository.findAll()
                .stream()
                .map(RoomResponse::new)
                .toList();
    }
}
