package com.kata.booking.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rooms")
@Getter
@Setter
@NoArgsConstructor
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    private Integer capacity;

    @Column(name = "equipment")
    private String equipment;

    @Column(name = "created_at", nullable = false)
    private String createdAt;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Booking> bookings = new ArrayList<>();

    public Room(String name) {
        this.name = name;
        this.createdAt = LocalDateTime.now().toString();
    }

    public Room(String name, Integer capacity, String equipment) {
        this.name = name;
        this.capacity = capacity;
        this.equipment = equipment;
        this.createdAt = LocalDateTime.now().toString();
    }

    public List<String> getEquipmentList() {
        if (equipment == null || equipment.isBlank()) return List.of();
        return List.of(equipment.split(";"));
    }

    @PrePersist
    private void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now().toString();
        }
    }
}
