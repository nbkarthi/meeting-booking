package com.kata.booking.repository;

import com.kata.booking.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RoomRepository extends JpaRepository<Room, Long> {
    Optional<Room> findByName(String name);
    boolean existsByName(String name);
    List<Room> findByCapacityGreaterThanEqualOrderByCapacityAsc(int capacity);
}
